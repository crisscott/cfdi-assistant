package dev.crisscott.cfdi.fixtures;

import java.util.function.Supplier;

/**
 * Every committed CFDI fixture and how it is generated. The XML files live in {@code
 * src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/}; {@code FixturesTest} checks they match
 * what is generated here and can rewrite them.
 */
public enum Fixture {
  INGRESO_VALIDO("valid/ingreso.xml", () -> CfdiXml.sign(Cfdis.ingreso(), TestCsd.EKU9003173C9)),
  EGRESO_VALIDO("valid/egreso.xml", () -> CfdiXml.sign(Cfdis.egreso(), TestCsd.EKU9003173C9));

  /** Folder of the fixtures, relative to the classpath and to {@code src/test/resources}. */
  public static final String ROOT = "dev/crisscott/cfdi/fixtures/cfdi/";

  private final String path;
  private final Supplier<String> generator;

  Fixture(String path, Supplier<String> generator) {
    this.path = path;
    this.generator = generator;
  }

  /** Path of the XML file, relative to {@link #ROOT}. */
  public String path() {
    return path;
  }

  /** Builds and signs the fixture from scratch. */
  public String generate() {
    return generator.get();
  }

  /** The committed XML, read from the classpath. */
  public String read() {
    try (var in = Fixture.class.getClassLoader().getResourceAsStream(ROOT + path)) {
      if (in == null) {
        throw new IllegalStateException(
            "Missing fixture " + path + "; run FixturesTest with -Dcfdi.fixtures.write=true");
      }
      return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }
}
