# Data Model: Mercancías de comercio exterior (v0.7)

| Campo | Regla |
|---|---|
| `cfdi:Concepto.NoIdentificacion` | obligatorio con el complemento |
| `cce20:Mercancia.NoIdentificacion` | igual al de algún concepto; sin repetir con la misma fracción |
| `cfdi:Concepto.Cantidad`, `ValorUnitario`, `Unidad` | T y mercancía sin `CantidadAduana` ⇒ patrones del estándar y `c_UnidadAduana` |
| `cce20:ComercioExterior.TotalUSD` | Σ `ValorDolares` redondeada a centésimas |
| Σ `ValorDolares` por `NoIdentificacion` | I/E ⇒ dentro de Σ `Importe` × `TipoCambio` ÷ `TipoCambioUSD` con márgenes |
| `cce20:Mercancia.FraccionArancelaria` | no en servicios (99 / E48); obligatoria en lo demás |
| Muestras (9801000100) | Σ `ValorDolares` ≤ Σ `Descuento` en dólares |
| `CantidadAduana`, `UnidadAduana`, `ValorUnitarioAduana` | los tres o ninguno; en todas si alguna los tiene o un `NoIdentificacion` se repite |
| `ValorUnitarioAduana` | `UnidadAduana` ≠ 99 ⇒ > 0 |
| `ValorDolares` con `CantidadAduana` | dentro de `CantidadAduana` × `ValorUnitarioAduana` con márgenes, o 0 o 1 |
