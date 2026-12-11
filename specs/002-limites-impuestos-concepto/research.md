# Research: Límites de los impuestos por concepto

No quedaron `NEEDS CLARIFICATION` en el contexto técnico. Estas son las decisiones de diseño.

## 1. Dónde vive la regla

- **Decision**: en `AmountRules`, como un método privado que recorre los `Traslado` y `Retencion`
  de cada `Concepto`, llamado desde `check()` justo después de `TOTAL-002`.
- **Rationale**: `AmountRules` ya tiene `amount()`, `halfUnit()` y `EPSILON`, y el cálculo de
  `TOTAL-002` usa la misma técnica (truncado del inferior, redondeo hacia arriba del superior).
  Las dos reglas pueden compartir un ayudante que arme el texto `inferior – superior`.
- **Alternatives considered**: una clase `TaxRules` nueva. Se descartó porque duplicaría los
  ayudantes y separaría reglas que revisan los mismos nodos que `IMP-001` e `IMP-002`.

## 2. Aritmética

- **Decision**: `BigDecimal` exacto. Con `half = 10^-d / 2` (`halfUnit(Base)`) y `s` = decimales
  escritos en `Importe`:
  - inferior = `(Base − half) × TasaOCuota`, `setScale(s, RoundingMode.DOWN)`;
  - superior = `(Base + half − 10^-12) × TasaOCuota`, `setScale(s, RoundingMode.CEILING)`.
  - El `Importe` pasa si `inferior ≤ Importe ≤ superior` (comparación con `compareTo`).
- **Rationale**: es el texto literal del Anexo 20. Como `Base`, `TasaOCuota` e `Importe` no
  pueden ser negativos, `DOWN` equivale a truncar y `CEILING` a "redondear hacia arriba".
- **Alternatives considered**: `double`. Se descartó por errores de representación justo en los
  límites, que son el caso que más importa (criterio 6 de la spec v0.2).

## 3. Ejemplo del Anexo 20 como prueba

- **Decision**: `Base="5776.405975"`, `TasaOCuota="0.160000"`, importe calculado `924.224956`.
  Con `d = 6`: inferior `924.22495592` → `924.22`; superior `924.2249560799…` → `924.23`.
  `924.22` y `924.23` pasan; `924.21` y `924.24` no.
- **Rationale**: reproduce el ejemplo del SAT (SC-005) con valores que el XSD acepta.

## 4. Cuándo se omite (no repetir el XSD)

- **Decision**: la regla se omite para un impuesto cuando:
  - `TipoFactor` (sin espacios alrededor) no es `Tasa` ni `Cuota`. Esto cubre `Exento` y claves
    fuera de catálogo, que ya reporta el XSD. Una retención `Exento` la prohíbe otra regla del
    SAT, no esta.
  - `Base`, `TasaOCuota` o `Importe` falta, no se puede leer como número, usa notación
    exponencial, es negativo o tiene más de 6 decimales significativos (`fractionDigits` 6 del
    XSD; en XSD 1.0 los ceros finales no cuentan, así que se compara la escala sin ellos).
  - `Base` es cero (el XSD exige al menos `0.000001`).
- **Rationale**: FR-006 y el criterio de la constitución de no duplicar hallazgos del esquema.
  `amount()` acepta `1E3`, que el XSD rechaza; por eso esta regla revisa además que no haya
  exponente.
- **Alternatives considered**: no revisar `fractionDigits` y calcular con cualquier cantidad de
  decimales. Se descartó en la revisión del código: un valor con 7 decimales daba `XSD-001` y
  también `IMP-005`, el mismo error dos veces.

## 5. Ruta y valores del hallazgo

- **Decision**: ruta `NodePaths.attribute(impuesto, "Importe")`; `esperado` =
  `inferior.toPlainString() + " – " + superior.toPlainString()`; `encontrado` = el texto de
  `Importe` tal como viene en el XML, igual que `TOTAL-002`.
- **Rationale**: consistencia con `TOTAL-002` (FR-007).

## 6. Fixtures aislados

- **Decision**: derivar los fixtures de los existentes con `BrokenCfdis.withChanges`, ajustando
  los totales del comprobante para que solo aparezca el código nuevo:
  - `IMP_005_TRASLADO` (`imp-005/traslado.xml`), desde `Cfdis.ingreso()`: el primer `Traslado`
    de concepto pasa de `160.00` a `160.02` (rango `159.99 – 160.01`). El `Traslado` del
    comprobante y `TotalImpuestosTrasladados` pasan a `232.16`, y `Total` a `1683.06`.
  - `IMP_006_RETENCION` (`imp-006/retencion.xml`), desde `Cfdis.ingresoConRetencion()`: la
    `Retencion` de concepto pasa de `100.00` a `100.02` (rango `99.99 – 100.01`). La `Retencion`
    del comprobante y `TotalImpuestosRetenidos` pasan a `100.02`, y `Total` a `1583.02`.
- **Rationale**: un fixture debe provocar solo su código (como en v0.1). Con la suma ajustada no
  aparecen `IMP-001` a `IMP-004` ni `TOTAL-004`.
- **Verificación previa**: los fixtures válidos actuales tienen impuestos dentro de rango
  (`1000.00 × 0.16 = 160.00`, `450.90 × 0.16 = 72.144` → rango `72.14 – 72.15`,
  `1000.00 × 0.10 = 100.00`). Los fixtures `IMP-001` e `IMP-002` solo cambian los nodos del
  comprobante, así que no provocan `IMP-005` ni `IMP-006`.

## 7. Otros fixtures que podrían cambiar

- **Decision**: revisar en la implementación que ningún fixture existente produzca
  `IMP-005`/`IMP-006` por accidente; `CfdiValidatorTest` compara los hallazgos exactos de cada
  fixture y lo detectaría.
- **Rationale**: SC-003.
