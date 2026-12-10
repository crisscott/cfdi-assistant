package dev.crisscott.cfdi.mcp;

import dev.crisscott.cfdi.CfdiValidator;
import dev.crisscott.cfdi.ai.AiExplainer;
import dev.crisscott.cfdi.ai.AiReportJson;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.report.Language;
import dev.crisscott.cfdi.report.Messages;
import dev.crisscott.cfdi.report.Report;
import dev.crisscott.cfdi.report.ReportJson;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** The two tools of the server. Input problems come back as tool errors, never as exceptions. */
final class Tools {

  private static final JsonMapper JSON = JsonMapper.builder().build();

  private static final McpSchema.ToolAnnotations READ_ONLY =
      McpSchema.ToolAnnotations.builder()
          .readOnlyHint(true)
          .destructiveHint(false)
          .idempotentHint(true)
          .openWorldHint(false)
          .build();

  private static final String VALIDATE_SCHEMA =
      """
      {
        "type": "object",
        "properties": {
          "xml": {"type": "string", "description": "The CFDI 4.0 XML as text. Use this or path."},
          "path": {"type": "string", "description": "Path of a local CFDI XML file, absolute or relative to the server's working directory. Use this or xml."},
          "lang": {"type": "string", "enum": ["es", "en"], "description": "Language of the messages (default es)."}
        },
        "additionalProperties": false
      }
      """;

  private static final String EXPLAIN_SCHEMA =
      """
      {
        "type": "object",
        "properties": {
          "code": {"type": "string", "description": "A finding code from a report, such as TOTAL-004 or SELLO-003."},
          "lang": {"type": "string", "enum": ["es", "en"], "description": "Language of the description (default es)."}
        },
        "required": ["code"],
        "additionalProperties": false
      }
      """;

  private final McpJsonMapper jsonMapper;
  private final CfdiValidator validator = new CfdiValidator();
  private final Optional<AiExplainer> explainer;

  /**
   * @param explainer present only when the server was started with {@code --ai} and an API key
   */
  Tools(McpJsonMapper jsonMapper, Optional<AiExplainer> explainer) {
    this.jsonMapper = jsonMapper;
    this.explainer = explainer;
  }

  SyncToolSpecification validateCfdi() {
    McpSchema.Tool tool =
        McpSchema.Tool.builder("validate_cfdi", jsonMapper, VALIDATE_SCHEMA)
            .title("Validate CFDI 4.0")
            .description(validateDescription())
            .annotations(READ_ONLY)
            .build();
    return SyncToolSpecification.builder()
        .tool(tool)
        .callHandler((exchange, request) -> validate(request.arguments()))
        .build();
  }

  private String validateDescription() {
    String base =
        "Validates a CFDI 4.0 XML offline: secure parsing, SAT schema, cadena original and"
            + " sello, amounts, taxes and catalog rules. Returns the JSON report: valido,"
            + " hallazgos (code, severity, path, message, Annex 20 reference, expected and"
            + " found values) and datos (key data of the CFDI).";
    return explainer.isEmpty()
        ? base + " Deterministic; no AI."
        : base
            + " The verdict and findings are deterministic. This server also sends the findings"
            + " and the affected XML nodes to the Claude API and adds explicaciones (one per"
            + " finding), resumen, or avisoIa if that call failed.";
  }

  SyncToolSpecification explainCode() {
    McpSchema.Tool tool =
        McpSchema.Tool.builder("explain_code", jsonMapper, EXPLAIN_SCHEMA)
            .title("Explain a finding code")
            .description(
                "Describes a finding code of validate_cfdi: severity, fixed message (with the"
                    + " placeholders {ruta}, {esperado} and {encontrado}) and its Annex 20"
                    + " reference.")
            .annotations(READ_ONLY)
            .build();
    return SyncToolSpecification.builder()
        .tool(tool)
        .callHandler((exchange, request) -> explain(request.arguments()))
        .build();
  }

  CallToolResult validate(Map<String, Object> arguments) {
    Language language;
    try {
      language = language(arguments);
    } catch (IllegalArgumentException e) {
      return error(e.getMessage());
    }
    Object xml = arguments.get("xml");
    Object path = arguments.get("path");
    if ((xml == null) == (path == null)) {
      return error("Pass exactly one of xml or path.");
    }
    byte[] bytes;
    if (xml != null) {
      bytes = String.valueOf(xml).getBytes(StandardCharsets.UTF_8);
    } else {
      try {
        Path file = Path.of(String.valueOf(path));
        if (!Files.isRegularFile(file)) {
          return error("Not a file: " + file.toAbsolutePath());
        }
        bytes = Files.readAllBytes(file);
      } catch (InvalidPathException | IOException e) {
        return error("Could not read " + path + ": " + e.getMessage());
      }
    }
    Report report = validator.validate(bytes);
    ObjectNode json =
        explainer.isPresent()
            ? AiReportJson.toTree(report, language, explainer.get().explain(report, bytes, language))
            : ReportJson.toTree(report, language);
    return CallToolResult.builder()
        .addTextContent(JSON.writerWithDefaultPrettyPrinter().writeValueAsString(json))
        .structuredContent(JSON.convertValue(json, Map.class))
        .isError(false)
        .build();
  }

  CallToolResult explain(Map<String, Object> arguments) {
    Language language;
    try {
      language = language(arguments);
    } catch (IllegalArgumentException e) {
      return error(e.getMessage());
    }
    String requested = String.valueOf(arguments.get("code"));
    var code = FindingCode.fromCode(requested);
    if (code.isEmpty()) {
      String known =
          Arrays.stream(FindingCode.values()).map(FindingCode::code).collect(Collectors.joining(", "));
      return error("Unknown code " + requested + ". Known codes: " + known);
    }
    Map<String, Object> description = new LinkedHashMap<>();
    description.put("codigo", code.get().code());
    description.put("severidad", code.get().severity().jsonValue());
    description.put("idioma", language.code());
    description.put("mensaje", Messages.template(code.get(), language));
    description.put("referencia", Messages.reference(code.get(), language));
    return CallToolResult.builder()
        .addTextContent(JSON.writerWithDefaultPrettyPrinter().writeValueAsString(description))
        .structuredContent(description)
        .isError(false)
        .build();
  }

  private static Language language(Map<String, Object> arguments) {
    Object lang = arguments.get("lang");
    if (lang == null) {
      return Language.ES;
    }
    return switch (String.valueOf(lang).toLowerCase(java.util.Locale.ROOT)) {
      case "es" -> Language.ES;
      case "en" -> Language.EN;
      default -> throw new IllegalArgumentException("lang must be es or en, not " + lang);
    };
  }

  private static CallToolResult error(String message) {
    return CallToolResult.builder()
        .addTextContent(message)
        .isError(true)
        .build();
  }
}
