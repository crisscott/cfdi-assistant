package dev.crisscott.cfdi.rules;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Element;

class ComercioExteriorRulesTest {

  private static final String CFDI = "http://www.sat.gob.mx/cfd/4";
  private static final String CCE20 = "http://www.sat.gob.mx/ComercioExterior20";
  private static final String ROOT = "/cfdi:Comprobante";
  private static final String CONCEPTO = ROOT + "/cfdi:Conceptos/cfdi:Concepto";
  private static final String CCE = ROOT + "/cfdi:Complemento/cce20:ComercioExterior";

  private final ComercioExteriorRules rules = new ComercioExteriorRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO", "PAGO_VALIDO", "NOMINA_VALIDO", "TRASLADO_VALIDO",
        "COMERCIO_EXTERIOR_VALIDO", "EXT_005_SIN_NUM_REG", "ADUANA_005_COMERCIO_EXTERIOR"
      })
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.CCE_001_PAGO,
            List.of(finding(FindingCode.CCE_001, CCE, "I, E, T", "P"))),
        Arguments.of(Fixture.CCE_002_CUENTA_PREDIAL,
            List.of(finding(FindingCode.CCE_002, CONCEPTO + "[1]/cfdi:CuentaPredial", null,
                "cfdi:CuentaPredial"))),
        Arguments.of(Fixture.CCE_003_RECEPTOR_TRASLADO,
            List.of(finding(FindingCode.CCE_003, ROOT + "/cfdi:Receptor/@Rfc", "EKU9003173C9",
                "URE180429TM6"))),
        Arguments.of(Fixture.CCE_004_OBJETO_IMP_TRASLADO,
            List.of(finding(FindingCode.CCE_004, CONCEPTO + "/@ObjetoImp", "01", "03"))),
        Arguments.of(Fixture.CCE_005_DOS_COMPLEMENTOS,
            List.of(finding(FindingCode.CCE_005, CCE + "[2]", "1", "2"))),
        Arguments.of(Fixture.CCE_006_OTRO_COMPLEMENTO,
            List.of(finding(FindingCode.CCE_006, ROOT + "/cfdi:Complemento/divisas:Divisas",
                null, "divisas:Divisas"))),
        Arguments.of(Fixture.CCE_007_MOTIVO_INGRESO,
            List.of(finding(FindingCode.CCE_007, CCE + "/@MotivoTraslado", null, "02"))),
        Arguments.of(Fixture.CCE_008_SIN_RELACIONADOS,
            List.of(finding(FindingCode.CCE_008, ROOT, "cfdi:CfdiRelacionados", null))),
        Arguments.of(Fixture.CCE_009_SIN_NUM_CERTIFICADO,
            List.of(finding(FindingCode.CCE_009, CCE, "NumCertificadoOrigen", null))),
        Arguments.of(Fixture.CCE_010_EXPORTADOR_CONFIABLE,
            List.of(finding(FindingCode.CCE_010, CCE + "/@NumeroExportadorConfiable", null,
                "MX123456789"))),
        Arguments.of(Fixture.CCE_011_SIN_INCOTERM,
            List.of(finding(FindingCode.CCE_011, CCE, "Incoterm", null))));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFindings(Fixture fixture, List<Finding> expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactlyElementsOf(expected);
  }

  @Test
  void aTrasladoNeedsMotivoTrasladoAndMotivo05NeedsAPropietario() {
    Element comprobante = comprobante(Fixture.CCE_003_RECEPTOR_TRASLADO.read());
    cfdi(comprobante, "Receptor").setAttribute("Rfc", "EKU9003173C9");
    Element cce = cce(comprobante, "ComercioExterior");
    assertThat(rules.check(comprobante)).isEmpty();

    cce.removeAttribute("MotivoTraslado");
    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCE_007, CCE, "MotivoTraslado", null));

    cce.setAttribute("MotivoTraslado", "05");
    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCE_007, CCE, "Propietario", null));

    Element propietario =
        comprobante.getOwnerDocument().createElementNS(CCE20, "cce20:Propietario");
    cce.insertBefore(propietario, cce.getFirstChild());
    assertThat(rules.check(comprobante)).isEmpty();

    cce.setAttribute("MotivoTraslado", "02");
    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCE_007, CCE + "/cce20:Propietario", null, "cce20:Propietario"));
  }

  @Test
  void numCertificadoOrigenOnlyGoesWithCertificadoOrigen1() {
    Element comprobante = comprobante(Fixture.COMERCIO_EXTERIOR_VALIDO.read());
    Element cce = cce(comprobante, "ComercioExterior");
    cce.setAttribute("NumCertificadoOrigen", "CO-1");

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCE_009, CCE + "/@NumCertificadoOrigen", null, "CO-1"));

    cce.setAttribute("CertificadoOrigen", "1");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void aDestinatarioInTheEuropeanUnionAllowsTheTrustedExporterNumber() {
    Element comprobante = comprobante(Fixture.CCE_010_EXPORTADOR_CONFIABLE.read());
    Element cce = cce(comprobante, "ComercioExterior");
    Element destinatario =
        comprobante.getOwnerDocument().createElementNS(CCE20, "cce20:Destinatario");
    Element domicilio = comprobante.getOwnerDocument().createElementNS(CCE20, "cce20:Domicilio");
    domicilio.setAttribute("Pais", "ESP");
    destinatario.appendChild(domicilio);
    cce.insertBefore(destinatario, cce(comprobante, "Mercancias"));

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void theComplementOutsideCfdiComplementoIsReported() {
    Element comprobante = comprobante(Fixture.COMERCIO_EXTERIOR_VALIDO.read());
    Element cce = cce(comprobante, "ComercioExterior");
    Element concepto = cfdi(comprobante, "Concepto");
    Element complementoConcepto =
        comprobante.getOwnerDocument().createElementNS(CFDI, "cfdi:ComplementoConcepto");
    complementoConcepto.appendChild(cce.cloneNode(true));
    concepto.appendChild(complementoConcepto);

    assertThat(rules.check(comprobante))
        .containsExactly(
            finding(FindingCode.CCE_005,
                CONCEPTO + "[1]/cfdi:ComplementoConcepto/cce20:ComercioExterior",
                "cfdi:Complemento", "cfdi:ComplementoConcepto"));
  }

  @Test
  void theAddendaAndTheStampAreLeftAlone() {
    Element comprobante = comprobante(Fixture.COMERCIO_EXTERIOR_VALIDO.read());
    Element cce = cce(comprobante, "ComercioExterior");
    Element addenda = comprobante.getOwnerDocument().createElementNS(CFDI, "cfdi:Addenda");
    addenda.appendChild(cce.cloneNode(true));
    comprobante.appendChild(addenda);
    String tfd = "http://www.sat.gob.mx/TimbreFiscalDigital";
    Element stamp = comprobante.getOwnerDocument().createElementNS(tfd, "tfd:TimbreFiscalDigital");
    cce.getParentNode().appendChild(stamp);

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void comprobantesWithoutTheComplementAreLeftAlone() {
    Element comprobante = comprobante(Fixture.TRASLADO_VALIDO.read());
    cfdi(comprobante, "Concepto").setAttribute("ObjetoImp", "02");

    assertThat(rules.check(comprobante)).isEmpty();
  }

  private static Element cfdi(Element comprobante, String name) {
    return (Element) comprobante.getElementsByTagNameNS(CFDI, name).item(0);
  }

  private static Element cce(Element comprobante, String name) {
    return (Element) comprobante.getElementsByTagNameNS(CCE20, name).item(0);
  }

  private static Finding finding(FindingCode code, String path, String expected, String found) {
    return Finding.at(code, path).withValues(expected, found);
  }

  private static Element comprobante(String xml) {
    ReadResult result = new SecureXmlReader().read(xml.getBytes(StandardCharsets.UTF_8));
    assertThat(result).isInstanceOf(ReadResult.Parsed.class);
    return ((ReadResult.Parsed) result).document().getDocumentElement();
  }
}
