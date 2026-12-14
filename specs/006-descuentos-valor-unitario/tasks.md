---

description: "Tareas para descuentos y ValorUnitario (TOTAL-006 a TOTAL-010)"
---

# Tasks: Descuentos y ValorUnitario (v0.3)

**Input**: `specs/006-descuentos-valor-unitario/`. Fixtures: [research.md](research.md) §2.

## Phase 2: Foundational

- [ ] T001 [P] Crear `docs/anexo20/fragmentos/descuentos-valor-unitario.md` (Anexo 20 págs. 71, 76 y 80; Matriz `CFDI40110`, `40166`, `40168`, `40169`, `40197`)
- [ ] T002 Agregar `BrokenCfdis.withChild` en `cfdi-core/src/test/java/dev/crisscott/cfdi/fixtures/BrokenCfdis.java`

## Phase 3: User Story 1 - Descuentos (P1)

- [ ] T003 [US1] Fixtures `TOTAL_006` a `TOTAL_008` en `Fixture.java`, generados y en `EXPECTED` de `CfdiValidatorTest.java`
- [ ] T004 [US1] Pruebas en `AmountRulesTest.java` (fixtures; igual por valor pasa; XSD rechaza → se omite)
- [ ] T005 [P] [US1] `TOTAL_006`..`TOTAL_008` en `FindingCode.java` y mensajes ES/EN
- [ ] T006 [US1] Implementar en `AmountRules.java` según data-model.md (campos `Comprobante.Descuento`, `Concepto.Descuento`) y `./mvnw verify`

## Phase 4: User Story 2 - ValorUnitario (P2)

- [ ] T007 [US2] Fixtures `TOTAL_009` y `TOTAL_010`, generados y en `EXPECTED`
- [ ] T008 [US2] Pruebas en `AmountRulesTest.java` (T y P con precio 0 pasan; `Parte` sin `ValorUnitario` pasa)
- [ ] T009 [P] [US2] `TOTAL_009` y `TOTAL_010` en `FindingCode.java` y mensajes ES/EN
- [ ] T010 [US2] Implementar en `AmountRules.java` según data-model.md (campos `Comprobante.TipoDeComprobante`, `Concepto.ValorUnitario`, `Parte.ValorUnitario`) y `./mvnw verify`

## Phase 6: Polish

- [ ] T011 [P] `cobertura.md`: 5 códigos cubiertos y el resumen
- [ ] T012 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
