# Feature Specification: Reglas por ClaveProdServ (v0.4)

**Feature Branch**: `feat/rules-clave-prod-serv`

**Created**: 2026-12-14

**Status**: Draft

**Input**: Últimos candidatos de `docs/anexo20/cobertura.md`: impuestos y complementos que exige
`c_ClaveProdServ` (`CFDI40163`, `40164`) y el complemento de hidrocarburos y petrolíferos
(`CFDI140228`).

## User Scenarios & Testing *(mandatory)*

Algunas claves de producto o servicio obligan a trasladar IVA o a incluir un complemento por
concepto. El XSD solo revisa que la clave exista.

### User Story 1 - IVA que exige la clave (Priority: P1)

Quien valida un CFDI de ingreso o egreso recibe un error cuando un concepto con una clave que
exige IVA trasladado no lo trae.

**Independent Test**: un fixture con un concepto de clave 84121603 sin IVA.

**Acceptance Scenarios**:

1. **Given** un concepto con una clave cuyo "Incluir IVA trasladado" es "Sí" y sin traslado de
   IVA (002), **When** se valida, **Then** aparece un error que corresponde a `CFDI40164`.
2. **Given** la misma clave con traslado de IVA (tasa o exento), **When** se valida, **Then** no
   aparece.

---

### User Story 2 - Complemento de hidrocarburos (Priority: P2)

Quien valida un CFDI de ingreso o egreso de diésel o gasolina recibe un error por cada concepto
sin el complemento concepto de hidrocarburos y petrolíferos.

**Independent Test**: un fixture con clave 15101514 sin complemento.

**Acceptance Scenarios**:

1. **Given** un comprobante I o E con un concepto de clave 15101505, 15101514 o 15101515 sin
   `hidrocarburospetroliferos:HidroYPetro` en su `ComplementoConcepto`, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI140228`.
2. **Given** el mismo concepto con el complemento, o un comprobante T, **Then** no aparece.

### Edge Cases

- Claves con espacios alrededor se leen sin ellos.
- `CFDI40163` no tiene datos: en `c_ClaveProdServ` (2026-12-04) la columna "Complemento que debe
  incluir" está vacía en las 52 513 claves. Se registra en `cobertura.md` sin regla.
- El catálogo no exige IEPS ni retenciones para ninguna clave.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Error por cada concepto de un comprobante I o E cuya clave exige IVA trasladado en
  `c_ClaveProdServ` y que no tiene un `Traslado` con `Impuesto` 002 (`CFDI40164`).
- **FR-002**: Error por cada concepto de un comprobante I o E con clave 15101505, 15101514 o
  15101515 sin el complemento concepto de hidrocarburos y petrolíferos (`CFDI140228`).
- **FR-003**: Cada código nuevo tiene mensaje y referencia ES/EN, fixture y prueba; cada regla se
  respalda con un fragmento en `docs/anexo20/fragmentos/`.

### Key Entities

- **Concepto**: `ClaveProdServ`, traslados y `ComplementoConcepto`.
- **Hallazgos nuevos**: `PROD-001` y `PROD-002`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures existentes producen los mismos hallazgos.
- **SC-003**: `cobertura.md` no tiene candidatos: `CFDI40164` y `CFDI140228` cubiertos y
  `CFDI40163` "No aplica" por falta de datos en el catálogo.

## Assumptions

- Fuentes: Anexo 20 (2022) pág. 76, Matriz de errores (2026-03-25) y `c_ClaveProdServ`
  (2026-12-04): 4 claves con "Incluir IVA trasladado" = "Sí" (80111700, 80111701, 84121603,
  84121604), ninguna con fin de vigencia.
- `CFDI40164` se aplica a I y E, como `CFDI140228`: T y P no llevan impuestos (`TIPO-005`) y la
  nómina no traslada IVA.
- El namespace del complemento sale del XSLT oficial incluido:
  `http://www.sat.gob.mx/hidrocarburospetroliferos`, elemento `HidroYPetro`. Su contenido no se
  valida (`XSD-002`).
