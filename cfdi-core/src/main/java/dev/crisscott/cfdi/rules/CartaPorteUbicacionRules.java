package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.NodePaths;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.w3c.dom.Element;

/**
 * Rules of the Ubicaciones of the Carta Porte 3.1 complement ({@code CCP-016} to {@code CCP-028}),
 * backed by {@code docs/anexo20/fragmentos/carta-porte-ubicaciones.md}, and the Colonia and
 * CodigoPostal of its addresses ({@code CCP-061} and {@code CCP-062}, see {@link PostalCodes}).
 * The l_RFC check is left out.
 */
public final class CartaPorteUbicacionRules {

  private static final String ORIGEN = "Origen";
  private static final String DESTINO = "Destino";
  private static final String MEX = "MEX";
  private static final String FOREIGN_RFC = ForeignRules.FOREIGN_RFC;
  private static final String EXTRANJERA = "Extranjera";
  private static final String INTERMEDIA = "02";
  private static final int DESTINOS_FERROVIARIO = 5;

  /** The station transport key (c_Estaciones "Clave transporte") of each transport node. */
  private static final Map<String, String> CLAVES_TRANSPORTE =
      Map.of("TransporteMaritimo", "02", "TransporteAereo", "03", "TransporteFerroviario", "04");

  /** A station of c_Estaciones ({@code CatalogosCartaPorte31.xls}). */
  record Estacion(String transporte, String descripcion) {
    boolean extranjera() {
      return EXTRANJERA.equals(descripcion);
    }
  }

  /** c_Estaciones by "Clave identificación". */
  static final Map<String, Estacion> ESTACIONES = estaciones();

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    Optional<Element> found = CartaPorteRules.cartaPorte(comprobante);
    if (found.isEmpty()
        || !CartaPorteRules.TIPOS_PERMITIDOS.contains(
            comprobante.getAttribute("TipoDeComprobante").strip())) {
      return findings;
    }
    Element cartaPorte = found.get();
    Set<String> transportes = transportes(cartaPorte);
    List<Element> ubicaciones = CartaPorteRules.ubicaciones(cartaPorte);
    counts(cartaPorte, ubicaciones, transportes, findings);
    boolean cantidadTransporta =
        CartaPorteRules.children(cartaPorte, "Mercancias").stream()
            .flatMap(m -> CartaPorteRules.children(m, "Mercancia").stream())
            .anyMatch(m -> !CartaPorteRules.children(m, "CantidadTransporta").isEmpty());
    for (Element ubicacion : ubicaciones) {
      if (cantidadTransporta && !ubicacion.hasAttribute("IDUbicacion")) {
        findings.add(
            Finding.at(FindingCode.CCP_017, NodePaths.of(ubicacion))
                .withValues("IDUbicacion", null));
      }
      remitente(ubicacion, findings);
      estacion(ubicacion, transportes, findings);
      onlyWith(
          ubicacion,
          "NavegacionTrafico",
          transportes.contains("TransporteMaritimo"),
          FindingCode.CCP_022,
          findings);
      onlyWith(
          ubicacion,
          "DistanciaRecorrida",
          DESTINO.equals(ubicacion.getAttribute("TipoUbicacion").strip())
              && (transportes.contains("Autotransporte")
                  || transportes.contains("TransporteFerroviario")),
          FindingCode.CCP_024,
          findings);
      domicilio(ubicacion, transportes, findings);
    }
    return findings;
  }

  /** The transport nodes of the Mercancias, by local name. */
  private static Set<String> transportes(Element cartaPorte) {
    Set<String> found = new HashSet<>();
    for (Element mercancias : CartaPorteRules.children(cartaPorte, "Mercancias")) {
      for (String transporte : CartaPorteRules.TRANSPORTES) {
        if (!CartaPorteRules.children(mercancias, transporte).isEmpty()) {
          found.add(transporte);
        }
      }
    }
    return found;
  }

  /** CCP-016: the Origen and Destino ubicaciones each means of transport needs. */
  private static void counts(
      Element cartaPorte,
      List<Element> ubicaciones,
      Set<String> transportes,
      List<Finding> findings) {
    long origenes = count(ubicaciones, ORIGEN);
    long destinos = count(ubicaciones, DESTINO);
    String path =
        NodePaths.of(CartaPorteRules.children(cartaPorte, "Ubicaciones").stream()
            .findFirst()
            .orElse(cartaPorte));
    if (transportes.contains("TransporteFerroviario")) {
      if (origenes < 1) {
        findings.add(Finding.at(FindingCode.CCP_016, path).withValues("1 Origen", "0 Origen"));
      }
      if (destinos < DESTINOS_FERROVIARIO) {
        findings.add(
            Finding.at(FindingCode.CCP_016, path)
                .withValues(DESTINOS_FERROVIARIO + " Destino", destinos + " Destino"));
      }
    }
    boolean otros =
        transportes.contains("Autotransporte")
            || transportes.contains("TransporteMaritimo")
            || transportes.contains("TransporteAereo");
    if (otros && (origenes < 1 || destinos < 1)) {
      findings.add(
          Finding.at(FindingCode.CCP_016, path)
              .withValues(
                  "1 Origen, 1 Destino", origenes + " Origen, " + destinos + " Destino"));
    }
  }

  private static long count(List<Element> ubicaciones, String tipo) {
    return ubicaciones.stream()
        .filter(u -> tipo.equals(u.getAttribute("TipoUbicacion").strip()))
        .count();
  }

  /** CCP-018 and CCP-019: NumRegIdTrib and ResidenciaFiscal of a foreign sender or receiver. */
  private static void remitente(Element ubicacion, List<Finding> findings) {
    boolean extranjero =
        FOREIGN_RFC.equals(ubicacion.getAttribute("RFCRemitenteDestinatario").strip());
    onlyWith(ubicacion, "NumRegIdTrib", extranjero, FindingCode.CCP_018, findings);
    boolean numRegIdTrib = ubicacion.hasAttribute("NumRegIdTrib");
    onlyWith(ubicacion, "ResidenciaFiscal", numRegIdTrib, FindingCode.CCP_019, findings);
    if (numRegIdTrib && MEX.equals(ubicacion.getAttribute("ResidenciaFiscal").strip())) {
      findings.add(
          Finding.at(FindingCode.CCP_019, NodePaths.attribute(ubicacion, "ResidenciaFiscal"))
              .withValues(null, ubicacion.getAttribute("ResidenciaFiscal")));
    }
  }

  /** CCP-020, CCP-021 and CCP-023: NumEstacion, NombreEstacion and TipoEstacion. */
  private static void estacion(Element ubicacion, Set<String> transportes, List<Finding> findings) {
    Set<String> claves = new HashSet<>();
    for (String transporte : transportes) {
      Optional.ofNullable(CLAVES_TRANSPORTE.get(transporte)).ifPresent(claves::add);
    }
    boolean soloAutotransporte = claves.isEmpty();
    Estacion estacion = null;
    if (ubicacion.hasAttribute("NumEstacion")) {
      String clave = ubicacion.getAttribute("NumEstacion").strip();
      estacion = ESTACIONES.get(clave);
      if (soloAutotransporte) {
        findings.add(
            Finding.at(FindingCode.CCP_020, NodePaths.attribute(ubicacion, "NumEstacion"))
                .withValues(null, ubicacion.getAttribute("NumEstacion")));
      } else if (estacion != null && !claves.contains(estacion.transporte())) {
        findings.add(
            Finding.at(FindingCode.CCP_020, NodePaths.attribute(ubicacion, "NumEstacion"))
                .withValues(
                    String.join(", ", claves.stream().sorted().toList()),
                    ubicacion.getAttribute("NumEstacion")));
      }
    }
    nombreEstacion(ubicacion, estacion, findings);
    boolean extranjera = estacion != null && estacion.extranjera();
    onlyWith(
        ubicacion,
        "TipoEstacion",
        !soloAutotransporte && !extranjera,
        FindingCode.CCP_023,
        findings);
  }

  /** CCP-021: NombreEstacion goes with NumEstacion and is its c_Estaciones description. */
  private static void nombreEstacion(
      Element ubicacion, Estacion estacion, List<Finding> findings) {
    onlyWith(
        ubicacion,
        "NombreEstacion",
        ubicacion.hasAttribute("NumEstacion"),
        FindingCode.CCP_021,
        findings);
    if (estacion == null || !ubicacion.hasAttribute("NombreEstacion")) {
      return;
    }
    String nombre = ubicacion.getAttribute("NombreEstacion");
    boolean wrong =
        estacion.extranjera()
            ? normalized(nombre).equals(normalized(EXTRANJERA))
            : !normalized(nombre).equals(normalized(estacion.descripcion()));
    if (wrong) {
      findings.add(
          Finding.at(FindingCode.CCP_021, NodePaths.attribute(ubicacion, "NombreEstacion"))
              .withValues(estacion.extranjera() ? null : estacion.descripcion(), nombre));
    }
  }

  /** Uppercase, without accents and with single spaces, to compare station names. */
  static String normalized(String text) {
    return Normalizer.normalize(text, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .replaceAll("\\s+", " ")
        .strip()
        .toUpperCase(Locale.ROOT);
  }

  /**
   * CCP-025 to CCP-028: the Domicilio exists except at intermediate railway stations, and in
   * Mexico, the United States or Canada it uses the keys of c_Estado, c_Municipio and c_Localidad.
   */
  private static void domicilio(
      Element ubicacion, Set<String> transportes, List<Finding> findings) {
    List<Element> domicilios = CartaPorteRules.children(ubicacion, "Domicilio");
    boolean intermedia =
        transportes.contains("TransporteFerroviario")
            && INTERMEDIA.equals(ubicacion.getAttribute("TipoEstacion").strip());
    if (intermedia) {
      for (Element domicilio : domicilios) {
        findings.add(
            Finding.at(FindingCode.CCP_025, NodePaths.of(domicilio))
                .withValues(null, domicilio.getTagName()));
      }
      return;
    }
    if (domicilios.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.CCP_025, NodePaths.of(ubicacion))
              .withValues("cartaporte31:Domicilio", null));
      return;
    }
    for (Element domicilio : domicilios) {
      keys(domicilio, findings);
    }
  }

  /**
   * CCP-026 to CCP-028 for a Carta Porte address (of an ubicacion or a figura): in Mexico, the
   * United States or Canada the Estado is a c_Estado key of the country, and in Mexico the
   * Municipio and Localidad are keys of the Estado. When those keys are right, CCP-061 and CCP-062
   * check the Colonia and CodigoPostal of an address in Mexico.
   */
  static void keys(Element domicilio, List<Finding> findings) {
    String pais = domicilio.getAttribute("Pais").strip();
    Set<String> estados = Catalogs.ESTADOS.get(pais);
    if (estados == null) {
      return;
    }
    String estado = domicilio.getAttribute("Estado").strip();
    if (!estados.contains(estado)) {
      findings.add(
          Finding.at(FindingCode.CCP_026, NodePaths.attribute(domicilio, "Estado"))
              .withValues(pais, domicilio.getAttribute("Estado")));
      return;
    }
    if (MEX.equals(pais)) {
      int before = findings.size();
      key(domicilio, "Municipio", estado, Catalogs.MUNICIPIOS, FindingCode.CCP_027, findings);
      key(domicilio, "Localidad", estado, Catalogs.LOCALIDADES, FindingCode.CCP_028, findings);
      if (findings.size() == before) {
        PostalCodes.check(domicilio, true, FindingCode.CCP_061, FindingCode.CCP_062, findings);
      }
    }
  }

  private static void key(
      Element domicilio,
      String attribute,
      String estado,
      Set<String> catalog,
      FindingCode code,
      List<Finding> findings) {
    if (domicilio.hasAttribute(attribute)
        && !catalog.contains(estado + " " + domicilio.getAttribute(attribute).strip())) {
      findings.add(
          Finding.at(code, NodePaths.attribute(domicilio, attribute))
              .withValues(estado, domicilio.getAttribute(attribute)));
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

  private static Map<String, Estacion> estaciones() {
    Map<String, Estacion> map = new HashMap<>();
    for (String line : Catalogs.lines("c_Estaciones.txt")) {
      String[] fields = line.split("\t", 3);
      map.put(fields[0], new Estacion(fields[1], fields[2]));
    }
    return Map.copyOf(map);
  }
}
