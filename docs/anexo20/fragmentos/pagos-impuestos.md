# Fragmento: Impuestos y totales del complemento de pagos 2.0

Respalda: spec 012 (`PAGO-024` a `PAGO-038`).

## Estándar del complemento para recepción de pagos 2.0 (revisión B)

`Complemento_de_Pagos20_RevB.pdf`, sección 4 "Validaciones adicionales a realizar por el Proveedor".

Págs. 53 a 57, nodo `Totales` (el mismo texto para los 10 totales; aquí, `TotalRetencionesIVA` y
`TotalTrasladosBaseIVA16`):

> TotalRetencionesIVA
> Validar Debe ser igual al redondeo de la suma del resultado de multiplicar cada uno de los
> importes de los atributos ImporteP de los impuestos retenidos registrados en el elemento
> RetencionP donde el atributo ImpuestoP contenga el valor IVA por el valor registrado en el
> atributo TipoCambioP de cada nodo Pago. […]
> Resultado se expresa en MXN […]
> En caso contrario no se debe registrar este atributo.
> TotalTrasladosBaseIVA16
> Validar Debe ser igual al redondeo de la suma del resultado de multiplicar cada uno de los
> importes de los atributos BaseP de los impuestos trasladados registrados en el elemento
> TrasladoP donde los atributos contengan en ImpuestoP el valor IVA, en TipoFactorP el valor Tasa
> y en TasaOCuotaP el valor 0.160000, por el valor registrado en el atributo TipoCambioP de cada
> nodo Pago.

Págs. 61 a 63, nodo `DoctoRelacionado`:

> ObjetoImpDR
> Validar El valor de este atributo debe contener una clave del catálogo c_ObjetoImp.
> Si el valor registrado en este atributo es “02” el nodo hijo ImpuestosDR del nodo
> DoctoRelacionado debe existir en caso contrario no debe existir dicho nodo.
> Nodo:ImpuestosDR
> Validar Debe existir al menos un elemento hijo con una retención o traslado.
> […]
> TipoFactorDR
> Validar Debe ser distinto de exento.
> TasaOCuotaDR
> Validar Si el valor registrado es fijo debe corresponder a un valor del catálogo c_TasaOCuota,
> coincidir con el tipo de impuesto registrado en el atributo ImpuestoDR y el factor debe
> corresponder con el atributo TipoFactorDR.
> En caso contrario, si el valor registrado es variable debe corresponder al rango entre el valor
> mínimo y valor máximo señalado en el catálogo.
> ImporteDR
> Validar Calcular el límite inferior como: (BaseDR - 10-NumDecimalesBaseDR/2)*(TasaOCuotaDR) y
> este resultado truncado con la cantidad de decimales que tenga registrado este atributo.
> Calcular el límite superior como: (BaseDR + 10-NumDecimalesBaseDR/2 - 10-12) *(TasaOCuotaDR) y
> este resultado redondearlo hacia arriba con la cantidad de decimales que tenga registrado este
> atributo.
> […]
> TipoFactorDR (traslados)
> Validar Si el valor registrado es exento no se deben registrar los atributos TasaOCuotaDR ni
> ImporteDR.
> Si el valor registrado es TasaOCuota, se deben registrar los atributos TasaOCuotaDR e ImporteDR.

Págs. 63 a 66, nodo `ImpuestosP`:

> ImpuestoP
> Validar Debe haber sólo un registro por cada tipo de impuesto retenido.
> ImporteP
> Validar Debe existir al menos uno de los atributos TotalRetencionesIVA, TotalRetencionesISR,
> TotalRetencionesIEPS.
> Debe ser igual a la suma de los importes de los impuestos retenidos registrados en los
> documentos relacionados donde el impuesto sea igual al atributo ImpuestoP de este elemento. […]
> Calcular la suma como: (ImporteDR/EquivalenciaDR)+ (ImporteDR/EquivalenciaDR)+N…
> […]
> Nodo:TrasladoP
> Validar En el caso de que sólo existan documentos relacionados con TipoFactorDR Exento, en este
> nodo solo deben existir los atributos BaseP, ImpuestoP y TipoFactorP.
> […]
> BaseP
> Validar Cuando en el atributo ImpuestoP del nodo TrasladoP se registre la clave 002 - IVA debe
> existir al menos uno de los atributos TotalTrasladadosBaseIVA16, TotalTrasladadosBaseIVA8,
> TotalTrasladadosBaseIVA0, TotalTrasladosBaseIVAExento.
> El valor de este atributo debe ser igual a la suma de los importes de los atributos BaseDR
> registrados en los documentos relacionados donde el impuesto del documento relacionado sea
> igual al atributo ImpuestoP de este elemento y la TasaOCuotaDR del documento relacionado sea
> igual al atributo TasaOCuotaP de este elemento. […]
> Calcular la suma como: (BaseDR/EquivalenciaDR) + (BaseDR/EquivalenciaDR) + N…
> ImpuestoP
> Validar Debe haber sólo un registro con la misma combinación de impuesto, factor y tasa por
> cada traslado.
> TasaOCuotaP
> Validar El valor seleccionado debe corresponder a un valor del catálogo c_TasaOCuota donde la
> columna impuesto corresponda con el atributo ImpuestoP y la columna factor corresponda con el
> atributo TipoFactorP.

## Matriz de errores del complemento de pagos 2.0 (revisión B)

| Código | Validación (columna de la Matriz) |
|---|---|
| `CRP20201` a `CRP20210` | Debe ser igual al redondeo de la suma del resultado de multiplicar cada uno de los importes […] por el valor registrado en el atributo TipoCambioP de cada nodo Pago. |
| `CRP20246` | Si el valor del atributo ObjetoImpDR es “02” el nodo hijo ImpuestosDR del nodo DoctoRelacionado debe existir. |
| `CRP20247` | Si este atributo contiene el valor "01", "03","04" o "05", el nodo hijo ImpuestosDR del nodo DoctoRelacionado, no debe existir. |
| `CRP20248` | En caso de utilizar el nodo Impuestos en un DoctoRelacionado, se deben incluir impuestos de traslados y/o retenciones. |
| `CRP20252` | El valor registrado debe ser distinto de Exento. |
| `CRP20253`, `20260` | Si el valor registrado es fijo debe corresponder a un valor del catálogo c_TasaOCuota, coincidir con el tipo de impuesto registrado en el atributo ImpuestoDR y el factor debe corresponder con el atributo TipoFactorDR. |
| `CRP20254`, `20261` | El valor de este atributo debe ser mayor o igual que el límite inferior y menor o igual que el límite superior. |
| `CRP20258` | Si el valor registrado es Exento no se deben registrar los atributos TasaOCuotaDR ni ImporteDR. |
| `CRP20259` | Si el valor registrado es Tasa o Cuota, se deben registrar los atributos TasaOCuotaDR e ImporteDR. |
| `CRP20263` | Debe haber sólo un registro por cada tipo de impuesto retenido. |
| `CRP20264` | Deben existir al menos uno de los atributos TotalRetencionesIVA, TotalRetencionesISR, TotalRetencionesIEPS. |
| `CRP20265` | Debe ser igual a la suma de los importes de los impuestos retenidos registrados en los documentos relacionados donde el impuesto sea igual al atributo ImpuestoP de este elemento. |
| `CRP20266` | En el caso de que sólo existan conceptos con TipoFactorDR Exento, en este nodo solo deben existir los atributos BaseP, ImpuestoP y TipoFactorP. |
| `CRP20267` | Cuando en el atributo ImpuestoP del nodo TrasladoP se registre la clave 002 - IVA debe existir al menos uno de los atributos TotalTrasladosBaseIVA16, TotalTrasladosBaseIVA8, TotalTrasladosBaseIVA0, TotalTrasladosBaseIVAExento. |
| `CRP20268` | El valor de este atributo debe ser igual a la suma de los importes de los atributos BaseDR registrados en los documentos relacionados donde el impuesto del documento relacionado sea igual al atributo ImpuestoP de este elemento y la TasaOCuotaDR del documento relacionado sea igual al atributo TasaOCuotaP de este elemento. |
| `CRP20269` | En caso de que solo existan documentos relacionados con TipoFactorDR Exento, la suma de este atributo debe ser igual a la suma de los importes de los atributos BaseDR registrados en los documentos relacionados. |
| `CRP20271` | Debe haber sólo un registro con la misma combinación de impuesto, factor y tasa por cada traslado. |
| `CRP20272` | El valor seleccionado debe corresponder a un valor del catálogo c_TasaOCuota donde la columna impuesto corresponda con el atributo ImpuestoP y la columna factor corresponda con el atributo TipoFactorP. |
| `CRP20273` | Cuando en el atributo ImpuestoP del nodo TrasladoP se registre la clave 002 - IVA deben existir al menos uno de los atributos TotalTrasladosImpuestoIVA16, TotalTrasladosImpuestoIVA8, TotalTrasladosImpuestoIVA0 cuando existan conceptos con un TipoFactor distinto a Exento. |
| `CRP20274` | El valor de este atributo debe ser igual a la suma de los importes de los atributos ImporteDR registrados en el documento relacionado donde el impuesto del documento relacionado sea igual al atributo ImpuestoP de este elemento y la TasaOCuotaDR del documento relacionado sea igual al atributo TasaOCuotaP de este elemento. |
| `CRP20278` | Si este atributo contiene el valor "06" o "08", en el nodo hijo ImpuestosDR del nodo DoctoRelacionado no deben existir los nodos hijo RetencionDR y TrasladoDR con el valor "002" y/o "003" en el atributo ImpuestoDR […] |
| `CRP20279` | Si este atributo contiene el valor “07", en el nodo hijo ImpuestosDR del nodo DoctoRelacionado no deben existir los nodos hijo RetencionDR y TrasladoDR con el valor "002" en el atributo ImpuestoDR; […] debe existir el nodo hijo TrasladoDR con el valor "003" en el atributo ImpuestoDR […] |

## Notas para implementar

- Los totales se redondean a 2 decimales (MXN) con la mitad hacia arriba, como `MontoTotalPagos`.
- `BaseP` e `ImporteP`: el ejemplo del estándar suma `importe / EquivalenciaDR` sin redondear
  (150,453.9442). Se acepta cualquier valor entre la suma de los términos truncados y la suma de
  los términos redondeados hacia arriba, a los decimales registrados en el atributo; sin
  conversión (misma moneda) ambos límites son la suma exacta.
- `TrasladoP` se empata con sus documentos por impuesto, factor y tasa (la combinación que
  `CRP20271` hace única); así un pago solo exento cumple `CRP20269`.
- `CRP20249` y `CRP20255` (`BaseDR` mayor que cero) ya los rechaza `Pagos20.xsd`
  (`minInclusive 0.000001`): los reporta `XSD-003`.
