# Feature Specification: Esquema y comprobante de Carta Porte 3.1 (v0.8)

**Feature Branch**: `feat/ccp-esquema`

**Created**: 2026-12-18

**Status**: Draft

**Input**: Primera parte de v0.8: validar el complemento Carta Porte 3.1 contra su XSD y las
reglas del comprobante y del nodo `CartaPorte` de su Matriz de errores (`CP101` a `CP127` y
`CP169`).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Esquema del complemento (Priority: P1)

Quien valida un traslado o una factura de flete con Carta Porte recibe `XSD-003` cuando el
complemento no cumple `CartaPorte31.xsd` (incluidas las claves de `catCartaPorte.xsd`), en lugar
del aviso `XSD-002` de "complemento no validado".

**Independent Test**: `xsd-003/carta-porte-sin-peso.xml` da `XSD-003`;
`valid/carta-porte.xml` es VÁLIDO.

**Acceptance Scenarios**:

1. **Given** un traslado con autotransporte correcto, **Then** VÁLIDO, sin `XSD-002`.
2. **Given** un complemento sin `PesoBrutoTotal`, **Then** `XSD-003` en el nodo `Mercancias`.

---

### User Story 2 - Comprobante y nodo CartaPorte (Priority: P1)

Errores cuando el complemento va en un tipo de comprobante que no es I o T, se repite o va fuera
de `cfdi:Complemento`, convive con complementos no permitidos; las reglas del comprobante
(`Moneda`, `ObjetoImp`, receptor y `UsoCFDI` del traslado, claves de servicio del ingreso) y las
del nodo `CartaPorte` (transporte internacional y regímenes aduaneros, distancia total,
registro ISTMO).

**Independent Test**: un fixture por código (`CCP-001` a `CCP-015`).

### Edge Cases

- Con un tipo de comprobante no permitido solo se reporta `CCP-001`.
- Un `cartaporte31:CartaPorte` dentro de la Addenda no se revisa.
- Con comercio exterior, el receptor distinto del emisor en un traslado lo reporta solo
  `CCE-003`.
- Comercio exterior, el Timbre Fiscal Digital, PFIC, impuestos locales y leyendas fiscales pueden
  convivir con Carta Porte.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `CartaPorte31.xsd` y `catCartaPorte.xsd` se incluyen y se compilan con el esquema
  del CFDI.
- **FR-002**: Complemento: `CCP-001` (`CP114`), `CCP-002` (`CP112`), `CCP-003` (`CP113`).
- **FR-003**: Comprobante: `CCP-004` (`CP103`, `CP104`), `CCP-005` (`CP106`), `CCP-006`
  (`CP107`), `CCP-007` (`CP109`), `CCP-008` (`CP110`), `CCP-009` (`CP111`).
- **FR-004**: Nodo CartaPorte: `CCP-010` (`CP116`), `CCP-011` (`CP117`, `CP118`, `CP169`),
  `CCP-012` (`CP119` a `CP124`), `CCP-013` (`CP125`), `CCP-014` (`CP126`), `CCP-015` (`CP127`).
- **FR-005**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `CCP-001` a `CCP-015`, severidad error. `XSD-003` cubre también Carta
  Porte 3.1.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: `valid/carta-porte.xml` es VÁLIDO y los demás fixtures válidos no cambian.
- **SC-003**: `cobertura-carta-porte.md` publicado con el estado de los 105 códigos.

## Assumptions

- La Matriz vigente es `Matriz_Errores_CCP_V31.xls` (descargada el 2026-12-18).
- `CP101`, `CP115` (XSD), `CP102` (`TIPO-003`) y `CP105` (`TOTAL-004`) ya están cubiertos.
- `CP108` (l_RFC) queda fuera de alcance.
