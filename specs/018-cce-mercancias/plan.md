# Implementation Plan: Mercancías de comercio exterior (v0.7)

**Branch**: `feat/cce-mercancias` | **Date**: 2026-12-15 | **Spec**: [spec.md](spec.md)

## Summary

`ComercioExteriorMercanciaRules` (nueva) agrupa conceptos y mercancías por `NoIdentificacion` y
revisa la relación entre ambos, `TotalUSD`, los rangos de `ValorDolares` con los márgenes de
redondeo del estándar (como `AmountRules` hace con el `Importe`), la fracción arancelaria de los
servicios, las muestras y los datos aduaneros.

## Technical Context

Java 25, DOM, `BigDecimal`; JUnit + AssertJ; sin dependencias nuevas; determinista. Alcance: 12
códigos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `fragmentos/comercio-exterior-mercancias.md` |
| III. Seguridad y privacidad | Sí | Sin red; datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código y `ComercioExteriorMercanciaRulesTest` |
| V. Contratos estables | Sí | Códigos nuevos |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/{rules/ComercioExteriorMercanciaRules (NUEVA), report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Fixture, rules/ComercioExteriorMercanciaRulesTest (NUEVA), CfdiValidatorTest}.java
docs/anexo20/{README.md, cobertura-comercio-exterior.md, fragmentos/comercio-exterior-mercancias.md}
```

## Complexity Tracking

Sin violaciones.
