# Research: Emisor, receptor y destinatarios de comercio exterior (v0.7)

## 1. Decisiones

- **Catálogos**: `c_Municipio` (2 478) y `c_Localidad` (664) se guardan como `<estado> <clave>`
  en recursos de texto; `c_Estado` de USA y CAN, en `Catalogs.ESTADOS`. Ninguno tiene fin de
  vigencia; los 16 municipios nuevos de 2026 se aceptan sin comparar con la `Fecha`.
- **Emisor**: sus atributos usan los catálogos en el XSD, así que un valor que no es clave de
  ningún estado ya es `XSD-003`; la regla reporta la clave que existe pero no es de su estado (o,
  en `Estado`, la de otro país).
- **Receptor y destinatarios**: texto libre en el XSD. Con `Pais` MEX, municipio y localidad
  deben ser claves del estado; con USA o CAN, el estado debe ser de ese país y el código postal
  cumplir el formato de `c_Pais`; en otro país, texto libre.
- **NumRegIdTrib**: `CCE-017` lo exige solo con el RFC genérico XEXX010101000; `CCE-018` lo
  rechaza con domicilio en MEX; `CCE-019` aplica el formato de `c_Pais` (CAN y USA, los únicos sin
  verificación en línea), reutilizando el de `EXT-006`.
- **Candidatos**: `CCE129`, `CCE130`, `CCE136`, `CCE141`, `CCE145` y `CCE150` necesitan
  `c_Colonia` y `c_CodigoPostal` (más de 240 mil filas entre ambos); quedan para otra versión.
- **Fuera de alcance**: `CCE131` y la parte en línea de `CCE135` y `CCE144`.

## 2. Fixtures

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `cce-012/curp-emisor-moral.xml` | CURP en el emisor persona moral | `CCE-012` |
| `cce-013/pais-emisor.xml` | domicilio del emisor en USA | `CCE-013` |
| `cce-014/estado.xml` | receptor en USA con estado XX | `CCE-014` |
| `cce-015/municipio.xml` | municipio 200 en Hidalgo | `CCE-015` |
| `cce-016/localidad.xml` | localidad 20 en Hidalgo | `CCE-016` |
| `cce-017/sin-num-reg.xml` | receptor XEXX010101000 sin NumRegIdTrib en el complemento | `CCE-017` |
| `cce-018/num-reg-mex.xml` | domicilio del receptor en la Ciudad de México con NumRegIdTrib | `CCE-018` |
| `cce-019/num-reg-patron.xml` | NumRegIdTrib de 10 dígitos en USA | `CCE-019` |
| `cce-020/codigo-postal.xml` | código postal TX-787 en USA | `CCE-020` |
| `cce-021/dos-destinatarios.xml` | traslado con dos destinatarios | `CCE-021` |
