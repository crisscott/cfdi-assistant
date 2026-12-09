package dev.crisscott.cfdi.cadena;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.xml.ReadResult;
import dev.crisscott.cfdi.xml.SecureXmlReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

/**
 * The expected cadenas below were written by hand from the field order of {@code
 * cadenaoriginal_4_0.xslt} and the fixture data, not copied from the output, so they check the
 * whole pipeline (parsing, DOM wrapping, includes and space handling).
 */
class CadenaOriginalTest {

  private static final String INGRESO =
      "||4.0|F|1001|2026-11-30T10:00:00|03|30001000000500003416|1501.00|50.10|MXN|1683.04|I|01|PUE"
          + "|42501"
          + "|EKU9003173C9|ESCUELA KEMPER URGATE|601"
          + "|URE180429TM6|UNIVERSIDAD ROBOTICA ESPAÑOLA|86991|601|G03"
          + "|84111506|1|E48|Servicio|Servicio de consultoría (dato de prueba)|1000.00|1000.00|02"
          + "|1000.00|002|Tasa|0.160000|160.00"
          + "|81111500|2|E48|Servicio|Horas de desarrollo de software (dato de prueba)|250.50|501.00"
          + "|50.10|02"
          + "|450.90|002|Tasa|0.160000|72.14"
          + "|1450.90|002|Tasa|0.160000|232.14|232.14||";

  private static final String EGRESO =
      "||4.0|NC|1|2026-11-30T12:00:00|03|30001000000500003416|100.00|MXN|116.00|E|01|PUE|42501"
          + "|01|5FB2822E-396D-4725-8521-CDC4BDD20CCF"
          + "|EKU9003173C9|ESCUELA KEMPER URGATE|601"
          + "|URE180429TM6|UNIVERSIDAD ROBOTICA ESPAÑOLA|86991|601|G02"
          + "|84111506|1|ACT|Bonificación sobre la factura F-1001 (dato de prueba)|100.00|100.00|02"
          + "|100.00|002|Tasa|0.160000|16.00"
          + "|100.00|002|Tasa|0.160000|16.00|16.00||";

  @Test
  void matchesTheHandWrittenCadenaOfTheIngreso() {
    assertThat(CadenaOriginal.of(parse(Fixture.INGRESO_VALIDO.read()))).isEqualTo(INGRESO);
  }

  @Test
  void matchesTheHandWrittenCadenaOfTheEgreso() {
    assertThat(CadenaOriginal.of(parse(Fixture.EGRESO_VALIDO.read()))).isEqualTo(EGRESO);
  }

  @Test
  void includesComplementsThroughTheSatIncludes() {
    String cadena = CadenaOriginal.of(parse(Fixture.XSD_002_LEYENDAS_FISCALES.read()));

    assertThat(cadena)
        .startsWith(INGRESO.substring(0, INGRESO.length() - 2))
        .endsWith("|232.14|232.14|1.0|Leyenda de prueba (dato ficticio)||");
  }

  @Test
  void normalizesSpacesLikeTheSatStylesheet() {
    String xml =
        Fixture.INGRESO_VALIDO.read()
            .replace(
                "Nombre=\"ESCUELA KEMPER URGATE\"",
                "Nombre=\"  ESCUELA   KEMPER&#10;URGATE \"");

    assertThat(CadenaOriginal.of(parse(xml))).isEqualTo(INGRESO);
  }

  @Test
  void leavesOutTheSelloAndTheCertificado() {
    String cadena = CadenaOriginal.of(parse(Fixture.INGRESO_VALIDO.read()));

    assertThat(cadena).doesNotContain("MIIF").hasSizeLessThan(600);
  }

  private static Document parse(String xml) {
    ReadResult result = new SecureXmlReader().read(xml.getBytes(StandardCharsets.UTF_8));
    assertThat(result).isInstanceOf(ReadResult.Parsed.class);
    return ((ReadResult.Parsed) result).document();
  }
}
