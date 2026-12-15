# Feature Specification: Esquema y comprobante de comercio exterior (v0.7)

**Feature Branch**: `feat/cce-esquema`

**Created**: 2026-12-15

**Status**: Draft

**Input**: Primera parte de v0.7: validar el complemento de comercio exterior 2.0 contra su XSD y
las reglas del comprobante y del complemento en general de su Matriz de errores (`CCE101` a
`CCE121`).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Esquema del complemento (Priority: P1)

Quien valida una factura de exportación recibe `XSD-003` cuando el complemento no cumple
`ComercioExterior20.xsd` (incluidas las claves de `catComExt.xsd`), en lugar del aviso `XSD-002`
de "complemento no validado".

**Independent Test**: `xsd-003/comercio-exterior-sin-total-usd.xml` da `XSD-003`;
`valid/comercio-exterior.xml` es VÁLIDO.

**Acceptance Scenarios**:

1. **Given** una exportación correcta, **Then** VÁLIDO, sin `XSD-002`.
2. **Given** un complemento sin `TotalUSD`, **Then** `XSD-003` en ese nodo.

---

### User Story 2 - Comprobante y complemento (Priority: P1)

Errores cuando el complemento va en un tipo de comprobante que no es I, E o T, se repite o va
fuera de `cfdi:Complemento`, convive con complementos no permitidos, o el comprobante lleva nodos
que el estándar prohíbe; y las reglas del traslado (`MotivoTraslado`, `Propietario`, receptor
igual al emisor, `ObjetoImp` 01) y de los atributos generales (`NumCertificadoOrigen`,
`NumeroExportadorConfiable`, `Incoterm`).

**Independent Test**: un fixture por código (`CCE-001` a `CCE-011`).

### Edge Cases

- Los fixtures existentes con el complemento mínimo (`EXT-005`, `EXT-008`, `ADUANA-005`) reciben
  un complemento válido y dejan de dar `XSD-002`.
- Con un tipo de comprobante no permitido solo se reporta `CCE-001`.
- Un `cce20:ComercioExterior` dentro de la Addenda no se revisa.
- El Timbre Fiscal Digital puede convivir con el complemento.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `ComercioExterior20.xsd` y `catComExt.xsd` se incluyen y se compilan con el esquema
  del CFDI.
- **FR-002**: `CCE-001` (`CCE101`), `CCE-002` (`CCE106`, `CCE111`, `CCE112`).
- **FR-003**: Traslado: `CCE-003` (`CCE108`) y `CCE-004` (`CCE110`).
- **FR-004**: Complemento: `CCE-005` (`CCE113`, `CCE114`), `CCE-006` (`CCE115`).
- **FR-005**: Atributos: `CCE-007` (`CCE102`, `CCE103`, `CCE117`), `CCE-008` (`CCE116`),
  `CCE-009` (`CCE118`), `CCE-010` (`CCE119`), `CCE-011` (`CCE120`).
- **FR-006**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `CCE-001` a `CCE-011`, severidad error. `XSD-003` cubre también comercio
  exterior.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: `valid/comercio-exterior.xml` es VÁLIDO y los demás fixtures válidos no cambian.
- **SC-003**: `cobertura-comercio-exterior.md` publicado con el estado de los 73 códigos.

## Assumptions

- La Matriz vigente es `Matriz_de_Errores_CCE_v2.0.xls` (guardada el 2023-12-18).
- `CCE104`, `CCE105` y `CCE109` ya los cubren `EXT-007`, `EXT-008` e `IMP-007`.
