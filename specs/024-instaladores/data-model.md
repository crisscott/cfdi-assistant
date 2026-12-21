# Data Model: Instaladores locales

- **Paquete**: archivo `.mcpb` de una plataforma. Contiene `manifest.json`, `server/cfdi-mcp-server.jar`,
  `server/runtime/` (Java recortado), `LICENSE` y `NOTICE`. Nombre: `cfdi-assistant-<versión>-<so>-<arq>.mcpb`.
- **Configuración de la extensión**: `api_key` (opcional, sensible) y `cfdi_folder` (opcional,
  carpeta). El manifiesto las pasa como `ANTHROPIC_API_KEY` y `CFDI_FOLDER`. Un valor vacío o
  sin sustituir (`${...}`) cuenta como no configurado.
- **Carpeta de facturas**: ruta real de la carpeta elegida. Solo sus archivos `.xml` directos son
  visibles; nada fuera de ella.
- **Entrada de lista**: `name`, `sizeBytes`, `modified` (ISO-8601). Sin contenido.
