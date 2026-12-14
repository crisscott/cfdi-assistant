# Research: Reglas por tipo de comprobante y moneda (v0.3)

## 1. Códigos, rutas y valores

| Código | Matriz | Ruta | Esperado | Encontrado |
|---|---|---|---|---|
| `TIPO-001` | `CFDI40103` | `/cfdi:Comprobante/@FormaPago` | `null` | valor |
| `TIPO-002` | `CFDI40125` | `/cfdi:Comprobante/@MetodoPago` | `null` | valor |
| `TIPO-003` | `CFDI40109` | `/cfdi:Comprobante/@SubTotal` | `0` | valor |
| `TIPO-004` | `CFDI40111` | `…/Concepto[n]/@Descuento` | `null` | valor |
| `TIPO-005` | `CFDI40201` | `/cfdi:Comprobante/cfdi:Impuestos` | `null` | `Impuestos` |
| `MONEDA-001` | `CFDI40114` | `/cfdi:Comprobante/@TipoCambio` | `1` | valor |
| `MONEDA-002` | `CFDI40115` | `/cfdi:Comprobante/@Moneda` | `TipoCambio` | moneda |
| `MONEDA-003` | `CFDI40116` | `/cfdi:Comprobante/@TipoCambio` | `null` | valor |
| `MONEDA-004` | `CFDI40117` | `/cfdi:Comprobante/@TipoCambio` | `[0-9]{1,18}(.[0-9]{1,6})?` | valor |

- **Decision**: familias nuevas `TIPO-*` y `MONEDA-*`. **Rationale**: no son catálogos ni
  importes; un nombre propio ayuda a quien lee el reporte.
- **Decision**: el punto del patrón del SAT se toma literal (`\.`), que es lo que quiere decir.

## 2. Omisiones

- `TipoDeComprobante` fuera de `I`, `E`, `T`, `N`, `P`: se omiten `TIPO-*` y no cambia
  `TOTAL-001` (se sigue revisando).
- `SubTotal` que el XSD rechaza: se omite `TIPO-003`.
- `MONEDA-002` solo con monedas conocidas por `Currencies` (copiadas de `c_Moneda`).
- `TipoCambio` que el XSD rechaza (no decimal, más de 6 decimales o menor que 0.000001): se omiten
  `MONEDA-001` y `MONEDA-004`.

## 3. Fixtures

`Cfdis.traslado()`: T, `Moneda` XXX, `SubTotal` 0, `Total` 0, sin `FormaPago` ni `MetodoPago`,
receptor con `UsoCFDI` S01, un concepto `ObjetoImp` 01 de 1 × 1000.00 sin impuestos ni nodo
`Impuestos` del comprobante.

| Fixture | Base | Cambio | Hallazgos |
|---|---|---|---|
| `valid/traslado.xml` | traslado | — | — |
| `tipo-001/forma-pago.xml` | traslado | `FormaPago` 99 | `TIPO-001` |
| `tipo-002/metodo-pago.xml` | traslado | `MetodoPago` PUE | `TIPO-002` |
| `tipo-003/subtotal.xml` | traslado | `SubTotal` 1000, `Total` 1000 | `TIPO-003` |
| `tipo-004/descuento.xml` | traslado | `Descuento` 10.00 en el concepto | `TIPO-004` |
| `tipo-005/impuestos.xml` | traslado | nodo `Impuestos` vacío del comprobante | `TIPO-005` |
| `moneda-001/tipo-cambio-mxn.xml` | ingreso | `TipoCambio` 17.5 | `MONEDA-001` |
| `moneda-002/sin-tipo-cambio.xml` | ingreso | `Moneda` USD | `MONEDA-002` |
| `moneda-003/tipo-cambio-xxx.xml` | traslado | `TipoCambio` 1 | `MONEDA-003` |
| `moneda-004/patron.xml` | ingreso | `Moneda` USD, `TipoCambio` `17.` | `MONEDA-004` |

En `tipo-003`, `TOTAL-004` no aparece porque `Total` = `SubTotal`. En `tipo-004`, `TOTAL-003`
compara el `Descuento` del comprobante solo si existe; `TOTAL-002` revisa `Importe`, no el
descuento.
