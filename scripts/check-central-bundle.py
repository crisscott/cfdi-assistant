#!/usr/bin/env python3
"""Checks the bundle for Maven Central without uploading it.

Usage: scripts/check-central-bundle.py <central-bundle.zip> <version>
Fails if a required file, checksum, signature or POM field is missing, or if anything besides
cfdi-core and its parent POM would be published.
"""
import hashlib
import io
import sys
import xml.etree.ElementTree as ET
import zipfile

GROUP = "dev/crisscott/cfdi"
POM = "{http://maven.apache.org/POM/4.0.0}"


def expected_files(version):
    core = f"{GROUP}/cfdi-core/{version}/cfdi-core-{version}"
    return {
        f"{GROUP}/cfdi-assistant/{version}/cfdi-assistant-{version}.pom",
        f"{core}.pom",
        f"{core}.jar",
        f"{core}-sources.jar",
        f"{core}-javadoc.jar",
    }


def main():
    path, version = sys.argv[1:]
    errors = []
    with zipfile.ZipFile(path) as bundle:
        names = {n for n in bundle.namelist() if not n.endswith("/")}
        extras = (".asc", ".md5", ".sha1", ".sha256", ".sha512")
        files = {n for n in names if not n.endswith(extras)}
        expected = expected_files(version)
        errors += [f"falta {n}" for n in sorted(expected - files)]
        errors += [f"sobra {n}" for n in sorted(files - expected)]

        for name in sorted(files & expected):
            content = bundle.read(name)
            if f"{name}.asc" not in names:
                errors.append(f"sin firma: {name}")
            for algorithm in ("md5", "sha1"):
                checksum = f"{name}.{algorithm}"
                if checksum not in names:
                    errors.append(f"falta {checksum}")
                elif bundle.read(checksum).decode().split()[0] != hashlib.new(algorithm, content).hexdigest():
                    errors.append(f"no coincide {checksum}")

        parent = f"{GROUP}/cfdi-assistant/{version}/cfdi-assistant-{version}.pom"
        if parent in files:
            pom = ET.fromstring(bundle.read(parent))
            for field in ("name", "description", "url", "licenses/license/name", "licenses/license/url",
                          "developers/developer/name", "scm/connection", "scm/developerConnection", "scm/url"):
                if not (pom.findtext("/".join(POM + part for part in field.split("/"))) or "").strip():
                    errors.append(f"el POM padre no tiene {field}")

        jar_name = f"{GROUP}/cfdi-core/{version}/cfdi-core-{version}.jar"
        for name in (jar_name, jar_name.replace(".jar", "-sources.jar")):
            if name not in files:
                continue
            with zipfile.ZipFile(io.BytesIO(bundle.read(name))) as jar:
                entries = jar.namelist()
                for notice in ("META-INF/LICENSE", "META-INF/NOTICE"):
                    if notice not in entries:
                        errors.append(f"{name} no trae {notice}")
                errors += [f"{name} trae datos de prueba: {e}" for e in entries
                           if "fixtures" in e or e.endswith((".cer", ".key"))]

    for error in errors:
        print(f"ERROR: {error}", file=sys.stderr)
    if errors:
        sys.exit(1)
    print(f"Paquete correcto: {len(expected)} archivos firmados, versión {version}")


if __name__ == "__main__":
    main()
