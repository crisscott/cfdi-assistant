package dev.crisscott.cfdi.xml;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.sat.SatResources;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.Validator;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;
import org.xml.sax.SAXParseException;

/**
 * Validates a parsed CFDI against the official CFDI 4.0 schema ({@code XSD-001}), the content of
 * the complements that have a bundled schema ({@code XSD-003}), and reports the other complements,
 * which this version does not validate ({@code XSD-002}).
 *
 * <p>{@code cfdi:Complemento}, {@code cfdi:ComplementoConcepto} and {@code cfdi:Addenda} accept any
 * element through a strict wildcard, so the validator would demand a schema for every complement.
 * Errors inside the content of those three nodes are left out, except inside a complement of
 * {@link #VALIDATED_COMPLEMENTS}; the others are reported as warnings instead, and addenda (outside
 * the SAT's scope) are ignored.
 */
public final class SchemaValidator {

  public static final String CFDI_NS = "http://www.sat.gob.mx/cfd/4";
  public static final String PAGOS20_NS = "http://www.sat.gob.mx/Pagos20";
  public static final String NOMINA12_NS = "http://www.sat.gob.mx/nomina12";
  public static final String CCE20_NS = "http://www.sat.gob.mx/ComercioExterior20";
  public static final String CCP31_NS = "http://www.sat.gob.mx/CartaPorte31";

  /** Namespaces of complements validated against their own schema (see {@code SatResources}). */
  static final Set<String> VALIDATED_COMPLEMENTS =
      Set.of(PAGOS20_NS, NOMINA12_NS, CCE20_NS, CCP31_NS);

  /** Stops collecting after this many schema errors: the rest are almost always consequences. */
  static final int MAX_SCHEMA_FINDINGS = 50;

  private static final Set<String> WILDCARD_WRAPPERS =
      Set.of("Complemento", "ComplementoConcepto", "Addenda");
  /** In document order of appearance in the report: comprobante complements, then per concepto. */
  private static final List<String> COMPLEMENT_WRAPPERS =
      List.of("Complemento", "ComplementoConcepto");

  private static final String CURRENT_ELEMENT =
      "http://apache.org/xml/properties/dom/current-element-node";
  private static final String LOCALE = "http://apache.org/xml/properties/locale";
  private static final Pattern ATTRIBUTE = Pattern.compile("attribute '([^']+)'");

  public List<Finding> validate(Document document) {
    List<Finding> findings = new ArrayList<>();
    Validator validator = SatResources.cfdi40Schema().newValidator();
    setProperty(validator, LOCALE, Locale.ENGLISH);
    validator.setErrorHandler(new Collector(validator, findings));
    try {
      validator.validate(new DOMSource(document));
    } catch (SAXException e) {
      // Thrown only by the collector to stop at MAX_SCHEMA_FINDINGS.
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    findings.addAll(complements(document));
    return findings;
  }

  /** One {@code XSD-002} warning per element inside a complement wrapper. */
  static List<Finding> complements(Document document) {
    List<Finding> findings = new ArrayList<>();
    for (String wrapper : COMPLEMENT_WRAPPERS) {
      var wrappers = document.getElementsByTagNameNS(CFDI_NS, wrapper);
      for (int i = 0; i < wrappers.getLength(); i++) {
        for (Node child = wrappers.item(i).getFirstChild(); child != null; child = child.getNextSibling()) {
          if (child instanceof Element complement && !validated(complement)) {
            findings.add(
                Finding.at(FindingCode.XSD_002, NodePaths.of(complement))
                    .withValues(null, complement.getTagName()));
          }
        }
      }
    }
    return findings;
  }

  private static boolean validated(Element complement) {
    String namespace = complement.getNamespaceURI();
    return namespace != null && VALIDATED_COMPLEMENTS.contains(namespace);
  }

  /** {@code true} if {@code node} is inside the content of a wildcard wrapper (not the wrapper). */
  static boolean insideWildcard(Node node) {
    for (Node parent = node == null ? null : node.getParentNode();
        parent instanceof Element element;
        parent = parent.getParentNode()) {
      if (CFDI_NS.equals(element.getNamespaceURI())
          && WILDCARD_WRAPPERS.contains(element.getLocalName())) {
        return true;
      }
    }
    return false;
  }

  /**
   * The validated complement that contains {@code node} (or is it), if the nearest one before a
   * wildcard wrapper belongs to {@link #VALIDATED_COMPLEMENTS}.
   */
  static Element validatedComplement(Node node) {
    for (Node current = node;
        current instanceof Element element;
        current = current.getParentNode()) {
      if (CFDI_NS.equals(element.getNamespaceURI())
          && WILDCARD_WRAPPERS.contains(element.getLocalName())) {
        return null;
      }
      if (validated(element)
          && element.getParentNode() instanceof Element parent
          && CFDI_NS.equals(parent.getNamespaceURI())
          && WILDCARD_WRAPPERS.contains(parent.getLocalName())) {
        return element;
      }
    }
    return null;
  }

  private static void setProperty(Validator validator, String name, Object value) {
    try {
      validator.setProperty(name, value);
    } catch (SAXNotRecognizedException | SAXNotSupportedException e) {
      // Optional: without it, messages follow the JVM locale and paths stay at element level.
    }
  }

  private static final class Collector implements ErrorHandler {
    private final Validator validator;
    private final List<Finding> findings;

    Collector(Validator validator, List<Finding> findings) {
      this.validator = validator;
      this.findings = findings;
    }

    @Override
    public void warning(SAXParseException exception) {
      // Schema warnings do not affect validity.
    }

    @Override
    public void error(SAXParseException exception) throws SAXException {
      add(exception);
    }

    @Override
    public void fatalError(SAXParseException exception) throws SAXException {
      add(exception);
    }

    private void add(SAXParseException exception) throws SAXException {
      Node current = currentElement();
      String message = exception.getMessage();
      Element complement = validatedComplement(current);
      if (complement != null) {
        findings.add(
            Finding.at(FindingCode.XSD_003, path(current, message))
                .withValues(null, complement.getTagName())
                .withDetail(message));
      } else if (insideWildcard(current)) {
        return;
      } else {
        findings.add(Finding.at(FindingCode.XSD_001, path(current, message)).withDetail(message));
      }
      if (findings.size() >= MAX_SCHEMA_FINDINGS) {
        throw new SAXException("Too many schema errors");
      }
    }

    private Node currentElement() {
      try {
        return (Node) validator.getProperty(CURRENT_ELEMENT);
      } catch (SAXNotRecognizedException | SAXNotSupportedException e) {
        return null;
      }
    }

    /** Element path, plus {@code /@name} when the message names one of its attributes. */
    private static String path(Node current, String message) {
      if (!(current instanceof Element element)) {
        return null;
      }
      Matcher matcher = message == null ? null : ATTRIBUTE.matcher(message);
      if (matcher != null && matcher.find() && element.hasAttribute(matcher.group(1))) {
        return NodePaths.attribute(element, matcher.group(1));
      }
      return NodePaths.of(element);
    }
  }
}
