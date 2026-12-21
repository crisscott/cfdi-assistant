package dev.crisscott.cfdi.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.json.JsonMapper;

/** {@code list_cfdi_files} and the {@code name} argument of {@code validate_cfdi}. */
class ToolsFolderTest {

  private static final JacksonMcpJsonMapper MAPPER = new JacksonMcpJsonMapper(JsonMapper.builder().build());

  @TempDir Path dir;

  private Tools withFolder() {
    return new Tools(MAPPER, Optional.empty(), Optional.of(new InvoiceFolder(dir)));
  }

  private static String text(CallToolResult result) {
    return ((McpSchema.TextContent) result.content().get(0)).text();
  }

  @Test
  @SuppressWarnings("unchecked")
  void listsTheInvoicesWithoutTheirContent() throws IOException {
    Files.write(dir.resolve("total.xml"), Fixture.TOTAL_004_TOTAL.bytes());
    Files.writeString(dir.resolve("notes.txt"), "x");

    CallToolResult result = withFolder().listFiles();

    assertThat(result.isError()).isFalse();
    Map<String, Object> listing = (Map<String, Object>) result.structuredContent();
    assertThat(listing).containsEntry("carpeta", dir.getFileName().toString()).containsEntry("total", 1);
    assertThat(listing).containsEntry("truncated", false);
    List<Map<String, Object>> files = (List<Map<String, Object>>) listing.get("archivos");
    assertThat(files).singleElement().satisfies(file -> {
      assertThat(file).containsEntry("name", "total.xml");
      assertThat(file.get("sizeBytes")).isEqualTo((long) Fixture.TOTAL_004_TOTAL.bytes().length);
      assertThat(file.get("modified").toString()).endsWith("Z");
    });
    assertThat(text(result)).contains("total.xml").doesNotContain(dir.toString()).doesNotContain("<cfdi");
  }

  @Test
  @SuppressWarnings("unchecked")
  void validatingByNameGivesTheSameReportAsByPath() throws IOException {
    Path file = dir.resolve("total.xml");
    Files.write(file, Fixture.TOTAL_004_TOTAL.bytes());
    Tools tools = withFolder();

    CallToolResult byName = tools.validate(Map.of("name", "total.xml", "lang", "en"));
    CallToolResult byPath = tools.validate(Map.of("path", file.toString(), "lang", "en"));

    assertThat(byName.isError()).isFalse();
    assertThat(byName.structuredContent()).isEqualTo(byPath.structuredContent());
    Map<String, Object> report = (Map<String, Object>) byName.structuredContent();
    assertThat(report).containsEntry("valido", false);
  }

  @Test
  void anOversizedFileIsReportedByTheCoreNotReadWhole() throws IOException {
    byte[] big = new byte[(int) dev.crisscott.cfdi.xml.ReadOptions.DEFAULT_MAX_BYTES + 10];
    java.util.Arrays.fill(big, (byte) ' ');
    Files.write(dir.resolve("big.xml"), big);

    CallToolResult result = withFolder().validate(Map.of("name", "big.xml"));

    assertThat(result.isError()).isFalse();
    assertThat(text(result)).contains("XML-002");
  }

  @Test
  void exactlyOneOfXmlPathOrNameIsRequired() {
    Tools tools = withFolder();

    assertThat(tools.validate(Map.of()).isError()).isTrue();
    assertThat(tools.validate(Map.of("xml", "<a/>", "name", "a.xml")).isError()).isTrue();
    assertThat(tools.validate(Map.of("path", "a.xml", "name", "a.xml")).isError()).isTrue();
    assertThat(text(tools.validate(Map.of("xml", "<a/>", "path", "a.xml", "name", "a.xml"))))
        .contains("exactly one of xml, path or name");
  }

  @Test
  void nameProblemsAreToolErrors() throws IOException {
    Files.writeString(dir.resolve("a.xml"), "<a/>");
    Tools tools = withFolder();

    assertThat(tools.validate(Map.of("name", "../a.xml")).isError()).isTrue();
    assertThat(tools.validate(Map.of("name", "sub/a.xml")).isError()).isTrue();
    CallToolResult missing = tools.validate(Map.of("name", "missing.xml"));
    assertThat(missing.isError()).isTrue();
    assertThat(text(missing)).contains("No file named missing.xml");
  }

  @Test
  void withoutAFolderBothFeaturesExplainHowToConfigureIt() {
    Tools tools = new Tools(MAPPER, Optional.empty());

    CallToolResult list = tools.listFiles();
    CallToolResult validate = tools.validate(Map.of("name", "a.xml"));

    for (CallToolResult result : List.of(list, validate)) {
      assertThat(result.isError()).isTrue();
      assertThat(text(result)).contains("CFDI_FOLDER").contains("extension's settings");
    }
  }

  @Test
  void aMissingFolderIsAToolError() {
    Tools tools = new Tools(MAPPER, Optional.empty(), Optional.of(new InvoiceFolder(dir.resolve("gone"))));

    CallToolResult result = tools.listFiles();

    assertThat(result.isError()).isTrue();
    assertThat(text(result)).contains("gone").contains("does not exist");
  }

  @Test
  void theListToolIsReadOnlyAndTakesNoArguments() {
    McpSchema.Tool tool = withFolder().listCfdiFiles().tool();

    assertThat(tool.name()).isEqualTo("list_cfdi_files");
    assertThat(tool.annotations().readOnlyHint()).isTrue();
    assertThat(tool.inputSchema()).containsEntry("type", "object");
    assertThat((Map<?, ?>) tool.inputSchema().get("properties")).isEmpty();
  }
}
