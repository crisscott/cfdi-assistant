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
  INGRESO_CON_RETENCION_VALIDO(
      "valid/ingreso-con-retencion.xml",
      () -> CfdiXml.sign(Cfdis.ingresoConRetencion(), TestCsd.EKU9003173C9)),
  XML_001_TRUNCADO("xml-001/truncado.xml", BrokenCfdis::truncated),
  XML_003_ENTIDAD_EXTERNA("xml-003/entidad-externa.xml", BrokenCfdis::externalEntity),
  XSD_001_TOTAL_NO_NUMERICO("xsd-001/total-no-numerico.xml", BrokenCfdis::totalNotNumeric),
  XSD_001_SIN_RECEPTOR("xsd-001/sin-receptor.xml", BrokenCfdis::withoutReceptor),
  XSD_002_LEYENDAS_FISCALES("xsd-002/leyendas-fiscales.xml", BrokenCfdis::withLeyendasFiscales),
  SELLO_001_CERTIFICADO_INVALIDO("sello-001/certificado-invalido.xml", BrokenCfdis::invalidCertificate),
  SELLO_002_NO_CERTIFICADO_DISTINTO("sello-002/no-certificado-distinto.xml", BrokenCfdis::wrongNoCertificado),
  SELLO_003_SELLO_ALTERADO("sello-003/sello-alterado.xml", BrokenCfdis::alteredSello),
  SELLO_003_FOLIO_MODIFICADO("sello-003/folio-modificado.xml", BrokenCfdis::folioChangedAfterSigning),
  SELLO_004_FUERA_DE_VIGENCIA("sello-004/fuera-de-vigencia.xml", BrokenCfdis::outsideCertificateValidity),
  /** SubTotal 1500.00 instead of 1501.00 (Total adjusted to match). */
  TOTAL_001_SUBTOTAL(
      "total-001/subtotal.xml",
      () -> BrokenCfdis.amounts(Cfdis.ingreso(),
          "Comprobante", "SubTotal", "1500.00", "Comprobante", "Total", "1682.04")),
  /** Cantidad with 6 decimals and ValorUnitario 999.00, but Importe still 1000.00. */
  TOTAL_002_IMPORTE_CONCEPTO(
      "total-002/importe-concepto.xml",
      () -> BrokenCfdis.amounts(Cfdis.ingreso(),
          "Concepto", "Cantidad", "1.000000", "Concepto", "ValorUnitario", "999.00")),
  /** Descuento 50.00 instead of 50.10 (Total adjusted to match). */
  TOTAL_003_DESCUENTO(
      "total-003/descuento.xml",
      () -> BrokenCfdis.amounts(Cfdis.ingreso(),
          "Comprobante", "Descuento", "50.00", "Comprobante", "Total", "1683.14")),
  /** Total 1700.00 instead of 1683.04. */
  TOTAL_004_TOTAL(
      "total-004/total.xml",
      () -> BrokenCfdis.amounts(Cfdis.ingreso(), "Comprobante", "Total", "1700.00")),
  /** Total written with 3 decimals in MXN. */
  TOTAL_005_DECIMALES(
      "total-005/decimales.xml",
      () -> BrokenCfdis.amounts(Cfdis.ingreso(), "Comprobante", "Total", "1683.040")),
  /** IVA of the comprobante 232.15 instead of 232.14 (totals adjusted to match). */
  IMP_001_TRASLADO(
      "imp-001/traslado.xml",
      () -> BrokenCfdis.amounts(Cfdis.ingreso(),
          "Comprobante/Traslado", "Importe", "232.15",
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "232.15",
          "Comprobante", "Total", "1683.05")),
  /** ISR withheld 90.00 instead of 100.00 (totals adjusted to match). */
  IMP_002_RETENCION(
      "imp-002/retencion.xml",
      () -> BrokenCfdis.amounts(Cfdis.ingresoConRetencion(),
          "Comprobante/Retencion", "Importe", "90.00",
          "Comprobante/Impuestos", "TotalImpuestosRetenidos", "90.00",
          "Comprobante", "Total", "1593.04")),
  /** TotalImpuestosTrasladados 232.00 while the traslados add up to 232.14. */
  IMP_003_TOTAL_TRASLADADOS(
      "imp-003/total-trasladados.xml",
      () -> BrokenCfdis.amounts(Cfdis.ingreso(),
          "Comprobante/Impuestos", "TotalImpuestosTrasladados", "232.00", "Comprobante", "Total", "1682.90")),
  /** TotalImpuestosRetenidos 99.00 while the retenciones add up to 100.00. */
  IMP_004_TOTAL_RETENIDOS(
      "imp-004/total-retenidos.xml",
      () -> BrokenCfdis.amounts(Cfdis.ingresoConRetencion(),
          "Comprobante/Impuestos", "TotalImpuestosRetenidos", "99.00", "Comprobante", "Total", "1584.04"));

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
