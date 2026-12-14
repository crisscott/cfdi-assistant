# Research: Descuentos y ValorUnitario (v0.3)

## 1. Códigos

| Código | Matriz | Ruta | Esperado | Encontrado |
|---|---|---|---|---|
| `TOTAL-006` | `CFDI40110` | `/cfdi:Comprobante/@Descuento` | `SubTotal` | `Descuento` |
| `TOTAL-007` | `CFDI40168` | `…/Concepto[n]/@Descuento` | decimales del `Importe` | `Descuento` |
| `TOTAL-008` | `CFDI40169` | `…/Concepto[n]/@Descuento` | `Importe` | `Descuento` |
| `TOTAL-009` | `CFDI40166` | `…/Concepto[n]/@ValorUnitario` | `null` | valor |
| `TOTAL-010` | `CFDI40197` | `…/Concepto[n]/cfdi:Parte[m]/@ValorUnitario` | `null` | valor |

- **Decision**: familia `TOTAL-*`. **Rationale**: son reglas de importes, como `TOTAL-001` a
  `TOTAL-005`. **Alternatives**: familia `DESC-*`, descartada por ser solo dos reglas.
- **Decision**: `esperado` del máximo es el valor escrito (`SubTotal` o `Importe`); el mensaje
  dice "menor o igual".

## 2. Fixtures

| Fixture | Base | Cambio | Hallazgos |
|---|---|---|---|
| `total-006/descuento-mayor-subtotal.xml` | egreso | `Descuento` 100.01, `Total` 15.99 | `TOTAL-003`, `TOTAL-006` |
| `total-007/descuento-decimales.xml` | ingreso | concepto 2 `Descuento` 50.100 | `TOTAL-007` |
| `total-008/descuento-mayor-importe.xml` | ingreso | concepto 2 y comprobante `Descuento` 501.01, `Total` 1232.13 | `TOTAL-008` |
| `total-009/valor-unitario-cero.xml` | ingreso | concepto extra `ObjetoImp` 01, 1 × 0.00 = 0.00 | `TOTAL-009` |
| `total-010/parte-valor-unitario-cero.xml` | ingreso | `Parte` 1 × 0.00 = 0.00 en el concepto 1 | `TOTAL-010` |

`TOTAL-006` no puede aparecer solo: si el `Descuento` coincide con la suma de los conceptos,
algún concepto excede su importe (`TOTAL-008`).
