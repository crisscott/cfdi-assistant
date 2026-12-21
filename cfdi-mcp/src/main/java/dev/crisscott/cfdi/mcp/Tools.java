package dev.crisscott.cfdi.mcp;

import dev.crisscott.cfdi.CfdiValidator;
import dev.crisscott.cfdi.ai.AiExplainer;
import dev.crisscott.cfdi.ai.AiReportJson;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.report.Language;
import dev.crisscott.cfdi.report.Messages;
import dev.crisscott.cfdi.report.Report;
import dev.crisscott.cfdi.report.ReportJson;
import dev.crisscott.cfdi.xml.ReadOptions;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** The tools of the server. Input problems come back as tool errors, never as exceptions. */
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
          "xml": {"type": "string", "description": "The CFDI 4.0 XML as text. Use exactly one of xml, path or name. Prefer name or path: text copied through a chat can be altered and then fail the seal check."},
          "path": {"type": "string", "description": "Path of a local CFDI XML file, absolute or relative to the server's working directory. Use exactly one of xml, path or name."},
          "name": {"type": "string", "description": "File name of an invoice in the person's invoice folder, as listed by list_cfdi_files (no path). Use exactly one of xml, path or name."},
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

  private static final String LIST_SCHEMA =
      """
      {
        "type": "object",
        "properties": {},
        "additionalProperties": false
      }
      """;

  private static final String NO_FOLDER =
      "No invoice folder is configured. Set the CFDI_FOLDER environment variable to the folder where"
          + " the invoices are (in Claude Desktop: choose it in the extension's settings), or pass"
          + " xml or path instead.";

  private final McpJsonMapper jsonMapper;
  private final CfdiValidator validator = new CfdiValidator();
  private final Optional<AiExplainer> explainer;
  private final Optional<InvoiceFolder> folder;

  Tools(McpJsonMapper jsonMapper, Optional<AiExplainer> explainer) {
    this(jsonMapper, explainer, Optional.empty());
  }

  /**
   * @param explainer present only when the server was started with {@code --ai} and an API key
   * @param folder the person's invoice folder, when {@code CFDI_FOLDER} is set
   */
  Tools(McpJsonMapper jsonMapper, Optional<AiExplainer> explainer, Optional<InvoiceFolder> folder) {
    this.jsonMapper = jsonMapper;
    this.explainer = explainer;
    this.folder = folder;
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

  SyncToolSpecification listCfdiFiles() {
    McpSchema.Tool tool =
        McpSchema.Tool.builder("list_cfdi_files", jsonMapper, LIST_SCHEMA)
            .title("List the invoices of the invoice folder")
            .description(
                "Lists the .xml files of the person's invoice folder (name, size, modified date;"
                    + " newest first, at most "
                    + InvoiceFolder.MAX_LISTED
                    + "), without their content. Use the names with validate_cfdi's name argument."
                    + " Fails with instructions if no folder is configured (CFDI_FOLDER).")
            .annotations(READ_ONLY)
            .build();
    return SyncToolSpecification.builder()
        .tool(tool)
        .callHandler((exchange, request) -> listFiles())
        .build();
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
    Object name = arguments.get("name");
    if ((xml != null ? 1 : 0) + (path != null ? 1 : 0) + (name != null ? 1 : 0) != 1) {
      return error("Pass exactly one of xml, path or name.");
    }
    byte[] bytes;
    if (xml != null) {
      bytes = String.valueOf(xml).getBytes(StandardCharsets.UTF_8);
    } else if (name != null) {
      if (folder.isEmpty()) {
        return error(NO_FOLDER);
      }
      try (InputStream in = Files.newInputStream(folder.get().resolve(String.valueOf(name)))) {
        // One byte over the limit is enough for the core to report XML-002.
        bytes = in.readNBytes((int) ReadOptions.DEFAULT_MAX_BYTES + 1);
      } catch (InvoiceFolder.FolderException e) {
        return error(e.getMessage());
      } catch (IOException e) {
        return error("Could not read " + name + ": " + e.getMessage());
      }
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

  CallToolResult listFiles() {
    if (folder.isEmpty()) {
      return error(NO_FOLDER);
    }
    InvoiceFolder.Listing listing;
    try {
      listing = folder.get().list();
    } catch (InvoiceFolder.FolderException e) {
      return error(e.getMessage());
    }
    List<Map<String, Object>> files = new ArrayList<>();
    for (InvoiceFolder.Entry entry : listing.files()) {
      Map<String, Object> item = new LinkedHashMap<>();
      item.put("name", entry.name());
      item.put("sizeBytes", entry.sizeBytes());
      item.put("modified", entry.modified().toString());
      files.add(item);
    }
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("carpeta", listing.folderName());
    result.put("total", listing.total());
    result.put("truncated", listing.truncated());
    result.put("archivos", files);
    return CallToolResult.builder()
        .addTextContent(JSON.writerWithDefaultPrettyPrinter().writeValueAsString(result))
        .structuredContent(result)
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
