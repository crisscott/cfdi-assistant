---

description: "Tareas de las mercancías de comercio exterior (CCE-022 a CCE-033)"
---

# Tasks: Mercancías de comercio exterior (v0.7)

**Input**: `specs/018-cce-mercancias/`. Fixtures: [research.md](research.md) §2.

## Phase 1: Setup

- [X] T001 Crear `docs/anexo20/fragmentos/comercio-exterior-mercancias.md`; actualizar `docs/anexo20/cobertura-comercio-exterior.md` y `docs/anexo20/README.md`

## Phase 2: Foundational

- [X] T002 `CCE_022` a `CCE_033` en `FindingCode.java` con mensajes ES/EN; `ComercioExteriorMercanciaRules.java` llamada desde `CfdiValidator.java`

## Phase 3: User Story 1 - Conceptos y mercancías (P1)

- [X] T003 [US1] Fixtures `CCE_022` a `CCE_026` y pruebas en `ComercioExteriorMercanciaRulesTest.java`

## Phase 4: User Story 2 - Importes y datos aduaneros (P1)

- [X] T004 [US2] Fixtures `CCE_027` a `CCE_033` y pruebas
- [X] T005 [US2] Reglas según data-model.md

## Phase 5: Polish

- [X] T006 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
