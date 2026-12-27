---

description: "Tareas de la spec 025: plugins para Codex y Claude Code, y paquete de Linux"
---

# Tasks: Plugins para Codex y Claude Code (v0.11)

**Input**: [spec.md](spec.md), [plan.md](plan.md), [data-model.md](data-model.md), [contracts/plugin-contracts.md](contracts/plugin-contracts.md), [research.md](research.md), [quickstart.md](quickstart.md)

**Tests**: obligatorias (constitución IV). `./mvnw verify` tras cada cambio de Java; los scripts y plugins se prueban como dice cada tarea.

**Orden**: Linux primero (no depende de nada desconocido), luego los experimentos S1 a S5, luego Claude Code, la carpeta y la explicación, Codex y el cierre. La excepción de red del lanzador ya está aprobada (plan, Complexity Tracking).

## Estado al 2026-12-22 (para retomar en otro equipo)

**En `main`:** paquete de Linux (US5, PR 70), experimentos S1 a S3 y S5 con la decisión D6 (PR 72),
plugin de Claude Code (PR 73) y plugin de Codex (PR 74). Todo está fusionado y subido; no hay ramas
con trabajo sin fusionar (las ramas `feat/*` y `docs/*` ya fusionadas se pueden borrar).

**Pendiente, en este orden:**

1. **T021 y T026 (manuales, del dueño):** probar la instalación en un Claude Code y un Codex limpios
   y sin Java. T026 decide si Codex arranca el servidor con el `env`/`env_vars` del `.mcp.json`; si
   falla, la historia 2 baja a "solo documentación" (`codex mcp add`).
2. **T008 (manual):** el paquete de Linux en una máquina sin Java. El plugin en Linux solo funciona
   cuando `VERSION` apunte a una release que publique `linux-x64`; desde el 2026-12-26 apunta a `0.12.0`, que sí la trae.
3. **T012 y T016 (Windows):** hoy el lanzador es `sh`; en Windows el plugin no funciona. Falta S4:
   cómo elige Claude Code el comando por sistema (o si basta `sh` de Git Bash) y el lanzador PowerShell.
4. **T023:** comprobar `explain_code` desde el plugin (T022 ya se comprobó a mano con `list_cfdi_files`
   y `validate_cfdi` por `name`).
5. **T027 a T030:** README final, `docs/releases/v0.11.0.md`, verificación, `/code-review` y PR.

**Notas:** `paquete-macos` se cancela seguido por falta de runner de GitHub (no es un fallo del
código); los PR 69, 70 y 74 se fusionaron con ese check cancelado a petición del dueño. Para
probar a mano sin tocar tu configuración: `CLAUDE_CONFIG_DIR=<carpeta vacía>` y `CODEX_HOME=<carpeta
vacía>` dan un perfil limpio (resultados en `research.md`). Una release nueva (rc o v0.11) la publica
el dueño con una etiqueta; después se actualiza `plugins/cfdi-assistant/VERSION`.

## Format: `[ID] [P?] [Story] Descripción con ruta`

## Phase 1: Setup

- [x] T001 Rama `feat/plugins` desde `main`; spec, plan, research, contratos y quickstart escritos
- [x] T002 [P] Corregir en `specs/024-instaladores/tasks.md` y `specs/024-instaladores/plan.md` la ruta de la spec de plugins: `specs/025-plugins-agentes/`

## Phase 2: US5 - Paquete del servidor para Linux (P3, se hace primero)

**Goal**: la release publica `cfdi-assistant-<v>-linux-x64.mcpb` con su SHA-256, probado desempacado.

**Independent Test**: en CI, el job `paquete-linux` arma el paquete, pasa la prueba de humo con y sin API key y la de la carpeta, y pesa ≤ 60 MB; en una Linux sin Java, el servidor valida una factura de prueba.

- [x] T003 [US5] Agregar la rama `Linux` (`platform=linux-x64`, exige `x86_64`, `manifest-linux.json`, mismo `zip`) a `scripts/build-mcpb.sh` y actualizar su encabezado
- [x] T004 [P] [US5] Crear `packaging/mcpb/manifest-linux.json` (copia de `manifest.json` con la descripción "Solo para Linux de 64 bits" y `compatibility.platforms: ["linux"]`)
- [x] T005 [US5] Agregar el job `paquete-linux` (`ubuntu-latest`, Temurin 25, humo con `--online`, 60 MB) a `.github/workflows/ci.yml`
- [x] T006 [US5] Agregar `paquete-linux` a `.github/workflows/release.yml` primero en la cadena (`needs: release`; Windows y macOS van después, para no pisar `SHA256SUMS` y dejar al final el runner que más se cancela) y actualizar el comentario del encabezado
- [x] T007 [US5] Verificar `NOTICE` (Temurin sigue siendo el runtime) y documentar el paquete de Linux en `README.md` (ES y EN)
- [ ] T008 [US5] Probar el paquete en una Linux sin Java (contenedor o máquina del dueño) y anotar el resultado en `research.md`

## Phase 3: Foundational - experimentos (bloquean las historias de plugin)

**Purpose**: resolver lo que la documentación no dice (research.md, S1 a S5). Cada resultado se anota en `research.md` con la fecha y la versión de la herramienta.

- [x] T009 Spike S1 en esta Mac: plugin mínimo con `claude --plugin-dir` y `claude plugin validate`; comprobar bit de ejecución, `${CLAUDE_PLUGIN_ROOT}` y `${user_config.*}` en un `.mcp.json` stdio
- [x] T010 [P] Spike S5: comprobar que `claude --plugin-dir` sin plugins instalados sirve de perfil limpio, y cómo aislar uno en Codex (`CODEX_HOME`)
- [x] T011 [P] Spike S2 y S3 (requiere Codex instalado): servidor stdio local en un plugin, variable de su carpeta y forma de pedir API key y carpeta; decidir si la historia 2 va por plugin o por la configuración manual del README
- [ ] T012 Spike S4: elegir cómo se escoge el lanzador por sistema (`sh` o PowerShell) y anotar la decisión; confirmar en Windows con el dueño

## Phase 4: US1 - Claude Code (P1) 🎯 MVP

**Goal**: instalar el plugin en Claude Code con una sola acción y validar una factura sin Java.

**Independent Test**: en un perfil limpio de Claude Code sin Java, `claude plugin marketplace add` e instalar, y validar una factura de prueba con el mismo veredicto que la CLI.

- [x] T013 [US1] Crear `plugins/cfdi-assistant/.claude-plugin/plugin.json` con `userConfig` (`api_key` sensible y opcional, `cfdi_folder` de tipo carpeta y opcional) y `plugins/cfdi-assistant/VERSION` apuntando a la release `v0.10.0`
- [x] T014 [US1] Crear `plugins/cfdi-assistant/bin/cfdi-launch` (macOS y Linux) según `contracts/plugin-contracts.md`: descarga única, SHA-256, desempaque, `exec`; mensajes en español de México; sin otras conexiones
- [x] T015 [US1] Prueba del lanzador en `scripts/test-launcher.sh`: release falsa local con un paquete mínimo, SHA-256 bueno y malo, sistema no cubierto, sin red, segunda ejecución sin descarga; correrla en CI
- [ ] T016 [P] [US1] Crear `plugins/cfdi-assistant/bin/cfdi-launch.ps1` (Windows) con el mismo contrato y sus pruebas en un job de Windows de `ci.yml`
- [x] T017 [US1] Crear `plugins/cfdi-assistant/.mcp.json` que arranque el lanzador y pase `ANTHROPIC_API_KEY` y `CFDI_FOLDER` (vacío o `${...}`: sin IA y sin carpeta)
- [x] T018 [P] [US1] Crear `.claude-plugin/marketplace.json` en la raíz (`name`, `owner`, `plugins[]` con `source: "./plugins/cfdi-assistant"`)
- [x] T019 [P] [US1] Crear `plugins/cfdi-assistant/skills/validar-cfdi/SKILL.md`: preferir carpeta o ruta a pegar el XML, explicar sin cambiar el veredicto, qué hacer en cada hallazgo
- [x] T020 [US1] Crear `scripts/check-plugins.py` (biblioteca estándar): JSON válido, `VERSION` apunta a una release publicada con sus archivos y `SHA256SUMS`, nombres y variables coherentes; agregarlo a `ci.yml` junto con `claude plugin validate --strict` si hay CLI disponible
- [ ] T021 [US1] Probar a mano en un perfil limpio de Claude Code sin Java (instalación real desde el catálogo) y anotar el resultado en `research.md`

## Phase 5: US3 y US4 - Carpeta y explicación (P3 y P4)

**Goal**: pedir facturas por nombre y entender un hallazgo desde el plugin.

**Independent Test**: con la carpeta de pruebas configurada, "¿qué facturas tengo?" y "valida `ingreso.xml`"; "¿qué significa `TOTAL-004`?".

- [x] T022 [US3] Comprobar con el plugin de T013 a T019 que `list_cfdi_files` y `validate_cfdi` por `name` funcionan y rechazan `../`, rutas absolutas y enlaces que salen de la carpeta; ajustar el lanzador si no pasa `CFDI_FOLDER`
- [ ] T023 [P] [US4] Comprobar `explain_code` con un código conocido desde el plugin y reforzar la skill de T019 si el agente no lo usa

## Phase 6: US2 - Codex (P2, según S2 y S3)

**Goal**: instalar el plugin en Codex y validar una factura.

**Independent Test**: en un perfil limpio de Codex sin Java, instalar desde el catálogo y validar una factura de prueba.

- [x] T024 [US2] Crear `.agents/plugins/marketplace.json` y `plugins/cfdi-assistant/plugin.json` (o `.codex-plugin/plugin.json`) según el resultado de T011: Codex lanza el servidor pero no expande `${PLUGIN_ROOT}`, así que el `.mcp.json` compartido usa `command: sh` con `-c` que busca el lanzador en `$CODEX_HOME/plugins/cache/*/cfdi-assistant/*/` (decisión D6); documentar en `README.md` los comandos `codex plugin marketplace add` y `codex plugin add`
- [x] T025 [US2] Conectar el lanzador al plugin de Codex (la API key y la carpeta salen de `CFDI_ASSISTANT_API_KEY` y `CFDI_ASSISTANT_FOLDER`, sin `userConfig`; documentarlo) y añadirlo a `scripts/check-plugins.py`
- [ ] T026 [US2] Probar a mano en un perfil limpio de Codex y anotar el resultado en `research.md`

## Phase 7: Polish

- [ ] T027 [P] `README.md` (ES y EN): instalar por plugin en cada herramienta, el paquete de Linux, la excepción de la descarga única y que el reporte llega al proveedor del modelo del agente
- [x] T028 [P] Notas `docs/releases/v0.11.0.md` con los archivos nuevos de la release y los plugins
- [ ] T029 `./mvnw verify` y `./mvnw -B package -DskipTests` limpios; ejecutar `quickstart.md`
- [ ] T030 `/code-review` del diff, corregir y abrir el PR (sin atribución de IA)

## Dependencies & Execution Order

- Phase 2 (Linux) no depende de nada y puede ir en su propio PR.
- T009 a T012 bloquean T013 en adelante; T009 y T010 se pueden hacer hoy en esta Mac, T011 necesita Codex y T012 a Windows.
- US1: T013 → T014 → T015; T016, T018 y T019 en paralelo; T017 y T020 después de T014.
- US3/US4 dependen de US1. US2 depende de T011 y de que el lanzador (T014) exista.
- T008, T021 y T026 son pruebas manuales que hace el dueño.

## Implementation Strategy

1. Linux primero y en su propio PR: es seguro, reusa lo que ya existe y desbloquea el plugin en Linux.
2. Experimentos S1 y S5; con eso, el MVP es Claude Code en Mac y Linux.
3. Windows y Codex se agregan cuando S4 y S2/S3 estén resueltos; ninguno bloquea el MVP.
