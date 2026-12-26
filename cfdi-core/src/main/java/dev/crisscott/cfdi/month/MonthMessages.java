package dev.crisscott.cfdi.month;

import dev.crisscott.cfdi.month.MonthReview.MonthFinding;
import dev.crisscott.cfdi.month.MonthReview.Reason;
import dev.crisscott.cfdi.month.MonthReviewException.Problem;
import dev.crisscott.cfdi.report.Language;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/** Fixed texts of the month review, read from its ES/EN resource bundles. */
public final class MonthMessages {

  static final String BUNDLE = "dev.crisscott.cfdi.month.messages";

  /** Placeholders a finding message may use. */
  static final List<String> PLACEHOLDERS =
      List.of("{factura}", "{complemento}", "{esperado}", "{encontrado}");

  static final List<String> WARNINGS = List.of("CANCELLED", "NOT_VALIDATED");

  /** Files named in the "nothing usable" error; the rest would only make it unreadable. */
  private static final int MAX_FILES_IN_ERROR = 5;

  private static final ResourceBundle.Control NO_FALLBACK =
      ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

  private MonthMessages() {}

  public static String message(MonthFinding finding, Language language) {
    String text = template(finding.code(), language);
    for (Map.Entry<String, String> value : finding.values().entrySet()) {
      text = text.replace(value.getKey(), value.getValue() == null ? "—" : value.getValue());
    }
    return text;
  }

  /** The message of a code with its placeholders left as they are. */
  public static String template(MonthCode code, Language language) {
    return text(code.code() + ".message", language);
  }

  public static String reference(MonthCode code, Language language) {
    return text(code.code() + ".reference", language);
  }

  public static String reason(Reason reason, Language language) {
    return text("reason." + reason.name(), language);
  }

  /** What every review has to say about its own limits. */
  public static List<String> warnings(Language language) {
    return WARNINGS.stream().map(warning -> text("warning." + warning, language)).toList();
  }

  public static String error(MonthReviewException e, Language language) {
    String text = text("error." + e.problem().name(), language);
    if (e.problem() != Problem.NOTHING_USABLE) {
      return text;
    }
    String files =
        e.notReviewed().stream()
            .limit(MAX_FILES_IN_ERROR)
            .map(file -> file.file() + " (" + reason(file.reason(), language) + ")")
            .collect(Collectors.joining(", "));
    return text.replace("{archivos}", files + (e.notReviewed().size() > MAX_FILES_IN_ERROR ? "…" : ""));
  }

  static ResourceBundle bundle(Language language) {
    return ResourceBundle.getBundle(BUNDLE, language.locale(), NO_FALLBACK);
  }

  private static String text(String key, Language language) {
    return bundle(language).getString(key);
  }
}
