# Data Model: Medios de transporte y figuras de Carta Porte 3.1 (v0.8)

| Campo | Regla |
|---|---|
| `Seguros.AseguraMedAmbiente` | existe ⇔ alguna mercancía con `MaterialPeligroso` Sí |
| `Seguros.PolizaMedAmbiente` | existe ⇔ hay `AseguraMedAmbiente` |
| `Autotransporte.Remolques` | "Remolque" de `ConfigVehicular` 1 ⇒ existe; 0, 1 ⇒ puede; 0 ⇒ no |
| `TransporteMaritimo.PermisoTempNavegacion` | existe ⇔ `NacionalidadEmbarc` distinta de `MEX` |
| `Contenedor.MatriculaContenedor`, `NumPrecinto` | existen ⇔ `TipoContenedor` distinto de `CM011` |
| `Contenedor.IdCCPRelacionado`, `PlacaVMCCP`, `FechaCertificacionCCP` | existen ⇔ `CM011` |
| `Contenedor.RemolquesCCP` | solo con `CM011` |
| `TransporteAereo.NumRegIdTribEmbarc` | sin `RFCEmbarcador` ⇒ existe |
| `TransporteAereo.ResidenciaFiscalEmbarc` | con `NumRegIdTribEmbarc` ⇒ existe y ≠ `MEX` |
| `Carro.ToneladasNetasCarro` | con contenedores = Σ `PesoNetoMercancia` ÷ 1000 |
| `Carro.Contenedor` | existe ⇔ "Contenedor" de `TipoDeServicio` es 1 |
| `FiguraTransporte` | autotransporte ⇒ al menos una `TiposFigura` con `TipoFigura` 01 |
| `TiposFigura.NumLicencia` | existe ⇔ `TipoFigura` 01 |
| `TiposFigura.NumRegIdTribFigura` | sin `RFCFigura` ⇒ existe |
| `TiposFigura.ResidenciaFiscalFigura` | existe ⇔ hay `NumRegIdTribFigura`; ≠ `MEX` |
| `TiposFigura.PartesTransporte` | existe ⇔ `TipoFigura` 02 o 03 |
| `TiposFigura.Domicilio` | `Estado`, `Municipio` y `Localidad` como en las ubicaciones |
