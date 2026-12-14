# Data Model: Descuentos y ValorUnitario (v0.3)

| Campo | Notas |
|---|---|
| `Comprobante.Descuento` | Decimal; ≤ `Comprobante.SubTotal` |
| `Comprobante.TipoDeComprobante` | Sin espacios; I, E, N activan `TOTAL-009` |
| `Concepto.Descuento` | Decimal; ≤ `Concepto.Importe`; escala ≤ escala de `Importe` |
| `Concepto.ValorUnitario` | Decimal; > 0 en I, E y N |
| `Parte.ValorUnitario` | Decimal opcional; > 0 |

Valores que el XSD rechaza se omiten (`AmountRules.schemaDecimal`).
