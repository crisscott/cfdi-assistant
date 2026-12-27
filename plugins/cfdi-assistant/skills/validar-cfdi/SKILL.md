---
name: validar-cfdi
description: Valida facturas CFDI 4.0 del SAT y explica los errores en lenguaje claro. Úsala cuando la persona pida validar, revisar o entender una factura XML, pregunte qué significa un código de hallazgo como TOTAL-004, o quiera revisar un mes para saber qué facturas PPD siguen con saldo o qué complementos de pago no cuadran.
---

# Validar facturas CFDI

El servidor del Asistente CFDI valida de forma determinista: el veredicto y los hallazgos salen de
las reglas del SAT, no de ti. Tu trabajo es elegir la herramienta correcta y explicar el resultado.

## Cómo validar

1. Si la persona tiene configurada una carpeta de facturas, usa `list_cfdi_files` para ver cuáles
   hay y `validate_cfdi` con el argumento `name` (el nombre del archivo).
2. Si te da una ruta, usa `validate_cfdi` con `path`.
3. Pega el XML en `validate_cfdi` solo si no hay otra forma. Es lo menos recomendable: el XML pasa
   por la conversación.

## Cómo revisar un mes

Usa `review_month` con el mes (`AAAA-MM`). Trabaja sobre la carpeta de facturas configurada.

- Si pide el RFC, pregúntaselo a la persona; no lo adivines.
- Una factura con saldo está pendiente, no mal hecha: quizá aún no se paga.
- "Sin complemento" quiere decir que no está en la carpeta, no que nadie lo emitió.
- Di siempre las `advertencias`: la revisión no sabe si un comprobante está cancelado.
- Si `truncado` es `true`, dilo y da los totales.

## Cómo explicar

- Reporta el veredicto (`valido`) y los hallazgos tal como vienen. No los cambies, no los suavices
  y no declares válida una factura que el servidor marcó con errores.
- Para cada hallazgo, di en español claro qué significa y qué debe corregir la persona. Si el código
  no queda claro, usa `explain_code` con ese código.
- Si el servidor trae explicaciones de IA (la persona puso una API key), preséntalas como una ayuda
  adicional, separadas de los hallazgos.

## Privacidad

Los reportes (RFC, nombres y montos incluidos; en la revisión de un mes, los de todas las facturas
pendientes), los nombres de los archivos que listas y el XML que
se pegue en el chat llegan al proveedor del modelo con el que hablas. Dile a la persona que la
validación en sí no sale de su equipo: el servidor no abre conexiones a internet salvo que haya
puesto una API key.
