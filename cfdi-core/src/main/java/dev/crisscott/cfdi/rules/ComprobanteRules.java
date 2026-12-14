package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/**
 * Rules of the {@code Comprobante} attributes that depend on its type ({@code TIPO-*}) and on its
 * currency ({@code MONEDA-*}), backed by {@code
 * docs/anexo20/fragmentos/tipo-comprobante-moneda.md}. Values the schema already rejects are
 * skipped; catalog keys are read without surrounding spaces ({@code whiteSpace collapse}).
 */
public final class ComprobanteRules {

  /** Types without FormaPago (CFDI40103). */
  private static final Set<String> WITHOUT_FORMA_PAGO = Set.of("T", "N", "P");
  /** Types without a sale: no MetodoPago, SubTotal 0, no discounts, no Impuestos. */
  private static final Set<String> WITHOUT_SALE = Set.of("T", "P");

  private static final String MXN = "MXN";
  private static final String XXX = "XXX";
  /** The pattern of CFDI40117, with its dot read as a literal dot. */
  private static final Pattern TIPO_CAMBIO = Pattern.compile("[0-9]{1,18}(\\.[0-9]{1,6})?");
  private static final String TIPO_CAMBIO_PATTERN = "[0-9]{1,18}(.[0-9]{1,6})?";
  /** The schema's minInclusive for TipoCambio. */
  private static final BigDecimal MIN_TIPO_CAMBIO = new BigDecimal("0.000001");

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    tipo(comprobante, findings);
    moneda(comprobante, findings);
    return findings;
  }

  /** TIPO-001 to TIPO-005: what a comprobante T, N or P does not carry. */
  private static void tipo(Element comprobante, List<Finding> findings) {
    String tipo = comprobante.getAttribute("TipoDeComprobante").strip();
    if (WITHOUT_FORMA_PAGO.contains(tipo)) {
      absent(comprobante, "FormaPago", FindingCode.TIPO_001, findings);
    }
    if (!WITHOUT_SALE.contains(tipo)) {
      return;
    }
    absent(comprobante, "MetodoPago", FindingCode.TIPO_002, findings);
    AmountRules.schemaDecimal(comprobante, "SubTotal")
        .filter(subTotal -> subTotal.signum() != 0)
        .ifPresent(
            subTotal ->
                findings.add(
                    Finding.at(FindingCode.TIPO_003, NodePaths.attribute(comprobante, "SubTotal"))
                        .withValues("0", comprobante.getAttribute("SubTotal"))));
    for (Element concepto : CfdiElements.path(comprobante, "Conceptos", "Concepto")) {
      absent(concepto, "Descuento", FindingCode.TIPO_004, findings);
    }
    for (Element impuestos : CfdiElements.path(comprobante, "Impuestos")) {
      findings.add(
          Finding.at(FindingCode.TIPO_005, NodePaths.of(impuestos)).withValues(null, "Impuestos"));
    }
  }

  /** MONEDA-001 to MONEDA-004: TipoCambio against Moneda and the SAT pattern. */
  private static void moneda(Element comprobante, List<Finding> findings) {
    String moneda = comprobante.getAttribute("Moneda").strip();
    boolean hasTipoCambio = comprobante.hasAttribute("TipoCambio");
    String tipoCambio = comprobante.getAttribute("TipoCambio").strip();
    String path = NodePaths.attribute(comprobante, "TipoCambio");
    Optional<BigDecimal> value =
        AmountRules.schemaDecimal(comprobante, "TipoCambio")
            .filter(v -> v.compareTo(MIN_TIPO_CAMBIO) >= 0);

    if (MXN.equals(moneda) && value.isPresent() && value.get().compareTo(BigDecimal.ONE) != 0) {
      findings.add(Finding.at(FindingCode.MONEDA_001, path).withValues("1", tipoCambio));
    } else if (XXX.equals(moneda) && hasTipoCambio) {
      findings.add(Finding.at(FindingCode.MONEDA_003, path).withValues(null, tipoCambio));
    } else if (!MXN.equals(moneda)
        && !XXX.equals(moneda)
        && !hasTipoCambio
        && Currencies.decimals(moneda).isPresent()) {
      findings.add(
          Finding.at(FindingCode.MONEDA_002, NodePaths.attribute(comprobante, "Moneda"))
              .withValues("TipoCambio", moneda));
    }
    // With XXX the TipoCambio should not exist at all (MONEDA-003): its form is beside the point.
    if (!XXX.equals(moneda)
        && value.isPresent()
        && !TIPO_CAMBIO.matcher(tipoCambio).matches()) {
      findings.add(
          Finding.at(FindingCode.MONEDA_004, path).withValues(TIPO_CAMBIO_PATTERN, tipoCambio));
    }
  }

  private static void absent(
      Element element, String attribute, FindingCode code, List<Finding> findings) {
    if (element.hasAttribute(attribute)) {
      findings.add(
          Finding.at(code, NodePaths.attribute(element, attribute))
              .withValues(null, element.getAttribute(attribute)));
    }
  }
}
