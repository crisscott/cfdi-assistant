# Implementation Plan: Instaladores locales de un clic (v0.10)

**Branch**: `feat/instaladores` | **Date**: 2026-12-20 | **Spec**: [spec.md](spec.md)

## Summary

Un paquete `.mcpb` por plataforma lleva el jar del servidor MCP y un runtime de Java recortado
con `jlink`. Claude Desktop lo instala con un clic. El servidor gana la carpeta de facturas: la
variable `CFDI_FOLDER`, la herramienta `list_cfdi_files` y el parámetro `name` de `validate_cfdi`.
Esta spec entrega las historias 1 a 3 (macOS, carpeta, Windows). La historia 4 (plugins y
`cfdi setup`) va en una spec propia, `025`, porque cada herramienta necesita su investigación.

El prototipo de macOS ya está probado (ver [research.md](research.md)).

## Technical Context

Java 25; `jdeps` y `jlink` del JDK; `zip` (macOS). Sin dependencias ni plugins de Maven nuevos.
Paquete macOS arm64: 43 MB. El servidor sigue sin red salvo la IA con key. Falta decidir cómo
se empaca en Windows y si hay paquete para Mac Intel.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | `cfdi-core` no cambia; la IA sigue opcional y apagada sin key |
| II. Fuentes del SAT | Sí | Sin reglas nuevas |
| III. Seguridad y privacidad | Sí | Sin red sin key; carpeta confinada (sin `..`, ni enlaces que salgan); marcador sin sustituir tratado como vacío; README aclara qué ve el proveedor del modelo |
| IV. Hallazgo con prueba | Sí | Sin códigos nuevos; pruebas de `list_cfdi_files`, `name`, confinamiento y humo del paquete en CI |
| V. Contratos estables | Sí | Cambios solo aditivos: herramienta nueva, parámetro opcional, variable nueva; documentados en `contracts/` |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review`; sin atribución de IA |

## Project Structure

```text
cfdi-mcp/src/main/java/dev/crisscott/cfdi/mcp/{Tools, InvoiceFolder (NUEVA), Main}.java
cfdi-mcp/src/test/java/dev/crisscott/cfdi/mcp/{ToolsTest, InvoiceFolderTest (NUEVA)}.java
cfdi-ai/src/{main,test}/.../AiSettings, AiExplainerTest   (marcador sin sustituir: hecho)
packaging/mcpb/manifest.json, packaging/mcpb/manifest-windows.json (NUEVO)
scripts/{build-mcpb.sh (hecho), mcpb-smoke.py (NUEVO)}
.github/workflows/release.yml   (matriz macOS y Windows; límite de tamaño propio)
README.md, NOTICE, docs/releases/v0.10.0.md
specs/025-plugins-y-setup/   (después)
```

## Decisions

1. **Carpeta por variable de entorno.** El manifiesto la llena desde un campo `directory`
   opcional; fuera de Desktop se usa `CFDI_FOLDER` a mano. Sin carpeta, `list_cfdi_files` explica
   cómo configurarla.
2. **Una carpeta, solo `.xml` directos.** Sin recorrer subcarpetas. El tamaño máximo es el de `cfdi-core`.
3. **Confinamiento.** Se resuelve con ruta real y se exige que quede dentro de la carpeta real;
   si no, error de herramienta.
4. **`--ai` siempre en el manifiesto**, porque el empaque no puede condicionar argumentos. Sin key
   el servidor imprime su aviso en stderr y sigue; el humo de CI lo permite.
5. **Un runtime por plataforma**, construido en su propio runner con Temurin. Mac Intel: fuera hasta
   que haya demanda.
6. **Tamaño.** `scripts/jar-sizes.sh --max-mb 60` para paquetes; los jars conservan 20 MB.
7. **Sin herramienta `mcpb` de npm** en CI; el manifiesto se valida a mano. Si se quiere usarla,
   se pide aprobación antes.

## Complexity Tracking

Sin violaciones.
