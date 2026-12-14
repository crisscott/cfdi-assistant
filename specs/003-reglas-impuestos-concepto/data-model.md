# Data Model: Reglas de los impuestos por concepto (v0.3)

No hay entidades persistentes. Las reglas leen nodos del CFDI y un catálogo copiado al código, y
producen hallazgos con la forma existente (`Finding`).

## Entradas

| Campo | Fuente | Notas |
|---|---|---|
| `Comprobante.Fecha` | `@Fecha` | Solo la parte de fecha (`AAAA-MM-DD`); si no se lee, se omiten `IMP-015` a `IMP-017` |
| `Concepto.ObjetoImp` | `@ObjetoImp` | Sin espacios alrededor; claves `01`–`08` de `c_ObjetoImp` |
| `Concepto.Impuestos` | nodo hijo `cfdi:Impuestos` | Presente o ausente |
| `Impuesto.nodo` | `Traslado` o `Retencion` | De concepto, o `Traslado` del comprobante para `IMP-017` |
| `Impuesto.Impuesto` | `@Impuesto` | Sin espacios; `001` ISR, `002` IVA, `003` IEPS |
| `Impuesto.TipoFactor` | `@TipoFactor` | Sin espacios; `Tasa`, `Cuota` o `Exento` |
| `Impuesto.TasaOCuota` | `@TasaOCuota` | Decimal con el criterio de `schemaDecimal` (sin exponente, no negativo, hasta 6 decimales) |
| `Impuesto.Importe` | `@Importe` | Solo se revisa si existe (`IMP-012`, `IMP-013`) |

## Catálogo c_TasaOCuota (en `Catalogs`)

| Campo | Tipo | Notas |
|---|---|---|
| `TasaOCuota.range` | boolean | `true` para "Rango", `false` para "Fijo" |
| `TasaOCuota.min` | decimal | En "Fijo", igual a `max` |
| `TasaOCuota.max` | decimal | Valor fijo o máximo del rango |
| `TasaOCuota.impuesto` | clave `c_Impuesto` | `IVA` y "IVA Crédito aplicado del 50%" → `002`; `IEPS` → `003`; `ISR` → `001` |
| `TasaOCuota.factor` | `Tasa` o `Cuota` | |
| `TasaOCuota.traslado` | boolean | Columna "Traslado" = "Sí" |
| `TasaOCuota.retencion` | boolean | Columna "Retención" = "Sí" |
| `TasaOCuota.from` | fecha | Inicio de vigencia (serie de Excel convertida) |
| `TasaOCuota.to` | fecha o vacío | Fin de vigencia; ninguna fila lo tiene hoy |

Origen: hoja `c_TasaOCuota` de `catCFDI_V_4_20261204.xls` (19 filas).

## Reglas de ObjetoImp

| `ObjetoImp` | Nodo `Impuestos` | Restricción de impuestos | Código |
|---|---|---|---|
| `02` | Obligatorio | — | `IMP-007` si falta |
| `01`, `03`, `04`, `05` | Prohibido | — | `IMP-008` si existe |
| `06`, `08` | Opcional | Sin `002` ni `003` en traslados ni retenciones | `IMP-010` por nodo |
| `07` | Obligatorio (por el IEPS) | Sin `002`; al menos un `Traslado` con `003` | `IMP-011` |

`IMP-009`: nodo `Impuestos` de concepto presente sin `Traslados` ni `Retenciones`, con
cualquier `ObjetoImp`.

## Reglas de TipoFactor

| Nodo | `TipoFactor` | Condición de error | Código |
|---|---|---|---|
| Traslado de concepto | `Exento` | Trae `TasaOCuota` o `Importe` | `IMP-012` |
| Traslado de concepto | `Tasa` o `Cuota` | Falta `TasaOCuota` o `Importe` | `IMP-013` |
| Retención de concepto | `Exento` | Siempre | `IMP-014` |

## Regla de TasaOCuota

Un valor es válido si alguna fila del catálogo cumple: mismo `impuesto` y `factor`; columna del
nodo en "Sí" (`traslado` para traslados, `retencion` para retenciones); vigente en la fecha de
`Fecha`; y valor igual al fijo o dentro del rango (inclusivo).

| Nodo | Código |
|---|---|
| Traslado de concepto | `IMP-015` |
| Retención de concepto | `IMP-016` |
| Traslado del comprobante | `IMP-017` |

## Condiciones de omisión

| Condición | Reglas omitidas |
|---|---|
| `ObjetoImp` fuera de `01`–`08` | `IMP-007`, `IMP-008`, `IMP-010`, `IMP-011` |
| `Impuesto` fuera de `001`–`003` | `IMP-010`, `IMP-011` para ese nodo; `IMP-015` a `IMP-017` |
| `TipoFactor` fuera de `Tasa`, `Cuota`, `Exento` | `IMP-012` a `IMP-017` para ese nodo |
| `TipoFactor` `Exento` | `IMP-015` a `IMP-017` (lo cubren `IMP-012` e `IMP-014`) |
| `TasaOCuota` ausente o que el XSD rechaza | `IMP-015` a `IMP-017` |
| `Fecha` ilegible | `IMP-015` a `IMP-017` |
| `Fecha` anterior a la primera fila de ese `impuesto` y `factor` | `IMP-015` a `IMP-017` |

## Hallazgos (salida)

Todos de severidad error, con ruta, esperado y encontrado según
[research.md](research.md) §6.
