# Fragmento: Medios de transporte y figuras del complemento Carta Porte 3.1

Respalda: spec 022 (`CCP-050` a `CCP-060`, y `CCP-026` a `CCP-028` para los domicilios de las
figuras).

## Estándar del complemento Carta Porte 3.1

`Carta_Porte_31.pdf`, sección 8 "Validaciones adicionales a realizar por el Proveedor", nodos
`Autotransporte`, `TransporteMaritimo`, `TransporteAereo`, `TransporteFerroviario` y
`FiguraTransporte`, págs. 128 a 132 (texto extraído del PDF; los saltos de línea y algunos
espacios dentro de palabras vienen de la extracción):

> Elemento: CartaPorte31:CartaPorte:Mercancias:Autotransporte:Seguros
> Atributos
> CartaPorte31:CartaPorte:Mercancias:Autotransporte:Seguros: AseguraMedAmbiente
> Validar Cuando en el atributo “Mercancias:Mercancia:MaterialPeligroso” se registre
> “Sí”, este atributo debe contener un valor, en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:Autotransporte:Seguros:PolizaMedAmbiente
> Validar Cuando se registre un valor en el atributo
> “Mercancias:Autotransporte:Seguros:AseguraMedAmbiente”; este atributo
> debe existir, en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:Autotransporte:Remolques
> Validar Cuando el valor registrado en el atributo
> “Mercancias:Autotransporte:IdentificacionVehicular:ConfigVehicular” del
> catálogo catCartaPorte:c_ConfigAutotransporte, contenga en la columna
> “Remolque” el valor “1”, este nodo debe existir, si contiene el valor “0,1” el
> nodo puede existir, en caso de contener el valor “0” este nodo se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:TransporteMaritimo:
> PermisoTempNavegacion
> Validar Cuando el atributo “NacionalidadEmbarc” contenga un valor distinto de
> “MEX” este atributo debe existir y contener un valor, en caso contrario se
> debe omitir.
> Elemento: CartaPorte31:TransporteMaritimo:Contenedor
> Atributos
> CartaPorte31:TransporteMaritimo:Contenedor:TipoContenedor
> Validar Cuando el valor registrado en el atributo
> "TransporteMaritimo:Contenedor:TipoContenedor" sea “CM011” con
> descripción “Ferri” del catálogo catCartaPorte:c_ContenedorMaritimo:
> • Los atributos
> “TransporteMaritimo:Contenedor:MatriculaContenedor” y
> “TransporteMaritimo:Contenedor:NumPrecinto” no deben
> existir, e n caso contrario estos atributos deben contener un
> valor.
> • Los atributos
> "TransporteMaritimo:Contenedor:IdCCPRelacionado",
> "TransporteMaritimo:Contenedor:PlacaVMCCP" y
> "TransporteMaritimo:Contenedor:FechaCertificacionCCP"
> deben existir y contener un valor, en caso contrario se deben
> omitir.
> Elemento: CartaPorte31:TransporteMaritimo:Contenedor:RemolquesCCP
> Nodo
> Validar Cuando la clave del atributo
> “TransporteMaritimo:Contenedor:TipoContenedor” sea “CM011” con
> descripción “Ferri” del catálogo catCartaPorte:c_ContenedorMaritimo, este
> nodo puede existir.
> Elemento: CartaPorte31:CartaPorte:Mercancias:TransporteAereo
> Atributos
> CartaPorte31:CartaPorte:Mercancias:TransporteAereo:RFCEmbarcador
> Validar El valor registrado en este atributo debe encontrarse en la lista del RFC
> inscritos no cancelados del SAT (l_RFC).
> CartaPorte31:CartaPorte:Mercancias:TransporteAereo:NumRegIdTribEmbarc
> Validar Cuando el atributo “Mercancias:TransporteAereo:RFCEmbarcador” no
> contenga un valor, este atributo debe existir.
> CartaPorte31:CartaPorte: Mercancias:TransporteAereo:ResidenciaFiscalEmbarc
> Validar Cuando el atributo “Mercancias:TransporteAereo:NumRegIdTribEmbarc”
> contenga un valor, la clave registrada en este atributo debe ser distinta a
> “MEX” y encontrarse en el catálogo catCFDI:c_Pais.
> Elemento: CartaPorte31:CartaPorte:Mercancias:TransporteFerroviario
> Atributos
> CartaPorte31:CartaPorte:Mercancias:TransporteFerroviario:Carro:ToneladasNetasCarro
> Validar Cuando  exista  el   nodo
> “Mercancias:TransporteFerroviario:Carro:Contenedor”, el valor de este
> atributo debe ser igual a la suma de los valores registrados en kilogramos
> convertidos a  toneladas de  los atributos
> “Mercancias:TransporteFerroviario:Carro:Contenedor:PesoNetoMercancia”.
> En caso de no existir el nodo “Carro:Contenedor”, este atributo debe tener un
> valor.
> CartaPorte31:CartaPorte:Mercancias:TransporteFerroviario:Carro
> Nodo:Contenedor
> Validar Cuando el valor registrado en  el  atributo
> “Mercancias:TransporteFerroviario:TipoDeServicio”  del catálogo
> catCartaPorte:c_TipoDeServicio, contenga en la columna “Contenedor” el
> valor “1”, este nodo debe existir, en caso contrario se debe omitir.
> Elemento: CartaPorte:FiguraTransporte
> CartaPorte31:CartaPorte:FiguraTransporte
> Nodo
> Validar Cuando exista el nodo “Mercancias:Autotransporte”, este elemento debe
> existir.
> CartaPorte31:CartaPorte:FiguraTransporte:TiposFigura
> Validar Cuando exista el nodo “Mercancias:Autotransporte”, este nodo debe
> existir al menos una vez donde el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:TipoFigura” debe contener la
> clave  “01”  del  catálogo catCartaPorte:c_FiguraTransporte,  que
> corresponde a “Operador”.
> CartaPorte31:CartaPorte:FiguraTransporte:TiposFigura:RFCFigura
> Validar El valor registrado en este atributo debe encontrarse en la lista del RFC
> inscritos no cancelados del SAT (l_RFC), en caso contrario se debe omitir
> este atributo y registrar la información correspondiente en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:NumRegIdTribFigura”.
> CartaPorte31:CartaPorte:FiguraTransporte:TiposFigura:NumLicencia
> Validar Cuando el valor registrado en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:TipoFigura” sea igual a “01”,
> este atributo debe existir, en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:FiguraTransporte:TiposFigura:NumRegIdTribFigura
> Validar Cuando el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:RFCFigura” no contenga un
> valor, este atributo debe existir.
> CartaPorte31:CartaPorte:FiguraTransporte:TiposFigura:ResidenciaFiscalFigura
> Validar Este atributo debe existir siempre que el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:NumRegIdTribFigura”
> contenga un valor, en caso contrario se debe omitir.
> La clave registrada en este atributo debe encontrarse en el catálogo
> catCFDI:c_Pais y ser distinta a “MEX”.
> CartaPorte31:CartaPorte:FiguraTransporte:TiposFigura:PartesTransporte
> Validar Cuando en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:TipoFigura” se registre el
> valor “02” o “03”, este nodo debe existir, en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Colonia
> Validar Cuando la clave del país sea distinta a "MEX", se debe registrar texto
> libre, en caso contrario el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Colonia” debe
> contener una clave del catálogo “catCFDI:c_Colonia”, donde la columna
> “c_CodigoPostal”, debe ser igual a la clave registrada en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:CodigoPostal”.
> CartaPorte31:CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Localidad
> Validar Cuando el valor registrado en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Pais” sea "MEX",
> este atributo debe contener un valor del catálogo catCFDI:c_Localidad,
> donde la columna c_Estado, coincida con el valor registrado en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Estado”, en caso
> contrario puede registrar texto libre.
> CartaPorte31:CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Municipio
> Validar Cuando la clave del país sea distinta a "MEX", se debe registrar texto
> libre; en caso contrario el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Municipio” debe
> contener una clave del catálogo “catCFDI:c_Municipio”, donde la
> columna “c_Estado”, debe ser igual a la clave registrada en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Estado”.
> CartaPorte31:CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Estado
> Validar Cuando el valor registrado en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Pais” sea "MEX”,
> “USA” o “CAN", este atributo debe contener un valor del catálogo
> catCFDI:c_Estado, donde la columna “c_Pais”, coincida con el valor
> registrado en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Pais”,  en  caso
> contrario se debe registrar texto libre.
> CartaPorte31:CartaPorte:FiguraTransporte:TiposFigura:Domicilio:CodigoPostal
> Validar Cuando el valor registrado en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Pais” sea "MEX”,
> este atributo debe contener un valor del catálogo
> catCFDI:c_CodigoPostal, donde:
> • La clave de la columna “c_Estado”, coincida con el valor registrado
> en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Estado”,
> • la columna “c_Municipio”, debe ser igual a la clave registrada en el
> atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Municipio”, y
> • si existe el atributo de
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Localidad”, la
> columna de clave “c_Localidad”, debe ser igual a la clave
> registrada en el atributo
> “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Localidad”.
> En caso contrario se debe registrar texto libre.

## Matriz de errores

`Matriz_Errores_CCP_V31.xls`, hoja "Validaciones Carta Porte 3.1" (columnas "CASO DE VALIDACIÓN"
y "ERROR"):

| Código | Caso de validación | Error |
|---|---|---|
| `CP182` | Cuando en el atributo “Mercancias:Mercancia:MaterialPeligroso” se registre “Sí”, este atributo debe contener un valor, en caso contrario se debe omitir. | No existe el atributo "Seguros:AseguraMedAmbiente", se registró sin información o el valor del atributo "Mercancia:MaterialPeligroso” es "No". |
| `CP183` | Cuando se registre un valor en el atributo “Mercancias:Autotransporte:Seguros:AseguraMedAmbiente”; este atributo debe existir, en caso contrario se debe omitir. | No existe el atributo "Seguros:PolizaMedAmbiente", se registró sin información o no existe el atributo "Seguros:AseguraMedAmbiente”. |
| `CP184` | Cuando el valor registrado en el atributo “Mercancias:Autotransporte:IdentificacionVehicular:ConfigVehicular” del catálogo catCartaPorte:c_ConfigAutotransporte, contenga en la columna “Remolque” el valor “1”, este nodo debe existir, si contiene el valor “0,1” el nodo puede existir, en caso de contener el valor “0” este nodo se debe omitir. | No existe el nodo "Autotransporte:Remolques", se registró sin información o el valor registrado en el atributo "IdentificacionVehicular:ConfigVehicular" contiene un valor diferente de "0,1" o "1" en la columna "Remolque" del catálogo c_ConfigAutotransporte. |
| `CP185` | Cuando en el atributo "TransporteMaritimo:NacionalidadEmbarc" contenga un valor diferente de "MEX" este atributo debe existir y contener un valor, en caso contrario se debe omitir. | El atributo "TransporteMaritimo:PermisoTempNavegacion" no debe existir cuando el valor registrado en el atributo "TransporteMaritimo:NacionalidadEmbarc es "MEX". |
| `CP186` | Cuando el valor registrado en el atributo "TransporteMaritimo:Contenedor:TipoContenedor" sea “CM011” con descripción “Ferri” del catálogo catCartaPorte:c_ContenedorMaritimo: • Los atributos “TransporteMaritimo:Contenedor:MatriculaContenedor” y “TransporteMaritimo:Contenedor:NumPrecinto” no deben existir, en caso contrario estos atributos deben contener un valor. • Los atributos "TransporteMaritimo:Contenedor:IdCCPRelacionado", "TransporteMaritimo:Contenedor:PlacaVMCCP" y "TransporteMaritimo:Contenedor:FechaCertificacionCCP" deben existir y contener un valor, en caso contrario se deben omitir. | El valor registrado en el atributo "TransporteMaritimo:Contenedor:TipoContenedor" es diferente de "CM011", “TransporteMaritimo:Contenedor:NumPrecinto” y “TransporteMaritimo:Contenedor:MatriculaContenedor” deben contener un valor y "TransporteMaritimo:Contenedor:IdCCPRelacionado", "TransporteMaritimo:Contenedor:PlacaVMCCP" y "TransporteMaritimo:Contenedor:FechaCertificacionCCP" no deben existir. |
| `CP187` | Cuando la clave del atributo “TransporteMaritimo:Contenedor:TipoContenedor” sea “CM011” con la descripción “Ferri” del catálogo catCartaPorte:c_ContenedorMaritimo, este nodo puede existir, en otro caso se debe omitir. | El atributo "TransporteMaritimo:Contenedor:TipoContenedor” contiene un valor distinto de "CM011" y el atributo "TransporteMaritimo:Contenedor:RemolquesCCP" no debe existir. |
| `CP188` | El valor registrado en este atributo debe encontrarse en la lista del RFC inscritos no cancelados del SAT (l_RFC). | El valor registrado en el atributo "TransporteAereo:RFCEmbarcador" no se encuentra en la lista de RFC inscritos no cancelados del SAT (l_RFC), está vacío o ya se registró el atributo "TransporteAereo:NumRegIdTribEmbarc". |
| `CP189` | Cuando el atributo “Mercancias:TransporteAereo:RFCEmbarcador” no contenga un valor, este atributo debe existir. | No existe información en el atributo "TransporteAereo:NumRegIdTribEmbarc" o ya se registró el atributo "TransporteAereo:RFCEmbarcador". |
| `CP190` | Cuando el atributo “Mercancias:TransporteAereo:NumRegIdTribEmbarc” contenga un valor, la clave registrada en este atributo debe ser distinta a “MEX” y encontrarse en el catálogo catCFDI:c_Pais. | No existe el atributo "TransporteAereo:ResidenciaFiscalEmbarc", está vacío, no corresponde con alguna de las claves del catálogo catCFDI:c_Pais o la clave registrada es igual a "MEX", o no existe el atributo "NumregIdTribEmbarc". |
| `CP191` | Cuando exista el nodo “Mercancias:TransporteFerroviario:Carro:Contenedor”, el valor de este atributo debe ser igual a la suma de los valores registrados en kilogramos convertidos en toneladas de los atributos “Mercancias:TransporteFerroviario:Carro:Contenedor:PesoNetoMercancia” En caso de no existir el nodo “Carro:Contenedor”, este atributo debe tener un valor. | No existe el atributo "Carro:ToneladasNetasCarro", está vacío, o la suma no corresponde con los valores registrados en el atributo “Contenedor:PesoNetoMercancia”. |
| `CP192` | Cuando el valor registrado en el atributo “Mercancias:TransporteFerroviario:TipoDeServicio” del catálogo catCartaPorte:c_TipoDeServicio, contenga en la columna “Contenedor” el valor “1”, este nodo debe existir, en caso contrario se debe omitir. | No existe el nodo "Carro:Contenedor", se registró sin información, o el valor registrado en el atributo "Mercancias:TransporteFerroviario:TipoDeServicio" contiene un valor diferente de "1" en la columna "Contenedor" del catálogo catCartaPorte:c_TipoDeServicio. |
| `CP193` | Cuando exista el nodo “Mercancias:Autotransporte”, este elemento debe existir. | No existe el nodo "CartaPorte:FiguraTransporte" o se registró sin información. |
| `CP194` | Cuando exista el nodo “Mercancias:Autotransporte”, este nodo debe existir al menos una vez donde el atributo “CartaPorte:FiguraTransporte:TiposFigura:TipoFigura” debe contener la clave “01” del catálogo catCartaPorte:c_FiguraTransporte, que corresponde a “Operador”. | No existe el nodo "FiguraTransporte:TiposFigura" o se registró sin información. |
| `CP195` | El valor registrado en este atributo debe encontrarse en la lista del RFC inscritos no cancelados del SAT (l_RFC), en caso contrario se debe omitir este atributo y registrar la información correspondiente en el atributo "CartaPorte:FiguraTransporte:TiposFigura:NumRegIdTribFigura". | El valor registrado en el atributo "TiposFigura:RFCFigura" no se encuentra en la lista de RFC inscritos no cancelados del SAT (l_RFC), está vacío o ya se registró el atributo "TiposFigura:NumRegIdTribFigura". |
| `CP196` | Cuando el valor registrado en el atributo “CartaPorte:FiguraTransporte:TiposFigura:TipoFigura” sea igual a “01”, este atributo debe existir, en caso contrario se debe omitir. | No existe el atributo "TiposFigura:NumLicencia", no cumple con el patrón, o el valor registrado en el atributo "TiposFigura:TIpoFigura" es diferente de "01". |
| `CP197` | Cuando el atributo “CartaPorte:FiguraTransporte:TiposFigura:RFCFigura” no contenga un valor, este atributo debe existir. | No existe información en el atributo "TiposFigura:NumRegIdTribFigura" o ya se registró el atributo "TiposFigura:RFCFigura". |
| `CP198` | Este atributo debe existir siempre que el atributo “CartaPorte:FiguraTransporte:TiposFigura:NumRegIdTribFigura” contenga un valor, en caso contrario se debe omitir. La clave registrada en este atributo debe encontrarse en el catálogo catCFDI:c_Pais y ser distinta a “MEX”. | No existe el atributo "TiposFigura:ResidenciaFiscalFigura", está vacío, no corresponde con alguna de las claves del catálogo catCFDI:c_Pais o la clave registrada es igual a "MEX" o no existe el atributo "NumRegIdTribFigura". |
| `CP199` | Cuando en el atributo “CartaPorte:FiguraTransporte:TiposFigura:TipoFigura” se registre el valor “02” o “03”, este nodo debe existir, en caso contrario se debe omitir. | No existe el nodo "TiposFigura:PartesTransporte", se registró sin información o el valor registrado en el atributo "TiposFigura:TipoFigura" tiene un valor diferente de "02" o "03". |
| `CP200` | Cuando la clave del país sea distinta a "MEX", se debe registrar texto libre, en caso contrario se debe registrar un valor en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Colonia” debe contener una clave del catálogo catCFDI:c_Colonia, donde la columna “c_CodigoPostal”, debe ser igual a la clave registrada en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:CodigoPostal”. | El atributo "TiposFigura:Domicilio:Colonia" no contiene una clave del catálogo de catCFDI:c_Colonia cuando la clave del país es "MEX" o la clave registrada no corresponde con el valor del atributo "Domicilio:CodigoPostal", o este está vacío. |
| `CP201` | Cuando el valor registrado en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Pais” sea "MEX", este atributo debe contener un valor del catálogo catCFDI:c_Localidad, donde la columna c_Estado, coincida con el valor registrado en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Estado”, en caso contrario puede registrar texto libre. | El atributo "TiposFigura:Domicilio:Localidad" no contiene una clave del catálogo de c_Localidad cuando la clave del país es "MEX" o la clave registrada no corresponde con el valor del atributo "Domicilio:Estado", o este está vacío. |
| `CP202` | Cuando la clave del país sea distinta a "MEX", se debe registrar texto libre; en caso contrario se debe registrar un valor en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Municipio” debe contener una clave del catálogo catCFDI:c_Municipio, donde la columna “c_Estado”, debe ser igual a la clave registrada en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Estado”. | El atributo "TiposFigura:Domicilio:Municipio" no contiene una clave del catálogo de c_Municipio cuando la clave del país es "MEX" o la clave registrada no corresponde con el valor del atributo "Domicilio:Estado", o este está vacío. |
| `CP203` | Cuando el valor registrado en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Pais” sea "MEX”, “USA” o “CAN", este atributo debe contener un valor del catálogo catCFDI:c_Estado, donde la columna “c_Pais”, coincida con el valor registrado en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Pais”, en caso contrario se debe registrar texto libre. | El atributo "TiposFigura:Domicilio:Estado" no contiene una clave del catálogo de c_Estado cuando la clave del país es "MEX", "USA" o "CAN". o la clave registrada no corresponde con valor del atributo "Domicilio:Pais", o este está vacío. |
| `CP204` | Cuando el valor registrado en el atributo “CartaPorte:FiguraTransporte:TiposFigura:Domicilio:Pais” sea "MEX”, este atributo debe contener un valor del catálogo catCFDI:c_CodigoPostal, donde: • La clave de la columna “c_Estado”, debe coincidir con el valor registrado en el atributo “Ubicaciones:Ubicacion:Domicilio:Estado”, • Cuando se registre un valor en el atributo Ubicaciones:Ubicacion:Domicilio:Municipio”, este valor debe corresponder a la clave de la columna de clave “c_Municipio”. • Cuando se registre un valor en el atributo Ubicaciones:Ubicacion:Domicilio:Localidad”, este valor debe corresponder a la clave de la columna de clave “c_Localidad”. En caso contrario se debe registrar texto libre. | El atributo "TiposFigura:Domicilio:CodigoPostal" no contiene una clave del catálogo de c_CodigoPostal cuando la clave del país es "MEX" o la clave registrada no corresponde con el valor del atributo "Domicilio:Estado", "Domicilio:Municipio" y "Domicilio:Localidad"; o este está vacío. |

## Catálogos

`CatalogosCartaPorte31.xls`:

- Hoja `c_ConfigAutotransporte`, columna "Remolque": 1 en 21 claves (`C2R2`, `C3R2`, `C2R3`,
  `C3R3`, `T2S1`, `T2S2`, `T2S3`, `T3S1`, `T3S2`, `T3S3`, `T2S1R2`, `T2S2R2`, `T2S1R3`, `T3S1R2`,
  `T3S1R3`, `T3S2R2`, `T3S2R3`, `T3S2R4`, `T2S2S2`, `T3S2S2` y `T3S3S2`), "0, 1" en `VL` y
  `OTROEVGP`, y 0 en las otras 11.
- Hoja `c_TipoDeServicio`, columna "Contenedor": 1 en `TS02` (Carros Ferroviarios intermodal) y
  `TS04` (Tren unitario Intermodal), 0 en `TS01` y `TS03`.
- Hoja `c_ContenedorMaritimo`: `CM011` es "Ferri".

Ninguna de esas claves tiene fecha de fin de vigencia. Las listas son cortas y viven en
`CartaPorteTransporteRules`.

## Notas para implementar

- `CP184`: con una configuración sin remolque (columna 0) se reporta cada nodo `Remolques`.
- `CP186` y `CP187`: con `CM011` se rechazan `MatriculaContenedor` y `NumPrecinto` y se exigen
  `IdCCPRelacionado`, `PlacaVMCCP` y `FechaCertificacionCCP`; con cualquier otro tipo, al revés
  (la parte "en caso contrario" de cada lista). `RemolquesCCP` solo puede ir con `CM011`.
- `CP191`: la suma de `PesoNetoMercancia` (kilogramos) se divide entre 1000 y se compara con
  `ToneladasNetasCarro` como número. Sin contenedores, el XSD ya exige el atributo.
- `CP193` y `CP194` se reportan juntos con `CCP-057`: falte el nodo `FiguraTransporte` o falte el
  operador, lo que se pide es una figura `01`.
- `CP189` y `CP197`: solo se exige `NumRegIdTrib...` cuando no hay RFC; la lista l_RFC (`CP188`,
  `CP195`) queda fuera de alcance.
- `CP198`: `ResidenciaFiscalFigura` se exige con `NumRegIdTribFigura`, se rechaza sin él y nunca
  puede ser `MEX`. En `CP190` (aéreo) el estándar no pide omitirla, así que solo se exige y se
  revisa que no sea `MEX`.
- `CP201` a `CP203`: los domicilios de las figuras se revisan con las mismas reglas y códigos que
  los de las ubicaciones (`CCP-026` a `CCP-028`). `CP200` (`c_Colonia`) y `CP204`
  (`c_CodigoPostal`), igual que `CP143` y `CP147`, los cubre la spec 023 (ver
  [domicilios-codigo-postal.md](domicilios-codigo-postal.md)).
