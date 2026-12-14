# Data Model: Receptor extranjero y comercio exterior (v0.4)

| Campo | Notas |
|---|---|
| `Receptor.Rfc` | Sin espacios; `XEXX010101000` es el genérico extranjero |
| `Receptor.ResidenciaFiscal` | Clave de `c_Pais`; distinta de `MEX` |
| `Receptor.NumRegIdTrib` | Patrón de `c_Pais` del país de residencia (`CAN`, `USA`: `[0-9]{9}`) |
| `Comprobante.Exportacion` | `02` exige comercio exterior; `01` y `03` lo prohíben |
| `Comprobante.ComercioExterior` | Elemento `ComercioExterior` (2.0 o 1.1) dentro de `cfdi:Complemento` |
