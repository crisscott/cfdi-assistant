# Fragmento: ObjetoImp y el nodo Impuestos del concepto

Respalda: spec 003 (`IMP-007` a `IMP-011`).

## Anexo 20 de la RMF 2022 (DOF 2022-01-13), pág. 76 del PDF

`Nodo: Concepto`, atributo `ObjetoImp`:

> El valor de este atributo debe contener una clave del catálogo c_ObjetoImp.
> Si el valor registrado en este atributo es “02” el nodo hijo Impuestos del nodo Concepto
> debe existir, en caso contrario no debe existir dicho nodo.

`Nodo: Concepto` › `Impuestos`:

> Debe existir al menos uno de los dos elementos hijo.

## Guía de llenado del CFDI 4.0, pág. 25 del PDF

> • Si el valor registrado en este campo es “02” (Sí objeto de impuesto), se deben desglosar
> los Impuestos a nivel de Concepto.
> • Si el valor registrado en este campo es “01” (No objeto de impuesto) o “03” (Sí objeto del
> impuesto y no obligado al desglose) no se desglosan impuestos a nivel Concepto.

> Si se registra información en este nodo, debe existir al menos una de las dos secciones
> siguientes: Traslados o Retenciones.

## Matriz de errores del CFDI 4.0 (versión 2026-03-25)

| Código | Validación (columna de la Matriz) |
|---|---|
| `CFDI40171` | Si este atributo contiene el valor "02" el nodo hijo Impuestos del nodo concepto debe existir. |
| `CFDI40172` | Si este atributo contiene el valor "01", "03", "04" o "05", el nodo hijo Impuestos del nodo Concepto no debe existir. |
| `CFDI40173` | En caso de utilizar el nodo Impuestos en un concepto, se deben incluir impuestos de traslado y/o retenciones. |
| `CFDI140226` | Si este atributo contiene el valor “06" o “08", en el nodo hijo Impuestos del nodo Concepto no deben existir los nodos hijo “Retencion” y “Traslado” con el atributo “Impuesto” con el valor "002" y/o "003"; puede existir el nodo “Retenciones”, con al menos un nodo hijo “Retencion” con el valor "001" en el atributo “Impuesto”. |
| `CFDI140227` | Si este atributo contiene el valor “07", en el nodo hijo Impuestos del nodo Concepto no deben existir los nodos hijo “Retencion” y “Traslado” con el atributo “Impuesto” con el valor "002"; puede existir el nodo “Retenciones”, con al menos un nodo hijo “Retencion” con el valor "001" en el atributo “Impuesto”; debe existir el nodo hijo “Traslado” con el valor "003" en el atributo “Impuesto” y puede existir el nodo hijo "Retencion" con el valor "003" en el atributo "Impuesto". |

## Catálogo c_ObjetoImp (`catCFDI_V_4_20261204.xls`)

| Clave | Descripción |
|---|---|
| `01` | No objeto de impuesto. |
| `02` | Sí objeto de impuesto. |
| `03` | Sí objeto del impuesto y no obligado al desglose. |
| `04` | Sí objeto del impuesto y no causa impuesto. |
| `05` | Sí objeto del impuesto, IVA crédito PODEBI. |
| `06` | Sí objeto del IVA, No traslado IVA. |
| `07` | No traslado del IVA, Sí desglose IEPS. |
| `08` | No traslado del IVA, No desglose IEPS. |

## Diferencia con el Anexo 20

El Anexo 20 (2022) solo distingue `02` y prohíbe el nodo con cualquier otra clave. Las claves
`04` a `08` son posteriores y la Matriz (2026) las reparte: `04` y `05` no admiten el nodo; `06`
y `08` lo admiten solo sin IVA ni IEPS; `07` exige un traslado de IEPS y no admite IVA. Manda la
Matriz.

## Notas para implementar

- `07` sin nodo `Impuestos` falla `CFDI140227` (falta el traslado de IEPS), no `CFDI40171`.
- `CFDI40173` aplica con cualquier `ObjetoImp`: es un error del nodo, no de la clave.
