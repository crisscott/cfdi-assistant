# Implementation Plan: Esquema y comprobante de comercio exterior (v0.7)

**Branch**: `feat/cce-esquema` | **Date**: 2026-12-15 | **Spec**: [spec.md](spec.md)

## Summary

Se agregan `ComercioExterior20.xsd` y `catComExt.xsd` al esquema compilado (`SatResources`) y el
espacio de nombres de comercio exterior 2.0 a `SchemaValidator.VALIDATED_COMPLEMENTS`.
`ComercioExteriorRules` (nueva) revisa el comprobante y el complemento en general, igual que
`NominaRules` con el comprobante N.

## Technical Context

Java 25, DOM, JAXP; JUnit + AssertJ; sin dependencias nuevas; determinista. Alcance: 11 códigos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | XSD oficiales en `NOTICE` y `docs/sat-resources.md`; `fragmentos/comercio-exterior-comprobante.md` |
| III. Seguridad y privacidad | Sí | El `SchemaFactory` existente (sin red); RFC de prueba del SAT y datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `ComercioExteriorRulesTest`, `SchemaValidatorTest` |
| V. Contratos estables | Sí | Códigos nuevos; `XSD-003` amplía su alcance |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/resources/dev/crisscott/cfdi/sat/sitio_internet/cfd/{ComercioExterior20/ComercioExterior20.xsd, catalogos/ComExt/catComExt.xsd}
cfdi-core/src/main/java/dev/crisscott/cfdi/{sat/SatResources, xml/SchemaValidator, rules/ComercioExteriorRules (NUEVA), report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Cfdis, fixtures/BrokenCfdis, fixtures/Fixture, rules/ComercioExteriorRulesTest (NUEVA), xml/SchemaValidatorTest, CfdiValidatorTest}.java
docs/anexo20/{README.md, cobertura-comercio-exterior.md, fragmentos/comercio-exterior-comprobante.md}, docs/sat-resources.md, NOTICE
```

## Complexity Tracking

Sin violaciones.
