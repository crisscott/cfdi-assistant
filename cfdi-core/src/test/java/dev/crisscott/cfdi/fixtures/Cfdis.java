package dev.crisscott.cfdi.fixtures;

import static dev.crisscott.cfdi.fixtures.CfdiXml.child;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Builders for fictitious CFDI 4.0 documents, unsigned. Every party is a test RFC published by the
 * SAT; every amount is invented and adds up.
 *
 * <p>Fixtures for specific findings start from one of these documents, change it, and sign it (or
 * break it after signing).
 */
public final class Cfdis {

  static final String EMISOR_RFC = "EKU9003173C9";
  static final String EMISOR_NOMBRE = "ESCUELA KEMPER URGATE";
  static final String EMISOR_CP = "42501";
  static final String RECEPTOR_RFC = "URE180429TM6";
  static final String RECEPTOR_NOMBRE = "UNIVERSIDAD ROBOTICA ESPAÑOLA";
  static final String RECEPTOR_CP = "86991";

  private Cfdis() {}

  /**
   * Ingreso paid in one payment (PUE) with two conceptos, one of them discounted, and 16 % IVA.
   *
   * <pre>
   *   Concepto 1: 1 × 1000.00 = 1000.00              IVA 160.00
   *   Concepto 2: 2 ×  250.50 =  501.00 − 50.10 desc  IVA  72.14 (base 450.90)
   *   SubTotal 1501.00 − Descuento 50.10 + IVA 232.14 = Total 1683.04
   * </pre>
   */
  public static Document ingreso() {
    Document document = CfdiXml.newDocument();
    Element comprobante =
        comprobante(
            document,
            "Serie", "F",
            "Folio", "1001",
            "Fecha", "2026-11-30T10:00:00",
            "FormaPago", "03",
            "SubTotal", "1501.00",
            "Descuento", "50.10",
            "Moneda", "MXN",
            "Total", "1683.04",
            "TipoDeComprobante", "I",
            "Exportacion", "01",
            "MetodoPago", "PUE",
            "LugarExpedicion", EMISOR_CP);
    emisor(comprobante);
    receptor(comprobante, "G03");

    Element conceptos = child(comprobante, "Conceptos");
    concepto(
        conceptos,
        new String[] {
          "ClaveProdServ", "84111506",
          "Cantidad", "1",
          "ClaveUnidad", "E48",
          "Unidad", "Servicio",
          "Descripcion", "Servicio de consultoría (dato de prueba)",
          "ValorUnitario", "1000.00",
          "Importe", "1000.00",
          "ObjetoImp", "02",
        },
        "1000.00",
        "160.00");
    concepto(
        conceptos,
        new String[] {
          "ClaveProdServ", "81111500",
          "Cantidad", "2",
          "ClaveUnidad", "E48",
          "Unidad", "Servicio",
          "Descripcion", "Horas de desarrollo de software (dato de prueba)",
          "ValorUnitario", "250.50",
          "Importe", "501.00",
          "Descuento", "50.10",
          "ObjetoImp", "02",
        },
        "450.90",
        "72.14");

    impuestos(comprobante, "1450.90", "232.14");
    return document;
  }

  /**
   * The {@link #ingreso()} with a 10 % ISR retención on the first concepto.
   *
   * <pre>
   *   Retención ISR: 1000.00 × 10 % = 100.00
   *   SubTotal 1501.00 − Descuento 50.10 + IVA 232.14 − ISR 100.00 = Total 1583.04
   * </pre>
   */
  public static Document ingresoConRetencion() {
    Document document = ingreso();
    Element comprobante = document.getDocumentElement();
    comprobante.setAttribute("Total", "1583.04");

    Element primerConcepto = element(document, "Concepto", 0);
    Element impuestosConcepto = firstChild(primerConcepto, "Impuestos");
    retencion(child(impuestosConcepto, "Retenciones"), "1000.00", "100.00", true);

    Element impuestos = firstChild(comprobante, "Impuestos");
    impuestos.setAttribute("TotalImpuestosRetenidos", "100.00");
    Element retenciones = CfdiXml.element(document, "Retenciones");
    impuestos.insertBefore(retenciones, impuestos.getFirstChild());
    retencion(retenciones, null, "100.00", false);
    return document;
  }

  /**
   * The {@link #ingreso()} issued to "público en general" (RFC XAXX010101000) with the receptor
   * values the Anexo 20 asks for, and without the {@code InformacionGlobal} node.
   */
  public static Document publicoEnGeneral() {
    Document document = ingreso();
    Element receptor = element(document, "Receptor", 0);
    receptor.setAttribute("Rfc", "XAXX010101000");
    receptor.setAttribute("Nombre", "PUBLICO EN GENERAL");
    receptor.setAttribute("DomicilioFiscalReceptor", EMISOR_CP);
    receptor.setAttribute("RegimenFiscalReceptor", "616");
    receptor.setAttribute("UsoCFDI", "S01");
    return document;
  }

  /**
   * A comprobante global: {@link #publicoEnGeneral()} with an {@code InformacionGlobal} node, which
   * the schema puts before every other child of the comprobante.
   */
  public static Document ingresoGlobal(String periodicidad, String meses, String anio) {
    Document document = publicoEnGeneral();
    Element comprobante = document.getDocumentElement();
    Element global =
        CfdiXml.element(
            document, "InformacionGlobal", "Periodicidad", periodicidad, "Meses", meses, "Año", anio);
    comprobante.insertBefore(global, firstChild(comprobante, "Emisor"));
    return document;
  }

  /** The {@code index}-th {@code cfdi:<name>} of the document. */
  static Element element(Document document, String name, int index) {
    return (Element) document.getElementsByTagNameNS(CfdiXml.CFDI_NS, name).item(index);
  }

  private static Element firstChild(Element parent, String name) {
    for (var node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
      if (node instanceof Element e && name.equals(e.getLocalName())) {
        return e;
      }
    }
    throw new IllegalStateException("No " + name + " under " + parent.getTagName());
  }

  /** ISR retención; concepto-level ones carry Base, TipoFactor and TasaOCuota. */
  private static void retencion(Element retenciones, String base, String importe, boolean concepto) {
    if (concepto) {
      child(
          retenciones,
          "Retencion",
          "Base", base,
          "Impuesto", "001",
          "TipoFactor", "Tasa",
          "TasaOCuota", "0.100000",
          "Importe", importe);
    } else {
      child(retenciones, "Retencion", "Impuesto", "001", "Importe", importe);
    }
  }

  /**
   * Egreso (nota de crédito) for a bonificación on an earlier invoice, related with TipoRelacion 01.
   *
   * <pre>
   *   Concepto: 1 × 100.00 = 100.00   IVA 16.00
   *   SubTotal 100.00 + IVA 16.00 = Total 116.00
   * </pre>
   */
  public static Document egreso() {
    Document document = CfdiXml.newDocument();
    Element comprobante =
        comprobante(
            document,
            "Serie", "NC",
            "Folio", "1",
            "Fecha", "2026-11-30T12:00:00",
            "FormaPago", "03",
            "SubTotal", "100.00",
            "Moneda", "MXN",
            "Total", "116.00",
            "TipoDeComprobante", "E",
            "Exportacion", "01",
            "MetodoPago", "PUE",
            "LugarExpedicion", EMISOR_CP);
    Element relacionados = child(comprobante, "CfdiRelacionados", "TipoRelacion", "01");
    // Fictitious folio fiscal: the related invoice was never stamped.
    child(relacionados, "CfdiRelacionado", "UUID", "5FB2822E-396D-4725-8521-CDC4BDD20CCF");
    emisor(comprobante);
    receptor(comprobante, "G02");

    Element conceptos = child(comprobante, "Conceptos");
    concepto(
        conceptos,
        new String[] {
          "ClaveProdServ", "84111506",
          "Cantidad", "1",
          "ClaveUnidad", "ACT",
          "Descripcion", "Bonificación sobre la factura F-1001 (dato de prueba)",
          "ValorUnitario", "100.00",
          "Importe", "100.00",
          "ObjetoImp", "02",
        },
        "100.00",
        "16.00");

    impuestos(comprobante, "100.00", "16.00");
    return document;
  }

  /**
   * A comprobante de traslado (T) in XXX: SubTotal and Total 0, no FormaPago, MetodoPago nor
   * Impuestos, and one concepto not subject to tax.
   */
  public static Document traslado() {
    Document document = CfdiXml.newDocument();
    Element comprobante =
        comprobante(
            document,
            "Serie", "T",
            "Folio", "1",
            "Fecha", "2026-11-30T14:00:00",
            "SubTotal", "0",
            "Moneda", "XXX",
            "Total", "0",
            "TipoDeComprobante", "T",
            "Exportacion", "01",
            "LugarExpedicion", EMISOR_CP);
    emisor(comprobante);
    receptor(comprobante, "S01");
    child(
        child(comprobante, "Conceptos"),
        "Concepto",
        "ClaveProdServ", "84111506",
        "Cantidad", "1",
        "ClaveUnidad", "ACT",
        "Descripcion", "Traslado de material didáctico (dato de prueba)",
        "ValorUnitario", "1000.00",
        "Importe", "1000.00",
        "ObjetoImp", "01");
    return document;
  }

  static final String PAGOS20_NS = "http://www.sat.gob.mx/Pagos20";
  static final String NOMINA12_NS = "http://www.sat.gob.mx/nomina12";
  /** A natural person (persona física) among the SAT's test RFCs, with a fictitious CURP. */
  static final String EMPLEADO_RFC = "XOJI740919U48";
  static final String EMPLEADO_NOMBRE = "INGRID XODAR JIMENEZ";
  static final String EMPLEADO_CURP = "XOJI740919MJCDMN09";
  static final String EMPLEADO_CP = "88730";

  /**
   * A comprobante de nómina (N) with the payroll complement 1.2: an ordinary fortnightly payroll
   * of a salaried employee (TipoRegimen 02) with a company as employer.
   *
   * <pre>
   *   Percepciones: sueldo 9500.00 (gravado) + fondo de ahorro 500.00 (exento) = 10000.00
   *   Deducciones:  seguridad social 300.00 + ISR 1200.00                     =  1500.00
   *   OtrosPagos:   subsidio para el empleo 0.00 (causado 0.00)              =     0.00
   *   SubTotal 10000.00 − Descuento 1500.00 = Total 8500.00
   * </pre>
   */
  public static Document nomina() {
    Document document = CfdiXml.newDocument();
    Element comprobante =
        comprobante(
            document,
            "Serie", "N",
            "Folio", "1",
            "Fecha", "2026-11-30T18:00:00",
            "SubTotal", "10000.00",
            "Descuento", "1500.00",
            "Moneda", "MXN",
            "Total", "8500.00",
            "TipoDeComprobante", "N",
            "Exportacion", "01",
            "MetodoPago", "PUE",
            "LugarExpedicion", EMISOR_CP);
    comprobante.setAttributeNS(
        CfdiXml.XSI_NS,
        "xsi:schemaLocation",
        CfdiXml.SCHEMA_LOCATION
            + " " + NOMINA12_NS + " http://www.sat.gob.mx/sitio_internet/cfd/nomina/nomina12.xsd");
    emisor(comprobante);
    child(
        comprobante,
        "Receptor",
        "Rfc", EMPLEADO_RFC,
        "Nombre", EMPLEADO_NOMBRE,
        "DomicilioFiscalReceptor", EMPLEADO_CP,
        "RegimenFiscalReceptor", "605",
        "UsoCFDI", "CN01");
    child(
        child(comprobante, "Conceptos"),
        "Concepto",
        "ClaveProdServ", "84111505",
        "Cantidad", "1",
        "ClaveUnidad", "ACT",
        "Descripcion", "Pago de nómina",
        "ValorUnitario", "10000.00",
        "Importe", "10000.00",
        "Descuento", "1500.00",
        "ObjetoImp", "01");
    Element nomina =
        nominaChild(
            child(comprobante, "Complemento"),
            "Nomina",
            "Version", "1.2",
            "TipoNomina", "O",
            "FechaPago", "2026-11-30",
            "FechaInicialPago", "2026-11-16",
            "FechaFinalPago", "2026-11-30",
            "NumDiasPagados", "15",
            "TotalPercepciones", "10000.00",
            "TotalDeducciones", "1500.00",
            "TotalOtrosPagos", "0.00");
    nominaChild(nomina, "Emisor", "RegistroPatronal", "B5510768108");
    nominaChild(
        nomina,
        "Receptor",
        "Curp", EMPLEADO_CURP,
        "NumSeguridadSocial", "04078873454",
        "FechaInicioRelLaboral", "2020-01-01",
        "Antigüedad", "P360W",
        "TipoContrato", "01",
        "Sindicalizado", "No",
        "TipoJornada", "01",
        "TipoRegimen", "02",
        "NumEmpleado", "120",
        "Departamento", "Docencia",
        "Puesto", "Profesor",
        "RiesgoPuesto", "1",
        "PeriodicidadPago", "04",
        "SalarioBaseCotApor", "666.67",
        "SalarioDiarioIntegrado", "700.00",
        "ClaveEntFed", "HID");
    Element percepciones =
        nominaChild(
            nomina,
            "Percepciones",
            "TotalSueldos", "10000.00",
            "TotalGravado", "9500.00",
            "TotalExento", "500.00");
    nominaChild(
        percepciones,
        "Percepcion",
        "TipoPercepcion", "001",
        "Clave", "001",
        "Concepto", "Sueldo",
        "ImporteGravado", "9500.00",
        "ImporteExento", "0.00");
    nominaChild(
        percepciones,
        "Percepcion",
        "TipoPercepcion", "005",
        "Clave", "005",
        "Concepto", "Fondo de ahorro",
        "ImporteGravado", "0.00",
        "ImporteExento", "500.00");
    Element deducciones =
        nominaChild(
            nomina,
            "Deducciones",
            "TotalOtrasDeducciones", "300.00",
            "TotalImpuestosRetenidos", "1200.00");
    nominaChild(
        deducciones,
        "Deduccion",
        "TipoDeduccion", "001",
        "Clave", "001",
        "Concepto", "Seguridad social",
        "Importe", "300.00");
    nominaChild(
        deducciones,
        "Deduccion",
        "TipoDeduccion", "002",
        "Clave", "002",
        "Concepto", "ISR",
        "Importe", "1200.00");
    Element otroPago =
        nominaChild(
            nominaChild(nomina, "OtrosPagos"),
            "OtroPago",
            "TipoOtroPago", "002",
            "Clave", "002",
            "Concepto", "Subsidio para el empleo",
            "Importe", "0.00");
    nominaChild(otroPago, "SubsidioAlEmpleo", "SubsidioCausado", "0.00");
    return document;
  }

  /** Appends a {@code nomina12:<name>} child with the given attribute pairs. */
  static Element nominaChild(Element parent, String name, String... attributes) {
    Element element = parent.getOwnerDocument().createElementNS(NOMINA12_NS, "nomina12:" + name);
    for (int i = 0; i < attributes.length; i += 2) {
      element.setAttribute(attributes[i], attributes[i + 1]);
    }
    parent.appendChild(element);
    return element;
  }

  /** The {@code index}-th {@code nomina12:<name>} of the document. */
  static Element nominaElement(Document document, String name, int index) {
    return (Element) document.getElementsByTagNameNS(NOMINA12_NS, name).item(index);
  }

  static final String CCE20_NS = "http://www.sat.gob.mx/ComercioExterior20";
  static final String CCE20_XSD =
      "http://www.sat.gob.mx/sitio_internet/cfd/ComercioExterior20/ComercioExterior20.xsd";

  /**
   * An ingreso for a definitive export (Exportacion 02) in USD with the comercio exterior 2.0
   * complement: two goods sold to a foreign receptor resident in the USA, with IVA at 0 %.
   *
   * <pre>
   *   Concepto PROD-001: 10 × 100.00 = 1000.00   (FraccionArancelaria 8471300199, 10 piezas)
   *   Concepto PROD-002:  5 ×  50.00 =  250.00   (FraccionArancelaria 8471300199,  5 piezas)
   *   SubTotal 1250.00 + IVA 0.00 = Total 1250.00 USD; TipoCambio = TipoCambioUSD = 20.00
   *   ValorDolares 1000.00 + 250.00 = TotalUSD 1250.00
   * </pre>
   */
  public static Document comercioExterior() {
    Document document = CfdiXml.newDocument();
    Element comprobante =
        comprobante(
            document,
            "Serie", "E",
            "Folio", "1",
            "Fecha", "2026-11-30T16:00:00",
            "FormaPago", "03",
            "SubTotal", "1250.00",
            "Moneda", "USD",
            "TipoCambio", "20.00",
            "Total", "1250.00",
            "TipoDeComprobante", "I",
            "Exportacion", "02",
            "MetodoPago", "PUE",
            "LugarExpedicion", EMISOR_CP);
    comprobante.setAttributeNS(
        CfdiXml.XSI_NS,
        "xsi:schemaLocation",
        CfdiXml.SCHEMA_LOCATION + " " + CCE20_NS + " " + CCE20_XSD);
    emisor(comprobante);
    child(
        comprobante,
        "Receptor",
        "Rfc", "XEXX010101000",
        "Nombre", "CLIENTE EXTRANJERO DE PRUEBA",
        "DomicilioFiscalReceptor", EMISOR_CP,
        "ResidenciaFiscal", "USA",
        "NumRegIdTrib", "123456789",
        "RegimenFiscalReceptor", "616",
        "UsoCFDI", "S01");
    Element conceptos = child(comprobante, "Conceptos");
    exportConcepto(conceptos, "PROD-001", "10", "100.00", "1000.00",
        "Computadora portátil (dato de prueba)");
    exportConcepto(conceptos, "PROD-002", "5", "50.00", "250.00",
        "Teclado inalámbrico (dato de prueba)");
    Element impuestos = child(comprobante, "Impuestos", "TotalImpuestosTrasladados", "0.00");
    traslado(child(impuestos, "Traslados"), "1250.00", "0.000000", "0.00");

    Element cce =
        cceChild(
            child(comprobante, "Complemento"),
            "ComercioExterior",
            "Version", "2.0",
            "ClaveDePedimento", "A1",
            "CertificadoOrigen", "0",
            "Incoterm", "FOB",
            "TipoCambioUSD", "20.00",
            "TotalUSD", "1250.00");
    cceChild(
        cceChild(cce, "Emisor"),
        "Domicilio",
        "Calle", "Avenida de Prueba",
        "NumeroExterior", "100",
        "Localidad", "03",
        "Municipio", "048",
        "Estado", "HID",
        "Pais", "MEX",
        "CodigoPostal", EMISOR_CP);
    cceChild(
        cceChild(cce, "Receptor", "NumRegIdTrib", "123456789"),
        "Domicilio",
        "Calle", "Test Street",
        "NumeroExterior", "200",
        "Municipio", "Austin",
        "Estado", "TX",
        "Pais", "USA",
        "CodigoPostal", "78701");
    Element mercancias = cceChild(cce, "Mercancias");
    cceChild(mercancias, "Mercancia",
        "NoIdentificacion", "PROD-001",
        "FraccionArancelaria", "8471300199",
        "CantidadAduana", "10",
        "UnidadAduana", "06",
        "ValorUnitarioAduana", "100.00",
        "ValorDolares", "1000.00");
    cceChild(mercancias, "Mercancia",
        "NoIdentificacion", "PROD-002",
        "FraccionArancelaria", "8471300199",
        "CantidadAduana", "5",
        "UnidadAduana", "06",
        "ValorUnitarioAduana", "50.00",
        "ValorDolares", "250.00");
    return document;
  }

  /** A concepto of goods (pieza) with IVA at 0 %, as in an export. */
  private static void exportConcepto(
      Element conceptos,
      String noIdentificacion,
      String cantidad,
      String valorUnitario,
      String importe,
      String descripcion) {
    Element concepto =
        child(
            conceptos,
            "Concepto",
            "ClaveProdServ", "43211503",
            "NoIdentificacion", noIdentificacion,
            "Cantidad", cantidad,
            "ClaveUnidad", "H87",
            "Unidad", "Pieza",
            "Descripcion", descripcion,
            "ValorUnitario", valorUnitario,
            "Importe", importe,
            "ObjetoImp", "02");
    traslado(child(child(concepto, "Impuestos"), "Traslados"), importe, "0.000000", "0.00");
  }

  static final String CCP31_NS = "http://www.sat.gob.mx/CartaPorte31";
  static final String CCP31_XSD =
      "http://www.sat.gob.mx/sitio_internet/cfd/CartaPorte/CartaPorte31.xsd";

  /**
   * A traslado (T) of the emisor's own goods by road (autotransporte federal) with the Carta Porte
   * 3.1 complement: from its warehouse in Pachuca to a branch in Mexico City.
   *
   * <pre>
   *   Ubicaciones: Origen OR000001 (Hidalgo) → Destino DE000001 (Ciudad de México), 95.50 km
   *   Mercancía 43211500: 10 piezas, 120.500 kg = PesoBrutoTotal 120.500 kg
   *   Autotransporte: C2 (sin remolque), operador (figura 01) con licencia
   * </pre>
   */
  public static Document cartaPorte() {
    Document document = traslado();
    Element comprobante = document.getDocumentElement();
    comprobante.setAttributeNS(
        CfdiXml.XSI_NS,
        "xsi:schemaLocation",
        CfdiXml.SCHEMA_LOCATION + " " + CCP31_NS + " " + CCP31_XSD);
    Element receptor = element(document, "Receptor", 0);
    receptor.setAttribute("Rfc", EMISOR_RFC);
    receptor.setAttribute("Nombre", EMISOR_NOMBRE);
    receptor.setAttribute("DomicilioFiscalReceptor", EMISOR_CP);
    receptor.setAttribute("RegimenFiscalReceptor", "601");
    Element concepto = element(document, "Concepto", 0);
    concepto.setAttribute("ClaveProdServ", "43211500");
    concepto.setAttribute("Cantidad", "10");
    concepto.setAttribute("ClaveUnidad", "H87");
    concepto.setAttribute("Descripcion", "Computadoras para sucursal (dato de prueba)");
    concepto.setAttribute("ValorUnitario", "100.00");
    Element cartaPorte =
        ccpChild(
            child(comprobante, "Complemento"),
            "CartaPorte",
            "Version", "3.1",
            "IdCCP", "CCC5A2B1-0C3D-4E5F-8A9B-0C1D2E3F4A5B",
            "TranspInternac", "No",
            "TotalDistRec", "95.50");
    Element ubicaciones = ccpChild(cartaPorte, "Ubicaciones");
    ccpChild(
        ccpChild(
            ubicaciones,
            "Ubicacion",
            "TipoUbicacion", "Origen",
            "IDUbicacion", "OR000001",
            "RFCRemitenteDestinatario", EMISOR_RFC,
            "FechaHoraSalidaLlegada", "2026-11-30T08:00:00"),
        "Domicilio",
        "Calle", "Avenida de Prueba",
        "Municipio", "048",
        "Estado", "HID",
        "Pais", "MEX",
        "CodigoPostal", "42000");
    ccpChild(
        ccpChild(
            ubicaciones,
            "Ubicacion",
            "TipoUbicacion", "Destino",
            "IDUbicacion", "DE000001",
            "RFCRemitenteDestinatario", EMISOR_RFC,
            "FechaHoraSalidaLlegada", "2026-11-30T11:00:00",
            "DistanciaRecorrida", "95.50"),
        "Domicilio",
        "Calle", "Calle de Prueba",
        "Municipio", "015",
        "Estado", "CMX",
        "Pais", "MEX",
        "CodigoPostal", "06000");
    Element mercancias =
        ccpChild(
            cartaPorte,
            "Mercancias",
            "PesoBrutoTotal", "120.500",
            "UnidadPeso", "KGM",
            "NumTotalMercancias", "1");
    ccpChild(
        mercancias,
        "Mercancia",
        "BienesTransp", "43211500",
        "Descripcion", "Computadoras (dato de prueba)",
        "Cantidad", "10",
        "ClaveUnidad", "H87",
        "PesoEnKg", "120.500");
    Element autotransporte =
        ccpChild(mercancias, "Autotransporte", "PermSCT", "TPAF02", "NumPermisoSCT", "SIN-PERMISO");
    ccpChild(
        autotransporte,
        "IdentificacionVehicular",
        "ConfigVehicular", "C2",
        "PesoBrutoVehicular", "7.50",
        "PlacaVM", "ABC123A",
        "AnioModeloVM", "2024");
    ccpChild(
        autotransporte,
        "Seguros",
        "AseguraRespCivil", "ASEGURADORA DE PRUEBA",
        "PolizaRespCivil", "POL-0001");
    ccpChild(
        ccpChild(cartaPorte, "FiguraTransporte"),
        "TiposFigura",
        "TipoFigura", "01",
        "RFCFigura", EMPLEADO_RFC,
        "NumLicencia", "LIC-123456",
        "NombreFigura", EMPLEADO_NOMBRE);
    return document;
  }

  /**
   * {@link #cartaPorte()} by sea (cabotaje) instead of by road: from the port of Veracruz to the
   * port of Tampico, with the weights of each mercancía in DetalleMercancia.
   *
   * <pre>
   *   Ubicaciones: Origen PM100 Puerto de Veracruz (01) → Destino PM097 Puerto Tampico (03)
   *   Mercancía 43211500: bruto 120.500, neto 100.000, tara 20.500 kg
   *   TransporteMaritimo: B01, bandera MEX, carga general suelta (CGS)
   * </pre>
   */
  public static Document cartaPorteMaritimo() {
    Document document = cartaPorte();
    ccpElement(document, "CartaPorte", 0).removeAttribute("TotalDistRec");
    String[][] puertos = {
      {"PM100", "Puerto de Veracruz", "01", "VER", "193", "91700"},
      {"PM097", "Puerto Tampico", "03", "TAM", "038", "89000"}
    };
    for (int i = 0; i < puertos.length; i++) {
      Element ubicacion = ccpElement(document, "Ubicacion", i);
      ubicacion.removeAttribute("DistanciaRecorrida");
      ubicacion.setAttribute("NumEstacion", puertos[i][0]);
      ubicacion.setAttribute("NombreEstacion", puertos[i][1]);
      ubicacion.setAttribute("TipoEstacion", puertos[i][2]);
      ubicacion.setAttribute("NavegacionTrafico", "Cabotaje");
      Element domicilio = ccpElement(document, "Domicilio", i);
      domicilio.setAttribute("Estado", puertos[i][3]);
      domicilio.setAttribute("Municipio", puertos[i][4]);
      domicilio.setAttribute("CodigoPostal", puertos[i][5]);
    }
    ccpElement(document, "Mercancias", 0).setAttribute("PesoNetoTotal", "100.000");
    ccpChild(
        ccpElement(document, "Mercancia", 0),
        "DetalleMercancia",
        "UnidadPesoMerc", "KGM",
        "PesoBruto", "120.500",
        "PesoNeto", "100.000",
        "PesoTara", "20.500");
    replace(
        document,
        "TransporteMaritimo",
        "TipoEmbarcacion", "B01",
        "Matricula", "MAT-0001234",
        "NumeroOMI", "IMO1234567",
        "NacionalidadEmbarc", "MEX",
        "UnidadesDeArqBruto", "1500.000",
        "TipoCarga", "CGS",
        "NombreAgenteNaviero", "AGENTE NAVIERO DE PRUEBA",
        "NumAutorizacionNaviero", "ANC001/2023");
    return document;
  }

  /**
   * {@link #cartaPorte()} by air instead of by road: from the Mexico City airport to the Monterrey
   * airport, with the value of the mercancía.
   *
   * <pre>
   *   Ubicaciones: EA0426 Benito Juárez (01) → EA0448 General Mariano Escobedo (03)
   *   Mercancía 43211500: valor 1000.00 MXN
   *   TransporteAereo: concesión TPTA01, transportista CA001, embarcador con RFC
   * </pre>
   */
  public static Document cartaPorteAereo() {
    Document document = cartaPorte();
    ccpElement(document, "CartaPorte", 0).removeAttribute("TotalDistRec");
    String[][] aeropuertos = {
      {"EA0426", "Benito Juárez", "01", "CMX", "017", "15620"},
      {"EA0448", "General Mariano Escobedo", "03", "NLE", "006", "66600"}
    };
    for (int i = 0; i < aeropuertos.length; i++) {
      Element ubicacion = ccpElement(document, "Ubicacion", i);
      ubicacion.removeAttribute("DistanciaRecorrida");
      ubicacion.setAttribute("NumEstacion", aeropuertos[i][0]);
      ubicacion.setAttribute("NombreEstacion", aeropuertos[i][1]);
      ubicacion.setAttribute("TipoEstacion", aeropuertos[i][2]);
      Element domicilio = ccpElement(document, "Domicilio", i);
      domicilio.setAttribute("Estado", aeropuertos[i][3]);
      domicilio.setAttribute("Municipio", aeropuertos[i][4]);
      domicilio.setAttribute("CodigoPostal", aeropuertos[i][5]);
    }
    Element mercancia = ccpElement(document, "Mercancia", 0);
    mercancia.setAttribute("ValorMercancia", "1000.00");
    mercancia.setAttribute("Moneda", "MXN");
    replace(
        document,
        "TransporteAereo",
        "PermSCT", "TPTA01",
        "NumPermisoSCT", "PERM-AEREO-01",
        "NumeroGuia", "GUIA-AEREA-001",
        "CodigoTransportista", "CA001",
        "RFCEmbarcador", EMISOR_RFC);
    return document;
  }

  /**
   * {@link #cartaPorte()} by rail instead of by road: one car from Pachuca to Mexico City with
   * four intermediate stations, as the rail instructions show.
   *
   * <pre>
   *   Ubicaciones: Origen (01) → 4 intermedias (02, sin domicilio) → destino final (03)
   *   Distancias: 4 × 20.00 + 15.50 = TotalDistRec 95.50 km
   *   TransporteFerroviario: carros ferroviarios (TS01), un carro de 0.100 t = PesoNetoTotal
   * </pre>
   */
  public static Document cartaPorteFerroviario() {
    Document document = cartaPorte();
    Element origen = ccpElement(document, "Ubicacion", 0);
    origen.setAttribute("TipoEstacion", "01");
    Element destino = ccpElement(document, "Ubicacion", 1);
    destino.setAttribute("TipoEstacion", "03");
    destino.setAttribute("IDUbicacion", "DE000005");
    destino.setAttribute("DistanciaRecorrida", "15.50");
    for (int i = 1; i <= 4; i++) {
      Element intermedia =
          ccpChild(
              (Element) destino.getParentNode(),
              "Ubicacion",
              "TipoUbicacion", "Destino",
              "IDUbicacion", "DE00000" + i,
              "RFCRemitenteDestinatario", EMISOR_RFC,
              "FechaHoraSalidaLlegada",
              String.format("2026-11-30T%02d:%02d:00", 8 + i / 2, i % 2 * 30),
              "TipoEstacion", "02",
              "DistanciaRecorrida", "20.00");
      destino.getParentNode().insertBefore(intermedia, destino);
    }
    ccpElement(document, "Mercancias", 0).setAttribute("PesoNetoTotal", "0.100");
    Element ferroviario =
        replace(
            document, "TransporteFerroviario", "TipoDeServicio", "TS01", "TipoDeTrafico", "TT01");
    ccpChild(
        ferroviario,
        "Carro",
        "TipoCarro", "TC01",
        "MatriculaCarro", "CARRO-0001",
        "GuiaCarro", "GUIA-0001",
        "ToneladasNetasCarro", "0.100");
    return document;
  }

  /** Replaces the Autotransporte with a {@code cartaporte31:<name>} with the given attributes. */
  private static Element replace(Document document, String name, String... attributes) {
    Element autotransporte = ccpElement(document, "Autotransporte", 0);
    Element other = document.createElementNS(CCP31_NS, "cartaporte31:" + name);
    for (int i = 0; i < attributes.length; i += 2) {
      other.setAttribute(attributes[i], attributes[i + 1]);
    }
    autotransporte.getParentNode().replaceChild(other, autotransporte);
    return other;
  }

  /** Appends a {@code cartaporte31:<name>} child with the given attribute pairs. */
  static Element ccpChild(Element parent, String name, String... attributes) {
    Element element =
        parent.getOwnerDocument().createElementNS(CCP31_NS, "cartaporte31:" + name);
    for (int i = 0; i < attributes.length; i += 2) {
      element.setAttribute(attributes[i], attributes[i + 1]);
    }
    parent.appendChild(element);
    return element;
  }

  /** The {@code index}-th {@code cartaporte31:<name>} of the document. */
  static Element ccpElement(Document document, String name, int index) {
    return (Element) document.getElementsByTagNameNS(CCP31_NS, name).item(index);
  }

  /** Appends a {@code cce20:<name>} child with the given attribute pairs. */
  static Element cceChild(Element parent, String name, String... attributes) {
    Element element = parent.getOwnerDocument().createElementNS(CCE20_NS, "cce20:" + name);
    for (int i = 0; i < attributes.length; i += 2) {
      element.setAttribute(attributes[i], attributes[i + 1]);
    }
    parent.appendChild(element);
    return element;
  }

  /** The {@code index}-th {@code cce20:<name>} of the document. */
  static Element cceElement(Document document, String name, int index) {
    return (Element) document.getElementsByTagNameNS(CCE20_NS, name).item(index);
  }

  /**
   * A comprobante de pago (P) with the payments complement 2.0: one payment in MXN that settles an
   * invoice of 1160.00 (base 1000.00, IVA 16 % 160.00) in a single installment.
   */
  public static Document pago() {
    Document document = CfdiXml.newDocument();
    Element comprobante =
        comprobante(
            document,
            "Serie", "P",
            "Folio", "1",
            "Fecha", "2026-11-30T15:00:00",
            "SubTotal", "0",
            "Moneda", "XXX",
            "Total", "0",
            "TipoDeComprobante", "P",
            "Exportacion", "01",
            "LugarExpedicion", EMISOR_CP);
    comprobante.setAttributeNS(
        CfdiXml.XSI_NS,
        "xsi:schemaLocation",
        CfdiXml.SCHEMA_LOCATION
            + " " + PAGOS20_NS + " http://www.sat.gob.mx/sitio_internet/cfd/Pagos/Pagos20.xsd");
    emisor(comprobante);
    receptor(comprobante, "CP01");
    child(
        child(comprobante, "Conceptos"),
        "Concepto",
        "ClaveProdServ", "84111506",
        "Cantidad", "1",
        "ClaveUnidad", "ACT",
        "Descripcion", "Pago",
        "ValorUnitario", "0",
        "Importe", "0",
        "ObjetoImp", "01");
    Element pagos = pagoChild(child(comprobante, "Complemento"), "Pagos", "Version", "2.0");
    pagoChild(
        pagos,
        "Totales",
        "TotalTrasladosBaseIVA16", "1000.00",
        "TotalTrasladosImpuestoIVA16", "160.00",
        "MontoTotalPagos", "1160.00");
    Element pago =
        pagoChild(
            pagos,
            "Pago",
            "FechaPago", "2026-11-30T12:00:00",
            "FormaDePagoP", "03",
            "MonedaP", "MXN",
            "TipoCambioP", "1",
            "Monto", "1160.00");
    Element docto =
        pagoChild(
            pago,
            "DoctoRelacionado",
            "IdDocumento", "5F8A2C1E-3B4D-4E6F-9A0B-1C2D3E4F5A6B",
            "Serie", "A",
            "Folio", "1",
            "MonedaDR", "MXN",
            "EquivalenciaDR", "1",
            "NumParcialidad", "1",
            "ImpSaldoAnt", "1160.00",
            "ImpPagado", "1160.00",
            "ImpSaldoInsoluto", "0.00",
            "ObjetoImpDR", "02");
    pagoChild(
        pagoChild(pagoChild(docto, "ImpuestosDR"), "TrasladosDR"),
        "TrasladoDR",
        "BaseDR", "1000.00",
        "ImpuestoDR", "002",
        "TipoFactorDR", "Tasa",
        "TasaOCuotaDR", "0.160000",
        "ImporteDR", "160.00");
    pagoChild(
        pagoChild(pagoChild(pago, "ImpuestosP"), "TrasladosP"),
        "TrasladoP",
        "BaseP", "1000.00",
        "ImpuestoP", "002",
        "TipoFactorP", "Tasa",
        "TasaOCuotaP", "0.160000",
        "ImporteP", "160.00");
    return document;
  }

  /** Appends {@code pago20:<name>} to {@code parent} with the given attribute pairs, in order. */
  static Element pagoChild(Element parent, String name, String... attributes) {
    Element element = parent.getOwnerDocument().createElementNS(PAGOS20_NS, "pago20:" + name);
    for (int i = 0; i < attributes.length; i += 2) {
      element.setAttribute(attributes[i], attributes[i + 1]);
    }
    parent.appendChild(element);
    return element;
  }

  /** The {@code index}-th {@code pago20:<name>} of the document. */
  static Element pagoElement(Document document, String name, int index) {
    return (Element) document.getElementsByTagNameNS(PAGOS20_NS, name).item(index);
  }

  private static Element comprobante(Document document, String... attributes) {
    Element comprobante = CfdiXml.element(document, "Comprobante");
    comprobante.setAttributeNS(
        "http://www.w3.org/2000/xmlns/", "xmlns:xsi", CfdiXml.XSI_NS);
    comprobante.setAttributeNS(CfdiXml.XSI_NS, "xsi:schemaLocation", CfdiXml.SCHEMA_LOCATION);
    comprobante.setAttribute("Version", "4.0");
    for (int i = 0; i < attributes.length; i += 2) {
      comprobante.setAttribute(attributes[i], attributes[i + 1]);
    }
    document.appendChild(comprobante);
    return comprobante;
  }

  private static void emisor(Element comprobante) {
    child(comprobante, "Emisor", "Rfc", EMISOR_RFC, "Nombre", EMISOR_NOMBRE, "RegimenFiscal", "601");
  }

  private static void receptor(Element comprobante, String usoCfdi) {
    child(
        comprobante,
        "Receptor",
        "Rfc", RECEPTOR_RFC,
        "Nombre", RECEPTOR_NOMBRE,
        "DomicilioFiscalReceptor", RECEPTOR_CP,
        "RegimenFiscalReceptor", "601",
        "UsoCFDI", usoCfdi);
  }

  /** A concepto with one IVA 16 % traslado. */
  private static void concepto(Element conceptos, String[] attributes, String base, String iva) {
    Element concepto = child(conceptos, "Concepto", attributes);
    Element traslados = child(child(concepto, "Impuestos"), "Traslados");
    traslado(traslados, base, iva);
  }

  private static void impuestos(Element comprobante, String base, String iva) {
    Element impuestos = child(comprobante, "Impuestos", "TotalImpuestosTrasladados", iva);
    traslado(child(impuestos, "Traslados"), base, iva);
  }

  private static void traslado(Element traslados, String base, String importe) {
    traslado(traslados, base, "0.160000", importe);
  }

  /** An IVA traslado at the given rate. */
  private static void traslado(Element traslados, String base, String tasa, String importe) {
    child(
        traslados,
        "Traslado",
        "Base", base,
        "Impuesto", "002",
        "TipoFactor", "Tasa",
        "TasaOCuota", tasa,
        "Importe", importe);
  }
}
