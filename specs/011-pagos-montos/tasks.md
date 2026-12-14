---

description: "Tareas de montos, monedas y cuentas del complemento de pagos (PAGO-008 a PAGO-023)"
---

# Tasks: Montos, monedas y cuentas del complemento de pagos (v0.5)

**Input**: `specs/011-pagos-montos/`. Fixtures: [research.md](research.md) §2.

## Phase 2: Foundational

- [X] T001 [P] Crear `docs/anexo20/fragmentos/pagos-montos.md` y registrar los patrones de `c_FormaPago` en `NOTICE`
- [X] T002 `PAGO_008` a `PAGO_023` en `cfdi-core/src/main/java/dev/crisscott/cfdi/report/FindingCode.java` con mensajes ES/EN; `PagoRules.java` llamada desde `CfdiValidator.java`

## Phase 3: User Story 1 - Montos y saldos (P1)

- [X] T003 [US1] Fixtures `PAGO_012`, `013`, `014`, `017`, `018`; pruebas en `PagoRulesTest.java` (varios pagos, USD, monedas mezcladas, saldo negativo, valores rechazados por el esquema)
- [X] T004 [US1] Reglas según data-model.md (campos `Pago.Monto`, `DoctoRelacionado.ImpSaldoAnt`, `DoctoRelacionado.ImpPagado`, `DoctoRelacionado.ImpSaldoInsoluto`, `Totales.MontoTotalPagos`)

## Phase 4: User Story 2 - Monedas (P1)

- [X] T005 [US2] Fixtures `PAGO_009`, `010`, `011`, `015`, `016`; pruebas de `TipoCambioP`
- [X] T006 [US2] Reglas según data-model.md (campos `Pago.MonedaP`, `DoctoRelacionado.MonedaDR`)

## Phase 5: User Story 3 - Forma de pago y cuentas (P2)

- [X] T007 [US3] Fixtures `PAGO_008`, `019` a `023`; pruebas de cuentas por forma de pago
- [X] T008 [US3] Reglas según data-model.md (campos `Pago.FormaDePagoP`, `Pago.CtaOrdenante`, `Pago.CtaBeneficiario`, `Pago.RfcEmisorCtaOrd`, `Pago.TipoCadPago`)

## Phase 6: Polish

- [X] T009 `cobertura-pagos.md`, prueba manual del quickstart, `./mvnw verify` y `/code-review`
