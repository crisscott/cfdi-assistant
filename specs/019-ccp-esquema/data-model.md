# Data Model: Esquema y comprobante de Carta Porte 3.1 (v0.8)

| Campo | Regla |
|---|---|
| `Comprobante.TipoDeComprobante` | I o T con el complemento |
| `cartaporte31:CartaPorte` | uno, hijo de `cfdi:Complemento`; solo junto a TFD, comercio exterior, PFIC, implocal y leyendas fiscales |
| `Comprobante.Moneda` | T ⇒ XXX; I ⇒ distinta de XXX |
| `Concepto.ObjetoImp` | 01 a 05 |
| `Receptor.Rfc` | T ⇒ igual a `Emisor.Rfc` |
| `Receptor.UsoCFDI` | T ⇒ S01 |
| `Concepto.ClaveProdServ` | I ⇒ al menos un concepto con clave de servicio de transporte; clave intermodal ⇒ más de un nodo de transporte |
| `CartaPorte.RegimenesAduaneros` | solo con `TranspInternac` Sí |
| `RegimenAduaneroCCP.RegimenAduanero` | con `EntradaSalidaMerc` existe al menos uno y su "ImpoExpo" admite esa dirección |
| `CartaPorte.EntradaSalidaMerc`, `PaisOrigenDestino`, `ViaEntradaSalida` | existen ⇔ `TranspInternac` Sí |
| `CartaPorte.TotalDistRec` | existe ⇔ hay Autotransporte o TransporteFerroviario; igual a Σ `DistanciaRecorrida` de los destinos |
| `CartaPorte.UbicacionPoloOrigen`, `UbicacionPoloDestino` | existen ⇔ hay `RegistroISTMO` |
