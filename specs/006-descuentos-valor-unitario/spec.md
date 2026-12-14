# Feature Specification: Descuentos y ValorUnitario (v0.3)

**Feature Branch**: `feat/rules-descuentos-valor-unitario`

**Created**: 2026-12-14

**Status**: Draft

**Input**: Últimos candidatos directos de `docs/anexo20/cobertura.md`: descuentos (`CFDI40110`,
`40168`, `40169`) y `ValorUnitario` mayor que cero (`40166`, `40197`).

## User Scenarios & Testing *(mandatory)*

Un descuento no puede ser mayor que lo que descuenta ni escribirse con más decimales que el
importe del concepto, y un concepto de venta no puede tener precio cero. El XSD solo exige que los
importes no sean negativos.

### User Story 1 - Descuentos fuera de límite (Priority: P1)

Quien valida un CFDI recibe un error cuando un descuento excede su importe o usa más decimales.

**Why this priority**: un descuento mayor al importe deja una base negativa; el SAT lo rechaza.

**Independent Test**: un fixture por regla.

**Acceptance Scenarios**:

1. **Given** un `Descuento` del comprobante mayor que el `SubTotal`, **When** se valida, **Then**
   aparece un error que corresponde a `CFDI40110`.
2. **Given** un `Descuento` de concepto con más decimales que su `Importe`, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI40168`.
3. **Given** un `Descuento` de concepto mayor que su `Importe`, **When** se valida, **Then**
   aparece un error que corresponde a `CFDI40169`.

---

### User Story 2 - Precio cero (Priority: P2)

Quien valida un CFDI de ingreso, egreso o nómina recibe un error por cada concepto o parte con
`ValorUnitario` cero.

**Why this priority**: un concepto sin precio suele ser un error de captura.

**Independent Test**: un fixture por regla; el traslado válido (precio permitido en cero) no
cambia.

**Acceptance Scenarios**:

1. **Given** un comprobante I, E o N con un concepto de `ValorUnitario` 0, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI40166`; en T o P, no.
2. **Given** una `Parte` con `ValorUnitario` 0, **When** se valida, **Then** aparece un error que
   corresponde a `CFDI40197`.

### Edge Cases

- Valores que el XSD rechaza (texto, negativos) se omiten.
- Se compara por valor: `Descuento` `501.0` contra `Importe` `501.00` es igual, no mayor.
- Los decimales de `CFDI40168` son los escritos: `50.100` contra `501.00` tiene 3 contra 2.
- Una `Parte` sin `ValorUnitario` (es opcional) no se revisa.
- Un `Descuento` del comprobante mayor que el `SubTotal` siempre viene con otro hallazgo: o no
  coincide con la suma de los conceptos (`TOTAL-003`) o algún concepto excede su importe
  (`TOTAL-008`).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Error cuando el `Descuento` del comprobante es mayor que su `SubTotal`
  (`CFDI40110`).
- **FR-002**: Error por cada concepto cuyo `Descuento` tiene más decimales escritos que su
  `Importe` (`CFDI40168`).
- **FR-003**: Error por cada concepto cuyo `Descuento` es mayor que su `Importe` (`CFDI40169`).
- **FR-004**: Error por cada concepto con `ValorUnitario` igual a cero cuando `TipoDeComprobante`
  es I, E o N (`CFDI40166`).
- **FR-005**: Error por cada `Parte` con `ValorUnitario` igual a cero (`CFDI40197`).
- **FR-006**: Cada código nuevo tiene mensaje y referencia ES/EN, fixture y prueba.
- **FR-007**: Cada regla se respalda con un fragmento en `docs/anexo20/fragmentos/`.

### Key Entities

- **Comprobante**: `Descuento`, `SubTotal`, `TipoDeComprobante`.
- **Concepto**: `Descuento`, `Importe`, `ValorUnitario`; **Parte**: `ValorUnitario`.
- **Hallazgos nuevos**: `TOTAL-006` a `TOTAL-010`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures existentes producen los mismos hallazgos.
- **SC-003**: Ningún valor que el XSD rechaza produce un hallazgo nuevo.
- **SC-004**: `cobertura.md` marca como "Cubierto" los 5 códigos de la Matriz de este grupo.

## Assumptions

- Fuentes: Anexo 20 (2022) págs. 71, 76 y 80, y Matriz de errores (2026-03-25).
- Los códigos siguen la familia `TOTAL-*` (importes del comprobante y de los conceptos).
