# Implementation Plan: Descuentos y ValorUnitario (v0.3)

**Branch**: `feat/rules-descuentos-valor-unitario` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

## Summary

`TOTAL-006` a `TOTAL-010` en `AmountRules`, junto a las demás reglas de importes.

## Technical Context

Java 25, JAXP/DOM, `BigDecimal`; JUnit + AssertJ; sin dependencias nuevas; sin red; determinista.
Alcance: 5 códigos, 5 fixtures, ~10 archivos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `docs/anexo20/fragmentos/descuentos-valor-unitario.md` |
| III. Seguridad y privacidad | Sí | Sin parser nuevo; datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `AmountRulesTest` |
| V. Contratos estables | Sí | Códigos nuevos; los existentes no cambian |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/{report/FindingCode, rules/AmountRules}.java
cfdi-core/src/main/resources/.../report/messages_{es,en}.properties
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/{BrokenCfdis,Fixture}, rules/AmountRulesTest, CfdiValidatorTest}.java
docs/anexo20/fragmentos/descuentos-valor-unitario.md (NUEVO), docs/anexo20/cobertura.md
```

**Structure Decision**: son importes; `AmountRules` ya lee `Descuento`, `Importe` y
`ValorUnitario`.

## Complexity Tracking

Sin violaciones.
