package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import java.io.Serializable;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.Set;
import java.time.LocalDateTime;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoAcademicoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoFuenteConsultaAsistente;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoSeriacionUnidadDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MetadatosConsultaAsistenteDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ProyeccionSiguientePeriodoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionBajasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasCursadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasReprobadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MallaAlumnoProgramaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.RelacionSeriacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.SustitucionOptativaAdicionalDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestion.aprendizaje.EventoConstanciaDTO;
import mx.gob.sedesol.basegestor.commons.dto.inscripcion.InscripcionPreviaMateriasDTO;
import mx.gob.sedesol.basegestor.commons.dto.planesyprogramas.FichaDescProgramaDTO;
import mx.gob.sedesol.basegestor.commons.dto.planesyprogramas.MallaCurricularDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoReglaCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.AvisoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoAvisoEvaluacionCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.TrazaReglaAplicadaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.PeriodoTrayectoriaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionIntentosUnidadV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoDecisionUnidadCurricularV2;
import mx.gob.sedesol.basegestor.commons.utils.InscripcionException;
import mx.gob.sedesol.basegestor.commons.utils.ObjectUtils;
import mx.gob.sedesol.basegestor.commons.utils.ObjetoCurricularEnum;
import mx.gob.sedesol.basegestor.service.gestionescolar.AsistenteInscripcionService;
import mx.gob.sedesol.basegestor.service.gestionescolar.GrupoParticipanteService;
import mx.gob.sedesol.basegestor.service.gestionescolar.InscripcionService;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.AsistenteCurricularV2Facade;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.SimuladorCurricularV2Service;
import mx.gob.sedesol.basegestor.service.impl.planesyprogramas.FECServiceFacade;
import mx.gob.sedesol.basegestor.service.inscripcion.InscripcionPreviaMateriasService;
import mx.gob.sedesol.gestorweb.beans.acceso.BaseBean;
import mx.gob.sedesol.gestorweb.commons.utils.IdentidadCurricularV2Util;
import mx.gob.sedesol.gestorweb.commons.utils.NavegacionCurricularUtil;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.TrayectoriaAcademicaContextoBean;

@ManagedBean
@ViewScoped
public class TablaCurricularAsistidaBean extends BaseBean {

    private static final long serialVersionUID = 1L;
    private static final int MINIMO_OPTATIVAS_REQUERIDAS_PROGRAMA = 8;
    private static final int MAXIMO_RECURSAMIENTOS_POR_UD = 2;
    private static final int MAXIMO_OPORTUNIDADES_ACREDITACION_POR_UD = 3;
    private static final double CALIFICACION_BAJA_AUTORIZADA = 666d;
    private static final Logger logger = Logger.getLogger(TablaCurricularAsistidaBean.class);
    private static final AsistenteCurricularV2ResultadoAdapter ADAPTADOR_RESULTADO_V2 = new AsistenteCurricularV2ResultadoAdapter();
    private static final String SESION_PRESELECCION_INSCRIPCION = "preseleccionInscripcionAsistente";

    @ManagedProperty(value = "#{asistenteInscripcionServiceImpl}")
    private AsistenteInscripcionService asistenteInscripcionService;

    @ManagedProperty(value = "#{fecServiceFacade}")
    private FECServiceFacade fecServiceFacade;

    @ManagedProperty(value = "#{inscripcionService}")
    private InscripcionService inscripcionService;

    @ManagedProperty(value = "#{inscripcionPreviaMateriasService}")
    private InscripcionPreviaMateriasService inscripcionPreviaMateriasService;

    @ManagedProperty(value = "#{grupoParticipanteService}")
    private GrupoParticipanteService grupoParticipanteService;

    @ManagedProperty(value = "#{trayectoriaAcademicaContextoBean}")
    private TrayectoriaAcademicaContextoBean trayectoriaAcademicaContextoBean;

    @ManagedProperty(value = "#{asistenteCurricularV2Facade}")
    private AsistenteCurricularV2Facade asistenteCurricularV2Facade;

    @ManagedProperty(value = "#{simuladorCurricularV2Service}")
    private SimuladorCurricularV2Service simuladorCurricularV2Service;

    private AsistenteInscripcionContextoDTO contexto;
    private ResultadoEvaluacionCurricularV2DTO resultadoEvaluacionV2;
    private AsistenteCurricularViewModelDTO orientacionPE2027;
    private Map<Long, DecisionUnidadCurricularV2DTO> decisionesV2PorPrograma = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
    private List<SemestreAsistidoDTO> semestres;
    private String mensajeError;
    private ResultadoSimulacionDTO resultadoSimulacion;
    private Long idPersonaObjetivo;
    private boolean vistaGestor;
    private String nombrePersonaObjetivo;
    private String matriculaPersonaObjetivo;
    private String accionPanelSeleccionada;
    private String respuestaAccionPanel;
    private String preguntaOrientacionSeleccionada;
    private String respuestaPreguntaOrientacion;
    private CreditosResumenMallaDTO creditosResumenMalla;
    private List<InscripcionPreviaMateriasDTO> inscripcionesActualesResumen;
    private Map<String, List<EventoConstanciaDTO>> eventosHistorialPorClave;
    private Map<String, OportunidadAcreditacionDTO> oportunidadesAcreditacionPrioritarias;
    /**
     * La tarjeta de recursamiento se basa en el historial por idPrograma y la
     * inscripción vigente, no en el agregado de reprobaciones del contexto V2.
     */
    private Map<String, AntecedenteRecursamientoDTO> antecedentesRecursamientoPrioritarios;
    /** Selección transitoria de resultados hipotéticos de la pestaña Expectativa. */
    private List<ExpectativaUnidadDTO> unidadesExpectativaLogro;
    private ProyeccionSiguientePeriodoDTO expectativaLogro;
    /** Sólo una interacción explícita permite que Proyección use una hipótesis de Expectativa. */
    private boolean expectativaHipotesisSeleccionada;
    /** Vista interna de la pestaña Simulador: selección o revisión final. */
    private boolean mostrarRevisionSeleccion;
    /** Pestaña que debe conservarse tras una actualización AJAX del formulario. */
    private int indicePestanaActiva;
    /** Aviso transitorio cuando RN-8.1 retira una subsecuente al desmarcar B1. */
    private String avisoSeleccionInterbloque;

    @PostConstruct
    public void init() {
        semestres = new ArrayList<SemestreAsistidoDTO>();
        inscripcionesActualesResumen = null;
        try {
            trayectoriaAcademicaContextoBean.validarUsuarioAutenticado(getUsuarioEnSession());
            if (trayectoriaAcademicaContextoBean.requiereSeleccionEstudianteGestor()) {
                NavegacionCurricularUtil.redirigirRelativo(
                        "/views/private/gestionAprendizaje/ExpedienteAlumnoBuscar.xhtml");
                return;
            }
            Long idPersona = trayectoriaAcademicaContextoBean.resolverIdPersonaObjetivo(idPersonaEnSesion());
            idPersonaObjetivo = idPersona;
            vistaGestor = trayectoriaAcademicaContextoBean.isVistaGestor();
            nombrePersonaObjetivo = trayectoriaAcademicaContextoBean.resolverNombreObjetivo(getUsuarioEnSession());
            matriculaPersonaObjetivo = trayectoriaAcademicaContextoBean.resolverMatriculaObjetivo(getUsuarioEnSession().getUsuario());
            contexto = asistenteInscripcionService.obtenerContextoAsistido(idPersona);
            cargarResultadoEvaluacionV2();
            construirSemestres();
            aplicarCondicionRn61Simulador();
			registrarResumenAplicacionV2();
            // D1: la orientación se deriva exclusivamente de resultadoEvaluacionV2.
            inicializarRespuestasContextuales();
        } catch (InscripcionException e) {
            logger.error("Error al obtener contexto asistido de inscripción.", e);
            mensajeError = e.getMessage();
        } catch (Exception e) {
            logger.error("Error inesperado al cargar la tabla curricular asistida.", e);
			mensajeError = "Ocurrió un error al cargar el asistente de inscripción y orientación educativa.";
        }
    }

    private void construirSemestres() {
        if (contexto == null || contexto.getUnidades() == null) {
            return;
        }

        List<UnidadDecisionInscripcionDTO> unidadesVisibles = filtrarUnidadesSimulador(contexto.getUnidades());
        Map<Integer, List<UnidadDecisionInscripcionDTO>> porSemestre = unidadesVisibles.stream()
                .sorted(Comparator
                        .comparing(UnidadDecisionInscripcionDTO::getSemestre, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(UnidadDecisionInscripcionDTO::getBloque, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(UnidadDecisionInscripcionDTO::getClave, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.groupingBy(
                        unidad -> unidad.getSemestre() != null ? unidad.getSemestre() : 0,
                        LinkedHashMap::new,
                        Collectors.toList()));

        for (Map.Entry<Integer, List<UnidadDecisionInscripcionDTO>> entry : porSemestre.entrySet()) {
            SemestreAsistidoDTO semestre = new SemestreAsistidoDTO();
            semestre.setNumero(entry.getKey());
            semestre.setTitulo(tituloSemestreMapa(entry.getKey()));
            semestre.setFilas(entry.getValue().stream()
                    .map(this::convertirAFila)
                    .collect(Collectors.toList()));
            semestres.add(semestre);
        }
        heredarTextosGemeloRegularizacion();
        inicializarSeleccionSugerida();
        actualizarSeleccionInterbloque();
    }

    /**
     * El gemelo B2 de una UD de regularización (misma clave) se elige al desmarcar B1:
     * conserva el detalle y la acción de la regularización, no los textos genéricos.
     */
    private void heredarTextosGemeloRegularizacion() {
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            FilaAsistidaDTO bloque1 = buscarDuplicadaBloque1(fila);
            if (bloque1 == null || !esFilaRegularizacionPropia(bloque1)) continue;
            fila.setMotivoPrincipal(bloque1.getMotivoPrincipal());
            fila.setAccionSugerida(bloque1.getAccionSugerida());
            fila.setRiesgoSiNoSeInscribe(bloque1.getRiesgoSiNoSeInscribe());
        }
    }

    private String tituloSemestreMapa(Integer semestre) {
        if (semestre == null || semestre.intValue() <= 0) {
            return "UD de semestre no determinado del mapa curricular";
        }
        String ordinal;
        switch (semestre.intValue()) {
        case 1: ordinal = "1.er"; break;
        case 2: ordinal = "2.º"; break;
        case 3: ordinal = "3.er"; break;
        default: ordinal = semestre + ".º";
        }
        return "UD de " + ordinal + " semestre del mapa curricular";
    }

    private void inicializarRespuestasContextuales() {
        List<String> acciones = getAccionesPanelContextual();
        if (!acciones.isEmpty()) {
            seleccionarAccionPanel(acciones.get(0));
        } else {
            accionPanelSeleccionada = "Resumen contextual";
            respuestaAccionPanel = construirRespuestaAccionPanel(accionPanelSeleccionada);
        }

        List<String> preguntas = getPreguntasRapidasOrientacion();
        if (!preguntas.isEmpty()) {
            seleccionarPreguntaOrientacion(preguntas.get(0));
        } else {
            preguntaOrientacionSeleccionada = getPreguntaPrincipalOrientacion();
            respuestaPreguntaOrientacion = construirRespuestaOrientacion(preguntaOrientacionSeleccionada);
        }
    }

    private List<UnidadDecisionInscripcionDTO> filtrarUnidadesSimulador(List<UnidadDecisionInscripcionDTO> unidades) {
        if (unidades == null || unidades.isEmpty()) {
            return new ArrayList<UnidadDecisionInscripcionDTO>();
        }
        // El Motor conserva las UD sin oferta para contar adeudos y aplicar
        // reglas. La tabla sólo ofrece al estudiante las UD del periodo que
        // realmente pueden seleccionarse en la simulación.
        return unidades.stream()
                .filter(unidad -> unidad != null)
                .filter(unidad -> Boolean.TRUE.equals(unidad.getOfertada()))
                .filter(unidad -> contexto == null || !Boolean.TRUE.equals(contexto.getInscripcionVigente())
                        || (!"ACREDITADA".equalsIgnoreCase(unidad.getEstatusHistorico())
                                && !"EN_CURSO".equalsIgnoreCase(unidad.getEstatusHistorico())
                                && !"EN CURSO".equalsIgnoreCase(unidad.getEstatusHistorico())
                                && !"EN_CURSO".equalsIgnoreCase(unidad.getEstatusPeriodo())
                                && !"EN CURSO".equalsIgnoreCase(unidad.getEstatusPeriodo())))
                .collect(Collectors.toList());
    }

    private FilaAsistidaDTO convertirAFila(UnidadDecisionInscripcionDTO unidad) {
        FilaAsistidaDTO fila = new FilaAsistidaDTO();
        fila.setSemestre(unidad.getSemestre());
        fila.setBloque(unidad.getBloque());
        fila.setEtiquetaBloque(construirEtiquetaBloque(unidad));
        fila.setUdId(unidad.getUdId());
        fila.setAsignatura(construirEtiquetaUnidad(unidad));
        fila.setTipo(unidad.getTipoUd());
        fila.setClave(unidad.getClave());
        fila.setCreditos(unidad.getCreditos());
        fila.setEstatusHistorico(unidad.getEstatusHistorico());
        fila.setEstatusPeriodo(unidad.getEstatusPeriodo());
        fila.setPrioridad(unidad.getPrioridad());
        fila.setAccionSugerida(unidad.getAccionSugerida());
        fila.setRiesgoSiNoSeInscribe(unidad.getRiesgoSiNoSeInscribe());
        fila.setOfertada(Boolean.TRUE.equals(unidad.getOfertada()));
        fila.setBloqueada(Boolean.TRUE.equals(unidad.getBloqueada()));
        fila.setSeleccionable(Boolean.TRUE.equals(unidad.getSeleccionable()));
        fila.setPrioritaria(Boolean.TRUE.equals(unidad.getPrioritaria()));
        fila.setRecomendada(Boolean.TRUE.equals(unidad.getRecomendada()));
        fila.setPreseleccionada(Boolean.TRUE.equals(unidad.getPreseleccionada()));
        fila.setOrdenPreseleccion(unidad.getOrdenPreseleccion());
        fila.setDesmarcable(!Boolean.FALSE.equals(unidad.getDesmarcable()));
        fila.setMotivoPrincipal(obtenerMotivoPrincipal(unidad));
        fila.setMotivos(obtenerMotivos(unidad));
        fila.setEstadoSeriacion(unidad.getEstadoSeriacion());
        if (unidad.getRequiere() != null && !unidad.getRequiere().isEmpty()) {
            RelacionSeriacionDTO antecedente = unidad.getRequiere().get(0);
            fila.setAntecedenteUdId(antecedente.getUdId());
            fila.setAntecedenteClave(antecedente.getClave());
            fila.setAntecedenteNombre(antecedente.getNombre());
        }
        aplicarDecisionV2(fila);
        aplicarPresentacionSeriacion(fila, unidad);
        return fila;
    }

    /** Mantiene la misma explicacion de seriacion que el contexto comun. */
    private void aplicarPresentacionSeriacion(FilaAsistidaDTO fila, UnidadDecisionInscripcionDTO unidad) {
        if (fila == null || unidad == null) return;
        EstadoSeriacionUnidadDTO estado = unidad.getEstadoSeriacion();
        if (estado == null || estado == EstadoSeriacionUnidadDTO.SIN_SERIACION) return;
        RelacionSeriacionDTO antecedente = unidad.getRequiere() == null || unidad.getRequiere().isEmpty()
                ? null : unidad.getRequiere().get(0);
        if (estado == EstadoSeriacionUnidadDTO.EN_REVISION || antecedente == null) {
            fila.setEstatusPeriodo("EN_REVISION");
            fila.setBloqueada(Boolean.TRUE);
            fila.setSeleccionable(Boolean.FALSE);
            fila.setRecomendada(Boolean.FALSE);
            fila.setMotivoPrincipal("No fue posible identificar la UD antecedente; requiere revisión.");
            return;
        }
        String etiqueta = valorTexto(antecedente.getClave(), "UD antecedente")
                + (StringUtils.isBlank(antecedente.getNombre()) ? "" : " - " + antecedente.getNombre());
        if (estado == EstadoSeriacionUnidadDTO.CONDICIONADA) {
            fila.setEstatusPeriodo("CONDICIONADA");
            fila.setBloqueada(Boolean.TRUE);
            fila.setSeleccionable(Boolean.FALSE);
            fila.setRecomendada(Boolean.FALSE);
            fila.setMotivoPrincipal("Requiere acreditar " + etiqueta + ".");
        } else if (estado == EstadoSeriacionUnidadDTO.SERIACION_CUMPLIDA) {
            fila.setEstatusPeriodo("RECOMENDADA");
            fila.setBloqueada(Boolean.FALSE);
            fila.setSeleccionable(Boolean.TRUE);
            fila.setRecomendada(Boolean.TRUE);
            fila.setMotivoPrincipal("Seriación cumplida: "
                    + valorTexto(antecedente.getClave(), "UD antecedente") + " acreditada.");
        } else if (estado == EstadoSeriacionUnidadDTO.PENDIENTE_POR_SERIACION) {
            aplicarPendientePorSeriacion(fila);
        }
    }

    private void aplicarPendientePorSeriacion(FilaAsistidaDTO fila) {
        fila.setEstadoSeriacion(EstadoSeriacionUnidadDTO.PENDIENTE_POR_SERIACION);
        fila.setEstatusPeriodo("PENDIENTE_POR_SERIACION");
        fila.setBloqueada(Boolean.FALSE);
        fila.setSeleccionable(Boolean.TRUE);
        fila.setRecomendada(Boolean.FALSE);
        fila.setMotivoPrincipal(detallePendientePorSeriacion(fila));
    }

    private String detallePendientePorSeriacion(FilaAsistidaDTO fila) {
        String clave = valorTexto(fila == null ? null : fila.getAntecedenteClave(), "la UD antecedente");
        String nombre = fila == null || StringUtils.isBlank(fila.getAntecedenteNombre()) ? ""
                : " - " + fila.getAntecedenteNombre();
        String bloque = "B1";
        return vistaGestor
                ? "Se registra pendiente de que el estudiante acredite " + clave + nombre + " en " + bloque
                        + ". Si no la acredita, este registro se cierra sin calificación ni consumo de oportunidad."
                : "Se registra pendiente de que acredites " + clave + nombre + " en " + bloque
                        + ". Si no la acreditas, este registro se cierra sin calificación ni consumo de oportunidad.";
    }

	private void cargarResultadoEvaluacionV2() {
		resultadoEvaluacionV2 = null;
		decisionesV2PorPrograma.clear();
		if (asistenteCurricularV2Facade == null || contexto == null) return;
		try {
			logger.info("[ASISTENTE_V2] Inicio de evaluacion curricular");
			logger.info("[ASISTENTE_V2] Evaluando reglas curriculares");
			resultadoEvaluacionV2 = asistenteCurricularV2Facade.evaluarSombra(contexto);
			if (resultadoEvaluacionV2 == null) {
				actualizarEstadoEvaluacionV2(EstadoFuenteConsultaAsistente.ERROR);
				logger.warn("[ASISTENTE_V2] No fue posible obtener el resultado de la evaluacion curricular");
				return;
			}
			actualizarEstadoEvaluacionV2(EstadoFuenteConsultaAsistente.DISPONIBLE);
			for (DecisionUnidadCurricularV2DTO decision : resultadoEvaluacionV2.getDecisiones()) {
				if (decision != null && decision.getIdPrograma() != null) decisionesV2PorPrograma.put(decision.getIdPrograma(), decision);
			}
			orientacionPE2027 = new AsistenteCurricularResultadoAdapter().adaptar(resultadoEvaluacionV2);
			aplicarLimiteCargaV2AProyeccion();
			ajustarProyeccionRn61();
			logger.info("[ASISTENTE_V2] Resultado de evaluacion curricular obtenido correctamente");
		} catch (Exception e) {
			actualizarEstadoEvaluacionV2(EstadoFuenteConsultaAsistente.ERROR);
			logger.warn("[ASISTENTE_V2] Error al evaluar las reglas curriculares", e);
		}
	}

	private void actualizarEstadoEvaluacionV2(EstadoFuenteConsultaAsistente estado) {
		if (contexto == null || contexto.getMetadatosConsulta() == null) return;
		actualizarEstadoEvaluacionV2(contexto.getMetadatosConsulta(), estado, new Date());
	}

	/** Conserva el instante propio de V2; no lo hace pasar por corte de expediente u oferta. */
	static void actualizarEstadoEvaluacionV2(MetadatosConsultaAsistenteDTO metadatos,
			EstadoFuenteConsultaAsistente estado, Date fechaEvaluacion) {
		if (metadatos == null) return;
		metadatos.setEstadoEvaluacionV2(estado);
		if (estado == EstadoFuenteConsultaAsistente.DISPONIBLE) metadatos.setFechaEvaluacionV2(fechaEvaluacion);
	}

	/** Resumen de origen para evitar presentar un corte parcial como información completa. */
	public String getResumenFuentesSituacion() {
		return resumirFuentesConsulta(contexto != null ? contexto.getMetadatosConsulta() : null);
	}

	/** Evita que los KPI se interpreten como definitivos si una fuente material está incompleta. */
    public boolean isResumenIndicadoresParcial() {
        MetadatosConsultaAsistenteDTO metadatos = contexto != null ? contexto.getMetadatosConsulta() : null;
        return sonIndicadoresParciales(metadatos);
    }

    static boolean sonIndicadoresParciales(MetadatosConsultaAsistenteDTO metadatos) {
        return metadatos == null || esEstadoFuenteLimitante(metadatos.getEstadoExpediente())
                || esEstadoFuenteLimitante(metadatos.getEstadoTrayectoria())
                || esEstadoFuenteLimitante(metadatos.getEstadoOferta())
                || esEstadoFuenteLimitante(metadatos.getEstadoEvaluacionV2());
    }

    public String getNotaIndicadoresParciales() {
        MetadatosConsultaAsistenteDTO metadatos = contexto != null ? contexto.getMetadatosConsulta() : null;
        return construirNotaIndicadoresParciales(metadatos);
    }

    static String construirNotaIndicadoresParciales(MetadatosConsultaAsistenteDTO metadatos) {
        if (!sonIndicadoresParciales(metadatos)) return null;
		return "Parte de esta información está en actualización.";
	}

	private static boolean esEstadoFuenteLimitante(EstadoFuenteConsultaAsistente estado) {
		return estado == null || estado == EstadoFuenteConsultaAsistente.PARCIAL
				|| estado == EstadoFuenteConsultaAsistente.DESACTUALIZADO
				|| estado == EstadoFuenteConsultaAsistente.ERROR;
	}

	static String resumirFuentesConsulta(MetadatosConsultaAsistenteDTO metadatos) {
		if (metadatos == null) return "Información de consulta parcial: no se identificó el corte de datos.";
		String version = StringUtils.isBlank(metadatos.getVersionReglas()) ? "versión normativa no disponible"
				: "versión " + metadatos.getVersionReglas();
		return version + " · Expediente: " + etiquetaEstadoConCorte(metadatos.getEstadoExpediente(), metadatos.getFechaCorteExpediente())
				+ " · Trayectoria: "
				+ etiquetaEstadoFuente(metadatos.getEstadoTrayectoria()) + " (corte "
				+ formatearCorteFuente(metadatos.getFechaCorteTrayectoria() != null
						? metadatos.getFechaCorteTrayectoria() : metadatos.getFechaCorte()) + ") · Oferta: "
				+ etiquetaEstadoConCorte(metadatos.getEstadoOferta(), metadatos.getFechaCorteOferta()) + " · Evaluación curricular: "
				+ etiquetaEstadoFuente(metadatos.getEstadoEvaluacionV2()) + " (evaluada "
				+ formatearCorteFuente(metadatos.getFechaEvaluacionV2()) + ").";
	}

	private static String etiquetaEstadoConCorte(EstadoFuenteConsultaAsistente estado, Date corte) {
		if (estado == EstadoFuenteConsultaAsistente.DISPONIBLE && corte == null) {
			return "disponible (sin fecha de corte en la fuente)";
		}
		return etiquetaEstadoFuente(estado) + " (corte " + formatearCorteFuente(corte) + ")";
	}

	private static String formatearCorteFuente(Date fecha) {
		return fecha == null ? "no informado" : new SimpleDateFormat("dd/MM/yyyy").format(fecha);
	}

	private static String etiquetaEstadoFuente(EstadoFuenteConsultaAsistente estado) {
		if (estado == null) return "no disponible";
		switch (estado) {
		case DISPONIBLE: return "disponible";
		case VACIO: return "sin registros";
		case DESACTUALIZADO: return "desactualizada";
		case ERROR: return "con error";
		default: return "parcial";
		}
	}

	private void aplicarLimiteCargaV2AProyeccion() {
		if (contexto == null || contexto.getProyeccionSiguientePeriodo() == null) return;
		Integer cargaMaxima = resultadoEvaluacionV2.getEvaluacionCargaAcademica() != null
				? resultadoEvaluacionV2.getEvaluacionCargaAcademica().getCargaMaximaNormativa()
				: null;
		if (cargaMaxima == null) cargaMaxima = resultadoEvaluacionV2.getCargaMaximaFuturaSombra();
		if (cargaMaxima == null || cargaMaxima.intValue() < 0) return;
		for (EscenarioProyeccionDTO escenario : contexto.getProyeccionSiguientePeriodo().getEscenarios()) {
			if (escenario == null) continue;
			escenario.setMateriasOfertadas(limitarPorCargaV2(escenario.getMateriasOfertadas(), cargaMaxima));
			escenario.setMateriasHabilitadas(limitarPorCargaV2(escenario.getMateriasHabilitadas(), cargaMaxima));
		}
	}

	static Integer limitarPorCargaV2(Integer cantidad, Integer cargaMaxima) {
		if (cantidad == null || cargaMaxima == null) return cantidad;
		return Integer.valueOf(Math.min(cantidad.intValue(), cargaMaxima.intValue()));
	}

	private void aplicarDecisionV2(FilaAsistidaDTO fila) {
		if (fila == null || fila.getUdId() == null) return;
		DecisionUnidadCurricularV2DTO decision = decisionesV2PorPrograma.get(fila.getUdId());
		if (decision == null) return;
		ADAPTADOR_RESULTADO_V2.aplicar(fila, decision, vistaGestor);
	}

	private void registrarResumenAplicacionV2() {
		if (resultadoEvaluacionV2 == null) return;
		int habilitadas = 0;
		int restringidas = 0;
		int prioritarias = 0;
		int recomendadas = 0;
		for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
			if (Boolean.TRUE.equals(fila.getBloqueada())) restringidas++;
			else if (Boolean.TRUE.equals(fila.getSeleccionable())) habilitadas++;
			if (Boolean.TRUE.equals(fila.getPrioritaria())) prioritarias++;
			if (Boolean.TRUE.equals(fila.getRecomendada())) recomendadas++;
		}
		logger.info("[ASISTENTE_V2] Recomendaciones construidas utilizando resultado V2");
		logger.info("[ASISTENTE_V2] Resumen - situacion=" + resultadoEvaluacionV2.getSituacionAcademicaCalculada()
				+ " - habilitadas=" + habilitadas + " - restringidas=" + restringidas
				+ " - prioritarias=" + prioritarias + " - recomendadas=" + recomendadas);
		registrarBitacoraEvaluacionCurricular();
	}

	void registrarBitacoraEvaluacionCurricular() {
		logger.info(construirLineaBitacoraEvaluacionCurricular(idPersonaObjetivo, resultadoEvaluacionV2,
				contexto != null ? contexto.getMetadatosConsulta() : null, new Date()));
	}

	/**
	 * Evidencia técnica de la evaluación para seguimiento institucional. No se
	 * muestra en ninguna pestaña y sólo conserva el identificador interno.
	 */
	static String construirLineaBitacoraEvaluacionCurricular(Long idPersona,
			ResultadoEvaluacionCurricularV2DTO resultado, MetadatosConsultaAsistenteDTO metadatos,
			Date fechaEvaluacion) {
		int vigentes = resultado == null || resultado.getAdeudosVigentes() == null ? 0
				: resultado.getAdeudosVigentes().intValue();
		int revision = resultado == null || resultado.getAdeudosEnRevision() == null ? 0
				: resultado.getAdeudosEnRevision().intValue();
		int informativos = resultado == null || resultado.getResultadosReprobatoriosInformativos() == null ? 0
				: resultado.getResultadosReprobatoriosInformativos().intValue();
		String fecha = fechaEvaluacion == null ? "no informada"
				: new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(fechaEvaluacion);
		return "[ASISTENTE_CURRICULAR] evaluacion id_persona="
				+ (idPersona == null ? "no informado" : idPersona)
				+ " fecha_evaluacion=" + fecha
				+ " fuentes={" + resumirFuentesConsulta(metadatos) + "}"
				+ " adeudos_vigentes=" + vigentes
				+ " adeudos_en_revision=" + revision
				+ " resultados_reprobatorios_informativos=" + informativos;
	}

    /** Atributos de sólo lectura para la validación runtime; no recalculan reglas. */
    public String getV2AdeudosVigentes() { return atributoV2(resultadoEvaluacionV2 == null ? null : resultadoEvaluacionV2.getAdeudosVigentes()); }
    public String getV2AdeudosEnRevision() { return atributoV2(resultadoEvaluacionV2 == null ? null : resultadoEvaluacionV2.getAdeudosEnRevision()); }
    public String getV2ResultadosReprobatorios() { return atributoV2(resultadoEvaluacionV2 == null ? null : resultadoEvaluacionV2.getResultadosReprobatoriosInformativos()); }
    public String getV2SemestreReferencia() { return atributoV2(resultadoEvaluacionV2 == null ? null : resultadoEvaluacionV2.getSemestreReferencia()); }
    public String getTextoSemestreReferenciaV2() {
        if (resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getSemestreReferencia() == null) return "";
        String semestre = resultadoEvaluacionV2.getSemestreReferencia().toString();
        return vistaGestor
                ? "El semestre de referencia del estudiante es " + semestre
                        + ".º. Se calcula con el semestre más alto de obligatorias en el que se ha inscrito."
                : "Tu semestre de referencia es " + semestre
                        + ".º. Se calcula con el semestre más alto de obligatorias en el que te has inscrito.";
    }
    public String getV2Avisos() {
        if (resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getAvisos().isEmpty()) return "";
        List<String> codigos = new ArrayList<String>();
        for (AvisoEvaluacionCurricularV2DTO aviso : resultadoEvaluacionV2.getAvisos())
            if (aviso != null && aviso.getCodigo() != null) codigos.add(aviso.getCodigo().name());
        return StringUtils.join(codigos, "|");
    }
    public String getV2SupuestosG1G2() {
        if (resultadoEvaluacionV2 == null) return "";
        List<String> supuestos = new ArrayList<String>();
        for (TrazaReglaAplicadaV2DTO traza : resultadoEvaluacionV2.getTrazas()) {
            if (traza == null || traza.getResultado() == null) continue;
            if (traza.getResultado().contains("SUPUESTO_PROVISIONAL_G1")) supuestos.add("G1");
            if (traza.getResultado().contains("SUPUESTO_PROVISIONAL_G2")) supuestos.add("G2");
        }
        return StringUtils.join(new LinkedHashSet<String>(supuestos), "|");
    }
    public String v2DecisionFila(FilaAsistidaDTO fila) {
        DecisionUnidadCurricularV2DTO decision = decisionV2(fila);
        if (decision == null || decision.getEstadosSombra().isEmpty()) return "";
        if (decision.getEstadosSombra().contains(EstadoDecisionUnidadCurricularV2.BLOQUEADA)) return "BLOQUEADA";
        if (decision.getEstadosSombra().contains(EstadoDecisionUnidadCurricularV2.PRIORITARIA)) return "PRIORITARIA";
        if (decision.getEstadosSombra().contains(EstadoDecisionUnidadCurricularV2.REQUIERE_REVISION)) return "REQUIERE_REVISION";
        return "HABILITADA";
    }
    public String v2MotivosFila(FilaAsistidaDTO fila) {
        DecisionUnidadCurricularV2DTO decision = decisionV2(fila);
        return decision == null ? "" : StringUtils.join(decision.getMotivos(), "|");
    }
    public String v2Estado81Fila(FilaAsistidaDTO fila) {
        DecisionUnidadCurricularV2DTO decision = decisionV2(fila);
        return decision == null ? "" : StringUtils.defaultString(decision.getEstadoOperativoInterbloque());
    }
    public String v2OportunidadesConsumidasFila(FilaAsistidaDTO fila) { return atributoV2(intentosV2(fila) == null ? null : intentosV2(fila).getOportunidadesConsumidas()); }
    public String v2OportunidadesEnCursoFila(FilaAsistidaDTO fila) { return atributoV2(intentosV2(fila) == null ? null : intentosV2(fila).getIntentoEnCurso()); }
    public String v2OportunidadesDisponiblesFila(FilaAsistidaDTO fila) { return atributoV2(intentosV2(fila) == null ? null : intentosV2(fila).getOportunidadesDisponibles()); }
    public String v2RecursamientosFila(FilaAsistidaDTO fila) { return atributoV2(intentosV2(fila) == null ? null : intentosV2(fila).getRecursamientos()); }
    private DecisionUnidadCurricularV2DTO decisionV2(FilaAsistidaDTO fila) { return fila == null || fila.getUdId() == null ? null : decisionesV2PorPrograma.get(fila.getUdId()); }
    private EvaluacionIntentosUnidadV2DTO intentosV2(FilaAsistidaDTO fila) {
        if (fila == null || fila.getUdId() == null || resultadoEvaluacionV2 == null) return null;
        for (EvaluacionIntentosUnidadV2DTO intento : resultadoEvaluacionV2.getEvaluacionesIntentos())
            if (fila.getUdId().equals(intento.getIdPrograma())) return intento;
        return null;
    }
    private String atributoV2(Object valor) { return valor == null ? "" : String.valueOf(valor); }

	/** Evidencia compacta exclusiva para clasificaciones no regulares. */
	public String getResumenClasificacionNoRegularV2() {
		return construirResumenClasificacionNoRegularV2(resultadoEvaluacionV2);
	}

    /** Agregados del contrato V2: no se recalculan en la vista. */
    public String getResumenAdeudosV2() {
        if (resultadoEvaluacionV2 == null) return null;
        int vigentes = resultadoEvaluacionV2.getAdeudosVigentes() == null ? 0 : resultadoEvaluacionV2.getAdeudosVigentes().intValue();
        int revision = resultadoEvaluacionV2.getAdeudosEnRevision() == null ? 0 : resultadoEvaluacionV2.getAdeudosEnRevision().intValue();
        int historicos = resultadoEvaluacionV2.getResultadosReprobatoriosInformativos() == null ? 0 : resultadoEvaluacionV2.getResultadosReprobatoriosInformativos().intValue();
        return "Adeudos vigentes: " + vigentes + ". Adeudos en revisión: " + revision
                + ". Resultados reprobatorios informativos: " + historicos + ".";
    }

	public String getDetalleClasificacionNoRegularV2() {
		return construirDetalleClasificacionNoRegularV2(resultadoEvaluacionV2);
	}

    /** Aviso de consulta configurado por el motor, nunca una autorización escolar. */
    public boolean isMostrarAvisoComunicadoInstitucional() {
        return getAvisoComunicadoInstitucional() != null;
    }

    public String getAvisoComunicadoInstitucional() {
        if (resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getAvisos() == null) return null;
        for (AvisoEvaluacionCurricularV2DTO aviso : resultadoEvaluacionV2.getAvisos()) {
            if (aviso != null && aviso.getCodigo() == CodigoAvisoEvaluacionCurricularV2.AVISO_COMUNICADO_2027_1
                    && !StringUtils.isBlank(aviso.getTexto())) return aviso.getTexto();
        }
        return null;
    }

    /** Visible sólo cuando el contexto fue complementado por el proveedor externo de pruebas. */
    public String getAvisoEscenarioPrueba() {
        if (resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getAvisos() == null) return null;
        for (AvisoEvaluacionCurricularV2DTO aviso : resultadoEvaluacionV2.getAvisos()) {
            if (aviso != null && aviso.getCodigo() == CodigoAvisoEvaluacionCurricularV2.ESCENARIO_DE_PRUEBA
                    && !StringUtils.isBlank(aviso.getTexto())) return aviso.getTexto();
        }
        return null;
    }

    public boolean isMostrarAvisoEscenarioPrueba() { return getAvisoEscenarioPrueba() != null; }

	static String construirResumenClasificacionNoRegularV2(ResultadoEvaluacionCurricularV2DTO resultado) {
		if (resultado == null || "REGULAR".equals(resultado.getSituacionAcademicaCalculada())) return null;
		if ("IRREGULAR".equals(resultado.getSituacionAcademicaCalculada())) {
			int reprobadas = resultado.getCantidadReprobadasVigentes() == null ? 0 : resultado.getCantidadReprobadasVigentes().intValue();
			return "Situación irregular: " + reprobadas + " unidad" + (reprobadas == 1 ? " didáctica reprobada vigente" : "es didácticas reprobadas vigentes") + ".";
		}
		return "Situación académica pendiente de revisión.";
	}

	static String construirDetalleClasificacionNoRegularV2(ResultadoEvaluacionCurricularV2DTO resultado) {
		String resumen = construirResumenClasificacionNoRegularV2(resultado);
		if (resumen == null) return null;
		List<String> reglas = obtenerReglasCausalesClasificacion(resultado);
		return resumen + " Fundamento normativo: " + (reglas.isEmpty() ? "requiere revisión de evidencia curricular" : StringUtils.join(reglas, ", ")) + ".";
	}

	private static List<String> obtenerReglasCausalesClasificacion(ResultadoEvaluacionCurricularV2DTO resultado) {
		String resultadoEsperado = "SITUACION_ACADEMICA_" + resultado.getSituacionAcademicaCalculada();
		return resultado.getTrazas().stream()
				.filter(traza -> traza != null && traza.getCodigoRegla() != null)
				.filter(traza -> resultadoEsperado.equals(traza.getResultado()))
				.map(TrazaReglaAplicadaV2DTO::getCodigoRegla)
				.map(TablaCurricularAsistidaBean::formatearCodigoReglaV2)
				.distinct()
				.sorted()
				.collect(Collectors.toList());
	}

	static String formatearCodigoReglaV2(CodigoReglaCurricularV2 regla) {
		String codigo = regla.name();
		int separador = codigo.indexOf('_');
		if (separador < 0) return codigo;
		return codigo.substring(0, separador) + "-" + codigo.substring(separador + 1).replace('_', '.');
	}

    private String construirEtiquetaBloque(UnidadDecisionInscripcionDTO unidad) {
        if (unidad == null) {
            return null;
        }
        StringBuilder etiqueta = new StringBuilder();
        if (unidad.getSemestre() != null) {
            etiqueta.append("S").append(unidad.getSemestre());
        }
        if (unidad.getBloque() != null) {
            if (etiqueta.length() > 0) {
                etiqueta.append("/");
            }
            etiqueta.append("B").append(unidad.getBloque());
        }
        return etiqueta.length() > 0 ? etiqueta.toString() : "-";
    }

    private void inicializarSeleccionSugerida() {
        if (semestres == null || !isEstadoOperativoInscripcion()) {
            return;
        }
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            boolean preseleccionada = Boolean.TRUE.equals(fila.getPreseleccionada());
            boolean forzada = preseleccionada && !Boolean.TRUE.equals(fila.getDesmarcable());
            fila.setSeleccionBloqueada(Boolean.valueOf(forzada));
            if (preseleccionada) {
                fila.setSeleccionada(Boolean.TRUE);
            }
        }
    }

    private List<FilaAsistidaDTO> obtenerFilasPlanas() {
        List<FilaAsistidaDTO> filas = new ArrayList<FilaAsistidaDTO>();
        if (semestres == null) {
            return filas;
        }
        for (SemestreAsistidoDTO semestre : semestres) {
            if (semestre == null || semestre.getFilas() == null) {
                continue;
            }
            filas.addAll(semestre.getFilas());
        }
        return filas;
    }

    private String obtenerMotivoPrincipal(UnidadDecisionInscripcionDTO unidad) {
        if (unidad.getMotivos() == null || unidad.getMotivos().isEmpty()) {
            return unidad.getMensajeCorto();
        }
        MotivoDecisionDTO motivo = unidad.getMotivos().get(0);
        return motivo != null ? motivo.getMensajeCorto() : unidad.getMensajeCorto();
    }

    private List<MotivoVisualDTO> obtenerMotivos(UnidadDecisionInscripcionDTO unidad) {
        List<MotivoVisualDTO> motivos = new ArrayList<MotivoVisualDTO>();
        if (unidad.getMotivos() == null) {
            return motivos;
        }
        for (MotivoDecisionDTO motivo : unidad.getMotivos()) {
            if (motivo == null) {
                continue;
            }
            MotivoVisualDTO visual = new MotivoVisualDTO();
            visual.setCodigo(motivo.getCodigo());
            visual.setSeveridad(motivo.getSeveridad());
            visual.setMensajeCorto(motivo.getMensajeCorto());
            visual.setMensajeDetallado(motivo.getMensajeDetallado());
            visual.setAccionSugerida(motivo.getAccionSugerida());
            visual.setBloqueante(Boolean.TRUE.equals(motivo.getBloqueante()));
            motivos.add(visual);
        }
        return motivos;
    }

    private String construirEtiquetaUnidad(UnidadDecisionInscripcionDTO unidad) {
        if (unidad == null) {
            return null;
        }
        StringBuilder etiqueta = new StringBuilder();
        if (unidad.getNombre() != null) {
            etiqueta.append(unidad.getNombre());
        }
        if (unidad.getSemestre() != null || unidad.getBloque() != null) {
            if (etiqueta.length() > 0) {
                etiqueta.append(" ");
            }
            etiqueta.append("(");
            if (unidad.getSemestre() != null) {
                etiqueta.append("S").append(unidad.getSemestre());
            }
            if (unidad.getBloque() != null) {
                if (unidad.getSemestre() != null) {
                    etiqueta.append("/");
                }
                etiqueta.append("B").append(unidad.getBloque());
            }
            etiqueta.append(")");
        }
        return etiqueta.toString();
    }

    public AsistenteInscripcionContextoDTO getContexto() {
        return contexto;
    }

    /** Aviso de consulta cuando la ventana administrativa no permite evaluar omisiones. */
    public String getAvisoActualizacionConsulta() {
        if (contexto == null || contexto.getContextoBase() == null) return null;
        return contexto.getContextoBase().getMensajeOmisionReinscripcion();
    }

    public void setContexto(AsistenteInscripcionContextoDTO contexto) {
        this.contexto = contexto;
        this.antecedentesRecursamientoPrioritarios = null;
        this.eventosHistorialPorClave = null;
        this.oportunidadesAcreditacionPrioritarias = null;
        this.unidadesExpectativaLogro = null;
        this.expectativaLogro = null;
    }

    /**
     * Construye los controles únicamente con UD de la inscripción vigente. La
     * identidad es el id curricular; la clave sólo se muestra al estudiante.
     */
    public List<ExpectativaUnidadDTO> getUnidadesExpectativaLogro() {
        if (unidadesExpectativaLogro != null) return unidadesExpectativaLogro;
        unidadesExpectativaLogro = new ArrayList<ExpectativaUnidadDTO>();
        if (contexto == null || contexto.getUnidades() == null) return unidadesExpectativaLogro;
        Set<Long> idsEnCurso = new LinkedHashSet<Long>();
        for (InscripcionPreviaMateriasDTO materia : obtenerInscripcionesActualesResumen()) {
            if (materia != null && materia.getIdPrograma() != null) idsEnCurso.add(materia.getIdPrograma());
        }
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad == null || unidad.getUdId() == null
                    || (!idsEnCurso.contains(unidad.getUdId())
                            && !"EN_CURSO".equalsIgnoreCase(unidad.getEstatusPeriodo())
                            && !"EN CURSO".equalsIgnoreCase(unidad.getEstatusPeriodo()))) continue;
            ExpectativaUnidadDTO control = new ExpectativaUnidadDTO();
            control.setUdId(unidad.getUdId());
            control.setClave(unidad.getClave());
            control.setNombre(unidad.getNombre());
            control.setTipo(unidad.getTipoUd());
            control.setAcredita(Boolean.TRUE);
            unidadesExpectativaLogro.add(control);
        }
        Collections.sort(unidadesExpectativaLogro, Comparator.comparing(ExpectativaUnidadDTO::getClave,
                Comparator.nullsLast(String::compareTo)));
        return unidadesExpectativaLogro;
    }

    public ProyeccionSiguientePeriodoDTO getExpectativaLogro() {
        if (expectativaLogro == null && contexto != null) {
            // El contexto inicial conserva escenarios informativos. La pestaña
            // necesita desde el primer render la comparación conjunta V2.
            actualizarExpectativaLogro();
            // El primer cálculo construye los escenarios, pero no representa
            // una elección del estudiante.
            expectativaHipotesisSeleccionada = false;
            if (expectativaLogro == null) expectativaLogro = contexto.getProyeccionSiguientePeriodo();
        }
        return expectativaLogro;
    }

    public EscenarioProyeccionDTO getEscenarioReferenciaExpectativa() {
        return buscarEscenarioExpectativa("Situación registrada");
    }

    public EscenarioProyeccionDTO getEscenarioAcreditaTodaCarga() {
        return buscarEscenarioExpectativa("Si acreditas toda tu carga");
    }

    public EscenarioProyeccionDTO getEscenarioSeleccionadoExpectativa() {
        return buscarEscenarioExpectativa("Si no acreditas las UD seleccionadas");
    }

    private EscenarioProyeccionDTO buscarEscenarioExpectativa(String nombre) {
        ProyeccionSiguientePeriodoDTO proyeccion = getExpectativaLogro();
        if (proyeccion == null || proyeccion.getEscenarios() == null) return null;
        for (EscenarioProyeccionDTO escenario : proyeccion.getEscenarios()) {
            if (escenario != null && nombre.equals(escenario.getNombre())) return escenario;
        }
        return null;
    }

    /** Reevalúa el mismo contexto con la selección transitoria; nunca persiste una calificación. */
    public void actualizarExpectativaLogro() {
        if (asistenteInscripcionService == null || idPersonaObjetivo == null) return;
        Set<Long> noAcreditadas = new LinkedHashSet<Long>();
        for (ExpectativaUnidadDTO unidad : getUnidadesExpectativaLogro()) {
            if (!Boolean.TRUE.equals(unidad.getAcredita()) && unidad.getUdId() != null) noAcreditadas.add(unidad.getUdId());
        }
        try {
            expectativaHipotesisSeleccionada = true;
            AsistenteInscripcionContextoDTO actualizado = asistenteInscripcionService
                    .obtenerExpectativaLogro(idPersonaObjetivo, noAcreditadas);
            expectativaLogro = actualizado != null ? actualizado.getProyeccionSiguientePeriodo() : null;
            if (expectativaLogro == null) mensajeError = "No fue posible actualizar la expectativa de logro.";
        } catch (InscripcionException e) {
            logger.warn("No fue posible actualizar la expectativa de logro con V2.", e);
            expectativaLogro = null;
            mensajeError = "No fue posible actualizar la expectativa de logro.";
        }
    }

    public void restablecerExpectativaLogro() {
        for (ExpectativaUnidadDTO unidad : getUnidadesExpectativaLogro()) unidad.setAcredita(Boolean.TRUE);
        actualizarExpectativaLogro();
        expectativaHipotesisSeleccionada = false;
    }

    /** Resultado que da base a Proyección: registrado hasta que exista una hipótesis explícita. */
    public EscenarioProyeccionDTO getEscenarioBaseProyeccion() {
        return expectativaHipotesisSeleccionada
                ? getEscenarioSeleccionadoExpectativa() : getEscenarioReferenciaExpectativa();
    }

    public boolean isProyeccionBasadaEnHipotesis() {
        return expectativaHipotesisSeleccionada;
    }

    public boolean isSeleccionableEnSimulador(FilaAsistidaDTO fila) {
        if (fila == null || isSimuladorSoloConsulta()) return false;
        if (esDuplicadaBloque2SeleccionadaEnBloque1(fila)) return false;
        String estado = fila.getEstatusPeriodo();
        return !Boolean.FALSE.equals(fila.getSeleccionable())
                && !Boolean.TRUE.equals(fila.getSeleccionBloqueada())
                && !Boolean.TRUE.equals(fila.getBloqueadaPorQuinto())
                && !(contexto != null && Boolean.TRUE.equals(contexto.getRestriccionCuatroOMasReprobadas())
                        && !esFilaRegularizacion(fila))
                && !("EN_CURSO".equalsIgnoreCase(estado) || "EN CURSO".equalsIgnoreCase(estado));
    }

    /**
     * Punto de entrada para la expresion de metodo de JSF en la vista del
     * simulador. Conserva la misma regla que el getter parametrizado.
     */
    public boolean seleccionableEnSimulador(FilaAsistidaDTO fila) {
        return isSeleccionableEnSimulador(fila);
    }

    /** Recalcula la única excepción de selección interbloque de RN-8.1 en modo sombra. */
    public void actualizarSeleccionInterbloque() {
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila == null || fila.getEstadoSeriacion() != EstadoSeriacionUnidadDTO.CONDICIONADA
                    || !esRelacionInterbloqueSeleccionable(fila)) continue;
            FilaAsistidaDTO antecedente = buscarFila(fila.getAntecedenteUdId());
            if (antecedente != null && Boolean.TRUE.equals(antecedente.getSeleccionada())) {
                aplicarPendientePorSeriacion(fila);
                fila.setSeleccionada(Boolean.TRUE);
                fila.setSeleccionBloqueada(Boolean.TRUE);
            } else {
                if (Boolean.TRUE.equals(fila.getSeleccionada())) {
                    fila.setSeleccionada(Boolean.FALSE);
                    avisoSeleccionInterbloque = "Se quitó " + valorTexto(fila.getClave(), "la UD subsecuente")
                            + " porque debe registrarse junto con "
                            + valorTexto(fila.getAntecedenteClave(), "la UD antecedente") + " en el bloque 1.";
                }
                restaurarCondicionadaPorSeriacion(fila);
                fila.setSeleccionBloqueada(Boolean.FALSE);
            }
        }
    }

    /**
     * Fila de la ruta de regularización. Desde P-7 las etiquetas son "Regularización
     * (reprobada)", "Recuperación (baja autorizada)" y "Pendiente (nunca inscrita)";
     * la comparación exacta con "Regularización" dejaba fuera a todas.
     */
    /**
     * Fila de la ruta de regularización (RN 6.3 b / 6.4). El adaptador V2 sustituye la
     * etiqueta de una reprobada prioritaria por "PRIORITARIA"; también es regularización
     * el gemelo B2 de una UD de regularización (misma clave), que puede elegirse al
     * desmarcar B1.
     */
    private boolean esFilaRegularizacion(FilaAsistidaDTO fila) {
        if (esFilaRegularizacionPropia(fila)) return true;
        FilaAsistidaDTO bloque1 = buscarDuplicadaBloque1(fila);
        return bloque1 != null && esFilaRegularizacionPropia(bloque1);
    }

    private boolean esFilaRegularizacionPropia(FilaAsistidaDTO fila) {
        if (fila == null) return false;
        String prioridad = StringUtils.trimToEmpty(fila.getPrioridad());
        return prioridad.startsWith("Regularización") || prioridad.startsWith("Recuperación")
                || prioridad.startsWith("Pendiente (nunca inscrita)")
                || "PRIORITARIA".equalsIgnoreCase(prioridad) || Boolean.TRUE.equals(fila.getPrioritaria());
    }

    private boolean esRelacionInterbloqueSeleccionable(FilaAsistidaDTO fila) {
        FilaAsistidaDTO antecedente = buscarFila(fila == null ? null : fila.getAntecedenteUdId());
        return fila != null && antecedente != null && Boolean.TRUE.equals(fila.getOfertada())
                && Boolean.TRUE.equals(antecedente.getOfertada())
                && fila.getSemestre() != null && fila.getSemestre().equals(antecedente.getSemestre())
                && Integer.valueOf(2).equals(fila.getBloque()) && Integer.valueOf(1).equals(antecedente.getBloque());
    }

    private FilaAsistidaDTO buscarFila(Long udId) {
        if (udId == null) return null;
        for (FilaAsistidaDTO candidata : obtenerFilasPlanas())
            if (udId.equals(candidata.getUdId())) return candidata;
        return null;
    }

    private void restaurarCondicionadaPorSeriacion(FilaAsistidaDTO fila) {
        fila.setEstadoSeriacion(EstadoSeriacionUnidadDTO.CONDICIONADA);
        fila.setEstatusPeriodo("CONDICIONADA");
        fila.setBloqueada(Boolean.TRUE);
        fila.setSeleccionable(Boolean.FALSE);
        fila.setRecomendada(Boolean.FALSE);
        String etiqueta = valorTexto(fila.getAntecedenteClave(), "la UD antecedente")
                + (StringUtils.isBlank(fila.getAntecedenteNombre()) ? "" : " - " + fila.getAntecedenteNombre());
        fila.setMotivoPrincipal("Requiere acreditar " + etiqueta + ".");
    }

    public String getEstatusHistoricoVisible(FilaAsistidaDTO fila) {
        FilaAsistidaDTO bloque1 = buscarDuplicadaBloque1(fila);
        if (bloque1 != null && StringUtils.isNotBlank(bloque1.getEstatusHistorico())) {
            return etiquetaEstadoVisible(bloque1.getEstatusHistorico());
        }
        return etiquetaEstadoVisible(fila == null ? null : fila.getEstatusHistorico());
    }

    /** Estilo del estatus histórico: la fila B2 de la misma UD usa el de B1, igual que su texto. */
    public String getClaseEstatusHistoricoVisible(FilaAsistidaDTO fila) {
        FilaAsistidaDTO bloque1 = buscarDuplicadaBloque1(fila);
        if (bloque1 != null && StringUtils.isNotBlank(bloque1.getEstatusHistorico())) {
            return obtenerClaseEstado(bloque1.getEstatusHistorico());
        }
        return obtenerClaseEstado(fila == null ? null : fila.getEstatusHistorico());
    }

    public String getMotivoPrincipalVisible(FilaAsistidaDTO fila) {
        if (esDuplicadaBloque2SeleccionadaEnBloque1(fila)) {
            return "Misma UD seleccionada en el bloque 1; se regulariza una sola vez.";
        }
        return fila == null ? "" : textoVisible(fila.getMotivoPrincipal());
    }

    /**
     * Texto visible con la perspectiva de la vista: en vista gestor, todo texto generado
     * en segunda persona (detalle normativo, motivos, acción, riesgo, validación) se
     * expresa en tercera persona. El Mensaje sugerido no pasa por aquí: va al estudiante.
     */
    public String textoVisible(String texto) {
        if (!vistaGestor || StringUtils.isBlank(texto)) return texto;
        return adaptarNarrativaGestor(adaptarAccionSugeridaGestor(texto));
    }

    public String getEstatusPeriodoVisible(FilaAsistidaDTO fila) {
        if (esDuplicadaBloque2SeleccionadaEnBloque1(fila)) return "Ya seleccionada en B1";
        String estado = fila == null ? null : fila.getEstatusPeriodo();
        if ("EN_CURSO".equalsIgnoreCase(estado) || "EN CURSO".equalsIgnoreCase(estado)) {
            return "En curso - resultado pendiente";
        }
        if ("RECOMENDADA".equalsIgnoreCase(estado)) return "Recomendada";
        if ("CONDICIONADA_RN61".equalsIgnoreCase(estado)) return "Condicionada (RN 6.1)";
        if ("CONDICIONADA".equalsIgnoreCase(estado)) return "Condicionada";
        if ("PENDIENTE_POR_SERIACION".equalsIgnoreCase(estado)) return "Pendiente por seriación";
        if ("EN_REVISION".equalsIgnoreCase(estado)) return "En revisión";
        if ("OPCIONAL".equalsIgnoreCase(estado)) return "Opcional";
        if ("BLOQUEADA".equalsIgnoreCase(estado)) return "Bloqueada";
        if ("NINGUNA".equalsIgnoreCase(estado)) return "Sin prioridad";
        return etiquetaEstadoVisible(estado);
    }

    public String getAccionSugeridaVisible(FilaAsistidaDTO fila) {
        if (esDuplicadaBloque2SeleccionadaEnBloque1(fila)) return "Ya seleccionada en B1.";
        // RN 4.2 e / 6.4 a: la obligatoria anterior nunca inscrita admisible no está
        // bloqueada; forma parte de la carga de regularización.
        DecisionUnidadCurricularV2DTO decision = decisionV2(fila);
        if (decision != null && Boolean.TRUE.equals(decision.getHabilitada()) && decision.getMotivos() != null
                && decision.getMotivos().contains(CodigoMotivoCurricularV2.RUTA_REGULARIZACION_NUNCA_INSCRITA)) {
            return textoVisible("Inclúyela en tu carga de regularización.");
        }
        return fila == null ? "" : textoVisible(fila.getAccionSugerida());
    }

    private FilaAsistidaDTO buscarDuplicadaBloque1(FilaAsistidaDTO fila) {
        if (fila == null || fila.getBloque() == null || fila.getBloque().intValue() != 2
                || StringUtils.isBlank(fila.getClave())) return null;
        for (FilaAsistidaDTO candidata : obtenerFilasPlanas()) {
            if (candidata != null && Integer.valueOf(1).equals(candidata.getBloque())
                    && fila.getClave().equalsIgnoreCase(candidata.getClave())
                    && (fila.getSemestre() == null || fila.getSemestre().equals(candidata.getSemestre()))) return candidata;
        }
        return null;
    }

    private boolean esDuplicadaBloque2SeleccionadaEnBloque1(FilaAsistidaDTO fila) {
        FilaAsistidaDTO bloque1 = buscarDuplicadaBloque1(fila);
        return bloque1 != null && Boolean.TRUE.equals(bloque1.getSeleccionada());
    }

    public String getPrioridadVisible(FilaAsistidaDTO fila) {
        if (fila == null) return "Ordinaria";
        if ("PRIORITARIA".equalsIgnoreCase(fila.getPrioridad()) || Boolean.TRUE.equals(fila.getPrioritaria())
                || PRIORIDAD_PENDIENTE_RN611.equals(fila.getPrioridad())) {
            return "Prioritaria";
        }
        String finalidad = getFinalidadProyeccion(fila);
        if ("Regularizar".equals(finalidad) || "Recuperar".equals(finalidad)) return "Prioritaria";
        return esOptativaNoRequerida(fila) ? "Opcional" : "Ordinaria";
    }

    public String situacionVisible(EscenarioProyeccionDTO escenario) {
        return escenario == null ? "No determinada" : etiquetaEstadoVisible(escenario.getResultadoHipotetico());
    }

    private String etiquetaEstadoVisible(String valor) {
        if (StringUtils.isBlank(valor)) return "No disponible";
        if ("NO_INSCRITA".equalsIgnoreCase(valor)) return "Por cursar";
        if ("NO_ACREDITADA".equalsIgnoreCase(valor) || "REPROBADA".equalsIgnoreCase(valor)) return "No acreditada";
        if ("ACREDITADA".equalsIgnoreCase(valor) || "APROBADA".equalsIgnoreCase(valor)) return "Acreditada";
        if ("REGULAR".equalsIgnoreCase(valor)) return "Situación regular";
        if ("IRREGULAR".equalsIgnoreCase(valor)) return "Situación académica irregular";
        return valor.replace('_', ' ');
    }

    public String getPeriodoProyectadoExpectativa() {
        String periodoActual = resolverPeriodoResumenActual();
        // Durante una ventana operativa la proyección compara la oferta que se
        // está consultando; sólo durante cursamiento se proyecta al siguiente periodo.
        return isEstadoOperativoInscripcion() ? periodoActual : calcularPeriodoProyectado(periodoActual);
    }

    /** La expectativa sólo compara resultados mientras existen UD en curso y no hay ventana operativa. */
    public boolean isMostrarExpectativaLogro() {
        return esPeriodoCursamiento() && !isEstadoOperativoInscripcion()
                && !getUnidadesExpectativaLogro().isEmpty();
    }

    public int getReprobadasPreviasExpectativa() {
        return (int) getFilasReprobadasPrioritarias().stream()
                .filter(fila -> !esFilaActual(fila))
                .map(fila -> claveUnicaFilaPrioritaria(fila))
                .distinct()
                .count();
    }

    static String calcularPeriodoProyectado(String periodo) {
        if (StringUtils.isBlank(periodo) || !periodo.matches("\\d{4}-[12]")) {
            return "Pendiente de calendario institucional";
        }
        int anio = Integer.parseInt(periodo.substring(0, 4));
        return periodo.endsWith("-1") ? anio + "-2" : (anio + 1) + "-1";
    }

    /** El periodo evaluado es el mismo que se muestra en el resumen de la trayectoria. */
    public String getPeriodoEvaluadoExpectativa() {
        String periodo = resolverPeriodoResumenActual();
        return StringUtils.isBlank(periodo) ? "Pendiente de calendario institucional" : periodo;
    }

    public int getTotalUnidadesEvaluadasExpectativa() {
        EscenarioProyeccionDTO escenario = getEscenarioAcreditaTodaCarga();
        if (escenario != null && escenario.getMateriasEvaluadas() != null) {
            return escenario.getMateriasEvaluadas().intValue();
        }
        return contexto != null && contexto.getUnidades() != null ? contexto.getUnidades().size() : 0;
    }

    /** Datos de presentación de una propuesta ya calculada por el servicio. */
    public List<FilaAsistidaDTO> getFilasProyeccion(EscenarioCargaDTO escenario) {
        if (escenario == null || escenario.getUnidadesIds() == null) return Collections.emptyList();
        Set<Long> ids = new LinkedHashSet<Long>(escenario.getUnidadesIds());
        return obtenerFilasPlanas().stream().filter(fila -> fila.getUdId() != null && ids.contains(fila.getUdId()))
                .sorted(Comparator.comparing(FilaAsistidaDTO::getBloque, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getClave, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
    }

    public int getCantidadBloqueProyeccion(EscenarioCargaDTO escenario, int bloque) {
        return (int) getFilasProyeccion(escenario).stream()
                .filter(fila -> Integer.valueOf(bloque).equals(fila.getBloque())).count();
    }

    /** Los indicadores de cada alternativa se calculan sobre las mismas filas que se muestran. */
    public int getTotalMateriasProyeccion(EscenarioCargaDTO escenario) {
        return getFilasProyeccion(escenario).size();
    }

    /** Evita anunciar créditos de UD que no llegaron a la tabla de la alternativa. */
    public int getTotalCreditosProyeccion(EscenarioCargaDTO escenario) {
        int total = 0;
        for (FilaAsistidaDTO fila : getFilasProyeccion(escenario)) {
            if (fila != null && fila.getCreditos() != null) total += fila.getCreditos().intValue();
        }
        return total;
    }

    public String getTituloProyeccion(EscenarioCargaDTO escenario) {
        if (escenario == null) return "Alternativa de carga";
        if ("MINIMO".equals(escenario.getTipoEscenario())) return "Carga reducida";
        if ("BALANCEADO".equals(escenario.getTipoEscenario())) return "Carga intermedia";
        if ("MAXIMO".equals(escenario.getTipoEscenario())) return "Carga intensiva";
        return escenario.getNombre();
    }

    public String getReferenciaProyeccion(EscenarioCargaDTO escenario) {
        if (escenario == null) return "Propuesta sujeta a validación.";
        if ("MINIMO".equals(escenario.getTipoEscenario())) return vistaGestor
                ? "Mínima aplicable al caso del estudiante" : "Mínima aplicable en tu caso";
        if ("BALANCEADO".equals(escenario.getTipoEscenario())) return vistaGestor
                ? "Entre el mínimo y el límite del estudiante" : "Entre el mínimo y tu límite";
        if ("MAXIMO".equals(escenario.getTipoEscenario())) return vistaGestor
                ? "Máxima aplicable al caso del estudiante" : "Máxima aplicable en tu caso";
        return escenario.getDescripcion();
    }

    /** Texto de contexto de Proyección; conserva la misma perspectiva que el resto de la vista. */
    public String getSubtituloProyeccion() {
        return vistaGestor
                ? "Esta vista funciona para comparar las propuestas de carga académica que tiene el estudiante de acuerdo con su trayectoria."
                : "Compara propuestas académicas construidas con las decisiones curriculares vigentes.";
    }

    /** Aclara el alcance común de las alternativas sin exponer reglas internas al usuario. */
    public String getNotaComunProyeccion() {
        // La nota hipotética de RN 6.4 solo aplica con 4 o más adeudos, y entonces la
        // restricción ya aparece en cada alternativa: no se repite como pie común.
        return null;
    }

    public boolean isMostrarNotaRecuperarProyeccion() {
        if (contexto == null || contexto.getEscenarios() == null) return false;
        for (EscenarioCargaDTO escenario : contexto.getEscenarios()) {
            for (FilaAsistidaDTO fila : getFilasProyeccion(escenario)) {
                if ("Recuperar".equals(getFinalidadProyeccion(fila))) return true;
            }
        }
        return false;
    }

    public String getNotaAlternativasProyeccion() {
        int cantidad = contexto == null || contexto.getEscenarios() == null ? 0 : contexto.getEscenarios().size();
        if (cantidad == 1) {
            EscenarioCargaDTO escenario = contexto.getEscenarios().get(0);
            int uds = getTotalMateriasProyeccion(escenario);
            return "Solo hay " + uds
                    + " UD disponibles para esta alternativa; no se pueden formar alternativas distintas.";
        }
        return null;
    }

    public String getRestriccionProyeccion(EscenarioCargaDTO escenario) {
        if (escenario == null || getFilasProyeccion(escenario).isEmpty()) return null;
        int reprobadas = resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getAdeudosVigentes() == null
                ? 0 : resultadoEvaluacionV2.getAdeudosVigentes().intValue();
        if (reprobadas < 4) return null;
        // Sólo las reprobadas presentes cuentan contra el total de reprobadas; las
        // obligatorias anteriores nunca inscritas también regularizan, pero no son
        // reprobadas y se mencionan aparte. Una UD en B1 y B2 cuenta una vez.
        Set<String> reprobadasPresentes = new LinkedHashSet<String>();
        Set<String> anterioresPresentes = new LinkedHashSet<String>();
        for (FilaAsistidaDTO fila : getFilasProyeccion(escenario)) {
            String identidad = StringUtils.defaultIfBlank(fila.getClave(), String.valueOf(fila.getUdId()));
            if (esFilaReprobada(fila)) {
                reprobadasPresentes.add(identidad);
            } else if ("Regularizar".equals(getFinalidadProyeccion(fila))) {
                anterioresPresentes.add(identidad);
            }
        }
        int disponibles = reprobadasPresentes.size();
        StringBuilder texto = new StringBuilder(vistaGestor
                ? "Restricción: el estudiante solo puede inscribir UD para regularizar; "
                : "Restricción: solo puedes inscribir UD para regularizar; ");
        texto.append(disponibles).append(" UD de ").append(reprobadas)
                .append(reprobadas == 1 ? " UD reprobada " : " UD reprobadas ")
                .append(disponibles == 1 ? "está disponible" : "están disponibles")
                .append(" en el periodo objetivo.");
        if (!anterioresPresentes.isEmpty()) {
            int anteriores = anterioresPresentes.size();
            texto.append(" Además, la alternativa incluye ").append(anteriores)
                    .append(anteriores == 1 ? " UD obligatoria" : " UD obligatorias")
                    .append(" de semestres anteriores.");
        }
        return texto.toString();
    }

    private boolean esFilaReprobada(FilaAsistidaDTO fila) {
        return fila != null && ("REPROBADA".equalsIgnoreCase(fila.getEstatusHistorico())
                || "NO_ACREDITADA".equalsIgnoreCase(fila.getEstatusHistorico()));
    }

    public String getFinalidadProyeccion(FilaAsistidaDTO fila) {
        if (fila == null) return "Avanzar";
        if ("REPROBADA".equalsIgnoreCase(fila.getEstatusHistorico())
                || "NO_ACREDITADA".equalsIgnoreCase(fila.getEstatusHistorico())) return "Regularizar";
        if ("BAJA".equalsIgnoreCase(fila.getEstatusHistorico())
                || !StringUtils.isBlank(fila.getAcreditacionActualBajaParcial())) return "Recuperar";
        DecisionUnidadCurricularV2DTO decision = fila.getUdId() == null ? null
                : decisionesV2PorPrograma.get(fila.getUdId());
        if (decision != null && decision.getMotivos() != null
                && decision.getMotivos().contains(CodigoMotivoCurricularV2.RUTA_REGULARIZACION_NUNCA_INSCRITA)) {
            return "Regularizar";
        }
        return "Avanzar";
    }

    /** La explicación se deriva de las finalidades presentes, no del tamaño de la alternativa. */
    public String getBeneficioProyeccion(EscenarioCargaDTO escenario) {
        boolean regularizaORecupera = false;
        for (FilaAsistidaDTO fila : getFilasProyeccion(escenario)) {
            String finalidad = getFinalidadProyeccion(fila);
            if ("Regularizar".equals(finalidad) || "Recuperar".equals(finalidad)) {
                regularizaORecupera = true;
                break;
            }
        }
        if (!regularizaORecupera) {
            return vistaGestor
                    ? "Avanza con las UD del siguiente semestre disponibles en el plan del estudiante"
                    : "Avanza con las UD del siguiente semestre disponibles en tu plan";
        }
        return escenario == null ? "" : adaptarTextoProyeccionGestor(escenario.getBeneficioPrincipal());
    }

    /** Los textos de las alternativas se generan en segunda persona; la vista gestor usa tercera. */
    private String adaptarTextoProyeccionGestor(String texto) {
        if (!vistaGestor || StringUtils.isBlank(texto)) return texto;
        return texto.replace("dentro de tu límite", "dentro del límite del estudiante")
                .replace("con tu límite individual", "con el límite individual del estudiante")
                .replace("usa tu máximo aplicable", "usa el máximo aplicable del estudiante")
                .replace("considera tu disponibilidad", "considera la disponibilidad del estudiante")
                .replace("en tu plan", "en el plan del estudiante")
                .replace("tu límite", "el límite del estudiante");
    }

    private boolean esOptativaNoRequerida(FilaAsistidaDTO fila) {
        String normalizado = StringUtils.lowerCase(StringUtils.defaultString(fila == null ? null : fila.getTipo()));
        return normalizado.contains("optativa")
                && (normalizado.contains("adicional") || normalizado.contains("opcional"));
    }

    public String getResumenBaseProyeccion() {
        if (!expectativaHipotesisSeleccionada) {
            return "Esta proyección se elabora a partir de " + (vistaGestor
                    ? "la situación académica registrada del estudiante. " : "tu situación académica registrada. ")
                    + "La oferta mostrada es de referencia, requiere confirmación y no reserva cupo.";
        }
        List<String> noAcreditadas = new ArrayList<String>();
        for (ExpectativaUnidadDTO unidad : getUnidadesExpectativaLogro()) {
            if (unidad != null && !Boolean.TRUE.equals(unidad.getAcredita())
                    && !StringUtils.isBlank(unidad.getClave())) {
                noAcreditadas.add(unidad.getClave());
            }
        }
        if (noAcreditadas.isEmpty()) {
            return "Esta proyección se elabora a partir del escenario hipotético que " + (vistaGestor
                    ? "se seleccionó" : "elegiste") + " en Expectativa de logro. "
                    + "La oferta mostrada es de referencia, requiere confirmación y no reserva cupo.";
        }
        return "Esta proyección se elabora a partir del escenario hipotético " + (vistaGestor
                ? "seleccionado" : "que elegiste") + " en Expectativa de logro "
                + "(" + (vistaGestor ? "no acredita " : "no acreditas ")
                + StringUtils.join(noAcreditadas, ", ") + "). "
                + "La oferta mostrada es de referencia, requiere confirmación y no reserva cupo.";
    }

    /** Texto de la ficha, sin reinterpretar el resultado hipotético calculado por V2. */
    public String getEtiquetaReprobadasExpectativa(EscenarioProyeccionDTO escenario) {
        int cantidad = escenario == null || escenario.getReprobadasVigentes() == null
                ? 0 : escenario.getReprobadasVigentes().intValue();
        return cantidad == 1 ? "UD reprobada pendiente" : "UD reprobadas pendientes";
    }

    public String getSituacionHipoteticaExpectativa(EscenarioProyeccionDTO escenario) {
        return "REGULAR".equalsIgnoreCase(escenario == null ? null : escenario.getResultadoHipotetico())
                ? "situación académica regular" : "situación académica irregular";
    }

    public String getDetalleSituacionHipoteticaExpectativa(EscenarioProyeccionDTO escenario) {
        int cantidad = escenario == null || escenario.getReprobadasVigentes() == null
                ? 0 : escenario.getReprobadasVigentes().intValue();
        if (cantidad == 0) return "(sin UD reprobadas vigentes).";
        return cantidad == 1 ? "(1 UD reprobada vigente)." : "(" + cantidad + " UD reprobadas vigentes).";
    }

    public List<String> getRestriccionesExpectativa(EscenarioProyeccionDTO escenario) {
        LinkedHashSet<String> etiquetas = new LinkedHashSet<String>();
        if (escenario != null && escenario.getRestricciones() != null) {
            for (CodigoMotivoCurricularV2 motivo : escenario.getRestricciones()) {
                String etiqueta = etiquetaRestriccionExpectativa(motivo);
                if (!StringUtils.isBlank(etiqueta)) etiquetas.add(etiqueta);
            }
        }
        return new ArrayList<String>(etiquetas);
    }

    public boolean isTieneRestriccionesExpectativa(EscenarioProyeccionDTO escenario) {
        return !getRestriccionesExpectativa(escenario).isEmpty();
    }

    /**
     * Firma invocable desde expresiones EL con argumento. El prefijo {@code is}
     * sólo sirve para propiedades booleanas sin argumentos.
     */
    public boolean tieneRestriccionesExpectativa(EscenarioProyeccionDTO escenario) {
        return isTieneRestriccionesExpectativa(escenario);
    }

    public String getResumenRestriccionesExpectativa(EscenarioProyeccionDTO escenario) {
        List<String> restricciones = getRestriccionesExpectativa(escenario);
        if (restricciones.isEmpty()) return "No se identifican restricciones curriculares en este escenario.";
        return "Se identifican restricciones asociadas a " + unirNaturalmente(restricciones)
                + (vistaGestor ? ", las cuales deben considerarse al revisar las opciones de carga del estudiante."
                        : ", las cuales debes considerar al revisar tus opciones de carga.");
    }

    public String getSubtituloExpectativa() {
        return vistaGestor
                ? "Permite revisar cómo cambiaría la trayectoria del estudiante según resultados hipotéticos de sus UD en curso."
                : "Consulta qué cambiaría según los resultados supuestos de tus UD en curso.";
    }

    public String getAvisoExpectativa() {
        return vistaGestor
                ? "Resultados hipotéticos. Esta consulta no modifica el historial ni formaliza la inscripción del estudiante."
                : "Resultados hipotéticos. Esta consulta no modifica tu historial ni formaliza tu inscripción.";
    }

    public String getTextoRestriccionesExpectativa() {
        return vistaGestor
                ? "Se revisan las restricciones curriculares en el mapa curricular antes de definir la carga del estudiante para el siguiente periodo."
                : "Revisa las restricciones curriculares en el mapa curricular antes de definir tu carga para el siguiente periodo.";
    }

    public String getTituloOrientacionExpectativa() {
        return vistaGestor ? "Qué considerar para la próxima inscripción del estudiante"
                : "Qué considerar para tu próxima inscripción";
    }

    private static String unirNaturalmente(List<String> textos) {
        if (textos == null || textos.isEmpty()) return "";
        if (textos.size() == 1) return textos.get(0);
        if (textos.size() == 2) return textos.get(0) + " y " + textos.get(1);
        return StringUtils.join(textos.subList(0, textos.size() - 1), ", ") + " y " + textos.get(textos.size() - 1);
    }

    private static String etiquetaRestriccionExpectativa(CodigoMotivoCurricularV2 motivo) {
        if (motivo == null) return null;
        switch (motivo) {
        case REPROBACION_ACUMULADA: return "reprobación acumulada";
        case SERIACION_DIRECTA: return "seriación directa";
        case SERIACION_INDIRECTA: return "seriación indirecta";
        case PRESELECCION_CONDICIONADA_INTERBLOQUE:
            return "UD condicionada a la antecedente del bloque 1";
        case LIMITE_INTENTOS:
        case LIMITE_SUPERADO_HISTORIAL_PREVIO: return "límite de oportunidades";
        case SIN_OFERTA: return "UD sin oferta";
        case REZAGO_SEVERO:
        case REZAGO_SEVERO_SOLO_REGULARIZACION: return "4 o más UD reprobadas";
        case OPTATIVA_SEMESTRE_REFERENCIA_PRIMERO:
        case OPTATIVA_OTRO_SEMESTRE_SOLO_REGULAR:
        case OPTATIVA_LIMITE_SELECCION:
        case OPTATIVA_REQUERIDA_SIN_SUSTITUCION: return "selección de optativas";
        case PENDIENTE_NO_CURSADA:
        case RUTA_REGULARIZACION_NUNCA_INSCRITA: return "UD pendiente de cursar";
        case BAJA_PARCIAL: return "UD pendiente por baja autorizada";
        case BAJA_TEMPORAL: return "baja temporal";
        case INACTIVIDAD: return "periodos sin reinscripción";
        case SANCION_IMPEDIMENTO:
        case MEDIDA_ADMINISTRATIVA_VIGENTE: return "medida administrativa vigente";
        case MEDIDA_ADMINISTRATIVA_SIN_VIGENCIA: return "medida administrativa por confirmar";
        case MAXIMO_BAJAS_TEMPORALES_EXCEDIDO: return "máximo de bajas temporales excedido";
        case AVANCE_CREDITOS_INSUFICIENTE: return "avance de créditos insuficiente";
        case REQUISITO_CURRICULAR_PENDIENTE: return "requisito curricular pendiente";
        case PENDIENTE_OMITIDA_AVANCE_CONDICIONADO: return "pendiente omitida";
        case CARGA_MINIMA_EXCEPCION: return "carga mínima excepcional";
        case DATOS_INSUFICIENTES:
        case NO_DETERMINADO:
        case ESTRUCTURA_PE_NO_DETERMINADA:
        case PENDIENTE_CONCILIACION:
        case OPORTUNIDADES_EN_REVISION:
        case NP_SIN_BAJA_REQUIERE_REVISION:
        case EXTRAORDINARIO_HISTORICO_REQUIERE_REVISION:
        case BAJA_ADMINISTRATIVA_SEGUN_RESOLUCION:
        case BAJA_ART40_SUBTIPO_NO_DETERMINADO:
        case UMBRAL_64_EN_REVISION: return "información curricular pendiente de revisión";
        default: return "restricción curricular";
        }
    }

    public String getConsideracionProyeccion(EscenarioCargaDTO escenario) {
        if (escenario != null && "MINIMO".equals(escenario.getTipoEscenario())) {
            return vistaGestor ? "Menos UD al mismo tiempo: más tiempo para cada una."
                    : "Menos UD al mismo tiempo: más tiempo para cada una.";
        }
        if (escenario != null && "MAXIMO".equals(escenario.getTipoEscenario())) {
            return vistaGestor
                    ? "Más UD al mismo tiempo: mayor carga de trabajo; considera la disponibilidad del estudiante."
                    : "Más UD al mismo tiempo: mayor carga de trabajo; considera tu disponibilidad.";
        }
        return escenario == null ? "" : adaptarTextoProyeccionGestor(escenario.getRiesgoGeneral());
    }

    public boolean isMostrarConsideracionProyeccion() {
        return contexto != null && contexto.getEscenarios() != null && contexto.getEscenarios().size() > 1;
    }

    public String getEfectoExpectativaUnidad(ExpectativaUnidadDTO unidad, boolean acredita) {
        if (unidad == null) return "Sin efecto identificado en la evaluación disponible";
        List<String> subsecuentes = new ArrayList<String>();
        if (contexto != null && contexto.getUnidades() != null) {
            for (UnidadDecisionInscripcionDTO candidata : contexto.getUnidades()) {
                if (candidata == null || candidata.getRequiere() == null) continue;
                for (RelacionSeriacionDTO antecedente : candidata.getRequiere()) {
                    if (antecedente != null && unidad.getUdId() != null
                            && unidad.getUdId().equals(antecedente.getUdId())
                            && !StringUtils.isBlank(candidata.getClave())) {
                        subsecuentes.add(candidata.getClave());
                    }
                }
            }
        }
        if (acredita) {
            return subsecuentes.isEmpty() ? "Sin efecto en seriación"
                    : "Cubre la seriación de " + StringUtils.join(subsecuentes, ", ");
        }
        return subsecuentes.isEmpty() ? "Se vuelve adeudo vigente"
                : "Se vuelve adeudo vigente; " + StringUtils.join(subsecuentes, ", ")
                        + " queda pendiente por seriación";
    }

    public boolean isPuedeProbarProyeccion() {
        return isMostrarSimuladorParaEstudiante() && !isSimuladorSoloConsulta();
    }

    /**
     * Al ocultarse Expectativa fuera de cursamiento, Simulador ocupa la cuarta
     * posición; durante cursamiento conserva la quinta.
     */
    public int getIndicePestanaSimulador() {
        return isMostrarExpectativaLogro() ? 4 : 3;
    }

    public int getIndicePestanaActiva() {
        return indicePestanaActiva;
    }

    public void setIndicePestanaActiva(int indicePestanaActiva) {
        this.indicePestanaActiva = indicePestanaActiva;
    }

    /** Traslada una propuesta de consulta al simulador sombra, sin inscribir ni reservar cupo. */
    public void probarProyeccion(EscenarioCargaDTO escenario) {
        if (!isPuedeProbarProyeccion() || escenario == null || escenario.getUnidadesIds() == null) return;
        Set<Long> seleccion = new HashSet<Long>(escenario.getUnidadesIds());
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila != null && fila.getUdId() != null) fila.setSeleccionada(Boolean.valueOf(seleccion.contains(fila.getUdId())));
        }
        simularSeleccion();
        // update="@form" recrea el TabView; la navegación no debe depender
        // solamente del widget JavaScript que se sustituye durante ese update.
        indicePestanaActiva = getIndicePestanaSimulador();
    }

    public List<SemestreAsistidoDTO> getSemestres() {
        return semestres;
    }

    public void setSemestres(List<SemestreAsistidoDTO> semestres) {
        this.semestres = semestres;
    }

    public String getMensajeError() {
        return mensajeError;
    }

    public void setMensajeError(String mensajeError) {
        this.mensajeError = mensajeError;
    }

    public ResultadoSimulacionDTO getResultadoSimulacion() {
        return resultadoSimulacion;
    }

    /** Presentación PE2027; no expone ficha, caso ni dictamen histórico. */
    public AsistenteCurricularViewModelDTO getOrientacionPE2027() {
        return orientacionPE2027;
    }

    public void setResultadoSimulacion(ResultadoSimulacionDTO resultadoSimulacion) {
        this.resultadoSimulacion = resultadoSimulacion;
    }

    public boolean isEscenarioBajaTemporalOParcial() {
        return contexto != null
                && contexto.getDiagnosticoActual() != null
                && valor(contexto.getDiagnosticoActual().getMateriasConBaja()) > 0
                && valor(contexto.getDiagnosticoActual().getMateriasReprobadasActivas()) == 0;
    }

    public int getConteoIncidenciasSituacion() {
        if (contexto == null || contexto.getDiagnosticoActual() == null) {
            return 0;
        }
        return isEscenarioBajaTemporalOParcial()
                ? valor(contexto.getDiagnosticoActual().getMateriasConBaja())
                : valor(contexto.getDiagnosticoActual().getMateriasReprobadasActivas());
    }

    public String getEtiquetaIncidenciaSituacion() {
        int incidencias = getConteoIncidenciasSituacion();
        if (isEscenarioBajaTemporalOParcial()) {
            return incidencias == 1 ? "UD no presentada" : "UD no presentadas";
        }
        return incidencias == 1 ? "UD no acreditada" : "UD no acreditadas";
    }

    public String getTituloIndicadorIncidencias() {
        return isEscenarioBajaTemporalOParcial()
                ? "Unidades didácticas pendientes por reincorporar"
                : "Unidades didácticas pendientes por regularizar";
    }

    private int valor(Integer numero) {
        return numero != null ? numero.intValue() : 0;
    }

    public AsistenteInscripcionService getAsistenteInscripcionService() {
        return asistenteInscripcionService;
    }

    public void setAsistenteInscripcionService(AsistenteInscripcionService asistenteInscripcionService) {
        this.asistenteInscripcionService = asistenteInscripcionService;
    }

    public void setSimuladorCurricularV2Service(SimuladorCurricularV2Service simuladorCurricularV2Service) {
        this.simuladorCurricularV2Service = simuladorCurricularV2Service;
    }

    public void setFecServiceFacade(FECServiceFacade fecServiceFacade) {
        this.fecServiceFacade = fecServiceFacade;
    }

    public void setInscripcionService(InscripcionService inscripcionService) {
        this.inscripcionService = inscripcionService;
    }

    public void setInscripcionPreviaMateriasService(InscripcionPreviaMateriasService inscripcionPreviaMateriasService) {
        this.inscripcionPreviaMateriasService = inscripcionPreviaMateriasService;
    }

    public void setGrupoParticipanteService(GrupoParticipanteService grupoParticipanteService) {
        this.grupoParticipanteService = grupoParticipanteService;
    }

    public TrayectoriaAcademicaContextoBean getTrayectoriaAcademicaContextoBean() {
        return trayectoriaAcademicaContextoBean;
    }

    public void setTrayectoriaAcademicaContextoBean(TrayectoriaAcademicaContextoBean trayectoriaAcademicaContextoBean) {
        this.trayectoriaAcademicaContextoBean = trayectoriaAcademicaContextoBean;
    }

    public AsistenteCurricularV2Facade getAsistenteCurricularV2Facade() {
        return asistenteCurricularV2Facade;
    }

    public void setAsistenteCurricularV2Facade(AsistenteCurricularV2Facade asistenteCurricularV2Facade) {
        this.asistenteCurricularV2Facade = asistenteCurricularV2Facade;
    }

    private Long resolverIdPlanV2() {
        if (contexto == null || contexto.getContextoBase() == null
                || contexto.getContextoBase().getInscripcionPersona() == null) {
            return null;
        }
        return contexto.getContextoBase().getInscripcionPersona().getIdPlan();
    }

    public boolean isVistaGestor() {
        return vistaGestor;
    }

    public String getNombrePersonaObjetivo() {
        return nombrePersonaObjetivo;
    }

    public String getMatriculaPersonaObjetivo() {
        return matriculaPersonaObjetivo;
    }

    public String getEtiquetaPeriodoContextual() {
        return contexto != null && Boolean.TRUE.equals(contexto.getInscripcionVigente())
                ? "Periodo de cursamiento activo" : "Periodo de inscripción/reinscripción";
    }

    public boolean esPeriodoCursamiento() {
        return contexto != null && Boolean.TRUE.equals(contexto.getInscripcionVigente());
    }

    /**
     * Propiedad expuesta para expresiones EL/JSF. Mantiene la misma regla de
     * negocio que {@link #esPeriodoCursamiento()}.
     */
    public boolean isPeriodoCursamiento() {
        return esPeriodoCursamiento();
    }

    public String getEtiquetaModoContextual() {
        if (vistaGestor) {
            return esPeriodoCursamiento() ? "Seguimiento" : "Gestión";
        }
        return esPeriodoCursamiento() ? "Consulta" : "Operativo";
    }

    public String getEtiquetaEstadoPeriodo() {
        return esPeriodoCursamiento() ? "En curso" : "Activo";
    }

    public String getMensajeModoContextual() {
        if (vistaGestor) {
            return esPeriodoCursamiento()
                    ? "Modo seguimiento: interpreta la trayectoria vigente del estudiante, revisa riesgos activos y prepara evidencia para acompañamiento académico."
                    : "Modo gestión: revisa la selección propuesta, valida la regla aplicada y documenta la decisión académica del periodo.";
        }
        return esPeriodoCursamiento()
                ? "Revisa tu diagnóstico académico y prepara tu siguiente periodo de reinscripción con base en tu trayectoria actual."
                : "Revisa tu diagnóstico académico y simula la carga para tu próximo periodo de reinscripción. Durante el periodo activo, podrás validar y confirmar tu selección final.";
    }

    public String getDescripcionSituacionAcademica() {
        String escenario = resolverEscenarioAsistente();
        if ("REGULAR".equals(escenario)) {
            return "Situación académica regular";
        }
        if ("BAJA".equals(escenario)) {
            return "Situación académica de reincorporación";
        }
        return "Situación académica irregular";
    }

    public String getResumenDiagnosticoSituacion() {
        if (isEstudianteRegularContexto()) {
            return vistaGestor
                    ? "Situación académica regular. El estudiante no presenta unidades didácticas pendientes de acreditar."
                    : "Situación académica regular. No presentas unidades didácticas pendientes de acreditar. Continúa así para no afectar tu trayectoria académica.";
        }
        if (vistaGestor) {
            int pendientes = getConteoUdPendientesPanel();
            String claves = clavesPendientesParaOrientacion();
            return "Situación académica irregular. El estudiante tiene "
                    + pendientes + (pendientes == 1
                            ? " unidad didáctica pendiente por regularizar"
                            : " unidades didácticas pendientes por regularizar")
                    + (StringUtils.isBlank(claves) ? "" : " (" + claves + ")")
                    + ". La prioridad es registrarla" + (pendientes == 1 ? "" : "s")
                    + " en cuanto se oferte" + (pendientes == 1 ? "" : "n") + ".";
        }
        if (isEscenarioBajaTemporalOParcial()) {
            return "Diagnóstico de reincorporación a la trayectoria académica. Presentas "
                    + describirUnidades(getConteoIncidenciasSituacion())
                    + " con baja previa que debes retomar en cuanto se oferten para recuperar continuidad.";
        }
        if (getConteoSeriacionPanel() > 0) {
            return "Situación académica irregular. Presentas "
                    + describirUnidades(getConteoUdNoAcreditadasPanel())
                    + " antecedentes pendientes que bloquean "
                    + describirUnidades(getConteoSeriacionPanel()) + " posteriores.";
        }
        return "Situación académica irregular. Presentas "
                + describirUnidades(getConteoUdNoAcreditadasPanel())
                + " pendientes de acreditar. Para continuar con tu trayectoria, es necesario priorizar su registro en cuanto se oferten.";
    }

    public boolean isMostrarContextoOrigen() {
        return trayectoriaAcademicaContextoBean != null && trayectoriaAcademicaContextoBean.tieneContextoAsistente();
    }

    public String getTituloContextoOrigen() {
        if (trayectoriaAcademicaContextoBean == null) {
            return "Contexto compartido";
        }
        return "MALLA".equalsIgnoreCase(trayectoriaAcademicaContextoBean.getOrigenContextoAsistente())
				? "Contexto recibido desde el Mapa curricular dinámico"
                : "Contexto recibido desde historial académico";
    }

    public String getResumenContextoOrigen() {
        if (trayectoriaAcademicaContextoBean == null) {
            return null;
        }
        if ("MALLA".equalsIgnoreCase(trayectoriaAcademicaContextoBean.getOrigenContextoAsistente())) {
			StringBuilder resumen = new StringBuilder("La orientación se abrió desde el Mapa curricular dinámico");
            if (trayectoriaAcademicaContextoBean.getNombreUdContexto() != null) {
                resumen.append(" para la UD ").append(trayectoriaAcademicaContextoBean.getNombreUdContexto());
            }
            if (trayectoriaAcademicaContextoBean.getClaveUdContexto() != null) {
                resumen.append(" (").append(trayectoriaAcademicaContextoBean.getClaveUdContexto()).append(")");
            }
            resumen.append('.');
            return resumen.toString();
        }
        return "La orientación se abrió desde historial académico para interpretar el impacto del antecedente escolar en el proceso activo.";
    }

    public String getDetalleContextoOrigen() {
        if (trayectoriaAcademicaContextoBean == null) {
            return null;
        }
        if ("MALLA".equalsIgnoreCase(trayectoriaAcademicaContextoBean.getOrigenContextoAsistente())) {
            StringBuilder detalle = new StringBuilder();
            if (trayectoriaAcademicaContextoBean.getEstadoUdContexto() != null) {
                detalle.append("Estado: ").append(trayectoriaAcademicaContextoBean.getEstadoUdContexto());
            }
            if (trayectoriaAcademicaContextoBean.getTipoUdContexto() != null) {
                if (detalle.length() > 0) {
                    detalle.append(" | ");
                }
                detalle.append("Tipo: ").append(trayectoriaAcademicaContextoBean.getTipoUdContexto());
            }
            if (trayectoriaAcademicaContextoBean.getMotivoUdContexto() != null) {
                if (detalle.length() > 0) {
                    detalle.append(" | ");
                }
                detalle.append("Motivo: ").append(trayectoriaAcademicaContextoBean.getMotivoUdContexto());
            }
            return detalle.toString();
        }
        return trayectoriaAcademicaContextoBean.getMotivoUdContexto();
    }

    public String getTituloPanelContextual() {
        return "Asistente virtual";
    }

    public void actualizarDiagnosticoMotor() {
        if (asistenteInscripcionService == null || idPersonaObjetivo == null) {
            return;
        }
        try {
            // La situación cambia con el historial; se reconstruye el contexto antes de recalcular V2.
            contexto = asistenteInscripcionService.obtenerContextoAsistido(idPersonaObjetivo);
			cargarResultadoEvaluacionV2();
			semestres.clear();
			construirSemestres();
            inicializarRespuestasContextuales();
			registrarResumenAplicacionV2();
        } catch (InscripcionException e) {
            logger.warn("No fue posible actualizar el diagnóstico V2 del asistente curricular.", e);
            mensajeError = "No fue posible actualizar el diagnóstico académico.";
        } catch (Exception e) {
            logger.warn("Error inesperado al actualizar el diagnóstico V2 del asistente curricular.", e);
            mensajeError = "Ocurrió un error al actualizar el diagnóstico académico.";
        }
    }

    public List<String> getAccionesPanelContextual() {
        List<String> acciones = new ArrayList<String>();
        if (vistaGestor) {
            acciones.add("Resumen técnico");
            acciones.add("Regla aplicada");
            acciones.add("Paquete de evidencia");
            acciones.add("Mensaje sugerido");
            return acciones;
        }
        if (esPeriodoCursamiento()) {
            acciones.add("¿Cómo voy?");
            acciones.add("¿Qué debo cuidar?");
            acciones.add("Preparar próximo período");
            acciones.add("Consultar detalle");
            return acciones;
        }
        acciones.add("¿Qué debo elegir?");
        acciones.add("Validar seriación");
        acciones.add("Simular carga");
        acciones.add("Confirmar selección");
        return acciones;
    }

    public String getTituloSiguientePaso() {
        if (vistaGestor) {
            return "Escalar caso";
        }
        return isPermiteValidacionFinal() ? "Validar selección" : "Dar seguimiento";
    }

    public String getDescripcionSiguientePaso() {
        if (vistaGestor) {
            return "Integrar evidencia y folio";
        }
        return isPermiteValidacionFinal()
                ? "Utiliza el simulador para validar la combinación de unidades didácticas elegidas antes de pasar a inscripción."
                : "Monitorea la trayectoria activa y usa la proyección para preparar la siguiente inscripción.";
    }

    public boolean isPeriodoActivoInscripcion() {
        return isEstadoOperativoInscripcion();
    }

	/** Usa exactamente el mismo estado operativo que controla el Simulador. */
	public boolean isMostrarFactoresAtencionDiagnostico() {
		return isEstadoOperativoInscripcion();
	}

	/** Fuera de la ventana operativa se muestra el seguimiento del cursamiento. */
	public boolean isMostrarAspectosContinuidadDiagnostico() {
		return !isEstadoOperativoInscripcion();
	}

    public boolean isPermiteValidacionFinal() {
        return isEstadoOperativoInscripcion();
    }

    public boolean isMostrarTabInscripcion() {
        return isEstadoOperativoInscripcion();
    }

    public boolean isMostrarSimuladorParaEstudiante() {
        return !isEstadoOperativoBajaTemporal() || vistaGestor;
    }

    public boolean isSimuladorSoloConsulta() {
        return !isPermiteSimulacion();
    }

    public boolean isMostrarProyeccionConDatos() {
        return contexto != null
                && contexto.getEscenarios() != null
                && !contexto.getEscenarios().isEmpty();
    }

    public String getEtiquetaPeriodoInscripcion() {
        if (isEstadoOperativoInscripcion()) {
            return "Periodo activo de inscripción/reinscripción";
        }
        if (isEstadoOperativoBajaTemporal()) {
            return "Periodo activo de inscripción/reinscripción no disponible";
        }
        return "Proyección del siguiente periodo";
    }

    /** El Simulador consulta el mismo periodo objetivo que Expectativa y Proyección. */
    public String getPeriodoMostradoSimulador() {
        if (isEstadoOperativoInscripcion()) {
            String periodo = contexto == null ? null : contexto.getPeriodoActivo();
            return esPeriodoAcademicoValido(periodo) ? periodo : "Periodo activo no disponible";
        }
        return getPeriodoProyectadoExpectativa();
    }

    public String getMensajePeriodoValidacion() {
        if (isEstadoOperativoInscripcion()) {
            return vistaGestor
                    ? "El periodo de inscripción o reinscripción está activo: el estudiante puede validar y confirmar su selección."
                    : "El periodo de inscripción o reinscripción está activo: puedes validar y confirmar tu selección.";
        }
        if (isEstadoOperativoBajaTemporal()) {
            return vistaGestor
                    ? "El estudiante cuenta con baja temporal activa. No procede simulación ni validación operativa."
                    : "Actualmente cuentas con baja temporal activa. No se habilita simulación ni validación en este periodo.";
        }
        if (isEstadoOperativoCursamientoParcial()) {
            return "Simulación hipotética habilitada. La validación final permanece deshabilitada mientras la trayectoria registre bajas parciales activas.";
        }
        return "Simulación hipotética habilitada. La validación final se activará cuando exista un periodo operativo real de inscripción/reinscripción.";
    }

    public String getEstadoOperativoSimulador() {
        return contexto != null && !StringUtils.isBlank(contexto.getEstadoOperativoSimulador())
                ? contexto.getEstadoOperativoSimulador()
                : "CURSAMIENTO_PROYECCION";
    }

    public boolean isEstadoOperativoInscripcion() {
        return "INSCRIPCION_REINSCRIPCION_OPERATIVA".equalsIgnoreCase(getEstadoOperativoSimulador());
    }

    public boolean isEstadoOperativoCursamientoParcial() {
        return "CURSAMIENTO_PARCIAL".equalsIgnoreCase(getEstadoOperativoSimulador());
    }

    public boolean isEstadoOperativoBajaTemporal() {
        return "BAJA_TEMPORAL".equalsIgnoreCase(getEstadoOperativoSimulador());
    }

    public boolean isPermiteSimulacion() {
        return !isEstadoOperativoBajaTemporal();
    }

    public boolean isMostrarTabValidacion() {
        return !isEstadoOperativoBajaTemporal() || vistaGestor;
    }

    public boolean isMostrarAvisoProyeccionSimulador() {
        return !isEstadoOperativoInscripcion() && !isEstadoOperativoBajaTemporal();
    }

    /** Unifica el aviso operativo para evitar duplicar la misma condición. */
    public String getAvisoSimulador() {
        if (isEstadoOperativoInscripcion()) {
            return getMensajePeriodoValidacion();
        }
        if (vistaGestor) {
            return "La simulación es hipotética y permite preparar la carga del estudiante para el siguiente periodo. "
                    + "La validación final se habilitará cuando exista un periodo operativo real de inscripción o reinscripción.";
        }
        return "Esta simulación es hipotética y sirve para preparar tu carga. La validación final se habilitará cuando inicie un periodo operativo real de inscripción o reinscripción.";
    }

    public String getBaseSimulacion() {
        if (isEstadoOperativoInscripcion()) {
            return "Oferta académica vigente";
        }
        if (isEstadoOperativoCursamientoParcial()) {
            return vistaGestor ? "Proyección hipotética del siguiente periodo del estudiante, considerando las UD dadas de baja."
                    : "Proyección hipotética del siguiente periodo considerando las UD dadas de baja.";
        }
        return vistaGestor ? "Escenario de simulación con las UD pendientes del estudiante de periodos anteriores y la proyección del siguiente periodo."
                : "Escenario de simulación con tus UD pendientes de periodos anteriores y la proyección del siguiente periodo.";
    }

    public String getMensajeSimulacionHipotetica() {
        if (isEstadoOperativoCursamientoParcial()) {
            return vistaGestor ? "La simulación es hipotética y considera las unidades didácticas dadas de baja del estudiante como prioridad para la siguiente proyección. La validación final no está habilitada."
                    : "La simulación es hipotética y considera las unidades didácticas dadas de baja como prioridad para la siguiente proyección. La validación final no está habilitada.";
        }
        return vistaGestor ? "La simulación es hipotética y permite preparar el siguiente periodo del estudiante. La validación final no está habilitada mientras no exista un periodo operativo real de inscripción/reinscripción."
                : "La simulación es hipotética y te permite preparar el siguiente periodo. La validación final no está habilitada mientras no exista un periodo operativo real de inscripción/reinscripción.";
    }

    /** Encabezado visible, sin referir la mecánica interna de la evaluación. */
    public String getEncabezadoResultadoSimulacion() {
        if (resultadoSimulacion == null) return "";
        if (Boolean.TRUE.equals(resultadoSimulacion.getValida())) {
            return "Escenario académico válido.";
        }
        if (vistaGestor) {
            return isResultadoSimulacionEnRevision()
                    ? "La selección del estudiante requiere revisión: falta información para evaluar algunas UD."
                    : "La selección del estudiante tiene restricciones; se detallan a continuación.";
        }
        return isResultadoSimulacionEnRevision()
                ? "Tu selección requiere revisión: falta información para evaluar algunas UD."
                : "Tu selección tiene restricciones; se detallan a continuación.";
    }

    public String getClaseResultadoSimulacion() {
        if (resultadoSimulacion == null || Boolean.TRUE.equals(resultadoSimulacion.getValida())) return "simulacion-ok";
        return isResultadoSimulacionEnRevision() ? "simulacion-warning" : "simulacion-error";
    }

    public String getImpactoSiguientePeriodoVisible() {
        return vistaGestor ? "resultado hipotético; no modifica la inscripción ni la oferta del estudiante."
                : "resultado hipotético; no modifica tu inscripción ni la oferta.";
    }

    /** Agrupa causas por UD y conserva sólo la causa más específica de cada una. */
    public List<ResumenResultadoSimulacionDTO> getRestriccionesResultadoSimulacion() {
        return construirResumenesResultadoSimulacion(false);
    }

    /** Regularizar una UD seleccionada es una acción esperada, no una restricción. */
    public List<ResumenResultadoSimulacionDTO> getRegularizacionesResultadoSimulacion() {
        return construirResumenesResultadoSimulacion(true);
    }

    public boolean isResultadoSimulacionEnRevision() {
        for (ResumenResultadoSimulacionDTO resumen : construirResumenesResultadoSimulacion(false)) {
            if (resumen.isRevision()) return true;
        }
        return false;
    }

    /**
     * Agrupa los motivos por categoría. Una clave solo aparece en su categoría de mayor
     * prioridad. Las restricciones curriculares se muestran por código de motivo con su
     * propio título y texto (carga, RN 6.1.2, RN 6.4, RN 7.1, seriación…), sin un texto
     * genérico.
     */
    private List<ResumenResultadoSimulacionDTO> construirResumenesResultadoSimulacion(boolean soloRegularizaciones) {
        if (resultadoSimulacion == null || resultadoSimulacion.getMotivos() == null) return Collections.emptyList();
        Map<String, Integer> categoriaPorClave = new LinkedHashMap<String, Integer>();
        for (MotivoDecisionDTO motivo : resultadoSimulacion.getMotivos()) {
            if (motivo == null) continue;
            String categoria = categoriaResultadoSimulacion(motivo);
            List<String> claves = "RESTRICCION".equals(categoria) ? clavesExplicitasMotivo(motivo) : clavesMotivoSimulacion(motivo);
            for (String clave : claves) {
                Integer previa = categoriaPorClave.get(clave);
                if (previa == null || prioridadCategoriaResultado(categoria) > previa.intValue()) {
                    categoriaPorClave.put(clave, Integer.valueOf(prioridadCategoriaResultado(categoria)));
                }
            }
        }
        Map<String, LinkedHashSet<String>> clavesPorGrupo = new LinkedHashMap<String, LinkedHashSet<String>>();
        Map<String, MotivoDecisionDTO> motivoPorGrupo = new HashMap<String, MotivoDecisionDTO>();
        for (MotivoDecisionDTO motivo : resultadoSimulacion.getMotivos()) {
            if (motivo == null) continue;
            String categoria = categoriaResultadoSimulacion(motivo);
            boolean propio = "RESTRICCION".equals(categoria);
            String grupo = propio ? "RESTRICCION#" + StringUtils.defaultString(motivo.getCodigo()) : categoria;
            List<String> claves = propio ? clavesExplicitasMotivo(motivo) : clavesMotivoSimulacion(motivo);
            LinkedHashSet<String> visibles = new LinkedHashSet<String>();
            for (String clave : claves) {
                if (categoriaPorClave.get(clave) != null
                        && categoriaPorClave.get(clave).intValue() == prioridadCategoriaResultado(categoria)) visibles.add(clave);
            }
            if (visibles.isEmpty() && !(propio && claves.isEmpty())) continue;
            LinkedHashSet<String> acumuladas = clavesPorGrupo.get(grupo);
            if (acumuladas == null) {
                acumuladas = new LinkedHashSet<String>();
                clavesPorGrupo.put(grupo, acumuladas);
                if (propio) motivoPorGrupo.put(grupo, motivo);
            }
            acumuladas.addAll(visibles);
        }
        List<ResumenResultadoSimulacionDTO> resumenes = new ArrayList<ResumenResultadoSimulacionDTO>();
        for (Map.Entry<String, LinkedHashSet<String>> entrada : clavesPorGrupo.entrySet()) {
            boolean regularizacion = "REGULARIZACION".equals(entrada.getKey());
            if (regularizacion != soloRegularizaciones) continue;
            MotivoDecisionDTO propio = motivoPorGrupo.get(entrada.getKey());
            if (propio != null) {
                resumenes.add(crearResumenMotivoPropio(propio, entrada.getValue()));
            } else if (!entrada.getValue().isEmpty()) {
                resumenes.add(crearResumenResultadoSimulacion(entrada.getKey(), entrada.getValue()));
            }
        }
        return resumenes;
    }

    /** Restricción con el título y el texto del propio motivo; las claves se muestran una sola vez. */
    private ResumenResultadoSimulacionDTO crearResumenMotivoPropio(MotivoDecisionDTO motivo, Set<String> claves) {
        String detalle = StringUtils.defaultString(motivo.getMensajeDetallado()).trim();
        int corte = detalle.indexOf(" Claves:");
        if (corte < 0) corte = detalle.indexOf(" Clave:");
        if (corte >= 0) detalle = detalle.substring(0, corte).trim();
        detalle = adaptarNarrativaGestor(detalle);
        String titulo = StringUtils.isBlank(motivo.getMensajeCorto()) ? "Restricción curricular" : motivo.getMensajeCorto();
        if (claves == null || claves.isEmpty()) {
            return new ResumenResultadoSimulacionDTO(titulo, StringUtils.removeEnd(detalle, "."), false, null);
        }
        return new ResumenResultadoSimulacionDTO(titulo, StringUtils.removeEnd(detalle, "."), false,
                StringUtils.join(claves, ", "));
    }

    /** Claves indicadas por el propio motivo ("Clave:"/"Claves:"); vacío si el motivo es de la selección completa. */
    private List<String> clavesExplicitasMotivo(MotivoDecisionDTO motivo) {
        String detalle = StringUtils.defaultString(motivo.getMensajeDetallado());
        if (detalle.indexOf("Claves:") < 0 && detalle.indexOf("Clave:") < 0) return Collections.emptyList();
        return clavesMotivoSimulacion(motivo);
    }

    private String categoriaResultadoSimulacion(MotivoDecisionDTO motivo) {
        String codigo = StringUtils.defaultString(motivo.getCodigo()).toUpperCase(Locale.ROOT);
        String detalle = StringUtils.defaultString(motivo.getMensajeDetallado()).toUpperCase(Locale.ROOT);
        if ("REPROBACION_ACUMULADA".equals(codigo)) return "REGULARIZACION";
        if ("SIN_OFERTA".equals(codigo)) return "SIN_OFERTA";
        if ("OPTATIVA_MISMA_CLAVE".equals(codigo)) return "OPTATIVA_REPETIDA";
        if (codigo.contains("DATOS_INSUFICIENTES") || codigo.contains("NO_DETERMINADO")
                || codigo.contains("REVISION") || detalle.contains("NO FUE POSIBLE CONFIRMAR")
                || detalle.contains("NO FUE POSIBLE DETERMINAR")) return "REVISION";
        return "RESTRICCION";
    }

    private int prioridadCategoriaResultado(String categoria) {
        if ("REVISION".equals(categoria)) return 4;
        if ("SIN_OFERTA".equals(categoria)) return 3;
        if ("RESTRICCION".equals(categoria)) return 2;
        return 1;
    }

    private List<String> clavesMotivoSimulacion(MotivoDecisionDTO motivo) {
        String detalle = StringUtils.defaultString(motivo.getMensajeDetallado());
        int indice = detalle.indexOf("Claves:");
        int longitud = "Claves:".length();
        if (indice < 0) {
            indice = detalle.indexOf("Clave:");
            longitud = "Clave:".length();
        }
        if (indice < 0) return clavesSeleccionadasSimulador();
        String texto = detalle.substring(indice + longitud).replace('.', ' ').trim();
        if (StringUtils.isBlank(texto)) return clavesSeleccionadasSimulador();
        List<String> claves = new ArrayList<String>();
        for (String clave : texto.split(",")) {
            if (!StringUtils.isBlank(clave)) claves.add(clave.trim());
        }
        return claves.isEmpty() ? clavesSeleccionadasSimulador() : claves;
    }

    /** Las restricciones agregadas conservan las claves seleccionadas cuando el motivo no las detalla. */
    private List<String> clavesSeleccionadasSimulador() {
        if (resultadoSimulacion == null || resultadoSimulacion.getUnidadesSeleccionadas() == null
                || resultadoSimulacion.getUnidadesSeleccionadas().isEmpty()) {
            return Collections.singletonList("Clave no disponible");
        }
        Set<Long> seleccionadas = new LinkedHashSet<Long>(resultadoSimulacion.getUnidadesSeleccionadas());
        List<String> claves = new ArrayList<String>();
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila != null && fila.getUdId() != null && seleccionadas.contains(fila.getUdId())
                    && !StringUtils.isBlank(fila.getClave()) && !claves.contains(fila.getClave())) {
                claves.add(fila.getClave());
            }
        }
        return claves.isEmpty() ? Collections.singletonList("Clave no disponible") : claves;
    }

    private ResumenResultadoSimulacionDTO crearResumenResultadoSimulacion(String categoria, Set<String> claves) {
        List<String> lista = new ArrayList<String>(claves);
        String clavesVisibles = StringUtils.join(lista, ", ");
        boolean plural = lista.size() != 1;
        if ("REGULARIZACION".equals(categoria)) {
            return new ResumenResultadoSimulacionDTO("Incluyes UD para regularizar", clavesVisibles, false);
        }
        if ("SIN_OFERTA".equals(categoria)) {
            return new ResumenResultadoSimulacionDTO("UD sin oferta en el periodo",
                    plural ? "no tienen oferta disponible" : "no tiene oferta disponible", false, clavesVisibles);
        }
        if ("REVISION".equals(categoria)) {
            return new ResumenResultadoSimulacionDTO("Información en revisión",
                    plural ? "no fue posible confirmar los datos necesarios para evaluar estas UD"
                            : "no fue posible confirmar los datos necesarios para evaluar esta UD",
                    true, clavesVisibles);
        }
        if ("OPTATIVA_REPETIDA".equals(categoria)) {
            return new ResumenResultadoSimulacionDTO("Optativa repetida",
                    "la misma UD optativa no puede inscribirse más de una vez en el periodo",
                    false, clavesVisibles);
        }
        return new ResumenResultadoSimulacionDTO("Restricción curricular",
                "revisa su detalle en el mapa curricular", false, clavesVisibles);
    }

    public List<String> getMensajesClaveContextuales() {
        if (contexto == null) {
            return Collections.emptyList();
        }
        List<String> mensajes = new ArrayList<String>();
        if (vistaGestor) {
            mensajes.add("Situación académica del estudiante: " + contexto.getSituacionAcademicaPeriodo() + ".");
            mensajes.add("Riesgo general estimado: " + (contexto.getRiesgos() != null ? contexto.getRiesgos().getNivelRiesgo() : "Sin clasificar") + ".");
            mensajes.add(esPeriodoCursamiento()
                    ? "El foco está en seguimiento y evidencia; no en ejecución directa de inscripción."
                    : "El foco está en la revisión técnica de la propuesta de inscripción.");
            return mensajes;
        }
        mensajes.add(getResumenDiagnosticoAsistenteVirtual());
        return mensajes;
    }

    public void simularSeleccion() {
        indicePestanaActiva = getIndicePestanaSimulador();
        try {
            Long idPersona = idPersonaObjetivo != null ? idPersonaObjetivo : idPersonaEnSesion();
            resultadoSimulacion = simuladorCurricularV2Service.simularSombra(idPersona, obtenerUnidadesSeleccionadas());
            aplicarResultadoInterbloqueSimulacion();
        } catch (InscripcionException e) {
            logger.error("Error al simular selección asistida.", e);
            mensajeError = e.getMessage();
        } catch (Exception e) {
            logger.error("Error inesperado al simular selección asistida.", e);
            mensajeError = "Ocurrió un error al simular la selección.";
        }
    }

    private void aplicarResultadoInterbloqueSimulacion() {
        if (resultadoSimulacion == null || resultadoSimulacion.getEvaluacionCurricularV2() == null) return;
        for (DecisionUnidadCurricularV2DTO decision : resultadoSimulacion.getEvaluacionCurricularV2().getDecisiones()) {
            if (decision == null || decision.getIdPrograma() == null) continue;
            FilaAsistidaDTO fila = buscarFila(decision.getIdPrograma());
            if (fila == null) continue;
            if ("PENDIENTE_POR_SERIACION".equals(decision.getEstadoOperativoInterbloque())) {
                aplicarPendientePorSeriacion(fila);
            }
        }
    }

    public String getAvisoSeleccionInterbloque() { return avisoSeleccionInterbloque; }

    public void validarSeleccionFinal() {
        indicePestanaActiva = getIndicePestanaSimulador();
        try {
            Long idPersona = idPersonaObjetivo != null ? idPersonaObjetivo : idPersonaEnSesion();
            resultadoSimulacion = asistenteInscripcionService.validarSeleccionFinal(idPersona, obtenerUnidadesSeleccionadas());
            // La validación conserva la selección y cambia sólo la vista dentro
            // de la misma pestaña de Simulador.
            mostrarRevisionSeleccion = true;
        } catch (InscripcionException e) {
            logger.error("Error al validar selección final asistida.", e);
            mensajeError = e.getMessage();
        } catch (Exception e) {
            logger.error("Error inesperado al validar selección final asistida.", e);
            mensajeError = "Ocurrió un error al validar la selección final.";
        }
    }

    public void regresarASimulador() {
        mostrarRevisionSeleccion = false;
        indicePestanaActiva = getIndicePestanaSimulador();
    }

    /**
     * Entrega a inscripción únicamente una selección que acaba de superar la
     * validación final. La pantalla destino vuelve a consultar y validar su
     * propia oferta antes de marcar las UD, por lo que no se confía en datos
     * persistidos ni en parámetros de URL.
     */
    public String continuarInscripcion() {
        if (vistaGestor || !isPermiteValidacionFinal()) {
            mensajeError = "La inscripción sólo puede continuarse durante un periodo operativo activo.";
            return null;
        }
        try {
            Long idPersona = idPersonaObjetivo != null ? idPersonaObjetivo : idPersonaEnSesion();
            List<Long> seleccion = new ArrayList<Long>(obtenerUnidadesSeleccionadas());
            resultadoSimulacion = asistenteInscripcionService.validarSeleccionFinal(idPersona, seleccion);
            if (!Boolean.TRUE.equals(resultadoSimulacion.getValida())) {
                mostrarRevisionSeleccion = true;
                return null;
            }
            getSessionMap().put(SESION_PRESELECCION_INSCRIPCION, seleccion);
            NavegacionCurricularUtil.redirigirRelativo("/views/private/gestionAprendizaje/alumnoView/inscripcion.xhtml");
            return null;
        } catch (InscripcionException e) {
            logger.error("Error al preparar la inscripción desde el asistente.", e);
            mensajeError = e.getMessage();
        } catch (Exception e) {
            logger.error("Error inesperado al preparar la inscripción desde el asistente.", e);
            mensajeError = "No fue posible preparar la selección para inscripción.";
        }
        return null;
    }

    public boolean isMostrarRevisionSeleccion() {
        return mostrarRevisionSeleccion;
    }

    public void toggleDetalle(FilaAsistidaDTO fila) {
        indicePestanaActiva = getIndicePestanaSimulador();
        if (fila != null) {
            boolean mostrar = !Boolean.TRUE.equals(fila.getDetalleVisible());
            cerrarDetallesMismoSemestre(fila);
            fila.setDetalleVisible(Boolean.valueOf(mostrar));
        }
    }

    private void cerrarDetallesMismoSemestre(FilaAsistidaDTO filaObjetivo) {
        if (filaObjetivo == null || semestres == null) {
            return;
        }
        for (SemestreAsistidoDTO semestre : semestres) {
            if (semestre.getFilas() == null || !semestre.getFilas().contains(filaObjetivo)) {
                continue;
            }
            for (FilaAsistidaDTO fila : semestre.getFilas()) {
                if (fila != null) {
                    fila.setDetalleVisible(Boolean.FALSE);
                }
            }
            return;
        }
    }

    private List<Long> obtenerUnidadesSeleccionadas() {
        List<Long> seleccionadas = new ArrayList<Long>();
        for (SemestreAsistidoDTO semestre : semestres) {
            if (semestre.getFilas() == null) {
                continue;
            }
            for (FilaAsistidaDTO fila : semestre.getFilas()) {
                if (Boolean.TRUE.equals(fila.getSeleccionada()) && fila.getUdId() != null) {
                    seleccionadas.add(fila.getUdId());
                }
            }
        }
        return seleccionadas;
    }

    public String obtenerClaseEstado(String estado) {
        if (estado == null) {
            return "";
        }
        if ("ACREDITADA".equalsIgnoreCase(estado) || "RECOMENDADA".equalsIgnoreCase(estado)
                || "ELEGIBLE".equalsIgnoreCase(estado) || "REQUERIDA".equalsIgnoreCase(estado)) {
            return "estado-ok";
        }
        if ("OPCIONAL".equalsIgnoreCase(estado) || "ALTERNATIVA".equalsIgnoreCase(estado)) {
            return "estado-opcional";
        }
        if ("REPROBADA".equalsIgnoreCase(estado) || "NO_ACREDITADA".equalsIgnoreCase(estado)) {
            return "estado-alerta";
        }
        if ("POR_CURSAR".equalsIgnoreCase(estado)) {
            return "estado-neutro";
        }
        if ("PRIORITARIA".equalsIgnoreCase(estado)) {
            return "estado-prioritaria";
        }
        if ("BLOQUEADA".equalsIgnoreCase(estado)) {
            return "estado-bloqueada";
        }
        if ("CONDICIONADA".equalsIgnoreCase(estado)) {
            return "estado-condicionada";
        }
        return "estado-neutro";
    }

    public String obtenerClaseRiesgo() {
        if (contexto == null || contexto.getRiesgos() == null || contexto.getRiesgos().getNivelRiesgo() == null) {
            return "riesgo-box-bajo";
        }
        String nivel = contexto.getRiesgos().getNivelRiesgo();
        if ("ALTO".equalsIgnoreCase(nivel)) {
            return "riesgo-box-alto";
        }
        if ("MEDIO".equalsIgnoreCase(nivel)) {
            return "riesgo-box-medio";
        }
        return "riesgo-box-bajo";
    }

    public String getEtiquetaNivelRiesgoPanel() {
        return getDiagnosticoRiesgoPanel();
    }

    public String getDiagnosticoRiesgoPanel() {
        switch (resolverEscenarioRiesgoPanel()) {
        case "SERIACION":
            return "Diagnóstico de trayectoria académica con seriación pendiente";
        case "BAJA":
            return "Diagnóstico de reincorporación a la trayectoria académica";
        case "REGULAR":
            return "Diagnóstico de trayectoria académica regular";
        default:
            return "Diagnóstico de trayectoria académica irregular";
        }
    }

    public String getResumenRiesgoPanel() {
        String periodo = getPeriodoReinscripcionObjetivo();
        switch (resolverEscenarioRiesgoPanel()) {
        case "SERIACION":
            return "Presentas " + getConteoAntecedentesPendientesRiesgo()
                    + " unidades didácticas con seriación pendiente que bloquean "
                    + getConteoSeriacionPanel()
                    + " unidades didácticas del próximo periodo de inscripción " + periodo + ".";
        case "BAJA":
            return "Presentas " + getConteoUdReincorporacionDisponibles()
                    + " unidades didácticas disponibles para registro en el próximo periodo de reinscripción "
                    + periodo + ".";
        case "REGULAR":
            return "Presentas " + getConteoUdDisponiblesProximoPeriodo()
                    + " unidades didácticas disponibles para registro en el próximo periodo de reinscripción "
                    + periodo + ".";
        default:
            int adeudos = resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getAdeudosVigentes() == null
                    ? getConteoUdNoAcreditadasPanel() : resultadoEvaluacionV2.getAdeudosVigentes().intValue();
            String claves = clavesAdeudosVigentes();
            return construirResumenFactoresAtencionInscripcion(adeudos, claves, periodo);
        }
    }

    public String getResumenFactoresAtencionVisible() {
        if (vistaGestor && "REGULAR".equals(resolverEscenarioRiesgoPanel())) {
            return "El estudiante cuenta con " + getConteoUdDisponiblesProximoPeriodo() + " "
                    + (getConteoUdDisponiblesProximoPeriodo() == 1 ? "unidad didáctica disponible" : "unidades didácticas disponibles")
                    + " para registro en el próximo periodo de reinscripción " + getPeriodoReinscripcionObjetivo() + ".";
        }
        return adaptarNarrativaGestor(getResumenRiesgoPanel());
    }

    public List<String> getFactoresAtencionRiesgoVisibles() {
        return adaptarNarrativaGestor(getFactoresAtencionRiesgo());
    }

    public List<String> getAspectosContinuidadRiesgoVisibles() {
        return adaptarNarrativaGestor(getAspectosContinuidadRiesgo());
    }

    private String adaptarNarrativaGestor(String texto) {
        if (!vistaGestor || StringUtils.isBlank(texto)) return texto;
        return texto.replace("Presentas ", "El estudiante presenta ")
                .replace("Tienes ", "El estudiante tiene ")
                .replace("Tu carga ", "La carga del estudiante ")
                .replace("Tu situación ", "La situación académica del estudiante ")
                .replace("tu siguiente inscripción", "la siguiente inscripción del estudiante")
                .replace("tu reinscripción", "la reinscripción del estudiante")
                .replace("tu Programa educativo", "el programa educativo del estudiante")
                .replace("tu trayectoria", "la trayectoria del estudiante")
                .replace("tus unidades didácticas", "las unidades didácticas del estudiante")
                .replace("tus UD", "las UD del estudiante")
                .replace("Puedes ", "El estudiante puede ")
                .replace("puedes ", "el estudiante puede ")
                .replace("Debes ", "El estudiante debe ")
                .replace("debes ", "el estudiante debe ")
                .replace("Inclúyelas ", "Se sugiere incluirlas ")
                .replace("Inclúyela ", "Se sugiere incluirla ")
                .replace("Te faltan ", "Al estudiante le faltan ")
                .replace("a tu regularización", "a la regularización del estudiante")
                .replace("regularizarte", "regularizarse")
                .replace("Seleccionaste ", "El estudiante seleccionó ")
                .replace("tus pendientes", "sus pendientes")
                .replace("tu semestre de referencia", "su semestre de referencia")
                .replace("tu programa educativo", "su programa educativo")
                .replace("Al reincorporarte", "Al reincorporarse");
    }

    /** Texto visible del Simulador: la acción no debe dirigirse al personal que consulta. */
    /** Frases completas de acciones y riesgos del Simulador (generadas en servicio) en tercera persona. */
    private static final String[][] TEXTOS_SIMULADOR_GESTOR = {
            { "Puedes incluirla si tu carga lo permite; no es necesaria para cubrir la carga mínima del periodo.",
                    "El estudiante puede incluirla si su carga lo permite; no es necesaria para cubrir la carga mínima del periodo." },
            { "Considérala dentro de tu planeación porque sigue siendo necesaria para cubrir el Programa educativo.",
                    "Se sugiere considerarla dentro de la planeación del estudiante porque sigue siendo necesaria para cubrir el Programa educativo." },
            { "Puedes recursarla, pero no estás obligado a cursar esa misma UD electiva para continuar con otra válida.",
                    "El estudiante puede recursarla, pero no está obligado a cursar esa misma UD electiva para continuar con otra válida." },
            { "Puedes incorporarla a tu selección.", "El estudiante puede incorporarla a su selección." },
            { "Consulta la orientación institucional para revisar tu caso.",
                    "Se sugiere consultar la orientación institucional para revisar el caso del estudiante." },
            { "Podrías retrasar tu regularización académica si no la inscribes.",
                    "El estudiante podría retrasar su regularización académica si no la inscribe." },
            { "Podrías dejar pendiente un componente obligatorio del Programa educativo si la sigues postergando.",
                    "El estudiante podría dejar pendiente un componente obligatorio del Programa educativo si la sigue postergando." },
            { "Podrías afectar el desbloqueo de UD consecuentes.", "El estudiante podría afectar el desbloqueo de UD consecuentes." } };

    /** Riesgo del detalle del Simulador con la perspectiva de la vista. */
    public String getRiesgoVisible(FilaAsistidaDTO fila) {
        String riesgo = fila == null ? null : fila.getRiesgoSiNoSeInscribe();
        if (StringUtils.isBlank(riesgo)) return "Sin riesgo adicional identificado.";
        return adaptarAccionSugeridaGestor(riesgo);
    }

    public String adaptarAccionSugeridaGestor(String accion) {
        if (!vistaGestor || StringUtils.isBlank(accion)) return accion;
        for (String[] texto : TEXTOS_SIMULADOR_GESTOR) {
            if (texto[0].equals(accion.trim())) return texto[1];
        }
        return accion.replace("Acredita tus UD", "El estudiante debe acreditar las UD")
                .replace("Conviene incluirla para fortalecer tu avance curricular.",
                        "Se sugiere incluirla para fortalecer el avance curricular del estudiante.")
                .replace("en tu carga de regularización", "en la carga de regularización del estudiante")
                .replace("en tu carga cuando tenga oferta", "en la carga del estudiante cuando tenga oferta")
                .replace("en tu carga mínima", "en la carga mínima del estudiante")
                .replace("en tu carga", "en la carga del estudiante")
                .replace("Inclúyela", "Se sugiere incluirla")
                .replace("Inclúyelo", "Se sugiere incluirlo")
                .replace("Incluye", "Se sugiere incluir")
                .replace("Consulta", "Se consulta")
                .replace("Revisa", "Se revisa")
                .replace("Acredita", "El estudiante debe acreditar")
                .replace("tu avance curricular", "el avance curricular del estudiante")
                .replace("tu trayectoria", "la trayectoria del estudiante")
                .replace("tus unidades didácticas", "las unidades didácticas del estudiante")
                .replace("tus UD", "las UD del estudiante");
    }

    private List<String> adaptarNarrativaGestor(List<String> textos) {
        if (textos == null || textos.isEmpty()) return Collections.emptyList();
        List<String> adaptados = new ArrayList<String>();
        for (String texto : textos) adaptados.add(adaptarNarrativaGestor(texto));
        return adaptados;
    }

    static String construirResumenFactoresAtencionInscripcion(int adeudos, String claves, String periodo) {
        if (adeudos <= 0) {
            return "No se identifican adeudos vigentes de regularización en la evaluación disponible.";
        }
        String detalle = StringUtils.isBlank(claves) ? "" : " (" + claves + ")";
        if (adeudos >= 4) {
            return "Tienes " + describirUnidades(adeudos) + " reprobadas pendientes de regularizar" + detalle
                    + ". Tu carga se limita a regularización.";
        }
        if (adeudos == 1) {
            return "Tienes 1 unidad didáctica reprobada pendiente de regularizar" + detalle
                    + ". Inclúyela en tu siguiente inscripción " + periodo + " cuando tenga oferta.";
        }
        return "Tienes " + adeudos + " unidades didácticas reprobadas pendientes de regularizar" + detalle
                + ". Inclúyelas en tu siguiente inscripción " + periodo + " cuando tengan oferta.";
    }

    /**
     * Prioridades 16-1e. La alerta usa los adeudos vigentes de V2, no el
     * diagnóstico histórico de riesgo que mezclaba causas de trayectoria.
     */
    public boolean isMostrarAlertaRegularizacionV16() {
        return getAdeudosVigentesParaAlertaV16() > 0;
    }

    public String getTituloAlertaRegularizacionV16() {
        return vistaGestor ? "Atención para la inscripción del estudiante" : "Atención para tu inscripción";
    }

    public List<String> getMensajesAlertaRegularizacionV16() {
        int adeudos = getAdeudosVigentesParaAlertaV16();
        if (adeudos <= 0) return Collections.emptyList();
        List<String> mensajes = new ArrayList<String>();
        if (vistaGestor) {
            mensajes.add("Tener unidades didácticas reprobadas o pendientes restringe la inscripción del estudiante, en tanto no regularice su situación mediante recursamiento y acreditación.");
            mensajes.add("Acumular unidades didácticas pendientes reduce las posibilidades de avance; se recomienda dar prioridad a las unidades pendientes en la inscripción del estudiante.");
        } else {
            mensajes.add("Tener UD reprobadas o pendientes restringe tu inscripción, en tanto no regularices tu situación recursando y aprobando.");
            mensajes.add("Acumular UD pendientes reduce tus posibilidades de avance; por lo que se recomienda dar prioridad en tu inscripción a UD pendientes.");
        }
        if (adeudos >= 4) {
            mensajes.add(vistaGestor
                    ? "El estudiante tiene 4 o más unidades reprobadas. En este periodo solo puede inscribir unidades para regularizarse: reprobadas, pendientes por baja y obligatorias de semestres anteriores."
                    : "Tienes 4 o más unidades reprobadas. En este periodo solo puedes inscribir unidades para regularizarte: reprobadas, pendientes por baja y obligatorias de semestres anteriores.");
        } else if (hayAdeudoSinOfertaParaAlertaV16()) {
            if (hayObligatoriaAnteriorAdmisibleV16()) {
                mensajes.add(vistaGestor
                        ? "Primero el estudiante deberá incluir las obligatorias de semestres anteriores que nunca inscribió; si las UD pendientes no se ofertan en el siguiente periodo, puede elegir obligatorias no seriadas y optativas para avanzar en sus créditos."
                        : "Primero deberás incluir las obligatorias de semestres anteriores que nunca inscribiste; si las UD pendientes no se ofertan en el siguiente periodo, puedes elegir obligatorias no seriadas y optativas para avanzar en tus créditos.");
            } else {
                mensajes.add(vistaGestor
                        ? "Si las UD pendientes del estudiante no se ofertan en el siguiente periodo, puede elegir obligatorias no seriadas y optativas para avanzar en sus créditos."
                        : "Si las UD pendientes no se ofertan en el siguiente periodo, puedes elegir obligatorias no seriadas y optativas para avanzar en tus créditos.");
            }
        }
        return mensajes;
    }

    private int getAdeudosVigentesParaAlertaV16() {
        if (resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getAdeudosVigentes() != null) {
            return Math.max(0, resultadoEvaluacionV2.getAdeudosVigentes().intValue());
        }
        return Math.max(0, getConteoUdPendientesPanel());
    }

    private boolean hayAdeudoSinOfertaParaAlertaV16() {
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila != null && esAdeudoVigente(fila) && !Boolean.TRUE.equals(fila.getOfertada())) return true;
        }
        return false;
    }

    private boolean hayObligatoriaAnteriorAdmisibleV16() {
        if (resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getDecisiones() == null) return false;
        for (DecisionUnidadCurricularV2DTO decision : resultadoEvaluacionV2.getDecisiones()) {
            if (decision != null && decision.getMotivos().contains(CodigoMotivoCurricularV2.RUTA_REGULARIZACION_NUNCA_INSCRITA)) return true;
        }
        return false;
    }

    private boolean esAdeudoVigente(FilaAsistidaDTO fila) {
        return fila != null && ("REPROBADA".equalsIgnoreCase(fila.getEstatusHistorico())
                || "NO_ACREDITADA".equalsIgnoreCase(fila.getEstatusHistorico()));
    }

    private String clavesAdeudosVigentes() {
        if (resultadoEvaluacionV2 != null) {
            // Adeudos vigentes en el orden de RN 6.3 b / 4.2 (mismo cálculo que el Hub).
            return StringUtils.join(IdentidadCurricularV2Util.prioritariasPorClave(resultadoEvaluacionV2), ", ");
        }
        List<String> claves = new ArrayList<String>();
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila != null && ("REPROBADA".equalsIgnoreCase(fila.getEstatusHistorico())
                    || "NO_ACREDITADA".equalsIgnoreCase(fila.getEstatusHistorico()))
                    && !StringUtils.isBlank(fila.getClave())) {
                claves.add(fila.getClave());
            }
        }
        Collections.sort(claves);
        return StringUtils.join(claves, ", ");
    }

    public String getTituloFactoresAtencionRiesgo() {
		return "Factores de atención prioritaria";
    }

    public String getTituloPrincipalRiesgo() {
        switch (resolverEscenarioRiesgoPanel()) {
        case "SERIACION":
            return "Factores de atención por seriación curricular";
        case "BAJA":
            return "Factores de reincorporación y oferta";
        default:
            return "Factores de atención";
        }
    }

    public boolean isMostrarTituloFactoresAtencionRiesgo() {
        return !StringUtils.equals(getTituloPrincipalRiesgo(), getTituloFactoresAtencionRiesgo());
    }

    public List<String> getFactoresAtencionRiesgo() {
        List<String> factores = new ArrayList<String>();
        String periodo = getPeriodoReinscripcionObjetivo();
        switch (resolverEscenarioRiesgoPanel()) {
        case "SERIACION":
            factores.add(vistaGestor
                    ? "Acreditar las unidades didácticas antecedentes es requisito obligatorio para desbloquear las unidades didácticas subsecuentes del programa educativo del estudiante."
                    : "Acreditar las unidades didácticas antecedentes es requisito obligatorio para desbloquear las unidades didácticas subsecuentes de tu Programa educativo.");
            factores.add(vistaGestor
                    ? "El estudiante debe integrar como máxima prioridad en su reinscripción " + periodo + " las unidades didácticas seriadas pendientes, siempre y cuando cuenten con oferta académica activa."
                    : "Debes integrar como máxima prioridad en tu reinscripción " + periodo + " las unidades didácticas seriadas pendientes, siempre y cuando cuenten con oferta académica activa.");
            break;
        case "BAJA":
            factores.add(vistaGestor
                    ? "Al reincorporarse, es prioritario revisar la oferta educativa vigente para el próximo periodo de reinscripción " + periodo + " y registrar las unidades didácticas que reactiven el avance académico del estudiante."
                    : "Al reincorporarte, es prioritario revisar la oferta educativa vigente para el próximo periodo de reinscripción " + periodo + " y registrar las unidades didácticas que reactiven tu avance académico.");
			factores.add(vistaGestor
					? "Si alguna unidad didáctica del Mapa curricular dinámico del estudiante no se encuentra ofertada en este periodo, el estudiante puede seleccionar unidades didácticas optativas para mantener su estatus activo."
					: "Si alguna unidad didáctica de tu Mapa curricular dinámico no se encuentra ofertada en este periodo, puedes seleccionar unidades didácticas optativas para mantener tu estatus de estudiante activo.");
            break;
        case "REGULAR":
            factores.add(vistaGestor
                    ? "Si el estudiante mantiene su condición regular tendrá la oportunidad de inscribir la totalidad de unidades didácticas correspondientes a su semestre en el periodo de inscripción activo."
                    : "Tu situación académica es regular y te permite seleccionar las unidades didácticas correspondientes a tu bloque o semestre en el periodo de inscripción activo.");
            break;
        default:
            factores.add(vistaGestor
                    ? "Contar con unidades didácticas reprobadas o pendientes puede restringir el registro del estudiante a unidades didácticas del siguiente año académico."
                    : "Contar con unidades didácticas reprobadas o pendientes puede restringir el registro a unidades didácticas del siguiente año académico.");
            factores.add(vistaGestor
                    ? "Si alguna unidad didáctica reprobada o pendiente del estudiante no cuenta con oferta en el periodo de reinscripción, el estudiante puede registrar unidades didácticas optativas para mantener su estatus activo."
                    : "Si alguna de tus unidades didácticas reprobadas o pendientes no cuenta con oferta en el periodo de reinscripción, puedes registrar unidades didácticas optativas para mantenerte como estudiante activo.");
            break;
        }
        return factores;
    }

    public String getTituloContinuidadRiesgo() {
        return vistaGestor ? "Aspectos clave para la continuidad de su trayectoria"
                : "Aspectos clave para la continuidad de tu trayectoria";
    }

    public List<String> getAspectosContinuidadRiesgo() {
        List<String> aspectos = new ArrayList<String>();
        switch (resolverEscenarioRiesgoPanel()) {
        case "SERIACION":
            aspectos.add(vistaGestor
                    ? "Mientras el estudiante no acredite una unidad didáctica antecedente, no podrá inscribir las unidades didácticas que dependen de ella."
                    : "Mientras no acredites una unidad didáctica antecedente, no podrás inscribir las unidades didácticas que dependen de ella.");
            aspectos.add(vistaGestor
                    ? "Si la unidad didáctica antecedente no tiene oferta en el periodo, el estudiante podrá inscribir otras unidades didácticas que no dependan de ella para mantener la continuidad de su trayectoria."
                    : "Si la unidad didáctica antecedente no tiene oferta en el periodo, podrás inscribir otras unidades didácticas que no dependan de ella para mantener la continuidad de tu trayectoria.");
            break;
        case "BAJA":
            aspectos.add(vistaGestor
                    ? "La reincorporación continua del estudiante favorece la conclusión de su plan de estudios dentro del plazo máximo."
                    : "Reincorporarte de forma continua te ayuda a concluir tu plan de estudios dentro del plazo máximo.");
            aspectos.add(vistaGestor
                    ? "Se recomienda planificar la carga académica del estudiante considerando el tiempo disponible para asegurar la acreditación de las unidades didácticas registradas en su reingreso."
                    : "Te recomendamos planificar tu carga académica considerando el tiempo disponible para asegurar la acreditación de las unidades didácticas registradas en tu reingreso.");
            break;
        case "REGULAR":
            aspectos.add(vistaGestor
                    ? "Acreditar las unidades didácticas registradas en este periodo le permitirá mantener su trayectoria académica sin restricciones para los siguientes años académicos."
                    : "Acreditar las unidades didácticas registradas en este periodo te permitirá mantener tu trayectoria académica sin restricciones para los siguientes años académicos.");
            aspectos.add(vistaGestor
                    ? "Concluir satisfactoriamente su carga del periodo activo asegura el cumplimiento en tiempo y forma de los créditos acumulados de su Programa educativo."
                    : "Concluir satisfactoriamente tu carga del periodo activo asegura el cumplimiento en tiempo y forma de los créditos acumulados de tu Programa educativo.");
            break;
        default:
            aspectos.add(vistaGestor
                    ? "Acumular unidades didácticas no acreditadas reduce la carga que el estudiante puede registrar; con 4 o más, solo podrá inscribir unidades didácticas para regularizar. Deben integrarse como prioridad cuando tengan oferta."
                    : "Acumular unidades didácticas no acreditadas reduce la carga que puedes registrar; con 4 o más, solo podrás inscribir unidades didácticas para regularizar. Intégralas como prioridad cuando tengan oferta.");
            break;
        }
        return aspectos;
    }

    private String resolverEscenarioRiesgoPanel() {
        return resolverEscenarioAsistente();
    }

    /**
     * La evaluacion curricular clasifica el caso y construye el panel para ambos perfiles.
     * El bean conserva la regla local solo como degradación controlada si V2 no responde.
     */
    private String resolverEscenarioAsistente() {
        if (getConteoSeriacionPanel() > 0) {
            return "SERIACION";
        }
        if (isEscenarioBajaTemporalOParcial()) {
            return "BAJA";
        }
        if (isEstudianteRegularContexto()) {
            return "REGULAR";
        }
        return "IRREGULAR";
    }

    private String getPeriodoReinscripcionObjetivo() {
        return formatearPeriodoAcademico(contexto != null ? contexto.getPeriodoActivo() : null, esPeriodoCursamiento() ? 1 : 0);
    }

    private int getConteoUdReprobadasOfertadasSiguientePeriodo() {
        int total = 0;
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (esFilaPendienteRiesgo(fila) && Boolean.TRUE.equals(fila.getSeleccionable())) {
                total++;
            }
        }
        return total;
    }

    private int getConteoUdReprobadasSiguienteAnioEscolar() {
        return Math.max(0, getConteoAntecedentesPendientesRiesgo() - getConteoUdReprobadasOfertadasSiguientePeriodo());
    }

    private int getConteoUdDisponiblesProximoPeriodo() {
        int total = 0;
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila != null && !esUnidadOpcionalLibre(fila) && Boolean.TRUE.equals(fila.getSeleccionable())) {
                total++;
            }
        }
        return total;
    }

    private int getConteoUdReincorporacionDisponibles() {
        int total = 0;
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (esFilaBaja(fila) && Boolean.TRUE.equals(fila.getSeleccionable())) {
                total++;
            }
        }
        return total;
    }

    private String formatearPeriodoAcademico(String periodoRaw, int offset) {
        String limpio = StringUtils.trimToNull(periodoRaw);
        if (limpio == null) {
            return "próximo periodo";
        }
        String digitos = limpio.replaceAll("[^0-9]", "");
        if (digitos.length() == 1) {
            int termino = Character.getNumericValue(digitos.charAt(0));
            Calendar calendar = Calendar.getInstance();
            int anio = calendar.get(Calendar.YEAR);
            int terminoActual = calendar.get(Calendar.MONTH) >= Calendar.JULY ? 2 : 1;
            if (termino < terminoActual) {
                anio++;
            }
            while (offset > 0) {
                if (termino >= 2) {
                    anio++;
                    termino = 1;
                } else {
                    termino++;
                }
                offset--;
            }
            return anio + "-" + termino;
        }
        if (digitos.length() < 5) {
            return limpio;
        }
        int termino = Character.getNumericValue(digitos.charAt(digitos.length() - 1));
        int anio;
        try {
            anio = Integer.parseInt(digitos.substring(0, digitos.length() - 1));
        } catch (NumberFormatException ex) {
            return limpio;
        }
        if (termino <= 0) {
            termino = 1;
        }
        int desplazamiento = Math.max(0, offset);
        while (desplazamiento > 0) {
            if (termino >= 2) {
                anio++;
                termino = 1;
            } else {
                termino++;
            }
            desplazamiento--;
        }
        return anio + "-" + termino;
    }

    private int getConteoAntecedentesPendientesRiesgo() {
        int total = getConteoUdNoAcreditadasPanel() + getConteoUdOmisionesPanel();
        return total > 0 ? total : getConteoUdPendientesPanel();
    }

    private boolean esFilaNoAcreditada(FilaAsistidaDTO fila) {
        return esFilaNoAcreditadaPrioritaria(fila);
    }

    private boolean esFilaPendienteRiesgo(FilaAsistidaDTO fila) {
        if (fila == null || esUnidadOpcionalLibre(fila)) {
            return false;
        }
        if (esFilaNoAcreditada(fila) || esFilaBaja(fila)) {
            return true;
        }
        if (fila.getEstatusHistorico() == null) {
            return false;
        }
        String estatus = fila.getEstatusHistorico().toUpperCase(Locale.ROOT);
        return estatus.contains("NO INSCRITA") || estatus.contains("NO CURSADA");
    }

    private boolean esFilaBaja(FilaAsistidaDTO fila) {
        if (fila == null || fila.getEstatusHistorico() == null) {
            return false;
        }
        String estatus = fila.getEstatusHistorico().toUpperCase(Locale.ROOT);
        return estatus.contains("BAJA") || estatus.contains("TEMP") || estatus.contains("PARC");
    }

    public List<FilaAsistidaDTO> getFilasUdPrioritarias() {
        return obtenerFilasPlanas().stream()
                .filter(fila -> fila != null
                        && !esUnidadOpcionalLibre(fila)
                        && (fila.getPrioridad() != null
                            || fila.getEstatusHistorico() != null
                            || Boolean.TRUE.equals(fila.getOfertada())
                            || Boolean.TRUE.equals(fila.getBloqueada())))
                .sorted(Comparator
                        .comparing(this::ordenPrioridadFila)
                        .thenComparing(this::pesoPrioridadTexto)
                        .thenComparing(FilaAsistidaDTO::getSemestre, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getBloque, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getClave, Comparator.nullsLast(String::compareTo)))
                // Una optativa puede existir en más de un bloque como alternativa.
                // En esta vista se presenta la UD académica, no cada alternativa
                // administrativa, por lo que sólo se conserva la primera según su
                // orden de prioridad.
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(this::claveUnicaFila, fila -> fila,
                                (primera, repetida) -> primera, LinkedHashMap::new),
                        filasPorClave -> new ArrayList<FilaAsistidaDTO>(filasPorClave.values())));
    }

    private boolean esUnidadOpcionalLibre(FilaAsistidaDTO fila) {
        if (fila == null) {
            return false;
        }
        String estatusPeriodo = StringUtils.trimToEmpty(fila.getEstatusPeriodo());
        if ("OPCIONAL".equalsIgnoreCase(estatusPeriodo) || "ALTERNATIVA".equalsIgnoreCase(estatusPeriodo)) {
            return true;
        }
        String tipo = normalizaTexto(fila.getTipo());
        return tipo.contains("optativa opcional");
    }

    private boolean esOptativaAdicionalActual(FilaAsistidaDTO fila) {
        if (fila == null || fila.getMotivos() == null) {
            return false;
        }
        return fila.getMotivos().stream()
                .anyMatch(motivo -> motivo != null && "OPTATIVA_OPCIONAL".equalsIgnoreCase(motivo.getCodigo()));
    }

    private String normalizaTexto(String texto) {
        if (StringUtils.isBlank(texto)) {
            return "";
        }
        String normalizado = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return normalizado.toLowerCase(Locale.ROOT).trim();
    }

    public List<FilaAsistidaDTO> getFilasValidacion() {
        // La validación final es el resumen de la propuesta enviada desde el
        // simulador; no debe volver a mostrar el universo completo de la oferta.
        return obtenerFilasPlanas().stream()
                .filter(fila -> fila != null && Boolean.TRUE.equals(fila.getSeleccionada()))
                .sorted(Comparator
                        .comparing(this::ordenPrioridadFila)
                        .thenComparing(this::pesoPrioridadTexto)
                        .thenComparing(FilaAsistidaDTO::getSemestre, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getBloque, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getClave, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
    }

    private Integer ordenPrioridadFila(FilaAsistidaDTO fila) {
        if (fila == null) {
            return Integer.valueOf(9);
        }
        if (Boolean.TRUE.equals(fila.getPrioritaria())) {
            return Integer.valueOf(0);
        }
        if (fila.getPrioridad() != null && fila.getPrioridad().toUpperCase().contains("PRIOR")) {
            return Integer.valueOf(0);
        }
        if (pesoPrioridadTexto(fila).intValue() <= 1) {
            return Integer.valueOf(0);
        }
        if (Boolean.TRUE.equals(fila.getBloqueada())) {
            return Integer.valueOf(3);
        }
        if (Boolean.TRUE.equals(fila.getOfertada())) {
            return Integer.valueOf(1);
        }
        return Integer.valueOf(2);
    }

    private Integer pesoPrioridadTexto(FilaAsistidaDTO fila) {
        if (fila == null || fila.getPrioridad() == null) {
            return Integer.valueOf(5);
        }
        String prioridad = fila.getPrioridad().trim().toUpperCase();
        if (prioridad.contains("CRIT") || prioridad.contains("MUY ALTA") || prioridad.contains("ALTA")) {
            return Integer.valueOf(0);
        }
        if (prioridad.contains("MEDIA")) {
            return Integer.valueOf(1);
        }
        if (prioridad.contains("BAJA")) {
            return Integer.valueOf(2);
        }
        if (prioridad.contains("OPC")) {
            return Integer.valueOf(4);
        }
        return Integer.valueOf(3);
    }

    public int getConteoUdPendientesPanel() {
        if (resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getAdeudosVigentes() != null) {
            return Math.max(0, resultadoEvaluacionV2.getAdeudosVigentes().intValue());
        }
        // materiasCriticas incluye UD estratégicas o que desbloquean otras;
        // no representa una deuda de regularización.
        if (esResultadoV2RegularSinPendientes()) {
            return 0;
        }
        return obtenerConteoPendientesDerivado();
    }

    private boolean esResultadoV2RegularSinPendientes() {
        return resultadoEvaluacionV2 != null
                && "REGULAR".equalsIgnoreCase(resultadoEvaluacionV2.getSituacionAcademicaCalculada())
                && valor(resultadoEvaluacionV2.getCantidadReprobadasVigentes()) == 0;
    }

    /** Con resultado V2, mismo conteo que el Hub (IdentidadCurricularV2Util); sin V2, el diagnóstico heredado. */
    public int getConteoSeriacionPanel() {
        if (resultadoEvaluacionV2 != null) {
            return IdentidadCurricularV2Util.bloqueadasPorSeriacion(resultadoEvaluacionV2).size();
        }
        if (contexto == null || contexto.getDiagnosticoActual() == null) {
            return 0;
        }
        return valor(contexto.getDiagnosticoActual().getMateriasBloqueadasPorSeriacion());
    }

    public int getCargaMaximaPanel() {
        return contexto != null && contexto.getCargaMaxima() != null ? contexto.getCargaMaxima().intValue() : 0;
    }

    public int getConteoFilasOfertadas() {
        return (int) getFilasUdPrioritarias().stream().filter(fila -> Boolean.TRUE.equals(fila.getOfertada())).count();
    }

    public int getConteoFilasNoOfertadas() {
        return (int) getFilasUdPrioritarias().stream().filter(fila -> !Boolean.TRUE.equals(fila.getOfertada())).count();
    }

    /** Pendientes que V2 conserva aunque no exista oferta en el periodo objetivo. */
    public int getConteoPendientesSinOfertaSimulador() {
        if (contexto != null && contexto.getUnidades() != null) {
            Set<String> identidades = new LinkedHashSet<String>();
            for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
                if (esUnidadReprobadaSinOferta(unidad)) {
                    identidades.add(unidad.getUdId() != null ? "ID:" + unidad.getUdId()
                            : "CLAVE:" + StringUtils.defaultString(unidad.getClave()).toUpperCase(Locale.ROOT));
                }
            }
            return identidades.size();
        }
        return (int) getFilasReprobadasPrioritarias().stream()
                .filter(fila -> !Boolean.TRUE.equals(fila.getOfertada()))
                .count();
    }

    private boolean esUnidadReprobadaSinOferta(UnidadDecisionInscripcionDTO unidad) {
        if (unidad == null || Boolean.TRUE.equals(unidad.getOfertada())) {
            return false;
        }
        String estado = StringUtils.defaultString(unidad.getEstatusHistorico()).toUpperCase(Locale.ROOT);
        return estado.contains("NO_ACREDIT") || estado.contains("NO ACREDIT") || estado.contains("REPROB");
    }

    public boolean isMostrarAvisoPendientesSinOfertaSimulador() {
        return getAdeudosVigentesParaAlertaV16() >= 4 || getConteoPendientesSinOfertaSimulador() > 0;
    }

    public String getAvisoPendientesSinOfertaSimulador() {
        if (getAdeudosVigentesParaAlertaV16() >= 4) {
            String n3 = vistaGestor
                    ? "El estudiante tiene 4 o más unidades reprobadas. En este periodo solo puede inscribir unidades para regularizarse: reprobadas, pendientes por baja y obligatorias de semestres anteriores."
                    : "Tienes 4 o más unidades reprobadas. En este periodo solo puedes inscribir unidades para regularizarte: reprobadas, pendientes por baja y obligatorias de semestres anteriores.";
            String datos = datosReprobadasOfertaRn64();
            return datos.isEmpty() ? n3 : n3 + " " + datos;
        }
        int pendientes = getConteoPendientesSinOfertaSimulador();
        String unidad = pendientes == 1 ? "UD pendiente" : "UD pendientes";
        String consulta = pendientes == 1 ? "consultarla" : "consultarlas";
        return vistaGestor
                ? "El estudiante tiene " + pendientes + " " + unidad + " sin oferta en " + getPeriodoReinscripcionObjetivo()
                        + "; puede " + consulta + " en UD prioritarias."
                : "Tienes " + pendientes + " " + unidad + " sin oferta en " + getPeriodoReinscripcionObjetivo()
                        + "; puedes " + consulta + " en UD prioritarias.";
    }

    /**
     * Prioridades (áreas), punto 5: con RN 6.4, «{n} UD de las {m} reprobadas está(n)
     * disponible(s) en {periodo}. {k} UD no se ofertan en {periodo}; revisa el Mapa
     * curricular dinámico.» n: reprobadas con oferta por clave (B1/B2 cuentan una vez);
     * m: adeudos vigentes V2; k = m − n. Se omiten las partes en cero.
     */
    String datosReprobadasOfertaRn64() {
        int m = getAdeudosVigentesParaAlertaV16();
        Set<String> ofertadas = new LinkedHashSet<String>();
        for (FilaAsistidaDTO fila : obtenerFilasPlanas())
            if (fila != null && Boolean.TRUE.equals(fila.getOfertada()) && esFilaReprobada(fila))
                ofertadas.add(StringUtils.defaultIfBlank(fila.getClave(), String.valueOf(fila.getUdId())));
        int n = Math.min(ofertadas.size(), m);
        int k = Math.max(0, m - n);
        String periodo = getPeriodoReinscripcionObjetivo();
        StringBuilder texto = new StringBuilder();
        if (n > 0) {
            texto.append(n).append(" UD de las ").append(m).append(" reprobadas ")
                    .append(n == 1 ? "está disponible" : "están disponibles").append(" en ").append(periodo).append(".");
        }
        if (k > 0) {
            if (texto.length() > 0) texto.append(" ");
            texto.append(k).append(k == 1 ? " UD no se oferta en " : " UD no se ofertan en ").append(periodo)
                    .append(vistaGestor ? "; puede revisarse en el Mapa curricular dinámico." : "; revisa el Mapa curricular dinámico.");
        }
        return texto.toString();
    }

    public String getMarcaOfertaPrioritaria(FilaAsistidaDTO fila) {
        if (fila == null || Boolean.TRUE.equals(fila.getOfertada())) {
            return "";
        }
        return "Sin oferta en " + getPeriodoReinscripcionObjetivo();
    }

    /**
     * Adaptador para la invocacion EL de la ficha de UD prioritarias.
     * La vista utiliza una funcion con argumento, no una propiedad JavaBean.
     */
    public String marcaOfertaPrioritaria(FilaAsistidaDTO fila) {
        return getMarcaOfertaPrioritaria(fila);
    }

    public int getConteoFilasConBloqueo() {
        return (int) getFilasUdPrioritarias().stream().filter(fila -> Boolean.TRUE.equals(fila.getBloqueada())).count();
    }

    public String getMensajeUdPrioritarias() {
        if (vistaGestor) {
            return "Vista de trazabilidad de UD causantes, prioridad calculada y acción sugerida por el motor académico.";
        }
        return esPeriodoCursamiento()
                ? "Consulta las unidades didácticas que debes atender primero para preparar tu siguiente reinscripción."
                : "Estas unidades didácticas deben atenderse primero para regularizar tu trayectoria.";
    }

    public String getResumenReglaAplicada() {
        if (contexto != null && contexto.getReglasActivas() != null && !contexto.getReglasActivas().isEmpty()) {
            return reglaActivaVisible(contexto.getReglasActivas().get(0));
        }
        return "Priorizar UD pendientes ofertadas antes de completar la carga con UD disponibles.";
    }

    public String getResumenEstadoPeriodo() {
        if (vistaGestor) {
            return esPeriodoCursamiento()
                    ? "En cursamiento activo el estudiante puede revisar su trayectoria y preparar su siguiente reinscripción."
                    : "En periodo activo el estudiante puede simular, validar y confirmar su selección final.";
        }
        return esPeriodoCursamiento()
                ? "En cursamiento activo puedes revisar tu trayectoria y preparar tu siguiente reinscripción."
                : "En periodo activo puedes simular, validar y confirmar tu selección final.";
    }

    /**
     * Regla activa del contexto en lenguaje institucional: "RN-4.2 d: semestre de
     * referencia=3 (criterio=REFERENCIA_6_9)" → "RN 4.2 d: semestre de referencia 3.º
     * (RN 6.9)." Sin códigos técnicos.
     */
    static String reglaActivaVisible(String regla) {
        if (StringUtils.isBlank(regla)) return regla;
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("RN-?\\s*(\\d+\\.\\d+)\\s*([a-z])?\\s*:\\s*semestre de referencia\\s*=\\s*(\\d+).*")
                .matcher(regla.trim());
        if (m.matches()) {
            return "RN " + m.group(1) + (m.group(2) == null ? "" : " " + m.group(2)) + ": semestre de referencia "
                    + m.group(3) + ".º (RN 6.9).";
        }
        String texto = regla.replaceAll("\\s*\\(criterio=[^)]*\\)", "").replaceAll("RN-(\\d)", "RN $1")
                .replaceAll("\\b[A-Z][A-Z0-9]*_[A-Z0-9_]+\\b", "").replace("=", " ").replaceAll("\\s{2,}", " ").trim();
        return texto.endsWith(".") ? texto : texto + ".";
    }

    public String getMensajePanelLateral() {
        if (vistaGestor) {
            return "Apoyo para interpretar el caso y documentar la atención.";
        }
        return "Revisa tu diagnóstico académico y simula la carga para tu próximo periodo de reinscripción. Durante el periodo activo, podrás validar y confirmar tu selección final.";
    }

    public void seleccionarAccionPanel(String accion) {
        accionPanelSeleccionada = accion;
        respuestaAccionPanel = construirRespuestaAccionPanel(accion);
    }

    /** Conserva el foco en Simulador al consultar una tarjeta de orientación. */
    public void seleccionarAccionPanelDesdeSimulador(String accion) {
        seleccionarAccionPanel(accion);
        indicePestanaActiva = getIndicePestanaSimulador();
    }

    public String getAccionPanelSeleccionada() {
        return accionPanelSeleccionada;
    }

    public String getRespuestaAccionPanel() {
        if (!StringUtils.isBlank(respuestaAccionPanel)) {
            return respuestaAccionPanel;
        }
        return respuestaAccionPanel;
    }

    public List<String> getPreguntasRapidasOrientacion() {
        List<String> preguntas = new ArrayList<String>();
        if (vistaGestor) {
            preguntas.add("Resumen técnico");
            preguntas.add("Regla aplicada");
            preguntas.add("Paquete de evidencia");
            preguntas.add("Mensaje sugerido");
            return preguntas;
        }

        if (isEstudianteRegularContexto()) {
            preguntas.add("¿Cómo mantengo mi avance?");
            preguntas.add("¿Qué debo cuidar este periodo?");
            preguntas.add(esPeriodoCursamiento() ? "¿Cómo preparo el siguiente período?" : "¿Puedo adelantar carga?");
            preguntas.add("¿Qué pasa si acredito todo?");
            if (getConteoSeriacionPanel() > 0) {
                preguntas.add("¿Qué significa la seriación?");
            }
            asegurarPreguntaOrientacionSeleccionada(preguntas);
            return preguntas;
        }

        if (esPeriodoCursamiento()) {
            preguntas.add("¿Por qué soy irregular?");
            preguntas.add("¿Qué UD debo registrar primero?");
            preguntas.add(getConteoUdNoAcreditadasPanel() > 0 ? "¿Qué debo regularizar primero?" : "¿Puedo tomar más UD?");
            preguntas.add("¿Cómo preparo el siguiente período?");
            if (isRequiereRevisionAcademicaV2()) {
                preguntas.add("¿Cuándo debo pedir apoyo académico?");
            }
            asegurarPreguntaOrientacionSeleccionada(preguntas);
            return preguntas;
        }

        preguntas.add(getConteoUdNoAcreditadasPanel() > 0 ? "¿Qué debo regularizar primero?" : "¿Qué UD debo registrar?");
        preguntas.add("¿Puedo agregar otra UD?");
        preguntas.add(getConteoSeriacionPanel() > 0 ? "¿Qué significa la seriación?" : "¿Qué debo preparar ahora?");
        preguntas.add("¿Qué pasa si acredito todo?");
        if (isRequiereRevisionAcademicaV2()) {
            preguntas.add("¿Cuándo debo pedir apoyo académico?");
        }
        asegurarPreguntaOrientacionSeleccionada(preguntas);
        return preguntas;
    }

    private void asegurarPreguntaOrientacionSeleccionada(List<String> preguntas) {
        if (preguntas == null || preguntas.isEmpty()) {
            return;
        }
        if (preguntaOrientacionSeleccionada == null || !preguntas.contains(preguntaOrientacionSeleccionada)) {
            preguntaOrientacionSeleccionada = preguntas.get(0);
            respuestaPreguntaOrientacion = construirRespuestaOrientacion(preguntaOrientacionSeleccionada);
        }
    }

    public void seleccionarPreguntaOrientacion(String pregunta) {
        preguntaOrientacionSeleccionada = pregunta;
        respuestaPreguntaOrientacion = construirRespuestaOrientacion(pregunta);
    }

    public String getPreguntaOrientacionSeleccionada() {
        asegurarRespuestaPreguntaOrientacion();
        return preguntaOrientacionSeleccionada;
    }

    public String getRespuestaPreguntaOrientacion() {
        asegurarRespuestaPreguntaOrientacion();
        return respuestaPreguntaOrientacion;
    }

    private void asegurarRespuestaPreguntaOrientacion() {
        if (!StringUtils.isBlank(respuestaPreguntaOrientacion)) {
            return;
        }
        List<String> preguntas = getPreguntasRapidasOrientacion();
        if (preguntas == null || preguntas.isEmpty()) {
            if (StringUtils.isBlank(preguntaOrientacionSeleccionada)) {
                preguntaOrientacionSeleccionada = getPreguntaPrincipalOrientacion();
            }
            respuestaPreguntaOrientacion = construirRespuestaOrientacion(preguntaOrientacionSeleccionada);
            return;
        }
        if (StringUtils.isBlank(preguntaOrientacionSeleccionada)
                || !preguntas.contains(preguntaOrientacionSeleccionada)) {
            preguntaOrientacionSeleccionada = preguntas.get(0);
        }
        respuestaPreguntaOrientacion = construirRespuestaOrientacion(preguntaOrientacionSeleccionada);
    }

    public String getPreguntaPrincipalOrientacion() {
        if (vistaGestor) {
            return esPeriodoCursamiento()
                    ? "Generar mensaje de seguimiento para estudiante"
                    : "Generar respuesta sugerida para estudiante";
        }
        if (isEstudianteRegularContexto()) {
            return esPeriodoCursamiento() ? "¿Cómo mantengo mi avance?" : "¿Cómo preparo mi siguiente período?";
        }
        return "¿Qué debo hacer para regularizarme?";
    }

    public String getRespuestaPrincipalOrientacion() {
        return valorTexto(obtenerMensajeEstudianteV2(), construirRespuestaOrientacion(getPreguntaPrincipalOrientacion()));
    }

    public String getMensajeEscalamientoAcademico() {
        if (vistaGestor) {
            return esPeriodoCursamiento()
                    ? "Paquete mínimo requerido para escalamiento: estudiante, periodo, resultado actual, regla aplicada y evidencia del seguimiento."
                    : "Paquete mínimo requerido para escalamiento: estudiante, programa, periodo, UD involucradas, regla aplicada, resultado y mensaje mostrado.";
        }
        if (!isRequiereRevisionAcademicaV2()) {
            return getTextoPrevencionTicketsV2();
        }
        return esPeriodoCursamiento()
                ? "Si el estudiante reporta inconsistencia, integrar evidencia y folio de revisión."
                : "No requiere escalamiento: variables consistentes.";
    }

    public String getTextoBotonEscalamiento() {
        if (vistaGestor) {
            return "Registrar seguimiento";
        }
        return isRequiereRevisionAcademicaV2() ? "Solicitar apoyo académico" : "Seguir orientación";
    }

    private String construirRespuestaAccionPanel(String accion) {
        if (accion == null || accion.trim().isEmpty()) {
            return construirResumenContextual();
        }
        if ("Resumen técnico".equalsIgnoreCase(accion) || "Consultar detalle".equalsIgnoreCase(accion)) {
            return construirResumenContextual();
        }
        if ("Regla aplicada".equalsIgnoreCase(accion) || "Validar seriación".equalsIgnoreCase(accion)) {
            return construirRespuestaReglaAplicada();
        }
        if ("Paquete de evidencia".equalsIgnoreCase(accion)) {
            return construirRespuestaPaqueteEvidencia();
        }
        if ("Mensaje sugerido".equalsIgnoreCase(accion)) {
            return construirRespuestaMensajeSugerido();
        }
        if ("¿Cómo voy?".equalsIgnoreCase(accion) || "¿Qué debo elegir?".equalsIgnoreCase(accion)) {
            return construirRespuestaProgresoEstudiante();
        }
        if ("¿Qué debo cuidar?".equalsIgnoreCase(accion)) {
            return construirRespuestaCuidadosEstudiante();
        }
        if ("Preparar próximo período".equalsIgnoreCase(accion) || "Simular carga".equalsIgnoreCase(accion)) {
            return construirRespuestaPreparacionPeriodo();
        }
        if ("Confirmar selección".equalsIgnoreCase(accion)) {
            return construirRespuestaConfirmacionSeleccion();
        }
        return construirResumenContextual();
    }

    private String construirRespuestaOrientacion(String pregunta) {
        if (pregunta == null || pregunta.trim().isEmpty()) {
            return construirRespuestaPrincipalBase();
        }
        if ("Resumen técnico".equalsIgnoreCase(pregunta)) {
            return construirResumenContextual();
        }
        if ("Regla aplicada".equalsIgnoreCase(pregunta)) {
            return construirRespuestaReglaAplicada();
        }
        if ("Paquete de evidencia".equalsIgnoreCase(pregunta)) {
            return construirRespuestaPaqueteEvidencia();
        }
        if ("Mensaje sugerido".equalsIgnoreCase(pregunta)) {
            return construirRespuestaMensajeSugerido();
        }
        if ("¿Por qué soy irregular?".equalsIgnoreCase(pregunta)) {
            return construirRespuestaIrregularidad();
        }
        if ("¿Cómo mantengo mi avance?".equalsIgnoreCase(pregunta)) {
            return construirRespuestaMantenerAvance();
        }
        if ("¿Qué debo cuidar este periodo?".equalsIgnoreCase(pregunta)) {
            return construirRespuestaCuidadosEstudiante();
        }
        if ("¿Cómo preparo el siguiente período?".equalsIgnoreCase(pregunta)
                || "¿Puedo adelantar carga?".equalsIgnoreCase(pregunta)) {
            return construirRespuestaPreparacionPeriodo();
        }
        if ("¿Qué UD debo registrar primero?".equalsIgnoreCase(pregunta) || "¿Qué UD debo registrar?".equalsIgnoreCase(pregunta)) {
            return construirRespuestaUdPrimero();
        }
        if ("¿Qué debo regularizar primero?".equalsIgnoreCase(pregunta)) {
            return construirRespuestaRegularizacionPrioritaria();
        }
        if ("¿Puedo tomar más UD?".equalsIgnoreCase(pregunta) || "¿Puedo agregar otra UD?".equalsIgnoreCase(pregunta)) {
            return construirRespuestaCargaAdicional();
        }
        if ("¿Qué significa la seriación?".equalsIgnoreCase(pregunta)) {
            return construirRespuestaSeriacion();
        }
        if ("¿Qué pasa si acredito todo?".equalsIgnoreCase(pregunta)) {
            return construirRespuestaAcreditaTodo();
        }
        if ("¿Cuándo debo pedir apoyo académico?".equalsIgnoreCase(pregunta)
                || "¿Qué debo preparar ahora?".equalsIgnoreCase(pregunta)) {
            return construirRespuestaRevisionDetalle();
        }
        return construirRespuestaPrincipalBase();
    }

    private String construirRespuestaPrincipalBase() {
        if (vistaGestor) {
            return construirRespuestaMensajeSugerido();
        }
        if (obtenerMensajeEstudianteV2() != null) {
            return obtenerMensajeEstudianteV2();
        }
        if (esPeriodoCursamiento()) {
            return construirRespuestaPreparacionPeriodo();
        }
        return construirRespuestaIrregularidad();
    }

    private String construirResumenContextual() {
        if (vistaGestor) {
            return construirResumenTecnicoGestor();
        }
        StringBuilder texto = new StringBuilder();
        int noAcreditadas = getConteoUdNoAcreditadasPanel();
        int omisiones = getConteoUdOmisionesPanel();
        texto.append("Situación actual: ").append(valorTexto(contexto != null ? contexto.getSituacionAcademicaPeriodo() : null, "Sin clasificar")).append(". ");
        texto.append("Periodo: ").append(getEtiquetaPeriodoContextual()).append(". ");
        texto.append("Riesgo estimado: ").append(obtenerNivelRiesgo()).append(". ");
        texto.append("UD pendientes: ").append(getConteoUdPendientesPanel()).append(". ");
        if (noAcreditadas > 0) {
            texto.append("UD no acreditadas detectadas: ").append(noAcreditadas).append(". ");
        }
        if (omisiones > 0) {
            texto.append("UD no inscritas u omitidas: ").append(omisiones).append(". ");
        }
        if (getConteoSeriacionPanel() > 0) {
            texto.append("Hay ").append(getConteoSeriacionPanel()).append(" UD con restricción por seriación. ");
        } else {
            texto.append("No se detectan bloqueos activos por seriación. ");
        }
        if (!getFilasUdPrioritarias().isEmpty()) {
            FilaAsistidaDTO fila = getFilasUdPrioritarias().get(0);
            texto.append("Primera UD de atención: ").append(valorTexto(fila.getAsignatura(), "Sin referencia"))
                    .append(" con acción sugerida ").append(valorTexto(fila.getAccionSugerida(), "por definir")).append(".");
        }
        return texto.toString().trim();
    }

    /**
     * El resumen del gestor describe datos ya calculados; no vuelve a evaluar
     * reglas ni modifica el expediente.
     */
    private String construirResumenTecnicoGestor() {
        StringBuilder texto = new StringBuilder();
        texto.append("Situación actual: ").append(getSituacionAcademicaVisibleGestor()).append(". ");
        texto.append("Etapa o proceso: ").append(esPeriodoCursamiento() ? "Cursamiento" : "Inscripción/reinscripción").append(". ");
        texto.append("Riesgo estimado: ").append(obtenerNivelRiesgo()).append(". ");
        texto.append("UD pendientes: ").append(getConteoUdPendientesPanel()).append(". ");
        texto.append(getConteoSeriacionPanel() > 0
                ? "Se detectan bloqueos por seriación en " + clavesBloqueadasSeriacion() + ". "
                : "No se detectan bloqueos activos por seriación. ");
        FilaAsistidaDTO primera = primeraFilaAtencion();
        if (primera != null) {
            texto.append(describirPrimeraUdAtencion(primera));
        }
        return texto.toString().trim();
    }

    public String getSituacionAcademicaVisibleGestor() {
        String situacion = contexto != null ? contexto.getSituacionAcademicaPeriodo() : null;
        if (StringUtils.isBlank(situacion)) {
            return "Sin clasificar";
        }
        return formatearEstadoEnOracion(situacion);
    }

    private FilaAsistidaDTO primeraFilaAtencion() {
        List<FilaAsistidaDTO> pendientes = obtenerFilasPlanas().stream()
                .filter(this::esFilaNoAcreditada)
                .sorted(Comparator.comparing((FilaAsistidaDTO fila) -> !Boolean.TRUE.equals(fila.getOfertada()))
                        .thenComparing(FilaAsistidaDTO::getSemestre, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getBloque, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getClave, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
        if (!pendientes.isEmpty()) return pendientes.get(0);
        List<FilaAsistidaDTO> filas = getFilasUdPrioritarias();
        return filas.isEmpty() ? null : filas.get(0);
    }

    private String describirPrimeraUdAtencion(FilaAsistidaDTO fila) {
        String etiqueta = valorTexto(fila.getClave(), "UD") + " – "
                + limpiaAsignatura(valorTexto(fila.getAsignatura(), "Sin referencia"))
                + " (" + etiquetaUbicacionFila(fila) + ")";
        if (esFilaNoAcreditada(fila)) {
            return "Primera UD de atención: " + etiqueta + (Boolean.TRUE.equals(fila.getOfertada())
                    ? "; adeudo vigente: se sugiere incluirla en la carga de regularización del estudiante."
                    : "; adeudo vigente: se sugiere que el estudiante la incluya en su carga cuando tenga oferta.");
        }
        return "Primera UD de atención: " + etiqueta
                + "; se sugiere incluirla para fortalecer el avance curricular del estudiante.";
    }

    private String etiquetaUbicacionFila(FilaAsistidaDTO fila) {
        if (fila == null) {
            return "Ubicación no disponible";
        }
        StringBuilder etiqueta = new StringBuilder();
        if (fila.getSemestre() != null) {
            etiqueta.append("S").append(fila.getSemestre());
        }
        if (fila.getBloque() != null) {
            if (etiqueta.length() > 0) {
                etiqueta.append("/");
            }
            etiqueta.append("B").append(fila.getBloque());
        }
        return etiqueta.length() == 0 ? "Ubicación no disponible" : etiqueta.toString();
    }

    private String describirRestriccionParaEstudiante(String restriccion) {
        String clave = StringUtils.defaultString(restriccion).trim().toUpperCase(Locale.ROOT);
        if ("SIN_RESTRICCION_DOMINANTE".equals(clave)) {
            return "No se identifican restricciones académicas que limiten tu avance";
        }
        if ("AVANCE_ANUAL".equals(clave)) {
            return "Tu avance está sujeto a regularizar primero las unidades didácticas pendientes";
        }
        if ("SERIACION".equals(clave)) {
            return "Algunas unidades didácticas requieren acreditar primero sus antecedentes";
        }
        if ("NO_ACREDITACION".equals(clave)) {
            return "La prioridad es acreditar las unidades didácticas que aún tienes pendientes";
        }
        if ("OMISION".equals(clave)) {
            return "Es necesario revisar las unidades didácticas que no quedaron registradas";
        }
        return "Tu trayectoria está siendo revisada para identificar la mejor ruta de avance";
    }

    private String construirRespuestaReglaAplicada() {
        String reglaV2 = construirReglaAplicadaV2();
        if (reglaV2 != null) return reglaV2;
        StringBuilder texto = new StringBuilder();
        if (vistaGestor) {
            texto.append("Reglas aplicadas RN-6.3 y RN-4.2 d: prioriza las UD pendientes ofertadas antes de completar la carga con UD disponibles. ");
            texto.append("Durante la inscripción, valida este orden de prioridad, la seriación y la carga máxima de ");
        } else {
            texto.append("Se aplican las reglas de prioridad de tus UD pendientes y de tu semestre a inscribir antes de completar la carga con UD disponibles. ");
            texto.append("Durante la inscripción se verifica este orden de prioridad, el cumplimiento de seriación y el límite máximo de ");
        }
        texto
                .append(getCargaMaximaPanel()).append(" UD. ");
        if (isEstadoOperativoInscripcion() && contexto != null && contexto.getSemestreAInscribir() != null) {
            texto.append(vistaGestor
                    ? "La preselección propone las obligatorias ofertadas del semestre "
                    : "La selección inicial propone las obligatorias ofertadas del semestre ")
                    .append(contexto.getSemestreAInscribir()).append("; puedes ajustarla conforme a las restricciones aplicables. ");
        }
        int pendientesInterbloque = getConteoPendientesPorSeriacion();
        if (pendientesInterbloque > 0) {
            texto.append(vistaGestor ? "Hay " + pendientesInterbloque + " UD pendiente por seriación interbloque: "
                    : "Tienes " + pendientesInterbloque + " UD pendiente por seriación interbloque: ")
                    .append(clavesPendientesPorSeriacion()).append(". ")
                    .append(detallePendienteInterbloque(vistaGestor));
        } else if (getConteoSeriacionPanel() > 0) {
            texto.append("Se detectan bloqueos de seriación en ")
                    .append(clavesBloqueadasSeriacion()).append(vistaGestor
                            ? "; se consulta su detalle en el mapa curricular."
                            : "; revisa su detalle en el mapa curricular.");
        } else {
            texto.append(vistaGestor
                    ? "No se detectan bloqueos de seriación en la recomendación actual."
                    : "No se detectan bloqueos de seriación en tu selección actual.");
        }
        return texto.toString().trim();
    }

    /**
     * Regla aplicada con la prioridad RN 6.4 > 4.2 e > 6.3 > seriación, desde la
     * ruta V2 del periodo. Tercera persona en gestor, segunda en estudiante.
     */
    String construirReglaAplicadaV2() {
        List<String> frases = reglasAplicadasV2();
        return frases == null ? null : StringUtils.join(frases, " ");
    }

    /** Regla dominante (primera frase de la Regla aplicada), sin códigos técnicos. */
    String reglaDominanteV2() {
        List<String> frases = reglasAplicadasV2();
        return frases == null || frases.isEmpty() ? null : frases.get(0);
    }

    private List<String> reglasAplicadasV2() {
        if (resultadoEvaluacionV2 == null) return null;
        int adeudos = resultadoEvaluacionV2.getAdeudosVigentes() == null ? 0 : resultadoEvaluacionV2.getAdeudosVigentes().intValue();
        PendientesRegistroV2 ruta = calcularPendientesRegistroV2();
        List<String> frases = new ArrayList<String>();
        if (adeudos >= 4) {
            frases.add(vistaGestor
                    ? "RN 6.4: con 4 o más UD reprobadas, el estudiante solo puede inscribir UD de regularización (reprobadas, pendientes por baja y obligatorias de semestres anteriores)."
                    : "RN 6.4: con 4 o más UD reprobadas, solo puedes inscribir UD de regularización (reprobadas, pendientes por baja y obligatorias de semestres anteriores).");
        }
        if (!ruta.anterioresOfertadas.isEmpty() || !ruta.anterioresSinOferta.isEmpty()) {
            frases.add("RN 4.2 e: las obligatorias anteriores nunca inscritas van antes que cualquier UD nueva.");
        }
        String reglaRn61 = reglaRn61();
        if (reglaRn61 != null) frases.add(reglaRn61);
        if (adeudos > 0 && adeudos < 4) {
            frases.add("RN 6.3: las UD reprobadas con oferta se preseleccionan y se inscriben con prioridad.");
        }
        frases.add("Carga máxima: " + getCargaMaximaPanel() + " UD (RN 4.2).");
        String propuesta = describirPreseleccionPropuesta(ruta);
        if (propuesta != null) {
            frases.add("La preselección propone " + propuesta + (vistaGestor
                    ? "; el estudiante puede ajustarla dentro de estas restricciones."
                    : "; puedes ajustarla dentro de estas restricciones."));
        }
        frases.add(getConteoSeriacionPanel() > 0
                ? "Bloqueos por seriación: " + clavesBloqueadasSeriacion() + "."
                : "No se detectan bloqueos por seriación.");
        return frases;
    }

    /** Estado de RN 6.1 en la consulta, desde el Control de Avance Anual del resultado V2. */
    String estadoRn61() {
        EvaluacionCargaAcademicaV2DTO control = resultadoEvaluacionV2 == null ? null
                : resultadoEvaluacionV2.getEvaluacionCargaAcademica();
        if (control == null || !Boolean.TRUE.equals(control.getAplicaCtr01())) return "NO_APLICA";
        if (Boolean.TRUE.equals(control.getAccesoOrdinarioQuinto())) return "ORDINARIO";
        if (Boolean.TRUE.equals(control.getAplicaRn64())) return "NO_PROCEDE_RN64";
        if (Boolean.TRUE.equals(control.getRequiereEvaluacionAvanceCondicionado())) return "CONDICIONADO";
        return "NO_APLICA";
    }

    /** Supuesto de avance condicionado en lenguaje institucional (RN 6.1.3 / 6.1.4). */
    String supuestoRn61() {
        EvaluacionCargaAcademicaV2DTO control = resultadoEvaluacionV2 == null ? null
                : resultadoEvaluacionV2.getEvaluacionCargaAcademica();
        Set<String> etiquetas = new LinkedHashSet<String>();
        if (control != null) {
            for (mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.SupuestoAvanceCondicionadoV2DTO supuesto
                    : control.getSupuestosAvanceTipificados()) {
                String causa = supuesto == null ? null : supuesto.getCausa();
                if ("NO_OFERTADA_EN_PERIODO".equals(causa)) etiquetas.add("falta de oferta (RN 6.1.4)");
                else if ("RN_5_1_REUTILIZADO".equals(causa)) etiquetas.add("rezago leve");
                else if ("BAJA_PARCIAL".equals(causa)) etiquetas.add("baja parcial");
                else if ("PENDIENTE_BASE_RN611".equals(causa)) etiquetas.add("obligatorias pendientes de 1.º a 4.º");
                else if (causa != null) etiquetas.add("supuesto tipificado (RN 6.1.3)");
            }
        }
        if (etiquetas.isEmpty()) return "obligatorias pendientes de 1.º a 4.º";
        return etiquetas.size() == 1 ? etiquetas.iterator().next() : "concurrencia de supuestos (RN 6.1.3)";
    }

    /** Pendientes ofertadas que RN 6.1.2 d exige incluir antes de UD de 5.º, por clave del plan. */
    List<String> pendientesOfertadasRn61() {
        Set<String> claves = new LinkedHashSet<String>(calcularPendientesRegistroV2().regularizacionOfertada());
        EvaluacionCargaAcademicaV2DTO control = resultadoEvaluacionV2 == null ? null
                : resultadoEvaluacionV2.getEvaluacionCargaAcademica();
        if (control != null && contexto != null) {
            Set<Long> pendientes = new HashSet<Long>(control.getObligatoriasPendientesRn611());
            List<UnidadDecisionInscripcionDTO> universo = contexto.getUnidadesMapaPlan() == null
                    || contexto.getUnidadesMapaPlan().isEmpty() ? contexto.getUnidades() : contexto.getUnidadesMapaPlan();
            List<UnidadDecisionInscripcionDTO> ordenadas = new ArrayList<UnidadDecisionInscripcionDTO>();
            if (universo != null) for (UnidadDecisionInscripcionDTO unidad : universo)
                if (unidad != null && unidad.getUdId() != null && pendientes.contains(unidad.getUdId())
                        && Boolean.TRUE.equals(unidad.getOfertada()) && !StringUtils.isBlank(unidad.getClave())) ordenadas.add(unidad);
            ordenadas.sort(Comparator.comparing(UnidadDecisionInscripcionDTO::getOrdenPreseleccion, Comparator.nullsLast(Integer::compareTo))
                    .thenComparing(UnidadDecisionInscripcionDTO::getSemestre, Comparator.nullsLast(Integer::compareTo))
                    .thenComparing(UnidadDecisionInscripcionDTO::getClave));
            for (UnidadDecisionInscripcionDTO unidad : ordenadas) claves.add(unidad.getClave().trim());
        }
        return new ArrayList<String>(claves);
    }

    /** Condición de consulta para UD de 5.º con avance condicionado (Situación, Simulador). */
    public String getTextoCondicionRn61() {
        if (!"CONDICIONADO".equals(estadoRn61())) return null;
        List<String> pendientes = pendientesOfertadasRn61();
        StringBuilder texto = new StringBuilder("Avance condicionado posible por ").append(supuestoRn61()).append(", sujeto a: ");
        if (!pendientes.isEmpty()) texto.append("incluir ").append(IdentidadCurricularV2Util.unir(pendientes)).append(", ");
        texto.append("no exceder ").append(getCargaMaximaPanel())
                .append(" UD y tener acreditados los prerrequisitos de cada UD de 5.º.");
        return texto.toString();
    }

    /** Frase de RN 6.1 para la Regla aplicada (prioridad 6.4 > 4.2 e > 6.1 > seriación). */
    private String reglaRn61() {
        String estado = estadoRn61();
        if ("NO_PROCEDE_RN64".equals(estado)) return "RN 6.1 no procede: aplica la RN 6.4.";
        if ("ORDINARIO".equals(estado)) return "RN 6.1: obligatorias de 1.º a 4.º acreditadas; acceso ordinario a 5.º.";
        if (!"CONDICIONADO".equals(estado)) return null;
        List<String> pendientes = pendientesOfertadasRn61();
        String lista = pendientes.isEmpty() ? "" : " (" + IdentidadCurricularV2Util.unir(pendientes) + ")";
        return vistaGestor
                ? "RN 6.1: avance condicionado por " + supuestoRn61() + ". El estudiante puede inscribir UD de 5.º si incluye"
                        + " primero sus pendientes ofertadas" + lista + ", no excede " + getCargaMaximaPanel()
                        + " UD y tiene acreditados los prerrequisitos de cada UD de 5.º."
                : "RN 6.1: avance condicionado por " + supuestoRn61() + ". Puedes inscribir UD de 5.º si incluyes primero"
                        + " tus pendientes ofertadas" + lista + ", no excedes " + getCargaMaximaPanel()
                        + " UD y tienes acreditados los prerrequisitos de cada UD de 5.º.";
    }

    /**
     * Simulador: con avance condicionado, las UD de 5.º compatibles se muestran como
     * "Condicionada (RN 6.1)", sin preselección, con la condición de consulta. Las que
     * no proceden por seriación conservan su motivo de seriación.
     */
    void aplicarCondicionRn61Simulador() {
        String condicion = getTextoCondicionRn61();
        if (condicion == null || resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getEvaluacionCargaAcademica() == null) return;
        Set<String> noProceden = new HashSet<String>();
        for (String decision : resultadoEvaluacionV2.getEvaluacionCargaAcademica().getDecisionesPorUdQuintoRn61()) {
            String[] partes = decision.split(":");
            if (partes.length > 1 && partes[1].startsWith("NO_PROCEDE")) noProceden.add(partes[0]);
        }
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila == null || !Integer.valueOf(5).equals(fila.getSemestre()) || fila.getUdId() == null
                    || noProceden.contains(String.valueOf(fila.getUdId()))
                    || !"NO_INSCRITA".equalsIgnoreCase(StringUtils.defaultString(fila.getEstatusHistorico(), "NO_INSCRITA"))) continue;
            fila.setEstatusPeriodo("CONDICIONADA_RN61");
            fila.setPreseleccionada(Boolean.FALSE);
            fila.setSeleccionada(Boolean.FALSE);
            fila.setRecomendada(Boolean.FALSE);
            fila.setMotivoPrincipal(condicion);
            fila.setAccionSugerida(accionCondicionRn61());
        }
        // RN 6.1.2 d: las obligatorias pendientes de 1.º a 4.º ofertadas van antes que cualquier UD de 5.º.
        Set<Long> pendientes611 = new HashSet<Long>(resultadoEvaluacionV2.getEvaluacionCargaAcademica().getObligatoriasPendientesRn611());
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila == null || fila.getUdId() == null || !pendientes611.contains(fila.getUdId())
                    || !Boolean.TRUE.equals(fila.getOfertada())) continue;
            fila.setEstatusPeriodo("RECOMENDADA");
            fila.setRecomendada(Boolean.TRUE);
            fila.setPrioridad(PRIORIDAD_PENDIENTE_RN611);
            fila.setMotivoPrincipal(motivoPendienteRn611());
            fila.setAccionSugerida("Inclúyela en tu carga antes de cualquier UD de 5.º.");
        }
    }

    /** Acción de una UD de 5.º con avance condicionado (RN 6.1.2), por perspectiva. */
    String accionCondicionRn61() {
        List<String> pendientes = pendientesOfertadasRn61();
        String carga = "sin exceder " + getCargaMaximaPanel() + " UD.";
        if (pendientes.isEmpty()) return (vistaGestor ? "Puede incluirse " : "Puedes incluirla ") + carga;
        String lista = IdentidadCurricularV2Util.unir(pendientes);
        return vistaGestor ? "Puede incluirse si la carga incluye antes " + lista + ", " + carga
                : "Puedes incluirla si antes incluyes " + lista + ", " + carga;
    }

    /** Texto de una obligatoria pendiente de 1.º a 4.º con avance condicionado (RN 6.1.2 d). */
    static final String PRIORIDAD_PENDIENTE_RN611 = "Pendiente de 1.º a 4.º (RN 6.1.2)";

    private String motivoPendienteRn611() {
        return vistaGestor ? "Pendiente de 1.º a 4.º: debe incluirse antes de cualquier UD de 5.º (RN 6.1.2)."
                : "Pendiente de 1.º a 4.º: inclúyela antes de cualquier UD de 5.º (RN 6.1.2).";
    }

    /** Condición RN 6.1 por alternativa de la Proyección (llave: tipo de escenario). */
    private final Map<String, String> condicionesRn61Proyeccion = new HashMap<String, String>();

    /**
     * RN 6.1.2 en la Proyección (misma regla que el Simulador): una alternativa con UD
     * de 5.º en avance condicionado incluye primero las pendientes ofertadas y no
     * excede la carga; las UD de 5.º que no caben se retiran de la alternativa.
     */
    void ajustarProyeccionRn61() {
        condicionesRn61Proyeccion.clear();
        if (!"CONDICIONADO".equals(estadoRn61()) || contexto == null || contexto.getEscenarios() == null) return;
        int carga = getCargaMaximaPanel();
        if (carga <= 0) return;
        Map<Long, UnidadDecisionInscripcionDTO> porId = new HashMap<Long, UnidadDecisionInscripcionDTO>();
        Map<String, Long> ofertadaPorClave = new LinkedHashMap<String, Long>();
        if (contexto.getUnidades() != null) {
            List<UnidadDecisionInscripcionDTO> ofertadas = new ArrayList<UnidadDecisionInscripcionDTO>(contexto.getUnidades());
            ofertadas.sort(Comparator.comparing(UnidadDecisionInscripcionDTO::getOrdenPreseleccion, Comparator.nullsLast(Integer::compareTo))
                    .thenComparing(UnidadDecisionInscripcionDTO::getBloque, Comparator.nullsLast(Integer::compareTo)));
            for (UnidadDecisionInscripcionDTO unidad : ofertadas) {
                if (unidad == null || unidad.getUdId() == null) continue;
                porId.put(unidad.getUdId(), unidad);
                if (Boolean.TRUE.equals(unidad.getOfertada()) && !StringUtils.isBlank(unidad.getClave())
                        && !ofertadaPorClave.containsKey(unidad.getClave().trim()))
                    ofertadaPorClave.put(unidad.getClave().trim(), unidad.getUdId());
            }
        }
        List<String> pendientes = pendientesOfertadasRn61();
        String condicion = getTextoCondicionRn61();
        for (EscenarioCargaDTO escenario : contexto.getEscenarios()) {
            if (escenario == null || escenario.getUnidadesIds() == null) continue;
            List<Long> resto = new ArrayList<Long>();
            List<Long> quinto = new ArrayList<Long>();
            Set<String> clavesResto = new HashSet<String>();
            for (Long id : escenario.getUnidadesIds()) {
                UnidadDecisionInscripcionDTO unidad = porId.get(id);
                if (unidad != null && Integer.valueOf(5).equals(unidad.getSemestre())
                        && "NO_INSCRITA".equalsIgnoreCase(StringUtils.defaultString(unidad.getEstatusHistorico(), "NO_INSCRITA"))) {
                    quinto.add(id);
                } else {
                    resto.add(id);
                    if (unidad != null && unidad.getClave() != null) clavesResto.add(unidad.getClave().trim());
                }
            }
            if (quinto.isEmpty()) continue;
            for (String clave : pendientes) {
                if (clavesResto.contains(clave) || !ofertadaPorClave.containsKey(clave)) continue;
                resto.add(ofertadaPorClave.get(clave));
                clavesResto.add(clave);
            }
            int espacio = Math.max(0, carga - resto.size());
            List<Long> quintoConservado = new ArrayList<Long>(quinto.subList(0, Math.min(espacio, quinto.size())));
            List<Long> ajustada = new ArrayList<Long>(resto);
            ajustada.addAll(quintoConservado);
            escenario.setUnidadesIds(ajustada);
            String clave = StringUtils.defaultString(escenario.getTipoEscenario());
            if (quintoConservado.isEmpty()) {
                condicionesRn61Proyeccion.put(clave, "RN 6.1.2 d: las UD de 5.º no caben después de incluir las pendientes"
                        + " ofertadas sin exceder " + carga + " UD; esta alternativa no incluye UD de 5.º.");
            } else {
                int retiradas = quinto.size() - quintoConservado.size();
                condicionesRn61Proyeccion.put(clave, condicion + (retiradas > 0
                        ? " Se retiraron " + retiradas + (retiradas == 1 ? " UD" : " UD") + " de 5.º para no exceder "
                                + carga + " UD." : ""));
            }
        }
    }

    public String getCondicionRn61Proyeccion(EscenarioCargaDTO escenario) {
        return escenario == null ? null : condicionesRn61Proyeccion.get(StringUtils.defaultString(escenario.getTipoEscenario()));
    }

    /** Resumen de la preselección actual por tipo: reprobadas, pendientes por baja, anteriores y nuevas. */
    private String describirPreseleccionPropuesta(PendientesRegistroV2 ruta) {
        Set<String> reprobadas = new LinkedHashSet<String>(ruta.reprobadasOfertadas);
        Set<String> bajas = new LinkedHashSet<String>(ruta.bajasOfertadas);
        Set<String> anteriores = new LinkedHashSet<String>(ruta.anterioresOfertadas);
        List<String> repSel = new ArrayList<String>();
        List<String> bajSel = new ArrayList<String>();
        java.util.TreeMap<Integer, Integer> antPorSemestre = new java.util.TreeMap<Integer, Integer>();
        java.util.TreeMap<Integer, Integer> nuevasPorSemestre = new java.util.TreeMap<Integer, Integer>();
        Set<String> vistas = new LinkedHashSet<String>();
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila == null || !Boolean.TRUE.equals(fila.getPreseleccionada()) || StringUtils.isBlank(fila.getClave())) continue;
            String clave = fila.getClave().trim();
            if (!vistas.add(clave)) continue;
            int semestre = fila.getSemestre() == null ? 0 : fila.getSemestre().intValue();
            if (reprobadas.contains(clave)) repSel.add(clave);
            else if (bajas.contains(clave)) bajSel.add(clave);
            else if (anteriores.contains(clave)) antPorSemestre.merge(semestre, 1, Integer::sum);
            else nuevasPorSemestre.merge(semestre, 1, Integer::sum);
        }
        List<String> partes = new ArrayList<String>();
        if (!repSel.isEmpty()) partes.add(repSel.size() <= 3 ? IdentidadCurricularV2Util.unir(repSel)
                : repSel.size() + " UD reprobadas");
        if (!bajSel.isEmpty()) partes.add(bajSel.size() <= 3 ? IdentidadCurricularV2Util.unir(bajSel)
                : bajSel.size() + " UD pendientes por baja");
        if (!antPorSemestre.isEmpty()) partes.add(describirPorSemestre(antPorSemestre, "obligatoria", "obligatorias"));
        if (!nuevasPorSemestre.isEmpty()) partes.add(describirPorSemestre(nuevasPorSemestre, "UD nueva", "UD nuevas"));
        return partes.isEmpty() ? null : IdentidadCurricularV2Util.unir(partes);
    }

    private static String describirPorSemestre(java.util.TreeMap<Integer, Integer> conteo, String singular, String plural) {
        int total = 0;
        List<String> semestres = new ArrayList<String>();
        for (Map.Entry<Integer, Integer> entrada : conteo.entrySet()) {
            total += entrada.getValue().intValue();
            if (entrada.getKey().intValue() > 0) semestres.add(IdentidadCurricularV2Util.ordinalSemestre(entrada.getKey().intValue()));
        }
        String base = total + " " + (total == 1 ? singular : plural);
        if (semestres.isEmpty()) return base;
        return base + " de " + IdentidadCurricularV2Util.unir(semestres) + (semestres.size() == 1 ? " semestre" : " semestres");
    }

    /** Preseleccionadas de regularización con las etiquetas actuales (P-7 y prioritarias V2), por clave. */
    private List<String> clavesPreseleccionadasRegularizacion() {
        List<String> claves = new ArrayList<String>();
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila != null && Boolean.TRUE.equals(fila.getPreseleccionada()) && esFilaRegularizacionPropia(fila)
                    && !StringUtils.isBlank(fila.getClave()) && !claves.contains(fila.getClave())) {
                claves.add(fila.getClave());
            }
        }
        return claves;
    }

    private String clavesBloqueadasSeriacion() {
        if (resultadoEvaluacionV2 != null) {
            List<String> v2 = IdentidadCurricularV2Util.bloqueadasPorSeriacion(resultadoEvaluacionV2);
            return v2.isEmpty() ? "las UD involucradas" : StringUtils.join(v2, ", ");
        }
        LinkedHashSet<String> claves = new LinkedHashSet<String>();
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila != null && Boolean.TRUE.equals(fila.getBloqueada()) && !StringUtils.isBlank(fila.getClave())) {
                claves.add(fila.getClave());
            }
        }
        return claves.isEmpty() ? "las UD involucradas" : StringUtils.join(claves, ", ");
    }

    /** RN-8.2: la condición interbloque es informativa y no integra bloqueos. */
    public int getConteoPendientesPorSeriacion() {
        int total = 0;
        for (FilaAsistidaDTO fila : obtenerFilasPlanas())
            if (fila != null && "PENDIENTE_POR_SERIACION".equalsIgnoreCase(fila.getEstatusPeriodo())) total++;
        return total;
    }

    private String clavesPendientesPorSeriacion() {
        List<String> claves = new ArrayList<String>();
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) if (fila != null
                && "PENDIENTE_POR_SERIACION".equalsIgnoreCase(fila.getEstatusPeriodo())
                && !StringUtils.isBlank(fila.getClave())) claves.add(fila.getClave());
        return claves.isEmpty() ? "la UD subsecuente" : StringUtils.join(claves, ", ");
    }

    private String detallePendienteInterbloque(boolean terceraPersona) {
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila != null && "PENDIENTE_POR_SERIACION".equalsIgnoreCase(fila.getEstatusPeriodo())) {
                String antecedente = valorTexto(fila.getAntecedenteClave(), "la antecedente del bloque 1");
                return terceraPersona
                        ? "La subsecuente puede registrarse si el estudiante incluye " + antecedente
                                + " en el bloque 1. Si no la acredita, el registro de la subsecuente se cierra sin calificación ni consumo de oportunidad."
                        : "Puedes registrarla si incluyes " + antecedente
                                + " en el bloque 1. Si no la acreditas, el registro de la subsecuente se cierra sin calificación ni consumo de oportunidad.";
            }
        }
        return terceraPersona
                ? "La subsecuente puede registrarse si el estudiante incluye la antecedente del bloque 1."
                : "Puedes registrarla si incluyes la antecedente del bloque 1.";
    }

    private String construirRespuestaPaqueteEvidencia() {
        if (vistaGestor) {
            return construirTextoPaqueteEvidenciaGestor();
        }
        StringBuilder texto = new StringBuilder();
        texto.append("Para documentar el caso conviene integrar: estudiante ").append(valorTexto(matriculaPersonaObjetivo, "-"))
                .append(", periodo ").append(valorTexto(contexto != null ? contexto.getPeriodoActivo() : null, "-"))
                .append(", situación ").append(valorTexto(contexto != null ? contexto.getSituacionAcademicaPeriodo() : null, "-"))
                .append(", riesgo ").append(obtenerNivelRiesgo()).append(", ");
        texto.append("UD prioritarias ").append(getConteoUdPendientesPanel()).append(" y regla aplicada ").append(obtenerCodigoReglaAplicada()).append(". ");
        if (!getFilasUdPrioritarias().isEmpty()) {
            texto.append("Adjunta al menos la relación de UD causantes y la acción sugerida del motor académico.");
        } else {
            texto.append("No se identificaron UD prioritarias visibles; revisar consistencia de datos del contexto.");
        }
        return texto.toString().trim();
    }

    public boolean isPaqueteEvidenciaPanelSeleccionado() {
        return "Paquete de evidencia".equalsIgnoreCase(accionPanelSeleccionada);
    }

    public String getPeriodoEvidenciaGestor() {
        return getPeriodoReinscripcionObjetivo();
    }

    /** Misma regla dominante que la pestaña Regla aplicada; termina en punto. */
    public String getReglaAplicadaPanelGestor() {
        String dominante = reglaDominanteV2();
        if (dominante != null) return dominante;
        String legado = StringUtils.defaultString(obtenerCodigoReglaAplicada())
                .replaceAll("\\s*\\((criterio|motivo)=[^)]*\\)", "").replaceAll("\\b[A-Z]+(_[A-Z0-9]+)+\\b", "").trim();
        return legado.endsWith(".") ? legado : legado + ".";
    }

    public String getDetallePaqueteEvidenciaGestor() {
        return getFilasUdPrioritarias().isEmpty()
                ? "No se identificaron UD prioritarias visibles; se debe revisar la consistencia de datos del contexto."
                : "Adjunta, al menos, la relación de unidades didácticas asociadas al caso y la acción sugerida por el asistente de inscripción y orientación educativa.";
    }

    /** Texto común para todas las ramas XHTML del paquete de evidencia. */
    public String getResumenUdPrioritariasEvidenciaGestor() {
        return describirUdPrioritariasEvidencia() + ".";
    }

    private String construirTextoPaqueteEvidenciaGestor() {
        StringBuilder texto = new StringBuilder();
        texto.append("Para documentar este caso, integra los siguientes datos del expediente: ")
                .append("Estudiante: ").append(valorTexto(matriculaPersonaObjetivo, "-")).append(". ")
                .append("Periodo: ").append(getPeriodoEvidenciaGestor()).append(". ")
                .append("Situación académica: ").append(getSituacionAcademicaVisibleGestor()).append(". ")
                .append("Riesgo estimado: ").append(obtenerNivelRiesgo()).append(". ")
                .append(describirUdPrioritariasEvidencia()).append(". ")
                .append("Regla aplicada: ").append(getReglaAplicadaPanelGestor()).append(" ")
                .append(getDetallePaqueteEvidenciaGestor());
        return texto.toString().trim();
    }

    /** Paquete de evidencia: misma cifra y lista que el Hub, más la ruta de regularización con oferta. */
    private String describirUdPrioritariasEvidencia() {
        if (resultadoEvaluacionV2 != null) {
            List<String> prioritarias = IdentidadCurricularV2Util.prioritariasPorClave(resultadoEvaluacionV2);
            StringBuilder texto = new StringBuilder("UD prioritarias: ").append(prioritarias.size());
            if (!prioritarias.isEmpty()) texto.append(" (").append(StringUtils.join(prioritarias, ", ")).append(")");
            List<String> conOferta = calcularPendientesRegistroV2().regularizacionOfertada();
            if (!conOferta.isEmpty()) {
                texto.append(". UD de regularización con oferta: ").append(conOferta.size())
                        .append(" (").append(StringUtils.join(conOferta, ", ")).append(")");
            }
            return texto.toString();
        }
        List<FilaAsistidaDTO> pendientes = obtenerFilasPlanas().stream().filter(this::esFilaNoAcreditada)
                .sorted(Comparator.comparing(FilaAsistidaDTO::getClave, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
        if (pendientes.isEmpty()) return "UD prioritarias: 0";
        List<String> etiquetas = pendientes.stream().map(fila -> valorTexto(fila.getClave(), "UD") + " – "
                + limpiaAsignatura(valorTexto(fila.getAsignatura(), "Sin referencia"))).collect(Collectors.toList());
        return "UD prioritarias: " + pendientes.size() + " (" + StringUtils.join(etiquetas, "; ") + ")";
    }

    private String construirRespuestaMensajeSugerido() {
        if (vistaGestor) {
            String texto = getIntroduccionMensajeSugeridoGestor();
            List<String> vinetas = getVinetasMensajeSugeridoGestor();
            return vinetas.isEmpty() ? texto : texto + " " + StringUtils.join(vinetas, " ");
        }
        if (obtenerMensajeEstudianteV2() != null) {
            return obtenerMensajeEstudianteV2();
        }
        return construirRespuestaIrregularidad();
    }

    public boolean isMensajeSugeridoPanelSeleccionado() {
        return "Mensaje sugerido".equalsIgnoreCase(accionPanelSeleccionada);
    }

    public String getIntroduccionMensajeSugeridoGestor() {
        int pendientes = getConteoUdPendientesPanel();
        int cargaMaxima = getCargaMaximaPanel();
        if (esPeriodoCursamiento()) {
            if (pendientes >= 4) {
                return "Apreciable estudiante: Te informamos que actualmente te encuentras en periodo de cursamiento y se identifican "
                        + describirUnidades(pendientes) + " pendientes en tu trayectoria académica. Debido a la etapa del ciclo escolar, en este momento no es posible realizar modificaciones a tu carga académica vigente. Para dar continuidad adecuada a tu avance, te recomendamos:";
            }
            return "Apreciable estudiante: Te informamos que actualmente te encuentras en periodo de cursamiento y se identifican "
                    + describirUnidades(pendientes) + " pendientes en tu trayectoria académica. En este momento no es posible realizar modificaciones a tu carga académica vigente. Para preparar tu siguiente reinscripción, te recomendamos:";
        }
        String mensajeV2 = construirMensajeSugeridoV2();
        if (mensajeV2 != null) return mensajeV2;
        if (pendientes <= 0) {
            String texto = "Apreciable estudiante: te sugerimos priorizar las unidades didácticas recomendadas que cumplen la seriación, sin exceder "
                    + cargaMaxima + " UD.";
            return getConteoPendientesPorSeriacion() > 0
                    ? texto + " " + detallePendienteInterbloque(true)
                    : texto;
        }
        List<String> claves = obtenerClavesPendientesParaOrientacion();
        String unidad = pendientes == 1 ? "unidad didáctica pendiente" : "unidades didácticas pendientes";
        String registrarla = pendientes == 1 ? "registrarla" : "registrarlas";
        String tenga = pendientes == 1 ? "tenga" : "tengan";
        String texto = "Apreciable estudiante: para tu reinscripción debes atender primero " + pendientes + " "
                + unidad + " por regularizar (" + StringUtils.join(claves, ", ") + "). Te sugerimos "
                + registrarla + " en cuanto " + tenga + " oferta y, después, completar tu carga con las unidades didácticas disponibles que cumplan la seriación, sin exceder "
                + cargaMaxima + " UD.";
        String condicionada = detalleSeriacionCondicionada();
        return condicionada == null ? texto : texto + " Ten en cuenta que " + condicionada + ".";
    }

    /**
     * Mensaje sugerido dirigido al estudiante (segunda persona), construido con
     * la ruta de regularización V2 del periodo. Cada frase sólo si aplica.
     * Devuelve null si no hay adeudos ni obligatorias anteriores pendientes.
     */
    String construirMensajeSugeridoV2() {
        if (resultadoEvaluacionV2 == null) return null;
        int adeudos = resultadoEvaluacionV2.getAdeudosVigentes() == null ? 0 : resultadoEvaluacionV2.getAdeudosVigentes().intValue();
        PendientesRegistroV2 ruta = calcularPendientesRegistroV2();
        if (adeudos <= 0 && ruta.anterioresOfertadas.isEmpty()) return null;
        boolean aplicaRn64 = adeudos >= 4;
        StringBuilder texto = new StringBuilder("Apreciable estudiante: ");
        if (aplicaRn64) {
            texto.append("tienes ").append(adeudos).append(" unidades didácticas reprobadas, por lo que en ")
                    .append(getPeriodoReinscripcionObjetivo()).append(" solo puedes inscribir unidades para regularizarte.");
        } else if (adeudos > 0) {
            texto.append("tienes ").append(adeudos).append(adeudos == 1
                    ? " unidad didáctica pendiente de regularizar." : " unidades didácticas pendientes de regularizar.");
        } else {
            texto.append("tienes obligatorias de semestres anteriores pendientes de inscribir.");
        }
        List<String> partes = new ArrayList<String>();
        if (!ruta.reprobadasOfertadas.isEmpty()) {
            partes.add(IdentidadCurricularV2Util.unir(ruta.reprobadasOfertadas) + (ruta.reprobadasOfertadas.size() == 1
                    ? " (reprobada, con oferta en este periodo)" : " (reprobadas, con oferta en este periodo)"));
        }
        if (!ruta.bajasOfertadas.isEmpty()) {
            partes.add(IdentidadCurricularV2Util.unir(ruta.bajasOfertadas) + (ruta.bajasOfertadas.size() == 1
                    ? " (pendiente por baja, con oferta en este periodo)" : " (pendientes por baja, con oferta en este periodo)"));
        }
        if (!ruta.anterioresOfertadas.isEmpty()) {
            partes.add((ruta.anterioresOfertadas.size() == 1 ? "la obligatoria de semestres anteriores "
                    : "las obligatorias de semestres anteriores ") + IdentidadCurricularV2Util.unir(ruta.anterioresOfertadas));
        }
        List<String> otras = aplicaRn64 ? Collections.<String>emptyList() : otrasPreseleccionadas(ruta);
        if (!partes.isEmpty() || !otras.isEmpty()) {
            texto.append(" Te sugerimos inscribir ").append(IdentidadCurricularV2Util.unir(partes));
            if (!otras.isEmpty()) {
                texto.append(partes.isEmpty() ? "" : " y, después, ").append(IdentidadCurricularV2Util.unir(otras));
            }
            texto.append(", sin exceder ").append(getCargaMaximaPanel()).append(" UD.");
        }
        if (!ruta.adeudosSinOferta.isEmpty()) {
            texto.append(" ").append(IdentidadCurricularV2Util.unir(ruta.adeudosSinOferta))
                    .append(ruta.adeudosSinOferta.size() == 1
                            ? " no tiene oferta en este periodo; inscríbela en cuanto se oferte."
                            : " no tienen oferta en este periodo; inscríbelas en cuanto se oferten.");
        }
        String condicionada = detalleSeriacionCondicionada();
        if (condicionada != null) texto.append(" Ten en cuenta que ").append(condicionada).append(".");
        return texto.toString();
    }

    /** UD preseleccionadas que no son de regularización (avance), por clave y en orden de la tabla. */
    private List<String> otrasPreseleccionadas(PendientesRegistroV2 ruta) {
        Set<String> regularizacion = new LinkedHashSet<String>(ruta.regularizacionOfertada());
        regularizacion.addAll(ruta.adeudosSinOferta);
        List<String> otras = new ArrayList<String>();
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila == null || !Boolean.TRUE.equals(fila.getPreseleccionada()) || StringUtils.isBlank(fila.getClave())) continue;
            String clave = fila.getClave().trim();
            if (!regularizacion.contains(clave) && !otras.contains(clave)) otras.add(clave);
        }
        return otras;
    }

    private String detalleSeriacionCondicionada() {
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila != null && "PENDIENTE_POR_SERIACION".equalsIgnoreCase(fila.getEstatusPeriodo())) {
                return valorTexto(fila.getClave(), "La UD subsecuente")
                        + " puede registrarse pendiente por seriación si incluyes "
                        + valorTexto(fila.getAntecedenteClave(), "su antecedente")
                        + " en el bloque 1. Si no la acreditas, el registro de la subsecuente se cierra sin calificación ni consumo de oportunidad";
            }
            if (fila != null && "CONDICIONADA".equalsIgnoreCase(fila.getEstatusPeriodo())
                    && !StringUtils.isBlank(fila.getMotivoPrincipal())) {
                String detalle = fila.getMotivoPrincipal().replaceFirst("^Requiere acreditar\\s+", "");
                return valorTexto(fila.getClave(), "La UD") + " requiere acreditar antes " + detalle.replaceAll("\\.$", "");
            }
        }
        return null;
    }

    private List<String> obtenerClavesPendientesParaOrientacion() {
        return obtenerFilasPlanas().stream().filter(this::esFilaNoAcreditada)
                .map(FilaAsistidaDTO::getClave).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
    }

    private String clavesPendientesParaOrientacion() {
        return StringUtils.join(obtenerClavesPendientesParaOrientacion(), ", ");
    }

    public List<String> getVinetasMensajeSugeridoGestor() {
        List<String> vinetas = new ArrayList<String>();
        if (!vistaGestor) {
            return vinetas;
        }
        int pendientes = getConteoUdPendientesPanel();
        if (!esPeriodoCursamiento() && pendientes <= 0) {
            vinetas.add("Respeta el cupo disponible y el límite máximo permitido de " + getCargaMaximaPanel() + " UD para el periodo.");
            vinetas.add("Selecciona primero las unidades didácticas obligatorias correspondientes a tu avance y, posteriormente, verifica si cuentas con margen disponible para agregar unidades didácticas optativas o adicionales.");
            return vinetas;
        }
        // Cada viñeta sólo si su condición se cumple.
        if (getUnidadesActualesRegistradasResumen() > 0) {
            vinetas.add("Concluye las unidades didácticas activas del periodo.");
        }
        if (getConteoSeriacionPanel() > 0) {
            vinetas.add("Antes de inscribir " + clavesBloqueadasSeriacion()
                    + ", acredita sus unidades didácticas antecedentes.");
        }
        if (esPeriodoCursamiento() && pendientes >= 4) {
            vinetas.add("Prepara la reinscripción priorizando las unidades didácticas pendientes.");
        }
        return vinetas;
    }

    private String construirRespuestaProgresoEstudiante() {
        if (isEstadoOperativoInscripcion() && contexto != null && contexto.getSemestreAInscribir() != null) {
            if (resultadoEvaluacionV2 != null
                    && resultadoEvaluacionV2.getEvaluacionCargaAcademica() != null
                    && Boolean.TRUE.equals(resultadoEvaluacionV2.getEvaluacionCargaAcademica().getAplicaRn64())) {
                return vistaGestor
                        ? "El estudiante tiene 4 o más unidades reprobadas. En este periodo solo puede inscribir unidades para regularizarse: reprobadas, pendientes por baja y obligatorias de semestres anteriores."
                        : "Tienes 4 o más unidades reprobadas. En este periodo solo puedes inscribir unidades para regularizarte: reprobadas, pendientes por baja y obligatorias de semestres anteriores.";
            }
            List<String> regularizacion = clavesPreseleccionadasRegularizacion();
            StringBuilder respuesta = new StringBuilder();
            if (!regularizacion.isEmpty()) {
                respuesta.append(vistaGestor ? "Primero se preseleccionan las UD del estudiante por regularizar ("
                        : "Primero se preseleccionan tus UD por regularizar (")
                        .append(IdentidadCurricularV2Util.unir(regularizacion)).append(") y después ");
            } else {
                respuesta.append(vistaGestor ? "Se preseleccionan primero " : "Primero se preseleccionan ");
            }
            respuesta.append(vistaGestor ? "las obligatorias ofertadas del semestre " : "las obligatorias de ")
                    .append(contexto.getSemestreAInscribir()).append(vistaGestor ? ", hasta " : ".º semestre ofertadas, hasta ")
                    .append(getCargaMaximaPanel()).append(" UD. ")
                    .append(vistaGestor ? "La selección puede ajustarse; también puede incluir UD posteriores si cumple sus requisitos y hay espacio."
                            : "Puedes cambiar la selección; también puedes elegir UD posteriores si cumples sus requisitos y tienes espacio.")
                    .append(condicionRn61Orientacion());
            return respuesta.toString();
        }
        switch (resolverEscenarioRiesgoPanel()) {
        case "REGULAR":
            return "Presentas una situación académica regular sin unidades didácticas pendientes. Tu atención prioritaria es acreditar la totalidad de las unidades didácticas de tu semestre vigente para seleccionar la totalidad de tus unidades didácticas del próximo semestre.";
        case "SERIACION":
            return "Presentas una situación irregular con seriación pendiente. Tu atención inmediata es dar prioridad de registro a las unidades didácticas antecedentes en cuanto se oferten.";
        case "BAJA":
            return "Te encuentras en reincorporación. Tu atención inmediata es seleccionar las unidades didácticas ofertadas en este periodo para reactivar tu trayectoria académica.";
        default:
            return "Presentas una situación académica irregular con "
                    + describirUnidadesPendientes(getConteoUdNoAcreditadasPanel())
                    + ". Tu atención inmediata es dar prioridad de registro en cuanto "
                    + formaOferta(getConteoUdNoAcreditadasPanel()) + ".";
        }
    }

    private String construirRespuestaMantenerAvance() {
        return "Mantienes una situación académica regular. Para conservar ese avance, acredita la totalidad de tus unidades didácticas activas, prioriza las obligatorias del siguiente bloque o semestre y agrega optativas sólo cuando sigan siendo compatibles con tu carga y seriación.";
    }

    private String construirRespuestaCuidadosEstudiante() {
        if (!getMensajesPreventivosEstudianteV2().isEmpty()) {
            return "Debes cuidar lo siguiente: " + String.join(" ", getMensajesPreventivosEstudianteV2());
        }
        if (isEstudianteRegularContexto()) {
            StringBuilder texto = new StringBuilder();
            texto.append("Mantén la continuidad que ya tienes: acredita todas tus UD activas, prioriza las obligatorias del trayecto inmediato y complementa con optativas solo si siguen siendo compatibles con tu carga y seriación.");
            if (getCargaMaximaPanel() > 0) {
                texto.append(" Conserva una carga equilibrada dentro del máximo de ").append(getCargaMaximaPanel()).append(" UD.");
            }
            return texto.toString();
        }
        StringBuilder texto = new StringBuilder();
        texto.append("Debes cuidar tres puntos: ");
        texto.append("1) seriación");
        if (getConteoSeriacionPanel() > 0) {
            texto.append(" porque hay ").append(describirRestricciones(getConteoSeriacionPanel()))
                    .append(" activas");
        }
        texto.append(", 2) carga máxima de ").append(getCargaMaximaPanel()).append(" UD, ");
        texto.append("y 3) prioridad de las UD no acreditadas u obligatorias antes de agregar opciones adicionales.");
        return texto.toString();
    }

    /**
     * Escenario del Asistente virtual con datos V2 (no con la regla local de seriación):
     * RN 6.4 > reincorporación > 1–3 adeudos > seriación > carga ordinaria.
     */
    String escenarioOrientacionV2() {
        int adeudos = getAdeudosVigentesParaAlertaV16();
        if (adeudos >= 4) return "RN64";
        if (isEscenarioBajaTemporalOParcial()) return "BAJA";
        if (adeudos > 0) return "ADEUDOS";
        if (getConteoSeriacionPanel() > 0) return "SERIACION";
        return "REGULAR";
    }

    private String sinExcederCarga() {
        return getCargaMaximaPanel() > 0 ? ", sin exceder " + getCargaMaximaPanel() + " UD" : "";
    }

    /** RN 6.1 condicionado: condición para UD de 5.º, o vacío si no aplica. */
    private String condicionRn61Orientacion() {
        String condicion = getTextoCondicionRn61();
        return condicion == null ? "" : " " + condicion;
    }

    /** "Simular carga" / "Preparar próximo período", construido por caso. */
    private String construirRespuestaPreparacionPeriodo() {
        String periodo = getPeriodoReinscripcionObjetivo();
        switch (escenarioOrientacionV2()) {
        case "RN64":
            return vistaGestor
                    ? "El estudiante debe integrar primero sus UD reprobadas con oferta y sus obligatorias de semestres anteriores; no puede inscribir UD nuevas mientras tenga 4 o más reprobadas."
                    : "Integra primero tus UD reprobadas con oferta y tus obligatorias de semestres anteriores; no puedes inscribir UD nuevas mientras tengas 4 o más reprobadas.";
        case "ADEUDOS":
            return (vistaGestor
                    ? "El estudiante debe integrar primero sus UD reprobadas con oferta; si no se ofertan, puede completar su carga con obligatorias no seriadas u optativas elegibles."
                    : "Integra primero tus UD reprobadas con oferta; si no se ofertan, puedes completar tu carga con obligatorias no seriadas u optativas elegibles.")
                    + condicionRn61Orientacion();
        case "BAJA":
            return vistaGestor
                    ? "Se sugiere proyectar una carga académica acorde con la disponibilidad del estudiante para asegurar una reincorporación continua."
                    : "Proyecta una carga académica de acuerdo con tu disponibilidad para asegurar una reincorporación continua.";
        case "SERIACION":
            return vistaGestor
                    ? "El simulador refleja solo las UD disponibles que no requieren la seriación pendiente. Si la UD antecedente no se oferta, la carga puede simularse con optativas disponibles."
                    : "El simulador refleja solo las UD disponibles que no requieren la seriación pendiente. Si la UD antecedente no se oferta, puedes simular la carga con optativas disponibles.";
        default:
            return vistaGestor
                    ? "La trayectoria del estudiante se mantiene regular. El simulador permite proyectar sus UD del próximo periodo " + periodo
                            + " con una carga equilibrada" + sinExcederCarga() + "."
                    : "Tu trayectoria se mantiene regular. Utiliza el simulador para proyectar tus UD del próximo periodo " + periodo
                            + " con una carga equilibrada" + sinExcederCarga() + ".";
        }
    }

    private String construirRespuestaRegularizacionPrioritaria() {
        if (getConteoUdNoAcreditadasPanel() <= 0) {
            return construirRespuestaUdPrimero();
        }
        StringBuilder texto = new StringBuilder();
        texto.append("Tu prioridad es regularizar primero las ").append(getConteoUdNoAcreditadasPanel())
                .append(" UD no acreditadas que hoy están afectando más tu continuidad académica. ");
        texto.append(construirRespuestaUdPrimero());
        return texto.toString().trim();
    }

    private String construirRespuestaSeriacion() {
        switch (resolverEscenarioRiesgoPanel()) {
        case "REGULAR":
            return "No se identifican bloqueos por seriación en tu trayectoria actual. Puedes seleccionar la totalidad de las unidades didácticas ofertadas correspondientes a tu semestre activo.";
        case "SERIACION":
            return "Acreditar la unidad didáctica antecedente es requisito obligatorio para desbloquear las unidades didácticas subsecuentes.";
        case "BAJA":
            return "Verifica la disponibilidad de las unidades didácticas pendientes tras tu periodo de inactividad. Si una unidad didáctica obligatoria no se oferta, selecciona optativas para mantenerte como estudiante activo.";
        default:
            return "Es necesario priorizar las unidades didácticas pendientes. Si tus unidades didácticas pendientes no se ofertan en este periodo, puedes seleccionar unidades optativas disponibles para mantener tu estatus activo.";
        }
    }

    /** "Confirmar selección", construido por caso. */
    private String construirRespuestaConfirmacionSeleccion() {
        switch (escenarioOrientacionV2()) {
        case "RN64":
            return vistaGestor
                    ? "Se confirma que la selección del estudiante incluya solo UD de regularización: sus reprobadas con oferta y sus obligatorias de semestres anteriores."
                    : "Confirma que tu selección incluya solo UD de regularización: tus reprobadas con oferta y tus obligatorias de semestres anteriores.";
        case "ADEUDOS":
            return (vistaGestor
                    ? "Se confirma que la selección del estudiante incluya primero sus UD reprobadas con oferta" + sinExcederCarga() + "."
                    : "Confirma que tu selección incluya primero tus UD reprobadas con oferta" + sinExcederCarga() + ".")
                    + condicionRn61Orientacion();
        case "SERIACION":
            return vistaGestor
                    ? "Se valida que la selección del estudiante incluya la UD seriada pendiente; acreditarla le permitirá avanzar en su trayectoria."
                    : "Valida que hayas incluido la UD seriada pendiente; acreditarla te permitirá avanzar en tu trayectoria.";
        case "BAJA":
            return vistaGestor
                    ? "Se valida que la selección del estudiante incluya las UD pendientes por reincorporación; acreditarlas le permitirá avanzar en su trayectoria."
                    : "Valida que hayas incluido las UD pendientes por reincorporación; acreditarlas te permitirá avanzar en tu trayectoria.";
        default:
            return vistaGestor
                    ? "Se verifica que la carga proyectada del estudiante cumpla con los créditos del periodo" + sinExcederCarga() + "."
                    : "Verifica que tu carga proyectada cumpla con los créditos del periodo" + sinExcederCarga() + ".";
        }
    }

    private String getResumenDiagnosticoAsistenteVirtual() {
        switch (resolverEscenarioRiesgoPanel()) {
        case "REGULAR":
            return vistaGestor
                    ? "El estudiante conserva una situación académica regular sin unidades didácticas pendientes. El objetivo es orientar la selección de la carga del siguiente periodo para dar continuidad a su trayectoria académica."
                    : "Conservas una situación académica regular sin unidades didácticas pendientes. Tu objetivo es seleccionar la carga del siguiente periodo para mantener la continuidad de tu trayectoria académica.";
        case "SERIACION":
            return "Presentas " + describirUnidadesPendientes(getConteoAntecedentesPendientesRiesgo())
                    + " que bloquean el registro de "
                    + describirUnidades(getConteoSeriacionPanel()) + " posteriores.";
        case "BAJA":
            return "Registras " + describirUnidadesPendientes(getConteoUdPendientesBaja())
                    + " por reincorporación. Revisa la oferta educativa vigente para reactivar tu avance académico.";
        default:
            int pendientes = getConteoUdNoAcreditadasPanel();
            return "Presentas " + describirUnidadesPendientes(pendientes)
                    + " por regularizar. Tu prioridad es registrar " + referenciaUnidades(pendientes)
                    + " en cuanto " + formaOferta(pendientes) + ".";
        }
    }

    public String getEtiquetaResumenPanelAsistenteVirtual() {
        return vistaGestor ? "Resumen técnico" : "Resumen diagnóstico";
    }

    public String getTituloResumenDiagnosticoAsistenteVirtual() {
        switch (resolverEscenarioRiesgoPanel()) {
        case "REGULAR":
            return "Situación académica regular";
        case "BAJA":
            return "Situación académica actual: Reincorporación";
        default:
            return "Situación académica irregular";
        }
    }

	static String formatearEstadoEnOracion(String estado) {
		if (StringUtils.isBlank(estado)) return estado;
		return StringUtils.capitalize(estado.trim().toLowerCase(Locale.ROOT).replace('_', ' '));
	}

    public String getContenidoResumenDiagnosticoAsistenteVirtual() {
        // La vista del gestor renderiza este getter, no getResumenDiagnosticoSituacion().
        if (vistaGestor) {
            return getResumenDiagnosticoSituacion();
        }
        return getResumenDiagnosticoAsistenteVirtual();
    }

    public boolean isMostrarResultadoMotorV2() {
        return resultadoEvaluacionV2 != null;
    }

    public String getResumenMotorV2() {
        return getResumenDiagnosticoSituacion();
    }

    /**
     * Prioridad de la causa mostrada: RN 6.4 > RN 4.2 e > seriación. El XHTML
     * agrega el punto final. RN 6.1 (quinto) se informa en el Simulador.
     */
    public String getMensajeRestriccionDiagnosticoV2() {
        if (resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getAdeudosVigentes() != null
                && resultadoEvaluacionV2.getAdeudosVigentes().intValue() >= 4) {
            String n3 = vistaGestor ? AsistenteCurricularV2ResultadoAdapter.MENSAJE_RN_6_4_GESTOR
                    : AsistenteCurricularV2ResultadoAdapter.MENSAJE_RN_6_4;
            return StringUtils.removeEnd(n3, ".");
        }
        if (!calcularPendientesRegistroV2().anterioresOfertadas.isEmpty()) {
            return vistaGestor
                    ? "Antes de inscribir UD nuevas, el estudiante debe incluir las obligatorias pendientes de semestres anteriores"
                    : "Antes de inscribir UD nuevas, debes incluir las obligatorias pendientes de semestres anteriores";
        }
        if (getConteoSeriacionPanel() > 0) {
            return "Hay UD pendientes por seriación que requieren acreditar su antecedente";
        }
        if (getConteoUdNoAcreditadasPanel() > 0) {
            return "Hay UD pendientes de regularizar";
        }
        return "No se identifican restricciones curriculares vigentes";
    }

    public int getUdPendientesAcreditarDiagnosticoV2() {
        return getConteoUdNoAcreditadasPanel();
    }

    public int getUdBloqueadasSeriacionDiagnosticoV2() {
        if (resultadoEvaluacionV2 != null) return getConteoSeriacionPanel();
        // El diagnóstico del contexto se recalcula en cada apertura de la
        // vista. Debe prevalecer sobre un expediente V2 persistido, pues la
        // seriación puede cambiar inmediatamente cuando se acredita o se
        // registra una UD antecedente.
        if (contexto != null && contexto.getDiagnosticoActual() != null) {
            return valor(contexto.getDiagnosticoActual().getMateriasBloqueadasPorSeriacion());
        }
        return 0;
    }

    public int getUdPendientesRegistroOfertadasDiagnosticoV2() {
        Set<String> claves = new LinkedHashSet<String>();
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (fila == null || !Boolean.TRUE.equals(fila.getOfertada()) || !esFilaRegularizacion(fila)) continue;
            DecisionUnidadCurricularV2DTO decision = decisionV2(fila);
            if (decision != null && decision.getMotivos() != null
                    && (decision.getMotivos().contains(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA)
                    || decision.getMotivos().contains(CodigoMotivoCurricularV2.RUTA_REGULARIZACION_NUNCA_INSCRITA)
                    || decision.getMotivos().contains(CodigoMotivoCurricularV2.BAJA_PARCIAL))) {
                claves.add(StringUtils.defaultString(fila.getClave(), "ID:" + fila.getUdId()));
            }
        }
        return claves.size();
    }

    /**
     * Ruta de regularización del periodo, por clave del plan, desde las
     * decisiones V2 y el mapa del plan (misma fuente que Simulador y Hub).
     * Orden: preselección, semestre y clave.
     */
    static final class PendientesRegistroV2 {
        final List<String> reprobadasOfertadas = new ArrayList<String>();
        final List<String> bajasOfertadas = new ArrayList<String>();
        final List<String> anterioresOfertadas = new ArrayList<String>();
        final List<String> adeudosSinOferta = new ArrayList<String>();
        final List<String> anterioresSinOferta = new ArrayList<String>();
        final java.util.TreeSet<Integer> semestresAnteriores = new java.util.TreeSet<Integer>();
        final List<String> detalle = new ArrayList<String>();
        int sinOferta;

        int ofertadas() { return reprobadasOfertadas.size() + bajasOfertadas.size() + anterioresOfertadas.size(); }
        int total() { return ofertadas() + sinOferta; }
        List<String> regularizacionOfertada() {
            List<String> todas = new ArrayList<String>(reprobadasOfertadas);
            todas.addAll(bajasOfertadas);
            todas.addAll(anterioresOfertadas);
            return todas;
        }
    }

    private static final class UdRutaV2 {
        String clave;
        String categoria;
        boolean ofertada;
        Integer orden;
        Integer semestre;
        int reprobaciones;
    }

    PendientesRegistroV2 calcularPendientesRegistroV2() {
        PendientesRegistroV2 resumen = new PendientesRegistroV2();
        if (contexto == null || resultadoEvaluacionV2 == null) return resumen;
        List<UnidadDecisionInscripcionDTO> universo = contexto.getUnidadesMapaPlan() == null
                || contexto.getUnidadesMapaPlan().isEmpty() ? contexto.getUnidades() : contexto.getUnidadesMapaPlan();
        if (universo == null) return resumen;
        Integer referencia = resultadoEvaluacionV2.getSemestreReferencia();
        Map<String, UdRutaV2> porClave = new LinkedHashMap<String, UdRutaV2>();
        for (UnidadDecisionInscripcionDTO unidad : universo) {
            if (unidad == null) continue;
            String clave = StringUtils.isBlank(unidad.getClave()) ? "ID " + unidad.getUdId() : unidad.getClave().trim();
            DecisionUnidadCurricularV2DTO decision = unidad.getUdId() == null ? null : decisionesV2PorPrograma.get(unidad.getUdId());
            String tipo = null;
            if (decision != null && decision.getMotivos() != null
                    && decision.getMotivos().contains(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA)) {
                tipo = "REPROBADA";
            } else if (decision != null && decision.getMotivos() != null
                    && decision.getMotivos().contains(CodigoMotivoCurricularV2.BAJA_PARCIAL)) {
                tipo = "BAJA";
            } else if (unidad.getTipoUd() != null && unidad.getTipoUd().toUpperCase().contains("OBLIGATORIA")
                    && "NO_INSCRITA".equalsIgnoreCase(unidad.getEstatusHistorico())
                    && referencia != null && unidad.getSemestre() != null
                    && unidad.getSemestre().intValue() < referencia.intValue()) {
                tipo = "ANTERIOR";
            }
            if (tipo == null) continue;
            UdRutaV2 ud = porClave.get(clave);
            if (ud == null) {
                ud = new UdRutaV2();
                ud.clave = clave;
                ud.categoria = tipo;
                porClave.put(clave, ud);
            }
            ud.ofertada = ud.ofertada || Boolean.TRUE.equals(unidad.getOfertada());
            if (decision != null && decision.getReprobaciones() != null)
                ud.reprobaciones = Math.max(ud.reprobaciones, decision.getReprobaciones().intValue());
            if (unidad.getOrdenPreseleccion() != null && (ud.orden == null || unidad.getOrdenPreseleccion() < ud.orden))
                ud.orden = unidad.getOrdenPreseleccion();
            if (unidad.getSemestre() != null && (ud.semestre == null || unidad.getSemestre() < ud.semestre))
                ud.semestre = unidad.getSemestre();
        }
        List<UdRutaV2> ordenadas = new ArrayList<UdRutaV2>(porClave.values());
        // Preselección vigente; después RN 6.3 b / 4.2: más reprobaciones, semestre y clave.
        ordenadas.sort(Comparator.comparing((UdRutaV2 ud) -> ud.orden, Comparator.nullsLast(Integer::compareTo))
                .thenComparing((UdRutaV2 ud) -> -ud.reprobaciones)
                .thenComparing(ud -> ud.semestre, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(ud -> ud.clave));
        for (UdRutaV2 ud : ordenadas) {
            if ("ANTERIOR".equals(ud.categoria)) {
                if (ud.ofertada) {
                    resumen.anterioresOfertadas.add(ud.clave);
                    if (ud.semestre != null) resumen.semestresAnteriores.add(ud.semestre);
                } else {
                    resumen.anterioresSinOferta.add(ud.clave);
                }
            } else if (!ud.ofertada) {
                resumen.adeudosSinOferta.add(ud.clave);
            } else if ("REPROBADA".equals(ud.categoria)) {
                resumen.reprobadasOfertadas.add(ud.clave);
            } else {
                resumen.bajasOfertadas.add(ud.clave);
            }
            if (!ud.ofertada) resumen.sinOferta++;
            resumen.detalle.add(ud.clave + " – " + ("REPROBADA".equals(ud.categoria) ? "reprobada"
                    : "BAJA".equals(ud.categoria) ? "pendiente por baja" : "obligatoria de semestre anterior")
                    + (ud.ofertada ? ", ofertada" : ", sin oferta"));
        }
        return resumen;
    }

    /** Texto del contador del Asistente virtual; reemplaza "ofertadas / de semestres previos". */
    public String getTextoPendientesRegistroDiagnosticoV2() {
        PendientesRegistroV2 resumen = calcularPendientesRegistroV2();
        int total = resumen.total();
        if (total == 0) return "Sin UD pendientes de registro.";
        StringBuilder texto = new StringBuilder();
        texto.append(total).append(total == 1 ? " UD pendiente de registro: " : " UD pendientes de registro: ");
        int ofertadas = resumen.ofertadas();
        // Las partes en cero se omiten ("y 0 sin oferta", "0 ofertadas").
        if (ofertadas == 0) {
            return texto.append(total == 1 ? "sin oferta en este periodo." : "todas sin oferta en este periodo.").toString();
        }
        texto.append(ofertadas).append(ofertadas == 1 ? " ofertada en este periodo" : " ofertadas en este periodo");
        List<String> partes = new ArrayList<String>();
        int reprobadas = resumen.reprobadasOfertadas.size();
        int bajas = resumen.bajasOfertadas.size();
        int anteriores = resumen.anterioresOfertadas.size();
        if (reprobadas > 0) partes.add(reprobadas + (reprobadas == 1 ? " reprobada" : " reprobadas"));
        if (bajas > 0) partes.add(bajas + (bajas == 1 ? " pendiente por baja" : " pendientes por baja"));
        if (anteriores > 0) partes.add(anteriores + (anteriores == 1
                ? " obligatoria de semestres anteriores" : " obligatorias de semestres anteriores"));
        if (!partes.isEmpty()) texto.append(" (").append(unirNaturalmente(partes)).append(")");
        if (resumen.sinOferta > 0) texto.append(" y ").append(resumen.sinOferta).append(" sin oferta");
        return texto.append(".").toString();
    }

    public String getDetallePendientesRegistroDiagnosticoV2() {
        return formatearDetalleAyuda(calcularPendientesRegistroV2().detalle, "Sin UD pendientes de registro.");
    }

    public String getNotaCreditosPendientesDiagnosticoV2() {
        int faltan = getCreditosPendientesDiagnosticoV2();
        return vistaGestor
                ? "Al estudiante le faltan " + faltan + " créditos requeridos para concluir su programa educativo."
                : "Te faltan " + faltan + " créditos requeridos para concluir tu programa educativo.";
    }

    public int getUdPendientesRegistroPreviasDiagnosticoV2() {
        return contexto != null && contexto.getPendientesPlan() != null
                ? valor(contexto.getPendientesPlan().getPendientesRegistroSemestresPrevios()) : 0;
    }

    public int getCreditosPendientesDiagnosticoV2() {
        if (resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getCreditosTotalesPlan() != null
                && resultadoEvaluacionV2.getCreditosAcreditados() != null) {
            return Math.max(0, resultadoEvaluacionV2.getCreditosTotalesPlan().intValue()
                    - resultadoEvaluacionV2.getCreditosAcreditados().intValue());
        }
        return 0;
    }

    public String getDetalleUdPendientesAcreditarDiagnosticoV2() {
        String detalle = obtenerDetalleDiagnosticoV2("NO_ACREDITADA");
        // Los diagnósticos V2 ya persistidos pueden conservar el contador, pero
        // no los detalles por UD. Como respaldo se consulta el historial activo
        // del contexto actual para que el indicador siempre sea explicable.
        if (getUdPendientesAcreditarDiagnosticoV2() > 0 && "Sin UD relacionadas.".equals(detalle)) {
            return obtenerDetalleReprobadasActivasContexto();
        }
        return detalle;
    }

    public String getDetalleUdBloqueadasSeriacionDiagnosticoV2() {
        // El detalle persistido puede corresponder a una evaluación anterior y
        // contener toda una cadena curricular. Para el indicador visible se
        // debe explicar sólo la UD actualmente bloqueada por un antecedente
        // no acreditado, con el mismo contexto que genera el contador.
        if (resultadoEvaluacionV2 != null) {
            List<String> v2 = IdentidadCurricularV2Util.bloqueadasPorSeriacion(resultadoEvaluacionV2);
            return v2.isEmpty() ? "Sin UD relacionadas." : formatearDetalleAyuda(v2, "Sin UD relacionadas.");
        }
        String detalleActual = obtenerDetalleBloqueadasPorSeriacionContexto();
        if (getUdBloqueadasSeriacionDiagnosticoV2() > 0 && !"Sin UD relacionadas.".equals(detalleActual)) {
            return detalleActual;
        }
        return obtenerDetalleDiagnosticoV2("BLOQUEADA");
    }

    public String getDetalleUdPendientesRegistroDiagnosticoV2() {
        List<String> detalle = new ArrayList<String>();
        if (contexto != null && contexto.getPendientesPlan() != null
                && contexto.getPendientesPlan().getPendientesRegistroSemestresPreviosDetalle() != null) {
            for (String pendiente : contexto.getPendientesPlan().getPendientesRegistroSemestresPreviosDetalle()) {
                detalle.add(formatearPendienteRegistro(pendiente));
            }
        }
        if (detalle.isEmpty()) {
            return "Sin UD pendientes de registro.";
        }
        return formatearDetalleAyuda(detalle, "Sin UD pendientes de registro.");
    }

    private String obtenerDetalleDiagnosticoV2(String estatus) {
        return "Sin UD relacionadas.";
    }

    /**
     * El texto de apoyo de los indicadores se muestra como una sola línea
     * cuando hay una UD, y como lista compacta si el indicador agrupa varias.
     */
    private String formatearDetalleAyuda(List<String> detalle, String mensajeVacio) {
        if (detalle == null || detalle.isEmpty()) {
            return mensajeVacio;
        }
        List<String> elementos = detalle.stream().filter(StringUtils::isNotBlank).distinct()
                .collect(Collectors.toList());
        if (elementos.isEmpty()) {
            return mensajeVacio;
        }
        return elementos.size() == 1 ? elementos.get(0) : "• " + String.join("\n• ", elementos);
    }

    private String obtenerDetalleReprobadasActivasContexto() {
        List<String> detalle = new ArrayList<String>();
        Set<String> claves = new HashSet<String>();
        List<InscripcionMateriasReprobadasDTO> reprobadas = obtenerReprobadasActivasParaDetalle();
        for (InscripcionMateriasReprobadasDTO reprobada : reprobadas) {
            if (reprobada == null || tieneBajaParcialAplicada(reprobada)) {
                continue;
            }
            String clave = StringUtils.trimToNull(reprobada.getClavePrograma());
            String llave = clave != null ? clave.toUpperCase(Locale.ROOT) : "ID:" + reprobada.getIdPrograma();
            if (claves.add(llave)) {
                detalle.add(StringUtils.defaultString(clave) + " - "
                        + StringUtils.defaultString(reprobada.getNombrePrograma()));
            }
        }
        return formatearDetalleAyuda(detalle, "Sin UD relacionadas.");
    }

    private String obtenerDetalleBloqueadasPorSeriacionContexto() {
        Long planId = resolverIdPlanV2();
        if (contexto == null || planId == null || fecServiceFacade == null
                || fecServiceFacade.getFichaDescProgramaService() == null) {
            return "Sin UD relacionadas.";
        }
        Set<Long> noAcreditadas = new HashSet<Long>();
        for (InscripcionMateriasReprobadasDTO reprobada : obtenerReprobadasActivasParaDetalle()) {
            if (reprobada != null && !tieneBajaParcialAplicada(reprobada) && reprobada.getIdPrograma() != null
                    && !estaAprobadaEnHistorialActual(reprobada.getIdPrograma())) {
                noAcreditadas.add(reprobada.getIdPrograma());
            }
        }
        if (noAcreditadas.isEmpty()) {
            return "Sin UD relacionadas.";
        }

        List<FichaDescProgramaDTO> programas = fecServiceFacade.getFichaDescProgramaService()
                .buscarProgramasPorPlan(planId.intValue());
        if (programas == null || programas.isEmpty()) {
            return "Sin UD relacionadas.";
        }
        Set<Long> bloqueadas = new HashSet<Long>();
        Map<Long, FichaDescProgramaDTO> bloqueadasDetalle = new LinkedHashMap<Long, FichaDescProgramaDTO>();
        boolean cambio;
        do {
            cambio = false;
            for (FichaDescProgramaDTO programa : programas) {
                if (programa == null || programa.getIdPrograma() == null
                        || programa.getProgramaAntecedente() == null
                        || programa.getProgramaAntecedente().getIdPrograma() == null
                        || estaAprobadaEnHistorialActual(programa.getIdPrograma().longValue())) {
                    continue;
                }
                Long antecedente = programa.getProgramaAntecedente().getIdPrograma().longValue();
                if ((noAcreditadas.contains(antecedente) || bloqueadas.contains(antecedente))
                        && bloqueadas.add(programa.getIdPrograma().longValue())) {
                    bloqueadasDetalle.put(programa.getIdPrograma().longValue(), programa);
                    cambio = true;
                }
            }
        } while (cambio);

        List<String> detalle = new ArrayList<String>();
        Set<String> claves = new HashSet<String>();
        for (FichaDescProgramaDTO programa : bloqueadasDetalle.values()) {
            String clave = StringUtils.trimToNull(programa.getCvePrograma());
            String llave = clave != null ? clave.toUpperCase(Locale.ROOT) : "ID:" + programa.getIdPrograma();
            if (claves.add(llave)) {
                detalle.add(StringUtils.defaultString(clave) + " - " + resolveNombrePrograma(programa));
            }
        }
        return formatearDetalleAyuda(detalle, "Sin UD relacionadas.");
    }

    private boolean estaAprobadaEnHistorialActual(Long idPrograma) {
        if (idPrograma == null || contexto == null || contexto.getContextoBase() == null
                || contexto.getContextoBase().getEstadoAcademico() == null
                || contexto.getContextoBase().getEstadoAcademico().getMateriasCursadas() == null) {
            return false;
        }
        for (InscripcionMateriasCursadasDTO cursada
                : contexto.getContextoBase().getEstadoAcademico().getMateriasCursadas()) {
            if (cursada != null && idPrograma.equals(cursada.getIdPrograma())
                    && cursada.getEstatusAprobacion() != null && cursada.getEstatusAprobacion().intValue() == 1) {
                return true;
            }
        }
        return false;
    }

    private String formatearPendienteRegistro(String pendiente) {
        String texto = StringUtils.trimToEmpty(pendiente);
        if (texto.isEmpty()) {
            return texto;
        }
        int separador = texto.lastIndexOf(':');
        String clave = separador >= 0 ? StringUtils.trimToEmpty(texto.substring(separador + 1)) : texto;
        if (contexto != null && contexto.getUnidades() != null) {
            for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
                if (unidad != null && StringUtils.equalsIgnoreCase(clave, StringUtils.trimToEmpty(unidad.getClave()))) {
                    return clave + " - " + StringUtils.defaultString(unidad.getNombre());
                }
            }
        }
        String nombrePrograma = obtenerNombreProgramaPlanPorClave(clave);
        if (StringUtils.isNotBlank(nombrePrograma)) {
            return clave + " - " + nombrePrograma;
        }
        // No se conserva el prefijo técnico Sx/By del dato interno. Este caso
        // sólo ocurre si la ficha curricular está incompleta, y se mantiene la
        // clave como evidencia identificable sin inventar un nombre.
        return clave + " - Nombre de UD no disponible";
    }

    private String obtenerNombreProgramaPlanPorClave(String clave) {
        Long planId = resolverIdPlanV2();
        if (StringUtils.isBlank(clave) || planId == null || fecServiceFacade == null
                || fecServiceFacade.getFichaDescProgramaService() == null) {
            return null;
        }
        List<FichaDescProgramaDTO> programas = fecServiceFacade.getFichaDescProgramaService()
                .buscarProgramasPorPlan(planId.intValue());
        if (programas == null) {
            return null;
        }
        for (FichaDescProgramaDTO programa : programas) {
            if (programa != null && StringUtils.equalsIgnoreCase(clave, programa.getCvePrograma())) {
                return resolveNombrePrograma(programa);
            }
        }
        return null;
    }

    private List<InscripcionMateriasReprobadasDTO> obtenerReprobadasActivasParaDetalle() {
        // El contexto puede venir reducido para la vista; se consulta el
        // historial directamente para mantener explicable el contador V2.
        Long idPlan = resolverIdPlanV2();
        if (inscripcionService != null && idPersonaObjetivo != null && idPlan != null) {
            List<InscripcionMateriasReprobadasDTO> reprobadas = inscripcionService
                    .obtenerMateriasCursadasReprobadas(idPersonaObjetivo, idPlan);
            if (reprobadas != null) {
                return reprobadas;
            }
        }
        if (contexto != null && contexto.getContextoBase() != null
                && contexto.getContextoBase().getEstadoAcademico() != null
                && contexto.getContextoBase().getEstadoAcademico().getMateriasReprobadas() != null) {
            return contexto.getContextoBase().getEstadoAcademico().getMateriasReprobadas();
        }
        return Collections.emptyList();
    }

    /** Una baja temporal es semestral; solo la parcial puede excluir una UD. */
    private boolean tieneBajaParcialAplicada(InscripcionMateriasReprobadasDTO reprobada) {
        if (contexto == null || contexto.getContextoBase() == null
                || contexto.getContextoBase().getEstadoAcademico() == null
                || contexto.getContextoBase().getEstadoAcademico().getMateriasBajas() == null) {
            return false;
        }
        for (InscripcionBajasDTO baja : contexto.getContextoBase().getEstadoAcademico().getMateriasBajas()) {
            if (esBajaParcial(baja) && ((reprobada.getIdPrograma() != null && reprobada.getIdPrograma().equals(baja.getIdPrograma()))
                    || (StringUtils.isNotBlank(reprobada.getClavePrograma())
                            && reprobada.getClavePrograma().equalsIgnoreCase(baja.getClavePrograma())))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Los diagnósticos ya persistidos pueden conservar el formato anterior con
     * claves internas. Esta adaptación mantiene esos datos legibles hasta que
     * se regeneren con el nuevo formato del servicio.
     */
    private String adaptarResumenMotorParaEstudiante(String resumen) {
        String texto = resumen.trim();
        texto = texto.replace("Situación REGULAR, restricción dominante SIN_RESTRICCION_DOMINANTE",
                "Tu situación académica es regular. No se identifican restricciones académicas que limiten tu avance");
        texto = texto.replace("Situación IRREGULAR, restricción dominante AVANCE_ANUAL",
                "Tu situación académica requiere atención. Tu avance está sujeto a regularizar primero las unidades didácticas pendientes");
        texto = texto.replace("Situación IRREGULAR, restricción dominante SERIACION",
                "Tu situación académica requiere atención. Algunas unidades didácticas requieren acreditar primero sus antecedentes");
        texto = texto.replace("Situación IRREGULAR, restricción dominante NO_ACREDITACION",
                "Tu situación académica requiere atención. La prioridad es acreditar las unidades didácticas que aún tienes pendientes");
        texto = texto.replace("Situación IRREGULAR, restricción dominante OMISION",
                "Tu situación académica requiere atención. Es necesario revisar las unidades didácticas que no quedaron registradas");
        return texto.replaceAll("restricción dominante [A-Z_]+", "situación académica en revisión");
    }

    public String getTituloDictamenMotorV2() {
        return "Orientación curricular";
    }

    public String getMensajeDictamenMotorV2() {
        return getResumenDiagnosticoSituacion();
    }

    public String getAccionDictamenMotorV2() {
        return getResumenReglaAplicada();
    }

    public String getViabilidadDictamenMotorV2() {
        return resultadoEvaluacionV2 != null ? "Evaluación disponible" : "Información en revisión";
    }

    private int getConteoUdPendientesBaja() {
        int total = 0;
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (esFilaBaja(fila)) {
                total++;
            }
        }
        return total;
    }

    private String construirRespuestaIrregularidad() {
        if (obtenerMensajeEstudianteV2() != null) {
            return obtenerMensajeEstudianteV2();
        }
        if (getConteoSeriacionPanel() > 0) {
            return "Presentas una situación académica irregular y seriación pendiente. Tu atención inmediata es dar prioridad de registro a las unidades didácticas antecedentes en cuanto se oferten.";
        }
        return "Presentas una situación académica irregular con "
                + describirUnidades(getConteoUdNoAcreditadasPanel())
                + " pendientes. Tu atención inmediata es dar prioridad de registro a estas unidades didácticas en cuanto se oferten.";
    }

    private String construirRespuestaUdPrimero() {
        List<FilaAsistidaDTO> filas = getFilasUdPrioritarias();
        if (filas.isEmpty()) {
            return "No hay UD prioritarias visibles en el contexto actual. Conviene revisar si la trayectoria ya quedó regularizada o si falta sincronizar información del motor académico.";
        }
        FilaAsistidaDTO primera = filas.get(0);
        StringBuilder texto = new StringBuilder();
        texto.append("Debes atender primero ").append(valorTexto(primera.getAsignatura(), "la UD prioritaria principal"));
        if (primera.getClave() != null) {
            texto.append(" (").append(primera.getClave()).append(")");
        }
        texto.append(" porque su prioridad está marcada como ").append(valorTexto(primera.getPrioridad(), "relevante"))
                .append(" y la acción sugerida es ").append(valorTexto(primera.getAccionSugerida(), "dar seguimiento")).append(".");
        return texto.toString();
    }

    private String construirRespuestaCargaAdicional() {
        int margen = Math.max(0, getCargaMaximaPanel() - getTotalObligatoriasSeleccionadas());
        if (esPeriodoCursamiento()) {
            return "En cursamiento no agregas carga final desde esta vista. Lo útil ahora es estimar si, al cerrar el periodo, quedarás con margen para hasta "
                    + Math.max(0, getCargaMaximaPanel()) + " UD en el siguiente proceso.";
        }
        if (isEstudianteRegularContexto() && getConteoUdNoAcreditadasPanel() == 0 && getConteoSeriacionPanel() == 0) {
            return "Si tu situación se mantiene regular, puedes explorar carga adicional siempre que respetes la oferta, la seriación y la carga máxima. El margen estimado actual es de "
                    + margen + " UD.";
        }
        return "Sí puedes agregar UD adicionales sólo si después de cubrir las obligatorias todavía queda margen dentro de la carga máxima. En la situación actual el margen estimado es de "
                + margen + " UD, sujeto a oferta y seriación.";
    }

    private String construirRespuestaAcreditaTodo() {
        return "Si acreditas todas las UD activas, tu siguiente período tendrá menos restricciones, bajará el riesgo académico y podrías liberar más opciones de carga. Eso también reduce la presión sobre las UD prioritarias que hoy condicionan tu trayectoria.";
    }

    private String construirRespuestaRevisionDetalle() {
        if (vistaGestor) {
            return construirRespuestaPaqueteEvidencia();
        }
        if (!isRequiereRevisionAcademicaV2()) {
            return getTextoPrevencionTicketsV2();
        }
        return "Si detectas una inconsistencia real, reúne tu periodo activo, las UD involucradas, la prioridad mostrada y cualquier evidencia de oferta o seriación. Con eso podrás pedir apoyo académico con mejor contexto.";
    }

    public boolean isMostrarPanelPrevencionEstudianteV2() {
        return !vistaGestor && resultadoEvaluacionV2 != null;
    }

    public boolean isMostrarSeguimientoCasoEstudianteV2() {
        return !vistaGestor && resultadoEvaluacionV2 != null;
    }

    public String getEstatusCasoEstudianteV2() {
        return resultadoEvaluacionV2 != null ? "Evaluación disponible" : "Orientación general";
    }

    public String getMensajeCasoEstudianteV2() {
        return getResumenDiagnosticoSituacion();
    }

    public String getMensajeCasoEstudianteV2Html() {
        String mensaje = getMensajeCasoEstudianteV2();
        if (mensaje == null || mensaje.trim().isEmpty()) {
            return "";
        }
        String[] partes = mensaje.trim().split("(?<=\\.)\\s+");
        StringBuilder html = new StringBuilder();
        for (String parte : partes) {
            String limpia = parte != null ? parte.trim() : null;
            if (limpia == null || limpia.isEmpty()) {
                continue;
            }
            if (html.length() > 0) {
                html.append("<br/><br/>");
            }
            html.append(escapeHtml(limpia));
        }
        return html.toString();
    }

    public String getResolucionCasoEstudianteV2() {
        return "Sigue la orientación actual y vuelve a revisar tu escenario cuando cambie el periodo.";
    }

    public boolean isRequiereRevisionAcademicaV2() {
        return resultadoEvaluacionV2 == null;
    }

    public List<String> getMensajesPreventivosEstudianteV2() {
        if (vistaGestor || resultadoEvaluacionV2 == null) {
            return Collections.emptyList();
        }
        if (isEstudianteRegularContexto()) {
            List<String> mensajes = new ArrayList<String>();
            agregarMensajeUnico(mensajes, "Mantén el desempeño actual acreditando todas tus UD activas.");
            agregarMensajeUnico(mensajes, "Prioriza las UD obligatorias del tramo siguiente antes de ampliar combinaciones.");
            if (getConteoSeriacionPanel() > 0) {
                agregarMensajeUnico(mensajes, "Revisa la seriación activa antes de mover tu siguiente selección.");
            } else {
                agregarMensajeUnico(mensajes, "Si conservas este ritmo, podrás sostener una trayectoria estable en el siguiente período.");
            }
            return mensajes;
        }
        List<String> mensajes = new ArrayList<String>();
        if (getConteoUdNoAcreditadasPanel() > 0) {
            agregarMensajeUnico(mensajes, "Tu caso muestra " + getConteoUdNoAcreditadasPanel()
                    + " UD no acreditadas; regularízalas primero antes de intentar combinar carga adicional.");
        }
        if (getConteoSeriacionPanel() > 0) {
            agregarMensajeUnico(mensajes, "Hay " + getConteoSeriacionPanel()
                    + (getConteoSeriacionPanel() == 1 ? " restricción" : " restricciones")
                    + " por seriación; una UD bloqueada sólo se libera acreditando el antecedente.");
        }
        if (getConteoUdPendientesPanel() > 0) {
            agregarMensajeUnico(mensajes, "La prioridad actual es ordenar tus " + getConteoUdPendientesPanel()
                    + " UD pendientes según oferta, seriación y regla de carga máxima.");
        }
        if (mensajes.isEmpty()) {
            agregarMensajeUnico(mensajes, "Revisa primero las UD prioritarias y la carga máxima sugerida antes de pedir apoyo adicional.");
        }
        return mensajes.stream().limit(3).collect(Collectors.toList());
    }

    public String getTextoPrevencionTicketsV2() {
        if (vistaGestor) {
            return "Usa la ficha integral y la bitácora del caso antes de escalar para evitar duplicidad operativa.";
        }
        if (isRequiereRevisionAcademicaV2()) {
            return "Si después de revisar la orientación persiste una inconsistencia real de oferta, seriación o dictamen, entonces sí conviene solicitar apoyo académico.";
        }
        return "En este escenario primero conviene seguir la prioridad académica, validar la regla aplicada y preparar tu siguiente movimiento con el asistente.";
    }

    public String getResumenPrevencionEstudianteV2() {
        if (!isMostrarPanelPrevencionEstudianteV2()) {
            return getTextoPrevencionTicketsV2();
        }
        StringBuilder texto = new StringBuilder();
        texto.append(getResumenEstadoPreventivoEstudiante());
        if (obtenerAccionSugeridaV2() != null && !obtenerAccionSugeridaV2().trim().isEmpty()) {
            texto.append(" Acción sugerida: ").append(obtenerAccionSugeridaV2()).append(".");
        }
        return texto.toString().trim();
    }

    private String getResumenEstadoPreventivoEstudiante() {
        StringBuilder texto = new StringBuilder();
        if (getConteoUdNoAcreditadasPanel() > 0) {
            texto.append("Tienes ").append(getConteoUdNoAcreditadasPanel()).append(" UD no acreditadas que hoy pesan más que cualquier ajuste menor de trayectoria.");
        } else if (getConteoUdPendientesPanel() > 0) {
            texto.append("Tu trayectoria mantiene ").append(getConteoUdPendientesPanel()).append(" UD pendientes que debes atender por prioridad.");
        } else if (isEstudianteRegularContexto()) {
            texto.append("Tu trayectoria se mantiene regular y el foco está en conservar el avance sin introducir riesgos innecesarios.");
        } else {
            texto.append("Tu trayectoria no muestra un bloqueo crítico inmediato.");
        }
        if (getConteoSeriacionPanel() > 0) {
            texto.append(" Además, hay ").append(describirRestricciones(getConteoSeriacionPanel()))
                    .append(" de seriación activas.");
        }
        return texto.toString();
    }

    public boolean isEstudianteRegularContexto() {
        return contexto != null
                && contexto.getSituacionAcademicaPeriodo() != null
                && contexto.getSituacionAcademicaPeriodo().trim().equalsIgnoreCase("REGULAR")
                && getConteoUdNoAcreditadasPanel() == 0
                && getConteoNoAcreditadasDiagnostico() == 0;
    }

    private int getConteoUdOmisionesPanel() {
        int total = 0;
        for (FilaAsistidaDTO fila : getFilasUdPrioritarias()) {
            if (fila != null && fila.getEstatusHistorico() != null) {
                String estatus = fila.getEstatusHistorico().toUpperCase();
                if (estatus.contains("NO INSCRITA") || estatus.contains("NO CURSADA")) {
                    total++;
                }
            }
        }
        return total;
    }

    private int getConteoUdNoAcreditadasPanel() {
        if (resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getAdeudosVigentes() != null) {
            return Math.max(0, resultadoEvaluacionV2.getAdeudosVigentes().intValue());
        }
        int total = 0;
        for (FilaAsistidaDTO fila : getFilasUdPrioritarias()) {
            if (fila != null && fila.getEstatusHistorico() != null
                    && fila.getEstatusHistorico().toUpperCase().contains("NO ACREDIT")) {
                total++;
            }
        }
        return Math.max(total, getConteoNoAcreditadasDiagnostico());
    }

    private int getConteoNoAcreditadasDiagnostico() {
        if (contexto == null || contexto.getDiagnosticoActual() == null) {
            return 0;
        }
        return valor(contexto.getDiagnosticoActual().getMateriasReprobadasActivas());
    }

    private int obtenerConteoPendientesDerivado() {
        int noAcreditadas = getConteoUdNoAcreditadasPanel();
        int omisiones = getConteoUdOmisionesPanel();
        return noAcreditadas + omisiones;
    }

    private void agregarMensajeUnico(List<String> mensajes, String mensaje) {
        if (mensaje == null || mensaje.trim().isEmpty()) {
            return;
        }
        String normalizado = mensaje.trim();
        if (!mensajes.contains(normalizado)) {
            mensajes.add(normalizado);
        }
    }

    private String obtenerMensajeEstudianteV2() {
        return null;
    }

    private boolean esAlertaConfusaParaEstudiante(String alerta) {
        if (alerta == null) {
            return false;
        }
        String texto = alerta.trim().toUpperCase();
        return texto.contains("EXPEDIENTE MINIMO")
                || texto.contains("NO EXISTE DICTAMEN PERSISTIDO")
                || texto.contains("NO EXISTE RESUMEN DE DIAGNOSTICO PERSISTIDO")
                || texto.contains("NO EXISTEN PATRONES DE CONOCIMIENTO");
    }

    private boolean mensajePareceDeRezagoSevero(String mensaje) {
        if (mensaje == null) {
            return false;
        }
        String texto = mensaje.trim().toUpperCase();
        return texto.contains("REZAGO SEVERO")
                || texto.contains("REGULARIZACIÓN INTENSIVA")
                || texto.contains("RIESGO ALTO")
                || texto.contains("ACUMULACIÓN SEVERA")
                || texto.contains("NO CONVIENE PLANEAR AVANCE ADICIONAL");
    }

    private String limpiarMensajeEstudiante(String mensaje) {
        if (mensaje == null) {
            return null;
        }
        String limpio = mensaje.trim();
        limpio = limpio.replace("El expediente minimo del caso esta incompleto.", "").trim();
        limpio = limpio.replace("El expediente mínimo del caso está incompleto.", "").trim();
        limpio = limpio.replace("Aun no hay elementos suficientes para resolver tu caso.", "").trim();
        limpio = limpio.replace("Aún no hay elementos suficientes para resolver tu caso.", "").trim();
        limpio = limpio.replaceAll("\\s{2,}", " ").trim();
        return limpio;
    }

    private String escapeHtml(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private String obtenerAccionSugeridaV2() {
        return null;
    }

    private String obtenerNivelRiesgo() {
        return valorTexto(contexto != null && contexto.getRiesgos() != null ? contexto.getRiesgos().getNivelRiesgo() : null, "Sin clasificar");
    }

    public String getNivelRiesgoVisible() {
        return obtenerNivelRiesgo();
    }

    /** Compatibilidad con las expresiones EL ya incluidas en las vistas. */
    public String getObtenerNivelRiesgoVisible() {
        return getNivelRiesgoVisible();
    }

    private String valorTexto(String valor, String fallback) {
        return valor != null && !valor.trim().isEmpty() ? valor : fallback;
    }

    public boolean isValidacionNoDisponible() {
        return !isPermiteValidacionFinal();
    }

    public int getTotalSeleccionadas() {
        int total = 0;
        for (FilaAsistidaDTO fila : getFilasValidacion()) {
            if (Boolean.TRUE.equals(fila.getSeleccionada())) {
                total++;
            }
        }
        return total;
    }

    public int getTotalObligatoriasSeleccionadas() {
        Set<String> claves = new HashSet<String>();
        for (FilaAsistidaDTO fila : getFilasValidacion()) {
            if (esTipoObligatorio(fila) && Boolean.TRUE.equals(fila.getSeleccionada())) {
                claves.add(claveUnicaFila(fila));
            }
        }
        return claves.size();
    }

    public int getCargaSeleccionada() {
        int total = 0;
        Set<String> claves = new HashSet<String>();
        for (FilaAsistidaDTO fila : getFilasValidacion()) {
            if (Boolean.TRUE.equals(fila.getSeleccionada()) && fila.getCreditos() != null
                    && claves.add(claveUnicaFila(fila))) {
                total += fila.getCreditos().intValue();
            }
        }
        return total;
    }

    private String claveUnicaFila(FilaAsistidaDTO fila) {
        String clave = fila != null ? StringUtils.trimToNull(fila.getClave()) : null;
        return clave != null ? clave.toUpperCase(Locale.ROOT)
                : "ID:" + (fila != null ? fila.getUdId() : "SIN_ID");
    }

    public int getCreditosFaltantesResumen() {
        CreditosResumenMallaDTO resumen = obtenerCreditosResumenMalla();
        return Math.max(0, resumen.getRequeridos() - resumen.getAprobados());
    }

    public int getUnidadesObligatoriasFaltantesResumen() {
        return obtenerCreditosResumenMalla().getObligatoriasPendientes();
    }

    public int getUnidadesOptativasFaltantesResumen() {
        CreditosResumenMallaDTO resumen = obtenerCreditosResumenMalla();
        // La obligación global de ocho optativas prevalece sobre la
        // clasificación local por semestre. Una optativa marcada como
        // opcional en su semestre todavía puede ser necesaria para completar
        // el mínimo global del programa educativo.
        int optativasPendientesTotales = resumen.getOptativasPendientes()
                + resumen.getOptativasOpcionalesPendientes();
        return Math.min(optativasPendientesTotales,
                Math.max(0, MINIMO_OPTATIVAS_REQUERIDAS_PROGRAMA - resumen.getOptativasAcreditadas()));
    }

    public int getUnidadesOptativasOpcionalesResumen() {
        CreditosResumenMallaDTO resumen = obtenerCreditosResumenMalla();
        int optativasPendientesTotales = resumen.getOptativasPendientes()
                + resumen.getOptativasOpcionalesPendientes();
        return Math.max(0, optativasPendientesTotales - getUnidadesOptativasFaltantesResumen());
    }

    public int getUnidadesElectivasFaltantesResumen() {
        return obtenerCreditosResumenMalla().getElectivasPendientes();
    }

    /**
     * Estos indicadores son de presentacion: conservan el universo curricular
     * de la malla y no sustituyen decisiones del resultado V2.
     */
    public int getUnidadesAcreditadasResumen() {
        if (resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getUnidadesAcreditadas() != null) {
            return resultadoEvaluacionV2.getUnidadesAcreditadas().intValue();
        }
        return 0;
    }

    public int getTotalUnidadesPlanResumen() {
        if (resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getTotalUnidadesPlan() != null
                && resultadoEvaluacionV2.getTotalUnidadesPlan().intValue() > 0) {
            return resultadoEvaluacionV2.getTotalUnidadesPlan().intValue();
        }
        return resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getTotalUnidadesPlan() == null
                ? 0 : resultadoEvaluacionV2.getTotalUnidadesPlan().intValue();
    }

    public int getCreditosAcreditadosResumenV2() {
        if (resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getCreditosAcreditados() != null) {
            return resultadoEvaluacionV2.getCreditosAcreditados().intValue();
        }
        return 0;
    }

    public int getCreditosTotalesResumenV2() {
        if (resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getCreditosTotalesPlan() != null
                && resultadoEvaluacionV2.getCreditosTotalesPlan().intValue() > 0) {
            return resultadoEvaluacionV2.getCreditosTotalesPlan().intValue();
        }
        return 0;
    }

    /** Porcentaje del anillo y del Simulador: créditos V2 contra el total institucional del plan. */
    public double getPorcentajeCreditosResumenV2() {
        int total = getCreditosTotalesResumenV2();
        return total <= 0 ? 0D : (getCreditosAcreditadosResumenV2() * 100D) / total;
    }

    public int getUnidadesObligatoriasAcreditadasResumen() {
        return resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getObligatoriasAcreditadas() == null
                ? 0 : resultadoEvaluacionV2.getObligatoriasAcreditadas().intValue();
    }

    public int getTotalUnidadesObligatoriasPlanResumen() {
        return resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getObligatoriasRequeridas() == null
                ? 0 : resultadoEvaluacionV2.getObligatoriasRequeridas().intValue();
    }

    public int getUnidadesOptativasRequeridasAcreditadasResumen() {
        return resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getOptativasRequeridasAcreditadas() == null
                ? 0 : Math.min(MINIMO_OPTATIVAS_REQUERIDAS_PROGRAMA,
                        resultadoEvaluacionV2.getOptativasRequeridasAcreditadas().intValue());
    }

    public int getTotalUnidadesOptativasRequeridasPlanResumen() {
        return MINIMO_OPTATIVAS_REQUERIDAS_PROGRAMA;
    }

    public int getUnidadesOptativasAdicionalesAcreditadasResumen() {
        return resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getOptativasAdicionalesAcreditadas() == null
                ? 0 : resultadoEvaluacionV2.getOptativasAdicionalesAcreditadas().intValue();
    }

    public int getTotalUnidadesOptativasAdicionalesPlanResumen() {
        return 0;
    }

    public int getUnidadesActualesRegistradasResumen() {
        return contexto != null && contexto.getDiagnosticoActual() != null
                ? valor(contexto.getDiagnosticoActual().getMateriasEnCurso()) : 0;
    }

    public String getDetalleUnidadesActualesResumen() {
        return detalleActualConRespaldo(filtrarFilasActualesResumen(), null, 0,
                getUnidadesActualesRegistradasResumen());
    }

    public String getDetalleUnidadesObligatoriasActualesResumen() {
        return detalleActualConRespaldo(filtrarFilasActualesPorTipo("oblig", false), "oblig", 0,
                getUnidadesObligatoriasActualesResumen());
    }

    public String getDetalleUnidadesOptativasRequeridasActualesResumen() {
        List<FilaAsistidaDTO> filas = new ArrayList<FilaAsistidaDTO>();
        for (FilaAsistidaDTO fila : filtrarFilasActualesPorTipo("optativa", true)) {
            if (!esOptativaAdicionalActual(fila)) {
                filas.add(fila);
            }
        }
        return detalleActualConRespaldo(filas, "optativa", 0,
                getUnidadesOptativasRequeridasActualesResumen());
    }

    public String getDetalleUnidadesOptativasAdicionalesActualesResumen() {
        List<FilaAsistidaDTO> filas = new ArrayList<FilaAsistidaDTO>();
        for (FilaAsistidaDTO fila : filtrarFilasActualesPorTipo("optativa", true)) {
            if (esOptativaAdicionalActual(fila)) {
                filas.add(fila);
            }
        }
        return detalleActualConRespaldo(filas, "optativa",
                getUnidadesOptativasRequeridasActualesResumen(),
                getUnidadesOptativasAdicionalesActualesResumen());
    }

    public String getDetalleUnidadesConBajaParcialResumen() {
        return detalleFilasResumen(getFilasConBajaParcialPrioritarias());
    }

    public String getDetalleUnidadesAcreditadasResumen() {
        return obtenerCreditosResumenMalla().getDetalleAcreditadas();
    }

    public String getDetalleUnidadesObligatoriasAcreditadasResumen() {
        return obtenerCreditosResumenMalla().getDetalleObligatoriasAcreditadas();
    }

    public String getDetalleUnidadesOptativasRequeridasAcreditadasResumen() {
        return obtenerCreditosResumenMalla().getDetalleOptativasAcreditadas(0,
                MINIMO_OPTATIVAS_REQUERIDAS_PROGRAMA);
    }

    public String getDetalleUnidadesOptativasAdicionalesAcreditadasResumen() {
        return obtenerCreditosResumenMalla().getDetalleOptativasAcreditadas(
                MINIMO_OPTATIVAS_REQUERIDAS_PROGRAMA, Integer.MAX_VALUE);
    }

    public String getDetalleUnidadesPendientesRegularizarResumen() {
        String detalle = detalleFilasResumen(getFilasIrregularesDetalle());
        return getConteoUdPendientesPanel() > 0 && "Sin UD relacionadas.".equals(detalle)
                ? obtenerDetalleReprobadasActivasContexto() : detalle;
    }

    private String detalleActualConRespaldo(List<FilaAsistidaDTO> filas, String tipo,
            int inicio, int cantidadEsperada) {
        String detalle = detalleFilasResumen(filas);
        if (cantidadEsperada <= 0 || !"Sin UD relacionadas.".equals(detalle)) {
            return detalle;
        }
        return detalleInscripcionesActuales(tipo, inicio, cantidadEsperada);
    }

    private String detalleInscripcionesActuales(String tipo, int inicio, int cantidadEsperada) {
        List<InscripcionPreviaMateriasDTO> candidatas = new ArrayList<InscripcionPreviaMateriasDTO>();
        for (InscripcionPreviaMateriasDTO materia : obtenerInscripcionesActualesResumen()) {
            if (materia == null || (tipo != null
                    && !normalizaTexto(materia.getTipoPrograma()).contains(tipo))) {
                continue;
            }
            candidatas.add(materia);
        }
        Collections.sort(candidatas, Comparator.comparing(InscripcionPreviaMateriasDTO::getClavePrograma,
                Comparator.nullsLast(String::compareTo)));
        int desde = Math.min(Math.max(0, inicio), candidatas.size());
        int hasta = Math.min(candidatas.size(), desde + Math.max(0, cantidadEsperada));
        if (desde >= hasta) {
            return "UD relacionadas no disponibles en la fuente de inscripción.";
        }
        StringBuilder detalle = new StringBuilder();
        for (InscripcionPreviaMateriasDTO materia : candidatas.subList(desde, hasta)) {
            if (detalle.length() > 0) {
                detalle.append('\n');
            }
            detalle.append(StringUtils.defaultIfBlank(materia.getClavePrograma(), "Sin clave"))
                    .append(" - ")
                    .append(StringUtils.defaultIfBlank(materia.getAsignatura(),
                            StringUtils.defaultIfBlank(materia.getPrograma(), "Sin nombre")));
        }
        return detalle.toString();
    }

    private List<InscripcionPreviaMateriasDTO> obtenerInscripcionesActualesResumen() {
        if (inscripcionesActualesResumen == null) {
            if (inscripcionPreviaMateriasService != null && idPersonaObjetivo != null) {
                List<InscripcionPreviaMateriasDTO> inscritas = inscripcionPreviaMateriasService
                        .obtenerInscripcionPrevia(idPersonaObjetivo);
                inscripcionesActualesResumen = inscritas != null ? inscritas
                        : Collections.<InscripcionPreviaMateriasDTO>emptyList();
            } else {
                inscripcionesActualesResumen = Collections.emptyList();
            }
        }
        return inscripcionesActualesResumen;
    }

    private List<FilaAsistidaDTO> filtrarFilasActualesResumen() {
        return obtenerFilasPlanas().stream()
                .filter(this::esFilaActual)
                .collect(Collectors.toList());
    }

    private List<FilaAsistidaDTO> filtrarFilasActualesPorTipo(String tipo, boolean incluirOpcionales) {
        return obtenerFilasPlanas().stream()
                .filter(this::esFilaActual)
                .filter(fila -> normalizaTexto(fila.getTipo()).contains(tipo))
                .filter(fila -> incluirOpcionales || !esUnidadOpcionalLibre(fila))
                .collect(Collectors.toList());
    }

    private String detalleFilasResumen(List<FilaAsistidaDTO> filas) {
        if (filas == null || filas.isEmpty()) {
            return "Sin UD relacionadas.";
        }
        Map<String, FilaAsistidaDTO> unicas = new LinkedHashMap<String, FilaAsistidaDTO>();
        for (FilaAsistidaDTO fila : filas) {
            if (fila != null && !unicas.containsKey(claveUnicaFila(fila))) {
                unicas.put(claveUnicaFila(fila), fila);
            }
        }
        List<FilaAsistidaDTO> ordenadas = new ArrayList<FilaAsistidaDTO>(unicas.values());
        Collections.sort(ordenadas, Comparator.comparing(FilaAsistidaDTO::getClave,
                Comparator.nullsLast(String::compareTo)));
        StringBuilder detalle = new StringBuilder();
        for (FilaAsistidaDTO fila : ordenadas) {
            if (detalle.length() > 0) {
                detalle.append('\n');
            }
            detalle.append(valorTexto(fila.getClave(), "Sin clave"))
                    .append(" - ")
                    .append(valorTexto(fila.getAsignatura(), "Sin nombre"));
        }
        return detalle.toString();
    }

    /**
     * Etiqueta visual del resumen vigente. El bloque se obtiene de las UD que
     * están registradas o en curso, por lo que no depende de una fecha fija.
     */
    public String getEtiquetaResumenActual() {
        String periodoRaw = resolverPeriodoResumenActual();
        String periodo = StringUtils.isBlank(periodoRaw)
                ? "No determinado" : formatearPeriodoAcademico(periodoRaw, 0);
        Integer bloque = resolverBloqueResumenActual();
        return bloque != null ? "Periodo " + periodo + " · Bloque B" + bloque
                : "Periodo " + periodo;
    }

    private String resolverPeriodoResumenActual() {
        String periodoActivo = contexto != null ? contexto.getPeriodoActivo() : null;
        if (esPeriodoAcademicoValido(periodoActivo)) {
            return periodoActivo;
        }
        if (contexto != null && contexto.getTrayectoriaPermanencia() != null) {
            String periodoCorte = contexto.getTrayectoriaPermanencia().getPeriodoCorte();
            if (esPeriodoAcademicoValido(periodoCorte)) {
                return periodoCorte;
            }
            Integer transcurridos = contexto.getTrayectoriaPermanencia().getPeriodosAcademicosTranscurridos();
            if (Boolean.TRUE.equals(contexto.getTrayectoriaPermanencia().getSemestreEnCurso())
                    && transcurridos != null && transcurridos.intValue() > 0) {
                return getEtiquetaPeriodoTrayectoria(transcurridos);
            }
        }
        return null;
    }

    private static boolean esPeriodoAcademicoValido(String periodo) {
        return !StringUtils.isBlank(periodo) && periodo.matches("\\d{4}-[12]");
    }

    /** Redacción visible para contadores; evita formas genéricas que mezclan singular y plural. */
	static String describirUnidades(int cantidad) {
        return cantidad + (cantidad == 1 ? " unidad didáctica" : " unidades didácticas");
    }

    static String describirUnidadesPendientes(int cantidad) {
        return cantidad == 1 ? "1 unidad didáctica pendiente"
                : cantidad + " unidades didácticas pendientes";
    }

    private static String describirCasos(int cantidad) {
        return cantidad == 1 ? "1 caso" : cantidad + " casos";
    }

    private static String describirRestricciones(int cantidad) {
        return cantidad == 1 ? "1 restricción" : cantidad + " restricciones";
    }

    private static String referenciaUnidades(int cantidad) {
        return cantidad == 1 ? "esta unidad didáctica" : "estas unidades didácticas";
    }

    private static String formaOferta(int cantidad) {
        return cantidad == 1 ? "se oferte" : "se oferten";
    }

    private Integer resolverBloqueResumenActual() {
        Integer bloqueActual = null;
        for (FilaAsistidaDTO fila : obtenerFilasPlanas()) {
            if (!esFilaActual(fila) || fila.getBloque() == null) {
                continue;
            }
            if (bloqueActual == null || fila.getBloque().intValue() > bloqueActual.intValue()) {
                bloqueActual = fila.getBloque();
            }
        }
        if (bloqueActual == null && inscripcionPreviaMateriasService != null && idPersonaObjetivo != null) {
            List<InscripcionPreviaMateriasDTO> inscritas = inscripcionPreviaMateriasService
                    .obtenerInscripcionPrevia(idPersonaObjetivo);
            if (!ObjectUtils.isNullOrEmpty(inscritas)) {
                for (InscripcionPreviaMateriasDTO materia : inscritas) {
                    int bloque = parseNumero(materia.getBloque(), 0);
                    if (bloque > 0 && (bloqueActual == null || bloque > bloqueActual.intValue())) {
                        bloqueActual = Integer.valueOf(bloque);
                    }
                }
            }
        }
        return bloqueActual;
    }

    public int getUnidadesObligatoriasActualesResumen() {
        if (contexto != null && contexto.getDiagnosticoActual() != null
                && contexto.getDiagnosticoActual().getMateriasEnCursoObligatorias() != null) {
            return valor(contexto.getDiagnosticoActual().getMateriasEnCursoObligatorias());
        }
        return contarUnidadesActualesPorTipo("oblig");
    }

    public int getUnidadesOptativasRequeridasActualesResumen() {
        if (contexto != null && contexto.getDiagnosticoActual() != null
                && contexto.getDiagnosticoActual().getMateriasEnCursoOptativasRequeridas() != null) {
            return valor(contexto.getDiagnosticoActual().getMateriasEnCursoOptativasRequeridas());
        }
        return calcularOptativasRequeridasActuales(contarOptativasActuales(),
                contarOptativasAdicionalesActuales());
    }

    public int getUnidadesOptativasAdicionalesActualesResumen() {
        if (contexto != null && contexto.getDiagnosticoActual() != null
                && contexto.getDiagnosticoActual().getMateriasEnCursoOptativasAdicionales() != null) {
            return valor(contexto.getDiagnosticoActual().getMateriasEnCursoOptativasAdicionales());
        }
        return contarOptativasAdicionalesActuales();
    }

    static int calcularOptativasRequeridasActuales(int optativasActuales, int optativasAdicionales) {
        return Math.min(Math.max(0, optativasActuales),
                Math.max(0, optativasActuales - optativasAdicionales));
    }

    private int contarOptativasActuales() {
        return (int) obtenerFilasPlanas().stream()
                .filter(this::esFilaActual)
                .filter(fila -> normalizaTexto(fila.getTipo()).contains("optativa"))
                .map(this::claveUnicaFila)
                .distinct()
                .count();
    }

    private int contarOptativasAdicionalesActuales() {
        return (int) obtenerFilasPlanas().stream()
                .filter(this::esFilaActual)
                .filter(fila -> normalizaTexto(fila.getTipo()).contains("optativa"))
                .filter(this::esOptativaAdicionalActual)
                .map(this::claveUnicaFila)
                .distinct()
                .count();
    }

    public int getUnidadesConBajaParcialResumen() {
        return (int) getFilasConBajaParcialPrioritarias().stream()
                .map(this::claveUnicaFila)
                .distinct()
                .count();
    }

    public int getPorcentajeTiempoNominalTranscurrido() {
        return calcularPorcentajeTiempoTranscurrido(contexto != null ? contexto.getTrayectoriaPermanencia() : null,
                true);
    }

    public int getPorcentajePlazoMaximoTranscurrido() {
        return calcularPorcentajeTiempoTranscurrido(contexto != null ? contexto.getTrayectoriaPermanencia() : null,
                false);
    }

    private int calcularPorcentajeTiempoTranscurrido(
            mx.gob.sedesol.basegestor.commons.dto.gestionescolar.TrayectoriaPermanenciaDTO trayectoria,
            boolean duracionNominal) {
        if (trayectoria == null || trayectoria.getFechaPrimeraInscripcion() == null
                || trayectoria.getFechaCorte() == null) {
            return 0;
        }
        Integer anios = duracionNominal ? trayectoria.getDuracionNominalAnios() : trayectoria.getPlazoMaximoAnios();
        if (anios == null || anios.intValue() <= 0) {
            return 0;
        }
        Calendar limite = Calendar.getInstance();
        limite.setTime(trayectoria.getFechaPrimeraInscripcion());
        limite.add(Calendar.YEAR, anios.intValue());
        long total = limite.getTimeInMillis() - trayectoria.getFechaPrimeraInscripcion().getTime();
        long transcurrido = trayectoria.getFechaCorte().getTime() - trayectoria.getFechaPrimeraInscripcion().getTime();
        if (total <= 0 || transcurrido <= 0) {
            return 0;
        }
        return Math.min(100, Math.max(0, (int) Math.round((transcurrido * 100.0d) / total)));
    }

    public int getSemestresAdicionalesMaximo() {
        if (contexto == null || contexto.getTrayectoriaPermanencia() == null) {
            return 0;
        }
        Integer maximo = contexto.getTrayectoriaPermanencia().getPlazoMaximoSemestres();
        Integer nominal = contexto.getTrayectoriaPermanencia().getDuracionNominalSemestres();
        if (maximo == null || nominal == null) {
            return 0;
        }
        return Math.max(0, maximo.intValue() - nominal.intValue());
    }

    public List<Integer> getHitosTrayectoria() {
        List<Integer> hitos = new ArrayList<Integer>();
        if (contexto == null || contexto.getTrayectoriaPermanencia() == null
                || contexto.getTrayectoriaPermanencia().getDuracionNominalSemestres() == null) {
            return hitos;
        }
        for (int semestre = 1; semestre <= contexto.getTrayectoriaPermanencia().getDuracionNominalSemestres(); semestre++) {
            hitos.add(Integer.valueOf(semestre));
        }
        return hitos;
    }

    /**
     * Los hitos de permanencia son periodos calendario, no semestres de la
     * malla. El prefijo evita que el ordinal P5 se interprete como S5.
     */
    public String getEtiquetaHitoTrayectoria(Integer periodoOrdinal) {
        return periodoOrdinal == null ? "" : "P" + periodoOrdinal;
    }

    public String getEstadoHitoTrayectoria(Integer semestre) {
        if (semestre == null || contexto == null || contexto.getTrayectoriaPermanencia() == null) {
            return "pendiente";
        }
        String periodo = getEtiquetaPeriodoTrayectoria(semestre);
        PeriodoTrayectoriaV2DTO evidenciaPeriodo = obtenerEvidenciaPeriodoTrayectoria(periodo);
        // Una baja temporal aplicada se conserva como hecho de trayectoria,
        // aunque exista una calificación capturada en alguna UD del periodo.
        if (evidenciaPeriodo != null && Boolean.TRUE.equals(evidenciaPeriodo.getBajaTemporalCompleta())) {
            return "baja-temporal";
        }
        if (esPeriodoTranscurridoSinInscripcion(semestre, periodo, evidenciaPeriodo)) {
            return "no-cursado";
        }
        Integer transcurridos = contexto.getTrayectoriaPermanencia().getPeriodosAcademicosTranscurridos();
        if ((StringUtils.equals(periodo, resolverPeriodoResumenActual())
                && evidenciaPeriodo != null && (Boolean.TRUE.equals(evidenciaPeriodo.getParticipacionGrupo())
                        || Boolean.TRUE.equals(evidenciaPeriodo.getInscripcionFormal())))
                || (Boolean.TRUE.equals(contexto.getTrayectoriaPermanencia().getSemestreEnCurso())
                && transcurridos != null && semestre.intValue() == transcurridos.intValue()
                && evidenciaPeriodo != null && (Boolean.TRUE.equals(evidenciaPeriodo.getParticipacionGrupo())
                        || Boolean.TRUE.equals(evidenciaPeriodo.getInscripcionFormal())))) {
            return "actual";
        }
        Integer concluidos = contexto.getTrayectoriaPermanencia().getSemestresConcluidos();
        if (evidenciaPeriodo != null && Boolean.TRUE.equals(evidenciaPeriodo.getActaCerrada())
                && (concluidos == null || semestre.intValue() <= concluidos.intValue())) {
            return "concluido";
        }
        if (evidenciaPeriodo != null && (Boolean.TRUE.equals(evidenciaPeriodo.getParticipacionGrupo())
                        || Boolean.TRUE.equals(evidenciaPeriodo.getInscripcionFormal()))) {
            return "pendiente-acta";
        }
        return "pendiente";
    }

    private PeriodoTrayectoriaV2DTO obtenerEvidenciaPeriodoTrayectoria(String periodo) {
        if (StringUtils.isBlank(periodo) || contexto == null || contexto.getPeriodosTrayectoriaV2() == null) {
            return null;
        }
        for (PeriodoTrayectoriaV2DTO candidato : contexto.getPeriodosTrayectoriaV2()) {
            if (candidato != null && periodo.equals(candidato.getPeriodo())) {
                return candidato;
            }
        }
        return null;
    }

    private boolean esPeriodoTranscurridoSinInscripcion(Integer semestre, String periodo,
            PeriodoTrayectoriaV2DTO evidenciaPeriodo) {
        if (semestre == null || contexto == null || contexto.getTrayectoriaPermanencia() == null) {
            return false;
        }
        Integer transcurridos = contexto.getTrayectoriaPermanencia().getPeriodosAcademicosTranscurridos();
        if (transcurridos != null) {
            if (semestre.intValue() > transcurridos.intValue()) {
                return false;
            }
            return !tieneEvidenciaDeCursamiento(evidenciaPeriodo);
        }
        return esHuecoIntermedioSinCursamiento(periodo, evidenciaPeriodo);
    }

    /**
     * Sin contador consolidado, sólo marca un hueco cuando hay evidencia posterior:
     * evita convertir periodos futuros en inactividad del estudiante.
     */
    private boolean esHuecoIntermedioSinCursamiento(String periodo, PeriodoTrayectoriaV2DTO evidenciaPeriodo) {
        if (!esPeriodoAcademicoValido(periodo) || tieneEvidenciaDeCursamiento(evidenciaPeriodo)
                || contexto == null || contexto.getPeriodosTrayectoriaV2() == null) {
            return false;
        }
        String primero = null;
        String ultimo = null;
        for (PeriodoTrayectoriaV2DTO candidato : contexto.getPeriodosTrayectoriaV2()) {
            if (candidato == null || !esPeriodoAcademicoValido(candidato.getPeriodo())
                    || !tieneEvidenciaDeCursamiento(candidato)) {
                continue;
            }
            if (primero == null || candidato.getPeriodo().compareTo(primero) < 0) {
                primero = candidato.getPeriodo();
            }
            if (ultimo == null || candidato.getPeriodo().compareTo(ultimo) > 0) {
                ultimo = candidato.getPeriodo();
            }
        }
        return primero != null && ultimo != null && periodo.compareTo(primero) > 0
                && periodo.compareTo(ultimo) < 0;
    }

    private static boolean tieneEvidenciaDeCursamiento(PeriodoTrayectoriaV2DTO periodo) {
        return periodo != null && (Boolean.TRUE.equals(periodo.getParticipacionGrupo())
                || Boolean.TRUE.equals(periodo.getInscripcionFormal())
                || Boolean.TRUE.equals(periodo.getCalificacionFinal())
                || Boolean.TRUE.equals(periodo.getNpBajaParcial())
                || Boolean.TRUE.equals(periodo.getBajaTemporalCompleta()));
    }

    public String getEtiquetaPeriodoTrayectoria(Integer semestre) {
        if (semestre == null || contexto == null || contexto.getTrayectoriaPermanencia() == null) {
            return "";
        }
        String primerPeriodo = resolverPrimerPeriodoTrayectoria();
        if (StringUtils.isBlank(primerPeriodo) || !primerPeriodo.matches("\\d{4}-[12]")) {
            return "";
        }
        String[] partes = primerPeriodo.split("-");
        int anio = Integer.parseInt(partes[0]);
        int termino = Integer.parseInt(partes[1]);
        int desplazamiento = semestre.intValue() - 1;
        while (desplazamiento-- > 0) {
            if (termino == 1) {
                termino = 2;
            } else {
                termino = 1;
                anio++;
            }
        }
        return anio + "-" + termino;
    }

    /** Usa hechos de participación para rotular la línea si falta el calendario de corte. */
    private String resolverPrimerPeriodoTrayectoria() {
        String primerPeriodo = contexto.getTrayectoriaPermanencia().getPeriodoPrimeraInscripcion();
        if (esPeriodoAcademicoValido(primerPeriodo)) return primerPeriodo;
        if (contexto.getPeriodosTrayectoriaV2() == null) return null;
        String resultado = null;
        for (PeriodoTrayectoriaV2DTO periodo : contexto.getPeriodosTrayectoriaV2()) {
            if (periodo == null || !esPeriodoAcademicoValido(periodo.getPeriodo())) continue;
            if (resultado == null || periodo.getPeriodo().compareTo(resultado) < 0) {
                resultado = periodo.getPeriodo();
            }
        }
        return resultado;
    }

    private int contarUnidadesActualesPorTipo(String tipo) {
        return (int) obtenerFilasPlanas().stream()
                .filter(this::esFilaActual)
                .filter(fila -> normalizaTexto(fila.getTipo()).contains(tipo))
                .filter(fila -> !esUnidadOpcionalLibre(fila))
                .map(this::claveUnicaFila)
                .distinct()
                .count();
    }

    private boolean esFilaActual(FilaAsistidaDTO fila) {
        if (fila == null || StringUtils.isBlank(fila.getEstatusPeriodo())) {
            return false;
        }
        return esEstatusPeriodoActual(fila.getEstatusPeriodo());
    }

    static boolean esEstatusPeriodoActual(String estatusPeriodo) {
        String estatus = Normalizer.normalize(StringUtils.defaultString(estatusPeriodo), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        // No basta una coincidencia parcial: "NO_INSCRITA" contiene
        // "inscrita", pero no representa una carga vigente ni recursamiento.
        if (estatus.contains("no inscrita") || estatus.contains("no_inscrita")
                || estatus.contains("no cursada") || estatus.contains("no_cursada")
                || estatus.contains("baja")) {
            return false;
        }
        return estatus.contains("en curso") || estatus.contains("cursando")
                || estatus.contains("inscrita") || estatus.contains("registrada");
    }

    public List<FilaAsistidaDTO> getFilasReprobadasPrioritarias() {
        // La regularización debe usar el contexto curricular completo, no sólo
        // las filas que la vista agrupó por semestre. Así una reprobada sin
        // oferta o sin ubicación visual completa sigue siendo visible.
        // Orden RN 6.3 b / 4.2: más reprobaciones, semestre del mapa y clave.
        return filtrarFilasReprobadasPrioritarias(obtenerFilasContextoParaRegularizacion()).stream()
                .filter(fila -> !tieneOportunidadesAgotadasV2(fila))
                .sorted(Comparator.comparing((FilaAsistidaDTO fila) -> -reprobacionesV2(fila))
                        .thenComparing(FilaAsistidaDTO::getSemestre, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getClave, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
    }

    private int reprobacionesV2(FilaAsistidaDTO fila) {
        DecisionUnidadCurricularV2DTO decision = decisionV2(fila);
        return decision == null || decision.getReprobaciones() == null ? 0 : decision.getReprobaciones().intValue();
    }

    private List<FilaAsistidaDTO> getFilasReprobadasParaOportunidades() {
        return filtrarFilasReprobadasPrioritarias(obtenerFilasContextoParaRegularizacion());
    }

    private boolean tieneOportunidadesAgotadasV2(FilaAsistidaDTO fila) {
        if (fila == null || fila.getUdId() == null) return false;
        DecisionUnidadCurricularV2DTO decision = decisionesV2PorPrograma.get(fila.getUdId());
        return decision != null && decision.getMotivos().contains(CodigoMotivoCurricularV2.LIMITE_INTENTOS);
    }

    private List<FilaAsistidaDTO> obtenerFilasContextoParaRegularizacion() {
        if (contexto == null || contexto.getUnidades() == null || contexto.getUnidades().isEmpty()) {
            return obtenerFilasPlanas();
        }
        return contexto.getUnidades().stream()
                .filter(unidad -> unidad != null)
                .map(this::convertirAFila)
                .collect(Collectors.toList());
    }

    static List<FilaAsistidaDTO> filtrarFilasReprobadasPrioritarias(List<FilaAsistidaDTO> filas) {
        if (filas == null || filas.isEmpty()) return new ArrayList<FilaAsistidaDTO>();
        Map<String, FilaAsistidaDTO> porIdentidad = new LinkedHashMap<String, FilaAsistidaDTO>();
        filas.stream()
                .filter(TablaCurricularAsistidaBean::esFilaNoAcreditadaPrioritaria)
                .sorted(Comparator
                        .comparing(FilaAsistidaDTO::getSemestre, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getBloque, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getClave, Comparator.nullsLast(String::compareTo)))
                .forEach(fila -> porIdentidad.putIfAbsent(claveUnicaFilaPrioritaria(fila), fila));
        return new ArrayList<FilaAsistidaDTO>(porIdentidad.values());
    }

    private static boolean esFilaNoAcreditadaPrioritaria(FilaAsistidaDTO fila) {
        if (fila == null || fila.getEstatusHistorico() == null) return false;
        String estatus = fila.getEstatusHistorico().toUpperCase(Locale.ROOT);
        return estatus.contains("NO ACREDIT") || estatus.contains("NO_ACREDIT") || estatus.contains("REPROB");
    }

    private static String claveUnicaFilaPrioritaria(FilaAsistidaDTO fila) {
        if (fila == null) return "SIN_UD";
        if (fila.getUdId() != null) return "ID:" + fila.getUdId();
        if (!StringUtils.isBlank(fila.getClave())) return "CLAVE:" + fila.getClave().trim().toUpperCase(Locale.ROOT);
        return "FILA:" + System.identityHashCode(fila);
    }

    /** Reprobadas que continúan en curso: se regularizan al acreditar, no al reinscribirse. */
    public List<FilaAsistidaDTO> getFilasReprobadasRecursandoPrioritarias() {
        return getFilasReprobadasPrioritarias().stream()
                .filter(this::esFilaActual)
                .collect(Collectors.toList());
    }

    /**
     * Una UD sólo entra a esta tarjeta si hay evidencia de que se volvió a
     * cursar: acreditación posterior a una reprobación o inscripción vigente
     * sobre una UD con reprobación histórica. Las reprobadas pendientes por sí
     * solas no constituyen antecedentes de recursamiento.
     */
    public List<FilaAsistidaDTO> getFilasAntecedenteRecursamientoPrioritarias() {
        List<FilaAsistidaDTO> resultado = new ArrayList<FilaAsistidaDTO>();
        for (AntecedenteRecursamientoDTO antecedente : obtenerAntecedentesRecursamientoPrioritarios().values()) {
            resultado.add(antecedente.getFila());
        }
        Collections.sort(resultado, Comparator
                .comparing((FilaAsistidaDTO fila) -> !esRecursando(fila))
                .thenComparing(FilaAsistidaDTO::getClave, Comparator.nullsLast(String::compareTo)));
        return resultado;
    }

    private Map<String, AntecedenteRecursamientoDTO> obtenerAntecedentesRecursamientoPrioritarios() {
        if (antecedentesRecursamientoPrioritarios != null) {
            return antecedentesRecursamientoPrioritarios;
        }
        antecedentesRecursamientoPrioritarios = new LinkedHashMap<String, AntecedenteRecursamientoDTO>();
        Long planId = resolverIdPlanV2();
        if (idPersonaObjetivo == null || planId == null || inscripcionService == null) {
            return antecedentesRecursamientoPrioritarios;
        }

        Map<Long, MallaAlumnoProgramaDTO> historialPorPrograma = new HashMap<Long, MallaAlumnoProgramaDTO>();
        List<MallaAlumnoProgramaDTO> historial = inscripcionService
                .obtenerProgramasMallaAlumno(idPersonaObjetivo, planId);
        if (!ObjectUtils.isNullOrEmpty(historial)) {
            for (MallaAlumnoProgramaDTO registro : historial) {
                if (registro != null && registro.getIdPrograma() != null) {
                    historialPorPrograma.put(registro.getIdPrograma(), registro);
                }
            }
        }

        Set<Long> programasConInscripcionVigente = obtenerProgramasConInscripcionVigente();

        Map<String, List<EventoConstanciaDTO>> eventosPorClave = obtenerEventosHistorialPorClave();
        Map<Long, FilaAsistidaDTO> filasPorPrograma = new LinkedHashMap<Long, FilaAsistidaDTO>();
        for (FilaAsistidaDTO fila : obtenerFilasContextoParaRegularizacion()) {
            if (fila != null && fila.getUdId() != null) {
                filasPorPrograma.putIfAbsent(fila.getUdId(), fila);
            }
        }
        // El contexto de inscripción puede omitir una UD ya acreditada. La
        // Malla sí consulta todo el plan; completamos esas filas para no perder
        // antecedentes regularizados como CSNPD.
        if (fecServiceFacade != null && fecServiceFacade.getFichaDescProgramaService() != null) {
            List<FichaDescProgramaDTO> programasPlan = fecServiceFacade.getFichaDescProgramaService()
                    .buscarProgramasPorPlan(planId.intValue());
            if (!ObjectUtils.isNullOrEmpty(programasPlan)) {
                for (FichaDescProgramaDTO programa : programasPlan) {
                    if (programa == null || programa.getIdPrograma() == null
                            || filasPorPrograma.containsKey(programa.getIdPrograma().longValue())) {
                        continue;
                    }
                    FilaAsistidaDTO fila = new FilaAsistidaDTO();
                    fila.setUdId(programa.getIdPrograma().longValue());
                    fila.setClave(programa.getCvePrograma());
                    fila.setAsignatura(resolveNombrePrograma(programa));
                    fila.setTipo(programa.getTipo());
                    fila.setCreditos(programa.getCreditos());
                    filasPorPrograma.put(fila.getUdId(), fila);
                }
            }
        }

        for (FilaAsistidaDTO fila : filasPorPrograma.values()) {
            if (fila == null || fila.getUdId() == null) {
                continue;
            }
            MallaAlumnoProgramaDTO historialUd = historialPorPrograma.get(fila.getUdId());
            if (historialUd == null) {
                continue;
            }
            boolean regularizada = Boolean.TRUE.equals(historialUd.getRegularizada());
            boolean recursando = programasConInscripcionVigente.contains(fila.getUdId())
                    && esReprobacionHistorica(historialUd);
            if (!regularizada && !recursando) {
                continue;
            }
            String identidad = claveUnicaFilaPrioritaria(fila);
            antecedentesRecursamientoPrioritarios.putIfAbsent(identidad,
                    construirAntecedenteRecursamiento(fila, recursando ? "Recursando" : "Regularizada",
                            eventosPorClave.get(normalizaClaveCurricular(fila.getClave()))));
        }
        return antecedentesRecursamientoPrioritarios;
    }

    private Map<String, List<EventoConstanciaDTO>> obtenerEventosHistorialPorClave() {
        if (eventosHistorialPorClave != null) {
            return eventosHistorialPorClave;
        }
        eventosHistorialPorClave = new HashMap<String, List<EventoConstanciaDTO>>();
        if (grupoParticipanteService == null || idPersonaObjetivo == null) {
            return eventosHistorialPorClave;
        }
        List<EventoConstanciaDTO> eventos = grupoParticipanteService
                .getParticipanteByActaCerradaYconstancia2(idPersonaObjetivo);
        if (ObjectUtils.isNullOrEmpty(eventos)) {
            return eventosHistorialPorClave;
        }
        for (EventoConstanciaDTO evento : eventos) {
            String clave = evento != null ? normalizaClaveCurricular(evento.getClave()) : null;
            if (StringUtils.isBlank(clave)) {
                continue;
            }
            List<EventoConstanciaDTO> eventosUd = eventosHistorialPorClave.get(clave);
            if (eventosUd == null) {
                eventosUd = new ArrayList<EventoConstanciaDTO>();
                eventosHistorialPorClave.put(clave, eventosUd);
            }
            eventosUd.add(evento);
        }
        return eventosHistorialPorClave;
    }

    private AntecedenteRecursamientoDTO construirAntecedenteRecursamiento(FilaAsistidaDTO fila, String estado,
            List<EventoConstanciaDTO> eventos) {
        EventoConstanciaDTO ultimo = null;
        int recursamientos = 0;
        if (eventos != null) {
            for (EventoConstanciaDTO evento : eventos) {
                if (evento == null) {
                    continue;
                }
                if ("REC".equalsIgnoreCase(StringUtils.trimToEmpty(evento.getTipoEvaluacion()))) {
                    recursamientos++;
                }
                if (ultimo == null || esPosterior(evento, ultimo)) {
                    ultimo = evento;
                }
            }
        }
        return new AntecedenteRecursamientoDTO(fila, estado, ultimo,
                recursamientos > 0 ? Integer.valueOf(recursamientos) : null);
    }

    private static boolean esPosterior(EventoConstanciaDTO candidato, EventoConstanciaDTO referencia) {
        if (referencia == null) {
            return true;
        }
        if (candidato.getFecha() != null && referencia.getFecha() != null) {
            return candidato.getFecha().after(referencia.getFecha());
        }
        if (candidato.getFecha() != null) {
            return true;
        }
        if (referencia.getFecha() != null) {
            return false;
        }
        return StringUtils.defaultString(candidato.getPeriodo())
                .compareTo(StringUtils.defaultString(referencia.getPeriodo())) > 0;
    }

    private static String normalizaClaveCurricular(String clave) {
        return StringUtils.upperCase(StringUtils.trimToEmpty(clave));
    }

    private static boolean esReprobacionHistorica(MallaAlumnoProgramaDTO historialUd) {
        if (historialUd == null || historialUd.getCalificacionFinal() == null) {
            return false;
        }
        double minima = historialUd.getCalificacionMinAprobatoria() != null
                ? historialUd.getCalificacionMinAprobatoria().doubleValue() : 0d;
        return historialUd.getCalificacionFinal().doubleValue() < minima;
    }

    private boolean esRecursando(FilaAsistidaDTO fila) {
        AntecedenteRecursamientoDTO antecedente = obtenerAntecedentesRecursamientoPrioritarios()
                .get(claveUnicaFilaPrioritaria(fila));
        return antecedente != null && "Recursando".equals(antecedente.getEstado());
    }

    public String getReferenciaReprobadasPendientesPrioritarias() {
        return getFilasReprobadasRecursandoPrioritarias().isEmpty()
                ? "Pendientes de regularizar"
                : "Actualmente en recursamiento";
    }

    public String getReferenciaOportunidadesPrioritarias() {
        return "Registro de oportunidades por UD";
    }

    public String getConteoOportunidadesAcreditacionPrioritarias() {
        return fuenteOportunidadesDisponible()
                ? String.valueOf(getFilasOportunidadesAcreditacionPrioritarias().size()) : "N/D";
    }

    public boolean isOportunidadesAcreditacionDisponibles() {
        return fuenteOportunidadesDisponible();
    }

    private boolean fuenteOportunidadesDisponible() {
        return grupoParticipanteService != null && idPersonaObjetivo != null;
    }

    public List<FilaAsistidaDTO> getFilasOportunidadesAcreditacionPrioritarias() {
        List<FilaAsistidaDTO> resultado = new ArrayList<FilaAsistidaDTO>();
        for (OportunidadAcreditacionDTO oportunidad : obtenerOportunidadesAcreditacionPrioritarias().values()) {
            resultado.add(oportunidad.getFila());
        }
        Collections.sort(resultado, Comparator
                .comparing((FilaAsistidaDTO fila) -> !esOportunidadEnCurso(fila))
                .thenComparing(FilaAsistidaDTO::getClave, Comparator.nullsLast(String::compareTo)));
        return resultado;
    }

    private Map<String, OportunidadAcreditacionDTO> obtenerOportunidadesAcreditacionPrioritarias() {
        if (oportunidadesAcreditacionPrioritarias != null) {
            return oportunidadesAcreditacionPrioritarias;
        }
        oportunidadesAcreditacionPrioritarias = new LinkedHashMap<String, OportunidadAcreditacionDTO>();
        Set<Long> programasEnCurso = obtenerProgramasConInscripcionVigente();
        Map<String, List<EventoConstanciaDTO>> eventosPorClave = obtenerEventosHistorialPorClave();
        for (FilaAsistidaDTO fila : getFilasReprobadasParaOportunidades()) {
            if (fila == null || fila.getUdId() == null) continue;
            List<EventoConstanciaDTO> eventos = eventosPorClave.get(normalizaClaveCurricular(fila.getClave()));
            int cerradosComputables = contarEventosComputables(eventos);
            boolean enCurso = programasEnCurso.contains(fila.getUdId());
            int oportunidadesUtilizadas = cerradosComputables + (enCurso ? 1 : 0);
            if (oportunidadesUtilizadas <= 0) continue;
            oportunidadesAcreditacionPrioritarias.putIfAbsent(claveUnicaFilaPrioritaria(fila),
                    new OportunidadAcreditacionDTO(fila, oportunidadesUtilizadas, enCurso));
        }
        return oportunidadesAcreditacionPrioritarias;
    }

    private Set<Long> obtenerProgramasConInscripcionVigente() {
        Set<Long> programas = new HashSet<Long>();
        if (inscripcionPreviaMateriasService == null || idPersonaObjetivo == null) return programas;
        List<InscripcionPreviaMateriasDTO> inscripciones = inscripcionPreviaMateriasService
                .obtenerInscripcionPrevia(idPersonaObjetivo);
        if (!ObjectUtils.isNullOrEmpty(inscripciones)) {
            for (InscripcionPreviaMateriasDTO inscripcion : inscripciones) {
                if (inscripcion != null && inscripcion.getIdPrograma() != null) {
                    programas.add(inscripcion.getIdPrograma());
                }
            }
        }
        return programas;
    }

    private static int contarEventosComputables(List<EventoConstanciaDTO> eventos) {
        int total = 0;
        if (eventos == null) return total;
        for (EventoConstanciaDTO evento : eventos) {
            if (evento == null || (evento.getCalificacionFinal() != null
                    && Double.compare(evento.getCalificacionFinal().doubleValue(), CALIFICACION_BAJA_AUTORIZADA) == 0)) {
                continue;
            }
            total++;
        }
        return total;
    }

    private boolean esOportunidadEnCurso(FilaAsistidaDTO fila) {
        OportunidadAcreditacionDTO oportunidad = obtenerOportunidadesAcreditacionPrioritarias()
                .get(claveUnicaFilaPrioritaria(fila));
        return oportunidad != null && oportunidad.isEnCurso();
    }

    public String getReferenciaRecursamientoPrioritarias() {
        return "Historial e inscripción actual consultados";
    }

    public String getReferenciaSustitucionesPrioritarias() {
        if (isSinOptativasAdicionalesRegistradasPrioritarias()) {
            return "Sin UD optativas adicionales registradas.";
        }
        return getFilasSustitucionesOptativasAdicionalesPrioritarias().isEmpty()
                ? "Información de sustituciones no disponible."
                : "Relación de adeudo y sustitutas verificada.";
    }

    public String getReferenciaBajasParcialesPrioritarias() {
        return vistaGestor
                ? "Bajas parciales aplicadas en la trayectoria del estudiante"
                : "Bajas parciales aplicadas en tu trayectoria";
    }

    public String getNotaReprobadasPrioritarias() {
        return vistaGestor
                ? "Si el estudiante tiene 4 o más UD reprobadas, su carga académica se limitará a regularización."
                : "Si tienes 4 o más UD reprobadas, tu carga académica se limitará a regularización.";
    }

    public String getNotaBajasTemporalesPrioritarias() {
        return vistaGestor
                ? "El semestre autorizado, la vigencia y la reincorporación se consultan en el historial del estudiante o con la instancia académica correspondiente."
                : "El semestre autorizado, la vigencia y la reincorporación se consultan en tu historial o con la instancia académica correspondiente.";
    }

    public String getEtiquetaAcreditaExpectativa() {
        return vistaGestor ? "Acredita" : "Acredito";
    }

    public String getEtiquetaNoAcreditaExpectativa() {
        return vistaGestor ? "No acredita" : "No acredito";
    }

    public String getReferenciaBajasTemporalesPrioritarias() {
        return "Autorizadas y aplicadas; periodo e intervalo obtenidos del evento";
    }

    /** La fuente sólo debe llenar esta lista con una relación formal verificable. */
    public List<SustitucionOptativaAdicionalDTO> getFilasSustitucionesOptativasAdicionalesPrioritarias() {
        if (contexto == null || contexto.getSustitucionesOptativasAdicionales() == null) {
            return Collections.emptyList();
        }
        return contexto.getSustitucionesOptativasAdicionales().stream()
                .filter(sustitucion -> sustitucion != null)
                .filter(sustitucion -> !StringUtils.isBlank(sustitucion.getClaveOriginal())
                        && !StringUtils.isBlank(sustitucion.getClaveActual()))
                .collect(Collectors.toList());
    }

    /** Reutiliza la clasificación del resumen de situación académica. */
    public boolean isSinOptativasAdicionalesRegistradasPrioritarias() {
        return getFilasSustitucionesOptativasAdicionalesPrioritarias().isEmpty()
                && getUnidadesOptativasAdicionalesActualesResumen() == 0
                && getUnidadesOptativasAdicionalesAcreditadasResumen() == 0;
    }

    public String getConteoSustitucionesOptativasAdicionalesPrioritarias() {
        if (isSinOptativasAdicionalesRegistradasPrioritarias()) {
            return "0";
        }
        return getFilasSustitucionesOptativasAdicionalesPrioritarias().isEmpty()
                ? "—" : String.valueOf(getFilasSustitucionesOptativasAdicionalesPrioritarias().size());
    }

    public String getUnidadConteoSustitucionesOptativasAdicionalesPrioritarias() {
        return getFilasSustitucionesOptativasAdicionalesPrioritarias().size() == 1 ? "caso" : "casos";
    }

    public String getMensajeSustitucionesOptativasAdicionalesPrioritarias() {
        if (isSinOptativasAdicionalesRegistradasPrioritarias()) {
            return vistaGestor
                    ? "No ha registrado unidades didácticas optativas adicionales con sustitución."
                    : "No has registrado unidades didácticas optativas adicionales con sustitución.";
        }
        return vistaGestor
                ? "Las sustituciones de optativas adicionales se consultan en el historial del estudiante o con la instancia académica correspondiente."
                : "Tus sustituciones de optativas adicionales se consultan en tu historial o con la instancia académica correspondiente.";
    }

    public String getNotaSustitucionesOptativasAdicionalesPrioritarias() {
        return vistaGestor
                ? "Si el estudiante no cuenta con UD optativas adicionales inscritas o sustituidas, este apartado se muestra sin registros. Una sustitución no reinicia oportunidades ni regulariza el adeudo hasta acreditar la UD vinculada."
                : "Si no cuentas con UD optativas adicionales inscritas o sustituidas, este apartado se mostrará sin registros. Una sustitución no reinicia oportunidades ni regulariza el adeudo hasta acreditar la UD vinculada.";
    }

    public String getRutaSustitucionOptativaAdicionalPrioritaria(SustitucionOptativaAdicionalDTO sustitucion) {
        if (sustitucion == null) return "No disponible";
        return StringUtils.defaultIfBlank(sustitucion.getClaveOriginal(), "Sin clave") + " → "
                + StringUtils.defaultIfBlank(sustitucion.getClaveActual(), "Sin clave");
    }

    public String getOportunidadesSustitucionOptativaAdicionalPrioritaria(SustitucionOptativaAdicionalDTO sustitucion) {
        if (sustitucion == null || sustitucion.getOportunidadesConsumidas() == null) return "No disponible";
        int disponibles = sustitucion.getOportunidadesDisponibles() != null
                ? sustitucion.getOportunidadesDisponibles().intValue()
                : Math.max(0, MAXIMO_OPORTUNIDADES_ACREDITACION_POR_UD
                        - sustitucion.getOportunidadesConsumidas().intValue());
        return sustitucion.getOportunidadesConsumidas() + " de " + MAXIMO_OPORTUNIDADES_ACREDITACION_POR_UD
                + " · " + disponibles + " restantes";
    }

    public String getConteoSustitucionesOptativaAdicionalPrioritaria(SustitucionOptativaAdicionalDTO sustitucion) {
        if (sustitucion == null || sustitucion.getSustitucionesUtilizadas() == null) return "No disponible";
        int limite = sustitucion.getLimiteSustituciones() != null
                ? sustitucion.getLimiteSustituciones().intValue() : 2;
        return sustitucion.getSustitucionesUtilizadas() + " de " + limite;
    }

    public String getSituacionSustitucionOptativaAdicionalPrioritaria(SustitucionOptativaAdicionalDTO sustitucion) {
        return sustitucion == null ? "No disponible"
                : StringUtils.defaultIfBlank(sustitucion.getSituacion(), "Pendiente");
    }

    public String getUnidadConteoMovimientosBajaParcialPrioritarias() {
        return getConteoMovimientosBajaParcialPrioritarias() == 1 ? "movimiento" : "movimientos";
    }

    public String getUnidadConteoBajasTemporalesPrioritarias() {
        return getConteoBajasTemporalesPrioritarias() == 1 ? "periodo" : "periodos";
    }

    public String getPeriodoReprobacionPrioritaria(FilaAsistidaDTO fila) {
        EventoConstanciaDTO evento = getUltimoEventoReprobado(fila);
        return evento != null && StringUtils.isNotBlank(evento.getPeriodo()) ? evento.getPeriodo() : "Periodo no disponible";
    }

    /** Firma invocable desde EL para el periodo de la fila prioritaria. */
    public String periodoReprobacionPrioritaria(FilaAsistidaDTO fila) {
        return getPeriodoReprobacionPrioritaria(fila);
    }

    public String getCalificacionReprobacionPrioritaria(FilaAsistidaDTO fila) {
        return formatearCalificacionEvento(getUltimoEventoReprobado(fila));
    }

    /** Firma invocable desde EL para la calificación de la fila prioritaria. */
    public String calificacionReprobacionPrioritaria(FilaAsistidaDTO fila) {
        return getCalificacionReprobacionPrioritaria(fila);
    }

    public String getEstadoAntecedenteRecursamiento(FilaAsistidaDTO fila) {
        AntecedenteRecursamientoDTO antecedente = obtenerAntecedentesRecursamientoPrioritarios()
                .get(claveUnicaFilaPrioritaria(fila));
        return antecedente != null ? antecedente.getEstado() : "Antecedente no determinado";
    }

    public String getPeriodoAntecedenteRecursamiento(FilaAsistidaDTO fila) {
        EventoConstanciaDTO evento = getEventoAntecedenteRecursamiento(fila);
        return evento != null && StringUtils.isNotBlank(evento.getPeriodo()) ? evento.getPeriodo() : "No disponible";
    }

    public String periodoAntecedenteRecursamiento(FilaAsistidaDTO fila) {
        return getPeriodoAntecedenteRecursamiento(fila);
    }

    public String getCalificacionAntecedenteRecursamiento(FilaAsistidaDTO fila) {
        return formatearCalificacionEvento(getEventoAntecedenteRecursamiento(fila));
    }

    private String formatearCalificacionEvento(EventoConstanciaDTO evento) {
        if (evento == null) return "No disponible";
        if (evento.getCalificacionFinal() != null) {
            return String.valueOf(evento.getCalificacionFinal().intValue());
        }
        // El historial conserva la calificación textual aun cuando
        // calificacionFinal no se pobló por un cruce de bajas ajeno a la UD.
        String calificacion = StringUtils.trimToNull(evento.getCalificacion());
        if (calificacion == null) {
            return "No disponible";
        }
        try {
            double valor = Double.parseDouble(calificacion);
            return valor == Math.rint(valor) ? String.valueOf((int) valor) : calificacion;
        } catch (NumberFormatException ex) {
            return calificacion;
        }
    }

    private EventoConstanciaDTO getUltimoEventoReprobado(FilaAsistidaDTO fila) {
        if (fila == null) return null;
        List<EventoConstanciaDTO> eventos = obtenerEventosHistorialPorClave()
                .get(normalizaClaveCurricular(fila.getClave()));
        EventoConstanciaDTO ultimo = null;
        if (eventos == null) return null;
        for (EventoConstanciaDTO evento : eventos) {
            if (!esEventoNoAcreditado(evento)) continue;
            if (ultimo == null || esPosterior(evento, ultimo)) {
                ultimo = evento;
            }
        }
        return ultimo;
    }

    private static boolean esEventoNoAcreditado(EventoConstanciaDTO evento) {
        return evento != null && evento.getTipoConstancia() != null
                && evento.getTipoConstancia().intValue() != 1;
    }

    public String calificacionAntecedenteRecursamiento(FilaAsistidaDTO fila) {
        return getCalificacionAntecedenteRecursamiento(fila);
    }

    public String getRecursamientosAntecedenteRecursamiento(FilaAsistidaDTO fila) {
		OportunidadAcreditacionDTO oportunidad = obtenerOportunidadesAcreditacionPrioritarias()
				.get(claveUnicaFilaPrioritaria(fila));
		if (oportunidad != null) {
			return calcularRecursamientosDesdeOportunidades(oportunidad.getOportunidadesUtilizadas()) + " de "
					+ MAXIMO_RECURSAMIENTOS_POR_UD;
		}
        AntecedenteRecursamientoDTO antecedente = obtenerAntecedentesRecursamientoPrioritarios()
                .get(claveUnicaFilaPrioritaria(fila));
        return antecedente != null && antecedente.getRecursamientos() != null
                ? antecedente.getRecursamientos() + " de " + MAXIMO_RECURSAMIENTOS_POR_UD
                : "Dato no disponible";
    }

    static int calcularRecursamientosDesdeOportunidades(int oportunidadesComputables) {
        return Math.max(0, oportunidadesComputables - 1);
    }

    public String recursamientosAntecedenteRecursamiento(FilaAsistidaDTO fila) {
        return getRecursamientosAntecedenteRecursamiento(fila);
    }

    private EventoConstanciaDTO getEventoAntecedenteRecursamiento(FilaAsistidaDTO fila) {
        AntecedenteRecursamientoDTO antecedente = obtenerAntecedentesRecursamientoPrioritarios()
                .get(claveUnicaFilaPrioritaria(fila));
        return antecedente != null ? antecedente.getUltimoEvento() : null;
    }

    /** Firma invocable desde EL para el estado del antecedente. */
    public String estadoAntecedenteRecursamiento(FilaAsistidaDTO fila) {
        return getEstadoAntecedenteRecursamiento(fila);
    }

    public String getClaseEstadoAntecedenteRecursamiento(FilaAsistidaDTO fila) {
        String estado = getEstadoAntecedenteRecursamiento(fila);
        return "Recursando".equals(estado) ? "recursando" : "Regularizada".equals(estado) ? "regularizada" : "neutro";
    }

    /** Firma invocable desde EL para la clase visual del antecedente. */
    public String claseEstadoAntecedenteRecursamiento(FilaAsistidaDTO fila) {
        return getClaseEstadoAntecedenteRecursamiento(fila);
    }

    public String getReprobacionesRegistradasBreve(FilaAsistidaDTO fila) {
        String valor = reprobacionesRegistradas(contexto, fila);
        return valor.replace("Reprobaciones registradas: ", "");
    }

    /** Firma invocable desde EL para el dato informativo de reprobaciones. */
    public String reprobacionesRegistradasBreve(FilaAsistidaDTO fila) {
        return getReprobacionesRegistradasBreve(fila);
    }

    private boolean tieneAntecedenteReprobacionVerificable(FilaAsistidaDTO fila) {
        if (fila == null || fila.getUdId() == null || contexto == null
                || !Boolean.TRUE.equals(contexto.getIntentosReprobadosDisponibles())) return false;
        Long reprobaciones = contexto.getIntentosReprobadosPorUd().get(fila.getUdId());
        return reprobaciones != null && reprobaciones.longValue() > 0L;
    }

    private boolean esFilaAcreditada(FilaAsistidaDTO fila) {
        if (fila == null || StringUtils.isBlank(fila.getEstatusHistorico())) return false;
        String estatus = normalizaTexto(fila.getEstatusHistorico());
        if (estatus.contains("reprob") || estatus.contains("no acredit")) return false;
        return estatus.contains("acredit") || estatus.contains("aprob");
    }

    public List<FilaAsistidaDTO> getFilasIrregularesDetalle() {
        return obtenerFilasPlanas().stream()
                .filter(this::esFilaIrregularParaDetalle)
                .sorted(Comparator
                        .comparing(FilaAsistidaDTO::getSemestre, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getBloque, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(FilaAsistidaDTO::getClave, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(this::claveUnicaFila, fila -> fila,
                                (primera, repetida) -> primera, LinkedHashMap::new),
                        filasPorClave -> new ArrayList<FilaAsistidaDTO>(filasPorClave.values())));
    }

    private boolean esFilaIrregularParaDetalle(FilaAsistidaDTO fila) {
        if (fila == null) {
            return false;
        }
        // El detalle debe explicar exactamente las UD pendientes, incluso si
        // son optativas alternativas. El filtro operativo de riesgo excluye
        // esas opciones para selección, pero no debe ocultarlas aquí.
        if (esFilaNoAcreditada(fila) || esFilaBaja(fila)) {
            return true;
        }
        String estatus = normalizaTexto(fila.getEstatusHistorico());
        if (estatus.contains("no inscrita") || estatus.contains("no cursada")) {
            return true;
        }
        DecisionUnidadCurricularV2DTO decision = fila.getUdId() != null
                ? decisionesV2PorPrograma.get(fila.getUdId()) : null;
        return decision != null && (decision.getMotivos().contains(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA)
                || decision.getMotivos().contains(CodigoMotivoCurricularV2.PENDIENTE_NO_CURSADA)
                || decision.getMotivos().contains(CodigoMotivoCurricularV2.BAJA_PARCIAL));
    }

    public String getTextoAlertaSituacionAcademica() {
        if (isEstudianteRegularContexto()) {
            return vistaGestor
                    ? "El estudiante mantiene una situación académica regular y puede dar continuidad a su trayectoria conforme a las unidades didácticas disponibles."
                    : "Continúa con tu trayectoria conforme a las UD disponibles.";
        }
        int pendientes = getConteoUdPendientesAlerta();
        if (vistaGestor) {
            return "El estudiante tiene " + pendientes + " "
                    + (pendientes == 1 ? "unidad didáctica pendiente" : "unidades didácticas pendientes")
                    + " de regularizar. Las acciones disponibles para el siguiente periodo se consultan en UD prioritarias.";
        }
        return "Tienes " + pendientes + " " + (pendientes == 1 ? "unidad didáctica pendiente" : "unidades didácticas pendientes")
                + " de regularizar. Revisa las UD prioritarias para conocer las acciones disponibles en tu siguiente periodo.";
    }

    public String getEncabezadoSituacionAcademica() {
        if (vistaGestor) {
            return "";
        }
        return isEstudianteRegularContexto() ? "Tu situación académica es regular."
                : "Tu situación académica es irregular.";
    }

    public String getBotonConsultarPendientes() {
        if (vistaGestor) {
            return getConteoUdPendientesAlerta() == 1 ? "Consultar UD pendiente" : "Consultar UD pendientes";
        }
        return getConteoUdPendientesAlerta() == 1 ? "Consultar UD pendiente" : "Consultar unidades pendientes";
    }

    public String getResumenTrayectoriaPermanencia() {
        if (contexto == null || contexto.getTrayectoriaPermanencia() == null) return "";
        String sujeto = vistaGestor ? "el ingreso del estudiante" : "tu ingreso";
        Integer transcurridos = contexto.getTrayectoriaPermanencia().getPeriodosAcademicosTranscurridos();
        Integer concluidos = contexto.getTrayectoriaPermanencia().getSemestresConcluidos();
        return "Periodos calendario desde " + sujeto + ": "
                + (transcurridos == null ? "información parcial" : transcurridos) + " ("
                + (concluidos == null ? "cierre pendiente de confirmar" : concluidos + " periodos concluidos") + " y "
                + (Boolean.TRUE.equals(contexto.getTrayectoriaPermanencia().getSemestreEnCurso()) ? "uno en curso" : "ninguno en curso")
                + ")";
    }


    /** Si hay reprobadas vigentes, son el primer agrupamiento mostrado al estudiante. */
    public int getConteoUdPendientesAlerta() {
        List<FilaAsistidaDTO> reprobadas = getFilasReprobadasPrioritarias();
        return !reprobadas.isEmpty() ? reprobadas.size() : getConteoUdPendientesPanel();
    }

    public List<FilaAsistidaDTO> getFilasPendientesAlerta() {
        List<FilaAsistidaDTO> reprobadas = getFilasReprobadasPrioritarias();
        return !reprobadas.isEmpty() ? reprobadas : getFilasIrregularesDetalle();
    }

    public String getTipoCurricularFilaIrregular(FilaAsistidaDTO fila) {
        if (fila == null) {
            return "Tipo no determinado";
        }
        String tipo = normalizaTexto(fila.getTipo());
        if (tipo.contains("oblig")) {
            return "Obligatoria";
        }
        if (tipo.contains("optativa")) {
            return tipo.contains("adicional") || esUnidadOpcionalLibre(fila)
                    || esOptativaAdicionalActual(fila) ? "Optativa adicional" : "Optativa";
        }
        return StringUtils.defaultIfBlank(fila.getTipo(), "Tipo no determinado");
    }

    public String getUbicacionFilaIrregular(FilaAsistidaDTO fila) {
        if (fila == null) {
            return "Ubicación no determinada";
        }
        String semestre = fila.getSemestre() != null ? "S" + fila.getSemestre() : "Semestre no determinado";
        String bloque = fila.getBloque() != null ? "B" + fila.getBloque() : "Bloque no determinado";
        return semestre + " / " + bloque;
    }

    public List<FilaAsistidaDTO> getFilasConBajaParcialPrioritarias() {
        return construirFilasBajaPrioritarias("PARCIAL");
    }

    /** Movimientos fuente identificados por la llave primaria de rel_persona_bajas. */
    public int getConteoMovimientosBajaParcialPrioritarias() {
        return contarMovimientosBajaPorTipo(obtenerBajasContexto(), "PARCIAL");
    }

    /** Las bajas temporales se agrupan por el intervalo academico del evento. */
    public int getConteoBajasTemporalesPrioritarias() {
        return filtrarBajasTemporalesPorMovimiento(obtenerBajasContexto()).size();
    }

    public List<FilaAsistidaDTO> getFilasBajaTemporalPrioritarias() {
        List<FilaAsistidaDTO> filas = new ArrayList<FilaAsistidaDTO>();
        List<InscripcionBajasDTO> bajas = obtenerBajasContexto();
        for (InscripcionBajasDTO baja : filtrarBajasTemporalesPorMovimiento(bajas)) {
            FilaAsistidaDTO fila = new FilaAsistidaDTO();
            fila.setPeriodoReferencia(StringUtils.defaultIfBlank(baja.getPeriodoEvento(), "Periodo no disponible"));
            fila.setInicioBaja(formatearFechaBaja(baja.getFechaInicioEvento()));
            fila.setFinBaja(formatearFechaBaja(baja.getFechaFinEvento()));
            fila.setClavesBajaTemporal(clavesBajaTemporalAgrupada(baja, bajas));
            fila.setEstatusHistorico("BAJA TEMPORAL");
            filas.add(fila);
        }
        return filas;
    }

    private String clavesBajaTemporalAgrupada(InscripcionBajasDTO referencia, List<InscripcionBajasDTO> bajas) {
        String identidad = identidadPeriodoBajaTemporal(referencia);
        LinkedHashSet<String> claves = new LinkedHashSet<String>();
        if (identidad == null || bajas == null) return "No disponible";
        for (InscripcionBajasDTO baja : bajas) {
            if (esBajaTemporal(baja) && identidad.equals(identidadPeriodoBajaTemporal(baja))
                    && StringUtils.isNotBlank(baja.getClavePrograma())) {
                claves.add(baja.getClavePrograma().trim().toUpperCase(Locale.ROOT));
            }
        }
        return claves.isEmpty() ? "No disponible" : String.join(", ", claves);
    }

    private List<FilaAsistidaDTO> construirFilasBajaPrioritarias(String tipoBaja) {
        List<FilaAsistidaDTO> filas = new ArrayList<FilaAsistidaDTO>();
        Map<String, FilaAsistidaDTO> porIdentidad = new LinkedHashMap<String, FilaAsistidaDTO>();
        for (InscripcionBajasDTO baja : filtrarBajasPorTipo(obtenerBajasContexto(), tipoBaja)) {
            FilaAsistidaDTO fila = buscarFilaContexto(baja);
            if (fila == null) {
                fila = new FilaAsistidaDTO();
                fila.setUdId(baja.getIdPrograma());
                fila.setClave(baja.getClavePrograma());
                fila.setTipo("Tipo no determinado");
                fila.setOfertada(Boolean.FALSE);
            }
            // La consulta excluye una acreditacion posterior; reinscribirse no
            // cambia este estado hasta que exista una calificacion aprobatoria.
            fila.setPeriodoReferencia(StringUtils.defaultIfBlank(baja.getPeriodoEvento(), "Periodo no disponible"));
            fila.setAcreditacionActualBajaParcial("Aún sin acreditar");
            fila.setEstatusHistorico("BAJA " + tipoBaja);
            porIdentidad.putIfAbsent(claveUnicaFilaPrioritaria(fila), fila);
        }
        filas.addAll(porIdentidad.values());
        return filas;
    }

    private FilaAsistidaDTO buscarFilaContexto(InscripcionBajasDTO baja) {
        if (baja == null || contexto == null || contexto.getUnidades() == null) return null;
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad == null) continue;
            boolean mismoId = baja.getIdPrograma() != null && baja.getIdPrograma().equals(unidad.getUdId());
            boolean mismaClave = !StringUtils.isBlank(baja.getClavePrograma())
                    && baja.getClavePrograma().equalsIgnoreCase(unidad.getClave());
            if (mismoId || mismaClave) return convertirAFila(unidad);
        }
        return null;
    }

    private List<InscripcionBajasDTO> obtenerBajasContexto() {
        if (contexto == null || contexto.getContextoBase() == null
                || contexto.getContextoBase().getEstadoAcademico() == null
                || contexto.getContextoBase().getEstadoAcademico().getMateriasBajas() == null) {
            return Collections.emptyList();
        }
        return contexto.getContextoBase().getEstadoAcademico().getMateriasBajas();
    }

    static List<InscripcionBajasDTO> filtrarBajasPorTipo(List<InscripcionBajasDTO> bajas, String tipoEsperado) {
        if (bajas == null || bajas.isEmpty() || StringUtils.isBlank(tipoEsperado)) return Collections.emptyList();
        String tipo = tipoEsperado.toUpperCase(Locale.ROOT);
        Map<String, InscripcionBajasDTO> porIdentidad = new LinkedHashMap<String, InscripcionBajasDTO>();
        for (InscripcionBajasDTO baja : bajas) {
            if (baja == null || baja.getTipoBaja() == null
                    || !baja.getTipoBaja().toUpperCase(Locale.ROOT).contains(tipo)) continue;
            String identidad = baja.getIdPrograma() != null ? "ID:" + baja.getIdPrograma()
                    : "CLAVE:" + StringUtils.defaultString(baja.getClavePrograma()).trim().toUpperCase(Locale.ROOT);
            porIdentidad.putIfAbsent(identidad, baja);
        }
        return new ArrayList<InscripcionBajasDTO>(porIdentidad.values());
    }

    /** Una baja temporal puede crear varias filas por UD, pero comparte fechas de evento. */
    static List<InscripcionBajasDTO> filtrarBajasTemporalesPorMovimiento(List<InscripcionBajasDTO> bajas) {
        if (bajas == null || bajas.isEmpty()) return Collections.emptyList();
        Map<String, InscripcionBajasDTO> porMovimiento = new LinkedHashMap<String, InscripcionBajasDTO>();
        int sinIdentificador = 0;
        for (InscripcionBajasDTO baja : bajas) {
            if (!esBajaTemporal(baja)) continue;
            String identidad = identidadPeriodoBajaTemporal(baja);
            if (identidad == null) identidad = "SIN_IDENTIFICADOR:" + (++sinIdentificador);
            porMovimiento.putIfAbsent(identidad, baja);
        }
        return new ArrayList<InscripcionBajasDTO>(porMovimiento.values());
    }

    private static String identidadPeriodoBajaTemporal(InscripcionBajasDTO baja) {
        if (baja == null) return null;
        if (baja.getFechaInicioEvento() != null && baja.getFechaFinEvento() != null) {
            return "INTERVALO:" + baja.getFechaInicioEvento() + "|" + baja.getFechaFinEvento();
        }
        if (baja.getIdEvento() != null) return "EVENTO:" + baja.getIdEvento();
        return baja.getIdBaja() != null ? "MOVIMIENTO:" + baja.getIdBaja() : null;
    }

    private String formatearFechaBaja(LocalDateTime fecha) {
        return fecha == null ? "No disponible" : fecha.toLocalDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private static boolean esBajaParcial(InscripcionBajasDTO baja) {
        return baja != null && StringUtils.containsIgnoreCase(baja.getTipoBaja(), "PARCIAL");
    }

    private static boolean esBajaTemporal(InscripcionBajasDTO baja) {
        return baja != null && StringUtils.containsIgnoreCase(baja.getTipoBaja(), "TEMPORAL");
    }

    static int contarMovimientosBajaPorTipo(List<InscripcionBajasDTO> bajas, String tipoEsperado) {
        if (bajas == null || bajas.isEmpty() || StringUtils.isBlank(tipoEsperado)) return 0;
        String tipo = tipoEsperado.toUpperCase(Locale.ROOT);
        Set<Long> movimientos = new LinkedHashSet<Long>();
        for (InscripcionBajasDTO baja : bajas) {
            if (baja != null && baja.getTipoBaja() != null
                    && baja.getTipoBaja().toUpperCase(Locale.ROOT).contains(tipo)
                    && baja.getIdBaja() != null) {
                movimientos.add(baja.getIdBaja());
            }
        }
        return movimientos.size();
    }

    public String getDetalleFilaPrioritaria(FilaAsistidaDTO fila) {
        if (fila == null) {
            return "Sin información verificable de la unidad didáctica.";
        }
        StringBuilder detalle = new StringBuilder();
        detalle.append(valorTexto(fila.getClave(), "Sin clave"));
        if (!StringUtils.isBlank(fila.getAsignatura())) {
            detalle.append(" - ").append(fila.getAsignatura());
        }
        // Etiquetas visibles, no códigos internos (NO_ACREDITADA, PRIORITARIA, BAJA).
        detalle.append(". Estado: ").append(valorTexto(getEstatusHistoricoVisible(fila), "No determinado"));
        detalle.append(". Oferta: ").append(Boolean.TRUE.equals(fila.getOfertada()) ? "disponible" : "no disponible");
        detalle.append(". Prioridad: ").append(getPrioridadVisible(fila)).append(".");
        return detalle.toString();
    }

    /** Firma invocable desde EL para el detalle por fila de UD prioritarias. */
    public String detalleFilaPrioritaria(FilaAsistidaDTO fila) {
        return getDetalleFilaPrioritaria(fila);
    }

    public String getResumenBajasTemporalesPrioritarias() {
        int registros = getConteoBajasTemporalesPrioritarias();
        if (registros == 0) {
            return "No se identifican registros de baja temporal en el contexto académico disponible.";
        }
        return "Periodos de baja temporal autorizados.";
    }

    public String getResumenSustitucionesOptativasPrioritarias() {
        return getMensajeSustitucionesOptativasAdicionalesPrioritarias();
    }

    public String getResumenOportunidadesAcreditacionPrioritarias() {
        return resumenReprobacionesRegistradas(contexto);
    }

    static String resumenReprobacionesRegistradas(AsistenteInscripcionContextoDTO contexto) {
        if (contexto == null || !Boolean.TRUE.equals(contexto.getIntentosReprobadosDisponibles())) {
            return "El historial de reprobaciones no está disponible para esta consulta. El cómputo de oportunidades conforme a RN-1.4 requiere el detalle de cada inscripción.";
        }
        return "La fuente disponible registra reprobaciones con calificación final menor a 60 por UD. No permite determinar oportunidades consumidas, una oportunidad en curso ni las exclusiones por baja autorizada.";
    }

    /**
     * La consulta legacy sólo devuelve reprobaciones agregadas por UD. No es un
     * contador de oportunidades RN-1.4 porque no contiene primera inscripción,
     * bajas autorizadas ni el estado del intento actual.
     */
    public String getReprobacionesRegistradasFilaPrioritaria(FilaAsistidaDTO fila) {
        return reprobacionesRegistradas(contexto, fila);
    }

    /** Firma invocable desde EL para el contador de la fila prioritaria. */
    public String reprobacionesRegistradasFilaPrioritaria(FilaAsistidaDTO fila) {
        return getReprobacionesRegistradasFilaPrioritaria(fila);
    }

    static String reprobacionesRegistradas(AsistenteInscripcionContextoDTO contexto, FilaAsistidaDTO fila) {
        if (contexto == null || !Boolean.TRUE.equals(contexto.getIntentosReprobadosDisponibles())
                || fila == null || fila.getUdId() == null) {
            return "Dato no disponible";
        }
        Long reprobaciones = contexto.getIntentosReprobadosPorUd().get(fila.getUdId());
        return "Reprobaciones registradas: " + (reprobaciones == null ? 0L : reprobaciones);
    }

    public String getSituacionOportunidadesFilaPrioritaria(FilaAsistidaDTO fila) {
		if (tieneOportunidadesAgotadasV2(fila)) {
			return "Oportunidades agotadas: se canaliza a la DAEAE (RN 1.4)";
		}
        OportunidadAcreditacionDTO oportunidad = obtenerOportunidadesAcreditacionPrioritarias()
                .get(claveUnicaFilaPrioritaria(fila));
        if (oportunidad == null) return situacionOportunidadesNoDisponible();
        int utilizadas = oportunidad.getOportunidadesUtilizadas();
        if (oportunidad.isEnCurso()) {
            if (utilizadas >= MAXIMO_OPORTUNIDADES_ACREDITACION_POR_UD) return "Última oportunidad en curso";
            return utilizadas == 1 ? "Primera oportunidad en curso" : "Segunda oportunidad en curso";
        }
        if (utilizadas >= MAXIMO_OPORTUNIDADES_ACREDITACION_POR_UD) return "Sin oportunidades";
        if (utilizadas == MAXIMO_OPORTUNIDADES_ACREDITACION_POR_UD - 1) return "Última disponible";
        return "Oportunidades disponibles";
    }

    /** Firma invocable desde EL para el estado de oportunidades de la fila. */
    public String situacionOportunidadesFilaPrioritaria(FilaAsistidaDTO fila) {
        return getSituacionOportunidadesFilaPrioritaria(fila);
    }

    public String getOportunidadesUtilizadasFilaPrioritaria(FilaAsistidaDTO fila) {
        OportunidadAcreditacionDTO oportunidad = obtenerOportunidadesAcreditacionPrioritarias()
                .get(claveUnicaFilaPrioritaria(fila));
        return oportunidad != null ? oportunidad.getOportunidadesUtilizadas() + " de "
                + MAXIMO_OPORTUNIDADES_ACREDITACION_POR_UD : "Dato no disponible";
    }

    public String oportunidadesUtilizadasFilaPrioritaria(FilaAsistidaDTO fila) {
        return getOportunidadesUtilizadasFilaPrioritaria(fila);
    }

    static String situacionOportunidadesNoDisponible() {
        return "Cómputo de oportunidades no disponible";
    }

    public boolean isMostrarAvisoRegularizacionPrioritarias() {
        return resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getAdeudosVigentes() != null
                && resultadoEvaluacionV2.getAdeudosVigentes().intValue() >= 4;
    }

    public String getAvisoRegularizacionPrioritarias() {
        return vistaGestor
                ? "Con 4 o más UD reprobadas vigentes, la carga para la próxima inscripción del estudiante se limitará a inscribir UD para regularizar."
                : "Con 4 o más UD reprobadas vigentes, la carga para tu próxima inscripción se limitará a solo inscribir UD para regularizar.";
    }

    public void abrirSimuladorDesdePrioritarias() {
        indicePestanaActiva = getIndicePestanaSimulador();
    }

    public int getUnidadesDisponiblesParaRegistrarSituacion() {
        if (contexto == null || contexto.getUnidades() == null) {
            return 0;
        }
        Set<String> clavesUnicas = new HashSet<String>();
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad != null && Boolean.TRUE.equals(unidad.getOfertada())
                    && Boolean.TRUE.equals(unidad.getSeleccionable())) {
                String clave = StringUtils.trimToNull(unidad.getClave());
                if (clave != null) {
                    clavesUnicas.add(clave.toUpperCase(Locale.ROOT));
                } else if (unidad.getUdId() != null) {
                    clavesUnicas.add("ID:" + unidad.getUdId());
                }
            }
        }
        return clavesUnicas.size();
    }

    private CreditosResumenMallaDTO obtenerCreditosResumenMalla() {
        if (creditosResumenMalla == null) {
            creditosResumenMalla = calcularCreditosResumenMalla();
        }
        return creditosResumenMalla;
    }

    private CreditosResumenMallaDTO calcularCreditosResumenMalla() {
        CreditosResumenMallaDTO resumen = new CreditosResumenMallaDTO();
        Long planId = resolverIdPlanV2();
        if (idPersonaObjetivo == null || planId == null || fecServiceFacade == null || inscripcionService == null) {
            return resumen;
        }

        MallaCurricularDTO raiz = fecServiceFacade.getMallaCurricularService()
                .obtenerMallaCurricularPorIdPlan(planId.intValue());
        if (ObjectUtils.isNull(raiz)) {
            return resumen;
        }

        Map<Integer, List<FichaDescProgramaDTO>> programasPorEje = new HashMap<Integer, List<FichaDescProgramaDTO>>();
        List<FichaDescProgramaDTO> programasPlanCompleto = fecServiceFacade.getFichaDescProgramaService()
                .buscarProgramasPorPlan(planId.intValue());
        if (!ObjectUtils.isNullOrEmpty(programasPlanCompleto)) {
            programasPorEje = programasPlanCompleto.stream()
                    .filter(programa -> programa.getEjeCapacitacion() != null)
                    .collect(Collectors.groupingBy(FichaDescProgramaDTO::getEjeCapacitacion));
            for (FichaDescProgramaDTO programa : programasPlanCompleto) {
                if (programa != null) {
                    resumen.registrarUnidadPlan(claveUnicaUd(programa), programa.getTipo(),
                            resolveNombrePrograma(programa));
                }
            }
        }

        Map<Integer, MallaAlumnoProgramaDTO> estatusPorPrograma = new HashMap<Integer, MallaAlumnoProgramaDTO>();
        List<MallaAlumnoProgramaDTO> estatusLista = inscripcionService.obtenerProgramasMallaAlumno(idPersonaObjetivo, planId);
        if (!ObjectUtils.isNullOrEmpty(estatusLista)) {
            for (MallaAlumnoProgramaDTO estatus : estatusLista) {
                if (estatus != null && estatus.getIdPrograma() != null) {
                    estatusPorPrograma.put(estatus.getIdPrograma().intValue(), estatus);
                }
            }
        }

        Map<Long, UnidadDecisionInscripcionDTO> unidadesPorPrograma = construirUnidadesAsistentePorPrograma();
        Map<String, Set<String>> ubicacionesOptativasHistoricas = new HashMap<String, Set<String>>();
        Map<String, Set<String>> ubicacionesOptativasEnCurso = new HashMap<String, Set<String>>();
        Integer semestreEnCurso = resolverSemestreEnCursoResumen();
        int optativasAprobadasPrograma = contarOptativasAprobadasPrograma(programasPlanCompleto, estatusPorPrograma);
        Set<String> clavesAcreditadasPrograma = obtenerClavesAcreditadasPrograma(programasPlanCompleto, estatusPorPrograma);

        if (inscripcionPreviaMateriasService != null) {
            List<InscripcionPreviaMateriasDTO> inscritas = inscripcionPreviaMateriasService.obtenerInscripcionPrevia(idPersonaObjetivo);
            if (!ObjectUtils.isNullOrEmpty(inscritas)) {
                for (InscripcionPreviaMateriasDTO materia : inscritas) {
                    int semestre = parseNumero(materia.getSemestre(), 0);
                    int bloque = parseNumero(materia.getBloque(), 0);
                    if (StringUtils.isNotBlank(materia.getAsignatura()) && esProgramaOpcional(materia.getTipoPrograma())) {
                        registrarUbicacionOptativa(ubicacionesOptativasEnCurso,
                                normalizaTexto(limpiaAsignatura(materia.getAsignatura())), semestre, bloque);
                    }
                }
            }
        }

        if (grupoParticipanteService != null) {
            List<EventoConstanciaDTO> historial = grupoParticipanteService.getParticipanteByActaCerradaYconstancia2(idPersonaObjetivo);
            if (!ObjectUtils.isNullOrEmpty(historial)) {
                for (EventoConstanciaDTO materia : historial) {
                    if (materia == null || StringUtils.isBlank(materia.getClave()) || StringUtils.isBlank(materia.getnActa())) {
                        continue;
                    }
                    registrarUbicacionOptativa(ubicacionesOptativasHistoricas,
                            normalizaTexto(materia.getClave()),
                            extraerSemestreDeActa(materia.getnActa()),
                            extraerBloqueDeActa(materia.getnActa()));
                }
            }
        }

        List<MallaCurricularDTO> semestres = filtraHijosPorTipo(raiz, ObjetoCurricularEnum.ESTRUCTURA);
        for (int col = 0; col < semestres.size(); col++) {
            MallaCurricularDTO semestre = semestres.get(col);
            int numeroSemestre = resolveNumeroSemestre(semestre.getNombre(), col + 1);
            List<MallaCurricularDTO> bloques = filtraHijosPorTipo(semestre, ObjetoCurricularEnum.SUB_ESTRUCTURA);
            for (MallaCurricularDTO bloque : bloques) {
                int numeroBloque = resolveNumeroBloque(bloque.getNombre(), 0);
                List<FichaDescProgramaDTO> programas = programasPorEje.getOrDefault(bloque.getId(), new ArrayList<FichaDescProgramaDTO>());
                List<MallaCurricularDTO> materiasMalla = filtraHijosPorTipo(bloque, ObjetoCurricularEnum.PROGRAMA);
                int idxMateriaMalla = 0;
                for (FichaDescProgramaDTO programa : programas) {
                    String nombrePrograma = resolveNombrePrograma(programa);
                    if ("Programa sin nombre".equals(nombrePrograma) && idxMateriaMalla < materiasMalla.size()) {
                        MallaCurricularDTO materiaMalla = materiasMalla.get(idxMateriaMalla);
                        if (materiaMalla != null && StringUtils.isNotBlank(materiaMalla.getNombre())) {
                            nombrePrograma = materiaMalla.getNombre();
                        }
                        idxMateriaMalla++;
                    }
                    if (!debeMostrarseProgramaResumen(programa, nombrePrograma, numeroSemestre, numeroBloque,
                            ubicacionesOptativasHistoricas, ubicacionesOptativasEnCurso)) {
                        continue;
                    }
                    UnidadDecisionInscripcionDTO unidadContextual = programa != null && programa.getIdPrograma() != null
                            ? unidadesPorPrograma.get(programa.getIdPrograma().longValue()) : null;
                    if (programa == null || programa.getCreditos() == null) {
                        continue;
                    }
                    Integer idPrograma = programa.getIdPrograma();
                    MallaAlumnoProgramaDTO estatus = idPrograma != null ? estatusPorPrograma.get(idPrograma) : null;
                    String claveContable = claveUnicaUd(programa);
                    resumen.registrarEtiqueta(claveContable, nombrePrograma);
                    boolean acreditada = esProgramaAprobadoResumen(estatus)
                            || clavesAcreditadasPrograma.contains(claveContable);
                    if (acreditada) {
                        resumen.registrarAcreditada(claveContable);
                    }
                    if (acreditada && esProgramaOpcional(programa.getTipo())) {
                        resumen.registrarOptativaAcreditada(claveContable);
                    }
                    boolean optativaOpcional = !acreditada && esProgramaOpcional(programa.getTipo())
                            && (optativasAprobadasPrograma >= 8 || esUnidadOpcionalLibreResumen(programa.getTipo(),
                                    unidadContextual, programa, numeroSemestre, numeroBloque, estatusPorPrograma,
                                    semestreEnCurso, ubicacionesOptativasHistoricas, ubicacionesOptativasEnCurso,
                                    nombrePrograma));
                    if (optativaOpcional) {
                        resumen.registrarOptativaOpcionalPendiente(claveContable);
                        continue;
                    }
                    resumen.registrarCreditos(claveContable, programa.getCreditos().intValue(), acreditada);
                    if (!acreditada) {
                        String tipo = normalizaTexto(programa.getTipo());
                        if (tipo.contains("oblig")) {
                            resumen.registrarObligatoriaPendiente(claveContable);
                        } else if (tipo.contains("optativa")) {
                            resumen.registrarOptativaPendiente(claveContable);
                        } else if (tipo.contains("electiva")) {
                            resumen.registrarElectivaPendiente(claveContable);
                        }
                    } else if (normalizaTexto(programa.getTipo()).contains("oblig")) {
                        resumen.registrarObligatoriaAcreditada(claveContable);
                    }
                }
            }
        }
        return resumen;
    }

    private int contarOptativasAprobadasPrograma(List<FichaDescProgramaDTO> programas,
            Map<Integer, MallaAlumnoProgramaDTO> estatusPorPrograma) {
        Set<String> optativasAcreditadas = new HashSet<String>();
        if (programas == null) {
            return 0;
        }
        for (FichaDescProgramaDTO programa : programas) {
            if (programa == null || !esProgramaOpcional(programa.getTipo()) || programa.getIdPrograma() == null) {
                continue;
            }
            if (esProgramaAprobadoResumen(estatusPorPrograma.get(programa.getIdPrograma()))) {
                String clave = StringUtils.trimToNull(programa.getCvePrograma());
                optativasAcreditadas.add(clave != null ? clave.toUpperCase(Locale.ROOT) : "ID:" + programa.getIdPrograma());
            }
        }
        return optativasAcreditadas.size();
    }

    private Set<String> obtenerClavesAcreditadasPrograma(List<FichaDescProgramaDTO> programas,
            Map<Integer, MallaAlumnoProgramaDTO> estatusPorPrograma) {
        Set<String> claves = new HashSet<String>();
        if (programas == null) {
            return claves;
        }
        for (FichaDescProgramaDTO programa : programas) {
            if (programa != null && programa.getIdPrograma() != null
                    && esProgramaAprobadoResumen(estatusPorPrograma.get(programa.getIdPrograma()))) {
                claves.add(claveUnicaUd(programa));
            }
        }
        return claves;
    }

    private String claveUnicaUd(FichaDescProgramaDTO programa) {
        String clave = programa != null ? StringUtils.trimToNull(programa.getCvePrograma()) : null;
        return clave != null ? clave.toUpperCase(Locale.ROOT)
                : "ID:" + (programa != null ? programa.getIdPrograma() : "SIN_ID");
    }

    private Map<Long, UnidadDecisionInscripcionDTO> construirUnidadesAsistentePorPrograma() {
        Map<Long, UnidadDecisionInscripcionDTO> unidadesPorPrograma = new HashMap<Long, UnidadDecisionInscripcionDTO>();
        if (contexto == null || ObjectUtils.isNullOrEmpty(contexto.getUnidades())) {
            return unidadesPorPrograma;
        }
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad != null && unidad.getUdId() != null) {
                unidadesPorPrograma.put(unidad.getUdId(), unidad);
            }
        }
        return unidadesPorPrograma;
    }

    private Integer resolverSemestreEnCursoResumen() {
        Integer semestreEnCurso = null;
        if (inscripcionPreviaMateriasService != null && idPersonaObjetivo != null) {
            List<InscripcionPreviaMateriasDTO> inscritas = inscripcionPreviaMateriasService.obtenerInscripcionPrevia(idPersonaObjetivo);
            if (!ObjectUtils.isNullOrEmpty(inscritas)) {
                int maxSemestre = 0;
                for (InscripcionPreviaMateriasDTO materia : inscritas) {
                    maxSemestre = Math.max(maxSemestre, parseNumero(materia.getSemestre(), 0));
                }
                if (maxSemestre > 0) {
                    semestreEnCurso = Integer.valueOf(maxSemestre);
                }
            }
        }
        if (inscripcionService != null && idPersonaObjetivo != null) {
            List<InscripcionMateriasCursadasDTO> materiasCursadas = inscripcionService.obtenerMateriasCursadas(idPersonaObjetivo);
            if (!ObjectUtils.isNullOrEmpty(materiasCursadas)) {
                int maxSemestreHistorico = 0;
                for (InscripcionMateriasCursadasDTO materia : materiasCursadas) {
                    maxSemestreHistorico = Math.max(maxSemestreHistorico, parseNumero(materia.getEstructura(), 0));
                }
                if (maxSemestreHistorico > 0
                        && (semestreEnCurso == null || maxSemestreHistorico > semestreEnCurso.intValue())) {
                    semestreEnCurso = Integer.valueOf(maxSemestreHistorico);
                }
            }
        }
        return semestreEnCurso;
    }

    private boolean esProgramaAprobadoResumen(MallaAlumnoProgramaDTO estatusDto) {
        if (estatusDto == null || estatusDto.getCalificacionFinal() == null) {
            return false;
        }
        Double calificacionFinal = estatusDto.getCalificacionFinal();
        if (Double.compare(calificacionFinal.doubleValue(), 666.0D) == 0) {
            return false;
        }
        double min = estatusDto.getCalificacionMinAprobatoria() != null
                ? estatusDto.getCalificacionMinAprobatoria().doubleValue() : 0d;
        return calificacionFinal.doubleValue() >= min;
    }

    private boolean esUnidadOpcionalLibreResumen(String tipoPrograma, UnidadDecisionInscripcionDTO unidadContextual,
            FichaDescProgramaDTO programa, int numeroSemestre, int numeroBloque,
            Map<Integer, MallaAlumnoProgramaDTO> estatusPorPrograma, Integer semestreEnCurso,
            Map<String, Set<String>> ubicacionesOptativasHistoricas, Map<String, Set<String>> ubicacionesOptativasEnCurso,
            String nombrePrograma) {
        if (unidadContextual != null) {
            String estatusPeriodo = StringUtils.trimToEmpty(unidadContextual.getEstatusPeriodo());
            if ("OPCIONAL".equalsIgnoreCase(estatusPeriodo) || "ALTERNATIVA".equalsIgnoreCase(estatusPeriodo)) {
                return true;
            }
            String tipoUd = normalizaTexto(unidadContextual.getTipoUd());
            if (tipoUd.contains("optativa") && tipoUd.contains("opcional")) {
                return true;
            }
        }
        String tipoNormalizado = normalizaTexto(tipoPrograma);
        if (tipoNormalizado.contains("optativa opcional")) {
            return true;
        }
        if (!esProgramaOpcional(tipoPrograma) || programa == null || programa.getIdPrograma() == null
                || semestreEnCurso == null || numeroSemestre > semestreEnCurso.intValue()) {
            return false;
        }
        int optativasAcreditadas = 0;
        List<FichaDescProgramaDTO> programasMismoBloque = obtenerProgramasMismoBloqueResumen(programa, nombrePrograma,
                numeroSemestre, numeroBloque, ubicacionesOptativasHistoricas, ubicacionesOptativasEnCurso);
        for (FichaDescProgramaDTO programaBloque : programasMismoBloque) {
            if (programaBloque == null || !esProgramaOpcional(programaBloque.getTipo()) || programaBloque.getIdPrograma() == null) {
                continue;
            }
            MallaAlumnoProgramaDTO estatus = estatusPorPrograma.get(programaBloque.getIdPrograma());
            if (esProgramaAprobadoResumen(estatus)) {
                optativasAcreditadas++;
            }
        }
        return optativasAcreditadas >= 2;
    }

    private List<FichaDescProgramaDTO> obtenerProgramasMismoBloqueResumen(FichaDescProgramaDTO programaObjetivo, String nombreProgramaObjetivo,
            int semestreObjetivo, int bloqueObjetivo, Map<String, Set<String>> ubicacionesOptativasHistoricas,
            Map<String, Set<String>> ubicacionesOptativasEnCurso) {
        List<FichaDescProgramaDTO> programas = new ArrayList<FichaDescProgramaDTO>();
        Long planId = resolverIdPlanV2();
        if (planId == null || fecServiceFacade == null) {
            return programas;
        }
        List<FichaDescProgramaDTO> programasPlanCompleto = fecServiceFacade.getFichaDescProgramaService()
                .buscarProgramasPorPlan(planId.intValue());
        if (ObjectUtils.isNullOrEmpty(programasPlanCompleto)) {
            return programas;
        }
        for (FichaDescProgramaDTO programa : programasPlanCompleto) {
            if (programa == null || programa.getEjeCapacitacion() == null) {
                continue;
            }
            if (programaObjetivo != null && programaObjetivo.getEjeCapacitacion() != null
                    && !programaObjetivo.getEjeCapacitacion().equals(programa.getEjeCapacitacion())) {
                continue;
            }
            String nombrePrograma = resolveNombrePrograma(programa);
            if (debeMostrarseProgramaResumen(programa, nombrePrograma, semestreObjetivo, bloqueObjetivo,
                    ubicacionesOptativasHistoricas, ubicacionesOptativasEnCurso)) {
                programas.add(programa);
            }
        }
        return programas;
    }

    private boolean debeMostrarseProgramaResumen(FichaDescProgramaDTO programa, String nombrePrograma,
            int numeroSemestre, int numeroBloque, Map<String, Set<String>> ubicacionesOptativasHistoricas,
            Map<String, Set<String>> ubicacionesOptativasEnCurso) {
        if (!esProgramaOpcional(programa != null ? programa.getTipo() : null)) {
            return true;
        }
        String ubicacionActual = construirClaveUbicacion(numeroSemestre, numeroBloque);
        Set<String> historicas = obtenerUbicacionesOptativas(ubicacionesOptativasHistoricas, programa, nombrePrograma);
        if (!historicas.isEmpty()) {
            return historicas.contains(ubicacionActual);
        }
        Set<String> enCurso = obtenerUbicacionesOptativas(ubicacionesOptativasEnCurso, programa, nombrePrograma);
        if (!enCurso.isEmpty()) {
            return enCurso.contains(ubicacionActual);
        }
        return true;
    }

    private boolean esProgramaOpcional(String tipoPrograma) {
        if (StringUtils.isBlank(tipoPrograma)) {
            return false;
        }
        String tipo = normalizaTexto(tipoPrograma);
        return tipo.contains("optativa") || tipo.contains("opcional");
    }

    private List<MallaCurricularDTO> filtraHijosPorTipo(MallaCurricularDTO padre, ObjetoCurricularEnum tipo) {
        List<MallaCurricularDTO> hijos = new ArrayList<MallaCurricularDTO>();
        if (ObjectUtils.isNull(padre) || ObjectUtils.isNullOrEmpty(padre.getLstHijosMallaCurr())) {
            return hijos;
        }
        for (MallaCurricularDTO hijo : padre.getLstHijosMallaCurr()) {
            if (ObjectUtils.isNotNull(hijo.getObjetoCurricular())
                    && tipo.getid().equals(hijo.getObjetoCurricular().getId())) {
                hijos.add(hijo);
            }
        }
        return hijos;
    }

    private String resolveNombrePrograma(FichaDescProgramaDTO programa) {
        if (ObjectUtils.isNull(programa)) {
            return "Programa";
        }
        if (StringUtils.isNotBlank(programa.getNombreTentativo())) {
            return programa.getNombreTentativo();
        }
        if (StringUtils.isNotBlank(programa.getIdentificadorFinal())) {
            return programa.getIdentificadorFinal();
        }
        if (StringUtils.isNotBlank(programa.getCvePrograma())) {
            return programa.getCvePrograma();
        }
        if (programa.getIdPrograma() != null) {
            return "Programa " + programa.getIdPrograma();
        }
        return "Programa sin nombre";
    }

    private int resolveNumeroSemestre(String nombre, int fallback) {
        return parseNumero(nombre, fallback);
    }

    private int resolveNumeroBloque(String nombre, int fallback) {
        return parseNumero(nombre, fallback);
    }

    private int parseNumero(String texto, int fallback) {
        if (StringUtils.isBlank(texto)) {
            return fallback;
        }
        String digits = texto.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private int extraerSemestreDeActa(String textoActa) {
        if (StringUtils.isBlank(textoActa)) {
            return 0;
        }
        String compacta = textoActa.toUpperCase().replaceAll("\\s+", "");
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("B(\\d+)S(\\d+)").matcher(compacta);
        if (matcher.find()) {
            return parseNumero(matcher.group(2), 0);
        }
        return 0;
    }

    private int extraerBloqueDeActa(String textoActa) {
        if (StringUtils.isBlank(textoActa)) {
            return 0;
        }
        String compacta = textoActa.toUpperCase().replaceAll("\\s+", "");
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("B(\\d+)S(\\d+)").matcher(compacta);
        if (matcher.find()) {
            return parseNumero(matcher.group(1), 0);
        }
        return 0;
    }

    private void registrarUbicacionOptativa(Map<String, Set<String>> ubicacionesPorClave, String clave,
            int semestre, int bloque) {
        if (ubicacionesPorClave == null || StringUtils.isBlank(clave) || semestre <= 0 || bloque <= 0) {
            return;
        }
        ubicacionesPorClave.computeIfAbsent(clave, key -> new HashSet<String>())
                .add(construirClaveUbicacion(semestre, bloque));
    }

    private Set<String> obtenerUbicacionesOptativas(Map<String, Set<String>> ubicacionesPorClave,
            FichaDescProgramaDTO programa, String nombrePrograma) {
        Set<String> ubicaciones = new HashSet<String>();
        for (String clave : construirClavesPrograma(programa, nombrePrograma)) {
            Set<String> registradas = ubicacionesPorClave.get(clave);
            if (!ObjectUtils.isNullOrEmpty(registradas)) {
                ubicaciones.addAll(registradas);
            }
        }
        return ubicaciones;
    }

    private Set<String> construirClavesPrograma(FichaDescProgramaDTO programa, String nombrePrograma) {
        Set<String> claves = new HashSet<String>();
        if (programa != null) {
            if (StringUtils.isNotBlank(programa.getIdentificadorFinal())) {
                claves.add(normalizaTexto(programa.getIdentificadorFinal()));
            }
            if (StringUtils.isNotBlank(programa.getCvePrograma())) {
                claves.add(normalizaTexto(programa.getCvePrograma()));
            }
        }
        if (StringUtils.isNotBlank(nombrePrograma)) {
            claves.add(normalizaTexto(nombrePrograma));
        }
        return claves;
    }

    private String construirClaveUbicacion(int semestre, int bloque) {
        return "S" + semestre + "B" + bloque;
    }

    private String limpiaAsignatura(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replaceAll("\\s*\\(.*?\\)\\s*", " ").trim();
    }

    public boolean isSeleccionValidada() {
        if (resultadoSimulacion != null && resultadoSimulacion.getValida() != null) {
            return Boolean.TRUE.equals(resultadoSimulacion.getValida());
        }
        return getTotalSeleccionadas() > 0 && getTotalSeleccionadas() <= getCargaMaximaPanel();
    }

    public String getMensajeEstadoValidacion() {
        if (resultadoSimulacion != null && resultadoSimulacion.getMensajeGeneral() != null) {
            return resultadoSimulacion.getMensajeGeneral();
        }
        return isSeleccionValidada() ? "Cumple reglas académicas" : "Revisar selección";
    }

    public String getNotaImportanteValidacion() {
        return "Si retiras una UD opcional, la carga estimada podría disminuir, pero se mantendrán las UD obligatorias requeridas.";
    }

    public boolean isMostrarNotasImportantesValidacion() {
        for (FilaAsistidaDTO fila : getFilasValidacion()) {
            if (esOptativaNoRequerida(fila)) {
                return true;
            }
        }
        return false;
    }

    public List<EstadoRevisionDTO> getEstadosRevisionGestor() {
        List<EstadoRevisionDTO> estados = new ArrayList<EstadoRevisionDTO>();
        estados.add(new EstadoRevisionDTO("Proceso activo", "OK", "ok"));
        estados.add(new EstadoRevisionDTO("Carga máxima", "OK", "ok"));
        estados.add(new EstadoRevisionDTO("Seriación", valor(contexto != null && contexto.getDiagnosticoActual() != null
                ? contexto.getDiagnosticoActual().getMateriasBloqueadasPorSeriacion() : null) > 0 ? "Revisar" : "OK",
                valor(contexto != null && contexto.getDiagnosticoActual() != null
                        ? contexto.getDiagnosticoActual().getMateriasBloqueadasPorSeriacion() : null) > 0 ? "revisar" : "ok"));
        estados.add(new EstadoRevisionDTO("Oferta vigente", getConteoFilasOfertadas() > 0 ? "OK" : "Revisar",
                getConteoFilasOfertadas() > 0 ? "ok" : "revisar"));
        estados.add(new EstadoRevisionDTO("Cupo / grupo", "Revisar", "revisar"));
        estados.add(new EstadoRevisionDTO("Cierre anual", Boolean.TRUE.equals(contexto != null ? contexto.getCierreAnualCumplido() : null) ? "OK" : "Revisar",
                Boolean.TRUE.equals(contexto != null ? contexto.getCierreAnualCumplido() : null) ? "ok" : "revisar"));
        return estados;
    }

    public List<FilaAsistidaDTO> getFilasValidacionGestor() {
        return getFilasValidacion().stream().limit(3).collect(Collectors.toList());
    }

    public String getResultadoRevisionGestor(FilaAsistidaDTO fila) {
        if (fila == null) {
            return "Revisar";
        }
        return Boolean.TRUE.equals(fila.getBloqueada()) ? "Revisar" : "Validada";
    }

    public String resultadoRevisionGestor(FilaAsistidaDTO fila) {
        return getResultadoRevisionGestor(fila);
    }

    public String getClaseResultadoRevisionGestor(FilaAsistidaDTO fila) {
        return "Validada".equals(getResultadoRevisionGestor(fila)) ? "estado-ok" : "estado-condicionada";
    }

    public String claseResultadoRevisionGestor(FilaAsistidaDTO fila) {
        return getClaseResultadoRevisionGestor(fila);
    }

    public List<DatoEscalamientoDTO> getDatosEscalamientoGestor() {
        List<DatoEscalamientoDTO> datos = new ArrayList<DatoEscalamientoDTO>();
        String estudiante = matriculaPersonaObjetivo != null ? matriculaPersonaObjetivo : "-";
        String periodo = contexto != null && contexto.getPeriodoActivo() != null ? contexto.getPeriodoActivo() : "-";
        datos.add(new DatoEscalamientoDTO("fa-user-o", "Estudiante", estudiante));
        datos.add(new DatoEscalamientoDTO("fa-book", "UD pendientes", String.valueOf(getConteoUdPendientesPanel())));
        datos.add(new DatoEscalamientoDTO("fa-clipboard", "Resultado", esPeriodoCursamiento() ? "Seguimiento activo" : "No acreditadas"));
        datos.add(new DatoEscalamientoDTO("fa-calendar-o", "Periodo", periodo));
        datos.add(new DatoEscalamientoDTO("fa-balance-scale", "Regla aplicada", obtenerCodigoReglaAplicada()));
        datos.add(new DatoEscalamientoDTO("fa-commenting-o", "Mensaje mostrado", obtenerResumenMensajeGestor()));
        return datos;
    }

    private String obtenerCodigoReglaAplicada() {
        if (contexto != null && contexto.getReglasActivas() != null && !contexto.getReglasActivas().isEmpty()) {
            return reglaActivaVisible(contexto.getReglasActivas().get(0));
        }
        return "Cupo y carga máxima";
    }

    private String obtenerResumenMensajeGestor() {
        return esPeriodoCursamiento()
                ? "Seguimiento por " + getConteoUdPendientesPanel() + " UD pendientes"
                : "Irregularidad por " + getConteoUdPendientesPanel() + " UD no acreditadas";
    }

    public boolean isSeleccionEditable(FilaAsistidaDTO fila) {
        return fila != null && !Boolean.TRUE.equals(fila.getSeleccionBloqueada()) && !esPeriodoCursamiento();
    }

    public boolean seleccionEditable(FilaAsistidaDTO fila) {
        return isSeleccionEditable(fila);
    }

    public String getObservacionValidacion(FilaAsistidaDTO fila) {
        if (fila == null) {
            return null;
        }
        if ("PENDIENTE_POR_SERIACION".equalsIgnoreCase(fila.getEstatusPeriodo())) {
            return detallePendientePorSeriacion(fila);
        }
        if (esTipoObligatorio(fila)) {
            if (fila.getEstatusHistorico() != null && fila.getEstatusHistorico().toUpperCase().contains("REPROB")) {
                return "Obligatoria por reprobar en periodo anterior.";
            }
            if (fila.getEstatusHistorico() != null && fila.getEstatusHistorico().toUpperCase().contains("NO")) {
                return "Obligatoria por no cursada.";
            }
            return "Obligatoria por plan de estudios.";
        }
        if (esUnidadOpcionalLibre(fila)) {
            return vistaGestor ? "Optativa opcional; el estudiante puede cursarla para ampliar su trayectoria académica."
                    : "Optativa opcional; puedes cursarla para ampliar tu trayectoria académica.";
        }
        return "Optativa del área de formación.";
    }

    private boolean esTipoObligatorio(FilaAsistidaDTO fila) {
        return fila != null && normalizaTexto(fila.getTipo()).contains("oblig");
    }

    public String observacionValidacion(FilaAsistidaDTO fila) {
        return getObservacionValidacion(fila);
    }

    private static class AntecedenteRecursamientoDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        private final FilaAsistidaDTO fila;
        private final String estado;
        private final EventoConstanciaDTO ultimoEvento;
        private final Integer recursamientos;

        AntecedenteRecursamientoDTO(FilaAsistidaDTO fila, String estado, EventoConstanciaDTO ultimoEvento,
                Integer recursamientos) {
            this.fila = fila;
            this.estado = estado;
            this.ultimoEvento = ultimoEvento;
            this.recursamientos = recursamientos;
        }

        FilaAsistidaDTO getFila() {
            return fila;
        }

        String getEstado() {
            return estado;
        }

        EventoConstanciaDTO getUltimoEvento() {
            return ultimoEvento;
        }

        Integer getRecursamientos() {
            return recursamientos;
        }
    }

    private static class OportunidadAcreditacionDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        private final FilaAsistidaDTO fila;
        private final int oportunidadesUtilizadas;
        private final boolean enCurso;

        OportunidadAcreditacionDTO(FilaAsistidaDTO fila, int oportunidadesUtilizadas, boolean enCurso) {
            this.fila = fila;
            this.oportunidadesUtilizadas = oportunidadesUtilizadas;
            this.enCurso = enCurso;
        }

        FilaAsistidaDTO getFila() {
            return fila;
        }

        int getOportunidadesUtilizadas() {
            return oportunidadesUtilizadas;
        }

        boolean isEnCurso() {
            return enCurso;
        }
    }

    public static class SemestreAsistidoDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        private Integer numero;
        private String titulo;
        private List<FilaAsistidaDTO> filas;

        public Integer getNumero() {
            return numero;
        }

        public void setNumero(Integer numero) {
            this.numero = numero;
        }

        public String getTitulo() {
            return titulo;
        }

        public void setTitulo(String titulo) {
            this.titulo = titulo;
        }

        public List<FilaAsistidaDTO> getFilas() {
            return filas;
        }

        public void setFilas(List<FilaAsistidaDTO> filas) {
            this.filas = filas;
        }
    }

    /** Control de presentación de una hipótesis; no representa un resultado escolar registrado. */
    public static class ExpectativaUnidadDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long udId;
        private String clave;
        private String nombre;
        private String tipo;
        private Boolean acredita;

        public Long getUdId() { return udId; }
        public void setUdId(Long udId) { this.udId = udId; }
        public String getClave() { return clave; }
        public void setClave(String clave) { this.clave = clave; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getTipo() { return tipo; }
        public void setTipo(String tipo) { this.tipo = tipo; }
        public Boolean getAcredita() { return acredita; }
        public void setAcredita(Boolean acredita) { this.acredita = acredita; }
    }

    /** Texto de presentación del resultado del Simulador; no altera sus motivos internos. */
    public static class ResumenResultadoSimulacionDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String titulo;
        private final String descripcion;
        private final String claves;
        private final boolean revision;

        ResumenResultadoSimulacionDTO(String titulo, String claves, boolean revision) {
            this(titulo, null, revision, claves);
        }

        ResumenResultadoSimulacionDTO(String titulo, String descripcion, boolean revision, String claves) {
            this.titulo = titulo;
            this.descripcion = descripcion;
            this.claves = claves;
            this.revision = revision;
        }

        public String getTitulo() { return titulo; }
        public String getDescripcion() { return descripcion; }
        public String getClaves() { return claves; }
        public boolean isRevision() { return revision; }
        public String getTextoVisible() {
            if (StringUtils.isBlank(descripcion)) return claves + ".";
            if (StringUtils.isBlank(claves)) return descripcion + ".";
            return descripcion + " (" + claves + ").";
        }
    }

    public static class FilaAsistidaDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        private Integer semestre;
        private Integer bloque;
        private String etiquetaBloque;
        private Long udId;
        private String asignatura;
        private String tipo;
        private String clave;
        private Integer creditos;
        private String estatusHistorico;
        private String periodoReferencia;
        private String inicioBaja;
        private String finBaja;
        private String clavesBajaTemporal;
        private String acreditacionActualBajaParcial;
        private String estatusPeriodo;
        private String prioridad;
        private String motivoPrincipal;
        private String accionSugerida;
        private String riesgoSiNoSeInscribe;
        private Boolean ofertada;
        private Boolean bloqueada;
        private Boolean seleccionable;
        private Boolean prioritaria;
        private Boolean recomendada;
        private Boolean seleccionBloqueada;
        private Boolean bloqueadaPorQuinto;
        private Boolean preseleccionada;
        private Integer ordenPreseleccion;
        private Boolean desmarcable;
        private List<MotivoVisualDTO> motivos;
        private Boolean seleccionada;
        private Boolean detalleVisible;
        private EstadoSeriacionUnidadDTO estadoSeriacion = EstadoSeriacionUnidadDTO.SIN_SERIACION;
        private Long antecedenteUdId;
        private String antecedenteClave;
        private String antecedenteNombre;

        public FilaAsistidaDTO() {
            this.motivos = new ArrayList<MotivoVisualDTO>();
            this.seleccionada = Boolean.FALSE;
            this.seleccionBloqueada = Boolean.FALSE;
            this.bloqueadaPorQuinto = Boolean.FALSE;
            this.preseleccionada = Boolean.FALSE;
            this.desmarcable = Boolean.TRUE;
            this.detalleVisible = Boolean.FALSE;
        }

        public Integer getSemestre() {
            return semestre;
        }

        public void setSemestre(Integer semestre) {
            this.semestre = semestre;
        }

        public Integer getBloque() {
            return bloque;
        }

        public void setBloque(Integer bloque) {
            this.bloque = bloque;
        }

        public String getEtiquetaBloque() {
            return etiquetaBloque;
        }

        public void setEtiquetaBloque(String etiquetaBloque) {
            this.etiquetaBloque = etiquetaBloque;
        }

        public Long getUdId() {
            return udId;
        }

        public void setUdId(Long udId) {
            this.udId = udId;
        }

        public String getAsignatura() {
            return asignatura;
        }

        public void setAsignatura(String asignatura) {
            this.asignatura = asignatura;
        }

        public String getClave() {
            return clave;
        }

        public void setClave(String clave) {
            this.clave = clave;
        }

        public String getTipo() {
            return tipo;
        }

        public void setTipo(String tipo) {
            this.tipo = tipo;
        }

        public Integer getCreditos() {
            return creditos;
        }

        public void setCreditos(Integer creditos) {
            this.creditos = creditos;
        }

        public String getEstatusHistorico() {
            return estatusHistorico;
        }

        public void setEstatusHistorico(String estatusHistorico) {
            this.estatusHistorico = estatusHistorico;
        }

        public String getPeriodoReferencia() {
            return periodoReferencia;
        }

        public void setPeriodoReferencia(String periodoReferencia) {
            this.periodoReferencia = periodoReferencia;
        }

        public String getInicioBaja() {
            return inicioBaja;
        }

        public void setInicioBaja(String inicioBaja) {
            this.inicioBaja = inicioBaja;
        }

        public String getFinBaja() {
            return finBaja;
        }

        public void setFinBaja(String finBaja) {
            this.finBaja = finBaja;
        }

        public String getClavesBajaTemporal() {
            return clavesBajaTemporal;
        }

        public void setClavesBajaTemporal(String clavesBajaTemporal) {
            this.clavesBajaTemporal = clavesBajaTemporal;
        }

        public String getAcreditacionActualBajaParcial() {
            return acreditacionActualBajaParcial;
        }

        public void setAcreditacionActualBajaParcial(String acreditacionActualBajaParcial) {
            this.acreditacionActualBajaParcial = acreditacionActualBajaParcial;
        }

        public String getEstatusPeriodo() {
            return estatusPeriodo;
        }

        public void setEstatusPeriodo(String estatusPeriodo) {
            this.estatusPeriodo = estatusPeriodo;
        }

        public String getPrioridad() {
            return prioridad;
        }

        public void setPrioridad(String prioridad) {
            this.prioridad = prioridad;
        }

        public String getMotivoPrincipal() {
            return motivoPrincipal;
        }

        public void setMotivoPrincipal(String motivoPrincipal) {
            this.motivoPrincipal = motivoPrincipal;
        }

        public String getAccionSugerida() {
            return accionSugerida;
        }

        public void setAccionSugerida(String accionSugerida) {
            this.accionSugerida = accionSugerida;
        }

        public String getRiesgoSiNoSeInscribe() {
            return riesgoSiNoSeInscribe;
        }

        public void setRiesgoSiNoSeInscribe(String riesgoSiNoSeInscribe) {
            this.riesgoSiNoSeInscribe = riesgoSiNoSeInscribe;
        }

        public Boolean getOfertada() {
            return ofertada;
        }

        public void setOfertada(Boolean ofertada) {
            this.ofertada = ofertada;
        }

        public Boolean getBloqueada() {
            return bloqueada;
        }

        public void setBloqueada(Boolean bloqueada) {
            this.bloqueada = bloqueada;
        }

        public Boolean getSeleccionable() {
            return seleccionable;
        }

        public void setSeleccionable(Boolean seleccionable) {
            this.seleccionable = seleccionable;
        }

        public Boolean getPrioritaria() {
            return prioritaria;
        }

        public void setPrioritaria(Boolean prioritaria) {
            this.prioritaria = prioritaria;
        }

        public Boolean getRecomendada() {
            return recomendada;
        }

        public void setRecomendada(Boolean recomendada) {
            this.recomendada = recomendada;
        }

        public Boolean getSeleccionBloqueada() {
            return seleccionBloqueada;
        }

        public void setSeleccionBloqueada(Boolean seleccionBloqueada) {
            this.seleccionBloqueada = seleccionBloqueada;
        }

        public Boolean getBloqueadaPorQuinto() { return bloqueadaPorQuinto; }
        public void setBloqueadaPorQuinto(Boolean valor) { bloqueadaPorQuinto = valor; }

        public Boolean getPreseleccionada() { return preseleccionada; }
        public void setPreseleccionada(Boolean valor) { preseleccionada = valor; }
        public Integer getOrdenPreseleccion() { return ordenPreseleccion; }
        public void setOrdenPreseleccion(Integer valor) { ordenPreseleccion = valor; }
        public Boolean getDesmarcable() { return desmarcable; }
        public void setDesmarcable(Boolean valor) { desmarcable = valor; }

        public List<MotivoVisualDTO> getMotivos() {
            return motivos;
        }

        public void setMotivos(List<MotivoVisualDTO> motivos) {
            this.motivos = motivos;
        }

        public Boolean getSeleccionada() {
            return seleccionada;
        }

        public void setSeleccionada(Boolean seleccionada) {
            this.seleccionada = seleccionada;
        }

        public Boolean getDetalleVisible() {
            return detalleVisible;
        }

        public void setDetalleVisible(Boolean detalleVisible) {
            this.detalleVisible = detalleVisible;
        }

        public EstadoSeriacionUnidadDTO getEstadoSeriacion() { return estadoSeriacion; }
        public void setEstadoSeriacion(EstadoSeriacionUnidadDTO estadoSeriacion) {
            this.estadoSeriacion = estadoSeriacion == null ? EstadoSeriacionUnidadDTO.SIN_SERIACION : estadoSeriacion;
        }
        public Long getAntecedenteUdId() { return antecedenteUdId; }
        public void setAntecedenteUdId(Long antecedenteUdId) { this.antecedenteUdId = antecedenteUdId; }
        public String getAntecedenteClave() { return antecedenteClave; }
        public void setAntecedenteClave(String antecedenteClave) { this.antecedenteClave = antecedenteClave; }
        public String getAntecedenteNombre() { return antecedenteNombre; }
        public void setAntecedenteNombre(String antecedenteNombre) { this.antecedenteNombre = antecedenteNombre; }
    }

    public static class MotivoVisualDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        private String codigo;
        private String severidad;
        private String mensajeCorto;
        private String mensajeDetallado;
        private String accionSugerida;
        private Boolean bloqueante;

        public String getCodigo() {
            return codigo;
        }

        public void setCodigo(String codigo) {
            this.codigo = codigo;
        }

        public String getSeveridad() {
            return severidad;
        }

        public void setSeveridad(String severidad) {
            this.severidad = severidad;
        }

        public String getMensajeCorto() {
            return mensajeCorto;
        }

        public void setMensajeCorto(String mensajeCorto) {
            this.mensajeCorto = mensajeCorto;
        }

        public String getMensajeDetallado() {
            return mensajeDetallado;
        }

        public void setMensajeDetallado(String mensajeDetallado) {
            this.mensajeDetallado = mensajeDetallado;
        }

        public String getAccionSugerida() {
            return accionSugerida;
        }

        public void setAccionSugerida(String accionSugerida) {
            this.accionSugerida = accionSugerida;
        }

        public Boolean getBloqueante() {
            return bloqueante;
        }

        public void setBloqueante(Boolean bloqueante) {
            this.bloqueante = bloqueante;
        }
    }

    public static class EstadoRevisionDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        private String etiqueta;
        private String valor;
        private String tipo;

        public EstadoRevisionDTO(String etiqueta, String valor, String tipo) {
            this.etiqueta = etiqueta;
            this.valor = valor;
            this.tipo = tipo;
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        public String getValor() {
            return valor;
        }

        public String getTipo() {
            return tipo;
        }
    }

    public static class DatoEscalamientoDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        private String icono;
        private String etiqueta;
        private String valor;

        public DatoEscalamientoDTO(String icono, String etiqueta, String valor) {
            this.icono = icono;
            this.etiqueta = etiqueta;
            this.valor = valor;
        }

        public String getIcono() {
            return icono;
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        public String getValor() {
            return valor;
        }
    }

	static class CreditosResumenMallaDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        private int requeridos;
        private int aprobados;
        private int obligatoriasPendientes;
        private int optativasPendientes;
        private int optativasOpcionalesPendientes;
        private int electivasPendientes;
        private final Set<String> clavesObligatoriasPendientes = new HashSet<String>();
        private final Set<String> clavesAcreditadas = new HashSet<String>();
        private final Set<String> clavesObligatoriasAcreditadas = new HashSet<String>();
        private final Set<String> clavesOptativasPendientes = new HashSet<String>();
        private final Set<String> clavesOptativasAcreditadas = new HashSet<String>();
        private final Set<String> clavesOptativasOpcionalesPendientes = new HashSet<String>();
        private final Set<String> clavesElectivasPendientes = new HashSet<String>();
        private final Set<String> clavesConCreditosContabilizados = new HashSet<String>();
        private final Set<String> clavesUnidadesPlan = new HashSet<String>();
        private final Set<String> clavesObligatoriasPlan = new HashSet<String>();
        private final Set<String> clavesOptativasPlan = new HashSet<String>();
        private final Map<String, String> etiquetasPorClave = new HashMap<String, String>();

        public int getRequeridos() {
            return requeridos;
        }

        public int getAprobados() {
            return aprobados;
        }

        public void registrarUnidadPlan(String clave, String tipo, String nombre) {
            if (clave == null || !clavesUnidadesPlan.add(clave)) {
                return;
            }
            registrarEtiqueta(clave, nombre);
            String tipoNormalizado = Normalizer.normalize(StringUtils.defaultString(tipo), Normalizer.Form.NFD)
                    .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
            if (tipoNormalizado.contains("oblig")) {
                clavesObligatoriasPlan.add(clave);
            } else if (tipoNormalizado.contains("optativa")) {
                clavesOptativasPlan.add(clave);
            }
        }

        public int getTotalUnidadesPlan() { return clavesUnidadesPlan.size(); }
        public int getTotalObligatoriasPlan() { return clavesObligatoriasPlan.size(); }
        public int getTotalOptativasPlan() { return clavesOptativasPlan.size(); }

        public void registrarCreditos(String clave, int creditos, boolean acreditada) {
            if (clavesConCreditosContabilizados.add(clave)) {
                requeridos += creditos;
                if (acreditada) {
                    aprobados += creditos;
                }
            }
        }

        public int getObligatoriasPendientes() { return clavesObligatoriasPendientes.size(); }
        public void registrarEtiqueta(String clave, String nombre) {
            if (clave != null && !etiquetasPorClave.containsKey(clave)) {
                etiquetasPorClave.put(clave, StringUtils.defaultIfBlank(nombre, "Sin nombre"));
            }
        }
        public void registrarObligatoriaPendiente(String clave) { clavesObligatoriasPendientes.add(clave); }
        public int getAcreditadas() { return clavesAcreditadas.size(); }
        public void registrarAcreditada(String clave) { clavesAcreditadas.add(clave); }
        public int getObligatoriasAcreditadas() { return clavesObligatoriasAcreditadas.size(); }
        public void registrarObligatoriaAcreditada(String clave) { clavesObligatoriasAcreditadas.add(clave); }
        public int getOptativasPendientes() { return clavesOptativasPendientes.size(); }
        public void registrarOptativaPendiente(String clave) { clavesOptativasPendientes.add(clave); }
        public int getOptativasAcreditadas() { return clavesOptativasAcreditadas.size(); }
        public void registrarOptativaAcreditada(String clave) { clavesOptativasAcreditadas.add(clave); }
        public int getOptativasOpcionalesPendientes() { return clavesOptativasOpcionalesPendientes.size(); }
        public void registrarOptativaOpcionalPendiente(String clave) { clavesOptativasOpcionalesPendientes.add(clave); }
        public int getElectivasPendientes() { return clavesElectivasPendientes.size(); }
        public void registrarElectivaPendiente(String clave) { clavesElectivasPendientes.add(clave); }

        public String getDetalleAcreditadas() { return detalleClaves(clavesAcreditadas); }
        public String getDetalleObligatoriasAcreditadas() { return detalleClaves(clavesObligatoriasAcreditadas); }

        public String getDetalleOptativasAcreditadas(int inicio, int limite) {
            List<String> claves = new ArrayList<String>(clavesOptativasAcreditadas);
            Collections.sort(claves);
            int desde = Math.min(Math.max(0, inicio), claves.size());
            int hasta = limite == Integer.MAX_VALUE ? claves.size()
                    : Math.min(claves.size(), desde + Math.max(0, limite));
            return detalleClaves(claves.subList(desde, hasta));
        }

        private String detalleClaves(Iterable<String> claves) {
            List<String> ordenadas = new ArrayList<String>();
            for (String clave : claves) {
                if (clave != null) {
                    ordenadas.add(clave);
                }
            }
            Collections.sort(ordenadas);
            if (ordenadas.isEmpty()) {
                return "Sin UD relacionadas.";
            }
            StringBuilder detalle = new StringBuilder();
            for (String clave : ordenadas) {
                if (detalle.length() > 0) {
                    detalle.append('\n');
                }
                detalle.append(clave).append(" - ")
                        .append(StringUtils.defaultIfBlank(etiquetasPorClave.get(clave), "Sin nombre"));
            }
            return detalle.toString();
        }
    }
}
