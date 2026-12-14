package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/**
 * Arithmetic rules of the Anexo 20 (CFDI 4.0, DOF 2022-01-13): conceptos, discounts, taxes and
 * totals must add up. Each rule has its own finding code.
 *
 * <p>Sums are rounded to the decimals of the currency at the end, never before, as the SAT asks.
 * An amount that cannot be read as a number is skipped here: the schema validation reports it.
 */
public final class AmountRules {

  static final String IMPLOCAL_NS = "http://www.sat.gob.mx/implocal";

  /** 10^-12: the Anexo 20 subtracts it so the upper limit of a concepto stays exclusive. */
  private static final BigDecimal EPSILON = new BigDecimal("1E-12");
  private static final BigDecimal TWO = BigDecimal.valueOf(2);

  /** {@code fractionDigits} of Base, TasaOCuota and Importe in the schema. */
  private static final int MAX_DECIMALS = 6;

  /** Traslado and pago: no sale, so their SubTotal is not the sum of the conceptos. */
  private static final Set<String> WITHOUT_SALE = Set.of("T", "P");

  /** Ingreso, egreso and nómina: the ValorUnitario of each concepto is above zero (CFDI40166). */
  private static final Set<String> WITH_PRICE = Set.of("I", "E", "N");

  /** Lexical form of a non-negative {@code xs:decimal}: no exponent and no minus sign. */
  private static final Pattern XSD_DECIMAL = Pattern.compile("\\+?(\\d+(\\.\\d*)?|\\.\\d+)");

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    OptionalInt currencyDecimals = Currencies.decimals(comprobante.getAttribute("Moneda"));
    List<Element> conceptos = conceptos(comprobante);

    findings.addAll(decimals(comprobante, currencyDecimals));
    for (Element concepto : conceptos) {
      importe(concepto, FindingCode.TOTAL_002).ifPresent(findings::add);
      for (Element parte : CfdiElements.path(concepto, "Parte")) {
        importe(parte, FindingCode.TOTAL_011).ifPresent(findings::add);
      }
    }
    conceptos.forEach(concepto -> findings.addAll(conceptoTaxes(concepto)));

    Optional<BigDecimal> subTotal = amount(comprobante, "SubTotal");
    // CFDI40108: only I, E and N; the SubTotal of T and P is zero (TIPO-003).
    if (!WITHOUT_SALE.contains(comprobante.getAttribute("TipoDeComprobante").strip())) {
      sum(conceptos, "Importe")
          .flatMap(
              sum -> mismatch(comprobante, "SubTotal", sum, currencyDecimals, FindingCode.TOTAL_001))
          .ifPresent(findings::add);
    }

    BigDecimal conceptDiscounts = sum(conceptos, "Descuento").orElse(BigDecimal.ZERO);
    if (comprobante.hasAttribute("Descuento") || conceptDiscounts.signum() != 0) {
      mismatch(comprobante, "Descuento", conceptDiscounts, currencyDecimals, FindingCode.TOTAL_003)
          .ifPresent(findings::add);
    }

    Taxes taxes = taxes(comprobante, conceptos, currencyDecimals, findings);

    if (subTotal.isPresent()) {
      BigDecimal expected =
          subTotal.get()
              .subtract(amount(comprobante, "Descuento").orElse(BigDecimal.ZERO))
              .add(taxes.transferred())
              .subtract(taxes.withheld())
              .add(localTaxes(comprobante));
      mismatch(comprobante, "Total", expected, currencyDecimals, FindingCode.TOTAL_004)
          .ifPresent(findings::add);
    }
    discounts(comprobante, conceptos, findings);
    prices(comprobante, conceptos, findings);
    return findings;
  }

  /**
   * TOTAL-006 to TOTAL-008: the Descuento of the comprobante at most its SubTotal, and the
   * Descuento of each concepto at most its Importe, with at most the decimals written in it.
   */
  private static void discounts(
      Element comprobante, List<Element> conceptos, List<Finding> findings) {
    atMost(comprobante, "Descuento", "SubTotal", FindingCode.TOTAL_006, findings);
    for (Element concepto : conceptos) {
      Optional<BigDecimal> descuento = schemaDecimal(concepto, "Descuento");
      Optional<BigDecimal> importe = schemaDecimal(concepto, "Importe");
      if (descuento.isPresent()
          && importe.isPresent()
          && descuento.get().scale() > importe.get().scale()) {
        findings.add(
            Finding.at(FindingCode.TOTAL_007, NodePaths.attribute(concepto, "Descuento"))
                .withValues(
                    String.valueOf(Math.max(importe.get().scale(), 0)),
                    concepto.getAttribute("Descuento")));
      }
      atMost(concepto, "Descuento", "Importe", FindingCode.TOTAL_008, findings);
    }
  }

  /**
   * TOTAL-009 and TOTAL-010: ValorUnitario above zero in the conceptos of I, E and N, and in every
   * Parte.
   */
  private static void prices(
      Element comprobante, List<Element> conceptos, List<Finding> findings) {
    boolean sale = WITH_PRICE.contains(comprobante.getAttribute("TipoDeComprobante").strip());
    for (Element concepto : conceptos) {
      if (sale) {
        zero(concepto, FindingCode.TOTAL_009, findings);
      }
      for (Element parte : CfdiElements.path(concepto, "Parte")) {
        zero(parte, FindingCode.TOTAL_010, findings);
      }
    }
  }

  private static void atMost(
      Element element, String attribute, String limit, FindingCode code, List<Finding> findings) {
    Optional<BigDecimal> value = schemaDecimal(element, attribute);
    Optional<BigDecimal> max = schemaDecimal(element, limit);
    if (value.isPresent() && max.isPresent() && value.get().compareTo(max.get()) > 0) {
      findings.add(
          Finding.at(code, NodePaths.attribute(element, attribute))
              .withValues(element.getAttribute(limit).strip(), element.getAttribute(attribute)));
    }
  }

  private static void zero(Element element, FindingCode code, List<Finding> findings) {
    if (schemaDecimal(element, "ValorUnitario").filter(v -> v.signum() == 0).isPresent()) {
      findings.add(
          Finding.at(code, NodePaths.attribute(element, "ValorUnitario"))
              .withValues(null, element.getAttribute("ValorUnitario")));
    }
  }

  /**
   * TOTAL-005: SubTotal, Descuento, Total, the tax totals and the comprobante's traslados (Base,
   * Importe) and retenciones (Importe) within the currency decimals.
   */
  private static List<Finding> decimals(Element comprobante, OptionalInt currencyDecimals) {
    if (currencyDecimals.isEmpty()) {
      return List.of();
    }
    List<Finding> findings = new ArrayList<>();
    int allowed = currencyDecimals.getAsInt();
    List<Element> owners = new ArrayList<>(List.of(comprobante));
    impuestos(comprobante).ifPresent(owners::add);
    for (Element owner : owners) {
      for (String name :
          List.of("SubTotal", "Descuento", "Total", "TotalImpuestosTrasladados", "TotalImpuestosRetenidos")) {
        Optional<BigDecimal> value = amount(owner, name);
        if (value.isPresent() && value.get().scale() > allowed) {
          findings.add(
              Finding.at(FindingCode.TOTAL_005, NodePaths.attribute(owner, name))
                  .withValues(String.valueOf(allowed), owner.getAttribute(name)));
        }
      }
    }
    impuestos(comprobante).ifPresent(node -> {
      List<Element> taxes = new ArrayList<>(CfdiElements.path(node, "Traslados", "Traslado"));
      taxes.addAll(CfdiElements.path(node, "Retenciones", "Retencion"));
      for (Element tax : taxes) {
        for (String name : List.of("Base", "Importe")) {
          Optional<BigDecimal> value = amount(tax, name);
          if (value.isPresent() && value.get().scale() > allowed) {
            findings.add(
                Finding.at(FindingCode.TOTAL_005, NodePaths.attribute(tax, name))
                    .withValues(String.valueOf(allowed), tax.getAttribute(name)));
          }
        }
      }
    });
    return findings;
  }

  /**
   * TOTAL-002 (concepto) and TOTAL-011 (parte) with the Anexo 20 limits for Importe = Cantidad ×
   * ValorUnitario.
   */
  private static Optional<Finding> importe(Element element, FindingCode code) {
    Optional<BigDecimal> cantidad = amount(element, "Cantidad");
    Optional<BigDecimal> valorUnitario = amount(element, "ValorUnitario");
    Optional<BigDecimal> importe = amount(element, "Importe");
    if (cantidad.isEmpty() || valorUnitario.isEmpty() || importe.isEmpty()) {
      return Optional.empty();
    }
    BigDecimal c = cantidad.get();
    BigDecimal v = valorUnitario.get();
    BigDecimal halfC = halfUnit(c);
    BigDecimal halfV = halfUnit(v);
    int scale = Math.max(importe.get().scale(), 0);
    Range range =
        new Range(
            c.subtract(halfC).multiply(v.subtract(halfV)).setScale(scale, RoundingMode.DOWN),
            c.add(halfC).subtract(EPSILON)
                .multiply(v.add(halfV).subtract(EPSILON))
                .setScale(scale, RoundingMode.CEILING));
    if (range.contains(importe.get())) {
      return Optional.empty();
    }
    return Optional.of(
        Finding.at(code, NodePaths.attribute(element, "Importe"))
            .withValues(range.toString(), element.getAttribute("Importe")));
  }

  /** IMP-005 and IMP-006: each Traslado and Retencion of the concepto within the Anexo 20 limits. */
  private static List<Finding> conceptoTaxes(Element concepto) {
    List<Finding> findings = new ArrayList<>();
    for (Element traslado : CfdiElements.path(concepto, "Impuestos", "Traslados", "Traslado")) {
      taxImporte(traslado, FindingCode.IMP_005).ifPresent(findings::add);
    }
    for (Element retencion : CfdiElements.path(concepto, "Impuestos", "Retenciones", "Retencion")) {
      taxImporte(retencion, FindingCode.IMP_006).ifPresent(findings::add);
    }
    return findings;
  }

  private static Optional<Finding> taxImporte(Element impuesto, FindingCode code) {
    return taxRange(impuesto)
        .filter(range -> !range.contains(amount(impuesto, "Importe").orElseThrow()))
        .map(range ->
            Finding.at(code, NodePaths.attribute(impuesto, "Importe"))
                .withValues(range.toString(), impuesto.getAttribute("Importe")));
  }

  /** An allowed range with inclusive limits, shown as {@code lower – upper}. */
  record Range(BigDecimal lower, BigDecimal upper) {
    boolean contains(BigDecimal value) {
      return value.compareTo(lower) >= 0 && value.compareTo(upper) <= 0;
    }

    @Override
    public String toString() {
      return lower.toPlainString() + " – " + upper.toPlainString();
    }
  }

  /**
   * The Anexo 20 limits for the Importe of a Traslado or Retencion of a concepto:
   * {@code (Base ± 10^-d/2) × TasaOCuota}, with 10^-12 subtracted from the upper base, the lower
   * limit truncated and the upper one rounded up to the decimals of Importe. Empty when the tax
   * has no computable Importe (TipoFactor other than Tasa or Cuota) or a value the schema rejects.
   */
  private static Optional<Range> taxRange(Element impuesto) {
    return taxRange(impuesto, "TipoFactor", "Base", "TasaOCuota", "Importe");
  }

  /** {@link #taxRange(Element)} with the attribute names of another node (TrasladoDR, …). */
  static Optional<Range> taxRange(
      Element impuesto, String factorName, String baseName, String tasaName, String importeName) {
    String tipoFactor = impuesto.getAttribute(factorName).strip();
    if (!tipoFactor.equals("Tasa") && !tipoFactor.equals("Cuota")) {
      return Optional.empty();
    }
    Optional<BigDecimal> base = schemaDecimal(impuesto, baseName);
    Optional<BigDecimal> tasaOCuota = schemaDecimal(impuesto, tasaName);
    Optional<BigDecimal> importe = schemaDecimal(impuesto, importeName);
    if (base.isEmpty() || tasaOCuota.isEmpty() || importe.isEmpty() || base.get().signum() == 0) {
      return Optional.empty();
    }
    BigDecimal b = base.get();
    BigDecimal half = halfUnit(b);
    int scale = Math.max(importe.get().scale(), 0);
    BigDecimal lower = b.subtract(half).multiply(tasaOCuota.get()).setScale(scale, RoundingMode.DOWN);
    BigDecimal upper =
        b.add(half).subtract(EPSILON).multiply(tasaOCuota.get()).setScale(scale, RoundingMode.CEILING);
    return Optional.of(new Range(lower, upper));
  }

  /**
   * Like {@link #amount}, but empty for what the schema rejects in these attributes: exponents,
   * negatives and more than 6 significant decimals ({@code fractionDigits} ignores trailing zeros).
   * With at most 6 decimals, a positive Base is also at least the schema's 0.000001.
   */
  static Optional<BigDecimal> schemaDecimal(Element element, String attribute) {
    if (!XSD_DECIMAL.matcher(element.getAttribute(attribute).strip()).matches()) {
      return Optional.empty();
    }
    return amount(element, attribute)
        .filter(value -> value.stripTrailingZeros().scale() <= MAX_DECIMALS);
  }

  /** 10^-decimals / 2 for the decimals written in {@code value}. */
  private static BigDecimal halfUnit(BigDecimal value) {
    return BigDecimal.ONE.movePointLeft(Math.max(value.scale(), 0)).divide(TWO);
  }

  private record Taxes(BigDecimal transferred, BigDecimal withheld) {}

  /** IMP-001 to IMP-004; returns the tax totals used for the Total check. */
  private static Taxes taxes(
      Element comprobante, List<Element> conceptos, OptionalInt currencyDecimals, List<Finding> findings) {
    Optional<Element> impuestos = impuestos(comprobante);
    if (impuestos.isEmpty()) {
      return new Taxes(BigDecimal.ZERO, BigDecimal.ZERO);
    }
    Element node = impuestos.get();

    // Traslados grouped by Impuesto, TipoFactor and TasaOCuota.
    Map<String, BigDecimal[]> conceptTraslados = new LinkedHashMap<>();
    for (Element concepto : conceptos) {
      for (Element traslado : CfdiElements.path(concepto, "Impuestos", "Traslados", "Traslado")) {
        BigDecimal[] totals = conceptTraslados.computeIfAbsent(trasladoKey(traslado), k -> zeros());
        totals[0] = totals[0].add(amount(traslado, "Base").orElse(BigDecimal.ZERO));
        totals[1] = totals[1].add(amount(traslado, "Importe").orElse(BigDecimal.ZERO));
      }
    }
    BigDecimal transferred = BigDecimal.ZERO;
    for (Element traslado : CfdiElements.path(node, "Traslados", "Traslado")) {
      BigDecimal[] expected = conceptTraslados.getOrDefault(trasladoKey(traslado), zeros());
      mismatch(traslado, "Base", expected[0], currencyDecimals, FindingCode.IMP_001).ifPresent(findings::add);
      if (traslado.hasAttribute("Importe")) {
        mismatch(traslado, "Importe", expected[1], currencyDecimals, FindingCode.IMP_001)
            .ifPresent(findings::add);
      }
      transferred = transferred.add(amount(traslado, "Importe").orElse(BigDecimal.ZERO));
    }

    // Retenciones grouped by Impuesto.
    Map<String, BigDecimal> conceptRetenciones = new LinkedHashMap<>();
    for (Element concepto : conceptos) {
      for (Element retencion : CfdiElements.path(concepto, "Impuestos", "Retenciones", "Retencion")) {
        conceptRetenciones.merge(
            retencion.getAttribute("Impuesto"),
            amount(retencion, "Importe").orElse(BigDecimal.ZERO),
            BigDecimal::add);
      }
    }
    BigDecimal withheld = BigDecimal.ZERO;
    for (Element retencion : CfdiElements.path(node, "Retenciones", "Retencion")) {
      BigDecimal expected = conceptRetenciones.getOrDefault(retencion.getAttribute("Impuesto"), BigDecimal.ZERO);
      mismatch(retencion, "Importe", expected, currencyDecimals, FindingCode.IMP_002).ifPresent(findings::add);
      withheld = withheld.add(amount(retencion, "Importe").orElse(BigDecimal.ZERO));
    }

    if (node.hasAttribute("TotalImpuestosTrasladados")) {
      mismatch(node, "TotalImpuestosTrasladados", transferred, currencyDecimals, FindingCode.IMP_003)
          .ifPresent(findings::add);
    }
    if (node.hasAttribute("TotalImpuestosRetenidos")) {
      mismatch(node, "TotalImpuestosRetenidos", withheld, currencyDecimals, FindingCode.IMP_004)
          .ifPresent(findings::add);
    }
    return new Taxes(
        amount(node, "TotalImpuestosTrasladados").orElse(transferred),
        amount(node, "TotalImpuestosRetenidos").orElse(withheld));
  }

  /** Local taxes from the Impuestos Locales complement, which the Total includes. */
  private static BigDecimal localTaxes(Element comprobante) {
    BigDecimal total = BigDecimal.ZERO;
    var locales = comprobante.getElementsByTagNameNS(IMPLOCAL_NS, "ImpuestosLocales");
    for (int i = 0; i < locales.getLength(); i++) {
      Element local = (Element) locales.item(i);
      total = total.add(amount(local, "TotaldeTraslados").orElse(BigDecimal.ZERO));
      total = total.subtract(amount(local, "TotaldeRetenciones").orElse(BigDecimal.ZERO));
    }
    return total;
  }

  /**
   * A finding if {@code element/@attribute} differs from {@code expected} rounded half-up to the
   * currency decimals (or, for an unknown currency, to the decimals of the attribute).
   */
  private static Optional<Finding> mismatch(
      Element element, String attribute, BigDecimal expected, OptionalInt currencyDecimals, FindingCode code) {
    Optional<BigDecimal> actual = amount(element, attribute);
    if (actual.isEmpty()) {
      return Optional.empty();
    }
    int scale = currencyDecimals.orElse(Math.max(actual.get().scale(), 0));
    BigDecimal rounded = expected.setScale(scale, RoundingMode.HALF_UP);
    if (actual.get().compareTo(rounded) == 0) {
      return Optional.empty();
    }
    return Optional.of(
        Finding.at(code, NodePaths.attribute(element, attribute))
            .withValues(rounded.toPlainString(), element.getAttribute(attribute)));
  }

  private static Optional<BigDecimal> sum(List<Element> elements, String attribute) {
    BigDecimal total = BigDecimal.ZERO;
    boolean any = false;
    for (Element element : elements) {
      Optional<BigDecimal> value = amount(element, attribute);
      if (value.isPresent()) {
        total = total.add(value.get());
        any = true;
      }
    }
    return any ? Optional.of(total) : Optional.empty();
  }

  static Optional<BigDecimal> amount(Element element, String attribute) {
    if (!element.hasAttribute(attribute)) {
      return Optional.empty();
    }
    try {
      return Optional.of(new BigDecimal(element.getAttribute(attribute).strip()));
    } catch (NumberFormatException e) {
      return Optional.empty();
    }
  }

  private static String trasladoKey(Element traslado) {
    return traslado.getAttribute("Impuesto")
        + "|" + traslado.getAttribute("TipoFactor")
        + "|" + amount(traslado, "TasaOCuota").map(BigDecimal::stripTrailingZeros).map(BigDecimal::toPlainString).orElse("");
  }

  private static BigDecimal[] zeros() {
    return new BigDecimal[] {BigDecimal.ZERO, BigDecimal.ZERO};
  }

  private static List<Element> conceptos(Element comprobante) {
    return CfdiElements.path(comprobante, "Conceptos", "Concepto");
  }

  private static Optional<Element> impuestos(Element comprobante) {
    return CfdiElements.path(comprobante, "Impuestos").stream().findFirst();
  }
}
