# Data Model: Reglas por tipo de comprobante y moneda (v0.3)

| Campo | Notas |
|---|---|
| `Comprobante.TipoDeComprobante` | Sin espacios; `I`, `E`, `T`, `N`, `P` |
| `Comprobante.FormaPago` | Presente o ausente |
| `Comprobante.MetodoPago` | Presente o ausente |
| `Comprobante.SubTotal` | Decimal; comparación con cero por valor |
| `Comprobante.Moneda` | Sin espacios; clave de `c_Moneda` |
| `Comprobante.TipoCambio` | Decimal del XSD; patrón del SAT |
| `Comprobante.Impuestos` | Nodo presente o ausente |
| `Concepto.Descuento` | Presente o ausente |

| Código | Condición |
|---|---|
| `TIPO-001` | `TipoDeComprobante` ∈ {T, N, P} y existe `FormaPago` |
| `TIPO-002` | ∈ {T, P} y existe `MetodoPago` |
| `TIPO-003` | ∈ {T, P} y `SubTotal` ≠ 0 |
| `TIPO-004` | ∈ {T, P} y un `Concepto.Descuento` existe |
| `TIPO-005` | ∈ {T, P} y existe `Comprobante.Impuestos` |
| `MONEDA-001` | `Moneda` = MXN, `TipoCambio` existe y ≠ 1 |
| `MONEDA-002` | `Moneda` conocida ∉ {MXN, XXX} y falta `TipoCambio` |
| `MONEDA-003` | `Moneda` = XXX y existe `TipoCambio` |
| `MONEDA-004` | `TipoCambio` aceptado por el XSD y no cumple `[0-9]{1,18}(\.[0-9]{1,6})?` |
| `TOTAL-001` | Solo si `TipoDeComprobante` ∉ {T, P} |
