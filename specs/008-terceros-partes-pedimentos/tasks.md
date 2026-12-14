---

description: "Tareas para terceros, partes y pedimentos (ADUANA-*, TERC-*, TOTAL-011)"
---

# Tasks: Terceros, partes y pedimentos (v0.4)

**Input**: `specs/008-terceros-partes-pedimentos/`. Fixtures: [research.md](research.md) §2.

## Phase 2: Foundational

- [X] T001 [P] Crear `docs/anexo20/fragmentos/terceros-partes-pedimentos.md` (Anexo 20 págs. 79–80; Matriz `CFDI40188`, `40194`, `40195`, `40198`–`40200`, `140223`; catálogos `c_Aduana`, `c_PatenteAduanal`, `c_NumPedimentoAduana`) y registrar los extractos en `NOTICE`
- [X] T002 Agregar `c_Aduana` en `Catalogs.java` y `cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/c_PatenteAduanal.txt`
- [X] T003 Crear `cfdi-core/src/main/java/dev/crisscott/cfdi/rules/ConceptoRules.java`, llamarla desde `CfdiValidator.java`; fixture `CONCEPTOS_DETALLE_VALIDO` y `ConceptoRulesTest.java`

## Phase 3: User Story 1 - Pedimentos (P1)

- [X] T004 [US1] Fixtures `ADUANA_001` a `ADUANA_005`, generados y en `EXPECTED`
- [X] T005 [US1] Pruebas en `ConceptoRulesTest.java` (fixtures; en parte; patrón inválido; `Fecha` ilegible; aduana 85 antes de 2023-01-13)
- [X] T006 [P] [US1] `ADUANA_001`..`ADUANA_005` en `FindingCode.java` y mensajes ES/EN
- [X] T007 [US1] Implementar en `ConceptoRules.java` según data-model.md (campos `InformacionAduanera.NumeroPedimento`, `Comprobante.Fecha`) y `./mvnw verify`

## Phase 4: User Story 2 - Terceros y partes (P2)

- [X] T008 [US2] Fixtures `TERC_001`, `TERC_002` y `TOTAL_011`, generados y en `EXPECTED`
- [X] T009 [US2] Pruebas en `ConceptoRulesTest.java` (RFC del receptor; 616 pasa) y en `AmountRulesTest.java` (parte sin `ValorUnitario`)
- [X] T010 [P] [US2] `TERC_001`, `TERC_002` y `TOTAL_011` en `FindingCode.java` y mensajes ES/EN
- [X] T011 [US2] Implementar en `ConceptoRules.java` (campos `ACuentaTerceros.RfcACuentaTerceros`, `ACuentaTerceros.RegimenFiscalACuentaTerceros`) y en `AmountRules.java` (campo `Parte.Importe`) según data-model.md, y `./mvnw verify`

## Phase 6: Polish

- [X] T012 [P] `cobertura.md`: 7 códigos cubiertos y el resumen
- [X] T013 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
