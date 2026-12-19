package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.w3c.dom.Element;

/**
 * Rules of the Mercancias of the Carta Porte 3.1 complement ({@code CCP-029} to {@code CCP-049}),
 * backed by {@code docs/anexo20/fragmentos/carta-porte-mercancias.md}. The parts of NumPedimento
 * are checked like those of NumeroPedimento ({@code ADUANA-001} to {@code ADUANA-004}); the l_RFC
 * check of RFCImpo is left out.
 */
public final class CartaPorteMercanciaRules {

  private static final String SI = "Sí";
  private static final String ENTRADA = "Entrada";
  private static final String SALIDA = "Salida";
  private static final String PEDIMENTO = "01";
  private static final String OTRA_MATERIA = "05";
  private static final String MARITIMO = "TransporteMaritimo";
  private static final String FERROVIARIO = "TransporteFerroviario";
  private static final String AUTOTRANSPORTE = "Autotransporte";
  private static final String AEREO = "TransporteAereo";

  /** Concepto keys of a traslado whose mercancias need GuiasIdentificacion (CP177). */
  private static final Set<String> CLAVES_GUIAS = Set.of("31181701", "24112700");

  /** The c_SectorCOFEPRIS attributes that each sector requires (CP159 to CP163). */
  static final Map<String, Set<String>> COFEPRIS =
      Map.of(
          "01", Set.of("DenominacionGenericaProd", "DenominacionDistintivaProd", "Fabricante",
              "FechaCaducidad", "LoteMedicamento", "FormaFarmaceutica", "CondicionesEspTransp",
              "RegistroSanitarioFolioAutorizacion"),
          "02", Set.of("NombreIngredienteActivo", "NomQuimico", "Fabricante", "FechaCaducidad",
              "LoteMedicamento", "FormaFarmaceutica", "CondicionesEspTransp"),
          "03", Set.of("DenominacionGenericaProd", "DenominacionDistintivaProd", "Fabricante",
              "FechaCaducidad", "LoteMedicamento", "FormaFarmaceutica", "CondicionesEspTransp",
              "RegistroSanitarioFolioAutorizacion"),
          "04", Set.of("NomQuimico", "NumCAS"),
          "05", Set.of("NombreIngredienteActivo", "NumRegSanPlagCOFEPRIS", "DatosFabricante",
              "DatosFormulador", "DatosMaquilador", "UsoAutorizado"));

  /** Every attribute of {@link #COFEPRIS}, in a fixed order for the findings. */
  private static final List<String> COFEPRIS_ATTRIBUTES =
      List.of("NombreIngredienteActivo", "NomQuimico", "DenominacionGenericaProd",
          "DenominacionDistintivaProd", "Fabricante", "FechaCaducidad", "LoteMedicamento",
          "FormaFarmaceutica", "CondicionesEspTransp", "RegistroSanitarioFolioAutorizacion",
          "NumCAS", "NumRegSanPlagCOFEPRIS", "DatosFabricante", "DatosFormulador",
          "DatosMaquilador", "UsoAutorizado");

  /** The sectors that require each import attribute when goods come in (CP164 to CP166). */
  private static final Map<String, Set<String>> IMPORTACION =
      Map.of(
          "PermisoImportacion", Set.of("01", "02", "03"),
          "FolioImpoVUCEM", Set.of("01", "02", "04", "05"),
          "RazonSocialEmpImp", Set.of("04"));

  private static final List<String> IMPORTACION_ATTRIBUTES =
      List.of("PermisoImportacion", "FolioImpoVUCEM", "RazonSocialEmpImp");

  /**
   * The "Material Peligroso" column of c_ClaveProdServCP ({@code CatalogosCartaPorte31.xls}) for
   * the keys where it is 1 or 0,1; every other key has 0.
   */
  static final Map<String, String> MATERIAL_PELIGROSO = materialPeligroso();

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    Optional<Element> found = CartaPorteRules.cartaPorte(comprobante);
    String tipo = comprobante.getAttribute("TipoDeComprobante").strip();
    if (found.isEmpty() || !CartaPorteRules.TIPOS_PERMITIDOS.contains(tipo)) {
      return findings;
    }
    Element cartaPorte = found.get();
    boolean internacional = SI.equals(cartaPorte.getAttribute("TranspInternac").strip());
    String direccion = internacional ? cartaPorte.getAttribute("EntradaSalidaMerc").strip() : "";
    LocalDate fecha = ConceptoRules.date(comprobante.getAttribute("Fecha").strip());
    Set<String> origenes = ids(cartaPorte, "Origen");
    Set<String> destinos = ids(cartaPorte, "Destino");
    for (Element mercancias : CartaPorteRules.children(cartaPorte, "Mercancias")) {
      Set<String> transportes = new LinkedHashSet<>();
      for (String transporte : CartaPorteRules.TRANSPORTES) {
        if (!CartaPorteRules.children(mercancias, transporte).isEmpty()) {
          transportes.add(transporte);
        }
      }
      List<Element> items = CartaPorteRules.children(mercancias, "Mercancia");
      totals(mercancias, items, transportes, findings);
      for (Element mercancia : items) {
        peligroso(mercancia, findings);
        cofepris(mercancia, internacional && ENTRADA.equals(direccion), findings);
        if (transportes.contains(AEREO) && !mercancia.hasAttribute("ValorMercancia")) {
          findings.add(
              Finding.at(FindingCode.CCP_039, NodePaths.of(mercancia))
                  .withValues("ValorMercancia", null));
        }
        if (mercancia.hasAttribute("ValorMercancia") && !mercancia.hasAttribute("Moneda")) {
          findings.add(
              Finding.at(FindingCode.CCP_039, NodePaths.of(mercancia))
                  .withValues("Moneda", null));
        }
        onlyWith(mercancia, "TipoMateria", internacional, FindingCode.CCP_040, findings);
        onlyWith(
            mercancia,
            "DescripcionMateria",
            OTRA_MATERIA.equals(mercancia.getAttribute("TipoMateria").strip()),
            FindingCode.CCP_040,
            findings);
        documentacion(mercancia, internacional, direccion, fecha, findings);
        cantidadTransporta(mercancia, origenes, destinos, transportes.size() > 1, findings);
        detalle(mercancia, transportes.contains(MARITIMO), findings);
      }
      guias(comprobante, tipo, items, findings);
    }
    return findings;
  }

  /** CCP-029 to CCP-033: the transport node and the totals of the Mercancias node. */
  private static void totals(
      Element mercancias, List<Element> items, Set<String> transportes, List<Finding> findings) {
    if (transportes.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.CCP_029, NodePaths.of(mercancias))
              .withValues(String.join(", ", CartaPorteRules.TRANSPORTES), null));
    }
    List<BigDecimal> brutos = new ArrayList<>();
    if (transportes.contains(AUTOTRANSPORTE)
        || transportes.contains(AEREO)
        || transportes.contains(FERROVIARIO)) {
      sum(items.stream().map(m -> AmountRules.amount(m, "PesoEnKg")).toList())
          .ifPresent(brutos::add);
    }
    if (transportes.contains(MARITIMO)) {
      sum(detalles(items, "PesoBruto")).ifPresent(brutos::add);
    }
    compare(mercancias, "PesoBrutoTotal", brutos, FindingCode.CCP_030, findings);
    List<BigDecimal> netos = new ArrayList<>();
    if (transportes.contains(MARITIMO)) {
      sum(detalles(items, "PesoNeto")).ifPresent(netos::add);
    }
    if (transportes.contains(FERROVIARIO)) {
      List<Optional<BigDecimal>> carros =
          CartaPorteRules.children(mercancias, FERROVIARIO).stream()
              .flatMap(f -> CartaPorteRules.children(f, "Carro").stream())
              .map(c -> AmountRules.amount(c, "ToneladasNetasCarro"))
              .toList();
      sum(carros).ifPresent(netos::add);
    }
    if (!netos.isEmpty() && !mercancias.hasAttribute("PesoNetoTotal")) {
      findings.add(
          Finding.at(FindingCode.CCP_031, NodePaths.of(mercancias))
              .withValues(netos.getFirst().toPlainString(), null));
    } else {
      compare(mercancias, "PesoNetoTotal", netos, FindingCode.CCP_031, findings);
    }
    if (!transportes.contains(AUTOTRANSPORTE)
        && mercancias.hasAttribute("LogisticaInversaRecoleccionDevolucion")) {
      findings.add(
          Finding.at(
                  FindingCode.CCP_032,
                  NodePaths.attribute(mercancias, "LogisticaInversaRecoleccionDevolucion"))
              .withValues(null, mercancias.getAttribute("LogisticaInversaRecoleccionDevolucion")));
    }
    String total = mercancias.getAttribute("NumTotalMercancias").strip();
    if (total.matches("[0-9]+") && Integer.parseInt(total) != items.size()) {
      findings.add(
          Finding.at(FindingCode.CCP_033, NodePaths.attribute(mercancias, "NumTotalMercancias"))
              .withValues(
                  String.valueOf(items.size()), mercancias.getAttribute("NumTotalMercancias")));
    }
  }

  /** The {@code attribute} of the DetalleMercancia of every mercancia; empty if one has none. */
  private static List<Optional<BigDecimal>> detalles(List<Element> items, String attribute) {
    List<Optional<BigDecimal>> values = new ArrayList<>();
    for (Element mercancia : items) {
      List<Element> detalle = CartaPorteRules.children(mercancia, "DetalleMercancia");
      values.add(
          detalle.isEmpty() ? Optional.empty() : AmountRules.amount(detalle.getFirst(), attribute));
    }
    return values;
  }

  /** The sum of {@code values}, or empty if any of them is missing or not a number. */
  private static Optional<BigDecimal> sum(List<Optional<BigDecimal>> values) {
    BigDecimal total = BigDecimal.ZERO;
    for (Optional<BigDecimal> value : values) {
      if (value.isEmpty()) {
        return Optional.empty();
      }
      total = total.add(value.get());
    }
    return Optional.of(total);
  }

  /** Reports {@code attribute} when it equals none of the {@code expected} sums. */
  private static void compare(
      Element element,
      String attribute,
      List<BigDecimal> expected,
      FindingCode code,
      List<Finding> findings) {
    Optional<BigDecimal> value = AmountRules.amount(element, attribute);
    if (expected.isEmpty() || value.isEmpty()) {
      return;
    }
    if (expected.stream().noneMatch(e -> e.compareTo(value.get()) == 0)) {
      findings.add(
          Finding.at(code, NodePaths.attribute(element, attribute))
              .withValues(expected.getFirst().toPlainString(), element.getAttribute(attribute)));
    }
  }

  /** CCP-034 to CCP-036: MaterialPeligroso, CveMaterialPeligroso and Embalaje. */
  private static void peligroso(Element mercancia, List<Finding> findings) {
    String clave = mercancia.getAttribute("BienesTransp").strip();
    onlyWith(
        mercancia,
        "MaterialPeligroso",
        MATERIAL_PELIGROSO.containsKey(clave),
        FindingCode.CCP_034,
        findings);
    onlyWith(
        mercancia,
        "CveMaterialPeligroso",
        SI.equals(mercancia.getAttribute("MaterialPeligroso").strip()),
        FindingCode.CCP_035,
        findings);
    onlyWith(
        mercancia,
        "Embalaje",
        mercancia.hasAttribute("CveMaterialPeligroso"),
        FindingCode.CCP_036,
        findings);
  }

  /** CCP-037 and CCP-038: the attributes of the COFEPRIS sector and of its imports. */
  private static void cofepris(Element mercancia, boolean entrada, List<Finding> findings) {
    String sector = mercancia.getAttribute("SectorCOFEPRIS").strip();
    Set<String> required = COFEPRIS.getOrDefault(sector, Set.of());
    for (String attribute : COFEPRIS_ATTRIBUTES) {
      onlyWith(mercancia, attribute, required.contains(attribute), FindingCode.CCP_037, findings);
    }
    for (String attribute : IMPORTACION_ATTRIBUTES) {
      onlyWith(
          mercancia,
          attribute,
          entrada && IMPORTACION.get(attribute).contains(sector),
          FindingCode.CCP_038,
          findings);
    }
  }

  /** CCP-041 to CCP-045 and ADUANA-001 to ADUANA-004: the customs documents. */
  private static void documentacion(
      Element mercancia,
      boolean internacional,
      String direccion,
      LocalDate fecha,
      List<Finding> findings) {
    List<Element> documentos = CartaPorteRules.children(mercancia, "DocumentacionAduanera");
    if (internacional && ENTRADA.equals(direccion) && documentos.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.CCP_041, NodePaths.of(mercancia))
              .withValues("cartaporte31:DocumentacionAduanera", null));
    }
    for (Element documento : documentos) {
      // Without EntradaSalidaMerc an international transport is already CCP-012.
      if (!internacional) {
        findings.add(
            Finding.at(FindingCode.CCP_041, NodePaths.of(documento))
                .withValues(null, documento.getTagName()));
        continue;
      }
      String tipo = documento.getAttribute("TipoDocumento").strip();
      if (SALIDA.equals(direccion) && PEDIMENTO.equals(tipo)) {
        findings.add(
            Finding.at(FindingCode.CCP_042, NodePaths.attribute(documento, "TipoDocumento"))
                .withValues(null, documento.getAttribute("TipoDocumento")));
      }
      onlyWith(
          documento,
          "NumPedimento",
          ENTRADA.equals(direccion) && PEDIMENTO.equals(tipo),
          FindingCode.CCP_043,
          findings);
      if (documento.hasAttribute("NumPedimento")) {
        ConceptoRules.parts(
            documento.getAttribute("NumPedimento"),
            NodePaths.attribute(documento, "NumPedimento"),
            fecha,
            findings);
      }
      onlyWith(
          documento, "IdentDocAduanero", !PEDIMENTO.equals(tipo), FindingCode.CCP_044, findings);
      onlyWith(
          documento,
          "RFCImpo",
          documento.hasAttribute("NumPedimento"),
          FindingCode.CCP_045,
          findings);
    }
  }

  /** CCP-046: a traslado of packaging or pallets identifies them with GuiasIdentificacion. */
  private static void guias(
      Element comprobante, String tipo, List<Element> items, List<Finding> findings) {
    if (!"T".equals(tipo)) {
      return;
    }
    List<Element> conceptos =
        CfdiElements.path(comprobante, "Conceptos", "Concepto").stream()
            .filter(c -> CLAVES_GUIAS.contains(c.getAttribute("ClaveProdServ").strip()))
            .toList();
    boolean guias =
        items.stream().anyMatch(m -> !CartaPorteRules.children(m, "GuiasIdentificacion").isEmpty());
    if (!conceptos.isEmpty() && !guias && !items.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.CCP_046, NodePaths.of(items.getFirst()))
              .withValues(
                  "cartaporte31:GuiasIdentificacion",
                  conceptos.getFirst().getAttribute("ClaveProdServ")));
    }
  }

  /** CCP-047 and CCP-048: the ubicaciones and transport keys of CantidadTransporta. */
  private static void cantidadTransporta(
      Element mercancia,
      Set<String> origenes,
      Set<String> destinos,
      boolean intermodal,
      List<Finding> findings) {
    for (Element cantidad : CartaPorteRules.children(mercancia, "CantidadTransporta")) {
      id(cantidad, "IDOrigen", origenes, findings);
      id(cantidad, "IDDestino", destinos, findings);
      onlyWith(cantidad, "CvesTransporte", intermodal, FindingCode.CCP_048, findings);
    }
  }

  private static void id(
      Element cantidad, String attribute, Set<String> ids, List<Finding> findings) {
    String value = cantidad.getAttribute(attribute).strip();
    if (!ids.contains(value)) {
      findings.add(
          Finding.at(FindingCode.CCP_047, NodePaths.attribute(cantidad, attribute))
              .withValues(
                  ids.isEmpty() ? null : String.join(", ", ids), cantidad.getAttribute(attribute)));
    }
  }

  /** CCP-049: DetalleMercancia goes with maritime transport and only then. */
  private static void detalle(Element mercancia, boolean maritimo, List<Finding> findings) {
    List<Element> detalle = CartaPorteRules.children(mercancia, "DetalleMercancia");
    if (maritimo && detalle.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.CCP_049, NodePaths.of(mercancia))
              .withValues("cartaporte31:DetalleMercancia", null));
    } else if (!maritimo) {
      for (Element element : detalle) {
        findings.add(
            Finding.at(FindingCode.CCP_049, NodePaths.of(element))
                .withValues(null, element.getTagName()));
      }
    }
  }

  /** The IDUbicacion of the ubicaciones of {@code tipo}, in document order. */
  private static Set<String> ids(Element cartaPorte, String tipo) {
    return CartaPorteRules.ubicaciones(cartaPorte).stream()
        .filter(u -> tipo.equals(u.getAttribute("TipoUbicacion").strip()))
        .filter(u -> u.hasAttribute("IDUbicacion"))
        .map(u -> u.getAttribute("IDUbicacion").strip())
        .collect(Collectors.toCollection(LinkedHashSet::new));
  }

  /** Reports {@code attribute} missing when {@code required}, or present when it is not. */
  private static void onlyWith(
      Element element,
      String attribute,
      boolean required,
      FindingCode code,
      List<Finding> findings) {
    if (required && !element.hasAttribute(attribute)) {
      findings.add(Finding.at(code, NodePaths.of(element)).withValues(attribute, null));
    } else if (!required && element.hasAttribute(attribute)) {
      findings.add(
          Finding.at(code, NodePaths.attribute(element, attribute))
              .withValues(null, element.getAttribute(attribute)));
    }
  }

  private static Map<String, String> materialPeligroso() {
    Map<String, String> map = new HashMap<>();
    for (String line : Catalogs.lines("c_ClaveProdServCP_MaterialPeligroso.txt")) {
      String[] fields = line.split(" ", 2);
      map.put(fields[0], fields[1]);
    }
    return Map.copyOf(map);
  }
}
