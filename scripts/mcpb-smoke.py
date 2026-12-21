"""Unpacks a .mcpb, starts its server exactly as the manifest says (the bundled runtime, not the
system Java) and checks a validate_cfdi call, with the API key empty and left unfilled.
Used by CI and by hand before publishing.

With --online it also starts the server with an invalid API key and expects the Claude API to
answer HTTP 401: that proves the TLS call works on the trimmed runtime (needs internet).

Usage: python3 scripts/mcpb-smoke.py <package.mcpb> <cfdi.xml> <expected-code-or-VALID> [--online]
"""
import json
import re
import subprocess
import sys
import tempfile

from mcp_client import Server, check_report

package, fixture, expected = sys.argv[1:4]
online = "--online" in sys.argv[4:]
with tempfile.TemporaryDirectory() as root:
    # unzip, not zipfile: it keeps the executable bit of the bundled runtime.
    subprocess.run(["unzip", "-q", package, "-d", root], check=True)
    manifest = json.load(open(root + "/manifest.json"))
    config = manifest["server"]["mcp_config"]
    keys = ["", "${user_config.api_key}"]  # empty, and a host that does not substitute
    for api_key in keys + (["sk-ant-invalid-smoke-key"] if online else []):
        def fill(text):
            text = text.replace("${__dirname}", root)
            return re.sub(r"\$\{user_config\.(\w+)\}",
                          lambda m: api_key if m.group(1) == "api_key" else "", text)
        env = {key: fill(value) for key, value in config.get("env", {}).items()}
        server = Server([fill(config["command"]), *map(fill, config["args"])], env=env)
        print("manifest", manifest["version"], "api_key", repr(api_key), server.initialize())
        declared = sorted(tool["name"] for tool in manifest["tools"])
        assert server.tool_names() == declared, (server.tool_names(), declared)
        report = server.call("validate_cfdi", {"path": fixture})["structuredContent"]
        check_report(report, expected)
        if api_key in keys:
            assert not {"explicaciones", "resumen", "avisoIa"} & report.keys(), "AI ran without a key"
        else:
            notice = report.get("avisoIa", "")
            assert "HTTP 401" in notice, "expected the API to reject the key, got: " + repr(notice)
        server.close()
print("ok")
