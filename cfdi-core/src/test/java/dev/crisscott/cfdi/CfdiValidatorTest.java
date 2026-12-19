package dev.crisscott.cfdi;

import static org.assertj.core.api.Assertions.assertThat;

import dev.crisscott.cfdi.fixtures.Fixture;
import dev.crisscott.cfdi.report.Finding;
import dev.crisscott.cfdi.report.FindingCode;
import dev.crisscott.cfdi.report.Language;
import dev.crisscott.cfdi.report.Report;
import dev.crisscott.cfdi.report.ReportJson;
import dev.crisscott.cfdi.report.Severity;
import dev.crisscott.cfdi.xml.ReadOptions;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import tools.jackson.databind.JsonNode;

/** End-to-end: every fixture through the whole validation (criterion 2 of the spec). */
class CfdiValidatorTest {

  /** The exact codes each fixture produces, in report order. Valid fixtures produce none. */
  private static final Map<Fixture, List<FindingCode>> EXPECTED = new EnumMap<>(Fixture.class);

  static {
    for (Fixture valid :
        List.of(
            Fixture.INGRESO_VALIDO,
            Fixture.EGRESO_VALIDO,
            Fixture.INGRESO_CON_RETENCION_VALIDO,
            Fixture.TRASLADO_VALIDO,
            Fixture.EXTRANJERO_VALIDO,
            Fixture.CONCEPTOS_DETALLE_VALIDO,
            Fixture.RECEPTOR_RFC_GENERICO_VALIDO,
            Fixture.GLOBAL_VALIDO,
            Fixture.PAGO_VALIDO,
            Fixture.NOMINA_VALIDO,
            Fixture.COMERCIO_EXTERIOR_VALIDO,
            Fixture.CARTA_PORTE_VALIDO,
            Fixture.CARTA_PORTE_MARITIMO_VALIDO,
            Fixture.CARTA_PORTE_AEREO_VALIDO,
            Fixture.CARTA_PORTE_FERROVIARIO_VALIDO)) {
      EXPECTED.put(valid, List.of());
    }
    EXPECTED.put(Fixture.XML_001_TRUNCADO, List.of(FindingCode.XML_001));
    EXPECTED.put(Fixture.XML_003_ENTIDAD_EXTERNA, List.of(FindingCode.XML_003));
    // The schema reports a non-numeric Total twice (pattern and type); the rules add nothing.
    EXPECTED.put(
        Fixture.XSD_001_TOTAL_NO_NUMERICO, List.of(FindingCode.XSD_001, FindingCode.XSD_001));
    EXPECTED.put(Fixture.XSD_001_SIN_RECEPTOR, List.of(FindingCode.XSD_001));
    EXPECTED.put(Fixture.XSD_002_LEYENDAS_FISCALES, List.of(FindingCode.XSD_002));
    EXPECTED.put(Fixture.SELLO_001_CERTIFICADO_INVALIDO, List.of(FindingCode.SELLO_001));
    EXPECTED.put(Fixture.SELLO_002_NO_CERTIFICADO_DISTINTO, List.of(FindingCode.SELLO_002));
    EXPECTED.put(Fixture.SELLO_003_SELLO_ALTERADO, List.of(FindingCode.SELLO_003));
    EXPECTED.put(Fixture.SELLO_003_FOLIO_MODIFICADO, List.of(FindingCode.SELLO_003));
    EXPECTED.put(Fixture.SELLO_004_FUERA_DE_VIGENCIA, List.of(FindingCode.SELLO_004));
    EXPECTED.put(Fixture.TOTAL_001_SUBTOTAL, List.of(FindingCode.TOTAL_001));
    EXPECTED.put(Fixture.TOTAL_002_IMPORTE_CONCEPTO, List.of(FindingCode.TOTAL_002));
    EXPECTED.put(Fixture.TOTAL_003_DESCUENTO, List.of(FindingCode.TOTAL_003));
    EXPECTED.put(Fixture.TOTAL_004_TOTAL, List.of(FindingCode.TOTAL_004));
    EXPECTED.put(Fixture.TOTAL_005_DECIMALES, List.of(FindingCode.TOTAL_005));
    EXPECTED.put(
        Fixture.TOTAL_006_DESCUENTO_MAYOR_SUBTOTAL,
        List.of(FindingCode.TOTAL_003, FindingCode.TOTAL_006));
    EXPECTED.put(Fixture.TOTAL_007_DESCUENTO_DECIMALES, List.of(FindingCode.TOTAL_007));
    EXPECTED.put(Fixture.TOTAL_008_DESCUENTO_MAYOR_IMPORTE, List.of(FindingCode.TOTAL_008));
    EXPECTED.put(Fixture.TOTAL_009_VALOR_UNITARIO_CERO, List.of(FindingCode.TOTAL_009));
    EXPECTED.put(Fixture.TOTAL_010_PARTE_VALOR_UNITARIO_CERO, List.of(FindingCode.TOTAL_010));
    EXPECTED.put(Fixture.IMP_001_TRASLADO, List.of(FindingCode.IMP_001));
    EXPECTED.put(Fixture.IMP_002_RETENCION, List.of(FindingCode.IMP_002));
    EXPECTED.put(Fixture.IMP_003_TOTAL_TRASLADADOS, List.of(FindingCode.IMP_003));
    EXPECTED.put(Fixture.IMP_004_TOTAL_RETENIDOS, List.of(FindingCode.IMP_004));
    EXPECTED.put(Fixture.IMP_005_TRASLADO, List.of(FindingCode.IMP_005));
    EXPECTED.put(Fixture.IMP_006_RETENCION, List.of(FindingCode.IMP_006));
    EXPECTED.put(Fixture.IMP_007_SIN_IMPUESTOS, List.of(FindingCode.IMP_007));
    EXPECTED.put(Fixture.IMP_008_OBJETO_IMP, List.of(FindingCode.IMP_008));
    EXPECTED.put(Fixture.IMP_009_IMPUESTOS_VACIO, List.of(FindingCode.IMP_009));
    EXPECTED.put(Fixture.IMP_010_OBJETO_IMP_06, List.of(FindingCode.IMP_010));
    EXPECTED.put(Fixture.IMP_011_OBJETO_IMP_07, List.of(FindingCode.IMP_011, FindingCode.IMP_011));
    EXPECTED.put(Fixture.IMP_012_EXENTO, List.of(FindingCode.IMP_012));
    EXPECTED.put(Fixture.IMP_013_SIN_IMPORTE, List.of(FindingCode.IMP_013));
    EXPECTED.put(Fixture.IMP_014_RETENCION_EXENTO, List.of(FindingCode.IMP_014));
    EXPECTED.put(Fixture.IMP_015_TASA, List.of(FindingCode.IMP_015));
    EXPECTED.put(Fixture.IMP_016_RETENCION_TASA, List.of(FindingCode.IMP_016));
    EXPECTED.put(
        Fixture.IMP_017_TASA_COMPROBANTE, List.of(FindingCode.IMP_015, FindingCode.IMP_017));
    EXPECTED.put(Fixture.IMP_018_SIN_TOTAL_RETENIDOS, List.of(FindingCode.IMP_018));
    EXPECTED.put(Fixture.IMP_019_SIN_TOTAL_TRASLADADOS, List.of(FindingCode.IMP_019));
    EXPECTED.put(Fixture.IMP_020_RETENCION_REPETIDA, List.of(FindingCode.IMP_020));
    EXPECTED.put(Fixture.IMP_021_TRASLADO_REPETIDO, List.of(FindingCode.IMP_021));
    EXPECTED.put(
        Fixture.TOTAL_005_TRASLADO_DECIMALES, List.of(FindingCode.TOTAL_005, FindingCode.TOTAL_005));
    EXPECTED.put(Fixture.TOTAL_005_RETENCION_DECIMALES, List.of(FindingCode.TOTAL_005));
    EXPECTED.put(Fixture.TIPO_001_FORMA_PAGO, List.of(FindingCode.TIPO_001));
    EXPECTED.put(Fixture.XSD_003_PAGO_SIN_FECHA, List.of(FindingCode.XSD_003));
    EXPECTED.put(Fixture.PAGO_001_INGRESO_CON_PAGOS, List.of(FindingCode.PAGO_001));
    EXPECTED.put(Fixture.PAGO_002_SIN_PAGOS, List.of(FindingCode.PAGO_002));
    EXPECTED.put(Fixture.PAGO_003_USO_CFDI, List.of(FindingCode.PAGO_003));
    EXPECTED.put(Fixture.PAGO_004_CONDICIONES, List.of(FindingCode.PAGO_004));
    EXPECTED.put(Fixture.PAGO_005_DOS_CONCEPTOS, List.of(FindingCode.PAGO_005));
    EXPECTED.put(Fixture.PAGO_006_DESCRIPCION, List.of(FindingCode.PAGO_006));
    EXPECTED.put(Fixture.PAGO_007_CUENTA_PREDIAL, List.of(FindingCode.PAGO_007));
    EXPECTED.put(Fixture.PAGO_008_FORMA_99, List.of(FindingCode.PAGO_008));
    EXPECTED.put(Fixture.PAGO_009_MONEDA_XXX, List.of(FindingCode.PAGO_009));
    EXPECTED.put(Fixture.PAGO_010_SIN_TIPO_CAMBIO, List.of(FindingCode.PAGO_010));
    EXPECTED.put(Fixture.PAGO_011_USD_SIN_TIPO_CAMBIO, List.of(FindingCode.PAGO_011));
    EXPECTED.put(Fixture.PAGO_012_IMP_PAGADO_CERO, List.of(FindingCode.PAGO_012));
    EXPECTED.put(Fixture.PAGO_013_DECIMALES, List.of(FindingCode.PAGO_013));
    EXPECTED.put(Fixture.PAGO_014_SALDO_INSOLUTO, List.of(FindingCode.PAGO_014));
    EXPECTED.put(Fixture.PAGO_015_SIN_EQUIVALENCIA, List.of(FindingCode.PAGO_015));
    EXPECTED.put(Fixture.PAGO_016_EQUIVALENCIA, List.of(FindingCode.PAGO_016));
    EXPECTED.put(Fixture.PAGO_017_PAGADO_MAYOR, List.of(FindingCode.PAGO_017));
    EXPECTED.put(Fixture.PAGO_018_MONTO_TOTAL, List.of(FindingCode.PAGO_018));
    EXPECTED.put(Fixture.PAGO_019_CUENTA_EFECTIVO, List.of(FindingCode.PAGO_019));
    EXPECTED.put(Fixture.PAGO_020_SIN_BANCO_EXTRANJERO, List.of(FindingCode.PAGO_020));
    EXPECTED.put(Fixture.PAGO_021_PATRON_CUENTA, List.of(FindingCode.PAGO_021));
    EXPECTED.put(Fixture.PAGO_022_SIN_SELLO_PAGO, List.of(FindingCode.PAGO_022));
    EXPECTED.put(Fixture.PAGO_023_SIN_TIPO_CAD_PAGO, List.of(FindingCode.PAGO_023));
    EXPECTED.put(Fixture.XSD_003_NOMINA_SIN_CURP, List.of(FindingCode.XSD_003));
    EXPECTED.put(Fixture.XSD_003_CCE_SIN_TOTAL_USD, List.of(FindingCode.XSD_003));
    EXPECTED.put(Fixture.XSD_003_CCP_SIN_PESO, List.of(FindingCode.XSD_003));
    EXPECTED.put(Fixture.NOM_001_INGRESO_CON_NOMINA, List.of(FindingCode.NOM_001));
    EXPECTED.put(Fixture.NOM_002_SIN_NOMINA, List.of(FindingCode.NOM_002));
    EXPECTED.put(Fixture.NOM_003_EXPORTACION, List.of(FindingCode.NOM_003));
    EXPECTED.put(Fixture.NOM_004_UNIDAD, List.of(FindingCode.NOM_004));
    EXPECTED.put(
        Fixture.NOM_005_RECEPTOR_MORAL,
        List.of(FindingCode.CAT_003, FindingCode.CAT_004, FindingCode.NOM_005));
    EXPECTED.put(Fixture.NOM_006_DOS_CONCEPTOS, List.of(FindingCode.NOM_006));
    EXPECTED.put(Fixture.NOM_007_DESCRIPCION, List.of(FindingCode.NOM_007));
    EXPECTED.put(Fixture.NOM_008_CUENTA_PREDIAL, List.of(FindingCode.NOM_008));
    EXPECTED.put(
        Fixture.NOM_009_VALOR_UNITARIO,
        List.of(FindingCode.NOM_009, FindingCode.NOM_009, FindingCode.NOM_016));
    EXPECTED.put(Fixture.NOM_010_DESCUENTO, List.of(FindingCode.NOM_010, FindingCode.NOM_016));
    EXPECTED.put(Fixture.NOM_011_CURP_EMISOR_MORAL, List.of(FindingCode.NOM_011));
    EXPECTED.put(
        Fixture.NOM_012_SIN_TOTALES,
        List.of(
            FindingCode.NOM_009, FindingCode.NOM_009, FindingCode.NOM_012, FindingCode.NOM_043));
    EXPECTED.put(Fixture.NOM_013_EXTRAORDINARIA, List.of(FindingCode.NOM_013));
    EXPECTED.put(Fixture.NOM_014_FECHA_INICIAL, List.of(FindingCode.NOM_014));
    EXPECTED.put(Fixture.NOM_015_SIN_DEDUCCIONES, List.of(FindingCode.NOM_015));
    EXPECTED.put(Fixture.NOM_016_TOTAL_DEDUCCIONES, List.of(FindingCode.NOM_016));
    EXPECTED.put(Fixture.NOM_017_SIN_REGISTRO_PATRONAL, List.of(FindingCode.NOM_017));
    EXPECTED.put(Fixture.NOM_018_SIN_RIESGO_PUESTO, List.of(FindingCode.NOM_018));
    EXPECTED.put(Fixture.NOM_019_MONTO_RECURSO_PROPIO, List.of(FindingCode.NOM_019));
    EXPECTED.put(Fixture.NOM_020_RECURSO_PROPIO_TOTAL, List.of(FindingCode.NOM_020));
    EXPECTED.put(Fixture.NOM_021_INICIO_RELACION, List.of(FindingCode.NOM_021));
    EXPECTED.put(Fixture.NOM_022_ANTIGUEDAD, List.of(FindingCode.NOM_022));
    EXPECTED.put(Fixture.NOM_023_REGIMEN, List.of(FindingCode.NOM_023));
    EXPECTED.put(Fixture.NOM_024_CUENTA_LONGITUD, List.of(FindingCode.NOM_024));
    EXPECTED.put(Fixture.NOM_025_SIN_BANCO, List.of(FindingCode.NOM_025));
    EXPECTED.put(Fixture.NOM_026_ENTIDAD_FEDERATIVA, List.of(FindingCode.NOM_026));
    EXPECTED.put(Fixture.NOM_027_PORCENTAJE_TIEMPO, List.of(FindingCode.NOM_027));
    EXPECTED.put(
        Fixture.NOM_028_IMPORTE_GRAVADO, List.of(FindingCode.NOM_028, FindingCode.NOM_028));
    EXPECTED.put(
        Fixture.NOM_029_TOTAL_GRAVADO, List.of(FindingCode.NOM_028, FindingCode.NOM_029));
    EXPECTED.put(Fixture.NOM_030_PERCEPCION_EN_CERO, List.of(FindingCode.NOM_030));
    EXPECTED.put(Fixture.NOM_031_TOTAL_JUBILACION, List.of(FindingCode.NOM_031));
    EXPECTED.put(
        Fixture.NOM_032_MONTO_DIARIO, List.of(FindingCode.NOM_031, FindingCode.NOM_032));
    EXPECTED.put(Fixture.NOM_033_ACCIONES, List.of(FindingCode.NOM_033));
    EXPECTED.put(Fixture.NOM_034_HORAS_EXTRA, List.of(FindingCode.NOM_034));
    EXPECTED.put(Fixture.NOM_035_SIN_INCAPACIDADES, List.of(FindingCode.NOM_035));
    EXPECTED.put(Fixture.NOM_036_IMPORTE_INCAPACIDAD, List.of(FindingCode.NOM_036));
    EXPECTED.put(Fixture.NOM_037_IMPUESTOS_RETENIDOS, List.of(FindingCode.NOM_037));
    EXPECTED.put(Fixture.NOM_038_DEDUCCION_EN_CERO, List.of(FindingCode.NOM_038));
    EXPECTED.put(Fixture.NOM_039_SIN_SUBSIDIO, List.of(FindingCode.NOM_039));
    EXPECTED.put(Fixture.NOM_040_OTRO_PAGO_EN_CERO, List.of(FindingCode.NOM_040));
    EXPECTED.put(Fixture.NOM_041_SALDO_A_FAVOR, List.of(FindingCode.NOM_041));
    EXPECTED.put(Fixture.NOM_042_ANIO_COMPENSACION, List.of(FindingCode.NOM_042));
    EXPECTED.put(Fixture.NOM_043_REGIMEN_SUBSIDIO, List.of(FindingCode.NOM_043));
    EXPECTED.put(Fixture.NOM_044_SUBSIDIO_PAGADO, List.of(FindingCode.NOM_044));
    EXPECTED.put(Fixture.CCE_001_PAGO, List.of(FindingCode.EXT_008, FindingCode.CCE_001));
    EXPECTED.put(Fixture.CCE_002_CUENTA_PREDIAL, List.of(FindingCode.CCE_002));
    EXPECTED.put(Fixture.CCE_003_RECEPTOR_TRASLADO, List.of(FindingCode.CCE_003));
    EXPECTED.put(Fixture.CCE_004_OBJETO_IMP_TRASLADO, List.of(FindingCode.CCE_004));
    EXPECTED.put(Fixture.CCE_005_DOS_COMPLEMENTOS, List.of(FindingCode.CCE_005));
    EXPECTED.put(
        Fixture.CCE_006_OTRO_COMPLEMENTO, List.of(FindingCode.XSD_002, FindingCode.CCE_006));
    EXPECTED.put(Fixture.CCE_007_MOTIVO_INGRESO, List.of(FindingCode.CCE_007));
    EXPECTED.put(Fixture.CCE_008_SIN_RELACIONADOS, List.of(FindingCode.CCE_008));
    EXPECTED.put(Fixture.CCE_009_SIN_NUM_CERTIFICADO, List.of(FindingCode.CCE_009));
    EXPECTED.put(Fixture.CCE_010_EXPORTADOR_CONFIABLE, List.of(FindingCode.CCE_010));
    EXPECTED.put(Fixture.CCE_011_SIN_INCOTERM, List.of(FindingCode.CCE_011));
    EXPECTED.put(Fixture.CCE_012_CURP_EMISOR_MORAL, List.of(FindingCode.CCE_012));
    EXPECTED.put(Fixture.CCE_013_PAIS_EMISOR, List.of(FindingCode.CCE_013));
    EXPECTED.put(Fixture.CCE_014_ESTADO, List.of(FindingCode.CCE_014));
    EXPECTED.put(Fixture.CCE_015_MUNICIPIO, List.of(FindingCode.CCE_015));
    EXPECTED.put(Fixture.CCE_016_LOCALIDAD, List.of(FindingCode.CCE_016));
    EXPECTED.put(Fixture.CCE_017_SIN_NUM_REG, List.of(FindingCode.CCE_017));
    EXPECTED.put(Fixture.CCE_018_NUM_REG_MEX, List.of(FindingCode.CCE_018));
    EXPECTED.put(Fixture.CCE_019_NUM_REG_PATRON, List.of(FindingCode.CCE_019));
    EXPECTED.put(Fixture.CCE_020_CODIGO_POSTAL, List.of(FindingCode.CCE_020));
    EXPECTED.put(Fixture.CCE_021_DOS_DESTINATARIOS, List.of(FindingCode.CCE_021));
    EXPECTED.put(Fixture.CCE_022_SIN_NO_IDENTIFICACION,
        List.of(FindingCode.CCE_022, FindingCode.CCE_023));
    EXPECTED.put(Fixture.CCE_023_MERCANCIA_SIN_CONCEPTO, List.of(FindingCode.CCE_023));
    EXPECTED.put(Fixture.CCE_024_MERCANCIA_REPETIDA, List.of(FindingCode.CCE_024));
    EXPECTED.put(Fixture.CCE_025_CANTIDAD_TRASLADO, List.of(FindingCode.CCE_025));
    EXPECTED.put(Fixture.CCE_026_UNIDAD_TRASLADO, List.of(FindingCode.CCE_026));
    EXPECTED.put(Fixture.CCE_027_TOTAL_USD, List.of(FindingCode.CCE_027));
    EXPECTED.put(Fixture.CCE_028_VALOR_DOLARES_IMPORTE, List.of(FindingCode.CCE_028));
    EXPECTED.put(Fixture.CCE_029_FRACCION_SERVICIO, List.of(FindingCode.CCE_029));
    EXPECTED.put(Fixture.CCE_030_MUESTRAS, List.of(FindingCode.CCE_030));
    EXPECTED.put(Fixture.CCE_031_SIN_CANTIDAD_ADUANA, List.of(FindingCode.CCE_031));
    EXPECTED.put(Fixture.CCE_032_VALOR_UNITARIO_ADUANA, List.of(FindingCode.CCE_032));
    EXPECTED.put(Fixture.CCE_033_VALOR_DOLARES_ADUANA, List.of(FindingCode.CCE_033));
    EXPECTED.put(Fixture.CCE_034_COLONIA, List.of(FindingCode.CCE_034));
    EXPECTED.put(Fixture.CCE_035_CODIGO_POSTAL, List.of(FindingCode.CCE_035));
    EXPECTED.put(Fixture.CCP_001_PAGO, List.of(FindingCode.CCP_001));
    EXPECTED.put(Fixture.CCP_002_DOS_COMPLEMENTOS, List.of(FindingCode.CCP_002));
    EXPECTED.put(
        Fixture.CCP_003_OTRO_COMPLEMENTO, List.of(FindingCode.XSD_002, FindingCode.CCP_003));
    EXPECTED.put(Fixture.CCP_004_MONEDA_TRASLADO, List.of(FindingCode.CCP_004));
    EXPECTED.put(Fixture.CCP_005_OBJETO_IMP, List.of(FindingCode.CCP_005));
    EXPECTED.put(Fixture.CCP_006_RECEPTOR_TRASLADO, List.of(FindingCode.CCP_006));
    EXPECTED.put(Fixture.CCP_007_CLAVE_INGRESO, List.of(FindingCode.CCP_007));
    EXPECTED.put(Fixture.CCP_008_INTERMODAL, List.of(FindingCode.CCP_008));
    EXPECTED.put(Fixture.CCP_009_USO_CFDI, List.of(FindingCode.CCP_009));
    EXPECTED.put(Fixture.CCP_010_REGIMENES_NACIONAL, List.of(FindingCode.CCP_010));
    EXPECTED.put(Fixture.CCP_011_REGIMEN_SALIDA, List.of(FindingCode.CCP_011));
    EXPECTED.put(Fixture.CCP_012_SIN_ENTRADA_SALIDA, List.of(FindingCode.CCP_012));
    EXPECTED.put(Fixture.CCP_013_SIN_DISTANCIA, List.of(FindingCode.CCP_013));
    EXPECTED.put(Fixture.CCP_014_DISTANCIA, List.of(FindingCode.CCP_014));
    EXPECTED.put(Fixture.CCP_015_POLO_SIN_ISTMO, List.of(FindingCode.CCP_015));
    EXPECTED.put(Fixture.CCP_016_SIN_ORIGEN, List.of(FindingCode.CCP_016));
    EXPECTED.put(
        Fixture.CCP_017_SIN_ID_UBICACION, List.of(FindingCode.CCP_017, FindingCode.CCP_047));
    EXPECTED.put(Fixture.CCP_018_SIN_NUM_REG_ID_TRIB, List.of(FindingCode.CCP_018));
    EXPECTED.put(Fixture.CCP_019_RESIDENCIA_MEX, List.of(FindingCode.CCP_019));
    EXPECTED.put(Fixture.CCP_020_ESTACION_AUTOTRANSPORTE, List.of(FindingCode.CCP_020));
    EXPECTED.put(Fixture.CCP_021_NOMBRE_SIN_ESTACION, List.of(FindingCode.CCP_021));
    EXPECTED.put(Fixture.CCP_022_NAVEGACION_AUTOTRANSPORTE, List.of(FindingCode.CCP_022));
    EXPECTED.put(Fixture.CCP_023_TIPO_ESTACION_AUTOTRANSPORTE, List.of(FindingCode.CCP_023));
    EXPECTED.put(Fixture.CCP_024_DISTANCIA_ORIGEN, List.of(FindingCode.CCP_024));
    EXPECTED.put(Fixture.CCP_025_SIN_DOMICILIO, List.of(FindingCode.CCP_025));
    EXPECTED.put(Fixture.CCP_026_ESTADO, List.of(FindingCode.CCP_026));
    EXPECTED.put(Fixture.CCP_027_MUNICIPIO, List.of(FindingCode.CCP_027));
    EXPECTED.put(Fixture.CCP_028_LOCALIDAD, List.of(FindingCode.CCP_028));
    EXPECTED.put(Fixture.CCP_029_SIN_TRANSPORTE, List.of(FindingCode.CCP_029));
    EXPECTED.put(Fixture.CCP_030_PESO_BRUTO, List.of(FindingCode.CCP_030));
    EXPECTED.put(Fixture.CCP_031_PESO_NETO, List.of(FindingCode.CCP_031));
    EXPECTED.put(Fixture.CCP_032_LOGISTICA_MARITIMO, List.of(FindingCode.CCP_032));
    EXPECTED.put(Fixture.CCP_033_NUM_TOTAL, List.of(FindingCode.CCP_033));
    EXPECTED.put(Fixture.CCP_034_SIN_MATERIAL_PELIGROSO, List.of(FindingCode.CCP_034));
    EXPECTED.put(Fixture.CCP_035_SIN_CVE_MATERIAL, List.of(FindingCode.CCP_035));
    EXPECTED.put(Fixture.CCP_036_SIN_EMBALAJE, List.of(FindingCode.CCP_036));
    EXPECTED.put(Fixture.CCP_037_COFEPRIS, List.of(FindingCode.CCP_037));
    EXPECTED.put(Fixture.CCP_038_PERMISO_NACIONAL, List.of(FindingCode.CCP_038));
    EXPECTED.put(Fixture.CCP_039_SIN_MONEDA, List.of(FindingCode.CCP_039));
    EXPECTED.put(Fixture.CCP_040_TIPO_MATERIA_NACIONAL, List.of(FindingCode.CCP_040));
    EXPECTED.put(Fixture.CCP_041_SIN_DOCUMENTACION, List.of(FindingCode.CCP_041));
    EXPECTED.put(Fixture.CCP_042_PEDIMENTO_SALIDA, List.of(FindingCode.CCP_042));
    EXPECTED.put(Fixture.CCP_043_SIN_NUM_PEDIMENTO, List.of(FindingCode.CCP_043));
    EXPECTED.put(Fixture.CCP_044_SIN_IDENT_DOC, List.of(FindingCode.CCP_044));
    EXPECTED.put(Fixture.CCP_045_SIN_RFC_IMPO, List.of(FindingCode.CCP_045));
    EXPECTED.put(Fixture.CCP_046_SIN_GUIAS, List.of(FindingCode.CCP_046));
    EXPECTED.put(Fixture.CCP_047_ID_ORIGEN, List.of(FindingCode.CCP_047));
    EXPECTED.put(Fixture.CCP_048_CVES_TRANSPORTE, List.of(FindingCode.CCP_048));
    EXPECTED.put(Fixture.CCP_049_SIN_DETALLE, List.of(FindingCode.CCP_049));
    EXPECTED.put(Fixture.CCP_050_SEGURO_AMBIENTAL, List.of(FindingCode.CCP_050));
    EXPECTED.put(Fixture.CCP_051_SIN_REMOLQUES, List.of(FindingCode.CCP_051));
    EXPECTED.put(Fixture.CCP_052_SIN_PERMISO_NAVEGACION, List.of(FindingCode.CCP_052));
    EXPECTED.put(Fixture.CCP_053_CONTENEDOR_FERRI, List.of(FindingCode.CCP_053));
    EXPECTED.put(Fixture.CCP_054_SIN_NUM_REG_ID_TRIB, List.of(FindingCode.CCP_054));
    EXPECTED.put(Fixture.CCP_055_TONELADAS, List.of(FindingCode.CCP_055));
    EXPECTED.put(Fixture.CCP_056_SIN_CONTENEDOR, List.of(FindingCode.CCP_056));
    EXPECTED.put(Fixture.CCP_057_SIN_OPERADOR, List.of(FindingCode.CCP_057));
    EXPECTED.put(Fixture.CCP_058_SIN_LICENCIA, List.of(FindingCode.CCP_058));
    EXPECTED.put(Fixture.CCP_059_SIN_NUM_REG_ID_TRIB, List.of(FindingCode.CCP_059));
    EXPECTED.put(Fixture.CCP_060_SIN_PARTES, List.of(FindingCode.CCP_060));
    EXPECTED.put(Fixture.CCP_061_COLONIA, List.of(FindingCode.CCP_061));
    EXPECTED.put(Fixture.CCP_062_CODIGO_POSTAL, List.of(FindingCode.CCP_062));
    EXPECTED.put(Fixture.PAGO_024_SIN_IMPUESTOS_DR, List.of(FindingCode.PAGO_024));
    EXPECTED.put(Fixture.PAGO_025_OBJETO_01, List.of(FindingCode.PAGO_025));
    EXPECTED.put(Fixture.PAGO_026_IMPUESTOS_DR_VACIO, List.of(FindingCode.PAGO_026));
    EXPECTED.put(Fixture.PAGO_027_OBJETO_06_IVA, List.of(FindingCode.PAGO_027));
    EXPECTED.put(
        Fixture.PAGO_028_OBJETO_07_SIN_IEPS, List.of(FindingCode.PAGO_027, FindingCode.PAGO_028));
    EXPECTED.put(Fixture.PAGO_029_RETENCION_EXENTA, List.of(FindingCode.PAGO_029));
    EXPECTED.put(Fixture.PAGO_030_EXENTO_CON_IMPORTE, List.of(FindingCode.PAGO_030));
    EXPECTED.put(Fixture.PAGO_031_SIN_IMPORTE_DR, List.of(FindingCode.PAGO_031));
    EXPECTED.put(Fixture.PAGO_032_TASA_IEPS, List.of(FindingCode.PAGO_032, FindingCode.PAGO_032));
    EXPECTED.put(Fixture.PAGO_033_IMPORTE_DR, List.of(FindingCode.PAGO_033));
    EXPECTED.put(Fixture.PAGO_034_RETENCION_REPETIDA, List.of(FindingCode.PAGO_034));
    EXPECTED.put(Fixture.PAGO_035_IMPORTE_P, List.of(FindingCode.PAGO_035));
    EXPECTED.put(Fixture.PAGO_036_SIN_TOTAL_IMPUESTO, List.of(FindingCode.PAGO_036));
    EXPECTED.put(Fixture.PAGO_037_TOTAL_BASE, List.of(FindingCode.PAGO_037));
    EXPECTED.put(Fixture.PAGO_038_TOTAL_SIN_IMPUESTO, List.of(FindingCode.PAGO_038));
    EXPECTED.put(Fixture.PROD_001_SIN_IVA, List.of(FindingCode.PROD_001));
    EXPECTED.put(Fixture.PROD_002_SIN_HIDROCARBUROS, List.of(FindingCode.PROD_002));
    EXPECTED.put(Fixture.ADUANA_001_ANIO, List.of(FindingCode.ADUANA_001));
    EXPECTED.put(Fixture.ADUANA_002_ADUANA, List.of(FindingCode.ADUANA_002));
    EXPECTED.put(Fixture.ADUANA_003_PATENTE, List.of(FindingCode.ADUANA_003));
    EXPECTED.put(Fixture.ADUANA_004_CONSECUTIVO, List.of(FindingCode.ADUANA_004));
    EXPECTED.put(
        Fixture.ADUANA_005_COMERCIO_EXTERIOR, List.of(FindingCode.ADUANA_005));
    EXPECTED.put(Fixture.TERC_001_RFC_EMISOR, List.of(FindingCode.TERC_001));
    EXPECTED.put(Fixture.TERC_002_REGIMEN, List.of(FindingCode.TERC_002));
    EXPECTED.put(Fixture.TOTAL_011_PARTE_IMPORTE, List.of(FindingCode.TOTAL_011));
    EXPECTED.put(Fixture.EXT_001_RESIDENCIA_NACIONAL, List.of(FindingCode.EXT_001));
    EXPECTED.put(Fixture.EXT_002_RESIDENCIA_MEX, List.of(FindingCode.EXT_002));
    EXPECTED.put(Fixture.EXT_003_SIN_RESIDENCIA, List.of(FindingCode.EXT_003));
    EXPECTED.put(Fixture.EXT_004_NUM_REG_NACIONAL, List.of(FindingCode.EXT_004));
    EXPECTED.put(
        Fixture.EXT_005_SIN_NUM_REG, List.of(FindingCode.EXT_005));
    EXPECTED.put(Fixture.EXT_006_NUM_REG_PATRON, List.of(FindingCode.EXT_006));
    EXPECTED.put(Fixture.EXT_007_EXPORTACION_SIN_COMPLEMENTO, List.of(FindingCode.EXT_007));
    EXPECTED.put(
        Fixture.EXT_008_COMPLEMENTO_SIN_EXPORTACION,
        List.of(FindingCode.EXT_008));
    EXPECTED.put(Fixture.TIPO_002_METODO_PAGO, List.of(FindingCode.TIPO_002));
    EXPECTED.put(Fixture.TIPO_003_SUBTOTAL, List.of(FindingCode.TIPO_003));
    EXPECTED.put(Fixture.TIPO_004_DESCUENTO, List.of(FindingCode.TIPO_004));
    EXPECTED.put(Fixture.TIPO_005_IMPUESTOS, List.of(FindingCode.TIPO_005));
    EXPECTED.put(Fixture.MONEDA_001_TIPO_CAMBIO_MXN, List.of(FindingCode.MONEDA_001));
    EXPECTED.put(Fixture.MONEDA_002_SIN_TIPO_CAMBIO, List.of(FindingCode.MONEDA_002));
    EXPECTED.put(Fixture.MONEDA_003_TIPO_CAMBIO_XXX, List.of(FindingCode.MONEDA_003));
    EXPECTED.put(Fixture.MONEDA_004_PATRON, List.of(FindingCode.MONEDA_004));
    EXPECTED.put(Fixture.CAT_001_PPD_FORMA_PAGO, List.of(FindingCode.CAT_001));
    EXPECTED.put(Fixture.CAT_002_USO_REGIMEN, List.of(FindingCode.CAT_002));
    EXPECTED.put(Fixture.CAT_003_REGIMEN_PERSONA, List.of(FindingCode.CAT_003));
    EXPECTED.put(Fixture.CAT_004_USO_PERSONA, List.of(FindingCode.CAT_004, FindingCode.CAT_002));
    EXPECTED.put(Fixture.CAT_005_RFC_GENERICO, List.of(FindingCode.CAT_005));
    EXPECTED.put(Fixture.GLOBAL_001_SIN_NODO, List.of(FindingCode.GLOBAL_001));
    EXPECTED.put(Fixture.GLOBAL_002_MESES, List.of(FindingCode.GLOBAL_002));
    EXPECTED.put(Fixture.GLOBAL_003_ANIO, List.of(FindingCode.GLOBAL_003));
    EXPECTED.put(Fixture.GLOBAL_004_REGIMEN, List.of(FindingCode.GLOBAL_004));
    EXPECTED.put(Fixture.GLOBAL_005_NOMBRE, List.of(FindingCode.GLOBAL_005));
  }

  private final CfdiValidator validator = new CfdiValidator();

  @ParameterizedTest
  @EnumSource(Fixture.class)
  void eachFixtureProducesExactlyItsCodes(Fixture fixture) {
    assertThat(EXPECTED).as("expected codes for %s", fixture).containsKey(fixture);

    Report report = validator.validate(fixture.bytes());

    assertThat(report.findings())
        .extracting(Finding::code)
        .containsExactlyElementsOf(EXPECTED.get(fixture));
    boolean anyError = EXPECTED.get(fixture).stream().anyMatch(c -> c.severity() == Severity.ERROR);
    assertThat(report.valid()).isEqualTo(!anyError);
  }

  @Test
  void anXmlOverTheSizeLimitIsRejectedWithXml002() {
    Report report =
        new CfdiValidator(new ReadOptions(1024)).validate(Fixture.INGRESO_VALIDO.bytes());

    assertThat(report.findings()).extracting(Finding::code).containsExactly(FindingCode.XML_002);
    assertThat(report.data()).isNull();
  }

  @Test
  void everyFindingCodeIsProducedByAFixtureOrTheSizeLimit() {
    Set<FindingCode> covered =
        EXPECTED.values().stream()
            .flatMap(List::stream)
            .collect(Collectors.toCollection(() -> EnumSet.noneOf(FindingCode.class)));
    covered.add(FindingCode.XML_002);

    assertThat(covered).containsExactlyInAnyOrder(FindingCode.values());
  }

  @Test
  void aDocumentThatIsNotACfdiStopsAfterTheSchema() {
    Report report =
        validator.validate("<factura total=\"10\"/>".getBytes(StandardCharsets.UTF_8));

    assertThat(report.findings()).extracting(Finding::code).containsExactly(FindingCode.XSD_001);
    assertThat(report.data()).isNull();
  }

  @Test
  void readErrorsCarryNoData() {
    assertThat(validator.validate(Fixture.XML_001_TRUNCADO.bytes()).data()).isNull();
  }

  @Test
  void theReportJsonCarriesTheKeyData() {
    Report report = validator.validate(Fixture.INGRESO_CON_RETENCION_VALIDO.bytes());
    JsonNode datos = ReportJson.toTree(report, Language.ES).get("datos");

    assertThat(datos.get("version").asString()).isEqualTo("4.0");
    assertThat(datos.get("tipoDeComprobante").asString()).isEqualTo("I");
    assertThat(datos.get("moneda").asString()).isEqualTo("MXN");
    assertThat(datos.get("emisor").get("rfc").asString()).isEqualTo("EKU9003173C9");
    assertThat(datos.get("receptor").get("rfc").asString()).isEqualTo("URE180429TM6");
    assertThat(datos.get("receptor").get("usoCFDI").asString()).isEqualTo("G03");
    JsonNode totales = datos.get("totales");
    assertThat(totales.get("subTotal").asString()).isEqualTo("1501.00");
    assertThat(totales.get("descuento").asString()).isEqualTo("50.10");
    assertThat(totales.get("total").asString()).isEqualTo("1583.04");
    assertThat(totales.get("totalImpuestosTrasladados").asString()).isEqualTo("232.14");
    assertThat(totales.get("totalImpuestosRetenidos").asString()).isEqualTo("100.00");
    assertThat(datos.get("impuestos").get("retenciones").get(0).get("importe").asString())
        .isEqualTo("100.00");
    assertThat(datos.get("conceptos")).hasSize(2);
    JsonNode primero = datos.get("conceptos").get(0);
    assertThat(primero.get("claveProdServ").asString()).isEqualTo("84111506");
    assertThat(primero.get("impuestos").get("traslados").get(0).get("importe").asString())
        .isEqualTo("160.00");
    // Missing values and empty lists are left out.
    assertThat(datos.has("tipoCambio")).isFalse();
    assertThat(datos.has("complementos")).isFalse();
    assertThat(datos.has("timbre")).isFalse();
  }

  @Test
  void complementsAndTheStampAreListed() {
    String xml =
        Fixture.INGRESO_VALIDO.read()
            .replace(
                "</cfdi:Comprobante>",
                "<cfdi:Complemento><tfd:TimbreFiscalDigital"
                    + " xmlns:tfd=\"http://www.sat.gob.mx/TimbreFiscalDigital\" Version=\"1.1\""
                    + " UUID=\"5FB2822E-396D-4725-8521-CDC4BDD20CCF\""
                    + " FechaTimbrado=\"2026-01-15T10:00:00\" RfcProvCertif=\"SPR190613I52\""
                    + " NoCertificadoSAT=\"30001000000500003456\"/></cfdi:Complemento>"
                    + "</cfdi:Comprobante>");

    Report report = validator.validate(xml.getBytes(StandardCharsets.UTF_8));

    assertThat(report.data().complementos()).containsExactly("tfd:TimbreFiscalDigital");
    assertThat(report.data().timbre().uuid()).isEqualTo("5FB2822E-396D-4725-8521-CDC4BDD20CCF");
  }
}
