# Contrato: XSD-003 y PAGO-001 a PAGO-007

- Reporte JSON (`schemaVersion` `"1"`), CLI (salida `1`) y `explain_code` sin cambios de interfaz.
- `XSD-002` ya no aparece para `pago20:Pagos`: un comprobante de pago correcto pasa de "válido con
  1 aviso" a "válido sin avisos". Es un cambio compatible: ningún consumidor debe depender de un
  aviso.
