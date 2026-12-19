package dev.crisscott.cfdi.rules;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Element;

class CartaPorteTransporteRulesTest {

  private static final String CCP31 = "http://www.sat.gob.mx/CartaPorte31";
  private static final String CARTA_PORTE =
      "/cfdi:Comprobante/cfdi:Complemento/cartaporte31:CartaPorte";
  private static final String MERCANCIAS = CARTA_PORTE + "/cartaporte31:Mercancias";
  private static final String AUTO = MERCANCIAS + "/cartaporte31:Autotransporte";
  private static final String SEGUROS = AUTO + "/cartaporte31:Seguros";
  private static final String MARITIMO = MERCANCIAS + "/cartaporte31:TransporteMaritimo";
  private static final String CONTENEDOR = MARITIMO + "/cartaporte31:Contenedor";
  private static final String AEREO = MERCANCIAS + "/cartaporte31:TransporteAereo";
  private static final String CARRO =
      MERCANCIAS + "/cartaporte31:TransporteFerroviario/cartaporte31:Carro";
  private static final String FIGURA =
      CARTA_PORTE + "/cartaporte31:FiguraTransporte/cartaporte31:TiposFigura";

  private final CartaPorteTransporteRules rules = new CartaPorteTransporteRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {"TRASLADO_VALIDO", "CARTA_PORTE_VALIDO", "CARTA_PORTE_MARITIMO_VALIDO",
        "CARTA_PORTE_AEREO_VALIDO", "CARTA_PORTE_FERROVIARIO_VALIDO", "CCP_001_PAGO",
        "CCP_036_SIN_EMBALAJE"})
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.CCP_050_SEGURO_AMBIENTAL,
            finding(FindingCode.CCP_050, SEGUROS + "/@AseguraMedAmbiente", null,
                "ASEGURADORA AMBIENTAL DE PRUEBA")),
        Arguments.of(Fixture.CCP_051_SIN_REMOLQUES,
            finding(FindingCode.CCP_051, AUTO, "cartaporte31:Remolques", "T3S2")),
        Arguments.of(Fixture.CCP_052_SIN_PERMISO_NAVEGACION,
            finding(FindingCode.CCP_052, MARITIMO, "PermisoTempNavegacion", null)),
        Arguments.of(Fixture.CCP_053_CONTENEDOR_FERRI,
            finding(FindingCode.CCP_053, CONTENEDOR + "/@IdCCPRelacionado", null,
                "CCC12345-1234-1234-1234-123456789ABC")),
        Arguments.of(Fixture.CCP_054_SIN_NUM_REG_ID_TRIB,
            finding(FindingCode.CCP_054, AEREO, "NumRegIdTribEmbarc", null)),
        Arguments.of(Fixture.CCP_055_TONELADAS,
            finding(FindingCode.CCP_055, CARRO + "/@ToneladasNetasCarro", "0.050", "0.100")),
        Arguments.of(Fixture.CCP_056_SIN_CONTENEDOR,
            finding(FindingCode.CCP_056, CARRO, "cartaporte31:Contenedor", null)),
        Arguments.of(Fixture.CCP_057_SIN_OPERADOR,
            finding(FindingCode.CCP_057, CARTA_PORTE, "TipoFigura 01", null)),
        Arguments.of(Fixture.CCP_058_SIN_LICENCIA,
            finding(FindingCode.CCP_058, FIGURA, "NumLicencia", null)),
        Arguments.of(Fixture.CCP_059_SIN_NUM_REG_ID_TRIB,
            finding(FindingCode.CCP_059, FIGURA, "NumRegIdTribFigura", null)),
        Arguments.of(Fixture.CCP_060_SIN_PARTES,
            finding(FindingCode.CCP_060, FIGURA + "[2]", "cartaporte31:PartesTransporte",
                "02")));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFinding(Fixture fixture, Finding expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactly(expected);
  }

  @Test
  void theEnvironmentalInsuranceNeedsItsPolicy() {
    Element comprobante = comprobante(Fixture.CCP_036_SIN_EMBALAJE.read());
    element(comprobante, "Seguros").removeAttribute("PolizaMedAmbiente");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_050, SEGUROS, "PolizaMedAmbiente", null));

    element(comprobante, "Seguros").removeAttribute("AseguraMedAmbiente");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_050, SEGUROS, "AseguraMedAmbiente", null));
  }

  @Test
  void trailersFollowTheRemolqueColumn() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    element(comprobante, "Autotransporte").appendChild(create(comprobante, "Remolques"));

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCP_051, AUTO + "/cartaporte31:Remolques", null, "C2"));

    element(comprobante, "IdentificacionVehicular").setAttribute("ConfigVehicular", "VL");

    assertThat(rules.check(comprobante)).isEmpty();

    element(comprobante, "IdentificacionVehicular").setAttribute("ConfigVehicular", "T3S2");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void aFerryContainerCarriesItsOwnData() {
    Element comprobante = comprobante(Fixture.CCP_053_CONTENEDOR_FERRI.read());
    Element contenedor = element(comprobante, "Contenedor");
    contenedor.setAttribute("TipoContenedor", "CM011");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCP_053, CONTENEDOR + "/@MatriculaContenedor", null,
                "ABCU1234567"),
            finding(FindingCode.CCP_053, CONTENEDOR + "/@NumPrecinto", null, "PRE-00001"),
            finding(FindingCode.CCP_053, CONTENEDOR, "PlacaVMCCP", null),
            finding(FindingCode.CCP_053, CONTENEDOR, "FechaCertificacionCCP", null));

    contenedor.removeAttribute("MatriculaContenedor");
    contenedor.removeAttribute("NumPrecinto");
    contenedor.setAttribute("PlacaVMCCP", "ABC1234");
    contenedor.setAttribute("FechaCertificacionCCP", "2026-11-30T08:00:00");
    contenedor.appendChild(create(comprobante, "RemolquesCCP"));

    assertThat(rules.check(comprobante)).isEmpty();

    contenedor.setAttribute("TipoContenedor", "CM005");

    assertThat(rules.check(comprobante))
        .contains(
            finding(FindingCode.CCP_053, CONTENEDOR + "/cartaporte31:RemolquesCCP", null,
                "cartaporte31:RemolquesCCP"));
  }

  @Test
  void aForeignShipperResidesOutsideMexico() {
    Element comprobante = comprobante(Fixture.CCP_054_SIN_NUM_REG_ID_TRIB.read());
    Element aereo = element(comprobante, "TransporteAereo");
    aereo.setAttribute("NumRegIdTribEmbarc", "123456789");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_054, AEREO, "ResidenciaFiscalEmbarc", null));

    aereo.setAttribute("ResidenciaFiscalEmbarc", "MEX");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCP_054, AEREO + "/@ResidenciaFiscalEmbarc", null, "MEX"));

    aereo.setAttribute("ResidenciaFiscalEmbarc", "USA");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void theCarTonnesAreTheNetWeightOfItsContainers() {
    Element comprobante = comprobante(Fixture.CCP_055_TONELADAS.read());
    element(comprobante, "Contenedor").setAttribute("PesoNetoMercancia", "100.000");

    assertThat(rules.check(comprobante)).isEmpty();

    element(comprobante, "TransporteFerroviario").setAttribute("TipoDeServicio", "TS01");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCP_056, CARRO + "/cartaporte31:Contenedor", null, "TS01"));
  }

  @Test
  void aForeignFiguraResidesOutsideMexico() {
    Element comprobante = comprobante(Fixture.CCP_059_SIN_NUM_REG_ID_TRIB.read());
    Element figura = element(comprobante, "TiposFigura");
    figura.setAttribute("NumRegIdTribFigura", "123456789");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_059, FIGURA, "ResidenciaFiscalFigura", null));

    figura.setAttribute("ResidenciaFiscalFigura", "MEX");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCP_059, FIGURA + "/@ResidenciaFiscalFigura", null, "MEX"));

    figura.setAttribute("ResidenciaFiscalFigura", "USA");

    assertThat(rules.check(comprobante)).isEmpty();

    figura.setAttribute("RFCFigura", "EKU9003173C9");
    figura.removeAttribute("NumRegIdTribFigura");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCP_059, FIGURA + "/@ResidenciaFiscalFigura", null, "USA"));
  }

  @Test
  void anOperatorHasNoTransportParts() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    Element parte = create(comprobante, "PartesTransporte");
    parte.setAttribute("ParteTransporte", "PT01");
    element(comprobante, "TiposFigura").appendChild(parte);

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCP_060, FIGURA + "/cartaporte31:PartesTransporte", null, "01"));
  }

  @Test
  void theAddressOfAFiguraUsesTheCatalogsOfItsCountry() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    Element domicilio = create(comprobante, "Domicilio");
    domicilio.setAttribute("Pais", "MEX");
    domicilio.setAttribute("Estado", "TX");
    domicilio.setAttribute("CodigoPostal", "64000");
    element(comprobante, "TiposFigura").appendChild(domicilio);

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCP_026, FIGURA + "/cartaporte31:Domicilio/@Estado", "MEX", "TX"));

    domicilio.setAttribute("Estado", "NLE");
    domicilio.setAttribute("Municipio", "999");

    assertThat(rules.check(comprobante))
        .extracting(Finding::code)
        .containsExactly(FindingCode.CCP_027);

    domicilio.setAttribute("Municipio", "039");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void onlyRoadTransportNeedsAnOperator() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_MARITIMO_VALIDO.read());
    Element figuras = element(comprobante, "FiguraTransporte");
    figuras.getParentNode().removeChild(figuras);

    assertThat(rules.check(comprobante)).isEmpty();
  }

  private static Element element(Element comprobante, String name) {
    return (Element) comprobante.getElementsByTagNameNS(CCP31, name).item(0);
  }

  private static Element create(Element comprobante, String name) {
    return comprobante.getOwnerDocument().createElementNS(CCP31, "cartaporte31:" + name);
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
