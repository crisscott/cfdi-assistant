# Feature Specification: Emisor, receptor y destinatarios de comercio exterior (v0.7)

**Feature Branch**: `feat/cce-domicilios`

**Created**: 2026-12-15

**Status**: Draft

**Input**: Segunda parte de v0.7: las reglas del emisor, los propietarios, el receptor y los
destinatarios del complemento de comercio exterior 2.0, con sus domicilios (`CCE122` a `CCE150`
de la Matriz, salvo `TotalUSD`).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Emisor (Priority: P1)

Errores cuando la CURP del emisor no corresponde al tipo de persona de su RFC, o su domicilio no
está en México o usa claves de estado, municipio o localidad que no corresponden.

**Independent Test**: un fixture por código (`CCE-012` a `CCE-016`).

---

### User Story 2 - Receptor, destinatarios y propietarios (Priority: P1)

Errores cuando el `NumRegIdTrib` falta, sobra, es de un domicilio en México o no cumple el
formato del país; cuando el estado no es del país o el código postal no cumple su formato; y
cuando un traslado tiene más de un destinatario.

**Independent Test**: un fixture por código (`CCE-017` a `CCE-021`).

### Edge Cases

- Lo que el XSD ya rechaza en el domicilio del emisor no se repite.
- En un país sin estados en `c_Estado` (o ZZZ) el estado y el código postal son texto libre.
- La verificación en línea del `NumRegIdTrib` y los catálogos `c_Colonia` y `c_CodigoPostal` no
  se revisan.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `CCE-012` (`CCE123`, `CCE124`), `CCE-013` (`CCE125`).
- **FR-002**: `CCE-014` (`CCE126`, `CCE139`, `CCE148`), `CCE-015` (`CCE127`, `CCE138`, `CCE147`),
  `CCE-016` (`CCE128`, `CCE137`, `CCE146`).
- **FR-003**: `CCE-017` (`CCE133`), `CCE-018` (`CCE134`, `CCE135`, `CCE143`), `CCE-019`
  (`CCE132`, `CCE135`, `CCE144`), `CCE-020` (`CCE140`, `CCE149`), `CCE-021` (`CCE142`).
- **FR-004**: Los catálogos `c_Municipio` y `c_Localidad` se incluyen como recursos, sin red.
- **FR-005**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `CCE-012` a `CCE-021`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures válidos y los de la spec 016 no cambian de hallazgos.
- **SC-003**: `cobertura-comercio-exterior.md` actualizado.

## Assumptions

- Los catálogos son los de `catCFDI_V_4_20261204.xls`.
