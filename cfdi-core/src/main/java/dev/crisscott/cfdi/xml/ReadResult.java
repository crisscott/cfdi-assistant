package dev.crisscott.cfdi.xml;

import dev.crisscott.cfdi.report.Finding;
import org.w3c.dom.Document;

/**
 * Outcome of reading a CFDI: either a parsed document or the finding that stopped the reading.
 * Exactly one of the two is present.
 */
public sealed interface ReadResult {

  record Parsed(Document document) implements ReadResult {}

  record Rejected(Finding finding) implements ReadResult {}
}
