package dev.crisscott.cfdi.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.ai.AiExplainer;
import dev.crisscott.cfdi.ai.AiUnavailableException;
import dev.crisscott.cfdi.ai.ModelClient;
import dev.crisscott.cfdi.ai.ModelOutput;
import dev.crisscott.cfdi.fixtures.Fixture;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** {@code cfdi validate} with the AI layer, on a simulated model. */
class CliAiTest {

  private static final JsonMapper JSON = JsonMapper.builder().build();

  @TempDir Path dir;

  private final AtomicInteger explainers = new AtomicInteger();
  private final AtomicInteger calls = new AtomicInteger();
  private StringWriter out;
  private StringWriter err;

  private ModelClient model(ModelOutput answer) {
    return (system, user) -> {
      calls.incrementAndGet();
      return answer;
    };
  }

  private int run(ModelClient model, String... args) {
    out = new StringWriter();
    err = new StringWriter();
    AiSetup ai =
        new AiSetup(
            () -> {
              explainers.incrementAndGet();
              return Optional.of(new AiExplainer(model));
            },
            dir.resolve("config").resolve("ai-notice-shown"));
    CommandLine commandLine = Cli.commandLine(ai);
    commandLine.setOut(new PrintWriter(out, true));
    commandLine.setErr(new PrintWriter(err, true));
    return commandLine.execute(args);
  }

  private String file(Fixture fixture) throws IOException {
    Path path = dir.resolve(Path.of(fixture.path()).getFileName());
    Files.write(path, fixture.bytes());
    return path.toString();
  }

  private static final ModelOutput ANSWER =
      new ModelOutput(
          List.of(new ModelOutput.Explanation(0, "El Total no cuadra.", "Corrige el atributo Total.")),
          "Factura de ingreso en MXN.");

  @Test
  void addsExplanationsToTheTextReport() throws IOException {
    int exit = run(model(ANSWER), "validate", file(Fixture.TOTAL_004_TOTAL));

    assertThat(exit).isEqualTo(Cli.INVALID);
    assertThat(out.toString())
        .contains("TOTAL-004")
        .contains("Explicación (IA): El Total no cuadra.")
        .contains("Sugerencia (IA): Corrige el atributo Total.")
        .contains("Resumen (IA): Factura de ingreso en MXN.");
    assertThat(calls).hasValue(1);
  }

  @Test
  void addsExplanationsToTheJsonReportWithoutChangingTheVerdict() throws IOException {
    String xml = file(Fixture.TOTAL_004_TOTAL);
    run(model(ANSWER), "validate", xml, "--format", "json", "--no-ai");
    JsonNode plain = JSON.readTree(out.toString());

    int exit = run(model(ANSWER), "validate", xml, "--format", "json");
    JsonNode withAi = JSON.readTree(out.toString());

    assertThat(exit).isEqualTo(Cli.INVALID);
    assertThat(withAi.get("valido")).isEqualTo(plain.get("valido"));
    assertThat(withAi.get("hallazgos")).isEqualTo(plain.get("hallazgos"));
    assertThat(withAi.get("explicaciones").get(0).get("codigo").asString()).isEqualTo("TOTAL-004");
    assertThat(withAi.get("resumen").asString()).isEqualTo("Factura de ingreso en MXN.");
    assertThat(plain.has("explicaciones")).isFalse();
  }

  @Test
  void theNoticeGoesToStderrOnlyTheFirstTime() throws IOException {
    String xml = file(Fixture.INGRESO_VALIDO);

    assertThat(run(model(ANSWER), "validate", xml, "--format", "json")).isEqualTo(Cli.VALID);
    assertThat(err.toString()).contains("IA activada").contains("--no-ai");
    JSON.readTree(out.toString()); // stdout is still pure JSON
    assertThat(dir.resolve("config").resolve("ai-notice-shown")).exists();

    run(model(ANSWER), "validate", xml, "--lang", "en");
    assertThat(err.toString()).isEmpty();
  }

  @Test
  void noAiNeverBuildsAClient() throws IOException {
    int exit = run(model(ANSWER), "validate", file(Fixture.TOTAL_004_TOTAL), "--no-ai");

    assertThat(exit).isEqualTo(Cli.INVALID);
    assertThat(explainers).hasValue(0);
    assertThat(calls).hasValue(0);
    assertThat(out.toString()).doesNotContain("(IA)");
    assertThat(err.toString()).isEmpty();
  }

  @Test
  void aFailingModelKeepsTheExitCodeAndWarns() throws IOException {
    ModelClient failing =
        (system, user) -> {
          throw new AiUnavailableException("Claude API: timeout");
        };

    int exit = run(failing, "validate", file(Fixture.TOTAL_004_TOTAL), "--lang", "en");

    assertThat(exit).isEqualTo(Cli.INVALID);
    assertThat(out.toString())
        .contains("TOTAL-004")
        .contains("No AI explanations: Claude API: timeout. The fixed messages are shown.");
  }

  @Test
  void theConfigFolderFollowsTheEnvironment() {
    assertThat(AiSetup.configDir(Map.of("CFDI_CONFIG_DIR", "/tmp/cfdi"))).isEqualTo(Path.of("/tmp/cfdi"));
    assertThat(AiSetup.configDir(Map.of("XDG_CONFIG_HOME", "/x"))).isEqualTo(Path.of("/x/cfdi-assistant"));
    assertThat(AiSetup.configDir(Map.of()))
        .isEqualTo(Path.of(System.getProperty("user.home"), ".config", "cfdi-assistant"));
  }
}
