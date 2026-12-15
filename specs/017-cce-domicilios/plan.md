# Implementation Plan: Emisor, receptor y destinatarios de comercio exterior (v0.7)

**Branch**: `feat/cce-domicilios` | **Date**: 2026-12-15 | **Spec**: [spec.md](spec.md)

## Summary

`ComercioExteriorPartyRules` (nueva) revisa las partes del complemento: CURP y domicilio del
emisor, `NumRegIdTrib` de propietarios, receptor y destinatarios, y los domicilios del receptor y
los destinatarios. `Catalogs` suma los estados de USA y CAN y los catálogos de municipios y
localidades como recursos de texto, igual que `c_PatenteAduanal.txt`.

## Technical Context

Java 25, DOM; JUnit + AssertJ; sin dependencias nuevas; determinista. Alcance: 10 códigos.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core` |
| II. Fuentes del SAT | Sí | `fragmentos/comercio-exterior-domicilios.md`; catálogos en `NOTICE` |
| III. Seguridad y privacidad | Sí | Catálogos locales, sin red; domicilios ficticios |
| IV. Hallazgo con prueba | Sí | Fixture por código y `ComercioExteriorPartyRulesTest` |
| V. Contratos estables | Sí | Códigos nuevos |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/{c_Municipio.txt, c_Localidad.txt} (NUEVOS)
cfdi-core/src/main/java/dev/crisscott/cfdi/{rules/ComercioExteriorPartyRules (NUEVA), rules/Catalogs, rules/ForeignRules, report/FindingCode, CfdiValidator}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/BrokenCfdis, fixtures/Fixture, rules/ComercioExteriorPartyRulesTest (NUEVA), CfdiValidatorTest}.java
docs/anexo20/{README.md, cobertura-comercio-exterior.md, fragmentos/comercio-exterior-domicilios.md}, NOTICE
```

## Complexity Tracking

Sin violaciones.
