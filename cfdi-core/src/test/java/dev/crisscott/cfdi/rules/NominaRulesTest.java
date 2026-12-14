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

class NominaRulesTest {

  private static final String CFDI = "http://www.sat.gob.mx/cfd/4";
  private static final String NOMINA12 = "http://www.sat.gob.mx/nomina12";
  private static final String ROOT = "/cfdi:Comprobante";
  private static final String CONCEPTO = ROOT + "/cfdi:Conceptos/cfdi:Concepto";
  private static final String NOMINA = ROOT + "/cfdi:Complemento/nomina12:Nomina";

  private final NominaRules rules = new NominaRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {"INGRESO_VALIDO", "PAGO_VALIDO", "NOMINA_VALIDO", "TRASLADO_VALIDO"})
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.NOM_001_INGRESO_CON_NOMINA,
            List.of(finding(FindingCode.NOM_001, NOMINA, "N", "I"))),
        Arguments.of(Fixture.NOM_002_SIN_NOMINA,
            List.of(finding(FindingCode.NOM_002, ROOT, "nomina12:Nomina", null))),
        Arguments.of(Fixture.NOM_003_EXPORTACION,
            List.of(finding(FindingCode.NOM_003, ROOT + "/@Exportacion", "01", "03"))),
        Arguments.of(Fixture.NOM_004_UNIDAD,
            List.of(finding(FindingCode.NOM_004, CONCEPTO + "/@Unidad", null, "Actividad"))),
        Arguments.of(Fixture.NOM_005_RECEPTOR_MORAL,
            List.of(finding(FindingCode.NOM_005, ROOT + "/cfdi:Receptor/@Rfc", null,
                "URE180429TM6"))),
        Arguments.of(Fixture.NOM_006_DOS_CONCEPTOS,
            List.of(finding(FindingCode.NOM_006, ROOT + "/cfdi:Conceptos", "1", "2"))),
        Arguments.of(Fixture.NOM_007_DESCRIPCION,
            List.of(finding(FindingCode.NOM_007, CONCEPTO + "/@Descripcion", "Pago de nómina",
                "Pago de nomina"))),
        Arguments.of(Fixture.NOM_008_CUENTA_PREDIAL,
            List.of(finding(FindingCode.NOM_008, CONCEPTO + "/cfdi:CuentaPredial", null,
                "cfdi:CuentaPredial"))),
        Arguments.of(Fixture.NOM_009_VALOR_UNITARIO,
            List.of(
                finding(FindingCode.NOM_009, CONCEPTO + "/@ValorUnitario", "10100.00",
                    "10000.00"),
                finding(FindingCode.NOM_009, CONCEPTO + "/@Importe", "10100.00", "10000.00"))),
        Arguments.of(Fixture.NOM_010_DESCUENTO,
            List.of(finding(FindingCode.NOM_010, CONCEPTO + "/@Descuento", "1501.00",
                "1500.00"))),
        Arguments.of(Fixture.NOM_011_CURP_EMISOR_MORAL,
            List.of(finding(FindingCode.NOM_011, NOMINA + "/nomina12:Emisor/@Curp", null,
                "XOJI740919MJCDMN09"))));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFindings(Fixture fixture, List<Finding> expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactlyElementsOf(expected);
  }

  @Test
  void aNaturalPersonEmployerNeedsItsCurp() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    cfdi(comprobante, "Emisor").setAttribute("Rfc", "XOJI740919U48");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.NOM_011, NOMINA + "/nomina12:Emisor", "Curp", null));

    nomina(comprobante, "Emisor").setAttribute("Curp", "XOJI740919MJCDMN09");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void theGenericRfcOfADeceasedEmployeeIsANaturalPerson() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    cfdi(comprobante, "Receptor").setAttribute("Rfc", "XAXX010101000");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void withoutDeduccionesTheConceptoHasNoDescuento() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    nomina(comprobante, "Nomina").removeAttribute("TotalDeducciones");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.NOM_010, CONCEPTO + "/@Descuento", "0", "1500.00"));

    cfdi(comprobante, "Concepto").removeAttribute("Descuento");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void aConceptoWithoutDescuentoNeedsOneWhenThereAreDeducciones() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    cfdi(comprobante, "Concepto").removeAttribute("Descuento");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.NOM_010, CONCEPTO, "1500.00", null));
  }

  @Test
  void theTotalsAddUpEveryNominaComplement() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    Element nomina = nomina(comprobante, "Nomina");
    nomina.getParentNode().appendChild(nomina.cloneNode(true));

    assertThat(rules.check(comprobante))
        .extracting(Finding::code, Finding::expected)
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(FindingCode.NOM_009, "20000.00"),
            org.assertj.core.groups.Tuple.tuple(FindingCode.NOM_009, "20000.00"),
            org.assertj.core.groups.Tuple.tuple(FindingCode.NOM_010, "3000.00"));
  }

  @Test
  void valuesTheSchemaRejectsAreSkipped() {
    Element comprobante = comprobante(Fixture.NOMINA_VALIDO.read());
    nomina(comprobante, "Nomina").setAttribute("TotalPercepciones", "diez mil");
    cfdi(comprobante, "Concepto").setAttribute("Cantidad", "uno");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void otherComprobanteTypesAreLeftAlone() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());

    assertThat(rules.check(comprobante)).isEmpty();
  }

  private static Element cfdi(Element comprobante, String name) {
    return (Element) comprobante.getElementsByTagNameNS(CFDI, name).item(0);
  }

  private static Element nomina(Element comprobante, String name) {
    return (Element) comprobante.getElementsByTagNameNS(NOMINA12, name).item(0);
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
