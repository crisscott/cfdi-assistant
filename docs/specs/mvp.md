# Spec: Asistente CFDI v0.1 (MVP)

Estado: **aprobada** (2026-12-05).
Origen: spec §4.5 del portafolio (`crisscott/mi-portafolio-landing-astro`, `docs/specs/redesign-ai-first.md`).

## 1. Objetivo

Una herramienta open source que **valida CFDI 4.0 (XML) y explica los problemas en lenguaje claro**, en español o inglés. Se usa desde la terminal (CLI) y como **servidor MCP**, para que agentes como Claude Code, Claude Desktop o Codex validen CFDIs como herramienta.

Principio central: **la validación es determinista; la IA solo explica.** El resultado `valido: true/false` nunca depende de un LLM.

Quién lo usa: desarrolladores que generan o reciben CFDIs y quieren saber por qué uno está mal, sin leer el Anexo 20 completo.

Además, es el caso de estudio destacado del portafolio (T19): necesita una versión pública, un README claro y una demo grabada desde un agente.

## 2. Supuestos

- Solo CFDI **4.0** (comprobante base). La versión 3.3 ya no es vigente.
- Solo información pública del SAT (Anexo 20, XSD, XSLT, catálogos y CSD de prueba) y datos ficticios.
- Funciona **sin red** en tiempo de ejecución: los XSD y XSLT del SAT van incluidos en el proyecto. La única llamada externa es la API de Claude, y solo si la IA está activa.
- El usuario corre Java 25 o usa el jar publicado.

## 3. Capacidades

| Módulo Maven | Qué hace | Depende de |
|---|---|---|
| `cfdi-core` | Parseo seguro, XSD, cadena original, sello, reglas de negocio, extracción de datos y reporte | Saxon-HE |
| `cfdi-ai` | Explicaciones y sugerencias con la API de Claude (opcional) | `cfdi-core`, Jackson 3 (cliente HTTP propio desde v0.2) |
| `cfdi-cli` | Comando `cfdi validate` | `cfdi-core`, `cfdi-ai`, picocli |
| `cfdi-mcp` | Servidor MCP por stdio | `cfdi-core`, `cfdi-ai`, SDK oficial de MCP para Java |

`cfdi-core` no conoce a ningún LLM: se puede usar como librería sin la IA.

## 4. Alcance de v0.1

### 4.1 Validación determinista (`cfdi-core`)

Se ejecuta en este orden; si un paso falla de forma que impide los siguientes (por ejemplo, XML mal formado), se detiene y lo reporta.

1. **Lectura segura del XML:** sin entidades externas ni DTD (protección XXE), tamaño máximo configurable (2 MB por omisión), UTF-8.
2. **Estructura (XSD):** contra `cfdv40.xsd` y `catCFDI.xsd`/`tdCFDI.xsd` oficiales. Los complementos (Pagos, Nómina, etc.) no se validan en v0.1: se reportan como aviso "complemento presente, no validado".
3. **Cadena original:** con el XSLT oficial `cadenaoriginal_4_0.xslt` (XSLT 2.0, Saxon-HE). Los `xsl:include`/`import` del SAT se resuelven contra copias locales.
4. **Sello del emisor:**
   - decodifica el atributo `Certificado` (X.509 en base64);
   - comprueba que `NoCertificado` coincide con el número de serie del certificado;
   - verifica `Sello` como SHA256withRSA sobre la cadena original;
   - avisa si `Fecha` cae fuera de la vigencia del certificado.
5. **Reglas de negocio** (lista cerrada en v0.1, cada una con código estable):
   - `SubTotal` = suma de `Importe` de los conceptos;
   - `Importe` de cada concepto = `Cantidad` × `ValorUnitario`, con la tolerancia de redondeo del Anexo 20;
   - `Descuento` del comprobante = suma de descuentos de los conceptos;
   - totales de traslados y retenciones del nodo `Impuestos` = suma por concepto, agrupada por impuesto, tipo de factor y tasa;
   - `Total` = `SubTotal` − `Descuento` + traslados − retenciones;
   - decimales de los importes según la moneda (MXN: 2);
   - `MetodoPago` = PPD exige `FormaPago` = 99;
   - `UsoCFDI` compatible con `RegimenFiscalReceptor` (tabla del catálogo `c_UsoCFDI`);
   - RFC genérico `XAXX010101000` solo con los valores que permite el Anexo 20.
6. **Extracción de datos clave** a JSON, de forma determinista: emisor, receptor, fechas, moneda, totales, impuestos y conceptos.

### 4.2 Reporte

Un modelo único que usan la CLI, el servidor MCP y la capa de IA, serializable a JSON con versión de esquema (`"schemaVersion": "1"`):

- `idioma`: `es` o `en`, el idioma de `mensaje` y `referencia`.
- `valido`: `true` solo si no hay hallazgos de severidad `error`.
- `hallazgos[]`: `codigo` estable (por ejemplo `XSD-001`, `SELLO-002`, `TOTAL-003`), `severidad` (`error` | `aviso`), `ruta` (XPath del nodo), `mensaje` (texto fijo en ES y EN), `referencia` (sección del Anexo 20 o regla), los valores involucrados (`esperado`, `encontrado`) y, si aplica, el `detalle` técnico del validador. Los campos sin valor se omiten.
- `datos`: lo extraído en el paso 6, con los nombres de atributo del Anexo 20 en camelCase (`emisor`, `receptor`, `totales`, `impuestos`, `conceptos`, `complementos`, `timbre`…). Los valores se copian tal como vienen en el XML, como texto, sin recalcular ni cambiar el formato. Se omite si el XML no se pudo leer como CFDI 4.0.
- `explicaciones` (solo con IA): por hallazgo, `indice` (su posición en `hallazgos`), `codigo`, `explicacion` en lenguaje claro y `sugerencia` de corrección.
- `resumen` (solo con IA): una o dos oraciones sobre el comprobante.
- `avisoIa` (solo si la IA falló): por qué no hay explicaciones.

Los mensajes fijos de cada código viven en archivos de recursos ES/EN, no dentro del código de validación.

### 4.3 Capa de IA (`cfdi-ai`), opcional

- Se activa si existe `ANTHROPIC_API_KEY`; se puede apagar con `--no-ai`. Sin ella, todo funciona y la salida trae los mensajes fijos.
- Por cada hallazgo genera: explicación en el idioma pedido (`--lang es|en`) y sugerencia de corrección.
- Genera un resumen breve del comprobante en lenguaje natural.
- **Privacidad:** al LLM solo se envían los hallazgos, sus valores y el fragmento XML del nodo afectado (la etiqueta con sus atributos, sin hijos, sin `Sello` ni `Certificado`); nunca el CFDI completo. Para el resumen se agregan datos que no identifican a nadie: tipo, fecha, moneda, método de pago, montos, y de cada concepto su clave, descripción, cantidad e importe. No se envían RFC, nombres ni domicilios fuera del fragmento del nodo afectado. La CLI lo avisa la primera vez y el README lo documenta.
- Modelo configurable con `CFDI_AI_MODEL` (por omisión, el Sonnet vigente de Claude: `claude-sonnet-5-5`). Límite de tiempo con `CFDI_AI_TIMEOUT_SECONDS` (30 s por omisión).
- La respuesta del modelo es una salida estructurada (esquema JSON fijo), con esfuerzo `low` y respaldo del lado del servidor si el modelo rechaza la petición.
- Si la API falla o tarda más del límite, el reporte se entrega igual, con los mensajes fijos y un aviso.
- La IA no modifica `valido` ni los hallazgos. Una prueba lo garantiza.

### 4.4 CLI (`cfdi-cli`)

```
cfdi validate <archivo.xml> [--lang es|en] [--format text|json] [--no-ai]
```

- Salida `text` legible por omisión; `json` imprime el reporte de §4.2.
- Códigos de salida: `0` válido, `1` inválido, `2` error de uso o de lectura.
- Se distribuye como jar ejecutable en GitHub Releases.

### 4.5 Servidor MCP (`cfdi-mcp`)

- Transporte stdio, con el SDK oficial de MCP para Java.
- Herramienta `validate_cfdi`: recibe el XML como texto (o una ruta local) y `lang`; devuelve el reporte de §4.2.
- Herramienta `explain_code`: recibe un código de hallazgo y devuelve su descripción fija y la referencia del Anexo 20.
- Por omisión la IA está **apagada** en MCP: el agente que llama ya es un LLM y explica con el reporte. Se enciende arrancando el servidor con `--ai` (y `ANTHROPIC_API_KEY`).
- README con la configuración para Claude Code, Claude Desktop y Codex.

### 4.6 Datos de prueba

- CFDIs ficticios firmados con los **CSD de prueba que publica el SAT**.
- Un generador de fixtures en `src/test` (no en el jar) que arma y firma los XML de prueba: uno válido por tipo (Ingreso, Egreso) y uno por cada código de hallazgo.
- Ningún RFC, nombre o dato real.

## 5. Fuera de alcance (v0.1)

- Timbrado, integración con PACs y validación del Timbre Fiscal Digital.
- Consulta de estatus ante el SAT, lista LCO y revocación de certificados.
- Validación de complementos (Pagos 2.0, Nómina, Comercio Exterior…).
- Catálogos grandes del SAT (`c_ClaveProdServ`, `c_CodigoPostal`…) y validaciones que dependen de ellos. Candidatos para v0.2.
- Almacenamiento de CFDIs, interfaz web, API HTTP y datos fiscales reales.

## 6. Stack

- Java 25 LTS, Maven multi-módulo con wrapper (`./mvnw`).
- Saxon-HE (XSLT 2.0), JAXP para XSD, `java.security` para el sello.
- Jackson 3 (`tools.jackson`) para JSON; es el mismo que usa el SDK de MCP.
- SDK oficial de MCP para Java y picocli. (El SDK de Anthropic para Java se usó en v0.1; desde v0.2 la API de Claude se llama con `java.net.http`, ver `v0.2.md` §3.1.)
- Pruebas: JUnit (Jupiter) y AssertJ.
- Licencia MIT. Los XSD y XSLT del SAT incluidos son documentos públicos del SAT; se registra su origen y fecha de descarga en `NOTICE`.
- Publicar `cfdi-core` en Maven Central (desde v0.11, ver `specs/026-maven-central/`): `maven-source-plugin`, `maven-javadoc-plugin`, `maven-gpg-plugin` y `central-publishing-maven-plugin`. Solo se usan con el perfil `maven-central`.

Cualquier dependencia fuera de esta lista se pregunta antes de agregarla.

## 7. Criterios de aceptación

1. `./mvnw verify` pasa en CI (GitHub Actions, Java 25) en cada PR.
2. Cada código de hallazgo tiene al menos un fixture que lo provoca y una prueba que lo comprueba; el CFDI válido de ejemplo no produce errores.
3. La cadena original generada para los fixtures coincide byte a byte con la que produce el XSLT oficial del SAT.
4. Un CFDI con el sello alterado en un carácter da `SELLO-*` y `valido: false`.
5. Con la IA apagada o sin `ANTHROPIC_API_KEY`, la CLI y el servidor MCP funcionan completos y sin acceso a red.
6. Una prueba comprueba que, con la IA encendida (cliente simulado), `valido` y `hallazgos` son idénticos a la ejecución sin IA.
7. Un XML con una entidad externa (XXE) se rechaza sin leer el recurso.
8. `cfdi validate` respeta los códigos de salida 0/1/2.
9. El servidor MCP se conecta desde Claude Code con la configuración del README y `validate_cfdi` devuelve el reporte.
10. Existe la release `v0.1.0` con el jar, un README bilingüe (ES primero) y una demo grabada usándolo desde un agente.

## 8. Límites del proyecto

- Nada de código, nombres internos ni datos de empleadores actuales o anteriores. Solo fuentes públicas del SAT.
- Sin teléfono ni ubicación del autor en el repo.
- Nada de commits directos a `main`; todo por PR pequeño.

## 9. Decisiones registradas

| # | Pregunta | Decisión |
|---|---|---|
| 1 | Repositorio | `crisscott/cfdi-assistant`, público |
| 2 | Alcance de v0.1 | Todo §4.5 del portafolio, por fases; catálogos grandes del SAT en v0.2 |
| 3 | Build y licencia | Maven con wrapper; MIT |
| 4 | IA en el producto | Opcional: sin `ANTHROPIC_API_KEY` todo funciona; en MCP, apagada por omisión |
| 5 | Extracción a JSON | Determinista en `cfdi-core`; la IA solo genera el resumen en lenguaje natural |
| 6 | Publicación | Solo jar en GitHub Releases en v0.1; Maven Central o JBang después |
| 7 | Primer commit | Un commit vacío en `main` para crear el repo; todo lo demás entra por PR |
| 8 | Librería JSON | Jackson 3 en `cfdi-core` (decidido en T2) |
