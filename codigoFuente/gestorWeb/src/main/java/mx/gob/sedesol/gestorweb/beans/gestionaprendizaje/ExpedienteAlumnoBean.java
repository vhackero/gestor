package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import mx.gob.sedesol.gestorweb.commons.utils.IdentidadCurricularV2Util;
import mx.gob.sedesol.gestorweb.sistema.SistemaBean;

import org.apache.log4j.Logger;
import org.primefaces.context.RequestContext;
import org.primefaces.model.StreamedContent;

import mx.gob.sedesol.basegestor.commons.constantes.ConstantesGestor;
import mx.gob.sedesol.basegestor.commons.dto.admin.PersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.admin.PlantillaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestion.aprendizaje.EventoConstanciaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.HistorialAcademicoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.utils.DateUtils;
import mx.gob.sedesol.basegestor.commons.utils.ColumnasHistorial;
import mx.gob.sedesol.basegestor.commons.utils.InscripcionException;
import mx.gob.sedesol.basegestor.commons.utils.ObjectUtils;
import mx.gob.sedesol.basegestor.commons.utils.TipoDocumentoEnum;
import mx.gob.sedesol.basegestor.commons.utils.TipoServicioEnum;
import mx.gob.sedesol.basegestor.service.ParametroSistemaService;
import mx.gob.sedesol.basegestor.service.admin.PlantillaService;
import mx.gob.sedesol.basegestor.service.gestionescolar.AsistenteInscripcionService;
import mx.gob.sedesol.basegestor.service.gestionescolar.GrupoParticipanteService;
import mx.gob.sedesol.gestorweb.beans.acceso.BaseBean;
import mx.gob.sedesol.gestorweb.beans.administracion.BitacoraBean;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview.ConstanciasBean;
import mx.gob.sedesol.gestorweb.commons.constantes.ConstantesGestorWeb;
import mx.gob.sedesol.gestorweb.commons.dto.ReporteConfig;
import mx.gob.sedesol.gestorweb.commons.utils.ReporteUtil;
import mx.gob.sedesol.gestorweb.commons.utils.HistorialAcademicoReporte;
import net.sf.jasperreports.engine.data.JRBeanArrayDataSource;

@SessionScoped
@ManagedBean
public class ExpedienteAlumnoBean extends BaseBean {

	private static final long serialVersionUID = 1L;
	private static final Logger log = Logger.getLogger(ExpedienteAlumnoBean.class);

	@ManagedProperty(value = "#{grupoParticipanteService}")
	private GrupoParticipanteService grupoParticipanteService;

	@ManagedProperty(value = "#{sistema}")
	private SistemaBean sistema;

	public SistemaBean getSistema() { return sistema; }
	public void setSistema(SistemaBean sistema) { this.sistema = sistema; }

	@ManagedProperty(value = "#{parametroSistemaService}")
	private ParametroSistemaService parametrosSistemaService;

	@ManagedProperty(value = "#{plantillaService}")
	private PlantillaService plantillaService;

	@ManagedProperty("#{bitacoraBean}")
	private BitacoraBean bitacoraBean;
	
	@ManagedProperty("#{constanciasBean}")
	ConstanciasBean constanciasBean;

	@ManagedProperty("#{trayectoriaAcademicaContextoBean}")
	private TrayectoriaAcademicaContextoBean trayectoriaAcademicaContextoBean;

	@ManagedProperty(value = "#{asistenteInscripcionServiceImpl}")
	private AsistenteInscripcionService asistenteInscripcionService;

	
	public ConstanciasBean getConstanciasBean() {
		return constanciasBean;
	}

	public void setConstanciasBean(ConstanciasBean constanciasBean) {
		this.constanciasBean = constanciasBean;
	}

	public TrayectoriaAcademicaContextoBean getTrayectoriaAcademicaContextoBean() {
		return trayectoriaAcademicaContextoBean;
	}

	public void setTrayectoriaAcademicaContextoBean(TrayectoriaAcademicaContextoBean trayectoriaAcademicaContextoBean) {
		this.trayectoriaAcademicaContextoBean = trayectoriaAcademicaContextoBean;
	}

	private List<EventoConstanciaDTO> eventos;
	private PersonaDTO personaDTO;

	private EventoConstanciaDTO eventoSeleccionado;

	private StreamedContent constanciaPDF;
	
	// ITTIVA
	private HistorialAcademicoDTO historial;	
	private List<EventoConstanciaDTO> listaEventos;
	private StreamedContent reportePDF;

	/** Resumen de consulta para orientación; no crea casos ni movimientos. */
	private ResultadoEvaluacionCurricularV2DTO resumenOrientacionCurricularV2;
	/** Contexto de la misma consulta V2; aporta la identidad y oferta de cada UD del plan. */
	private AsistenteInscripcionContextoDTO contextoOrientacionCurricularV2;
	private String errorResumenOrientacionCurricularV2;
	/** Persona cuya situación (historial y resumen V2) quedó cargada en la sesión. */
	private Long idPersonaSituacionCargada;

	public ExpedienteAlumnoBean() {
		personaDTO = new PersonaDTO();
		eventos = new ArrayList<>();
	}

	@PostConstruct
	public void init() {

	}

	public void generarConstancia() {

		String rutaFondoConstancia = FacesContext.getCurrentInstance().getExternalContext().getRequestScheme() + "://"
				+ FacesContext.getCurrentInstance().getExternalContext().getRequestServerName() + ":"
				+ FacesContext.getCurrentInstance().getExternalContext().getRequestServerPort()
				+ parametrosSistemaService.obtenerParametro(ConstantesGestor.PARAMETRO_RUTA_UNDERTOW)
				+ parametrosSistemaService.obtenerParametro(ConstantesGestor.PARAMETRO_RUTA_IMAGENES_DOCUMENTOS);

		constanciaPDF = null;
		ReporteConfig reporteConfig = new ReporteConfig();
		reporteConfig.setDatos(null);
		reporteConfig.setNombreReporte("Constancia");
		PlantillaDTO plantilla;
		if (eventoSeleccionado.getTipoConstancia().intValue() == 1) {
			plantilla = plantillaService.obtenerPlantillaPorTipoDocumento(TipoDocumentoEnum.CONSTANCIA_ACREDITACION);
			reporteConfig.setPathJasper("/resources/jasperReport/gestionAprendizaje/constanciaAcreditacion.jasper");
		} else {
			plantilla = plantillaService.obtenerPlantillaPorTipoDocumento(TipoDocumentoEnum.CONSTANCIA_PARTICIPACION);
			reporteConfig.setPathJasper("/resources/jasperReport/gestionAprendizaje/constanciaParticipacion.jasper");
		}

		if (ObjectUtils.isNotNull(plantilla)) {
			String parrafo1 = insertaVariablesEnParrafo(plantilla.getParrafo1());
			String parrafo2 = insertaVariablesEnParrafo(plantilla.getParrafo2());
			String parrafo3 = insertaVariablesEnParrafo(plantilla.getParrafo3());

			reporteConfig.setTipoReporte(ReporteUtil.REPORTE_PDF);
			HashMap<String, Object> params = new HashMap<>();

			params.put("P_NOMBRE_ACREDITADO", eventoSeleccionado.getNombreAcreditado().toUpperCase());
			params.put("P_NOMBRE_PROGRAMA", eventoSeleccionado.getNombreEc().toUpperCase());
			params.put("P_PARRAFO1", parrafo1);
			params.put("P_PARRAFO2", parrafo2);
			params.put("P_PARRAFO3", parrafo3);
			params.put("P_DIRECTOR_GRAL", eventoSeleccionado.getDirectorGral());

			params.put("P_IMAGEN", rutaFondoConstancia + plantilla.getImagenFondo());

			reporteConfig.setParametros(params);
			constanciaPDF = ReporteUtil.getStreamedContentOfBytes(ReporteUtil.generar(reporteConfig), "application/pdf",
					"Constancia");
			RequestContext.getCurrentInstance().execute("PF('modalConstancia').show()");
			RequestContext.getCurrentInstance().update("constancia");
			bitacoraBean.guardarBitacora(idPersonaEnSesion(), "VER_CON_ALM", String.valueOf(personaDTO.getIdPersona()),
					requestActual(), TipoServicioEnum.LOCAL);
		} else {
			agregarMsgInfo("No hay una plantilla predefinida para la constancia.", null);
		}

	}

	public String navegaExpedienteAlumno() {
		Long id = personaDTO.getIdPersona();
		prepararContextoConsultaGestor();
		
		log.info("id persona xxx : " + id);
		
		listaEventos = new ArrayList<>();
		listaEventos = constanciasBean.getEventosAdmin(id);
		
		historial = new HistorialAcademicoDTO();		
		historial = constanciasBean.getHistorialAdmin(id);
		cargarResumenOrientacionCurricularV2();
		idPersonaSituacionCargada = id;
				
		return ConstantesGestorWeb.NAVEGA_CONSTANCIAS_ADMIN;
		
		// funcionalidad anterior
//		eventos = grupoParticipanteService.getParticipanteByActaCerradaYconstancia(personaDTO.getIdPersona());
//		bitacoraBean.guardarBitacora(idPersonaEnSesion(), "VER_EXP_ALM", String.valueOf(personaDTO.getIdPersona()),
//				requestActual(), TipoServicioEnum.LOCAL);

		//return ConstantesGestorWeb.NAVEGA_EXPEDIENTE_ALUMNO;
		
	}

	private void prepararContextoConsultaGestor() {
		trayectoriaAcademicaContextoBean.configurarConsultaGestor(personaDTO);
	}

	public void prepararHubEstudianteGestor(PersonaDTO persona) {
		if (persona == null || persona.getIdPersona() == null) {
			return;
		}
		this.personaDTO = persona;
		prepararContextoConsultaGestor();
		// D1: abrir el expediente no genera ni lee una ficha académica histórica.
		Long id = persona.getIdPersona();
		listaEventos = constanciasBean.getEventosAdmin(id);
		historial = constanciasBean.getHistorialAdmin(id);
		cargarResumenOrientacionCurricularV2();
		idPersonaSituacionCargada = id;
	}

	/**
	 * El Hub también se abre por GET con «Volver a situación del estudiante»
	 * desde el Mapa o el Asistente, que se abren desde la búsqueda sin cargar
	 * el historial ni el resumen V2. Si la sesión no tiene la situación de la
	 * persona vigente (o tiene la de otra persona), se carga al renderizar.
	 */
	public void asegurarSituacionEstudianteCargada() {
		FacesContext faces = FacesContext.getCurrentInstance();
		if (faces != null && faces.isPostback()) {
			return;
		}
		if (personaDTO == null || personaDTO.getIdPersona() == null) {
			return;
		}
		if (personaDTO.getIdPersona().equals(idPersonaSituacionCargada) && historial != null) {
			return;
		}
		prepararHubEstudianteGestor(personaDTO);
	}

	/**
	 * Consulta el mismo resultado en sombra que consume el asistente curricular.
	 * El Hub sólo lo presenta como apoyo rápido para el gestor: no crea tickets,
	 * evidencias, inscripciones ni cambios al expediente.
	 */
	public void cargarResumenOrientacionCurricularV2() {
		resumenOrientacionCurricularV2 = null;
		contextoOrientacionCurricularV2 = null;
		errorResumenOrientacionCurricularV2 = null;
		if (personaDTO == null || personaDTO.getIdPersona() == null || asistenteInscripcionService == null) {
			errorResumenOrientacionCurricularV2 = "No fue posible obtener el contexto curricular del estudiante.";
			return;
		}
		try {
			try {
				contextoOrientacionCurricularV2 = asistenteInscripcionService
						.obtenerContextoAsistido(personaDTO.getIdPersona());
			} catch (InscripcionException e) {
				// El agregado V2 conserva utilidad aunque el detalle del mapa no esté disponible.
				log.warn("No fue posible cargar el mapa para desglosar UD no disponibles.", e);
			}
			resumenOrientacionCurricularV2 = asistenteInscripcionService
					.obtenerEvaluacionCurricularSombra(personaDTO.getIdPersona());
			if (resumenOrientacionCurricularV2 == null) {
				errorResumenOrientacionCurricularV2 = "No fue posible obtener la evaluación curricular disponible.";
			}
		} catch (InscripcionException e) {
			log.warn("No fue posible cargar el resumen curricular V2 para orientación del gestor.", e);
			errorResumenOrientacionCurricularV2 = "No fue posible obtener la evaluación curricular disponible.";
		}
	}

	public boolean isResumenOrientacionCurricularV2Disponible() {
		return resumenOrientacionCurricularV2 != null;
	}

	public ResultadoEvaluacionCurricularV2DTO getResumenOrientacionCurricularV2() {
		return resumenOrientacionCurricularV2;
	}

	/** La ficha de historial usa el mismo avance V2 que Mapa y Asistente. */
	public Number getCreditosResumenHistorialV2() {
		return resumenOrientacionCurricularV2 == null || resumenOrientacionCurricularV2.getCreditosAcreditados() == null
				? Integer.valueOf(0) : resumenOrientacionCurricularV2.getCreditosAcreditados();
	}

	public Number getTotalCreditosResumenHistorialV2() {
		return resumenOrientacionCurricularV2 != null && resumenOrientacionCurricularV2.getCreditosTotalesPlan() != null
				? resumenOrientacionCurricularV2.getCreditosTotalesPlan() : null;
	}

	public Number getAprobadasResumenHistorialV2() {
		return resumenOrientacionCurricularV2 == null || resumenOrientacionCurricularV2.getUnidadesAcreditadas() == null
				? Integer.valueOf(0) : resumenOrientacionCurricularV2.getUnidadesAcreditadas();
	}

	/** Bloque 14, 3.4: resultados reprobatorios históricos (incluye los ya regularizados). */
	public Number getReprobacionesHistoricasResumenHistorialV2() {
		return resumenOrientacionCurricularV2 == null
				|| resumenOrientacionCurricularV2.getResultadosReprobatoriosInformativos() == null
				? Integer.valueOf(0) : resumenOrientacionCurricularV2.getResultadosReprobatoriosInformativos();
	}

	public Number getReprobadasResumenHistorialV2() {
		return resumenOrientacionCurricularV2 == null || resumenOrientacionCurricularV2.getAdeudosVigentes() == null
				? Integer.valueOf(0) : resumenOrientacionCurricularV2.getAdeudosVigentes();
	}

	public Number getTotalUnidadesResumenHistorialV2() {
		return resumenOrientacionCurricularV2 == null || resumenOrientacionCurricularV2.getTotalUnidadesPlan() == null
				? Integer.valueOf(0) : resumenOrientacionCurricularV2.getTotalUnidadesPlan();
	}

	public String getErrorResumenOrientacionCurricularV2() {
		return errorResumenOrientacionCurricularV2;
	}

	public String getSituacionOrientacionCurricularV2() {
		String situacion = resumenOrientacionCurricularV2 == null
				? null : resumenOrientacionCurricularV2.getSituacionAcademicaCalculada();
		if (ObjectUtils.isNullOrEmpty(situacion) && resumenOrientacionCurricularV2 != null) {
			situacion = resumenOrientacionCurricularV2.getSituacionAcademica();
		}
		if ("REGULAR".equalsIgnoreCase(situacion)) return "Regular";
		if ("IRREGULAR".equalsIgnoreCase(situacion)) return "Irregular";
		return ObjectUtils.isNullOrEmpty(situacion) ? "Por confirmar" : situacion;
	}

	public String getCargaMaximaOrientacionCurricularV2() {
		Integer carga = resumenOrientacionCurricularV2 == null
				? null : resumenOrientacionCurricularV2.getCargaMaximaFuturaSombra();
		return carga == null ? "Por determinar" : carga + " UD";
	}

	/**
	 * Resumen académico del Hub. Con resultado V2 (fuente única) muestra UD
	 * acreditadas contra el total del plan; sin V2 conserva las UD cursadas.
	 */
	public String getUnidadesResumenHub() {
		if (isResumenOrientacionCurricularV2Disponible()) {
			return getAprobadasResumenHistorialV2() + " de " + getTotalUnidadesResumenHistorialV2();
		}
		return String.valueOf(getTotalUnidadesDidacticasTrayectoria());
	}

	/** UD distintas por clave del plan: la misma UD publicada en B1 y B2 cuenta una vez. */
	public int getUnidadesPrioritariasOrientacionCurricularV2() {
		return IdentidadCurricularV2Util.prioritariasPorClave(resumenOrientacionCurricularV2).size();
	}

	/**
	 * Puntos para orientar: cada viñeta es condicional y se construye con las
	 * decisiones V2 del estudiante consultado.
	 */
	public List<String> getTemasOrientacionCurricularV2() {
		LinkedHashSet<String> temas = new LinkedHashSet<String>();
		if (resumenOrientacionCurricularV2 == null) return new ArrayList<String>(temas);
		boolean aplicaRn64 = resumenOrientacionCurricularV2.getAdeudosVigentes() != null
				&& resumenOrientacionCurricularV2.getAdeudosVigentes().intValue() >= 4;
		if (aplicaRn64) {
			temas.add("Con " + resumenOrientacionCurricularV2.getAdeudosVigentes()
					+ " UD reprobadas, el estudiante solo puede inscribir UD de regularización: reprobadas, pendientes por baja"
					+ " y obligatorias de semestres anteriores (RN 6.4).");
		}
		boolean haySeriacionBloqueante = hayBloqueoPorSeriacionV2();
		for (CodigoMotivoCurricularV2 motivo : resumenOrientacionCurricularV2.getRestricciones()) {
			if ((motivo == CodigoMotivoCurricularV2.SERIACION_DIRECTA || motivo == CodigoMotivoCurricularV2.SERIACION_INDIRECTA)
					&& !haySeriacionBloqueante) continue;
			if (aplicaRn64 && (motivo == CodigoMotivoCurricularV2.REZAGO_SEVERO
					|| motivo == CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION)) continue;
			String etiqueta = etiquetaMotivoOrientacionCurricularV2(motivo);
			if (!ObjectUtils.isNullOrEmpty(etiqueta)) temas.add(etiqueta);
		}
		List<String> prioritarias = IdentidadCurricularV2Util.prioritariasPorClave(resumenOrientacionCurricularV2);
		if (!prioritarias.isEmpty()) {
			temas.add("Orienta al estudiante para atender primero " + (prioritarias.size() == 1
					? "la UD prioritaria de regularización o recuperación: "
					: "las " + prioritarias.size() + " UD prioritarias de regularización o recuperación: ")
					+ IdentidadCurricularV2Util.unir(prioritarias) + ".");
		}
		if (resumenOrientacionCurricularV2.getAdeudosEnRevision() != null
				&& resumenOrientacionCurricularV2.getAdeudosEnRevision().intValue() > 0) {
			temas.add("Información curricular pendiente de confirmar");
		}
		return new ArrayList<String>(temas);
	}

	/** Mismo conteo que el Asistente: UD del periodo bloqueadas por seriación (IdentidadCurricularV2Util). */
	private boolean hayBloqueoPorSeriacionV2() {
		return !IdentidadCurricularV2Util.bloqueadasPorSeriacion(resumenOrientacionCurricularV2).isEmpty();
	}

	private String etiquetaMotivoOrientacionCurricularV2(CodigoMotivoCurricularV2 motivo) {
		if (motivo == null) return null;
		switch (motivo) {
		case REPROBACION_ACUMULADA:
			return "Explica que las UD con adeudo deben regularizarse antes de priorizar nuevas opciones de avance.";
		case PENDIENTE_NO_CURSADA:
		case RUTA_REGULARIZACION_NUNCA_INSCRITA:
			return "Revisa las UD pendientes de cursar y confirma con el estudiante cuándo podrá incorporarlas a su carga.";
		case BAJA_PARCIAL:
			return "Distingue las UD pendientes por baja autorizada de las reprobadas y revisa su recuperación con la oferta disponible.";
		case BAJA_TEMPORAL:
			return "Revisa el antecedente de baja temporal y confirma que la trayectoria posterior esté actualizada antes de orientar la reinscripción.";
		case SERIACION_DIRECTA:
		case SERIACION_INDIRECTA:
			return "Verifica la UD antecedente: las unidades subsecuentes podrán cursarse cuando se cubra el requisito de seriación aplicable.";
		case LIMITE_INTENTOS:
		case LIMITE_SUPERADO_HISTORIAL_PREVIO:
			return "Confirma las oportunidades registradas de la UD antes de sugerir una nueva inscripción o canalizar orientación institucional.";
		case SIN_OFERTA:
			return "La UD requerida no tiene oferta confirmada para este periodo; orienta sobre las alternativas disponibles sin prometer cupo.";
		case REZAGO_SEVERO:
		case REZAGO_SEVERO_SOLO_REGULARIZACION:
			return "Prioriza las UD pendientes de regularización; la carga de avance debe revisarse después de atender esos adeudos.";
		case INACTIVIDAD:
			return "Revisa los periodos sin reinscripción y orienta al estudiante sobre la actualización requerida para retomar su trayectoria.";
		case MEDIDA_ADMINISTRATIVA_VIGENTE:
			return "Existe una condición administrativa vigente. Confirma su alcance con la instancia responsable antes de orientar una inscripción.";
		case MEDIDA_ADMINISTRATIVA_SIN_VIGENCIA:
			return "Hay información administrativa que requiere confirmación institucional antes de definir la orientación de inscripción.";
		case DATOS_INSUFICIENTES:
		case NO_DETERMINADO:
		case PENDIENTE_CONCILIACION:
		case OPORTUNIDADES_EN_REVISION:
		case NP_SIN_BAJA_REQUIERE_REVISION:
		case EXTRAORDINARIO_HISTORICO_REQUIERE_REVISION:
		case UMBRAL_64_EN_REVISION:
			return "Hay información curricular pendiente de confirmar; evita presentar una recomendación definitiva hasta contar con el dato faltante.";
		default: return "Revisa esta condición curricular en el Asistente antes de dar una orientación definitiva.";
		}
	}


	public String navegaHubTrayectoriaEstudiante() {
		prepararHubEstudianteGestor(personaDTO);
		return ConstantesGestorWeb.NAVEGA_HUB_TRAYECTORIA_ESTUDIANTE;
	}

	public String navegaMallaCurricularAlumno() {
		trayectoriaAcademicaContextoBean.limpiarContextoAsistente();
		prepararContextoConsultaGestor();
		return ConstantesGestorWeb.NAVEGA_MALLA_CURRICULAR_ALUMNO;
	}

	public String navegaAsistenteCurricular() {
		trayectoriaAcademicaContextoBean.configurarContextoAsistenteDesdeHistorial();
		prepararContextoConsultaGestor();
		return ConstantesGestorWeb.NAVEGA_TABLA_CURRICULAR_ASISTIDA;
	}
	private String valorNumerico(Number valor) {
		if (valor == null) return "0.00";
		if (valor instanceof BigDecimal) {
			return ((BigDecimal) valor).setScale(2, RoundingMode.HALF_UP).toPlainString();
		}
		return valor.toString();
	}

	public void generarReporte() {
		reportePDF = null;

		HashMap<String, Object> params = new HashMap<>();
		
		
		//Parametros de Encabezado
		
		String LOGO_UNADM = "/resources/jasperReport/LOGO_EDU_UNADM.png";
		InputStream strmLOGO_UNADM = FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream(LOGO_UNADM);
		String LOGO_SEP = "/resources/jasperReport/LOGO_SEP.png";
		InputStream strmLOGO_SEP = FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream(LOGO_SEP);

		log.info("Nombre:"+historial.getNombre());
		log.info("Matri:"+historial.getMatricula());
		log.info("ClaveInst:"+historial.getClaveInst());
		log.info("Proga:"+historial.getProgramaEducativo());
		log.info("Clave:"+historial.getClave());
		log.info("Total Cred;"+historial.getTotalCreditos());
		log.info("Nivel:"+historial.getNivel());
		log.info("Promedio:"+historial.getPromedio());
		log.info("Credi:"+historial.getCreditos());
		log.info("Aprob: "+historial.getAprobadas());
		log.info("Reprob: "+historial.getReprobadas());
		log.info("NoPresen: "+historial.getNopresentadas());
		log.info("Total: "+historial.getTotal());
		log.info("Fecha: "+historial.getFechaConsulta());

		params.put("LOGO_UNADM",strmLOGO_UNADM);
		params.put("LOGO_SEP",strmLOGO_SEP);
		params.put("NOMBRE", historial.getNombre());
		params.put("MATRICULA",historial.getMatricula());
		params.put("CLAVE_INSTITUCION",historial.getClaveInst());
		params.put("PROG_EDUCATIVO",historial.getProgramaEducativo());
		params.put("CLAVE", historial.getClave());
		params.put("NIVEL", historial.getNivel());
		params.put("HISTORIAL_PROMEDIO", valorNumerico(historial.getPromedio()));
		params.put("CREDITOS", historial.getCreditos().intValue());
		params.put("TOTAL_CREDITOS", historial.getTotalCreditos() != null
				? historial.getTotalCreditos().toString() : "-");
		params.put("HISTORIAL_APROBADAS", valorNumerico(historial.getAprobadas()));
		params.put("HISTORIAL_REPROBADAS", valorNumerico(historial.getReprobadas()));
		params.put("HISTORIAL_NO_PRESENTADAS", valorNumerico(historial.getNopresentadas()));
		params.put("FECHA_CONSULTA", historial.getFechaConsulta());
		params.put("NOMBRE_ESTRUCTURA", historial.getNombreEstructura());
		
		
		//Parametros de datos
		JRBeanArrayDataSource dsHistorial = new JRBeanArrayDataSource(listaEventos.toArray());
		params.put("dsHistorial", dsHistorial);
		
		try (InputStream plantilla = FacesContext.getCurrentInstance().getExternalContext()
				.getResourceAsStream("/resources/jasperReport/gestionAprendizaje/expediente_academico.jrxml")) {
			List<ColumnasHistorial> columnas = ColumnasHistorial.leer(
					parametrosSistemaService.obtenerParametro(ColumnasHistorial.PARAMETRO));
			setReportePDF(ReporteUtil.getStreamedContentOfBytes(
					HistorialAcademicoReporte.generar(plantilla, params, columnas, sistema.getCabecerasHistorial()), "application/pdf",
					historial.getMatricula() + "_Historial_academico_" + System.currentTimeMillis()));
		} catch (Exception e) {
			log.error("No fue posible generar el historial académico del estudiante consultado.", e);
			agregarMsgError("No fue posible generar el historial académico.", null);
			return;
		}
		RequestContext.getCurrentInstance().update("reporte");

		bitacoraBean.guardarBitacora(idPersonaEnSesion(), "GEN_EXP_ACA_PDF", "", requestActual(),
				TipoServicioEnum.LOCAL);

	}
	
	public List<EventoConstanciaDTO> getListaEventos() {
		return listaEventos;
	}

	public int getTotalEventosTrayectoria() {
		return listaEventos != null ? listaEventos.size() : 0;
	}

	public BigDecimal getPromedioHistorialEscalaDiez() {
		if (historial == null || historial.getPromedio() == null) {
			return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}
		return historial.getPromedio().setScale(2, RoundingMode.HALF_UP);
	}

	public String getEstatusHistorialFormateado() {
		return ConstanciasBean.extraerEstatusAcademico(historial != null ? historial.getEstatus() : null);
	}

	public int getTotalUnidadesDidacticasTrayectoria() {
		if (historial != null && historial.getTotal() != null) {
			return historial.getTotal().intValue();
		}
		return listaEventos != null ? listaEventos.size() : 0;
	}

	public void setListaEventos(List<EventoConstanciaDTO> listaEventos) {
		this.listaEventos = listaEventos;
	}

	public HistorialAcademicoDTO getHistorial() {
		return historial;
	}

	public void setHistorial(HistorialAcademicoDTO historial) {
		this.historial = historial;
	}

	public String navegaExpedienteAlumno2(PersonaDTO persona) {
		
		personaDTO = persona;
		trayectoriaAcademicaContextoBean.configurarConsultaGestor(personaDTO);
		
		eventos = grupoParticipanteService.getParticipanteByActaCerradaYconstancia(personaDTO.getIdPersona());
		
		bitacoraBean.guardarBitacora(idPersonaEnSesion(), "VER_EXP_ALM", String.valueOf(personaDTO.getIdPersona()),
				requestActual(), TipoServicioEnum.LOCAL);
		
		return ConstantesGestorWeb.NAVEGA_EXPEDIENTE_ALUMNO;
		
	}

	public String cancelar() {
		return ConstantesGestorWeb.NAVEGA_BUSCAR_EXPEDIENTE_ALUMNO;
	}

	private String insertaVariablesEnParrafo(String parrafo) {
		String parrafoSalida = parrafo;
		parrafoSalida = parrafoSalida.replace("$_calificacion_", eventoSeleccionado.getCalificacion());
		parrafoSalida = parrafoSalida.replace("$_modalidad_", eventoSeleccionado.getModalidad());
		parrafoSalida = parrafoSalida.replace("$_lugar_", eventoSeleccionado.getDireccion());
		parrafoSalida = parrafoSalida.replace("$_fecha_",
				DateUtils.formatoFechaConstancia(eventoSeleccionado.getFecha()));
		parrafoSalida = parrafoSalida.replace("$_num_horas_", eventoSeleccionado.getDuracionHrs());
		return parrafoSalida;
	}

	public ParametroSistemaService getParametrosSistemaService() {
		return parametrosSistemaService;
	}

	public void setParametrosSistemaService(ParametroSistemaService parametrosSistemaService) {
		this.parametrosSistemaService = parametrosSistemaService;
	}

	public PlantillaService getPlantillaService() {
		return plantillaService;
	}

	public void setPlantillaService(PlantillaService plantillaService) {
		this.plantillaService = plantillaService;
	}

	/** JSF requiere el setter para inyectar la bitacora administrativa vigente. */
	public BitacoraBean getBitacoraBean() {
		return bitacoraBean;
	}

	public void setBitacoraBean(BitacoraBean bitacoraBean) {
		this.bitacoraBean = bitacoraBean;
	}

	public StreamedContent getConstanciaPDF() {
		return constanciaPDF;
	}

	public void setPlantillaPDF(StreamedContent constanciaPDF) {
		this.constanciaPDF = constanciaPDF;
	}

	/**
	 * @return the personaDTO
	 */
	public PersonaDTO getPersonaDTO() {
		return personaDTO;
	}

	/**
	 * @param personaDTO
	 *            the personaDTO to set
	 */
	public void setPersonaDTO(PersonaDTO personaDTO) {
		this.personaDTO = personaDTO;
	}

	/**
	 * @return the grupoParticipanteService
	 */
	public GrupoParticipanteService getGrupoParticipanteService() {
		return grupoParticipanteService;
	}

	/**
	 * @param grupoParticipanteService
	 *            the grupoParticipanteService to set
	 */
	public void setGrupoParticipanteService(GrupoParticipanteService grupoParticipanteService) {
		this.grupoParticipanteService = grupoParticipanteService;
	}

	public AsistenteInscripcionService getAsistenteInscripcionService() {
		return asistenteInscripcionService;
	}

	public void setAsistenteInscripcionService(AsistenteInscripcionService asistenteInscripcionService) {
		this.asistenteInscripcionService = asistenteInscripcionService;
	}

	public StreamedContent getReportePDF() {
		return reportePDF;
	}

	public void setReportePDF(StreamedContent reportePDF) {
		this.reportePDF = reportePDF;
	}

}
