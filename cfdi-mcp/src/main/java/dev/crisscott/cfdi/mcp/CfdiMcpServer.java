package dev.crisscott.cfdi.mcp;

import dev.crisscott.cfdi.ai.AiExplainer;
import java.util.Optional;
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
 * The {@code cfdi-assistant} MCP server: tools {@code validate_cfdi}, {@code list_cfdi_files},
 * {@code review_month} and {@code explain_code} over stdio. The validation is the deterministic one of {@code cfdi-core}. By default the server adds
 * no AI, so the agent that calls it explains the report itself; started with {@code --ai} and an
 * API key, it adds the explanations of {@code cfdi-ai}.
 */
public final class CfdiMcpServer {

  static final String NAME = "cfdi-assistant";

  static final String INSTRUCTIONS =
      """
      Validates Mexican electronic invoices (CFDI 4.0 XML) offline with the SAT's official \
      schema, stylesheet and rules. Use validate_cfdi with the XML text or a local path; the \
      verdict ("valido") and the findings are deterministic, so report them as they are and \
      explain them to the user. When the person names an invoice, use list_cfdi_files to find it in \
      their invoice folder and validate it with validate_cfdi's name argument; do not copy the XML \
      into the call, because altered text can fail the seal check. When the person asks to review a month, or which \
      invoices are unpaid or lack a payment complement, use review_month. Use explain_code to \
      describe a \
      finding code such as TOTAL-004.\
      """;

  private CfdiMcpServer() {}

  /** Builds and starts the server on the given streams (System.in/out in production). */
  public static McpSyncServer start(InputStream in, OutputStream out) {
    return start(in, out, Optional.empty());
  }

  /**
   * @param explainer the AI layer, or empty to keep the server deterministic (the default)
   */
  public static McpSyncServer start(InputStream in, OutputStream out, Optional<AiExplainer> explainer) {
    return start(in, out, explainer, Optional.empty());
  }

  /**
   * @param folder the person's invoice folder ({@code CFDI_FOLDER}), if any
   */
  static McpSyncServer start(
      InputStream in, OutputStream out, Optional<AiExplainer> explainer, Optional<InvoiceFolder> folder) {
    McpJsonMapper jsonMapper = new JacksonMcpJsonMapper(JsonMapper.builder().build());
    Tools tools = new Tools(jsonMapper, explainer, folder);
    return McpServer.sync(new StdioServerTransportProvider(jsonMapper, in, out))
        .serverInfo(NAME, version())
        .instructions(INSTRUCTIONS)
        .capabilities(McpSchema.ServerCapabilities.builder().tools(false).build())
        .jsonMapper(jsonMapper)
        .tools(tools.validateCfdi(), tools.listCfdiFiles(), tools.reviewMonth(), tools.explainCode())
        .build();
  }

  static String version() {
    String version = CfdiMcpServer.class.getPackage().getImplementationVersion();
    return version == null ? "dev" : version;
  }
}
