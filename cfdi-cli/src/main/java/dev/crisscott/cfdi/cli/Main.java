package dev.crisscott.cfdi.cli;

/** Entry point of the executable jar. */
public final class Main {

  private Main() {}

  public static void main(String[] args) {
    // The Anthropic SDK brings SLF4J without a provider: keep its notice out of the user's stderr.
    System.setProperty("slf4j.internal.verbosity", "ERROR");
    System.exit(Cli.commandLine().execute(args));
  }
}
