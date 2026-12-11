#!/usr/bin/env bash
# Cambia la versión -SNAPSHOT de todos los pom.xml por la del tag (v0.1.0 -> 0.1.0).
# Uso: scripts/set-release-version.sh v0.1.0-rc.1
# Falla si el tag no es semver o no corresponde a la versión en desarrollo (0.2.0-SNAPSHOT
# acepta v0.2.0 y v0.2.0-rc.N). Imprime la versión final.
set -euo pipefail

tag="${1:?falta el tag, por ejemplo v0.1.0}"
version="${tag#v}"
if [[ ! "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+(-[0-9A-Za-z.]+)?$ || "$tag" != v* ]]; then
  echo "Tag inválido: $tag (se espera vX.Y.Z o vX.Y.Z-rc.N)" >&2
  exit 1
fi

current=$(sed -n 's|^  <version>\(.*-SNAPSHOT\)</version>$|\1|p' pom.xml | head -1)
if [[ -z "$current" ]]; then
  echo "No encontré la versión -SNAPSHOT del pom.xml raíz" >&2
  exit 1
fi
if [[ "${version%%-*}" != "${current%-SNAPSHOT}" ]]; then
  echo "El tag $tag no corresponde a la versión en desarrollo $current" >&2
  exit 1
fi

poms=(pom.xml cfdi-*/pom.xml)
for pom in "${poms[@]}"; do
  sed -i.bak "s|<version>$current</version>|<version>$version</version>|" "$pom"
  rm -f "$pom.bak"
done
if grep -q -- "-SNAPSHOT</version>" "${poms[@]}"; then
  echo "Quedó alguna versión -SNAPSHOT" >&2
  exit 1
fi
echo "$version"
