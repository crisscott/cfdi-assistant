# Implementation Plan: Plugins para Codex y Claude Code (v0.11)

**Branch**: `feat/plugins` | **Date**: 2026-12-22 | **Spec**: [spec.md](spec.md)

## Summary

Un plugin (`plugins/cfdi-assistant/`) con un manifiesto por herramienta, dos catálogos en la raíz del
repo y un lanzador que descarga una sola vez el servidor autocontenido de la release del proyecto,
verifica su SHA-256 y lo ejecuta. Para cubrir Linux, la release publica además
`cfdi-assistant-<v>-linux-x64.mcpb`, armado con el mismo script y las mismas pruebas que los de Mac
y Windows. El servidor, sus herramientas y el reporte JSON no cambian.

La documentación de Codex no cubre servidores stdio locales ni ajustes de la persona, así que esa
parte depende de experimentos (S2, S3) antes de implementarse; ver [research.md](research.md).

## Technical Context

- Java 25, `jlink` y `zip` (ya usados). Sin dependencias ni plugins de Maven nuevos.
- Archivos nuevos sin código Java: manifiestos JSON, lanzadores `sh` y PowerShell, una skill con
  instrucciones para el agente, scripts de comprobación (Python, biblioteca estándar).
- CI: job `paquete-linux` en `ubuntu-latest`; comprobación de los plugins en cada PR.
- Pruebas: humo del paquete de Linux desempacado (reusa `mcpb-smoke.py`); `claude plugin validate`;
  pruebas manuales en perfil limpio de Claude Code y Codex (no se pueden automatizar del todo).
- Riesgos abiertos: S1 a S5 de research.md. Tamaño de cada paquete ≤ 60 MB.

## Constitution Check

| Principio | Cumple | Cómo |
|---|---|---|
| I. Determinista | Sí | `cfdi-core` no cambia; la skill indica explicar sin cambiar el veredicto |
| II. Fuentes del SAT | Sí | Sin reglas nuevas |
| III. Seguridad y privacidad | **Con excepción aprobada** | Sin API key el servidor no abre red al validar. La **descarga única del servidor** por el lanzador es acceso a red fuera de la API de Claude: ver Complexity Tracking. README aclara que el reporte llega al proveedor del modelo del agente |
| IV. Hallazgo con prueba | Sí | Sin códigos nuevos; humo en CI para Linux; validación de plugins en CI |
| V. Contratos estables | Sí | Solo aditivo: un archivo más en la release y archivos de plugin; reporte JSON igual |
| Restricciones / flujo | Sí | Sin dependencias nuevas; rama, `/code-review` y PR; sin atribución de IA |

**Complexity Tracking**

| Excepción | Por qué | Alternativa descartada |
|---|---|---|
| Descarga única del servidor en el primer uso del plugin (desde la release del proyecto, con SHA-256) | Incluir los paquetes en el repo suma ~140 MB por versión al historial | Binarios en git (infla el repo); exigir Java 25 (contradice "sin Java") |

**Decisión del dueño (2026-12-22):** la descarga única cuenta como excepción documentada, sin
cambiar el texto de la constitución. Alcance de la excepción: solo el lanzador, solo la primera vez
por versión, solo contra las releases de `crisscott/cfdi-assistant`, con SHA-256 verificado y sin
enviar datos de la persona. El servidor ya instalado sigue sin red salvo la API de Claude con la IA
activa. El README y la skill lo dicen, y el lanzador no hace ninguna otra conexión.

## Project Structure

```text
.claude-plugin/marketplace.json                 (NUEVO: catálogo de Claude Code)
.agents/plugins/marketplace.json                (NUEVO: catálogo de Codex)
plugins/cfdi-assistant/
  .claude-plugin/plugin.json                    (userConfig: api_key, cfdi_folder)
  plugin.json                                   (Codex; depende de S2 y S3)
  .mcp.json                                     (servidor stdio con el lanzador)
  VERSION                                       (release publicada que descarga)
  bin/cfdi-launch, bin/cfdi-launch.ps1
  skills/validar-cfdi/SKILL.md                  (carpeta o ruta, no pegar el XML)
packaging/mcpb/manifest-linux.json              (NUEVO)
scripts/build-mcpb.sh                           (rama Linux)
scripts/check-plugins.py                        (NUEVO: valida manifiestos y VERSION)
.github/workflows/{ci,release}.yml              (job paquete-linux; check-plugins)
README.md, NOTICE, docs/releases/               (instalación por plugin, privacidad)
```

## Orden de trabajo

1. **Linux (historia 5):** independiente y totalmente conocido. Script, manifiesto, jobs, humo.
2. **Spikes S1, S4 y S5 en esta Mac** (Claude Code); **S2 y S3** cuando haya Codex.
3. **Claude Code (historia 1):** manifiesto, lanzador, skill, validación y prueba en perfil limpio.
4. **Carpeta y explicación (historias 3 y 4):** ya vienen del servidor; solo ajustes y skill.
5. **Codex (historia 2):** `.mcp.json` que busca el lanzador en la caché de Codex (research D6); si falla la prueba manual, se documenta la configuración manual.
6. **Windows en el plugin:** según S4, con prueba manual del dueño.
