package dev.crisscott.cfdi.ai;

import java.util.Set;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

/**
 * The XML of the node a finding points at, and only that node: its start tag with attributes,
 * children left out. This is all the model sees of the CFDI besides the findings.
 */
final class XmlFragments {

  /** Long base64 values that explain nothing and would only cost tokens. */
  private static final Set<String> LEFT_OUT = Set.of("Sello", "Certificado");

  static final int MAX_VALUE_LENGTH = 200;

  private XmlFragments() {}

  /** The fragment for a finding path such as {@code /cfdi:Comprobante/cfdi:Receptor/@UsoCFDI}. */
  static String of(Document document, String path) {
    if (document == null || path == null || !path.startsWith("/")) {
      return null;
    }
    Element element = resolve(document, path);
    return element == null ? null : startTag(element);
  }

  static Element resolve(Document document, String path) {
    Element current = null;
    for (String step : path.substring(1).split("/")) {
      if (step.startsWith("@")) {
        break;
      }
      String name = step;
      int position = 1;
      int bracket = step.indexOf('[');
      if (bracket > 0 && step.endsWith("]")) {
        name = step.substring(0, bracket);
        try {
          position = Integer.parseInt(step.substring(bracket + 1, step.length() - 1));
        } catch (NumberFormatException e) {
          return null;
        }
      }
      Element next = current == null ? root(document, name) : child(current, name, position);
      if (next == null) {
        return current;
      }
      current = next;
    }
    return current;
  }

  private static Element root(Document document, String name) {
    Element root = document.getDocumentElement();
    return root != null && root.getTagName().equals(name) ? root : null;
  }

  private static Element child(Element parent, String name, int position) {
    int seen = 0;
    for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
      if (node instanceof Element element && element.getTagName().equals(name) && ++seen == position) {
        return element;
      }
    }
    return null;
  }

  private static String startTag(Element element) {
    StringBuilder tag = new StringBuilder("<").append(element.getTagName());
    NamedNodeMap attributes = element.getAttributes();
    for (int i = 0; i < attributes.getLength(); i++) {
      Attr attribute = (Attr) attributes.item(i);
      String name = attribute.getName();
      if (name.startsWith("xmlns") || name.startsWith("xsi:") || LEFT_OUT.contains(name)) {
        continue;
      }
      String value = attribute.getValue();
      if (value.length() > MAX_VALUE_LENGTH) {
        value = value.substring(0, MAX_VALUE_LENGTH) + "…";
      }
      tag.append(' ').append(name).append("=\"").append(escape(value)).append('"');
    }
    boolean hasChildren = false;
    for (Node node = element.getFirstChild(); node != null; node = node.getNextSibling()) {
      if (node instanceof Element) {
        hasChildren = true;
        break;
      }
    }
    return tag.append(hasChildren ? ">…</" + element.getTagName() + ">" : "/>").toString();
  }

  private static String escape(String value) {
    return value.replace("&", "&amp;").replace("<", "&lt;").replace("\"", "&quot;");
  }
}
