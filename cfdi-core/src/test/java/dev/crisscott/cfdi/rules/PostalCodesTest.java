package dev.crisscott.cfdi.rules;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;

class PostalCodesTest {

  @Test
  void theCatalogsComeFromTheSatWorkbook() {
    assertThat(PostalCodes.find("42000"))
        .contains(new PostalCodes.Postal("HID", "048", "03"));
    assertThat(PostalCodes.find("42501")).contains(new PostalCodes.Postal("HID", "", ""));
    assertThat(PostalCodes.find("00999")).isEmpty();
    assertThat(PostalCodes.colonia("42000", "0001")).isTrue();
    assertThat(PostalCodes.colonia("42000", "0002")).isFalse();
    assertThat(PostalCodes.colonia("66600", "2691")).isTrue();
  }

  @Test
  void eachDifferentColumnIsReported() {
    assertThat(check(
            "<Domicilio Estado='HID' Municipio='048' Localidad='05' CodigoPostal='42000'/>"))
        .containsExactly(
            finding(FindingCode.CCP_062, "/Domicilio/@CodigoPostal", "Localidad 03",
                "Localidad 05"));
  }

  @Test
  void emptyColumnsAndMissingAttributesAreNotCompared() {
    assertThat(check(
            "<Domicilio Estado='HID' Municipio='048' Localidad='03' CodigoPostal='42501'/>"))
        .isEmpty();
    assertThat(check("<Domicilio Estado='HID' CodigoPostal='42000'/>")).isEmpty();
  }

  @Test
  void aTextColoniaIsReportedWhenColoniasAreChecked() {
    assertThat(check("<Domicilio Estado='HID' Colonia='Centro' CodigoPostal='42000'/>"))
        .containsExactly(
            finding(FindingCode.CCP_061, "/Domicilio/@Colonia", "42000", "Centro"));
  }

  private static List<Finding> check(String xml) {
    ReadResult result = new SecureXmlReader().read(xml.getBytes(StandardCharsets.UTF_8));
    assertThat(result).isInstanceOf(ReadResult.Parsed.class);
    Element domicilio = ((ReadResult.Parsed) result).document().getDocumentElement();
    List<Finding> findings = new ArrayList<>();
    PostalCodes.check(domicilio, true, FindingCode.CCP_061, FindingCode.CCP_062, findings);
    return findings;
  }

  private static Finding finding(FindingCode code, String path, String expected, String found) {
    return Finding.at(code, path).withValues(expected, found);
  }
}
