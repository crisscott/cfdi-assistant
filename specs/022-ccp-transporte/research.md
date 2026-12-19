# Research: Medios de transporte y figuras de Carta Porte 3.1 (v0.8)

## 1. Decisiones

- **Catálogos**: el XSD no trae las columnas "Remolque" ni "Contenedor"; son 23 y 2 claves, así
  que viven como constantes de `CartaPorteTransporteRules` en lugar de un recurso.
- **Ferri**: con `CM011` se exigen `IdCCPRelacionado`, `PlacaVMCCP` y `FechaCertificacionCCP` y se
  rechazan `MatriculaContenedor` y `NumPrecinto`; con otro tipo, al revés, como dice la parte "en
  caso contrario" de `CP186`.
- **Toneladas**: `CP191` convierte la suma de kilogramos a toneladas (÷ 1000) y compara como
  número.
- **Operador**: `CP193` y `CP194` se reportan con un solo código (`CCP-057`).
- **Residencias**: con `NumRegIdTrib...` la residencia es obligatoria y distinta de `MEX`; la de
  la figura se rechaza sin `NumRegIdTribFigura` (`CP198`), la del embarcador no (`CP190` no lo pide).
- **Domicilios de figuras**: `CartaPorteUbicacionRules.keys` revisa cualquier domicilio de Carta
  Porte, con `CCP-026` a `CCP-028`.
- **Fixtures nuevos**: `Cfdis.cartaPorteAereo()` (aeropuertos `EA0426` y `EA0448`, concesión
  `TPTA01`, valor de la mercancía) y `Cfdis.cartaPorteFerroviario()` (un carro de 0.100 t, cuatro
  estaciones intermedias y un destino final). Los fixtures de `CCP-035` y `CCP-036` llevan ahora el
  seguro ambiental, porque su mercancía es material peligroso.
- **XSD-003**: su referencia ahora menciona `CartaPorte31.xsd`, que se valida desde la spec 019.

## 2. Fixtures

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `valid/carta-porte-aereo.xml` | Traslado aéreo | — |
| `valid/carta-porte-ferroviario.xml` | Traslado ferroviario | — |
| `ccp-050/seguro-ambiental.xml` | seguro ambiental sin material peligroso | `CCP-050` |
| `ccp-051/sin-remolques.xml` | configuración `T3S2` sin remolques | `CCP-051` |
| `ccp-052/sin-permiso-navegacion.xml` | buque `USA` sin permiso temporal | `CCP-052` |
| `ccp-053/contenedor-ferri.xml` | contenedor `CM005` con `IdCCPRelacionado` | `CCP-053` |
| `ccp-054/sin-num-reg-id-trib.xml` | aéreo sin `RFCEmbarcador` ni `NumRegIdTribEmbarc` | `CCP-054` |
| `ccp-055/toneladas.xml` | contenedor de 50 kg en un carro de 0.100 t | `CCP-055` |
| `ccp-056/sin-contenedor.xml` | servicio intermodal `TS02` sin contenedores | `CCP-056` |
| `ccp-057/sin-operador.xml` | la única figura es `04` | `CCP-057` |
| `ccp-058/sin-licencia.xml` | operador sin `NumLicencia` | `CCP-058` |
| `ccp-059/sin-num-reg-id-trib.xml` | figura sin RFC ni `NumRegIdTribFigura` | `CCP-059` |
| `ccp-060/sin-partes.xml` | propietario (`02`) sin `PartesTransporte` | `CCP-060` |
