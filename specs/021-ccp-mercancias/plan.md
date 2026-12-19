# Implementation Plan: Mercancías de Carta Porte 3.1 (v0.8)

**Branch**: `feat/ccp-mercancias` | **Date**: 2026-12-18 | **Spec**: [spec.md](spec.md)

## Summary

`CartaPorteMercanciaRules` (nueva) revisa el nodo `Mercancias` y cada mercancía. La columna
"Material Peligroso" de `c_ClaveProdServCP` se copia en un recurso de texto. La revisión de las
partes del número de pedimento de `ConceptoRules` se separa para usarla también con
`NumPedimento`; los mensajes de `ADUANA-001` a `ADUANA-004` hablan del "número de pedimento".
Un fixture válido nuevo, `valid/carta-porte-maritimo.xml`, cubre el transporte marítimo.

## Technical Context

Java 25, DOM; JUnit + AssertJ; sin dependencias nuevas; determinista. Alcance: 21 códigos. El
recurso `c_ClaveProdServCP_MaterialPeligroso.txt` pesa 32 KB.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `fragmentos/carta-porte-mercancias.md`; columna de `c_ClaveProdServCP` registrada en `NOTICE` |
| III. Seguridad y privacidad | Sí | Sin parseo nuevo; RFC de prueba del SAT y datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `CartaPorteMercanciaRulesTest` |
| V. Contratos estables | Sí | Códigos nuevos; `ADUANA-001` a `ADUANA-004` amplían su alcance sin cambiar de significado |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/c_ClaveProdServCP_MaterialPeligroso.txt (NUEVO)
cfdi-core/src/main/java/dev/crisscott/cfdi/{rules/CartaPorteMercanciaRules (NUEVA), rules/ConceptoRules, report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Cfdis, fixtures/BrokenCfdis, fixtures/Fixture, rules/CartaPorteMercanciaRulesTest (NUEVA), CfdiValidatorTest}.java
docs/anexo20/{README.md, cobertura-carta-porte.md, fragmentos/carta-porte-mercancias.md}, NOTICE
```

## Complexity Tracking

Sin violaciones.
