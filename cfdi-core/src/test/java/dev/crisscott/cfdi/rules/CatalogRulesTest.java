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

class CatalogRulesTest {

  private static final String RECEPTOR = "/cfdi:Comprobante/cfdi:Receptor";
  private static final String GENERAL = "601, 603, 606, 612, 620, 621, 622, 623, 624, 625, 626";

  private final CatalogRules rules = new CatalogRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO",
        "EGRESO_VALIDO",
        "INGRESO_CON_RETENCION_VALIDO",
        "RECEPTOR_RFC_GENERICO_VALIDO",
        "GLOBAL_VALIDO"
      })
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.CAT_001_PPD_FORMA_PAGO,
            List.of(finding(FindingCode.CAT_001, "/cfdi:Comprobante/@FormaPago", "99", "03"))),
        Arguments.of(Fixture.CAT_002_USO_REGIMEN,
            List.of(finding(FindingCode.CAT_002, RECEPTOR + "/@UsoCFDI", GENERAL, "G03 / 610"))),
        Arguments.of(Fixture.CAT_003_REGIMEN_PERSONA,
            List.of(finding(FindingCode.CAT_003,
                "/cfdi:Comprobante/cfdi:Emisor/@RegimenFiscal", "12", "612"))),
        Arguments.of(Fixture.CAT_004_USO_PERSONA,
            List.of(
                finding(FindingCode.CAT_004, RECEPTOR + "/@UsoCFDI", "12", "D01"),
                finding(FindingCode.CAT_002, RECEPTOR + "/@UsoCFDI",
                    "605, 606, 607, 608, 611, 612, 614, 615, 625", "D01 / 601"))),
        Arguments.of(Fixture.CAT_005_RFC_GENERICO,
            List.of(finding(FindingCode.CAT_005,
                RECEPTOR + "/@DomicilioFiscalReceptor", "42501", "86991"))));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void eachBrokenFixtureProducesExactlyItsFindings(Fixture fixture, List<Finding> expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactlyElementsOf(expected);
  }

  @Test
  void ppdWithoutFormaPagoIsReported() {
    String xml =
        Fixture.INGRESO_VALIDO.read()
            .replaceFirst("\\s+FormaPago=\"03\"", "")
            .replace("MetodoPago=\"PUE\"", "MetodoPago=\"PPD\"");

    assertThat(rules.check(comprobante(xml)))
        .containsExactly(finding(FindingCode.CAT_001, "/cfdi:Comprobante/@FormaPago", "99", null));
  }

  @Test
  void aGenericRfcNeedsRegime616AndUseS01() {
    String xml =
        Fixture.RECEPTOR_RFC_GENERICO_VALIDO.read()
            .replace("RegimenFiscalReceptor=\"616\"", "RegimenFiscalReceptor=\"612\"")
            .replace("UsoCFDI=\"S01\"", "UsoCFDI=\"G03\"");

    assertThat(rules.check(comprobante(xml)))
        .contains(
            finding(FindingCode.CAT_005, RECEPTOR + "/@RegimenFiscalReceptor", "616", "612"),
            finding(FindingCode.CAT_005, RECEPTOR + "/@UsoCFDI", "S01", "G03"));
  }

  @Test
  void regime610And626ApplyToBothTypesOfPerson() {
    String xml =
        Fixture.INGRESO_VALIDO.read()
            .replace("RegimenFiscal=\"601\"", "RegimenFiscal=\"626\"")
            .replace("RegimenFiscalReceptor=\"601\"", "RegimenFiscalReceptor=\"626\"");

    assertThat(rules.check(comprobante(xml))).isEmpty();
  }

  @Test
  void unknownKeysAreLeftToTheSchema() {
    String xml =
        Fixture.INGRESO_VALIDO.read()
            .replace("UsoCFDI=\"G03\"", "UsoCFDI=\"Z99\"")
            .replace("RegimenFiscal=\"601\"", "RegimenFiscal=\"999\"");

    assertThat(rules.check(comprobante(xml))).isEmpty();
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
