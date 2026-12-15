# Feature Specification: Mercancías de comercio exterior (v0.7)

**Feature Branch**: `feat/cce-mercancias`

**Created**: 2026-12-15

**Status**: Draft

**Input**: Tercera parte de v0.7: las reglas de las mercancías del complemento de comercio
exterior 2.0 y su relación con los conceptos y con `TotalUSD` (`CCE122` y `CCE151` a `CCE172`
de la Matriz).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Conceptos y mercancías (Priority: P1)

Errores cuando un concepto no tiene `NoIdentificacion`, una mercancía no corresponde a ningún
concepto o se repite, o, en un traslado sin `CantidadAduana`, el concepto no trae cantidad, valor
unitario o unidad aduanera válidos.

**Independent Test**: un fixture por código (`CCE-022` a `CCE-026`).

---

### User Story 2 - Importes y datos aduaneros (Priority: P1)

Errores cuando `TotalUSD` no es la suma de `ValorDolares`, `ValorDolares` no corresponde al
importe de los conceptos o a la cantidad y el valor aduaneros, la fracción arancelaria sobra en
un servicio o falta en una mercancía, las muestras pasan de sus descuentos, o los datos
aduaneros están incompletos o con valor unitario en cero.

**Independent Test**: un fixture por código (`CCE-027` a `CCE-033`).

### Edge Cases

- `ValorDolares` 0 o 1 no se compara con los rangos.
- Los rangos usan los márgenes de redondeo del estándar; con moneda XXX no se convierte.
- La vigencia y la columna "UMT" de `c_FraccionArancelaria` no se revisan (el SAT no las
  publica).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `CCE-022` (`CCE151`), `CCE-023` (`CCE152`), `CCE-024` (`CCE153`), `CCE-025`
  (`CCE154`, `CCE156`), `CCE-026` (`CCE155`).
- **FR-002**: `CCE-027` (`CCE122`), `CCE-028` (`CCE157`, `CCE158`, `CCE172`), `CCE-029`
  (`CCE159`, `CCE160`, `CCE170`), `CCE-030` (`CCE163`, `CCE164`).
- **FR-003**: `CCE-031` (`CCE165`, `CCE166`), `CCE-032` (`CCE168`), `CCE-033` (`CCE169`,
  `CCE171`).
- **FR-004**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `CCE-022` a `CCE-033`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures válidos y los de las specs 016 y 017 no cambian de hallazgos.
- **SC-003**: `cobertura-comercio-exterior.md` actualizado: sin candidatos de mercancías.

## Assumptions

- `c_UnidadAduana` es el de `catComExt.xsd`.
