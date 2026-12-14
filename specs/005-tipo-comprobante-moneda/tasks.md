---

description: "Tareas para las reglas por tipo de comprobante y moneda (TIPO-001 a TIPO-005, MONEDA-001 a MONEDA-004)"
---

# Tasks: Reglas por tipo de comprobante y moneda (v0.3)

**Input**: `specs/005-tipo-comprobante-moneda/`. Valores de fixtures: [research.md](research.md) §3.

**Tests**: obligatorias; la prueba va antes que la regla.

## Phase 2: Foundational

- [ ] T001 [P] Crear `docs/anexo20/fragmentos/tipo-comprobante-moneda.md` (Anexo 20 págs. 71–73: `FormaPago`, `SubTotal`, `Descuento`, `Moneda`, `TipoDeComprobante`, `MetodoPago`; Matriz `CFDI40103`, `40108`, `40109`, `40111`, `40114`–`40117`, `40125`, `40201`)
- [ ] T002 Agregar `Cfdis.traslado()` y el fixture `TRASLADO_VALIDO` (`valid/traslado.xml`) en `cfdi-core/src/test/java/dev/crisscott/cfdi/fixtures/`; limitar `TOTAL-001` a I, E y N en `cfdi-core/src/main/java/dev/crisscott/cfdi/rules/AmountRules.java` según data-model.md (campo `Comprobante.TipoDeComprobante`)
- [ ] T003 Crear `cfdi-core/src/main/java/dev/crisscott/cfdi/rules/ComprobanteRules.java` vacía, llamarla desde `CfdiValidator.java` y crear `ComprobanteRulesTest.java` con los fixtures válidos

## Phase 3: User Story 1 - T y P (P1)

- [ ] T004 [US1] Fixtures `TIPO_001` a `TIPO_005` en `Fixture.java`, generados y en `EXPECTED` de `CfdiValidatorTest.java`
- [ ] T005 [US1] Pruebas en `ComprobanteRulesTest.java` (fixtures; N con `FormaPago` da `TIPO-001` y con `MetodoPago` no da nada; `SubTotal` `0.00` pasa; tipo fuera de catálogo se omite) y en `AmountRulesTest.java` (`TOTAL-001` no aplica a T)
- [ ] T006 [P] [US1] `TIPO_001`..`TIPO_005` en `FindingCode.java` y mensajes ES/EN
- [ ] T007 [US1] Implementar en `ComprobanteRules.java` según data-model.md (campos `Comprobante.TipoDeComprobante`, `Comprobante.FormaPago`, `Comprobante.MetodoPago`, `Comprobante.SubTotal`, `Comprobante.Impuestos`, `Concepto.Descuento`) y `./mvnw verify`

## Phase 4: User Story 2 - TipoCambio (P2)

- [ ] T008 [US2] Fixtures `MONEDA_001` a `MONEDA_004`, generados y en `EXPECTED`
- [ ] T009 [US2] Pruebas en `ComprobanteRulesTest.java` (fixtures; MXN con `1.000000` pasa; `+17.5` y `17.` fallan el patrón; `abc` se omite; USD con 17.5 pasa)
- [ ] T010 [P] [US2] `MONEDA_001`..`MONEDA_004` en `FindingCode.java` y mensajes ES/EN
- [ ] T011 [US2] Implementar en `ComprobanteRules.java` según data-model.md (campos `Comprobante.Moneda`, `Comprobante.TipoCambio`) y `./mvnw verify`

## Phase 6: Polish

- [ ] T012 [P] `cobertura.md`: 9 códigos cubiertos y el resumen
- [ ] T013 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
