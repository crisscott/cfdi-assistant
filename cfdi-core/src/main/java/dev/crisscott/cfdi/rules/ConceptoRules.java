package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/**
 * Rules of the concepto and its child nodes: customs data ({@code ADUANA-*}), third parties
 * ({@code TERC-*}) and ClaveProdServ ({@code PROD-*}), backed by {@code
 * docs/anexo20/fragmentos/terceros-partes-pedimentos.md} and {@code clave-prod-serv.md}. Values
 * are read without surrounding spaces; a NumeroPedimento the schema rejects is skipped.
 */
public final class ConceptoRules {

  /** The schema pattern of NumeroPedimento: year, aduana, patente and 7-digit number. */
  private static final Pattern PEDIMENTO =
      Pattern.compile("[0-9]{2}  [0-9]{2}  [0-9]{4}  [0-9]{7}");

  /** The generic RFC for a foreign third party, which needs régimen 616 (CFDI140223). */
  private static final String FOREIGN_THIRD_PARTY = "EXT990101NI1";

  private static final String HIDROCARBUROS_NS = "http://www.sat.gob.mx/hidrocarburospetroliferos";

  /** Ingreso and egreso: the only types the ClaveProdServ rules apply to. */
  private static final Set<String> INGRESO_EGRESO = Set.of("I", "E");

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    LocalDate fecha = date(comprobante.getAttribute("Fecha").strip());
    boolean comercioExterior = ForeignRules.comercioExterior(comprobante).isPresent();
    List<String> rfcs =
        List.of(rfc(comprobante, "Emisor"), rfc(comprobante, "Receptor")).stream()
            .filter(rfc -> !rfc.isEmpty())
            .toList();
    boolean ingresoEgreso =
        INGRESO_EGRESO.contains(comprobante.getAttribute("TipoDeComprobante").strip());
    for (Element concepto : CfdiElements.path(comprobante, "Conceptos", "Concepto")) {
      if (ingresoEgreso) {
        claveProdServ(concepto, findings);
      }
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
    parts(pedimento, path, fecha, findings);
  }

  /**
   * ADUANA-001 to ADUANA-004: the year, aduana, patente and consecutive number of a pedimento
   * number at {@code path}; also used for the NumPedimento of Carta Porte.
   */
  static void parts(String pedimento, String path, LocalDate fecha, List<Finding> findings) {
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

  /** PROD-001 and PROD-002: the IVA and the complement that the ClaveProdServ requires. */
  private static void claveProdServ(Element concepto, List<Finding> findings) {
    String clave = concepto.getAttribute("ClaveProdServ").strip();
    String path = NodePaths.attribute(concepto, "ClaveProdServ");
    if (Catalogs.CLAVES_CON_IVA.contains(clave)
        && CfdiElements.path(concepto, "Impuestos", "Traslados", "Traslado").stream()
            .noneMatch(traslado -> "002".equals(traslado.getAttribute("Impuesto").strip()))) {
      findings.add(Finding.at(FindingCode.PROD_001, path).withValues("002", clave));
    }
    if (Catalogs.CLAVES_HIDROCARBUROS.contains(clave)
        && CfdiElements.path(concepto, "ComplementoConcepto").stream()
            .noneMatch(ConceptoRules::hasHidrocarburos)) {
      findings.add(Finding.at(FindingCode.PROD_002, path).withValues("HidroYPetro", clave));
    }
  }

  private static boolean hasHidrocarburos(Element complemento) {
    for (Node child = complemento.getFirstChild(); child != null; child = child.getNextSibling()) {
      if (child instanceof Element element
          && "HidroYPetro".equals(element.getLocalName())
          && HIDROCARBUROS_NS.equals(element.getNamespaceURI())) {
        return true;
      }
    }
    return false;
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
  static LocalDate date(String fecha) {
    try {
      return fecha.length() < 10 ? null : LocalDate.parse(fecha.substring(0, 10));
    } catch (DateTimeParseException e) {
      return null;
    }
  }
}
