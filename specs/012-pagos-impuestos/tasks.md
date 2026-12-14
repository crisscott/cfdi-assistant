---

description: "Tareas de impuestos y totales del complemento de pagos (PAGO-024 a PAGO-038)"
---

# Tasks: Impuestos y totales del complemento de pagos (v0.5)

**Input**: `specs/012-pagos-impuestos/`. Fixtures: [research.md](research.md) §2.

## Phase 2: Foundational

- [X] T001 [P] Crear `docs/anexo20/fragmentos/pagos-impuestos.md`
- [X] T002 `PAGO_024` a `PAGO_038` en `cfdi-core/src/main/java/dev/crisscott/cfdi/report/FindingCode.java` con mensajes ES/EN; `PagoTaxRules.java` llamada desde `CfdiValidator.java`; `AmountRules.taxRange` y `TaxRules.rate` con nombres de atributo

## Phase 3: User Story 1 - Impuestos de los documentos relacionados (P1)

- [X] T003 [US1] Fixtures `PAGO_024` a `PAGO_033`; pruebas en `PagoTaxRulesTest.java`
- [X] T004 [US1] Reglas según data-model.md (campos `DoctoRelacionado.ObjetoImpDR`, `ImpuestosDR`, `RetencionDR.TipoFactorDR`, `TrasladoDR.TipoFactorDR`, `TrasladoDR.TasaOCuotaDR`, `RetencionDR.TasaOCuotaDR`, `TrasladoDR.ImporteDR`, `RetencionDR.ImporteDR`)

## Phase 4: User Story 2 - Impuestos del pago (P1)

- [X] T005 [US2] Fixtures `PAGO_034`, `PAGO_035`; pruebas de conversión con `EquivalenciaDR`, retenciones y tasas distintas
- [X] T006 [US2] Reglas según data-model.md (campos `RetencionP.ImpuestoP`, `TrasladoP.ImpuestoP`, `RetencionP.ImporteP`, `TrasladoP.BaseP`, `TrasladoP.ImporteP`, `TrasladoP.TipoFactorP`, `TrasladoP.TasaOCuotaP`)

## Phase 5: User Story 3 - Totales (P1)

- [X] T007 [US3] Fixtures `PAGO_036` a `PAGO_038`; prueba con varios pagos y tipo de cambio
- [X] T008 [US3] Reglas según data-model.md (campo `Totales.Total*`)

## Phase 6: Polish

- [X] T009 `cobertura-pagos.md`, prueba manual del quickstart, `./mvnw verify` y `/code-review`
