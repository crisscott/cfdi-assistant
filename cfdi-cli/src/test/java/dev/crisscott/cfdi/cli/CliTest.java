package dev.crisscott.cfdi.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import picocli.CommandLine;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Exit codes and output of {@code cfdi validate} (criterion 8 of the spec). */
class CliTest {

  @TempDir Path dir;

  private final StringWriter out = new StringWriter();
  private final StringWriter err = new StringWriter();

  private int run(String... args) {
    // No AI here, whatever the environment has: these tests never reach the network.
    CommandLine commandLine =
        Cli.commandLine(new AiSetup(java.util.Optional::empty, dir.resolve("notice")));
    commandLine.setOut(new PrintWriter(out, true));
    commandLine.setErr(new PrintWriter(err, true));
    return commandLine.execute(args);
  }

  private String file(Fixture fixture) throws IOException {
    Path path = dir.resolve(Path.of(fixture.path()).getFileName());
    Files.write(path, fixture.bytes());
    return path.toString();
  }

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "INGRESO_VALIDO",
        "EGRESO_VALIDO",
        "INGRESO_CON_RETENCION_VALIDO",
        "RECEPTOR_RFC_GENERICO_VALIDO",
        "XSD_002_LEYENDAS_FISCALES",
        "SELLO_004_FUERA_DE_VIGENCIA"
      })
  void aValidCfdiExitsWith0(Fixture fixture) throws IOException {
    assertThat(run("validate", file(fixture))).isEqualTo(Cli.VALID);
    assertThat(err.toString()).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {
        "XML_001_TRUNCADO",
        "XML_003_ENTIDAD_EXTERNA",
        "XSD_001_SIN_RECEPTOR",
        "SELLO_003_SELLO_ALTERADO",
        "TOTAL_004_TOTAL",
        "CAT_001_PPD_FORMA_PAGO"
      })
  void anInvalidCfdiExitsWith1(Fixture fixture) throws IOException {
    assertThat(run("validate", file(fixture))).isEqualTo(Cli.INVALID);
    assertThat(err.toString()).isEmpty();
  }

  @Test
  void aMissingFileExitsWith2() {
    assertThat(run("validate", dir.resolve("no-existe.xml").toString()))
        .isEqualTo(Cli.USAGE_OR_READ_ERROR);
    assertThat(err.toString()).contains("No existe el archivo");
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void aDirectoryExitsWith2() {
    assertThat(run("validate", dir.toString(), "--lang", "en"))
        .isEqualTo(Cli.USAGE_OR_READ_ERROR);
    assertThat(err.toString()).contains("does not exist or is not a file");
  }

  @Test
  void usageErrorsExitWith2() throws IOException {
    String xml = file(Fixture.INGRESO_VALIDO);

    assertThat(run()).isEqualTo(Cli.USAGE_OR_READ_ERROR);
    assertThat(run("validate")).isEqualTo(Cli.USAGE_OR_READ_ERROR);
    assertThat(run("validate", xml, "--format", "yaml")).isEqualTo(Cli.USAGE_OR_READ_ERROR);
    assertThat(run("validate", xml, "--lang", "fr")).isEqualTo(Cli.USAGE_OR_READ_ERROR);
    assertThat(run("check", xml)).isEqualTo(Cli.USAGE_OR_READ_ERROR);
  }

  @Test
  void helpAndVersionExitWith0() {
    assertThat(run("--help")).isZero();
    assertThat(run("validate", "--help")).isZero();
    assertThat(run("--version")).isZero();
    assertThat(out.toString()).contains("cfdi validate").contains("cfdi ");
  }

  @Test
  void textOutputShowsVerdictFindingsAndData() throws IOException {
    run("validate", file(Fixture.TOTAL_004_TOTAL));

    assertThat(out.toString())
        .startsWith("total.xml: INVÁLIDO (1 error, 0 avisos)")
        .contains("[error] TOTAL-004  /cfdi:Comprobante/@Total")
        .contains("El Total (1700.00)")
        .contains("Referencia: Anexo 20")
        .contains("Emisor: EKU9003173C9")
        .contains("Total: 1700.00 MXN");
  }

  @Test
  void textOutputInEnglish() throws IOException {
    run("validate", file(Fixture.XSD_002_LEYENDAS_FISCALES), "--lang", "EN");

    assertThat(out.toString())
        .startsWith("leyendas-fiscales.xml: VALID (0 errors, 1 warning)")
        .contains("[warning] XSD-002")
        .contains("Issuer: EKU9003173C9");
  }

  @Test
  void jsonOutputIsTheReport() throws IOException {
    int exit =
        run("validate", file(Fixture.SELLO_003_SELLO_ALTERADO), "--format", "json", "--lang", "en");

    JsonNode json = JsonMapper.builder().build().readTree(out.toString());
    assertThat(exit).isEqualTo(Cli.INVALID);
    assertThat(json.get("schemaVersion").asString()).isEqualTo("1");
    assertThat(json.get("idioma").asString()).isEqualTo("en");
    assertThat(json.get("valido").asBoolean()).isFalse();
    assertThat(json.get("hallazgos").get(0).get("codigo").asString()).isEqualTo("SELLO-003");
    assertThat(json.get("datos").get("emisor").get("rfc").asString()).isEqualTo("EKU9003173C9");
  }
}
