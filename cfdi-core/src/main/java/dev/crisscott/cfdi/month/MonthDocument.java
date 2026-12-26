package dev.crisscott.cfdi.month;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * What the month review needs from one stamped CFDI. UUIDs and RFCs are in upper case.
 *
 * @param type {@code TipoDeComprobante}
 * @param paymentMethod {@code MetodoPago}, or {@code null}
 */
record MonthDocument(
    String uuid,
    String type,
    LocalDateTime date,
    String currency,
    BigDecimal total,
    String paymentMethod,
    Party issuer,
    Party receiver,
    List<Relation> relations,
    List<Payment> payments) {

  MonthDocument {
    relations = List.copyOf(relations);
    payments = List.copyOf(payments);
  }

  record Party(String rfc, String name) {}

  /** One {@code CfdiRelacionado} with the {@code TipoRelacion} of its group. */
  record Relation(String type, String uuid) {}

  /**
   * One {@code DoctoRelacionado} of the payments complement, with the date of its {@code Pago}.
   *
   * @param document {@code IdDocumento}: a UUID, or an operation number
   */
  record Payment(
      LocalDateTime date,
      String document,
      String currency,
      int installment,
      BigDecimal previousBalance,
      BigDecimal paid,
      BigDecimal remainingBalance) {}

  boolean involves(String rfc) {
    return rfc.equals(issuer.rfc()) || rfc.equals(receiver.rfc());
  }
}
