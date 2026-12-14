# Fragmento: Impuestos del comprobante

Respalda: spec 004 (`IMP-018` a `IMP-021` y `TOTAL-005` en los traslados y retenciones).

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), pág. 81 del PDF

`Elemento: Comprobante` › `Impuestos` › `Retenciones` › `Retencion`:

> Impuesto: Debe haber sólo un registro por cada tipo de impuesto retenido.
>
> Importe: Debe existir el atributo TotalImpuestosRetenidos
> El valor de este atributo debe tener hasta la cantidad de decimales que soporte la moneda.

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), pág. 82 del PDF

`Elemento: Comprobante` › `Impuestos` › `Traslados` › `Traslado`:

> Base: El valor de este atributo debe tener hasta la cantidad de decimales que soporte la
> moneda.
>
> Impuesto: Debe haber sólo un registro con la misma combinación de impuesto, factor y tasa por
> cada traslado.
>
> Importe: Debe existir el atributo TotalImpuestosTrasladados cuando existan conceptos con un
> TipoFactor distinto a Exento.
> El valor de este atributo debe tener hasta la cantidad de decimales que soporte la moneda.

## Matriz de errores del CFDI 4.0 (versión 2026-03-25)

| Código | Validación (columna de la Matriz) |
|---|---|
| `CFDI40206` | Debe existir el atributo TotalImpuestosRetenidos. (nodo `Impuestos:Retenciones`) |
| `CFDI40208` | Debe haber sólo un registro por cada tipo de impuesto retenido. |
| `CFDI40209` | Debe existir el atributo TotalImpuestosRetenidos. (atributo `Retencion/Importe`) |
| `CFDI40210` | El valor de este atributo debe tener hasta la cantidad de decimales que soporte la moneda. (`Retencion/Importe`) |
| `CFDI40212` | Debe existir el atributo TotalImpuestosTrasladados, cuando existan conceptos con un TipoFactor distinto a Exento. |
| `CFDI40214` | El valor de este atributo debe tener hasta la cantidad de decimales que soporte la moneda. (`Traslado/Base`) |
| `CFDI40218` | Debe haber sólo un registro con la misma combinación de impuesto, factor y tasa por cada traslado. |
| `CFDI40220` | El valor de este atributo debe tener hasta la cantidad de decimales que soporte la moneda. (`Traslado/Importe`) |

Sin diferencias con el Anexo 20.

## Notas para implementar

- `CFDI40206` y `CFDI40209` piden el mismo atributo: un solo hallazgo.
- "Conceptos con un TipoFactor distinto a Exento" se lee en los traslados de los conceptos.
- Los decimales por moneda son los de `c_Moneda`, como en `TOTAL-005`.
