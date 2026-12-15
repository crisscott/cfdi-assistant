# Research: Percepciones, deducciones y otros pagos de nómina (v0.6)

## 1. Decisiones

- **Totales por tipo**: se comparan solo cuando el total existe; su ausencia es `NOM-031`.
- **`NOM69`**: solo puede fallar junto con `NOM73` o `NOM74`, así que `nom-029` da ambos.
- **Jubilación**: 039 o `TotalUnaExhibicion` piden una exhibición; 044 o `TotalParcialidad`, pago
  en parcialidades. Se revisan por separado y se quitan los hallazgos repetidos.
- **Incapacidades**: la suma de las percepciones 014 (gravado más exento) y la de las deducciones
  006 se comparan, cada una, con la suma de `ImporteMonetario`.
- **Año de la compensación**: el anterior al de `FechaPago`, o el mismo si `FechaPago` es de
  diciembre.
- **Subsidio (`NOM101`, `NOM108`)**: fuera de alcance; los montos de la Matriz son de antes del
  cambio del decreto del subsidio para el empleo.
- **Fixtures previos**: `nom-012` quita los otros pagos de un asalariado, así que también da
  `NOM-043`.

## 2. Fixtures

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `nom-028/importe-gravado.xml` | sueldo gravado 9400.00 | `NOM-028` (2) |
| `nom-029/total-gravado.xml` | TotalGravado 9400.00 | `NOM-028`, `NOM-029` |
| `nom-030/percepcion-en-cero.xml` | percepción 038 en cero | `NOM-030` |
| `nom-031/total-jubilacion.xml` | TotalJubilacionPensionRetiro sin 039/044 | `NOM-031` |
| `nom-032/monto-diario.xml` | jubilación con TotalUnaExhibicion y MontoDiario | `NOM-031`, `NOM-032` |
| `nom-033/acciones.xml` | AccionesOTitulos en 001 | `NOM-033` |
| `nom-034/horas-extra.xml` | HorasExtra en 001 | `NOM-034` |
| `nom-035/sin-incapacidades.xml` | deducción 006 sin incapacidades | `NOM-035` |
| `nom-036/importe-incapacidad.xml` | 006 de 300.00, incapacidad de 200.00 | `NOM-036` |
| `nom-037/impuestos-retenidos.xml` | ISR de 1100.00 | `NOM-037` |
| `nom-038/deduccion-en-cero.xml` | deducción en cero | `NOM-038` |
| `nom-039/sin-subsidio.xml` | 002 sin SubsidioAlEmpleo | `NOM-039` |
| `nom-040/otro-pago-en-cero.xml` | otro pago 999 en cero | `NOM-040` |
| `nom-041/saldo-a-favor.xml` | saldo menor que el remanente | `NOM-041` |
| `nom-042/anio-compensacion.xml` | compensación de 2026 en noviembre | `NOM-042` |
| `nom-043/regimen-subsidio.xml` | régimen 03 con 002 | `NOM-043` |
| `nom-044/subsidio-pagado.xml` | subsidio 10.00 con causado 5.00 | `NOM-044` |
