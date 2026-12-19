# Feature Specification: Mercancías de Carta Porte 3.1 (v0.8)

**Feature Branch**: `feat/ccp-mercancias`

**Created**: 2026-12-18

**Status**: Draft

**Input**: Tercera parte de v0.8: las reglas del nodo `Mercancias` del complemento Carta Porte
3.1 y de cada mercancía (`CP148` a `CP181` de su Matriz de errores, salvo `CP169`, que cubrió la
spec 019).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Totales del nodo Mercancias (Priority: P1)

Quien valida una Carta Porte recibe un error cuando no hay medio de transporte, los pesos totales
no cuadran con las mercancías (o con los carros del ferrocarril), el número de mercancías no
coincide o la logística inversa aparece sin autotransporte.

**Independent Test**: un fixture por código (`CCP-029` a `CCP-033`); `valid/carta-porte-maritimo.xml`
es VÁLIDO.

---

### User Story 2 - Cada mercancía (Priority: P1)

Errores cuando faltan o sobran los datos de material peligroso, los de COFEPRIS de cada sector y
los de importación, el valor y la moneda, el tipo de materia, la documentación aduanera (y sus
pedimentos), las guías de identificación de empaques, las ubicaciones o claves de transporte de
`CantidadTransporta` y el detalle de la mercancía del transporte marítimo.

**Independent Test**: un fixture por código (`CCP-034` a `CCP-049`).

### Edge Cases

- Con varios medios de transporte, el peso total se acepta si coincide con cualquiera de las
  sumas que aplican.
- El número de pedimento de la documentación aduanera se revisa con `ADUANA-001` a `ADUANA-004`.
- Una mercancía de exportación (salida) puede llevar documentación aduanera, pero no pedimento.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Totales: `CCP-029` (`CP148`), `CCP-030` (`CP149`, `CP150`), `CCP-031` (`CP151`,
  `CP152`), `CCP-032` (`CP153`), `CCP-033` (`CP154`).
- **FR-002**: Material peligroso: `CCP-034` (`CP155`), `CCP-035` (`CP156`), `CCP-036` (`CP157`),
  con la columna "Material Peligroso" de `c_ClaveProdServCP`.
- **FR-003**: COFEPRIS e importación: `CCP-037` (`CP159` a `CP163`), `CCP-038` (`CP164` a
  `CP166`).
- **FR-004**: `CCP-039` (`CP167`, `CP168`), `CCP-040` (`CP170`, `CP171`).
- **FR-005**: Documentación aduanera: `CCP-041` (`CP172`), `CCP-042` (`CP173`), `CCP-043`
  (`CP174`), `CCP-044` (`CP175`), `CCP-045` (`CP176`).
- **FR-006**: `CCP-046` (`CP177`), `CCP-047` (`CP178`, `CP179`), `CCP-048` (`CP180`), `CCP-049`
  (`CP181`).
- **FR-007**: Cada código con mensaje ES/EN, fixture, prueba y fragmento oficial.

### Key Entities

- **Hallazgos nuevos**: `CCP-029` a `CCP-049`, severidad error. `ADUANA-001` a `ADUANA-004`
  cubren también `NumPedimento`.

## Success Criteria *(mandatory)*

- **SC-001**: Cada código nuevo se detecta en el 100% de sus fixtures.
- **SC-002**: Los fixtures válidos, incluido el nuevo marítimo, no tienen hallazgos.
- **SC-003**: `cobertura-carta-porte.md` actualizado: 77 cubiertos.

## Assumptions

- `CP158` lo revisa el XSD. De `CP174` queda fuera el consecutivo máximo por aduana
  (`c_NumPedimentoAduana`), como en `ADUANA-004`; de `CP176`, la lista l_RFC.
