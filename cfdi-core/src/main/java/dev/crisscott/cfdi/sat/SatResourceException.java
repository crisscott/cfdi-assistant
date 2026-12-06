package dev.crisscott.cfdi.sat;

import java.io.Serial;

/** A bundled SAT resource is missing, unreadable or invalid, or a reference points outside them. */
public final class SatResourceException extends RuntimeException {

  @Serial private static final long serialVersionUID = 1L;

  public SatResourceException(String message) {
    super(message);
  }

  public SatResourceException(String message, Throwable cause) {
    super(message, cause);
  }
}
