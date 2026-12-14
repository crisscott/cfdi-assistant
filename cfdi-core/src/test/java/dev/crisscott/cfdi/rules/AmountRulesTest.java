package dev.crisscott.cfdi.rules;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Element;

class AmountRulesTest {

  private static final String IMPUESTOS = "/cfdi:Comprobante/cfdi:Impuestos";
  private static final String CONCEPTO_1 = "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[1]";
  private static final String CFDI_NS = "http://www.sat.gob.mx/cfd/4";
  private static final Set<FindingCode> TAX_LIMITS = EnumSet.of(FindingCode.IMP_005, FindingCode.IMP_006);

  private static final String CFDI = "http://www.sat.gob.mx/cfd/4";
  private static final String CONCEPTO_2 = "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[2]";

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
        "XSD_002_LEYENDAS_FISCALES",
        "CONCEPTOS_DETALLE_VALIDO"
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
                IMPUESTOS + "/@TotalImpuestosRetenidos", "100.00", "99.00")),
        Arguments.of(Fixture.IMP_005_TRASLADO,
            finding(FindingCode.IMP_005,
                CONCEPTO_1 + "/cfdi:Impuestos/cfdi:Traslados/cfdi:Traslado/@Importe",
                "159.99 – 160.01", "160.02")),
        Arguments.of(Fixture.IMP_006_RETENCION,
            finding(FindingCode.IMP_006,
                CONCEPTO_1 + "/cfdi:Impuestos/cfdi:Retenciones/cfdi:Retencion/@Importe",
                "99.99 – 100.01", "100.02")),
        Arguments.of(Fixture.TOTAL_005_RETENCION_DECIMALES,
            finding(FindingCode.TOTAL_005,
                IMPUESTOS + "/cfdi:Retenciones/cfdi:Retencion/@Importe", "2", "100.000")),
        Arguments.of(Fixture.TOTAL_007_DESCUENTO_DECIMALES,
            finding(FindingCode.TOTAL_007, CONCEPTO_2 + "/@Descuento", "2", "50.100")),
        Arguments.of(Fixture.TOTAL_008_DESCUENTO_MAYOR_IMPORTE,
            finding(FindingCode.TOTAL_008, CONCEPTO_2 + "/@Descuento", "501.00", "501.01")),
        Arguments.of(Fixture.TOTAL_009_VALOR_UNITARIO_CERO,
            finding(FindingCode.TOTAL_009,
                "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[3]/@ValorUnitario", null, "0.00")),
        Arguments.of(Fixture.TOTAL_011_PARTE_IMPORTE,
            finding(FindingCode.TOTAL_011,
                "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[1]/cfdi:Parte/@Importe",
                "4.99 – 15.01", "20.00")),
        Arguments.of(Fixture.TOTAL_010_PARTE_VALOR_UNITARIO_CERO,
            finding(FindingCode.TOTAL_010,
                "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[1]/cfdi:Parte/@ValorUnitario",
                null, "0.00")));
  }

  @Test
  void descuentoAboveSubTotalAlsoBreaksTheSumOfTheConceptos() {
    assertThat(rules.check(comprobante(Fixture.TOTAL_006_DESCUENTO_MAYOR_SUBTOTAL.read())))
        .containsExactly(
            finding(FindingCode.TOTAL_003, "/cfdi:Comprobante/@Descuento", "0.00", "100.01"),
            finding(FindingCode.TOTAL_006, "/cfdi:Comprobante/@Descuento", "100.00", "100.01"));
  }

  @Test
  void descuentoEqualByValueIsNotAbove() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    Element concepto = (Element) comprobante.getElementsByTagNameNS(CFDI, "Concepto").item(1);
    concepto.setAttribute("Descuento", "501.0");
    comprobante.setAttribute("Descuento", "501.0");
    assertThat(codes(comprobante)).doesNotContain(FindingCode.TOTAL_007, FindingCode.TOTAL_008);
  }

  @Test
  void descuentoTheSchemaRejectsIsSkipped() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    Element concepto = (Element) comprobante.getElementsByTagNameNS(CFDI, "Concepto").item(1);
    concepto.setAttribute("Descuento", "abc");
    comprobante.setAttribute("Descuento", "9999.1234567");
    assertThat(codes(comprobante))
        .doesNotContain(FindingCode.TOTAL_006, FindingCode.TOTAL_007, FindingCode.TOTAL_008);
  }

  @Test
  void zeroPriceIsAllowedInTrasladoAndPago() {
    for (String tipo : new String[] {"T", "P"}) {
      Element comprobante = comprobante(Fixture.TOTAL_009_VALOR_UNITARIO_CERO.read());
      comprobante.setAttribute("TipoDeComprobante", tipo);
      assertThat(codes(comprobante)).doesNotContain(FindingCode.TOTAL_009);
    }
  }

  @Test
  void parteWithoutImporteIsNotChecked() {
    Element comprobante = comprobante(Fixture.TOTAL_011_PARTE_IMPORTE.read());
    ((Element) comprobante.getElementsByTagNameNS(CFDI, "Parte").item(0)).removeAttribute("Importe");
    assertThat(codes(comprobante)).doesNotContain(FindingCode.TOTAL_011);
  }

  @Test
  void parteWithoutValorUnitarioIsNotChecked() {
    Element comprobante = comprobante(Fixture.TOTAL_010_PARTE_VALOR_UNITARIO_CERO.read());
    ((Element) comprobante.getElementsByTagNameNS(CFDI, "Parte").item(0))
        .removeAttribute("ValorUnitario");
    assertThat(codes(comprobante)).doesNotContain(FindingCode.TOTAL_010);
  }

  private List<FindingCode> codes(Element comprobante) {
    return rules.check(comprobante).stream().map(Finding::code).toList();
  }

  @Test
  void subTotalOfATrasladoIsNotTheSumOfItsConceptos() {
    assertThat(rules.check(comprobante(Fixture.TRASLADO_VALIDO.read()))).isEmpty();
    Element ingresoAsPago = comprobante(Fixture.INGRESO_VALIDO.read());
    ingresoAsPago.setAttribute("TipoDeComprobante", "P");
    ingresoAsPago.setAttribute("SubTotal", "0");
    assertThat(rules.check(ingresoAsPago))
        .noneMatch(finding -> finding.code() == FindingCode.TOTAL_001);
  }

  @Test
  void comprobanteTrasladoBaseAndImporteFollowTheCurrencyDecimals() {
    String traslado = IMPUESTOS + "/cfdi:Traslados/cfdi:Traslado";
    assertThat(rules.check(comprobante(Fixture.TOTAL_005_TRASLADO_DECIMALES.read())))
        .containsExactly(
            finding(FindingCode.TOTAL_005, traslado + "/@Base", "2", "1450.900"),
            finding(FindingCode.TOTAL_005, traslado + "/@Importe", "2", "232.140"));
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

  @ParameterizedTest
  @CsvSource({
    // Base 1000.00 × 0.16: limits 159.9992 → 159.99 and 160.0007999… → 160.01.
    "1000.00, 0.160000, 159.99, true",
    "1000.00, 0.160000, 160.01, true",
    "1000.00, 0.160000, 159.98, false",
    "1000.00, 0.160000, 160.02, false",
    // Anexo 20 example: Base × TasaOCuota = 924.224956, limits 924.22 and 924.23.
    "5776.405975, 0.160000, 924.22, true",
    "5776.405975, 0.160000, 924.23, true",
    "5776.405975, 0.160000, 924.21, false",
    "5776.405975, 0.160000, 924.24, false",
    // A Base without decimals allows ± 0.5: 159.92 – 160.08.
    "1000, 0.160000, 159.92, true",
    "1000, 0.160000, 160.08, true",
    "1000, 0.160000, 159.91, false",
    "1000, 0.160000, 160.09, false"
  })
  void aTrasladoImporteMustBeWithinTheAnexo20Limits(
      String base, String tasaOCuota, String importe, boolean accepted) {
    List<Finding> findings =
        taxFindings(Fixture.INGRESO_VALIDO, "Traslado",
            "Base", base, "TasaOCuota", tasaOCuota, "Importe", importe);

    if (accepted) {
      assertThat(findings).isEmpty();
    } else {
      assertThat(findings).extracting(Finding::code).containsExactly(FindingCode.IMP_005);
    }
  }

  @ParameterizedTest
  @CsvSource({"99.99, true", "100.01, true", "99.98, false", "100.02, false"})
  void aRetencionImporteMustBeWithinTheAnexo20Limits(String importe, boolean accepted) {
    // Base 1000.00 × 0.10: limits 99.9995 → 99.99 and 100.0004999… → 100.01.
    List<Finding> findings =
        taxFindings(Fixture.INGRESO_CON_RETENCION_VALIDO, "Retencion", "Importe", importe);

    if (accepted) {
      assertThat(findings).isEmpty();
    } else {
      assertThat(findings).extracting(Finding::code).containsExactly(FindingCode.IMP_006);
    }
  }

  @Test
  void anExentoRetencionIsLeftToAnotherRule() {
    // CFDI40184 forbids it; IMP-006 only checks Tasa and Cuota.
    assertThat(taxFindings(Fixture.INGRESO_CON_RETENCION_VALIDO, "Retencion",
            "TipoFactor", "Exento", "Importe", "999.99"))
        .isEmpty();
  }

  @Test
  void theFindingShowsTheRangeLikeTotal002() {
    assertThat(taxFindings(Fixture.INGRESO_VALIDO, "Traslado", "Base", "1000", "Importe", "160.09"))
        .containsExactly(
            finding(FindingCode.IMP_005,
                CONCEPTO_1 + "/cfdi:Impuestos/cfdi:Traslados/cfdi:Traslado/@Importe",
                "159.92 – 160.08", "160.09"));
  }

  @Test
  void aCuotaIsCheckedLikeATasa() {
    assertThat(taxFindings(Fixture.INGRESO_VALIDO, "Traslado",
            "TipoFactor", "Cuota", "Base", "100.00", "TasaOCuota", "1.500000", "Importe", "151.00"))
        .extracting(Finding::code)
        .containsExactly(FindingCode.IMP_005);
    assertThat(taxFindings(Fixture.INGRESO_VALIDO, "Traslado",
            "TipoFactor", "Cuota", "Base", "100.00", "TasaOCuota", "1.500000", "Importe", "150.00"))
        .isEmpty();
  }

  @Test
  void anExentoTrasladoIsNotChecked() {
    assertThat(taxFindings(Fixture.INGRESO_VALIDO, "Traslado",
            "TipoFactor", "Exento", "TasaOCuota", null, "Importe", null))
        .isEmpty();
  }

  @ParameterizedTest
  @CsvSource(
      nullValues = "NULL",
      value = {
        "Base, NULL",
        "TasaOCuota, NULL",
        "Importe, NULL",
        "Importe, abc",
        "Importe, 1.6E2",
        "Importe, -160.00",
        "Base, 0",
        "Base, 0.00",
        "Base, 0.0000001",
        "Base, 1000.0000001",
        "Importe, 160.0200001",
        "TasaOCuota, 0.1600001",
        "TipoFactor, Otro"
      })
  void skipsTaxesWithValuesTheSchemaRejects(String attribute, String value) {
    assertThat(taxFindings(Fixture.INGRESO_VALIDO, "Traslado",
            "Importe", "999.99", attribute, value))
        .isEmpty();
  }

  @Test
  void trailingZerosDoNotCountAsDecimals() {
    // fractionDigits ignores trailing zeros: 160.020000000 has 2 significant decimals.
    assertThat(taxFindings(Fixture.INGRESO_VALIDO, "Traslado", "Importe", "160.020000000"))
        .extracting(Finding::code)
        .containsExactly(FindingCode.IMP_005);
  }

  @Test
  void valuesAreReadWithoutSurroundingSpaces() {
    assertThat(taxFindings(Fixture.INGRESO_VALIDO, "Traslado",
            "TipoFactor", " Tasa ", "Base", " 1000.00 ", "Importe", " 160.01 "))
        .isEmpty();
  }

  @Test
  void eachTaxOutsideItsRangeIsReported() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    var traslados = comprobante.getElementsByTagNameNS(CFDI_NS, "Traslado");
    ((Element) traslados.item(0)).setAttribute("Importe", "161.00");
    ((Element) traslados.item(1)).setAttribute("Importe", "73.00");

    assertThat(rules.check(comprobante))
        .filteredOn(f -> TAX_LIMITS.contains(f.code()))
        .extracting(Finding::path)
        .containsExactly(
            CONCEPTO_1 + "/cfdi:Impuestos/cfdi:Traslados/cfdi:Traslado/@Importe",
            "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[2]/cfdi:Impuestos/cfdi:Traslados/cfdi:Traslado/@Importe");
  }

  /**
   * The IMP-005/IMP-006 findings after changing the first {@code node} of the fixture (the one of
   * the first concepto) with name/value pairs; a null value removes the attribute.
   */
  private List<Finding> taxFindings(Fixture fixture, String node, String... changes) {
    Element comprobante = comprobante(fixture.read());
    Element impuesto = (Element) comprobante.getElementsByTagNameNS(CFDI_NS, node).item(0);
    for (int i = 0; i < changes.length; i += 2) {
      if (changes[i + 1] == null) {
        impuesto.removeAttribute(changes[i]);
      } else {
        impuesto.setAttribute(changes[i], changes[i + 1]);
      }
    }
    return rules.check(comprobante).stream().filter(f -> TAX_LIMITS.contains(f.code())).toList();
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
