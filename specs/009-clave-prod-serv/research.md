# Research: Reglas por ClaveProdServ (v0.4)

## 1. Códigos

| Código | Matriz | Ruta | Esperado | Encontrado |
|---|---|---|---|---|
| `PROD-001` | `CFDI40164` | `…/cfdi:Concepto[n]/@ClaveProdServ` | `002` | clave |
| `PROD-002` | `CFDI140228` | `…/cfdi:Concepto[n]/@ClaveProdServ` | `HidroYPetro` | clave |

- **Decision**: familia nueva `PROD-*` (reglas por clave de producto o servicio).
- **Decision**: las claves van en `Catalogs` (7 en total); no hace falta incluir las 52 513 filas
  de `c_ClaveProdServ`, porque el XSD ya revisa que la clave exista.

## 2. Fixtures

| Fixture | Cambio sobre ingreso | Hallazgos |
|---|---|---|
| `prod-001/sin-iva.xml` | tercer concepto 84121603, `ObjetoImp` 01, 1 × 100.00; `SubTotal` 1601.00, `Total` 1783.04 | `PROD-001` |
| `prod-002/sin-hidrocarburos.xml` | concepto 1 con clave 15101514 | `PROD-002` |
