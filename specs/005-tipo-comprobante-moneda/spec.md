# Feature Specification: Reglas por tipo de comprobante y moneda (v0.3)

**Feature Branch**: `feat/rules-tipo-moneda`

**Created**: 2026-12-14

**Status**: Draft

**Input**: Candidatos de `docs/anexo20/cobertura.md`: reglas por tipo de comprobante T, P y N
(`CFDI40103`, `40109`, `40111`, `40125`, `40201`) y `TipoCambio` contra `Moneda`
(`CFDI40114`–`40117`).

## User Scenarios & Testing *(mandatory)*

Un comprobante de traslado (T) o de pago (P) no lleva forma ni método de pago, ni impuestos, ni
descuentos, y su `SubTotal` es cero. El tipo de cambio depende de la moneda: es `1` o se omite
en pesos, es obligatorio en otra divisa y no existe con `XXX`. El XSD no revisa ninguna de estas
combinaciones. Hoy, además, `TOTAL-001` exige a un traslado que su `SubTotal` sea la suma de los
conceptos, aunque la Matriz solo lo pide para I, E y N.

### User Story 1 - Traslados y pagos con atributos de venta (Priority: P1)

Quien valida un comprobante T o P recibe un error por cada atributo o nodo que ese tipo no admite.

**Why this priority**: son errores de llenado frecuentes al copiar un comprobante de ingreso; el
SAT los rechaza siempre.

**Independent Test**: un fixture de traslado válido y uno por regla, cada uno con solo su código.

**Acceptance Scenarios**:

1. **Given** un comprobante T, N o P con `FormaPago`, **When** se valida, **Then** aparece un
   error que corresponde a `CFDI40103`.
2. **Given** un comprobante T o P con `MetodoPago`, **When** se valida, **Then** aparece un error
   que corresponde a `CFDI40125`.
3. **Given** un comprobante T o P con `SubTotal` distinto de cero, **When** se valida, **Then**
   aparece un error que corresponde a `CFDI40109`, y no `TOTAL-001`.
4. **Given** un comprobante T o P con un concepto con `Descuento`, **When** se valida, **Then**
   aparece un error que corresponde a `CFDI40111`.
5. **Given** un comprobante T o P con nodo `Impuestos`, **When** se valida, **Then** aparece un
   error que corresponde a `CFDI40201`.
6. **Given** un traslado válido (`SubTotal` 0, conceptos con importe, sin pago ni impuestos),
   **When** se valida, **Then** no aparece ningún hallazgo.

---

### User Story 2 - TipoCambio contra Moneda (Priority: P2)

Quien valida un CFDI recibe un error cuando el `TipoCambio` no corresponde a la `Moneda`.

**Why this priority**: afecta la conversión a pesos de todo el comprobante.

**Independent Test**: un fixture por regla.

**Acceptance Scenarios**:

1. **Given** `Moneda="MXN"` y `TipoCambio="17.5"`, **When** se valida, **Then** aparece un error
   que corresponde a `CFDI40114`; con `TipoCambio="1"` o sin él, no.
2. **Given** `Moneda="USD"` sin `TipoCambio`, **When** se valida, **Then** aparece un error que
   corresponde a `CFDI40115`.
3. **Given** `Moneda="XXX"` con `TipoCambio`, **When** se valida, **Then** aparece un error que
   corresponde a `CFDI40116`.
4. **Given** un `TipoCambio` que el XSD acepta pero no cumple el patrón del SAT
   (`[0-9]{1,18}(.[0-9]{1,6})?`), como `17.` o `+17.5`, **When** se valida, **Then** aparece un
   error que corresponde a `CFDI40117`.

### Edge Cases

- Valores con espacios alrededor se leen sin ellos (`whiteSpace collapse`).
- `TipoDeComprobante` o `Moneda` fuera de catálogo: lo reporta el XSD y estas reglas se omiten.
- `TipoCambio="1.000000"` con MXN es válido: se compara por valor.
- Un `TipoCambio` que el XSD rechaza (texto, más de 6 decimales, cero) no se revisa contra el
  patrón.
- Un comprobante de nómina (N) solo tiene la regla de `FormaPago`; las demás son de T y P.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Error cuando `TipoDeComprobante` es T, N o P y existe `FormaPago` (`CFDI40103`).
- **FR-002**: Error cuando `TipoDeComprobante` es T o P y existe `MetodoPago` (`CFDI40125`).
- **FR-003**: Error cuando `TipoDeComprobante` es T o P y `SubTotal` no es cero (`CFDI40109`).
- **FR-004**: Error por cada concepto con `Descuento` cuando `TipoDeComprobante` es T o P
  (`CFDI40111`).
- **FR-005**: Error cuando `TipoDeComprobante` es T o P y existe el nodo `Impuestos` del
  comprobante (`CFDI40201`).
- **FR-006**: Error cuando `Moneda` es MXN y `TipoCambio` existe y no vale 1 (`CFDI40114`).
- **FR-007**: Error cuando `Moneda` es distinta de MXN y XXX y falta `TipoCambio` (`CFDI40115`).
- **FR-008**: Error cuando `Moneda` es XXX y existe `TipoCambio` (`CFDI40116`).
- **FR-009**: Error cuando `TipoCambio` no cumple el patrón del SAT y el XSD sí lo acepta
  (`CFDI40117`).
- **FR-010**: `TOTAL-001` DEBE aplicarse solo cuando `TipoDeComprobante` es I, E o N
  (`CFDI40108`).
- **FR-011**: Cada código nuevo tiene mensaje y referencia ES/EN, fixture y prueba; los códigos
  existentes no cambian de significado.
- **FR-012**: Cada regla se respalda con un fragmento en `docs/anexo20/fragmentos/`.

### Key Entities

- **Comprobante**: `TipoDeComprobante`, `FormaPago`, `MetodoPago`, `SubTotal`, `Moneda`,
  `TipoCambio`, nodo `Impuestos` y `Descuento` de los conceptos.
- **Hallazgos nuevos**: `TIPO-001` a `TIPO-005` y `MONEDA-001` a `MONEDA-004`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures existentes producen los mismos hallazgos; el fixture de traslado
  válido no produce ninguno.
- **SC-003**: Ningún valor produce a la vez un error del XSD y un hallazgo nuevo.
- **SC-004**: `cobertura.md` marca como "Cubierto" los 9 códigos de la Matriz de este grupo.

## Assumptions

- Fuentes: Anexo 20 (2022) págs. 71–73 y Matriz de errores (2026-03-25).
- El Anexo 20 pide omitir `Impuestos` también en N; la Matriz (`CFDI40201`) solo en T y P. Manda
  la Matriz.
- El fixture de traslado usa `Moneda="XXX"`, como indica la Guía de llenado para T, y
  `ObjetoImp="01"`.
- Familias nuevas `TIPO-*` (reglas por tipo de comprobante) y `MONEDA-*` (tipo de cambio).
