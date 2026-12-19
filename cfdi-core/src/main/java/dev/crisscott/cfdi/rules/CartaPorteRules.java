package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import dev.crisscott.cfdi.xml.SchemaValidator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Rules of the comprobante and the root node of the Carta Porte 3.1 complement ({@code CCP-001} to
 * {@code CCP-015}), backed by {@code docs/anexo20/fragmentos/carta-porte-comprobante.md}. What the
 * schema or earlier rules already check (Version, SubTotal and Total of a traslado, ObjetoImp 02
 * with Impuestos) is not repeated, and the l_RFC check is left out.
 */
public final class CartaPorteRules {

  /** The types of comprobante that may carry the complement (CP114). */
  static final Set<String> TIPOS_PERMITIDOS = Set.of("I", "T");
  private static final String INGRESO = "I";
  private static final String TRASLADO = "T";
  private static final String XXX = "XXX";
  private static final String SI = "Sí";

  /** Complements that may sit next to Carta Porte 3.1 (CP113). */
  private static final Set<String> COEXISTING =
      Set.of(
          "http://www.sat.gob.mx/TimbreFiscalDigital",
          SchemaValidator.CCE20_NS,
          "http://www.sat.gob.mx/pfic",
          "http://www.sat.gob.mx/implocal",
          "http://www.sat.gob.mx/leyendasFiscales");

  /** The values of c_ObjetoImp the standard admits with Carta Porte (CP106). */
  private static final Set<String> OBJETO_IMP = Set.of("01", "02", "03", "04", "05");

  /** The service keys of an ingreso with Carta Porte (CP109). */
  static final Set<String> SERVICIOS =
      Set.of(
          "78101500", "78101501", "78101502", "78101503", "78101600", "78101601", "78101602",
          "78101603", "78101604", "78101700", "78101701", "78101702", "78101703", "78101704",
          "78101705", "78101706", "78101800", "78101801", "78101802", "78101803", "78101804",
          "78101806", "78101807", "78101900", "78101901", "78101902", "78101903", "78101904",
          "78101905", "78102200", "78102201", "78102203", "78102204", "78102205", "78121603",
          "78141500", "78141501", "84121806", "92121800", "92121801", "92121802");

  /** The intermodal keys, which need more than one means of transport (CP110). */
  private static final Set<String> INTERMODAL =
      Set.of("78101900", "78101901", "78101902", "78101903", "78101904", "78101905");

  /** The transport nodes of Mercancias. */
  static final List<String> TRANSPORTES =
      List.of("Autotransporte", "TransporteMaritimo", "TransporteAereo", "TransporteFerroviario");

  /**
   * The ImpoExpo column of c_RegimenAduanero ({@code CatalogosCartaPorte31.xls}): the directions
   * each customs regime admits.
   */
  static final Map<String, Set<String>> REGIMENES_ADUANEROS =
      Map.of(
          "IMD", Set.of("Entrada"),
          "EXD", Set.of("Salida"),
          "ITR", Set.of("Entrada"),
          "ITE", Set.of("Entrada"),
          "ETR", Set.of("Salida"),
          "ETE", Set.of("Salida"),
          "DFI", Set.of("Salida", "Entrada"),
          "RFE", Set.of("Salida", "Entrada"),
          "RFS", Set.of("Salida", "Entrada"),
          "TRA", Set.of("Salida", "Entrada"));

  /** Attributes that go with TranspInternac "Sí" and not with "No" (CP119 to CP124). */
  private static final List<String> INTERNACIONAL =
      List.of("EntradaSalidaMerc", "PaisOrigenDestino", "ViaEntradaSalida");

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    List<Element> inComplemento = new ArrayList<>();
    for (Element element : everyCartaPorte(comprobante)) {
      if (inComplemento(element, comprobante)) {
        inComplemento.add(element);
      } else {
        findings.add(
            Finding.at(FindingCode.CCP_002, NodePaths.of(element))
                .withValues("cfdi:Complemento", parentName(element)));
      }
    }
    if (inComplemento.isEmpty()) {
      return findings;
    }
    for (int i = 1; i < inComplemento.size(); i++) {
      findings.add(
          Finding.at(FindingCode.CCP_002, NodePaths.of(inComplemento.get(i)))
              .withValues("1", String.valueOf(inComplemento.size())));
    }
    Element cartaPorte = inComplemento.getFirst();
    String tipo = comprobante.getAttribute("TipoDeComprobante").strip();
    if (!TIPOS_PERMITIDOS.contains(tipo)) {
      findings.add(
          Finding.at(FindingCode.CCP_001, NodePaths.of(cartaPorte)).withValues("I, T", tipo));
      return findings;
    }
    coexisting(comprobante, findings);
    comprobante(comprobante, tipo, findings);
    conceptos(comprobante, cartaPorte, tipo, findings);
    internacional(cartaPorte, findings);
    distancia(cartaPorte, findings);
    istmo(cartaPorte, findings);
    return findings;
  }

  /** CCP-003: only some complements may sit next to Carta Porte. */
  private static void coexisting(Element comprobante, List<Finding> findings) {
    for (Element complemento : CfdiElements.path(comprobante, "Complemento")) {
      for (Element child : CfdiElements.elementChildren(complemento)) {
        String namespace = child.getNamespaceURI();
        if (!SchemaValidator.CCP31_NS.equals(namespace) && !COEXISTING.contains(namespace)) {
          findings.add(
              Finding.at(FindingCode.CCP_003, NodePaths.of(child))
                  .withValues(null, child.getTagName()));
        }
      }
    }
  }

  /** CCP-004, CCP-006 and CCP-009: Moneda, receptor and UsoCFDI by type of comprobante. */
  private static void comprobante(Element comprobante, String tipo, List<Finding> findings) {
    String moneda = comprobante.getAttribute("Moneda").strip();
    boolean traslado = TRASLADO.equals(tipo);
    if (traslado ? !XXX.equals(moneda) : XXX.equals(moneda)) {
      findings.add(
          Finding.at(FindingCode.CCP_004, NodePaths.attribute(comprobante, "Moneda"))
              .withValues(traslado ? XXX : null, comprobante.getAttribute("Moneda")));
    }
    if (!traslado) {
      return;
    }
    String emisor =
        CfdiElements.path(comprobante, "Emisor").stream()
            .findFirst()
            .map(e -> e.getAttribute("Rfc").strip())
            .orElse("");
    // With comercio exterior the same check is CCE-003: report it once.
    boolean comercioExterior = ComercioExteriorRules.comercioExterior(comprobante).isPresent();
    for (Element receptor : CfdiElements.path(comprobante, "Receptor")) {
      if (!comercioExterior
          && !emisor.isEmpty()
          && !emisor.equals(receptor.getAttribute("Rfc").strip())) {
        findings.add(
            Finding.at(FindingCode.CCP_006, NodePaths.attribute(receptor, "Rfc"))
                .withValues(emisor, receptor.getAttribute("Rfc")));
      }
      if (!"S01".equals(receptor.getAttribute("UsoCFDI").strip())) {
        findings.add(
            Finding.at(FindingCode.CCP_009, NodePaths.attribute(receptor, "UsoCFDI"))
                .withValues("S01", receptor.getAttribute("UsoCFDI")));
      }
    }
  }

  /** CCP-005, CCP-007 and CCP-008: ObjetoImp and ClaveProdServ of the conceptos. */
  private static void conceptos(
      Element comprobante, Element cartaPorte, String tipo, List<Finding> findings) {
    List<Element> conceptos = CfdiElements.path(comprobante, "Conceptos", "Concepto");
    for (Element concepto : conceptos) {
      String objetoImp = concepto.getAttribute("ObjetoImp").strip();
      if (concepto.hasAttribute("ObjetoImp") && !OBJETO_IMP.contains(objetoImp)) {
        findings.add(
            Finding.at(FindingCode.CCP_005, NodePaths.attribute(concepto, "ObjetoImp"))
                .withValues("01, 02, 03, 04, 05", concepto.getAttribute("ObjetoImp")));
      }
    }
    if (!INGRESO.equals(tipo) || conceptos.isEmpty()) {
      return;
    }
    if (conceptos.stream().noneMatch(c -> SERVICIOS.contains(clave(c)))) {
      Element first = conceptos.getFirst();
      findings.add(
          Finding.at(FindingCode.CCP_007, NodePaths.attribute(first, "ClaveProdServ"))
              .withValues(null, first.getAttribute("ClaveProdServ")));
    }
    long transportes =
        children(cartaPorte, "Mercancias").stream()
            .flatMap(m -> TRANSPORTES.stream().flatMap(t -> children(m, t).stream()))
            .count();
    for (Element concepto : conceptos) {
      if (INTERMODAL.contains(clave(concepto)) && transportes < 2) {
        findings.add(
            Finding.at(FindingCode.CCP_008, NodePaths.attribute(concepto, "ClaveProdServ"))
                .withValues("2", String.valueOf(transportes)));
      }
    }
  }

  /** CCP-010 to CCP-012: the international transport attributes and customs regimes. */
  private static void internacional(Element cartaPorte, List<Finding> findings) {
    boolean internacional = SI.equals(cartaPorte.getAttribute("TranspInternac").strip());
    for (String attribute : INTERNACIONAL) {
      if (internacional && !cartaPorte.hasAttribute(attribute)) {
        findings.add(
            Finding.at(FindingCode.CCP_012, NodePaths.of(cartaPorte))
                .withValues(attribute, null));
      } else if (!internacional && cartaPorte.hasAttribute(attribute)) {
        findings.add(
            Finding.at(FindingCode.CCP_012, NodePaths.attribute(cartaPorte, attribute))
                .withValues(null, cartaPorte.getAttribute(attribute)));
      }
    }
    List<Element> regimenes = children(cartaPorte, "RegimenesAduaneros");
    if (!internacional) {
      for (Element element : regimenes) {
        findings.add(
            Finding.at(FindingCode.CCP_010, NodePaths.of(element))
                .withValues(SI, cartaPorte.getAttribute("TranspInternac")));
      }
      return;
    }
    if (!cartaPorte.hasAttribute("EntradaSalidaMerc")) {
      return;
    }
    String direccion = cartaPorte.getAttribute("EntradaSalidaMerc").strip();
    List<Element> claves =
        regimenes.stream().flatMap(r -> children(r, "RegimenAduaneroCCP").stream()).toList();
    if (claves.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.CCP_011, NodePaths.of(cartaPorte))
              .withValues("RegimenAduanero", null));
    }
    for (Element clave : claves) {
      Set<String> direcciones =
          REGIMENES_ADUANEROS.get(clave.getAttribute("RegimenAduanero").strip());
      if (direcciones != null && !direcciones.contains(direccion)) {
        findings.add(
            Finding.at(FindingCode.CCP_011, NodePaths.attribute(clave, "RegimenAduanero"))
                .withValues(admitting(direccion), clave.getAttribute("RegimenAduanero")));
      }
    }
  }

  /**
   * CCP-013 and CCP-014: TotalDistRec goes with autotransporte or ferroviario and is the sum of
   * the DistanciaRecorrida of the destinations.
   */
  private static void distancia(Element cartaPorte, List<Finding> findings) {
    boolean required =
        children(cartaPorte, "Mercancias").stream()
            .anyMatch(
                m ->
                    !children(m, "Autotransporte").isEmpty()
                        || !children(m, "TransporteFerroviario").isEmpty());
    if (required && !cartaPorte.hasAttribute("TotalDistRec")) {
      findings.add(
          Finding.at(FindingCode.CCP_013, NodePaths.of(cartaPorte))
              .withValues("TotalDistRec", null));
      return;
    }
    if (!required && cartaPorte.hasAttribute("TotalDistRec")) {
      findings.add(
          Finding.at(FindingCode.CCP_013, NodePaths.attribute(cartaPorte, "TotalDistRec"))
              .withValues(null, cartaPorte.getAttribute("TotalDistRec")));
      return;
    }
    Optional<BigDecimal> total = AmountRules.amount(cartaPorte, "TotalDistRec");
    if (total.isEmpty()) {
      return;
    }
    BigDecimal sum = BigDecimal.ZERO;
    for (Element ubicacion : ubicaciones(cartaPorte)) {
      if ("Destino".equals(ubicacion.getAttribute("TipoUbicacion").strip())) {
        if (ubicacion.hasAttribute("DistanciaRecorrida")) {
          Optional<BigDecimal> distancia = AmountRules.amount(ubicacion, "DistanciaRecorrida");
          if (distancia.isEmpty()) {
            return;
          }
          sum = sum.add(distancia.get());
        }
      }
    }
    if (total.get().compareTo(sum) != 0) {
      findings.add(
          Finding.at(FindingCode.CCP_014, NodePaths.attribute(cartaPorte, "TotalDistRec"))
              .withValues(sum.toPlainString(), cartaPorte.getAttribute("TotalDistRec")));
    }
  }

  /** CCP-015: UbicacionPoloOrigen and UbicacionPoloDestino go only with RegistroISTMO. */
  private static void istmo(Element cartaPorte, List<Finding> findings) {
    boolean istmo = cartaPorte.hasAttribute("RegistroISTMO");
    for (String attribute : List.of("UbicacionPoloOrigen", "UbicacionPoloDestino")) {
      if (istmo && !cartaPorte.hasAttribute(attribute)) {
        findings.add(
            Finding.at(FindingCode.CCP_015, NodePaths.of(cartaPorte)).withValues(attribute, null));
      } else if (!istmo && cartaPorte.hasAttribute(attribute)) {
        findings.add(
            Finding.at(FindingCode.CCP_015, NodePaths.attribute(cartaPorte, attribute))
                .withValues(null, cartaPorte.getAttribute(attribute)));
      }
    }
  }

  /** The customs regimes whose ImpoExpo admits {@code direccion}, sorted and comma separated. */
  static String admitting(String direccion) {
    return REGIMENES_ADUANEROS.entrySet().stream()
        .filter(e -> e.getValue().contains(direccion))
        .map(Map.Entry::getKey)
        .sorted()
        .collect(Collectors.joining(", "));
  }

  private static String clave(Element concepto) {
    return concepto.getAttribute("ClaveProdServ").strip();
  }

  /** The {@code cartaporte31:<localName>} children of {@code parent}. */
  static List<Element> children(Element parent, String localName) {
    return CfdiElements.children(parent, SchemaValidator.CCP31_NS, localName);
  }

  /** The Ubicacion nodes of the complement. */
  static List<Element> ubicaciones(Element cartaPorte) {
    return children(cartaPorte, "Ubicaciones").stream()
        .flatMap(u -> children(u, "Ubicacion").stream())
        .toList();
  }

  /** The first Carta Porte 3.1 complement in the comprobante's cfdi:Complemento, if any. */
  static Optional<Element> cartaPorte(Element comprobante) {
    for (Element complemento : CfdiElements.path(comprobante, "Complemento")) {
      List<Element> found = children(complemento, "CartaPorte");
      if (!found.isEmpty()) {
        return Optional.of(found.getFirst());
      }
    }
    return Optional.empty();
  }

  /** Every cartaporte31:CartaPorte of the document outside the addenda, in document order. */
  private static List<Element> everyCartaPorte(Element comprobante) {
    List<Element> found = new ArrayList<>();
    NodeList nodes = comprobante.getElementsByTagNameNS(SchemaValidator.CCP31_NS, "CartaPorte");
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
}
