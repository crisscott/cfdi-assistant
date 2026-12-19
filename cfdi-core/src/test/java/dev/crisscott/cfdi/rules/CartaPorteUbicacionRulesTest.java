package dev.crisscott.cfdi.rules;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Element;

class CartaPorteUbicacionRulesTest {

  private static final String CCP31 = "http://www.sat.gob.mx/CartaPorte31";
  private static final String UBICACIONES =
      "/cfdi:Comprobante/cfdi:Complemento/cartaporte31:CartaPorte/cartaporte31:Ubicaciones";
  private static final String ORIGEN = UBICACIONES + "/cartaporte31:Ubicacion[1]";
  private static final String DESTINO = UBICACIONES + "/cartaporte31:Ubicacion[2]";
  private static final String DOMICILIO = ORIGEN + "/cartaporte31:Domicilio";

  private final CartaPorteUbicacionRules rules = new CartaPorteUbicacionRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {"INGRESO_VALIDO", "TRASLADO_VALIDO", "CARTA_PORTE_VALIDO", "CCP_001_PAGO"})
  void validFixturesAndOtherTypesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.CCP_016_SIN_ORIGEN,
            finding(FindingCode.CCP_016, UBICACIONES, "1 Origen, 1 Destino",
                "0 Origen, 2 Destino")),
        Arguments.of(Fixture.CCP_017_SIN_ID_UBICACION,
            finding(FindingCode.CCP_017, ORIGEN, "IDUbicacion", null)),
        Arguments.of(Fixture.CCP_018_SIN_NUM_REG_ID_TRIB,
            finding(FindingCode.CCP_018, DESTINO, "NumRegIdTrib", null)),
        Arguments.of(Fixture.CCP_019_RESIDENCIA_MEX,
            finding(FindingCode.CCP_019, DESTINO + "/@ResidenciaFiscal", null, "MEX")),
        Arguments.of(Fixture.CCP_020_ESTACION_AUTOTRANSPORTE,
            finding(FindingCode.CCP_020, ORIGEN + "/@NumEstacion", null, "PM001")),
        Arguments.of(Fixture.CCP_021_NOMBRE_SIN_ESTACION,
            finding(FindingCode.CCP_021, ORIGEN + "/@NombreEstacion", null, "Rosarito")),
        Arguments.of(Fixture.CCP_022_NAVEGACION_AUTOTRANSPORTE,
            finding(FindingCode.CCP_022, ORIGEN + "/@NavegacionTrafico", null, "Altura")),
        Arguments.of(Fixture.CCP_023_TIPO_ESTACION_AUTOTRANSPORTE,
            finding(FindingCode.CCP_023, ORIGEN + "/@TipoEstacion", null, "01")),
        Arguments.of(Fixture.CCP_024_DISTANCIA_ORIGEN,
            finding(FindingCode.CCP_024, ORIGEN + "/@DistanciaRecorrida", null, "10.00")),
        Arguments.of(Fixture.CCP_025_SIN_DOMICILIO,
            finding(FindingCode.CCP_025, ORIGEN, "cartaporte31:Domicilio", null)),
        Arguments.of(Fixture.CCP_026_ESTADO,
            finding(FindingCode.CCP_026, DOMICILIO + "/@Estado", "MEX", "TX")),
        Arguments.of(Fixture.CCP_027_MUNICIPIO,
            finding(FindingCode.CCP_027, DOMICILIO + "/@Municipio", "HID", "999")),
        Arguments.of(Fixture.CCP_028_LOCALIDAD,
            finding(FindingCode.CCP_028, DOMICILIO + "/@Localidad", "HID", "99")),
        Arguments.of(Fixture.CCP_061_COLONIA,
            finding(FindingCode.CCP_061, DOMICILIO + "/@Colonia", "42000", "0002")),
        Arguments.of(Fixture.CCP_062_CODIGO_POSTAL,
            finding(FindingCode.CCP_062, DOMICILIO + "/@CodigoPostal",
                "Estado CMX, Municipio 015", "Estado HID, Municipio 048")));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFinding(Fixture fixture, Finding expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactly(expected);
  }

  @Test
  void railTransportNeedsFiveDestinationsAndStationTypes() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    replaceTransport(comprobante, "TransporteFerroviario");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCP_016, UBICACIONES, "5 Destino", "1 Destino"),
            finding(FindingCode.CCP_023, ORIGEN, "TipoEstacion", null),
            finding(FindingCode.CCP_023, DESTINO, "TipoEstacion", null));
  }

  @Test
  void aStationMustBeOfTheMeansOfTransport() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    replaceTransport(comprobante, "TransporteMaritimo");
    for (Element ubicacion : ubicaciones(comprobante)) {
      ubicacion.setAttribute("TipoEstacion", "01");
      ubicacion.setAttribute("NavegacionTrafico", "Cabotaje");
    }
    Element origen = ubicaciones(comprobante).getFirst();
    origen.setAttribute("NumEstacion", "PM001");
    origen.setAttribute("NombreEstacion", "rosarito");
    ubicaciones(comprobante).getLast().removeAttribute("DistanciaRecorrida");
    comprobante
        .getElementsByTagNameNS(CCP31, "CartaPorte")
        .item(0)
        .getAttributes()
        .removeNamedItem("TotalDistRec");

    assertThat(rules.check(comprobante)).isEmpty();

    origen.setAttribute("NumEstacion", "EA0001");
    origen.setAttribute("NombreEstacion", "Konrad Adenauer");
    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_020, ORIGEN + "/@NumEstacion", "02", "EA0001"));
  }

  @Test
  void aForeignStationCarriesItsRealNameAndNoStationType() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    replaceTransport(comprobante, "TransporteMaritimo");
    for (Element ubicacion : ubicaciones(comprobante)) {
      ubicacion.setAttribute("TipoEstacion", "01");
      ubicacion.setAttribute("NavegacionTrafico", "Altura");
    }
    ubicaciones(comprobante).getLast().removeAttribute("DistanciaRecorrida");
    Element origen = ubicaciones(comprobante).getFirst();
    origen.setAttribute("NumEstacion", "PM120");
    origen.setAttribute("NombreEstacion", "Extranjera");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCP_021, ORIGEN + "/@NombreEstacion", null, "Extranjera"),
            finding(FindingCode.CCP_023, ORIGEN + "/@TipoEstacion", null, "01"));
  }

  @Test
  void anIntermediateRailwayStationHasNoAddress() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    replaceTransport(comprobante, "TransporteFerroviario");
    ubicaciones(comprobante).getFirst().setAttribute("TipoEstacion", "02");

    assertThat(rules.check(comprobante))
        .contains(finding(FindingCode.CCP_025, DOMICILIO, null, "cartaporte31:Domicilio"));
  }

  @Test
  void anAddressAbroadIsFreeTextOutsideTheCountriesOfCEstado() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    Element domicilio = (Element) comprobante.getElementsByTagNameNS(CCP31, "Domicilio").item(0);
    domicilio.setAttribute("Pais", "DEU");
    domicilio.setAttribute("Estado", "Hessen");
    domicilio.setAttribute("Municipio", "Frankfurt");

    assertThat(rules.check(comprobante)).isEmpty();

    domicilio.setAttribute("Pais", "USA");
    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_026, DOMICILIO + "/@Estado", "USA", "Hessen"));
  }

  @Test
  void stationNamesAreComparedWithoutCaseOrAccents() {
    assertThat(CartaPorteUbicacionRules.normalized("  Santo  Niño "))
        .isEqualTo(CartaPorteUbicacionRules.normalized("SANTO NINO"));
  }

  /** Replaces the Autotransporte of the fixture with an empty node of another transport. */
  private static void replaceTransport(Element comprobante, String transporte) {
    Element auto = (Element) comprobante.getElementsByTagNameNS(CCP31, "Autotransporte").item(0);
    Element other =
        comprobante.getOwnerDocument().createElementNS(CCP31, "cartaporte31:" + transporte);
    auto.getParentNode().replaceChild(other, auto);
  }

  private static List<Element> ubicaciones(Element comprobante) {
    var nodes = comprobante.getElementsByTagNameNS(CCP31, "Ubicacion");
    return java.util.stream.IntStream.range(0, nodes.getLength())
        .mapToObj(i -> (Element) nodes.item(i))
        .toList();
  }

  private static Finding finding(FindingCode code, String path, String expected, String found) {
    return Finding.at(code, path).withValues(expected, found);
  }

  private static Element comprobante(String xml) {
    ReadResult result = new SecureXmlReader().read(xml.getBytes(StandardCharsets.UTF_8));
    assertThat(result).isInstanceOf(ReadResult.Parsed.class);
    return ((ReadResult.Parsed) result).document().getDocumentElement();
  }
}
