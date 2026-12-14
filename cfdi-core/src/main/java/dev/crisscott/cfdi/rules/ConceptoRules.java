package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/**
 * Rules of the concepto's child nodes: customs data ({@code ADUANA-*}) and third parties ({@code
 * TERC-*}), backed by {@code docs/anexo20/fragmentos/terceros-partes-pedimentos.md}. Values are
 * read without surrounding spaces; a NumeroPedimento the schema rejects is skipped.
 */
public final class ConceptoRules {

  /** The schema pattern of NumeroPedimento: year, aduana, patente and 7-digit number. */
  private static final Pattern PEDIMENTO =
      Pattern.compile("[0-9]{2}  [0-9]{2}  [0-9]{4}  [0-9]{7}");

  /** The generic RFC for a foreign third party, which needs régimen 616 (CFDI140223). */
  private static final String FOREIGN_THIRD_PARTY = "EXT990101NI1";

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    LocalDate fecha = date(comprobante.getAttribute("Fecha").strip());
    boolean comercioExterior = ForeignRules.comercioExterior(comprobante).isPresent();
    List<String> rfcs =
        List.of(rfc(comprobante, "Emisor"), rfc(comprobante, "Receptor")).stream()
            .filter(rfc -> !rfc.isEmpty())
            .toList();
    for (Element concepto : CfdiElements.path(comprobante, "Conceptos", "Concepto")) {
      List<Element> aduanas = new ArrayList<>(CfdiElements.path(concepto, "InformacionAduanera"));
      aduanas.addAll(CfdiElements.path(concepto, "Parte", "InformacionAduanera"));
      for (Element aduana : aduanas) {
        pedimento(aduana, fecha, comercioExterior, findings);
      }
      for (Element terceros : CfdiElements.path(concepto, "ACuentaTerceros")) {
        terceros(terceros, rfcs, findings);
      }
    }
    return findings;
  }

  /** ADUANA-001 to ADUANA-005: the parts of NumeroPedimento and the comercio exterior. */
  private static void pedimento(
      Element aduana, LocalDate fecha, boolean comercioExterior, List<Finding> findings) {
    if (!aduana.hasAttribute("NumeroPedimento")) {
      return;
    }
    String pedimento = aduana.getAttribute("NumeroPedimento");
    String path = NodePaths.attribute(aduana, "NumeroPedimento");
    if (comercioExterior) {
      findings.add(Finding.at(FindingCode.ADUANA_005, path).withValues(null, pedimento));
    }
    String value = pedimento.strip();
    if (!PEDIMENTO.matcher(value).matches()) {
      return;
    }
    String year = value.substring(0, 2);
    String aduanaKey = value.substring(4, 6);
    String patente = value.substring(8, 12);
    String consecutivo = value.substring(value.length() - 6);
    if (fecha != null) {
      String maxYear = String.format("%02d", fecha.getYear() % 100);
      if (year.compareTo(maxYear) > 0) {
        findings.add(Finding.at(FindingCode.ADUANA_001, path).withValues(maxYear, year));
      }
    }
    if (!Catalogs.aduanaInForce(aduanaKey, fecha)) {
      findings.add(Finding.at(FindingCode.ADUANA_002, path).withValues(null, aduanaKey));
    }
    if (!Catalogs.PATENTES_ADUANALES.contains(patente)) {
      findings.add(Finding.at(FindingCode.ADUANA_003, path).withValues(null, patente));
    }
    if ("000000".equals(consecutivo)) {
      findings.add(Finding.at(FindingCode.ADUANA_004, path).withValues("000001", consecutivo));
    }
  }

  /** TERC-001 and TERC-002: the third party against the emisor, the receptor and régimen 616. */
  private static void terceros(Element terceros, List<String> rfcs, List<Finding> findings) {
    String rfc = terceros.getAttribute("RfcACuentaTerceros").strip();
    if (rfcs.contains(rfc)) {
      findings.add(
          Finding.at(FindingCode.TERC_001, NodePaths.attribute(terceros, "RfcACuentaTerceros"))
              .withValues(null, terceros.getAttribute("RfcACuentaTerceros")));
    }
    String regimen = terceros.getAttribute("RegimenFiscalACuentaTerceros").strip();
    if (FOREIGN_THIRD_PARTY.equals(rfc) && !"616".equals(regimen)) {
      findings.add(
          Finding.at(
                  FindingCode.TERC_002,
                  NodePaths.attribute(terceros, "RegimenFiscalACuentaTerceros"))
              .withValues("616", regimen));
    }
  }

  private static String rfc(Element comprobante, String node) {
    return CfdiElements.path(comprobante, node).stream()
        .findFirst()
        .map(element -> element.getAttribute("Rfc").strip())
        .orElse("");
  }

  /** The date of an xs:dateTime such as {@code 2026-11-30T10:00:00}, or null if unreadable. */
  private static LocalDate date(String fecha) {
    try {
      return fecha.length() < 10 ? null : LocalDate.parse(fecha.substring(0, 10));
    } catch (DateTimeParseException e) {
      return null;
    }
  }
}
