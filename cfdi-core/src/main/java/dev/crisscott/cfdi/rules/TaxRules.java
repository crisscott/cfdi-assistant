package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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

  static final String ISR = "001";
  static final String IVA = "002";
  static final String IEPS = "003";
  private static final Set<String> IMPUESTOS = Set.of(ISR, IVA, IEPS);
  static final String EXENTO = "Exento";
  /** c_TipoFactor values that carry TasaOCuota and Importe. */
  private static final Set<String> TASA_O_CUOTA = Set.of("Tasa", "Cuota");
  private static final List<String> RATE_ATTRIBUTES = List.of("TasaOCuota", "Importe");

  /** c_ObjetoImp keys that require the Impuestos node (CFDI40171). */
  private static final String DESGLOSE = "02";
  /** c_ObjetoImp keys that do not admit the Impuestos node (CFDI40172). */
  private static final Set<String> WITHOUT_TAXES = Set.of("01", "03", "04", "05");
  /** c_ObjetoImp keys that admit only ISR withholdings (CFDI140226). */
  private static final Set<String> ONLY_ISR = Set.of("06", "08");
  /** c_ObjetoImp key that requires an IEPS traslado and admits no IVA (CFDI140227). */
  private static final String IEPS_WITHOUT_IVA = "07";

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    LocalDate fecha = date(comprobante.getAttribute("Fecha").strip());
    for (Element concepto : CfdiElements.path(comprobante, "Conceptos", "Concepto")) {
      objetoImp(concepto, findings);
      traslados(concepto).forEach(traslado -> tipoFactor(traslado, findings));
      retenciones(concepto).forEach(retencion -> exentoRetencion(retencion, findings));
      for (Element traslado : traslados(concepto)) {
        rate(traslado, true, fecha, FindingCode.IMP_015).ifPresent(findings::add);
      }
      for (Element retencion : retenciones(concepto)) {
        rate(retencion, false, fecha, FindingCode.IMP_016).ifPresent(findings::add);
      }
    }
    for (Element traslado : CfdiElements.path(comprobante, "Impuestos", "Traslados", "Traslado")) {
      rate(traslado, true, fecha, FindingCode.IMP_017).ifPresent(findings::add);
    }
    CfdiElements.path(comprobante, "Impuestos").stream()
        .findFirst()
        .ifPresent(impuestos -> comprobanteTaxes(comprobante, impuestos, findings));
    return findings;
  }

  /** IMP-018 to IMP-021: required totals and unique rows of the comprobante's Impuestos. */
  private static void comprobanteTaxes(
      Element comprobante, Element impuestos, List<Finding> findings) {
    List<Element> retenciones = CfdiElements.path(impuestos, "Retenciones", "Retencion");
    List<Element> traslados = CfdiElements.path(impuestos, "Traslados", "Traslado");
    String path = NodePaths.of(impuestos);

    // IMP-018 (CFDI40206, CFDI40209).
    if (!CfdiElements.path(impuestos, "Retenciones").isEmpty()
        && !impuestos.hasAttribute("TotalImpuestosRetenidos")) {
      findings.add(
          Finding.at(FindingCode.IMP_018, path).withValues("TotalImpuestosRetenidos", null));
    }
    // IMP-019 (CFDI40212): only when some concepto traslado has a rate.
    boolean conceptoWithRate =
        CfdiElements.path(comprobante, "Conceptos", "Concepto").stream()
            .flatMap(concepto -> traslados(concepto).stream())
            .map(traslado -> traslado.getAttribute("TipoFactor").strip())
            .anyMatch(TASA_O_CUOTA::contains);
    if (!CfdiElements.path(impuestos, "Traslados").isEmpty()
        && !impuestos.hasAttribute("TotalImpuestosTrasladados")
        && conceptoWithRate) {
      findings.add(
          Finding.at(FindingCode.IMP_019, path).withValues("TotalImpuestosTrasladados", null));
    }
    // IMP-020 (CFDI40208): one retención per Impuesto.
    var seenRetenciones = new HashSet<String>();
    for (Element retencion : retenciones) {
      String impuesto = retencion.getAttribute("Impuesto").strip();
      if (!seenRetenciones.add(impuesto)) {
        findings.add(
            Finding.at(FindingCode.IMP_020, NodePaths.attribute(retencion, "Impuesto"))
                .withValues(null, impuesto));
      }
    }
    // IMP-021 (CFDI40218): one traslado per Impuesto, TipoFactor and TasaOCuota.
    var seenTraslados = new HashSet<String>();
    for (Element traslado : traslados) {
      String impuesto = traslado.getAttribute("Impuesto").strip();
      String factor = traslado.getAttribute("TipoFactor").strip();
      Optional<BigDecimal> rate = AmountRules.schemaDecimal(traslado, "TasaOCuota");
      if (traslado.hasAttribute("TasaOCuota") && rate.isEmpty()) {
        continue; // The schema reports the TasaOCuota.
      }
      String tasa = rate.map(value -> value.stripTrailingZeros().toPlainString()).orElse("");
      if (!seenTraslados.add(impuesto + "|" + factor + "|" + tasa)) {
        String found =
            rate.isEmpty()
                ? String.join(", ", impuesto, factor)
                : String.join(", ", impuesto, factor, traslado.getAttribute("TasaOCuota").strip());
        findings.add(
            Finding.at(FindingCode.IMP_021, NodePaths.attribute(traslado, "Impuesto"))
                .withValues(null, found));
      }
    }
  }

  /**
   * IMP-015 to IMP-017: TasaOCuota must be a fixed value or within a range of c_TasaOCuota for its
   * Impuesto, TipoFactor and node (CFDI40179, CFDI40185, CFDI40219). Only rows in force on the
   * date of Fecha count, never the clock. A Fecha before every row for that Impuesto and
   * TipoFactor is skipped: the current catalog lacks the rows that were in force then.
   */
  private static Optional<Finding> rate(
      Element impuesto, boolean traslado, LocalDate fecha, FindingCode code) {
    return rate(impuesto, "Impuesto", "TipoFactor", "TasaOCuota", traslado, fecha, code);
  }

  /** {@link #rate(Element, boolean, LocalDate, FindingCode)} with other attribute names. */
  static Optional<Finding> rate(
      Element impuesto,
      String impuestoName,
      String factorName,
      String tasaName,
      boolean traslado,
      LocalDate fecha,
      FindingCode code) {
    String key = impuesto.getAttribute(impuestoName).strip();
    String factor = impuesto.getAttribute(factorName).strip();
    Optional<BigDecimal> value = AmountRules.schemaDecimal(impuesto, tasaName);
    if (fecha == null
        || !IMPUESTOS.contains(key)
        || !TASA_O_CUOTA.contains(factor)
        || value.isEmpty()) {
      return Optional.empty();
    }
    List<Catalogs.TasaOCuota> rows =
        Catalogs.TASAS_O_CUOTAS.stream()
            .filter(row -> row.impuesto().equals(key) && row.factor().equals(factor))
            .filter(row -> traslado ? row.traslado() : row.retencion())
            .toList();
    if (!rows.isEmpty() && rows.stream().allMatch(row -> row.from().isAfter(fecha))) {
      return Optional.empty();
    }
    List<Catalogs.TasaOCuota> inForce = rows.stream().filter(row -> row.inForceOn(fecha)).toList();
    if (inForce.stream().anyMatch(row -> row.contains(value.get()))) {
      return Optional.empty();
    }
    String allowed =
        inForce.isEmpty()
            ? "ninguno"
            : String.join(", ", inForce.stream().map(Catalogs.TasaOCuota::toString).toList());
    return Optional.of(
        Finding.at(code, NodePaths.attribute(impuesto, tasaName))
            .withValues(allowed, impuesto.getAttribute(tasaName).strip()));
  }

  /** The date of an xs:dateTime such as {@code 2026-11-30T10:00:00}, or null if unreadable. */
  static LocalDate date(String fecha) {
    try {
      return fecha.length() < 10 ? null : LocalDate.parse(fecha.substring(0, 10));
    } catch (DateTimeParseException e) {
      return null;
    }
  }

  /** IMP-007 to IMP-011: what the concepto's ObjetoImp allows in its Impuestos node. */
  private static void objetoImp(Element concepto, List<Finding> findings) {
    Optional<Element> impuestos = CfdiElements.path(concepto, "Impuestos").stream().findFirst();
    impuestos.ifPresent(node -> emptyImpuestos(node, findings));

    String objetoImp = concepto.getAttribute("ObjetoImp").strip();
    if (DESGLOSE.equals(objetoImp) && impuestos.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.IMP_007, NodePaths.attribute(concepto, "ObjetoImp"))
              .withValues("Impuestos", null));
    } else if (WITHOUT_TAXES.contains(objetoImp) && impuestos.isPresent()) {
      findings.add(
          Finding.at(FindingCode.IMP_008, NodePaths.of(impuestos.get()))
              .withValues(null, "Impuestos"));
    } else if (ONLY_ISR.contains(objetoImp)) {
      for (Element tax : taxes(concepto)) {
        String impuesto = tax.getAttribute("Impuesto").strip();
        if (IVA.equals(impuesto) || IEPS.equals(impuesto)) {
          findings.add(
              Finding.at(FindingCode.IMP_010, NodePaths.attribute(tax, "Impuesto"))
                  .withValues(ISR, impuesto));
        }
      }
    } else if (IEPS_WITHOUT_IVA.equals(objetoImp)) {
      for (Element tax : taxes(concepto)) {
        if (IVA.equals(tax.getAttribute("Impuesto").strip())) {
          findings.add(
              Finding.at(FindingCode.IMP_011, NodePaths.attribute(tax, "Impuesto"))
                  .withValues(IEPS, IVA));
        }
      }
      boolean ieps =
          traslados(concepto).stream()
              .anyMatch(traslado -> IEPS.equals(traslado.getAttribute("Impuesto").strip()));
      if (!ieps) {
        findings.add(
            Finding.at(FindingCode.IMP_011, NodePaths.attribute(concepto, "ObjetoImp"))
                .withValues("Traslado " + IEPS, null));
      }
    }
  }

  /** IMP-012 and IMP-013: the attributes each TipoFactor needs (CFDI40177, CFDI40178). */
  private static void tipoFactor(Element traslado, List<Finding> findings) {
    String tipoFactor = traslado.getAttribute("TipoFactor").strip();
    String path = NodePaths.attribute(traslado, "TipoFactor");
    if (EXENTO.equals(tipoFactor)) {
      List<String> present = RATE_ATTRIBUTES.stream().filter(traslado::hasAttribute).toList();
      if (!present.isEmpty()) {
        findings.add(
            Finding.at(FindingCode.IMP_012, path)
                .withValues(null, String.join(", ", present)));
      }
    } else if (TASA_O_CUOTA.contains(tipoFactor)) {
      List<String> missing =
          RATE_ATTRIBUTES.stream().filter(attribute -> !traslado.hasAttribute(attribute)).toList();
      if (!missing.isEmpty()) {
        findings.add(
            Finding.at(FindingCode.IMP_013, path).withValues(String.join(", ", missing), null));
      }
    }
  }

  /** IMP-014: a concepto's retención cannot be Exento (CFDI40184). */
  private static void exentoRetencion(Element retencion, List<Finding> findings) {
    if (EXENTO.equals(retencion.getAttribute("TipoFactor").strip())) {
      findings.add(
          Finding.at(FindingCode.IMP_014, NodePaths.attribute(retencion, "TipoFactor"))
              .withValues("Tasa, Cuota", EXENTO));
    }
  }

  /** IMP-009: a concepto's Impuestos node needs Traslados or Retenciones (CFDI40173). */
  private static void emptyImpuestos(Element impuestos, List<Finding> findings) {
    if (CfdiElements.path(impuestos, "Traslados").isEmpty()
        && CfdiElements.path(impuestos, "Retenciones").isEmpty()) {
      findings.add(
          Finding.at(FindingCode.IMP_009, NodePaths.of(impuestos))
              .withValues("Traslados, Retenciones", null));
    }
  }

  private static List<Element> traslados(Element concepto) {
    return CfdiElements.path(concepto, "Impuestos", "Traslados", "Traslado");
  }

  private static List<Element> retenciones(Element concepto) {
    return CfdiElements.path(concepto, "Impuestos", "Retenciones", "Retencion");
  }

  /**
   * The concepto's traslados and retenciones with an Impuesto of c_Impuesto; others are left to
   * the schema.
   */
  private static List<Element> taxes(Element concepto) {
    List<Element> taxes = new ArrayList<>(traslados(concepto));
    taxes.addAll(retenciones(concepto));
    taxes.removeIf(tax -> !IMPUESTOS.contains(tax.getAttribute("Impuesto").strip()));
    return taxes;
  }
}
