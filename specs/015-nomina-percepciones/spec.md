# Feature Specification: Percepciones, deducciones y otros pagos de nómina (v0.6)

**Feature Branch**: `feat/nomina-percepciones`

**Created**: 2026-12-15

**Status**: Draft

**Input**: Tercera parte de v0.6: el resto de la Matriz de errores de nómina (`NOM69` a `NOM108`):
percepciones, deducciones, otros pagos e incapacidades.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Percepciones (Priority: P1)

Errores cuando los totales de percepciones no cuadran con cada percepción, una percepción es cero,
faltan o sobran los nodos y totales que pide cada tipo (separación, jubilación, acciones, horas
extra) o la jubilación mezcla una exhibición con parcialidades.

**Independent Test**: fixtures `nom-028` a `nom-034`.

### User Story 2 - Deducciones e incapacidades (Priority: P1)

Errores cuando una incapacidad no tiene su nodo o no cuadra, cuando el ISR retenido no es la suma
de las deducciones 002 o cuando una deducción es cero.

**Independent Test**: fixtures `nom-035` a `nom-038`.

### User Story 3 - Otros pagos (Priority: P1)

Errores en los nodos que pide cada otro pago, importes en cero, compensaciones de saldos a favor,
el subsidio según el régimen y el subsidio pagado contra el causado.

**Independent Test**: fixtures `nom-039` a `nom-044`.

### Edge Cases

- Valores que el esquema rechaza se omiten.
- Cada complemento de nómina se revisa por separado.
- Un mismo hallazgo que piden dos reglas de la Matriz se reporta una sola vez.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `NOM-028` (`NOM70` a `NOM74`), `NOM-029` (`NOM69`), `NOM-030` (`NOM75`), `NOM-031`
  (`NOM77` a `NOM79`), `NOM-032` (`NOM80`, `NOM81`, `NOM89`, `NOM90`), `NOM-033` (`NOM82`,
  `NOM83`), `NOM-034` (`NOM84`, `NOM85`).
- **FR-002**: `NOM-035` (`NOM86`, `NOM94`), `NOM-036` (`NOM87`, `NOM95`), `NOM-037` (`NOM91`,
  `NOM92`), `NOM-038` (`NOM96`).
- **FR-003**: `NOM-039` (`NOM98`, `NOM99`), `NOM-040` (`NOM100`), `NOM-041` (`NOM102`), `NOM-042`
  (`NOM103`), `NOM-043` (`NOM105`, `NOM106`), `NOM-044` (`NOM107`).
- **FR-004**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `NOM-028` a `NOM-044`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures válidos siguen sin hallazgos.
- **SC-003**: `cobertura-nomina.md` sin candidatos.

## Assumptions

- `NOM101` y `NOM108` (límites del subsidio) quedan fuera de alcance: dependen del decreto vigente.
