package dev.crisscott.cfdi.fixtures;

import static dev.crisscott.cfdi.fixtures.CfdiXml.child;

import java.util.function.Consumer;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/** Fixtures that each provoke one finding code. Built from {@link Cfdis} and signed unless noted. */
final class BrokenCfdis {

  private static final String LEYENDAS_NS = "http://www.sat.gob.mx/leyendasFiscales";
  private static final String CCE20_NS = "http://www.sat.gob.mx/ComercioExterior20";

  private BrokenCfdis() {}

  /** XML-001: the signed ingreso cut in the middle of a tag. */
  static String truncated() {
    String xml = signedIngreso();
    return xml.substring(0, xml.indexOf("<cfdi:Conceptos>") + 10);
  }

  /**
   * XML-003: a DOCTYPE with an external entity used inside the Addenda (classic XXE). The entity
   * points to a reserved {@code .invalid} host, so nothing could be fetched even by a careless
   * parser.
   */
  static String externalEntity() {
    String xml = signedIngreso();
    return xml.replaceFirst(
            "\\?>\n",
            "?>\n<!DOCTYPE cfdi:Comprobante [\n"
                + "  <!ENTITY xxe SYSTEM \"http://xxe.invalid/secret\">\n"
                + "]>\n")
        .replace(
            "</cfdi:Comprobante>",
            "  <cfdi:Addenda><dato>&xxe;</dato></cfdi:Addenda>\n</cfdi:Comprobante>");
  }

  /** XSD-001: {@code Total} is not a number. */
  static String totalNotNumeric() {
    Document document = Cfdis.ingreso();
    document.getDocumentElement().setAttribute("Total", "mil seiscientos");
    return CfdiXml.sign(document, TestCsd.EKU9003173C9);
  }

  /** XSD-001: the required {@code cfdi:Receptor} node is missing. */
  static String withoutReceptor() {
    Document document = Cfdis.ingreso();
    Element receptor =
        (Element) document.getElementsByTagNameNS(CfdiXml.CFDI_NS, "Receptor").item(0);
    receptor.getParentNode().removeChild(receptor);
    return CfdiXml.sign(document, TestCsd.EKU9003173C9);
  }

  /** XSD-002: an ingreso with the Leyendas Fiscales complement, which v0.1 does not validate. */
  static String withLeyendasFiscales() {
    Document document = Cfdis.ingreso();
    Element complemento = child(document.getDocumentElement(), "Complemento");
    Element leyendas = document.createElementNS(LEYENDAS_NS, "leyendasFisc:LeyendasFiscales");
    leyendas.setAttribute("version", "1.0");
    Element leyenda = document.createElementNS(LEYENDAS_NS, "leyendasFisc:Leyenda");
    leyenda.setAttribute("textoLeyenda", "Leyenda de prueba (dato ficticio)");
    leyendas.appendChild(leyenda);
    complemento.appendChild(leyendas);
    return CfdiXml.sign(document, TestCsd.EKU9003173C9);
  }

  /** SELLO-001: a signed ingreso whose {@code Certificado} is base64 but not a certificate. */
  static String invalidCertificate() {
    Document document = Cfdis.ingreso();
    CfdiXml.sign(document, TestCsd.EKU9003173C9);
    document.getDocumentElement().setAttribute("Certificado", "QUJDREVGR0g=");
    return CfdiXml.toXml(document);
  }

  /**
   * SELLO-002: signed with the right key but declaring another {@code NoCertificado}. The seal
   * covers that wrong number, so only SELLO-002 appears.
   */
  static String wrongNoCertificado() {
    return CfdiXml.sign(Cfdis.ingreso(), TestCsd.EKU9003173C9, "30001000000500003417");
  }

  /** SELLO-003: one character of a valid {@code Sello} changed (acceptance criterion 4). */
  static String alteredSello() {
    Document document = Cfdis.ingreso();
    CfdiXml.sign(document, TestCsd.EKU9003173C9);
    Element comprobante = document.getDocumentElement();
    char[] sello = comprobante.getAttribute("Sello").toCharArray();
    int middle = sello.length / 2;
    sello[middle] = sello[middle] == 'A' ? 'B' : 'A';
    comprobante.setAttribute("Sello", new String(sello));
    return CfdiXml.toXml(document);
  }

  /** SELLO-003: the {@code Folio} edited after signing, as if someone tampered with the invoice. */
  static String folioChangedAfterSigning() {
    Document document = Cfdis.ingreso();
    CfdiXml.sign(document, TestCsd.EKU9003173C9);
    document.getDocumentElement().setAttribute("Folio", "1002");
    return CfdiXml.toXml(document);
  }

  /** SELLO-004: dated after the test certificate expired (2027-05-18). */
  static String outsideCertificateValidity() {
    Document document = Cfdis.ingreso();
    document.getDocumentElement().setAttribute("Fecha", "2027-06-01T10:00:00");
    return CfdiXml.sign(document, TestCsd.EKU9003173C9);
  }

  /**
   * Changes attributes of a fresh document and signs it, so only the rule under test breaks.
   * {@code changes} are triples: element, attribute, value; a null value removes the attribute.
   * The element is a cfdi local name (its first occurrence) or {@code Comprobante/<name>} for the
   * comprobante-level node, which is the last occurrence because the conceptos come first.
   */
  static String withChanges(Document document, String... changes) {
    for (int i = 0; i < changes.length; i += 3) {
      String name = changes[i];
      Element element;
      if (name.startsWith("Comprobante/")) {
        var all = document.getElementsByTagNameNS(CfdiXml.CFDI_NS, name.substring(12));
        element = (Element) all.item(all.getLength() - 1);
      } else {
        element = Cfdis.element(document, name, 0);
      }
      if (changes[i + 2] == null) {
        element.removeAttribute(changes[i + 1]);
      } else {
        element.setAttribute(changes[i + 1], changes[i + 2]);
      }
    }
    return CfdiXml.sign(document, TestCsd.EKU9003173C9);
  }

  /**
   * Changes {@code pago20:} attributes and signs: triples of element, attribute and value, where
   * the element is a pago20 local name (its first occurrence) and a null value removes the
   * attribute.
   */
  static String withPagoChanges(Document document, String... changes) {
    for (int i = 0; i < changes.length; i += 3) {
      Element element = Cfdis.pagoElement(document, changes[i], 0);
      if (changes[i + 2] == null) {
        element.removeAttribute(changes[i + 1]);
      } else {
        element.setAttribute(changes[i + 1], changes[i + 2]);
      }
    }
    return CfdiXml.sign(document, TestCsd.EKU9003173C9);
  }

  /**
   * Changes {@code nomina12:} attributes and signs: triples of element, attribute and value, where
   * the element is a nomina12 local name (its first occurrence) and a null value removes the
   * attribute.
   */
  static String withNominaChanges(Document document, String... changes) {
    for (int i = 0; i < changes.length; i += 3) {
      Element element = Cfdis.nominaElement(document, changes[i], 0);
      if (changes[i + 2] == null) {
        element.removeAttribute(changes[i + 1]);
      } else {
        element.setAttribute(changes[i + 1], changes[i + 2]);
      }
    }
    return CfdiXml.sign(document, TestCsd.EKU9003173C9);
  }

  /** Applies {@code edit} to {@link Cfdis#nomina()} and signs the result. */
  static String withNominaEdit(Consumer<Document> edit) {
    Document document = Cfdis.nomina();
    edit.accept(document);
    return CfdiXml.sign(document, TestCsd.EKU9003173C9);
  }

  /** Removes the first {@code nomina12:<name>} of each name, unsigned. */
  static Document withoutNomina(Document document, String... names) {
    for (String name : names) {
      Element element = Cfdis.nominaElement(document, name, 0);
      element.getParentNode().removeChild(element);
    }
    return document;
  }

  /** Adds a {@code nomina12:<name>} child to the first {@code nomina12:<parent>}, unsigned. */
  static Document withNominaChild(
      Document document, String parent, String name, String... attributes) {
    Cfdis.nominaChild(Cfdis.nominaElement(document, parent, 0), name, attributes);
    return document;
  }

  /** Moves the payroll complement of {@link Cfdis#nomina()} into {@code document}, unsigned. */
  static Document withNomina(Document document) {
    Element nomina = Cfdis.nominaElement(Cfdis.nomina(), "Nomina", 0);
    Element complemento = child(document.getDocumentElement(), "Complemento");
    complemento.appendChild(document.importNode(nomina, true));
    return document;
  }

  /** Applies {@code edit} to {@link Cfdis#pago()} and signs the result. */
  static String withPagoEdit(Consumer<Document> edit) {
    Document document = Cfdis.pago();
    edit.accept(document);
    return CfdiXml.sign(document, TestCsd.EKU9003173C9);
  }

  /** The first {@code pago20:<name>} of the document. */
  static Element pago(Document document, String name) {
    return Cfdis.pagoElement(document, name, 0);
  }

  /** Removes the first {@code pago20:<name>} of the document. */
  static void removePago(Document document, String name) {
    Element element = pago(document, name);
    element.getParentNode().removeChild(element);
  }

  /** A new {@code pago20:<name>} as the first child of {@code parent}. */
  static Element firstPagoChild(Element parent, String name, String... attributes) {
    Element element = Cfdis.pagoChild(parent, name, attributes);
    parent.insertBefore(element, parent.getFirstChild());
    return element;
  }

  /** Moves the payments complement of {@link Cfdis#pago()} into {@code document}, unsigned. */
  static Document withPagos(Document document) {
    Element pagos = Cfdis.pagoElement(Cfdis.pago(), "Pagos", 0);
    Element complemento = child(document.getDocumentElement(), "Complemento");
    complemento.appendChild(document.importNode(pagos, true));
    return document;
  }

  /** Adds an empty Impuestos node to the comprobante, after Conceptos, unsigned. */
  static Document withImpuestos(Document document) {
    child(document.getDocumentElement(), "Impuestos");
    return document;
  }

  /** Appends a {@code cfdi:<name>} to the first {@code cfdi:<parent>}, unsigned. */
  static Document withChild(Document document, String parent, String name, String... attributes) {
    child(Cfdis.element(document, parent, 0), name, attributes);
    return document;
  }

  /**
   * Adds a minimal comercio exterior 2.0 complement, unsigned. Its content is not validated
   * (XSD-002); the rules only look at whether it exists.
   */
  static Document withComercioExterior(Document document) {
    Element complemento = child(document.getDocumentElement(), "Complemento");
    Element cce = document.createElementNS(CCE20_NS, "cce20:ComercioExterior");
    cce.setAttribute("Version", "2.0");
    complemento.appendChild(cce);
    return document;
  }

  /** Copies the last {@code cfdi:<name>} right after itself, unsigned. */
  static Document duplicate(Document document, String name) {
    var all = document.getElementsByTagNameNS(CfdiXml.CFDI_NS, name);
    Element last = (Element) all.item(all.getLength() - 1);
    last.getParentNode().insertBefore(last.cloneNode(true), last.getNextSibling());
    return document;
  }

  /**
   * Removes the first {@code cfdi:<name>} of each name. The result is unsigned, so it can be
   * changed further.
   */
  static Document without(Document document, String... names) {
    for (String name : names) {
      Element element = Cfdis.element(document, name, 0);
      element.getParentNode().removeChild(element);
    }
    return document;
  }

  private static String signedIngreso() {
    return CfdiXml.sign(Cfdis.ingreso(), TestCsd.EKU9003173C9);
  }
}
