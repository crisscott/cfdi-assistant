# Research: Mercancías de comercio exterior (v0.7)

## 1. Decisiones

- **Relación concepto–mercancía**: por `NoIdentificacion`. Una mercancía sin concepto es
  `CCE-023`; su grupo no se compara con importes.
- **Rangos**: `10-NumDecimales` del estándar es 10 elevado a `-NumDecimales`. El límite inferior
  se trunca y el superior se redondea hacia arriba a centésimas, igual que el `Importe` en
  `AmountRules`.
- **Tipo de cambio**: el estándar aplica los decimales de `TipoCambio` a los dos tipos de cambio;
  se usa el menor número de decimales de `TipoCambio` y `TipoCambioUSD`, que da el rango más
  amplio de ambas lecturas. Sin `TipoCambio` se toma 1; con moneda XXX no se convierte.
- **`CCE-028`** solo en ingresos y egresos, por `NoIdentificacion`, y no si alguna mercancía del
  grupo tiene `ValorDolares` 0 o 1.
- **Servicios** (`CCE-029`): `UnidadAduana` 99 o un concepto relacionado con `ClaveUnidad` E48.
- **Muestras** (`CCE-030`): sin descuentos el máximo es 0.
- **Fuera de alcance**: `CCE161`, `CCE162` y `CCE167` (vigencia y "UMT" de
  `c_FraccionArancelaria`).
- **Fixtures previos**: `BrokenCfdis.withComercioExterior` ya arma mercancías de servicio (E48,
  sin fracción, `ValorDolares` 0), así que `EXT-005`, `EXT-008`, `ADUANA-005` y los de las specs
  016 y 017 no cambian.

## 2. Fixtures

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `cce-022/sin-no-identificacion.xml` | segundo concepto sin NoIdentificacion | `CCE-022` (y `CCE-023` de su mercancía) |
| `cce-023/mercancia-sin-concepto.xml` | mercancía PROD-999 | `CCE-023` |
| `cce-024/mercancia-repetida.xml` | segunda mercancía repetida con ValorDolares 0 | `CCE-024` |
| `cce-025/cantidad-traslado.xml` | traslado con Cantidad 1.0000 | `CCE-025` |
| `cce-026/unidad-traslado.xml` | traslado con Unidad Pieza | `CCE-026` |
| `cce-027/total-usd.xml` | TotalUSD 1250.01 | `CCE-027` |
| `cce-028/valor-dolares-importe.xml` | ValorDolares 1001.00 por un importe de 1000.00 | `CCE-028` |
| `cce-029/fraccion-servicio.xml` | fracción en un servicio | `CCE-029` |
| `cce-030/muestras.xml` | fracción 9801000100 sin descuento | `CCE-030` |
| `cce-031/sin-cantidad-aduana.xml` | mercancía sin CantidadAduana | `CCE-031` |
| `cce-032/valor-unitario-aduana.xml` | ValorUnitarioAduana 0 | `CCE-032` |
| `cce-033/valor-dolares-aduana.xml` | CantidadAduana 6 a 50.00 con ValorDolares 250.00 | `CCE-033` |
