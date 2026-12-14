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

class PagosRulesTest {

  private static final String CFDI = "http://www.sat.gob.mx/cfd/4";
  private static final String COMPROBANTE = "/cfdi:Comprobante";
  private static final String CONCEPTO = COMPROBANTE + "/cfdi:Conceptos/cfdi:Concepto";

  private final PagosRules rules = new PagosRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO",
        "EGRESO_VALIDO",
        "TRASLADO_VALIDO",
        "GLOBAL_VALIDO",
        "PAGO_VALIDO",
        "XSD_002_LEYENDAS_FISCALES"
      })
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.PAGO_001_INGRESO_CON_PAGOS,
            finding(FindingCode.PAGO_001, COMPROBANTE + "/cfdi:Complemento/pago20:Pagos", "P",
                "I")),
        Arguments.of(Fixture.PAGO_002_SIN_PAGOS,
            finding(FindingCode.PAGO_002, COMPROBANTE, "1", "0")),
        Arguments.of(Fixture.PAGO_003_USO_CFDI,
            finding(FindingCode.PAGO_003, COMPROBANTE + "/cfdi:Receptor/@UsoCFDI", "CP01",
                "G03")),
        Arguments.of(Fixture.PAGO_004_CONDICIONES,
            finding(FindingCode.PAGO_004, COMPROBANTE + "/@CondicionesDePago", null, "Contado")),
        Arguments.of(Fixture.PAGO_005_DOS_CONCEPTOS,
            finding(FindingCode.PAGO_005, COMPROBANTE + "/cfdi:Conceptos", "1", "2")),
        Arguments.of(Fixture.PAGO_006_DESCRIPCION,
            finding(FindingCode.PAGO_006, CONCEPTO + "/@Descripcion", "Pago",
                "Pago de factura")),
        Arguments.of(Fixture.PAGO_007_CUENTA_PREDIAL,
            finding(FindingCode.PAGO_007, CONCEPTO + "/cfdi:CuentaPredial", "ACuentaTerceros",
                "cfdi:CuentaPredial")));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFinding(Fixture fixture, Finding expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactly(expected);
  }

  @Test
  void fixedValuesOfTheComprobante() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    comprobante.setAttribute("Exportacion", "02");
    comprobante.setAttribute("Moneda", " MXN ");
    comprobante.setAttribute("Total", "0.00");
    comprobante.setAttribute("TipoCambio", "1");
    comprobante.setAttribute("Descuento", "0");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.PAGO_003, COMPROBANTE + "/@Exportacion", "01", "02"),
            finding(FindingCode.PAGO_003, COMPROBANTE + "/@Moneda", "XXX", " MXN "),
            finding(FindingCode.PAGO_004, COMPROBANTE + "/@Descuento", null, "0"),
            finding(FindingCode.PAGO_004, COMPROBANTE + "/@TipoCambio", null, "1"));
  }

  @Test
  void aTotalOtherThanZeroAndTipoCambioWithXxxIsLeftToOtherRules() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    comprobante.setAttribute("Total", "1160.00");
    comprobante.setAttribute("TipoCambio", "1");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.PAGO_003, COMPROBANTE + "/@Total", "0", "1160.00"));
  }

  @Test
  void fixedValuesOfTheConcepto() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    Element concepto = concepto(comprobante);
    concepto.setAttribute("ClaveProdServ", " 84111506 ");
    concepto.setAttribute("Cantidad", "1.000000");
    concepto.setAttribute("ValorUnitario", "0.000000");
    assertThat(rules.check(comprobante)).isEmpty();

    concepto.setAttribute("ClaveProdServ", "84111507");
    concepto.setAttribute("Cantidad", "2");
    concepto.setAttribute("ClaveUnidad", "E48");
    concepto.setAttribute("ValorUnitario", "10.00");
    concepto.setAttribute("Importe", "abc");
    concepto.setAttribute("ObjetoImp", "02");
    concepto.setAttribute("NoIdentificacion", "001");
    concepto.setAttribute("Unidad", "Actividad");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.PAGO_006, CONCEPTO + "/@ClaveProdServ", "84111506", "84111507"),
            finding(FindingCode.PAGO_006, CONCEPTO + "/@Cantidad", "1", "2"),
            finding(FindingCode.PAGO_006, CONCEPTO + "/@ClaveUnidad", "ACT", "E48"),
            finding(FindingCode.PAGO_006, CONCEPTO + "/@ValorUnitario", "0", "10.00"),
            finding(FindingCode.PAGO_006, CONCEPTO + "/@ObjetoImp", "01", "02"),
            finding(FindingCode.PAGO_004, CONCEPTO + "/@NoIdentificacion", null, "001"),
            finding(FindingCode.PAGO_004, CONCEPTO + "/@Unidad", null, "Actividad"));
  }

  @Test
  void theConceptoMayCarryACuentaTercerosButNotImpuestos() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    Element concepto = concepto(comprobante);
    concepto.appendChild(
        comprobante.getOwnerDocument().createElementNS(CFDI, "cfdi:ACuentaTerceros"));
    assertThat(rules.check(comprobante)).isEmpty();

    concepto.insertBefore(
        comprobante.getOwnerDocument().createElementNS(CFDI, "cfdi:Impuestos"),
        concepto.getFirstChild());
    assertThat(rules.check(comprobante))
        .extracting(Finding::code)
        .containsExactly(FindingCode.PAGO_007);
  }

  @Test
  void twoPaymentComplementsAreReported() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    Element pagos = PagosRules.pagos(comprobante).getFirst();
    pagos.getParentNode().appendChild(pagos.cloneNode(true));

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.PAGO_002, COMPROBANTE, "1", "2"));
  }

  @Test
  void aTrasladoWithThePaymentsComplementIsReported() {
    Element comprobante = comprobante(Fixture.PAGO_VALIDO.read());
    comprobante.setAttribute("TipoDeComprobante", "T");

    assertThat(rules.check(comprobante))
        .extracting(Finding::code)
        .containsExactly(FindingCode.PAGO_001);
  }

  private static Element concepto(Element comprobante) {
    return (Element) comprobante.getElementsByTagNameNS(CFDI, "Concepto").item(0);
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
