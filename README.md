# Asistente CFDI

[![CI](https://github.com/crisscott/cfdi-assistant/actions/workflows/ci.yml/badge.svg)](https://github.com/crisscott/cfdi-assistant/actions/workflows/ci.yml)

Valida CFDI 4.0 (facturas electrónicas del SAT de México) y explica los errores en lenguaje claro, en español o inglés. Se usa desde la terminal o como **servidor MCP**, para que agentes como Claude Code, Claude Desktop o Codex lo usen como herramienta.

> **Estado:** en desarrollo, todavía sin versión publicada. Avance en [`docs/plan.md`](docs/plan.md).

## Cómo funciona

1. **Validación determinista:** estructura contra los XSD oficiales del SAT, cadena original con el XSLT oficial, verificación del sello con el certificado y reglas de negocio (totales, impuestos y catálogos).
2. **Explicación con IA (opcional):** con una API key de Anthropic, cada error se explica en lenguaje claro y con una sugerencia para corregirlo.

La IA **no decide** si un CFDI es válido. Eso lo resuelve la validación determinista; la IA solo explica. Sin API key, la herramienta funciona completa y sin conexión a internet.

## Compilar

Requiere Java 25. Mientras no haya versión publicada, los jars se construyen desde el código:

```sh
./mvnw -B package -DskipTests
```

Quedan en `cfdi-cli/target/cfdi-<versión>.jar` (CLI) y `cfdi-mcp/target/cfdi-mcp-server-<versión>.jar` (servidor MCP).

## CLI

```sh
java -jar cfdi-cli/target/cfdi-<versión>.jar validate factura.xml --lang es --format text
```

- `--format text` (por omisión) muestra el veredicto, cada hallazgo con su referencia al Anexo 20 y un resumen del CFDI; `--format json` imprime el reporte completo.
- Códigos de salida: `0` válido, `1` inválido, `2` error de uso o de lectura del archivo.

## Servidor MCP

Servidor por stdio con dos herramientas de solo lectura, sin red:

| Herramienta | Entrada | Devuelve |
|---|---|---|
| `validate_cfdi` | `xml` (texto) **o** `path` (archivo local), `lang` (`es` \| `en`) | El reporte JSON: `valido`, `hallazgos` y `datos` |
| `explain_code` | `code` (por ejemplo `TOTAL-004`), `lang` | Severidad, mensaje fijo y referencia del Anexo 20 |

Usa rutas absolutas: el jar y los `path` se resuelven desde el directorio en que el cliente lanza el servidor.

**Claude Code**

```sh
claude mcp add cfdi -- java -jar /ruta/absoluta/cfdi-mcp-server-<versión>.jar
```

Agrega `--scope user` para tenerlo en todos tus proyectos. Revisa que esté conectado con `claude mcp list` o `/mcp`.

**Claude Desktop** (`claude_desktop_config.json`)

```json
{
  "mcpServers": {
    "cfdi": {
      "command": "java",
      "args": ["-jar", "/ruta/absoluta/cfdi-mcp-server-<versión>.jar"]
    }
  }
}
```

**Codex** (`~/.codex/config.toml`)

```toml
[mcp_servers.cfdi]
command = "java"
args = ["-jar", "/ruta/absoluta/cfdi-mcp-server-<versión>.jar"]
```

Después pídele al agente, por ejemplo: *"Valida /ruta/factura.xml con validate_cfdi y explícame los errores"*.

## Fuera de alcance

No timbra, no se conecta a PACs ni al SAT y no guarda CFDIs. Solo usa información pública del SAT y datos de prueba.

## Desarrollo

```sh
./mvnw verify
```

La spec está en [`docs/specs/mvp.md`](docs/specs/mvp.md) y las reglas para contribuir (personas y agentes de IA) en [`AGENTS.md`](AGENTS.md).

---

## English

**CFDI Assistant** validates Mexican CFDI 4.0 e-invoices and explains errors in plain Spanish or English, as a CLI and as an MCP server. Validation is deterministic (official SAT XSD and XSLT, seal verification, business rules); the optional AI layer only explains the findings and never decides whether an invoice is valid. Status: in development, no release yet.

Build with `./mvnw -B package -DskipTests` (Java 25). Run the CLI with `java -jar cfdi-cli/target/cfdi-<version>.jar validate invoice.xml --lang en` (exit codes: 0 valid, 1 invalid, 2 usage or read error). Add the MCP server to Claude Code with `claude mcp add cfdi -- java -jar /absolute/path/cfdi-mcp-server-<version>.jar`; the Claude Desktop and Codex settings above work the same way. Tools: `validate_cfdi` (`xml` or `path`, `lang`) and `explain_code` (`code`, `lang`).

## Licencia

[MIT](LICENSE). Los recursos públicos del SAT incluidos se detallan en [`NOTICE`](NOTICE).
