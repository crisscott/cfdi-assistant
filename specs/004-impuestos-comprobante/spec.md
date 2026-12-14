# Feature Specification: Reglas de los impuestos del comprobante (v0.3)

**Feature Branch**: `feat/rules-comprobante-taxes`

**Created**: 2026-12-14

**Status**: Draft

**Input**: Grupo de `docs/anexo20/cobertura.md` que quedó después de la spec 003: unicidad y
totales requeridos de los impuestos del comprobante (`CFDI40206`, `40208`, `40209`, `40212`,
`40218`) y decimales de sus traslados y retenciones (`CFDI40210`, `40214`, `40220`).

## User Scenarios & Testing *(mandatory)*

El nodo `Impuestos` del comprobante resume los impuestos de los conceptos: un traslado por cada
combinación de impuesto, factor y tasa, una retención por impuesto, y los totales. El SAT rechaza
al timbrar un resumen con renglones repetidos, sin el total que corresponde o con importes con más
decimales de los que admite la moneda. Hoy la herramienta solo compara las sumas (`IMP-001` a
`IMP-004`) y los decimales de los totales (`TOTAL-005`).

### User Story 1 - Totales de impuestos que faltan (Priority: P1)

Quien valida un CFDI recibe un error cuando el comprobante trae retenciones sin
`TotalImpuestosRetenidos`, o traslados con tasa o cuota sin `TotalImpuestosTrasladados`.

**Why this priority**: sin el total, `IMP-003` e `IMP-004` no pueden comparar nada y el error pasa
sin ningún hallazgo.

**Independent Test**: quitar cada total de un fixture válido y comprobar un error distinto para
cada uno.

**Acceptance Scenarios**:

1. **Given** un comprobante con `Impuestos/Retenciones` y sin `TotalImpuestosRetenidos`, **When**
   se valida, **Then** aparece un error que corresponde a `CFDI40206` y `CFDI40209`.
2. **Given** un comprobante con `Impuestos/Traslados`, un traslado de concepto `Tasa` o `Cuota` y
   sin `TotalImpuestosTrasladados`, **When** se valida, **Then** aparece un error que corresponde a
   `CFDI40212`.
3. **Given** un comprobante cuyos traslados de concepto son todos `Exento` y sin
   `TotalImpuestosTrasladados`, **When** se valida, **Then** no aparece ese error.

---

### User Story 2 - Renglones repetidos en el resumen (Priority: P2)

Quien valida un CFDI recibe un error cuando el comprobante repite una retención del mismo impuesto
o un traslado con la misma combinación de impuesto, factor y tasa.

**Why this priority**: un renglón repetido duplica el impuesto en los totales; hoy solo se nota de
forma indirecta en las sumas.

**Independent Test**: duplicar la retención y el traslado del comprobante en fixtures válidos,
ajustando los totales, y comprobar solo el error de unicidad.

**Acceptance Scenarios**:

1. **Given** dos retenciones del comprobante con el mismo `Impuesto`, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI40208` en la segunda.
2. **Given** dos traslados del comprobante con el mismo `Impuesto`, `TipoFactor` y `TasaOCuota`,
   **When** se valida, **Then** aparece un error que corresponde a `CFDI40218` en el segundo.
3. **Given** dos traslados de IVA con tasas distintas (`0.160000` y `0.080000`), **When** se
   valida, **Then** no aparece ese error.

---

### User Story 3 - Decimales de los traslados y retenciones del comprobante (Priority: P3)

Quien valida un CFDI recibe un error cuando la `Base` o el `Importe` de un traslado del
comprobante, o el `Importe` de una retención del comprobante, tiene más decimales de los que
admite la moneda.

**Why this priority**: amplía una regla que ya existe (`TOTAL-005`) a tres atributos más.

**Independent Test**: escribir esos importes con tres decimales en MXN y comprobar `TOTAL-005`.

**Acceptance Scenarios**:

1. **Given** un traslado del comprobante con `Base="1450.900"` e `Importe="232.140"` en MXN,
   **When** se valida, **Then** aparecen dos hallazgos `TOTAL-005` (`CFDI40214`, `CFDI40220`).
2. **Given** una retención del comprobante con `Importe="100.000"` en MXN, **When** se valida,
   **Then** aparece `TOTAL-005` (`CFDI40210`).
3. **Given** una moneda que no está en la tabla de decimales, **When** se valida, **Then** no se
   revisan los decimales, igual que hoy.

### Edge Cases

- Los impuestos de los conceptos no cuentan: estas reglas son solo del nodo `Impuestos` del
  comprobante.
- La comparación de la combinación de traslado es numérica en `TasaOCuota` (`0.16` y `0.160000`
  son la misma) y sin espacios en `Impuesto` y `TipoFactor`.
- Un traslado `Exento` del comprobante no tiene `TasaOCuota`; dos `Exento` del mismo impuesto son
  la misma combinación.
- Si un renglón se repite tres veces, se reporta en el segundo y en el tercero.
- Un comprobante sin nodo `Impuestos` no da ninguno de estos errores.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE reportar un error cuando el nodo `Impuestos` del comprobante trae
  `Retenciones` y no trae `TotalImpuestosRetenidos` (`CFDI40206`, `CFDI40209`).
- **FR-002**: El sistema DEBE reportar un error cuando el nodo `Impuestos` del comprobante trae
  `Traslados`, algún traslado de concepto tiene `TipoFactor` `Tasa` o `Cuota` y falta
  `TotalImpuestosTrasladados` (`CFDI40212`).
- **FR-003**: El sistema DEBE reportar un error por cada retención del comprobante cuyo `Impuesto`
  ya apareció en una retención anterior (`CFDI40208`).
- **FR-004**: El sistema DEBE reportar un error por cada traslado del comprobante cuya combinación
  de `Impuesto`, `TipoFactor` y `TasaOCuota` ya apareció en un traslado anterior (`CFDI40218`).
- **FR-005**: `TOTAL-005` DEBE revisar también la `Base` y el `Importe` de los traslados del
  comprobante y el `Importe` de sus retenciones (`CFDI40210`, `CFDI40214`, `CFDI40220`).
- **FR-006**: Cada hallazgo DEBE incluir la ruta, el esperado y el encontrado cuando apliquen, y
  la referencia al Anexo 20 o a la Matriz de errores.
- **FR-007**: Cada código nuevo DEBE tener mensaje y referencia en español de México y en inglés,
  un fixture ficticio y una prueba; los códigos existentes no cambian de significado y el formato
  del reporte no cambia.
- **FR-008**: Cada regla DEBE respaldarse con un fragmento del texto oficial en
  `docs/anexo20/fragmentos/`.

### Key Entities

- **Impuestos del comprobante**: `TotalImpuestosRetenidos`, `TotalImpuestosTrasladados`,
  `Retenciones/Retencion` (`Impuesto`, `Importe`) y `Traslados/Traslado` (`Base`, `Impuesto`,
  `TipoFactor`, `TasaOCuota`, `Importe`).
- **Hallazgos nuevos**: `IMP-018` a `IMP-021`, severidad error; `TOTAL-005` amplía su alcance.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures existentes producen los mismos hallazgos que antes.
- **SC-003**: Ningún CFDI produce a la vez un error del esquema y un hallazgo nuevo por el mismo
  valor.
- **SC-004**: `docs/anexo20/cobertura.md` marca como "Cubierto" los 8 códigos de la Matriz de
  este grupo.

## Assumptions

- Fuentes: Anexo 20 (2022) págs. 81–82 y Matriz de errores (2026-03-25), columna de validación.
- `CFDI40206` y `CFDI40209` piden lo mismo desde dos nodos distintos; un solo código del proyecto
  los cubre.
- La Matriz dice que `TotalImpuestosTrasladados` debe existir "cuando existan conceptos con un
  TipoFactor distinto a Exento"; se toma literal.
- Los decimales siguen la tabla de monedas que ya usa `TOTAL-005`; ampliarla no cambia su
  mensaje, que es genérico ("El importe … tiene más decimales…").
