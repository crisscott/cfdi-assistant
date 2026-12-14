# Fragmento: Comprobante con complemento de nómina 1.2

Respalda: spec 013 (`NOM-001` a `NOM-011`).

## Estándar del complemento de nómina 1.2 (revisión C)

`Estandar_nomina12_29122021.pdf`, sección 4 "Validaciones adicionales a realizar por el Proveedor",
págs. 48 a 50:

> Las siguientes validaciones aplican en comprobante base CFDI.
> Elemento: Comprobante
> Atributos:
> Moneda
> Validar En este atributo se debe registrar el valor “MXN”.
> TipoDeComprobante
> Validar En este atributo se debe registrar la clave “N”.
> Exportacion
> Validar En este atributo se debe registrar la clave “01”.
> Elemento: Comprobante
> Nodo: InformacionGlobal
> Validar Este nodo no debe existir.
> Elemento: Comprobante
> Nodo: Emisor
> Atributos:
> Rfc
> Validar Cuando el atributo tenga longitud 12 (RFC de persona moral), no debe existir el
> atributo Nomina12:Emisor:Curp, en caso contrario, debe existir el atributo
> Nomina12:Emisor:Curp. […]
> FacAtrAdquirente
> Validar Este atributo no debe existir.
> Elemento: Comprobante
> Nodo: Receptor
> Atributos:
> Rfc
> Validar Debe ser de persona física.
> El RFC debe estar en la lista de RFC inscritos no cancelados en el SAT (l_RFC).
> En caso de que el receptor haya fallecido, se deberá registrar el RFC genérico XAXX010101000,
> debiendo registrar la CURP del receptor fallecido en el atributo Curp del Nodo
> Nomina12:Receptor.
> RegimenFiscalReceptor
> Validar En este atributo se debe registrar la clave “605”.
> UsoCFDI
> Validar En este atributo se debe registrar la clave “CN01”.
> Elemento: Comprobante
> Nodo: Conceptos
> Nodo: Concepto
> Atributos:
> Validar Se debe registrar solo un nodo concepto sin elementos hijo.
> ClaveProdServ
> Validar Se debe registrar el valor “84111505”.
> NoIdentificacion
> Validar Este atributo no debe existir.
> Cantidad
> Validar En este atributo se debe registrar el valor “1”.
> ClaveUnidad
> Validar En este atributo se debe registrar la clave “ACT”.
> Unidad
> Validar Este atributo no debe existir.
> Descripcion
> Validar En este atributo se debe registrar el valor “Pago de nómina”.
> ValorUnitario
> Validar En este atributo se debe registrar la suma de los atributos TotalPercepciones más
> TotalOtrosPagos.
> Importe
> Validar En este atributo se debe registrar la suma de los atributos TotalPercepciones más
> TotalOtrosPagos.
> Descuento
> Validar En este atributo se debe registrar el valor del campo Nomina12:TotalDeducciones.
> ObjetoImp
> Validar En este atributo se debe registrar la clave “01”.
> […] Nodo: Impuestos
> Validar El nodo de impuestos no debe existir.
> […] Nodo: ACuentaTerceros / InformacionAduanera / CuentaPredial / ComplementoConcepto / Parte
> Validar El nodo […] no debe existir.
> Las siguientes validaciones aplican para el complemento Nómina
> Elemento: Nomina
> Validar El nodo Nomina se debe registrar como un nodo hijo del nodo Complemento en el CFDI.
> Puede existir más de un complemento Nómina en un comprobante (CFDI) y deben tener contenido
> diferenciado.

## Matriz de errores del complemento de nómina 1.2 (revisión C)

`29122021_Matriz_ErroresNomina_v12_RevC.xls`:

| Código | Regla de validación |
|---|---|
| `NOM1` | En el atributo Comprobante.Moneda se debe registrar el valor "MXN". |
| `NOM2` | En el atributo Comprobante.TipoDeComprobante, se debe registrar la clave "N". |
| `NOM3` | En el atributo Comprobante.Exportacion, se debe registrar la clave "01". |
| `NOM4` | El nodo Comprobante.InformacionGlobal, no debe existir. |
| `NOM5` | Si el atributo Comprobante.Emisor.Rfc, tiene longitud 12 (RFC de persona moral), entonces no debe existir el atributo Nomina12:Emisor:Curp. |
| `NOM6` | Si el atributo Comprobante.Emisor.Rfc tiene longitud 13, el atributo Nomina12:Emisor:Curp, debe existir. |
| `NOM7` | El atributo Comprobante.Emisor.FacAtrAdquirente, no debe existir. |
| `NOM8` | El atributo Comprobante.Receptor.Rfc debe ser persona física. |
| `NOM11` | En el atributo Comprobante.Receptor.RegimenFiscalReceptor, se debe registrar la clave "605", aún y cuando el atributo Comprobante.Receptor.Rfc tenga registrado el RFC genérico XAXX010101000. |
| `NOM12` | En el atributo Comprobante.Receptor.UsoCFDI, se debe registrar la clave "CN01". |
| `NOM13` | El nodo Comprobante.Conceptos.Concepto, se debe registrar solo un nodo concepto sin elementos hijo. |
| `NOM14` a `NOM19`, `NOM23` | ClaveProdServ "84111505", sin NoIdentificacion, Cantidad “1”, ClaveUnidad “ACT”, sin Unidad, Descripcion “Pago de nómina”, ObjetoImp “01”. |
| `NOM20`, `NOM21` | ValorUnitario e Importe: la suma de los atributos TotalPercepciones más TotalOtrosPagos. |
| `NOM22` | El atributo Comprobante.Conceptos.Concepto.Descuento, se debe registrar el valor del campo Nomina12:TotalDeducciones. |
| `NOM24` a `NOM29` | Los nodos Impuestos, ACuentaTerceros, InformacionAduanera, CuentaPredial, ComplementoConcepto y Parte del concepto no deben existir. |
| `NOM30` | El nodo Nomina se debe registrar como un nodo hijo del nodo Complemento en el CFDI. |

## Notas para implementar

- "Persona física" se lee como RFC de 13 posiciones; el genérico `XAXX010101000` (13) se acepta
  para el receptor fallecido. La CURP de `nomina12:Receptor` ya es obligatoria en el XSD (`NOM10`).
- Con varios complementos de nómina, los totales del concepto se comparan con la suma de todos.
- Sin `TotalDeducciones`, el concepto no lleva `Descuento` (o lo lleva en cero).
- `NOM30` se lee como: un comprobante N lleva el complemento de nómina en `cfdi:Complemento`.
