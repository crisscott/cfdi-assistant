package dev.crisscott.cfdi.mcp;

import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import java.io.InputStream;
import java.io.OutputStream;
import tools.jackson.databind.json.JsonMapper;

/**
 * The {@code cfdi-assistant} MCP server: tools {@code validate_cfdi} and {@code explain_code} over
 * stdio. The validation is the deterministic one of {@code cfdi-core}; the server adds no AI, so
 * the agent that calls it explains the report itself.
 */
public final class CfdiMcpServer {

  static final String NAME = "cfdi-assistant";

  static final String INSTRUCTIONS =
      """
      Validates Mexican electronic invoices (CFDI 4.0 XML) offline with the SAT's official \
      schema, stylesheet and rules. Use validate_cfdi with the XML text or a local path; the \
      verdict ("valido") and the findings are deterministic, so report them as they are and \
      explain them to the user. Use explain_code to describe a finding code such as TOTAL-004.\
      """;

  private CfdiMcpServer() {}

  /** Builds and starts the server on the given streams (System.in/out in production). */
  public static McpSyncServer start(InputStream in, OutputStream out) {
    McpJsonMapper jsonMapper = new JacksonMcpJsonMapper(JsonMapper.builder().build());
    Tools tools = new Tools(jsonMapper);
    return McpServer.sync(new StdioServerTransportProvider(jsonMapper, in, out))
        .serverInfo(NAME, version())
        .instructions(INSTRUCTIONS)
        .capabilities(McpSchema.ServerCapabilities.builder().tools(false).build())
        .jsonMapper(jsonMapper)
        .tools(tools.validateCfdi(), tools.explainCode())
        .build();
  }

  static String version() {
    String version = CfdiMcpServer.class.getPackage().getImplementationVersion();
    return version == null ? "dev" : version;
  }
}
