package dev.crisscott.cfdi.xml;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

class NodePathsTest {

  @Test
  void buildsPathsWithPrefixesAndPositionsOnlyWhenNeeded() {
    Document document =
        ((ReadResult.Parsed) new SecureXmlReader().read(Fixture.INGRESO_VALIDO.bytes())).document();
    var conceptos = document.getElementsByTagNameNS(SchemaValidator.CFDI_NS, "Concepto");
    Element segundo = (Element) conceptos.item(1);
    Element emisor =
        (Element) document.getElementsByTagNameNS(SchemaValidator.CFDI_NS, "Emisor").item(0);

    assertThat(NodePaths.of(document.getDocumentElement())).isEqualTo("/cfdi:Comprobante");
    assertThat(NodePaths.of(segundo))
        .isEqualTo("/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[2]");
    assertThat(NodePaths.attribute(emisor, "Rfc")).isEqualTo("/cfdi:Comprobante/cfdi:Emisor/@Rfc");
  }
}
