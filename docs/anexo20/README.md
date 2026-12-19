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

### Complemento de comercio exterior 2.0

Desde v0.7 también se usan los documentos del complemento de comercio exterior, publicados en <http://omawww.sat.gob.mx/tramitesyservicios/Paginas/complemento_comercio_exterior.htm>:

```bash
cd docs/anexo20/original
for f in EstandarComercioExterior_v20.pdf Matriz_de_Errores_CCE_v2.0.xls Guia_complemento_Comercio_Exterior.pdf; do
  curl -fSLO "http://omawww.sat.gob.mx/tramitesyservicios/Paginas/documentos/$f"
done
```

| Archivo | Qué es | SHA-256 (descargado el 2026-12-15) |
|---|---|---|
| `EstandarComercioExterior_v20.pdf` | Estándar del complemento de comercio exterior 2.0 | `3ff0567dbafce9948a64c4616b7f63a74ae305a63f4a49968884d918314e5393` |
| `Matriz_de_Errores_CCE_v2.0.xls` | Matriz de errores del complemento de comercio exterior 2.0 | `d0d3e17cce9ee6bcd390f2dac26735728809595fdf999102a693c20ee409d95a` |
| `Guia_complemento_Comercio_Exterior.pdf` | Guía de llenado del complemento de comercio exterior | `0a0de1e6f339acc125844280bc5f3aa7d70f25a7115c33463220a0a2a6d76964` |

Los catálogos del complemento (`c_INCOTERM`, `c_FraccionArancelaria`, `c_UnidadAduana`, etc.) se usan desde `catComExt.xsd`; la página del complemento no publica su `.xls`, así que las columnas que solo vienen ahí (vigencia y "UMT" de `c_FraccionArancelaria`) quedan fuera de alcance. Los de estados, municipios, localidades y países salen de `catCFDI_V_4_20261204.xls`.

Su cobertura está en [cobertura-comercio-exterior.md](cobertura-comercio-exterior.md).

### Complemento Carta Porte 3.1

Desde v0.8 también se usan los documentos del complemento Carta Porte, publicados en <http://omawww.sat.gob.mx/tramitesyservicios/Paginas/complemento_carta_porte.htm>:

```bash
cd docs/anexo20/original
for f in Carta_Porte_31.pdf Matriz_Errores_CCP_V31.xls CatalogosCartaPorte31.xls \
  Instructivo_ComplementoCartaPorte_Autotransporte_31.pdf Instructivo_ComplementoCartaPorte_Maritimo_31.pdf \
  Instructivo_ComplementoCartaPorte_Aereo_31.pdf Instructivo_ComplementoCartaPorte_Ferroviario_31.pdf; do
  curl -fSLO "http://omawww.sat.gob.mx/tramitesyservicios/Paginas/documentos/$f"
done
```

| Archivo | Qué es | SHA-256 (descargado el 2026-12-18) |
|---|---|---|
| `Carta_Porte_31.pdf` | Estándar del complemento Carta Porte 3.1 | `6c35f136351ed75901908adbd42cb2cb586f0ff430d6fb437c7174b71ad1cd11` |
| `Matriz_Errores_CCP_V31.xls` | Matriz de errores del complemento Carta Porte 3.1 | `5435ed272510461ff24f22ab675a7dd86013894fdb9cb98e4ae0655b6246c5c3` |
| `CatalogosCartaPorte31.xls` | Catálogos del complemento Carta Porte 3.1 | `7ded79c0e86b0e4fc71bc236c5eea3042d3700c1cbc53ed6f4c9aef383be3a5f` |
| `Instructivo_ComplementoCartaPorte_Autotransporte_31.pdf` | Instructivo de llenado para autotransporte | `f8dbff71bf9d383d6d739f4b24701deda5f636344287ae56c4e512fa7fad6b7d` |
| `Instructivo_ComplementoCartaPorte_Maritimo_31.pdf` | Instructivo de llenado para transporte marítimo | `51288b570143171126c0d4153cec2c6ff50be70548a680082d67402fa58efa9b` |
| `Instructivo_ComplementoCartaPorte_Aereo_31.pdf` | Instructivo de llenado para transporte aéreo | `66f44bac8e2ca9badec01f44284f8cffde10b97754704a5eafb381d8c46fac69` |
| `Instructivo_ComplementoCartaPorte_Ferroviario_31.pdf` | Instructivo de llenado para transporte ferroviario | `5f2108d88d9a521c11826febf0aa4b13f9d66467dea6f01d3ad1f9882b5b86d5` |

Las claves de los catálogos las revisa `catCartaPorte.xsd`; del `.xls` solo se copian las columnas que el XSD no trae (por ejemplo "ImpoExpo" de `c_RegimenAduanero`, la clave de transporte y la descripción de `c_Estaciones`, y "Material Peligroso" de `c_ClaveProdServCP`). Las columnas cortas, como "Remolque" de `c_ConfigAutotransporte` y "Contenedor" de `c_TipoDeServicio`, viven como constantes en las reglas y se citan en su fragmento.

Su cobertura está en [cobertura-carta-porte.md](cobertura-carta-porte.md).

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
| [`cobertura-comercio-exterior.md`](cobertura-comercio-exterior.md) | 016 a 018 y 023 | Cada código de la Matriz de errores de comercio exterior 2.0 contra las reglas del proyecto |
| [`fragmentos/comercio-exterior-comprobante.md`](fragmentos/comercio-exterior-comprobante.md) | 016 | `CCE-001` a `CCE-011` |
| [`fragmentos/comercio-exterior-domicilios.md`](fragmentos/comercio-exterior-domicilios.md) | 017 | `CCE-012` a `CCE-021` |
| [`fragmentos/comercio-exterior-mercancias.md`](fragmentos/comercio-exterior-mercancias.md) | 018 | `CCE-022` a `CCE-033` |
| [`cobertura-carta-porte.md`](cobertura-carta-porte.md) | 019 a 023 | Cada código de la Matriz de errores de Carta Porte 3.1 contra las reglas del proyecto |
| [`fragmentos/carta-porte-comprobante.md`](fragmentos/carta-porte-comprobante.md) | 019 | `CCP-001` a `CCP-015` |
| [`fragmentos/carta-porte-ubicaciones.md`](fragmentos/carta-porte-ubicaciones.md) | 020 | `CCP-016` a `CCP-028` |
| [`fragmentos/carta-porte-mercancias.md`](fragmentos/carta-porte-mercancias.md) | 021 | `CCP-029` a `CCP-049` |
| [`fragmentos/carta-porte-transporte.md`](fragmentos/carta-porte-transporte.md) | 022 | `CCP-050` a `CCP-060`; domicilios de figuras con `CCP-026` a `CCP-028` |
| [`fragmentos/domicilios-codigo-postal.md`](fragmentos/domicilios-codigo-postal.md) | 023 | `CCE-034`, `CCE-035`, `CCP-061` y `CCP-062` |
