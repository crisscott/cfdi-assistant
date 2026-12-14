---

description: "Tareas del esquema y el comprobante de nómina (XSD-003, NOM-001 a NOM-011)"
---

# Tasks: Esquema y comprobante de nómina (v0.6)

**Input**: `specs/013-nomina-esquema/`. Fixtures: [research.md](research.md) §2.

## Phase 1: Setup

- [X] T001 Incluir `nomina12.xsd` y `catNomina.xsd` en `cfdi-core/src/main/resources/dev/crisscott/cfdi/sat/`; registrarlos en `NOTICE`, `docs/sat-resources.md` y `docs/anexo20/README.md`

## Phase 2: Foundational

- [X] T002 [P] Crear `docs/anexo20/fragmentos/nomina-comprobante.md` y `docs/anexo20/cobertura-nomina.md`
- [X] T003 `NOM_001` a `NOM_011` en `FindingCode.java` con mensajes ES/EN; `NominaRules.java` llamada desde `CfdiValidator.java`

## Phase 3: User Story 1 - Esquema (P1)

- [X] T004 [US1] `SatResources.java` y `SchemaValidator.java`; fixtures `NOMINA_VALIDO` y `XSD_003_NOMINA_SIN_CURP`; pruebas en `SchemaValidatorTest.java`

## Phase 4: User Story 2 - Comprobante de nómina (P1)

- [X] T005 [US2] Fixtures `NOM_001` a `NOM_011` y pruebas en `NominaRulesTest.java`
- [X] T006 [US2] Reglas según data-model.md (campos `Comprobante.TipoDeComprobante`, `Comprobante.Moneda`, `Comprobante.Exportacion`, `Comprobante.InformacionGlobal`, `Emisor.FacAtrAdquirente`, `Emisor.Rfc`, `Receptor.Rfc`, `Receptor.RegimenFiscalReceptor`, `Receptor.UsoCFDI`, `Concepto`, `Concepto.ValorUnitario`, `Concepto.Importe`, `Concepto.Descuento`)

## Phase 5: Polish

- [X] T007 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
