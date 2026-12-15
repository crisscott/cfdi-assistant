---

description: "Tareas de datos, emisor y receptor de nómina (NOM-012 a NOM-027)"
---

# Tasks: Datos, emisor y receptor de nómina (v0.6)

**Input**: `specs/014-nomina-datos/`. Fixtures: [research.md](research.md) §2.

## Phase 1: Setup

- [X] T001 Crear `docs/anexo20/fragmentos/nomina-datos.md` y actualizar `docs/anexo20/cobertura-nomina.md`

## Phase 2: Foundational

- [X] T002 `NOM_012` a `NOM_027` en `FindingCode.java` con mensajes ES/EN; `NominaDataRules.java` llamada desde `CfdiValidator.java`; `Catalogs.ESTADOS_MEX`

## Phase 3: User Story 1 - Datos generales (P1)

- [X] T003 [US1] Reglas según data-model.md (`Nomina.TotalPercepciones`, `Nomina.TotalDeducciones`, `Nomina.TotalOtrosPagos`, `Nomina.TipoNomina`, `Nomina.FechaInicialPago`); fixtures `NOM_012` a `NOM_016`

## Phase 4: User Story 2 - Emisor (P1)

- [X] T004 [US2] Reglas según data-model.md (`Emisor.RegistroPatronal`, `EntidadSNCF.MontoRecursoPropio`); fixtures `NOM_017` a `NOM_020`

## Phase 5: User Story 3 - Receptor (P1)

- [X] T005 [US3] Reglas según data-model.md (`Receptor.FechaInicioRelLaboral`, `Receptor.Antigüedad`, `Receptor.TipoRegimen`, `Receptor.CuentaBancaria`, `Receptor.ClaveEntFed`, `SubContratacion.PorcentajeTiempo`); fixtures `NOM_021` a `NOM_027`; `NominaDataRulesTest.java`

## Phase 6: Polish

- [X] T006 Prueba del quickstart, `./mvnw verify` y `/code-review`
