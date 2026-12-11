# Data Model: Reglas del comprobante global

No se agregan tipos al modelo del reporte: los hallazgos nuevos usan `Finding` tal como existe.
Lo que cambia es el catálogo de códigos y los datos del CFDI que leen las reglas.

## Entradas (nodos del CFDI)

| Nodo | Atributos que se leen | Notas |
|---|---|---|
| `Comprobante` | `TipoDeComprobante`, `Fecha` | `Fecha` aporta el año de referencia (4 primeros caracteres) |
| `Comprobante/InformacionGlobal` | `Periodicidad`, `Meses`, `Año` | 0 o 1 ocurrencia; si falta, solo aplica `GLOBAL-001` |
| `Comprobante/Emisor` | `RegimenFiscal` | Solo para `GLOBAL-004` |
| `Comprobante/Receptor` | `Rfc`, `Nombre` | Define "público en general" |

**Receptor público en general**: `Rfc == "XAXX010101000"` y `Nombre == "PUBLICO EN GENERAL"`
(igualdad exacta, sin normalizar acentos, mayúsculas ni espacios).

## Catálogo de códigos (`FindingCode`)

| Constante | Código | Severidad | Condición |
|---|---|---|---|
| `GLOBAL_001` | `GLOBAL-001` | error | `TipoDeComprobante == "I"` ∧ receptor público en general ∧ sin `InformacionGlobal` |
| `GLOBAL_002` | `GLOBAL-002` | error | (`Periodicidad == "05"` ∧ `Meses ∉ 13..18`) ∨ (`Periodicidad ≠ "05"` ∧ `Meses ∉ 01..12`) |
| `GLOBAL_003` | `GLOBAL-003` | error | `Año > añoFecha` ∨ `Año < añoFecha − 5` (se omite si alguno no es entero) |
| `GLOBAL_004` | `GLOBAL-004` | error | `Periodicidad == "05"` ∧ `Emisor/RegimenFiscal ≠ "621"` |
| `GLOBAL_005` | `GLOBAL-005` | error | `Receptor/Nombre == "PUBLICO EN GENERAL"` ∧ `Receptor/Rfc ≠ "XAXX010101000"` |

Condiciones de omisión (FR-009: un valor que el XSD ya rechazó no se repite como hallazgo de
regla; mismo criterio que `CatalogRules` y `AmountRules`):

| Código | Se omite si |
|---|---|
| `GLOBAL-002` | falta `Periodicidad` o `Meses`, `Periodicidad ∉ 01..05` o `Meses ∉ 01..18` |
| `GLOBAL-003` | falta `Año` o `Fecha`, alguno no es entero legible, o `Año < 2019` (`minInclusive` del XSD) |
| `GLOBAL-004` | falta `Periodicidad`, o `Emisor.RegimenFiscal` no es una clave de `c_RegimenFiscal` (las 23 de `catCFDI.xsd`, incluidas 609, 628, 629 y 630) |
| `GLOBAL-005` | falta `Receptor.Rfc` (es obligatorio; lo reporta el XSD) |

`GLOBAL-001` no tiene condición de omisión: compara valores exactos y un atributo ausente no
coincide.

`Periodicidad`, `Meses`, `Año`, `Fecha` y `RegimenFiscal` se leen sin espacios alrededor, como los
lee el XSD (`whiteSpace collapse`): `Meses=" 03"` es `03`. `Rfc` y `Nombre` se comparan tal
cual (FR-006).

Reglas de independencia:

- `GLOBAL-002` a `GLOBAL-004` se evalúan siempre que exista el nodo, sin importar el receptor.
- `GLOBAL-001` y `GLOBAL-005` son excluyentes: la primera exige el RFC genérico y la segunda que
  no lo sea.
- Todas las que fallen se reportan; ninguna detiene a las demás.

## Mensajes

Cada código tiene `GLOBAL-00N.message` y `GLOBAL-00N.reference` en
`messages_es.properties` (español de México) y `messages_en.properties`, con los marcadores
`{ruta}`, `{esperado}` y `{encontrado}` que ya usan los demás códigos.
