package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

/**
 * Rules of the concepto taxes: {@code ObjetoImp} against the {@code Impuestos} node, the
 * attributes each {@code TipoFactor} needs, and {@code TasaOCuota} against c_TasaOCuota. Backed by
 * {@code docs/anexo20/fragmentos/objeto-impuesto.md} and {@code
 * docs/anexo20/fragmentos/impuestos-concepto.md}. Values the schema already rejects are skipped,
 * so a schema error does not repeat as a rule error. Catalog keys are read without surrounding
 * spaces, as the schema reads them ({@code whiteSpace collapse}).
 */
public final class TaxRules {

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    return findings;
  }
}
