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

class ForeignRulesTest {

  private static final String RECEPTOR = "/cfdi:Comprobante/cfdi:Receptor";
  private static final String CCE11 = "http://www.sat.gob.mx/ComercioExterior11";

  private final ForeignRules rules = new ForeignRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO",
        "EGRESO_VALIDO",
        "INGRESO_CON_RETENCION_VALIDO",
        "RECEPTOR_RFC_GENERICO_VALIDO",
        "GLOBAL_VALIDO",
        "TRASLADO_VALIDO",
        "EXTRANJERO_VALIDO"
      })
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.EXT_001_RESIDENCIA_NACIONAL,
            finding(FindingCode.EXT_001, RECEPTOR + "/@ResidenciaFiscal", null, "USA")),
        Arguments.of(Fixture.EXT_002_RESIDENCIA_MEX,
            finding(FindingCode.EXT_002, RECEPTOR + "/@ResidenciaFiscal", null, "MEX")),
        Arguments.of(Fixture.EXT_003_SIN_RESIDENCIA,
            finding(FindingCode.EXT_003, RECEPTOR, "ResidenciaFiscal", null)),
        Arguments.of(Fixture.EXT_004_NUM_REG_NACIONAL,
            finding(FindingCode.EXT_004, RECEPTOR + "/@NumRegIdTrib", null, "123456789")),
        Arguments.of(Fixture.EXT_005_SIN_NUM_REG,
            finding(FindingCode.EXT_005, RECEPTOR, "NumRegIdTrib", null)),
        Arguments.of(Fixture.EXT_006_NUM_REG_PATRON,
            finding(FindingCode.EXT_006, RECEPTOR + "/@NumRegIdTrib", "[0-9]{9}", "12345")),
        Arguments.of(Fixture.EXT_007_EXPORTACION_SIN_COMPLEMENTO,
            finding(FindingCode.EXT_007, "/cfdi:Comprobante/@Exportacion", "ComercioExterior",
                "02")),
        Arguments.of(Fixture.EXT_008_COMPLEMENTO_SIN_EXPORTACION,
            finding(FindingCode.EXT_008,
                "/cfdi:Comprobante/cfdi:Complemento/cce20:ComercioExterior", null, "01")));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void eachBrokenFixtureProducesExactlyItsFinding(Fixture fixture, Finding expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactly(expected);
  }

  @Test
  void valuesAreReadWithoutSpaces() {
    Element comprobante = comprobante(Fixture.EXTRANJERO_VALIDO.read());
    Element receptor = receptor(comprobante);
    receptor.setAttribute("Rfc", " XEXX010101000 ");
    receptor.setAttribute("ResidenciaFiscal", " USA ");
    receptor.setAttribute("NumRegIdTrib", " 123456789 ");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void canadaUsesTheSameFormat() {
    Element comprobante = comprobante(Fixture.EXTRANJERO_VALIDO.read());
    receptor(comprobante).setAttribute("ResidenciaFiscal", "CAN");
    assertThat(rules.check(comprobante)).isEmpty();
    receptor(comprobante).setAttribute("NumRegIdTrib", "AB1234567");
    assertThat(codes(comprobante)).containsExactly(FindingCode.EXT_006);
  }

  @Test
  void aCountryWithoutFormatIsNotChecked() {
    Element comprobante = comprobante(Fixture.EXTRANJERO_VALIDO.read());
    receptor(comprobante).setAttribute("ResidenciaFiscal", "DEU");
    receptor(comprobante).setAttribute("NumRegIdTrib", "DE-12345");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void aForeignReceptorWithoutTaxIdNorComplementNeedsNoResidencia() {
    Element comprobante = comprobante(Fixture.EXTRANJERO_VALIDO.read());
    receptor(comprobante).removeAttribute("NumRegIdTrib");
    receptor(comprobante).removeAttribute("ResidenciaFiscal");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void noReceptorIsLeftToTheSchema() {
    Element comprobante = comprobante(Fixture.EXTRANJERO_VALIDO.read());
    receptor(comprobante).getParentNode().removeChild(receptor(comprobante));
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void comercioExterior11CountsAsTheComplement() {
    Element comprobante = comprobante(Fixture.EXT_007_EXPORTACION_SIN_COMPLEMENTO.read());
    Element complemento =
        comprobante.getOwnerDocument()
            .createElementNS("http://www.sat.gob.mx/cfd/4", "cfdi:Complemento");
    complemento.appendChild(
        comprobante.getOwnerDocument().createElementNS(CCE11, "cce11:ComercioExterior"));
    comprobante.appendChild(complemento);
    assertThat(rules.check(comprobante)).isEmpty();
    comprobante.setAttribute("Exportacion", "03");
    assertThat(codes(comprobante)).containsExactly(FindingCode.EXT_008);
    comprobante.setAttribute("Exportacion", "04");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  private List<FindingCode> codes(Element comprobante) {
    return rules.check(comprobante).stream().map(Finding::code).toList();
  }

  private static Element receptor(Element comprobante) {
    return (Element)
        comprobante.getElementsByTagNameNS("http://www.sat.gob.mx/cfd/4", "Receptor").item(0);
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
