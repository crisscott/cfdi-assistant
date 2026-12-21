# Feature Specification: Instaladores locales de un clic

**Feature Branch**: `feat/instaladores`

**Created**: 2026-12-19

**Status**: Draft

**Input**: User description: "Instaladores locales de un clic para usar el servidor MCP del Asistente CFDI sin instalar Java ni usar la terminal. Primero un paquete .mcpb para Claude Desktop en macOS (con runtime de Java incluido y API key opcional, IA apagada sin ella); después Windows, plugins para Codex y Claude Code, Antigravity CLI y un comando de configuración. Sin servicio en internet; los CFDI no salen del equipo salvo lo que ya pase por el agente."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Instalar en Claude Desktop en Mac (Priority: P1)

Una persona que no programa descarga un solo archivo de la release, lo abre, acepta la instalación en Claude Desktop y pide validar una factura.

**Why this priority**: elimina las tres barreras de hoy (instalar Java, escoger un jar y editar un archivo de configuración) y es la prueba de que el enfoque funciona.

**Independent Test**: en una Mac sin Java instalado, instalar el archivo publicado y validar una factura de prueba desde el chat.

**Acceptance Scenarios**:

1. **Given** una Mac con Claude Desktop y sin Java, **When** la persona abre el paquete y acepta, **Then** las herramientas de validación quedan disponibles sin ningún otro paso.
2. **Given** el paquete instalado sin API key, **When** valida una factura con un error conocido, **Then** recibe el mismo veredicto y los mismos hallazgos que con la CLI, sin conexiones de red del servidor.
3. **Given** el paquete instalado, **When** la persona captura una API key en la configuración de la extensión, **Then** el reporte agrega explicaciones con las mismas reglas de privacidad de hoy.

---

### User Story 2 - Encontrar la factura sin conocer su ruta (Priority: P2)

La persona elige una sola vez la carpeta donde guarda sus facturas y después las pide por nombre ("valida la factura de la papelería").

**Why this priority**: sin esto, quien no sabe qué es una ruta acaba pegando o adjuntando el XML, y el modelo puede alterarlo al copiarlo y provocar un `SELLO-*` falso.

**Independent Test**: con una carpeta de facturas de prueba configurada, pedir "¿qué facturas tengo?" y validar una por su nombre.

**Acceptance Scenarios**:

1. **Given** una carpeta configurada, **When** la persona pide ver sus facturas, **Then** recibe los nombres y fechas de los archivos XML de esa carpeta, sin su contenido.
2. **Given** esa lista, **When** pide validar una por nombre, **Then** se valida el archivo original, byte por byte.
3. **Given** que no configuró carpeta, **When** pide ver sus facturas, **Then** recibe una explicación de cómo configurarla.

---

### User Story 3 - Instalar en Windows (Priority: P3)

La misma experiencia de las historias 1 y 2 en Claude Desktop para Windows.

**Why this priority**: es el sistema más común entre quienes manejan facturas, pero necesita una máquina de prueba distinta.

**Independent Test**: repetir la historia 1 en una Windows sin Java.

**Acceptance Scenarios**:

1. **Given** una Windows sin Java, **When** la persona abre el paquete de Windows y acepta, **Then** puede validar una factura.

---

### User Story 4 - Otras herramientas (Priority: P4)

Quien usa Codex, Claude Code o Antigravity CLI instala el asistente con una sola acción: un plugin, o un comando de configuración que detecta las herramientas presentes.

**Why this priority**: esas personas ya manejan una terminal o un catálogo de plugins y hoy tienen instrucciones en el README.

**Independent Test**: en cada herramienta, instalar en un perfil limpio y validar una factura de prueba.

**Acceptance Scenarios**:

1. **Given** una de esas herramientas sin configurar, **When** la persona instala el plugin o corre el comando, **Then** las herramientas de validación aparecen.
2. **Given** una configuración existente con otros servidores, **When** se corre el comando de configuración, **Then** los demás quedan intactos y se muestra qué cambió antes de escribir.

### Edge Cases

- La persona adjunta el XML al chat en lugar de usar la carpeta: el resultado puede diferir si el modelo altera el texto. Las instrucciones deben pedir la carpeta o la ruta.
- Carpeta vacía, sin permisos o que ya no existe.
- Un nombre que apunta fuera de la carpeta configurada (`../`, enlaces simbólicos) se rechaza.
- El sistema operativo bloquea el ejecutable incluido por no estar firmado.
- Paquete de una arquitectura abierto en otra (Apple Silicon frente a Intel).
- API key vacía o inválida: la validación sigue completa.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: La release MUST publicar un paquete instalable en Claude Desktop para macOS, con su SHA-256.
- **FR-002**: El paquete MUST funcionar sin que la persona instale Java ni otro requisito.
- **FR-003**: Sin API key, el servidor instalado MUST NOT abrir conexiones de red.
- **FR-004**: La API key MUST ser opcional, capturarse como dato sensible y activar la IA solo cuando tenga valor.
- **FR-005**: El veredicto y los hallazgos MUST ser idénticos a los de la CLI y el servidor actuales.
- **FR-006**: La persona MUST poder elegir, de forma opcional, una carpeta de facturas, y listar y validar sus XML por nombre.
- **FR-007**: El acceso por nombre MUST limitarse a la carpeta elegida.
- **FR-008**: Las herramientas actuales (`validate_cfdi`, `explain_code`) MUST seguir aceptando las mismas entradas; los cambios son solo aditivos.
- **FR-009**: El README MUST explicar en español de México e inglés cómo instalar sin terminal, y que al usar un agente el reporte (incluidos RFC y nombres) llega al proveedor del modelo de ese agente.
- **FR-010**: Los paquetes MUST incluir las licencias de lo que redistribuyen (incluido el runtime) y registrarlo en `NOTICE`.
- **FR-011**: Los jars actuales MUST seguir publicándose.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: En una Mac sin Java, de la descarga a la primera factura validada pasan menos de 5 minutos, sin abrir la terminal.
- **SC-002**: La instalación requiere como máximo 3 acciones: descargar, abrir y aceptar.
- **SC-003**: El 100 % de los fixtures de la prueba de humo da el mismo resultado desde el paquete que desde el jar.
- **SC-004**: Cada paquete pesa 60 MB o menos.

## Assumptions

- La persona ya tiene Claude Desktop y una cuenta.
- La primera entrega es para Mac con Apple Silicon; Intel se decide en el plan.
- Elegir una carpeta es la forma de resolver las rutas; una interfaz propia para arrastrar archivos queda fuera de esta spec.
- Las apps web y móviles quedan fuera: requerirían un servicio en internet.
- Firmar y notarizar el ejecutable se decide con lo que muestre el prototipo.
- El límite de 20 MB de la release sigue para los jars; los paquetes tienen el suyo (SC-004).
