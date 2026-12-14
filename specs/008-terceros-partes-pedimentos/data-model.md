# Data Model: Terceros, partes y pedimentos (v0.4)

| Campo | Notas |
|---|---|
| `InformacionAduanera.NumeroPedimento` | Patrón del XSD `[0-9]{2}  [0-9]{2}  [0-9]{4}  [0-9]{7}`; partes según research.md §1 |
| `Comprobante.Fecha` | Año de referencia del pedimento y vigencia de la aduana |
| `ACuentaTerceros.RfcACuentaTerceros` | Distinto de `Emisor.Rfc` y `Receptor.Rfc`; `EXT990101NI1` exige régimen 616 |
| `ACuentaTerceros.RegimenFiscalACuentaTerceros` | `616` con `EXT990101NI1` |
| `Parte.Importe` | Dentro de los límites de `Parte.Cantidad` × `Parte.ValorUnitario` |
