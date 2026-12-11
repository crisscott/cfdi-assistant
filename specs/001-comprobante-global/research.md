# Research: Reglas del comprobante global

No hay `NEEDS CLARIFICATION` en el contexto técnico: el stack, las fuentes y las decisiones de
dominio ya están fijados en la constitución, en la spec v0.2 (§3.2, §9) y en
`docs/anexo20/fragmentos/informacion-global.md`. Esta investigación registra las decisiones de
diseño que salen de revisar el código actual.

## 1. Dónde viven las reglas

- **Decision**: clase nueva `GlobalRules` en `dev.crisscott.cfdi.rules`, con la misma forma que
  `CatalogRules` (`List<Finding> check(Element comprobante)`), invocada por `CfdiValidator`
  después de `catalogs.check(...)`.
- **Rationale**: la spec v0.2 §3.2 pide una clase propia; cada familia de códigos tiene su clase
  y su prueba, y el orden de los hallazgos en el reporte queda estable (los nuevos al final).
- **Alternatives considered**: agregarlas a `CatalogRules`. Se descarta porque mezcla dos
  familias de códigos y hace crecer una clase que ya cubre cinco reglas.

## 2. Fuente del "año en curso" (`GLOBAL-003`)

- **Decision**: el año se toma de los 4 primeros caracteres de `Comprobante/@Fecha`; el rango
  válido es `[añoFecha − 5, añoFecha]`. Si `Fecha` o `Año` no son enteros legibles, la regla se
  omite.
- **Rationale**: el Anexo 20 dice que se considera el registrado en `Fecha`; así el resultado no
  depende del reloj (SC-005). El límite de 5 ejercicios sale de `CFDI40136` (decisión 5).
- **Alternatives considered**: usar `Year.now()`. Se descarta: el mismo CFDI daría resultados
  distintos según el día.

## 3. Ruta y valores de cada hallazgo

- **Decision**:

  | Código | Ruta | `esperado` | `encontrado` |
  |---|---|---|---|
  | `GLOBAL-001` | `/cfdi:Comprobante` | `InformacionGlobal` | `null` |
  | `GLOBAL-002` | `…/cfdi:InformacionGlobal/@Meses` | `13 – 18` o `01 – 12` | valor de `Meses` |
  | `GLOBAL-003` | `…/cfdi:InformacionGlobal/@Año` | `<añoFecha−5> – <añoFecha>` | valor de `Año` |
  | `GLOBAL-004` | `/cfdi:Comprobante/cfdi:Emisor/@RegimenFiscal` | `621` | régimen del emisor |
  | `GLOBAL-005` | `/cfdi:Comprobante/cfdi:Receptor/@Rfc` | `XAXX010101000` | RFC del receptor |

- **Rationale**: se marca el atributo que el usuario tiene que corregir. En `GLOBAL-004` el
  error se puede corregir cambiando la periodicidad o el régimen; se marca el régimen porque es
  el atributo que nombran el Anexo 20 y `CFDI40132`, y el mensaje menciona la periodicidad. Los
  rangos usan el mismo formato `inferior–superior` que `TOTAL-002`.
- **Alternatives considered**: marcar `@Periodicidad` en `GLOBAL-004`. Se descarta para no
  desviarse del texto del SAT.

## 4. Fixtures firmados con el CSD de prueba

- **Decision**: un generador nuevo en `Cfdis` para un ingreso global: receptor
  `XAXX010101000` / `PUBLICO EN GENERAL` con los valores que exige `CAT-005`
  (`616`, `S01`, domicilio = `LugarExpedicion`) y un nodo `InformacionGlobal` insertado como
  primer hijo de `Comprobante` (orden del XSD). Fixtures:

  | Fixture | Cambio | Hallazgos esperados |
  |---|---|---|
  | `GLOBAL_VALIDO` | `Periodicidad=01`, `Meses=11`, `Año=2026` | ninguno |
  | `GLOBAL_001_SIN_NODO` | receptor público en general sin el nodo | `GLOBAL-001` |
  | `GLOBAL_002_MESES` | `Periodicidad=04`, `Meses=14` | `GLOBAL-002` |
  | `GLOBAL_003_ANIO` | `Año=2027` con `Fecha` de 2026 | `GLOBAL-003` |
  | `GLOBAL_004_REGIMEN` | `Periodicidad=05`, `Meses=17`, emisor `601` | `GLOBAL-004` |
  | `GLOBAL_005_NOMBRE` | receptor no genérico con `Nombre=PUBLICO EN GENERAL` | `GLOBAL-005` |

- **Rationale**: el CSD de prueba `EKU9003173C9` es de persona moral; el régimen `621` solo
  aplica a personas físicas (`CAT-003`), así que no puede existir un fixture firmado válido con
  periodicidad bimestral. Por eso `GLOBAL-004` usa `Meses=17` (válido para `05`) y produce solo
  su código, y `GLOBAL-002` usa periodicidad `04` para no disparar `GLOBAL-004`. Los casos que no
  necesitan firma (bimestral válido, límites del año, `Fecha` ilegible) se prueban en
  `GlobalRulesTest` modificando el DOM de un fixture, sin firmar.
- **Alternatives considered**: generar un CSD ficticio de persona física. Se descarta: la
  constitución pide solo CSD de prueba del SAT.

## 5. Archivos que se actualizan con los códigos nuevos

- **Decision**: `FindingCode` (5 constantes), `messages_es.properties` y
  `messages_en.properties`, `CfdiValidator` (javadoc y llamada), `CfdiValidatorTest` (mapa
  `EXPECTED`), `Fixture` y los XML generados, y `docs/anexo20/cobertura.md` (6 filas de "v0.2"
  a "Cubierto" y el resumen). `MessagesTest`, `everyFindingCodeIsProducedByAFixtureOrTheSizeLimit`
  y `explain_code` del MCP toman los códigos de `FindingCode.values()` sin cambios.
- **Rationale**: la cobertura pide actualizar los estados en el mismo PR. La tabla de códigos del
  README se actualiza en T21 (release v0.2.0), como dice `docs/plan.md`.
- **Alternatives considered**: ninguna.
