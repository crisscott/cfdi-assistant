# Research: Esquema del complemento de pagos y comprobante de pago (v0.5)

## 1. Cómo validar el complemento

- **Decision**: compilar un solo `Schema` con `cfdv40.xsd` y `Pagos20.xsd`. El `xs:any` de
  `cfdi:Complemento` es estricto, así que con la declaración de `pago20:Pagos` disponible el
  validador revisa su contenido en la misma pasada.
- **Rationale**: un solo recorrido, mismas rutas y mismo límite de 50 errores.
- **Alternatives considered**: validar el subárbol aparte con otro `Schema` (dos pasadas y rutas
  relativas que habría que ajustar).

## 2. Códigos

| Código | Matriz | Ruta | Esperado | Encontrado |
|---|---|---|---|---|
| `XSD-003` | — | nodo o atributo dentro del complemento | — | `pago20:Pagos` (detalle: mensaje del validador) |
| `PAGO-001` | `CRP20101` | `…/cfdi:Complemento/pago20:Pagos` | `P` | tipo |
| `PAGO-002` | — | `/cfdi:Comprobante` | `1` | número de complementos |
| `PAGO-003` | `CRP20102`, `20104`, `20110` | atributo | valor fijo | valor |
| `PAGO-004` | `CRP20107`, `20108`, `20109`, `20114`, `20117` | atributo | — | valor |
| `PAGO-005` | `CRP20111` | `…/cfdi:Conceptos` | `1` | número de conceptos |
| `PAGO-006` | `CRP20113`, `15`, `16`, `18`, `19`, `20`, `22` | atributo del concepto | valor fijo | valor |
| `PAGO-007` | `CRP20112`, `20123` | nodo hijo del concepto | `ACuentaTerceros` | nombre del nodo |

- **Decision**: `XSD-003` es un código nuevo y no `XSD-001`, porque el mensaje de `XSD-001` habla
  del esquema del CFDI 4.0.
- **Decision**: `TipoCambio` se reporta con `PAGO-004` solo si `Moneda` no es XXX; con XXX ya lo
  reporta `MONEDA-003`.

## 3. Fixtures

| Fixture | Cambio | Hallazgos |
|---|---|---|
| `valid/pago.xml` | pago en MXN de 1160.00 (base 1000.00, IVA 160.00) | ninguno |
| `xsd-003/pago-sin-fecha.xml` | sin `FechaPago` | `XSD-003` |
| `pago-001/ingreso-con-pagos.xml` | ingreso con el complemento | `PAGO-001` |
| `pago-002/sin-pagos.xml` | sin `cfdi:Complemento` | `PAGO-002` |
| `pago-003/uso-cfdi.xml` | `UsoCFDI` G03 | `PAGO-003` |
| `pago-004/condiciones-de-pago.xml` | `CondicionesDePago` | `PAGO-004` |
| `pago-005/dos-conceptos.xml` | concepto duplicado | `PAGO-005` |
| `pago-006/descripcion.xml` | `Descripcion` "Pago de factura" | `PAGO-006` |
| `pago-007/cuenta-predial.xml` | concepto con `CuentaPredial` | `PAGO-007` |
