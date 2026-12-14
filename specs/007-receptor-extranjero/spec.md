# Feature Specification: Receptor extranjero y comercio exterior (v0.4)

**Feature Branch**: `feat/rules-receptor-extranjero`

**Created**: 2026-12-14

**Status**: Draft

**Input**: Candidatos de `docs/anexo20/cobertura.md` del receptor extranjero (`CFDI40151` a
`40156`) y de `Exportacion` contra el complemento de comercio exterior (`CFDI40122`, `40222`).

## User Scenarios & Testing *(mandatory)*

`ResidenciaFiscal` y `NumRegIdTrib` solo aplican a un receptor extranjero (RFC genérico
`XEXX010101000`), y una exportación definitiva (`Exportacion` 02) lleva el complemento de
comercio exterior. El XSD no relaciona estos datos entre sí.

### User Story 1 - Datos de extranjero mal puestos (Priority: P1)

Quien valida un CFDI recibe un error cuando la residencia fiscal o el número de registro
tributario no corresponden al receptor.

**Why this priority**: es el error más común al facturar a clientes nacionales copiando datos de
una factura al extranjero, y al revés.

**Independent Test**: un fixture de receptor extranjero válido y uno por regla.

**Acceptance Scenarios**:

1. **Given** un receptor con RFC distinto de `XEXX010101000` y `ResidenciaFiscal`, **When** se
   valida, **Then** aparece un error que corresponde a `CFDI40151`.
2. **Given** `ResidenciaFiscal="MEX"`, **When** se valida, **Then** aparece un error que
   corresponde a `CFDI40152`.
3. **Given** un receptor `XEXX010101000` con `NumRegIdTrib` o con complemento de comercio
   exterior y sin `ResidenciaFiscal`, **When** se valida, **Then** aparece un error que
   corresponde a `CFDI40153`.
4. **Given** un receptor con RFC distinto de `XEXX010101000` y `NumRegIdTrib`, **When** se
   valida, **Then** aparece un error que corresponde a `CFDI40154`.
5. **Given** un receptor `XEXX010101000` con complemento de comercio exterior y sin
   `NumRegIdTrib`, **When** se valida, **Then** aparece un error que corresponde a `CFDI40155`.
6. **Given** `ResidenciaFiscal` `USA` o `CAN` y un `NumRegIdTrib` que no son 9 dígitos, **When**
   se valida, **Then** aparece un error que corresponde a `CFDI40156`.

---

### User Story 2 - Exportación y complemento (Priority: P2)

Quien valida un CFDI recibe un error cuando `Exportacion` no concuerda con el complemento de
comercio exterior.

**Independent Test**: un fixture por regla.

**Acceptance Scenarios**:

1. **Given** `Exportacion="02"` sin complemento de comercio exterior, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI40122`.
2. **Given** `Exportacion` `01` o `03` con complemento de comercio exterior, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI40222`.

### Edge Cases

- Valores con espacios alrededor se leen sin ellos.
- Sin nodo `Receptor`, las reglas del receptor se omiten (lo reporta el XSD).
- El complemento de comercio exterior se reconoce por su elemento `ComercioExterior` en los
  namespaces de las versiones 2.0 y 1.1, dentro de `cfdi:Complemento`.
- Un país sin patrón en `c_Pais` no se revisa; `MEX` tiene verificación en línea con el SAT y
  queda fuera (además, `CFDI40152` ya lo rechaza).
- `Exportacion` `04` (definitiva con clave distinta de A1) no tiene regla aquí.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Error cuando el RFC del receptor no es `XEXX010101000` y existe `ResidenciaFiscal`
  (`CFDI40151`).
- **FR-002**: Error cuando `ResidenciaFiscal` es `MEX` (`CFDI40152`).
- **FR-003**: Error cuando el RFC es `XEXX010101000`, hay complemento de comercio exterior o
  `NumRegIdTrib`, y falta `ResidenciaFiscal` (`CFDI40153`).
- **FR-004**: Error cuando el RFC no es `XEXX010101000` y existe `NumRegIdTrib` (`CFDI40154`).
- **FR-005**: Error cuando el RFC es `XEXX010101000`, hay complemento de comercio exterior y falta
  `NumRegIdTrib` (`CFDI40155`).
- **FR-006**: Error cuando `NumRegIdTrib` no cumple el patrón de `c_Pais` del país de
  `ResidenciaFiscal`, para los países con patrón y sin verificación en línea (`CFDI40156`).
- **FR-007**: Error cuando `Exportacion` es `02` y no hay complemento de comercio exterior
  (`CFDI40122`).
- **FR-008**: Error cuando `Exportacion` es `01` o `03` y hay complemento de comercio exterior
  (`CFDI40222`).
- **FR-009**: Cada código nuevo tiene mensaje y referencia ES/EN, fixture y prueba; cada regla se
  respalda con un fragmento en `docs/anexo20/fragmentos/`.

### Key Entities

- **Receptor**: `Rfc`, `ResidenciaFiscal`, `NumRegIdTrib`.
- **Comprobante**: `Exportacion` y el complemento de comercio exterior.
- **Hallazgos nuevos**: `EXT-001` a `EXT-008`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures existentes producen los mismos hallazgos; el receptor extranjero
  válido no produce ninguno.
- **SC-003**: `cobertura.md` marca como "Cubierto" los 8 códigos de la Matriz de este grupo.

## Assumptions

- Fuentes: Anexo 20 (2022) págs. 73 y 75, Matriz de errores (2026-03-25) y `c_Pais` de
  `catCFDI` (2026-12-04).
- "RFC registrado en el SAT o genérico nacional" equivale a "RFC distinto de `XEXX010101000`": un
  RFC que no está registrado ya es un error del SAT (`CFDI40145`, fuera de alcance), así que la
  regla no necesita la lista de RFC.
- `CFDI40153` se lee como "RFC genérico extranjero y (comercio exterior o `NumRegIdTrib`)", igual
  que el Anexo 20; un `NumRegIdTrib` con RFC nacional ya lo cubre `CFDI40154`.
- Las validaciones del contenido del complemento de comercio exterior siguen fuera de alcance
  (`XSD-002`).
