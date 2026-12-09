package dev.crisscott.cfdi.sello;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Base64;

/** Reading SAT certificates (CSD) as they appear in a CFDI. */
public final class Certificates {

  private Certificates() {}

  /**
   * Decodes the {@code Certificado} attribute: a DER X.509 certificate in base64.
   *
   * @throws IllegalArgumentException if the text is not base64
   * @throws CertificateException if the bytes are not a certificate
   */
  public static X509Certificate decode(String base64) throws CertificateException {
    byte[] der = decodeBase64(base64);
    return (X509Certificate)
        CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(der));
  }

  /**
   * Strict base64: whitespace and line breaks are allowed (some emitters wrap long values), any
   * other character outside the alphabet is an error.
   *
   * @throws IllegalArgumentException if the text is not base64
   */
  public static byte[] decodeBase64(String text) {
    return Base64.getDecoder().decode(text.replaceAll("\\s+", ""));
  }

  /**
   * The 20-digit {@code NoCertificado} of a SAT certificate. The SAT stores it as ASCII digits in
   * the serial number: serial {@code 0x3330303031...} is {@code "30001..."}.
   */
  public static String noCertificado(X509Certificate certificate) {
    byte[] serial = certificate.getSerialNumber().toByteArray();
    int start = serial.length > 0 && serial[0] == 0 ? 1 : 0;
    return new String(serial, start, serial.length - start, StandardCharsets.US_ASCII);
  }
}
