package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import dev.crisscott.cfdi.xml.SchemaValidator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/**
 * Rules of the comprobante that carries the payroll complement (Nómina 1.2): the complement against
 * {@code TipoDeComprobante} and what the standard fixes for a comprobante de nómina ({@code
 * NOM-001} to {@code NOM-011}), backed by {@code docs/anexo20/fragmentos/nomina-comprobante.md}.
 * What other rules already report for a comprobante N (FormaPago) is not repeated.
 */
public final class NominaRules {

  private static final String NOMINA = "N";
  /** The length of an RFC of a natural person (persona física). */
  private static final int RFC_FISICA = 13;
  private static final int RFC_MORAL = 12;

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    String tipo = comprobante.getAttribute("TipoDeComprobante").strip();
    List<Element> nominas = nominas(comprobante);
    if (!NOMINA.equals(tipo)) {
      for (Element element : nominas) {
        findings.add(
            Finding.at(FindingCode.NOM_001, NodePaths.of(element)).withValues(NOMINA, tipo));
      }
      return findings;
    }
    if (nominas.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.NOM_002, NodePaths.of(comprobante))
              .withValues("nomina12:Nomina", null));
    }
    fixed(comprobante, "Moneda", "MXN", FindingCode.NOM_003, findings);
    fixed(comprobante, "Exportacion", "01", FindingCode.NOM_003, findings);
    for (Element informacion : CfdiElements.path(comprobante, "InformacionGlobal")) {
      findings.add(
          Finding.at(FindingCode.NOM_004, NodePaths.of(informacion))
              .withValues(null, "InformacionGlobal"));
    }
    for (Element emisor : CfdiElements.path(comprobante, "Emisor")) {
      absent(emisor, "FacAtrAdquirente", findings);
      curp(emisor, nominas, findings);
    }
    for (Element receptor : CfdiElements.path(comprobante, "Receptor")) {
      String rfc = receptor.getAttribute("Rfc").strip();
      if (!rfc.isEmpty() && rfc.length() != RFC_FISICA) {
        findings.add(
            Finding.at(FindingCode.NOM_005, NodePaths.attribute(receptor, "Rfc"))
                .withValues(null, rfc));
      }
      fixed(receptor, "RegimenFiscalReceptor", "605", FindingCode.NOM_003, findings);
      fixed(receptor, "UsoCFDI", "CN01", FindingCode.NOM_003, findings);
    }
    conceptos(comprobante, nominas, findings);
    return findings;
  }

  /** The {@code nomina12:Nomina} nodes of the comprobante's {@code cfdi:Complemento}. */
  static List<Element> nominas(Element comprobante) {
    List<Element> nominas = new ArrayList<>();
    for (Element complemento : CfdiElements.path(comprobante, "Complemento")) {
      nominas.addAll(CfdiElements.children(complemento, SchemaValidator.NOMINA12_NS, "Nomina"));
    }
    return nominas;
  }

  /** The {@code nomina12:<localName>} children of {@code parent}. */
  static List<Element> children(Element parent, String localName) {
    return CfdiElements.children(parent, SchemaValidator.NOMINA12_NS, localName);
  }

  /**
   * NOM-011: an employer that is a company (RFC of 12) carries no Curp in nomina12:Emisor, and a
   * natural person (RFC of 13) must carry it (in every Nomina).
   */
  private static void curp(Element emisor, List<Element> nominas, List<Finding> findings) {
    int length = emisor.getAttribute("Rfc").strip().length();
    for (Element nomina : nominas) {
      Optional<Element> nominaEmisor = children(nomina, "Emisor").stream().findFirst();
      boolean hasCurp = nominaEmisor.map(e -> e.hasAttribute("Curp")).orElse(false);
      if (length == RFC_MORAL && hasCurp) {
        findings.add(
            Finding.at(FindingCode.NOM_011, NodePaths.attribute(nominaEmisor.get(), "Curp"))
                .withValues(null, nominaEmisor.get().getAttribute("Curp")));
      } else if (length == RFC_FISICA && !hasCurp) {
        Element at = nominaEmisor.orElse(nomina);
        findings.add(Finding.at(FindingCode.NOM_011, NodePaths.of(at)).withValues("Curp", null));
      }
    }
  }

  /** NOM-006 to NOM-010: one concepto with fixed values, no children and the payroll totals. */
  private static void conceptos(
      Element comprobante, List<Element> nominas, List<Finding> findings) {
    for (Element conceptos : CfdiElements.path(comprobante, "Conceptos")) {
      List<Element> all = CfdiElements.path(conceptos, "Concepto");
      if (all.size() != 1) {
        findings.add(
            Finding.at(FindingCode.NOM_006, NodePaths.of(conceptos))
                .withValues("1", String.valueOf(all.size())));
      }
      // With more than one concepto (NOM-006) none of them can be compared with the totals.
      List<Element> totals = all.size() == 1 ? nominas : List.of();
      for (Element concepto : all) {
        concepto(concepto, totals, findings);
      }
    }
  }

  private static void concepto(Element concepto, List<Element> nominas, List<Finding> findings) {
    fixed(concepto, "ClaveProdServ", "84111505", FindingCode.NOM_007, findings);
    AmountRules.schemaDecimal(concepto, "Cantidad")
        .filter(cantidad -> cantidad.compareTo(BigDecimal.ONE) != 0)
        .ifPresent(
            cantidad ->
                findings.add(
                    Finding.at(FindingCode.NOM_007, NodePaths.attribute(concepto, "Cantidad"))
                        .withValues("1", concepto.getAttribute("Cantidad"))));
    fixed(concepto, "ClaveUnidad", "ACT", FindingCode.NOM_007, findings);
    fixed(concepto, "Descripcion", "Pago de nómina", FindingCode.NOM_007, findings);
    fixed(concepto, "ObjetoImp", "01", FindingCode.NOM_007, findings);
    absent(concepto, "NoIdentificacion", findings);
    absent(concepto, "Unidad", findings);
    for (Element child : CfdiElements.elementChildren(concepto)) {
      findings.add(
          Finding.at(FindingCode.NOM_008, NodePaths.of(child))
              .withValues(null, child.getTagName()));
    }
    if (nominas.isEmpty()) {
      return;
    }
    Optional<BigDecimal> pagado = sum(nominas, "TotalPercepciones", "TotalOtrosPagos");
    Optional<BigDecimal> deducciones = sum(nominas, "TotalDeducciones");
    pagado.ifPresent(
        total -> {
          equal(concepto, "ValorUnitario", total, FindingCode.NOM_009, findings);
          equal(concepto, "Importe", total, FindingCode.NOM_009, findings);
        });
    deducciones.ifPresent(total -> descuento(concepto, total, findings));
  }

  /** NOM-010: the concepto's Descuento is TotalDeducciones (absent when there are none). */
  private static void descuento(Element concepto, BigDecimal total, List<Finding> findings) {
    if (!concepto.hasAttribute("Descuento")) {
      if (total.signum() != 0) {
        findings.add(
            Finding.at(FindingCode.NOM_010, NodePaths.of(concepto))
                .withValues(total.toPlainString(), null));
      }
      return;
    }
    equal(concepto, "Descuento", total, FindingCode.NOM_010, findings);
  }

  private static void equal(
      Element element,
      String attribute,
      BigDecimal expected,
      FindingCode code,
      List<Finding> findings) {
    AmountRules.schemaDecimal(element, attribute)
        .filter(value -> value.compareTo(expected) != 0)
        .ifPresent(
            value ->
                findings.add(
                    Finding.at(code, NodePaths.attribute(element, attribute))
                        .withValues(expected.toPlainString(), element.getAttribute(attribute))));
  }

  /**
   * The sum of the given attributes over every Nomina (a missing one counts as zero); empty if any
   * holds a value the schema rejects.
   */
  private static Optional<BigDecimal> sum(List<Element> nominas, String... attributes) {
    BigDecimal total = BigDecimal.ZERO;
    for (Element nomina : nominas) {
      for (String attribute : attributes) {
        if (!nomina.hasAttribute(attribute)) {
          continue;
        }
        Optional<BigDecimal> value = AmountRules.schemaDecimal(nomina, attribute);
        if (value.isEmpty()) {
          return Optional.empty();
        }
        total = total.add(value.get());
      }
    }
    return Optional.of(total);
  }

  private static void fixed(
      Element element,
      String attribute,
      String expected,
      FindingCode code,
      List<Finding> findings) {
    if (element.hasAttribute(attribute)
        && !expected.equals(element.getAttribute(attribute).strip())) {
      findings.add(
          Finding.at(code, NodePaths.attribute(element, attribute))
              .withValues(expected, element.getAttribute(attribute)));
    }
  }

  /** NOM-004: an attribute that a comprobante de nómina does not carry. */
  private static void absent(Element element, String attribute, List<Finding> findings) {
    if (element.hasAttribute(attribute)) {
      findings.add(
          Finding.at(FindingCode.NOM_004, NodePaths.attribute(element, attribute))
              .withValues(null, element.getAttribute(attribute)));
    }
  }
}
