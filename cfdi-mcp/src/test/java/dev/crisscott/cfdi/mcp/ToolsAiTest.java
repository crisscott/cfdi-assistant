package dev.crisscott.cfdi.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.ai.AiExplainer;
import dev.crisscott.cfdi.ai.ModelOutput;
import dev.crisscott.cfdi.fixtures.Fixture;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/** {@code validate_cfdi} is deterministic by default and adds explanations only when enabled. */
class ToolsAiTest {

  private static final JacksonMcpJsonMapper MAPPER = new JacksonMcpJsonMapper(JsonMapper.builder().build());

  private final AiExplainer explainer =
      new AiExplainer(
          (system, user) ->
              new ModelOutput(
                  List.of(new ModelOutput.Explanation(0, "The Total is off.", "Fix Total.")),
                  "An income invoice."));

  private static Map<String, Object> arguments() {
    return Map.of("xml", new String(Fixture.TOTAL_004_TOTAL.bytes(), StandardCharsets.UTF_8), "lang", "en");
  }

  @Test
  @SuppressWarnings("unchecked")
  void byDefaultThereIsNoAi() {
    Tools tools = new Tools(MAPPER, Optional.empty());

    Map<String, Object> report = (Map<String, Object>) tools.validate(arguments()).structuredContent();

    assertThat(report).doesNotContainKeys("explicaciones", "resumen", "avisoIa");
    assertThat(tools.validateCfdi().tool().description()).contains("no AI");
  }

  @Test
  @SuppressWarnings("unchecked")
  void withTheAiOnTheReportGainsExplanations() {
    Tools tools = new Tools(MAPPER, Optional.of(explainer));
    Map<String, Object> plain =
        (Map<String, Object>) new Tools(MAPPER, Optional.empty()).validate(arguments()).structuredContent();

    CallToolResult result = tools.validate(arguments());
    Map<String, Object> report = (Map<String, Object>) result.structuredContent();

    assertThat(result.isError()).isFalse();
    assertThat(report.get("valido")).isEqualTo(plain.get("valido"));
    assertThat(report.get("hallazgos")).isEqualTo(plain.get("hallazgos"));
    assertThat((List<Map<String, Object>>) report.get("explicaciones"))
        .singleElement()
        .satisfies(e -> assertThat(e).containsEntry("codigo", "TOTAL-004").containsEntry("sugerencia", "Fix Total."));
    assertThat(report).containsEntry("resumen", "An income invoice.");
    assertThat(tools.validateCfdi().tool().description()).contains("Claude API");
  }
}
