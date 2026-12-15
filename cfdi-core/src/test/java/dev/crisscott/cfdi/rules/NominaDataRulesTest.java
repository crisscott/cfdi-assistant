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

class NominaDataRulesTest {

  private static final String NOMINA12 = "http://www.sat.gob.mx/nomina12";
  private static final String NOMINA = "/cfdi:Comprobante/cfdi:Complemento/nomina12:Nomina";
  private static final String EMISOR = NOMINA + "/nomina12:Emisor";
  private static final String RECEPTOR = NOMINA + "/nomina12:Receptor";

  private final NominaDataRules rules = new NominaDataRules();

  @ParameterizedTest
  @EnumSource(value = Fixture.class, names = {"INGRESO_VALIDO", "PAGO_VALIDO", "NOMINA_VALIDO"})
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.NOM_012_SIN_TOTALES,
            List.of(finding(FindingCode.NOM_012, NOMINA, "TotalPercepciones", null))),
        Arguments.of(Fixture.NOM_013_EXTRAORDINARIA,
            List.of(finding(FindingCode.NOM_013, RECEPTOR + "/@PeriodicidadPago", "99", "04"))),
        Arguments.of(Fixture.NOM_014_FECHA_INICIAL,
            List.of(finding(FindingCode.NOM_014, NOMINA + "/@FechaInicialPago", "2026-11-30",
                "2026-12-01"))),
        Arguments.of(Fixture.NOM_015_SIN_DEDUCCIONES,
            List.of(finding(FindingCode.NOM_015, NOMINA + "/@TotalDeducciones",
                "nomina12:Deducciones", "1500.00"))),
        Arguments.of(Fixture.NOM_016_TOTAL_DEDUCCIONES,
            List.of(finding(FindingCode.NOM_016, NOMINA + "/@TotalDeducciones", "1600.00",
                "1500.00"))),
        Arguments.of(Fixture.NOM_017_SIN_REGISTRO_PATRONAL,
            List.of(finding(FindingCode.NOM_017, EMISOR, "RegistroPatronal", null))),
        Arguments.of(Fixture.NOM_018_SIN_RIESGO_PUESTO,
            List.of(finding(FindingCode.NOM_018, RECEPTOR, "RiesgoPuesto", null))),
        Arguments.of(Fixture.NOM_019_MONTO_RECURSO_PROPIO,
            List.of(finding(FindingCode.NOM_019,
                EMISOR + "/nomina12:EntidadSNCF/@MontoRecursoPropio", null, "100.00"))),
        Arguments.of(Fixture.NOM_020_RECURSO_PROPIO_TOTAL,
            List.of(finding(FindingCode.NOM_020,
                EMISOR + "/nomina12:EntidadSNCF/@MontoRecursoPropio", "< 10000.00",
                "10000.00"))),
        Arguments.of(Fixture.NOM_021_INICIO_RELACION,
            List.of(finding(FindingCode.NOM_021, RECEPTOR + "/@FechaInicioRelLaboral",
                "≤ 2026-11-30", "2026-12-01"))),
        Arguments.of(Fixture.NOM_022_ANTIGUEDAD,
            List.of(finding(FindingCode.NOM_022, RECEPTOR + "/@Antigüedad", "≤ P360W",
                "P400W"))),
        Arguments.of(Fixture.NOM_023_REGIMEN,
            List.of(finding(FindingCode.NOM_023, RECEPTOR + "/@TipoRegimen", "05 – 99", "02"))),
        Arguments.of(Fixture.NOM_024_CUENTA_LONGITUD,
            List.of(finding(FindingCode.NOM_024, RECEPTOR + "/@CuentaBancaria",
                "10, 11, 16, 18", "12"))),
        Arguments.of(Fixture.NOM_025_SIN_BANCO,
            List.of(finding(FindingCode.NOM_025, RECEPTOR, "Banco", null))),
        Arguments.of(Fixture.NOM_026_ENTIDAD_FEDERATIVA,
            List.of(finding(FindingCode.NOM_026, RECEPTOR + "/@ClaveEntFed", null, "TX"))),
        Arguments.of(Fixture.NOM_027_PORCENTAJE_TIEMPO,
            List.of(finding(FindingCode.NOM_027, RECEPTOR, "100", "50"))));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFindings(Fixture fixture, List<Finding> expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactlyElementsOf(expected);
  }

  @Test
  void anOrdinaryPayrollIsNotPaidWithPeriodicity99() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    nomina(comprobante, "Receptor").setAttribute("PeriodicidadPago", "99");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.NOM_013, RECEPTOR + "/@PeriodicidadPago", "≠ 99", "99"));
  }

  @Test
  void aRegistroPatronalIsNotRecordedForContract99() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    Element receptor = nomina(comprobante, "Receptor");
    receptor.setAttribute("TipoContrato", "99");
    receptor.setAttribute("TipoRegimen", "09");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.NOM_017, EMISOR + "/@RegistroPatronal", null, "B5510768108"));
  }

  @Test
  void mixedIncomeNeedsMontoRecursoPropio() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    Element entidad = child(nomina(comprobante, "Emisor"), "EntidadSNCF");
    entidad.setAttribute("OrigenRecurso", "IM");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.NOM_019, EMISOR + "/nomina12:EntidadSNCF", "MontoRecursoPropio",
                null));

    entidad.setAttribute("MontoRecursoPropio", "9999.99");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @ParameterizedTest
  @CsvSource({
    "2026-11-01, P30D, ",
    "2026-11-01, P1M, ",
    "2026-11-01, P31D, ≤ P1M",
    "2025-11-30, P1Y1D, ",
    "2025-11-30, P1Y2D, ≤ P1Y1D",
    "2026-11-24, P1W, ",
    "2026-11-25, P1W, ≤ P0W",
    "2026-11-30, P0W, ",
  })
  void seniorityCountsBothDates(String inicio, String antiguedad, String expected) {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    Element receptor = nomina(comprobante, "Receptor");
    receptor.setAttribute("FechaInicioRelLaboral", inicio);
    receptor.setAttribute("Antigüedad", antiguedad);

    List<Finding> findings = rules.check(comprobante);

    if (expected == null) {
      assertThat(findings).isEmpty();
    } else {
      assertThat(findings)
          .containsExactly(
              finding(FindingCode.NOM_022, RECEPTOR + "/@Antigüedad", expected, antiguedad));
    }
  }

  @ParameterizedTest
  @CsvSource({
    "123456789012345678, 002, NOM_025",
    "123456789012345678, , ",
    "1234567890, 002, ",
    "12345678901, , NOM_025",
  })
  void bancoDependsOnTheKindOfAccount(String cuenta, String banco, FindingCode expected) {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    Element receptor = nomina(comprobante, "Receptor");
    receptor.setAttribute("CuentaBancaria", cuenta);
    if (banco != null) {
      receptor.setAttribute("Banco", banco);
    }

    List<Finding> findings = rules.check(comprobante);

    if (expected == null) {
      assertThat(findings).isEmpty();
    } else {
      assertThat(findings).extracting(Finding::code).containsExactly(expected);
    }
  }

  @Test
  void otrosPagosNeedTheirTotal() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    nomina(comprobante, "Nomina").removeAttribute("TotalOtrosPagos");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.NOM_016, NOMINA, "0.00", null));
  }

  @Test
  void subcontractingTimeAddsUpTo100() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    Element receptor = nomina(comprobante, "Receptor");
    child(receptor, "SubContratacion").setAttribute("PorcentajeTiempo", "60.5");
    child(receptor, "SubContratacion").setAttribute("PorcentajeTiempo", "39.500");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void valuesTheSchemaRejectsAreSkipped() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    nomina(comprobante, "Nomina").setAttribute("FechaInicialPago", "mañana");
    nomina(comprobante, "Deducciones").setAttribute("TotalImpuestosRetenidos", "mucho");
    Element receptor = nomina(comprobante, "Receptor");
    receptor.setAttribute("Antigüedad", "dos años");
    receptor.setAttribute("TipoContrato", "uno");
    receptor.setAttribute("CuentaBancaria", "cuenta");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void everyNominaIsCheckedOnItsOwn() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    Element nomina = nomina(comprobante, "Nomina");
    Element copy = (Element) nomina.cloneNode(true);
    nomina.getParentNode().appendChild(copy);
    copy.setAttribute("TipoNomina", "E");

    assertThat(rules.check(comprobante)).extracting(Finding::code)
        .containsExactly(FindingCode.NOM_013);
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
