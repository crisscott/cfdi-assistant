#!/usr/bin/env bash
# Arma el paquete de cfdi-core para Maven Central con una llave desechable, lo revisa y lo usa desde
# un proyecto aparte. No sube nada ni necesita cuenta. Trabaja sobre una copia del repo.
# Uso: scripts/test-central-bundle.sh
set -euo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
work=$(mktemp -d)
trap 'GNUPGHOME="$work/gnupg" gpgconf --kill gpg-agent 2>/dev/null || true; rm -rf "$work" ~/.m2/repository/dev/crisscott/cfdi/*/*-prueba.$$' EXIT

mkdir "$work/src"
(cd "$root" && git ls-files -z --cached --others --exclude-standard | tar --null -T - -cf -) | tar -xf - -C "$work/src"
cd "$work/src"
current=$(sed -n 's|^  <version>\(.*\)-SNAPSHOT</version>$|\1|p' pom.xml | head -1)
# Una versión única, para que el proyecto de prueba no la encuentre en ~/.m2 de una corrida anterior.
version=$(scripts/set-release-version.sh "v$current-prueba.$$")

export GNUPGHOME=$work/gnupg
mkdir -m 700 "$GNUPGHOME"
export MAVEN_GPG_PASSPHRASE=desechable
gpg --batch --quiet --pinentry-mode loopback --passphrase "$MAVEN_GPG_PASSPHRASE" \
  --quick-generate-key "Llave de prueba <prueba@example.invalid>" rsa3072 sign 1d
MAVEN_GPG_KEY=$(gpg --batch --pinentry-mode loopback --passphrase "$MAVEN_GPG_PASSPHRASE" --armor --export-secret-keys)
export MAVEN_GPG_KEY

./mvnw -B -ntp -q -Pmaven-central -pl cfdi-core -am -DskipTests -DskipUpload=true deploy
bundle=$(find . -name central-bundle.zip)
python3 scripts/check-central-bundle.py "$bundle" "$version"

mkdir "$work/repo"
unzip -q "$bundle" -d "$work/repo"
find "$work/repo" -name '*.asc' -print0 | while IFS= read -r -d '' signature; do
  gpg --batch --quiet --verify "$signature" "${signature%.asc}" 2>/dev/null || { echo "Firma inválida: $signature" >&2; exit 1; }
done

# El proyecto de prueba resuelve cfdi-core solo desde el paquete, como lo haría desde Maven Central.
cp -R "$root/scripts/central-consumer" "$work/consumer"
./mvnw -B -ntp -q -f "$work/consumer/pom.xml" test \
  -Dcfdi.version="$version" -Dcfdi.repo="file://$work/repo" \
  -Dcfdi.fixtures="$root/cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi"
echo "Un proyecto aparte pudo usar cfdi-core $version"
