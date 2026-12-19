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
  void validatesThePaymentsComplementAgainstItsSchema() {
    assertThat(validator.validate(parse(Fixture.PAGO_VALIDO))).isEmpty();

    List<Finding> findings = validator.validate(parse(Fixture.XSD_003_PAGO_SIN_FECHA));

    assertThat(findings).hasSize(1);
    Finding finding = findings.getFirst();
    assertThat(finding.code()).isEqualTo(FindingCode.XSD_003);
    assertThat(finding.path())
        .isEqualTo("/cfdi:Comprobante/cfdi:Complemento/pago20:Pagos/pago20:Pago");
    assertThat(finding.found()).isEqualTo("pago20:Pagos");
    assertThat(finding.detail()).contains("FechaPago");
    assertThat(new Report(findings).valid()).isFalse();
  }

  @Test
  void validatesThePayrollComplementAgainstItsSchema() {
    assertThat(validator.validate(parse(Fixture.NOMINA_VALIDO))).isEmpty();

    List<Finding> findings = validator.validate(parse(Fixture.XSD_003_NOMINA_SIN_CURP));

    assertThat(findings).hasSize(1);
    Finding finding = findings.getFirst();
    assertThat(finding.code()).isEqualTo(FindingCode.XSD_003);
    assertThat(finding.path())
        .isEqualTo("/cfdi:Comprobante/cfdi:Complemento/nomina12:Nomina/nomina12:Receptor");
    assertThat(finding.found()).isEqualTo("nomina12:Nomina");
    assertThat(finding.detail()).contains("Curp");
  }

  @Test
  void aPayrollKeyOutsideItsCatalogIsASchemaError() {
    String xml = Fixture.NOMINA_VALIDO.read().replace("TipoNomina=\"O\"", "TipoNomina=\"X\"");

    assertThat(validator.validate(parse(xml)))
        .extracting(Finding::code, Finding::path)
        .contains(
            org.assertj.core.groups.Tuple.tuple(
                FindingCode.XSD_003,
                "/cfdi:Comprobante/cfdi:Complemento/nomina12:Nomina/@TipoNomina"));
  }

  @Test
  void validatesTheComercioExteriorComplementAgainstItsSchema() {
    assertThat(validator.validate(parse(Fixture.COMERCIO_EXTERIOR_VALIDO))).isEmpty();

    List<Finding> findings = validator.validate(parse(Fixture.XSD_003_CCE_SIN_TOTAL_USD));

    assertThat(findings).hasSize(1);
    Finding finding = findings.getFirst();
    assertThat(finding.code()).isEqualTo(FindingCode.XSD_003);
    assertThat(finding.path())
        .isEqualTo("/cfdi:Comprobante/cfdi:Complemento/cce20:ComercioExterior");
    assertThat(finding.found()).isEqualTo("cce20:ComercioExterior");
    assertThat(finding.detail()).contains("TotalUSD");
  }

  @Test
  void aComercioExteriorKeyOutsideItsCatalogIsASchemaError() {
    String xml =
        Fixture.COMERCIO_EXTERIOR_VALIDO.read().replace("Incoterm=\"FOB\"", "Incoterm=\"XYZ\"");

    assertThat(validator.validate(parse(xml)))
        .extracting(Finding::code, Finding::path)
        .contains(
            org.assertj.core.groups.Tuple.tuple(
                FindingCode.XSD_003,
                "/cfdi:Comprobante/cfdi:Complemento/cce20:ComercioExterior/@Incoterm"));
  }

  @Test
  void validatesTheCartaPorteComplementAgainstItsSchema() {
    assertThat(validator.validate(parse(Fixture.CARTA_PORTE_VALIDO))).isEmpty();

    List<Finding> findings = validator.validate(parse(Fixture.XSD_003_CCP_SIN_PESO));

    assertThat(findings).hasSize(1);
    Finding finding = findings.getFirst();
    assertThat(finding.code()).isEqualTo(FindingCode.XSD_003);
    assertThat(finding.path())
        .isEqualTo(
            "/cfdi:Comprobante/cfdi:Complemento/cartaporte31:CartaPorte/cartaporte31:Mercancias");
    assertThat(finding.detail()).contains("PesoBrutoTotal");
  }

  @Test
  void aCartaPorteKeyOutsideItsCatalogIsASchemaError() {
    String xml =
        Fixture.CARTA_PORTE_VALIDO
            .read()
            .replace("ConfigVehicular=\"C2\"", "ConfigVehicular=\"ZZ\"");

    assertThat(validator.validate(parse(xml)))
        .extracting(Finding::code)
        .containsOnly(FindingCode.XSD_003);
  }

  @Test
  void pointsAtTheInvalidAttributeInsideThePaymentsComplement() {
    String xml = Fixture.PAGO_VALIDO.read().replace("Monto=\"1160.00\"", "Monto=\"mil\"");

    List<Finding> findings = validator.validate(parse(xml));

    assertThat(findings).isNotEmpty().allMatch(f -> f.code() == FindingCode.XSD_003);
    assertThat(findings)
        .extracting(Finding::path)
        .contains("/cfdi:Comprobante/cfdi:Complemento/pago20:Pagos/pago20:Pago/@Monto");
  }

  @Test
  void anUnknownElementInsideThePaymentsComplementIsAnError() {
    String xml =
        Fixture.PAGO_VALIDO.read()
            .replace("<pago20:Totales", "<pago20:Extra/><pago20:Totales");

    assertThat(validator.validate(parse(xml)))
        .extracting(Finding::code)
        .contains(FindingCode.XSD_003)
        .doesNotContain(FindingCode.XSD_001, FindingCode.XSD_002);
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
