# Research: Terceros, partes y pedimentos (v0.4)

## 1. Códigos

| Código | Matriz | Ruta | Esperado | Encontrado |
|---|---|---|---|---|
| `ADUANA-001` | `CFDI40194`, `40199` | `…/cfdi:InformacionAduanera/@NumeroPedimento` | año máximo (2 dígitos) | año del pedimento |
| `ADUANA-002` | `CFDI40194`, `40199` | igual | `null` | aduana |
| `ADUANA-003` | `CFDI40194`, `40199` | igual | `null` | patente |
| `ADUANA-004` | `CFDI40194`, `40199` | igual | `000001` | `000000` |
| `ADUANA-005` | `CFDI40195`, `40200` | igual | `null` | pedimento |
| `TERC-001` | `CFDI40188` | `…/cfdi:ACuentaTerceros/@RfcACuentaTerceros` | `null` | RFC |
| `TERC-002` | `CFDI140223` | `…/cfdi:ACuentaTerceros/@RegimenFiscalACuentaTerceros` | `616` | régimen |
| `TOTAL-011` | `CFDI40198` | `…/cfdi:Parte/@Importe` | rango | importe |

- **Decision**: un código por parte del pedimento, para que el mensaje diga cuál está mal.
- **Decision**: el pedimento tiene la forma `AA  DD  PPPP  NNNNNNN` del XSD: año en 1–2, aduana
  en 5–6, patente en 9–12, consecutivo en los últimos 6.
- **Decision**: `c_Aduana` (50 claves, la 85 desde 2023-01-13) en `Catalogs`; patentes en
  `rules/c_PatenteAduanal.txt`, una por línea.

## 2. Fixtures

Pedimento válido: `26  47  3173  6000123` (2026, aduana 47, patente 3173, consecutivo 000123).

| Fixture | Cambio sobre ingreso | Hallazgos |
|---|---|---|
| `valid/conceptos-detalle.xml` | concepto 1 con tercero `EXT990101NI1` 616, pedimento válido y parte 1 × 10.00 = 10.00 | — |
| `aduana-001/anio.xml` | pedimento `27  47  3173  7000123` | `ADUANA-001` |
| `aduana-002/aduana.xml` | pedimento `26  99  3173  6000123` | `ADUANA-002` |
| `aduana-003/patente.xml` | pedimento `26  47  9998  6000123` | `ADUANA-003` |
| `aduana-004/consecutivo.xml` | pedimento `26  47  3173  6000000` | `ADUANA-004` |
| `aduana-005/comercio-exterior.xml` | pedimento válido, `Exportacion` 02 y comercio exterior | `XSD-002`, `ADUANA-005` |
| `terc-001/rfc-emisor.xml` | tercero con el RFC del emisor | `TERC-001` |
| `terc-002/regimen.xml` | tercero `EXT990101NI1` con régimen 601 | `TERC-002` |
| `total-011/parte-importe.xml` | parte 1 × 10.00 con `Importe` 20.00 (rango 4.99 – 15.01 por la `Cantidad` entera) | `TOTAL-011` |
