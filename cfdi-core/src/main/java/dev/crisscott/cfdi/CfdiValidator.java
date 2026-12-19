package dev.crisscott.cfdi;

import dev.crisscott.cfdi.cadena.CadenaOriginal;
import dev.crisscott.cfdi.extract.DataExtractor;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.Report;
import dev.crisscott.cfdi.rules.AmountRules;
import dev.crisscott.cfdi.rules.CartaPorteMercanciaRules;
import dev.crisscott.cfdi.rules.CartaPorteRules;
import dev.crisscott.cfdi.rules.CartaPorteTransporteRules;
import dev.crisscott.cfdi.rules.CartaPorteUbicacionRules;
import dev.crisscott.cfdi.rules.CatalogRules;
import dev.crisscott.cfdi.rules.ComercioExteriorMercanciaRules;
import dev.crisscott.cfdi.rules.ComercioExteriorPartyRules;
import dev.crisscott.cfdi.rules.ComercioExteriorRules;
import dev.crisscott.cfdi.rules.ComprobanteRules;
import dev.crisscott.cfdi.rules.ConceptoRules;
import dev.crisscott.cfdi.rules.ForeignRules;
import dev.crisscott.cfdi.rules.GlobalRules;
import dev.crisscott.cfdi.rules.NominaDataRules;
import dev.crisscott.cfdi.rules.NominaItemRules;
import dev.crisscott.cfdi.rules.NominaRules;
import dev.crisscott.cfdi.rules.PagoRules;
import dev.crisscott.cfdi.rules.PagoTaxRules;
import dev.crisscott.cfdi.rules.PagosRules;
import dev.crisscott.cfdi.rules.TaxRules;
import dev.crisscott.cfdi.sello.SelloVerifier;
import dev.crisscott.cfdi.xml.ReadOptions;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SchemaValidator;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Entry point of {@code cfdi-core}: runs the deterministic validation of {@code docs/specs/mvp.md}
 * §4.1 in order and returns one {@link Report}.
 *
 * <ol>
 *   <li>Secure reading. A rejected XML stops here with its {@code XML-*} finding.
 *   <li>Schema ({@code XSD-*}). If the root is not a CFDI 4.0 {@code cfdi:Comprobante}, nothing
 *       after this step applies and it stops here.
 *   <li>Cadena original and sello ({@code SELLO-*}).
 *   <li>Business rules ({@code TOTAL-*}, {@code IMP-*}, {@code CAT-*}, {@code GLOBAL-*}, {@code
 *       PAGO-*}, {@code NOM-*}, {@code CCE-*}, {@code CCP-*}). They
 *       skip values the schema already rejected, so a schema error does not repeat as a rule
 *       error.
 *   <li>Key data, added to the report as {@code datos}.
 * </ol>
 *
 * <p>Instances are immutable and thread-safe; each call uses its own parser.
 */
public final class CfdiValidator {

  private final ReadOptions options;
  private final SchemaValidator schema = new SchemaValidator();
  private final SelloVerifier sello = new SelloVerifier();
  private final AmountRules amounts = new AmountRules();
  private final TaxRules taxes = new TaxRules();
  private final ComprobanteRules comprobanteRules = new ComprobanteRules();
  private final ForeignRules foreign = new ForeignRules();
  private final ConceptoRules conceptoRules = new ConceptoRules();
  private final CatalogRules catalogs = new CatalogRules();
  private final GlobalRules globals = new GlobalRules();
  private final PagosRules pagos = new PagosRules();
  private final PagoRules pago = new PagoRules();
  private final PagoTaxRules pagoTaxes = new PagoTaxRules();
  private final NominaRules nomina = new NominaRules();
  private final NominaDataRules nominaData = new NominaDataRules();
  private final NominaItemRules nominaItems = new NominaItemRules();
  private final ComercioExteriorRules comercioExterior = new ComercioExteriorRules();
  private final ComercioExteriorPartyRules comercioExteriorParties =
      new ComercioExteriorPartyRules();
  private final ComercioExteriorMercanciaRules comercioExteriorMercancias =
      new ComercioExteriorMercanciaRules();
  private final CartaPorteRules cartaPorte = new CartaPorteRules();
  private final CartaPorteUbicacionRules cartaPorteUbicaciones = new CartaPorteUbicacionRules();
  private final CartaPorteMercanciaRules cartaPorteMercancias = new CartaPorteMercanciaRules();
  private final CartaPorteTransporteRules cartaPorteTransporte = new CartaPorteTransporteRules();

  public CfdiValidator() {
    this(ReadOptions.DEFAULTS);
  }

  public CfdiValidator(ReadOptions options) {
    this.options = options;
  }

  public Report validate(byte[] xml) {
    ReadResult read = new SecureXmlReader(options).read(xml);
    if (read instanceof ReadResult.Rejected rejected) {
      return new Report(List.of(rejected.finding()));
    }
    Document document = ((ReadResult.Parsed) read).document();
    List<Finding> findings = new ArrayList<>(schema.validate(document));

    Element comprobante = document.getDocumentElement();
    if (!SchemaValidator.CFDI_NS.equals(comprobante.getNamespaceURI())
        || !"Comprobante".equals(comprobante.getLocalName())) {
      return new Report(findings);
    }
    findings.addAll(sello.verify(comprobante, CadenaOriginal.of(document)));
    findings.addAll(amounts.check(comprobante));
    findings.addAll(taxes.check(comprobante));
    findings.addAll(comprobanteRules.check(comprobante));
    findings.addAll(foreign.check(comprobante));
    findings.addAll(conceptoRules.check(comprobante));
    findings.addAll(catalogs.check(comprobante));
    findings.addAll(globals.check(comprobante));
    findings.addAll(pagos.check(comprobante));
    findings.addAll(pago.check(comprobante));
    findings.addAll(pagoTaxes.check(comprobante));
    findings.addAll(nomina.check(comprobante));
    findings.addAll(nominaData.check(comprobante));
    findings.addAll(nominaItems.check(comprobante));
    findings.addAll(comercioExterior.check(comprobante));
    findings.addAll(comercioExteriorParties.check(comprobante));
    findings.addAll(comercioExteriorMercancias.check(comprobante));
    findings.addAll(cartaPorte.check(comprobante));
    findings.addAll(cartaPorteUbicaciones.check(comprobante));
    findings.addAll(cartaPorteMercancias.check(comprobante));
    findings.addAll(cartaPorteTransporte.check(comprobante));
    return new Report(findings, DataExtractor.extract(comprobante));
  }
}
