package dev.crisscott.cfdi.sat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.xml.transform.stream.StreamSource;
import net.sf.saxon.s9api.SaxonApiException;
import net.sf.saxon.s9api.Serializer;
import net.sf.saxon.s9api.Xslt30Transformer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.xml.sax.SAXException;

class SatResourcesTest {

  private static final Pattern REFERENCE =
      Pattern.compile("(?:xsl:include|xsl:import|xs:import|xs:include)[^>]*?(?:href|schemaLocation)=\"([^\"]+)\"");

  @Test
  void everyReferenceInsideTheBundledFilesHasABundledCopy() throws Exception {
    List<String> references = bundledReferences();

    assertThat(references).hasSizeGreaterThanOrEqualTo(35);
    for (String reference : references) {
      assertThat(SatResources.find(reference)).as(reference).isPresent();
    }
  }

  @Test
  void mapsHttpAndHttpsSatUrlsToTheClasspath() {
    assertThat(SatResources.locate(SatResources.CFDI40_XSD).toString()).endsWith("/cfd/4/cfdv40.xsd");
    assertThat(SatResources.locate("https://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd"))
        .isEqualTo(SatResources.locate(SatResources.CFDI40_XSD));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "https://example.com/cfdv40.xsd",
        "file:///etc/passwd",
        "http://www.sat.gob.mx/sitio_internet/cfd/4/no-existe.xsd",
        "http://www.sat.gob.mx/sitio_internet/cfd/../../../../etc/passwd",
      })
  void refusesAnythingThatIsNotABundledSatFile(String uri) {
    assertThatThrownBy(() -> SatResources.locate(uri))
        .isInstanceOf(SatResourceException.class)
        .hasMessageContaining("refusing network access");
  }

  @Test
  void loadsTheCfdi40SchemaAndRejectsAnIncompleteComprobante() {
    var validator = SatResources.cfdi40Schema().newValidator();
    String xml = "<cfdi:Comprobante xmlns:cfdi=\"http://www.sat.gob.mx/cfd/4\" Version=\"4.0\"/>";

    assertThatThrownBy(() -> validator.validate(new StreamSource(new StringReader(xml))))
        .isInstanceOf(SAXException.class);
  }

  @Test
  void compilesTheCadenaOriginalStylesheetAndRunsIt() throws SaxonApiException {
    String xml =
        """
        <cfdi:Comprobante xmlns:cfdi="http://www.sat.gob.mx/cfd/4" Version="4.0" Serie="A" Folio="1"
            Fecha="2026-01-01T00:00:00" SubTotal="100.00" Moneda="MXN" Total="116.00"
            TipoDeComprobante="I" Exportacion="01" LugarExpedicion="20000"/>
        """;

    Xslt30Transformer transformer = SatResources.cadenaOriginal40().load30();
    StringWriter out = new StringWriter();
    Serializer serializer = SatResources.processor().newSerializer(out);
    transformer.transform(new StreamSource(new StringReader(xml)), serializer);

    assertThat(out.toString())
        .startsWith("||4.0|A|1|2026-01-01T00:00:00|")
        .contains("|100.00|MXN|116.00|I|01|")
        .endsWith("||");
  }

  private static List<String> bundledReferences() throws IOException, URISyntaxException {
    // .../sitio_internet/cfd/4/cfdv40.xsd -> .../sitio_internet/cfd
    Path root = Path.of(SatResources.locate(SatResources.CFDI40_XSD).toURI()).getParent().getParent();
    try (Stream<Path> files = Files.walk(root)) {
      return files
          .filter(Files::isRegularFile)
          .flatMap(SatResourcesTest::referencesIn)
          .toList();
    }
  }

  // Latin-1 reads any byte; references are ASCII, and some SAT files are not UTF-8.
  private static Stream<String> referencesIn(Path file) {
    try {
      Matcher matcher = REFERENCE.matcher(Files.readString(file, StandardCharsets.ISO_8859_1));
      return matcher.results().map(result -> result.group(1)).toList().stream();
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }
}
