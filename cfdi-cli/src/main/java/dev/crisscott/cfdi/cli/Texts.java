package dev.crisscott.cfdi.cli;

import dev.crisscott.cfdi.report.Language;
import java.text.MessageFormat;
import java.util.ResourceBundle;

/** Fixed texts of the CLI in the requested language ({@code cli_es} / {@code cli_en}). */
final class Texts {

  private final Language language;
  private final ResourceBundle bundle;

  Texts(Language language) {
    this.language = language;
    this.bundle =
        ResourceBundle.getBundle(
            "dev.crisscott.cfdi.cli.cli",
            language.locale(),
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
  }

  Language language() {
    return language;
  }

  String get(String key, Object... arguments) {
    String pattern = bundle.getString(key);
    return arguments.length == 0 ? pattern : new MessageFormat(pattern, language.locale()).format(arguments);
  }
}
