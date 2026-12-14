# Fragmento: Importe de los impuestos por concepto

Respalda: spec v0.2 §3.3 (`IMP-005`, `IMP-006`).

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), pág. 77 del PDF

`Nodo: Concepto` › `Impuestos` › `Traslados` › `Traslado`.

Atributo `TipoFactor`:

> Si el valor registrado es Exento no se deben registrar los atributos TasaOCuota ni Importe.
> Si el valor registrado es Tasa o Cuota, se deben registrar los atributos TasaOCuota e Importe.

Atributo `Importe`:

> Calcular el límite inferior como:
> (Base - 10-NumDecimalesBase /2)*(TasaOCuota)
> y este resultado truncado con la cantidad de decimales que tenga registrado este atributo.
> Calcular el límite superior como:
> (Base + 10-NumDecimalesBase/2 - 10-12) *(TasaOCuota)
> y este resultado redondearlo hacia arriba con la cantidad de decimales que tenga registrado este atributo.
> El valor de este atributo debe ser mayor o igual que el límite inferior y menor o igual que el límite superior.

(En el PDF, `10-NumDecimalesBase` es 10 elevado a −NumDecimalesBase y `10-12` es 10⁻¹².)

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), pág. 78 del PDF

`Nodo: Concepto` › `Impuestos` › `Retenciones` › `Retencion`.

Atributo `TipoFactor`:

> Debe ser distinto de Exento.

Atributo `Importe`: el mismo cálculo de límites que en el traslado, con el mismo texto.

## Matriz de errores del CFDI 4.0 (versión 2026-03-25)

| Código | Descripción del SAT |
|---|---|
| `CFDI40180` | El valor del campo Importe o que corresponde a Traslado no se encuentra entre el limite inferior y superior permitido. |
| `CFDI40186` | El valor del campo Importe que corresponde a Retención no se encuentra entre el limite inferior y superior permitido. |

Sin diferencias con el Anexo 20.

## Notas para implementar

- `NumDecimalesBase` son los decimales escritos en `Base`; el truncado y el redondeo usan los decimales escritos en `Importe`.
- El `10⁻¹²` solo se resta en el límite superior y solo de la `Base`; no afecta a `TasaOCuota`.
- Un traslado `Exento` no tiene `Importe` y se omite.
- El ejemplo del PDF (MXN, 2 decimales, importe 924.224956: truncado 924.22, hacia arriba 924.23) sirve como prueba de borde.

---

# Fragmento: TipoFactor y TasaOCuota

Respalda: spec 003 (`IMP-012` a `IMP-017`).

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), págs. 77 y 78 del PDF

Traslado y retención de concepto, atributo `TasaOCuota` (mismo texto en los dos nodos):

> Si el valor registrado es fijo debe corresponder a un valor del catálogo c_TasaOCuota,
> coincidir con el tipo de impuesto registrado en el atributo Impuesto y el factor debe
> corresponder con el atributo TipoFactor.
> En caso contrario, si el valor registrado es variable debe corresponder al rango entre el
> valor mínimo y valor máximo señalado en el catálogo.

`TipoFactor` del traslado y de la retención: ver la primera parte de este archivo.

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), pág. 82 del PDF

`Elemento: Comprobante` › `Impuestos` › `Traslados` › `Traslado`, atributo `TasaOCuota`:

> El valor seleccionado debe corresponder a un valor donde la columna impuesto corresponda con
> el atributo impuesto y la columna factor corresponda con el atributo TipoFactor.

## Matriz de errores del CFDI 4.0 (versión 2026-03-25)

| Código | Descripción del SAT |
|---|---|
| `CFDI40177` | Si el valor registrado en el campo TipoFactor que corresponde a Traslado es Exento no se deben registrar los campos TasaOCuota ni Importe. |
| `CFDI40178` | Si el valor registrado en el campo TipoFactor que corresponde a Traslado es Tasa o Cuota, se deben registrar los campos TasaOCuota e Importe. |
| `CFDI40179` | El valor del campo TasaOCuota que corresponde a Traslado no contiene un valor del catálogo c_TasaOcuota o se encuentra fuera de rango. |
| `CFDI40184` | Si el valor registrado en el campo TipoFactor que corresponde a Retención debe ser distinto de Exento. |
| `CFDI40185` | El valor del campo TasaOCuota que corresponde a Retención, no contiene un valor del catálogo c_TasaOcuota o se encuentra fuera de rango. |
| `CFDI40219` | El valor seleccionado debe corresponder a un valor del catalogo donde la columna impuesto corresponda con el campo impuesto y la columna factor corresponda con el campo TipoFactor. |

Sin diferencias con el Anexo 20.

## Catálogo c_TasaOCuota (`catCFDI_V_4_20261204.xls`, hoja `c_TasaOCuota`)

| Rango o Fijo | Mínimo | Máximo | Impuesto | Factor | Traslado | Retención | Inicio de vigencia |
|---|---|---|---|---|---|---|---|
| Fijo | | 0.000000 | IVA | Tasa | Sí | No | 2022-01-01 |
| Fijo | | 0.160000 | IVA | Tasa | Sí | No | 2022-01-01 |
| Rango | 0.000000 | 0.160000 | IVA | Tasa | No | Sí | 2022-01-01 |
| Fijo | | 0.080000 | IVA Crédito aplicado del 50% | Tasa | Sí | No | 2022-01-01 |
| Fijo | | 0.265000 | IEPS | Tasa | Sí | Sí | 2022-01-01 |
| Fijo | | 0.300000 | IEPS | Tasa | Sí | Sí | 2022-01-01 |
| Fijo | | 0.530000 | IEPS | Tasa | Sí | Sí | 2022-01-01 |
| Fijo | | 0.500000 | IEPS | Tasa | Sí | Sí | 2022-01-01 |
| Fijo | | 1.600000 | IEPS | Tasa | Sí | Sí | 2022-01-01 |
| Fijo | | 0.304000 | IEPS | Tasa | Sí | Sí | 2022-01-01 |
| Fijo | | 0.250000 | IEPS | Tasa | Sí | Sí | 2022-01-01 |
| Fijo | | 0.090000 | IEPS | Tasa | Sí | Sí | 2022-01-01 |
| Fijo | | 0.080000 | IEPS | Tasa | Sí | Sí | 2022-01-01 |
| Fijo | | 0.070000 | IEPS | Tasa | Sí | Sí | 2022-01-01 |
| Fijo | | 0.060000 | IEPS | Tasa | Sí | Sí | 2022-01-01 |
| Fijo | | 0.030000 | IEPS | Tasa | Sí | No | 2022-01-01 |
| Fijo | | 0.000000 | IEPS | Tasa | Sí | No | 2022-01-01 |
| Rango | 0.000000 | 72.160500 | IEPS | Cuota | Sí | Sí | 2026-01-01 |
| Rango | 0.000000 | 0.350000 | ISR | Tasa | No | Sí | 2022-01-01 |

Ninguna fila tiene fin de vigencia. El `.xls` guarda las fechas como serie de Excel (`44562` es el
2022-01-01 y `46023` el 2026-01-01).

## Notas para implementar

- Se compara por valor numérico: `0.16` y `0.160000` son el mismo valor.
- Solo cuentan las filas vigentes en la `Fecha` del comprobante. Si la `Fecha` es anterior a la
  primera fila de ese impuesto y factor (IEPS `Cuota` antes de 2026), la regla se omite: el
  catálogo actual no trae las filas anteriores.
- Un traslado del comprobante `Exento` no trae `TasaOCuota` y se omite.
