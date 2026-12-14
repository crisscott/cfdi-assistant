---

description: "Tareas del esquema de pagos y del comprobante de pago (XSD-003, PAGO-001 a PAGO-007)"
---

# Tasks: Esquema del complemento de pagos y comprobante de pago (v0.5)

**Input**: `specs/010-pagos-esquema/`. Fixtures: [research.md](research.md) §3.

## Phase 1: Setup

- [X] T001 Copiar `Pagos20.xsd` y `catPagos.xsd` oficiales a `cfdi-core/src/main/resources/dev/crisscott/cfdi/sat/sitio_internet/cfd/` y registrarlos en `docs/sat-resources.md` y `NOTICE`
- [X] T002 [P] Crear `docs/anexo20/fragmentos/pagos-comprobante.md`, `docs/anexo20/cobertura-pagos.md` y la sección de pagos de `docs/anexo20/README.md`
- [X] T003 [P] Builder `Cfdis.pago()` y helpers `pagoChild`, `pagoElement`, `withPagoChanges` y `withPagos` en `cfdi-core/src/test/java/dev/crisscott/cfdi/fixtures/`; fixture `PAGO_VALIDO`

## Phase 3: User Story 1 - Esquema (P1)

- [X] T004 [US1] Fixture `XSD_003_PAGO_SIN_FECHA`; pruebas en `SchemaValidatorTest.java` (ruta, atributo inválido, elemento desconocido, sin `XSD-002`)
- [X] T005 [US1] Compilar `Pagos20.xsd` en `SatResources.java`; `XSD-003` en `SchemaValidator.java` y `FindingCode.java`, con mensajes ES/EN

## Phase 4: User Story 2 - Comprobante de pago (P1)

- [X] T006 [US2] Fixtures `PAGO_001` a `PAGO_007` en `EXPECTED`; `PagosRulesTest.java`
- [X] T007 [US2] `PagosRules.java` según data-model.md (campos `Comprobante.TipoDeComprobante`, `Comprobante.Exportacion`, `Comprobante.Moneda`, `Comprobante.Total`, `Comprobante.CondicionesDePago`, `Comprobante.Descuento`, `Comprobante.TipoCambio`, `Receptor.UsoCFDI`, `Concepto.*`), `PAGO_001` a `PAGO_007` con mensajes ES/EN y llamada en `CfdiValidator.java`

## Phase 6: Polish

- [X] T008 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
