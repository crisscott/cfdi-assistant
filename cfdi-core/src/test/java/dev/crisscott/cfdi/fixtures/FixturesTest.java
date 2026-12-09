package dev.crisscott.cfdi.fixtures;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.sat.SatResources;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.Signature;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.transform.stream.StreamSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class FixturesTest {

  /**
   * Rewrites the committed fixtures instead of only comparing them. Run {@code ./mvnw -pl cfdi-core
   * test -Dcfdi.fixtures.write=true} twice: the first run writes, the second checks.
   */
  private static final boolean WRITE = Boolean.getBoolean("cfdi.fixtures.write");

  @ParameterizedTest
  @EnumSource(Fixture.class)
  void committedFixturesMatchTheGenerator(Fixture fixture) throws IOException {
    String generated = fixture.generate();
    if (WRITE) {
      Path file = Path.of("src/test/resources", Fixture.ROOT, fixture.path());
      Files.createDirectories(file.getParent());
      Files.writeString(file, generated, StandardCharsets.UTF_8);
    }

    assertThat(fixture.read()).isEqualTo(generated);
  }

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {"INGRESO_VALIDO", "EGRESO_VALIDO", "INGRESO_CON_RETENCION_VALIDO", "RECEPTOR_RFC_GENERICO_VALIDO"})
  void validFixturesPassTheCfdi40Schema(Fixture fixture) throws Exception {
    SatResources.cfdi40Schema()
        .newValidator()
        .validate(new StreamSource(new StringReader(fixture.read())));
  }

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      names = {"INGRESO_VALIDO", "EGRESO_VALIDO", "INGRESO_CON_RETENCION_VALIDO", "RECEPTOR_RFC_GENERICO_VALIDO"})
  void validFixturesCarryASelloThatVerifiesWithTheirCertificate(Fixture fixture)
      throws GeneralSecurityException {
    String xml = fixture.read();
    String cadena = CfdiXml.cadenaOriginal(xml);

    Signature signature = Signature.getInstance("SHA256withRSA");
    signature.initVerify(TestCsd.EKU9003173C9.certificate().getPublicKey());
    signature.update(cadena.getBytes(StandardCharsets.UTF_8));

    assertThat(cadena).startsWith("||4.0|").endsWith("||");
    assertThat(signature.verify(Base64.getDecoder().decode(attribute(xml, "Sello")))).isTrue();
    assertThat(attribute(xml, "NoCertificado")).isEqualTo("30001000000500003416");
  }

  @ParameterizedTest
  @EnumSource(
      value = Fixture.class,
      mode = EnumSource.Mode.EXCLUDE,
      names = "SELLO_004_FUERA_DE_VIGENCIA")
  void fixturesAreDatedInsideTheTestCertificateValidity(Fixture fixture) {
    var fecha =
        LocalDateTime.parse(attribute(fixture.read(), "Fecha"))
            .atZone(ZoneId.of("America/Mexico_City"))
            .toInstant();
    var certificate = TestCsd.EKU9003173C9.certificate();

    assertThat(fecha).isBetween(certificate.getNotBefore().toInstant(), certificate.getNotAfter().toInstant());
  }

  @Test
  void signingIsDeterministic() {
    assertThat(Fixture.INGRESO_VALIDO.generate()).isEqualTo(Fixture.INGRESO_VALIDO.generate());
  }

  private static String attribute(String xml, String name) {
    Matcher matcher = Pattern.compile("\\s" + name + "=\"([^\"]*)\"").matcher(xml);
    assertThat(matcher.find()).as("attribute %s", name).isTrue();
    return matcher.group(1);
  }
}
