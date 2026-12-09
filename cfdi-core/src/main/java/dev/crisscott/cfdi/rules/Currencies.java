package dev.crisscott.cfdi.rules;

import java.util.Map;
import java.util.OptionalInt;

/**
 * Decimals each currency allows in the comprobante totals, from the SAT catalog {@code c_Moneda}.
 *
 * <p>v0.1 carries the currencies most CFDIs use. For any other, the decimal check is skipped and
 * sums are rounded to the decimals the CFDI itself uses.
 */
final class Currencies {

  private static final Map<String, Integer> DECIMALS =
      Map.of(
          "MXN", 2,
          "USD", 2,
          "EUR", 2,
          "CAD", 2,
          "GBP", 2,
          "JPY", 0,
          "XXX", 0);

  private Currencies() {}

  static OptionalInt decimals(String moneda) {
    Integer decimals = DECIMALS.get(moneda);
    return decimals == null ? OptionalInt.empty() : OptionalInt.of(decimals);
  }
}
