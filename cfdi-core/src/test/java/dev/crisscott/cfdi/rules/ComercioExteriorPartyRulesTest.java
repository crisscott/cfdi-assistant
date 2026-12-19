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

class ComercioExteriorPartyRulesTest {

  private static final String CFDI = "http://www.sat.gob.mx/cfd/4";
  private static final String CCE20 = "http://www.sat.gob.mx/ComercioExterior20";
  private static final String CCE = "/cfdi:Comprobante/cfdi:Complemento/cce20:ComercioExterior";
  private static final String EMISOR = CCE + "/cce20:Emisor";
  private static final String RECEPTOR = CCE + "/cce20:Receptor";

  private final ComercioExteriorPartyRules rules = new ComercioExteriorPartyRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO", "TRASLADO_VALIDO", "COMERCIO_EXTERIOR_VALIDO", "EXT_005_SIN_NUM_REG",
        "EXT_008_COMPLEMENTO_SIN_EXPORTACION", "CCE_003_RECEPTOR_TRASLADO"
      })
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.CCE_012_CURP_EMISOR_MORAL,
            List.of(finding(FindingCode.CCE_012, EMISOR + "/@Curp", null,
                "XOJI740919MJCDMN09"))),
        Arguments.of(Fixture.CCE_013_PAIS_EMISOR,
            List.of(finding(FindingCode.CCE_013, EMISOR + "/cce20:Domicilio/@Pais", "MEX",
                "USA"))),
        Arguments.of(Fixture.CCE_014_ESTADO,
            List.of(finding(FindingCode.CCE_014, RECEPTOR + "/cce20:Domicilio/@Estado", "USA",
                "XX"))),
        Arguments.of(Fixture.CCE_015_MUNICIPIO,
            List.of(finding(FindingCode.CCE_015, EMISOR + "/cce20:Domicilio/@Municipio", "HID",
                "200"))),
        Arguments.of(Fixture.CCE_016_LOCALIDAD,
            List.of(finding(FindingCode.CCE_016, EMISOR + "/cce20:Domicilio/@Localidad", "HID",
                "20"))),
        Arguments.of(Fixture.CCE_017_SIN_NUM_REG,
            List.of(finding(FindingCode.CCE_017, RECEPTOR, "NumRegIdTrib", null))),
        Arguments.of(Fixture.CCE_018_NUM_REG_MEX,
            List.of(finding(FindingCode.CCE_018, RECEPTOR + "/cce20:Domicilio/@Pais", null,
                "MEX"))),
        Arguments.of(Fixture.CCE_019_NUM_REG_PATRON,
            List.of(finding(FindingCode.CCE_019, RECEPTOR + "/@NumRegIdTrib", "[0-9]{9}",
                "1234567890"))),
        Arguments.of(Fixture.CCE_020_CODIGO_POSTAL,
            List.of(finding(FindingCode.CCE_020, RECEPTOR + "/cce20:Domicilio/@CodigoPostal",
                "[0-9]{5}(-[0-9]{4})?", "TX-787"))),
        Arguments.of(Fixture.CCE_021_DOS_DESTINATARIOS,
            List.of(finding(FindingCode.CCE_021, CCE + "/cce20:Destinatario[2]", "1", "2"))),
        Arguments.of(Fixture.CCE_034_COLONIA,
            List.of(finding(FindingCode.CCE_034, EMISOR + "/cce20:Domicilio/@Colonia", "42000",
                "0002"))),
        Arguments.of(Fixture.CCE_035_CODIGO_POSTAL,
            List.of(finding(FindingCode.CCE_035, EMISOR + "/cce20:Domicilio/@CodigoPostal",
                "Estado AGU, Municipio 001, Localidad 01",
                "Estado HID, Municipio 048, Localidad 03"))));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFindings(Fixture fixture, List<Finding> expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactlyElementsOf(expected);
  }

  @Test
  void aNaturalPersonEmisorNeedsItsCurp() {
    Element comprobante = comprobante(Fixture.COMERCIO_EXTERIOR_VALIDO.read());
    cfdi(comprobante, "Emisor").setAttribute("Rfc", "XOJI740919U48");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCE_012, EMISOR, "Curp", null));

    cce(comprobante, "Emisor", 0).setAttribute("Curp", "XOJI740919MJCDMN09");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void aNationalReceptorDoesNotCarryNumRegIdTrib() {
    Element comprobante = comprobante(Fixture.COMERCIO_EXTERIOR_VALIDO.read());
    cfdi(comprobante, "Receptor").setAttribute("Rfc", "URE180429TM6");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCE_017, RECEPTOR + "/@NumRegIdTrib", null,
            "123456789"));
  }

  @Test
  void aMexicanAddressOfTheReceptorUsesCatalogKeys() {
    Element comprobante = comprobante(Fixture.CCE_018_NUM_REG_MEX.read());
    cce(comprobante, "Receptor", 0).removeAttribute("NumRegIdTrib");
    cfdi(comprobante, "Receptor").setAttribute("Rfc", "URE180429TM6");
    Element domicilio = cce(comprobante, "Domicilio", 1);
    domicilio.setAttribute("Municipio", "Austin");
    domicilio.setAttribute("Localidad", "Centro");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCE_015, RECEPTOR + "/cce20:Domicilio/@Municipio", "CMX",
                "Austin"),
            finding(FindingCode.CCE_016, RECEPTOR + "/cce20:Domicilio/@Localidad", "CMX",
                "Centro"));
  }

  @Test
  void aReceptorColoniaIsCheckedOnlyWhenItHasFourDigits() {
    Element comprobante = comprobante(Fixture.CCE_018_NUM_REG_MEX.read());
    cce(comprobante, "Receptor", 0).removeAttribute("NumRegIdTrib");
    cfdi(comprobante, "Receptor").setAttribute("Rfc", "URE180429TM6");
    Element domicilio = cce(comprobante, "Domicilio", 1);
    domicilio.setAttribute("Colonia", "Centro");

    assertThat(rules.check(comprobante)).isEmpty();

    domicilio.setAttribute("Colonia", "0001");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCE_034, RECEPTOR + "/cce20:Domicilio/@Colonia", "06000",
                "0001"));

    domicilio.setAttribute("Colonia", "0838");

    assertThat(rules.check(comprobante)).isEmpty();

    domicilio.setAttribute("CodigoPostal", "00999");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCE_035, RECEPTOR + "/cce20:Domicilio/@CodigoPostal",
                "c_CodigoPostal", "00999"));
  }

  @Test
  void countriesWithoutStatesOrFormatsTakeFreeText() {
    Element comprobante = comprobante(Fixture.COMERCIO_EXTERIOR_VALIDO.read());
    Element domicilio = cce(comprobante, "Domicilio", 1);
    domicilio.setAttribute("Pais", "DEU");
    domicilio.setAttribute("Estado", "Bayern");
    domicilio.setAttribute("CodigoPostal", "D-80331");
    cce(comprobante, "Receptor", 0).setAttribute("NumRegIdTrib", "DE123456789");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void theEmisorsStateIsAMexicanOneButKeysTheSchemaRejectsAreSkipped() {
    Element comprobante = comprobante(Fixture.COMERCIO_EXTERIOR_VALIDO.read());
    Element domicilio = cce(comprobante, "Domicilio", 0);
    domicilio.setAttribute("Estado", "TX");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCE_014, EMISOR + "/cce20:Domicilio/@Estado", "MEX", "TX"));

    domicilio.setAttribute("Estado", "HID");
    domicilio.setAttribute("Municipio", "999");
    domicilio.setAttribute("Localidad", "99");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void propietariosAndDestinatariosFollowTheCountryFormats() {
    Element comprobante = comprobante(Fixture.CCE_021_DOS_DESTINATARIOS.read());
    Element primero = cce(comprobante, "Destinatario", 0);
    primero.getParentNode().removeChild(cce(comprobante, "Destinatario", 1));
    primero.setAttribute("NumRegIdTrib", "ABC123");
    Element propietario =
        comprobante.getOwnerDocument().createElementNS(CCE20, "cce20:Propietario");
    propietario.setAttribute("NumRegIdTrib", "A1B2C3D4");
    propietario.setAttribute("ResidenciaFiscal", "CAN");
    primero.getParentNode().insertBefore(propietario, primero);

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCE_019, CCE + "/cce20:Propietario/@NumRegIdTrib", "[0-9]{9}",
                "A1B2C3D4"),
            finding(FindingCode.CCE_019, CCE + "/cce20:Destinatario/@NumRegIdTrib", "[0-9]{9}",
                "ABC123"));

    cce(comprobante, "Domicilio", 0).setAttribute("Pais", "MEX");
    cce(comprobante, "Domicilio", 0).setAttribute("Estado", "NLE");
    cce(comprobante, "Domicilio", 0).setAttribute("CodigoPostal", "66600");
    assertThat(rules.check(comprobante))
        .extracting(Finding::code)
        .containsExactly(FindingCode.CCE_019, FindingCode.CCE_018);
  }

  @Test
  void comprobantesWithoutTheComplementAreLeftAlone() {
    assertThat(rules.check(comprobante(Fixture.EXTRANJERO_VALIDO.read()))).isEmpty();
  }

  private static Element cfdi(Element comprobante, String name) {
    return (Element) comprobante.getElementsByTagNameNS(CFDI, name).item(0);
  }

  private static Element cce(Element comprobante, String name, int index) {
    return (Element) comprobante.getElementsByTagNameNS(CCE20, name).item(index);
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
