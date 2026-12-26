"""Starts the MCP server jar as a stdio process, as an agent does, and checks the handshake,
tools/list, a validate_cfdi call, the invoice folder (CFDI_FOLDER) and a clean exit when stdin
closes. Used by CI.

Usage: python3 scripts/mcp-smoke.py <cfdi-mcp-server.jar> <cfdi.xml> <expected-code-or-VALID>
"""
import os
import shutil
import sys
import tempfile

from mcp_client import Server, check_folder, check_report

TOOLS = ["explain_code", "list_cfdi_files", "review_month", "validate_cfdi"]

jar, fixture, expected = sys.argv[1:4]
clean_env = {k: v for k, v in os.environ.items() if k != "CFDI_FOLDER"}
server = Server(["java", "-jar", jar], env=clean_env)
print("server:", server.initialize())
assert server.tool_names() == TOOLS, server.tool_names()
check_report(server.call("validate_cfdi", {"path": fixture})["structuredContent"], expected)
assert server.call("list_cfdi_files", {}).get("isError"), "no folder configured should be an error"
server.close()

with tempfile.TemporaryDirectory() as folder:
    shutil.copy(fixture, folder)
    server = Server(["java", "-jar", jar], env={**clean_env, "CFDI_FOLDER": folder})
    server.initialize()
    check_folder(server, os.path.basename(fixture), expected)
    server.close()
print("ok")
