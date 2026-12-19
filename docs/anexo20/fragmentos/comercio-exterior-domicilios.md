# Fragmento: Emisor, propietario, receptor y destinatarios de comercio exterior 2.0

Respalda: spec 017 (`CCE-012` a `CCE-021`).

## Estándar del complemento de comercio exterior 2.0

`EstandarComercioExterior_v20.pdf`, sección 4 "Validaciones adicionales a realizar por el
Proveedor", págs. 37 a 41 (texto extraído del PDF; los saltos de línea y algunos espacios dentro
de palabras vienen de la extracción):

> Elemento:cce20:ComercioExterior
> Nodo: Emisor
> Atributos
> Curp
> Validar Si el atributo Rfc del nodo cfdi:Comprobante:Emisor es de longitud 12, entonces
> este campo no debe existir, si es de longitud 13, entonces este atributo debe
> existir.
> Domicilio
> Validar El atributo Pais, debe contener la clave "MEX".
> • El atributo de Estado debe contener una clave del catálogo de
> catCFDI:c_Estado, donde la columna c_Pais tiene el valor "MEX".
> • El atributo de Municipio debe contener una clave del catálogo de
> catCFDI:c_Municipio, donde la columna clave de c_Estado debe ser
> igual a la clave registrada en el atributo Estado.
> • Si se registra el atributo de Localidad debe contener una clave d el
> catálogo de catCFDI:c_Localidad, donde la columna clave de c_Estado
> debe ser igual a la clave registrada en el atributo Estado.
> • El atributo colonia debe contener una clave del catálogo de
> catCFDI:c_Colonia, donde la columna c_CodigoPostal debe ser igua l a
> la clave registrada en el atributo CodigoPostal. Si el atributo no tiene una
> clave numérica de cuatro posiciones, no se valida el contenido.
> • El atributo CodigoPostal debe contener una clave del catálogo de
> catCFDI:c_CodigoPostal, donde la columna clave de c_Estado debe ser
> igual a la clave registrada en el atributo Estado, la columna clave de
> c_Municipio debe ser igual a la clave registrada en el atributo Municipio,
> y si existe el atributo de Localidad, la columna clave de c_Localidad debe
> ser igual a la clave registrada en el atributo Localidad.
> Elemento:cce20:ComercioExterior
> Nodo: Propietario
> Atributos
> NumRegIdTrib
> Validar Identificar el país de residencia para efectos fiscales del Receptor usando el
> atributo cce20:Propietario:ResidenciaFiscal
> Si la clave del país corresponde a un país del catálogo catCFDI:c_Pais donde la
> columna "Formato de registro de identidad tributaria" tiene un valor:
> ● Si tiene mecanismo de verificación en línea (hay valor en la
> columna "validación del registro de identid ad tributaria"), debe existir en
> el registro del país.
> ● Si no tiene mecanismo de verificación (no hay valor en la
> columna "validación del registro de identidad tributaria"), debe cumplir
> con el patrón que se publique en la columna "Formato de registro de
> identidad tributaria"
> Ejemplo de mecanismo: Validar contra archivo de NumRegIdTrib
> validados del país que publique el SAT.
> Ejemplo de patrón para el NumRegIdTrib de USA: ([0-9]{9}).
> Elemento: cce20:ComercioExterior
> Nodo: Receptor
> Atributos
> NumRegIdTrib
> Validar Si el atributo Rfc registrado en el nodo Receptor del elemento Comprobante,
> contiene el valor “XEXX010101000” entonces, este atributo debe contener un
> valor, en caso contrario, no debe existir
> Si este atributo existe, se debe validar:
> • Identificar el país de residencia para efectos fiscales del Receptor
> usando la clave del país del domicilio cce20:Receptor:Domicilio.
> • Si la clave del país corresponde a un país del catálogo donde la columna
> "Formato de registro de identidad tributaria" tiene un valor:
> • Si tiene mecanismo de verificación en línea (hay valor en la columna
> "validación del registro de identidad tributaria"), debe existir en el registro
> del país.
> • Si no tiene mecanismo de verificación (no hay valor en la columna
> "validación del registro de identidad tributaria"), debe cumplir con el
> patrón que se publique en la columna "Formato de registro de identidad
> tributaria"
> o Ejemplo de mecanismo: Validar contra archivo de NumRegIdTrib
> validados del país que publique el SAT.
> o Ejemplo de patrón para el NumRegIdTrib de USA: ([0-9]{9}).
> Elemento:cce20:ComercioExterior
> Nodo: Receptor
> Nodo: Domicilio
> Atributos
> Colonia
> Validar Si la clave de país es diferente de "MEX", se debe registrar texto libremente.
> Si la clave de país es "MEX" y si este atributo contiene una cadena numérica de
> cuatro posiciones, debe contener una clave del catálogo de colonias
> (catCFDI:c_Colonia), donde la columna código postal sea igual a la clave
> registrada en el atributo CodigoPostal. Si el atributo no tiene una clave numérica
> de cuatro posiciones, no se valida el contenido.
> Localidad
> Validar Si la clave de país es diferente de "MEX", se debe registrar texto libremente.
> Si la clave de país es "MEX" debe contener una clave del catálogo de localidades
> (catCFDI:c_Localidad), donde la columna c_Estado sea igual a la clave
> registrada en el atributo Estado.
> Municipio
> Validar Si la clave de país es diferente de "MEX", se debe registrar texto libremente.
> En otro caso, debe contener una clave del catálogo de municipios
> (catCFDI:c_Municipio), donde la columna c_Estado sea igual a la clave
> registrada en el atributo Estado.
> Estado
> Validar Si la clave de país es "ZZZ" o la clave del país no existe en la columna c_Pais
> del catálogo catCFDI:c_Estado, se debe registrar texto libremente.
> En otro caso, debe contener una clave del catálogo de estados
> catCFDI:c_Estado, donde la columna c_Pais sea igual a la clave de país
> registrada en el atributo Pais.
> CodigoPostal
> Validar Cuando la clave de país sea distinta de "MEX",  si en el catálogo de países
> publicado en el portal del SAT en internet se especifica un patrón para el formato
> del código postal en ese país, el contenido de este atributo debe cumplir con
> dicho patrón, en caso contrario, se debe registrar texto libre.
> Si la clave de país es "MEX" se debe verificar el valor en el catálogo de códigos
> postales catCFDI:c_CodigoPostal, donde la columna c_Estado sea igual a la
> clave registrada en el atributo Estado, la columna c_Municipio sea igual a la clave
> registrada en el atributo Municipio y la columna c_Localidad sea igual a la clave
> registrada en el atributo Localidad. En caso de no existir clave registrada en
> Localidad, solo se debe verificar el valor de las columnas c_Estado y c_Municipio.
> Elemento:cce20:ComercioExterior
> Nodo: Destinatario
> Validar Si el cfdi:TipoDeComprobante tiene el valor "T", solo se puede registrar un
> destinatario.
> Elemento:cce20:ComercioExterior
> Nodo: Destinatario
> Atributos
> NumRegIdTrib
> Validar Si este atributo contiene un valor, se debe identificar el país de residencia para
> efectos fiscales del destinatario usando la clave de país del atributo Pais.
> Si la clave del país corresponde a un país del catálogo donde la columna
> "Formato de registro de identidad tributaria" tiene un valor:
> ● Si tiene mecanismo de verificación en línea (hay valor en la
> columna "validación del registro de identidad tributaria"), debe existir en
> el registro del país.
> ● Si no tiene mecanismo de verificación (no hay valor en la
> columna "validación del reg istro de identidad tributaria"), debe cumplir
> con el patrón que se publique en la columna "Formato de registro de
> identidad tributaria"
> ● Si no hay patrón en la columna "Formato de Registro de
> Identidad Tributaria", no se valida el contenido.
> Ejemplo de mec anismo: Validar contra archivo de NumRegIdTrib
> validados del país que publique el SAT.
> Ejemplo de patrón para el NumRegIdTrib de USA: ([0-9]{9}).
> Elemento:cce20:ComercioExterior
> Nodo: Destinatario
> Nodo: Domicilio
> Colonia
> Validar Si la clave de país es diferente de "MEX", se debe registrar texto libremente.
> Si la clave de país es "MEX" y si este atributo contiene una cadena numérica de
> cuatro posiciones, debe contener una clave del catálogo de colonias
> (catCFDI:c_Colonia), donde la columna código pos tal sea igual a la clave
> registrada en el atributo CodigoPostal. Si el atributo no tiene una clave numérica
> de cuatro posiciones, no se valida el contenido.
> Localidad
> Validar Si la clave de país es diferente de "MEX", se debe registrar texto libremente.
> Si la clave de país es "MEX" debe contener una clave del catálogo de localidades
> (catCFDI:c_Localidad), donde la columna c_Estado sea igual a la clave
> registrada en el atributo Estado.
> Municipio
> Validar Si la clave de país es diferente de "MEX", se debe registrar texto libremente.
> En otro caso, debe contener una clave del catálogo de municipios
> (catCFDI:c_Municipio), donde la columna c_Estado sea igual a la clave
> registrada en el atributo Estado.
> Estado
> Validar Si la clave de país es "ZZZ" o la clave del país no existe en la columna c_Pais
> del catálogo catCFDI:c_Estado, se debe registrar texto libremente.
> En otro caso, debe contener una clave del catálogo de estados
> catCFDI:c_Estado, donde la columna c_Pais sea igual a la clave de país
> registrada en el atributo Pais.
> CodigoPostal
> Validar Cuando la clave de país sea distinta de “MEX”, si en el catálogo de países
> publicado en el portal del SAT se especifica un patrón para el formato del código
> postal en ese país, el contenido de este atributo debe cumplir con dicho patrón ,
> en caso contrario, se debe registrar texto libre.
> Si la clave de país es "MEX" se debe verificar el valor en el catálogo de códigos
> postales catCFDI:c_CodigoPostal, donde la columna c_Estado sea igual a la
> clave registrada en el atributo Estado, la columna c_Municipio sea igual a la clave
> registrada en el atributo Municipio y la columna c_Localidad sea igual a la clave
> registrada en el atributo Localidad. En caso de no existir clave registrada en
> Localidad, solo se debe verificar el valor de las columnas c_Estado y c_Municipio.
> Elemento:cce20:ComercioExterior

## Matriz de errores del complemento de comercio exterior 2.0

`Matriz_de_Errores_CCE_v2.0.xls`, hoja "Validaciones Com Ext V2.0" (columnas "CASO DE
VALIDACIÓN" y "ERROR"):

| Código | Caso de validación | Error |
|---|---|---|
| `CCE123` | El atributo cce20:ComercioExterior:Emisor:Curp no debe registrarse si el atributo Rfc del nodo cfdi:Comprobante:Emisor es de longitud 12. | La longitud del atributo Rfc del nodo cfdi:Comprobante:Emisor es igual a 12 y se registró el atributo cce20:ComercioExterior:Emisor:Curp. |
| `CCE124` | El atributo cce20:ComercioExterior:Emisor:Curp debe registrarse si el atributo Rfc del nodo cfdi:Comprobante:Emisor es de longitud 13 | Debe registrarse el atributo cce20:ComercioExterior:Emisor:Curp. |
| `CCE125` | El atributo cce20:ComercioExterior:Emisor:Domicilio:Pais debe contener la clave "MEX". | El atributo cce20:ComercioExterior:Emisor:Domicilio:Pais contiene una clave distinta de "MEX". |
| `CCE126` | El atributo cce20:ComercioExterior:Emisor:Domicilio:Estado debe contener una clave del catálogo catCFDI:c_Estado donde la columna c_Pais tiene el valor "MEX". | El atributo cce20:ComercioExterior:Emisor:Domicilio:Estado contiene una clave distinta del catálogo catCFDI:c_Estado donde la columna c_Pais tiene el valor "MEX". |
| `CCE127` | El atributo cce20:ComercioExterior:Emisor:Domicilio:Municipio debe contener una clave del catálogo catCFDI:c_Municipio donde la columna clave de c_Estado debe ser igual a la clave registrada en el atributo Estado. | El atributo cce20:ComercioExterior:Emisor:Domicilio:Municipio contiene una clave distinta del catálogo catCFDI:c_Municipio donde la columna clave de c_Estado debe ser igual a la clave registrada en el atributo Estado. |
| `CCE128` | El atributo cce20:ComercioExterior:Emisor:Domicilio:Localidad debe contener una clave del catálogo catCFDI:c_Localidad donde la columna clave de c_Estado debe ser igual a la clave registrada en el atributo Estado. | El atributo cce20:ComercioExterior:Emisor:Domicilio:Localidad contiene una clave distinta del catálogo catCFDI:c_Localidad donde la columna clave de c_Estado debe ser igual a la clave registrada en el atributo Estado. |
| `CCE129` | El atributo cce20:ComercioExterior:Emisor:Domicilio:Colonia debe contener una clave del catálogo de catCFDI:c_Colonia donde la columna c_CodigoPostal debe ser igual a la clave registrada en el atributo CodigoPostal solo si el atributo tiene una clave numérica de 4 posiciones. | El atributo cce20:ComercioExterior:Emisor:Domicilio:Colonia contiene una clave distinta del catálogo catCFDI:c_Colonia donde la columna c_CodigoPostal debe ser igual a la clave registrada en el atributo CodigoPostal. |
| `CCE132` | El atributo cce20:ComercioExterior:Propietario:NumRegIdTrib debe cumplir con el patrón indicado en la columna "Formato de registro de identidad tributaria" si la clave del país del atributo cce20:Propietario:ResidenciaFiscal no tiene mecanismo de verificación en línea en el catálogo catCFDI:c_Pais. | El atributo cce20:ComercioExterior:Propietario:NumRegIdTrib no cumple con el patrón publicado en la columna "Formato de registro de identidad tributaria" del país indicado en el atributo cce1:Propietario:ResidenciaFiscal. |
| `CCE133` | Si el atributo cfdi:Comprobante:Receptor:Rfc contiene el valor "XEXX010101000" entonces, el atributo cce20:ComercioExterior:Receptor:NumRegIdTrib debe contener un valor, en caso contrario, no debe existir. | No se registró información en el atributo "NumRegIdTrib" del nodo "Receptor ". |
| `CCE134` | Cuando el atributo cce20:ComercioExterior:Receptor:NumRegIdTrib contiene un valor, entonces la clave del país de residencia fiscal del receptor registrada en el nodo Receptor:Domicilio debe ser diferente de "MEX". | La clave del país de residencia fiscal del receptor registrada en el nodo Receptor:Domicilio es igual si "MEX" y se registró el atributo NumRegIdTrib. |
| `CCE135` | Cuando el atributo NumRegIdTrib contenga un valor, la clave registrada en el atributo Pais del nodo Receptor:Domicilio debe ser diferente de "MEX", y además si para dicha clave la columna "Validación del registro de identidad tributaria" no tiene un valor, el atributo NumRegIdTrib debe cumplir con el patrón que se publique en la columna "Formato de registro de identidad tributaria"; por otro lado si la clave del atributo Pais contiene un valor en la columna "Validación del registro de identidad tributaria", se debe validar en línea el NumRegIdTrib; en caso de que para dicha clave las columnas "Validación del registro de identidad tributaria" y "Formato de registro de identidad tributaria" no tengan algún valor, se debe omitir esta validación. | El atributo cce20:ComercioExterior:Receptor:NumRegIdTrib tiene un valor que no existe en el registro del país, no cumple con el patrón publicado en la columna "Formato de registro de identidad tributaria" indicado en el atributo cfdi:Comprobante:Receptor:Domicilio:Pais. |
| `CCE137` | El atributo cce20:ComercioExterior:Receptor:Domicilio:Localidad debe contener una clave del catálogo de localidades catCFDI:c_Localidad, donde la columna c_Estado sea igual a la clave registrada en el atributo Estado, esto siempre que el valor del atributo Pais sea "MEX". | La clave del atributo Pais es "MEX", el atributo cce20:ComercioExterior:Receptor:Domicilio:Localidad tiene un valor no registrado en el catálogo de localidades catCFDI:c_Localidad; o la clave de la columna c_Estado es distinta a la registrada en el atributo "Estado". |
| `CCE138` | Cuando la clave del atributo Pais sea distinta a "MEX", el atributo cce20:ComercioExterior:Receptor:Domicilio:Municipio, debe contener texto libre; en caso contrario el atributo cce20:ComercioExterior:Receptor:Domicilio:Municipio debe contener una clave del catálogo de municipios catCFDI:c_Municipio, donde la columna c_Estado sea igual a la clave registrada en el atributo Estado. | La clave del atributo Pais es "MEX" y el atributo cce20:ComercioExterior:Receptor:Domicilio:Municipio tiene un valor no registrado en el catálogo de Municipios catCFDI:c_Municipio; o la columna c_Estado es diferente a la clave registrada en el atributo Estado. |
| `CCE139` | Si la clave de país es "ZZZ" o no existe en la columna c_Pais del catálogo catCFDI:c_Estado, se debe registrar texto libre; en caso contrario, el atributo cce20:ComercioExterior:Receptor:Domicilio:Estado debe contener una clave del catálogo de estados catCFDI:c_Estado, donde el valor de la columna c_Pais sea igual a la clave registrada en el atributo Pais. | El atributo cce20:ComercioExterior:Receptor:Domicilio:Estado tiene una clave diferente del catálogo de estados catCFDI:c_Estado, o el valor de la columna c_Pais es diferente a la clave del país registrada en el atributo Pais. |
| `CCE140` | Cuando la clave registrada en el atributo Pais sea distinta a "MEX", si en el catálogo de países publicado en el portal del SAT en internet se especifica un patrón para el formato del código postal en ese país, el contenido de este atributo debe cumplir con dicho patrón; en caso contrario se debe registrar texto libre. | La clave registrada en el atributo Pais es distinta de “MEX” y el valor del atributo cce20:ComercioExterior:Receptor:Domicilio:CodigoPostal no cumple con el patrón especificado en el catálogo de países publicado en el portal del SAT para dicha clave, o se encuentra vacío. |
| `CCE142` | Cuando el tipo de comprobante sea "T" sólo se puede registrar un Destinatario. | Se registró más de un Destinatario, para el tipo de comprobante "T". |
| `CCE143` | El atributo cce20:ComercioExterior:Destinatario:NumRegIdTrib tiene un valor y la clave del país registrada en el atributo cce20:ComercioExterior:Destinatario:Domicilio:Pais debe ser diferente de "MEX". | El atributo cce20:ComercioExterior:Destinatario:NumRegIdTrib no tiene un valor y la clave del país indicado en el atributo cce20:ComercioExterior:Destinatario:Domicilio:Pais es distinto de "MEX". |
| `CCE144` | Cuando el atributo NumRegIdTrib contenga un valor, la clave registrada en el atributo Pais del nodo Destinatario:Domicilio debe ser diferente de "MEX", y además si para dicha clave la columna "Validación del registro de identidad tributaria" no tiene un valor, el atributo NumRegIdTrib debe cumplir con el patrón que se publique en la columna "Formato de registro de identidad tributaria"; por otro lado si la clave del atributo Pais contiene un valor en la columna "Validación del registro de identidad tributaria", se debe validar en línea el NumRegIdTrib; en caso de que para dicha clave las columnas "Validación del registro de identidad tributaria" y "Formato de registro de identidad tributaria" no tengan algún valor, se debe omitir esta validación. | El atributo cce20:ComercioExterior:Destinatario:NumRegIdTrib tiene un valor que no existe en el registro del país, no cumple con el patrón publicado en la columna "Formato de registro de identidad tributaria" indicado en el atributo cce20:ComercioExterior:Destinatario:Domicilio:Pais, o no contiene un valor. |
| `CCE146` | El atributo cce20:ComercioExterior:Destinatario:Domicilio:Localidad no se debe validar cuando la clave registrada en el atributo Pais sea distinta a "MEX". Cuando la clave registrada en el atributo Pais es “MEX”, el atributo cce20:ComercioExterior:Destinatario:Domicilio:Localidad debe contener una clave del catálogo de localidades catCFDI:c_Localidad, donde la columna c_Estado sea igual a la clave registrada en el atributo Estado. | La clave del atributo Pais es "MEX" y el atributo cce20:ComercioExterior:Destinatario:Domicilio:Localidad tiene un valor no registrado en el catálogo de localidades catCFDI:c_Localidad; o la clave de la columna c_Estado es distinta a la registrada en el atributo "Estado". |
| `CCE147` | Cuando la clave del atributo Pais sea distinta a "MEX", el atributo cce20:ComercioExterior:Destinatario:Domicilio:Municipio, debe contener texto libre; en caso contrario el atributo cce20:ComercioExterior:Destinatario:Domicilio:Municipio debe contener una clave del catálogo de municipios catCFDI:c_Municipio, donde la columna c_Estado sea igual a la clave registrada en el atributo Estado. | La clave del atributo Pais es "MEX" y el atributo cce20:ComercioExterior:Destinatario:Domicilio:Municipio tiene un valor no registrado en el catálogo de Municipios catCFDI:c_Municipio; o la columna c_Estado es diferente a la clave registrada en el atributo Estado. |
| `CCE148` | Si la clave de país es "ZZZ" o no existe en la columna c_Pais del catálogo catCFDI:c_Estado, se debe registrar texto libre; en caso contrario, el atributo cce20:ComercioExterior:Destinatario:Domicilio:Estado debe contener una clave del catálogo de estados catCFDI:c_Estado, donde el valor de la columna c_Pais sea igual a la clave registrada en el atributo Pais. | El atributo cce20:ComercioExterior:Destinatario:Domicilio:Estado tiene una clave diferente del catálogo de estados catCFDI:c_Estado, o el valor de la columna c_Pais es diferente a la clave del país registrada en el atributo Pais. |
| `CCE149` | Cuando la clave registrada en el atributo Pais sea distinta a "MEX", si en el catálogo de países publicado en el portal del SAT se especifica un patrón para el formato del código postal en ese país, el contenido del atributo cce20:ComercioExterior:Destinatario:Domicilio:CodigoPostal, debe cumplir con dicho patrón; en caso contrario se debe registrar texto libre. | La clave registrada en el atributo Pais es distinta de “MEX” y valor del atributo cce20:ComercioExterior:Destinatario:Domicilio:CodigoPostal no cumple con el patrón especificado en el catálogo de países publicado en el portal del SAT para dicha clave, o se encuentra vacío. |

## Catálogos

`catCFDI_V_4_20261204.xls`:

- Hoja `c_Pais`, columnas "Formato de código postal", "Formato de Registro de Identidad
  Tributaria" y "Validación del Registro de Identidad Tributaria" (las únicas filas con valor):

| c_Pais | Formato de código postal | Formato de Registro de Identidad Tributaria | Validación del Registro de Identidad Tributaria |
|---|---|---|---|
| CAN | `[A-Z][0-9][A-Z] [0-9][A-Z][0-9]` | `[0-9]{9}` | |
| USA | `[0-9]{5}(-[0-9]{4})?` | `[0-9]{9}` | |
| MEX | `[0-9]{5}` | `[A-Z&Ñ]{3,4}[0-9]{2}(0[1-9]\|1[012])(0[1-9]\|[12][0-9]\|3[01])[A-Z0-9]{2}[0 -9A]` | Lista del SAT |

- Hoja `c_Estado`: 95 claves con su `c_Pais` (32 de MEX, 50 de USA y 13 de CAN), sin fecha de
  fin de vigencia.
- Hojas `C_Municipio` (2 478 claves) y `C_Localidad` (664 claves), cada una con su
  `c_Estado` y sin fecha de fin de vigencia. Se copian en
  `cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/c_Municipio.txt` y `c_Localidad.txt`
  como `<c_Estado> <clave>`.

## Notas para implementar

- El domicilio del emisor usa `catCFDI:c_Estado`, `c_Municipio` y `c_Localidad` en el XSD:
  un valor que no es clave de ningún estado ya es `XSD-003`; la regla reporta la clave de otro
  estado o, en `Estado`, la de otro país.
- En el receptor y los destinatarios los atributos son texto libre en el XSD: con `Pais` MEX el
  municipio y la localidad deben ser claves del estado; con `Pais` USA o CAN, el estado debe ser
  una clave de ese país; en otro país (o ZZZ), texto libre.
- Los 16 municipios con inicio de vigencia en 2026 se aceptan en cualquier fecha: el catálogo no
  tiene fechas de fin y la regla no compara con la `Fecha` del comprobante.
- `NumRegIdTrib` con país MEX se reporta como `CCE-018`; la verificación en línea ("Lista del
  SAT") queda fuera de alcance; la de `c_Colonia` y `c_CodigoPostal` la cubre la spec 023 (ver
  [domicilios-codigo-postal.md](domicilios-codigo-postal.md)).
- `CCE133` se lee con el `cfdi:Receptor/@Rfc`: XEXX010101000 exige
  `cce20:Receptor/@NumRegIdTrib` y cualquier otro RFC lo prohíbe.
- El `NumRegIdTrib` de un destinatario se compara con el país de su primer domicilio.
