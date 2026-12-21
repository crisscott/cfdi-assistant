---

description: "Tareas de la spec 024: instaladores locales de un clic"
---

# Tasks: Instaladores locales de un clic (v0.10)

**Input**: [spec.md](spec.md), [plan.md](plan.md), [data-model.md](data-model.md), [contracts/mcp-tools.md](contracts/mcp-tools.md), [research.md](research.md), [quickstart.md](quickstart.md)

**Tests**: obligatorias (constitución IV). `./mvnw verify` tras cada parte.

**Alcance**: historias US1 a US3. US4 (plugins y `cfdi setup`) va en `specs/025-plugins-y-setup/`.

## Format: `[ID] [P?] [Story] Descripción con ruta`

## Phase 1: Setup

- [x] T001 Rama `feat/instaladores` desde `main`
- [x] T002 Tratar `ANTHROPIC_API_KEY` con `${...}` como vacía, con prueba, en `cfdi-ai/src/main/java/dev/crisscott/cfdi/ai/AiSettings.java` y `cfdi-ai/src/test/java/dev/crisscott/cfdi/ai/AiExplainerTest.java`
- [x] T003 [P] Prototipo de empaque en `scripts/build-mcpb.sh` y `packaging/mcpb/manifest.json`; resultados en `research.md`

## Phase 2: Foundational

- [x] T004 Cambiar `scripts/mcp-smoke.py` para aceptar el comando del servidor (variable `CFDI_MCP_COMMAND`, por omisión `java -jar <jar>`) y para permitir en stderr el aviso de `--ai` sin key; mantener la lista de herramientas en un solo lugar
- [x] T005 [P] Crear `scripts/mcpb-smoke.py`: desempaca el `.mcpb`, sustituye `${__dirname}` y `${user_config.*}` del manifiesto, arranca con ese comando, corre `validate_cfdi` y comprueba veredicto y salida con la key vacía y con `${user_config.api_key}`

## Phase 3: US1 - Claude Desktop en Mac (P1) 🎯 MVP

**Goal**: un archivo descargado de la release se instala y valida sin Java.

**Independent Test**: [quickstart.md](quickstart.md) pasos 1 a 3, y paso 5 en una Mac sin Java con el archivo descargado.

- [ ] T006 [US1] Extender `.github/workflows/release.yml`: tras compilar, `scripts/build-mcpb.sh`, `scripts/mcpb-smoke.py` con `valid/ingreso.xml` e `imp-002/retencion.xml`, `scripts/jar-sizes.sh --max-mb 60` sobre el `.mcpb`, y subirlo con su línea en `SHA256SUMS` (escrito y probado en local; falta correrlo en GitHub con un rc). El mismo armado y humo corren en `ci.yml` en cada PR
- [x] T007 [P] [US1] `scripts/build-mcpb.sh`: aceptar la arquitectura en el nombre y fallar si el `jlink` no es Temurin 25 (FR-010)
- [x] T008 [P] [US1] Registrar el runtime de Temurin y su licencia en `NOTICE` (FR-010)
- [x] T009 [US1] Sección "Instalar sin terminal" y aviso de privacidad (el reporte llega al proveedor del modelo del agente) en `README.md`, ES de México y EN (FR-009)
- [ ] T010 [US1] Probar a mano un `.mcpb` descargado (en cuarentena) en una Mac sin Java; anotar el resultado en `specs/024-instaladores/research.md`

**Checkpoint**: P1 entregable solo.

## Phase 4: US2 - Carpeta de facturas (P2)

**Goal**: pedir las facturas por nombre, sin rutas.

**Independent Test**: [quickstart.md](quickstart.md) paso 4.

- [x] T011 [US2] Pruebas de `InvoiceFolder` en `cfdi-mcp/src/test/java/dev/crisscott/cfdi/mcp/InvoiceFolderTest.java`: sin carpeta, vacía, inexistente, solo `.xml` directos, orden por fecha, tope de 200, `..`, separadores, enlace simbólico que sale (campos de [data-model.md](data-model.md) `Entrada de lista.name`, `sizeBytes`, `modified`)
- [x] T012 [US2] Crear `cfdi-mcp/src/main/java/dev/crisscott/cfdi/mcp/InvoiceFolder.java` (record inmutable; `CFDI_FOLDER` vacía o con `${...}` cuenta como no configurada)
- [x] T013 [US2] En `cfdi-mcp/src/main/java/dev/crisscott/cfdi/mcp/Tools.java`: herramienta `list_cfdi_files` y parámetro `name` de `validate_cfdi` (exactamente uno de `xml`, `path`, `name`), según [contracts/mcp-tools.md](contracts/mcp-tools.md); registrarla en `CfdiMcpServer.java` y mencionarla en `INSTRUCTIONS`
- [x] T014 [P] [US2] Pruebas de `list_cfdi_files` y `name` (mismo reporte que con `path`; errores de herramienta) en `cfdi-mcp/src/test/java/dev/crisscott/cfdi/mcp/ToolsFolderTest.java` (y la lista de herramientas en `CfdiMcpServerTest.java`)
- [x] T015 [US2] Campo `cfdi_folder` (`directory`, opcional) y `CFDI_FOLDER` en `packaging/mcpb/manifest.json`; actualizar las herramientas del manifiesto
- [x] T016 [P] [US2] Actualizar la lista de herramientas esperada en `scripts/mcp-smoke.py` y `scripts/mcpb-smoke.py`, y agregar una comprobación con `CFDI_FOLDER`
- [x] T017 [US2] Documentar la carpeta y `CFDI_FOLDER` en `README.md` (ES y EN) y avisar de que adjuntar el XML al chat puede alterarlo

## Phase 5: US3 - Windows (P3)

**Goal**: la misma experiencia en Claude Desktop para Windows.

**Independent Test**: repetir US1 y US2 en una Windows sin Java.

- [ ] T018 [US3] `scripts/build-mcpb.sh` (o un equivalente `.ps1` si bash no basta) para Windows: runtime con `java.exe` y zip que conserve los archivos; decidir y anotar en `research.md`
- [ ] T019 [P] [US3] Crear `packaging/mcpb/manifest-windows.json` (`platform_overrides`/`compatibility` para `win32`, `java.exe`)
- [ ] T020 [US3] Agregar el runner de Windows a la matriz de `.github/workflows/release.yml` con su prueba de humo
- [ ] T021 [US3] Probar a mano el paquete en una Windows sin Java y anotar el resultado en `research.md`; actualizar `README.md`

## Phase 6: Polish

- [ ] T022 [P] Notas `docs/releases/v0.10.0.md` con los contratos aditivos (herramienta, parámetro y variable)
- [ ] T023 `./mvnw verify` y un `./mvnw -B package -DskipTests` limpios
- [ ] T024 `/code-review` del diff, corregir y abrir el PR (sin atribución de IA)

## Dependencies & Execution Order

- T004 y T005 antes de T006. US1 no depende de US2.
- US2: T011 → T012 → T013 → T014; T015 y T016 después de T013.
- US3 depende de US1 (reusa el script y el workflow); T019 es independiente.
- T010 y T021 son pruebas manuales que haces tú.

## Implementation Strategy

1. MVP: Setup + Foundational + US1; publicar como `v0.10.0-rc.1` para probar la descarga real.
2. Sumar US2, luego US3, cada una con su rc.
3. Después, la spec 025.
