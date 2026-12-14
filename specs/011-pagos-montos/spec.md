# Feature Specification: Montos, monedas y cuentas del complemento de pagos (v0.5)

**Feature Branch**: `feat/pagos-montos`

**Created**: 2026-12-14

**Status**: Draft

**Input**: Segunda parte de v0.5: reglas del nodo `Pago` y de sus `DoctoRelacionado` en la Matriz
de errores del complemento de pagos (`CRP20211` a `CRP20244`).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Montos y saldos (Priority: P1)

Quien valida un comprobante de pago recibe un error cuando un monto no es positivo, tiene más
decimales de los que admite su moneda, el saldo insoluto no cuadra, los pagos suman más que el
monto o el `MontoTotalPagos` no es la suma en pesos.

**Independent Test**: un fixture por regla (`PAGO-012`, `013`, `014`, `017`, `018`).

**Acceptance Scenarios**:

1. **Given** un `Monto`, `ImpSaldoAnt` o `ImpPagado` en cero, **Then** aparece un error.
2. **Given** un importe con más decimales que su moneda, **Then** aparece un error.
3. **Given** un `ImpSaldoInsoluto` distinto de `ImpSaldoAnt − ImpPagado`, **Then** aparece un
   error con el valor calculado.
4. **Given** documentos en la moneda del pago cuyos `ImpPagado` suman más que el `Monto`,
   **Then** aparece un error.
5. **Given** un `MontoTotalPagos` distinto de la suma redondeada de `Monto × TipoCambioP`,
   **Then** aparece un error.

---

### User Story 2 - Monedas (Priority: P1)

Errores por `MonedaP` o `MonedaDR` XXX, `TipoCambioP` contra `MonedaP` y `EquivalenciaDR`
contra las monedas del pago y del documento.

**Acceptance Scenarios**:

1. **Given** MXN sin `TipoCambioP` o con uno distinto de 1, **Then** error; otra moneda sin
   `TipoCambioP`, **Then** error.
2. **Given** un documento en otra moneda sin `EquivalenciaDR`, o en la misma con una distinta de 1,
   **Then** error.

---

### User Story 3 - Forma de pago y cuentas (Priority: P2)

Errores por `FormaDePagoP` 99, datos de cuentas o `TipoCadPago` que la forma de pago no permite,
cuentas fuera del patrón de `c_FormaPago`, banco extranjero sin nombre y la cadena de pago
incompleta o sin `TipoCadPago`.

### Edge Cases

- Valores que el esquema rechaza se omiten (los reporta `XSD-003`).
- Con monedas distintas en un mismo pago no se revisa la suma de `ImpPagado` (fórmula solo en
  imagen).
- Con `FormaDePagoP` 99 no se revisan las cuentas (ya hay error).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `PAGO-008` FormaDePagoP 99 (`CRP20212`).
- **FR-002**: `PAGO-009` MonedaP o MonedaDR XXX (`CRP20213`, `20236`).
- **FR-003**: `PAGO-010` MXN con `TipoCambioP` ausente o distinto de 1 (`CRP20215`); `PAGO-011`
  otra moneda sin `TipoCambioP` (`CRP20214`).
- **FR-004**: `PAGO-012` Monto, ImpSaldoAnt o ImpPagado no mayores que cero (`CRP20218`, `20239`,
  `20241`); `PAGO-013` decimales de más (`CRP20219`, `20240`, `20242`, `20243`); `PAGO-014` saldo
  insoluto (`CRP20244`).
- **FR-005**: `PAGO-015` y `PAGO-016` EquivalenciaDR (`CRP20237`, `20238`).
- **FR-006**: `PAGO-017` suma de ImpPagado mayor que el Monto en la misma moneda (`CRP20217`);
  `PAGO-018` MontoTotalPagos (`CRP20211`).
- **FR-007**: `PAGO-019` a `PAGO-023` cuentas, banco extranjero, patrones y cadena de pago
  (`CRP20221` a `CRP20235`, salvo `20222`).
- **FR-008**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `PAGO-008` a `PAGO-023`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: `valid/pago.xml` sigue VÁLIDO y los fixtures existentes no cambian.
- **SC-003**: `cobertura-pagos.md` actualizado: 54 cubiertos.

## Assumptions

- `MontoTotalPagos` se expresa en MXN: se redondea a 2 decimales.
- `CRP20222` (lista de RFC) y `CRP20216`/`20220` (límites publicados) quedan fuera de alcance.
