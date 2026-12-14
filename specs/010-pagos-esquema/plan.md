# Implementation Plan: Esquema del complemento de pagos y comprobante de pago (v0.5)

**Branch**: `feat/pagos-esquema` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

## Summary

`SatResources` compila `cfdv40.xsd` junto con `Pagos20.xsd`, así el comodín de
`cfdi:Complemento` valida el contenido de `pago20:Pagos`. `SchemaValidator` reporta los errores
dentro de ese complemento como `XSD-003` y ya no le da `XSD-002`. `PagosRules` (nueva) revisa el
comprobante P (`PAGO-001` a `PAGO-007`).

## Technical Context

Java 25, JAXP (`SchemaFactory` ya configurado sin red ni DTD), JUnit + AssertJ; sin dependencias
nuevas; determinista. Alcance: 8 códigos, 9 fixtures.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Esquema y reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `fragmentos/pagos-comprobante.md`, XSD oficiales en `docs/sat-resources.md` y `NOTICE` |
| III. Seguridad y privacidad | Sí | Mismo `SchemaFactory` seguro (sin DTD ni acceso externo); los imports se resuelven contra copias locales |
| IV. Hallazgo con prueba | Sí | Fixture por código; `PagosRulesTest`, `SchemaValidatorTest` |
| V. Contratos estables | Sí | Códigos nuevos; `XSD-002` deja de aparecer solo para pagos |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/resources/dev/crisscott/cfdi/sat/sitio_internet/cfd/{Pagos/Pagos20.xsd, catalogos/Pagos/catPagos.xsd} (NUEVOS)
cfdi-core/src/main/java/dev/crisscott/cfdi/{sat/SatResources, xml/SchemaValidator, rules/PagosRules (NUEVA), report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/{Cfdis,BrokenCfdis,Fixture}, rules/PagosRulesTest (NUEVA), xml/SchemaValidatorTest, CfdiValidatorTest}.java
docs/anexo20/{fragmentos/pagos-comprobante.md, cobertura-pagos.md, README.md}, docs/sat-resources.md, NOTICE
```

## Complexity Tracking

Sin violaciones.
