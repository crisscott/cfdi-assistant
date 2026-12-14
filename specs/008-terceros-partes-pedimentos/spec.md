# Feature Specification: Terceros, partes y pedimentos (v0.4)

**Feature Branch**: `feat/rules-terceros-partes-pedimentos`

**Created**: 2026-12-14

**Status**: Draft

**Input**: Candidatos de `docs/anexo20/cobertura.md` de los nodos hijos del concepto:
`ACuentaTerceros` (`CFDI40188`, `CFDI140223`), `Importe` de `Parte` (`CFDI40198`) y
`NumeroPedimento` de `InformacionAduanera` (`CFDI40194`, `40195`, `40199`, `40200`).

## User Scenarios & Testing *(mandatory)*

Un concepto puede llevar los datos del tercero por cuenta de quien se factura, las partes que lo
componen y el número de pedimento de importación. El XSD solo revisa su forma.

### User Story 1 - Pedimentos inválidos (Priority: P1)

Quien valida un CFDI de mercancía importada recibe un error cuando el número de pedimento no puede
existir: año posterior al del comprobante, aduana o patente fuera de catálogo, consecutivo cero, o
pedimento junto al complemento de comercio exterior.

**Why this priority**: el pedimento se captura a mano y el SAT lo rechaza con los catálogos.

**Independent Test**: un fixture válido con pedimento y uno por regla, en concepto y en parte.

**Acceptance Scenarios**:

1. **Given** un pedimento cuyo año (posiciones 1–2) es mayor que el de `Fecha`, **When** se
   valida, **Then** aparece un error que corresponde a `CFDI40194` (`CFDI40199` en una parte).
2. **Given** un pedimento con aduana (posiciones 5–6) fuera de `c_Aduana`, **Then** lo mismo.
3. **Given** un pedimento con patente (posiciones 9–12) fuera de `c_PatenteAduanal`, **Then** lo
   mismo.
4. **Given** un pedimento con consecutivo (últimos 6 dígitos) igual a cero, **Then** lo mismo.
5. **Given** un pedimento y el complemento de comercio exterior, **When** se valida, **Then**
   aparece un error que corresponde a `CFDI40195` (`CFDI40200` en una parte).

---

### User Story 2 - Terceros y partes (Priority: P2)

Quien valida un CFDI recibe un error cuando el tercero es el mismo emisor o receptor, cuando el
tercero extranjero genérico no tiene régimen 616, o cuando el importe de una parte no es su
cantidad por su valor unitario.

**Independent Test**: un fixture por regla.

**Acceptance Scenarios**:

1. **Given** `RfcACuentaTerceros` igual al RFC del emisor o del receptor, **When** se valida,
   **Then** aparece un error que corresponde a `CFDI40188`.
2. **Given** `RfcACuentaTerceros="EXT990101NI1"` con un régimen distinto de 616, **When** se
   valida, **Then** aparece un error que corresponde a `CFDI140223`.
3. **Given** una `Parte` con `Importe` fuera de los límites de `Cantidad × ValorUnitario`,
   **When** se valida, **Then** aparece un error que corresponde a `CFDI40198`.

### Edge Cases

- Un pedimento que no cumple el patrón del XSD no se revisa (lo reporta el XSD).
- Una `Fecha` que no se puede leer omite la regla del año.
- Una `Parte` sin `ValorUnitario` o sin `Importe` (son opcionales) no se revisa.
- Valores con espacios alrededor se leen sin ellos.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Error cuando el año del pedimento es mayor que los dos últimos dígitos del año de
  `Fecha`.
- **FR-002**: Error cuando la aduana del pedimento no es una clave vigente de `c_Aduana` a la
  `Fecha`.
- **FR-003**: Error cuando la patente del pedimento no está en `c_PatenteAduanal`.
- **FR-004**: Error cuando el consecutivo del pedimento es `000000`.
- **FR-005**: Error cuando hay `NumeroPedimento` y complemento de comercio exterior.
- **FR-006**: Error cuando `RfcACuentaTerceros` es igual al `Rfc` del emisor o del receptor.
- **FR-007**: Error cuando `RfcACuentaTerceros` es `EXT990101NI1` y
  `RegimenFiscalACuentaTerceros` no es 616.
- **FR-008**: Error cuando el `Importe` de una `Parte` está fuera de los límites del Anexo 20 para
  `Cantidad × ValorUnitario` (mismo cálculo que `TOTAL-002`).
- **FR-009**: Cada código nuevo tiene mensaje y referencia ES/EN, fixture y prueba; cada regla se
  respalda con un fragmento en `docs/anexo20/fragmentos/`.

### Key Entities

- **InformacionAduanera** (de concepto o de parte): `NumeroPedimento`.
- **ACuentaTerceros**: `RfcACuentaTerceros`, `RegimenFiscalACuentaTerceros`.
- **Parte**: `Cantidad`, `ValorUnitario`, `Importe`.
- **Hallazgos nuevos**: `ADUANA-001` a `ADUANA-005`, `TERC-001`, `TERC-002` y `TOTAL-011`,
  severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures existentes producen los mismos hallazgos; el fixture válido con tercero,
  pedimento y parte no produce ninguno.
- **SC-003**: `cobertura.md` marca como "Cubierto" los 7 códigos de la Matriz de este grupo.

## Assumptions

- Fuentes: Anexo 20 (2022) págs. 79 y 80, Matriz de errores (2026-03-25) y `c_Aduana`,
  `c_PatenteAduanal` y `c_NumPedimentoAduana` de `catCFDI` (2026-12-04).
- "Fecha actual" del Anexo se toma de `Fecha` del comprobante, nunca del reloj, para que el
  resultado no dependa del día en que se valida.
- En `c_NumPedimentoAduana` (2026-12-04) todas las filas tienen `Cantidad` 999999, que es el
  máximo que permite el patrón; por eso basta revisar que el consecutivo no sea cero.
- `c_PatenteAduanal` no tiene fechas de fin; se revisa que la patente exista.
