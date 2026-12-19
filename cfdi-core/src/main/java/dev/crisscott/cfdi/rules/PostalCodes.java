package dev.crisscott.cfdi.rules;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.NodePaths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.w3c.dom.Element;

/**
 * The c_CodigoPostal and c_Colonia catalogs ({@code catCFDI_V_4_20261204.xls}, sheets {@code
 * c_CodigoPostal_Parte_1}, {@code c_CodigoPostal_Parte_2} and {@code C_Colonia_1} to {@code
 * C_Colonia_3}), backed by {@code docs/anexo20/fragmentos/domicilios-codigo-postal.md}. They are
 * loaded the first time an address in Mexico needs them.
 */
final class PostalCodes {

  /** The c_Estado, c_Municipio and c_Localidad of a postal code; the last two may be empty. */
  record Postal(String estado, String municipio, String localidad) {}

  private PostalCodes() {}

  /** The 95748 postal codes, none with an end date. */
  private static final class CodigosHolder {
    static final Map<String, Postal> CODIGOS = codigos();
  }

  /** The 145366 colonias as {@code "<c_CodigoPostal> <c_Colonia>"}, none with an end date. */
  private static final class ColoniasHolder {
    static final Set<String> COLONIAS = colonias();
  }

  static Optional<Postal> find(String codigo) {
    return Optional.ofNullable(CodigosHolder.CODIGOS.get(codigo));
  }

  static boolean colonia(String codigo, String colonia) {
    return ColoniasHolder.COLONIAS.contains(codigo + " " + colonia);
  }

  /**
   * Reports a Colonia that is not a c_Colonia key of the CodigoPostal ({@code colonia}) and a
   * CodigoPostal whose c_Estado, c_Municipio or c_Localidad differ from those of the address
   * ({@code codigo}). Empty catalog columns and missing attributes are not compared, and a
   * CodigoPostal outside the catalog is reported alone.
   */
  static void check(
      Element domicilio, boolean checkColonia, FindingCode colonia, FindingCode codigo,
      List<Finding> findings) {
    String cp = domicilio.getAttribute("CodigoPostal").strip();
    Optional<Postal> postal = find(cp);
    if (postal.isEmpty()) {
      findings.add(
          Finding.at(codigo, NodePaths.attribute(domicilio, "CodigoPostal"))
              .withValues("c_CodigoPostal", domicilio.getAttribute("CodigoPostal")));
      return;
    }
    String value = domicilio.getAttribute("Colonia").strip();
    if (checkColonia && domicilio.hasAttribute("Colonia") && !colonia(cp, value)) {
      findings.add(
          Finding.at(colonia, NodePaths.attribute(domicilio, "Colonia"))
              .withValues(cp, domicilio.getAttribute("Colonia")));
    }
    List<String> expected = new ArrayList<>();
    List<String> found = new ArrayList<>();
    compare(domicilio, "Estado", postal.get().estado(), expected, found);
    compare(domicilio, "Municipio", postal.get().municipio(), expected, found);
    compare(domicilio, "Localidad", postal.get().localidad(), expected, found);
    if (!expected.isEmpty()) {
      findings.add(
          Finding.at(codigo, NodePaths.attribute(domicilio, "CodigoPostal"))
              .withValues(String.join(", ", expected), String.join(", ", found)));
    }
  }

  private static void compare(
      Element domicilio, String attribute, String key, List<String> expected, List<String> found) {
    String value = domicilio.getAttribute(attribute).strip();
    if (!key.isEmpty() && domicilio.hasAttribute(attribute) && !key.equals(value)) {
      expected.add(attribute + " " + key);
      found.add(attribute + " " + value);
    }
  }

  private static Map<String, Postal> codigos() {
    Map<String, Postal> codigos = new HashMap<>();
    for (String line : Catalogs.lines("c_CodigoPostal.txt")) {
      String[] parts = (line + "\t\t\t").split("\t", -1);
      codigos.put(parts[0], new Postal(parts[1], parts[2], parts[3]));
    }
    return Map.copyOf(codigos);
  }

  private static Set<String> colonias() {
    List<String> colonias = new ArrayList<>();
    for (String line : Catalogs.lines("c_Colonia.txt")) {
      String[] parts = line.split("\t");
      for (String colonia : parts[1].split(" ")) {
        colonias.add(parts[0] + " " + colonia);
      }
    }
    return Set.copyOf(colonias);
  }
}
