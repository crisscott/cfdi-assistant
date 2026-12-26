# Feature Specification: Revisión del mes

**Feature Branch**: `claude/project-thread-bodmk6`

**Created**: 2026-12-25

**Status**: Draft

**Input**: User description: "Revisión del mes en cfdi-assistant: recibir una carpeta de facturas, cruzar las facturas PPD con sus complementos de pago y devolver los pendientes, sin conectarse a internet."

## User Scenarios & Testing *(mandatory)*

Dos términos de esta spec:

- **Factura PPD**: factura que se paga después o en parcialidades (`MetodoPago` PPD).
- **Complemento**: comprobante de pago (tipo P) que dice qué facturas se pagaron y cuánto.

### User Story 1 - Saber qué facturas siguen con saldo (Priority: P1)

Una persona que lleva la contabilidad de un contribuyente tiene en una carpeta los XML que descargó del SAT. Indica el mes y recibe, por separado, las facturas PPD emitidas y las recibidas que aún tienen saldo según sus complementos.

**Why this priority**: es el cruce que hoy se hace a mano, y ya sirve por sí solo.

**Independent Test**: una carpeta ficticia con una factura pagada, una con pago parcial y una sin complemento da el saldo correcto de cada una.

**Acceptance Scenarios**:

1. **Given** una factura PPD de 1,160.00 sin complementos, **When** se revisa el mes, **Then** aparece con saldo de 1,160.00 y "sin complemento en la carpeta".
2. **Given** esa factura con un complemento de 500.00, **When** se revisa el mes, **Then** aparece con saldo de 660.00 y el pago que lo explica.
3. **Given** esa factura con complementos que suman 1,160.00, **When** se revisa el mes, **Then** no aparece como pendiente y cuenta como pagada.
4. **Given** una factura de noviembre pagada en diciembre, **When** se revisa noviembre, **Then** aparece con saldo; **When** se revisa diciembre, **Then** cuenta como pagada.
5. **Given** facturas emitidas y recibidas, **When** se revisa el mes, **Then** cada grupo tiene su propia lista y sus propios totales.

---

### User Story 2 - Encontrar complementos que no cuadran (Priority: P1)

La misma persona ve qué complementos contradicen a su factura o a los pagos anteriores, con el dato esperado y el encontrado, para pedir la corrección.

**Why this priority**: sin esto, un saldo calculado con complementos equivocados parecería correcto.

**Independent Test**: una carpeta ficticia por cada código de la tabla de hallazgos provoca ese código y solo los que se derivan de él. `MES-004` siempre llega con `MES-002` o `MES-003`, porque pagar de más exige un saldo alterado o una parcialidad repetida.

**Acceptance Scenarios**:

1. **Given** un complemento cuya factura no está en la carpeta, **When** se revisa el mes, **Then** aparece `MES-001` con el folio fiscal que falta.
2. **Given** una segunda parcialidad cuyo saldo anterior no es el que dejó la primera, **When** se revisa el mes, **Then** aparece `MES-002` con ambos importes.
3. **Given** dos complementos distintos con la misma parcialidad de una factura, **When** se revisa el mes, **Then** aparece `MES-003`.
4. **Given** pagos que suman más que el total de la factura, **When** se revisa el mes, **Then** aparece `MES-004` con el exceso.

---

### User Story 3 - Detectar complementos tardíos (Priority: P2)

La persona ve qué complementos se emitieron después del plazo, que es el quinto día natural del mes siguiente al pago.

**Why this priority**: es útil, pero depende de una fuente que la constitución aún no admite (ver Dependencias).

**Independent Test**: con un pago del 28 de septiembre, un complemento del 5 de octubre no genera hallazgo y uno del 6 sí.

**Acceptance Scenarios**:

1. **Given** un pago del 28 de septiembre y un complemento del 5 de octubre, **When** se revisa el mes, **Then** no hay hallazgo.
2. **Given** el mismo pago y un complemento del 6 de octubre, **When** se revisa el mes, **Then** aparece `MES-006` con la fecha límite.
3. **Given** un complemento con pagos de varias fechas, **When** se revisa el mes, **Then** cada pago se compara con su propio plazo.

---

### User Story 4 - Pedir la revisión a un agente (Priority: P2)

Quien usa Claude o Codex pide "revisa mis facturas de noviembre" y recibe la misma revisión que en la terminal, sobre la carpeta que ya configuró.

**Why this priority**: es la forma de uso para quien no usa la terminal, pero repite el resultado de las historias 1 y 2.

**Independent Test**: la misma carpeta y el mismo mes dan pendientes y hallazgos idénticos en la terminal y en el agente.

**Acceptance Scenarios**:

1. **Given** una carpeta configurada, **When** la persona pide revisar un mes, **Then** recibe los pendientes y los hallazgos.
2. **Given** que no hay carpeta configurada, **When** lo pide, **Then** recibe la explicación de cómo configurarla.

### Edge Cases

- **Archivos que no se pueden usar**: un XML dañado, con esquema inválido, sin timbre o que no es CFDI 4.0 no detiene la revisión. Se lista como "no revisado", con su motivo.
- **Copias**: el mismo comprobante en dos archivos cuenta una vez. Si dos archivos tienen el mismo folio fiscal y distinto contenido, no se usa ninguno y ambos se listan como no revisados.
- **Sustituciones**: si un comprobante de la carpeta sustituye a otro (relación 04), el sustituido no cuenta en los saldos y se indica cuál lo reemplazó. Esto aplica aunque el sustituto sea de un mes posterior, porque el original ya no debe usarse.
- **Canceladas**: sin conexión no se puede saber si un comprobante está cancelado. El reporte lo advierte siempre.
- **Notas de crédito**: si una nota de crédito de la carpeta se relaciona con una factura con saldo, se muestra junto a ella. Solo se resta si los complementos ya la reflejan, es decir, si un saldo anterior baja justo por esa nota o por menos. En ese caso no aparece `MES-002`.
- **Otra moneda**: el saldo se calcula en la moneda de la factura. Los totales se dan por moneda y no se convierten.
- **Documento sin folio fiscal**: el complemento puede citar un número de operación en lugar de un folio fiscal. Se lista como no relacionado, sin contarlo como error.
- **Pagos previos fuera de la carpeta**: si la primera parcialidad disponible no es la número 1, se parte de su saldo anterior y se avisa que faltan complementos, sin `MES-002`.
- **Varios contribuyentes**: si no se indica el RFC y no hay uno solo presente en todos los comprobantes, se pide indicarlo. No se adivina.
- **Comprobantes ajenos**: los que no tienen al contribuyente como emisor ni receptor se listan como no revisados.
- **Listas muy largas**: a un agente se le entregan como máximo 200 pendientes y 200 hallazgos, con un aviso y los totales completos. La terminal los muestra todos.
- **Carpeta vacía, sin permisos o inexistente**: mensaje claro, sin reporte.

## Requirements *(mandatory)*

### Functional Requirements

**Entrada**

- **FR-001**: La persona MUST poder pedir la revisión con una carpeta y un mes (año y mes). El RFC del contribuyente es opcional si se puede deducir sin duda.
- **FR-002**: La revisión MUST leer solo los `.xml` que están directamente en la carpeta, sin modificarlos y con las mismas protecciones y el mismo límite de tamaño por archivo que la validación de una factura.
- **FR-003**: La revisión MUST tomar en cuenta las facturas emitidas hasta el último día del mes, aunque sean de meses anteriores, y los pagos con fecha de pago hasta ese día. Lo posterior no cuenta.

**Saldos**

- **FR-004**: Para cada factura PPD, MUST calcular su saldo como el total menos los importes pagados en sus complementos, y mostrar los pagos que lo explican.
- **FR-005**: MUST separar las facturas emitidas de las recibidas por el contribuyente, con el número de facturas y el saldo de cada grupo por moneda.
- **FR-006**: Una factura con saldo MUST presentarse como "pendiente", no como error: puede que aún no se haya pagado.

**Hallazgos**

- **FR-007**: MUST detectar estos casos, cada uno con el comprobante afectado y el valor esperado y el encontrado cuando existan:

| Código | Severidad | Qué detecta | Respaldo |
|---|---|---|---|
| `MES-001` | aviso | La factura que cita un complemento no está en la carpeta | Pagos 2.0, `IdDocumento` |
| `MES-002` | error | El saldo anterior no es el total de la factura (primera parcialidad) o el saldo que dejó la anterior | Pagos 2.0, `ImpSaldoAnt` |
| `MES-003` | error | Una parcialidad está repetida en dos pagos distintos | Pagos 2.0, `NumParcialidad` |
| `MES-004` | error | Los pagos suman más que el total de la factura | Pagos 2.0, `ImpSaldoAnt` e `ImpPagado` |
| `MES-005` | error | La moneda del documento en el complemento no es la de la factura | Pagos 2.0, `MonedaDR` |
| `MES-006` | aviso | El complemento se emitió después del plazo | RMF, regla 2.7.1.32 |

- **FR-008**: Cada regla MUST tener su fragmento oficial en el repo antes de implementarse. Sin él, sale del alcance.
- **FR-008a**: `MES-001` y `MES-006` MUST aparecer solo para pagos con fecha de pago en el mes revisado. Los demás, solo para facturas con saldo al cierre o con un pago en ese mes, para no repetir problemas viejos ya cerrados.
- **FR-009**: Los códigos `MES-*` MUST NOT cambiar el veredicto ni los hallazgos de cada factura por separado.

**Reporte**

- **FR-010**: El reporte MUST incluir: mes, contribuyente, archivos leídos y no revisados con su motivo, pendientes, hallazgos y la advertencia de que no se consultó si hay comprobantes cancelados.
- **FR-011**: El reporte MUST poder obtenerse como texto legible, en español e inglés, y como datos estructurados con versión propia, separada de la del reporte de una factura.
- **FR-012**: En la terminal, el código de salida MUST distinguir entre una revisión sin errores, una con hallazgos de severidad error y una que no se pudo hacer. Los pendientes y los avisos no cuentan como error.
- **FR-013**: La misma entrada MUST producir siempre el mismo reporte, en el mismo orden y sin depender del nombre ni del orden de los archivos.

**Privacidad**

- **FR-014**: La revisión MUST NOT abrir conexiones de red ni usar IA.
- **FR-015**: Desde un agente, la revisión MUST limitarse a la carpeta configurada, y la documentación MUST aclarar que el reporte, con RFC y nombres, llega al proveedor del modelo de ese agente.

### Key Entities

- **Revisión**: el resultado para un contribuyente y un mes.
- **Factura con saldo**: factura PPD, su contraparte, total, pagos aplicados y saldo.
- **Pago aplicado**: parte de un complemento que corresponde a una factura: fecha de pago, parcialidad, saldo anterior, importe pagado y saldo restante.
- **Hallazgo del mes**: código `MES-*`, severidad, comprobante afectado, valores esperado y encontrado, y su referencia oficial.
- **Archivo no revisado**: nombre y motivo.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: En las carpetas de prueba, el 100 % de los saldos coincide al centavo con el calculado a mano.
- **SC-002**: Cada código `MES-*` se detecta en su caso de prueba, y una carpeta correcta no produce ninguno.
- **SC-003**: Una carpeta de 1,000 comprobantes se revisa en menos de 1 minuto en una computadora con 4 núcleos.
- **SC-004**: La terminal y el agente dan el mismo resultado en el 100 % de los casos de prueba dentro del límite de 200.
- **SC-005**: Los reportes de una sola factura no cambian: todas las pruebas existentes siguen pasando.
- **SC-006**: Al menos dos contadores que vean un reporte ficticio identifican, sin ayuda, qué factura está pendiente y a quién pedirle qué.

## Dependencies

- **Enmienda a la constitución**: el principio II solo admite el Anexo 20 como respaldo. `MES-006` se apoya en la Resolución Miscelánea Fiscal (RMF), así que necesita una enmienda aprobada en su propio PR. Las historias 1, 2 y 4 no dependen de ella.
- **Texto oficial de la regla 2.7.1.32**: falta copiar el fragmento desde el DOF, y revisar que la RMF 2027 la conserve igual.

## Assumptions

- La persona ya tiene los XML; esta spec no los descarga del SAT.
- La carpeta puede estar incompleta. Por eso se dice "sin complemento en la carpeta" y no "el proveedor no lo emitió".
- Solo se revisan CFDI 4.0 con complemento de pagos 2.0.
- Las facturas PUE no se cruzan: sin el estado de cuenta no se puede saber si se pagaron.

## Fuera de alcance

- IVA del mes, requisitos para deducir y lista 69-B: van en la siguiente spec.
- Consulta de cancelaciones al SAT, conciliación con el banco y contabilidad.
- Avisar que el emisor o el receptor del complemento no son los de la factura: no se encontró respaldo oficial, y con factoraje puede ser correcto.
- Exportar a Excel y revisar varios contribuyentes a la vez.
- Redactar mensajes al proveedor con IA.
