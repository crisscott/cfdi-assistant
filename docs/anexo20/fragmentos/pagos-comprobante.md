# Fragmento: Comprobante con complemento de pagos 2.0

Respalda: spec 010 (`XSD-003`, `PAGO-001` a `PAGO-007`).

## Estándar del complemento para recepción de pagos 2.0 (revisión B, 2023-12-15)

Documento `Complemento_de_Pagos20_RevB.pdf`, publicado en
<http://omawww.sat.gob.mx/tramitesyservicios/Paginas/recepcion_de_pagos.htm>.

Pág. 49 del PDF, sección 3 "Uso del Complemento de Pagos":

> Para integrar el complemento de Pagos a un comprobante fiscal digital, la estructura resultante
> deberá integrarse como un nodo hijo del nodo /Comprobante/Complemento. […] el namespace
> aplicable (http://www.sat.gob.mx/Pagos20) el cual se define mediante el esquema público definido
> en http://www.sat.gob.mx/sitio_internet/cfd/Pagos/Pagos20.xsd

Pág. 50, sección 4 "Validaciones adicionales a realizar por el Proveedor", `Comprobante`:

> TipoDeComprobante
> Validar Si este atributo tiene el valor I, E, T o N el complemento para pagos no debe existir.
> Si este atributo tiene el valor P entonces aplican las validaciones de los siguientes atributos:
> Exportacion
> Validar Debe registrar el valor =”01”.
> Subtotal
> Validar Debe registrar el valor = 0.
> Moneda
> Validar Debe contener el valor “XXX”.
> FormaPago
> MetodoPago
> CondicionesDePago
> Descuento
> TipoCambio
> Validar Los atributos antes mencionados no se deben registrar en el CFDI.
> Total
> Validar Para este atributo se debe registrar el valor = 0.

Pág. 51, `Receptor` y `Conceptos`:

> UsoCFDI
> Validar Para este atributo se debe registrar el valor “CP01”.
> Nodo: Conceptos
> Validar Se debe registrar solo un nodo concepto y este nodo no debe tener hijos, excepto el nodo
> hijo ACuentaTerceros.
> ClaveProdServ — Para este atributo se debe registrar el valor “84111506”.
> NoIdentificacion — Se debe omitir.
> Cantidad — Para este atributo se debe registrar el valor “1”.
> ClaveUnidad — Para este atributo se debe registrar el valor “ACT”.
> Unidad — Se debe omitir.
> Descripción — Para este atributo se debe registrar el valor “Pago”.
> ValorUnitario — Para este atributo se debe registrar el valor = 0.
> Importe — Para este atributo se debe registrar el valor = 0.
> Descuento — Se debe omitir.
> ObjetoImp — Para este atributo se debe registrar el valor “01”.
> Nodo: Impuestos — Este nodo no se debe registrar en el CFDI.

Pág. 52, elemento `Pagos`:

> El nodo Pagos se debe registrar como un nodo hijo del nodo Complemento en el CFDI.
> En el CFDI solo debe existir un nodo de Pagos.
> Si el tipo de comprobante es T no debe existir este complemento.

## Matriz de errores del complemento de pagos 2.0 (revisión B)

`MatrizDeErrores_CRP_V20_RevB.xls`. Validaciones del comprobante base (texto completo en
[cobertura-pagos.md](../cobertura-pagos.md)):

| Código | Validación (columna de la Matriz) |
|---|---|
| `CRP20101` | El valor registrado debe ser P |
| `CRP20102` | El valor registrado debe ser "01" |
| `CRP20104` | El atributo Moneda debe tener el valor "XXX". |
| `CRP20107` | El atributo CondicionesDePago no debe existir. |
| `CRP20108` | El atributo Descuento no debe existir. |
| `CRP20109` | El atributo TipoCambio no debe existir. |
| `CRP20110` | El atributo Total debe tener el valor "0". |
| `CRP20111` | El nodo Conceptos debe tener un solo concepto. |
| `CRP20112` | El nodo Conceptos no debe tener nodos hijo, solo cuando se trate del nodo AcuentaTerceros |
| `CRP20113` | El atributo ClaveProdServ correspondiente a concepto debe tener el valor "84111506". |
| `CRP20114` | El atributo NoIdentificacion no debe existir. |
| `CRP20115` | El atributo Cantidad debe tener el valor "1". |
| `CRP20116` | El atributo ClaveUnidad debe tener el valor "ACT". |
| `CRP20117` | El atributo Unidad no debe existir. |
| `CRP20118` | El atributo Descripcion debe tener el valor "Pago". |
| `CRP20119` | El atributo ValorUnitario debe tener el valor "0". |
| `CRP20120` | El atributo Importe debe tener el valor "0". |
| `CRP20122` | El atributo ObjetoImp debe tener el valor "01" |
| `CRP20123` | El nodo Impuestos no se debe registrar en el CFDI. |

## Notas para implementar

- `SubTotal`, `FormaPago`, `MetodoPago`, el `Descuento` del concepto y el nodo `Impuestos` del
  comprobante ya los revisan `TIPO-001` a `TIPO-005`; con `Moneda` XXX el `TipoCambio` lo
  reporta `MONEDA-003`. No se repiten.
- Los valores "0" y "1" se comparan como números (`0.00` cumple); las claves, sin espacios
  alrededor.
