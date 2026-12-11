package mx.gob.sedesol.basegestor.service.impl.gestionescolar;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.lang3.StringUtils;

import mx.gob.sedesol.basegestor.commons.constantes.ConstantesGestor;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoFuenteConsultaAsistente;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MetadatosConsultaAsistenteDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.CreditosTotalesPlanDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.DiagnosticoAcademicoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoAcademicoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoSeriacionUnidadDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionBajasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasCursadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasReprobadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.IntentosAsignaturasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.LimitesCargaAcademicaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.OportunidadAcademicaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.PendientesPlanDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ProyeccionSiguientePeriodoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.RelacionSeriacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.RiesgoAcademicoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.TrayectoriaPermanenciaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ConfiguracionEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CausaPendienteUnidadV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoUnidadCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.UnidadEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.inscripcion.InscripcionPreviaMateriasDTO;
import mx.gob.sedesol.basegestor.commons.dto.planesyprogramas.FichaDescProgramaDTO;
import mx.gob.sedesol.basegestor.commons.dto.planesyprogramas.MallaCurricularDTO;
import mx.gob.sedesol.basegestor.commons.utils.InscripcionException;
import mx.gob.sedesol.basegestor.commons.utils.InscripcionUtils;
import mx.gob.sedesol.basegestor.commons.utils.ObjetoCurricularEnum;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionCargaNuevoIngresoDTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.AsistenteInscripcionService;
import mx.gob.sedesol.basegestor.service.gestionescolar.InscripcionFacade;
import mx.gob.sedesol.basegestor.service.gestionescolar.InscripcionService;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ConfiguracionEvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ContextoEvaluacionCurricularV2Adapter;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.EvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.TrazabilidadEvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.VerificadorEsquemaTrazabilidadCurricularV2;
import mx.gob.sedesol.basegestor.service.inscripcion.InscripcionPreviaMateriasService;
import mx.gob.sedesol.basegestor.service.planesyprogramas.FichaDescProgramaService;
import mx.gob.sedesol.basegestor.service.planesyprogramas.MallaCurricularService;

@Service("asistenteInscripcionServiceImpl")
@Transactional(readOnly = true)
public class AsistenteInscripcionServiceImpl implements AsistenteInscripcionService {

    private static final double PROMEDIO_MINIMO_MAESTRIA = 8.0D;
    private static final double PROMEDIO_MINIMO_BECA = 8.5D;
    private static final double CALIFICACION_NO_PRESENTADA = 666.0D;
    private static final int DURACION_NOMINAL_LICENCIATURA_SEMESTRES = 8;
    private static final int DURACION_NOMINAL_LICENCIATURA_ANIOS = 4;
    private static final int PLAZO_MAXIMO_LICENCIATURA_SEMESTRES = 16;
    private static final int PLAZO_MAXIMO_LICENCIATURA_ANIOS = 8;

    @Autowired
    private InscripcionFacade inscripcionFacade;

    @Autowired
    private InscripcionService inscripcionService;

    @Autowired
    private FichaDescProgramaService fichaDescProgramaService;

    @Autowired
    private InscripcionPreviaMateriasService inscripcionPreviaMateriasService;

    @Autowired
    private MallaCurricularService mallaCurricularService;

    @Autowired
    private ConfiguracionEvaluacionCurricularV2Service configuracionEvaluacionCurricularV2Service;

    @Autowired
    private ContextoEvaluacionCurricularV2Adapter contextoEvaluacionCurricularV2Adapter;

    @Autowired
    private EvaluacionCurricularV2Service evaluacionCurricularV2Service;

    @Autowired
    private TrazabilidadEvaluacionCurricularV2Service trazabilidadEvaluacionCurricularV2Service;

    @Autowired(required = false)
    private VerificadorEsquemaTrazabilidadCurricularV2 verificadorEsquemaTrazabilidadCurricularV2;

    @Override
    public AsistenteInscripcionContextoDTO obtenerContextoAsistido(Long idPersona) throws InscripcionException {
        InscripcionContextoDTO contextoBase = inscripcionFacade.obtenerContextoInscripcionConsulta(idPersona);
        Map<Long, FichaDescProgramaDTO> programasPlan = construirProgramasPlan(contextoBase);
        List<InscripcionPreviaMateriasDTO> materiasEnCurso = obtenerMateriasEnCurso(idPersona);
        Map<Long, UbicacionCurricular> ubicacionesPlan = construirUbicacionesPlan(contextoBase, programasPlan);
        CoberturaCurricularInfo cobertura = construirCoberturaCurricular(programasPlan, contextoBase, materiasEnCurso);

        AsistenteInscripcionContextoDTO dto = new AsistenteInscripcionContextoDTO();
        dto.setContextoBase(contextoBase);
        dto.setIdProcesoInscripcion(resolverIdProcesoInscripcion(contextoBase));
        dto.setInscripcionVigente(Boolean.valueOf(tieneInscripcionVigente(materiasEnCurso)));
        dto.setOfertaVigenteReal(Boolean.valueOf(tieneOfertaVigenteReal(contextoBase)));
        cargarIntentosReprobadosPorUd(dto, idPersona);
        dto.setEstadoOperativoSimulador(resolverEstadoOperativoSimulador(contextoBase,
                Boolean.TRUE.equals(dto.getInscripcionVigente()),
                Boolean.TRUE.equals(dto.getOfertaVigenteReal())));
        dto.setModoProyeccion(Boolean.TRUE.equals(dto.getInscripcionVigente()) ? "UNIVERSO_CURRICULAR" : "OFERTA_VIGENTE");

        mapearResumenPeriodo(dto, contextoBase);
        dto.setTrayectoriaPermanencia(construirTrayectoriaPermanencia(idPersona, contextoBase,
                dto.getPeriodoActivo()));
        dto.setPeriodosTrayectoriaV2(inscripcionService.obtenerPeriodosTrayectoriaV2(idPersona,
                contextoBase.getInscripcionPersona().getIdPlan()));
        dto.setHistorialIntentosV2(inscripcionService.obtenerIntentosCurricularesV2(idPersona,
                contextoBase.getInscripcionPersona().getIdPlan()));
        dto.setImpedimentosAvanceV2(inscripcionService.obtenerImpedimentosAvanceV2(idPersona,
                contextoBase.getInscripcionPersona().getIdPlan()));
        dto.setPromedioPronosticado(calcularPromedioPronosticado(contextoBase));
        mapearPendientesYReglas(dto, contextoBase);
        mapearUnidades(dto, contextoBase, programasPlan, cobertura, materiasEnCurso, ubicacionesPlan);
        dto.setPendientesPlan(construirPendientesPlan(dto, contextoBase, programasPlan, cobertura,
                ubicacionesPlan, materiasEnCurso));
        dto.setDiagnosticoActual(construirDiagnosticoActual(dto, contextoBase, materiasEnCurso, programasPlan,
                cobertura));
        dto.setRiesgos(construirRiesgos(dto, contextoBase));
        dto.setProyeccionSiguientePeriodo(
                construirProyeccionSiguientePeriodo(dto, materiasEnCurso, contextoBase, programasPlan, ubicacionesPlan));
        dto.setOportunidades(construirOportunidades(dto));
        dto.setEscenarios(construirEscenarios(dto));
        dto.setMetadatosConsulta(construirMetadatosConsulta(dto, contextoBase));
        dto.setAuditoriaDecisionId(null);

        return dto;
    }

    /** Fuente de lectura por UD; un intento no se convierte en una nueva UD. */
    private void cargarIntentosReprobadosPorUd(AsistenteInscripcionContextoDTO contexto, Long idPersona) {
        Map<Long, Long> intentosPorUd = new HashMap<Long, Long>();
        if (contexto == null || idPersona == null) return;
        try {
            List<IntentosAsignaturasDTO> intentos = inscripcionService.consultarIntentosAsignaturas(String.valueOf(idPersona));
            intentosPorUd.putAll(mapearIntentosReprobadosPorUd(intentos));
            contexto.setIntentosReprobadosDisponibles(Boolean.TRUE);
        } catch (RuntimeException ex) {
            contexto.setIntentosReprobadosDisponibles(Boolean.FALSE);
        }
        contexto.setIntentosReprobadosPorUd(intentosPorUd);
    }

    static Map<Long, Long> mapearIntentosReprobadosPorUd(List<IntentosAsignaturasDTO> intentos) {
        Map<Long, Long> resultado = new HashMap<Long, Long>();
        if (intentos == null) return resultado;
        for (IntentosAsignaturasDTO intento : intentos) {
            if (intento == null || intento.getIdPrograma() == null || intento.getIntentosReprobados() == null) continue;
            resultado.put(intento.getIdPrograma(), intento.getIntentosReprobados());
        }
        return resultado;
    }

    /** Construye el corte y la disponibilidad sin convertir ausencia de datos en un resultado académico. */
    private MetadatosConsultaAsistenteDTO construirMetadatosConsulta(AsistenteInscripcionContextoDTO contexto,
            InscripcionContextoDTO contextoBase) {
        MetadatosConsultaAsistenteDTO metadatos = new MetadatosConsultaAsistenteDTO();
        metadatos.setPeriodoActual(contexto.getPeriodoActivo());
        if (contexto.getTrayectoriaPermanencia() != null) {
            metadatos.setFechaCorteTrayectoria(contexto.getTrayectoriaPermanencia().getFechaCorte());
            metadatos.setEstadoTrayectoria(Boolean.TRUE.equals(contexto.getTrayectoriaPermanencia().getDeterminable())
                    && contexto.getTrayectoriaPermanencia().getMensajeRevision() == null
                            ? EstadoFuenteConsultaAsistente.DISPONIBLE
                            : EstadoFuenteConsultaAsistente.PARCIAL);
        }
        boolean expedienteDisponible = contextoBase != null && contextoBase.getEstadoAcademico() != null;
        metadatos.setEstadoExpediente(estadoExpediente(expedienteDisponible));
        if (!expedienteDisponible) metadatos.getCamposPendientes().add("Expediente académico");
        // Una oferta inexistente es un dato válido; sólo el valor ausente deja la fuente incompleta.
        if (contexto.getOfertaVigenteReal() == null) {
            metadatos.setEstadoOferta(EstadoFuenteConsultaAsistente.PARCIAL);
            metadatos.getCamposPendientes().add("Oferta vigente");
        } else {
            metadatos.setEstadoOferta(estadoOferta(contexto.getOfertaVigenteReal()));
        }
        if (!Boolean.TRUE.equals(contexto.getIntentosReprobadosDisponibles())) {
            metadatos.getCamposPendientes().add("Oportunidades de acreditación por UD");
        }
        try {
            ConfiguracionEvaluacionCurricularV2DTO configuracion = configuracionEvaluacionCurricularV2Service
                    .obtenerConfiguracion();
            if (configuracion != null) metadatos.setVersionReglas(configuracion.getVersionReglas());
        } catch (RuntimeException ex) {
            metadatos.getCamposPendientes().add("Configuración normativa");
        }
        return metadatos;
    }

    static EstadoFuenteConsultaAsistente estadoExpediente(boolean disponible) {
        return disponible ? EstadoFuenteConsultaAsistente.DISPONIBLE : EstadoFuenteConsultaAsistente.PARCIAL;
    }

    /** Una consulta de oferta sin UD vigentes es VACIO, no una fuente parcial. */
    static EstadoFuenteConsultaAsistente estadoOferta(Boolean ofertaVigente) {
        if (ofertaVigente == null) return EstadoFuenteConsultaAsistente.PARCIAL;
        return ofertaVigente.booleanValue() ? EstadoFuenteConsultaAsistente.DISPONIBLE
                : EstadoFuenteConsultaAsistente.VACIO;
    }

    private TrayectoriaPermanenciaDTO construirTrayectoriaPermanencia(Long idPersona, InscripcionContextoDTO contextoBase,
            String periodoActivo) {
        Long idPlan = contextoBase != null && contextoBase.getInscripcionPersona() != null
                ? contextoBase.getInscripcionPersona().getIdPlan() : null;
        TrayectoriaPermanenciaDTO trayectoria = inscripcionService.obtenerTrayectoriaPermanencia(idPersona, idPlan, new Date());
        boolean corteRespaldadoPorPeriodoActivo = completarPeriodoCorteConPeriodoActivo(trayectoria, periodoActivo);
        TrayectoriaPermanenciaDTO resultado = completarIndicadoresTrayectoria(trayectoria);
        if (corteRespaldadoPorPeriodoActivo) {
            resultado.setMensajeRevision("La línea de tiempo usa el periodo activo identificado para la consulta; "
                    + "falta confirmar el calendario académico de ese periodo.");
        }
        return resultado;
    }

    /**
     * Cuando la oferta ya identifica el periodo vigente pero aún no hay eventos
     * académicos cargados para él, preserva la secuencia calendario sin asumir
     * participación, actas ni cierre del periodo.
     */
    static boolean completarPeriodoCorteConPeriodoActivo(TrayectoriaPermanenciaDTO trayectoria, String periodoActivo) {
        if (trayectoria == null || !esPeriodoAcademico(periodoActivo)
                || !esPeriodoAcademico(trayectoria.getPeriodoPrimeraInscripcion())
                || (trayectoria.getPeriodoCorte() != null && !trayectoria.getPeriodoCorte().trim().isEmpty())) {
            return false;
        }
        int primerIndice = indicePeriodoAcademico(trayectoria.getPeriodoPrimeraInscripcion());
        int corteIndice = indicePeriodoAcademico(periodoActivo);
        if (corteIndice < primerIndice) return false;
        trayectoria.setPeriodoCorte(periodoActivo);
        trayectoria.setPeriodosAcademicosTranscurridos(Integer.valueOf(corteIndice - primerIndice + 1));
        return true;
    }

    private static boolean esPeriodoAcademico(String periodo) {
        return periodo != null && periodo.matches("\\d{4}-[12]");
    }

    private static int indicePeriodoAcademico(String periodo) {
        String[] partes = periodo.split("-");
        return Integer.parseInt(partes[0]) * 2 + Integer.parseInt(partes[1]) - 1;
    }

    /**
     * Art. 35 y 48: duración nominal de ocho semestres y plazo ordinario de
     * ocho años. Los semestres son indicadores organizativos; el plazo se
     * calcula con tiempo calendario desde la inscripción efectiva validada.
     */
    static TrayectoriaPermanenciaDTO completarIndicadoresTrayectoria(TrayectoriaPermanenciaDTO trayectoria) {
        TrayectoriaPermanenciaDTO resultado = trayectoria == null ? new TrayectoriaPermanenciaDTO() : trayectoria;
        resultado.setDuracionNominalSemestres(Integer.valueOf(DURACION_NOMINAL_LICENCIATURA_SEMESTRES));
        resultado.setDuracionNominalAnios(Integer.valueOf(DURACION_NOMINAL_LICENCIATURA_ANIOS));
        resultado.setPlazoMaximoSemestres(Integer.valueOf(PLAZO_MAXIMO_LICENCIATURA_SEMESTRES));
        resultado.setPlazoMaximoAnios(Integer.valueOf(PLAZO_MAXIMO_LICENCIATURA_ANIOS));
        if (resultado.getFechaPrimeraInscripcion() == null || resultado.getFechaCorte() == null) {
            resultado.setDeterminable(Boolean.FALSE);
            resultado.setMensajeRevision("Plazo de estudios pendiente de validación. No contamos con la información completa para calcularlo. Solicita la revisión de tu expediente mediante la Mesa de Servicio.");
            return resultado;
        }

        resultado.setTiempoCalendarioTranscurrido(describirTiempoCalendario(resultado.getFechaPrimeraInscripcion(), resultado.getFechaCorte()));
        Date fechaLimite = sumarAnios(resultado.getFechaPrimeraInscripcion(), PLAZO_MAXIMO_LICENCIATURA_ANIOS);
        resultado.setFechaLimiteEstudios(fechaLimite);
        boolean agotado = !resultado.getFechaCorte().before(fechaLimite);
        resultado.setPlazoAgotado(Boolean.valueOf(agotado));
        resultado.setPlazoRestanteCalendario(agotado ? "Plazo máximo agotado"
                : describirTiempoCalendario(resultado.getFechaCorte(), fechaLimite));
        if (resultado.getPeriodosAcademicosTranscurridos() != null
                && resultado.getPeriodoPrimeraInscripcion() != null && resultado.getPeriodoCorte() != null) {
            int transcurridos = Math.max(0, resultado.getPeriodosAcademicosTranscurridos().intValue());
            resultado.setPeriodosAcademicosTranscurridos(Integer.valueOf(transcurridos));
            resultado.setSemestresConcluidos(Integer.valueOf(Math.max(0, transcurridos - 1)));
            resultado.setSemestreEnCurso(Boolean.valueOf(transcurridos > 0));
            resultado.setMensajeRevision(null);
        } else {
            resultado.setMensajeRevision("Se calculó el plazo calendario, pero falta el calendario académico aplicable para completar los indicadores semestrales.");
        }
        resultado.setDeterminable(Boolean.TRUE);
        return resultado;
    }

    private static Date sumarAnios(Date fecha, int anios) {
        Calendar calendario = Calendar.getInstance();
        calendario.setTime(fecha);
        calendario.add(Calendar.YEAR, anios);
        return calendario.getTime();
    }

    private static String describirTiempoCalendario(Date inicio, Date corte) {
        Calendar inicioCalendario = Calendar.getInstance();
        inicioCalendario.setTime(inicio);
        Calendar corteCalendario = Calendar.getInstance();
        corteCalendario.setTime(corte);
        int meses = (corteCalendario.get(Calendar.YEAR) - inicioCalendario.get(Calendar.YEAR)) * 12
                + corteCalendario.get(Calendar.MONTH) - inicioCalendario.get(Calendar.MONTH);
        if (corteCalendario.get(Calendar.DAY_OF_MONTH) < inicioCalendario.get(Calendar.DAY_OF_MONTH)) meses--;
        meses = Math.max(0, meses);
        int anios = meses / 12;
        int mesesRestantes = meses % 12;
        if (anios == 0) return mesesRestantes + (mesesRestantes == 1 ? " mes" : " meses");
        if (mesesRestantes == 0) return anios + (anios == 1 ? " año" : " años");
        return anios + (anios == 1 ? " año" : " años") + " y " + mesesRestantes
                + (mesesRestantes == 1 ? " mes" : " meses");
    }

    private Long resolverIdProcesoInscripcion(InscripcionContextoDTO contextoBase) {
        if (contextoBase == null || contextoBase.getEstadoAcademico() == null
                || contextoBase.getEstadoAcademico().getMateriasDisponibles() == null) {
            return null;
        }
        for (InscripcionMateriasDTO materia : contextoBase.getEstadoAcademico().getMateriasDisponibles()) {
            if (materia != null && materia.getIdProcesoInscripcion() != null) {
                return materia.getIdProcesoInscripcion();
            }
        }
        return null;
    }

    @Override
    public List<EscenarioCargaDTO> obtenerEscenariosCarga(Long idPersona) throws InscripcionException {
        return obtenerContextoAsistido(idPersona).getEscenarios();
    }

    @Override
    public AsistenteInscripcionContextoDTO obtenerExpectativaLogro(Long idPersona, Set<Long> noAcreditadas)
            throws InscripcionException {
        AsistenteInscripcionContextoDTO contexto = obtenerContextoAsistido(idPersona);
        if (contexto == null || contexto.getProyeccionSiguientePeriodo() == null) {
            return contexto;
        }
        List<InscripcionPreviaMateriasDTO> materiasEnCurso = inscripcionPreviaMateriasService
                .obtenerInscripcionPrevia(idPersona);
        contexto.setProyeccionSiguientePeriodo(construirExpectativaSeleccionadaV2(contexto,
                materiasEnCurso != null ? materiasEnCurso : Collections.<InscripcionPreviaMateriasDTO>emptyList(),
                noAcreditadas != null ? noAcreditadas : Collections.<Long>emptySet()));
        return contexto;
    }

    @Override
    public ResultadoSimulacionDTO simularInscripcion(Long idPersona, List<Long> unidadesIds)
            throws InscripcionException {
        AsistenteInscripcionContextoDTO contexto = obtenerContextoAsistido(idPersona);
        return evaluarSeleccion(contexto, unidadesIds, false);
    }

    @Override
    public ResultadoSimulacionDTO validarSeleccionFinal(Long idPersona, List<Long> unidadesIds)
            throws InscripcionException {
        AsistenteInscripcionContextoDTO contexto = obtenerContextoAsistido(idPersona);
        return evaluarSeleccion(contexto, unidadesIds, true);
    }

    /**
     * Punto de integración de FASE 0C. Se mantiene fuera de los flujos de UI y
     * de inscripción: únicamente materializa una comparación de lectura.
     */
    @Override
    public ResultadoEvaluacionCurricularV2DTO obtenerEvaluacionCurricularSombra(Long idPersona)
            throws InscripcionException {
        ConfiguracionEvaluacionCurricularV2DTO configuracion = configuracionEvaluacionCurricularV2Service
                .obtenerConfiguracion();
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        if (!Boolean.TRUE.equals(configuracion.getEvaluacionV2Habilitada())) {
            resultado.getMensajes().add("La evaluación curricular no está disponible por configuración.");
            return resultado;
        }
        if (!Boolean.TRUE.equals(configuracion.getModoSombra())) {
            resultado.getMensajes().add("La evaluación curricular requiere una configuración de consulta válida.");
            return resultado;
        }
        AsistenteInscripcionContextoDTO contextoVigente = obtenerContextoAsistido(idPersona);
        ContextoEvaluacionCurricularV2DTO contextoSombra = contextoEvaluacionCurricularV2Adapter
                .construirDesdeAsistente(contextoVigente);
        contextoSombra.setVersionReglas(configuracion.getVersionReglas());
        resultado = evaluacionCurricularV2Service.evaluarSombra(contextoSombra);
        if (Boolean.TRUE.equals(configuracion.getTrazabilidadSombraHabilitada())
                && (verificadorEsquemaTrazabilidadCurricularV2 == null
                        || verificadorEsquemaTrazabilidadCurricularV2.estaDisponible())) {
            try {
                trazabilidadEvaluacionCurricularV2Service.registrarSombra(contextoSombra, resultado);
            } catch (RuntimeException ex) {
                // RN-9.5 en modo sombra jamás interrumpe el flujo vigente de inscripción/asistente.
                resultado.getMensajes().add("No fue posible registrar la trazabilidad de la evaluación; la información vigente permanece sin cambios.");
            }
        }
        return resultado;
    }

    private void mapearResumenPeriodo(AsistenteInscripcionContextoDTO dto, InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase.getEstadoAcademico();
        LimitesCargaAcademicaDTO limites = contextoBase.getLimitesCargaAcademica();
        CreditosTotalesPlanDTO creditosPlan = contextoBase.getCreditosTotalesPlan();

        if (estado != null) {
            dto.setSituacionAcademicaPeriodo(esSituacionRegular(estado) ? "Regular" : "Irregular");
            dto.setSubtipoSituacionAcademica(Boolean.TRUE.equals(estado.getEsNuevoIngreso()) ? "Nuevo ingreso" : "Reingreso");
            dto.setPorcentajeCreditosCompletados(estado.getPorcentajeCreditosCompletados());
            dto.setTotalReprobadasAcumuladas(Integer.valueOf(contarReprobadasReales(estado)));
            dto.setRestriccionCuatroOMasReprobadas(Boolean.valueOf(
                    contarReprobadasReales(estado) >= obtenerUmbralRecuperacionAsistente(contextoBase)));
            dto.setReglaCargaFijaNuevoIngreso(Boolean.valueOf(esReglaCargaFijaNuevoIngresoAplicable(contextoBase)));
        }

        if (limites != null) {
            dto.setCargaMinima(parseEnteroSeguro(limites.getMinProgramasPorPeriodo()));
            dto.setCargaMaxima(obtenerCargaMaximaSegunEstatus(limites, estado));
        }

        if (creditosPlan != null && creditosPlan.getTotalCreditos() != null) {
            dto.setCreditosTotalesPlan(creditosPlan.getTotalCreditos().intValue());
        }

        dto.setCreditosAcumulados(calcularCreditosAcumulados(estado, obtenerOptativasRequeridas()));
        if (dto.getCreditosTotalesPlan() != null && dto.getCreditosTotalesPlan().intValue() > 0) {
            dto.setPorcentajeCreditosCompletados(Double.valueOf(
                    (dto.getCreditosAcumulados().doubleValue() * 100D) / dto.getCreditosTotalesPlan().doubleValue()));
        }
        dto.setPeriodoActivo(obtenerPeriodoActivo(contextoBase));
        Integer anioObligatorioPendiente = obtenerAnioObligatorioPendienteMasAntiguo(estado);
        dto.setAnioObligatorioPendiente(anioObligatorioPendiente);
        dto.setCierreAnualCumplido(Boolean.valueOf(anioObligatorioPendiente == null));
        if (Boolean.TRUE.equals(dto.getInscripcionVigente())) {
            dto.setMensajeResumenPeriodo(
                    "El sistema evaluó la situación académica vigente y generó una simulación hipotética de reinscripción con base en el universo curricular.");
            dto.setRecomendacionInicial(
                    "En esta simulación se consideran UD pendientes de semestres previos y UD del semestre siguiente; las UD del semestre en curso no se ofertan mientras la carga actual siga vigente.");
        } else {
            dto.setMensajeResumenPeriodo("El sistema evaluó la situación académica y las UD habilitadas para el periodo.");
            dto.setRecomendacionInicial(
                    "Atiende primero las UD reprobadas ofertadas, las UD seriadas y los bloqueos normativos antes de ampliar tu carga.");
        }
    }

    private void mapearPendientesYReglas(AsistenteInscripcionContextoDTO dto, InscripcionContextoDTO contextoBase) {
        if (contextoBase.getMensajeSeriacion() != null && !contextoBase.getMensajeSeriacion().trim().isEmpty()) {
            dto.getReglasActivas().add("Seriación activa");
        }

        if (contextoBase.getMensajeLimiteReprobacionesAlcanzado() != null
                && !contextoBase.getMensajeLimiteReprobacionesAlcanzado().trim().isEmpty()) {
            dto.getReglasActivas().add("Límite de reprobaciones alcanzado");
            dto.getPendientesCriticos().add(contextoBase.getMensajeLimiteReprobacionesAlcanzado());
        }

        if (Boolean.TRUE.equals(dto.getRestriccionCuatroOMasReprobadas())) {
            dto.getReglasActivas().add("Restricción por " + obtenerUmbralRecuperacionAsistente(contextoBase) + " o más UD reprobadas");
            dto.getPendientesCriticos().add("Acumulas " + valor(dto.getTotalReprobadasAcumuladas())
                    + " UD reprobadas; no deben habilitarse UD obligatorias nuevas mientras persista esa condición.");
        }

        if (Boolean.TRUE.equals(dto.getReglaCargaFijaNuevoIngreso())) {
            dto.getReglasActivas().add("Carga fija de nuevo ingreso");
            ConfiguracionCargaNuevoIngresoDTO configuracion = obtenerCargaNuevoIngreso(contextoBase);
            dto.getPendientesCriticos().add("La carga configurada exige " + configuracion.getObligatoriasRequeridas()
                    + " obligatorias y " + configuracion.getOptativasRequeridas() + " optativas.");
        }

        if (existeBajaParcialObligatoria(contextoBase)) {
            dto.getReglasActivas().add("Baja parcial obligatoria");
            dto.getPendientesCriticos().add("Existe al menos una UD obligatoria con baja parcial activa; el asistente debe priorizar su reinscripción y restringir UD obligatorias adicionales.");
        }

        if (existeBajaParcialOptativa(contextoBase)) {
            dto.getReglasActivas().add("Baja parcial optativa");
            dto.getPendientesCriticos().add("Existe al menos una UD optativa con baja parcial activa; el asistente debe priorizar su reinscripción cuando vuelva a ofertarse.");
        }

        if (existeBajaTemporal(contextoBase)) {
            dto.getReglasActivas().add("Seguimiento por baja temporal");
            dto.getPendientesCriticos().add("Se detectó antecedente de baja temporal; conviene vigilar reinscripción oportuna en el periodo inmediato siguiente.");
        }

        if (aplicaEscenarioSoloOptativasPorReprobadasNoOfertadas(contextoBase)) {
            dto.getReglasActivas().add("Solo optativas por UD reprobadas no ofertadas");
            dto.getPendientesCriticos().add("Las UD reprobadas activas no están ofertadas; la carga académica debe limitarse a UD optativas para conservar actividad académica.");
        }
    }

    private void mapearUnidades(AsistenteInscripcionContextoDTO dto, InscripcionContextoDTO contextoBase,
            Map<Long, FichaDescProgramaDTO> programasPlan, CoberturaCurricularInfo cobertura,
            List<InscripcionPreviaMateriasDTO> materiasEnCurso, Map<Long, UbicacionCurricular> ubicacionesPlan) {
        List<UnidadDecisionInscripcionDTO> unidades = new ArrayList<UnidadDecisionInscripcionDTO>();
        EstadoAcademicoDTO estado = contextoBase.getEstadoAcademico();
        Map<Long, Integer> creditosPorPrograma = construirCreditosPorPrograma(programasPlan, contextoBase);

        if (estado == null) {
            dto.setUnidades(unidades);
            return;
        }

        /*
         * Durante cursamiento puede existir ya un proceso de inscripción que
         * publica la carga del siguiente periodo. Esa es la fuente normativa
         * de la oferta: el módulo de inscripción la usa directamente y el
         * asistente no debe sustituirla por una inferencia de la malla. La
         * inferencia curricular se conserva sólo como respaldo cuando aún no
         * hay oferta dinámica publicada.
         */
        List<InscripcionMateriasDTO> materiasFuente = estado.getMateriasDisponibles() != null
                ? new ArrayList<InscripcionMateriasDTO>(estado.getMateriasDisponibles())
                : new ArrayList<InscripcionMateriasDTO>();
        if (Boolean.TRUE.equals(dto.getInscripcionVigente())) {
            List<InscripcionMateriasDTO> ofertaSiguiente = obtenerOfertaReferenciaSiguientePeriodo(contextoBase);
            if (ofertaSiguiente != null && !ofertaSiguiente.isEmpty()) {
                // En cursamiento la carga vigente no se vuelve a seleccionar: las
                // alternativas se construyen con la siguiente oferta publicada.
                materiasFuente = filtrarOfertaReferenciaSiguientePeriodo(ofertaSiguiente, contextoBase,
                        materiasEnCurso, dto);
            } else if (materiasFuente.isEmpty()) {
                materiasFuente = construirMateriasSimuladas(contextoBase, programasPlan, materiasEnCurso, ubicacionesPlan);
            }
        }

        incorporarMateriasEnCursoNoPresentes(materiasFuente, materiasEnCurso, programasPlan, contextoBase,
                ubicacionesPlan);
        incorporarMateriasReprobadasNoPresentes(materiasFuente, estado, programasPlan, contextoBase,
                ubicacionesPlan);

        for (InscripcionMateriasDTO materia : materiasFuente) {
            unidades.add(construirUnidadDecision(materia, contextoBase, programasPlan, creditosPorPrograma));
        }

        completarRelacionesDesbloqueo(unidades);
        aplicarReglasOptativasElectivas(unidades, cobertura, contextoBase);
        marcarUnidadesReinscritasComoEnCurso(unidades, materiasEnCurso);
        dto.setUnidades(unidades);
        // La oferta es candidata del periodo; la evaluacion V2 requiere ademas
        // el universo completo que el mapa curricular ya representa.
        dto.setUnidadesCandidatasPeriodo(new ArrayList<UnidadDecisionInscripcionDTO>(unidades));
        List<UnidadDecisionInscripcionDTO> universoMapa = construirUniversoMapaPlan(unidades, contextoBase,
                programasPlan, ubicacionesPlan, creditosPorPrograma);
        // La seriacion se determina una vez contra el universo completo del
        // plan y el estado del expediente, no por banderas de cada pantalla.
        resolverEstadosSeriacion(universoMapa);
        dto.setUnidadesMapaPlan(universoMapa);
        aplicarPreseleccionPeriodoInscripcion(dto, unidades, ubicacionesPlan);
    }

    /**
     * RN 20261208, 4.2 d. La propuesta inicial se calcula una sola vez en el
     * contexto del periodo de inscripción; durante cursamiento no se toca.
     */
    /**
     * Orquesta la propuesta inicial del periodo operativo. Se expone para que
     * los consumidores y pruebas validen el orden completo, sin reproducir
     * pasos privados de la preselección.
     */
    public void aplicarPreseleccionPeriodoInscripcion(AsistenteInscripcionContextoDTO contexto,
            List<UnidadDecisionInscripcionDTO> unidades, Map<Long, UbicacionCurricular> ubicacionesPlan) {
        if (contexto == null || unidades == null
                || !"INSCRIPCION_REINSCRIPCION_OPERATIVA".equals(contexto.getEstadoOperativoSimulador())) {
            return;
        }
        int referenciaRn69 = calcularSemestreReferenciaRn69(contexto, ubicacionesPlan);
        contexto.setSemestreReferenciaRn69(Integer.valueOf(referenciaRn69));
        String criterio = "REFERENCIA_6_9";
        contexto.setCriterioSemestreAInscribir(criterio);
        int semestreAInscribir = referenciaRn69;
        contexto.setSemestreAInscribir(Integer.valueOf(semestreAInscribir));
        contexto.getReglasActivas().add("RN-4.2 d: semestre de referencia=" + semestreAInscribir
                + " (criterio=" + criterio + ")");

        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (unidad == null) continue;
            unidad.setPreseleccionada(Boolean.FALSE);
            unidad.setOrdenPreseleccion(null);
            unidad.setDesmarcable(Boolean.TRUE);
        }
        habilitarRutasRegularizacionRn64(unidades, contexto, referenciaRn69);
        int limite = contexto.getCargaMaxima() == null ? Integer.MAX_VALUE : contexto.getCargaMaxima().intValue();
        int orden = preseleccionarReprobadasOfertadas(unidades, limite, 1,
                contexto.getIntentosReprobadosPorUd());
        orden = preseleccionarObligatoriasPendientesPorBajaAutorizada(unidades, contexto, limite, orden);
        orden = preseleccionarObligatoriasAnterioresNuncaInscritas(unidades, referenciaRn69, limite, orden);
        // RN-6.4 a conserva las optativas requeridas con baja autorizada en la
        // ruta de regularizacion. Fuera de 6.4 se mantienen después de las
        // obligatorias del semestre de referencia.
        if (Boolean.TRUE.equals(contexto.getRestriccionCuatroOMasReprobadas())) {
            orden = preseleccionarOptativasRequeridasPendientesPorBajaAutorizada(unidades, contexto, limite, orden);
        } else {
            orden = preseleccionarObligatoriasDelSemestre(unidades, semestreAInscribir, limite, orden);
            orden = preseleccionarOptativasRequeridasPendientesPorBajaAutorizada(unidades, contexto, limite, orden);
        }
        normalizarPreseleccionPorClave(unidades);
    }

    /** RN-6.4 a/c: baja autorizada y obligatoria anterior no son avance nuevo. */
    private void habilitarRutasRegularizacionRn64(List<UnidadDecisionInscripcionDTO> unidades,
            AsistenteInscripcionContextoDTO contexto, int semestreReferencia) {
        if (!Boolean.TRUE.equals(contexto.getRestriccionCuatroOMasReprobadas()) || unidades == null) return;
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (unidad == null) continue;
            boolean anteriorNuncaInscrita = InscripcionUtils.esMateriaObligatoria(unidad.getTipoUd())
                    && esNuncaInscrita(unidad) && unidad.getSemestre() != null
                    && unidad.getSemestre().intValue() < semestreReferencia;
            boolean bajaAutorizada = esUnidadPendientePorBajaAutorizada(unidad, contexto)
                    && (InscripcionUtils.esMateriaObligatoria(unidad.getTipoUd())
                            || (InscripcionUtils.esMateriaOptativa(unidad.getTipoUd())
                                    && contexto.getPendientesPlan() != null
                                    && valor(contexto.getPendientesPlan().getOptativasFaltantes()) > 0));
            if (!anteriorNuncaInscrita && !bajaAutorizada) continue;
            unidad.setBloqueada(Boolean.FALSE);
            unidad.setSeleccionable(Boolean.TRUE);
            if ("BLOQUEADA".equalsIgnoreCase(unidad.getEstatusPeriodo())) unidad.setEstatusPeriodo("RECOMENDADA");
        }
    }

    private int calcularSemestreReferenciaRn69(AsistenteInscripcionContextoDTO contexto,
            Map<Long, UbicacionCurricular> ubicacionesPlan) {
        // RN-6.9 se resuelve exclusivamente con el adaptador común: historial
        // de obligatorias ubicadas en el mapa, no con periodos transcurridos.
        mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO evaluacion =
                new mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.ContextoEvaluacionCurricularV2AdapterImpl()
                        .construirDesdeAsistente(contexto);
        mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.SemestreReferenciaV2DTO referencia =
                evaluacion.getDetalleSemestreReferencia();
        return referencia.getValor() == null ? 1 : referencia.getValor().intValue();
    }


    /**
     * RN-6.3 b. El repositorio entrega sólo reprobaciones con adeudo: acta
     * cerrada, calificación menor a la aprobatoria y sin baja autorizada. La
     * inscripción en curso no aparece en ese conteo.
     */
    private int preseleccionarReprobadasOfertadas(List<UnidadDecisionInscripcionDTO> unidades, int limite, int orden,
            final Map<Long, Long> reprobacionesConAdeudoPorUd) {
        List<UnidadDecisionInscripcionDTO> candidatas = new ArrayList<UnidadDecisionInscripcionDTO>();
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (esReprobadaConAdeudoOfertada(unidad) && esElegibleParaPreseleccion(unidad)) candidatas.add(unidad);
        }
        Collections.sort(candidatas, new Comparator<UnidadDecisionInscripcionDTO>() {
            @Override public int compare(UnidadDecisionInscripcionDTO izquierda, UnidadDecisionInscripcionDTO derecha) {
                long intentosIzquierda = reprobacionesConAdeudoPorUd == null || izquierda.getUdId() == null
                        || reprobacionesConAdeudoPorUd.get(izquierda.getUdId()) == null ? 0L
                                : reprobacionesConAdeudoPorUd.get(izquierda.getUdId()).longValue();
                long intentosDerecha = reprobacionesConAdeudoPorUd == null || derecha.getUdId() == null
                        || reprobacionesConAdeudoPorUd.get(derecha.getUdId()) == null ? 0L
                                : reprobacionesConAdeudoPorUd.get(derecha.getUdId()).longValue();
                if (intentosIzquierda != intentosDerecha) {
                    return intentosIzquierda > intentosDerecha ? -1 : 1;
                }
                return compararUbicacionYClave(izquierda, derecha);
            }
        });
        for (UnidadDecisionInscripcionDTO unidad : candidatas) {
            if (orden > limite) break;
            if (hayPreseleccionadaConMismaClave(unidades, unidad)) continue;
            unidad.setPreseleccionada(Boolean.TRUE);
            unidad.setOrdenPreseleccion(Integer.valueOf(orden++));
            // RN-5 y RN-6.3 b permiten modificar la propuesta incluso bajo
            // RN-6.4; la restricción impide agregar UD ajenas a regularización.
            unidad.setDesmarcable(Boolean.TRUE);
            unidad.setPrioridad("Regularización (reprobada)");
        }
        return orden;
    }

    /**
     * RN-4.2 b. Las bajas aplicadas se atienden despues de los adeudos por
     * reprobación y antes de las obligatorias que nunca se han inscrito.
     */
    private int preseleccionarObligatoriasPendientesPorBajaAutorizada(
            List<UnidadDecisionInscripcionDTO> unidades, AsistenteInscripcionContextoDTO contexto,
            int limite, int ordenInicial) {
        List<UnidadDecisionInscripcionDTO> candidatas = new ArrayList<UnidadDecisionInscripcionDTO>();
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (Boolean.TRUE.equals(unidad.getPreseleccionada())) continue;
            if (esObligatoriaPendienteOfertadaElegible(unidad)
                    && esUnidadPendientePorBajaAutorizada(unidad, contexto)) {
                candidatas.add(unidad);
            }
        }
        ordenarParaPreseleccion(candidatas);
        int orden = ordenInicial;
        for (UnidadDecisionInscripcionDTO unidad : candidatas) {
            if (orden > limite) break;
            if (hayPreseleccionadaConMismaClave(unidades, unidad)) continue;
            unidad.setPreseleccionada(Boolean.TRUE);
            unidad.setOrdenPreseleccion(Integer.valueOf(orden++));
            unidad.setPrioridad("Recuperación (baja autorizada)");
        }
        return orden;
    }

    private int preseleccionarObligatoriasDelSemestre(List<UnidadDecisionInscripcionDTO> unidades,
            int semestreAInscribir, int limite, int ordenInicial) {
        List<UnidadDecisionInscripcionDTO> candidatas = new ArrayList<UnidadDecisionInscripcionDTO>();
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (Boolean.TRUE.equals(unidad.getPreseleccionada()) || unidad.getSemestre() == null
                    || unidad.getSemestre().intValue() != semestreAInscribir) continue;
            if (esObligatoriaPendienteOfertadaElegible(unidad)) candidatas.add(unidad);
        }
        ordenarParaPreseleccion(candidatas);
        int orden = ordenInicial;
        for (UnidadDecisionInscripcionDTO unidad : candidatas) {
            if (orden > limite) break;
            if (hayPreseleccionadaConMismaClave(unidades, unidad)) continue;
            unidad.setPreseleccionada(Boolean.TRUE);
            unidad.setOrdenPreseleccion(Integer.valueOf(orden++));
            unidad.setPrioridad("Semestre de referencia");
        }
        return orden;
    }

    /**
     * RN-4.2 b y RN-7.1.1. Una optativa requerida afectada por una baja
     * autorizada se atiende antes de proponer optativas nuevas. Se ejecuta
     * después de las obligatorias para no desplazar la carga prioritaria.
     */
    private int preseleccionarOptativasRequeridasPendientesPorBajaAutorizada(
            List<UnidadDecisionInscripcionDTO> unidades, AsistenteInscripcionContextoDTO contexto,
            int limite, int ordenInicial) {
        if (contexto == null || contexto.getPendientesPlan() == null
                || valor(contexto.getPendientesPlan().getOptativasFaltantes()) <= 0) return ordenInicial;
        List<UnidadDecisionInscripcionDTO> candidatas = new ArrayList<UnidadDecisionInscripcionDTO>();
        Set<String> clavesPreseleccionadas = new HashSet<String>();
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (Boolean.TRUE.equals(unidad.getPreseleccionada()) || unidad.getTipoUd() == null
                    || !InscripcionUtils.esMateriaOptativa(unidad.getTipoUd())) continue;
            if (Boolean.TRUE.equals(unidad.getOfertada()) && !esUnidadAcreditada(unidad)
                    && !esUnidadEnCurso(unidad) && esElegibleParaPreseleccion(unidad)
                    && esUnidadPendientePorBajaAutorizada(unidad, contexto)) {
                String clave = normalizarTexto(unidad.getClave());
                // Una optativa puede aparecer en ambos bloques de oferta, pero
                // representa la misma UD curricular y sólo se preselecciona una vez.
                if (clavesPreseleccionadas.add(clave)) candidatas.add(unidad);
            }
        }
        ordenarParaPreseleccion(candidatas);
        int orden = ordenInicial;
        for (UnidadDecisionInscripcionDTO unidad : candidatas) {
            if (orden > limite) break;
            if (hayPreseleccionadaConMismaClave(unidades, unidad)) continue;
            unidad.setPreseleccionada(Boolean.TRUE);
            unidad.setOrdenPreseleccion(Integer.valueOf(orden++));
            unidad.setPrioridad("Recuperación (baja autorizada)");
        }
        return orden;
    }

    /**
     * RN 20261209, 4.2 d y 6.1.2 d. Una obligatoria de semestre anterior sin
     * inscripción registrada no es una UD nueva: se atiende después de los
     * adeudos reprobados y antes del avance del semestre de referencia.
     */
    private int preseleccionarObligatoriasAnterioresNuncaInscritas(List<UnidadDecisionInscripcionDTO> unidades,
            int semestreReferencia, int limite, int ordenInicial) {
        List<UnidadDecisionInscripcionDTO> candidatas = new ArrayList<UnidadDecisionInscripcionDTO>();
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (unidad == null || unidad.getSemestre() == null
                    || unidad.getSemestre().intValue() >= semestreReferencia
                    || Boolean.TRUE.equals(unidad.getPreseleccionada())) continue;
            if (esObligatoriaPendienteOfertadaElegible(unidad) && esNuncaInscrita(unidad)) candidatas.add(unidad);
        }
        ordenarParaPreseleccion(candidatas);
        int orden = ordenInicial;
        for (UnidadDecisionInscripcionDTO unidad : candidatas) {
            if (orden > limite) break;
            if (hayPreseleccionadaConMismaClave(unidades, unidad)) continue;
            unidad.setPreseleccionada(Boolean.TRUE);
            unidad.setOrdenPreseleccion(Integer.valueOf(orden++));
            unidad.setPrioridad("Pendiente (nunca inscrita)");
        }
        return orden;
    }

    private boolean esUnidadPendientePorBajaAutorizada(UnidadDecisionInscripcionDTO unidad,
            AsistenteInscripcionContextoDTO contexto) {
        if (unidad == null || contexto == null || contexto.getContextoBase() == null) return false;
        EstadoAcademicoDTO estado = contexto.getContextoBase().getEstadoAcademico();
        if (estado == null || estado.getMateriasBajas() == null) return false;
        for (InscripcionBajasDTO baja : estado.getMateriasBajas()) {
            if (baja == null || (!esBajaParcial(baja) && !esBajaTemporal(baja))) continue;
            if (esMismaMateria(unidad.getUdId(), baja.getIdPrograma(), unidad.getClave(), baja.getClavePrograma())) {
                return true;
            }
        }
        return false;
    }

    /** Una UD curricular puede publicarse en B1 y B2, pero se propone una sola vez. */
    private boolean hayPreseleccionadaConMismaClave(List<UnidadDecisionInscripcionDTO> unidades,
            UnidadDecisionInscripcionDTO candidata) {
        String clave = normalizarTexto(candidata == null ? null : candidata.getClave());
        if (clave.isEmpty() || unidades == null) return false;
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (unidad != candidata && Boolean.TRUE.equals(unidad.getPreseleccionada())
                    && clave.equals(normalizarTexto(unidad.getClave()))) return true;
        }
        return false;
    }

    private void normalizarPreseleccionPorClave(List<UnidadDecisionInscripcionDTO> unidades) {
        if (unidades == null) return;
        List<UnidadDecisionInscripcionDTO> ordenadas = new ArrayList<UnidadDecisionInscripcionDTO>(unidades);
        Collections.sort(ordenadas, new Comparator<UnidadDecisionInscripcionDTO>() {
            @Override public int compare(UnidadDecisionInscripcionDTO izquierda, UnidadDecisionInscripcionDTO derecha) {
                int ordenIzquierda = izquierda.getOrdenPreseleccion() == null ? Integer.MAX_VALUE : izquierda.getOrdenPreseleccion().intValue();
                int ordenDerecha = derecha.getOrdenPreseleccion() == null ? Integer.MAX_VALUE : derecha.getOrdenPreseleccion().intValue();
                return ordenIzquierda != ordenDerecha ? ordenIzquierda - ordenDerecha : compararUbicacionYClave(izquierda, derecha);
            }
        });
        Set<String> vistas = new HashSet<String>();
        int orden = 1;
        for (UnidadDecisionInscripcionDTO unidad : ordenadas) {
            if (!Boolean.TRUE.equals(unidad.getPreseleccionada())) continue;
            String clave = normalizarTexto(unidad.getClave());
            if (!clave.isEmpty() && !vistas.add(clave)) {
                unidad.setPreseleccionada(Boolean.FALSE);
                unidad.setOrdenPreseleccion(null);
                continue;
            }
            unidad.setOrdenPreseleccion(Integer.valueOf(orden++));
        }
    }

    private boolean esNuncaInscrita(UnidadDecisionInscripcionDTO unidad) {
        String estado = normalizarTexto(unidad == null ? null : unidad.getEstatusHistorico());
        return "POR CURSAR".equals(estado) || "POR_CURSAR".equals(estado)
                || "NO INSCRITA".equals(estado)
                || "NO_INSCRITA".equals(estado);
    }

    private void ordenarParaPreseleccion(List<UnidadDecisionInscripcionDTO> unidades) {
        Collections.sort(unidades, new Comparator<UnidadDecisionInscripcionDTO>() {
            @Override public int compare(UnidadDecisionInscripcionDTO izquierda, UnidadDecisionInscripcionDTO derecha) {
                return compararUbicacionYClave(izquierda, derecha);
            }
        });
    }

    private int compararUbicacionYClave(UnidadDecisionInscripcionDTO izquierda, UnidadDecisionInscripcionDTO derecha) {
        int bloqueIzquierda = izquierda.getBloque() == null ? Integer.MAX_VALUE : izquierda.getBloque().intValue();
        int bloqueDerecha = derecha.getBloque() == null ? Integer.MAX_VALUE : derecha.getBloque().intValue();
        if (bloqueIzquierda != bloqueDerecha) return bloqueIzquierda - bloqueDerecha;
        String claveIzquierda = normalizarTexto(izquierda.getClave());
        String claveDerecha = normalizarTexto(derecha.getClave());
        return claveIzquierda.compareTo(claveDerecha);
    }

    private boolean esObligatoriaPendienteOfertadaElegible(UnidadDecisionInscripcionDTO unidad) {
        return unidad != null && InscripcionUtils.esMateriaObligatoria(unidad.getTipoUd())
                && Boolean.TRUE.equals(unidad.getOfertada()) && !esUnidadAcreditada(unidad)
                && !esUnidadEnCurso(unidad) && esElegibleParaPreseleccion(unidad);
    }

    private boolean esReprobadaConAdeudoOfertada(UnidadDecisionInscripcionDTO unidad) {
        String estado = normalizarTexto(unidad == null ? null : unidad.getEstatusHistorico());
        return unidad != null && Boolean.TRUE.equals(unidad.getOfertada())
                && ("REPROBADA".equals(estado) || "NO ACREDITADA".equals(estado)
                        || "NO_ACREDITADA".equals(estado));
    }

    private boolean esElegibleParaPreseleccion(UnidadDecisionInscripcionDTO unidad) {
        return unidad != null && !Boolean.TRUE.equals(unidad.getBloqueada())
                && !Boolean.FALSE.equals(unidad.getSeleccionable());
    }

    private List<UnidadDecisionInscripcionDTO> construirUniversoMapaPlan(
            List<UnidadDecisionInscripcionDTO> candidatas,
            InscripcionContextoDTO contextoBase,
            Map<Long, FichaDescProgramaDTO> programasPlan,
            Map<Long, UbicacionCurricular> ubicacionesPlan,
            Map<Long, Integer> creditosPorPrograma) {
        Map<Long, UnidadDecisionInscripcionDTO> porId = new LinkedHashMap<Long, UnidadDecisionInscripcionDTO>();
        if (candidatas != null) {
            for (UnidadDecisionInscripcionDTO candidata : candidatas) {
                if (candidata != null && candidata.getUdId() != null) {
                    porId.put(candidata.getUdId(), candidata);
                }
            }
        }
        if (programasPlan != null && ubicacionesPlan != null) {
            for (FichaDescProgramaDTO programa : programasPlan.values()) {
                if (programa == null || programa.getIdPrograma() == null) continue;
                Long idPrograma = programa.getIdPrograma().longValue();
                if (porId.containsKey(idPrograma)) continue;
                UbicacionCurricular ubicacion = ubicacionesPlan.get(idPrograma);
                if (ubicacion == null) continue;
                InscripcionMateriasDTO materia = construirMateriaSimulada(programa, contextoBase, ubicacion, false);
                UnidadDecisionInscripcionDTO unidad = construirUnidadDecision(materia, contextoBase,
                        programasPlan, creditosPorPrograma);
                // No ofertada no significa no cursada ni reprobada: conserva la
                // ausencia de oferta como dato operativo separado.
                unidad.setOfertada(Boolean.FALSE);
                porId.put(idPrograma, unidad);
            }
        }
        return new ArrayList<UnidadDecisionInscripcionDTO>(porId.values());
    }

    /**
     * La oferta y la carga ya registrada no siempre se publican en la misma
     * consulta. Se agregan sólo las UDs vigentes ausentes para describir la
     * carga actual, sin convertirlas en una nueva opción de inscripción.
     */
    private void incorporarMateriasEnCursoNoPresentes(List<InscripcionMateriasDTO> materiasFuente,
            List<InscripcionPreviaMateriasDTO> materiasEnCurso, Map<Long, FichaDescProgramaDTO> programasPlan,
            InscripcionContextoDTO contextoBase, Map<Long, UbicacionCurricular> ubicacionesPlan) {
        if (materiasFuente == null || materiasEnCurso == null || programasPlan == null || ubicacionesPlan == null) {
            return;
        }
        Set<Long> idsPresentes = new HashSet<Long>();
        for (InscripcionMateriasDTO materia : materiasFuente) {
            if (materia != null && materia.getIdPrograma() != null) {
                idsPresentes.add(materia.getIdPrograma());
            }
        }
        for (InscripcionPreviaMateriasDTO materiaEnCurso : materiasEnCurso) {
            if (materiaEnCurso == null || materiaEnCurso.getIdPrograma() == null
                    || idsPresentes.contains(materiaEnCurso.getIdPrograma())) {
                continue;
            }
            FichaDescProgramaDTO programa = programasPlan.get(materiaEnCurso.getIdPrograma());
            UbicacionCurricular ubicacion = ubicacionesPlan.get(materiaEnCurso.getIdPrograma());
            if (programa == null || ubicacion == null || ubicacion.getSemestre() == null) {
                continue;
            }
            InscripcionMateriasDTO materia = construirMateriaSimulada(programa, contextoBase, ubicacion, false);
            materia.setPerfil(null);
            materiasFuente.add(materia);
            idsPresentes.add(materiaEnCurso.getIdPrograma());
        }
    }

    /** La oferta no es el universo de regularización: conserva reprobadas no ofertadas como consulta. */
    private void incorporarMateriasReprobadasNoPresentes(List<InscripcionMateriasDTO> materiasFuente,
            EstadoAcademicoDTO estado, Map<Long, FichaDescProgramaDTO> programasPlan,
            InscripcionContextoDTO contextoBase, Map<Long, UbicacionCurricular> ubicacionesPlan) {
        if (materiasFuente == null || estado == null || estado.getMateriasReprobadas() == null) return;
        Set<Long> idsPresentes = new HashSet<Long>();
        Set<String> clavesPresentes = new HashSet<String>();
        for (InscripcionMateriasDTO materia : materiasFuente) {
            if (materia == null) continue;
            if (materia.getIdPrograma() != null) idsPresentes.add(materia.getIdPrograma());
            String clave = normalizarTexto(materia.getClavePrograma());
            if (!clave.isEmpty()) clavesPresentes.add(clave);
        }
        for (InscripcionMateriasReprobadasDTO reprobada : estado.getMateriasReprobadas()) {
            if (reprobada == null) continue;
            String clave = normalizarTexto(reprobada.getClavePrograma());
            if ((reprobada.getIdPrograma() != null && idsPresentes.contains(reprobada.getIdPrograma()))
                    || (!clave.isEmpty() && clavesPresentes.contains(clave))) continue;
            FichaDescProgramaDTO programa = reprobada.getIdPrograma() != null && programasPlan != null
                    ? programasPlan.get(reprobada.getIdPrograma()) : null;
            UbicacionCurricular ubicacion = reprobada.getIdPrograma() != null && ubicacionesPlan != null
                    ? ubicacionesPlan.get(reprobada.getIdPrograma()) : null;
            InscripcionMateriasDTO materia;
            if (programa != null && ubicacion != null) {
                materia = construirMateriaSimulada(programa, contextoBase, ubicacion, true);
            } else {
                materia = new InscripcionMateriasDTO();
                materia.setIdPrograma(reprobada.getIdPrograma());
                materia.setClavePrograma(reprobada.getClavePrograma());
                materia.setNombreTentativoPrograma(reprobada.getNombrePrograma());
                materia.setTipoPrograma(reprobada.getTipoPrograma());
                materia.setEstructura(reprobada.getEstructura());
                materia.setSubestructura(reprobada.getSubestructura());
                materia.setIdProgramaAntecedente(reprobada.getIdProgramaAntecedente());
                materia.setPerfil("HISTORIAL_REPROBADA_SIN_MALLA");
            }
            materiasFuente.add(materia);
            if (materia.getIdPrograma() != null) idsPresentes.add(materia.getIdPrograma());
            if (!clave.isEmpty()) clavesPresentes.add(clave);
        }
    }

    /**
     * La oferta clasifica opciones para seleccionar; la reinscripción previa
     * identifica las UD que ya forman parte de la carga vigente. Esta última
     * condición debe prevalecer en la vista sin borrar sus motivos curriculares.
     */
    private void marcarUnidadesReinscritasComoEnCurso(List<UnidadDecisionInscripcionDTO> unidades,
            List<InscripcionPreviaMateriasDTO> materiasEnCurso) {
        if (unidades == null || unidades.isEmpty() || materiasEnCurso == null || materiasEnCurso.isEmpty()) {
            return;
        }
        Set<String> clavesEnCurso = new HashSet<String>();
        Set<Long> idsEnCurso = new HashSet<Long>();
        for (InscripcionPreviaMateriasDTO materia : materiasEnCurso) {
            if (materia != null) {
                if (materia.getIdPrograma() != null) {
                    idsEnCurso.add(materia.getIdPrograma());
                }
                String clave = normalizarTexto(materia.getClavePrograma());
                if (!clave.isEmpty()) {
                    clavesEnCurso.add(clave);
                }
            }
        }
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (unidad != null && coincideUnidadReinscrita(unidad.getUdId(), unidad.getClave(), idsEnCurso, clavesEnCurso)) {
                unidad.setEstatusPeriodo("EN_CURSO");
            }
        }
    }

    /** El nombre no identifica una UD curricular; sólo se admiten id o clave verificable. */
    static boolean coincideUnidadReinscrita(Long idUnidad, String claveUnidad,
            Set<Long> idsEnCurso, Set<String> clavesEnCurso) {
        if (idUnidad != null && idsEnCurso != null && idsEnCurso.contains(idUnidad)) {
            return true;
        }
        String clave = claveUnidad == null ? "" : claveUnidad.trim().toUpperCase();
        return !clave.isEmpty() && clavesEnCurso != null && clavesEnCurso.contains(clave);
    }

    private DiagnosticoAcademicoDTO construirDiagnosticoActual(AsistenteInscripcionContextoDTO contexto,
            InscripcionContextoDTO contextoBase, List<InscripcionPreviaMateriasDTO> materiasEnCurso,
            Map<Long, FichaDescProgramaDTO> programasPlan, CoberturaCurricularInfo cobertura) {
        DiagnosticoAcademicoDTO dto = new DiagnosticoAcademicoDTO();
        EstadoAcademicoDTO estado = contextoBase.getEstadoAcademico();

        int reprobadas = contarReprobadasReales(estado);
        int bajas = contarBajasParcialesPorUd(estado);
        int enCurso = contarMateriasEnCursoUnicas(materiasEnCurso);
		int obligatoriasEnCurso = contarMateriasEnCursoPorTipo(materiasEnCurso, true);
		int optativasEnCurso = contarMateriasEnCursoPorTipo(materiasEnCurso, false);
		int optativasCubiertasPrevias = cobertura != null
				? Math.max(0, cobertura.getOptativasCubiertas() - optativasEnCurso) : 0;
		int optativasRequeridasEnCurso = Math.min(optativasEnCurso,
				Math.max(0, obtenerMinimoOptativasPlanAsistente() - optativasCubiertasPrevias));
        int criticas = contarUnidadesUnicas(contexto.getUnidades(), new CriterioUnidad() {
            @Override
            public boolean cumple(UnidadDecisionInscripcionDTO unidad) {
                return Boolean.TRUE.equals(unidad.getPrioritaria()) || !unidad.getDesbloquea().isEmpty();
            }
        });
        // El indicador resume exclusivamente el universo que el simulador
        // puede evaluar: oferta vigente, UD no acreditada y fuera de curso.
        // Las cadenas no ofertadas siguen disponibles como explicación, pero
        // no inflan la cantidad de restricciones del estudiante.
        int bloqueadas = contarRestriccionesVigentesSimulador(contexto.getUnidades());

        dto.setRegular(Boolean.valueOf(esSituacionRegular(estado)));
        dto.setMateriasEnCurso(Integer.valueOf(enCurso));
		dto.setMateriasEnCursoObligatorias(Integer.valueOf(obligatoriasEnCurso));
		dto.setMateriasEnCursoOptativasRequeridas(Integer.valueOf(optativasRequeridasEnCurso));
		dto.setMateriasEnCursoOptativasAdicionales(Integer.valueOf(optativasEnCurso - optativasRequeridasEnCurso));
        dto.setMateriasReprobadasActivas(reprobadas);
        dto.setMateriasConBaja(bajas);
        dto.setMateriasPendientesNoInscritas(contexto.getPendientesPlan() != null
                ? Integer.valueOf(valor(contexto.getPendientesPlan().getObligatoriasFaltantes())
                        + valor(contexto.getPendientesPlan().getOptativasFaltantes())
                        + valor(contexto.getPendientesPlan().getElectivasFaltantes()))
                : null);
        dto.setMateriasCriticas(criticas);
        dto.setMateriasBloqueadasPorSeriacion(bloqueadas);
        dto.setResumen(construirResumenDiagnostico(dto));

        if (materiasEnCurso != null) {
            Set<String> materiasDetalle = new HashSet<String>();
            for (InscripcionPreviaMateriasDTO materia : materiasEnCurso) {
                if (materia == null || !materiasDetalle.add(llaveMateriaEnCurso(materia))) {
                    continue;
                }
                Integer semestre = parseNumero(materia.getSemestre());
                Integer bloque = parseNumero(materia.getBloque());
                dto.getMateriasEnCursoDetalle().add(materia.getAsignatura() + " (S"
                        + (semestre != null ? semestre : "?")
                        + "/B"
                        + (bloque != null ? bloque : "?")
                        + ")");
            }
        }

        if (bajas > 0 && reprobadas == 0) {
            dto.getAlertas().add("El Estudiante presenta " + bajas + " UD no presentada(s) activa(s).");
        } else if (reprobadas > 0) {
            dto.getAlertas().add("El Estudiante presenta " + reprobadas + " UD reprobada(s) activa(s).");
        }
        if (enCurso > 0) {
            dto.getAlertas().add("Actualmente cursa " + enCurso + " UD inscrita(s) en el periodo vigente.");
        }
        if (bajas > 0) {
            dto.getAlertas().add("Existen " + bajas + " UD con baja que deben revisarse en la trayectoria académica.");
        }
        if (existeBajaTemporal(contextoBase)) {
            dto.getAlertas().add("Hay antecedente de baja temporal; valida la reincorporación oportuna y la carga pendiente del periodo inmediato siguiente.");
        }
        if (aplicaEscenarioSoloOptativasPorReprobadasNoOfertadas(contextoBase)) {
            dto.getAlertas().add("Las UD reprobadas activas no están ofertadas; en este escenario la carga académica complementaria debe concentrarse en UD optativas.");
        }
        if (bloqueadas > 0) {
            dto.getAlertas().add("Hay " + bloqueadas + " UD con seriación curricular pendiente.");
        }

        return dto;
    }

	private int contarMateriasEnCursoPorTipo(List<InscripcionPreviaMateriasDTO> materiasEnCurso,
			boolean obligatorias) {
		Set<String> materias = new HashSet<String>();
		if (materiasEnCurso == null) {
			return 0;
		}
		for (InscripcionPreviaMateriasDTO materia : materiasEnCurso) {
			if (materia == null) {
				continue;
			}
			boolean coincideTipo = obligatorias
					? InscripcionUtils.esMateriaObligatoria(materia.getTipoPrograma())
					: InscripcionUtils.esMateriaOptativa(materia.getTipoPrograma());
			if (coincideTipo) {
				materias.add(llaveMateriaEnCurso(materia));
			}
		}
		return materias.size();
	}

	private int obtenerMinimoOptativasPlanAsistente() {
		return inscripcionService.obtenerConfiguracionRestriccionesAcademicasGenerales()
				.getMinimoOptativasPlanAsistente();
	}

    private int contarBloqueadasSeriacionPlan(Map<Long, FichaDescProgramaDTO> programasPlan,
            InscripcionContextoDTO contextoBase) {
        if (programasPlan == null || programasPlan.isEmpty() || contextoBase == null
                || contextoBase.getEstadoAcademico() == null) {
            return 0;
        }
        Set<Long> idsAprobados = obtenerIdsProgramasAprobados(contextoBase);
        Set<String> clavesAprobadas = obtenerClavesProgramasAprobados(contextoBase);
        Set<Long> antecedentesNoAcreditados = new HashSet<Long>();
        List<InscripcionMateriasReprobadasDTO> reprobadas = contextoBase.getEstadoAcademico().getMateriasReprobadas();
        if (reprobadas != null) {
            for (InscripcionMateriasReprobadasDTO reprobada : reprobadas) {
                if (reprobada != null && reprobada.getIdPrograma() != null
                        && !idsAprobados.contains(reprobada.getIdPrograma())) {
                    antecedentesNoAcreditados.add(reprobada.getIdPrograma());
                }
            }
        }
        if (antecedentesNoAcreditados.isEmpty()) {
            return 0;
        }

        Set<Long> bloqueadasPorId = new HashSet<Long>();
        Set<String> bloqueadasPorClave = new HashSet<String>();
        boolean cambio;
        do {
            cambio = false;
            for (FichaDescProgramaDTO programa : programasPlan.values()) {
                if (programa == null || programa.getIdPrograma() == null
                        || estaProgramaAcreditado(programa, idsAprobados, clavesAprobadas)
                        || programa.getProgramaAntecedente() == null
                        || programa.getProgramaAntecedente().getIdPrograma() == null) {
                    continue;
                }
                Long antecedenteId = programa.getProgramaAntecedente().getIdPrograma().longValue();
                if (antecedentesNoAcreditados.contains(antecedenteId) || bloqueadasPorId.contains(antecedenteId)) {
                    String clave = normalizarTexto(programa.getCvePrograma());
                    if (bloqueadasPorId.add(programa.getIdPrograma().longValue())) {
                        cambio = true;
                    }
                    if (!clave.isEmpty()) {
                        bloqueadasPorClave.add(clave);
                    }
                }
            }
        } while (cambio);
        return !bloqueadasPorClave.isEmpty() ? bloqueadasPorClave.size() : bloqueadasPorId.size();
    }

    private int contarRestriccionesVigentesSimulador(List<UnidadDecisionInscripcionDTO> unidades) {
        Set<String> identificadores = new HashSet<String>();
        if (unidades == null) {
            return 0;
        }
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (unidad == null || !Boolean.TRUE.equals(unidad.getOfertada())
                    || esUnidadAcreditada(unidad) || esUnidadEnCurso(unidad)) {
                continue;
            }
            boolean restringida = Boolean.TRUE.equals(unidad.getBloqueada())
                    || unidad.getEstadoSeriacion() == EstadoSeriacionUnidadDTO.CONDICIONADA
                    || unidad.getEstadoSeriacion() == EstadoSeriacionUnidadDTO.EN_REVISION;
            if (restringida) {
                String clave = normalizarTexto(unidad.getClave());
                identificadores.add(!clave.isEmpty() ? "CLAVE:" + clave : "ID:" + unidad.getUdId());
            }
        }
        return identificadores.size();
    }

    private boolean esUnidadAcreditada(UnidadDecisionInscripcionDTO unidad) {
        String estatus = normalizarTexto(unidad.getEstatusHistorico());
        return "APROBADA".equals(estatus) || "ACREDITADA".equals(estatus) || "REGULARIZADA".equals(estatus);
    }

    private int contarMateriasEnCursoUnicas(List<InscripcionPreviaMateriasDTO> materiasEnCurso) {
        Set<String> claves = new HashSet<String>();
        if (materiasEnCurso != null) {
            for (InscripcionPreviaMateriasDTO materia : materiasEnCurso) {
                if (materia != null) {
                    claves.add(llaveMateriaEnCurso(materia));
                }
            }
        }
        return claves.size();
    }

    private String llaveMateriaEnCurso(InscripcionPreviaMateriasDTO materia) {
        if (materia.getIdPrograma() != null) {
            return "ID:" + materia.getIdPrograma();
        }
        String clave = normalizarTexto(materia.getClavePrograma());
        if (!clave.isEmpty()) {
            return "CLAVE:" + clave;
        }
        // Respaldo para registros históricos sin identificador curricular.
        String asignatura = normalizarTexto(materia.getAsignatura());
        return !asignatura.isEmpty() ? "UD:" + asignatura : "PROGRAMA:" + normalizarTexto(materia.getPrograma());
    }

    private int contarUnidadesUnicas(List<UnidadDecisionInscripcionDTO> unidades, CriterioUnidad criterio) {
        Set<String> claves = new HashSet<String>();
        if (unidades != null) {
            for (UnidadDecisionInscripcionDTO unidad : unidades) {
                if (unidad != null && criterio.cumple(unidad)) {
                    String clave = normalizarTexto(unidad.getClave());
                    claves.add(!clave.isEmpty() ? "CLAVE:" + clave : "ID:" + unidad.getUdId());
                }
            }
        }
        return claves.size();
    }

    private interface CriterioUnidad {
        boolean cumple(UnidadDecisionInscripcionDTO unidad);
    }

    private UnidadDecisionInscripcionDTO construirUnidadDecision(InscripcionMateriasDTO materia,
            InscripcionContextoDTO contextoBase, Map<Long, FichaDescProgramaDTO> programasPlan,
            Map<Long, Integer> creditosPorPrograma) {
        UnidadDecisionInscripcionDTO ud = new UnidadDecisionInscripcionDTO();
        EstadoAcademicoDTO estado = contextoBase.getEstadoAcademico();

        ud.setUdId(materia.getIdPrograma());
        ud.setClave(materia.getClavePrograma());
        ud.setNombre(materia.getNombreTentativoPrograma());
        ud.setTipoUd(materia.getTipoPrograma());
        ud.setSemestre(parseNumero(materia.getEstructura()));
        ud.setBloque(parseNumero(materia.getSubestructura()));
        ud.setCreditos(obtenerCreditosMateria(materia, estado, creditosPorPrograma));

        ud.setEstatusHistorico(resolverEstatusHistorico(materia, contextoBase));
        ud.setEstatusPeriodo(resolverEstatusPeriodo(materia, contextoBase));
        ud.setPrioridad(resolverPrioridad(materia, contextoBase));

        // En el proceso de inscripción vigente, `disabled` puede indicar que la
        // pantalla de inscripción fija una UD en la carga, no que dejó de estar
        // ofertada. La disponibilidad del asistente debe respetar la oferta
        // dinámica del proceso y no ese detalle de presentación heredado.
        ud.setSeleccionable(!esMateriaBloqueadaParaAsistente(materia));
        ud.setOfertada(!esMateriaSimulada(materia));
        ud.setRecomendada(esRecomendada(materia, contextoBase));
        ud.setPrioritaria(esPrioritaria(materia, contextoBase));
        ud.setCondicionada(esCondicionada(materia, contextoBase));
        ud.setBloqueada(esBloqueada(materia, contextoBase));
        aplicarRestriccionesNormativas(ud, contextoBase);
        aplicarRestriccionesReprobadasNoOfertadas(ud, contextoBase);
        aplicarRestriccionesBajaParcial(ud, materia, contextoBase);
        aplicarRestriccionesElectivas(ud, materia, contextoBase);
        normalizarUnidadReprobadaOfertada(ud, materia, contextoBase);

        ud.setMotivos(construirMotivos(materia, contextoBase));
        if (esMateriaSimulada(materia)) {
            enriquecerMotivosSimulacion(ud, materia);
        }
        ud.setMensajeCorto(construirMensajeCorto(ud));
        ud.setMensajeDetallado(construirMensajeDetallado(ud));
        ud.setAccionSugerida(construirAccionSugerida(ud));
        ud.setRiesgoSiNoSeInscribe(construirRiesgo(ud));

        if (materia.getIdProgramaAntecedente() != null) {
            ud.getRequiere().add(construirRelacionAntecedente(materia.getIdProgramaAntecedente(), programasPlan));
        }
        return ud;
    }

    /**
     * Fuente comun para la seriacion de todas las vistas. Una relacion directa
     * no es por si sola un bloqueo: depende del estado vigente de la UD
     * antecedente dentro del mismo universo curricular.
     */
    private void resolverEstadosSeriacion(List<UnidadDecisionInscripcionDTO> unidades) {
        if (unidades == null) return;
        Map<Long, UnidadDecisionInscripcionDTO> porId = new HashMap<Long, UnidadDecisionInscripcionDTO>();
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (unidad != null && unidad.getUdId() != null) porId.put(unidad.getUdId(), unidad);
        }
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (unidad == null) continue;
            RelacionSeriacionDTO antecedente = unidad.getRequiere() == null || unidad.getRequiere().isEmpty()
                    ? null : unidad.getRequiere().get(0);
            if (antecedente == null) {
                unidad.setEstadoSeriacion(EstadoSeriacionUnidadDTO.SIN_SERIACION);
                continue;
            }
            UnidadDecisionInscripcionDTO antecedenteUnidad = antecedente.getUdId() == null
                    ? null : porId.get(antecedente.getUdId());
            if (antecedenteUnidad == null) {
                unidad.setEstadoSeriacion(EstadoSeriacionUnidadDTO.EN_REVISION);
                unidad.setEstadoAntecedenteSeriacion(null);
            } else {
                String estado = estadoSeriacionAntecedente(antecedenteUnidad);
                unidad.setEstadoAntecedenteSeriacion(estado);
                unidad.setEstadoSeriacion(esAntecedenteAcreditado(antecedenteUnidad)
                        ? EstadoSeriacionUnidadDTO.SERIACION_CUMPLIDA
                        : EstadoSeriacionUnidadDTO.CONDICIONADA);
            }
            aplicarEstadoSeriacion(unidad, antecedente);
        }
    }

    private String estadoSeriacionAntecedente(UnidadDecisionInscripcionDTO antecedente) {
        if (antecedente == null) return null;
        if (esAntecedenteAcreditado(antecedente)) return "acreditada";
        String periodo = normalizarTexto(antecedente.getEstatusPeriodo());
        if ("EN_CURSO".equals(periodo) || "EN CURSO".equals(periodo)) return "en curso";
        if ("NO_ACREDITADA".equals(normalizarTexto(antecedente.getEstatusHistorico()))
                || "REPROBADA".equals(normalizarTexto(antecedente.getEstatusHistorico()))) return "no acreditada";
        return "por cursar";
    }

    private boolean esAntecedenteAcreditado(UnidadDecisionInscripcionDTO antecedente) {
        String estado = normalizarTexto(antecedente == null ? null : antecedente.getEstatusHistorico());
        return "ACREDITADA".equals(estado) || "APROBADA".equals(estado) || "REGULARIZADA".equals(estado);
    }

    private void aplicarEstadoSeriacion(UnidadDecisionInscripcionDTO unidad, RelacionSeriacionDTO antecedente) {
        if (unidad.getMotivos() == null) unidad.setMotivos(new ArrayList<MotivoDecisionDTO>());
        for (java.util.Iterator<MotivoDecisionDTO> it = unidad.getMotivos().iterator(); it.hasNext();) {
            MotivoDecisionDTO motivo = it.next();
            if (motivo != null && ("SERIACION_NO_ACREDITADA".equals(motivo.getCodigo())
                    || "SERIACION_EN_REVISION".equals(motivo.getCodigo()))) it.remove();
        }
        String etiqueta = (antecedente.getClave() == null ? "UD antecedente" : antecedente.getClave())
                + (antecedente.getNombre() == null ? "" : " - " + antecedente.getNombre());
        String claveAntecedente = antecedente.getClave() == null ? "UD antecedente" : antecedente.getClave();
        if (unidad.getEstadoSeriacion() == EstadoSeriacionUnidadDTO.CONDICIONADA) {
            unidad.setCondicionada(Boolean.TRUE);
            unidad.setRecomendada(Boolean.FALSE);
            unidad.setBloqueada(Boolean.TRUE);
            unidad.setSeleccionable(Boolean.FALSE);
            unidad.setEstatusPeriodo("CONDICIONADA");
            unidad.getMotivos().add(new MotivoDecisionDTO("SERIACION_NO_ACREDITADA", "ALTA",
                    "Requiere acreditar " + etiqueta,
                    "Requiere acreditar " + etiqueta + ", que se encuentra "
                            + unidad.getEstadoAntecedenteSeriacion() + ".",
                    "Consulta la situación de la UD antecedente antes de seleccionarla.", Boolean.TRUE));
        } else if (unidad.getEstadoSeriacion() == EstadoSeriacionUnidadDTO.EN_REVISION) {
            unidad.setCondicionada(Boolean.TRUE);
            unidad.setRecomendada(Boolean.FALSE);
            unidad.setBloqueada(Boolean.TRUE);
            unidad.setSeleccionable(Boolean.FALSE);
            unidad.setEstatusPeriodo("EN_REVISION");
            unidad.getMotivos().add(new MotivoDecisionDTO("SERIACION_EN_REVISION", "ALTA",
                    "Seriación en revisión", "No fue posible identificar la UD antecedente; requiere revisión.",
                    "Consulta la estructura curricular antes de seleccionarla.", Boolean.TRUE));
        } else if (unidad.getEstadoSeriacion() == EstadoSeriacionUnidadDTO.SERIACION_CUMPLIDA) {
            unidad.setCondicionada(Boolean.FALSE);
            if (!Boolean.TRUE.equals(unidad.getPrioritaria()) && !Boolean.TRUE.equals(unidad.getBloqueada())) {
                unidad.setRecomendada(Boolean.TRUE);
                unidad.setEstatusPeriodo("RECOMENDADA");
            }
            unidad.getMotivos().add(new MotivoDecisionDTO("SERIACION_CUMPLIDA", "INFORMACION",
                    "Seriación cumplida", "Seriación cumplida: " + claveAntecedente + " acreditada.",
                    "La UD puede considerarse conforme a la oferta disponible.", Boolean.FALSE));
        }
        unidad.setMensajeCorto(construirMensajeCorto(unidad));
        unidad.setMensajeDetallado(construirMensajeDetallado(unidad));
        unidad.setAccionSugerida(construirAccionSugerida(unidad));
    }

    private List<InscripcionMateriasDTO> construirMateriasSimuladas(InscripcionContextoDTO contextoBase,
            Map<Long, FichaDescProgramaDTO> programasPlan, List<InscripcionPreviaMateriasDTO> materiasEnCurso,
            Map<Long, UbicacionCurricular> ubicacionesPlan) {
        List<InscripcionMateriasDTO> simuladas = new ArrayList<InscripcionMateriasDTO>();
        if (programasPlan == null || programasPlan.isEmpty()) {
            return simuladas;
        }

        int semestreActual = obtenerSemestreActual(materiasEnCurso, contextoBase, null);
        int siguienteSemestre = semestreActual > 0 ? semestreActual + 1 : 0;
        Set<Long> idsAprobados = obtenerIdsProgramasAprobados(contextoBase);
        Set<String> clavesAprobadas = obtenerClavesProgramasAprobados(contextoBase);
        Set<Long> idsEnCurso = obtenerIdsEnCursoPorPlan(programasPlan, materiasEnCurso);
        Set<String> clavesEnCurso = obtenerClavesEnCurso(materiasEnCurso);
        for (FichaDescProgramaDTO programa : programasPlan.values()) {
            if (programa == null || programa.getIdPrograma() == null) {
                continue;
            }
            UbicacionCurricular ubicacion = ubicacionesPlan.get(programa.getIdPrograma().longValue());
            if (ubicacion == null || ubicacion.getSemestre() == null) {
                continue;
            }
            if (estaProgramaAcreditado(programa, idsAprobados, clavesAprobadas)) {
                continue;
            }
            if (idsEnCurso.contains(programa.getIdPrograma().longValue())
                    || (programa.getCvePrograma() != null && clavesEnCurso.contains(programa.getCvePrograma().toUpperCase()))) {
                continue;
            }

            int semestrePrograma = ubicacion.getSemestre().intValue();
            // La proyección respeta la alternancia de oferta. Si se cursa el
            // semestre 4, el siguiente periodo proyectado es el 5 y sólo se
            // consideran sus pares curriculares impares: 1, 3 y 5.
            boolean perteneceParidadProyectada = siguienteSemestre > 0
                    && semestrePrograma <= siguienteSemestre
                    && (semestrePrograma % 2) == (siguienteSemestre % 2);
            boolean esPendientePrevio = perteneceParidadProyectada && semestrePrograma < siguienteSemestre;
            if (!perteneceParidadProyectada) {
                continue;
            }

            // Una UD seriada sólo puede formar parte de una proyección si su
            // antecedente ya fue acreditado o se cursa actualmente (escenario
            // de acreditación de la carga vigente). La cadena posterior se
            // mantiene fuera de la oferta posible hasta que se cumpla ese paso.
            if (tieneAntecedentePendienteParaSimulacion(programa, idsAprobados, idsEnCurso)) {
                continue;
            }

            simuladas.add(construirMateriaSimulada(programa, contextoBase, ubicacion, esPendientePrevio));
        }
        return simuladas;
    }

    private boolean tieneAntecedentePendienteParaSimulacion(FichaDescProgramaDTO programa,
            Set<Long> idsAprobados, Set<Long> idsEnCurso) {
        if (programa == null || programa.getProgramaAntecedente() == null
                || programa.getProgramaAntecedente().getIdPrograma() == null) {
            return false;
        }
        Long antecedenteId = programa.getProgramaAntecedente().getIdPrograma().longValue();
        return !idsAprobados.contains(antecedenteId) && !idsEnCurso.contains(antecedenteId);
    }

    private InscripcionMateriasDTO construirMateriaSimulada(FichaDescProgramaDTO programa, InscripcionContextoDTO contextoBase,
            UbicacionCurricular ubicacion, boolean pendientePrevio) {
        InscripcionMateriasDTO materia = new InscripcionMateriasDTO();
        materia.setIdPrograma(programa.getIdPrograma() != null ? programa.getIdPrograma().longValue() : null);
        materia.setClavePrograma(programa.getCvePrograma());
        materia.setNombreTentativoPrograma(programa.getNombreTentativo());
        materia.setTipoPrograma(programa.getTipo());
        materia.setEstructura("Semestre " + ubicacion.getSemestre());
        materia.setSubestructura(ubicacion.getBloque() != null ? "Bloque " + ubicacion.getBloque() : null);
        materia.setIdProgramaAntecedente(programa.getProgramaAntecedente() != null
                && programa.getProgramaAntecedente().getIdPrograma() != null
                        ? programa.getProgramaAntecedente().getIdPrograma().longValue()
                        : null);
        materia.setEsMateriaSeriada(Boolean.valueOf(materia.getIdProgramaAntecedente() != null));
        materia.setCheck(Boolean.FALSE);
        materia.setDisabled(Boolean.FALSE);
        materia.setPeriodo(obtenerPeriodoEntero(contextoBase));
        materia.setIdPlan(contextoBase != null && contextoBase.getInscripcionPersona() != null
                ? contextoBase.getInscripcionPersona().getIdPlan()
                : null);
        materia.setNombrePlan(contextoBase != null && contextoBase.getInscripcionPersona() != null
                ? contextoBase.getInscripcionPersona().getPlan()
                : null);
        materia.setPerfil(pendientePrevio ? "SIMULACION_PENDIENTE_PREVIO" : "SIMULACION_SEMESTRE_SIGUIENTE");
        return materia;
    }

    private void enriquecerMotivosSimulacion(UnidadDecisionInscripcionDTO unidad, InscripcionMateriasDTO materia) {
        if (unidad == null || materia == null) {
            return;
        }
        if ("SIMULACION_PENDIENTE_PREVIO".equalsIgnoreCase(materia.getPerfil())) {
            agregarMotivoSiNoExiste(unidad, new MotivoDecisionDTO(
                    "SIMULACION_REINSCRIPCION_PENDIENTE",
                    "MEDIA",
                    "UD pendiente de ciclo académico anterior",
                    "La UD pertenece a un semestre previo y se incorpora como opción de reinscripción hipotética para regularizar la trayectoria académica.",
                    "Valora incluirla junto con la carga académica del semestre siguiente si las reglas normativas lo permiten.",
                    Boolean.FALSE));
        } else if ("SIMULACION_SEMESTRE_SIGUIENTE".equalsIgnoreCase(materia.getPerfil())) {
            agregarMotivoSiNoExiste(unidad, new MotivoDecisionDTO(
                    "SIMULACION_SEMESTRE_SIGUIENTE",
                    "BAJA",
                    "Proyección del semestre siguiente",
                    "La UD se muestra como parte del universo curricular del semestre siguiente en un escenario hipotético, sin depender todavía de oferta académica real.",
                    "Úsala para estimar la reinscripción esperada; la habilitación definitiva dependerá del proceso real.",
                    Boolean.FALSE));
        }
    }

    private boolean tieneInscripcionVigente(List<InscripcionPreviaMateriasDTO> materiasEnCurso) {
        return materiasEnCurso != null && !materiasEnCurso.isEmpty();
    }

    private boolean esMateriaSimulada(InscripcionMateriasDTO materia) {
        return materia != null && materia.getPerfil() != null
                && materia.getPerfil().toUpperCase().startsWith("SIMULACION_");
    }

    private boolean esMateriaBloqueadaParaAsistente(InscripcionMateriasDTO materia) {
        if (materia == null || !Boolean.TRUE.equals(materia.getDisabled())) {
            return false;
        }
        // Las UDs no simuladas llegaron desde la lista de materias disponibles
        // de inscripción. En esa lista, `disabled` sólo representa que la UI
        // tradicional fija o protege el control; no que la UD esté fuera de la
        // oferta. Las restricciones académicas reales se aplican después con
        // reglas normativas, bajas y seriación.
        return esMateriaSimulada(materia);
    }

    private Integer obtenerPeriodoEntero(InscripcionContextoDTO contextoBase) {
        String periodo = obtenerPeriodoActivo(contextoBase);
        return periodo != null ? parseEnteroSeguro(periodo) : null;
    }

    private Set<Long> obtenerIdsEnCursoPorPlan(Map<Long, FichaDescProgramaDTO> programasPlan,
            List<InscripcionPreviaMateriasDTO> materiasEnCurso) {
        Set<Long> ids = new HashSet<Long>();
        if (programasPlan == null || materiasEnCurso == null) {
            return ids;
        }
        for (InscripcionPreviaMateriasDTO materiaEnCurso : materiasEnCurso) {
            FichaDescProgramaDTO programa = resolverProgramaPlanPorMateriaEnCurso(programasPlan, materiaEnCurso);
            if (programa != null && programa.getIdPrograma() != null) {
                ids.add(programa.getIdPrograma().longValue());
            }
        }
        return ids;
    }

    private Set<String> obtenerClavesEnCurso(List<InscripcionPreviaMateriasDTO> materiasEnCurso) {
        Set<String> claves = new HashSet<String>();
        if (materiasEnCurso == null) {
            return claves;
        }
        for (InscripcionPreviaMateriasDTO materia : materiasEnCurso) {
            if (materia != null && materia.getClavePrograma() != null) {
                claves.add(materia.getClavePrograma().toUpperCase());
            }
        }
        return claves;
    }

    private PendientesPlanDTO construirPendientesPlan(AsistenteInscripcionContextoDTO contexto,
            InscripcionContextoDTO contextoBase, Map<Long, FichaDescProgramaDTO> programasPlan,
            CoberturaCurricularInfo cobertura, Map<Long, UbicacionCurricular> ubicacionesPlan,
            List<InscripcionPreviaMateriasDTO> materiasEnCurso) {
        PendientesPlanDTO dto = new PendientesPlanDTO();
        Set<Long> aprobadasPorId = obtenerIdsProgramasAprobados(contextoBase);
        Set<String> aprobadasPorClave = obtenerClavesProgramasAprobados(contextoBase);
        // Las omisiones históricas se calculan respecto del semestre que la
        // persona realmente cursa, no respecto del último semestre que exista
        // en la oferta o en el universo curricular.
        int semestreReferencia = obtenerSemestreActual(materiasEnCurso, contextoBase, contexto);
        Set<String> obligatoriasPendientes = new HashSet<String>();
        Set<String> electivasPendientes = new HashSet<String>();
        Set<String> unidadesConCreditoPendiente = new HashSet<String>();
        int creditos = 0;

        for (FichaDescProgramaDTO programa : programasPlan.values()) {
            if (programa == null || estaProgramaAcreditado(programa, aprobadasPorId, aprobadasPorClave)) {
                continue;
            }

            String tipo = programa.getTipo();
            if (InscripcionUtils.esMateriaObligatoria(tipo)) {
                obligatoriasPendientes.add(llavePrograma(programa));
            } else if (InscripcionUtils.esMateriaElectiva(tipo)) {
                electivasPendientes.add(llavePrograma(programa));
            }

            if (programa.getCreditos() != null && unidadesConCreditoPendiente.add(llavePrograma(programa))) {
                creditos += programa.getCreditos().intValue();
            }
        }

        int obligatorias = obligatoriasPendientes.size();
        int electivas = electivasPendientes.size();

        dto.setObligatoriasFaltantes(Integer.valueOf(obligatorias));
        dto.setOptativasFaltantes(Integer.valueOf(cobertura.getOptativasObligatoriasPendientes()));
        dto.setElectivasFaltantes(Integer.valueOf(electivas));
        dto.setCreditosFaltantes(Integer.valueOf(Math.max(0, creditos)));
        dto.setPendientesRegistroSemestresPrevios(Integer.valueOf(calcularPendientesRegistroSemestresPrevios(
                programasPlan, ubicacionesPlan, semestreReferencia, aprobadasPorId, aprobadasPorClave,
                obtenerIdsConHistorialNoOmitible(contexto))));
        dto.setPendientesRegistroSemestresPreviosDetalle(obtenerDetallePendientesRegistroSemestresPrevios(
                programasPlan, ubicacionesPlan, semestreReferencia, aprobadasPorId, aprobadasPorClave,
                obtenerIdsConHistorialNoOmitible(contexto)));

        List<UnidadDecisionInscripcionDTO> optativasRezagadas = contexto.getUnidades().stream()
                .filter(u -> InscripcionUtils.esMateriaOptativa(u.getTipoUd()))
                .filter(u -> !"OPCIONAL".equalsIgnoreCase(u.getEstatusPeriodo()))
                .filter(u -> !"ACREDITADA".equalsIgnoreCase(u.getEstatusHistorico()))
                .filter(u -> u.getSemestre() != null && u.getSemestre().intValue() < semestreReferencia)
                .collect(java.util.stream.Collectors.collectingAndThen(
                        java.util.stream.Collectors.toMap(u -> {
                            String clave = normalizarTexto(u.getClave());
                            return !clave.isEmpty() ? "CLAVE:" + clave : "ID:" + u.getUdId();
                        }, u -> u, (primera, repetida) -> primera, java.util.LinkedHashMap::new),
                        mapa -> new ArrayList<UnidadDecisionInscripcionDTO>(mapa.values())));

        dto.setOptativasRezagadas(Integer.valueOf(optativasRezagadas.size()));
        for (UnidadDecisionInscripcionDTO unidad : optativasRezagadas) {
            dto.getOptativasRezagadasDetalle().add(unidad.getClave() + " - " + unidad.getNombre());
        }

        if (obligatorias > 0) {
            dto.getPendientesRelevantes().add("Quedan " + obligatorias + " unidades didácticas obligatorias pendientes en el Programa educativo.");
        }
        if (cobertura.getOptativasObligatoriasPendientes() > 0) {
            dto.getPendientesRelevantes().add("Faltan " + cobertura.getOptativasObligatoriasPendientes()
                    + " unidades didácticas optativas para cubrir el mínimo requerido de " + inscripcionService.obtenerConfiguracionRestriccionesAcademicasGenerales().getOptativasRequeridasPlan() + ".");
        }
        if (electivas > 0) {
            dto.getPendientesRelevantes().add("Quedan " + electivas + " unidades didácticas electivas pendientes y forman parte obligatoria del cierre del Programa educativo.");
        }
        if (!optativasRezagadas.isEmpty()) {
            dto.getPendientesRelevantes().add("Se detectaron unidades didácticas pendientes de ciclos académicos anteriores.");
        }
        if (cobertura.getOptativasOpcionalesDisponibles() > 0) {
            dto.getPendientesRelevantes().add("Hay " + cobertura.getOptativasOpcionalesDisponibles()
                    + " unidades didácticas optativas disponibles como opcionales, porque ya se cubrió el mínimo requerido.");
        }

        return dto;
    }

    private int calcularPendientesRegistroSemestresPrevios(Map<Long, FichaDescProgramaDTO> programasPlan,
            Map<Long, UbicacionCurricular> ubicacionesPlan, int semestreReferencia, Set<Long> aprobadasPorId,
            Set<String> aprobadasPorClave, Set<Long> idsConHistorialNoOmitible) {
        if (programasPlan == null || ubicacionesPlan == null || semestreReferencia <= 1) {
            return 0;
        }
        int pendientes = 0;
        Map<String, Boolean> bloqueOptativoCubierto = new HashMap<String, Boolean>();
        Set<String> bloquesOptativos = new HashSet<String>();
        Set<String> obligatoriasPendientes = new HashSet<String>();

        for (FichaDescProgramaDTO programa : programasPlan.values()) {
            if (programa == null || programa.getIdPrograma() == null) {
                continue;
            }
            UbicacionCurricular ubicacion = ubicacionesPlan.get(programa.getIdPrograma().longValue());
            if (ubicacion == null || ubicacion.getSemestre() == null
                    || ubicacion.getSemestre().intValue() >= semestreReferencia) {
                continue;
            }
            if (idsConHistorialNoOmitible != null
                    && idsConHistorialNoOmitible.contains(programa.getIdPrograma().longValue())) {
                continue;
            }
            boolean acreditada = estaProgramaAcreditado(programa, aprobadasPorId, aprobadasPorClave);
            if (InscripcionUtils.esMateriaObligatoria(programa.getTipo())) {
                if (!acreditada) {
                    obligatoriasPendientes.add(llavePrograma(programa));
                }
            } else if (InscripcionUtils.esMateriaOptativa(programa.getTipo())) {
                String claveBloque = ubicacion.getSemestre() + ":" + (ubicacion.getBloque() != null ? ubicacion.getBloque() : 0);
                bloquesOptativos.add(claveBloque);
                if (acreditada) {
                    bloqueOptativoCubierto.put(claveBloque, Boolean.TRUE);
                }
            }
        }
        for (String bloque : bloquesOptativos) {
            if (!Boolean.TRUE.equals(bloqueOptativoCubierto.get(bloque))) {
                pendientes++;
            }
        }
        return pendientes + obligatoriasPendientes.size();
    }

    private Set<Long> obtenerIdsConHistorialNoOmitible(AsistenteInscripcionContextoDTO contexto) {
        Set<Long> ids = new HashSet<Long>();
        if (contexto == null || contexto.getUnidades() == null) {
            return ids;
        }
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad == null || unidad.getUdId() == null || unidad.getEstatusHistorico() == null) {
                continue;
            }
            String estatus = unidad.getEstatusHistorico().toUpperCase();
            if (estatus.contains("BAJA") || estatus.contains("NO_ACREDIT") || estatus.contains("REPROB")) {
                ids.add(unidad.getUdId());
            }
        }
        return ids;
    }

    private List<String> obtenerDetallePendientesRegistroSemestresPrevios(Map<Long, FichaDescProgramaDTO> programasPlan,
            Map<Long, UbicacionCurricular> ubicacionesPlan, int semestreReferencia, Set<Long> aprobadasPorId,
            Set<String> aprobadasPorClave, Set<Long> idsConHistorialNoOmitible) {
        List<String> detalle = new ArrayList<String>();
        Map<String, List<FichaDescProgramaDTO>> opcionesPorBloque = new HashMap<String, List<FichaDescProgramaDTO>>();
        Set<String> bloquesOptativosCubiertos = new HashSet<String>();
        for (FichaDescProgramaDTO programa : programasPlan.values()) {
            if (programa == null || programa.getIdPrograma() == null) {
                continue;
            }
            UbicacionCurricular ubicacion = ubicacionesPlan.get(programa.getIdPrograma().longValue());
            if (ubicacion == null || ubicacion.getSemestre() == null || ubicacion.getSemestre().intValue() >= semestreReferencia
                    || (idsConHistorialNoOmitible != null && idsConHistorialNoOmitible.contains(programa.getIdPrograma().longValue()))) {
                continue;
            }
            boolean acreditada = estaProgramaAcreditado(programa, aprobadasPorId, aprobadasPorClave);
            if (InscripcionUtils.esMateriaObligatoria(programa.getTipo()) && !acreditada) {
                detalle.add(etiquetaPendienteRegistro(ubicacion, programa));
            } else if (InscripcionUtils.esMateriaOptativa(programa.getTipo())) {
                String bloque = ubicacion.getSemestre() + ":" + (ubicacion.getBloque() != null ? ubicacion.getBloque() : 0);
                if (acreditada) {
                    bloquesOptativosCubiertos.add(bloque);
                } else {
                    List<FichaDescProgramaDTO> opciones = opcionesPorBloque.get(bloque);
                    if (opciones == null) {
                        opciones = new ArrayList<FichaDescProgramaDTO>();
                        opcionesPorBloque.put(bloque, opciones);
                    }
                    opciones.add(programa);
                }
            }
        }
        for (Map.Entry<String, List<FichaDescProgramaDTO>> entry : opcionesPorBloque.entrySet()) {
            if (bloquesOptativosCubiertos.contains(entry.getKey()) || entry.getValue().isEmpty()) {
                continue;
            }
            FichaDescProgramaDTO primera = entry.getValue().get(0);
            UbicacionCurricular ubicacion = ubicacionesPlan.get(primera.getIdPrograma().longValue());
            String opciones = entry.getValue().stream().map(FichaDescProgramaDTO::getCvePrograma)
                    .filter(cve -> cve != null && !cve.trim().isEmpty()).collect(java.util.stream.Collectors.joining(" o "));
            detalle.add("S" + ubicacion.getSemestre() + "/B" + ubicacion.getBloque() + ": " + opciones);
        }
        return detalle;
    }

    private String etiquetaPendienteRegistro(UbicacionCurricular ubicacion, FichaDescProgramaDTO programa) {
        return "S" + ubicacion.getSemestre() + "/B" + ubicacion.getBloque() + ": " + programa.getCvePrograma();
    }

    private RiesgoAcademicoDTO construirRiesgos(AsistenteInscripcionContextoDTO contexto,
            InscripcionContextoDTO contextoBase) {
        RiesgoAcademicoDTO dto = new RiesgoAcademicoDTO();
        DiagnosticoAcademicoDTO diagnostico = contexto.getDiagnosticoActual();
        PendientesPlanDTO pendientes = contexto.getPendientesPlan();

        if (diagnostico != null && valor(diagnostico.getMateriasReprobadasActivas()) > 0) {
            dto.getRiesgosInmediatos().add("Las unidades didácticas obligatorias reprobadas limitan la selección de unidades didácticas obligatorias del siguiente periodo académico.");
        }
        if (diagnostico != null && valor(diagnostico.getMateriasBloqueadasPorSeriacion()) > 0) {
            dto.getRiesgosInmediatos().add("La seriación de unidades didácticas pendiente bloquea la selección de unidades didácticas consecuentes del siguiente periodo académico.");
        }
        if (pendientes != null && valor(pendientes.getOptativasRezagadas()) > 0) {
            dto.getRiesgosMedianoPlazo().add("La omisión de registro y cursamiento de unidades didácticas optativas impide alcanzar el número de créditos totales en el Programa educativo y puede generar carga académica saturada.");
        }
        if (contexto.getPorcentajeCreditosCompletados() != null && contexto.getPorcentajeCreditosCompletados() < 50D) {
            dto.getRiesgosMedianoPlazo().add("El avance de créditos en el Programa educativo podría limitar la flexibilidad de carga académica en semestres posteriores.");
        }
        if (pendientes != null && valor(pendientes.getObligatoriasFaltantes()) > 6) {
            dto.getRiesgosMedianoPlazo().add("Las unidades didácticas obligatorias pendientes generan obligatoriedad de recursamiento e impacto en cargas académicas posteriores.");
        }
        if (pendientes != null && valor(pendientes.getElectivasFaltantes()) > 0
                && (valor(pendientes.getObligatoriasFaltantes()) > 0 || existenSeriadasPendientes(contextoBase))) {
            dto.getRiesgosMedianoPlazo().add("No podrás habilitar electivas del tramo final ni cerrar egreso mientras existan obligatorias o seriadas pendientes.");
        }
        if (aplicaEscenarioSoloOptativasPorReprobadasNoOfertadas(contextoBase)) {
            dto.getRiesgosInmediatos().add("Si tus UD reprobadas no se ofertan, el siguiente movimiento útil se reduce a UD optativas, con menor margen para avanzar en UD obligatorias.");
        }
        if (contextoBase.getMensajeLimiteReprobacionesAlcanzado() != null
                && !contextoBase.getMensajeLimiteReprobacionesAlcanzado().trim().isEmpty()) {
            dto.getRiesgosInmediatos().add("Existe un riesgo crítico por límite de intentos reprobados; el caso requiere revisión administrativa.");
        }
        if (existeBajaTemporal(contextoBase)) {
            dto.getRiesgosInmediatos().add("Tras una baja temporal, omitir la reinscripción inmediata puede agravar el rezago o comprometer la permanencia.");
            dto.getRiesgosMedianoPlazo().add("Una reincorporación tardía después de baja temporal puede concentrar obligatorias y optativas en periodos posteriores.");
        }
        agregarRiesgosPorPromedioPronosticado(dto, contexto.getPromedioPronosticado());

        int totalRiesgos = dto.getRiesgosInmediatos().size() + dto.getRiesgosMedianoPlazo().size();
        if (totalRiesgos >= 4) {
            dto.setNivelRiesgo("Alto");
        } else if (totalRiesgos >= 2) {
            dto.setNivelRiesgo("Medio");
        } else {
            dto.setNivelRiesgo("Bajo");
        }
        dto.setResumen(construirResumenRiesgos(dto));

        return dto;
    }

    private ProyeccionSiguientePeriodoDTO construirProyeccionSiguientePeriodo(AsistenteInscripcionContextoDTO contexto,
            List<InscripcionPreviaMateriasDTO> materiasEnCurso,
            InscripcionContextoDTO contextoBase, Map<Long, FichaDescProgramaDTO> programasPlan,
            Map<Long, UbicacionCurricular> ubicacionesPlan) {
        return construirProyeccionSiguientePeriodoV2(contexto, materiasEnCurso);
    }

    /**
     * Las expectativas son hipótesis de sólo lectura. Cada una parte de una
     * copia profunda del mismo contexto y vuelve a evaluar el motor V2.
     */
    private ProyeccionSiguientePeriodoDTO construirProyeccionSiguientePeriodoV2(AsistenteInscripcionContextoDTO contexto,
            List<InscripcionPreviaMateriasDTO> materiasEnCurso) {
        ProyeccionSiguientePeriodoDTO dto = new ProyeccionSiguientePeriodoDTO();
        if (contexto == null || contextoEvaluacionCurricularV2Adapter == null || evaluacionCurricularV2Service == null) {
            dto.setResumen("No es posible construir la expectativa: la evaluación curricular no está disponible.");
            return dto;
        }
        ContextoEvaluacionCurricularV2DTO base = contextoEvaluacionCurricularV2Adapter.construirDesdeAsistente(contexto);
        if (configuracionEvaluacionCurricularV2Service != null) {
            base.setVersionReglas(configuracionEvaluacionCurricularV2Service.obtenerConfiguracion().getVersionReglas());
        }
        Set<Long> enCurso = obtenerIdsMateriasEnCurso(contexto, materiasEnCurso);
        dto.getEscenarios().add(evaluarEscenarioExpectativaV2("Situación registrada", "Sin hipótesis: conserva los resultados registrados.", base, Collections.<Long>emptySet(), Collections.<Long>emptySet(), enCurso));
        if (enCurso.isEmpty()) {
            dto.setResumen("No hay UD en curso verificables para construir hipótesis de acreditación. Se muestra únicamente la situación registrada.");
            return dto;
        }
        dto.getEscenarios().add(evaluarEscenarioExpectativaV2("Si acredita la carga de UD actual", "Escenario conjunto: todas las UD actualmente en curso se consideran acreditadas; los demás registros se conservan.", base, enCurso, Collections.<Long>emptySet(), enCurso));
        for (Long id : enCurso) {
            dto.getEscenarios().add(evaluarEscenarioExpectativaV2("Si no acredita una UD en curso", "Hipótesis individual: sólo una UD en curso se considera no acreditada; las demás conservan su estado registrado.", base, Collections.<Long>emptySet(), Collections.singleton(id), enCurso));
        }
        dto.setResumen("Resultados hipotéticos de sólo lectura: no predicen calificaciones ni modifican historial, inscripción u oportunidades. La oferta futura requiere confirmación institucional.");
        return dto;
    }

    private ProyeccionSiguientePeriodoDTO construirExpectativaSeleccionadaV2(AsistenteInscripcionContextoDTO contexto,
            List<InscripcionPreviaMateriasDTO> materiasEnCurso, Set<Long> noAcreditadas) {
        ProyeccionSiguientePeriodoDTO dto = new ProyeccionSiguientePeriodoDTO();
        if (contexto == null || contextoEvaluacionCurricularV2Adapter == null || evaluacionCurricularV2Service == null) {
            dto.setResumen("No es posible actualizar la expectativa: la evaluación curricular no está disponible.");
            return dto;
        }
        ContextoEvaluacionCurricularV2DTO base = contextoEvaluacionCurricularV2Adapter.construirDesdeAsistente(contexto);
        if (configuracionEvaluacionCurricularV2Service != null) {
            base.setVersionReglas(configuracionEvaluacionCurricularV2Service.obtenerConfiguracion().getVersionReglas());
        }
        Set<Long> enCurso = obtenerIdsMateriasEnCurso(contexto, materiasEnCurso);
        dto.getEscenarios().add(evaluarEscenarioExpectativaV2("Situación registrada",
                "Sin hipótesis: conserva los resultados registrados.", base, Collections.<Long>emptySet(),
                Collections.<Long>emptySet(), enCurso));
        if (enCurso.isEmpty()) {
            dto.setResumen("No hay UD en curso verificables para construir hipótesis de acreditación.");
            return dto;
        }
        Set<Long> reprobadas = new HashSet<Long>(noAcreditadas);
        reprobadas.retainAll(enCurso);
        Set<Long> acreditadas = new HashSet<Long>(enCurso);
        acreditadas.removeAll(reprobadas);
        dto.getEscenarios().add(evaluarEscenarioExpectativaV2("Si acreditas toda tu carga",
                "Escenario conjunto: todas las UD en curso se consideran acreditadas.", base, enCurso,
                Collections.<Long>emptySet(), enCurso));
        dto.getEscenarios().add(evaluarEscenarioExpectativaV2("Si no acreditas las UD seleccionadas",
                "Escenario conjunto: las UD seleccionadas se consideran no acreditadas y las demás UD en curso se consideran acreditadas.",
                base, acreditadas, reprobadas, enCurso));
        dto.setResumen("Resultados hipotéticos: la consulta no modifica historial ni formaliza inscripción. La oferta futura requiere confirmación institucional.");
        return dto;
    }

    private EscenarioProyeccionDTO evaluarEscenarioExpectativaV2(String nombre, String descripcion,
            ContextoEvaluacionCurricularV2DTO base, Set<Long> acreditadas, Set<Long> reprobadas, Set<Long> enCurso) {
        EscenarioProyeccionDTO escenario = new EscenarioProyeccionDTO();
        escenario.setNombre(nombre);
        escenario.setDescripcion(descripcion);
        escenario.setMateriasOfertadas(Integer.valueOf(enCurso.size()));
        escenario.setSituacionBase(base.getSituacionAcademicaOrigen());
        escenario.setPeriodoSimulado(base.getPeriodoNormativo());
        escenario.setPeriodoElegibilidad(base.getPeriodoNormativo());
        escenario.setVersionReglas(base.getVersionReglas());
        escenario.setCorteDatos("Corte de las fuentes consultadas en el contexto registrado");
        if (!acreditadas.isEmpty()) escenario.getSupuestos().add("En este supuesto se consideran acreditadas las UD en curso indicadas; el resto conserva su estado registrado.");
        if (!reprobadas.isEmpty()) escenario.getSupuestos().add("Sólo la UD indicada se supone no acreditada; las demás UD en curso conservan su estado registrado.");
        if (acreditadas.isEmpty() && reprobadas.isEmpty()) escenario.getSupuestos().add("Referencia registrada: no es un resultado futuro.");
        try {
            ContextoEvaluacionCurricularV2DTO hipotetico = copiarContextoExpectativa(base);
            for (UnidadEvaluacionCurricularV2DTO unidad : hipotetico.getUnidades()) {
                if (unidad == null || unidad.getIdPrograma() == null) continue;
                if (acreditadas.contains(unidad.getIdPrograma())) {
                    unidad.setEstado(EstadoUnidadCurricularV2.ACREDITADA);
                    unidad.setCausa(null);
                    unidad.setReprobacionVigenteConocida(Boolean.FALSE);
                    unidad.setReprobacionPeriodoPrevioConocida(Boolean.FALSE);
                    unidad.setAcreditadaDurantePeriodo(Boolean.TRUE);
                }
                if (reprobadas.contains(unidad.getIdPrograma())) {
                    unidad.setEstado(EstadoUnidadCurricularV2.REPROBADA);
                    unidad.setCausa(CausaPendienteUnidadV2.REPROBACION);
                    // El resultado supuesto constituye la evidencia vigente del escenario,
                    // sin alterar los registros académicos de origen.
                    unidad.setReprobacionVigenteConocida(Boolean.TRUE);
                    unidad.setReprobacionPeriodoPrevioConocida(Boolean.TRUE);
                    unidad.setAcreditadaDurantePeriodo(Boolean.FALSE);
                }
            }
            ResultadoEvaluacionCurricularV2DTO resultado = evaluacionCurricularV2Service.evaluarSombra(hipotetico);
            escenario.setResultadoHipotetico(resultado.getSituacionAcademicaCalculada());
            escenario.setReprobadasVigentes(resultado.getCantidadReprobadasVigentes());
            Set<Long> universoEvaluado = new HashSet<Long>();
            Set<Long> habilitadas = new HashSet<Long>();
            Set<Long> restringidas = new HashSet<Long>();
            for (DecisionUnidadCurricularV2DTO decision : resultado.getDecisiones()) {
                if (decision == null || decision.getIdPrograma() == null) continue;
                // Una misma UD puede tener varios motivos; los indicadores cuentan UD distintas.
                universoEvaluado.add(decision.getIdPrograma());
                if (Boolean.TRUE.equals(decision.getHabilitada())) {
                    habilitadas.add(decision.getIdPrograma());
                } else {
                    restringidas.add(decision.getIdPrograma());
                }
            }
            escenario.setMateriasEvaluadas(Integer.valueOf(universoEvaluado.size()));
            escenario.setMateriasHabilitadas(Integer.valueOf(habilitadas.size()));
            escenario.setMateriasBloqueadas(Integer.valueOf(restringidas.size()));
            escenario.setCargaMaximaNormativa(resultado.getEvaluacionCargaAcademica() != null
                    ? resultado.getEvaluacionCargaAcademica().getCargaMaximaNormativa() : null);
            escenario.setRestricciones(new ArrayList<CodigoMotivoCurricularV2>(resultado.getRestricciones()));
            escenario.getRecomendaciones().add("Situación hipotética: "
                    + etiquetaSituacionEstudiante(resultado.getSituacionAcademicaCalculada())
                    + ". Reprobadas vigentes: " + resultado.getCantidadReprobadasVigentes() + ".");
            if (!resultado.getRestricciones().isEmpty()) {
                escenario.getRecomendaciones().add("Existen restricciones curriculares vigentes que deben revisarse antes de integrar la siguiente carga.");
            }
        } catch (RuntimeException ex) {
            escenario.setResultadoHipotetico("NO_DETERMINADO");
            escenario.setMateriasHabilitadas(null);
            escenario.setMateriasBloqueadas(null);
            escenario.getRecomendaciones().add("La evaluación del escenario no pudo completarse; no se presenta una conclusión sin sustento actual.");
        }
        return escenario;
    }

    private static String etiquetaSituacionEstudiante(String situacion) {
        if ("REGULAR".equalsIgnoreCase(situacion)) return "situación regular";
        if ("IRREGULAR".equalsIgnoreCase(situacion)) return "situación con irregularidad";
        return "situación pendiente de determinación";
    }

    static ContextoEvaluacionCurricularV2DTO copiarContextoExpectativa(ContextoEvaluacionCurricularV2DTO contexto) {
        return SerializationUtils.clone(contexto);
    }

    private ProyeccionSiguientePeriodoDTO construirProyeccionSiguientePeriodoLegacy(AsistenteInscripcionContextoDTO contexto,
            List<InscripcionPreviaMateriasDTO> materiasEnCurso,
            InscripcionContextoDTO contextoBase, Map<Long, FichaDescProgramaDTO> programasPlan,
            Map<Long, UbicacionCurricular> ubicacionesPlan) {
        ProyeccionSiguientePeriodoDTO dto = new ProyeccionSiguientePeriodoDTO();
        int semestreActual = obtenerSemestreActual(materiasEnCurso, contextoBase, contexto);
        int siguienteSemestre = semestreActual > 0 ? semestreActual + 1 : semestreActual;
        Set<Long> aprobadasPorId = obtenerIdsProgramasAprobados(contextoBase);
        Set<Long> enCursoPorId = obtenerIdsMateriasEnCurso(contexto, materiasEnCurso);
        // En cursamiento, la oferta publicada del periodo objetivo integra el
        // universo proyectable. No se descartan UDs por paridad: V2 conserva
        // la decisión académica aplicable a cada unidad ofertada.
        int universoProyectable = Boolean.TRUE.equals(contexto.getInscripcionVigente())
                ? contarUnidadesProyectablesContexto(contexto)
                : contarUnidadesSemestre(contexto, siguienteSemestre);

        EscenarioProyeccionDTO escenarioAcreditaActual = new EscenarioProyeccionDTO();
        escenarioAcreditaActual.setNombre("Si acredita la carga de Unidades Didácticas (UD) actual");
        escenarioAcreditaActual.setDescripcion("Asume acreditación de la carga de UD actualmente inscrita y calcula el panorama inmediato del siguiente semestre.");
        escenarioAcreditaActual.setMateriasOfertadas(Integer.valueOf(universoProyectable));
        if (universoProyectable > 0) {
            int habilitadasAcreditando = contarUnidadesHabilitadasProyeccion(contexto, contextoBase, siguienteSemestre,
                    aprobadasPorId, enCursoPorId, true, programasPlan, ubicacionesPlan);
            int bloqueadasAcreditando = contarUnidadesBloqueadasProyeccion(contexto, contextoBase, siguienteSemestre,
                    aprobadasPorId, enCursoPorId, true, programasPlan, ubicacionesPlan);
            escenarioAcreditaActual.setMateriasHabilitadas(Integer.valueOf(habilitadasAcreditando));
            escenarioAcreditaActual.setMateriasBloqueadas(Integer.valueOf(bloqueadasAcreditando));
        } else {
            escenarioAcreditaActual.setMateriasHabilitadas(null);
            escenarioAcreditaActual.setMateriasBloqueadas(null);
            escenarioAcreditaActual.getRecomendaciones().add(
                    Boolean.TRUE.equals(contexto.getInscripcionVigente())
                            ? "No fue posible estimar el semestre siguiente con la malla curricular del Programa educativo."
                            : "No es posible estimar numéricamente las UD del siguiente semestre con la oferta vigente; la proyección requiere el universo del periodo posterior.");
        }
        escenarioAcreditaActual.getRecomendaciones().add(
                "Los indicadores muestran la habilitación curricular proyectada; la oferta del siguiente periodo se confirmará cuando sea publicada.");
        escenarioAcreditaActual.getRecomendaciones().add("Acreditar la carga académica vigente amplía el acceso al siguiente semestre.");
        if (existeBajaTemporal(contextoBase)) {
            escenarioAcreditaActual.getRecomendaciones().add("Si vienes de baja temporal, formaliza la reinscripción inmediata y ordena primero las unidades pendientes de acreditar.");
        }
        if (aplicaEscenarioSoloOptativasPorReprobadasNoOfertadas(contextoBase)) {
            escenarioAcreditaActual.getRecomendaciones().add("Mientras tus UD reprobadas no reaparezcan en oferta, usa UD optativas para conservar actividad sin abrir UD obligatorias nuevas.");
        }
        if (existenOptativasRezagadasHistoricas(contexto)) {
            escenarioAcreditaActual.getRecomendaciones().add("Aun acreditando la carga académica actual, conviene atender UD optativas rezagadas.");
        }
        if (contexto.getPendientesPlan() != null && valor(contexto.getPendientesPlan().getElectivasFaltantes()) > 0) {
            escenarioAcreditaActual.getRecomendaciones().add("Conviene reservar margen para cubrir UD electivas faltantes sin saturar el cierre del Programa educativo.");
        }

        EscenarioProyeccionDTO escenarioRepruebaCritica = new EscenarioProyeccionDTO();
        escenarioRepruebaCritica.setNombre("Si no acredita la carga de Unidades Didácticas (UD) actual");
        escenarioRepruebaCritica.setDescripcion("Escenario conservador donde no se acredita entre una y tres UD obligatorias o seriadas en curso.");
        escenarioRepruebaCritica.setMateriasOfertadas(Integer.valueOf(universoProyectable));
        int habilitadasAcreditando = 0;
        int bloqueadasAcreditando = 0;
        int habilitadasReprobando = 0;
        int bloqueadasReprobando = 0;
        if (universoProyectable > 0) {
            habilitadasAcreditando = valor(escenarioAcreditaActual.getMateriasHabilitadas());
            bloqueadasAcreditando = valor(escenarioAcreditaActual.getMateriasBloqueadas());
            habilitadasReprobando = contarUnidadesHabilitadasProyeccion(contexto, contextoBase, siguienteSemestre,
                    aprobadasPorId, enCursoPorId, false, programasPlan, ubicacionesPlan);
            bloqueadasReprobando = contarUnidadesBloqueadasProyeccion(contexto, contextoBase, siguienteSemestre,
                    aprobadasPorId, enCursoPorId, false, programasPlan, ubicacionesPlan);
            escenarioRepruebaCritica.setMateriasHabilitadas(Integer.valueOf(habilitadasReprobando));
            escenarioRepruebaCritica.setMateriasBloqueadas(Integer.valueOf(bloqueadasReprobando));
        } else {
            escenarioRepruebaCritica.setMateriasHabilitadas(null);
            escenarioRepruebaCritica.setMateriasBloqueadas(null);
            escenarioRepruebaCritica.getRecomendaciones().add(
                    Boolean.TRUE.equals(contexto.getInscripcionVigente())
                            ? "La diferencia entre acreditar o reprobar una UD crítica no puede cuantificarse porque la malla curricular no expone el semestre inmediato siguiente."
                            : "La diferencia entre acreditar o reprobar una UD crítica no puede cuantificarse con la oferta actual, porque el siguiente semestre no está representado en este contexto.");
        }
        escenarioRepruebaCritica.getRecomendaciones().add(
                "Los indicadores muestran la habilitación curricular proyectada; la oferta del siguiente periodo se confirmará cuando sea publicada.");
        if (habilitadasReprobando < habilitadasAcreditando || bloqueadasReprobando > bloqueadasAcreditando) {
            escenarioRepruebaCritica.getRecomendaciones().add(
                    "No acreditar una UD de la carga actual reduce las alternativas habilitadas o puede generar bloqueos por seriación en el siguiente semestre.");
            escenarioRepruebaCritica.getRecomendaciones().add(
                    "Conviene identificar y asegurar la acreditación de las UD obligatorias o seriadas con impacto curricular.");
        } else {
            escenarioRepruebaCritica.getRecomendaciones().add(
                    "Con las relaciones de seriación registradas no se anticipan bloqueos adicionales en el siguiente semestre; cualquier UD no acreditada deberá regularizarse cuando exista oferta.");
        }
        if (existeBajaTemporal(contextoBase)) {
            escenarioRepruebaCritica.getRecomendaciones().add("Con antecedente de baja temporal, un nuevo rezago puede volver más rígida la reincorporación del siguiente periodo.");
        }
        if (aplicaEscenarioSoloOptativasPorReprobadasNoOfertadas(contextoBase)) {
            escenarioRepruebaCritica.getRecomendaciones().add("Si continúan sin ofertarse las UD reprobadas, el margen de maniobra seguirá restringido principalmente a UD optativas.");
        }
        if (existenOptativasRezagadasHistoricas(contexto)) {
            escenarioRepruebaCritica.getRecomendaciones().add("Si además se postergan UD optativas rezagadas, el siguiente periodo tendrá menor flexibilidad de carga académica.");
        }

        List<UnidadDecisionInscripcionDTO> unidadesRegularizacion = obtenerUnidadesRegularizacion(contexto);

        dto.getEscenarios().add(escenarioAcreditaActual);
        dto.getEscenarios().add(escenarioRepruebaCritica);
        if (!unidadesRegularizacion.isEmpty() || existeBajaTemporal(contextoBase)) {
            EscenarioProyeccionDTO escenarioRegulariza = new EscenarioProyeccionDTO();
            escenarioRegulariza.setNombre("Regularización de situación académica");
            escenarioRegulariza.setDescripcion("Escenario enfocado en atender UD con pendiente académico real para fortalecer la trayectoria.");
            escenarioRegulariza.setMateriasHabilitadas(Integer.valueOf(unidadesRegularizacion.size()));
            escenarioRegulariza.setMateriasBloqueadas(Integer.valueOf(contarUnidadesBloqueadas(unidadesRegularizacion)));
            if (tieneUnidadesNoAcreditadas(unidadesRegularizacion)) {
                escenarioRegulariza.getRecomendaciones().add("Conviene atender primero las UD obligatorias por acreditar.");
            }
            if (existenOptativasRezagadasHistoricas(contexto)) {
                escenarioRegulariza.getRecomendaciones().add("Incorpora las UD optativas requeridas de semestres previos que permanecen pendientes.");
            }
            if (existeBajaTemporal(contextoBase)) {
                escenarioRegulariza.getRecomendaciones().add("Ordena la reincorporación sobre las pendientes históricas para evitar que la baja temporal extienda el rezago.");
            }
            dto.getEscenarios().add(escenarioRegulariza);
        }
        dto.setResumen(existeBajaTemporal(contextoBase)
                ? (Boolean.TRUE.equals(contexto.getInscripcionVigente())
                        ? "La proyección es hipotética y usa el universo curricular del siguiente semestre, el efecto de acreditar o no la carga académica actual, los rezagos curriculares y la necesidad de reincorporación oportuna tras baja temporal."
                        : "La proyección toma en cuenta la oferta vigente, el efecto de acreditar o no la carga académica actual, los rezagos curriculares y la necesidad de reincorporación oportuna tras baja temporal.")
                : (Boolean.TRUE.equals(contexto.getInscripcionVigente())
                        ? "La proyección es hipotética y usa el universo curricular del siguiente semestre junto con el efecto de acreditar o no la carga académica actual y los rezagos curriculares."
                        : "La proyección toma en cuenta la oferta vigente, el efecto de acreditar o no la carga académica actual y los rezagos curriculares."));
        return dto;
    }

    private OportunidadAcademicaDTO construirOportunidades(AsistenteInscripcionContextoDTO contexto) {
        OportunidadAcademicaDTO dto = new OportunidadAcademicaDTO();

        List<UnidadDecisionInscripcionDTO> estrategicas = contexto.getUnidades().stream()
                .filter(u -> !u.getDesbloquea().isEmpty())
                .collect(java.util.stream.Collectors.toList());
        for (UnidadDecisionInscripcionDTO unidad : estrategicas) {
            dto.getMateriasEstrategicas().add(unidad.getClave() + " - " + unidad.getNombre());
        }

        if (contexto.getPendientesPlan() != null && valor(contexto.getPendientesPlan().getOptativasRezagadas()) > 0) {
            dto.getOportunidades().add("Hay oportunidad de regularizar UD optativas rezagadas antes de que se concentren al cierre del Programa educativo.");
        }
        if (!estrategicas.isEmpty()) {
            dto.getOportunidades().add("Existen UD seriadas cuyo registro oportuno favorece el avance en la trayectoria académica.");
        }
        if (contexto.getDiagnosticoActual() != null && Boolean.TRUE.equals(contexto.getDiagnosticoActual().getRegular())) {
            dto.getOportunidades().add("La situación académica regular permite avanzar en la trayectoria académica.");
        }
        agregarOportunidadesPorPromedioPronosticado(dto, contexto.getPromedioPronosticado());

        dto.setResumen(dto.getOportunidades().isEmpty()
                ? "No se detectaron oportunidades académicas adicionales con la información actual."
                : "Se identificaron oportunidades para equilibrar avance, regularización y fortalecimiento de la trayectoria académica.");
        return dto;
    }

    private String resolverEstatusHistorico(InscripcionMateriasDTO materia, InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase.getEstadoAcademico();

        if (contieneMateriaCursadaAprobada(estado, materia)) {
            return "ACREDITADA";
        }
        if (contieneMateriaBaja(estado, materia)) {
            return "BAJA";
        }
        if (contieneMateriaReprobada(estado, materia)) {
            return "NO_ACREDITADA";
        }
        return "NO_INSCRITA";
    }

    private String resolverEstatusPeriodo(InscripcionMateriasDTO materia, InscripcionContextoDTO contextoBase) {
        if (esMateriaBloqueadaParaAsistente(materia)) {
            if (contieneMateriaBaja(contextoBase.getEstadoAcademico(), materia)) {
                return "BAJA";
            }
            if (contieneMateriaReprobada(contextoBase.getEstadoAcademico(), materia)) {
                return "NO_ACREDITADA";
            }
            if (debeMostrarseComoPorCursar(materia, contextoBase)) {
                return "POR_CURSAR";
            }
            return "BLOQUEADA";
        }
        if (Boolean.TRUE.equals(esPrioritaria(materia, contextoBase))) {
            return "PRIORITARIA";
        }
        if (Boolean.TRUE.equals(esCondicionada(materia, contextoBase))) {
            return "CONDICIONADA";
        }
        if (Boolean.TRUE.equals(esRecomendada(materia, contextoBase))) {
            return "RECOMENDADA";
        }
        return "ELEGIBLE";
    }

    private Boolean esPrioritaria(InscripcionMateriasDTO materia, InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase.getEstadoAcademico();
        // Una optativa con baja sigue siendo una alternativa curricular: puede
        // retomarse en cualquiera de sus bloques ofertados, pero no integra una
        // carga mínima obligatoria.
        if (InscripcionUtils.esMateriaOptativa(materia.getTipoPrograma())) {
            return Boolean.FALSE;
        }
        if (esMateriaConBajaParcial(materia, contextoBase)) {
            return Boolean.TRUE;
        }
        if (estado == null || Boolean.TRUE.equals(estado.getEsNuevoIngreso()) || Boolean.TRUE.equals(estado.getEsRegular())) {
            return Boolean.FALSE;
        }

        if (!esMateriaReprobada(materia, estado)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    private Boolean esRecomendada(InscripcionMateriasDTO materia, InscripcionContextoDTO contextoBase) {
        return !esMateriaBloqueadaParaAsistente(materia)
                && !Boolean.TRUE.equals(esPrioritaria(materia, contextoBase));
    }

    private Boolean esCondicionada(InscripcionMateriasDTO materia, InscripcionContextoDTO contextoBase) {
        // Se resuelve despues contra el universo completo del plan.
        return Boolean.FALSE;
    }

    private Boolean esBloqueada(InscripcionMateriasDTO materia, InscripcionContextoDTO contextoBase) {
        return esMateriaBloqueadaParaAsistente(materia);
    }

    private String resolverPrioridad(InscripcionMateriasDTO materia, InscripcionContextoDTO contextoBase) {
        if (esMateriaBloqueadaParaAsistente(materia)) {
            return "NINGUNA";
        }
        if (Boolean.TRUE.equals(esPrioritaria(materia, contextoBase))) {
            return "ALTA";
        }
        if (Boolean.TRUE.equals(esCondicionada(materia, contextoBase))) {
            return "MEDIA";
        }
        return "BAJA";
    }

    private List<MotivoDecisionDTO> construirMotivos(InscripcionMateriasDTO materia, InscripcionContextoDTO contextoBase) {
        List<MotivoDecisionDTO> motivos = new ArrayList<MotivoDecisionDTO>();

        if (contieneMateriaBaja(contextoBase != null ? contextoBase.getEstadoAcademico() : null, materia)) {
            motivos.add(new MotivoDecisionDTO(
                    "UD_CON_BAJA",
                    "ALTA",
                    "UD con baja registrada",
                    "La UD registra una baja temporal o parcial en tu trayectoria académica; para efectos de seguimiento académico se considera no presentada.",
                    "Valida la reincorporación oportuna y el momento correcto para reinscribirla.",
                    Boolean.FALSE));
        }

        if (Boolean.TRUE.equals(esPrioritaria(materia, contextoBase))) {
            if (esMateriaConBajaParcial(materia, contextoBase)) {
                motivos.add(new MotivoDecisionDTO(
                        "REINSCRIPCION_BAJA_PARCIAL",
                        "ALTA",
                        "Debe atenderse por baja parcial",
                        "La UD fue dada de baja parcial y volvió a ofertarse, por lo que debe reinscribirse con prioridad.",
                        "Inclúyela antes de complementar tu carga académica con otras UD permitidas.",
                        Boolean.FALSE));
            } else {
            motivos.add(new MotivoDecisionDTO(
                    "REINSCRIPCION_REPROBADA",
                    "ALTA",
                    "No acreditada; debe atenderse primero",
                    "La UD no fue acreditada y está disponible en este periodo, por lo que tiene prioridad de reinscripción.",
                    "Inclúyela dentro de tu carga mínima.",
                    Boolean.FALSE));
            }
        }

        // Un bloqueo visual de una UD que pertenece a la oferta dinámica no la
        // vuelve inválida: el proceso la puede fijar como parte de la carga.
        if (esMateriaBloqueadaParaAsistente(materia) && !esReprobadaOfertadaFijada(materia, contextoBase)) {
            motivos.add(new MotivoDecisionDTO(
                    "NO_SELECCIONABLE",
                    "ALTA",
                    "No disponible para selección",
                    "La UD no puede seleccionarse en el periodo actual por restricciones académicas o administrativas.",
                    "Revisa el detalle normativo de la UD.",
                    Boolean.TRUE));
        }

        if (esMateriaSemestreAlto(materia) && porcentajeInsuficiente(contextoBase)) {
            motivos.add(new MotivoDecisionDTO(
                    "CREDITOS_INSUFICIENTES_SEMESTRE_ALTO",
                    "ALTA",
                    "Créditos insuficientes",
                    "No cumples el porcentaje mínimo de créditos para cursar esta UD del semestre actual.",
                    "Incrementa tu avance de créditos antes de intentar inscribirla.",
                    Boolean.TRUE));
        }

        if (esMateriaOctavo(materia) && existenSeriadasPendientes(contextoBase)) {
            motivos.add(new MotivoDecisionDTO(
                    "OCTAVO_BLOQUEADO_POR_SERIADAS",
                    "ALTA",
                    "Octavo semestre bloqueado",
                    "Debes aprobar las UD seriadas pendientes de tercero a sexto semestre antes de avanzar.",
                    "Prioriza las UD seriadas pendientes.",
                    Boolean.TRUE));
        }

        return motivos;
    }

    private String construirMensajeCorto(UnidadDecisionInscripcionDTO ud) {
        return ud.getMotivos() == null || ud.getMotivos().isEmpty()
                ? "Disponible para inscripción."
                : ud.getMotivos().get(0).getMensajeCorto();
    }

    private String construirMensajeDetallado(UnidadDecisionInscripcionDTO ud) {
        return ud.getMotivos() == null || ud.getMotivos().isEmpty()
                ? "La UD puede cursarse en el periodo actual."
                : ud.getMotivos().get(0).getMensajeDetallado();
    }

    private String construirAccionSugerida(UnidadDecisionInscripcionDTO ud) {
        if (Boolean.TRUE.equals(ud.getPrioritaria())) {
            if (ud.getTipoUd() != null && InscripcionUtils.esMateriaOptativa(ud.getTipoUd())) {
                return Boolean.TRUE.equals(ud.getOfertada()) ? "Inclúyela en tu carga de regularización."
                        : "Inclúyela en tu carga cuando tenga oferta.";
            }
            return "Inclúyela en tu carga mínima.";
        }
        if ("REQUERIDA".equalsIgnoreCase(ud.getEstatusPeriodo())) {
            return "Considérala dentro de tu planeación porque sigue siendo necesaria para cubrir el Programa educativo.";
        }
        if ("ALTERNATIVA".equalsIgnoreCase(ud.getEstatusPeriodo())) {
            return "Puedes recursarla, pero no estás obligado a cursar esa misma UD electiva para continuar con otra válida.";
        }
        if ("OPCIONAL".equalsIgnoreCase(ud.getEstatusPeriodo())) {
            return "Puedes incluirla si tu carga lo permite; no es necesaria para cubrir la carga mínima del periodo.";
        }
        if (Boolean.TRUE.equals(ud.getBloqueada())) {
            return "Revisa el motivo de bloqueo y regulariza la condición requerida.";
        }
        if (Boolean.TRUE.equals(ud.getRecomendada())) {
            return "Conviene incluirla para fortalecer tu avance curricular.";
        }
        return "Puedes incorporarla a tu selección.";
    }

    private String construirRiesgo(UnidadDecisionInscripcionDTO ud) {
        if (Boolean.TRUE.equals(ud.getPrioritaria())) {
            return "Podrías retrasar tu regularización académica si no la inscribes.";
        }
        if ("REQUERIDA".equalsIgnoreCase(ud.getEstatusPeriodo())) {
            return "Podrías dejar pendiente un componente obligatorio del Programa educativo si la sigues postergando.";
        }
        if (ud.getRequiere() != null && !ud.getRequiere().isEmpty()) {
            return "Podrías afectar el desbloqueo de UD consecuentes.";
        }
        return "";
    }

    private boolean debeMostrarseComoPorCursar(InscripcionMateriasDTO materia, InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        return estado != null
                && Boolean.TRUE.equals(estado.getEsRegular())
                && !contieneMateriaReprobada(estado, materia)
                && !contieneMateriaBaja(estado, materia)
                && !Boolean.TRUE.equals(esPrioritaria(materia, contextoBase));
    }

    private Integer obtenerCreditosMateria(InscripcionMateriasDTO materia, EstadoAcademicoDTO estado,
            Map<Long, Integer> creditosPorPrograma) {
        if (materia.getIdPrograma() != null && creditosPorPrograma.containsKey(materia.getIdPrograma())) {
            return creditosPorPrograma.get(materia.getIdPrograma());
        }
        if (estado == null || estado.getMateriasCursadas() == null) {
            return null;
        }
        for (InscripcionMateriasCursadasDTO cursada : estado.getMateriasCursadas()) {
            if (esMismaMateria(materia.getIdPrograma(), cursada.getIdPrograma(), materia.getClavePrograma(),
                    cursada.getClavePrograma())) {
                return cursada.getCreditos();
            }
        }
        return null;
    }

    private Map<Long, Integer> construirCreditosPorPrograma(Map<Long, FichaDescProgramaDTO> programasPlan,
            InscripcionContextoDTO contextoBase) {
        Map<Long, Integer> creditosPorPrograma = new HashMap<Long, Integer>();
        for (FichaDescProgramaDTO programa : programasPlan.values()) {
            if (programa.getIdPrograma() != null && programa.getCreditos() != null) {
                creditosPorPrograma.put(programa.getIdPrograma().longValue(), programa.getCreditos());
            }
        }
        return creditosPorPrograma;
    }

    private Integer calcularCreditosAcumulados(EstadoAcademicoDTO estado, int optativasRequeridas) {
        if (estado == null || estado.getMateriasCursadas() == null) {
            return 0;
        }

        int suma = 0;
        Set<String> optativasContadas = new LinkedHashSet<String>();
        for (InscripcionMateriasCursadasDTO cursada : estado.getMateriasCursadas()) {
            if (cursada == null || cursada.getCreditos() == null || !materiaCursadaAprobada(cursada)) {
                continue;
            }
            if (InscripcionUtils.esMateriaOptativa(cursada.getTipoPrograma())) {
                if (cursada.isOptativaAdicional()) {
                    continue;
                }
                String clave = claveContableOptativa(cursada);
                if (!optativasContadas.contains(clave) && optativasContadas.size() >= optativasRequeridas) {
                    continue;
                }
                optativasContadas.add(clave);
            }
            suma += cursada.getCreditos();
        }
        return suma;
    }

    private int obtenerOptativasRequeridas() {
        ConfiguracionEvaluacionCurricularV2DTO configuracion = configuracionEvaluacionCurricularV2Service
                .obtenerConfiguracion();
        if (configuracion == null || configuracion.getParametrosCurriculares() == null
                || configuracion.getParametrosCurriculares().getOptativasRequeridas() == null) {
            return 8;
        }
        return configuracion.getParametrosCurriculares().getOptativasRequeridas().intValue();
    }

    private String claveContableOptativa(InscripcionMateriasCursadasDTO cursada) {
        if (cursada.getClavePrograma() != null && !cursada.getClavePrograma().trim().isEmpty()) {
            return cursada.getClavePrograma().trim().toUpperCase();
        }
        return cursada.getIdPrograma() == null ? "SIN_CLAVE" : String.valueOf(cursada.getIdPrograma());
    }

    private int calcularTotalReprobadasAcumuladas(EstadoAcademicoDTO estado) {
        return contarReprobadasReales(estado);
    }

    private Double calcularPromedioPronosticado(InscripcionContextoDTO contextoBase) {
        if (contextoBase == null || contextoBase.getEstadoAcademico() == null
                || contextoBase.getEstadoAcademico().getMateriasCursadas() == null) {
            return null;
        }

        double suma = 0D;
        int total = 0;
        for (InscripcionMateriasCursadasDTO cursada : contextoBase.getEstadoAcademico().getMateriasCursadas()) {
            if (cursada == null || cursada.getCalificacionFinal() == null) {
                continue;
            }
            Double calificacion = cursada.getCalificacionFinal();
            if (Double.compare(calificacion.doubleValue(), CALIFICACION_NO_PRESENTADA) == 0) {
                continue;
            }
            suma += calificacion.doubleValue();
            total++;
        }

        if (total == 0) {
            return null;
        }

        double promedioBase = suma / total;
        double promedioEscalaDiez = promedioBase > 10D ? promedioBase / 10D : promedioBase;
        return Double.valueOf(BigDecimal.valueOf(promedioEscalaDiez).setScale(2, RoundingMode.HALF_UP).doubleValue());
    }

    private boolean contieneMateriaReprobada(EstadoAcademicoDTO estado, InscripcionMateriasDTO materia) {
        return esMateriaReprobada(materia, estado);
    }

    private boolean esMateriaReprobada(InscripcionMateriasDTO materia, EstadoAcademicoDTO estado) {
        if (materia == null || estado == null || estado.getMateriasReprobadas() == null) {
            return false;
        }
        for (InscripcionMateriasReprobadasDTO reprobada : estado.getMateriasReprobadas()) {
            if (esMismaMateria(materia.getIdPrograma(), reprobada.getIdPrograma(), materia.getClavePrograma(),
                    reprobada.getClavePrograma())) {
                return true;
            }
        }
        return false;
    }

    private boolean contieneMateriaBaja(EstadoAcademicoDTO estado, InscripcionMateriasDTO materia) {
        if (estado == null || estado.getMateriasBajas() == null) {
            return false;
        }
        for (InscripcionBajasDTO baja : estado.getMateriasBajas()) {
            if (materia.getClavePrograma() != null
                    && materia.getClavePrograma().equalsIgnoreCase(baja.getClavePrograma())) {
                return true;
            }
        }
        return false;
    }

    private boolean contieneMateriaCursadaAprobada(EstadoAcademicoDTO estado, InscripcionMateriasDTO materia) {
        if (estado == null || estado.getMateriasCursadas() == null) {
            return false;
        }
        for (InscripcionMateriasCursadasDTO cursada : estado.getMateriasCursadas()) {
            if (materia.getClavePrograma() != null
                    && materia.getClavePrograma().equalsIgnoreCase(cursada.getClavePrograma())
                    && materiaCursadaAprobada(cursada)) {
                return true;
            }
        }
        return false;
    }

    private boolean materiaCursadaAprobada(InscripcionMateriasCursadasDTO cursada) {
        return cursada.getEstatusAprobacion() != null && cursada.getEstatusAprobacion().intValue() == 1;
    }

    private static boolean esMismaMateria(Long idPrograma1, Long idPrograma2, String clave1, String clave2) {
        if (idPrograma1 != null && idPrograma2 != null) {
            return idPrograma1.equals(idPrograma2);
        }
        return clave1 != null && clave2 != null && clave1.equalsIgnoreCase(clave2);
    }

    private boolean esMateriaSemestreAlto(InscripcionMateriasDTO materia) {
        Integer semestre = parseNumero(materia.getEstructura());
        return semestre != null && semestre.intValue() > 6;
    }

    private boolean esMateriaOctavo(InscripcionMateriasDTO materia) {
        Integer semestre = parseNumero(materia.getEstructura());
        return semestre != null && semestre.intValue() == 8;
    }

    private boolean porcentajeInsuficiente(InscripcionContextoDTO contextoBase) {
        if (contextoBase.getEstadoAcademico() == null
                || contextoBase.getEstadoAcademico().getPorcentajeCreditosCompletados() == null) {
            return false;
        }
        return contextoBase.getEstadoAcademico().getPorcentajeCreditosCompletados() < 50D;
    }

    private void aplicarRestriccionesNormativas(UnidadDecisionInscripcionDTO unidad, InscripcionContextoDTO contextoBase) {
        if (unidad == null || unidad.getTipoUd() == null || !InscripcionUtils.esMateriaObligatoria(unidad.getTipoUd())) {
            return;
        }
        if ("NO_ACREDITADA".equalsIgnoreCase(unidad.getEstatusHistorico())) {
            return;
        }

        boolean actualizada = false;

        if (debeBloquearPorCuatroOMasReprobadas(unidad, contextoBase)) {
            bloquearUnidadPorNormativa(unidad,
                    "RESTRICCION_4_O_MAS_REPROBADAS",
                    "Bloqueada por el umbral configurado de reprobadas",
                    "Alcanzaste el umbral de recuperación del asistente; mientras persista esa condición no deben habilitarse UD obligatorias nuevas.",
                    "Regulariza primero las UD reprobadas ofertadas y completa tu carga académica con UD optativas cuando corresponda.");
            actualizada = true;
        }

        // La antigua regla local de "cierre anual" bloqueaba cualquier UD de
        // semestres posteriores por una reprobación previa, aun sin una relación
        // directa de seriación. RN-6.1 sólo evalúa candidatas de quinto y sus
        // condiciones se resuelven por el motor V2 contra la selección actual.
        // No se replica aquí para no convertir una condición de avance en un
        // prerrequisito inexistente ni bloquear UD de séptimo.

        if (actualizada) {
            unidad.setMensajeCorto(construirMensajeCorto(unidad));
            unidad.setMensajeDetallado(construirMensajeDetallado(unidad));
            unidad.setAccionSugerida(construirAccionSugerida(unidad));
            unidad.setRiesgoSiNoSeInscribe(construirRiesgo(unidad));
        }
    }

    private void aplicarRestriccionesElectivas(UnidadDecisionInscripcionDTO unidad, InscripcionMateriasDTO materia,
            InscripcionContextoDTO contextoBase) {
        if (unidad == null || materia == null || unidad.getTipoUd() == null
                || !InscripcionUtils.esMateriaElectiva(unidad.getTipoUd())) {
            return;
        }

        if (!perteneceElectivaAlMismoPlan(materia, contextoBase)) {
            return;
        }

        bloquearUnidadPorNormativa(unidad,
                "ELECTIVA_MISMO_PE_NO_PERMITIDA",
                "UD electiva del mismo Programa educativo no permitida",
                "Las UD electivas deben cursarse fuera del Programa educativo del estudiante; esta UD pertenece a tu mismo Programa educativo.",
                "Selecciona una UD electiva ofertada de otro Programa educativo.");
        unidad.setMensajeCorto(construirMensajeCorto(unidad));
        unidad.setMensajeDetallado(construirMensajeDetallado(unidad));
        unidad.setAccionSugerida(construirAccionSugerida(unidad));
        unidad.setRiesgoSiNoSeInscribe(construirRiesgo(unidad));
    }

    private void aplicarRestriccionesReprobadasNoOfertadas(UnidadDecisionInscripcionDTO unidad,
            InscripcionContextoDTO contextoBase) {
        if (unidad == null || contextoBase == null || !aplicaEscenarioSoloOptativasPorReprobadasNoOfertadas(contextoBase)) {
            return;
        }
        if ("NO_ACREDITADA".equalsIgnoreCase(unidad.getEstatusHistorico())) {
            return;
        }

        if (unidad.getTipoUd() != null && (InscripcionUtils.esMateriaObligatoria(unidad.getTipoUd())
                || InscripcionUtils.esMateriaElectiva(unidad.getTipoUd()))) {
            bloquearUnidadPorNormativa(unidad,
                    "SOLO_OPTATIVAS_POR_REPROBADAS_NO_OFERTADAS",
                    "Carga restringida por reprobadas no ofertadas",
                    "Mientras las UD reprobadas activas no se encuentren ofertadas, la reinscripción debe limitarse a UD optativas para conservar actividad académica.",
                    "Concentra la carga académica en UD optativas compatibles hasta que las UD reprobadas reaparezcan en oferta.");
            unidad.setMensajeCorto(construirMensajeCorto(unidad));
            unidad.setMensajeDetallado(construirMensajeDetallado(unidad));
            unidad.setAccionSugerida(construirAccionSugerida(unidad));
            unidad.setRiesgoSiNoSeInscribe(construirRiesgo(unidad));
        }
    }

    private void aplicarRestriccionesBajaParcial(UnidadDecisionInscripcionDTO unidad, InscripcionMateriasDTO materia,
            InscripcionContextoDTO contextoBase) {
        if (unidad == null || materia == null || contextoBase == null || contextoBase.getEstadoAcademico() == null) {
            return;
        }

        boolean esBajaParcialOfertada = esMateriaConBajaParcial(materia, contextoBase);
        boolean existeBajaObligatoria = existeBajaParcialObligatoria(contextoBase);
        boolean existeBajaOptativa = existeBajaParcialOptativa(contextoBase);
        boolean obligatoriaOfertada = existeBajaParcialObligatoriaOfertada(contextoBase);

        if (esBajaParcialOfertada) {
            if (InscripcionUtils.esMateriaOptativa(unidad.getTipoUd())) {
                unidad.setSeleccionable(Boolean.TRUE);
                unidad.setBloqueada(Boolean.FALSE);
                unidad.setCondicionada(Boolean.FALSE);
                unidad.setRecomendada(Boolean.FALSE);
                unidad.setPrioritaria(Boolean.FALSE);
                unidad.setEstatusPeriodo("OPCIONAL");
                unidad.setPrioridad("BAJA");
                return;
            }
            unidad.setSeleccionable(Boolean.TRUE);
            unidad.setBloqueada(Boolean.FALSE);
            unidad.setCondicionada(Boolean.FALSE);
            unidad.setRecomendada(Boolean.TRUE);
            unidad.setPrioritaria(Boolean.TRUE);
            unidad.setEstatusPeriodo("PRIORITARIA");
            unidad.setPrioridad("ALTA");
            return;
        }

        if (existeBajaObligatoria) {
            if (InscripcionUtils.esMateriaObligatoria(unidad.getTipoUd())) {
                String detalle = obligatoriaOfertada
                        ? "Existe una UD obligatoria con baja parcial ofertada; solo debe reinscribirse esa UD obligatoria y complementar la carga académica con UD optativas."
                        : "Existe una UD obligatoria con baja parcial aún no ofertada; mientras reaparece, solo deben habilitarse UD optativas.";
                bloquearUnidadPorNormativa(unidad,
                        "BAJA_PARCIAL_OBLIGATORIA_RESTRICCION",
                        "Bloqueada por baja parcial obligatoria",
                        detalle,
                        "Prioriza la UD obligatoria dada de baja cuando se oferte y limita la carga académica complementaria a UD optativas.");
                return;
            }

            if (InscripcionUtils.esMateriaElectiva(unidad.getTipoUd())) {
                bloquearUnidadPorNormativa(unidad,
                        "BAJA_PARCIAL_OBLIGATORIA_SIN_ELECTIVAS",
                        "UD electiva no habilitada por baja parcial obligatoria",
                        "Mientras exista una baja parcial obligatoria activa, la carga académica complementaria debe concentrarse en UD optativas, no en UD electivas.",
                        "Espera a regularizar la baja parcial obligatoria antes de incorporar UD electivas.");
                return;
            }
        }

        if (existeBajaOptativa && InscripcionUtils.esMateriaElectiva(unidad.getTipoUd())) {
            bloquearUnidadPorNormativa(unidad,
                    "BAJA_PARCIAL_OPTATIVA_SIN_ELECTIVAS",
                    "UD electiva no prioritaria por baja parcial optativa",
                    "Con una baja parcial optativa activa, la carga académica debe enfocarse en la UD optativa pendiente y en UD obligatorias u optativas del periodo.",
                    "Atiende primero la UD optativa dada de baja antes de desplazar carga académica hacia UD electivas.");
        }
    }

    private void normalizarUnidadReprobadaOfertada(UnidadDecisionInscripcionDTO unidad, InscripcionMateriasDTO materia,
            InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        // La reinscripción prioritaria por no acreditación aplica a las UD
        // obligatorias. Una optativa puede tener una baja o intento previo y,
        // cuando el mínimo semestral ya está cubierto, continúa siendo opcional.
        if (unidad == null || materia == null || estado == null
                || InscripcionUtils.esMateriaOptativa(materia.getTipoPrograma())
                || !esMateriaReprobada(materia, estado)) {
            return;
        }

        unidad.setSeleccionable(Boolean.TRUE);
        unidad.setBloqueada(Boolean.FALSE);
        unidad.setCondicionada(Boolean.FALSE);
        unidad.setRecomendada(Boolean.TRUE);
        unidad.setPrioritaria(Boolean.TRUE);
        unidad.setEstatusPeriodo("PRIORITARIA");
        unidad.setPrioridad("ALTA");
    }

    private boolean esReprobadaOfertadaFijada(InscripcionMateriasDTO materia,
            InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        return materia != null
                && !esMateriaSimulada(materia)
                && Boolean.TRUE.equals(materia.getCheck())
                && Boolean.TRUE.equals(materia.getDisabled())
                && esMateriaReprobada(materia, estado);
    }

    private boolean perteneceElectivaAlMismoPlan(InscripcionMateriasDTO materia, InscripcionContextoDTO contextoBase) {
        if (materia == null || materia.getIdPlan() == null || contextoBase == null
                || contextoBase.getInscripcionPersona() == null || contextoBase.getInscripcionPersona().getIdPlan() == null) {
            return false;
        }
        return materia.getIdPlan().equals(contextoBase.getInscripcionPersona().getIdPlan());
    }

    private boolean existeBajaParcialObligatoria(InscripcionContextoDTO contextoBase) {
        return obtenerBajasParciales(contextoBase).stream()
                .anyMatch(baja -> InscripcionUtils.esMateriaObligatoria(resolverTipoProgramaBaja(baja, contextoBase)));
    }

    private boolean existeBajaParcial(InscripcionContextoDTO contextoBase) {
        return !obtenerBajasParciales(contextoBase).isEmpty();
    }

    private boolean aplicaEscenarioSoloOptativasPorReprobadasNoOfertadas(InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        if (estado == null || Boolean.TRUE.equals(estado.getEsNuevoIngreso()) || Boolean.TRUE.equals(estado.getEsRegular())
                || estado.getMateriasReprobadas() == null || estado.getMateriasReprobadas().isEmpty()) {
            return false;
        }
        return !existeReprobadaOfertada(contextoBase);
    }

    private boolean existeReprobadaOfertada(InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        if (estado == null || estado.getMateriasDisponibles() == null || estado.getMateriasReprobadas() == null) {
            return false;
        }

        for (InscripcionMateriasDTO materia : estado.getMateriasDisponibles()) {
            if (materia == null) {
                continue;
            }
            for (InscripcionMateriasReprobadasDTO reprobada : estado.getMateriasReprobadas()) {
                if (reprobada != null && esMismaMateria(materia.getIdPrograma(), reprobada.getIdPrograma(),
                        materia.getClavePrograma(), reprobada.getClavePrograma())) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean existeBajaParcialOptativa(InscripcionContextoDTO contextoBase) {
        return obtenerBajasParciales(contextoBase).stream()
                .anyMatch(baja -> InscripcionUtils.esMateriaOptativa(resolverTipoProgramaBaja(baja, contextoBase)));
    }

    private boolean existeBajaParcialObligatoriaOfertada(InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        if (estado == null || estado.getMateriasDisponibles() == null) {
            return false;
        }

        for (InscripcionMateriasDTO materia : estado.getMateriasDisponibles()) {
            if (materia == null || materia.getTipoPrograma() == null
                    || !InscripcionUtils.esMateriaObligatoria(materia.getTipoPrograma())) {
                continue;
            }
            if (esMateriaConBajaParcial(materia, contextoBase)) {
                return true;
            }
        }
        return false;
    }

    private boolean esMateriaConBajaParcial(InscripcionMateriasDTO materia, InscripcionContextoDTO contextoBase) {
        if (materia == null) {
            return false;
        }
        for (InscripcionBajasDTO baja : obtenerBajasParciales(contextoBase)) {
            if (esMismaMateria(materia.getIdPrograma(), baja.getIdPrograma(), materia.getClavePrograma(),
                    baja.getClavePrograma())) {
                return true;
            }
        }
        return false;
    }

    private List<InscripcionBajasDTO> obtenerBajasParciales(InscripcionContextoDTO contextoBase) {
        List<InscripcionBajasDTO> bajasParciales = new ArrayList<InscripcionBajasDTO>();
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        if (estado == null || estado.getMateriasBajas() == null) {
            return bajasParciales;
        }

        for (InscripcionBajasDTO baja : estado.getMateriasBajas()) {
            if (baja != null && esBajaParcial(baja)) {
                bajasParciales.add(baja);
            }
        }
        return bajasParciales;
    }

    private boolean esBajaParcial(InscripcionBajasDTO baja) {
        return baja != null && baja.getTipoBaja() != null
                && normalizarTexto(baja.getTipoBaja()).contains("PARCIAL");
    }

    private boolean existeBajaTemporal(InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        if (estado == null || estado.getMateriasBajas() == null) {
            return false;
        }
        for (InscripcionBajasDTO baja : estado.getMateriasBajas()) {
            if (esBajaTemporal(baja)) {
                return true;
            }
        }
        return false;
    }

    private boolean esBajaTemporal(InscripcionBajasDTO baja) {
        return baja != null && baja.getTipoBaja() != null
                && normalizarTexto(baja.getTipoBaja()).contains("TEMPORAL");
    }

    private String resolverTipoProgramaBaja(InscripcionBajasDTO baja, InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        if (baja == null || estado == null) {
            return "";
        }

        if (estado.getMateriasDisponibles() != null) {
            for (InscripcionMateriasDTO materia : estado.getMateriasDisponibles()) {
                if (materia != null && esMismaMateria(materia.getIdPrograma(), baja.getIdPrograma(), materia.getClavePrograma(),
                        baja.getClavePrograma())) {
                    return materia.getTipoPrograma() != null ? materia.getTipoPrograma() : "";
                }
            }
        }

        if (estado.getMateriasReprobadas() != null) {
            for (InscripcionMateriasReprobadasDTO materia : estado.getMateriasReprobadas()) {
                if (materia != null && esMismaMateria(materia.getIdPrograma(), baja.getIdPrograma(), materia.getClavePrograma(),
                        baja.getClavePrograma())) {
                    return materia.getTipoPrograma() != null ? materia.getTipoPrograma() : "";
                }
            }
        }

        if (estado.getMateriasCursadas() != null) {
            for (InscripcionMateriasCursadasDTO materia : estado.getMateriasCursadas()) {
                if (materia != null && esMismaMateria(materia.getIdPrograma(), baja.getIdPrograma(), materia.getClavePrograma(),
                        baja.getClavePrograma())) {
                    return materia.getTipoPrograma() != null ? materia.getTipoPrograma() : "";
                }
            }
        }

        return "";
    }

    private boolean debeBloquearPorCuatroOMasReprobadas(UnidadDecisionInscripcionDTO unidad, InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        return calcularTotalReprobadasAcumuladas(estado) >= obtenerUmbralRecuperacionAsistente(contextoBase)
                && !Boolean.TRUE.equals(unidad.getPrioritaria());
    }

    private boolean debeBloquearPorCierreAnual(UnidadDecisionInscripcionDTO unidad, InscripcionContextoDTO contextoBase) {
        Integer anioPendiente = obtenerAnioObligatorioPendienteMasAntiguo(
                contextoBase != null ? contextoBase.getEstadoAcademico() : null);
        if (anioPendiente == null || unidad.getSemestre() == null || Boolean.TRUE.equals(unidad.getPrioritaria())) {
            return false;
        }
        Integer anioUnidad = obtenerAnioAcademico(unidad.getSemestre());
        return anioUnidad != null && anioUnidad.intValue() > anioPendiente.intValue();
    }

    private void bloquearUnidadPorNormativa(UnidadDecisionInscripcionDTO unidad, String codigo, String mensajeCorto,
            String mensajeDetallado, String accion) {
        unidad.setSeleccionable(Boolean.FALSE);
        unidad.setBloqueada(Boolean.TRUE);
        unidad.setCondicionada(Boolean.FALSE);
        unidad.setRecomendada(Boolean.FALSE);
        unidad.setEstatusPeriodo("BLOQUEADA");
        unidad.setPrioridad("NINGUNA");
        agregarMotivoSiNoExiste(unidad, new MotivoDecisionDTO(
                codigo,
                "ALTA",
                mensajeCorto,
                mensajeDetallado,
                accion,
                Boolean.TRUE));
    }

    private Integer obtenerAnioObligatorioPendienteMasAntiguo(EstadoAcademicoDTO estado) {
        if (estado == null || estado.getMateriasReprobadas() == null) {
            return null;
        }

        Integer anioPendiente = null;
        for (InscripcionMateriasReprobadasDTO reprobada : estado.getMateriasReprobadas()) {
            if (reprobada == null || reprobada.getTipoPrograma() == null
                    || !InscripcionUtils.esMateriaObligatoria(reprobada.getTipoPrograma())) {
                continue;
            }
            Integer semestre = parseNumero(reprobada.getEstructura());
            Integer anio = obtenerAnioAcademico(semestre);
            if (anio != null && (anioPendiente == null || anio.intValue() < anioPendiente.intValue())) {
                anioPendiente = anio;
            }
        }
        return anioPendiente;
    }

    private Integer obtenerAnioAcademico(Integer semestre) {
        if (semestre == null || semestre.intValue() <= 0) {
            return null;
        }
        return Integer.valueOf(((semestre.intValue() - 1) / 2) + 1);
    }

    private boolean existenSeriadasPendientes(InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase.getEstadoAcademico();
        if (estado == null || estado.getMateriasReprobadas() == null) {
            return false;
        }

        for (InscripcionMateriasReprobadasDTO materia : estado.getMateriasReprobadas()) {
            Integer semestre = parseNumero(materia.getEstructura());
            if (semestre != null && semestre >= 3 && semestre <= 6 && materia.getIdProgramaAntecedente() != null) {
                return true;
            }
        }
        return false;
    }

    private Integer obtenerCargaMaximaSegunEstatus(LimitesCargaAcademicaDTO limites, EstadoAcademicoDTO estado) {
        if (limites == null) {
            return null;
        }
        if (estado != null && Boolean.TRUE.equals(estado.getEsRegular())) {
            return parseEnteroSeguro(limites.getMaxProgramasRegulares());
        }
        return parseEnteroSeguro(limites.getMaxProgramasIrregulares());
    }

    private Integer parseEnteroSeguro(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseNumero(String valor) {
        if (valor == null) {
            return null;
        }
        String numeros = valor.replaceAll("[^0-9]", "");
        return numeros.isEmpty() ? null : Integer.valueOf(numeros);
    }

    private String obtenerPeriodoActivo(InscripcionContextoDTO contextoBase) {
        EstadoAcademicoDTO estado = contextoBase.getEstadoAcademico();
        if (estado != null && estado.getMateriasDisponibles() != null && !estado.getMateriasDisponibles().isEmpty()) {
            String periodoAcademico = estado.getMateriasDisponibles().get(0).getPeriodoAcademico();
            return periodoAcademico != null && periodoAcademico.matches("\\d{4}-[12]")
                    ? periodoAcademico : null;
        }
        return null;
    }

    private Map<Long, FichaDescProgramaDTO> construirProgramasPlan(InscripcionContextoDTO contextoBase) {
        Map<Long, FichaDescProgramaDTO> programasPlan = new HashMap<Long, FichaDescProgramaDTO>();
        if (contextoBase == null || contextoBase.getInscripcionPersona() == null
                || contextoBase.getInscripcionPersona().getIdPlan() == null) {
            return programasPlan;
        }

        List<FichaDescProgramaDTO> programas = fichaDescProgramaService
                .buscarProgramasPorPlan(contextoBase.getInscripcionPersona().getIdPlan().intValue());
        if (programas == null) {
            return programasPlan;
        }

        for (FichaDescProgramaDTO programa : programas) {
            if (programa != null && programa.getIdPrograma() != null) {
                programasPlan.put(programa.getIdPrograma().longValue(), programa);
            }
        }
        return programasPlan;
    }

    private Map<Long, UbicacionCurricular> construirUbicacionesPlan(InscripcionContextoDTO contextoBase,
            Map<Long, FichaDescProgramaDTO> programasPlan) {
        Map<Long, UbicacionCurricular> ubicaciones = new HashMap<Long, UbicacionCurricular>();
        if (contextoBase == null || contextoBase.getInscripcionPersona() == null
                || contextoBase.getInscripcionPersona().getIdPlan() == null || programasPlan == null) {
            return ubicaciones;
        }

        MallaCurricularDTO raiz = mallaCurricularService
                .obtenerMallaCurricularPorIdPlan(contextoBase.getInscripcionPersona().getIdPlan().intValue());
        if (raiz == null || raiz.getLstHijosMallaCurr() == null) {
            return ubicaciones;
        }

        for (MallaCurricularDTO semestre : filtraHijosPorTipo(raiz, ObjetoCurricularEnum.ESTRUCTURA)) {
            Integer numeroSemestre = parseNumero(semestre.getNombre());
            for (MallaCurricularDTO bloque : filtraHijosPorTipo(semestre, ObjetoCurricularEnum.SUB_ESTRUCTURA)) {
                Integer numeroBloque = parseNumero(bloque.getNombre());
                if (bloque.getId() == null) {
                    continue;
                }
                for (FichaDescProgramaDTO programa : programasPlan.values()) {
                    if (programa == null || programa.getIdPrograma() == null || programa.getEjeCapacitacion() == null) {
                        continue;
                    }
                    if (bloque.getId().equals(programa.getEjeCapacitacion())) {
                        ubicaciones.put(programa.getIdPrograma().longValue(),
                                new UbicacionCurricular(numeroSemestre, numeroBloque));
                    }
                }
            }
        }
        return ubicaciones;
    }

    private List<MallaCurricularDTO> filtraHijosPorTipo(MallaCurricularDTO padre, ObjetoCurricularEnum tipo) {
        List<MallaCurricularDTO> hijos = new ArrayList<MallaCurricularDTO>();
        if (padre == null || padre.getLstHijosMallaCurr() == null) {
            return hijos;
        }
        for (MallaCurricularDTO hijo : padre.getLstHijosMallaCurr()) {
            if (hijo != null && hijo.getObjetoCurricular() != null
                    && tipo.getid().equals(hijo.getObjetoCurricular().getId())) {
                hijos.add(hijo);
            }
        }
        return hijos;
    }

    private RelacionSeriacionDTO construirRelacionAntecedente(Long idProgramaAntecedente,
            Map<Long, FichaDescProgramaDTO> programasPlan) {
        if (idProgramaAntecedente == null) {
            return new RelacionSeriacionDTO();
        }

        FichaDescProgramaDTO antecedente = programasPlan.get(idProgramaAntecedente);
        if (antecedente == null) {
            return new RelacionSeriacionDTO(idProgramaAntecedente, null, null, null, null);
        }

        return new RelacionSeriacionDTO(idProgramaAntecedente,
                antecedente.getCvePrograma(),
                antecedente.getNombreTentativo(),
                null,
                null);
    }

    private void completarRelacionesDesbloqueo(List<UnidadDecisionInscripcionDTO> unidades) {
        Map<Long, UnidadDecisionInscripcionDTO> unidadesPorId = new HashMap<Long, UnidadDecisionInscripcionDTO>();
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (unidad.getUdId() != null) {
                unidadesPorId.put(unidad.getUdId(), unidad);
            }
        }

        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (unidad.getRequiere() == null) {
                continue;
            }
            for (RelacionSeriacionDTO antecedente : unidad.getRequiere()) {
                if (antecedente == null || antecedente.getUdId() == null) {
                    continue;
                }
                UnidadDecisionInscripcionDTO unidadAntecedente = unidadesPorId.get(antecedente.getUdId());
                if (unidadAntecedente != null) {
                    unidadAntecedente.getDesbloquea().add(new RelacionSeriacionDTO(
                            unidad.getUdId(),
                            unidad.getClave(),
                            unidad.getNombre(),
                            unidad.getSemestre(),
                            unidad.getBloque()));
                }
            }
        }
    }

    private String construirResumenDiagnostico(DiagnosticoAcademicoDTO diagnostico) {
        if (diagnostico == null) {
            return "";
        }
        boolean escenarioBaja = valor(diagnostico.getMateriasConBaja()) > 0
                && valor(diagnostico.getMateriasReprobadasActivas()) == 0;
        return (Boolean.TRUE.equals(diagnostico.getRegular()) ? "Estudiante regular" : "Estudiante irregular")
                + " con "
                + (escenarioBaja ? valor(diagnostico.getMateriasConBaja()) : valor(diagnostico.getMateriasReprobadasActivas()))
                + (escenarioBaja ? " UD no presentada(s), " : " UD reprobada(s), ")
                + valor(diagnostico.getMateriasBloqueadasPorSeriacion())
                + " UD bloqueada(s) por seriación curricular y "
                + valor(diagnostico.getMateriasCriticas())
                + " UD crítica(s) para la trayectoria académica.";
    }

    private boolean esSituacionRegular(EstadoAcademicoDTO estado) {
        return contarReprobadasReales(estado) == 0;
    }

    private int contarReprobadasReales(EstadoAcademicoDTO estado) {
        if (estado == null || estado.getMateriasReprobadas() == null) {
            return 0;
        }
        int total = 0;
        for (InscripcionMateriasReprobadasDTO reprobada : estado.getMateriasReprobadas()) {
            if (reprobada == null || esMateriaConBaja(reprobada, estado)) {
                continue;
            }
            total++;
        }
        return total;
    }

    /** Las bajas temporales son semestrales y no forman parte de este total por UD. */
    private int contarBajasParcialesPorUd(EstadoAcademicoDTO estado) {
        if (estado == null || estado.getMateriasBajas() == null) {
            return 0;
        }
        Set<String> unidadesContabilizadas = new HashSet<String>();
        for (InscripcionBajasDTO baja : estado.getMateriasBajas()) {
            if (baja != null && esBajaParcial(baja)) {
                String clavePrograma = baja.getClavePrograma();
                String clave = clavePrograma != null && !clavePrograma.trim().isEmpty()
                        ? "CLAVE:" + clavePrograma.trim().toUpperCase()
                        : "ID:" + baja.getIdPrograma();
                unidadesContabilizadas.add(clave);
            }
        }
        return unidadesContabilizadas.size();
    }

    private boolean esMateriaConBaja(InscripcionMateriasReprobadasDTO reprobada, EstadoAcademicoDTO estado) {
        if (reprobada == null || estado == null || estado.getMateriasBajas() == null) {
            return false;
        }
        for (InscripcionBajasDTO baja : estado.getMateriasBajas()) {
            if (bajaParcialAfectaReprobada(reprobada, baja)) {
                return true;
            }
        }
        return false;
    }

    /**
     * La baja temporal pertenece al periodo y no cancela el adeudo historico
     * de una UD. Solo una baja parcial de la misma unidad se toma como efecto
     * individual para este calculo.
     */
    static boolean bajaParcialAfectaReprobada(InscripcionMateriasReprobadasDTO reprobada,
            InscripcionBajasDTO baja) {
        return reprobada != null && baja != null && baja.getTipoBaja() != null
                && baja.getTipoBaja().trim().toUpperCase().contains("PARCIAL")
                && esMismaMateria(reprobada.getIdPrograma(), baja.getIdPrograma(),
                        reprobada.getClavePrograma(), baja.getClavePrograma());
    }

    private String construirResumenRiesgos(RiesgoAcademicoDTO riesgos) {
        if (riesgos == null) {
            return "";
        }
        return "Nivel de riesgo " + riesgos.getNivelRiesgo()
                + " con "
                + riesgos.getRiesgosInmediatos().size()
                + " riesgo(s) inmediato(s) y "
                + riesgos.getRiesgosMedianoPlazo().size()
                + " riesgo(s) de mediano plazo.";
    }

    private void agregarRiesgosPorPromedioPronosticado(RiesgoAcademicoDTO dto, Double promedioPronosticado) {
        if (dto == null || promedioPronosticado == null) {
            return;
        }

        String promedioTexto = formatearPromedio(promedioPronosticado);
        if (promedioPronosticado.doubleValue() < PROMEDIO_MINIMO_MAESTRIA) {
            dto.getRiesgosMedianoPlazo().add("Con promedio pronosticado de " + promedioTexto
                    + " todavía no alcanzas el promedio mínimo de referencia para estudios de maestría (8.0).");
        }
        if (promedioPronosticado.doubleValue() < PROMEDIO_MINIMO_BECA) {
            dto.getRiesgosMedianoPlazo().add("Con promedio pronosticado de " + promedioTexto
                    + " todavía no alcanzas el promedio mínimo de referencia para beca (8.5).");
        }
    }

    private void agregarOportunidadesPorPromedioPronosticado(OportunidadAcademicaDTO dto, Double promedioPronosticado) {
        if (dto == null || promedioPronosticado == null) {
            return;
        }

        String promedioTexto = formatearPromedio(promedioPronosticado);
        if (promedioPronosticado.doubleValue() >= PROMEDIO_MINIMO_MAESTRIA) {
            dto.getOportunidades().add("Con promedio pronosticado de " + promedioTexto
                    + " ya cumples el promedio mínimo de referencia para estudios de maestría (8.0).");
        }
        if (promedioPronosticado.doubleValue() >= PROMEDIO_MINIMO_BECA) {
            dto.getOportunidades().add("Con promedio pronosticado de " + promedioTexto
                    + " ya cumples el promedio mínimo de referencia para beca (8.5).");
        }
    }

    private String formatearPromedio(Double promedioPronosticado) {
        return promedioPronosticado == null
                ? ""
                : BigDecimal.valueOf(promedioPronosticado.doubleValue()).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private Set<Long> obtenerIdsProgramasAprobados(InscripcionContextoDTO contextoBase) {
        Set<Long> ids = new HashSet<Long>();
        if (contextoBase == null || contextoBase.getEstadoAcademico() == null
                || contextoBase.getEstadoAcademico().getMateriasCursadas() == null) {
            return ids;
        }
        for (InscripcionMateriasCursadasDTO cursada : contextoBase.getEstadoAcademico().getMateriasCursadas()) {
            if (cursada != null && materiaCursadaAprobada(cursada) && cursada.getIdPrograma() != null) {
                ids.add(cursada.getIdPrograma());
            }
        }
        return ids;
    }

    private Set<String> obtenerClavesProgramasAprobados(InscripcionContextoDTO contextoBase) {
        Set<String> claves = new HashSet<String>();
        if (contextoBase == null || contextoBase.getEstadoAcademico() == null
                || contextoBase.getEstadoAcademico().getMateriasCursadas() == null) {
            return claves;
        }
        for (InscripcionMateriasCursadasDTO cursada : contextoBase.getEstadoAcademico().getMateriasCursadas()) {
            if (cursada != null && materiaCursadaAprobada(cursada) && cursada.getClavePrograma() != null) {
                claves.add(cursada.getClavePrograma().toUpperCase());
            }
        }
        return claves;
    }

    private boolean estaProgramaAcreditado(FichaDescProgramaDTO programa, Set<Long> idsAprobados, Set<String> clavesAprobadas) {
        if (programa == null) {
            return false;
        }
        if (programa.getIdPrograma() != null && idsAprobados.contains(programa.getIdPrograma().longValue())) {
            return true;
        }
        return programa.getCvePrograma() != null && clavesAprobadas.contains(programa.getCvePrograma().toUpperCase());
    }

    private int obtenerSemestreReferencia(InscripcionContextoDTO contextoBase, AsistenteInscripcionContextoDTO contexto) {
        int semestreReferencia = 0;
        if (contexto != null && contexto.getUnidades() != null) {
            for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
                if (unidad.getSemestre() != null) {
                    semestreReferencia = Math.max(semestreReferencia, unidad.getSemestre().intValue());
                }
            }
        }
        if (contextoBase != null && contextoBase.getEstadoAcademico() != null
                && contextoBase.getEstadoAcademico().getMateriasCursadas() != null) {
            for (InscripcionMateriasCursadasDTO cursada : contextoBase.getEstadoAcademico().getMateriasCursadas()) {
                Integer semestre = parseNumero(cursada.getEstructura());
                if (semestre != null) {
                    semestreReferencia = Math.max(semestreReferencia, semestre.intValue());
                }
            }
        }
        return semestreReferencia;
    }

    private int valor(Integer numero) {
        return numero != null ? numero.intValue() : 0;
    }

    private List<InscripcionPreviaMateriasDTO> obtenerMateriasEnCurso(Long idPersona) {
        List<InscripcionPreviaMateriasDTO> materias = inscripcionPreviaMateriasService.obtenerInscripcionPrevia(idPersona);
        return materias != null ? materias : Collections.<InscripcionPreviaMateriasDTO>emptyList();
    }

    private boolean tieneOfertaVigenteReal(InscripcionContextoDTO contextoBase) {
        if (contextoBase == null || contextoBase.getInscripcionPersona() == null
                || contextoBase.getInscripcionPersona().getIdPlan() == null
                || contextoBase.getInscripcionPersona().getIdConvocatoria() == null) {
            return false;
        }
        List<InscripcionMateriasDTO> materias = inscripcionService.obtenerMateriasPorPeriodoInscripcion(
                contextoBase.getInscripcionPersona().getIdPlan(),
                fechaActual(),
                contextoBase.getInscripcionPersona().getIdConvocatoria());
        return materias != null && !materias.isEmpty();
    }

    /** Oferta futura de consulta; su ausencia no impide describir la carga vigente. */
    private List<InscripcionMateriasDTO> obtenerOfertaReferenciaSiguientePeriodo(InscripcionContextoDTO contextoBase) {
        if (contextoBase == null || contextoBase.getInscripcionPersona() == null
                || contextoBase.getInscripcionPersona().getIdPlan() == null
                || contextoBase.getInscripcionPersona().getIdConvocatoria() == null) {
            return Collections.emptyList();
        }
        List<InscripcionMateriasDTO> materias = inscripcionService.obtenerMateriasPorSiguientePeriodoInscripcion(
                contextoBase.getInscripcionPersona().getIdPlan(), fechaActual(),
                contextoBase.getInscripcionPersona().getIdConvocatoria());
        return materias != null ? materias : Collections.<InscripcionMateriasDTO>emptyList();
    }

    /**
     * Durante cursamiento, la simulación se construye para el semestre inmediato
     * siguiente. Incluye sus UD y los pendientes no acreditados de semestres
     * anteriores de la misma paridad; nunca vuelve a ofrecer la carga vigente.
     */
    private List<InscripcionMateriasDTO> filtrarOfertaReferenciaSiguientePeriodo(
            List<InscripcionMateriasDTO> oferta, InscripcionContextoDTO contextoBase,
            List<InscripcionPreviaMateriasDTO> materiasEnCurso, AsistenteInscripcionContextoDTO contextoAsistente) {
        if (oferta == null || oferta.isEmpty()) return Collections.emptyList();

        Set<Long> acreditadas = obtenerIdsProgramasAprobados(contextoBase);
        Set<String> clavesAcreditadas = obtenerClavesProgramasAprobados(contextoBase);
        Set<Long> enCurso = new HashSet<Long>();
        Set<String> clavesEnCurso = new HashSet<String>();
        if (materiasEnCurso != null) {
            for (InscripcionPreviaMateriasDTO materia : materiasEnCurso) {
                if (materia == null) continue;
                if (materia.getIdPrograma() != null) enCurso.add(materia.getIdPrograma());
                String clave = normalizarTexto(materia.getClavePrograma());
                if (!clave.isEmpty()) clavesEnCurso.add(clave);
            }
        }

        int semestreActual = obtenerSemestreActual(materiasEnCurso, contextoBase, contextoAsistente);
        int semestreObjetivo = semestreActual > 0 ? semestreActual + 1
                : obtenerSemestreReferenciaOferta(contextoAsistente, oferta);
        List<InscripcionMateriasDTO> resultado = new ArrayList<InscripcionMateriasDTO>();
        for (InscripcionMateriasDTO materia : oferta) {
            if (materia == null) continue;
            Long idPrograma = materia.getIdPrograma();
            String clave = normalizarTexto(materia.getClavePrograma());
            boolean acreditada = (idPrograma != null && acreditadas.contains(idPrograma))
                    || (!clave.isEmpty() && clavesAcreditadas.contains(clave));
            boolean cursando = (idPrograma != null && enCurso.contains(idPrograma))
                    || (!clave.isEmpty() && clavesEnCurso.contains(clave));
            Integer semestre = parseNumero(materia.getEstructura());
            boolean correspondeSemestreObjetivo = semestreObjetivo <= 0 || semestre == null
                    || (semestre.intValue() <= semestreObjetivo
                    && semestre.intValue() % 2 == semestreObjetivo % 2);
            if (!acreditada && !cursando && correspondeSemestreObjetivo) resultado.add(materia);
        }
        final int semestreReferencia = semestreObjetivo;
        Collections.sort(resultado, new Comparator<InscripcionMateriasDTO>() {
            @Override
            public int compare(InscripcionMateriasDTO izquierda, InscripcionMateriasDTO derecha) {
                int semestreIzquierda = distanciaSemestreReferencia(izquierda, semestreReferencia);
                int semestreDerecha = distanciaSemestreReferencia(derecha, semestreReferencia);
                if (semestreIzquierda != semestreDerecha) return semestreIzquierda - semestreDerecha;
                String claveIzquierda = normalizarTexto(izquierda != null ? izquierda.getClavePrograma() : null);
                String claveDerecha = normalizarTexto(derecha != null ? derecha.getClavePrograma() : null);
                return claveIzquierda.compareTo(claveDerecha);
            }
        });
        return resultado;
    }

    private int obtenerSemestreReferenciaOferta(AsistenteInscripcionContextoDTO contexto,
            List<InscripcionMateriasDTO> oferta) {
        // RN 6.9 se calcula en el adaptador V2 con el universo completo del
        // plan. Esta ruta sólo ordena una oferta de respaldo y no debe crear
        // una segunda referencia contando periodos.
        if (contexto == null || contexto.getSemestreReferenciaRn69() == null) return 0;
        return contexto.getSemestreReferenciaRn69().intValue();
    }

    private int distanciaSemestreReferencia(InscripcionMateriasDTO materia, int semestreReferencia) {
        Integer semestre = materia != null ? parseNumero(materia.getEstructura()) : null;
        if (semestre == null || semestreReferencia <= 0) return Integer.MAX_VALUE;
        return Math.abs(semestre.intValue() - semestreReferencia);
    }

    /**
     * Punto único para la fecha con que se consulta la ventana operativa. La
     * implementación productiva usa el reloj del servidor; las pruebas pueden
     * fijarla sin alterar las reglas de inscripción.
     */
    protected Date fechaActual() {
        return new Date();
    }

    private String resolverEstadoOperativoSimulador(InscripcionContextoDTO contextoBase,
            boolean inscripcionVigente, boolean ofertaVigenteReal) {
        if (!inscripcionVigente && !ofertaVigenteReal && existeBajaTemporal(contextoBase)) {
            return "BAJA_TEMPORAL";
        }
        if (inscripcionVigente && !ofertaVigenteReal && existeBajaParcial(contextoBase)) {
            return "CURSAMIENTO_PARCIAL";
        }
        if (!inscripcionVigente && ofertaVigenteReal) {
            return "INSCRIPCION_REINSCRIPCION_OPERATIVA";
        }
        return "CURSAMIENTO_PROYECCION";
    }

    private int obtenerSemestreActual(List<InscripcionPreviaMateriasDTO> materiasEnCurso, InscripcionContextoDTO contextoBase,
            AsistenteInscripcionContextoDTO contexto) {
        int semestreActual = 0;
        if (materiasEnCurso != null) {
            for (InscripcionPreviaMateriasDTO materia : materiasEnCurso) {
                Integer semestre = parseNumero(materia.getSemestre());
                if (semestre != null) {
                    semestreActual = Math.max(semestreActual, semestre.intValue());
                }
            }
        }
        if (semestreActual == 0) {
            semestreActual = obtenerSemestreReferencia(contextoBase, contexto);
        }
        return semestreActual;
    }

    private Set<Long> obtenerIdsMateriasEnCurso(AsistenteInscripcionContextoDTO contexto, List<InscripcionPreviaMateriasDTO> materiasEnCurso) {
        Set<Long> ids = new HashSet<Long>();
        if (contexto == null || contexto.getUnidades() == null || materiasEnCurso == null) {
            return ids;
        }
        for (InscripcionPreviaMateriasDTO materia : materiasEnCurso) {
            if (materia == null) {
                continue;
            }
            for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
                if (unidad == null || unidad.getUdId() == null) {
                    continue;
                }
                boolean mismaUnidad = materia.getIdPrograma() != null && materia.getIdPrograma().equals(unidad.getUdId());
                boolean mismaClaveCurricular = materia.getClavePrograma() != null && unidad.getClave() != null
                        && normalizarTexto(materia.getClavePrograma()).equals(normalizarTexto(unidad.getClave()));
                if (mismaUnidad || mismaClaveCurricular) {
                    ids.add(unidad.getUdId());
                }
            }
        }
        return ids;
    }

    private int contarUnidadesSemestre(AsistenteInscripcionContextoDTO contexto, int siguienteSemestre) {
        Set<String> claves = new HashSet<String>();
        if (contexto == null || contexto.getUnidades() == null) {
            return 0;
        }
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad == null || !perteneceOfertaProyectada(unidad.getSemestre(), siguienteSemestre)) {
                continue;
            }
            claves.add(claveUnicaProyeccion(unidad));
        }
        return claves.size();
    }

    private int contarUnidadesProyectablesContexto(AsistenteInscripcionContextoDTO contexto) {
        Set<String> claves = new HashSet<String>();
        if (contexto == null || contexto.getUnidades() == null) {
            return 0;
        }
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad != null) {
                claves.add(claveUnicaProyeccion(unidad));
            }
        }
        return claves.size();
    }

    private int contarUnidadesHabilitadasProyeccion(AsistenteInscripcionContextoDTO contexto,
            InscripcionContextoDTO contextoBase, int siguienteSemestre, Set<Long> aprobadasPorId, Set<Long> enCursoPorId,
            boolean asumirAcreditaEnCurso, Map<Long, FichaDescProgramaDTO> programasPlan,
            Map<Long, UbicacionCurricular> ubicacionesPlan) {
        Set<String> unidadesHabilitadas = new HashSet<String>();
        for (UnidadDecisionInscripcionDTO unidad : obtenerUnidadesProyeccion(contexto, contextoBase, programasPlan, ubicacionesPlan,
                siguienteSemestre)) {
            if (unidad == null || unidad.getUdId() == null || aprobadasPorId.contains(unidad.getUdId())) {
                continue;
            }
            if (estaHabilitadaEnProyeccion(unidad, contexto, contextoBase, aprobadasPorId, enCursoPorId,
                    asumirAcreditaEnCurso)) {
                unidadesHabilitadas.add(claveUnicaProyeccion(unidad));
            }
        }
        return unidadesHabilitadas.size();
    }

    private int contarUnidadesBloqueadasProyeccion(AsistenteInscripcionContextoDTO contexto,
            InscripcionContextoDTO contextoBase, int siguienteSemestre, Set<Long> aprobadasPorId, Set<Long> enCursoPorId,
            boolean asumirAcreditaEnCurso, Map<Long, FichaDescProgramaDTO> programasPlan,
            Map<Long, UbicacionCurricular> ubicacionesPlan) {
        Set<String> unidadesBloqueadas = new HashSet<String>();
        for (UnidadDecisionInscripcionDTO unidad : obtenerUnidadesProyeccion(contexto, contextoBase, programasPlan, ubicacionesPlan,
                siguienteSemestre)) {
            if (unidad == null || unidad.getUdId() == null || aprobadasPorId.contains(unidad.getUdId())) {
                continue;
            }
            if (!estaHabilitadaEnProyeccion(unidad, contexto, contextoBase, aprobadasPorId, enCursoPorId,
                    asumirAcreditaEnCurso)) {
                unidadesBloqueadas.add(claveUnicaProyeccion(unidad));
            }
        }
        return unidadesBloqueadas.size();
    }

    private List<UnidadDecisionInscripcionDTO> obtenerUnidadesProyeccion(AsistenteInscripcionContextoDTO contexto,
            InscripcionContextoDTO contextoBase, Map<Long, FichaDescProgramaDTO> programasPlan,
            Map<Long, UbicacionCurricular> ubicacionesPlan, int siguienteSemestre) {
        if (Boolean.TRUE.equals(contexto.getInscripcionVigente())) {
            // No se reconstruye sólo el semestre exacto: `contexto.unidades`
            // ya representa la oferta hipotética consistente con simulador e
            // inscripción (pendientes previos de igual paridad + siguiente).
            List<UnidadDecisionInscripcionDTO> unidadesProyectables = new ArrayList<UnidadDecisionInscripcionDTO>();
            Set<String> clavesIncluidas = new HashSet<String>();
            if (contexto.getUnidades() != null) {
                for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
                    if (unidad != null && clavesIncluidas.add(claveUnicaProyeccion(unidad))) {
                        unidadesProyectables.add(unidad);
                    }
                }
            }
            return unidadesProyectables;
        }

        List<UnidadDecisionInscripcionDTO> unidadesPeriodo = new ArrayList<UnidadDecisionInscripcionDTO>();
        Set<Long> idsIncluidos = new HashSet<Long>();
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad == null || unidad.getUdId() == null
                    || !perteneceOfertaProyectada(unidad.getSemestre(), siguienteSemestre)) {
                continue;
            }
            if (idsIncluidos.add(unidad.getUdId())) {
                unidadesPeriodo.add(unidad);
            }
        }
        return unidadesPeriodo;
    }

    /**
     * La oferta alterna por paridad: el siguiente semestre impar sólo proyecta
     * UD del semestre impar correspondiente; el siguiente par, sus equivalentes
     * pares. No se mezclan semestres de otra paridad ni futuros.
     */
    private boolean perteneceOfertaProyectada(Integer semestreUnidad, int siguienteSemestre) {
        return semestreUnidad != null && siguienteSemestre > 0
                && semestreUnidad.intValue() == siguienteSemestre
                && (semestreUnidad.intValue() % 2) == (siguienteSemestre % 2);
    }

    private String claveUnicaProyeccion(UnidadDecisionInscripcionDTO unidad) {
        String clave = unidad != null ? unidad.getClave() : null;
        return clave != null && !clave.trim().isEmpty() ? clave.trim().toUpperCase()
                : "ID:" + (unidad != null ? unidad.getUdId() : "SIN_ID");
    }

    private List<UnidadDecisionInscripcionDTO> obtenerUnidadesRegularizacion(AsistenteInscripcionContextoDTO contexto) {
        List<UnidadDecisionInscripcionDTO> resultado = new ArrayList<UnidadDecisionInscripcionDTO>();
        if (contexto == null || contexto.getUnidades() == null) {
            return resultado;
        }
        Set<Long> idsIncluidos = new HashSet<Long>();
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad == null || unidad.getUdId() == null || !idsIncluidos.add(unidad.getUdId())) {
                continue;
            }
            if (esUnidadNoAcreditada(unidad) || Boolean.TRUE.equals(unidad.getBloqueada())
                    || esOmisionRegistroHistorica(unidad)) {
                resultado.add(unidad);
            }
        }
        return resultado;
    }

    private int contarUnidadesBloqueadas(List<UnidadDecisionInscripcionDTO> unidades) {
        int total = 0;
        if (unidades == null) {
            return total;
        }
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (unidad != null && Boolean.TRUE.equals(unidad.getBloqueada())) {
                total++;
            }
        }
        return total;
    }

    private boolean tieneUnidadesNoAcreditadas(List<UnidadDecisionInscripcionDTO> unidades) {
        if (unidades == null) {
            return false;
        }
        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            if (esUnidadNoAcreditada(unidad)) {
                return true;
            }
        }
        return false;
    }

    private boolean existenOptativasRezagadasHistoricas(AsistenteInscripcionContextoDTO contexto) {
        if (contexto == null || contexto.getUnidades() == null) {
            return false;
        }
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad != null && unidad.getTipoUd() != null && InscripcionUtils.esMateriaOptativa(unidad.getTipoUd())
                    && esOmisionRegistroHistorica(unidad)) {
                return true;
            }
        }
        return false;
    }

    private boolean esUnidadNoAcreditada(UnidadDecisionInscripcionDTO unidad) {
        String estatus = unidad != null ? normalizarTexto(unidad.getEstatusHistorico()) : "";
        return estatus.contains("NO ACREDIT") || estatus.contains("NO_ACREDIT") || estatus.contains("REPROB")
                || estatus.contains("BAJA");
    }

    private boolean esOmisionRegistroHistorica(UnidadDecisionInscripcionDTO unidad) {
        String estatus = unidad != null ? normalizarTexto(unidad.getEstatusHistorico()) : "";
        if (!(estatus.contains("NO INSCRITA") || estatus.contains("NO CURSADA"))
                || "OPCIONAL".equalsIgnoreCase(unidad.getEstatusPeriodo())
                || "ALTERNATIVA".equalsIgnoreCase(unidad.getEstatusPeriodo())) {
            return false;
        }
        if (unidad.getMotivos() == null) {
            return false;
        }
        for (MotivoDecisionDTO motivo : unidad.getMotivos()) {
            if (motivo != null && "SIMULACION_PENDIENTE_PREVIO".equalsIgnoreCase(motivo.getCodigo())) {
                return true;
            }
        }
        return false;
    }

    private boolean estaHabilitadaEnProyeccion(UnidadDecisionInscripcionDTO unidad, AsistenteInscripcionContextoDTO contexto,
            InscripcionContextoDTO contextoBase, Set<Long> aprobadasPorId, Set<Long> enCursoPorId,
            boolean asumirAcreditaEnCurso) {
        if (!antecedenteCubierto(unidad, aprobadasPorId, enCursoPorId, asumirAcreditaEnCurso)) {
            return false;
        }
        if (unidad.getSemestre() != null && unidad.getSemestre().intValue() > 6
                && porcentajeInsuficienteProyectado(contexto, enCursoPorId, asumirAcreditaEnCurso)) {
            return false;
        }
        if (unidad.getSemestre() != null && unidad.getSemestre().intValue() == 8
                && existenSeriadasPendientesProyectadas(contextoBase, enCursoPorId, asumirAcreditaEnCurso)) {
            return false;
        }
        if (unidad.getTipoUd() != null && InscripcionUtils.esMateriaObligatoria(unidad.getTipoUd())) {
            if (calcularTotalReprobadasProyectadas(contexto, contextoBase, enCursoPorId,
                    asumirAcreditaEnCurso) >= obtenerUmbralRecuperacionAsistente(contextoBase)) {
                return false;
            }
            Integer anioPendiente = obtenerAnioObligatorioPendienteMasAntiguoProyectado(contextoBase, enCursoPorId,
                    asumirAcreditaEnCurso);
            Integer anioUnidad = obtenerAnioAcademico(unidad.getSemestre());
            if (anioPendiente != null && anioUnidad != null && anioUnidad.intValue() > anioPendiente.intValue()) {
                return false;
            }
        }
        return true;
    }

    private boolean antecedenteCubierto(UnidadDecisionInscripcionDTO unidad, Set<Long> aprobadasPorId,
            Set<Long> enCursoPorId, boolean asumirAcreditaEnCurso) {
        if (unidad.getRequiere() == null || unidad.getRequiere().isEmpty()) {
            return true;
        }
        for (RelacionSeriacionDTO antecedente : unidad.getRequiere()) {
            if (antecedente == null || antecedente.getUdId() == null) {
                continue;
            }
            if (aprobadasPorId.contains(antecedente.getUdId())) {
                return true;
            }
            if (asumirAcreditaEnCurso && enCursoPorId.contains(antecedente.getUdId())) {
                return true;
            }
        }
        return false;
    }

    private boolean porcentajeInsuficienteProyectado(AsistenteInscripcionContextoDTO contexto, Set<Long> enCursoPorId,
            boolean asumirAcreditaEnCurso) {
        if (!asumirAcreditaEnCurso) {
            return contexto == null || contexto.getPorcentajeCreditosCompletados() == null
                    || contexto.getPorcentajeCreditosCompletados().doubleValue() < 50D;
        }
        if (contexto == null || contexto.getCreditosTotalesPlan() == null || contexto.getCreditosTotalesPlan().intValue() <= 0) {
            return true;
        }
        int creditosAprobados = valor(contexto.getCreditosAcumulados());
        int creditosPotenciales = 0;
        if (contexto.getUnidades() != null) {
            for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
                if (unidad != null && unidad.getUdId() != null && enCursoPorId.contains(unidad.getUdId())
                        && unidad.getCreditos() != null) {
                    creditosPotenciales += unidad.getCreditos().intValue();
                }
            }
        }
        double porcentaje = ((creditosAprobados + creditosPotenciales) * 100D) / contexto.getCreditosTotalesPlan().doubleValue();
        return porcentaje < 50D;
    }

    private boolean existenSeriadasPendientesProyectadas(InscripcionContextoDTO contextoBase, Set<Long> enCursoPorId,
            boolean asumirAcreditaEnCurso) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        if (estado == null || estado.getMateriasReprobadas() == null) {
            return false;
        }
        for (InscripcionMateriasReprobadasDTO materia : estado.getMateriasReprobadas()) {
            if (materia == null) {
                continue;
            }
            if (asumirAcreditaEnCurso && materia.getIdPrograma() != null && enCursoPorId.contains(materia.getIdPrograma())) {
                continue;
            }
            Integer semestre = parseNumero(materia.getEstructura());
            if (semestre != null && semestre >= 3 && semestre <= 6 && materia.getIdProgramaAntecedente() != null) {
                return true;
            }
        }
        return false;
    }

    private int calcularTotalReprobadasProyectadas(AsistenteInscripcionContextoDTO contexto,
            InscripcionContextoDTO contextoBase, Set<Long> enCursoPorId,
            boolean asumirAcreditaEnCurso) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        if (estado == null || estado.getMateriasReprobadas() == null) {
            return 0;
        }
        int total = 0;
        for (InscripcionMateriasReprobadasDTO reprobada : estado.getMateriasReprobadas()) {
            if (reprobada == null) {
                continue;
            }
            if (asumirAcreditaEnCurso && reprobada.getIdPrograma() != null && enCursoPorId.contains(reprobada.getIdPrograma())) {
                continue;
            }
            total++;
        }
        // Si se proyecta no acreditar la carga vigente, esas UD pasan a formar
        // parte del total de reprobadas para aplicar la restricción severa de
        // cuatro o más, sin duplicar las alternativas de bloque.
        return asumirAcreditaEnCurso ? total : total + contarUnidadesEnCursoProyectadas(contexto, enCursoPorId);
    }

    private int contarUnidadesEnCursoProyectadas(AsistenteInscripcionContextoDTO contexto, Set<Long> enCursoPorId) {
        if (contexto == null || contexto.getUnidades() == null || enCursoPorId == null) {
            return 0;
        }
        Set<String> claves = new HashSet<String>();
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad != null && unidad.getUdId() != null && enCursoPorId.contains(unidad.getUdId())) {
                claves.add(claveUnicaProyeccion(unidad));
            }
        }
        return claves.size();
    }

    private Integer obtenerAnioObligatorioPendienteMasAntiguoProyectado(InscripcionContextoDTO contextoBase,
            Set<Long> enCursoPorId, boolean asumirAcreditaEnCurso) {
        EstadoAcademicoDTO estado = contextoBase != null ? contextoBase.getEstadoAcademico() : null;
        if (estado == null || estado.getMateriasReprobadas() == null) {
            return null;
        }
        Integer anioPendiente = null;
        for (InscripcionMateriasReprobadasDTO reprobada : estado.getMateriasReprobadas()) {
            if (reprobada == null || reprobada.getTipoPrograma() == null
                    || !InscripcionUtils.esMateriaObligatoria(reprobada.getTipoPrograma())) {
                continue;
            }
            if (asumirAcreditaEnCurso && reprobada.getIdPrograma() != null && enCursoPorId.contains(reprobada.getIdPrograma())) {
                continue;
            }
            Integer semestre = parseNumero(reprobada.getEstructura());
            Integer anio = obtenerAnioAcademico(semestre);
            if (anio != null && (anioPendiente == null || anio.intValue() < anioPendiente.intValue())) {
                anioPendiente = anio;
            }
        }
        return anioPendiente;
    }

    private String normalizarTexto(String valor) {
        return valor != null ? valor.trim().toUpperCase() : "";
    }

    private ResultadoSimulacionDTO evaluarSeleccion(AsistenteInscripcionContextoDTO contexto, List<Long> unidadesIds,
            boolean validacionFinal) {
        ResultadoSimulacionDTO resultado = new ResultadoSimulacionDTO();
        List<Long> idsSeleccionados = unidadesIds != null ? unidadesIds : Collections.<Long>emptyList();
        resultado.setUnidadesSeleccionadas(new ArrayList<Long>(idsSeleccionados));

        List<UnidadDecisionInscripcionDTO> seleccion = contexto.getUnidades().stream()
                .filter(u -> u.getUdId() != null && idsSeleccionados.contains(u.getUdId()))
                .collect(java.util.stream.Collectors.toList());

        resultado.setTotalMaterias(seleccion.size());
        resultado.setTotalCreditos(sumarCreditos(seleccion));

        boolean usaOfertaVigente = Boolean.TRUE.equals(contexto.getOfertaVigenteReal());
        if (usaOfertaVigente) {
            validarSeleccionConModuloInscripcion(contexto, idsSeleccionados, resultado);
        } else {
            validarSeleccionable(seleccion, resultado);
            validarRangosCarga(contexto, seleccion, resultado);
            validarCargaFijaNuevoIngreso(contexto, seleccion, resultado);
            validarSeleccionElectivasSimulacion(contexto, seleccion, resultado);
            validarMotivosBloqueantesSeleccion(seleccion, resultado);
        }
        advertirPrioritariasOmitidas(contexto, idsSeleccionados, resultado);
        advertirRezagosPendientes(contexto, seleccion, resultado);
        if (validacionFinal) {
            endurecerValidacionFinal(contexto, idsSeleccionados, resultado);
        }

        adjuntarEvaluacionV2DeSeleccion(contexto, idsSeleccionados, resultado);
        // RN 7.1 / 7.1.1 usa la referencia y los adeudos del resultado V2 de la selección.
        ReglaOptativasRn711.validar(contexto, seleccion, resultado);
        if (validacionFinal) {
            validarAvanceCondicionadoRn612(contexto, idsSeleccionados, resultado);
        }

        boolean valida = resultado.getMotivos().isEmpty();
        resultado.setValida(Boolean.valueOf(valida));

        if (valida) {
            resultado.setMensajeGeneral(validacionFinal
                    ? "La selección cumple las validaciones básicas del asistente de inscripción."
                    : "La simulación es consistente con las validaciones básicas del asistente de inscripción.");
            resultado.setImpactoSiguientePeriodo("La selección mantiene una proyección de avance curricular compatible con el periodo académico actual.");
        } else {
            resultado.setMensajeGeneral("La selección presenta restricciones que deben corregirse antes de continuar.");
            resultado.setImpactoSiguientePeriodo("Si no corriges la selección, el sistema puede impedir o limitar la reinscripción final.");
        }

        return resultado;
    }

    /**
     * RN 6.1.2 con la carga elegida: si la selección incluye UD de 5.º en avance
     * condicionado, las pendientes ofertadas (reprobadas, pendientes por baja y
     * obligatorias de 1.º a 4.º) deben incluirse (6.1.2 d) y el antecedente de cada
     * UD de 5.º debe estar acreditado (6.1.2 b). La carga máxima la valida RN 4.2.
     */
    private void validarAvanceCondicionadoRn612(AsistenteInscripcionContextoDTO contexto, List<Long> idsSeleccionados,
            ResultadoSimulacionDTO resultado) {
        ResultadoEvaluacionCurricularV2DTO v2 = resultado.getEvaluacionCurricularV2();
        if (v2 == null || v2.getEvaluacionCargaAcademica() == null || contexto == null || contexto.getUnidades() == null) return;
        EvaluacionCargaAcademicaV2DTO control = v2.getEvaluacionCargaAcademica();
        if (!Boolean.TRUE.equals(control.getAplicaCtr01()) || Boolean.TRUE.equals(control.getAccesoOrdinarioQuinto())
                || Boolean.TRUE.equals(control.getAplicaRn64())) return;
        Set<Long> seleccion = new HashSet<Long>(idsSeleccionados == null ? Collections.<Long>emptyList() : idsSeleccionados);
        List<UnidadDecisionInscripcionDTO> quintoSeleccionadas = new ArrayList<UnidadDecisionInscripcionDTO>();
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades())
            if (unidad.getUdId() != null && seleccion.contains(unidad.getUdId()) && Integer.valueOf(5).equals(unidad.getSemestre()))
                quintoSeleccionadas.add(unidad);
        if (quintoSeleccionadas.isEmpty()) return;
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        for (DecisionUnidadCurricularV2DTO decision : v2.getDecisiones())
            if (decision != null && decision.getIdPrograma() != null) decisiones.put(decision.getIdPrograma(), decision);
        Set<Long> pendientes611 = new HashSet<Long>(control.getObligatoriasPendientesRn611());
        java.util.LinkedHashMap<String, Boolean> pendientesOfertadas = new java.util.LinkedHashMap<String, Boolean>();
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad.getUdId() == null || !Boolean.TRUE.equals(unidad.getOfertada()) || unidad.getClave() == null) continue;
            DecisionUnidadCurricularV2DTO decision = decisiones.get(unidad.getUdId());
            boolean regularizacion = decision != null && decision.getMotivos() != null
                    && (decision.getMotivos().contains(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA)
                            || decision.getMotivos().contains(CodigoMotivoCurricularV2.BAJA_PARCIAL));
            if (!regularizacion && !pendientes611.contains(unidad.getUdId())) continue;
            String clave = unidad.getClave().trim();
            boolean incluida = seleccion.contains(unidad.getUdId());
            pendientesOfertadas.put(clave, Boolean.valueOf(Boolean.TRUE.equals(pendientesOfertadas.get(clave)) || incluida));
        }
        List<String> omitidas = new ArrayList<String>();
        for (Map.Entry<String, Boolean> entrada : pendientesOfertadas.entrySet())
            if (!Boolean.TRUE.equals(entrada.getValue())) omitidas.add(entrada.getKey());
        if (!omitidas.isEmpty()) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    CodigoMotivoCurricularV2.PENDIENTE_OMITIDA_AVANCE_CONDICIONADO.name(),
                    "ALTA",
                    "Faltan UD pendientes ofertadas",
                    "RN 6.1.2 d: para inscribir UD de 5.º con avance condicionado, primero debes incluir tus UD pendientes ofertadas: "
                            + String.join(", ", omitidas) + ".",
                    "Incluye esas UD antes que las de 5.º.",
                    Boolean.TRUE));
        }
        Set<String> sinAntecedente = new java.util.LinkedHashSet<String>();
        for (String decisionUd : control.getDecisionesPorUdQuintoRn61()) {
            String[] partes = decisionUd.split(":");
            if (partes.length < 2 || !partes[1].startsWith("NO_PROCEDE_POR_SERIACION")) continue;
            for (UnidadDecisionInscripcionDTO unidad : quintoSeleccionadas)
                if (partes[0].equals(String.valueOf(unidad.getUdId()))) sinAntecedente.add(unidad.getClave());
        }
        if (!sinAntecedente.isEmpty()) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    "AVANCE_CONDICIONADO_SERIACION_QUINTO",
                    "ALTA",
                    "UD de 5.º sin antecedente acreditado",
                    "RN 6.1.2 b: no procede inscribir " + String.join(", ", sinAntecedente)
                            + " porque su UD antecedente no está acreditada.",
                    "Retírala de la selección.",
                    Boolean.TRUE));
        }
    }

    /**
     * Conserva en el resultado de la validacion la misma evaluacion curricular
     * de consulta que alimenta al Simulador. No sustituye la validacion del
     * modulo de Inscripcion ni realiza ningun cambio de registro.
     */
    private void adjuntarEvaluacionV2DeSeleccion(AsistenteInscripcionContextoDTO contexto,
            List<Long> idsSeleccionados, ResultadoSimulacionDTO resultado) {
        if (contexto == null || resultado == null || contextoEvaluacionCurricularV2Adapter == null
                || evaluacionCurricularV2Service == null) {
            return;
        }
        try {
            ContextoEvaluacionCurricularV2DTO contextoV2 = contextoEvaluacionCurricularV2Adapter
                    .construirDesdeAsistente(contexto);
            contextoV2.getIdsUnidadesPretendidas().clear();
            if (idsSeleccionados != null) {
                contextoV2.getIdsUnidadesPretendidas().addAll(idsSeleccionados);
            }
            if (configuracionEvaluacionCurricularV2Service != null) {
                contextoV2.setVersionReglas(configuracionEvaluacionCurricularV2Service
                        .obtenerConfiguracion().getVersionReglas());
            }
            resultado.setEvaluacionCurricularV2(evaluacionCurricularV2Service.evaluarSombra(contextoV2));
        } catch (RuntimeException ex) {
            // La consulta V2 es evidencia adicional: una falla no debe alterar
            // la validacion vigente de Inscripcion.
            resultado.setEvaluacionCurricularV2(null);
        }
    }

    private void validarSeleccionConModuloInscripcion(AsistenteInscripcionContextoDTO contexto,
            List<Long> idsSeleccionados, ResultadoSimulacionDTO resultado) {
        if (contexto == null || contexto.getContextoBase() == null
                || contexto.getContextoBase().getInscripcionPersona() == null) {
            return;
        }
        try {
            inscripcionFacade.validarPropuestaInscripcion(
                    contexto.getContextoBase().getInscripcionPersona().getIdPersona(), idsSeleccionados);
        } catch (InscripcionException e) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    "VALIDACION_MODULO_INSCRIPCION",
                    "ALTA",
                    "La selección no cumple las reglas de inscripción",
                    e.getMessage(),
                    "Ajusta la selección conforme a la indicación mostrada por el módulo de inscripción.",
                    Boolean.TRUE));
        }
    }

    private void validarSeleccionable(List<UnidadDecisionInscripcionDTO> seleccion, ResultadoSimulacionDTO resultado) {
        for (UnidadDecisionInscripcionDTO unidad : seleccion) {
            if (!Boolean.TRUE.equals(unidad.getSeleccionable()) || Boolean.TRUE.equals(unidad.getBloqueada())) {
                resultado.getMotivos().add(new MotivoDecisionDTO(
                        "UNIDAD_NO_SELECCIONABLE",
                        "ALTA",
                        "Seleccionaste una UD no disponible",
                        "La UD " + unidad.getClave() + " - " + unidad.getNombre()
                                + " no está habilitada para ser seleccionada en este periodo.",
                        "Retírala de la selección y prioriza UD habilitadas.",
                        Boolean.TRUE));
            }
        }
    }

    private void validarRangosCarga(AsistenteInscripcionContextoDTO contexto, List<UnidadDecisionInscripcionDTO> seleccion,
            ResultadoSimulacionDTO resultado) {
        if (esReglaCargaFijaNuevoIngresoAplicable(contexto.getContextoBase())) {
            return;
        }
        int total = seleccion.size();

        if (contexto.getCargaMinima() != null && total < contexto.getCargaMinima().intValue()) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    "CARGA_MINIMA_NO_CUMPLIDA",
                    "ALTA",
                    "Carga mínima no cubierta",
                    "La selección contiene " + total + " UD, pero el mínimo permitido es "
                            + contexto.getCargaMinima() + ".",
                    "Agrega UD habilitadas hasta cubrir la carga mínima.",
                    Boolean.TRUE));
        }

        if (contexto.getCargaMaxima() != null && total > contexto.getCargaMaxima().intValue()) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    "CARGA_MAXIMA_EXCEDIDA",
                    "ALTA",
                    "Carga máxima excedida",
                    "La selección contiene " + total + " UD, pero el máximo permitido es "
                            + contexto.getCargaMaxima() + ".",
                    "Reduce la selección hasta quedar dentro del límite permitido.",
                    Boolean.TRUE));
        }
    }

    private void validarCargaFijaNuevoIngreso(AsistenteInscripcionContextoDTO contexto,
            List<UnidadDecisionInscripcionDTO> seleccion, ResultadoSimulacionDTO resultado) {
        if (!esReglaCargaFijaNuevoIngresoAplicable(contexto.getContextoBase())) {
            return;
        }

        ConfiguracionCargaNuevoIngresoDTO configuracion = obtenerCargaNuevoIngreso(contexto.getContextoBase());
        long obligatoriasSeleccionadas = contarSeleccionPorTipo(seleccion, ConstantesGestor.TEXTO_MATERIA_OBLIGATORIA);
        long optativasSeleccionadas = contarSeleccionPorTipo(seleccion, ConstantesGestor.TEXTO_MATERIA_OPTATIVA);

        if (obligatoriasSeleccionadas != configuracion.getObligatoriasRequeridas()
                || optativasSeleccionadas != configuracion.getOptativasRequeridas()) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    "CARGA_FIJA_NUEVO_INGRESO_INVALIDA",
                    "ALTA",
                    "Carga fija de nuevo ingreso incumplida",
                    "Según la configuración de nuevo ingreso debes seleccionar "
                            + configuracion.getObligatoriasRequeridas()
                            + " unidades didácticas obligatorias y "
                            + configuracion.getOptativasRequeridas()
                            + " unidades didácticas optativas. La selección actual contiene "
                            + obligatoriasSeleccionadas + " obligatoria(s) y " + optativasSeleccionadas
                            + " optativa(s).",
                    "Ajusta la selección hasta cumplir exactamente con la carga fija del primer semestre.",
                    Boolean.TRUE));
        }
    }

    private void advertirPrioritariasOmitidas(AsistenteInscripcionContextoDTO contexto, List<Long> idsSeleccionados,
            ResultadoSimulacionDTO resultado) {
        List<UnidadDecisionInscripcionDTO> omitidas = contexto.getUnidades().stream()
                .filter(u -> Boolean.TRUE.equals(u.getPrioritaria()))
                .filter(u -> u.getUdId() != null && !idsSeleccionados.contains(u.getUdId()))
                .collect(java.util.stream.Collectors.toList());
        if (omitidas.isEmpty()) return;
        List<String> claves = omitidas.stream().map(UnidadDecisionInscripcionDTO::getClave)
                .filter(StringUtils::isNotBlank).distinct().collect(java.util.stream.Collectors.toList());
        resultado.getAdvertencias().add("No seleccionaste "
                + (omitidas.size() == 1 ? "la UD prioritaria" : "UD prioritarias")
                + (claves.isEmpty() ? " ofertada" : " ofertadas: " + StringUtils.join(claves, ", "))
                + ". Revisa la recomendación de regularización.");
    }

    private void advertirRezagosPendientes(AsistenteInscripcionContextoDTO contexto,
            List<UnidadDecisionInscripcionDTO> seleccion, ResultadoSimulacionDTO resultado) {
        if (contexto == null || contexto.getPendientesPlan() == null) {
            return;
        }

        boolean atiendeOptativaRez = seleccion.stream()
                .anyMatch(u -> u.getTipoUd() != null
                        && InscripcionUtils.esMateriaOptativa(u.getTipoUd())
                        && !"OPCIONAL".equalsIgnoreCase(u.getEstatusPeriodo())
                        && u.getSemestre() != null
                        && u.getSemestre().intValue() < obtenerSemestreReferenciaEscenarios(contexto));

        if (valor(contexto.getPendientesPlan().getOptativasRezagadas()) > 0 && !atiendeOptativaRez) {
            resultado.getAdvertencias().add("No estás atendiendo UD optativas rezagadas, aunque siguen pendientes en tu trayectoria académica.");
        }

        boolean existenElectivasElegibles = contexto.getUnidades().stream()
                .anyMatch(u -> u.getTipoUd() != null
                        && InscripcionUtils.esMateriaElectiva(u.getTipoUd())
                        && Boolean.TRUE.equals(u.getSeleccionable()));

        boolean seleccionaElectiva = seleccion.stream()
                .anyMatch(u -> u.getTipoUd() != null && InscripcionUtils.esMateriaElectiva(u.getTipoUd()));

        if (valor(contexto.getPendientesPlan().getElectivasFaltantes()) > 0
                && existenElectivasElegibles
                && !seleccionaElectiva) {
            resultado.getAdvertencias().add("Tienes UD electivas pendientes y en esta selección no estás considerando ninguna UD electiva elegible.");
        }
    }

    private void validarMotivosBloqueantesSeleccion(List<UnidadDecisionInscripcionDTO> seleccion,
            ResultadoSimulacionDTO resultado) {
        for (UnidadDecisionInscripcionDTO unidad : seleccion) {
            if (unidad.getMotivos() == null) {
                continue;
            }
            for (MotivoDecisionDTO motivo : unidad.getMotivos()) {
                if (motivo != null && Boolean.TRUE.equals(motivo.getBloqueante())) {
                    resultado.getMotivos().add(new MotivoDecisionDTO(
                            motivo.getCodigo(),
                            motivo.getSeveridad(),
                    "La UD " + unidad.getClave() + " tiene un bloqueo activo",
                    motivo.getMensajeDetallado(),
                    motivo.getAccionSugerida(),
                    Boolean.TRUE));
                }
            }
        }
    }

    private void endurecerValidacionFinal(AsistenteInscripcionContextoDTO contexto, List<Long> idsSeleccionados,
            ResultadoSimulacionDTO resultado) {
        bloquearOmisionesObligatoriasAnteriores(contexto, idsSeleccionados, resultado);
        List<UnidadDecisionInscripcionDTO> omitidas = contexto.getUnidades().stream()
                .filter(u -> Boolean.TRUE.equals(u.getPrioritaria()))
                .filter(u -> u.getUdId() != null && !idsSeleccionados.contains(u.getUdId()))
                .collect(java.util.stream.Collectors.toList());

        for (UnidadDecisionInscripcionDTO unidad : omitidas) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    "PRIORITARIA_OMITIDA_EN_VALIDACION_FINAL",
                    "MEDIA",
                    "Omitiste una UD prioritaria",
                    "La UD " + unidad.getClave() + " - " + unidad.getNombre()
                            + " está marcada como prioritaria y no fue incluida en la selección final.",
                    "Revisa si debes incluirla antes de concluir la reinscripción.",
                    Boolean.FALSE));
        }

        List<UnidadDecisionInscripcionDTO> seleccion = contexto.getUnidades().stream()
                .filter(u -> u.getUdId() != null && idsSeleccionados.contains(u.getUdId()))
                .collect(java.util.stream.Collectors.toList());

        boolean atiendeOptativaRez = seleccion.stream()
                .anyMatch(u -> u.getTipoUd() != null
                        && InscripcionUtils.esMateriaOptativa(u.getTipoUd())
                        && !"OPCIONAL".equalsIgnoreCase(u.getEstatusPeriodo())
                        && u.getSemestre() != null
                        && u.getSemestre().intValue() < obtenerSemestreReferenciaEscenarios(contexto));

        if (contexto.getPendientesPlan() != null
                && valor(contexto.getPendientesPlan().getOptativasRezagadas()) > 0
                && !atiendeOptativaRez) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    "OPTATIVA_REZAGADA_OMITIDA",
                    "MEDIA",
                    "Omitiste UD optativas rezagadas",
                    "La selección final no atiende UD optativas pendientes de semestres previos, lo que puede concentrar carga académica futura.",
                    "Incluye al menos una UD optativa rezagada si la oferta y tu carga académica lo permiten.",
                    Boolean.FALSE));
        }

        boolean existenElectivasElegibles = contexto.getUnidades().stream()
                .anyMatch(u -> u.getTipoUd() != null
                        && InscripcionUtils.esMateriaElectiva(u.getTipoUd())
                        && Boolean.TRUE.equals(u.getSeleccionable()));
        boolean seleccionaElectiva = seleccion.stream()
                .anyMatch(u -> u.getTipoUd() != null && InscripcionUtils.esMateriaElectiva(u.getTipoUd()));

        if (contexto.getPendientesPlan() != null
                && valor(contexto.getPendientesPlan().getElectivasFaltantes()) > 0
                && existenElectivasElegibles
                && !seleccionaElectiva) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    "ELECTIVA_PENDIENTE_OMITIDA",
                    "MEDIA",
                    "Omitiste UD electivas pendientes",
                "La selección final no contempla UD electivas, aunque el Programa educativo todavía tiene UD electivas pendientes y existe oferta elegible.",
                "Evalúa incorporar una UD electiva para evitar rezagos al cierre del Programa educativo.",
                    Boolean.FALSE));
        }
    }

    /**
     * RN-4.2 e. No es suficiente marcar una UD como prioritaria en la tabla:
     * la confirmación debe impedir sustituir una obligatoria anterior nunca
     * inscrita por una UD nueva del semestre de referencia o posterior.
     */
    private void bloquearOmisionesObligatoriasAnteriores(AsistenteInscripcionContextoDTO contexto,
            List<Long> idsSeleccionados, ResultadoSimulacionDTO resultado) {
        if (contexto == null || contexto.getUnidades() == null || resultado == null) return;
        int referencia = contexto.getSemestreReferenciaRn69() == null ? 1
                : contexto.getSemestreReferenciaRn69().intValue();
        List<UnidadDecisionInscripcionDTO> omitidas = new ArrayList<UnidadDecisionInscripcionDTO>();
        boolean seleccionaUnidadNueva = false;
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad == null || unidad.getSemestre() == null) continue;
            boolean seleccionada = unidad.getUdId() != null && idsSeleccionados.contains(unidad.getUdId());
            if (seleccionada && unidad.getSemestre().intValue() >= referencia && esNuncaInscrita(unidad)) {
                seleccionaUnidadNueva = true;
            }
            if (!seleccionada && unidad.getSemestre().intValue() < referencia
                    && esObligatoriaPendienteOfertadaElegible(unidad) && esNuncaInscrita(unidad)) {
                omitidas.add(unidad);
            }
        }
        if (!seleccionaUnidadNueva || omitidas.isEmpty()) return;
        ordenarParaPreseleccion(omitidas);
        StringBuilder claves = new StringBuilder();
        for (UnidadDecisionInscripcionDTO unidad : omitidas) {
            if (claves.length() > 0) claves.append(", ");
            claves.append(unidad.getClave());
        }
        resultado.getMotivos().add(new MotivoDecisionDTO(
                "OBLIGATORIA_ANTERIOR_OMITIDA_RN_4_2_E",
                "ALTA",
                "Debes incluir obligatorias pendientes de semestres anteriores",
                "Antes de inscribir unidades nuevas de " + referencia
                        + ".º o posteriores, debes incluir las obligatorias pendientes de semestres anteriores: "
                        + claves + ".",
                "Incluye primero estas unidades para continuar con la validación.",
                Boolean.TRUE));
    }

    private void validarSeleccionOptativasSimulacion(List<UnidadDecisionInscripcionDTO> seleccion,
            ResultadoSimulacionDTO resultado) {
        java.util.Map<String, List<UnidadDecisionInscripcionDTO>> optativasPorBloqueSemestre = new java.util.HashMap<String, List<UnidadDecisionInscripcionDTO>>();
        java.util.Map<String, Integer> optativasPorClave = new java.util.HashMap<String, Integer>();

        for (UnidadDecisionInscripcionDTO unidad : seleccion) {
            if (!InscripcionUtils.esMateriaOptativa(unidad.getTipoUd())) {
                continue;
            }

            String bloqueSemestre = String.valueOf(unidad.getSemestre()) + "-" + String.valueOf(unidad.getBloque());
            if (!optativasPorBloqueSemestre.containsKey(bloqueSemestre)) {
                optativasPorBloqueSemestre.put(bloqueSemestre, new ArrayList<UnidadDecisionInscripcionDTO>());
            }
            optativasPorBloqueSemestre.get(bloqueSemestre).add(unidad);

            if (unidad.getClave() != null) {
                int cantidad = optativasPorClave.containsKey(unidad.getClave()) ? optativasPorClave.get(unidad.getClave()) : 0;
                optativasPorClave.put(unidad.getClave(), cantidad + 1);
            }
        }

        for (java.util.Map.Entry<String, List<UnidadDecisionInscripcionDTO>> entry : optativasPorBloqueSemestre.entrySet()) {
            if (entry.getValue().size() > 1) {
                resultado.getMotivos().add(new MotivoDecisionDTO(
                        "OPTATIVA_DUPLICADA_EN_BLOQUE",
                        "ALTA",
                        "UD optativa duplicada en bloque",
                        "Solo se permite seleccionar una unidad didáctica optativa por bloque. Se detectaron "
                                + entry.getValue().size() + " UD optativas para el bloque/semestre " + entry.getKey() + ".",
                        "Deja solo una UD optativa en ese bloque.",
                        Boolean.TRUE));
            }
        }

        for (java.util.Map.Entry<String, Integer> entry : optativasPorClave.entrySet()) {
            if (entry.getValue().intValue() > 1) {
                resultado.getMotivos().add(new MotivoDecisionDTO(
                        "OPTATIVA_MISMA_CLAVE",
                        "ALTA",
                        "UD optativa repetida",
                        "No es posible seleccionar la misma unidad didáctica optativa más de una vez. La clave "
                                + entry.getKey() + " aparece " + entry.getValue() + " veces.",
                        "Sustituye las repeticiones por otra UD válida.",
                        Boolean.TRUE));
            }
        }
    }

    private void validarSeleccionElectivasSimulacion(AsistenteInscripcionContextoDTO contexto,
            List<UnidadDecisionInscripcionDTO> seleccion, ResultadoSimulacionDTO resultado) {
        Long maxElectivas = obtenerCantidadMaximaMateriasElectivas(contexto);
        if (maxElectivas == null) {
            return;
        }

        long electivasSeleccionadas = seleccion.stream()
                .filter(u -> InscripcionUtils.esMateriaElectiva(u.getTipoUd()))
                .count();

        if (electivasSeleccionadas > maxElectivas.longValue()) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    "ELECTIVA_MAXIMA_EXCEDIDA",
                    "ALTA",
                    "Excediste el máximo de UD electivas",
                    "Seleccionaste " + electivasSeleccionadas + " UD electivas, pero el máximo permitido es "
                            + maxElectivas + ".",
                    "Reduce el número de UD electivas seleccionadas.",
                    Boolean.TRUE));
        }
    }

    private ConfiguracionCargaNuevoIngresoDTO obtenerCargaNuevoIngreso(InscripcionContextoDTO contextoBase) {
        return inscripcionService.obtenerConfiguracionCargaNuevoIngreso(
                contextoBase.getInscripcionPersona().getIdPlan(), contextoBase.getInscripcionPersona().getIdPersona());
    }

    private int obtenerUmbralRecuperacionAsistente(InscripcionContextoDTO contextoBase) {
        return inscripcionService.obtenerConfiguracionCargaIrregular(
                contextoBase.getInscripcionPersona().getIdPlan()).getMinReprobadasPriorizarAsistente();
    }

    private boolean esReglaCargaFijaNuevoIngresoAplicable(InscripcionContextoDTO contextoBase) {
        if (contextoBase == null || contextoBase.getEstadoAcademico() == null) {
            return false;
        }
        EstadoAcademicoDTO estado = contextoBase.getEstadoAcademico();
        boolean primerSemestrePendiente = Boolean.TRUE.equals(estado.getPrimerSemestrePendiente());
        if (!Boolean.TRUE.equals(estado.getEsNuevoIngreso()) && !primerSemestrePendiente) {
            return false;
        }
        ConfiguracionCargaNuevoIngresoDTO configuracion = obtenerCargaNuevoIngreso(contextoBase);
        return Boolean.TRUE.equals(configuracion.getActiva())
                && (!primerSemestrePendiente || Boolean.TRUE.equals(configuracion.getForzarPrimerSemestrePendiente()));
    }

    private long contarDisponiblesPorTipo(List<InscripcionMateriasDTO> materiasDisponibles, String tipoPrograma) {
        if (materiasDisponibles == null) {
            return 0L;
        }
        return materiasDisponibles.stream()
                .filter(materia -> materia.getTipoPrograma() != null)
                .filter(materia -> tipoPrograma.equalsIgnoreCase(materia.getTipoPrograma()))
                .count();
    }

    private long contarSeleccionPorTipo(List<UnidadDecisionInscripcionDTO> seleccion, String tipoUd) {
        if (seleccion == null) {
            return 0L;
        }
        return seleccion.stream()
                .filter(unidad -> unidad.getTipoUd() != null)
                .filter(unidad -> tipoUd.equalsIgnoreCase(unidad.getTipoUd()))
                .count();
    }

    private Long obtenerCantidadMaximaMateriasElectivas(AsistenteInscripcionContextoDTO contexto) {
        if (contexto == null || contexto.getContextoBase() == null || contexto.getContextoBase().getEstadoAcademico() == null) {
            return null;
        }
        return contexto.getContextoBase().getEstadoAcademico().getCantidadMaximaMateriasElectivas();
    }

    private List<EscenarioCargaDTO> construirEscenarios(AsistenteInscripcionContextoDTO contexto) {
        if (contexto == null || contexto.getUnidades() == null || contexto.getUnidades().isEmpty()) {
            return Collections.emptyList();
        }
        if (contextoEvaluacionCurricularV2Adapter == null || evaluacionCurricularV2Service == null) {
            return Collections.emptyList();
        }
        try {
            ContextoEvaluacionCurricularV2DTO contextoV2 = contextoEvaluacionCurricularV2Adapter.construirDesdeAsistente(contexto);
            if (configuracionEvaluacionCurricularV2Service != null) {
                contextoV2.setVersionReglas(configuracionEvaluacionCurricularV2Service.obtenerConfiguracion().getVersionReglas());
            }
            ResultadoEvaluacionCurricularV2DTO resultado = evaluacionCurricularV2Service.evaluarSombra(contextoV2);
            return construirEscenariosDesdeV2(contexto, resultado);
        } catch (RuntimeException ex) {
            // La proyeccion no puede sustituir V2 con reglas locales si la evaluacion falla.
            return Collections.emptyList();
        }
    }

    /** Construye alternativas de consulta desde decisiones y limites normativos V2. */
    private List<EscenarioCargaDTO> construirEscenariosDesdeV2(AsistenteInscripcionContextoDTO contexto,
            ResultadoEvaluacionCurricularV2DTO resultado) {
        if (resultado == null || resultado.getEvaluacionCargaAcademica() == null) return Collections.emptyList();
        Integer minimo = resultado.getEvaluacionCargaAcademica().getCargaMinimaNormativa();
        Integer maximo = resultado.getEvaluacionCargaAcademica().getCargaMaximaNormativa();
        if (minimo == null || maximo == null || maximo.intValue() <= 0) return Collections.emptyList();

        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new LinkedHashMap<Long, DecisionUnidadCurricularV2DTO>();
        for (DecisionUnidadCurricularV2DTO decision : resultado.getDecisiones()) {
            if (decision != null && decision.getIdPrograma() != null) decisiones.put(decision.getIdPrograma(), decision);
        }
        final boolean soloRegularizacion = Boolean.TRUE.equals(resultado.getEvaluacionCargaAcademica().getAplicaRn64());
        final Set<Long> optativasAdicionales = new HashSet<Long>(
                resultado.getEvaluacionCargaAcademica().getUdsOptativasAdicionalesRn711());
        List<UnidadDecisionInscripcionDTO> candidatas = new ArrayList<UnidadDecisionInscripcionDTO>();
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad == null || unidad.getUdId() == null || "ACREDITADA".equalsIgnoreCase(unidad.getEstatusHistorico())) continue;
            // La proyeccion compara alternativas que pueden intentarse en el
            // periodo objetivo; un adeudo sin oferta permanece en Prioritarias.
            if (!Boolean.TRUE.equals(unidad.getOfertada())) continue;
            // La proyección usa el resultado registrado. Una UD en curso sólo puede
            // incorporarse después de que Expectativa haya construido una hipótesis.
            if (esUnidadEnCurso(unidad)) continue;
            DecisionUnidadCurricularV2DTO decision = decisiones.get(unidad.getUdId());
            boolean prioritaria = decision != null && Boolean.TRUE.equals(decision.getPrioritaria());
            boolean habilitada = decision != null && Boolean.TRUE.equals(decision.getHabilitada());
            boolean reprobada = esUnidadReprobada(unidad);
            // Una prioridad identifica atencion, pero no convierte una decision bloqueada
            // en alternativa de carga. Las propuestas solo contienen UD habilitadas por V2.
            boolean regularizable = reprobada || (decision != null
                    && (decision.getMotivos().contains(CodigoMotivoCurricularV2.RUTA_REGULARIZACION_NUNCA_INSCRITA)
                        || decision.getMotivos().contains(CodigoMotivoCurricularV2.BAJA_PARCIAL)));
            if (habilitada && (!soloRegularizacion || regularizable)) candidatas.add(unidad);
        }
        Collections.sort(candidatas, (a, b) -> {
            int categoriaA = prioridadProyeccionV2(a, contexto, optativasAdicionales);
            int categoriaB = prioridadProyeccionV2(b, contexto, optativasAdicionales);
            if (categoriaA != categoriaB) return Integer.compare(categoriaA, categoriaB);
            // Para avance, el siguiente semestre compatible se atiende antes que niveles posteriores.
            if (categoriaA >= 2) {
                int semestre = compararNullable(a.getSemestre(), b.getSemestre());
                if (semestre != 0) return semestre;
            }
            return compararUnidades(a, b);
        });
        if (candidatas.isEmpty()) return Collections.emptyList();

        int limite = Math.min(maximo.intValue(), candidatas.size());
        int reducida = Math.min(Math.max(1, minimo.intValue()), limite);
        int intermedia = Math.min(limite, Math.max(reducida, (reducida + limite) / 2));
        List<EscenarioCargaDTO> escenarios = new ArrayList<EscenarioCargaDTO>();
        agregarEscenarioV2(escenarios, "MINIMO", "Carga reducida", "Alternativa menor compatible con los límites aplicables.", candidatas, reducida, soloRegularizacion);
        agregarEscenarioV2(escenarios, "BALANCEADO", "Carga intermedia", "Alternativa entre el mínimo aplicable y tu límite.", candidatas, intermedia, soloRegularizacion);
        agregarEscenarioV2(escenarios, "MAXIMO", "Carga intensiva", "Alternativa máxima compatible con tu límite.", candidatas, limite, soloRegularizacion);
        return escenarios;
    }

    private boolean esUnidadEnCurso(UnidadDecisionInscripcionDTO unidad) {
        return unidad != null && ("EN_CURSO".equalsIgnoreCase(unidad.getEstatusHistorico())
                || "EN CURSO".equalsIgnoreCase(unidad.getEstatusHistorico())
                || "EN_CURSO".equalsIgnoreCase(unidad.getEstatusPeriodo())
                || "EN CURSO".equalsIgnoreCase(unidad.getEstatusPeriodo()));
    }

    /** Orden de propuesta: reprobadas, bajas por UD y avance secuencial por tipo curricular. */
    private int prioridadProyeccionV2(UnidadDecisionInscripcionDTO unidad, AsistenteInscripcionContextoDTO contexto,
            Set<Long> optativasAdicionales) {
        if (esUnidadReprobada(unidad)) return 0;
        if (esUnidadConBajaParcial(unidad, contexto)) return 1;
        if (unidad.getTipoUd() != null && InscripcionUtils.esMateriaObligatoria(unidad.getTipoUd())) return 2;
        if (unidad.getTipoUd() != null && InscripcionUtils.esMateriaOptativa(unidad.getTipoUd())) {
            return optativasAdicionales.contains(unidad.getUdId()) ? 4 : 3;
        }
        return 5;
    }

    private boolean esUnidadReprobada(UnidadDecisionInscripcionDTO unidad) {
        return unidad != null && ("REPROBADA".equalsIgnoreCase(unidad.getEstatusHistorico())
                || "NO_ACREDITADA".equalsIgnoreCase(unidad.getEstatusHistorico()));
    }

    /** Sólo una baja parcial relacionable por UD constituye una recuperación en la propuesta. */
    private boolean esUnidadConBajaParcial(UnidadDecisionInscripcionDTO unidad, AsistenteInscripcionContextoDTO contexto) {
        if (unidad == null || contexto == null || contexto.getContextoBase() == null) return false;
        for (InscripcionBajasDTO baja : obtenerBajasParciales(contexto.getContextoBase())) {
            if (esMismaMateria(unidad.getUdId(), baja.getIdPrograma(), unidad.getClave(), baja.getClavePrograma())) return true;
        }
        return false;
    }

    private void agregarEscenarioV2(List<EscenarioCargaDTO> destinos, String tipo, String nombre, String descripcion,
            List<UnidadDecisionInscripcionDTO> candidatas, int cantidad, boolean soloRegularizacion) {
        List<UnidadDecisionInscripcionDTO> seleccion = new ArrayList<UnidadDecisionInscripcionDTO>(candidatas.subList(0, cantidad));
        Set<Long> ids = new LinkedHashSet<Long>();
        for (UnidadDecisionInscripcionDTO unidad : seleccion) ids.add(unidad.getUdId());
        for (EscenarioCargaDTO existente : destinos) {
            if (new LinkedHashSet<Long>(existente.getUnidadesIds()).equals(ids)) return;
        }
        EscenarioCargaDTO escenario = crearEscenarioBase(tipo, nombre, descripcion, seleccion);
        if ("MINIMO".equals(tipo)) {
            escenario.setBeneficioPrincipal("Atiende primero las UD que requieren regularización o recuperación.");
            escenario.setRiesgoGeneral("Incluye menos UD para atender simultáneamente.");
        } else if ("BALANCEADO".equals(tipo)) {
            escenario.setBeneficioPrincipal("Combina regularización, recuperación y avance compatible.");
            escenario.setRiesgoGeneral("Agrega " + Math.max(0, cantidad - destinos.get(0).getTotalMaterias())
                    + " UD respecto de la reducida.");
        } else {
            escenario.setBeneficioPrincipal(soloRegularizacion
                    ? "Incluye las UD de regularización disponibles dentro de tu límite."
                    : "Integra el mayor número de UD compatibles con tu límite individual.");
            escenario.setRiesgoGeneral("Mayor número de UD simultáneas; usa tu máximo aplicable.");
        }
        escenario.getRazones().add("Propuesta informativa: se valida nuevamente en el Simulador.");
        destinos.add(escenario);
    }

    private EscenarioCargaDTO construirEscenarioMinimo(List<UnidadDecisionInscripcionDTO> elegibles,
            AsistenteInscripcionContextoDTO contexto) {
        int meta = contexto.getCargaMinima() != null ? contexto.getCargaMinima().intValue() : 0;
        List<UnidadDecisionInscripcionDTO> seleccion = new ArrayList<UnidadDecisionInscripcionDTO>();

        agregarSinDuplicar(seleccion, filtrarPrioritarias(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarEstrategicas(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarOptativasRezagadas(elegibles, contexto), meta);
        agregarSinDuplicar(seleccion, filtrarObligatoriasElegibles(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarCondicionadas(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarRestoElegible(elegibles), meta);

        EscenarioCargaDTO dto = crearEscenarioBase("MINIMO", "Mínimo viable",
                "Cubre la carga mínima de UD que deberá integrarse prioritariamente con las UD obligatorias del semestre de referencia.", seleccion);
        dto.setRiesgoGeneral("Avance conservador; podrías avanzar menos este periodo.");
        dto.setBeneficioPrincipal("Reduce riesgo académico inmediato y atiende regularización.");
        dto.getRazones().add("Prioriza UD reprobadas ofertadas.");
        if (contexto.getPendientesPlan() != null && valor(contexto.getPendientesPlan().getOptativasRezagadas()) > 0) {
            dto.getRazones().add("Contiene el rezago de UD optativas de semestres previos.");
        }
        dto.getRazones().add("Respeta la carga mínima definida por el Programa educativo.");
        return dto;
    }

    private EscenarioCargaDTO construirEscenarioBalanceado(List<UnidadDecisionInscripcionDTO> elegibles,
            AsistenteInscripcionContextoDTO contexto) {
        int max = contexto.getCargaMaxima() != null ? contexto.getCargaMaxima().intValue() : elegibles.size();
        int min = contexto.getCargaMinima() != null ? contexto.getCargaMinima().intValue() : 0;
        int meta = Math.min(max, Math.max(min, (min + max) / 2));

        List<UnidadDecisionInscripcionDTO> seleccion = new ArrayList<UnidadDecisionInscripcionDTO>();
        agregarSinDuplicar(seleccion, filtrarPrioritarias(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarEstrategicas(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarOptativasRezagadas(elegibles, contexto), meta);
        agregarSinDuplicar(seleccion, filtrarRecomendadas(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarElectivasPendientes(elegibles, contexto), meta);
        agregarSinDuplicar(seleccion, filtrarCondicionadas(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarRestoElegible(elegibles), meta);

        EscenarioCargaDTO dto = crearEscenarioBase("BALANCEADO", "Balanceado",
                "Cubre una carga académica equilibrada de UD para combinar regularización con avance curricular.", seleccion);
        dto.setRiesgoGeneral("Riesgo medio; exige un esfuerzo sostenido durante el periodo.");
        dto.setBeneficioPrincipal("Equilibra avance, regularización y desbloqueo de trayectoria académica.");
        dto.getRazones().add("Incluye UD prioritarias, seriadas y recomendadas.");
        if (contexto.getPendientesPlan() != null && valor(contexto.getPendientesPlan().getElectivasFaltantes()) > 0) {
            dto.getRazones().add("Mantiene espacio para atender UD electivas faltantes sin descuidar la regularización.");
        }
        dto.getRazones().add("Mantiene una carga académica intermedia razonable.");
        return dto;
    }

    private EscenarioCargaDTO construirEscenarioMaximo(List<UnidadDecisionInscripcionDTO> elegibles,
            AsistenteInscripcionContextoDTO contexto) {
        int meta = contexto.getCargaMaxima() != null ? contexto.getCargaMaxima().intValue() : elegibles.size();
        List<UnidadDecisionInscripcionDTO> seleccion = new ArrayList<UnidadDecisionInscripcionDTO>();

        agregarSinDuplicar(seleccion, filtrarPrioritarias(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarEstrategicas(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarOptativasRezagadas(elegibles, contexto), meta);
        agregarSinDuplicar(seleccion, filtrarRecomendadas(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarElectivasPendientes(elegibles, contexto), meta);
        agregarSinDuplicar(seleccion, filtrarCondicionadas(elegibles), meta);
        agregarSinDuplicar(seleccion, filtrarRestoElegible(elegibles), meta);

        EscenarioCargaDTO dto = crearEscenarioBase("MAXIMO", "Máximo permitido",
                "Cubre la carga académica máxima normativamente permitida con las UD elegibles del periodo.", seleccion);
        dto.setRiesgoGeneral("Mayor exigencia operativa y académica en el periodo.");
        dto.setBeneficioPrincipal("Maximiza el avance posible dentro de las reglas vigentes.");
        dto.getRazones().add("Aprovecha el tope de carga académica permitido.");
        dto.getRazones().add("Busca adelantar UD elegibles del periodo y reducir rezagos acumulados.");
        return dto;
    }

    private EscenarioCargaDTO crearEscenarioBase(String tipo, String nombre, String descripcion,
            List<UnidadDecisionInscripcionDTO> seleccion) {
        EscenarioCargaDTO dto = new EscenarioCargaDTO();
        dto.setTipoEscenario(tipo);
        dto.setNombre(nombre);
        dto.setDescripcion(descripcion);
        dto.setTotalMaterias(seleccion.size());
        dto.setTotalCreditos(sumarCreditos(seleccion));
        dto.setUnidadesIds(seleccion.stream()
                .filter(u -> u.getUdId() != null)
                .map(UnidadDecisionInscripcionDTO::getUdId)
                .collect(java.util.stream.Collectors.toList()));
        return dto;
    }

    private boolean esUnidadSeleccionableEscenario(UnidadDecisionInscripcionDTO unidad) {
        return unidad != null
                && Boolean.TRUE.equals(unidad.getSeleccionable())
                && !"ACREDITADA".equalsIgnoreCase(unidad.getEstatusHistorico());
    }

    private List<UnidadDecisionInscripcionDTO> filtrarPrioritarias(List<UnidadDecisionInscripcionDTO> unidades) {
        return unidades.stream()
                .filter(u -> Boolean.TRUE.equals(u.getPrioritaria()))
                .sorted(this::compararUnidades)
                .collect(java.util.stream.Collectors.toList());
    }

    private List<UnidadDecisionInscripcionDTO> filtrarRecomendadas(List<UnidadDecisionInscripcionDTO> unidades) {
        return unidades.stream()
                .filter(u -> Boolean.TRUE.equals(u.getRecomendada()) && !Boolean.TRUE.equals(u.getPrioritaria()))
                .sorted(this::compararUnidades)
                .collect(java.util.stream.Collectors.toList());
    }

    private List<UnidadDecisionInscripcionDTO> filtrarEstrategicas(List<UnidadDecisionInscripcionDTO> unidades) {
        return unidades.stream()
                .filter(u -> !u.getDesbloquea().isEmpty() && !Boolean.TRUE.equals(u.getPrioritaria()))
                .sorted(this::compararUnidades)
                .collect(java.util.stream.Collectors.toList());
    }

    private List<UnidadDecisionInscripcionDTO> filtrarOptativasRezagadas(List<UnidadDecisionInscripcionDTO> unidades,
            AsistenteInscripcionContextoDTO contexto) {
        if (contexto.getPendientesPlan() == null || valor(contexto.getPendientesPlan().getOptativasFaltantes()) <= 0) {
            return Collections.emptyList();
        }
        final int semestreReferencia = obtenerSemestreReferenciaEscenarios(contexto);
        return unidades.stream()
                .filter(u -> u.getTipoUd() != null && InscripcionUtils.esMateriaOptativa(u.getTipoUd()))
                .filter(u -> !"OPCIONAL".equalsIgnoreCase(u.getEstatusPeriodo()))
                .filter(u -> u.getSemestre() != null && u.getSemestre().intValue() < semestreReferencia)
                .filter(u -> !"ACREDITADA".equalsIgnoreCase(u.getEstatusHistorico()))
                .sorted(this::compararUnidades)
                .collect(java.util.stream.Collectors.toList());
    }

    private List<UnidadDecisionInscripcionDTO> filtrarElectivasPendientes(List<UnidadDecisionInscripcionDTO> unidades,
            AsistenteInscripcionContextoDTO contexto) {
        if (contexto.getPendientesPlan() == null || valor(contexto.getPendientesPlan().getElectivasFaltantes()) <= 0) {
            return Collections.emptyList();
        }
        return unidades.stream()
                .filter(u -> u.getTipoUd() != null && InscripcionUtils.esMateriaElectiva(u.getTipoUd()))
                .sorted(this::compararUnidades)
                .collect(java.util.stream.Collectors.toList());
    }

    private List<UnidadDecisionInscripcionDTO> filtrarObligatoriasElegibles(List<UnidadDecisionInscripcionDTO> unidades) {
        return unidades.stream()
                .filter(u -> u.getTipoUd() != null && InscripcionUtils.esMateriaObligatoria(u.getTipoUd()))
                .filter(u -> !Boolean.TRUE.equals(u.getPrioritaria()))
                .sorted(this::compararUnidades)
                .collect(java.util.stream.Collectors.toList());
    }

    private List<UnidadDecisionInscripcionDTO> filtrarCondicionadas(List<UnidadDecisionInscripcionDTO> unidades) {
        return unidades.stream()
                .filter(u -> Boolean.TRUE.equals(u.getCondicionada()) && !Boolean.TRUE.equals(u.getPrioritaria()))
                .sorted(this::compararUnidades)
                .collect(java.util.stream.Collectors.toList());
    }

    private List<UnidadDecisionInscripcionDTO> filtrarRestoElegible(List<UnidadDecisionInscripcionDTO> unidades) {
        return unidades.stream()
                .filter(u -> !Boolean.TRUE.equals(u.getPrioritaria())
                        && !Boolean.TRUE.equals(u.getRecomendada())
                        && !Boolean.TRUE.equals(u.getCondicionada()))
                .sorted(this::compararUnidades)
                .collect(java.util.stream.Collectors.toList());
    }

    private void agregarSinDuplicar(List<UnidadDecisionInscripcionDTO> destino, List<UnidadDecisionInscripcionDTO> origen,
            int maximo) {
        for (UnidadDecisionInscripcionDTO unidad : origen) {
            if (destino.size() >= maximo) {
                return;
            }
            if (!contieneUnidad(destino, unidad)) {
                destino.add(unidad);
            }
        }
    }

    private boolean contieneUnidad(List<UnidadDecisionInscripcionDTO> lista, UnidadDecisionInscripcionDTO unidad) {
        for (UnidadDecisionInscripcionDTO actual : lista) {
            if (actual.getUdId() != null && unidad.getUdId() != null && actual.getUdId().equals(unidad.getUdId())) {
                return true;
            }
            if (actual.getClave() != null && unidad.getClave() != null
                    && actual.getClave().equalsIgnoreCase(unidad.getClave())) {
                return true;
            }
        }
        return false;
    }

    private int compararUnidades(UnidadDecisionInscripcionDTO a, UnidadDecisionInscripcionDTO b) {
        int cmpSem = compararNullable(a.getSemestre(), b.getSemestre());
        if (cmpSem != 0) {
            return cmpSem;
        }
        int cmpBloque = compararNullable(a.getBloque(), b.getBloque());
        if (cmpBloque != 0) {
            return cmpBloque;
        }
        if (a.getClave() == null && b.getClave() == null) {
            return 0;
        }
        if (a.getClave() == null) {
            return 1;
        }
        if (b.getClave() == null) {
            return -1;
        }
        return a.getClave().compareToIgnoreCase(b.getClave());
    }

    private int compararNullable(Integer a, Integer b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return 1;
        }
        if (b == null) {
            return -1;
        }
        return a.compareTo(b);
    }

    private int obtenerSemestreReferenciaEscenarios(AsistenteInscripcionContextoDTO contexto) {
        int semestreReferencia = 0;
        if (contexto == null || contexto.getUnidades() == null) {
            return semestreReferencia;
        }
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad.getSemestre() != null) {
                semestreReferencia = Math.max(semestreReferencia, unidad.getSemestre().intValue());
            }
        }
        return semestreReferencia;
    }

    private Integer sumarCreditos(List<UnidadDecisionInscripcionDTO> seleccion) {
        int suma = 0;
        for (UnidadDecisionInscripcionDTO unidad : seleccion) {
            if (unidad.getCreditos() != null) {
                suma += unidad.getCreditos();
            }
        }
        return suma;
    }

    private CoberturaCurricularInfo construirCoberturaCurricular(Map<Long, FichaDescProgramaDTO> programasPlan,
            InscripcionContextoDTO contextoBase, List<InscripcionPreviaMateriasDTO> materiasEnCurso) {
        CoberturaCurricularInfo info = new CoberturaCurricularInfo();
        Set<Long> idsAprobados = obtenerIdsProgramasAprobados(contextoBase);
        Set<String> clavesAprobadas = obtenerClavesProgramasAprobados(contextoBase);
        Set<String> optativasCubiertas = new HashSet<String>();

        Set<String> optativasPendientes = new HashSet<String>();
        Set<String> electivasPendientes = new HashSet<String>();
        Set<String> obligatoriasPendientes = new HashSet<String>();
        Set<String> electivasAcreditadas = new HashSet<String>();

        for (FichaDescProgramaDTO programa : programasPlan.values()) {
            if (programa == null) {
                continue;
            }
            boolean acreditada = estaProgramaAcreditado(programa, idsAprobados, clavesAprobadas);
            if (InscripcionUtils.esMateriaOptativa(programa.getTipo())) {
                if (acreditada) {
                    optativasCubiertas.add(llavePrograma(programa));
                } else {
                    optativasPendientes.add(llavePrograma(programa));
                }
            } else if (InscripcionUtils.esMateriaObligatoria(programa.getTipo())) {
                if (!acreditada) {
                    obligatoriasPendientes.add(llavePrograma(programa));
                }
            } else if (InscripcionUtils.esMateriaElectiva(programa.getTipo()) && !acreditada) {
                electivasPendientes.add(llavePrograma(programa));
            } else if (InscripcionUtils.esMateriaElectiva(programa.getTipo()) && acreditada) {
                electivasAcreditadas.add(llavePrograma(programa));
            }
        }

        if (materiasEnCurso != null) {
            for (InscripcionPreviaMateriasDTO materiaEnCurso : materiasEnCurso) {
                if (materiaEnCurso == null || !InscripcionUtils.esMateriaOptativa(materiaEnCurso.getTipoPrograma())) {
                    continue;
                }
                FichaDescProgramaDTO programa = resolverProgramaPlanPorMateriaEnCurso(programasPlan, materiaEnCurso);
                if (programa != null) {
                    optativasCubiertas.add(llavePrograma(programa));
                } else if (materiaEnCurso.getAsignatura() != null) {
                    optativasCubiertas.add(normalizarTexto(materiaEnCurso.getAsignatura()));
                }
            }
        }

        int optativasCubiertasCantidad = optativasCubiertas.size();
        int minimoOptativasRequeridas = inscripcionService
                .obtenerConfiguracionRestriccionesAcademicasGenerales()
                .getOptativasRequeridasPlan();
        int optativasObligatoriasPendientes = Math.max(0,
                minimoOptativasRequeridas - optativasCubiertasCantidad);
        int optativasOpcionalesDisponibles = Math.max(0,
                optativasPendientes.size() - optativasObligatoriasPendientes);

        info.setOptativasCubiertas(optativasCubiertasCantidad);
        info.setOptativasObligatoriasPendientes(optativasObligatoriasPendientes);
        info.setOptativasOpcionalesDisponibles(optativasOpcionalesDisponibles);
        info.setObligatoriasPendientes(obligatoriasPendientes.size());
        info.setElectivasPendientes(electivasPendientes.size());
        info.setElectivasAcreditadas(electivasAcreditadas.size());
        return info;
    }

    private FichaDescProgramaDTO resolverProgramaPlanPorMateriaEnCurso(Map<Long, FichaDescProgramaDTO> programasPlan,
            InscripcionPreviaMateriasDTO materiaEnCurso) {
        if (materiaEnCurso.getIdPrograma() != null) {
            FichaDescProgramaDTO programa = programasPlan.get(materiaEnCurso.getIdPrograma());
            if (programa != null) {
                return programa;
            }
        }
        String nombre = normalizarTexto(materiaEnCurso.getAsignatura());
        String clave = normalizarTexto(materiaEnCurso.getClavePrograma());
        for (FichaDescProgramaDTO programa : programasPlan.values()) {
            if (programa == null) {
                continue;
            }
            if (programa.getCvePrograma() != null && !clave.isEmpty()
                    && normalizarTexto(programa.getCvePrograma()).equals(clave)) {
                return programa;
            }
            if (programa.getNombreTentativo() != null && !nombre.isEmpty()
                    && normalizarTexto(programa.getNombreTentativo()).equals(nombre)) {
                return programa;
            }
            if (programa.getIdentificadorFinal() != null && !nombre.isEmpty()
                    && normalizarTexto(programa.getIdentificadorFinal()).equals(nombre)) {
                return programa;
            }
        }
        return null;
    }

    private String llavePrograma(FichaDescProgramaDTO programa) {
        if (programa.getCvePrograma() != null) {
            return "CVE:" + normalizarTexto(programa.getCvePrograma());
        }
        if (programa.getIdPrograma() != null) {
            return "ID:" + programa.getIdPrograma();
        }
        return "NOM:" + normalizarTexto(programa.getNombreTentativo());
    }

    private void aplicarReglasOptativasElectivas(List<UnidadDecisionInscripcionDTO> unidades,
            CoberturaCurricularInfo cobertura, InscripcionContextoDTO contextoBase) {
        if (unidades == null || unidades.isEmpty()) {
            return;
        }

        int obligatoriasPendientes = cobertura.getOptativasObligatoriasPendientes();
        List<UnidadDecisionInscripcionDTO> optativasElegibles = unidades.stream()
                .filter(u -> u.getTipoUd() != null && InscripcionUtils.esMateriaOptativa(u.getTipoUd()))
                .filter(u -> !Boolean.TRUE.equals(u.getBloqueada()))
                .filter(u -> !Boolean.TRUE.equals(u.getCondicionada()))
                .filter(u -> !Boolean.TRUE.equals(u.getPrioritaria()))
                .filter(u -> !"ACREDITADA".equalsIgnoreCase(u.getEstatusHistorico()))
                .sorted(this::compararUnidades)
                .collect(java.util.stream.Collectors.toList());

        Set<Long> optativasOpcionalesIds = new HashSet<Long>();
        if (obligatoriasPendientes <= 0) {
            for (UnidadDecisionInscripcionDTO unidad : optativasElegibles) {
                if (unidad.getUdId() != null) {
                    optativasOpcionalesIds.add(unidad.getUdId());
                }
            }
        }
        // RN 7.1 / 7.1.1: mientras falten optativas requeridas, toda optativa
        // elegible cuenta para el requisito; ninguna es "opcional". El corte por
        // fila marcaba opcional la gemela B2 de una UD recomendada en B1.

        for (UnidadDecisionInscripcionDTO unidad : unidades) {
            boolean actualizada = false;

            if (unidad.getTipoUd() != null
                    && InscripcionUtils.esMateriaOptativa(unidad.getTipoUd())
                    && unidad.getUdId() != null
                    && optativasOpcionalesIds.contains(unidad.getUdId())
                    && !Boolean.TRUE.equals(unidad.getPrioritaria())) {
                unidad.setEstatusPeriodo("OPCIONAL");
                unidad.setRecomendada(Boolean.FALSE);
                unidad.setPrioridad("BAJA");
                agregarMotivoSiNoExiste(unidad, new MotivoDecisionDTO(
                        "OPTATIVA_OPCIONAL",
                        "BAJA",
                        "No inscrita, su registro es opcional",
                        "La UD sigue disponible en el Programa educativo, pero ya se cubrió el mínimo requerido de UD optativas, por lo que su registro es opcional y no afecta tu trayectoria académica.",
                        "Puedes seleccionarla si deseas ampliar tu trayectoria académica, pero ya no es necesaria para cubrir el mínimo.",
                        Boolean.FALSE));
                actualizada = true;
            }

            if (unidad.getTipoUd() != null
                    && InscripcionUtils.esMateriaElectiva(unidad.getTipoUd())
                    && !Boolean.TRUE.equals(unidad.getBloqueada())
                    && (cobertura.getObligatoriasPendientes() > 0
                            || existenSeriadasPendientes(contextoBase)
                            || porcentajeInsuficiente(contextoBase))) {
                unidad.setEstatusPeriodo("BLOQUEADA");
                unidad.setRecomendada(Boolean.FALSE);
                unidad.setPrioridad("NINGUNA");
                bloquearUnidadPorNormativa(unidad,
                        "ELECTIVA_BLOQUEADA_POR_PENDIENTES",
                        "Electiva bloqueada por pendientes previos",
                        "Las electivas del tramo final no deben habilitarse mientras existan obligatorias, seriadas pendientes o no se cumpla el 50% de créditos.",
                        "Regulariza primero obligatorias, seriadas y porcentaje mínimo de créditos antes de incorporar electivas.");
                actualizada = true;
            }

            if (unidad.getTipoUd() != null
                    && InscripcionUtils.esMateriaElectiva(unidad.getTipoUd())
                    && "REPROBADA".equalsIgnoreCase(unidad.getEstatusHistorico())
                    && !Boolean.TRUE.equals(unidad.getBloqueada())) {
                unidad.setEstatusPeriodo("ALTERNATIVA");
                unidad.setRecomendada(Boolean.FALSE);
                if (!Boolean.TRUE.equals(unidad.getPrioritaria())) {
                    unidad.setPrioridad("BAJA");
                }
                agregarMotivoSiNoExiste(unidad, new MotivoDecisionDTO(
                        "ELECTIVA_REPROBADA_NO_OBLIGATORIA",
                        "MEDIA",
                        "Recursamiento de electiva no obligatorio",
                        "La electiva aparece reprobada en tu historial, pero no estás obligado a recursar esa misma unidad para poder inscribir otra electiva.",
                        "Si decides no recursarla, prioriza una electiva distinta que sí sea válida para cubrir el requisito del Programa educativo.",
                        Boolean.FALSE));
                actualizada = true;
            }

            if (unidad.getTipoUd() != null
                    && InscripcionUtils.esMateriaElectiva(unidad.getTipoUd())
                    && cobertura.getElectivasPendientes() > 0
                    && !Boolean.TRUE.equals(unidad.getBloqueada())
                    && !Boolean.TRUE.equals(unidad.getCondicionada())
                    && !"ACREDITADA".equalsIgnoreCase(unidad.getEstatusHistorico())
                    && !"REPROBADA".equalsIgnoreCase(unidad.getEstatusHistorico())) {
                unidad.setEstatusPeriodo("REQUERIDA");
                unidad.setRecomendada(Boolean.TRUE);
                if (!Boolean.TRUE.equals(unidad.getPrioritaria())) {
                    unidad.setPrioridad("MEDIA");
                }
                agregarMotivoSiNoExiste(unidad, new MotivoDecisionDTO(
                        "ELECTIVA_REQUERIDA_PLAN",
                        "MEDIA",
                        "Electiva requerida",
                        "Aunque la unidad es electiva, forma parte de los pendientes obligatorios que deben cubrirse antes del cierre del Programa educativo.",
                        "Considérala dentro de la planeación de séptimo u octavo semestre.",
                        Boolean.FALSE));
                actualizada = true;
            }

            if (actualizada) {
                unidad.setMensajeCorto(construirMensajeCorto(unidad));
                unidad.setMensajeDetallado(construirMensajeDetallado(unidad));
                unidad.setAccionSugerida(construirAccionSugerida(unidad));
                unidad.setRiesgoSiNoSeInscribe(construirRiesgo(unidad));
            }
        }
    }

    private void agregarMotivoSiNoExiste(UnidadDecisionInscripcionDTO unidad, MotivoDecisionDTO motivo) {
        if (unidad.getMotivos() == null) {
            unidad.setMotivos(new ArrayList<MotivoDecisionDTO>());
        }
        for (MotivoDecisionDTO actual : unidad.getMotivos()) {
            if (actual != null && actual.getCodigo() != null && actual.getCodigo().equalsIgnoreCase(motivo.getCodigo())) {
                return;
            }
        }
        unidad.getMotivos().add(motivo);
    }

    private static class CoberturaCurricularInfo {
        private int optativasCubiertas;
        private int optativasObligatoriasPendientes;
        private int optativasOpcionalesDisponibles;
        private int obligatoriasPendientes;
        private int electivasPendientes;
        private int electivasAcreditadas;

        public int getOptativasCubiertas() {
            return optativasCubiertas;
        }

        public void setOptativasCubiertas(int optativasCubiertas) {
            this.optativasCubiertas = optativasCubiertas;
        }

        public int getOptativasObligatoriasPendientes() {
            return optativasObligatoriasPendientes;
        }

        public void setOptativasObligatoriasPendientes(int optativasObligatoriasPendientes) {
            this.optativasObligatoriasPendientes = optativasObligatoriasPendientes;
        }

        public int getOptativasOpcionalesDisponibles() {
            return optativasOpcionalesDisponibles;
        }

        public void setOptativasOpcionalesDisponibles(int optativasOpcionalesDisponibles) {
            this.optativasOpcionalesDisponibles = optativasOpcionalesDisponibles;
        }

        public int getElectivasPendientes() {
            return electivasPendientes;
        }

        public void setElectivasPendientes(int electivasPendientes) {
            this.electivasPendientes = electivasPendientes;
        }

        public int getObligatoriasPendientes() {
            return obligatoriasPendientes;
        }

        public void setObligatoriasPendientes(int obligatoriasPendientes) {
            this.obligatoriasPendientes = obligatoriasPendientes;
        }

        public int getElectivasAcreditadas() {
            return electivasAcreditadas;
        }

        public void setElectivasAcreditadas(int electivasAcreditadas) {
            this.electivasAcreditadas = electivasAcreditadas;
        }
    }

    private static class UbicacionCurricular {
        private final Integer semestre;
        private final Integer bloque;

        private UbicacionCurricular(Integer semestre, Integer bloque) {
            this.semestre = semestre;
            this.bloque = bloque;
        }

        public Integer getSemestre() {
            return semestre;
        }

        public Integer getBloque() {
            return bloque;
        }
    }
}
