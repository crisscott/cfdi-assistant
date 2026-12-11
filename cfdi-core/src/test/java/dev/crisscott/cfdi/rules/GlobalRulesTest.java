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
import org.junit.jupiter.params.provider.ValueSource;
import org.w3c.dom.Element;

class GlobalRulesTest {

  private static final String COMPROBANTE = "/cfdi:Comprobante";
  private static final String GLOBAL = COMPROBANTE + "/cfdi:InformacionGlobal";
  private static final String EMISOR = COMPROBANTE + "/cfdi:Emisor";
  private static final String RECEPTOR = COMPROBANTE + "/cfdi:Receptor";

  private final GlobalRules rules = new GlobalRules();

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

  @Test
  void anIngresoToPublicoEnGeneralWithoutTheNodeIsGlobal001() {
    assertThat(rules.check(comprobante(Fixture.GLOBAL_001_SIN_NODO.read())))
        .containsExactly(finding(FindingCode.GLOBAL_001, COMPROBANTE, "InformacionGlobal", null));
  }

  @Test
  void anEgresoToPublicoEnGeneralDoesNotNeedTheNode() {
    String xml =
        Fixture.GLOBAL_001_SIN_NODO.read()
            .replace("TipoDeComprobante=\"I\"", "TipoDeComprobante=\"E\"");

    assertThat(rules.check(comprobante(xml))).isEmpty();
  }

  @Test
  void anotherNameWithTheGenericRfcDoesNotNeedTheNode() {
    String xml =
        Fixture.GLOBAL_001_SIN_NODO.read()
            .replace("Nombre=\"PUBLICO EN GENERAL\"", "Nombre=\"CLIENTE DE PRUEBA\"");

    assertThat(rules.check(comprobante(xml))).isEmpty();
  }

  static Stream<Arguments> periodFixtures() {
    return Stream.of(
        Arguments.of(Fixture.GLOBAL_002_MESES,
            finding(FindingCode.GLOBAL_002, GLOBAL + "/@Meses", "01 – 12", "14")),
        Arguments.of(Fixture.GLOBAL_003_ANIO,
            finding(FindingCode.GLOBAL_003, GLOBAL + "/@Año", "2021 – 2026", "2027")),
        Arguments.of(Fixture.GLOBAL_004_REGIMEN,
            finding(FindingCode.GLOBAL_004, EMISOR + "/@RegimenFiscal", "621", "601")));
  }

  @ParameterizedTest
  @MethodSource("periodFixtures")
  void eachPeriodFixtureProducesExactlyItsFinding(Fixture fixture, Finding expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactly(expected);
  }

  @Test
  void bimonthlyWithAMonthKeyIsGlobal002AndNeedsRegime621() {
    assertThat(rules.check(comprobante(global("05", "03", "2026"))))
        .containsExactly(
            finding(FindingCode.GLOBAL_002, GLOBAL + "/@Meses", "13 – 18", "03"),
            finding(FindingCode.GLOBAL_004, EMISOR + "/@RegimenFiscal", "621", "601"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"13", "18"})
  void bimonthlyAcceptsKeys13To18(String meses) {
    assertThat(codes(global("05", meses, "2026"))).doesNotContain(FindingCode.GLOBAL_002);
  }

  @ParameterizedTest
  @ValueSource(strings = {"01", "12"})
  void otherPeriodicitiesAcceptKeys01To12(String meses) {
    assertThat(rules.check(comprobante(global("04", meses, "2026")))).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"2021", "2026"})
  void theYearMayBeTheOneOfFechaOrUpToFiveBefore(String anio) {
    assertThat(rules.check(comprobante(global("01", "11", anio)))).isEmpty();
  }

  @Test
  void sixYearsBeforeFechaIsGlobal003() {
    assertThat(rules.check(comprobante(global("01", "11", "2020"))))
        .containsExactly(
            finding(FindingCode.GLOBAL_003, GLOBAL + "/@Año", "2021 – 2026", "2020"));
  }

  @Test
  void theYearRangeComesFromFechaNotFromTheClock() {
    String dated2025 = "2025-11-30T10:00:00";

    assertThat(rules.check(comprobante(withFecha(global("01", "11", "2020"), dated2025))))
        .isEmpty();
    assertThat(rules.check(comprobante(withFecha(global("01", "11", "2025"), dated2025))))
        .isEmpty();
    assertThat(rules.check(comprobante(withFecha(global("01", "11", "2019"), dated2025))))
        .containsExactly(
            finding(FindingCode.GLOBAL_003, GLOBAL + "/@Año", "2020 – 2025", "2019"));
  }

  @Test
  void theNodeIsCheckedWithAnyReceptor() {
    String xml =
        global("04", "14", "2026")
            .replace("Rfc=\"XAXX010101000\"", "Rfc=\"URE180429TM6\"")
            .replace("Nombre=\"PUBLICO EN GENERAL\"", "Nombre=\"CLIENTE DE PRUEBA\"");

    assertThat(codes(xml)).containsExactly(FindingCode.GLOBAL_002);
  }

  @Test
  void publicoEnGeneralWithAnotherRfcIsGlobal005() {
    assertThat(rules.check(comprobante(Fixture.GLOBAL_005_NOMBRE.read())))
        .containsExactly(
            finding(FindingCode.GLOBAL_005, RECEPTOR + "/@Rfc", "XAXX010101000", "URE180429TM6"));
  }

  @Test
  void theGenericRfcWithAnotherNameIsNotGlobal005() {
    assertThat(codes(Fixture.RECEPTOR_RFC_GENERICO_VALIDO.read()))
        .doesNotContain(FindingCode.GLOBAL_005);
  }

  @Test
  void aNameWithAnAccentIsNotPublicoEnGeneral() {
    String xml =
        Fixture.GLOBAL_005_NOMBRE.read()
            .replace("Nombre=\"PUBLICO EN GENERAL\"", "Nombre=\"PÚBLICO EN GENERAL\"");

    assertThat(rules.check(comprobante(xml))).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"609", "628", "629", "630"})
  void bimonthlyChecksEveryRegimeOfTheCatalog(String regimen) {
    String xml =
        global("05", "17", "2026")
            .replace("RegimenFiscal=\"601\"", "RegimenFiscal=\"" + regimen + "\"");

    assertThat(rules.check(comprobante(xml)))
        .containsExactly(
            finding(FindingCode.GLOBAL_004, EMISOR + "/@RegimenFiscal", "621", regimen));
  }

  @Test
  void valuesWithSurroundingSpacesAreCheckedAsTheSchemaReadsThem() {
    String xml =
        global(" 05", " 03 ", " 2027 ")
            .replace("RegimenFiscal=\"601\"", "RegimenFiscal=\" 601\"");

    assertThat(rules.check(comprobante(xml)))
        .containsExactly(
            finding(FindingCode.GLOBAL_002, GLOBAL + "/@Meses", "13 – 18", "03"),
            finding(FindingCode.GLOBAL_003, GLOBAL + "/@Año", "2021 – 2026", "2027"),
            finding(FindingCode.GLOBAL_004, EMISOR + "/@RegimenFiscal", "621", "601"));
  }

  @Test
  void publicoEnGeneralWithoutRfcIsLeftToTheSchema() {
    String xml = Fixture.GLOBAL_005_NOMBRE.read().replace(" Rfc=\"URE180429TM6\"", "");

    assertThat(rules.check(comprobante(xml))).isEmpty();
  }

  static Stream<Arguments> valuesTheSchemaRejects() {
    String valid = Fixture.GLOBAL_VALIDO.read();
    return Stream.of(
        Arguments.of("Meses outside c_Meses", global("01", "99", "2026")),
        Arguments.of("Periodicidad outside c_Periodicidad", global("09", "14", "2026")),
        Arguments.of("Meses missing", valid.replace(" Meses=\"11\"", "")),
        Arguments.of(
            "Periodicidad missing",
            global("05", "03", "2026").replace(" Periodicidad=\"05\"", "")),
        Arguments.of("Año below 2019", global("01", "11", "2018")),
        Arguments.of("Año not a number", global("01", "11", "20AB")),
        Arguments.of("Fecha not a date", withFecha(valid, "AAAA-11-30T10:00:00")),
        Arguments.of(
            "unknown régimen",
            global("05", "17", "2026").replace("RegimenFiscal=\"601\"", "RegimenFiscal=\"999\"")));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("valuesTheSchemaRejects")
  void valuesTheSchemaRejectsAreSkipped(String description, String xml) {
    assertThat(rules.check(comprobante(xml))).isEmpty();
  }

  /** The valid comprobante global with other InformacionGlobal values, unsigned. */
  private static String global(String periodicidad, String meses, String anio) {
    return Fixture.GLOBAL_VALIDO.read()
        .replace("Periodicidad=\"01\"", "Periodicidad=\"" + periodicidad + "\"")
        .replace("Meses=\"11\"", "Meses=\"" + meses + "\"")
        .replace("Año=\"2026\"", "Año=\"" + anio + "\"");
  }

  private static String withFecha(String xml, String fecha) {
    return xml.replace("Fecha=\"2026-11-30T10:00:00\"", "Fecha=\"" + fecha + "\"");
  }

  private List<FindingCode> codes(String xml) {
    return rules.check(comprobante(xml)).stream().map(Finding::code).toList();
  }

  static Finding finding(FindingCode code, String path, String expected, String found) {
    return Finding.at(code, path).withValues(expected, found);
  }

  /** The comprobante of an XML, unsigned changes allowed: rules do not look at the sello. */
  static Element comprobante(String xml) {
    ReadResult result = new SecureXmlReader().read(xml.getBytes(StandardCharsets.UTF_8));
    assertThat(result).isInstanceOf(ReadResult.Parsed.class);
    return ((ReadResult.Parsed) result).document().getDocumentElement();
  }
}
