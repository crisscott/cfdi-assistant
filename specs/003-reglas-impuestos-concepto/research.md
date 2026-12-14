# Research: Reglas de los impuestos por concepto (v0.3)

No quedaron `NEEDS CLARIFICATION`. Estas son las decisiones de diseño.

## 1. Dónde viven las reglas

- **Decision**: una clase nueva, `rules/TaxRules`, con `public List<Finding> check(Element
  comprobante)`. `CfdiValidator` la llama después de `AmountRules` y antes de `CatalogRules`.
- **Rationale**: son reglas de estructura (qué nodos y atributos deben existir) y de catálogo,
  no aritméticas. Meterlas en `AmountRules` la haría crecer de más y mezclaría dos tipos de
  regla.
- **Alternatives considered**: ampliar `AmountRules` (descartado por lo anterior) o
  `CatalogRules` (descartado: sus reglas son del comprobante y del receptor, no de los
  impuestos).

## 2. Códigos

Un código por cada código de la Matriz, todos `ERROR`, en la familia `IMP-*` (siguen a
`IMP-006`):

| Código | Matriz | Regla |
|---|---|---|
| `IMP-007` | `CFDI40171` | `ObjetoImp="02"` sin nodo `Impuestos` |
| `IMP-008` | `CFDI40172` | `ObjetoImp` `01`, `03`, `04` o `05` con nodo `Impuestos` |
| `IMP-009` | `CFDI40173` | Nodo `Impuestos` del concepto sin `Traslados` ni `Retenciones` |
| `IMP-010` | `CFDI140226` | `ObjetoImp` `06` u `08` con un traslado o retención de IVA o IEPS |
| `IMP-011` | `CFDI140227` | `ObjetoImp` `07` con IVA, o sin traslado de IEPS |
| `IMP-012` | `CFDI40177` | Traslado `Exento` con `TasaOCuota` o `Importe` |
| `IMP-013` | `CFDI40178` | Traslado `Tasa` o `Cuota` sin `TasaOCuota` o sin `Importe` |
| `IMP-014` | `CFDI40184` | Retención de concepto `Exento` |
| `IMP-015` | `CFDI40179` | `TasaOCuota` de un traslado de concepto fuera de `c_TasaOCuota` |
| `IMP-016` | `CFDI40185` | `TasaOCuota` de una retención de concepto fuera de `c_TasaOCuota` |
| `IMP-017` | `CFDI40219` | `TasaOCuota` de un traslado del comprobante fuera de `c_TasaOCuota` |

- **Rationale**: un código del proyecto por código del SAT hace que el mensaje, la referencia y
  `cobertura.md` sean uno a uno, como en v0.2.
- **Alternatives considered**: juntar `IMP-012` e `IMP-013` en un solo código de "atributos del
  `TipoFactor`". Se descartó porque el SAT los distingue y el mensaje sería menos claro.

## 3. El catálogo c_TasaOCuota

- **Decision**: copiar las 20 filas de la hoja `c_TasaOCuota` de `catCFDI_V_4_20261204.xls` a
  `Catalogs` como `record TasaOCuota(boolean range, BigDecimal min, BigDecimal max, String
  impuesto, String factor, boolean traslado, boolean retencion, LocalDate from, LocalDate to)`,
  con el comentario de origen, igual que `c_RegimenFiscal` y `c_UsoCFDI`. `impuesto` es la clave
  de `c_Impuesto` (`IVA` y "IVA Crédito aplicado del 50%" → `002`, `IEPS` → `003`, `ISR` →
  `001`). En las filas "Fijo", el valor está en la columna "Valor máximo" y `min = max`.
- **Fechas**: el `.xls` guarda la vigencia como número de serie de Excel: `44562` es el
  2022-01-01 y `46023` el 2026-01-01. Ninguna fila tiene fecha de fin.
- **Rationale**: 20 filas no justifican un archivo de recursos ni un lector nuevo; el patrón ya
  existe y se revisa en el diff.
- **Alternatives considered**: un CSV en `resources/` con un lector. Se descartó: agrega un
  formato y un parser más sin beneficio para un catálogo tan chico.

## 4. Cómo se compara TasaOCuota

- **Decision**: un valor pasa si alguna fila cumple todo esto:
  - `impuesto` y `factor` coinciden con `Impuesto` y `TipoFactor`;
  - la columna del nodo (`traslado` o `retencion`) dice "Sí";
  - la fila está vigente en la fecha (parte de fecha de `Fecha`): `from ≤ fecha` y, si hay `to`,
    `fecha ≤ to`;
  - si es fija, el valor es igual (`compareTo == 0`); si es rango, `min ≤ valor ≤ max`.
- **Fechas anteriores al catálogo**: si la `Fecha` es anterior a la primera fila de ese
  `Impuesto` y `TipoFactor` (por ejemplo, IEPS `Cuota` antes del 2026-01-01), la regla se omite.
  El catálogo actual no trae las filas viejas, así que reportar daría falsos positivos.
- **Valores esperados del hallazgo**: la lista de valores fijos y rangos admitidos para ese
  impuesto, factor y nodo, en el formato de seis decimales del XSD (`0.000000, 0.160000` o
  `0.000000 – 0.160000`); el encontrado es el texto de `TasaOCuota`.

## 5. Cuándo se omite (no repetir el XSD)

- `ObjetoImp`, `Impuesto` o `TipoFactor` fuera de su catálogo del XSD: se omiten las reglas que
  lo usan.
- `TasaOCuota` ausente, no numérica, con exponente, negativa o con más de 6 decimales (mismo
  criterio que `schemaDecimal` de `AmountRules`): se omiten `IMP-015` a `IMP-017`. La ausencia
  en un traslado `Tasa`/`Cuota` la reporta `IMP-013`.
- `Fecha` ilegible: se omiten `IMP-015` a `IMP-017`.
- Todos los valores se leen sin espacios alrededor (`whiteSpace collapse`).

## 6. Rutas y valores

| Código | Ruta | Esperado | Encontrado |
|---|---|---|---|
| `IMP-007` | `Concepto[n]/@ObjetoImp` | `Impuestos` | `null` |
| `IMP-008` | `Concepto[n]/cfdi:Impuestos` | `null` | `Impuestos` |
| `IMP-009` | `Concepto[n]/cfdi:Impuestos` | `Traslados o Retenciones` | `null` |
| `IMP-010` | `…/Traslado/@Impuesto` o `…/Retencion/@Impuesto` | `001` | clave encontrada |
| `IMP-011` (IVA) | `…/@Impuesto` del nodo con `002` | `003` | `002` |
| `IMP-011` (sin IEPS) | `Concepto[n]/@ObjetoImp` | `Traslado 003` | `null` |
| `IMP-012` | `…/Traslado/@TipoFactor` | `sin TasaOCuota ni Importe` | atributos presentes |
| `IMP-013` | `…/Traslado/@TipoFactor` | atributos que faltan | `null` |
| `IMP-014` | `…/Retencion/@TipoFactor` | `Tasa o Cuota` | `Exento` |
| `IMP-015` a `IMP-017` | `…/@TasaOCuota` | valores admitidos | texto de `TasaOCuota` |

`IMP-010` reporta un hallazgo por cada nodo con IVA o IEPS. `IMP-011` reporta uno por cada nodo
con IVA y otro si falta el traslado de IEPS.

## 7. Fixtures

- Cada fixture debe producir solo su código. Se derivan de `Cfdis.ingreso()` (y
  `ingresoConRetencion()` para `IMP-014` e `IMP-016`) con `BrokenCfdis.withChanges`, ajustando
  el nodo `Impuestos` del comprobante y los totales cuando el cambio afecta las sumas
  (`IMP-001` a `IMP-004`, `TOTAL-004`).
- Se necesita un ayudante para quitar un nodo (`Impuestos` o `Traslados` del primer concepto) y
  otro para quitar un atributo; hoy `withChanges` solo cambia valores.
- Los casos en que cambiar el `TipoFactor` de un traslado rompe la agrupación de `IMP-001`
  (`Exento` en `IMP-012`, sin `Importe` en `IMP-013`) se resuelven ajustando el traslado del
  comprobante del mismo grupo; los valores exactos se fijan en `tasks.md`.
- `IMP-001` solo recorre los traslados del comprobante: un grupo de conceptos sin traslado del
  comprobante (`Exento`, una tasa fuera de catálogo) no se reporta. Un traslado del comprobante
  sin conceptos de su grupo sí da `IMP-001`; por eso `imp-017` también da `IMP-015`.
- **Verificación previa**: los fixtures válidos usan IVA `Tasa` `0.160000` de traslado, ISR
  `Tasa` `0.100000` de retención y `ObjetoImp="02"` con impuestos; todos pasan las reglas nuevas.
  `valid/egreso.xml` y `valid/global.xml` se revisan en la implementación.

## 8. Fragmentos del Anexo 20

- **Decision**: crear `docs/anexo20/fragmentos/objeto-impuesto.md` (Anexo 20 pág. 76: `ObjetoImp`
  y nodo `Impuestos`; Guía págs. 25–26; Matriz `CFDI40171`–`40173`, `140226`, `140227` con su
  columna de validación; descripciones de `c_ObjetoImp`) y ampliar
  `docs/anexo20/fragmentos/impuestos-concepto.md` con `TipoFactor` y `TasaOCuota` (Anexo 20
  págs. 77–78; Matriz `40177`–`40179`, `40184`, `40185`, `40219`) y la hoja `c_TasaOCuota`.
- **Diferencia anotada**: el Anexo 20 (2022) solo distingue `02`; la Matriz (2026) reparte
  `04` a `08`. Manda la Matriz (decisión 5 de la spec v0.2).
