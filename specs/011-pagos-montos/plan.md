# Implementation Plan: Montos, monedas y cuentas del complemento de pagos (v0.5)

**Branch**: `feat/pagos-montos` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

## Summary

`PagoRules` (nueva) recorre cada `pago20:Pago` y sus `DoctoRelacionado`. Los patrones de
`c_FormaPago` quedan como constantes (7 claves).

## Technical Context

Java 25, DOM; JUnit + AssertJ; sin dependencias nuevas; determinista. Alcance: 16 códigos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `fragmentos/pagos-montos.md`; patrones de `c_FormaPago` en `NOTICE` |
| III. Seguridad y privacidad | Sí | Sin parser nuevo; datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `PagoRulesTest` |
| V. Contratos estables | Sí | Códigos nuevos |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/{rules/PagoRules (NUEVA), report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Fixture, rules/PagoRulesTest (NUEVA), CfdiValidatorTest}.java
docs/anexo20/{fragmentos/pagos-montos.md, cobertura-pagos.md}, NOTICE
```

## Complexity Tracking

Sin violaciones.
