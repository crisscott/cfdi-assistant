package dev.crisscott.cfdi.ai;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

/**
 * How the AI layer runs, read from the environment. Without {@code ANTHROPIC_API_KEY} there are no
 * settings, so no client is built and nothing goes to the network.
 *
 * @param apiKey Anthropic API key
 * @param model model id, {@code CFDI_AI_MODEL} (default {@link #DEFAULT_MODEL})
 * @param timeout limit for the whole call, {@code CFDI_AI_TIMEOUT_SECONDS} (default 30 s)
 */
public record AiSettings(String apiKey, String model, Duration timeout) {

  /** The current Sonnet, as the spec asks: fast enough for a CLI and good at short explanations. */
  public static final String DEFAULT_MODEL = "claude-sonnet-5-5";

  public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

  @Override
  public String toString() {
    return "AiSettings[model=" + model + ", timeout=" + timeout + "]";
  }

  public static Optional<AiSettings> fromEnvironment() {
    return fromEnvironment(System.getenv());
  }

  static Optional<AiSettings> fromEnvironment(Map<String, String> env) {
    String key = env.get("ANTHROPIC_API_KEY");
    // An installer may pass an unfilled optional field as its literal placeholder.
    if (key == null || key.isBlank() || key.strip().startsWith("${")) {
      return Optional.empty();
    }
    String model = env.getOrDefault("CFDI_AI_MODEL", "").strip();
    return Optional.of(
        new AiSettings(
            key.strip(), model.isEmpty() ? DEFAULT_MODEL : model, timeout(env.get("CFDI_AI_TIMEOUT_SECONDS"))));
  }

  private static Duration timeout(String seconds) {
    if (seconds == null || seconds.isBlank()) {
      return DEFAULT_TIMEOUT;
    }
    try {
      long value = Long.parseLong(seconds.strip());
      return value > 0 ? Duration.ofSeconds(value) : DEFAULT_TIMEOUT;
    } catch (NumberFormatException e) {
      return DEFAULT_TIMEOUT;
    }
  }
}
