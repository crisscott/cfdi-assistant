package dev.crisscott.cfdi.report;

/**
 * Stable catalog of finding codes. A code is never renumbered or reused once released.
 *
 * <p>Fixed messages and references live in {@code messages_es.properties} and {@code
 * messages_en.properties}, keyed by {@link #code()}. Each later validation step adds its codes
 * here together with their messages and tests.
 */
public enum FindingCode {
  /** The input is not well-formed XML. */
  XML_001("XML-001", Severity.ERROR),
  /** The input is larger than the configured limit. */
  XML_002("XML-002", Severity.ERROR),
  /** The input declares a DTD or external entities, which are refused. */
  XML_003("XML-003", Severity.ERROR),
  /** The document does not satisfy the CFDI 4.0 schema. */
  XSD_001("XSD-001", Severity.ERROR),
  /** A complement is present but is not validated in this version. */
  XSD_002("XSD-002", Severity.WARNING),
  /** The content of a validated complement (pagos, nómina, comercio exterior) breaks its XSD. */
  XSD_003("XSD-003", Severity.ERROR),
  /** The {@code Certificado} attribute is not a readable X.509 certificate. */
  SELLO_001("SELLO-001", Severity.ERROR),
  /** {@code NoCertificado} does not match the serial number of the certificate. */
  SELLO_002("SELLO-002", Severity.ERROR),
  /** {@code Sello} does not verify against the cadena original with the certificate's key. */
  SELLO_003("SELLO-003", Severity.ERROR),
  /** {@code Fecha} falls outside the validity period of the certificate. */
  SELLO_004("SELLO-004", Severity.WARNING),
  /** {@code SubTotal} is not the rounded sum of the conceptos' {@code Importe}. */
  TOTAL_001("TOTAL-001", Severity.ERROR),
  /** A concepto's {@code Importe} is outside the range allowed for Cantidad × ValorUnitario. */
  TOTAL_002("TOTAL-002", Severity.ERROR),
  /** {@code Descuento} is not the rounded sum of the conceptos' {@code Descuento}. */
  TOTAL_003("TOTAL-003", Severity.ERROR),
  /** {@code Total} is not SubTotal − Descuento + traslados − retenciones. */
  TOTAL_004("TOTAL-004", Severity.ERROR),
  /** An amount of the comprobante has more decimals than the currency allows. */
  TOTAL_005("TOTAL-005", Severity.ERROR),
  /** The comprobante's {@code Descuento} above its {@code SubTotal}. */
  TOTAL_006("TOTAL-006", Severity.ERROR),
  /** A concepto's {@code Descuento} with more decimals than its {@code Importe}. */
  TOTAL_007("TOTAL-007", Severity.ERROR),
  /** A concepto's {@code Descuento} above its {@code Importe}. */
  TOTAL_008("TOTAL-008", Severity.ERROR),
  /** A concepto with {@code ValorUnitario} zero in a comprobante I, E or N. */
  TOTAL_009("TOTAL-009", Severity.ERROR),
  /** A {@code Parte} with {@code ValorUnitario} zero. */
  TOTAL_010("TOTAL-010", Severity.ERROR),
  /** A {@code Parte}'s Importe outside the Anexo 20 limits of Cantidad × ValorUnitario. */
  TOTAL_011("TOTAL-011", Severity.ERROR),
  /** A traslado of the comprobante does not match the sum of the conceptos' traslados. */
  IMP_001("IMP-001", Severity.ERROR),
  /** A retención of the comprobante does not match the sum of the conceptos' retenciones. */
  IMP_002("IMP-002", Severity.ERROR),
  /** {@code TotalImpuestosTrasladados} is not the sum of the comprobante's traslados. */
  IMP_003("IMP-003", Severity.ERROR),
  /** {@code TotalImpuestosRetenidos} is not the sum of the comprobante's retenciones. */
  IMP_004("IMP-004", Severity.ERROR),
  /** The {@code Importe} of a concepto's traslado is outside the Anexo 20 limits for Base × TasaOCuota. */
  IMP_005("IMP-005", Severity.ERROR),
  /** The {@code Importe} of a concepto's retención is outside the Anexo 20 limits for Base × TasaOCuota. */
  IMP_006("IMP-006", Severity.ERROR),
  /** A concepto with {@code ObjetoImp} 02 has no {@code Impuestos} node. */
  IMP_007("IMP-007", Severity.ERROR),
  /** A concepto with {@code ObjetoImp} 01, 03, 04 or 05 has an {@code Impuestos} node. */
  IMP_008("IMP-008", Severity.ERROR),
  /** A concepto's {@code Impuestos} node has neither {@code Traslados} nor {@code Retenciones}. */
  IMP_009("IMP-009", Severity.ERROR),
  /** A concepto with {@code ObjetoImp} 06 or 08 has an IVA or IEPS traslado or retención. */
  IMP_010("IMP-010", Severity.ERROR),
  /** A concepto with {@code ObjetoImp} 07 has IVA or lacks an IEPS traslado. */
  IMP_011("IMP-011", Severity.ERROR),
  /** An Exento traslado of a concepto has {@code TasaOCuota} or {@code Importe}. */
  IMP_012("IMP-012", Severity.ERROR),
  /** A Tasa or Cuota traslado of a concepto lacks {@code TasaOCuota} or {@code Importe}. */
  IMP_013("IMP-013", Severity.ERROR),
  /** A retención of a concepto has {@code TipoFactor} Exento. */
  IMP_014("IMP-014", Severity.ERROR),
  /** The {@code TasaOCuota} of a concepto's traslado is not in c_TasaOCuota. */
  IMP_015("IMP-015", Severity.ERROR),
  /** The {@code TasaOCuota} of a concepto's retención is not in c_TasaOCuota. */
  IMP_016("IMP-016", Severity.ERROR),
  /** The {@code TasaOCuota} of a comprobante's traslado is not in c_TasaOCuota. */
  IMP_017("IMP-017", Severity.ERROR),
  /** The comprobante has Retenciones but no {@code TotalImpuestosRetenidos}. */
  IMP_018("IMP-018", Severity.ERROR),
  /** The comprobante has Traslados with a rate but no {@code TotalImpuestosTrasladados}. */
  IMP_019("IMP-019", Severity.ERROR),
  /** A retención of the comprobante repeats an {@code Impuesto}. */
  IMP_020("IMP-020", Severity.ERROR),
  /** A traslado of the comprobante repeats an Impuesto, TipoFactor and TasaOCuota. */
  IMP_021("IMP-021", Severity.ERROR),
  /** {@code MetodoPago} PPD with a {@code FormaPago} other than 99. */
  CAT_001("CAT-001", Severity.ERROR),
  /** {@code UsoCFDI} does not admit the receptor's {@code RegimenFiscalReceptor}. */
  CAT_002("CAT-002", Severity.ERROR),
  /** A régimen fiscal does not apply to the type of person of the RFC (12 or 13 characters). */
  CAT_003("CAT-003", Severity.ERROR),
  /** {@code UsoCFDI} does not apply to the type of person of the receptor's RFC. */
  CAT_004("CAT-004", Severity.ERROR),
  /** A generic RFC (XAXX010101000, XEXX010101000) with values the Anexo 20 does not allow. */
  CAT_005("CAT-005", Severity.ERROR),
  /** {@code FormaPago} in a comprobante T, N or P. */
  TIPO_001("TIPO-001", Severity.ERROR),
  /** {@code MetodoPago} in a comprobante T or P. */
  TIPO_002("TIPO-002", Severity.ERROR),
  /** A comprobante T or P with a {@code SubTotal} other than zero. */
  TIPO_003("TIPO-003", Severity.ERROR),
  /** A concepto with {@code Descuento} in a comprobante T or P. */
  TIPO_004("TIPO-004", Severity.ERROR),
  /** An {@code Impuestos} node in a comprobante T or P. */
  TIPO_005("TIPO-005", Severity.ERROR),
  /** {@code TipoCambio} other than 1 with Moneda MXN. */
  MONEDA_001("MONEDA-001", Severity.ERROR),
  /** No {@code TipoCambio} with a Moneda other than MXN and XXX. */
  MONEDA_002("MONEDA-002", Severity.ERROR),
  /** {@code TipoCambio} with Moneda XXX. */
  MONEDA_003("MONEDA-003", Severity.ERROR),
  /** {@code TipoCambio} that does not follow the SAT pattern. */
  MONEDA_004("MONEDA-004", Severity.ERROR),
  /** {@code ResidenciaFiscal} with a receptor RFC other than the foreign generic one. */
  EXT_001("EXT-001", Severity.ERROR),
  /** {@code ResidenciaFiscal} MEX. */
  EXT_002("EXT-002", Severity.ERROR),
  /** A foreign receptor with NumRegIdTrib or comercio exterior but no {@code ResidenciaFiscal}. */
  EXT_003("EXT-003", Severity.ERROR),
  /** {@code NumRegIdTrib} with a receptor RFC other than the foreign generic one. */
  EXT_004("EXT-004", Severity.ERROR),
  /** A foreign receptor with comercio exterior but no {@code NumRegIdTrib}. */
  EXT_005("EXT-005", Severity.ERROR),
  /** {@code NumRegIdTrib} that does not follow the c_Pais format of its country. */
  EXT_006("EXT-006", Severity.ERROR),
  /** {@code Exportacion} 02 without the comercio exterior complement. */
  EXT_007("EXT-007", Severity.ERROR),
  /** The comercio exterior complement with {@code Exportacion} 01 or 03. */
  EXT_008("EXT-008", Severity.ERROR),
  /** NumeroPedimento whose year is after the year of Fecha. */
  ADUANA_001("ADUANA-001", Severity.ERROR),
  /** NumeroPedimento whose aduana is not in force in c_Aduana. */
  ADUANA_002("ADUANA-002", Severity.ERROR),
  /** NumeroPedimento whose patente is not in c_PatenteAduanal. */
  ADUANA_003("ADUANA-003", Severity.ERROR),
  /** NumeroPedimento with consecutive number zero. */
  ADUANA_004("ADUANA-004", Severity.ERROR),
  /** NumeroPedimento together with the comercio exterior complement. */
  ADUANA_005("ADUANA-005", Severity.ERROR),
  /** {@code RfcACuentaTerceros} equal to the RFC of the emisor or the receptor. */
  TERC_001("TERC-001", Severity.ERROR),
  /** Foreign third party (EXT990101NI1) with a régimen other than 616. */
  TERC_002("TERC-002", Severity.ERROR),
  /** A concepto whose ClaveProdServ requires an IVA traslado that it does not have. */
  PROD_001("PROD-001", Severity.ERROR),
  /** A diésel or gasoline concepto without the hidrocarburos y petrolíferos complement. */
  PROD_002("PROD-002", Severity.ERROR),
  /** A payments complement in a comprobante whose TipoDeComprobante is not P. */
  PAGO_001("PAGO-001", Severity.ERROR),
  /** A comprobante P without exactly one payments complement. */
  PAGO_002("PAGO-002", Severity.ERROR),
  /** A comprobante de pago attribute (or the receptor's UsoCFDI) without its fixed value. */
  PAGO_003("PAGO-003", Severity.ERROR),
  /** An attribute that a comprobante de pago or its concepto does not carry. */
  PAGO_004("PAGO-004", Severity.ERROR),
  /** A comprobante de pago without exactly one concepto. */
  PAGO_005("PAGO-005", Severity.ERROR),
  /** A concepto of a comprobante de pago without its fixed value. */
  PAGO_006("PAGO-006", Severity.ERROR),
  /** A child node of the concepto of a comprobante de pago other than ACuentaTerceros. */
  PAGO_007("PAGO-007", Severity.ERROR),
  /** FormaDePagoP 99 (por definir) in a payment. */
  PAGO_008("PAGO-008", Severity.ERROR),
  /** MonedaP or MonedaDR XXX. */
  PAGO_009("PAGO-009", Severity.ERROR),
  /** A payment in MXN whose TipoCambioP is missing or other than 1. */
  PAGO_010("PAGO-010", Severity.ERROR),
  /** A payment in a currency other than MXN without TipoCambioP. */
  PAGO_011("PAGO-011", Severity.ERROR),
  /** Monto, ImpSaldoAnt or ImpPagado not greater than zero. */
  PAGO_012("PAGO-012", Severity.ERROR),
  /** A payment amount with more decimals than its currency allows. */
  PAGO_013("PAGO-013", Severity.ERROR),
  /** ImpSaldoInsoluto other than ImpSaldoAnt minus ImpPagado, or negative. */
  PAGO_014("PAGO-014", Severity.ERROR),
  /** A DoctoRelacionado in another currency than the payment without EquivalenciaDR. */
  PAGO_015("PAGO-015", Severity.ERROR),
  /** A DoctoRelacionado in the payment's currency whose EquivalenciaDR is not 1. */
  PAGO_016("PAGO-016", Severity.ERROR),
  /** Same currency: the ImpPagado of the DoctoRelacionado add up to more than the Monto. */
  PAGO_017("PAGO-017", Severity.ERROR),
  /** MontoTotalPagos other than the rounded sum of Monto × TipoCambioP. */
  PAGO_018("PAGO-018", Severity.ERROR),
  /** Account data or TipoCadPago that the FormaDePagoP does not allow. */
  PAGO_019("PAGO-019", Severity.ERROR),
  /** RfcEmisorCtaOrd XEXX010101000 without NomBancoOrdExt. */
  PAGO_020("PAGO-020", Severity.ERROR),
  /** CtaOrdenante or CtaBeneficiario that does not match the c_FormaPago pattern. */
  PAGO_021("PAGO-021", Severity.ERROR),
  /** TipoCadPago without CertPago, CadPago or SelloPago. */
  PAGO_022("PAGO-022", Severity.ERROR),
  /** CertPago, CadPago or SelloPago without TipoCadPago. */
  PAGO_023("PAGO-023", Severity.ERROR),
  /** ObjetoImpDR 02 without the ImpuestosDR node. */
  PAGO_024("PAGO-024", Severity.ERROR),
  /** ImpuestosDR with ObjetoImpDR 01, 03, 04 or 05. */
  PAGO_025("PAGO-025", Severity.ERROR),
  /** ImpuestosDR without any TrasladoDR or RetencionDR. */
  PAGO_026("PAGO-026", Severity.ERROR),
  /** IVA or IEPS in a DoctoRelacionado whose ObjetoImpDR (06, 07 or 08) does not allow it. */
  PAGO_027("PAGO-027", Severity.ERROR),
  /** ObjetoImpDR 07 without an IEPS (003) TrasladoDR. */
  PAGO_028("PAGO-028", Severity.ERROR),
  /** A RetencionDR with TipoFactorDR Exento. */
  PAGO_029("PAGO-029", Severity.ERROR),
  /** An exempt TrasladoDR or TrasladoP with a rate or an amount. */
  PAGO_030("PAGO-030", Severity.ERROR),
  /** A Tasa or Cuota TrasladoDR without TasaOCuotaDR or ImporteDR. */
  PAGO_031("PAGO-031", Severity.ERROR),
  /** TasaOCuotaDR or TasaOCuotaP outside c_TasaOCuota for its tax and factor. */
  PAGO_032("PAGO-032", Severity.ERROR),
  /** ImporteDR outside the limits of BaseDR × TasaOCuotaDR. */
  PAGO_033("PAGO-033", Severity.ERROR),
  /** A repeated RetencionP of a tax, or TrasladoP of a tax, factor and rate. */
  PAGO_034("PAGO-034", Severity.ERROR),
  /** BaseP or ImporteP that is not the sum of the related documents' amounts. */
  PAGO_035("PAGO-035", Severity.ERROR),
  /** Taxes in ImpuestosP without any of the totals of their group in Totales. */
  PAGO_036("PAGO-036", Severity.ERROR),
  /** A total in Totales that is not the rounded sum of the ImpuestosP amounts × TipoCambioP. */
  PAGO_037("PAGO-037", Severity.ERROR),
  /** A total in Totales without any ImpuestosP of its kind. */
  PAGO_038("PAGO-038", Severity.ERROR),
  /** The payroll complement in a comprobante other than N. */
  NOM_001("NOM-001", Severity.ERROR),
  /** A comprobante N without the payroll complement. */
  NOM_002("NOM-002", Severity.ERROR),
  /** Moneda, Exportacion, RegimenFiscalReceptor or UsoCFDI other than the payroll value. */
  NOM_003("NOM-003", Severity.ERROR),
  /** InformacionGlobal, FacAtrAdquirente, NoIdentificacion or Unidad in a comprobante N. */
  NOM_004("NOM-004", Severity.ERROR),
  /** A receptor of a comprobante N whose RFC is not a natural person's. */
  NOM_005("NOM-005", Severity.ERROR),
  /** A comprobante N with other than one concepto. */
  NOM_006("NOM-006", Severity.ERROR),
  /** A concepto attribute of a comprobante N other than its fixed value. */
  NOM_007("NOM-007", Severity.ERROR),
  /** A child node in the concepto of a comprobante N. */
  NOM_008("NOM-008", Severity.ERROR),
  /** ValorUnitario or Importe of the concepto other than TotalPercepciones plus TotalOtrosPagos. */
  NOM_009("NOM-009", Severity.ERROR),
  /** Descuento of the concepto other than TotalDeducciones. */
  NOM_010("NOM-010", Severity.ERROR),
  /** Curp in nomina12:Emisor against the length of the emisor's RFC. */
  NOM_011("NOM-011", Severity.ERROR),
  /** A Nomina without TotalPercepciones and without TotalOtrosPagos. */
  NOM_012("NOM-012", Severity.ERROR),
  /** PeriodicidadPago against TipoNomina (99 only for an extraordinary payroll). */
  NOM_013("NOM-013", Severity.ERROR),
  /** FechaInicialPago after FechaFinalPago. */
  NOM_014("NOM-014", Severity.ERROR),
  /** TotalPercepciones or TotalDeducciones without its node. */
  NOM_015("NOM-015", Severity.ERROR),
  /** A Nomina total other than the sum of its node. */
  NOM_016("NOM-016", Severity.ERROR),
  /** RegistroPatronal against TipoContrato. */
  NOM_017("NOM-017", Severity.ERROR),
  /** A Receptor attribute required by the Emisor's RegistroPatronal is missing. */
  NOM_018("NOM-018", Severity.ERROR),
  /** MontoRecursoPropio against OrigenRecurso IM. */
  NOM_019("NOM-019", Severity.ERROR),
  /** MontoRecursoPropio not less than TotalPercepciones plus TotalOtrosPagos. */
  NOM_020("NOM-020", Severity.ERROR),
  /** FechaInicioRelLaboral after FechaFinalPago. */
  NOM_021("NOM-021", Severity.ERROR),
  /** Antigüedad longer than the time from FechaInicioRelLaboral to FechaFinalPago. */
  NOM_022("NOM-022", Severity.ERROR),
  /** TipoRegimen against TipoContrato. */
  NOM_023("NOM-023", Severity.ERROR),
  /** CuentaBancaria of a length other than 10, 11, 16 or 18. */
  NOM_024("NOM-024", Severity.ERROR),
  /** Banco against the kind of CuentaBancaria. */
  NOM_025("NOM-025", Severity.ERROR),
  /** ClaveEntFed that is not a Mexican state. */
  NOM_026("NOM-026", Severity.ERROR),
  /** PorcentajeTiempo of the SubContratacion nodes not adding up to 100. */
  NOM_027("NOM-027", Severity.ERROR),
  /** A Percepciones total other than the sum of its Percepcion nodes. */
  NOM_028("NOM-028", Severity.ERROR),
  /** The three type totals of Percepciones other than TotalGravado plus TotalExento. */
  NOM_029("NOM-029", Severity.ERROR),
  /** A Percepcion whose ImporteGravado plus ImporteExento is not greater than zero. */
  NOM_030("NOM-030", Severity.ERROR),
  /** A Percepciones total or node against the kinds of percepción. */
  NOM_031("NOM-031", Severity.ERROR),
  /** TotalUnaExhibicion, TotalParcialidad and MontoDiario against percepciones 039 and 044. */
  NOM_032("NOM-032", Severity.ERROR),
  /** AccionesOTitulos against percepción 045. */
  NOM_033("NOM-033", Severity.ERROR),
  /** HorasExtra against percepción 019. */
  NOM_034("NOM-034", Severity.ERROR),
  /** Percepción 014 or deducción 006 without the Incapacidades node. */
  NOM_035("NOM-035", Severity.ERROR),
  /** ImporteMonetario of the incapacidades other than percepción 014 or deducción 006. */
  NOM_036("NOM-036", Severity.ERROR),
  /** TotalImpuestosRetenidos other than the sum of deducciones 002. */
  NOM_037("NOM-037", Severity.ERROR),
  /** A Deduccion Importe not greater than zero. */
  NOM_038("NOM-038", Severity.ERROR),
  /** OtroPago 002 without SubsidioAlEmpleo or 004 without CompensacionSaldosAFavor. */
  NOM_039("NOM-039", Severity.ERROR),
  /** An OtroPago other than 002 with Importe not greater than zero. */
  NOM_040("NOM-040", Severity.ERROR),
  /** SaldoAFavor less than RemanenteSalFav. */
  NOM_041("NOM-041", Severity.ERROR),
  /** The year of a CompensacionSaldosAFavor other than the previous one (or December's). */
  NOM_042("NOM-042", Severity.ERROR),
  /** OtroPago 002, 007 or 008 against TipoRegimen 02. */
  NOM_043("NOM-043", Severity.ERROR),
  /** The Importe of OtroPago 002 greater than SubsidioCausado. */
  NOM_044("NOM-044", Severity.ERROR),
  /** The comercio exterior complement in a comprobante other than I, E or T. */
  CCE_001("CCE-001", Severity.ERROR),
  /** InformacionGlobal, ACuentaTerceros or CuentaPredial with comercio exterior. */
  CCE_002("CCE-002", Severity.ERROR),
  /** A traslado with comercio exterior whose receptor RFC is not the emisor's. */
  CCE_003("CCE-003", Severity.ERROR),
  /** A concepto of a traslado with comercio exterior whose ObjetoImp is not 01. */
  CCE_004("CCE-004", Severity.ERROR),
  /** The comercio exterior complement more than once, or outside cfdi:Complemento. */
  CCE_005("CCE-005", Severity.ERROR),
  /** A complement that may not sit next to comercio exterior. */
  CCE_006("CCE-006", Severity.ERROR),
  /** MotivoTraslado outside a traslado or missing in one, or Propietario against motivo 05. */
  CCE_007("CCE-007", Severity.ERROR),
  /** MotivoTraslado 01 without the related invoice of the sale. */
  CCE_008("CCE-008", Severity.ERROR),
  /** NumCertificadoOrigen against CertificadoOrigen. */
  CCE_009("CCE-009", Severity.ERROR),
  /** NumeroExportadorConfiable with no receptor or destinatario in the European Union. */
  CCE_010("CCE-010", Severity.ERROR),
  /** Exportacion 02 without Incoterm in the comercio exterior complement. */
  CCE_011("CCE-011", Severity.ERROR),
  /** The emisor's CURP in comercio exterior against the length of its RFC. */
  CCE_012("CCE-012", Severity.ERROR),
  /** The emisor's address in comercio exterior outside Mexico. */
  CCE_013("CCE-013", Severity.ERROR),
  /** An Estado that is not a c_Estado key of the address's country. */
  CCE_014("CCE-014", Severity.ERROR),
  /** A Municipio of a Mexican address that is not a c_Municipio key of its Estado. */
  CCE_015("CCE-015", Severity.ERROR),
  /** A Localidad of a Mexican address that is not a c_Localidad key of its Estado. */
  CCE_016("CCE-016", Severity.ERROR),
  /** The receptor's NumRegIdTrib in comercio exterior against the generic foreign RFC. */
  CCE_017("CCE-017", Severity.ERROR),
  /** A NumRegIdTrib of a receptor or destinatario whose address is in Mexico. */
  CCE_018("CCE-018", Severity.ERROR),
  /** A NumRegIdTrib in comercio exterior that does not follow the c_Pais format of its country. */
  CCE_019("CCE-019", Severity.ERROR),
  /** A foreign CodigoPostal that does not follow the c_Pais format of its country. */
  CCE_020("CCE-020", Severity.ERROR),
  /** More than one Destinatario in a traslado with comercio exterior. */
  CCE_021("CCE-021", Severity.ERROR),
  /** A concepto without NoIdentificacion in a comprobante with comercio exterior. */
  CCE_022("CCE-022", Severity.ERROR),
  /** A mercancía whose NoIdentificacion matches no concepto. */
  CCE_023("CCE-023", Severity.ERROR),
  /** Two mercancías with the same NoIdentificacion and FraccionArancelaria. */
  CCE_024("CCE-024", Severity.ERROR),
  /** A traslado concepto without CantidadAduana with a Cantidad or ValorUnitario out of format. */
  CCE_025("CCE-025", Severity.ERROR),
  /** A traslado concepto without CantidadAduana whose Unidad is not in c_UnidadAduana. */
  CCE_026("CCE-026", Severity.ERROR),
  /** A TotalUSD other than the sum of the mercancías' ValorDolares. */
  CCE_027("CCE-027", Severity.ERROR),
  /** ValorDolares of a NoIdentificacion outside its conceptos' Importe in dollars. */
  CCE_028("CCE-028", Severity.ERROR),
  /** FraccionArancelaria in a service mercancía, or missing in any other. */
  CCE_029("CCE-029", Severity.ERROR),
  /** Samples (9801000100) whose ValorDolares exceeds the conceptos' Descuento in dollars. */
  CCE_030("CCE-030", Severity.ERROR),
  /** A mercancía missing one of CantidadAduana, UnidadAduana and ValorUnitarioAduana. */
  CCE_031("CCE-031", Severity.ERROR),
  /** A ValorUnitarioAduana of zero with a UnidadAduana other than 99. */
  CCE_032("CCE-032", Severity.ERROR),
  /** A ValorDolares outside CantidadAduana times ValorUnitarioAduana. */
  CCE_033("CCE-033", Severity.ERROR),
  /** A Colonia in Mexico that is not a c_Colonia key of the CodigoPostal (comercio exterior). */
  CCE_034("CCE-034", Severity.ERROR),
  /** A CodigoPostal in Mexico that does not match its c_CodigoPostal row (comercio exterior). */
  CCE_035("CCE-035", Severity.ERROR),
  /** The Carta Porte complement in a comprobante other than I or T. */
  CCP_001("CCP-001", Severity.ERROR),
  /** A Carta Porte complement outside cfdi:Complemento, or more than one. */
  CCP_002("CCP-002", Severity.ERROR),
  /** A complement that may not sit next to Carta Porte. */
  CCP_003("CCP-003", Severity.ERROR),
  /** With Carta Porte, a traslado not in XXX or an ingreso in XXX. */
  CCP_004("CCP-004", Severity.ERROR),
  /** With Carta Porte, a concepto ObjetoImp outside 01 to 05. */
  CCP_005("CCP-005", Severity.ERROR),
  /** A traslado with Carta Porte to a receptor other than the emisor. */
  CCP_006("CCP-006", Severity.ERROR),
  /** An ingreso with Carta Porte without a freight transport service key. */
  CCP_007("CCP-007", Severity.ERROR),
  /** An intermodal service key with fewer than two means of transport. */
  CCP_008("CCP-008", Severity.ERROR),
  /** A traslado with Carta Porte whose UsoCFDI is not S01. */
  CCP_009("CCP-009", Severity.ERROR),
  /** RegimenesAduaneros without international transport. */
  CCP_010("CCP-010", Severity.ERROR),
  /** A RegimenAduanero missing, or not for the direction of EntradaSalidaMerc. */
  CCP_011("CCP-011", Severity.ERROR),
  /** EntradaSalidaMerc, PaisOrigenDestino or ViaEntradaSalida against TranspInternac. */
  CCP_012("CCP-012", Severity.ERROR),
  /** TotalDistRec missing with autotransporte or ferroviario, or present without them. */
  CCP_013("CCP-013", Severity.ERROR),
  /** TotalDistRec other than the sum of the destinations' DistanciaRecorrida. */
  CCP_014("CCP-014", Severity.ERROR),
  /** UbicacionPoloOrigen or UbicacionPoloDestino against RegistroISTMO. */
  CCP_015("CCP-015", Severity.ERROR),
  /** Fewer Origen or Destino ubicaciones than the means of transport needs. */
  CCP_016("CCP-016", Severity.ERROR),
  /** An ubicacion without IDUbicacion when a mercancia has CantidadTransporta. */
  CCP_017("CCP-017", Severity.ERROR),
  /** NumRegIdTrib against the generic foreign RFC of the ubicacion. */
  CCP_018("CCP-018", Severity.ERROR),
  /** ResidenciaFiscal against NumRegIdTrib, or MEX. */
  CCP_019("CCP-019", Severity.ERROR),
  /** NumEstacion with road transport only, or of another means of transport. */
  CCP_020("CCP-020", Severity.ERROR),
  /** NombreEstacion without NumEstacion, or not its c_Estaciones description. */
  CCP_021("CCP-021", Severity.ERROR),
  /** NavegacionTrafico against TransporteMaritimo. */
  CCP_022("CCP-022", Severity.ERROR),
  /** TipoEstacion against the means of transport and foreign stations. */
  CCP_023("CCP-023", Severity.ERROR),
  /** DistanciaRecorrida outside the Destino ubicaciones of road or rail transport. */
  CCP_024("CCP-024", Severity.ERROR),
  /** An ubicacion without Domicilio, or with one at an intermediate railway station. */
  CCP_025("CCP-025", Severity.ERROR),
  /** A Carta Porte address Estado in Mexico, the USA or Canada outside c_Estado of the country. */
  CCP_026("CCP-026", Severity.ERROR),
  /** A Carta Porte address Municipio in Mexico outside c_Municipio of the Estado. */
  CCP_027("CCP-027", Severity.ERROR),
  /** A Carta Porte address Localidad in Mexico outside c_Localidad of the Estado. */
  CCP_028("CCP-028", Severity.ERROR),
  /** A Mercancias node without a transport node. */
  CCP_029("CCP-029", Severity.ERROR),
  /** PesoBrutoTotal other than the sum of the weights of the mercancias. */
  CCP_030("CCP-030", Severity.ERROR),
  /** PesoNetoTotal missing or other than the sum of the net weights. */
  CCP_031("CCP-031", Severity.ERROR),
  /** LogisticaInversaRecoleccionDevolucion without road transport. */
  CCP_032("CCP-032", Severity.ERROR),
  /** NumTotalMercancias other than the number of Mercancia nodes. */
  CCP_033("CCP-033", Severity.ERROR),
  /** MaterialPeligroso against the Material peligroso column of c_ClaveProdServCP. */
  CCP_034("CCP-034", Severity.ERROR),
  /** CveMaterialPeligroso against MaterialPeligroso Sí. */
  CCP_035("CCP-035", Severity.ERROR),
  /** Embalaje against CveMaterialPeligroso. */
  CCP_036("CCP-036", Severity.ERROR),
  /** A COFEPRIS attribute missing for the sector, or present without it. */
  CCP_037("CCP-037", Severity.ERROR),
  /** An import attribute against TranspInternac, EntradaSalidaMerc and SectorCOFEPRIS. */
  CCP_038("CCP-038", Severity.ERROR),
  /** ValorMercancia missing with air transport, or Moneda missing with ValorMercancia. */
  CCP_039("CCP-039", Severity.ERROR),
  /** TipoMateria against TranspInternac, or DescripcionMateria against TipoMateria 05. */
  CCP_040("CCP-040", Severity.ERROR),
  /** DocumentacionAduanera missing for goods coming in, or present in a national transport. */
  CCP_041("CCP-041", Severity.ERROR),
  /** A pedimento (TipoDocumento 01) for goods leaving the country. */
  CCP_042("CCP-042", Severity.ERROR),
  /** NumPedimento against an incoming pedimento (TipoDocumento 01). */
  CCP_043("CCP-043", Severity.ERROR),
  /** IdentDocAduanero against a TipoDocumento other than 01. */
  CCP_044("CCP-044", Severity.ERROR),
  /** RFCImpo against NumPedimento. */
  CCP_045("CCP-045", Severity.ERROR),
  /** A traslado of packaging or pallets without GuiasIdentificacion. */
  CCP_046("CCP-046", Severity.ERROR),
  /** IDOrigen or IDDestino that is not the IDUbicacion of an origin or destination. */
  CCP_047("CCP-047", Severity.ERROR),
  /** CvesTransporte against more than one means of transport. */
  CCP_048("CCP-048", Severity.ERROR),
  /** DetalleMercancia against maritime transport. */
  CCP_049("CCP-049", Severity.ERROR),
  /** Environmental insurance against hazardous goods. */
  CCP_050("CCP-050", Severity.ERROR),
  /** Remolques against the Remolque column of c_ConfigAutotransporte. */
  CCP_051("CCP-051", Severity.ERROR),
  /** PermisoTempNavegacion against a foreign flag. */
  CCP_052("CCP-052", Severity.ERROR),
  /** A container attribute or RemolquesCCP against a ferry (CM011). */
  CCP_053("CCP-053", Severity.ERROR),
  /** The foreign tax id or residence of the shipper of air transport. */
  CCP_054("CCP-054", Severity.ERROR),
  /** ToneladasNetasCarro other than the net weight of its containers in tonnes. */
  CCP_055("CCP-055", Severity.ERROR),
  /** Carro:Contenedor against the Contenedor column of c_TipoDeServicio. */
  CCP_056("CCP-056", Severity.ERROR),
  /** Road transport without an operator (TipoFigura 01) in FiguraTransporte. */
  CCP_057("CCP-057", Severity.ERROR),
  /** NumLicencia against the operator figura (TipoFigura 01). */
  CCP_058("CCP-058", Severity.ERROR),
  /** The foreign tax id or residence of a figura. */
  CCP_059("CCP-059", Severity.ERROR),
  /** PartesTransporte against the owner or lessor figura (TipoFigura 02 or 03). */
  CCP_060("CCP-060", Severity.ERROR),
  /** A Colonia in Mexico that is not a c_Colonia key of the CodigoPostal (Carta Porte). */
  CCP_061("CCP-061", Severity.ERROR),
  /** A CodigoPostal in Mexico that does not match its c_CodigoPostal row (Carta Porte). */
  CCP_062("CCP-062", Severity.ERROR),
  /** An ingreso to "PUBLICO EN GENERAL" (XAXX010101000) without the InformacionGlobal node. */
  GLOBAL_001("GLOBAL-001", Severity.ERROR),
  /** {@code Meses} does not match {@code Periodicidad}: 13–18 for bimonthly (05), else 01–12. */
  GLOBAL_002("GLOBAL-002", Severity.ERROR),
  /** {@code Año} is after the year of {@code Fecha} or more than five years before it. */
  GLOBAL_003("GLOBAL-003", Severity.ERROR),
  /** Bimonthly {@code Periodicidad} (05) with an emisor {@code RegimenFiscal} other than 621. */
  GLOBAL_004("GLOBAL-004", Severity.ERROR),
  /** A receptor named "PUBLICO EN GENERAL" with an RFC other than XAXX010101000. */
  GLOBAL_005("GLOBAL-005", Severity.ERROR);

  private final String code;
  private final Severity severity;

  FindingCode(String code, Severity severity) {
    this.code = code;
    this.severity = severity;
  }

  /** The public code, for example {@code XSD-001}. */
  public String code() {
    return code;
  }

  /** The severity every finding with this code has. */
  public Severity severity() {
    return severity;
  }

  /** The code written as in the report ({@code "TOTAL-004"}, any case), if it exists. */
  public static java.util.Optional<FindingCode> fromCode(String code) {
    if (code == null) {
      return java.util.Optional.empty();
    }
    String wanted = code.strip();
    for (FindingCode candidate : values()) {
      if (candidate.code.equalsIgnoreCase(wanted)) {
        return java.util.Optional.of(candidate);
      }
    }
    return java.util.Optional.empty();
  }
}
