package dev.crisscott.cfdi.rules;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.w3c.dom.Element;

class TaxRulesTest {

  private static final String CFDI_NS = "http://www.sat.gob.mx/cfd/4";

  private final TaxRules rules = new TaxRules();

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
