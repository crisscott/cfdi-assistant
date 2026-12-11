# Contrato: hallazgos GLOBAL-*

Los códigos nuevos se exponen por las interfaces que ya existen; no cambia ninguna interfaz.

## Reporte JSON (CLI `--format json` y herramienta MCP `validate_cfdi`)

- `schemaVersion` sigue en `"1"`: agregar códigos no es un cambio incompatible (spec v0.2 §3.4).
- Cada hallazgo nuevo tiene la forma de los existentes. Ejemplo para `GLOBAL-003`:

```json
{
  "codigo": "GLOBAL-003",
  "severidad": "error",
  "ruta": "/cfdi:Comprobante/cfdi:InformacionGlobal/@Año",
  "esperado": "2021 – 2026",
  "encontrado": "2027",
  "mensaje": "…",
  "referencia": "…"
}
```

(Los nombres exactos de los campos son los que ya produce `Report`; este ejemplo solo ilustra
los valores.)

## CLI (`cfdi validate`)

- Un CFDI con cualquier hallazgo `GLOBAL-*` termina con código de salida `1` (inválido).
- En `--format text` cada hallazgo se muestra con su código, ruta, mensaje y referencia, como los
  demás.

## MCP `explain_code`

- Acepta `GLOBAL-001` a `GLOBAL-005` (sin distinguir mayúsculas) y devuelve severidad, mensaje y
  referencia en el idioma pedido.

## Estabilidad

- Los cinco códigos son permanentes desde su publicación: no se renumeran ni se reutilizan.
