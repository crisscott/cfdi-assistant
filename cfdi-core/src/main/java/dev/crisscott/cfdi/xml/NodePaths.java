package dev.crisscott.cfdi.xml;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** Readable XPath-like locations for elements, used as the {@code ruta} of a finding. */
public final class NodePaths {

  private NodePaths() {}

  /**
   * The path of {@code element} with the prefixes used in the document, for example {@code
   * /cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[2]}. A position is added only when the element
   * has siblings with the same name.
   */
  public static String of(Element element) {
    Deque<String> steps = new ArrayDeque<>();
    for (Node node = element; node instanceof Element current; node = node.getParentNode()) {
      steps.push(step(current));
    }
    return "/" + String.join("/", steps);
  }

  /** The path of an attribute of {@code element}, for example {@code .../cfdi:Comprobante/@Total}. */
  public static String attribute(Element element, String attribute) {
    return of(element) + "/@" + attribute;
  }

  private static String step(Element element) {
    String name = element.getTagName();
    int position = 0;
    int count = 0;
    Node parent = element.getParentNode();
    if (parent != null) {
      for (Node sibling = parent.getFirstChild(); sibling != null; sibling = sibling.getNextSibling()) {
        if (sibling instanceof Element other && sameName(other, element)) {
          count++;
          if (other == element) {
            position = count;
          }
        }
      }
    }
    return count > 1 ? name + "[" + position + "]" : name;
  }

  private static boolean sameName(Element a, Element b) {
    return Objects.equals(a.getNamespaceURI(), b.getNamespaceURI())
        && Objects.equals(a.getLocalName(), b.getLocalName());
  }
}
