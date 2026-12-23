# Plugin del Asistente CFDI para Claude Code

Valida facturas CFDI 4.0 del SAT en tu equipo y explica los errores. No necesitas instalar Java: la
primera vez, el plugin descarga el servidor de la release del proyecto, comprueba su SHA-256 y lo
guarda en la carpeta de datos del plugin.

Instalación en Claude Code:

```
/plugin marketplace add crisscott/cfdi-assistant
/plugin install cfdi-assistant@cfdi-assistant
```

Instalación en Codex (en una terminal):

```
codex plugin marketplace add crisscott/cfdi-assistant
codex plugin add cfdi-assistant@cfdi-assistant
```

Codex no pide ajustes: el plugin toma la API key de la variable `ANTHROPIC_API_KEY` y la carpeta de
facturas de `CFDI_FOLDER`, si las tienes definidas.

Los ajustes de Claude Code (carpeta de facturas y API key de Anthropic) son opcionales. Sin API key no se abre
ninguna conexión a internet al validar. Más información en el README del proyecto.
