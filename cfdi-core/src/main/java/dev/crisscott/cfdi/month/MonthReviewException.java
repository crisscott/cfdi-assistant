package dev.crisscott.cfdi.month;

import dev.crisscott.cfdi.month.MonthReview.NotReviewed;
import java.util.List;

/** The review could not be done. {@link MonthMessages#error} explains it to the person. */
public final class MonthReviewException extends Exception {

  private static final long serialVersionUID = 1L;

  public enum Problem {
    /** The folder has no {@code .xml} files. */
    NO_FILES,
    /** None of the files could be used. */
    NOTHING_USABLE,
    /** No RFC was given and the CFDIs do not point to a single one. */
    AMBIGUOUS_TAXPAYER,
    /** The given RFC is in none of the CFDIs. */
    TAXPAYER_NOT_FOUND
  }

  private final Problem problem;
  private final transient List<NotReviewed> notReviewed;

  MonthReviewException(Problem problem, List<NotReviewed> notReviewed) {
    super(problem.name());
    this.problem = problem;
    this.notReviewed = List.copyOf(notReviewed);
  }

  public Problem problem() {
    return problem;
  }

  /** The files that could not be used, when that is the problem. */
  List<NotReviewed> notReviewed() {
    return notReviewed == null ? List.of() : notReviewed;
  }
}
