# Cobertura de la Matriz de errores del SAT

Compara cada código de la Matriz de errores del CFDI 4.0 del SAT (`MatrizDeErrores_CFDI_v40_20260325.xls`, ver [README](README.md)) con lo que valida este proyecto. Sirve para que no se escape ninguna regla al planear una versión.

La tabla se generó desde el `.xls` original (leído con `xlrd`); la descripción es el texto del SAT sin cambios. Al actualizar la matriz o agregar reglas, actualiza los estados en el mismo PR.

## Resumen (v0.4)

| Estado | Códigos | Qué significa |
|---|---|---|
| Cubierto | 78 | Una regla del proyecto lo revisa (código del proyecto entre paréntesis) |
| XSD | 28 | Lo revisa el esquema (`XSD-001`): catálogos de `catCFDI.xsd`, patrones y atributos requeridos |
| Parcial | 1 | Una regla lo cubre solo en parte |
| Candidato | 0 | Se puede validar sin red; candidato para versiones futuras |
| Fuera de alcance | 20 | Necesita servicios o listas del SAT (RFC inscritos, LCO, claves de confirmación) |
| No aplica | 2 | Error no clasificado, o sin datos en el catálogo vigente |

Los impuestos por concepto (`ObjetoImp`, `TipoFactor` y `TasaOCuota`) quedaron cubiertos en la spec 003 (`IMP-007` a `IMP-017`) y los del comprobante (unicidad, totales requeridos y decimales) en la spec 004 (`IMP-018` a `IMP-021` y `TOTAL-005`). Las reglas por tipo de comprobante y el `TipoCambio` quedaron en la spec 005 (`TIPO-001` a `TIPO-005` y `MONEDA-001` a `MONEDA-004`). Los descuentos y el `ValorUnitario` mayor que cero, en la spec 006 (`TOTAL-006` a `TOTAL-010`).

El receptor extranjero y `Exportacion` contra el complemento de comercio exterior quedaron en la spec 007 (`EXT-001` a `EXT-008`). La retención de ISR de `CFDI140224` y `CFDI140225` depende de la marca de retención de la lista de RFC del SAT, así que pasó a "Fuera de alcance".

Los terceros, el `Importe` de las partes y los pedimentos quedaron en la spec 008 (`TERC-001`, `TERC-002`, `TOTAL-011` y `ADUANA-001` a `ADUANA-005`).

Las reglas por `ClaveProdServ` quedaron en la spec 009 (`PROD-001` y `PROD-002`). `CFDI40163` no tiene regla porque la columna "Complemento que debe incluir" de `c_ClaveProdServ` (2026-12-04) está vacía en todas las claves; si el SAT la llena, vuelve a ser candidato.

Ya no quedan candidatos: lo que falta necesita servicios o listas del SAT, o revisar el contenido de complementos que esta versión no valida (`XSD-002`).

## Tabla completa

| Código SAT | Nodo | Atributo | Descripción del SAT | Estado |
|---|---|---|---|---|
| `CFDI40101` | Comprobante | Fecha | El campo Fecha no cumple con el patrón requerido. | XSD (catálogo o patrón) |
| `CFDI40102` | Comprobante | Sello | El resultado de la digestión debe ser igual al resultado de la desencripción del sello. | Cubierto: SELLO-003 |
| `CFDI40103` | Comprobante | FormaPago | Si existe el tipo de comprobante T, N o P el campo FormaPago no debe existir. | Cubierto: TIPO-001 |
| `CFDI40104` | Comprobante | FormaPago | El campo FormaPago no contiene un valor del catálogo c_FormaPago. | XSD (catálogo o patrón) |
| `CFDI40105` | Comprobante | FormaPago | El campo FormaPago no contiene el valor "99". | Cubierto: CAT-001 |
| `CFDI40106` | Comprobante | Certificado | EL certificado no cumple con alguno de los valores permitidos. | Cubierto: SELLO-001, SELLO-002 |
| `CFDI40107` | Comprobante | SubTotal | El valor de este campo SubTotal excede la cantidad de decimales que soporta la moneda. | Cubierto: TOTAL-005 |
| `CFDI40108` | Comprobante | SubTotal | El TipoDeComprobante es I,E o N, el importe registrado en el campo no es igual al redondeo de la suma de los importes de los conceptos registrados. | Cubierto: TOTAL-001 |
| `CFDI40109` | Comprobante | SubTotal | El TipoDeComprobante es T o P y el importe no es igual a 0, o cero con decimales. | Cubierto: TIPO-003 |
| `CFDI40110` | Comprobante | Descuento | El valor registrado en el campo Descuento no es menor o igual que el campo Subtotal. | Cubierto: TOTAL-006 |
| `CFDI40111` | Comprobante | Descuento | El TipoDeComprobante no es I,E o N, y un concepto incluye el campo descuento. | Cubierto: TIPO-004 |
| `CFDI40112` | Comprobante | Descuento | El valor del campo Descuento excede la cantidad de decimales que soporta la moneda. | Cubierto: TOTAL-005 |
| `CFDI40113` | Comprobante | Moneda | El campo Moneda no contiene un valor del catálogo c_Moneda. | XSD (catálogo o patrón) |
| `CFDI40114` | Comprobante | TipoCambio | El campo TipoCambio no tiene el valor "1" y la moneda indicada es MXN. | Cubierto: MONEDA-001 |
| `CFDI40115` | Comprobante | TipoCambio | El campo TipoCambio se debe registrar cuando el campo Moneda tiene un valor distinto de MXN y XXX. | Cubierto: MONEDA-002 |
| `CFDI40116` | Comprobante | TipoCambio | El campo TipoCambio no se debe registrar cuando el campo Moneda tiene el valor XXX. | Cubierto: MONEDA-003 |
| `CFDI40117` | Comprobante | TipoCambio | El campo TipoCambio no cumple con el patrón requerido. | Cubierto: MONEDA-004 |
| `CFDI40118` | Comprobante | TipoCambio | Cuando el valor del campo TipoCambio se encuentre fuera de los límites establecidos, debe existir el campo Confirmacion. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40119` | Comprobante | Total | El campo Total no corresponde con la suma del subtotal, menos los descuentos aplicables, más las contribuciones recibidas (impuestos trasladados - federales o locales, derechos, productos, aprovechamientos, aportaciones de seguridad social, contribuciones de mejoras) menos los impuestos retenidos y/o locales. | Cubierto: TOTAL-004 |
| `CFDI40120` | Comprobante | Total | Cuando el valor del campo Total se encuentre fuera de los límites establecidos, debe existir el campo Confirmacion. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40121` | Comprobante | TipoDeComprobante | El campo TipoDeComprobante, no contiene un valor del catálogo c_TipoDeComprobante. | XSD (catálogo o patrón) |
| `CFDI40122` | Comprobante | Exportacion | El campo Exportacion contiene el valor "02", el CFDI debe contener el complemento para Comercio Exterior. | Cubierto: EXT-007 |
| `CFDI40123` | Comprobante | Exportacion | El campo Exportacion no contiene un valor del catálogo c_Exportacion. | XSD (catálogo o patrón) |
| `CFDI40124` | Comprobante | MetodoPago | El campo MetodoPago, no contiene un valor del catálogo c_MetodoPago. | XSD (catálogo o patrón) |
| `CFDI40125` | Comprobante | MetodoPago | Se debe omitir el campo MetodoPago cuando el TipoDeComprobante es T o P. | Cubierto: TIPO-002 |
| `CFDI40126` | Comprobante | LugarExpedicion | El campo LugarExpedicion, no contiene un valor del catálogo c_CodigoPostal. | XSD (catálogo o patrón) |
| `CFDI40127` | Comprobante | Confirmacion | El campo Confirmacion no debe existir cuando los campos TipoCambio y/o Total están dentro del rango permitido. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40128` | Comprobante | Confirmacion | Número de confirmación inválido. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40129` | Comprobante | Confirmacion | Número de confirmación utilizado previamente. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40130` | InformacionGlobal |  | Cuando el tipo de comprobante sea Ingreso y el campo Rfc del nodo receptor corresponda al valor "XAXX010101000" y el campo Nombre del nodo Receptor contenga la descripción “PUBLICO EN GENERAL”, el nodo Información Global debe existir. | Cubierto: GLOBAL-001 |
| `CFDI40131` | InformacionGlobal | Periodicidad | El campo Periodicidad, no contiene un valor del catálogo c_Periodicidad. | XSD (catálogo o patrón) |
| `CFDI40132` | InformacionGlobal | Periodicidad | El campo RegimenFiscal, no contiene el valor 621 | Cubierto: GLOBAL-004 |
| `CFDI40133` | InformacionGlobal | Meses | El campo Meses, no contiene un valor del catálogo c_Meses. | XSD (catálogo o patrón) |
| `CFDI40134` | InformacionGlobal | Meses | El campo Meses, no contiene alguno de los valores “01”, “02”, “03”, “04”, “05”, “06”, “07”, “08”, “09”, “10”, “11” o "12". | Cubierto: GLOBAL-002 |
| `CFDI40135` | InformacionGlobal | Meses | El campo Meses, no contiene alguno de los valores “13”, “14”, “15”, “16”, “17” o “18”. | Cubierto: GLOBAL-002 |
| `CFDI40136` | InformacionGlobal | Año | El valor registrado en el campo Año, no es igual al año en curso o no contiene un valor de hasta 5 ejercicios anteriores. | Cubierto: GLOBAL-003 |
| `CFDI40137` | CfdiRelacionados | TipoRelacion | El campo TipoRelacion, no contiene un valor del catálogo c_TipoRelacion. | XSD (catálogo o patrón) |
| `CFDI40138` | Emisor | Nombre | El campo Nombre del emisor, debe encontrarse en la lista de RFC inscritos no cancelados en el SAT. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40139` | Emisor | Nombre | El campo Nombre del emisor, debe pertenecer al nombre asociado al RFC registrado en el campo Rfc del Emisor. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40140` | Emisor | RegimenFiscal | El campo RegimenFiscal, no contiene un valor del catálogo c_RegimenFiscal. | XSD (catálogo o patrón) |
| `CFDI40141` | Emisor | RegimenFiscal | La clave del campo RegimenFiscal debe corresponder con el tipo de persona (fisica o moral). | Cubierto: CAT-003 |
| `CFDI40142` | Emisor | FacAtrAdquirente | El campo FacAtrAdquirente, no contiene un número de operación valido. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40143` | Receptor | Rfc | Este RFC del receptor no existe en la lista de RFC inscritos no cancelados del SAT. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40144` | Receptor | Nombre | El campo Nombre del receptor, debe encontrarse en la lista de RFC inscritos no cancelados en el SAT. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40145` | Receptor | Nombre | El campo Nombre del receptor, debe pertenecer al nombre asociado al RFC registrado en el campo Rfc del Receptor. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40146` | Receptor | Nombre | El campo RFC del receptor debe contener el valor "XAXX010101000". | Cubierto: GLOBAL-005 |
| `CFDI40147` | Receptor | DomicilioFiscalReceptor | El campo DomicilioFiscalReceptor del receptor, debe encontrarse en la lista de RFC inscritos no cancelados en el SAT. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40148` | Receptor | DomicilioFiscalReceptor | El campo DomicilioFiscalReceptor del receptor, debe pertenecer al nombre asociado al RFC registrado en el campo Rfc del Receptor. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40149` | Receptor | DomicilioFiscalReceptor | El campo DomicilioFiscalReceptor, no es igual al valor del campo LugarExpedicion. | Cubierto: CAT-005 |
| `CFDI40150` | Receptor | ResidenciaFiscal | El campo ResidenciaFiscal, no contiene un valor del catálogo c_Pais. | XSD (catálogo o patrón) |
| `CFDI40151` | Receptor | ResidenciaFiscal | El RFC del receptor es de un RFC registrado en el SAT o un RFC genérico nacional y existe el campo ResidenciaFiscal. | Cubierto: EXT-001 |
| `CFDI40152` | Receptor | ResidenciaFiscal | El valor del campo ResidenciaFiscal no puede ser MEX. | Cubierto: EXT-002 |
| `CFDI40153` | Receptor | ResidenciaFiscal | Se debe registrar un valor de acuerdo al catálogo c_Pais en en el campo ResidenciaFiscal, cuando en el en el campo NumRegIdTrib se registre información. | Cubierto: EXT-003 |
| `CFDI40154` | Receptor | NumRegIdTrib | El valor del campo es un RFC inscrito no cancelado en el SAT o un RFC genérico nacional, y se registró el campo NumRegIdTrib. | Cubierto: EXT-004 |
| `CFDI40155` | Receptor | NumRegIdTrib | Para registrar el campo NumRegIdTrib, el CFDI debe contener el complemento de comercio exterior y el RFC del receptor debe ser un RFC genérico extranjero. | Cubierto: EXT-005 |
| `CFDI40156` | Receptor | NumRegIdTrib | El campo NumRegIdTrib no cumple con el patrón correspondiente. | Cubierto: EXT-006 |
| `CFDI40157` | Receptor | RegimenFiscalReceptor | El campo RegimenFiscalR, no contiene un valor del catálogo c_RegimenFiscal. | XSD (catálogo o patrón) |
| `CFDI40158` | Receptor | RegimenFiscalReceptor | La clave del campo RegimenFiscalR debe corresponder con el tipo de persona (física o moral). | Cubierto: CAT-003 |
| `CFDI40159` | Receptor | RegimenFiscalReceptor | La clave del campo RegimenFiscalR no corresponde de acuerdo al RFC del receptor. | Parcial: CAT-005 (solo RFC genérico) |
| `CFDI40160` | Receptor | UsoCFDI | El campo UsoCFDI, no contiene un valor del catálogo c_UsoCFDI. | XSD (catálogo o patrón) |
| `CFDI40161` | Receptor | UsoCFDI | La clave del campo UsoCFDI debe corresponder con el tipo de persona (física o moral) y el régimen correspondiente conforme al catálogo c_UsoCFDI. | Cubierto: CAT-002, CAT-004 |
| `CFDI40162` | Conceptos/Concepto | ClaveProdServ | El campo ClaveProdServ, no contiene un valor del catálogo c_ClaveProdServ. | XSD (catálogo o patrón) |
| `CFDI40163` | Conceptos/Concepto | ClaveProdServ | No existe el complemento requerido para el valor de ClaveProdServ. | No aplica: el catálogo c_ClaveProdServ no exige complementos |
| `CFDI40164` | Conceptos/Concepto | ClaveProdServ | No está declarado el impuesto relacionado con el valor de ClaveProdServ. | Cubierto: PROD-001 |
| `CFDI40165` | Conceptos/Concepto | ClaveUnidad | El campo ClaveUnidad no contiene un valor del catálogo c_ClaveUnidad. | XSD (catálogo o patrón) |
| `CFDI40166` | Conceptos/Concepto | ValorUnitario | El valor valor del campo ValorUnitario debe ser mayor que cero (0) cuando el tipo de comprobante es Ingreso, Egreso o Nomina. | Cubierto: TOTAL-009 |
| `CFDI40167` | Conceptos/Concepto | Importe | El valor del campo Importe no se encuentra entre el limite inferior y superior permitido. | Cubierto: TOTAL-002 |
| `CFDI40168` | Conceptos/Concepto | Descuento | El valor del campo Descuento no contiene la misma cantidad de decimales registrados en el campo Importe del concepto. | Cubierto: TOTAL-007 |
| `CFDI40169` | Conceptos/Concepto | Descuento | El valor del campo Descuento es mayor que el campo Importe. | Cubierto: TOTAL-008 |
| `CFDI40170` | Conceptos/Concepto | ObjetoImp | El campo ObjetoImp, no contiene un valor del catálogo c_ObjetoImp. | XSD (catálogo o patrón) |
| `CFDI40171` | Conceptos/Concepto | ObjetoImp | El nodo concepto, no contiene el nodo hijo Impuestos. | Cubierto: IMP-007 |
| `CFDI40172` | Conceptos/Concepto | ObjetoImp | El nodo hijo Impuestos del nodo Concepto, no debe existir. | Cubierto: IMP-008 |
| `CFDI40173` | Conceptos/Concepto:Impuestos | Impuestos | En caso de utilizar el nodo Impuestos en un concepto, se deben incluir impuestos de traslado y/o retenciones. | Cubierto: IMP-009 |
| `CFDI40174` | Conceptos/Concepto:Impuestos:Traslados/Traslado | Base | El valor del campo Base que corresponde a Traslado debe ser mayor que cero. | XSD (catálogo o patrón) |
| `CFDI40175` | Conceptos/Concepto:Impuestos:Traslados/Traslado | Impuesto | El valor del campo Impuesto que corresponde a Traslado no contiene un valor del catálogo c_Impuesto. | XSD (catálogo o patrón) |
| `CFDI40176` | Conceptos/Concepto:Impuestos:Traslados/Traslado | TipoFactor | El valor del campo TipoFactor que corresponde a Traslado no contiene un valor del catálogo c_TipoFactor. | XSD (catálogo o patrón) |
| `CFDI40177` | Conceptos/Concepto:Impuestos:Traslados/Traslado | TipoFactor | Si el valor registrado en el campo TipoFactor que corresponde a Traslado es Exento no se deben registrar los campos TasaOCuota ni Importe. | Cubierto: IMP-012 |
| `CFDI40178` | Conceptos/Concepto:Impuestos:Traslados/Traslado | TipoFactor | Si el valor registrado en el campo TipoFactor que corresponde a Traslado es Tasa o Cuota, se deben registrar los campos TasaOCuota e Importe. | Cubierto: IMP-013 |
| `CFDI40179` | Conceptos/Concepto:Impuestos:Traslados/Traslado | TasaOCuota | El valor del campo TasaOCuota que corresponde a Traslado no contiene un valor del catálogo c_TasaOcuota o se encuentra fuera de rango. | Cubierto: IMP-015 |
| `CFDI40180` | Conceptos/Concepto:Impuestos:Traslados/Traslado | Importe | El valor del campo Importe o que corresponde a Traslado no se encuentra entre el limite inferior y superior permitido. | Cubierto: IMP-005 |
| `CFDI40181` | Conceptos/Concepto:Impuestos:Retenciones/Retencion | Base | El valor del campo Base que corresponde a Retención debe ser mayor que cero. | XSD (catálogo o patrón) |
| `CFDI40182` | Conceptos/Concepto:Impuestos:Retenciones/Retencion | Impuesto | El valor del campo Impuesto que corresponde a Retención no contiene un valor del catálogo c_Impuesto. | XSD (catálogo o patrón) |
| `CFDI40183` | Conceptos/Concepto:Impuestos:Retenciones/Retencion | TipoFactor | El valor del campo TipoFactor que corresponde a Retención no contiene un valor del catálogo c_TipoFactor. | XSD (catálogo o patrón) |
| `CFDI40184` | Conceptos/Concepto:Impuestos:Retenciones/Retencion | TipoFactor | Si el valor registrado en el campo TipoFactor que corresponde a Retención debe ser distinto de Exento. | Cubierto: IMP-014 |
| `CFDI40185` | Conceptos/Concepto:Impuestos:Retenciones/Retencion | TasaOCuota | El valor del campo TasaOCuota que corresponde a Retención, no contiene un valor del catálogo c_TasaOcuota o se encuentra fuera de rango. | Cubierto: IMP-016 |
| `CFDI40186` | Conceptos/Concepto:Impuestos:Retenciones/Retencion | Importe | El valor del campo Importe que corresponde a Retención no se encuentra entre el limite inferior y superior permitido. | Cubierto: IMP-006 |
| `CFDI40187` | Conceptos/Concepto:ACuentaTerceros | RfcACuentaTerceros | El valor registrado en el campo RfcACuentaTerceros, no se encuentra en la lista l_LCO. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40188` | Conceptos/Concepto:ACuentaTerceros | RfcACuentaTerceros | El valor del campo RfcACuentaTerceros, debe ser diferente de los valores de los campos Rfc del Emisor y Receptor. | Cubierto: TERC-001 |
| `CFDI40189` | Conceptos/Concepto:ACuentaTerceros | NombreACuentaTerceros | El valor registrado debe encontrarse en la lista de RFC inscritos no cancelados en el SAT, en otro caso debe contener la descripción “EXPEDICIÓN DE CFDI POR RESIDENTES EN MÉXICO QUE PRESTAN SERVICIOS DE INTERMEDIACIÓN ENTRE TERCEROS A OFERENTES DE BIENES Y SERVICIOS RESIDENTES EN EL EXTRANJERO”. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40190` | Conceptos/Concepto:ACuentaTerceros | NombreACuentaTerceros | El campo NombreACuentaTerceros, debe pertenecer al nombre asociado al RFC registrado en el campo Rfc del tercero. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40191` | Conceptos/Concepto:ACuentaTerceros | RegimenFiscalACuentaTerceros | El campo RegimenFiscalACuentaTerceros, no contiene un valor del catálogo c_RegimenFiscal. | XSD (catálogo o patrón) |
| `CFDI40192` | Conceptos/Concepto:ACuentaTerceros | DomicilioFiscalACuentaTerceros | El valor registrado en el atributo DomicilioFiscalACuentaTerceros, debe encontrarse en la lista de RFC inscritos no cancelados en el SAT. | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40193` | Conceptos/Concepto:ACuentaTerceros | DomicilioFiscalACuentaTerceros | El valor registrado en el atributo DomicilioFiscalACuentaTerceros, debe pertenecer al nombre asociado al RFC registrado en el campo Rfc del tercero, o debe ser igual al valor del atributo "LugarExpedicion". | Fuera de alcance: requiere servicios o listas del SAT |
| `CFDI40194` | Conceptos/Concepto:InformacionAduanera | NumeroPedimento | El número de pedimento es inválido. | Cubierto: ADUANA-001 a ADUANA-004 |
| `CFDI40195` | Conceptos/Concepto:InformacionAduanera | NumeroPedimento | El NumeroPedimento no debe existir si se incluye el complemento de comercio exterior. | Cubierto: ADUANA-005 |
| `CFDI40196` | Conceptos/Concepto:Parte | ClaveProdServ | El campo ClaveProdServ, no contiene un valor del catálogo c_ClaveProdServ. | XSD (catálogo o patrón) |
| `CFDI40197` | Conceptos/Concepto:Parte | ValorUnitario | El valor del campo ValorUnitario debe ser mayor que cero (0). | Cubierto: TOTAL-010 |
| `CFDI40198` | Conceptos/Concepto:Parte | Importe | El valor del campo Importe no se encuentra entre el limite inferior y superior permitido. | Cubierto: TOTAL-011 |
| `CFDI40199` | Conceptos/Concepto:Parte:InformacionAduanera | NumeroPedimento | El número de pedimento es inválido. | Cubierto: ADUANA-001 a ADUANA-004 |
| `CFDI40200` | Conceptos/Concepto:Parte:InformacionAduanera | NumeroPedimento | El NumeroPedimento no debe existir si se incluye el complemento de comercio exterior. | Cubierto: ADUANA-005 |
| `CFDI40201` | Impuestos | Impuestos | Cuando el TipoDeComprobante sea T o P, el elemento Impuestos no debe existir. | Cubierto: TIPO-005 |
| `CFDI40202` | Impuestos | TotalImpuestosRetenidos | El valor del campo TotalImpuestosRetenidos debe tener hasta la cantidad de decimales que soporte la moneda. | Cubierto: TOTAL-005 |
| `CFDI40203` | Impuestos | TotalImpuestosRetenidos | El valor del campo TotalImpuestosRetenidos debe ser igual a la suma de los importes registrados en el elemento hijo Retencion. | Cubierto: IMP-004 |
| `CFDI40204` | Impuestos | TotalImpuestosTrasladados | El valor del campo TotalImpuestosTrasladados debe tener hasta la cantidad de decimales que soporte la moneda. | Cubierto: TOTAL-005 |
| `CFDI40205` | Impuestos | TotalImpuestosTrasladados | El valor del campo TotalImpuestosTrasladados no es igual a la suma de los importes registrados en el elemento hijo Traslado. | Cubierto: IMP-003 |
| `CFDI40206` | Impuestos:Retenciones | Retenciones | Debe existir el campo TotalImpuestosRetenidos. | Cubierto: IMP-018 |
| `CFDI40207` | Impuestos:Retenciones/Retencion | Impuesto | El campo Impuesto no contiene un valor del catálogo c_Impuesto. | XSD (catálogo o patrón) |
| `CFDI40208` | Impuestos:Retenciones/Retencion | Impuesto | Debe haber sólo un registro por cada tipo de impuesto retenido. | Cubierto: IMP-020 |
| `CFDI40209` | Impuestos:Retenciones/Retencion | Importe | Debe existir el campo TotalImpuestosRetenidos. | Cubierto: IMP-018 |
| `CFDI40210` | Impuestos:Retenciones/Retencion | Importe | El valor del campo Importe correspondiente a Retención debe tener hasta la cantidad de decimales que soporte la moneda. | Cubierto: TOTAL-005 |
| `CFDI40211` | Impuestos:Retenciones/Retencion | Importe | El campo Importe correspondiente a Retención no es igual al redondeo de la suma de los importes de los impuestos retenidos registrados en los conceptos donde el impuesto sea igual al campo impuesto de este elemento. | Cubierto: IMP-002 |
| `CFDI40212` | Impuestos:Traslados | Traslados | Debe existir el campo TotalImpuestosTrasladados. | Cubierto: IMP-019 |
| `CFDI40213` | Impuestos:Traslados/Traslado | Traslado | Deben exitir los campos Base, Impuesto y TipoFactor | XSD (catálogo o patrón) |
| `CFDI40214` | Impuestos:Traslados/Traslado | Base | El valor del campo Importe correspondiente a Traslado debe tener hasta la cantidad de decimales que soporte la moneda. | Cubierto: TOTAL-005 |
| `CFDI40215` | Impuestos:Traslados/Traslado | Base | El campo Importe correspondiente a Traslado no es igual al redondeo de la suma de los importes de las bases trasladados registrados en los conceptos donde el impuesto del concepto sea igual al campo impuesto de este elemento y la TasaOCuota del concepto sea igual al campo TasaOCuota de este elemento. | Cubierto: IMP-001 |
| `CFDI40216` | Impuestos:Traslados/Traslado | Base | El importe del campo Base correspondiente a Traslado no es igual al redondeo de la suma de los importes de las bases trasladados registrados en los conceptos. | Cubierto: IMP-001 |
| `CFDI40217` | Impuestos:Traslados/Traslado | Impuesto | El campo Impuesto no contiene un valor del catálogo c_Impuesto. | XSD (catálogo o patrón) |
| `CFDI40218` | Impuestos:Traslados/Traslado | Impuesto | Debe haber sólo un registro con la misma combinación de impuesto, factor y tasa por cada traslado. | Cubierto: IMP-021 |
| `CFDI40219` | Impuestos:Traslados/Traslado | TasaOCuota | El valor seleccionado debe corresponder a un valor del catalogo donde la columna impuesto corresponda con el campo impuesto y la columna factor corresponda con el campo TipoFactor. | Cubierto: IMP-017 |
| `CFDI40220` | Impuestos:Traslados/Traslado | Importe | El valor del campo Importe correspondiente a Traslado debe tener hasta la cantidad de decimales que soporte la moneda. | Cubierto: TOTAL-005 |
| `CFDI40221` | Impuestos:Traslados/Traslado | Importe | El campo Importe correspondiente a Traslado no es igual al redondeo de la suma de los importes de los impuestos trasladados registrados en los conceptos donde el impuesto del concepto sea igual al campo impuesto de este elemento y la TasaOCuota del concepto sea igual al campo TasaOCuota de este elemento. | Cubierto: IMP-001 |
| `CFDI40222` | Comprobante | Exportacion | El complemento de Comercio Exterior no debe existir cuando el campo Exportacion contenga un valor igual a "01" o “03” del catálogo de CFDI c_Exportacion. | Cubierto: EXT-008 |
| `CFDI140223` | Conceptos/Concepto:ACuentaTerceros | RegimenFiscalACuentaTerceros | El valor registrado en el atributo RegimenFiscalACuentaTerceros es distinto a “616”. | Cubierto: TERC-002 |
| `CFDI140224` | Conceptos/Concepto:Impuestos:Retenciones/Retencion | Impuesto | El valor 001 (ISR) en el atributo "Impuesto" del nodo hijo “Retencion” del elemento “Retenciones” a nivel Concepto no debe existir. | Fuera de alcance: marca de retención de la lista de RFC |
| `CFDI140225` | Conceptos/Concepto:Impuestos:Retenciones/Retencion | Impuesto | Debe existir el valor 001 (ISR) y en el atributo “TasaOCuota” se debe registrar el valor 0.0125 en el atributo “Impuesto” del nodo hijo “Retencion” del elemento “Retenciones” a nivel Concepto. | Fuera de alcance: marca de retención de la lista de RFC |
| `CFDI140226` | Conceptos/Concepto | ObjetoImp | Cuando en el campo ObjetoImp se registre el valor "06" o "08", los valores "002" (IVA) y/o "003" (IEPS) en el campo "Impuesto" de los nodo hijos “Retencion” y/o "Traslado" del elemento “Retenciones” y/o "Traslados" a nivel Concepto no deben existir. | Cubierto: IMP-010 |
| `CFDI140227` | Conceptos/Concepto | ObjetoImp | Cuando en el campo ObjetoImp se registre el valor "07", el valor "002" (IVA) en el campo "Impuesto" de los nodos hijo “Retencion” y/o "Traslado" del elemento “Retenciones” y/o "Traslados" a nivel Concepto no debe existir; debe existir el valor "003" (IEPS) en el campo “Impuesto” del nodo hijo "Traslado" del elemento "Traslados" a nivel Concepto. | Cubierto: IMP-011 |
| `CFDI140228` | Conceptos/Concepto | ClaveProdServ | Cuando el TipoDeComprobante es "I" o "E" y el campo ClaveProdServ contiene cualquiera de las claves “15101505”, “15101514” o “15101515”, el CFDI debe contener el "Complemento Concepto para la facturación de Hidrocarburos y Petrolíferos". | Cubierto: PROD-002 |
| `CFDI40999` | Error no clasificado | No clasificado | Error no clasificado. | No aplica |
