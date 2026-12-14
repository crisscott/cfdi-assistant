# Implementation Plan: Reglas por tipo de comprobante y moneda (v0.3)

**Branch**: `feat/rules-tipo-moneda` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

## Summary

Clase nueva `ComprobanteRules` con `TIPO-001` a `TIPO-005` y `MONEDA-001` a `MONEDA-004`;
`TOTAL-001` en `AmountRules` se limita a I, E y N. Fixture base nuevo `Cfdis.traslado()`.

## Technical Context

Java 25, JAXP/DOM, `BigDecimal`; JUnit + AssertJ; sin dependencias nuevas; sin red; determinista.
Alcance: 9 códigos, 1 clase nueva, 10 fixtures (1 válido), ~12 archivos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `docs/anexo20/fragmentos/tipo-comprobante-moneda.md` (Anexo 20 págs. 71–73, Matriz) |
| III. Seguridad y privacidad | Sí | Sin parser nuevo; datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `ComprobanteRulesTest` |
| V. Contratos estables | Sí | Códigos nuevos; `TOTAL-001` conserva su significado y deja de aplicarse donde la Matriz no lo pide |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/
├── CfdiValidator.java            llama a ComprobanteRules
├── report/FindingCode.java       TIPO_001..005, MONEDA_001..004
└── rules/{ComprobanteRules (NUEVO), AmountRules}.java
cfdi-core/src/main/resources/.../report/messages_{es,en}.properties
cfdi-core/src/test/java/dev/crisscott/cfdi/
├── fixtures/{Cfdis,Fixture}.java  traslado() y fixtures
├── rules/ComprobanteRulesTest.java (NUEVO), AmountRulesTest.java
└── CfdiValidatorTest.java
docs/anexo20/fragmentos/tipo-comprobante-moneda.md (NUEVO), docs/anexo20/cobertura.md
README.md (familias nuevas en la tabla de códigos, en la release)
```

**Structure Decision**: las reglas son de atributos del nodo `Comprobante`; una clase propia evita
mezclarlas con catálogos (`CatalogRules`) o importes (`AmountRules`).

## Complexity Tracking

Sin violaciones.
