package dev.crisscott.cfdi.report;

import java.util.List;

/**
 * Result of validating one CFDI. Produced only by the deterministic validation; the AI layer may
 * add explanations next to it but never changes it.
 *
 * @param findings every problem found, in the order the validation steps produced them
 */
public record Report(List<Finding> findings) {

  public Report {
    findings = List.copyOf(findings);
  }

  /** {@code true} if no finding has severity {@link Severity#ERROR}. */
  public boolean valid() {
    return findings.stream().noneMatch(f -> f.severity() == Severity.ERROR);
  }
}
