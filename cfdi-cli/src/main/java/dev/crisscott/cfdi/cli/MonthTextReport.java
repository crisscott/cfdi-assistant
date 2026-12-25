package dev.crisscott.cfdi.cli;

import static dev.crisscott.cfdi.month.MonthReview.amount;

import dev.crisscott.cfdi.month.MonthMessages;
import dev.crisscott.cfdi.month.MonthReview;
import dev.crisscott.cfdi.month.MonthReview.AppliedPayment;
import dev.crisscott.cfdi.month.MonthReview.CreditNote;
import dev.crisscott.cfdi.month.MonthReview.Group;
import dev.crisscott.cfdi.month.MonthReview.MonthFinding;
import dev.crisscott.cfdi.month.MonthReview.NotReviewed;
import dev.crisscott.cfdi.month.MonthReview.Pending;
import dev.crisscott.cfdi.month.MonthReview.Replaced;
import dev.crisscott.cfdi.month.MonthReview.WithoutUuid;

/** The month review as plain text for a terminal. */
final class MonthTextReport {

  private MonthTextReport() {}

  static String write(MonthReview review, Texts texts) {
    StringBuilder text = new StringBuilder();
    line(text, 0, texts.get("month.title", review.month().toString(), review.taxpayer()));
    line(
        text,
        0,
        texts.get(
            "month.files",
            review.files(),
            review.reviewed(),
            review.copies(),
            review.notReviewed().size()));
    group(text, texts, "month.issued", review.issued());
    group(text, texts, "month.received", review.received());

    text.append('\n');
    line(text, 0, texts.get("month.findings", review.findings().size()));
    for (MonthFinding finding : review.findings()) {
      line(
          text,
          1,
          "["
              + texts.get("severity." + finding.code().severity().jsonValue())
              + "] "
              + finding.code().code());
      line(text, 2, MonthMessages.message(finding, texts.language()));
      line(
          text,
          2,
          texts.get("reference") + ": " + MonthMessages.reference(finding.code(), texts.language()));
    }
    if (!review.replaced().isEmpty()) {
      text.append('\n');
      line(text, 0, texts.get("month.replaced"));
      for (Replaced document : review.replaced()) {
        line(text, 1, texts.get("month.replacedBy", document.uuid(), document.by()));
        for (String complement : document.complements()) {
          line(text, 2, texts.get("month.replacedCited", complement));
        }
      }
    }
    if (!review.withoutUuid().isEmpty()) {
      text.append('\n');
      line(text, 0, texts.get("month.withoutUuid"));
      for (WithoutUuid document : review.withoutUuid()) {
        line(text, 1, texts.get("month.withoutUuidItem", document.document(), document.complement()));
      }
    }
    if (!review.notReviewed().isEmpty()) {
      text.append('\n');
      line(text, 0, texts.get("month.notReviewed"));
      for (NotReviewed file : review.notReviewed()) {
        line(text, 1, file.file() + ": " + MonthMessages.reason(file.reason(), texts.language()));
      }
    }
    text.append('\n');
    MonthMessages.warnings(texts.language()).forEach(warning -> line(text, 0, warning));
    return text.toString();
  }

  private static void group(StringBuilder text, Texts texts, String title, Group group) {
    text.append('\n');
    line(
        text,
        0,
        texts.get(title)
            + ": "
            + texts.get(
                "month.group", group.invoices(), group.settled(), group.pending().size()));
    group
        .balances()
        .forEach(
            (currency, balance) ->
                line(text, 1, texts.get("month.balance", amount(balance), currency)));
    for (Pending invoice : group.pending()) {
      text.append('\n');
      line(text, 1, invoice.date().toLocalDate() + "  " + invoice.uuid());
      line(text, 2, invoice.counterpartRfc() + "  " + invoice.counterpartName());
      line(
          text,
          2,
          texts.get(
              "month.amounts",
              amount(invoice.total()),
              amount(invoice.balance()),
              invoice.currency()));
      if (invoice.payments().isEmpty()) {
        line(text, 2, texts.get("month.noComplement"));
      }
      for (AppliedPayment payment : invoice.payments()) {
        line(
            text,
            2,
            texts.get(
                "month.payment",
                payment.installment(),
                payment.date().toLocalDate().toString(),
                amount(payment.paid()),
                payment.complement()));
      }
      if (invoice.missingComplements()) {
        line(text, 2, texts.get("month.missing"));
      }
      for (CreditNote note : invoice.creditNotes()) {
        line(
            text,
            2,
            texts.get("month.creditNote", amount(note.total()), note.currency(), note.uuid()));
      }
    }
  }

  private static void line(StringBuilder text, int indent, String content) {
    text.append("  ".repeat(indent)).append(content).append('\n');
  }
}
