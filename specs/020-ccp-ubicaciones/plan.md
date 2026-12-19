# Implementation Plan: Ubicaciones de Carta Porte 3.1 (v0.8)

**Branch**: `feat/ccp-ubicaciones` | **Date**: 2026-12-18 | **Spec**: [spec.md](spec.md)

## Summary

`CartaPorteUbicacionRules` (nueva) revisa las ubicaciones y sus domicilios, con las claves de
`c_Estaciones` copiadas en un recurso de texto y los catálogos de estados, municipios y
localidades que ya usa comercio exterior.

## Technical Context

Java 25, DOM; JUnit + AssertJ; sin dependencias nuevas; determinista. Alcance: 13 códigos. El
recurso `c_Estaciones.txt` pesa 117 KB.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `fragmentos/carta-porte-ubicaciones.md`; `c_Estaciones` registrado en `NOTICE` |
| III. Seguridad y privacidad | Sí | Sin parseo nuevo; RFC de prueba del SAT y datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `CartaPorteUbicacionRulesTest` |
| V. Contratos estables | Sí | Códigos nuevos |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/c_Estaciones.txt (NUEVO)
cfdi-core/src/main/java/dev/crisscott/cfdi/{rules/CartaPorteUbicacionRules (NUEVA), rules/CartaPorteRules, rules/Catalogs, report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Fixture, rules/CartaPorteUbicacionRulesTest (NUEVA), CfdiValidatorTest}.java
docs/anexo20/{README.md, cobertura-carta-porte.md, fragmentos/carta-porte-ubicaciones.md}, NOTICE
```

## Complexity Tracking

Sin violaciones.
