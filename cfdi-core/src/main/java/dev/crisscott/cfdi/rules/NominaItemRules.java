package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.NodePaths;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import org.w3c.dom.Element;

/**
 * Rules of the payroll complement's percepciones, deducciones, otros pagos and incapacidades
 * ({@code NOM-028} to {@code NOM-044}), backed by {@code
 * docs/anexo20/fragmentos/nomina-percepciones.md}. Each {@code nomina12:Nomina} is checked on its
 * own; values the schema rejects are skipped.
 */
public final class NominaItemRules {

  private static final Set<String> SEPARACION = Set.of("022", "023", "025");
  private static final Set<String> JUBILACION = Set.of("039", "044");
  private static final String UNA_EXHIBICION = "039";
  private static final String PARCIALIDADES = "044";
  private static final String HORAS_EXTRA = "019";
  private static final String ACCIONES = "045";
  private static final String INCAPACIDAD = "014";
  private static final String ISR = "002";
  private static final String DEDUCCION_INCAPACIDAD = "006";
  private static final String SUBSIDIO = "002";
  private static final String COMPENSACION = "004";
  private static final Set<String> SUBSIDIO_O_AJUSTES = Set.of("002", "007", "008");
  private static final String SUELDOS_Y_SALARIOS = "02";

  public List<Finding> check(Element comprobante) {
    Set<Finding> findings = new LinkedHashSet<>();
    for (Element nomina : NominaRules.nominas(comprobante)) {
      Optional<Element> percepciones = first(nomina, "Percepciones");
      List<Element> incapacidades =
          first(nomina, "Incapacidades")
              .map(node -> NominaRules.children(node, "Incapacidad"))
              .orElse(List.of());
      boolean hasIncapacidades = first(nomina, "Incapacidades").isPresent();
      percepciones.ifPresent(
          node -> percepciones(node, incapacidades, hasIncapacidades, findings));
      first(nomina, "Deducciones")
          .ifPresent(node -> deducciones(node, incapacidades, hasIncapacidades, findings));
      List<Element> otrosPagos =
          first(nomina, "OtrosPagos")
              .map(node -> NominaRules.children(node, "OtroPago"))
              .orElse(List.of());
      otrosPagos(nomina, otrosPagos, findings);
      first(nomina, "Receptor")
          .ifPresent(receptor -> regimen(receptor, nomina, otrosPagos, findings));
    }
    return new ArrayList<>(findings);
  }

  /** NOM-028 to NOM-036 for the Percepciones node. */
  private static void percepciones(
      Element node, List<Element> incapacidades, boolean hasIncapacidades, Set<Finding> findings) {
    List<Element> percepciones = NominaRules.children(node, "Percepcion");
    Optional<BigDecimal> gravado = sum(percepciones, "ImporteGravado");
    Optional<BigDecimal> exento = sum(percepciones, "ImporteExento");
    if (gravado.isEmpty() || exento.isEmpty()) {
      return;
    }
    Predicate<String> sueldos = tipo -> !SEPARACION.contains(tipo) && !JUBILACION.contains(tipo);
    total(node, "TotalSueldos", amount(percepciones, sueldos), findings);
    total(node, "TotalSeparacionIndemnizacion", amount(percepciones, SEPARACION::contains),
        findings);
    total(node, "TotalJubilacionPensionRetiro", amount(percepciones, JUBILACION::contains),
        findings);
    equal(node, "TotalGravado", gravado.get(), FindingCode.NOM_028, findings);
    equal(node, "TotalExento", exento.get(), FindingCode.NOM_028, findings);
    Optional<BigDecimal> totales =
        decimals(node, "TotalSueldos", "TotalSeparacionIndemnizacion",
            "TotalJubilacionPensionRetiro");
    Optional<BigDecimal> declarado = decimals(node, "TotalGravado", "TotalExento");
    if (totales.isPresent()
        && declarado.isPresent()
        && totales.get().compareTo(declarado.get()) != 0) {
      findings.add(
          Finding.at(FindingCode.NOM_029, NodePaths.of(node))
              .withValues(declarado.get().toPlainString(), totales.get().toPlainString()));
    }
    for (Element percepcion : percepciones) {
      percepcion(percepcion, findings);
    }
    nodes(node, percepciones, findings);
    jubilacion(node, percepciones, findings);
    List<Element> incapacidad = withType(percepciones, "TipoPercepcion", INCAPACIDAD::equals);
    if (!incapacidad.isEmpty()) {
      incapacidades(node, amount(incapacidad, tipo -> true), incapacidades, hasIncapacidades,
          findings);
    }
  }

  /** NOM-028: a type total of Percepciones against its Percepcion nodes. */
  private static void total(
      Element node, String attribute, BigDecimal expected, Set<Finding> findings) {
    if (node.hasAttribute(attribute)) {
      equal(node, attribute, expected, FindingCode.NOM_028, findings);
    }
  }

  /** NOM-030, NOM-033 and NOM-034 for one Percepcion. */
  private static void percepcion(Element percepcion, Set<Finding> findings) {
    String tipo = percepcion.getAttribute("TipoPercepcion").strip();
    decimals(percepcion, "ImporteGravado", "ImporteExento")
        .filter(importe -> importe.signum() <= 0)
        .ifPresent(
            importe ->
                findings.add(
                    Finding.at(FindingCode.NOM_030, NodePaths.of(percepcion))
                        .withValues("> 0", importe.toPlainString())));
    child(percepcion, "AccionesOTitulos", ACCIONES.equals(tipo), FindingCode.NOM_033, findings);
    child(percepcion, "HorasExtra", HORAS_EXTRA.equals(tipo), FindingCode.NOM_034, findings);
  }

  /** A child node that exists exactly when {@code required}. */
  private static void child(
      Element parent, String name, boolean required, FindingCode code, Set<Finding> findings) {
    List<Element> children = NominaRules.children(parent, name);
    if (required && children.isEmpty()) {
      findings.add(Finding.at(code, NodePaths.of(parent)).withValues("nomina12:" + name, null));
    } else if (!required) {
      for (Element child : children) {
        findings.add(Finding.at(code, NodePaths.of(child)).withValues(null, "nomina12:" + name));
      }
    }
  }

  /** NOM-031: the totals and nodes that each kind of percepción requires. */
  private static void nodes(Element node, List<Element> percepciones, Set<Finding> findings) {
    boolean sueldos = !withType(percepciones, "TipoPercepcion",
        tipo -> !SEPARACION.contains(tipo) && !JUBILACION.contains(tipo)).isEmpty();
    boolean separacion = !withType(percepciones, "TipoPercepcion", SEPARACION::contains).isEmpty();
    boolean jubilacion = !withType(percepciones, "TipoPercepcion", JUBILACION::contains).isEmpty();
    if (sueldos) {
      required(node, "TotalSueldos", findings);
    }
    if (separacion) {
      required(node, "TotalSeparacionIndemnizacion", findings);
      child(node, "SeparacionIndemnizacion", true, FindingCode.NOM_031, findings);
    }
    if (jubilacion) {
      required(node, "TotalJubilacionPensionRetiro", findings);
    } else if (node.hasAttribute("TotalJubilacionPensionRetiro")) {
      String total = "TotalJubilacionPensionRetiro";
      findings.add(
          Finding.at(FindingCode.NOM_031, NodePaths.attribute(node, total))
              .withValues(null, node.getAttribute(total)));
    }
    child(node, "JubilacionPensionRetiro", jubilacion, FindingCode.NOM_031, findings);
  }

  private static void required(Element node, String attribute, Set<Finding> findings) {
    if (!node.hasAttribute(attribute)) {
      findings.add(Finding.at(FindingCode.NOM_031, NodePaths.of(node)).withValues(attribute, null));
    }
  }

  /**
   * NOM-032: percepción 039 (one payment) and TotalUnaExhibicion exclude TotalParcialidad and
   * MontoDiario; percepción 044 (installments) and TotalParcialidad require MontoDiario and exclude
   * TotalUnaExhibicion.
   */
  private static void jubilacion(Element node, List<Element> percepciones, Set<Finding> findings) {
    boolean unaExhibicion =
        !withType(percepciones, "TipoPercepcion", UNA_EXHIBICION::equals).isEmpty();
    boolean parcialidades =
        !withType(percepciones, "TipoPercepcion", PARCIALIDADES::equals).isEmpty();
    for (Element jubilacion : NominaRules.children(node, "JubilacionPensionRetiro")) {
      if (unaExhibicion || jubilacion.hasAttribute("TotalUnaExhibicion")) {
        presence(jubilacion, "TotalUnaExhibicion", true, findings);
        presence(jubilacion, "TotalParcialidad", false, findings);
        presence(jubilacion, "MontoDiario", false, findings);
      }
      if (parcialidades || jubilacion.hasAttribute("TotalParcialidad")) {
        presence(jubilacion, "TotalUnaExhibicion", false, findings);
        presence(jubilacion, "TotalParcialidad", true, findings);
        presence(jubilacion, "MontoDiario", true, findings);
      }
    }
  }

  private static void presence(
      Element element, String attribute, boolean required, Set<Finding> findings) {
    if (required && !element.hasAttribute(attribute)) {
      findings.add(
          Finding.at(FindingCode.NOM_032, NodePaths.of(element)).withValues(attribute, null));
    } else if (!required && element.hasAttribute(attribute)) {
      findings.add(
          Finding.at(FindingCode.NOM_032, NodePaths.attribute(element, attribute))
              .withValues(null, element.getAttribute(attribute)));
    }
  }

  /** NOM-035 and NOM-036: the Incapacidades node against an amount for disability. */
  private static void incapacidades(
      Element at,
      BigDecimal importe,
      List<Element> incapacidades,
      boolean hasIncapacidades,
      Set<Finding> findings) {
    if (!hasIncapacidades) {
      findings.add(
          Finding.at(FindingCode.NOM_035, NodePaths.of(at))
              .withValues("nomina12:Incapacidades", null));
      return;
    }
    sum(incapacidades, "ImporteMonetario")
        .filter(total -> total.compareTo(importe) != 0)
        .ifPresent(
            total ->
                findings.add(
                    Finding.at(FindingCode.NOM_036, NodePaths.of(at))
                        .withValues(importe.toPlainString(), total.toPlainString())));
  }

  /** NOM-035 to NOM-038 for the Deducciones node. */
  private static void deducciones(
      Element node, List<Element> incapacidades, boolean hasIncapacidades, Set<Finding> findings) {
    List<Element> deducciones = NominaRules.children(node, "Deduccion");
    for (Element deduccion : deducciones) {
      AmountRules.schemaDecimal(deduccion, "Importe")
          .filter(importe -> importe.signum() <= 0)
          .ifPresent(
              importe ->
                  findings.add(
                      Finding.at(FindingCode.NOM_038, NodePaths.attribute(deduccion, "Importe"))
                          .withValues("> 0", deduccion.getAttribute("Importe"))));
    }
    List<Element> isr = withType(deducciones, "TipoDeduccion", ISR::equals);
    if (isr.isEmpty()) {
      if (node.hasAttribute("TotalImpuestosRetenidos")) {
        findings.add(
            Finding.at(FindingCode.NOM_037, NodePaths.attribute(node, "TotalImpuestosRetenidos"))
                .withValues(null, node.getAttribute("TotalImpuestosRetenidos")));
      }
    } else {
      sum(isr, "Importe")
          .ifPresent(
              total -> {
                if (node.hasAttribute("TotalImpuestosRetenidos")) {
                  equal(node, "TotalImpuestosRetenidos", total, FindingCode.NOM_037, findings);
                } else {
                  findings.add(
                      Finding.at(FindingCode.NOM_037, NodePaths.of(node))
                          .withValues(total.toPlainString(), null));
                }
              });
    }
    List<Element> incapacidad =
        withType(deducciones, "TipoDeduccion", DEDUCCION_INCAPACIDAD::equals);
    if (!incapacidad.isEmpty()) {
      sum(incapacidad, "Importe")
          .ifPresent(
              importe -> incapacidades(node, importe, incapacidades, hasIncapacidades, findings));
    }
  }

  /** NOM-039 to NOM-042 and NOM-044 for the OtroPago nodes. */
  private static void otrosPagos(Element nomina, List<Element> otrosPagos, Set<Finding> findings) {
    Optional<LocalDate> fechaPago = date(nomina.getAttribute("FechaPago"));
    for (Element otroPago : otrosPagos) {
      String tipo = otroPago.getAttribute("TipoOtroPago").strip();
      if (COMPENSACION.equals(tipo)) {
        requiredNode(otroPago, "CompensacionSaldosAFavor", findings);
      }
      if (SUBSIDIO.equals(tipo)) {
        requiredNode(otroPago, "SubsidioAlEmpleo", findings);
      }
      Optional<BigDecimal> importe = AmountRules.schemaDecimal(otroPago, "Importe");
      if (!SUBSIDIO.equals(tipo)) {
        importe
            .filter(value -> value.signum() <= 0)
            .ifPresent(
                value ->
                    findings.add(
                        Finding.at(FindingCode.NOM_040, NodePaths.attribute(otroPago, "Importe"))
                            .withValues("> 0", otroPago.getAttribute("Importe"))));
      }
      for (Element subsidio : NominaRules.children(otroPago, "SubsidioAlEmpleo")) {
        Optional<BigDecimal> causado = AmountRules.schemaDecimal(subsidio, "SubsidioCausado");
        if (SUBSIDIO.equals(tipo)
            && importe.isPresent()
            && causado.isPresent()
            && importe.get().compareTo(causado.get()) > 0) {
          findings.add(
              Finding.at(FindingCode.NOM_044, NodePaths.attribute(otroPago, "Importe"))
                  .withValues(
                      "≤ " + subsidio.getAttribute("SubsidioCausado"),
                      otroPago.getAttribute("Importe")));
        }
      }
      for (Element compensacion : NominaRules.children(otroPago, "CompensacionSaldosAFavor")) {
        compensacion(compensacion, fechaPago, findings);
      }
    }
  }

  private static void requiredNode(Element otroPago, String name, Set<Finding> findings) {
    if (NominaRules.children(otroPago, name).isEmpty()) {
      findings.add(
          Finding.at(FindingCode.NOM_039, NodePaths.of(otroPago))
              .withValues("nomina12:" + name, null));
    }
  }

  /** NOM-041 and NOM-042 for one CompensacionSaldosAFavor. */
  private static void compensacion(
      Element compensacion, Optional<LocalDate> fechaPago, Set<Finding> findings) {
    Optional<BigDecimal> saldo = AmountRules.schemaDecimal(compensacion, "SaldoAFavor");
    Optional<BigDecimal> remanente = AmountRules.schemaDecimal(compensacion, "RemanenteSalFav");
    if (saldo.isPresent() && remanente.isPresent() && saldo.get().compareTo(remanente.get()) < 0) {
      findings.add(
          Finding.at(FindingCode.NOM_041, NodePaths.attribute(compensacion, "SaldoAFavor"))
              .withValues(
                  "≥ " + compensacion.getAttribute("RemanenteSalFav"),
                  compensacion.getAttribute("SaldoAFavor")));
    }
    String anio = compensacion.getAttribute("Año").strip();
    if (fechaPago.isEmpty() || anio.isEmpty() || !anio.chars().allMatch(Character::isDigit)) {
      return;
    }
    int year = fechaPago.get().getYear();
    boolean diciembre = fechaPago.get().getMonthValue() == 12;
    int declared = Integer.parseInt(anio);
    if (declared != year - 1 && !(diciembre && declared == year)) {
      String expected = diciembre ? (year - 1) + ", " + year : String.valueOf(year - 1);
      findings.add(
          Finding.at(FindingCode.NOM_042, NodePaths.attribute(compensacion, "Año"))
              .withValues(expected, anio));
    }
  }

  /** NOM-043: OtroPago 002, 007 and 008 against TipoRegimen 02. */
  private static void regimen(
      Element receptor, Element nomina, List<Element> otrosPagos, Set<Finding> findings) {
    String regimen = receptor.getAttribute("TipoRegimen").strip();
    if (regimen.isEmpty()) {
      return;
    }
    List<Element> ajustes = withType(otrosPagos, "TipoOtroPago", SUBSIDIO_O_AJUSTES::contains);
    if (SUELDOS_Y_SALARIOS.equals(regimen)) {
      if (ajustes.isEmpty()) {
        findings.add(
            Finding.at(FindingCode.NOM_043, NodePaths.of(nomina))
                .withValues("TipoOtroPago 002", null));
      }
    } else {
      for (Element otroPago : ajustes) {
        findings.add(
            Finding.at(FindingCode.NOM_043, NodePaths.attribute(otroPago, "TipoOtroPago"))
                .withValues(null, otroPago.getAttribute("TipoOtroPago")));
      }
    }
  }

  private static void equal(
      Element element,
      String attribute,
      BigDecimal expected,
      FindingCode code,
      Set<Finding> findings) {
    AmountRules.schemaDecimal(element, attribute)
        .filter(value -> value.compareTo(expected) != 0)
        .ifPresent(
            value ->
                findings.add(
                    Finding.at(code, NodePaths.attribute(element, attribute))
                        .withValues(expected.toPlainString(), element.getAttribute(attribute))));
  }

  private static List<Element> withType(
      List<Element> elements, String attribute, Predicate<String> type) {
    return elements.stream().filter(e -> type.test(e.getAttribute(attribute).strip())).toList();
  }

  /** ImporteGravado plus ImporteExento of the percepciones of the given types. */
  private static BigDecimal amount(List<Element> percepciones, Predicate<String> type) {
    BigDecimal total = BigDecimal.ZERO;
    for (Element percepcion : withType(percepciones, "TipoPercepcion", type)) {
      total = total.add(decimals(percepcion, "ImporteGravado", "ImporteExento").orElseThrow());
    }
    return total;
  }

  private static Optional<Element> first(Element parent, String name) {
    return NominaRules.children(parent, name).stream().findFirst();
  }

  /** The sum of an attribute over elements (missing is zero); empty if one is not a decimal. */
  private static Optional<BigDecimal> sum(List<Element> elements, String attribute) {
    BigDecimal total = BigDecimal.ZERO;
    for (Element element : elements) {
      Optional<BigDecimal> value = decimals(element, attribute);
      if (value.isEmpty()) {
        return Optional.empty();
      }
      total = total.add(value.get());
    }
    return Optional.of(total);
  }

  /** The sum of attributes of one element (missing is zero); empty if one is not a decimal. */
  private static Optional<BigDecimal> decimals(Element element, String... attributes) {
    BigDecimal total = BigDecimal.ZERO;
    for (String attribute : attributes) {
      if (element.hasAttribute(attribute)) {
        Optional<BigDecimal> value = AmountRules.schemaDecimal(element, attribute);
        if (value.isEmpty()) {
          return Optional.empty();
        }
        total = total.add(value.get());
      }
    }
    return Optional.of(total);
  }

  private static Optional<LocalDate> date(String value) {
    try {
      return Optional.of(LocalDate.parse(value.strip()));
    } catch (DateTimeParseException e) {
      return Optional.empty();
    }
  }
}
