# Implementation Plan: Esquema y comprobante de Carta Porte 3.1 (v0.8)

**Branch**: `feat/ccp-esquema` | **Date**: 2026-12-18 | **Spec**: [spec.md](spec.md)

## Summary

Se agregan `CartaPorte31.xsd` y `catCartaPorte.xsd` al esquema compilado (`SatResources`) y el
espacio de nombres de Carta Porte 3.1 a `SchemaValidator.VALIDATED_COMPLEMENTS`.
`CartaPorteRules` (nueva) revisa el comprobante y el nodo `CartaPorte`, igual que
`ComercioExteriorRules` con comercio exterior.

## Technical Context

Java 25, DOM, JAXP; JUnit + AssertJ; sin dependencias nuevas; determinista. Alcance: 15 códigos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | XSD oficiales en `NOTICE` y `docs/sat-resources.md`; `fragmentos/carta-porte-comprobante.md` |
| III. Seguridad y privacidad | Sí | El `SchemaFactory` existente (sin red); RFC de prueba del SAT y datos ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código, `CartaPorteRulesTest`, `SchemaValidatorTest` |
| V. Contratos estables | Sí | Códigos nuevos; `XSD-003` amplía su alcance |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/resources/dev/crisscott/cfdi/sat/sitio_internet/cfd/{CartaPorte/CartaPorte31.xsd, catalogos/CartaPorte/catCartaPorte.xsd}
cfdi-core/src/main/java/dev/crisscott/cfdi/{sat/SatResources, xml/SchemaValidator, rules/CartaPorteRules (NUEVA), report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Cfdis, fixtures/BrokenCfdis, fixtures/Fixture, rules/CartaPorteRulesTest (NUEVA), xml/SchemaValidatorTest, CfdiValidatorTest}.java
docs/anexo20/{README.md, cobertura-carta-porte.md, fragmentos/carta-porte-comprobante.md}, docs/sat-resources.md, NOTICE
```

## Complexity Tracking

Sin violaciones.
