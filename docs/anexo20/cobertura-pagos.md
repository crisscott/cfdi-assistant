# Cobertura de la Matriz de errores del complemento de pagos 2.0

Compara cada código de la Matriz de errores del complemento para recepción de pagos 2.0 (`MatrizDeErrores_CRP_V20_RevB.xls`, ver [README](README.md)) con lo que valida este proyecto. Es el equivalente de [cobertura.md](cobertura.md) para el complemento de pagos.

La tabla se generó desde el `.xls` original (leído con `xlrd`); la descripción es el texto del SAT sin cambios. Al agregar reglas, actualiza los estados en el mismo PR.

El contenido del complemento se valida contra `Pagos20.xsd` desde la spec 010 (`XSD-003`). Las reglas del comprobante de pago (`CRP201xx`) quedaron en la spec 010 (`PAGO-001` a `PAGO-007`); varias ya las cubrían las reglas por tipo de comprobante (`TIPO-*`) y `MONEDA-003`.

Los montos, monedas, cuentas y la cadena de pago del nodo `Pago` y de sus documentos relacionados quedaron en la spec 011 (`PAGO-008` a `PAGO-023`). `CRP20217` se revisa cuando todos los documentos relacionados están en la moneda del pago. Con monedas distintas (`CRP20275` a `CRP20277`) no hay regla: el estándar y la guía de llenado solo publican la fórmula de los límites como imagen, sin texto que se pueda citar.

Los impuestos de los documentos relacionados (`ImpuestosDR`), los del pago (`ImpuestosP`) y los totales (`Totales`) quedaron en la spec 012 (`PAGO-024` a `PAGO-038`). `BaseP` e `ImporteP` se comparan con la suma de los documentos relacionados divididos entre su `EquivalenciaDR`, aceptando que cada término se haya truncado o redondeado a los decimales registrados. `CRP20249` y `CRP20255` (BaseDR mayor que cero) ya los rechaza `Pagos20.xsd`.

## Resumen

| Estado | Códigos | Qué significa |
|---|---|---|
| Cubierto | 87 | Una regla del proyecto lo revisa (código del proyecto entre paréntesis) |
| XSD | 9 | Lo revisa el esquema `Pagos20.xsd` (`XSD-003`) o el del CFDI 4.0 (`XSD-001`) |
| Candidato | 0 | Se puede validar sin red; candidato para las siguientes specs |
| Fuera de alcance | 3 | Necesita servicios o listas del SAT (RFC inscritos, límites publicados, claves de confirmación) |
| No aplica | 4 | Error no clasificado, o sin texto oficial suficiente para implementarlo |

Total: 103 códigos.

## Tabla completa

| Código SAT | Elemento | Atributo | Descripción del SAT | Estado |
|---|---|---|---|---|
| `CRP20101` | Comprobante | TipoDeComprobante | El valor del campo TipoDeComprobante debe ser "P" | Cubierto: PAGO-001 |
| `CRP20102` | Comprobante | Exportacion | El valor del campo Exportacion debe ser "01" | Cubierto: PAGO-003 |
| `CRP20103` | Comprobante | SubTotal | El valor del campo SubTotal debe ser cero "0". | Cubierto: TIPO-003 |
| `CRP20104` | Comprobante | Moneda | El valor del campo Moneda debe ser "XXX". | Cubierto: PAGO-003 |
| `CRP20105` | Comprobante | FormaPago | El campo FormaPago no se debe registrar en el CFDI. | Cubierto: TIPO-001 |
| `CRP20106` | Comprobante | MetodoPago | El campo MetodoPago no se debe registrar en el CFDI. | Cubierto: TIPO-002 |
| `CRP20107` | Comprobante | CondicionesDePago | El campo CondicionesDePago no se debe registrar en el CFDI. | Cubierto: PAGO-004 |
| `CRP20108` | Comprobante | Descuento | El campo Descuento no se debe registrar en el CFDI. | Cubierto: PAGO-004 |
| `CRP20109` | Comprobante | TipoCambio | El campo TipoCambio no se debe registrar en el CFDI. | Cubierto: MONEDA-003 y PAGO-004 |
| `CRP20110` | Comprobante | Total | El valor del campo Total debe ser cero "0". | Cubierto: PAGO-003 |
| `CRP20111` | cfdi:Conceptos/Concepto |  | Solo debe existir un Concepto en el CFDI. | Cubierto: PAGO-005 |
| `CRP20112` | cfdi:Conceptos/Concepto |  | Si no existe el nodo AcuentaTerceros, no se deben registrar apartados dentro de Conceptos | Cubierto: PAGO-007 |
| `CRP20113` | cfdi:Conceptos/Concepto | ClaveProdServ | El valor del campo ClaveProdServ debe ser "84111506". | Cubierto: PAGO-006 |
| `CRP20114` | cfdi:Conceptos/Concepto | NoIdentificacion | El campo NoIdentificacion no se debe registrar en el CFDI. | Cubierto: PAGO-004 |
| `CRP20115` | cfdi:Conceptos/Concepto | Cantidad | El valor del campo Cantidad debe ser "1". | Cubierto: PAGO-006 |
| `CRP20116` | cfdi:Conceptos/Concepto | ClaveUnidad | El valor del campo ClaveUnidad debe ser "ACT". | Cubierto: PAGO-006 |
| `CRP20117` | cfdi:Conceptos/Concepto | Unidad | El campo Unidad no se debe registrar en el CFDI. | Cubierto: PAGO-004 |
| `CRP20118` | cfdi:Conceptos/Concepto | Descripcion | El valor del campo Descripcion debe ser "Pago". | Cubierto: PAGO-006 |
| `CRP20119` | cfdi:Conceptos/Concepto | ValorUnitario | El valor del campo ValorUnitario debe ser cero "0". | Cubierto: PAGO-006 |
| `CRP20120` | cfdi:Conceptos/Concepto | Importe | El valor del campo Importe debe ser cero "0". | Cubierto: PAGO-006 |
| `CRP20121` | cfdi:Conceptos/Concepto | Descuento | El campo Descuento no se debe registrar en el CFDI. | Cubierto: TIPO-004 |
| `CRP20122` | cfdi:Conceptos/Concepto | ObjetoImp | El valor del campo ObjetoImp debe ser "01". | Cubierto: PAGO-006 |
| `CRP20123` | cfdi:Conceptos/Concepto:Impuestos |  | No se debe registrar el apartado de Impuestos en el CFDI. | Cubierto: PAGO-007 |
| `CRP20201` | Pagos | TotalRetencionesIVA | El valor del campo TotalRetencionesIVA no es igual al redondeo de la suma del resultado de multiplicar cada uno de los importes de los atributos ImporteP de los impuestos retenidos registrados en el elemento RetencionP donde el atributo ImpuestoP contenga el valor IVA por el valor registrado en el atributo TipoCambioP de cada nodo Pago. | Cubierto: PAGO-037 y PAGO-038 |
| `CRP20202` | Pagos | TotalRetencionesISR | El valor del campo TotalRetencionesISR no es igual al redondeo de la suma del resultado de multiplicar cada uno de los importes de los atributos ImporteP de los impuestos retenidos registrados en el elemento RetencionP donde el atributo ImpuestoP contenga el valor ISR por el valor registrado en el atributo TipoCambioP de cada nodo Pago. | Cubierto: PAGO-037 y PAGO-038 |
| `CRP20203` | Pagos | TotalRetencionesIEPS | El valor del campo TotalRetencionesIEPS no es igual al redondeo de la suma del resultado de multiplicar cada uno de los importes de los atributos ImporteP de los impuestos retenidos registrados en el elemento RetencionP donde el atributo ImpuestoP contenga el valor IEPS por el valor registrado en el atributo TipoCambioP de cada nodo Pago. | Cubierto: PAGO-037 y PAGO-038 |
| `CRP20204` | Pagos | TotalTrasladosBaseIVA16 | El valor del campo TotalTrasladosBaseIVA16 no es igual al redondeo de la suma del resultado de multiplicar cada uno de los importes de los atributos BaseP de los impuestos trasladados registrados en el elemento TrasladoP donde los atributos contengan en ImpuestoP el valor IVA, en TipoFactorP el valor Tasa y en TasaOCuotaP el valor 0.160000, por el valor registrado en el atributo TipoCambioP de cada nodo Pago. | Cubierto: PAGO-037 y PAGO-038 |
| `CRP20205` | Pagos | TotalTrasladosImpuestoIVA16 | El valor del campo TotalTrasladosImpuestoIVA16 no es igual al redondeo de la suma del resultado de multiplicar cada uno de los importes de los atributos ImporteP de los impuestos trasladados registrados en el elemento TrasladoP donde los atributos contengan en ImpuestoP el valor IVA, en TipoFactorP el valor Tasa y en TasaOCuotaP el valor 0.160000, por el valor registrado en el atributo TipoCambioP de cada nodo Pago. | Cubierto: PAGO-037 y PAGO-038 |
| `CRP20206` | Pagos | TotalTrasladosBaseIVA8 | El valor del campo TotalTrasladosBaseIVA8 no es igual al redondeo de la suma del resultado de multiplicar cada uno de los importes de los atributos BaseP de los impuestos trasladados registrados en el elemento TrasladoP donde los atributos contengan en ImpuestoP el valor IVA, en TipoFactorP el valor Tasa y en TasaOCuotaP el valor 0.080000, por el valor registrado en el atributo TipoCambioP de cada nodo Pago. | Cubierto: PAGO-037 y PAGO-038 |
| `CRP20207` | Pagos | TotalTrasladosImpuestoIVA8 | El valor del campo TotalTrasladosImpuestoIVA8 no es igual al redondeo de la suma del resultado de multiplicar cada uno de los importes de los atributos ImporteP de los impuestos trasladados registrados en el elemento TrasladoP donde los atributos contengan en ImpuestoP el valor IVA, en TipoFactorP el valor Tasa y TasaOCuotaP el valor 0.080000, por el valor registrado en el atributo TipoCambioP de cada nodo Pago. | Cubierto: PAGO-037 y PAGO-038 |
| `CRP20208` | Pagos | TotalTrasladosBaseIVA0 | El valor del campo TotalTrasladosBaseIVA0 no es igual al redondeo de la suma del resultado de multiplicar cada uno de los importes de los atributos BaseP de los impuestos trasladados registrados en el elemento TrasladoP donde los atributos contengan en ImpuestoP el valor IVA, en TipoFactorP el valor Tasa y en TasaOCuotaP el valor 0.000000, por el valor registrado en el atributo TipoCambioP de cada nodo Pago. | Cubierto: PAGO-037 y PAGO-038 |
| `CRP20209` | Pagos | TotalTrasladosImpuestoIVA0 | El valor del campo TotalTrasladosImpuestoIVA0 no es igual al redondeo de la suma del resultado de multiplicar cada uno de los importes de los atributos ImporteP de los impuestos trasladados registrados en el elemento TrasladoP donde los atributos contengan en ImpuestoP el valor IVA, en TipoFactorP el valor Tasa y en TasaOCuotaP el valor 0.000000, por el valor registrado en el atributo TipoCambioP de cada nodo Pago. | Cubierto: PAGO-037 y PAGO-038 |
| `CRP20210` | Pagos | TotalTrasladosBaseExento | El valor del campo TotalTrasladosBaseExento no es igual al redondeo de la suma del resultado de multiplicar cada uno de los importes de los atributos BaseP de los impuestos trasladados registrados en el elemento TrasladoP donde los atributos contengan en ImpuestoP el valor IVA y en TipoFactorP el valor Exento, por el valor registrado en el atributo TipoCambioP de cada nodo Pago. | Cubierto: PAGO-037 y PAGO-038 |
| `CRP20211` | Pagos | MontoTotalPagos | El valor del campo MontoTotalPagos no es igual al redondeo de la suma del resultado de multiplicar cada uno de los atributos Monto por el valor registrado en el atributo TipoCambioP de cada nodo Pago. | Cubierto: PAGO-018 |
| `CRP20212` | Pagos/pago10:Pago | FormaDePagoP | El valor del campo FormaDePagoP debe ser distinto de "99". | Cubierto: PAGO-008 |
| `CRP20213` | Pagos/pago10:Pago | MonedaP | El campo MonedaP debe ser distinto de "XXX" | Cubierto: PAGO-009 |
| `CRP20214` | Pagos/pago10:Pago | MonedaP | El campo TipoCambioP se debe registrar. | Cubierto: PAGO-011 |
| `CRP20215` | Pagos/pago10:Pago | MonedaP | El campo TipoCambioP debe contener el valor "1". | Cubierto: PAGO-010 |
| `CRP20216` | Pagos/pago10:Pago | TipoCambioP | Cuando el valor del campo TipoCambioP se encuentre fuera de los límites establecidos, debe existir el campo Confirmacion | Fuera de alcance: límites del tipo de cambio publicados por el SAT |
| `CRP20217` | Pagos/pago10:Pago | Monto | La suma de los valores registrados en el campo ImpPagado de los apartados DoctoRelacionado no es menor o igual que el valor del campo Monto. | Cubierto: PAGO-017 |
| `CRP20218` | Pagos/pago10:Pago | Monto | El valor del campo Monto no es mayor que cero "0". | Cubierto: PAGO-012 |
| `CRP20219` | Pagos/pago10:Pago | Monto | El valor del campo Monto debe tener hasta la cantidad de decimales que soporte la moneda registrada en el campo MonedaP. | Cubierto: PAGO-013 |
| `CRP20220` | Pagos/pago10:Pago | Monto | Cuando el valor del campo Monto se encuentre fuera de los límites establecidos, debe existir el campo Confirmacion | Fuera de alcance: límite del monto publicado por el SAT |
| `CRP20221` | Pagos/pago10:Pago | RfcEmisorCtaOrd | El campo RfcEmisorCtaOrd no se debe registrar. | Cubierto: PAGO-019 |
| `CRP20222` | Pagos/pago10:Pago | RfcEmisorCtaOrd | El RFC del campo RfcEmisorCtaOrd no se encuentra en la lista de RFC. | Fuera de alcance: lista de RFC inscritos |
| `CRP20223` | Pagos/pago10:Pago | NomBancoOrdExt | El campo NomBancoOrdExt se debe registrar. | Cubierto: PAGO-020 |
| `CRP20224` | Pagos/pago10:Pago | CtaOrdenante | El campo CtaOrdenante no se debe registrar. | Cubierto: PAGO-019 |
| `CRP20225` | Pagos/pago10:Pago | CtaOrdenante | El campo CtaOrdenante no cumple con el patrón requerido. | Cubierto: PAGO-021 |
| `CRP20226` | Pagos/pago10:Pago | CtaBeneficiario | El campo CtaBeneficiario no cumple con el patrón requerido. | Cubierto: PAGO-021 |
| `CRP20227` | Pagos/pago10:Pago | RfcEmisorCtaBen | El campo RfcEmisorCtaBen no se debe registrar. | Cubierto: PAGO-019 |
| `CRP20228` | Pagos/pago10:Pago | CtaBeneficiario | El campo CtaBeneficiario no se debe registrar. | Cubierto: PAGO-019 |
| `CRP20229` | Pagos/pago10:Pago | TipoCadPago | El campo TipoCadPago no se debe registrar. | Cubierto: PAGO-019 |
| `CRP20230` | Pagos/pago10:Pago | CertPago | El campo CertPago se debe registrar. | Cubierto: PAGO-022 |
| `CRP20231` | Pagos/pago10:Pago | CertPago | El campo CertPago no se debe registrar. | Cubierto: PAGO-023 |
| `CRP20232` | Pagos/pago10:Pago | CadPago | El campo CadPago se debe registrar. | Cubierto: PAGO-022 |
| `CRP20233` | Pagos/pago10:Pago | CadPago | El campo CadPago no se debe registrar. | Cubierto: PAGO-023 |
| `CRP20234` | Pagos/pago10:Pago | SelloPago | El campo SelloPago se debe registrar. | Cubierto: PAGO-022 |
| `CRP20235` | Pagos/pago10:Pago | SelloPago | El campo SelloPago no se debe registrar. | Cubierto: PAGO-023 |
| `CRP20236` | Pagos/pago10:Pago/pago10:DoctoRelacionado | MonedaDR | El valor del campo MonedaDR debe ser distinto de "XXX" | Cubierto: PAGO-009 |
| `CRP20237` | Pagos/pago10:Pago/pago10:DoctoRelacionado | EquivalenciaDR | El campo EquivalenciaDR se debe registrar. | Cubierto: PAGO-015 |
| `CRP20238` | Pagos/pago10:Pago/pago10:DoctoRelacionado | EquivalenciaDR | El campo EquivalenciaDR debe contener el valor "1". | Cubierto: PAGO-016 |
| `CRP20239` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ImpSaldoAnt | El campo ImpSaldoAnt debe mayor a cero. | Cubierto: PAGO-012 |
| `CRP20240` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ImpSaldoAnt | El valor del campo ImpSaldoAnt debe tener hasta la cantidad de decimales que soporte la moneda registrada en el campo MonedaDR. | Cubierto: PAGO-013 |
| `CRP20241` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ImpPagado | El campo ImpPagado debe mayor a cero. | Cubierto: PAGO-012 |
| `CRP20242` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ImpPagado | El valor del campo ImpPagado debe tener hasta la cantidad de decimales que soporte la moneda registrada en el campo MonedaDR. | Cubierto: PAGO-013 |
| `CRP20243` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ImpSaldoInsoluto | El valor del campo ImpSaldoInsoluto debe tener hasta la cantidad de decimales que soporte la moneda registrada en el campo MonedaDR. | Cubierto: PAGO-013 |
| `CRP20244` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ImpSaldoInsoluto | El campo ImpSaldoInsoluto debe ser mayor o igual a cero y calcularse con la suma de los campos ImpSaldoAnt menos el ImpPagado. | Cubierto: PAGO-014 |
| `CRP20245` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ObjetoImpDR | El campo ObjetoImpDR, debe tener un valor del catálogo c_ObjetoImp. | XSD |
| `CRP20246` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ObjetoImpDR | El nodo hijo ImpuestosDR del nodo DoctoRelacionado debe existir. | Cubierto: PAGO-024 |
| `CRP20247` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ObjetoImpDR | El nodo hijo de ImpuestosDR del nodo DoctoRelacionado, no debe existir. | Cubierto: PAGO-025 |
| `CRP20248` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR |  | En caso de utilizar el nodo Impuestos en un documento relacionado, se deben incluir impuestos de traslados y/o retenciones. | Cubierto: PAGO-026 |
| `CRP20249` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:RetencionesDR/RetencionDR | BaseDR | El valor del campo BaseDR que corresponde a Retención debe ser mayor que cero. | XSD |
| `CRP20250` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:RetencionesDR/RetencionDR | ImpuestoDR | El valor del campo ImpuestoDR que corresponde a Retención no contiene un valor del catálogo c_Impuesto. | XSD |
| `CRP20251` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:RetencionesDR/RetencionDR | TipoFactorDR | El valor del campo TipoFactorDR que corresponde a Retención no contiene un valor del catálogo c_TipoFactor. | XSD |
| `CRP20252` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:RetencionesDR/RetencionDR | TipoFactorDR | El valor registrado en el campo TipoFactorDR que corresponde a Retención debe ser distinto de Exento. | Cubierto: PAGO-029 |
| `CRP20253` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:RetencionesDR/RetencionDR | TasaOCuotaDR | El valor del campo TasaOCuotaDR que corresponde a Retención, no contiene un valor del catálogo c_TasaOcuota o se encuentra fuera de rango. | Cubierto: PAGO-032 |
| `CRP20254` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:RetencionesDR/RetencionDR | ImporteDR | El valor del campo ImporteDR que corresponde a Retención no se encuentra entre el limite inferior y superior permitido. | Cubierto: PAGO-033 |
| `CRP20255` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:TrasladosDR/TrasladoDR | BaseDR | El valor del campo BaseDR que corresponde a Traslado debe ser mayor que cero | XSD |
| `CRP20256` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:TrasladosDR/TrasladoDR | ImpuestoDR | El valor del campo ImpuestoDR que corresponde a Traslado no contiene un valor del catálogo c_Impuesto. | XSD |
| `CRP20257` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:TrasladosDR/TrasladoDR | TipoFactorDR | El valor del campo TipoFactorDR que corresponde a Traslado no contiene un valor del catálogo c_TipoFactor. | XSD |
| `CRP20258` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:TrasladosDR/TrasladoDR | TipoFactorDR | Si el valor registrado en el campo TipoFactorDR es Exento no se deben registrar los campos TasaOCuotaDR ni ImporteDR. | Cubierto: PAGO-030 |
| `CRP20259` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:TrasladosDR/TrasladoDR | TipoFactorDR | Si el valor registrado en el campo TipoFactorDR que corresponde a Traslado es Tasa o Cuota, se deben registrar los campos TasaOCuotaDR e ImporteDR. | Cubierto: PAGO-031 |
| `CRP20260` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:TrasladosDR/TrasladoDR | TasaOCuotaDR | El valor del campo TasaOCuotaDR que corresponde a Traslado no contiene un valor del catálogo c_TasaOcuota o se encuentra fuera de rango. | Cubierto: PAGO-032 |
| `CRP20261` | Pagos/pago10:Pago/pago10:DoctoRelacionado/ImpuestosDR:TrasladosDR/TrasladoDR | ImporteDR | El valor del campo ImporteDR o que corresponde a Traslado no se encuentra entre el limite inferior y superior permitido. | Cubierto: PAGO-033 |
| `CRP20262` | Pagos/pago10:Pago/pago10:ImpuestosP:RetencionesP/RetencionP | ImpuestoP | El campo ImpuestoP no contiene un valor del catálogo c_Impuesto. | XSD |
| `CRP20263` | Pagos/pago10:Pago/pago10:ImpuestosP:RetencionesP/RetencionP | ImpuestoP | Debe haber sólo un registro por cada tipo de impuesto retenido. | Cubierto: PAGO-034 |
| `CRP20264` | Pagos/pago10:Pago/pago10:ImpuestosP:RetencionesP/RetencionP | ImporteP | Debe existir al menos uno de los campos TotalRetencionesIVA, TotalRetencionesISR, TotalRetencionesIEPS. | Cubierto: PAGO-036 |
| `CRP20265` | Pagos/pago10:Pago/pago10:ImpuestosP:RetencionesP/RetencionP | ImporteP | El campo ImporteP que corresponde a Retención, no es igual a la suma de los importes de los impuestos retenidos registrados en el documento relacionado donde el impuesto sea igual al campo ImpuestoP de este elemento. | Cubierto: PAGO-035 |
| `CRP20266` | Pagos/pago10:Pago/pago10:ImpuestosP:TrasladosP/TrasladoP | TrasladoP | Deben existir los campos BaseP, ImpuestoP y TipoFactorP | Cubierto: PAGO-030 |
| `CRP20267` | Pagos/pago10:Pago/pago10:ImpuestosP:TrasladosP/TrasladoP | BaseP | Debe existir al menos uno de los campos TotalTrasladosBaseIVA16 y/o TotalTrasladosBaseIVA8 y/o TotalTrasladosBaseIVA0 y/o TotalTrasladosBaseIVAExento. | Cubierto: PAGO-036 |
| `CRP20268` | Pagos/pago10:Pago/pago10:ImpuestosP:TrasladosP/TrasladoP | BaseP | El campo BaseP que corresponde a Traslado, no es igual a la suma de los importes de las bases registrados en los documentos relacionados donde el impuesto del documento relacionado sea igual al campo ImpuestoP de este elemento y la TasaOCuotaDR del documento relacionado sea igual al campo TasaOCuotaP de este elemento. | Cubierto: PAGO-035 |
| `CRP20269` | Pagos/pago10:Pago/pago10:ImpuestosP:TrasladosP/TrasladoP | BaseP | El importe del campo BaseP que corresponde a Traslado, no es igual a la suma de los importes de las bases registrados en los documentos relacionados. | Cubierto: PAGO-035 |
| `CRP20270` | Pagos/pago10:Pago/pago10:ImpuestosP:TrasladosP/TrasladoP | ImpuestoP | El campo ImpuestoP que corresponde a Traslado no contiene un valor del catálogo c_Impuesto. | XSD |
| `CRP20271` | Pagos/pago10:Pago/pago10:ImpuestosP:TrasladosP/TrasladoP | ImpuestoP | Debe haber sólo un registro con la misma combinación de impuesto, factor y tasa por cada traslado. | Cubierto: PAGO-034 |
| `CRP20272` | Pagos/pago10:Pago/pago10:ImpuestosP:TrasladosP/TrasladoP | TasaOCuotaP | El valor seleccionado debe corresponder a un valor del catálogo Tasa O Cuota donde la columna impuesto corresponda con el campo ImpuestoP y la columna factor corresponda con el campo TipoFactorP. | Cubierto: PAGO-032 |
| `CRP20273` | Pagos/pago10:Pago/pago10:ImpuestosP:TrasladosP/TrasladoP | ImporteP | Deben existir al menos uno de los campos TotalTrasladosImpuestoIVA16, TotalTrasladosImpuestoIVA8, TotalTrasladosImpuestoIVA0 cuando existan conceptos con un TipoFactor distinto a Exento. | Cubierto: PAGO-036 |
| `CRP20274` | Pagos/pago10:Pago/pago10:ImpuestosP:TrasladosP/TrasladoP | ImporteP | El campo ImporteP que corresponde a Traslado, no es igual a la suma de los importes de los impuestos registrados en el documento relacionado donde el impuesto del documento relacionado sea igual al campo ImpuestoP de este elemento y la TasaOCuotaP del documento relacionado sea igual al campo TasaOCuotaP de este elemento. | Cubierto: PAGO-035 |
| `CRP20275` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ImpPagado | El valor del campo ImpPagado del nodo DoctoRelacionado no se encuentra entre el limite inferior y superior permitido. | No aplica: la fórmula de los límites entre monedas solo se publica como imagen |
| `CRP20276` | Pagos/pago10:Pago | Monto | El valor del campo Monto no se encuentra entre el límite inferior y superior permitido. | No aplica: la fórmula de los límites entre monedas solo se publica como imagen |
| `CRP20277` | Pagos/pago10:Pago/pago10:DoctoRelacionado | EquivalenciaDR | El valor de EquivalenciaDR para la fórmula del cálculo del margen de variación debe ser “1.0000000000”. | No aplica: la fórmula de los límites entre monedas solo se publica como imagen |
| `CRP20278` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ObjetoImpDR | Cuando se registre el valor "06" o "08" en el campo ObjetoImpDR, el valor del campo ImpuestoDR de los nodos hijo RetencionDR y/o TrasladoDR del nodo DoctoRelacionado debe ser distinto de los valores "002" (IVA) y/o "003" (IEPS). | Cubierto: PAGO-027 |
| `CRP20279` | Pagos/pago10:Pago/pago10:DoctoRelacionado | ObjetoImpDR | Cuando se registre el valor “07" en el campo ObjetoImpDR, el valor del campo ImpuestoDR de los nodos hijo RetencionDR y/o TrasladoDR del nodo DoctoRelacionado debe ser distinto del valor "002" (IVA); debe existir al menos un nodo hijo TrasladoDR con el valor "003" (IEPS). | Cubierto: PAGO-027 y PAGO-028 |
| `CRP20999` | Error no clasificado | No clasificado | Error no clasificado. | No aplica |
