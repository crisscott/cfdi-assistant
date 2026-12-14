# Fragmento: Tipo de comprobante y moneda

Respalda: spec 005 (`TIPO-001` a `TIPO-005`, `MONEDA-001` a `MONEDA-004` y el alcance de
`TOTAL-001`).

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), pág. 71 del PDF

`FormaPago`:

> Si el valor registrado en el atributo TipoDeComprobante es “T”, “N” o “P” este atributo no
> debe existir.

`SubTotal`:

> Cuando el TipoDeComprobante sea “I”, “E” o “N”, el importe registrado en el atributo debe ser
> igual al redondeo de la suma de los importes de los conceptos registrados.
> Cuando el TipoDeComprobante sea “T” o “P” el importe registrado en el atributo debe ser igual
> a cero.

`Moneda`:

> Si es diferente de MXN y XXX, debe existir el tipo de cambio.
> Si es XXX no debe existir el tipo de cambio, si es MXN puede omitirse el atributo TipoCambio y
> si se incluye debe tener el valor "1".

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), pág. 73 del PDF

`TipoDeComprobante`:

> Se debe omitir el atributo Descuento de los conceptos cuando el TipoDeComprobante es “T” o “P”.
> Se debe omitir el elemento Impuestos cuando el TipoDeComprobante es “T”, “P” o “N”.
> Se debe omitir los atributos FormaPago y MetodoPago cuando el TipoDeComprobante es “T”o “P”.

`MetodoPago`:

> Si el valor registrado en el atributo TipoDeComprobante es “T” o “P” este atributo no debe
> existir.

## Matriz de errores del CFDI 4.0 (versión 2026-03-25)

| Código | Validación (columna de la Matriz) |
|---|---|
| `CFDI40103` | Si existe el tipo de comprobante T, N o P el campo FormaPago no debe existir. |
| `CFDI40108` | El TipoDeComprobante es I,E o N, el importe registrado en el campo no es igual al redondeo de la suma de los importes de los conceptos registrados. |
| `CFDI40109` | Si el comprobante es T o P el importe debe ser 0, o cero con decimales. |
| `CFDI40111` | Cuando el TipoDeComprobante sea I, E o N y algún concepto incluya el atributo Descuento, debe existir este atributo y debe ser igual al redondeo de la suma de los atributos Descuento registrados en los conceptos; en otro caso se debe omitir este atributo. (Descripción: El TipoDeComprobante no es I,E o N, y un concepto incluye el campo descuento.) |
| `CFDI40114` | Si este atributo es MXN, puede omitirse el atributo TipoCambio, pero si se incluye, debe tener el valor "1". |
| `CFDI40115` | Este atributo es requerido cuando el atributo Moneda tenga un valor distinto de MXN y XXX. |
| `CFDI40116` | Este atributo no se debe registrar cuando el atributo Moneda tenga el valor XXX. |
| `CFDI40117` | Este atributo debe cumplir con el patrón [0-9]{1,18}(.[0-9]{1,6})?. |
| `CFDI40125` | Se debe omitir el atributo MetodoPago cuando el TipoDeComprobante es T o P. |
| `CFDI40201` | Cuando el TipoDeComprobante sea T o P, este elemento no debe existir. |

## Diferencia con el Anexo 20

El Anexo 20 pide omitir el nodo `Impuestos` también en nómina (N); la Matriz (`CFDI40201`) solo
en T y P. Manda la Matriz.

## Notas para implementar

- El punto del patrón de `CFDI40117` es literal; `xs:decimal` acepta además `+17.5`, `17.` y
  `.5`, que el patrón rechaza.
- `CFDI40108` limita `TOTAL-001` a I, E y N.
