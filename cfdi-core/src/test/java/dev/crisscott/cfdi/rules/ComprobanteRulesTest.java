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
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Element;

class ComprobanteRulesTest {

  private static final String COMPROBANTE = "/cfdi:Comprobante";
  private static final String PATTERN = "[0-9]{1,18}(.[0-9]{1,6})?";

  private final ComprobanteRules rules = new ComprobanteRules();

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
        Arguments.of(Fixture.TIPO_001_FORMA_PAGO,
            finding(FindingCode.TIPO_001, COMPROBANTE + "/@FormaPago", null, "99")),
        Arguments.of(Fixture.TIPO_002_METODO_PAGO,
            finding(FindingCode.TIPO_002, COMPROBANTE + "/@MetodoPago", null, "PUE")),
        Arguments.of(Fixture.TIPO_003_SUBTOTAL,
            finding(FindingCode.TIPO_003, COMPROBANTE + "/@SubTotal", "0", "1000")),
        Arguments.of(Fixture.TIPO_004_DESCUENTO,
            finding(FindingCode.TIPO_004,
                COMPROBANTE + "/cfdi:Conceptos/cfdi:Concepto/@Descuento", null, "10.00")),
        Arguments.of(Fixture.TIPO_005_IMPUESTOS,
            finding(FindingCode.TIPO_005, COMPROBANTE + "/cfdi:Impuestos", null, "Impuestos")),
        Arguments.of(Fixture.MONEDA_001_TIPO_CAMBIO_MXN,
            finding(FindingCode.MONEDA_001, COMPROBANTE + "/@TipoCambio", "1", "17.5")),
        Arguments.of(Fixture.MONEDA_002_SIN_TIPO_CAMBIO,
            finding(FindingCode.MONEDA_002, COMPROBANTE + "/@Moneda", "TipoCambio", "USD")),
        Arguments.of(Fixture.MONEDA_003_TIPO_CAMBIO_XXX,
            finding(FindingCode.MONEDA_003, COMPROBANTE + "/@TipoCambio", null, "1")),
        Arguments.of(Fixture.MONEDA_004_PATRON,
            finding(FindingCode.MONEDA_004, COMPROBANTE + "/@TipoCambio", PATTERN, "17.")));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void eachBrokenFixtureProducesExactlyItsFinding(Fixture fixture, Finding expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactly(expected);
  }

  @Test
  void nominaCarriesNoFormaPagoButMayCarryTheRest() {
    assertThat(codes(Fixture.INGRESO_VALIDO, "TipoDeComprobante", "N"))
        .containsExactly(FindingCode.TIPO_001);
  }

  @Test
  void pagoFollowsTheSameRulesAsTraslado() {
    assertThat(codes(Fixture.INGRESO_VALIDO, "TipoDeComprobante", " P "))
        .containsExactly(
            FindingCode.TIPO_001,
            FindingCode.TIPO_002,
            FindingCode.TIPO_003,
            FindingCode.TIPO_004,
            FindingCode.TIPO_005);
  }

  @ParameterizedTest
  @CsvSource({"0.00", "0.000000", "abc"})
  void zeroOrInvalidSubTotalIsNotTipo003(String subTotal) {
    assertThat(codes(Fixture.TRASLADO_VALIDO, "SubTotal", subTotal)).isEmpty();
  }

  @Test
  void unknownTipoDeComprobanteIsLeftToTheSchema() {
    assertThat(codes(Fixture.TRASLADO_VALIDO, "TipoDeComprobante", "X", "FormaPago", "99"))
        .isEmpty();
  }

  @ParameterizedTest
  @CsvSource({"1", "1.000000", "' 1 '"})
  void mxnAcceptsOne(String tipoCambio) {
    assertThat(codes(Fixture.INGRESO_VALIDO, "TipoCambio", tipoCambio)).isEmpty();
  }

  @ParameterizedTest
  @CsvSource({"17.5, true", "17.123456, true", "+17.5, false", ".5, false", "17., false"})
  void tipoCambioPattern(String tipoCambio, boolean matches) {
    List<FindingCode> codes =
        codes(Fixture.INGRESO_VALIDO, "Moneda", "USD", "TipoCambio", tipoCambio);
    if (matches) {
      assertThat(codes).isEmpty();
    } else {
      assertThat(codes).containsExactly(FindingCode.MONEDA_004);
    }
  }

  @ParameterizedTest
  @CsvSource({"abc", "17.1234567", "0", "-1"})
  void tipoCambioTheSchemaRejectsIsSkipped(String tipoCambio) {
    assertThat(codes(Fixture.INGRESO_VALIDO, "Moneda", "USD", "TipoCambio", tipoCambio))
        .isEmpty();
    assertThat(codes(Fixture.INGRESO_VALIDO, "TipoCambio", tipoCambio)).isEmpty();
  }

  @Test
  void xxxReportsOnlyThatTheTipoCambioExists() {
    assertThat(codes(Fixture.TRASLADO_VALIDO, "TipoCambio", "+17.5"))
        .containsExactly(FindingCode.MONEDA_003);
  }

  @Test
  void unknownMonedaIsLeftToTheSchema() {
    assertThat(codes(Fixture.INGRESO_VALIDO, "Moneda", "ZZZ")).isEmpty();
  }

  private List<FindingCode> codes(Fixture fixture, String... attributes) {
    Element comprobante = comprobante(fixture.read());
    for (int i = 0; i < attributes.length; i += 2) {
      comprobante.setAttribute(attributes[i], attributes[i + 1]);
    }
    return rules.check(comprobante).stream().map(Finding::code).toList();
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
