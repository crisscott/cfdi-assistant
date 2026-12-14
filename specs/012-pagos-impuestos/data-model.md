# Data Model: Impuestos y totales del complemento de pagos (v0.5)

| Campo | Regla |
|---|---|
| `DoctoRelacionado.ObjetoImpDR` | 02 ⇒ `ImpuestosDR`; 01, 03, 04, 05 ⇒ sin `ImpuestosDR`; 06, 08 ⇒ sin IVA ni IEPS; 07 ⇒ sin IVA y con traslado de IEPS |
| `ImpuestosDR` | al menos un traslado o retención |
| `RetencionDR.TipoFactorDR` | ≠ Exento |
| `TrasladoDR.TipoFactorDR` | Exento ⇒ sin `TasaOCuotaDR` ni `ImporteDR`; Tasa o Cuota ⇒ ambos |
| `TrasladoDR.TasaOCuotaDR`, `RetencionDR.TasaOCuotaDR`, `TrasladoP.TasaOCuotaP` | en `c_TasaOCuota` para impuesto y factor |
| `TrasladoDR.ImporteDR`, `RetencionDR.ImporteDR` | entre los límites de `BaseDR × TasaOCuotaDR` |
| `RetencionP.ImpuestoP`, `TrasladoP.ImpuestoP` | únicos por impuesto (retención) o impuesto, factor y tasa (traslado) |
| `RetencionP.ImporteP`, `TrasladoP.BaseP`, `TrasladoP.ImporteP` | = Σ importe / `EquivalenciaDR` de los documentos que empatan |
| `TrasladoP.TipoFactorP` | Exento ⇒ sin `TasaOCuotaP` ni `ImporteP` |
| `Totales.Total*` | al menos uno por grupo con impuestos; = redondeo de Σ importe × `TipoCambioP`; sin impuestos de su tipo, no se registra |
