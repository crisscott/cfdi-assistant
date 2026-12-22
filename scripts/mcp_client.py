"""Minimal MCP stdio client for the smoke scripts: starts a server process, talks JSON-RPC over
stdin/stdout and checks that it exits cleanly. Standard library only."""
import json
import subprocess
import sys

# Printed by the server when started with --ai but without an API key (expected, not an error).
AI_NOTICE = "--ai needs ANTHROPIC_API_KEY; starting without AI."


class Server:
    def __init__(self, command, env=None):
        self.process = subprocess.Popen(
            command, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.PIPE,
            text=True, encoding="utf-8", env=env)
        self.next_id = 0

    def _send(self, message):
        self.process.stdin.write(json.dumps(message) + "\n")
        self.process.stdin.flush()

    def request(self, method, params=None):
        self.next_id += 1
        self._send({"jsonrpc": "2.0", "id": self.next_id, "method": method, "params": params or {}})
        while True:
            line = self.process.stdout.readline()
            if not line:
                sys.exit("server closed stdout; stderr:\n" + self.process.stderr.read())
            message = json.loads(line)  # stdout must carry only JSON-RPC
            if message.get("id") == self.next_id:
                return message

    def initialize(self):
        info = self.request("initialize", {
            "protocolVersion": "2025-06-18", "capabilities": {},
            "clientInfo": {"name": "ci-smoke", "version": "1"}})["result"]["serverInfo"]
        self._send({"jsonrpc": "2.0", "method": "notifications/initialized"})
        return info

    def tool_names(self):
        return sorted(tool["name"] for tool in self.request("tools/list")["result"]["tools"])

    def call(self, name, arguments):
        return self.request("tools/call", {"name": name, "arguments": arguments})["result"]

    def close(self):
        """Closes stdin, expects exit code 0 and returns stderr without the expected AI notice."""
        self.process.stdin.close()
        assert self.process.wait(timeout=30) == 0, "server did not exit cleanly"
        lines = [line for line in self.process.stderr.read().splitlines()
                 if line.strip() and line.strip() != AI_NOTICE]
        assert not lines, "unexpected stderr: " + "\n".join(lines)


def check_report(report, expected):
    """expected is VALID or the single finding code the report must contain."""
    codes = [finding["codigo"] for finding in report["hallazgos"]]
    print("valido:", report["valido"], "codigos:", codes)
    if expected == "VALID":
        assert report["valido"] and not codes, codes
    else:
        assert codes == [expected], codes


def check_folder(server, name, expected):
    """The server was started with CFDI_FOLDER pointing at a folder that holds only `name`."""
    listing = server.call("list_cfdi_files", {})
    assert not listing.get("isError"), listing
    files = [file["name"] for file in listing["structuredContent"]["archivos"]]
    assert files == [name], files
    check_report(server.call("validate_cfdi", {"name": name})["structuredContent"], expected)
    assert server.call("validate_cfdi", {"name": "../" + name}).get("isError"), "path traversal accepted"
