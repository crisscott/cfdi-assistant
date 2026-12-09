package dev.crisscott.cfdi.cadena;

import dev.crisscott.cfdi.sat.SatResources;
import java.io.StringWriter;
import javax.xml.transform.dom.DOMSource;
import net.sf.saxon.s9api.SaxonApiException;
import net.sf.saxon.s9api.Serializer;
import org.w3c.dom.Document;

/**
 * Builds the cadena original of a CFDI 4.0 with the SAT's own stylesheet ({@code
 * cadenaoriginal_4_0.xslt}, run by Saxon-HE). The result is what the emisor signs: {@code
 * ||4.0|Serie|Folio|...||}, with spaces normalized as the stylesheet does.
 *
 * <p>The stylesheet only reads attributes, so any well-formed document produces a cadena; a
 * failure means a broken installation, not a broken CFDI, and is thrown.
 *
 * <p>Thread-safe: the compiled stylesheet is shared and each call uses its own transformer.
 */
public final class CadenaOriginal {

  private CadenaOriginal() {}

  public static String of(Document document) {
    try {
      StringWriter out = new StringWriter();
      Serializer serializer = SatResources.processor().newSerializer(out);
      SatResources.cadenaOriginal40().load30().transform(new DOMSource(document), serializer);
      return out.toString();
    } catch (SaxonApiException e) {
      throw new IllegalStateException("The SAT cadena original stylesheet failed", e);
    }
  }
}
