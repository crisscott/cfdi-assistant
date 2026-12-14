# Contrato: hallazgos IMP-007 a IMP-017

Los códigos nuevos se exponen por las interfaces que ya existen; no cambia ninguna interfaz.

## Reporte JSON (CLI `--format json` y herramienta MCP `validate_cfdi`)

- `schemaVersion` sigue en `"1"`: agregar códigos no es un cambio incompatible.
- Cada hallazgo nuevo tiene la forma de los existentes. Ejemplo para `IMP-015`:

```json
{
  "codigo": "IMP-015",
  "severidad": "error",
  "ruta": "/cfdi:Comprobante/cfdi:Conceptos/cfdi:Concepto[1]/cfdi:Impuestos/cfdi:Traslados/cfdi:Traslado/@TasaOCuota",
  "mensaje": "…",
  "referencia": "…",
  "esperado": "0.000000, 0.160000, 0.080000",
  "encontrado": "0.150000"
}
```

Los nombres y el orden de los campos son los de `ReportJson`; el formato de la ruta es el de
`NodePaths`. Los valores son ilustrativos.

## CLI (`cfdi validate`)

- Un CFDI con cualquiera de estos hallazgos termina con código de salida `1` (inválido).
- En `--format text` cada hallazgo se muestra con su código, ruta, mensaje y referencia.

## MCP `explain_code`

- Acepta `IMP-007` a `IMP-017` (sin distinguir mayúsculas) y devuelve severidad, mensaje y
  referencia en el idioma pedido.

## Estabilidad

- Los 11 códigos son permanentes desde su publicación: no se renumeran ni se reutilizan.
