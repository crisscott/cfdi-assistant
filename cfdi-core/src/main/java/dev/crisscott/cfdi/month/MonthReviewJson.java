package dev.crisscott.cfdi.month;

import dev.crisscott.cfdi.month.MonthReview.AppliedPayment;
import dev.crisscott.cfdi.month.MonthReview.CreditNote;
import dev.crisscott.cfdi.month.MonthReview.Group;
import dev.crisscott.cfdi.month.MonthReview.MonthFinding;
import dev.crisscott.cfdi.month.MonthReview.NotReviewed;
import dev.crisscott.cfdi.month.MonthReview.Pending;
import dev.crisscott.cfdi.month.MonthReview.Replaced;
import dev.crisscott.cfdi.month.MonthReview.WithoutUuid;
import dev.crisscott.cfdi.report.Language;
import dev.crisscott.cfdi.report.Severity;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Writes a {@link MonthReview} as the JSON documented in {@code
 * specs/027-revision-del-mes/contracts/month-review.md}. An incompatible change to this format must
 * bump {@link #SCHEMA_VERSION}, which is independent from the one of the report of a CFDI.
 */
public final class MonthReviewJson {

  public static final String SCHEMA_VERSION = "1";

  private static final JsonMapper MAPPER = JsonMapper.builder().build();

  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

  private MonthReviewJson() {}

  public static ObjectNode toTree(MonthReview review, Language language) {
    return toTree(review, language, Integer.MAX_VALUE);
  }

  /**
   * @param limit the most pending invoices (issued and received together) and the most entries of
   *     every other list; the counts and balances stay complete and {@code truncado} says so
   */
  public static ObjectNode toTree(MonthReview review, Language language, int limit) {
    int issued = review.issued().pending().size();
    int received = review.received().pending().size();
    int issuedLimit = Math.max(limit / 2, limit - received);
    int receivedLimit = limit - Math.min(issued, issuedLimit);

    ObjectNode root = MAPPER.createObjectNode();
    root.put("schemaVersion", SCHEMA_VERSION);
    root.put("idioma", language.code());
    root.put("mes", review.month().toString());
    root.put("contribuyente", review.taxpayer());
    ArrayNode warnings = root.putArray("advertencias");
    MonthMessages.warnings(language).forEach(warnings::add);
    root.putObject("archivos")
        .put("leidos", review.files())
        .put("revisados", review.reviewed())
        .put("copias", review.copies())
        .put("noRevisados", review.notReviewed().size());

    long errors =
        review.findings().stream().filter(f -> f.code().severity() == Severity.ERROR).count();
    root.putObject("totales")
        .put("errores", errors)
        .put("avisos", review.findings().size() - errors)
        .put("sustituidos", review.replaced().size())
        .put("documentosSinFolio", review.withoutUuid().size());

    ArrayNode notReviewed = root.putArray("noRevisados");
    for (NotReviewed file : first(review.notReviewed(), limit)) {
      notReviewed
          .addObject()
          .put("archivo", file.file())
          .put("motivo", MonthMessages.reason(file.reason(), language));
    }
    ArrayNode replaced = root.putArray("sustituidos");
    for (Replaced document : first(review.replaced(), limit)) {
      ArrayNode complements =
          replaced
              .addObject()
              .put("uuid", document.uuid())
              .put("sustituidoPor", document.by())
              .putArray("complementosSinAplicar");
      document.complements().forEach(complements::add);
    }
    ArrayNode withoutUuid = root.putArray("documentosSinFolio");
    for (WithoutUuid document : first(review.withoutUuid(), limit)) {
      withoutUuid
          .addObject()
          .put("complemento", document.complement())
          .put("documento", document.document());
    }
    root.set("emitidas", group(review.issued(), issuedLimit));
    root.set("recibidas", group(review.received(), receivedLimit));

    ArrayNode findings = root.putArray("hallazgos");
    for (MonthFinding finding : first(review.findings(), limit)) {
      ObjectNode node = findings.addObject();
      node.put("codigo", finding.code().code());
      node.put("severidad", finding.code().severity().jsonValue());
      node.put("factura", finding.invoice());
      putIfPresent(node, "complemento", finding.complement());
      node.put("mensaje", MonthMessages.message(finding, language));
      node.put("referencia", MonthMessages.reference(finding.code(), language));
      putIfPresent(node, "esperado", finding.expected());
      putIfPresent(node, "encontrado", finding.found());
    }
    root.put(
        "truncado",
        issued > issuedLimit
            || received > receivedLimit
            || review.notReviewed().size() > limit
            || review.replaced().size() > limit
            || review.withoutUuid().size() > limit
            || review.findings().size() > limit);
    return root;
  }

  /** The review as pretty-printed JSON. */
  public static String write(MonthReview review, Language language) {
    return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(toTree(review, language));
  }

  private static ObjectNode group(Group group, int limit) {
    ObjectNode node = MAPPER.createObjectNode();
    node.put("facturas", group.invoices());
    node.put("pagadas", group.settled());
    ArrayNode balances = node.putArray("saldos");
    group
        .balances()
        .forEach(
            (currency, balance) ->
                balances
                    .addObject()
                    .put("moneda", currency)
                    .put("saldo", MonthReview.amount(balance)));
    ArrayNode pending = node.putArray("pendientes");
    first(group.pending(), limit).forEach(invoice -> pending.add(pending(invoice)));
    return node;
  }

  private static ObjectNode pending(Pending invoice) {
    ObjectNode node = MAPPER.createObjectNode();
    node.put("uuid", invoice.uuid());
    node.put("fecha", date(invoice.date()));
    node.putObject("contraparte")
        .put("rfc", invoice.counterpartRfc())
        .put("nombre", invoice.counterpartName());
    node.put("moneda", invoice.currency());
    node.put("total", MonthReview.amount(invoice.total()));
    node.put("saldo", MonthReview.amount(invoice.balance()));
    node.put("faltanComplementos", invoice.missingComplements());
    ArrayNode payments = node.putArray("pagos");
    for (AppliedPayment payment : invoice.payments()) {
      payments
          .addObject()
          .put("uuid", payment.complement())
          .put("fechaPago", date(payment.date()))
          .put("parcialidad", payment.installment())
          .put("saldoAnterior", MonthReview.amount(payment.previousBalance()))
          .put("pagado", MonthReview.amount(payment.paid()))
          .put("saldoRestante", MonthReview.amount(payment.remainingBalance()));
    }
    ArrayNode creditNotes = node.putArray("notasDeCredito");
    for (CreditNote note : invoice.creditNotes()) {
      creditNotes
          .addObject()
          .put("uuid", note.uuid())
          .put("fecha", date(note.date()))
          .put("moneda", note.currency())
          .put("total", MonthReview.amount(note.total()));
    }
    return node;
  }

  private static String date(LocalDateTime date) {
    return DATE.format(date);
  }

  private static <T> List<T> first(List<T> list, int limit) {
    return list.size() > limit ? list.subList(0, limit) : list;
  }

  private static void putIfPresent(ObjectNode node, String field, String value) {
    if (value != null) {
      node.put(field, value);
    }
  }
}
