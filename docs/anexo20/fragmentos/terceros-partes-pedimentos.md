# Fragmento: Terceros, partes y pedimentos

Respalda: spec 008 (`ADUANA-001` a `ADUANA-005`, `TERC-001`, `TERC-002` y `TOTAL-011`).

## Anexo 20 de la RMF 2022 (DOF 2022-01-13)

Pág. 79 del PDF, `Concepto/ACuentaTerceros`, atributo `RfcACuentaTerceros`:

> El valor registrado en este atributo deber ser diferente al valor registrado en los atributos
> Rfc de los nodos Emisor y Receptor.

Págs. 79 y 80 del PDF, `Concepto/InformacionAduanera` y `Concepto/Parte/InformacionAduanera`,
atributo `NumeroPedimento`:

> El valor de las posiciones uno y dos del NumeroPedimento deben ser menor o igual que los
> últimos dos dígitos del año de la fecha actual.
> Las posiciones cinco y seis deben corresponder con una clave vigente del catálogo de aduanas
> (catCFDI:c_Aduana).
> Las posiciones nueve a la doce deben corresponder con un número de patente del catálogo de
> patentes aduanales (catCFDI:c_PatenteAduanal).
> El valor de los últimos seis dígitos debe estar entre el valor mínimo 1 y el valor máximo de
> números consecutivos de la columna cantidad del catálogo catCFDI:c_NumPedimentoAduana que
> correspondan a los usados por la aduana en ese año.
> No se debe registrar cuando el CFDI contenga el complemento de comercio exterior.

Pág. 80 del PDF, `Concepto/Parte`, atributo `Importe`:

> Calcular el límite inferior como: (cantidad - 10-NumDecimalesCantidad/2)*(ValorUnitario -
> 10-NumDecimalesValorUnitario/2) y este resultado truncado con la cantidad de decimales que tenga
> registrado este atributo. […] El valor de este atributo debe ser mayor o igual que el límite
> inferior y menor o igual que el límite superior.

## Matriz de errores del CFDI 4.0 (versión 2026-03-25)

| Código | Validación (columna de la Matriz) |
|---|---|
| `CFDI40188` | El valor registrado en este atributo deber ser diferente al valor registrado en los atributos Rfc de los nodos Emisor y Receptor. |
| `CFDI40194` | Este atributo, debe cumplir con las reglas de validación definidas. |
| `CFDI40195` | El NumeroPedimento no debe existir si se incluye el complemento de comercio exterior. |
| `CFDI40198` | El valor de este atributo debe ser mayor o igual que el límite inferior y menor o igual que el límite superior. |
| `CFDI40199` | Este atributo, debe cumplir con las reglas de validación definidas. |
| `CFDI40200` | El NumeroPedimento no debe existir si se incluye el complemento de comercio exterior. |
| `CFDI140223` | Si el atributo RfcACuentaTerceros contiene el valor “EXT990101NI1” en este atributo se debe registrar la clave “616”. |

## Catálogos (`catCFDI_V_4_20261204.xls`)

- `c_Aduana`: 50 claves, todas vigentes desde 2022-01-01 salvo la `85` (desde 2023-01-13); sin
  fechas de fin.
- `c_PatenteAduanal`: 3 423 patentes, sin fechas de fin.
- `c_NumPedimentoAduana`: 59 073 filas; en todas la columna `Cantidad` vale `999999`.

## Notas para implementar

- El XSD fija la forma `[0-9]{2}  [0-9]{2}  [0-9]{4}  [0-9]{7}`: año en las posiciones 1–2,
  aduana en 5–6, patente en 9–12 y consecutivo en los últimos 6 dígitos.
- La "fecha actual" se toma de `Fecha` del comprobante, no del reloj.
