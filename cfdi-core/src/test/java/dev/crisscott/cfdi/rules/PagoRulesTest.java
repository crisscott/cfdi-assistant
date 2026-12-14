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

class PagoRulesTest {

  private static final String PAGOS = "http://www.sat.gob.mx/Pagos20";
  private static final String PAGO = "/cfdi:Comprobante/cfdi:Complemento/pago20:Pagos/pago20:Pago";
  private static final String DOCTO = PAGO + "/pago20:DoctoRelacionado";

  private final PagoRules rules = new PagoRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {"INGRESO_VALIDO", "TRASLADO_VALIDO", "PAGO_VALIDO", "PAGO_002_SIN_PAGOS"})
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.PAGO_008_FORMA_99,
            finding(FindingCode.PAGO_008, PAGO + "/@FormaDePagoP", null, "99")),
        Arguments.of(Fixture.PAGO_009_MONEDA_XXX,
            finding(FindingCode.PAGO_009, PAGO + "/@MonedaP", null, "XXX")),
        Arguments.of(Fixture.PAGO_010_SIN_TIPO_CAMBIO,
            finding(FindingCode.PAGO_010, PAGO + "/@TipoCambioP", "1", null)),
        Arguments.of(Fixture.PAGO_011_USD_SIN_TIPO_CAMBIO,
            finding(FindingCode.PAGO_011, PAGO + "/@MonedaP", "TipoCambioP", "USD")),
        Arguments.of(Fixture.PAGO_012_IMP_PAGADO_CERO,
            finding(FindingCode.PAGO_012, DOCTO + "/@ImpPagado", "0", "0")),
        Arguments.of(Fixture.PAGO_013_DECIMALES,
            finding(FindingCode.PAGO_013, PAGO + "/@Monto", "2", "1160.001")),
        Arguments.of(Fixture.PAGO_014_SALDO_INSOLUTO,
            finding(FindingCode.PAGO_014, DOCTO + "/@ImpSaldoInsoluto", "0.00", "10.00")),
        Arguments.of(Fixture.PAGO_015_SIN_EQUIVALENCIA,
            finding(FindingCode.PAGO_015, DOCTO + "/@MonedaDR", "EquivalenciaDR", "USD")),
        Arguments.of(Fixture.PAGO_016_EQUIVALENCIA,
            finding(FindingCode.PAGO_016, DOCTO + "/@EquivalenciaDR", "1", "2")),
        Arguments.of(Fixture.PAGO_017_PAGADO_MAYOR,
            finding(FindingCode.PAGO_017, PAGO + "/@Monto", "1200.00", "1160.00")),
        Arguments.of(Fixture.PAGO_018_MONTO_TOTAL,
            finding(FindingCode.PAGO_018,
                "/cfdi:Comprobante/cfdi:Complemento/pago20:Pagos/pago20:Totales/@MontoTotalPagos",
                "1160.00", "1160.01")),
        Arguments.of(Fixture.PAGO_019_CUENTA_EFECTIVO,
            finding(FindingCode.PAGO_019, PAGO + "/@CtaOrdenante", null, "01")),
        Arguments.of(Fixture.PAGO_020_SIN_BANCO_EXTRANJERO,
            finding(FindingCode.PAGO_020, PAGO + "/@RfcEmisorCtaOrd", "NomBancoOrdExt",
                "XEXX010101000")),
        Arguments.of(Fixture.PAGO_021_PATRON_CUENTA,
            finding(FindingCode.PAGO_021, PAGO + "/@CtaOrdenante",
                "[0-9]{10}|[0-9]{16}|[0-9]{18}", "12345678901")),
        Arguments.of(Fixture.PAGO_022_SIN_SELLO_PAGO,
            finding(FindingCode.PAGO_022, PAGO + "/@TipoCadPago", "SelloPago", "01")),
        Arguments.of(Fixture.PAGO_023_SIN_TIPO_CAD_PAGO,
            Finding.at(FindingCode.PAGO_023, PAGO + "/@CadPago")));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFinding(Fixture fixture, Finding expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactly(expected);
  }

  @Test
  void aForeignCurrencyPaymentAddsUpInPesos() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    Element pago = pagoElement(comprobante, "Pago");
    pago.setAttribute("MonedaP", "USD");
    pago.setAttribute("TipoCambioP", "17.733100");
    pago.setAttribute("Monto", "100.00");
    Element docto = pagoElement(comprobante, "DoctoRelacionado");
    docto.setAttribute("EquivalenciaDR", "17.7331");
    pagoElement(comprobante, "Totales").setAttribute("MontoTotalPagos", "1773.31");
    assertThat(rules.check(comprobante)).isEmpty();

    pagoElement(comprobante, "Totales").setAttribute("MontoTotalPagos", "1773.30");
    assertThat(rules.check(comprobante))
        .extracting(Finding::code, Finding::expected)
        .containsExactly(org.assertj.core.groups.Tuple.tuple(FindingCode.PAGO_018, "1773.31"));
  }

  @Test
  void paymentsInMxnAreAddedUpAcrossPagoNodes() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    Element pago = pagoElement(comprobante, "Pago");
    pago.getParentNode().appendChild(pago.cloneNode(true));
    assertThat(codes(comprobante)).containsExactly(FindingCode.PAGO_018);

    pagoElement(comprobante, "Totales").setAttribute("MontoTotalPagos", "2320.00");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void theSumOfImpPagadoIsOnlyCheckedWhenEveryDocumentIsInThePaymentCurrency() {
    Element comprobante = comprobante(Fixture.PAGO_017_PAGADO_MAYOR.read());
    Element docto = pagoElement(comprobante, "DoctoRelacionado");
    docto.setAttribute("MonedaDR", "USD");
    docto.setAttribute("EquivalenciaDR", "0.0564");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @ParameterizedTest
  @CsvSource({
    "1.000000, true",
    "1, true",
    "17.5, false",
    "abc, true",
  })
  void aPaymentInPesosHasTipoCambioOne(String tipoCambio, boolean valid) {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    pagoElement(comprobante, "Pago").setAttribute("TipoCambioP", tipoCambio);

    assertThat(codes(comprobante).contains(FindingCode.PAGO_010)).isNotEqualTo(valid);
  }

  @ParameterizedTest
  @CsvSource({
    "03, CtaBeneficiario, 123456789012345678, ",
    "03, CtaBeneficiario, 1234567890123456, PAGO_021",
    "06, CtaBeneficiario, 1234567890, PAGO_019",
    "06, CtaOrdenante, 1234567890, ",
    "04, CtaOrdenante, 1234567890123456, ",
    "04, TipoCadPago, 01, PAGO_019",
    "28, RfcEmisorCtaBen, AAA010101AAA, ",
    "12, RfcEmisorCtaBen, AAA010101AAA, PAGO_019",
  })
  void accountDataFollowsTheFormaDePago(
      String forma, String attribute, String value, FindingCode expected) {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    Element pago = pagoElement(comprobante, "Pago");
    pago.setAttribute("FormaDePagoP", forma);
    pago.setAttribute(attribute, value);

    List<FindingCode> codes = codes(comprobante).stream()
        .filter(code -> code != FindingCode.PAGO_022)
        .toList();
    if (expected == null) {
      assertThat(codes).isEmpty();
    } else {
      assertThat(codes).containsExactly(expected);
    }
  }

  @Test
  void aForeignBankOnlyNeedsItsNameWhenTheFormaAllowsTheAccount() {
    Element comprobante = comprobante(Fixture.PAGO_020_SIN_BANCO_EXTRANJERO.read());
    Element pago = pagoElement(comprobante, "Pago");
    pago.setAttribute("NomBancoOrdExt", "Banco de prueba");
    assertThat(rules.check(comprobante)).isEmpty();

    pago.removeAttribute("NomBancoOrdExt");
    pago.setAttribute("FormaDePagoP", "01");
    assertThat(codes(comprobante)).containsExactly(FindingCode.PAGO_019);
  }

  @Test
  void anUnknownFormaDePagoIsLeftToTheSchema() {
    Element comprobante = comprobante(Fixture.PAGO_019_CUENTA_EFECTIVO.read());
    pagoElement(comprobante, "Pago").setAttribute("FormaDePagoP", "77");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void theFullBankChainPasses() {
    Element comprobante = comprobante(Fixture.PAGO_022_SIN_SELLO_PAGO.read());
    pagoElement(comprobante, "Pago").setAttribute("SelloPago", "QUJD");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void aSaldoInsolutoBelowZeroIsReportedWithTheComputedValue() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    Element docto = pagoElement(comprobante, "DoctoRelacionado");
    docto.setAttribute("ImpSaldoAnt", "1000.00");

    assertThat(rules.check(comprobante))
        .containsExactly(
            Finding.at(FindingCode.PAGO_014, DOCTO + "/@ImpSaldoInsoluto")
                .withValues("-160.00", "0.00"));
  }

  @Test
  void amountsRejectedByTheSchemaAreSkipped() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    pagoElement(comprobante, "Pago").setAttribute("Monto", "mil");
    pagoElement(comprobante, "DoctoRelacionado").setAttribute("ImpPagado", "-5");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  private List<FindingCode> codes(Element comprobante) {
    return rules.check(comprobante).stream().map(Finding::code).toList();
  }

  private static Element pagoElement(Element comprobante, String name) {
    return (Element) comprobante.getElementsByTagNameNS(PAGOS, name).item(0);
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
