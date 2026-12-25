---

description: "Tareas de la revisión del mes (MES-001 a MES-006)"
---

# Tasks: Revisión del mes

**Input**: `specs/027-revision-del-mes/`. `./mvnw verify` después de cada fase.

`core` = `cfdi-core/src/main/java/dev/crisscott/cfdi/month/`; `test` = la misma ruta en `cfdi-core/src/test/java/`.

## Phase 1: Base

- [ ] T001 [P] Crear `docs/anexo20/fragmentos/pagos-saldos.md` con el texto de `IdDocumento`, `MonedaDR`, `NumParcialidad`, `ImpSaldoAnt`, `ImpPagado` e `ImpSaldoInsoluto` de `Pagos20.xsd`, y el de la relación 04 en `c_TipoRelacion` (FR-008)
- [ ] T002 [P] Generador de carpetas ficticias en `test/MonthFixtures.java`: facturas PPD, complementos, notas de crédito y sustituciones
- [ ] T003 `core/InvoiceFiles.java` con la lista segura que hoy está en `InvoiceFolder.java`, que pasa a usarla; pruebas de enlaces, subcarpetas y archivos grandes (FR-002)
- [ ] T004 `core/MonthDocument.java` y `core/MonthDocumentReader.java`, con pruebas de XML dañado, esquema inválido, sin timbre y otra versión

## Phase 2: User Story 1 - Saldos (P1)

- [ ] T005 [US1] Pruebas en `test/MonthReviewerTest.java`: sin pagos, pago parcial, pagada, corte de mes, emitidas y recibidas, otra moneda (FR-003 a FR-006)
- [ ] T006 [US1] Pruebas de copias, sustituciones, notas de crédito, parcialidades previas faltantes, comprobantes ajenos y RFC ambiguo
- [ ] T007 [US1] `core/MonthReview.java` y `core/MonthReviewer.java` hasta pasar T005 y T006
- [ ] T008 [US1] `core/MonthReviewJson.java` según el contrato, con prueba de orden estable al cambiar nombres y orden de archivos (FR-010, FR-011, FR-013)
- [ ] T009 [US1] `MonthCommand.java` y `MonthTextReport.java` en `cfdi-cli`, con textos ES/EN y pruebas de los códigos de salida 0 y 2 (FR-001, FR-012)

## Phase 3: User Story 2 - Complementos que no cuadran (P1)

- [ ] T010 [US2] Un caso por código, de `MES-001` a `MES-005`, y una carpeta correcta sin hallazgos (FR-007, SC-002)
- [ ] T011 [US2] `core/MonthCode.java`, `core/MonthMessages.java` y sus textos ES/EN, con prueba de que ningún código carece de mensaje o referencia
- [ ] T012 [US2] Reglas en `MonthReviewer.java`, con el alcance por mes de FR-008a; código de salida 1 en la CLI

## Phase 4: User Story 4 - Agente (P2)

- [ ] T013 [US4] `review_month` en `Tools.java` y `CfdiMcpServer.java`, con límite de 200 y prueba de igualdad con la CLI (SC-004, FR-015)
- [ ] T014 [US4] `explain_code` acepta `MES-*`

## Phase 5: Cierre

- [ ] T015 Prueba de que la revisión no abre conexiones (FR-014) y de que los reportes de una factura no cambian (FR-009, SC-005)
- [ ] T016 Medir 1,000 comprobantes y anotar el resultado (SC-003)
- [ ] T017 README en ES y EN, con la advertencia de privacidad y la de canceladas
- [ ] T018 Quickstart, `./mvnw verify` y `/code-review`
- [ ] T019 Mostrar un reporte ficticio a dos contadores (SC-006, lo hace Cristopher)

## Phase 6: User Story 3 - Complementos tardíos (P2, bloqueada)

- [ ] T020 [US3] Enmienda a la constitución para admitir leyes y RMF, en su propio PR
- [ ] T021 [US3] Fragmento oficial de la regla 2.7.1.32 en su versión vigente
- [ ] T022 [US3] `MES-006` con pruebas del día 5, del día 6 y de varios pagos

## Orden

Fase 1 → 2 → 3 → 4 → 5. La fase 6 puede entrar después sin cambiar las demás. Al terminar la fase 3 ya hay algo útil en la terminal.
