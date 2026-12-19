# Data Model: Colonia y código postal de los domicilios en México (v0.9)

| Campo | Regla |
|---|---|
| `Domicilio.Colonia` (comercio exterior) | emisor, o receptor y destinatario con cuatro dígitos ⇒ clave de `c_Colonia` del `CodigoPostal` |
| `Domicilio.Colonia` (Carta Porte, país MEX) | si existe ⇒ clave de `c_Colonia` del `CodigoPostal` |
| `Domicilio.CodigoPostal` (país MEX) | clave de `c_CodigoPostal`; su `c_Estado`, `c_Municipio` y `c_Localidad` no vacíos = `Estado`, `Municipio` y `Localidad` del domicilio, cuando existen |
