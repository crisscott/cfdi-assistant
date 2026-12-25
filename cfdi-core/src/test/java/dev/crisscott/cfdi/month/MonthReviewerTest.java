package dev.crisscott.cfdi.month;

import static dev.crisscott.cfdi.fixtures.MonthCfdis.TAXPAYER;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.bytes;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.creditNote;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.invoice;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.parties;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.payment;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.received;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.replacing;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.uuid;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.with;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.fixtures.MonthCfdis;
import dev.crisscott.cfdi.fixtures.MonthCfdis.Docto;
import dev.crisscott.cfdi.month.MonthReview.MonthFinding;
import dev.crisscott.cfdi.month.MonthReview.NotReviewed;
import dev.crisscott.cfdi.month.MonthReview.Pending;
import dev.crisscott.cfdi.month.MonthReview.Reason;
import dev.crisscott.cfdi.month.MonthReview.Replaced;
import dev.crisscott.cfdi.month.MonthReview.WithoutUuid;
import dev.crisscott.cfdi.month.MonthReviewException.Problem;
import dev.crisscott.cfdi.report.Language;
import dev.crisscott.cfdi.xml.ReadOptions;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;

class MonthReviewerTest {

  private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);

  @TempDir Path dir;

  private int written;

  private void write(Document... documents) throws IOException {
    for (Document document : documents) {
      Files.write(dir.resolve("f%03d.xml".formatted(++written)), bytes(document));
    }
  }

  private MonthReview review(YearMonth month) throws Exception {
    return new MonthReviewer().review(dir, month, TAXPAYER);
  }

  private MonthReview november(Document... documents) throws Exception {
    write(documents);
    return review(NOVEMBER);
  }

  private static Pending onlyPending(MonthReview review) {
    assertThat(review.issued().pending()).hasSize(1);
    return review.issued().pending().getFirst();
  }

  // Balances

  @Test
  void anInvoiceWithoutComplementsOwesItsTotal() throws Exception {
    MonthReview review = november(invoice(1, "2026-11-05", "1160.00"));

    Pending pending = onlyPending(review);
    assertThat(pending.balance()).isEqualByComparingTo("1160.00");
    assertThat(pending.payments()).isEmpty();
    assertThat(pending.missingComplements()).isFalse();
    assertThat(review.findings()).isEmpty();
    assertThat(review.hasErrors()).isFalse();
  }

  @Test
  void theExampleFolderSeparatesIssuedAndReceived() throws Exception {
    MonthReview review = november(MonthCfdis.example().toArray(Document[]::new));

    assertThat(review.issued().invoices()).isEqualTo(2);
    assertThat(review.issued().settled()).isEqualTo(1);
    Pending pending = onlyPending(review);
    assertThat(pending.uuid()).isEqualTo(uuid(1));
    assertThat(pending.balance()).isEqualByComparingTo("660.00");
    assertThat(pending.counterpartRfc()).isEqualTo(MonthCfdis.CUSTOMER);
    assertThat(pending.payments()).singleElement().satisfies(p -> {
      assertThat(p.complement()).isEqualTo(uuid(2));
      assertThat(p.paid()).isEqualByComparingTo("500.00");
    });
    assertThat(review.received().invoices()).isEqualTo(1);
    assertThat(review.received().pending()).singleElement()
        .satisfies(p -> assertThat(p.counterpartRfc()).isEqualTo(MonthCfdis.CUSTOMER));
    assertThat(review.received().balances()).containsEntry("MXN", new BigDecimal("348.00"));
    assertThat(review.findings()).isEmpty();
  }

  @Test
  void onlyWhatHappenedUntilTheEndOfTheMonthCounts() throws Exception {
    write(
        invoice(1, "2026-11-30", "1160.00"),
        payment(2, "2026-12-01", Docto.of(uuid(1), 1, "1160.00", "1160.00", "0.00")),
        invoice(3, "2026-12-01", "50.00"));

    assertThat(onlyPending(review(NOVEMBER)).balance()).isEqualByComparingTo("1160.00");
    MonthReview december = review(NOVEMBER.plusMonths(1));
    assertThat(december.issued().settled()).isEqualTo(1);
    assertThat(onlyPending(december).uuid()).isEqualTo(uuid(3));
    assertThat(review(NOVEMBER.minusMonths(1)).issued().invoices()).isZero();
  }

  @Test
  void balancesAreKeptByCurrency() throws Exception {
    Document dollars = with(with(invoice(2, "2026-11-06", "100.00"), "Moneda", "USD"), "TipoCambio", "18");

    MonthReview review =
        november(invoice(1, "2026-11-05", "10.10"), dollars, invoice(3, "2026-11-07", "0.20"));

    assertThat(review.issued().balances()).hasToString("{MXN=10.30, USD=100.00}");
  }

  @Test
  void aPueInvoiceIsNotReviewedAgainstPayments() throws Exception {
    MonthReview review =
        november(
            with(invoice(1, "2026-11-05", "10.00"), "MetodoPago", "PUE"),
            payment(2, "2026-11-20", Docto.of(uuid(1), 1, "99.00", "99.00", "0.00")));

    assertThat(review.issued().invoices()).isZero();
    assertThat(review.findings()).isEmpty();
  }

  @Test
  void aCreditNoteIsShownButNotSubtracted() throws Exception {
    MonthReview review =
        november(invoice(1, "2026-11-05", "1160.00"), creditNote(2, "2026-11-10", uuid(1)));

    Pending pending = onlyPending(review);
    assertThat(pending.balance()).isEqualByComparingTo("1160.00");
    assertThat(pending.creditNotes()).extracting(MonthReview.CreditNote::uuid).containsExactly(uuid(2));
  }

  @Test
  void aCreditNoteThatThePaymentsAlreadyReflectIsNotAnError() throws Exception {
    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1160.00"),
            payment(2, "2026-11-10", Docto.of(uuid(1), 1, "1160.00", "500.00", "660.00")),
            creditNote(3, "2026-11-12", uuid(1)),
            payment(4, "2026-11-20", Docto.of(uuid(1), 2, "544.00", "544.00", "0.00")));

    assertThat(review.findings()).isEmpty();
    assertThat(review.issued().settled()).isEqualTo(1);
  }

  @Test
  void aCreditNoteDoesNotExplainABiggerOrEarlierDifference() throws Exception {
    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1160.00"),
            payment(2, "2026-11-10", Docto.of(uuid(1), 1, "1044.00", "500.00", "544.00")),
            creditNote(3, "2026-11-12", uuid(1)),
            payment(4, "2026-11-20", Docto.of(uuid(1), 2, "400.00", "100.00", "300.00")));

    assertThat(review.findings())
        .extracting(MonthFinding::code, MonthFinding::complement)
        .containsExactly(
            tuple(MonthCode.MES_002, uuid(2)), tuple(MonthCode.MES_002, uuid(4)));
    assertThat(onlyPending(review).balance()).isEqualByComparingTo("560.00");
  }

  @Test
  void withoutTheFirstInstallmentTheBalanceStartsFromTheOnePresent() throws Exception {
    MonthReview review =
        november(
            invoice(1, "2026-10-05", "1000.00"),
            payment(2, "2026-11-20", Docto.of(uuid(1), 2, "700.00", "200.00", "500.00")));

    Pending pending = onlyPending(review);
    assertThat(pending.balance()).isEqualByComparingTo("500.00");
    assertThat(pending.missingComplements()).isTrue();
    assertThat(review.findings()).isEmpty();
  }

  @Test
  void aGapBetweenInstallmentsIsToldButNotAnError() throws Exception {
    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1000.00"),
            payment(2, "2026-11-10", Docto.of(uuid(1), 1, "1000.00", "100.00", "900.00")),
            payment(3, "2026-11-20", Docto.of(uuid(1), 3, "700.00", "100.00", "600.00")));

    assertThat(onlyPending(review).missingComplements()).isTrue();
    assertThat(onlyPending(review).balance()).isEqualByComparingTo("800.00");
    assertThat(review.findings()).isEmpty();
  }

  // Replacements and copies

  @Test
  void aReplacedInvoiceDoesNotCountEvenIfItsReplacementIsLater() throws Exception {
    write(
        invoice(1, "2026-11-05", "1160.00"),
        payment(2, "2026-11-20", Docto.of(uuid(1), 1, "1160.00", "500.00", "660.00")),
        replacing(invoice(3, "2026-12-02", "1200.00"), uuid(1)));

    MonthReview review = review(NOVEMBER);
    assertThat(review.issued().invoices()).isZero();
    assertThat(review.replaced())
        .containsExactly(new Replaced(uuid(1), uuid(3), List.of(uuid(2))));
    assertThat(review.findings()).isEmpty();
    assertThat(onlyPending(review(NOVEMBER.plusMonths(1))).uuid()).isEqualTo(uuid(3));
  }

  @Test
  void aReplacedComplementIsNotSubtractedTwice() throws Exception {
    Docto docto = Docto.of(uuid(1), 1, "1160.00", "500.00", "660.00");

    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1160.00"),
            payment(2, "2026-11-20", docto),
            replacing(payment(3, "2026-11-21", docto), uuid(2)));

    assertThat(onlyPending(review).balance()).isEqualByComparingTo("660.00");
    assertThat(review.findings()).isEmpty();
  }

  @Test
  void aReplacementIsHonoredWhateverItsDate() throws Exception {
    write(
        invoice(9, "2026-11-05", "1160.00"),
        replacing(invoice(1, "2026-11-05", "1160.00"), uuid(9)),
        invoice(8, "2026-11-20", "50.00"),
        replacing(invoice(2, "2026-11-10", "50.00"), uuid(8)));

    MonthReview review = review(NOVEMBER);

    assertThat(review.replaced()).extracting(Replaced::uuid).containsExactly(uuid(8), uuid(9));
    assertThat(review.issued().pending()).extracting(Pending::uuid).containsExactly(uuid(1), uuid(2));
  }

  @Test
  void invoicesThatReplaceEachOtherDoNotBothDisappear() throws Exception {
    MonthReview review =
        november(
            replacing(invoice(1, "2026-11-05", "10.00"), uuid(2)),
            replacing(invoice(2, "2026-11-06", "10.00"), uuid(1)),
            replacing(invoice(3, "2026-11-07", "30.00"), uuid(3)));

    assertThat(review.replaced()).hasSize(1);
    assertThat(review.issued().invoices()).isEqualTo(2);
  }

  @Test
  void anotherIssuerCannotReplaceAnInvoice() throws Exception {
    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1160.00"),
            replacing(received(invoice(2, "2026-11-06", "1.00")), uuid(1)));

    assertThat(review.replaced()).isEmpty();
    assertThat(onlyPending(review).uuid()).isEqualTo(uuid(1));
  }

  @Test
  void aCopyCountsOnce() throws Exception {
    Docto docto = Docto.of(uuid(1), 1, "1160.00", "500.00", "660.00");

    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1160.00"),
            payment(2, "2026-11-20", docto),
            payment(2, "2026-11-20", docto));

    assertThat(onlyPending(review).balance()).isEqualByComparingTo("660.00");
    assertThat(review.files()).isEqualTo(3);
    assertThat(review.reviewed()).isEqualTo(2);
    assertThat(review.copies()).isEqualTo(1);
  }

  @Test
  void copiesThatDisagreeAreBothLeftOut() throws Exception {
    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1160.00"),
            invoice(1, "2026-11-05", "9999.00"),
            payment(2, "2026-11-20", Docto.of(uuid(1), 1, "1160.00", "500.00", "660.00")));

    assertThat(review.issued().invoices()).isZero();
    assertThat(review.notReviewed())
        .containsExactly(
            new NotReviewed("f001.xml", Reason.CONFLICTING_COPY),
            new NotReviewed("f002.xml", Reason.CONFLICTING_COPY));
    assertThat(review.findings()).as("the invoice is in the folder").isEmpty();
  }

  // Files and taxpayer

  @Test
  void unusableFilesDoNotStopTheReview() throws Exception {
    write(invoice(1, "2026-11-05", "1160.00"));
    Files.write(dir.resolve("a-truncado.xml"), Fixture.XML_001_TRUNCADO.bytes());
    Files.write(dir.resolve("b-entidad.xml"), Fixture.XML_003_ENTIDAD_EXTERNA.bytes());
    Files.write(dir.resolve("c-esquema.xml"), Fixture.XSD_001_SIN_RECEPTOR.bytes());
    Files.write(dir.resolve("d-sin-timbre.xml"), Fixture.INGRESO_VALIDO.bytes());
    Files.writeString(dir.resolve("e-otro.xml"), "<notas/>");
    Files.write(dir.resolve("g-grande.xml"), new byte[(int) ReadOptions.DEFAULT_MAX_BYTES + 10]);
    Files.write(
        dir.resolve("h-ajena.xml"),
        bytes(parties(invoice(9, "2026-11-05", "5.00"), MonthCfdis.CUSTOMER, "XAXX010101000")));
    Files.writeString(dir.resolve("notas.txt"), "x");

    MonthReview review = review(NOVEMBER);

    assertThat(review.notReviewed())
        .containsExactly(
            new NotReviewed("a-truncado.xml", Reason.NOT_XML),
            new NotReviewed("b-entidad.xml", Reason.NOT_XML),
            new NotReviewed("c-esquema.xml", Reason.BAD_SCHEMA),
            new NotReviewed("d-sin-timbre.xml", Reason.NO_STAMP),
            new NotReviewed("e-otro.xml", Reason.NOT_CFDI_40),
            new NotReviewed("g-grande.xml", Reason.TOO_LARGE),
            new NotReviewed("h-ajena.xml", Reason.OTHER_TAXPAYER));
    assertThat(review.files())
        .isEqualTo(review.reviewed() + review.copies() + review.notReviewed().size())
        .isEqualTo(8);
  }

  @Test
  void theTaxpayerIsDeducedOnlyWhenThereIsOneCandidate() throws Exception {
    write(invoice(1, "2026-11-05", "10.00"));
    assertProblem(null, Problem.AMBIGUOUS_TAXPAYER);

    write(parties(invoice(2, "2026-11-06", "10.00"), TAXPAYER, "XAXX010101000"));
    assertThat(new MonthReviewer().review(dir, NOVEMBER, null).taxpayer()).isEqualTo(TAXPAYER);
    assertThat(new MonthReviewer().review(dir, NOVEMBER, " eku9003173c9 ").taxpayer())
        .isEqualTo(TAXPAYER);
    assertProblem("CACX7605101P8", Problem.TAXPAYER_NOT_FOUND);
  }

  @Test
  void withNothingToReviewItSaysWhy() throws Exception {
    assertProblem(null, Problem.NO_FILES);

    Files.writeString(dir.resolve("otro.xml"), "<notas/>");
    assertThatThrownBy(() -> new MonthReviewer().review(dir, NOVEMBER, null))
        .isInstanceOfSatisfying(
            MonthReviewException.class,
            e ->
                assertThat(MonthMessages.error(e, Language.ES))
                    .isEqualTo(
                        "Ningún archivo de la carpeta se pudo revisar: otro.xml (no es un CFDI 4.0)"));
  }

  private void assertProblem(String rfc, Problem problem) {
    assertThatThrownBy(() -> new MonthReviewer().review(dir, NOVEMBER, rfc))
        .isInstanceOfSatisfying(
            MonthReviewException.class, e -> assertThat(e.problem()).isEqualTo(problem));
  }

  // Findings

  @Test
  void mes001APaymentOfAnInvoiceThatIsNotInTheFolder() throws Exception {
    MonthReview review =
        november(payment(2, "2026-11-20", Docto.of(uuid(1), 1, "10.00", "10.00", "0.00")));

    assertThat(review.findings())
        .containsExactly(new MonthFinding(MonthCode.MES_001, uuid(1), uuid(2), null, uuid(1)));
    assertThat(review.hasErrors()).isFalse();
    assertThat(review(NOVEMBER.plusMonths(1)).findings()).as("only in its own month").isEmpty();
  }

  @Test
  void mes002ThePreviousBalanceIsNotTheOneLeft() throws Exception {
    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1160.00"),
            payment(2, "2026-11-10", Docto.of(uuid(1), 1, "1160.00", "500.00", "660.00")),
            payment(3, "2026-11-20", Docto.of(uuid(1), 2, "700.00", "100.00", "600.00")));

    assertThat(review.findings())
        .containsExactly(
            new MonthFinding(MonthCode.MES_002, uuid(1), uuid(3), "660.00", "700.00"));
    assertThat(review.hasErrors()).isTrue();
  }

  @Test
  void mes002TheFirstInstallmentStartsFromTheTotal() throws Exception {
    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1160.00"),
            payment(2, "2026-11-10", Docto.of(uuid(1), 1, "1000.00", "500.00", "500.00")));

    assertThat(review.findings())
        .containsExactly(
            new MonthFinding(MonthCode.MES_002, uuid(1), uuid(2), "1160.00", "1000.00"));
  }

  @Test
  void mes003ARepeatedInstallment() throws Exception {
    Docto docto = Docto.of(uuid(1), 1, "1160.00", "500.00", "660.00");

    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1160.00"),
            payment(2, "2026-11-10", docto),
            payment(3, "2026-11-20", docto));

    assertThat(review.findings())
        .containsExactly(new MonthFinding(MonthCode.MES_003, uuid(1), uuid(3), null, "1"));
    assertThat(onlyPending(review).balance()).isEqualByComparingTo("160.00");
  }

  @Test
  void mes004PaymentsAboveTheTotal() throws Exception {
    Docto docto = Docto.of(uuid(1), 1, "1160.00", "1160.00", "0.00");

    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1160.00"),
            payment(2, "2026-11-10", docto),
            payment(3, "2026-11-20", docto));

    assertThat(review.findings())
        .extracting(MonthFinding::code, MonthFinding::expected, MonthFinding::found)
        .containsExactly(
            tuple(MonthCode.MES_003, null, "1"),
            tuple(MonthCode.MES_004, "1160.00", "2320.00"));
    assertThat(review.issued().settled()).isEqualTo(1);
    assertThat(review(NOVEMBER.plusMonths(1)).findings()).as("already closed").isEmpty();
  }

  @Test
  void mes005AnotherCurrencyIsNotSubtracted() throws Exception {
    MonthReview review =
        november(
            invoice(1, "2026-11-05", "1160.00"),
            payment(2, "2026-11-10", new Docto(uuid(1), "USD", 1, "1160.00", "60.00", "1100.00")));

    assertThat(review.findings())
        .containsExactly(new MonthFinding(MonthCode.MES_005, uuid(1), uuid(2), "MXN", "USD"));
    assertThat(onlyPending(review).balance()).isEqualByComparingTo("1160.00");
  }

  @Test
  void onePagoCanCoverSeveralInvoicesAndInstallments() throws Exception {
    MonthReview review =
        november(
            invoice(1, "2026-11-05", "100.00"),
            invoice(2, "2026-11-05", "50.00"),
            payment(
                3,
                "2026-11-10",
                Docto.of(uuid(1), 1, "100.00", "60.00", "40.00"),
                Docto.of(uuid(1), 2, "40.00", "40.00", "0.00"),
                Docto.of(uuid(2), 1, "50.00", "50.00", "0.00")));

    assertThat(review.issued().settled()).isEqualTo(2);
    assertThat(review.findings()).isEmpty();
  }

  @Test
  void anOperationNumberIsListedApart() throws Exception {
    MonthReview review =
        november(payment(2, "2026-11-10", Docto.of("123-45-678901234", 1, "10.00", "10.00", "0.00")));

    assertThat(review.withoutUuid()).containsExactly(new WithoutUuid(uuid(2), "123-45-678901234"));
    assertThat(review.findings()).isEmpty();
  }

  // Output

  @Test
  void theReportDoesNotDependOnFileNamesOrOrder() throws Exception {
    Document[] documents = MonthCfdis.example().toArray(Document[]::new);
    write(documents);
    String first = MonthReviewJson.write(review(NOVEMBER), Language.ES);
    try (var files = Files.list(dir)) {
      for (Path file : files.toList()) {
        Files.delete(file);
      }
    }
    java.util.Collections.reverse(Arrays.asList(documents));
    written = 500;
    write(documents);

    assertThat(MonthReviewJson.write(review(NOVEMBER), Language.ES)).isEqualTo(first);
  }
}
