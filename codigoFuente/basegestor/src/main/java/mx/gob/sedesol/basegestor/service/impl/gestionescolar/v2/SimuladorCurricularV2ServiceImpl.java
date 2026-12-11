package mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.AvisoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoAvisoEvaluacionCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaMaximaCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.utils.InscripcionUtils;
import mx.gob.sedesol.basegestor.commons.utils.InscripcionException;
import mx.gob.sedesol.basegestor.service.gestionescolar.AsistenteInscripcionService;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ContextoEvaluacionCurricularV2Adapter;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.EvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.SimuladorCurricularV2Service;

@Service("simuladorCurricularV2Service")
public class SimuladorCurricularV2ServiceImpl implements SimuladorCurricularV2Service {
    private static final Logger LOGGER = Logger.getLogger(SimuladorCurricularV2ServiceImpl.class);

    @Autowired private AsistenteInscripcionService asistenteInscripcionService;
    @Autowired private ContextoEvaluacionCurricularV2Adapter adaptador;
    @Autowired private EvaluacionCurricularV2Service evaluador;

    @Override @Transactional(readOnly = true)
    public ResultadoSimulacionDTO simularSombra(Long idPersona, List<Long> idsSeleccionados) throws InscripcionException {
        LOGGER.info("[SIMULADOR_V2] Inicio de simulacion curricular");
        AsistenteInscripcionContextoDTO fuente = asistenteInscripcionService.obtenerContextoAsistido(idPersona);
        if (fuente == null) throw new InscripcionException("No existe contexto SIGIE para simular.");
        ContextoEvaluacionCurricularV2DTO contexto = adaptador.construirDesdeAsistente(fuente);
        List<Long> seleccionados = idsSeleccionados == null ? Collections.<Long>emptyList()
                : new ArrayList<Long>(new LinkedHashSet<Long>(idsSeleccionados));
        // La selección sólo viaja como candidata para la evaluación sombra.
        contexto.setIdsUnidadesPretendidas(seleccionados);
        LOGGER.info("[SIMULADOR_V2] Evaluando reglas curriculares");
        ResultadoEvaluacionCurricularV2DTO evaluacion = evaluador.evaluarSombra(contexto);
        if (evaluacion == null) {
            LOGGER.warn("[SIMULADOR_V2] No fue posible obtener el resultado de la evaluacion curricular");
        } else {
            LOGGER.info("[SIMULADOR_V2] Resultado de evaluacion curricular obtenido correctamente");
        }
        ResultadoSimulacionDTO resultado = new ResultadoSimulacionDTO();
        resultado.setUnidadesSeleccionadas(seleccionados); resultado.setEvaluacionCurricularV2(evaluacion);
        List<UnidadDecisionInscripcionDTO> seleccion = obtenerSeleccion(fuente, seleccionados);
        for (UnidadDecisionInscripcionDTO unidad : seleccion) {
            resultado.setTotalMaterias(Integer.valueOf(resultado.getTotalMaterias() == null ? 1 : resultado.getTotalMaterias().intValue() + 1));
            resultado.setTotalCreditos(Integer.valueOf((resultado.getTotalCreditos() == null ? 0 : resultado.getTotalCreditos().intValue()) + (unidad.getCreditos() == null ? 0 : unidad.getCreditos().intValue())));
        }
        agregarRestricciones(evaluacion, seleccion, resultado);
        aplicarCargaV2(evaluacion, seleccionados.size(), resultado);
        aplicarValidacionesComplementarias(fuente, seleccion, seleccionados, resultado);
        agregarAvisosDeEvaluacion(evaluacion, resultado);
        resultado.setValida(Boolean.valueOf(resultado.getMotivos().isEmpty()));
        resultado.setMensajeGeneral(Boolean.TRUE.equals(resultado.getValida())
                ? "Escenario académico válido."
                : "Escenario restringido por reglas académicas y validaciones complementarias del simulador.");
        resultado.setImpactoSiguientePeriodo("Resultado académico hipotético; no modifica inscripción, oferta ni selección.");
        registrarResumenAplicacion(evaluacion, seleccionados.size(), resultado);
        LOGGER.info("[SIMULADOR_V2] Simulacion finalizada");
        return resultado;
    }

    /** Los avisos de consulta no se convierten en restricciones de la selección. */
    private void agregarAvisosDeEvaluacion(ResultadoEvaluacionCurricularV2DTO evaluacion,
            ResultadoSimulacionDTO resultado) {
        if (evaluacion == null || evaluacion.getAvisos() == null) return;
        for (AvisoEvaluacionCurricularV2DTO aviso : evaluacion.getAvisos()) {
            if (aviso != null && aviso.getCodigo() == CodigoAvisoEvaluacionCurricularV2.AVISO_COMUNICADO_2027_1
                    && aviso.getTexto() != null && !resultado.getAdvertencias().contains(aviso.getTexto())) {
                resultado.getAdvertencias().add(aviso.getTexto());
            }
        }
    }

    private List<UnidadDecisionInscripcionDTO> obtenerSeleccion(AsistenteInscripcionContextoDTO fuente,
            List<Long> seleccionados) {
        List<UnidadDecisionInscripcionDTO> seleccion = new ArrayList<UnidadDecisionInscripcionDTO>();
        if (fuente == null || fuente.getUnidades() == null) return seleccion;
        for (UnidadDecisionInscripcionDTO unidad : fuente.getUnidades()) {
            if (unidad != null && unidad.getUdId() != null && seleccionados.contains(unidad.getUdId())) seleccion.add(unidad);
        }
        return seleccion;
    }

    private void aplicarCargaV2(ResultadoEvaluacionCurricularV2DTO evaluacion,
            int cargaSeleccionada, ResultadoSimulacionDTO resultado) {
        boolean incluyePendientePorSeriacion = incluyePendientePorSeriacion(evaluacion);
        String reglaCarga = incluyePendientePorSeriacion ? "RN_4_3" : "RN_4_2";
        String referenciaRegla = incluyePendientePorSeriacion ? "RN-4.3" : "RN-4.2";
        Integer minima = obtenerCargaMinimaV2(evaluacion);
        if (minima != null && cargaSeleccionada < minima.intValue()) {
            resultado.getMotivos().add(new MotivoDecisionDTO(incluyePendientePorSeriacion ? "RN_4_3" : "RN_4_1", "ALTA",
                    "Carga mínima no cubierta", "Seleccionaste " + cargaSeleccionada + " UD; el mínimo "
                    + textoSituacionCarga(evaluacion) + "es " + minima + " ("
                    + (incluyePendientePorSeriacion ? "RN 4.3" : "RN 4.1") + ").",
                    "Agrega UD habilitadas hasta cumplir la carga mínima aplicable.", Boolean.TRUE));
        }
        Integer maxima = obtenerCargaMaximaV2(evaluacion);
        if (maxima == null) {
            resultado.getMotivos().add(new MotivoDecisionDTO(reglaCarga, "ALTA",
                    "Carga máxima en revisión", detalleCargaMaximaNoDeterminada(evaluacion),
                    "Verifica el historial académico y vuelve a consultar antes de definir tu carga.", Boolean.TRUE));
        } else if (cargaSeleccionada > maxima.intValue()) {
            resultado.getMotivos().add(new MotivoDecisionDTO(reglaCarga, "ALTA",
                    "Carga máxima excedida", "Seleccionaste " + cargaSeleccionada + " UD; el máximo "
                    + textoSituacionCarga(evaluacion) + "es " + maxima + " (" + referenciaRegla.replace('-', ' ') + ").",
                    "Reduce la selección conforme a " + referenciaRegla + ".", Boolean.TRUE));
        }
    }

    private String textoSituacionCarga(ResultadoEvaluacionCurricularV2DTO evaluacion) {
        String situacion = evaluacion == null ? null : evaluacion.getSituacionAcademicaCalculada();
        if (situacion == null && evaluacion != null) situacion = evaluacion.getSituacionAcademica();
        if ("IRREGULAR".equals(situacion)) return "con situación irregular ";
        if ("REGULAR".equals(situacion)) return "con situación regular ";
        return "aplicable ";
    }

    /** RN-4.3 aplica cuando la selección incluye una subsecuente interbloque. */
    private boolean incluyePendientePorSeriacion(ResultadoEvaluacionCurricularV2DTO evaluacion) {
        if (evaluacion == null || evaluacion.getDecisiones() == null) return false;
        for (DecisionUnidadCurricularV2DTO decision : evaluacion.getDecisiones()) {
            if (decision != null && "PENDIENTE_POR_SERIACION".equals(decision.getEstadoOperativoInterbloque())) {
                return true;
            }
        }
        return false;
    }

    private Integer obtenerCargaMinimaV2(ResultadoEvaluacionCurricularV2DTO evaluacion) {
        return evaluacion == null || evaluacion.getEvaluacionCargaAcademica() == null ? null
                : evaluacion.getEvaluacionCargaAcademica().getCargaMinimaNormativa();
    }

    /**
     * Conserva validaciones de composición de escenario que no forman parte del
     * contrato académico V2. Son complementarias y nunca sustituyen V2.
     */
    private void aplicarValidacionesComplementarias(AsistenteInscripcionContextoDTO fuente,
            List<UnidadDecisionInscripcionDTO> seleccion, List<Long> seleccionados,
            ResultadoSimulacionDTO resultado) {
        mx.gob.sedesol.basegestor.service.impl.gestionescolar.ReglaOptativasRn711.validar(fuente, seleccion, resultado);
        // RN 6.1.2 d y b con la carga elegida (misma regla que la validación final).
        mx.gob.sedesol.basegestor.service.impl.gestionescolar.ReglaAvanceCondicionadoRn612.validar(fuente, seleccionados, resultado);
        advertirPrioritariasOmitidas(fuente, seleccionados, resultado);
    }

    private void validarOptativasComplementarias(List<UnidadDecisionInscripcionDTO> seleccion,
            ResultadoSimulacionDTO resultado) {
        Map<String, Integer> porBloque = new LinkedHashMap<String, Integer>();
        Map<String, Integer> porClave = new LinkedHashMap<String, Integer>();
        for (UnidadDecisionInscripcionDTO unidad : seleccion) {
            if (unidad == null || unidad.getTipoUd() == null
                    || !InscripcionUtils.esMateriaOptativa(unidad.getTipoUd())) continue;
            String bloque = String.valueOf(unidad.getSemestre()) + "-" + String.valueOf(unidad.getBloque());
            porBloque.put(bloque, Integer.valueOf((porBloque.containsKey(bloque) ? porBloque.get(bloque).intValue() : 0) + 1));
            if (unidad.getClave() != null) {
                String clave = unidad.getClave();
                porClave.put(clave, Integer.valueOf((porClave.containsKey(clave) ? porClave.get(clave).intValue() : 0) + 1));
            }
        }
        for (Map.Entry<String, Integer> entrada : porBloque.entrySet()) if (entrada.getValue().intValue() > 1) {
            resultado.getMotivos().add(new MotivoDecisionDTO("OPTATIVA_DUPLICADA_EN_BLOQUE", "ALTA",
                    "UD optativa duplicada en bloque", "Validación complementaria: sólo se permite una UD optativa por bloque/semestre; "
                    + entrada.getKey() + " contiene " + entrada.getValue() + ". Clave: "
                    + clavesOptativasEnBloque(seleccion, entrada.getKey()) + ".",
                    "Deja una sola UD optativa en ese bloque.", Boolean.TRUE));
        }
        for (Map.Entry<String, Integer> entrada : porClave.entrySet()) if (entrada.getValue().intValue() > 1) {
            resultado.getMotivos().add(new MotivoDecisionDTO("OPTATIVA_MISMA_CLAVE", "ALTA",
                    "UD optativa repetida", "Validación complementaria: la UD optativa " + entrada.getKey()
                    + " fue seleccionada " + entrada.getValue() + " veces. Clave: " + entrada.getKey() + ".",
                    "Sustituye las repeticiones por otra UD válida.", Boolean.TRUE));
        }
    }

    private String clavesOptativasEnBloque(List<UnidadDecisionInscripcionDTO> seleccion, String bloqueObjetivo) {
        Set<String> claves = new LinkedHashSet<String>();
        for (UnidadDecisionInscripcionDTO unidad : seleccion) {
            if (unidad == null || unidad.getTipoUd() == null
                    || !InscripcionUtils.esMateriaOptativa(unidad.getTipoUd())) continue;
            String bloque = String.valueOf(unidad.getSemestre()) + "-" + String.valueOf(unidad.getBloque());
            if (bloqueObjetivo.equals(bloque)) claves.add(claveVisible(unidad));
        }
        return unirClaves(claves);
    }

    private void advertirPrioritariasOmitidas(AsistenteInscripcionContextoDTO fuente,
            List<Long> seleccionados, ResultadoSimulacionDTO resultado) {
        if (fuente == null || fuente.getUnidades() == null) return;
        resultado.getAdvertencias().addAll(
                mx.gob.sedesol.basegestor.service.impl.gestionescolar.ReglaOptativasRn711.advertirPrioritariasOmitidas(
                        fuente.getUnidades(), seleccionados));
    }

    private Integer obtenerCargaMaximaV2(ResultadoEvaluacionCurricularV2DTO evaluacion) {
        EvaluacionCargaMaximaCurricularV2DTO carga = evaluacion == null ? null : evaluacion.getEvaluacionCargaMaxima();
        return carga != null && carga.getCargaMaximaNormativa() != null
                ? carga.getCargaMaximaNormativa() : evaluacion == null ? null : evaluacion.getCargaMaximaFuturaSombra();
    }

    private void registrarResumenAplicacion(ResultadoEvaluacionCurricularV2DTO evaluacion,
            int cargaSeleccionada, ResultadoSimulacionDTO resultado) {
        String situacion = evaluacion == null ? "NO_DETERMINADA" : evaluacion.getSituacionAcademicaCalculada();
        if (situacion == null && evaluacion != null) situacion = evaluacion.getSituacionAcademica();
        LOGGER.info("[SIMULADOR_V2] Resultado aplicado al simulador - situacion=" + situacion
                + " - cargaMaxima=" + obtenerCargaMaximaV2(evaluacion) + " - cargaSeleccionada="
                + cargaSeleccionada + " - seleccionValida=" + resultado.getValida());
        if (!Boolean.TRUE.equals(resultado.getValida())) {
            Set<String> codigos = new LinkedHashSet<String>();
            for (MotivoDecisionDTO motivo : resultado.getMotivos()) if (motivo != null && motivo.getCodigo() != null) codigos.add(motivo.getCodigo());
            LOGGER.info("[SIMULADOR_V2] Seleccion restringida - motivos=" + codigos);
        }
    }

    private String detalleCargaMaximaNoDeterminada(ResultadoEvaluacionCurricularV2DTO evaluacion) {
        String situacion = evaluacion == null ? null : evaluacion.getSituacionAcademicaCalculada();
        if (situacion == null && evaluacion != null) situacion = evaluacion.getSituacionAcademica();
        if ("NO_DETERMINADA".equals(situacion)) {
            return "No fue posible clasificar tu situación académica con la información disponible; por ello aún no se puede determinar la carga máxima aplicable.";
        }
        return "No fue posible determinar la carga máxima aplicable con la información disponible.";
    }

    /** Agrupa causas por código sin alterar las decisiones por UD del resultado V2 adjunto. */
    private void agregarRestricciones(ResultadoEvaluacionCurricularV2DTO evaluacion,
            List<UnidadDecisionInscripcionDTO> seleccion,
            ResultadoSimulacionDTO resultado) {
        if (evaluacion == null || evaluacion.getDecisiones() == null || seleccion == null) return;
        Map<Long, String> clavesPorUd = new LinkedHashMap<Long, String>();
        for (UnidadDecisionInscripcionDTO unidad : seleccion) {
            if (unidad != null && unidad.getUdId() != null) {
                clavesPorUd.put(unidad.getUdId(), claveVisible(unidad));
            }
        }
        Map<String, Set<String>> clavesPorMotivo = new LinkedHashMap<String, Set<String>>();
        for (DecisionUnidadCurricularV2DTO decision : evaluacion.getDecisiones()) {
            if (decision == null || decision.getIdPrograma() == null || !clavesPorUd.containsKey(decision.getIdPrograma())
                    || Boolean.TRUE.equals(decision.getHabilitada())) continue;
            if (decision.getMotivos() == null || decision.getMotivos().isEmpty()) {
                acumularMotivo(clavesPorMotivo, "RESTRICCION_CURRICULAR", clavesPorUd.get(decision.getIdPrograma()));
            } else for (Object motivo : decision.getMotivos()) {
                // RN 7.1 (máximo de dos nuevas, una por bloque; d; e) la valida ReglaOptativasRn711 con
                // la selección completa; el motivo por UD del motor la duplicaría con otro texto.
                if (MOTIVOS_OPTATIVAS_REGLA_COMUN.contains(String.valueOf(motivo))) continue;
                acumularMotivo(clavesPorMotivo, String.valueOf(motivo), clavesPorUd.get(decision.getIdPrograma()));
            }
        }
        for (Map.Entry<String, Set<String>> motivo : clavesPorMotivo.entrySet()) {
            resultado.getMotivos().add(new MotivoDecisionDTO(motivo.getKey(), "ALTA",
                    tituloRestriccion(motivo.getKey()), detalleRestriccion(motivo.getKey(), motivo.getValue()),
                    recomendacionRestriccion(motivo.getKey()), Boolean.TRUE));
        }
    }

    private String claveVisible(UnidadDecisionInscripcionDTO unidad) {
        return unidad.getClave() == null || unidad.getClave().trim().isEmpty()
                ? "Clave no disponible" : unidad.getClave().trim();
    }

    private void acumularMotivo(Map<String, Set<String>> motivos, String codigo, String clave) {
        Set<String> claves = motivos.get(codigo);
        if (claves == null) {
            claves = new LinkedHashSet<String>();
            motivos.put(codigo, claves);
        }
        claves.add(clave == null ? "Clave no disponible" : clave);
    }

    private static final Set<String> MOTIVOS_OPTATIVAS_REGLA_COMUN = new LinkedHashSet<String>(java.util.Arrays.asList(
            "OPTATIVA_LIMITE_SELECCION", "OPTATIVA_SEMESTRE_REFERENCIA_PRIMERO", "OPTATIVA_OTRO_SEMESTRE_SOLO_REGULAR"));

    /** Título propio de cada motivo V2 que puede restringir una UD seleccionada. */
    private static final Map<String, String> TITULOS_RESTRICCION = new LinkedHashMap<String, String>();
    static {
        TITULOS_RESTRICCION.put("REZAGO_SEVERO", "Solo regularización (RN 6.4)");
        TITULOS_RESTRICCION.put("REZAGO_SEVERO_SOLO_REGULARIZACION", "Solo regularización (RN 6.4)");
        TITULOS_RESTRICCION.put("BAJA_PARCIAL", "Pendiente por baja parcial");
        TITULOS_RESTRICCION.put("LIMITE_INTENTOS", "Oportunidades agotadas");
        TITULOS_RESTRICCION.put("LIMITE_MEJORA_PROMEDIO", "Límite de mejora de promedio");
        TITULOS_RESTRICCION.put("SIN_CUPO", "Sin cupo");
        TITULOS_RESTRICCION.put("SANCION_IMPEDIMENTO", "Impedimento vigente");
        TITULOS_RESTRICCION.put("MEDIDA_ADMINISTRATIVA_VIGENTE", "Medida administrativa vigente");
        TITULOS_RESTRICCION.put("EGRESO_INICIADO", "Egreso iniciado");
        TITULOS_RESTRICCION.put("ESTUDIANTE_NO_ACTIVO", "Estatus no activo");
        TITULOS_RESTRICCION.put("BAJA_TEMPORAL", "Baja temporal vigente");
        TITULOS_RESTRICCION.put("BAJA_ADMINISTRATIVA_SEGUN_RESOLUCION", "Baja administrativa");
        TITULOS_RESTRICCION.put("INACTIVIDAD", "Inactividad registrada");
        TITULOS_RESTRICCION.put("AVANCE_CREDITOS_INSUFICIENTE", "Avance de créditos insuficiente");
        TITULOS_RESTRICCION.put("REQUISITO_CURRICULAR_PENDIENTE", "Requisito curricular pendiente");
        TITULOS_RESTRICCION.put("PRESELECCION_CONDICIONADA_INTERBLOQUE", "Seriación interbloque");
        TITULOS_RESTRICCION.put("OPTATIVA_REQUERIDA_SIN_SUSTITUCION", "Optativa requerida (RN 7.1)");
        TITULOS_RESTRICCION.put("PENDIENTE_NO_CURSADA", "Pendiente de una ruta previa");
        TITULOS_RESTRICCION.put("RUTA_REGULARIZACION_NUNCA_INSCRITA", "Ruta de regularización");
        TITULOS_RESTRICCION.put("NO_APLICA_RN_PE2024_2027", "Reglas no aplicables");
    }

    /** Texto propio de cada motivo V2 que puede restringir una UD seleccionada. */
    private static final Map<String, String> DETALLES_RESTRICCION = new LinkedHashMap<String, String>();
    static {
        DETALLES_RESTRICCION.put("REZAGO_SEVERO", "Con 4 o más UD reprobadas solo puedes inscribir UD de regularización (RN 6.4); no procede {ud}.");
        DETALLES_RESTRICCION.put("REZAGO_SEVERO_SOLO_REGULARIZACION", "Con 4 o más UD reprobadas solo puedes inscribir UD de regularización (RN 6.4); no procede {ud}.");
        DETALLES_RESTRICCION.put("BAJA_PARCIAL", "La selección incluye {ud} con baja parcial pendiente de regularizar.");
        DETALLES_RESTRICCION.put("LIMITE_INTENTOS", "Se agotaron las oportunidades de inscripción de {ud}.");
        DETALLES_RESTRICCION.put("LIMITE_MEJORA_PROMEDIO", "Se alcanzó el límite de inscripciones para mejorar promedio en {ud}.");
        DETALLES_RESTRICCION.put("SIN_CUPO", "No hay cupo disponible para {ud}.");
        DETALLES_RESTRICCION.put("SANCION_IMPEDIMENTO", "Una sanción o impedimento vigente no permite inscribir {ud}.");
        DETALLES_RESTRICCION.put("MEDIDA_ADMINISTRATIVA_VIGENTE", "Una medida administrativa vigente no permite inscribir {ud}.");
        DETALLES_RESTRICCION.put("EGRESO_INICIADO", "El proceso de egreso ya inició; no procede inscribir {ud}.");
        DETALLES_RESTRICCION.put("ESTUDIANTE_NO_ACTIVO", "El estatus actual no permite inscribir {ud}.");
        DETALLES_RESTRICCION.put("BAJA_TEMPORAL", "La baja temporal vigente no permite inscribir {ud}.");
        DETALLES_RESTRICCION.put("BAJA_ADMINISTRATIVA_SEGUN_RESOLUCION", "La baja administrativa registrada no permite inscribir {ud}.");
        DETALLES_RESTRICCION.put("INACTIVIDAD", "La inactividad registrada debe atenderse antes de inscribir {ud}.");
        DETALLES_RESTRICCION.put("AVANCE_CREDITOS_INSUFICIENTE", "Aún no se cubre el avance de créditos requerido para {ud}.");
        DETALLES_RESTRICCION.put("REQUISITO_CURRICULAR_PENDIENTE", "Falta cubrir un requisito curricular para {ud}.");
        DETALLES_RESTRICCION.put("PRESELECCION_CONDICIONADA_INTERBLOQUE", "La selección incluye {ud} que depende de la UD antecedente del bloque anterior (seriación interbloque).");
        DETALLES_RESTRICCION.put("OPTATIVA_LIMITE_SELECCION", "Se rebasa el máximo de dos optativas nuevas por periodo, una por bloque (RN 7.1), con {ud}.");
        DETALLES_RESTRICCION.put("OPTATIVA_SEMESTRE_REFERENCIA_PRIMERO", "Primero debes elegir las optativas disponibles de tu semestre de referencia (RN 7.1 d); no procede {ud}.");
        DETALLES_RESTRICCION.put("OPTATIVA_OTRO_SEMESTRE_SOLO_REGULAR", "Las optativas de otros semestres solo proceden con situación regular o desde 5.º con 1 a 3 adeudos (RN 7.1 e); no procede {ud}.");
        DETALLES_RESTRICCION.put("OPTATIVA_REQUERIDA_SIN_SUSTITUCION", "Una optativa requerida reprobada no puede sustituirse por otra (RN 7.1); no procede {ud}.");
        DETALLES_RESTRICCION.put("PENDIENTE_NO_CURSADA", "La selección incluye {ud} pendiente de una ruta previa que debe atenderse primero.");
        DETALLES_RESTRICCION.put("RUTA_REGULARIZACION_NUNCA_INSCRITA", "La selección incluye {ud} que corresponde a la ruta de regularización de UD nunca inscritas.");
        DETALLES_RESTRICCION.put("NO_APLICA_RN_PE2024_2027", "Las reglas de PE2024/PE2027 no aplican a {ud}.");
    }

    private String tituloRestriccion(String codigo) {
        if ("DATOS_INSUFICIENTES".equals(codigo)) return "Información curricular pendiente de validación";
        if (codigo != null && codigo.contains("SERIACION")) return "Prerequisito pendiente";
        if ("SIN_OFERTA".equals(codigo)) return "UD sin oferta en el periodo";
        if ("REPROBACION_ACUMULADA".equals(codigo)) return "UD pendiente de regularizar";
        if (TITULOS_RESTRICCION.containsKey(codigo)) return TITULOS_RESTRICCION.get(codigo);
        return "Restricción curricular";
    }

    private String detalleRestriccion(String codigo, Set<String> claves) {
        int cantidad = claves == null ? 0 : claves.size();
        String unidades = cantidad == 1 ? "la UD seleccionada" : "las UD seleccionadas";
        String identificacion = " Clave" + (cantidad == 1 ? ": " : "s: ")
                + (claves == null || claves.isEmpty() ? "no disponible" : unirClaves(claves)) + ".";
        if ("DATOS_INSUFICIENTES".equals(codigo)) {
            return "No fue posible confirmar la información curricular necesaria para evaluar " + unidades + "." + identificacion;
        }
        if (codigo != null && codigo.contains("SERIACION")) {
            return "Existe un prerrequisito pendiente para " + unidades + "." + identificacion;
        }
        if ("SIN_OFERTA".equals(codigo)) return "No hay oferta disponible para " + unidades + "." + identificacion;
        if ("REPROBACION_ACUMULADA".equals(codigo)) return "La selección incluye " + unidades + " que requiere regularización." + identificacion;
        String especifico = DETALLES_RESTRICCION.get(codigo);
        if (especifico != null) return especifico.replace("{ud}", unidades) + identificacion;
        return "La selección incluye " + unidades + " con una restricción curricular (" + codigo + ")." + identificacion;
    }

    private String unirClaves(Set<String> claves) {
        StringBuilder texto = new StringBuilder();
        for (String clave : claves) {
            if (texto.length() > 0) texto.append(", ");
            texto.append(clave);
        }
        return texto.toString();
    }

    private String recomendacionRestriccion(String codigo) {
        if ("DATOS_INSUFICIENTES".equals(codigo)) {
            return "Verifica el historial académico, la oferta y los datos de la UD antes de continuar.";
        }
        if (codigo != null && codigo.contains("SERIACION")) return "Acredita primero el prerrequisito correspondiente.";
        if ("SIN_OFERTA".equals(codigo)) return "Consulta si la UD será ofertada en otro periodo.";
        if ("REPROBACION_ACUMULADA".equals(codigo)) return "Prioriza la regularización de la UD.";
        return "Revisa el detalle curricular de las UD seleccionadas.";
    }
}
