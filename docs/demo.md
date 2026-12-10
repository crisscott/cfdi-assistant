# Demo: el Asistente CFDI desde un agente

*[English below](#english)*

![Claude Code valida dos CFDIs con el servidor MCP, explica el IMP-002 y al corregir el XML aparece SELLO-003](demo/salida.gif)

*Grabada con Claude Code y el servidor MCP (57 s).*

La demo muestra a Claude Code usando el servidor MCP para validar una factura con errores, explicarlos y proponer la corrección. Dura menos de dos minutos.

## Preparación

1. Descarga `cfdi-mcp-server-<versión>.jar` de la [última release](https://github.com/crisscott/cfdi-assistant/releases/latest).
2. Regístralo en Claude Code:

   ```sh
   claude mcp add cfdi -- java -jar /ruta/absoluta/cfdi-mcp-server-<versión>.jar
   ```

3. Copia a una carpeta vacía dos CFDIs de prueba del repositorio. Están firmados con el certificado de prueba del SAT y sus datos son ficticios:
   - `cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/valid/ingreso.xml`, que es válido.
   - `cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/imp-002/retencion.xml`, con la retención global mal sumada.
4. Abre Claude Code en esa carpeta y comprueba con `/mcp` que `cfdi` está conectado.

## Guion

1. *"Valida ingreso.xml con validate_cfdi."* El agente responde que es válido y resume emisor, receptor y total.
2. *"Ahora valida retencion.xml y explícame el error como si yo no fuera contador."* Aparece `IMP-002`: la retención del comprobante es 90.00 y la suma de los conceptos da 100.00.
3. *"¿Qué dice el Anexo 20 de ese código?"* El agente usa `explain_code` y muestra la referencia.
4. *"Corrige el XML."* El agente propone cambiar `Retencion@Importe` y `TotalImpuestosRetenidos` a 100.00 y recalcular el `Total`. Al cambiar el XML se rompe el sello, y al volver a validar aparece `SELLO-003`. Esto también se muestra: la herramienta no deja pasar un CFDI modificado después de firmarlo.

El punto que debe quedar claro es que el veredicto y los códigos vienen de la validación determinista y el agente solo los explica.

## Grabar

- Usa una terminal con letra grande y el tema oscuro, sin rutas personales (por ejemplo, la carpeta `/tmp/demo`).
- Cualquier grabador sirve: QuickTime o la captura de pantalla de macOS (`Cmd+Shift+5`). Para GIF, convierte el video con la herramienta que prefieras; procura que pese menos de 10 MB.
- Guarda el archivo en `docs/demo/` y actualiza la imagen de arriba.

---

## English

The recording above shows Claude Code using the MCP server to validate an invoice with errors, explain them and propose a fix, in under two minutes. Setup:

1. Download the MCP server jar from the latest release and add it with `claude mcp add cfdi -- java -jar /absolute/path/cfdi-mcp-server-<version>.jar`.
2. Copy `valid/ingreso.xml` and `imp-002/retencion.xml` from `cfdi-core/src/test/resources/dev/crisscott/cfdi/fixtures/cfdi/`. They are signed with the SAT test certificate and contain fictitious data.

Script: validate the valid invoice, then validate `retencion.xml` and ask for a plain-language explanation of `IMP-002`, ask for the Annex 20 reference via `explain_code`, and ask for a fix. Editing the XML breaks the seal (`SELLO-003`), which shows that a CFDI changed after signing is not accepted. The verdict and codes come from the deterministic validation; the agent only explains them.
