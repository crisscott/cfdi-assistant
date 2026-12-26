package dev.crisscott.cfdi.cli;

import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

@Command(
    name = "cfdi",
    mixinStandardHelpOptions = true,
    versionProvider = Cli.Version.class,
    description = "Valida CFDI 4.0 y explica los errores. / Validates CFDI 4.0 and explains the errors.",
    subcommands = {ValidateCommand.class, MonthCommand.class})
final class CfdiCommand implements Callable<Integer> {

  @Spec private CommandSpec spec;

  /** Without a subcommand there is nothing to do: show the usage as a usage error. */
  @Override
  public Integer call() {
    spec.commandLine().usage(spec.commandLine().getErr());
    return Cli.USAGE_OR_READ_ERROR;
  }
}
