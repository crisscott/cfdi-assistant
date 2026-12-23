# Contratos: plugins y release (cambios aditivos)

## Archivos de la release

| Archivo | Sistema |
|---|---|
| `cfdi-assistant-<v>-macos-arm64.mcpb` | Mac con chip Apple (existe) |
| `cfdi-assistant-<v>-windows-x64.mcpb` | Windows 64 bits (existe) |
| `cfdi-assistant-<v>-linux-x64.mcpb` | **Nuevo**: Linux 64 bits |
| `SHA256SUMS` | Una línea por archivo, incluido el nuevo |

## Lanzador (`bin/cfdi-launch`, `bin/cfdi-launch.ps1`)

1. Lee `VERSION` y calcula el sistema (`uname` / PowerShell).
2. Si `${DATA}/<versión>/ok` no existe: descarga `cfdi-assistant-<v>-<sistema>.mcpb` y `SHA256SUMS`
   de la release de `crisscott/cfdi-assistant`, verifica el SHA-256, desempaca en `${DATA}/<versión>`
   y escribe `ok`. Cualquier fallo termina con un mensaje en español de México por stderr y
   código distinto de cero, sin dejar un servidor a medias.
3. Ejecuta `${DATA}/<versión>/server/runtime/bin/java -jar …/cfdi-mcp-server.jar [--ai]` con las
   variables `ANTHROPIC_API_KEY` y `CFDI_FOLDER`. Toma solo las variables propias del plugin (`CFDI_PLUGIN_API_KEY` y
   `CFDI_PLUGIN_FOLDER` en Claude Code; `CFDI_ASSISTANT_API_KEY` y `CFDI_ASSISTANT_FOLDER` en Codex) e
   ignora `ANTHROPIC_API_KEY` y `CFDI_FOLDER` del entorno. Vacío o `${...}` sin sustituir cuenta como
   no configurado. Sin API key no pasa `--ai`.
4. En un sistema no cubierto, termina con un mensaje que remite a la instalación manual del README.

## Ajustes de la persona (iguales a los del `.mcpb`)

| Ajuste | Variable | Notas |
|---|---|---|
| `api_key` | `ANTHROPIC_API_KEY` | Opcional, sensible. Vacío o `${...}`: sin IA |
| `cfdi_folder` | `CFDI_FOLDER` | Opcional, carpeta |

El servidor, sus tres herramientas y el reporte JSON (`schemaVersion` `"1"`) no cambian.
