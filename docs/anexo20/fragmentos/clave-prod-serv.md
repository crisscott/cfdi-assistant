# Fragmento: Reglas por ClaveProdServ

Respalda: spec 009 (`PROD-001`, `PROD-002`).

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), pág. 76 del PDF

`Concepto`, atributo `ClaveProdServ`:

> Deben existir los complementos que señale el catálogo c_ClaveProdServ aplicables para este
> atributo.
> Deben existir los impuestos trasladados y/o retenidos que señale el catálogo c_ClaveProdServ
> aplicables para este atributo.

## Matriz de errores del CFDI 4.0 (versión 2026-03-25)

| Código | Validación (columna de la Matriz) |
|---|---|
| `CFDI40163` | Deben existir los complementos que señale el catálogo c_ClaveProdServ aplicables para este atributo. |
| `CFDI40164` | Deben existir los impuestos trasladados y/o retenidos que señale el catálogo c_ClaveProdServ aplicables para este atributo. |
| `CFDI140228` | Cuando se registre cualquiera de las siguientes claves 15101505, 15101514 o 15101515 y el TipoDeComprobante sea “I” o “E, debe existir el ”Complemento Concepto para la facturación de Hidrocarburos y Petrolíferos” por cada nodo Concepto registrado. |

## Catálogo `c_ClaveProdServ` (`catCFDI_V_4_20261204.xls`)

52 513 claves. "Incluir IEPS trasladado" es "Opcional" en todas y "Complemento que debe incluir"
está vacía en todas. "Incluir IVA trasladado" es "Sí" solo en:

| c_ClaveProdServ | Descripción |
|---|---|
| `80111700` | Reclutamiento de personal |
| `80111701` | Servicios de contratación de personal |
| `84121603` | Servicios de cambio de divisas |
| `84121604` | Servicios de transacción de divisas al contado |

Claves de `CFDI140228`:

| c_ClaveProdServ | Descripción |
|---|---|
| `15101505` | Combustible diésel |
| `15101514` | Gasolina regular menor a 91 octanos |
| `15101515` | Gasolina premium mayor o igual a 91 octanos |

## Notas para implementar

- Namespace del complemento (XSLT oficial incluido):
  `http://www.sat.gob.mx/hidrocarburospetroliferos`, elemento `HidroYPetro`, dentro de
  `cfdi:ComplementoConcepto`.
