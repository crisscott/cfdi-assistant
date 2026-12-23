"""Checks the plugin files are coherent: valid JSON, matching names, variables and VERSION.

With --online it also checks that the release named in plugins/cfdi-assistant/VERSION is published
with a SHA256SUMS that lists the server packages (the macOS and Windows packages; Linux from the
release that first ships it).

Usage: python3 scripts/check-plugins.py [--online]
"""
import json
import os
import re
import sys
import urllib.error
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PLUGIN = os.path.join(ROOT, "plugins", "cfdi-assistant")
problems = []


def problem(text):
    problems.append(text)


def load(path):
    try:
        with open(path, encoding="utf-8") as handle:
            return json.load(handle)
    except (OSError, ValueError) as error:
        problem(f"{os.path.relpath(path, ROOT)}: {error}")
        return {}


manifest = load(os.path.join(PLUGIN, ".claude-plugin", "plugin.json"))
mcp = load(os.path.join(PLUGIN, ".mcp.json"))
catalog = load(os.path.join(ROOT, ".claude-plugin", "marketplace.json"))

name = manifest.get("name")
if not name:
    problem("plugin.json needs a name")
config = manifest.get("userConfig", {})
for key, kind, sensitive in (("api_key", "string", True), ("cfdi_folder", "directory", False)):
    setting = config.get(key, {})
    if setting.get("type") != kind or setting.get("required") is not False:
        problem(f"userConfig.{key} must be an optional {kind}")
    if bool(setting.get("sensitive")) != sensitive:
        problem(f"userConfig.{key}: sensitive must be {sensitive}")

server = next(iter(mcp.get("mcpServers", {}).values()), {})
if server.get("command") != "${CLAUDE_PLUGIN_ROOT}/bin/cfdi-launch":
    problem(".mcp.json must start ${CLAUDE_PLUGIN_ROOT}/bin/cfdi-launch")
if server.get("env") != {"ANTHROPIC_API_KEY": "${user_config.api_key}",
                         "CFDI_FOLDER": "${user_config.cfdi_folder}"}:
    problem(".mcp.json env must pass the two user settings")

entries = catalog.get("plugins", [])
if not catalog.get("name") or not catalog.get("owner", {}).get("name"):
    problem("marketplace.json needs name and owner.name")
if [entry.get("name") for entry in entries] != [name]:
    problem("marketplace.json must list exactly the plugin in plugin.json")
for entry in entries:
    source = os.path.normpath(os.path.join(ROOT, entry.get("source", "")))
    if source != PLUGIN:
        problem(f"marketplace source {entry.get('source')!r} does not point to plugins/cfdi-assistant")

launcher = os.path.join(PLUGIN, "bin", "cfdi-launch")
if not os.access(launcher, os.X_OK):
    problem("bin/cfdi-launch is not executable")

skill = os.path.join(PLUGIN, "skills", "validar-cfdi", "SKILL.md")
text = open(skill, encoding="utf-8").read() if os.path.exists(skill) else ""
front = re.match(r"---\n(.*?)\n---\n", text, re.S)
if not front or not re.search(r"^name: validar-cfdi$", front.group(1), re.M) \
        or not re.search(r"^description: .+", front.group(1), re.M):
    problem("SKILL.md needs front matter with name and description")

version = open(os.path.join(PLUGIN, "VERSION"), encoding="utf-8").read().strip()
if not re.fullmatch(r"\d+\.\d+\.\d+(-[0-9A-Za-z.]+)?", version):
    problem(f"VERSION {version!r} is not a release version")

if "--online" in sys.argv[1:] and not problems:
    url = f"https://github.com/crisscott/cfdi-assistant/releases/download/v{version}/SHA256SUMS"
    try:
        with urllib.request.urlopen(url, timeout=30) as response:
            listed = {line.split()[-1].lstrip("*") for line in response.read().decode().splitlines() if line.strip()}
    except urllib.error.HTTPError as error:
        problem(f"release v{version} has no SHA256SUMS ({url}): {error}")
        listed = None
    except OSError as error:  # no network: a warning, not a reason to fail unrelated changes
        print(f"WARN: cannot reach GitHub, release not checked: {error}", file=sys.stderr)
        listed = None
    for system in ("macos-arm64", "windows-x64") if listed is not None else ():
        if f"cfdi-assistant-{version}-{system}.mcpb" not in listed:
            problem(f"release v{version} does not publish the {system} package")

for line in problems:
    print("FAIL:", line, file=sys.stderr)
if problems:
    sys.exit(1)
print("plugins ok", "(online)" if "--online" in sys.argv[1:] else "")
