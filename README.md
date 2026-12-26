# Asistente CFDI

[![CI](https://github.com/crisscott/cfdi-assistant/actions/workflows/ci.yml/badge.svg)](https://github.com/crisscott/cfdi-assistant/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/crisscott/cfdi-assistant?include_prereleases)](https://github.com/crisscott/cfdi-assistant/releases)

*[English below](#english)*

Valida CFDI 4.0 (facturas electrónicas del SAT de México) y explica los errores en lenguaje claro, en español o inglés. Se usa desde la terminal o como **servidor MCP**, para que agentes como Claude Code, Claude Desktop o Codex lo usen como herramienta.

```text
$ cfdi validate retencion.xml
retencion.xml: INVÁLIDO (1 error, 0 avisos)

  [error] IMP-002  /cfdi:Comprobante/cfdi:Impuestos/cfdi:Retenciones/cfdi:Retencion/@Importe
    La retención del comprobante en …/cfdi:Retencion/@Importe (90.00) no es igual a la suma
    redondeada de las retenciones de los conceptos con el mismo impuesto (100.00).
    Referencia: Anexo 20, nodo Comprobante/Impuestos/Retenciones/Retencion
    Explicación (IA): El importe de retención global (90.00, impuesto 001) no coincide con la
    suma de las retenciones de los conceptos, que da 100.00…
    Sugerencia (IA): Revise las retenciones de cada concepto… corrija Retencion@Importe y
    TotalImpuestosRetenidos a 100.00 y recalcule el Total.
```

## Cómo funciona

1. **Validación determinista:** lectura segura del XML, estructura contra los XSD oficiales del SAT, cadena original con el XSLT oficial, verificación del sello con el certificado y reglas de negocio del Anexo 20 (totales, impuestos, catálogos, tipo de comprobante, tipo de cambio, receptor extranjero, conceptos, comprobante global, complemento de pagos 2.0, complemento de nómina 1.2, complemento de comercio exterior 2.0 y complemento Carta Porte 3.1).
2. **Explicación con IA (opcional):** con una API key de Anthropic, cada hallazgo se explica en lenguaje claro, con una sugerencia de corrección, y se agrega un resumen del comprobante.

La IA **no decide** si un CFDI es válido. Eso lo resuelve la validación determinista; la IA solo explica, y una prueba garantiza que el veredicto y los hallazgos son idénticos con o sin IA. Sin API key, la herramienta funciona completa y sin conexión a internet.

## Descargar

Requiere **Java 25** o posterior. Descarga los jars de la [última release](https://github.com/crisscott/cfdi-assistant/releases/latest):

- `cfdi-<versión>.jar`: la CLI.
- `cfdi-mcp-server-<versión>.jar`: el servidor MCP.
- `SHA256SUMS`: compruébalos con `shasum -a 256 -c SHA256SUMS` (o `sha256sum -c SHA256SUMS`).

Para no escribir `java -jar` cada vez, puedes crear un alias: `alias cfdi='java -jar /ruta/cfdi-<versión>.jar'`.

### Instalar sin terminal (Claude Desktop en Mac o Windows)

Si usas Claude Desktop en una Mac con chip Apple o en Windows de 64 bits, no necesitas Java ni la terminal:

1. Descarga `cfdi-assistant-<versión>-macos-arm64.mcpb` (Mac) o `cfdi-assistant-<versión>-windows-x64.mcpb` (Windows) de la [última release](https://github.com/crisscott/cfdi-assistant/releases/latest).
2. Ábrelo y acepta la instalación en Claude Desktop.
3. Pídele, por ejemplo: *"Valida esta factura: /ruta/a/factura.xml"*.

Al instalarlo puedes elegir tu **carpeta de facturas** (opcional). Con ella no necesitas escribir rutas: pídele *"¿qué facturas tengo?"* o *"valida la factura de marzo"*. Pedir una factura por nombre solo alcanza los `.xml` de esa carpeta (sin subcarpetas); si le das al agente una ruta a mano, esa ruta no se limita a la carpeta. Mejor que pegar o adjuntar el XML en el chat, porque el modelo puede alterar el texto al copiarlo y el sello deja de coincidir.

El campo de la API key es opcional: déjalo vacío para validar sin enviar nada a internet. El paquete trae su propio Java, por eso pesa unos 45 MB. Para Mac con Intel todavía no hay paquete; en una Mac con Intel el paquete de Mac se instala pero no arranca. Para Linux de 64 bits la release trae `cfdi-assistant-<versión>-linux-x64.mcpb`: es el mismo servidor con su Java incluido, no una extensión de escritorio (Claude Desktop no existe en Linux); se desempaca con `unzip` y se ejecuta `server/runtime/bin/java -jar server/cfdi-mcp-server.jar`, y lo usarán los plugins de Codex y Claude Code. El paquete de Windows aún está en prueba: se publica en las versiones rc y se confirma cuando alguien lo prueba en una Windows sin Java.

### Plugin para Claude Code y Codex (Mac con chip Apple)

Si usas Claude Code, instálalo desde su propio menú, sin Java ni editar archivos:

```
/plugin marketplace add crisscott/cfdi-assistant
/plugin install cfdi-assistant@cfdi-assistant
```

Claude Code te pregunta, de forma opcional, tu carpeta de facturas y tu API key. En Codex se instala desde la terminal con `codex plugin marketplace add crisscott/cfdi-assistant` y `codex plugin add cfdi-assistant@cfdi-assistant`; Codex no pide ajustes, así que el plugin lee las variables de entorno `CFDI_ASSISTANT_API_KEY` (opcional) y `CFDI_ASSISTANT_FOLDER` (opcional, tu carpeta de facturas) si las tienes definidas. Ignora `ANTHROPIC_API_KEY` a propósito, para que una key que ya usas en otra cosa no encienda la IA sin que lo decidas. La primera vez que arranca, el plugin **descarga el servidor** de la release del proyecto (unos 47 MB), comprueba su SHA-256 contra `SHA256SUMS` y lo guarda en la carpeta de datos del plugin; esa descarga es la única conexión a internet que hace, además de la API de Claude si pones una API key. Para Linux de 64 bits funcionará desde la primera release que publique su paquete; para Windows el plugin aún no está listo (usa el `.mcpb` de arriba o la CLI).

### Usar como librería de Java

La parte que valida está en [Maven Central](https://central.sonatype.com/artifact/dev.crisscott.cfdi/cfdi-core). Requiere Java 25 o posterior, no incluye la IA y no se conecta a internet:

```xml
<dependency>
  <groupId>dev.crisscott.cfdi</groupId>
  <artifactId>cfdi-core</artifactId>
  <version>0.11.0</version>
</dependency>
```

```java
Report report = new CfdiValidator().validate(Files.readAllBytes(Path.of("factura.xml")));
for (Finding finding : report.findings()) {
  System.out.println(finding.code().code() + ": " + Messages.message(finding, Language.ES));
}
```

Un `CfdiValidator` se puede compartir entre hilos. [cfdi-api](https://github.com/crisscott/cfdi-api) es un ejemplo completo.

## CLI

```sh
java -jar cfdi-<versión>.jar validate factura.xml [--lang es|en] [--format text|json] [--no-ai]
```

- `--format text` (por omisión) muestra el veredicto, cada hallazgo con su referencia al Anexo 20 y un resumen del CFDI; `--format json` imprime el reporte completo.
- Códigos de salida: `0` válido, `1` inválido, `2` error de uso o de lectura del archivo. Sirven para usarlo en scripts o en CI.

### Qué revisa

| Grupo | Códigos | Qué comprueba |
|---|---|---|
| XML | `XML-001` a `XML-003` | XML bien formado, tamaño máximo, sin DTD ni entidades externas (XXE) |
| Esquema | `XSD-001` a `XSD-003` | Estructura contra los XSD oficiales del CFDI 4.0 y de los complementos de pagos 2.0, nómina 1.2, comercio exterior 2.0 y Carta Porte 3.1; avisa de complementos que esta versión no valida |
| Sello | `SELLO-001` a `SELLO-004` | Certificado, NoCertificado, sello sobre la cadena original y vigencia del certificado |
| Totales | `TOTAL-001` a `TOTAL-011` | SubTotal, importe de cada concepto y de cada parte (Cantidad × ValorUnitario), Descuento, Total, decimales de la moneda, descuentos que exceden su importe y precios en cero |
| Impuestos | `IMP-001` a `IMP-021` | Traslados y retenciones del comprobante contra los de los conceptos y sus totales; importe de cada impuesto (Base × TasaOCuota); `ObjetoImp`, `TipoFactor` y `TasaOCuota` contra el catálogo `c_TasaOCuota`; impuestos repetidos y totales requeridos |
| Tipo de comprobante | `TIPO-001` a `TIPO-005` | Lo que no llevan los comprobantes de traslado, pago y nómina: forma y método de pago, SubTotal distinto de cero, descuentos e impuestos |
| Moneda | `MONEDA-001` a `MONEDA-004` | `TipoCambio` contra `Moneda` (MXN, XXX y otras divisas) y su patrón |
| Receptor extranjero | `EXT-001` a `EXT-008` | `ResidenciaFiscal` y `NumRegIdTrib` contra el RFC del receptor y el catálogo `c_Pais`; `Exportacion` contra el complemento de comercio exterior |
| Pedimentos | `ADUANA-001` a `ADUANA-005` | Año, aduana (`c_Aduana`), patente (`c_PatenteAduanal`) y consecutivo del `NumeroPedimento` (y del `NumPedimento` de Carta Porte); pedimento con comercio exterior |
| Terceros | `TERC-001`, `TERC-002` | `ACuentaTerceros` con el RFC del emisor o del receptor, y tercero extranjero sin régimen 616 |
| Productos y servicios | `PROD-001`, `PROD-002` | IVA que exige `c_ClaveProdServ` y complemento de hidrocarburos y petrolíferos |
| Catálogos | `CAT-001` a `CAT-005` | Forma y método de pago, uso del CFDI, régimen fiscal y RFC genérico |
| Comprobante global | `GLOBAL-001` a `GLOBAL-005` | Nodo `InformacionGlobal` en facturas a público en general: periodicidad, meses, año y régimen |
| Complemento de pagos | `PAGO-001` a `PAGO-038` | Recibo electrónico de pago (complemento de pagos 2.0): valores fijos del comprobante, forma de pago, monedas y equivalencias, montos y saldos, cuentas, cadena de pago, impuestos de los documentos relacionados y del pago, y totales |
| Complemento de nómina | `NOM-001` a `NOM-044` | Recibo de nómina (complemento de nómina 1.2): valores fijos del comprobante y su concepto, totales de la nómina, fechas, registro patronal, antigüedad, régimen y contrato, cuenta bancaria, entidad federativa, percepciones, deducciones, otros pagos, incapacidades y subsidio para el empleo |
| Complemento de comercio exterior | `CCE-001` a `CCE-035` | Exportaciones y traslados de mercancías (complemento de comercio exterior 2.0): tipo de comprobante y nodos que no van, traslados, convivencia con otros complementos, certificado de origen, exportador confiable e Incoterm, emisor, receptor, propietarios y destinatarios con sus domicilios (colonia y código postal contra `c_Colonia` y `c_CodigoPostal`), relación entre conceptos y mercancías, `TotalUSD`, `ValorDolares`, fracción arancelaria y datos aduaneros |
| Complemento Carta Porte | `CCP-001` a `CCP-062` | Traslado de mercancías (complemento Carta Porte 3.1): tipo de comprobante y conceptos, transporte internacional y régimen aduanero, `IdCCP`, ubicaciones con sus estaciones, distancias y domicilios (colonia y código postal contra `c_Colonia` y `c_CodigoPostal`), pesos y número de mercancías, material peligroso, datos de COFEPRIS e importación, documentación aduanera, medios de transporte (autotransporte, marítimo, aéreo y ferroviario) y figuras de transporte |

El reporte JSON trae `valido`, `hallazgos` (código, severidad, ruta, mensaje, referencia, valores esperado y encontrado) y `datos` (emisor, receptor, totales, impuestos, conceptos y timbre). El detalle está en la [spec](docs/specs/mvp.md#42-reporte).

### Revisar un mes completo

`cfdi month` cruza las facturas PPD de una carpeta con sus complementos de pago y dice cuáles seguían con saldo al cierre del mes, separadas en emitidas y recibidas:

```sh
java -jar cfdi-<versión>.jar month carpeta --month 2026-11 [--rfc RFC] [--lang es|en] [--format text|json]
```

```text
Emitidas: 2 facturas PPD, 1 pagada, 1 con saldo
  Saldo pendiente: 650.00 MXN

1 hallazgo
  [error] MES-002
    El complemento … parte de un saldo anterior de 700.00, pero la factura … debía 660.00.
```

| Código | Severidad | Qué detecta |
|---|---|---|
| `MES-001` | aviso | La factura que paga un complemento no está entre los comprobantes revisados |
| `MES-002` | error | El saldo anterior no es el que tenía la factura |
| `MES-003` | error | Una parcialidad está repetida |
| `MES-004` | error | Los pagos suman más de lo que se debía |
| `MES-005` | error | El complemento registra la factura en otra moneda |

- Lee los `.xml` que están directamente en la carpeta. Incluye también las facturas de meses anteriores que sigan abiertas y sus complementos.
- Una factura con saldo no es un error, porque quizá aún no se paga. Sale con `0` si todo cuadra, `1` si hay errores y `2` si no se pudo revisar.
- `--rfc` solo hace falta si no se puede deducir de quién son las facturas.
- **No consulta al SAT**, así que no detecta comprobantes cancelados. Tampoco revisa el sello ni las reglas de cada factura: para eso está `cfdi validate`.
- No usa internet ni IA.

### Explicaciones con IA (opcional)

Si defines `ANTHROPIC_API_KEY`, la CLI agrega a cada hallazgo una explicación y una sugerencia escritas por Claude, más un resumen del comprobante (en JSON: `explicaciones` y `resumen`). El veredicto, los hallazgos y el código de salida son los mismos con o sin IA.

- `--no-ai` la apaga aunque haya key.
- `CFDI_AI_MODEL` cambia el modelo (por omisión `claude-sonnet-5-5`); `CFDI_AI_TIMEOUT_SECONDS`, el límite de tiempo (30 s).
- Si la API falla o tarda de más, el reporte sale igual con los mensajes fijos y un aviso (`avisoIa` en JSON).

## Privacidad

Sin API key la herramienta no abre conexiones a internet. **Ojo:** si la usas desde un agente (Claude Desktop, Claude Code, Codex…), el reporte que devuelve, con el RFC y el nombre del emisor y el receptor, llega al proveedor del modelo de ese agente, igual que cualquier otra herramienta que el agente use. Lo mismo pasa con los **nombres de los archivos** que el agente lista de tu carpeta de facturas (a veces incluyen nombres de clientes), y con la revisión de un mes, que trae los RFC, nombres y saldos de todas las facturas pendientes de la carpeta. Si eso no te sirve, usa la CLI. Con la IA de la herramienta encendida, a la API de Claude (Anthropic) se envía solo esto:

- Los hallazgos: código, mensaje, referencia y valores esperado y encontrado.
- La etiqueta XML de cada nodo afectado, con sus atributos y sin sus hijos, `Sello` ni `Certificado`. Si el hallazgo es sobre el Receptor, por ejemplo, su etiqueta incluye el RFC y el nombre del receptor.
- Para el resumen: tipo, fecha, moneda, método de pago, montos y, de cada concepto, clave, descripción, cantidad e importe.

**Nunca** se envían el CFDI completo, el sello, el certificado ni el timbre. La primera vez que se usa, la CLI lo avisa en stderr; el aviso no se repite gracias a un archivo en `~/.config/cfdi-assistant/` (o `$XDG_CONFIG_HOME/cfdi-assistant`, o `CFDI_CONFIG_DIR`). El uso de la API se rige por los términos de Anthropic de tu cuenta.

## Servidor MCP

Servidor por stdio con cuatro herramientas de solo lectura:

| Herramienta | Entrada | Devuelve |
|---|---|---|
| `validate_cfdi` | `xml` (texto), `path` (archivo local) **o** `name` (archivo de tu carpeta de facturas); `lang` (`es` \| `en`) | El reporte JSON: `valido`, `hallazgos` y `datos` |
| `list_cfdi_files` | Ninguna | Los `.xml` de tu carpeta de facturas (nombre, tamaño y fecha; los 200 más recientes), sin su contenido |
| `review_month` | `month` (`AAAA-MM`), `rfc` (opcional), `lang` | La [revisión del mes](#revisar-un-mes-completo) de tu carpeta de facturas, con 200 pendientes como máximo |
| `explain_code` | `code` (por ejemplo `TOTAL-004` o `MES-002`), `lang` | Severidad, mensaje fijo y referencia oficial |

Usa rutas absolutas: el jar y los `path` se resuelven desde el directorio en que el cliente lanza el servidor.

**Carpeta de facturas.** Define la variable de entorno `CFDI_FOLDER` con la carpeta donde guardas tus facturas (el paquete para Claude Desktop la pide al instalarlo). `validate_cfdi` con `path` o `xml` no se limita a ella. `list_cfdi_files` las enumera, `validate_cfdi` valida una por su `name` y `review_month` revisa un mes completo. Por nombre solo se ven los `.xml` que están directamente en esa carpeta; los nombres con ruta (`../`, subcarpetas) y los enlaces que salen de ella se rechazan. Sin la variable, las tres devuelven un error que explica cómo configurarla.

La IA está **apagada** por omisión en el servidor, porque el agente que lo llama ya explica el reporte y así no se envía nada a la red. Para que `validate_cfdi` agregue `explicaciones` y `resumen`, arráncalo con `--ai` y con `ANTHROPIC_API_KEY` en su entorno. Aplica la misma política de privacidad que en la CLI.

**Claude Code**

```sh
claude mcp add cfdi -- java -jar /ruta/absoluta/cfdi-mcp-server-<versión>.jar
```

Agrega `--scope user` para tenerlo en todos tus proyectos. Revisa que esté conectado con `claude mcp list` o `/mcp`.

**Claude Desktop** (`claude_desktop_config.json`)

```json
{
  "mcpServers": {
    "cfdi": {
      "command": "java",
      "args": ["-jar", "/ruta/absoluta/cfdi-mcp-server-<versión>.jar"]
    }
  }
}
```

**Codex** (`~/.codex/config.toml`)

```toml
[mcp_servers.cfdi]
command = "java"
args = ["-jar", "/ruta/absoluta/cfdi-mcp-server-<versión>.jar"]
```

Después pídele al agente, por ejemplo: *"Valida /ruta/factura.xml con validate_cfdi y explícame los errores"*.

## Demo

Claude Code valida una factura con errores usando el servidor MCP, explica el hallazgo y, al corregir el XML, la herramienta detecta que el sello ya no corresponde. Guion y preparación en [`docs/demo.md`](docs/demo.md).

![Demo del Asistente CFDI desde Claude Code](docs/demo/salida.gif)

## Arquitectura

```text
cfdi-core   Validación determinista. Sin red ni IA.
  xml/        Lectura segura (sin DTD ni XXE) y validación contra los XSD del SAT
  cadena/     Cadena original con el XSLT oficial (Saxon-HE)
  sello/      Certificado, NoCertificado, firma del sello y vigencia
  rules/      Totales, impuestos, catálogos y comprobante global del Anexo 20
  extract/    Datos clave del comprobante
  report/     Hallazgos, mensajes ES/EN y reporte JSON
  month/      Revisión del mes: facturas PPD contra sus complementos de pago
  sat/        XSD y XSLT oficiales del SAT, empaquetados
cfdi-ai     Explicaciones opcionales con Claude (API de Messages por HTTP, sin SDK), detrás de una interfaz
cfdi-cli    Comandos `cfdi validate` y `cfdi month` (picocli)
cfdi-mcp    Servidor MCP por stdio (SDK oficial de MCP para Java)
```

El flujo es siempre el mismo: lectura → esquema → sello → totales e impuestos → catálogos → datos. Si falla la lectura o el esquema, se detiene ahí; si no, junta todos los hallazgos. La capa de IA recibe el reporte terminado y solo puede agregar texto en campos aparte.

Las reglas se verificaron contra fuentes públicas del SAT: el Anexo 20 publicado en el DOF, la guía de llenado del CFDI 4.0 y el catálogo `catCFDI`. Los XSD y el XSLT incluidos se listan con su SHA-256 en [`docs/sat-resources.md`](docs/sat-resources.md). Las pruebas usan el certificado de prueba que publica el SAT y CFDIs generados y firmados en las propias pruebas.

## Fuera de alcance

No timbra, no se conecta a PACs ni al SAT, no consulta si un CFDI está cancelado y no guarda CFDIs. Solo usa información pública del SAT y datos de prueba.

## Compilar desde el código

```sh
./mvnw verify                    # compila y corre las pruebas
./mvnw -B package -DskipTests    # solo los jars
```

Quedan en `cfdi-cli/target/cfdi-<versión>.jar` y `cfdi-mcp/target/cfdi-mcp-server-<versión>.jar`. Las releases se publican solas al crear un tag `vX.Y.Z` en `main` (`.github/workflows/release.yml`).

Las specs están en [`docs/specs/`](docs/specs/) (v0.1 y v0.2) y en [`specs/`](specs/) (una por cambio desde v0.2), la constitución del proyecto en [`.specify/memory/constitution.md`](.specify/memory/constitution.md), el plan en [`docs/plan.md`](docs/plan.md) y las reglas para contribuir (personas y agentes de IA) en [`AGENTS.md`](AGENTS.md).

---

## English

**CFDI Assistant** validates Mexican CFDI 4.0 e-invoices and explains the errors in plain Spanish or English. It works as a command-line tool and as an **MCP server**, so agents such as Claude Code, Claude Desktop or Codex can use it as a tool.

**How it works.** Validation is deterministic: secure XML parsing, the official SAT XSD schemas, the cadena original from the official XSLT, seal (sello) verification against the certificate, and Annex 20 business rules for totals, taxes, catalogs, comprobante type, exchange rate, foreign receivers, line items, global invoices (público en general), the payments complement 2.0 (recibo electrónico de pago), the payroll complement 1.2 (recibo de nómina), the foreign trade complement 2.0 (comercio exterior) and the Carta Porte complement 3.1 (goods transport). The optional AI layer only explains the findings and never decides whether an invoice is valid; a test guarantees that the verdict and findings are identical with or without AI. Without an API key the tool is fully functional and works offline.

**Download.** Java 25 or later. Get `cfdi-<version>.jar` (CLI) and `cfdi-mcp-server-<version>.jar` (MCP server) from the [latest release](https://github.com/crisscott/cfdi-assistant/releases/latest) and check them with `SHA256SUMS`.

**CLI.** `java -jar cfdi-<version>.jar validate invoice.xml --lang en [--format json] [--no-ai]`. Exit codes: `0` valid, `1` invalid, `2` usage or read error. The JSON report has `valido`, `hallazgos` (code, severity, path, message, Annex 20 reference, expected and found values) and `datos`. Finding codes cover XML safety (`XML-*`), schema (`XSD-*`), seal (`SELLO-*`), totals (`TOTAL-*`), taxes (`IMP-*`), catalogs (`CAT-*`), comprobante type (`TIPO-*`), currency and exchange rate (`MONEDA-*`), foreign receivers and exports (`EXT-*`), customs numbers (`ADUANA-*`), third parties (`TERC-*`), product keys (`PROD-*`), global invoices (`GLOBAL-*`), the payments complement (`PAGO-*`), the payroll complement (`NOM-*`), the foreign trade complement (`CCE-*`) and the Carta Porte complement (`CCP-*`).

**Month review.** `java -jar cfdi-<version>.jar month folder --month 2026-11 [--rfc RFC] [--lang en]` matches the PPD invoices of a folder with their payment complements and lists the ones with a balance at the end of the month, issued and received apart. Codes `MES-001` to `MES-005` flag complements that do not match: a missing invoice, a wrong previous balance, a repeated installment, payments above the balance or another currency. A pending invoice is not an error. It uses no network or AI, so it cannot tell whether an invoice was cancelled.

**Java library.** The validator is on [Maven Central](https://central.sonatype.com/artifact/dev.crisscott.cfdi/cfdi-core) as `dev.crisscott.cfdi:cfdi-core:0.11.0` (Java 25 or later, no AI, no network). Call `new CfdiValidator().validate(xmlBytes)` and read `report.findings()`; `Messages.message(finding, Language.EN)` gives the text in English.

**Optional AI.** With `ANTHROPIC_API_KEY` set, the CLI adds a Claude explanation and fix suggestion per finding plus a short summary (`explicaciones`, `resumen`). `--no-ai` turns it off; `CFDI_AI_MODEL` (default `claude-sonnet-5-5`) and `CFDI_AI_TIMEOUT_SECONDS` (default 30) tune it. If the API fails, the report is still printed with the fixed messages and a warning.

**Privacy.** Without a key nothing leaves your machine. With the AI on, only the findings, the XML tag of each affected node (attributes only, without children, `Sello` or `Certificado`; a finding about the receiver includes the receiver's tax ID and name) and, for the summary, type, date, currency, amounts and line items are sent to the Claude API. The full CFDI, seal, certificate and stamp are never sent. The CLI shows this notice on first use.

**MCP server.** Tools: `validate_cfdi` (`xml`, `path` or `name`, plus `lang`), `list_cfdi_files`, `review_month` (`month`, `rfc`, `lang`; works on the invoice folder) and `explain_code` (`code`, `lang`), all read-only. Set `CFDI_FOLDER` to your invoice folder and the agent can list its `.xml` files and validate one by name, with no paths and nothing outside that folder (the Claude Desktop package asks for it at install time). The AI is off by default; start the server with `--ai` and `ANTHROPIC_API_KEY` to add explanations. Add it to Claude Code with `claude mcp add cfdi -- java -jar /absolute/path/cfdi-mcp-server-<version>.jar`; the Claude Desktop and Codex settings above work the same way. A recorded demo is in [`docs/demo.md`](docs/demo.md).

**Install without a terminal.** On a Mac with Apple silicon or 64-bit Windows, download `cfdi-assistant-<version>-macos-arm64.mcpb` or `cfdi-assistant-<version>-windows-x64.mcpb` from the latest release, open it and accept the install in Claude Desktop. It bundles its own Java; the API key field is optional. On 64-bit Linux the release ships `cfdi-assistant-<version>-linux-x64.mcpb`, the same server with its own Java (not a desktop extension; unzip it and run `server/runtime/bin/java -jar server/cfdi-mcp-server.jar`). No Intel Mac package yet; the Windows package is still being tested on a machine without Java. Note that when an agent calls the tool, the report (including issuer and receiver tax IDs and names; for a month review, those of every pending invoice in the folder) reaches that agent's model provider; the CLI keeps everything local.

**Claude Code and Codex plugin (Mac with Apple silicon).** In Codex, run `codex plugin marketplace add crisscott/cfdi-assistant` and `codex plugin add cfdi-assistant@cfdi-assistant`; Codex asks for no settings, so the plugin reads the optional `CFDI_ASSISTANT_API_KEY` and `CFDI_ASSISTANT_FOLDER` environment variables (it deliberately ignores `ANTHROPIC_API_KEY`, so a key you use elsewhere never turns the AI on by surprise). In Claude Code, run `/plugin marketplace add crisscott/cfdi-assistant` and `/plugin install cfdi-assistant@cfdi-assistant`. The folder and API key settings are optional. On first start the plugin downloads the server from the project's release (about 47 MB), checks its SHA-256 against `SHA256SUMS` and keeps it in the plugin's data folder; that download is its only network access besides the Claude API when a key is set. Linux (64-bit) will work from the first release that ships its package; the Windows plugin is not ready yet.

**Out of scope.** It does not stamp invoices, talk to PACs or the SAT, or check an invoice's status, and it stores nothing. It only uses public SAT information and test data.

**Build.** `./mvnw verify` (Java 25). Releases are published automatically from `vX.Y.Z` tags on `main`.

## Licencia / License

[MIT](LICENSE). Los recursos públicos del SAT incluidos se detallan en [`NOTICE`](NOTICE). / The public SAT resources included are listed in `NOTICE`.
