package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Calendar;
import java.text.Normalizer;
import java.util.HashSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Locale;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionIntentosUnidadV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoDecisionUnidadCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.AvisoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.TrazaReglaAplicadaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestion.aprendizaje.EventoConstanciaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionBajasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasCursadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.RelacionSeriacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.inscripcion.InscripcionPreviaMateriasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MallaAlumnoProgramaDTO;
import mx.gob.sedesol.basegestor.commons.dto.planesyprogramas.FichaDescProgramaDTO;
import mx.gob.sedesol.basegestor.commons.dto.planesyprogramas.MallaCurricularDTO;
import mx.gob.sedesol.basegestor.commons.utils.InscripcionException;
import mx.gob.sedesol.basegestor.commons.utils.ObjectUtils;
import mx.gob.sedesol.basegestor.commons.utils.ObjetoCurricularEnum;
import mx.gob.sedesol.gestorweb.commons.utils.NavegacionCurricularUtil;
import mx.gob.sedesol.basegestor.service.gestionescolar.AsistenteInscripcionService;
import mx.gob.sedesol.basegestor.service.gestionescolar.GrupoParticipanteService;
import mx.gob.sedesol.basegestor.service.gestionescolar.InscripcionService;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.MallaCurricularV2Facade;
import mx.gob.sedesol.basegestor.service.inscripcion.InscripcionPreviaMateriasService;
import mx.gob.sedesol.basegestor.service.impl.planesyprogramas.FECServiceFacade;
import mx.gob.sedesol.gestorweb.beans.acceso.BaseBean;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.TrayectoriaAcademicaContextoBean;
import mx.gob.sedesol.gestorweb.commons.dto.MallaDiagramaNodoDTO;
import mx.gob.sedesol.gestorweb.commons.dto.MallaDiagramaTipoDTO;

@ManagedBean
@ViewScoped
public class MallaCurricularAlumnoBean extends BaseBean {

	private static final long serialVersionUID = 1L;
	private static final Logger logger = Logger.getLogger(MallaCurricularAlumnoBean.class);
	private static final MallaCurricularV2ResultadoAdapter ADAPTADOR_RESULTADO_V2 = new MallaCurricularV2ResultadoAdapter();

	private static final int COL_WIDTH = 260;
	private static final int SEMESTRE_Y = 20;
	private static final int SEMESTRE_HEIGHT = 34;
	private static final int SEMESTRE_BLOQUE_GAP = 8;
	private static final int BLOQUE_BASE_HEIGHT = 34;
	private static final int PROGRAMA_BASE_HEIGHT = 60;
	private static final int PROGRAMA_GAP = 10;
	private static final int BLOQUE_GAP = 20;
	private static final int SEMESTRE_X_OFFSET = 20;
	private static final int BLOQUE_X_OFFSET = 0;
	private static final int PROGRAMA_X_OFFSET = 0;
	private static final int MAX_CHARS_PER_LINE = 18;
	private static final int LINE_HEIGHT = 16;
	private static final int EXTRA_TEXT_HEIGHT = 6;
	private static final int CARGA_MINIMA_APROBADA_POR_SEMESTRE = 6;
	private static final int MINIMO_OPTATIVAS_REQUERIDAS_PROGRAMA = 8;
	private static final String ID_SEMESTRE_PREFIX = "sem-";
	private static final String ID_BLOQUE_PREFIX = "blo-";
	private static final String ID_PROGRAMA_PREFIX = "pro-";
	private static final int NODE_WIDTH = 210;
	private static final int SEMESTRE_WIDTH = 270;
	private static final int BLOQUE_WIDTH = 210;
	private static final int PROGRAMA_WIDTH = 190;
	private static final int DIAGRAMA_PADDING = 30;
	private static final String[] CONEXION_COLORS = new String[] {
			"#2d2d2d", "#1f6feb", "#d97706", "#059669", "#7c3aed",
			"#dc2626", "#0f766e", "#b45309"
	};
	private static final String[] TIPOS_COLORS = new String[] {
			"#B8DC9F", "#AACAEF", "#EFD339"
	};
	private static final String ESTATUS_APROBADA = "Aprobada";
	private static final String ESTATUS_NO_ACREDITADA = "No acreditada";
	private static final String ESTATUS_NO_INSCRITA = "No inscrita";
	private static final String ESTATUS_EN_CURSO = "En curso";
	private static final String ESTATUS_RECURSANDO = "Recursando";
	private static final String ESTATUS_CURSAMIENTO_ANTECEDENTE_BAJA = "Cursamiento con antecedente de baja";
	private static final String ESTATUS_REGULARIZADA = "Regularizada";
	private static final String ESTATUS_BAJA = "Baja";
	private static final String ESTATUS_BLOQUEADA = "Bloqueada";
	private static final Map<String, String> ESTATUS_COLORS = new LinkedHashMap<>();
	private static final double CALIFICACION_NO_PRESENTADA = 666.0;
	private static final DecimalFormat CALIF_FORMAT = new DecimalFormat("0.##");
	private static final DecimalFormat PROMEDIO_FORMAT = new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.US));

	static {
		ESTATUS_COLORS.put(ESTATUS_APROBADA, "#15A449");
		ESTATUS_COLORS.put(ESTATUS_NO_ACREDITADA, "#FF0000");
		ESTATUS_COLORS.put(ESTATUS_NO_INSCRITA, "#506172");
		ESTATUS_COLORS.put(ESTATUS_BAJA, "#ED9A55");
		ESTATUS_COLORS.put(ESTATUS_EN_CURSO, "#C19E00");
		ESTATUS_COLORS.put(ESTATUS_RECURSANDO, "#C81E2A");
		ESTATUS_COLORS.put(ESTATUS_CURSAMIENTO_ANTECEDENTE_BAJA, "#C19E00");
		ESTATUS_COLORS.put(ESTATUS_REGULARIZADA, "#229447");
		ESTATUS_COLORS.put(ESTATUS_BLOQUEADA, "#000000");
	}

	@ManagedProperty(value = "#{fecServiceFacade}")
	private FECServiceFacade fecServiceFacade;

	@ManagedProperty(value = "#{inscripcionService}")
	private InscripcionService inscripcionService;

	@ManagedProperty(value = "#{inscripcionPreviaMateriasService}")
	private InscripcionPreviaMateriasService inscripcionPreviaMateriasService;

	@ManagedProperty(value = "#{grupoParticipanteService}")
	private GrupoParticipanteService grupoParticipanteService;

	@ManagedProperty(value = "#{asistenteInscripcionServiceImpl}")
	private AsistenteInscripcionService asistenteInscripcionService;

	@ManagedProperty(value = "#{trayectoriaAcademicaContextoBean}")
	private TrayectoriaAcademicaContextoBean trayectoriaAcademicaContextoBean;

	@ManagedProperty(value = "#{mallaCurricularV2Facade}")
	private MallaCurricularV2Facade mallaCurricularV2Facade;

	private List<MallaDiagramaNodoDTO> nodos;
	private int diagramWidth;
	private int diagramHeight;
	private String planNombre;
	private Long planId;
	private List<MallaDiagramaTipoDTO> tiposPrograma;
	private List<MallaDiagramaTipoDTO> estatusPrograma;
	private Map<String, Integer> creditosAprobadosPorTipo;
	private Map<String, Integer> creditosPlanPorTipo;
	private int creditosAprobadosTotal;
	private int creditosPlanTotal;
	private Set<String> clavesProgramasResumenTotal;
	private Set<String> clavesProgramasResumenAcumulado;
	private Set<String> clavesOptativasRequeridasResumen;
	private double sumaCalificaciones;
	private int totalCalificaciones;
	private Set<String> asignaturasEnCurso;
	private Map<String, Set<String>> ubicacionesProgramasEnCurso;
	private Map<String, Set<String>> ubicacionesOptativasHistoricas;
	private Map<String, Set<String>> ubicacionesOptativasEnCurso;
	private Set<Integer> programasConBaja;
	private Set<String> clavesProgramasConBaja;
	private Set<Integer> programasConBajaParcial;
	private Set<String> clavesProgramasConBajaParcial;
	private Integer semestreEnCurso;
	private Integer bloqueEnCurso;
	private String estatusEstudiante;
	private List<SemestreTablaDTO> semestresTabla;
	private Long idPersonaObjetivo;
	private boolean vistaGestor;
	private String nombrePersonaObjetivo;
	private String matriculaPersonaObjetivo;
	private AsistenteInscripcionContextoDTO contextoAsistente;
	private ResultadoEvaluacionCurricularV2DTO resultadoEvaluacionV2;
	private Map<Long, UnidadDecisionInscripcionDTO> unidadesAsistentePorPrograma;
	private Map<Long, DecisionUnidadCurricularV2DTO> decisionesV2PorPrograma;
	/** Contexto completo de la malla para resolver el antecedente directo del nodo seleccionado. */
	private Map<Integer, MallaDiagramaNodoDTO> nodosProgramaDetalle;
	/** Fichas completas del plan: la ficha de cada programa solo trae el id de su antecedente. */
	private Map<Integer, FichaDescProgramaDTO> fichasProgramaDetalle;

	@PostConstruct
	public void init() {
		nodos = new ArrayList<>();
		tiposPrograma = new ArrayList<>();
		estatusPrograma = new ArrayList<>();
		creditosAprobadosPorTipo = new LinkedHashMap<>();
		creditosPlanPorTipo = new LinkedHashMap<>();
		creditosAprobadosTotal = 0;
		creditosPlanTotal = 0;
		clavesProgramasResumenTotal = new HashSet<>();
		clavesProgramasResumenAcumulado = new HashSet<>();
		clavesOptativasRequeridasResumen = new LinkedHashSet<>();
		sumaCalificaciones = 0d;
		totalCalificaciones = 0;
		asignaturasEnCurso = new HashSet<>();
		ubicacionesProgramasEnCurso = new HashMap<>();
		ubicacionesOptativasHistoricas = new HashMap<>();
		ubicacionesOptativasEnCurso = new HashMap<>();
		programasConBaja = new HashSet<>();
		clavesProgramasConBaja = new HashSet<>();
		programasConBajaParcial = new HashSet<>();
		clavesProgramasConBajaParcial = new HashSet<>();
		semestreEnCurso = null;
		bloqueEnCurso = null;
		estatusEstudiante = "Regular";
		semestresTabla = new ArrayList<>();
		unidadesAsistentePorPrograma = new HashMap<>();
		decisionesV2PorPrograma = new HashMap<>();
		nodosProgramaDetalle = new HashMap<>();
		fichasProgramaDetalle = new HashMap<>();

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
		cargarContextoAsistente(idPersona);
		// La Malla debe usar el mismo plan resuelto por el contexto curricular que
		// consumen el Asistente y el Historial; una segunda consulta podía divergir.
		InscripcionPersonaDTO inscripcion = resolverPlanDesdeContextoCurricular(contextoAsistente);
		if (inscripcion == null || inscripcion.getIdPlan() == null) {
			planNombre = "Plan en revisión";
			logger.warn("No se pudo resolver un único plan de estudios desde el contexto curricular.");
			return;
		}
		planId = inscripcion.getIdPlan();
		planNombre = inscripcion.getPlan();
		// D1: la malla no consume ficha histórica para orientación académica.

		MallaCurricularDTO raiz = fecServiceFacade.getMallaCurricularService()
				.obtenerMallaCurricularPorIdPlan(planId.intValue());
		if (ObjectUtils.isNull(raiz)) {
			logger.warn("No se encontro malla curricular para el plan seleccionado.");
			return;
		}

		cargarInscripcionesEnCurso(idPersona);
		cargarUbicacionesHistoricasOptativas(idPersona);
		// La marca visual de actividad procede exclusivamente de inscripciones
		// vigentes; el historial no debe simular un semestre en curso.
		construirModelo(raiz, idPersona);
	}

	static InscripcionPersonaDTO resolverPlanDesdeContextoCurricular(AsistenteInscripcionContextoDTO contexto) {
		if (contexto == null || contexto.getContextoBase() == null) {
			return null;
		}
		return contexto.getContextoBase().getInscripcionPersona();
	}

	private void cargarContextoAsistente(Long idPersona) {
		if (asistenteInscripcionService == null || idPersona == null) {
			return;
		}
		try {
			contextoAsistente = asistenteInscripcionService.obtenerContextoAsistido(idPersona);
			if (contextoAsistente == null || ObjectUtils.isNullOrEmpty(contextoAsistente.getUnidades())) {
				return;
			}
			for (UnidadDecisionInscripcionDTO unidad : contextoAsistente.getUnidades()) {
				if (unidad != null && unidad.getUdId() != null) {
					unidadesAsistentePorPrograma.put(unidad.getUdId(), unidad);
				}
			}
			cargarResultadoEvaluacionV2();
		} catch (InscripcionException e) {
			logger.warn("No fue posible cargar el contexto asistido para la malla curricular.", e);
		} catch (Exception e) {
			logger.warn("Error inesperado al cargar el contexto asistido para la malla curricular.", e);
		}
	}

	private void cargarResultadoEvaluacionV2() {
		resultadoEvaluacionV2 = null;
		decisionesV2PorPrograma.clear();
		if (mallaCurricularV2Facade == null || contextoAsistente == null) {
			return;
		}
		try {
			logger.info("[MALLA_V2] Inicio de evaluacion curricular");
			logger.info("[MALLA_V2] Evaluando reglas curriculares");
			resultadoEvaluacionV2 = mallaCurricularV2Facade.evaluarSombra(contextoAsistente);
			if (resultadoEvaluacionV2 == null) {
				logger.warn("[MALLA_V2] No fue posible obtener el resultado de la evaluacion curricular");
				return;
			}
			for (DecisionUnidadCurricularV2DTO decision : resultadoEvaluacionV2.getDecisiones()) {
				if (decision != null && decision.getIdPrograma() != null) {
					decisionesV2PorPrograma.put(decision.getIdPrograma(), decision);
				}
			}
			logger.info("[MALLA_V2] Resultado de evaluacion curricular obtenido correctamente");
		} catch (Exception e) {
			logger.warn("[MALLA_V2] Error al evaluar las reglas curriculares", e);
		}
	}

	private void cargarInscripcionesEnCurso(Long idPersona) {
		if (planId == null) {
			return;
		}
		List<InscripcionPreviaMateriasDTO> inscritas = inscripcionPreviaMateriasService
				.obtenerInscripcionPrevia(idPersona);
		if (ObjectUtils.isNullOrEmpty(inscritas)) {
			return;
		}
		bloqueEnCurso = resolverBloqueActual();
		int maxSemestre = 0;
		for (InscripcionPreviaMateriasDTO materia : inscritas) {
			int semestre = parseNumero(materia.getSemestre(), 0);
			int bloque = parseNumero(materia.getBloque(), 0);
			if (semestre > maxSemestre) {
				maxSemestre = semestre;
			}
			if (StringUtils.isNotBlank(materia.getAsignatura())) {
				String nombreNormalizado = normalizaTexto(limpiaAsignatura(materia.getAsignatura()));
				asignaturasEnCurso.add(nombreNormalizado);
				registrarUbicacionProgramaEnCurso(nombreNormalizado, semestre, bloque);
				if (StringUtils.isNotBlank(materia.getClavePrograma())) {
					registrarUbicacionProgramaEnCurso(normalizaTexto(materia.getClavePrograma()), semestre, bloque);
				}
				if (esProgramaOpcional(materia.getTipoPrograma())) {
					registrarUbicacionOptativa(ubicacionesOptativasEnCurso, nombreNormalizado, semestre, bloque);
					if (StringUtils.isNotBlank(materia.getClavePrograma())) {
						registrarUbicacionOptativa(ubicacionesOptativasEnCurso,
								normalizaTexto(materia.getClavePrograma()), semestre, bloque);
					}
				}
			}
		}
		if (maxSemestre > 0) {
			semestreEnCurso = maxSemestre;
		}
	}

	private void cargarUbicacionesHistoricasOptativas(Long idPersona) {
		if (grupoParticipanteService == null) {
			return;
		}
		List<EventoConstanciaDTO> historial = grupoParticipanteService.getParticipanteByActaCerradaYconstancia2(idPersona);
		if (ObjectUtils.isNullOrEmpty(historial)) {
			return;
		}
		for (EventoConstanciaDTO materia : historial) {
			if (materia == null || StringUtils.isBlank(materia.getClave()) || StringUtils.isBlank(materia.getnActa())) {
				continue;
			}
			int semestre = extraerSemestreDeActa(materia.getnActa());
			int bloque = extraerBloqueDeActa(materia.getnActa());
			registrarUbicacionOptativa(ubicacionesOptativasHistoricas, normalizaTexto(materia.getClave()), semestre, bloque);
		}
	}

	private void actualizarMarcaVisualSemestreConActividadHistorica(Long idPersona) {
		List<InscripcionMateriasCursadasDTO> materiasCursadas = inscripcionService.obtenerMateriasCursadas(idPersona);
		if (ObjectUtils.isNullOrEmpty(materiasCursadas)) {
			return;
		}
		int maxSemestreHistorico = 0;
		for (InscripcionMateriasCursadasDTO materia : materiasCursadas) {
			if (materia == null) {
				continue;
			}
			int semestreHistorico = parseNumero(materia.getEstructura(), 0);
			if (semestreHistorico > maxSemestreHistorico) {
				maxSemestreHistorico = semestreHistorico;
			}
		}
		if (maxSemestreHistorico <= 0) {
			return;
		}
		if (semestreEnCurso == null || maxSemestreHistorico > semestreEnCurso.intValue()) {
			semestreEnCurso = maxSemestreHistorico;
		}
	}

	private void construirModelo(MallaCurricularDTO raiz, Long idPersona) {
		Map<Integer, MallaDiagramaNodoDTO> programasPorId = new HashMap<>();
		Map<Integer, FichaDescProgramaDTO> fichasProgramaPorId = new HashMap<>();
		Map<Integer, String> programaNombrePorId = new HashMap<>();
		Map<Integer, Integer> programaAntecedentePorId = new HashMap<>();
		Map<Integer, List<String>> dependenciasEntrantes = new HashMap<>();
		Map<Integer, List<String>> dependenciasSalientes = new HashMap<>();
		List<FichaDescProgramaDTO> programasPlan = new ArrayList<>();
		Map<Integer, List<FichaDescProgramaDTO>> programasPorEje = new HashMap<>();
		Map<String, MallaDiagramaTipoDTO> tiposMap = new LinkedHashMap<>();
		Map<Integer, MallaAlumnoProgramaDTO> estatusPorPrograma = new HashMap<>();
		Map<Integer, ProgramaTablaDTO> filasTablaPorPrograma = new HashMap<>();
		Map<Integer, SemestreTablaDTO> semestreTablaMap = new LinkedHashMap<>();
		int secuenciaLocal = 0;
		int maxX = 0;
		int maxY = 0;

		List<FichaDescProgramaDTO> programasPlanCompleto = fecServiceFacade.getFichaDescProgramaService()
				.buscarProgramasPorPlan(planId.intValue());
		if (!ObjectUtils.isNullOrEmpty(programasPlanCompleto)) {
			programasPorEje = programasPlanCompleto.stream()
					.filter(p -> p.getEjeCapacitacion() != null)
					.collect(Collectors.groupingBy(FichaDescProgramaDTO::getEjeCapacitacion));
		}

		List<MallaAlumnoProgramaDTO> estatusLista = inscripcionService.obtenerProgramasMallaAlumno(idPersona, planId);
		cargarProgramasConBaja(idPersona);
		if (!ObjectUtils.isNullOrEmpty(estatusLista)) {
			for (MallaAlumnoProgramaDTO dto : estatusLista) {
				if (dto.getIdPrograma() != null) {
					estatusPorPrograma.put(dto.getIdPrograma().intValue(), dto);
				}
			}
			actualizarEstatusEstudiante(estatusLista);
		}

		inicializaLeyendaEstatus();

		List<MallaCurricularDTO> semestres = filtraHijosPorTipo(raiz, ObjetoCurricularEnum.ESTRUCTURA);
		int col = 0;
		for (MallaCurricularDTO semestre : semestres) {
			int numeroSemestre = resolveNumeroSemestre(semestre.getNombre(), col + 1);
			SemestreTablaDTO semestreTabla = new SemestreTablaDTO(numeroSemestre, "Semestre " + numeroSemestre);
			semestreTablaMap.put(numeroSemestre, semestreTabla);
			semestresTabla.add(semestreTabla);
			int x = (col * COL_WIDTH) + SEMESTRE_X_OFFSET;
			int y = SEMESTRE_Y;

			String semestreId = nextElementId(ID_SEMESTRE_PREFIX, semestre.getId(), secuenciaLocal++);
			MallaDiagramaNodoDTO semestreNodo = new MallaDiagramaNodoDTO(
					semestreId, semestre.getNombre(), "SEMESTRE",
					x + ((NODE_WIDTH - SEMESTRE_WIDTH) / 2), y, SEMESTRE_WIDTH, SEMESTRE_HEIGHT);
			semestreNodo.setSemestre(numeroSemestre);
			semestreNodo.setTextoCompacto("S" + numeroSemestre);
			if (semestreEnCurso != null && semestreEnCurso.equals(numeroSemestre)) {
				semestreNodo.setEnCurso(true);
			}
			nodos.add(semestreNodo);
			maxX = Math.max(maxX, x + NODE_WIDTH);
			maxY = Math.max(maxY, y + SEMESTRE_HEIGHT);
			y += SEMESTRE_HEIGHT + SEMESTRE_BLOQUE_GAP;

			List<MallaCurricularDTO> bloques = filtraHijosPorTipo(semestre, ObjetoCurricularEnum.SUB_ESTRUCTURA);
			for (MallaCurricularDTO bloque : bloques) {
				int numeroBloque = resolveNumeroBloque(bloque.getNombre(), 0);
				int bloqueX = x + BLOQUE_X_OFFSET + ((NODE_WIDTH - BLOQUE_WIDTH) / 2);
				int bloqueHeight = estimaAlto(bloque.getNombre(), BLOQUE_BASE_HEIGHT);
				String bloqueId = nextElementId(ID_BLOQUE_PREFIX, bloque.getId(), secuenciaLocal++);
				MallaDiagramaNodoDTO bloqueNodo = new MallaDiagramaNodoDTO(
						bloqueId, bloque.getNombre(), "BLOQUE", bloqueX, y, BLOQUE_WIDTH, bloqueHeight);
				bloqueNodo.setBloqueId(bloqueId);
				bloqueNodo.setSemestre(numeroSemestre);
				bloqueNodo.setTextoCompacto(numeroBloque > 0 ? "B" + numeroBloque : "B");
				if (semestreEnCurso != null && bloqueEnCurso != null
						&& semestreEnCurso.equals(numeroSemestre)
						&& bloqueEnCurso.equals(numeroBloque)) {
					bloqueNodo.setEnCurso(true);
				}
				nodos.add(bloqueNodo);
				maxX = Math.max(maxX, bloqueX + NODE_WIDTH);
				maxY = Math.max(maxY, y + bloqueHeight);
				y += bloqueHeight;

				List<MallaCurricularDTO> materiasMalla = filtraHijosPorTipo(bloque, ObjetoCurricularEnum.PROGRAMA);
				int idxMateriaMalla = 0;
				List<FichaDescProgramaDTO> programas = programasPorEje.getOrDefault(bloque.getId(), new ArrayList<>());
				for (FichaDescProgramaDTO programa : programas) {
					String nombrePrograma = resolveNombrePrograma(programa);
					if ("Programa sin nombre".equals(nombrePrograma) && idxMateriaMalla < materiasMalla.size()) {
						MallaCurricularDTO materiaMalla = materiasMalla.get(idxMateriaMalla);
						if (materiaMalla != null && StringUtils.isNotBlank(materiaMalla.getNombre())) {
							nombrePrograma = materiaMalla.getNombre();
						}
						idxMateriaMalla++;
					}
					if (!debeMostrarsePrograma(programa, nombrePrograma, numeroSemestre, numeroBloque)) {
						continue;
					}
					int programaX = x + PROGRAMA_X_OFFSET + ((NODE_WIDTH - PROGRAMA_WIDTH) / 2);
					int programaHeight = estimaAlto(nombrePrograma, PROGRAMA_BASE_HEIGHT);
					String programaId = nextElementId(ID_PROGRAMA_PREFIX, programa.getIdPrograma(), secuenciaLocal++);
					MallaDiagramaNodoDTO programaNodo = new MallaDiagramaNodoDTO(
							programaId, nombrePrograma, "PROGRAMA", programaX, y, PROGRAMA_WIDTH, programaHeight);
					programaNodo.setSemestre(numeroSemestre);
					programaNodo.setBloqueId(bloqueId);
					aplicaTipoPrograma(programaNodo, programa.getTipo(), tiposMap);
					Integer idPrograma = programa.getIdPrograma();
					aplicaEstatusPrograma(programaNodo,
							idPrograma != null ? estatusPorPrograma.get(idPrograma) : null,
							idPrograma);
					programaNodo.setCreditos(programa.getCreditos());
					programaNodo.setTextoCompacto(resolveTextoCompacto(programa, nombrePrograma));
					programaNodo.setProgramaId(idPrograma);
					programaNodo.setClavePrograma(StringUtils.defaultIfBlank(programa.getCvePrograma(), "N/A"));
					boolean programaEnCurso = estaProgramaEnCurso(programa, nombrePrograma, numeroSemestre, numeroBloque);
					if (programaEnCurso) {
						programaNodo.setEnCurso(true);
					}
					UnidadDecisionInscripcionDTO unidadContextual = idPrograma != null
							? unidadesAsistentePorPrograma.get(idPrograma.longValue()) : null;
					enriquecerDetalleContextual(programaNodo, idPrograma, programa);
					acumularCreditos(programa.getTipo(), programa.getCreditos(),
							estatusPorPrograma.get(idPrograma), unidadContextual, programa, programaEnCurso);
					nodos.add(programaNodo);

					if (programa.getIdPrograma() != null) {
						programasPorId.put(programa.getIdPrograma(), programaNodo);
						fichasProgramaPorId.put(programa.getIdPrograma(), programa);
						programaNombrePorId.put(programa.getIdPrograma(), nombrePrograma);
						if (programa.getProgramaAntecedente() != null
								&& programa.getProgramaAntecedente().getIdPrograma() != null) {
							programaAntecedentePorId.put(programa.getIdPrograma(),
									programa.getProgramaAntecedente().getIdPrograma());
						}
					}
					programasPlan.add(programa);
					if (programa.getIdPrograma() != null) {
						ProgramaTablaDTO fila = new ProgramaTablaDTO();
						fila.setBloque(numeroBloque);
						fila.setAsignatura(nombrePrograma);
						fila.setClave(StringUtils.defaultIfBlank(programa.getCvePrograma(), "N/A"));
						fila.setCreditos(programa.getCreditos());
						fila.setTipoBorderColor(programaNodo.getTipoBorderColor());
						semestreTabla.getFilas().add(fila);
						filasTablaPorPrograma.put(programa.getIdPrograma(), fila);
					}
					maxX = Math.max(maxX, programaX + NODE_WIDTH);
					maxY = Math.max(maxY, y + programaHeight);
					y += programaHeight + PROGRAMA_GAP;
				}

				y += BLOQUE_GAP;
			}
			col++;
		}

		conectarProgramas(programasPlan, programasPorId);
		resolverDependencias(programaAntecedentePorId, programaNombrePorId, dependenciasEntrantes, dependenciasSalientes);
		aplicarTooltipsDependencias(programasPorId, dependenciasEntrantes, dependenciasSalientes);
		aplicarEstatusEnCurso(programasPorId, estatusPorPrograma);
		aplicarBloqueos(programasPorId, programaAntecedentePorId, estatusPorPrograma);
		aplicarIndicadoresVisuales(programasPorId, estatusPorPrograma);
		nodosProgramaDetalle = new HashMap<>(programasPorId);
		fichasProgramaDetalle = new HashMap<>(fichasProgramaPorId);
		reconstruirDetallesContextuales(programasPorId, fichasProgramaPorId);
		aplicarResultadoV2(programasPorId);
		actualizarFilasTabla(filasTablaPorPrograma, programasPorId);
		tiposPrograma = new ArrayList<>(tiposMap.values());
		diagramWidth = maxX + DIAGRAMA_PADDING;
		diagramHeight = maxY + DIAGRAMA_PADDING;
	}

	private void aplicarResultadoV2(Map<Integer, MallaDiagramaNodoDTO> programasPorId) {
		if (resultadoEvaluacionV2 == null || decisionesV2PorPrograma.isEmpty()) {
			return;
		}
		MallaCurricularV2ResultadoAdapter.AplicacionResultadoMallaV2 aplicacion = ADAPTADOR_RESULTADO_V2
				.aplicar(programasPorId, decisionesV2PorPrograma, resultadoEvaluacionV2.getSituacionAcademicaCalculada());
		aplicarSituacionAcademicaV2(aplicacion.getSituacionAcademica());
		logger.info("[MALLA_V2] Resultado V2 aplicado a Malla Curricular");
		logger.info("[MALLA_V2] Resumen aplicado - acreditadas=" + aplicacion.getAcreditadas() + " - reprobadas="
				+ aplicacion.getReprobadas() + " - restringidas=" + aplicacion.getRestringidas() + " - habilitadas="
				+ aplicacion.getHabilitadas() + " - requiereRevision=" + aplicacion.getRequiereRevision());
	}

	private void aplicarSituacionAcademicaV2(String situacionAcademicaV2) {
		String situacionV2 = StringUtils.upperCase(StringUtils.trimToEmpty(situacionAcademicaV2));
		if ("REGULAR".equals(situacionV2)) {
			estatusEstudiante = "Regular";
		} else if ("IRREGULAR".equals(situacionV2)) {
			estatusEstudiante = "Irregular";
		}
	}

	/** Contrato pasivo para validación runtime; la Malla no interpreta de nuevo el resultado V2. */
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
		Set<String> supuestos = new LinkedHashSet<String>();
		for (TrazaReglaAplicadaV2DTO traza : resultadoEvaluacionV2.getTrazas()) {
			if (traza == null || traza.getResultado() == null) continue;
			if (traza.getResultado().contains("SUPUESTO_PROVISIONAL_G1")) supuestos.add("G1");
			if (traza.getResultado().contains("SUPUESTO_PROVISIONAL_G2")) supuestos.add("G2");
		}
		return StringUtils.join(supuestos, "|");
	}
	public String v2DecisionNodo(MallaDiagramaNodoDTO nodo) {
		DecisionUnidadCurricularV2DTO decision = decisionV2(nodo);
		if (decision == null || decision.getEstadosSombra().isEmpty()) return "";
		if (decision.getEstadosSombra().contains(EstadoDecisionUnidadCurricularV2.BLOQUEADA)) return "BLOQUEADA";
		if (decision.getEstadosSombra().contains(EstadoDecisionUnidadCurricularV2.PRIORITARIA)) return "PRIORITARIA";
		if (decision.getEstadosSombra().contains(EstadoDecisionUnidadCurricularV2.REQUIERE_REVISION)) return "REQUIERE_REVISION";
		return "HABILITADA";
	}
	public String v2MotivosNodo(MallaDiagramaNodoDTO nodo) { DecisionUnidadCurricularV2DTO d = decisionV2(nodo); return d == null ? "" : StringUtils.join(d.getMotivos(), "|"); }
	public String v2Estado81Nodo(MallaDiagramaNodoDTO nodo) { DecisionUnidadCurricularV2DTO d = decisionV2(nodo); return d == null ? "" : StringUtils.defaultString(d.getEstadoOperativoInterbloque()); }
	public String v2OportunidadesConsumidasNodo(MallaDiagramaNodoDTO nodo) { EvaluacionIntentosUnidadV2DTO e = intentosV2(nodo); return atributoV2(e == null ? null : e.getOportunidadesConsumidas()); }
	public String v2OportunidadesEnCursoNodo(MallaDiagramaNodoDTO nodo) { EvaluacionIntentosUnidadV2DTO e = intentosV2(nodo); return atributoV2(e == null ? null : e.getIntentoEnCurso()); }
	public String v2OportunidadesDisponiblesNodo(MallaDiagramaNodoDTO nodo) { EvaluacionIntentosUnidadV2DTO e = intentosV2(nodo); return atributoV2(e == null ? null : e.getOportunidadesDisponibles()); }
	public String v2RecursamientosNodo(MallaDiagramaNodoDTO nodo) { EvaluacionIntentosUnidadV2DTO e = intentosV2(nodo); return atributoV2(e == null ? null : e.getRecursamientos()); }
	private DecisionUnidadCurricularV2DTO decisionV2(MallaDiagramaNodoDTO nodo) { return nodo == null || nodo.getProgramaId() == null ? null : decisionesV2PorPrograma.get(Long.valueOf(nodo.getProgramaId().longValue())); }
	private EvaluacionIntentosUnidadV2DTO intentosV2(MallaDiagramaNodoDTO nodo) {
		DecisionUnidadCurricularV2DTO decision = decisionV2(nodo);
		if (decision == null || resultadoEvaluacionV2 == null) return null;
		for (EvaluacionIntentosUnidadV2DTO e : resultadoEvaluacionV2.getEvaluacionesIntentos()) if (decision.getIdPrograma().equals(e.getIdPrograma())) return e;
		return null;
	}
	private String atributoV2(Object valor) { return valor == null ? "" : String.valueOf(valor); }

	private void actualizarFilasTabla(Map<Integer, ProgramaTablaDTO> filasTablaPorPrograma,
			Map<Integer, MallaDiagramaNodoDTO> programasPorId) {
		for (Map.Entry<Integer, ProgramaTablaDTO> entry : filasTablaPorPrograma.entrySet()) {
			MallaDiagramaNodoDTO nodo = programasPorId.get(entry.getKey());
			if (nodo == null) {
				continue;
			}
			ProgramaTablaDTO fila = entry.getValue();
			fila.setEstatus(resolveEstatusTabla(nodo.getEstatusVisual()));
			fila.setEstatusCss(nodo.getEstatusCss());
			fila.setEstatusIconClass(nodo.getEstatusIconClass());
			fila.setEstatusColor(resolveColorByEstatusCss(nodo.getEstatusCss()));
			fila.setSeriada(nodo.isTieneDependencias());
			fila.setDependenciaTooltip(nodo.getDependenciaTooltip());
			if (StringUtils.isNotBlank(nodo.getCalificacion())) {
				fila.setCalificacion(nodo.getCalificacion());
			} else if (ESTATUS_BLOQUEADA.equals(nodo.getEstatus())) {
				fila.setCalificacion("--");
			} else {
				fila.setCalificacion("N/A");
			}
		}
	}

	private void reconstruirDetallesContextuales(Map<Integer, MallaDiagramaNodoDTO> programasPorId,
			Map<Integer, FichaDescProgramaDTO> fichasProgramaPorId) {
		for (Map.Entry<Integer, MallaDiagramaNodoDTO> entry : programasPorId.entrySet()) {
			MallaDiagramaNodoDTO nodo = entry.getValue();
			if (nodo == null) {
				continue;
			}
			enriquecerDetalleContextual(nodo, entry.getKey(), fichasProgramaPorId.get(entry.getKey()));
		}
	}

	private String resolveEstatusTabla(String estatus) {
		if (ESTATUS_RECURSANDO.equals(estatus) || ESTATUS_CURSAMIENTO_ANTECEDENTE_BAJA.equals(estatus)
				|| ESTATUS_REGULARIZADA.equals(estatus)) {
			return estatus;
		}
		if (ESTATUS_APROBADA.equals(estatus)) {
			return "Acreditada";
		}
		if (ESTATUS_NO_ACREDITADA.equals(estatus)) {
			return "No acreditada";
		}
		if (ESTATUS_NO_INSCRITA.equals(estatus)) {
			return "No inscrita";
		}
		if (ESTATUS_BLOQUEADA.equals(estatus)) {
			return "Por cursar";
		}
		if (ESTATUS_BAJA.equals(estatus)) {
			return "Baja";
		}
		if (ESTATUS_EN_CURSO.equals(estatus)) {
			return "En curso";
		}
		return StringUtils.defaultString(estatus, "N/A");
	}

	private void enriquecerDetalleContextual(MallaDiagramaNodoDTO programaNodo, Integer idPrograma,
			FichaDescProgramaDTO programa) {
		if (programaNodo == null) {
			return;
		}
		UnidadDecisionInscripcionDTO unidad = null;
		if (idPrograma != null) {
			unidad = unidadesAsistentePorPrograma.get(idPrograma.longValue());
		}
		programaNodo.setDetalleTipoUd(formatearTipoDetalle(programaNodo, programa, unidad));
		String estatusHistorico = normalizarEstadoDetalleContextual(resolveEstatusDetalle(programaNodo, unidad), programaNodo);
		programaNodo.setDetalleEstatusHistorico(estatusHistorico);
		String estatusPeriodo;
		if (unidad != null && StringUtils.isNotBlank(unidad.getEstatusPeriodo())) {
			estatusPeriodo = unidad.getEstatusPeriodo();
		} else {
			estatusPeriodo = resolveEstatusPeriodoContextual(programaNodo);
		}
		String estatusVisual = programaNodo.getEstatusVisual();
		programaNodo.setDetalleEstatusPeriodo(etiquetaVisibleEstado(ESTATUS_RECURSANDO.equals(estatusVisual)
				|| ESTATUS_CURSAMIENTO_ANTECEDENTE_BAJA.equals(estatusVisual)
				|| ESTATUS_REGULARIZADA.equals(estatusVisual) ? estatusVisual
				: ADAPTADOR_RESULTADO_V2.construirEstatusContextual(estatusHistorico, estatusPeriodo, programaNodo)));
		programaNodo.setDetalleMotivoPrincipal(construirSituacionDetalle(programaNodo, programa, unidad));
		programaNodo.setDetalleAccionSugerida(construirRecomendacionDetalle(programaNodo, programa, unidad));
		programaNodo.setDetalleRiesgo(construirImpactoDetalle(programaNodo, programa, unidad));
	}

	private String formatearTipoDetalle(MallaDiagramaNodoDTO programaNodo, FichaDescProgramaDTO programa,
			UnidadDecisionInscripcionDTO unidad) {
		String tipo = unidad != null && StringUtils.isNotBlank(unidad.getTipoUd())
				? unidad.getTipoUd() : (programa != null ? programa.getTipo() : null);
		String normalizado = normalizaTexto(tipo);
		if (esUnidadOptativaOpcionalDetalle(programaNodo, programa, unidad) || normalizado.contains("optativa opcional")) {
			return "Optativa";
		}
		if (normalizado.contains("electiv")) {
			return "Optativa";
		}
		if (normalizado.contains("optativ")) {
			return "Optativa";
		}
		if (normalizado.contains("oblig")) {
			return "Obligatoria";
		}
		return "Obligatoria";
	}

	static boolean esObligatoriaSeriada(MallaDiagramaNodoDTO programaNodo) {
		return programaNodo != null && programaNodo.isTieneDependencias();
	}

	private String resolveEstatusDetalle(MallaDiagramaNodoDTO programaNodo, UnidadDecisionInscripcionDTO unidad) {
		if (esUnidadOptativaOpcionalDetalle(programaNodo, null, unidad)) {
			return "Por cursar";
		}
		if (programaNodo != null && ESTATUS_EN_CURSO.equals(programaNodo.getEstatus())) {
			return "En curso";
		}
		if (programaNodo != null && ESTATUS_APROBADA.equals(programaNodo.getEstatus())) {
			return "Acreditada";
		}
		if (programaNodo != null && ESTATUS_NO_ACREDITADA.equals(programaNodo.getEstatus())) {
			return "No acreditada";
		}
		if (programaNodo != null && programaNodo.isBloqueada()) {
			return "Por cursar";
		}
		if (programaNodo != null && ESTATUS_BAJA.equals(programaNodo.getEstatus())) {
			return "Baja";
		}
		return "Por cursar";
	}

	private String construirSituacionDetalle(MallaDiagramaNodoDTO programaNodo, FichaDescProgramaDTO programa,
			UnidadDecisionInscripcionDTO unidad) {
        if (esUnidadOptativaOpcionalDetalle(programaNodo, programa, unidad)) {
			return vistaGestor
					? "Corresponde a una unidad didáctica optativa adicional del semestre. El estudiante ya cubrió la carga mínima de 6 unidades didácticas acreditadas, por lo que esta unidad queda como una opción libre para ampliar sus créditos."
					: "Corresponde a una unidad didáctica optativa adicional del semestre. Ya cubriste la carga mínima de 6 unidades didácticas acreditadas, por lo que esta unidad queda como una opción libre para ampliar tus créditos.";
		}
		if (programaNodo != null && ESTATUS_RECURSANDO.equals(programaNodo.getEstatusVisual())) {
			return textoPorPerspectiva(textoSituacionRecursamiento(),
					"Esta unidad didáctica está en recursamiento; debe acreditarse para que cambie la situación académica del estudiante.");
		}
		if (programaNodo != null && ESTATUS_EN_CURSO.equals(programaNodo.getEstatus())) {
			return textoPorPerspectiva("Unidad didáctica en curso.",
					"La unidad didáctica se encuentra en curso en la trayectoria académica del estudiante.");
		}
		if (programaNodo != null && ESTATUS_APROBADA.equals(programaNodo.getEstatus())) {
			return textoPorPerspectiva("Unidad didáctica concluida y acreditada en tu historial académico.",
					"Unidad didáctica concluida y acreditada en el historial académico del estudiante.");
		}
		if (programaNodo != null && ESTATUS_BAJA.equals(programaNodo.getEstatus())) {
			String tipoBaja = resolverTipoBaja(unidad);
			return vistaGestor
					? "El estudiante registra una " + tipoBaja + " previa en esta unidad didáctica; debe cursarla en cuanto se oferte para continuar con su trayectoria académica."
					: "Registras una " + tipoBaja + " previa en esta unidad didáctica, debes cursarla en cuanto se oferte para continuar con tu trayectoria académica.";
		}
		if (esPorCursar(programaNodo)) {
			return "Unidad didáctica por cursar y acreditar en próximos periodos.";
		}
		if (programaNodo != null && ESTATUS_NO_ACREDITADA.equals(programaNodo.getEstatus())) {
			return textoPorPerspectiva(textoSituacionNoAcreditada(),
					"Esta unidad didáctica no está acreditada; debe acreditarse para que cambie la situación académica del estudiante.");
		}
		return "Unidad didáctica por cursar y acreditar en próximos periodos.";
	}

	/** RN 6.4 vigente (4 o más adeudos): aviso general del Mapa con el texto N3; vacío si no aplica. */
	public String getAvisoRn64Mapa() {
		if (resultadoEvaluacionV2 == null || resultadoEvaluacionV2.getAdeudosVigentes() == null
				|| resultadoEvaluacionV2.getAdeudosVigentes().intValue() < 4) return null;
		return vistaGestor ? AsistenteCurricularV2ResultadoAdapter.MENSAJE_RN_6_4_GESTOR
				: AsistenteCurricularV2ResultadoAdapter.MENSAJE_RN_6_4;
	}

	/** UD pendiente que RN 6.4 no admite en el periodo (causa dominante sobre la seriación). */
	private boolean esNoAdmisibleRn64(MallaDiagramaNodoDTO programaNodo, FichaDescProgramaDTO programa) {
		if (programa == null || programa.getIdPrograma() == null || decisionesV2PorPrograma == null) return false;
		if (programaNodo != null && (ESTATUS_APROBADA.equals(programaNodo.getEstatus())
				|| ESTATUS_EN_CURSO.equals(programaNodo.getEstatus()))) return false;
		DecisionUnidadCurricularV2DTO decision = decisionesV2PorPrograma.get(programa.getIdPrograma().longValue());
		return decision != null && decision.getMotivos() != null && !Boolean.TRUE.equals(decision.getHabilitada())
				&& decision.getMotivos().contains(CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION);
	}

	private String construirRecomendacionDetalle(MallaDiagramaNodoDTO programaNodo, FichaDescProgramaDTO programa,
			UnidadDecisionInscripcionDTO unidad) {
		if (esNoAdmisibleRn64(programaNodo, programa)) {
			return getAvisoRn64Mapa() != null ? getAvisoRn64Mapa()
					: (vistaGestor ? AsistenteCurricularV2ResultadoAdapter.MENSAJE_RN_6_4_GESTOR
							: AsistenteCurricularV2ResultadoAdapter.MENSAJE_RN_6_4);
		}
		if (esUnidadOptativaOpcionalDetalle(programaNodo, programa, unidad)) {
			return vistaGestor
					? "No es obligatorio registrarla. Puede registrarse únicamente si el estudiante requiere reforzar su formación y cuenta con espacio en su carga máxima permitida o si resulta útil cuando alguna unidad didáctica obligatoria no llega a ofertarse."
					: "No es obligatorio registrarla. Inscríbela únicamente si deseas reforzar tu formación y cuentas con espacio en tu carga máxima permitida o si es especialmente útil si alguna unidad didáctica obligatoria no llega a ofertarse.";
		}
		if (programaNodo != null && ESTATUS_RECURSANDO.equals(programaNodo.getEstatusVisual())) {
			return textoPorPerspectiva(textoRecomendacionRecursamiento(),
					"Se recomienda que el estudiante acredite esta unidad didáctica para no frenar su trayectoria académica.");
		}
		if (programaNodo != null && ESTATUS_EN_CURSO.equals(programaNodo.getEstatus())) {
			return textoPorPerspectiva("No requiere acción: espera el resultado de la unidad didáctica.",
					"No requiere acción: el resultado de la unidad didáctica está pendiente.");
		}
		if (programaNodo != null && ESTATUS_APROBADA.equals(programaNodo.getEstatus())) {
			return textoPorPerspectiva("Tus créditos ya forman parte de tu avance. Puedes consultar tu calificación registrada en el Historial Académico.",
					"Los créditos ya forman parte del avance del estudiante. Es posible consultar la calificación registrada en el historial académico.");
		}
		if (programaNodo != null && ESTATUS_BAJA.equals(programaNodo.getEstatus())) {
			return vistaGestor
					? "Se recomienda que el estudiante inscriba y curse la unidad didáctica. Se revisan elegibilidad, oferta y validación de registro en el Asistente de inscripción y orientación educativa."
					: "Inscribe y cursa la unidad didáctica. Revisar elegibilidad, oferta y validación de registro de la UD en asistente de inscripción.";
		}
		AntecedenteDetalle antecedente = resolverAntecedenteDetalle(programa);
		if (esPorCursar(programaNodo) && antecedente != null && !antecedente.acreditado) {
			if (puedeRegistrarsePendienteInterbloque(programaNodo, unidad)) {
				return vistaGestor
						? "Puede registrarse en el mismo periodo como pendiente por seriación si el estudiante inscribe "
								+ valorClaveAntecedente(unidad) + " en el bloque 1."
						: "Puede registrarse en el mismo periodo como pendiente por seriación si inscribes "
								+ valorClaveAntecedente(unidad) + " en el bloque 1.";
			}
			String sufijoEnCurso = antecedente.enCurso ? " (actualmente en curso)" : "";
			return vistaGestor
					? "El estudiante debe acreditar la unidad didáctica antecedente " + antecedente.descripcion + sufijoEnCurso
							+ " para poder registrar esta unidad didáctica. Revisar su elegibilidad, oferta y validación de registro en el Asistente de inscripción y orientación educativa."
					: "Acredita la unidad didáctica antecedente " + antecedente.descripcion + sufijoEnCurso
							+ " para poder registrar esta unidad didáctica. Revisa su elegibilidad, oferta y validación de registro en el Asistente de inscripción y orientación educativa.";
		}
		if (programaNodo != null && ESTATUS_NO_ACREDITADA.equals(programaNodo.getEstatus())) {
			// "Cuando tenga oferta" solo si la UD no está ofertada en el periodo (regla de 9ba1f6a3).
			if (unidad != null && Boolean.TRUE.equals(unidad.getOfertada())) {
				return textoPorPerspectiva("Inclúyela en tu carga de regularización.",
						"Se sugiere incluirla en la carga de regularización del estudiante.");
			}
			return textoPorPerspectiva(textoRecomendacionNoAcreditada(),
					"Se recomienda que el estudiante la inscriba en cuanto tenga oferta para no frenar su trayectoria académica.");
		}
		if (esPorCursar(programaNodo)) {
			return textoPorPerspectiva("Podrás inscribirla cuando tenga oferta y corresponda a tu carga del periodo.",
					"Puede inscribirse cuando tenga oferta y corresponda a la carga del periodo del estudiante.");
		}
		return textoPorPerspectiva("Consulta su detalle en el Asistente de inscripción y orientación educativa.",
				"Su detalle se consulta en el Asistente de inscripción y orientación educativa.");
	}

	private boolean puedeRegistrarsePendienteInterbloque(MallaDiagramaNodoDTO nodo,
			UnidadDecisionInscripcionDTO unidad) {
		if (nodo == null || unidad == null || !Boolean.TRUE.equals(unidad.getOfertada())
				|| unidad.getBloque() == null || unidad.getBloque().intValue() != 2
				|| unidad.getRequiere() == null || unidad.getRequiere().isEmpty()) return false;
		RelacionSeriacionDTO relacion = unidad.getRequiere().get(0);
		UnidadDecisionInscripcionDTO antecedente = relacion == null || relacion.getUdId() == null ? null
				: unidadesAsistentePorPrograma.get(relacion.getUdId().longValue());
		return antecedente != null && Boolean.TRUE.equals(antecedente.getOfertada())
				&& antecedente.getBloque() != null && antecedente.getBloque().intValue() == 1
				&& antecedente.getSemestre() != null && antecedente.getSemestre().equals(unidad.getSemestre());
	}

	private String valorClaveAntecedente(UnidadDecisionInscripcionDTO unidad) {
		if (unidad == null || unidad.getRequiere() == null || unidad.getRequiere().isEmpty()) return "la antecedente";
		String clave = unidad.getRequiere().get(0).getClave();
		return StringUtils.isBlank(clave) ? "la antecedente" : clave;
	}

	private String construirImpactoDetalle(MallaDiagramaNodoDTO programaNodo, FichaDescProgramaDTO programa,
			UnidadDecisionInscripcionDTO unidad) {
		if (esUnidadOptativaOpcionalDetalle(programaNodo, programa, unidad)) {
			return vistaGestor
					? "Aporta créditos adicionales al historial académico del estudiante. Cursarla o no cursarla no afecta su situación académica."
					: "Aporta créditos adicionales a tu historial académico. Cursarla o no cursarla no afecta tu situación académica.";
		}
		if (programaNodo != null && ESTATUS_EN_CURSO.equals(programaNodo.getEstatus())) {
			return textoPorPerspectiva("Acreditar esta unidad didáctica te permitirá continuar avanzando en la secuencia prevista para tu programa educativo.",
					"Acreditar esta unidad didáctica permitirá al estudiante continuar avanzando en la secuencia prevista para su programa educativo.");
		}
		if (programaNodo != null && ESTATUS_APROBADA.equals(programaNodo.getEstatus())) {
			return textoPorPerspectiva("El cumplimiento de acreditación con esta unidad didáctica en tu Programa educativo permite avanzar a los siguientes semestres.",
					"La acreditación de esta unidad didáctica en el programa educativo favorece el avance hacia los siguientes semestres.");
		}
		if (programaNodo != null && ESTATUS_BAJA.equals(programaNodo.getEstatus())) {
			return vistaGestor
					? "Mantener unidades didácticas obligatorias pendientes puede limitar la selección de unidades didácticas del estudiante en semestres posteriores."
					: "Mantener unidades didácticas obligatorias pendientes puede limitar la selección de unidades didácticas en semestres posteriores.";
		}
		if (programaNodo != null && ESTATUS_NO_ACREDITADA.equals(programaNodo.getEstatus())) {
			return "Mantener unidades didácticas pendientes puede limitar la selección de unidades didácticas en semestres posteriores.";
		}
		return textoPorPerspectiva("Acreditar esta unidad didáctica en su momento te permitirá continuar avanzando en la secuencia prevista para tu programa educativo.",
				"Acreditar esta unidad didáctica en su momento permitirá al estudiante continuar avanzando en la secuencia prevista para su programa educativo.");
	}

	private String etiquetaVisibleEstado(String estatus) {
		return ESTATUS_APROBADA.equalsIgnoreCase(estatus) ? "Acreditada" : estatus;
	}

	static String textoSituacionRecursamiento() {
		return "Esta unidad didáctica está en recursamiento; debe acreditarse para cambiar tu situación académica.";
	}

	static String textoRecomendacionRecursamiento() {
		return "Acredita esta unidad didáctica para no frenar tu trayectoria académica.";
	}

	static String textoSituacionNoAcreditada() {
		return "Esta unidad didáctica no está acreditada; debe acreditarse para cambiar tu situación académica.";
	}

	static String textoRecomendacionNoAcreditada() {
		return "Inscríbela en cuanto tenga oferta para no frenar tu trayectoria académica.";
	}

	private String textoPorPerspectiva(String estudiante, String gestor) {
		return vistaGestor ? gestor : estudiante;
	}

	private boolean esPorCursar(MallaDiagramaNodoDTO programaNodo) {
		return programaNodo != null && !ESTATUS_APROBADA.equals(programaNodo.getEstatus())
				&& !ESTATUS_EN_CURSO.equals(programaNodo.getEstatus())
				&& !ESTATUS_NO_ACREDITADA.equals(programaNodo.getEstatus())
				&& !ESTATUS_BAJA.equals(programaNodo.getEstatus())
				&& !ESTATUS_RECURSANDO.equals(programaNodo.getEstatusVisual());
	}

	/**
	 * Solo usa la relación directa de la UD seleccionada. No se infieren antecedentes
	 * desde los consecuentes ni desde el tooltip de dependencias.
	 */
	private AntecedenteDetalle resolverAntecedenteDetalle(FichaDescProgramaDTO programa) {
		if (programa == null || programa.getProgramaAntecedente() == null) {
			return null;
		}
		FichaDescProgramaDTO antecedente = programa.getProgramaAntecedente();
		// FichaDescProgramaServiceImpl.mapProgramas solo asigna el id del antecedente.
		if (StringUtils.isBlank(antecedente.getCvePrograma()) && antecedente.getIdPrograma() != null
				&& fichasProgramaDetalle != null && fichasProgramaDetalle.get(antecedente.getIdPrograma()) != null) {
			antecedente = fichasProgramaDetalle.get(antecedente.getIdPrograma());
		}
		String clave = StringUtils.trimToNull(antecedente.getCvePrograma());
		String nombre = resolveNombrePrograma(antecedente);
		if (StringUtils.isBlank(clave) || StringUtils.isBlank(nombre)
				|| "Programa sin nombre".equalsIgnoreCase(nombre)) {
			return null;
		}
		MallaDiagramaNodoDTO nodoAntecedente = antecedente.getIdPrograma() == null || nodosProgramaDetalle == null
				? null : nodosProgramaDetalle.get(antecedente.getIdPrograma());
		boolean acreditado = nodoAntecedente != null && (ESTATUS_APROBADA.equals(nodoAntecedente.getEstatus())
				|| ESTATUS_REGULARIZADA.equals(nodoAntecedente.getEstatusVisual()));
		boolean enCurso = nodoAntecedente != null && (ESTATUS_EN_CURSO.equals(nodoAntecedente.getEstatus())
				|| ESTATUS_RECURSANDO.equals(nodoAntecedente.getEstatusVisual()));
		return new AntecedenteDetalle(clave + " – " + nombre, acreditado, enCurso);
	}

	private static final class AntecedenteDetalle {
		private final String descripcion;
		private final boolean acreditado;
		private final boolean enCurso;

		private AntecedenteDetalle(String descripcion, boolean acreditado, boolean enCurso) {
			this.descripcion = descripcion;
			this.acreditado = acreditado;
			this.enCurso = enCurso;
		}
	}

	private String resolverTipoBaja(UnidadDecisionInscripcionDTO unidad) {
		if (unidad == null || StringUtils.isBlank(unidad.getEstatusHistorico())) {
			return "baja previa";
		}
		String estatus = unidad.getEstatusHistorico().trim();
		if (estatus.toUpperCase().contains("TEMP")) {
			return "baja temporal";
		}
		if (estatus.toUpperCase().contains("PARC")) {
			return "baja parcial";
		}
		return estatus.toLowerCase(Locale.ROOT);
	}

	private String resolveEstatusPeriodoContextual(MallaDiagramaNodoDTO programaNodo) {
		if (programaNodo == null) {
			return "No inscrita";
		}
		if (programaNodo.isBloqueada()) {
			return "Por cursar";
		}
		if (programaNodo.isEnCurso()) {
			return "En curso";
		}
		if (ESTATUS_BAJA.equals(programaNodo.getEstatus())) {
			return "Baja";
		}
		if (ESTATUS_APROBADA.equals(programaNodo.getEstatus())) {
			return "Acreditada";
		}
		if (ESTATUS_NO_ACREDITADA.equals(programaNodo.getEstatus())) {
			return "No acreditada";
		}
		// Una obligatoria nunca inscrita y su par bloqueada por seriación comparten la etiqueta.
		return "Por cursar";
	}

	private String normalizarEstadoDetalleContextual(String estado, MallaDiagramaNodoDTO programaNodo) {
		return ADAPTADOR_RESULTADO_V2.normalizarEstatusDetalle(estado, programaNodo);
	}

	private void acumularCreditos(String tipo, Integer creditos, MallaAlumnoProgramaDTO estatusDto,
			UnidadDecisionInscripcionDTO unidadContextual, FichaDescProgramaDTO programa, boolean programaEnCurso) {
		acumularPromedio(estatusDto);
		if (creditos == null || esUnidadOpcionalLibre(tipo, unidadContextual)) {
			return;
		}
		String claveContable = resolverClaveContableResumen(programa);
		if (esProgramaOpcional(tipo)
				&& !puedeContabilizarOptativaRequerida(clavesOptativasRequeridasResumen, claveContable)) {
			return;
		}
		String tipoNormalizado = StringUtils.isBlank(tipo) ? "Sin tipo" : tipo.trim();
		if (clavesProgramasResumenTotal.add(claveContable)) {
			if (esProgramaOpcional(tipo)) {
				clavesOptativasRequeridasResumen.add(claveContable);
			}
			creditosPlanTotal += creditos;
			Integer totalActual = creditosPlanPorTipo.get(tipoNormalizado);
			creditosPlanPorTipo.put(tipoNormalizado, totalActual == null ? creditos : totalActual + creditos);
		}

		if (!esProgramaAcumulado(estatusDto) || !clavesProgramasResumenAcumulado.add(claveContable)) {
			return;
		}
		Integer actual = creditosAprobadosPorTipo.get(tipoNormalizado);
		if (actual == null) {
			creditosAprobadosPorTipo.put(tipoNormalizado, creditos);
		} else {
			creditosAprobadosPorTipo.put(tipoNormalizado, actual + creditos);
		}
		creditosAprobadosTotal += creditos;
	}

	/**
	 * El requisito curricular considera ocho optativas distintas. Las variantes
	 * B1/B2 de una misma clave reutilizan el mismo lugar del requisito.
	 */
	static boolean puedeContabilizarOptativaRequerida(Set<String> clavesContadas, String claveContable) {
		if (clavesContadas == null || StringUtils.isBlank(claveContable)) {
			return false;
		}
		return clavesContadas.contains(claveContable)
				|| clavesContadas.size() < MINIMO_OPTATIVAS_REQUERIDAS_PROGRAMA;
	}

	private boolean esProgramaAcumulado(MallaAlumnoProgramaDTO estatusDto) {
		return esProgramaAprobado(estatusDto);
	}

	private String resolverClaveContableResumen(FichaDescProgramaDTO programa) {
		if (programa == null) {
			return "SIN_PROGRAMA";
		}
		if (StringUtils.isNotBlank(programa.getCvePrograma())) {
			return "CLAVE:" + programa.getCvePrograma().trim().toUpperCase(Locale.ROOT);
		}
		if (StringUtils.isNotBlank(programa.getIdentificadorFinal())) {
			return "IDENT:" + programa.getIdentificadorFinal().trim().toUpperCase(Locale.ROOT);
		}
		if (StringUtils.isNotBlank(programa.getNombreTentativo())) {
			return "NOMBRE:" + programa.getNombreTentativo().trim().toUpperCase(Locale.ROOT);
		}
		if (programa.getIdPrograma() != null) {
			return "ID:" + programa.getIdPrograma();
		}
		return "HASH:" + programa.hashCode();
	}

	private boolean esProgramaAprobado(MallaAlumnoProgramaDTO estatusDto) {
		if (estatusDto == null || estatusDto.getCalificacionFinal() == null) {
			return false;
		}
		Double calificacionFinal = estatusDto.getCalificacionFinal();
		if (Double.compare(calificacionFinal, CALIFICACION_NO_PRESENTADA) == 0) {
			return false;
		}
		double min = estatusDto.getCalificacionMinAprobatoria() != null
				? estatusDto.getCalificacionMinAprobatoria() : 0d;
		return calificacionFinal >= min;
	}

	private void acumularPromedio(MallaAlumnoProgramaDTO estatusDto) {
		if (estatusDto == null || estatusDto.getCalificacionFinal() == null) {
			return;
		}
		Double calificacionFinal = estatusDto.getCalificacionFinal();
		if (Double.compare(calificacionFinal, CALIFICACION_NO_PRESENTADA) == 0) {
			return;
		}
		sumaCalificaciones += calificacionFinal;
		totalCalificaciones++;
	}

	private void actualizarEstatusEstudiante(List<MallaAlumnoProgramaDTO> estatusLista) {
		estatusEstudiante = "Regular";
		for (MallaAlumnoProgramaDTO estatusDto : estatusLista) {
			if (estatusDto == null || estatusDto.getCalificacionFinal() == null) {
				continue;
			}
			if (estatusDto.getIdPrograma() != null
					&& esUnidadOpcionalLibre(unidadesAsistentePorPrograma.get(estatusDto.getIdPrograma().longValue()))) {
				continue;
			}
			if (estatusDto.getIdPrograma() != null
					&& programasConBaja.contains(estatusDto.getIdPrograma().intValue())) {
				continue;
			}
			if (!esProgramaAprobado(estatusDto)) {
				estatusEstudiante = "Irregular";
				return;
			}
		}
	}

	private void conectarProgramas(List<FichaDescProgramaDTO> programasPlan, Map<Integer, MallaDiagramaNodoDTO> programasPorId) {
		int colorIndex = 0;
		for (FichaDescProgramaDTO programa : programasPlan) {
			if (programa.getProgramaAntecedente() == null
					|| programa.getProgramaAntecedente().getIdPrograma() == null) {
				continue;
			}
			MallaDiagramaNodoDTO antecedente = programasPorId.get(programa.getProgramaAntecedente().getIdPrograma());
			MallaDiagramaNodoDTO actual = programasPorId.get(programa.getIdPrograma());
			if (antecedente == null || actual == null) {
				continue;
			}
			String color = CONEXION_COLORS[colorIndex % CONEXION_COLORS.length];
			colorIndex++;
			antecedente.getOutgoingColors().add(color);
			actual.getIncomingColors().add(color);
		}
	}

	private List<MallaCurricularDTO> filtraHijosPorTipo(MallaCurricularDTO padre, ObjetoCurricularEnum tipo) {
		List<MallaCurricularDTO> hijos = new ArrayList<>();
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

	private String resolveTextoCompacto(FichaDescProgramaDTO programa, String nombrePrograma) {
		if (programa != null && StringUtils.isNotBlank(programa.getCvePrograma())) {
			return programa.getCvePrograma();
		}
		if (StringUtils.isNotBlank(nombrePrograma)) {
			String limpio = nombrePrograma.trim();
			return limpio.length() > 12 ? limpio.substring(0, 12) + "…" : limpio;
		}
		return "ND";
	}

	private int estimaAlto(String texto, int baseHeight) {
		if (StringUtils.isBlank(texto)) {
			return baseHeight;
		}
		int length = texto.trim().length();
		int lines = (int) Math.ceil((double) length / MAX_CHARS_PER_LINE);
		if (lines <= 1) {
			return baseHeight;
		}
		return baseHeight + ((lines - 1) * LINE_HEIGHT) + EXTRA_TEXT_HEIGHT;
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

	private boolean debeMostrarsePrograma(FichaDescProgramaDTO programa, String nombrePrograma,
			int numeroSemestre, int numeroBloque) {
		if (!esProgramaOpcional(programa != null ? programa.getTipo() : null)) {
			return true;
		}
		String ubicacionActual = construirClaveUbicacion(numeroSemestre, numeroBloque);
		Set<String> ubicacionesHistoricas = obtenerUbicacionesOptativas(ubicacionesOptativasHistoricas, programa, nombrePrograma);
		if (!ubicacionesHistoricas.isEmpty()) {
			return ubicacionesHistoricas.contains(ubicacionActual);
		}
		Set<String> ubicacionesEnCurso = obtenerUbicacionesOptativas(ubicacionesOptativasEnCurso, programa, nombrePrograma);
		if (!ubicacionesEnCurso.isEmpty()) {
			return ubicacionesEnCurso.contains(ubicacionActual);
		}
		return true;
	}

	private boolean estaProgramaEnCurso(FichaDescProgramaDTO programa, String nombrePrograma,
			int numeroSemestre, int numeroBloque) {
		String ubicacionActual = construirClaveUbicacion(numeroSemestre, numeroBloque);
		if (!esProgramaOpcional(programa != null ? programa.getTipo() : null)) {
			return estaProgramaEnCursoPorUbicacion(programa, nombrePrograma, ubicacionActual);
		}
		Set<String> ubicacionesEnCurso = obtenerUbicacionesOptativas(ubicacionesOptativasEnCurso, programa, nombrePrograma);
		return ubicacionesEnCurso.contains(ubicacionActual);
	}

	private boolean estaProgramaEnCursoPorUbicacion(FichaDescProgramaDTO programa, String nombrePrograma,
			String ubicacionActual) {
		for (String clave : construirClavesPrograma(programa, nombrePrograma)) {
			Set<String> ubicaciones = ubicacionesProgramasEnCurso.get(clave);
			if (!ObjectUtils.isNullOrEmpty(ubicaciones) && ubicaciones.contains(ubicacionActual)) {
				return true;
			}
		}
		return false;
	}

	private boolean esProgramaOpcional(String tipoPrograma) {
		if (StringUtils.isBlank(tipoPrograma)) {
			return false;
		}
		String tipo = normalizaTexto(tipoPrograma);
		return tipo.contains("optativa") || tipo.contains("opcional");
	}

	private boolean esUnidadOpcionalLibre(UnidadDecisionInscripcionDTO unidadContextual) {
		if (unidadContextual == null) {
			return false;
		}
		if ("OPCIONAL".equalsIgnoreCase(StringUtils.trimToEmpty(unidadContextual.getEstatusPeriodo()))
				|| "ALTERNATIVA".equalsIgnoreCase(StringUtils.trimToEmpty(unidadContextual.getEstatusPeriodo()))) {
			return true;
		}
		String tipoUd = normalizaTexto(unidadContextual.getTipoUd());
		return tipoUd.contains("optativa") && tipoUd.contains("opcional");
	}

	private boolean esUnidadOptativaOpcionalDetalle(MallaDiagramaNodoDTO programaNodo, FichaDescProgramaDTO programa,
			UnidadDecisionInscripcionDTO unidadContextual) {
		if (programaNodo == null || !esProgramaOpcional(programaNodo.getTipoPrograma())) {
			return false;
		}
		if (ESTATUS_APROBADA.equals(programaNodo.getEstatus())
				|| ESTATUS_NO_ACREDITADA.equals(programaNodo.getEstatus())
				|| ESTATUS_BAJA.equals(programaNodo.getEstatus())
				|| ESTATUS_EN_CURSO.equals(programaNodo.getEstatus())) {
			return false;
		}
		// Al cubrir el mínimo global de optativas del programa educativo, las
		// optativas restantes dejan de ser requisito y se muestran como opcionales.
		if (contarOptativasAprobadasPrograma() >= MINIMO_OPTATIVAS_REQUERIDAS_PROGRAMA) {
			return true;
		}
		if (StringUtils.isBlank(programaNodo.getBloqueId()) || programaNodo.getSemestre() <= 0) {
			return false;
		}
		if (semestreEnCurso == null || programaNodo.getSemestre() > semestreEnCurso.intValue()) {
			return false;
		}
		int unidadesAcreditadasSemestre = 0;
		for (MallaDiagramaNodoDTO nodo : nodos) {
			if (nodo == null || !"PROGRAMA".equalsIgnoreCase(nodo.getTipo())) {
				continue;
			}
			// Una optativa sólo es adicional cuando ya se completó la carga
			// mínima del semestre: 4 obligatorias y 2 optativas acreditadas.
			// Por ello se cuentan todas las unidades didácticas aprobadas, sin separarlas por
			// bloque ni limitar el conteo a las optativas.
            if (programaNodo.getSemestre() != nodo.getSemestre()) {
                continue;
            }
			if (ESTATUS_APROBADA.equals(nodo.getEstatus())) {
				unidadesAcreditadasSemestre++;
			}
		}
		return unidadesAcreditadasSemestre >= CARGA_MINIMA_APROBADA_POR_SEMESTRE;
	}

	private int contarOptativasAprobadasPrograma() {
		int total = 0;
		for (MallaDiagramaNodoDTO nodo : nodos) {
			if (nodo != null && "PROGRAMA".equalsIgnoreCase(nodo.getTipo())
					&& esProgramaOpcional(nodo.getTipoPrograma()) && ESTATUS_APROBADA.equals(nodo.getEstatus())) {
				total++;
			}
		}
		return total;
	}

	private boolean esUnidadOpcionalLibre(String tipoPrograma, UnidadDecisionInscripcionDTO unidadContextual) {
		if (esUnidadOpcionalLibre(unidadContextual)) {
			return true;
		}
		String tipoNormalizado = normalizaTexto(tipoPrograma);
		return tipoNormalizado.contains("optativa opcional");
	}

	private void registrarUbicacionOptativa(Map<String, Set<String>> ubicacionesPorClave, String clave,
			int semestre, int bloque) {
		if (ubicacionesPorClave == null || StringUtils.isBlank(clave) || semestre <= 0 || bloque <= 0) {
			return;
		}
		ubicacionesPorClave.computeIfAbsent(clave, key -> new HashSet<>())
				.add(construirClaveUbicacion(semestre, bloque));
	}

	private void registrarUbicacionProgramaEnCurso(String clave, int semestre, int bloque) {
		if (StringUtils.isBlank(clave) || semestre <= 0 || bloque <= 0) {
			return;
		}
		ubicacionesProgramasEnCurso.computeIfAbsent(clave, key -> new HashSet<>())
				.add(construirClaveUbicacion(semestre, bloque));
	}

	private Set<String> obtenerUbicacionesOptativas(Map<String, Set<String>> ubicacionesPorClave,
			FichaDescProgramaDTO programa, String nombrePrograma) {
		Set<String> ubicaciones = new HashSet<>();
		for (String clave : construirClavesPrograma(programa, nombrePrograma)) {
			Set<String> registradas = ubicacionesPorClave.get(clave);
			if (!ObjectUtils.isNullOrEmpty(registradas)) {
				ubicaciones.addAll(registradas);
			}
		}
		return ubicaciones;
	}

	private Set<String> construirClavesPrograma(FichaDescProgramaDTO programa, String nombrePrograma) {
		Set<String> claves = new HashSet<>();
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

	private String normalizaTexto(String texto) {
		if (texto == null) {
			return "";
		}
		String normalized = Normalizer.normalize(texto, Normalizer.Form.NFD)
				.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "")
				.toLowerCase();
		return normalized.replaceAll("\\s+", " ").trim();
	}

	private String limpiaAsignatura(String texto) {
		if (texto == null) {
			return "";
		}
		return texto.replaceAll("\\s*\\(.*?\\)\\s*", " ").trim();
	}

	private int resolverBloqueActual() {
		Calendar calendar = Calendar.getInstance();
		int month = calendar.get(Calendar.MONTH) + 1;
		if (month == 1 || month == 2 || month == 3 || month == 7 || month == 8 || month == 9) {
			return 1;
		}
		return 2;
	}
	private String nextElementId(String prefix, Integer idBase, int secuencia) {
		String base = idBase != null ? String.valueOf(idBase) : "tmp";
		return prefix + base + "-" + secuencia;
	}

	private void aplicaTipoPrograma(MallaDiagramaNodoDTO nodo, String tipo, Map<String, MallaDiagramaTipoDTO> tiposMap) {
		String tipoNormalizado = StringUtils.isBlank(tipo) ? "Sin tipo" : tipo.trim();
		MallaDiagramaTipoDTO tipoDTO = tiposMap.get(tipoNormalizado);
		if (tipoDTO == null) {
			int index = tiposMap.size() % TIPOS_COLORS.length;
			String baseColor = TIPOS_COLORS[index];
			String background = colorToRgba(baseColor, 0.15);
			String border = baseColor;
			tipoDTO = new MallaDiagramaTipoDTO(tipoNormalizado, baseColor, background, border);
			tiposMap.put(tipoNormalizado, tipoDTO);
		}
		if (!creditosAprobadosPorTipo.containsKey(tipoNormalizado)) {
			creditosAprobadosPorTipo.put(tipoNormalizado, 0);
		}
		nodo.setTipoPrograma(tipoNormalizado);
		nodo.setTipoBackgroundColor(tipoDTO.getBackgroundColor());
		nodo.setTipoBorderColor(tipoDTO.getBorderColor());
	}

	private void inicializaLeyendaEstatus() {
		estatusPrograma.clear();
		estatusPrograma.add(new MallaDiagramaTipoDTO("Acreditada", "#1b7a3f", "#1b7a3f", "#1b7a3f", "fa fa-check"));
		estatusPrograma.add(new MallaDiagramaTipoDTO(ESTATUS_NO_ACREDITADA, "#b91c1c", "#b91c1c", "#b91c1c", "fa fa-times"));
		estatusPrograma.add(new MallaDiagramaTipoDTO(ESTATUS_NO_INSCRITA, "#506172", "#506172", "#506172", "fa fa-exclamation-triangle"));
		estatusPrograma.add(new MallaDiagramaTipoDTO(ESTATUS_BAJA, "#fb923c", "#fb923c", "#fb923c", "fa fa-arrow-down"));
		estatusPrograma.add(new MallaDiagramaTipoDTO(ESTATUS_EN_CURSO, "#facc15", "#facc15", "#facc15", "fa fa-flag"));
		estatusPrograma.add(new MallaDiagramaTipoDTO(ESTATUS_RECURSANDO, "#c81e2a", "#c81e2a", "#c81e2a", ""));
		estatusPrograma.add(new MallaDiagramaTipoDTO(ESTATUS_REGULARIZADA, "#229447", "#229447", "#229447", ""));
		estatusPrograma.add(new MallaDiagramaTipoDTO(ESTATUS_CURSAMIENTO_ANTECEDENTE_BAJA,
				"#c19e00", "#c19e00", "#c19e00", ""));
		estatusPrograma.add(new MallaDiagramaTipoDTO("Por cursar", "#111827", "#111827", "#111827", "fa fa-lock"));
	}

	private void aplicaEstatusPrograma(MallaDiagramaNodoDTO nodo, MallaAlumnoProgramaDTO estatusDto, Integer idPrograma) {
		String estatus = ESTATUS_NO_INSCRITA;
		Double calificacionFinal = null;
		Double calificacionMin = null;
		if (estatusDto != null) {
			calificacionFinal = estatusDto.getCalificacionFinal();
			calificacionMin = estatusDto.getCalificacionMinAprobatoria();
		}
		estatus = resolverEstatusHistorico(calificacionFinal, calificacionMin,
				idPrograma != null && programasConBaja.contains(idPrograma));
		String color = ESTATUS_COLORS.getOrDefault(estatus, "#6b7280");
		nodo.setEstatus(estatus);
		nodo.setEstatusBackgroundColor(color);
		nodo.setEstatusBorderColor(color);
		nodo.setEstatusIconClass(resolveIconClass(estatus));
		if (calificacionFinal == null) {
			nodo.setCalificacion("");
		} else if (Double.compare(calificacionFinal, CALIFICACION_NO_PRESENTADA) == 0) {
			nodo.setCalificacion("NP");
		} else {
			nodo.setCalificacion(CALIF_FORMAT.format(calificacionFinal));
		}
	}

	/**
	 * Una baja aplicada no es una reprobacion aunque el origen conserve 0, NP o
	 * una calificacion menor a la minima. Una acreditacion posterior si prevalece
	 * porque resuelve el antecedente academico.
	 */
	static String resolverEstatusHistorico(Double calificacionFinal, Double calificacionMin,
			boolean bajaAplicada) {
		if (calificacionFinal != null && Double.compare(calificacionFinal, CALIFICACION_NO_PRESENTADA) != 0) {
			double minima = calificacionMin != null ? calificacionMin : 0d;
			if (calificacionFinal >= minima) {
				return ESTATUS_APROBADA;
			}
		}
		if (bajaAplicada) {
			return ESTATUS_BAJA;
		}
		if (calificacionFinal != null) {
			return ESTATUS_NO_ACREDITADA;
		}
		return ESTATUS_NO_INSCRITA;
	}

	private void cargarProgramasConBaja(Long idPersona) {
		programasConBaja.clear();
		clavesProgramasConBaja.clear();
		programasConBajaParcial.clear();
		clavesProgramasConBajaParcial.clear();
		if (contextoAsistente != null && contextoAsistente.getContextoBase() != null
				&& contextoAsistente.getContextoBase().getEstadoAcademico() != null
				&& contextoAsistente.getContextoBase().getEstadoAcademico().getMateriasBajas() != null) {
			for (InscripcionBajasDTO baja : contextoAsistente.getContextoBase().getEstadoAcademico().getMateriasBajas()) {
				registrarProgramaConBaja(baja);
			}
		}
		List<InscripcionBajasDTO> bajas = inscripcionService.obtenerBajasDeMateriasSolicitadas(idPersona);
		if (ObjectUtils.isNullOrEmpty(bajas)) {
			return;
		}
		for (InscripcionBajasDTO baja : bajas) {
			registrarProgramaConBaja(baja);
		}
	}

	private void registrarProgramaConBaja(InscripcionBajasDTO baja) {
		if (baja == null || !esBajaTemporalOParcial(baja)) {
			return;
		}
		if (baja.getIdPrograma() != null) {
			programasConBaja.add(baja.getIdPrograma().intValue());
		}
		if (StringUtils.isNotBlank(baja.getClavePrograma())) {
			clavesProgramasConBaja.add(normalizaTexto(baja.getClavePrograma()));
		}
		if (!esBajaParcial(baja)) {
			return;
		}
		if (baja.getIdPrograma() != null) {
			programasConBajaParcial.add(baja.getIdPrograma().intValue());
		}
		if (StringUtils.isNotBlank(baja.getClavePrograma())) {
			clavesProgramasConBajaParcial.add(normalizaTexto(baja.getClavePrograma()));
		}
	}

	private boolean esBajaParcial(InscripcionBajasDTO baja) {
		return baja != null && StringUtils.containsIgnoreCase(StringUtils.trimToEmpty(baja.getTipoBaja()), "PARCIAL");
	}

	private boolean esBajaTemporalOParcial(InscripcionBajasDTO baja) {
		if (baja == null || StringUtils.isBlank(baja.getTipoBaja())) {
			return false;
		}
		String tipo = baja.getTipoBaja().trim().toUpperCase();
		return tipo.contains("TEMPORAL") || tipo.contains("PARCIAL");
	}

	private void aplicarEstatusEnCurso(Map<Integer, MallaDiagramaNodoDTO> programasPorId,
			Map<Integer, MallaAlumnoProgramaDTO> estatusPorPrograma) {
		for (Map.Entry<Integer, MallaDiagramaNodoDTO> entry : programasPorId.entrySet()) {
			MallaDiagramaNodoDTO nodo = entry.getValue();
			boolean antecedenteBajaAplicada = tieneAntecedenteBajaAplicada(nodo, entry.getKey());
			MallaAlumnoProgramaDTO estatusHistorico = estatusPorPrograma.get(entry.getKey());
			UnidadDecisionInscripcionDTO unidadContextual = unidadesAsistentePorPrograma.get(Long.valueOf(entry.getKey().longValue()));
			boolean noPresentadaPorBajaParcial = debeMostrarCursamientoConAntecedenteBaja(
					nodo.getEstatus(), nodo.isEnCurso(), antecedenteBajaAplicada,
					estatusHistorico != null ? estatusHistorico.getCalificacionFinal() : null,
					unidadContextual != null ? unidadContextual.getEstatusHistorico() : null);
			if (nodo.isEnCurso()
					&& !ESTATUS_APROBADA.equals(nodo.getEstatus())
					&& (!ESTATUS_NO_ACREDITADA.equals(nodo.getEstatus()) || noPresentadaPorBajaParcial)
					&& (!ESTATUS_BAJA.equals(nodo.getEstatus())
							|| antecedenteBajaAplicada)) {
				String color = ESTATUS_COLORS.getOrDefault(ESTATUS_EN_CURSO, "#facc15");
				nodo.setEstatus(ESTATUS_EN_CURSO);
				nodo.setEstatusBackgroundColor(color);
				nodo.setEstatusBorderColor(color);
				nodo.setEstatusIconClass("fa fa-flag");
			}
		}
	}

	static boolean debeMostrarCursamientoConAntecedenteBaja(String estatus, boolean enCurso,
			boolean antecedenteBajaParcial, Double calificacionFinal, String estatusHistoricoContexto) {
		return enCurso && antecedenteBajaParcial && ESTATUS_NO_ACREDITADA.equals(estatus)
				&& ((calificacionFinal != null
						&& Double.compare(calificacionFinal, CALIFICACION_NO_PRESENTADA) == 0)
						|| "BAJA".equalsIgnoreCase(StringUtils.trimToEmpty(estatusHistoricoContexto)));
	}

	/** Indicadores visuales: no alteran el estado académico usado por la malla. */
	private void aplicarIndicadoresVisuales(Map<Integer, MallaDiagramaNodoDTO> programasPorId,
			Map<Integer, MallaAlumnoProgramaDTO> estatusPorPrograma) {
		for (Map.Entry<Integer, MallaDiagramaNodoDTO> entry : programasPorId.entrySet()) {
			MallaDiagramaNodoDTO nodo = entry.getValue();
			MallaAlumnoProgramaDTO estatus = estatusPorPrograma.get(entry.getKey());
			String indicador = resolverIndicadorVisual(nodo.getEstatus(), nodo.isEnCurso(),
					estatus != null && Boolean.TRUE.equals(estatus.getRegularizada()),
					tieneAntecedenteBajaAplicada(nodo, entry.getKey()));
			nodo.setEstatusVisual(indicador);
			if (ESTATUS_RECURSANDO.equals(indicador) || ESTATUS_CURSAMIENTO_ANTECEDENTE_BAJA.equals(indicador)
					|| ESTATUS_REGULARIZADA.equals(indicador)) {
				nodo.setEstatusIconClass("");
			}
		}
	}

	private boolean tieneAntecedenteBajaParcial(MallaDiagramaNodoDTO nodo, Integer idPrograma) {
		if (idPrograma != null && programasConBajaParcial.contains(idPrograma)) {
			return true;
		}
		return nodo != null && StringUtils.isNotBlank(nodo.getClavePrograma())
				&& clavesProgramasConBajaParcial.contains(normalizaTexto(nodo.getClavePrograma()));
	}

	private boolean tieneAntecedenteBajaAplicada(MallaDiagramaNodoDTO nodo, Integer idPrograma) {
		if (idPrograma != null && programasConBaja.contains(idPrograma)) {
			return true;
		}
		return nodo != null && StringUtils.isNotBlank(nodo.getClavePrograma())
				&& clavesProgramasConBaja.contains(normalizaTexto(nodo.getClavePrograma()));
	}

	static String resolverIndicadorVisual(String estatus, boolean enCurso, boolean regularizada) {
		return resolverIndicadorVisual(estatus, enCurso, regularizada, false);
	}

	static String resolverIndicadorVisual(String estatus, boolean enCurso, boolean regularizada,
			boolean cursamientoConAntecedenteBaja) {
		if (enCurso && ESTATUS_NO_ACREDITADA.equals(estatus)) {
			return ESTATUS_RECURSANDO;
		}
		if (enCurso && ESTATUS_EN_CURSO.equals(estatus) && cursamientoConAntecedenteBaja) {
			return ESTATUS_CURSAMIENTO_ANTECEDENTE_BAJA;
		}
		if (ESTATUS_APROBADA.equals(estatus) && regularizada) {
			return ESTATUS_REGULARIZADA;
		}
		return estatus;
	}

	private void aplicarBloqueos(Map<Integer, MallaDiagramaNodoDTO> programasPorId,
			Map<Integer, Integer> programaAntecedentePorId,
			Map<Integer, MallaAlumnoProgramaDTO> estatusPorPrograma) {
		for (Map.Entry<Integer, MallaDiagramaNodoDTO> entry : programasPorId.entrySet()) {
			MallaDiagramaNodoDTO nodo = entry.getValue();
			if (nodo.isEnCurso()
					|| ESTATUS_APROBADA.equals(nodo.getEstatus())
					|| ESTATUS_NO_ACREDITADA.equals(nodo.getEstatus())
					|| ESTATUS_BAJA.equals(nodo.getEstatus())) {
				continue;
			}
			boolean bloqueada = false;
			Integer antecedenteId = programaAntecedentePorId.get(entry.getKey());
			if (antecedenteId != null) {
				MallaAlumnoProgramaDTO antecedenteEstado = estatusPorPrograma.get(antecedenteId);
				if (!esProgramaAprobado(antecedenteEstado)) {
					bloqueada = true;
				}
			}
			if (semestreEnCurso != null && nodo.getSemestre() != null
					&& nodo.getSemestre() > semestreEnCurso) {
				MallaAlumnoProgramaDTO estado = estatusPorPrograma.get(entry.getKey());
				if (!esProgramaAprobado(estado)) {
					bloqueada = true;
				}
			}
			if (bloqueada) {
				nodo.setBloqueada(true);
				String color = ESTATUS_COLORS.getOrDefault(ESTATUS_BLOQUEADA, "#111827");
				nodo.setEstatus(ESTATUS_BLOQUEADA);
				nodo.setEstatusBackgroundColor(color);
				nodo.setEstatusBorderColor(color);
				nodo.setEstatusIconClass("fa fa-lock");
			}
		}
	}

	private String resolveIconClass(String estatus) {
		if (ESTATUS_APROBADA.equals(estatus)) {
			return "fa fa-check";
		}
		if (ESTATUS_NO_ACREDITADA.equals(estatus)) {
			return "fa fa-times";
		}
		if (ESTATUS_NO_INSCRITA.equals(estatus)) {
			return "fa fa-exclamation-triangle";
		}
		if (ESTATUS_BAJA.equals(estatus)) {
			return "fa fa-arrow-down";
		}
		if (ESTATUS_EN_CURSO.equals(estatus)) {
			return "fa fa-flag";
		}
		if (ESTATUS_BLOQUEADA.equals(estatus)) {
			return "fa fa-lock";
		}
		return "fa fa-circle";
	}

	private void resolverDependencias(Map<Integer, Integer> programaAntecedentePorId,
			Map<Integer, String> programaNombrePorId,
			Map<Integer, List<String>> dependenciasEntrantes,
			Map<Integer, List<String>> dependenciasSalientes) {
		for (Map.Entry<Integer, Integer> entry : programaAntecedentePorId.entrySet()) {
			Integer programaId = entry.getKey();
			Integer antecedenteId = entry.getValue();
			if (antecedenteId == null) {
				continue;
			}
			String nombreAntecedente = programaNombrePorId.get(antecedenteId);
			String nombrePrograma = programaNombrePorId.get(programaId);
			if (StringUtils.isNotBlank(nombreAntecedente)) {
				dependenciasEntrantes.computeIfAbsent(programaId, k -> new ArrayList<>()).add(nombreAntecedente);
			}
			if (StringUtils.isNotBlank(nombrePrograma)) {
				dependenciasSalientes.computeIfAbsent(antecedenteId, k -> new ArrayList<>()).add(nombrePrograma);
			}
		}
	}

	private void aplicarTooltipsDependencias(Map<Integer, MallaDiagramaNodoDTO> programasPorId,
			Map<Integer, List<String>> dependenciasEntrantes,
			Map<Integer, List<String>> dependenciasSalientes) {
		for (Map.Entry<Integer, MallaDiagramaNodoDTO> entry : programasPorId.entrySet()) {
			Integer idPrograma = entry.getKey();
			List<String> entrantes = dependenciasEntrantes.get(idPrograma);
			List<String> salientes = dependenciasSalientes.get(idPrograma);
			if (ObjectUtils.isNullOrEmpty(entrantes) && ObjectUtils.isNullOrEmpty(salientes)) {
				continue;
			}
			StringBuilder tooltip = new StringBuilder();
			if (!ObjectUtils.isNullOrEmpty(entrantes)) {
				tooltip.append("Depende de: ").append(String.join(", ", entrantes));
			}
			if (!ObjectUtils.isNullOrEmpty(salientes)) {
				if (tooltip.length() > 0) {
					tooltip.append("\n");
				}
				tooltip.append("Libera: ").append(String.join(", ", salientes));
			}
			MallaDiagramaNodoDTO nodo = entry.getValue();
			nodo.setTieneDependencias(true);
			nodo.setDependenciaTooltip(tooltip.toString());
		}
	}

	private String colorToRgba(String hex, double alpha) {
		String value = hex.replace("#", "");
		if (value.length() != 6) {
			return hex;
		}
		int r = Integer.parseInt(value.substring(0, 2), 16);
		int g = Integer.parseInt(value.substring(2, 4), 16);
		int b = Integer.parseInt(value.substring(4, 6), 16);
		return "rgba(" + r + "," + g + "," + b + "," + alpha + ")";
	}

	public List<MallaDiagramaNodoDTO> getNodos() {
		return nodos;
	}

	public int getDiagramWidth() {
		return diagramWidth;
	}

	public int getDiagramHeight() {
		return diagramHeight;
	}

	public String getPlanNombre() {
		return planNombre;
	}

	public List<MallaDiagramaTipoDTO> getTiposPrograma() {
		return tiposPrograma;
	}

	public List<MallaDiagramaTipoDTO> getEstatusPrograma() {
		return estatusPrograma;
	}

	public Map<String, Integer> getCreditosAprobadosPorTipo() {
		return creditosAprobadosPorTipo;
	}

	public List<Map.Entry<String, Integer>> getCreditosAprobadosPorTipoEntries() {
		if (creditosAprobadosPorTipo == null) {
			return new ArrayList<>();
		}
		return new ArrayList<>(creditosAprobadosPorTipo.entrySet());
	}

	public List<CreditoTipoResumenDTO> getResumenCreditosPorTipo() {
		List<CreditoTipoResumenDTO> resumen = new ArrayList<>();
		// Fuente única: con resultado V2, los créditos por tipo usan la misma
		// identidad curricular que la Situación académica (B1/B2 cuentan una vez y
		// las optativas son las que acreditó el estudiante, hasta el requisito).
		if (resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getCreditosObligatoriasPlan() != null
				&& resultadoEvaluacionV2.getCreditosObligatoriasPlan().intValue() > 0) {
			resumen.add(new CreditoTipoResumenDTO("Créditos de UD obligatorias",
					valorEntero(resultadoEvaluacionV2.getCreditosObligatoriasAcreditados()),
					valorEntero(resultadoEvaluacionV2.getCreditosObligatoriasPlan())));
			if (valorEntero(resultadoEvaluacionV2.getCreditosOptativasRequeridasPlan()) > 0) {
				resumen.add(new CreditoTipoResumenDTO("Créditos de UD optativas",
						valorEntero(resultadoEvaluacionV2.getCreditosOptativasRequeridasAcreditados()),
						valorEntero(resultadoEvaluacionV2.getCreditosOptativasRequeridasPlan())));
			}
			return resumen;
		}
		if (creditosPlanPorTipo == null || creditosPlanPorTipo.isEmpty()) {
			return resumen;
		}
		for (Map.Entry<String, Integer> entry : creditosPlanPorTipo.entrySet()) {
			String tipo = entry.getKey();
			int total = entry.getValue() != null ? entry.getValue().intValue() : 0;
			int aprobados = 0;
			if (creditosAprobadosPorTipo != null && creditosAprobadosPorTipo.containsKey(tipo)
					&& creditosAprobadosPorTipo.get(tipo) != null) {
				aprobados = creditosAprobadosPorTipo.get(tipo).intValue();
			}
			resumen.add(new CreditoTipoResumenDTO(formatearEtiquetaCreditosTipo(tipo), aprobados, total));
		}
		return resumen;
	}

	private static int valorEntero(Integer valor) {
		return valor == null ? 0 : valor.intValue();
	}

	public int getCreditosAprobadosTotal() {
		if (resultadoEvaluacionV2 != null && resultadoEvaluacionV2.getCreditosAcreditados() != null) {
			return resultadoEvaluacionV2.getCreditosAcreditados().intValue();
		}
		return creditosAprobadosTotal;
	}

	public int getCreditosPlanTotal() {
		return resolverCreditosPlanTotal(
				contextoAsistente == null ? null : contextoAsistente.getCreditosTotalesPlan(), creditosPlanTotal);
	}

	static int resolverCreditosPlanTotal(Integer creditosInstitucionales, int creditosCalculadosMalla) {
		return creditosInstitucionales != null && creditosInstitucionales.intValue() > 0
				? creditosInstitucionales.intValue() : creditosCalculadosMalla;
	}

	public double getPromedioActual() {
		if (totalCalificaciones == 0) {
			return 0d;
		}
		return sumaCalificaciones / totalCalificaciones;
	}

	public String getPromedioActualFormateado() {
		return PROMEDIO_FORMAT.format(getPromedioActual());
	}

	public Integer getSemestreEnCurso() {
		return semestreEnCurso;
	}

	public String getEstatusEstudiante() {
		return estatusEstudiante;
	}

	public String getDescripcionSituacionAcademica() {
		return "Irregular".equalsIgnoreCase(StringUtils.trimToEmpty(estatusEstudiante))
				? "Situación académica irregular"
				: "Situación académica regular";
	}

	public List<SemestreTablaDTO> getSemestresTabla() {
		return semestresTabla;
	}

	public String getEstatusColorByCss(String estatusCss) {
		return resolveColorByEstatusCss(estatusCss);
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

	public boolean esPeriodoCursamiento() {
		return contextoAsistente != null && Boolean.TRUE.equals(contextoAsistente.getInscripcionVigente());
	}

	public String getEtiquetaPeriodoContextual() {
		return esPeriodoCursamiento() ? "Periodo de cursamiento activo" : "Periodo de inscripción/reinscripción";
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

	public String getEtiquetaPeriodoBadge() {
		return esPeriodoCursamiento() ? "Cursamiento activo" : "Inscripción activa";
	}

	public String getTituloVistaMalla() {
		return vistaGestor ? "Mapa curricular dinámico | Vista gestor" : "Mapa curricular dinámico";
	}

	public String getSubtituloContextual() {
		if (vistaGestor) {
			return "Consulta académica contextual para " + StringUtils.defaultIfBlank(nombrePersonaObjetivo, matriculaPersonaObjetivo);
		}
		return "Consulta tu trayectoria curricular y revisa cómo cada unidad didáctica influye en tu avance académico.";
	}

	private String formatearEtiquetaTipoPlural(String tipo) {
		String normalizado = StringUtils.defaultString(tipo).trim();
		if (StringUtils.isBlank(normalizado)) {
			return "Sin tipo";
		}
		String clave = normalizaTexto(normalizado);
		if (clave.contains("obligat")) {
			return "Obligatorias";
		}
		if (clave.contains("optativ") || clave.contains("opcional")) {
			return "Optativas";
		}
		if (clave.contains("electiv")) {
			return "Optativas";
		}
		return normalizado;
	}

	public String getLlamadoAsistente() {
		if (vistaGestor) return "Abrir Asistente de inscripción y orientación educativa";
		return esPeriodoCursamiento() ? "Consultar orientación" : "Abrir Asistente de inscripción y orientación educativa";
	}

	public String getMensajePanelContextual() {
		return vistaGestor
				? "Se consulta el detalle contextual de cada unidad didáctica para identificar su situación académica, la recomendación asociada y su impacto en la trayectoria del estudiante."
				: "Consulta el detalle contextual de cada unidad didáctica para identificar su situación académica, la recomendación asociada y su impacto en tu trayectoria.";
	}

	public String getEtiquetaImpactoDetalle() {
		return vistaGestor ? "Impacto en el avance" : "Impacto en tu avance";
	}

	public String getEtiquetaCreditosResumen() {
		return "Créditos acumulados del programa (sin optativas opcionales)";
	}

	private String formatearEtiquetaCreditosTipo(String tipo) {
		String normalizado = formatearEtiquetaTipoPlural(tipo);
		if ("Obligatorias".equalsIgnoreCase(normalizado)) {
			return "Créditos de UD obligatorias";
		}
		if ("Optativas".equalsIgnoreCase(normalizado)) {
			return "Créditos de UD optativas";
		}
		return "Créditos de UD " + normalizado.toLowerCase(Locale.ROOT);
	}

	public String irAsistenteCurricular() {
		if (trayectoriaAcademicaContextoBean != null) {
			trayectoriaAcademicaContextoBean.configurarContextoAsistenteDesdeMalla(
					StringUtils.trimToNull(asistenteClaveSeleccionada),
					StringUtils.trimToNull(asistenteNombreSeleccionado),
					StringUtils.trimToNull(asistenteEstadoSeleccionado),
					StringUtils.trimToNull(asistenteTipoSeleccionado),
					StringUtils.trimToNull(asistenteMotivoSeleccionado));
		}
		NavegacionCurricularUtil.redirigirRelativo(
				"/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");
		return null;
	}

	private String asistenteClaveSeleccionada;
	private String asistenteNombreSeleccionado;
	private String asistenteEstadoSeleccionado;
	private String asistenteTipoSeleccionado;
	private String asistenteMotivoSeleccionado;

	public String getAsistenteClaveSeleccionada() {
		return asistenteClaveSeleccionada;
	}

	public void setAsistenteClaveSeleccionada(String asistenteClaveSeleccionada) {
		this.asistenteClaveSeleccionada = asistenteClaveSeleccionada;
	}

	public String getAsistenteNombreSeleccionado() {
		return asistenteNombreSeleccionado;
	}

	public void setAsistenteNombreSeleccionado(String asistenteNombreSeleccionado) {
		this.asistenteNombreSeleccionado = asistenteNombreSeleccionado;
	}

	public String getAsistenteEstadoSeleccionado() {
		return asistenteEstadoSeleccionado;
	}

	public void setAsistenteEstadoSeleccionado(String asistenteEstadoSeleccionado) {
		this.asistenteEstadoSeleccionado = asistenteEstadoSeleccionado;
	}

	public String getAsistenteTipoSeleccionado() {
		return asistenteTipoSeleccionado;
	}

	public void setAsistenteTipoSeleccionado(String asistenteTipoSeleccionado) {
		this.asistenteTipoSeleccionado = asistenteTipoSeleccionado;
	}

	public String getAsistenteMotivoSeleccionado() {
		return asistenteMotivoSeleccionado;
	}

	public void setAsistenteMotivoSeleccionado(String asistenteMotivoSeleccionado) {
		this.asistenteMotivoSeleccionado = asistenteMotivoSeleccionado;
	}

	public static class CreditoTipoResumenDTO implements java.io.Serializable {
		private static final long serialVersionUID = 1L;
		private String etiqueta;
		private int aprobados;
		private int total;

		public CreditoTipoResumenDTO(String etiqueta, int aprobados, int total) {
			this.etiqueta = etiqueta;
			this.aprobados = aprobados;
			this.total = total;
		}

		public String getEtiqueta() {
			return etiqueta;
		}

		public int getAprobados() {
			return aprobados;
		}

		public int getTotal() {
			return total;
		}
	}

	private String resolveColorByEstatusCss(String estatusCss) {
		if (StringUtils.isBlank(estatusCss)) {
			return "#6b7280";
		}
		if ("estatus-aprobada".equals(estatusCss) || "estatus-acreditada".equals(estatusCss)) {
			return "#15A449";
		}
		if ("estatus-no-acreditada".equals(estatusCss)) {
			return "#FF0000";
		}
		if ("estatus-no-inscrita".equals(estatusCss)) {
			return "#506172";
		}
		if ("estatus-baja".equals(estatusCss)) {
			return "#ED9A55";
		}
		if ("estatus-en-curso".equals(estatusCss)) {
			return "#C19E00";
		}
		if ("estatus-recursando".equals(estatusCss)) {
			return "#C81E2A";
		}
		if ("estatus-cursamiento-con-antecedente-de-baja".equals(estatusCss)) {
			return "#C19E00";
		}
		if ("estatus-regularizada".equals(estatusCss)) {
			return "#229447";
		}
		if ("estatus-bloqueada".equals(estatusCss)) {
			return "#000000";
		}
		return "#6b7280";
	}

	public FECServiceFacade getFecServiceFacade() {
		return fecServiceFacade;
	}

	public void setFecServiceFacade(FECServiceFacade fecServiceFacade) {
		this.fecServiceFacade = fecServiceFacade;
	}

	public InscripcionService getInscripcionService() {
		return inscripcionService;
	}

	public void setInscripcionService(InscripcionService inscripcionService) {
		this.inscripcionService = inscripcionService;
	}

	public InscripcionPreviaMateriasService getInscripcionPreviaMateriasService() {
		return inscripcionPreviaMateriasService;
	}

	public void setInscripcionPreviaMateriasService(InscripcionPreviaMateriasService inscripcionPreviaMateriasService) {
		this.inscripcionPreviaMateriasService = inscripcionPreviaMateriasService;
	}

	public GrupoParticipanteService getGrupoParticipanteService() {
		return grupoParticipanteService;
	}

	public void setGrupoParticipanteService(GrupoParticipanteService grupoParticipanteService) {
		this.grupoParticipanteService = grupoParticipanteService;
	}

	public AsistenteInscripcionService getAsistenteInscripcionService() {
		return asistenteInscripcionService;
	}

	public void setAsistenteInscripcionService(AsistenteInscripcionService asistenteInscripcionService) {
		this.asistenteInscripcionService = asistenteInscripcionService;
	}

	public TrayectoriaAcademicaContextoBean getTrayectoriaAcademicaContextoBean() {
		return trayectoriaAcademicaContextoBean;
	}

	public void setTrayectoriaAcademicaContextoBean(TrayectoriaAcademicaContextoBean trayectoriaAcademicaContextoBean) {
		this.trayectoriaAcademicaContextoBean = trayectoriaAcademicaContextoBean;
	}

	public MallaCurricularV2Facade getMallaCurricularV2Facade() {
		return mallaCurricularV2Facade;
	}

	public void setMallaCurricularV2Facade(MallaCurricularV2Facade mallaCurricularV2Facade) {
		this.mallaCurricularV2Facade = mallaCurricularV2Facade;
	}

	public static class SemestreTablaDTO {
		private int numero;
		private String titulo;
		private List<ProgramaTablaDTO> filas;

		public SemestreTablaDTO(int numero, String titulo) {
			this.numero = numero;
			this.titulo = titulo;
			this.filas = new ArrayList<>();
		}

		public int getNumero() {
			return numero;
		}

		public String getTitulo() {
			return titulo;
		}

		public List<ProgramaTablaDTO> getFilas() {
			return filas;
		}
	}

	public static class ProgramaTablaDTO {
		private int bloque;
		private String asignatura;
		private String clave;
		private Integer creditos;
		private String estatus;
		private String calificacion;
		private String estatusCss;
		private String estatusIconClass;
		private String estatusColor;
		private boolean seriada;
		private String dependenciaTooltip;
		private String tipoBorderColor;

		public int getBloque() {
			return bloque;
		}

		public void setBloque(int bloque) {
			this.bloque = bloque;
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

		public Integer getCreditos() {
			return creditos;
		}

		public void setCreditos(Integer creditos) {
			this.creditos = creditos;
		}

		public String getEstatus() {
			return estatus;
		}

		public void setEstatus(String estatus) {
			this.estatus = estatus;
		}

		public String getCalificacion() {
			return calificacion;
		}

		public void setCalificacion(String calificacion) {
			this.calificacion = calificacion;
		}

		public String getEstatusCss() {
			return estatusCss;
		}

		public void setEstatusCss(String estatusCss) {
			this.estatusCss = estatusCss;
		}

		public String getEstatusIconClass() {
			return estatusIconClass;
		}

		public void setEstatusIconClass(String estatusIconClass) {
			this.estatusIconClass = estatusIconClass;
		}

		public boolean isSeriada() {
			return seriada;
		}

		public void setSeriada(boolean seriada) {
			this.seriada = seriada;
		}

		public String getDependenciaTooltip() {
			return dependenciaTooltip;
		}

		public void setDependenciaTooltip(String dependenciaTooltip) {
			this.dependenciaTooltip = dependenciaTooltip;
		}

		public String getTipoBorderColor() {
			return tipoBorderColor;
		}

		public void setTipoBorderColor(String tipoBorderColor) {
			this.tipoBorderColor = tipoBorderColor;
		}

		public String getEstatusColor() {
			return estatusColor;
		}

		public void setEstatusColor(String estatusColor) {
			this.estatusColor = estatusColor;
		}
	}
}
