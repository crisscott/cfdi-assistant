# Fragmento: Mercancías de comercio exterior 2.0

Respalda: spec 018 (`CCE-022` a `CCE-033`).

## Estándar del complemento de comercio exterior 2.0

`EstandarComercioExterior_v20.pdf`, sección 4 "Validaciones adicionales a realizar por el
Proveedor" (texto extraído del PDF; los saltos de línea y algunos espacios dentro de palabras
vienen de la extracción; en las fórmulas, `10-NumDecimales` es 10 elevado a `-NumDecimales`, cuyo
exponente se pierde al extraer).

Pág. 37, atributo `TotalUSD`:

> TotalUSD
> Validar El valor de este atributo debe ser la suma de los valores del atributo ValorDolares
> de las mercancías, el resultado debe estar redondeado a dos decimales.

Págs. 41 a 45, nodo `Mercancia`:

> Elemento:cce20:ComercioExterior
> Nodo: Mercancias
> Nodo: Mercancia
> Validar Cada concepto registrado en el elemento cfdi:Comprobante:Conceptos, debe
> tener registrado el atributo
> cfdi:Comprobante:Conceptos:Concepto:NoIdentificacion y el NoIdentificacion se
> puede repetir.
> cce20.
> Por cada Mercancía registrada en el elemento
> cce20:ComercioExterior:Mercancias, debe existir al menos un Concepto
> registrado en cfdi:Comprobante:Conceptos  donde el atributo
> cce20:ComercioExterior:Mercancias:Mercancia:NoIdentificacion sea igual al
> atributo cfdi:Comprobante:Conceptos:Concepto:NoIdentificacion.
> En el elemento cce20:ComercioExterior:Mercancias, no se debe n repetir
> elementos Mercancia donde el NoIdentificacion y la FraccionArancelaria sean
> iguales.
> Para un comprobante de tipo “T” si no existe el atributo
> cce20:ComercioExterior:Mercancias:Mercancia:CantidadAduana, entonces:
> ● El atributo cfdi:Comprobante:Conceptos:Concepto:Cantidad
> debe tener como valor mínimo incluyente "0.001" y debe cumplir con el
> patrón [0-9]{1,14}(.([0-9]{1,3}))?
> ● El atributo
> cfdi:Comprobante:Conceptos:Concepto:UnidadAduana debe tener un
> valor del catálogo catComExt:c_UnidadAduana
> ● El atributo cfdi:Comprobante :Conceptos:Concepto:ValorUnitario
> debe tener como valor mínimo incluyente " 0.0000", debe cumplir con el
> patrón [0-9]{1,16}(.([0-9]{1,4}))?, no se permiten valores negativos.
> Para obtener el valor del atributo
> cfdi:Comprobante:Conceptos:Concepto:Importe de cada concepto registrado, se
> debe realizar lo siguiente:
> Calcular el límite inferior como:
> ● (Cantidad - (10-NumDecimalesCantidad)/2) * (valorUnitario - (10-
> NumDecimalesValorUnitario)/2) y este resultado truncado con la cantidad de
> decimales que soporte la moneda.
> Calcular el límite superior como:
> ●  (Cantidad + (10-NumDecimalesCantidad)/2  - 10-12) * (valorUnitario + (10-
> NumDecimalesValorUnitario)/2  - 10-12) y este resultado redondearlo hacia arriba
> con la cantidad de decimales que soporte la moneda.
> El valor de este atributo debe ser mayor o igual que el límite inferior y
> menor o igual que el límite superior.
> Elemento:ComercioExterior
> Nodo:Mercancias
> Nodo: Mercancia
> Atributos
> NoIdentificacion
> Validar Para los valores de
> cce20:ComercioExterior:Mercancias:Mercancia:NoIdentificacion donde no
> existen atributos ValorDolares con el valor cero o uno:
> ● Se debe obtener la suma de los campos
> cfdi:Comprobante:Conceptos:Concepto:Importe donde los conceptos
> tengan el mismo
> cfdi:Comprobante:Conceptos:Concepto:NoIdentificacion sea igual al de
> la mercancía,
> ● Cuando el tipo comprobante sea “I” o “E”, esta suma se debe
> convertir a la moneda en la que se expresa el comprobante y obtener
> valores mínimo y máximo realizando lo siguiente:
> o Valor mínimo: (importe - (10-NumDecimalesImporte)/2) *
> (TipoCambio - (10-NumDecimalesTipoCambio)/2) / (TipoCambioUSD +
> (10-NumDecimalesTipoCambio)/2 - 10-12) y este resultado truncado a
> centésimas.
> o Valor máximo: (importe + (10-NumDecimalesImporte)/2 - 10-12) *
> (TipoCambio + (10 -NumDecimalesTipoCambio)/2 - 10-12) /
> (TipoCambioUSD - (10-NumDecimalesTipoCambio)/2) y este resultado
> redondeado hacia arriba a centésimas.
> ● Cuando el tipo comprobante sea “I” o “E”  se debe obtener la
> suma de los campos
> cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares de todas
> las mercancías que tengan el mismo NoIdentificacion y este sea igual al
> NoIdentificacion del concepto.
> ● El importe del punto previo debe ser mayor o ig ual al importe
> mínimo y menor o igual al importe máximo obtenido en el primer punto.
> FraccionArancelaria
> Validar Si el atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana
> tiene el valor “99” o el atributo
> cfdi:Comprobante:Conceptos:Concepto:ClaveUnidad tienen el valor "E48" que
> corresponde a los servicios, entonces el atributo
> cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria no debe
> exisir, en otro caso, debe existir la FraccionArancelaria.
> Si existe la FraccionArancelaria debe tener un valor vigente del catálogo
> catComExt:c_FraccionArancelaria (la fecha del CFDI debe estar entre la fecha
> de inicio de vigencia y fin de vigencia en el catálogo) y
> ● Si existe el atributo
> cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana, ésta
> debe tener el valor especificado en el catálogo
> catComExt:c_FraccionArancelaria columna "UMT"
> ● Si no existe el atributo
> cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana, el
> atributo Unidad del concepto relacionad o (donde el NoIdentificacion es
> igual al de la Mercancia) debe tener el valor especificado en el catálogo
> catComExt:c_FraccionArancelaria columna "UMT"
> Si existe el valor "9801000100" (Importaciones o exportaciones de muestras y
> muestrarios) en alguno de los elementos Mercancia, entonces:
> ● Se debe obtener la suma de los valores del atributo
> cfdi:Comprobante:Conceptos:Concepto:Descuento donde el
> NoIdentificacion es el mismo, esta suma se debe convertir a la moneda
> en la que se expresa el comprobante.
> ● Se debe obtener la suma de los valores del atributo
> cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares donde el
> NoIdentificacion es igual y la FraccionArancelaria es "9801000100" y el
> NoIdentificacion sea igual al NoIdentificacion del concepto.
> ● La s uma del primer punto debe ser mayor o igual al importe
> obtenido en el punto previo.
> CantidadAduana
> UnidadAduana
> ValorUnitarioAduana
> Validar Si se registra alguno de estos atributos o existe más de un registro Concepto con
> el mismo NoIdentificacion o existe más de un registro mercancía con el mismo
> NoIdentificacion entonces deben existir los tres atributos en los registros
> involucrados.
> Si un elemento cce20:ComercioExterior:Mercancias:Mercancia tiene estos
> atributos, entonces todos los elementos mercancía del comprobante deben tener
> los tres atributos.
> Si existe un valor registrado en el atributo
> cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana se debe verificar
> que el valor se encuentre en el catálogo de fracciones arancelarias
> catComExt:c_FraccionArancelaria columna "UMT", y que la columna
> c_FraccionArancelaria sea igual a la clave registrada en el atributo
> cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria.
> Si el valor del atributo
> cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana es distinto de
> "99" que corresponde a los servicios, entonces el
> cce20:ComercioExterior:Mercancias:Mercancia:ValorUnitarioAduana debe ser
> mayor que cero.
> Si el valor del atributo
> cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana es igual a "99"
> que corresponde a los servicios, entonces el atributo
> cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria no debe
> existir.
> ValorDolares
> Validar Si existe el atributo
> cce20:ComercioExterior:Mercancias:Mercancia:CantidadAduana, para obtener
> el valor del atributo cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares
> de cada mercancía registrada, se debe realizar lo siguiente:
> ● Calcular el límite inferior como:
> o (CantidadAduana - (10-NumDecimalesCantidad)/2) *
> (ValorUnitarioAduana - (10-NumDecimalesValorUnitario)/2) y este
> resultado truncado a centésimas.
> ● Calcular el límite superior como:
> o (CantidadAduana + (10-NumDecimalesCantidad)/2  - 10-
> 12) * (valorUnitarioAduana + (10 -NumDecimalesValorUnitario)/2  - 10-12) y
> este resultado redondearlo hacia arriba a centésimas.
> o Cuando el atributo ValorDolares sea “0” o “1” no
> se deben aplicar las validaciones de los limites
> superiores o inferiores del atributo
> NumIdentificación
> o El valor de este at ributo debe ser mayor o igual
> que el límite inferior y menor o igual que el límite superior, o
> o Uno, cuando la normatividad lo permita.
> ● En otro caso, este atributo debe ser igual a:
> o El producto del valor del atributo
> cfdi:Comprobante:Conceptos:Concepto:Importe por el valor del
> atributo cfdi:Comprobante:TipoCambio y dividido entre valor del
> atributo cce20:ComercioExterior:TipoDeCambioUSD,
> registrando la cantidad con centésimas (usar la regla del atributo
> NoIdentificacion para obtener los valores mínimo y máximo, el
> valor debe estar en este rango), donde el atributo
> cfdi:Comprobante:Conceptos:Concepto:NoIdentificacion es
> igual al atributo
> cce20:ComercioExterior:Mercancias:Mercancia:NoIdentificacion
> y el NoIdentificación no se repite en conceptos ni en mercancías,
> o
> o Cero, cuando el atributo
> cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana
> o el atributo
> cfdi:Comprobante:Conceptos:Concepto:ClaveUnidad tienen el
> valor "99" y “E48” re spectivamente, que corresponde a los
> servicios y el servicio no forma parte del valor en aduana, o
> o Uno, cuando la normatividad lo permita.

## Matriz de errores

`Matriz_de_Errores_CCE_v2.0.xls`, hoja "Validaciones Com Ext V2.0" (columnas "CASO DE
VALIDACIÓN" y "ERROR"):

| Código | Caso de validación | Error |
|---|---|---|
| `CCE122` | El atributo cce20:ComercioExterior:TotalUSD debe ser igual a la suma de los valores del atributo ValorDolares de las mercancías, el resultado debe estar redondeado a dos decimales. | El atributo cce20:ComercioExterior:TotalUSD no coincide con la suma de ValorDolares de las mercancías. |
| `CCE151` | Por cada concepto registrado en el nodo cfdi:Comprobante:Conceptos debe tener registrado el atributo cfdi:Comprobante:Conceptos:Concepto:NoIdentificacion y el NoIdentificacion se puede repetir. | Alguno de los conceptos registrados en el nodo cfdi:Comprobante:Conceptos no contiene el atributo cfdi:Comprobante:Conceptos:Concepto:NoIdentificacion. |
| `CCE152` | El nodo cfdi:Comprobante:Conceptos debe tener al menos un concepto registrado por cada mercancía registrada en el nodo cce20:ComercioExterior:Mercancias donde el atributo cce20:ComercioExterior:Mercancias:Mercancia:NoIdentificacion sea igual al atributo cfdi:Comprobante:Conceptos:Concepto:NoIdentificacion. | El valor registrado en el atributo cce20:ComercioExterior:Mercancias:Mercancia:NoIdentificacion no corresponde con alguno de los atributos cfdi:Comprobante:Conceptos:Concepto:NoIdentificacion. |
| `CCE153` | En el elemento cce20:ComercioExterior:Mercancias no se deben repetir elementos Mercancia donde el NoIdentificacion y la FraccionArancelaria sean iguales. | Los valores registrados en los atributos "NoIdentificacion" y "FraccionArancelaria" se repiten en un elemento "Mercancia". |
| `CCE154` | Cuando el tipo del comprobante sea "T" y no exista el atributo cce20:ComercioExterior:Mercancias:Mercancia:CantidadAduana, el atributo cfdi:Comprobante:Conceptos:Concepto:Cantidad debe tener como valor mínimo incluyente "0.001" y debe cumplir con el patrón [0-9]{1,14}(.([0-9]{1,3}))? | El tipo de comprobante es "T", no existe el atributo Mercancia:CantidadAduana y el atributo cfdi:Comprobante:Conceptos:Concepto:Cantidad no cumple con alguno de los valores permitidos cuando no existe el atributo cce20:ComercioExterior:Mercancias:Mercancia:CantidadAduana. |
| `CCE155` | Cuando el tipo del comprobante sea "T" y no exista el atributo cce20:ComercioExterior:Mercancias:Mercancia:CantidadAduana, el atributo cfdi:Comprobante:Conceptos:Concepto:Unidad debe tener un valor del catálogo catComExt:c_UnidadAduana. | El tipo de comprobante es "T", no existe el atributo Mercancia:CantidadAduana y el atributo cfdi:Comprobante:Conceptos:Concepto:Unidad no cumple con alguno de los valores del catálogo catComExt:c_UnidadAduana cuando no existe el atributo cce20:ComercioExterior:Mercancias:Mercancia:CantidadAduana. |
| `CCE156` | Cuando el tipo del comprobante sea "T" y no exista el atributo cce20:ComercioExterior:Mercancias:Mercancia:CantidadAduana, el atributo cfdi:Comprobante:Conceptos:Concepto:ValorUnitario debe tener como valor mínimo incluyente "0.0000", debe cumplir con el patrón [0-9]{1,16}(.([0-9]{1,4}))? y debe estar registrado con la cantidad de decimales que soporte la moneda en la que se expresan las cantidades del comprobante. | El tipo de comprobante es "T", no existe el atributo Mercancia:CantidadAduana y el atributo cfdi:Comprobante:Conceptos:Concepto:ValorUnitario no cumple con alguno de los valores permitidos cuando no se registra el atributo cce20:ComercioExterior:Mercancias:Mercancia:CantidadAduana. |
| `CCE157` | Para los atributos cce20:ComercioExterior:Mercancias:Mercancia:NoIdentificacion que tengan atributos cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares con valor distinto de "0" o "1", se debe obtener la suma de los campos cfdi:Comprobante:Conceptos:Concepto:Importe donde los conceptos tengan el mismo cfdi:Comprobante:Conceptos:Concepto:NoIdentificacion y sea igual al de la mercancía; además si el tipo de comprobante es "I" o "E", el valor de la suma obtenida se debe convertir a la moneda en la que se expresa el comprobante y debe estar entre el valor mínimo y máximo calculados. | La suma de los campos cfdi:Comprobante:Conceptos:Concepto:Importe no corresponde, se encuentra fuera de los valores mínimo y máximo calculados, o los valores registrados en cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares son "0" o "1", o los a tributos NoIdentificacion de Concepto y Mercancia son distintos; o el tipo de comprobante es distinto de "I" o "E". |
| `CCE158` | Para los atributos cce20:ComercioExterior:Mercancias:Mercancia:NoIdentificacion que tengan atributos cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares con valor distinto de "0" o "1", si el tipo de comprobante es "I" o "E", se debe obtener la suma de los campos cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares de todas las mercancías que tenga el mismo NoIdentificacion y este sea igual al NoIdentificacion del concepto; dicho valor debe ser mayor o igual al importe mínimo y menor o igual al importe máximo de la suma de los importes a nivel Concepto cuando el atributo NoIdentificacion de Concepto sea igual al de Mercancia. | La suma de los campos cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares no corresponde con la suma de los importes a nivel Concepto cuando el atributo NoIdentificacion de Concepto sea igual al de Mercancia, se encuentra fuera de los valores mínimo y máximo calculados, o los valores registrados en cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares son "0" o "1", o los a tributos NoIdentificacion de Concepto y Mercancia son distintos; o el tipo de comprobante es distinto de "I" o "E". |
| `CCE159` | El atributo cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria no debe ser registrado cuando el atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana tiene el valor "99" o el atributo cfdi:Comprobante:Conceptos:Concepto:ClaveUnidad tiene el valor "E48". | El atributo cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria contiene un valor cuando el atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana tiene el valor "99" o el atributo cfdi:Comprobante:Conceptos:Concepto:ClaveUnidad tiene el valor "E48". |
| `CCE160` | El atributo cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria debe ser registrado cuando el atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana contiene una clave distinta de "99" o el atributo cfdi:Comprobante:Conceptos:Concepto:ClaveUnidad tiene un valor distinto de "E48". | El atributo cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria no existe y el atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana tiene una clave distinta de "99"; o el atributo cfdi:Comprobante:Conceptos:Concepto:ClaveUnidad tiene una clave distinta de "E48". |
| `CCE161` | El atributo cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria debe tener un valor vigente del catálogo catComExt:c_FraccionArancelaria, es decir, la fecha del CFDI debe estar entre la fecha de inicio y fin de vigencia en el catálogo; y si existe el atributo UnidadAduana, este debe tener el valor especificado en el catálogo catComExt:c_FraccionArancelaria de la columna "UMT". | El valor registrado en el atributo cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria no se encuentra vigente conforme al catálogo catComExt:c_FraccionArancelaria y el valor del atributo UnidadAduana es diferente al especificado en la columna "UMT" del catálogo catComExt:c_FraccionArancelaria. |
| `CCE162` | Cuando el atributo FraccionArancelaria contiene un valor vigente del catálogo catComExt:c_FraccionArancelaria y no existe el atributo UnidadAduana, el atributo Unidad del concepto relacionado (donde el NoIdentificacion es igual al de la Mercancia), debe tener el valor especificado en la columna "UMT” del catálogo catComExt:c_FraccionArancelaria. | El atributo Unidad del concepto no corresponde con el atributo cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria de acuerdo a la columna "UMT" del catálogo catComExt:c_FraccionArancelaria, o el atributo Unidad tiene un valor no válido o está vacío. |
| `CCE163` | Si existe el valor "9801000100" (Importaciones o exportaciones de muestras y muestrarios) en el atributo FraccionArancelaria en alguno de los elementos Mercancia, la suma de los valores del atributo cfdi:Comprobante:Conceptos:Concepto:Descuento que tengan el mismo valor en el atributo NoIdentificacion, debe convertirse a la moneda en la que se expresa el comprobante. | El valor registrado en el atributo FraccionArancelaria es "9801000100" y los valores del atributo cfdi:Comprobante:Conceptos:Concepto:Descuento que se suman, no contienen el mismo valor en el atributo NoIdentificacion; o dicha suma no coincide con la conversión a la moneda que se expresa en el comprobante. |
| `CCE164` | Si existe el valor "9801000100" (Importaciones o exportaciones de muestras y muestrarios) en el atributo FraccionArancelaria en alguno de los elementos Mercancia, la suma de los valores del atributo cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares que tengan el mismo valor en el atributo NoIdentificacion y el NoIdentificacion del concepto debe ser menor o igual a la suma de los valores del atributo cfdi:Comprobante:Conceptos:Concepto:Descuento. | La suma del atributo cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares es mayor a la suma de los valores del atributo cfdi:Comprobante:Conceptos:Concepto:Descuento. |
| `CCE165` | Si se registra alguno de los atributos CantidadAduana, UnidadAduana y ValorUnitarioAduana o existe más de un registro Concepto con el mismo NoIdentificacion se deben registrar estos tres atributos en los registros. | No se registró todos o alguno de los atributos CantidadAduana, UnidadAduana o ValorUnitarioAduana, o el atributo NoIdentificacion registrado en los conceptos son diferentes . |
| `CCE166` | Si un elemento cce20:ComercioExterior:Mercancias:Mercancia tiene alguno de los atributos CantidadAduana, UnidadAduana y ValorUnitarioAduana, entonces todos los elementos Mercancia del comprobante deben tener los tres atributos. | No se registraron todos o alguno de los atributos CantidadAduana, UnidadAduana o ValorUnitarioAduana. |
| `CCE167` | Si existe un valor registrado en el atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana se debe verificar que el valor se encuentre en el catálogo de fracciones arancelarias catComExt:c_FraccionArancelaria columna "UMT", y que la columna c_FraccionArancelaria sea igual a la clave registrada en el atributo cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria. | El valor registrado en el atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana no se encuentra en el catálogo de fracciones arancelarias catComExt:c_FraccionArancelaria columna "UMT", o el valor de la columna c_FraccionArancelaria es distinta a la clave registrada en el atributo cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria. |
| `CCE168` | Si el valor del atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana es distinto de "99" que corresponde a los servicios, entonces el cce20:ComercioExterior:Mercancias:Mercancia:ValorUnitarioAduana debe ser mayor que cero. | El valor del atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana es igual a "99" o el atributo cce20:ComercioExterior:Mercancias:Mercancia:ValorUnitarioAduana es igual a cero. |
| `CCE169` | El atributo cce20:ComercioExterior:Mercancias:ValorDolares de cada mercancía registrada debe ser mayor o igual que el límite inferior y menor o igual que el límite superior o uno, cuando la normatividad lo permita, siempre que exista el atributo cce20:ComercioExterior:Mercancias:Mercancia:CantidadAduana. | El atributo cce20:ComercioExterior:Mercancias:ValorDolares de cada mercancía registrada debe ser mayor o igual que el límite inferior y menor o igual que el límite superior o uno, cuando la normatividad lo permita y exista el atributo cce20:ComercioExterior:Mercancias:Mercancia:CantidadAduana. |
| `CCE170` | Si el valor del atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana es igual a "99" que corresponde a los servicios, entonces el atributo cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria no debe existir. | El valor del atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana es distinto a "99" o existe el atributo cce20:ComercioExterior:Mercancias:Mercancia:FraccionArancelaria. |
| `CCE171` | Si existe el atributo cce20:ComercioExterior:Mercancias:Mercancia:CantidadAduana, el valor del atributo cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares de cada mercancía registrada, debe ser mayor o igual que el límite inferior y menor o igual que el límite superior; o Uno, cuando la normatividad lo permita. En caso de que el atributo ValorDolares tenga el valor “0” o “1” no se deben aplicar las validaciones de los limites superiores o inferiores del atributo NumIdentificacion. | El valor del atributo cce20:ComercioExterior:Mercancias:Mercancia:ValorDolares de cada mercancía registrada, se encuentra fuera de los límites inferior y superior, si el atributo ValorDolares contiene un valor diferente de “0” o “1”. |
| `CCE172` | El valor del atributo ValorDolares puede ser igual al producto del valor del atributo cfdi:Comprobante:Conceptos:Concepto:Importe por el valor del atributo cfdi:Comprobante:TipoCambio y dividido entre valor del atributo cce20:ComercioExterior:TipoDeCambioUSD, registrando la cantidad con centésimas (usar la regla del atributo NoIdentificacion para obtener los valores mínimo y máximo, el valor debe estar en este rango), donde el atributo cfdi:Comprobante:Conceptos:Concepto:NoIdentificacion es igual al atributo cce20:ComercioExterior:Mercancias:Mercancia:NoIdentificacion y el NoIdentificacion no se repite en conceptos ni en mercancías; o Cero, cuando el atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana o el atributo cfdi:Comprobante:Conceptos:Concepto:ClaveUnidad tienen el valor "99" y "E48" respectivamente, que corresponde a los servicios y el servicio no forma parte del valor en aduana; o uno, cuando la normatividad lo permita. | El valor del atributo ValorDolares es diferente al producto del valor del atributo cfdi:Comprobante:Conceptos:Concepto:Importe por el valor del atributo cfdi:Comprobante:TipoCambio y dividido entre el valor del atributo cce20:ComercioExterior:TipoDeCambioUSD; o es diferente de Cero, cuando el atributo cce20:ComercioExterior:Mercancias:Mercancia:UnidadAduana o el atributo cfdi:Comprobante:Conceptos:Concepto:ClaveUnidad tienen el valor "99" y "E48" respectivamente, que corresponde a los servicios y el servicio no forma parte del valor en aduana. |

## Catálogos

`catComExt.xsd` (incluido en `cfdi-core/src/main/resources/dev/crisscott/cfdi/sat/`), tipo
`c_UnidadAduana`: claves `01` a `22` y `99` (servicios). El SAT no publica en su portal el
catálogo `c_FraccionArancelaria` con las columnas "UMT" y de vigencia; el XSD solo trae las
claves.

## Notas para implementar

- `CCE151` a `CCE153` relacionan conceptos y mercancías por `NoIdentificacion`; una mercancía
  sin `FraccionArancelaria` cuenta como fracción vacía para `CCE153`.
- `CCE154` y `CCE156` se reportan juntos como `CCE-025`; `CCE155` como `CCE-026` (la Matriz
  habla del atributo `Unidad` del concepto; el estándar, de `UnidadAduana`).
- `CCE157`, `CCE158` y `CCE172` se reportan como `CCE-028`, por `NoIdentificacion`, solo en
  ingresos y egresos y si ninguna de sus mercancías tiene `ValorDolares` 0 o 1. El estándar usa
  los decimales de `TipoCambio` en ambos tipos de cambio; se toma el menor número de decimales
  de los dos, así el rango nunca es más estrecho que en cualquiera de las lecturas. Sin
  `TipoCambio` (moneda MXN) se toma 1 exacto; con moneda XXX no se revisa.
- `CCE159`, `CCE160` y `CCE170` se reportan como `CCE-029`: un servicio es una mercancía con
  `UnidadAduana` 99 o con algún concepto relacionado con `ClaveUnidad` E48.
- `CCE163` y `CCE164` se reportan como `CCE-030`: la suma de `ValorDolares` de las muestras de
  un `NoIdentificacion` no pasa de sus descuentos convertidos a dólares con el valor máximo de
  la fórmula de `NoIdentificacion`; sin descuentos, el máximo es 0.
- `CCE165` y `CCE166` se reportan como `CCE-031`; `CCE168` como `CCE-032`; `CCE169` y `CCE171`
  como `CCE-033`.
- `CCE161`, `CCE162` y `CCE167` necesitan las columnas "UMT" y de vigencia de
  `c_FraccionArancelaria`, que el SAT no publica: quedan fuera de alcance.
