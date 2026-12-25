package consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.crisscott.cfdi.CfdiValidator;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.Language;
import dev.crisscott.cfdi.report.Messages;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class PublishedLibraryTest {

  private final CfdiValidator validator = new CfdiValidator();

  @Test
  void acceptsAValidInvoice() throws IOException {
    assertEquals(List.of(), findings("valid/ingreso.xml"));
  }

  @Test
  void explainsAnInvalidInvoice() throws IOException {
    List<Finding> findings = findings("imp-002/retencion.xml");

    assertTrue(findings.stream().anyMatch(finding -> finding.code().code().equals("IMP-002")));
    assertTrue(findings.stream().noneMatch(finding -> Messages.message(finding, Language.ES).isBlank()));
  }

  private List<Finding> findings(String fixture) throws IOException {
    Path file = Path.of(System.getProperty("cfdi.fixtures"), fixture);
    return validator.validate(Files.readAllBytes(file)).findings();
  }
}
