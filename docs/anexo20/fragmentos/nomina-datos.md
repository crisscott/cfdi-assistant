# Fragmento: Datos generales, Emisor y Receptor del complemento de nómina 1.2

Respalda: spec 014 (`NOM-012` a `NOM-027`).

## Estándar del complemento de nómina 1.2 (revisión C)

`Estandar_nomina12_29122021.pdf`, sección 4 "Validaciones adicionales a realizar por el Proveedor",
págs. 50 a 53:

> Debe existir el atributo TotalPercepciones o TotalOtrosPagos, o ambos.
> Elemento: Nomina
> Atributos:
> TipoNomina
> Validar El valor de este atributo debe ser una clave del catálogo c_TipoNomina publicado
> en el Portal del SAT en Internet.
> Cuando el tipo de nómina sea ordinaria el tipo de periodicidad de pago debe ser
> distinta de la clave “99” y si el tipo de nómina es extraordinaria debe ser “99”.
> FechaInicialPago
> Validar
> El valor de este atributo debe ser menor o igual al valor del atributo
> FechaFinalPago.
> FechaFinalPago
> Validar El valor de este atributo debe ser mayor o igual al valor del atributo
> FechaInicialPago.
> TotalPercepciones
> Validar Si no existe el nodo Percepciones, este atributo no debe existir.
> Si existe el nodo Percepciones, el valor del atributo debe ser igual a la suma de
> los atributos TotalSueldos más TotalSeparacionIndemnizacion más
> TotalJubilacionPensionRetiro del nodo Percepciones.
> TotalDeducciones
> Validar Si no existe el nodo Deducciones, este atributo no debe existir.
> El valor de este atributo debe ser igual a la suma de los atributos
> TotalOtrasDeducciones más TotalImpuestosRetenidos del elemento
> Deducciones.
> TotalOtrosPagos
> Validar Si existe el nodo OtrosPagos, este atributo debe existir. Si existe el nodo
> OtrosPagos, el valor de este atributo debe ser igual a la suma de los atributos
> Importe de los nodos nomina12:OtrosPagos:OtroPago.
> Elemento: Nomina
> Elemento: Emisor
> Atributos:
> RfcPatronOrigen
> Validar El RFC registrado en este atributo debe estar inscrito no cancelado en el SAT
> (l_RFC).
> RegistroPatronal
> Validar Debe existir cuando la clave del atributo TipoContrato sea del 01 al 08, en caso
> contrario, no debe existir.
> Si existe este atributo deben existir los atributos nomina12:Receptor:
> NumSeguridadSocial, nomina12:Receptor:FechaInicioRelLaboral,
> nomina12:Receptor:Antigüedad, nomina12:Receptor:RiesgoPuesto y
> nomina12:Receptor:SalarioDiarioIntegrado.
> Elemento: Nomina
> Elemento: Emisor
> Elemento: EntidadSNCF
> Atributos:
> Validar Si el RFC del emisor existe en el listado de RFC inscritos no cancelados en el
> SAT (l_RFC) con marca de unidad adherida al Sistema Nacional de Coordinación
> Fiscal, este elemento debe existir, en caso contrario, no debe existir.
> OrigenRecurso
> Validar El valor de este atributo debe ser una clave del catálogo c_OrigenRecurso
> publicado en el Portal del SAT en Internet.
> Si el valor registrado en este atributo corresponde a la clave “IM” (Ingresos
> Mixtos), el atributo MontoRecursoPropio debe existir, en caso contrario, no debe
> existir.
> MontoRecursoPropio
> Validar El valor de este atributo debe ser menor que la suma de los valores de los
> atributos TotalPercepciones y TotalOtrosPagos.
> Elemento: Nomina
> Atributos:
> TipoContrato
> Validar El valor de este atributo debe ser una clave del catálogo c_TipoContrato
> publicado en el Portal del SAT en Internet.
> TipoJornada
> Validar El valor de este atributo debe ser una clave del catálogo de c_TipoJornada
> publicado en el Portal del SAT en Internet.
> FechaInicioRelLaboral
> Validar El valor de este atributo debe ser menor o igual al atributo FechaFinalPago.
> Antigüedad
> Validar Si el valor tiene el patrón P[1-9][0-9]{0,3}W, entonces el valor numérico del
> atributo debe ser menor o igual al cociente de (la suma del número de días
> transcurridos entre la FechaInicioRelLaboral y la FechaFinalPago más uno)
> dividido entre siete; en caso contrario, el valor registrado debe corresponder con
> el número de años, meses y días transcurridos entre la FechaInicioRelLaboral y
> la FechaFinalPago.
> TipoRegimen
> Validar El valor de este atributo debe ser una clave del catálogo de c_TipoRegimen
> publicado en el Portal del SAT en Internet.
> Si el atributo TipoContrato tiene una clave entre los valores 01 y 08 del catálogo
> c_TipoContrato, entonces este atributo debe contener alguna de las siguientes
> claves “02”, “03” o “04”.
> Si el atributo TipoContrato tiene una clave “09” o superior, entonces este atributo
> debe ser una clave “05” hasta el “99”.
> Si el valor de este atributo tiene la clave “02”, debe existir el campo TipoOtroPago
> con la clave “002”, siempre que, no se haya registrado otro elemento OtroPago
> con el valor “007” o “008” en el atributo TipoOtroPago.
> Si en este atributo existe una clave distinta a “02”, el atributo TipoOtroPago no
> deberá contener la clave “002”, “007” o “008”.
> RiesgoPuesto
> Validar El valor de este atributo debe ser una clave del catálogo de c_RiesgoPuesto
> publicado en el Portal del SAT en Internet.
> PeriodicidadPago
> Validar El valor de este atributo debe ser una clave del catálogo de c_PeriodicidadPago
> publicado en el Portal del SAT en Internet.
> Banco
> Validar El valor de este atributo debe ser una clave del catálogo de c_Banco publicado
> en el Portal del SAT en Internet.
> CuentaBancaria
> Validar El valor de este atributo debe tener una longitud de 10, 11, 16 ó 18 posiciones.
> Si se registra una cuenta CLABE (número con 18 posiciones), no debe existir el
> atributo Banco. Se debe confirmar que el dígito de control es correcto.
> Si se registra una cuenta de tarjeta de débito a 16 posiciones o una cuenta
> bancaria a 11 posiciones o un número de teléfono celular a 10 posiciones, debe
> existir el atributo Banco.
> ClaveEntFed
> Validar El valor de este atributo debe ser una clave del catálogo de c_Estado, donde la
> clave de país es “MEX”.
> Elemento: Receptor
> Nodo: SubContratacion
> Atributos:
> RfcLabora
> Validar El valor de este atributo debe existir en la lista de RFC inscritos no cancelados
> en el SAT (l_RFC).
> Si el empleado trabajó para la empresa emisora del recibo, debe registrarse el
> RFC del emisor.
> PorcentajeTiempo
> Validar La suma de los valores PorcentajeTiempo registrados debe ser igual a 100.

## Guía de llenado del comprobante de nómina

`Guia_llenado_Nomina.pdf`, campo `Antigüedad` (págs. 34 a 36):

> El valor de este campo deber ser menor o igual que el tiempo transcurrido entre la
> fecha de inicio de relación laboral y la fecha final de pago.
> […]
> Es importante mencionar que el registro se realiza conforme al año calendario.
> Ejemplo:
> Si un trabajador tiene una antigüedad de un mes (marzo 2022).
> Antigüedad= P31D
> […]
> Si un trabajador tiene una antigüedad de un mes (febrero 2022).
> Antigüedad= P28D

## Matriz de errores del complemento de nómina 1.2 (revisión C)

`29122021_Matriz_ErroresNomina_v12_RevC.xls`:

| Código | Regla de validación |
|---|---|
| `NOM31` | En el nodo Nomina, debe existir el atributo TotalPercepciones o TotalOtrosPagos, o ambos. |
| `NOM33` | Si el atributo Nomina.TipoNomina es ordinaria el tipo de periodicidad de pago debe ser distinta de la clave "99". |
| `NOM34` | Si el atributo Nomina.TipoNomina es extraordinaria el tipo de periodicidad de pago debe ser la clave "99". |
| `NOM35` | El atributo Nomina.FechaInicialPago debe ser menor o igual al valor del atributo FechaFinalPago. |
| `NOM36` | Si el nodo Percepciones no existe, el atributo Nomina.TotalPercepciones no debe existir. |
| `NOM37` | Si el nodo Percepciones existe, el valor de Nomina.TotalPercepciones debe ser igual a la suma de los atributos TotalSueldos más TotalSeparacionIndemnizacion más TotalJubilacionPensionRetiro del nodo Percepciones. |
| `NOM38` | Si el nodo Deducciones no existe, el atributo de Nomina.TotalDeducciones no debe existir. |
| `NOM39` | Si el nodo Deducciones existe, el valor de Nomina.TotalDeducciones debe ser igual a la suma de los atributos TotalOtrasDeducciones más TotalImpuestosRetenidos del elemento Deducciones. |
| `NOM40` | Si el nodo OtrosPagos existe, el atributo Nomina.TotalOtrosPagos debe existir y su valor debe ser igual a la suma de los atributos Importe de los nodos nomina12:OtrosPagos:OtroPago. |
| `NOM42` | Si el atributo TipoContrato está entre las claves del 01 al 08, el atributo Nomina.Emisor.RegistroPatronal debe existir. |
| `NOM43` | Si el atributo TipoContrato tiene el valor 09, 10 o 99, el atributo Nomina.Emisor.RegistroPatronal no debe existir. |
| `NOM44` | Si el atributo Nomina.Emisor.RegistroPatronal existe, deben existir los atributos nomina12:Receptor: NumSeguridadSocial, nomina12:Receptor:FechaInicioRelLaboral, nomina12:Receptor:Antigüedad, nomina12:Receptor:RiesgoPuesto y nomina12:Receptor:SalarioDiarioIntegrado. |
| `NOM48` | Si el valor registrado en el atributo Nomina.Emisor.EntidadSNCF.OrigenRecurso corresponde a la clave "IM" (Ingresos Mixtos), el atributo MontoRecursoPropio debe existir. |
| `NOM49` | Si el valor registrado en el atributo Nomina.Emisor.EntidadSNCF.OrigenRecurso es diferente a la clave "IM" (Ingresos Mixtos), el atributo MontoRecursoPropio no debe existir. |
| `NOM50` | El atributo Nomina.Emisor.EntidadSNCF.MontoRecursoPropio debe ser menor que la suma de los valores de los atributos TotalPercepciones y TotalOtrosPagos. |
| `NOM53` | El atributo Nomina.Receptor.FechaInicioRelLaboral, debe ser menor o igual al atributo FechaFinalPago. |
| `NOM54` | Si el atributo Nomina.Receptor.Antigüedad tiene el patrón P[1-9][0-9]{0,3}W, entonces el valor numérico del atributo Nomina.Receptor.Antigüedad, debe ser menor o igual al cociente de (la suma del número de días transcurridos entre la FechaInicioRelLaboral y la FechaFinalPago más uno) dividido entre siete. |
| `NOM55` | Si el atributo Nomina.Receptor.Antigüedad tiene el patrón P(([1-9][0-9]?Y)?([1-9]|1[012])M)?([0]|[1-9]|[12][0-9]|3[01])D, entonces el valor registrado debe corresponder con el número de años, meses y días transcurridos entre la FechaInicioRelLaboral y la FechaFinalPago. |
| `NOM57` | Si el atributo TipoContrato tiene una clave entre los valores "01" y "08" del catálogo c_TipoContrato entonces el atributo Nomina.Receptor.TipoRegimen debe contener alguna de las siguientes claves "02", "03" o "04". |
| `NOM58` | Si el atributo TipoContrato tiene una clave "09" o superior, entonces el atributo Nomina.Receptor.TipoRegimen debe ser una clave "05" hasta el "99". |
| `NOM62` | El atributo Nomina.Receptor.CuentaBancaria debe tener una longitud de 10, 11, 16 o 18 posiciones. |
| `NOM63` | Si se registra una cuenta CLABE (número con 18 posiciones), el atributo Banco no debe existir. |
| `NOM64` | Si se registra una cuenta CLABE (número con 18 posiciones), se debe confirmar que el dígito de control es correcto. |
| `NOM65` | Si se registra una cuenta de tarjeta de débito a 16 posiciones o una cuenta bancaria a 11 posiciones o un número de teléfono celular a 10 posiciones, debe existir el atributo Banco. |
| `NOM66` | El valor del atributo Nomina.Receptor.ClaveEntFed debe ser una clave del catálogo de c_Estado, donde la clave de país es "MEX". |
| `NOM68` | La suma de los valores PorcentajeTiempo registrados en el atributo Nomina.Receptor.SubContratacion.PorcentajeTiempo debe ser igual a 100. |

## Catálogo c_Estado

`catCFDI_V_4_20261204.xls`, hoja `c_Estado`: las 32 claves con `c_Pais` `MEX` son AGU, BCN, BCS,
CAM, CHP, CHH, COA, COL, CMX, DUR, GUA, GRO, HID, JAL, MEX, MIC, MOR, NAY, NLE, OAX, PUE, QUE, ROO,
SLP, SIN, SON, TAB, TAM, TLA, VER, YUC y ZAC.

## Notas para implementar

- Antigüedad en semanas: el cociente es entero (días de `FechaInicioRelLaboral` a `FechaFinalPago`
  más uno, entre siete, truncado).
- Antigüedad en años, meses y días: el estándar pide que "corresponda" y la guía que sea "menor o
  igual" al tiempo transcurrido, contando ambos días (marzo completo = `P31D`). Solo se reporta la
  antigüedad que excede ese tiempo; registrar menos no es error.
- Con `FechaInicioRelLaboral` posterior a `FechaFinalPago` (`NOM53`) no se revisa la antigüedad.
- "TipoContrato 09 o superior" incluye 10 y 99; el `TipoRegimen` de 05 a 99 se compara como clave
  de dos dígitos.
- `NOM64` (dígito de control de la CLABE): el SAT no publica el algoritmo, así que no se implementa.
