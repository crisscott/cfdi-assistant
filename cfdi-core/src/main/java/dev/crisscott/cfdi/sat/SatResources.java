package dev.crisscott.cfdi.sat;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Optional;
import javax.xml.XMLConstants;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import net.sf.saxon.s9api.Processor;
import net.sf.saxon.s9api.SaxonApiException;
import net.sf.saxon.s9api.XsltCompiler;
import net.sf.saxon.s9api.XsltExecutable;
import org.w3c.dom.ls.LSInput;
import org.w3c.dom.ls.LSResourceResolver;
import org.xml.sax.SAXException;

/**
 * Official SAT schemas and stylesheets for CFDI 4.0, served from local copies bundled in this jar.
 *
 * <p>Every {@code http(s)://www.sat.gob.mx/sitio_internet/cfd/...} reference is mapped to the
 * classpath. Any other reference fails with {@link SatResourceException}, so loading never touches
 * the network. Compiled artifacts are cached; both are thread-safe.
 */
public final class SatResources {

  /** Root folder of the bundled files; its layout mirrors the SAT URLs. */
  static final String CLASSPATH_ROOT = "/dev/crisscott/cfdi/sat/";

  static final String CFDI40_XSD = "http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd";
  /** Complement schemas compiled together with the CFDI 4.0 schema, so their content is checked. */
  static final String PAGOS20_XSD = "http://www.sat.gob.mx/sitio_internet/cfd/Pagos/Pagos20.xsd";
  static final String NOMINA12_XSD = "http://www.sat.gob.mx/sitio_internet/cfd/nomina/nomina12.xsd";
  static final String CCE20_XSD =
      "http://www.sat.gob.mx/sitio_internet/cfd/ComercioExterior20/ComercioExterior20.xsd";
  static final String CCP31_XSD =
      "http://www.sat.gob.mx/sitio_internet/cfd/CartaPorte/CartaPorte31.xsd";
  static final String CADENA_ORIGINAL_40_XSLT =
      "http://www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt";

  private static final String[] SAT_PREFIXES = {
    "http://www.sat.gob.mx/", "https://www.sat.gob.mx/",
  };

  private static final Processor PROCESSOR = new Processor(false);

  private SatResources() {}

  /**
   * The CFDI 4.0 schema ({@code cfdv40.xsd} with its catalog and data-type imports) together with
   * the schemas of the complements whose content is validated ({@code Pagos20.xsd}, {@code
   * nomina12.xsd}, {@code ComercioExterior20.xsd} and {@code CartaPorte31.xsd}).
   */
  public static Schema cfdi40Schema() {
    return SchemaHolder.SCHEMA;
  }

  /** The SAT stylesheet that produces the cadena original of a CFDI 4.0, with every include. */
  public static XsltExecutable cadenaOriginal40() {
    return XsltHolder.EXECUTABLE;
  }

  /** The Saxon processor that compiled {@link #cadenaOriginal40()}; use it to run transformations. */
  public static Processor processor() {
    return PROCESSOR;
  }

  /**
   * Maps a SAT URL to its bundled copy.
   *
   * @throws SatResourceException if the URL is not a SAT URL or no copy is bundled for it
   */
  public static URL locate(String uri) {
    return find(uri)
        .orElseThrow(
            () -> new SatResourceException("No bundled copy for " + uri + "; refusing network access"));
  }

  static Optional<URL> find(String uri) {
    if (uri == null) {
      return Optional.empty();
    }
    for (String prefix : SAT_PREFIXES) {
      if (uri.startsWith(prefix)) {
        String path = uri.substring(prefix.length());
        if (path.contains("..")) {
          return Optional.empty();
        }
        return Optional.ofNullable(SatResources.class.getResource(CLASSPATH_ROOT + path));
      }
    }
    return Optional.empty();
  }

  private static StreamSource source(String uri) {
    URL url = locate(uri);
    try {
      return new StreamSource(url.openStream(), uri);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read bundled copy of " + uri, e);
    }
  }

  private static final class SchemaHolder {
    static final Schema SCHEMA = load();

    private static Schema load() {
      SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
      try {
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        factory.setResourceResolver(new OfflineSchemaResolver());
        return factory.newSchema(
            new Source[] {
              source(CFDI40_XSD),
              source(PAGOS20_XSD),
              source(NOMINA12_XSD),
              source(CCE20_XSD),
              source(CCP31_XSD)
            });
      } catch (SAXException e) {
        throw new SatResourceException("Cannot load " + CFDI40_XSD, e);
      }
    }
  }

  private static final class XsltHolder {
    static final XsltExecutable EXECUTABLE = compile();

    private static XsltExecutable compile() {
      XsltCompiler compiler = PROCESSOR.newXsltCompiler();
      compiler.setResourceResolver(
          request -> {
            String uri = request.uri;
            if (uri == null) {
              throw new SatResourceException("Unresolvable reference from " + request.baseUri);
            }
            return source(uri);
          });
      try {
        return compiler.compile(source(CADENA_ORIGINAL_40_XSLT));
      } catch (SaxonApiException e) {
        throw new SatResourceException("Cannot compile " + CADENA_ORIGINAL_40_XSLT, e);
      }
    }
  }

  /** Resolves schema imports against the bundled copies; anything else fails. */
  private static final class OfflineSchemaResolver implements LSResourceResolver {
    @Override
    public LSInput resolveResource(
        String type, String namespaceUri, String publicId, String systemId, String baseUri) {
      String absolute = absolute(systemId, baseUri);
      URL url = locate(absolute);
      try {
        return new StreamInput(publicId, absolute, baseUri, url.openStream());
      } catch (IOException e) {
        throw new UncheckedIOException("Cannot read bundled copy of " + absolute, e);
      }
    }

    private static String absolute(String systemId, String baseUri) {
      if (systemId == null) {
        throw new SatResourceException("Schema import without location (base " + baseUri + ")");
      }
      try {
        return baseUri == null
            ? systemId
            : new java.net.URI(baseUri).resolve(systemId).toString();
      } catch (URISyntaxException | IllegalArgumentException e) {
        throw new SatResourceException("Invalid schema location " + systemId, e);
      }
    }
  }

  private record StreamInput(String publicId, String systemId, String baseUri, InputStream stream)
      implements LSInput {
    @Override
    public java.io.Reader getCharacterStream() {
      return null;
    }

    @Override
    public void setCharacterStream(java.io.Reader characterStream) {
      throw new UnsupportedOperationException();
    }

    @Override
    public InputStream getByteStream() {
      return stream;
    }

    @Override
    public void setByteStream(InputStream byteStream) {
      throw new UnsupportedOperationException();
    }

    @Override
    public String getStringData() {
      return null;
    }

    @Override
    public void setStringData(String stringData) {
      throw new UnsupportedOperationException();
    }

    @Override
    public String getSystemId() {
      return systemId;
    }

    @Override
    public void setSystemId(String systemId) {
      throw new UnsupportedOperationException();
    }

    @Override
    public String getPublicId() {
      return publicId;
    }

    @Override
    public void setPublicId(String publicId) {
      throw new UnsupportedOperationException();
    }

    @Override
    public String getBaseURI() {
      return baseUri;
    }

    @Override
    public void setBaseURI(String baseUri) {
      throw new UnsupportedOperationException();
    }

    @Override
    public String getEncoding() {
      return null;
    }

    @Override
    public void setEncoding(String encoding) {
      throw new UnsupportedOperationException();
    }

    @Override
    public boolean getCertifiedText() {
      return false;
    }

    @Override
    public void setCertifiedText(boolean certifiedText) {
      throw new UnsupportedOperationException();
    }
  }
}
