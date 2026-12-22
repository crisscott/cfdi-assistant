# Quickstart: validar los plugins (v0.11)

## Claude Code (perfil limpio, sin Java)

```sh
claude plugin validate plugins/cfdi-assistant --strict
claude --plugin-dir plugins/cfdi-assistant
```

En la sesión: pedir *"¿qué facturas tengo?"* con la carpeta de pruebas configurada y *"valida
`ingreso.xml`"*. Esperado: veredicto y hallazgos idénticos a la CLI (`cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi`).

## Instalación como la hará una persona

```sh
claude plugin marketplace add crisscott/cfdi-assistant
claude plugin install cfdi-assistant@cfdi-assistant
```

## Codex

```sh
codex plugin marketplace add crisscott/cfdi-assistant
```

Dentro de Codex: `/plugins`, instalar, abrir una sesión nueva y validar una factura de prueba. Los
puntos no documentados están en [research.md](research.md) (S2, S3, S5).

## Paquete de Linux

```sh
scripts/build-mcpb.sh <cfdi-mcp-server.jar> <versión>   # en Linux x64, con Temurin 25
python3 scripts/mcpb-smoke.py <paquete.mcpb> <cfdi.xml> VALID
```

Esperado: `ok`, tamaño ≤ 60 MB, sin usar el Java del sistema.
