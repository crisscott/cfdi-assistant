---

description: "Tareas para las reglas por ClaveProdServ (PROD-001, PROD-002)"
---

# Tasks: Reglas por ClaveProdServ (v0.4)

**Input**: `specs/009-clave-prod-serv/`. Fixtures: [research.md](research.md) §2.

## Phase 2: Foundational

- [ ] T001 [P] Crear `docs/anexo20/fragmentos/clave-prod-serv.md` (Anexo 20 pág. 76; Matriz `CFDI40163`, `40164`, `140228`; extracto de `c_ClaveProdServ`) y registrar el extracto en `NOTICE`
- [ ] T002 Agregar las claves en `cfdi-core/src/main/java/dev/crisscott/cfdi/rules/Catalogs.java`

## Phase 3: User Story 1 - IVA (P1)

- [ ] T003 [US1] Fixture `PROD_001`, generado y en `EXPECTED`; pruebas en `ConceptoRulesTest.java` (IVA exento cumple; T no aplica)
- [ ] T004 [US1] `PROD_001` en `FindingCode.java`, mensajes ES/EN e implementación en `ConceptoRules.java` según data-model.md (campos `Concepto.ClaveProdServ`, `Concepto.Traslado.Impuesto`, `Comprobante.TipoDeComprobante`)

## Phase 4: User Story 2 - Hidrocarburos (P2)

- [ ] T005 [US2] Fixture `PROD_002`, generado y en `EXPECTED`; pruebas (con complemento pasa; espacios; T no aplica)
- [ ] T006 [US2] `PROD_002` en `FindingCode.java`, mensajes ES/EN e implementación según data-model.md (campos `Concepto.ClaveProdServ`, `Concepto.ComplementoConcepto`)

## Phase 6: Polish

- [ ] T007 [P] `cobertura.md`: `CFDI40164` y `CFDI140228` cubiertos, `CFDI40163` "No aplica", resumen sin candidatos
- [ ] T008 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
