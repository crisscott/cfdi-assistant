# Fragmento: Mercancías del complemento Carta Porte 3.1

Respalda: spec 021 (`CCP-029` a `CCP-049`).

## Estándar del complemento Carta Porte 3.1

`Carta_Porte_31.pdf`, sección 8 "Validaciones adicionales a realizar por el Proveedor", nodo
`Mercancias` y sus hijos, págs. 123 a 127 (texto extraído del PDF; los saltos de línea y algunos
espacios dentro de palabras vienen de la extracción):

> Elemento: CartaPorte31:CartaPorte:Mercancias
> Atributos
> Validar Se debe validar que al menos se registre un nodo “Mercancias:Mercancia” y
> alguno de los siguientes nodos:
> • "Mercancias:Autotransporte",
> • “Mercancias:TransporteMaritimo",
> • "Mercancias:TransporteAereo",
> • "Mercancias:TransporteFerroviario".
> CartaPorte31:CartaPorte:Mercancias:PesoBrutoTotal
> Validar El valor registrado en este atributo debe ser igual a la suma de los atributos
> “Mercancias:Mercancia:PesoEnKg” siempre que exista alguno de los
> siguientes nodos:
> • "Mercancias:Autotransporte",
> • "Mercancias:TransporteAereo",
> • "Mercancias:TransporteFerroviario".
> Para el caso del nodo “Mercancias:TransporteMaritimo”, el valor de este
> atributo   debe   ser   igual   a   la suma de   los   atributos
> “Mercancias:Mercancia:DetalleMercancia:PesoBruto”, por cada nodo
> “Mercancias:Mercancia” registrado.
> CartaPorte31:CartaPorte:Mercancias:PesoNetoTotal
> Validar Cuando exista el nodo “Mercancias:TransporteMaritimo”, el valor de este
> atributo debe ser igual a la suma de los valores registrados en los atributos
> “Mercancia:DetalleMercancia:PesoNeto”.
> Cuando exista el n odo “Mercancias:TransporteFerroviario”, el valor de este
> atributo debe ser igual a la suma de los valores registrados en los atributos
> “TransporteFerroviario:Carro:ToneladasNetasCarro”.
> CartaPorte31:CartaPorte:Mercancias:NumTotalMercancias
> Validar El valor de este atributo debe ser igual al número de elementos
> “Mercancias:Mercancia”, que se registren en el complemento.
> CartaPorte31:CartaPorte:Mercancias:LogisticaInversaRecoleccionDevolucion
> Validar Cuando exista el nodo "Mercancias:Autotransporte" e l campo
> Mercancias:LogisticaInversaRecoleccionDevolucion puede existir, en
> cualquier otro caso se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:MaterialPeligroso
> Validar Cuando el valor registrado en el  atributo
> “Mercancias:Mercancia:BienesTransp”  del  catálogo
> catCartaPorte:c_ClaveProdServCP,  contenga  en  la  columna  “Material
> peligroso” los valores “0,1” o “1”, este atributo debe existir, en caso contrario
> se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:CveMaterialPeligroso
> Validar Cuando el valor registrado en el atributo
> “Mercancias:Mercancia:MaterialPeligroso”  es  “Sí”,  este  atributo  debe
> contener una clave del catCartaPorte:c_MaterialPeligroso; en caso contrario
> no debe existir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:Embalaje
> Validar Este atributo debe existir siempre que el atributo
> “Mercancias:Mercancia:CveMaterialPeligroso”, contenga un valor, en caso
> contrario este atributo debe omitirse.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:SectorCOFEPRIS
> Validar Este campo debe contener un valor del catálogo
> catCartaPorte:c_SectorCOFEPRIS y
> • Cuando este atributo contenga el valor “01” del catálogo
> catCartaPorte:c_SectorCOFEPRIS con descripción “Medicamentos”,
> los atributos “DenominacionGenericaProd”,
> “DenominacionDistintivaProd”, “Fabricante”, “FechaCaducidad”,
> “LoteMedicamento”, “FormaFarmaceutica”, “CondicionesEspTransp” y
> “RegistroSanitarioFolioAutorizacion” deben existir y contener un valor.
> • Cuando este atributo contenga el valor “02” del catálogo
> catCartaPorte:c_SectorCOFEPRIS con descripción “Precursores y
> químicos de uso dual”, los atributos “NombreIngredienteActivo”,
> “NomQuimico”, “Fabricante”, “FechaCaducidad”, “LoteMedicamento”,
> “FormaFarmaceutica” y “CondicionesEspTransp” deben existir y
> contener un valor.
> • Cuando este atributo contenga el valor “03” del catálogo
> catCartaPorte:c_SectorCOFEPRIS con descripción “Psicotrópicos y
> estupefacientes”, los atributos “DenominacionGenericaProd”,
> “DenominacionDistintivaProd”, “Fabricante”, “FechaCaducidad ”,
> “LoteMedicamento”, “FormaFarmaceutica”, “CondicionesEspTransp” y
> “RegistroSanitarioFolioAutorizacion” deben existir y contener un valor.
> • Cuando este atributo contenga el valor “04” del catálogo
> catCartaPorte:c_SectorCOFEPRIS con descripción “Sustancias
> tóxicas”, los atributos “NomQuimico” y “NumCAS” deben existir y
> contener un valor.
> • Cuando este atributo contenga el valor “05” del catálogo
> catCartaPorte:c_SectorCOFEPRIS con descripción “Plaguicidas y
> fertilizantes”, los atributos “NombreIngredienteActivo ”,
> “NumRegSanPlagCOFEPRIS”, “DatosFabricante”,
> “DatosFormulador”, “DatosMaquilador” y “UsoAutorizado” deben existir
> y contener un valor.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:PermisoImportacion
> Validar Cuando en el atributo “CartaPorte:TranspInt ernac” se registre “Sí”,  el
> atributo “CartaPorte:EntradaSalidaMerc” contenga el valor “Entrada” y el
> atributo SectorCOFEPRIS contenga el valor “01”, “02” o “03” este atributo
> debe existir, en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:FolioImpoVUCEM
> Validar Cuando en el atributo “CartaPorte:TranspInternac” se registre “Sí”, el
> atributo “CartaPorte:EntradaSalidaMerc” contenga el valor “Entrada” y el
> atributo SectorCOFEPRIS contenga el valor “01”, “02”, “04” o “05” este
> atributo debe existir, en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:RazonSocialEmpImp
> Validar Cuando en el atributo “CartaPorte:TranspInternac” se registre “Sí”, el
> atributo “CartaPorte:EntradaSalidaMerc” contenga el valor “Entrada”, y el
> atributo SectorCOFEPRIS contenga el valor “04” este atributo debe
> existir,en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:ValorMercancia
> Validar Cuando exista el nodo “Mercancias:TransporteAereo” el atributo debe
> contener un valor; en caso contrario se puede omitir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:Moneda
> Validar Cuando el atributo “Mercancias:Mercancia:ValorMercancia” contenga un
> valor, este atributo debe existir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:TipoMateria
> Validar Cuando en el atributo “CartaPorte:TranspInternac” se registre “Sí”, este
> atributo debe existir y contener un valor del catálogo
> catCartaPorte:c_TipoMateria, en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:DescripcionMateria
> Validar Cuando el atributo “TipoMateria” contenga el valor “05” con descripción
> “Otra”, este atributo debe existir, en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia
> Nodo:DocumentacionAduanera
> Validar Cuando en el atributo “CartaPorte:TranspInternac” se registre el valor “Sí” y
> el atributo “EntradaSalidaMerc” contenga el valor “Entrada” este nodo debe
> existir.
> Cuando en el atributo “CartaPorte:TranspInternac” se registre el valor “Sí” y
> el atributo “EntradaSalidaMerc” contenga el valor “Salida” este nodo puede
> existir.
> En cualquier otro caso no debe existir.
> Atributos
> CartaPorte31:CartaPorte:Mercancias:Mercancia:DocumentacionAduanera:
> TipoDocumento
> Cuando el atributo “Entrad aSalidaMerc” contenga el valor “Salida”, este
> atributo debe contener una clave distinta de “01” del catálogo
> “catCartaPorte:c_DocumentoAduanero”.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:DocumentacionAduanera:
> NumPedimento
> Validar Cuando el atribut o “CartaPorte:EntradaSalidaMerc” contenga el valor
> “Entrada” y el atributo “TipoDocumento” contenga el valor “01” con
> descripción “Pedimento” del catálogo
> catCartaPorte:c_DocumentoAduanero, este atributo debe existir, en caso
> contrario se debe omitir.
> El valor registrado debe cumplir con lo siguiente:
> • El valor de las posiciones uno y dos deben ser menor o igual que
> los últimos dos dígitos del año de la fecha actual.
> • Las posiciones cinco y seis deben corresponder con una clave del
> catálogo de aduanas (catCFDI:c_Aduanas).
> • Las posiciones nueve a la doce deben corresponder con un número
> de patente del catálogo de patentes aduanales
> (catCFDI:c_PatenteAduanal).
> • El valor de los últimos seis dígitos debe estar entre el valor mínimo
> 1 y el valor máximo de números co nsecutivos de la columna
> cantidad  del  catálogo  catCFDI:c_NumPedimentoAduana  que
> correspondan a los usados por la aduana en ese año.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:DocumentacionAduanera:
> IdentDocAduanero
> Validar Cuando el atributo “Tip oDocumento” contenga un valor distinto a “01” del
> catálogo catCartaPorte:c_DocumentoAduanero, este atributo debe existir,
> en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:DocumentacionAduanera:
> RFCImpo
> Cuando el atributo “DocumentacionAduanera:NumPedimento” contenga un
> valor, este atributo debe existir y contener un RFC que se encuentre en la
> lista de RFC inscritos no cancelados del SAT (l_RFC) o un RFC genérico,
> en caso contrario se debe omitir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia
> Nodo:GuiasIdentificacion
> Validar Cuando el atributo “Comprobante:TipoDeComprobante” contenga el valor “T”,
> que corresponde a la descripción de “Traslado y a nivel “Concepto” en el
> atributo “Comprobante:ClaveProdServ”, se registren las claves “31181701” o
> “24112700” con descripción “Empaques” y “Estibas” respectivamente, este
> nodo debe existir, en caso contrario se puede omitir.
> Atributos
> CartaPorte31:CartaPorte:Mercancias:Mercancia:CantidadTransporta:IDOrigen
> Validar El valor registrado en este atributo debe ser igual a alguno de los valores
> registrados en los atributos “Ubicaciones:Ubicacion:IDUbicacion”, siempre
> que el atributo “Ubicaciones:Ubicacion:TipoUbicacion”, contenga el valor
> “Origen”.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:CantidadTransporta:IDDestino
> Validar El valor registrado en este atributo debe ser igual a alguno de los valores
> registrados en los atributos “Ubicaciones:Ubicacion:IDUbicacion”, siempre
> que el atributo “Ubicaciones:Ubicacion:TipoUbicacion”, contenga el valor
> “Destino”.
> CartaPorte31:CartaPorte:Mercancias:Mercancia:CantidadTransporta:CvesTransporte
> Validar El valor de este atributo debe contener una clave del catálogo
> catCartaPorte:c_CveTransporte, siempre que se registre más de uno de los
> siguientes nodos:
> • "Mercancias:Autotransporte",
> • “Mercancias:TransporteMaritimo",
> • "Mercancias:TransporteAereo",
> • "Mercancias:TransporteFerroviario".
> En caso contrario no debe existir.
> CartaPorte31:CartaPorte:Mercancias:Mercancia
> Nodo: DetalleMercancia
> Validar Cuando exista un nodo “Mercancias:TransporteMaritimo”; este nodo debe
> existir, en caso contrario debe omitirse.

## Matriz de errores

`Matriz_Errores_CCP_V31.xls`, hoja "Validaciones Carta Porte 3.1" (columnas "CASO DE VALIDACIÓN"
y "ERROR"):

| Código | Caso de validación | Error |
|---|---|---|
| `CP148` | Se debe validar que al menos se registre un nodo “Mercancias:Mercancia” y alguno de los siguientes nodos: • "Mercancias:Autotransporte", • “Mercancias:TransporteMaritimo", • "Mercancias:TransporteAereo", • "Mercancias:TransporteFerroviario". | No se registró el nodo "Mercancias:Mercancia" o no existe alguno de los siguientes nodos: "Mercancias:Autotransporte", "Mercancias:TransporteMaritimo", "Mercancias:TransporteAereo" o "Mercancias:TransporteFerroviario"; o dicho nodos están vacíos. |
| `CP149` | El valor registrado en este atributo debe ser igual a la suma de los atributos “Mercancias:Mercancia:PesoEnKg” siempre que existan alguno de los siguientes nodos: • "Mercancias:Autotransporte", • "Mercancias:TransporteAereo", • "Mercancias:TransporteFerroviario". | El atributo "Mercancias:PesoBrutoTotal" no existe o el valor de este atributo no corresponde a la suma de los atributos "Mercancias:Mercancia:PesoEnKg". |
| `CP150` | Para el caso del nodo “Mercancias:TransporteMaritimo”, el valor de este atributo debe ser igual a la suma de los atributos “Mercancias:Mercancia:DetalleMercancia:PesoBruto”, por cada nodo “Mercancias:Mercancia” registrado. | El atributo "Mercancias:PesoBrutoTotal" no existe o el valor de este atributo no corresponde a la suma de los atributos "DetalleMercancia:PesoBruto" por cada nodo “Mercancias:Mercancia” registrado. |
| `CP151` | Cuando exista el nodo “Mercancias:TransporteMaritimo”, el valor de este atributo debe ser igual a la suma de los valores registrados en los atributos “Mercancia:DetalleMercancia:PesoNeto”. | El atributo "Mercancias:PesoNetoTotal" no existe o el valor de este atributo no corresponde a la suma de los atributos "DetalleMercancia:PesoNeto" por cada nodo “Mercancias:Mercancia” registrado. |
| `CP152` | Cuando exista el nodo “Mercancias:TransporteFerroviario”, el valor de este atributo debe ser igual a la suma de los valores registrados en los atributos “TransporteFerroviario:Carro:ToneladasNetasCarro”. | El atributo "Mercancias:PesoNetoTotal" no existe o el valor de este atributo no corresponde a la suma de los atributos "Carro:ToneladasNetasCarro" cuando existe el nodo "Mercancias:TransporteFerroviario". |
| `CP153` | Cuando exista el nodo "Mercancias:Autotransporte" el campo Mercancias:LogisticaInversaRecoleccionDevolucion puede existir, en cualquier otro caso se debe omitir. | No existe la seccion Autotransporte, el atributo Mercancias:LogisticaInversaRecoleccionDevolucion no debe contener un valor. |
| `CP154` | El valor de este atributo debe ser igual al número de elementos “Mercancias:Mercancia”, que se registren en el complemento. | El valor registrado no coincide con el número de elementos "Mercancias:Mercancia" que se registraron en el complemento. |
| `CP155` | Cuando el valor registrado en el atributo “Mercancias:Mercancia:BienesTransp” del catálogo catCartaPorte:c_ClaveProdServCP, contenga en la columna “Material peligroso” los valores “0,1” o “1”, este atributo debe existir, en caso contrario se debe omitir. | El valor registrado en el atributo "Mercancia:MaterialPeligroso" no es válido o el valor registrado en el atributo “Mercancias:Mercancia:BienesTransp” contiene el valor "0" (cero) en la columna "Material peligroso" del catálogo catCartaPorte:c_ClaveProdServCP. |
| `CP156` | Cuando el valor registrado en el atributo “Mercancias:Mercancia:MaterialPeligroso” es “Sí”, este atributo debe contener una clave del catCartaPorte:c_MaterialPeligroso; en caso contrario no debe existir. | El valor registrado en el atributo "Mercancia:CveMaterialPeligroso" es diferente a las establecidas en el catálogo catCartaPorte:c_MaterialPeligroso o no existe dicho atributo. |
| `CP157` | Este atributo debe existir siempre que el atributo “Mercancias:Mercancia:CveMaterialPeligroso”, contenga un valor, en caso contrario este atributo debe omitirse. | El atributo "Mercancia:Embalaje" no existe o el valor registrado no coincide con una clave del catálogo catCartaPorte:c_TipoEmbalaje o no existe el atributo "Mercancias:Mercancia:CveMaterialPeligroso" para que dicho atributo sea registrado. |
| `CP158` | Este atributo puede contener un valor del catálogo catCartaPorte:c_SectorCOFEPRIS | El valor registrado en el atributo "Mercancia:SectorCOFEPRIS" no coincide con una clave del catálogo catCartaPorte:c_SectorCOFEPRIS. |
| `CP159` | Cuando el atributo "Mercancias:Mercancia:SectorCOFEPRIS" contenga el valor “01” del catálogo catCartaPorte:c_SectorCOFEPRIS con descripción “Medicamentos”, los atributos “Mercancias:Mercancia:DenominacionGenericaProd”, “Mercancias:Mercancia:DenominacionDistintivaProd”, “Mercancias:Mercancia:Fabricante”, “Mercancias:Mercancia:FechaCaducidad”, “Mercancias:Mercancia:LoteMedicamento”, “Mercancias:Mercancia:FormaFarmaceutica”, “Mercancias:Mercancia:CondicionesEspTransp” y “Mercancias:Mercancia:RegistroSanitarioFolioAutorizacion” deben existir y contener un valor, en caso contrario se deben omitir. | Los atributos “Mercancias:Mercancia:DenominacionGenericaProd”, “Mercancias:Mercancia:DenominacionDistintivaProd”, “Mercancias:Mercancia:Fabricante”, “Mercancias:Mercancia:FechaCaducidad”, “Mercancias:Mercancia:LoteMedicamento”, “Mercancias:Mercancia:FormaFarmaceutica”, “Mercancias:Mercancia:CondicionesEspTransp” y “Mercancias:Mercancia:RegistroSanitarioFolioAutorizacion” deben contener un valor cuando el atributo "Mercancias:Mercancia:SectorCOFEPRIS" contiene el valor "01"- "Medicamentos". |
| `CP160` | Cuando el atributo "Mercancias:Mercancia:SectorCOFEPRIS" contenga el valor “02” del catálogo catCartaPorte:c_SectorCOFEPRIS con descripción “Precursores y químicos de uso dual”, los atributos “Mercancias:Mercancia:NombreIngredienteActivo”, “Mercancias:Mercancia:NomQuimico”, “Mercancias:Mercancia:Fabricante”, “Mercancias:Mercancia:FechaCaducidad”, “Mercancias:Mercancia:LoteMedicamento”, “Mercancias:Mercancia:FormaFarmaceutica” y “Mercancias:Mercancia:CondicionesEspTransp” deben existir y contener un valor, en caso contrario se deben omitir. | Los atributos "Mercancias:Mercancia:NombreIngredienteActivo”, “Mercancias:Mercancia:NomQuimico”, “Mercancias:Mercancia:Fabricante”, “Mercancias:Mercancia:FechaCaducidad”, “Mercancias:Mercancia:LoteMedicamento”, “Mercancias:Mercancia:FormaFarmaceutica” y “Mercancias:Mercancia:CondicionesEspTransp”deben de contener un valor cuando el atributo "Mercancias:Mercancia:SectorCOFEPRIS" contiene el valor "02" con descripción "Precursores y químicos de uso dual. |
| `CP161` | Cuando el atributo "Mercancias:Mercancia:SectorCOFEPRIS" contenga el valor “03” del catálogo catCartaPorte:c_SectorCOFEPRIS con descripción “Psicotrópicos y estupefacientes”, los atributos “Mercancias:Mercancia:DenominacionGenericaProd”, “Mercancias:Mercancia:DenominacionDistintivaProd”, “Mercancias:Mercancia:Fabricante”, “Mercancias:Mercancia:FechaCaducidad”, “Mercancias:Mercancia:LoteMedicamento”, “Mercancias:Mercancia:FormaFarmaceutica”, “Mercancias:Mercancia:CondicionesEspTransp” y “Mercancias:Mercancia:RegistroSanitarioFolioAutorizacion” deben existir y contener un valor, en caso contrario se deben omitir. | Los atributos “Mercancias:Mercancia:DenominacionGenericaProd”, “Mercancias:Mercancia:DenominacionDistintivaProd”, “Mercancias:Mercancia:Fabricante”, “Mercancias:Mercancia:FechaCaducidad”, “Mercancias:Mercancia:LoteMedicamento”, “Mercancias:Mercancia:FormaFarmaceutica”, “Mercancias:Mercancia:CondicionesEspTransp” y “Mercancias:Mercancia:RegistroSanitarioFolioAutorizacion” deben contener un valor cuando el atributo "Mercancias:Mercancia:SectorCOFEPRIS" contenga el valor "03"- "Psicotrópicos y estupefacientes". |
| `CP162` | Cuando el atributo "Mercancias:Mercancia:SectorCOFEPRIS" contenga el valor “04” del catálogo catCartaPorte:c_SectorCOFEPRIS con descripción “Sustancias tóxicas”, los atributos “Mercancias:Mercancia:NomQuimico” y “Mercancias:Mercancia:NumCAS” deben existir y contener un valor, en caso contrario se deben omitir | Los atributos “Mercancias:Mercancia:NomQuimico” y “Mercancias:Mercancia:NumCAS” deben contener un valor cuando el atributo "Mercancias:Mercancias:SectorCOFEPRIS" contenga el valor "04"- "Sustancias tóxicas”. |
| `CP163` | Cuando el atributo "Mercancias:Mercancia:SectorCOFEPRIS" contenga el valor “05” del catálogo catCartaPorte:c_SectorCOFEPRIS con descripción “Plaguicidas y fertilizantes”, los atributos “Mercancias:Mercancia:NombreIngredienteActivo”, “Mercancias:Mercancia:NumRegSanPlagCOFEPRIS”, “Mercancias:Mercancia:DatosFabricante”, “Mercancias:Mercancia:DatosFormulador”, “Mercancias:Mercancia:DatosMaquilador” y “Mercancias:Mercancia:UsoAutorizado” deben existir y contener un valor, en caso contrario se deben omitir. | Los atributos “Mercancias:Mercancia:NombreIngredienteActivo”, “Mercancias:Mercancia:NumRegSanPlagCOFEPRIS”, “Mercancias:Mercancia:DatosFabricante”, “Mercancias:Mercancia:DatosFormulador”, “Mercancias:Mercancia:DatosMaquilador” y “Mercancias:Mercancia:UsoAutorizado” deben contener un valor cuando el atributo "Mercancias:Mercancia:SectorCOFEPRIS" contenga el valor "05" - "Plaguicidas y fertilizantes”. |
| `CP164` | Cuando en el atributo “CartaPorte:TranspInternac” se registre “Sí”, el atributo “CartaPorte:EntradaSalidaMerc” contenga el valor “Entrada” y el atributo SectorCOFEPRIS contenga el valor “01”, “02” o “03” este atributo debe existir, en caso contrario se debe omitir. | El atributo "Mercancia:PermisoImportacion" no debe existir cuando el atributo "Mercancias:Mercancia:SectorCOFEPRIS" contenga un valor diferente de “01”, “02” o “03" , el atributo “CartaPorte:TranspInternac” contenga el valor “No" o el atributo “CartaPorte:EntradaSalidaMerc” contenga el valor “Salida". |
| `CP165` | Cuando en el atributo “CartaPorte:TranspInternac” se registre “Sí”, el atributo “CartaPorte:EntradaSalidaMerc” contenga el valor “Entrada” y el atributo SectorCOFEPRIS contenga el valor “01”, “02”, “04” o “05” este atributo debe existir, en caso contrario se debe omitir. | El atributo "Mercancia:FolioImpoVUCEM" no debe existir cuando el atributo "Mercancias:Mercancia:SectorCOFEPRIS" contenga un valor diferente de “01”, “02”, “04” o “05”, el atributo “CartaPorte:TranspInternac” contenga el valor “No” y el atributo “CartaPorte:EntradaSalidaMerc” contiene el valor “Salida”. |
| `CP166` | Cuando en el atributo “CartaPorte:TranspInternac” se registre “Sí”, el atributo “CartaPorte:EntradaSalidaMerc” contenga el valor “Entrada”, y el atributo SectorCOFEPRIS contenga el valor “04” este atributo debe existir,en caso contrario se debe omitir. | El atributo "Mercancia:RazonSocialEmpImp" no debe existir cuando "Mercancias:Mercancia:SectorCOFEPRIS" contenga un valor diferente de “04”, el atributo “CartaPorte:TranspInternac” contenga el valor “No” o el atributo “CartaPorte:EntradaSalidaMerc” contiene el valor “Salida”. |
| `CP167` | Cuando exista el nodo “Mercancias:TransporteAereo” el atributo "Mercancias:Mercancia:ValorMercancia" debe contener un valor, en caso contrario se puede omitir. | El atributo "Mercancia:ValorMercancia" no existe o está vacío. |
| `CP168` | Cuando el atributo "Mercancias:Mercancia:ValorMercancia" contenga un valor, el atributo "Mercancias:Mercancia:Moneda" debe existir. | El atributo "Mercancia:Moneda" no existe o está vacío, o no existe el atributo “Mercancia:ValorMercancia". |
| `CP170` | Cuando en el atributo “CartaPorte:TranspInternac” se registre “Sí”,este atributo debe existir y contener un valor del catálogo catCartaPorte:c_TipoMateria, en caso contrario se debe omitir. | El atributo "Mercancia:TipoMateria" no contiene un valor del catálogo catCartaPorte:c_TipoMateria o está vacío y el atributo “CartaPorte:TranspInternac” contiene el valor "Sí". |
| `CP171` | Cuando el valor registrado en el atributo "Mercancias:Mercancia:TipoMateria", contenga el valor “05” con descripción “Otra”, este atributo debe existir, en caso contrario se debe omitir. | El atributo Mercancia:DescripcionMateria no debe existir cuando el valor registrado en el atributo "Mercancias:Mercancia:TipoMateria" es diferente de "05". |
| `CP172` | Cuando en el atributo “CartaPorte:TranspInternac” se registre el valor “Sí” y el atributo “EntradaSalidaMerc” contenga el valor “Entrada” este nodo debe existir. Cuando en el atributo “CartaPorte:TranspInternac” se registre el valor “Sí” y el atributo “EntradaSalidaMerc” contenga el valor “Salida” este nodo puede existir. En cualquier otro caso no debe existir. | El nodo "Mercancia:DocumentacionAduanera" no debe existir cuando se registre el valor "No" en el atributo "CartaPorte:TranspInternac". |
| `CP173` | Cuando el atributo “EntradaSalidaMerc” contenga el valor “Salida”, el atributo “TipoDocumento” debe contener una clave distinta de “01” del catálogo “catCartaPorte:c_DocumentoAduanero”. | El atributo "DocumentacionAduanera:TipoDocumento" no debe contener el valor "01" - Pedimento cuando se registre el valor "Salida" en el atributo "CartaPorte:EntradaSalidaMerc". |
| `CP174` | Cuando el atributo "CartaPorte:EntradaSalidaMerc" contenga el valor "Entrada" y el atributo "Mercancia:DocumentacionAduanera:TipoDocumento" contenga el valor "01" con descripción "Pedimento" del catálogo catCartaPorte:c_DocumentoAduanero, este atributo debe existir, en caso contrario se debe omitir. El valor registrado debe cumplir con lo siguiente: • El valor de las posiciones uno y dos deben ser menor o igual que los últimos dos dígitos del año de la fecha actual. • Las posiciones cinco y seis deben corresponder con una clave del catálogo de aduanas (catCFDI:c_Aduanas). • Las posiciones nueve a la doce deben corresponder con un número de patente del catálogo de patentes aduanales (catCFDI:c_PatenteAduanal). El valor de los últimos seis dígitos debe estar entre el valor mínimo 1 y el valor máximo de números consecutivos de la columna cantidad del catálogo catCFDI:c_NumPedimentoAduana que correspondan a los usados por la aduana en ese año. | El atributo "DocumentacionAduanera:NumPedimento" no existe, está vacío o no cuenta con la estructura definida. |
| `CP175` | Cuando el atributo “Mercancia:DocumentacionAduanera:TipoDocumento” contenga un valor distinto a “01” del catálogo catCartaPorte:c_DocumentoAduanero con descripción “Pedimento”, este atributo debe existir, en caso contrario se debe omitir. | El atributo "DocumentacionAduanera:IdentDocAduanero" no debe existir cuando el atributo "Mercancia:DocumentacionAduanera:TipoDocumento" es "01"-Pedimento |
| `CP176` | Cuando el atributo “DocumentacionAduanera:NumPedimento” contenga un valor, este atributo debe existir y contener un RFC que se encuentre en la lista de RFC inscritos no cancelados del SAT (l_RFC) o un RFC genérico, en caso contrario se debe omitir. | El valor registrado en el atributo "RFCImpo" no se encuentra en la lista de RFC inscritos no cancelados del SAT (l_RFC), está vacío o es diferente a XAXX010101000 o XEXX010101000. |
| `CP177` | Cuando el atributo “Comprobante:TipoDeComprobante” contenga el valor “T”, que corresponde a la descripción de “Traslado y a nivel “Concepto” en el atributo “Comprobante:ClaveProdServ”, se registren las claves “31181701” o “24112700” con descripción “Empaques” y “Estibas” respectivamente, este nodo debe existir, en caso contrario se puede omitir. | No existe el nodo "Mercancia:GuiasIdentificacion" o se registró este nodo cuando el tipo de comprobante es diferente de "T" o el valor registrado en el atributo "Comprobante:ClaveProdServ" es distinto de "31181701" y de "24112700". |
| `CP178` | El valor registrado en este atributo debe ser igual a alguno de los valores registrados en los atributos “Ubicaciones:Ubicacion:IDUbicacion”, siempre que el atributo “Ubicaciones:Ubicacion:TipoUbicacion”, contenga el valor “Origen”. | El atributo "CantidadTransporta:IDOrigen" no existe, está vacío o no coincide con un valor registrado en el atributo “Ubicacion:IDUbicacion”. |
| `CP179` | El valor registrado en este atributo debe ser igual a alguno de los valores registrados en los atributos “Ubicaciones:Ubicacion:IDUbicacion”, siempre que el atributo “Ubicaciones:Ubicacion:TipoUbicacion”, contenga el valor “Destino”. | El atributo "CantidadTransporta:IDDestino" no existe, está vacío o no coincide con un valor registrado en el atributo “Ubicacion:IDUbicacion”. |
| `CP180` | El valor de este atributo debe contener una clave del catálogo catCartaPorte:c_CveTransporte, siempre que se registre más de uno de los siguientes nodos: "Mercancias:Autotransporte", “Mercancias:TransporteMaritimo", "Mercancias:TransporteAereo", "Mercancias:TransporteFerroviario". En caso contrario no debe existir. | El atributo "CantidadTransporta:CvesTransporte" no existe, es diferente de alguna de las claves del catálogo catCartaPorte:c_CveTransporte, o no existe más de un nodo "Mercancias:Autotransporte", “Mercancias:TransporteMaritimo", "Mercancias:TransporteAereo", "Mercancias:TransporteFerroviario". |
| `CP181` | Cuando exista un nodo “Mercancias:TransporteMaritimo”; este nodo debe existir, en caso contrario debe omitirse. | No existe el nodo "Mercancia:DetalleMercancia", se registró sin información o no existe el nodo "Mercancias:TransporteMaritimo". |

## Catálogos

`CatalogosCartaPorte31.xls`, hoja `c_ClaveProdServCP`, columna "Material Peligroso": 0 en 46063
claves, "0,1" en 2640 y 1 en 54; ninguna clave tiene fecha de fin de vigencia. Las 2694 claves con
1 o "0,1" se copian en
`cfdi-core/src/main/resources/dev/crisscott/cfdi/rules/c_ClaveProdServCP_MaterialPeligroso.txt`.

## Notas para implementar

- `CP149` a `CP152`: con varios medios de transporte (intermodal) el total se acepta si coincide
  con cualquiera de las sumas que aplican; si falta el detalle de una mercancía, la suma no se
  calcula (lo reporta `CCP-049`). `PesoNetoTotal` es obligatorio con transporte marítimo o
  ferroviario. Con ferroviario se compara con la suma de `ToneladasNetasCarro` tal como lo dicen
  el estándar y la Matriz, sin convertir unidades.
- `CP159` a `CP163`: cada atributo de la lista se exige con los sectores que lo piden y se rechaza
  con los demás o sin sector ("en caso contrario se deben omitir").
- `CP174`: las partes del número de pedimento se revisan con `ADUANA-001` a `ADUANA-004`, como el
  `NumeroPedimento` del concepto; el año se compara con el de la `Fecha` del comprobante.
- `CP176`: solo se revisa que `RFCImpo` vaya con `NumPedimento`; la lista l_RFC queda fuera de
  alcance.
- `CP177`: basta con que una mercancía tenga `GuiasIdentificacion`.
- `CP158` (clave de `c_SectorCOFEPRIS`) lo revisa el XSD (`XSD-003`).
