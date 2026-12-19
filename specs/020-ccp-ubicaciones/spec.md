# Feature Specification: Ubicaciones de Carta Porte 3.1 (v0.8)

**Feature Branch**: `feat/ccp-ubicaciones`

**Created**: 2026-12-18

**Status**: Draft

**Input**: Segunda parte de v0.8: las reglas de las ubicaciones y sus domicilios del complemento
Carta Porte 3.1 (`CP128` a `CP147` de su Matriz de errores).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Ubicaciones (Priority: P1)

Quien valida una Carta Porte recibe un error cuando faltan el origen o los destinos que pide el
medio de transporte, falta `IDUbicacion` con `CantidadTransporta`, los datos del remitente o
destinatario extranjero no van juntos, la estación no corresponde al medio de transporte o a su
nombre en el catálogo, o `NavegacionTrafico`, `TipoEstacion` y `DistanciaRecorrida` aparecen
donde no van o faltan donde van.

**Independent Test**: un fixture por código (`CCP-016` a `CCP-024`).

---

### User Story 2 - Domicilios (Priority: P1)

Errores cuando una ubicación no tiene domicilio (o lo tiene en una estación ferroviaria
intermedia) y cuando el estado, el municipio o la localidad de un domicilio en México, Estados
Unidos o Canadá no son claves del catálogo del país o del estado.

**Independent Test**: un fixture por código (`CCP-025` a `CCP-028`).

### Edge Cases

- Las reglas solo corren con un complemento en un comprobante I o T (si no, ya está `CCP-001`).
- Con varios medios de transporte (intermodal), cada regla usa todos los que existan; la
  estación y su tipo solo se prohíben cuando el autotransporte es el único.
- Una estación extranjera lleva su nombre real (no "Extranjera") y no lleva `TipoEstacion`.
- Un domicilio fuera de México, Estados Unidos y Canadá es texto libre.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Ubicaciones: `CCP-016` (`CP128` a `CP130`), `CCP-017` (`CP131`), `CCP-018`
  (`CP133`), `CCP-019` (`CP134`).
- **FR-002**: Estaciones: `CCP-020` (`CP135`, `CP136`), `CCP-021` (`CP137`, `CP138`), `CCP-023`
  (`CP140`), con el catálogo `c_Estaciones`.
- **FR-003**: `CCP-022` (`CP139`), `CCP-024` (`CP141`).
- **FR-004**: Domicilio: `CCP-025` (`CP142`), `CCP-026` (`CP146`), `CCP-027` (`CP145`),
  `CCP-028` (`CP144`).
- **FR-005**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `CCP-016` a `CCP-028`, severidad error.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures válidos no cambian.
- **SC-003**: `cobertura-carta-porte.md` actualizado: 44 cubiertos.

## Assumptions

- `CP129` pide 5 destinos con transporte ferroviario, como el estándar y el instructivo de
  llenado ferroviario.
- `CP132` (l_RFC) queda fuera de alcance; `CP143` (`c_Colonia`) y `CP147` (`c_CodigoPostal`)
  quedan como candidatos.
