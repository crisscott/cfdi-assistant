package dev.crisscott.cfdi.mcp;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The folder where the person keeps their invoices, configured with {@code CFDI_FOLDER}. It lets
 * the agent list and validate invoices by file name, so nobody has to know a path. Only the
 * {@code .xml} files directly inside the folder are visible, and nothing outside it can be read:
 * every name is resolved to its real path (symbolic links included) and must stay under the real
 * path of the folder.
 *
 * @param configured the folder as configured; resolved on each use, so it may appear later
 */
record InvoiceFolder(Path configured) {

  static final String VARIABLE = "CFDI_FOLDER";

  /** Most files {@link #list()} returns, newest first. */
  static final int MAX_LISTED = 200;

  /** A colon is only special on Windows; on macOS and Linux it is a normal file name character. */
  private static final boolean WINDOWS = java.io.File.separatorChar == '\\';

  /** One invoice file; never its content. */
  record Entry(String name, long sizeBytes, Instant modified) {}

  /**
   * @param folderName the name of the folder (not its path, to keep the home folder private)
   * @param files at most {@link #MAX_LISTED} entries, newest first
   * @param total how many invoice files the folder has
   */
  record Listing(String folderName, List<Entry> files, int total) {
    boolean truncated() {
      return total > files.size();
    }
  }

  /** A problem the person can fix; its message goes back to the agent as a tool error. */
  static final class FolderException extends Exception {
    private static final long serialVersionUID = 1L;

    FolderException(String message) {
      super(message);
    }
  }

  /**
   * Empty when the variable is missing, blank, or still a placeholder that the installer did not
   * fill ({@code ${...}}).
   */
  static Optional<InvoiceFolder> fromEnvironment(Map<String, String> env) {
    String value = env.get(VARIABLE);
    if (value == null || value.isBlank() || value.strip().startsWith("${")) {
      return Optional.empty();
    }
    try {
      return Optional.of(new InvoiceFolder(Path.of(value.strip())));
    } catch (InvalidPathException e) {
      return Optional.empty();
    }
  }

  /** True when the variable has a real value that is not a usable path (so it deserves a warning). */
  static boolean isSetButInvalid(Map<String, String> env) {
    String value = env.get(VARIABLE);
    return value != null
        && !value.isBlank()
        && !value.strip().startsWith("${")
        && fromEnvironment(env).isEmpty();
  }

  String folderName() {
    Path name = configured.getFileName();
    return name == null ? configured.toString() : name.toString();
  }

  Listing list() throws FolderException {
    Path root = root();
    List<Entry> found = new ArrayList<>();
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
        found.add(new Entry(name, attributes.size(), attributes.lastModifiedTime().toInstant()));
      }
    } catch (IOException e) {
      throw new FolderException("Cannot read the invoice folder " + folderName() + ".");
    }
    found.sort(Comparator.comparing(Entry::modified).reversed().thenComparing(Entry::name));
    List<Entry> shown = found.size() > MAX_LISTED ? found.subList(0, MAX_LISTED) : found;
    return new Listing(folderName(), List.copyOf(shown), found.size());
  }

  /** The real path of an invoice of the folder, by file name. */
  Path resolve(String name) throws FolderException {
    if (name.isEmpty()
        || name.contains("/")
        || name.contains("\\")
        || (WINDOWS && name.contains(":")) // a drive ("C:a.xml") or alternate data stream ("a.xml:s")
        || name.indexOf('\0') >= 0
        || !isXml(name)) {
      throw new FolderException(
          "Invalid file name. Pass a name from list_cfdi_files: a .xml file of the invoice folder, without a path.");
    }
    Path root = root();
    Path real;
    try {
      real = root.resolve(name).toRealPath();
    } catch (IOException | InvalidPathException e) {
      throw new FolderException("No file named " + name + " in the invoice folder " + folderName() + ".");
    }
    if (!real.startsWith(root) || !Files.isRegularFile(real)) {
      throw new FolderException(name + " is not an invoice file of the invoice folder " + folderName() + ".");
    }
    return real;
  }

  private Path root() throws FolderException {
    try {
      Path real = configured.toRealPath();
      if (!Files.isDirectory(real)) {
        throw new FolderException(folderName() + " is not a folder.");
      }
      return real;
    } catch (IOException e) {
      throw new FolderException(
          "Cannot open the invoice folder " + folderName() + ": it does not exist or is not readable.");
    }
  }

  private static boolean isXml(String name) {
    return name.length() > ".xml".length() && name.toLowerCase(java.util.Locale.ROOT).endsWith(".xml");
  }
}
