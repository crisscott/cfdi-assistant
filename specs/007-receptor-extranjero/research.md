# Research: Receptor extranjero y comercio exterior (v0.4)

## 1. Códigos

| Código | Matriz | Ruta | Esperado | Encontrado |
|---|---|---|---|---|
| `EXT-001` | `CFDI40151` | `/cfdi:Comprobante/cfdi:Receptor/@ResidenciaFiscal` | `null` | valor |
| `EXT-002` | `CFDI40152` | `…/cfdi:Receptor/@ResidenciaFiscal` | `null` | `MEX` |
| `EXT-003` | `CFDI40153` | `…/cfdi:Receptor` | `ResidenciaFiscal` | `null` |
| `EXT-004` | `CFDI40154` | `…/cfdi:Receptor/@NumRegIdTrib` | `null` | valor |
| `EXT-005` | `CFDI40155` | `…/cfdi:Receptor` | `NumRegIdTrib` | `null` |
| `EXT-006` | `CFDI40156` | `…/cfdi:Receptor/@NumRegIdTrib` | patrón | valor |
| `EXT-007` | `CFDI40122` | `/cfdi:Comprobante/@Exportacion` | `ComercioExterior` | `02` |
| `EXT-008` | `CFDI40222` | `…/cfdi:Complemento/cce20:ComercioExterior` | `null` | `Exportacion` |

- **Decision**: familia nueva `EXT-*` (extranjero y exportación).
- **Decision**: namespaces del complemento tomados de los XSLT oficiales incluidos:
  `http://www.sat.gob.mx/ComercioExterior20` y `http://www.sat.gob.mx/ComercioExterior11`.
- **Decision**: `c_Pais` (2026-12-04) solo tiene patrón para `CAN`, `USA` (`[0-9]{9}`) y `MEX`
  (con verificación en línea, "Lista del SAT"); se codifican `CAN` y `USA`.

## 2. Fixtures

Base `extranjero`: ingreso con receptor `XEXX010101000`, régimen 616, uso S01, domicilio igual al
`LugarExpedicion`, `ResidenciaFiscal` `USA` y `NumRegIdTrib` `123456789`.

| Fixture | Base | Cambio | Hallazgos |
|---|---|---|---|
| `valid/extranjero.xml` | extranjero | — | — |
| `ext-001/residencia-nacional.xml` | ingreso | `ResidenciaFiscal` USA | `EXT-001` |
| `ext-002/residencia-mex.xml` | extranjero | `ResidenciaFiscal` MEX, sin `NumRegIdTrib` | `EXT-002` |
| `ext-003/sin-residencia.xml` | extranjero | sin `ResidenciaFiscal` | `EXT-003` |
| `ext-004/num-reg-nacional.xml` | ingreso | `NumRegIdTrib` 123456789 | `EXT-004` |
| `ext-005/sin-num-reg.xml` | extranjero | `Exportacion` 02, comercio exterior, sin `NumRegIdTrib` | `XSD-002`, `EXT-005` |
| `ext-006/num-reg-patron.xml` | extranjero | `NumRegIdTrib` 12345 | `EXT-006` |
| `ext-007/exportacion-sin-complemento.xml` | ingreso | `Exportacion` 02 | `EXT-007` |
| `ext-008/complemento-sin-exportacion.xml` | ingreso | comercio exterior | `XSD-002`, `EXT-008` |

`XSD-002` es el aviso de complemento no validado; el contenido del complemento es mínimo.
