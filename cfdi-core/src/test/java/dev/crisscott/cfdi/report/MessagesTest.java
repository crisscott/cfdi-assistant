package dev.crisscott.cfdi.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MessagesTest {

  private static final Pattern PLACEHOLDER = Pattern.compile("\\{[^}]*}");

  @Test
  void codesFollowTheFormatAndAreUnique() {
    Set<String> codes = new HashSet<>();
    for (FindingCode code : FindingCode.values()) {
      assertThat(code.code()).matches("[A-Z]+-\\d{3}");
      assertThat(code.name()).isEqualTo(code.code().replace('-', '_'));
      assertThat(codes.add(code.code())).as("duplicate %s", code.code()).isTrue();
    }
  }

  @ParameterizedTest
  @EnumSource(Language.class)
  void everyCodeHasAMessageAndAReference(Language language) {
    for (FindingCode code : FindingCode.values()) {
      assertThat(Messages.text(code, "message", language)).as("%s message", code).isNotBlank();
      assertThat(Messages.reference(code, language)).as("%s reference", code).isNotBlank();
    }
  }

  @ParameterizedTest
  @EnumSource(Language.class)
  void bundlesHaveNoKeysForUnknownCodes(Language language) {
    Set<String> expected =
        Arrays.stream(FindingCode.values())
            .flatMap(c -> java.util.stream.Stream.of(c.code() + ".message", c.code() + ".reference"))
            .collect(Collectors.toSet());

    assertThat(Messages.bundle(language).keySet()).containsExactlyInAnyOrderElementsOf(expected);
  }

  @ParameterizedTest
  @EnumSource(Language.class)
  void templatesOnlyUseKnownPlaceholders(Language language) {
    for (FindingCode code : FindingCode.values()) {
      PLACEHOLDER
          .matcher(Messages.text(code, "message", language))
          .results()
          .forEach(m -> assertThat(Messages.PLACEHOLDERS).as(code.code()).contains(m.group()));
    }
  }

  @Test
  void spanishAndEnglishDiffer() {
    Finding finding = Finding.of(FindingCode.XML_001);

    assertThat(Messages.message(finding, Language.ES)).isEqualTo("El archivo no es un XML bien formado.");
    assertThat(Messages.message(finding, Language.EN)).isEqualTo("The file is not well-formed XML.");
  }

  @Test
  void fillsPlaceholdersAndMarksMissingValues() {
    Finding withPath = Finding.at(FindingCode.XSD_001, "/cfdi:Comprobante/@Total");

    assertThat(Messages.message(withPath, Language.ES))
        .isEqualTo("El comprobante no cumple el esquema del CFDI 4.0 en /cfdi:Comprobante/@Total.");
    assertThat(Messages.message(Finding.of(FindingCode.XSD_001), Language.EN))
        .isEqualTo("The invoice does not match the CFDI 4.0 schema at —.");
  }
}
