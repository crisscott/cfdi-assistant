# Feature Specification: Esquema del complemento de pagos y comprobante de pago (v0.5)

**Feature Branch**: `feat/pagos-esquema`

**Created**: 2026-12-14

**Status**: Draft

**Input**: v0.5 valida el contenido de los complementos, empezando por Pagos 2.0. Primera parte: el
esquema del complemento y las reglas del comprobante que lo lleva (`CRP201xx` de la Matriz de
errores del complemento de pagos).

## User Scenarios & Testing *(mandatory)*

Hoy un comprobante de pago solo da el aviso `XSD-002` ("complemento presente, no validado"): un
complemento mal formado pasa como válido.

### User Story 1 - Esquema del complemento (Priority: P1)

Quien valida un comprobante de pago recibe un error cuando el contenido de `pago20:Pagos` no cumple
el esquema oficial `Pagos20.xsd`, con la ruta del nodo o atributo.

**Independent Test**: un pago sin `FechaPago`.

**Acceptance Scenarios**:

1. **Given** un pago sin un atributo requerido o con un valor que el esquema rechaza, **When** se
   valida, **Then** aparece un error por cada problema, con la ruta dentro del complemento.
2. **Given** un pago que cumple el esquema, **When** se valida, **Then** ya no aparece el aviso
   `XSD-002` para el complemento de pagos.
3. **Given** otro complemento (por ejemplo, leyendas fiscales), **Then** sigue el aviso `XSD-002`.

---

### User Story 2 - Comprobante de pago (Priority: P1)

Quien valida un comprobante con complemento de pagos recibe un error por cada valor fijo del
comprobante, del receptor o del concepto que no corresponde, por cada atributo o nodo que no debe
llevar, y cuando el complemento falta, se repite o aparece en otro tipo de comprobante.

**Independent Test**: un fixture por código.

**Acceptance Scenarios**:

1. **Given** un comprobante I con complemento de pagos, **Then** aparece un error.
2. **Given** un comprobante P sin complemento o con dos, **Then** aparece un error.
3. **Given** un comprobante P con `Exportacion`, `Moneda`, `Total` o `UsoCFDI` distintos de 01,
   XXX, 0 y CP01, **Then** aparece un error por atributo.
4. **Given** un comprobante P con `CondicionesDePago`, `Descuento` o `TipoCambio` (con una moneda
   distinta de XXX), o un concepto con `NoIdentificacion` o `Unidad`, **Then** aparece un error.
5. **Given** un comprobante P con más de un concepto, con un concepto cuyos valores no son los
   fijos o con un nodo hijo distinto de `ACuentaTerceros`, **Then** aparece un error.

### Edge Cases

- Lo que ya revisan `TIPO-001` a `TIPO-005` y `MONEDA-003` no se repite.
- "0" y "1" se comparan como números; un valor que el esquema rechaza se omite.
- Un elemento sin namespace no rompe la validación.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El contenido de `pago20:Pagos` se valida contra `Pagos20.xsd` (copia local); cada
  error es un hallazgo de severidad error con la ruta y el detalle del validador.
- **FR-002**: El complemento de pagos no produce `XSD-002`; los demás complementos sí.
- **FR-003**: Error si el complemento de pagos aparece en un comprobante que no es P (`CRP20101`).
- **FR-004**: Error si un comprobante P no tiene exactamente un complemento de pagos.
- **FR-005**: Error por cada valor fijo del comprobante o del receptor que no se cumple
  (`CRP20102`, `20104`, `20110`; `UsoCFDI` CP01).
- **FR-006**: Error por cada atributo que el comprobante o el concepto no deben llevar
  (`CRP20107`, `20108`, `20109`, `20114`, `20117`).
- **FR-007**: Error si hay más de un concepto (`CRP20111`), por cada valor fijo del concepto
  (`CRP20113`, `20115`, `20116`, `20118`, `20119`, `20120`, `20122`) y por cada nodo hijo del
  concepto distinto de `ACuentaTerceros` (`CRP20112`, `20123`).
- **FR-008**: Cada código nuevo tiene mensaje y referencia ES/EN, fixture y prueba, y un fragmento
  oficial en `docs/anexo20/fragmentos/`.

### Key Entities

- **Hallazgos nuevos**: `XSD-003` y `PAGO-001` a `PAGO-007`, severidad error.
- **Cobertura**: `docs/anexo20/cobertura-pagos.md`, con los 103 códigos de la Matriz de pagos.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Un comprobante de pago correcto da VÁLIDO, sin avisos.
- **SC-003**: Los fixtures existentes producen los mismos hallazgos.
- **SC-004**: `cobertura-pagos.md` clasifica los 103 códigos de la Matriz de pagos.

## Assumptions

- Fuentes: Estándar del complemento de pagos 2.0 (revisión B), su Matriz de errores (revisión B) y
  `Pagos20.xsd` y `catPagos.xsd` oficiales, descargados el 2026-12-14 con permiso de Cristopher.
- La validación de esquema sigue sin red: los imports de `Pagos20.xsd` (`catCFDI.xsd`,
  `tdCFDI.xsd`) ya están incluidos.
