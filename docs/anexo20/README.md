# Anexo 20 del SAT: copias locales y fragmentos

Las reglas de validación del proyecto se respaldan con el texto oficial del SAT. Los documentos completos son pesados (unos 10 MB), así que **no se suben al repo**: cada quien los descarga en `docs/anexo20/original/`, que está en `.gitignore`.

Lo que sí se sube son los **fragmentos** (`fragmentos/`): solo los párrafos que respaldan una regla que el proyecto implementa, citados con documento y página. Así cualquier revisor o agente puede comprobar una regla sin descargar nada, y el PR que la implementa muestra de dónde sale.

## Descargar los originales

Coloca estos archivos en `docs/anexo20/original/`, sin renombrarlos. Todos vienen de la página oficial del Anexo 20: <http://omawww.sat.gob.mx/tramitesyservicios/Paginas/anexo_20.htm>.

```bash
mkdir -p docs/anexo20/original && cd docs/anexo20/original
for f in Anexo20_2022.pdf Anexo_20_Guia_de_llenado_CFDI.pdf Guia_llenado_CFDI_global.pdf MatrizDeErrores_CFDI_v40_20260325.xls catCFDI_V_4_20261204.xls; do
  curl -fSLO "http://omawww.sat.gob.mx/tramitesyservicios/Paginas/documentos/$f"
done
shasum -a 256 *
```

| Archivo | Qué es | SHA-256 (descargado el 2026-12-10) |
|---|---|---|
| `Anexo20_2022.pdf` | Anexo 20 de la RMF 2022 (DOF 2022-01-13): estándar técnico y reglas de validación del CFDI 4.0 | `b3b6d63a97c859a31d7aacf0fe17b2d58207280df6f06caff3ceaf79954cf4bd` |
| `Anexo_20_Guia_de_llenado_CFDI.pdf` | Guía de llenado del CFDI 4.0 | `70e0c92df44b4f36975e4a0a5b1f0609f83c62deb029eda440fe4df6e2265a25` |
| `Guia_llenado_CFDI_global.pdf` | Guía de llenado del CFDI global 4.0 | `9a85b87d1416f7e61e5726d8103b3b467092033de3b86b3c99fd009441f75042` |
| `MatrizDeErrores_CFDI_v40_20260325.xls` | Matriz de errores del CFDI 4.0 (versión 2026-03-25) | `bdc350035c7ed720af5be15509e01d0bda7c12cec4ad9797b0c34f889c1140a7` |
| `catCFDI_V_4_20261204.xls` | Catálogos del CFDI 4.0 (versión 2026-12-04), descargado el 2026-12-12 | `f3a5a8c2758890414ab71720957f433f5619c3029b3ba6907535916bda02bf76` |

### Complemento de pagos 2.0

Desde v0.5 también se usan los documentos del complemento para recepción de pagos, publicados en <http://omawww.sat.gob.mx/tramitesyservicios/Paginas/recepcion_de_pagos.htm>:

```bash
cd docs/anexo20/original
for f in Complemento_de_Pagos20_RevB.pdf MatrizDeErrores_CRP_V20_RevB.xls Guia_llenado_pagos.pdf; do
  curl -fSLO "http://omawww.sat.gob.mx/tramitesyservicios/Paginas/documentos/$f"
done
```

| Archivo | Qué es | SHA-256 (descargado el 2026-12-14) |
|---|---|---|
| `Complemento_de_Pagos20_RevB.pdf` | Estándar del complemento para recepción de pagos 2.0, revisión B (2023-12-15) | `2580c5335a95315c8f2f7c2e741db3a441bbbe994635897757f514a690b38a3f` |
| `MatrizDeErrores_CRP_V20_RevB.xls` | Matriz de errores del complemento de pagos 2.0, revisión B | `84fef6323770dadd89f4f6fa74fbafaa06a4692d577604363938b31e0d6e4268` |
| `Guia_llenado_pagos.pdf` | Guía de llenado del comprobante con complemento de pagos | `d76bcaddc343fd23f6a03a0d735815f848655a01953c1884e6ca71f8c58c4700` |

Su cobertura está en [cobertura-pagos.md](cobertura-pagos.md).

### Complemento de nómina 1.2

Desde v0.6 también se usan los documentos del complemento de nómina, publicados en <http://omawww.sat.gob.mx/tramitesyservicios/Paginas/complemento_nomina.htm>:

```bash
cd docs/anexo20/original
for f in Estandar_nomina12_29122021.pdf 29122021_Matriz_ErroresNomina_v12_RevC.xls Guia_llenado_Nomina.pdf catNomina.xls; do
  curl -fSLO "http://omawww.sat.gob.mx/tramitesyservicios/Paginas/documentos/$f"
done
```

| Archivo | Qué es | SHA-256 (descargado el 2026-12-14) |
|---|---|---|
| `Estandar_nomina12_29122021.pdf` | Estándar del complemento de nómina 1.2, revisión C (2021-12-29) | `9feb4ac8e6092bf4b1c7cd3f253e885e6344122f774a26d08f7cb5a53bccd50d` |
| `29122021_Matriz_ErroresNomina_v12_RevC.xls` | Matriz de errores del complemento de nómina 1.2, revisión C | `2d6ea7f28574daf06f29d16907ef6d19a4c0ef49d07cd6782802b15618af7800` |
| `Guia_llenado_Nomina.pdf` | Guía de llenado del comprobante de nómina | `a6453c8fa9c1d68c487b6ff386b659d0188be700c93fc8db179985a2896f85b4` |
| `catNomina.xls` | Catálogos del complemento de nómina | `6e61a49d7b966dbcf730ef46a5fde1cb3b505114b69b4ecbf8fa2ba5d882a3c3` |

Su cobertura está en [cobertura-nomina.md](cobertura-nomina.md).

Si el SAT publica una versión nueva, actualiza la tabla en el mismo PR que ajuste las reglas afectadas.

## Cómo se usan

Para leer la Matriz de errores (`.xls`) sin Excel: `python3 -m venv /tmp/xls && /tmp/xls/bin/pip install xlrd==2.0.2`.

1. Al escribir o ajustar una spec, busca en los originales el texto de cada regla nueva.
2. Revisa en la Matriz de errores los códigos `CFDI40xxx` de cada regla; si su texto difiere del Anexo 20, manda la matriz (es la que aplican los PAC) y la diferencia se anota.
3. Copia **solo** los párrafos que la respaldan a `fragmentos/<tema>.md`, con el documento, la página y la sección. No copies capítulos completos.
4. La spec y la `referencia` del mensaje del hallazgo citan ese fragmento.
5. Una regla sin fragmento que la respalde no se implementa.

Los fragmentos son texto oficial publicado en el Diario Oficial de la Federación; se copian sin cambios y se registran en `NOTICE`.

## Fragmentos

| Archivo | Spec | Reglas |
|---|---|---|
| [`cobertura.md`](cobertura.md) | todas | Cada código de la Matriz de errores contra las reglas del proyecto |
| [`fragmentos/informacion-global.md`](fragmentos/informacion-global.md) | v0.2 §3.2 | `GLOBAL-*` |
| [`fragmentos/impuestos-concepto.md`](fragmentos/impuestos-concepto.md) | v0.2 §3.3 | `IMP-005`, `IMP-006` |
