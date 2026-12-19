# Fragmento: Comprobante y nodo CartaPorte del complemento Carta Porte 3.1

Respalda: spec 019 (`CCP-001` a `CCP-015`).

## Estándar del complemento Carta Porte 3.1

`Carta_Porte_31.pdf`, sección 8 "Validaciones adicionales a realizar por el Proveedor", apartados
A y B, págs. 118 a 121 (texto extraído del PDF; los saltos de línea y algunos espacios dentro de
palabras vienen de la extracción):

> A. Validaciones aplicables al comprobante base CFDI
> Elemento: cfdi:Comprobante
> Atributos:
> cfdi:Comprobante:SubTotal
> Validar Cuando el atributo “Comprobante:TipoDeComprobante” contenga el
> valor “T”, que corresponde a la descripción de “Traslado”, el valor de este
> atributo debe ser igual a cero.
> cfdi:Comprobante:Moneda
> Validar Cuando el atributo “Comprobante:TipoDeComprobante” contenga el
> valor “T”, que corresponde a la descripción de “Traslado”, el valor de este
> atributo debe ser igual a “XXX”.
> Si el atributo “Comprobante:TipoDeComprobante” contiene el valor “I”
> que corresponde a la descripción de “Ingreso”, el valor de este atributo
> debe ser diferente de “XXX”.
> cfdi:Comprobante:ObjetoImp
> El atributo debe contener un valor del catálogo c_ObjetoImp donde la
> clave corresponda con:
> • El valor “01”, No objeto de impuesto.
> • El valor “02”, Sí objeto de impuesto.
> • El valor “03”, Sí objeto de impuesto y no obligado al desglose.
> • El valor "04", Sí objeto del impuesto y no causa impuesto.
> Si el valor registrado en este atributo es “02” el nodo hijo Impuestos del
> nodo Concepto debe existir, en caso contrario no debe existir dicho nodo.
> cfdi:Comprobante:Total
> Validar Cuando el atributo “Comprobante:TipoDeComprobante” cont enga el
> valor “T”, que corresponde a la descripción de “Traslado”, el valor de este
> atributo debe ser igual a cero.
> cfdi:Comprobante:
> Nodo: Receptor
> cfdi:Comprobante:Receptor:Rfc
> Validar Cuando el atributo “Comprobante:TipoDeComprobante” contenga el
> valor “T”, que corresponde a la descripción de “Traslado”, el valor de este
> atributo debe ser igual al registrado en el atributo
> “Comprobante:Emisor:Rfc”.
> Por otro lado, cuando el atributo “Comprobante:TipoDeComprobante”
> contenga el valor “I”, que corresponde a la descripción de “Ingreso”, y no
> se utilice el RFC genérico, se podrá capturar el RFC del cliente, siempre
> y cuando éste se encuentre en la lista de RFC inscritos no cancelados
> del SAT (l_RFC).
> cfdi:Comprobante:Conceptos:Concepto:ClaveProdServ
> Validar Cuando el atributo “Comprobante:TipoDeComprobante” contenga el
> valor “I”, que corresponde a la descripción de “Ingreso”, se debe registrar
> alguna de las siguientes claves de servicio:
> 78101500, 78101501, 78101502, 78101503, 78101600, 78101601,
> 78101602, 78101603, 78101604, 78101700, 78101701, 78101702,
> 78101703, 78101704, 78101705, 78101706, 78101800, 78101801,
> 78101802, 78101803, 78101804, 78101806, 78101807, 78101900,
> 78101901, 78101902, 78101903, 78101904, 78101905, 78102200,
> 78102201, 78102203, 78102204, 78102205, 78121603, 78141500,
> 78141501, 84121806, 92121800, 92121801 o 92121802.
> Para el caso de que se registre alguna de las siguientes claves
> relacionadas con el transporte de carga intermodal: 78101900,
> 78101901,  78101902,  78101903,  78101904  o  78101905,  en  el
> complemento Carta Porte debe existir más de uno de los siguientes
> nodos:
> • "Mercancias:Autotransporte",
> • “Mercancias:TransporteMaritimo",
> • "Mercancias:TransporteAereo",
> • "Mercancias:TransporteFerroviario".
> cfdi:Comprobante:Receptor:UsoCFDI
> Validar Cuando el atributo “Comprobante:TipoDeComprobante” contenga el
> valor “T”, que corresponde a la descripción de “Traslado”, el valor de este
> atributo debe ser igual a “S01” con descripción “Sin efectos fiscales.”
> Para CFDI 4.0 y posteriores.
> B. Validaciones aplicables al complemento Carta Porte
> Elemento:CartaPorte31:CartaPorte
> Validar El nodo “CartaPorte” se debe registrar como un nodo hijo del nodo
> Complemento en el CFDI.
> En el CFDI solo debe existir un nodo de “CartaPorte”.
> Este co mplemento puede coexistir con los siguientes complementos:
> Timbre Fiscal Digital, Comercio Exterior, Persona Física Integrante de
> Coordinado, Impuestos Locales, Leyendas Fiscales y aquellos
> complementos Concepto en los que se defina su relación con este
> complemento.
> Cuando el atributo “Comprobante:TipoDeComprobante” sea distinto de
> "I" o "T", este complemento no debe existir.
> Atributos
> CartaPorte31:CartaPorte:EntradaSalidaMerc
> Validar Cuando el atributo “CartaPorte:TranspInternac” contenga el valor “Sí”, se
> debe capturar información en este atributo.
> Si el atributo “CartaPorte:TranspInternac” contiene el valor “No”, este
> atributo no debe existir.
> CartaPorte31:CartaPorte:PaisOrigenDestino
> Cuando el atributo “CartaPorte:TranspInternac” contenga el va lor “Sí”, este
> atributo debe contener un valor del catálogo catCFDI:c_Pais, que
> corresponda al país de origen o destino de las mercancías que se están
> trasladando en los distintos medios de transporte.
> Si el atributo “CartaPorte:TranspInternac” contiene el valor “No”, este atributo
> no debe existir.
> CartaPorte31:CartaPorte:ViaEntradaSalida
> Validar Cuando en el atributo “CartaPorte:TranspInternac” se registre el valor “Sí”,
> este atributo debe contener una clave del catálogo
> catCartaPorte:c_CveTransporte, que corresponda al medio de  transporte en
> el que se están trasladando los bienes y/o mercancías.
> Si el atributo “CartaPorte:TranspInternac” contiene el valor “No”, este atributo
> no debe existir.
> CartaPorte31:CartaPorte:TotalDistRec
> Validar Este atribut o debe contener un valor siempre que existan los nodos
> “Mercancias:Autotransporte” o “Mercancias:TransporteFerroviario”, en caso
> contrario este atributo no debe existir.
> El valor registrado deberá corresponder con la suma de los atributos
> "DistanciaRecorrida" de los nodos “Ubicaciones:Ubicacion", siempre que
> exista el atributo “Ubicaciones:Ubicacion:TipoUbicacion” con valor “Destino”.
> CartaPorte31:CartaPorte:UbicacionPoloOrigen
> CartaPorte31:CartaPorte:UbicacionPoloDestino
> Validar Cuando el atributo Regi stroISTMO contenga el valor “Sí” los campos
> UbicacionPoloOrigen y UbicacionPoloDestino deben existir y contener un
> valor.
> Cuando el atributo RegistroISTMO no contenga ningún valor los campos
> UbicacionPoloOrigen y UbicacionPoloDestino no deben existir.
> Elemento: CartaPorte31:CartaPorte
> Nodo: RegimenesAduaneros
> Validar Cuando el atributo “TranspInternac” contenga el valor “Sí”, este nodo puede
> existir, en caso contrario se debe omitir.
> Elemento: CartaPorte31:CartaPorte:RegimenesAduaneros
> Atributos
> Cartaporte31:CartaPorte:RegimenesAduaneros:RegimenAduaneroCCP:RegimenAduanero
> Validar Cuando el atributo “EntradaSalidaMerc” contenga un valor, este atributo debe
> existir y contener un valor del catálogo catCartaPorte:c_RegimenAduanero.
> • Cuando el atributo “EntradaSalidaMerc” contenga el valor “Entrada”, debe
> contener un valor del catálogo c_RegimenAduanero donde la columna
> ImpoExpo contenga el valor “Entrada” o “Salida,Entrada”.
> • Cuando el atributo “EntradaSalidaMerc” contenga el valor “Salida”, debe
> contener un  valor del catálogo c_RegimenAduanero donde la columna
> ImpoExpo contenga el valor “Salida” o “Salida,Entrada”.

## Matriz de errores

`Matriz_Errores_CCP_V31.xls`, hoja "Validaciones Carta Porte 3.1" (columnas "CASO DE VALIDACIÓN"
y "ERROR"):

| Código | Caso de validación | Error |
|---|---|---|
| `CP101` | El valor registrado debe ser “4.0”. | El valor registrado en este atributo es diferente a "4.0" |
| `CP102` | Cuando el atributo “Comprobante:TipoDeComprobante” contenga el valor “T”, que corresponde a la descripción de “Traslado”, el valor de este atributo debe ser igual a cero. | El valor del atributo "Comprobante:TipoDeComprobante" es diferente de "T" o "I", o el valor registrado en el atributo "Comprobante:Subtotal" es diferente de cero. |
| `CP103` | Cuando el atributo “Comprobante:TipoDeComprobante” contenga el valor “T”, que corresponde a la descripción de “Traslado”, el valor de este atributo debe ser igual a “XXX”. | El valor del atributo "Comprobante:TipoDeComprobante" es diferente de "T" o el valor registrado en el atributo "Comprobante:Moneda" es diferente de "XXX". |
| `CP104` | Si el atributo “Comprobante:TipoDeComprobante” contiene el valor “I” que corresponde a la descripción de “Ingreso”, el valor de este atributo debe ser diferente de “XXX”. | El valor del atributo "Comprobante:TipoDeComprobante" es diferente de "I" o el valor registrado en el atributo "Comprobante:Moneda" es igual a "XXX". |
| `CP105` | Cuando el atributo “Comprobante:TipoDeComprobante” contenga el valor “T”, que corresponde a la descripción de “Traslado”, el valor de este atributo debe ser igual a cero. | El valor del atributo "Comprobante:TipoDeComprobante" es diferente de "T" o "I", o el valor registrado en el atributo "Comprobante:Total" es diferente de cero. |
| `CP106` | El atributo debe contener un valor del catálogo catCFDI:c_ObjetoImp donde la clave corresponda con: • El valor “01”, No objeto de impuesto. • El valor “02”, Sí objeto de impuesto. • El valor “03”, Sí objeto de impuesto y no obligado al desglose. • El valor "04", Sí objeto del impuesto y no causa impuesto. • El valor "05", Sí objeto del impuesto, IVA crédito PODEBI. Cuando el valor sea "02", se deben desglosar los impuestos a nivel Concepto. | El valor del atributo "Conceptos:Concepto:ObjetoImp" no contiene un valor del catálogo catCFDI:c_ObjetoImp, o no contiene un valor. |
| `CP107` | Cuando el atributo “Comprobante:TipoDeComprobante” contenga el valor “T”, que corresponde a la descripción de “Traslado”, el valor de este atributo debe ser igual al registrado en el atributo “Comprobante:Emisor:Rfc”. | El valor del atributo "Comprobante:TipoDeComprobante" es diferente de "T" y el valor registrado en el atributo "Comprobante:Receptor:Rfc" es diferente al registrado en "Comprobante:Emisor:Rfc". |
| `CP108` | Cuando el atributo “Comprobante:TipoDeComprobante” contenga el valor “I”, que corresponde a la descripción de “Ingreso”, y no se utilice el RFC genérico, se podrá capturar el RFC del cliente, siempre y cuando éste se encuentre en la lista de RFC inscritos no cancelados del SAT (l_RFC). | El valor del atributo "Comprobante:TipoDeComprobante" es diferente de "I", o el valor del atributo "Comprobante:Receptor:Rfc" no corresponde con el RFC genérico, o no se encuentra en la lista de RFC inscritos no cancelados del SAT (l_RFC). |
| `CP109` | Cuando el atributo “Comprobante:TipoDeComprobante” contenga el valor “I”, que corresponde a la descripción de “Ingreso”, se debe registrar alguna de las siguientes claves de servicio: 78101500, 78101501, 78101502, 78101503, 78101600, 78101601, 78101602, 78101603, 78101604, 78101700, 78101701, 78101702, 78101703, 78101704, 78101705, 78101706, 78101800, 78101801, 78101802, 78101803, 78101804, 78101806, 78101807, 78101900, 78101901, 78101902, 78101903, 78101904, 78101905, 78102200, 78102201, 78102203, 78102204, 78102205, 78121603, 78141500, 78141501, 84121806, 92121800, 92121801 o 92121802. | El valor del atributo "Comprobante:TipoDeComprobante", es diferente de "I" o el valor registrado en el atributo "Conceptos:Concepto:ClaveProdServ" es diferente de alguna de las claves de servicio requeridas. |
| `CP110` | Cuando el atributo “Comprobante:TipoDeComprobante” contenga el valor “I”, que corresponde a la descripción de “Ingreso” y se registre alguna de las siguientes claves de productos relacionadas con el transporte de carga intermodal: 78101900, 78101901, 78101902, 78101903 o 78101904. En el complemento Carta Porte debe existir más de uno de los siguientes nodos: • "Mercancias:Autotransporte", • “Mercancias:TransporteMaritimo", • "Mercancias:TransporteAereo", • "Mercancias:TransporteFerroviario". | El valor del atributo "Comprobante:TipoDeComprobante", es diferente de "I", o el valor registrado en el atributo "Conceptos:Concepto:ClaveProdServ", es diferente de alguna de las claves relacionadas con el transporte intermodal o existe un solo nodo de transporte. |
| `CP111` | Cuando el atributo "Comprobante:TipoDeComprobante" contenga el valor "T", que corresponde a la descripción de "Traslado", el valor de este atributo debe ser igual a “S01” con descripción “Sin efectos fiscales.” para CFDI 4.0 y posteriores. | El valor registrado en el atributo "Receptor:UsoCFDI", es distinto de "S01" - "Sin efectos fiscales". |
| `CP112` | El nodo "CartaPorte" se debe registrar como un nodo hijo del nodo Complemento en el CFDI y solo debe existir uno. | El nodo "CartaPorte" no se registró como nodo hijo del nodo complemento del CFDI o existe más de uno. |
| `CP113` | Este complemento puede coexistir con los siguientes complementos: Timbre Fiscal Digital, Comercio Exterior, Persona Física Integrante de Coordinado, Impuestos locales, Leyendas Fiscales y aquellos complementos Concepto en los que se defina su relación con este complemento. | El complemento registrado de manera adicional, no corresponde con los complementos con los cuales puede coexistir. |
| `CP114` | Cuando el atributo “Comprobante:TipoDeComprobante” sea distinto de "I" o "T", este complemento no debe existir. | El valor registrado en el atributo "Comprobante:TipoDeComprobante" es diferente de "I" o "T". |
| `CP115` | El valor registrado en este atributo debe ser igual a "3.1". | El valor registrado en este atributo es diferente a "3.1" |
| `CP116` | Cuando el atributo “TranspInternac” contenga el valor “Sí”, este nodo debe existir, en caso contrario se debe omitir. | El nodo "CartaPorte:RegimenesAduaneros" no debe existir cuando el atributo "CartaPorte:TranspInternac" tiene un valor distinto de "SÍ" |
| `CP117` | Cuando el atributo “EntradaSalidaMerc” contenga un valor, este atributo debe existir y contener un valor del catálogo catCartaPorte:c_RegimenAduanero. | El atributo "RegimenesAduaneros:RegimenAduaneroCCP:RegimenAduanero" contiene un valor del catálogo catCartaPorte:c_RegimenAduanero y el atributo "EntradaSalidaMerc" esta vacío. |
| `CP118` | Cuando el atributo "CartaPorte:EntradaSalidaMerc" contenga el valor "Entrada", este atributo debe contener un valor del catálogo catCartaPorte:c_RegimenAduanero donde la columna ImpoExpo contenga el valor "Entrada" o "Salida,Entrada". | El valor registrado no coincide con alguno de los valores del catálogo catCartaPorte:c_RegimenAduanero para una importación. |
| `CP119` | Cuando el atributo “CartaPorte:TranspInternac” contenga el valor “Sí”, se debe capturar información en este atributo. | El valor registrado en el atributo "CartaPorte:TranspInternac" es igual a "Sí" y no se registra el atributo "CartaPorte:EntradaSalidaMerc" con información. |
| `CP120` | Si el atributo “CartaPorte:TranspInternac” contiene el valor “No”, este atributo no debe existir. | El valor registrado en el atributo “CartaPorte:TranspInternac” es igual a "No" y se registra el atributo "CartaPorte:EntradaSalidaMerc" con información. |
| `CP121` | Cuando el atributo “CartaPorte:TranspInternac” contenga el valor “Sí”, este atributo debe contener un valor del catálogo catCFDI:c_Pais, que corresponda al país de origen o destino de las mercancías que se están trasladando en los distintos medios de transporte. | El valor registrado en el atributo "CartaPorte:TranspInternac" es igual a "Sí" y el valor registrado en el atributo "CartaPorte:PaisOrigenDestino" no corresponde con alguna de las claves del catálogo catCFDI:c_Pais o no contiene valor alguno. |
| `CP122` | Si el atributo “CartaPorte:TranspInternac” contiene el valor “No”, este atributo no debe existir. | El valor registrado en el atributo “CartaPorte:TranspInternac” es igual a "No" y se registró información en el atributo "CartaPorte:PaisOrigenDestino". |
| `CP123` | Cuando en el atributo “CartaPorte:TranspInternac” se registre el valor “Sí”, este atributo debe contener una clave del catálogo catCartaPorte:c_CveTransporte, que corresponda al medio de transporte en el que se están trasladando los bienes y/o mercancías. | El valor registrado en el atributo “CartaPorte:TranspInternac” es igual a "Sí" y el valor registrado en el atributo "CartaPorte:ViaEntradaSalida" no corresponde con alguna de las claves del catálogo catCartaPorte:c_CveTransporte o no se registró valor alguno. |
| `CP124` | Si el atributo “CartaPorte:TranspInternac” contiene el valor “No”, este atributo no debe existir. | El valor registrado en el atributo “CartaPorte:TranspInternac” es igual a "No" y se registra el atributo "CartaPorte:ViaEntradaSalida" con información. |
| `CP125` | El atributo "CartaPorte:TotalDistRec" debe contener un valor siempre que existan los nodos “Mercancias:Autotransporte” o “Mercancias:TransporteFerroviario”, en caso contrario este atributo no debe existir. | No se registró valor alguno en el atributo "CartaPorte:TotalDistRec" o se registró un nodo diferente a "Autotransporte" o "TransporteFerroviario". |
| `CP126` | El valor registrado en el atributo "CartaPorte:TotalDistRec" deberá corresponder con la suma de los atributos "Ubicaciones:Ubicacion:DistanciaRecorrida", siempre que exista el atributo “Ubicaciones:Ubicacion:TipoUbicacion” con valor “Destino”. | El valor registrado no coincide con la suma de los atributos "Ubicaciones:Ubicación:DistanciaRecorrida". |
| `CP127` | Cuando se registre el el valor “Sí” en el atributo "CartaPorte:RegistroISTMO", los atributos UbicacionPoloOrigen y UbicacionPoloDestino deben existir y contener un valor. Cuando el atributo "CartaPorte:RegistroISTMO" no contenga un valor , los atributos "UbicacionPoloOrigen" y "UbicacionPoloDestino" no deben existir. | Los atributos UbicacionPoloOrigen y UbicacionPoloDestino no deben existir cuando no se registre un valor en el atributo "CartaPorte:RegistroISTMO". |
| `CP169` | Cuando el atributo "CartaPorte:EntradaSalidaMerc" contenga el valor "Salida", este atributo debe contener un valor del catálogo catCartaPorte:c_RegimenAduanero donde la columna ImpoExpo contenga el valor "Salida" o "Salida,Entrada". | El valor registrado no coincide con alguno de los valores del catálogo cat:CartaPorte:c_RegimenAduanero para una exportación. |

## Catálogos

`CatalogosCartaPorte31.xls`, hoja `c_RegimenAduanero` (columnas "Clave" e "ImpoExpo"; ninguna
clave tiene fecha de fin de vigencia):

| Clave | ImpoExpo |
|---|---|
| IMD, ITR, ITE | Entrada |
| EXD, ETR, ETE | Salida |
| DFI, RFE, RFS, TRA | Salida,Entrada |

## Notas para implementar

- `CP101` (`Version` 4.0) y `CP115` (`Version` 3.1) los revisan los XSD, que fijan el valor;
  `CP102` es `TIPO-003`; `CP105` (Total en cero) es `TOTAL-004`, porque un traslado no lleva
  descuentos ni impuestos (`TIPO-004` y `TIPO-005`).
- `CP106`: la Matriz y el estándar admiten las claves 01 a 05 de `c_ObjetoImp` (`CCP-005`); el
  nodo `Impuestos` con 02 ya lo revisan `IMP-007` e `IMP-008`.
- `CP107` con comercio exterior es también `CCE110`/`CCE-003`: se reporta una sola vez.
- `CP109` se lee como "al menos un concepto con una de las claves"; `CP110` usa la lista del
  estándar, que agrega 78101905 a la de la Matriz.
- `CP116`: la Matriz dice que el nodo "debe existir" con `TranspInternac` Sí y el estándar que
  "puede existir"; se reporta solo cuando aparece sin Sí, y `CCP-011` exige el régimen cuando hay
  `EntradaSalidaMerc` (`CP117`).
- `CP119` a `CP124` se reportan juntos como `CCP-012`.
- `CP108` (l_RFC) queda fuera de alcance.
