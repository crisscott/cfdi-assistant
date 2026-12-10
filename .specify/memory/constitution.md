# Constitución del Asistente CFDI (cfdi-assistant)

## Core Principles

### I. Validación determinista; la IA solo explica

- El veredicto (válido o inválido) y la lista de hallazgos los produce exclusivamente código
  determinista: XSD, XSLT de la cadena original, verificación del sello y reglas del Anexo 20.
- Ningún LLM DEBE decidir si un CFDI es válido, ni agregar, quitar o modificar hallazgos.
- `cfdi-core` NO DEBE depender de ningún SDK de IA. La IA vive solo en `cfdi-ai` y es opcional.
- Sin API key ni red, la herramienta DEBE funcionar completa.
- Una prueba DEBE garantizar que el veredicto y los hallazgos son idénticos con y sin IA.

Razón: un validador fiscal solo es útil si su resultado es reproducible y auditable.

### II. Respaldo en fuentes oficiales del SAT

- Toda regla de validación DEBE respaldarse con un fragmento del texto oficial del Anexo 20 en
  `docs/anexo20/fragmentos/`, citado en la spec que la introduce. Sin fragmento, no se implementa.
- Solo se usa información pública del SAT (Anexo 20, XSD, XSLT, catálogos y CSD de prueba).
- Los recursos del SAT incluidos en el repo DEBEN registrarse en `NOTICE`.
- Cada hallazgo DEBE llevar su referencia al Anexo 20 para que el usuario pueda verificarlo.

Razón: las reglas inventadas o de memoria producen falsos positivos que erosionan la confianza.

### III. Seguridad y privacidad por defecto

- Todo parseo de XML DEBE hacerse sin DTD ni entidades externas (XXE) y con límite de tamaño.
  Cualquier `DocumentBuilderFactory`, `SAXParserFactory`, `SchemaFactory` o `TransformerFactory`
  nuevo DEBE configurarse así y tener una prueba que lo demuestre.
- En tiempo de ejecución no hay acceso a red, salvo la API de Claude cuando la IA está activa.
  Los XSD y XSLT DEBEN resolverse contra copias locales.
- Al LLM solo se envían hallazgos y fragmentos del nodo afectado, NUNCA el CFDI completo.
- Ningún RFC, nombre, CFDI ni certificado real DEBE aparecer en el repo, en pruebas ni en
  ejemplos: solo datos ficticios y CSD de prueba del SAT.
- NO DEBE usarse código, nombres internos ni datos de empleadores actuales o anteriores del autor,
  ni publicarse sus datos personales de contacto o ubicación.

Razón: los CFDI contienen datos fiscales sensibles y el XML es una superficie de ataque conocida.

### IV. Cada hallazgo con su prueba

- Cada código de hallazgo DEBE tener al menos un fixture que lo provoca y una prueba que lo
  verifica. Una regla nueva llega con su prueba en el mismo PR.
- `./mvnw verify` (compilación con `-Werror` y pruebas) DEBE pasar antes de cada commit y el CI
  DEBE estar en verde antes de fusionar.
- Los cambios se implementan en partes pequeñas, verificando tras cada una.

Razón: las reglas fiscales tienen muchos casos borde; sin un fixture por hallazgo, una regresión
pasa inadvertida.

### V. Contratos estables

- Los códigos de hallazgo (`XSD-001`, `SELLO-002`…) son estables: NO DEBEN renumerarse ni
  reutilizarse.
- El reporte JSON lleva `schemaVersion`; un cambio incompatible DEBE subir esa versión.
- Los mensajes de los hallazgos viven en archivos de recursos ES y EN, no en el código. Todo texto
  en español visible al usuario se escribe en español de México.
- La salida de la CLI (códigos de salida, formatos `text` y `json`) y las herramientas del
  servidor MCP son contratos públicos: un cambio incompatible se documenta en la spec y en las
  notas de la release.

Razón: scripts, CI y agentes dependen de estos identificadores y formatos.

## Restricciones técnicas

- Java 25 LTS con Maven multi-módulo; se usa siempre el wrapper `./mvnw`.
- Módulos: `cfdi-core` (validación), `cfdi-ai` (IA opcional), `cfdi-cli` (picocli) y
  `cfdi-mcp` (SDK oficial de MCP para Java). Paquete base `dev.crisscott.cfdi`.
- Saxon-HE para XSLT 2.0, JAXP para XSD, `java.security` para el sello, Jackson 3
  (`tools.jackson`) para JSON, JUnit Jupiter y AssertJ para pruebas.
- Dependencias: la lista acordada está en `docs/specs/mvp.md` §6. Agregar cualquier otra,
  incluidos plugins de Maven, requiere aprobación previa del mantenedor.
- Toda dependencia y plugin DEBE tener versión fija, con 7 días o más de publicada, y NO DEBE ser
  `SNAPSHOT`, `beta`, `rc` ni `milestone` de terceros.
- Diseño: se prefieren `record` y clases inmutables; sin estado global.
- Licencia MIT.

## Flujo de desarrollo

- `main` es estable. Cada cambio va en una rama `feat/`, `fix/`, `chore/` o `docs/` que sale de
  `main` y vuelve por PR. NUNCA se hace commit ni push directo a `main`.
- Los cambios grandes siguen GitHub Spec Kit: `specs/NNN-<tema>/` con `spec.md`, `plan.md` y
  `tasks.md`, en el orden specify → clarify (opcional) → plan → tasks → analyze → implement.
  Las correcciones pequeñas y acotadas van directo en su rama y PR, sin spec.
- Antes de abrir o fusionar un PR, el diff se revisa con un agente (`/code-review` o `/review`).
- Commits con Conventional Commits, consistentes en idioma dentro de un PR.
- Los commits NO llevan trailers `Co-Authored-By:` de agentes y las descripciones de PR NO llevan
  líneas de atribución a herramientas de IA.
- Idioma: código, identificadores y comentarios en inglés; textos para el usuario en ES y EN.

## Governance

- Esta constitución manda sobre cualquier otra guía del proyecto, incluido `AGENTS.md`. Si una
  guía la contradice, gana la constitución y se corrige la guía en el mismo PR o en uno inmediato.
- `AGENTS.md` es la guía operativa para agentes en tiempo de desarrollo; `CLAUDE.md` solo la
  importa.
- Enmiendas: se proponen por PR en una rama `docs/`, explicando el motivo, y las aprueba el
  mantenedor. El PR actualiza la versión y la fecha de última enmienda.
- Versionado semántico: MAJOR al quitar o redefinir un principio de forma incompatible; MINOR al
  agregar un principio o sección, o ampliar materialmente una guía; PATCH para aclaraciones y
  redacción.
- Cumplimiento: cada `plan.md` pasa el "Constitution Check" antes de implementar, y cada revisión
  de PR verifica estos principios. Una excepción DEBE justificarse por escrito en el plan.

**Version**: 1.0.0 | **Ratified**: 2026-12-10 | **Last Amended**: 2026-12-10
