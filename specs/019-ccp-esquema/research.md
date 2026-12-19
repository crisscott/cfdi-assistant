# Research: Esquema y comprobante de Carta Porte 3.1 (v0.8)

## 1. Decisiones

- **Documentos**: estándar 3.1, Matriz de errores 3.1, libro de catálogos e instructivos de
  llenado, los vigentes en la página del complemento Carta Porte del SAT. El XSLT de Carta Porte
  3.1 ya estaba incluido y es idéntico al publicado.
- **Esquema**: `CartaPorte31.xsd` importa `catCFDI.xsd`, `tdCFDI.xsd`, `catComExt.xsd` y
  `catCartaPorte.xsd`; se resuelven contra las copias locales. Con eso, las claves de los
  catálogos del complemento (`c_CveTransporte`, `c_ConfigAutotransporte`, `c_ClaveProdServCP`,
  etc.) y los patrones de `IdCCP`, `IDUbicacion` y `PlacaVM` quedan en `XSD-003`.
- **Catálogos**: del `.xls` solo se copia la columna "ImpoExpo" de `c_RegimenAduanero`, que el XSD
  no trae.
- **Códigos**: `CP103` y `CP104` (moneda) van juntos en `CCP-004`; `CP117`, `CP118` y `CP169`
  (régimen y dirección) en `CCP-011`; `CP119` a `CP124` (atributos del transporte internacional)
  en `CCP-012`.
- **Lecturas**: `CP109` pide "alguna" de las claves de servicio: basta un concepto con una de
  ellas. `CP110` usa la lista del estándar, que agrega 78101905. `CP116` solo se reporta cuando el
  nodo aparece sin `TranspInternac` Sí; la obligación del régimen la cubre `CCP-011`.
- **Ya cubiertos**: `CP101` y `CP115` (versiones fijas en los XSD), `CP102` (`TIPO-003`), `CP105`
  (`TOTAL-004`) y el nodo `Impuestos` de `CP106` (`IMP-007`, `IMP-008`).
- **Fuera de alcance**: `CP108` (l_RFC).
- **Datos de prueba**: traslado de `EKU9003173C9` a sí mismo, de Pachuca a la Ciudad de México
  con autotransporte (`C2`, permiso `TPAF02`), y operador con el RFC de prueba `XOJI740919U48`.

## 2. Fixtures

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `valid/carta-porte.xml` | Traslado nacional con autotransporte, 95.50 km | — |
| `xsd-003/carta-porte-sin-peso.xml` | sin `PesoBrutoTotal` | `XSD-003` |
| `ccp-001/pago.xml` | el complemento en un comprobante P | `CCP-001` |
| `ccp-002/dos-complementos.xml` | el complemento dos veces | `CCP-002` |
| `ccp-003/otro-complemento.xml` | con el complemento de divisas | `CCP-003` (y `XSD-002`) |
| `ccp-004/moneda-traslado.xml` | traslado en MXN | `CCP-004` |
| `ccp-005/objeto-imp.xml` | concepto con ObjetoImp 06 | `CCP-005` |
| `ccp-006/receptor-traslado.xml` | traslado a un receptor distinto del emisor | `CCP-006` |
| `ccp-007/clave-ingreso.xml` | ingreso sin clave de servicio de transporte | `CCP-007` |
| `ccp-008/intermodal.xml` | ingreso con clave intermodal y un solo transporte | `CCP-008` |
| `ccp-009/uso-cfdi.xml` | traslado con UsoCFDI G03 | `CCP-009` |
| `ccp-010/regimenes-nacional.xml` | RegimenesAduaneros con TranspInternac No | `CCP-010` |
| `ccp-011/regimen-salida.xml` | salida con régimen IMD (de entrada) | `CCP-011` |
| `ccp-012/sin-entrada-salida.xml` | TranspInternac Sí sin EntradaSalidaMerc | `CCP-012` |
| `ccp-013/sin-distancia.xml` | autotransporte sin TotalDistRec | `CCP-013` |
| `ccp-014/distancia.xml` | TotalDistRec 100.00 contra 95.50 | `CCP-014` |
| `ccp-015/polo-sin-istmo.xml` | UbicacionPoloOrigen sin RegistroISTMO | `CCP-015` |
