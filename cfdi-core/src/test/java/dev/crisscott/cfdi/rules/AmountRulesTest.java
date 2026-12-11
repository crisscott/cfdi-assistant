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

class AmountRulesTest {

  private static final String IMPUESTOS = "/cfdi:Comprobante/cfdi:Impuestos";

  private final AmountRules rules = new AmountRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO",
        "EGRESO_VALIDO",
        "INGRESO_CON_RETENCION_VALIDO",
        "RECEPTOR_RFC_GENERICO_VALIDO",
        "GLOBAL_VALIDO",
        "XSD_002_LEYENDAS_FISCALES"
      })
  void correctAmountsHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.TOTAL_001_SUBTOTAL,
            finding(FindingCode.TOTAL_001, "/cfdi:Comprobante/@SubTotal", "1501.00", "1500.00")),
        Arguments.of(Fixture.TOTAL_002_IMPORTE_CONCEPTO,
            finding(FindingCode.TOTAL_002,
                "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[1]/@Importe",
                "998.99 – 999.01", "1000.00")),
        Arguments.of(Fixture.TOTAL_003_DESCUENTO,
            finding(FindingCode.TOTAL_003, "/cfdi:Comprobante/@Descuento", "50.10", "50.00")),
        Arguments.of(Fixture.TOTAL_004_TOTAL,
            finding(FindingCode.TOTAL_004, "/cfdi:Comprobante/@Total", "1683.04", "1700.00")),
        Arguments.of(Fixture.TOTAL_005_DECIMALES,
            finding(FindingCode.TOTAL_005, "/cfdi:Comprobante/@Total", "2", "1683.040")),
        Arguments.of(Fixture.IMP_001_TRASLADO,
            finding(FindingCode.IMP_001,
                IMPUESTOS + "/cfdi:Traslados/cfdi:Traslado/@Importe", "232.14", "232.15")),
        Arguments.of(Fixture.IMP_002_RETENCION,
            finding(FindingCode.IMP_002,
                IMPUESTOS + "/cfdi:Retenciones/cfdi:Retencion/@Importe", "100.00", "90.00")),
        Arguments.of(Fixture.IMP_003_TOTAL_TRASLADADOS,
            finding(FindingCode.IMP_003,
                IMPUESTOS + "/@TotalImpuestosTrasladados", "232.14", "232.00")),
        Arguments.of(Fixture.IMP_004_TOTAL_RETENIDOS,
            finding(FindingCode.IMP_004,
                IMPUESTOS + "/@TotalImpuestosRetenidos", "100.00", "99.00")));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void eachBrokenFixtureProducesExactlyItsFinding(Fixture fixture, Finding expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactly(expected);
  }

  @Test
  void anIntegerCantidadAllowsTheWideSatTolerance() {
    // Cantidad "1" has no decimals, so the Anexo 20 accepts 0.5–1.5 units: 1 × 999.00 ≈ 1000.00.
    String xml = Fixture.INGRESO_VALIDO.read().replace("ValorUnitario=\"1000.00\"", "ValorUnitario=\"999.00\"");

    assertThat(rules.check(comprobante(xml))).isEmpty();
  }

  @Test
  void anUnknownCurrencySkipsTheDecimalCheck() {
    String xml =
        Fixture.TOTAL_005_DECIMALES.read().replace("Moneda=\"MXN\"", "Moneda=\"BOB\"");

    assertThat(rules.check(comprobante(xml))).isEmpty();
  }

  @Test
  void aDescuentoWithoutDiscountedConceptosIsReported() {
    String xml =
        Fixture.EGRESO_VALIDO.read().replace("SubTotal=\"100.00\"", "SubTotal=\"100.00\" Descuento=\"5.00\"");

    assertThat(rules.check(comprobante(xml)))
        .extracting(Finding::code)
        .contains(FindingCode.TOTAL_003);
  }

  @Test
  void theTotalIncludesLocalTaxes() {
    String xml =
        Fixture.EGRESO_VALIDO.read()
            .replace("Total=\"116.00\"", "Total=\"118.00\"")
            .replace(
                "</cfdi:Comprobante>",
                "<cfdi:Complemento><implocal:ImpuestosLocales"
                    + " xmlns:implocal=\"http://www.sat.gob.mx/implocal\" version=\"1.0\""
                    + " TotaldeRetenciones=\"0.00\" TotaldeTraslados=\"2.00\"/></cfdi:Complemento>"
                    + "</cfdi:Comprobante>");

    assertThat(rules.check(comprobante(xml))).isEmpty();
  }

  @Test
  void skipsAmountsThatAreNotNumbers() {
    assertThat(rules.check(comprobante(Fixture.XSD_001_TOTAL_NO_NUMERICO.read()))).isEmpty();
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
