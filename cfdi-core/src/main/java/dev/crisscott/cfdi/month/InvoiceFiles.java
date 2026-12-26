package dev.crisscott.cfdi.month;

import java.io.IOException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The {@code .xml} files directly inside a folder. Subfolders are ignored, and so are links that
 * lead out of the folder.
 */
public final class InvoiceFiles {

  private static final String EXTENSION = ".xml";

  private InvoiceFiles() {}

  /**
   * One invoice file; never its content.
   *
   * @param name the name inside the folder
   * @param path the real path, with links resolved
   */
  public record InvoiceFile(String name, Path path, long sizeBytes, Instant modified) {}

  /** The invoice files of {@code folder}, by name. */
  public static List<InvoiceFile> list(Path folder) throws IOException {
    Path root = folder.toRealPath();
    List<InvoiceFile> found = new ArrayList<>();
    try (DirectoryStream<Path> stream = Files.newDirectoryStream(root)) {
      for (Path path : stream) {
        String name = path.getFileName().toString();
        if (!isXml(name)) {
          continue;
        }
        Path real;
        try {
          real = path.toRealPath();
        } catch (IOException e) {
          continue; // a broken link
        }
        if (!real.startsWith(root) || !Files.isRegularFile(real)) {
          continue;
        }
        BasicFileAttributes attributes = Files.readAttributes(real, BasicFileAttributes.class);
        found.add(
            new InvoiceFile(name, real, attributes.size(), attributes.lastModifiedTime().toInstant()));
      }
    } catch (DirectoryIteratorException e) {
      throw e.getCause();
    }
    found.sort(Comparator.comparing(InvoiceFile::name));
    return List.copyOf(found);
  }

  public static boolean isXml(String name) {
    return name.length() > EXTENSION.length() && name.toLowerCase(Locale.ROOT).endsWith(EXTENSION);
  }
}
