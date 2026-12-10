package dev.crisscott.cfdi.ai;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;

/**
 * What the model returns, as a structured output: the SDK derives the JSON schema from these
 * records and the API guarantees the reply matches it.
 */
public record ModelOutput(
    @JsonPropertyDescription("One entry per finding, in the order of the findings received.")
        List<Explanation> explanations,
    @JsonPropertyDescription(
            "One or two sentences on what the invoice is: type, total and currency, and what it"
                + " covers. No names or tax IDs.")
        String summary) {

  public record Explanation(
      @JsonPropertyDescription("The finding's indice, as received.") int index,
      @JsonPropertyDescription("Why it fails, in plain words, in one to three sentences.")
          String explanation,
      @JsonPropertyDescription("A concrete correction the issuer can make.") String suggestion) {}
}
