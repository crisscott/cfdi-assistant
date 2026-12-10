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
