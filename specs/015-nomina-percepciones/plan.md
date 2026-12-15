# Implementation Plan: Percepciones, deducciones y otros pagos de nómina (v0.6)

**Branch**: `feat/nomina-percepciones` | **Date**: 2026-12-15 | **Spec**: [spec.md](spec.md)

## Summary

`NominaItemRules` (nueva) revisa los nodos de cada `nomina12:Nomina` después de
`NominaDataRules`. Junta los hallazgos en un conjunto ordenado para no repetir el mismo dos veces.

## Technical Context

Java 25, DOM, `java.time`; JUnit + AssertJ; sin dependencias nuevas; determinista. 17 códigos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `fragmentos/nomina-percepciones.md` |
| III. Seguridad y privacidad | Sí | Sin parsers nuevos; datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código y `NominaItemRulesTest` |
| V. Contratos estables | Sí | Solo códigos nuevos |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/{rules/NominaItemRules (NUEVA), report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Fixture, rules/NominaItemRulesTest (NUEVA), CfdiValidatorTest}.java
docs/anexo20/{cobertura-nomina.md, fragmentos/nomina-percepciones.md}
```

## Complexity Tracking

Sin violaciones.
