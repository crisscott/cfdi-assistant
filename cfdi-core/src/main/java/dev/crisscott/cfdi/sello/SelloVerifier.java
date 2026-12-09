package dev.crisscott.cfdi.sello;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.NodePaths;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Signature;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

/**
 * Checks the emisor's seal: the certificate in the CFDI, its number, the signature over the cadena
 * original and the certificate validity at the invoice date.
 *
 * <p>Out of scope in v0.1: whether the SAT issued the certificate (chain of trust), whether it is a
 * CSD and not a FIEL, and whether it was revoked (LCO). Missing attributes are left to the schema
 * validation.
 */
public final class SelloVerifier {

  static final String ALGORITHM = "SHA256withRSA";

  /**
   * {@code Fecha} has no time zone; it is read in Mexico City time. A date near the edge of the
   * validity period may differ by a few hours in other zones, which is why SELLO-004 is a warning.
   */
  static final ZoneId FECHA_ZONE = ZoneId.of("America/Mexico_City");

  public List<Finding> verify(Element comprobante, String cadenaOriginal) {
    String certificado = comprobante.getAttribute("Certificado");
    String noCertificado = comprobante.getAttribute("NoCertificado");
    String sello = comprobante.getAttribute("Sello");
    if (certificado.isBlank() || sello.isBlank()) {
      return List.of();
    }

    X509Certificate certificate;
    try {
      certificate = Certificates.decode(certificado);
    } catch (CertificateException | IllegalArgumentException e) {
      return List.of(
          Finding.at(FindingCode.SELLO_001, NodePaths.attribute(comprobante, "Certificado"))
              .withDetail(e.getMessage()));
    }

    List<Finding> findings = new ArrayList<>();
    String serial = Certificates.noCertificado(certificate);
    if (!serial.equals(noCertificado)) {
      findings.add(
          Finding.at(FindingCode.SELLO_002, NodePaths.attribute(comprobante, "NoCertificado"))
              .withValues(serial, noCertificado));
    }

    String failure = signatureFailure(certificate, cadenaOriginal, sello);
    if (failure != null) {
      findings.add(
          Finding.at(FindingCode.SELLO_003, NodePaths.attribute(comprobante, "Sello"))
              .withDetail(failure));
    }

    validityWarning(comprobante, certificate).ifPresent(findings::add);
    return findings;
  }

  /** {@code null} if the seal verifies; otherwise why not. */
  private static String signatureFailure(X509Certificate certificate, String cadena, String sello) {
    byte[] signatureBytes;
    try {
      signatureBytes = Certificates.decodeBase64(sello);
    } catch (IllegalArgumentException e) {
      return "Sello is not base64: " + e.getMessage();
    }
    try {
      Signature signature = Signature.getInstance(ALGORITHM);
      signature.initVerify(certificate.getPublicKey());
      signature.update(cadena.getBytes(StandardCharsets.UTF_8));
      return signature.verify(signatureBytes) ? null : "Signature does not verify (" + ALGORITHM + ")";
    } catch (GeneralSecurityException e) {
      return e.getClass().getSimpleName() + ": " + e.getMessage();
    }
  }

  private static java.util.Optional<Finding> validityWarning(
      Element comprobante, X509Certificate certificate) {
    Instant fecha;
    try {
      fecha = LocalDateTime.parse(comprobante.getAttribute("Fecha")).atZone(FECHA_ZONE).toInstant();
    } catch (DateTimeParseException e) {
      return java.util.Optional.empty(); // Reported by the schema validation.
    }
    Instant from = certificate.getNotBefore().toInstant();
    Instant to = certificate.getNotAfter().toInstant();
    if (fecha.isBefore(from) || fecha.isAfter(to)) {
      String period =
          from.truncatedTo(ChronoUnit.SECONDS) + "/" + to.truncatedTo(ChronoUnit.SECONDS);
      return java.util.Optional.of(
          Finding.at(FindingCode.SELLO_004, NodePaths.attribute(comprobante, "Fecha"))
              .withValues(period, comprobante.getAttribute("Fecha")));
    }
    return java.util.Optional.empty();
  }
}
