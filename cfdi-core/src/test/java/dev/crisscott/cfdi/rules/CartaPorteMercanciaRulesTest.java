package dev.crisscott.cfdi.rules;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Element;

class CartaPorteMercanciaRulesTest {

  private static final String CCP31 = "http://www.sat.gob.mx/CartaPorte31";
  private static final String MERCANCIAS =
      "/cfdi:Comprobante/cfdi:Complemento/cartaporte31:CartaPorte/cartaporte31:Mercancias";
  private static final String MERCANCIA = MERCANCIAS + "/cartaporte31:Mercancia";
  private static final String DOCUMENTO = MERCANCIA + "/cartaporte31:DocumentacionAduanera";
  private static final String CANTIDAD = MERCANCIA + "/cartaporte31:CantidadTransporta";

  private final CartaPorteMercanciaRules rules = new CartaPorteMercanciaRules();

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {"TRASLADO_VALIDO", "CARTA_PORTE_VALIDO", "CARTA_PORTE_MARITIMO_VALIDO",
        "CCP_001_PAGO", "CCP_011_REGIMEN_SALIDA"})
  void validFixturesHaveNoFindings(Fixture fixture) {
    assertThat(rules.check(comprobante(fixture.read()))).isEmpty();
  }

  static Stream<Arguments> brokenFixtures() {
    return Stream.of(
        Arguments.of(Fixture.CCP_029_SIN_TRANSPORTE,
            finding(FindingCode.CCP_029, MERCANCIAS, String.join(", ",
                CartaPorteRules.TRANSPORTES), null)),
        Arguments.of(Fixture.CCP_030_PESO_BRUTO,
            finding(FindingCode.CCP_030, MERCANCIAS + "/@PesoBrutoTotal", "120.500", "121.000")),
        Arguments.of(Fixture.CCP_031_PESO_NETO,
            finding(FindingCode.CCP_031, MERCANCIAS + "/@PesoNetoTotal", "100.000", "90.000")),
        Arguments.of(Fixture.CCP_032_LOGISTICA_MARITIMO,
            finding(FindingCode.CCP_032,
                MERCANCIAS + "/@LogisticaInversaRecoleccionDevolucion", null, "Sí")),
        Arguments.of(Fixture.CCP_033_NUM_TOTAL,
            finding(FindingCode.CCP_033, MERCANCIAS + "/@NumTotalMercancias", "1", "2")),
        Arguments.of(Fixture.CCP_034_SIN_MATERIAL_PELIGROSO,
            finding(FindingCode.CCP_034, MERCANCIA, "MaterialPeligroso", null)),
        Arguments.of(Fixture.CCP_035_SIN_CVE_MATERIAL,
            finding(FindingCode.CCP_035, MERCANCIA, "CveMaterialPeligroso", null)),
        Arguments.of(Fixture.CCP_036_SIN_EMBALAJE,
            finding(FindingCode.CCP_036, MERCANCIA, "Embalaje", null)),
        Arguments.of(Fixture.CCP_037_COFEPRIS,
            finding(FindingCode.CCP_037, MERCANCIA, "NumCAS", null)),
        Arguments.of(Fixture.CCP_038_PERMISO_NACIONAL,
            finding(FindingCode.CCP_038, MERCANCIA + "/@PermisoImportacion", null, "P00001")),
        Arguments.of(Fixture.CCP_039_SIN_MONEDA,
            finding(FindingCode.CCP_039, MERCANCIA, "Moneda", null)),
        Arguments.of(Fixture.CCP_040_TIPO_MATERIA_NACIONAL,
            finding(FindingCode.CCP_040, MERCANCIA + "/@TipoMateria", null, "01")),
        Arguments.of(Fixture.CCP_041_SIN_DOCUMENTACION,
            finding(FindingCode.CCP_041, MERCANCIA, "cartaporte31:DocumentacionAduanera", null)),
        Arguments.of(Fixture.CCP_042_PEDIMENTO_SALIDA,
            finding(FindingCode.CCP_042, DOCUMENTO + "/@TipoDocumento", null, "01")),
        Arguments.of(Fixture.CCP_043_SIN_NUM_PEDIMENTO,
            finding(FindingCode.CCP_043, DOCUMENTO, "NumPedimento", null)),
        Arguments.of(Fixture.CCP_044_SIN_IDENT_DOC,
            finding(FindingCode.CCP_044, DOCUMENTO, "IdentDocAduanero", null)),
        Arguments.of(Fixture.CCP_045_SIN_RFC_IMPO,
            finding(FindingCode.CCP_045, DOCUMENTO, "RFCImpo", null)),
        Arguments.of(Fixture.CCP_046_SIN_GUIAS,
            finding(FindingCode.CCP_046, MERCANCIA, "cartaporte31:GuiasIdentificacion",
                "31181701")),
        Arguments.of(Fixture.CCP_047_ID_ORIGEN,
            finding(FindingCode.CCP_047, CANTIDAD + "/@IDOrigen", "OR000001", "OR000009")),
        Arguments.of(Fixture.CCP_048_CVES_TRANSPORTE,
            finding(FindingCode.CCP_048, CANTIDAD + "/@CvesTransporte", null, "01")),
        Arguments.of(Fixture.CCP_049_SIN_DETALLE,
            finding(FindingCode.CCP_049, MERCANCIA, "cartaporte31:DetalleMercancia", null)));
  }

  @ParameterizedTest
  @MethodSource("brokenFixtures")
  void brokenFixturesHaveTheirFinding(Fixture fixture, Finding expected) {
    assertThat(rules.check(comprobante(fixture.read()))).containsExactly(expected);
  }

  @Test
  void theNetWeightOfRailTransportIsTheSumOfItsCars() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    Element ferroviario = replaceTransport(comprobante, "TransporteFerroviario");
    for (String toneladas : new String[] {"0.060", "0.040"}) {
      Element carro = create(comprobante, "Carro");
      carro.setAttribute("ToneladasNetasCarro", toneladas);
      ferroviario.appendChild(carro);
    }

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_031, MERCANCIAS, "0.100", null));

    mercancias(comprobante).setAttribute("PesoNetoTotal", "0.100");
    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void anIntermodalTransportNeedsTheTransportKeysOfEachQuantity() {
    Element comprobante = comprobante(Fixture.CCP_047_ID_ORIGEN.read());
    element(comprobante, "CantidadTransporta").setAttribute("IDOrigen", "OR000001");
    mercancias(comprobante).appendChild(create(comprobante, "TransporteAereo"));
    element(comprobante, "Mercancia").setAttribute("ValorMercancia", "1000.00");
    element(comprobante, "Mercancia").setAttribute("Moneda", "MXN");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_048, CANTIDAD, "CvesTransporte", null));
  }

  @Test
  void airTransportNeedsTheValueOfTheGoods() {
    Element comprobante = comprobante(Fixture.CARTA_PORTE_VALIDO.read());
    replaceTransport(comprobante, "TransporteAereo");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_039, MERCANCIA, "ValorMercancia", null));
  }

  @Test
  void medicinesComingInCarryTheirSanitaryAndImportData() {
    Element comprobante = comprobante(Fixture.CCP_045_SIN_RFC_IMPO.read());
    Element documento = element(comprobante, "DocumentacionAduanera");
    documento.setAttribute("RFCImpo", "XEXX010101000");
    Element mercancia = element(comprobante, "Mercancia");
    mercancia.setAttribute("SectorCOFEPRIS", "01");
    for (String attribute : CartaPorteMercanciaRules.COFEPRIS.get("01")) {
      mercancia.setAttribute(attribute, "01");
    }
    mercancia.setAttribute("FechaCaducidad", "2027-12-31");
    mercancia.setAttribute("FolioImpoVUCEM", "VUCEM-0001");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_038, MERCANCIA, "PermisoImportacion", null));

    mercancia.setAttribute("PermisoImportacion", "P00001");
    mercancia.setAttribute("NumCAS", "50-00-0");
    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_037, MERCANCIA + "/@NumCAS", null, "50-00-0"));
  }

  @Test
  void theOtherMatterNeedsItsDescription() {
    Element comprobante = comprobante(Fixture.CCP_011_REGIMEN_SALIDA.read());
    element(comprobante, "Mercancia").setAttribute("TipoMateria", "05");

    assertThat(rules.check(comprobante))
        .containsExactly(finding(FindingCode.CCP_040, MERCANCIA, "DescripcionMateria", null));
  }

  @Test
  void theNumPedimentoIsCheckedLikeNumeroPedimento() {
    Element comprobante = comprobante(Fixture.CCP_045_SIN_RFC_IMPO.read());
    Element documento = element(comprobante, "DocumentacionAduanera");
    documento.setAttribute("RFCImpo", "XEXX010101000");
    documento.setAttribute("NumPedimento", "27  47  3173  0000000");

    assertThat(rules.check(comprobante))
        .extracting(Finding::code)
        .containsExactly(FindingCode.ADUANA_001, FindingCode.ADUANA_004);
  }

  @Test
  void customsDocumentsDoNotGoInANationalTransport() {
    Element comprobante = comprobante(Fixture.CCP_044_SIN_IDENT_DOC.read());
    Element ccp = element(comprobante, "CartaPorte");
    ccp.setAttribute("TranspInternac", "No");

    assertThat(rules.check(comprobante))
        .contains(finding(FindingCode.CCP_041, DOCUMENTO, null,
            "cartaporte31:DocumentacionAduanera"));
  }

  @Test
  void packagingWithGuidesIsAccepted() {
    Element comprobante = comprobante(Fixture.CCP_046_SIN_GUIAS.read());
    Element guia = create(comprobante, "GuiasIdentificacion");
    guia.setAttribute("NumeroGuiaIdentificacion", "GUIA-0001");
    guia.setAttribute("DescripGuiaIdentificacion", "Tarimas de prueba");
    guia.setAttribute("PesoGuiaIdentificacion", "120.500");
    element(comprobante, "Mercancia").appendChild(guia);

    assertThat(rules.check(comprobante)).isEmpty();
  }

  @Test
  void everyKeyMarkedAsDangerousIsInTheCatalogExcerpt() {
    assertThat(CartaPorteMercanciaRules.MATERIAL_PELIGROSO)
        .hasSize(2694)
        .containsEntry("12131500", "1")
        .containsEntry("10121505", "0,1")
        .doesNotContainKey("43211500");
  }

  private static Element replaceTransport(Element comprobante, String transporte) {
    Element auto = element(comprobante, "Autotransporte");
    Element other = create(comprobante, transporte);
    auto.getParentNode().replaceChild(other, auto);
    return other;
  }

  private static Element mercancias(Element comprobante) {
    return element(comprobante, "Mercancias");
  }

  private static Element element(Element comprobante, String name) {
    return (Element) comprobante.getElementsByTagNameNS(CCP31, name).item(0);
  }

  private static Element create(Element comprobante, String name) {
    return comprobante.getOwnerDocument().createElementNS(CCP31, "cartaporte31:" + name);
  }

  private static Finding finding(FindingCode code, String path, String expected, String found) {
    return Finding.at(code, path).withValues(expected, found);
  }

  private static Element comprobante(String xml) {
    ReadResult result = new SecureXmlReader().read(xml.getBytes(StandardCharsets.UTF_8));
    assertThat(result).isInstanceOf(ReadResult.Parsed.class);
    return ((ReadResult.Parsed) result).document().getDocumentElement();
  }
}
