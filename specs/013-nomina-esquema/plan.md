# Implementation Plan: Esquema y comprobante de nómina (v0.6)

**Branch**: `feat/nomina-esquema` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

## Summary

Se agregan `nomina12.xsd` y `catNomina.xsd` al esquema compilado (`SatResources`) y el espacio de
nombres de nómina a `SchemaValidator.VALIDATED_COMPLEMENTS`. `NominaRules` (nueva) revisa el
comprobante N, igual que `PagosRules` con el comprobante P.

## Technical Context

Java 25, DOM, JAXP; JUnit + AssertJ; sin dependencias nuevas; determinista. Alcance: 11 códigos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | XSD oficiales en `NOTICE` y `docs/sat-resources.md`; `fragmentos/nomina-comprobante.md` |
| III. Seguridad y privacidad | Sí | El `SchemaFactory` existente (sin red); RFC de prueba del SAT y datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `NominaRulesTest`, `SchemaValidatorTest` |
| V. Contratos estables | Sí | Códigos nuevos; `XSD-003` amplía su alcance |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/resources/dev/crisscott/cfdi/sat/sitio_internet/cfd/{nomina/nomina12.xsd, catalogos/Nomina/catNomina.xsd}
cfdi-core/src/main/java/dev/crisscott/cfdi/{sat/SatResources, xml/SchemaValidator, rules/NominaRules (NUEVA), report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Cfdis, fixtures/BrokenCfdis, fixtures/Fixture, rules/NominaRulesTest (NUEVA), xml/SchemaValidatorTest, CfdiValidatorTest}.java
docs/anexo20/{README.md, cobertura-nomina.md, fragmentos/nomina-comprobante.md}, docs/sat-resources.md, NOTICE
```

## Complexity Tracking

Sin violaciones.
