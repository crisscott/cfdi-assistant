package dev.crisscott.cfdi.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * {@link ModelClient} on the Claude Messages API, over {@link HttpClient} and Jackson: no SDK, so
 * the jars stay small.
 *
 * <ul>
 *   <li>Structured output ({@code output_config.format}): the API guarantees the reply matches
 *       {@link #OUTPUT_SCHEMA}, which mirrors {@link ModelOutput}.
 *   <li>Effort {@code low}: short explanations of fixed findings do not need deep thinking, and the
 *       CLI user is waiting.
 *   <li>Server-side refusal fallback ({@code fallbacks: "default"}): if the model declines, the API
 *       retries on the fallback model for that category within the same call.
 *   <li>One retry on rate limits, overload, server errors and dropped connections, all within the
 *       total timeout from {@link AiSettings}.
 * </ul>
 *
 * <p>The API key only travels in the {@code x-api-key} header: it is never part of an exception
 * message, so it cannot reach the report or the user's terminal.
 */
public final class ClaudeModelClient implements ModelClient {

  static final URI DEFAULT_BASE_URI = URI.create("https://api.anthropic.com");
  static final String API_VERSION = "2026-10-21";
  static final String FALLBACK_BETA = "server-side-fallback-2026-07-01";
  static final long MAX_TOKENS = 16_000L;

  private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
  private static final Duration DEFAULT_RETRY_DELAY = Duration.ofMillis(500);
  private static final int MAX_ERROR_DETAIL = 300;
  private static final JsonMapper JSON = JsonMapper.builder().build();

  /** JSON schema of {@link ModelOutput}; every object closes its properties, as the API requires. */
  static final ObjectNode OUTPUT_SCHEMA = outputSchema();

  private final HttpClient http;
  private final URI messagesUri;
  private final String apiKey;
  private final String model;
  private final Duration timeout;

  public ClaudeModelClient(AiSettings settings) {
    this(settings, DEFAULT_BASE_URI);
  }

  /** For tests: the same client against another server. */
  ClaudeModelClient(AiSettings settings, URI baseUri) {
    this.http =
        HttpClient.newBuilder()
            .connectTimeout(min(CONNECT_TIMEOUT, settings.timeout()))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();
    this.messagesUri = baseUri.resolve("/v1/messages");
    this.apiKey = settings.apiKey();
    this.model = settings.model();
    this.timeout = settings.timeout();
  }

  /** The request body: no API key, so it can be inspected in tests. */
  static ObjectNode requestBody(String model, String system, String user) {
    ObjectNode body = JSON.createObjectNode();
    body.put("model", model);
    body.put("max_tokens", MAX_TOKENS);
    body.put("system", system);
    ObjectNode message = body.putArray("messages").addObject();
    message.put("role", "user");
    message.put("content", user);
    ObjectNode outputConfig = body.putObject("output_config");
    outputConfig.put("effort", "low");
    ObjectNode format = outputConfig.putObject("format");
    format.put("type", "json_schema");
    format.set("schema", OUTPUT_SCHEMA.deepCopy());
    body.put("fallbacks", "default");
    return body;
  }

  @Override
  public ModelOutput complete(String system, String user) {
    Instant deadline = Instant.now().plus(timeout);
    byte[] body = JSON.writeValueAsBytes(requestBody(model, system, user));
    Attempt first = send(body, deadline);
    if (!first.retryable()) {
      return first.result();
    }
    Duration wait = first.retryAfter().orElse(DEFAULT_RETRY_DELAY);
    if (Instant.now().plus(wait).isAfter(deadline)) {
      throw first.failure();
    }
    sleep(wait);
    return send(body, deadline).result();
  }

  /** One HTTP call; either a parsed reply or a failure that may be worth one retry. */
  private Attempt send(byte[] body, Instant deadline) {
    Duration remaining = Duration.between(Instant.now(), deadline);
    if (remaining.isNegative() || remaining.isZero()) {
      return Attempt.failed(new AiUnavailableException("Claude API: timed out."), false, null);
    }
    HttpRequest request;
    try {
      request =
          HttpRequest.newBuilder(messagesUri)
              .timeout(remaining)
              .header("content-type", "application/json")
              .header("x-api-key", apiKey)
              .header("anthropic-version", API_VERSION)
              .header("anthropic-beta", FALLBACK_BETA)
              .POST(HttpRequest.BodyPublishers.ofByteArray(body))
              .build();
    } catch (IllegalArgumentException e) {
      // Never pass the JDK's message on: it could quote the header value.
      return Attempt.failed(
          new AiUnavailableException("Claude API: the API key or model has characters not allowed in a request."),
          false,
          null);
    }
    // The request timeout only covers the wait for the headers; the future's limit covers the body too.
    CompletableFuture<HttpResponse<String>> call =
        http.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    HttpResponse<String> response;
    try {
      response = call.get(remaining.toMillis(), TimeUnit.MILLISECONDS);
    } catch (TimeoutException e) {
      call.cancel(true);
      return Attempt.failed(new AiUnavailableException("Claude API: timed out."), false, null);
    } catch (ExecutionException e) {
      if (e.getCause() instanceof HttpTimeoutException) {
        return Attempt.failed(new AiUnavailableException("Claude API: timed out."), false, null);
      }
      return Attempt.failed(
          new AiUnavailableException("Claude API: connection failed (" + simpleName(e.getCause()) + ")."),
          e.getCause() instanceof IOException,
          null);
    } catch (InterruptedException e) {
      call.cancel(true);
      Thread.currentThread().interrupt();
      return Attempt.failed(new AiUnavailableException("Claude API: interrupted."), false, null);
    }
    int status = response.statusCode();
    if (status == 200) {
      return Attempt.ok(parse(response.body()));
    }
    return Attempt.failed(
        new AiUnavailableException(errorMessage(status, response)),
        status == 408 || status == 409 || status == 429 || status >= 500,
        retryAfter(response).orElse(null));
  }

  /** The structured text of a successful reply, after checking why the model stopped. */
  static ModelOutput parse(String responseBody) {
    JsonNode message;
    try {
      message = JSON.readTree(responseBody);
    } catch (JacksonException e) {
      throw new AiUnavailableException("Claude API: the reply is not JSON.");
    }
    String stop = message.path("stop_reason").asString("");
    if ("refusal".equals(stop)) {
      throw new AiUnavailableException("The model declined the request.");
    }
    if ("max_tokens".equals(stop)) {
      throw new AiUnavailableException("The reply was cut off at the token limit.");
    }
    // After a fallback the content can hold other blocks; the answer is the last text block.
    String text = null;
    for (JsonNode block : message.path("content")) {
      if ("text".equals(block.path("type").asString(""))) {
        text = block.path("text").asString("");
      }
    }
    if (text == null) {
      throw new AiUnavailableException("The reply had no structured text.");
    }
    ModelOutput output;
    try {
      output = JSON.readValue(text, ModelOutput.class);
    } catch (JacksonException e) {
      throw new AiUnavailableException("The reply did not match the expected structure.");
    }
    if (output.explanations() == null) {
      throw new AiUnavailableException("The reply did not match the expected structure.");
    }
    return output;
  }

  /** Status, error type and the API's own message, short, without anything from the request. */
  private static String errorMessage(int status, HttpResponse<String> response) {
    StringBuilder message = new StringBuilder("Claude API: HTTP ").append(status);
    try {
      JsonNode error = JSON.readTree(response.body()).path("error");
      String type = error.path("type").asString("");
      String detail = error.path("message").asString("");
      if (!type.isEmpty()) {
        message.append(' ').append(type);
      }
      if (!detail.isEmpty()) {
        message.append(": ").append(detail.length() > MAX_ERROR_DETAIL ? detail.substring(0, MAX_ERROR_DETAIL) + "…" : detail);
      }
    } catch (JacksonException e) {
      // Not a JSON error body (a proxy, for example): the status is enough.
    }
    response.headers().firstValue("request-id").ifPresent(id -> message.append(" (request-id ").append(id).append(')'));
    return message.toString();
  }

  private static Optional<Duration> retryAfter(HttpResponse<String> response) {
    return response.headers().firstValue("retry-after").flatMap(value -> {
      try {
        long seconds = Long.parseLong(value.strip());
        return seconds >= 0 ? Optional.of(Duration.ofSeconds(seconds)) : Optional.empty();
      } catch (NumberFormatException e) {
        return Optional.empty();
      }
    });
  }

  private static void sleep(Duration wait) {
    try {
      Thread.sleep(wait);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new AiUnavailableException("Claude API: interrupted.");
    }
  }

  private static String simpleName(Throwable cause) {
    return cause == null ? "unknown" : cause.getClass().getSimpleName();
  }

  private static Duration min(Duration a, Duration b) {
    return a.compareTo(b) <= 0 ? a : b;
  }

  private static ObjectNode outputSchema() {
    ObjectNode explanation = object();
    ObjectNode props = explanation.putObject("properties");
    property(props, "index", "integer", "The finding's indice, as received.");
    property(props, "explanation", "string", "Why it fails, in plain words, in one to three sentences.");
    property(props, "suggestion", "string", "A concrete correction the issuer can make.");
    required(explanation, "index", "explanation", "suggestion");

    ObjectNode schema = object();
    ObjectNode top = schema.putObject("properties");
    ObjectNode explanations = top.putObject("explanations");
    explanations.put("type", "array");
    explanations.put("description", "One entry per finding, in the order of the findings received.");
    explanations.set("items", explanation);
    property(
        top,
        "summary",
        "string",
        "One or two sentences on what the invoice is: type, total and currency, and what it covers."
            + " No names or tax IDs.");
    required(schema, "explanations", "summary");
    return schema;
  }

  private static ObjectNode object() {
    ObjectNode node = JSON.createObjectNode();
    node.put("type", "object");
    node.put("additionalProperties", false);
    return node;
  }

  private static void property(ObjectNode properties, String name, String type, String description) {
    ObjectNode property = properties.putObject(name);
    property.put("type", type);
    property.put("description", description);
  }

  private static void required(ObjectNode node, String... names) {
    ArrayNode required = node.putArray("required");
    for (String name : names) {
      required.add(name);
    }
  }

  private record Attempt(ModelOutput output, AiUnavailableException failure, boolean retryable, Duration delay) {

    static Attempt ok(ModelOutput output) {
      return new Attempt(output, null, false, null);
    }

    static Attempt failed(AiUnavailableException failure, boolean retryable, Duration delay) {
      return new Attempt(null, failure, retryable, delay);
    }

    Optional<Duration> retryAfter() {
      return Optional.ofNullable(delay);
    }

    ModelOutput result() {
      if (failure != null) {
        throw failure;
      }
      return output;
    }
  }

  @Override
  public void close() {
    http.close();
  }
}
