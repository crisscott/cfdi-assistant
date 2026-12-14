# Feature Specification: Esquema y comprobante de nómina (v0.6)

**Feature Branch**: `feat/nomina-esquema`

**Created**: 2026-12-14

**Status**: Draft

**Input**: Primera parte de v0.6: validar el complemento de nómina 1.2 contra su XSD y las reglas
del comprobante de nómina de su Matriz de errores (`NOM1` a `NOM30`).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Esquema del complemento (Priority: P1)

Quien valida un recibo de nómina recibe `XSD-003` cuando el complemento no cumple `nomina12.xsd`
(incluidas las claves de `catNomina.xsd`), en lugar del aviso `XSD-002` de "complemento no
validado".

**Independent Test**: `xsd-003/nomina-sin-curp.xml` da `XSD-003`; `valid/nomina.xml` es VÁLIDO.

**Acceptance Scenarios**:

1. **Given** un recibo de nómina correcto, **Then** VÁLIDO, sin `XSD-002`.
2. **Given** un `nomina12:Receptor` sin `Curp`, **Then** `XSD-003` en ese nodo.

---

### User Story 2 - Comprobante de nómina (Priority: P1)

Errores cuando el complemento va en un comprobante que no es N, falta en uno N, o el comprobante
no tiene los valores que fija el estándar (moneda, exportación, receptor persona física con régimen
605 y uso CN01, un concepto fijo sin hijos con los totales de la nómina, CURP del emisor según su
RFC).

**Independent Test**: un fixture por código (`NOM-001` a `NOM-011`).

### Edge Cases

- Valores que el esquema rechaza se omiten.
- Con varios conceptos (`NOM-006`) no se comparan sus importes con la nómina.
- Con varios complementos de nómina, los totales se suman.
- El RFC genérico `XAXX010101000` es válido como receptor (empleado fallecido).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `nomina12.xsd` y `catNomina.xsd` se incluyen y se compilan con el esquema del CFDI.
- **FR-002**: `NOM-001` (`NOM2`), `NOM-002` (`NOM30`).
- **FR-003**: `NOM-003` valores fijos (`NOM1`, `NOM3`, `NOM11`, `NOM12`); `NOM-004` lo que no se
  registra (`NOM4`, `NOM7`, `NOM15`, `NOM18`); `NOM-005` receptor persona física (`NOM8`).
- **FR-004**: `NOM-006` a `NOM-010`: un concepto, valores fijos, sin hijos, importes y descuento
  (`NOM13`, `NOM14`, `NOM16`, `NOM17`, `NOM19` a `NOM29`).
- **FR-005**: `NOM-011` CURP del emisor según la longitud del RFC (`NOM5`, `NOM6`).
- **FR-006**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `NOM-001` a `NOM-011`, severidad error. `XSD-003` cubre también nómina.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: `valid/nomina.xml` es VÁLIDO y los fixtures existentes no cambian.
- **SC-003**: `cobertura-nomina.md` publicado con el estado de los 109 códigos.

## Assumptions

- "Persona física" = RFC de 13 posiciones.
- La Matriz vigente es la revisión C (2021-12-29).
