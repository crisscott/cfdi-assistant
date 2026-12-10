package dev.crisscott.cfdi.cli;

/** Entry point of the executable jar. */
public final class Main {

  private Main() {}

  public static void main(String[] args) {
    System.exit(Cli.commandLine().execute(args));
  }
}
