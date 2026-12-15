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

class ComercioExteriorMercanciaRulesTest {

  private static final String CFDI = "http://www.sat.gob.mx/cfd/4";
  private static final String CCE20 = "http://www.sat.gob.mx/ComercioExterior20";
  private static final String CCE = "/cfdi:Comprobante/cfdi:Complemento/cce20:ComercioExterior";
  private static final String MERCANCIA = CCE + "/cce20:Mercancias/cce20:Mercancia";
  private static final String CONCEPTO = "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto";

  private final ComercioExteriorMercanciaRules rules = new ComercioExteriorMercanciaRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO", "TRASLADO_VALIDO", "COMERCIO_EXTERIOR_VALIDO", "EXT_005_SIN_NUM_REG",
        "EXT_008_COMPLEMENTO_SIN_EXPORTACION", "ADUANA_005_COMERCIO_EXTERIOR",
        "CCE_003_RECEPTOR_TRASLADO", "CCE_021_DOS_DESTINATARIOS"
      })
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.CCE_022_SIN_NO_IDENTIFICACION,
            List.of(
                finding(FindingCode.CCE_022, CONCEPTO + "[2]", "NoIdentificacion", null),
                finding(FindingCode.CCE_023, MERCANCIA + "[2]/@NoIdentificacion", null,
                    "PROD-002"))),
        Arguments.of(Fixture.CCE_023_MERCANCIA_SIN_CONCEPTO,
            List.of(finding(FindingCode.CCE_023, MERCANCIA + "[2]/@NoIdentificacion", null,
                "PROD-999"))),
        Arguments.of(Fixture.CCE_024_MERCANCIA_REPETIDA,
            List.of(finding(FindingCode.CCE_024, MERCANCIA + "[3]", "1", "2"))),
        Arguments.of(Fixture.CCE_025_CANTIDAD_TRASLADO,
            List.of(finding(FindingCode.CCE_025, CONCEPTO + "/@Cantidad",
                "[0-9]{1,14}(\\.[0-9]{1,3})? >= 0.001", "1.0000"))),
        Arguments.of(Fixture.CCE_026_UNIDAD_TRASLADO,
            List.of(finding(FindingCode.CCE_026, CONCEPTO + "/@Unidad", null, "Pieza"))),
        Arguments.of(Fixture.CCE_027_TOTAL_USD,
            List.of(finding(FindingCode.CCE_027, CCE + "/@TotalUSD", "1250.00", "1250.01"))),
        Arguments.of(Fixture.CCE_028_VALOR_DOLARES_IMPORTE,
            List.of(finding(FindingCode.CCE_028, MERCANCIA + "[1]/@ValorDolares",
                "999.49 – 1000.51", "1001.00"))),
        Arguments.of(Fixture.CCE_029_FRACCION_SERVICIO,
            List.of(finding(FindingCode.CCE_029, MERCANCIA + "/@FraccionArancelaria", null,
                "8471300199"))),
        Arguments.of(Fixture.CCE_030_MUESTRAS,
            List.of(finding(FindingCode.CCE_030, MERCANCIA + "[2]/@ValorDolares", "0",
                "250.00"))),
        Arguments.of(Fixture.CCE_031_SIN_CANTIDAD_ADUANA,
            List.of(finding(FindingCode.CCE_031, MERCANCIA + "[2]", "CantidadAduana", null))),
        Arguments.of(Fixture.CCE_032_VALOR_UNITARIO_ADUANA,
            List.of(finding(FindingCode.CCE_032, MERCANCIA + "[2]/@ValorUnitarioAduana", null,
                "0"))),
        Arguments.of(Fixture.CCE_033_VALOR_DOLARES_ADUANA,
            List.of(finding(FindingCode.CCE_033, MERCANCIA + "[2]/@ValorDolares",
                "274.97 – 325.04", "250.00"))));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFindings(Fixture fixture, List<Finding> expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactlyElementsOf(expected);
  }

  @Test
  void valorDolaresWithinTheRoundingMarginsIsAccepted() {
    Element comprobante = comprobante(Fixture.COMERCIO_EXTERIOR_VALIDO.read());
    Element mercancia = cce(comprobante, "Mercancia", 0);
    cce(comprobante, "ComercioExterior", 0).setAttribute("TotalUSD", "1250.51");
    mercancia.setAttribute("ValorDolares", "1000.51");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void valorDolaresOfZeroOrOneSkipsTheRanges() {
    Element comprobante = comprobante(Fixture.COMERCIO_EXTERIOR_VALIDO.read());
    cce(comprobante, "Mercancia", 0).setAttribute("ValorDolares", "1");
    cce(comprobante, "ComercioExterior", 0).setAttribute("TotalUSD", "251.00");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void aRepeatedNoIdentificacionSumsItsConceptosAndNeedsTheCustomsData() {
    Element comprobante = comprobante(Fixture.COMERCIO_EXTERIOR_VALIDO.read());
    cfdi(comprobante, "Concepto", 1).setAttribute("NoIdentificacion", "PROD-001");
    Element segunda = cce(comprobante, "Mercancia", 1);
    segunda.setAttribute("NoIdentificacion", "PROD-001");
    segunda.setAttribute("FraccionArancelaria", "8471300101");

    assertThat(rules.check(comprobante)).isEmpty();

    segunda.removeAttribute("UnidadAduana");
    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCE_031, MERCANCIA + "[2]", "UnidadAduana", null));
  }

  @Test
  void samplesAreCoveredByTheirDescuento() {
    Element comprobante = comprobante(Fixture.CCE_030_MUESTRAS.read());
    cfdi(comprobante, "Concepto", 1).setAttribute("Descuento", "250.00");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void aMissingFraccionIsReportedForGoods() {
    Element comprobante = comprobante(Fixture.COMERCIO_EXTERIOR_VALIDO.read());
    cce(comprobante, "Mercancia", 0).removeAttribute("FraccionArancelaria");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCE_029, MERCANCIA + "[1]", "FraccionArancelaria", null));
  }

  @Test
  void comprobantesWithoutTheComplementAreLeftAlone() {
    assertThat(rules.check(comprobante(Fixture.EXTRANJERO_VALIDO.read()))).isEmpty();
  }

  private static Element cfdi(Element comprobante, String name, int index) {
    return (Element) comprobante.getElementsByTagNameNS(CFDI, name).item(index);
  }

  private static Element cce(Element comprobante, String name, int index) {
    return (Element) comprobante.getElementsByTagNameNS(CCE20, name).item(index);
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
