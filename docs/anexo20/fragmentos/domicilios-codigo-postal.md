# Fragmento: Colonia y código postal de los domicilios en México

Respalda: spec 023 (`CCE-034`, `CCE-035`, `CCP-061` y `CCP-062`).

## Estándares

El texto de los estándares ya está citado en otros fragmentos:

- Comercio exterior 2.0 (`EstandarComercioExterior_v20.pdf`): atributos `Colonia` y
  `CodigoPostal` del domicilio del emisor, del receptor y del destinatario, en
  [comercio-exterior-domicilios.md](comercio-exterior-domicilios.md). En resumen, la colonia
  se revisa contra `c_Colonia` "si este atributo contiene una cadena numérica de cuatro
  posiciones", y el código postal contra las columnas de estado, municipio y localidad de
  `c_CodigoPostal`.
- Carta Porte 3.1 (`Carta_Porte_31.pdf`): `Domicilio:Colonia` y `Domicilio:CodigoPostal` de las
  ubicaciones en [carta-porte-ubicaciones.md](carta-porte-ubicaciones.md), y de las figuras en
  [carta-porte-transporte.md](carta-porte-transporte.md). Con país MEX la colonia "debe contener
  una clave del catálogo catCFDI:c_Colonia".

## Matriz de errores del complemento de comercio exterior 2.0

`Matriz_de_Errores_CCE_v2.0.xls`, columnas "Validación" y "Error":

| Código | Validación | Error |
|---|---|---|
| `CCE129` | El atributo cce20:ComercioExterior:Emisor:Domicilio:Colonia debe contener una clave del catálogo de catCFDI:c_Colonia donde la columna c_CodigoPostal debe ser igual a la clave registrada en el atributo CodigoPostal solo si el atributo tiene una clave numérica de 4 posiciones. | El atributo cce20:ComercioExterior:Emisor:Domicilio:Colonia contiene una clave distinta del catálogo catCFDI:c_Colonia donde la columna c_CodigoPostal debe ser igual a la clave registrada en el atributo CodigoPostal. |
| `CCE130` | El atributo cce20:ComercioExterior:Emisor:Domicilio:CodigoPostal debe contener una clave del catálogo catCFDI:c_CodigoPostal donde la columna clave de c_Estado debe ser igual a la clave registrada en el atributo Estado, la columna clave de c_Municipio debe ser igual a la clave registrada en el atributo Municipio y si existe el atributo de Localidad, la columna clave de c_Localidad debe ser igual a la clave registrada en el atributo Localidad. | El atributo cce20:ComercioExterior:Emisor:Domicilio:CodigoPostal contiene una clave distinta del catálogo catCFDI:c_CodigoPostal donde la columna clave de c_Estado debe ser igual a la clave registrada en el atributo Estado, la columna clave de c_Municipio debe ser igual a la clave registrada en el atributo Municipio y si existe el atributo de Localidad, la columna clave de c_Localidad debe ser igual a la clave registrada en el atributo Localidad. |
| `CCE136` | El atributo cce20:ComercioExterior:Receptor:Domicilio:Colonia no se debe validar cuando la clave del país sea distinta a "MEX", en caso contrario el atributo cce20:ComercioExterior:Receptor:Domicilio:Colonia debe contener un valor del catálogo catCFDI:c_Colonia, donde la columna código postal sea igual a la clave registrada en el atributo "CodigoPostal" y contener una cadena numérica de cuatro posiciones. | La clave del atributo Pais es "MEX" y el atributo cce20:ComercioExterior:Receptor:Domicilio:Colonia no tiene una clave del catálogo de colonia o la clave registrada en la columna código postal es diferente de la registrada en el atributo "CodigoPostal"; o la clave numérica es diferente de cuatro posiciones. |
| `CCE141` | Cuando la clave registrada en el atributo Pais sea "MEX", el atributo cce20:ComercioExterior:Receptor:Domicilio:CodigoPostal debe contener una clave del catálogo de códigos postales catCFDI:c_CodigoPostal, donde el valor de la columna c_Estado sea igual a la clave registrada en el atributo Estado, la columna c_Municipio sea igual a la clave registrada en el atributo Municipio y la columna c_Localidad sea igual a la clave registrada en el atributo Localidad. En caso de no existir clave registrada en Localidad, solo se debe verificar el valor de las columnas c_Estado y c_Municipio. | El atributo cce20:ComercioExterior:Receptor:Domicilio:CodigoPostal no contiene una clave del catálogo de códigos postales catCFDI:c_CodigoPostal; o el valor de la columna c_Estado es diferente de la clave registrada en el atributo Estado; o la columna c_Municipio es diferente de la clave registrada en el atributo Municipio; o la columna c_Localidad es distinta a la clave registrada en el atributo Localidad. |
| `CCE145` | El atributo cce20:ComercioExterior:Destinatario:Domicilio:Colonia no se debe validar cuando la clave del país sea distinta a "MEX", en caso contrario el atributo cce20:ComercioExterior:Destinatario:Domicilio:Colonia debe contener un valor del catCFDI:c_Colonia, donde la columna código postal sea igual a la clave registrada en el atributo "CodigoPostal" y contener una cadena numérica de cuatro posiciones. | La clave del atributo Pais es "MEX" y el atributo cce20:ComercioExterior:Destinatario:Domicilio:Colonia no tiene una clave del catálogo de colonia o la clave registrada en la columna código postal es diferente de la registrada en el atributo "CodigoPostal"; o la clave numérica es diferente de cuatro posiciones. |
| `CCE150` | Cuando la clave registrada en el atributo Pais sea "MEX", el atributo cce20:ComercioExterior:Destinatario:Domicilio:CodigoPostal debe contener una clave del catálogo de códigos postales catCFDI:c_CodigoPostal, donde el valor de la columna c_Estado sea igual a la clave registrada en el atributo Estado, la columna c_Municipio sea igual a la clave registrada en el atributo Municipio y la columna c_Localidad sea igual a la clave registrada en el atributo Localidad. En caso de no existir clave registrada en Localidad, solo se debe verificar el valor de las columnas c_Estado y c_Municipio. | El atributo cce20:ComercioExterior:Destinatario:Domicilio:CodigoPostal no contiene una clave del catálogo de códigos postales catCFDI:c_CodigoPostal; o el valor de la columna c_Estado es diferente de la clave registrada en el atributo Estado; o la columna c_Municipio es diferente de la clave registrada en el atributo Municipio; o la columna c_Localidad es distinta a la clave registrada en el atributo Localidad. |

## Matriz de errores del complemento Carta Porte 3.1

`Matriz_Errores_CCP_V31.xls`, hoja "Validaciones Carta Porte 3.1" (columnas "CASO DE VALIDACIÓN"
y "ERROR"):

| Código | Caso de validación | Error |
|---|---|---|
| `CP143` | Cuando la clave del país sea distinta a "MEX", se debe registrar texto libre, en caso contrario en el atributo se debe registrar un valor en el atributo “Ubicaciones:Ubicacion:Domicilio:Colonia”, debe contener una clave del catálogo catCFDI:c_Colonia, donde la columna “c_CodigoPostal”, debe ser igual a la clave registrada en el atributo “Ubicaciones:Ubicacion:Domicilio:CodigoPostal”. | El atributo "Ubicaciones:Ubicación:Domicilio:Colonia" no contiene una clave del catálogo de catCFDI:c_Colonia cuando la clave del país es "MEX" o la clave registrada no corresponde con el valor del atributo "Ubicaciones:Ubicacion:Domicilio:CodigoPostal", o este está vacío. |
| `CP147` | Cuando el valor registrado en el atributo “Ubicaciones:Ubicacion:Domicilio:Pais” sea "MEX”, este atributo debe contener un valor del catálogo catCFDI:c_CodigoPostal, donde: • La clave de la columna “c_Estado”, debe coincidir con el valor registrado en el atributo “Ubicaciones:Ubicacion:Domicilio:Estado”, • Cuando se registre un valor en el atributo Ubicaciones:Ubicacion:Domicilio:Municipio”, este valor debe corresponder a la clave de la columna de clave “c_Municipio”. • Cuando se registre un valor en el atributo "Ubicaciones:Ubicacion:Domicilio:Localidad”, este valor debe corresponder a la clave de la columna de clave “c_Localidad”. En caso contrario se debe registrar texto libre. | El atributo "Ubicaciones:Ubicacion:Domicilio:CodigoPostal" no contiene una clave del catálogo de catCFDI:c_CodigoPostal cuando la clave del país es "MEX" o la clave registrada no corresponde con el valor del atributo "Ubicaciones:Ubicacion:Domicilio:Estado", "Ubicaciones:Ubicacion:Domicilio:Municipio" y "Ubicaciones:Ubicacion:Domicilio:Localidad"; o este está vacío. |
| `CP200` | Cuando la clave del país sea distinta a "MEX", se debe registrar texto libre, en caso contrario se debe registrar un valor en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Colonia” debe contener una clave del catálogo catCFDI:c_Colonia, donde la columna “c_CodigoPostal”, debe ser igual a la clave registrada en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:CodigoPostal”. | El atributo "TiposFigura:Domicilio:Colonia" no contiene una clave del catálogo de catCFDI:c_Colonia cuando la clave del país es "MEX" o la clave registrada no corresponde con el valor del atributo "Domicilio:CodigoPostal", o este está vacío. |
| `CP204` | Cuando el valor registrado en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Pais” sea "MEX”, este atributo debe contener un valor del catálogo catCFDI:c_CodigoPostal, donde: • La clave de la columna “c_Estado”, debe coincidir con el valor registrado en el atributo “Ubicaciones:Ubicacion:Domicilio:Estado”, • Cuando se registre un valor en el atributo Ubicaciones:Ubicacion:Domicilio:Municipio”, este valor debe corresponder a la clave de la columna de clave “c_Municipio”. • Cuando se registre un valor en el atributo Ubicaciones:Ubicacion:Domicilio:Localidad”, este valor debe corresponder a la clave de la columna de clave “c_Localidad”. En caso contrario se debe registrar texto libre. | El atributo "TiposFigura:Domicilio:CodigoPostal" no contiene una clave del catálogo de c_CodigoPostal cuando la clave del país es "MEX" o la clave registrada no corresponde con el valor del atributo "Domicilio:Estado", "Domicilio:Municipio" y "Domicilio:Localidad"; o este está vacío. |

## Catálogos

`catCFDI_V_4_20261204.xls`:

- Hojas `c_CodigoPostal_Parte_1` y `c_CodigoPostal_Parte_2` (versión 1.0, revisión 8.0): 95748
  códigos postales con sus columnas `c_Estado`, `c_Municipio` y `c_Localidad`. 62940 no traen
  municipio y 83507 no traen localidad. Ninguno tiene fecha de fin de vigencia. Se copian en
  `cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/c_CodigoPostal.txt`, una línea por
  código: código postal, estado, municipio y localidad, separados por tabuladores.
- Hojas `C_Colonia_1` a `C_Colonia_3` (versión 1.0): 145366 colonias de 32333 códigos postales,
  todos presentes en `c_CodigoPostal`. Se copian en `c_Colonia.txt`, junto al anterior, una línea
  por código postal con sus claves de colonia. El nombre del asentamiento no se copia.

`catCFDI.xsd` ya enumera las claves de los dos catálogos, pero no la relación entre ellas.

## Notas para implementar

- Las columnas vacías del catálogo no se comparan: un código postal sin municipio o localidad en
  `c_CodigoPostal` acepta cualquier municipio o localidad válidos del estado. Si no se hiciera
  así, ningún domicilio con esos códigos podría pasar.
- Un atributo ausente (`Municipio` o `Localidad`) tampoco se compara, como lo dicen `CCE141`,
  `CCE150`, `CP147` y `CP204`.
- La colonia y el código postal se revisan solo cuando el estado, el municipio y la localidad ya
  son claves válidas (`CCE-014` a `CCE-016`, `CCP-026` a `CCP-028`). Así no se reporta dos veces
  el mismo dato equivocado.
- Comercio exterior: la colonia del emisor siempre es una clave, porque el XSD la tipa con
  `c_Colonia`. La del receptor y la del destinatario solo se revisa si tiene cuatro dígitos.
  Carta Porte no tiene esa excepción, así que con país MEX una colonia de texto libre se reporta.
