package dev.crisscott.cfdi.rules;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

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

class PagoTaxRulesTest {

  private static final String PAGOS = "http://www.sat.gob.mx/Pagos20";
  private static final String ROOT = "/cfdi:Comprobante/cfdi:Complemento/pago20:Pagos";
  private static final String PAGO = ROOT + "/pago20:Pago";
  private static final String TOTALES = ROOT + "/pago20:Totales";
  private static final String DOCTO = PAGO + "/pago20:DoctoRelacionado";
  private static final String TRASLADO_DR =
      DOCTO + "/pago20:ImpuestosDR/pago20:TrasladosDR/pago20:TrasladoDR";
  private static final String TRASLADO_P =
      PAGO + "/pago20:ImpuestosP/pago20:TrasladosP/pago20:TrasladoP";

  private final PagoTaxRules rules = new PagoTaxRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO", "PAGO_VALIDO", "PAGO_016_EQUIVALENCIA", "PAGO_018_MONTO_TOTAL",
        "PAGO_002_SIN_PAGOS"
      })
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.PAGO_024_SIN_IMPUESTOS_DR,
            List.of(finding(FindingCode.PAGO_024, DOCTO + "/@ObjetoImpDR", "ImpuestosDR", "02"))),
        Arguments.of(Fixture.PAGO_025_OBJETO_01,
            List.of(finding(FindingCode.PAGO_025, DOCTO + "/pago20:ImpuestosDR", null, "01"))),
        Arguments.of(Fixture.PAGO_026_IMPUESTOS_DR_VACIO,
            List.of(Finding.at(FindingCode.PAGO_026, DOCTO + "/pago20:ImpuestosDR"))),
        Arguments.of(Fixture.PAGO_027_OBJETO_06_IVA,
            List.of(finding(FindingCode.PAGO_027, TRASLADO_DR + "/@ImpuestoDR", "06", "002"))),
        Arguments.of(Fixture.PAGO_028_OBJETO_07_SIN_IEPS,
            List.of(
                finding(FindingCode.PAGO_027, TRASLADO_DR + "/@ImpuestoDR", "07", "002"),
                finding(FindingCode.PAGO_028, DOCTO + "/@ObjetoImpDR", "003", "07"))),
        Arguments.of(Fixture.PAGO_029_RETENCION_EXENTA,
            List.of(finding(FindingCode.PAGO_029,
                DOCTO + "/pago20:ImpuestosDR/pago20:RetencionesDR/pago20:RetencionDR/@TipoFactorDR",
                null, "Exento"))),
        Arguments.of(Fixture.PAGO_030_EXENTO_CON_IMPORTE,
            List.of(finding(FindingCode.PAGO_030, TRASLADO_P + "/@ImporteP", null, "160.00"))),
        Arguments.of(Fixture.PAGO_031_SIN_IMPORTE_DR,
            List.of(finding(FindingCode.PAGO_031, TRASLADO_DR + "/@TipoFactorDR", "ImporteDR",
                "Tasa"))),
        Arguments.of(Fixture.PAGO_033_IMPORTE_DR,
            List.of(finding(FindingCode.PAGO_033, TRASLADO_DR + "/@ImporteDR", "159.99 – 160.01",
                "170.00"))),
        Arguments.of(Fixture.PAGO_035_IMPORTE_P,
            List.of(finding(FindingCode.PAGO_035, TRASLADO_P + "/@ImporteP", "160.00",
                "161.00"))),
        Arguments.of(Fixture.PAGO_036_SIN_TOTAL_IMPUESTO,
            List.of(finding(FindingCode.PAGO_036, TOTALES,
                "TotalTrasladosImpuestoIVA16, TotalTrasladosImpuestoIVA8, "
                    + "TotalTrasladosImpuestoIVA0",
                null))),
        Arguments.of(Fixture.PAGO_037_TOTAL_BASE,
            List.of(finding(FindingCode.PAGO_037, TOTALES + "/@TotalTrasladosBaseIVA16",
                "1000.00", "1000.01"))),
        Arguments.of(Fixture.PAGO_038_TOTAL_SIN_IMPUESTO,
            List.of(finding(FindingCode.PAGO_038, TOTALES + "/@TotalTrasladosBaseIVA8", null,
                "0.00"))));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFindings(Fixture fixture, List<Finding> expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactlyElementsOf(expected);
  }

  @Test
  void aRateOutsideTheCatalogIsReportedInTheDocumentAndThePayment() {
    assertThat(rules.check(comprobante(Fixture.PAGO_032_TASA_IEPS.read())))
        .extracting(Finding::code, Finding::path, Finding::found)
        .containsExactly(
            tuple(FindingCode.PAGO_032, TRASLADO_DR + "/@TasaOCuotaDR", "0.150000"),
            tuple(FindingCode.PAGO_032, TRASLADO_P + "/@TasaOCuotaP", "0.150000"));
  }

  @Test
  void aRepeatedRetentionIsReportedOnce() {
    assertThat(rules.check(comprobante(Fixture.PAGO_034_RETENCION_REPETIDA.read())))
        .extracting(Finding::code)
        .containsExactly(FindingCode.PAGO_034);
  }

  @Test
  void documentsInAnotherCurrencyAreConvertedWithEquivalenciaDr() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    Element pago = element(comprobante, "Pago");
    pago.setAttribute("MonedaP", "USD");
    pago.setAttribute("TipoCambioP", "17.7331");
    element(comprobante, "DoctoRelacionado").setAttribute("EquivalenciaDR", "17.7331");
    Element trasladoP = element(comprobante, "TrasladoP");
    trasladoP.setAttribute("BaseP", "56.39");
    trasladoP.setAttribute("ImporteP", "9.03");
    Element totales = element(comprobante, "Totales");
    totales.setAttribute("TotalTrasladosBaseIVA16", "999.97");
    totales.setAttribute("TotalTrasladosImpuestoIVA16", "160.13");
    assertThat(rules.check(comprobante)).isEmpty();

    trasladoP.setAttribute("BaseP", "56.41");
    assertThat(rules.check(comprobante))
        .extracting(Finding::code, Finding::expected, Finding::found)
        .containsExactly(
            tuple(FindingCode.PAGO_035, "56.39 – 56.40", "56.41"),
            tuple(FindingCode.PAGO_037, "1000.32", "999.97"));
  }

  @Test
  void aDocumentWithoutAUsableEquivalenciaIsNotAddedUp() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    Element docto = element(comprobante, "DoctoRelacionado");
    docto.setAttribute("MonedaDR", "USD");
    docto.removeAttribute("EquivalenciaDR");
    element(comprobante, "TrasladoP").setAttribute("BaseP", "1.00");
    element(comprobante, "Totales").setAttribute("TotalTrasladosBaseIVA16", "1.00");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void anExemptPaymentPasses() {
    Element comprobante = comprobante(Fixture.PAGO_030_EXENTO_CON_IMPORTE.read());
    element(comprobante, "TrasladoP").removeAttribute("ImporteP");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void objetoImp07AllowsIeps() {
    Element comprobante = comprobante(Fixture.PAGO_028_OBJETO_07_SIN_IEPS.read());
    Element trasladoDr = element(comprobante, "TrasladoDR");
    trasladoDr.setAttribute("ImpuestoDR", "003");
    trasladoDr.setAttribute("TasaOCuotaDR", "0.080000");
    trasladoDr.setAttribute("ImporteDR", "80.00");
    Element trasladoP = element(comprobante, "TrasladoP");
    trasladoP.setAttribute("ImpuestoP", "003");
    trasladoP.setAttribute("TasaOCuotaP", "0.080000");
    trasladoP.setAttribute("ImporteP", "80.00");
    Element totales = element(comprobante, "Totales");
    totales.removeAttribute("TotalTrasladosBaseIVA16");
    totales.removeAttribute("TotalTrasladosImpuestoIVA16");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void objetoImp07WithoutImpuestosDrStillNeedsIeps() {
    Element comprobante = comprobante(Fixture.PAGO_024_SIN_IMPUESTOS_DR.read());
    element(comprobante, "DoctoRelacionado").setAttribute("ObjetoImpDR", "07");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.PAGO_028, DOCTO + "/@ObjetoImpDR", "003", "07"));
  }

  @Test
  void retentionsAddUpByTax() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    first(
        first(element(comprobante, "ImpuestosDR"), "RetencionesDR"),
        "RetencionDR",
        "BaseDR", "1000.00", "ImpuestoDR", "001", "TipoFactorDR", "Tasa",
        "TasaOCuotaDR", "0.100000", "ImporteDR", "100.00");
    Element retencionP =
        first(first(element(comprobante, "ImpuestosP"), "RetencionesP"), "RetencionP",
            "ImpuestoP", "001", "ImporteP", "100.00");
    Element totales = element(comprobante, "Totales");
    totales.setAttribute("TotalRetencionesISR", "100.00");
    assertThat(rules.check(comprobante)).isEmpty();

    retencionP.setAttribute("ImporteP", "99.00");
    totales.setAttribute("TotalRetencionesISR", "99.00");
    assertThat(rules.check(comprobante))
        .extracting(Finding::code, Finding::expected, Finding::found)
        .containsExactly(tuple(FindingCode.PAGO_035, "100.00", "99.00"));

    totales.removeAttribute("TotalRetencionesISR");
    assertThat(rules.check(comprobante))
        .extracting(Finding::code)
        .containsExactly(FindingCode.PAGO_035, FindingCode.PAGO_036);
  }

  @Test
  void aTrasladoPAtAnotherRateIsNotRepeated() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    Element trasladoP = element(comprobante, "TrasladoP");
    Element other = (Element) trasladoP.cloneNode(true);
    other.setAttribute("TasaOCuotaP", "0.080000");
    other.setAttribute("BaseP", "0.00");
    other.setAttribute("ImporteP", "0.00");
    trasladoP.getParentNode().appendChild(other);
    assertThat(rules.check(comprobante)).isEmpty();

    other.setAttribute("TasaOCuotaP", "0.160000");
    assertThat(rules.check(comprobante))
        .extracting(Finding::code)
        .contains(FindingCode.PAGO_034);
  }

  @Test
  void totalsAddUpEveryPagoInPesos() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    Element pago = element(comprobante, "Pago");
    Element second = (Element) pago.cloneNode(true);
    second.setAttribute("MonedaP", "USD");
    second.setAttribute("TipoCambioP", "2");
    pago.getParentNode().insertBefore(second, pago.getNextSibling());

    assertThat(rules.check(comprobante))
        .extracting(Finding::code, Finding::expected, Finding::found)
        .containsExactly(
            tuple(FindingCode.PAGO_037, "3000.00", "1000.00"),
            tuple(FindingCode.PAGO_037, "480.00", "160.00"));
  }

  @Test
  void valuesTheSchemaRejectsAreSkipped() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    element(comprobante, "TrasladoP").setAttribute("ImporteP", "abc");
    element(comprobante, "TrasladoDR").setAttribute("ImporteDR", "1e2");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  private static Element element(Element comprobante, String name) {
    return (Element) comprobante.getElementsByTagNameNS(PAGOS, name).item(0);
  }

  /** A new {@code pago20:<name>} as the first child of {@code parent}. */
  private static Element first(Element parent, String name, String... attributes) {
    Element element = parent.getOwnerDocument().createElementNS(PAGOS, "pago20:" + name);
    for (int i = 0; i < attributes.length; i += 2) {
      element.setAttribute(attributes[i], attributes[i + 1]);
    }
    parent.insertBefore(element, parent.getFirstChild());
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
