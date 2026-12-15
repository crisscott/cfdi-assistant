# Data Model: Esquema y comprobante de comercio exterior (v0.7)

| Campo | Regla |
|---|---|
| `Comprobante.TipoDeComprobante` | I, E o T con el complemento |
| `Comprobante.InformacionGlobal`, `Concepto.ACuentaTerceros`, `Concepto.CuentaPredial` | no existen |
| `Receptor.Rfc` | T ⇒ igual a `Emisor.Rfc` |
| `Concepto.ObjetoImp` | T ⇒ 01 |
| `cce20:ComercioExterior` | uno, hijo de `cfdi:Complemento`; solo junto a TFD, implocal, leyendas fiscales, registro fiscal y Carta Porte |
| `ComercioExterior.MotivoTraslado` | T ⇔ existe; 05 ⇔ hay `Propietario`; 01 ⇒ `cfdi:CfdiRelacionados` |
| `ComercioExterior.NumCertificadoOrigen` | `CertificadoOrigen` 1 ⇔ existe |
| `ComercioExterior.NumeroExportadorConfiable` | solo con receptor o destinatario en la Unión Europea |
| `ComercioExterior.Incoterm` | `Exportacion` 02 ⇒ existe |
