# Implementation Plan: Medios de transporte y figuras de Carta Porte 3.1 (v0.8)

**Branch**: `feat/ccp-transporte` | **Date**: 2026-12-18 | **Spec**: [spec.md](spec.md)

## Summary

`CartaPorteTransporteRules` (nueva) revisa los nodos de transporte y `FiguraTransporte`. Las
columnas "Remolque" de `c_ConfigAutotransporte` y "Contenedor" de `c_TipoDeServicio` son cortas y
viven como constantes en la clase. La revisión del estado, municipio y localidad de un domicilio
de `CartaPorteUbicacionRules` se separa (`keys`) para usarla también con los de las figuras. Dos
fixtures válidos nuevos cubren el transporte aéreo y el ferroviario.

## Technical Context

Java 25, DOM; JUnit + AssertJ; sin dependencias nuevas; determinista. Alcance: 11 códigos nuevos
y 3 ampliados. Sin recursos nuevos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `fragmentos/carta-porte-transporte.md` con las columnas de los catálogos |
| III. Seguridad y privacidad | Sí | Sin parseo nuevo; RFC de prueba del SAT y datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `CartaPorteTransporteRulesTest` |
| V. Contratos estables | Sí | Códigos nuevos; `CCP-026` a `CCP-028` amplían su alcance sin cambiar de significado |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/{rules/CartaPorteTransporteRules (NUEVA), rules/CartaPorteUbicacionRules, report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Cfdis, fixtures/BrokenCfdis, fixtures/Fixture, rules/CartaPorteTransporteRulesTest (NUEVA), CfdiValidatorTest}.java
docs/anexo20/{README.md, cobertura-carta-porte.md, fragmentos/carta-porte-transporte.md}
```

## Complexity Tracking

Sin violaciones.
