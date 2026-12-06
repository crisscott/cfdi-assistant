package dev.crisscott.cfdi.report;

import java.util.Locale;

/** Languages the report can be written in. */
public enum Language {
  ES(Locale.forLanguageTag("es")),
  EN(Locale.ENGLISH);

  private final Locale locale;

  Language(Locale locale) {
    this.locale = locale;
  }

  public Locale locale() {
    return locale;
  }

  /** The ISO 639-1 code, as used in the JSON report and the {@code --lang} option. */
  public String code() {
    return locale.getLanguage();
  }
}
