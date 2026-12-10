package dev.crisscott.cfdi.ai;

import java.util.List;

/**
 * What the AI layer adds to a report. It never touches the report itself.
 *
 * @param explanations one per finding the model explained, by its position in the report
 * @param summary a short description of the CFDI, or {@code null}
 * @param warning why there are no explanations (API error, timeout…), or {@code null}
 */
public record AiResult(List<Explanation> explanations, String summary, String warning) {

  public AiResult {
    explanations = List.copyOf(explanations);
  }

  public record Explanation(int index, String code, String explanation, String suggestion) {}

  static AiResult unavailable(String warning) {
    return new AiResult(List.of(), null, warning);
  }
}
