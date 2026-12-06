package dev.crisscott.cfdi.report;

/**
 * Stable catalog of finding codes. A code is never renumbered or reused once released.
 *
 * <p>Fixed messages and references live in {@code messages_es.properties} and {@code
 * messages_en.properties}, keyed by {@link #code()}. Each later validation step adds its codes
 * here together with their messages and tests.
 */
public enum FindingCode {
  /** The input is not well-formed XML. */
  XML_001("XML-001", Severity.ERROR),
  /** The input is larger than the configured limit. */
  XML_002("XML-002", Severity.ERROR),
  /** The input declares a DTD or external entities, which are refused. */
  XML_003("XML-003", Severity.ERROR),
  /** The document does not satisfy the CFDI 4.0 schema. */
  XSD_001("XSD-001", Severity.ERROR),
  /** A complement is present but is not validated in this version. */
  XSD_002("XSD-002", Severity.WARNING);

  private final String code;
  private final Severity severity;

  FindingCode(String code, Severity severity) {
    this.code = code;
    this.severity = severity;
  }

  /** The public code, for example {@code XSD-001}. */
  public String code() {
    return code;
  }

  /** The severity every finding with this code has. */
  public Severity severity() {
    return severity;
  }
}
