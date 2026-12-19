# Implementation Plan: Colonia y código postal de los domicilios en México (v0.9)

**Branch**: `feat/domicilios-codigo-postal` | **Date**: 2026-12-18 | **Spec**: [spec.md](spec.md)

## Summary

`PostalCodes` (nueva) carga `c_CodigoPostal.txt` y `c_Colonia.txt` la primera vez que se usan
(clases holder) y revisa la colonia y el código postal de un domicilio. La llaman
`ComercioExteriorPartyRules` (emisor, receptor y destinatario en México) y
`CartaPorteUbicacionRules.keys` (ubicaciones y figuras), después de revisar estado, municipio y
localidad.

## Technical Context

Java 25, DOM; JUnit + AssertJ; sin dependencias nuevas; determinista. Los recursos pesan 1.1 MB
y 0.9 MB sin comprimir; el jar de la CLI pasa de 10.3 MB a 11.0 MB.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Reglas en `cfdi-core`, catálogos locales |
| II. Fuentes del SAT | Sí | `fragmentos/domicilios-codigo-postal.md`; columnas registradas en `NOTICE` |
| III. Seguridad y privacidad | Sí | Sin parseo nuevo; domicilios ficticios con claves públicas del catálogo |
| IV. Hallazgo con prueba | Sí | Fixture por código, `PostalCodesTest` y pruebas de reglas |
| V. Contratos estables | Sí | Códigos nuevos; los anteriores no cambian |
| Restricciones / flujo | Sí | Sin dependencias; rama y PR con `/code-review` |

## Project Structure

```text
cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/{c_CodigoPostal.txt, c_Colonia.txt} (NUEVOS)
cfdi-core/src/main/java/dev/crisscott/cfdi/{rules/PostalCodes (NUEVA), rules/ComercioExteriorPartyRules, rules/CartaPorteUbicacionRules, report/FindingCode}.java
cfdi-core/src/test/java/dev/crisscott/cfdi/{fixtures/Fixture, rules/PostalCodesTest (NUEVA), rules/ComercioExteriorPartyRulesTest, rules/CartaPorteUbicacionRulesTest, CfdiValidatorTest}.java
docs/anexo20/{README.md, cobertura-comercio-exterior.md, cobertura-carta-porte.md, fragmentos/domicilios-codigo-postal.md}, NOTICE, README.md
```

## Complexity Tracking

Sin violaciones.
