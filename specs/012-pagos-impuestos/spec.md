# Feature Specification: Impuestos y totales del complemento de pagos (v0.5)

**Feature Branch**: `feat/pagos-impuestos`

**Created**: 2026-12-14

**Status**: Draft

**Input**: Tercera parte de v0.5: los impuestos de los documentos relacionados (`ImpuestosDR`), los
del pago (`ImpuestosP`) y los totales (`Totales`) de la Matriz de errores del complemento de pagos
(`CRP20201` a `CRP20210` y `CRP20246` a `CRP20279`).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Impuestos de los documentos relacionados (Priority: P1)

Quien valida un comprobante de pago recibe un error cuando un documento relacionado tiene impuestos
que su `ObjetoImpDR` no permite (o le faltan), un `ImpuestosDR` vacío, una retención exenta, un
traslado exento con tasa o importe, un traslado con tasa sin importe, una tasa fuera de
`c_TasaOCuota` o un `ImporteDR` fuera de los límites de `BaseDR × TasaOCuotaDR`.

**Independent Test**: un fixture por regla (`PAGO-024` a `PAGO-033`).

**Acceptance Scenarios**:

1. **Given** `ObjetoImpDR` 02 sin `ImpuestosDR`, **Then** error; **Given** 01, 03, 04 o 05 con
   `ImpuestosDR`, **Then** error.
2. **Given** `ObjetoImpDR` 06 u 08 con IVA o IEPS, o 07 con IVA o sin un traslado de IEPS,
   **Then** error.
3. **Given** un `ImporteDR` fuera de los límites, **Then** error con el rango.

---

### User Story 2 - Impuestos del pago (Priority: P1)

Errores por `RetencionP` o `TrasladoP` repetidos, y por `BaseP` o `ImporteP` que no son la suma
de los documentos relacionados convertidos con su `EquivalenciaDR`.

**Acceptance Scenarios**:

1. **Given** un `ImporteP` distinto de la suma de los `ImporteDR`, **Then** error con el rango
   aceptado.
2. **Given** dos `RetencionP` del mismo impuesto, **Then** error.

---

### User Story 3 - Totales (Priority: P1)

Errores por impuestos sin ninguno de los totales de su grupo, por totales que no son la suma
redondeada de `ImpuestosP × TipoCambioP` y por totales sin impuestos de su tipo.

### Edge Cases

- Valores que el esquema rechaza se omiten (los reporta `XSD-003`).
- Un documento en otra moneda sin `EquivalenciaDR` utilizable no se suma (ya hay `PAGO-015`).
- En la moneda del pago la equivalencia se toma como 1 (`PAGO-016` reporta otro valor).
- `BaseDR` mayor que cero lo exige el XSD: no hay código propio.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `PAGO-024` (`CRP20246`), `PAGO-025` (`CRP20247`) y `PAGO-026` (`CRP20248`).
- **FR-002**: `PAGO-027` y `PAGO-028`: ObjetoImpDR 06, 07 y 08 (`CRP20278`, `CRP20279`).
- **FR-003**: `PAGO-029` retención exenta (`CRP20252`); `PAGO-030` traslado exento con tasa o
  importe (`CRP20258`, `CRP20266`); `PAGO-031` Tasa o Cuota sin tasa o importe (`CRP20259`).
- **FR-004**: `PAGO-032` tasa fuera de `c_TasaOCuota` (`CRP20253`, `20260`, `20272`); `PAGO-033`
  límites de `ImporteDR` (`CRP20254`, `20261`).
- **FR-005**: `PAGO-034` impuestos repetidos (`CRP20263`, `20271`); `PAGO-035` sumas de `BaseP` e
  `ImporteP` (`CRP20265`, `20268`, `20269`, `20274`).
- **FR-006**: `PAGO-036` faltan totales (`CRP20264`, `20267`, `20273`); `PAGO-037` y `PAGO-038`
  totales (`CRP20201` a `CRP20210`).
- **FR-007**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `PAGO-024` a `PAGO-038`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: `valid/pago.xml` sigue VÁLIDO y los fixtures existentes no cambian.
- **SC-003**: `cobertura-pagos.md` sin candidatos: 87 cubiertos.

## Assumptions

- Los totales se redondean a 2 decimales (MXN).
- `BaseP` e `ImporteP` aceptan el truncado o redondeo de cada término a los decimales registrados.
