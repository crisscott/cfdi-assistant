# Implementation Plan: Reglas de los impuestos por concepto (v0.3)

**Branch**: `feat/rules-concept-taxes` | **Date**: 2026-12-12 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/003-reglas-impuestos-concepto/spec.md`

## Summary

Agregar 11 códigos de error, `IMP-007` a `IMP-017`, uno por cada código de la Matriz de errores
del grupo: `ObjetoImp` contra el nodo `Impuestos`, traslados exentos y retenciones, y
`TasaOCuota` contra el catálogo `c_TasaOCuota`. Se implementan en una clase de reglas nueva,
`TaxRules`, en `cfdi-core`. Las filas de `c_TasaOCuota` y su vigencia se copian a `Catalogs`,
como ya se hizo con `c_RegimenFiscal` y `c_UsoCFDI`. Llegan con fixtures firmados con el CSD de
prueba del SAT y mensajes ES/EN; CLI y MCP las exponen sin cambios.

## Technical Context

**Language/Version**: Java 25 LTS

**Primary Dependencies**: JAXP/DOM y `java.math.BigDecimal` (ya en uso); ninguna dependencia nueva

**Storage**: N/A (el catálogo vive en código, como los demás de `Catalogs`)

**Testing**: JUnit Jupiter + AssertJ; fixtures XML generados y firmados (`FixturesTest`)

**Target Platform**: JVM 25 (CLI y servidor MCP por stdio), sin red

**Project Type**: biblioteca (`cfdi-core`) con CLI y servidor MCP

**Performance Goals**: sin impacto medible; unas comparaciones por impuesto de concepto

**Constraints**: determinista (vigencia contra `Fecha`, nunca el reloj), sin red, sin datos reales

**Scale/Scope**: 11 códigos, 1 clase de reglas nueva, 1 catálogo de 20 filas, 11 fixtures,
~14 archivos tocados

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Cumple | Cómo |
|---|---|---|
| I. Validación determinista | Sí | Reglas en `cfdi-core` sin IA; la vigencia del catálogo se compara con `Fecha` |
| II. Respaldo en fuentes del SAT | Sí | Fragmento nuevo `docs/anexo20/fragmentos/objeto-impuesto.md` y ampliación de `impuestos-concepto.md` (Anexo 20 págs. 76–78, Guía págs. 25–29, Matriz y `catCFDI_V_4_20261204.xls`) |
| III. Seguridad y privacidad | Sí | No hay parser nuevo; el `.xls` se lee solo para copiar las filas, fuera del proyecto; fixtures con datos ficticios y CSD de prueba |
| IV. Cada hallazgo con su prueba | Sí | Un fixture por código + `TaxRulesTest`; `CfdiValidatorTest` exige cobertura de todos los códigos |
| V. Contratos estables | Sí | Solo se agregan códigos; `schemaVersion` sigue en `"1"`; mensajes en recursos ES/EN |
| Restricciones técnicas | Sí | Sin dependencias nuevas; el catálogo se registra en `NOTICE` |
| Flujo de desarrollo | Sí | Rama `feat/rules-concept-taxes`, PR con `/code-review`, `./mvnw verify` por paso |

Re-evaluación tras el diseño (Phase 1): sin cambios, sin violaciones.

## Project Structure

### Documentation (this feature)

```text
specs/003-reglas-impuestos-concepto/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── findings-imp.md
├── checklists/
│   └── requirements.md
└── tasks.md             # /speckit-tasks
```

### Source Code (repository root)

```text
cfdi-core/
├── src/main/java/dev/crisscott/cfdi/
│   ├── CfdiValidator.java                 # llama a TaxRules
│   ├── report/FindingCode.java            # IMP_007..IMP_017
│   └── rules/
│       ├── Catalogs.java                  # filas de c_TasaOCuota con vigencia
│       └── TaxRules.java                  # NUEVO
├── src/main/resources/dev/crisscott/cfdi/report/
│   ├── messages_es.properties             # mensajes y referencias IMP-007..017
│   └── messages_en.properties
└── src/test/
    ├── java/dev/crisscott/cfdi/
    │   ├── CfdiValidatorTest.java         # EXPECTED con los fixtures nuevos
    │   ├── fixtures/BrokenCfdis.java      # ayudante para quitar o agregar nodos
    │   ├── fixtures/Fixture.java          # 11 fixtures nuevos
    │   └── rules/TaxRulesTest.java        # NUEVO
    └── resources/dev/crisscott/cfdi/fixtures/cfdi/
        └── imp-007/ … imp-017/            # NUEVOS (generados)

cfdi-mcp/src/test/java/dev/crisscott/cfdi/mcp/CfdiMcpServerTest.java   # explain_code IMP-007
docs/anexo20/fragmentos/objeto-impuesto.md   # NUEVO
docs/anexo20/fragmentos/impuestos-concepto.md # TipoFactor y TasaOCuota
docs/anexo20/cobertura.md                  # 11 códigos → Cubierto
NOTICE                                     # extracto de c_TasaOCuota
```

**Structure Decision**: una clase nueva, `TaxRules`, porque estas reglas son de estructura y
catálogo, no de aritmética como las de `AmountRules`. Las filas de `c_TasaOCuota` van en
`Catalogs`, junto a los otros catálogos copiados del `.xls` (ver [research.md](research.md),
decisiones 1 y 3).

## Complexity Tracking

Sin violaciones que justificar.
