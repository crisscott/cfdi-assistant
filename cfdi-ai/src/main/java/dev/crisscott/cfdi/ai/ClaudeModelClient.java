package dev.crisscott.cfdi.ai;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.errors.AnthropicException;
import com.anthropic.models.beta.AnthropicBeta;
import com.anthropic.models.beta.messages.BetaOutputConfig;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.MessageCreateParams;
import com.anthropic.models.beta.messages.StructuredMessage;
import com.anthropic.models.beta.messages.StructuredMessageCreateParams;
import com.anthropic.models.beta.messages.StructuredOutputConfig;

/**
 * {@link ModelClient} on the Claude API (Anthropic Java SDK).
 *
 * <ul>
 *   <li>Structured output: the reply is parsed into {@link ModelOutput} by the SDK.
 *   <li>Effort {@code low}: short explanations of fixed findings do not need deep thinking, and the
 *       CLI user is waiting.
 *   <li>Server-side refusal fallback ({@code fallbacks: "default"}): if the model declines, the API
 *       retries on the fallback model for that category within the same call.
 *   <li>One retry and a total timeout from {@link AiSettings}.
 * </ul>
 */
public final class ClaudeModelClient implements ModelClient {

  static final long MAX_TOKENS = 16_000L;

  private final AnthropicClient client;
  private final String model;

  public ClaudeModelClient(AiSettings settings) {
    this.client =
        AnthropicOkHttpClient.builder()
            .apiKey(settings.apiKey())
            .timeout(settings.timeout())
            .maxRetries(1)
            .build();
    this.model = settings.model();
  }

  static StructuredMessageCreateParams<ModelOutput> params(String model, String system, String user) {
    return MessageCreateParams.builder()
        .model(model)
        .maxTokens(MAX_TOKENS)
        .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
        .fallbacksDefault()
        .system(system)
        .addUserMessage(user)
        .outputConfig(
            StructuredOutputConfig.<ModelOutput>builder()
                .format(ModelOutput.class)
                .effort(BetaOutputConfig.Effort.LOW)
                .build())
        .build();
  }

  @Override
  public ModelOutput complete(String system, String user) {
    StructuredMessage<ModelOutput> message;
    try {
      message = client.beta().messages().create(params(model, system, user));
    } catch (AnthropicException e) {
      throw new AiUnavailableException("Claude API: " + e.getMessage(), e);
    }
    BetaStopReason stop = message.stopReason().orElse(null);
    if (BetaStopReason.REFUSAL.equals(stop)) {
      throw new AiUnavailableException("The model declined the request.");
    }
    if (BetaStopReason.MAX_TOKENS.equals(stop)) {
      throw new AiUnavailableException("The reply was cut off at the token limit.");
    }
    return message.content().stream()
        .flatMap(block -> block.text().stream())
        .map(text -> text.text())
        .findFirst()
        .orElseThrow(() -> new AiUnavailableException("The reply had no structured text."));
  }

  @Override
  public void close() {
    client.close();
  }
}
