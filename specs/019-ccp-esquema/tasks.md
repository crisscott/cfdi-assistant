---

description: "Tareas del esquema y el comprobante de Carta Porte 3.1 (XSD-003, CCP-001 a CCP-015)"
---

# Tasks: Esquema y comprobante de Carta Porte 3.1 (v0.8)

**Input**: `specs/019-ccp-esquema/`. Fixtures: [research.md](research.md) §2.

## Phase 1: Setup

- [X] T001 Incluir `CartaPorte31.xsd` y `catCartaPorte.xsd` en `cfdi-core/src/main/resources/dev/crisscott/cfdi/sat/`; registrarlos en `NOTICE`, `docs/sat-resources.md` y `docs/anexo20/README.md`

## Phase 2: Foundational

- [X] T002 [P] Crear `docs/anexo20/fragmentos/carta-porte-comprobante.md` y `docs/anexo20/cobertura-carta-porte.md`
- [X] T003 `CCP_001` a `CCP_015` en `FindingCode.java` con mensajes ES/EN; `CartaPorteRules.java` llamada desde `CfdiValidator.java`

## Phase 3: User Story 1 - Esquema (P1)

- [X] T004 [US1] `SatResources.java` y `SchemaValidator.java`; fixtures `CARTA_PORTE_VALIDO` y `XSD_003_CCP_SIN_PESO` con `Cfdis.cartaPorte()`; pruebas en `SchemaValidatorTest.java`

## Phase 4: User Story 2 - Comprobante y nodo CartaPorte (P1)

- [X] T005 [US2] Fixtures `CCP_001` a `CCP_015` y pruebas en `CartaPorteRulesTest.java`
- [X] T006 [US2] Reglas según data-model.md (campos `Comprobante.TipoDeComprobante`, `cartaporte31:CartaPorte`, `Comprobante.Moneda`, `Concepto.ObjetoImp`, `Receptor.Rfc`, `Receptor.UsoCFDI`, `Concepto.ClaveProdServ`, `CartaPorte.RegimenesAduaneros`, `RegimenAduaneroCCP.RegimenAduanero`, `CartaPorte.EntradaSalidaMerc`, `CartaPorte.TotalDistRec`, `CartaPorte.UbicacionPoloOrigen`)

## Phase 5: Polish

- [X] T007 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
