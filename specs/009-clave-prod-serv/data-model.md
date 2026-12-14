# Data Model: Reglas por ClaveProdServ (v0.4)

| Campo | Notas |
|---|---|
| `Comprobante.TipoDeComprobante` | Las reglas aplican a I y E |
| `Concepto.ClaveProdServ` | Sin espacios; 80111700, 80111701, 84121603, 84121604 exigen IVA; 15101505, 15101514, 15101515 exigen el complemento |
| `Concepto.Traslado.Impuesto` | `002` cumple `PROD-001` |
| `Concepto.ComplementoConcepto` | Con `hidrocarburospetroliferos:HidroYPetro` cumple `PROD-002` |
