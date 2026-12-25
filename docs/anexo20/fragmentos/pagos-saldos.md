# Fragmento: Saldos de las facturas según sus complementos de pago

Respalda: spec 027 (`MES-001` a `MES-005`).

## Esquema del complemento para recepción de pagos 2.0

`Pagos20.xsd`, incluido en `cfdi-core` (ver [`sat-resources.md`](../../sat-resources.md)). Texto de `xs:documentation` de cada atributo.

Nodo `Pago`, `FechaPago`:

> Atributo requerido para expresar la fecha y hora en la que el beneficiario recibe el pago.

Nodo `DoctoRelacionado`:

`IdDocumento` (`MES-001`):

> Atributo requerido para expresar el identificador del documento relacionado con el pago. Este dato
> puede ser un Folio Fiscal de la Factura Electrónica o bien el número de operación de un documento
> digital.

`MonedaDR` (`MES-005`):

> Atributo requerido para identificar la clave de la moneda utilizada en los importes del documento
> relacionado, cuando se usa moneda nacional o el documento relacionado no especifica la moneda se
> registra MXN. Los importes registrados en los atributos “ImpSaldoAnt”, “ImpPagado” e
> “ImpSaldoInsoluto” de éste nodo, deben corresponder a esta moneda.

`NumParcialidad` (`MES-003`):

> Atributo requerido para expresar el número de parcialidad que corresponde al pago.

`ImpSaldoAnt` (`MES-002` y `MES-004`):

> Atributo requerido para expresar el monto del saldo insoluto de la parcialidad anterior. En el caso
> de que sea la primer parcialidad este atributo debe contener el importe total del documento
> relacionado.

`ImpPagado` (`MES-004`):

> Atributo requerido para expresar el importe pagado para el documento relacionado.

`ImpSaldoInsoluto` (`MES-002`):

> Atributo requerido para expresar la diferencia entre el importe del saldo anterior y el monto del
> pago.

## Sustitución de comprobantes

No es un hallazgo: decide qué comprobantes cuentan. Preguntas frecuentes de cancelación del SAT (`PreguntasFrecuentes_CancelacionFactura25082026.pdf`, pregunta 7, pág. 3), clave de relación:

> 04 Sustitución de los CFDI previos

## Notas de implementación

- `MES-003` se deduce de `NumParcialidad` e `ImpSaldoAnt`: si cada parcialidad parte del saldo de la anterior, dos pagos no pueden tener el mismo número.
- `MES-004` se deduce de `ImpSaldoAnt`, `ImpPagado` e `ImpSaldoInsoluto`, que no admite negativos (`t_Importe`).
