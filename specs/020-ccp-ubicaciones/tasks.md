---

description: "Tareas de las ubicaciones de Carta Porte 3.1 (CCP-016 a CCP-028)"
---

# Tasks: Ubicaciones de Carta Porte 3.1 (v0.8)

**Input**: `specs/020-ccp-ubicaciones/`. Fixtures: [research.md](research.md) §2.

## Phase 1: Setup

- [X] T001 Copiar `c_Estaciones` en `cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/c_Estaciones.txt` y registrarlo en `NOTICE`

## Phase 2: Foundational

- [X] T002 [P] Crear `docs/anexo20/fragmentos/carta-porte-ubicaciones.md` y actualizar `docs/anexo20/cobertura-carta-porte.md`
- [X] T003 `CCP_016` a `CCP_028` en `FindingCode.java` con mensajes ES/EN; `CartaPorteUbicacionRules.java` llamada desde `CfdiValidator.java`

## Phase 3: User Story 1 - Ubicaciones (P1)

- [X] T004 [US1] Fixtures `CCP_016` a `CCP_024` y pruebas en `CartaPorteUbicacionRulesTest.java`; reglas según data-model.md (campos `Ubicaciones.Ubicacion`, `Ubicacion.IDUbicacion`, `Ubicacion.NumRegIdTrib`, `Ubicacion.ResidenciaFiscal`, `Ubicacion.NumEstacion`, `Ubicacion.NombreEstacion`, `Ubicacion.NavegacionTrafico`, `Ubicacion.TipoEstacion`, `Ubicacion.DistanciaRecorrida`)

## Phase 4: User Story 2 - Domicilios (P1)

- [X] T005 [US2] Fixtures `CCP_025` a `CCP_028` y pruebas; reglas de `Ubicacion.Domicilio`, `Domicilio.Estado`, `Domicilio.Municipio` y `Domicilio.Localidad`

## Phase 5: Polish

- [X] T006 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
