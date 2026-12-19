# Plan: Asistente CFDI v0.1

Spec: [`docs/specs/mvp.md`](specs/mvp.md). Cada tarea es un PR desde una rama `feat/`, `fix/`, `chore/` o `docs/` hacia `main`, y se verifica con `./mvnw verify`.

## Fase 0 · Esqueleto

- [x] **T0 · Esqueleto del repo** (`chore/skeleton`). README, LICENSE (MIT), NOTICE, `AGENTS.md` + `CLAUDE.md`, `.gitignore`, Maven wrapper, `pom.xml` padre con los 4 módulos vacíos, CI (`./mvnw verify` con Java 25) y Dependabot con espera de 7 días.
  - Verifica: CI en verde en el PR.

## Fase 1 · Validación determinista (`cfdi-core`)

- [x] **T1 · Recursos del SAT** (`feat/sat-resources`). Copias locales de `cfdv40.xsd`, `catCFDI.xsd`, `tdCFDI.xsd` y `cadenaoriginal_4_0.xslt` con sus includes; resolvedor que nunca sale a la red; origen y fecha en `NOTICE`.
  - Verifica: prueba que carga el XSD y compila el XSLT sin red.
- [x] **T2 · Modelo de reporte** (`feat/report-model`). `Reporte`, `Hallazgo`, severidades, catálogo de códigos con mensajes ES/EN en recursos, serialización JSON con `schemaVersion`.
  - Verifica: prueba de serialización y de que todo código tiene mensaje en ES y EN.
- [x] **T3 · Fixtures firmados** (`feat/fixtures`). CSD de prueba del SAT y generador de CFDIs ficticios firmados (Ingreso y Egreso válidos).
  - Verifica: los fixtures válidos pasan el XSD.
- [x] **T4 · Lectura segura y XSD** (`feat/xsd-validation`). Parseo sin DTD/XXE, límite de tamaño, validación XSD con ruta del nodo, aviso de complementos no validados.
  - Verifica: fixtures `XSD-*` y prueba de XXE (criterio 7).
- [x] **T5 · Cadena original** (`feat/cadena-original`). Transformación con Saxon-HE.
  - Verifica: coincidencia byte a byte con cadenas de referencia (criterio 3).
- [x] **T6 · Sello** (`feat/sello`). Certificado, `NoCertificado`, SHA256withRSA y vigencia.
  - Verifica: fixtures `SELLO-*`, incluido el sello alterado (criterio 4).
- [x] **T7 · Reglas de importes e impuestos** (`feat/rules-totals`). SubTotal, importes, descuentos, impuestos agrupados, Total y decimales por moneda.
  - Verifica: un fixture por código `TOTAL-*`/`IMP-*`.
- [x] **T8 · Reglas de catálogo** (`feat/rules-catalog`). PPD→99, UsoCFDI vs RegimenFiscalReceptor, RFC genérico.
  - Verifica: un fixture por código `CAT-*`.
- [x] **T9 · Extracción de datos** (`feat/extract`). Datos clave a JSON y orquestador `CfdiValidator` que une T4–T8.
  - Verifica: prueba de extremo a extremo sobre los fixtures (criterio 2).

## Fase 2 · Interfaces

- [x] **T10 · CLI** (`feat/cli`). `cfdi validate` con picocli, salida `text`/`json`, `--lang`, códigos 0/1/2, jar ejecutable.
  - Verifica: pruebas de códigos de salida (criterio 8).
- [x] **T11 · Servidor MCP** (`feat/mcp-server`). stdio, `validate_cfdi` y `explain_code`, configuración para Claude Code, Claude Desktop y Codex en el README.
  - Verifica: prueba con cliente MCP en proceso y prueba manual desde Claude Code (criterio 9).

## Fase 3 · IA

- [x] **T12 · Capa de IA** (`feat/ai-explain`). Cliente de Claude detrás de una interfaz, explicaciones y sugerencias por hallazgo, resumen, `--no-ai`, límite de tiempo, aviso de privacidad, solo fragmentos al LLM.
  - Verifica: prueba con cliente simulado de que `valido`/`hallazgos` no cambian (criterio 6) y de que sin key no hay llamadas de red (criterio 5).
  - Nota: el módulo trae el aviso de privacidad y la configuración; la opción `--no-ai` y la conexión con la CLI y el MCP quedan en T13.
- [x] **T13 · IA en CLI y MCP** (`feat/ai-wiring`). Conectar T12 a la CLI (encendida si hay key) y al MCP (apagada por omisión).
  - Verifica: prueba manual con una API key real (hecha por Cristopher el 2026-12-10 con IMP-002: explicación, sugerencia y resumen correctos). Automatizado: pruebas con modelo simulado en CLI (`--no-ai`, aviso una vez, JSON y texto) y MCP (apagada por omisión, `--ai`).

## Fase 4 · Publicación

- [x] **T14 · Release** (`chore/release`). Workflow que publica el jar al crear un tag `v*`.
  - Verifica: release `v0.1.0-rc.1` de prueba.
  - Hecho: `.github/workflows/release.yml` y `scripts/set-release-version.sh` (probados en local con 0.1.0-rc.1). Prerelease `v0.1.0-rc.1` publicada el 2026-12-10; jars y SHA256SUMS comprobados.
- [x] **T15 · README y demo** (`docs/readme-demo`). README bilingüe con uso, arquitectura y privacidad; demo grabada desde un agente.
  - Verifica: criterio 10 y release `v0.1.0`.
  - Hecho: README bilingüe (descarga, uso, qué revisa, privacidad, MCP, arquitectura) y guion de la demo en `docs/demo.md`. Demo grabada por Cristopher (`docs/demo/salida.gif`, salida revisada contra los fixtures). El tag `v0.1.0` se crea en main al fusionar este PR.

Al cerrar T15 se avisa al portafolio para su tarea T19 (caso de estudio), que vive en el repo del portafolio.

# Plan: Asistente CFDI v0.2

Spec: [`docs/specs/v0.2.md`](specs/v0.2.md). Mismas reglas que v0.1: un PR por tarea y `./mvnw verify` en cada una.

## Fase 5 · Jar ligero

- [x] **T16 · Spec v0.2** (`docs/spec-v0.2`). Spec, este plan, la regla de español de México en `AGENTS.md` y `docs/anexo20/` con los fragmentos que respaldan las reglas.
  - Verifica: spec aprobada por Cristopher; reglas de §3.2 y §3.3 confirmadas contra el Anexo 20.
- [x] **T17 · Cliente HTTP para Claude** (`feat/ai-http-client`). Cliente con `java.net.http` y Jackson 3 detrás de `ModelClient`; se quita el SDK de Anthropic del `pom.xml` y de `docs/specs/mvp.md` §6.
  - Verifica: criterios 3 y 4 de la spec.
  - Hecho: prueba manual con una API key real hecha por Cristopher el 2026-12-10 (explicación, sugerencia y resumen correctos).
- [x] **T18 · Tamaño de los jars** (`chore/jar-size`). Filtros del shade, revisión de `reactor-core` y tamaño de cada jar en las notas de la release.
  - Verifica: criterio 2 con una release `rc` de prueba.
  - Hecho: se excluyen del shade los DTD de W3C de `xmlresolver` (artefacto `data`) y se fija `reactor-core` 3.9.0 estable (el SDK de MCP pedía `3.9.0-RC1`). Jars: CLI 9.8 MB, MCP 13.6 MB. `scripts/jar-sizes.sh` falla en CI y en la release si un jar pasa de 20 MB y escribe los tamaños en las notas. La release `rc` de prueba queda para T21.

## Fase 6 · Reglas nuevas

- [x] **T19 · Comprobante global** (`feat/rules-global`). Reglas confirmadas contra el Anexo 20 y códigos `GLOBAL-*`.
  - Verifica: criterio 5 para `GLOBAL-*` y criterio 7.
- [x] **T20 · Límites de impuestos por concepto** (`feat/rules-tax-limits`). `IMP-005` e `IMP-006`.
  - Verifica: criterios 5 y 6 para `IMP-005`/`IMP-006` y criterio 7.

## Fase 7 · Publicación

- [x] **T21 · Release v0.2.0** (`chore/release-v0.2`). README con los códigos nuevos y la IA sin SDK; notas de la release.
  - Verifica: criterio 8.
  - Hecho: release [`v0.2.0`](https://github.com/crisscott/cfdi-assistant/releases/tag/v0.2.0) del 2026-12-11 con notas que listan los 7 códigos nuevos (`docs/releases/v0.2.0.md`). La `rc` de prueba de T18 es `v0.2.0-rc.2` (CLI 9.8 MB, MCP 13.6 MB); `v0.2.0-rc.1` falló porque el `pom.xml` seguía en `0.1.0-SNAPSHOT` (corregido en #25). La versión en desarrollo pasa a `0.3.0-SNAPSHOT`.

# Plan: Asistente CFDI v0.3

Desde v0.3 cada cambio sigue GitHub Spec Kit; la spec, el plan y las tareas de cada uno están en `specs/NNN-*/`.

## Fase 8 · Reglas del Anexo 20

- [x] **Spec 003 · Impuestos por concepto** (`feat/rules-concept-taxes`, #27). `IMP-007` a `IMP-017`: `ObjetoImp`, `TipoFactor` y `TasaOCuota` contra `c_TasaOCuota`.
- [x] **Spec 004 · Impuestos del comprobante** (`feat/rules-comprobante-taxes`, #28). `IMP-018` a `IMP-021` y `TOTAL-005` ampliado.
- [x] **Spec 005 · Tipo de comprobante y moneda** (`feat/rules-tipo-moneda`, #29). `TIPO-001` a `TIPO-005`, `MONEDA-001` a `MONEDA-004`; `TOTAL-001` solo para I, E y N.
- [x] **Spec 006 · Descuentos y ValorUnitario** (`feat/rules-descuentos-valor-unitario`, #30). `TOTAL-006` a `TOTAL-010`.

## Fase 9 · Publicación

- [x] **README y notas** (`docs/v0.3`). Tabla de códigos del README, `docs/releases/v0.3.0.md` y este plan.
- [x] **Release v0.3.0**. Tag `v0.3.0` en `main` (el workflow toma la versión del tag).
  - Hecho: release [`v0.3.0`](https://github.com/crisscott/cfdi-assistant/releases/tag/v0.3.0) del 2026-12-14 (CLI 9.8 MB, MCP 13.6 MB; `SHA256SUMS` verificado). La versión en desarrollo pasa a `0.4.0-SNAPSHOT`.

# Plan: Asistente CFDI v0.4

Igual que v0.3: una spec de Spec Kit por cambio en `specs/NNN-*/`.

## Fase 10 · Últimos candidatos de la Matriz

- [x] **Spec 007 · Receptor extranjero y comercio exterior** (`feat/rules-receptor-extranjero`, #33). `EXT-001` a `EXT-008`; `CFDI140224` y `CFDI140225` pasan a "Fuera de alcance".
- [x] **Spec 008 · Terceros, partes y pedimentos** (`feat/rules-terceros-partes-pedimentos`, #34). `ADUANA-001` a `ADUANA-005`, `TERC-001`, `TERC-002` y `TOTAL-011`.
- [x] **Spec 009 · ClaveProdServ** (`feat/rules-clave-prod-serv`, #35). `PROD-001` y `PROD-002`; `CFDI40163` sin datos en el catálogo.

## Fase 11 · Publicación

- [x] **README y notas** (`docs/v0.4`). Tabla de códigos del README, `docs/releases/v0.4.0.md` y este plan.
- [x] **Release v0.4.0**. Tag `v0.4.0` en `main`.
  - Hecho: release [`v0.4.0`](https://github.com/crisscott/cfdi-assistant/releases/tag/v0.4.0) del 2026-12-14 (CLI 9.8 MB, MCP 13.6 MB; `SHA256SUMS` verificado). La versión en desarrollo pasa a `0.5.0-SNAPSHOT`.

# Plan: Asistente CFDI v0.5

Igual que v0.4: una spec de Spec Kit por cambio en `specs/NNN-*/`. El complemento elegido es el de pagos 2.0.

## Fase 12 · Complemento de pagos 2.0

- [x] **Spec 010 · Esquema y comprobante de pago** (`feat/pagos-esquema`, #38). `XSD-003` y `PAGO-001` a `PAGO-007`.
- [x] **Spec 011 · Montos, monedas y cuentas** (`feat/pagos-montos`, #39). `PAGO-008` a `PAGO-023`; `CRP20275` a `CRP20277` quedan como "No aplica" (fórmula solo en imagen).
- [x] **Spec 012 · Impuestos y totales** (`feat/pagos-impuestos`, #40). `PAGO-024` a `PAGO-038`; la Matriz del complemento queda sin candidatos.

## Fase 13 · Publicación

- [x] **README y notas** (`docs/v0.5`). Tabla de códigos del README, `docs/releases/v0.5.0.md` y este plan.
- [x] **Release v0.5.0**. Tag `v0.5.0` en `main`.
  - Hecho: release [`v0.5.0`](https://github.com/crisscott/cfdi-assistant/releases/tag/v0.5.0) del 2026-12-14 (CLI 9.9 MB, MCP 13.7 MB; `SHA256SUMS` verificado). La versión en desarrollo pasa a `0.6.0-SNAPSHOT`.

# Plan: Asistente CFDI v0.6

Igual que v0.5: una spec de Spec Kit por cambio en `specs/NNN-*/`. El complemento elegido es el de nómina 1.2.

## Fase 14 · Complemento de nómina 1.2

- [x] **Spec 013 · Esquema y comprobante de nómina** (`feat/nomina-esquema`, #43). `XSD-003` y `NOM-001` a `NOM-011`.
- [x] **Spec 014 · Datos, emisor y receptor** (`feat/nomina-datos`, #44). `NOM-012` a `NOM-027`; `NOM64` (dígito de control de la CLABE) queda como "No aplica".
- [x] **Spec 015 · Percepciones, deducciones y otros pagos** (`feat/nomina-percepciones`, #45). `NOM-028` a `NOM-044`; `NOM101` y `NOM108` (límites del subsidio) quedan fuera de alcance y la Matriz queda sin candidatos.

## Fase 15 · Publicación

- [x] **README y notas** (`docs/v0.6`). Tabla de códigos del README, `docs/releases/v0.6.0.md` y este plan.
- [x] **Release v0.6.0**. Tag `v0.6.0` en `main`.
  - Hecho: release [`v0.6.0`](https://github.com/crisscott/cfdi-assistant/releases/tag/v0.6.0) del 2026-12-15 (CLI 9.9 MB, MCP 13.7 MB; `SHA256SUMS` verificado). La versión en desarrollo pasa a `0.7.0-SNAPSHOT`.

# Plan: Asistente CFDI v0.7

Igual que v0.6: una spec de Spec Kit por cambio en `specs/NNN-*/`. El complemento elegido es el de comercio exterior 2.0.

## Fase 16 · Complemento de comercio exterior 2.0

- [x] **Spec 016 · Esquema y comprobante** (`feat/cce-esquema`, #48). `XSD-003` y `CCE-001` a `CCE-011`.
- [x] **Spec 017 · Emisor, receptor y destinatarios** (`feat/cce-domicilios`, #49). `CCE-012` a `CCE-021`; `CCE129`, `CCE130`, `CCE136`, `CCE141`, `CCE145` y `CCE150` (catálogos `c_Colonia` y `c_CodigoPostal`) quedan como candidatos.
- [x] **Spec 018 · Mercancías** (`feat/cce-mercancias`, #50). `CCE-022` a `CCE-033`; `CCE161`, `CCE162` y `CCE167` (vigencia y "UMT" de `c_FraccionArancelaria`) quedan fuera de alcance.

## Fase 17 · Publicación

- [x] **README y notas** (`docs/v0.7`). Tabla de códigos del README, `docs/releases/v0.7.0.md` y este plan.
- [x] **Release v0.7.0**. Tag `v0.7.0` en `main`.
  - Hecho: release [`v0.7.0`](https://github.com/crisscott/cfdi-assistant/releases/tag/v0.7.0) del 2026-12-15 (CLI 10.0 MB, MCP 13.8 MB; `SHA256SUMS` verificado). La versión en desarrollo pasa a `0.8.0-SNAPSHOT`.

# Plan: Asistente CFDI v0.8

Igual que v0.7: una spec de Spec Kit por cambio en `specs/NNN-*/`. El complemento elegido es Carta Porte 3.1; después siguen los candidatos de `c_Colonia` y `c_CodigoPostal` de comercio exterior y Carta Porte.

## Fase 18 · Complemento Carta Porte 3.1

- [x] **Spec 019 · Esquema y comprobante** (`feat/ccp-esquema`, #53). `XSD-003` y `CCP-001` a `CCP-015`.
- [x] **Spec 020 · Ubicaciones** (`feat/ccp-ubicaciones`, #54). `CCP-016` a `CCP-028`; `CP143` y `CP147` (catálogos `c_Colonia` y `c_CodigoPostal`) quedan como candidatos.
- [x] **Spec 021 · Mercancías** (`feat/ccp-mercancias`, #55). `CCP-029` a `CCP-049`; `ADUANA-001` a `ADUANA-004` revisan también `NumPedimento`.
- [x] **Spec 022 · Transporte y figuras** (`feat/ccp-transporte`, #56). `CCP-050` a `CCP-060`; `CP200` y `CP204` quedan como candidatos y `CP188` y `CP195` (l_RFC) fuera de alcance.

## Fase 19 · Publicación

- [x] **README y notas** (`docs/v0.8`). Tabla de códigos del README, `docs/releases/v0.8.0.md` y este plan.
- [x] **Release v0.8.0**. Tag `v0.8.0` en `main`.
  - Hecho: release [`v0.8.0`](https://github.com/crisscott/cfdi-assistant/releases/tag/v0.8.0) del 2026-12-18 (CLI 10.3 MB, MCP 14.1 MB; `SHA256SUMS` verificado). La versión en desarrollo pasa a `0.9.0-SNAPSHOT`.

# Plan: Asistente CFDI v0.9

Igual que v0.8: una spec de Spec Kit por cambio en `specs/NNN-*/`. Cubre los candidatos de `c_Colonia` y `c_CodigoPostal` que quedaban en las Matrices de comercio exterior y Carta Porte.

## Fase 20 · Colonia y código postal

- [x] **Spec 023 · Domicilios en México** (`feat/domicilios-codigo-postal`, #59). `CCE-034`, `CCE-035`, `CCP-061` y `CCP-062`; las coberturas de comercio exterior y Carta Porte quedan sin candidatos.

## Fase 21 · Publicación

- [x] **README y notas** (`docs/v0.9`). `docs/releases/v0.9.0.md` y este plan (la tabla de códigos del README se actualizó en #59).
- [x] **Release v0.9.0**. Tag `v0.9.0` en `main`.
  - Hecho: release [`v0.9.0`](https://github.com/crisscott/cfdi-assistant/releases/tag/v0.9.0) del 2026-12-18 (CLI 11.0 MB, MCP 14.8 MB; `SHA256SUMS` verificado). La versión en desarrollo pasa a `0.10.0-SNAPSHOT`.
