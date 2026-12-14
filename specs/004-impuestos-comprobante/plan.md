# Implementation Plan: Reglas de los impuestos del comprobante (v0.3)

**Branch**: `feat/rules-comprobante-taxes` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/004-impuestos-comprobante/spec.md`

## Summary

Cuatro códigos nuevos, `IMP-018` a `IMP-021`, en `TaxRules` (totales requeridos y renglones
repetidos del nodo `Impuestos` del comprobante), y `TOTAL-005` ampliado en `AmountRules` a la
`Base` y el `Importe` de los traslados del comprobante y al `Importe` de sus retenciones.

## Technical Context

**Language/Version**: Java 25 LTS

**Primary Dependencies**: JAXP/DOM y `BigDecimal`; ninguna dependencia nueva

**Storage**: N/A

**Testing**: JUnit Jupiter + AssertJ; fixtures generados y firmados (`FixturesTest`)

**Target Platform**: JVM 25 (CLI y MCP por stdio), sin red

**Project Type**: biblioteca (`cfdi-core`) con CLI y servidor MCP

**Performance Goals**: sin impacto medible

**Constraints**: determinista, sin red, sin datos reales

**Scale/Scope**: 4 códigos nuevos, 1 código ampliado, 6 fixtures, ~12 archivos

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Validación determinista | Sí | Reglas en `cfdi-core`, sin IA |
| II. Respaldo en fuentes del SAT | Sí | Fragmento nuevo `docs/anexo20/fragmentos/impuestos-comprobante.md` (Anexo 20 págs. 81–82, Matriz) |
| III. Seguridad y privacidad | Sí | Sin parser nuevo; fixtures ficticios con el CSD de prueba |
| IV. Cada hallazgo con su prueba | Sí | Un fixture por código y por atributo nuevo de `TOTAL-005`; `TaxRulesTest` y `AmountRulesTest` |
| V. Contratos estables | Sí | Solo se agregan códigos; `TOTAL-005` conserva su significado; `schemaVersion` sigue en `"1"` |
| Restricciones técnicas | Sí | Sin dependencias nuevas |
| Flujo de desarrollo | Sí | Rama `feat/rules-comprobante-taxes`, PR con `/code-review` |

Re-evaluación tras el diseño: sin cambios.

## Project Structure

```text
specs/004-impuestos-comprobante/   plan, research, data-model, contracts, quickstart, tasks
cfdi-core/src/main/java/dev/crisscott/cfdi/
├── report/FindingCode.java        IMP_018..IMP_021
└── rules/
    ├── AmountRules.java           TOTAL-005 ampliado
    └── TaxRules.java              IMP-018..IMP-021
cfdi-core/src/main/resources/dev/crisscott/cfdi/report/messages_{es,en}.properties
cfdi-core/src/test/java/dev/crisscott/cfdi/
├── CfdiValidatorTest.java
├── fixtures/{BrokenCfdis,Fixture}.java   ayudante duplicate() y 6 fixtures
└── rules/{TaxRulesTest,AmountRulesTest}.java
docs/anexo20/fragmentos/impuestos-comprobante.md   NUEVO
docs/anexo20/cobertura.md
```

**Structure Decision**: las reglas de estructura van en `TaxRules` junto a las de la spec 003; los
decimales, en el método `decimals` de `AmountRules`, que ya implementa `TOTAL-005`.

## Complexity Tracking

Sin violaciones.
