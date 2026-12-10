package dev.crisscott.cfdi.ai;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.Language;
import dev.crisscott.cfdi.report.Report;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.w3c.dom.Document;

/**
 * Explains a finished report with the model. The report comes from the deterministic validation
 * and is only read: {@code valido} and {@code hallazgos} are the same with or without AI.
 *
 * <p>Any failure (network, timeout, API error, refusal) becomes a warning in the {@link AiResult};
 * the report is always delivered.
 */
public final class AiExplainer implements AutoCloseable {

  private final ModelClient client;

  public AiExplainer(ModelClient client) {
    this.client = client;
  }

  /** An explainer on the Claude API, or empty without {@code ANTHROPIC_API_KEY}. */
  public static Optional<AiExplainer> fromEnvironment() {
    return AiSettings.fromEnvironment().map(settings -> new AiExplainer(new ClaudeModelClient(settings)));
  }

  /**
   * @param xml the bytes that were validated, to take the fragment of each affected node
   */
  public AiResult explain(Report report, byte[] xml, Language language) {
    String user = Prompt.user(report, parse(xml), language);
    ModelOutput output;
    try {
      output = client.complete(Prompt.SYSTEM, user);
    } catch (AiUnavailableException e) {
      return AiResult.unavailable(e.getMessage());
    } catch (RuntimeException e) {
      return AiResult.unavailable("Unexpected AI error: " + e);
    }
    return result(report, output);
  }

  /** Keeps one explanation per known finding, in report order; anything else is dropped. */
  static AiResult result(Report report, ModelOutput output) {
    List<Finding> findings = report.findings();
    Map<Integer, AiResult.Explanation> byIndex = new LinkedHashMap<>();
    if (output.explanations() != null) {
      for (ModelOutput.Explanation item : output.explanations()) {
        if (item == null || item.index() < 0 || item.index() >= findings.size()) {
          continue;
        }
        byIndex.putIfAbsent(
            item.index(),
            new AiResult.Explanation(
                item.index(),
                findings.get(item.index()).code().code(),
                blankToNull(item.explanation()),
                blankToNull(item.suggestion())));
      }
    }
    List<AiResult.Explanation> ordered = new ArrayList<>();
    for (int i = 0; i < findings.size(); i++) {
      if (byIndex.containsKey(i)) {
        ordered.add(byIndex.get(i));
      }
    }
    return new AiResult(ordered, blankToNull(output.summary()), null);
  }

  private static Document parse(byte[] xml) {
    if (xml == null) {
      return null;
    }
    return new SecureXmlReader().read(xml) instanceof ReadResult.Parsed(Document document) ? document : null;
  }

  private static String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.strip();
  }

  @Override
  public void close() {
    client.close();
  }
}
