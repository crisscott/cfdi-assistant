# Recursos del SAT incluidos

Copias locales de documentos públicos del SAT para CFDI 4.0. Se cargan desde el classpath con `SatResources`, que mapea cada URL `http(s)://www.sat.gob.mx/sitio_internet/cfd/...` a su copia; así la validación nunca sale a la red.

- **Origen:** `http://www.sat.gob.mx/` + la ruta de cada archivo.
- **Descargados:** 2026-12-05, sin modificaciones.
- **Ubicación en el repo:** `cfdi-core/src/main/resources/dev/crisscott/cfdi/sat/`, con la misma estructura que las URLs del SAT.
- Son el XSD del CFDI 4.0 con sus dos imports y el XSLT de la cadena original con todos sus `xsl:include` (utilerías y complementos).
- Desde v0.5 incluyen también el XSD del complemento de pagos 2.0 (`Pagos20.xsd`) y su catálogo (`catPagos.xsd`), descargados el 2026-12-14 sin modificaciones.
- Desde v0.6 incluyen también el XSD del complemento de nómina 1.2 (`nomina12.xsd`) y su catálogo (`catNomina.xsd`), descargados el 2026-12-14 sin modificaciones.
- Desde v0.7 incluyen también el XSD del complemento de comercio exterior 2.0 (`ComercioExterior20.xsd`) y su catálogo (`catComExt.xsd`), descargados el 2026-12-15 sin modificaciones. El XSLT `ComercioExterior20.xslt` ya incluido es idéntico al publicado ese día.
- Desde v0.8 incluyen también el XSD del complemento Carta Porte 3.1 (`CartaPorte31.xsd`) y su catálogo (`catCartaPorte.xsd`), descargados el 2026-12-18 sin modificaciones. El XSLT `CartaPorte31.xslt` ya incluido es idéntico al publicado ese día.

## Cómo actualizarlos

1. Descarga de nuevo cada URL de la tabla (y cualquier `xsl:include` o `xs:import` nuevo) a la misma ruta.
2. Corre `./mvnw verify`: `SatResourcesTest` falla si alguna referencia no tiene copia local.
3. Actualiza la fecha y los SHA-256 de esta tabla en el mismo PR.

## Archivos

| Ruta | SHA-256 |
|---|---|
| `sitio_internet/cfd/2/cadenaoriginal_2_0/utilerias.xslt` | `1f7e9c9c04b2239cdf0928e6471d4f48165535c4d4d3ea445ec310b65cdf6c2c` |
| `sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt` | `b0559b380e73b850ca8a3da53b077a6051a09d87068d8d98e82dfd4acfba7565` |
| `sitio_internet/cfd/4/cfdv40.xsd` | `2489b5b535f5cbc6a6c2db6132620de1833f85372512d01deea62880e700e276` |
| `sitio_internet/cfd/CartaPorte/CartaPorte20.xslt` | `0f8fa95e65eaf1fbfaba34ee7c0b78396dd04c920b1b54facddd178fad55add5` |
| `sitio_internet/cfd/CartaPorte/CartaPorte30.xslt` | `3da384b7797ab037c0fc37d79716e0f4eb7704c6a585353aa2d73c6f76892e35` |
| `sitio_internet/cfd/CartaPorte/CartaPorte31.xsd` | `31d40c4d96aea02b038b9a91db3b3a032310a037922ca663645177a6ab76a168` |
| `sitio_internet/cfd/CartaPorte/CartaPorte31.xslt` | `6ef3db6a004a7b27014bf8f03b9762f337479f0694525b193eaa9e3ff058fa0f` |
| `sitio_internet/cfd/ComercioExterior11/ComercioExterior11.xslt` | `c96afd3f14e8c1802a653ffe71d7147f2f74eb4f5daf9e0b21afca0b2c80c7f7` |
| `sitio_internet/cfd/ComercioExterior20/ComercioExterior20.xsd` | `08c569b109dfd7ac95fea9b6d6861b2493f617280149d4eaa5b1adbd325e009b` |
| `sitio_internet/cfd/ComercioExterior20/ComercioExterior20.xslt` | `b7540d6878c8d1e14b3d7f8a8bf3889dc03b0dfb6dfbfc6d6b30e27a094b8446` |
| `sitio_internet/cfd/EstadoDeCuentaCombustible/ecc12.xslt` | `ad76f5a5c726df61fe82c1db5e3a189b1026fa0cd87518ea225498e24f4014fb` |
| `sitio_internet/cfd/GastosHidrocarburos10/GastosHidrocarburos10.xslt` | `dc295079d9884a2afec09d63819eb874b4bede35ca8d4fe713625d0973e78a6b` |
| `sitio_internet/cfd/HidrocarburosPetro/hidrocarburospetroliferos.xslt` | `b212b9df8119de4278a24d5258b27ac295746b7476cc6aef969a3ad1d6c55a4b` |
| `sitio_internet/cfd/IngresosHidrocarburos10/IngresosHidrocarburos.xslt` | `8dc9fb24cb47162da3d6fb831a1aa57a12571986eb123adfad2471370d56c10f` |
| `sitio_internet/cfd/Pagos/Pagos20.xsd` | `f37dd303a490ecd1b53eff3b6498aa1be9c084afaf903908ca30e8d55c23d14a` |
| `sitio_internet/cfd/Pagos/Pagos20.xslt` | `9277a0a5049fbd56e3123e6489ffb16f6ccfbca30943aa7dbd0f969f3b70bd0f` |
| `sitio_internet/cfd/TuristaPasajeroExtranjero/TuristaPasajeroExtranjero.xslt` | `5a65dd5bd8d340fdc547b92ff2797199a97674bf2c78feacb69186c91338a68b` |
| `sitio_internet/cfd/aerolineas/aerolineas.xslt` | `b197afab9535802b04d5e614a2320c10b8b67180e97f120b51d7bb60e61e028d` |
| `sitio_internet/cfd/arteantiguedades/obrasarteantiguedades.xslt` | `0823ab4e0ad86ffc6b674680981f4471a60c8ab72431b8dedacd08b1e61ba8e8` |
| `sitio_internet/cfd/catalogos/CartaPorte/catCartaPorte.xsd` | `42b39de41b1e1041b945ad79921723d1552c85117f5eda3ffdb639ba64683a05` |
| `sitio_internet/cfd/catalogos/ComExt/catComExt.xsd` | `6c2d60cb8f92810db0fc82b83571d714244bc701b510d9fac4021c2b99dfcfbb` |
| `sitio_internet/cfd/catalogos/Nomina/catNomina.xsd` | `aeabf62f9901d75d5dccf0fbed13dd9dca6295e5b0ef40c9d89edcae3c641bc9` |
| `sitio_internet/cfd/catalogos/Pagos/catPagos.xsd` | `72dbaa6e3d6518ac26b1d6a03f44bf4280a4bf1e0361c926bdc714cd3db1dbd6` |
| `sitio_internet/cfd/catalogos/catCFDI.xsd` | `6c58936cb77576f839a4d7915953ceaf252b9eb9319f9458fe5bb67ae2bb0bb1` |
| `sitio_internet/cfd/certificadodestruccion/certificadodedestruccion.xslt` | `e4b09099c1453b47bb286a69b05e60d5a5bccaaac466a4a2aebf788601f69349` |
| `sitio_internet/cfd/cfdiregistrofiscal/cfdiregistrofiscal.xslt` | `6f47783bfeafa3920cbb452a3adee0239efd2250c13b9d91d242930416d1dee2` |
| `sitio_internet/cfd/consumodecombustibles/consumodeCombustibles11.xslt` | `f43a77f25aba6ea7ce48769a5c700d2edce78e75914fbe866eafdb816ac2a9c1` |
| `sitio_internet/cfd/detallista/detallista.xslt` | `e09906ef78afc077aa3318ca87bf2469e8570f97299d2f0237a2bc81da1e5e12` |
| `sitio_internet/cfd/divisas/divisas.xslt` | `64e24ea80b61f6a48ab242875e66877a49449286140187a668aa88241464640e` |
| `sitio_internet/cfd/donat/donat11.xslt` | `608a65b07c5841857562026c244c81f9cf3ddd32ff1d28bebab347bb4230fee3` |
| `sitio_internet/cfd/iedu/iedu.xslt` | `ef5e7e6cc0666cfc67d0c41ad865c2a044947289013ca2add0f89dea7fde667f` |
| `sitio_internet/cfd/implocal/implocal.xslt` | `f99e91c983b7a43b72dc41129afca7342a30e6e45de71b34f7d4e5b6154439d4` |
| `sitio_internet/cfd/ine/ine11.xslt` | `4098bf77bfee89e870604b7bc96ba4bdb19df78341f5e0cbffdd094eb916bcad` |
| `sitio_internet/cfd/leyendasFiscales/leyendasFisc.xslt` | `1588e059a3fdfc29bcca4de27f99dcf52abbaa7d815f428f2353a3105f52328c` |
| `sitio_internet/cfd/nomina/nomina12.xsd` | `ac5db22ceee35c2224aad8745a3ab968c9c3d04d36adb50d056c83c4c1a29083` |
| `sitio_internet/cfd/nomina/nomina12.xslt` | `4130bdb7f62d0987caa5af754ca0704c9e2693e3b454adfff02ba6146d673a08` |
| `sitio_internet/cfd/notariospublicos/notariospublicos.xslt` | `7d2609b4b2977ace634d022e83f49bb20534bf137d7bdba014a40ee4b85e1d21` |
| `sitio_internet/cfd/pagoenespecie/pagoenespecie.xslt` | `685854e25f091ebcb95a4865a7df80630949b2f400e47676ff8dfa2f3019a404` |
| `sitio_internet/cfd/pfic/pfic.xslt` | `5f18f835cf6007e92b156ad4cc65ab9167becdcfb1742f6cd655fd2f173e8b1b` |
| `sitio_internet/cfd/renovacionysustitucionvehiculos/renovacionysustitucionvehiculos.xslt` | `1cda351ecbe8c4ddb4c6bb6508e7ea9c36b11627317870f04939765274979aba` |
| `sitio_internet/cfd/servicioparcialconstruccion/servicioparcialconstruccion.xslt` | `692f0470dd0fd57e4c6ea87012296b78d67c31b00c3120eaba446d29219b29e4` |
| `sitio_internet/cfd/tipoDatos/tdCFDI/tdCFDI.xsd` | `b3b81fe4017b95d5477f23a32f47e8b0571683cfddfff1330508c75e02b504cd` |
| `sitio_internet/cfd/valesdedespensa/valesdedespensa.xslt` | `dff69b6c188c1332b6908936767050121571952a09b99f881c39e41773392b92` |
| `sitio_internet/cfd/vehiculousado/vehiculousado.xslt` | `683b2a66cfd07d67f3c19c48499692e648079d663475f2f04f14d37131a29235` |
| `sitio_internet/cfd/ventavehiculos/ventavehiculos11.xslt` | `77a103915ea66d6ade5a23e5db7e3c66467abf744acef5f9ac8cafdc16362c7d` |
