package dev.crisscott.cfdi.xml;

/**
 * Limits applied when reading a CFDI.
 *
 * @param maxBytes largest accepted input, in bytes
 */
public record ReadOptions(long maxBytes) {

  /** 2 MiB: far above any ordinary CFDI, small enough to keep parsing cheap. */
  public static final long DEFAULT_MAX_BYTES = 2L * 1024 * 1024;

  public static final ReadOptions DEFAULTS = new ReadOptions(DEFAULT_MAX_BYTES);

  public ReadOptions {
    if (maxBytes <= 0) {
      throw new IllegalArgumentException("maxBytes must be positive");
    }
  }
}
