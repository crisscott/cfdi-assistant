# Asistente CFDI

[![CI](https://github.com/crisscott/cfdi-assistant/actions/workflows/ci.yml/badge.svg)](https://github.com/crisscott/cfdi-assistant/actions/workflows/ci.yml)

Valida CFDI 4.0 (facturas electrónicas del SAT de México) y explica los errores en lenguaje claro, en español o inglés. Se usa desde la terminal o como **servidor MCP**, para que agentes como Claude Code, Claude Desktop o Codex lo usen como herramienta.

> **Estado:** en desarrollo, todavía sin versión publicada. Avance en [`docs/plan.md`](docs/plan.md).

## Cómo funciona

1. **Validación determinista:** estructura contra los XSD oficiales del SAT, cadena original con el XSLT oficial, verificación del sello con el certificado y reglas de negocio (totales, impuestos y catálogos).
2. **Explicación con IA (opcional):** con una API key de Anthropic, cada error se explica en lenguaje claro y con una sugerencia para corregirlo.

La IA **no decide** si un CFDI es válido. Eso lo resuelve la validación determinista; la IA solo explica. Sin API key, la herramienta funciona completa y sin conexión a internet.

## Uso previsto

```sh
cfdi validate factura.xml --lang es
```

La instalación, la configuración como servidor MCP y la demo se documentarán con la versión 0.1.0.

## Fuera de alcance

No timbra, no se conecta a PACs ni al SAT y no guarda CFDIs. Solo usa información pública del SAT y datos de prueba.

## Desarrollo

Requiere Java 25.

```sh
./mvnw verify
```

La spec está en [`docs/specs/mvp.md`](docs/specs/mvp.md) y las reglas para contribuir (personas y agentes de IA) en [`AGENTS.md`](AGENTS.md).

---

## English

**CFDI Assistant** validates Mexican CFDI 4.0 e-invoices and explains errors in plain Spanish or English, as a CLI and as an MCP server. Validation is deterministic (official SAT XSD and XSLT, seal verification, business rules); the optional AI layer only explains the findings and never decides whether an invoice is valid. Status: in development, no release yet.

## Licencia

[MIT](LICENSE). Los recursos públicos del SAT incluidos se detallan en [`NOTICE`](NOTICE).
