package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import dev.crisscott.cfdi.xml.SchemaValidator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/**
 * Rules of the {@code pago20:Pago} nodes and their {@code DoctoRelacionado}: amounts, currencies,
 * the accounts allowed by the FormaDePagoP and the bank payment chain ({@code PAGO-008} to {@code
 * PAGO-023}), backed by {@code docs/anexo20/fragmentos/pagos-montos.md}. Values the schema rejects
 * are skipped; keys are read without surrounding spaces.
 */
public final class PagoRules {

  private static final String MXN = "MXN";
  private static final String XXX = "XXX";
  private static final String FOREIGN_RFC = "XEXX010101000";
  /** Matches what {@code xs:decimal} accepts, without sign or exponent. */
  private static final Pattern XSD_DECIMAL = Pattern.compile("\\+?(\\d+(\\.\\d*)?|\\.\\d+)");
  private static final int MAX_DECIMALS = 6;
  private static final int EQUIVALENCIA_DECIMALS = 10;

  /** The c_FormaPago keys; any other FormaDePagoP is a schema error and skips the account rules. */
  private static final Set<String> FORMAS_PAGO =
      Set.of(
          "01", "02", "03", "04", "05", "06", "08", "12", "13", "14", "15", "17", "23", "24",
          "25", "26", "27", "28", "29", "30", "31", "99");
  /** FormaDePagoP keys that allow the ordering account data (CRP20221, CRP20224). */
  private static final Set<String> WITH_ORDENANTE =
      Set.of("02", "03", "04", "05", "06", "28", "29");
  /** FormaDePagoP keys that allow the beneficiary account data (CRP20227, CRP20228). */
  private static final Set<String> WITH_BENEFICIARIO = Set.of("02", "03", "04", "05", "28", "29");
  /** The only FormaDePagoP that allows TipoCadPago (CRP20229). */
  private static final String TRANSFERENCIA = "03";
  private static final List<String> CADENA_PAGO = List.of("CertPago", "CadPago", "SelloPago");

  /** "Patrón para cuenta ordenante" of c_FormaPago, for the keys that allow the account. */
  private static final Map<String, Pattern> PATRON_ORDENANTE =
      Map.of(
          "02", Pattern.compile("[0-9]{11}|[0-9]{18}"),
          "03", Pattern.compile("[0-9]{10}|[0-9]{16}|[0-9]{18}"),
          "04", Pattern.compile("[0-9]{16}"),
          "05", Pattern.compile("[0-9]{10,11}|[0-9]{15,16}|[0-9]{18}|[A-Z0-9_]{10,50}"),
          "06", Pattern.compile("[0-9]{10}"),
          "28", Pattern.compile("[0-9]{16}"),
          "29", Pattern.compile("[0-9]{15,16}"));
  /** "Patrón para cuenta Beneficiaria" of c_FormaPago, for the keys that allow the account. */
  private static final Map<String, Pattern> PATRON_BENEFICIARIO =
      Map.of(
          "02", Pattern.compile("[0-9]{10,11}|[0-9]{15,16}|[0-9]{18}|[A-Z0-9_]{10,50}"),
          "03", Pattern.compile("[0-9]{10}|[0-9]{18}"),
          "04", Pattern.compile("[0-9]{10,11}|[0-9]{15,16}|[0-9]{18}|[A-Z0-9_]{10,50}"),
          "05", Pattern.compile("[0-9]{10,11}|[0-9]{15,16}|[0-9]{18}|[A-Z0-9_]{10,50}"),
          "28", Pattern.compile("[0-9]{10,11}|[0-9]{15,16}|[0-9]{18}|[A-Z0-9_]{10,50}"),
          "29", Pattern.compile("[0-9]{10,11}|[0-9]{15,16}|[0-9]{18}|[A-Z0-9_]{10,50}"));

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    for (Element pagos : PagosRules.pagos(comprobante)) {
      List<Element> all = children(pagos, "Pago");
      for (Element pago : all) {
        pago(pago, findings);
      }
      montoTotal(pagos, all, findings);
    }
    return findings;
  }

  private static void pago(Element pago, List<Finding> findings) {
    String forma = pago.getAttribute("FormaDePagoP").strip();
    if ("99".equals(forma)) {
      findings.add(
          Finding.at(FindingCode.PAGO_008, NodePaths.attribute(pago, "FormaDePagoP"))
              .withValues(null, pago.getAttribute("FormaDePagoP")));
    }
    String moneda = pago.getAttribute("MonedaP").strip();
    if (XXX.equals(moneda)) {
      findings.add(
          Finding.at(FindingCode.PAGO_009, NodePaths.attribute(pago, "MonedaP"))
              .withValues(null, pago.getAttribute("MonedaP")));
    }
    tipoCambio(pago, moneda, findings);
    Optional<BigDecimal> monto = decimal(pago, "Monto", MAX_DECIMALS);
    positive(pago, "Monto", findings);
    decimals(pago, "Monto", moneda, findings);
    cuentas(pago, forma, findings);
    cadenaPago(pago, findings);

    List<Element> doctos = children(pago, "DoctoRelacionado");
    boolean sameCurrency = true;
    BigDecimal pagado = BigDecimal.ZERO;
    for (Element docto : doctos) {
      String monedaDr = docto.getAttribute("MonedaDR").strip();
      docto(docto, moneda, monedaDr, findings);
      Optional<BigDecimal> impPagado = decimal(docto, "ImpPagado", MAX_DECIMALS);
      if (!monedaDr.equals(moneda) || impPagado.isEmpty()) {
        sameCurrency = false;
      } else {
        pagado = pagado.add(impPagado.get());
      }
    }
    if (sameCurrency
        && !doctos.isEmpty()
        && monto.isPresent()
        && pagado.compareTo(monto.get()) > 0) {
      findings.add(
          Finding.at(FindingCode.PAGO_017, NodePaths.attribute(pago, "Monto"))
              .withValues(pagado.toPlainString(), pago.getAttribute("Monto")));
    }
  }

  /** PAGO-010 and PAGO-011: TipoCambioP against MonedaP. */
  private static void tipoCambio(Element pago, String moneda, List<Finding> findings) {
    if (MXN.equals(moneda)) {
      Optional<BigDecimal> tipoCambio = decimal(pago, "TipoCambioP", MAX_DECIMALS);
      boolean rejectedBySchema = pago.hasAttribute("TipoCambioP") && tipoCambio.isEmpty();
      if (!rejectedBySchema
          && (tipoCambio.isEmpty() || tipoCambio.get().compareTo(BigDecimal.ONE) != 0)) {
        findings.add(
            Finding.at(FindingCode.PAGO_010, NodePaths.attribute(pago, "TipoCambioP"))
                .withValues("1", pago.hasAttribute("TipoCambioP")
                    ? pago.getAttribute("TipoCambioP") : null));
      }
    } else if (!XXX.equals(moneda) && !moneda.isEmpty() && !pago.hasAttribute("TipoCambioP")) {
      findings.add(
          Finding.at(FindingCode.PAGO_011, NodePaths.attribute(pago, "MonedaP"))
              .withValues("TipoCambioP", moneda));
    }
  }

  /** PAGO-009, PAGO-012 to PAGO-016 for one DoctoRelacionado. */
  private static void docto(
      Element docto, String monedaP, String monedaDr, List<Finding> findings) {
    if (XXX.equals(monedaDr)) {
      findings.add(
          Finding.at(FindingCode.PAGO_009, NodePaths.attribute(docto, "MonedaDR"))
              .withValues(null, docto.getAttribute("MonedaDR")));
    }
    positive(docto, "ImpSaldoAnt", findings);
    positive(docto, "ImpPagado", findings);
    for (String name : List.of("ImpSaldoAnt", "ImpPagado", "ImpSaldoInsoluto")) {
      decimals(docto, name, monedaDr, findings);
    }
    Optional<BigDecimal> anterior = decimal(docto, "ImpSaldoAnt", MAX_DECIMALS);
    Optional<BigDecimal> pagado = decimal(docto, "ImpPagado", MAX_DECIMALS);
    Optional<BigDecimal> insoluto = decimal(docto, "ImpSaldoInsoluto", MAX_DECIMALS);
    if (anterior.isPresent() && pagado.isPresent() && insoluto.isPresent()) {
      BigDecimal expected = anterior.get().subtract(pagado.get());
      if (expected.compareTo(insoluto.get()) != 0 || insoluto.get().signum() < 0) {
        findings.add(
            Finding.at(FindingCode.PAGO_014, NodePaths.attribute(docto, "ImpSaldoInsoluto"))
                .withValues(expected.toPlainString(), docto.getAttribute("ImpSaldoInsoluto")));
      }
    }
    if (monedaDr.isEmpty() || monedaP.isEmpty()) {
      return;
    }
    if (!monedaDr.equals(monedaP) && !docto.hasAttribute("EquivalenciaDR")) {
      findings.add(
          Finding.at(FindingCode.PAGO_015, NodePaths.attribute(docto, "MonedaDR"))
              .withValues("EquivalenciaDR", monedaDr));
    } else if (monedaDr.equals(monedaP)) {
      Optional<BigDecimal> equivalencia = decimal(docto, "EquivalenciaDR", EQUIVALENCIA_DECIMALS);
      boolean rejectedBySchema = docto.hasAttribute("EquivalenciaDR") && equivalencia.isEmpty();
      if (!rejectedBySchema
          && (equivalencia.isEmpty() || equivalencia.get().compareTo(BigDecimal.ONE) != 0)) {
        findings.add(
            Finding.at(FindingCode.PAGO_016, NodePaths.attribute(docto, "EquivalenciaDR"))
                .withValues("1", docto.hasAttribute("EquivalenciaDR")
                    ? docto.getAttribute("EquivalenciaDR") : null));
      }
    }
  }

  /** PAGO-018: MontoTotalPagos against the rounded sum of Monto × TipoCambioP. */
  private static void montoTotal(Element pagos, List<Element> all, List<Finding> findings) {
    Optional<Element> totales = children(pagos, "Totales").stream().findFirst();
    if (totales.isEmpty()) {
      return;
    }
    Optional<BigDecimal> declared = decimal(totales.get(), "MontoTotalPagos", MAX_DECIMALS);
    if (declared.isEmpty()) {
      return;
    }
    BigDecimal sum = BigDecimal.ZERO;
    for (Element pago : all) {
      Optional<BigDecimal> monto = decimal(pago, "Monto", MAX_DECIMALS);
      Optional<BigDecimal> tipoCambio = tipoCambioOrOne(pago);
      if (monto.isEmpty() || tipoCambio.isEmpty()) {
        return;
      }
      sum = sum.add(monto.get().multiply(tipoCambio.get()));
    }
    BigDecimal expected = sum.setScale(2, RoundingMode.HALF_UP);
    if (expected.compareTo(declared.get()) != 0) {
      findings.add(
          Finding.at(FindingCode.PAGO_018, NodePaths.attribute(totales.get(), "MontoTotalPagos"))
              .withValues(expected.toPlainString(), totales.get().getAttribute("MontoTotalPagos")));
    }
  }

  /** The TipoCambioP, or 1 for a payment in MXN without it; empty if unknown. */
  static Optional<BigDecimal> tipoCambioOrOne(Element pago) {
    if (pago.hasAttribute("TipoCambioP")) {
      return decimal(pago, "TipoCambioP", MAX_DECIMALS);
    }
    return MXN.equals(pago.getAttribute("MonedaP").strip())
        ? Optional.of(BigDecimal.ONE)
        : Optional.empty();
  }

  /** PAGO-019 to PAGO-021: account data against the FormaDePagoP and c_FormaPago. */
  private static void cuentas(Element pago, String forma, List<Finding> findings) {
    if (!FORMAS_PAGO.contains(forma) || "99".equals(forma)) {
      return;
    }
    notAllowed(pago, "RfcEmisorCtaOrd", WITH_ORDENANTE.contains(forma), forma, findings);
    notAllowed(pago, "CtaOrdenante", WITH_ORDENANTE.contains(forma), forma, findings);
    notAllowed(pago, "RfcEmisorCtaBen", WITH_BENEFICIARIO.contains(forma), forma, findings);
    notAllowed(pago, "CtaBeneficiario", WITH_BENEFICIARIO.contains(forma), forma, findings);
    notAllowed(pago, "TipoCadPago", TRANSFERENCIA.equals(forma), forma, findings);
    if (FOREIGN_RFC.equals(pago.getAttribute("RfcEmisorCtaOrd").strip())
        && WITH_ORDENANTE.contains(forma)
        && !pago.hasAttribute("NomBancoOrdExt")) {
      findings.add(
          Finding.at(FindingCode.PAGO_020, NodePaths.attribute(pago, "RfcEmisorCtaOrd"))
              .withValues("NomBancoOrdExt", FOREIGN_RFC));
    }
    pattern(pago, "CtaOrdenante", PATRON_ORDENANTE.get(forma), findings);
    pattern(pago, "CtaBeneficiario", PATRON_BENEFICIARIO.get(forma), findings);
  }

  private static void notAllowed(
      Element pago, String attribute, boolean allowed, String forma, List<Finding> findings) {
    if (!allowed && pago.hasAttribute(attribute)) {
      findings.add(
          Finding.at(FindingCode.PAGO_019, NodePaths.attribute(pago, attribute))
              .withValues(null, forma));
    }
  }

  private static void pattern(
      Element pago, String attribute, Pattern pattern, List<Finding> findings) {
    if (pattern != null
        && pago.hasAttribute(attribute)
        && !pattern.matcher(pago.getAttribute(attribute).strip()).matches()) {
      findings.add(
          Finding.at(FindingCode.PAGO_021, NodePaths.attribute(pago, attribute))
              .withValues(pattern.pattern(), pago.getAttribute(attribute)));
    }
  }

  /** PAGO-022 and PAGO-023: CertPago, CadPago and SelloPago go together with TipoCadPago. */
  private static void cadenaPago(Element pago, List<Finding> findings) {
    boolean tipoCadPago = pago.hasAttribute("TipoCadPago");
    for (String name : CADENA_PAGO) {
      if (tipoCadPago && !pago.hasAttribute(name)) {
        findings.add(
            Finding.at(FindingCode.PAGO_022, NodePaths.attribute(pago, "TipoCadPago"))
                .withValues(name, pago.getAttribute("TipoCadPago")));
      } else if (!tipoCadPago && pago.hasAttribute(name)) {
        findings.add(
            Finding.at(FindingCode.PAGO_023, NodePaths.attribute(pago, name)));
      }
    }
  }

  /** PAGO-012: an amount that must be greater than zero. */
  private static void positive(Element element, String attribute, List<Finding> findings) {
    decimal(element, attribute, MAX_DECIMALS)
        .filter(value -> value.signum() <= 0)
        .ifPresent(
            value ->
                findings.add(
                    Finding.at(FindingCode.PAGO_012, NodePaths.attribute(element, attribute))
                        .withValues("0", element.getAttribute(attribute))));
  }

  /** PAGO-013: more decimals than the currency allows (c_Moneda). */
  private static void decimals(
      Element element, String attribute, String moneda, List<Finding> findings) {
    if (XXX.equals(moneda)) {
      return; // PAGO-009 already reports the currency.
    }
    OptionalInt allowed = Currencies.decimals(moneda);
    Optional<BigDecimal> value = decimal(element, attribute, MAX_DECIMALS);
    if (allowed.isPresent() && value.isPresent() && value.get().scale() > allowed.getAsInt()) {
      findings.add(
          Finding.at(FindingCode.PAGO_013, NodePaths.attribute(element, attribute))
              .withValues(String.valueOf(allowed.getAsInt()), element.getAttribute(attribute)));
    }
  }

  /** The attribute as a decimal, or empty if missing or rejected by the schema. */
  static Optional<BigDecimal> decimal(Element element, String attribute, int maxDecimals) {
    String text = element.getAttribute(attribute).strip();
    if (!element.hasAttribute(attribute) || !XSD_DECIMAL.matcher(text).matches()) {
      return Optional.empty();
    }
    try {
      BigDecimal value = new BigDecimal(text);
      return value.stripTrailingZeros().scale() <= maxDecimals
          ? Optional.of(value)
          : Optional.empty();
    } catch (NumberFormatException e) {
      return Optional.empty();
    }
  }

  static List<Element> children(Element parent, String localName) {
    return CfdiElements.children(parent, SchemaValidator.PAGOS20_NS, localName);
  }
}
