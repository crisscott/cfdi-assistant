"""Starts the MCP server jar as a stdio process, as an agent does, and checks the handshake,
tools/list, a validate_cfdi call and a clean exit when stdin closes. Used by CI.

Usage: python3 scripts/mcp-smoke.py <cfdi-mcp-server.jar> <cfdi.xml> <expected-code-or-VALID>
"""
import json
import subprocess
import sys

jar, fixture, expected = sys.argv[1:4]
server = subprocess.Popen(
    ["java", "-jar", jar],
    stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)


def send(message):
    server.stdin.write(json.dumps(message) + "\n")
    server.stdin.flush()


def receive(request_id):
    while True:
        line = server.stdout.readline()
        if not line:
            sys.exit("server closed stdout; stderr:\n" + server.stderr.read())
        message = json.loads(line)  # stdout must carry only JSON-RPC
        if message.get("id") == request_id:
            return message


send({"jsonrpc": "2.0", "id": 1, "method": "initialize", "params": {
    "protocolVersion": "2025-06-18", "capabilities": {},
    "clientInfo": {"name": "ci-smoke", "version": "1"}}})
print("server:", receive(1)["result"]["serverInfo"])
send({"jsonrpc": "2.0", "method": "notifications/initialized"})

send({"jsonrpc": "2.0", "id": 2, "method": "tools/list", "params": {}})
tools = sorted(tool["name"] for tool in receive(2)["result"]["tools"])
assert tools == ["explain_code", "validate_cfdi"], tools

send({"jsonrpc": "2.0", "id": 3, "method": "tools/call",
      "params": {"name": "validate_cfdi", "arguments": {"path": fixture}}})
report = receive(3)["result"]["structuredContent"]
codes = [finding["codigo"] for finding in report["hallazgos"]]
print("valido:", report["valido"], "codigos:", codes)
if expected == "VALID":
    assert report["valido"] and not codes, codes
else:
    assert codes == [expected], codes

server.stdin.close()
assert server.wait(timeout=30) == 0, "server did not exit cleanly"
stderr = server.stderr.read().strip()
assert not stderr, "unexpected stderr: " + stderr
print("ok")
