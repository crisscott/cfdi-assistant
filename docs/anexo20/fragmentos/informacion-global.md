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

## Matriz de errores del CFDI 4.0 (versión 2026-03-25)

| Código | Validación del SAT |
|---|---|
| `CFDI40130` | Este Nodo debe existir siempre que el atributo TipoDeComprobante sea “I”, y el atributo Rfc del nodo receptor contiene el valor "XAXX010101000" y el valor del atributo Nombre del nodo Receptor contiene el valor “PUBLICO EN GENERAL”. |
| `CFDI40132` | Cuando el valor de este atributo contenga la clave “05” el atributo RegimenFiscal debe contener el valor “621”. |
| `CFDI40134` | Si el atributo Periodicidad contiene un valor diferente de “05”, este atributo debe contener alguno de los valores “01” a "12". |
| `CFDI40135` | Si el atributo Periodicidad contiene el valor “05”, este atributo debe contener alguno de los valores “13”, “14”, “15”, “16”, “17” o “18”. |
| `CFDI40136` | El valor registrado en el campo Año, no es igual al año en curso o no contiene un valor de hasta 5 ejercicios anteriores. |
| `CFDI40146` | Si el valor registrado en este atributo es “PUBLICO EN GENERAL”, el valor del atributo RFC del receptor debe ser “XAXX010101000”. |

**Diferencias con el Anexo 20** (se sigue la matriz, spec v0.2 §9 decisión 5):

- `CFDI40130` limita la obligación del nodo al tipo de comprobante Ingreso.
- `CFDI40136` admite hasta 5 ejercicios anteriores, no solo el inmediato anterior.

## Notas para implementar

- "contiene" se interpreta como igualdad exacta del valor del atributo, igual que en `CAT-005`.
- `RegimenFiscal` es el del nodo `Emisor`.
- El "año en curso" se toma del atributo `Fecha`, como dice el Anexo 20, para que el resultado no dependa del día en que se valida.
- El Anexo 20 **no** prohíbe el nodo `InformacionGlobal` con un receptor distinto de público en general; esa regla inversa no se implementa.
- Las claves vigentes de `c_Periodicidad` y `c_Meses` ya las valida el XSD.
