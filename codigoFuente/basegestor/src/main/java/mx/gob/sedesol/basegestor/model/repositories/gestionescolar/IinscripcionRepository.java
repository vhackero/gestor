package mx.gob.sedesol.basegestor.model.repositories.gestionescolar;

import java.util.Date;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionOmisionReinscripcionDTO;
import java.util.List;
import java.util.Optional;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AprobacionAsignaturasPorSemestreDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.CreditosTotalesPlanDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionElectivaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.CupoOptativaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionCargaNuevoIngresoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionCargaIrregularDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionCargaRegularDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ReglaInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoInscripcionEstudianteDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionBajasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionInsertDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasInsDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasReprobadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasCursadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MallaAlumnoProgramaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.LimitesCargaAcademicaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.IntentosAsignaturasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.TrayectoriaPermanenciaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.PeriodoTrayectoriaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.IntentoAcreditacionUnidadV2DTO;

public interface IinscripcionRepository {
    mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionOportunidadesDTO obtenerConfiguracionOportunidades();
    void guardarConfiguracionOportunidades(mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionOportunidadesDTO d,Long usuario);
    List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.OportunidadesUnidadDTO> obtenerOportunidades(Long persona,Long plan,int limite);
    mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConclusionEstudiosDTO evaluarConclusionEstudios(Long persona, Long plan, Long convocatoria);
    List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ReglaInscripcionDTO> obtenerConfiguracionesConclusion();
    void guardarConfiguracionConclusion(mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ReglaInscripcionDTO configuracion, Long usuario);
    String obtenerEvidenciaEvaluacion(Long persona, Long plan, java.util.Date fecha);
    void registrarEvaluacion(Long persona, Long plan, Long proceso, String momento, String anterior, String resultado);

    boolean tieneObligatoriasPendientes(Long persona, Long plan);

    List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AdeudoOptativaDTO> obtenerAdeudosOptativasAdicionales(Long persona, Long plan);
    List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.HistorialOptativaInscripcionDTO> obtenerHistorialOptativasInscripcion(Long persona, Long plan);
    int obtenerOptativasRequeridasAcreditadas(Long persona, Long plan, Long convocatoria);
    long contarInscripcionesOptativa(Long persona, Long plan, Long programa);

    String[] obtenerConfiguracionBajasInscripcion();
    void guardarConfiguracionBajasInscripcion(String[] valores, Long idUsuario);


	List<InscripcionPersonaDTO> obtenerInscripcionPorPersona(String idPersona);

	List<InscripcionMateriasDTO> consultarMaterias(String id_plan);

	/** Consulta informativa de primera inscripción y calendario, sin mutación. */
	TrayectoriaPermanenciaDTO obtenerTrayectoriaPermanencia(Long idPersona, Long idPlan, Date fechaCorte);

	List<PeriodoTrayectoriaV2DTO> obtenerPeriodosTrayectoriaV2(Long idPersona, Long idPlan);

	/** Historial canónico por participación/UD/periodo; no infiere NP ni baja sin evidencia. */
	List<IntentoAcreditacionUnidadV2DTO> obtenerIntentosCurricularesV2(Long idPersona, Long idPlan);

	/** RN 6.1.5: impedimentos de avance activos (CAUSA|VIGENCIA|referencia); null si no se pudo consultar. */
	default List<String> obtenerImpedimentosAvanceV2(Long idPersona, Long idPlan) { return null; }

	Optional<LimitesCargaAcademicaDTO> obtenerLimitesCargaAcademicaPorPlan(Long idPlan);

	List<InscripcionMateriasCursadasDTO> consultarMateriasCursadas(String id_persona);

	List<InscripcionMateriasInsDTO> consultarMateriasInscritas(String idpersona, String plan);

	Long consultarNumeroEstructura(String id_plan_infopersona);

	List<IntentosAsignaturasDTO> consultarIntentosAsignaturas(String id_persona);

	Boolean consultarNuevoIngreso(String id_persona);

	List<InscripcionBajasDTO> consultarBajas(String id_persona);

	List<InscripcionMateriasDTO> consultarMateriasPorConvocatoria(String id_plan, String id_convocatoria,
			String id_convocatoria2);

	void insertarRegistro(InscripcionInsertDTO dto);

	int activarInscripcionesInterbloquePorActa(Integer idGrupo);

	List<InscripcionMateriasDTO> obtenerMateriasPorPeriodoInscripcion(Long idPlan, Date fechaActual,
			Long idConvocatoria);

	/**
	 * Oferta de referencia del primer proceso posterior publicado para el plan y
	 * convocatoria. Se usa durante cursamiento; no habilita una inscripción.
	 */
	List<InscripcionMateriasDTO> obtenerMateriasPorSiguientePeriodoInscripcion(Long idPlan, Date fechaActual,
			Long idConvocatoria);

	List<InscripcionMateriasDTO> obtenerMateriasElectivasDeOtrosPlanes(Long idPlanActual, Date fechaActual,
			Long idConvocatoria, String semestreCinco, String semestreSeis);

	Boolean esEstudianteRegular(Long idPersona, Long idPlan);

	/** Semestre pendiente de reincorporación por baja temporal contabilizable, o null. */
	Integer obtenerSemestreBajaTemporalPendiente(Long idPersona, Long idPlan);

	Boolean esEstudianteNuevoIngreso(Long idPersona, Long idPlan);

	Boolean tienePrimerSemestrePendiente(Long idPersona, Long idPlan);

	Boolean existeInscripcionPrevia(Long idPersona, Long idPlan, Long idConvocatoria, Date fechaActual);

	/** Serializa la finalización de inscripciones de una persona dentro de la transacción. */
	void bloquearPersonaParaInscripcion(Long idPersona);

	boolean personaActivaParaInscripcion(Long idPersona);
    ConfiguracionOmisionReinscripcionDTO obtenerConfiguracionOmisionReinscripcion();
    void guardarConfiguracionOmisionReinscripcion(ConfiguracionOmisionReinscripcionDTO configuracion, Long idUsuario);
    List<String> obtenerPeriodosSinReinscripcion(Long idPersona, Long idPlan, Date fechaActual);

    /** Periodos académicos activos: se consulta antes de evaluar omisiones en modo lectura. */
    List<String> obtenerPeriodosAcademicosVigentes(Date fechaActual);

	/** Incluye cualquier materia del proceso, incluso electivas de otro plan. */
	Boolean existeInscripcionEnProceso(Long idPersona, Long idProcesoInscripcion);


	List<InscripcionMateriasCursadasDTO> obtenerMateriasCursadas(Long idPersona);

	List<InscripcionMateriasReprobadasDTO> obtenerMateriasCursadasReprobadas(Long idPersona, Long idPlan);

	List<InscripcionBajasDTO> obtenerBajasDeMateriasSolicitadas(Long idPersona);

	Optional<CreditosTotalesPlanDTO> obtenerCreditosTotalesPorPlan(Long idPlan);

	void guardarCreditosTotalesPorPlan(Long idPlan, Long totalCreditos);

	void actualizarCreditosTotalesPorPlan(Long idPlan, Long totalCreditos);

	Optional<EstadoInscripcionEstudianteDTO> obtenerEstadoInscripcionEstudiante(Long idPersona,
			Long idProcesoInscripcion);

	Optional<EstadoInscripcionEstudianteDTO> obtenerEstadoInscripcionEstudiante(Long idPersona,
			Long idProcesoInscripcion, Long idPlan);

	Boolean procesoVigenteParaInscripcion(Long proceso, Long plan, Long convocatoria, Date fecha, boolean bloquear);
	
	List<AprobacionAsignaturasPorSemestreDTO> obtenerAprobacionAsignaturasPorSemestre(Long idPlan, Long idPersona);

	List<MallaAlumnoProgramaDTO> obtenerProgramasMallaAlumno(Long idPersona, Long idPlan);

	List<ConfiguracionElectivaDTO> obtenerProcesosActivosConfiguracionElectivas();

	List<ConfiguracionElectivaDTO> obtenerAsignaturasConfiguracionElectivas(Long idProcesoInscripcion);

	void guardarConfiguracionElectiva(ConfiguracionElectivaDTO configuracion);

	boolean tieneCupoElectiva(Long idProcesoInscripcion, Long idPrograma);

    boolean controlaCupoOptativas(Long proceso);

    List<CupoOptativaDTO> obtenerCuposOptativas(Long proceso);

    void guardarCuposOptativas(Long proceso, boolean activo, List<CupoOptativaDTO> cupos);

    void validarCupoOptativaParaGuardar(InscripcionInsertDTO inscripcion);

	List<ReglaInscripcionDTO> obtenerReglasInscripcion();

	boolean reglaInscripcionActiva(String clave);

	void guardarReglaInscripcion(ReglaInscripcionDTO regla, Long idUsuario);

	List<ConfiguracionCargaNuevoIngresoDTO> obtenerConfiguracionesCargaNuevoIngreso();

	ConfiguracionCargaNuevoIngresoDTO obtenerConfiguracionGeneralCargaNuevoIngreso();

	List<ConfiguracionCargaNuevoIngresoDTO> obtenerPlanesDisponiblesCargaNuevoIngreso();

	ConfiguracionCargaNuevoIngresoDTO obtenerConfiguracionCargaNuevoIngreso(Long idPlan, Long idPersona);

	void guardarConfiguracionCargaNuevoIngreso(ConfiguracionCargaNuevoIngresoDTO configuracion, Long idUsuario);

	void guardarConfiguracionGeneralCargaNuevoIngreso(ConfiguracionCargaNuevoIngresoDTO configuracion, Long idUsuario);

	void eliminarConfiguracionCargaNuevoIngreso(ConfiguracionCargaNuevoIngresoDTO configuracion);

	ConfiguracionCargaRegularDTO obtenerConfiguracionGeneralCargaRegular();

	List<ConfiguracionCargaRegularDTO> obtenerConfiguracionesCargaRegular();

	List<ConfiguracionCargaRegularDTO> obtenerPlanesDisponiblesCargaRegular();

	ConfiguracionCargaRegularDTO obtenerConfiguracionCargaRegular(Long idPlan);

	void guardarConfiguracionGeneralCargaRegular(ConfiguracionCargaRegularDTO configuracion, Long idUsuario);

	void guardarConfiguracionCargaRegular(ConfiguracionCargaRegularDTO configuracion, Long idUsuario);

	void eliminarConfiguracionCargaRegular(ConfiguracionCargaRegularDTO configuracion);

	ConfiguracionCargaIrregularDTO obtenerConfiguracionGeneralCargaIrregular();

	List<ConfiguracionCargaIrregularDTO> obtenerConfiguracionesCargaIrregular();

	List<ConfiguracionCargaIrregularDTO> obtenerPlanesDisponiblesCargaIrregular();

	ConfiguracionCargaIrregularDTO obtenerConfiguracionCargaIrregular(Long idPlan);

	void guardarConfiguracionGeneralCargaIrregular(ConfiguracionCargaIrregularDTO configuracion, Long idUsuario);

	void guardarConfiguracionCargaIrregular(ConfiguracionCargaIrregularDTO configuracion, Long idUsuario);

	void eliminarConfiguracionCargaIrregular(ConfiguracionCargaIrregularDTO configuracion);

	ConfiguracionCargaRegularDTO obtenerConfiguracionRestriccionesAcademicasGenerales();

	int obtenerOptativasRequeridasParaCargaMinima(Long idPlan);

	void guardarConfiguracionRestriccionesAcademicasGenerales(ConfiguracionCargaRegularDTO configuracion,
			Long idUsuario);

}
