# Implementation Plan: Límites de los impuestos por concepto

**Branch**: `feat/rules-tax-limits` | **Date**: 2026-12-11 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/002-limites-impuestos-concepto/spec.md`

## Summary

Agregar `IMP-005` (traslado de concepto) e `IMP-006` (retención de concepto) para detectar un
`Importe` de impuesto fuera del rango que el Anexo 20 permite para `Base × TasaOCuota`. Se
implementa dentro de `AmountRules`, junto a `TOTAL-002` (que ya calcula un rango con la misma
técnica) y a `IMP-001` a `IMP-004`. Llega con fixtures firmados con el CSD de prueba del SAT,
pruebas de borde y mensajes ES/EN; CLI y MCP las exponen sin cambios.

## Technical Context

**Language/Version**: Java 25 LTS

**Primary Dependencies**: JAXP/DOM y `java.math.BigDecimal` (ya en uso); ninguna dependencia nueva

**Storage**: N/A

**Testing**: JUnit Jupiter + AssertJ; fixtures XML generados y firmados (`FixturesTest`)

**Target Platform**: JVM 25 (CLI y servidor MCP por stdio), sin red

**Project Type**: biblioteca (`cfdi-core`) con CLI y servidor MCP

**Performance Goals**: sin impacto medible; un cálculo por impuesto de concepto

**Constraints**: determinista, aritmética decimal exacta (sin `double`), sin red, sin datos reales

**Scale/Scope**: 2 códigos, 1 clase de reglas modificada, 2 fixtures, ~9 archivos tocados

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Cumple | Cómo |
|---|---|---|
| I. Validación determinista | Sí | Regla aritmética en `cfdi-core`, sin IA ni reloj |
| II. Respaldo en fuentes del SAT | Sí | `docs/anexo20/fragmentos/impuestos-concepto.md` cita Anexo 20 (págs. 77–78) y Matriz (`CFDI40180`, `CFDI40186`) |
| III. Seguridad y privacidad | Sí | No hay parser nuevo; fixtures derivados de los existentes, con datos ficticios y CSD de prueba |
| IV. Cada hallazgo con su prueba | Sí | Un fixture por código + pruebas de borde en `AmountRulesTest`; `CfdiValidatorTest` exige cobertura de todos los códigos |
| V. Contratos estables | Sí | Solo se agregan códigos; `schemaVersion` sigue en `"1"`; mensajes en recursos ES/EN |
| Restricciones técnicas | Sí | Sin dependencias nuevas |
| Flujo de desarrollo | Sí | Rama `feat/rules-tax-limits`, PR con `/code-review`, `./mvnw verify` por paso |

Re-evaluación tras el diseño (Phase 1): sin cambios, sin violaciones.

## Project Structure

### Documentation (this feature)

```text
specs/002-limites-impuestos-concepto/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── findings-imp.md
├── checklists/
│   └── requirements.md
└── tasks.md             # /speckit-tasks
```

### Source Code (repository root)

```text
cfdi-core/
├── src/main/java/dev/crisscott/cfdi/
│   ├── CfdiValidator.java                 # solo javadoc (IMP-005, IMP-006)
│   ├── report/FindingCode.java            # IMP_005, IMP_006
│   └── rules/AmountRules.java             # límites por impuesto de concepto
├── src/main/resources/dev/crisscott/cfdi/report/
│   ├── messages_es.properties             # mensajes y referencias IMP-005/006
│   └── messages_en.properties
└── src/test/
    ├── java/dev/crisscott/cfdi/
    │   ├── CfdiValidatorTest.java         # EXPECTED con los fixtures nuevos
    │   ├── fixtures/Fixture.java          # IMP_005_TRASLADO, IMP_006_RETENCION
    │   └── rules/AmountRulesTest.java     # pruebas de borde
    └── resources/dev/crisscott/cfdi/fixtures/cfdi/
        ├── imp-005/traslado.xml           # NUEVO (generado)
        └── imp-006/retencion.xml          # NUEVO (generado)

cfdi-mcp/src/test/java/dev/crisscott/cfdi/mcp/CfdiMcpServerTest.java   # explain_code IMP-005
docs/anexo20/cobertura.md                  # CFDI40180 y CFDI40186 → Cubierto
docs/plan.md                               # T20 [x]
```

**Structure Decision**: se extiende `AmountRules` en lugar de crear una clase nueva: ya tiene
`amount()`, `halfUnit()`, `EPSILON` y recorre los mismos nodos `Traslado`/`Retencion` de concepto
para `IMP-001`/`IMP-002` (ver [research.md](research.md), decisión 1).

## Complexity Tracking

Sin violaciones que justificar.
