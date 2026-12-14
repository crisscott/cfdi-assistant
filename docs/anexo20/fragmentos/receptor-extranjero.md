# Fragmento: Receptor extranjero y comercio exterior

Respalda: spec 007 (`EXT-001` a `EXT-008`).

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), pág. 75 del PDF

`ResidenciaFiscal`:

> Si el RFC del receptor es de un RFC registrado en el SAT o un RFC genérico nacional, no se debe
> registrar este atributo.
> Si el RFC del receptor es un RFC genérico extranjero y el comprobante incluye el complemento de
> comercio exterior, o se registró el atributo NumRegIdTrib, este atributo debe existir y la clave
> debe ser distinta de MEX; en otro caso puede omitirse.

`NumRegIdTrib`:

> Si el valor del atributo es un RFC inscrito no cancelado en el SAT o un RFC genérico nacional,
> no se debe registrar este atributo. […]
> Si el RFC del receptor es un RFC genérico extranjero y el comprobante incluye el complemento de
> comercio exterior, el atributo debe existir.
> […] Si no tiene mecanismo de verificación en línea, debe cumplir con el patrón correspondiente
> incluido en la columna “Formato de Registro de Identidad Tributaria” que se publique en el mismo
> catálogo c_Pais.

## Matriz de errores del CFDI 4.0 (versión 2026-03-25)

| Código | Validación (columna de la Matriz) |
|---|---|
| `CFDI40122` | El campo Exportacion contiene el valor "02", el CFDI debe contener el complemento para Comercio Exterior. |
| `CFDI40151` | Si el RFC del receptor es de un RFC registrado en el SAT o un RFC genérico nacional, este atributo NO debe existir. |
| `CFDI40152` | El valor del atributo no puede ser MEX. |
| `CFDI40153` | Si el RFC del receptor es un RFC genérico extranjero y el comprobante incluye el complemento de comercio exterior, o se registró el atributo NumRegIdTrib, este atributo debe existir. |
| `CFDI40154` | Si el valor del atributo es un RFC inscrito no cancelado en el SAT o un RFC genérico nacional, no se debe registrar este atributo. |
| `CFDI40155` | Si el RFC del receptor es un RFC genérico extranjero y el comprobante incluye el complemento de comercio exterior, debe existir este atributo. |
| `CFDI40156` | Este atributo debe cumplir con el patrón correspondiente incluido en la columna “Formato de Registro de Identidad Tributaria” que publique en el catalogo de C_Pais. |
| `CFDI40222` | Cuando el atributo Exportacion contenga la clave “01” o “03” del catálogo de CFDI c_Exportacion, el complemento de Comercio Exterior no debe existir. |

## Catálogo `c_Pais` (`catCFDI_V_4_20261204.xls`)

Únicas claves con "Formato de Registro de Identidad Tributaria":

| c_Pais | Formato | Validación del Registro de Identidad Tributaria |
|---|---|---|
| `CAN` | `[0-9]{9}` | — |
| `USA` | `[0-9]{9}` | — |
| `MEX` | patrón de RFC | Lista del SAT |

## Notas para implementar

- Un RFC que no es `XEXX010101000` es, si el CFDI es válido, un RFC registrado o el genérico
  nacional: un RFC no registrado ya lo rechaza el SAT (`CFDI40145`).
- `MEX` tiene verificación en línea: su patrón no se aplica.
- Namespaces del complemento (XSLT oficiales incluidos): `http://www.sat.gob.mx/ComercioExterior20`
  y `http://www.sat.gob.mx/ComercioExterior11`, elemento `ComercioExterior`.
