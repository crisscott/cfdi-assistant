package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.NodePaths;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.w3c.dom.Element;

/**
 * Rules of the means of transport and the FiguraTransporte of the Carta Porte 3.1 complement
 * ({@code CCP-050} to {@code CCP-060}, and {@code CCP-026} to {@code CCP-028} for the addresses
 * of the figuras), backed by {@code docs/anexo20/fragmentos/carta-porte-transporte.md}. The l_RFC
 * checks are left out, and so are the c_Colonia and c_CodigoPostal checks.
 */
public final class CartaPorteTransporteRules {

  private static final String SI = "Sí";
  private static final String MEX = "MEX";
  private static final String OPERADOR = "01";
  private static final String FERRI = "CM011";
  private static final BigDecimal KG_POR_TONELADA = BigDecimal.valueOf(1000);

  /** c_ConfigAutotransporte keys whose "Remolque" column is 1: they need Remolques. */
  static final Set<String> REMOLQUE_OBLIGATORIO =
      Set.of(
          "C2R2", "C3R2", "C2R3", "C3R3", "T2S1", "T2S2", "T2S3", "T3S1", "T3S2", "T3S3",
          "T2S1R2", "T2S2R2", "T2S1R3", "T3S1R2", "T3S1R3", "T3S2R2", "T3S2R3", "T3S2R4",
          "T2S2S2", "T3S2S2", "T3S3S2");

  /** c_ConfigAutotransporte keys whose "Remolque" column is "0, 1": Remolques is optional. */
  static final Set<String> REMOLQUE_OPCIONAL = Set.of("VL", "OTROEVGP");

  /** c_TipoDeServicio keys whose "Contenedor" column is 1: their cars carry containers. */
  static final Set<String> SERVICIOS_CONTENEDOR = Set.of("TS02", "TS04");

  /** Contenedor attributes that go only with a ferry (CP186). */
  private static final List<String> FERRI_ATTRIBUTES =
      List.of("IdCCPRelacionado", "PlacaVMCCP", "FechaCertificacionCCP");

  /** Contenedor attributes that go with every container but a ferry (CP186). */
  private static final List<String> CONTENEDOR_ATTRIBUTES =
      List.of("MatriculaContenedor", "NumPrecinto");

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    Optional<Element> found = CartaPorteRules.cartaPorte(comprobante);
    if (found.isEmpty()
        || !CartaPorteRules.TIPOS_PERMITIDOS.contains(
            comprobante.getAttribute("TipoDeComprobante").strip())) {
      return findings;
    }
    Element cartaPorte = found.get();
    List<Element> mercancias = CartaPorteRules.children(cartaPorte, "Mercancias");
    boolean peligroso =
        mercancias.stream()
            .flatMap(m -> CartaPorteRules.children(m, "Mercancia").stream())
            .anyMatch(m -> SI.equals(m.getAttribute("MaterialPeligroso").strip()));
    boolean autotransporte = false;
    for (Element nodo : mercancias) {
      for (Element auto : CartaPorteRules.children(nodo, "Autotransporte")) {
        autotransporte = true;
        autotransporte(auto, peligroso, findings);
      }
      for (Element maritimo : CartaPorteRules.children(nodo, "TransporteMaritimo")) {
        maritimo(maritimo, findings);
      }
      for (Element aereo : CartaPorteRules.children(nodo, "TransporteAereo")) {
        aereo(aereo, findings);
      }
      for (Element ferroviario : CartaPorteRules.children(nodo, "TransporteFerroviario")) {
        ferroviario(ferroviario, findings);
      }
    }
    figuras(cartaPorte, autotransporte, findings);
    return findings;
  }

  /** CCP-050 and CCP-051: environmental insurance and trailers of road transport. */
  private static void autotransporte(Element auto, boolean peligroso, List<Finding> findings) {
    for (Element seguros : CartaPorteRules.children(auto, "Seguros")) {
      onlyWith(seguros, "AseguraMedAmbiente", peligroso, FindingCode.CCP_050, findings);
      onlyWith(
          seguros,
          "PolizaMedAmbiente",
          seguros.hasAttribute("AseguraMedAmbiente"),
          FindingCode.CCP_050,
          findings);
    }
    List<Element> remolques = CartaPorteRules.children(auto, "Remolques");
    for (Element vehiculo : CartaPorteRules.children(auto, "IdentificacionVehicular")) {
      String config = vehiculo.getAttribute("ConfigVehicular").strip();
      if (REMOLQUE_OBLIGATORIO.contains(config) && remolques.isEmpty()) {
        findings.add(
            Finding.at(FindingCode.CCP_051, NodePaths.of(auto))
                .withValues("cartaporte31:Remolques", config));
      } else if (!REMOLQUE_OBLIGATORIO.contains(config) && !REMOLQUE_OPCIONAL.contains(config)) {
        for (Element remolque : remolques) {
          findings.add(
              Finding.at(FindingCode.CCP_051, NodePaths.of(remolque))
                  .withValues(null, config));
        }
      }
    }
  }

  /** CCP-052 and CCP-053: the navigation permit and the containers of sea transport. */
  private static void maritimo(Element maritimo, List<Finding> findings) {
    onlyWith(
        maritimo,
        "PermisoTempNavegacion",
        !MEX.equals(maritimo.getAttribute("NacionalidadEmbarc").strip()),
        FindingCode.CCP_052,
        findings);
    for (Element contenedor : CartaPorteRules.children(maritimo, "Contenedor")) {
      boolean ferri = FERRI.equals(contenedor.getAttribute("TipoContenedor").strip());
      for (String attribute : CONTENEDOR_ATTRIBUTES) {
        onlyWith(contenedor, attribute, !ferri, FindingCode.CCP_053, findings);
      }
      for (String attribute : FERRI_ATTRIBUTES) {
        onlyWith(contenedor, attribute, ferri, FindingCode.CCP_053, findings);
      }
      if (!ferri) {
        for (Element remolques : CartaPorteRules.children(contenedor, "RemolquesCCP")) {
          findings.add(
              Finding.at(FindingCode.CCP_053, NodePaths.of(remolques))
                  .withValues(null, remolques.getTagName()));
        }
      }
    }
  }

  /** CCP-054: the foreign tax id and residence of the shipper of air transport. */
  private static void aereo(Element aereo, List<Finding> findings) {
    if (!aereo.hasAttribute("RFCEmbarcador") && !aereo.hasAttribute("NumRegIdTribEmbarc")) {
      findings.add(
          Finding.at(FindingCode.CCP_054, NodePaths.of(aereo))
              .withValues("NumRegIdTribEmbarc", null));
    }
    if (aereo.hasAttribute("NumRegIdTribEmbarc") && !aereo.hasAttribute("ResidenciaFiscalEmbarc")) {
      findings.add(
          Finding.at(FindingCode.CCP_054, NodePaths.of(aereo))
              .withValues("ResidenciaFiscalEmbarc", null));
    }
    notMex(aereo, "NumRegIdTribEmbarc", "ResidenciaFiscalEmbarc", FindingCode.CCP_054, findings);
  }

  /** CCP-055 and CCP-056: the containers of the cars and their net tonnes. */
  private static void ferroviario(Element ferroviario, List<Finding> findings) {
    boolean contenedores =
        SERVICIOS_CONTENEDOR.contains(ferroviario.getAttribute("TipoDeServicio").strip());
    for (Element carro : CartaPorteRules.children(ferroviario, "Carro")) {
      List<Element> found = CartaPorteRules.children(carro, "Contenedor");
      if (contenedores && found.isEmpty()) {
        findings.add(
            Finding.at(FindingCode.CCP_056, NodePaths.of(carro))
                .withValues("cartaporte31:Contenedor", null));
      } else if (!contenedores) {
        for (Element contenedor : found) {
          findings.add(
              Finding.at(FindingCode.CCP_056, NodePaths.of(contenedor))
                  .withValues(null, ferroviario.getAttribute("TipoDeServicio")));
        }
      }
      if (!found.isEmpty()) {
        toneladas(carro, found, findings);
      }
    }
  }

  /** CCP-055: the net tonnes of a car are the net kilograms of its containers over 1000. */
  private static void toneladas(Element carro, List<Element> contenedores, List<Finding> findings) {
    BigDecimal kilos = BigDecimal.ZERO;
    for (Element contenedor : contenedores) {
      Optional<BigDecimal> peso = AmountRules.amount(contenedor, "PesoNetoMercancia");
      if (peso.isEmpty()) {
        return;
      }
      kilos = kilos.add(peso.get());
    }
    BigDecimal toneladas = kilos.divide(KG_POR_TONELADA).stripTrailingZeros();
    Optional<BigDecimal> netas = AmountRules.amount(carro, "ToneladasNetasCarro");
    if (netas.isPresent() && netas.get().compareTo(toneladas) != 0) {
      findings.add(
          Finding.at(FindingCode.CCP_055, NodePaths.attribute(carro, "ToneladasNetasCarro"))
              .withValues(
                  toneladas.setScale(Math.max(3, toneladas.scale())).toPlainString(),
                  carro.getAttribute("ToneladasNetasCarro")));
    }
  }

  /**
   * CCP-057 to CCP-060, and CCP-026 to CCP-028: the operator of road transport and the data of
   * each figura.
   */
  private static void figuras(
      Element cartaPorte, boolean autotransporte, List<Finding> findings) {
    List<Element> figuras =
        CartaPorteRules.children(cartaPorte, "FiguraTransporte").stream()
            .flatMap(f -> CartaPorteRules.children(f, "TiposFigura").stream())
            .toList();
    boolean operador =
        figuras.stream().anyMatch(f -> OPERADOR.equals(f.getAttribute("TipoFigura").strip()));
    if (autotransporte && !operador) {
      findings.add(
          Finding.at(FindingCode.CCP_057, NodePaths.of(cartaPorte))
              .withValues("TipoFigura 01", null));
    }
    for (Element figura : figuras) {
      String tipo = figura.getAttribute("TipoFigura").strip();
      onlyWith(figura, "NumLicencia", OPERADOR.equals(tipo), FindingCode.CCP_058, findings);
      if (!figura.hasAttribute("RFCFigura")) {
        onlyWith(figura, "NumRegIdTribFigura", true, FindingCode.CCP_059, findings);
      }
      onlyWith(
          figura,
          "ResidenciaFiscalFigura",
          figura.hasAttribute("NumRegIdTribFigura"),
          FindingCode.CCP_059,
          findings);
      notMex(
          figura, "NumRegIdTribFigura", "ResidenciaFiscalFigura", FindingCode.CCP_059, findings);
      List<Element> partes = CartaPorteRules.children(figura, "PartesTransporte");
      boolean requierePartes = "02".equals(tipo) || "03".equals(tipo);
      if (requierePartes && partes.isEmpty()) {
        findings.add(
            Finding.at(FindingCode.CCP_060, NodePaths.of(figura))
                .withValues("cartaporte31:PartesTransporte", tipo));
      } else if (!requierePartes) {
        for (Element parte : partes) {
          findings.add(
              Finding.at(FindingCode.CCP_060, NodePaths.of(parte)).withValues(null, tipo));
        }
      }
      for (Element domicilio : CartaPorteRules.children(figura, "Domicilio")) {
        CartaPorteUbicacionRules.keys(domicilio, findings);
      }
    }
  }

  /** With a foreign tax id, its country of residence is other than MEX. */
  private static void notMex(
      Element element,
      String numRegIdTrib,
      String residencia,
      FindingCode code,
      List<Finding> findings) {
    if (element.hasAttribute(numRegIdTrib)
        && MEX.equals(element.getAttribute(residencia).strip())) {
      findings.add(
          Finding.at(code, NodePaths.attribute(element, residencia))
              .withValues(null, element.getAttribute(residencia)));
    }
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
}
