package dev.crisscott.cfdi.ai;

import java.util.List;

/**
 * What the model returns, as a structured output. {@link ClaudeModelClient#OUTPUT_SCHEMA} is the
 * JSON schema of this record, with a description of each field; keep both in step.
 */
public record ModelOutput(List<Explanation> explanations, String summary) {

  public record Explanation(int index, String explanation, String suggestion) {}
}
