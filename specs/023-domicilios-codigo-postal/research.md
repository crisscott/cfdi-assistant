# Research: Colonia y código postal de los domicilios en México (v0.9)

## 1. Decisiones

- **Tamaño**: 95748 códigos postales y 145366 colonias. Los recursos de texto (1.1 MB y 0.9 MB)
  se comprimen en el jar a unos 650 KB. Se cargan una sola vez y solo al revisar un domicilio en
  México, así que los CFDI sin estos complementos no pagan la carga.
- **Columnas vacías**: dos tercios de los códigos postales no traen municipio y casi todos
  carecen de localidad; esas columnas no se comparan.
- **Colonia**: en comercio exterior se sigue el estándar (solo claves de cuatro dígitos en
  receptor y destinatario; el emisor ya la tipa el XSD). En Carta Porte el estándar pide una clave
  de `c_Colonia` con país MEX, sin excepción.
- **Orden**: la colonia y el código postal se revisan solo si el estado, el municipio y la
  localidad pasaron, para no repetir hallazgos (por eso los fixtures de `CCP-026` a `CCP-028` no
  cambian de resultado).
- **Fixtures previos**: el de `CCE-018` lleva ahora el código postal 06000, porque el original era
  de Texas con país MEX.

## 2. Fixtures

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `cce-034/colonia.xml` | emisor en 42000 con colonia 0002 | `CCE-034` |
| `cce-035/codigo-postal.xml` | emisor de Hidalgo con código postal 20000 (Aguascalientes) | `CCE-035` |
| `ccp-061/colonia.xml` | origen en 42000 con colonia 0002 | `CCP-061` |
| `ccp-062/codigo-postal.xml` | origen de Hidalgo con código postal 06000 (Ciudad de México) | `CCP-062` |
