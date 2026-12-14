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

class ConceptoRulesTest {

  private static final String CFDI = "http://www.sat.gob.mx/cfd/4";
  private static final String CONCEPTO = "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[1]";
  private static final String PEDIMENTO =
      CONCEPTO + "/cfdi:InformacionAduanera/@NumeroPedimento";
  private static final String TERCEROS = CONCEPTO + "/cfdi:ACuentaTerceros";

  private final ConceptoRules rules = new ConceptoRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO",
        "EGRESO_VALIDO",
        "INGRESO_CON_RETENCION_VALIDO",
        "TRASLADO_VALIDO",
        "EXTRANJERO_VALIDO",
        "CONCEPTOS_DETALLE_VALIDO"
      })
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.ADUANA_001_ANIO,
            finding(FindingCode.ADUANA_001, PEDIMENTO, "26", "27")),
        Arguments.of(Fixture.ADUANA_002_ADUANA,
            finding(FindingCode.ADUANA_002, PEDIMENTO, null, "99")),
        Arguments.of(Fixture.ADUANA_003_PATENTE,
            finding(FindingCode.ADUANA_003, PEDIMENTO, null, "9998")),
        Arguments.of(Fixture.ADUANA_004_CONSECUTIVO,
            finding(FindingCode.ADUANA_004, PEDIMENTO, "000001", "000000")),
        Arguments.of(Fixture.ADUANA_005_COMERCIO_EXTERIOR,
            finding(FindingCode.ADUANA_005, PEDIMENTO, null, Fixture.PEDIMENTO)),
        Arguments.of(Fixture.TERC_001_RFC_EMISOR,
            finding(FindingCode.TERC_001, TERCEROS + "/@RfcACuentaTerceros", null,
                "EKU9003173C9")),
        Arguments.of(Fixture.TERC_002_REGIMEN,
            finding(FindingCode.TERC_002, TERCEROS + "/@RegimenFiscalACuentaTerceros", "616",
                "601")),
        Arguments.of(Fixture.PROD_001_SIN_IVA,
            finding(FindingCode.PROD_001,
                "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[3]/@ClaveProdServ", "002",
                "84121603")),
        Arguments.of(Fixture.PROD_002_SIN_HIDROCARBUROS,
            finding(FindingCode.PROD_002, CONCEPTO + "/@ClaveProdServ", "HidroYPetro",
                "15101514")));
  }

  @Test
  void aKeyThatRequiresIvaPassesWithAnyIvaTraslado() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    concepto(comprobante).setAttribute("ClaveProdServ", " 84121603 ");
    assertThat(rules.check(comprobante)).isEmpty();
    Element traslado = (Element) comprobante.getElementsByTagNameNS(CFDI, "Traslado").item(0);
    traslado.setAttribute("TipoFactor", "Exento");
    assertThat(rules.check(comprobante)).isEmpty();
    traslado.setAttribute("Impuesto", "003");
    assertThat(codes(comprobante)).containsExactly(FindingCode.PROD_001);
  }

  @Test
  void theHidrocarburosComplementSatisfiesTheKey() {
    Element comprobante = comprobante(Fixture.PROD_002_SIN_HIDROCARBUROS.read());
    Element complemento =
        comprobante.getOwnerDocument().createElementNS(CFDI, "cfdi:ComplementoConcepto");
    complemento.appendChild(
        comprobante.getOwnerDocument()
            .createElementNS(
                "http://www.sat.gob.mx/hidrocarburospetroliferos",
                "hidrocarburospetroliferos:HidroYPetro"));
    concepto(comprobante).appendChild(complemento);
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void prodRulesOnlyApplyToIngresoAndEgreso() {
    for (String tipo : new String[] {"T", "P", "N"}) {
      Element comprobante = comprobante(Fixture.PROD_002_SIN_HIDROCARBUROS.read());
      comprobante.setAttribute("TipoDeComprobante", tipo);
      concepto(comprobante).setAttribute("ClaveProdServ", "15101505");
      assertThat(rules.check(comprobante)).isEmpty();
    }
    Element egreso = comprobante(Fixture.PROD_002_SIN_HIDROCARBUROS.read());
    egreso.setAttribute("TipoDeComprobante", "E");
    assertThat(codes(egreso)).containsExactly(FindingCode.PROD_002);
  }

  private static Element concepto(Element comprobante) {
    return (Element) comprobante.getElementsByTagNameNS(CFDI, "Concepto").item(0);
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void eachBrokenFixtureProducesExactlyItsFinding(Fixture fixture, Finding expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactly(expected);
  }

  @Test
  void thePedimentoOfAParteIsCheckedToo() {
    Element comprobante = comprobante(Fixture.CONCEPTOS_DETALLE_VALIDO.read());
    Element parte = (Element) comprobante.getElementsByTagNameNS(CFDI, "Parte").item(0);
    Element aduana =
        comprobante.getOwnerDocument().createElementNS(CFDI, "cfdi:InformacionAduanera");
    aduana.setAttribute("NumeroPedimento", "26  47  9998  6000123");
    parte.appendChild(aduana);
    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.ADUANA_003,
                CONCEPTO + "/cfdi:Parte/cfdi:InformacionAduanera/@NumeroPedimento", null, "9998"));
  }

  @ParameterizedTest
  @CsvSource({"26-47-3173-6000123", "2647317360001230", "'26 47 3173 6000123'"})
  void aPedimentoTheSchemaRejectsIsSkipped(String pedimento) {
    assertThat(codes(withPedimento(pedimento))).isEmpty();
  }

  @Test
  void anUnreadableFechaSkipsTheYear() {
    Element comprobante = withPedimento("27  47  3173  7000123");
    comprobante.setAttribute("Fecha", "30/11/2026");
    assertThat(codes(comprobante)).isEmpty();
  }

  @Test
  void aduana85IsInForceFrom2023() {
    Element comprobante = withPedimento("23  85  3173  3000123");
    comprobante.setAttribute("Fecha", "2023-01-12T10:00:00");
    assertThat(codes(comprobante)).containsExactly(FindingCode.ADUANA_002);
    comprobante.setAttribute("Fecha", "2023-01-13T10:00:00");
    assertThat(codes(comprobante)).isEmpty();
  }

  @Test
  void theReceptorRfcIsNotAThirdPartyEither() {
    Element comprobante = comprobante(Fixture.CONCEPTOS_DETALLE_VALIDO.read());
    terceros(comprobante).setAttribute("RfcACuentaTerceros", " URE180429TM6 ");
    terceros(comprobante).setAttribute("RegimenFiscalACuentaTerceros", "601");
    assertThat(codes(comprobante)).containsExactly(FindingCode.TERC_001);
  }

  private Element withPedimento(String pedimento) {
    Element comprobante = comprobante(Fixture.CONCEPTOS_DETALLE_VALIDO.read());
    ((Element) comprobante.getElementsByTagNameNS(CFDI, "InformacionAduanera").item(0))
        .setAttribute("NumeroPedimento", pedimento);
    return comprobante;
  }

  private static Element terceros(Element comprobante) {
    return (Element) comprobante.getElementsByTagNameNS(CFDI, "ACuentaTerceros").item(0);
  }

  private List<FindingCode> codes(Element comprobante) {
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
