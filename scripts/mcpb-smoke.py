"""Unpacks a .mcpb, starts its server exactly as the manifest says (the bundled runtime, not the
system Java) and checks a validate_cfdi call, with the API key empty and left unfilled, and the
invoice folder. Used by CI and by hand before publishing.

With --online it also starts the server with an invalid API key and expects the Claude API to
answer HTTP 401: that proves the TLS call works on the trimmed runtime (needs internet).

Usage: python3 scripts/mcpb-smoke.py <package.mcpb> <cfdi.xml> <expected-code-or-VALID> [--online]
"""
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile

from mcp_client import Server, check_folder, check_report

package, fixture, expected = sys.argv[1:4]
online = "--online" in sys.argv[4:]
AI_FIELDS = {"explicaciones", "resumen", "avisoIa"}


def start(root, config, user_config):
    """Starts the server as the manifest says, filling ${__dirname} and ${user_config.*}."""
    def fill(text):
        text = text.replace("${__dirname}", root)
        return re.sub(r"\$\{user_config\.(\w+)\}", lambda m: user_config.get(m.group(1), ""), text)
    # The manifest's variables go over the inherited environment: Windows needs SYSTEMROOT and the
    # like for Java to start, and the manifest always sets the two variables this server reads.
    # JVM option variables are dropped: they make Java print a notice to stderr.
    inherited = {k: v for k, v in os.environ.items() if k not in ("JAVA_TOOL_OPTIONS", "JDK_JAVA_OPTIONS")}
    env = {**inherited, **{key: fill(value) for key, value in config.get("env", {}).items()}}
    return Server([fill(config["command"]), *map(fill, config["args"])], env=env)


with tempfile.TemporaryDirectory() as root, tempfile.TemporaryDirectory() as folder:
    if sys.platform == "win32":
        zipfile.ZipFile(package).extractall(root)  # no executable bit to keep on Windows
    else:
        # unzip, not zipfile: it keeps the executable bit of the bundled runtime.
        subprocess.run(["unzip", "-q", package, "-d", root], check=True)
    manifest = json.load(open(root + "/manifest.json"))
    config = manifest["server"]["mcp_config"]
    declared = sorted(tool["name"] for tool in manifest["tools"])
    keys = ["", "${user_config.api_key}"]  # empty, and a host that does not substitute
    for api_key in keys + (["sk-ant-invalid-smoke-key"] if online else []):
        server = start(root, config, {"api_key": api_key})
        print("manifest", manifest["version"], "api_key", repr(api_key), server.initialize())
        assert server.tool_names() == declared, (server.tool_names(), declared)
        report = server.call("validate_cfdi", {"path": fixture})["structuredContent"]
        check_report(report, expected)
        if api_key in keys:
            assert not AI_FIELDS & report.keys(), "AI ran without a key"
        else:
            notice = report.get("avisoIa", "")
            assert "HTTP 401" in notice, "expected the API to reject the key, got: " + repr(notice)
        # Without a configured folder (empty or unfilled) the folder tools explain how to set it.
        assert server.call("list_cfdi_files", {}).get("isError"), "no folder should be an error"
        server.close()

    shutil.copy(fixture, folder)
    server = start(root, config, {"cfdi_folder": folder})
    server.initialize()
    check_folder(server, os.path.basename(fixture), expected)
    server.close()
print("ok")
