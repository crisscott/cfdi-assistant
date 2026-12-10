package dev.crisscott.cfdi.cli;

import dev.crisscott.cfdi.ai.AiExplainer;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Where the CLI gets its AI from: an explainer (empty without {@code ANTHROPIC_API_KEY}) and the
 * file that records that the privacy notice was already shown.
 *
 * @param explainer called once per run, only when the AI is not turned off with {@code --no-ai}
 * @param noticeShown marker file; when it exists the notice is not repeated
 */
record AiSetup(Supplier<Optional<AiExplainer>> explainer, Path noticeShown) {

  static AiSetup fromEnvironment() {
    return new AiSetup(AiExplainer::fromEnvironment, configDir(System.getenv()).resolve("ai-notice-shown"));
  }

  /** {@code CFDI_CONFIG_DIR}, else {@code $XDG_CONFIG_HOME/cfdi-assistant}, else {@code ~/.config/cfdi-assistant}. */
  static Path configDir(Map<String, String> env) {
    String own = env.get("CFDI_CONFIG_DIR");
    if (own != null && !own.isBlank()) {
      return Path.of(own);
    }
    String xdg = env.get("XDG_CONFIG_HOME");
    Path base =
        xdg != null && !xdg.isBlank()
            ? Path.of(xdg)
            : Path.of(System.getProperty("user.home"), ".config");
    return base.resolve("cfdi-assistant");
  }
}
