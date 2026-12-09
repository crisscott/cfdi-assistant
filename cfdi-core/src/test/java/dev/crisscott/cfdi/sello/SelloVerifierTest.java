package dev.crisscott.cfdi.sello;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.cadena.CadenaOriginal;
import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.fixtures.TestCsd;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.report.Report;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.w3c.dom.Document;

class SelloVerifierTest {

  private final SelloVerifier verifier = new SelloVerifier();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {"INGRESO_VALIDO", "EGRESO_VALIDO", "XSD_002_LEYENDAS_FISCALES"})
  void aCorrectSealHasNoFindings(Fixture fixture) {
    assertThat(verify(fixture.read())).isEmpty();
  }

  @Test
  void reportsACertificadoThatIsNotACertificate() {
    List<Finding> findings = verify(Fixture.SELLO_001_CERTIFICADO_INVALIDO.read());

    assertThat(findings).extracting(Finding::code).containsExactly(FindingCode.SELLO_001);
    assertThat(findings.getFirst().path()).isEqualTo("/cfdi:Comprobante/@Certificado");
  }

  @Test
  void reportsACertificadoThatIsNotBase64() {
    String xml =
        Fixture.INGRESO_VALIDO.read()
            .replaceFirst("Certificado=\"[^\"]+\"", "Certificado=\"esto no es base64!\"");

    assertThat(verify(xml)).extracting(Finding::code).containsExactly(FindingCode.SELLO_001);
  }

  @Test
  void reportsANoCertificadoThatDoesNotMatchTheSerial() {
    List<Finding> findings = verify(Fixture.SELLO_002_NO_CERTIFICADO_DISTINTO.read());

    assertThat(findings)
        .containsExactly(
            Finding.at(FindingCode.SELLO_002, "/cfdi:Comprobante/@NoCertificado")
                .withValues("30001000000500003416", "30001000000500003417"));
  }

  @Test
  void anAlteredSealMakesTheCfdiInvalid() {
    List<Finding> findings = verify(Fixture.SELLO_003_SELLO_ALTERADO.read());

    assertThat(findings).extracting(Finding::code).containsExactly(FindingCode.SELLO_003);
    assertThat(findings.getFirst().path()).isEqualTo("/cfdi:Comprobante/@Sello");
    assertThat(new Report(findings).valid()).isFalse();
  }

  @Test
  void dataChangedAfterSigningBreaksTheSeal() {
    assertThat(verify(Fixture.SELLO_003_FOLIO_MODIFICADO.read()))
        .extracting(Finding::code)
        .containsExactly(FindingCode.SELLO_003);
  }

  @Test
  void aSealThatIsNotBase64DoesNotVerify() {
    String xml = Fixture.INGRESO_VALIDO.read().replaceFirst("Sello=\"[^\"]+\"", "Sello=\"@@@\"");

    List<Finding> findings = verify(xml);

    assertThat(findings).extracting(Finding::code).containsExactly(FindingCode.SELLO_003);
    assertThat(findings.getFirst().detail()).contains("base64");
  }

  @Test
  void warnsWhenTheDateIsOutsideTheCertificateValidity() {
    List<Finding> findings = verify(Fixture.SELLO_004_FUERA_DE_VIGENCIA.read());

    assertThat(findings)
        .containsExactly(
            Finding.at(FindingCode.SELLO_004, "/cfdi:Comprobante/@Fecha")
                .withValues("2023-05-18T11:43:51Z/2027-05-18T11:43:51Z", "2027-06-01T10:00:00"));
    assertThat(new Report(findings).valid()).isTrue();
  }

  @Test
  void leavesMissingAttributesToTheSchema() {
    String xml = Fixture.INGRESO_VALIDO.read().replaceFirst("Sello=\"[^\"]+\"", "");

    assertThat(verify(xml)).isEmpty();
  }

  @Test
  void readsTheNoCertificadoFromTheSerialNumber() {
    assertThat(Certificates.noCertificado(TestCsd.EKU9003173C9.certificate()))
        .isEqualTo("30001000000500003416");
  }

  private List<Finding> verify(String xml) {
    ReadResult result = new SecureXmlReader().read(xml.getBytes(StandardCharsets.UTF_8));
    assertThat(result).isInstanceOf(ReadResult.Parsed.class);
    Document document = ((ReadResult.Parsed) result).document();
    return verifier.verify(document.getDocumentElement(), CadenaOriginal.of(document));
  }
}
