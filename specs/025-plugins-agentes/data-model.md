# Modelo de datos: plugins y paquetes (v0.11)

No hay datos de usuario nuevos. Solo cambia cómo se distribuye el servidor.

| Entidad | Campos relevantes | Reglas |
|---|---|---|
| **Paquete del servidor** (`.mcpb`) | `versión`, `sistema` (`macos-arm64`, `windows-x64`, `linux-x64`), `sha256`, tamaño | Un archivo por sistema en cada release; ≤ 60 MB; su línea en `SHA256SUMS` |
| **Plugin** (`plugins/cfdi-assistant`) | `nombre`, `VERSION` (release publicada), manifiesto por herramienta, lanzador, skill | `VERSION` apunta a una release con los cuatro archivos publicados |
| **Catálogo** | `nombre`, `plugins[]` | Uno por herramienta (`.claude-plugin/marketplace.json`, `.agents/plugins/marketplace.json`) |
| **Ajuste de la persona** | `api_key` (sensible, opcional), `cfdi_folder` (carpeta, opcional) | Vacío o sin sustituir (`${...}`) cuenta como no configurado |
| **Carpeta de datos del plugin** | servidor desempacado por versión, marca de verificación | Sobrevive a actualizaciones; se puede borrar sin perder ajustes |
