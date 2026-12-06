package dev.crisscott.cfdi.xml;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SecureXmlReaderTest {

  private final SecureXmlReader reader = new SecureXmlReader();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {"INGRESO_VALIDO", "EGRESO_VALIDO", "XSD_002_LEYENDAS_FISCALES"})
  void parsesWellFormedCfdis(Fixture fixture) {
    ReadResult result = reader.read(fixture.bytes());

    assertThat(result).isInstanceOf(ReadResult.Parsed.class);
    var root = ((ReadResult.Parsed) result).document().getDocumentElement();
    assertThat(root.getLocalName()).isEqualTo("Comprobante");
    assertThat(root.getNamespaceURI()).isEqualTo(SchemaValidator.CFDI_NS);
  }

  @Test
  void reportsMalformedXmlWithItsPosition() {
    Finding finding = rejected(reader.read(Fixture.XML_001_TRUNCADO.bytes()));

    assertThat(finding.code()).isEqualTo(FindingCode.XML_001);
    assertThat(finding.detail()).startsWith("line ");
  }

  @Test
  void refusesTheExternalEntityFixture() {
    Finding finding = rejected(reader.read(Fixture.XML_003_ENTIDAD_EXTERNA.bytes()));

    assertThat(finding.code()).isEqualTo(FindingCode.XML_003);
  }

  @Test
  void anExternalEntityIsNeverFetched() throws IOException {
    AtomicInteger connections = new AtomicInteger();
    try (ServerSocket canary = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
      canary.setSoTimeout(300);
      String xml =
          """
          <?xml version="1.0"?>
          <!DOCTYPE r [<!ENTITY xxe SYSTEM "http://127.0.0.1:%d/secret">]>
          <r>&xxe;</r>
          """
              .formatted(canary.getLocalPort());

      Finding finding = rejected(reader.read(xml.getBytes(StandardCharsets.UTF_8)));
      try {
        canary.accept().close();
        connections.incrementAndGet();
      } catch (SocketTimeoutException expected) {
        // Nobody connected.
      }

      assertThat(finding.code()).isEqualTo(FindingCode.XML_003);
      assertThat(connections).hasValue(0);
    }
  }

  @Test
  void aLocalFileEntityIsNotRead(@TempDir Path dir) throws IOException {
    Path secret = Files.writeString(dir.resolve("secret.txt"), "TOP-SECRET");
    String xml =
        "<!DOCTYPE r [<!ENTITY xxe SYSTEM \"" + secret.toUri() + "\">]><r>&xxe;</r>";

    Finding finding = rejected(reader.read(xml.getBytes(StandardCharsets.UTF_8)));

    assertThat(finding.code()).isEqualTo(FindingCode.XML_003);
    assertThat(finding.detail()).doesNotContain("TOP-SECRET");
  }

  @Test
  void refusesInternalEntityExpansion() {
    String laughs =
        """
        <!DOCTYPE r [
          <!ENTITY a "aaaaaaaaaa">
          <!ENTITY b "&a;&a;&a;&a;&a;&a;&a;&a;&a;&a;">
        ]>
        <r>&b;</r>
        """;

    assertThat(rejected(reader.read(laughs.getBytes(StandardCharsets.UTF_8))).code())
        .isEqualTo(FindingCode.XML_003);
  }

  @Test
  void refusesInputsAboveTheSizeLimit() {
    SecureXmlReader small = new SecureXmlReader(new ReadOptions(1024));

    Finding finding = rejected(small.read(Fixture.INGRESO_VALIDO.bytes()));

    assertThat(finding.code()).isEqualTo(FindingCode.XML_002);
    assertThat(finding.expected()).isEqualTo("1.0 KB");
    assertThat(finding.found()).endsWith(" KB");
  }

  @Test
  void theDefaultLimitIsTwoMegabytes() {
    assertThat(ReadOptions.DEFAULTS.maxBytes()).isEqualTo(2 * 1024 * 1024);
    assertThat(SecureXmlReader.humanSize(ReadOptions.DEFAULT_MAX_BYTES)).isEqualTo("2.0 MB");
    assertThat(SecureXmlReader.humanSize(512)).isEqualTo("512 B");
  }

  private static Finding rejected(ReadResult result) {
    assertThat(result).isInstanceOf(ReadResult.Rejected.class);
    return ((ReadResult.Rejected) result).finding();
  }
}
