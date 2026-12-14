# Research: Impuestos y totales del complemento de pagos (v0.5)

## 1. Decisiones

- **Sumas de `ImpuestosP`**: el estándar suma `importe / EquivalenciaDR` sin redondear y pide que
  sea "igual". Para no rechazar comprobantes que redondean cada término, se acepta cualquier valor
  entre Σ truncado(término) y Σ redondeado hacia arriba(término), a los decimales registrados. En la
  misma moneda (equivalencia 1) el rango es la suma exacta.
- **Empate de `TrasladoP`**: por impuesto, factor y tasa, la misma llave que hace única
  `CRP20271`. Un pago solo exento se empata por factor (`CRP20269`).
- **Equivalencia**: en la moneda del pago se usa 1 aunque el atributo diga otra cosa (lo reporta
  `PAGO-016`); en otra moneda, sin `EquivalenciaDR` válida no se suma (lo reporta `PAGO-015`).
- **Totales**: Σ(importe × `TipoCambioP`, 1 si falta en MXN) redondeado a 2 decimales con la mitad
  hacia arriba, como `PAGO-018`. Un total sin impuestos de su tipo es error ("En caso contrario no
  se debe registrar este atributo").
- **`BaseDR` mayor que cero**: lo exige `Pagos20.xsd`; se marcó XSD en la cobertura y no tiene
  código (el número que tuvo en el borrador se reutilizó antes de publicar).
- **Reutilización**: `AmountRules.taxRange` y `TaxRules.rate` reciben los nombres de atributo.

## 2. Fixtures

Todos parten de `valid/pago.xml`:

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `pago-024/sin-impuestos-dr.xml` | sin ImpuestosDR, ImpuestosP ni totales de impuestos | `PAGO-024` |
| `pago-025/objeto-01.xml` | ObjetoImpDR 01 | `PAGO-025` |
| `pago-026/impuestos-dr-vacio.xml` | ImpuestosDR vacío, sin ImpuestosP ni totales | `PAGO-026` |
| `pago-027/objeto-06-iva.xml` | ObjetoImpDR 06 con IVA | `PAGO-027` |
| `pago-028/objeto-07-sin-ieps.xml` | ObjetoImpDR 07 con IVA | `PAGO-027`, `PAGO-028` |
| `pago-029/retencion-exenta.xml` | RetencionDR de IVA exenta | `PAGO-029` |
| `pago-030/exento-con-importe.xml` | todo exento, TrasladoP con ImporteP | `PAGO-030` |
| `pago-031/sin-importe-dr.xml` | TrasladoDR Tasa sin ImporteDR | `PAGO-031` |
| `pago-032/tasa-ieps.xml` | IEPS 0.150000 en documento y pago | `PAGO-032` (2) |
| `pago-033/importe-dr.xml` | ImporteDR 170.00 | `PAGO-033` |
| `pago-034/retencion-repetida.xml` | dos RetencionP de ISR | `PAGO-034` |
| `pago-035/importe-p.xml` | ImporteP 161.00 | `PAGO-035` |
| `pago-036/sin-total-impuesto.xml` | sin TotalTrasladosImpuestoIVA16 | `PAGO-036` |
| `pago-037/total-base.xml` | TotalTrasladosBaseIVA16 1000.01 | `PAGO-037` |
| `pago-038/total-sin-impuesto.xml` | TotalTrasladosBaseIVA8 sin IVA al 8% | `PAGO-038` |
