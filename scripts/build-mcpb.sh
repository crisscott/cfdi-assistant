#!/usr/bin/env bash
# Builds the .mcpb package for Claude Desktop with a jlink-trimmed Java runtime of the platform it
# runs on (macOS, Linux or Windows, the latter from Git Bash). Needs the compiled server jar and a JDK 25;
# prints the package path.
# Usage: scripts/build-mcpb.sh <cfdi-mcp-server.jar> <version>
set -euo pipefail

jar="${1:?missing the server jar}"
version="${2:?missing the version}"
case $(uname -s) in
  Darwin)
    root=$(cd "$(dirname "$0")/.." && pwd)
    platform="macos-$(uname -m)"
    manifest=manifest.json ;;
  MINGW*|MSYS*)
    # Native Windows tools (jlink, python) need C:/-style paths, not the /c/ ones of Git Bash.
    root=$(cd "$(dirname "$0")/.." && pwd -W)
    platform=windows-x64
    manifest=manifest-windows.json
    [[ $(uname -m) == x86_64 ]] || { echo "Only 64-bit Windows (x64) is supported." >&2; exit 1; } ;;
  Linux)
    root=$(cd "$(dirname "$0")/.." && pwd)
    platform=linux-x64
    manifest=manifest-linux.json
    [[ $(uname -m) == x86_64 ]] || { echo "Only 64-bit Linux (x86_64) is supported." >&2; exit 1; } ;;
  *) echo "Only macOS, Linux and Windows are supported." >&2; exit 1 ;;
esac

staging="$root/target/mcpb"
out="$root/target/cfdi-assistant-$version-$platform.mcpb"
# In a release the runtime must be Temurin (its license is listed in NOTICE); by hand any JDK works.
if [[ "${CFDI_REQUIRE_TEMURIN:-}" == 1 ]]; then
  properties=$(java -XshowSettings:properties -version 2>&1)  # no pipe: grep -q could cut java short
  if ! grep -q 'java.vendor = Eclipse Adoptium' <<< "$properties"; then
    echo "The JDK is not Temurin (Eclipse Adoptium); not packaging." >&2
    exit 1
  fi
fi
rm -rf "$staging" "$out"
mkdir -p "$staging/server"

modules=$(jdeps --multi-release 25 --ignore-missing-deps --print-module-deps "$jar")
# jdk.crypto.ec is part of java.base since JDK 22; nothing to add for TLS (checked by mcpb-smoke --online).
jlink --add-modules "$modules" --strip-debug --no-header-files --no-man-pages \
  --compress zip-6 --output "$staging/server/runtime"

cp "$jar" "$staging/server/cfdi-mcp-server.jar"
cp "$root/LICENSE" "$root/NOTICE" "$staging/"
sed "s/@VERSION@/$version/" "$root/packaging/mcpb/$manifest" > "$staging/manifest.json"

if [[ $platform == windows-* ]]; then
  python "$root/scripts/zip_dir.py" "$staging" "$out"  # Git Bash has no zip
else
  (cd "$staging" && zip -qr9 "$out" .)
fi
echo "$out"
