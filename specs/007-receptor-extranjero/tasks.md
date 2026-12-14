---

description: "Tareas para receptor extranjero y comercio exterior (EXT-001 a EXT-008)"
---

# Tasks: Receptor extranjero y comercio exterior (v0.4)

**Input**: `specs/007-receptor-extranjero/`. Fixtures: [research.md](research.md) §2.

## Phase 2: Foundational

- [X] T001 [P] Crear `docs/anexo20/fragmentos/receptor-extranjero.md` (Anexo 20 págs. 73 y 75; Matriz `CFDI40122`, `40151`–`40156`, `40222`; extracto de `c_Pais`) y registrar el extracto en `NOTICE`
- [X] T002 Agregar el receptor extranjero, `BrokenCfdis.withComercioExterior` y `EXTRANJERO_VALIDO` en `cfdi-core/src/test/java/dev/crisscott/cfdi/fixtures/`
- [X] T003 Crear `cfdi-core/src/main/java/dev/crisscott/cfdi/rules/ForeignRules.java` vacía, llamarla desde `CfdiValidator.java` y crear `ForeignRulesTest.java`

## Phase 3: User Story 1 - Receptor (P1)

- [X] T004 [US1] Fixtures `EXT_001` a `EXT_006`, generados y en `EXPECTED` de `CfdiValidatorTest.java`
- [X] T005 [US1] Pruebas en `ForeignRulesTest.java` (fixtures; espacios; sin receptor; país sin patrón; CAN)
- [X] T006 [P] [US1] `EXT_001`..`EXT_006` en `FindingCode.java` y mensajes ES/EN
- [X] T007 [US1] Implementar en `ForeignRules.java` según data-model.md (campos `Receptor.Rfc`, `Receptor.ResidenciaFiscal`, `Receptor.NumRegIdTrib`, `Comprobante.ComercioExterior`) y `./mvnw verify`

## Phase 4: User Story 2 - Exportación (P2)

- [X] T008 [US2] Fixtures `EXT_007` y `EXT_008`, generados y en `EXPECTED`
- [X] T009 [US2] Pruebas en `ForeignRulesTest.java` (`03` con complemento; `04` sin regla; versión 1.1)
- [X] T010 [P] [US2] `EXT_007` y `EXT_008` en `FindingCode.java` y mensajes ES/EN
- [X] T011 [US2] Implementar en `ForeignRules.java` según data-model.md (campos `Comprobante.Exportacion`, `Comprobante.ComercioExterior`) y `./mvnw verify`

## Phase 6: Polish

- [X] T012 [P] `cobertura.md`: 8 códigos cubiertos, `CFDI140224` y `CFDI140225` a "Fuera de alcance" (dependen de la marca de retención de la lista de RFC del SAT) y el resumen
- [X] T013 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
