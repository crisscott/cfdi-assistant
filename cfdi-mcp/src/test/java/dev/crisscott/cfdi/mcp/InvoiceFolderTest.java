package dev.crisscott.cfdi.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InvoiceFolderTest {

  @TempDir Path dir;
  @TempDir Path elsewhere;

  private InvoiceFolder folder() {
    return new InvoiceFolder(dir);
  }

  private Path write(Path file, String content, long epochSecond) throws IOException {
    Files.createDirectories(file.getParent());
    Files.writeString(file, content);
    Files.setLastModifiedTime(file, FileTime.from(Instant.ofEpochSecond(epochSecond)));
    return file;
  }

  @Test
  void anUnsetBlankOrUnfilledVariableMeansNoFolder() {
    assertThat(InvoiceFolder.fromEnvironment(Map.of())).isEmpty();
    assertThat(InvoiceFolder.fromEnvironment(Map.of("CFDI_FOLDER", "  "))).isEmpty();
    assertThat(InvoiceFolder.fromEnvironment(Map.of("CFDI_FOLDER", "${user_config.cfdi_folder}"))).isEmpty();
    assertThat(InvoiceFolder.fromEnvironment(Map.of("CFDI_FOLDER", dir.toString())))
        .contains(new InvoiceFolder(dir));
  }

  @Test
  void aValueThatIsNotAPathIsFlaggedNotIgnored() {
    assertThat(InvoiceFolder.isSetButInvalid(Map.of("CFDI_FOLDER", "bad\0path"))).isTrue();
    assertThat(InvoiceFolder.isSetButInvalid(Map.of("CFDI_FOLDER", dir.toString()))).isFalse();
    assertThat(InvoiceFolder.isSetButInvalid(Map.of("CFDI_FOLDER", "${user_config.cfdi_folder}"))).isFalse();
    assertThat(InvoiceFolder.isSetButInvalid(Map.of())).isFalse();
  }

  @Test
  void listsOnlyTheXmlFilesDirectlyInsideNewestFirstWithoutTheirContent() throws Exception {
    write(dir.resolve("old.xml"), "<a/>", 1_000);
    write(dir.resolve("NEW.XML"), "<b/>", 3_000);
    write(dir.resolve("middle.xml"), "<c/>", 2_000);
    write(dir.resolve("notes.txt"), "x", 4_000);
    write(dir.resolve("sub/inner.xml"), "<d/>", 5_000);
    Files.createDirectory(dir.resolve("folder.xml"));

    InvoiceFolder.Listing listing = folder().list();

    assertThat(listing.files()).extracting(InvoiceFolder.Entry::name).containsExactly("NEW.XML", "middle.xml", "old.xml");
    assertThat(listing.files().get(0).sizeBytes()).isEqualTo(4);
    assertThat(listing.files().get(0).modified()).isEqualTo(Instant.ofEpochSecond(3_000));
    assertThat(listing.total()).isEqualTo(3);
    assertThat(listing.truncated()).isFalse();
    assertThat(listing.folderName()).isEqualTo(dir.getFileName().toString());
  }

  @Test
  void anEmptyFolderListsNothing() throws Exception {
    assertThat(folder().list().files()).isEmpty();
  }

  @Test
  void listsAtMostTwoHundredAndSaysSo() throws Exception {
    for (int i = 0; i < InvoiceFolder.MAX_LISTED + 5; i++) {
      write(dir.resolve("f%03d.xml".formatted(i)), "<a/>", 1_000 + i);
    }

    InvoiceFolder.Listing listing = folder().list();

    assertThat(listing.files()).hasSize(InvoiceFolder.MAX_LISTED);
    assertThat(listing.total()).isEqualTo(InvoiceFolder.MAX_LISTED + 5);
    assertThat(listing.truncated()).isTrue();
    assertThat(listing.files().get(0).name()).isEqualTo("f204.xml");
  }

  @Test
  void aMissingOrNotAFolderIsAProblemTheAgentCanRead() throws Exception {
    Path file = write(dir.resolve("a.xml"), "<a/>", 1_000);

    assertThatThrownBy(() -> new InvoiceFolder(dir.resolve("nope")).list())
        .isInstanceOf(InvoiceFolder.FolderException.class)
        .hasMessageContaining("nope")
        .hasMessageContaining("does not exist");
    assertThatThrownBy(() -> new InvoiceFolder(file).resolve("a.xml"))
        .isInstanceOf(InvoiceFolder.FolderException.class)
        .hasMessageContaining("is not a folder");
  }

  @Test
  void resolvesAFileByNameToItsRealPath() throws Exception {
    Path file = write(dir.resolve("factura.xml"), "<a/>", 1_000);

    assertThat(folder().resolve("factura.xml")).isEqualTo(file.toRealPath());
  }

  @Test
  void rejectsNamesThatAreNotPlainXmlFileNames() throws Exception {
    write(dir.resolve("a.xml"), "<a/>", 1_000);
    write(dir.resolve("sub/b.xml"), "<b/>", 1_000);
    write(dir.resolve("notes.txt"), "x", 1_000);
    Files.createDirectory(dir.resolve("folder.xml"));

    for (String name :
        new String[] {
          "", ".", "..", "../a.xml", "sub/b.xml", "sub\\b.xml", "/etc/passwd.xml", dir.resolve("a.xml").toString(),
          "a.xml\0.txt", "notes.txt", ".xml", "folder.xml", "C:a.xml", "a.xml:stream.xml"
        }) {
      assertThatThrownBy(() -> folder().resolve(name)).as("name %s", name.replace("\0", "\\0"))
          .isInstanceOf(InvoiceFolder.FolderException.class);
    }
  }

  @Test
  void aColonIsAnOrdinaryCharacterOutsideWindows() throws Exception {
    assumeTrue(java.io.File.separatorChar == '/');
    write(dir.resolve("reporte 10:30.xml"), "<a/>", 1_000);

    assertThat(folder().list().files()).extracting(InvoiceFolder.Entry::name).containsExactly("reporte 10:30.xml");
    assertThat(folder().resolve("reporte 10:30.xml")).isRegularFile();
  }

  @Test
  void aMissingFileIsNamedInTheError() {
    assertThatThrownBy(() -> folder().resolve("missing.xml"))
        .isInstanceOf(InvoiceFolder.FolderException.class)
        .hasMessageContaining("No file named missing.xml");
  }

  @Test
  void aLinkThatLeavesTheFolderIsNeitherListedNorReadable() throws Exception {
    Path secret = write(elsewhere.resolve("secret.xml"), "<secret/>", 1_000);
    Path link = dir.resolve("link.xml");
    try {
      Files.createSymbolicLink(link, secret);
    } catch (UnsupportedOperationException | IOException e) {
      assumeTrue(false, "symbolic links are not available here");
    }
    write(dir.resolve("real.xml"), "<a/>", 1_000);

    assertThat(folder().list().files()).extracting(InvoiceFolder.Entry::name).containsExactly("real.xml");
    assertThatThrownBy(() -> folder().resolve("link.xml")).isInstanceOf(InvoiceFolder.FolderException.class);
  }

  @Test
  void aLinkThatStaysInsideTheFolderWorks() throws Exception {
    Path target = write(dir.resolve("real.xml"), "<a/>", 1_000);
    try {
      Files.createSymbolicLink(dir.resolve("alias.xml"), target);
    } catch (UnsupportedOperationException | IOException e) {
      assumeTrue(false, "symbolic links are not available here");
    }

    assertThat(folder().resolve("alias.xml")).isEqualTo(target.toRealPath());
  }

  @Test
  void aFolderGivenThroughALinkIsTheRootOfTheConfinement() throws Exception {
    Path real = Files.createDirectory(dir.resolve("real"));
    write(real.resolve("a.xml"), "<a/>", 1_000);
    Path alias = dir.resolve("alias");
    try {
      Files.createSymbolicLink(alias, real);
    } catch (UnsupportedOperationException | IOException e) {
      assumeTrue(false, "symbolic links are not available here");
    }

    assertThat(new InvoiceFolder(alias).list().files()).extracting(InvoiceFolder.Entry::name).containsExactly("a.xml");
    assertThat(Optional.of(new InvoiceFolder(alias).resolve("a.xml"))).contains(real.resolve("a.xml").toRealPath());
  }
}
