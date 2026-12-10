# Fragmento: nodo InformacionGlobal

Respalda: spec v0.2 §3.2 (`GLOBAL-001` a `GLOBAL-005`).

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), págs. 73–74 del PDF

Sección de validaciones adicionales al esquema, `Elemento: Comprobante`, `Nodo: InformacionGlobal`.

> Si el valor registrado en el atributo Rfc del nodo Receptor contiene XAXX010101000 y el valor registrado en el atributo Nombre del nodo Receptor contiene el valor “PUBLICO EN GENERAL” este nodo debe existir.

Atributo `Periodicidad`:

> Este atributo debe contener una clave vigente del catálogo c_Periodicidad.
> Si el valor de este atributo contiene la clave “05” el atributo RegimenFiscal debe contener el valor “621”.

Atributo `Meses`:

> Este atributo debe contener una clave vigente del catálogo c_Meses.
> Si el atributo Periodicidad contiene el valor “05”, este atributo debe contener alguno de los valores “13”, “14”, “15”, “16”, “17” o “18”.
> Si el atributo Periodicidad contiene un valor diferente de “05”, este atributo debe contener alguno de los valores “01”, “02”, “03”, “04”, “05”, “06”, “07”, “08”, “09”, “10”, “11” o “12”.

Atributo `Año`:

> El valor de este atributo debe ser igual al año en curso o al año inmediato anterior. Para validar el año en curso o el año inmediato anterior se debe considerar el registrado en el atributo Fecha.

`Nodo: Receptor`, atributo `Nombre` (pág. 74 del PDF):

> Si el valor registrado en este atributo es “PUBLICO EN GENERAL”, el valor “XAXX010101000” debe existir en el atributo Rfc del nodo Receptor.

## Guía de llenado del CFDI global 4.0, págs. 11–12 del PDF

Confirma las mismas reglas con los nombres de los meses:

> Cuando el valor de este campo sea “05” el campo RegimenFiscal debe ser “621”.

Los valores 13–18 de `Meses` son Enero-Febrero, Marzo-Abril, Mayo-Junio, Julio-Agosto, Septiembre-Octubre y Noviembre-Diciembre.

## Notas para implementar

- "contiene" se interpreta como igualdad exacta del valor del atributo, igual que en `CAT-005`.
- `RegimenFiscal` es el del nodo `Emisor`.
- El Anexo 20 **no** prohíbe el nodo `InformacionGlobal` con un receptor distinto de público en general; esa regla inversa no se implementa.
- Las claves vigentes de `c_Periodicidad` y `c_Meses` ya las valida el XSD.
