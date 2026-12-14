# Implementation Plan: Terceros, partes y pedimentos (v0.4)

**Branch**: `feat/rules-terceros-partes-pedimentos` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

## Summary

Clase nueva `ConceptoRules` con `ADUANA-001` a `ADUANA-005`, `TERC-001` y `TERC-002`; `TOTAL-011`
en `AmountRules` reutiliza el cálculo de `TOTAL-002`. `c_Aduana` va en `Catalogs`; las 3 423
claves de `c_PatenteAduanal` van en un recurso de texto.

## Technical Context

Java 25, JAXP/DOM, `BigDecimal`; JUnit + AssertJ; sin dependencias nuevas; sin red; determinista.
Alcance: 8 códigos, 1 clase nueva, 1 recurso, 9 fixtures (1 válido).

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core`; el año sale de `Fecha` |
| II. Fuentes del SAT | Sí | `docs/anexo20/fragmentos/terceros-partes-pedimentos.md`; extractos en `NOTICE` |
| III. Seguridad y privacidad | Sí | Sin parser nuevo; RFC de prueba y genéricos del SAT |
| IV. Hallazgo con prueba | Sí | Fixture por código, `ConceptoRulesTest`, `AmountRulesTest` |
| V. Contratos estables | Sí | Familias nuevas `ADUANA-*` y `TERC-*`; `TOTAL-011` nuevo |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/{CfdiValidator, report/FindingCode}.java
cfdi-core/src/main/java/dev/crisscott/cfdi/rules/{ConceptoRules (NUEVO), AmountRules, Catalogs, ForeignRules}.java
cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/c_PatenteAduanal.txt (NUEVO)
cfdi-core/src/main/resources/.../report/messages_{es,en}.properties
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Fixture, rules/ConceptoRulesTest (NUEVO), rules/AmountRulesTest, CfdiValidatorTest}.java
docs/anexo20/fragmentos/terceros-partes-pedimentos.md (NUEVO), docs/anexo20/cobertura.md, NOTICE
```

## Complexity Tracking

Sin violaciones.
