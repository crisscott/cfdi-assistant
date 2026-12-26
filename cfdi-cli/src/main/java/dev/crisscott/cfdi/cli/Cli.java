package dev.crisscott.cfdi.cli;

import dev.crisscott.cfdi.report.Language;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import picocli.CommandLine;

/** Builds the {@code cfdi} command line. Exit codes: 0 valid, 1 invalid, 2 usage or read error. */
public final class Cli {

  public static final int VALID = 0;
  public static final int INVALID = 1;
  public static final int USAGE_OR_READ_ERROR = 2;

  private Cli() {}

  /** The command line with the AI configured from the environment. */
  public static CommandLine commandLine() {
    return commandLine(AiSetup.fromEnvironment());
  }

  static CommandLine commandLine(AiSetup ai) {
    CommandLine.IFactory defaults = CommandLine.defaultFactory();
    CommandLine.IFactory factory =
        new CommandLine.IFactory() {
          @Override
          public <K> K create(Class<K> type) throws Exception {
            return type == ValidateCommand.class ? type.cast(new ValidateCommand(ai)) : defaults.create(type);
          }
        };
    CommandLine commandLine = new CommandLine(new CfdiCommand(), factory);
    commandLine.registerConverter(Language.class, Cli::language);
    commandLine.registerConverter(YearMonth.class, Cli::month);
    commandLine.setCaseInsensitiveEnumValuesAllowed(true);
    // picocli already exits with 2 (ExitCode.USAGE) on invalid input; an unexpected failure while
    // running is reported and mapped to 2 as well, so 1 always means "the CFDI is invalid".
    commandLine.setExecutionExceptionHandler(
        (exception, cmd, parseResult) -> {
          cmd.getErr().println(cmd.getColorScheme().errorText(String.valueOf(exception)));
          return USAGE_OR_READ_ERROR;
        });
    return commandLine;
  }

  static Language language(String value) {
    return switch (value.toLowerCase(Locale.ROOT)) {
      case "es" -> Language.ES;
      case "en" -> Language.EN;
      default -> throw new CommandLine.TypeConversionException("usa es o en / use es or en");
    };
  }

  static YearMonth month(String value) {
    try {
      return YearMonth.parse(value);
    } catch (DateTimeParseException e) {
      throw new CommandLine.TypeConversionException("usa AAAA-MM / use YYYY-MM");
    }
  }

  /** Version of the jar, from its manifest; {@code dev} when running from the classes. */
  static final class Version implements CommandLine.IVersionProvider {
    @Override
    public String[] getVersion() {
      String version = Cli.class.getPackage().getImplementationVersion();
      return new String[] {"cfdi " + (version == null ? "dev" : version)};
    }
  }
}
