# Implementation Plan: Receptor extranjero y comercio exterior (v0.4)

**Branch**: `feat/rules-receptor-extranjero` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

## Summary

Clase nueva `ForeignRules` con `EXT-001` a `EXT-008`. Patrones de `NumRegIdTrib` de `c_Pais` en
el código (solo `CAN` y `USA` tienen patrón sin verificación en línea).

## Technical Context

Java 25, JAXP/DOM; JUnit + AssertJ; sin dependencias nuevas; sin red; determinista.
Alcance: 8 códigos, 1 clase nueva, 9 fixtures (1 válido), ~12 archivos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `docs/anexo20/fragmentos/receptor-extranjero.md`; extracto de `c_Pais` en `NOTICE` |
| III. Seguridad y privacidad | Sí | Sin parser nuevo; RFC genérico y datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `ForeignRulesTest` |
| V. Contratos estables | Sí | Familia nueva `EXT-*`; los códigos existentes no cambian |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/{CfdiValidator, report/FindingCode, rules/ForeignRules (NUEVO)}.java
cfdi-core/src/main/resources/.../report/messages_{es,en}.properties
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/{BrokenCfdis,Fixture}, rules/ForeignRulesTest (NUEVO), CfdiValidatorTest}.java
docs/anexo20/fragmentos/receptor-extranjero.md (NUEVO), docs/anexo20/cobertura.md, NOTICE
```

**Structure Decision**: las reglas cruzan el receptor con el complemento de comercio exterior;
una clase propia evita mezclarlas con los catálogos del receptor (`CatalogRules`).

## Complexity Tracking

Sin violaciones.
