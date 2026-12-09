package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.NodePaths;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/**
 * Arithmetic rules of the Anexo 20 (CFDI 4.0, DOF 2022-01-13): conceptos, discounts, taxes and
 * totals must add up. Each rule has its own finding code.
 *
 * <p>Sums are rounded to the decimals of the currency at the end, never before, as the SAT asks.
 * An amount that cannot be read as a number is skipped here: the schema validation reports it.
 */
public final class AmountRules {

  static final String CFDI_NS = "http://www.sat.gob.mx/cfd/4";
  static final String IMPLOCAL_NS = "http://www.sat.gob.mx/implocal";

  /** 10^-12: the Anexo 20 subtracts it so the upper limit of a concepto stays exclusive. */
  private static final BigDecimal EPSILON = new BigDecimal("1E-12");
  private static final BigDecimal TWO = BigDecimal.valueOf(2);

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    OptionalInt currencyDecimals = Currencies.decimals(comprobante.getAttribute("Moneda"));
    List<Element> conceptos = conceptos(comprobante);

    findings.addAll(decimals(comprobante, currencyDecimals));
    conceptos.forEach(concepto -> conceptoImporte(concepto).ifPresent(findings::add));

    Optional<BigDecimal> subTotal = amount(comprobante, "SubTotal");
    sum(conceptos, "Importe")
        .flatMap(sum -> mismatch(comprobante, "SubTotal", sum, currencyDecimals, FindingCode.TOTAL_001))
        .ifPresent(findings::add);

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
    return findings;
  }

  /** TOTAL-005: SubTotal, Descuento, Total and tax totals within the currency decimals. */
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
    return findings;
  }

  /** TOTAL-002 with the Anexo 20 limits for Importe = Cantidad × ValorUnitario. */
  private static Optional<Finding> conceptoImporte(Element concepto) {
    Optional<BigDecimal> cantidad = amount(concepto, "Cantidad");
    Optional<BigDecimal> valorUnitario = amount(concepto, "ValorUnitario");
    Optional<BigDecimal> importe = amount(concepto, "Importe");
    if (cantidad.isEmpty() || valorUnitario.isEmpty() || importe.isEmpty()) {
      return Optional.empty();
    }
    BigDecimal c = cantidad.get();
    BigDecimal v = valorUnitario.get();
    BigDecimal halfC = halfUnit(c);
    BigDecimal halfV = halfUnit(v);
    int scale = Math.max(importe.get().scale(), 0);
    BigDecimal lower = c.subtract(halfC).multiply(v.subtract(halfV)).setScale(scale, RoundingMode.DOWN);
    BigDecimal upper =
        c.add(halfC).subtract(EPSILON)
            .multiply(v.add(halfV).subtract(EPSILON))
            .setScale(scale, RoundingMode.CEILING);
    if (importe.get().compareTo(lower) >= 0 && importe.get().compareTo(upper) <= 0) {
      return Optional.empty();
    }
    return Optional.of(
        Finding.at(FindingCode.TOTAL_002, NodePaths.attribute(concepto, "Importe"))
            .withValues(lower.toPlainString() + " – " + upper.toPlainString(), concepto.getAttribute("Importe")));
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
      for (Element traslado : descendants(concepto, "Impuestos", "Traslados", "Traslado")) {
        BigDecimal[] totals = conceptTraslados.computeIfAbsent(trasladoKey(traslado), k -> zeros());
        totals[0] = totals[0].add(amount(traslado, "Base").orElse(BigDecimal.ZERO));
        totals[1] = totals[1].add(amount(traslado, "Importe").orElse(BigDecimal.ZERO));
      }
    }
    BigDecimal transferred = BigDecimal.ZERO;
    for (Element traslado : descendants(node, "Traslados", "Traslado")) {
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
      for (Element retencion : descendants(concepto, "Impuestos", "Retenciones", "Retencion")) {
        conceptRetenciones.merge(
            retencion.getAttribute("Impuesto"),
            amount(retencion, "Importe").orElse(BigDecimal.ZERO),
            BigDecimal::add);
      }
    }
    BigDecimal withheld = BigDecimal.ZERO;
    for (Element retencion : descendants(node, "Retenciones", "Retencion")) {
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
    return descendants(comprobante, "Conceptos", "Concepto");
  }

  private static Optional<Element> impuestos(Element comprobante) {
    return children(comprobante, "Impuestos").stream().findFirst();
  }

  /** Elements reached from {@code parent} by the given chain of cfdi child names. */
  static List<Element> descendants(Element parent, String... path) {
    List<Element> current = List.of(parent);
    for (String name : path) {
      List<Element> next = new ArrayList<>();
      for (Element element : current) {
        next.addAll(children(element, name));
      }
      current = next;
    }
    return current;
  }

  private static List<Element> children(Element parent, String name) {
    List<Element> result = new ArrayList<>();
    for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
      if (child instanceof Element element
          && CFDI_NS.equals(element.getNamespaceURI())
          && name.equals(element.getLocalName())) {
        result.add(element);
      }
    }
    return result;
  }
}
