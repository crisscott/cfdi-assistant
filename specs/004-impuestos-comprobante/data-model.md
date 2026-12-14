# Data Model: Reglas de los impuestos del comprobante (v0.3)

## Entradas

| Campo | Fuente | Notas |
|---|---|---|
| `Impuestos.TotalImpuestosRetenidos` | `Comprobante/Impuestos/@TotalImpuestosRetenidos` | Presente o ausente |
| `Impuestos.TotalImpuestosTrasladados` | `Comprobante/Impuestos/@TotalImpuestosTrasladados` | Presente o ausente |
| `Retencion.Impuesto` | `Comprobante/Impuestos/Retenciones/Retencion/@Impuesto` | Sin espacios |
| `Retencion.Importe` | `…/Retencion/@Importe` | Decimales ≤ moneda |
| `Traslado.Impuesto` | `Comprobante/Impuestos/Traslados/Traslado/@Impuesto` | Sin espacios |
| `Traslado.TipoFactor` | `…/Traslado/@TipoFactor` | Sin espacios |
| `Traslado.TasaOCuota` | `…/Traslado/@TasaOCuota` | Comparación numérica; ausente en `Exento` |
| `Traslado.Base`, `Traslado.Importe` | `…/Traslado/@Base`, `@Importe` | Decimales ≤ moneda |
| `ConceptoTraslado.TipoFactor` | `Conceptos/Concepto/Impuestos/Traslados/Traslado/@TipoFactor` | Decide si `IMP-019` aplica |

## Reglas

| Código | Condición |
|---|---|
| `IMP-018` | Existe `Retenciones` y falta `TotalImpuestosRetenidos` |
| `IMP-019` | Existe `Traslados`, falta `TotalImpuestosTrasladados` y algún `ConceptoTraslado.TipoFactor` es `Tasa` o `Cuota` |
| `IMP-020` | `Retencion.Impuesto` igual al de una retención anterior |
| `IMP-021` | (`Traslado.Impuesto`, `Traslado.TipoFactor`, `Traslado.TasaOCuota`) igual a la de un traslado anterior |
| `TOTAL-005` | `Retencion.Importe`, `Traslado.Base` o `Traslado.Importe` con más decimales que la moneda |

Rutas y valores: ver [research.md](research.md) §1.
