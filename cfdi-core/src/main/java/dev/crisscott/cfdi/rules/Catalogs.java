package dev.crisscott.cfdi.rules;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Small SAT catalogs the CFDI 4.0 rules need, copied from {@code catCFDI_V_4_24082022.xls}
 * (sheets {@code c_RegimenFiscal} and {@code c_UsoCFDI}) and {@code catCFDI_V_4_20261204.xls}
 * (sheets {@code c_TasaOCuota}, {@code c_Aduana} and {@code c_PatenteAduanal}). Membership
 * itself is checked by the schema ({@code catCFDI.xsd}) where it can; these tables add what the
 * schema cannot express.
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

  /**
   * The states of c_Estado whose c_Pais is MEX ({@code catCFDI_V_4_20261204.xls}, sheet {@code
   * c_Estado}). The schema accepts the states of every country.
   */
  static final Set<String> ESTADOS_MEX =
      Set.of(
          "AGU", "BCN", "BCS", "CAM", "CHP", "CHH", "COA", "COL", "CMX", "DUR", "GUA", "GRO", "HID",
          "JAL", "MEX", "MIC", "MOR", "NAY", "NLE", "OAX", "PUE", "QUE", "ROO", "SLP", "SIN", "SON",
          "TAB", "TAM", "TLA", "VER", "YUC", "ZAC");

  /**
   * The states of c_Estado by c_Pais ({@code catCFDI_V_4_20261204.xls}, sheet {@code c_Estado}):
   * the only countries with states in the catalog.
   */
  static final Map<String, Set<String>> ESTADOS =
      Map.of(
          "MEX", ESTADOS_MEX,
          "USA",
          Set.of(
              "AL", "AK", "AZ", "AR", "CA", "NC", "SC", "CO", "CT", "ND", "SD", "DE", "FL", "GA",
              "HI", "ID", "IL", "IN", "IA", "KS", "KY", "LA", "ME", "MD", "MA", "MI", "MN", "MS",
              "MO", "MT", "NE", "NV", "NJ", "NY", "NH", "NM", "OH", "OK", "OR", "PA", "RI", "TN",
              "TX", "UT", "VT", "VA", "WV", "WA", "WI", "WY"),
          "CAN",
          Set.of(
              "ON", "QC", "NS", "NB", "MB", "BC", "PE", "SK", "AB", "NL", "NT", "YT", "UN"));

  /**
   * The 2 478 keys of c_Municipio as {@code "<c_Estado> <c_Municipio>"}; the sheet has no end
   * dates.
   */
  static final Set<String> MUNICIPIOS = lines("c_Municipio.txt");

  /** The 664 keys of c_Localidad as {@code "<c_Estado> <c_Localidad>"}; no end dates. */
  static final Set<String> LOCALIDADES = lines("c_Localidad.txt");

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

  /** Keys of c_Aduana in force since 2022-01-01; none has an end date. */
  private static final Set<String> ADUANAS =
      Set.of(
          "01", "02", "05", "06", "07", "08", "11", "12", "14", "16", "17", "18", "19", "20",
          "22", "23", "24", "25", "26", "27", "28", "30", "31", "33", "34", "37", "38", "39",
          "40", "42", "43", "44", "46", "47", "48", "50", "51", "52", "53", "64", "65", "67",
          "73", "75", "80", "81", "82", "83", "84");

  /** Aduana 85 is in force from 2023-01-13. */
  private static final LocalDate ADUANA_85_FROM = LocalDate.of(2023, 1, 13);

  /** {@code true} if {@code aduana} is a c_Aduana key in force on {@code fecha} (null: any). */
  static boolean aduanaInForce(String aduana, LocalDate fecha) {
    if (ADUANAS.contains(aduana)) {
      return true;
    }
    return "85".equals(aduana) && (fecha == null || !fecha.isBefore(ADUANA_85_FROM));
  }

  /** ClaveProdServ keys whose "Incluir IVA trasladado" is "Sí"; none has an end date. */
  static final Set<String> CLAVES_CON_IVA = Set.of("80111700", "80111701", "84121603", "84121604");

  /** ClaveProdServ keys that need the hidrocarburos y petrolíferos complement (CFDI140228). */
  static final Set<String> CLAVES_HIDROCARBUROS = Set.of("15101505", "15101514", "15101515");

  /** The 3 423 keys of c_PatenteAduanal; the sheet has no end dates. */
  static final Set<String> PATENTES_ADUANALES = lines("c_PatenteAduanal.txt");

  private static Set<String> lines(String resource) {
    InputStream stream =
        Optional.ofNullable(Catalogs.class.getResourceAsStream(resource))
            .orElseThrow(() -> new IllegalStateException("Missing catalog " + resource));
    try (BufferedReader reader =
        new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
      return reader.lines().map(String::strip).filter(line -> !line.isEmpty())
          .collect(Collectors.toUnmodifiableSet());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private Catalogs() {}
}
