package dev.crisscott.cfdi.report;

import dev.crisscott.cfdi.extract.CfdiData;
import java.util.List;

/**
 * Result of validating one CFDI. Produced only by the deterministic validation; the AI layer may
 * add explanations next to it but never changes it.
 *
 * @param findings every problem found, in the order the validation steps produced them
 * @param data key data of the CFDI, or {@code null} when the XML could not be read as a CFDI 4.0
 */
public record Report(List<Finding> findings, CfdiData data) {

  public Report {
    findings = List.copyOf(findings);
  }

  /** A report without extracted data. */
  public Report(List<Finding> findings) {
    this(findings, null);
  }

  /** {@code true} if no finding has severity {@link Severity#ERROR}. */
  public boolean valid() {
    return findings.stream().noneMatch(f -> f.severity() == Severity.ERROR);
  }
}
