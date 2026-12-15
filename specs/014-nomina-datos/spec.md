# Feature Specification: Datos, emisor y receptor de nómina (v0.6)

**Feature Branch**: `feat/nomina-datos`

**Created**: 2026-12-15

**Status**: Draft

**Input**: Segunda parte de v0.6: las validaciones de la Matriz de errores de nómina sobre los datos
generales del complemento, su emisor y su receptor (`NOM31` a `NOM68`).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Datos generales y totales (Priority: P1)

Quien emite un recibo de nómina recibe un error cuando faltan los totales, el tipo de nómina no
corresponde con la periodicidad, las fechas del periodo están invertidas o los totales no coinciden
con sus nodos.

**Independent Test**: fixtures `nom-012` a `nom-016`.

### User Story 2 - Emisor (Priority: P1)

Errores en el registro patronal según el tipo de contrato, en los datos del trabajador que exige el
registro patronal y en el origen y monto de los recursos de una entidad del SNCF.

**Independent Test**: fixtures `nom-017` a `nom-020`.

### User Story 3 - Receptor (Priority: P1)

Errores en la fecha de inicio de la relación laboral, la antigüedad, el régimen según el contrato,
la cuenta bancaria y el banco, la entidad federativa y la subcontratación.

**Independent Test**: fixtures `nom-021` a `nom-027`.

### Edge Cases

- Valores que el esquema rechaza se omiten.
- Cada complemento de nómina se revisa por separado.
- Registrar menos antigüedad que el tiempo transcurrido no es error.
- Con la relación laboral iniciada después del periodo no se revisa la antigüedad.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `NOM-012` (`NOM31`), `NOM-013` (`NOM33`, `NOM34`), `NOM-014` (`NOM35`), `NOM-015`
  (`NOM36`, `NOM38`), `NOM-016` (`NOM37`, `NOM39`, `NOM40`).
- **FR-002**: `NOM-017` (`NOM42`, `NOM43`), `NOM-018` (`NOM44`), `NOM-019` (`NOM48`, `NOM49`),
  `NOM-020` (`NOM50`).
- **FR-003**: `NOM-021` (`NOM53`), `NOM-022` (`NOM54`, `NOM55`), `NOM-023` (`NOM57`, `NOM58`),
  `NOM-024` (`NOM62`), `NOM-025` (`NOM63`, `NOM65`), `NOM-026` (`NOM66`), `NOM-027` (`NOM68`).
- **FR-004**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `NOM-012` a `NOM-027`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures válidos siguen sin hallazgos.
- **SC-003**: `cobertura-nomina.md` sin candidatos entre `NOM31` y `NOM68`.

## Assumptions

- `NOM41`, `NOM45`, `NOM46` y `NOM67` dependen de la lista de RFC del SAT (fuera de alcance).
- `NOM64` no se implementa: el SAT no publica el algoritmo del dígito de control de la CLABE.
