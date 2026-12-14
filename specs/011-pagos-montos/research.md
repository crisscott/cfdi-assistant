# Research: Montos, monedas y cuentas del complemento de pagos (v0.5)

## 1. Decisiones

- **MontoTotalPagos**: suma de `Monto × TipoCambioP` redondeada (mitad hacia arriba) a 2
  decimales, porque "Resultado se expresa en MXN". Un pago MXN sin `TipoCambioP` cuenta con 1.
- **Suma de ImpPagado** (`CRP20217`): solo si todos los documentos están en la moneda del pago.
  Con monedas distintas, la fórmula de límites (`CRP20275` a `CRP20277`) solo aparece como
  imagen en el estándar y en la guía; no hay texto que citar, así que no se implementa.
- **Decimales**: como están escritos (igual que `TOTAL-005`), con `Currencies`; con XXX no se
  revisan.
- **Cuentas**: los conjuntos de `CRP20221`/`20224` (02, 03, 04, 05, 06, 28, 29) y
  `CRP20227`/`20228` (02, 03, 04, 05, 28, 29) coinciden con las columnas de `c_FormaPago`.
- **Alternativa descartada**: un código por atributo (habría 30 códigos para 6 tipos de regla).

## 2. Fixtures

Todos parten de `valid/pago.xml` y cambian solo lo indicado (`BrokenCfdis.withPagoChanges`):

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `pago-008/forma-99.xml` | FormaDePagoP 99 | `PAGO-008` |
| `pago-009/moneda-xxx.xml` | MonedaP XXX | `PAGO-009` |
| `pago-010/sin-tipo-cambio.xml` | sin TipoCambioP | `PAGO-010` |
| `pago-011/usd-sin-tipo-cambio.xml` | MonedaP USD sin TipoCambioP | `PAGO-011` |
| `pago-012/imp-pagado-cero.xml` | ImpPagado 0, saldo insoluto 1160.00 | `PAGO-012` |
| `pago-013/decimales.xml` | Monto 1160.001 | `PAGO-013` |
| `pago-014/saldo-insoluto.xml` | ImpSaldoInsoluto 10.00 | `PAGO-014` |
| `pago-015/sin-equivalencia.xml` | MonedaDR USD sin EquivalenciaDR | `PAGO-015` |
| `pago-016/equivalencia.xml` | EquivalenciaDR 2 | `PAGO-016` |
| `pago-017/pagado-mayor.xml` | ImpSaldoAnt e ImpPagado 1200.00 | `PAGO-017` |
| `pago-018/monto-total.xml` | MontoTotalPagos 1160.01 | `PAGO-018` |
| `pago-019/cuenta-efectivo.xml` | forma 01 con CtaOrdenante | `PAGO-019` |
| `pago-020/sin-banco-extranjero.xml` | RfcEmisorCtaOrd XEXX010101000 | `PAGO-020` |
| `pago-021/patron-cuenta.xml` | CtaOrdenante de 11 dígitos con forma 03 | `PAGO-021` |
| `pago-022/sin-sello-pago.xml` | TipoCadPago sin SelloPago | `PAGO-022` |
| `pago-023/sin-tipo-cad-pago.xml` | CadPago sin TipoCadPago | `PAGO-023` |
