# Feature Specification: Medios de transporte y figuras de Carta Porte 3.1 (v0.8)

**Feature Branch**: `feat/ccp-transporte`

**Created**: 2026-12-18

**Status**: Draft

**Input**: Cuarta y última parte de Carta Porte en v0.8: las reglas de los medios de transporte
(autotransporte, marítimo, aéreo y ferroviario) y de `FiguraTransporte` (`CP182` a `CP204` de su
Matriz de errores).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Medios de transporte (Priority: P1)

Quien valida una Carta Porte recibe un error cuando el seguro ambiental no cuadra con el
material peligroso, los remolques no corresponden a la configuración vehicular, falta el permiso
de navegación de un buque extranjero, un contenedor de ferri trae datos de otro tipo (o al revés),
falta el registro fiscal del embarcador extranjero del transporte aéreo, las toneladas de un carro
no cuadran con sus contenedores o un servicio intermodal no trae contenedores.

**Independent Test**: un fixture por código (`CCP-050` a `CCP-056`);
`valid/carta-porte-aereo.xml` y `valid/carta-porte-ferroviario.xml` son VÁLIDOS.

---

### User Story 2 - Figuras de transporte (Priority: P1)

Errores cuando un autotransporte no tiene operador, falta o sobra la licencia, el registro o la
residencia fiscal de una figura extranjera, las partes del transporte de un propietario o
arrendador, o el estado, municipio o localidad del domicilio de una figura no son del catálogo.

**Independent Test**: un fixture por código (`CCP-057` a `CCP-060`); los domicilios se prueban
con `CartaPorteTransporteRulesTest`.

### Edge Cases

- Sin nodo `FiguraTransporte` en un autotransporte se reporta lo mismo que sin operador.
- Los domicilios de las figuras usan los mismos códigos que los de las ubicaciones.
- La residencia fiscal de una figura nunca puede ser `MEX`; sin `NumRegIdTribFigura` no va.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Autotransporte: `CCP-050` (`CP182`, `CP183`), `CCP-051` (`CP184`, con la columna
  "Remolque" de `c_ConfigAutotransporte`).
- **FR-002**: Marítimo: `CCP-052` (`CP185`), `CCP-053` (`CP186`, `CP187`).
- **FR-003**: Aéreo: `CCP-054` (`CP189`, `CP190`).
- **FR-004**: Ferroviario: `CCP-055` (`CP191`), `CCP-056` (`CP192`, con la columna "Contenedor" de
  `c_TipoDeServicio`).
- **FR-005**: Figuras: `CCP-057` (`CP193`, `CP194`), `CCP-058` (`CP196`), `CCP-059` (`CP197`,
  `CP198`), `CCP-060` (`CP199`); domicilios con `CCP-026` a `CCP-028` (`CP201` a `CP203`).
- **FR-006**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `CCP-050` a `CCP-060`, severidad error. `CCP-026` a `CCP-028` cubren
  también el domicilio de las figuras.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures válidos, incluidos los nuevos aéreo y ferroviario, no tienen hallazgos.
- **SC-003**: `cobertura-carta-porte.md` actualizado: 96 cubiertos y ningún candidato de la v0.8
  salvo los de `c_Colonia` y `c_CodigoPostal`.

## Assumptions

- `CP188` y `CP195` (lista l_RFC) quedan fuera de alcance. `CP200` (`c_Colonia`) y `CP204`
  (`c_CodigoPostal`) quedan como candidatos junto con `CP143` y `CP147`.
