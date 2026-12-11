# Data Model: Límites de los impuestos por concepto

No hay entidades persistentes. La regla lee nodos del CFDI y produce hallazgos con la forma
existente (`Finding`).

## Impuesto de concepto (entrada)

| Campo | Fuente | Notas |
|---|---|---|
| `ImpuestoConcepto.tipo` | nombre del nodo | `Traslado` → `IMP-005`; `Retencion` → `IMP-006` |
| `ImpuestoConcepto.TipoFactor` | `@TipoFactor` | Se lee sin espacios alrededor. Solo se revisan `Tasa` y `Cuota` |
| `ImpuestoConcepto.Base` | `@Base` | Decimal > 0; `d` = decimales escritos |
| `ImpuestoConcepto.TasaOCuota` | `@TasaOCuota` | Decimal ≥ 0 |
| `ImpuestoConcepto.Importe` | `@Importe` | Decimal ≥ 0; `s` = decimales escritos |

Nodos que se recorren:

- `cfdi:Conceptos/cfdi:Concepto/cfdi:Impuestos/cfdi:Traslados/cfdi:Traslado`
- `cfdi:Conceptos/cfdi:Concepto/cfdi:Impuestos/cfdi:Retenciones/cfdi:Retencion`

No se recorren los impuestos de `cfdi:Parte` ni de complementos.

## Rango permitido (derivado)

| Campo | Cálculo |
|---|---|
| `Rango.inferior` | `(Base − 10^-d / 2) × TasaOCuota`, truncado a `s` decimales |
| `Rango.superior` | `(Base + 10^-d / 2 − 10^-12) × TasaOCuota`, redondeado hacia arriba a `s` decimales |

Regla de validación: `Rango.inferior ≤ Importe ≤ Rango.superior` (límites inclusivos).

## Condiciones de omisión

| Condición | Motivo |
|---|---|
| `TipoFactor` distinto de `Tasa` y `Cuota` (incluye `Exento`) | No lleva importe calculable o el XSD ya lo rechaza |
| `Base`, `TasaOCuota` o `Importe` ausente | Lo reporta el XSD u otra regla del SAT |
| Valor que no se lee como número, con exponente, negativo o con más de 6 decimales significativos | Lo reporta el XSD (`fractionDigits` 6, sin contar ceros finales) |
| `Base` igual a cero | El XSD exige `Base ≥ 0.000001`; con 6 decimales como máximo, toda `Base` positiva lo cumple |

## Hallazgo (salida)

| Campo | `IMP-005` | `IMP-006` |
|---|---|---|
| `codigo` | `IMP-005` | `IMP-006` |
| `severidad` | error | error |
| `ruta` | `@Importe` del `Traslado` | `@Importe` de la `Retencion` |
| `esperado` | `inferior – superior` | `inferior – superior` |
| `encontrado` | texto de `Importe` | texto de `Importe` |
| Matriz de errores | `CFDI40180` | `CFDI40186` |

Se produce un hallazgo por cada impuesto fuera de rango.
