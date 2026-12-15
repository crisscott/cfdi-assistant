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

class NominaItemRulesTest {

  private static final String NOMINA12 = "http://www.sat.gob.mx/nomina12";
  private static final String NOMINA = "/cfdi:Comprobante/cfdi:Complemento/nomina12:Nomina";
  private static final String PERCEPCIONES = NOMINA + "/nomina12:Percepciones";
  private static final String PERCEPCION = PERCEPCIONES + "/nomina12:Percepcion";
  private static final String DEDUCCIONES = NOMINA + "/nomina12:Deducciones";
  private static final String OTRO_PAGO = NOMINA + "/nomina12:OtrosPagos/nomina12:OtroPago";

  private final NominaItemRules rules = new NominaItemRules();

  @ParameterizedTest
  @EnumSource(value = Fixture.class, names = {"INGRESO_VALIDO", "PAGO_VALIDO", "NOMINA_VALIDO"})
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    String jubilacion = PERCEPCIONES + "/nomina12:JubilacionPensionRetiro";
    String compensacion = OTRO_PAGO + "/nomina12:CompensacionSaldosAFavor";
    return Stream.of(
        Arguments.of(Fixture.NOM_028_IMPORTE_GRAVADO,
            List.of(
                finding(FindingCode.NOM_028, PERCEPCIONES + "/@TotalSueldos", "9900.00",
                    "10000.00"),
                finding(FindingCode.NOM_028, PERCEPCIONES + "/@TotalGravado", "9400.00",
                    "9500.00"))),
        Arguments.of(Fixture.NOM_029_TOTAL_GRAVADO,
            List.of(
                finding(FindingCode.NOM_028, PERCEPCIONES + "/@TotalGravado", "9500.00",
                    "9400.00"),
                finding(FindingCode.NOM_029, PERCEPCIONES, "9900.00", "10000.00"))),
        Arguments.of(Fixture.NOM_030_PERCEPCION_EN_CERO,
            List.of(finding(FindingCode.NOM_030, PERCEPCION + "[3]", "> 0", "0.00"))),
        Arguments.of(Fixture.NOM_031_TOTAL_JUBILACION,
            List.of(finding(FindingCode.NOM_031,
                PERCEPCIONES + "/@TotalJubilacionPensionRetiro", null, "0.00"))),
        Arguments.of(Fixture.NOM_032_MONTO_DIARIO,
            List.of(
                finding(FindingCode.NOM_031, jubilacion, null,
                    "nomina12:JubilacionPensionRetiro"),
                finding(FindingCode.NOM_032, jubilacion + "/@MontoDiario", null, "100.00"))),
        Arguments.of(Fixture.NOM_033_ACCIONES,
            List.of(finding(FindingCode.NOM_033, PERCEPCION + "[1]/nomina12:AccionesOTitulos",
                null, "nomina12:AccionesOTitulos"))),
        Arguments.of(Fixture.NOM_034_HORAS_EXTRA,
            List.of(finding(FindingCode.NOM_034, PERCEPCION + "[1]/nomina12:HorasExtra", null,
                "nomina12:HorasExtra"))),
        Arguments.of(Fixture.NOM_035_SIN_INCAPACIDADES,
            List.of(finding(FindingCode.NOM_035, DEDUCCIONES, "nomina12:Incapacidades", null))),
        Arguments.of(Fixture.NOM_036_IMPORTE_INCAPACIDAD,
            List.of(finding(FindingCode.NOM_036, DEDUCCIONES, "300.00", "200.00"))),
        Arguments.of(Fixture.NOM_037_IMPUESTOS_RETENIDOS,
            List.of(finding(FindingCode.NOM_037, DEDUCCIONES + "/@TotalImpuestosRetenidos",
                "1100.00", "1200.00"))),
        Arguments.of(Fixture.NOM_038_DEDUCCION_EN_CERO,
            List.of(finding(FindingCode.NOM_038,
                DEDUCCIONES + "/nomina12:Deduccion[1]/@Importe", "> 0", "0.00"))),
        Arguments.of(Fixture.NOM_039_SIN_SUBSIDIO,
            List.of(finding(FindingCode.NOM_039, OTRO_PAGO, "nomina12:SubsidioAlEmpleo", null))),
        Arguments.of(Fixture.NOM_040_OTRO_PAGO_EN_CERO,
            List.of(finding(FindingCode.NOM_040, OTRO_PAGO + "[2]/@Importe", "> 0", "0.00"))),
        Arguments.of(Fixture.NOM_041_SALDO_A_FAVOR,
            List.of(finding(FindingCode.NOM_041, compensacion + "/@SaldoAFavor", "≥ 200.00",
                "100.00"))),
        Arguments.of(Fixture.NOM_042_ANIO_COMPENSACION,
            List.of(finding(FindingCode.NOM_042, compensacion + "/@Año", "2025", "2026"))),
        Arguments.of(Fixture.NOM_043_REGIMEN_SUBSIDIO,
            List.of(finding(FindingCode.NOM_043, OTRO_PAGO + "/@TipoOtroPago", null, "002"))),
        Arguments.of(Fixture.NOM_044_SUBSIDIO_PAGADO,
            List.of(finding(FindingCode.NOM_044, OTRO_PAGO + "/@Importe", "≤ 5.00", "10.00"))));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFindings(Fixture fixture, List<Finding> expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactlyElementsOf(expected);
  }

  @Test
  void aRetirementInOnePaymentNeedsItsNodeAndTotal() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    percepcion(comprobante, 1).setAttribute("TipoPercepcion", "039");

    assertThat(rules.check(comprobante))
        .extracting(Finding::code, Finding::expected)
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(FindingCode.NOM_028, "500.00"),
            org.assertj.core.groups.Tuple.tuple(FindingCode.NOM_031,
                "TotalJubilacionPensionRetiro"),
            org.assertj.core.groups.Tuple.tuple(FindingCode.NOM_031,
                "nomina12:JubilacionPensionRetiro"));
  }

  @Test
  void installmentsNeedMontoDiario() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    Element percepciones = nomina(comprobante, "Percepciones");
    percepcion(comprobante, 1).setAttribute("TipoPercepcion", "044");
    percepciones.setAttribute("TotalSueldos", "500.00");
    percepciones.setAttribute("TotalJubilacionPensionRetiro", "9500.00");
    Element jubilacion = child(percepciones, "JubilacionPensionRetiro");
    jubilacion.setAttribute("TotalParcialidad", "9500.00");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.NOM_032, PERCEPCIONES + "/nomina12:JubilacionPensionRetiro",
                "MontoDiario", null));

    jubilacion.setAttribute("MontoDiario", "633.33");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void separationNeedsItsNode() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    Element percepciones = nomina(comprobante, "Percepciones");
    percepcion(comprobante, 2).setAttribute("TipoPercepcion", "025");
    percepciones.setAttribute("TotalSueldos", "9500.00");
    percepciones.setAttribute("TotalSeparacionIndemnizacion", "500.00");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.NOM_031, PERCEPCIONES, "nomina12:SeparacionIndemnizacion",
                null));
  }

  @Test
  void overtimeAndSharesNeedTheirNodes() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    percepcion(comprobante, 1).setAttribute("TipoPercepcion", "019");
    percepcion(comprobante, 2).setAttribute("TipoPercepcion", "045");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.NOM_034, PERCEPCION + "[1]", "nomina12:HorasExtra", null),
            finding(FindingCode.NOM_033, PERCEPCION + "[2]", "nomina12:AccionesOTitulos",
                null));
  }

  @Test
  void aDisabilityPercepcionMatchesItsIncapacidades() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    percepcion(comprobante, 2).setAttribute("TipoPercepcion", "014");
    Element incapacidad = child(child(nomina(comprobante, "Nomina"), "Incapacidades"),
        "Incapacidad");
    incapacidad.setAttribute("ImporteMonetario", "500.00");

    assertThat(rules.check(comprobante)).isEmpty();

    incapacidad.setAttribute("ImporteMonetario", "400.00");
    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.NOM_036, PERCEPCIONES, "500.00", "400.00"));
  }

  @Test
  void withheldTaxesNeedTheirTotal() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    nomina(comprobante, "Deducciones").removeAttribute("TotalImpuestosRetenidos");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.NOM_037, DEDUCCIONES, "1200.00", null));
  }

  @Test
  void withheldTaxesNeedAnIsrDeduccion() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    deduccion(comprobante, 2).setAttribute("TipoDeduccion", "004");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.NOM_037, DEDUCCIONES + "/@TotalImpuestosRetenidos", null,
                "1200.00"));
  }

  @ParameterizedTest
  @CsvSource({
    "2026-11-30, 2025, ",
    "2026-12-15, 2026, ",
    "2026-12-15, 2025, ",
    "2026-12-15, 2024, '2025, 2026'",
    "2026-01-15, 2026, 2025",
  })
  void theCompensationYearDependsOnFechaPago(String fechaPago, String anio, String expected) {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    nomina(comprobante, "Nomina").setAttribute("FechaPago", fechaPago);
    Element compensacion = child(nomina(comprobante, "OtroPago"), "CompensacionSaldosAFavor");
    compensacion.setAttribute("SaldoAFavor", "100.00");
    compensacion.setAttribute("RemanenteSalFav", "0.00");
    compensacion.setAttribute("Año", anio);

    List<Finding> findings = rules.check(comprobante);

    if (expected == null) {
      assertThat(findings).isEmpty();
    } else {
      assertThat(findings).extracting(Finding::code, Finding::expected)
          .containsExactly(org.assertj.core.groups.Tuple.tuple(FindingCode.NOM_042, expected));
    }
  }

  @Test
  void salariedEmployeesNeedTheSubsidyUnlessAdjusted() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    Element otroPago = nomina(comprobante, "OtroPago");
    otroPago.setAttribute("TipoOtroPago", "999");
    otroPago.setAttribute("Importe", "10.00");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.NOM_043, NOMINA, "TipoOtroPago 002", null));

    otroPago.setAttribute("TipoOtroPago", "007");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void compensationNeedsItsNode() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    Element otroPago = child(nomina(comprobante, "OtrosPagos"), "OtroPago");
    otroPago.setAttribute("TipoOtroPago", "004");
    otroPago.setAttribute("Importe", "10.00");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.NOM_039, OTRO_PAGO + "[2]", "nomina12:CompensacionSaldosAFavor",
                null));
  }

  @Test
  void valuesTheSchemaRejectsAreSkipped() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    percepcion(comprobante, 1).setAttribute("ImporteGravado", "mucho");
    deduccion(comprobante, 1).setAttribute("Importe", "nada");
    deduccion(comprobante, 2).setAttribute("Importe", "poco");
    nomina(comprobante, "OtroPago").setAttribute("Importe", "cero");
    nomina(comprobante, "Nomina").setAttribute("FechaPago", "hoy");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  private static Element percepcion(Element comprobante, int position) {
    return (Element) comprobante.getElementsByTagNameNS(NOMINA12, "Percepcion")
        .item(position - 1);
  }

  private static Element deduccion(Element comprobante, int position) {
    return (Element) comprobante.getElementsByTagNameNS(NOMINA12, "Deduccion")
        .item(position - 1);
  }

  private static Element nomina(Element comprobante, String name) {
    return (Element) comprobante.getElementsByTagNameNS(NOMINA12, name).item(0);
  }

  private static Element child(Element parent, String name) {
    Element element = parent.getOwnerDocument().createElementNS(NOMINA12, "nomina12:" + name);
    parent.appendChild(element);
    return element;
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
