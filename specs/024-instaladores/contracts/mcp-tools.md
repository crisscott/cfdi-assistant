# Contrato: herramientas del servidor MCP (cambios aditivos)

## `validate_cfdi` (existente)

Entradas: `xml`, `path`, `lang` (sin cambio) y **nueva `name`**: nombre de un archivo de la
carpeta de facturas. Se debe pasar exactamente una de `xml`, `path` o `name`.

Errores de herramienta nuevos: `name` sin carpeta configurada; archivo inexistente; `name` con
separadores o que sale de la carpeta; archivo que no es `.xml`.

## `list_cfdi_files` (nueva, solo lectura)

Sin entradas. Devuelve `carpeta` (solo su nombre, no la ruta), `total`, `truncated` y `archivos`
(`name`, `sizeBytes`, `modified`), ordenados por fecha descendente, hasta 200. Sin carpeta
configurada: error con instrucciones de configuración.

## Variables de entorno

| Variable | Efecto |
|---|---|
| `CFDI_FOLDER` | Carpeta de facturas (nueva). Vacía o con `${...}`: sin carpeta |
| `ANTHROPIC_API_KEY` | Sin cambio; con `${...}` cuenta como vacía |

## Paquete `.mcpb`

Comando: `server/runtime/bin/java -jar server/cfdi-mcp-server.jar --ai` (en Windows, `java.exe`).
