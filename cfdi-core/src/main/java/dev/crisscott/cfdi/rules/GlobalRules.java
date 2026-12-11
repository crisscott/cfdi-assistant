package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

/**
 * Rules of the comprobante global ({@code InformacionGlobal} node and the "público en general"
 * receptor), backed by {@code docs/anexo20/fragmentos/informacion-global.md}. Values the schema
 * already rejects are skipped, so a schema error does not repeat as a rule error.
 *
 * <p>Values are compared exactly, as the Anexo 20 writes them: a name with an accent or in lower
 * case is not "PUBLICO EN GENERAL".
 */
public final class GlobalRules {

  static final String GENERIC_RFC = "XAXX010101000";
  static final String PUBLICO_EN_GENERAL = "PUBLICO EN GENERAL";

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    List<Element> receptores = CfdiElements.path(comprobante, "Receptor");
    List<Element> globales = CfdiElements.path(comprobante, "InformacionGlobal");
    for (Element receptor : receptores) {
      missingNode(comprobante, receptor, globales, findings);
    }
    return findings;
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
