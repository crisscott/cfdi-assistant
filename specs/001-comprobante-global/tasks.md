---

description: "Tareas para implementar las reglas del comprobante global (GLOBAL-001 a GLOBAL-005)"
---

# Tasks: Reglas del comprobante global (InformacionGlobal)

**Input**: Design documents from `specs/001-comprobante-global/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/findings-global.md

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

---

## Phase 1: Setup

No hay tareas de setup: el módulo, las dependencias y el CI ya existen, y el trabajo va en la
rama `feat/rules-global`.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: la clase de reglas vacía, el generador del ingreso global y su fixture válido, que
usan las tres historias.

**⚠️ CRITICAL**: ninguna historia empieza antes de cerrar esta fase.

- [X] T001 Crear `GlobalRules` con `public List<Finding> check(Element comprobante)` que por ahora devuelve una lista vacía, con javadoc en inglés que remita a `docs/anexo20/fragmentos/informacion-global.md`, en core-main `rules/GlobalRules.java` (patrón de `rules/CatalogRules.java`; research.md §1)
- [X] T002 Llamar a `GlobalRules` en `CfdiValidator.validate` después de `catalogs.check(...)` y agregar `GLOBAL-*` a la lista de reglas de negocio del javadoc, en core-main `CfdiValidator.java`
- [X] T003 [P] Agregar a `Cfdis` un generador `ingresoGlobal(String periodicidad, String meses, String anio)` que parte de `ingreso()`, pone el receptor de data-model.md (Receptor público en general: `Rfc`, `Nombre`) con los valores que exige `CAT-005` (`616`, `S01`, `DomicilioFiscalReceptor` = `LugarExpedicion`) e inserta `cfdi:InformacionGlobal` como primer hijo de `Comprobante` (orden del XSD), en core-test `fixtures/Cfdis.java` (research.md §4)
- [X] T004 Agregar el fixture `GLOBAL_VALIDO` (`valid/global.xml`, `() -> CfdiXml.sign(Cfdis.ingresoGlobal("01", "11", "2026"), TestCsd.EKU9003173C9)`; los demás fixtures globales se firman igual) en core-test `fixtures/Fixture.java` y generar el XML con `./mvnw -pl cfdi-core test -Dtest=FixturesTest -Dcfdi.fixtures.write=true` en fixtures-xml `valid/global.xml`
- [X] T005 Agregar `GLOBAL_VALIDO` a la lista de fixtures válidos de core-test `CfdiValidatorTest.java`, core-test `rules/CatalogRulesTest.java` y core-test `rules/AmountRulesTest.java`
- [X] T006 Crear core-test `rules/GlobalRulesTest.java` con `validFixturesHaveNoFindings` parametrizado sobre los cinco fixtures válidos y un helper que lee un fixture a DOM sin firmar para los casos en memoria
- [X] T007 Correr `./mvnw verify` y confirmar que pasa sin hallazgos nuevos en los fixtures existentes (SC-003)

**Checkpoint**: la base está lista; `GlobalRules` corre en cada validación y no reporta nada.

---

## Phase 3: User Story 1 - Comprobante global sin InformacionGlobal (Priority: P1) 🎯 MVP

**Goal**: un Ingreso a público en general sin el nodo produce `GLOBAL-001`.

**Independent Test**: validar `global-001/sin-nodo.xml` da inválido con solo `GLOBAL-001`;
`valid/global.xml` no da hallazgos `GLOBAL-*`.

### Tests for User Story 1

- [X] T008 [P] [US1] Agregar el fixture `GLOBAL_001_SIN_NODO` (`global-001/sin-nodo.xml`: ingreso con el receptor público en general y sin `InformacionGlobal`; puede reutilizar `genericReceptor` con `Nombre=PUBLICO EN GENERAL`) en core-test `fixtures/Fixture.java` y generar su XML en fixtures-xml `global-001/sin-nodo.xml`
- [X] T009 [US1] En core-test `rules/GlobalRulesTest.java`, probar que `GLOBAL_001_SIN_NODO` produce exactamente `GLOBAL-001` con ruta `/cfdi:Comprobante`, esperado `InformacionGlobal` y encontrado `null` (research.md §3), y que el mismo DOM con `TipoDeComprobante="E"` o con `Nombre` distinto no produce hallazgos
- [X] T010 [US1] Agregar `GLOBAL_001_SIN_NODO → [GLOBAL_001]` al mapa `EXPECTED` de core-test `CfdiValidatorTest.java`

### Implementation for User Story 1

- [X] T011 [P] [US1] Agregar la constante `GLOBAL_001("GLOBAL-001", Severity.ERROR)` con javadoc en inglés al final de core-main `report/FindingCode.java` (data-model.md, Catálogo de códigos: `GLOBAL_001`)
- [X] T012 [P] [US1] Agregar `GLOBAL-001.message` y `GLOBAL-001.reference` en español de México en core-res `messages_es.properties` y en inglés en core-res `messages_en.properties`, con los marcadores `{ruta}`, `{esperado}` y `{encontrado}` (referencia: Anexo 20, nodo InformacionGlobal)
- [X] T013 [US1] Implementar `GLOBAL-001` en core-main `rules/GlobalRules.java` según data-model.md (Catálogo de códigos: `GLOBAL_001`; Entradas: `Comprobante.TipoDeComprobante`, `Receptor.Rfc`, `Receptor.Nombre`; Receptor público en general) con comparación exacta (FR-006)
- [X] T014 [US1] Correr `./mvnw verify`

**Checkpoint**: US1 completa y entregable por sí sola.

---

## Phase 4: User Story 2 - Periodos incongruentes (Priority: P2)

**Goal**: `GLOBAL-002` (meses vs. periodicidad), `GLOBAL-003` (año vs. `Fecha`) y `GLOBAL-004`
(bimestral sin régimen 621).

**Independent Test**: cada fixture `global-002`, `global-003` y `global-004` produce solo su
código; los casos en memoria cubren los límites.

### Tests for User Story 2

- [X] T015 [P] [US2] Agregar los fixtures `GLOBAL_002_MESES` (`ingresoGlobal("04", "14", "2026")`), `GLOBAL_003_ANIO` (`ingresoGlobal("01", "11", "2027")`) y `GLOBAL_004_REGIMEN` (`ingresoGlobal("05", "17", "2026")`, emisor `601`) en core-test `fixtures/Fixture.java` y generar sus XML en fixtures-xml `global-002/meses.xml`, `global-003/anio.xml` y `global-004/regimen.xml` (research.md §4)
- [X] T016 [US2] En core-test `rules/GlobalRulesTest.java`, probar que cada fixture produce exactamente su código con la ruta, el esperado y el encontrado de research.md §3 (`13–18`/`01–12`, `2021–2026`, `621`)
- [X] T017 [US2] En core-test `rules/GlobalRulesTest.java`, probar en memoria: `05`+`03` da `GLOBAL-002` y `GLOBAL-004`; `05`+`13` y `05`+`18` no dan `GLOBAL-002`; `01`+`12` no da `GLOBAL-002`; `Año` `2021` y `2026` no dan `GLOBAL-003` y `2020` sí; `Fecha` o `Año` ilegibles omiten `GLOBAL-003`; con `Fecha` de 2025, `Año` `2020` y `2025` no dan `GLOBAL-003` y `2019` sí (por debajo de 2019 lo rechaza el XSD) (el rango sale de `Fecha`, SC-005); `InformacionGlobal` con un receptor no genérico sigue evaluando `GLOBAL-002` a `GLOBAL-004`. Y las condiciones de omisión de data-model.md (FR-009): `Meses="99"`, `Periodicidad="09"`, `Meses` o `Periodicidad` ausentes no dan `GLOBAL-002`; `Año="2018"` no da `GLOBAL-003`; `05` con `RegimenFiscal="999"` no da `GLOBAL-004`
- [X] T018 [US2] Agregar los tres fixtures con su código al mapa `EXPECTED` de core-test `CfdiValidatorTest.java`

### Implementation for User Story 2

- [X] T019 [P] [US2] Agregar `GLOBAL_002`, `GLOBAL_003` y `GLOBAL_004` (severidad error) con javadoc en core-main `report/FindingCode.java` (data-model.md, Catálogo de códigos: `GLOBAL_002`, `GLOBAL_003`, `GLOBAL_004`)
- [X] T020 [P] [US2] Agregar mensaje y referencia de `GLOBAL-002` a `GLOBAL-004` en core-res `messages_es.properties` (español de México) y core-res `messages_en.properties`; el de `GLOBAL-004` menciona la periodicidad bimestral
- [X] T021 [US2] Implementar `GLOBAL-002`, `GLOBAL-003` y `GLOBAL-004` en core-main `rules/GlobalRules.java` según data-model.md (Catálogo de códigos: `GLOBAL_002`, `GLOBAL_003`, `GLOBAL_004`; Entradas: `Comprobante.Fecha`, `InformacionGlobal.Periodicidad`, `InformacionGlobal.Meses`, `InformacionGlobal.Año`, `Emisor.RegimenFiscal`; Condiciones de omisión); el año sale de `Fecha`, nunca del reloj (FR-003, SC-005)
- [X] T022 [US2] Correr `./mvnw verify`

**Checkpoint**: US1 y US2 funcionan de forma independiente.

---

## Phase 5: User Story 3 - "PUBLICO EN GENERAL" con RFC no genérico (Priority: P3)

**Goal**: `GLOBAL-005` cuando el nombre es "PUBLICO EN GENERAL" y el RFC no es `XAXX010101000`.

**Independent Test**: `global-005/nombre.xml` produce solo `GLOBAL-005` y no `GLOBAL-001`.

### Tests for User Story 3

- [ ] T023 [P] [US3] Agregar el fixture `GLOBAL_005_NOMBRE` (`global-005/nombre.xml`: ingreso con el receptor de prueba `URE180429TM6` y `Nombre=PUBLICO EN GENERAL`) en core-test `fixtures/Fixture.java` y generar su XML en fixtures-xml
- [ ] T024 [US3] En core-test `rules/GlobalRulesTest.java`, probar que `GLOBAL_005_NOMBRE` produce exactamente `GLOBAL-005` (ruta `/cfdi:Comprobante/cfdi:Receptor/@Rfc`, esperado `XAXX010101000`) y que un receptor `XAXX010101000` con otro nombre o `"PÚBLICO EN GENERAL"` con acento no lo produce
- [ ] T025 [US3] Agregar `GLOBAL_005_NOMBRE → [GLOBAL_005]` al mapa `EXPECTED` de core-test `CfdiValidatorTest.java`

### Implementation for User Story 3

- [ ] T026 [P] [US3] Agregar `GLOBAL_005` (severidad error) con javadoc en core-main `report/FindingCode.java` (data-model.md, Catálogo de códigos: `GLOBAL_005`)
- [ ] T027 [P] [US3] Agregar mensaje y referencia de `GLOBAL-005` en core-res `messages_es.properties` (español de México) y core-res `messages_en.properties`
- [ ] T028 [US3] Implementar `GLOBAL-005` en core-main `rules/GlobalRules.java` según data-model.md (Catálogo de códigos: `GLOBAL_005`; Entradas: `Receptor.Rfc`, `Receptor.Nombre`)
- [ ] T029 [US3] Correr `./mvnw verify`

**Checkpoint**: las tres historias funcionan de forma independiente.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [ ] T030 [P] Cambiar `CFDI40130`, `CFDI40132`, `CFDI40134`, `CFDI40135`, `CFDI40136` y `CFDI40146` de "v0.2" a "Cubierto: GLOBAL-00N" y ajustar los conteos del resumen en `docs/anexo20/cobertura.md`
- [ ] T031 [P] Marcar T19 como hecha en `docs/plan.md`
- [ ] T032 Correr la prueba manual de la CLI de `specs/001-comprobante-global/quickstart.md` con `global-001/sin-nodo.xml` y `valid/global.xml`, y comprobar los códigos de salida `1` y `0`
- [ ] T033 [P] Agregar a `cfdi-mcp/src/test/java/dev/crisscott/cfdi/mcp/CfdiMcpServerTest.java` una prueba de `explain_code` con `global-001` y `lang=es` que devuelva código `GLOBAL-001`, severidad error y mensaje y referencia no vacíos (FR-008)
- [ ] T034 Correr `./mvnw verify` final y revisar el diff con `/code-review` antes de abrir el PR

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 2)**: bloquea todas las historias.
- **US1, US2, US3 (Phases 3–5)**: dependen solo de la fase 2; no dependen entre sí, pero tocan
  los mismos archivos (`GlobalRules.java`, `FindingCode.java`, `Fixture.java`, mensajes,
  `CfdiValidatorTest.java`), así que se hacen en secuencia en orden de prioridad.
- **Polish (Phase 6)**: después de las historias que se vayan a entregar.

### Within Each User Story

- Fixture y pruebas primero (fallan), luego constante y mensajes, luego la regla, luego `verify`.
- `FindingCode` y los mensajes van juntos: `MessagesTest` falla si hay un código sin mensaje.

### Parallel Opportunities

- T003 en paralelo con T001–T002 (archivos distintos).
- Dentro de cada historia: el fixture ([P]) y la constante y los mensajes ([P]) en paralelo.
- T030, T031 y T033 en paralelo.

## Parallel Example: User Story 2

```text
T015 fixtures GLOBAL_002/003/004 en Fixture.java
T019 constantes en FindingCode.java
T020 mensajes en messages_es/en.properties
```

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Fase 2 (base).
2. Fase 3 (US1): el caso que más rechaza el SAT.
3. Validar con `verify` y con el quickstart.

### Incremental Delivery

Las tres historias van en un solo PR (T19 del plan), pero cada fase deja `verify` en verde, así
que cada una puede ser un commit propio:

1. `feat: base de las reglas del comprobante global`
2. `feat: GLOBAL-001 comprobante global sin InformacionGlobal`
3. `feat: GLOBAL-002 a GLOBAL-004 periodo del comprobante global`
4. `feat: GLOBAL-005 público en general con RFC no genérico`
5. `docs: cobertura y plan de T19`

## Notes

- Fixtures solo con datos ficticios y el CSD de prueba del SAT (constitución, principio III).
- Los XML de fixtures se generan, no se editan a mano; `FixturesTest` compara.
- La tabla de códigos del README se actualiza en T21, no aquí.
