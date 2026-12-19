package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.CfdiElements;
import dev.crisscott.cfdi.xml.NodePaths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/**
 * Rules of the parties of the comercio exterior 2.0 complement: emisor, propietarios, receptor and
 * destinatarios, with their addresses ({@code CCE-012} to {@code CCE-021}), backed by {@code
 * docs/anexo20/fragmentos/comercio-exterior-domicilios.md}, and the Colonia and CodigoPostal of
 * the addresses in Mexico ({@code CCE-034} and {@code CCE-035}, see {@link PostalCodes}). Keys
 * the schema rejects are skipped, and online verification is left out.
 */
public final class ComercioExteriorPartyRules {

  private static final String MEX = "MEX";
  private static final String FOREIGN_RFC = ForeignRules.FOREIGN_RFC;
  private static final Set<String> TIPOS = Set.of("I", "E", "T");
  private static final int RFC_FISICA = 13;
  private static final int RFC_MORAL = 12;
  private static final Pattern COLONIA_KEY = Pattern.compile("[0-9]{4}");

  /** "Formato de código postal" of c_Pais for the countries other than MEX that have one. */
  static final Map<String, Pattern> POSTAL_CODE_FORMATS =
      Map.of(
          "CAN", Pattern.compile("[A-Z][0-9][A-Z] [0-9][A-Z][0-9]"),
          "USA", Pattern.compile("[0-9]{5}(-[0-9]{4})?"));

  public List<Finding> check(Element comprobante) {
    List<Finding> findings = new ArrayList<>();
    Optional<Element> found = ComercioExteriorRules.comercioExterior(comprobante);
    if (found.isEmpty()
        || !TIPOS.contains(comprobante.getAttribute("TipoDeComprobante").strip())) {
      return findings;
    }
    Element cce = found.get();
    emisor(comprobante, cce, findings);
    for (Element propietario : ComercioExteriorRules.children(cce, "Propietario")) {
      taxIdFormat(propietario, propietario.getAttribute("ResidenciaFiscal").strip(), findings);
    }
    receptor(comprobante, cce, findings);
    List<Element> destinatarios = ComercioExteriorRules.children(cce, "Destinatario");
    if ("T".equals(comprobante.getAttribute("TipoDeComprobante").strip())) {
      for (int i = 1; i < destinatarios.size(); i++) {
        findings.add(
            Finding.at(FindingCode.CCE_021, NodePaths.of(destinatarios.get(i)))
                .withValues("1", String.valueOf(destinatarios.size())));
      }
    }
    for (Element destinatario : destinatarios) {
      List<Element> domicilios = ComercioExteriorRules.children(destinatario, "Domicilio");
      for (Element domicilio : domicilios) {
        foreignAddress(domicilio, findings);
      }
      domicilios.stream()
          .findFirst()
          .ifPresent(domicilio -> numRegIdTrib(destinatario, domicilio, findings));
    }
    return findings;
  }

  /** CCE-012 to CCE-016 for the emisor: its CURP and an address in Mexico with valid keys. */
  private static void emisor(Element comprobante, Element cce, List<Finding> findings) {
    int length =
        CfdiElements.path(comprobante, "Emisor").stream()
            .findFirst()
            .map(e -> e.getAttribute("Rfc").strip().length())
            .orElse(0);
    Optional<Element> emisor = ComercioExteriorRules.children(cce, "Emisor").stream().findFirst();
    boolean hasCurp = emisor.map(e -> e.hasAttribute("Curp")).orElse(false);
    if (length == RFC_MORAL && hasCurp) {
      findings.add(
          Finding.at(FindingCode.CCE_012, NodePaths.attribute(emisor.get(), "Curp"))
              .withValues(null, emisor.get().getAttribute("Curp")));
    } else if (length == RFC_FISICA && !hasCurp) {
      findings.add(
          Finding.at(FindingCode.CCE_012, NodePaths.of(emisor.orElse(cce)))
              .withValues("Curp", null));
    }
    for (Element domicilio :
        emisor.map(e -> ComercioExteriorRules.children(e, "Domicilio")).orElse(List.of())) {
      String pais = domicilio.getAttribute("Pais").strip();
      if (!pais.isEmpty() && !MEX.equals(pais)) {
        findings.add(
            Finding.at(FindingCode.CCE_013, NodePaths.attribute(domicilio, "Pais"))
                .withValues(MEX, domicilio.getAttribute("Pais")));
      }
      mexicanAddress(domicilio, MEX, true, findings);
    }
  }

  /** CCE-017 to CCE-020 for the receptor of the complement. */
  private static void receptor(Element comprobante, Element cce, List<Finding> findings) {
    boolean foreign =
        CfdiElements.path(comprobante, "Receptor").stream()
            .findFirst()
            .map(r -> FOREIGN_RFC.equals(r.getAttribute("Rfc").strip()))
            .orElse(false);
    Optional<Element> receptor =
        ComercioExteriorRules.children(cce, "Receptor").stream().findFirst();
    boolean hasNumRegIdTrib = receptor.map(r -> r.hasAttribute("NumRegIdTrib")).orElse(false);
    if (foreign && !hasNumRegIdTrib) {
      findings.add(
          Finding.at(FindingCode.CCE_017, NodePaths.of(receptor.orElse(cce)))
              .withValues("NumRegIdTrib", null));
    } else if (!foreign && hasNumRegIdTrib) {
      findings.add(
          Finding.at(FindingCode.CCE_017, NodePaths.attribute(receptor.get(), "NumRegIdTrib"))
              .withValues(null, receptor.get().getAttribute("NumRegIdTrib")));
    }
    if (receptor.isEmpty()) {
      return;
    }
    for (Element domicilio : ComercioExteriorRules.children(receptor.get(), "Domicilio")) {
      foreignAddress(domicilio, findings);
      if (foreign) {
        numRegIdTrib(receptor.get(), domicilio, findings);
      }
    }
  }

  /**
   * CCE-018 and CCE-019: a NumRegIdTrib belongs to a country other than MEX and follows its
   * c_Pais format.
   */
  private static void numRegIdTrib(Element party, Element domicilio, List<Finding> findings) {
    if (!party.hasAttribute("NumRegIdTrib")) {
      return;
    }
    String pais = domicilio.getAttribute("Pais").strip();
    if (MEX.equals(pais)) {
      findings.add(
          Finding.at(FindingCode.CCE_018, NodePaths.attribute(domicilio, "Pais"))
              .withValues(null, domicilio.getAttribute("Pais")));
      return;
    }
    taxIdFormat(party, pais, findings);
  }

  /** CCE-019: NumRegIdTrib against the c_Pais format of a country without online checks. */
  private static void taxIdFormat(Element party, String pais, List<Finding> findings) {
    Pattern format = ForeignRules.TAX_ID_FORMATS.get(pais);
    String value = party.getAttribute("NumRegIdTrib").strip();
    if (party.hasAttribute("NumRegIdTrib")
        && format != null
        && !format.matcher(value).matches()) {
      findings.add(
          Finding.at(FindingCode.CCE_019, NodePaths.attribute(party, "NumRegIdTrib"))
              .withValues(format.pattern(), party.getAttribute("NumRegIdTrib")));
    }
  }

  /**
   * CCE-014 to CCE-016 and CCE-020 for the address of a receptor or destinatario: free text
   * outside the countries of c_Estado, catalog keys in Mexico and the postal code format abroad.
   */
  private static void foreignAddress(Element domicilio, List<Finding> findings) {
    String pais = domicilio.getAttribute("Pais").strip();
    if (MEX.equals(pais)) {
      mexicanAddress(domicilio, pais, false, findings);
      return;
    }
    estado(domicilio, pais, false, findings);
    Pattern format = POSTAL_CODE_FORMATS.get(pais);
    String codigo = domicilio.getAttribute("CodigoPostal").strip();
    if (format != null && !format.matcher(codigo).matches()) {
      findings.add(
          Finding.at(FindingCode.CCE_020, NodePaths.attribute(domicilio, "CodigoPostal"))
              .withValues(format.pattern(), domicilio.getAttribute("CodigoPostal")));
    }
  }

  /**
   * CCE-014 to CCE-016: Estado of the country, and Municipio and Localidad of the Estado. With
   * {@code typed} the schema already checks that each value is a key of its catalog (the emisor's
   * address), so only keys of the wrong Estado or country are reported. When those keys are
   * right, CCE-034 and CCE-035 check the Colonia and CodigoPostal: the emisor's Colonia is always
   * a key, the others only when they are four digits.
   */
  private static void mexicanAddress(
      Element domicilio, String pais, boolean typed, List<Finding> findings) {
    if (!estado(domicilio, pais, typed, findings)) {
      return;
    }
    int before = findings.size();
    String estado = domicilio.getAttribute("Estado").strip();
    key(domicilio, "Municipio", estado, Catalogs.MUNICIPIOS, typed, FindingCode.CCE_015, findings);
    key(domicilio, "Localidad", estado, Catalogs.LOCALIDADES, typed, FindingCode.CCE_016, findings);
    if (findings.size() == before) {
      boolean colonia =
          typed || COLONIA_KEY.matcher(domicilio.getAttribute("Colonia").strip()).matches();
      PostalCodes.check(domicilio, colonia, FindingCode.CCE_034, FindingCode.CCE_035, findings);
    }
  }

  /** CCE-014; {@code true} if the Estado is a key of the country (or free text is allowed). */
  private static boolean estado(
      Element domicilio, String pais, boolean typed, List<Finding> findings) {
    Set<String> estados = Catalogs.ESTADOS.get(pais);
    String estado = domicilio.getAttribute("Estado").strip();
    if (estados == null || estados.contains(estado)) {
      return true;
    }
    if (typed && Catalogs.ESTADOS.values().stream().noneMatch(keys -> keys.contains(estado))) {
      return false;
    }
    findings.add(
        Finding.at(FindingCode.CCE_014, NodePaths.attribute(domicilio, "Estado"))
            .withValues(pais, domicilio.getAttribute("Estado")));
    return false;
  }

  private static void key(
      Element domicilio,
      String attribute,
      String estado,
      Set<String> catalog,
      boolean typed,
      FindingCode code,
      List<Finding> findings) {
    String value = domicilio.getAttribute(attribute).strip();
    boolean anyKey = catalog.stream().anyMatch(entry -> entry.endsWith(" " + value));
    if (domicilio.hasAttribute(attribute)
        && !catalog.contains(estado + " " + value)
        && (!typed || anyKey)) {
      findings.add(
          Finding.at(code, NodePaths.attribute(domicilio, attribute))
              .withValues(estado, domicilio.getAttribute(attribute)));
    }
  }
}
