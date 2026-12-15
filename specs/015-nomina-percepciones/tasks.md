---

description: "Tareas de percepciones, deducciones y otros pagos de nómina (NOM-028 a NOM-044)"
---

# Tasks: Percepciones, deducciones y otros pagos de nómina (v0.6)

**Input**: `specs/015-nomina-percepciones/`. Fixtures: [research.md](research.md) §2.

## Phase 1: Setup

- [X] T001 Crear `docs/anexo20/fragmentos/nomina-percepciones.md` y actualizar `docs/anexo20/cobertura-nomina.md`

## Phase 2: Foundational

- [X] T002 `NOM_028` a `NOM_044` en `FindingCode.java` con mensajes ES/EN; `NominaItemRules.java` llamada desde `CfdiValidator.java`

## Phase 3: User Story 1 - Percepciones (P1)

- [X] T003 [US1] Reglas según data-model.md (`Percepciones.TotalSueldos`, `Percepciones.TotalSeparacionIndemnizacion`, `Percepciones.TotalJubilacionPensionRetiro`, `Percepciones.TotalGravado`, `Percepciones.TotalExento`, `Percepcion.ImporteGravado`, `Percepcion.AccionesOTitulos`, `Percepcion.HorasExtra`, `JubilacionPensionRetiro.TotalUnaExhibicion`, `JubilacionPensionRetiro.TotalParcialidad`); fixtures `NOM_028` a `NOM_034`

## Phase 4: User Story 2 - Deducciones e incapacidades (P1)

- [X] T004 [US2] Reglas según data-model.md (`Incapacidad.ImporteMonetario`, `Deducciones.TotalImpuestosRetenidos`, `Deduccion.Importe`); fixtures `NOM_035` a `NOM_038`

## Phase 5: User Story 3 - Otros pagos (P1)

- [X] T005 [US3] Reglas según data-model.md (`OtroPago.Importe`, `OtroPago.TipoOtroPago`, `CompensacionSaldosAFavor.SaldoAFavor`, `CompensacionSaldosAFavor.Año`); fixtures `NOM_039` a `NOM_044`; `NominaItemRulesTest.java`

## Phase 6: Polish

- [X] T006 Prueba del quickstart, `./mvnw verify` y `/code-review`
