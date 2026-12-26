package dev.crisscott.cfdi.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import io.modelcontextprotocol.server.McpSyncServer;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.channels.Channels;
import java.nio.channels.Pipe;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Talks to the server over in-process pipes with plain JSON-RPC lines, as a stdio client does
 * (criterion 9 of the spec, automated part).
 */
class CfdiMcpServerTest {

  private static final JsonMapper JSON = JsonMapper.builder().build();

  @TempDir Path dir;

  private McpSyncServer server;
  private OutputStream toServer;
  private final BlockingQueue<JsonNode> fromServer = new LinkedBlockingQueue<>();
  private final AtomicInteger ids = new AtomicInteger();

  @BeforeEach
  void start() throws IOException {
    Pipe clientToServer = Pipe.open();
    Pipe serverToClient = Pipe.open();
    toServer = Channels.newOutputStream(clientToServer.sink());
    server =
        CfdiMcpServer.start(
            Channels.newInputStream(clientToServer.source()),
            Channels.newOutputStream(serverToClient.sink()));

    Thread reader =
        new Thread(
            () -> {
              try (BufferedReader lines =
                  new BufferedReader(
                      new InputStreamReader(
                          Channels.newInputStream(serverToClient.source()),
                          StandardCharsets.UTF_8))) {
                String line;
                while ((line = lines.readLine()) != null) {
                  fromServer.add(JSON.readTree(line));
                }
              } catch (IOException e) {
                // The pipe closes with the server.
              }
            });
    reader.setDaemon(true);
    reader.start();

    JsonNode init =
        request(
            "initialize",
            Map.of(
                "protocolVersion", "2025-06-18",
                "capabilities", Map.of(),
                "clientInfo", Map.of("name", "test", "version", "1")));
    assertThat(init.get("result").get("serverInfo").get("name").asString())
        .isEqualTo("cfdi-assistant");
    assertThat(init.get("result").get("capabilities").has("tools")).isTrue();
    assertThat(init.get("result").get("instructions").asString())
        .contains("validate_cfdi", "list_cfdi_files");
    send(Map.of("jsonrpc", "2.0", "method", "notifications/initialized"));
  }

  @AfterEach
  void stop() {
    server.close();
  }

  @Test
  void listsTheFourReadOnlyTools() throws IOException {
    JsonNode tools = request("tools/list", Map.of()).get("result").get("tools");

    assertThat(tools).hasSize(4);
    // Not findValuesAsString: validate_cfdi has an input property that is itself called "name".
    assertThat(tools.valueStream().map(tool -> tool.get("name").asString()))
        .containsExactlyInAnyOrder("validate_cfdi", "list_cfdi_files", "review_month", "explain_code");
    for (JsonNode tool : tools) {
      assertThat(tool.get("annotations").get("readOnlyHint").asBoolean()).isTrue();
      assertThat(tool.get("inputSchema").get("type").asString()).isEqualTo("object");
    }
  }

  @Test
  void validatesAFileByPath() throws IOException {
    Path file = dir.resolve("total.xml");
    Files.write(file, Fixture.TOTAL_004_TOTAL.bytes());

    JsonNode result = call("validate_cfdi", Map.of("path", file.toString(), "lang", "en"));

    assertThat(result.get("isError").asBoolean()).isFalse();
    JsonNode report = result.get("structuredContent");
    assertThat(report.get("idioma").asString()).isEqualTo("en");
    assertThat(report.get("valido").asBoolean()).isFalse();
    assertThat(report.get("hallazgos").get(0).get("codigo").asString()).isEqualTo("TOTAL-004");
    assertThat(report.get("datos").get("totales").get("total").asString()).isEqualTo("1700.00");
    // The same report as text, for clients that read only content.
    JsonNode text = JSON.readTree(result.get("content").get(0).get("text").asString());
    assertThat(text).isEqualTo(report);
  }

  @Test
  void validatesXmlText() throws IOException {
    String xml = new String(Fixture.INGRESO_VALIDO.bytes(), StandardCharsets.UTF_8);

    JsonNode report = call("validate_cfdi", Map.of("xml", xml)).get("structuredContent");

    assertThat(report.get("idioma").asString()).isEqualTo("es");
    assertThat(report.get("valido").asBoolean()).isTrue();
    assertThat(report.get("hallazgos")).isEmpty();
    assertThat(report.get("datos").get("emisor").get("rfc").asString()).isEqualTo("EKU9003173C9");
  }

  @Test
  void rejectsAnExternalEntityWithoutReadingIt() throws IOException {
    String xml = new String(Fixture.XML_003_ENTIDAD_EXTERNA.bytes(), StandardCharsets.UTF_8);

    JsonNode report = call("validate_cfdi", Map.of("xml", xml)).get("structuredContent");

    assertThat(report.get("hallazgos").get(0).get("codigo").asString()).isEqualTo("XML-003");
  }

  @Test
  void inputProblemsAreToolErrors() throws IOException {
    assertThat(call("validate_cfdi", Map.of()).get("isError").asBoolean()).isTrue();
    assertThat(call("validate_cfdi", Map.of("xml", "<a/>", "path", "x.xml")).get("isError").asBoolean())
        .isTrue();
    JsonNode missing = call("validate_cfdi", Map.of("path", dir.resolve("no.xml").toString()));
    assertThat(missing.get("isError").asBoolean()).isTrue();
    assertThat(missing.get("content").get(0).get("text").asString()).contains("Not a file");
    assertThat(call("validate_cfdi", Map.of("xml", "<a/>", "lang", "fr")).get("isError").asBoolean())
        .isTrue();
  }

  @Test
  void explainsACode() throws IOException {
    JsonNode result = call("explain_code", Map.of("code", "total-004", "lang", "en"));

    JsonNode description = result.get("structuredContent");
    assertThat(description.get("codigo").asString()).isEqualTo("TOTAL-004");
    assertThat(description.get("severidad").asString()).isEqualTo("error");
    assertThat(description.get("mensaje").asString()).contains("{encontrado}").contains("Total");
    assertThat(description.get("referencia").asString()).contains("Annex 20");
  }

  @Test
  void explainsAComprobanteGlobalCodeInSpanish() throws IOException {
    JsonNode result = call("explain_code", Map.of("code", "global-001", "lang", "es"));

    JsonNode description = result.get("structuredContent");
    assertThat(description.get("codigo").asString()).isEqualTo("GLOBAL-001");
    assertThat(description.get("severidad").asString()).isEqualTo("error");
    assertThat(description.get("mensaje").asString()).contains("InformacionGlobal");
    assertThat(description.get("referencia").asString()).contains("Anexo 20");
  }

  @Test
  void explainsATaxLimitCodeInSpanish() throws IOException {
    JsonNode result = call("explain_code", Map.of("code", "imp-005", "lang", "es"));

    JsonNode description = result.get("structuredContent");
    assertThat(description.get("codigo").asString()).isEqualTo("IMP-005");
    assertThat(description.get("severidad").asString()).isEqualTo("error");
    assertThat(description.get("mensaje").asString()).contains("TasaOCuota");
    assertThat(description.get("referencia").asString()).contains("CFDI40180");
  }

  @Test
  void explainsAnObjetoImpCodeInSpanish() throws IOException {
    JsonNode result = call("explain_code", Map.of("code", "imp-007", "lang", "es"));

    JsonNode description = result.get("structuredContent");
    assertThat(description.get("codigo").asString()).isEqualTo("IMP-007");
    assertThat(description.get("severidad").asString()).isEqualTo("error");
    assertThat(description.get("mensaje").asString()).contains("ObjetoImp 02");
    assertThat(description.get("referencia").asString()).contains("CFDI40171");
  }

  @Test
  void anUnknownCodeListsTheKnownOnes() throws IOException {
    JsonNode result = call("explain_code", Map.of("code", "FOO-1"));

    assertThat(result.get("isError").asBoolean()).isTrue();
    assertThat(result.get("content").get(0).get("text").asString())
        .contains("Unknown code FOO-1")
        .contains("SELLO-003");
  }

  private JsonNode call(String tool, Map<String, Object> arguments) throws IOException {
    JsonNode response = request("tools/call", Map.of("name", tool, "arguments", arguments));
    assertThat(response.has("error")).as("JSON-RPC error: %s", response).isFalse();
    return response.get("result");
  }

  private JsonNode request(String method, Map<String, Object> params) throws IOException {
    int id = ids.incrementAndGet();
    send(Map.of("jsonrpc", "2.0", "id", id, "method", method, "params", params));
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
    while (System.nanoTime() < deadline) {
      try {
        JsonNode message = fromServer.poll(1, TimeUnit.SECONDS);
        if (message != null && message.has("id") && message.get("id").asInt() == id) {
          return message;
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new IOException(e);
      }
    }
    throw new IOException("No response to " + method);
  }

  private void send(Map<String, Object> message) throws IOException {
    ObjectNode node = JSON.valueToTree(message);
    toServer.write((JSON.writeValueAsString(node) + "\n").getBytes(StandardCharsets.UTF_8));
    toServer.flush();
  }
}
