package dev.crisscott.cfdi.report;

import java.util.List;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/** Fixed, human-readable texts for finding codes, read from the ES/EN resource bundles. */
public final class Messages {

  static final String BUNDLE = "dev.crisscott.cfdi.report.messages";

  /** Shown in place of a placeholder whose value is missing. */
  private static final String NO_VALUE = "—";

  private static final ResourceBundle.Control NO_FALLBACK =
      ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

  private Messages() {}

  /** The message for a finding, with {@code {ruta}}, {@code {esperado}} and {@code {encontrado}} filled in. */
  public static String message(Finding finding, Language language) {
    String template = text(finding.code(), "message", language);
    return template
        .replace("{ruta}", orNoValue(finding.path()))
        .replace("{esperado}", orNoValue(finding.expected()))
        .replace("{encontrado}", orNoValue(finding.found()));
  }

  /**
   * The message of a code with its placeholders ({@code {ruta}}, {@code {esperado}}, {@code
   * {encontrado}}) left as they are, to describe the code without a concrete finding.
   */
  public static String template(FindingCode code, Language language) {
    return text(code, "message", language);
  }

  /** Where the rule comes from (Anexo 20 section, XML standard or a limit of this tool). */
  public static String reference(FindingCode code, Language language) {
    return text(code, "reference", language);
  }

  static String text(FindingCode code, String kind, Language language) {
    String key = code.code() + "." + kind;
    try {
      return bundle(language).getString(key);
    } catch (MissingResourceException e) {
      throw new IllegalStateException("Missing " + key + " for " + language, e);
    }
  }

  static ResourceBundle bundle(Language language) {
    return ResourceBundle.getBundle(BUNDLE, language.locale(), NO_FALLBACK);
  }

  /** Placeholders a template may use. */
  static final List<String> PLACEHOLDERS = List.of("{ruta}", "{esperado}", "{encontrado}");

  private static String orNoValue(String value) {
    return value == null || value.isBlank() ? NO_VALUE : value;
  }
}
