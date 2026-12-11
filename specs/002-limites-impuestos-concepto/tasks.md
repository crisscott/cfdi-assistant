---

description: "Tareas para implementar los límites de los impuestos por concepto (IMP-005 e IMP-006)"
---

# Tasks: Límites de los impuestos por concepto

**Input**: Design documents from `specs/002-limites-impuestos-concepto/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/findings-imp.md

**Tests**: obligatorias. La spec (FR-010) y la constitución (principio IV) exigen un fixture y una
prueba por código, más pruebas de borde, en el mismo PR. Dentro de cada historia, la prueba se
escribe antes que la regla y debe fallar primero.

**Organization**: una fase por historia de usuario. Cada historia agrega su código completo
(constante, mensajes, fixture, regla y pruebas) para que `./mvnw verify` quede en verde al
cerrarla: `MessagesTest` exige mensajes para cada `FindingCode` y `CfdiValidatorTest` exige un
fixture que produzca cada código.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: se puede hacer en paralelo (otro archivo, sin depender de tareas pendientes)
- **[Story]**: historia de usuario de la spec (US1, US2)

## Path Conventions

- `core-main` = `cfdi-core/src/main/java/dev/crisscott/cfdi/`
- `core-res` = `cfdi-core/src/main/resources/dev/crisscott/cfdi/report/`
- `core-test` = `cfdi-core/src/test/java/dev/crisscott/cfdi/`
- `fixtures-xml` = `cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/`

---

## Phase 1: Setup

No hay tareas de setup: el módulo, las dependencias y el CI ya existen, y el trabajo va en la
rama `feat/rules-tax-limits`.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: el cálculo del rango compartido y el recorrido de los impuestos de concepto, sin
reportar todavía.

**⚠️ CRITICAL**: ninguna historia empieza antes de cerrar esta fase.

- [X] T001 En core-main `rules/AmountRules.java`, extraer de `conceptoImporte` un ayudante `range(lower, upper)` que arme el texto `inferior – superior` con `toPlainString()`, sin cambiar el comportamiento de `TOTAL-002` (research.md §1, §5)
- [X] T002 En core-main `rules/AmountRules.java`, agregar un ayudante que calcule el rango permitido de un impuesto según data-model.md (`Rango.inferior`, `Rango.superior`, a partir de `ImpuestoConcepto.Base`, `ImpuestoConcepto.TasaOCuota` e `ImpuestoConcepto.Importe`) y devuelva vacío en las condiciones de omisión de data-model.md (`ImpuestoConcepto.TipoFactor` distinto de `Tasa`/`Cuota`, valores ausentes, no numéricos, con exponente o negativos, `Base` cero); `BigDecimal` exacto con `RoundingMode.DOWN` y `RoundingMode.CEILING` (research.md §2, §4)
- [X] T003 Correr `./mvnw verify` y confirmar que no cambia ningún hallazgo ni el formato del reporte de los fixtures existentes (FR-009, SC-003)

**Checkpoint**: el cálculo existe y `TOTAL-002` sigue igual; aún no hay códigos nuevos.

---

## Phase 3: User Story 1 - Traslado de concepto mal calculado (Priority: P1) 🎯 MVP

**Goal**: un `Traslado` de concepto con `Importe` fuera del rango produce `IMP-005`.

**Independent Test**: validar `imp-005/traslado.xml` da inválido con solo `IMP-005`
(`159.99 – 160.01`, encontrado `160.02`); los fixtures válidos no dan `IMP-005`.

### Tests for User Story 1

- [X] T004 [P] [US1] Agregar el fixture `IMP_005_TRASLADO` (`imp-005/traslado.xml`, desde `Cfdis.ingreso()` con `BrokenCfdis.withChanges`: `Traslado` `Importe` `160.02`, `Comprobante/Traslado` `Importe` `232.16`, `Comprobante/Impuestos` `TotalImpuestosTrasladados` `232.16`, `Comprobante` `Total` `1683.06`) en core-test `fixtures/Fixture.java` y generar su XML con `./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true` en fixtures-xml `imp-005/traslado.xml` (research.md §6)
- [X] T005 [US1] En core-test `rules/AmountRulesTest.java`, agregar `IMP_005_TRASLADO` a `brokenFixtures()` con `IMP-005`, ruta `/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[1]/cfdi:Impuestos/cfdi:Traslados/cfdi:Traslado/@Importe`, esperado `159.99 – 160.01` y encontrado `160.02`
- [X] T006 [US1] En core-test `rules/AmountRulesTest.java`, pruebas de borde en memoria para traslados: con `Base="1000.00"` y tasa `0.160000`, `159.99` y `160.01` no dan hallazgo y `159.98` y `160.02` sí; el ejemplo del Anexo 20 (`Base="5776.405975"`: `924.22` y `924.23` pasan, `924.21` y `924.24` no, SC-005); `Base="1000"` sin decimales da rango `159.92 – 160.08`; `TipoFactor="Cuota"` se revisa; `Exento` sin `Importe` no da hallazgo; y las condiciones de omisión de data-model.md (`Base` ausente, `Importe="abc"`, `Importe="1.6E2"`, `Base="0"`) no dan `IMP-005`
- [X] T007 [US1] Agregar `IMP_005_TRASLADO → [IMP_005]` al mapa `EXPECTED` de core-test `CfdiValidatorTest.java`

### Implementation for User Story 1

- [X] T008 [P] [US1] Agregar la constante `IMP_005("IMP-005", Severity.ERROR)` con javadoc en inglés después de `IMP_004` en core-main `report/FindingCode.java` (data-model.md, Hallazgo: `IMP-005`)
- [X] T009 [P] [US1] Agregar `IMP-005.message` y `IMP-005.reference` en español de México en core-res `messages_es.properties` y en inglés en core-res `messages_en.properties`, con `{encontrado}` y `{esperado}` como `TOTAL-002` (referencia: Anexo 20, atributo Importe del Traslado del Concepto)
- [X] T010 [US1] En core-main `rules/AmountRules.java`, recorrer `Concepto/Impuestos/Traslados/Traslado` de cada concepto en `check()` justo después de `TOTAL-002` y reportar `IMP-005` con el ayudante de T002 (ruta `NodePaths.attribute(traslado, "Importe")`, valores de data-model.md, Hallazgo); un hallazgo por impuesto fuera de rango
- [X] T011 [US1] Confirmar que el javadoc de core-main `CfdiValidator.java` ya cubre la regla con `{@code IMP-*}` (no requiere cambio; si alguien lo cambió a una lista por código, agregar `IMP-005`)
- [X] T012 [US1] Correr `./mvnw verify`

**Checkpoint**: US1 completa y entregable por sí sola.

---

## Phase 4: User Story 2 - Retención de concepto mal calculada (Priority: P2)

**Goal**: una `Retencion` de concepto con `Importe` fuera del rango produce `IMP-006`.

**Independent Test**: validar `imp-006/retencion.xml` da inválido con solo `IMP-006`
(`99.99 – 100.01`, encontrado `100.02`).

### Tests for User Story 2

- [ ] T013 [P] [US2] Agregar el fixture `IMP_006_RETENCION` (`imp-006/retencion.xml`, desde `Cfdis.ingresoConRetencion()`: `Retencion` `Importe` `100.02`, `Comprobante/Retencion` `Importe` `100.02`, `Comprobante/Impuestos` `TotalImpuestosRetenidos` `100.02`, `Comprobante` `Total` `1583.02`) en core-test `fixtures/Fixture.java` y generar su XML en fixtures-xml `imp-006/retencion.xml` (research.md §6)
- [ ] T014 [US2] En core-test `rules/AmountRulesTest.java`, agregar `IMP_006_RETENCION` a `brokenFixtures()` con `IMP-006`, ruta `.../cfdi:Concepto[1]/cfdi:Impuestos/cfdi:Retenciones/cfdi:Retencion/@Importe`, esperado `99.99 – 100.01` y encontrado `100.02`; y pruebas de borde en memoria: `99.99` y `100.01` pasan, `99.98` y `100.02` no; una retención `Exento` no da `IMP-006`
- [ ] T015 [US2] Agregar `IMP_006_RETENCION → [IMP_006]` al mapa `EXPECTED` de core-test `CfdiValidatorTest.java`

### Implementation for User Story 2

- [ ] T016 [P] [US2] Agregar `IMP_006("IMP-006", Severity.ERROR)` con javadoc después de `IMP_005` en core-main `report/FindingCode.java` (data-model.md, Hallazgo: `IMP-006`)
- [ ] T017 [P] [US2] Agregar mensaje y referencia de `IMP-006` en core-res `messages_es.properties` (español de México) y core-res `messages_en.properties` (referencia: Anexo 20, atributo Importe de la Retencion del Concepto)
- [ ] T018 [US2] En core-main `rules/AmountRules.java`, recorrer `Concepto/Impuestos/Retenciones/Retencion` y reportar `IMP-006` con el mismo ayudante
- [ ] T019 [US2] Correr `./mvnw verify`

**Checkpoint**: las dos historias funcionan de forma independiente.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [ ] T020 [P] En core-test `rules/AmountRulesTest.java`, probar que un CFDI con dos traslados fuera de rango en conceptos distintos produce dos `IMP-005` con rutas distintas
- [ ] T021 [P] Cambiar `CFDI40180` y `CFDI40186` de "v0.2" a "Cubierto: IMP-005" y "Cubierto: IMP-006", subir "Cubierto" de 26 a 28 y quitar la fila "v0.2" del resumen, que queda en 0, en `docs/anexo20/cobertura.md`
- [ ] T022 [P] Marcar T20 como hecha en `docs/plan.md`
- [ ] T023 [P] Agregar a `cfdi-mcp/src/test/java/dev/crisscott/cfdi/mcp/CfdiMcpServerTest.java` una prueba de `explain_code` con `imp-005` y `lang=es` que devuelva código `IMP-005`, severidad error y mensaje y referencia no vacíos (FR-008)
- [ ] T024 Correr la prueba manual de la CLI de `specs/002-limites-impuestos-concepto/quickstart.md` con `imp-005/traslado.xml` e `imp-006/retencion.xml` y comprobar el código de salida `1` y los valores esperados
- [ ] T025 Correr `./mvnw verify` final y revisar el diff con `/code-review` antes de abrir el PR

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 2)**: bloquea las dos historias.
- **US1, US2 (Phases 3–4)**: dependen solo de la fase 2; no dependen entre sí, pero tocan los
  mismos archivos (`AmountRules.java`, `FindingCode.java`, `Fixture.java`, mensajes,
  `AmountRulesTest.java`, `CfdiValidatorTest.java`), así que se hacen en secuencia.
- **Polish (Phase 5)**: después de las dos historias.

### Within Each User Story

- Fixture y pruebas primero (fallan), luego constante y mensajes, luego la regla, luego `verify`.
- `FindingCode` y los mensajes van juntos: `MessagesTest` falla si hay un código sin mensaje.

### Parallel Opportunities

- Dentro de cada historia: el fixture ([P]) y la constante y los mensajes ([P]) en paralelo.
- T020 a T023 en paralelo.

## Parallel Example: User Story 1

```text
T004 fixture IMP_005_TRASLADO en Fixture.java
T008 constante en FindingCode.java
T009 mensajes en messages_es/en.properties
```

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Fase 2 (cálculo del rango).
2. Fase 3 (US1): los traslados, el caso más frecuente.
3. Validar con `verify` y con el quickstart.

### Incremental Delivery

Las dos historias van en un solo PR (T20 del plan), pero cada fase deja `verify` en verde:

1. `refactor: rango permitido compartido en AmountRules`
2. `feat: IMP-005 importe del traslado de concepto fuera de rango`
3. `feat: IMP-006 importe de la retención de concepto fuera de rango`
4. `docs: cobertura y plan de T20`

## Notes

- Fixtures solo con datos ficticios y el CSD de prueba del SAT (constitución, principio III).
- Los XML de fixtures se generan, no se editan a mano; `FixturesTest` compara.
- La tabla de códigos del README se actualiza en T21, no aquí.
