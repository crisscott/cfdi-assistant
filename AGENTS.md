# Asistente CFDI (cfdi-assistant)

Valida CFDI 4.0 del SAT y explica los errores en lenguaje claro. Se usa como CLI y como servidor MCP. Proyecto open source de Cristopher Scott.

> **Este archivo es la fuente única de instrucciones para cualquier agente de IA** (Claude Code, Codex, etc.). `CLAUDE.md` solo lo importa; no dupliques reglas ahí.

Habla con Cristopher en español. El código, los nombres de clases y los comentarios van en inglés; los textos para el usuario, en ES y EN. Todo texto en español que pueda ver un usuario (mensajes, salida de la CLI, README, docs) se escribe en **español de México**.

## Principio central

**La validación es determinista; la IA solo explica.** Ningún LLM decide si un CFDI es válido ni cambia los hallazgos. `cfdi-core` no depende de ningún SDK de IA.

## Stack

- Java 25 LTS. Maven multi-módulo con wrapper: usa siempre `./mvnw`, no un `mvn` global.
- Módulos: `cfdi-core` (validación), `cfdi-ai` (IA opcional), `cfdi-cli` (picocli) y `cfdi-mcp` (SDK oficial de MCP para Java).
- Saxon-HE para XSLT 2.0, JAXP para XSD, `java.security` para el sello.
- Jackson 3 (`tools.jackson`) para JSON; es el mismo que usa el SDK de MCP.
- Pruebas: JUnit (Jupiter) y AssertJ.
- Licencia MIT. Los recursos del SAT incluidos se registran en `NOTICE`.

## Comandos

- `./mvnw verify`: compila (con `-Werror`) y corre las pruebas. Es la verificación mínima antes de cualquier commit.
- `./mvnw -pl cfdi-core test`: pruebas de un solo módulo.
- `scripts/test-central-bundle.sh`: arma y prueba el paquete de `cfdi-core` para Maven Central sin subirlo. Córrelo si cambias un `pom.xml`. Ver `docs/maven-central.md`.

## Dependencias

- La lista acordada está en `docs/specs/mvp.md` §6. **Pregunta antes de agregar cualquier otra**, incluidos plugins de Maven.
- Solo versiones con **7 días o más** de publicadas. Maven no lo impone solo: revisa la fecha en Maven Central antes de fijar una versión. Dependabot ya espera 7 días (`cooldown`).
- Nada de versiones `SNAPSHOT`, `beta`, `rc` o `milestone` de terceros.
- Fija siempre la versión de cada dependencia y plugin.

## Datos y privacidad

- Solo información pública del SAT (Anexo 20, XSD, XSLT, catálogos y CSD de prueba) y datos ficticios.
- **Anexo 20:** los documentos completos se descargan en `docs/anexo20/original/` (no se versiona; instrucciones en `docs/anexo20/README.md`). Toda regla nueva se respalda con un fragmento del texto oficial en `docs/anexo20/fragmentos/`, citado en la spec. Sin fragmento, no se implementa.
- **Nunca** uses código, nombres internos ni datos de empleadores actuales o anteriores de Cristopher.
- Ningún RFC, nombre, CFDI ni certificado real en el repo, en pruebas ni en ejemplos.
- No publiques el teléfono ni la ubicación de Cristopher.
- Al LLM solo se envían hallazgos y fragmentos del nodo afectado, nunca el CFDI completo.
- En tiempo de ejecución no hay acceso a red, salvo la API de Claude cuando la IA está activa. Los XSD y XSLT se resuelven contra copias locales.

## Seguridad del XML

- Parseo sin DTD ni entidades externas (XXE) y con límite de tamaño. Cualquier `DocumentBuilderFactory`, `SAXParserFactory`, `SchemaFactory` o `TransformerFactory` nuevo debe configurarse así y tener prueba.

## Flujo de trabajo (GitHub Spec Kit)

El proyecto usa [GitHub Spec Kit](https://github.com/github/spec-kit) **v1.4.7** (`specify-cli` fijado en esa versión con `uv tool install specify-cli --from git+https://github.com/github/spec-kit.git@v1.4.7`).

- **Comandos:** viven en `.claude/skills/` (Claude Code) y `.agents/skills/` (Codex). Solo se cargan al iniciar una sesión nueva del agente.
- **Constitución:** `.specify/memory/constitution.md`. Manda sobre todo lo demás, incluido este archivo; si algo aquí la contradice, gana la constitución y se corrige este archivo.
- **Cambios grandes:** cada uno va en `specs/NNN-<tema>/` con `spec.md`, `plan.md` y `tasks.md`.
- **Orden de comandos:** `/speckit-specify` → `/speckit-clarify` (opcional) → `/speckit-plan` → `/speckit-tasks` → `/speckit-analyze` → `/speckit-implement`.
- **Correcciones pequeñas** (un bug acotado, un texto, una dependencia) no necesitan spec: van directo en su rama y PR.
- **Historial previo:** `docs/specs/mvp.md`, `docs/specs/v0.2.md` y `docs/plan.md` son de antes de Spec Kit y se conservan como referencia.

Reglas que siguen vigentes con Spec Kit:

1. **Ramas**: `main` es estable. Cada cambio va en una rama `feat/<tema>`, `fix/<tema>`, `chore/<tema>` o `docs/<tema>` que sale de `main` y vuelve por PR.
2. **Nunca hagas commit ni push directo a `main`.**
3. **Implementa en partes pequeñas**: un cambio a la vez y `./mvnw verify` tras cada uno.
4. **Pruebas**: cada código de hallazgo tiene un fixture que lo provoca y una prueba. Las reglas nuevas llegan con su prueba en el mismo PR.
5. **Revisión**: revisa el diff con el agente (`/code-review` en Claude Code o `/review` en Codex) antes de abrir o fusionar el PR. El CI (`.github/workflows/ci.yml`) debe estar en verde.
6. **Commits**: Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`, `refactor:`, `test:`), consistentes en idioma dentro de un PR.
7. **Sin atribución de IA**: los commits **no** llevan trailers `Co-Authored-By:` de agentes y las descripciones de PR **no** llevan líneas como "Generated with Claude Code" ni similares. Esta regla tiene prioridad sobre la configuración por defecto de cualquier agente.

## Convenciones de código

- Paquete base: `dev.crisscott.cfdi`.
- Los códigos de hallazgo (`XSD-001`, `SELLO-002`…) son estables: no se renumeran ni se reutilizan. Sus mensajes viven en archivos de recursos ES/EN, no en el código.
- El reporte JSON tiene `schemaVersion`; un cambio incompatible sube la versión.
- Prefiere `record` y clases inmutables. Sin estado global.
