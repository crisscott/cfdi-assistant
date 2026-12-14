# Feature Specification: Reglas de los impuestos por concepto (v0.3)

**Feature Branch**: `feat/rules-concept-taxes`

**Created**: 2026-12-12

**Status**: Draft

**Input**: User description: "Arrancar v0.3 con el grupo de impuestos de concepto de
docs/anexo20/cobertura.md: ObjetoImp contra el nodo Impuestos (CFDI40171–40173, 140226, 140227),
traslados exentos y retenciones (CFDI40177, 40178, 40184) y TasaOCuota contra c_TasaOCuota
(CFDI40179, 40185, 40219)"

## User Scenarios & Testing *(mandatory)*

Cada concepto de un CFDI indica con `ObjetoImp` si la operación es objeto de impuesto y, cuando
lo es, desglosa sus traslados y retenciones. El SAT rechaza al timbrar un CFDI cuyo nodo
`Impuestos` no corresponde a `ObjetoImp`, cuyo traslado `Exento` trae tasa o importe, cuya
retención es `Exento` o cuya tasa no está en el catálogo `c_TasaOCuota`. El XSD no detecta
ninguno de estos casos, así que hoy la herramienta los da por válidos. En v0.2, `IMP-005` e
`IMP-006` se omiten justo en estos casos y los dejaron anotados como candidatos para v0.3.

### User Story 1 - ObjetoImp incongruente con el nodo Impuestos (Priority: P1)

Quien valida un CFDI recibe un error cuando un concepto dice que es objeto de impuesto con
desglose y no trae el nodo `Impuestos`, o cuando dice que no lleva desglose y sí lo trae.

**Why this priority**: `ObjetoImp` aparece en todos los conceptos; es el error de llenado más
común del grupo y el SAT lo rechaza siempre.

**Independent Test**: validar un fixture con `ObjetoImp="02"` sin `Impuestos` y otro con
`ObjetoImp="01"` con `Impuestos`, y comprobar un error distinto para cada uno.

**Acceptance Scenarios**:

1. **Given** un concepto con `ObjetoImp="02"` y sin nodo `Impuestos`, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI40171`.
2. **Given** un concepto con `ObjetoImp="01"` y con nodo `Impuestos`, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI40172`.
3. **Given** un concepto con nodo `Impuestos` vacío (sin `Traslados` ni `Retenciones`),
   **When** se valida, **Then** aparece un error que corresponde a `CFDI40173`.
4. **Given** un concepto con `ObjetoImp="06"` o `"08"` y un traslado o retención de IVA o IEPS,
   **When** se valida, **Then** aparece un error que corresponde a `CFDI140226`.
5. **Given** un concepto con `ObjetoImp="07"` y un impuesto de IVA, o sin traslado de IEPS,
   **When** se valida, **Then** aparece un error que corresponde a `CFDI140227`.
6. **Given** los fixtures válidos actuales (`ObjetoImp="02"` con impuestos), **When** se
   validan, **Then** no aparece ningún hallazgo nuevo.

---

### User Story 2 - Traslados exentos y retenciones mal armados (Priority: P2)

Quien valida un CFDI recibe un error cuando un traslado `Exento` trae `TasaOCuota` o `Importe`,
cuando un traslado `Tasa` o `Cuota` no los trae, o cuando una retención es `Exento`.

**Why this priority**: completa lo que `IMP-005` e `IMP-006` dejaron fuera; sin estas reglas, un
traslado sin importe pasa sin ningún hallazgo.

**Independent Test**: un fixture por regla, cada uno con solo su código.

**Acceptance Scenarios**:

1. **Given** un traslado `Exento` con `TasaOCuota` o `Importe`, **When** se valida, **Then**
   aparece un error que corresponde a `CFDI40177`.
2. **Given** un traslado `Tasa` o `Cuota` sin `TasaOCuota` o sin `Importe`, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI40178`.
3. **Given** una retención con `TipoFactor="Exento"`, **When** se valida, **Then** aparece un
   error que corresponde a `CFDI40184`.
4. **Given** un traslado `Exento` sin `TasaOCuota` ni `Importe`, **When** se valida, **Then** no
   aparece ninguno de estos errores.

---

### User Story 3 - TasaOCuota fuera del catálogo (Priority: P3)

Quien valida un CFDI recibe un error cuando la `TasaOCuota` de un traslado o retención no
corresponde al catálogo `c_TasaOCuota` para su `Impuesto` y `TipoFactor`: un valor fijo que no
existe en el catálogo o un valor variable fuera del rango mínimo–máximo.

**Why this priority**: detecta tasas inventadas o mal escritas (por ejemplo `0.15` de IVA), pero
necesita incorporar el catálogo `c_TasaOCuota`, que no viene en el XSD.

**Independent Test**: validar un traslado de IVA `Tasa` con `TasaOCuota="0.150000"` y comprobar
el error; `0.160000`, `0.080000` y `0.000000` no lo dan.

**Acceptance Scenarios**:

1. **Given** un traslado de IVA `Tasa` con `TasaOCuota="0.150000"`, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI40179`.
2. **Given** una retención de IVA con una tasa fuera del rango del catálogo, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI40185`.
3. **Given** un traslado del nodo `Impuestos` del comprobante con una tasa fuera del catálogo,
   **When** se valida, **Then** aparece un error que corresponde a `CFDI40219`.
4. **Given** las tasas de los fixtures válidos actuales, **When** se validan, **Then** no aparece
   ninguno de estos errores.

---

### Edge Cases

- Un concepto puede fallar varias reglas a la vez (por ejemplo, `ObjetoImp="01"` con un traslado
  `Exento` que trae importe): se reportan todos los hallazgos.
- Una retención `Exento` sin `TasaOCuota` ni `Importe`: el XSD ya reporta los atributos
  requeridos; esta regla reporta además el `TipoFactor`, porque es un error distinto.
- `ObjetoImp` o `TipoFactor` fuera de catálogo: lo reporta el XSD y las reglas que dependen de
  ese valor se omiten.
- Valores con espacios alrededor: se leen sin ellos, igual que el XSD (`whiteSpace collapse`).
- `TasaOCuota` escrita con otro número de decimales (`0.16` en lugar de `0.160000`): se compara
  por valor numérico, no por texto.
- Filas del catálogo con vigencia: la de IEPS `Cuota` (rango 0 a 72.1605) rige desde el
  2026-01-01. Se usan las filas vigentes en la `Fecha` del comprobante, nunca el reloj del
  sistema. Si la `Fecha` es anterior a la primera fila de ese `Impuesto` y `TipoFactor`, la
  regla se omite: el catálogo actual no trae las filas anteriores y reportar daría falsos
  positivos.
- La fila de IVA al 8% ("IVA Crédito aplicado del 50%", región fronteriza) cuenta como IVA
  `Tasa` de traslado.
- Los impuestos de `Parte` y de complementos quedan fuera de alcance.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE reportar un error cuando un concepto con `ObjetoImp` que exige
  desglose de impuestos no trae el nodo `Impuestos` (`CFDI40171`).
- **FR-002**: El sistema DEBE reportar un error cuando un concepto con `ObjetoImp` que no admite
  desglose trae el nodo `Impuestos` (`CFDI40172`).
- **FR-003**: El sistema DEBE reportar un error cuando el nodo `Impuestos` de un concepto no
  trae `Traslados` ni `Retenciones` (`CFDI40173`).
- **FR-004**: El sistema DEBE reportar un error cuando un concepto con `ObjetoImp` `06` u `08`
  trae un traslado o retención de IVA (`002`) o IEPS (`003`) (`CFDI140226`).
- **FR-005**: El sistema DEBE reportar un error cuando un concepto con `ObjetoImp` `07` trae un
  traslado o retención de IVA o no trae un traslado de IEPS (`CFDI140227`).
- **FR-006**: El sistema DEBE reportar un error cuando un traslado `Exento` trae `TasaOCuota` o
  `Importe` (`CFDI40177`), y cuando un traslado `Tasa` o `Cuota` no trae alguno de los dos
  (`CFDI40178`).
- **FR-007**: El sistema DEBE reportar un error cuando una retención de concepto tiene
  `TipoFactor="Exento"` (`CFDI40184`).
- **FR-008**: El sistema DEBE reportar un error cuando la `TasaOCuota` de un traslado o retención
  de concepto, o de un traslado del comprobante, no corresponde al catálogo `c_TasaOCuota` para
  su `Impuesto` y `TipoFactor` (`CFDI40179`, `CFDI40185`, `CFDI40219`): un valor fijo debe
  existir en el catálogo con columna `Traslado` o `Retención` en "Sí" según el nodo, y un valor
  de rango debe quedar entre el mínimo y el máximo. Solo cuentan las filas vigentes en la `Fecha`
  del comprobante.
- **FR-009**: El sistema NO DEBE repetir validaciones del XSD: una regla se omite cuando el valor
  que necesita falta (si el XSD lo exige) o está fuera de su catálogo en el XSD.
- **FR-010**: Cada hallazgo DEBE incluir la ruta del nodo o atributo afectado, el valor esperado
  y el encontrado cuando apliquen, y la referencia al Anexo 20 o a la Matriz de errores.
- **FR-011**: Cada código nuevo DEBE tener mensaje y referencia en español de México y en
  inglés, un fixture ficticio que lo provoca y una prueba; los códigos existentes y el formato
  del reporte NO DEBEN cambiar.
- **FR-012**: Cada regla DEBE respaldarse con un fragmento del texto oficial en
  `docs/anexo20/fragmentos/`; donde el Anexo 20 (2022) y la Matriz de errores (2026) difieren,
  manda la Matriz y la diferencia se anota.

### Key Entities

- **Concepto**: nodo con `ObjetoImp` y, opcionalmente, `Impuestos` con `Traslados` y
  `Retenciones`.
- **Traslado / Retención de concepto**: `Base`, `Impuesto`, `TipoFactor` y, según el factor,
  `TasaOCuota` e `Importe`.
- **c_TasaOCuota**: catálogo del SAT con filas (rango o fijo, valor mínimo, valor máximo,
  impuesto, factor, traslado, retención, inicio y fin de vigencia).
- **Hallazgos nuevos**: códigos de severidad error de la familia `IMP-*`, a partir de `IMP-007`.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures de prueba.
- **SC-002**: Los fixtures válidos existentes (v0.1 y v0.2) siguen siendo válidos y producen los
  mismos hallazgos que antes.
- **SC-003**: Ningún CFDI produce a la vez un error del esquema y un hallazgo nuevo por el mismo
  valor.
- **SC-004**: Cada hallazgo nuevo se muestra con mensaje y referencia en los dos idiomas, sin
  textos faltantes.
- **SC-005**: `docs/anexo20/cobertura.md` marca como "Cubierto" los 11 códigos de la Matriz de
  este grupo.

## Assumptions

- Fuentes: Anexo 20 de la RMF 2022 (págs. 76–78), Guía de llenado del CFDI 4.0 (págs. 25–29) y
  Matriz de errores del CFDI 4.0 (2026-03-25), que ya están en `docs/anexo20/original/`.
- El Anexo 20 (2022) solo dice que `ObjetoImp="02"` exige el nodo `Impuestos` y que con otro
  valor no debe existir. Las claves `04` a `08` de `c_ObjetoImp` son posteriores; manda la
  columna de validación de la Matriz: `02` exige el nodo (`CFDI40171`); `01`, `03`, `04` y `05`
  no lo admiten (`CFDI40172`); `06` y `08` lo admiten solo con retenciones de ISR
  (`CFDI140226`); `07` exige un traslado de IEPS y no admite IVA (`CFDI140227`).
- Catálogo: `catCFDI_V_4_20261204.xls`, descargado del portal del SAT el 2026-12-12 a
  `docs/anexo20/original/` (no se versiona). Las filas que use la validación se copian al
  proyecto, como los demás catálogos copiados del `.xls`, y se registran en `NOTICE`.
- Las reglas se ejecutan en la misma validación que las reglas de importes e impuestos
  existentes; no hay opción nueva en la CLI ni en el MCP.
- Los fixtures usan solo datos ficticios y los CSD de prueba del SAT.
- El grupo 2 de `cobertura.md` (impuestos del comprobante: unicidad, totales requeridos y
  decimales) queda para otra spec, salvo `CFDI40219`, que usa el mismo catálogo.
