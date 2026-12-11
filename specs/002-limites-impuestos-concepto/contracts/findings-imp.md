# Contrato: hallazgos IMP-005 e IMP-006

Los códigos nuevos se exponen por las interfaces que ya existen; no cambia ninguna interfaz.

## Reporte JSON (CLI `--format json` y herramienta MCP `validate_cfdi`)

- `schemaVersion` sigue en `"1"`: agregar códigos no es un cambio incompatible (spec v0.2 §3.4).
- Cada hallazgo nuevo tiene la forma de los existentes. Ejemplo para `IMP-005`:

```json
{
  "codigo": "IMP-005",
  "severidad": "error",
  "ruta": "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[1]/cfdi:Impuestos/cfdi:Traslados/cfdi:Traslado/@Importe",
  "esperado": "159.99 – 160.01",
  "encontrado": "160.02",
  "mensaje": "…",
  "referencia": "…"
}
```

(Los nombres de los campos y el formato de la ruta son los que ya producen `Report` y
`NodePaths`; este ejemplo solo ilustra los valores.)

## CLI (`cfdi validate`)

- Un CFDI con `IMP-005` o `IMP-006` termina con código de salida `1` (inválido).
- En `--format text` cada hallazgo se muestra con su código, ruta, mensaje y referencia.

## MCP `explain_code`

- Acepta `IMP-005` e `IMP-006` (sin distinguir mayúsculas) y devuelve severidad, mensaje y
  referencia en el idioma pedido.

## Estabilidad

- Los dos códigos son permanentes desde su publicación: no se renumeran ni se reutilizan.
