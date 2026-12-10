package dev.crisscott.cfdi.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** The HTTP client against a local server that plays the Messages API. */
class ClaudeModelClientTest {

  private static final String KEY = "sk-ant-test-SECRET-123";
  private static final JsonMapper JSON = JsonMapper.builder().build();

  private record Reply(int status, String body, Map<String, String> headers, long delayMillis) {
    static Reply of(int status, String body) {
      return new Reply(status, body, Map.of(), 0);
    }
  }

  private record Received(Map<String, String> headers, String body) {}

  private final Deque<Reply> replies = new ArrayDeque<>();
  private final List<Received> received = new ArrayList<>();
  private HttpServer server;

  @BeforeEach
  void start() throws IOException {
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.createContext("/v1/messages", this::handle);
    server.start();
  }

  @AfterEach
  void stop() {
    server.stop(0);
  }

  private synchronized void handle(HttpExchange exchange) throws IOException {
    String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    Map<String, String> headers = new java.util.HashMap<>();
    exchange.getRequestHeaders().forEach((name, values) -> headers.put(name.toLowerCase(), values.getFirst()));
    received.add(new Received(headers, body));
    Reply reply = replies.isEmpty() ? Reply.of(500, "{}") : replies.poll();
    if (reply.delayMillis() > 0) {
      try {
        Thread.sleep(reply.delayMillis());
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
    reply.headers().forEach((name, value) -> exchange.getResponseHeaders().add(name, value));
    byte[] bytes = reply.body().getBytes(StandardCharsets.UTF_8);
    try {
      exchange.sendResponseHeaders(reply.status(), bytes.length);
      exchange.getResponseBody().write(bytes);
    } catch (IOException e) {
      // The client gave up (timeout test).
    } finally {
      exchange.close();
    }
  }

  private ClaudeModelClient client(Duration timeout) {
    return new ClaudeModelClient(
        new AiSettings(KEY, "claude-sonnet-5-5", timeout),
        URI.create("http://127.0.0.1:" + server.getAddress().getPort()));
  }

  private static String message(String stopReason, String... contentBlocks) {
    return "{\"type\":\"message\",\"stop_reason\":\"" + stopReason + "\",\"content\":["
        + String.join(",", contentBlocks) + "]}";
  }

  private static String text(String value) {
    return JSON.createObjectNode().put("type", "text").put("text", value).toString();
  }

  private static final String OUTPUT =
      "{\"explanations\":[{\"index\":0,\"explanation\":\"Falta IVA.\",\"suggestion\":\"Agrégalo.\"}],"
          + "\"summary\":\"Factura de ingreso.\"}";

  @Test
  void theRequestCarriesStructuredOutputLowEffortAndFallback() {
    JsonNode body = ClaudeModelClient.requestBody("claude-sonnet-5-5", "sys", "usr");
    assertThat(body.path("model").asString()).isEqualTo("claude-sonnet-5-5");
    assertThat(body.path("max_tokens").asLong()).isEqualTo(ClaudeModelClient.MAX_TOKENS);
    assertThat(body.path("system").asString()).isEqualTo("sys");
    assertThat(body.path("messages").get(0).path("content").asString()).isEqualTo("usr");
    assertThat(body.path("output_config").path("effort").asString()).isEqualTo("low");
    assertThat(body.path("output_config").path("format").path("type").asString()).isEqualTo("json_schema");
    assertThat(body.path("fallbacks").asString()).isEqualTo("default");
    assertThat(body.has("temperature")).isFalse();
    assertThat(body.toString()).doesNotContain(KEY);
  }

  @Test
  void eachRequestGetsItsOwnCopyOfTheSchema() {
    var body = ClaudeModelClient.requestBody("m", "s", "u");
    ((tools.jackson.databind.node.ObjectNode) body.path("output_config").path("format").path("schema")).put("x", 1);
    assertThat(ClaudeModelClient.OUTPUT_SCHEMA.has("x")).isFalse();
  }

  @Test
  void theSchemaClosesEveryObjectAndRequiresEveryField() {
    JsonNode schema = ClaudeModelClient.OUTPUT_SCHEMA;
    JsonNode item = schema.path("properties").path("explanations").path("items");
    for (JsonNode node : List.of(schema, item)) {
      assertThat(node.path("additionalProperties").asBoolean(true)).isFalse();
      assertThat(node.path("required").size()).isEqualTo(node.path("properties").size());
    }
  }

  @Test
  void aGoodReplyIsParsedAndTheHeadersAreSent() {
    replies.add(Reply.of(200, message("end_turn", text(OUTPUT))));
    try (var client = client(Duration.ofSeconds(5))) {
      ModelOutput output = client.complete("sys", "usr");
      assertThat(output.summary()).isEqualTo("Factura de ingreso.");
      assertThat(output.explanations()).singleElement().satisfies(e -> {
        assertThat(e.index()).isZero();
        assertThat(e.suggestion()).isEqualTo("Agrégalo.");
      });
    }
    assertThat(received).hasSize(1);
    Map<String, String> headers = received.getFirst().headers();
    assertThat(headers).containsEntry("x-api-key", KEY)
        .containsEntry("anthropic-version", ClaudeModelClient.API_VERSION)
        .containsEntry("anthropic-beta", ClaudeModelClient.FALLBACK_BETA);
    assertThat(received.getFirst().body()).contains("\"effort\":\"low\"").doesNotContain(KEY);
  }

  @Test
  void afterAFallbackTheLastTextBlockIsTheAnswer() {
    String fallback = "{\"type\":\"fallback\",\"from\":{\"model\":\"a\"},\"to\":{\"model\":\"b\"}}";
    ModelOutput output = ClaudeModelClient.parse(message("end_turn", fallback, text(OUTPUT)));
    assertThat(output.summary()).isEqualTo("Factura de ingreso.");
  }

  @Test
  void refusalTruncationAndBadStructureFail() {
    assertThatThrownBy(() -> ClaudeModelClient.parse(message("refusal")))
        .isInstanceOf(AiUnavailableException.class).hasMessageContaining("declined");
    assertThatThrownBy(() -> ClaudeModelClient.parse(message("max_tokens", text("{\"expl"))))
        .isInstanceOf(AiUnavailableException.class).hasMessageContaining("token limit");
    assertThatThrownBy(() -> ClaudeModelClient.parse(message("end_turn")))
        .isInstanceOf(AiUnavailableException.class).hasMessageContaining("no structured text");
    assertThatThrownBy(() -> ClaudeModelClient.parse(message("end_turn", text("no es json"))))
        .isInstanceOf(AiUnavailableException.class).hasMessageContaining("structure");
    assertThatThrownBy(() -> ClaudeModelClient.parse("<html>"))
        .isInstanceOf(AiUnavailableException.class).hasMessageContaining("not JSON");
  }

  @Test
  void aClientErrorIsReportedOnceWithoutTheKey() {
    replies.add(new Reply(
        401,
        "{\"type\":\"error\",\"error\":{\"type\":\"authentication_error\",\"message\":\"invalid x-api-key\"}}",
        Map.of("request-id", "req_123"),
        0));
    try (var client = client(Duration.ofSeconds(5))) {
      assertThatThrownBy(() -> client.complete("sys", "usr"))
          .isInstanceOf(AiUnavailableException.class)
          .hasMessageContaining("HTTP 401")
          .hasMessageContaining("authentication_error")
          .hasMessageContaining("req_123")
          .message().doesNotContain(KEY);
    }
    assertThat(received).hasSize(1);
  }

  @Test
  void anOverloadIsRetriedOnce() {
    replies.add(new Reply(529, "{\"type\":\"error\",\"error\":{\"type\":\"overloaded_error\",\"message\":\"Overloaded\"}}",
        Map.of("retry-after", "0"), 0));
    replies.add(Reply.of(200, message("end_turn", text(OUTPUT))));
    try (var client = client(Duration.ofSeconds(5))) {
      assertThat(client.complete("sys", "usr").summary()).isEqualTo("Factura de ingreso.");
    }
    assertThat(received).hasSize(2);
  }

  @Test
  void aSecondRateLimitGivesUp() {
    String limited = "{\"type\":\"error\",\"error\":{\"type\":\"rate_limit_error\",\"message\":\"slow down\"}}";
    replies.add(new Reply(429, limited, Map.of("retry-after", "0"), 0));
    replies.add(new Reply(429, limited, Map.of("retry-after", "0"), 0));
    try (var client = client(Duration.ofSeconds(5))) {
      assertThatThrownBy(() -> client.complete("sys", "usr"))
          .isInstanceOf(AiUnavailableException.class)
          .hasMessageContaining("HTTP 429")
          .message().doesNotContain(KEY);
    }
    assertThat(received).hasSize(2);
  }

  @Test
  void aRetryThatWouldPassTheTimeoutIsNotMade() {
    replies.add(new Reply(503, "{}", Map.of("retry-after", "60"), 0));
    try (var client = client(Duration.ofSeconds(2))) {
      assertThatThrownBy(() -> client.complete("sys", "usr")).hasMessageContaining("HTTP 503");
    }
    assertThat(received).hasSize(1);
  }

  @Test
  void aDroppedConnectionIsRetriedOnceAndReportedWithoutTheKey() {
    URI closed = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
    server.stop(0);
    long start = System.nanoTime();
    try (var client = new ClaudeModelClient(new AiSettings(KEY, "m", Duration.ofSeconds(5)), closed)) {
      assertThatThrownBy(() -> client.complete("sys", "usr"))
          .isInstanceOf(AiUnavailableException.class)
          .hasMessageContaining("connection failed")
          .message().doesNotContain(KEY);
    }
    // The retry waits the default delay before the second attempt.
    assertThat(Duration.ofNanos(System.nanoTime() - start)).isGreaterThanOrEqualTo(Duration.ofMillis(450));
  }

  @Test
  void aKeyThatCannotBeAHeaderFailsWithoutQuotingIt() {
    String badKey = "sk-ant\nSECRET";
    try (var client = new ClaudeModelClient(
        new AiSettings(badKey, "m", Duration.ofSeconds(5)),
        URI.create("http://127.0.0.1:" + server.getAddress().getPort()))) {
      assertThatThrownBy(() -> client.complete("sys", "usr"))
          .isInstanceOf(AiUnavailableException.class)
          .hasMessageContaining("not allowed")
          .message().doesNotContain("SECRET");
    }
    assertThat(received).isEmpty();
  }

  @Test
  void aBodyThatArrivesTooSlowlyStillTimesOut() throws IOException {
    server.removeContext("/v1/messages");
    server.createContext("/v1/messages", exchange -> {
      exchange.getRequestBody().readAllBytes();
      exchange.sendResponseHeaders(200, 0);
      try (var out = exchange.getResponseBody()) {
        out.write("{\"content\":[".getBytes(StandardCharsets.UTF_8));
        out.flush();
        Thread.sleep(3_000);
        out.write("]}".getBytes(StandardCharsets.UTF_8));
      } catch (InterruptedException | IOException e) {
        Thread.currentThread().interrupt();
      }
    });
    long start = System.nanoTime();
    try (var client = client(Duration.ofSeconds(1))) {
      assertThatThrownBy(() -> client.complete("sys", "usr")).hasMessageContaining("timed out");
    }
    assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofMillis(2_500));
  }

  @Test
  void aSlowServerTimesOutWithinTheLimit() {
    replies.add(new Reply(200, message("end_turn", text(OUTPUT)), Map.of(), 3_000));
    long start = System.nanoTime();
    try (var client = client(Duration.ofSeconds(1))) {
      assertThatThrownBy(() -> client.complete("sys", "usr"))
          .isInstanceOf(AiUnavailableException.class)
          .hasMessageContaining("timed out")
          .message().doesNotContain(KEY);
    }
    assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofMillis(2_500));
  }
}
