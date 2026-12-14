---

description: "Tareas para implementar las reglas de los impuestos por concepto (IMP-007 a IMP-017)"
---

# Tasks: Reglas de los impuestos por concepto (v0.3)

**Input**: Design documents from `specs/003-reglas-impuestos-concepto/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/findings-imp.md

**Tests**: obligatorias. La spec (FR-011) y la constitución (principio IV) exigen un fixture y una
prueba por código, en el mismo PR. Dentro de cada historia, la prueba se escribe antes que la
regla y debe fallar primero.

**Organization**: una fase por historia de usuario. Cada historia agrega sus códigos completos
(constante, mensajes, fixture, regla y pruebas) para que `./mvnw verify` quede en verde al
cerrarla: `MessagesTest` exige mensajes para cada `FindingCode` y `CfdiValidatorTest` exige un
fixture que produzca cada código.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: se puede hacer en paralelo (otro archivo, sin depender de tareas pendientes)
- **[Story]**: historia de usuario de la spec (US1, US2, US3)

## Path Conventions

- `core-main` = `cfdi-core/src/main/java/dev/crisscott/cfdi/`
- `core-res` = `cfdi-core/src/main/resources/dev/crisscott/cfdi/report/`
- `core-test` = `cfdi-core/src/test/java/dev/crisscott/cfdi/`
- `fixtures-xml` = `cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/`

## Valores base de los fixtures

`Cfdis.ingreso()`: concepto 1 con traslado IVA `Tasa` `0.160000` (`Base` 1000.00, `Importe`
160.00); concepto 2 con traslado IVA (`Base` 450.90, `Importe` 72.14); traslado del comprobante
`Base` 1450.90, `Importe` 232.14; `TotalImpuestosTrasladados` 232.14; `SubTotal` 1501.00;
`Descuento` 50.10; `Total` 1683.04. `Cfdis.ingresoConRetencion()` agrega al concepto 1 una
retención ISR `Tasa` `0.100000` (`Base` 1000.00, `Importe` 100.00); `Total` 1583.04.
`Cfdis.egreso()`: un concepto con traslado IVA (`Base` 100.00, `Importe` 16.00); traslado del
comprobante igual; `Total` 116.00.

Cuando un cambio rompe una suma, el fixture ajusta el comprobante para que solo aparezca el
código bajo prueba ("ajuste A": `Comprobante/Traslado` `Base` 450.90 e `Importe` 72.14,
`TotalImpuestosTrasladados` 72.14 y `Total` 1523.04, que es 1501.00 − 50.10 + 72.14).

---

## Phase 1: Setup

No hay tareas de setup: el módulo, las dependencias y el CI ya existen, y el trabajo va en la
rama `feat/rules-concept-taxes`.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: fragmentos del SAT, la clase de reglas vacía y los ayudantes de fixtures que usan
las tres historias.

**⚠️ CRITICAL**: ninguna historia empieza antes de cerrar esta fase.

- [X] T001 [P] Crear `docs/anexo20/fragmentos/objeto-impuesto.md` con el texto del Anexo 20 (pág. 76: `ObjetoImp` y nodo `Impuestos`), la Guía de llenado (págs. 25–26), las filas `CFDI40171`, `40172`, `40173`, `140226` y `140227` de la Matriz con su columna de validación, y las descripciones de `c_ObjetoImp`; anotar que manda la Matriz para `04`–`08` (research.md §8)
- [X] T002 [P] Ampliar `docs/anexo20/fragmentos/impuestos-concepto.md` con `TipoFactor` y `TasaOCuota` de traslados y retenciones (Anexo 20 págs. 77–78), las filas `CFDI40177`, `40178`, `40179`, `40184`, `40185` y `40219` de la Matriz y la hoja `c_TasaOCuota` de `catCFDI_V_4_20261204.xls` (research.md §8)
- [X] T003 Crear core-main `rules/TaxRules.java` con `public List<Finding> check(Element comprobante)` que devuelve una lista vacía, con javadoc en inglés que remita a los dos fragmentos, y llamarla en core-main `CfdiValidator.java` después de `AmountRules` y antes de `CatalogRules` (research.md §1)
- [X] T004 [P] En core-test `fixtures/BrokenCfdis.java`: que un valor `null` en `withChanges` quite el atributo, y agregar `static Document without(Document document, String... names)` que quita la primera aparición de cada elemento `cfdi:` y devuelve el documento sin firmar (research.md §7)
- [X] T005 Crear core-test `rules/TaxRulesTest.java` con `validFixturesHaveNoFindings` parametrizado sobre los fixtures válidos (`INGRESO_VALIDO`, `EGRESO_VALIDO`, `INGRESO_CON_RETENCION_VALIDO`, `RECEPTOR_RFC_GENERICO_VALIDO`, `GLOBAL_VALIDO`) y un ayudante que lee un fixture a DOM y cambia atributos del primer nodo dado (patrón de `taxFindings` en `AmountRulesTest`)
- [X] T006 Correr `./mvnw verify` y confirmar que no cambia ningún hallazgo de los fixtures existentes (FR-011, SC-002)

**Checkpoint**: `TaxRules` corre en cada validación y no reporta nada.

---

## Phase 3: User Story 1 - ObjetoImp contra el nodo Impuestos (Priority: P1) 🎯 MVP

**Goal**: `IMP-007` a `IMP-011` según la tabla "Reglas de ObjetoImp" de data-model.md.

**Independent Test**: cada fixture `imp-007` a `imp-011` produce solo su código.

### Tests for User Story 1

- [X] T007 [P] [US1] Agregar a core-test `fixtures/Fixture.java` y generar en fixtures-xml (con `./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true`):
  - `IMP_007_SIN_IMPUESTOS` (`imp-007/sin-impuestos.xml`): `without(Cfdis.ingreso(), "Impuestos")` (quita el del concepto 1) + ajuste A
  - `IMP_008_OBJETO_IMP` (`imp-008/objeto-imp.xml`): `Concepto` `ObjetoImp` `01`
  - `IMP_009_IMPUESTOS_VACIO` (`imp-009/impuestos-vacio.xml`): `without(Cfdis.ingreso(), "Traslados")` + ajuste A
  - `IMP_010_OBJETO_IMP_06` (`imp-010/objeto-imp-06.xml`): `Concepto` `ObjetoImp` `06`
  - `IMP_011_OBJETO_IMP_07` (`imp-011/objeto-imp-07.xml`): `Concepto` `ObjetoImp` `07` (da dos `IMP-011`: el IVA y la falta de IEPS)
- [X] T008 [US1] En core-test `rules/TaxRulesTest.java`, probar que cada fixture de T007 produce exactamente sus hallazgos con la ruta, el esperado y el encontrado de research.md §6
- [X] T009 [US1] En core-test `rules/TaxRulesTest.java`, pruebas en memoria según data-model.md (Reglas de ObjetoImp; `Concepto.ObjetoImp`, `Concepto.Impuestos`, `Impuesto.Impuesto`): `03`, `04` y `05` con nodo dan `IMP-008`; `06` y `08` con solo una retención ISR no dan nada y con IEPS dan `IMP-010`; `07` con traslado IEPS y retención ISR no da nada; `07` sin nodo da un `IMP-011` (no `IMP-007`); `01` sin nodo no da nada; `IMP-009` con cualquier `ObjetoImp`; valores con espacios; y condiciones de omisión (`ObjetoImp="09"`, `Impuesto="004"`)
- [X] T010 [US1] Agregar los cinco fixtures al mapa `EXPECTED` de core-test `CfdiValidatorTest.java` (`IMP_011_OBJETO_IMP_07 → [IMP_011, IMP_011]`)

### Implementation for User Story 1

- [X] T011 [P] [US1] Agregar `IMP_007` a `IMP_011` (severidad error) con javadoc en inglés después de `IMP_006` en core-main `report/FindingCode.java` (research.md §2)
- [X] T012 [P] [US1] Agregar mensaje y referencia de `IMP-007` a `IMP-011` en core-res `messages_es.properties` (español de México) y core-res `messages_en.properties`, citando el Anexo 20 o la Matriz con su código `CFDI…`
- [X] T013 [US1] Implementar `IMP-007` a `IMP-011` en core-main `rules/TaxRules.java` según data-model.md (Reglas de ObjetoImp, Condiciones de omisión; campos `Concepto.ObjetoImp`, `Concepto.Impuestos`, `Impuesto.Impuesto` e `Impuesto.nodo`: solo traslados y retenciones de `Concepto/Impuestos`, nunca de `Parte`) y research.md §6
- [X] T014 [US1] Correr `./mvnw verify`

**Checkpoint**: US1 completa y entregable por sí sola.

---

## Phase 4: User Story 2 - Traslados exentos y retenciones (Priority: P2)

**Goal**: `IMP-012` a `IMP-014` según la tabla "Reglas de TipoFactor" de data-model.md.

**Independent Test**: cada fixture `imp-012` a `imp-014` produce solo su código.

### Tests for User Story 2

- [X] T015 [P] [US2] Agregar a core-test `fixtures/Fixture.java` y generar en fixtures-xml:
  - `IMP_012_EXENTO` (`imp-012/exento-con-importe.xml`): `Traslado` `TipoFactor` `Exento` (conserva `TasaOCuota` e `Importe`) + ajuste A
  - `IMP_013_SIN_IMPORTE` (`imp-013/tasa-sin-importe.xml`): `Traslado` `Importe` `null` + `Comprobante/Traslado` `Importe` 72.14, `TotalImpuestosTrasladados` 72.14 y `Total` 1523.04
  - `IMP_014_RETENCION_EXENTO` (`imp-014/retencion-exento.xml`): desde `Cfdis.ingresoConRetencion()`, `Retencion` `TipoFactor` `Exento`
- [X] T016 [US2] En core-test `rules/TaxRulesTest.java`, probar los tres fixtures (ruta, esperado y encontrado de research.md §6) y en memoria según data-model.md (Reglas de TipoFactor; `Impuesto.TipoFactor`, `Impuesto.TasaOCuota`, `Impuesto.Importe`): `Exento` sin `TasaOCuota` ni `Importe` no da nada; `Exento` con solo `TasaOCuota` da `IMP-012`; `Cuota` sin `TasaOCuota` da `IMP-013`; `TipoFactor="Otro"` no da nada; `ObjetoImp="01"` con un traslado `Exento` que trae `Importe` da `IMP-008` e `IMP-012` juntos (spec, casos límite); retención `Exento` sin `TasaOCuota` ni `Importe` da solo `IMP-014`, sin hallazgo por los atributos que faltan (los reporta el XSD; SC-003)
- [X] T017 [US2] Agregar los tres fixtures al mapa `EXPECTED` de core-test `CfdiValidatorTest.java`

### Implementation for User Story 2

- [X] T018 [P] [US2] Agregar `IMP_012` a `IMP_014` con javadoc en core-main `report/FindingCode.java`
- [X] T019 [P] [US2] Agregar mensaje y referencia de `IMP-012` a `IMP-014` en core-res `messages_es.properties` y core-res `messages_en.properties`
- [X] T020 [US2] Implementar `IMP-012` a `IMP-014` en core-main `rules/TaxRules.java` según data-model.md (Reglas de TipoFactor; campos `Impuesto.TipoFactor`, `Impuesto.TasaOCuota` e `Impuesto.Importe`)
- [X] T021 [US2] Correr `./mvnw verify`

**Checkpoint**: US1 y US2 funcionan de forma independiente.

---

## Phase 5: User Story 3 - TasaOCuota fuera del catálogo (Priority: P3)

**Goal**: `IMP-015` a `IMP-017` con el catálogo `c_TasaOCuota`.

**Independent Test**: cada fixture `imp-015` a `imp-017` produce sus códigos; las tasas de los
fixtures válidos pasan.

### Tests for User Story 3

- [X] T022 [P] [US3] Agregar a core-test `fixtures/Fixture.java` y generar en fixtures-xml:
  - `IMP_015_TASA` (`imp-015/tasa.xml`): `Traslado` `TasaOCuota` `0.150000` e `Importe` 150.00 + ajuste A
  - `IMP_016_RETENCION_TASA` (`imp-016/retencion-tasa.xml`): desde `Cfdis.ingresoConRetencion()`, `Retencion` `TasaOCuota` `0.400000` e `Importe` 400.00, `Comprobante/Retencion` `Importe` 400.00, `TotalImpuestosRetenidos` 400.00 y `Total` 1283.04
  - `IMP_017_TASA_COMPROBANTE` (`imp-017/tasa-comprobante.xml`): desde `Cfdis.egreso()`, `Traslado` y `Comprobante/Traslado` con `TasaOCuota` `0.150000` e `Importe` 15.00, `TotalImpuestosTrasladados` 15.00 y `Total` 115.00 (da `IMP-015` e `IMP-017`: la tasa del comprobante no puede diferir de la de sus conceptos sin provocar `IMP-001`)
- [X] T023 [US3] En core-test `rules/TaxRulesTest.java`, probar los tres fixtures (esperado `0.000000, 0.160000, 0.080000` para IVA de traslado y `0.000000 – 0.350000` para ISR de retención) y en memoria según data-model.md (Regla de TasaOCuota; `TasaOCuota.*`, `Comprobante.Fecha`): IVA `0.16` sin ceros pasa; IVA de retención `0.106667` pasa (rango) y `0.170000` da `IMP-016` (spec US3, escenario 2); ISR de traslado da `IMP-015`; IEPS `Tasa` `0.030000` de retención da `IMP-016` (solo traslado); IEPS `Cuota` `72.160500` pasa y `72.160501` no, con `Fecha` de 2026; IEPS `Cuota` con `Fecha` de 2025 se omite; `Fecha` ilegible se omite; `TasaOCuota` ausente o con exponente se omite
- [X] T024 [US3] Agregar los tres fixtures al mapa `EXPECTED` de core-test `CfdiValidatorTest.java` (`IMP_017_TASA_COMPROBANTE → [IMP_015, IMP_017]`)

### Implementation for User Story 3

- [X] T025 [US3] Copiar las 19 filas de la hoja `c_TasaOCuota` a core-main `rules/Catalogs.java` según data-model.md (Catálogo c_TasaOCuota: `TasaOCuota.range`, `min`, `max`, `impuesto`, `factor`, `traslado`, `retencion`, `from`, `to`), con el comentario de origen `catCFDI_V_4_20261204.xls` y las fechas convertidas de serie de Excel (research.md §3)
- [X] T026 [P] [US3] Agregar `IMP_015` a `IMP_017` con javadoc en core-main `report/FindingCode.java`
- [X] T027 [P] [US3] Agregar mensaje y referencia de `IMP-015` a `IMP-017` en core-res `messages_es.properties` y core-res `messages_en.properties`
- [X] T028 [US3] Implementar `IMP-015` a `IMP-017` en core-main `rules/TaxRules.java` según data-model.md (Regla de TasaOCuota, Condiciones de omisión; campos `Impuesto.TasaOCuota`, `Comprobante.Fecha`, `Impuesto.nodo` y `TasaOCuota.*`) y research.md §4; `IMP-017` solo recorre `Comprobante/Impuestos/Traslados/Traslado`
- [X] T029 [US3] Correr `./mvnw verify`

**Checkpoint**: las tres historias funcionan de forma independiente.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [X] T030 [P] Cambiar los 11 códigos (`CFDI40171`–`40173`, `40177`–`40179`, `40184`, `40185`, `40219`, `140226`, `140227`) de "Candidato" a "Cubierto: IMP-0NN", ajustar el resumen (Cubierto 28 → 39, Candidato 53 → 42) y quitar el grupo cubierto de la lista de candidatos de v0.3 en `docs/anexo20/cobertura.md`
- [X] T031 [P] Agregar a `NOTICE` el extracto de la hoja `c_TasaOCuota` de `catCFDI_V_4_20261204.xls` (origen, fecha de descarga, SHA-256 y ubicación en `Catalogs.java`) y revisar si los catálogos ya copiados en `Catalogs` también deben figurar
- [X] T032 [P] Agregar a `cfdi-mcp/src/test/java/dev/crisscott/cfdi/mcp/CfdiMcpServerTest.java` una prueba de `explain_code` con `imp-007` y `lang=es` (FR-011)
- [X] T033 Revisar que el ejemplo de specs/003-reglas-impuestos-concepto/contracts/findings-imp.md use los nombres de campo de core-main `report/ReportJson.java` y correr la prueba manual de la CLI de `specs/003-reglas-impuestos-concepto/quickstart.md` con `imp-008/objeto-imp.xml` e `imp-015/tasa.xml`
- [ ] T034 Correr `./mvnw verify` final y revisar el diff con `/code-review` antes de abrir el PR

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 2)**: bloquea las tres historias. T001 y T002 respaldan las reglas
  (constitución, principio II): sin fragmento no se implementa.
- **US1, US2, US3 (Phases 3–5)**: dependen solo de la fase 2; no dependen entre sí, pero tocan
  los mismos archivos (`TaxRules.java`, `FindingCode.java`, `Fixture.java`, mensajes,
  `TaxRulesTest.java`, `CfdiValidatorTest.java`), así que se hacen en secuencia.
- **Polish (Phase 6)**: después de las tres historias.

### Within Each User Story

- Fixtures y pruebas primero (fallan), luego constantes y mensajes, luego la regla, luego
  `verify`.

### Parallel Opportunities

- T001, T002 y T004 en paralelo.
- Dentro de cada historia: los fixtures ([P]) y las constantes y mensajes ([P]) en paralelo.
- T030, T031 y T032 en paralelo.

## Parallel Example: User Story 1

```text
T007 fixtures IMP_007..IMP_011 en Fixture.java
T011 constantes en FindingCode.java
T012 mensajes en messages_es/en.properties
```

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Fase 2 (fragmentos, clase y ayudantes).
2. Fase 3 (US1): `ObjetoImp`, el error más común del grupo.
3. Validar con `verify` y con el quickstart.

### Incremental Delivery

Las tres historias van en un solo PR, pero cada fase deja `verify` en verde:

1. `docs: fragmentos de ObjetoImp, TipoFactor y TasaOCuota`
2. `feat: base de TaxRules y ayudantes de fixtures`
3. `feat: IMP-007 a IMP-011 ObjetoImp contra el nodo Impuestos`
4. `feat: IMP-012 a IMP-014 traslados exentos y retenciones`
5. `feat: IMP-015 a IMP-017 TasaOCuota contra c_TasaOCuota`
6. `docs: cobertura y NOTICE de la spec 003`

## Notes

- Fixtures solo con datos ficticios y el CSD de prueba del SAT (constitución, principio III).
- Los XML de fixtures se generan, no se editan a mano; `FixturesTest` compara.
- Los valores de los fixtures salen de las reglas actuales de importes (`IMP-001` a `IMP-004`,
  `TOTAL-004`). Si `CfdiValidatorTest` muestra otro código, se ajusta el fixture y se anota el
  cambio en esta tarea, sin tocar la regla.
- La tabla de códigos del README se actualiza en la release de v0.3, no aquí.
