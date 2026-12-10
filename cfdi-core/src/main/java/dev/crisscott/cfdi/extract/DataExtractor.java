package dev.crisscott.cfdi.extract;

import dev.crisscott.cfdi.xml.CfdiElements;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** Builds {@link CfdiData} from a parsed {@code cfdi:Comprobante}. Reads only; never computes. */
public final class DataExtractor {

  static final String TFD_NS = "http://www.sat.gob.mx/TimbreFiscalDigital";

  private DataExtractor() {}

  public static CfdiData extract(Element comprobante) {
    return new CfdiData(
        value(comprobante, "Version"),
        value(comprobante, "Serie"),
        value(comprobante, "Folio"),
        value(comprobante, "Fecha"),
        value(comprobante, "TipoDeComprobante"),
        value(comprobante, "Exportacion"),
        value(comprobante, "LugarExpedicion"),
        value(comprobante, "Moneda"),
        value(comprobante, "TipoCambio"),
        value(comprobante, "FormaPago"),
        value(comprobante, "MetodoPago"),
        value(comprobante, "CondicionesDePago"),
        first(comprobante, "Emisor")
            .map(e -> new CfdiData.Emisor(value(e, "Rfc"), value(e, "Nombre"), value(e, "RegimenFiscal")))
            .orElse(null),
        first(comprobante, "Receptor")
            .map(
                r ->
                    new CfdiData.Receptor(
                        value(r, "Rfc"),
                        value(r, "Nombre"),
                        value(r, "DomicilioFiscalReceptor"),
                        value(r, "RegimenFiscalReceptor"),
                        value(r, "ResidenciaFiscal"),
                        value(r, "UsoCFDI")))
            .orElse(null),
        totales(comprobante),
        first(comprobante, "Impuestos").map(DataExtractor::impuestos).orElse(null),
        CfdiElements.path(comprobante, "Conceptos", "Concepto").stream()
            .map(DataExtractor::concepto)
            .toList(),
        CfdiElements.path(comprobante, "Complemento").stream()
            .flatMap(c -> CfdiElements.elementChildren(c).stream())
            .map(Element::getTagName)
            .toList(),
        timbre(comprobante));
  }

  private static CfdiData.Totales totales(Element comprobante) {
    Optional<Element> impuestos = first(comprobante, "Impuestos");
    return new CfdiData.Totales(
        value(comprobante, "SubTotal"),
        value(comprobante, "Descuento"),
        value(comprobante, "Total"),
        impuestos.map(i -> value(i, "TotalImpuestosTrasladados")).orElse(null),
        impuestos.map(i -> value(i, "TotalImpuestosRetenidos")).orElse(null));
  }

  private static CfdiData.Concepto concepto(Element concepto) {
    return new CfdiData.Concepto(
        value(concepto, "ClaveProdServ"),
        value(concepto, "NoIdentificacion"),
        value(concepto, "Cantidad"),
        value(concepto, "ClaveUnidad"),
        value(concepto, "Unidad"),
        value(concepto, "Descripcion"),
        value(concepto, "ValorUnitario"),
        value(concepto, "Importe"),
        value(concepto, "Descuento"),
        value(concepto, "ObjetoImp"),
        first(concepto, "Impuestos").map(DataExtractor::impuestos).orElse(null));
  }

  private static CfdiData.Impuestos impuestos(Element impuestos) {
    return new CfdiData.Impuestos(
        impuestoList(impuestos, "Traslados", "Traslado"),
        impuestoList(impuestos, "Retenciones", "Retencion"));
  }

  private static List<CfdiData.Impuesto> impuestoList(Element impuestos, String group, String item) {
    return CfdiElements.path(impuestos, group, item).stream()
        .map(
            i ->
                new CfdiData.Impuesto(
                    value(i, "Base"),
                    value(i, "Impuesto"),
                    value(i, "TipoFactor"),
                    value(i, "TasaOCuota"),
                    value(i, "Importe")))
        .toList();
  }

  private static CfdiData.Timbre timbre(Element comprobante) {
    return CfdiElements.path(comprobante, "Complemento").stream()
        .flatMap(c -> CfdiElements.children(c, TFD_NS, "TimbreFiscalDigital").stream())
        .findFirst()
        .map(
            t ->
                new CfdiData.Timbre(
                    value(t, "UUID"),
                    value(t, "FechaTimbrado"),
                    value(t, "RfcProvCertif"),
                    value(t, "NoCertificadoSAT")))
        .orElse(null);
  }

  private static Optional<Element> first(Element parent, String name) {
    return CfdiElements.path(parent, name).stream().findFirst();
  }

  private static String value(Element element, String attribute) {
    return element.hasAttribute(attribute) ? element.getAttribute(attribute) : null;
  }
}
