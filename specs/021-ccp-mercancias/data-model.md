# Data Model: Mercancías de Carta Porte 3.1 (v0.8)

| Campo | Regla |
|---|---|
| `Mercancias` | al menos un nodo de transporte |
| `Mercancias.PesoBrutoTotal` | = Σ `PesoEnKg` (autotransporte, aéreo, ferroviario) o Σ `DetalleMercancia.PesoBruto` (marítimo) |
| `Mercancias.PesoNetoTotal` | = Σ `DetalleMercancia.PesoNeto` (marítimo) o Σ `Carro.ToneladasNetasCarro` (ferroviario) |
| `Mercancias.LogisticaInversaRecoleccionDevolucion` | solo con autotransporte |
| `Mercancias.NumTotalMercancias` | = número de `Mercancia` |
| `Mercancia.MaterialPeligroso` | existe ⇔ "Material Peligroso" de `BienesTransp` es 1 o 0,1 |
| `Mercancia.CveMaterialPeligroso` | existe ⇔ `MaterialPeligroso` Sí |
| `Mercancia.Embalaje` | existe ⇔ hay `CveMaterialPeligroso` |
| Atributos COFEPRIS | existen ⇔ el `SectorCOFEPRIS` los pide |
| `PermisoImportacion`, `FolioImpoVUCEM`, `RazonSocialEmpImp` | existen ⇔ entrada al país y sector que los pide |
| `Mercancia.ValorMercancia`, `Moneda` | aéreo ⇒ valor; valor ⇒ moneda |
| `Mercancia.TipoMateria`, `DescripcionMateria` | existe ⇔ `TranspInternac` Sí; descripción ⇔ tipo 05 |
| `Mercancia.DocumentacionAduanera` | entrada ⇒ existe; salida ⇒ puede; nacional ⇒ no |
| `DocumentacionAduanera.TipoDocumento` | salida ⇒ distinto de 01 |
| `DocumentacionAduanera.NumPedimento` | existe ⇔ entrada y tipo 01; partes como `ADUANA-001` a `ADUANA-004` |
| `DocumentacionAduanera.IdentDocAduanero` | existe ⇔ tipo distinto de 01 |
| `DocumentacionAduanera.RFCImpo` | existe ⇔ hay `NumPedimento` |
| `Mercancia.GuiasIdentificacion` | traslado con concepto 31181701 o 24112700 ⇒ al menos una |
| `CantidadTransporta.IDOrigen`, `IDDestino` | `IDUbicacion` de un origen / destino |
| `CantidadTransporta.CvesTransporte` | existe ⇔ más de un medio de transporte |
| `Mercancia.DetalleMercancia` | existe ⇔ marítimo |
