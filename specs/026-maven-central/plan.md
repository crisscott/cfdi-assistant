# Implementation Plan: cfdi-core en Maven Central

**Branch**: `claude/project-thread-g65jth` | **Date**: 2026-12-24 | **Spec**: [spec.md](spec.md)

## Summary

Un perfil de Maven (`maven-central`) agrega lo que exige Maven Central: código fuente, documentación y firmas. `release.yml` lo usa en un job aparte que sube el paquete y se detiene antes de publicar. El CI arma el mismo paquete en cada PR con una llave desechable y lo usa desde un proyecto aparte. Sin el perfil, el build queda igual que hoy.

## Technical Context

- Java 25 y Maven con wrapper. Sin dependencias nuevas en la librería.
- **Cuatro plugins de Maven nuevos**, solo dentro del perfil. Todos tienen más de 7 días de publicados (fecha del archivo en el espejo de Maven Central):

| Plugin | Versión | Publicado | Para qué |
|---|---|---|---|
| `maven-source-plugin` | 3.4.0 | 2025-11-22 | Jar con el código fuente |
| `maven-javadoc-plugin` | 3.12.0 | 2025-09-16 | Jar con la documentación |
| `maven-gpg-plugin` | 3.2.8 | 2025-06-28 | Firmas |
| `central-publishing-maven-plugin` | 0.12.0 | 2026-10-13 | Subida al portal (es el oficial de Sonatype) |

`maven-source-plugin` 3.5.0 se descartó: salió el 2026-12-19, hace menos de 7 días.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | El código de `cfdi-core` no cambia |
| II. Fuentes del SAT | Sí | Sin reglas nuevas; `NOTICE` viaja dentro del jar |
| III. Seguridad y privacidad | Sí | Los secretos solo llegan al paso que sube; el certificado de prueba no se publica |
| IV. Pruebas | Sí | El paquete se arma y se usa en cada PR |
| V. Contratos estables | Sí | Códigos, reporte JSON, CLI y MCP iguales |
| Dependencias | **Con aprobación pendiente** | Los cuatro plugins se aprueban al fusionar el PR |

## Decisiones

- **D1. Aprobación en el portal.** `autoPublish` en `false`: el job espera la revisión y termina. Publicar en automático ahorra un clic, pero un error quedaría para siempre.
- **D2. Firma con Bouncy Castle** (`signer` `bc`). Lee la llave y su contraseña de variables de entorno, sin instalar la llave en el equipo que corre el flujo.
- **D3. Publicar también el POM padre.** El de `cfdi-core` hereda de él las versiones. La alternativa, un POM aplanado, pide otro plugin.
- **D4. Las facturas de prueba no se publican.** El perfil apaga el `test-jar`. Por eso el perfil solo funciona con `-pl cfdi-core -am`: con todos los módulos, el build falla antes de subir algo.
- **D5. `LICENSE` y `NOTICE` se agregan solo en el perfil**, para no cambiar los jars que ya publica cada release.
- **D6. Sin secretos, aviso y no error**, para poder fusionar antes de tener la cuenta.

## Project Structure

```text
pom.xml                              (developers, scm y perfil maven-central)
cfdi-core/pom.xml                    (perfil: fuentes, documentación, avisos, sin test-jar)
.github/workflows/release.yml        (job maven-central)
.github/workflows/ci.yml             (job maven-central: prueba del paquete)
scripts/central-settings.xml         (el token se lee del entorno)
scripts/test-central-bundle.sh       (arma, revisa y usa el paquete)
scripts/check-central-bundle.py      (contenido del paquete)
scripts/central-consumer/            (proyecto aparte que usa la librería)
docs/maven-central.md                (configuración y uso)
```
