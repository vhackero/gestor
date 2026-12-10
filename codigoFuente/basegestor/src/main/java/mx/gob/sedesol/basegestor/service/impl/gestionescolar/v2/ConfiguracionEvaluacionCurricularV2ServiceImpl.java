package mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2;

import org.springframework.stereotype.Service;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ConfiguracionEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ParametrosCurricularesV2DTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ConfiguracionEvaluacionCurricularV2Service;

/**
 * Fuente temporal de configuración mientras la migración aditiva de FASE 0C no
 * sea aplicada. Los valores de sistema permiten verificación controlada sin
 * alterar catálogos existentes ni activar decisiones productivas.
 */
@Service("configuracionEvaluacionCurricularV2Service")
public class ConfiguracionEvaluacionCurricularV2ServiceImpl implements ConfiguracionEvaluacionCurricularV2Service {

    public static final String REGLAS_V2_VERSION = "RN-PE2024-2027-act-20261208";
    public static final String CTR01_PERIODO_INICIO = "2027-1";
    public static final Integer CTR01_SEMESTRE_OBJETIVO = Integer.valueOf(5);
    public static final String PERIODO_COMUNICADO_INSTITUCIONAL = "2027-1";
    public static final String TEXTO_COMUNICADO_INSTITUCIONAL = "Esta simulación aplica la normativa y reglas generales vigentes. En un proceso de Inscripción efectivo puede aplicar autorizaciones institucionales específicas. La inscripción efectiva puede diferir del resultado que se muestra aquí.";
    public static final String REFERENCIA_COMUNICADO_INSTITUCIONAL = "Decisiones_institucionales_motor_v2_RN_PE2024_2027.md v6, secciones A y C";
    public static final String DOCUMENTO_DECISIONES_PENDIENTES = "Decisiones_institucionales_motor_v2_RN_PE2024_2027.md v6";
    public static final String VIGENCIA_DECISIONES_PENDIENTES = "2026-11-19";
    public static final String DOCUMENTO_SUPUESTOS_G1_G2 = "Supuesto provisional – pendiente de confirmación Control escolar, acuerdo 29-11-2026";
    public static final String VIGENCIA_SUPUESTOS_G1_G2 = "2026-11-29";

    @Override
    public ConfiguracionEvaluacionCurricularV2DTO obtenerConfiguracion() {
        ConfiguracionEvaluacionCurricularV2DTO configuracion = new ConfiguracionEvaluacionCurricularV2DTO();
        configuracion.setVersionReglas(obtenerPropiedad("REGLAS_V2_VERSION", REGLAS_V2_VERSION));
        configuracion.setEvaluacionV2Habilitada(obtenerBooleano("EVALUACION_V2_HABILITADA", true));
        configuracion.setModoSombra(obtenerBooleano("REGLAS_V2_MODO_SOMBRA", true));
        // La bitacora se solicita por omision; el verificador de esquema evita
        // cualquier escritura cuando las tablas aditivas no estan disponibles.
        configuracion.setTrazabilidadSombraHabilitada(obtenerBooleano(
                "V2_TRAZABILIDAD_SOMBRA_HABILITADA", true));
        configuracion.setCtr01PeriodoInicio(obtenerPropiedad("CTR01_PERIODO_INICIO", CTR01_PERIODO_INICIO));
        configuracion.setCtr01SemestreObjetivo(obtenerEntero("CTR01_SEMESTRE_OBJETIVO", CTR01_SEMESTRE_OBJETIVO));
        ParametrosCurricularesV2DTO parametros = new ParametrosCurricularesV2DTO();
        parametros.setCalificacionMinimaAprobatoria(obtenerEntero("V2_CALIFICACION_MINIMA_APROBATORIA", Integer.valueOf(60)));
        parametros.setOportunidadesPorUd(obtenerEntero("V2_OPORTUNIDADES_POR_UD", Integer.valueOf(3)));
        parametros.setCargaMinima(obtenerEntero("V2_CARGA_MINIMA", Integer.valueOf(3)));
        parametros.setCargaMaxRegular(obtenerEntero("V2_CARGA_MAX_REGULAR", Integer.valueOf(8)));
        parametros.setCargaMaxIrregular(obtenerEntero("V2_CARGA_MAX_IRREGULAR", Integer.valueOf(6)));
        parametros.setUmbralRezagoSevero(obtenerEntero("V2_UMBRAL_REZAGO_SEVERO", Integer.valueOf(4)));
        parametros.setMaxSemestresBajaTemporal(obtenerEntero("V2_MAX_SEMESTRES_BAJA_TEMPORAL", Integer.valueOf(3)));
        parametros.setOptativasRequeridas(obtenerEntero("V2_OPTATIVAS_REQUERIDAS", Integer.valueOf(8)));
        parametros.setTotalCreditosAvance(obtenerPropiedad("V2_TOTAL_CREDITOS_AVANCE", "REQUISITO_SIN_ADICIONALES"));
        parametros.setCtr01PeriodoInicio(configuracion.getCtr01PeriodoInicio());
        parametros.setCtr01Semestre(configuracion.getCtr01SemestreObjetivo());
        parametros.setDocumentoRespaldo("P2024-2027- Reglas de negocio_Octubre 2026_081227-1812.docx");
        parametros.setVigencia("2026-12-08");
        parametros.setAmbito(obtenerPropiedad("V2_CATALOGO_OPTATIVAS_AMBITO", "PE2024/2027"));
        parametros.setCatalogoOptativas(obtenerPropiedad("V2_CATALOGO_OPTATIVAS", "USTAPREN:1,RECVIRTU:1,PRINVEST:1,PGHRATRS:2,INAVIRTU:2,ANDHUMAN:2,BAIDOCUM:3,BAICAMPO:3,REACADEM:3,INARTIFI:3,PECRITIC:4,HIMEXICO:4,MECMUNDI:4"));
        // RN vigente: estos criterios dejaron de ser alternativas institucionales.
        parametros.setTratamientoCeroSinBaja("REPROBACION");
        parametros.setTratamientoRecursamientoQuinto("REGULARIZACION");
        parametros.setTratamientoRecursamientoQuintoCon64("REGULARIZACION_64");
        parametros.setTratamientoOptativasFaltantesQuintoAOcho("PERMITIR_TRAS_PENDIENTES");
        parametros.setTratamientoBloqueOptativaBajaOSustituta("OFERTA_AUTORIZADA");
        parametros.setTratamientoUdB2SeriadaCarga("CUENTA_MIN_Y_MAX");
        parametros.setSemestreAInscribir(obtenerPropiedad("V2_SEMESTRE_A_INSCRIBIR",
                "REFERENCIA_6_9"));
        parametros.setPreseleccionAnterioresNuncaInscritas(obtenerPropiedad(
                "V2_PRESELECCION_ANTERIORES_NUNCA_INSCRITAS", "PRIORIDAD_REGULARIZACION"));
        parametros.setDocumentoRespaldoDecisionesPendientes(obtenerPropiedad("V2_DECISIONES_PENDIENTES_DOCUMENTO", DOCUMENTO_DECISIONES_PENDIENTES));
        parametros.setVigenciaDecisionesPendientes(obtenerPropiedad("V2_DECISIONES_PENDIENTES_VIGENCIA", VIGENCIA_DECISIONES_PENDIENTES));
        parametros.setPeriodoComunicadoInstitucional(obtenerPropiedad("V2_COMUNICADO_INSTITUCIONAL_PERIODO", PERIODO_COMUNICADO_INSTITUCIONAL));
        parametros.setTextoComunicadoInstitucional(obtenerPropiedad("V2_COMUNICADO_INSTITUCIONAL_TEXTO", TEXTO_COMUNICADO_INSTITUCIONAL));
        parametros.setReferenciaComunicadoInstitucional(obtenerPropiedad("V2_COMUNICADO_INSTITUCIONAL_REFERENCIA", REFERENCIA_COMUNICADO_INSTITUCIONAL));
        parametros.setVigenciaComunicadoInstitucional(obtenerPropiedad("V2_COMUNICADO_INSTITUCIONAL_VIGENCIA", "2027-1"));
        parametros.setTratamientoG1ActaAbierta(obtenerPropiedad("V2_G1_ACTA_ABIERTA", "EN_CURSO_HASTA_CIERRE_ACTA"));
        parametros.setTratamientoG2ActaCerrada(obtenerPropiedad("V2_G2_ACTA_CERRADA", "ACTA_CERRADA_RESULTADO_DEFINITIVO"));
        parametros.setDocumentoRespaldoG1G2(obtenerPropiedad("V2_G1_G2_DOCUMENTO", DOCUMENTO_SUPUESTOS_G1_G2));
        parametros.setVigenciaG1G2(obtenerPropiedad("V2_G1_G2_VIGENCIA", VIGENCIA_SUPUESTOS_G1_G2));
        parametros.setCalendarioConfirmacionAjusteB2(obtenerPropiedad("V2_G3_CONFIRMACION_AJUSTE_B2", ""));
        parametros.setDocumentoRespaldoG3(obtenerPropiedad("V2_G3_DOCUMENTO", "Calendario institucional B2 pendiente de fuente confirmada"));
        parametros.setVigenciaG3(obtenerPropiedad("V2_G3_VIGENCIA", ""));
        configuracion.setParametrosCurriculares(parametros);
        return configuracion;
    }

    private String obtenerPropiedad(String nombre, String valorPredeterminado) {
        String valor = System.getProperty(nombre);
        return valor == null || valor.trim().isEmpty() ? valorPredeterminado : valor.trim();
    }

    private Boolean obtenerBooleano(String nombre, Boolean valorPredeterminado) {
        String valor = System.getProperty(nombre);
        return valor == null || valor.trim().isEmpty() ? valorPredeterminado : Boolean.valueOf(valor.trim());
    }

    private Integer obtenerEntero(String nombre, Integer valorPredeterminado) {
        String valor = System.getProperty(nombre);
        if (valor == null || valor.trim().isEmpty()) return valorPredeterminado;
        try {
            return Integer.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return valorPredeterminado;
        }
    }
}
