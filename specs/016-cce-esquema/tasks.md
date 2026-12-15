---

description: "Tareas del esquema y el comprobante de comercio exterior (XSD-003, CCE-001 a CCE-011)"
---

# Tasks: Esquema y comprobante de comercio exterior (v0.7)

**Input**: `specs/016-cce-esquema/`. Fixtures: [research.md](research.md) §2.

## Phase 1: Setup

- [X] T001 Incluir `ComercioExterior20.xsd` y `catComExt.xsd` en `cfdi-core/src/main/resources/dev/crisscott/cfdi/sat/`; registrarlos en `NOTICE`, `docs/sat-resources.md` y `docs/anexo20/README.md`

## Phase 2: Foundational

- [X] T002 [P] Crear `docs/anexo20/fragmentos/comercio-exterior-comprobante.md` y `docs/anexo20/cobertura-comercio-exterior.md`
- [X] T003 `CCE_001` a `CCE_011` en `FindingCode.java` con mensajes ES/EN; `ComercioExteriorRules.java` llamada desde `CfdiValidator.java`

## Phase 3: User Story 1 - Esquema (P1)

- [X] T004 [US1] `SatResources.java` y `SchemaValidator.java`; fixtures `COMERCIO_EXTERIOR_VALIDO` y `XSD_003_CCE_SIN_TOTAL_USD`; complemento válido en `BrokenCfdis.withComercioExterior`; pruebas en `SchemaValidatorTest.java`

## Phase 4: User Story 2 - Comprobante y complemento (P1)

- [X] T005 [US2] Fixtures `CCE_001` a `CCE_011` y pruebas en `ComercioExteriorRulesTest.java`
- [X] T006 [US2] Reglas según data-model.md (campos `Comprobante.TipoDeComprobante`, `Comprobante.InformacionGlobal`, `Concepto.ACuentaTerceros`, `Concepto.CuentaPredial`, `Receptor.Rfc`, `Concepto.ObjetoImp`, `cce20:ComercioExterior`, `ComercioExterior.MotivoTraslado`, `ComercioExterior.NumCertificadoOrigen`, `ComercioExterior.NumeroExportadorConfiable`, `ComercioExterior.Incoterm`)

## Phase 5: Polish

- [X] T007 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
