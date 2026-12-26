package dev.crisscott.cfdi.fixtures;

import static dev.crisscott.cfdi.fixtures.CfdiXml.child;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Fictitious stamped CFDIs for the month review: PPD invoices, payment complements and credit
 * notes. They match the schema, but their sello and stamp are made up, and the lines of an invoice
 * do not follow its total: the review does not look at them.
 */
public final class MonthCfdis {

  public static final String TAXPAYER = Cfdis.EMISOR_RFC;
  public static final String CUSTOMER = Cfdis.RECEPTOR_RFC;

  private static final String TFD_NS = "http://www.sat.gob.mx/TimbreFiscalDigital";

  private MonthCfdis() {}

  /** One {@code DoctoRelacionado}: installment, previous balance, amount paid, what is left. */
  public record Docto(
      String document, String currency, int installment, String previous, String paid, String left) {

    public static Docto of(String document, int installment, String previous, String paid, String left) {
      return new Docto(document, "MXN", installment, previous, paid, left);
    }
  }

  /** A made-up UUID that ends in {@code number}. */
  public static String uuid(int number) {
    return "00000000-0000-4000-8000-%012d".formatted(number);
  }

  /** A PPD invoice from the taxpayer to the customer. */
  public static Document invoice(int number, String date, String total) {
    Document document = Cfdis.ingreso();
    Element comprobante = document.getDocumentElement();
    comprobante.setAttribute("Fecha", date + "T10:00:00");
    comprobante.setAttribute("Total", total);
    comprobante.setAttribute("MetodoPago", "PPD");
    comprobante.setAttribute("FormaPago", "99");
    stamp(document, uuid(number));
    return document;
  }

  /** A payment complement from the taxpayer to the customer with one {@code Pago}. */
  public static Document payment(int number, String paidOn, Docto... doctos) {
    Document document = Cfdis.pago();
    document.getDocumentElement().setAttribute("Fecha", paidOn + "T15:00:00");
    Element pago = Cfdis.pagoElement(document, "Pago", 0);
    pago.setAttribute("FechaPago", paidOn + "T12:00:00");
    Element model = Cfdis.pagoElement(document, "DoctoRelacionado", 0);
    for (Docto docto : doctos) {
      Element element = (Element) model.cloneNode(true);
      element.setAttribute("IdDocumento", docto.document());
      element.setAttribute("MonedaDR", docto.currency());
      element.setAttribute("NumParcialidad", String.valueOf(docto.installment()));
      element.setAttribute("ImpSaldoAnt", docto.previous());
      element.setAttribute("ImpPagado", docto.paid());
      element.setAttribute("ImpSaldoInsoluto", docto.left());
      pago.insertBefore(element, model);
    }
    pago.removeChild(model);
    stamp(document, uuid(number));
    return document;
  }

  /** A credit note of 116.00 related to {@code invoice}. */
  public static Document creditNote(int number, String date, String invoice) {
    Document document = Cfdis.egreso();
    document.getDocumentElement().setAttribute("Fecha", date + "T10:00:00");
    Cfdis.element(document, "CfdiRelacionado", 0).setAttribute("UUID", invoice);
    stamp(document, uuid(number));
    return document;
  }

  /** Makes {@code document} replace {@code original} (TipoRelacion 04). */
  public static Document replacing(Document document, String original) {
    Element comprobante = document.getDocumentElement();
    Element group = CfdiXml.element(document, "CfdiRelacionados", "TipoRelacion", "04");
    child(group, "CfdiRelacionado", "UUID", original);
    comprobante.insertBefore(group, Cfdis.element(document, "Emisor", 0));
    return document;
  }

  /** The same CFDI with issuer and receiver exchanged, so the taxpayer receives it. */
  public static Document received(Document document) {
    return parties(document, CUSTOMER, TAXPAYER);
  }

  public static Document parties(Document document, String issuer, String receiver) {
    Cfdis.element(document, "Emisor", 0).setAttribute("Rfc", issuer);
    Cfdis.element(document, "Receptor", 0).setAttribute("Rfc", receiver);
    return document;
  }

  /** Changes an attribute of the comprobante. */
  public static Document with(Document document, String attribute, String value) {
    document.getDocumentElement().setAttribute(attribute, value);
    return document;
  }

  public static byte[] bytes(Document document) {
    return CfdiXml.toXml(document).getBytes(StandardCharsets.UTF_8);
  }

  /**
   * The folder of the examples: an invoice of 1160.00 with a payment of 500.00, one paid in full,
   * and one received without complements.
   */
  public static List<Document> example() {
    return List.of(
        invoice(1, "2026-11-05", "1160.00"),
        payment(2, "2026-11-20", Docto.of(uuid(1), 1, "1160.00", "500.00", "660.00")),
        invoice(3, "2026-11-06", "232.00"),
        payment(4, "2026-11-21", Docto.of(uuid(3), 1, "232.00", "232.00", "0.00")),
        received(invoice(5, "2026-11-07", "348.00")));
  }

  private static void stamp(Document document, String uuid) {
    Element comprobante = document.getDocumentElement();
    comprobante.setAttribute("NoCertificado", "30001000000500003416");
    comprobante.setAttribute("Certificado", "RklDVElDSU8=");
    comprobante.setAttribute("Sello", "RklDVElDSU8=");
    Element complemento = Cfdis.element(document, "Complemento", 0);
    if (complemento == null) {
      complemento = child(comprobante, "Complemento");
    }
    Element timbre = document.createElementNS(TFD_NS, "tfd:TimbreFiscalDigital");
    timbre.setAttribute("Version", "1.1");
    timbre.setAttribute("UUID", uuid);
    complemento.appendChild(timbre);
  }
}
