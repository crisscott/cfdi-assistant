#!/usr/bin/env bash
# Imprime una tabla Markdown con el tamaño de cada jar y falla si alguno pasa del límite
# (20 MB por omisión, criterio 2 de docs/specs/v0.2.md).
# Uso: scripts/jar-sizes.sh [--max-mb N] jar...
set -euo pipefail

max_mb=20
if [[ "${1:-}" == "--max-mb" ]]; then
  max_mb="${2:?falta el número de MB}"
  shift 2
fi
if [[ $# -eq 0 ]]; then
  echo "Uso: scripts/jar-sizes.sh [--max-mb N] jar..." >&2
  exit 2
fi

max_bytes=$((max_mb * 1000 * 1000))
status=0
echo "| Jar | Tamaño |"
echo "|---|---|"
for jar in "$@"; do
  bytes=$(wc -c < "$jar" | tr -d ' ')
  mb=$(awk -v b="$bytes" 'BEGIN { printf "%.1f", b / 1000000 }')
  echo "| \`$(basename "$jar")\` | $mb MB |"
  if (( bytes > max_bytes )); then
    echo "$(basename "$jar") pesa $mb MB; el límite es $max_mb MB." >&2
    status=1
  fi
done
exit "$status"
