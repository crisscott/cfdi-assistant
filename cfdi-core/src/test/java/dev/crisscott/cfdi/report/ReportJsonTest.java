package dev.crisscott.cfdi.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReportJsonTest {

  @Test
  void aReportWithoutFindingsIsValid() {
    Report report = new Report(List.of());

    assertThat(report.valid()).isTrue();
    assertThat(ReportJson.write(report, Language.ES))
        .isEqualToIgnoringWhitespace(
            """
            {"schemaVersion":"1","idioma":"es","valido":true,"hallazgos":[]}
            """);
  }

  @Test
  void warningsAloneKeepTheReportValid() {
    Report report =
        new Report(List.of(Finding.of(FindingCode.XSD_002).withValues(null, "nomina12:Nomina")));

    assertThat(report.valid()).isTrue();
  }

  @Test
  void anErrorMakesTheReportInvalid() {
    Report report =
        new Report(
            List.of(
                Finding.of(FindingCode.XSD_002).withValues(null, "nomina12:Nomina"),
                Finding.at(FindingCode.XSD_001, "/cfdi:Comprobante/@Total")));

    assertThat(report.valid()).isFalse();
  }

  @Test
  void writesEveryFieldInTheRequestedLanguageAndOmitsMissingOnes() {
    Report report =
        new Report(
            List.of(
                Finding.at(FindingCode.XSD_001, "/cfdi:Comprobante/@Total")
                    .withValues("xs:decimal", "abc")
                    .withDetail("cvc-datatype-valid.1.2.1"),
                Finding.of(FindingCode.XML_002).withValues("2 MB", null)));

    assertThat(ReportJson.write(report, Language.EN))
        .isEqualToIgnoringWhitespace(
            """
            {
              "schemaVersion": "1",
              "idioma": "en",
              "valido": false,
              "hallazgos": [
                {
                  "codigo": "XSD-001",
                  "severidad": "error",
                  "ruta": "/cfdi:Comprobante/@Total",
                  "mensaje": "The invoice does not match the CFDI 4.0 schema at /cfdi:Comprobante/@Total.",
                  "referencia": "Annex 20, cfdv40.xsd schema",
                  "esperado": "xs:decimal",
                  "encontrado": "abc",
                  "detalle": "cvc-datatype-valid.1.2.1"
                },
                {
                  "codigo": "XML-002",
                  "severidad": "error",
                  "mensaje": "The file exceeds the maximum allowed size (2 MB).",
                  "referencia": "Safety limit of this tool",
                  "esperado": "2 MB"
                }
              ]
            }
            """);
  }

  @Test
  void escapesValuesTakenFromTheCfdi() {
    Report report =
        new Report(List.of(Finding.of(FindingCode.XSD_002).withValues(null, "a\"b\\c</x>")));

    assertThat(ReportJson.toTree(report, Language.ES).get("hallazgos").get(0).get("encontrado").asString())
        .isEqualTo("a\"b\\c</x>");
    assertThat(ReportJson.write(report, Language.ES)).contains("\"encontrado\" : \"a\\\"b\\\\c</x>\"");
  }

  @Test
  void theReportCannotBeChangedAfterCreation() {
    List<Finding> findings = new ArrayList<>(List.of(Finding.of(FindingCode.XML_001)));
    Report report = new Report(findings);
    findings.clear();

    assertThat(report.findings()).hasSize(1);
    assertThatThrownBy(() -> report.findings().add(Finding.of(FindingCode.XML_001)))
        .isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  void aFindingNeedsACode() {
    assertThatThrownBy(() -> Finding.of(null)).isInstanceOf(NullPointerException.class);
  }
}
