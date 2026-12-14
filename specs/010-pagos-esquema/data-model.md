# Data Model: Comprobante de pago (v0.5)

| Campo | Valor esperado en un comprobante P |
|---|---|
| `Comprobante.TipoDeComprobante` | `P` si existe `pago20:Pagos`; con `P`, exactamente un `pago20:Pagos` |
| `Comprobante.Exportacion` | `01` |
| `Comprobante.Moneda` | `XXX` |
| `Comprobante.Total` | 0 (numérico) |
| `Comprobante.CondicionesDePago`, `Comprobante.Descuento`, `Comprobante.TipoCambio` | ausentes |
| `Receptor.UsoCFDI` | `CP01` |
| `Conceptos` | un solo `Concepto` |
| `Concepto.ClaveProdServ` / `ClaveUnidad` / `Descripcion` / `ObjetoImp` | `84111506` / `ACT` / `Pago` / `01` |
| `Concepto.Cantidad` | 1 (numérico) |
| `Concepto.ValorUnitario`, `Concepto.Importe` | 0 (numérico) |
| `Concepto.NoIdentificacion`, `Concepto.Unidad` | ausentes |
| Hijos de `Concepto` | solo `ACuentaTerceros` |
