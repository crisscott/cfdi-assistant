# Research: Esquema y comprobante de comercio exterior (v0.7)

## 1. Decisiones

- **Documentos**: estándar 2.0, Matriz de errores 2.0 y guía de llenado, los vigentes en la página
  del complemento de comercio exterior del SAT. El XSLT de comercio exterior 2.0 ya estaba incluido
  y es idéntico al publicado.
- **Esquema**: `ComercioExterior20.xsd` importa `catCFDI.xsd`, `tdCFDI.xsd` y `catComExt.xsd`; se
  resuelven contra las copias locales. Con eso, las claves de `c_MotivoTraslado`,
  `c_ClavePedimento`, `c_INCOTERM`, `c_FraccionArancelaria` y `c_UnidadAduana`, y las del
  domicilio del emisor (`c_Estado`, `c_Municipio`, `c_Localidad`, `c_Colonia`, `c_CodigoPostal`),
  quedan en `XSD-003`.
- **Catálogos**: la página del complemento no publica `catComExt.xls`; las columnas que solo
  vienen ahí (vigencia y "UMT" de `c_FraccionArancelaria`: `CCE161`, `CCE162`, `CCE167`) quedan
  fuera de alcance. La lista de la Unión Europea sale de la columna "Agrupaciones" de `c_Pais`.
- **Códigos**: se agrupan como en nómina: nodos que no van (`CCE-002`), unicidad y posición del
  complemento (`CCE-005`), y `MotivoTraslado` con `Propietario` en uno solo (`CCE-007`).
- **Ya cubiertos**: `CCE104` y `CCE105` (`EXT-007`, `EXT-008`) y `CCE109` (`IMP-007`).
- **Fuera de alcance**: `CCE107` (l_RFC), `CCE121` (tipo de cambio del DOF).
- **Fixtures existentes**: `BrokenCfdis.withComercioExterior` arma un complemento válido para
  cualquier comprobante (cada concepto con `NoIdentificacion` y una mercancía con `ValorDolares`
  0, como servicio fuera del valor en aduana); `ADUANA-005` ya no usa terceros para no provocar
  `CCE-002`.
- **Datos de prueba**: el receptor usa el RFC genérico `XEXX010101000` con domicilio ficticio en
  Texas; el emisor, `EKU9003173C9` en Hidalgo.

## 2. Fixtures

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `valid/comercio-exterior.xml` | Exportación de dos mercancías en USD, IVA 0 %, TotalUSD 1250.00 | — |
| `xsd-003/comercio-exterior-sin-total-usd.xml` | sin `TotalUSD` | `XSD-003` |
| `cce-001/pago.xml` | el complemento en un comprobante P | `CCE-001` (y `EXT-008`) |
| `cce-002/cuenta-predial.xml` | concepto con CuentaPredial | `CCE-002` |
| `cce-003/receptor-traslado.xml` | traslado a un receptor distinto del emisor | `CCE-003` |
| `cce-004/objeto-imp-traslado.xml` | traslado con ObjetoImp 03 | `CCE-004` |
| `cce-005/dos-complementos.xml` | el complemento dos veces | `CCE-005` |
| `cce-006/otro-complemento.xml` | con el complemento de divisas | `CCE-006` (y `XSD-002`) |
| `cce-007/motivo-ingreso.xml` | ingreso con MotivoTraslado 02 | `CCE-007` |
| `cce-008/sin-relacionados.xml` | traslado con MotivoTraslado 01 sin CfdiRelacionados | `CCE-008` |
| `cce-009/sin-num-certificado.xml` | CertificadoOrigen 1 sin NumCertificadoOrigen | `CCE-009` |
| `cce-010/exportador-confiable.xml` | NumeroExportadorConfiable con receptor en USA | `CCE-010` |
| `cce-011/sin-incoterm.xml` | Exportacion 02 sin Incoterm | `CCE-011` |
