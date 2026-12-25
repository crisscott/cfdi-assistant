package dev.crisscott.cfdi.cli;

import dev.crisscott.cfdi.month.MonthMessages;
import dev.crisscott.cfdi.month.MonthReview;
import dev.crisscott.cfdi.month.MonthReviewException;
import dev.crisscott.cfdi.month.MonthReviewJson;
import dev.crisscott.cfdi.month.MonthReviewer;
import dev.crisscott.cfdi.report.Language;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "month",
    mixinStandardHelpOptions = true,
    versionProvider = Cli.Version.class,
    description = {
      "Revisa las facturas PPD de una carpeta contra sus complementos de pago, al cierre de un mes."
          + " Sale con 0 si todo cuadra, 1 si hay errores y 2 si no se pudo revisar. Una factura con"
          + " saldo no es un error.",
      "Checks the PPD invoices of a folder against their payment complements, at the end of a month."
          + " Exits with 0 if everything matches, 1 if there are errors and 2 if it could not be"
          + " done. An invoice with a balance is not an error.",
      "",
      "No usa internet ni IA. / It uses neither the internet nor AI."
    })
final class MonthCommand implements Callable<Integer> {

  @Spec private CommandSpec spec;

  @Parameters(
      paramLabel = "<carpeta>",
      description = "Carpeta con los XML, sin subcarpetas / Folder with the XML files, no subfolders")
  private Path folder;

  @Option(
      names = "--month",
      required = true,
      paramLabel = "AAAA-MM",
      description = "Mes a revisar, por ejemplo 2026-11 / Month to review, such as 2026-11")
  private YearMonth month;

  @Option(
      names = "--rfc",
      paramLabel = "RFC",
      description =
          "RFC del contribuyente; solo hace falta si no se puede deducir / Taxpayer's RFC; only"
              + " needed when it cannot be deduced")
  private String rfc;

  @Option(
      names = "--lang",
      paramLabel = "es|en",
      defaultValue = "es",
      description = "Idioma de los mensajes / Language of the messages (default: ${DEFAULT-VALUE})")
  private Language language;

  @Option(
      names = "--format",
      paramLabel = "text|json",
      defaultValue = "text",
      description = "Formato de salida / Output format (default: ${DEFAULT-VALUE})")
  private ValidateCommand.Format format;

  @Override
  public Integer call() {
    Texts texts = new Texts(language);
    var err = spec.commandLine().getErr();
    if (!Files.isDirectory(folder)) {
      err.println(texts.get("error.notAFolder", folder));
      return Cli.USAGE_OR_READ_ERROR;
    }
    MonthReview review;
    try {
      review = new MonthReviewer().review(folder, month, rfc);
    } catch (IOException e) {
      err.println(texts.get("error.read", folder, e.getMessage()));
      return Cli.USAGE_OR_READ_ERROR;
    } catch (MonthReviewException e) {
      err.println(MonthMessages.error(e, language));
      return Cli.USAGE_OR_READ_ERROR;
    }
    var out = spec.commandLine().getOut();
    switch (format) {
      case JSON -> out.println(MonthReviewJson.write(review, language));
      case TEXT -> out.print(MonthTextReport.write(review, texts));
    }
    out.flush();
    return review.hasErrors() ? Cli.INVALID : Cli.VALID;
  }
}
