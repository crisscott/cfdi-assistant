package dev.crisscott.cfdi.month;

import dev.crisscott.cfdi.month.InvoiceFiles.InvoiceFile;
import dev.crisscott.cfdi.month.MonthDocument.Party;
import dev.crisscott.cfdi.month.MonthDocument.Payment;
import dev.crisscott.cfdi.month.MonthDocument.Relation;
import dev.crisscott.cfdi.month.MonthReview.AppliedPayment;
import dev.crisscott.cfdi.month.MonthReview.CreditNote;
import dev.crisscott.cfdi.month.MonthReview.Group;
import dev.crisscott.cfdi.month.MonthReview.MonthFinding;
import dev.crisscott.cfdi.month.MonthReview.NotReviewed;
import dev.crisscott.cfdi.month.MonthReview.Pending;
import dev.crisscott.cfdi.month.MonthReview.Reason;
import dev.crisscott.cfdi.month.MonthReview.Replaced;
import dev.crisscott.cfdi.month.MonthReview.WithoutUuid;
import dev.crisscott.cfdi.month.MonthReviewException.Problem;
import dev.crisscott.cfdi.xml.ReadOptions;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Matches the PPD invoices of a folder with their payment complements, as they were at the end of a
 * month (spec 027). Deterministic, read-only and offline: it cannot know whether a CFDI was
 * cancelled.
 */
public final class MonthReviewer {

  /** RFCs shared by many people (público en general and foreign residents). */
  private static final Set<String> GENERIC_RFCS = Set.of("XAXX010101000", "XEXX010101000");

  /** {@code TipoRelacion}: sustitución de los CFDI previos. */
  private static final String REPLACES = "04";

  private static final Comparator<MonthDocument> BY_DATE =
      Comparator.comparing(MonthDocument::date).thenComparing(MonthDocument::uuid);

  /** A payment of an invoice and the complement that reports it. */
  private record Applied(String complement, Payment payment) {}

  private static final Comparator<Applied> BY_INSTALLMENT =
      Comparator.comparingInt((Applied a) -> a.payment().installment())
          .thenComparing(a -> a.payment().date())
          .thenComparing(Applied::complement)
          .thenComparing(a -> a.payment().previousBalance(), Comparator.reverseOrder())
          .thenComparing(a -> a.payment().paid());

  /** Errors first, so a cut list never hides them behind warnings. */
  private static final Comparator<MonthFinding> FINDING_ORDER =
      Comparator.comparing((MonthFinding finding) -> finding.code().severity())
          .thenComparing(MonthFinding::code)
          .thenComparing(MonthFinding::invoice)
          .thenComparing(MonthFinding::complement, Comparator.nullsFirst(Comparator.naturalOrder()))
          .thenComparing(MonthFinding::found, Comparator.nullsFirst(Comparator.naturalOrder()));

  /**
   * @param folder where the XML files are; subfolders are not read
   * @param rfc the taxpayer, or {@code null} to use the only RFC present in every CFDI
   * @throws IOException if the folder cannot be read; a single unreadable file is only reported
   */
  public MonthReview review(Path folder, YearMonth month, String rfc)
      throws IOException, MonthReviewException {
    List<InvoiceFile> files = InvoiceFiles.list(folder);
    if (files.isEmpty()) {
      throw new MonthReviewException(Problem.NO_FILES, List.of());
    }
    List<NotReviewed> notReviewed = new ArrayList<>();
    Map<String, MonthDocument> byFile = read(files, notReviewed);
    Set<String> conflicting = leaveOutConflictingCopies(byFile, notReviewed);

    Map<String, MonthDocument> documents = new HashMap<>();
    byFile.values().forEach(document -> documents.put(document.uuid(), document));
    if (documents.isEmpty()) {
      throw new MonthReviewException(Problem.NOTHING_USABLE, notReviewed);
    }

    String taxpayer = taxpayer(documents.values(), rfc);
    byFile
        .entrySet()
        .removeIf(
            entry -> {
              boolean remove = !entry.getValue().involves(taxpayer);
              if (remove) {
                notReviewed.add(new NotReviewed(entry.getKey(), Reason.OTHER_TAXPAYER));
              }
              return remove;
            });
    documents.values().removeIf(document -> !document.involves(taxpayer));
    int copies = byFile.size() - documents.size();
    notReviewed.sort(Comparator.comparing(NotReviewed::file));
    return new Matching(month, taxpayer, documents, conflicting)
        .review(files.size(), copies, notReviewed);
  }

  private static Map<String, MonthDocument> read(
      List<InvoiceFile> files, List<NotReviewed> notReviewed) {
    MonthDocumentReader reader = new MonthDocumentReader();
    Map<String, MonthDocument> documents = new TreeMap<>();
    for (InvoiceFile file : files) {
      byte[] xml;
      try (InputStream in = Files.newInputStream(file.path())) {
        // One byte over the limit is enough to know the file is too large.
        xml = in.readNBytes((int) ReadOptions.DEFAULT_MAX_BYTES + 1);
      } catch (IOException e) {
        notReviewed.add(new NotReviewed(file.name(), Reason.UNREADABLE));
        continue;
      }
      switch (reader.read(xml)) {
        case MonthDocumentReader.Usable usable -> documents.put(file.name(), usable.document());
        case MonthDocumentReader.Unusable unusable ->
            notReviewed.add(new NotReviewed(file.name(), unusable.reason()));
      }
    }
    return documents;
  }

  /**
   * Removes the files that share a UUID but say different things: there is no way to know which one
   * is right.
   */
  private static Set<String> leaveOutConflictingCopies(
      Map<String, MonthDocument> byFile, List<NotReviewed> notReviewed) {
    Map<String, MonthDocument> first = new HashMap<>();
    Set<String> conflicting = new HashSet<>();
    for (MonthDocument document : byFile.values()) {
      MonthDocument other = first.putIfAbsent(document.uuid(), document);
      if (other != null && !other.equals(document)) {
        conflicting.add(document.uuid());
      }
    }
    byFile
        .entrySet()
        .removeIf(
            entry -> {
              boolean remove = conflicting.contains(entry.getValue().uuid());
              if (remove) {
                notReviewed.add(new NotReviewed(entry.getKey(), Reason.CONFLICTING_COPY));
              }
              return remove;
            });
    return conflicting;
  }

  private static String taxpayer(Collection<MonthDocument> documents, String rfc)
      throws MonthReviewException {
    if (rfc != null && !rfc.isBlank()) {
      String given = rfc.strip().toUpperCase(Locale.ROOT);
      if (documents.stream().noneMatch(document -> document.involves(given))) {
        throw new MonthReviewException(Problem.TAXPAYER_NOT_FOUND, List.of());
      }
      return given;
    }
    Set<String> candidates = null;
    for (MonthDocument document : documents) {
      Set<String> parties =
          new HashSet<>(List.of(document.issuer().rfc(), document.receiver().rfc()));
      parties.removeAll(GENERIC_RFCS);
      if (candidates == null) {
        candidates = parties;
      } else {
        candidates.retainAll(parties);
      }
    }
    if (candidates == null || candidates.size() != 1) {
      throw new MonthReviewException(Problem.AMBIGUOUS_TAXPAYER, List.of());
    }
    return candidates.iterator().next();
  }

  /** The comparison itself, over CFDIs already read, without copies and of one taxpayer. */
  private static final class Matching {

    private final YearMonth month;
    private final String taxpayer;
    private final Map<String, MonthDocument> documents;
    private final Set<String> conflicting;
    private final Map<String, String> replacedBy = new HashMap<>();
    private final Map<String, Set<String>> citingReplaced = new HashMap<>();
    private final Map<String, List<Applied>> payments = new HashMap<>();
    private final Map<String, List<CreditNote>> creditNotes = new HashMap<>();
    private final Set<WithoutUuid> withoutUuid = new HashSet<>();
    private final Set<MonthFinding> findings = new HashSet<>();

    Matching(
        YearMonth month,
        String taxpayer,
        Map<String, MonthDocument> documents,
        Set<String> conflicting) {
      this.month = month;
      this.taxpayer = taxpayer;
      this.documents = documents;
      this.conflicting = conflicting;
    }

    MonthReview review(int files, int copies, List<NotReviewed> notReviewed) {
      List<MonthDocument> ordered = documents.values().stream().sorted(BY_DATE).toList();
      ordered.forEach(this::findReplaced);
      List<MonthDocument> current =
          ordered.stream().filter(document -> !replacedBy.containsKey(document.uuid())).toList();
      current.forEach(this::collectPayments);
      current.forEach(this::collectCreditNotes);

      List<MonthDocument> invoices = current.stream().filter(this::isOpenInvoice).toList();
      Group issued =
          group(invoices.stream().filter(i -> taxpayer.equals(i.issuer().rfc())).toList(), true);
      Group received =
          group(invoices.stream().filter(i -> !taxpayer.equals(i.issuer().rfc())).toList(), false);

      return new MonthReview(
          month,
          taxpayer,
          files,
          documents.size(),
          copies,
          notReviewed,
          replacedBy.entrySet().stream()
              .map(
                  entry ->
                      new Replaced(
                          entry.getKey(),
                          entry.getValue(),
                          citingReplaced.getOrDefault(entry.getKey(), Set.of()).stream()
                              .sorted()
                              .toList()))
              .sorted(Comparator.comparing(Replaced::uuid))
              .toList(),
          withoutUuid.stream()
              .sorted(
                  Comparator.comparing(WithoutUuid::complement)
                      .thenComparing(WithoutUuid::document))
              .toList(),
          issued,
          received,
          findings.stream().sorted(FINDING_ORDER).toList());
    }

    /**
     * Whatever the date of the replacement, the original must no longer be used. In date order, so
     * the last replacement wins; a relation that would close a circle is ignored.
     */
    private void findReplaced(MonthDocument document) {
      for (Relation relation : document.relations()) {
        MonthDocument original = documents.get(relation.uuid());
        if (REPLACES.equals(relation.type())
            && original != null
            && !isReplacedBy(document.uuid(), original.uuid())
            && original.issuer().rfc().equals(document.issuer().rfc())) {
          replacedBy.put(original.uuid(), document.uuid());
        }
      }
    }

    /** Whether {@code uuid} is {@code other}, or was replaced by it directly or through others. */
    private boolean isReplacedBy(String uuid, String other) {
      String current = uuid;
      while (current != null && !current.equals(other)) {
        current = replacedBy.get(current);
      }
      return current != null;
    }

    private void collectPayments(MonthDocument complement) {
      for (Payment payment : complement.payments()) {
        YearMonth paidIn = YearMonth.from(payment.date());
        if (paidIn.isAfter(month)) {
          continue;
        }
        String cited = payment.document();
        if (!MonthDocumentReader.isUuid(cited)) {
          if (paidIn.equals(month)) {
            withoutUuid.add(new WithoutUuid(complement.uuid(), cited));
          }
        } else if (replacedBy.containsKey(cited)) {
          citingReplaced.computeIfAbsent(cited, key -> new HashSet<>()).add(complement.uuid());
        } else if (documents.containsKey(cited)) {
          payments
              .computeIfAbsent(cited, key -> new ArrayList<>())
              .add(new Applied(complement.uuid(), payment));
        } else if (paidIn.equals(month) && !conflicting.contains(cited)) {
          findings.add(
              new MonthFinding(MonthCode.MES_001, cited, complement.uuid(), null, cited));
        }
      }
    }

    private void collectCreditNotes(MonthDocument document) {
      if (!"E".equals(document.type()) || YearMonth.from(document.date()).isAfter(month)) {
        return;
      }
      document.relations().stream()
          .filter(relation -> !REPLACES.equals(relation.type()))
          .map(Relation::uuid)
          .distinct()
          .forEach(
              invoice ->
                  creditNotes
                      .computeIfAbsent(invoice, key -> new ArrayList<>())
                      .add(
                          new CreditNote(
                              document.uuid(),
                              document.date(),
                              document.currency(),
                              document.total())));
    }

    private boolean isOpenInvoice(MonthDocument document) {
      return "I".equals(document.type())
          && "PPD".equals(document.paymentMethod())
          && !YearMonth.from(document.date()).isAfter(month);
    }

    private Group group(List<MonthDocument> invoices, boolean issued) {
      List<Pending> pending = new ArrayList<>();
      TreeMap<String, BigDecimal> balances = new TreeMap<>();
      for (MonthDocument invoice : invoices) {
        Pending state = state(invoice, issued ? invoice.receiver() : invoice.issuer());
        if (state.balance().signum() > 0) {
          pending.add(state);
          balances.merge(state.currency(), state.balance(), BigDecimal::add);
        }
      }
      return new Group(invoices.size(), invoices.size() - pending.size(), balances, pending);
    }

    private Pending state(MonthDocument invoice, Party counterpart) {
      List<Applied> all =
          payments.getOrDefault(invoice.uuid(), List.of()).stream().sorted(BY_INSTALLMENT).toList();
      List<Applied> applied =
          all.stream().filter(a -> a.payment().currency().equals(invoice.currency())).toList();

      BigDecimal opening = invoice.total();
      boolean missing = false;
      int expected = 1;
      for (Applied a : all) {
        missing |= a.payment().installment() > expected;
        expected = a.payment().installment() + 1;
      }
      if (!applied.isEmpty() && all.getFirst().payment().installment() > 1) {
        opening = applied.getFirst().payment().previousBalance();
      }
      List<CreditNote> notes = creditNotes.getOrDefault(invoice.uuid(), List.of());
      List<MonthFinding> mismatches = new ArrayList<>();
      opening = opening.subtract(checkInstallments(invoice, applied, notes, mismatches));
      BigDecimal paid =
          applied.stream().map(a -> a.payment().paid()).reduce(BigDecimal.ZERO, BigDecimal::add);
      BigDecimal balance = opening.subtract(paid).max(BigDecimal.ZERO);

      boolean paidThisMonth =
          all.stream().anyMatch(a -> YearMonth.from(a.payment().date()).equals(month));
      if (balance.signum() > 0 || paidThisMonth) {
        checkCurrencies(invoice, all);
        findings.addAll(mismatches);
        if (paid.compareTo(opening) > 0) {
          findings.add(
              new MonthFinding(
                  MonthCode.MES_004,
                  invoice.uuid(),
                  null,
                  MonthReview.amount(opening),
                  MonthReview.amount(paid)));
        }
      }
      return new Pending(
          invoice.uuid(),
          invoice.date(),
          counterpart.rfc(),
          counterpart.name(),
          invoice.currency(),
          invoice.total(),
          balance,
          missing,
          applied.stream().map(Matching::applied).toList(),
          notes);
    }

    private void checkCurrencies(MonthDocument invoice, List<Applied> all) {
      for (Applied a : all) {
        if (!a.payment().currency().equals(invoice.currency())) {
          findings.add(
              new MonthFinding(
                  MonthCode.MES_005,
                  invoice.uuid(),
                  a.complement(),
                  invoice.currency(),
                  a.payment().currency()));
        }
      }
    }

    /**
     * Compares each installment with the one before it. After a repeated number the order is no
     * longer known, so the comparison stops there; a gap only skips one comparison.
     *
     * <p>A previous balance lower than expected is fine when earlier credit notes explain it.
     *
     * @return how much of the credit notes the payments already took into account
     */
    private static BigDecimal checkInstallments(
        MonthDocument invoice,
        List<Applied> applied,
        List<CreditNote> notes,
        List<MonthFinding> mismatches) {
      BigDecimal credited = BigDecimal.ZERO;
      boolean comparing = true;
      Payment previous = null;
      for (Applied a : applied) {
        Payment payment = a.payment();
        if (previous != null && payment.installment() == previous.installment()) {
          comparing = false;
          mismatches.add(
              new MonthFinding(
                  MonthCode.MES_003,
                  invoice.uuid(),
                  a.complement(),
                  null,
                  String.valueOf(payment.installment())));
        }
        BigDecimal expected = null;
        if (payment.installment() == 1) {
          expected = invoice.total();
        } else if (previous != null && payment.installment() == previous.installment() + 1) {
          expected = previous.remainingBalance();
        }
        if (comparing && expected != null && expected.compareTo(payment.previousBalance()) != 0) {
          BigDecimal difference = expected.subtract(payment.previousBalance());
          BigDecimal available =
              notes.stream()
                  .filter(note -> note.currency().equals(invoice.currency()))
                  .filter(note -> !note.date().isAfter(payment.date()))
                  .map(CreditNote::total)
                  .reduce(BigDecimal.ZERO, BigDecimal::add)
                  .subtract(credited);
          if (difference.signum() > 0 && difference.compareTo(available) <= 0) {
            credited = credited.add(difference);
          } else {
            mismatches.add(
                new MonthFinding(
                    MonthCode.MES_002,
                    invoice.uuid(),
                    a.complement(),
                    MonthReview.amount(expected),
                    MonthReview.amount(payment.previousBalance())));
          }
        }
        previous = payment;
      }
      return credited;
    }

    private static AppliedPayment applied(Applied a) {
      Payment payment = a.payment();
      return new AppliedPayment(
          a.complement(),
          payment.date(),
          payment.installment(),
          payment.previousBalance(),
          payment.paid(),
          payment.remainingBalance());
    }
  }
}
