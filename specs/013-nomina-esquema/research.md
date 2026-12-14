# Research: Esquema y comprobante de nómina (v0.6)

## 1. Decisiones

- **Documentos**: estándar y Matriz revisión C (2021-12-29), los más recientes en la página del
  complemento de nómina del SAT. El XSLT de nómina ya estaba incluido y es idéntico al publicado.
- **Esquema**: `nomina12.xsd` importa `catCFDI.xsd`, `tdCFDI.xsd` y `catNomina.xsd`; se resuelven
  contra las copias locales. Con eso, las claves de los catálogos de nómina (`NOM32`, `NOM47`,
  `NOM51`, `NOM52`, `NOM56`, `NOM59` a `NOM61`, `NOM76`, `NOM88`, `NOM93`, `NOM97`, `NOM104`) y la
  CURP del receptor (`NOM10`) quedan en `XSD-003`.
- **Códigos**: se agrupan como en pagos (valores fijos, atributos que no van, hijos del concepto).
- **Receptor**: persona física = RFC de 13 posiciones; el genérico `XAXX010101000` también tiene
  13 y el estándar lo admite para el empleado fallecido.
- **Totales del concepto**: se suman `TotalPercepciones + TotalOtrosPagos` y `TotalDeducciones` de
  todos los complementos de nómina ("Puede existir más de un complemento Nómina"); solo se comparan
  cuando hay un único concepto.
- **Fuera de alcance**: `NOM9`, `NOM41`, `NOM45`, `NOM46` y `NOM67` dependen de la lista de RFC
  del SAT.
- **Datos de prueba**: el empleado usa `XOJI740919U48`, persona física del paquete "Certificados de
  prueba" del SAT, con una CURP ficticia.

## 2. Fixtures

| Fixture | Cambio | Hallazgo |
|---|---|---|
| `valid/nomina.xml` | Nómina ordinaria quincenal: 10000.00 de percepciones, 1500.00 de deducciones | — |
| `xsd-003/nomina-sin-curp.xml` | sin `Curp` del receptor de nómina | `XSD-003` |
| `nom-001/ingreso-con-nomina.xml` | ingreso con el complemento | `NOM-001` |
| `nom-002/sin-nomina.xml` | comprobante N sin complemento | `NOM-002` |
| `nom-003/exportacion.xml` | Exportacion 03 | `NOM-003` |
| `nom-004/unidad.xml` | concepto con Unidad | `NOM-004` |
| `nom-005/receptor-moral.xml` | receptor con RFC de 12 | `NOM-005` (y `CAT-003`, `CAT-004` del régimen y uso) |
| `nom-006/dos-conceptos.xml` | dos conceptos de 5000.00 | `NOM-006` |
| `nom-007/descripcion.xml` | "Pago de nomina" sin acento | `NOM-007` |
| `nom-008/cuenta-predial.xml` | concepto con CuentaPredial | `NOM-008` |
| `nom-009/valor-unitario.xml` | TotalOtrosPagos 100.00 | `NOM-009` (2) |
| `nom-010/descuento.xml` | TotalDeducciones 1501.00 | `NOM-010` |
| `nom-011/curp-emisor-moral.xml` | CURP en el emisor persona moral | `NOM-011` |
