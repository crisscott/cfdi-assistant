# Data Model: Esquema y comprobante de nómina (v0.6)

| Campo | Regla |
|---|---|
| `Comprobante.TipoDeComprobante` | N ⇔ complemento `nomina12:Nomina` |
| `Comprobante.Moneda`, `Comprobante.Exportacion` | MXN, 01 |
| `Comprobante.InformacionGlobal` | no existe |
| `Emisor.FacAtrAdquirente` | no existe |
| `Emisor.Rfc` | 12 ⇒ sin `nomina12:Emisor/@Curp`; 13 ⇒ con ella |
| `Receptor.Rfc` | 13 posiciones |
| `Receptor.RegimenFiscalReceptor`, `Receptor.UsoCFDI` | 605, CN01 |
| `Concepto` | uno, sin hijos, sin `NoIdentificacion` ni `Unidad`; ClaveProdServ 84111505, Cantidad 1, ClaveUnidad ACT, Descripcion "Pago de nómina", ObjetoImp 01 |
| `Concepto.ValorUnitario`, `Concepto.Importe` | Σ `TotalPercepciones + TotalOtrosPagos` |
| `Concepto.Descuento` | Σ `TotalDeducciones` |
