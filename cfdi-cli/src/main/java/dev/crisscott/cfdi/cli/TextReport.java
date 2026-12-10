package dev.crisscott.cfdi.cli;

import dev.crisscott.cfdi.extract.CfdiData;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.Messages;
import dev.crisscott.cfdi.report.Report;
import dev.crisscott.cfdi.report.Severity;

/** The report as plain text for a terminal: verdict, findings, then a short summary of the data. */
final class TextReport {

  private TextReport() {}

  static String write(String fileName, Report report, Texts texts) {
    StringBuilder text = new StringBuilder();
    long errors = report.findings().stream().filter(f -> f.severity() == Severity.ERROR).count();
    long warnings = report.findings().size() - errors;

    text.append(fileName)
        .append(": ")
        .append(texts.get(report.valid() ? "verdict.valid" : "verdict.invalid"))
        .append(" (")
        .append(texts.get("count", errors, warnings))
        .append(")\n");

    for (Finding finding : report.findings()) {
      text.append('\n')
          .append("  [")
          .append(texts.get("severity." + finding.severity().jsonValue()))
          .append("] ")
          .append(finding.code().code());
      if (finding.path() != null) {
        text.append("  ").append(finding.path());
      }
      text.append('\n')
          .append("    ")
          .append(Messages.message(finding, texts.language()))
          .append('\n')
          .append("    ")
          .append(texts.get("reference"))
          .append(": ")
          .append(Messages.reference(finding.code(), texts.language()))
          .append('\n');
      if (finding.detail() != null) {
        text.append("    ").append(texts.get("detail")).append(": ").append(finding.detail()).append('\n');
      }
    }

    CfdiData data = report.data();
    if (data != null) {
      text.append('\n');
      if (data.emisor() != null) {
        line(text, texts.get("data.emisor"), data.emisor().rfc(), data.emisor().nombre());
      }
      if (data.receptor() != null) {
        line(text, texts.get("data.receptor"), data.receptor().rfc(), data.receptor().nombre());
      }
      if (data.totales() != null && data.totales().total() != null) {
        line(text, texts.get("data.total"), data.totales().total(), data.moneda());
      }
      line(text, texts.get("data.conceptos"), String.valueOf(data.conceptos().size()), null);
      if (data.timbre() != null && data.timbre().uuid() != null) {
        line(text, "UUID", data.timbre().uuid(), null);
      }
    }
    return text.toString();
  }

  private static void line(StringBuilder text, String label, String value, String extra) {
    text.append("  ").append(label).append(": ").append(value == null ? "—" : value);
    if (extra != null) {
      text.append(' ').append(extra);
    }
    text.append('\n');
  }
}
