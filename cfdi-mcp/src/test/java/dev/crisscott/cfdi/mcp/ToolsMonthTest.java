package dev.crisscott.cfdi.mcp;

import static dev.crisscott.cfdi.fixtures.MonthCfdis.TAXPAYER;
import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.MonthCfdis;
import dev.crisscott.cfdi.month.MonthReviewJson;
import dev.crisscott.cfdi.month.MonthReviewer;
import dev.crisscott.cfdi.report.Language;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;
import tools.jackson.databind.json.JsonMapper;

/** {@code review_month}, and {@code explain_code} with its codes. */
class ToolsMonthTest {

  private static final JacksonMcpJsonMapper MAPPER =
      new JacksonMcpJsonMapper(JsonMapper.builder().build());

  @TempDir Path dir;

  private Tools withFolder() {
    return new Tools(MAPPER, Optional.empty(), Optional.of(new InvoiceFolder(dir)));
  }

  private static String text(CallToolResult result) {
    return ((McpSchema.TextContent) result.content().get(0)).text();
  }

  @Test
  void givesTheSameReportAsTheCli() throws Exception {
    int i = 0;
    for (Document document : MonthCfdis.example()) {
      Files.write(dir.resolve(++i + ".xml"), MonthCfdis.bytes(document));
    }

    CallToolResult result = withFolder().review(Map.of("month", "2026-11", "rfc", TAXPAYER));

    // What `cfdi month --format json` prints.
    String cli =
        MonthReviewJson.write(
            new MonthReviewer().review(dir, YearMonth.of(2026, 11), TAXPAYER), Language.ES);
    assertThat(result.isError()).isFalse();
    assertThat(text(result)).isEqualTo(cli).doesNotContain(dir.toString());
  }

  @Test
  void problemsComeBackAsToolErrors() {
    Tools noFolder = new Tools(MAPPER, Optional.empty());

    assertThat(text(noFolder.review(Map.of("month", "2026-11")))).contains("CFDI_FOLDER");
    for (Map<String, Object> arguments :
        java.util.List.<Map<String, Object>>of(
            Map.of(), Map.of("month", "11/2026"), Map.of("month", "2026-11", "lang", "fr"))) {
      assertThat(withFolder().review(arguments).isError()).isTrue();
    }
    CallToolResult empty = withFolder().review(Map.of("month", "2026-11"));
    assertThat(empty.isError()).isTrue();
    assertThat(text(empty)).isEqualTo("La carpeta no tiene archivos .xml.");
  }

  @Test
  void explainsItsCodes() {
    CallToolResult result = withFolder().explain(Map.of("code", "mes-002"));

    assertThat(result.isError()).isFalse();
    assertThat(text(result)).contains("\"MES-002\"", "\"severidad\" : \"error\"", "{esperado}", "ImpSaldoAnt");
    assertThat(text(withFolder().explain(Map.of("code", "MES-999")))).contains("MES-001", "TOTAL-004");
  }
}
