package dev.crisscott.cfdi.xml;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.report.Report;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.w3c.dom.Document;

class SchemaValidatorTest {

  private final SchemaValidator validator = new SchemaValidator();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {"INGRESO_VALIDO", "EGRESO_VALIDO"})
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(validator.validate(parse(fixture))).isEmpty();
  }

  @Test
  void pointsAtTheAttributeWithAnInvalidValue() {
    List<Finding> findings = validator.validate(parse(Fixture.XSD_001_TOTAL_NO_NUMERICO));

    assertThat(findings).isNotEmpty().allMatch(f -> f.code() == FindingCode.XSD_001);
    assertThat(findings).extracting(Finding::path).contains("/cfdi:Comprobante/@Total");
    assertThat(findings.getFirst().detail()).contains("mil seiscientos");
    assertThat(new Report(findings).valid()).isFalse();
  }

  @Test
  void pointsAtTheParentOfAMissingNode() {
    List<Finding> findings = validator.validate(parse(Fixture.XSD_001_SIN_RECEPTOR));

    assertThat(findings).hasSize(1);
    assertThat(findings.getFirst().code()).isEqualTo(FindingCode.XSD_001);
    assertThat(findings.getFirst().detail()).contains("Receptor");
  }

  @Test
  void reportsComplementsAsWarningsInsteadOfSchemaErrors() {
    List<Finding> findings = validator.validate(parse(Fixture.XSD_002_LEYENDAS_FISCALES));

    assertThat(findings)
        .containsExactly(
            Finding.at(
                    FindingCode.XSD_002,
                    "/cfdi:Comprobante/cfdi:Complemento/leyendasFisc:LeyendasFiscales")
                .withValues(null, "leyendasFisc:LeyendasFiscales"));
    assertThat(new Report(findings).valid()).isTrue();
  }

  @Test
  void stillReportsAnEmptyAddenda() {
    String xml =
        Fixture.INGRESO_VALIDO.read()
            .replace("</cfdi:Comprobante>", "<cfdi:Addenda/></cfdi:Comprobante>");

    List<Finding> findings = validator.validate(parse(xml));

    assertThat(findings).extracting(Finding::code).containsExactly(FindingCode.XSD_001);
    assertThat(findings.getFirst().path()).isEqualTo("/cfdi:Comprobante/cfdi:Addenda");
  }

  @Test
  void ignoresUnknownContentInsideAnAddenda() {
    String xml =
        Fixture.INGRESO_VALIDO.read()
            .replace(
                "</cfdi:Comprobante>",
                "<cfdi:Addenda><proveedor xmlns=\"urn:ejemplo\"><pedido>1</pedido></proveedor>"
                    + "</cfdi:Addenda></cfdi:Comprobante>");

    assertThat(validator.validate(parse(xml))).isEmpty();
  }

  @Test
  void rejectsAnotherRootElement() {
    List<Finding> findings = validator.validate(parse("<factura xmlns=\"urn:otra\"/>"));

    assertThat(findings).extracting(Finding::code).containsExactly(FindingCode.XSD_001);
  }

  @Test
  void stopsAfterTheMaximumNumberOfSchemaErrors() {
    StringBuilder conceptos = new StringBuilder();
    for (int i = 0; i < SchemaValidator.MAX_SCHEMA_FINDINGS + 20; i++) {
      conceptos.append("<cfdi:Concepto Cantidad=\"x\"/>");
    }
    String xml =
        Fixture.INGRESO_VALIDO.read()
            .replaceFirst("(?s)<cfdi:Conceptos>.*</cfdi:Conceptos>",
                "<cfdi:Conceptos>" + conceptos + "</cfdi:Conceptos>");

    assertThat(validator.validate(parse(xml))).hasSize(SchemaValidator.MAX_SCHEMA_FINDINGS);
  }

  private static Document parse(Fixture fixture) {
    return parse(fixture.read());
  }

  private static Document parse(String xml) {
    ReadResult result = new SecureXmlReader().read(xml.getBytes(StandardCharsets.UTF_8));
    assertThat(result).isInstanceOf(ReadResult.Parsed.class);
    return ((ReadResult.Parsed) result).document();
  }
}
