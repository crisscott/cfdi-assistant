# Fragmento: Ubicaciones del complemento Carta Porte 3.1

Respalda: spec 020 (`CCP-016` a `CCP-028`).

## Estándar del complemento Carta Porte 3.1

`Carta_Porte_31.pdf`, sección 8 "Validaciones adicionales a realizar por el Proveedor", nodos
`Ubicaciones`, `Ubicacion` y `Domicilio`, págs. 121 a 123 (texto extraído del PDF; los saltos de
línea y algunos espacios dentro de palabras vienen de la extracción):

> Elemento:CartaPorte31:CartaPorte:Ubicaciones
> Nodo: Ubicacion
> Validar Cuando se registre el nodo “Mercancias:TransporteFerroviario”, d ebe existir
> al menos un nodo “Ubicaciones:Ubicacion”, donde el atributo
> “Ubicaciones:Ubicacion:TipoUbicacion” contenga el valor “Origen”.
> Cuando se registre el nodo “Mercancias:TransporteFerroviario”, deben existir
> al menos 5 nodos “Ubicaciones:Ubicacion”,  donde el atributo
> “Ubicaciones:Ubicacion:TipoUbicacion” contenga el valor “Destino”.
> Cuando exista alguno de los nodos “Mercancias:Autotransporte”,
> “Mercancias:TransporteMaritimo” o “Mercancias:TransporteAereo”, deben
> existir al menos 2 nodos “Ubicaciones:Ubicacion”, donde existan los atributos
> “Ubicaciones:Ubicacion:TipoUbicacion” uno con el valor “Origen” y otro con el
> valor “Destino”.
> Elemento:CartaPorte31:CartaPorte:Ubicaciones:Ubicacion
> Atributos
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:IDUbicacion
> Validar Cuando exista el nodo “Mercancias:Mercancia:CantidadTransporta”, se debe
> registrar este atributo, en caso contrario se puede omitir.
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:RFCRemitenteDestinatario
> Validar Cuando el valor registrado en este atributo no sea un RFC genérico, el RFC
> debe encontrarse en la lista del RFC inscritos no cancelados del SAT (l_RFC).
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:NumRegIdTrib
> Validar Cuando el valor registrado en el atributo
> “Ubicaciones:Ubicacion:RFCRemitenteDestinatario” sea el RFC genérico
> extranjero (XEXX010101000), este atributo debe contener un valor, en caso
> contrario se debe omitir.
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:ResidenciaFiscal
> Validar Este atributo debe exist ir siempre que el atributo
> “Ubicaciones:Ubicacion:NumRegIdTrib” contenga un valor, en caso contrario
> se debe omitir.
> La clave registrada en este atributo debe encontrarse en el catálogo
> catCFDI:c_Pais y ser distinta a “MEX”.
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:NumEstacion
> Validar Cuando exista el nodo “Mercancias:Autotransporte”, este atributo se debe
> omitir.
> Este atributo debe contener un valor de la columna “Clave identificación” del
> catálogo “catCartaPorte:c_Estaciones” donde la columna “Cl ave transporte”
> corresponda con:
> • El valor “02”, cuando exista el nodo “Mercancias:TransporteMaritimo”.
> •   El valor “03”, cuando exista el nodo “Mercancias:TransporteAereo”
> • El valor “04”, cuando exista el nodo “Mercancias:TransporteFerroviario”.
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:NombreEstacion
> Validar Cuando el atributo “Ubicaciones:Ubicacion:NumEstacion” contenga un valor,
> este atributo debe existir y la descripción debe corresponder con el catálogo
> catCartaPorte:c_Estaciones, en caso contrario se debe omitir.
> En caso de que la clave del atributo “Ubicaciones:Ubicacion:NumEstacion”,
> sea la referida a una extranjera, se debe registrar el nombre de dicha estación
> y no la descripción contenida en el catálogo.
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:NavegacionTrafico
> Validar Cuando exista el nodo “Mercancias:TransporteMaritimo”, este atributo debe
> contener un valor, en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:TipoEstacion
> Validar Cuando la clave registrada en el atributo
> “Ubicaciones:Ubicacion:NumEstacion”, corresponda a una estación
> extranjera, este atributo no debe existir; en caso contrario y siempre que
> exista alguno de los siguientes nodos “Mercancias:TransporteFerroviario”,
> “Mercancias:TransporteMaritimo” o “Mercancias:TransporteAereo”, se debe
> registrar una clave del catálogo catCartaPorte:c_TipoEstacion.
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:DistanciaRecorrida
> Validar Este atributo debe existir cuando se registre alguno de los siguientes nodos
> “Mercancias:Autotransporte” o “Mercancias:TransporteFerroviario”, y el
> atributo “Ubicaciones:Ubicación:TipoUbicacion” contenga el valor “Destino”;
> en caso contrario se debe omitir.
> Elemento: CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:Domicilio
> Validar Cuando exista el nodo “Mercancias:TransporteFerroviario” y en el atributo
> “Ubicaciones:Ubicacion:TipoEstacion”, se registre el valor “02” con
> descripción “Intermedia”, este nodo no debe existir; en caso contrario se debe
> registrar la información correspondiente en dicho nodo.
> Atributos
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:Domicilio:Colonia
> Validar Cuando la clave del país sea distinta a "MEX", se debe registrar texto libre,
> en caso contrario el atributo “Ubicaciones:Ubicacion:Domicilio:Colonia” debe
> contener una clave del catálogo “catCFDI:c_Colonia”, donde la columna
> “c_CodigoPostal”, debe ser igual a la clave registrada en el atributo
> “Ubicaciones:Ubicacion:Domicilio:CodigoPostal”.
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:Domicilio:Localidad
> Validar Cuando el valor registrado en el atributo
> “Ubicaciones:Ubicacion:Domicilio:Pais” sea "MEX", este atributo debe
> contener un valor del catálogo catCFDI:c_Localidad, donde la columna
> c_Estado, coincida con el valor registr ado en el atributo
> “Ubicaciones:Ubicacion:Domicilio:Estado”, en caso contrario puede registrar
> texto libre.
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:Domicilio:Municipio
> Validar Cuando la clave del país sea distinta a "MEX", se debe registrar texto  libre;
> en caso contrario el atributo “Ubicaciones:Ubicacion:Domicilio:Municipio”
> debe contener una clave del catálogo “catCFDI:c_Municipio”, donde la
> columna “c_Estado”, debe ser igual a la clave registrada en el atributo
> “Ubicaciones:Ubicacion:Domicilio:Estado”.
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:Domicilio:Estado
> Validar Cuando el valor registrado en el atributo
> “Ubicaciones:Ubicacion:Domicilio:Pais” sea "MEX”, “USA” o “CAN", este
> atributo debe contener un valor del catálogo catCFDI:c_Estad o, donde la
> columna “c_Pais”, coincida con el valor registrado en el atributo
> “Ubicaciones:Ubicacion:Domicilio:Pais”, en caso contrario se debe registrar
> texto libre.
> CartaPorte31:CartaPorte:Ubicaciones:Ubicacion:Domicilio:CodigoPostal
> Validar Cuando el valor registrado en el atributo
> “Ubicaciones:Ubicacion:Domicilio:Pais” sea "MEX”, este atributo debe
> contener un valor del catálogo catCFDI:c_CodigoPostal, donde:
> • La clave de la columna “c_Estado”, coincida con el valor registrado
> en el atributo “Ubicaciones:Ubicacion:Domicilio:Estado”,
> • la columna “c_Municipio”, debe ser igual a la clave registrada en el
> atributo “Ubicaciones:Ubicacion:Domicilio:Municipio”, y
> • si existe el atributo de “Ubicaciones:Ubicacion:Domicilio:Localidad”,
> la columna de clave “c_Loc alidad”, debe ser igual a la clave
> registrada en el atributo
> “Ubicaciones:Ubicacion:Domicilio:Localidad”.
> En caso contrario se debe registrar texto libre.

## Matriz de errores

`Matriz_Errores_CCP_V31.xls`, hoja "Validaciones Carta Porte 3.1" (columnas "CASO DE VALIDACIÓN"
y "ERROR"):

| Código | Caso de validación | Error |
|---|---|---|
| `CP128` | Cuando se registre el nodo “Mercancias:TransporteFerroviario”, debe existir al menos un nodo “Ubicaciones:Ubicacion”, donde el atributo “Ubicaciones:Ubicacion:TipoUbicacion” contenga el valor “Origen”. | No existe el nodo "Ubicaciones:Ubicacion" con el atributo "Ubicaciones:Ubicacion:TipoUbicacion" que contenga el valor "Origen". |
| `CP129` | Cuando se registre el nodo “Mercancias:TransporteFerroviario”, deben existir al menos 5 nodos “Ubicaciones:Ubicacion”, donde el atributo “Ubicaciones:Ubicacion:TipoUbicacion” contenga el valor “Destino”. | No se registraron los 5 nodos "Ubicaciones:Ubicacion" donde el atributo "Ubicaciones:Ubicacion:TipoUbicacion" contenga el valor "Destino". |
| `CP130` | Cuando exista alguno de los nodos “Mercancias:Autotransporte”, “Mercancias:TransporteMaritimo” o “Mercancias:TransporteAereo”, deben existir al menos 2 nodos “Ubicaciones:Ubicacion”, donde existan los atributos “Ubicaciones:Ubicacion:TipoUbicacion” uno con el valor “Origen” y otro con el valor “Destino”. | El número de nodos de "Ubicaciones:Ubicacion" es menor a "2", o no existe al menos un atributo “Ubicaciones:Ubicacion:TipoUbicacion” con el valor "Origen" y "Destino", respectivamente. |
| `CP131` | Cuando exista el nodo “Mercancias:Mercancia:CantidadTransporta”, se debe registrar este atributo, en caso contrario se puede omitir. | No existe el atributo "Ubicacion:IDUbicacion" o está vacío, y se registró el nodo “Mercancias:Mercancia:CantidadTransporta”. |
| `CP132` | Cuando el valor registrado en este atributo no sea un RFC genérico, el RFC debe encontrarse en la lista del RFC inscritos no cancelados del SAT (l_RFC). | El valor registrado en el atributo "Ubicaciones:Ubicacion:RFCRemitenteDestinatario" es incorrecto o no se encuentra en la lista de RFC inscritos no cancelados del SAT (l_RFC). |
| `CP133` | Cuando el valor registrado en el atributo “Ubicaciones:Ubicacion:RFCRemitenteDestinatario” sea el RFC genérico extranjero (XEXX010101000), este atributo debe contener un valor, en caso contrario se debe omitir. | No se registró el atributo "Ubicacion:RFCRemitenteDestinatario" o no contiene un valor. |
| `CP134` | Este atributo debe existir siempre que el atributo “Ubicaciones:Ubicacion:NumRegIdTrib” contenga un valor, en caso contrario se debe omitir. La clave registrada en este atributo debe encontrarse en el catálogo catCFDI:c_Pais y debe ser distinta a “MEX”. | No existe información en el atributo "Ubicacion:NumRegIdTrib", la clave registrada en el atributo "Ubicacion:ResidenciaFiscal" no existe en el catálogo catCFDI:c_Pais o el valor registrado es igual a "MEX". |
| `CP135` | Cuando exista el nodo “Mercancias:Autotransporte”, este atributo se debe omitir. | No debe existir información en el atributo "Ubicacion:NumEstacion", siempre que se registre el nodo “Mercancias:Autotransporte”. |
| `CP136` | Este atributo debe contener un valor de la columna “Clave identificación” del catálogo catCartaPorte:c_Estaciones donde la columna “Clave transporte” corresponda con: • El valor “02”, cuando exista el nodo “Mercancias:TransporteMaritimo”. • El valor “03”, cuando exista el nodo “Mercancias:TransporteAereo”. • El valor “04”, cuando exista el nodo “Mercancias:TransporteFerroviario”. | El valor registrado en el atributo "Ubicacion:NumEstacion" contiene un valor no permitido o el valor registrado no corresponde con alguna de las claves "02","03" o "04". |
| `CP137` | Cuando el atributo “Ubicaciones:Ubicacion:NumEstacion” contenga un valor, este atributo debe existir y la descripción debe corresponder con el catálogo catCartaPorte:c_Estaciones, en caso contrario se debe omitir. | El atributo "Ubicacion:NombreEstacion" no contiene un valor o no corresponde con una clave del catálogo catCartaPorte:_Estaciones. |
| `CP138` | Cuando el atributo “Ubicacion:NumEstacion”, sea la referida a una extranjera, se debe registrar el nombre de dicha estación y no la descripción contenida en el catálogo. | La descripción "Extranjera" no es un valor válido para el nombre de la estación. |
| `CP139` | Cuando exista el nodo “Mercancias:TransporteMaritimo”, este atributo debe contener un valor, en caso contrario se debe omitir. | No se registró información en el atributo "Ubicacion:NavegacionTrafico" o se registró información en dicho atributo y no existe el nodo "Mercancias:TransporteMaritimo". |
| `CP140` | Cuando la clave registrada en el atributo “Ubicaciones:Ubicacion:NumEstacion”, corresponda a una estación extranjera, este atributo no debe existir; en caso contrario y siempre que exista alguno de los siguientes nodos “Mercancias:TransporteFerroviario”, “Mercancias:TransporteMaritimo” o “Mercancias:TransporteAereo”, se debe registrar una clave del catálogo catCartaPorte:c_TipoEstacion. | No se registró una clave en el atributo “Ubicacion:TipoEstacion” o no corresponde con el catálogo catCartaPorte:c_TipoEstacion, o se registró el nodo "Mercancias:Autotransporte" y este atributo “Ubicacion:TipoEstacion” no debe existir, o el valor registrado en el atributo “Ubicacion:NumEstacion”, corresponde a una estación extranjera. |
| `CP141` | Este atributo debe existir cuando se registre alguno de los siguientes nodos “Mercancias:Autotransporte” o “Mercancias:TransporteFerroviario”, y el atributo “Ubicaciones:Ubicación:TipoUbicacion” contenga el valor “Destino”; en caso contrario se debe omitir. | No existe el atributo "Ubicacion:DistanciaRecorrida" o no contiene un valor, o se registró dicho atributo cuando existe el nodo “Mercancias:Autotransporte” o “Mercancias:TransporteFerroviario” cuando el atributo “Ubicación:TipoUbicacion” contiene el valor "Origen". |
| `CP142` | Cuando exista el nodo “Mercancias:TransporteFerroviario” y en el atributo “Ubicaciones:Ubicacion:TipoEstacion”, se registre el valor “02” con descripción “Intermedia”, este nodo no debe existir; en caso contrario se debe registrar la información correspondiente en dicho nodo. | El nodo "Ubicacion:Domicilio" no debe existir cuando el valor registrado en el atributo “Ubicacion:TipoEstacion” sea igual a "02" y exista el nodo "Mercancias:TransporteFerroviario". |
| `CP143` | Cuando la clave del país sea distinta a "MEX", se debe registrar texto libre, en caso contrario en el atributo se debe registrar un valor en el atributo “Ubicaciones:Ubicacion:Domicilio:Colonia”, debe contener una clave del catálogo catCFDI:c_Colonia, donde la columna “c_CodigoPostal”, debe ser igual a la clave registrada en el atributo “Ubicaciones:Ubicacion:Domicilio:CodigoPostal”. | El atributo "Ubicaciones:Ubicación:Domicilio:Colonia" no contiene una clave del catálogo de catCFDI:c_Colonia cuando la clave del país es "MEX" o la clave registrada no corresponde con el valor del atributo "Ubicaciones:Ubicacion:Domicilio:CodigoPostal", o este está vacío. |
| `CP144` | Cuando el valor registrado en el atributo “Ubicaciones:Ubicacion:Domicilio:Pais” sea "MEX", este atributo debe contener un valor del catálogo catCFDI:c_Localidad, donde la columna c_Estado, coincida con el valor registrado en el atributo “Ubicaciones:Ubicacion:Domicilio:Estado”, en caso contrario puede registrar texto libre. | El atributo "Ubicaciones:Ubicación:Domicilio:Localidad" no contiene una clave del catálogo de catCFDI:c_Localidad cuando la clave del país es "MEX" o la clave registrada no corresponde con el valor del atributo "Ubicaciones:Ubicacion:Domicilio:Estado", o este está vacío. |
| `CP145` | Cuando la clave del país sea distinta a "MEX", se debe registrar texto libre; en caso contrario se debe registrar un valor en el atributo “Ubicaciones:Ubicacion:Domicilio:Municipio” debe contener una clave del catálogo catCFDI:c_Municipio, donde la columna “c_Estado”, debe ser igual a la clave registrada en el atributo “Ubicaciones:Ubicacion:Domicilio:Estado”. | El atributo "Ubicaciones:Ubicación:Domicilio:Municipio" no contiene una clave del catálogo de catCFDI:c_Municipio cuando la clave del país es "MEX" o la clave registrada no corresponde con el atributo "Ubicaciones:Ubicacion:Domicilio:Estado", o este está vacío. |
| `CP146` | Cuando el valor registrado en el atributo “Ubicaciones:Ubicacion:Domicilio:Pais” sea "MEX”, “USA” o “CAN", este atributo debe contener un valor del catálogo catCFDI:c_Estado, donde la columna “c_Pais”, coincida con el valor registrado en el atributo “Ubicaciones:Ubicacion:Domicilio:Pais”, en caso contrario se debe registrar texto libre. | El atributo "Ubicaciones:Ubicación:Domicilio:Estado" no contiene una clave del catálogo de cat:CFDI:c_Estado cuando la clave del país es "MEX", "USA" o "CAN". o la clave registrada no corresponde con el valor del atributo "Ubicaciones:Ubicacion:Domicilio:Pais", o este está vacío. |
| `CP147` | Cuando el valor registrado en el atributo “Ubicaciones:Ubicacion:Domicilio:Pais” sea "MEX”, este atributo debe contener un valor del catálogo catCFDI:c_CodigoPostal, donde: • La clave de la columna “c_Estado”, debe coincidir con el valor registrado en el atributo “Ubicaciones:Ubicacion:Domicilio:Estado”, • Cuando se registre un valor en el atributo Ubicaciones:Ubicacion:Domicilio:Municipio”, este valor debe corresponder a la clave de la columna de clave “c_Municipio”. • Cuando se registre un valor en el atributo "Ubicaciones:Ubicacion:Domicilio:Localidad”, este valor debe corresponder a la clave de la columna de clave “c_Localidad”. En caso contrario se debe registrar texto libre. | El atributo "Ubicaciones:Ubicacion:Domicilio:CodigoPostal" no contiene una clave del catálogo de catCFDI:c_CodigoPostal cuando la clave del país es "MEX" o la clave registrada no corresponde con el valor del atributo "Ubicaciones:Ubicacion:Domicilio:Estado", "Ubicaciones:Ubicacion:Domicilio:Municipio" y "Ubicaciones:Ubicacion:Domicilio:Localidad"; o este está vacío. |

## Instructivo de llenado del transporte ferroviario

`Instructivo_ComplementoCartaPorte_Ferroviario_31.pdf`, ejemplo del nodo `Ubicacion`: un origen
y cuatro destinos intermedios más el destino final ("TipoUbicacion: Destino (Deben existir 5
secciones)").

## Catálogos

`CatalogosCartaPorte31.xls`, hoja `c_Estaciones` (columnas "Clave identificación", "Descripción"
y "Clave transporte"; 5280 claves, ninguna con fecha de fin de vigencia). Las estaciones
extranjeras son las de descripción "Extranjera": `PM120` (02), `EA2346` (03) y `EF0001` (04).
Se copian en `cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/c_Estaciones.txt`.

Hoja `c_TipoEstacion`: 01 "Origen Nacional", 02 "Intermedia", 03 "Destino Final Nacional".

## Notas para implementar

- `CP130` y `CP141` usan los nodos de transporte de `Mercancias`; con varios (intermodal), cada
  regla se revisa con todos los que existan.
- `CP135` y `CP140` (sin estación ni tipo de estación con autotransporte) se aplican cuando el
  autotransporte es el único transporte, para no contradecir `CP136` y `CP140` en un traslado
  intermodal.
- `CP137`: el nombre se compara con la descripción del catálogo sin distinguir mayúsculas,
  acentos ni espacios repetidos.
- `CP142`: fuera de las estaciones intermedias del ferrocarril, cada ubicación lleva `Domicilio`.
- `CP144` a `CP146` usan las claves de `c_Estado`, `c_Municipio` y `c_Localidad` que el proyecto
  ya tiene (`catCFDI_V_4_20261204.xls`).
- `CP132` (l_RFC) queda fuera de alcance; `CP143` (`c_Colonia`) y `CP147` (`c_CodigoPostal`)
  quedaron como candidatos y los cubre la spec 023 (ver
  [domicilios-codigo-postal.md](domicilios-codigo-postal.md)).
