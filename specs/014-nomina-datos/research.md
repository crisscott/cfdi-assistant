# Research: Datos, emisor y receptor de nómina (v0.6)

## 1. Decisiones

- **Antigüedad**: semanas ≤ (días + 1) / 7 truncado; años, meses y días ≤ el tiempo transcurrido
  contando ambos días. La guía pone "menor o igual" y el ejemplo de marzo como `P31D`; el estándar
  dice "corresponder", pero un valor exacto no se puede exigir sin saber cómo cuenta el emisor
  (`P1M` y `P31D` describen marzo).
- **Totales**: si existe el nodo y falta el total, se reporta `NOM-016` en el nodo Nomina; sin el
  nodo y con el total, `NOM-015`. Los totales internos de cada nodo quedan para la spec 015.
- **Cuenta bancaria**: solo se revisan valores de dígitos; la longitud se reporta antes que el
  banco, que depende de ella.
- **Entidad federativa**: el XSD acepta estados de otros países (`TX`); la lista MEX viene de
  c_Estado.
- **CLABE**: `NOM64` queda como "No aplica" por no tener algoritmo publicado por el SAT.
- **Fixtures previos**: `nom-009` y `nom-010` cambian un total de la nómina, así que también dan
  `NOM-016`; `nom-012` quita los totales, así que también da `NOM-009`.

## 2. Fixtures

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `nom-012/sin-totales.xml` | sin percepciones ni otros pagos | `NOM-012` (y `NOM-009`) |
| `nom-013/extraordinaria.xml` | TipoNomina E con periodicidad 04 | `NOM-013` |
| `nom-014/fecha-inicial.xml` | FechaInicialPago posterior | `NOM-014` |
| `nom-015/sin-deducciones.xml` | TotalDeducciones sin nodo | `NOM-015` |
| `nom-016/total-deducciones.xml` | TotalOtrasDeducciones 400.00 | `NOM-016` |
| `nom-017/sin-registro-patronal.xml` | contrato 01 sin registro | `NOM-017` |
| `nom-018/sin-riesgo-puesto.xml` | sin RiesgoPuesto | `NOM-018` |
| `nom-019/monto-recurso-propio.xml` | IP con monto | `NOM-019` |
| `nom-020/recurso-propio-total.xml` | IM con monto 10000.00 | `NOM-020` |
| `nom-021/inicio-relacion.xml` | inicio posterior al periodo | `NOM-021` |
| `nom-022/antiguedad.xml` | P400W | `NOM-022` |
| `nom-023/regimen.xml` | contrato 09 con régimen 02 | `NOM-023` |
| `nom-024/cuenta-longitud.xml` | cuenta de 12 | `NOM-024` |
| `nom-025/sin-banco.xml` | tarjeta sin banco | `NOM-025` |
| `nom-026/entidad-federativa.xml` | TX | `NOM-026` |
| `nom-027/porcentaje-tiempo.xml` | 50 % | `NOM-027` |
