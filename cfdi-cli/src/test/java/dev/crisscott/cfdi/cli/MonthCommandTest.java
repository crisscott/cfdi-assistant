package dev.crisscott.cfdi.cli;

import static dev.crisscott.cfdi.fixtures.MonthCfdis.TAXPAYER;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.payment;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.uuid;
import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.MonthCfdis;
import dev.crisscott.cfdi.fixtures.MonthCfdis.Docto;
import dev.crisscott.cfdi.report.Language;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;
import picocli.CommandLine;
import tools.jackson.databind.json.JsonMapper;

/** Exit codes and output of {@code cfdi month}. */
class MonthCommandTest {

  @TempDir Path dir;

  private final StringWriter out = new StringWriter();
  private final StringWriter err = new StringWriter();

  private int run(String... args) {
    CommandLine commandLine =
        Cli.commandLine(
            new AiSetup(
                () -> {
                  throw new AssertionError("the month review must not use the AI");
                },
                dir.resolve("notice")));
    commandLine.setOut(new PrintWriter(out, true));
    commandLine.setErr(new PrintWriter(err, true));
    return commandLine.execute(args);
  }

  private void write(String name, Document document) throws IOException {
    Files.write(dir.resolve(name), MonthCfdis.bytes(document));
  }

  private void writeExample() throws IOException {
    int i = 0;
    for (Document document : MonthCfdis.example()) {
      write(++i + ".xml", document);
    }
  }

  @Test
  void pendingInvoicesAreNotAnError() throws IOException {
    writeExample();

    assertThat(run("month", dir.toString(), "--month", "2026-11", "--rfc", TAXPAYER)).isZero();

    assertThat(err.toString()).isEmpty();
    assertThat(out.toString())
        .contains(
            "Revisión de 2026-11 para " + TAXPAYER,
            "5 archivos: 5 revisados, 0 copias, 0 no revisados",
            "Emitidas: 2 facturas PPD, 1 pagada, 1 con saldo",
            "Total 1160.00, saldo 660.00 MXN",
            "Parcialidad 1, pagada el 2026-11-20: 500.00 (complemento " + uuid(2) + ")",
            "Recibidas: 1 factura PPD, 0 pagadas, 1 con saldo",
            "Sin complemento de pago en la carpeta",
            "Todos los complementos cuadran",
            "No se consultó al SAT");
  }

  @Test
  void aComplementThatDoesNotMatchExitsWith1() throws IOException {
    writeExample();
    write("6.xml", payment(6, "2026-11-25", Docto.of(uuid(1), 2, "700.00", "10.00", "690.00")));

    assertThat(run("month", dir.toString(), "--month", "2026-11", "--rfc", TAXPAYER, "--lang", "en"))
        .isEqualTo(Cli.INVALID);
    assertThat(out.toString())
        .contains("1 finding", "[error] MES-002", "Payments complement 2.0, ImpSaldoAnt attribute");
  }

  @Test
  void countsAreWrittenWithoutSeparators() {
    // Spanish writes 1.000 in Spain and 1,000 in Mexico; plain digits are clear everywhere.
    for (Language language : Language.values()) {
      Texts texts = new Texts(language);
      assertThat(texts.get("month.files", 1000, 1000, 0, 0)).startsWith("1000 ");
      assertThat(texts.get("month.group", 1000, 0, 1000)).startsWith("1000 ").contains(", 1000 ");
      assertThat(texts.get("month.findings", 1000)).startsWith("1000 ");
    }
  }

  @Test
  void jsonIsTheOnlyOutput() throws IOException {
    writeExample();

    run("month", dir.toString(), "--month", "2026-11", "--rfc", TAXPAYER, "--format", "json");

    assertThat(JsonMapper.builder().build().readTree(out.toString()).get("truncado").asBoolean())
        .isFalse();
  }

  @Test
  void whatCannotBeReviewedExitsWith2() throws IOException {
    assertThat(run("month", dir.resolve("nada").toString(), "--month", "2026-11")).isEqualTo(2);
    assertThat(err.toString()).contains("No existe la carpeta");
    assertThat(run("month", dir.toString(), "--month", "2026-11")).isEqualTo(2);
    assertThat(err.toString()).contains("La carpeta no tiene archivos .xml");
    writeExample();
    assertThat(run("month", dir.toString(), "--month", "2026-11")).isEqualTo(2);
    assertThat(err.toString()).contains("Indica el RFC");
    assertThat(run("month", dir.toString(), "--month", "noviembre")).isEqualTo(2);
    assertThat(err.toString()).contains("usa AAAA-MM");
    assertThat(run("month", dir.toString())).isEqualTo(2);
    assertThat(out.toString()).isEmpty();
  }
}
