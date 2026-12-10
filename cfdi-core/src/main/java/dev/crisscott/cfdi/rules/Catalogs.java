package dev.crisscott.cfdi.rules;

import java.util.Map;
import java.util.Set;

/**
 * Small SAT catalogs the CFDI 4.0 rules need, copied from {@code catCFDI_V_4_24082022.xls}
 * (sheets {@code c_RegimenFiscal} and {@code c_UsoCFDI}). Membership itself is checked by the
 * schema ({@code catCFDI.xsd}); these tables add the columns the schema cannot express.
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

  private Catalogs() {}
}
