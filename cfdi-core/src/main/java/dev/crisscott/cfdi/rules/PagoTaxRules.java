package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.NodePaths;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import org.w3c.dom.Element;

/**
 * Tax rules of the payments complement: the ImpuestosDR of each DoctoRelacionado, the ImpuestosP
 * of each Pago and the Totales ({@code PAGO-024} to {@code PAGO-038}), backed by {@code
 * docs/anexo20/fragmentos/pagos-impuestos.md}. Values the schema rejects are skipped; keys are read
 * without surrounding spaces.
 */
public final class PagoTaxRules {

  private static final int MAX_DECIMALS = 6;
  private static final int EQUIVALENCIA_DECIMALS = 10;
  private static final MathContext DIVISION = MathContext.DECIMAL128;
  private static final String IVA = "002";
  private static final String IEPS = "003";
  private static final String EXENTO = "Exento";
  /** ObjetoImpDR keys that do not allow ImpuestosDR (CRP20247). */
  private static final Set<String> WITHOUT_TAXES = Set.of("01", "03", "04", "05");

  private static final List<String> TOTAL_RETENCIONES =
      List.of("TotalRetencionesIVA", "TotalRetencionesISR", "TotalRetencionesIEPS");
  private static final List<String> TOTAL_BASES =
      List.of(
          "TotalTrasladosBaseIVA16", "TotalTrasladosBaseIVA8", "TotalTrasladosBaseIVA0",
          "TotalTrasladosBaseIVAExento");
  private static final List<String> TOTAL_IMPUESTOS =
      List.of(
          "TotalTrasladosImpuestoIVA16", "TotalTrasladosImpuestoIVA8",
          "TotalTrasladosImpuestoIVA0");

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    LocalDate fecha = TaxRules.date(comprobante.getAttribute("Fecha").strip());
    for (Element pagos : PagosRules.pagos(comprobante)) {
      List<Element> all = PagoRules.children(pagos, "Pago");
      for (Element pago : all) {
        for (Element docto : PagoRules.children(pago, "DoctoRelacionado")) {
          docto(docto, fecha, findings);
        }
        impuestosP(pago, fecha, findings);
      }
      PagoRules.children(pagos, "Totales").stream()
          .findFirst()
          .ifPresent(totales -> totales(totales, all, findings));
    }
    return findings;
  }

  /** PAGO-024 to PAGO-033 for one DoctoRelacionado. */
  private static void docto(Element docto, LocalDate fecha, List<Finding> findings) {
    String objeto = docto.getAttribute("ObjetoImpDR").strip();
    Optional<Element> impuestos = first(docto, "ImpuestosDR");
    if ("02".equals(objeto) && impuestos.isEmpty()) {
      findings.add(
          Finding.at(FindingCode.PAGO_024, NodePaths.attribute(docto, "ObjetoImpDR"))
              .withValues("ImpuestosDR", objeto));
    }
    if (impuestos.isEmpty()) {
      objetoEspecial(docto, objeto, List.of(), List.of(), findings);
      return;
    }
    if (WITHOUT_TAXES.contains(objeto)) {
      findings.add(
          Finding.at(FindingCode.PAGO_025, NodePaths.of(impuestos.get())).withValues(null, objeto));
    }
    List<Element> traslados = grandchildren(impuestos.get(), "TrasladosDR", "TrasladoDR");
    List<Element> retenciones = grandchildren(impuestos.get(), "RetencionesDR", "RetencionDR");
    if (traslados.isEmpty() && retenciones.isEmpty()) {
      findings.add(Finding.at(FindingCode.PAGO_026, NodePaths.of(impuestos.get())));
    }
    objetoEspecial(docto, objeto, traslados, retenciones, findings);
    for (Element retencion : retenciones) {
      if (EXENTO.equals(retencion.getAttribute("TipoFactorDR").strip())) {
        findings.add(
            Finding.at(FindingCode.PAGO_029, NodePaths.attribute(retencion, "TipoFactorDR"))
                .withValues(null, retencion.getAttribute("TipoFactorDR")));
      }
      TaxRules.rate(
              retencion, "ImpuestoDR", "TipoFactorDR", "TasaOCuotaDR", false, fecha,
              FindingCode.PAGO_032)
          .ifPresent(findings::add);
      importe(retencion, "BaseDR", "TasaOCuotaDR", "ImporteDR", "TipoFactorDR", findings);
    }
    for (Element traslado : traslados) {
      String factor = traslado.getAttribute("TipoFactorDR").strip();
      if (EXENTO.equals(factor)) {
        exento(traslado, "TasaOCuotaDR", "ImporteDR", findings);
      } else if ("Tasa".equals(factor) || "Cuota".equals(factor)) {
        for (String name : List.of("TasaOCuotaDR", "ImporteDR")) {
          if (!traslado.hasAttribute(name)) {
            findings.add(
                Finding.at(FindingCode.PAGO_031, NodePaths.attribute(traslado, "TipoFactorDR"))
                    .withValues(name, factor));
          }
        }
      }
      TaxRules.rate(
              traslado, "ImpuestoDR", "TipoFactorDR", "TasaOCuotaDR", true, fecha,
              FindingCode.PAGO_032)
          .ifPresent(findings::add);
      importe(traslado, "BaseDR", "TasaOCuotaDR", "ImporteDR", "TipoFactorDR", findings);
    }
  }

  /** PAGO-027 and PAGO-028: the taxes ObjetoImpDR 06, 07 and 08 allow (CRP20278, CRP20279). */
  private static void objetoEspecial(
      Element docto,
      String objeto,
      List<Element> traslados,
      List<Element> retenciones,
      List<Finding> findings) {
    Set<String> forbidden =
        switch (objeto) {
          case "06", "08" -> Set.of(IVA, IEPS);
          case "07" -> Set.of(IVA);
          default -> Set.of();
        };
    List<Element> all = new ArrayList<>(traslados);
    all.addAll(retenciones);
    for (Element impuesto : all) {
      if (forbidden.contains(impuesto.getAttribute("ImpuestoDR").strip())) {
        findings.add(
            Finding.at(FindingCode.PAGO_027, NodePaths.attribute(impuesto, "ImpuestoDR"))
                .withValues(objeto, impuesto.getAttribute("ImpuestoDR")));
      }
    }
    if ("07".equals(objeto)
        && traslados.stream()
            .noneMatch(t -> IEPS.equals(t.getAttribute("ImpuestoDR").strip()))) {
      findings.add(
          Finding.at(FindingCode.PAGO_028, NodePaths.attribute(docto, "ObjetoImpDR"))
              .withValues(IEPS, objeto));
    }
  }

  /** PAGO-030 to PAGO-035 for the ImpuestosP of one Pago. */
  private static void impuestosP(Element pago, LocalDate fecha, List<Finding> findings) {
    Optional<Element> impuestos = first(pago, "ImpuestosP");
    if (impuestos.isEmpty()) {
      return;
    }
    Optional<List<Element>> doctos = convertible(pago);
    Set<String> seen = new HashSet<>();
    for (Element retencion : grandchildren(impuestos.get(), "RetencionesP", "RetencionP")) {
      String impuesto = retencion.getAttribute("ImpuestoP").strip();
      duplicate(retencion, impuesto, seen, findings);
      doctos.ifPresent(
          all ->
              sum(pago, retencion, "ImporteP", all, "RetencionesDR", "RetencionDR", "ImporteDR",
                  r -> impuesto.equals(r.getAttribute("ImpuestoDR").strip()), findings));
    }
    seen.clear();
    for (Element traslado : grandchildren(impuestos.get(), "TrasladosP", "TrasladoP")) {
      String impuesto = traslado.getAttribute("ImpuestoP").strip();
      String factor = traslado.getAttribute("TipoFactorP").strip();
      Optional<BigDecimal> tasa = PagoRules.decimal(traslado, "TasaOCuotaP", MAX_DECIMALS);
      String key = impuesto + "|" + factor + "|" + tasa.map(t -> t.stripTrailingZeros())
          .map(BigDecimal::toPlainString).orElse("");
      duplicate(traslado, key, seen, findings);
      if (EXENTO.equals(factor)) {
        exento(traslado, "TasaOCuotaP", "ImporteP", findings);
      }
      TaxRules.rate(
              traslado, "ImpuestoP", "TipoFactorP", "TasaOCuotaP", true, fecha,
              FindingCode.PAGO_032)
          .ifPresent(findings::add);
      Predicate<Element> same =
          t -> impuesto.equals(t.getAttribute("ImpuestoDR").strip())
              && factor.equals(t.getAttribute("TipoFactorDR").strip())
              && sameRate(tasa, PagoRules.decimal(t, "TasaOCuotaDR", MAX_DECIMALS));
      doctos.ifPresent(
          all -> {
            sum(pago, traslado, "BaseP", all, "TrasladosDR", "TrasladoDR", "BaseDR", same,
                findings);
            sum(pago, traslado, "ImporteP", all, "TrasladosDR", "TrasladoDR", "ImporteDR", same,
                findings);
          });
    }
  }

  private static boolean sameRate(Optional<BigDecimal> p, Optional<BigDecimal> dr) {
    if (p.isEmpty() || dr.isEmpty()) {
      return p.isEmpty() && dr.isEmpty();
    }
    return p.get().compareTo(dr.get()) == 0;
  }

  /**
   * PAGO-035: an amount of ImpuestosP against the sum of the matching DoctoRelacionado amounts
   * converted to the payment currency (amount / EquivalenciaDR). Each term may have been truncated
   * or rounded to the decimals written in the declared amount, so it passes between the sum of the
   * truncated terms and the sum of the terms rounded up; without conversion both are the sum.
   */
  private static void sum(
      Element pago,
      Element impuestoP,
      String attribute,
      List<Element> doctos,
      String group,
      String node,
      String drAttribute,
      Predicate<Element> matches,
      List<Finding> findings) {
    if (!impuestoP.hasAttribute(attribute)) {
      return;
    }
    Optional<BigDecimal> declared = PagoRules.decimal(impuestoP, attribute, MAX_DECIMALS);
    if (declared.isEmpty()) {
      return;
    }
    int scale = Math.max(declared.get().scale(), 0);
    BigDecimal lower = BigDecimal.ZERO;
    BigDecimal upper = BigDecimal.ZERO;
    for (Element docto : doctos) {
      BigDecimal equivalencia = equivalencia(pago, docto).orElseThrow();
      for (Element impuestos : PagoRules.children(docto, "ImpuestosDR")) {
        for (Element impuesto : grandchildren(impuestos, group, node)) {
          if (!matches.test(impuesto)) {
            continue;
          }
          Optional<BigDecimal> amount = PagoRules.decimal(impuesto, drAttribute, MAX_DECIMALS);
          if (amount.isEmpty()) {
            return;
          }
          BigDecimal term = amount.get().divide(equivalencia, DIVISION);
          lower = lower.add(term.setScale(scale, RoundingMode.DOWN));
          upper = upper.add(term.setScale(scale, RoundingMode.CEILING));
        }
      }
    }
    if (declared.get().compareTo(lower) < 0 || declared.get().compareTo(upper) > 0) {
      String expected =
          lower.compareTo(upper) == 0
              ? lower.toPlainString()
              : lower.toPlainString() + " – " + upper.toPlainString();
      findings.add(
          Finding.at(FindingCode.PAGO_035, NodePaths.attribute(impuestoP, attribute))
              .withValues(expected, impuestoP.getAttribute(attribute)));
    }
  }

  /**
   * The DoctoRelacionado of the Pago if every one has a usable EquivalenciaDR (1 when missing in
   * the payment's currency); empty otherwise, which skips PAGO-035.
   */
  private static Optional<List<Element>> convertible(Element pago) {
    List<Element> doctos = PagoRules.children(pago, "DoctoRelacionado");
    return doctos.stream().allMatch(docto -> equivalencia(pago, docto).isPresent())
        ? Optional.of(doctos)
        : Optional.empty();
  }

  /**
   * EquivalenciaDR; always 1 in the payment's currency, where PAGO-016 already reports any other
   * value or a missing one.
   */
  private static Optional<BigDecimal> equivalencia(Element pago, Element docto) {
    if (pago.getAttribute("MonedaP").strip().equals(docto.getAttribute("MonedaDR").strip())) {
      return Optional.of(BigDecimal.ONE);
    }
    return PagoRules.decimal(docto, "EquivalenciaDR", EQUIVALENCIA_DECIMALS)
        .filter(value -> value.signum() > 0);
  }

  /** PAGO-036 to PAGO-038: the Totales against the ImpuestosP of every Pago in MXN. */
  private static void totales(Element totales, List<Element> pagos, List<Finding> findings) {
    List<Element> retenciones = new ArrayList<>();
    List<Element> traslados = new ArrayList<>();
    for (Element pago : pagos) {
      for (Element impuestos : PagoRules.children(pago, "ImpuestosP")) {
        retenciones.addAll(grandchildren(impuestos, "RetencionesP", "RetencionP"));
        traslados.addAll(grandchildren(impuestos, "TrasladosP", "TrasladoP"));
      }
    }
    List<Element> iva =
        traslados.stream().filter(t -> IVA.equals(t.getAttribute("ImpuestoP").strip())).toList();
    group(totales, !retenciones.isEmpty(), TOTAL_RETENCIONES, findings);
    group(totales, !iva.isEmpty(), TOTAL_BASES, findings);
    group(
        totales,
        iva.stream().anyMatch(t -> !EXENTO.equals(t.getAttribute("TipoFactorP").strip())),
        TOTAL_IMPUESTOS,
        findings);

    total(totales, "TotalRetencionesIVA", pagos, retencion("002"), findings);
    total(totales, "TotalRetencionesISR", pagos, retencion("001"), findings);
    total(totales, "TotalRetencionesIEPS", pagos, retencion("003"), findings);
    for (String[] rate : new String[][] {{"16", "0.16"}, {"8", "0.08"}, {"0", "0"}}) {
      BigDecimal tasa = new BigDecimal(rate[1]);
      total(totales, "TotalTrasladosBaseIVA" + rate[0], pagos, trasladoIva(tasa, "BaseP"),
          findings);
      total(totales, "TotalTrasladosImpuestoIVA" + rate[0], pagos, trasladoIva(tasa, "ImporteP"),
          findings);
    }
    total(totales, "TotalTrasladosBaseIVAExento", pagos, trasladoIva(null, "BaseP"), findings);
  }

  /** What one total adds up in a Pago: the amounts of the matching ImpuestosP nodes. */
  private record Source(String group, String node, String attribute, Predicate<Element> matches) {}

  private static Source retencion(String impuesto) {
    return new Source(
        "RetencionesP", "RetencionP", "ImporteP",
        r -> impuesto.equals(r.getAttribute("ImpuestoP").strip()));
  }

  /** IVA traslados at {@code tasa}, or exempt ones when {@code tasa} is null. */
  private static Source trasladoIva(BigDecimal tasa, String attribute) {
    return new Source(
        "TrasladosP", "TrasladoP", attribute,
        t -> {
          if (!IVA.equals(t.getAttribute("ImpuestoP").strip())) {
            return false;
          }
          String factor = t.getAttribute("TipoFactorP").strip();
          if (tasa == null) {
            return EXENTO.equals(factor);
          }
          return "Tasa".equals(factor)
              && PagoRules.decimal(t, "TasaOCuotaP", MAX_DECIMALS)
                  .map(value -> value.compareTo(tasa) == 0)
                  .orElse(false);
        });
  }

  /** PAGO-037 and PAGO-038 for one total. */
  private static void total(
      Element totales, String name, List<Element> pagos, Source source, List<Finding> findings) {
    BigDecimal sum = BigDecimal.ZERO;
    boolean any = false;
    for (Element pago : pagos) {
      Optional<BigDecimal> tipoCambio = PagoRules.tipoCambioOrOne(pago);
      for (Element impuestos : PagoRules.children(pago, "ImpuestosP")) {
        for (Element tax : grandchildren(impuestos, source.group(), source.node())) {
          if (!source.matches().test(tax)) {
            continue;
          }
          Optional<BigDecimal> amount = PagoRules.decimal(tax, source.attribute(), MAX_DECIMALS);
          if (amount.isEmpty() || tipoCambio.isEmpty()) {
            return;
          }
          any = true;
          sum = sum.add(amount.get().multiply(tipoCambio.get()));
        }
      }
    }
    if (!totales.hasAttribute(name)) {
      return;
    }
    if (!any) {
      findings.add(
          Finding.at(FindingCode.PAGO_038, NodePaths.attribute(totales, name))
              .withValues(null, totales.getAttribute(name)));
      return;
    }
    Optional<BigDecimal> declared = PagoRules.decimal(totales, name, MAX_DECIMALS);
    BigDecimal expected = sum.setScale(2, RoundingMode.HALF_UP);
    if (declared.isPresent() && declared.get().compareTo(expected) != 0) {
      findings.add(
          Finding.at(FindingCode.PAGO_037, NodePaths.attribute(totales, name))
              .withValues(expected.toPlainString(), totales.getAttribute(name)));
    }
  }

  /** PAGO-036: taxes of a kind without any of the totals of its group. */
  private static void group(
      Element totales, boolean required, List<String> names, List<Finding> findings) {
    if (required && names.stream().noneMatch(totales::hasAttribute)) {
      findings.add(
          Finding.at(FindingCode.PAGO_036, NodePaths.of(totales))
              .withValues(String.join(", ", names), null));
    }
  }

  /** PAGO-030: an exempt traslado with a rate or an amount (CRP20258, CRP20266). */
  private static void exento(
      Element traslado, String tasaName, String importeName, List<Finding> findings) {
    for (String name : List.of(tasaName, importeName)) {
      if (traslado.hasAttribute(name)) {
        findings.add(
            Finding.at(FindingCode.PAGO_030, NodePaths.attribute(traslado, name))
                .withValues(null, traslado.getAttribute(name)));
      }
    }
  }

  /** PAGO-033: ImporteDR outside the limits of BaseDR × TasaOCuotaDR. */
  private static void importe(
      Element impuesto,
      String base,
      String tasa,
      String importe,
      String factor,
      List<Finding> findings) {
    AmountRules.taxRange(impuesto, factor, base, tasa, importe)
        .filter(range -> !range.contains(AmountRules.amount(impuesto, importe).orElseThrow()))
        .ifPresent(
            range ->
                findings.add(
                    Finding.at(FindingCode.PAGO_033, NodePaths.attribute(impuesto, importe))
                        .withValues(range.toString(), impuesto.getAttribute(importe))));
  }

  /** PAGO-034: a second RetencionP of a tax, or TrasladoP of a tax, factor and rate. */
  private static void duplicate(
      Element element, String key, Set<String> seen, List<Finding> findings) {
    if (!seen.add(key)) {
      findings.add(Finding.at(FindingCode.PAGO_034, NodePaths.of(element)));
    }
  }

  private static Optional<Element> first(Element parent, String name) {
    return PagoRules.children(parent, name).stream().findFirst();
  }

  private static List<Element> grandchildren(Element parent, String group, String node) {
    List<Element> result = new ArrayList<>();
    for (Element element : PagoRules.children(parent, group)) {
      result.addAll(PagoRules.children(element, node));
    }
    return result;
  }
}
