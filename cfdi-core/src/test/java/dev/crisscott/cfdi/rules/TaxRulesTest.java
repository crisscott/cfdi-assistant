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

class TaxRulesTest {

  private static final String CFDI_NS = "http://www.sat.gob.mx/cfd/4";
  private static final String CONCEPTO_1 = "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[1]";
  private static final String TRASLADO_1 =
      CONCEPTO_1 + "/cfdi:Impuestos/cfdi:Traslados/cfdi:Traslado";
  private static final String RETENCION_1 =
      CONCEPTO_1 + "/cfdi:Impuestos/cfdi:Retenciones/cfdi:Retencion";
  private static final String IVA_TRASLADO = "0.000000, 0.160000, 0.080000";
  private static final Set<FindingCode> OBJETO_IMP =
      EnumSet.range(FindingCode.IMP_007, FindingCode.IMP_011);

  private final TaxRules rules = new TaxRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO",
        "EGRESO_VALIDO",
        "INGRESO_CON_RETENCION_VALIDO",
        "RECEPTOR_RFC_GENERICO_VALIDO",
        "GLOBAL_VALIDO",
        "TRASLADO_VALIDO",
        "EXTRANJERO_VALIDO"
      })
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.IMP_007_SIN_IMPUESTOS,
            List.of(finding(FindingCode.IMP_007, CONCEPTO_1 + "/@ObjetoImp", "Impuestos", null))),
        Arguments.of(Fixture.IMP_008_OBJETO_IMP,
            List.of(finding(FindingCode.IMP_008, CONCEPTO_1 + "/cfdi:Impuestos", null, "Impuestos"))),
        Arguments.of(Fixture.IMP_009_IMPUESTOS_VACIO,
            List.of(finding(FindingCode.IMP_009, CONCEPTO_1 + "/cfdi:Impuestos",
                "Traslados, Retenciones", null))),
        Arguments.of(Fixture.IMP_010_OBJETO_IMP_06,
            List.of(finding(FindingCode.IMP_010, TRASLADO_1 + "/@Impuesto", "001", "002"))),
        Arguments.of(Fixture.IMP_011_OBJETO_IMP_07,
            List.of(
                finding(FindingCode.IMP_011, TRASLADO_1 + "/@Impuesto", "003", "002"),
                finding(FindingCode.IMP_011, CONCEPTO_1 + "/@ObjetoImp", "Traslado 003", null))),
        Arguments.of(Fixture.IMP_012_EXENTO,
            List.of(finding(FindingCode.IMP_012, TRASLADO_1 + "/@TipoFactor",
                null, "TasaOCuota, Importe"))),
        Arguments.of(Fixture.IMP_013_SIN_IMPORTE,
            List.of(finding(FindingCode.IMP_013, TRASLADO_1 + "/@TipoFactor", "Importe", null))),
        Arguments.of(Fixture.IMP_014_RETENCION_EXENTO,
            List.of(finding(FindingCode.IMP_014, RETENCION_1 + "/@TipoFactor",
                "Tasa, Cuota", "Exento"))),
        Arguments.of(Fixture.IMP_015_TASA,
            List.of(finding(FindingCode.IMP_015, TRASLADO_1 + "/@TasaOCuota",
                IVA_TRASLADO, "0.150000"))),
        Arguments.of(Fixture.IMP_016_RETENCION_TASA,
            List.of(finding(FindingCode.IMP_016, RETENCION_1 + "/@TasaOCuota",
                "0.000000 – 0.350000", "0.400000"))),
        Arguments.of(Fixture.IMP_017_TASA_COMPROBANTE,
            List.of(
                finding(FindingCode.IMP_015,
                    "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto/cfdi:Impuestos/cfdi:Traslados"
                        + "/cfdi:Traslado/@TasaOCuota",
                    IVA_TRASLADO, "0.150000"),
                finding(FindingCode.IMP_017,
                    "/cfdi:Comprobante/cfdi:Impuestos/cfdi:Traslados/cfdi:Traslado/@TasaOCuota",
                    IVA_TRASLADO, "0.150000"))));
  }

  private static final String IMPUESTOS = "/cfdi:Comprobante/cfdi:Impuestos";

  @Test
  void missingTaxTotals() {
    assertThat(rules.check(comprobante(Fixture.IMP_018_SIN_TOTAL_RETENIDOS.read())))
        .containsExactly(
            finding(FindingCode.IMP_018, IMPUESTOS, "TotalImpuestosRetenidos", null));
    assertThat(rules.check(comprobante(Fixture.IMP_019_SIN_TOTAL_TRASLADADOS.read())))
        .containsExactly(
            finding(FindingCode.IMP_019, IMPUESTOS, "TotalImpuestosTrasladados", null));
  }

  @Test
  void onlyExentoConceptoTrasladosNeedNoTotal() {
    Element comprobante = comprobante(Fixture.EGRESO_VALIDO.read());
    Element traslado = node(comprobante, "Traslado");
    traslado.setAttribute("TipoFactor", "Exento");
    traslado.removeAttribute("TasaOCuota");
    traslado.removeAttribute("Importe");
    Element impuestos = node(comprobante, "Comprobante/Impuestos");
    impuestos.removeAttribute("TotalImpuestosTrasladados");
    assertThat(codes(rules.check(comprobante))).doesNotContain(FindingCode.IMP_019);
  }

  @Test
  void repeatedRows() {
    assertThat(rules.check(comprobante(Fixture.IMP_020_RETENCION_REPETIDA.read())))
        .containsExactly(finding(FindingCode.IMP_020,
            IMPUESTOS + "/cfdi:Retenciones/cfdi:Retencion[2]/@Impuesto", null, "001"));
    assertThat(rules.check(comprobante(Fixture.IMP_021_TRASLADO_REPETIDO.read())))
        .containsExactly(finding(FindingCode.IMP_021,
            IMPUESTOS + "/cfdi:Traslados/cfdi:Traslado[2]/@Impuesto", null,
            "002, Tasa, 0.160000"));
  }

  @ParameterizedTest
  @CsvSource({
    "0.080000, false",
    "0.16, true",
    "' 0.160000', true"
  })
  void trasladoRowsAreTheSameByValue(String secondTasa, boolean repeated) {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    Element traslado = node(comprobante, "Comprobante/Traslado");
    Element copy = (Element) traslado.cloneNode(true);
    copy.setAttribute("TasaOCuota", secondTasa);
    traslado.getParentNode().appendChild(copy);
    assertThat(codes(rules.check(comprobante)).contains(FindingCode.IMP_021)).isEqualTo(repeated);
  }

  @Test
  void trasladoRowsWithARateTheSchemaRejectsAreNotCompared() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    Element traslado = node(comprobante, "Comprobante/Traslado");
    traslado.setAttribute("TasaOCuota", "abc");
    traslado.getParentNode().appendChild(traslado.cloneNode(true));
    assertThat(codes(rules.check(comprobante))).doesNotContain(FindingCode.IMP_021);
  }

  @Test
  void aRowThreeTimesIsReportedTwice() {
    Element comprobante = comprobante(Fixture.INGRESO_CON_RETENCION_VALIDO.read());
    Element retencion = node(comprobante, "Comprobante/Retencion");
    retencion.getParentNode().appendChild(retencion.cloneNode(true));
    retencion.getParentNode().appendChild(retencion.cloneNode(true));
    assertThat(codes(rules.check(comprobante)))
        .containsExactly(FindingCode.IMP_020, FindingCode.IMP_020);
  }

  @Test
  void exentoRowsWithTheSameImpuestoAreRepeated() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    Element traslado = node(comprobante, "Comprobante/Traslado");
    for (int i = 0; i < 2; i++) {
      Element copy = (Element) traslado.cloneNode(true);
      copy.setAttribute("TipoFactor", "Exento");
      copy.removeAttribute("TasaOCuota");
      copy.removeAttribute("Importe");
      traslado.getParentNode().appendChild(copy);
    }
    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.IMP_021,
            IMPUESTOS + "/cfdi:Traslados/cfdi:Traslado[3]/@Impuesto", null, "002, Exento"));
  }

  @Test
  void noComprobanteImpuestosNoFindings() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    Element impuestos = node(comprobante, "Comprobante/Impuestos");
    impuestos.getParentNode().removeChild(impuestos);
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @ParameterizedTest
  @CsvSource({"0.16", "0.160000", "0.080000", "0.000000", "' 0.16 '"})
  void ivaTrasladoRatesOfTheCatalogPass(String tasa) {
    assertThat(findings(Fixture.INGRESO_VALIDO, "Traslado", "TasaOCuota", tasa)).isEmpty();
  }

  @Test
  void ivaRetencionIsARange() {
    assertThat(findings(Fixture.INGRESO_CON_RETENCION_VALIDO,
            "Retencion", "Impuesto", "002", "Retencion", "TasaOCuota", "0.106667"))
        .isEmpty();
    assertThat(findings(Fixture.INGRESO_CON_RETENCION_VALIDO,
            "Retencion", "Impuesto", "002", "Retencion", "TasaOCuota", "0.170000"))
        .containsExactly(finding(FindingCode.IMP_016, RETENCION_1 + "/@TasaOCuota",
            "0.000000 – 0.160000", "0.170000"));
  }

  @Test
  void isrTrasladoHasNoRateInTheCatalog() {
    assertThat(findings(Fixture.INGRESO_VALIDO, "Traslado", "Impuesto", "001"))
        .containsExactly(
            finding(FindingCode.IMP_015, TRASLADO_1 + "/@TasaOCuota", "ninguno", "0.160000"));
  }

  @Test
  void iepsRateOnlyForTrasladosIsRejectedInARetencion() {
    assertThat(codes(findings(Fixture.INGRESO_CON_RETENCION_VALIDO,
            "Retencion", "Impuesto", "003", "Retencion", "TasaOCuota", "0.030000")))
        .containsExactly(FindingCode.IMP_016);
    assertThat(findings(Fixture.INGRESO_CON_RETENCION_VALIDO,
            "Retencion", "Impuesto", "003", "Retencion", "TasaOCuota", "0.265000"))
        .isEmpty();
  }

  @ParameterizedTest
  @CsvSource({
    "2026-01-01T00:00:00, 72.160500, true",
    "2026-11-30T10:00:00, 72.160501, false",
    "2025-12-31T23:59:59, 99.000000, true"
  })
  void iepsCuotaUsesTheRowsInForceOnFecha(String fecha, String cuota, boolean passes) {
    List<Finding> findings = findings(Fixture.INGRESO_VALIDO,
        "Comprobante", "Fecha", fecha,
        "Traslado", "Impuesto", "003",
        "Traslado", "TipoFactor", "Cuota",
        "Traslado", "TasaOCuota", cuota);
    if (passes) {
      assertThat(findings).isEmpty();
    } else {
      assertThat(findings).containsExactly(finding(FindingCode.IMP_015,
          TRASLADO_1 + "/@TasaOCuota", "0.000000 – 72.160500", cuota));
    }
  }

  @ParameterizedTest
  @CsvSource({"Fecha, 2026-13-40T00:00:00", "Fecha, ayer"})
  void unreadableFechaSkipsTheCatalog(String attribute, String fecha) {
    assertThat(findings(Fixture.INGRESO_VALIDO,
            "Comprobante", attribute, fecha, "Traslado", "TasaOCuota", "0.150000"))
        .isEmpty();
  }

  @ParameterizedTest
  @CsvSource({"1.6E-1", "-0.16", "0.1600001", "dieciseis"})
  void tasaOCuotaThatTheSchemaRejectsIsSkipped(String tasa) {
    assertThat(findings(Fixture.INGRESO_VALIDO, "Traslado", "TasaOCuota", tasa)).isEmpty();
  }

  @Test
  void missingTasaOCuotaIsOnlyImp013() {
    assertThat(codes(findings(Fixture.INGRESO_VALIDO, "Traslado", "TasaOCuota", null)))
        .containsExactly(FindingCode.IMP_013);
  }

  @Test
  void exentoTrasladoWithoutRateIsFine() {
    assertThat(findings(Fixture.INGRESO_VALIDO,
            "Traslado", "TipoFactor", "Exento",
            "Traslado", "TasaOCuota", null,
            "Traslado", "Importe", null))
        .isEmpty();
  }

  @Test
  void exentoTrasladoWithOnlyTasaOCuota() {
    assertThat(findings(Fixture.INGRESO_VALIDO,
            "Traslado", "TipoFactor", " Exento ", "Traslado", "Importe", null))
        .containsExactly(finding(FindingCode.IMP_012, TRASLADO_1 + "/@TipoFactor",
            null, "TasaOCuota"));
  }

  @Test
  void cuotaTrasladoWithoutTasaOCuota() {
    assertThat(findings(Fixture.INGRESO_VALIDO,
            "Traslado", "TipoFactor", "Cuota", "Traslado", "TasaOCuota", null))
        .containsExactly(
            finding(FindingCode.IMP_013, TRASLADO_1 + "/@TipoFactor", "TasaOCuota", null));
  }

  @Test
  void unknownTipoFactorIsLeftToTheSchema() {
    assertThat(findings(Fixture.INGRESO_VALIDO,
            "Traslado", "TipoFactor", "Otro", "Traslado", "Importe", null))
        .isEmpty();
  }

  @Test
  void severalRulesOfOneConceptoAreAllReported() {
    assertThat(codes(findings(Fixture.INGRESO_VALIDO,
            "Concepto", "ObjetoImp", "01", "Traslado", "TipoFactor", "Exento")))
        .containsExactly(FindingCode.IMP_008, FindingCode.IMP_012);
  }

  @Test
  void exentoRetencionWithoutAttributesIsOnlyTheTipoFactor() {
    assertThat(findings(Fixture.INGRESO_CON_RETENCION_VALIDO,
            "Retencion", "TipoFactor", "Exento",
            "Retencion", "TasaOCuota", null,
            "Retencion", "Importe", null))
        .containsExactly(finding(FindingCode.IMP_014, RETENCION_1 + "/@TipoFactor",
            "Tasa, Cuota", "Exento"));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFindings(Fixture fixture, List<Finding> expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactlyElementsOf(expected);
  }

  @ParameterizedTest
  @CsvSource({"03", "04", "05", "' 01 '"})
  void objetoImpWithoutTaxesRejectsTheNode(String objetoImp) {
    assertThat(codes(findings(Fixture.INGRESO_VALIDO, "Concepto", "ObjetoImp", objetoImp)))
        .containsExactly(FindingCode.IMP_008);
  }

  @ParameterizedTest
  @CsvSource({"06", "08"})
  void objetoImpWithOnlyIsrAcceptsAnIsrRetencion(String objetoImp) {
    Element comprobante = comprobante(Fixture.INGRESO_CON_RETENCION_VALIDO.read());
    remove(comprobante, "Traslados");
    node(comprobante, "Concepto").setAttribute("ObjetoImp", objetoImp);
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void objetoImp06RejectsAnIepsTraslado() {
    assertThat(findings(Fixture.INGRESO_VALIDO,
            "Concepto", "ObjetoImp", "08", "Traslado", "Impuesto", "003"))
        .filteredOn(f -> OBJETO_IMP.contains(f.code()))
        .containsExactly(finding(FindingCode.IMP_010, TRASLADO_1 + "/@Impuesto", "001", "003"));
  }

  @Test
  void objetoImp07AcceptsIepsWithAnIsrRetencion() {
    assertThat(findings(Fixture.INGRESO_CON_RETENCION_VALIDO,
            "Concepto", "ObjetoImp", "07", "Traslado", "Impuesto", "003"))
        .filteredOn(f -> OBJETO_IMP.contains(f.code()))
        .isEmpty();
  }

  @Test
  void objetoImp07WithoutImpuestosLacksIeps() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    remove(comprobante, "Impuestos");
    node(comprobante, "Concepto").setAttribute("ObjetoImp", "07");
    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.IMP_011, CONCEPTO_1 + "/@ObjetoImp", "Traslado 003", null));
  }

  @Test
  void objetoImp07RejectsAnIvaRetencion() {
    assertThat(findings(Fixture.INGRESO_CON_RETENCION_VALIDO,
            "Concepto", "ObjetoImp", "07", "Traslado", "Impuesto", "003",
            "Retencion", "Impuesto", "002"))
        .filteredOn(f -> OBJETO_IMP.contains(f.code()))
        .containsExactly(finding(FindingCode.IMP_011, RETENCION_1 + "/@Impuesto", "003", "002"));
  }

  @Test
  void objetoImp01WithoutImpuestosIsFine() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    remove(comprobante, "Impuestos");
    node(comprobante, "Concepto").setAttribute("ObjetoImp", "01");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void emptyImpuestosIsReportedWithAnyObjetoImp() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    remove(comprobante, "Traslados");
    node(comprobante, "Concepto").setAttribute("ObjetoImp", "01");
    assertThat(codes(rules.check(comprobante)))
        .containsExactly(FindingCode.IMP_009, FindingCode.IMP_008);
  }

  @Test
  void unknownObjetoImpOrImpuestoIsLeftToTheSchema() {
    assertThat(findings(Fixture.INGRESO_VALIDO, "Concepto", "ObjetoImp", "09")).isEmpty();
    assertThat(findings(Fixture.INGRESO_VALIDO,
            "Concepto", "ObjetoImp", "06", "Traslado", "Impuesto", "004"))
        .filteredOn(f -> OBJETO_IMP.contains(f.code()))
        .isEmpty();
  }

  @Test
  void objetoImpWithSpacesIsReadLikeTheSchema() {
    Element comprobante = comprobante(Fixture.INGRESO_VALIDO.read());
    remove(comprobante, "Impuestos");
    node(comprobante, "Concepto").setAttribute("ObjetoImp", " 02 ");
    assertThat(codes(rules.check(comprobante))).containsExactly(FindingCode.IMP_007);
  }

  private static List<FindingCode> codes(List<Finding> findings) {
    return findings.stream().map(Finding::code).toList();
  }

  private static Finding finding(FindingCode code, String path, String expected, String found) {
    return Finding.at(code, path).withValues(expected, found);
  }

  /** Removes the first {@code cfdi:<name>}. */
  private static void remove(Element comprobante, String name) {
    Element element = node(comprobante, name);
    element.getParentNode().removeChild(element);
  }

  /**
   * The findings after changing the fixture: {@code changes} are triples of node, attribute and
   * value, where the node is the first {@code cfdi:<name>} (the one of the first concepto) or
   * {@code Comprobante/<name>} for the last one; a null value removes the attribute.
   */
  private List<Finding> findings(Fixture fixture, String... changes) {
    Element comprobante = comprobante(fixture.read());
    for (int i = 0; i < changes.length; i += 3) {
      Element node = node(comprobante, changes[i]);
      if (changes[i + 2] == null) {
        node.removeAttribute(changes[i + 1]);
      } else {
        node.setAttribute(changes[i + 1], changes[i + 2]);
      }
    }
    return rules.check(comprobante);
  }

  private static Element node(Element comprobante, String name) {
    if (name.equals("Comprobante")) {
      return comprobante;
    }
    boolean last = name.startsWith("Comprobante/");
    var all = comprobante.getElementsByTagNameNS(CFDI_NS, last ? name.substring(12) : name);
    return (Element) all.item(last ? all.getLength() - 1 : 0);
  }

  private static Element comprobante(String xml) {
    ReadResult result = new SecureXmlReader().read(xml.getBytes(StandardCharsets.UTF_8));
    assertThat(result).isInstanceOf(ReadResult.Parsed.class);
    return ((ReadResult.Parsed) result).document().getDocumentElement();
  }
}
