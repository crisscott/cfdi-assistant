package dev.crisscott.cfdi.cli;

import dev.crisscott.cfdi.CfdiValidator;
import dev.crisscott.cfdi.ai.AiExplainer;
import dev.crisscott.cfdi.ai.AiReportJson;
import dev.crisscott.cfdi.ai.AiResult;
import dev.crisscott.cfdi.ai.Privacy;
import dev.crisscott.cfdi.report.Language;
import dev.crisscott.cfdi.report.Report;
import dev.crisscott.cfdi.report.ReportJson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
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
          + " error.",
      "",
      "Con ANTHROPIC_API_KEY agrega explicaciones y un resumen con Claude; el veredicto no cambia."
          + " Modelo: CFDI_AI_MODEL. Límite: CFDI_AI_TIMEOUT_SECONDS.",
      "With ANTHROPIC_API_KEY it adds explanations and a summary from Claude; the verdict does not"
          + " change. Model: CFDI_AI_MODEL. Time limit: CFDI_AI_TIMEOUT_SECONDS."
    })
final class ValidateCommand implements Callable<Integer> {

  enum Format {
    TEXT,
    JSON
  }

  private final AiSetup ai;

  ValidateCommand(AiSetup ai) {
    this.ai = ai;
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

  @Option(
      names = "--no-ai",
      description = "No usar la IA aunque haya API key / Do not use the AI even with an API key")
  private boolean noAi;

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
    AiResult explained = noAi ? null : explain(report, xml);
    var out = spec.commandLine().getOut();
    switch (format) {
      case JSON ->
          out.println(
              explained == null
                  ? ReportJson.write(report, language)
                  : AiReportJson.write(report, language, explained));
      case TEXT -> out.print(TextReport.write(file.getFileName().toString(), report, texts, explained));
    }
    out.flush();
    return report.valid() ? Cli.VALID : Cli.INVALID;
  }

  /** The AI part, or {@code null} without an API key. The notice goes to stderr, once. */
  private AiResult explain(Report report, byte[] xml) {
    Optional<AiExplainer> explainer = ai.explainer().get();
    if (explainer.isEmpty()) {
      return null;
    }
    showNoticeOnce();
    try (AiExplainer it = explainer.get()) {
      return it.explain(report, xml, language);
    }
  }

  private void showNoticeOnce() {
    Path marker = ai.noticeShown();
    if (Files.exists(marker)) {
      return;
    }
    var err = spec.commandLine().getErr();
    err.println(Privacy.notice(language));
    err.flush();
    try {
      Files.createDirectories(marker.toAbsolutePath().getParent());
      Files.writeString(marker, Privacy.notice(language) + System.lineSeparator());
    } catch (IOException e) {
      // Without the marker the notice is shown again next time, which is harmless.
    }
  }
}
