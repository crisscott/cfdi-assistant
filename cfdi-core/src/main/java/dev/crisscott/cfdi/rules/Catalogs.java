package dev.crisscott.cfdi.rules;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Small SAT catalogs the CFDI 4.0 rules need, copied from {@code catCFDI_V_4_24082022.xls}
 * (sheets {@code c_RegimenFiscal} and {@code c_UsoCFDI}) and {@code catCFDI_V_4_20261204.xls}
 * (sheet {@code c_TasaOCuota}). Membership itself is checked by the schema ({@code
 * catCFDI.xsd}) where it can; these tables add what the schema cannot express.
 */
final class Catalogs {

  /** Which types of person a régimen fiscal or UsoCFDI applies to. */
  record Applies(boolean individual, boolean legalEntity) {
    boolean to(String rfc) {
      return switch (rfc.length()) {
        case 12 -> legalEntity;
        case 13 -> individual;
        default -> true;
      };
    }
  }

  record Uso(Applies applies, Set<String> regimes) {}

  private static final Applies FISICA = new Applies(true, false);
  private static final Applies MORAL = new Applies(false, true);
  private static final Applies AMBAS = new Applies(true, true);

  static final Map<String, Applies> REGIMENES =
      Map.ofEntries(
          Map.entry("601", MORAL),
          Map.entry("603", MORAL),
          Map.entry("605", FISICA),
          Map.entry("606", FISICA),
          Map.entry("607", FISICA),
          Map.entry("608", FISICA),
          Map.entry("610", AMBAS),
          Map.entry("611", FISICA),
          Map.entry("612", FISICA),
          Map.entry("614", FISICA),
          Map.entry("615", FISICA),
          Map.entry("616", FISICA),
          Map.entry("620", MORAL),
          Map.entry("621", FISICA),
          Map.entry("622", MORAL),
          Map.entry("623", MORAL),
          Map.entry("624", MORAL),
          Map.entry("625", FISICA),
          Map.entry("626", AMBAS));

  private static final Set<String> GENERAL =
      Set.of("601", "603", "606", "612", "620", "621", "622", "623", "624", "625", "626");
  private static final Set<String> DEDUCCIONES =
      Set.of("605", "606", "607", "608", "611", "612", "614", "615", "625");
  private static final Set<String> TODOS =
      Set.of(
          "601", "603", "605", "606", "607", "608", "610", "611", "612", "614", "615", "616",
          "620", "621", "622", "623", "624", "625", "626");

  static final Map<String, Uso> USOS =
      Map.ofEntries(
          Map.entry("G01", new Uso(AMBAS, GENERAL)),
          Map.entry("G02", new Uso(AMBAS, GENERAL)),
          Map.entry("G03", new Uso(AMBAS, GENERAL)),
          Map.entry("I01", new Uso(AMBAS, GENERAL)),
          Map.entry("I02", new Uso(AMBAS, GENERAL)),
          Map.entry("I03", new Uso(AMBAS, GENERAL)),
          Map.entry("I04", new Uso(AMBAS, GENERAL)),
          Map.entry("I05", new Uso(AMBAS, GENERAL)),
          Map.entry("I06", new Uso(AMBAS, GENERAL)),
          Map.entry("I07", new Uso(AMBAS, GENERAL)),
          Map.entry("I08", new Uso(AMBAS, GENERAL)),
          Map.entry("D01", new Uso(FISICA, DEDUCCIONES)),
          Map.entry("D02", new Uso(FISICA, DEDUCCIONES)),
          Map.entry("D03", new Uso(FISICA, DEDUCCIONES)),
          Map.entry("D04", new Uso(FISICA, DEDUCCIONES)),
          Map.entry("D05", new Uso(FISICA, DEDUCCIONES)),
          Map.entry("D06", new Uso(FISICA, DEDUCCIONES)),
          Map.entry("D07", new Uso(FISICA, DEDUCCIONES)),
          Map.entry("D08", new Uso(FISICA, DEDUCCIONES)),
          Map.entry("D09", new Uso(FISICA, DEDUCCIONES)),
          Map.entry("D10", new Uso(FISICA, DEDUCCIONES)),
          Map.entry("S01", new Uso(AMBAS, TODOS)),
          Map.entry("CP01", new Uso(AMBAS, TODOS)),
          Map.entry("CN01", new Uso(FISICA, Set.of("605"))));

  /**
   * A row of c_TasaOCuota: a fixed value ({@code min == max}) or a range, for a c_Impuesto key and
   * a TipoFactor, with the nodes it applies to and its validity. {@code to} is null while the row
   * is in force.
   */
  record TasaOCuota(
      boolean range,
      BigDecimal min,
      BigDecimal max,
      String impuesto,
      String factor,
      boolean traslado,
      boolean retencion,
      LocalDate from,
      LocalDate to) {

    boolean contains(BigDecimal value) {
      return min.compareTo(value) <= 0 && value.compareTo(max) <= 0;
    }

    boolean inForceOn(LocalDate date) {
      return !from.isAfter(date) && (to == null || !to.isBefore(date));
    }

    @Override
    public String toString() {
      return range ? min.toPlainString() + " – " + max.toPlainString() : max.toPlainString();
    }
  }

  private static final LocalDate CFDI_40 = LocalDate.of(2022, 1, 1);

  /**
   * Sheet {@code c_TasaOCuota} of {@code catCFDI_V_4_20261204.xls} (19 rows), in its order. "IVA
   * Crédito aplicado del 50%" is IVA (002). Values are written with the schema's six decimals.
   */
  static final List<TasaOCuota> TASAS_O_CUOTAS =
      List.of(
          fixed("0.000000", "002", "Tasa", true, false, CFDI_40),
          fixed("0.160000", "002", "Tasa", true, false, CFDI_40),
          range("0.000000", "0.160000", "002", "Tasa", false, true, CFDI_40),
          fixed("0.080000", "002", "Tasa", true, false, CFDI_40),
          fixed("0.265000", "003", "Tasa", true, true, CFDI_40),
          fixed("0.300000", "003", "Tasa", true, true, CFDI_40),
          fixed("0.530000", "003", "Tasa", true, true, CFDI_40),
          fixed("0.500000", "003", "Tasa", true, true, CFDI_40),
          fixed("1.600000", "003", "Tasa", true, true, CFDI_40),
          fixed("0.304000", "003", "Tasa", true, true, CFDI_40),
          fixed("0.250000", "003", "Tasa", true, true, CFDI_40),
          fixed("0.090000", "003", "Tasa", true, true, CFDI_40),
          fixed("0.080000", "003", "Tasa", true, true, CFDI_40),
          fixed("0.070000", "003", "Tasa", true, true, CFDI_40),
          fixed("0.060000", "003", "Tasa", true, true, CFDI_40),
          fixed("0.030000", "003", "Tasa", true, false, CFDI_40),
          fixed("0.000000", "003", "Tasa", true, false, CFDI_40),
          range("0.000000", "72.160500", "003", "Cuota", true, true, LocalDate.of(2026, 1, 1)),
          range("0.000000", "0.350000", "001", "Tasa", false, true, CFDI_40));

  private static TasaOCuota fixed(
      String value, String impuesto, String factor, boolean traslado, boolean retencion,
      LocalDate from) {
    BigDecimal v = new BigDecimal(value);
    return new TasaOCuota(false, v, v, impuesto, factor, traslado, retencion, from, null);
  }

  private static TasaOCuota range(
      String min, String max, String impuesto, String factor, boolean traslado, boolean retencion,
      LocalDate from) {
    return new TasaOCuota(
        true, new BigDecimal(min), new BigDecimal(max), impuesto, factor, traslado, retencion,
        from, null);
  }

  private Catalogs() {}
}
