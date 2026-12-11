package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.w3c.dom.Element;

/**
 * Rules of the comprobante global ({@code InformacionGlobal} node and the "público en general"
 * receptor), backed by {@code docs/anexo20/fragmentos/informacion-global.md}. Values the schema
 * already rejects are skipped, so a schema error does not repeat as a rule error.
 *
 * <p>Values are compared exactly, as the Anexo 20 writes them: a name with an accent or in lower
 * case is not "PUBLICO EN GENERAL". Catalog keys and Año are read as the schema reads them, with
 * surrounding spaces removed ({@code whiteSpace collapse}).
 */
public final class GlobalRules {

  static final String GENERIC_RFC = "XAXX010101000";
  static final String PUBLICO_EN_GENERAL = "PUBLICO EN GENERAL";

  private static final String BIMESTRAL = "05";
  private static final String INCORPORACION_FISCAL = "621";
  /** Keys of c_Periodicidad; others are left to the schema. */
  private static final Set<String> PERIODICIDADES = Set.of("01", "02", "03", "04", "05");
  /** Keys of c_Meses for a single month. */
  private static final Set<String> MONTHS =
      Set.of("01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12");
  /** Keys of c_Meses for a pair of months (Enero-Febrero … Noviembre-Diciembre). */
  private static final Set<String> BIMONTHS = Set.of("13", "14", "15", "16", "17", "18");
  /** Every key of c_RegimenFiscal in catCFDI.xsd; others are left to the schema. */
  private static final Set<String> REGIMENES =
      Set.of(
          "601", "603", "605", "606", "607", "608", "609", "610", "611", "612", "614", "615",
          "616", "620", "621", "622", "623", "624", "625", "626", "628", "629", "630");
  /** The schema's minInclusive for Año; lower values are left to it. */
  private static final int MIN_ANIO = 2019;
  private static final int YEARS_BACK = 5;

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    List<Element> receptores = CfdiElements.path(comprobante, "Receptor");
    List<Element> globales = CfdiElements.path(comprobante, "InformacionGlobal");
    for (Element receptor : receptores) {
      missingNode(comprobante, receptor, globales, findings);
      nameWithoutGenericRfc(receptor, findings);
    }
    for (Element global : globales) {
      meses(global, findings);
      anio(comprobante, global, findings);
      CfdiElements.path(comprobante, "Emisor").forEach(emisor -> regimen(global, emisor, findings));
    }
    return findings;
  }

  /** GLOBAL-005: the name "PUBLICO EN GENERAL" goes only with the generic RFC (CFDI40146). */
  private static void nameWithoutGenericRfc(Element receptor, List<Finding> findings) {
    String rfc = receptor.getAttribute("Rfc");
    if (rfc.isBlank()) {
      return; // Rfc is required: the schema reports it.
    }
    if (PUBLICO_EN_GENERAL.equals(receptor.getAttribute("Nombre")) && !GENERIC_RFC.equals(rfc)) {
      findings.add(
          Finding.at(FindingCode.GLOBAL_005, NodePaths.attribute(receptor, "Rfc"))
              .withValues(GENERIC_RFC, rfc));
    }
  }

  /** GLOBAL-002: bimonthly (05) uses Meses 13–18; any other periodicity, 01–12. */
  private static void meses(Element global, List<Finding> findings) {
    String periodicidad = global.getAttribute("Periodicidad").strip();
    String meses = global.getAttribute("Meses").strip();
    boolean knownMeses = MONTHS.contains(meses) || BIMONTHS.contains(meses);
    if (!PERIODICIDADES.contains(periodicidad) || !knownMeses) {
      return;
    }
    boolean bimonthly = BIMESTRAL.equals(periodicidad);
    if (!(bimonthly ? BIMONTHS : MONTHS).contains(meses)) {
      findings.add(
          Finding.at(FindingCode.GLOBAL_002, NodePaths.attribute(global, "Meses"))
              .withValues(bimonthly ? "13 – 18" : "01 – 12", meses));
    }
  }

  /**
   * GLOBAL-003: Año is the year of Fecha or up to five years before (CFDI40136). The year comes
   * from Fecha, never from the clock, so the result does not depend on the day it is validated.
   */
  private static void anio(Element comprobante, Element global, List<Finding> findings) {
    Integer fecha = year(comprobante.getAttribute("Fecha").strip());
    Integer anio = integer(global.getAttribute("Año").strip());
    if (fecha == null || anio == null || anio < MIN_ANIO) {
      return;
    }
    if (anio > fecha || anio < fecha - YEARS_BACK) {
      findings.add(
          Finding.at(FindingCode.GLOBAL_003, NodePaths.attribute(global, "Año"))
              .withValues((fecha - YEARS_BACK) + " – " + fecha, String.valueOf(anio)));
    }
  }

  /** GLOBAL-004: bimonthly periodicity is only for the Régimen de Incorporación Fiscal (621). */
  private static void regimen(Element global, Element emisor, List<Finding> findings) {
    String regimen = emisor.getAttribute("RegimenFiscal").strip();
    if (BIMESTRAL.equals(global.getAttribute("Periodicidad").strip())
        && REGIMENES.contains(regimen)
        && !INCORPORACION_FISCAL.equals(regimen)) {
      findings.add(
          Finding.at(FindingCode.GLOBAL_004, NodePaths.attribute(emisor, "RegimenFiscal"))
              .withValues(INCORPORACION_FISCAL, regimen));
    }
  }

  /** The year of an xs:dateTime such as {@code 2026-11-30T10:00:00}, or null if unreadable. */
  private static Integer year(String fecha) {
    return fecha.length() < 5 || fecha.charAt(4) != '-' ? null : integer(fecha.substring(0, 4));
  }

  private static Integer integer(String value) {
    try {
      return Integer.valueOf(value);
    } catch (NumberFormatException e) {
      return null;
    }
  }

  /** GLOBAL-001: an ingreso to público en general needs the node (CFDI40130 limits it to "I"). */
  private static void missingNode(
      Element comprobante, Element receptor, List<Element> globales, List<Finding> findings) {
    if ("I".equals(comprobante.getAttribute("TipoDeComprobante"))
        && isPublicoEnGeneral(receptor)
        && globales.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.GLOBAL_001, NodePaths.of(comprobante))
              .withValues("InformacionGlobal", null));
    }
  }

  private static boolean isPublicoEnGeneral(Element receptor) {
    return GENERIC_RFC.equals(receptor.getAttribute("Rfc"))
        && PUBLICO_EN_GENERAL.equals(receptor.getAttribute("Nombre"));
  }
}
