# Investigación: plugins para Codex y Claude Code (v0.11)

Fuentes leídas el 2026-12-22: documentación oficial de plugins de Claude Code
(`code.claude.com/docs/en/plugins/manifest-reference`, `plugin-marketplaces`) y de OpenAI
(`developers.openai.com/plugins/build/plugins`, `learn.chatgpt.com/docs/plugins`). Lo que la
documentación no dice se marca **No documentado** y se resuelve con un experimento (spike) antes de
implementar.

## Claude Code (documentado)

- **Manifiesto:** `.claude-plugin/plugin.json`. Los servidores MCP van en `.mcp.json` en la raíz del
  plugin o dentro del manifiesto.
- **Variables:** `${CLAUDE_PLUGIN_ROOT}` (carpeta de la versión instalada, cambia al actualizar) y
  `${CLAUDE_PLUGIN_DATA}` (`~/.claude/plugins/data/<id>/`, persiste entre actualizaciones) se
  resuelven en `command`, `args` y `env` de servidores stdio.
- **Configuración de la persona:** `userConfig` en `plugin.json`, con `type` (`string`, `number`,
  `boolean`, `directory`, `file`), `title`, `description`, `required`, `default`, `sensitive`. Se
  usa como `${user_config.CLAVE}` en el `.mcp.json`. Los sensibles van al almacén de credenciales de
  Claude Code (no confirmado que sea el llavero del sistema); los demás, a `pluginConfigs` en los
  ajustes del usuario. Un campo opcional vacío no pide nada.
- **Catálogo:** `.claude-plugin/marketplace.json` en la raíz del repo (`name`, `owner.name`,
  `plugins[]` con `name` y `source: "./ruta"`). La persona corre `/plugin marketplace add
  crisscott/cfdi-assistant` y `/plugin install cfdi-assistant@<catálogo>`; en shell,
  `claude plugin marketplace add …` y `claude plugin install …`.
- **Pruebas:** `claude plugin validate <ruta>` (`--strict`, `--json`) y `claude --plugin-dir <ruta>`
  para cargar un plugin en una sola sesión.
- **Sin documentar:** si se conserva el bit de ejecución de los archivos del plugin, si `.mcp.json`
  admite variantes por sistema operativo, y cualquier mecanismo de "instalar un binario".

## Codex (documentado, con huecos importantes)

- **Manifiesto:** `plugin.json` en la raíz (formato portable) con ajustes de OpenAI en
  `extensions.com.openai`; `.codex-plugin/plugin.json` sigue como compatibilidad. Nombre en
  kebab-case.
- **Catálogo:** `.agents/plugins/marketplace.json` (repo) con `plugins[]` que llevan `name`,
  `source` (`{ "source": "local", "path": "./plugins/x" }`), `policy` (`installation`,
  `authentication`) y `category`; también lee `.claude-plugin/marketplace.json`.
  `codex plugin marketplace add owner/repo`; instalar con `/plugins` dentro de Codex.
- **No documentado (hay que probarlo):** servidor MCP **stdio local** en un plugin (el único ejemplo
  es remoto, `streamable-http`); variable con la carpeta del plugin en la config MCP (`${PLUGIN_ROOT}`
  solo se documenta para hooks); pedirle a la persona una API key o una carpeta; instalar sin
  interfaz (no hay `codex plugin install`); aislar un perfil limpio (`CODEX_HOME`); bit de
  ejecución; sistemas operativos de la CLI.

## Decisiones

### D1. Cómo consigue el plugin el servidor sin Java

- **Decisión:** el plugin lleva un lanzador pequeño que, la primera vez, descarga el paquete del
  servidor de la **release del proyecto** (mismo archivo `.mcpb` por sistema que ya se publica; para
  Linux, el nuevo de la historia 5), lo desempaca en la carpeta de datos del plugin, verifica su
  SHA-256 contra el `SHA256SUMS` de esa release y ejecuta el `java` incluido. La versión que descarga
  la fija un archivo `VERSION` del plugin.
- **Por qué:** incluir los cuatro paquetes en el repositorio sumaría unos 140 MB por versión al
  historial de git. Descargar una vez evita eso y reusa exactamente lo que ya se prueba en CI.
- **Alternativas:** (a) un plugin por sistema con el binario dentro: infla el repo y duplica el
  catálogo; (b) exigir Java 25 en el `PATH`: contradice "sin instalar Java"; (c) un instalador propio:
  fuera de alcance.
- **Costo y límite honestos:** el SHA-256 viene del mismo lugar que el archivo (la release en
  GitHub), así que protege contra corrupción, no contra una release comprometida. La mejora futura
  son atestaciones firmadas. Además, esa descarga única es **acceso a red fuera de la API de
  Claude**: ver "Complexity Tracking" del plan, requiere tu decisión.

### D2. Linux (historia 5)

- **Decisión:** `scripts/build-mcpb.sh` gana una rama `Linux` (`linux-x64`), con `manifest-linux.json`
  (`compatibility.platforms: ["linux"]`), el mismo zip que macOS (`zip`, conserva el bit de
  ejecución) y un job `paquete-linux` en `ubuntu-latest` en CI y release, con la misma prueba de humo
  desempacada y el mismo límite de 60 MB. Se publica como
  `cfdi-assistant-<versión>-linux-x64.mcpb`.
- **Por qué:** es el camino más corto, reusa el script y las pruebas, y mantiene un solo formato de
  archivo para los tres sistemas. Claude Desktop no existe en Linux; el archivo es el servidor
  empaquetado, no una extensión de escritorio.
- **Abierto:** Linux ARM64 (`ubuntu-24.04-arm`); se deja fuera y se documenta.

### D3. Un plugin, dos manifiestos

- **Decisión:** un solo directorio `plugins/cfdi-assistant/` con `.claude-plugin/plugin.json`,
  `plugin.json` para Codex, los dos catálogos en la raíz del repo, instrucciones para el agente en
  una skill compartida y un lanzador compartido.
- **Por qué:** Codex lee también `.claude-plugin/marketplace.json`, y comparten la forma de
  `.mcp.json`; un solo lanzador evita que diverjan.

### D4. Lanzador entre sistemas (por resolver con experimento)

- **Decisión provisional:** `bin/cfdi-launch` en `sh` (macOS y Linux) y `bin/cfdi-launch.ps1`
  (Windows). Cómo elige Claude Code uno u otro sin variantes por sistema es **No documentado**:
  spike S4.
- **Alternativas si falla:** un `command` único (`sh`, que Claude Code en Windows ya exige con Git
  Bash) o un plugin extra para Windows.

### D5. Distribución de la versión

- **Decisión:** `plugins/cfdi-assistant/VERSION` apunta a una release **ya publicada**. Un PR
  posterior a cada release lo actualiza. CI comprueba que los manifiestos son válidos y que esa
  release existe con los cuatro paquetes y su `SHA256SUMS`.
- **Por qué:** el hash no se conoce hasta que la release se arma; apuntar a la anterior evita el
  huevo y la gallina.

## Experimentos antes de implementar (spikes)

| # | Pregunta | Se prueba con | Si falla |
|---|---|---|---|
| S1 | ¿Claude Code conserva el bit de ejecución y resuelve `${CLAUDE_PLUGIN_ROOT}` y `${user_config.*}` en un `.mcp.json` stdio? | `claude --plugin-dir` + `claude plugin validate` en esta Mac | Lanzar con `sh <ruta>` |
| S2 | ¿Codex acepta un servidor stdio local en un plugin y cómo referencia su carpeta? | Plugin de prueba con `/plugins` | Historia de Codex queda como README (`config.toml`) |
| S3 | ¿Codex puede pedir API key y carpeta, o las toma del entorno? | Plugin de prueba | Variables de entorno documentadas |
| S4 | ¿Cómo se elige el lanzador por sistema? | Windows (CI y prueba manual) | Ver D4 |
| S5 | ¿El perfil "limpio" se logra con `CODEX_HOME` / `--plugin-dir` sin plugins previos? | Prueba local | Directorio de usuario temporal |

S1 se puede correr hoy en esta Mac; S2 y S3 necesitan Codex instalado; S4 necesita Windows.
