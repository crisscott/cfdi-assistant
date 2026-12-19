---

description: "Tareas de la colonia y el código postal de los domicilios en México (CCE-034, CCE-035, CCP-061 y CCP-062)"
---

# Tasks: Colonia y código postal de los domicilios en México (v0.9)

**Input**: `specs/023-domicilios-codigo-postal/`. Fixtures: [research.md](research.md) §2.

## Phase 1: Setup

- [X] T001 Copiar `c_CodigoPostal` y `c_Colonia` de `catCFDI_V_4_20261204.xls` en `cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/` y registrarlos en `NOTICE`

## Phase 2: Foundational

- [X] T002 [P] Crear `docs/anexo20/fragmentos/domicilios-codigo-postal.md` y actualizar las dos coberturas
- [X] T003 `CCE_034`, `CCE_035`, `CCP_061` y `CCP_062` en `FindingCode.java` con mensajes ES/EN; `PostalCodes.java` con `PostalCodesTest.java`

## Phase 3: User Story 1 - Comercio exterior (P1)

- [X] T004 [US1] Llamar a `PostalCodes` desde `ComercioExteriorPartyRules.mexicanAddress`; fixtures `CCE_034` y `CCE_035` y pruebas en `ComercioExteriorPartyRulesTest.java`

## Phase 4: User Story 2 - Carta Porte (P1)

- [X] T005 [US2] Llamar a `PostalCodes` desde `CartaPorteUbicacionRules.keys`; fixtures `CCP_061` y `CCP_062` y pruebas en `CartaPorteUbicacionRulesTest.java`

## Phase 5: Polish

- [X] T006 Prueba manual del quickstart, `./mvnw verify`, tamaño del jar y `/code-review`
