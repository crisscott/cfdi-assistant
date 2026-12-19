package dev.crisscott.cfdi.fixtures;

import java.util.function.Supplier;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Every committed CFDI fixture and how it is generated. The XML files live in {@code
 * src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/}; {@code FixturesTest} checks they match
 * what is generated here and can rewrite them.
 */
public enum Fixture {
  INGRESO_VALIDO("valid/ingreso.xml", () -> CfdiXml.sign(Cfdis.ingreso(), TestCsd.EKU9003173C9)),
  EGRESO_VALIDO("valid/egreso.xml", () -> CfdiXml.sign(Cfdis.egreso(), TestCsd.EKU9003173C9)),
  INGRESO_CON_RETENCION_VALIDO(
      "valid/ingreso-con-retencion.xml",
      () -> CfdiXml.sign(Cfdis.ingresoConRetencion(), TestCsd.EKU9003173C9)),
  /** Receptor with the generic RFC XAXX010101000 and the values the Anexo 20 asks for. */
  RECEPTOR_RFC_GENERICO_VALIDO(
      "valid/receptor-rfc-generico.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), Fixture.genericReceptor("42501"))),
  /** An ingreso to a foreign receptor resident in the USA, without comercio exterior. */
  EXTRANJERO_VALIDO("valid/extranjero.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), Fixture.foreignReceptor())),
  /** First concepto with a foreign third party, a pedimento and a parte of 1 × 10.00. */
  CONCEPTOS_DETALLE_VALIDO("valid/conceptos-detalle.xml",
      () -> BrokenCfdis.withChanges(Fixture.detalle("EXT990101NI1", "616", Fixture.PEDIMENTO, "10.00"))),
  /** Comprobante global: daily periodicity, November 2026. */
  GLOBAL_VALIDO("valid/global.xml", () -> Fixture.global("01", "11", "2026")),
  TRASLADO_VALIDO("valid/traslado.xml",
      () -> CfdiXml.sign(Cfdis.traslado(), TestCsd.EKU9003173C9)),
  /** A comprobante de pago: one payment in MXN of an invoice with IVA 16 %. */
  PAGO_VALIDO("valid/pago.xml", () -> CfdiXml.sign(Cfdis.pago(), TestCsd.EKU9003173C9)),
  NOMINA_VALIDO("valid/nomina.xml", () -> CfdiXml.sign(Cfdis.nomina(), TestCsd.EKU9003173C9)),
  /** An export of two goods in USD with the comercio exterior 2.0 complement. */
  CARTA_PORTE_VALIDO("valid/carta-porte.xml",
      () -> BrokenCfdis.withChanges(Cfdis.cartaPorte())),
  CARTA_PORTE_MARITIMO_VALIDO("valid/carta-porte-maritimo.xml",
      () -> BrokenCfdis.withChanges(Cfdis.cartaPorteMaritimo())),
  CARTA_PORTE_AEREO_VALIDO("valid/carta-porte-aereo.xml",
      () -> BrokenCfdis.withChanges(Cfdis.cartaPorteAereo())),
  CARTA_PORTE_FERROVIARIO_VALIDO("valid/carta-porte-ferroviario.xml",
      () -> BrokenCfdis.withChanges(Cfdis.cartaPorteFerroviario())),
  COMERCIO_EXTERIOR_VALIDO("valid/comercio-exterior.xml",
      () -> CfdiXml.sign(Cfdis.comercioExterior(), TestCsd.EKU9003173C9)),
  XML_001_TRUNCADO("xml-001/truncado.xml", BrokenCfdis::truncated),
  XML_003_ENTIDAD_EXTERNA("xml-003/entidad-externa.xml", BrokenCfdis::externalEntity),
  XSD_001_TOTAL_NO_NUMERICO("xsd-001/total-no-numerico.xml", BrokenCfdis::totalNotNumeric),
  XSD_001_SIN_RECEPTOR("xsd-001/sin-receptor.xml", BrokenCfdis::withoutReceptor),
  XSD_002_LEYENDAS_FISCALES("xsd-002/leyendas-fiscales.xml", BrokenCfdis::withLeyendasFiscales),
  /** The pago without its required FechaPago. */
  XSD_003_PAGO_SIN_FECHA("xsd-003/pago-sin-fecha.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "Pago", "FechaPago", null)),
  /** The employee's Curp (required by nomina12.xsd) removed. */
  XSD_003_NOMINA_SIN_CURP("xsd-003/nomina-sin-curp.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Receptor", "Curp", null)),
  /** The comercio exterior complement without its required TotalUSD. */
  XSD_003_CCE_SIN_TOTAL_USD("xsd-003/comercio-exterior-sin-total-usd.xml",
      () -> BrokenCfdis.withCceChanges("ComercioExterior", "TotalUSD", null)),
  XSD_003_CCP_SIN_PESO("xsd-003/carta-porte-sin-peso.xml",
      () -> BrokenCfdis.withCcpChanges("Mercancias", "PesoBrutoTotal", null)),
  SELLO_001_CERTIFICADO_INVALIDO("sello-001/certificado-invalido.xml", BrokenCfdis::invalidCertificate),
  SELLO_002_NO_CERTIFICADO_DISTINTO("sello-002/no-certificado-distinto.xml", BrokenCfdis::wrongNoCertificado),
  SELLO_003_SELLO_ALTERADO("sello-003/sello-alterado.xml", BrokenCfdis::alteredSello),
  SELLO_003_FOLIO_MODIFICADO("sello-003/folio-modificado.xml", BrokenCfdis::folioChangedAfterSigning),
  SELLO_004_FUERA_DE_VIGENCIA("sello-004/fuera-de-vigencia.xml", BrokenCfdis::outsideCertificateValidity),
  /** SubTotal 1500.00 instead of 1501.00 (Total adjusted to match). */
  TOTAL_001_SUBTOTAL(
      "total-001/subtotal.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Comprobante", "SubTotal", "1500.00", "Comprobante", "Total", "1682.04")),
  /** Cantidad with 6 decimals and ValorUnitario 999.00, but Importe still 1000.00. */
  TOTAL_002_IMPORTE_CONCEPTO(
      "total-002/importe-concepto.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Concepto", "Cantidad", "1.000000", "Concepto", "ValorUnitario", "999.00")),
  /** Descuento 50.00 instead of 50.10 (Total adjusted to match). */
  TOTAL_003_DESCUENTO(
      "total-003/descuento.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Comprobante", "Descuento", "50.00", "Comprobante", "Total", "1683.14")),
  /** Total 1700.00 instead of 1683.04. */
  TOTAL_004_TOTAL(
      "total-004/total.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Comprobante", "Total", "1700.00")),
  /** Total written with 3 decimals in MXN. */
  TOTAL_005_DECIMALES(
      "total-005/decimales.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Comprobante", "Total", "1683.040")),
  /** Descuento 100.01 over a SubTotal of 100.00; no concepto has it, so TOTAL-003 too. */
  TOTAL_006_DESCUENTO_MAYOR_SUBTOTAL("total-006/descuento-mayor-subtotal.xml",
      () -> BrokenCfdis.withChanges(Cfdis.egreso(),
          "Comprobante", "Descuento", "100.01", "Comprobante", "Total", "15.99")),
  /** Descuento of the second concepto with 3 decimals over an Importe with 2. */
  TOTAL_007_DESCUENTO_DECIMALES("total-007/descuento-decimales.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Comprobante/Concepto", "Descuento", "50.100")),
  /** Descuento of the second concepto 501.01 over its Importe 501.00 (totals adjusted). */
  TOTAL_008_DESCUENTO_MAYOR_IMPORTE("total-008/descuento-mayor-importe.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Comprobante/Concepto", "Descuento", "501.01",
          "Comprobante", "Descuento", "501.01",
          "Comprobante", "Total", "1232.13")),
  /** A third concepto, not subject to tax, of 1 × 0.00. */
  TOTAL_009_VALOR_UNITARIO_CERO("total-009/valor-unitario-cero.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withChild(Cfdis.ingreso(), "Conceptos", "Concepto",
          "ClaveProdServ", "84111506", "Cantidad", "1", "ClaveUnidad", "ACT",
          "Descripcion", "Material de cortesía (dato de prueba)",
          "ValorUnitario", "0.00", "Importe", "0.00", "ObjetoImp", "01"))),
  /** A Parte of 1 × 0.00 in the first concepto. */
  TOTAL_010_PARTE_VALOR_UNITARIO_CERO("total-010/parte-valor-unitario-cero.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withChild(Cfdis.ingreso(), "Concepto", "Parte",
          "ClaveProdServ", "84111506", "Cantidad", "1",
          "Descripcion", "Componente sin costo (dato de prueba)",
          "ValorUnitario", "0.00", "Importe", "0.00"))),
  EXT_001_RESIDENCIA_NACIONAL("ext-001/residencia-nacional.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Receptor", "ResidenciaFiscal", "USA")),
  EXT_002_RESIDENCIA_MEX("ext-002/residencia-mex.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), Fixture.foreignReceptor(
          "Receptor", "ResidenciaFiscal", "MEX", "Receptor", "NumRegIdTrib", null))),
  EXT_003_SIN_RESIDENCIA("ext-003/sin-residencia.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          Fixture.foreignReceptor("Receptor", "ResidenciaFiscal", null))),
  EXT_004_NUM_REG_NACIONAL("ext-004/num-reg-nacional.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Receptor", "NumRegIdTrib", "123456789")),
  EXT_005_SIN_NUM_REG("ext-005/sin-num-reg.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withComercioExterior(BrokenCfdis.changed(
          Cfdis.ingreso(), Fixture.foreignReceptor(
              "Receptor", "NumRegIdTrib", null, "Comprobante", "Exportacion", "02"))))),
  EXT_006_NUM_REG_PATRON("ext-006/num-reg-patron.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          Fixture.foreignReceptor("Receptor", "NumRegIdTrib", "12345"))),
  EXT_007_EXPORTACION_SIN_COMPLEMENTO("ext-007/exportacion-sin-complemento.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Comprobante", "Exportacion", "02")),
  EXT_008_COMPLEMENTO_SIN_EXPORTACION("ext-008/complemento-sin-exportacion.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withComercioExterior(Cfdis.ingreso()))),
  ADUANA_001_ANIO("aduana-001/anio.xml",
      () -> BrokenCfdis.withChanges(
          Fixture.detalle("EXT990101NI1", "616", "27  47  3173  7000123", "10.00"))),
  ADUANA_002_ADUANA("aduana-002/aduana.xml",
      () -> BrokenCfdis.withChanges(
          Fixture.detalle("EXT990101NI1", "616", "26  99  3173  6000123", "10.00"))),
  ADUANA_003_PATENTE("aduana-003/patente.xml",
      () -> BrokenCfdis.withChanges(
          Fixture.detalle("EXT990101NI1", "616", "26  47  9998  6000123", "10.00"))),
  ADUANA_004_CONSECUTIVO("aduana-004/consecutivo.xml",
      () -> BrokenCfdis.withChanges(
          Fixture.detalle("EXT990101NI1", "616", "26  47  3173  6000000", "10.00"))),
  ADUANA_005_COMERCIO_EXTERIOR("aduana-005/comercio-exterior.xml",
      () -> BrokenCfdis.withChanges(
          BrokenCfdis.withComercioExterior(BrokenCfdis.withChild(Cfdis.ingreso(),
              "Concepto", "InformacionAduanera", "NumeroPedimento", Fixture.PEDIMENTO)),
          "Comprobante", "Exportacion", "02")),
  TERC_001_RFC_EMISOR("terc-001/rfc-emisor.xml",
      () -> BrokenCfdis.withChanges(Fixture.detalle(Cfdis.EMISOR_RFC, "601", Fixture.PEDIMENTO, "10.00"))),
  TERC_002_REGIMEN("terc-002/regimen.xml",
      () -> BrokenCfdis.withChanges(Fixture.detalle("EXT990101NI1", "601", Fixture.PEDIMENTO, "10.00"))),
  TOTAL_011_PARTE_IMPORTE("total-011/parte-importe.xml",
      () -> BrokenCfdis.withChanges(Fixture.detalle("EXT990101NI1", "616", Fixture.PEDIMENTO, "20.00"))),
  /** A third concepto for currency exchange (84121603) without IVA (totals adjusted). */
  PROD_001_SIN_IVA("prod-001/sin-iva.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withChild(Cfdis.ingreso(), "Conceptos", "Concepto",
              "ClaveProdServ", "84121603", "Cantidad", "1", "ClaveUnidad", "E48",
              "Descripcion", "Servicio de cambio de divisas (dato de prueba)",
              "ValorUnitario", "100.00", "Importe", "100.00", "ObjetoImp", "01"),
          "Comprobante", "SubTotal", "1601.00", "Comprobante", "Total", "1783.04")),
  /** The first concepto as regular gasoline (15101514) without the complement. */
  PROD_002_SIN_HIDROCARBUROS("prod-002/sin-hidrocarburos.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Concepto", "ClaveProdServ", "15101514")),
  /** An ingreso that carries the payments complement. */
  PAGO_001_INGRESO_CON_PAGOS("pago-001/ingreso-con-pagos.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withPagos(Cfdis.ingreso()))),
  /** A comprobante de pago without the payments complement. */
  PAGO_002_SIN_PAGOS("pago-002/sin-pagos.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.without(Cfdis.pago(), "Complemento"))),
  /** A comprobante de pago with UsoCFDI G03 instead of CP01. */
  PAGO_003_USO_CFDI("pago-003/uso-cfdi.xml",
      () -> BrokenCfdis.withChanges(Cfdis.pago(), "Receptor", "UsoCFDI", "G03")),
  /** A comprobante de pago with CondicionesDePago. */
  PAGO_004_CONDICIONES("pago-004/condiciones-de-pago.xml",
      () -> BrokenCfdis.withChanges(Cfdis.pago(), "Comprobante", "CondicionesDePago", "Contado")),
  /** A comprobante de pago with its concepto twice. */
  PAGO_005_DOS_CONCEPTOS("pago-005/dos-conceptos.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.duplicate(Cfdis.pago(), "Concepto"))),
  /** A concepto described as "Pago de factura" instead of "Pago". */
  PAGO_006_DESCRIPCION("pago-006/descripcion.xml",
      () -> BrokenCfdis.withChanges(Cfdis.pago(), "Concepto", "Descripcion", "Pago de factura")),
  /** A concepto with a CuentaPredial child. */
  PAGO_007_CUENTA_PREDIAL("pago-007/cuenta-predial.xml",
      () -> BrokenCfdis.withChanges(
          BrokenCfdis.withChild(Cfdis.pago(), "Concepto", "CuentaPredial", "Numero", "12345"))),
  /** FormaDePagoP 99 (por definir). */
  PAGO_008_FORMA_99("pago-008/forma-99.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "Pago", "FormaDePagoP", "99")),
  /** MonedaP XXX. */
  PAGO_009_MONEDA_XXX("pago-009/moneda-xxx.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "Pago", "MonedaP", "XXX")),
  /** A payment in MXN without TipoCambioP. */
  PAGO_010_SIN_TIPO_CAMBIO("pago-010/sin-tipo-cambio.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "Pago", "TipoCambioP", null)),
  /** A payment in USD without TipoCambioP. */
  PAGO_011_USD_SIN_TIPO_CAMBIO("pago-011/usd-sin-tipo-cambio.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "Pago", "MonedaP", "USD", "Pago", "TipoCambioP", null)),
  /** ImpPagado 0 (ImpSaldoInsoluto stays 1160.00). */
  PAGO_012_IMP_PAGADO_CERO("pago-012/imp-pagado-cero.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "DoctoRelacionado", "ImpPagado", "0", "DoctoRelacionado", "ImpSaldoInsoluto", "1160.00")),
  /** Monto 1160.001 in MXN (2 decimals). */
  PAGO_013_DECIMALES("pago-013/decimales.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "Pago", "Monto", "1160.001")),
  /** ImpSaldoInsoluto 10.00 instead of 0.00. */
  PAGO_014_SALDO_INSOLUTO("pago-014/saldo-insoluto.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "DoctoRelacionado", "ImpSaldoInsoluto", "10.00")),
  /** A DoctoRelacionado in USD without EquivalenciaDR. */
  PAGO_015_SIN_EQUIVALENCIA("pago-015/sin-equivalencia.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "DoctoRelacionado", "MonedaDR", "USD", "DoctoRelacionado", "EquivalenciaDR", null)),
  /** EquivalenciaDR 2 with the payment's currency. */
  PAGO_016_EQUIVALENCIA("pago-016/equivalencia.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "DoctoRelacionado", "EquivalenciaDR", "2")),
  /** ImpPagado 1200.00 with a Monto of 1160.00. */
  PAGO_017_PAGADO_MAYOR("pago-017/pagado-mayor.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "DoctoRelacionado", "ImpSaldoAnt", "1200.00",
          "DoctoRelacionado", "ImpPagado", "1200.00")),
  /** MontoTotalPagos 1160.01 instead of 1160.00. */
  PAGO_018_MONTO_TOTAL("pago-018/monto-total.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "Totales", "MontoTotalPagos", "1160.01")),
  /** A cash payment (01) with CtaOrdenante. */
  PAGO_019_CUENTA_EFECTIVO("pago-019/cuenta-efectivo.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "Pago", "FormaDePagoP", "01", "Pago", "CtaOrdenante", "1234567890")),
  /** RfcEmisorCtaOrd XEXX010101000 without NomBancoOrdExt. */
  PAGO_020_SIN_BANCO_EXTRANJERO("pago-020/sin-banco-extranjero.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "Pago", "RfcEmisorCtaOrd", "XEXX010101000")),
  /** A transfer (03) from an 11-digit CtaOrdenante. */
  PAGO_021_PATRON_CUENTA("pago-021/patron-cuenta.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "Pago", "CtaOrdenante", "12345678901")),
  /** TipoCadPago with CertPago and CadPago but no SelloPago. */
  PAGO_022_SIN_SELLO_PAGO("pago-022/sin-sello-pago.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "Pago", "TipoCadPago", "01", "Pago", "CertPago", "QUJD", "Pago", "CadPago", "cadena")),
  /** CadPago without TipoCadPago. */
  PAGO_023_SIN_TIPO_CAD_PAGO("pago-023/sin-tipo-cad-pago.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "Pago", "CadPago", "cadena")),
  /** ObjetoImpDR 02 without ImpuestosDR (and without ImpuestosP or tax totals). */
  PAGO_024_SIN_IMPUESTOS_DR("pago-024/sin-impuestos-dr.xml",
      () -> BrokenCfdis.withPagoEdit(document -> {
        BrokenCfdis.removePago(document, "ImpuestosDR");
        BrokenCfdis.removePago(document, "ImpuestosP");
        BrokenCfdis.pago(document, "Totales").removeAttribute("TotalTrasladosBaseIVA16");
        BrokenCfdis.pago(document, "Totales").removeAttribute("TotalTrasladosImpuestoIVA16");
      })),
  /** ObjetoImpDR 01 with ImpuestosDR. */
  PAGO_025_OBJETO_01("pago-025/objeto-01.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "DoctoRelacionado", "ObjetoImpDR", "01")),
  /** An empty ImpuestosDR (and no ImpuestosP or tax totals). */
  PAGO_026_IMPUESTOS_DR_VACIO("pago-026/impuestos-dr-vacio.xml",
      () -> BrokenCfdis.withPagoEdit(document -> {
        BrokenCfdis.removePago(document, "TrasladosDR");
        BrokenCfdis.removePago(document, "ImpuestosP");
        BrokenCfdis.pago(document, "Totales").removeAttribute("TotalTrasladosBaseIVA16");
        BrokenCfdis.pago(document, "Totales").removeAttribute("TotalTrasladosImpuestoIVA16");
      })),
  /** ObjetoImpDR 06 with IVA. */
  PAGO_027_OBJETO_06_IVA("pago-027/objeto-06-iva.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "DoctoRelacionado", "ObjetoImpDR", "06")),
  /** ObjetoImpDR 07 with IVA and without IEPS: PAGO-027 and PAGO-028. */
  PAGO_028_OBJETO_07_SIN_IEPS("pago-028/objeto-07-sin-ieps.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "DoctoRelacionado", "ObjetoImpDR", "07")),
  /** An exempt RetencionDR of IVA. */
  PAGO_029_RETENCION_EXENTA("pago-029/retencion-exenta.xml",
      () -> BrokenCfdis.withPagoEdit(document -> BrokenCfdis.firstPagoChild(
          BrokenCfdis.firstPagoChild(BrokenCfdis.pago(document, "ImpuestosDR"), "RetencionesDR"),
          "RetencionDR",
          "BaseDR", "1000.00", "ImpuestoDR", "002", "TipoFactorDR", "Exento",
          "TasaOCuotaDR", "0.000000", "ImporteDR", "0.00"))),
  /** An exempt TrasladoP with ImporteP (documents, totals and the rest exempt). */
  PAGO_030_EXENTO_CON_IMPORTE("pago-030/exento-con-importe.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "TrasladoDR", "TipoFactorDR", "Exento", "TrasladoDR", "TasaOCuotaDR", null,
          "TrasladoDR", "ImporteDR", null,
          "TrasladoP", "TipoFactorP", "Exento", "TrasladoP", "TasaOCuotaP", null,
          "Totales", "TotalTrasladosBaseIVA16", null,
          "Totales", "TotalTrasladosImpuestoIVA16", null,
          "Totales", "TotalTrasladosBaseIVAExento", "1000.00")),
  /** A Tasa TrasladoDR without ImporteDR. */
  PAGO_031_SIN_IMPORTE_DR("pago-031/sin-importe-dr.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(), "TrasladoDR", "ImporteDR", null)),
  /** IEPS at 0.150000 in the document and the payment: two PAGO-032 (no IVA totals). */
  PAGO_032_TASA_IEPS("pago-032/tasa-ieps.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "TrasladoDR", "ImpuestoDR", "003", "TrasladoDR", "TasaOCuotaDR", "0.150000",
          "TrasladoDR", "ImporteDR", "150.00",
          "TrasladoP", "ImpuestoP", "003", "TrasladoP", "TasaOCuotaP", "0.150000",
          "TrasladoP", "ImporteP", "150.00",
          "Totales", "TotalTrasladosBaseIVA16", null,
          "Totales", "TotalTrasladosImpuestoIVA16", null)),
  /** ImporteDR 170.00 for 1000.00 × 0.16 (ImporteP and its total adjusted to match). */
  PAGO_033_IMPORTE_DR("pago-033/importe-dr.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "TrasladoDR", "ImporteDR", "170.00", "TrasladoP", "ImporteP", "170.00",
          "Totales", "TotalTrasladosImpuestoIVA16", "170.00")),
  /** Two RetencionP of ISR (0.00) in the payment, with TotalRetencionesISR 0.00. */
  PAGO_034_RETENCION_REPETIDA("pago-034/retencion-repetida.xml",
      () -> BrokenCfdis.withPagoEdit(document -> {
        Element retenciones =
            BrokenCfdis.firstPagoChild(BrokenCfdis.pago(document, "ImpuestosP"), "RetencionesP");
        Cfdis.pagoChild(retenciones, "RetencionP", "ImpuestoP", "001", "ImporteP", "0.00");
        Cfdis.pagoChild(retenciones, "RetencionP", "ImpuestoP", "001", "ImporteP", "0.00");
        BrokenCfdis.pago(document, "Totales").setAttribute("TotalRetencionesISR", "0.00");
      })),
  /** ImporteP 161.00 for documents that add up to 160.00 (its total adjusted to match). */
  PAGO_035_IMPORTE_P("pago-035/importe-p.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "TrasladoP", "ImporteP", "161.00", "Totales", "TotalTrasladosImpuestoIVA16", "161.00")),
  /** IVA at a rate without TotalTrasladosImpuestoIVA16, 8 or 0. */
  PAGO_036_SIN_TOTAL_IMPUESTO("pago-036/sin-total-impuesto.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "Totales", "TotalTrasladosImpuestoIVA16", null)),
  /** TotalTrasladosBaseIVA16 1000.01 for a BaseP of 1000.00. */
  PAGO_037_TOTAL_BASE("pago-037/total-base.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "Totales", "TotalTrasladosBaseIVA16", "1000.01")),
  /** TotalTrasladosBaseIVA8 without any IVA at 8%. */
  PAGO_038_TOTAL_SIN_IMPUESTO("pago-038/total-sin-impuesto.xml",
      () -> BrokenCfdis.withPagoChanges(Cfdis.pago(),
          "Totales", "TotalTrasladosBaseIVA8", "0.00")),
  /** An ingreso that carries the payroll complement. */
  NOM_001_INGRESO_CON_NOMINA("nom-001/ingreso-con-nomina.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withNomina(Cfdis.ingreso()))),
  /** A comprobante de nómina without the payroll complement. */
  NOM_002_SIN_NOMINA("nom-002/sin-nomina.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.without(Cfdis.nomina(), "Complemento"))),
  /** A comprobante de nómina with Exportacion 03 instead of 01. */
  NOM_003_EXPORTACION("nom-003/exportacion.xml",
      () -> BrokenCfdis.withChanges(Cfdis.nomina(), "Comprobante", "Exportacion", "03")),
  /** A concepto with Unidad. */
  NOM_004_UNIDAD("nom-004/unidad.xml",
      () -> BrokenCfdis.withChanges(Cfdis.nomina(), "Concepto", "Unidad", "Actividad")),
  /** A company (persona moral) as the receptor. */
  NOM_005_RECEPTOR_MORAL("nom-005/receptor-moral.xml",
      () -> BrokenCfdis.withChanges(Cfdis.nomina(), "Receptor", "Rfc", Cfdis.RECEPTOR_RFC)),
  /** Two conceptos of 5000.00 (SubTotal still 10000.00; descuento split 750.00 each). */
  NOM_006_DOS_CONCEPTOS("nom-006/dos-conceptos.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.duplicate(Cfdis.nomina(), "Concepto"),
          "Concepto", "ValorUnitario", "5000.00", "Concepto", "Importe", "5000.00",
          "Concepto", "Descuento", "750.00",
          "Comprobante/Concepto", "ValorUnitario", "5000.00",
          "Comprobante/Concepto", "Importe", "5000.00",
          "Comprobante/Concepto", "Descuento", "750.00")),
  /** A concepto described as "Pago de nomina", without the accent. */
  NOM_007_DESCRIPCION("nom-007/descripcion.xml",
      () -> BrokenCfdis.withChanges(Cfdis.nomina(), "Concepto", "Descripcion", "Pago de nomina")),
  /** A concepto with a CuentaPredial child. */
  NOM_008_CUENTA_PREDIAL("nom-008/cuenta-predial.xml",
      () -> BrokenCfdis.withChanges(
          BrokenCfdis.withChild(Cfdis.nomina(), "Concepto", "CuentaPredial", "Numero", "12345"))),
  /** TotalOtrosPagos 100.00 that the concepto does not add (other payroll totals unchanged). */
  NOM_009_VALOR_UNITARIO("nom-009/valor-unitario.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Nomina", "TotalOtrosPagos", "100.00")),
  /** TotalDeducciones 1501.00 for a concepto Descuento of 1500.00. */
  NOM_010_DESCUENTO("nom-010/descuento.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Nomina", "TotalDeducciones", "1501.00")),
  /** A Curp in nomina12:Emisor for a company employer (RFC of 12). */
  NOM_011_CURP_EMISOR_MORAL("nom-011/curp-emisor-moral.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Emisor", "Curp", Cfdis.EMPLEADO_CURP)),
  /** Neither TotalPercepciones nor TotalOtrosPagos (nor their nodes). */
  NOM_012_SIN_TOTALES("nom-012/sin-totales.xml",
      () -> BrokenCfdis.withNominaChanges(
          BrokenCfdis.withoutNomina(Cfdis.nomina(), "Percepciones", "OtrosPagos"),
          "Nomina", "TotalPercepciones", null, "Nomina", "TotalOtrosPagos", null)),
  /** An extraordinary payroll paid fortnightly (PeriodicidadPago 04). */
  NOM_013_EXTRAORDINARIA("nom-013/extraordinaria.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Nomina", "TipoNomina", "E")),
  /** FechaInicialPago 2026-12-01, after FechaFinalPago 2026-11-30. */
  NOM_014_FECHA_INICIAL("nom-014/fecha-inicial.xml",
      () -> BrokenCfdis.withNominaChanges(
          Cfdis.nomina(), "Nomina", "FechaInicialPago", "2026-12-01")),
  /** TotalDeducciones without the Deducciones node. */
  NOM_015_SIN_DEDUCCIONES("nom-015/sin-deducciones.xml",
      () -> BrokenCfdis.withNominaChanges(
          BrokenCfdis.withoutNomina(Cfdis.nomina(), "Deducciones"))),
  /** TotalOtrasDeducciones 400.00: the node adds up to 1600.00, not 1500.00. */
  NOM_016_TOTAL_DEDUCCIONES("nom-016/total-deducciones.xml",
      () -> BrokenCfdis.withNominaChanges(
          Cfdis.nomina(), "Deducciones", "TotalOtrasDeducciones", "400.00")),
  /** TipoContrato 01 without the employer's RegistroPatronal. */
  NOM_017_SIN_REGISTRO_PATRONAL("nom-017/sin-registro-patronal.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Emisor", "RegistroPatronal", null)),
  /** RegistroPatronal with no RiesgoPuesto for the employee. */
  NOM_018_SIN_RIESGO_PUESTO("nom-018/sin-riesgo-puesto.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Receptor", "RiesgoPuesto", null)),
  /** OrigenRecurso IP (own income) with MontoRecursoPropio. */
  NOM_019_MONTO_RECURSO_PROPIO("nom-019/monto-recurso-propio.xml",
      () -> BrokenCfdis.withNominaChanges(BrokenCfdis.withNominaChild(Cfdis.nomina(), "Emisor",
          "EntidadSNCF", "OrigenRecurso", "IP", "MontoRecursoPropio", "100.00"))),
  /** OrigenRecurso IM with a MontoRecursoPropio equal to everything paid (10000.00). */
  NOM_020_RECURSO_PROPIO_TOTAL("nom-020/recurso-propio-total.xml",
      () -> BrokenCfdis.withNominaChanges(BrokenCfdis.withNominaChild(Cfdis.nomina(), "Emisor",
          "EntidadSNCF", "OrigenRecurso", "IM", "MontoRecursoPropio", "10000.00"))),
  /** FechaInicioRelLaboral 2026-12-01, after FechaFinalPago 2026-11-30. */
  NOM_021_INICIO_RELACION("nom-021/inicio-relacion.xml",
      () -> BrokenCfdis.withNominaChanges(
          Cfdis.nomina(), "Receptor", "FechaInicioRelLaboral", "2026-12-01")),
  /** 400 weeks of seniority since 2020-01-01 (360 at most by 2026-11-30). */
  NOM_022_ANTIGUEDAD("nom-022/antiguedad.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Receptor", "Antigüedad", "P400W")),
  /** TipoContrato 09 (without RegistroPatronal) and TipoRegimen 02. */
  NOM_023_REGIMEN("nom-023/regimen.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Receptor", "TipoContrato", "09",
          "Emisor", "RegistroPatronal", null)),
  /** A CuentaBancaria of 12 digits. */
  NOM_024_CUENTA_LONGITUD("nom-024/cuenta-longitud.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Receptor", "Banco", "002",
          "Receptor", "CuentaBancaria", "123456789012")),
  /** A debit card number (16 digits) without Banco. */
  NOM_025_SIN_BANCO("nom-025/sin-banco.xml",
      () -> BrokenCfdis.withNominaChanges(
          Cfdis.nomina(), "Receptor", "CuentaBancaria", "1234567890123456")),
  /** ClaveEntFed TX, a state of the United States. */
  NOM_026_ENTIDAD_FEDERATIVA("nom-026/entidad-federativa.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Receptor", "ClaveEntFed", "TX")),
  /** One SubContratacion of 50 percent of the time. */
  NOM_027_PORCENTAJE_TIEMPO("nom-027/porcentaje-tiempo.xml",
      () -> BrokenCfdis.withNominaChanges(BrokenCfdis.withNominaChild(Cfdis.nomina(), "Receptor",
          "SubContratacion", "RfcLabora", Cfdis.EMISOR_RFC, "PorcentajeTiempo", "50"))),
  /** The wage Percepcion with ImporteGravado 9400.00 (totals unchanged). */
  NOM_028_IMPORTE_GRAVADO("nom-028/importe-gravado.xml",
      () -> BrokenCfdis.withNominaChanges(
          Cfdis.nomina(), "Percepcion", "ImporteGravado", "9400.00")),
  /** TotalGravado 9400.00: neither the percepciones nor TotalSueldos add up to it. */
  NOM_029_TOTAL_GRAVADO("nom-029/total-gravado.xml",
      () -> BrokenCfdis.withNominaChanges(
          Cfdis.nomina(), "Percepciones", "TotalGravado", "9400.00")),
  /** A third Percepcion (038) of 0.00 gravado and 0.00 exento. */
  NOM_030_PERCEPCION_EN_CERO("nom-030/percepcion-en-cero.xml",
      () -> BrokenCfdis.withNominaChanges(BrokenCfdis.withNominaChild(Cfdis.nomina(),
          "Percepciones", "Percepcion", "TipoPercepcion", "038", "Clave", "038",
          "Concepto", "Otros", "ImporteGravado", "0.00", "ImporteExento", "0.00"))),
  /** TotalJubilacionPensionRetiro 0.00 without percepciones 039 or 044. */
  NOM_031_TOTAL_JUBILACION("nom-031/total-jubilacion.xml",
      () -> BrokenCfdis.withNominaChanges(
          Cfdis.nomina(), "Percepciones", "TotalJubilacionPensionRetiro", "0.00")),
  /** A JubilacionPensionRetiro with TotalUnaExhibicion and MontoDiario (and no 039 or 044). */
  NOM_032_MONTO_DIARIO("nom-032/monto-diario.xml",
      () -> BrokenCfdis.withNominaChanges(BrokenCfdis.withNominaChild(Cfdis.nomina(),
          "Percepciones", "JubilacionPensionRetiro", "TotalUnaExhibicion", "1000.00",
          "MontoDiario", "100.00", "IngresoAcumulable", "1000.00",
          "IngresoNoAcumulable", "0.00"))),
  /** AccionesOTitulos in the wage Percepcion (001). */
  NOM_033_ACCIONES("nom-033/acciones.xml",
      () -> BrokenCfdis.withNominaChanges(BrokenCfdis.withNominaChild(Cfdis.nomina(),
          "Percepcion", "AccionesOTitulos", "ValorMercado", "100.000000",
          "PrecioAlOtorgarse", "90.000000"))),
  /** HorasExtra in the wage Percepcion (001). */
  NOM_034_HORAS_EXTRA("nom-034/horas-extra.xml",
      () -> BrokenCfdis.withNominaChanges(BrokenCfdis.withNominaChild(Cfdis.nomina(),
          "Percepcion", "HorasExtra", "Dias", "1", "TipoHoras", "01", "HorasExtra", "2",
          "ImportePagado", "200.00"))),
  /** Deduccion 006 (disability) without the Incapacidades node. */
  NOM_035_SIN_INCAPACIDADES("nom-035/sin-incapacidades.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Deduccion", "TipoDeduccion", "006")),
  /** Deduccion 006 of 300.00 with an Incapacidad of 200.00. */
  NOM_036_IMPORTE_INCAPACIDAD("nom-036/importe-incapacidad.xml",
      () -> BrokenCfdis.withNominaEdit(document -> {
        Cfdis.nominaElement(document, "Deduccion", 0).setAttribute("TipoDeduccion", "006");
        Cfdis.nominaChild(
            Cfdis.nominaChild(Cfdis.nominaElement(document, "Nomina", 0), "Incapacidades"),
            "Incapacidad", "DiasIncapacidad", "1", "TipoIncapacidad", "02",
            "ImporteMonetario", "200.00");
      })),
  /** TotalImpuestosRetenidos 1200.00 for an ISR deducción of 1100.00. */
  NOM_037_IMPUESTOS_RETENIDOS("nom-037/impuestos-retenidos.xml",
      () -> BrokenCfdis.withNominaEdit(document -> Cfdis.nominaElement(document, "Deduccion", 1)
          .setAttribute("Importe", "1100.00"))),
  /** The social security Deduccion of 0.00. */
  NOM_038_DEDUCCION_EN_CERO("nom-038/deduccion-en-cero.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Deduccion", "Importe", "0.00")),
  /** OtroPago 002 without SubsidioAlEmpleo. */
  NOM_039_SIN_SUBSIDIO("nom-039/sin-subsidio.xml",
      () -> BrokenCfdis.withNominaChanges(
          BrokenCfdis.withoutNomina(Cfdis.nomina(), "SubsidioAlEmpleo"))),
  /** A second OtroPago (999) of 0.00. */
  NOM_040_OTRO_PAGO_EN_CERO("nom-040/otro-pago-en-cero.xml",
      () -> BrokenCfdis.withNominaChanges(BrokenCfdis.withNominaChild(Cfdis.nomina(),
          "OtrosPagos", "OtroPago", "TipoOtroPago", "999", "Clave", "999",
          "Concepto", "Otros", "Importe", "0.00"))),
  /** A compensation with SaldoAFavor 100.00 and RemanenteSalFav 200.00. */
  NOM_041_SALDO_A_FAVOR("nom-041/saldo-a-favor.xml",
      () -> BrokenCfdis.withNominaChanges(BrokenCfdis.withNominaChild(Cfdis.nomina(),
          "OtroPago", "CompensacionSaldosAFavor", "SaldoAFavor", "100.00", "Año", "2025",
          "RemanenteSalFav", "200.00"))),
  /** A compensation of 2026 paid in November 2026. */
  NOM_042_ANIO_COMPENSACION("nom-042/anio-compensacion.xml",
      () -> BrokenCfdis.withNominaChanges(BrokenCfdis.withNominaChild(Cfdis.nomina(),
          "OtroPago", "CompensacionSaldosAFavor", "SaldoAFavor", "200.00", "Año", "2026",
          "RemanenteSalFav", "100.00"))),
  /** TipoRegimen 03 (retirees) with OtroPago 002. */
  NOM_043_REGIMEN_SUBSIDIO("nom-043/regimen-subsidio.xml",
      () -> BrokenCfdis.withNominaChanges(Cfdis.nomina(), "Receptor", "TipoRegimen", "03")),
  /** A subsidy of 10.00 paid for 5.00 caused (every total adjusted). */
  NOM_044_SUBSIDIO_PAGADO("nom-044/subsidio-pagado.xml",
      () -> BrokenCfdis.withNominaEdit(document -> {
        Cfdis.nominaElement(document, "OtroPago", 0).setAttribute("Importe", "10.00");
        Cfdis.nominaElement(document, "SubsidioAlEmpleo", 0)
            .setAttribute("SubsidioCausado", "5.00");
        Cfdis.nominaElement(document, "Nomina", 0).setAttribute("TotalOtrosPagos", "10.00");
        Element concepto = Cfdis.element(document, "Concepto", 0);
        concepto.setAttribute("ValorUnitario", "10010.00");
        concepto.setAttribute("Importe", "10010.00");
        document.getDocumentElement().setAttribute("SubTotal", "10010.00");
        document.getDocumentElement().setAttribute("Total", "8510.00");
      })),
  /** The comercio exterior complement in a comprobante de pago. */
  CCE_001_PAGO("cce-001/pago.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withCce(Cfdis.pago()))),
  CCE_002_CUENTA_PREDIAL("cce-002/cuenta-predial.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withChild(Cfdis.comercioExterior(),
          "Concepto", "CuentaPredial", "Numero", "12345"))),
  /** A traslado with comercio exterior to a receptor other than the emisor. */
  CCE_003_RECEPTOR_TRASLADO("cce-003/receptor-traslado.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.trasladoCce("02"),
          "Receptor", "Rfc", Cfdis.RECEPTOR_RFC)),
  CCE_004_OBJETO_IMP_TRASLADO("cce-004/objeto-imp-traslado.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.trasladoCce("02"), "Concepto", "ObjetoImp", "03")),
  CCE_005_DOS_COMPLEMENTOS("cce-005/dos-complementos.xml",
      () -> BrokenCfdis.withCceEdit(document -> {
        Element cce = Cfdis.cceElement(document, "ComercioExterior", 0);
        cce.getParentNode().appendChild(cce.cloneNode(true));
      })),
  /** The divisas complement next to comercio exterior (divisas is not validated: XSD-002). */
  CCE_006_OTRO_COMPLEMENTO("cce-006/otro-complemento.xml",
      () -> BrokenCfdis.withCceEdit(document -> {
        Element divisas = document.createElementNS(
            "http://www.sat.gob.mx/divisas", "divisas:Divisas");
        divisas.setAttribute("version", "1.0");
        divisas.setAttribute("tipoOperacion", "venta");
        Cfdis.cceElement(document, "ComercioExterior", 0).getParentNode().appendChild(divisas);
      })),
  /** MotivoTraslado in an ingreso. */
  CCE_007_MOTIVO_INGRESO("cce-007/motivo-ingreso.xml",
      () -> BrokenCfdis.withCceChanges("ComercioExterior", "MotivoTraslado", "02")),
  CCE_008_SIN_RELACIONADOS("cce-008/sin-relacionados.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.trasladoCce("01"))),
  CCE_009_SIN_NUM_CERTIFICADO("cce-009/sin-num-certificado.xml",
      () -> BrokenCfdis.withCceChanges("ComercioExterior", "CertificadoOrigen", "1")),
  /** NumeroExportadorConfiable with the receptor in the USA. */
  CCE_010_EXPORTADOR_CONFIABLE("cce-010/exportador-confiable.xml",
      () -> BrokenCfdis.withCceChanges(
          "ComercioExterior", "NumeroExportadorConfiable", "MX123456789")),
  CCE_011_SIN_INCOTERM("cce-011/sin-incoterm.xml",
      () -> BrokenCfdis.withCceChanges("ComercioExterior", "Incoterm", null)),
  CCE_012_CURP_EMISOR_MORAL("cce-012/curp-emisor-moral.xml",
      () -> BrokenCfdis.withCceChanges("Emisor", "Curp", Cfdis.EMPLEADO_CURP)),
  /** The emisor's address (the first cce20:Domicilio) in the USA. */
  CCE_013_PAIS_EMISOR("cce-013/pais-emisor.xml",
      () -> BrokenCfdis.withCceChanges("Domicilio", "Pais", "USA")),
  /** The receptor's address in the USA with an Estado that is not a US state. */
  CCE_014_ESTADO("cce-014/estado.xml",
      () -> BrokenCfdis.withCceEdit(document ->
          Cfdis.cceElement(document, "Domicilio", 1).setAttribute("Estado", "XX"))),
  /** Municipio 200, a key of Oaxaca and Puebla, in the emisor's address in Hidalgo. */
  CCE_015_MUNICIPIO("cce-015/municipio.xml",
      () -> BrokenCfdis.withCceChanges("Domicilio", "Municipio", "200")),
  /** Localidad 20, a key of other states, in the emisor's address in Hidalgo. */
  CCE_016_LOCALIDAD("cce-016/localidad.xml",
      () -> BrokenCfdis.withCceChanges("Domicilio", "Localidad", "20")),
  CCE_017_SIN_NUM_REG("cce-017/sin-num-reg.xml",
      () -> BrokenCfdis.withCceChanges("Receptor", "NumRegIdTrib", null)),
  /** The receptor's address moved to Mexico City while it keeps its NumRegIdTrib. */
  CCE_018_NUM_REG_MEX("cce-018/num-reg-mex.xml",
      () -> BrokenCfdis.withCceEdit(document -> {
        Element domicilio = Cfdis.cceElement(document, "Domicilio", 1);
        domicilio.setAttribute("Pais", "MEX");
        domicilio.setAttribute("Estado", "CMX");
        domicilio.setAttribute("CodigoPostal", "06000");
        domicilio.removeAttribute("Municipio");
      })),
  CCE_019_NUM_REG_PATRON("cce-019/num-reg-patron.xml",
      () -> BrokenCfdis.withCceChanges("Receptor", "NumRegIdTrib", "1234567890")),
  CCE_020_CODIGO_POSTAL("cce-020/codigo-postal.xml",
      () -> BrokenCfdis.withCceEdit(document ->
          Cfdis.cceElement(document, "Domicilio", 1).setAttribute("CodigoPostal", "TX-787"))),
  /** A traslado with two destinatarios. */
  CCE_021_DOS_DESTINATARIOS("cce-021/dos-destinatarios.xml",
      () -> BrokenCfdis.withChanges(
          BrokenCfdis.withDestinatarios(BrokenCfdis.trasladoCce("02"), 2))),
  CCE_022_SIN_NO_IDENTIFICACION("cce-022/sin-no-identificacion.xml",
      () -> BrokenCfdis.withCceEdit(document ->
          Cfdis.element(document, "Concepto", 1).removeAttribute("NoIdentificacion"))),
  CCE_023_MERCANCIA_SIN_CONCEPTO("cce-023/mercancia-sin-concepto.xml",
      () -> BrokenCfdis.withCceEdit(document ->
          Cfdis.cceElement(document, "Mercancia", 1).setAttribute("NoIdentificacion", "PROD-999"))),
  /** The second mercancía repeated with ValorDolares 0, so the totals still match. */
  CCE_024_MERCANCIA_REPETIDA("cce-024/mercancia-repetida.xml",
      () -> BrokenCfdis.withCceEdit(document -> {
        Element mercancia = Cfdis.cceElement(document, "Mercancia", 1);
        Element copia = (Element) mercancia.cloneNode(true);
        copia.setAttribute("ValorDolares", "0");
        mercancia.getParentNode().appendChild(copia);
      })),
  CCE_025_CANTIDAD_TRASLADO("cce-025/cantidad-traslado.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.trasladoCce("02"),
          "Concepto", "Cantidad", "1.0000")),
  CCE_026_UNIDAD_TRASLADO("cce-026/unidad-traslado.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.trasladoCce("02"), "Concepto", "Unidad", "Pieza")),
  CCE_027_TOTAL_USD("cce-027/total-usd.xml",
      () -> BrokenCfdis.withCceChanges("ComercioExterior", "TotalUSD", "1250.01")),
  /** ValorDolares 1001.00 for an Importe of 1000.00 at 20.00 per dollar (TotalUSD to match). */
  CCE_028_VALOR_DOLARES_IMPORTE("cce-028/valor-dolares-importe.xml",
      () -> BrokenCfdis.withCceChanges(
          "Mercancia", "ValorDolares", "1001.00", "ComercioExterior", "TotalUSD", "1251.00")),
  CCE_029_FRACCION_SERVICIO("cce-029/fraccion-servicio.xml",
      () -> {
        Document document = BrokenCfdis.trasladoCce("02");
        Cfdis.cceElement(document, "Mercancia", 0)
            .setAttribute("FraccionArancelaria", "8471300199");
        return BrokenCfdis.withChanges(document);
      }),
  /** Samples (9801000100) without a Descuento in their concepto. */
  CCE_030_MUESTRAS("cce-030/muestras.xml",
      () -> BrokenCfdis.withCceEdit(document -> Cfdis.cceElement(document, "Mercancia", 1)
          .setAttribute("FraccionArancelaria", "9801000100"))),
  CCE_031_SIN_CANTIDAD_ADUANA("cce-031/sin-cantidad-aduana.xml",
      () -> BrokenCfdis.withCceEdit(document ->
          Cfdis.cceElement(document, "Mercancia", 1).removeAttribute("CantidadAduana"))),
  /** ValorUnitarioAduana 0 with ValorDolares 1 (TotalUSD to match). */
  CCE_032_VALOR_UNITARIO_ADUANA("cce-032/valor-unitario-aduana.xml",
      () -> BrokenCfdis.withCceEdit(document -> {
        Element mercancia = Cfdis.cceElement(document, "Mercancia", 1);
        mercancia.setAttribute("ValorUnitarioAduana", "0");
        mercancia.setAttribute("ValorDolares", "1");
        Cfdis.cceElement(document, "ComercioExterior", 0).setAttribute("TotalUSD", "1001.00");
      })),
  /** CantidadAduana 6 at 50.00 for a ValorDolares of 250.00. */
  CCE_033_VALOR_DOLARES_ADUANA("cce-033/valor-dolares-aduana.xml",
      () -> BrokenCfdis.withCceEdit(document ->
          Cfdis.cceElement(document, "Mercancia", 1).setAttribute("CantidadAduana", "6"))),
  /** Colonia 0002, which is not a colonia of the emisor's postal code 42000. */
  CCE_034_COLONIA("cce-034/colonia.xml",
      () -> BrokenCfdis.withCceEdit(document -> {
        Element domicilio = Cfdis.cceElement(document, "Domicilio", 0);
        domicilio.setAttribute("CodigoPostal", "42000");
        domicilio.setAttribute("Colonia", "0002");
      })),
  /** Emisor in Hidalgo with the postal code 20000 of Aguascalientes. */
  CCE_035_CODIGO_POSTAL("cce-035/codigo-postal.xml",
      () -> BrokenCfdis.withCceEdit(document -> Cfdis.cceElement(document, "Domicilio", 0)
          .setAttribute("CodigoPostal", "20000"))),
  CCP_001_PAGO("ccp-001/pago.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withCcp(Cfdis.pago()))),
  CCP_002_DOS_COMPLEMENTOS("ccp-002/dos-complementos.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        Element ccp = Cfdis.ccpElement(document, "CartaPorte", 0);
        ccp.getParentNode().appendChild(ccp.cloneNode(true));
      })),
  CCP_003_OTRO_COMPLEMENTO("ccp-003/otro-complemento.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        Element divisas = document.createElementNS(
            "http://www.sat.gob.mx/divisas", "divisas:Divisas");
        divisas.setAttribute("version", "1.0");
        divisas.setAttribute("tipoOperacion", "venta");
        Cfdis.ccpElement(document, "CartaPorte", 0).getParentNode().appendChild(divisas);
      })),
  CCP_004_MONEDA_TRASLADO("ccp-004/moneda-traslado.xml",
      () -> BrokenCfdis.withChanges(Cfdis.cartaPorte(), "Comprobante", "Moneda", "MXN")),
  CCP_005_OBJETO_IMP("ccp-005/objeto-imp.xml",
      () -> BrokenCfdis.withChanges(Cfdis.cartaPorte(), "Concepto", "ObjetoImp", "06")),
  CCP_006_RECEPTOR_TRASLADO("ccp-006/receptor-traslado.xml",
      () -> BrokenCfdis.withChanges(Cfdis.cartaPorte(),
          "Receptor", "Rfc", Cfdis.RECEPTOR_RFC,
          "Receptor", "Nombre", Cfdis.RECEPTOR_NOMBRE,
          "Receptor", "DomicilioFiscalReceptor", Cfdis.RECEPTOR_CP)),
  /** An ingreso with Carta Porte whose conceptos are not freight transport services. */
  CCP_007_CLAVE_INGRESO("ccp-007/clave-ingreso.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withCcp(Cfdis.ingreso()))),
  CCP_008_INTERMODAL("ccp-008/intermodal.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withCcp(Cfdis.ingreso()),
          "Concepto", "ClaveProdServ", "78101900")),
  CCP_009_USO_CFDI("ccp-009/uso-cfdi.xml",
      () -> BrokenCfdis.withChanges(Cfdis.cartaPorte(), "Receptor", "UsoCFDI", "G03")),
  CCP_010_REGIMENES_NACIONAL("ccp-010/regimenes-nacional.xml",
      () -> BrokenCfdis.withCcpEdit(document -> regimen(document, "IMD"))),
  /** A definitive import regime (IMD) for goods leaving the country. */
  CCP_011_REGIMEN_SALIDA("ccp-011/regimen-salida.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        internacional(document, "Salida");
        regimen(document, "IMD");
      })),
  CCP_012_SIN_ENTRADA_SALIDA("ccp-012/sin-entrada-salida.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        internacional(document, "Salida");
        Cfdis.ccpElement(document, "CartaPorte", 0).removeAttribute("EntradaSalidaMerc");
      })),
  CCP_013_SIN_DISTANCIA("ccp-013/sin-distancia.xml",
      () -> BrokenCfdis.withCcpChanges("CartaPorte", "TotalDistRec", null)),
  CCP_014_DISTANCIA("ccp-014/distancia.xml",
      () -> BrokenCfdis.withCcpChanges("CartaPorte", "TotalDistRec", "100.00")),
  CCP_015_POLO_SIN_ISTMO("ccp-015/polo-sin-istmo.xml",
      () -> BrokenCfdis.withCcpChanges("CartaPorte", "UbicacionPoloOrigen", "01")),
  /** Both ubicaciones are destinations: no origin for the road transport. */
  CCP_016_SIN_ORIGEN("ccp-016/sin-origen.xml",
      () -> BrokenCfdis.withCcpChanges(
          "Ubicacion", "TipoUbicacion", "Destino",
          "Ubicacion", "IDUbicacion", "DE000002",
          "Ubicacion", "DistanciaRecorrida", "10.00",
          "CartaPorte", "TotalDistRec", "105.50")),
  CCP_017_SIN_ID_UBICACION("ccp-017/sin-id-ubicacion.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        Cfdis.ccpChild(Cfdis.ccpElement(document, "Mercancia", 0), "CantidadTransporta",
            "Cantidad", "10", "IDOrigen", "OR000001", "IDDestino", "DE000001");
        Cfdis.ccpElement(document, "Ubicacion", 0).removeAttribute("IDUbicacion");
      })),
  CCP_018_SIN_NUM_REG_ID_TRIB("ccp-018/sin-num-reg-id-trib.xml",
      () -> BrokenCfdis.withCcpEdit(document -> Cfdis.ccpElement(document, "Ubicacion", 1)
          .setAttribute("RFCRemitenteDestinatario", "XEXX010101000"))),
  CCP_019_RESIDENCIA_MEX("ccp-019/residencia-mex.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        Element destino = Cfdis.ccpElement(document, "Ubicacion", 1);
        destino.setAttribute("RFCRemitenteDestinatario", "XEXX010101000");
        destino.setAttribute("NumRegIdTrib", "123456789");
        destino.setAttribute("ResidenciaFiscal", "MEX");
      })),
  CCP_020_ESTACION_AUTOTRANSPORTE("ccp-020/estacion-autotransporte.xml",
      () -> BrokenCfdis.withCcpChanges(
          "Ubicacion", "NumEstacion", "PM001",
          "Ubicacion", "NombreEstacion", "Rosarito")),
  CCP_021_NOMBRE_SIN_ESTACION("ccp-021/nombre-sin-estacion.xml",
      () -> BrokenCfdis.withCcpChanges("Ubicacion", "NombreEstacion", "Rosarito")),
  CCP_022_NAVEGACION_AUTOTRANSPORTE("ccp-022/navegacion-autotransporte.xml",
      () -> BrokenCfdis.withCcpChanges("Ubicacion", "NavegacionTrafico", "Altura")),
  CCP_023_TIPO_ESTACION_AUTOTRANSPORTE("ccp-023/tipo-estacion-autotransporte.xml",
      () -> BrokenCfdis.withCcpChanges("Ubicacion", "TipoEstacion", "01")),
  CCP_024_DISTANCIA_ORIGEN("ccp-024/distancia-origen.xml",
      () -> BrokenCfdis.withCcpChanges("Ubicacion", "DistanciaRecorrida", "10.00")),
  CCP_025_SIN_DOMICILIO("ccp-025/sin-domicilio.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        Element domicilio = Cfdis.ccpElement(document, "Domicilio", 0);
        domicilio.getParentNode().removeChild(domicilio);
      })),
  CCP_026_ESTADO("ccp-026/estado.xml",
      () -> BrokenCfdis.withCcpChanges("Domicilio", "Estado", "TX")),
  CCP_027_MUNICIPIO("ccp-027/municipio.xml",
      () -> BrokenCfdis.withCcpChanges("Domicilio", "Municipio", "999")),
  CCP_028_LOCALIDAD("ccp-028/localidad.xml",
      () -> BrokenCfdis.withCcpChanges("Domicilio", "Localidad", "99")),
  CCP_029_SIN_TRANSPORTE("ccp-029/sin-transporte.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        Element auto = Cfdis.ccpElement(document, "Autotransporte", 0);
        auto.getParentNode().removeChild(auto);
        Cfdis.ccpElement(document, "CartaPorte", 0).removeAttribute("TotalDistRec");
        Cfdis.ccpElement(document, "Ubicacion", 1).removeAttribute("DistanciaRecorrida");
      })),
  CCP_030_PESO_BRUTO("ccp-030/peso-bruto.xml",
      () -> BrokenCfdis.withCcpChanges("Mercancias", "PesoBrutoTotal", "121.000")),
  CCP_031_PESO_NETO("ccp-031/peso-neto.xml",
      () -> BrokenCfdis.withCcpMaritimoEdit(document -> Cfdis.ccpElement(document, "Mercancias", 0)
          .setAttribute("PesoNetoTotal", "90.000"))),
  CCP_032_LOGISTICA_MARITIMO("ccp-032/logistica-maritimo.xml",
      () -> BrokenCfdis.withCcpMaritimoEdit(document -> Cfdis.ccpElement(document, "Mercancias", 0)
          .setAttribute("LogisticaInversaRecoleccionDevolucion", "Sí"))),
  CCP_033_NUM_TOTAL("ccp-033/num-total.xml",
      () -> BrokenCfdis.withCcpChanges("Mercancias", "NumTotalMercancias", "2")),
  /** Mercancía 12131500 (explosivos), whose Material peligroso column is 1, without the flag. */
  CCP_034_SIN_MATERIAL_PELIGROSO("ccp-034/sin-material-peligroso.xml",
      () -> BrokenCfdis.withCcpChanges("Mercancia", "BienesTransp", "12131500")),
  CCP_035_SIN_CVE_MATERIAL("ccp-035/sin-cve-material.xml",
      () -> BrokenCfdis.withCcpChanges(
          "Mercancia", "BienesTransp", "12131500",
          "Mercancia", "MaterialPeligroso", "Sí",
          "Seguros", "AseguraMedAmbiente", "ASEGURADORA AMBIENTAL DE PRUEBA",
          "Seguros", "PolizaMedAmbiente", "POL-AMB-0001")),
  CCP_036_SIN_EMBALAJE("ccp-036/sin-embalaje.xml",
      () -> BrokenCfdis.withCcpChanges(
          "Mercancia", "BienesTransp", "12131500",
          "Mercancia", "MaterialPeligroso", "Sí",
          "Mercancia", "CveMaterialPeligroso", "0004",
          "Seguros", "AseguraMedAmbiente", "ASEGURADORA AMBIENTAL DE PRUEBA",
          "Seguros", "PolizaMedAmbiente", "POL-AMB-0001")),
  /** Sector 04 (sustancias tóxicas) with NomQuimico but without NumCAS. */
  CCP_037_COFEPRIS("ccp-037/cofepris.xml",
      () -> BrokenCfdis.withCcpChanges(
          "Mercancia", "SectorCOFEPRIS", "04",
          "Mercancia", "NomQuimico", "Sustancia de prueba")),
  CCP_038_PERMISO_NACIONAL("ccp-038/permiso-nacional.xml",
      () -> BrokenCfdis.withCcpChanges("Mercancia", "PermisoImportacion", "P00001")),
  CCP_039_SIN_MONEDA("ccp-039/sin-moneda.xml",
      () -> BrokenCfdis.withCcpChanges("Mercancia", "ValorMercancia", "1000.00")),
  CCP_040_TIPO_MATERIA_NACIONAL("ccp-040/tipo-materia-nacional.xml",
      () -> BrokenCfdis.withCcpChanges("Mercancia", "TipoMateria", "01")),
  CCP_041_SIN_DOCUMENTACION("ccp-041/sin-documentacion.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        internacional(document, "Entrada");
        regimen(document, "IMD");
      })),
  CCP_042_PEDIMENTO_SALIDA("ccp-042/pedimento-salida.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        internacional(document, "Salida");
        regimen(document, "EXD");
        documento(document, "TipoDocumento", "01");
      })),
  CCP_043_SIN_NUM_PEDIMENTO("ccp-043/sin-num-pedimento.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        internacional(document, "Entrada");
        regimen(document, "IMD");
        documento(document, "TipoDocumento", "01");
      })),
  CCP_044_SIN_IDENT_DOC("ccp-044/sin-ident-doc.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        internacional(document, "Entrada");
        regimen(document, "IMD");
        documento(document, "TipoDocumento", "02");
      })),
  CCP_045_SIN_RFC_IMPO("ccp-045/sin-rfc-impo.xml",
      () -> BrokenCfdis.withCcpEdit(document -> {
        internacional(document, "Entrada");
        regimen(document, "IMD");
        documento(document, "TipoDocumento", "01", "NumPedimento", Fixture.PEDIMENTO);
      })),
  /** A traslado of packaging (31181701) without GuiasIdentificacion. */
  CCP_046_SIN_GUIAS("ccp-046/sin-guias.xml",
      () -> BrokenCfdis.withChanges(Cfdis.cartaPorte(), "Concepto", "ClaveProdServ", "31181701")),
  CCP_047_ID_ORIGEN("ccp-047/id-origen.xml",
      () -> BrokenCfdis.withCcpEdit(document -> Cfdis.ccpChild(
          Cfdis.ccpElement(document, "Mercancia", 0), "CantidadTransporta",
          "Cantidad", "10", "IDOrigen", "OR000009", "IDDestino", "DE000001"))),
  CCP_048_CVES_TRANSPORTE("ccp-048/cves-transporte.xml",
      () -> BrokenCfdis.withCcpEdit(document -> Cfdis.ccpChild(
          Cfdis.ccpElement(document, "Mercancia", 0), "CantidadTransporta",
          "Cantidad", "10", "IDOrigen", "OR000001", "IDDestino", "DE000001",
          "CvesTransporte", "01"))),
  CCP_049_SIN_DETALLE("ccp-049/sin-detalle.xml",
      () -> BrokenCfdis.withCcpMaritimoEdit(document -> {
        Element detalle = Cfdis.ccpElement(document, "DetalleMercancia", 0);
        detalle.getParentNode().removeChild(detalle);
      })),
  /** Environmental insurance without any hazardous mercancía. */
  CCP_050_SEGURO_AMBIENTAL("ccp-050/seguro-ambiental.xml",
      () -> BrokenCfdis.withCcpChanges(
          "Seguros", "AseguraMedAmbiente", "ASEGURADORA AMBIENTAL DE PRUEBA",
          "Seguros", "PolizaMedAmbiente", "POL-AMB-0001")),
  /** A tractor with semitrailer (T3S2, Remolque column 1) without Remolques. */
  CCP_051_SIN_REMOLQUES("ccp-051/sin-remolques.xml",
      () -> BrokenCfdis.withCcpChanges("IdentificacionVehicular", "ConfigVehicular", "T3S2")),
  CCP_052_SIN_PERMISO_NAVEGACION("ccp-052/sin-permiso-navegacion.xml",
      () -> BrokenCfdis.withCcpMaritimoEdit(document ->
          Cfdis.ccpElement(document, "TransporteMaritimo", 0)
              .setAttribute("NacionalidadEmbarc", "USA"))),
  /** A standard 20 ft container (CM005) with the IdCCPRelacionado of a ferry. */
  CCP_053_CONTENEDOR_FERRI("ccp-053/contenedor-ferri.xml",
      () -> BrokenCfdis.withCcpMaritimoEdit(document -> Cfdis.ccpChild(
          Cfdis.ccpElement(document, "TransporteMaritimo", 0), "Contenedor",
          "TipoContenedor", "CM005",
          "MatriculaContenedor", "ABCU1234567",
          "NumPrecinto", "PRE-00001",
          "IdCCPRelacionado", "CCC12345-1234-1234-1234-123456789ABC"))),
  CCP_054_SIN_NUM_REG_ID_TRIB("ccp-054/sin-num-reg-id-trib.xml",
      () -> BrokenCfdis.withCcpEdit(Cfdis.cartaPorteAereo(), document ->
          Cfdis.ccpElement(document, "TransporteAereo", 0).removeAttribute("RFCEmbarcador"))),
  /** A 50 kg container in a car of 0.100 t (intermodal service TS02). */
  CCP_055_TONELADAS("ccp-055/toneladas.xml",
      () -> BrokenCfdis.withCcpEdit(Cfdis.cartaPorteFerroviario(), document -> {
        Cfdis.ccpElement(document, "TransporteFerroviario", 0)
            .setAttribute("TipoDeServicio", "TS02");
        Cfdis.ccpChild(
            Cfdis.ccpElement(document, "Carro", 0), "Contenedor",
            "TipoContenedor", "TC01",
            "PesoContenedorVacio", "2000.000",
            "PesoNetoMercancia", "50.000");
      })),
  CCP_056_SIN_CONTENEDOR("ccp-056/sin-contenedor.xml",
      () -> BrokenCfdis.withCcpEdit(Cfdis.cartaPorteFerroviario(), document ->
          Cfdis.ccpElement(document, "TransporteFerroviario", 0)
              .setAttribute("TipoDeServicio", "TS02"))),
  /** Road transport whose only figura is a notified party (04), not an operator. */
  CCP_057_SIN_OPERADOR("ccp-057/sin-operador.xml",
      () -> BrokenCfdis.withCcpChanges(
          "TiposFigura", "TipoFigura", "04",
          "TiposFigura", "NumLicencia", null)),
  CCP_058_SIN_LICENCIA("ccp-058/sin-licencia.xml",
      () -> BrokenCfdis.withCcpChanges("TiposFigura", "NumLicencia", null)),
  CCP_059_SIN_NUM_REG_ID_TRIB("ccp-059/sin-num-reg-id-trib.xml",
      () -> BrokenCfdis.withCcpChanges("TiposFigura", "RFCFigura", null)),
  /** An owner figura (02) without PartesTransporte. */
  CCP_060_SIN_PARTES("ccp-060/sin-partes.xml",
      () -> BrokenCfdis.withCcpEdit(document -> Cfdis.ccpChild(
          Cfdis.ccpElement(document, "FiguraTransporte", 0), "TiposFigura",
          "TipoFigura", "02",
          "RFCFigura", Cfdis.EMISOR_RFC,
          "NombreFigura", "PROPIETARIO DE PRUEBA"))),
  /** Colonia 0002, which is not a colonia of the origin's postal code 42000. */
  CCP_061_COLONIA("ccp-061/colonia.xml",
      () -> BrokenCfdis.withCcpChanges("Domicilio", "Colonia", "0002")),
  /** Origin in Hidalgo with the postal code 06000 of Mexico City. */
  CCP_062_CODIGO_POSTAL("ccp-062/codigo-postal.xml",
      () -> BrokenCfdis.withCcpChanges("Domicilio", "CodigoPostal", "06000")),
  /** IVA of the comprobante 232.15 instead of 232.14 (totals adjusted to match). */
  IMP_001_TRASLADO(
      "imp-001/traslado.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Comprobante/Traslado", "Importe", "232.15",
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "232.15",
          "Comprobante", "Total", "1683.05")),
  /** ISR withheld 90.00 instead of 100.00 (totals adjusted to match). */
  IMP_002_RETENCION(
      "imp-002/retencion.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingresoConRetencion(),
          "Comprobante/Retencion", "Importe", "90.00",
          "Comprobante/Impuestos", "TotalImpuestosRetenidos", "90.00",
          "Comprobante", "Total", "1593.04")),
  /** TotalImpuestosTrasladados 232.00 while the traslados add up to 232.14. */
  IMP_003_TOTAL_TRASLADADOS(
      "imp-003/total-trasladados.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "232.00", "Comprobante", "Total", "1682.90")),
  /** TotalImpuestosRetenidos 99.00 while the retenciones add up to 100.00. */
  IMP_004_TOTAL_RETENIDOS(
      "imp-004/total-retenidos.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingresoConRetencion(),
          "Comprobante/Impuestos", "TotalImpuestosRetenidos", "99.00", "Comprobante", "Total", "1584.04")),
  /** IVA of the first concepto 160.02, outside 159.99 – 160.01 (comprobante totals adjusted to match). */
  IMP_005_TRASLADO(
      "imp-005/traslado.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Traslado", "Importe", "160.02",
          "Comprobante/Traslado", "Importe", "232.16",
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "232.16",
          "Comprobante", "Total", "1683.06")),
  /** ISR withheld in the concepto 100.02, outside 99.99 – 100.01 (comprobante totals adjusted to match). */
  IMP_006_RETENCION(
      "imp-006/retencion.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingresoConRetencion(),
          "Retencion", "Importe", "100.02",
          "Comprobante/Retencion", "Importe", "100.02",
          "Comprobante/Impuestos", "TotalImpuestosRetenidos", "100.02",
          "Comprobante", "Total", "1583.02")),
  /** Concepto 1 with ObjetoImp 02 and no Impuestos; the comprobante keeps only concepto 2's tax. */
  IMP_007_SIN_IMPUESTOS(
      "imp-007/sin-impuestos.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.without(Cfdis.ingreso(), "Impuestos"),
          "Comprobante/Traslado", "Base", "450.90",
          "Comprobante/Traslado", "Importe", "72.14",
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "72.14",
          "Comprobante", "Total", "1523.04")),
  IMP_008_OBJETO_IMP("imp-008/objeto-imp.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Concepto", "ObjetoImp", "01")),
  /** Concepto 1 with an Impuestos node that has no Traslados nor Retenciones. */
  IMP_009_IMPUESTOS_VACIO(
      "imp-009/impuestos-vacio.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.without(Cfdis.ingreso(), "Traslados"),
          "Comprobante/Traslado", "Base", "450.90",
          "Comprobante/Traslado", "Importe", "72.14",
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "72.14",
          "Comprobante", "Total", "1523.04")),
  IMP_010_OBJETO_IMP_06("imp-010/objeto-imp-06.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Concepto", "ObjetoImp", "06")),
  /** ObjetoImp 07 with an IVA traslado and no IEPS: two IMP-011. */
  IMP_011_OBJETO_IMP_07("imp-011/objeto-imp-07.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Concepto", "ObjetoImp", "07")),
  /** An Exento traslado that keeps TasaOCuota and Importe; its group leaves the comprobante. */
  IMP_012_EXENTO(
      "imp-012/exento-con-importe.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Traslado", "TipoFactor", "Exento",
          "Comprobante/Traslado", "Base", "450.90",
          "Comprobante/Traslado", "Importe", "72.14",
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "72.14",
          "Comprobante", "Total", "1523.04")),
  /** A Tasa traslado without Importe; the comprobante adds only concepto 2's amount. */
  IMP_013_SIN_IMPORTE(
      "imp-013/tasa-sin-importe.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Traslado", "Importe", null,
          "Comprobante/Traslado", "Importe", "72.14",
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "72.14",
          "Comprobante", "Total", "1523.04")),
  IMP_014_RETENCION_EXENTO("imp-014/retencion-exento.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingresoConRetencion(), "Retencion", "TipoFactor", "Exento")),
  /** An IVA traslado at 15%, not in c_TasaOCuota; its group leaves the comprobante. */
  IMP_015_TASA(
      "imp-015/tasa.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Traslado", "TasaOCuota", "0.150000",
          "Traslado", "Importe", "150.00",
          "Comprobante/Traslado", "Base", "450.90",
          "Comprobante/Traslado", "Importe", "72.14",
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "72.14",
          "Comprobante", "Total", "1523.04")),
  /** An ISR retención at 40%, above the c_TasaOCuota range. */
  IMP_016_RETENCION_TASA(
      "imp-016/retencion-tasa.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingresoConRetencion(),
          "Retencion", "TasaOCuota", "0.400000",
          "Retencion", "Importe", "400.00",
          "Comprobante/Retencion", "Importe", "400.00",
          "Comprobante/Impuestos", "TotalImpuestosRetenidos", "400.00",
          "Comprobante", "Total", "1283.04")),
  IMP_018_SIN_TOTAL_RETENIDOS("imp-018/sin-total-retenidos.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingresoConRetencion(),
          "Comprobante/Impuestos", "TotalImpuestosRetenidos", null)),
  IMP_019_SIN_TOTAL_TRASLADADOS("imp-019/sin-total-trasladados.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", null)),
  /** The comprobante's ISR retención twice; the totals count both. */
  IMP_020_RETENCION_REPETIDA(
      "imp-020/retencion-repetida.xml",
      () -> BrokenCfdis.withChanges(
          BrokenCfdis.duplicate(Cfdis.ingresoConRetencion(), "Retencion"),
          "Comprobante/Impuestos", "TotalImpuestosRetenidos", "200.00",
          "Comprobante", "Total", "1483.04")),
  /** The comprobante's IVA 16% traslado twice; the totals count both. */
  IMP_021_TRASLADO_REPETIDO(
      "imp-021/traslado-repetido.xml",
      () -> BrokenCfdis.withChanges(
          BrokenCfdis.duplicate(Cfdis.ingreso(), "Traslado"),
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "464.28",
          "Comprobante", "Total", "1915.18")),
  TOTAL_005_TRASLADO_DECIMALES("total-005/traslado-decimales.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Comprobante/Traslado", "Base", "1450.900",
          "Comprobante/Traslado", "Importe", "232.140")),
  TOTAL_005_RETENCION_DECIMALES("total-005/retencion-decimales.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingresoConRetencion(),
          "Comprobante/Retencion", "Importe", "100.000")),
  TIPO_001_FORMA_PAGO("tipo-001/forma-pago.xml",
      () -> BrokenCfdis.withChanges(Cfdis.traslado(), "Comprobante", "FormaPago", "99")),
  TIPO_002_METODO_PAGO("tipo-002/metodo-pago.xml",
      () -> BrokenCfdis.withChanges(Cfdis.traslado(), "Comprobante", "MetodoPago", "PUE")),
  TIPO_003_SUBTOTAL("tipo-003/subtotal.xml",
      () -> BrokenCfdis.withChanges(Cfdis.traslado(),
          "Comprobante", "SubTotal", "1000", "Comprobante", "Total", "1000")),
  TIPO_004_DESCUENTO("tipo-004/descuento.xml",
      () -> BrokenCfdis.withChanges(Cfdis.traslado(), "Concepto", "Descuento", "10.00")),
  TIPO_005_IMPUESTOS("tipo-005/impuestos.xml",
      () -> BrokenCfdis.withChanges(BrokenCfdis.withImpuestos(Cfdis.traslado()))),
  MONEDA_001_TIPO_CAMBIO_MXN("moneda-001/tipo-cambio-mxn.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Comprobante", "TipoCambio", "17.5")),
  MONEDA_002_SIN_TIPO_CAMBIO("moneda-002/sin-tipo-cambio.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Comprobante", "Moneda", "USD")),
  MONEDA_003_TIPO_CAMBIO_XXX("moneda-003/tipo-cambio-xxx.xml",
      () -> BrokenCfdis.withChanges(Cfdis.traslado(), "Comprobante", "TipoCambio", "1")),
  MONEDA_004_PATRON("moneda-004/patron.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(),
          "Comprobante", "Moneda", "USD", "Comprobante", "TipoCambio", "17.")),
  /**
   * An egreso whose only traslado is at 15% in the concepto and the comprobante: the comprobante
   * cannot differ from its conceptos without IMP-001, so this also gives IMP-015.
   */
  IMP_017_TASA_COMPROBANTE(
      "imp-017/tasa-comprobante.xml",
      () -> BrokenCfdis.withChanges(Cfdis.egreso(),
          "Traslado", "TasaOCuota", "0.150000",
          "Traslado", "Importe", "15.00",
          "Comprobante/Traslado", "TasaOCuota", "0.150000",
          "Comprobante/Traslado", "Importe", "15.00",
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "15.00",
          "Comprobante", "Total", "115.00")),
  /** MetodoPago PPD with FormaPago 03 instead of 99. */
  CAT_001_PPD_FORMA_PAGO(
      "cat-001/ppd-forma-pago.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Comprobante", "MetodoPago", "PPD")),
  /** UsoCFDI G03 with RegimenFiscalReceptor 610, which c_UsoCFDI does not list for G03. */
  CAT_002_USO_REGIMEN(
      "cat-002/uso-regimen.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Receptor", "RegimenFiscalReceptor", "610")),
  /** Emisor with a 12-character RFC (persona moral) and régimen 612 (persona física). */
  CAT_003_REGIMEN_PERSONA(
      "cat-003/regimen-persona.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Emisor", "RegimenFiscal", "612")),
  /**
   * UsoCFDI D01 (personas físicas) for a persona moral. Régimen 601 is not in the D01 list
   * either, so CAT-002 also appears: no régimen of a persona moral is.
   */
  CAT_004_USO_PERSONA(
      "cat-004/uso-persona.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Receptor", "UsoCFDI", "D01")),
  /** Generic RFC whose DomicilioFiscalReceptor is not the LugarExpedicion. */
  CAT_005_RFC_GENERICO(
      "cat-005/rfc-generico.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), Fixture.genericReceptor("86991"))),
  /** Ingreso to "PUBLICO EN GENERAL" without the InformacionGlobal node. */
  GLOBAL_001_SIN_NODO(
      "global-001/sin-nodo.xml",
      () -> CfdiXml.sign(Cfdis.publicoEnGeneral(), TestCsd.EKU9003173C9)),
  /** Quarterly periodicity (04) with Meses 14, a bimonthly key. */
  GLOBAL_002_MESES("global-002/meses.xml", () -> Fixture.global("04", "14", "2026")),
  /** Año 2027 in a comprobante dated 2026. */
  GLOBAL_003_ANIO("global-003/anio.xml", () -> Fixture.global("01", "11", "2027")),
  /**
   * Bimonthly periodicity (05) with a valid bimonthly Meses, but the emisor's régimen is 601: the
   * test CSD is a persona moral, which cannot have régimen 621.
   */
  GLOBAL_004_REGIMEN("global-004/regimen.xml", () -> Fixture.global("05", "17", "2026")),
  /** Receptor named "PUBLICO EN GENERAL" with the SAT test RFC URE180429TM6. */
  GLOBAL_005_NOMBRE(
      "global-005/nombre.xml",
      () -> BrokenCfdis.withChanges(Cfdis.ingreso(), "Receptor", "Nombre", "PUBLICO EN GENERAL"));

  /** Folder of the fixtures, relative to the classpath and to {@code src/test/resources}. */
  public static final String ROOT = "dev/crisscott/cfdi/fixtures/cfdi/";

  /**
   * Makes the Carta Porte international (TranspInternac Sí) in the given direction, with the
   * TipoMateria of its mercancía, unsigned.
   */
  static void internacional(Document document, String direccion) {
    Cfdis.ccpElement(document, "Mercancia", 0).setAttribute("TipoMateria", "01");
    Element ccp = Cfdis.ccpElement(document, "CartaPorte", 0);
    ccp.setAttribute("TranspInternac", "Sí");
    ccp.setAttribute("EntradaSalidaMerc", direccion);
    ccp.setAttribute("PaisOrigenDestino", "USA");
    ccp.setAttribute("ViaEntradaSalida", "01");
  }

  /** Adds a DocumentacionAduanera with the given attribute pairs to the mercancía, unsigned. */
  static void documento(Document document, String... attributes) {
    Element mercancia = Cfdis.ccpElement(document, "Mercancia", 0);
    Element documento = Cfdis.ccpChild(mercancia, "DocumentacionAduanera", attributes);
    mercancia.insertBefore(documento, mercancia.getFirstChild());
  }

  /** Adds RegimenesAduaneros with one regime as the first node of the Carta Porte, unsigned. */
  static void regimen(Document document, String clave) {
    Element ccp = Cfdis.ccpElement(document, "CartaPorte", 0);
    Element regimenes = Cfdis.ccpChild(ccp, "RegimenesAduaneros");
    Cfdis.ccpChild(regimenes, "RegimenAduaneroCCP", "RegimenAduanero", clave);
    ccp.insertBefore(regimenes, ccp.getFirstChild());
  }

  /**
   * Changes for a foreign receptor (XEXX010101000) resident in the USA, followed by {@code
   * extra} changes.
   */
  static String[] foreignReceptor(String... extra) {
    String[] base = {
      "Receptor", "Rfc", "XEXX010101000",
      "Receptor", "Nombre", "CLIENTE EXTRANJERO DE PRUEBA",
      "Receptor", "RegimenFiscalReceptor", "616",
      "Receptor", "UsoCFDI", "S01",
      "Receptor", "DomicilioFiscalReceptor", Cfdis.EMISOR_CP,
      "Receptor", "ResidenciaFiscal", "USA",
      "Receptor", "NumRegIdTrib", "123456789"
    };
    String[] all = java.util.Arrays.copyOf(base, base.length + extra.length);
    System.arraycopy(extra, 0, all, base.length, extra.length);
    return all;
  }

  /** Pedimento 2026, aduana 47, patente 3173, consecutivo 000123. */
  public static final String PEDIMENTO = "26  47  3173  6000123";

  /**
   * An unsigned ingreso whose first concepto has an ACuentaTerceros, an InformacionAduanera and a
   * Parte of 1 × 10.00 with the given Importe.
   */
  static org.w3c.dom.Document detalle(
      String rfcTercero, String regimenTercero, String pedimento, String parteImporte) {
    org.w3c.dom.Document document = Cfdis.ingreso();
    BrokenCfdis.withChild(document, "Concepto", "ACuentaTerceros",
        "RfcACuentaTerceros", rfcTercero,
        "NombreACuentaTerceros", "TERCERO DE PRUEBA",
        "RegimenFiscalACuentaTerceros", regimenTercero,
        "DomicilioFiscalACuentaTerceros", Cfdis.EMISOR_CP);
    BrokenCfdis.withChild(document, "Concepto", "InformacionAduanera",
        "NumeroPedimento", pedimento);
    BrokenCfdis.withChild(document, "Concepto", "Parte",
        "ClaveProdServ", "84111506",
        "Cantidad", "1",
        "Descripcion", "Componente (dato de prueba)",
        "ValorUnitario", "10.00",
        "Importe", parteImporte);
    return document;
  }

  /** Changes that turn the ingreso receptor into one with the generic RFC XAXX010101000. */
  static String[] genericReceptor(String domicilioFiscal) {
    return new String[] {
      "Receptor", "Rfc", "XAXX010101000",
      "Receptor", "Nombre", "CLIENTE DE PRUEBA",
      "Receptor", "RegimenFiscalReceptor", "616",
      "Receptor", "UsoCFDI", "S01",
      "Receptor", "DomicilioFiscalReceptor", domicilioFiscal
    };
  }

  /** A signed comprobante global with the given {@code InformacionGlobal} values. */
  static String global(String periodicidad, String meses, String anio) {
    return CfdiXml.sign(Cfdis.ingresoGlobal(periodicidad, meses, anio), TestCsd.EKU9003173C9);
  }

  private final String path;
  private final Supplier<String> generator;

  Fixture(String path, Supplier<String> generator) {
    this.path = path;
    this.generator = generator;
  }

  /** Path of the XML file, relative to {@link #ROOT}. */
  public String path() {
    return path;
  }

  /** Builds and signs the fixture from scratch. */
  public String generate() {
    return generator.get();
  }

  /** The committed XML as bytes, exactly as a user would pass it in. */
  public byte[] bytes() {
    return read().getBytes(java.nio.charset.StandardCharsets.UTF_8);
  }

  /** The committed XML, read from the classpath. */
  public String read() {
    try (var in = Fixture.class.getClassLoader().getResourceAsStream(ROOT + path)) {
      if (in == null) {
        throw new IllegalStateException(
            "Missing fixture " + path + "; run FixturesTest with -Dcfdi.fixtures.write=true");
      }
      return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }
}
