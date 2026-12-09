package dev.crisscott.cfdi.fixtures;

import dev.crisscott.cfdi.cadena.CadenaOriginal;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/** Small DOM helpers to build, serialize and sign CFDI fixtures. Test code only. */
final class CfdiXml {

  static final String CFDI_NS = "http://www.sat.gob.mx/cfd/4";
  static final String XSI_NS = XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI;
  static final String SCHEMA_LOCATION =
      "http://www.sat.gob.mx/cfd/4 http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd";

  private CfdiXml() {}

  static Document newDocument() {
    try {
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      factory.setNamespaceAware(true);
      return factory.newDocumentBuilder().newDocument();
    } catch (ParserConfigurationException e) {
      throw new IllegalStateException(e);
    }
  }

  /** Appends {@code cfdi:<name>} to {@code parent} with the given attribute pairs, in order. */
  static Element child(Element parent, String name, String... attributes) {
    Element element = element(parent.getOwnerDocument(), name, attributes);
    parent.appendChild(element);
    return element;
  }

  static Element element(Document document, String name, String... attributes) {
    if (attributes.length % 2 != 0) {
      throw new IllegalArgumentException("Attributes must come in name/value pairs");
    }
    Element element = document.createElementNS(CFDI_NS, "cfdi:" + name);
    for (int i = 0; i < attributes.length; i += 2) {
      element.setAttribute(attributes[i], attributes[i + 1]);
    }
    return element;
  }

  /** UTF-8 XML with a declaration and two-space indentation. */
  static String toXml(Document document) {
    try {
      Transformer transformer = TransformerFactory.newInstance().newTransformer();
      transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
      transformer.setOutputProperty(OutputKeys.INDENT, "yes");
      transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
      document.setXmlStandalone(true);
      StringWriter out = new StringWriter();
      transformer.transform(new DOMSource(document), new StreamResult(out));
      return out.toString().replace("\r\n", "\n");
    } catch (TransformerException e) {
      throw new IllegalStateException(e);
    }
  }

  /** The cadena original of {@code xml}, from the production code. */
  static String cadenaOriginal(String xml) {
    try {
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      factory.setNamespaceAware(true);
      Document document =
          factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
      return CadenaOriginal.of(document);
    } catch (ParserConfigurationException | SAXException | IOException e) {
      throw new IllegalStateException(e);
    }
  }

  /**
   * Fills {@code NoCertificado}, {@code Certificado} and {@code Sello} of the comprobante, signing
   * its cadena original with {@code csd}, and returns the signed XML.
   */
  static String sign(Document document, TestCsd csd) {
    return sign(document, csd, csd.noCertificado());
  }

  /** Like {@link #sign(Document, TestCsd)} but with a chosen {@code NoCertificado}. */
  static String sign(Document document, TestCsd csd, String noCertificado) {
    Element comprobante = document.getDocumentElement();
    comprobante.setAttribute("NoCertificado", noCertificado);
    comprobante.setAttribute("Certificado", csd.certificadoBase64());
    comprobante.removeAttribute("Sello");
    String sello = csd.sign(cadenaOriginal(toXml(document)));
    comprobante.setAttribute("Sello", sello);
    return toXml(document);
  }
}
