# Feature Specification: cfdi-core en Maven Central

**Feature Branch**: `claude/project-thread-g65jth`

**Created**: 2026-12-24

**Status**: Draft

**Input**: User description: "Agreguemos como mejora publicar la librería a Maven."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Usar el validador en otro proyecto (Priority: P1)

Una persona que programa en Java agrega el validador a su proyecto como cualquier otra dependencia, sin clonar ni compilar este repo.

**Why this priority**: es el propósito del cambio. Hoy, usar la librería exige compilarla e instalarla a mano en cada equipo.

**Independent Test**: un proyecto aparte, sin acceso al código de este repo, declara la dependencia y valida una factura correcta y una con error.

**Acceptance Scenarios**:

1. **Given** un proyecto nuevo, **When** declara la dependencia y compila, **Then** obtiene la librería y lo que necesita para funcionar sin pasos extra.
2. **Given** ese proyecto, **When** valida una factura con un error conocido, **Then** recibe el mismo código de hallazgo que con la CLI.
3. **Given** el editor de esa persona, **When** consulta una clase de la librería, **Then** puede ver su código y su documentación.

---

### User Story 2 - Publicar sin arriesgar una versión equivocada (Priority: P2)

El dueño crea la release como siempre. La librería queda preparada y revisada, pero no se publica hasta que la aprueba.

**Why this priority**: una versión publicada no se puede borrar ni corregir; solo se puede publicar otra.

**Independent Test**: revisar que el flujo termina con el paquete subido y sin publicar, y que un `rc` no sube nada.

**Acceptance Scenarios**:

1. **Given** una release final, **When** termina el flujo, **Then** el paquete espera la aprobación del dueño.
2. **Given** un tag `rc`, **When** corre el flujo, **Then** no se sube nada a Maven Central.
3. **Given** que falta la cuenta o la llave, **When** se crea una release, **Then** la release sale completa y un aviso dice qué falta.
4. **Given** un cambio que rompe el paquete, **When** se abre el PR, **Then** el CI falla antes de llegar a una release.

### Edge Cases

- La librería comparte sus facturas de prueba con los otros módulos en un archivo aparte, que incluye el certificado de prueba del SAT: ese archivo no se publica.
- El paquete incluye archivos del SAT que no están bajo la licencia MIT: debe llevar el aviso que lo aclara.
- Repetir el flujo de una versión ya publicada falla: no se puede reemplazar.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: La librería DEBE poder usarse desde Maven Central como `dev.crisscott.cfdi:cfdi-core`.
- **FR-002**: El paquete DEBE incluir el código fuente, la documentación, las firmas, las sumas y los datos que exige Maven Central.
- **FR-003**: El paquete DEBE incluir `LICENSE` y `NOTICE`.
- **FR-004**: El paquete NO DEBE incluir facturas de prueba, certificados ni los módulos de IA, CLI y MCP.
- **FR-005**: Ninguna versión DEBE publicarse sin una acción del dueño en el portal.
- **FR-006**: Los `rc` NO DEBEN subirse.
- **FR-007**: Sin los secretos, la release DEBE salir igual que hoy.
- **FR-008**: Cada PR DEBE armar y probar el paquete, sin cuenta ni secretos.
- **FR-009**: Las claves NO DEBEN quedar en el repo ni en los registros.
- **FR-010**: La configuración que hace el dueño DEBE estar documentada paso a paso, sin exponer su correo personal.

## Success Criteria *(mandatory)*

- **SC-001**: Un proyecto aparte usa la librería con solo declarar la dependencia.
- **SC-002**: La revisión automática de Maven Central acepta el paquete al primer intento.
- **SC-003**: Los archivos que ya publica cada release no cambian.

## Assumptions

- La primera versión publicada es la siguiente release (v0.11.0): el código de v0.10.0 no trae esta configuración.
- Se publica solo `cfdi-core`. El POM padre va con él porque su POM lo necesita.
- Quien usa la librería tiene Java 25, igual que el proyecto.
- Cambiar `cfdi-api` para usar la versión publicada queda fuera de esta spec.
