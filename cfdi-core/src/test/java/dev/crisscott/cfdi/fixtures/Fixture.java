package dev.crisscott.cfdi.fixtures;

import java.util.function.Supplier;

/**
 * Every committed CFDI fixture and how it is generated. The XML files live in {@code
 * src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/}; {@code FixturesTest} checks they match
 * what is generated here and can rewrite them.
 */
public enum Fixture {
  INGRESO_VALIDO("valid/ingreso.xml", () -> CfdiXml.sign(Cfdis.ingreso(), TestCsd.EKU9003173C9)),
  EGRESO_VALIDO("valid/egreso.xml", () -> CfdiXml.sign(Cfdis.egreso(), TestCsd.EKU9003173C9)),
  XML_001_TRUNCADO("xml-001/truncado.xml", BrokenCfdis::truncated),
  XML_003_ENTIDAD_EXTERNA("xml-003/entidad-externa.xml", BrokenCfdis::externalEntity),
  XSD_001_TOTAL_NO_NUMERICO("xsd-001/total-no-numerico.xml", BrokenCfdis::totalNotNumeric),
  XSD_001_SIN_RECEPTOR("xsd-001/sin-receptor.xml", BrokenCfdis::withoutReceptor),
  XSD_002_LEYENDAS_FISCALES("xsd-002/leyendas-fiscales.xml", BrokenCfdis::withLeyendasFiscales);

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

  /** The committed XML as bytes, exactly as a user would pass it in. */
  public byte[] bytes() {
    return read().getBytes(java.nio.charset.StandardCharsets.UTF_8);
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
