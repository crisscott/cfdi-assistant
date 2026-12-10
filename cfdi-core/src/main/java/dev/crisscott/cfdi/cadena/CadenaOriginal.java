package dev.crisscott.cfdi.cadena;

import dev.crisscott.cfdi.sat.SatResources;
import java.io.StringWriter;
import javax.xml.transform.dom.DOMSource;
import net.sf.saxon.s9api.SaxonApiException;
import net.sf.saxon.s9api.Serializer;
import net.sf.saxon.s9api.XmlProcessingError;
import net.sf.saxon.s9api.Xslt30Transformer;
import org.w3c.dom.Document;

/**
 * Builds the cadena original of a CFDI 4.0 with the SAT's own stylesheet ({@code
 * cadenaoriginal_4_0.xslt}, run by Saxon-HE). The result is what the emisor signs: {@code
 * ||4.0|Serie|Folio|...||}, with spaces normalized as the stylesheet does.
 *
 * <p>The stylesheet only reads attributes, so any well-formed document produces a cadena; a
 * failure means a broken installation, not a broken CFDI, and is thrown.
 *
 * <p>The SAT stylesheet includes several complements whose templates also match the document
 * node, so Saxon warns of an ambiguous rule ({@code XTDE0540}) on every run. The warning is about
 * the SAT's files, the result is the expected one, and printing it would only add noise to the
 * CLI and MCP output, so warnings are dropped. Errors still fail the transformation.
 *
 * <p>Thread-safe: the compiled stylesheet is shared and each call uses its own transformer.
 */
public final class CadenaOriginal {

  private CadenaOriginal() {}

  public static String of(Document document) {
    try {
      StringWriter out = new StringWriter();
      Serializer serializer = SatResources.processor().newSerializer(out);
      Xslt30Transformer transformer = SatResources.cadenaOriginal40().load30();
      transformer.setErrorReporter(CadenaOriginal::ignoreWarnings);
      transformer.transform(new DOMSource(document), serializer);
      return out.toString();
    } catch (SaxonApiException e) {
      throw new IllegalStateException("The SAT cadena original stylesheet failed", e);
    }
  }

  /** Errors reach the caller as a {@link SaxonApiException}; warnings are not reported. */
  private static void ignoreWarnings(XmlProcessingError error) {}
}
