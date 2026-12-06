package dev.crisscott.cfdi.report;

import java.util.Objects;

/**
 * One problem found in a CFDI.
 *
 * @param code what was found; also fixes the severity
 * @param path XPath of the affected node or attribute, or {@code null} if it applies to the whole
 *     document
 * @param expected the value the rule expected, or {@code null}
 * @param found the value present in the CFDI, or {@code null}
 * @param detail technical detail from the validator (for example the XSD error), or {@code null}
 */
public record Finding(FindingCode code, String path, String expected, String found, String detail) {

  public Finding {
    Objects.requireNonNull(code, "code");
  }

  public static Finding of(FindingCode code) {
    return new Finding(code, null, null, null, null);
  }

  public static Finding at(FindingCode code, String path) {
    return new Finding(code, path, null, null, null);
  }

  public Finding withValues(String expected, String found) {
    return new Finding(code, path, expected, found, detail);
  }

  public Finding withDetail(String detail) {
    return new Finding(code, path, expected, found, detail);
  }

  public Severity severity() {
    return code.severity();
  }
}
