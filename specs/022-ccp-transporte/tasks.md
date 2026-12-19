---

description: "Tareas de los medios de transporte y figuras de Carta Porte 3.1 (CCP-050 a CCP-060)"
---

# Tasks: Medios de transporte y figuras de Carta Porte 3.1 (v0.8)

**Input**: `specs/022-ccp-transporte/`. Fixtures: [research.md](research.md) §2.

## Phase 1: Setup

- [X] T001 Leer las columnas "Remolque" de `c_ConfigAutotransporte` y "Contenedor" de `c_TipoDeServicio` y anotarlas en el fragmento

## Phase 2: Foundational

- [X] T002 [P] Crear `docs/anexo20/fragmentos/carta-porte-transporte.md` y actualizar `docs/anexo20/cobertura-carta-porte.md`
- [X] T003 `CCP_050` a `CCP_060` en `FindingCode.java` con mensajes ES/EN; `CartaPorteTransporteRules.java` llamada desde `CfdiValidator.java`; `CartaPorteUbicacionRules.keys` para los domicilios

## Phase 3: User Story 1 - Medios de transporte (P1)

- [X] T004 [US1] `Cfdis.cartaPorteAereo()`, `Cfdis.cartaPorteFerroviario()` y sus fixtures válidos; fixtures `CCP_050` a `CCP_056` y pruebas en `CartaPorteTransporteRulesTest.java`; reglas de `Seguros.AseguraMedAmbiente`, `Seguros.PolizaMedAmbiente`, `Autotransporte.Remolques`, `TransporteMaritimo.PermisoTempNavegacion`, `Contenedor.*`, `TransporteAereo.NumRegIdTribEmbarc`, `TransporteAereo.ResidenciaFiscalEmbarc`, `Carro.ToneladasNetasCarro` y `Carro.Contenedor`

## Phase 4: User Story 2 - Figuras (P1)

- [X] T005 [US2] Fixtures `CCP_057` a `CCP_060` y pruebas; reglas de `FiguraTransporte`, `TiposFigura.NumLicencia`, `TiposFigura.NumRegIdTribFigura`, `TiposFigura.ResidenciaFiscalFigura`, `TiposFigura.PartesTransporte` y `TiposFigura.Domicilio`

## Phase 5: Polish

- [X] T006 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
