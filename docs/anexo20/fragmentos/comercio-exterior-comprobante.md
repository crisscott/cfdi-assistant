# Fragmento: Comprobante con complemento de comercio exterior 2.0

Respalda: spec 016 (`CCE-001` a `CCE-011`).

## Estándar del complemento de comercio exterior 2.0

`EstandarComercioExterior_v20.pdf`, sección 4 "Validaciones adicionales a realizar por el
Proveedor", págs. 35 a 37:

> Las siguientes validaciones aplican en comprobante base CFDI
> Elemento:cfdi:Comprobante
> Atributos
> TipoDeComprobante
> Validar Este atributo puede tener los valores "I", "E" o "T".
>
> Si el valor es "T", se debe registrar el atributo MotivoTraslado y, si el
> MotivoTraslado tiene la clave "05", se debe registrar el nodo Propietario, en otro
> caso, el atributo MotivoTraslado y el nodo Propietario no deben existir.
> Exportacion
> Validar El complemento de Comercio Exterior debe existir cuando el atributo
> “CFDI:Comprobante:Exportacion” contenga el valor “02”.
>
> Cuando el valor del campo sea “04” puede o no existir.
>
> Cuando contenga el valor “03” se debe omitir.
> […]
> Elemento:cfdi:Comprobante
> Nodo:InformacionGlobal
> Validar Este elemento no debe existir.
>
> Elemento:cfdi:Comprobante
> Nodo:Receptor
> Rfc
> Validar Si el atributo TipoDeComprobante tiene el valor "T", entonces este atributo debe
> ser igual al valor del atributo Emisor:Rfc ; en otro caso, si el atributo
> TipoDeComprobante tiene el valor "I" este atributo puede tener un RFC
> registrado en la lista de RFC inscritos no cancelados del SAT (l_RFC) o el
> valor"XEXX010101000".
>
> Elemento:Comprobante
> Nodo:Conceptos
> Nodo:Concepto
> Nodo ObjetoImp
> Validar Si este atributo contiene el valor “02” debe tener al menos un elemento
> “cfdi:Concepto:Impuestos”.
>
> Si el atributo TipoDeComprobante tiene el valor “T” este atributo debe tener el
> valor “01”.
>
> Elemento: Comprobante
> Nodo: Conceptos
> Nodo: Concepto
> Nodo: ACuentaTerceros
> Validar Este nodo no debe existir.
> Elemento: Comprobante
> Nodo: Conceptos
> Nodo: Concepto
> Nodo: CuentaPredial
> Validar Este nodo no debe existir.
>
> Las siguientes validaciones aplican para el complemento.
> Elemento:cce20:ComercioExterior
> Validar El nodo ComercioExterior se debe registrar como un nodo hijo del nodo
> Complemento en el CFDI.
>
> En el CFDI solo debe existir un nodo de ComercioExterior.
>
> Este complemento puede coexistir con los siguientes complementos:
> Timbre Fiscal Digital, otros derechos e impuestos, leyendas fiscales, CFDI
> registro fiscal y Carta Porte.
>
> Si el atributo TipoDeComprobante es distinto de "I", "E" o "T", este complemento
> no debe existir.
> Elemento:cce20:ComercioExterior
> Atributos
>
> MotivoTraslado
> Validar Si este atributo tiene el valor "01", debe existir el atributo
> cfdi:Relacionados:TipoRelacion y debe contener el UUID de la factura donde
> previamente se realizó la enajenación.
>
> Si este atributo tiene el valor "05", debe existir al menos un nodo Propietario, en
> otro caso, no deben existir nodos Propietario.
>
> NumCertificadoOrigen
> Validar Si el valor registrado en el campo CertificadoOrigen es 1 este campo deberá
> registrarse, en caso contrario no deberá existir.
> NumExportadorConfiable
> Validar Si la clave de país del receptor o del destinatario no corresponde a un país del
> catálogo catCFDI:c_Pais donde la columna Agrupación tenga el valor Unión
> Europea, este atributo no debe existir.
> Incoterm
> Validar Si el atributo “cfdi:Comprobante:Exportacion ” contiene la clave “02” este campo
> deberá contener un valor del catálogo catComExt:c_INCOTERM.
>
> Cuando el valor registrado sea la clave “04”, este campo se puede omitir.

## Matriz de errores del complemento de comercio exterior 2.0

`Matriz_de_Errores_CCE_v2.0.xls`, hoja "Validaciones Com Ext V2.0" (columnas "CASO DE
VALIDACIÓN" y "ERROR"):

| Código | Caso de validación | Error |
|---|---|---|
| `CCE101` | El atributo cfdi:Comprobante:TipoDeComprobante puede tener los valores "I", "E" o "T". | El atributo cfdi:Comprobante:TipoDeComprobante no cumple con alguno de los valores permitidos para este complemento. |
| `CCE102` | El nodo Propietario se debe registrar si el valor de cfdi:Comprobante:TipoDeComprobante es "T" y MotivoTraslado tiene la clave "05". | El nodo Propietario se debe registrar cuando el atributo cfdi:Comprobante:TipoDeComprobante tiene el valor "T" y MotivoTraslado tiene la clave "05". |
| `CCE103` | El nodo Propietario no se debe registrar si el valor de cfdi:Comprobante:TipoDeComprobante es distinto de "T" y MotivoTraslado tiene una clave distinta de "05". | El nodo Propietario no se debe registrar cuando el atributo cfdi:Comprobante:TipoDeComprobante tiene un valor distinto de "T" y MotivoTraslado tiene una clave distinta de "05". |
| `CCE104` | El atributo cfdi:Comprobante:Exportacion contiene el valor "02" de acuerdo al catCFDI:c_Exportacion, por lo que debe existir el complemento de Comercio Exterior. | La clave registrada en el atributo Exportacion contiene el valor "02" y no existe el complemento de Comercio Exterior. |
| `CCE105` | El atributo cfdi:Comprobante:Exportacion" contiene el valor "03" de acuerdo al catCFDI:c_Exportacion, se debe omitir el complemento de Comercio Exterior. | La clave registrada en el atributo Exportacion contiene el valor "03", el complemento de Comercio Exterior no debe existir. |
| `CCE106` | El nodo "InformacionGlobal" no debe existir. | Se registro información en el nodo InformacionGlobal y no debe existir registro. |
| `CCE108` | El atributo cfdi:Comprobante:Receptor:Rfc debe tener un valor igual al registrado en el atributo cfdi:Comprobante:Emisor:Rfc, cuando el TipoDeComprobante sea "T". | El atributo cfdi:Comprobante:Receptor:Rfc tiene un valor diferente al registrado en el atributo cfdi:Comprobante:Emisor:Rfc o se encuentra vacío. |
| `CCE110` | El atributo "ObjetoImp" debe contener el valor "01" cuando el campo TipoDeComprobante tenga el valor "T". | El campo TipoDeComprobante tiene el valor "T" y la clave registrada en el campo "ObjetoImp" es diferente de 01. |
| `CCE111` | El nodo "ACuentaTerceros" no debe existir. | Se registró información en el nodo "ACuentaTerceros" y no debe existir. |
| `CCE112` | El nodo "CuentaPredial" no debe existir. | Se registró información en el nodo "CuentaPredial" y no debe existir. |
| `CCE113` | El nodo cce20:ComercioExterior solo debe registrarse una vez. | El nodo cce20:ComercioExterior no puede registrarse más de una vez. |
| `CCE114` | El nodo cce20:ComercioExterior se debe registrar como un nodo hijo del nodo Complemento en el CFDI. | El nodo cce20:ComercioExterior debe registrarse como un nodo hijo del nodo Complemento en el CFDI. |
| `CCE115` | El nodo cce20:ComercioExterior solo puede coexistir con los complementos Timbre Fiscal Digital, otros derechos e impuestos, leyendas fiscales, CFDI registro fiscal y Carta Porte. | El nodo cce20:ComercioExterior solo puede coexistir con los complementos Timbre Fiscal Digital, otros derechos e impuestos, leyendas fiscales, CFDI registro fiscal y Carta Porte. |
| `CCE116` | El atributo ComercioExterior:MotivoTraslado contiene el valor "01", debe existir el atributo cfdi:Relacionados:TipoRelacion y debe contener el UUID de la factura donde previamente se realizó la enajenación. | Se registró la clave "01" en el atributo cce20:ComercioExterior:MotivoTraslado y no existe el atributo cfdi:Relacionados:TipoRelacion o el UUID de la factura de la enajenación no se registró o no cumple con la estructura. |
| `CCE117` | El atributo cce20:ComercioExterior:MotivoTraslado contiene el valor "05" y debe contener al menos un nodo "Propietario", en caso contrario no deben existir nodos "Propietario". | Se registró la clave "05" en el atributo cce20:ComercioExterior:MotivoTraslado y no existe al menos un nodo "Propietario". |
| `CCE118` | Si el valor registrado en el campo CertificadoOrigen es 1 este campo deberá registrarse, en caso contrario no deberá existir. | El valor de cce20:ComercioExterior:CertificadoOrigen es "0" y se registró el atributo cce20:ComercioExterior:NumCertificadoOrigen |
| `CCE119` | El atributo cce20:ComercioExterior:NumeroExportadorConfiable no debe registrarse si la clave de país del receptor o del destinatario no corresponde a un país del catálogo catCFDI:c_Pais donde la columna Agrupación tenga el valor Unión Europea. | Se registró el atributo cce20:ComercioExterior:NumeroExportadorConfiable y la clave de país del receptor o del destinatario no corresponde a un país del catálogo catCFDI:c_Pais donde la columna Agrupación tenga el valor Unión Europea. |
| `CCE120` | Si el atributo “cfdi:Comprobante:Exportacion” contiene la clave “02” este campo deberá contener un valor del catálogo catComExt:c_INCOTERM. Cuando el valor registrado sea la clave “04”, este campo se puede omitir. | El atributo “cfdi:Comprobante:Exportacion” contiene el valor "02" y este atributo debe contener un valor. |

## Catálogo c_Pais

`catCFDI_V_4_20261204.xls`, hoja `c_Pais`, columna "Agrupaciones": tienen el valor
"Unión Europea" las claves DEU, AUT, BEL, BGR, CYP, HRV, DNK, SVK, SVN, ESP, EST, FIN, FRA, GRC,
HUN, IRL, ITA, LVA, LTU, LUX, MLT, NLD, POL, PRT, GBR, CZE, ROU y SWE.

## Notas para implementar

- `CCE104` y `CCE105` ya los revisan `EXT-007` y `EXT-008`, y `CCE109` lo revisa `IMP-007`.
- La clave de país del receptor (`CCE119`) se toma de `cfdi:Receptor/@ResidenciaFiscal` y de
  `cce20:Receptor/cce20:Domicilio/@Pais`; la de los destinatarios, de su domicilio.
- "Otros derechos e impuestos" es el complemento `implocal`; Carta Porte cuenta en sus versiones
  2.0, 3.0 y 3.1, las que incluye el XSLT de la cadena original.
- `CCE116` se lee como: con `MotivoTraslado` 01 debe existir `cfdi:CfdiRelacionados`; su
  `TipoRelacion` y el formato del UUID ya los exige el XSD del CFDI.
- Un `cce20:ComercioExterior` dentro de la Addenda no es el complemento y no se revisa.
