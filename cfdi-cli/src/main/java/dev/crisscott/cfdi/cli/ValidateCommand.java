package dev.crisscott.cfdi.cli;

import dev.crisscott.cfdi.CfdiValidator;
import dev.crisscott.cfdi.report.Language;
import dev.crisscott.cfdi.report.Report;
import dev.crisscott.cfdi.report.ReportJson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "validate",
    mixinStandardHelpOptions = true,
    versionProvider = Cli.Version.class,
    description = {
      "Valida un CFDI 4.0. Sale con 0 si es válido, 1 si es inválido y 2 si hay un error de uso o"
          + " de lectura del archivo.",
      "Validates a CFDI 4.0. Exits with 0 if valid, 1 if invalid and 2 on a usage or file read"
          + " error."
    })
final class ValidateCommand implements Callable<Integer> {

  enum Format {
    TEXT,
    JSON
  }

  @Spec private CommandSpec spec;

  @Parameters(paramLabel = "<archivo.xml>", description = "CFDI a validar / CFDI to validate")
  private Path file;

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
  private Format format;

  @Override
  public Integer call() {
    Texts texts = new Texts(language);
    byte[] xml;
    try {
      if (!Files.isRegularFile(file)) {
        spec.commandLine().getErr().println(texts.get("error.notAFile", file));
        return Cli.USAGE_OR_READ_ERROR;
      }
      xml = Files.readAllBytes(file);
    } catch (IOException e) {
      spec.commandLine().getErr().println(texts.get("error.read", file, e.getMessage()));
      return Cli.USAGE_OR_READ_ERROR;
    }

    Report report = new CfdiValidator().validate(xml);
    var out = spec.commandLine().getOut();
    switch (format) {
      case JSON -> out.println(ReportJson.write(report, language));
      case TEXT -> out.print(TextReport.write(file.getFileName().toString(), report, texts));
    }
    out.flush();
    return report.valid() ? Cli.VALID : Cli.INVALID;
  }
}
