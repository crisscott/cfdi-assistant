#!/usr/bin/env bash
# Builds the .mcpb package for Claude Desktop with a jlink-trimmed Java runtime of the platform it
# runs on (macOS only for now). Needs the compiled server jar and a JDK 25; prints the package path.
# Usage: scripts/build-mcpb.sh <cfdi-mcp-server.jar> <version>
set -euo pipefail

jar="${1:?missing the server jar}"
version="${2:?missing the version}"
root=$(cd "$(dirname "$0")/.." && pwd)
[[ $(uname -s) == Darwin ]] || { echo "Only macOS is supported for now." >&2; exit 1; }

staging="$root/target/mcpb"
out="$root/target/cfdi-assistant-$version-macos-$(uname -m).mcpb"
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
sed "s/@VERSION@/$version/" "$root/packaging/mcpb/manifest.json" > "$staging/manifest.json"

(cd "$staging" && zip -qr9 "$out" .)
echo "$out"
