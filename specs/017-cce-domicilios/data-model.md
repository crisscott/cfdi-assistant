# Data Model: Emisor, receptor y destinatarios de comercio exterior (v0.7)

| Campo | Regla |
|---|---|
| `cce20:Emisor.Curp` | RFC del emisor de 12 ⇒ no existe; de 13 ⇒ existe |
| `cce20:Emisor/Domicilio.Pais` | MEX |
| `Domicilio.Estado` | clave de `c_Estado` del país (emisor: MEX); texto libre si el país no tiene estados |
| `Domicilio.Municipio`, `Domicilio.Localidad` | en MEX, clave de `c_Municipio` / `c_Localidad` del estado |
| `cce20:Receptor.NumRegIdTrib` | existe ⇔ receptor XEXX010101000 |
| `NumRegIdTrib` (receptor, destinatario) | país del domicilio distinto de MEX |
| `NumRegIdTrib` (propietario, receptor, destinatario) | formato de `c_Pais` (CAN, USA) |
| `Domicilio.CodigoPostal` (fuera de MEX) | formato de `c_Pais` (CAN, USA) |
| `cce20:Destinatario` | T ⇒ a lo más uno |
