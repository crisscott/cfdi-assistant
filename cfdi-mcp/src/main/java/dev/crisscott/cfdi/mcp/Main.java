package dev.crisscott.cfdi.mcp;

import dev.crisscott.cfdi.ai.AiExplainer;
import java.util.Optional;
import io.modelcontextprotocol.server.McpSyncServer;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.CountDownLatch;

/**
 * Starts the MCP server on stdin/stdout. Stdout carries only JSON-RPC messages; anything else
 * (logs, warnings) goes to stderr. The process ends when the client closes stdin, as the MCP stdio
 * transport expects.
 *
 * <p>Arguments: none, or {@code --ai} to add Claude explanations when {@code ANTHROPIC_API_KEY} is
 * set. The AI is off by default: the calling agent can already explain the deterministic report.
 */
public final class Main {

  private Main() {}

  public static void main(String[] args) throws InterruptedException {
    // The SDK logs through SLF4J and the jar ships no provider: keep its startup notice quiet.
    System.setProperty("slf4j.internal.verbosity", "ERROR");
    Optional<AiExplainer> explainer = Optional.empty();
    for (String arg : args) {
      if (!arg.equals("--ai")) {
        System.err.println("Unknown argument " + arg + ". Usage: cfdi-mcp-server [--ai]");
        System.exit(2);
      }
      explainer = AiExplainer.fromEnvironment();
      if (explainer.isEmpty()) {
        System.err.println("--ai needs ANTHROPIC_API_KEY; starting without AI.");
      }
    }
    if (InvoiceFolder.isSetButInvalid(System.getenv())) {
      System.err.println(InvoiceFolder.VARIABLE + " is not a valid path; starting without an invoice folder.");
    }
    CountDownLatch endOfInput = new CountDownLatch(1);
    McpSyncServer server =
        CfdiMcpServer.start(
            new EndAware(System.in, endOfInput),
            System.out,
            explainer,
            InvoiceFolder.fromEnvironment(System.getenv()));
    endOfInput.await();
    server.close();
    explainer.ifPresent(AiExplainer::close);
    System.exit(0);
  }

  /** Releases the latch once the client closes its end of stdin. */
  private static final class EndAware extends FilterInputStream {

    private final CountDownLatch endOfInput;

    EndAware(InputStream in, CountDownLatch endOfInput) {
      super(in);
      this.endOfInput = endOfInput;
    }

    @Override
    public int read() throws IOException {
      return ended(super.read());
    }

    @Override
    public int read(byte[] buffer, int offset, int length) throws IOException {
      return ended(super.read(buffer, offset, length));
    }

    private int ended(int result) {
      if (result == -1) {
        endOfInput.countDown();
      }
      return result;
    }
  }
}
