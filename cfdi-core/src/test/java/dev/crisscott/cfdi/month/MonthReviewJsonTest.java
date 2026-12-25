package dev.crisscott.cfdi.month;

import static dev.crisscott.cfdi.fixtures.MonthCfdis.TAXPAYER;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.bytes;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.invoice;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.received;
import static dev.crisscott.cfdi.fixtures.MonthCfdis.uuid;
import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.MonthCfdis;
import dev.crisscott.cfdi.fixtures.MonthCfdis.Docto;
import dev.crisscott.cfdi.report.Language;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;
import tools.jackson.databind.JsonNode;

class MonthReviewJsonTest {

  @TempDir Path dir;

  private MonthReview review(List<Document> documents) throws Exception {
    for (int i = 0; i < documents.size(); i++) {
      Files.write(dir.resolve(i + ".xml"), bytes(documents.get(i)));
    }
    return new MonthReviewer().review(dir, YearMonth.of(2026, 11), TAXPAYER);
  }

  @Test
  void followsTheContract() throws Exception {
    JsonNode json =
        MonthReviewJson.toTree(
            review(
                List.of(
                    invoice(1, "2026-11-05", "1160.00"),
                    MonthCfdis.payment(
                        2, "2026-11-20", Docto.of(uuid(1), 1, "1000.00", "500.0", "500.00")))),
            Language.ES);

    assertThat(json.propertyNames())
        .containsExactly(
            "schemaVersion", "idioma", "mes", "contribuyente", "advertencias", "archivos",
            "totales", "noRevisados", "sustituidos", "documentosSinFolio", "emitidas", "recibidas",
            "hallazgos", "truncado");
    assertThat(json.get("mes").asString()).isEqualTo("2026-11");
    assertThat(json.get("advertencias").get(0).asString()).contains("cancelados");
    JsonNode pending = json.get("emitidas").get("pendientes").get(0);
    assertThat(pending.propertyNames())
        .containsExactly(
            "uuid", "fecha", "contraparte", "moneda", "total", "saldo", "faltanComplementos",
            "pagos", "notasDeCredito");
    assertThat(pending.get("fecha").asString()).isEqualTo("2026-11-05T10:00:00");
    assertThat(pending.get("saldo").asString()).isEqualTo("660.00");
    assertThat(pending.get("pagos").get(0).get("pagado").asString()).isEqualTo("500.00");
    JsonNode finding = json.get("hallazgos").get(0);
    assertThat(finding.get("codigo").asString()).isEqualTo("MES-002");
    assertThat(finding.get("severidad").asString()).isEqualTo("error");
    assertThat(finding.get("mensaje").asString())
        .isEqualTo(
            "El complemento " + uuid(2) + " parte de un saldo anterior de 1000.00, pero la factura "
                + uuid(1) + " debía 1160.00.");
    assertThat(json.get("truncado").asBoolean()).isFalse();
  }

  @Test
  void aCutListKeepsTheErrorsAndTheCounts() throws Exception {
    MonthReview review =
        review(
            List.of(
                invoice(1, "2026-11-05", "100.00"),
                MonthCfdis.payment(2, "2026-11-20", Docto.of(uuid(1), 1, "90.00", "10.00", "80.00")),
                MonthCfdis.payment(3, "2026-11-20", Docto.of(uuid(8), 1, "5.00", "5.00", "0.00")),
                MonthCfdis.payment(4, "2026-11-20", Docto.of(uuid(9), 1, "5.00", "5.00", "0.00"))));

    JsonNode json = MonthReviewJson.toTree(review, Language.ES, 1);

    assertThat(json.get("hallazgos")).hasSize(1);
    assertThat(json.get("hallazgos").get(0).get("codigo").asString()).isEqualTo("MES-002");
    assertThat(json.get("totales").get("errores").asInt()).isEqualTo(1);
    assertThat(json.get("totales").get("avisos").asInt()).isEqualTo(2);
    assertThat(json.get("truncado").asBoolean()).isTrue();
  }

  @Test
  void theLimitIsSharedAndTheTotalsStayComplete() throws Exception {
    MonthReview review =
        review(
            List.of(
                invoice(1, "2026-11-01", "1.00"),
                invoice(2, "2026-11-02", "1.00"),
                invoice(3, "2026-11-03", "1.00"),
                invoice(4, "2026-11-04", "1.00"),
                received(invoice(5, "2026-11-05", "1.00"))));

    JsonNode json = MonthReviewJson.toTree(review, Language.EN, 4);

    assertThat(json.get("emitidas").get("pendientes")).hasSize(3);
    assertThat(json.get("recibidas").get("pendientes")).hasSize(1);
    assertThat(json.get("emitidas").get("saldos").get(0).get("saldo").asString()).isEqualTo("4.00");
    assertThat(json.get("truncado").asBoolean()).isTrue();
    assertThat(MonthReviewJson.toTree(review, Language.EN, 5).get("truncado").asBoolean()).isFalse();
  }
}
