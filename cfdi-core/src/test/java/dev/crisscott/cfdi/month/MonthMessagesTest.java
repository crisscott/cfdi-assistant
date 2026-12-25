package dev.crisscott.cfdi.month;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.month.MonthReview.Reason;
import dev.crisscott.cfdi.month.MonthReviewException.Problem;
import dev.crisscott.cfdi.report.Language;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MonthMessagesTest {

  private static final Pattern PLACEHOLDER = Pattern.compile("\\{[^}]*}");

  @ParameterizedTest
  @EnumSource(Language.class)
  void theBundleHasExactlyTheTextsThatAreUsed(Language language) {
    Set<String> expected = new HashSet<>();
    for (MonthCode code : MonthCode.values()) {
      assertThat(code.name()).isEqualTo(code.code().replace('-', '_'));
      assertThat(MonthCode.fromCode(code.code())).contains(code);
      expected.add(code.code() + ".message");
      expected.add(code.code() + ".reference");
      PLACEHOLDER
          .matcher(MonthMessages.template(code, language))
          .results()
          .forEach(m -> assertThat(MonthMessages.PLACEHOLDERS).contains(m.group()));
    }
    for (Reason reason : Reason.values()) {
      expected.add("reason." + reason.name());
    }
    for (Problem problem : Problem.values()) {
      expected.add("error." + problem.name());
    }
    MonthMessages.WARNINGS.forEach(warning -> expected.add("warning." + warning));

    assertThat(MonthMessages.bundle(language).keySet()).isEqualTo(expected);
  }
}
