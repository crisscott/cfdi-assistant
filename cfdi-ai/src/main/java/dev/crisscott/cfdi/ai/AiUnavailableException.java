package dev.crisscott.cfdi.ai;

/** The AI layer could not produce explanations; the report is delivered without them. */
public final class AiUnavailableException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public AiUnavailableException(String message) {
    super(message);
  }

  public AiUnavailableException(String message, Throwable cause) {
    super(message, cause);
  }
}
