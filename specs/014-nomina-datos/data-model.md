# Data Model: Datos, emisor y receptor de nómina (v0.6)

| Campo | Regla |
|---|---|
| `Nomina.TotalPercepciones` | con `TotalOtrosPagos`, al menos uno; sin `Percepciones`, no existe; con él, Σ `TotalSueldos + TotalSeparacionIndemnizacion + TotalJubilacionPensionRetiro` |
| `Nomina.TotalDeducciones` | sin `Deducciones`, no existe; con él, `TotalOtrasDeducciones + TotalImpuestosRetenidos` |
| `Nomina.TotalOtrosPagos` | con `OtrosPagos`, existe y es Σ `OtroPago/@Importe` |
| `Nomina.TipoNomina` | O ⇒ PeriodicidadPago ≠ 99; E ⇒ 99 |
| `Nomina.FechaInicialPago` | ≤ `FechaFinalPago` |
| `Emisor.RegistroPatronal` | TipoContrato 01–08 ⇒ existe; 09+ ⇒ no existe; si existe, Receptor con NumSeguridadSocial, FechaInicioRelLaboral, Antigüedad, RiesgoPuesto, SalarioDiarioIntegrado |
| `EntidadSNCF.MontoRecursoPropio` | solo con OrigenRecurso IM (y obligatorio); < TotalPercepciones + TotalOtrosPagos |
| `Receptor.FechaInicioRelLaboral` | ≤ `FechaFinalPago` |
| `Receptor.Antigüedad` | ≤ tiempo transcurrido (ver research.md) |
| `Receptor.TipoRegimen` | contrato 01–08 ⇒ 02, 03, 04; 09+ ⇒ 05–99 |
| `Receptor.CuentaBancaria` | 10, 11, 16 o 18 dígitos; 18 ⇒ sin Banco; otros ⇒ con Banco |
| `Receptor.ClaveEntFed` | estado de c_Estado con país MEX |
| `SubContratacion.PorcentajeTiempo` | Σ = 100 |
