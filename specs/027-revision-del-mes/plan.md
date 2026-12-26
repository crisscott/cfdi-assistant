# Implementation Plan: Revisión del mes

**Branch**: `claude/project-thread-bodmk6` | **Date**: 2026-12-25 | **Spec**: [spec.md](spec.md)

## Summary

Un paquete nuevo de `cfdi-core`, `month`, lee los comprobantes uno por uno, guarda de cada uno solo los datos necesarios y calcula saldos y hallazgos al final. La CLI (`cfdi month`) y el servidor MCP (`review_month`) usan ese mismo resultado.

## Technical Context

- Java 25 y Maven con wrapper. **Sin dependencias nuevas.**
- Importes con `BigDecimal`; fechas con `LocalDateTime` y `YearMonth`, tal como vienen en el XML, sin zona horaria.
- Se lee un archivo a la vez y se descarta su XML: la memoria depende del número de comprobantes y no de su tamaño.
- Meta: 1,000 comprobantes en menos de 1 minuto (SC-003).
- Pruebas: JUnit y AssertJ, con facturas ficticias generadas en la prueba.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | Todo el cálculo está en `cfdi-core`; no interviene la IA |
| II. Fuentes del SAT | Sí, con una excepción aplazada | `MES-001` a `MES-005` se apoyan en el estándar de pagos 2.0. `MES-006` se apoya en la RMF y **no se implementa** hasta aprobar la enmienda |
| III. Seguridad y privacidad | Sí | Reutiliza `SecureXmlReader`, sin parser nuevo; sin red; nombres de archivo limitados a la carpeta |
| IV. Hallazgo con prueba | Sí | Un caso por código |
| V. Contratos estables | Sí | Códigos y reporte nuevos; el reporte de una factura no cambia |
| Dependencias | Sí | Ninguna nueva |

Se revisó otra vez después del diseño: sin cambios.

## Project Structure

```text
cfdi-core/src/main/java/dev/crisscott/cfdi/month/
  InvoiceFiles.java        lista segura de los .xml de una carpeta
  MonthDocument.java       datos mínimos de un comprobante
  MonthDocumentReader.java XML -> MonthDocument, o el motivo por el que no se usa
  MonthReviewer.java       saldos y hallazgos
  MonthReview.java         resultado inmutable
  MonthCode.java           códigos MES-*
  MonthMessages.java       textos ES/EN
  MonthReviewJson.java     datos estructurados
cfdi-core/src/main/resources/dev/crisscott/cfdi/month/messages_{es,en}.properties
cfdi-core/src/test/java/dev/crisscott/cfdi/month/
cfdi-cli/src/main/java/dev/crisscott/cfdi/cli/{MonthCommand, MonthTextReport, CfdiCommand, Texts}.java
cfdi-mcp/src/main/java/dev/crisscott/cfdi/mcp/{Tools, CfdiMcpServer, InvoiceFolder}.java
docs/anexo20/fragmentos/pagos-saldos.md
README.md
```

Las decisiones y sus alternativas están en [research.md](research.md); los cálculos, en [data-model.md](data-model.md); la salida, en [contracts/](contracts/month-review.md).

## Complexity Tracking

Sin violaciones.
