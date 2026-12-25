# Research: Revisión del mes

## D1. El cálculo vive en `cfdi-core`

**Decisión**: paquete nuevo `month`, sin módulo aparte.
**Motivo**: la CLI y el servidor MCP lo comparten, y cfdi-api podrá usarlo desde Maven Central.
**Alternativa**: un módulo `cfdi-month`. Separa mejor, pero obliga a publicar otro artefacto para muy poco código.

## D2. Los códigos `MES-*` van en su propio catálogo

**Decisión**: `MonthCode`, con sus propios textos, separado de `FindingCode`.
**Motivo**: un hallazgo del mes afecta a varios comprobantes y nunca sale en el reporte de una factura. `CfdiValidatorTest` exige que cada `FindingCode` tenga una factura que lo provoque, y esa garantía se conserva.
**Consecuencia**: `explain_code` busca en los dos catálogos.

## D3. No se amplía `CfdiData`

**Decisión**: `MonthDocumentReader` extrae los pagos y las relaciones por su cuenta.
**Motivo**: `CfdiData` es el campo `datos` del reporte JSON. Agregarle pagos cambiaría un contrato público que esta spec promete no tocar (SC-005).

## D4. Qué comprobantes se usan

**Decisión**: se usan los que se leen bien, no tienen `XSD-001` ni `XSD-003` y traen un folio fiscal con forma de UUID. El folio se compara sin distinguir mayúsculas.
**Motivo**: con el esquema correcto, los importes y las fechas son confiables. El XSD del timbre no está en el repo, así que la forma del UUID se comprueba aparte.
**Límite**: la revisión no verifica el sello ni las reglas de cada factura. El reporte lo dice y remite a `cfdi validate`.

## D5. Parcialidades

**Decisión**: los pagos de cada factura se ordenan por número de parcialidad y luego por fecha de pago y folio fiscal del complemento. `MES-002` solo compara parcialidades consecutivas y se detiene en la primera repetida.
**Motivo**: así un solo error no provoca una cadena de hallazgos.

## D6. Reglas retiradas

- **Emisor o receptor distintos**: no se encontró texto oficial y en el factoraje puede ser correcto.
- **Copias con distinto contenido**: es un problema de los archivos, no una regla fiscal. Se listan como no revisadas.

## D7. Complementos tardíos

**Decisión**: `MES-006` queda en una fase aparte, bloqueada.
**Motivo**: depende de la regla 2.7.1.32 de la RMF. Se conoce por transcripciones de terceros, no por el DOF. La RMF 2027 podría cambiarla.

## D8. Carpeta compartida

**Decisión**: la lista segura de archivos pasa de `InvoiceFolder` (MCP) a `InvoiceFiles` (`cfdi-core`), y `InvoiceFolder` la usa.
**Motivo**: la CLI necesita las mismas protecciones contra enlaces que salen de la carpeta.
