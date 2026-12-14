# Fragmento: Montos, monedas y cuentas del complemento de pagos 2.0

Respalda: spec 011 (`PAGO-008` a `PAGO-023`).

## Estándar del complemento para recepción de pagos 2.0 (revisión B)

`Complemento_de_Pagos20_RevB.pdf`, sección 4 "Validaciones adicionales a realizar por el Proveedor".

Pág. 57, `Pagos/Totales`, atributo `MontoTotalPagos`:

> El valor de este atributo debe ser igual al redondeo de la suma del resultado de multiplicar cada
> uno de los atributos Monto por el valor registrado en el atributo TipoCambioP de cada nodo Pago.
> […] Resultado se expresa en MXN

Págs. 57 y 58, nodo `Pago`:

> FormaDePagoP
> Validar El valor registrado debe ser diferente de 99.
> Con base en el valor registrado en este atributo, se debe verificar si los atributos definidos en
> el catálogo son opcionales, obligatorios o no se deben registrar; si el catálogo tiene un patrón
> para el atributo se debe verificar que éste se cumpla […]
> MonedaP
> Validar No debe contener el valor “XXX”
> Si es diferente de MXN, debe existir información en el atributo TipoCambioP
> Si es MXN, se debe registrar el valor “1” en el atributo TipoCambioP.
> Tomar del catálogo de monedas la cantidad de decimales que acepta la divisa y el importe del
> atributo Pagos:Pago:Monto debe ser registrado hasta esa cantidad de decimales (cero y hasta
> cuatro decimales).
> Monto
> Validar • Cuando la moneda registrada en el Documento Relacionado sea igual a la del Pago, la
> suma de los valores registrados en el nodo DoctoRelacionado, atributo ImpPagado, debe ser menor
> o igual que el valor del atributo Monto.

Pág. 60:

> • El valor del Monto debe ser mayor a cero (0).
> TipoCadPago
> Validar Se debe omitir si el pago no es bancarizado.
> Si existe este atributo es obligatorio registrar los atributos “CertificadoPago”, “CadenaPago” y
> “SelloPago”, en otro caso estos atributos no deben existir.

Pág. 61, nodo `DoctoRelacionado`:

> MonedaDR
> Validar No debe contener el valor “XXX”.
> Si el valor de este atributo es diferente al valor registrado en el atributo MonedaP, se debe
> registrar información en el atributo EquivalenciaDR, en otro caso, se debe registrar el valor “1”
> en el atributo EquivalenciaDR.
> Considerar que para los importes registrados en los atributos “ImpSaldoAnt”, “ImpPagado” e
> “ImpSaldoInsoluto” de éste nodo, deben corresponder a esta moneda y ser redondeados hasta la
> cantidad de decimales que soporte.
> ImpSaldoAnt
> Validar Debe ser mayor a 0.
> ImpPagado
> Validar Debe ser mayor a 0.
> ImpSaldoInsoluto
> Validar Debe ser mayor o igual a 0 y debe calcularse de los atributos: ImpSaldoAnt menos el
> ImpPagado.

## Matriz de errores del complemento de pagos 2.0 (revisión B)

| Código | Validación (columna de la Matriz) |
|---|---|
| `CRP20211` | El valor de este atributo debe ser igual al redondeo de la suma del resultado de multiplicar cada uno de los atributos Monto por el valor registrado en el atributo TipoCambioP de cada nodo Pago. |
| `CRP20212` | El valor registrado debe ser diferente de 99. |
| `CRP20213` | El atributo MonedaP debe ser diferente de "XXX". |
| `CRP20214` | Si el atributo MonedaP es diferente de MXN, debe existir información en el atributo TipoCambioP. |
| `CRP20215` | Si el atributo MonedaP es MXN, se debe registrar el valor "1" en el atributo TipoCambioP. |
| `CRP20217` | Cuando la moneda registrada en el Documento Relacionado sea igual a la del Pago, la suma de los valores registrados en el nodo DoctoRelacionado, atributo ImpPagado, debe ser menor o igual que el valor de este atributo. |
| `CRP20218` | Debe ser mayor a 0. |
| `CRP20219` | Considerar que para el monto, se debe registrar el número de decimales de acuerdo al tipo de moneda expresado en el atributo MonedaP […] |
| `CRP20221` | Cuando el valor del campo FormaDePagoP sea diferente a la clave 02, 03, 04, 05, 06, 28 y 29, entonces este atributo no debe existir. (RfcEmisorCtaOrd) |
| `CRP20223` | Cuando se utilice el RFC genérico XEXX010101000 en el campo RfcEmisorCtaOrd, entonces el campo NomBancoOrdExt debe ser requerido. |
| `CRP20224` | Cuando el valor del campo FormaDePagoP sea diferente a la clave 02, 03, 04, 05, 06, 28 y 29, entonces este atributo no debe existir. (CtaOrdenante) |
| `CRP20225` | Si existe el atributo CtaOrdenante debe cumplir con el patrón especificado en el catálogo c_FormaPago |
| `CRP20226` | Si existe el atributo CtaBeneficiario debe cumplir con el patrón especificado en el catálogo c_FormaPago |
| `CRP20227` | Cuando el valor del campo FormaDePagoP sea diferente a la clave 02, 03, 04, 05, 28 y 29, entonces este atributo no debe existir. (RfcEmisorCtaBen) |
| `CRP20228` | Cuando el valor del campo FormaDePagoP sea diferente a la clave 02, 03, 04, 05, 28 y 29, entonces este atributo no debe existir. (CtaBeneficiario) |
| `CRP20229` | SI el valor del atributo FormaDePagoP es diferente a la clave 03, el atributo TipoCadPago no debe existir. |
| `CRP20230`, `20232`, `20234` | Si existe el campo TipoCadPago es obligatorio registrar los campos "CertPago", "CadPago" y “SelloPago”. |
| `CRP20231`, `20233`, `20235` | Si no existe el campo TipoCadPago no se deben registrar los campos "CertPago", "CadPago" y “SelloPago”. |
| `CRP20236` | El atributo MonedaP debe ser diferente de "XXX". (MonedaDR) |
| `CRP20237` | Si el valor del atributo MonedaDR es diferente al valor registrado en el atributo MonedaP, se debe registrar información en el atributo EquivalenciaDR. |
| `CRP20238` | Si el valor del atributo MonedaDR es igual al valor registrado en el atributo MonedaP en cada Documento Relacionado, se debe registrar el valor "1" en el atributo EquivalenciaDR. |
| `CRP20239`, `20241` | Debe ser mayor a cero (ImpSaldoAnt, ImpPagado) |
| `CRP20240`, `20242`, `20243` | […] deben corresponder a la moneda registrada en el campo MonedaDR y ser redondeados hasta la cantidad de decimales que soporte. |
| `CRP20244` | Debe ser mayor o igual a 0 y debe calcularse de los atributos: ImpSaldoAnt menos el ImpPagado, |

## Catálogo `c_FormaPago` (`catCFDI_V_4_20261204.xls`)

| c_FormaPago | Patrón para cuenta ordenante | Patrón para cuenta Beneficiaria |
|---|---|---|
| `02` | `[0-9]{11}\|[0-9]{18}` | `[0-9]{10,11}\|[0-9]{15,16}\|[0-9]{18}\|[A-Z0-9_]{10,50}` |
| `03` | `[0-9]{10}\|[0-9]{16}\|[0-9]{18}` | `[0-9]{10}\|[0-9]{18}` |
| `04` | `[0-9]{16}` | `[0-9]{10,11}\|[0-9]{15,16}\|[0-9]{18}\|[A-Z0-9_]{10,50}` |
| `05` | `[0-9]{10,11}\|[0-9]{15,16}\|[0-9]{18}\|[A-Z0-9_]{10,50}` | `[0-9]{10,11}\|[0-9]{15,16}\|[0-9]{18}\|[A-Z0-9_]{10,50}` |
| `06` | `[0-9]{10}` | No |
| `28` | `[0-9]{16}` | `[0-9]{10,11}\|[0-9]{15,16}\|[0-9]{18}\|[A-Z0-9_]{10,50}` |
| `29` | `[0-9]{15,16}` | `[0-9]{10,11}\|[0-9]{15,16}\|[0-9]{18}\|[A-Z0-9_]{10,50}` |

Las demás claves (salvo `99`) tienen "No" en ambas columnas.

## Notas para implementar

- `MontoTotalPagos` se compara con la suma redondeada a 2 decimales (MXN). Un pago en MXN sin
  `TipoCambioP` cuenta con 1 (y `PAGO-010` lo reporta).
- `CRP20217` solo se revisa si todos los documentos relacionados están en la moneda del pago. Con
  monedas distintas (`CRP20275` a `CRP20277`) el estándar y la guía publican la fórmula de los
  límites solo como imagen; sin texto citable, no se implementa.
- Los decimales se cuentan como están escritos, igual que `TOTAL-005`; con XXX no se revisan
  (ya lo reporta `PAGO-009`).
