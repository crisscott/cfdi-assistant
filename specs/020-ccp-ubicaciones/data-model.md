# Data Model: Ubicaciones de Carta Porte 3.1 (v0.8)

| Campo | Regla |
|---|---|
| `Ubicaciones.Ubicacion` | ferroviario ⇒ ≥ 1 origen y ≥ 5 destinos; autotransporte, marítimo o aéreo ⇒ ≥ 1 origen y ≥ 1 destino |
| `Ubicacion.IDUbicacion` | existe si alguna mercancía tiene `CantidadTransporta` |
| `Ubicacion.NumRegIdTrib` | existe ⇔ `RFCRemitenteDestinatario` = XEXX010101000 |
| `Ubicacion.ResidenciaFiscal` | existe ⇔ hay `NumRegIdTrib`; distinta de MEX |
| `Ubicacion.NumEstacion` | no existe con solo autotransporte; su clave de transporte en `c_Estaciones` es la de un medio registrado |
| `Ubicacion.NombreEstacion` | existe ⇔ hay `NumEstacion`; igual a la descripción del catálogo, o distinta de "Extranjera" en una estación extranjera |
| `Ubicacion.NavegacionTrafico` | existe ⇔ hay `TransporteMaritimo` |
| `Ubicacion.TipoEstacion` | existe ⇔ hay marítimo, aéreo o ferroviario y la estación no es extranjera |
| `Ubicacion.DistanciaRecorrida` | existe ⇔ destino con autotransporte o ferroviario |
| `Ubicacion.Domicilio` | no existe en una estación intermedia (02) del ferroviario; existe en las demás |
| `Domicilio.Estado` | MEX, USA o CAN ⇒ clave de `c_Estado` del país |
| `Domicilio.Municipio`, `Domicilio.Localidad` | MEX ⇒ clave de `c_Municipio` / `c_Localidad` del estado |
