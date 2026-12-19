# Feature Specification: Colonia y código postal de los domicilios en México (v0.9)

**Feature Branch**: `feat/domicilios-codigo-postal`

**Created**: 2026-12-18

**Status**: Draft

**Input**: Después de cerrar Carta Porte en v0.8, cubrir los candidatos que quedaban en las
Matrices de comercio exterior (`CCE129`, `CCE130`, `CCE136`, `CCE141`, `CCE145` y `CCE150`) y de
Carta Porte (`CP143`, `CP147`, `CP200` y `CP204`). Todos necesitan los catálogos `c_Colonia` y
`c_CodigoPostal`.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Domicilios del complemento de comercio exterior (Priority: P1)

Quien valida un CFDI con comercio exterior recibe un error cuando la colonia de un domicilio en
México no es del código postal, o cuando el código postal no corresponde al estado, municipio o
localidad del domicilio.

**Independent Test**: fixtures `cce-034/colonia.xml` y `cce-035/codigo-postal.xml`;
`valid/comercio-exterior.xml` sigue VÁLIDO.

---

### User Story 2 - Domicilios de Carta Porte (Priority: P1)

Lo mismo para los domicilios en México de las ubicaciones y de las figuras de transporte.

**Independent Test**: fixtures `ccp-061/colonia.xml` y `ccp-062/codigo-postal.xml`; los fixtures
válidos de Carta Porte siguen VÁLIDOS.

### Edge Cases

- Los códigos postales sin municipio o localidad en el catálogo no se comparan en esas columnas.
- En comercio exterior, una colonia de texto libre del receptor o del destinatario no se revisa.
  En Carta Porte sí se reporta.
- Si el estado, el municipio o la localidad ya están mal, no se revisan la colonia ni el código
  postal.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `CCE-034` (`CCE129`, `CCE136`, `CCE145`) y `CCE-035` (`CCE130`, `CCE141`,
  `CCE150`).
- **FR-002**: `CCP-061` (`CP143`, `CP200`) y `CCP-062` (`CP147`, `CP204`).
- **FR-003**: Los dos catálogos se cargan solo cuando un domicilio en México los necesita, sin red.
- **FR-004**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `CCE-034`, `CCE-035`, `CCP-061` y `CCP-062`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures válidos no tienen hallazgos.
- **SC-003**: Las coberturas de comercio exterior y Carta Porte quedan sin candidatos.
- **SC-004**: El jar de la CLI sigue por debajo de 20 MB.

## Assumptions

- Se usa el catálogo `catCFDI_V_4_20261204.xls` que ya respalda `c_Municipio` y `c_Localidad`.
