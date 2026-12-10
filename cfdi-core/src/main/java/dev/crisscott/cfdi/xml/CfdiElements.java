package dev.crisscott.cfdi.xml;

import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** Navigation over the {@code cfdi:} elements of a CFDI 4.0 document. */
public final class CfdiElements {

  private CfdiElements() {}

  /**
   * Elements reached from {@code parent} by a chain of {@code cfdi:} child names, in document
   * order. {@code path(comprobante, "Conceptos", "Concepto")} returns every concepto.
   */
  public static List<Element> path(Element parent, String... names) {
    List<Element> current = List.of(parent);
    for (String name : names) {
      List<Element> next = new ArrayList<>();
      for (Element element : current) {
        next.addAll(children(element, SchemaValidator.CFDI_NS, name));
      }
      current = next;
    }
    return current;
  }

  /** Direct children of {@code parent} with the given namespace and local name. */
  public static List<Element> children(Element parent, String namespace, String localName) {
    List<Element> result = new ArrayList<>();
    for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
      if (child instanceof Element element
          && namespace.equals(element.getNamespaceURI())
          && localName.equals(element.getLocalName())) {
        result.add(element);
      }
    }
    return result;
  }

  /** Every element child of {@code parent}, whatever its namespace. */
  public static List<Element> elementChildren(Element parent) {
    List<Element> result = new ArrayList<>();
    for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
      if (child instanceof Element element) {
        result.add(element);
      }
    }
    return result;
  }
}
