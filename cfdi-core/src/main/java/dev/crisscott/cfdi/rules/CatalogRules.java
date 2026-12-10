package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.w3c.dom.Element;

/**
 * Rules that cross two attributes through a SAT catalog: payment method, use of the CFDI, tax
 * regimes and generic RFCs. Unknown keys are skipped; the schema reports them.
 */
public final class CatalogRules {

  private static final Set<String> GENERIC_RFCS = Set.of("XAXX010101000", "XEXX010101000");

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    formaPago(comprobante, findings);
    CfdiElements.path(comprobante, "Emisor")
        .forEach(emisor -> regimen(emisor, "RegimenFiscal", findings));
    for (Element receptor : CfdiElements.path(comprobante, "Receptor")) {
      regimen(receptor, "RegimenFiscalReceptor", findings);
      usoCfdi(receptor, findings);
      genericRfc(comprobante, receptor, findings);
    }
    return findings;
  }

  /** CAT-001: PPD means the payment is not received yet, so FormaPago is 99 (Por definir). */
  private static void formaPago(Element comprobante, List<Finding> findings) {
    if ("PPD".equals(comprobante.getAttribute("MetodoPago"))
        && !"99".equals(comprobante.getAttribute("FormaPago"))) {
      findings.add(
          Finding.at(FindingCode.CAT_001, NodePaths.attribute(comprobante, "FormaPago"))
              .withValues("99", attributeOrNull(comprobante, "FormaPago")));
    }
  }

  /** CAT-003: the régimen must apply to a moral (12) or física (13) RFC. */
  private static void regimen(Element party, String attribute, List<Finding> findings) {
    String rfc = party.getAttribute("Rfc");
    Catalogs.Applies applies = Catalogs.REGIMENES.get(party.getAttribute(attribute));
    if (applies != null && !applies.to(rfc)) {
      findings.add(
          Finding.at(FindingCode.CAT_003, NodePaths.attribute(party, attribute))
              .withValues(String.valueOf(rfc.length()), party.getAttribute(attribute)));
    }
  }

  /** CAT-004 (type of person) and CAT-002 (allowed regimes) for UsoCFDI. */
  private static void usoCfdi(Element receptor, List<Finding> findings) {
    String rfc = receptor.getAttribute("Rfc");
    String uso = receptor.getAttribute("UsoCFDI");
    String regimen = receptor.getAttribute("RegimenFiscalReceptor");
    Catalogs.Uso entry = Catalogs.USOS.get(uso);
    if (entry == null) {
      return;
    }
    String path = NodePaths.attribute(receptor, "UsoCFDI");
    if (!entry.applies().to(rfc)) {
      findings.add(
          Finding.at(FindingCode.CAT_004, path).withValues(String.valueOf(rfc.length()), uso));
    }
    if (Catalogs.REGIMENES.containsKey(regimen) && !entry.regimes().contains(regimen)) {
      findings.add(
          Finding.at(FindingCode.CAT_002, path)
              .withValues(String.join(", ", new TreeSet<>(entry.regimes())), uso + " / " + regimen));
    }
  }

  /**
   * CAT-005: with XAXX010101000 or XEXX010101000 the Anexo 20 asks for RegimenFiscalReceptor 616,
   * UsoCFDI S01 (CP01 in a comprobante de pago) and the LugarExpedicion as DomicilioFiscalReceptor.
   */
  private static void genericRfc(Element comprobante, Element receptor, List<Finding> findings) {
    if (!GENERIC_RFCS.contains(receptor.getAttribute("Rfc"))) {
      return;
    }
    expect(receptor, "RegimenFiscalReceptor", Set.of("616"), findings);
    expect(
        receptor,
        "UsoCFDI",
        "P".equals(comprobante.getAttribute("TipoDeComprobante")) ? Set.of("CP01") : Set.of("S01"),
        findings);
    String lugar = comprobante.getAttribute("LugarExpedicion");
    if (!lugar.isEmpty()) {
      expect(receptor, "DomicilioFiscalReceptor", Set.of(lugar), findings);
    }
  }

  private static void expect(
      Element element, String attribute, Set<String> allowed, List<Finding> findings) {
    if (!allowed.contains(element.getAttribute(attribute))) {
      findings.add(
          Finding.at(FindingCode.CAT_005, NodePaths.attribute(element, attribute))
              .withValues(String.join(", ", new TreeSet<>(allowed)), attributeOrNull(element, attribute)));
    }
  }

  private static String attributeOrNull(Element element, String attribute) {
    return element.hasAttribute(attribute) ? element.getAttribute(attribute) : null;
  }
}
