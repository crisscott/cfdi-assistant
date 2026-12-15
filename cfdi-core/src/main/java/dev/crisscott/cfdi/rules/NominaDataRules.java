package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.NodePaths;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/**
 * Rules of the payroll complement's general data, its Emisor and its Receptor ({@code NOM-012} to
 * {@code NOM-027}), backed by {@code docs/anexo20/fragmentos/nomina-datos.md}. Each {@code
 * nomina12:Nomina} is checked on its own; values the schema rejects are skipped.
 */
public final class NominaDataRules {

  private static final String ORDINARIA = "O";
  private static final String EXTRAORDINARIA = "E";
  private static final String PERIODICIDAD_EXTRAORDINARIA = "99";
  private static final String INGRESOS_MIXTOS = "IM";
  private static final Set<String> REGIMENES_ASALARIADOS = Set.of("02", "03", "04");
  private static final Set<Integer> LONGITUDES_CUENTA = Set.of(10, 11, 16, 18);
  private static final int CLABE = 18;
  private static final BigDecimal CIEN = new BigDecimal(100);
  private static final Pattern SEMANAS = Pattern.compile("P(\\d+)W");
  private static final Pattern PERIODO = Pattern.compile("P(?:(\\d+)Y)?(?:(\\d+)M)?(\\d+)D");
  /** The Percepciones totals that add up to Nomina's TotalPercepciones (NOM37). */
  private static final String[] PERCEPCIONES = {
    "TotalSueldos", "TotalSeparacionIndemnizacion", "TotalJubilacionPensionRetiro"
  };
  /** Receptor attributes required once the Emisor has a RegistroPatronal (NOM44). */
  private static final List<String> CON_REGISTRO_PATRONAL =
      List.of(
          "NumSeguridadSocial",
          "FechaInicioRelLaboral",
          "Antigüedad",
          "RiesgoPuesto",
          "SalarioDiarioIntegrado");

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    for (Element nomina : NominaRules.nominas(comprobante)) {
      nomina(nomina, findings);
    }
    return findings;
  }

  private static void nomina(Element nomina, List<Finding> findings) {
    if (!nomina.hasAttribute("TotalPercepciones") && !nomina.hasAttribute("TotalOtrosPagos")) {
      findings.add(
          Finding.at(FindingCode.NOM_012, NodePaths.of(nomina))
              .withValues("TotalPercepciones", null));
    }
    Optional<LocalDate> inicial = date(nomina, "FechaInicialPago");
    Optional<LocalDate> fin = date(nomina, "FechaFinalPago");
    if (inicial.isPresent() && fin.isPresent() && inicial.get().isAfter(fin.get())) {
      findings.add(
          Finding.at(FindingCode.NOM_014, NodePaths.attribute(nomina, "FechaInicialPago"))
              .withValues(
                  nomina.getAttribute("FechaFinalPago"), nomina.getAttribute("FechaInicialPago")));
    }
    totals(nomina, findings);
    Optional<Element> emisor = first(nomina, "Emisor");
    Optional<Element> receptor = first(nomina, "Receptor");
    receptor.ifPresent(r -> periodicidad(nomina, r, findings));
    emisor.ifPresent(e -> emisor(nomina, e, receptor, findings));
    receptor.ifPresent(r -> receptor(r, fin, findings));
  }

  /** NOM-015 and NOM-016: the Nomina totals against their nodes. */
  private static void totals(Element nomina, List<Finding> findings) {
    Optional<Element> percepciones = first(nomina, "Percepciones");
    Optional<Element> deducciones = first(nomina, "Deducciones");
    Optional<Element> otrosPagos = first(nomina, "OtrosPagos");
    without(nomina, "TotalPercepciones", percepciones, "nomina12:Percepciones", findings);
    without(nomina, "TotalDeducciones", deducciones, "nomina12:Deducciones", findings);
    percepciones.ifPresent(
        node ->
            sum(node, PERCEPCIONES)
                .ifPresent(sum -> total(nomina, "TotalPercepciones", sum, findings)));
    deducciones.ifPresent(
        node ->
            sum(node, "TotalOtrasDeducciones", "TotalImpuestosRetenidos")
                .ifPresent(sum -> total(nomina, "TotalDeducciones", sum, findings)));
    otrosPagos.ifPresent(
        node ->
            importes(NominaRules.children(node, "OtroPago"))
                .ifPresent(sum -> total(nomina, "TotalOtrosPagos", sum, findings)));
  }

  private static void without(
      Element nomina,
      String attribute,
      Optional<Element> node,
      String nodeName,
      List<Finding> findings) {
    if (node.isEmpty() && nomina.hasAttribute(attribute)) {
      findings.add(
          Finding.at(FindingCode.NOM_015, NodePaths.attribute(nomina, attribute))
              .withValues(nodeName, nomina.getAttribute(attribute)));
    }
  }

  private static void total(
      Element nomina, String attribute, BigDecimal expected, List<Finding> findings) {
    if (!nomina.hasAttribute(attribute)) {
      findings.add(
          Finding.at(FindingCode.NOM_016, NodePaths.of(nomina))
              .withValues(expected.toPlainString(), null));
      return;
    }
    AmountRules.schemaDecimal(nomina, attribute)
        .filter(value -> value.compareTo(expected) != 0)
        .ifPresent(
            value ->
                findings.add(
                    Finding.at(FindingCode.NOM_016, NodePaths.attribute(nomina, attribute))
                        .withValues(expected.toPlainString(), nomina.getAttribute(attribute))));
  }

  /** NOM-013: an ordinary payroll is not paid with periodicity 99, an extraordinary one is. */
  private static void periodicidad(Element nomina, Element receptor, List<Finding> findings) {
    String tipo = nomina.getAttribute("TipoNomina").strip();
    String periodicidad = receptor.getAttribute("PeriodicidadPago").strip();
    boolean extraordinaria = PERIODICIDAD_EXTRAORDINARIA.equals(periodicidad);
    if (ORDINARIA.equals(tipo) && extraordinaria) {
      findings.add(
          Finding.at(FindingCode.NOM_013, NodePaths.attribute(receptor, "PeriodicidadPago"))
              .withValues("≠ 99", periodicidad));
    } else if (EXTRAORDINARIA.equals(tipo) && !extraordinaria) {
      findings.add(
          Finding.at(FindingCode.NOM_013, NodePaths.attribute(receptor, "PeriodicidadPago"))
              .withValues(PERIODICIDAD_EXTRAORDINARIA, periodicidad));
    }
  }

  /** NOM-017 to NOM-020: RegistroPatronal and EntidadSNCF. */
  private static void emisor(
      Element nomina, Element emisor, Optional<Element> receptor, List<Finding> findings) {
    boolean registro = emisor.hasAttribute("RegistroPatronal");
    receptor.ifPresent(
        r -> {
          String contrato = r.getAttribute("TipoContrato").strip();
          contrato(contrato)
              .ifPresent(
                  asalariado -> {
                    if (asalariado && !registro) {
                      findings.add(
                          Finding.at(FindingCode.NOM_017, NodePaths.of(emisor))
                              .withValues("RegistroPatronal", null));
                    } else if (!asalariado && registro) {
                      findings.add(
                          Finding.at(
                                  FindingCode.NOM_017,
                                  NodePaths.attribute(emisor, "RegistroPatronal"))
                              .withValues(null, emisor.getAttribute("RegistroPatronal")));
                    }
                  });
          if (registro) {
            for (String attribute : CON_REGISTRO_PATRONAL) {
              if (!r.hasAttribute(attribute)) {
                findings.add(
                    Finding.at(FindingCode.NOM_018, NodePaths.of(r)).withValues(attribute, null));
              }
            }
          }
        });
    for (Element entidad : NominaRules.children(emisor, "EntidadSNCF")) {
      entidad(nomina, entidad, findings);
    }
  }

  private static void entidad(Element nomina, Element entidad, List<Finding> findings) {
    boolean mixtos = INGRESOS_MIXTOS.equals(entidad.getAttribute("OrigenRecurso").strip());
    boolean monto = entidad.hasAttribute("MontoRecursoPropio");
    if (mixtos && !monto) {
      findings.add(
          Finding.at(FindingCode.NOM_019, NodePaths.of(entidad))
              .withValues("MontoRecursoPropio", null));
    } else if (!mixtos && monto) {
      findings.add(
          Finding.at(FindingCode.NOM_019, NodePaths.attribute(entidad, "MontoRecursoPropio"))
              .withValues(null, entidad.getAttribute("MontoRecursoPropio")));
    }
    if (!monto) {
      return;
    }
    Optional<BigDecimal> pagado = sum(nomina, "TotalPercepciones", "TotalOtrosPagos");
    Optional<BigDecimal> propio = AmountRules.schemaDecimal(entidad, "MontoRecursoPropio");
    if (pagado.isPresent() && propio.isPresent() && propio.get().compareTo(pagado.get()) >= 0) {
      findings.add(
          Finding.at(FindingCode.NOM_020, NodePaths.attribute(entidad, "MontoRecursoPropio"))
              .withValues(
                  "< " + pagado.get().toPlainString(),
                  entidad.getAttribute("MontoRecursoPropio")));
    }
  }

  /** NOM-021 to NOM-027: the employee's data. */
  private static void receptor(Element receptor, Optional<LocalDate> fin, List<Finding> findings) {
    Optional<LocalDate> inicio = date(receptor, "FechaInicioRelLaboral");
    if (inicio.isPresent() && fin.isPresent()) {
      if (inicio.get().isAfter(fin.get())) {
        findings.add(
            Finding.at(FindingCode.NOM_021, NodePaths.attribute(receptor, "FechaInicioRelLaboral"))
                .withValues("≤ " + fin.get(), receptor.getAttribute("FechaInicioRelLaboral")));
      } else {
        antiguedad(receptor, inicio.get(), fin.get(), findings);
      }
    }
    regimen(receptor, findings);
    cuenta(receptor, findings);
    String entidad = receptor.getAttribute("ClaveEntFed").strip();
    if (!entidad.isEmpty() && !Catalogs.ESTADOS_MEX.contains(entidad)) {
      findings.add(
          Finding.at(FindingCode.NOM_026, NodePaths.attribute(receptor, "ClaveEntFed"))
              .withValues(null, entidad));
    }
    List<Element> subcontrataciones = NominaRules.children(receptor, "SubContratacion");
    if (!subcontrataciones.isEmpty()) {
      importes(subcontrataciones, "PorcentajeTiempo")
          .filter(total -> total.compareTo(CIEN) != 0)
          .ifPresent(
              total ->
                  findings.add(
                      Finding.at(FindingCode.NOM_027, NodePaths.of(receptor))
                          .withValues("100", total.toPlainString())));
    }
  }

  /**
   * NOM-022: weeks of seniority up to (days from FechaInicioRelLaboral to FechaFinalPago, plus
   * one) divided by seven; years, months and days up to the time elapsed, counting both dates.
   */
  private static void antiguedad(
      Element receptor, LocalDate inicio, LocalDate fin, List<Finding> findings) {
    String antiguedad = receptor.getAttribute("Antigüedad").strip();
    Matcher semanas = SEMANAS.matcher(antiguedad);
    Matcher periodo = PERIODO.matcher(antiguedad);
    String maximo;
    boolean excede;
    if (semanas.matches()) {
      long limite = (ChronoUnit.DAYS.between(inicio, fin) + 1) / 7;
      maximo = "P" + limite + "W";
      excede = Long.parseLong(semanas.group(1)) > limite;
    } else if (periodo.matches()) {
      Period declarado =
          Period.of(number(periodo.group(1)), number(periodo.group(2)), number(periodo.group(3)));
      maximo = Period.between(inicio, fin.plusDays(1)).toString();
      excede = inicio.plus(declarado).isAfter(fin.plusDays(1));
    } else {
      return;
    }
    if (excede) {
      findings.add(
          Finding.at(FindingCode.NOM_022, NodePaths.attribute(receptor, "Antigüedad"))
              .withValues("≤ " + maximo, antiguedad));
    }
  }

  /** NOM-023: TipoRegimen 02 to 04 for TipoContrato 01 to 08, and 05 to 99 for 09 and above. */
  private static void regimen(Element receptor, List<Finding> findings) {
    String regimen = receptor.getAttribute("TipoRegimen").strip();
    Optional<Boolean> asalariado = contrato(receptor.getAttribute("TipoContrato").strip());
    if (asalariado.isEmpty() || regimen.isEmpty()) {
      return;
    }
    boolean valid =
        asalariado.get() ? REGIMENES_ASALARIADOS.contains(regimen) : regimen.compareTo("05") >= 0;
    if (!valid) {
      findings.add(
          Finding.at(FindingCode.NOM_023, NodePaths.attribute(receptor, "TipoRegimen"))
              .withValues(asalariado.get() ? "02, 03, 04" : "05 – 99", regimen));
    }
  }

  /** NOM-024 and NOM-025: CuentaBancaria length and Banco. */
  private static void cuenta(Element receptor, List<Finding> findings) {
    String cuenta = receptor.getAttribute("CuentaBancaria").strip();
    if (cuenta.isEmpty() || !cuenta.chars().allMatch(Character::isDigit)) {
      return;
    }
    if (!LONGITUDES_CUENTA.contains(cuenta.length())) {
      findings.add(
          Finding.at(FindingCode.NOM_024, NodePaths.attribute(receptor, "CuentaBancaria"))
              .withValues("10, 11, 16, 18", String.valueOf(cuenta.length())));
      return;
    }
    boolean banco = receptor.hasAttribute("Banco");
    if (cuenta.length() == CLABE && banco) {
      findings.add(
          Finding.at(FindingCode.NOM_025, NodePaths.attribute(receptor, "Banco"))
              .withValues(null, receptor.getAttribute("Banco")));
    } else if (cuenta.length() != CLABE && !banco) {
      findings.add(
          Finding.at(FindingCode.NOM_025, NodePaths.of(receptor)).withValues("Banco", null));
    }
  }

  /**
   * Whether a TipoContrato is of the 01 to 08 range (true) or 09 and above (false); empty for no
   * value or one that is not a two-digit key.
   */
  private static Optional<Boolean> contrato(String contrato) {
    if (contrato.length() != 2 || !contrato.chars().allMatch(Character::isDigit)) {
      return Optional.empty();
    }
    return Optional.of(contrato.compareTo("09") < 0);
  }

  private static Optional<Element> first(Element parent, String name) {
    return NominaRules.children(parent, name).stream().findFirst();
  }

  /** The sum of the given attributes (a missing one is zero); empty if any is not a decimal. */
  private static Optional<BigDecimal> sum(Element element, String... attributes) {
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

  private static Optional<BigDecimal> importes(List<Element> elements) {
    return importes(elements, "Importe");
  }

  private static Optional<BigDecimal> importes(List<Element> elements, String attribute) {
    BigDecimal total = BigDecimal.ZERO;
    for (Element element : elements) {
      Optional<BigDecimal> value = sum(element, attribute);
      if (value.isEmpty()) {
        return Optional.empty();
      }
      total = total.add(value.get());
    }
    return Optional.of(total);
  }

  private static Optional<LocalDate> date(Element element, String attribute) {
    try {
      return element.hasAttribute(attribute)
          ? Optional.of(LocalDate.parse(element.getAttribute(attribute).strip()))
          : Optional.empty();
    } catch (DateTimeParseException e) {
      return Optional.empty();
    }
  }

  private static int number(String group) {
    return group == null ? 0 : Integer.parseInt(group);
  }
}
