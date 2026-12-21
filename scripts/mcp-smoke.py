"""Starts the MCP server jar as a stdio process, as an agent does, and checks the handshake,
tools/list, a validate_cfdi call and a clean exit when stdin closes. Used by CI.

Usage: python3 scripts/mcp-smoke.py <cfdi-mcp-server.jar> <cfdi.xml> <expected-code-or-VALID>
"""
import sys

from mcp_client import Server, check_report

jar, fixture, expected = sys.argv[1:4]
server = Server(["java", "-jar", jar])
print("server:", server.initialize())
assert server.tool_names() == ["explain_code", "validate_cfdi"], server.tool_names()
check_report(server.call("validate_cfdi", {"path": fixture})["structuredContent"], expected)
server.close()
print("ok")
