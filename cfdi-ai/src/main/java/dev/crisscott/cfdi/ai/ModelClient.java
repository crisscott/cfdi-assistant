package dev.crisscott.cfdi.ai;

/** The call to the model, behind an interface so tests can replace it. */
public interface ModelClient extends AutoCloseable {

  /**
   * Sends one request and returns the structured reply.
   *
   * @throws AiUnavailableException when there is no usable reply (network, timeout, API error,
   *     refusal, truncated output)
   */
  ModelOutput complete(String system, String user);

  @Override
  default void close() {}
}
