package dev.crisscott.cfdi.rules;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.w3c.dom.Element;

class GlobalRulesTest {

  private static final String COMPROBANTE = "/cfdi:Comprobante";

  private final GlobalRules rules = new GlobalRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO",
        "EGRESO_VALIDO",
        "INGRESO_CON_RETENCION_VALIDO",
        "RECEPTOR_RFC_GENERICO_VALIDO",
        "GLOBAL_VALIDO"
      })
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  @Test
  void anIngresoToPublicoEnGeneralWithoutTheNodeIsGlobal001() {
    assertThat(rules.check(comprobante(Fixture.GLOBAL_001_SIN_NODO.read())))
        .containsExactly(finding(FindingCode.GLOBAL_001, COMPROBANTE, "InformacionGlobal", null));
  }

  @Test
  void anEgresoToPublicoEnGeneralDoesNotNeedTheNode() {
    String xml =
        Fixture.GLOBAL_001_SIN_NODO.read()
            .replace("TipoDeComprobante=\"I\"", "TipoDeComprobante=\"E\"");

    assertThat(rules.check(comprobante(xml))).isEmpty();
  }

  @Test
  void anotherNameWithTheGenericRfcDoesNotNeedTheNode() {
    String xml =
        Fixture.GLOBAL_001_SIN_NODO.read()
            .replace("Nombre=\"PUBLICO EN GENERAL\"", "Nombre=\"CLIENTE DE PRUEBA\"");

    assertThat(rules.check(comprobante(xml))).isEmpty();
  }

  static Finding finding(FindingCode code, String path, String expected, String found) {
    return Finding.at(code, path).withValues(expected, found);
  }

  /** The comprobante of an XML, unsigned changes allowed: rules do not look at the sello. */
  static Element comprobante(String xml) {
    ReadResult result = new SecureXmlReader().read(xml.getBytes(StandardCharsets.UTF_8));
    assertThat(result).isInstanceOf(ReadResult.Parsed.class);
    return ((ReadResult.Parsed) result).document().getDocumentElement();
  }
}
