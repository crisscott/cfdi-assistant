# Research: Ubicaciones de Carta Porte 3.1 (v0.8)

## 1. Decisiones

- **Catálogo de estaciones**: el XSD revisa que `NumEstacion` sea clave de `c_Estaciones`, pero
  no su medio de transporte ni su nombre. Se copian la clave, la clave de transporte y la
  descripción de las 5280 estaciones en `c_Estaciones.txt` (una por línea, separadas por
  tabuladores).
- **Estaciones extranjeras**: las de descripción "Extranjera" (`PM120`, `EA2346`, `EF0001`).
- **Nombres**: `NombreEstacion` se compara con la descripción sin mayúsculas, acentos ni espacios
  repetidos, para no rechazar diferencias de captura.
- **Intermodal**: `CP135` y `CP140` prohíben la estación y su tipo "cuando exista el nodo
  Autotransporte", lo que choca con `CP136` y `CP140` cuando también hay marítimo, aéreo o
  ferroviario; solo se aplican cuando el autotransporte es el único transporte.
- **Ferroviario**: 5 destinos como mínimo (`CP129`), igual que el estándar y el instructivo.
- **Domicilios**: se reutilizan `Catalogs.ESTADOS`, `MUNICIPIOS` y `LOCALIDADES`.
- **Códigos**: `CP128` a `CP130` van en `CCP-016`; `CP135` y `CP136` en `CCP-020`; `CP137` y
  `CP138` en `CCP-021`.
- **Fuera de alcance**: `CP132` (l_RFC). **Candidatos**: `CP143`, `CP147`.

## 2. Fixtures

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `ccp-016/sin-origen.xml` | dos destinos y ningún origen | `CCP-016` |
| `ccp-017/sin-id-ubicacion.xml` | `CantidadTransporta` y origen sin `IDUbicacion` | `CCP-017` (y `CCP-047` desde la spec 021) |
| `ccp-018/sin-num-reg-id-trib.xml` | destino con RFC genérico extranjero sin `NumRegIdTrib` | `CCP-018` |
| `ccp-019/residencia-mex.xml` | `ResidenciaFiscal` MEX | `CCP-019` |
| `ccp-020/estacion-autotransporte.xml` | estación con solo autotransporte | `CCP-020` |
| `ccp-021/nombre-sin-estacion.xml` | `NombreEstacion` sin `NumEstacion` | `CCP-021` |
| `ccp-022/navegacion-autotransporte.xml` | `NavegacionTrafico` sin transporte marítimo | `CCP-022` |
| `ccp-023/tipo-estacion-autotransporte.xml` | `TipoEstacion` con solo autotransporte | `CCP-023` |
| `ccp-024/distancia-origen.xml` | `DistanciaRecorrida` en el origen | `CCP-024` |
| `ccp-025/sin-domicilio.xml` | origen sin `Domicilio` | `CCP-025` |
| `ccp-026/estado.xml` | estado TX con país MEX | `CCP-026` |
| `ccp-027/municipio.xml` | municipio 999 en HID | `CCP-027` |
| `ccp-028/localidad.xml` | localidad 99 en HID | `CCP-028` |
