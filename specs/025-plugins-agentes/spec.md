# Feature Specification: Plugins para Codex y Claude Code

**Feature Branch**: `feat/plugins`

**Created**: 2026-12-22

**Status**: Draft

**Input**: User description: "Plugins para Codex y Claude Code que instalan el servidor MCP del Asistente CFDI con una sola acción desde el propio agente, sin editar archivos de configuración ni escribir la configuración del servidor a mano. Historia 4 de la spec 024 (specs/024-instaladores), que quedó fuera de ese alcance. La persona debe poder validar una factura (por carpeta, ruta o nombre) y pedir la explicación de un código de hallazgo; la API key es opcional y sin ella la IA queda apagada y no hay conexiones de red. Se debe resolver cómo el plugin consigue el servidor sin que la persona instale Java a mano, que el reporte llega al proveedor del modelo del agente (aclararlo en el README), y que se pueda probar en un perfil limpio de cada herramienta. Antigravity CLI y el comando cfdi setup quedan fuera de esta spec."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Instalar en Claude Code (Priority: P1)

Una persona que usa Claude Code agrega el catálogo del proyecto y instala el plugin con una sola acción desde el propio agente. Después le pide validar una factura.

**Why this priority**: Claude Code ya admite plugins con servidor MCP incluido y es la herramienta donde hoy la persona más tropieza con la configuración manual; sirve de prueba del enfoque para Codex.

**Independent Test**: en un perfil limpio de Claude Code, sin Java y sin configuración previa del asistente, instalar el plugin y validar una factura de prueba.

**Acceptance Scenarios**:

1. **Given** un perfil limpio de Claude Code sin Java, **When** la persona instala el plugin, **Then** las herramientas de validación quedan disponibles sin editar ningún archivo.
2. **Given** el plugin instalado sin API key, **When** valida una factura con un error conocido, **Then** recibe el mismo veredicto y los mismos hallazgos que con la CLI, sin conexiones de red del servidor.
3. **Given** el plugin instalado, **When** la persona captura una API key, **Then** el reporte agrega explicaciones con las mismas reglas de privacidad de hoy.

---

### User Story 2 - Instalar en Codex (Priority: P2)

La misma experiencia de la historia 1 en Codex.

**Why this priority**: es la otra herramienta con instalación por plugin; depende de lo aprendido en la historia 1 y de una máquina de prueba con Codex.

**Independent Test**: repetir la historia 1 en un perfil limpio de Codex, sin Java.

**Acceptance Scenarios**:

1. **Given** un perfil limpio de Codex sin Java, **When** la persona instala el plugin, **Then** las herramientas de validación quedan disponibles sin editar ningún archivo.
2. **Given** el plugin instalado, **When** pide validar una factura, **Then** recibe el mismo reporte que en Claude Code.

---

### User Story 3 - Encontrar la factura sin conocer su ruta (Priority: P3)

La persona indica una sola vez la carpeta donde guarda sus facturas y después las pide por nombre ("valida la factura de marzo").

**Why this priority**: quien adjunta o pega el XML en el chat arriesga que el modelo lo altere y que el sello deje de coincidir. La carpeta ya existe en el paquete de Claude Desktop (spec 024); aquí se vuelve configurable desde el plugin.

**Independent Test**: con una carpeta de facturas de prueba, pedir "¿qué facturas tengo?" y validar una por su nombre, en cada herramienta.

**Acceptance Scenarios**:

1. **Given** una carpeta configurada, **When** la persona pide ver sus facturas, **Then** recibe los nombres y fechas de los archivos XML de esa carpeta, sin su contenido.
2. **Given** esa lista, **When** pide validar una por nombre, **Then** se valida el archivo original, byte por byte.
3. **Given** que no configuró carpeta, **When** pide ver sus facturas, **Then** recibe una explicación de cómo configurarla.

---

### User Story 4 - Entender el hallazgo (Priority: P4)

Después de una validación, la persona pregunta qué significa un código de hallazgo y qué hacer para corregirlo.

**Why this priority**: ya funciona con el servidor; solo debe quedar disponible y bien descrita en cada plugin.

**Independent Test**: pedir la explicación de un código conocido en cada herramienta.

**Acceptance Scenarios**:

1. **Given** el plugin instalado, **When** la persona pregunta por un código como `TOTAL-004`, **Then** recibe su descripción en español de México.

---

---

### User Story 5 - Paquete del servidor para Linux (Priority: P3)

Quien usa Claude Code o Codex en Linux obtiene el servidor autocontenido de la release, igual que en macOS y Windows, para que el plugin funcione sin instalar Java.

**Why this priority**: sin él, el plugin no cubre Linux, donde se concentra buena parte de quienes usan estas herramientas; además es el mismo servidor que ya publican los paquetes de Mac y Windows, solo para otro sistema.

**Independent Test**: en una Linux sin Java, descargar el paquete publicado, ejecutarlo y validar una factura de prueba; en CI, la release lo arma y lo prueba desempacado, sin el Java del sistema.

**Acceptance Scenarios**:

1. **Given** una Linux de 64 bits sin Java, **When** se ejecuta el servidor del paquete, **Then** valida una factura con el mismo veredicto y hallazgos que la CLI.
2. **Given** una release, **When** termina el armado, **Then** el paquete de Linux aparece con su SHA-256 junto a los de Mac y Windows y pesa 60 MB o menos.
3. **Given** el paquete desempacado, **When** corre la prueba de humo, **Then** usa el Java incluido y no el del sistema, con la carpeta de facturas y sin API key.

### Edge Cases

- La persona adjunta el XML al chat en lugar de usar la carpeta o la ruta: el resultado puede diferir si el modelo altera el texto. Las instrucciones del plugin deben pedir la carpeta o la ruta.
- Sistema operativo o arquitectura que el plugin no cubre: debe avisar con claridad en lugar de fallar en silencio, y remitir a la instalación manual del README.
- Sin conexión a internet al instalar, si la instalación necesita obtener el servidor.
- El servidor obtenido no coincide con su suma de verificación publicada.
- Carpeta vacía, sin permisos o que ya no existe; un nombre que sale de la carpeta (`../`, enlaces simbólicos) se rechaza.
- API key vacía o inválida: la validación sigue completa.
- Actualizar el plugin a una versión nueva con el servidor ya instalado.
- Perfil con otros servidores o plugins ya configurados: no se modifican.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El proyecto MUST publicar un catálogo de plugins que permita instalar el asistente en Claude Code con una sola acción desde el agente.
- **FR-002**: El proyecto MUST publicar un catálogo de plugins que permita instalar el asistente en Codex con una sola acción desde el agente.
- **FR-003**: Instalar el plugin MUST NOT exigir que la persona instale Java ni edite archivos de configuración.
- **FR-004**: El plugin MUST ofrecer las mismas tres herramientas que el servidor: validar un CFDI (por carpeta, ruta o nombre), listar las facturas de la carpeta y explicar un código de hallazgo.
- **FR-005**: El servidor que usa el plugin MUST ser el mismo que publica la release, con la versión indicada por el plugin, y MUST verificarse contra la suma de verificación publicada antes de ejecutarse.
- **FR-006**: Sin API key, el servidor del plugin MUST NOT abrir conexiones de red al validar, y el veredicto y los hallazgos MUST ser idénticos a los de la CLI.
- **FR-007**: La API key MUST ser opcional, tratarse como dato sensible y activar la IA solo cuando tenga valor.
- **FR-008**: La carpeta de facturas MUST ser opcional y configurable sin editar archivos; pedir un archivo por nombre MUST limitarse a los `.xml` de esa carpeta.
- **FR-009**: Cada plugin MUST incluir instrucciones breves para el agente que le indiquen preferir la carpeta o la ruta sobre pegar el XML, y explicar el hallazgo sin cambiar el veredicto.
- **FR-010**: El README MUST explicar cómo instalar cada plugin y MUST aclarar que, cuando un agente llama a la herramienta, el reporte (con RFC y nombres) llega al proveedor del modelo de ese agente.
- **FR-011**: Instalar o actualizar el plugin MUST NOT modificar la configuración de otros servidores o plugins de la persona.
- **FR-012**: En un sistema que el plugin no cubre, MUST mostrar un mensaje claro en español de México y remitir a la instalación manual.
- **FR-013**: Cada release MUST verificar en CI que el contenido de los plugins es válido y coincide con la versión publicada.
- **FR-014**: Cada release MUST publicar el servidor autocontenido para Linux de 64 bits, con su SHA-256, junto a los de macOS y Windows, y MUST probarlo desempacado sin el Java del sistema antes de publicarlo.
- **FR-015**: El paquete de Linux MUST pesar 60 MB o menos y respetar la misma licencia y avisos (`NOTICE`) que los demás.

### Key Entities

- **Plugin**: paquete instalable en una herramienta (Claude Code o Codex) que declara el servidor, sus parámetros opcionales y las instrucciones para el agente.
- **Catálogo de plugins**: lista publicada por el proyecto desde la que la herramienta descubre e instala el plugin.
- **Servidor autocontenido**: el servidor de la release con todo lo que necesita para ejecutarse, el mismo que usan los paquetes de Claude Desktop.
- **Carpeta de facturas**: la carpeta opcional que la persona configura y de la que se leen los `.xml` por nombre.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Una persona con un perfil limpio de Claude Code o de Codex, sin Java, instala el plugin y valida una factura de prueba en 5 minutos o menos, sin editar archivos.
- **SC-002**: El mismo CFDI produce el mismo veredicto y los mismos códigos de hallazgo con el plugin de cada herramienta que con la CLI, en el 100 % de los casos de prueba.
- **SC-003**: Sin API key, una validación completa no genera ninguna conexión de red del servidor.
- **SC-004**: El 100 % de los intentos de leer fuera de la carpeta por nombre (`../`, enlaces simbólicos, rutas absolutas) se rechazan.
- **SC-005**: El README permite a una persona que no conoce el proyecto instalar el plugin de su herramienta sin ayuda y le deja claro a quién llega el reporte.
- **SC-006**: Cada release publica los plugins con la versión del servidor que corresponde, comprobado en CI antes de publicar.
- **SC-007**: En una Linux de 64 bits sin Java, el servidor del paquete valida una factura de prueba con el mismo veredicto que la CLI, y la release lo publica con su SHA-256.

## Assumptions

- Las herramientas cubiertas son Claude Code y Codex, con su mecanismo de plugins y catálogos; Antigravity CLI y el comando de configuración `cfdi setup` quedan fuera y se tratarán en otra spec.
- Los sistemas cubiertos son macOS con chip Apple, Windows de 64 bits (paquetes de la spec 024) y Linux de 64 bits (historia 5, en esta spec). Mac con Intel y Linux ARM usan la instalación manual del README hasta que se agreguen.
- El paquete de Linux es el mismo servidor con su Java recortado y no se instala en ninguna aplicación de escritorio: lo usan los plugins y quien lo ejecute a mano.
- El plugin consigue el servidor autocontenido de la release del proyecto (el mismo que usan los paquetes de Claude Desktop), por lo que la persona no instala Java. El mecanismo exacto (incluido en el plugin o descargado en el primer uso, con su suma de verificación) se decide en el plan.
- Si el servidor se descarga, esa descarga ocurre una sola vez y solo contra la release del proyecto; el servidor ya instalado sigue sin acceso a red salvo la API de Claude cuando la IA está activa.
- Los plugins se distribuyen desde este repositorio; no se publica nada en tiendas externas en esta spec.
- No se firma ni notariza el servidor; en macOS y Windows el sistema puede pedir una confirmación la primera vez, y se documenta.
- El servidor, sus herramientas y su reporte JSON no cambian: esta spec solo agrega cómo se instalan.
