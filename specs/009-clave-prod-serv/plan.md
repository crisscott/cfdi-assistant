# Implementation Plan: Reglas por ClaveProdServ (v0.4)

**Branch**: `feat/rules-clave-prod-serv` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

## Summary

`PROD-001` y `PROD-002` en `ConceptoRules`; las 4 claves que exigen IVA y las 3 de hidrocarburos
en `Catalogs`.

## Technical Context

Java 25, JAXP/DOM; JUnit + AssertJ; sin dependencias nuevas; sin red; determinista.
Alcance: 2 códigos, 2 fixtures, ~10 archivos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `docs/anexo20/fragmentos/clave-prod-serv.md`; extracto en `NOTICE` |
| III. Seguridad y privacidad | Sí | Sin parser nuevo; datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `ConceptoRulesTest` |
| V. Contratos estables | Sí | Familia nueva `PROD-*` |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/{report/FindingCode, rules/ConceptoRules, rules/Catalogs}.java
cfdi-core/src/main/resources/.../report/messages_{es,en}.properties
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Fixture, rules/ConceptoRulesTest, CfdiValidatorTest}.java
docs/anexo20/fragmentos/clave-prod-serv.md (NUEVO), docs/anexo20/cobertura.md, NOTICE
```

## Complexity Tracking

Sin violaciones.
