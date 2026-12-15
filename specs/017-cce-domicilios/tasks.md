---

description: "Tareas del emisor, el receptor y los destinatarios de comercio exterior (CCE-012 a CCE-021)"
---

# Tasks: Emisor, receptor y destinatarios de comercio exterior (v0.7)

**Input**: `specs/017-cce-domicilios/`. Fixtures: [research.md](research.md) §2.

## Phase 1: Setup

- [X] T001 Generar `c_Municipio.txt` y `c_Localidad.txt` desde `catCFDI_V_4_20261204.xls` en `cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/`; estados de USA y CAN en `Catalogs.java`; registrarlos en `NOTICE`

## Phase 2: Foundational

- [X] T002 [P] Crear `docs/anexo20/fragmentos/comercio-exterior-domicilios.md`; actualizar `docs/anexo20/cobertura-comercio-exterior.md`
- [X] T003 `CCE_012` a `CCE_021` en `FindingCode.java` con mensajes ES/EN; `ComercioExteriorPartyRules.java` llamada desde `CfdiValidator.java`

## Phase 3: User Story 1 - Emisor (P1)

- [X] T004 [US1] Fixtures `CCE_012` a `CCE_016` y pruebas en `ComercioExteriorPartyRulesTest.java`

## Phase 4: User Story 2 - Receptor, destinatarios y propietarios (P1)

- [X] T005 [US2] Fixtures `CCE_017` a `CCE_021` (con `BrokenCfdis.withDestinatarios`) y pruebas
- [X] T006 [US2] Reglas según data-model.md (campos `cce20:Emisor.Curp`, `cce20:Emisor/Domicilio.Pais`, `Domicilio.Estado`, `Domicilio.Municipio`, `Domicilio.Localidad`, `cce20:Receptor.NumRegIdTrib`, `NumRegIdTrib`, `Domicilio.CodigoPostal`, `cce20:Destinatario`)

## Phase 5: Polish

- [X] T007 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
