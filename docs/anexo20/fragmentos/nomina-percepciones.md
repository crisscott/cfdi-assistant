# Fragmento: Percepciones, deducciones, otros pagos e incapacidades de nómina 1.2

Respalda: spec 015 (`NOM-028` a `NOM-044`).

## Estándar del complemento de nómina 1.2 (revisión C)

`Estandar_nomina12_29122021.pdf`, sección 4 "Validaciones adicionales a realizar por el Proveedor",
págs. 53 a 56:

> Elemento: Nomina
> Elemento: Percepciones
> Atributos
> Validar La suma de los valores de los atributos TotalSueldos más
> TotalSeparacionIndemnizacion más TotalJubilacionPensionRetiro debe ser igual
> a la suma de los valores de los atributos TotalGravado más TotalExento.
> TotalSueldos
> Validar El valor de este atributo debe ser igual a la suma de los atributos ImporteGravado
> e ImporteExento donde la clave expresada en el atributo TipoPercepcion sea
> distinta de “022”, “023”, “025”, “039” y “044”.
> TotalSeparacionIndemnizacion
> Validar El valor de este atributo debe ser igual a la suma de los atributos ImporteGravado
> e ImporteExento donde la clave expresada en el atributo TipoPercepcion sea
> igual a “022”, “023” o “025”.
> TotalJubilacionPensionRetiro
> Validar El valor de este atributo debe ser igual a la suma de los atributos ImporteGravado
> e importeExento donde la clave expresada en el atributo TipoPercepcion sea
> igual a “039” o “044”.
> TotalGravado
> Validar El valor de este atributo debe ser igual a la suma de los atributos ImporteGravado
> de los nodos Percepcion.
> TotalExento
> Validar El valor de este atributo debe ser igual a la suma de los atributos ImporteExento
> de los nodos Percepcion.
> Elemento: Nomina
> Elemento: Percepciones
> Elemento: Percepcion
> Atributos:
> ImporteGravado
> Validar La suma de los importes de los atributos ImporteGravado e ImporteExento debe
> ser mayor que cero.
> TipoPercepcion
> Validar El valor de este atributo debe ser una clave del catálogo de c_TipoPercepcion
> publicado en el Portal del SAT en Internet.
> Si la clave expresada en el atributo TipoPercepcion es distinta de “022”, “023”,
> “025”, “039” y “044”, debe existir el atributo TotalSueldos, en caso contrario no
> debe existir.
> Si la clave expresada en el atributo TipoPercepcion es “022” o “023” o “025”,
> debe existir el atributo TotalSeparacionIndemnizacion y el elemento
> SeparacionIndemnizacion, en caso contrario no deben existir.
> Si la clave expresada en el atributo TipoPercepcion es “039” o “044”, debe existir
> el atributo TotalJubilacionPensionRetiro y el elemento JubilacionPensionRetiro,
> en caso contrario no deben existir.
> Si la clave expresada en el atributo TipoPercepcion es “039” debe existir
> TotalUnaExhibicion, no deben existir TotalParcialidad, MontoDiario.
> Si la clave expresada en el atributo TipoPercepcion es “044” no debe existir
> TotalUnaExhibicion, deben existir TotalParcialidad, MontoDiario.
> Si la clave expresada en el atributo TipoPercepcion es “045”, debe existir el
> elemento AccionesOTitulos, en caso contrario, no debe existir.
> Si la clave expresada en el atributo TipoPercepcion es “019”, debe existir el
> elemento HorasExtra, en caso contrario, no debe existir.
> Si la clave expresada en el atributo TipoPercepcion es “014” el nodo
> Incapacidades debe existir y la suma de los campos ImporteMonetario debe ser
> igual a la suma de los valores ImporteGravado e ImporteExento de la percepción.
> Elemento: Nomina
> Elemento: Percepciones
> Elemento: Percepcion
> Elemento: HorasExtra
> Atributos:
> TipoHoras
> Validar El valor de este atributo debe ser una clave del catálogo de c_TipoHoras
> publicado en el Portal del SAT en Internet.
> Elemento: Nomina
> Elemento: Percepciones
> Elemento: JubilacionPensionRetiro
> Atributos:
> TotalUnaExhibicion
> Validar Si existe valor registrado en este atributo, los atributos MontoDiario y
> TotalParcialidad no deben existir.
> TotalParcialidad
> Validar Si existe valor registrado en este atributo, el atributo MontoDiario debe existir y
> el atributo TotalUnaExhibicion no debe existir.
> Elemento: Nomina
> Elemento: Deducciones
> Atributos:
> TotalImpuestosRetenidos
> Validar El valor de este atributo debe ser igual a la suma de los atributos Importe de las
> deducciones que tengan expresada la clave “002” en el atributo TipoDeduccion.
> Si no existen deducciones con clave “002”, este atributo no debe existir.
> Elemento: Nomina
> Elemento: Deducciones
> Elemento: Deduccion
> Atributos:
> TipoDeduccion
> Validar El valor de este atributo debe ser una clave del catálogo de c_TipoDeduccion
> publicado en el Portal del SAT en Internet.
> Cuando la clave expresada en este atributo sea “006”, debe existir el elemento
> Incapacidades y el atributo Deduccion:Importe debe ser igual a la suma de los
> nodos Incapacidad:ImporteMonetario.
> Importe
> Validar El valor de este atributo debe ser mayor que cero.
> Elemento: Nomina
> Elemento: OtrosPagos
> Elemento: OtroPago
> Atributos:
> TipoOtroPago
> Validar El valor de este atributo debe ser una clave del catálogo de c_TipoOtroPago
> publicado en el Portal del SAT en Internet.
> Si el valor de este atributo es “004” es obligatorio el nodo
> CompensacionSaldosAFavor.
> Si el valor de este atributo es “002” es obligatorio el nodo SubsidioAlEmpleo.
> Importe
> Validar Si el valor del atributo TipoOtroPago es “002”, este atributo debe ser menor o
> igual que el valor del atributo SubsidioCausado.
> Si el valor del atributo TipoOtroPago es diferente a “002”, este atributo debe ser
> mayor que cero.
> Elemento: Nomina
> Elemento: OtrosPagos
> Elemento: OtroPago
> Elemento: SubsidioAlEmpleo
> Atributos:
> SubsidioCausado
> Validar El valor registrado en este atributo deberá ser menor o igual a 407.02 cuando el
> valor registrado en el atributo NumDiasPagados es menor o igual a 31.
> El valor registrado en este atributo no debe ser mayor al resultado de multiplicar
> el factor de 13.39 por el valor registrado en el atributo NumDiasPagados, siempre
> que este último sea mayor que 31.
> Elemento: Nomina
> Elemento: OtrosPagos
> Elemento: OtroPago
> Elemento: CompensacionSaldosAFavor
> Atributos:
> SaldoAFavor
> Validar El valor de este atributo debe ser mayor o igual que el valor del atributo
> CompensacionSaldosAFavor:RemanenteSalFav.
> Año
> Validar El valor de este campo debe ser igual al año inmediato anterior o igual al año en
> curso siempre que el período de pago sea diciembre. Para determinar el año en

## Matriz de errores del complemento de nómina 1.2 (revisión C)

`29122021_Matriz_ErroresNomina_v12_RevC.xls`:

| Código | Regla de validación |
|---|---|
| `NOM69` | En el elemento Nomina.Percepciones, la suma de los valores de los atributos TotalSueldos más TotalSeparacionIndemnizacion más TotalJubilacionPensionRetiro debe ser igual a la suma de los valores de los atributos TotalGravado más TotalExento. |
| `NOM70` | El valor del atributo Nomina.Percepciones.TotalSueldos, debe ser igual a la suma de los atributos ImporteGravado e ImporteExento donde la clave expresada en el atributo TipoPercepcion sea distinta de "022", "023", "025", "039" y "044". |
| `NOM71` | El valor del atributo Nomina.Percepciones.TotalSeparacionIndemnizacion, debe ser igual a la suma de los atributos ImporteGravado e ImporteExento donde la clave expresada en el atributo TipoPercepcion sea igual a "022", "023" o "025". |
| `NOM72` | El valor del atributo Nomina.Percepciones.TotalJubilacionPensionRetiro, debe ser igual a la suma de los atributos ImporteGravado e importeExento donde la clave expresada en el atributo TipoPercepcion sea igual a "039" o "044". |
| `NOM73` | El valor del atributo Nomina.Percepciones.TotalGravado, debe ser igual a la suma de los atributos ImporteGravado de los nodos Percepcion. |
| `NOM74` | El valor del atributo Nomina.Percepciones.TotalExento, debe ser igual a la suma de los atributos ImporteExento de los nodos Percepcion. |
| `NOM75` | El valor del atributo Nomina.Percepciones.Percepcion.ImporteGravado, la suma de los importes de los atributos ImporteGravado e ImporteExento debe ser mayor que cero. |
| `NOM77` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es distinta de "022", "023", "025", "039" y "044", debe existir el atributo TotalSueldos. |
| `NOM78` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "022" o "023" o "025", debe existir el atributo TotalSeparacionIndemnizacion y el elemento SeparacionIndemnizacion. |
| `NOM79` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "039" o "044", debe existir el atributo TotalJubilacionPensionRetiro y el elemento JubilacionPensionRetiro, en caso contrario no deben existir. |
| `NOM80` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "039" debe existir TotalUnaExhibicion, no deben existir TotalParcialidad, MontoDiario. |
| `NOM81` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "044" no debe existir TotalUnaExhibicion, deben existir TotalParcialidad, MontoDiario. |
| `NOM82` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "045", debe existir el elemento AccionesOTitulos, en caso contrario no debe existir. |
| `NOM83` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion no es "045", no debe existir el elemento AccionesOTitulos. |
| `NOM84` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "019", debe existir el elemento HorasExtra, en caso contrario no debe existir. |
| `NOM85` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion no es "019", no debe existir el elemento HorasExtra. |
| `NOM86` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "014" el nodo Incapacidades debe existir. |
| `NOM87` | Si la clave expresada en el atributo Nomina.Percepciones.Percepcion.TipoPercepcion es "014" la suma de los campos ImporteMonetario debe ser igual a la suma de los valores ImporteGravado e ImporteExento de la percepción. |
| `NOM89` | Si existe valor en el atributo Nomina.Percepciones.JubilacionPensionRetiro.TotalUnaExhibicion los atributos MontoDiario y TotalParcialidad no deben existir. |
| `NOM90` | Si existe valor en el atributo Nomina.Percepciones.JubilacionPensionRetiro.TotalParcialidad el atributo MontoDiario debe existir y el atributo TotalUnaExhibicion no debe existir. |
| `NOM91` | El valor en el atributo Nomina.Deducciones.TotalImpuestosRetenidos debe ser igual a la suma de los atributos Importe de las deducciones que tengan expresada la clave "002" en el atributo TipoDeduccion. |
| `NOM92` | Si no existen deducciones con clave "002", el valor en el atributo Nomina.Deducciones.TotalImpuestosRetenidos no debe existir. |
| `NOM94` | Si la clave expresada en Nomina.Deducciones.Deduccion.TipoDeduccion es "006", debe existir el elemento Incapacidades. |
| `NOM95` | Si la clave expresada en Nomina.Deducciones.Deduccion.TipoDeduccion es "006", el atributo Deduccion:Importe debe ser igual a la suma de los nodos Incapacidad:ImporteMonetario. |
| `NOM96` | El valor del atributo Nomina.Deducciones.Deduccion.Importe debe ser mayor que cero. |
| `NOM98` | Si el valor del atributo Nomina.OtrosPagos.OtroPago.TipoOtroPago es "004" es obligatorio el nodo CompensacionSaldosAFavor. |
| `NOM99` | Si el valor del atributo Nomina.OtrosPagos.OtroPago.TipoOtroPago es "002" es obligatorio el nodo SubsidioAlEmpleo. |
| `NOM100` | Si el valor del atributo TipoOtroPago es diferente a "002", este atributo Nomina.OtrosPagos.OtroPago.Importe debe ser mayor que cero. |
| `NOM101` | El valor del atributo Nomina.OtrosPagos.OtroPago.SubsidioAlEmpleo.SubsidioCausado deberá ser menor o igual a 407.02 cuando el valor registrado en el atributo NumDiasPagados es menor o igual a 31. |
| `NOM102` | El valor del atributo Nomina.OtrosPagos.OtroPago.CompensacionSaldosAFavor.SaldoAFavor debe ser mayor o igual que el valor del atributo CompensacionSaldosAFavor:RemanenteSalFav. |
| `NOM103` | El valor del atributo Nomina.OtrosPagos.OtroPago.CompensacionSaldosAFavor.Año debe ser igual al año inmediato anterior o igual al año en curso siempre que el período de pago sea diciembre. Para determinar el año en curso se deberá considerar el atributo FechaPago. |
| `NOM105` | Si el valor del atributo Nomina.Receptor.TipoRegimen es "02" debe existir el campo TipoOtroPago con la clave "002", siempre que, no se haya registrado otro elemento OtroPago con el valor "007" o "008" en el atributo TipoOtroPago. |
| `NOM106` | Si en el atributo Nomina.Receptor.TipoRegimen existe una clave distinta a "02", el atributo TipoOtroPago no deberá contener la clave "002", "007" o "008". |
| `NOM107` | Si el valor del atributo TipoOtroPago es "002", este atributo Nomina.OtrosPagos.OtroPago.Importe debe ser menor o igual que el valor del atributo SubsidioCausado. |
| `NOM108` | El valor del atributo Nomina.OtrosPagos.OtroPago.SubsidioAlEmpleo.SubsidioCausado no debe ser mayor al resultado de multiplicar el factor de 13.39 por el valor registrado en el atributo NumDiasPagados, siempre que este último sea mayor que 31. |

## Notas para implementar

- "Sueldos" son las percepciones distintas de 022, 023, 025, 039 y 044.
- `NOM73`/`NOM74` y `NOM69` se revisan juntos: si los tres totales por tipo coinciden con sus
  percepciones, `NOM69` solo falla junto con `NOM73` o `NOM74`.
- Con varias percepciones 014 (o deducciones 006), se compara la suma de todas con la suma de
  `ImporteMonetario` de las incapacidades.
- `NOM103`: el "año en curso" es el de `FechaPago`, y se admite cuando `FechaPago` cae en
  diciembre.
- `NOM101` y `NOM108` (límites del subsidio para el empleo, 407.02 y 13.39 por día) no se
  implementan: dependen del decreto vigente del subsidio, que cambió después de la revisión C de la
  Matriz, y un límite fijo daría errores falsos.
