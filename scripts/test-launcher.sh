#!/bin/bash
# Tests plugins/cfdi-assistant/bin/cfdi-launch against a fake release on disk (no network).
# Usage: scripts/test-launcher.sh
set -euo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

case "$(uname -s)/$(uname -m)" in
  Darwin/arm64) platform=macos-arm64 ;;
  Linux/x86_64) platform=linux-x64 ;;
  *) echo "skipped: the launcher does not cover this system"; exit 0 ;;
esac

fail() { echo "FAIL: $*" >&2; exit 1; }
version=9.9.9
file=cfdi-assistant-$version-$platform.mcpb

# A fake release: the package holds a "java" that records how it was started.
mkdir -p "$work/pkg/server/runtime/bin" "$work/rel/v$version"
cat > "$work/pkg/server/runtime/bin/java" <<JAVA
#!/bin/sh
{ echo "args: \$*"; echo "key=[\${ANTHROPIC_API_KEY-unset}]"; echo "folder=[\${CFDI_FOLDER-unset}]"; } > "$work/ran.txt"
JAVA
chmod +x "$work/pkg/server/runtime/bin/java"
: > "$work/pkg/server/cfdi-mcp-server.jar"
(cd "$work/pkg" && zip -qr "$work/rel/v$version/$file" .)
digest() { if command -v sha256sum >/dev/null; then sha256sum "$1"; else shasum -a 256 "$1"; fi | cut -d' ' -f1; }
echo "$(digest "$work/rel/v$version/$file")  $file" > "$work/rel/v$version/SHA256SUMS"

# A copy of the plugin whose VERSION points at the fake release.
plugin=$work/plugin
mkdir -p "$plugin/bin"
cp "$root/plugins/cfdi-assistant/bin/cfdi-launch" "$plugin/bin/"
echo "$version" > "$plugin/VERSION"
launch=$plugin/bin/cfdi-launch

export CLAUDE_PLUGIN_DATA=$work/data
export CFDI_RELEASE_BASE=file://$work/rel
unset ANTHROPIC_API_KEY CFDI_FOLDER CFDI_PLUGIN_API_KEY CFDI_PLUGIN_FOLDER CFDI_ASSISTANT_API_KEY CFDI_ASSISTANT_FOLDER || true

run() { rm -f "$work/ran.txt"; "$launch" 2> "$work/err.txt" > "$work/out.txt"; }

echo "1. first run downloads, verifies and starts without AI"
run || { cat "$work/err.txt"; fail "first run"; }
grep -q "args: -jar $work/data/$version/server/cfdi-mcp-server.jar\$" "$work/ran.txt" || { cat "$work/ran.txt"; fail "arguments"; }
grep -q 'key=\[unset\]' "$work/ran.txt" || fail "an API key leaked in"
grep -q 'folder=\[unset\]' "$work/ran.txt" || fail "a folder leaked in"
[ -f "$work/data/$version/ok" ] || fail "no ok marker"
[ ! -s "$work/out.txt" ] || fail "the launcher wrote to stdout"
[ -z "$(ls -A "$work/data" | grep -v "^$version\$")" ] || fail "temporary files left behind: $(ls -A "$work/data")"

echo "2. second run needs no network"
CFDI_RELEASE_BASE=file:///no/existe run || { cat "$work/err.txt"; fail "second run"; }
[ -s "$work/ran.txt" ] || fail "the server did not start"

echo "3. a real key turns AI on; an unfilled placeholder and an empty folder do not"
CFDI_ASSISTANT_API_KEY=sk-ant-prueba CFDI_ASSISTANT_FOLDER=/tmp/facturas run
grep -q 'args: -jar .* --ai$' "$work/ran.txt" || fail "--ai missing"
grep -q 'key=\[sk-ant-prueba\]' "$work/ran.txt" || fail "key not passed"
grep -q 'folder=\[/tmp/facturas\]' "$work/ran.txt" || fail "folder not passed"
CFDI_PLUGIN_API_KEY='${user_config.api_key}' CFDI_PLUGIN_FOLDER='${user_config.cfdi_folder}' run
grep -q -- '--ai' "$work/ran.txt" && fail "--ai with an unfilled placeholder"
grep -q 'key=\[unset\]' "$work/ran.txt" || fail "placeholder key leaked in"
grep -q 'folder=\[unset\]' "$work/ran.txt" || fail "placeholder folder leaked in"

echo "4. a download that does not match its SHA-256 is refused"
rm -rf "$work/data"
echo "0000000000000000000000000000000000000000000000000000000000000000  $file" > "$work/rel/v$version/SHA256SUMS"
if run; then fail "accepted a bad hash"; fi
grep -q 'SHA-256' "$work/err.txt" || fail "no SHA-256 message"
[ ! -e "$work/data/$version" ] || fail "left a half-installed server"
[ -z "$(ls -A "$work/data")" ] || fail "temporary files left behind"

echo "4b. a stale folder is replaced (no nesting) and older versions are removed"
rm -rf "$work/data"; mkdir -p "$work/data/$version/basura" "$work/data/0.0.1"; : > "$work/data/0.0.1/ok"
echo "$(digest "$work/rel/v$version/$file")  $file" > "$work/rel/v$version/SHA256SUMS"
run || { cat "$work/err.txt"; fail "stale folder"; }
[ ! -e "$work/data/$version/pkg" ] && [ ! -e "$work/data/$version/basura" ] || fail "nested or stale content"
[ ! -e "$work/data/0.0.1" ] || fail "older version kept"

echo "5. no network on the first run explains what to do"
rm -rf "$work/data"
if CFDI_RELEASE_BASE=file:///no/existe run; then fail "started without a download"; fi
grep -q 'conexión' "$work/err.txt" || fail "no connection message"

echo "6. a system that is not covered points to the README"
mkdir "$work/shim"
printf '#!/bin/sh\necho Plan9\n' > "$work/shim/uname"; chmod +x "$work/shim/uname"
if PATH="$work/shim:$PATH" run; then fail "ran on an unsupported system"; fi
grep -q 'README' "$work/err.txt" || fail "no README pointer"

echo "7. an invalid VERSION is refused"
echo '../../x' > "$plugin/VERSION"
if run; then fail "accepted a bad VERSION"; fi

echo "8. Claude Code passes its settings as CFDI_PLUGIN_*; inherited ANTHROPIC_API_KEY and CFDI_FOLDER are ignored"
echo "$version" > "$plugin/VERSION"
rm -rf "$work/data"
CFDI_PLUGIN_API_KEY=sk-ant-ajuste CFDI_PLUGIN_FOLDER=/tmp/ajuste run
grep -q 'args: -jar .* --ai$' "$work/ran.txt" && grep -q 'key=\[sk-ant-ajuste\]' "$work/ran.txt" || fail "plugin setting key"
grep -q 'folder=\[/tmp/ajuste\]' "$work/ran.txt" || fail "plugin setting folder"
ANTHROPIC_API_KEY=sk-ant-heredada CFDI_FOLDER=/tmp/heredada run
grep -q -- '--ai' "$work/ran.txt" && fail "an inherited ANTHROPIC_API_KEY turned the AI on"
grep -q 'key=\[unset\]' "$work/ran.txt" && grep -q 'folder=\[unset\]' "$work/ran.txt" || fail "inherited variables reached the server"
CFDI_PLUGIN_API_KEY='${user_config.api_key}' CFDI_PLUGIN_FOLDER='${user_config.cfdi_folder}' run
grep -q -- '--ai' "$work/ran.txt" && fail "--ai with an unfilled plugin setting"
grep -q 'folder=\[unset\]' "$work/ran.txt" || fail "unfilled folder setting leaked in"

echo "9. the plugin's .mcp.json finds the launcher in Claude Code and in Codex"
script=$(python3 -I -c 'import json,sys; print(json.load(open(sys.argv[1]))["mcpServers"]["cfdi-assistant"]["args"][1])' "$root/plugins/cfdi-assistant/.mcp.json")
placeholder=$(python3 -I -c 'import json,sys; print(json.load(open(sys.argv[1]))["mcpServers"]["cfdi-assistant"]["args"][3])' "$root/plugins/cfdi-assistant/.mcp.json")
[ "$placeholder" = '${CLAUDE_PLUGIN_ROOT}' ] || fail "unexpected plugin root placeholder: $placeholder"
rm -rf "$work/data"; rm -f "$work/ran.txt"
sh -c "$script" sh "$plugin" 2> "$work/err.txt" > /dev/null || { cat "$work/err.txt"; fail "Claude Code mode"; }
[ -s "$work/ran.txt" ] || fail "Claude Code mode did not start the server"
rm -rf "$work/data" "$work/ran.txt"
mkdir -p "$work/codex/plugins/cache/mercado/cfdi-assistant/local"
cp -R "$plugin/bin" "$plugin/VERSION" "$work/codex/plugins/cache/mercado/cfdi-assistant/local/"
CODEX_HOME=$work/codex sh -c "$script" sh "$placeholder" 2> "$work/err.txt" > /dev/null || { cat "$work/err.txt"; fail "Codex mode"; }
[ -s "$work/ran.txt" ] || fail "Codex mode did not start the server"
rm -f "$work/ran.txt"; mkdir "$work/vacio"
if CODEX_HOME=$work/vacio sh -c "$script" sh "$placeholder" 2> "$work/err.txt" > /dev/null; then fail "ran without the plugin installed"; fi
grep -q 'no encontré el plugin' "$work/err.txt" || fail "no helpful message"
echo ok
