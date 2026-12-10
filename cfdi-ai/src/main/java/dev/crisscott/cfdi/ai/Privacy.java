package dev.crisscott.cfdi.ai;

import dev.crisscott.cfdi.report.Language;

/** The notice shown before the first use of the AI layer (spec §4.3). */
public final class Privacy {

  private Privacy() {}

  public static String notice(Language language) {
    return switch (language) {
      case ES ->
          "IA activada: los hallazgos, sus valores y el XML de cada nodo afectado se envían a la API"
              + " de Claude (Anthropic) para explicarlos; también montos y conceptos para el resumen."
              + " Nunca se envía el CFDI completo, el sello ni el certificado. Usa --no-ai para"
              + " desactivarla.";
      case EN ->
          "AI enabled: the findings, their values and the XML of each affected node are sent to the"
              + " Claude API (Anthropic) to explain them; amounts and line items are sent for the"
              + " summary. The full CFDI, the sello and the certificate are never sent. Use --no-ai to"
              + " turn it off.";
    };
  }
}
