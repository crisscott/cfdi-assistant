---

description: "Tareas para implementar las reglas de los impuestos del comprobante (IMP-018 a IMP-021, TOTAL-005)"
---

# Tasks: Reglas de los impuestos del comprobante (v0.3)

**Input**: `specs/004-impuestos-comprobante/`

**Tests**: obligatorias (FR-007, constitución IV); la prueba va antes que la regla.

## Path Conventions

- `core-main` = `cfdi-core/src/main/java/dev/crisscott/cfdi/`
- `core-res` = `cfdi-core/src/main/resources/dev/crisscott/cfdi/report/`
- `core-test` = `cfdi-core/src/test/java/dev/crisscott/cfdi/`

Valores de los fixtures: [research.md](research.md) §4.

## Phase 2: Foundational

- [ ] T001 [P] Crear `docs/anexo20/fragmentos/impuestos-comprobante.md` con el Anexo 20 págs. 81–82 (nodo `Impuestos`, `Retencion`, `Traslado`) y las filas `CFDI40206`, `40208`, `40209`, `40210`, `40212`, `40214`, `40218` y `40220` de la Matriz con su columna de validación
- [ ] T002 [P] Agregar `static Document duplicate(Document document, String name)` en core-test `fixtures/BrokenCfdis.java`: copia el último `cfdi:<name>` y lo inserta justo después

## Phase 3: User Story 1 - Totales que faltan (P1)

- [ ] T003 [US1] Fixtures `IMP_018_SIN_TOTAL_RETENIDOS` e `IMP_019_SIN_TOTAL_TRASLADADOS` en core-test `fixtures/Fixture.java`, generados, y en el mapa `EXPECTED` de core-test `CfdiValidatorTest.java`
- [ ] T004 [US1] Pruebas en core-test `rules/TaxRulesTest.java`: los dos fixtures (ruta, esperado y encontrado de research.md §1); solo traslados de concepto `Exento` sin total no da `IMP-019`; sin nodo `Impuestos` no da nada
- [ ] T005 [P] [US1] `IMP_018` e `IMP_019` en core-main `report/FindingCode.java` y mensajes ES/EN en core-res `messages_es.properties` y `messages_en.properties`
- [ ] T006 [US1] Implementar en core-main `rules/TaxRules.java` según data-model.md (campos `Impuestos.TotalImpuestosRetenidos`, `Impuestos.TotalImpuestosTrasladados`, `ConceptoTraslado.TipoFactor`) y correr `./mvnw verify`

## Phase 4: User Story 2 - Renglones repetidos (P2)

- [ ] T007 [US2] Fixtures `IMP_020_RETENCION_REPETIDA` e `IMP_021_TRASLADO_REPETIDO` (con `duplicate`), generados y en `EXPECTED`
- [ ] T008 [US2] Pruebas en core-test `rules/TaxRulesTest.java`: los dos fixtures; IVA `0.160000` y `0.080000` no se repiten; `0.16` y `0.160000` sí; dos `Exento` del mismo impuesto sí; tres repeticiones dan dos hallazgos
- [ ] T009 [P] [US2] `IMP_020` e `IMP_021` en core-main `report/FindingCode.java` y mensajes ES/EN
- [ ] T010 [US2] Implementar en core-main `rules/TaxRules.java` según data-model.md (campos `Retencion.Impuesto`, `Traslado.Impuesto`, `Traslado.TipoFactor`, `Traslado.TasaOCuota`) y correr `./mvnw verify`

## Phase 5: User Story 3 - Decimales (P3)

- [ ] T011 [US3] Fixtures `TOTAL_005_TRASLADO_DECIMALES` y `TOTAL_005_RETENCION_DECIMALES`, generados y en `EXPECTED`; casos en core-test `rules/AmountRulesTest.java` (`brokenFixtures`)
- [ ] T012 [US3] Ampliar `decimals` en core-main `rules/AmountRules.java` según data-model.md (campos `Retencion.Importe`, `Traslado.Base`, `Traslado.Importe`) y correr `./mvnw verify`

## Phase 6: Polish

- [ ] T013 [P] Marcar los 8 códigos como cubiertos y ajustar el resumen en `docs/anexo20/cobertura.md`
- [ ] T014 Prueba manual del quickstart, `./mvnw verify` final y `/code-review`

## Dependencies

Fase 2 antes de las historias; las historias se hacen en orden porque tocan los mismos archivos.
