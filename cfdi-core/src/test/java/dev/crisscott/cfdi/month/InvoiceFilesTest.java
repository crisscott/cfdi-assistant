package dev.crisscott.cfdi.month;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.month.InvoiceFiles.InvoiceFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

class InvoiceFilesTest {

  @TempDir Path dir;

  @Test
  void listsOnlyTheXmlFilesDirectlyInside() throws IOException {
    Files.writeString(dir.resolve("b.xml"), "x");
    Files.writeString(dir.resolve("a.XML"), "x");
    Files.writeString(dir.resolve("c.txt"), "x");
    Files.writeString(dir.resolve(".xml"), "x");
    Files.createDirectory(dir.resolve("sub.xml"));
    Files.writeString(dir.resolve("sub.xml").resolve("d.xml"), "x");

    assertThat(InvoiceFiles.list(dir)).extracting(InvoiceFile::name).containsExactly("a.XML", "b.xml");
  }

  @Test
  @DisabledOnOs(OS.WINDOWS)
  void ignoresLinksThatLeaveTheFolder() throws IOException {
    Path folder = Files.createDirectory(dir.resolve("facturas"));
    Path outside = Files.writeString(dir.resolve("fuera.xml"), "x");
    Path inside = Files.writeString(folder.resolve("dentro.xml"), "x");
    Files.createSymbolicLink(folder.resolve("sale.xml"), outside);
    Files.createSymbolicLink(folder.resolve("roto.xml"), dir.resolve("no-existe.xml"));
    Files.createSymbolicLink(folder.resolve("alias.xml"), inside);

    assertThat(InvoiceFiles.list(folder))
        .extracting(InvoiceFile::name)
        .containsExactly("alias.xml", "dentro.xml");
  }
}
