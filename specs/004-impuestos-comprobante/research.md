# Research: Reglas de los impuestos del comprobante (v0.3)

## 1. Códigos

| Código | Matriz | Regla | Ruta | Esperado | Encontrado |
|---|---|---|---|---|---|
| `IMP-018` | `CFDI40206`, `CFDI40209` | `Retenciones` sin `TotalImpuestosRetenidos` | `/cfdi:Comprobante/cfdi:Impuestos` | `TotalImpuestosRetenidos` | `null` |
| `IMP-019` | `CFDI40212` | `Traslados` sin `TotalImpuestosTrasladados` y algún traslado de concepto `Tasa` o `Cuota` | `/cfdi:Comprobante/cfdi:Impuestos` | `TotalImpuestosTrasladados` | `null` |
| `IMP-020` | `CFDI40208` | Retención del comprobante con un `Impuesto` repetido | `…/Retencion[n]/@Impuesto` | `null` | clave repetida |
| `IMP-021` | `CFDI40218` | Traslado del comprobante con impuesto, factor y tasa repetidos | `…/Traslado[n]/@Impuesto` | `null` | `Impuesto, TipoFactor, TasaOCuota` |
| `TOTAL-005` | `CFDI40210`, `40214`, `40220` | Decimales de `Base` e `Importe` del traslado y de `Importe` de la retención | atributo | decimales de la moneda | valor |

- **Decision**: un solo código para `CFDI40206` y `CFDI40209` (piden el mismo atributo desde dos
  nodos). **Alternatives**: dos códigos con el mismo hallazgo; descartado porque reportaría dos
  veces el mismo problema.
- **Decision**: ampliar `TOTAL-005` en lugar de un código nuevo. Su mensaje ya es genérico y su
  significado ("importe con más decimales de los que admite la moneda") no cambia.

## 2. Unicidad

- La clave del traslado es `Impuesto` y `TipoFactor` sin espacios más `TasaOCuota` normalizada
  (`stripTrailingZeros`), o vacía si no hay o no es número. La de la retención es `Impuesto` sin
  espacios.
- Se reporta cada repetición (segunda en adelante), no la primera.

## 3. Totales requeridos

- `IMP-019` revisa los traslados de **concepto** (`Conceptos/Concepto/Impuestos/Traslados/Traslado`)
  con `TipoFactor` `Tasa` o `Cuota`, como dice la Matriz; un `TipoFactor` fuera de catálogo no
  cuenta.

## 4. Fixtures

Base: `ingreso` (`Total` 1683.04, traslado del comprobante `Base` 1450.90 e `Importe` 232.14) e
`ingresoConRetencion` (`Total` 1583.04, retención ISR 100.00). Se necesita un ayudante
`BrokenCfdis.duplicate` que copia el último nodo con ese nombre justo después de él.

| Fixture | Cambios | Hallazgos |
|---|---|---|
| `imp-018/sin-total-retenidos.xml` | `ingresoConRetencion` sin `TotalImpuestosRetenidos` | `IMP-018` |
| `imp-019/sin-total-trasladados.xml` | `ingreso` sin `TotalImpuestosTrasladados` | `IMP-019` |
| `imp-020/retencion-repetida.xml` | retención duplicada, `TotalImpuestosRetenidos` 200.00, `Total` 1483.04 | `IMP-020` |
| `imp-021/traslado-repetido.xml` | traslado duplicado, `TotalImpuestosTrasladados` 464.28, `Total` 1915.18 | `IMP-021` |
| `total-005/traslado-decimales.xml` | `Base` 1450.900 e `Importe` 232.140 | 2 × `TOTAL-005` |
| `total-005/retencion-decimales.xml` | `Importe` de la retención 100.000 | `TOTAL-005` |

`IMP-001` e `IMP-002` comparan cada renglón con la suma de su grupo, así que un renglón duplicado
con el mismo valor no los provoca; `IMP-003`/`IMP-004` y `TOTAL-004` se ajustan con los totales.
`mismatch` compara por valor, así que `232.140` no da `IMP-001`.
