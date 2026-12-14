package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/**
 * Rules of the foreign receptor and the comercio exterior complement ({@code EXT-*}), backed by
 * {@code docs/anexo20/fragmentos/receptor-extranjero.md}. Values are read without surrounding
 * spaces ({@code whiteSpace collapse}).
 */
public final class ForeignRules {

  /** The generic RFC for foreign receptors. */
  static final String FOREIGN_RFC = "XEXX010101000";

  private static final Set<String> COMERCIO_EXTERIOR_NS =
      Set.of(
          "http://www.sat.gob.mx/ComercioExterior20", "http://www.sat.gob.mx/ComercioExterior11");

  /**
   * "Formato de Registro de Identidad Tributaria" of c_Pais for the countries without online
   * verification; MEX is checked against the SAT list, so it is left out.
   */
  private static final Map<String, Pattern> TAX_ID_FORMATS =
      Map.of("CAN", Pattern.compile("[0-9]{9}"), "USA", Pattern.compile("[0-9]{9}"));

  private static final Set<String> WITHOUT_COMERCIO_EXTERIOR = Set.of("01", "03");

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    Optional<Element> comercioExterior = comercioExterior(comprobante);
    exportacion(comprobante, comercioExterior, findings);
    CfdiElements.path(comprobante, "Receptor").stream()
        .findFirst()
        .ifPresent(receptor -> receptor(receptor, comercioExterior.isPresent(), findings));
    return findings;
  }

  /** EXT-001 to EXT-006: ResidenciaFiscal and NumRegIdTrib against the receptor's RFC. */
  private static void receptor(Element receptor, boolean comercioExterior, List<Finding> findings) {
    boolean foreign = FOREIGN_RFC.equals(receptor.getAttribute("Rfc").strip());
    boolean hasResidencia = receptor.hasAttribute("ResidenciaFiscal");
    boolean hasNumRegIdTrib = receptor.hasAttribute("NumRegIdTrib");
    String residencia = receptor.getAttribute("ResidenciaFiscal").strip();
    String numRegIdTrib = receptor.getAttribute("NumRegIdTrib").strip();

    if (!foreign && hasResidencia) {
      findings.add(attribute(FindingCode.EXT_001, receptor, "ResidenciaFiscal"));
    }
    if ("MEX".equals(residencia)) {
      findings.add(attribute(FindingCode.EXT_002, receptor, "ResidenciaFiscal"));
    }
    if (foreign && (comercioExterior || hasNumRegIdTrib) && !hasResidencia) {
      findings.add(
          Finding.at(FindingCode.EXT_003, NodePaths.of(receptor))
              .withValues("ResidenciaFiscal", null));
    }
    if (!foreign && hasNumRegIdTrib) {
      findings.add(attribute(FindingCode.EXT_004, receptor, "NumRegIdTrib"));
    }
    if (foreign && comercioExterior && !hasNumRegIdTrib) {
      findings.add(
          Finding.at(FindingCode.EXT_005, NodePaths.of(receptor)).withValues("NumRegIdTrib", null));
    }
    Pattern format = TAX_ID_FORMATS.get(residencia);
    if (hasNumRegIdTrib && format != null && !format.matcher(numRegIdTrib).matches()) {
      findings.add(
          Finding.at(FindingCode.EXT_006, NodePaths.attribute(receptor, "NumRegIdTrib"))
              .withValues(format.pattern(), receptor.getAttribute("NumRegIdTrib")));
    }
  }

  /** EXT-007 and EXT-008: Exportacion against the comercio exterior complement. */
  private static void exportacion(
      Element comprobante, Optional<Element> comercioExterior, List<Finding> findings) {
    String exportacion = comprobante.getAttribute("Exportacion").strip();
    if ("02".equals(exportacion) && comercioExterior.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.EXT_007, NodePaths.attribute(comprobante, "Exportacion"))
              .withValues("ComercioExterior", exportacion));
    }
    if (WITHOUT_COMERCIO_EXTERIOR.contains(exportacion)) {
      comercioExterior.ifPresent(
          complement ->
              findings.add(
                  Finding.at(FindingCode.EXT_008, NodePaths.of(complement))
                      .withValues(null, exportacion)));
    }
  }

  /** The first comercio exterior complement (version 2.0 or 1.1) of the comprobante. */
  static Optional<Element> comercioExterior(Element comprobante) {
    for (Element complemento : CfdiElements.path(comprobante, "Complemento")) {
      for (Node child = complemento.getFirstChild();
          child != null;
          child = child.getNextSibling()) {
        if (child instanceof Element element
            && "ComercioExterior".equals(element.getLocalName())
            && COMERCIO_EXTERIOR_NS.contains(element.getNamespaceURI())) {
          return Optional.of(element);
        }
      }
    }
    return Optional.empty();
  }

  private static Finding attribute(FindingCode code, Element element, String attribute) {
    return Finding.at(code, NodePaths.attribute(element, attribute))
        .withValues(null, element.getAttribute(attribute));
  }
}
