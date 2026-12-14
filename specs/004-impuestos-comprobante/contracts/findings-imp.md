# Contrato: hallazgos IMP-018 a IMP-021 y TOTAL-005 ampliado

- Se exponen por el reporte JSON (`schemaVersion` `"1"`), la CLI (salida `1` si aparecen) y
  `explain_code` del MCP, sin cambios de interfaz.
- Los campos y su orden son los de `ReportJson` (`codigo`, `severidad`, `ruta`, `mensaje`,
  `referencia`, `esperado`, `encontrado`).
- `TOTAL-005` conserva su código, mensaje y significado; solo revisa tres atributos más.
- Los 4 códigos nuevos son permanentes desde su publicación.
