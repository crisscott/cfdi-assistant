# Feature Specification: Límites de los impuestos por concepto

**Feature Branch**: `feat/rules-tax-limits`

**Created**: 2026-12-11

**Status**: Draft

**Input**: User description: "T20 · Límites de impuestos por concepto: códigos IMP-005 (Traslado) e
IMP-006 (Retencion), según docs/specs/v0.2.md §3.3 y docs/anexo20/fragmentos/impuestos-concepto.md"

## User Scenarios & Testing *(mandatory)*

Cada concepto de un CFDI puede llevar traslados (IVA, IEPS) y retenciones (ISR, IVA). El SAT
rechaza al timbrar un CFDI cuyo `Importe` de impuesto no corresponde a `Base × TasaOCuota` dentro
del margen de redondeo que define el Anexo 20 (`CFDI40180` y `CFDI40186`). Hoy la herramienta
solo revisa que la suma de los impuestos de los conceptos cuadre con el nodo `Impuestos` del
comprobante (`IMP-001` a `IMP-004`). Si un concepto trae un impuesto mal calculado y los totales
se copiaron de esa misma suma, el CFDI sale como válido.

**Rango permitido**: con `d` = decimales escritos en `Base`,

- límite inferior = `(Base − 10^-d / 2) × TasaOCuota`, truncado a los decimales escritos en
  `Importe`;
- límite superior = `(Base + 10^-d / 2 − 10^-12) × TasaOCuota`, redondeado hacia arriba a los
  decimales escritos en `Importe`.

El `Importe` es correcto si es mayor o igual que el límite inferior y menor o igual que el
superior.

### User Story 1 - Detectar un traslado de concepto mal calculado (Priority: P1)

Quien valida un CFDI recibe un error cuando el `Importe` de un traslado de un concepto queda fuera
del rango permitido, con el rango esperado, el importe encontrado y la referencia al Anexo 20.

**Why this priority**: los traslados (sobre todo el IVA) aparecen en casi todos los CFDI de
ingreso; un error de cálculo aquí es el caso más frecuente.

**Independent Test**: validar un fixture con un traslado de concepto un centavo fuera del rango y
comprobar que el veredicto es inválido con `IMP-005`.

**Acceptance Scenarios**:

1. **Given** un traslado `Tasa` con `Base="1000.00"`, `TasaOCuota="0.160000"` e
   `Importe="160.02"`, **When** se valida, **Then** aparece `IMP-005` (error) con esperado
   `159.99 – 160.01` y encontrado `160.02`.
2. **Given** un traslado cuyo `Importe` es exactamente el límite inferior o exactamente el
   superior, **When** se valida, **Then** no aparece `IMP-005`.
3. **Given** un traslado con `TipoFactor="Exento"` (sin `TasaOCuota` ni `Importe`), **When** se
   valida, **Then** no aparece `IMP-005`.
4. **Given** el ejemplo del Anexo 20 (importe calculado 924.224956 con 2 decimales), **When** se
   valida con `Importe` `924.22` o `924.23`, **Then** no aparece `IMP-005`; con `924.21` o
   `924.24`, sí.

---

### User Story 2 - Detectar una retención de concepto mal calculada (Priority: P2)

Quien valida un CFDI recibe un error cuando el `Importe` de una retención de un concepto queda
fuera del rango permitido.

**Why this priority**: las retenciones son menos frecuentes (servicios profesionales,
arrendamiento, fletes), pero el SAT las rechaza con la misma regla.

**Independent Test**: validar un fixture con una retención de concepto fuera del rango y
comprobar `IMP-006`.

**Acceptance Scenarios**:

1. **Given** una retención con `Importe` un centavo arriba del límite superior, **When** se
   valida, **Then** aparece `IMP-006` (error) con el rango esperado y el importe encontrado.
2. **Given** una retención con `Importe` un centavo abajo del límite inferior, **When** se valida,
   **Then** aparece `IMP-006`.
3. **Given** una retención con `Importe` en cualquiera de los dos límites, **When** se valida,
   **Then** no aparece `IMP-006`.

---

### Edge Cases

- Varios traslados o retenciones fuera de rango, en uno o varios conceptos: se reporta un
  hallazgo por cada impuesto, cada uno con su propia ruta.
- `TipoFactor="Cuota"` (por ejemplo, IEPS por litro): se aplica el mismo cálculo con la cuota
  como `TasaOCuota`.
- `Base` sin decimales (`d = 0`): el margen es `± 0.5` sobre la base.
- `Importe` con más o menos decimales que la moneda: los límites usan los decimales escritos en
  `Importe`, no los de la moneda.
- `Base`, `TasaOCuota` o `Importe` ausente, que no se puede leer como número, escrito con
  exponente, negativo o con más de 6 decimales, o `Base` igual a cero: la regla se omite para ese impuesto, porque ya lo
  reporta el XSD (las condiciones exactas están en `data-model.md`).
- Casos que T20 no revisa y quedan como candidatos para v0.3 en `docs/anexo20/cobertura.md`:
  `Tasa` o `Cuota` sin `TasaOCuota` o sin `Importe` (`CFDI40178`), `Exento` con `TasaOCuota` o
  `Importe` (`CFDI40177`) y una retención `Exento` (`CFDI40184`). En los tres, `IMP-005` e
  `IMP-006` se omiten sin reportar nada.
- Un impuesto mal calculado que además descuadra el total del comprobante: aparecen `IMP-005` o
  `IMP-006` y también `IMP-001` a `IMP-004` si aplican; cada regla revisa una cosa distinta.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE reportar `IMP-005` (error) por cada `Traslado` de concepto con
  `TipoFactor` `Tasa` o `Cuota` cuyo `Importe` está fuera del rango permitido.
- **FR-002**: El sistema DEBE reportar `IMP-006` (error) por cada `Retencion` de concepto cuyo
  `Importe` está fuera del rango permitido.
- **FR-003**: El rango permitido DEBE calcularse con la fórmula del Anexo 20: decimales de `Base`
  para el margen, truncado del límite inferior y redondeo hacia arriba del superior a los
  decimales de `Importe`, sin pérdida de precisión.
- **FR-004**: Los límites DEBEN ser inclusivos: un `Importe` igual a cualquiera de los dos
  límites no produce hallazgo.
- **FR-005**: Un traslado `Exento` NO DEBE revisarse.
- **FR-006**: El sistema NO DEBE repetir validaciones del XSD: si `Base`, `TasaOCuota` o
  `Importe` falta, no es un número válido, está escrito con exponente, es negativo o tiene más
  de 6 decimales significativos, o si `Base` es cero, la regla se omite para ese impuesto.
- **FR-007**: Cada hallazgo DEBE incluir la ruta del atributo `Importe` afectado, el rango
  esperado con el formato `inferior – superior` (igual que `TOTAL-002`), el importe encontrado y
  la referencia al Anexo 20.
- **FR-008**: Cada código DEBE tener mensaje y referencia en español de México y en inglés, y
  estar disponible para la explicación de códigos del servidor MCP.
- **FR-009**: Los códigos y el formato del reporte existentes NO DEBEN cambiar; la versión del
  esquema del reporte se mantiene.
- **FR-010**: Cada código DEBE tener al menos un fixture ficticio que lo provoca y una prueba, más
  pruebas de borde en el límite inferior, en el superior y un centavo fuera de cada uno.

### Key Entities

- **Traslado de concepto**: nodo `Concepto/Impuestos/Traslados/Traslado` con `Base`, `Impuesto`,
  `TipoFactor` y, si no es `Exento`, `TasaOCuota` e `Importe`.
- **Retención de concepto**: nodo `Concepto/Impuestos/Retenciones/Retencion` con `Base`,
  `Impuesto`, `TipoFactor`, `TasaOCuota` e `Importe`.
- **Rango permitido**: par (límite inferior, límite superior) calculado con la fórmula del
  Anexo 20.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: `IMP-005` e `IMP-006` se detectan en el 100% de sus fixtures de prueba.
- **SC-002**: Un importe exactamente en el límite inferior o en el superior produce 0 hallazgos;
  uno un centavo fuera de cualquiera de los dos produce exactamente 1.
- **SC-003**: Los fixtures válidos existentes (v0.1 y comprobante global) siguen siendo válidos y
  producen los mismos hallazgos que antes.
- **SC-004**: Cada hallazgo nuevo se muestra con mensaje y referencia al Anexo 20 en los dos
  idiomas, sin textos faltantes.
- **SC-005**: El ejemplo numérico del Anexo 20 (924.224956 → 924.22 a 924.23) se reproduce
  exactamente.

## Assumptions

- Fuente: Anexo 20 (págs. 77–78) y Matriz de errores del CFDI 4.0 (2026-03-25), citados en
  `docs/anexo20/fragmentos/impuestos-concepto.md`. No hay diferencias entre ambos.
- Solo se revisan los impuestos de cada concepto; los del nodo `Impuestos` del comprobante ya los
  cubren `IMP-001` a `IMP-004`.
- Los impuestos de `Parte` y de complementos quedan fuera de alcance.
- Los fixtures usan solo datos ficticios y los CSD de prueba del SAT.
- Las reglas viven junto a las reglas de importes existentes y se ejecutan en la misma
  validación; no hay opción nueva en la CLI ni en el MCP.
