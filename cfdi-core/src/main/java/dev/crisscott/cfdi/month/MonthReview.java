package dev.crisscott.cfdi.month;

import dev.crisscott.cfdi.report.Severity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * The state of a taxpayer's PPD invoices at the end of a month, according to the payment
 * complements of a folder. An unpaid invoice is pending, not an error.
 *
 * @param files how many files the folder has
 * @param reviewed how many different CFDIs were used
 * @param copies how many files repeat a CFDI already counted
 * @param notReviewed files that could not be used, by name
 * @param replaced CFDIs left out because another one replaces them
 * @param withoutUuid payments of the month that cite an operation number instead of an invoice
 */
public record MonthReview(
    YearMonth month,
    String taxpayer,
    int files,
    int reviewed,
    int copies,
    List<NotReviewed> notReviewed,
    List<Replaced> replaced,
    List<WithoutUuid> withoutUuid,
    Group issued,
    Group received,
    List<MonthFinding> findings) {

  public MonthReview {
    notReviewed = List.copyOf(notReviewed);
    replaced = List.copyOf(replaced);
    withoutUuid = List.copyOf(withoutUuid);
    findings = List.copyOf(findings);
  }

  public boolean hasErrors() {
    return findings.stream().anyMatch(f -> f.code().severity() == Severity.ERROR);
  }

  /** Why a file was left out of the review. */
  public enum Reason {
    UNREADABLE,
    TOO_LARGE,
    NOT_XML,
    NOT_CFDI_40,
    BAD_SCHEMA,
    NO_STAMP,
    CONFLICTING_COPY,
    OTHER_TAXPAYER
  }

  public record NotReviewed(String file, Reason reason) {}

  /**
   * @param by the CFDI that replaces it
   * @param complements payment complements that still cite the replaced invoice
   */
  public record Replaced(String uuid, String by, List<String> complements) {
    public Replaced {
      complements = List.copyOf(complements);
    }
  }

  public record WithoutUuid(String complement, String document) {}

  /**
   * The PPD invoices the taxpayer issued, or the ones it received.
   *
   * @param invoices how many there are up to the end of the month
   * @param settled how many have no balance left
   * @param balances the pending balance by currency
   * @param pending the ones with a balance, oldest first
   */
  public record Group(
      int invoices, int settled, SortedMap<String, BigDecimal> balances, List<Pending> pending) {
    public Group {
      balances = java.util.Collections.unmodifiableSortedMap(new TreeMap<>(balances));
      pending = List.copyOf(pending);
    }
  }

  /**
   * @param counterpartRfc the receiver of an issued invoice, or the issuer of a received one
   * @param missingComplements the installments of the folder skip some number, so the real balance
   *     may be lower
   */
  public record Pending(
      String uuid,
      LocalDateTime date,
      String counterpartRfc,
      String counterpartName,
      String currency,
      BigDecimal total,
      BigDecimal balance,
      boolean missingComplements,
      List<AppliedPayment> payments,
      List<CreditNote> creditNotes) {
    public Pending {
      payments = List.copyOf(payments);
      creditNotes = List.copyOf(creditNotes);
    }
  }

  public record AppliedPayment(
      String complement,
      LocalDateTime date,
      int installment,
      BigDecimal previousBalance,
      BigDecimal paid,
      BigDecimal remainingBalance) {}

  /**
   * An egreso related to the invoice. It only lowers the balance when the payments show that they
   * already took it into account.
   */
  public record CreditNote(
      String uuid, LocalDateTime date, String currency, BigDecimal total) {}

  /**
   * @param invoice the UUID of the invoice, whether or not it is in the folder
   * @param complement the UUID of the payment complement, or {@code null} if it is about several
   */
  public record MonthFinding(
      MonthCode code, String invoice, String complement, String expected, String found) {
    public MonthFinding {
      Objects.requireNonNull(code, "code");
      Objects.requireNonNull(invoice, "invoice");
    }

    Map<String, String> values() {
      Map<String, String> values = new TreeMap<>();
      values.put("{factura}", invoice);
      values.put("{complemento}", complement);
      values.put("{esperado}", expected);
      values.put("{encontrado}", found);
      return values;
    }
  }

  /** An amount with at least two decimals and no other trailing zeros. */
  public static String amount(BigDecimal value) {
    BigDecimal stripped = value.stripTrailingZeros();
    return stripped.setScale(Math.max(2, stripped.scale())).toPlainString();
  }
}
