# Data Model: Montos, monedas y cuentas del complemento de pagos (v0.5)

| Campo | Regla |
|---|---|
| `Pago.FormaDePagoP` | ≠ 99; decide qué cuentas y `TipoCadPago` se permiten |
| `Pago.MonedaP` | ≠ XXX; MXN ⇒ `TipoCambioP` = 1; otra ⇒ `TipoCambioP` presente |
| `Pago.Monto` | > 0; decimales ≤ los de `MonedaP`; ≥ Σ `ImpPagado` (misma moneda) |
| `Pago.CtaOrdenante`, `Pago.CtaBeneficiario` | patrón de `c_FormaPago` |
| `Pago.RfcEmisorCtaOrd` | XEXX010101000 ⇒ `NomBancoOrdExt` |
| `Pago.TipoCadPago` | ⇔ `CertPago`, `CadPago`, `SelloPago` |
| `DoctoRelacionado.MonedaDR` | ≠ XXX; ≠ `MonedaP` ⇒ `EquivalenciaDR`; = `MonedaP` ⇒ `EquivalenciaDR` = 1 |
| `DoctoRelacionado.ImpSaldoAnt`, `DoctoRelacionado.ImpPagado` | > 0; decimales ≤ los de `MonedaDR` |
| `DoctoRelacionado.ImpSaldoInsoluto` | = `ImpSaldoAnt − ImpPagado`, ≥ 0 |
| `Totales.MontoTotalPagos` | = redondeo a 2 decimales de Σ `Monto × TipoCambioP` |
