package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import dev.crisscott.cfdi.xml.SchemaValidator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

/**
 * Rules of the comprobante that carries the payments complement (Pagos 2.0): the complement
 * against {@code TipoDeComprobante} and the fixed values of a comprobante de pago ({@code
 * PAGO-001} to {@code PAGO-007}), backed by {@code docs/anexo20/fragmentos/pagos-comprobante.md}.
 * What other rules already report for a comprobante P (FormaPago, MetodoPago, SubTotal, the
 * concepto's Descuento, the comprobante's Impuestos and TipoCambio with XXX) is not repeated.
 */
public final class PagosRules {

  private static final String PAGO = "P";

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    String tipo = comprobante.getAttribute("TipoDeComprobante").strip();
    List<Element> pagos = pagos(comprobante);
    if (!PAGO.equals(tipo)) {
      for (Element element : pagos) {
        findings.add(
            Finding.at(FindingCode.PAGO_001, NodePaths.of(element)).withValues(PAGO, tipo));
      }
      return findings;
    }
    if (pagos.size() != 1) {
      findings.add(
          Finding.at(FindingCode.PAGO_002, NodePaths.of(comprobante))
              .withValues("1", String.valueOf(pagos.size())));
    }
    fixed(comprobante, "Exportacion", "01", findings);
    fixed(comprobante, "Moneda", "XXX", findings);
    zero(comprobante, "Total", FindingCode.PAGO_003, findings);
    for (Element receptor : CfdiElements.path(comprobante, "Receptor")) {
      fixed(receptor, "UsoCFDI", "CP01", findings);
    }
    absent(comprobante, "CondicionesDePago", findings);
    absent(comprobante, "Descuento", findings);
    if (!"XXX".equals(comprobante.getAttribute("Moneda").strip())) {
      // With XXX, MONEDA-003 already reports the TipoCambio.
      absent(comprobante, "TipoCambio", findings);
    }
    conceptos(comprobante, findings);
    return findings;
  }

  /** The {@code pago20:Pagos} nodes of the comprobante's {@code cfdi:Complemento}. */
  static List<Element> pagos(Element comprobante) {
    List<Element> pagos = new ArrayList<>();
    for (Element complemento : CfdiElements.path(comprobante, "Complemento")) {
      pagos.addAll(CfdiElements.children(complemento, SchemaValidator.PAGOS20_NS, "Pagos"));
    }
    return pagos;
  }

  /** PAGO-005 to PAGO-007: one concepto with fixed values and no children but ACuentaTerceros. */
  private static void conceptos(Element comprobante, List<Finding> findings) {
    for (Element conceptos : CfdiElements.path(comprobante, "Conceptos")) {
      List<Element> all = CfdiElements.path(conceptos, "Concepto");
      if (all.size() != 1) {
        findings.add(
            Finding.at(FindingCode.PAGO_005, NodePaths.of(conceptos))
                .withValues("1", String.valueOf(all.size())));
      }
      for (Element concepto : all) {
        concepto(concepto, findings);
      }
    }
  }

  private static void concepto(Element concepto, List<Finding> findings) {
    fixedConcepto(concepto, "ClaveProdServ", "84111506", findings);
    AmountRules.schemaDecimal(concepto, "Cantidad")
        .filter(cantidad -> cantidad.compareTo(BigDecimal.ONE) != 0)
        .ifPresent(
            cantidad ->
                findings.add(
                    Finding.at(FindingCode.PAGO_006, NodePaths.attribute(concepto, "Cantidad"))
                        .withValues("1", concepto.getAttribute("Cantidad"))));
    fixedConcepto(concepto, "ClaveUnidad", "ACT", findings);
    fixedConcepto(concepto, "Descripcion", "Pago", findings);
    zero(concepto, "ValorUnitario", FindingCode.PAGO_006, findings);
    zero(concepto, "Importe", FindingCode.PAGO_006, findings);
    fixedConcepto(concepto, "ObjetoImp", "01", findings);
    absent(concepto, "NoIdentificacion", findings);
    absent(concepto, "Unidad", findings);
    for (Element child : CfdiElements.elementChildren(concepto)) {
      if (!SchemaValidator.CFDI_NS.equals(child.getNamespaceURI())
          || !"ACuentaTerceros".equals(child.getLocalName())) {
        findings.add(
            Finding.at(FindingCode.PAGO_007, NodePaths.of(child))
                .withValues("ACuentaTerceros", child.getTagName()));
      }
    }
  }

  /** PAGO-003: a comprobante or receptor attribute with a fixed value. */
  private static void fixed(
      Element element, String attribute, String expected, List<Finding> findings) {
    fixed(element, attribute, expected, FindingCode.PAGO_003, findings);
  }

  /** PAGO-006: a concepto attribute with a fixed value. */
  private static void fixedConcepto(
      Element concepto, String attribute, String expected, List<Finding> findings) {
    fixed(concepto, attribute, expected, FindingCode.PAGO_006, findings);
  }

  private static void fixed(
      Element element,
      String attribute,
      String expected,
      FindingCode code,
      List<Finding> findings) {
    if (element.hasAttribute(attribute)
        && !expected.equals(element.getAttribute(attribute).strip())) {
      findings.add(
          Finding.at(code, NodePaths.attribute(element, attribute))
              .withValues(expected, element.getAttribute(attribute)));
    }
  }

  private static void zero(
      Element element, String attribute, FindingCode code, List<Finding> findings) {
    AmountRules.schemaDecimal(element, attribute)
        .filter(value -> value.signum() != 0)
        .ifPresent(
            value ->
                findings.add(
                    Finding.at(code, NodePaths.attribute(element, attribute))
                        .withValues("0", element.getAttribute(attribute))));
  }

  /** PAGO-004: an attribute that a comprobante de pago does not carry. */
  private static void absent(Element element, String attribute, List<Finding> findings) {
    if (element.hasAttribute(attribute)) {
      findings.add(
          Finding.at(FindingCode.PAGO_004, NodePaths.attribute(element, attribute))
              .withValues(null, element.getAttribute(attribute)));
    }
  }
}
