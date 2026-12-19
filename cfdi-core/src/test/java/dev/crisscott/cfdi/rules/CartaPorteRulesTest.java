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

class CartaPorteRulesTest {

  private static final String CFDI = "http://www.sat.gob.mx/cfd/4";
  private static final String CCP31 = "http://www.sat.gob.mx/CartaPorte31";
  private static final String COMPLEMENTO = "/cfdi:Comprobante/cfdi:Complemento";
  private static final String CCP = COMPLEMENTO + "/cartaporte31:CartaPorte";
  private static final String CONCEPTO = "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto";

  private final CartaPorteRules rules = new CartaPorteRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO", "TRASLADO_VALIDO", "COMERCIO_EXTERIOR_VALIDO", "CARTA_PORTE_VALIDO"
      })
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.CCP_001_PAGO, List.of(finding(FindingCode.CCP_001, CCP, "I, T", "P"))),
        Arguments.of(Fixture.CCP_002_DOS_COMPLEMENTOS,
            List.of(finding(FindingCode.CCP_002, CCP + "[2]", "1", "2"))),
        Arguments.of(Fixture.CCP_003_OTRO_COMPLEMENTO,
            List.of(finding(FindingCode.CCP_003, COMPLEMENTO + "/divisas:Divisas", null,
                "divisas:Divisas"))),
        Arguments.of(Fixture.CCP_004_MONEDA_TRASLADO,
            List.of(finding(FindingCode.CCP_004, "/cfdi:Comprobante/@Moneda", "XXX", "MXN"))),
        Arguments.of(Fixture.CCP_005_OBJETO_IMP,
            List.of(finding(FindingCode.CCP_005, CONCEPTO + "/@ObjetoImp",
                "01, 02, 03, 04, 05", "06"))),
        Arguments.of(Fixture.CCP_006_RECEPTOR_TRASLADO,
            List.of(finding(FindingCode.CCP_006, "/cfdi:Comprobante/cfdi:Receptor/@Rfc",
                "EKU9003173C9", "URE180429TM6"))),
        Arguments.of(Fixture.CCP_007_CLAVE_INGRESO,
            List.of(finding(FindingCode.CCP_007, CONCEPTO + "[1]/@ClaveProdServ", null,
                "84111506"))),
        Arguments.of(Fixture.CCP_008_INTERMODAL,
            List.of(finding(FindingCode.CCP_008, CONCEPTO + "[1]/@ClaveProdServ", "2", "1"))),
        Arguments.of(Fixture.CCP_009_USO_CFDI,
            List.of(finding(FindingCode.CCP_009, "/cfdi:Comprobante/cfdi:Receptor/@UsoCFDI",
                "S01", "G03"))),
        Arguments.of(Fixture.CCP_010_REGIMENES_NACIONAL,
            List.of(finding(FindingCode.CCP_010, CCP + "/cartaporte31:RegimenesAduaneros", "Sí",
                "No"))),
        Arguments.of(Fixture.CCP_011_REGIMEN_SALIDA,
            List.of(finding(FindingCode.CCP_011, CCP
                + "/cartaporte31:RegimenesAduaneros/cartaporte31:RegimenAduaneroCCP"
                + "/@RegimenAduanero", "DFI, ETE, ETR, EXD, RFE, RFS, TRA", "IMD"))),
        Arguments.of(Fixture.CCP_012_SIN_ENTRADA_SALIDA,
            List.of(finding(FindingCode.CCP_012, CCP, "EntradaSalidaMerc", null))),
        Arguments.of(Fixture.CCP_013_SIN_DISTANCIA,
            List.of(finding(FindingCode.CCP_013, CCP, "TotalDistRec", null))),
        Arguments.of(Fixture.CCP_014_DISTANCIA,
            List.of(finding(FindingCode.CCP_014, CCP + "/@TotalDistRec", "95.50", "100.00"))),
        Arguments.of(Fixture.CCP_015_POLO_SIN_ISTMO,
            List.of(finding(FindingCode.CCP_015, CCP + "/@UbicacionPoloOrigen", null, "01"))));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFindings(Fixture fixture, List<Finding> expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactlyElementsOf(expected);
  }

  @Test
  void anInternationalTransportNeedsAnImportRegimeForGoodsComingIn() {
    Element comprobante = comprobante(Fixture.CCP_011_REGIMEN_SALIDA.read());
    Element ccp = ccp(comprobante, "CartaPorte", 0);
    ccp.setAttribute("EntradaSalidaMerc", "Entrada");

    assertThat(rules.check(comprobante)).isEmpty();

    ccp.removeChild(ccp(comprobante, "RegimenesAduaneros", 0));
    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_011, CCP, "RegimenAduanero", null));
  }

  @Test
  void aNationalTransportDoesNotCarryTheInternationalAttributes() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    ccp(comprobante, "CartaPorte", 0).setAttribute("PaisOrigenDestino", "USA");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_012, CCP + "/@PaisOrigenDestino", null, "USA"));
  }

  @Test
  void theIstmoRegistryNeedsBothPoles() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    Element ccp = ccp(comprobante, "CartaPorte", 0);
    ccp.setAttribute("RegistroISTMO", "Sí");
    ccp.setAttribute("UbicacionPoloOrigen", "01");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_015, CCP, "UbicacionPoloDestino", null));
  }

  @Test
  void anIngresoInXxxIsReported() {
    Element comprobante = comprobante(Fixture.CCP_008_INTERMODAL.read());
    comprobante.setAttribute("Moneda", "XXX");

    assertThat(rules.check(comprobante))
        .extracting(Finding::code)
        .contains(FindingCode.CCP_004);
  }

  @Test
  void withComercioExteriorTheReceptorIsReportedOnlyByCce003() {
    Element comprobante = comprobante(Fixture.CCE_003_RECEPTOR_TRASLADO.read());
    Element complemento =
        (Element) comprobante.getElementsByTagNameNS(CFDI, "Complemento").item(0);
    Element ccp = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    complemento.appendChild(
        comprobante
            .getOwnerDocument()
            .importNode(ccp.getElementsByTagNameNS(CCP31, "CartaPorte").item(0), true));

    assertThat(rules.check(comprobante))
        .extracting(Finding::code)
        .doesNotContain(FindingCode.CCP_006);
  }

  @Test
  void comprobantesWithoutTheComplementAreLeftAlone() {
    assertThat(rules.check(comprobante(Fixture.EXTRANJERO_VALIDO.read()))).isEmpty();
  }

  private static Element ccp(Element comprobante, String name, int index) {
    return (Element) comprobante.getElementsByTagNameNS(CCP31, name).item(index);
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
