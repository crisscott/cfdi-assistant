# Feature Specification: Reglas del comprobante global (InformacionGlobal)

**Feature Branch**: `feat/rules-global`

**Created**: 2026-12-10

**Status**: Draft

**Input**: User description: "Reglas del comprobante global (InformacionGlobal), códigos GLOBAL-001 a GLOBAL-005, según docs/specs/v0.2.md §3.2 y docs/anexo20/fragmentos/informacion-global.md"

## User Scenarios & Testing *(mandatory)*

Un comprobante global es la factura de tipo Ingreso que un contribuyente emite a "público en
general" para amparar las ventas que no facturó de forma individual. El SAT la rechaza al timbrar
si el nodo `InformacionGlobal` falta o es incongruente. Hoy la herramienta no revisa estas reglas,
así que un CFDI global mal armado sale como válido.

Se considera **receptor público en general** al que tiene exactamente `Rfc="XAXX010101000"` y
`Nombre="PUBLICO EN GENERAL"`, como lo escribe el Anexo 20.

### User Story 1 - Detectar un comprobante global sin InformacionGlobal (Priority: P1)

Quien valida un CFDI de tipo Ingreso emitido a público en general recibe un error si el
comprobante no trae el nodo `InformacionGlobal`, con la referencia al Anexo 20.

**Why this priority**: es el error más común y más grave: sin el nodo, el SAT rechaza el CFDI.

**Independent Test**: validar un fixture de Ingreso a público en general sin el nodo y comprobar
que el veredicto es inválido con `GLOBAL-001`.

**Acceptance Scenarios**:

1. **Given** un CFDI de tipo `I` con receptor público en general y sin `InformacionGlobal`,
   **When** se valida, **Then** el veredicto es inválido y aparece `GLOBAL-001` (error).
2. **Given** un CFDI de tipo `I` con receptor público en general y con `InformacionGlobal`
   correcto, **When** se valida, **Then** no aparece ningún hallazgo `GLOBAL-*`.
3. **Given** un CFDI de tipo `E` con receptor público en general y sin `InformacionGlobal`,
   **When** se valida, **Then** no aparece `GLOBAL-001`.

---

### User Story 2 - Detectar periodos incongruentes (Priority: P2)

Quien valida un comprobante global recibe un error cuando los atributos del periodo no cuadran
entre sí: los meses con la periodicidad, el año con la fecha del comprobante y la periodicidad
bimestral con el régimen fiscal del emisor.

**Why this priority**: son errores de llenado frecuentes que el XSD no detecta porque cada valor,
por separado, es una clave válida del catálogo.

**Independent Test**: validar un fixture por regla (`GLOBAL-002`, `GLOBAL-003`, `GLOBAL-004`) y
comprobar que cada uno produce solo su código.

**Acceptance Scenarios**:

1. **Given** `Periodicidad="05"` y `Meses="03"`, **When** se valida, **Then** aparece `GLOBAL-002`
   (si el emisor no tiene régimen `621`, también aparece `GLOBAL-004`).
2. **Given** `Periodicidad="04"` y `Meses="14"`, **When** se valida, **Then** aparece `GLOBAL-002`.
3. **Given** `Periodicidad="05"` y `Meses` entre `13` y `18`, **When** se valida, **Then** no
   aparece `GLOBAL-002`.
4. **Given** una `Fecha` de 2026 y `Año="2027"`, **When** se valida, **Then** aparece `GLOBAL-003`.
5. **Given** una `Fecha` de 2026 y `Año="2020"`, **When** se valida, **Then** aparece `GLOBAL-003`.
6. **Given** una `Fecha` de 2026 y `Año` entre `2021` y `2026`, **When** se valida, **Then** no
   aparece `GLOBAL-003`.
7. **Given** `Periodicidad="05"` y un emisor con `RegimenFiscal` distinto de `621`, **When** se
   valida, **Then** aparece `GLOBAL-004`.

---

### User Story 3 - Detectar "PUBLICO EN GENERAL" con un RFC que no es el genérico (Priority: P3)

Quien valida un CFDI cuyo receptor se llama "PUBLICO EN GENERAL" pero trae un RFC distinto de
`XAXX010101000` recibe un error.

**Why this priority**: es menos común, pero el SAT lo rechaza y suele indicar que se copió el
nombre del receptor genérico con el RFC de otro cliente.

**Independent Test**: validar un fixture con ese receptor y comprobar `GLOBAL-005`.

**Acceptance Scenarios**:

1. **Given** un receptor con `Nombre="PUBLICO EN GENERAL"` y un RFC ficticio de persona moral,
   **When** se valida, **Then** aparece `GLOBAL-005` y no aparece `GLOBAL-001`.
2. **Given** un receptor con RFC `XAXX010101000` y otro nombre, **When** se valida, **Then** no
   aparece `GLOBAL-005`.

---

### Edge Cases

- Varias reglas pueden fallar a la vez (por ejemplo, `GLOBAL-002` y `GLOBAL-004` con periodicidad
  bimestral): se reportan todos los hallazgos, no solo el primero.
- `InformacionGlobal` presente con un receptor que no es público en general: no es un error (el
  Anexo 20 no lo prohíbe) y las reglas `GLOBAL-002` a `GLOBAL-004` se revisan igual.
- Nombre con acento, minúsculas o espacios extra ("PÚBLICO EN GENERAL"): no se considera público
  en general en esta versión; queda anotado como candidato para un aviso futuro.
- Valores que el XSD ya rechaza (atributo ausente, `Periodicidad` o `Meses` fuera de catálogo,
  `Año` menor a 2019, `Fecha` ilegible, régimen fiscal desconocido): la regla `GLOBAL-*`
  afectada se omite para no repetir el error del esquema (FR-009). Las condiciones exactas están
  en `data-model.md`.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE reportar `GLOBAL-001` (error) cuando `TipoDeComprobante="I"`, el
  receptor es público en general y no existe el nodo `InformacionGlobal`.
- **FR-002**: El sistema DEBE reportar `GLOBAL-002` (error) cuando `Periodicidad="05"` y `Meses`
  no está entre `13` y `18`, o cuando `Periodicidad` es distinta de `05` y `Meses` no está entre
  `01` y `12`.
- **FR-003**: El sistema DEBE reportar `GLOBAL-003` (error) cuando `Año` es posterior al año de
  `Fecha` o anterior a ese año menos 5. El año se toma de `Fecha`, nunca del reloj del sistema.
- **FR-004**: El sistema DEBE reportar `GLOBAL-004` (error) cuando `Periodicidad="05"` y el
  `RegimenFiscal` del emisor es distinto de `621`.
- **FR-005**: El sistema DEBE reportar `GLOBAL-005` (error) cuando el receptor tiene
  `Nombre="PUBLICO EN GENERAL"` y un `Rfc` distinto de `XAXX010101000`.
- **FR-006**: Las comparaciones de valores (RFC, nombre, claves) DEBEN ser exactas.
- **FR-007**: Cada hallazgo DEBE incluir la ruta del nodo o atributo afectado, el valor esperado y
  el encontrado cuando apliquen, y la referencia al Anexo 20.
- **FR-008**: Cada código DEBE tener mensaje y referencia en español de México y en inglés, y
  estar disponible para la explicación de códigos del servidor MCP.
- **FR-009**: El sistema NO DEBE repetir validaciones que ya hace el XSD (atributos requeridos,
  claves de `c_Periodicidad` y `c_Meses`, `Año` mínimo): una regla `GLOBAL-*` se omite cuando el
  valor que necesita ya es un error de esquema.
- **FR-010**: Los códigos y el formato del reporte de v0.1 NO DEBEN cambiar; la versión del
  esquema del reporte se mantiene.
- **FR-011**: Cada código DEBE tener al menos un fixture ficticio que lo provoca y una prueba.

### Key Entities

- **Receptor público en general**: receptor con `Rfc="XAXX010101000"` y
  `Nombre="PUBLICO EN GENERAL"`.
- **InformacionGlobal**: nodo con `Periodicidad`, `Meses` y `Año` que describe el periodo que
  ampara el comprobante global.
- **Hallazgo GLOBAL-***: familia nueva de cinco códigos de severidad error.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Los 5 códigos `GLOBAL-001` a `GLOBAL-005` se detectan en el 100% de sus fixtures
  de prueba.
- **SC-002**: Un comprobante global correcto (Ingreso, público en general, periodo congruente)
  produce 0 hallazgos `GLOBAL-*`.
- **SC-003**: Los fixtures válidos existentes de v0.1 siguen siendo válidos y producen los mismos
  hallazgos que antes.
- **SC-004**: Cada hallazgo nuevo se muestra con mensaje y referencia al Anexo 20 en los dos
  idiomas, sin textos faltantes.
- **SC-005**: El resultado de validar el mismo CFDI es idéntico sin importar la fecha en que se
  valide.

## Assumptions

- Fuente: Anexo 20 (págs. 73–74) y Matriz de errores del CFDI 4.0 (2026-03-25), citados en
  `docs/anexo20/fragmentos/informacion-global.md`. Donde difieren, se sigue la matriz (spec v0.2
  §9, decisión 5): `GLOBAL-001` solo aplica a Ingreso y `GLOBAL-003` admite hasta 5 ejercicios
  anteriores.
- `RegimenFiscal` se refiere al del nodo `Emisor`.
- No se implementa la regla inversa (nodo presente con receptor que no es público en general).
- Los fixtures usan solo datos ficticios y los CSD de prueba del SAT.
- Las reglas viven junto a las reglas de negocio existentes y se ejecutan en la misma validación;
  no hay opción nueva en la CLI ni en el MCP.
