package dev.crisscott.cfdi.xml;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/**
 * Reads untrusted XML into a DOM without DTDs, external entities, XInclude or network access, and
 * with a size limit. Problems come back as findings ({@code XML-001} to {@code XML-003}), never as
 * exceptions.
 *
 * <p>Instances are not thread-safe: use one per thread.
 */
public final class SecureXmlReader {

  private static final String DOCTYPE = "<!DOCTYPE";

  private final ReadOptions options;
  private final DocumentBuilderFactory factory;

  public SecureXmlReader(ReadOptions options) {
    this.options = options;
    this.factory = newFactory();
  }

  public SecureXmlReader() {
    this(ReadOptions.DEFAULTS);
  }

  public ReadResult read(byte[] xml) {
    if (xml.length > options.maxBytes()) {
      return new ReadResult.Rejected(
          Finding.of(FindingCode.XML_002)
              .withValues(humanSize(options.maxBytes()), humanSize(xml.length)));
    }
    try {
      DocumentBuilder builder = factory.newDocumentBuilder();
      builder.setErrorHandler(STRICT);
      builder.setEntityResolver(
          (publicId, systemId) -> {
            throw new SAXException("External entity refused: " + systemId);
          });
      return new ReadResult.Parsed(builder.parse(new ByteArrayInputStream(xml)));
    } catch (SAXException e) {
      return new ReadResult.Rejected(classify(xml, e));
    } catch (IOException e) {
      // Only reachable through an entity, which the factory and the resolver refuse.
      throw new UncheckedIOException(e);
    } catch (ParserConfigurationException e) {
      throw new IllegalStateException(e);
    }
  }

  /**
   * A DOCTYPE is refused by the parser itself; this tells that refusal apart from any other syntax
   * error so the user gets the right explanation.
   */
  private static Finding classify(byte[] xml, SAXException e) {
    String text = new String(xml, StandardCharsets.UTF_8);
    FindingCode code = text.contains(DOCTYPE) ? FindingCode.XML_003 : FindingCode.XML_001;
    String detail =
        e instanceof SAXParseException parse && parse.getLineNumber() > 0
            ? "line " + parse.getLineNumber() + ", column " + parse.getColumnNumber() + ": "
                + parse.getMessage()
            : e.getMessage();
    return Finding.of(code).withDetail(detail);
  }

  private static DocumentBuilderFactory newFactory() {
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setNamespaceAware(true);
    factory.setXIncludeAware(false);
    factory.setExpandEntityReferences(false);
    try {
      factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
      factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
      factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
      factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
      factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
    } catch (ParserConfigurationException e) {
      throw new IllegalStateException("XML parser lacks a required security feature", e);
    }
    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
    return factory;
  }

  static String humanSize(long bytes) {
    if (bytes >= 1024 * 1024) {
      return String.format(java.util.Locale.ROOT, "%.1f MB", bytes / (1024.0 * 1024.0));
    }
    if (bytes >= 1024) {
      return String.format(java.util.Locale.ROOT, "%.1f KB", bytes / 1024.0);
    }
    return bytes + " B";
  }

  /** Fails on the first warning or error instead of printing to stderr. */
  private static final ErrorHandler STRICT =
      new ErrorHandler() {
        @Override
        public void warning(SAXParseException exception) throws SAXException {
          throw exception;
        }

        @Override
        public void error(SAXParseException exception) throws SAXException {
          throw exception;
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
          throw exception;
        }
      };
}
