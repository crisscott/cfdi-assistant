package dev.crisscott.cfdi.mcp;

import io.modelcontextprotocol.server.McpSyncServer;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.CountDownLatch;

/**
 * Starts the MCP server on stdin/stdout. Stdout carries only JSON-RPC messages; anything else
 * (logs, warnings) goes to stderr. The process ends when the client closes stdin, as the MCP stdio
 * transport expects.
 */
public final class Main {

  private Main() {}

  public static void main(String[] args) throws InterruptedException {
    // The SDK logs through SLF4J and the jar ships no provider: keep its startup notice quiet.
    System.setProperty("slf4j.internal.verbosity", "ERROR");
    CountDownLatch endOfInput = new CountDownLatch(1);
    McpSyncServer server = CfdiMcpServer.start(new EndAware(System.in, endOfInput), System.out);
    endOfInput.await();
    server.close();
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
