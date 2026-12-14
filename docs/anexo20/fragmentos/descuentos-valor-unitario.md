# Fragmento: Descuentos y ValorUnitario

Respalda: spec 006 (`TOTAL-006` a `TOTAL-010`).

## Anexo 20 de la RMF 2022 (DOF 2022-01-13)

Pág. 71 del PDF, `Comprobante`, atributo `Descuento`:

> El valor registrado debe ser menor o igual que el atributo Subtotal.

Pág. 76 del PDF, `Concepto`:

> ValorUnitario — Si el TipoDeComprobante es “I”, “E” o “N”, el valor registrado debe ser mayor
> que cero.
>
> Descuento — El valor de este atributo debe tener hasta la cantidad de decimales que tenga
> registrado en el atributo importe del concepto.
> El valor registrado debe ser menor o igual al atributo Importe.

Pág. 80 del PDF, `Concepto/Parte`, atributo `ValorUnitario`:

> Debe ser mayor que cero.

## Matriz de errores del CFDI 4.0 (versión 2026-03-25)

| Código | Validación (columna de la Matriz) |
|---|---|
| `CFDI40110` | El valor registrado debe ser menor o igual que el atributo Subtotal. |
| `CFDI40166` | El valor de este atributo debe ser mayor que cero (0) cuando el tipo de comprobante es Ingreso, Egreso o Nomina. |
| `CFDI40168` | El valor de este atributo debe tener hasta la cantidad de decimales que se tengan registrados en el atributo Importe del concepto. |
| `CFDI40169` | El valor registrado debe ser menor o igual al atributo Importe. |
| `CFDI40197` | El valor de este atributo debe ser mayor que cero (0). |
