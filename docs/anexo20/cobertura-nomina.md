# Cobertura de la Matriz de errores del complemento de nómina 1.2

Compara cada código de la Matriz de errores del complemento de nómina 1.2, revisión C (`29122021_Matriz_ErroresNomina_v12_RevC.xls`, ver [README](README.md)), con lo que valida este proyecto. Es el equivalente de [cobertura.md](cobertura.md) para el complemento de nómina.

La tabla se generó desde el `.xls` original (leído con `xlrd`); la regla es el texto del SAT sin cambios. Al agregar reglas, actualiza los estados en el mismo PR.

El contenido del complemento se valida contra `nomina12.xsd` y `catNomina.xsd` desde la spec 013 (`XSD-003`), que también cubre las claves de sus catálogos. Las reglas del comprobante de nómina (`NOM1` a `NOM30`) quedaron en la spec 013 (`NOM-001` a `NOM-011`), y las de los datos generales, el emisor y el receptor (`NOM31` a `NOM68`) en la spec 014 (`NOM-012` a `NOM-027`), y las de percepciones, deducciones, otros pagos e incapacidades (`NOM69` a `NOM108`) en la spec 015 (`NOM-028` a `NOM-044`).

## Resumen

| Estado | Códigos | Qué significa |
|---|---|---|
| Cubierto | 86 | Una regla del proyecto lo revisa (código del proyecto entre paréntesis) |
| XSD | 14 | Lo revisa el esquema `nomina12.xsd` o su catálogo `catNomina.xsd` (`XSD-003`) |
| Candidato | 0 | Se puede validar sin red; candidato para las siguientes specs |
| Fuera de alcance | 7 | Necesita listas del SAT (RFC inscritos y sus marcas) o límites que cambian por decreto |
| No aplica | 2 | Error no clasificado, o sin texto oficial suficiente para implementarlo |

Total: 109 códigos.

## Tabla completa

| Código SAT | Regla de validación del SAT | Estado |
|---|---|---|
| `NOM1` | En el atributo Comprobante.Moneda se debe registrar el valor "MXN". | Cubierto: NOM-003 |
| `NOM2` | En el atributo Comprobante.TipoDeComprobante, se debe registrar la clave "N". | Cubierto: NOM-001 |
| `NOM3` | En el atributo Comprobante.Exportacion, se debe registrar la clave "01". | Cubierto: NOM-003 |
| `NOM4` | El nodo Comprobante.InformacionGlobal, no debe existir. | Cubierto: NOM-004 |
| `NOM5` | Si el atributo Comprobante.Emisor.Rfc, tiene longitud 12 (RFC de persona moral), entonces no debe existir el atributo Nomina12:Emisor:Curp. | Cubierto: NOM-011 |
| `NOM6` | Si el atributo Comprobante.Emisor.Rfc tiene longitud 13, el atributo Nomina12:Emisor:Curp, debe existir. | Cubierto: NOM-011 |
| `NOM7` | El atributo Comprobante.Emisor.FacAtrAdquirente, no debe existir. | Cubierto: NOM-004 |
| `NOM8` | El atributo Comprobante.Receptor.Rfc debe ser persona física. | Cubierto: NOM-005 |
| `NOM9` | El atributo Comprobante.Receptor.Rfc debe estar en la lista de RFC inscritos no cancelados en el SAT (l_RFC). | Fuera de alcance: lista de RFC inscritos (l_RFC) |
| `NOM10` | Si el atributo Comprobante.Receptor.Rfc tiene registrado el RFC genérico XAXX010101000, el atributo Nomina12:Receptor:Curp, debe existir. | XSD |
| `NOM11` | En el atributo Comprobante.Receptor.RegimenFiscalReceptor, se debe registrar la clave "605", aún y cuando el atributo Comprobante.Receptor.Rfc tenga registrado el RFC genérico XAXX010101000. | Cubierto: NOM-003 |
| `NOM12` | En el atributo Comprobante.Receptor.UsoCFDI, se debe registrar la clave "CN01". | Cubierto: NOM-003 |
| `NOM13` | El nodo Comprobante.Conceptos.Concepto, se debe registrar solo un nodo concepto sin elementos hijo. | Cubierto: NOM-006 y NOM-008 |
| `NOM14` | El atributo Comprobante.Conceptos.Concepto.ClaveProdServ, se debe registrar la clave "84111505". | Cubierto: NOM-007 |
| `NOM15` | El atributo Comprobante.Conceptos.Concepto.NoIdentificacion, no debe existir. | Cubierto: NOM-004 |
| `NOM16` | El atributo Comprobante.Conceptos.Concepto.Cantidad, se debe registrar la clave “1”. | Cubierto: NOM-007 |
| `NOM17` | El atributo Comprobante.Conceptos.Concepto.ClaveUnidad, se debe registrar la clave “ACT”. | Cubierto: NOM-007 |
| `NOM18` | El atributo Comprobante.Conceptos.Concepto.Unidad, no debe existir. | Cubierto: NOM-004 |
| `NOM19` | El atributo Comprobante.Conceptos.Concepto.Descripcion, se debe registrar el valor “Pago de nómina”. | Cubierto: NOM-007 |
| `NOM20` | El atributo Comprobante.Conceptos.Concepto,.ValorUnitario, se debe registrar la suma de los atributos TotalPercepciones más TotalOtrosPagos. | Cubierto: NOM-009 |
| `NOM21` | El atributo Comprobante.Conceptos.Concepto.Importe, se debe registrar la suma de los atributos TotalPercepciones más TotalOtrosPagos. | Cubierto: NOM-009 |
| `NOM22` | El atributo Comprobante.Conceptos.Concepto.Descuento, se debe registrar el valor del campo Nomina12:TotalDeducciones. | Cubierto: NOM-010 |
| `NOM23` | El atributo Comprobante.Conceptos.Concepto.ObjetoImp, se debe registrar la clave “01”. | Cubierto: NOM-007 |
| `NOM24` | El nodo Comprobante.Conceptos.Concepto.Impuestos, no debe existir. | Cubierto: NOM-008 |
| `NOM25` | El nodo Comprobante.Conceptos.Concepto.ACuentaTerceros, no debe existir. | Cubierto: NOM-008 |
| `NOM26` | El nodo Comprobante.Conceptos.Concepto.InformacionAduanera, no debe existir. | Cubierto: NOM-008 |
| `NOM27` | El nodo Comprobante.Conceptos.Concepto.CuentaPredial, no debe existir. | Cubierto: NOM-008 |
| `NOM28` | El nodo Comprobante.Conceptos.Concepto.ComplementoConcepto, no debe existir. | Cubierto: NOM-008 |
| `NOM29` | El nodo Comprobante.Conceptos.Concepto.Parte, no debe existir. | Cubierto: NOM-008 |
| `NOM30` | El nodo Nomina se debe registrar como un nodo hijo del nodo Complemento en el CFDI. | Cubierto: NOM-002 |
| `NOM31` | En el nodo Nomina, debe existir el atributo TotalPercepciones o TotalOtrosPagos, o ambos. | Cubierto: NOM-012 |
| `NOM32` | El atributo Nomina.TipoNomina debe ser una clave del catálogo c_TipoNomina. | XSD |
| `NOM33` | Si el atributo Nomina.TipoNomina es ordinaria el tipo de periodicidad de pago debe ser distinta de la clave "99". | Cubierto: NOM-013 |
| `NOM34` | Si el atributo Nomina.TipoNomina es extraordinaria el tipo de periodicidad de pago debe ser la clave "99". | Cubierto: NOM-013 |
| `NOM35` | El atributo Nomina.FechaInicialPago debe ser menor o igual al valor del atributo FechaFinalPago. | Cubierto: NOM-014 |
| `NOM36` | Si el nodo Percepciones no existe, el atributo Nomina.TotalPercepciones no debe existir. | Cubierto: NOM-015 |
| `NOM37` | Si el nodo Percepciones existe, el valor de Nomina.TotalPercepciones debe ser igual a la suma de los atributos TotalSueldos más TotalSeparacionIndemnizacion más TotalJubilacionPensionRetiro del nodo Percepciones. | Cubierto: NOM-016 |
| `NOM38` | Si el nodo Deducciones no existe, el atributo de Nomina.TotalDeducciones no debe existir. | Cubierto: NOM-015 |
| `NOM39` | Si el nodo Deducciones existe, el valor de Nomina.TotalDeducciones debe ser igual a la suma de los atributos TotalOtrasDeducciones más TotalImpuestosRetenidos del elemento Deducciones. | Cubierto: NOM-016 |
| `NOM40` | Si el nodo OtrosPagos existe, el atributo Nomina.TotalOtrosPagos debe existir y su valor debe ser igual a la suma de los atributos Importe de los nodos nomina12:OtrosPagos:OtroPago. | Cubierto: NOM-016 |
| `NOM41` | El atributo Nomina.Emisor.RfcPatronOrigen debe estar inscrito no cancelado en el SAT (l_RFC). | Fuera de alcance: lista de RFC inscritos (l_RFC) |
| `NOM42` | Si el atributo TipoContrato está entre las claves del 01 al 08, el atributo Nomina.Emisor.RegistroPatronal debe existir. | Cubierto: NOM-017 |
| `NOM43` | Si el atributo TipoContrato tiene el valor 09, 10 o 99, el atributo Nomina.Emisor.RegistroPatronal no debe existir. | Cubierto: NOM-017 |
| `NOM44` | Si el atributo Nomina.Emisor.RegistroPatronal existe, deben existir los atributos nomina12:Receptor: NumSeguridadSocial, nomina12:Receptor:FechaInicioRelLaboral, nomina12:Receptor:Antigüedad, nomina12:Receptor:RiesgoPuesto y nomina12:Receptor:SalarioDiarioIntegrado. | Cubierto: NOM-018 |
| `NOM45` | Si el RFC del emisor existe en el listado de RFC inscritos no cancelados en el SAT (l_RFC) con marca de unidad adherida al Sistema Nacional de Coordinación Fiscal, el elemento Nomina.Emisor.EntidadSNCF debe existir. | Fuera de alcance: marca de unidad adherida al SNCF en la lista de RFC (l_RFC) |
| `NOM46` | Si el RFC del emisor existe en el listado de RFC inscritos no cancelados en el SAT (l_RFC) sin marca de unidad adherida al Sistema Nacional de Coordinación Fiscal, el elemento Nomina.Emisor.EntidadSNCF no debe existir. | Fuera de alcance: marca de unidad adherida al SNCF en la lista de RFC (l_RFC) |
| `NOM47` | El atributo Nomina.Emisor.EntidadSNCF.OrigenRecurso debe ser una clave del catálogo c_OrigenRecurso publicado en el Portal del SAT en Internet. | XSD |
| `NOM48` | Si el valor registrado en el atributo Nomina.Emisor.EntidadSNCF.OrigenRecurso corresponde a la clave "IM" (Ingresos Mixtos), el atributo MontoRecursoPropio debe existir. | Cubierto: NOM-019 |
| `NOM49` | Si el valor registrado en el atributo Nomina.Emisor.EntidadSNCF.OrigenRecurso es diferente a la clave "IM" (Ingresos Mixtos), el atributo MontoRecursoPropio no debe existir. | Cubierto: NOM-019 |
| `NOM50` | El atributo Nomina.Emisor.EntidadSNCF.MontoRecursoPropio debe ser menor que la suma de los valores de los atributos TotalPercepciones y TotalOtrosPagos. | Cubierto: NOM-020 |
| `NOM51` | El atributo Nomina.Receptor.TipoContrato debe ser una clave del catálogo c_TipoContrato publicado en el Portal del SAT en Internet. | XSD |
| `NOM52` | El atributo Nomina.Receptor.TipoJornada debe ser una clave del catálogo de c_TipoJornada publicado en el Portal del SAT en Internet. | XSD |
| `NOM53` | El atributo Nomina.Receptor.FechaInicioRelLaboral, debe ser menor o igual al atributo FechaFinalPago. | Cubierto: NOM-021 |
| `NOM54` | Si el atributo Nomina.Receptor.Antigüedad tiene el patrón P[1-9][0-9]{0,3}W, entonces el valor numérico del atributo Nomina.Receptor.Antigüedad, debe ser menor o igual al cociente de (la suma del número de días transcurridos entre la FechaInicioRelLaboral y la FechaFinalPago más uno) dividido entre siete. | Cubierto: NOM-022 |
| `NOM55` | Si el atributo Nomina.Receptor.Antigüedad tiene el patrón P(([1-9][0-9]?Y)?([1-9]\|1[012])M)?([0]\|[1-9]\|[12][0-9]\|3[01])D, entonces el valor registrado debe corresponder con el número de años, meses y días transcurridos entre la FechaInicioRelLaboral y la FechaFinalPago. | Cubierto: NOM-022 |
| `NOM56` | El atributo Nomina.Receptor.TipoRegimen debe ser una clave del catálogo de c_TipoRegimen publicado en el Portal del SAT en Internet. | XSD |
| `NOM57` | Si el atributo TipoContrato tiene una clave entre los valores "01" y "08" del catálogo c_TipoContrato entonces el atributo Nomina.Receptor.TipoRegimen debe contener alguna de las siguientes claves "02", "03" o "04". | Cubierto: NOM-023 |
| `NOM58` | Si el atributo TipoContrato tiene una clave "09" o superior, entonces el atributo Nomina.Receptor.TipoRegimen debe ser una clave "05" hasta el "99". | Cubierto: NOM-023 |
| `NOM59` | El atributo Nomina.Receptor.RiesgoPuesto debe ser una clave del catálogo de c_RiesgoPuesto publicado en el Portal del SAT en Internet. | XSD |
| `NOM60` | El atributo Nomina.Receptor.PeriodicidadPago debe ser una clave del catálogo de c_PeriodicidadPago publicado en el Portal del SAT en Internet. | XSD |
| `NOM61` | El atributo Nomina.Receptor.Banco debe ser una clave del catálogo de c_Banco publicado en el Portal del SAT en Internet. | XSD |
| `NOM62` | El atributo Nomina.Receptor.CuentaBancaria debe tener una longitud de 10, 11, 16 o 18 posiciones. | Cubierto: NOM-024 |
| `NOM63` | Si se registra una cuenta CLABE (número con 18 posiciones), el atributo Banco no debe existir. | Cubierto: NOM-025 |
| `NOM64` | Si se registra una cuenta CLABE (número con 18 posiciones), se debe confirmar que el dígito de control es correcto. | No aplica: el SAT no publica el algoritmo del dígito de control |
| `NOM65` | Si se registra una cuenta de tarjeta de débito a 16 posiciones o una cuenta bancaria a 11 posiciones o un número de teléfono celular a 10 posiciones, debe existir el atributo Banco. | Cubierto: NOM-025 |
| `NOM66` | El valor del atributo Nomina.Receptor.ClaveEntFed debe ser una clave del catálogo de c_Estado, donde la clave de país es "MEX". | Cubierto: NOM-026 |
| `NOM67` | El valor del atributo Nomina.Receptor.SubContratacion.RfcLabora debe existir en la lista de RFC inscritos no cancelados en el SAT (l_RFC). | Fuera de alcance: lista de RFC inscritos (l_RFC) |
| `NOM68` | La suma de los valores PorcentajeTiempo registrados en el atributo Nomina.Receptor.SubContratacion.PorcentajeTiempo debe ser igual a 100. | Cubierto: NOM-027 |
| `NOM69` | En el elemento Nomina.Percepciones, la suma de los valores de los atributos TotalSueldos más TotalSeparacionIndemnizacion más TotalJubilacionPensionRetiro debe ser igual a la suma de los valores de los atributos TotalGravado más TotalExento. | Cubierto: NOM-029 |
| `NOM70` | El valor del atributo Nomina.Percepciones.TotalSueldos, debe ser igual a la suma de los atributos ImporteGravado e ImporteExento donde la clave expresada en el atributo TipoPercepcion sea distinta de "022", "023", "025", "039" y "044". | Cubierto: NOM-028 |
| `NOM71` | El valor del atributo Nomina.Percepciones.TotalSeparacionIndemnizacion, debe ser igual a la suma de los atributos ImporteGravado e ImporteExento donde la clave expresada en el atributo TipoPercepcion sea igual a "022", "023" o "025". | Cubierto: NOM-028 |
| `NOM72` | El valor del atributo Nomina.Percepciones.TotalJubilacionPensionRetiro, debe ser igual a la suma de los atributos ImporteGravado e importeExento donde la clave expresada en el atributo TipoPercepcion sea igual a "039" o "044". | Cubierto: NOM-028 |
| `NOM73` | El valor del atributo Nomina.Percepciones.TotalGravado, debe ser igual a la suma de los atributos ImporteGravado de los nodos Percepcion. | Cubierto: NOM-028 |
| `NOM74` | El valor del atributo Nomina.Percepciones.TotalExento, debe ser igual a la suma de los atributos ImporteExento de los nodos Percepcion. | Cubierto: NOM-028 |
| `NOM75` | El valor del atributo Nomina.Percepciones.Percepcion.ImporteGravado, la suma de los importes de los atributos ImporteGravado e ImporteExento debe ser mayor que cero. | Cubierto: NOM-030 |
| `NOM76` | El valor del atributo Nomina.Percepciones.Percepcion.TipoPercepcion, debe ser una clave del catálogo de c_TipoPercepcion publicado en el Portal del SAT en Internet. | XSD |
| `NOM77` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es distinta de "022", "023", "025", "039" y "044", debe existir el atributo TotalSueldos. | Cubierto: NOM-031 |
| `NOM78` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "022" o "023" o "025", debe existir el atributo TotalSeparacionIndemnizacion y el elemento SeparacionIndemnizacion. | Cubierto: NOM-031 |
| `NOM79` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "039" o "044", debe existir el atributo TotalJubilacionPensionRetiro y el elemento JubilacionPensionRetiro, en caso contrario no deben existir. | Cubierto: NOM-031 |
| `NOM80` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "039" debe existir TotalUnaExhibicion, no deben existir TotalParcialidad, MontoDiario. | Cubierto: NOM-032 |
| `NOM81` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "044" no debe existir TotalUnaExhibicion, deben existir TotalParcialidad, MontoDiario. | Cubierto: NOM-032 |
| `NOM82` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "045", debe existir el elemento AccionesOTitulos, en caso contrario no debe existir. | Cubierto: NOM-033 |
| `NOM83` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion no es "045", no debe existir el elemento AccionesOTitulos. | Cubierto: NOM-033 |
| `NOM84` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "019", debe existir el elemento HorasExtra, en caso contrario no debe existir. | Cubierto: NOM-034 |
| `NOM85` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion no es "019", no debe existir el elemento HorasExtra. | Cubierto: NOM-034 |
| `NOM86` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "014" el nodo Incapacidades debe existir. | Cubierto: NOM-035 |
| `NOM87` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "014" la suma de los campos ImporteMonetario debe ser igual a la suma de los valores ImporteGravado e ImporteExento de la percepción. | Cubierto: NOM-036 |
| `NOM88` | El atributo Nomina.Percepciones.Percepcion.HorasExtra.TipoHoras debe ser una clave del catálogo de c_TipoHoras publicado en el Portal del SAT en Internet. | XSD |
| `NOM89` | Si existe valor en el atributo Nomina.Percepciones.JubilacionPensionRetiro.TotalUnaExhibicion los atributos MontoDiario y TotalParcialidad no deben existir. | Cubierto: NOM-032 |
| `NOM90` | Si existe valor en el atributo Nomina.Percepciones.JubilacionPensionRetiro.TotalParcialidad el atributo MontoDiario debe existir y el atributo TotalUnaExhibicion no debe existir. | Cubierto: NOM-032 |
| `NOM91` | El valor en el atributo Nomina.Deducciones.TotalImpuestosRetenidos debe ser igual a la suma de los atributos Importe de las deducciones que tengan expresada la clave "002" en el atributo TipoDeduccion. | Cubierto: NOM-037 |
| `NOM92` | Si no existen deducciones con clave "002", el valor en el atributo Nomina.Deducciones.TotalImpuestosRetenidos no debe existir. | Cubierto: NOM-037 |
| `NOM93` | El valor de Nomina.Deducciones.Deduccion.TipoDeduccion debe ser una clave del catálogo de c_TipoDeduccion publicado en el Portal del SAT en Internet. | XSD |
| `NOM94` | Si la clave expresada en Nomina.Deducciones.Deduccion.TipoDeduccion es "006", debe existir el elemento Incapacidades. | Cubierto: NOM-035 |
| `NOM95` | Si la clave expresada en Nomina.Deducciones.Deduccion.TipoDeduccion es "006", el atributo Deduccion:Importe debe ser igual a la suma de los nodos Incapacidad:ImporteMonetario. | Cubierto: NOM-036 |
| `NOM96` | El valor del atributo Nomina.Deducciones.Deduccion.Importe debe ser mayor que cero. | Cubierto: NOM-038 |
| `NOM97` | El valor del atributo Nomina.OtrosPagos.OtroPago.TipoOtroPago debe ser una clave del catálogo de c_TipoOtroPago publicado en el Portal del SAT en Internet. | XSD |
| `NOM98` | Si el valor del atributo Nomina.OtrosPagos.OtroPago.TipoOtroPago es "004" es obligatorio el nodo CompensacionSaldosAFavor. | Cubierto: NOM-039 |
| `NOM99` | Si el valor del atributo Nomina.OtrosPagos.OtroPago.TipoOtroPago es "002" es obligatorio el nodo SubsidioAlEmpleo. | Cubierto: NOM-039 |
| `NOM100` | Si el valor del atributo TipoOtroPago es diferente a "002", este atributo Nomina.OtrosPagos.OtroPago.Importe debe ser mayor que cero. | Cubierto: NOM-040 |
| `NOM101` | El valor del atributo Nomina.OtrosPagos.OtroPago.SubsidioAlEmpleo.SubsidioCausado deberá ser menor o igual a 407.02 cuando el valor registrado en el atributo NumDiasPagados es menor o igual a 31. | Fuera de alcance: límite del subsidio para el empleo que cambia por decreto |
| `NOM102` | El valor del atributo Nomina.OtrosPagos.OtroPago.CompensacionSaldosAFavor.SaldoAFavor debe ser mayor o igual que el valor del atributo CompensacionSaldosAFavor:RemanenteSalFav. | Cubierto: NOM-041 |
| `NOM103` | El valor del atributo Nomina.OtrosPagos.OtroPago.CompensacionSaldosAFavor.Año debe ser igual al año inmediato anterior o igual al año en curso siempre que el período de pago sea diciembre. Para determinar el año en curso se deberá considerar el atributo FechaPago. | Cubierto: NOM-042 |
| `NOM104` | El valor del atributo Incapacidad.TipoIncapacidad debe ser una clave del catálogo de c_TIpoIncapacidad publicado en el Portal del SAT en Internet. | XSD |
| `NOM105` | Si el valor del atributo Nomina.Receptor.TipoRegimen es "02" debe existir el campo TipoOtroPago con la clave "002", siempre que, no se haya registrado otro elemento OtroPago con el valor "007" o "008" en el atributo TipoOtroPago. | Cubierto: NOM-043 |
| `NOM106` | Si en el atributo Nomina.Receptor.TipoRegimen existe una clave distinta a "02", el atributo TipoOtroPago no deberá contener la clave "002", "007" o "008". | Cubierto: NOM-043 |
| `NOM107` | Si el valor del atributo TipoOtroPago es "002", este atributo Nomina.OtrosPagos.OtroPago.Importe debe ser menor o igual que el valor del atributo SubsidioCausado. | Cubierto: NOM-044 |
| `NOM108` | El valor del atributo Nomina.OtrosPagos.OtroPago.SubsidioAlEmpleo.SubsidioCausado no debe ser mayor al resultado de multiplicar el factor de 13.39 por el valor registrado en el atributo NumDiasPagados, siempre que este último sea mayor que 31. | Fuera de alcance: límite del subsidio para el empleo que cambia por decreto |
| `NOM109` | Otro error no documentado. | No aplica: error no documentado |
