# Implementation Plan: Datos, emisor y receptor de nómina (v0.6)

**Branch**: `feat/nomina-datos` | **Date**: 2026-12-15 | **Spec**: [spec.md](spec.md)

## Summary

`NominaDataRules` (nueva) revisa cada `nomina12:Nomina` después de `NominaRules`. `Catalogs`
agrega las 32 entidades de c_Estado con país MEX.

## Technical Context

Java 25, DOM, `java.time`; JUnit + AssertJ; sin dependencias nuevas; determinista. 16 códigos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `fragmentos/nomina-datos.md` (estándar, guía, Matriz y c_Estado) |
| III. Seguridad y privacidad | Sí | Sin parsers nuevos; datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código y `NominaDataRulesTest` |
| V. Contratos estables | Sí | Solo códigos nuevos |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/{rules/NominaDataRules (NUEVA), rules/Catalogs, report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/BrokenCfdis, fixtures/Fixture, rules/NominaDataRulesTest (NUEVA), CfdiValidatorTest}.java
docs/anexo20/{cobertura-nomina.md, fragmentos/nomina-datos.md}
```

## Complexity Tracking

Sin violaciones.
