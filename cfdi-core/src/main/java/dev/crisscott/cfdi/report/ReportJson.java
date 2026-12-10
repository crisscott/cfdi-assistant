package dev.crisscott.cfdi.report;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Writes a {@link Report} as the JSON documented in {@code docs/specs/mvp.md} §4.2.
 *
 * <p>Field names are in Spanish and are part of the public contract. Fields without a value are
 * left out. An incompatible change to this format must bump {@link #SCHEMA_VERSION}.
 */
public final class ReportJson {

  public static final String SCHEMA_VERSION = "1";

  private static final JsonMapper MAPPER =
      JsonMapper.builder()
          .changeDefaultPropertyInclusion(
              inclusion ->
                  JsonInclude.Value.construct(
                      JsonInclude.Include.NON_EMPTY, JsonInclude.Include.NON_EMPTY))
          .build();

  private ReportJson() {}

  /** The report as a JSON tree, with messages and references in {@code language}. */
  public static ObjectNode toTree(Report report, Language language) {
    ObjectNode root = MAPPER.createObjectNode();
    root.put("schemaVersion", SCHEMA_VERSION);
    root.put("idioma", language.code());
    root.put("valido", report.valid());
    ArrayNode findings = root.putArray("hallazgos");
    for (Finding finding : report.findings()) {
      ObjectNode node = findings.addObject();
      node.put("codigo", finding.code().code());
      node.put("severidad", finding.severity().jsonValue());
      putIfPresent(node, "ruta", finding.path());
      node.put("mensaje", Messages.message(finding, language));
      node.put("referencia", Messages.reference(finding.code(), language));
      putIfPresent(node, "esperado", finding.expected());
      putIfPresent(node, "encontrado", finding.found());
      putIfPresent(node, "detalle", finding.detail());
    }
    if (report.data() != null) {
      root.set("datos", MAPPER.valueToTree(report.data()));
    }
    return root;
  }

  /** The report as pretty-printed JSON. */
  public static String write(Report report, Language language) {
    return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(toTree(report, language));
  }

  private static void putIfPresent(ObjectNode node, String field, String value) {
    if (value != null) {
      node.put(field, value);
    }
  }
}
