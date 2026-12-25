package dev.crisscott.cfdi.month;

import dev.crisscott.cfdi.month.MonthReview.Reason;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.report.Severity;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SchemaValidator;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Turns the XML of a CFDI into a {@link MonthDocument}, or tells why it cannot be used. It checks
 * the schema, so amounts and dates can be trusted, but not the sello nor the business rules.
 */
final class MonthDocumentReader {

  private static final String TFD_NS = "http://www.sat.gob.mx/TimbreFiscalDigital";

  private static final Pattern UUID =
      Pattern.compile("[0-9A-F]{8}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{12}");

  private final SecureXmlReader xmlReader = new SecureXmlReader();
  private final SchemaValidator schema = new SchemaValidator();

  sealed interface Outcome {}

  record Usable(MonthDocument document) implements Outcome {}

  record Unusable(Reason reason) implements Outcome {}

  static boolean isUuid(String value) {
    return UUID.matcher(value).matches();
  }

  Outcome read(byte[] xml) {
    ReadResult read = xmlReader.read(xml);
    if (read instanceof ReadResult.Rejected rejected) {
      return new Unusable(
          rejected.finding().code() == FindingCode.XML_002 ? Reason.TOO_LARGE : Reason.NOT_XML);
    }
    Document document = ((ReadResult.Parsed) read).document();
    Element comprobante = document.getDocumentElement();
    if (!SchemaValidator.CFDI_NS.equals(comprobante.getNamespaceURI())
        || !"Comprobante".equals(comprobante.getLocalName())) {
      return new Unusable(Reason.NOT_CFDI_40);
    }
    if (schema.validate(document).stream().anyMatch(f -> f.severity() == Severity.ERROR)) {
      return new Unusable(Reason.BAD_SCHEMA);
    }
    String uuid =
        complements(comprobante, TFD_NS, "TimbreFiscalDigital").stream()
            .findFirst()
            .map(timbre -> upper(timbre, "UUID"))
            .orElse("");
    if (!isUuid(uuid)) {
      return new Unusable(Reason.NO_STAMP);
    }
    try {
      return new Usable(document(uuid, comprobante));
    } catch (DateTimeException | NumberFormatException e) {
      return new Unusable(Reason.BAD_SCHEMA);
    }
  }

  private static MonthDocument document(String uuid, Element comprobante) {
    return new MonthDocument(
        uuid,
        value(comprobante, "TipoDeComprobante"),
        LocalDateTime.parse(value(comprobante, "Fecha")),
        value(comprobante, "Moneda"),
        amount(comprobante, "Total"),
        comprobante.hasAttribute("MetodoPago") ? value(comprobante, "MetodoPago") : null,
        party(comprobante, "Emisor"),
        party(comprobante, "Receptor"),
        relations(comprobante),
        payments(comprobante));
  }

  private static MonthDocument.Party party(Element comprobante, String name) {
    Element party = CfdiElements.path(comprobante, name).getFirst(); // required by the schema
    return new MonthDocument.Party(upper(party, "Rfc"), value(party, "Nombre"));
  }

  private static List<MonthDocument.Relation> relations(Element comprobante) {
    List<MonthDocument.Relation> relations = new ArrayList<>();
    for (Element group : CfdiElements.path(comprobante, "CfdiRelacionados")) {
      for (Element related : CfdiElements.path(group, "CfdiRelacionado")) {
        relations.add(
            new MonthDocument.Relation(value(group, "TipoRelacion"), upper(related, "UUID")));
      }
    }
    return relations;
  }

  private static List<MonthDocument.Payment> payments(Element comprobante) {
    String namespace = SchemaValidator.PAGOS20_NS;
    List<MonthDocument.Payment> payments = new ArrayList<>();
    for (Element pagos : complements(comprobante, namespace, "Pagos")) {
      for (Element pago : CfdiElements.children(pagos, namespace, "Pago")) {
        LocalDateTime date = LocalDateTime.parse(value(pago, "FechaPago"));
        for (Element docto : CfdiElements.children(pago, namespace, "DoctoRelacionado")) {
          payments.add(
              new MonthDocument.Payment(
                  date,
                  upper(docto, "IdDocumento"),
                  value(docto, "MonedaDR"),
                  Integer.parseInt(value(docto, "NumParcialidad")),
                  amount(docto, "ImpSaldoAnt"),
                  amount(docto, "ImpPagado"),
                  amount(docto, "ImpSaldoInsoluto")));
        }
      }
    }
    return payments;
  }

  private static List<Element> complements(Element comprobante, String namespace, String name) {
    return CfdiElements.path(comprobante, "Complemento").stream()
        .flatMap(c -> CfdiElements.children(c, namespace, name).stream())
        .toList();
  }

  /** The attribute without surrounding spaces, which the schema types collapse. */
  private static String value(Element element, String attribute) {
    return element.getAttribute(attribute).strip();
  }

  private static String upper(Element element, String attribute) {
    return value(element, attribute).toUpperCase(Locale.ROOT);
  }

  private static BigDecimal amount(Element element, String attribute) {
    return new BigDecimal(value(element, attribute));
  }
}
