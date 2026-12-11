# Implementation Plan: Reglas del comprobante global (InformacionGlobal)

**Branch**: `feat/rules-global` | **Date**: 2026-12-10 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/001-comprobante-global/spec.md`

## Summary

Agregar la familia `GLOBAL-001` a `GLOBAL-005` para detectar comprobantes globales mal armados:
nodo `InformacionGlobal` faltante, meses incongruentes con la periodicidad, año fuera de rango
respecto a `Fecha`, periodicidad bimestral sin régimen `621` y "PUBLICO EN GENERAL" con un RFC no
genérico. Se implementa como una clase de reglas determinista nueva en `cfdi-core`, con fixtures
firmados con el CSD de prueba del SAT y mensajes ES/EN; CLI y MCP las exponen sin cambios.

## Technical Context

**Language/Version**: Java 25 LTS

**Primary Dependencies**: JAXP/DOM (ya en uso); ninguna dependencia nueva

**Storage**: N/A

**Testing**: JUnit Jupiter + AssertJ; fixtures XML generados y firmados (`FixturesTest`)

**Target Platform**: JVM 25 (CLI y servidor MCP por stdio), sin red

**Project Type**: biblioteca (`cfdi-core`) con CLI y servidor MCP

**Performance Goals**: sin impacto medible; cinco comparaciones de atributos por CFDI

**Constraints**: determinista (sin reloj del sistema), sin red, sin datos reales

**Scale/Scope**: 5 códigos, 1 clase de reglas, 6 fixtures, ~10 archivos tocados

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Cumple | Cómo |
|---|---|---|
| I. Validación determinista | Sí | Reglas en `cfdi-core` sin IA; el año sale de `Fecha`, no del reloj |
| II. Respaldo en fuentes del SAT | Sí | `docs/anexo20/fragmentos/informacion-global.md` cita Anexo 20 y Matriz; diferencias documentadas |
| III. Seguridad y privacidad | Sí | No hay parser nuevo; fixtures con CSD de prueba y receptor genérico o RFC de prueba del SAT |
| IV. Cada hallazgo con su prueba | Sí | Un fixture por código + `GlobalRulesTest`; `CfdiValidatorTest` exige cobertura de todos los códigos |
| V. Contratos estables | Sí | Solo se agregan códigos; `schemaVersion` sigue en `"1"`; mensajes en recursos ES/EN |
| Restricciones técnicas | Sí | Sin dependencias nuevas |
| Flujo de desarrollo | Sí | Rama `feat/rules-global`, PR con `/code-review`, `./mvnw verify` por paso |

Re-evaluación tras el diseño (Phase 1): sin cambios, sin violaciones.

## Project Structure

### Documentation (this feature)

```text
specs/001-comprobante-global/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── findings-global.md
├── checklists/
│   └── requirements.md
└── tasks.md             # /speckit-tasks
```

### Source Code (repository root)

```text
cfdi-core/
├── src/main/java/dev/crisscott/cfdi/
│   ├── CfdiValidator.java                 # llama a GlobalRules; javadoc con GLOBAL-*
│   ├── report/FindingCode.java            # GLOBAL_001..GLOBAL_005
│   └── rules/GlobalRules.java             # NUEVO
├── src/main/resources/dev/crisscott/cfdi/report/
│   ├── messages_es.properties             # mensajes y referencias GLOBAL-*
│   └── messages_en.properties
└── src/test/
    ├── java/dev/crisscott/cfdi/
    │   ├── CfdiValidatorTest.java         # EXPECTED con los fixtures nuevos
    │   ├── fixtures/Cfdis.java            # generador del ingreso global
    │   ├── fixtures/Fixture.java          # 6 fixtures nuevos
    │   ├── rules/AmountRulesTest.java     # GLOBAL_VALIDO en válidos
    │   ├── rules/CatalogRulesTest.java    # GLOBAL_VALIDO en válidos
    │   └── rules/GlobalRulesTest.java     # NUEVO
    └── resources/dev/crisscott/cfdi/fixtures/cfdi/
        ├── valid/global.xml               # NUEVO (generado)
        └── global-00N/*.xml               # NUEVOS (generados)

cfdi-mcp/
└── src/test/java/dev/crisscott/cfdi/mcp/CfdiMcpServerTest.java   # explain_code con GLOBAL-001

docs/
├── anexo20/cobertura.md                   # CFDI40130–40136 y 40146 → Cubierto
└── plan.md                                # T19 marcada al terminar
```

**Structure Decision**: todo el cambio vive en `cfdi-core`, siguiendo el patrón de
`CatalogRules`/`CatalogRulesTest`. El código de `cfdi-cli` y `cfdi-mcp` no cambia (solo se agrega una prueba de MCP): toman los códigos de
`FindingCode`. La tabla de códigos del README se actualiza en T21.

## Complexity Tracking

Sin violaciones de la constitución que justificar.
