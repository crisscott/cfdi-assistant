package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/**
 * Rules of the mercancías of the comercio exterior 2.0 complement and their link to the conceptos
 * ({@code CCE-022} to {@code CCE-033}), backed by {@code
 * docs/anexo20/fragmentos/comercio-exterior-mercancias.md}. The checks that need the UMT or the
 * validity dates of c_FraccionArancelaria, which the SAT does not publish, are left out.
 */
public final class ComercioExteriorMercanciaRules {

  private static final Set<String> TIPOS = Set.of("I", "E", "T");
  private static final Set<String> INGRESO_EGRESO = Set.of("I", "E");
  private static final String TRASLADO = "T";
  private static final String SERVICIO_ADUANA = "99";
  private static final String SERVICIO_UNIDAD = "E48";
  private static final String MUESTRAS = "9801000100";
  private static final List<String> ADUANA =
      List.of("CantidadAduana", "UnidadAduana", "ValorUnitarioAduana");
  private static final Pattern CANTIDAD = Pattern.compile("[0-9]{1,14}(\\.[0-9]{1,3})?");
  private static final BigDecimal MIN_CANTIDAD = new BigDecimal("0.001");
  private static final Pattern VALOR_UNITARIO = Pattern.compile("[0-9]{1,16}(\\.[0-9]{1,4})?");
  private static final BigDecimal EPSILON = new BigDecimal("1E-12");
  private static final BigDecimal TWO = BigDecimal.valueOf(2);
  private static final int CENTESIMAS = 2;

  /** The keys of catComExt:c_UnidadAduana ({@code catComExt.xsd}). */
  static final Set<String> UNIDADES_ADUANA =
      Set.of(
          "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15",
          "16", "17", "18", "19", "20", "21", "22", "99");

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    Optional<Element> found = ComercioExteriorRules.comercioExterior(comprobante);
    String tipo = comprobante.getAttribute("TipoDeComprobante").strip();
    if (found.isEmpty() || !TIPOS.contains(tipo)) {
      return findings;
    }
    Element cce = found.get();
    List<Element> conceptos = CfdiElements.path(comprobante, "Conceptos", "Concepto");
    List<Element> mercancias =
        ComercioExteriorRules.children(cce, "Mercancias").stream()
            .flatMap(m -> ComercioExteriorRules.children(m, "Mercancia").stream())
            .toList();
    Map<String, List<Element>> conceptosById = byNoIdentificacion(conceptos);
    Map<String, List<Element>> mercanciasById = byNoIdentificacion(mercancias);

    for (Element concepto : conceptos) {
      if (!concepto.hasAttribute("NoIdentificacion")) {
        findings.add(
            Finding.at(FindingCode.CCE_022, NodePaths.of(concepto))
                .withValues("NoIdentificacion", null));
      }
    }
    for (Element mercancia : mercancias) {
      String id = noIdentificacion(mercancia);
      if (!conceptosById.containsKey(id)) {
        findings.add(
            Finding.at(FindingCode.CCE_023, NodePaths.attribute(mercancia, "NoIdentificacion"))
                .withValues(null, mercancia.getAttribute("NoIdentificacion")));
      }
    }
    repeated(mercancias, findings);
    if (TRASLADO.equals(tipo)) {
      trasladoConceptos(mercancias, conceptosById, findings);
    }
    totalUsd(cce, mercancias, findings);
    Optional<Conversion> conversion = Conversion.of(comprobante, cce);
    if (INGRESO_EGRESO.contains(tipo) && conversion.isPresent()) {
      valorDolares(mercanciasById, conceptosById, conversion.get(), findings);
    }
    for (Element mercancia : mercancias) {
      List<Element> related = conceptosById.getOrDefault(noIdentificacion(mercancia), List.of());
      fraccion(mercancia, related, findings);
    }
    conversion.ifPresent(c -> muestras(mercanciasById, conceptosById, c, findings));
    aduana(mercancias, conceptosById, mercanciasById, findings);
    return findings;
  }

  /** CCE-024: no two mercancías share NoIdentificacion and FraccionArancelaria. */
  private static void repeated(List<Element> mercancias, List<Finding> findings) {
    Map<String, List<Element>> groups = new LinkedHashMap<>();
    for (Element mercancia : mercancias) {
      String key =
          noIdentificacion(mercancia) + "|" + mercancia.getAttribute("FraccionArancelaria").strip();
      groups.computeIfAbsent(key, k -> new ArrayList<>()).add(mercancia);
    }
    for (List<Element> group : groups.values()) {
      for (int i = 1; i < group.size(); i++) {
        findings.add(
            Finding.at(FindingCode.CCE_024, NodePaths.of(group.get(i)))
                .withValues("1", String.valueOf(group.size())));
      }
    }
  }

  /**
   * CCE-025 and CCE-026: in a traslado, the conceptos of a mercancía without CantidadAduana carry
   * the customs quantity, value and unit.
   */
  private static void trasladoConceptos(
      List<Element> mercancias, Map<String, List<Element>> conceptosById, List<Finding> findings) {
    Set<Element> related = new LinkedHashSet<>();
    for (Element mercancia : mercancias) {
      if (!mercancia.hasAttribute("CantidadAduana")) {
        related.addAll(conceptosById.getOrDefault(noIdentificacion(mercancia), List.of()));
      }
    }
    for (Element concepto : related) {
      String cantidad = concepto.getAttribute("Cantidad").strip();
      boolean below =
          AmountRules.amount(concepto, "Cantidad")
              .map(value -> value.compareTo(MIN_CANTIDAD) < 0)
              .orElse(false);
      if (!CANTIDAD.matcher(cantidad).matches() || below) {
        findings.add(
            Finding.at(FindingCode.CCE_025, NodePaths.attribute(concepto, "Cantidad"))
                .withValues(CANTIDAD.pattern() + " >= " + MIN_CANTIDAD, cantidad));
      }
      String valorUnitario = concepto.getAttribute("ValorUnitario").strip();
      if (!VALOR_UNITARIO.matcher(valorUnitario).matches()) {
        findings.add(
            Finding.at(FindingCode.CCE_025, NodePaths.attribute(concepto, "ValorUnitario"))
                .withValues(VALOR_UNITARIO.pattern(), valorUnitario));
      }
      if (!UNIDADES_ADUANA.contains(concepto.getAttribute("Unidad").strip())) {
        findings.add(
            Finding.at(FindingCode.CCE_026, NodePaths.attribute(concepto, "Unidad"))
                .withValues(
                    null,
                    concepto.hasAttribute("Unidad") ? concepto.getAttribute("Unidad") : null));
      }
    }
  }

  /** CCE-027: TotalUSD is the sum of ValorDolares rounded to two decimals. */
  private static void totalUsd(Element cce, List<Element> mercancias, List<Finding> findings) {
    Optional<BigDecimal> total = AmountRules.amount(cce, "TotalUSD");
    Optional<BigDecimal> sum = sum(mercancias, "ValorDolares");
    if (total.isEmpty() || sum.isEmpty()) {
      return;
    }
    BigDecimal expected = sum.get().setScale(CENTESIMAS, RoundingMode.HALF_UP);
    if (total.get().compareTo(expected) != 0) {
      findings.add(
          Finding.at(FindingCode.CCE_027, NodePaths.attribute(cce, "TotalUSD"))
              .withValues(expected.toPlainString(), cce.getAttribute("TotalUSD")));
    }
  }

  /**
   * CCE-028: for each NoIdentificacion without a ValorDolares of 0 or 1, the sum of ValorDolares
   * falls within the sum of its conceptos' Importe converted to dollars.
   */
  private static void valorDolares(
      Map<String, List<Element>> mercanciasById,
      Map<String, List<Element>> conceptosById,
      Conversion conversion,
      List<Finding> findings) {
    for (Map.Entry<String, List<Element>> entry : mercanciasById.entrySet()) {
      List<Element> group = entry.getValue();
      List<Element> related = conceptosById.get(entry.getKey());
      if (related == null || group.stream().anyMatch(ComercioExteriorMercanciaRules::zeroOrOne)) {
        continue;
      }
      Optional<BigDecimal> valorDolares = sum(group, "ValorDolares");
      Optional<BigDecimal> importe = sum(related, "Importe");
      if (valorDolares.isEmpty() || importe.isEmpty()) {
        continue;
      }
      BigDecimal min = conversion.min(importe.get());
      Optional<BigDecimal> max = conversion.max(importe.get());
      if (valorDolares.get().compareTo(min) < 0
          || max.filter(m -> valorDolares.get().compareTo(m) > 0).isPresent()) {
        findings.add(
            Finding.at(FindingCode.CCE_028, NodePaths.attribute(group.getFirst(), "ValorDolares"))
                .withValues(
                    range(min, max.orElse(null)), valorDolares.get().toPlainString()));
      }
    }
  }

  /**
   * CCE-029: FraccionArancelaria goes only in mercancías that are not services (UnidadAduana 99
   * or a concepto with ClaveUnidad E48).
   */
  private static void fraccion(Element mercancia, List<Element> related, List<Finding> findings) {
    boolean servicio =
        SERVICIO_ADUANA.equals(mercancia.getAttribute("UnidadAduana").strip())
            || related.stream()
                .anyMatch(c -> SERVICIO_UNIDAD.equals(c.getAttribute("ClaveUnidad").strip()));
    boolean hasFraccion = mercancia.hasAttribute("FraccionArancelaria");
    if (servicio && hasFraccion) {
      findings.add(
          Finding.at(FindingCode.CCE_029, NodePaths.attribute(mercancia, "FraccionArancelaria"))
              .withValues(null, mercancia.getAttribute("FraccionArancelaria")));
    } else if (!servicio && !hasFraccion) {
      findings.add(
          Finding.at(FindingCode.CCE_029, NodePaths.of(mercancia))
              .withValues("FraccionArancelaria", null));
    }
  }

  /**
   * CCE-030: the ValorDolares of samples (9801000100) does not exceed the Descuento of their
   * conceptos converted to dollars.
   */
  private static void muestras(
      Map<String, List<Element>> mercanciasById,
      Map<String, List<Element>> conceptosById,
      Conversion conversion,
      List<Finding> findings) {
    for (Map.Entry<String, List<Element>> entry : mercanciasById.entrySet()) {
      List<Element> group =
          entry.getValue().stream()
              .filter(m -> MUESTRAS.equals(m.getAttribute("FraccionArancelaria").strip()))
              .toList();
      List<Element> related = conceptosById.get(entry.getKey());
      if (group.isEmpty() || related == null) {
        continue;
      }
      Optional<BigDecimal> valorDolares = sum(group, "ValorDolares");
      BigDecimal descuento = BigDecimal.ZERO;
      for (Element concepto : related) {
        descuento =
            descuento.add(AmountRules.amount(concepto, "Descuento").orElse(BigDecimal.ZERO));
      }
      Optional<BigDecimal> max =
          descuento.signum() == 0 ? Optional.of(BigDecimal.ZERO) : conversion.max(descuento);
      if (valorDolares.isPresent()
          && max.isPresent()
          && valorDolares.get().compareTo(max.get()) > 0) {
        findings.add(
            Finding.at(FindingCode.CCE_030, NodePaths.attribute(group.getFirst(), "ValorDolares"))
                .withValues(max.get().toPlainString(), valorDolares.get().toPlainString()));
      }
    }
  }

  /** CCE-031 to CCE-033: the customs quantity, unit and value of each mercancía. */
  private static void aduana(
      List<Element> mercancias,
      Map<String, List<Element>> conceptosById,
      Map<String, List<Element>> mercanciasById,
      List<Finding> findings) {
    boolean anyAduana =
        mercancias.stream().anyMatch(m -> ADUANA.stream().anyMatch(m::hasAttribute));
    for (Element mercancia : mercancias) {
      String id = noIdentificacion(mercancia);
      boolean repeated =
          conceptosById.getOrDefault(id, List.of()).size() > 1
              || mercanciasById.getOrDefault(id, List.of()).size() > 1;
      List<String> missing = ADUANA.stream().filter(a -> !mercancia.hasAttribute(a)).toList();
      if ((anyAduana || repeated) && !missing.isEmpty()) {
        findings.add(
            Finding.at(FindingCode.CCE_031, NodePaths.of(mercancia))
                .withValues(String.join(", ", missing), null));
      }
      Optional<BigDecimal> valorUnitario = AmountRules.amount(mercancia, "ValorUnitarioAduana");
      if (mercancia.hasAttribute("UnidadAduana")
          && !SERVICIO_ADUANA.equals(mercancia.getAttribute("UnidadAduana").strip())
          && valorUnitario.filter(v -> v.signum() <= 0).isPresent()) {
        findings.add(
            Finding.at(
                    FindingCode.CCE_032, NodePaths.attribute(mercancia, "ValorUnitarioAduana"))
                .withValues(null, mercancia.getAttribute("ValorUnitarioAduana")));
      }
      limits(mercancia, valorUnitario, findings);
    }
  }

  /** CCE-033: ValorDolares within CantidadAduana times ValorUnitarioAduana, unless 0 or 1. */
  private static void limits(
      Element mercancia, Optional<BigDecimal> valorUnitario, List<Finding> findings) {
    Optional<BigDecimal> cantidad = AmountRules.amount(mercancia, "CantidadAduana");
    Optional<BigDecimal> valorDolares = AmountRules.amount(mercancia, "ValorDolares");
    if (cantidad.isEmpty()
        || valorUnitario.isEmpty()
        || valorDolares.isEmpty()
        || zeroOrOne(mercancia)) {
      return;
    }
    BigDecimal c = cantidad.get();
    BigDecimal v = valorUnitario.get();
    BigDecimal lower =
        c.subtract(halfUnit(c))
            .multiply(v.subtract(halfUnit(v)))
            .setScale(CENTESIMAS, RoundingMode.DOWN);
    BigDecimal upper =
        c.add(halfUnit(c))
            .subtract(EPSILON)
            .multiply(v.add(halfUnit(v)).subtract(EPSILON))
            .setScale(CENTESIMAS, RoundingMode.CEILING);
    if (valorDolares.get().compareTo(lower) < 0 || valorDolares.get().compareTo(upper) > 0) {
      findings.add(
          Finding.at(FindingCode.CCE_033, NodePaths.attribute(mercancia, "ValorDolares"))
              .withValues(range(lower, upper), mercancia.getAttribute("ValorDolares")));
    }
  }

  /**
   * Converts an amount in the comprobante's currency to dollars (Importe × TipoCambio ÷
   * TipoCambioUSD) with the standard's rounding margins. The standard applies the decimals of
   * TipoCambio to both rates; the coarser of the two is used, so the range is never narrower
   * than either reading. Without TipoCambio only MXN converts, at exactly 1.
   */
  private record Conversion(BigDecimal tipoCambio, BigDecimal usd, BigDecimal rateHalf) {

    static Optional<Conversion> of(Element comprobante, Element cce) {
      Optional<BigDecimal> usd =
          AmountRules.amount(cce, "TipoCambioUSD").filter(v -> v.signum() > 0);
      if (usd.isEmpty() || "XXX".equals(comprobante.getAttribute("Moneda").strip())) {
        return Optional.empty();
      }
      Optional<BigDecimal> tipoCambio = AmountRules.amount(comprobante, "TipoCambio");
      boolean mxn = "MXN".equals(comprobante.getAttribute("Moneda").strip());
      if (tipoCambio.isEmpty() && !mxn
          || tipoCambio.isPresent() && tipoCambio.get().signum() <= 0) {
        return Optional.empty();
      }
      int scale =
          tipoCambio
              .map(t -> Math.min(Math.max(t.scale(), 0), Math.max(usd.get().scale(), 0)))
              .orElse(Math.max(usd.get().scale(), 0));
      BigDecimal half = BigDecimal.ONE.movePointLeft(scale).divide(TWO);
      return Optional.of(new Conversion(tipoCambio.orElse(BigDecimal.ONE), usd.get(), half));
    }

    BigDecimal min(BigDecimal amount) {
      BigDecimal numerator =
          amount.subtract(halfUnit(amount)).multiply(tipoCambio.subtract(rateHalf));
      BigDecimal denominator = usd.add(rateHalf).subtract(EPSILON);
      return numerator
          .divide(denominator, MathContext.DECIMAL128)
          .setScale(CENTESIMAS, RoundingMode.DOWN);
    }

    /** Empty when the margin leaves TipoCambioUSD at zero or below: no upper bound. */
    Optional<BigDecimal> max(BigDecimal amount) {
      BigDecimal denominator = usd.subtract(rateHalf);
      if (denominator.signum() <= 0) {
        return Optional.empty();
      }
      BigDecimal numerator =
          amount
              .add(halfUnit(amount))
              .subtract(EPSILON)
              .multiply(tipoCambio.add(rateHalf).subtract(EPSILON));
      return Optional.of(
          numerator
              .divide(denominator, MathContext.DECIMAL128)
              .setScale(CENTESIMAS, RoundingMode.CEILING));
    }
  }

  private static String range(BigDecimal min, BigDecimal max) {
    return min.toPlainString() + " – " + (max == null ? "∞" : max.toPlainString());
  }

  private static boolean zeroOrOne(Element mercancia) {
    return AmountRules.amount(mercancia, "ValorDolares")
        .filter(v -> v.compareTo(BigDecimal.ZERO) == 0 || v.compareTo(BigDecimal.ONE) == 0)
        .isPresent();
  }

  /** The sum of {@code attribute} over {@code elements}; empty if any value is not a number. */
  private static Optional<BigDecimal> sum(List<Element> elements, String attribute) {
    BigDecimal total = BigDecimal.ZERO;
    for (Element element : elements) {
      Optional<BigDecimal> value = AmountRules.amount(element, attribute);
      if (value.isEmpty()) {
        return Optional.empty();
      }
      total = total.add(value.get());
    }
    return Optional.of(total);
  }

  /** 10^-decimals / 2 for the decimals written in {@code value}. */
  private static BigDecimal halfUnit(BigDecimal value) {
    return BigDecimal.ONE.movePointLeft(Math.max(value.scale(), 0)).divide(TWO);
  }

  private static String noIdentificacion(Element element) {
    return element.getAttribute("NoIdentificacion").strip();
  }

  /** The elements that have NoIdentificacion, grouped by it in document order. */
  private static Map<String, List<Element>> byNoIdentificacion(List<Element> elements) {
    Map<String, List<Element>> groups = new LinkedHashMap<>();
    for (Element element : elements) {
      if (element.hasAttribute("NoIdentificacion")) {
        groups.computeIfAbsent(noIdentificacion(element), k -> new ArrayList<>()).add(element);
      }
    }
    return groups;
  }
}
