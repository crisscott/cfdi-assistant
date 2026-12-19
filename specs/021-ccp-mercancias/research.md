# Research: Mercancías de Carta Porte 3.1 (v0.8)

## 1. Decisiones

- **Material peligroso**: el XSD no trae la columna "Material Peligroso" de `c_ClaveProdServCP`;
  se copian las 2694 claves con 1 o "0,1". `CP155` pide el atributo para ambas; no exige un valor.
- **Pesos**: `CP149` y `CP150` (y `CP151` con `CP152`) pueden aplicar a la vez en un transporte
  intermodal; el total se acepta si coincide con cualquiera de las sumas. Las sumas son exactas
  (los pesos tienen 3 decimales en el XSD).
- **COFEPRIS**: los atributos de cada sector se exigen con ese sector y se rechazan sin él, como
  dicen las columnas de la Matriz ("en caso contrario se deben omitir").
- **Pedimento**: `ConceptoRules.parts` revisa año, aduana, patente y consecutivo del número de
  pedimento en cualquier ruta; se reutiliza para `NumPedimento` con los mismos códigos `ADUANA-*`.
- **Guías**: `CP177` se lee como "al menos una mercancía con `GuiasIdentificacion`".
- **Fixture marítimo**: `Cfdis.cartaPorteMaritimo()` cambia el autotransporte por un buque de
  cabotaje de Veracruz a Tampico (estaciones `PM100` y `PM097`), con `DetalleMercancia` y
  `PesoNetoTotal`; también servirá para la spec 022.
- **Fixtures previos**: los internacionales (`CCP-011`, `CCP-012`) llevan ahora `TipoMateria`;
  el de `CCP-017` da también `CCP-047`, porque su `CantidadTransporta` apunta a una ubicación sin
  `IDUbicacion`.

## 2. Fixtures

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `valid/carta-porte-maritimo.xml` | Traslado marítimo de cabotaje | — |
| `ccp-029/sin-transporte.xml` | sin nodo de transporte | `CCP-029` |
| `ccp-030/peso-bruto.xml` | `PesoBrutoTotal` 121.000 contra 120.500 | `CCP-030` |
| `ccp-031/peso-neto.xml` | marítimo con `PesoNetoTotal` 90.000 contra 100.000 | `CCP-031` |
| `ccp-032/logistica-maritimo.xml` | logística inversa en marítimo | `CCP-032` |
| `ccp-033/num-total.xml` | `NumTotalMercancias` 2 con una mercancía | `CCP-033` |
| `ccp-034/sin-material-peligroso.xml` | clave 12131500 sin `MaterialPeligroso` | `CCP-034` |
| `ccp-035/sin-cve-material.xml` | material peligroso Sí sin clave | `CCP-035` |
| `ccp-036/sin-embalaje.xml` | clave de material peligroso sin embalaje | `CCP-036` |
| `ccp-037/cofepris.xml` | sector 04 sin `NumCAS` | `CCP-037` |
| `ccp-038/permiso-nacional.xml` | `PermisoImportacion` en transporte nacional | `CCP-038` |
| `ccp-039/sin-moneda.xml` | `ValorMercancia` sin `Moneda` | `CCP-039` |
| `ccp-040/tipo-materia-nacional.xml` | `TipoMateria` en transporte nacional | `CCP-040` |
| `ccp-041/sin-documentacion.xml` | entrada sin documentación aduanera | `CCP-041` |
| `ccp-042/pedimento-salida.xml` | pedimento en una salida | `CCP-042` |
| `ccp-043/sin-num-pedimento.xml` | pedimento de entrada sin número | `CCP-043` |
| `ccp-044/sin-ident-doc.xml` | documento 02 sin `IdentDocAduanero` | `CCP-044` |
| `ccp-045/sin-rfc-impo.xml` | número de pedimento sin `RFCImpo` | `CCP-045` |
| `ccp-046/sin-guias.xml` | traslado de empaques sin guías | `CCP-046` |
| `ccp-047/id-origen.xml` | `IDOrigen` OR000009 inexistente | `CCP-047` |
| `ccp-048/cves-transporte.xml` | `CvesTransporte` con un solo transporte | `CCP-048` |
| `ccp-049/sin-detalle.xml` | marítimo sin `DetalleMercancia` | `CCP-049` |
