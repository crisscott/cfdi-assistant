package dev.crisscott.cfdi.report;

/** How serious a finding is. Only {@link #ERROR} makes a CFDI invalid. */
public enum Severity {
  ERROR("error"),
  WARNING("aviso");

  private final String jsonValue;

  Severity(String jsonValue) {
    this.jsonValue = jsonValue;
  }

  /** The value used in the JSON report. */
  public String jsonValue() {
    return jsonValue;
  }
}
