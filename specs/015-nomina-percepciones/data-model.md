# Data Model: Percepciones, deducciones y otros pagos de nómina (v0.6)

| Campo | Regla |
|---|---|
| `Percepciones.TotalSueldos` | existe con sueldos; = Σ gravado + exento de los sueldos |
| `Percepciones.TotalSeparacionIndemnizacion` | existe con 022/023/025 (y el nodo `SeparacionIndemnizacion`); = Σ de esos tipos |
| `Percepciones.TotalJubilacionPensionRetiro` | existe con 039/044 (y el nodo `JubilacionPensionRetiro`), si no, no; = Σ de esos tipos |
| `Percepciones.TotalGravado`, `Percepciones.TotalExento` | Σ `ImporteGravado`, Σ `ImporteExento`; su suma = Σ de los tres totales por tipo |
| `Percepcion.ImporteGravado` | más `ImporteExento` > 0 |
| `Percepcion.AccionesOTitulos`, `Percepcion.HorasExtra` | solo y siempre con 045 y 019 |
| `JubilacionPensionRetiro.TotalUnaExhibicion` | con 039; excluye `TotalParcialidad` y `MontoDiario` |
| `JubilacionPensionRetiro.TotalParcialidad` | con 044; pide `MontoDiario`; excluye `TotalUnaExhibicion` |
| `Incapacidad.ImporteMonetario` | Σ = percepciones 014 y = deducciones 006; ambas piden `Incapacidades` |
| `Deducciones.TotalImpuestosRetenidos` | = Σ deducciones 002; sin ellas, no existe |
| `Deduccion.Importe` | > 0 |
| `OtroPago.Importe` | > 0 salvo 002; en 002, ≤ `SubsidioCausado` |
| `OtroPago.TipoOtroPago` | 002 pide `SubsidioAlEmpleo`, 004 `CompensacionSaldosAFavor`; régimen 02 ⇒ 002 salvo 007/008; otro régimen ⇒ sin 002/007/008 |
| `CompensacionSaldosAFavor.SaldoAFavor` | ≥ `RemanenteSalFav` |
| `CompensacionSaldosAFavor.Año` | año de `FechaPago` − 1, o el mismo en diciembre |
