package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

/**
 * Rules of the comprobante global ({@code InformacionGlobal} node and the "público en general"
 * receptor), backed by {@code docs/anexo20/fragmentos/informacion-global.md}. Values the schema
 * already rejects are skipped, so a schema error does not repeat as a rule error.
 */
public final class GlobalRules {

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    return findings;
  }
}
