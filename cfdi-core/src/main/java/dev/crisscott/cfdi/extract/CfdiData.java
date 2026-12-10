package dev.crisscott.cfdi.extract;

import java.util.List;

/**
 * Key data of a CFDI, extracted deterministically. Names follow the Anexo 20 attributes in
 * camelCase and are part of the JSON contract ({@code datos} in the report).
 *
 * <p>Every value is the text written in the XML, unchanged: amounts keep their decimals and dates
 * their format, so the data never says more (or less) than the CFDI. Missing values are null and
 * empty lists stay empty; the JSON leaves both out.
 */
public record CfdiData(
    String version,
    String serie,
    String folio,
    String fecha,
    String tipoDeComprobante,
    String exportacion,
    String lugarExpedicion,
    String moneda,
    String tipoCambio,
    String formaPago,
    String metodoPago,
    String condicionesDePago,
    Emisor emisor,
    Receptor receptor,
    Totales totales,
    Impuestos impuestos,
    List<Concepto> conceptos,
    List<String> complementos,
    Timbre timbre) {

  public CfdiData {
    conceptos = List.copyOf(conceptos);
    complementos = List.copyOf(complementos);
  }

  public record Emisor(String rfc, String nombre, String regimenFiscal) {}

  public record Receptor(
      String rfc,
      String nombre,
      String domicilioFiscalReceptor,
      String regimenFiscalReceptor,
      String residenciaFiscal,
      String usoCFDI) {}

  public record Totales(
      String subTotal,
      String descuento,
      String total,
      String totalImpuestosTrasladados,
      String totalImpuestosRetenidos) {}

  /** Traslados and retenciones of the comprobante or of one concepto. */
  public record Impuestos(List<Impuesto> traslados, List<Impuesto> retenciones) {
    public Impuestos {
      traslados = List.copyOf(traslados);
      retenciones = List.copyOf(retenciones);
    }
  }

  /** One traslado or retención; comprobante-level retenciones carry only impuesto and importe. */
  public record Impuesto(
      String base, String impuesto, String tipoFactor, String tasaOCuota, String importe) {}

  public record Concepto(
      String claveProdServ,
      String noIdentificacion,
      String cantidad,
      String claveUnidad,
      String unidad,
      String descripcion,
      String valorUnitario,
      String importe,
      String descuento,
      String objetoImp,
      Impuestos impuestos) {}

  /** Data of the SAT stamp ({@code tfd:TimbreFiscalDigital}), present once the CFDI is stamped. */
  public record Timbre(
      String uuid, String fechaTimbrado, String rfcProvCertif, String noCertificadoSAT) {}
}
