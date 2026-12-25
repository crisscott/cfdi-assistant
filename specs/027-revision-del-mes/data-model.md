# Data Model: Revisión del mes

## MonthDocument

| Campo | Origen |
|---|---|
| `uuid` | `TimbreFiscalDigital/@UUID`, en mayúsculas |
| `type`, `date`, `currency`, `total`, `paymentMethod` | `Comprobante` |
| `issuerRfc`, `issuerName`, `receiverRfc`, `receiverName` | `Emisor`, `Receptor` |
| `relations` | `CfdiRelacionados`: tipo y folios |
| `payments` | Cada `Pago/DoctoRelacionado`: `FechaPago`, `IdDocumento`, `MonedaDR`, `NumParcialidad`, `ImpSaldoAnt`, `ImpPagado`, `ImpSaldoInsoluto` |

## Pasos

1. **Leer** cada archivo. Si no se puede usar, pasa a `noRevisados` con su motivo.
2. **Quitar copias** por folio fiscal. Con contenido distinto, ninguna se usa.
3. **Fijar el contribuyente**: el RFC indicado o el único presente en todos los comprobantes. Los genéricos no cuentan. Si no hay uno solo, termina con error.
4. **Apartar** los comprobantes ajenos y los sustituidos (relación 04).
5. **Elegir** las facturas tipo I con método PPD emitidas hasta el fin de mes, y los pagos con `FechaPago` hasta ese día.
6. **Agrupar** los pagos por factura y ordenarlos (research D5).
7. **Calcular** saldos y hallazgos.
8. **Ordenar** los pendientes por fecha y folio fiscal, y los hallazgos por severidad (primero los errores), código, factura y complemento.

Un complemento que cita una factura sustituida no se aplica a nadie: se muestra junto a ella para que se revise. Un comprobante solo sustituye a otro del mismo emisor, sin importar las fechas; una relación que cierre un círculo se ignora.

## Saldo

- Saldo inicial: el `Total`, si la primera parcialidad disponible es la 1 o no hay pagos.
- Si la primera disponible es mayor que 1: su `ImpSaldoAnt`, con `faltanComplementos` en verdadero.
- Saldo: saldo inicial menos la suma de `ImpPagado`. Si es negativo, se muestra 0 y aparece `MES-004` con el exceso.
- Si un `ImpSaldoAnt` es menor al esperado y las notas de crédito anteriores a ese pago alcanzan a explicar la diferencia, la diferencia se resta del saldo y no hay `MES-002`.
- Un hueco intermedio también marca `faltanComplementos`. El saldo calculado puede ser mayor que el real, y el reporte lo dice.
- Los pagos en una moneda distinta a la de la factura no se restan: aparece `MES-005`.

## Hallazgos

| Código | Condición | Esperado | Encontrado |
|---|---|---|---|
| `MES-001` | `IdDocumento` con forma de UUID, sin factura en la carpeta | — | folio citado |
| `MES-002` | Parcialidad 1 con `ImpSaldoAnt` distinto del `Total`, o parcialidad n distinta del `ImpSaldoInsoluto` de n−1 | saldo previo | `ImpSaldoAnt` |
| `MES-003` | Misma factura y parcialidad en más de un pago | — | parcialidad |
| `MES-004` | Suma de pagos mayor que el saldo inicial | saldo inicial | suma |
| `MES-005` | `MonedaDR` distinta de `Moneda` | moneda de la factura | `MonedaDR` |
| `MES-006` (bloqueado) | `Fecha` del complemento posterior al día 5 del mes siguiente a `FechaPago` | fecha límite | `Fecha` |

`MES-001` no aplica si la factura citada está en la carpeta pero fue sustituida, es PUE o es posterior al mes. Un documento sin forma de UUID pasa a `documentosSinFolio`.
