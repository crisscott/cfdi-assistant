---

description: "Tareas de las mercancías de Carta Porte 3.1 (CCP-029 a CCP-049)"
---

# Tasks: Mercancías de Carta Porte 3.1 (v0.8)

**Input**: `specs/021-ccp-mercancias/`. Fixtures: [research.md](research.md) §2.

## Phase 1: Setup

- [X] T001 Copiar la columna "Material Peligroso" de `c_ClaveProdServCP` en `cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/c_ClaveProdServCP_MaterialPeligroso.txt` y registrarla en `NOTICE`

## Phase 2: Foundational

- [X] T002 [P] Crear `docs/anexo20/fragmentos/carta-porte-mercancias.md` y actualizar `docs/anexo20/cobertura-carta-porte.md`
- [X] T003 `CCP_029` a `CCP_049` en `FindingCode.java` con mensajes ES/EN; `CartaPorteMercanciaRules.java` llamada desde `CfdiValidator.java`; `ConceptoRules.parts` para las partes del pedimento

## Phase 3: User Story 1 - Totales (P1)

- [X] T004 [US1] `Cfdis.cartaPorteMaritimo()` y fixture `CARTA_PORTE_MARITIMO_VALIDO`; fixtures `CCP_029` a `CCP_033` y pruebas en `CartaPorteMercanciaRulesTest.java`; reglas de `Mercancias`, `Mercancias.PesoBrutoTotal`, `Mercancias.PesoNetoTotal`, `Mercancias.LogisticaInversaRecoleccionDevolucion` y `Mercancias.NumTotalMercancias`

## Phase 4: User Story 2 - Cada mercancía (P1)

- [X] T005 [US2] Fixtures `CCP_034` a `CCP_049` y pruebas; reglas según data-model.md (campos `Mercancia.MaterialPeligroso`, `Mercancia.CveMaterialPeligroso`, `Mercancia.Embalaje`, atributos COFEPRIS y de importación, `Mercancia.ValorMercancia`, `Mercancia.TipoMateria`, `Mercancia.DocumentacionAduanera`, `DocumentacionAduanera.TipoDocumento`, `DocumentacionAduanera.NumPedimento`, `DocumentacionAduanera.IdentDocAduanero`, `DocumentacionAduanera.RFCImpo`, `Mercancia.GuiasIdentificacion`, `CantidadTransporta.IDOrigen`, `CantidadTransporta.CvesTransporte`, `Mercancia.DetalleMercancia`)

## Phase 5: Polish

- [X] T006 Prueba manual del quickstart, `./mvnw verify` y `/code-review`
