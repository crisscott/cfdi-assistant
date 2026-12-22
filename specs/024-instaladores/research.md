# Research: prototipo .mcpb para macOS (2026-12-19)

`scripts/build-mcpb.sh` arma el paquete con `jdeps` + `jlink` (parte del JDK, sin dependencias nuevas).

## Comprobado

- Paquete arm64 de 43 MB (63 MB desempacado); cumple SC-004.
- Ejecutado con el comando y el entorno del `manifest.json`, sin usar el Java del sistema: una factura
  válida sale válida y `imp-002/retencion.xml` da `IMP-002`.
- Con la API key vacía o sin sustituir (`${user_config.api_key}`) no se activa la IA.
- El binario `java` del runtime conserva la firma del JDK de origen.

- Instalación real en Claude Desktop (2026-12-20, Mac del autor, que sí tiene Java): el paquete se
  instaló y validó una factura. Confirma que `binary` con un `java` incluido es aceptado.

## Por comprobar

- Que macOS no lo bloquee cuando el archivo viene descargado (en cuarentena).
- Que lo anterior funcione en una Mac sin Java.
- Validar el manifiesto con la herramienta oficial `mcpb` (es de npm; requiere aprobación).
- El runtime sale del JDK de quien empaca: en la release debe ser Temurin, con su licencia en `NOTICE`.
- El servidor avisa en stderr cuando no hay key, porque el manifiesto siempre pasa `--ai`.

# Decisiones del plan (2026-12-20)

- **Por qué un runtime por plataforma:** `jlink` produce el runtime del JDK donde se ejecuta; construirlo
  en cada runner evita mezclar binarios.
- **Por qué variable de entorno para la carpeta:** el manifiesto solo puede inyectar entorno o
  argumentos, y el servidor ya lee su configuración del entorno.
- **Descartado:** parámetro `path` relativo a la carpeta (ambiguo con el `path` actual); servicio en
  internet (spec: fuera de alcance).
- **Windows (decidido):** `scripts/build-mcpb.sh` también corre en Git Bash (runner `windows-latest`)
  y arma `windows-x64` con `packaging/mcpb/manifest-windows.json` (`java.exe`, `win32`). Git Bash no
  trae `zip`: se usa `scripts/zip_dir.py` (deflate, solo biblioteca estándar). Un `.exe` no necesita
  bit de ejecución, así que el zip de Python basta. Solo x64 (en Windows ARM corre emulado).
- **Abierto:** que el job de Windows pase en CI y que Claude Desktop para Windows acepte `binary`
  con `java.exe` (T021, prueba manual en una Windows sin Java).

# Revisión de código (2026-12-20)

- Ruta con API key en el runtime recortado: con una key inválida, el servidor empaquetado recibe
  `HTTP 401` de la API de Claude, así que TLS y la llamada funcionan. `mcpb-smoke.py --online` lo
  comprueba en CI.
- El manifiesto no puede limitar la arquitectura; solo `darwin`. Se avisa en la descripción y el README.
  Pendiente (plan): paquete x64 o un lanzador que explique el error.
- Los archivos de `runtime/legal/` salen de solo lectura; vigilar al actualizar o desinstalar.
