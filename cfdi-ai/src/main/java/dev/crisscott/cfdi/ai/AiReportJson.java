package dev.crisscott.cfdi.ai;

import dev.crisscott.cfdi.report.Language;
import dev.crisscott.cfdi.report.Report;
import dev.crisscott.cfdi.report.ReportJson;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * The report JSON of {@link ReportJson} plus what the AI added, in separate fields so the
 * deterministic part stays byte-for-byte the same:
 *
 * <ul>
 *   <li>{@code explicaciones[]}: {@code indice} (position in {@code hallazgos}), {@code codigo},
 *       {@code explicacion}, {@code sugerencia};
 *   <li>{@code resumen}: a short description of the CFDI;
 *   <li>{@code avisoIa}: why there are no explanations, when the AI failed.
 * </ul>
 */
public final class AiReportJson {

  private static final JsonMapper MAPPER = JsonMapper.builder().build();

  private AiReportJson() {}

  public static ObjectNode toTree(Report report, Language language, AiResult ai) {
    ObjectNode root = ReportJson.toTree(report, language);
    if (ai == null) {
      return root;
    }
    if (!ai.explanations().isEmpty()) {
      ArrayNode explanations = root.putArray("explicaciones");
      for (AiResult.Explanation explanation : ai.explanations()) {
        ObjectNode node = explanations.addObject();
        node.put("indice", explanation.index());
        node.put("codigo", explanation.code());
        putIfPresent(node, "explicacion", explanation.explanation());
        putIfPresent(node, "sugerencia", explanation.suggestion());
      }
    }
    putIfPresent(root, "resumen", ai.summary());
    putIfPresent(root, "avisoIa", ai.warning());
    return root;
  }

  public static String write(Report report, Language language, AiResult ai) {
    return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(toTree(report, language, ai));
  }

  private static void putIfPresent(ObjectNode node, String field, String value) {
    if (value != null) {
      node.put(field, value);
    }
  }
}
