# Contrato: revisión del mes

## Terminal

```text
cfdi month <carpeta> --month 2026-11 [--rfc RFC] [--lang es|en] [--format text|json]
```

| Código de salida | Significado |
|---|---|
| 0 | Se revisó y no hay hallazgos de severidad error |
| 1 | Hay al menos un hallazgo de severidad error |
| 2 | No se pudo revisar: uso incorrecto, carpeta ilegible o sin `.xml`, o falta indicar el RFC |

No usa la IA, aunque haya una API key.

## Agente

Herramienta `review_month`, de solo lectura.

| Entrada | Obligatoria | Valor |
|---|---|---|
| `month` | Sí | `AAAA-MM` |
| `rfc` | No | RFC del contribuyente |
| `lang` | No | `es` o `en` |

Usa la carpeta configurada y no acepta rutas. Entrega hasta 200 pendientes y 200 hallazgos; si hay más, `truncado` es `true`, los errores van antes que los avisos y `archivos`, `totales` y `saldos` siguen completos.

`explain_code` también acepta los códigos `MES-*`.

## Datos estructurados

```json
{
  "schemaVersion": "1",
  "idioma": "es",
  "mes": "2026-11",
  "contribuyente": "EKU9003173C9",
  "advertencias": ["…"],
  "archivos": {"leidos": 4, "revisados": 3, "copias": 0, "noRevisados": 1},
  "totales": {"errores": 1, "avisos": 0, "sustituidos": 0, "documentosSinFolio": 0},
  "noRevisados": [{"archivo": "notas.xml", "motivo": "No es un CFDI 4.0"}],
  "sustituidos": [],
  "documentosSinFolio": [],
  "emitidas": {
    "facturas": 1,
    "pagadas": 0,
    "saldos": [{"moneda": "MXN", "saldo": "660.00"}],
    "pendientes": [
      {
        "uuid": "00000000-0000-4000-8000-000000000001",
        "fecha": "2026-11-05T10:00:00",
        "contraparte": {"rfc": "XIA190128J61", "nombre": "EMPRESA FICTICIA"},
        "moneda": "MXN",
        "total": "1160.00",
        "saldo": "660.00",
        "faltanComplementos": false,
        "pagos": [
          {
            "uuid": "00000000-0000-4000-8000-000000000002",
            "fechaPago": "2026-11-20T12:00:00",
            "parcialidad": 1,
            "saldoAnterior": "1160.00",
            "pagado": "500.00",
            "saldoRestante": "660.00"
          }
        ],
        "notasDeCredito": []
      }
    ]
  },
  "recibidas": {"facturas": 0, "pagadas": 0, "saldos": [], "pendientes": []},
  "hallazgos": [
    {
      "codigo": "MES-002",
      "severidad": "error",
      "factura": "00000000-0000-4000-8000-000000000001",
      "complemento": "00000000-0000-4000-8000-000000000003",
      "mensaje": "…",
      "referencia": "Complemento de pagos 2.0, atributo ImpSaldoAnt",
      "esperado": "660.00",
      "encontrado": "700.00"
    }
  ],
  "truncado": false
}
```

El ejemplo muestra la forma de cada campo; el hallazgo no corresponde a los pagos de arriba. `leidos` es la suma de `revisados`, `copias` y `noRevisados`. Cada elemento de `sustituidos` trae `uuid`, `sustituidoPor` y `complementosSinAplicar`; cada uno de `documentosSinFolio`, `complemento` y `documento`. Las listas vacías se incluyen. `esperado` y `encontrado` se omiten si no aplican.
