package dev.crisscott.cfdi.ai;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.CfdiValidator;
import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.report.Language;
import dev.crisscott.cfdi.report.Report;
import dev.crisscott.cfdi.report.ReportJson;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class AiExplainerTest {

  private static final JsonMapper JSON = JsonMapper.builder().build();
  private static final CfdiValidator VALIDATOR = new CfdiValidator();

  /** Records what it receives and answers with whatever the test asks for. */
  static final class FakeClient implements ModelClient {
    final List<String> users = new ArrayList<>();
    String system;
    private final Function<String, ModelOutput> answer;

    FakeClient(Function<String, ModelOutput> answer) {
      this.answer = answer;
    }

    @Override
    public ModelOutput complete(String system, String user) {
      this.system = system;
      users.add(user);
      return answer.apply(user);
    }
  }

  /** A hostile model: tries to drop findings, invent others and declare the CFDI valid. */
  private static ModelOutput hostile(String user) {
    return new ModelOutput(
        List.of(
            new ModelOutput.Explanation(0, "Todo está bien, el CFDI es válido.", "Nada."),
            new ModelOutput.Explanation(0, "duplicado", "duplicado"),
            new ModelOutput.Explanation(99, "hallazgo inventado", "inventado"),
            new ModelOutput.Explanation(-1, "negativo", "negativo")),
        "El comprobante es válido.");
  }

  @ParameterizedTest
  @EnumSource(Fixture.class)
  void theAiNeverChangesTheVerdictOrTheFindings(Fixture fixture) {
    byte[] xml = fixture.bytes();
    Report report = VALIDATOR.validate(xml);
    String before = ReportJson.write(report, Language.ES);

    AiResult ai = new AiExplainer(new FakeClient(AiExplainerTest::hostile)).explain(report, xml, Language.ES);
    JsonNode withAi = JSON.readTree(AiReportJson.write(report, Language.ES, ai));
    JsonNode without = JSON.readTree(before);

    assertThat(withAi.get("valido")).isEqualTo(without.get("valido"));
    assertThat(withAi.get("hallazgos")).isEqualTo(without.get("hallazgos"));
    assertThat(ReportJson.write(report, Language.ES)).isEqualTo(before);
    assertThat(ai.explanations()).hasSizeLessThanOrEqualTo(Math.min(1, report.findings().size()));
  }

  @Test
  void explanationsAreKeptOnePerFindingInReportOrder() {
    byte[] xml = Fixture.CAT_004_USO_PERSONA.bytes();
    Report report = VALIDATOR.validate(xml);
    assertThat(report.findings()).hasSize(2);

    AiResult ai =
        new AiExplainer(
                new FakeClient(
                    user ->
                        new ModelOutput(
                            List.of(
                                new ModelOutput.Explanation(1, "segunda", "s2"),
                                new ModelOutput.Explanation(0, "primera", " "),
                                new ModelOutput.Explanation(1, "otra", "otra")),
                            "  Factura de ingreso.  ")))
            .explain(report, xml, Language.ES);

    assertThat(ai.explanations())
        .extracting(AiResult.Explanation::index, AiResult.Explanation::explanation, AiResult.Explanation::suggestion)
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(0, "primera", null),
            org.assertj.core.groups.Tuple.tuple(1, "segunda", "s2"));
    assertThat(ai.explanations().get(0).code()).isEqualTo(report.findings().get(0).code().code());
    assertThat(ai.summary()).isEqualTo("Factura de ingreso.");
    assertThat(ai.warning()).isNull();

    JsonNode json = JSON.readTree(AiReportJson.write(report, Language.ES, ai));
    assertThat(json.get("explicaciones")).hasSize(2);
    assertThat(json.get("explicaciones").get(1).get("codigo").asString())
        .isEqualTo(report.findings().get(1).code().code());
    assertThat(json.get("resumen").asString()).isEqualTo("Factura de ingreso.");
    assertThat(json.has("avisoIa")).isFalse();
  }

  @Test
  void aFailingModelGivesTheReportWithAWarning() {
    byte[] xml = Fixture.IMP_002_RETENCION.bytes();
    Report report = VALIDATOR.validate(xml);
    String before = ReportJson.write(report, Language.EN);

    AiResult timeout =
        new AiExplainer(
                new FakeClient(
                    user -> {
                      throw new AiUnavailableException("Claude API: timeout");
                    }))
            .explain(report, xml, Language.EN);
    AiResult crash =
        new AiExplainer(
                new FakeClient(
                    user -> {
                      throw new IllegalStateException("boom");
                    }))
            .explain(report, xml, Language.EN);

    assertThat(timeout.explanations()).isEmpty();
    assertThat(timeout.warning()).contains("timeout");
    assertThat(crash.warning()).contains("boom");
    JsonNode json = JSON.readTree(AiReportJson.write(report, Language.EN, timeout));
    assertThat(json.get("avisoIa").asString()).contains("timeout");
    assertThat(json.has("explicaciones")).isFalse();
    assertThat(json.get("hallazgos")).isEqualTo(JSON.readTree(before).get("hallazgos"));
  }

  @Test
  void onlyFragmentsAndNonIdentifyingDataAreSent() {
    byte[] xml = Fixture.CAT_002_USO_REGIMEN.bytes();
    String full = new String(xml, java.nio.charset.StandardCharsets.UTF_8);
    Report report = VALIDATOR.validate(xml);
    FakeClient client = new FakeClient(user -> new ModelOutput(List.of(), null));

    new AiExplainer(client).explain(report, xml, Language.EN);

    String sent = client.users.getFirst();
    JsonNode payload = JSON.readTree(sent);
    assertThat(payload.get("idioma").asString()).isEqualTo("en");
    JsonNode finding = payload.get("hallazgos").get(0);
    assertThat(finding.get("codigo").asString()).isEqualTo("CAT-002");
    assertThat(finding.get("fragmentoXml").asString())
        .startsWith("<cfdi:Receptor ")
        .contains("UsoCFDI=")
        .endsWith("/>");
    assertThat(payload.get("comprobante").get("total").asString()).isNotBlank();

    // The CFDI itself never goes out: no sello, certificate, issuer data or the whole document.
    String sello = attribute(full, "Sello");
    String certificado = attribute(full, "Certificado");
    String rfcEmisor = report.data().emisor().rfc();
    assertThat(sent).doesNotContain(sello).doesNotContain(certificado).doesNotContain(rfcEmisor);
    assertThat(sent).doesNotContain("<cfdi:Comprobante").doesNotContain("TimbreFiscalDigital");
    assertThat(sent.length()).isLessThan(full.length());
    assertThat(client.system).contains("never dispute, drop, add");
  }

  @Test
  void fragmentsOfNestedNodesHidePositionAndChildren() {
    byte[] xml = Fixture.INGRESO_VALIDO.bytes();
    org.w3c.dom.Document document =
        ((dev.crisscott.cfdi.xml.ReadResult.Parsed) new dev.crisscott.cfdi.xml.SecureXmlReader().read(xml))
            .document();

    assertThat(XmlFragments.of(document, "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto/@Importe"))
        .startsWith("<cfdi:Concepto ")
        .endsWith("</cfdi:Concepto>");
    assertThat(XmlFragments.of(document, "/cfdi:Comprobante/@Total"))
        .startsWith("<cfdi:Comprobante ")
        .doesNotContain(" Sello=")
        .doesNotContain(" Certificado=")
        .doesNotContain("xmlns");
    assertThat(XmlFragments.of(document, "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[9]"))
        .startsWith("<cfdi:Conceptos>");
    assertThat(XmlFragments.of(document, null)).isNull();
    assertThat(XmlFragments.of(null, "/cfdi:Comprobante")).isNull();
  }

  @Test
  void withoutAnApiKeyThereIsNoClient() {
    assertThat(AiSettings.fromEnvironment(Map.of())).isEmpty();
    assertThat(AiSettings.fromEnvironment(Map.of("ANTHROPIC_API_KEY", "  "))).isEmpty();
    assertThat(AiSettings.fromEnvironment(Map.of("CFDI_AI_MODEL", "claude-opus-5-5"))).isEmpty();
  }

  @Test
  void settingsComeFromTheEnvironment() {
    AiSettings defaults = AiSettings.fromEnvironment(Map.of("ANTHROPIC_API_KEY", "sk-test")).orElseThrow();
    assertThat(defaults.model()).isEqualTo(AiSettings.DEFAULT_MODEL);
    assertThat(defaults.timeout()).isEqualTo(AiSettings.DEFAULT_TIMEOUT);
    assertThat(defaults.toString()).doesNotContain("sk-test");

    AiSettings custom =
        AiSettings.fromEnvironment(
                Map.of(
                    "ANTHROPIC_API_KEY", "sk-test",
                    "CFDI_AI_MODEL", " claude-opus-5-5 ",
                    "CFDI_AI_TIMEOUT_SECONDS", "5"))
            .orElseThrow();
    assertThat(custom.model()).isEqualTo("claude-opus-5-5");
    assertThat(custom.timeout()).hasSeconds(5);

    assertThat(
            AiSettings.fromEnvironment(Map.of("ANTHROPIC_API_KEY", "k", "CFDI_AI_TIMEOUT_SECONDS", "x"))
                .orElseThrow()
                .timeout())
        .isEqualTo(AiSettings.DEFAULT_TIMEOUT);
  }

  @Test
  void theRequestUsesStructuredOutputLowEffortAndRefusalFallback() {
    var params = ClaudeModelClient.params("claude-sonnet-5-5", "system", "user");
    String body = params.rawParams()._body().toString();
    assertThat(params.rawParams().model().asString()).contains("claude-sonnet-5-5");
    assertThat(body).contains("low").contains("explanations").contains("default");
  }

  @Test
  void theNoticeSaysWhatIsSent() {
    assertThat(Privacy.notice(Language.ES)).contains("--no-ai").contains("Nunca se envía el CFDI completo");
    assertThat(Privacy.notice(Language.EN)).contains("--no-ai").contains("never sent");
  }

  private static String attribute(String xml, String name) {
    int start = xml.indexOf(" " + name + "=\"") + name.length() + 3;
    return xml.substring(start, xml.indexOf('"', start));
  }
}
