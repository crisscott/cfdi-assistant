package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import dev.crisscott.cfdi.xml.SchemaValidator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Rules of the comprobante that carries the comercio exterior 2.0 complement and of the complement
 * as a whole ({@code CCE-001} to {@code CCE-011}), backed by {@code
 * docs/anexo20/fragmentos/comercio-exterior-comprobante.md}. Exportacion against the complement is
 * already {@code EXT-007} and {@code EXT-008}, and ObjetoImp 02 without taxes is {@code IMP-007}.
 */
public final class ComercioExteriorRules {

  private static final Set<String> TIPOS = Set.of("I", "E", "T");
  private static final String TRASLADO = "T";
  private static final String MOTIVO_ENAJENACION = "01";
  private static final String MOTIVO_PROPIETARIO = "05";

  /** Complements that may sit next to comercio exterior 2.0 (CCE115). */
  private static final Set<String> COEXISTING =
      Set.of(
          "http://www.sat.gob.mx/TimbreFiscalDigital",
          "http://www.sat.gob.mx/implocal",
          "http://www.sat.gob.mx/leyendasFiscales",
          "http://www.sat.gob.mx/registrofiscal",
          "http://www.sat.gob.mx/CartaPorte20",
          "http://www.sat.gob.mx/CartaPorte30",
          "http://www.sat.gob.mx/CartaPorte31");

  /**
   * "Unión Europea" in the Agrupaciones column of c_Pais (catCFDI_V_4_20261204.xls), for
   * NumeroExportadorConfiable.
   */
  static final Set<String> UNION_EUROPEA =
      Set.of(
          "DEU", "AUT", "BEL", "BGR", "CYP", "HRV", "DNK", "SVK", "SVN", "ESP", "EST", "FIN", "FRA",
          "GRC", "HUN", "IRL", "ITA", "LVA", "LTU", "LUX", "MLT", "NLD", "POL", "PRT", "GBR", "CZE",
          "ROU", "SWE");

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    List<Element> all = everyComercioExterior(comprobante);
    List<Element> inComplemento = new ArrayList<>();
    for (Element element : all) {
      if (inComplemento(element, comprobante)) {
        inComplemento.add(element);
      } else {
        findings.add(
            Finding.at(FindingCode.CCE_005, NodePaths.of(element))
                .withValues("cfdi:Complemento", parentName(element)));
      }
    }
    if (inComplemento.isEmpty()) {
      return findings;
    }
    for (int i = 1; i < inComplemento.size(); i++) {
      findings.add(
          Finding.at(FindingCode.CCE_005, NodePaths.of(inComplemento.get(i)))
              .withValues("1", String.valueOf(inComplemento.size())));
    }
    Element cce = inComplemento.getFirst();
    String tipo = comprobante.getAttribute("TipoDeComprobante").strip();
    if (!TIPOS.contains(tipo)) {
      findings.add(
          Finding.at(FindingCode.CCE_001, NodePaths.of(cce)).withValues("I, E, T", tipo));
      return findings;
    }
    absentNodes(comprobante, findings);
    if (TRASLADO.equals(tipo)) {
      traslado(comprobante, findings);
    }
    coexisting(comprobante, findings);
    motivoTraslado(comprobante, cce, TRASLADO.equals(tipo), findings);
    certificadoOrigen(cce, findings);
    exportadorConfiable(comprobante, cce, findings);
    String exportacion = comprobante.getAttribute("Exportacion").strip();
    if ("02".equals(exportacion) && !cce.hasAttribute("Incoterm")) {
      findings.add(
          Finding.at(FindingCode.CCE_011, NodePaths.of(cce)).withValues("Incoterm", null));
    }
    return findings;
  }

  /** The {@code cce20:<localName>} children of {@code parent}. */
  static List<Element> children(Element parent, String localName) {
    return CfdiElements.children(parent, SchemaValidator.CCE20_NS, localName);
  }

  /** The first comercio exterior 2.0 complement in the comprobante's cfdi:Complemento, if any. */
  static Optional<Element> comercioExterior(Element comprobante) {
    for (Element complemento : CfdiElements.path(comprobante, "Complemento")) {
      List<Element> found = children(complemento, "ComercioExterior");
      if (!found.isEmpty()) {
        return Optional.of(found.getFirst());
      }
    }
    return Optional.empty();
  }

  /** Every cce20:ComercioExterior of the document outside the addenda, in document order. */
  private static List<Element> everyComercioExterior(Element comprobante) {
    List<Element> found = new ArrayList<>();
    NodeList nodes =
        comprobante.getElementsByTagNameNS(SchemaValidator.CCE20_NS, "ComercioExterior");
    for (int i = 0; i < nodes.getLength(); i++) {
      Element element = (Element) nodes.item(i);
      if (!insideAddenda(element)) {
        found.add(element);
      }
    }
    return found;
  }

  private static boolean insideAddenda(Element element) {
    for (Node parent = element.getParentNode();
        parent instanceof Element e;
        parent = parent.getParentNode()) {
      if (isCfdi(e, "Addenda")) {
        return true;
      }
    }
    return false;
  }

  private static boolean inComplemento(Element element, Element comprobante) {
    return element.getParentNode() instanceof Element parent
        && isCfdi(parent, "Complemento")
        && parent.getParentNode() == comprobante;
  }

  private static String parentName(Element element) {
    return element.getParentNode() instanceof Element parent ? parent.getTagName() : null;
  }

  private static boolean isCfdi(Element element, String localName) {
    return SchemaValidator.CFDI_NS.equals(element.getNamespaceURI())
        && localName.equals(element.getLocalName());
  }

  /** CCE-002: InformacionGlobal, ACuentaTerceros and CuentaPredial do not exist. */
  private static void absentNodes(Element comprobante, List<Finding> findings) {
    List<Element> absent = new ArrayList<>(CfdiElements.path(comprobante, "InformacionGlobal"));
    for (Element concepto : CfdiElements.path(comprobante, "Conceptos", "Concepto")) {
      absent.addAll(CfdiElements.path(concepto, "ACuentaTerceros"));
      absent.addAll(CfdiElements.path(concepto, "CuentaPredial"));
    }
    for (Element element : absent) {
      findings.add(
          Finding.at(FindingCode.CCE_002, NodePaths.of(element))
              .withValues(null, element.getTagName()));
    }
  }

  /** CCE-003 and CCE-004: a traslado goes to the emisor itself, with conceptos not taxed. */
  private static void traslado(Element comprobante, List<Finding> findings) {
    String emisor =
        CfdiElements.path(comprobante, "Emisor").stream()
            .findFirst()
            .map(e -> e.getAttribute("Rfc").strip())
            .orElse("");
    for (Element receptor : CfdiElements.path(comprobante, "Receptor")) {
      String rfc = receptor.getAttribute("Rfc").strip();
      if (!emisor.isEmpty() && !emisor.equals(rfc)) {
        findings.add(
            Finding.at(FindingCode.CCE_003, NodePaths.attribute(receptor, "Rfc"))
                .withValues(emisor, receptor.getAttribute("Rfc")));
      }
    }
    for (Element concepto : CfdiElements.path(comprobante, "Conceptos", "Concepto")) {
      if (concepto.hasAttribute("ObjetoImp")
          && !"01".equals(concepto.getAttribute("ObjetoImp").strip())) {
        findings.add(
            Finding.at(FindingCode.CCE_004, NodePaths.attribute(concepto, "ObjetoImp"))
                .withValues("01", concepto.getAttribute("ObjetoImp")));
      }
    }
  }

  /** CCE-006: only some complements may sit next to comercio exterior. */
  private static void coexisting(Element comprobante, List<Finding> findings) {
    for (Element complemento : CfdiElements.path(comprobante, "Complemento")) {
      for (Element child : CfdiElements.elementChildren(complemento)) {
        String namespace = child.getNamespaceURI();
        if (!SchemaValidator.CCE20_NS.equals(namespace) && !COEXISTING.contains(namespace)) {
          findings.add(
              Finding.at(FindingCode.CCE_006, NodePaths.of(child))
                  .withValues(null, child.getTagName()));
        }
      }
    }
  }

  /**
   * CCE-007 and CCE-008: MotivoTraslado only in a traslado, Propietario only with motivo 05, and
   * motivo 01 relates the invoice of the sale.
   */
  private static void motivoTraslado(
      Element comprobante, Element cce, boolean traslado, List<Finding> findings) {
    String motivo = cce.getAttribute("MotivoTraslado").strip();
    if (traslado && !cce.hasAttribute("MotivoTraslado")) {
      findings.add(
          Finding.at(FindingCode.CCE_007, NodePaths.of(cce)).withValues("MotivoTraslado", null));
    } else if (!traslado && cce.hasAttribute("MotivoTraslado")) {
      findings.add(
          Finding.at(FindingCode.CCE_007, NodePaths.attribute(cce, "MotivoTraslado"))
              .withValues(null, cce.getAttribute("MotivoTraslado")));
    }
    List<Element> propietarios = children(cce, "Propietario");
    boolean needsPropietario = traslado && MOTIVO_PROPIETARIO.equals(motivo);
    if (needsPropietario && propietarios.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.CCE_007, NodePaths.of(cce)).withValues("Propietario", null));
    } else if (!needsPropietario) {
      for (Element propietario : propietarios) {
        findings.add(
            Finding.at(FindingCode.CCE_007, NodePaths.of(propietario))
                .withValues(null, propietario.getTagName()));
      }
    }
    if (MOTIVO_ENAJENACION.equals(motivo)
        && CfdiElements.path(comprobante, "CfdiRelacionados").isEmpty()) {
      findings.add(
          Finding.at(FindingCode.CCE_008, NodePaths.of(comprobante))
              .withValues("cfdi:CfdiRelacionados", null));
    }
  }

  /** CCE-009: NumCertificadoOrigen exists exactly when CertificadoOrigen is 1. */
  private static void certificadoOrigen(Element cce, List<Finding> findings) {
    String certificado = cce.getAttribute("CertificadoOrigen").strip();
    boolean hasNumero = cce.hasAttribute("NumCertificadoOrigen");
    if ("1".equals(certificado) && !hasNumero) {
      findings.add(
          Finding.at(FindingCode.CCE_009, NodePaths.of(cce))
              .withValues("NumCertificadoOrigen", null));
    } else if ("0".equals(certificado) && hasNumero) {
      findings.add(
          Finding.at(FindingCode.CCE_009, NodePaths.attribute(cce, "NumCertificadoOrigen"))
              .withValues(null, cce.getAttribute("NumCertificadoOrigen")));
    }
  }

  /**
   * CCE-010: NumeroExportadorConfiable only when the receptor or a destinatario is in a country of
   * the European Union.
   */
  private static void exportadorConfiable(
      Element comprobante, Element cce, List<Finding> findings) {
    if (!cce.hasAttribute("NumeroExportadorConfiable")) {
      return;
    }
    List<String> paises = new ArrayList<>();
    for (Element receptor : CfdiElements.path(comprobante, "Receptor")) {
      paises.add(receptor.getAttribute("ResidenciaFiscal").strip());
    }
    for (Element receptor : children(cce, "Receptor")) {
      for (Element domicilio : children(receptor, "Domicilio")) {
        paises.add(domicilio.getAttribute("Pais").strip());
      }
    }
    for (Element destinatario : children(cce, "Destinatario")) {
      for (Element domicilio : children(destinatario, "Domicilio")) {
        paises.add(domicilio.getAttribute("Pais").strip());
      }
    }
    if (paises.stream().noneMatch(UNION_EUROPEA::contains)) {
      findings.add(
          Finding.at(FindingCode.CCE_010, NodePaths.attribute(cce, "NumeroExportadorConfiable"))
              .withValues(null, cce.getAttribute("NumeroExportadorConfiable")));
    }
  }
}
