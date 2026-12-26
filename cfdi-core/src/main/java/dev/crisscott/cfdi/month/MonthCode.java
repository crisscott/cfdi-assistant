package dev.crisscott.cfdi.month;

import dev.crisscott.cfdi.report.Severity;
import java.util.Arrays;
import java.util.Optional;

/**
 * Stable catalog of the codes of the month review. They are apart from {@link
 * dev.crisscott.cfdi.report.FindingCode} because they compare several CFDIs and never appear in the
 * report of a single one. A code is never renumbered or reused once released.
 */
public enum MonthCode {
  /** A payment cites an invoice that is not in the folder. */
  MES_001("MES-001", Severity.WARNING),
  /** {@code ImpSaldoAnt} is not the balance the invoice had before the payment. */
  MES_002("MES-002", Severity.ERROR),
  /** An installment number of an invoice is used by more than one payment. */
  MES_003("MES-003", Severity.ERROR),
  /** The payments of an invoice add up to more than its balance. */
  MES_004("MES-004", Severity.ERROR),
  /** {@code MonedaDR} is not the currency of the invoice. */
  MES_005("MES-005", Severity.ERROR);

  private final String code;
  private final Severity severity;

  MonthCode(String code, Severity severity) {
    this.code = code;
    this.severity = severity;
  }

  public String code() {
    return code;
  }

  public Severity severity() {
    return severity;
  }

  /** The code with this text, ignoring case. */
  public static Optional<MonthCode> fromCode(String code) {
    return Arrays.stream(values()).filter(c -> c.code.equalsIgnoreCase(code)).findFirst();
  }
}
