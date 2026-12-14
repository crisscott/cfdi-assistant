# Implementation Plan: Impuestos y totales del complemento de pagos (v0.5)

**Branch**: `feat/pagos-impuestos` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

## Summary

`PagoTaxRules` (nueva) revisa `ImpuestosDR`, `ImpuestosP` y `Totales`. Reutiliza los límites de
`AmountRules` (`taxRange`) y la tasa de `TaxRules` (`rate`) con los nombres de atributo de pagos.

## Technical Context

Java 25, DOM; JUnit + AssertJ; sin dependencias nuevas; determinista. Alcance: 15 códigos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `fragmentos/pagos-impuestos.md` |
| III. Seguridad y privacidad | Sí | Sin parser nuevo; datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `PagoTaxRulesTest` |
| V. Contratos estables | Sí | Códigos nuevos |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/rules/{PagoTaxRules (NUEVA), AmountRules, TaxRules}.java
cfdi-core/src/main/java/dev/crisscott/cfdi/{report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Fixture, fixtures/BrokenCfdis, rules/PagoTaxRulesTest (NUEVA), CfdiValidatorTest}.java
docs/anexo20/{fragmentos/pagos-impuestos.md, cobertura-pagos.md}
```

## Complexity Tracking

Sin violaciones.
