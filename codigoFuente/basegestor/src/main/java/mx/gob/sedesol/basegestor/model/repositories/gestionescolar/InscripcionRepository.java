package mx.gob.sedesol.basegestor.model.repositories.gestionescolar;

import mx.gob.sedesol.basegestor.service.admin.TextoSistemaService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionOmisionReinscripcionDTO;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.Tuple;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import mx.gob.sedesol.basegestor.commons.constantes.ConstantesGestor;
import org.springframework.transaction.annotation.Transactional;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AprobacionAsignaturasPorSemestreDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.CreditosTotalesPlanDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionElectivaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.CupoOptativaDTO;
import mx.gob.sedesol.basegestor.commons.utils.CupoOptativaException;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionCargaNuevoIngresoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionCargaIrregularDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionCargaRegularDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoInscripcionEstudianteDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionBajasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionInsertDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasInsDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasReprobadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasCursadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.LimitesCargaAcademicaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MallaAlumnoProgramaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.IntentosAsignaturasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ReglaInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.TrayectoriaPermanenciaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.PeriodoTrayectoriaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.IntentoAcreditacionUnidadV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoIntentoAcreditacionV2;

@Repository
public class InscripcionRepository implements IinscripcionRepository {

	/**
	 * Recupera únicamente hechos históricos verificables. Las fechas sin un
	 * calendario académico se obtiene de los eventos del plan. Las ventanas de
	 * inscripción sólo validan la clave del periodo; no aportan sus fechas.
	 */
	@Override
	public TrayectoriaPermanenciaDTO obtenerTrayectoriaPermanencia(Long idPersona, Long idPlan, Date fechaCorte) {
		TrayectoriaPermanenciaDTO resultado = new TrayectoriaPermanenciaDTO();
		resultado.setFechaCorte(fechaCorte);
		if (idPersona == null || idPlan == null || fechaCorte == null) return resultado;

		Date primeraInscripcion = obtenerPrimeraInscripcionValida(idPersona);
		resultado.setFechaPrimeraInscripcion(primeraInscripcion);
		if (primeraInscripcion == null) return resultado;

		Object[] periodoInicial = obtenerPeriodoAcademicoPorInscripcion(idPlan, primeraInscripcion);
		Object[] periodoCorte = obtenerPeriodoAcademicoPorFecha(idPlan, fechaCorte);
		if (periodoInicial == null || periodoCorte == null) return resultado;

		resultado.setPeriodoPrimeraInscripcion((String) periodoInicial[0]);
		resultado.setPeriodoCorte((String) periodoCorte[0]);
		Date inicioPrimerPeriodo = (Date) periodoInicial[1];
		Date inicioPeriodoCorte = (Date) periodoCorte[1];
		resultado.setPeriodosAcademicosTranscurridos(contarPeriodosAcademicos(idPlan, inicioPrimerPeriodo, inicioPeriodoCorte));
		resultado.setPeriodosConInscripcion(contarPeriodosAcademicosConInscripcion(idPersona, idPlan, fechaCorte));
		return resultado;
	}

	/**
	 * Recupera una fila por periodo académico a partir de participación verificable.
	 * Un periodo cuenta para RN-6.9 únicamente con calificación final o NP por baja;
	 * las bajas temporales contabilizables se agrupan por periodo.
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<PeriodoTrayectoriaV2DTO> obtenerPeriodosTrayectoriaV2(Long idPersona, Long idPlan) {
		List<PeriodoTrayectoriaV2DTO> resultado = new ArrayList<PeriodoTrayectoriaV2DTO>();
		if (idPersona == null || idPlan == null) return resultado;
		String sql = "SELECT evidencia.periodo_v2, MAX(evidencia.inscripcion_formal_v2), "
				+ "MAX(evidencia.calificacion_final_v2), MAX(evidencia.participacion_grupo_v2), "
				+ "MAX(evidencia.baja_temporal_v2), MAX(evidencia.np_baja_parcial_v2), "
				// MIN ignora la evidencia formal sin acta: sólo resume las actas de participación.
				+ "MIN(evidencia.acta_cerrada_v2) FROM ( "
				+ "SELECT pi.nombre_periodo AS periodo_v2, 1 AS inscripcion_formal_v2, "
				+ "MAX(CASE WHEN rgp.calificacion_final IS NOT NULL THEN 1 ELSE 0 END) AS calificacion_final_v2, "
				+ "1 AS participacion_grupo_v2, MAX(CASE WHEN mb.tipo_baja_id IN (2,7,8) THEN 1 ELSE 0 END) AS baja_temporal_v2, "
				+ "MAX(CASE WHEN mb.tipo_baja_id = 1 THEN 1 ELSE 0 END) AS np_baja_parcial_v2, "
				+ "MIN(CASE WHEN COALESCE(g.acta_cerrada, 0) = 1 THEN 1 ELSE 0 END) AS acta_cerrada_v2 "
				+ "FROM rel_grupo_participante rgp "
				+ "INNER JOIN tbl_grupos g ON g.id = rgp.id_grupo "
				+ "INNER JOIN tbl_eventos e ON e.id_evento = g.id_evento "
				+ "INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = e.id_programa "
				+ "LEFT JOIN tbl_periodos_inscripcion pi ON SUBSTRING_INDEX(e.cve_evento_cap, '-', -2) = pi.nombre_periodo "
				+ "LEFT JOIN rel_persona_bajas baja ON baja.id_persona = rgp.id_persona_participante "
				+ " AND baja.id_grupo = rgp.id_grupo AND baja.contabilizar = 1 "
				+ "LEFT JOIN rel_motivo_baja mb ON mb.id_motivo_baja = baja.motivo_baja_id "
				+ "WHERE rgp.id_persona_participante = :idPersona AND fd.id_plan = :idPlan "
				+ "AND pi.nombre_periodo IS NOT NULL GROUP BY pi.nombre_periodo "
				+ "UNION ALL "
				// La inscripción vigente puede existir antes de que haya grupo o participación.
				+ "SELECT pi.nombre_periodo AS periodo_v2, 1, 0, 0, 0, 0, CAST(NULL AS SIGNED) "
				+ "FROM tbl_inscripciones ti "
				+ "INNER JOIN tbl_procesos_inscripcion tpi ON tpi.proceso_inscripcion_id = ti.id_proceso_inscripcion "
				+ "INNER JOIN tbl_periodos_inscripcion pi ON tpi.fecha_inicio BETWEEN pi.fecha_inicio AND pi.fecha_finalizacion "
				+ "WHERE ti.Idpersona = :idPersona AND ti.idplan = :idPlan "
				+ "GROUP BY pi.nombre_periodo "
				+ ") evidencia GROUP BY evidencia.periodo_v2 ORDER BY evidencia.periodo_v2";
		List<Object[]> filas = entityManager.createNativeQuery(sql).setParameter("idPersona", idPersona)
				.setParameter("idPlan", idPlan).getResultList();
		for (Object[] fila : filas) {
			PeriodoTrayectoriaV2DTO periodo = new PeriodoTrayectoriaV2DTO();
			periodo.setPeriodo(fila[0] == null ? null : String.valueOf(fila[0]));
			periodo.setInscripcionFormal(Boolean.valueOf(getIntegerValue(fila[1]) != null && getIntegerValue(fila[1]).intValue() > 0));
			periodo.setCalificacionFinal(Boolean.valueOf(getIntegerValue(fila[2]) != null && getIntegerValue(fila[2]).intValue() > 0));
			periodo.setParticipacionGrupo(Boolean.valueOf(getIntegerValue(fila[3]) != null && getIntegerValue(fila[3]).intValue() > 0));
			periodo.setNpBajaParcial(Boolean.valueOf(getIntegerValue(fila[5]) != null && getIntegerValue(fila[5]).intValue() > 0));
			periodo.setBajaTemporalCompleta(Boolean.valueOf(getIntegerValue(fila[4]) != null && getIntegerValue(fila[4]).intValue() > 0));
			periodo.setActaCerrada(Boolean.valueOf(getIntegerValue(fila[6]) != null && getIntegerValue(fila[6]).intValue() > 0));
			resultado.add(periodo);
		}
		return resultado;
	}

	/**
	 * Fuente canónica: una fila por participación académica.
	 * El grano es estudiante + UD (id_programa) + periodo; no se une con
	 * evaluaciones parciales, por lo que no multiplica intentos por evaluación.
	 */
	/**
	 * RN 6.1.5: impedimentos de avance activos de la persona o del plan, con la
	 * misma vigencia que la evidencia de Inscripción. Solo lectura.
	 */
	@Override
	@SuppressWarnings("unchecked")
	public List<String> obtenerImpedimentosAvanceV2(Long idPersona, Long idPlan) {
		if (idPersona == null || idPlan == null) return null;
		try {
			List<Object[]> filas = entityManager.createNativeQuery(
					"SELECT causa, CASE WHEN causa IN ('GRUPO_NO_ABIERTO','GRUPO_CANCELADO') THEN 'VIGENTE' "
					+ "WHEN fecha_inicio IS NULL OR (fecha_fin IS NULL AND NULLIF(TRIM(condicion_fin),'') IS NULL) THEN 'POR_CONFIRMAR' "
					+ "WHEN fecha_inicio<=CURDATE() AND (fecha_fin IS NULL OR CURDATE()<=fecha_fin) THEN 'VIGENTE' "
					+ "ELSE 'FUERA_DE_VIGENCIA' END AS vigencia, referencia "
					+ "FROM rel_impedimento_avance_inscripcion WHERE id_plan=:plan AND activo=1 "
					+ "AND (id_persona IS NULL OR id_persona=:persona) ORDER BY id")
					.setParameter("plan", idPlan).setParameter("persona", idPersona).getResultList();
			List<String> resultado = new ArrayList<String>();
			for (Object[] fila : filas) resultado.add(fila[0] + "|" + fila[1] + "|" + (fila[2] == null ? "" : fila[2]));
			return resultado;
		} catch (RuntimeException e) {
			return null;
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<IntentoAcreditacionUnidadV2DTO> obtenerIntentosCurricularesV2(Long idPersona, Long idPlan) {
		List<IntentoAcreditacionUnidadV2DTO> resultado = new ArrayList<IntentoAcreditacionUnidadV2DTO>();
		if (idPersona == null || idPlan == null) return resultado;
		String sql = consultaIntentosCurricularesV2();
		List<Object[]> filas = entityManager.createNativeQuery(sql).setParameter("idPersona", idPersona).setParameter("idPlan", idPlan).getResultList();
		for (Object[] fila : filas) resultado.add(mapearIntentoCurricularV2(fila));
		return resultado;
	}

	/** Relaciona bajas aplicadas por persona y grupo, la llave verificable de la participación. */
	private String consultaIntentosCurricularesV2() {
		return "SELECT MIN(rgp.id) AS id_participacion_v2, fd.id_programa AS id_programa_v2, "
				+ "pi.nombre_periodo AS periodo_v2, MIN(rgp.id_grupo) AS id_grupo_v2, "
				+ "MAX(rgp.calificacion_final) AS calificacion_final_v2, "
				+ "MAX(mb.tipo_baja_id) AS tipo_baja_v2, MAX(mb.descripcion) AS motivo_baja_v2, "
				+ "MAX(e.fecha_final) AS fecha_fin_evento_v2, MAX(g.acta_cerrada) AS acta_cerrada_v2, "
				// tbl_periodos_inscripcion es una ventana administrativa. El cierre académico
				// se obtiene del último evento del plan y periodo, no de dicha ventana.
				+ "MAX(calendario.fecha_final_periodo) AS fecha_fin_periodo_v2, "
				+ "CASE WHEN COUNT(DISTINCT COALESCE(rgp.calificacion_final,-999999)) > 1 THEN 1 ELSE 0 END AS calificacion_conflictiva_v2, "
				+ "MAX(CASE WHEN baja_registrada.id_persona IS NOT NULL AND COALESCE(baja_registrada.contabilizar,0) <> 1 THEN 1 ELSE 0 END) AS baja_sin_confirmar_v2 "
				+ "FROM rel_grupo_participante rgp "
				+ "INNER JOIN tbl_grupos g ON g.id=rgp.id_grupo "
				+ "INNER JOIN tbl_eventos e ON e.id_evento=g.id_evento "
				+ "INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa=e.id_programa "
				+ "LEFT JOIN tbl_periodos_inscripcion pi ON SUBSTRING_INDEX(e.cve_evento_cap, '-', -2)=pi.nombre_periodo "
				+ "LEFT JOIN (SELECT fd_cal.id_plan AS id_plan_cal, SUBSTRING_INDEX(e_cal.cve_evento_cap, '-', -2) AS periodo_cal, "
				+ "MAX(e_cal.fecha_final) AS fecha_final_periodo "
				+ "FROM tbl_eventos e_cal INNER JOIN tbl_ficha_descriptiva_programa fd_cal ON fd_cal.id_programa=e_cal.id_programa "
				+ "WHERE e_cal.fecha_final IS NOT NULL GROUP BY fd_cal.id_plan, SUBSTRING_INDEX(e_cal.cve_evento_cap, '-', -2)) calendario "
				+ "ON calendario.id_plan_cal=fd.id_plan AND calendario.periodo_cal=pi.nombre_periodo "
				+ "LEFT JOIN rel_persona_bajas baja ON baja.id_persona=rgp.id_persona_participante "
				+ "AND baja.id_grupo=rgp.id_grupo AND baja.contabilizar=1 "
				+ "LEFT JOIN rel_persona_bajas baja_registrada ON baja_registrada.id_persona=rgp.id_persona_participante "
				+ "AND baja_registrada.id_grupo=rgp.id_grupo "
				+ "LEFT JOIN rel_motivo_baja mb ON mb.id_motivo_baja=baja.motivo_baja_id "
				+ "WHERE rgp.id_persona_participante=:idPersona AND fd.id_plan=:idPlan "
				+ "GROUP BY fd.id_programa, pi.nombre_periodo ORDER BY pi.nombre_periodo, fd.id_programa";
	}

	private IntentoAcreditacionUnidadV2DTO mapearIntentoCurricularV2(Object[] fila) {
		IntentoAcreditacionUnidadV2DTO intento = new IntentoAcreditacionUnidadV2DTO();
		Long idParticipacion = getLongValue(fila[0]);
		intento.setIdEjecucionTecnico(idParticipacion == null ? null : "PARTICIPACION:" + idParticipacion);
		intento.setIdPrograma(getLongValue(fila[1])); intento.setPeriodo(fila[2] == null ? null : String.valueOf(fila[2]));
		intento.setIdParticipacion(idParticipacion); intento.setIdGrupo(getLongValue(fila[3]));
		Double calificacion = getDoubleValue(fila[4]); Integer tipoBaja = getIntegerValue(fila[5]);
		String motivoBaja = fila[6] == null ? null : String.valueOf(fila[6]); Date fechaFinEvento = fila[7] instanceof Date ? (Date) fila[7] : null;
		boolean contratoConActa = fila.length > 11;
		boolean actaCerrada = contratoConActa && getIntegerValue(fila[8]) != null && getIntegerValue(fila[8]).intValue() > 0;
		Date fechaFinPeriodo = fila.length > (contratoConActa ? 9 : 8) && fila[contratoConActa ? 9 : 8] instanceof Date ? (Date) fila[contratoConActa ? 9 : 8] : null;
		boolean calificacionConflictiva = getIntegerValue(fila[contratoConActa ? 10 : 9]) != null && getIntegerValue(fila[contratoConActa ? 10 : 9]).intValue() > 0;
		boolean bajaSinConfirmar = fila.length > (contratoConActa ? 11 : 10) && getIntegerValue(fila[contratoConActa ? 11 : 10]) != null && getIntegerValue(fila[contratoConActa ? 11 : 10]).intValue() > 0;
		intento.setCalificacionFinal(calificacion);
		intento.setActaCerrada(Boolean.valueOf(actaCerrada));
		if (intento.getIdPrograma() == null || intento.getPeriodo() == null || calificacionConflictiva || (bajaSinConfirmar && tipoBaja == null)) {
			intento.setEstado(EstadoIntentoAcreditacionV2.NO_DETERMINADO);
			intento.setEvidenciaFuente(bajaSinConfirmar && tipoBaja == null
					? "HISTORIAL_PARTICIPACION_BAJA_SIN_CONTABILIZAR_REQUIERE_REVISION"
					: calificacionConflictiva
					? "HISTORIAL_PARTICIPACION_CALIFICACION_CONFLICTIVA_REQUIERE_REVISION"
					: "HISTORIAL_PARTICIPACION_SIN_IDENTIDAD_UD_O_PERIODO_REQUIERE_REVISION");
			return intento;
		}
		// La baja definitiva afecta al expediente, no borra la calificacion ya registrada.
		boolean conservaResultado = tipoBaja != null && (tipoBaja.intValue() == 3 || tipoBaja.intValue() == 6);
		boolean calificacionNumericaIncompatibleConBaja = tipoBaja != null && !conservaResultado
				&& calificacion != null && (calificacion.doubleValue() >= 60D
						|| (calificacion.doubleValue() >= 1D && calificacion.doubleValue() < 60D));
		if (calificacionNumericaIncompatibleConBaja) {
			intento.setEstado(EstadoIntentoAcreditacionV2.NO_DETERMINADO);
			intento.setEvidenciaFuente("BAJA_AUTORIZADA_CON_CALIFICACION_NUMERICA_REQUIERE_REVISION:TIPO="
					+ tipoBaja + ";CALIFICACION=" + calificacion);
		} else if (tipoBaja != null && !conservaResultado) {
			mapearBajaContabilizable(intento, tipoBaja, motivoBaja);
		} else if (calificacion == null) {
			// G1/G2 vigente: mientras el acta siga abierta, NULL no es resultado definitivo.
			// La fecha del evento se conserva para medición y no sustituye el cierre del acta.
			boolean enCursoPorG1 = !actaCerrada && aplicaG1HastaCierreActa();
			intento.setEstado(enCursoPorG1 ? EstadoIntentoAcreditacionV2.EN_CURSO : EstadoIntentoAcreditacionV2.NO_DETERMINADO);
			intento.setEvidenciaFuente((conservaResultado
					? "REL_PERSONA_BAJAS_CONTABILIZAR_1:TIPO=" + tipoBaja + ";ESTADO_EXPEDIENTE=BAJA_DEFINITIVA;"
					: "") + (actaCerrada ? "ACTA_CERRADA_SIN_CALIFICACION_REQUIERE_REVISION"
					: (enCursoPorG1 ? "SUPUESTO_PROVISIONAL_G1:PARTICIPACION_EN_CURSO_ACTA_ABIERTA"
							: "ACTA_ABIERTA_SIN_SUPUESTO_G1_REQUIERE_REVISION"))
							+ ";FECHA_FIN_EVENTO=" + (fechaFinEvento == null ? "SIN_DATO" : fechaFinEvento)
							+ ";FECHA_FIN_PERIODO=" + (fechaFinPeriodo == null ? "SIN_DATO" : fechaFinPeriodo));
		} else if (calificacion.doubleValue() < 0D || calificacion.doubleValue() > 100D) {
			intento.setEstado(EstadoIntentoAcreditacionV2.NO_DETERMINADO); intento.setEvidenciaFuente("NP_SIN_BAJA_REQUIERE_REVISION:CALIFICACION_FUERA_RANGO_0_100");
		} else if (!actaCerrada && aplicaG2ActaCerradaComoResultadoDefinitivo()) {
			// G2: una calificación capturada antes del cierre de acta es provisional.
			intento.setEstado(EstadoIntentoAcreditacionV2.EN_CURSO);
			intento.setEvidenciaFuente("SUPUESTO_PROVISIONAL_G2:ACTA_ABIERTA_CALIFICACION_NO_DEFINITIVA;CALIFICACION=" + calificacion);
		} else {
			int umbral = umbralAprobatorioV2();
			intento.setEstado(calificacion.doubleValue() >= umbral ? EstadoIntentoAcreditacionV2.ACREDITADO : EstadoIntentoAcreditacionV2.REPROBADO);
			intento.setEvidenciaFuente((conservaResultado
					? "REL_PERSONA_BAJAS_CONTABILIZAR_1:TIPO=" + tipoBaja + ";ESTADO_EXPEDIENTE=BAJA_DEFINITIVA;"
					: "") + "INSCRIPCION_GRUPO_ACTA:UMBRAL_V2=" + umbral);
		}
		return intento;
	}

	private boolean aplicaG2ActaCerradaComoResultadoDefinitivo() {
		String valor = System.getProperty("V2_G2_ACTA_CERRADA", "ACTA_CERRADA_RESULTADO_DEFINITIVO");
		return "ACTA_CERRADA_RESULTADO_DEFINITIVO".equalsIgnoreCase(valor == null ? "" : valor.trim());
	}

	private boolean aplicaG1HastaCierreActa() {
		String valor = System.getProperty("V2_G1_ACTA_ABIERTA", "EN_CURSO_HASTA_CIERRE_ACTA");
		return "EN_CURSO_HASTA_CIERRE_ACTA".equalsIgnoreCase(valor == null ? "" : valor.trim());
	}

	private int umbralAprobatorioV2() {
		try { return Integer.parseInt(System.getProperty("V2_CALIFICACION_MINIMA_APROBATORIA", "60")); }
		catch (NumberFormatException e) { return 60; }
	}

	private void mapearBajaContabilizable(IntentoAcreditacionUnidadV2DTO intento, Integer tipoBaja, String motivo) {
		String evidencia = "REL_PERSONA_BAJAS_CONTABILIZAR_1:TIPO=" + tipoBaja + ";MOTIVO=" + (motivo == null ? "" : motivo);
		if (tipoBaja.intValue() == 2 || tipoBaja.intValue() == 7 || tipoBaja.intValue() == 8) {
			intento.setEstado(EstadoIntentoAcreditacionV2.BAJA_TEMPORAL); intento.setEvidenciaFuente(evidencia + ";MOTIVO=BAJA_TEMPORAL"); return;
		}
		if (tipoBaja.intValue() == 1) {
			intento.setEstado(EstadoIntentoAcreditacionV2.BAJA_PARCIAL); intento.setEvidenciaFuente(evidencia + ";CAUSA=BAJA_PARCIAL_APLICADA"); return;
		}
		if (tipoBaja.intValue() == 4) {
			intento.setEstado(EstadoIntentoAcreditacionV2.NO_DETERMINADO); intento.setEvidenciaFuente(evidencia + ";BAJA_ADMINISTRATIVA_SEGUN_RESOLUCION"); return;
		}
		if (tipoBaja.intValue() == 5) {
			intento.setEstado(EstadoIntentoAcreditacionV2.NO_DETERMINADO); intento.setEvidenciaFuente(evidencia + ";BAJA_ART40_SUBTIPO_NO_DETERMINADO"); return;
		}
		intento.setEstado(EstadoIntentoAcreditacionV2.NO_DETERMINADO); intento.setEvidenciaFuente(evidencia + ";TIPO_BAJA_NO_MAPEADO_REQUIERE_REVISION");
	}

	private Date obtenerPrimeraInscripcionValida(Long idPersona) {
		String sql = "SELECT MIN(ti.fecha_registro) FROM tbl_inscripciones ti "
				+ "WHERE ti.Idpersona = :idPersona AND ti.fecha_registro >= '2000-01-01 00:00:00'";
		Object valor = entityManager.createNativeQuery(sql).setParameter("idPersona", idPersona).getSingleResult();
		return valor instanceof Date ? (Date) valor : null;
	}

	private Object[] obtenerPeriodoAcademicoPorFecha(Long idPlan, Date fecha) {
		String sql = "SELECT calendario.periodo, calendario.fecha_inicio FROM (" + consultaCalendarioAcademico()
				+ ") calendario WHERE :fecha BETWEEN calendario.fecha_inicio AND calendario.fecha_final "
				+ "ORDER BY calendario.fecha_inicio DESC LIMIT 1";
		@SuppressWarnings("unchecked")
		List<Object[]> periodos = entityManager.createNativeQuery(sql).setParameter("idPlan", idPlan)
				.setParameter("fecha", fecha).getResultList();
		return periodos.isEmpty() ? null : periodos.get(0);
	}

	/**
	 * La inscripción se ubica primero en su ventana administrativa y se usa su
	 * nombre como llave del periodo en las claves de evento del plan.
	 */
	private Object[] obtenerPeriodoAcademicoPorInscripcion(Long idPlan, Date fechaInscripcion) {
		String sql = "SELECT calendario.periodo, calendario.fecha_inicio FROM (" + consultaCalendarioAcademico()
				+ ") calendario JOIN tbl_periodos_inscripcion periodoInscripcion "
				+ "ON periodoInscripcion.nombre_periodo = calendario.periodo "
				+ "WHERE :fechaInscripcion BETWEEN periodoInscripcion.fecha_inicio AND periodoInscripcion.fecha_finalizacion "
				+ "ORDER BY calendario.fecha_inicio DESC LIMIT 1";
		@SuppressWarnings("unchecked")
		List<Object[]> periodos = entityManager.createNativeQuery(sql).setParameter("idPlan", idPlan)
				.setParameter("fechaInscripcion", fechaInscripcion).getResultList();
		return periodos.isEmpty() ? null : periodos.get(0);
	}

	private Integer contarPeriodosAcademicos(Long idPlan, Date inicio, Date corte) {
		String sql = "SELECT COUNT(*) FROM (" + consultaCalendarioAcademico()
				+ ") calendario WHERE calendario.fecha_inicio >= :inicio AND calendario.fecha_inicio <= :corte";
		Object valor = entityManager.createNativeQuery(sql).setParameter("idPlan", idPlan)
				.setParameter("inicio", inicio).setParameter("corte", corte)
				.getSingleResult();
		return valor instanceof Number ? Integer.valueOf(((Number) valor).intValue()) : null;
	}

	private Integer contarPeriodosAcademicosConInscripcion(Long idPersona, Long idPlan, Date fechaCorte) {
		String sql = "SELECT COUNT(*) FROM (" + consultaCalendarioAcademico()
				+ ") calendario WHERE EXISTS (SELECT 1 FROM tbl_inscripciones ti "
				+ "JOIN tbl_periodos_inscripcion periodoInscripcion "
				+ "ON ti.fecha_registro BETWEEN periodoInscripcion.fecha_inicio AND periodoInscripcion.fecha_finalizacion "
				+ "WHERE ti.Idpersona = :idPersona AND ti.fecha_registro >= '2000-01-01 00:00:00' "
				+ "AND ti.fecha_registro <= :fechaCorte "
				+ "AND periodoInscripcion.nombre_periodo = calendario.periodo)";
		Object valor = entityManager.createNativeQuery(sql).setParameter("idPlan", idPlan).setParameter("idPersona", idPersona)
				.setParameter("fechaCorte", fechaCorte).getSingleResult();
		return valor instanceof Number ? Integer.valueOf(((Number) valor).intValue()) : null;
	}

	/**
	 * Los eventos son la fuente de fechas académicas. La clave contiene el
	 * periodo y se contrasta con el catálogo administrativo cuando éste existe,
	 * sin usar su ventana administrativa como duración del semestre.
	 */
	private String consultaCalendarioAcademico() {
		return "SELECT COALESCE(pi.nombre_periodo, SUBSTRING_INDEX(te.cve_evento_cap, '-', -2)) AS periodo, "
				+ "MIN(te.fecha_inicial) AS fecha_inicio, MAX(te.fecha_final) AS fecha_final "
				+ "FROM tbl_eventos te "
				+ "JOIN tbl_ficha_descriptiva_programa fdp ON fdp.id_programa = te.id_programa "
				+ "LEFT JOIN tbl_periodos_inscripcion pi ON te.cve_evento_cap LIKE CONCAT('%', pi.nombre_periodo, '%') "
				+ "WHERE fdp.id_plan = :idPlan AND te.fecha_inicial IS NOT NULL AND te.fecha_final IS NOT NULL "
				+ "AND te.cve_evento_cap REGEXP '[0-9]{4}-[0-9]$' "
				+ "GROUP BY COALESCE(pi.nombre_periodo, SUBSTRING_INDEX(te.cve_evento_cap, '-', -2))";
	}

	@SuppressWarnings("unchecked")

	@org.springframework.beans.factory.annotation.Autowired
	private TextoSistemaService textosInscripcion;

	TextoSistemaService textosInscripcion() {
		return textosInscripcion;
	}

    @Override
    public mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionOportunidadesDTO obtenerConfiguracionOportunidades() { return new OportunidadesInscripcionRepository(this).configuracion(); }
    @Override
    public void guardarConfiguracionOportunidades(mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionOportunidadesDTO d,Long usuario) { new OportunidadesInscripcionRepository(this).guardar(d,usuario); }
    @Override
    public List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.OportunidadesUnidadDTO> obtenerOportunidades(Long persona,Long plan,int limite) { return new OportunidadesInscripcionRepository(this).contar(persona,plan,limite); }
    @Override
    public mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConclusionEstudiosDTO evaluarConclusionEstudios(Long persona,Long plan,Long convocatoria) {
        return new ConclusionEstudiosRepository(this).evaluar(persona,plan,convocatoria);
    }
    @Override
    public List<ReglaInscripcionDTO> obtenerConfiguracionesConclusion() { return new ConclusionEstudiosRepository(this).configuraciones(); }
    @Override
    public void guardarConfiguracionConclusion(ReglaInscripcionDTO d,Long usuario) { new ConclusionEstudiosRepository(this).guardar(d,usuario); }
    @Override
    public String obtenerEvidenciaEvaluacion(Long persona, Long plan, Date fecha) {
        return new EvaluacionInscripcionRepository(this).evidencia(persona, plan, fecha);
    }
    @Override
    public void registrarEvaluacion(Long persona, Long plan, Long proceso, String momento, String anterior, String resultado) {
        entityManager.createNativeQuery("INSERT INTO bitacora_evaluacion_inscripcion "
            + "(id_persona,id_plan,id_proceso,momento,anterior,resultado) VALUES (:persona,:plan,:proceso,:momento,:anterior,:resultado)")
            .setParameter("persona",persona).setParameter("plan",plan).setParameter("proceso",proceso)
            .setParameter("momento",momento).setParameter("anterior",anterior).setParameter("resultado",resultado).executeUpdate();
    }


	@Autowired
	public EntityManager entityManager;
    @Override
    public boolean tieneObligatoriasPendientes(Long persona,Long plan) {
        String sql="SELECT EXISTS(SELECT 1 FROM tbl_ficha_descriptiva_programa destino "
            + "WHERE destino.id_plan=:plan AND destino.tipo='Obligatoria' AND NOT EXISTS("
            + "SELECT 1 FROM rel_grupo_participante gp JOIN tbl_grupos g ON g.id=gp.id_grupo "
            + "JOIN tbl_eventos e ON e.id_evento=g.id_evento JOIN tbl_ficha_descriptiva_programa f ON f.id_programa=e.id_programa "
            + "WHERE gp.id_persona_participante=:persona AND g.acta_cerrada=1 AND gp.calificacion_final>=f.calificacion_min_aprobatoria "
            + "AND "+mismaUnidad("destino","f")+" AND "+participacionSinBaja("gp","g","e","f")+"))";
        return ((Number)entityManager.createNativeQuery(sql).setParameter("plan",plan).setParameter("persona",persona).getSingleResult()).intValue()==1;
    }
    private OptativasAdicionalesRepository optativas() { return new OptativasAdicionalesRepository(this); }
    @Override
    public List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.HistorialOptativaInscripcionDTO> obtenerHistorialOptativasInscripcion(Long persona, Long plan) {
        return optativas().historial(persona, plan);
    }

    @Override
    public List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AdeudoOptativaDTO> obtenerAdeudosOptativasAdicionales(Long persona, Long plan) {
        return optativas().adeudos(persona,plan);
    }
    @Override
    public int obtenerOptativasRequeridasAcreditadas(Long persona, Long plan, Long convocatoria) {
        return optativas().requeridasAcreditadas(persona,plan,convocatoria);
    }
    @Override
    public long contarInscripcionesOptativa(Long persona, Long plan, Long programa) {
        return optativas().inscripcionesPorUnidad(persona,plan,programa);
    }
    // Tipos administrados exclusivamente para inscripción. No modifica parámetros de actas.
    String tiposBajaInscripcion(String alcance) {
        return "SELECT t.id_tipo_baja FROM cat_tipo_bajas t "
            + "JOIN cat_parametros_regla_inscripcion p ON p.clave_regla='BAJAS_SITUACION_ACADEMICA' "
            + "JOIN cat_reglas_inscripcion r ON r.clave=p.clave_regla AND r.activo=1 "
            + "WHERE p.clave_parametro='" + alcance + "' AND FIND_IN_SET(t.id_tipo_baja,p.valor_default)>0";
    }

    /** El evento identifica el periodo; una referencia explícita de baja no puede contradecirlo. */
    String periodoBajaCompatible(String baja, String evento) {
        String periodo = "SUBSTRING_INDEX(" + evento + ".cve_evento_cap, '-', -2)";
        return "(" + periodo + " REGEXP '^[0-9]{4}-[12]$' AND (" + baja + ".id_periodo IS NULL OR EXISTS ("
            + "SELECT 1 FROM tbl_periodos_inscripcion pb WHERE pb.id_periodo=" + baja + ".id_periodo "
            + "AND pb.nombre_periodo=" + periodo + ")))";
    }

    /** Conserva la identidad del módulo sin equiparar nombres ausentes de UD diferentes. */
    String mismaUnidad(String primera, String segunda) {
        return "(" + primera + ".id_programa=" + segunda + ".id_programa OR ("
            + "NULLIF(TRIM(" + primera + ".nombre_tentativo),'') IS NOT NULL AND "
            + "LOWER(TRIM(" + primera + ".nombre_tentativo))=LOWER(TRIM(" + segunda + ".nombre_tentativo))))";
    }

    String participacionSinBaja(String participacion, String grupo, String evento, String programa) {
        return "NOT EXISTS (SELECT 1 FROM rel_persona_bajas bn JOIN rel_motivo_baja mn ON mn.id_motivo_baja=bn.motivo_baja_id "
            + "WHERE bn.id_persona=" + participacion + ".id_persona_participante AND bn.contabilizar=1 "
            + "AND mn.tipo_baja_id IN (" + tiposBajaInscripcion("CON_UD") + ") "
            + "AND bn.id_plan=" + programa + ".id_plan AND bn.id_programa=" + programa + ".id_programa "
            + "AND bn.id_evento=" + evento + ".id_evento AND bn.id_grupo=" + grupo + ".id "
            + "AND " + periodoBajaCompatible("bn", evento) + ")";
    }
    @Override
    public String[] obtenerConfiguracionBajasInscripcion() {
        List<Object[]> filas=entityManager.createNativeQuery("SELECT r.activo, "
            + "MAX(CASE WHEN p.clave_parametro='CON_UD' THEN p.valor_default END), "
            + "MAX(CASE WHEN p.clave_parametro='SIN_UD' THEN p.valor_default END) "
            + "FROM cat_reglas_inscripcion r JOIN cat_parametros_regla_inscripcion p ON p.clave_regla=r.clave "
            + "WHERE r.clave='BAJAS_SITUACION_ACADEMICA' GROUP BY r.activo").getResultList();
        if(filas.isEmpty()) throw new IllegalStateException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.falta.la.configuracion.de.bajas.ejecute.r073"));
        Object[] f=filas.get(0);
        return new String[]{Integer.valueOf(1).equals(getIntegerValue(f[0]))?"1":"0",(String)f[1],(String)f[2]};
    }

    private String validarTiposBajaInscripcion(String valor) {
        if(valor==null || !valor.matches("[1278](,[1278])*"))
            throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.selecciona.tipos.de.baja.autorizados.u.separados.por"));
        List<String> tipos=Arrays.asList(valor.split(","));
        if(new java.util.HashSet<String>(tipos).size()!=tipos.size())
            throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.no.repitas.tipos.de.baja"));
        return valor;
    }

    @Override
    public void guardarConfiguracionBajasInscripcion(String[] valores, Long idUsuario) {
        if(valores==null || valores.length!=3 || !("1".equals(valores[0]) || "0".equals(valores[0])))
            throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.configuracion.de.bajas.incompleta"));
        String con=validarTiposBajaInscripcion(valores[1]);
        String sin=validarTiposBajaInscripcion(valores[2]);
        actualizarEstadoRegla("BAJAS_SITUACION_ACADEMICA", "1".equals(valores[0]),idUsuario);
        guardarValorDefaultRegla("BAJAS_SITUACION_ACADEMICA","CON_UD",con);
        guardarValorDefaultRegla("BAJAS_SITUACION_ACADEMICA","SIN_UD",sin);
    }

    @Override
    public ConfiguracionOmisionReinscripcionDTO obtenerConfiguracionOmisionReinscripcion() {
        List<Object[]> filas = entityManager.createNativeQuery(
                "SELECT r.activo, MAX(CASE WHEN p.clave_parametro='PERIODOS_CONSECUTIVOS' THEN p.valor_default END), "
                + "MAX(CASE WHEN p.clave_parametro='PERMITIR_INSCRIPCION' THEN p.valor_default END), "
                + "MAX(CASE WHEN p.clave_parametro='MENSAJE' THEN p.valor_default END) "
                + "FROM cat_reglas_inscripcion r JOIN cat_parametros_regla_inscripcion p ON p.clave_regla=r.clave "
                + "WHERE r.clave='OMISION_REINSCRIPCION' GROUP BY r.activo").getResultList();
        if (filas.isEmpty()) throw new IllegalStateException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.falta.configurar.omision.reinscripcion.ejecute.la.migracion.r072"));
        Object[] f = filas.get(0);
        ConfiguracionOmisionReinscripcionDTO c = new ConfiguracionOmisionReinscripcionDTO();
        c.setActiva(Integer.valueOf(1).equals(getIntegerValue(f[0])));
        c.setPeriodosConsecutivos(obtenerEnteroConfiguracion(f[1], "PERIODOS_CONSECUTIVOS", "omisión de reinscripción"));
        c.setPermitirInscripcion(obtenerBooleanoConfiguracion(f[2], "PERMITIR_INSCRIPCION", "omisión de reinscripción"));
        c.setMensaje((String) f[3]);
        validarConfiguracionOmision(c);
        return c;
    }

    private void validarConfiguracionOmision(ConfiguracionOmisionReinscripcionDTO c) {
        if (c == null || c.getActiva() == null || c.getPermitirInscripcion() == null
                || c.getPeriodosConsecutivos() == null || c.getPeriodosConsecutivos() < 1
                || c.getMensaje() == null || c.getMensaje().trim().isEmpty() || c.getMensaje().length() > 1000) {
            throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.indica.la.accion.un.numero.positivo.de.periodos"));
        }
    }

    @Override
    public void guardarConfiguracionOmisionReinscripcion(ConfiguracionOmisionReinscripcionDTO c, Long idUsuario) {
        validarConfiguracionOmision(c);
        actualizarEstadoRegla("OMISION_REINSCRIPCION", c.getActiva(), idUsuario);
        guardarValorDefaultRegla("OMISION_REINSCRIPCION", "PERIODOS_CONSECUTIVOS", c.getPeriodosConsecutivos().toString());
        guardarValorDefaultRegla("OMISION_REINSCRIPCION", "PERMITIR_INSCRIPCION", booleano(c.getPermitirInscripcion()));
        guardarValorDefaultRegla("OMISION_REINSCRIPCION", "MENSAJE", c.getMensaje().trim());
    }

	@Override
	@SuppressWarnings("unchecked")
	public List<String> obtenerPeriodosAcademicosVigentes(Date fechaActual) {
		if (fechaActual == null) return new ArrayList<String>();
		return entityManager.createNativeQuery("SELECT nombre_periodo FROM tbl_periodos_inscripcion "
				+ "WHERE :fecha BETWEEN fecha_inicio AND fecha_finalizacion "
				+ "AND nombre_periodo REGEXP '^[0-9]{4}-[12]$' ORDER BY nombre_periodo")
				.setParameter("fecha", fechaActual).getResultList();
	}

	@Override
    public List<String> obtenerPeriodosSinReinscripcion(Long idPersona, Long idPlan, Date fechaActual) {
		List<String> actuales = obtenerPeriodosAcademicosVigentes(fechaActual);
        if (actuales.size() != 1) throw new IllegalStateException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.debe.existir.un.unico.periodo.academico.vigente.para"));
        String actual = (String) actuales.get(0);
        String periodoEvento = "SUBSTRING_INDEX(e.cve_evento_cap,'-',-2)";
        String inscrito = "EXISTS(SELECT 1 FROM tbl_inscripciones i LEFT JOIN tbl_eventos e ON e.id_evento=i.idevento "
                + "WHERE i.Idpersona=:persona AND i.idplan=:plan AND ((" + periodoEvento
                + " REGEXP '^[0-9]{4}-[12]$' AND " + periodoEvento + "=per.nombre_periodo) OR ((e.id_evento IS NULL OR "
                + periodoEvento + " IS NULL OR " + periodoEvento + " NOT REGEXP '^[0-9]{4}-[12]$') "
                + "AND i.fecha_registro BETWEEN per.fecha_inicio AND per.fecha_finalizacion)))";
        String baja = "EXISTS(SELECT 1 FROM rel_persona_bajas b JOIN rel_motivo_baja m ON m.id_motivo_baja=b.motivo_baja_id "
                + "LEFT JOIN tbl_periodos_inscripcion bp ON bp.id_periodo=b.id_periodo "
                + "LEFT JOIN tbl_eventos be ON be.id_evento=b.id_evento "
                + "WHERE b.id_persona=:persona AND b.id_plan=:plan AND b.contabilizar=1 AND m.tipo_baja_id IN(2,7,8) AND ((m.tipo_baja_id IN (" + tiposBajaInscripcion("CON_UD") + ") AND EXISTS (SELECT 1 FROM tbl_ficha_descriptiva_programa bf WHERE bf.id_programa=b.id_programa AND bf.id_plan=b.id_plan)) OR (m.tipo_baja_id IN (" + tiposBajaInscripcion("SIN_UD") + ") AND COALESCE(b.id_programa,0)=0)) "
                + "AND COALESCE(bp.nombre_periodo,SUBSTRING_INDEX(be.cve_evento_cap,'-',-2))=per.nombre_periodo "
                + "AND (COALESCE(b.id_programa,0)=0 OR " + periodoBajaCompatible("b", "be") + "))";
        String sql = "SELECT per.nombre_periodo," + inscrito + "," + baja + " FROM tbl_periodos_inscripcion per "
                + "WHERE per.nombre_periodo REGEXP '^[0-9]{4}-[12]$' AND per.fecha_finalizacion<:fecha "
                + "AND " + ordenPeriodoAcademico("per.nombre_periodo") + "<" + ordenPeriodoAcademico(":actual")
                + " ORDER BY " + ordenPeriodoAcademico("per.nombre_periodo") + " DESC";
        List<Object[]> filas = entityManager.createNativeQuery(sql).setParameter("persona", idPersona)
                .setParameter("plan", idPlan).setParameter("fecha", fechaActual).setParameter("actual", actual).getResultList();
        List<String> omitidos = new ArrayList<>();
        // Admitidos sin inscripción inicial no son faltas de reinscripción.
        if (filas.stream().noneMatch(f -> Integer.valueOf(1).equals(getIntegerValue(f[1])))) return omitidos;
        int anio = Integer.parseInt(actual.substring(0,4));
        int mitad = Integer.parseInt(actual.substring(5));
        for (Object[] f : filas) {
            if (mitad == 1) { anio--; mitad = 2; } else { mitad = 1; }
            String esperado = anio + "-" + mitad;
            if (!esperado.equals(f[0])) throw new IllegalStateException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.falta.el.periodo.en.el.calendario.academico.historico", esperado));
            // Una inscripción o baja temporal autorizada interrumpe la secuencia de omisiones.
            if (Integer.valueOf(1).equals(getIntegerValue(f[1])) || Integer.valueOf(1).equals(getIntegerValue(f[2]))) break;
            omitidos.add((String) f[0]);
        }
        java.util.Collections.reverse(omitidos);
        return omitidos;
    }

	@SuppressWarnings("unchecked")
	@Override
	public List<InscripcionPersonaDTO> obtenerInscripcionPorPersona(String idPersona) {

		StringBuilder sql = new StringBuilder();
		// La consulta resuelve el plan de la persona, no una UD del plan. Unir la
		// ficha descriptiva multiplicaba el resultado por cada programa y dejaba
		// que el servicio eligiera una fila arbitraria para las vistas curriculares.
		sql.append("SELECT DISTINCT tp.id_persona, ");
		sql.append("       tp.sso_idUsuario, ");
		sql.append("       tp.sso_nombre, ");
		sql.append("       tp.sso_apellidoPaterno, ");
		sql.append("       tp.sso_apellidoMaterno, ");
		sql.append("       rpc.sso_correoElectronico, ");
		sql.append("       tpa.id_plan, ");
		sql.append("       tpl.nombre, ");
		// Hibernate no puede descubrir el tipo JDBC de un NULL literal en esta
		// proyeccion nativa. El campo programa se conserva por compatibilidad,
		// pero ya no depende de una ficha que multiplicaria el plan de la persona.
		sql.append("       CAST(NULL AS CHAR) AS programa, ");
		sql.append("       tpa.id_convocatoria ");
		sql.append("FROM tbl_persona tp ");
		sql.append("INNER JOIN rel_persona_correo rpc ON rpc.id_persona = tp.id_persona ");
		sql.append("INNER JOIN tbl_persona_aspirante tpa ON tpa.id_persona = rpc.id_persona ");
		sql.append("INNER JOIN tbl_planes tpl ON tpl.id_plan = tpa.id_plan ");
		sql.append("INNER JOIN tbl_convocatoria tc ON tc.convocatoria_id = tpa.id_convocatoria ");
		sql.append("WHERE tp.id_persona = :idPersona ");
		sql.append("  AND tc.activo = 1");

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString()).setParameter("idPersona", idPersona)
				.getResultList();

		List<InscripcionPersonaDTO> listaDTO = new ArrayList<>();

		for (Object[] row : resultados) {
			listaDTO.add(mapearInscripcionPersona(row));
		}

		return listaDTO;

	}

	private InscripcionPersonaDTO mapearInscripcionPersona(Object[] row) {
		InscripcionPersonaDTO dto = new InscripcionPersonaDTO();
		dto.setIdPersona(getLongValue(row[0]));
		dto.setNombreUsuario((String) row[1]);
		dto.setNombre((String) row[2]);
		dto.setPrimerApellido((String) row[3]);
		dto.setSegundoApellido((String) row[4]);
		dto.setCorreo((String) row[5]);
		dto.setIdPlan(getLongValue(row[6]));
		dto.setPlan((String) row[7]);
		dto.setPrograma((String) row[8]);
		dto.setIdConvocatoria(getLongValue(row[9]));

		return dto;
	}

	@Override
	public List<InscripcionMateriasDTO> consultarMaterias(String id_plan) {

		List<InscripcionMateriasDTO> lista = new ArrayList<InscripcionMateriasDTO>();

		String consulta = "SELECT tp.identificador clave_plan, tfd.identificador_final clave_progrma, tp.id_plan id_plan, tp.nombre nombre_plan, tfd.id_programa id_programa ,tfd.nombre_tentativo programa,\r\n"
				+ "       tmc.nombre subestructura,\r\n"
				+ "       (SELECT tmc2.nombre FROM tbl_malla_curricular tmc2 WHERE tmc2.id = tmc.id_padre ) estructura,\r\n"
				+ "       cne.nombre nivel_ensenanza,\r\n" + "       cdp.nombre division,\r\n"
				+ "       tfd.tipo tipo_programa,\r\n" + "       tfd.id_programa_antecedente seriada\r\n"
				+ "FROM tbl_planes tp\r\n"
				+ "         INNER JOIN tbl_ficha_descriptiva_programa tfd ON tfd.id_plan = tp.id_plan\r\n"
				+ "         INNER JOIN tbl_malla_curricular tmc ON tmc.id = tfd.id_eje_capacitacion\r\n"
				+ "         INNER JOIN cat_nivel_ensenanza_programa cne ON cne.id = tp.id_nivel_ensenanza\r\n"
				+ "         INNER JOIN cat_divisiones_plan cdp ON cdp.id = tp.id_divisiones_plan\r\n"
				+ "WHERE tp.id_plan = :id_plan AND tfd.identificador_final is not null AND tfd.identificador_final != ''";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_plan", id_plan);

		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {

				InscripcionMateriasDTO convocatoria = mapeoMaterias(obj);
				lista.add(convocatoria);

			}
		}

		return lista;

	}

	@Override
	public List<InscripcionMateriasDTO> consultarMateriasPorConvocatoria(String id_plan, String id_convocatoria,
			String id_estructura) {

		List<InscripcionMateriasDTO> lista = new ArrayList<InscripcionMateriasDTO>();

		String consulta = "SELECT tp.identificador clave_plan, tfd.identificador_final clave_progrma, tp.id_plan id_plan, tp.nombre nombre_plan, tfd.id_programa id_programa ,tfd.nombre_tentativo programa,\r\n"
				+ "       tmc.nombre subestructura,\r\n"
				+ "       (SELECT tmc2.nombre FROM tbl_malla_curricular tmc2 WHERE tmc2.id = tmc.id_padre ) estructura,\r\n"
				+ "       cne.nombre nivel_ensenanza,\r\n" + "       cdp.nombre division,\r\n"
				+ "       tfd.tipo tipo_programa,\r\n" + "       tfd.id_programa_antecedente seriada\r\n"
				+ "FROM tbl_planes tp\r\n"
				+ "         INNER JOIN tbl_ficha_descriptiva_programa tfd ON tfd.id_plan = tp.id_plan\r\n"
				+ "         INNER JOIN tbl_malla_curricular tmc ON tmc.id = tfd.id_eje_capacitacion\r\n"
				+ "         INNER JOIN cat_nivel_ensenanza_programa cne ON cne.id = tp.id_nivel_ensenanza\r\n"
				+ "         INNER JOIN cat_divisiones_plan cdp ON cdp.id = tp.id_divisiones_plan\r\n"
				+ "         INNER JOIN rel_convocatoria_planesyprogramas rcp ON tp.id_plan = rcp.id_plan AND tfd.id_programa = rcp.id_programa\r\n"
				+ "WHERE tp.id_plan = :id_plan AND rcp.id_convocatoria = :id_convocatoria AND EXISTS\r\n"
				+ "    (SELECT tmc3.nombre FROM tbl_malla_curricular tmc3 WHERE tmc3.id = tmc.id_padre AND SUBSTRING(tmc3.nombre, -1) IN (:id_estructura)) AND\r\n"
				+ "      tfd.identificador_final is not null AND tfd.identificador_final != ''";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_plan", id_plan);
		query.setParameter("id_convocatoria", id_convocatoria);
		List<String> estructuras = Arrays.asList(id_estructura.split(","));
		query.setParameter("id_estructura", estructuras);
		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {

				InscripcionMateriasDTO convocatoria = mapeoMaterias(obj);
				lista.add(convocatoria);

			}
		}

		return lista;

	}

	@Override
	public Long consultarNumeroEstructura(String id_plan_infopersona) {

		String consulta = "SELECT rmp.id_plan plan,\r\n" + "       rmp.elementos_estructuras num_estructuras\r\n"
				+ "    From rel_malla_plan rmp\r\n" + "WHERE rmp.id_plan=:id_plan_infopersona and rmp.activo=1;";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_plan_infopersona", id_plan_infopersona);

		List<Object[]> listaQuery = query.getResultList();

		Long numeroEstructura = 0l;

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {

				numeroEstructura = Long.valueOf(obj[1].toString());

			}
		}

		return numeroEstructura;

	}

	@SuppressWarnings("unchecked")
	@Override
	public Optional<LimitesCargaAcademicaDTO> obtenerLimitesCargaAcademicaPorPlan(Long idPlan) {

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ");
		sql.append("    tm.id_max_min, ");
		sql.append("    tm.plan, ");
		sql.append("    tm.id_plan, ");
		sql.append("    tm.min_programas_por_periodo, ");
		sql.append("    tm.max_programas_regulares, ");
		sql.append("    tm.max_programas_irregulares, ");
		sql.append("    tm.programas_por_periodo ");
		sql.append("FROM tbl_max_min_planes tm ");
		sql.append("WHERE tm.id_plan = :idPlan");

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString()).setParameter("idPlan", idPlan)
				.getResultList();

		if (resultados.isEmpty()) {
			return Optional.empty();
		}

		Object[] row = resultados.get(0);
		return Optional.of(mapearLimiteCargaAcademica(row));
	}

	@Override
	public Optional<EstadoInscripcionEstudianteDTO> obtenerEstadoInscripcionEstudiante(Long idPersona,
			Long idProcesoInscripcion) {
		// Compatibilidad del contrato anterior; el flujo de inscripción indica el plan.
		return obtenerEstadoInscripcionEstudiante(idPersona, idProcesoInscripcion, null);
	}

	@SuppressWarnings("unchecked")
	@Override
	public Optional<EstadoInscripcionEstudianteDTO> obtenerEstadoInscripcionEstudiante(Long idPersona,
			Long idProcesoInscripcion, Long idPlan) {

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ");
		sql.append("    (NOT EXISTS( ");
		sql.append("        SELECT 1 ");
		sql.append("        FROM tbl_inscripciones ti ");
		sql.append("        WHERE ti.Idpersona = tp.id_persona ");
		sql.append("          AND (:idPlan IS NULL OR ti.idplan = :idPlan) ");
		sql.append("    ) AND EXISTS(SELECT 1 FROM tbl_procesos_inscripcion po ");
		sql.append("        WHERE po.proceso_inscripcion_id=:idProcesoInscripcion AND po.id_tipo_proceso=1)) AS esInscripcionOrdinariaInicial, ");
		sql.append("    ");
		sql.append("    (EXISTS( ");
		sql.append("        SELECT 1 ");
		sql.append("        FROM tbl_procesos_inscripcion tpi ");
		sql.append("        WHERE NOT EXISTS( ");
		sql.append("                SELECT 1 ");
		sql.append("                FROM tbl_inscripciones ti2 ");
		sql.append("                WHERE ti2.Idpersona = tp.id_persona ");
		sql.append("                  AND (:idPlan IS NULL OR ti2.idplan = :idPlan) ");
		sql.append("              ) ");
		sql.append("          AND tpi.proceso_inscripcion_id = :idProcesoInscripcion ");
		sql.append("          AND tpi.id_tipo_proceso = 2 ");
		sql.append("    )) AS esInscripcionExtraordinariaInicial, ");
		sql.append("    ");
		sql.append("    ( ");
		sql.append("        SELECT MIN(n) ");
		sql.append("        FROM ( ");
		sql.append("            SELECT ");
		sql.append("                a.n + b.n*10 + c.n*100 AS n ");
		sql.append("            FROM ");
		sql.append(
				"                (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 ");
		sql.append(
				"                 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a ");
		sql.append("            CROSS JOIN ");
		sql.append(
				"                (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 ");
		sql.append(
				"                 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) b ");
		sql.append("            CROSS JOIN ");
		sql.append(
				"                (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 ");
		sql.append(
				"                 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) c ");
		sql.append("        ) AS nums ");
		sql.append("        WHERE n > 0 ");
		sql.append("          AND n <= ( ");
		sql.append("                SELECT IFNULL(MAX(t.semestre), 1) + 1 ");
		sql.append("                FROM tbl_inscripciones t ");
		sql.append("                WHERE t.Idpersona = tp.id_persona ");
		sql.append("                  AND (:idPlan IS NULL OR t.idplan = :idPlan) ");
		sql.append("          ) ");
		sql.append("          AND n NOT IN ( ");
		sql.append("                SELECT t2.semestre ");
		sql.append("                FROM tbl_inscripciones t2 ");
		sql.append("                WHERE t2.Idpersona = tp.id_persona ");
		sql.append("                  AND (:idPlan IS NULL OR t2.idplan = :idPlan) AND t2.semestre IS NOT NULL ");
		sql.append("          ) ");
		sql.append("    ) AS semestreInscripcionOrdinaria, ");
		sql.append("    NOT EXISTS(SELECT 1 FROM tbl_inscripciones inicial ");
		sql.append("        WHERE inicial.Idpersona=tp.id_persona AND (:idPlan IS NULL OR inicial.idplan=:idPlan)) AS esInscripcionInicial ");
		sql.append("FROM tbl_persona tp ");
		sql.append("WHERE tp.id_persona = :idPersona");

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString()).setParameter("idPersona", idPersona)
				.setParameter("idProcesoInscripcion", idProcesoInscripcion).setParameter("idPlan", idPlan).getResultList();

		if (resultados.isEmpty()) {
			return Optional.empty();
		}

		Object[] row = resultados.get(0);
		EstadoInscripcionEstudianteDTO estado = mapearEstadoInscripcionEstudiante(row);
		estado.setIdPlan(idPlan);
		return Optional.of(estado);
	}

	private EstadoInscripcionEstudianteDTO mapearEstadoInscripcionEstudiante(Object[] row) {
		EstadoInscripcionEstudianteDTO dto = new EstadoInscripcionEstudianteDTO();

		dto.setEsInscripcionOrdinariaInicial(getBooleanValue(row[0])); // esIncripcionOrdinariaInicial
		dto.setEsInscripcionExtraordinariaInicial(getBooleanValue(row[1])); // esInscripcionExtraordinariaInicial
		dto.setSemestreInscripcionOrdinaria(getIntegerValue(row[2])); // semestreInscripcionOrdinaria
		dto.setEsInscripcionInicial(getBooleanValue(row[3]));

		return dto;
	}

	private Boolean getBooleanValue(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof Boolean) {
			return (Boolean) value;
		}
		if (value instanceof Number) {
			return ((Number) value).intValue() != 0;
		}
		return Boolean.valueOf(value.toString());
	}

	private MallaAlumnoProgramaDTO mapProgramaMallaAlumno(Object[] obj) {
		MallaAlumnoProgramaDTO dto = new MallaAlumnoProgramaDTO();
		if (obj == null || obj.length < 3) {
			return dto;
		}
		dto.setIdPrograma(getLongValue(obj[0]));
		dto.setCalificacionFinal(getDoubleValue(obj[1]));
		dto.setCalificacionMinAprobatoria(getDoubleValue(obj[2]));
		dto.setRegularizada(obj.length > 3 ? getBooleanValue(obj[3]) : Boolean.FALSE);
		return dto;
	}

	@Override
	public List<InscripcionMateriasCursadasDTO> consultarMateriasCursadas(String id_persona) {

		List<InscripcionMateriasCursadasDTO> lista = new ArrayList<InscripcionMateriasCursadasDTO>();

		String consulta = "SELECT\r\n" + "    tpl.nombre plan,\r\n" + "    tpl.id_plan id_plan,\r\n"
				+ "    fd.nombre_tentativo programa,\r\n" + "    fd.id_programa id_programa,\r\n"
				+ "    tmc.nombre subestructura,\r\n"
				+ "    (SELECT tmc2.nombre FROM tbl_malla_curricular tmc2 WHERE tmc2.id = tmc.id_padre ) estructura,\r\n"
				+ "    rgp.calificacion_final calificacion_final,\r\n"
				+ "    if(rgp.calificacion_final >= te.calificacion_min_aprobatoria , 1,0) estatus_aprobacion\r\n" + "FROM tbl_persona tp\r\n"
				+ "         INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = tp.id_persona AND calificacion_final IS NOT NULL\r\n"
				+ "         INNER JOIN tbl_grupos tg ON tg.id = rgp.id_grupo\r\n"
				+ "         INNER JOIN tbl_eventos te ON te.id_evento = tg.id_evento\r\n"
				+ "         INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = te.id_programa\r\n"
				+ "         INNER JOIN tbl_planes tpl ON tpl.id_plan = fd.id_plan\r\n"
				+ "         INNER JOIN tbl_malla_curricular tmc ON tmc.id = fd.id_eje_capacitacion\r\n"
				+ "WHERE tp.id_persona = :id_persona";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_persona", id_persona);

		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {

				InscripcionMateriasCursadasDTO convocatoria = mapeoMateriasPasadas(obj);
				lista.add(convocatoria);

			}
		}

		return lista;

	}

	@Override
	public List<InscripcionMateriasInsDTO> consultarMateriasInscritas(String idpersona, String plan) {

		List<InscripcionMateriasInsDTO> lista = new ArrayList<InscripcionMateriasInsDTO>();

		String consulta = "SELECT ti.id, ti.Idpersona, ti.programa, ti.asignatura, ti.groupbase, ti.idplan, "
				+ "ti.idprograma, ti.idevento, ti.nivel, ti.division, ti.profile_field_perfil, ti.bloque, "
				+ "ti.clave_asig, ti.nuevoingreso, ti.recursamiento, ti.alta, ti.semestre, ti.fecha_registro FROM tbl_inscripciones ti\r\n"
				+ "             INNER JOIN tbl_procesos_inscripcion tpi ON ti.fecha_registro >= tpi.fecha_inicio AND ti.fecha_registro <= tpi.fecha_fin\r\n"
				+ "             INNER JOIN rel_proceso_inscipcion_planesyprogramas rgp ON rgp.id_programa = ti.idprograma ANd rgp.id_plan = ti.idplan AND tpi.proceso_inscripcion_id =  rgp.id_proceso_inscripcion\r\n"
				+ "             WHERE ti.Idpersona = :idpersona  AND ti.idplan = :plan AND ti.semestre = tpi.semestre";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("idpersona", idpersona);
		query.setParameter("plan", plan);

		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {

				InscripcionMateriasInsDTO convocatoria = mapeoInscripcionMateria(obj);
				lista.add(convocatoria);

			}
		}

		return lista;
	}

	@Override
	public List<MallaAlumnoProgramaDTO> obtenerProgramasMallaAlumno(Long idPersona, Long idPlan) {
		List<MallaAlumnoProgramaDTO> lista = new ArrayList<>();

		String consulta = "SELECT\r\n"
				+ "    fd.id_programa,\r\n"
				+ "    califs.calificacion_final,\r\n"
				+ "    fd.calificacion_min_aprobatoria,\r\n"
				+ "    CASE WHEN califs.calificacion_final >= fd.calificacion_min_aprobatoria AND EXISTS (\r\n"
				+ "        SELECT 1 FROM rel_grupo_participante rgp_hist\r\n"
				+ "        INNER JOIN tbl_grupos g_hist ON g_hist.id = rgp_hist.id_grupo AND g_hist.acta_cerrada = 1\r\n"
				+ "        INNER JOIN tbl_eventos e_hist ON e_hist.id_evento = g_hist.id_evento\r\n"
				+ "        WHERE rgp_hist.id_persona_participante = :idPersona\r\n"
				+ "          AND e_hist.id_programa = fd.id_programa\r\n"
				+ "          AND rgp_hist.calificacion_final IS NOT NULL\r\n"
				+ "          AND rgp_hist.calificacion_final < fd.calificacion_min_aprobatoria\r\n"
				+ "    ) THEN 1 ELSE 0 END AS regularizada\r\n"
				+ "FROM tbl_ficha_descriptiva_programa fd\r\n"
				+ "LEFT JOIN (\r\n"
				+ "    SELECT e.id_programa, MAX(rgp.calificacion_final) AS calificacion_final\r\n"
				+ "    FROM rel_grupo_participante rgp\r\n"
				+ "    INNER JOIN tbl_grupos g ON g.id = rgp.id_grupo AND g.acta_cerrada = 1\r\n"
				+ "    INNER JOIN tbl_eventos e ON e.id_evento = g.id_evento\r\n"
				+ "    WHERE rgp.id_persona_participante = :idPersona\r\n"
				+ "      AND rgp.calificacion_final IS NOT NULL\r\n"
				+ "    GROUP BY e.id_programa\r\n"
				+ ") califs ON califs.id_programa = fd.id_programa\r\n"
				+ "WHERE fd.id_plan = :idPlan";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("idPersona", idPersona);
		query.setParameter("idPlan", idPlan);

		List<Object[]> listaQuery = query.getResultList();
		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {
				lista.add(mapProgramaMallaAlumno(obj));
			}
		}

		return lista;
	}

	@Override
	public List<IntentosAsignaturasDTO> consultarIntentosAsignaturas(String id_persona) {

		List<IntentosAsignaturasDTO> lista = new ArrayList<IntentosAsignaturasDTO>();

		String consulta = "SELECT COUNT(if(rgp.calificacion_final < fd.calificacion_min_aprobatoria, 1,0)) as intentos_reprobados,\r\n"
				+ "    tpl.id_plan id_plan,\r\n" + "    fd.id_programa id_programa\r\n" + "FROM tbl_persona tp\r\n"
				+ "         INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = tp.id_persona AND calificacion_final IS NOT NULL\r\n"
				+ "         INNER JOIN tbl_grupos tg ON tg.id = rgp.id_grupo\r\n"
				+ "         INNER JOIN tbl_eventos te ON te.id_evento = tg.id_evento\r\n"
				+ "         INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = te.id_programa\r\n"
				+ "         INNER JOIN tbl_planes tpl ON tpl.id_plan = fd.id_plan\r\n"
				+ "         INNER JOIN tbl_malla_curricular tmc ON tmc.id = fd.id_eje_capacitacion\r\n"
				+ "WHERE tp.id_persona = :id_persona and rgp.calificacion_final < fd.calificacion_min_aprobatoria group by te.id_programa";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_persona", id_persona);

		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {

				IntentosAsignaturasDTO convocatoria = mapeoIntentosAsignaturas(obj);
				lista.add(convocatoria);

			}
		}

		return lista;

	}

	@Override
	public Boolean consultarNuevoIngreso(String id_persona) {

		String consulta = "SELECT * from tbl_persona tp\r\n"
				+ "WHERE NOT EXISTS(SELECT * FROM tbl_inscripciones ti WHERE ti.Idpersona=tp.id_persona) AND id_persona=:id_persona\r\n"
				+ "  AND NOT EXISTS(SELECT * from rel_persona_bajas rpb WHERE rpb.id_persona = tp.id_persona)";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_persona", id_persona);

		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			return true;
		}

		return false;

	}

	@Override
	public List<InscripcionBajasDTO> consultarBajas(String id_persona) {

		List<InscripcionBajasDTO> lista = new ArrayList<InscripcionBajasDTO>();

		String consulta = "SELECT rpb.id_baja, rpb.id_plan, rpb.id_programa, ctb.id_tipo_baja, ctb.nombre tipo_baja, ctb.fecha_modificacion FROM rel_persona_bajas rpb\r\n"
				+ "         INNER JOIN rel_motivo_baja rmb ON rmb.id_motivo_baja = rpb.motivo_baja_id\r\n"
				+ "         INNER JOIN cat_tipo_bajas ctb ON ctb.id_tipo_baja = rmb.tipo_baja_id\r\n"
				+ "         WHERE rpb.id_persona = :id_persona";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_persona", id_persona);

		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {

				InscripcionBajasDTO convocatoria = mapeoPersonaBaja(obj);
				lista.add(convocatoria);

			}
		}

		return lista;

	}

	@Override
	public void insertarRegistro(InscripcionInsertDTO dto) {
		String sql = "INSERT INTO tbl_inscripciones (Idpersona, programa, asignatura, groupbase, idplan, idprograma, "
				+ "idevento, nivel, division, profile_field_perfil, bloque, clave_asig, nuevoingreso, "
				+ "recursamiento, alta, semestre, fecha_registro, id_proceso_inscripcion, via_registro, ticket_glpi, interbloque_pendiente) "
				+ "VALUES ( :Idpersona, :programa, :asignatura, :groupbase, :idplan, :idprograma, :idevento, "
				+ ":nivel, :division, :profileFieldPerfil, :bloque, :claveAsig, :nuevoIngreso, :recursamiento, "
				+ ":alta, :semestre, :fechaRegistro, :idProcesoInscripcion, :viaRegistro, :ticketGlpi, :interbloquePendiente)";

		entityManager.createNativeQuery(sql).setParameter("Idpersona", dto.getIdPersona())
				.setParameter("programa", dto.getPrograma()).setParameter("asignatura", dto.getAsignatura())
				.setParameter("groupbase", dto.getGroupBase()).setParameter("idplan", dto.getIdPlan())
				.setParameter("idprograma", dto.getIdPrograma()).setParameter("idevento", dto.getIdEvento())
				.setParameter("nivel", dto.getNivel()).setParameter("division", dto.getDivision())
				.setParameter("profileFieldPerfil", dto.getProfileFieldPerfil()).setParameter("bloque", dto.getBloque())
				.setParameter("claveAsig", dto.getClaveAsig()).setParameter("nuevoIngreso", dto.getNuevoIngreso())
				.setParameter("recursamiento", dto.getRecursamiento()).setParameter("alta", dto.getAlta())
				.setParameter("semestre", dto.getSemestre()).setParameter("fechaRegistro", dto.getFechaRegistro())
				.setParameter("idProcesoInscripcion", dto.getIdProcesoInscripcion())
				.setParameter("viaRegistro", dto.getViaRegistro())
                .setParameter("ticketGlpi", dto.getTicketGlpi())
                .setParameter("interbloquePendiente", dto.isInterbloquePendiente() ? 1 : 0)
				.executeUpdate();
        if(dto.isOptativa()) {
            Number id=(Number)entityManager.createNativeQuery("SELECT LAST_INSERT_ID()").getSingleResult();
            optativas().registrar(id.longValue(),dto);
        }
	}

    @Override
    public int activarInscripcionesInterbloquePorActa(Integer idGrupo) {
        String sql = "UPDATE tbl_inscripciones pendiente "
            + "JOIN tbl_ficha_descriptiva_programa subsecuente ON subsecuente.id_programa = pendiente.idprograma "
            + " AND subsecuente.id_plan = pendiente.idplan "
            + "JOIN tbl_ficha_descriptiva_programa antecedente ON antecedente.id_programa = subsecuente.id_programa_antecedente "
            + " AND antecedente.id_plan = pendiente.idplan "
            + "JOIN tbl_malla_curricular bloqueDos ON bloqueDos.id = subsecuente.id_eje_capacitacion AND bloqueDos.nombre = 'Bloque 2' "
            + "JOIN tbl_malla_curricular bloqueUno ON bloqueUno.id = antecedente.id_eje_capacitacion "
            + " AND bloqueUno.nombre = 'Bloque 1' AND bloqueUno.id_padre = bloqueDos.id_padre "
            + "JOIN tbl_dispersiones dispersion ON dispersion.id_proceso_inscripcion = pendiente.id_proceso_inscripcion "
            + "JOIN tbl_inscripciones inscripcionAntecedente ON inscripcionAntecedente.Idpersona = pendiente.Idpersona "
            + " AND inscripcionAntecedente.idplan = pendiente.idplan AND inscripcionAntecedente.idprograma = antecedente.id_programa "
            + " AND inscripcionAntecedente.id_proceso_inscripcion = pendiente.id_proceso_inscripcion "
            + "JOIN rel_dispersiones_grupo relacion ON relacion.id_dispersion = dispersion.id_dispersion AND relacion.id_grupo = :grupo "
            + "JOIN tbl_grupos grupo ON grupo.id = relacion.id_grupo AND grupo.acta_cerrada = 1 "
            + "JOIN tbl_eventos evento ON evento.id_evento = grupo.id_evento AND evento.id_evento = relacion.id_evento "
            + "JOIN tbl_ficha_descriptiva_programa cursada ON cursada.id_programa = evento.id_programa "
            + " AND " + mismaUnidad("antecedente", "cursada") + " "
            + "JOIN rel_grupo_participante participante ON participante.id_grupo = grupo.id "
            + " AND participante.id_persona_participante = pendiente.Idpersona "
            + "SET pendiente.interbloque_pendiente = 0 "
            + "WHERE pendiente.interbloque_pendiente = 1 "
            + " AND participante.calificacion_final >= CASE "
            + " WHEN COALESCE(NULLIF(TRIM(evento.calificacion_min_aprobatoria), ''), TRIM(cursada.calificacion_min_aprobatoria)) "
            + " REGEXP '^[0-9]+([.][0-9]+)?$' THEN "
            + " CAST(COALESCE(NULLIF(TRIM(evento.calificacion_min_aprobatoria), ''), TRIM(cursada.calificacion_min_aprobatoria)) AS DECIMAL(10,2)) END "
            + " AND " + participacionSinBaja("participante", "grupo", "evento", "cursada") + " "
            + " AND NOT EXISTS (SELECT 1 FROM rel_persona_bajas baja WHERE baja.id_persona = pendiente.Idpersona "
            + "   AND baja.id_proceso_inscripcion = pendiente.id_proceso_inscripcion AND baja.contabilizar = 1 "
            + "   AND (baja.id_inscripcion = pendiente.id OR (COALESCE(baja.id_inscripcion, 0) = 0 "
            + "     AND baja.id_plan = pendiente.idplan AND baja.id_programa = pendiente.idprograma)))";
        entityManager.flush();
        return entityManager.createNativeQuery(sql).setParameter("grupo", idGrupo).executeUpdate();
    }

	private InscripcionMateriasInsDTO mapeoInscripcionMateria(Object[] obj) {
		InscripcionMateriasInsDTO materia = new InscripcionMateriasInsDTO();

		materia.setId(Integer.parseInt(obj[0].toString()));
		materia.setIdPersona(obj[1] != null ? Long.valueOf(obj[1].toString()) : null);
		materia.setPrograma(obj[2] != null ? obj[2].toString() : null);
		materia.setAsignatura(obj[3].toString());
		materia.setGroupBase(obj[4].toString());
		materia.setIdPlan(Integer.parseInt(obj[5].toString()));
		materia.setIdPrograma(Integer.parseInt(obj[6].toString()));
		materia.setIdEvento(Integer.parseInt(obj[7].toString()));
		materia.setNivel(obj[8].toString());
		materia.setDivision(obj[9].toString());
		materia.setPerfil(obj[10].toString());
		materia.setBloque(obj[11].toString());
		materia.setClaveAsignatura(obj[12].toString());
		materia.setNuevoIngreso(Integer.parseInt(obj[13].toString()));
		materia.setRecursamiento(Integer.parseInt(obj[14].toString()));
		materia.setAlta(Integer.parseInt(obj[15].toString()));
		materia.setSemestre(Integer.parseInt(obj[16].toString()));
		materia.setFechaRegistro(obj[17] != null ? obj[17].toString() : null);

		return materia;
	}

	private InscripcionMateriasCursadasDTO mapeoMateriasPasadas(Object[] obj) {
		InscripcionMateriasCursadasDTO programa = new InscripcionMateriasCursadasDTO();

		programa.setPlan(obj[0].toString());
		programa.setIdPlan(Long.valueOf(obj[1].toString()));
		programa.setPrograma(obj[2].toString());
		programa.setIdPrograma(Long.valueOf(obj[3].toString()));
		programa.setSubestructura(obj[4].toString());
		programa.setEstructura(obj[5].toString());
		programa.setCalificacionFinal(Double.valueOf(obj[6].toString()));
		programa.setEstatusAprobacion(Integer.valueOf(obj[7].toString()));

		return programa;
	}

	private LimitesCargaAcademicaDTO mapearLimiteCargaAcademica(Object[] row) {
		LimitesCargaAcademicaDTO dto = new LimitesCargaAcademicaDTO();

		dto.setIdMaxMin(getIntegerValue(row[0])); // id_max_min
		dto.setPlan((String) row[1]); // plan
		dto.setIdPlan(getIntegerValue(row[2])); // id_plan
		dto.setMinProgramasPorPeriodo((String) row[3]); // min_programas_por_periodo
		dto.setMaxProgramasRegulares((String) row[4]); // max_programas_regulares
		dto.setMaxProgramasIrregulares((String) row[5]); // max_programas_irregulares
		dto.setProgramasPorPeriodo(getIntegerValue(row[6])); // programas_por_periodo

		return dto;
	}

	private InscripcionPersonaDTO mapeo(Object[] obj) {

		InscripcionPersonaDTO regresa = new InscripcionPersonaDTO();

		regresa.setIdPersona(Long.valueOf(obj[0].toString()));
		regresa.setNombreUsuario(obj[1].toString());
		regresa.setNombre(obj[2].toString());
		regresa.setPrimerApellido(obj[3].toString());
		regresa.setSegundoApellido(obj[4].toString());
		regresa.setCorreo(obj[5].toString());
		regresa.setIdPlan(Long.valueOf(obj[6].toString()));
		regresa.setPlan(obj[7].toString());
		regresa.setPrograma(obj[8].toString());
		regresa.setIdConvocatoria(Long.valueOf(obj[10].toString()));

		return regresa;
	}

	private InscripcionMateriasDTO mapeoMaterias(Object[] obj) {

		InscripcionMateriasDTO programa = new InscripcionMateriasDTO();

		programa.setClavePlan(obj[0].toString());
		programa.setClavePrograma(obj[1].toString());
		programa.setIdPlan(Long.valueOf(obj[2].toString()));
		programa.setNombrePlan(obj[3].toString());
		programa.setIdPrograma(Long.valueOf(obj[4].toString()));
		programa.setNombreTentativoPrograma(obj[5].toString());
		programa.setSubestructura(obj[6].toString());
		programa.setEstructura(obj[7].toString());
		programa.setNivelEnsenanza(obj[8].toString());
		programa.setDivision(obj[9].toString());
		programa.setTipoPrograma(obj[10].toString());
		programa.setIdProgramaAntecedente(obj[11] != null ? Long.valueOf(obj[11].toString()) : null);
		programa.setCheck(false);

		return programa;
	}

	private IntentosAsignaturasDTO mapeoIntentosAsignaturas(Object[] obj) {

		IntentosAsignaturasDTO programa = new IntentosAsignaturasDTO();

		programa.setIntentosReprobados(Long.valueOf(obj[0].toString()));
		programa.setIdPlan(Long.valueOf(obj[1].toString()));
		programa.setIdPrograma(Long.valueOf(obj[2].toString()));

		return programa;
	}

	private InscripcionBajasDTO mapeoPersonaBaja(Object[] obj) {

		InscripcionBajasDTO personaBaja = new InscripcionBajasDTO();

		personaBaja.setIdBaja(Long.valueOf(obj[0].toString()));
		personaBaja.setIdPlan(Long.valueOf(obj[1].toString()));
		personaBaja.setIdPrograma(Long.valueOf(obj[2].toString()));
		personaBaja.setIdTipoBaja(Long.valueOf(obj[3].toString()));
		personaBaja.setTipoBaja(obj[4].toString());
		personaBaja.setFechaModificacion(LocalDateTime.parse(obj[5].toString()));

		return personaBaja;
	}

	@SuppressWarnings("unchecked")
	public List<IntentosAsignaturasDTO> obtenerIntentosReprobadosPorPersona(Long idPersona) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT COUNT(DISTINCT rgp.id) AS intentos_reprobados, ");
		sql.append("       tpl.id_plan AS id_plan, ");
		sql.append("       fd.id_programa AS id_programa ");
		sql.append("FROM tbl_persona tp ");
		sql.append("INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = tp.id_persona ");
		sql.append("    AND calificacion_final IS NOT NULL ");
		sql.append("INNER JOIN tbl_grupos tg ON tg.id = rgp.id_grupo ");
		sql.append("INNER JOIN tbl_eventos te ON te.id_evento = tg.id_evento ");
		sql.append("INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = te.id_programa ");
		sql.append("INNER JOIN tbl_planes tpl ON tpl.id_plan = fd.id_plan ");
		sql.append("INNER JOIN tbl_malla_curricular tmc ON tmc.id = fd.id_eje_capacitacion ");
		sql.append("WHERE tp.id_persona = :idPersona ");
		sql.append("AND tg.acta_cerrada = 1 AND rgp.calificacion_final < fd.calificacion_min_aprobatoria ");
        sql.append("AND " + participacionSinBaja("rgp", "tg", "te", "fd") + " ");
		sql.append("GROUP BY te.id_programa");

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString()).setParameter("idPersona", idPersona)
				.getResultList();

		return mapearIntentosReprobados(resultados);
	}

	private List<IntentosAsignaturasDTO> mapearIntentosReprobados(List<Object[]> resultados) {
		return resultados.stream().map(this::mapearIntentosReprobadosDTO).collect(Collectors.toList());
	}

	private IntentosAsignaturasDTO mapearIntentosReprobadosDTO(Object[] row) {
		IntentosAsignaturasDTO dto = new IntentosAsignaturasDTO();

		dto.setIntentosReprobados(getLongValue(row[0])); // COUNT(IF(...))
		dto.setIdPlan(getLongValue(row[1])); // tpl.id_plan
		dto.setIdPrograma(getLongValue(row[2])); // fd.id_programa

		return dto;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<InscripcionMateriasDTO> obtenerMateriasPorPeriodoInscripcion(Long idPlan, Date fechaActual,
			Long idConvocatoria) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ");
		sql.append("    tp.identificador AS clave_plan, ");
		sql.append("    tfd.identificador_final AS clave_programa, ");
		sql.append("    tp.id_plan AS id_plan, ");
		sql.append("    tp.nombre AS nombre_plan, ");
		sql.append("    tfd.id_programa AS id_programa, ");
		sql.append("    tfd.nombre_tentativo AS programa, ");
		sql.append("    tmc.nombre AS subestructura, ");
		sql.append(
				"    (SELECT tmc2.nombre FROM tbl_malla_curricular tmc2 WHERE tmc2.id = tmc.id_padre) AS estructura, ");
		sql.append("    cne.nombre AS nivel_ensenanza, ");
		sql.append("    cdp.nombre AS division, ");
		sql.append("    tfd.tipo AS tipo_programa, ");
		sql.append("    tfd.id_programa_antecedente AS seriada, ");
		sql.append("    (SELECT antecedente.nombre_tentativo FROM tbl_ficha_descriptiva_programa antecedente ");
		sql.append("     WHERE antecedente.id_programa = tfd.id_programa_antecedente) AS nombre_antecedente, ");
		sql.append("    tpi.semestre AS periodo, ");
		sql.append("    tpi.perfil AS perfil, ");
		sql.append("    (SELECT pi.nombre_periodo FROM tbl_periodos_inscripcion pi ");
		sql.append("     WHERE tpi.fecha_inicio >= pi.fecha_inicio AND tpi.fecha_inicio <= pi.fecha_finalizacion ");
		sql.append("     ORDER BY pi.fecha_inicio DESC, pi.id_periodo DESC LIMIT 1) AS periodo_academico, ");
		sql.append("    tpi.proceso_inscripcion_id AS proceso_inscripcion_id, ");
        sql.append("    CASE WHEN tmc.nombre = 'Bloque 2' AND EXISTS (");
        sql.append("        SELECT 1 FROM tbl_ficha_descriptiva_programa antecedente ");
        sql.append("        JOIN tbl_malla_curricular bloque ON bloque.id = antecedente.id_eje_capacitacion ");
        sql.append("        WHERE antecedente.id_programa = tfd.id_programa_antecedente ");
        sql.append("          AND antecedente.id_plan = tfd.id_plan ");
        sql.append("          AND bloque.id_padre = tmc.id_padre AND bloque.nombre = 'Bloque 1' ");
        sql.append("    ) THEN 1 ELSE 0 END AS seriacion_interbloque, ");
        sql.append("    CASE WHEN EXISTS (");
        sql.append("        SELECT 1 FROM tbl_ficha_descriptiva_programa antecedente ");
        sql.append("        JOIN tbl_malla_curricular bloque ON bloque.id = antecedente.id_eje_capacitacion ");
        sql.append("        JOIN tbl_malla_curricular anterior ON anterior.id = bloque.id_padre ");
        sql.append("        JOIN tbl_malla_curricular siguiente ON 1 = 1 ");
        sql.append("        WHERE antecedente.id_programa = tfd.id_programa_antecedente AND antecedente.id_plan = tfd.id_plan ");
        sql.append("          AND siguiente.id = tmc.id_padre ");
        sql.append("          AND LOWER(TRIM(anterior.nombre)) REGEXP '^semestre [0-9]+$' ");
        sql.append("          AND LOWER(TRIM(siguiente.nombre)) REGEXP '^semestre [0-9]+$' ");
        sql.append("          AND CAST(SUBSTRING_INDEX(TRIM(siguiente.nombre), ' ', -1) AS UNSIGNED) ");
        sql.append("              = CAST(SUBSTRING_INDEX(TRIM(anterior.nombre), ' ', -1) AS UNSIGNED) + 1 ");
        sql.append("    ) THEN 1 ELSE 0 END AS seriacion_intersemestral ");
		sql.append("FROM tbl_procesos_inscripcion tpi ");
		sql.append("JOIN rel_proceso_inscipcion_planesyprogramas rpip ON rpip.id_plan = :idPlanInfopersona ");
		sql.append("    AND tpi.proceso_inscripcion_id = rpip.id_proceso_inscripcion ");
		sql.append("JOIN tbl_planes tp ON tp.id_plan = rpip.id_plan ");
		sql.append("JOIN tbl_ficha_descriptiva_programa tfd ON tfd.id_plan = tp.id_plan ");
		sql.append("    AND rpip.id_programa = tfd.id_programa ");
		sql.append("JOIN tbl_malla_curricular tmc ON tmc.id = tfd.id_eje_capacitacion ");
		sql.append("JOIN cat_nivel_ensenanza_programa cne ON cne.id = tp.id_nivel_ensenanza ");
		sql.append("JOIN cat_divisiones_plan cdp ON cdp.id = tp.id_divisiones_plan ");
		sql.append(
				"WHERE tpi.estatus=1 AND :fechaActual BETWEEN tpi.fecha_inicio AND tpi.fecha_fin AND tpi.convocatoria_id = :idConvocatoria ");
		sql.append("ORDER BY estructura ASC, subestructura ASC, programa ASC");

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString())
				.setParameter("idPlanInfopersona", idPlan).setParameter("fechaActual", fechaActual)
				.setParameter("idConvocatoria", idConvocatoria).getResultList();

		return mapearResultados(resultados);
	}

	/**
	 * Obtiene la primera oferta posterior publicada. A diferencia de la oferta
	 * vigente, esta consulta es informativa: durante cursamiento permite
	 * proyectar el siguiente periodo sin volver seleccionable la carga actual.
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<InscripcionMateriasDTO> obtenerMateriasPorSiguientePeriodoInscripcion(Long idPlan, Date fechaActual,
			Long idConvocatoria) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ");
		sql.append("    tp.identificador AS clave_plan, ");
		sql.append("    tfd.identificador_final AS clave_programa, ");
		sql.append("    tp.id_plan AS id_plan, ");
		sql.append("    tp.nombre AS nombre_plan, ");
		sql.append("    tfd.id_programa AS id_programa, ");
		sql.append("    tfd.nombre_tentativo AS programa, ");
		sql.append("    tmc.nombre AS subestructura, ");
		sql.append("    (SELECT tmc2.nombre FROM tbl_malla_curricular tmc2 WHERE tmc2.id = tmc.id_padre) AS estructura, ");
		sql.append("    cne.nombre AS nivel_ensenanza, ");
		sql.append("    cdp.nombre AS division, ");
		sql.append("    tfd.tipo AS tipo_programa, ");
		sql.append("    tfd.id_programa_antecedente AS seriada, ");
		sql.append("    (SELECT antecedente.nombre_tentativo FROM tbl_ficha_descriptiva_programa antecedente ");
		sql.append("     WHERE antecedente.id_programa = tfd.id_programa_antecedente) AS nombre_antecedente, ");
		sql.append("    tpi.semestre AS periodo, ");
		sql.append("    tpi.perfil AS perfil, ");
		sql.append("    (SELECT pi.nombre_periodo FROM tbl_periodos_inscripcion pi ");
		sql.append("     WHERE tpi.fecha_inicio >= pi.fecha_inicio AND tpi.fecha_inicio <= pi.fecha_finalizacion ");
		sql.append("     ORDER BY pi.fecha_inicio DESC, pi.id_periodo DESC LIMIT 1) AS periodo_academico, ");
		sql.append("    tpi.proceso_inscripcion_id AS proceso_inscripcion_id, ");
        sql.append("    CASE WHEN tmc.nombre = 'Bloque 2' AND EXISTS (");
        sql.append("        SELECT 1 FROM tbl_ficha_descriptiva_programa antecedente ");
        sql.append("        JOIN tbl_malla_curricular bloque ON bloque.id = antecedente.id_eje_capacitacion ");
        sql.append("        WHERE antecedente.id_programa = tfd.id_programa_antecedente ");
        sql.append("          AND antecedente.id_plan = tfd.id_plan ");
        sql.append("          AND bloque.id_padre = tmc.id_padre AND bloque.nombre = 'Bloque 1' ");
        sql.append("    ) THEN 1 ELSE 0 END AS seriacion_interbloque, ");
        sql.append("    CASE WHEN EXISTS (");
        sql.append("        SELECT 1 FROM tbl_ficha_descriptiva_programa antecedente ");
        sql.append("        JOIN tbl_malla_curricular bloque ON bloque.id = antecedente.id_eje_capacitacion ");
        sql.append("        JOIN tbl_malla_curricular anterior ON anterior.id = bloque.id_padre ");
        sql.append("        JOIN tbl_malla_curricular siguiente ON 1 = 1 ");
        sql.append("        WHERE antecedente.id_programa = tfd.id_programa_antecedente AND antecedente.id_plan = tfd.id_plan ");
        sql.append("          AND siguiente.id = tmc.id_padre ");
        sql.append("          AND LOWER(TRIM(anterior.nombre)) REGEXP '^semestre [0-9]+$' ");
        sql.append("          AND LOWER(TRIM(siguiente.nombre)) REGEXP '^semestre [0-9]+$' ");
        sql.append("          AND CAST(SUBSTRING_INDEX(TRIM(siguiente.nombre), ' ', -1) AS UNSIGNED) ");
        sql.append("              = CAST(SUBSTRING_INDEX(TRIM(anterior.nombre), ' ', -1) AS UNSIGNED) + 1 ");
        sql.append("    ) THEN 1 ELSE 0 END AS seriacion_intersemestral ");
		sql.append("FROM tbl_procesos_inscripcion tpi ");
		sql.append("JOIN rel_proceso_inscipcion_planesyprogramas rpip ON rpip.id_plan = :idPlanInfopersona ");
		sql.append("    AND tpi.proceso_inscripcion_id = rpip.id_proceso_inscripcion ");
		sql.append("JOIN tbl_planes tp ON tp.id_plan = rpip.id_plan ");
		sql.append("JOIN tbl_ficha_descriptiva_programa tfd ON tfd.id_plan = tp.id_plan ");
		sql.append("    AND rpip.id_programa = tfd.id_programa ");
		sql.append("JOIN tbl_malla_curricular tmc ON tmc.id = tfd.id_eje_capacitacion ");
		sql.append("JOIN cat_nivel_ensenanza_programa cne ON cne.id = tp.id_nivel_ensenanza ");
		sql.append("JOIN cat_divisiones_plan cdp ON cdp.id = tp.id_divisiones_plan ");
		sql.append("WHERE tpi.proceso_inscripcion_id = ( ");
		sql.append("    SELECT siguiente.proceso_inscripcion_id ");
		sql.append("    FROM tbl_procesos_inscripcion siguiente ");
		sql.append("    JOIN rel_proceso_inscipcion_planesyprogramas siguiente_rel ");
		sql.append("      ON siguiente_rel.id_proceso_inscripcion = siguiente.proceso_inscripcion_id ");
		sql.append("     AND siguiente_rel.id_plan = :idPlanInfopersona ");
		sql.append("    WHERE siguiente.convocatoria_id = :idConvocatoria ");
		sql.append("      AND siguiente.fecha_inicio > :fechaActual ");
		sql.append("    ORDER BY siguiente.fecha_inicio ASC, siguiente.proceso_inscripcion_id ASC ");
		sql.append("    LIMIT 1 ");
		sql.append(") ");
		sql.append("ORDER BY estructura ASC, subestructura ASC, programa ASC");

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString())
				.setParameter("idPlanInfopersona", idPlan).setParameter("fechaActual", fechaActual)
				.setParameter("idConvocatoria", idConvocatoria).getResultList();

		return mapearResultados(resultados);
	}

	/**
	 * Mapea los resultados de Object[] a InscripcionMateriasDTO
	 */
	private List<InscripcionMateriasDTO> mapearResultados(List<Object[]> resultados) {
		return resultados.stream().map(this::mapearArrayADTO).collect(Collectors.toList());
	}

	/**
	 * Convierte un Object[] en InscripcionMateriasDTO El orden debe coincidir
	 * exactamente con el SELECT de la consulta
	 */
	private InscripcionMateriasDTO mapearArrayADTO(Object[] row) {
		InscripcionMateriasDTO dto = new InscripcionMateriasDTO();

		dto.setClavePlan((String) row[0]); // tp.identificador
		dto.setClavePrograma((String) row[1]); // tfd.identificador_final
		dto.setIdPlan(getLongValue(row[2])); // tp.id_plan
		dto.setNombrePlan((String) row[3]); // tp.nombre
		dto.setIdPrograma(getLongValue(row[4])); // tfd.id_programa
		dto.setNombreTentativoPrograma((String) row[5]); // tfd.nombre_tentativo
		dto.setSubestructura((String) row[6]); // tmc.nombre
		dto.setEstructura((String) row[7]); // subconsulta tmc2.nombre
		dto.setNivelEnsenanza((String) row[8]); // cne.nombre
		dto.setDivision((String) row[9]); // cdp.nombre
		dto.setTipoPrograma((String) row[10]); // tfd.tipo
		dto.setIdProgramaAntecedente(getLongValue(row[11])); // tfd.id_programa_antecedente
		dto.setNombreProgramaAntecedente((String) row[12]); // antecedente.nombre_tentativo
		dto.setCheck(false); // Valor por defecto
		dto.setPeriodo(getIntegerValue(row[13])); // tpi.semestre
		dto.setPerfil((String) row[14]); // tpi.perfil
		dto.setPeriodoAcademico((String) row[15]); // tbl_periodos_inscripcion.nombre_periodo
		dto.setIdProcesoInscripcion(getLongValue(row[16])); // tpi.proceso_inscripcion_id
        dto.setSeriacionInterbloque(Integer.valueOf(1).equals(getIntegerValue(row[17])));
        dto.setSeriacionIntersemestral(Integer.valueOf(1).equals(getIntegerValue(row[18])));

		return dto;
	}

	/**
	 * Helper method para convertir Number a Long de forma segura
	 */
	private Long getLongValue(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof Number) {
			return ((Number) value).longValue();
		}
		return null;
	}

	@Override
	public Integer obtenerSemestreBajaTemporalPendiente(Long idPersona, Long idPlan) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT MIN(CAST(SUBSTRING_INDEX(TRIM(semestre.nombre), ' ', -1) AS UNSIGNED)) ");
		sql.append("FROM rel_persona_bajas baja ");
		sql.append("JOIN rel_motivo_baja motivo ON motivo.id_motivo_baja = baja.motivo_baja_id ");
		sql.append("JOIN tbl_ficha_descriptiva_programa materia ON materia.id_programa = baja.id_programa AND materia.id_plan = baja.id_plan ");
		sql.append("JOIN tbl_ficha_descriptiva_programa destino ON destino.id_plan = :idPlan ");
		sql.append(" AND " + mismaUnidad("destino", "materia") + " ");
		sql.append("JOIN tbl_malla_curricular bloque ON bloque.id = destino.id_eje_capacitacion ");
		sql.append("JOIN tbl_malla_curricular semestre ON semestre.id = bloque.id_padre ");
		sql.append("LEFT JOIN tbl_periodos_inscripcion periodo ON periodo.id_periodo = baja.id_periodo ");
		sql.append("LEFT JOIN tbl_eventos origen ON origen.id_evento = baja.id_evento ");
		sql.append("WHERE baja.id_persona = :idPersona ");
		sql.append("AND baja.contabilizar = 1 AND motivo.tipo_baja_id IN (2,7,8) AND motivo.tipo_baja_id IN (" + tiposBajaInscripcion("CON_UD") + ") ");
        sql.append("AND " + periodoBajaCompatible("baja", "origen") + " ");
        sql.append("AND EXISTS (SELECT 1 FROM rel_grupo_participante bp JOIN tbl_grupos bg ON bg.id=bp.id_grupo ");
        sql.append(" WHERE bp.id_persona_participante=baja.id_persona AND bg.id=baja.id_grupo AND bg.id_evento=baja.id_evento) ");
		sql.append("AND TRIM(semestre.nombre) REGEXP '[1-9][0-9]*$' ");
		sql.append("AND NOT EXISTS ( ");
		sql.append(" SELECT 1 FROM rel_grupo_participante participacion ");
		sql.append(" JOIN tbl_grupos grupo ON grupo.id = participacion.id_grupo ");
		sql.append(" JOIN tbl_eventos evento ON evento.id_evento = grupo.id_evento ");
		sql.append(" JOIN tbl_ficha_descriptiva_programa aprobada ON aprobada.id_programa = evento.id_programa ");
		sql.append(" WHERE participacion.id_persona_participante = baja.id_persona ");
		sql.append(" AND grupo.acta_cerrada = 1 AND participacion.calificacion_final >= aprobada.calificacion_min_aprobatoria ");
		sql.append(" AND " + mismaUnidad("aprobada", "materia") + " ");
		String periodoBaja = "COALESCE(periodo.nombre_periodo, SUBSTRING_INDEX(origen.cve_evento_cap, '-', -2))";
		String periodoAprobacion = "SUBSTRING_INDEX(evento.cve_evento_cap, '-', -2)";
		sql.append(" AND " + periodoBaja + " REGEXP '^[0-9]{4}-[0-9]+$' ");
		sql.append(" AND " + periodoAprobacion + " REGEXP '^[0-9]{4}-[0-9]+$' ");
		sql.append(" AND " + ordenPeriodoAcademico(periodoAprobacion) + " > " + ordenPeriodoAcademico(periodoBaja));
		// Un NP con nota numérica residual no acredita la UD ni resuelve otra baja.
		sql.append(" AND NOT EXISTS (SELECT 1 FROM rel_persona_bajas otra ");
		sql.append(" JOIN rel_motivo_baja motivoOtra ON motivoOtra.id_motivo_baja = otra.motivo_baja_id ");
		sql.append(" WHERE otra.id_persona = baja.id_persona AND otra.contabilizar = 1 ");
		sql.append(" AND motivoOtra.tipo_baja_id IN (" + tiposBajaInscripcion("CON_UD") + ") AND otra.id_evento = evento.id_evento ");
		sql.append(" AND otra.id_grupo = grupo.id AND otra.id_programa = aprobada.id_programa ");
		sql.append(" AND otra.id_plan = aprobada.id_plan AND " + periodoBajaCompatible("otra", "evento") + ") ");
		sql.append(") ");

		List<?> resultados = entityManager.createNativeQuery(sql.toString())
				.setParameter("idPersona", idPersona).setParameter("idPlan", idPlan).getResultList();
		return resultados.isEmpty() ? null : getIntegerValue(resultados.get(0));
	}

	private String ordenPeriodoAcademico(String periodo) {
		return "(CAST(SUBSTRING_INDEX(" + periodo + ", '-', 1) AS UNSIGNED) * 1000"
				+ " + CAST(SUBSTRING_INDEX(" + periodo + ", '-', -1) AS UNSIGNED))";
	}

	@Override
    public Boolean esEstudianteRegular(Long idPersona, Long idPlan) {
        // La regularidad no depende de que una UD histórica tenga ubicación en la malla actual.
        String sql="SELECT CASE WHEN EXISTS(SELECT 1 FROM rel_grupo_participante gp "
            + "JOIN tbl_grupos g ON g.id=gp.id_grupo JOIN tbl_eventos e ON e.id_evento=g.id_evento "
            + "JOIN tbl_ficha_descriptiva_programa f ON f.id_programa=e.id_programa "
            + "WHERE gp.id_persona_participante=:persona AND g.acta_cerrada=1 AND gp.calificacion_final<f.calificacion_min_aprobatoria "
            + "AND (f.id_plan=:plan OR EXISTS(SELECT 1 FROM tbl_ficha_descriptiva_programa destino "
            + "WHERE destino.id_plan=:plan AND "+mismaUnidad("destino","f")+")) "
            + "AND "+participacionSinBaja("gp","g","e","f")+" AND "+optativas().sinRegistroAdicional("gp.id_persona_participante","e.id_evento","f.id_programa")
            + " AND NOT EXISTS(SELECT 1 FROM rel_grupo_participante ap JOIN tbl_grupos ag ON ag.id=ap.id_grupo "
            + "JOIN tbl_eventos ae ON ae.id_evento=ag.id_evento JOIN tbl_ficha_descriptiva_programa af ON af.id_programa=ae.id_programa "
            + "WHERE ap.id_persona_participante=gp.id_persona_participante AND ag.acta_cerrada=1 AND ap.calificacion_final>=af.calificacion_min_aprobatoria "
            + "AND "+mismaUnidad("af","f")+" AND "+participacionSinBaja("ap","ag","ae","af")+")) THEN 0 ELSE 1 END";
        Number regular=(Number)entityManager.createNativeQuery(sql).setParameter("persona",idPersona).setParameter("plan",idPlan).getSingleResult();
        return regular.intValue()==1 && obtenerAdeudosOptativasAdicionales(idPersona,idPlan).isEmpty();
    }

	private Integer getIntegerValue(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof Boolean) {
			return Boolean.TRUE.equals(value) ? 1 : 0;
		}
		if (value instanceof Number) {
			return ((Number) value).intValue();
		}
		return null;
	}

	@Override
	public Boolean esEstudianteNuevoIngreso(Long idPersona, Long idPlan) {

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT COUNT(tp.id_persona) ");
		sql.append("FROM tbl_persona tp ");
		sql.append("WHERE NOT EXISTS( ");
		sql.append("    SELECT 1 ");
		sql.append("    FROM tbl_inscripciones ti ");
		sql.append("    WHERE ti.Idpersona = tp.id_persona ");
		sql.append("    AND ti.idplan = :idPlan ");
		sql.append("    AND ti.interbloque_pendiente = 0 ");
		sql.append(") ");
		sql.append("AND tp.id_persona = :idPersona ");
		sql.append("AND NOT EXISTS( ");
		sql.append("    SELECT 1 ");
		sql.append("    FROM rel_persona_bajas rpb ");
		sql.append("    WHERE rpb.id_persona = tp.id_persona ");
		sql.append("    AND rpb.id_plan = :idPlan AND rpb.contabilizar=1 ");
        sql.append(" AND EXISTS (SELECT 1 FROM rel_motivo_baja mn WHERE mn.id_motivo_baja=rpb.motivo_baja_id AND ((rpb.id_programa>0 AND mn.tipo_baja_id IN (" + tiposBajaInscripcion("CON_UD") + ")) OR (COALESCE(rpb.id_programa,0)=0 AND mn.tipo_baja_id IN (" + tiposBajaInscripcion("SIN_UD") + ") AND EXISTS (SELECT 1 FROM tbl_periodos_inscripcion bp WHERE bp.id_periodo=rpb.id_periodo)))) ");
		sql.append(")");

		List<?> resultados = entityManager.createNativeQuery(sql.toString()).setParameter("idPersona", idPersona)
				.setParameter("idPlan", idPlan).getResultList();

		// Si no hay resultados, retorna false (no es nuevo ingreso)
		if (resultados.isEmpty()) {
			return false;
		}

		// Obtener el count directamente
		Object resultado = resultados.get(0);
		Long count = getLongValue(resultado);

		// Retorna true si count > 0 (es nuevo ingreso), false si count = 0
		return count != null && count > 0;
	}

	@Override
	public Boolean tienePrimerSemestrePendiente(Long idPersona, Long idPlan) {
		String sql = "SELECT CASE WHEN EXISTS (SELECT 1 FROM tbl_inscripciones ti "
				+ "WHERE ti.Idpersona=:idPersona AND ti.idplan=:idPlan) "
				+ "AND NOT EXISTS (SELECT 1 FROM tbl_inscripciones ti "
				+ "WHERE ti.Idpersona=:idPersona AND ti.idplan=:idPlan AND ti.semestre=1) "
				+ "THEN 1 ELSE 0 END";
		Object resultado = entityManager.createNativeQuery(sql).setParameter("idPersona", idPersona)
				.setParameter("idPlan", idPlan).getSingleResult();
		return Integer.valueOf(1).equals(getIntegerValue(resultado));
	}

	@Override
	public void bloquearPersonaParaInscripcion(Long idPersona) {
		// Existe aun cuando el estudiante no tiene ninguna inscripción; permite
		// bloquear también dos intentos concurrentes de primera inscripción.
		entityManager.createNativeQuery("SELECT id_persona FROM tbl_persona WHERE id_persona = :idPersona FOR UPDATE")
				.setParameter("idPersona", idPersona).getSingleResult();
	}

	@Override
	public boolean personaActivaParaInscripcion(Long idPersona) {
		Object cantidad = entityManager.createNativeQuery(
				"SELECT COUNT(*) FROM tbl_persona WHERE id_persona = :idPersona AND activo = 1")
				.setParameter("idPersona", idPersona).getSingleResult();
		return getLongValue(cantidad) > 0L;
	}

	@Override
	public Boolean procesoVigenteParaInscripcion(Long proceso, Long plan, Long convocatoria, Date fecha, boolean bloquear) {
		if (proceso == null || plan == null || convocatoria == null || fecha == null) return false;
		String sql = "SELECT p.proceso_inscripcion_id FROM tbl_procesos_inscripcion p "
				+ "WHERE p.proceso_inscripcion_id=:proceso AND p.estatus=1 AND p.convocatoria_id=:convocatoria "
				+ "AND :fecha BETWEEN p.fecha_inicio AND p.fecha_fin "
				+ "AND EXISTS(SELECT 1 FROM rel_proceso_inscipcion_planesyprogramas r "
				+ "WHERE r.id_proceso_inscripcion=p.proceso_inscripcion_id AND r.id_plan=:plan)"
				+ (bloquear ? " FOR UPDATE" : "");
		return !entityManager.createNativeQuery(sql).setParameter("proceso", proceso).setParameter("plan", plan)
				.setParameter("convocatoria", convocatoria).setParameter("fecha", fecha).getResultList().isEmpty();
	}

	@Override
	public Boolean existeInscripcionEnProceso(Long idPersona, Long idProcesoInscripcion) {
		String sql = "SELECT ti.id FROM tbl_inscripciones ti "
				+ "JOIN tbl_procesos_inscripcion proceso ON proceso.proceso_inscripcion_id = :idProceso "
				+ "AND ti.fecha_registro >= proceso.fecha_inicio AND ti.fecha_registro <= proceso.fecha_fin "
				+ "WHERE ti.Idpersona = :idPersona";
		return !entityManager.createNativeQuery(sql).setParameter("idPersona", idPersona)
				.setParameter("idProceso", idProcesoInscripcion).setMaxResults(1).getResultList().isEmpty();
	}

	@Override
	public Boolean existeInscripcionPrevia(Long idPersona, Long idPlanPersona, Long idConvocatoriaPersona,
			Date fechaActual) {

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT tpi.proceso_inscripcion_id ");
		sql.append("FROM tbl_inscripciones ti ");
		sql.append(
				"INNER JOIN tbl_procesos_inscripcion tpi ON ti.fecha_registro >= tpi.fecha_inicio AND ti.fecha_registro <= tpi.fecha_fin ");
		sql.append(
				"INNER JOIN rel_proceso_inscipcion_planesyprogramas rgp ON rgp.id_programa = ti.idprograma AND rgp.id_plan = ti.idplan AND tpi.proceso_inscripcion_id = rgp.id_proceso_inscripcion ");
		sql.append("WHERE :fechaActual BETWEEN tpi.fecha_inicio AND tpi.fecha_fin ");
		sql.append("AND tpi.convocatoria_id = :idConvocatoriaPersona ");
		sql.append("AND ti.Idpersona = :idPersona ");
		sql.append("AND ti.idplan = :idPlanPersona ");
		sql.append("AND tpi.estatus = 1");

		List<?> resultados = entityManager.createNativeQuery(sql.toString()).setParameter("idPersona", idPersona)
				.setParameter("idPlanPersona", idPlanPersona)
				.setParameter("idConvocatoriaPersona", idConvocatoriaPersona).setParameter("fechaActual", fechaActual)
				.getResultList();

		return !resultados.isEmpty();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<InscripcionMateriasCursadasDTO> obtenerMateriasCursadas(Long idPersona) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ");
		sql.append("    tpl.nombre AS plan, ");
		sql.append("    tpl.id_plan AS id_plan, ");
		sql.append("    fd.nombre_tentativo AS programa, ");
		sql.append("    fd.id_programa AS id_programa, ");
		sql.append("    fd.cve_programa AS clave_programa, ");
		sql.append("    tmc.nombre AS subestructura, ");
		sql.append(
				"    (SELECT tmc2.nombre FROM tbl_malla_curricular tmc2 WHERE tmc2.id = tmc.id_padre) AS estructura, ");
		sql.append("    rgp.calificacion_final AS calificacion_final, ");
		sql.append("    IF(rgp.calificacion_final >= fd.calificacion_min_aprobatoria, 1, 0) AS estatus_aprobacion, ");
		sql.append("    fd.creditos AS creditos, ");
        sql.append("    fd.tipo AS tipoPrograma, NOT (" + optativas().sinRegistroAdicional("tp.id_persona","te.id_evento","fd.id_programa") + ") AS optativa_adicional, tg.acta_cerrada ");
		sql.append("FROM tbl_persona tp ");
		sql.append(
				"INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = tp.id_persona AND calificacion_final IS NOT NULL ");
		sql.append("INNER JOIN tbl_grupos tg ON tg.id = rgp.id_grupo ");
		sql.append("INNER JOIN tbl_eventos te ON te.id_evento = tg.id_evento ");
		sql.append("INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = te.id_programa ");
		sql.append("INNER JOIN tbl_planes tpl ON tpl.id_plan = fd.id_plan ");
		sql.append("INNER JOIN tbl_malla_curricular tmc ON tmc.id = fd.id_eje_capacitacion ");
		sql.append("WHERE tp.id_persona = :idPersona AND tg.acta_cerrada=1 AND " + participacionSinBaja("rgp","tg","te","fd"));

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString()).setParameter("idPersona", idPersona)
				.getResultList();

		List<InscripcionMateriasCursadasDTO> listaDTO = new ArrayList<>();

		for (Object[] row : resultados) {
			listaDTO.add(mapearInscripcionMateriasCursadas(row));
		}

		return listaDTO;
	}

	private InscripcionMateriasCursadasDTO mapearInscripcionMateriasCursadas(Object[] row) {
		InscripcionMateriasCursadasDTO dto = new InscripcionMateriasCursadasDTO();
		dto.setPlan((String) row[0]);
		dto.setIdPlan(getLongValue(row[1]));
		dto.setPrograma((String) row[2]);
		dto.setIdPrograma(getLongValue(row[3]));
		dto.setClavePrograma((String) row[4]);
		dto.setSubestructura((String) row[5]);
		dto.setEstructura((String) row[6]);
		dto.setCalificacionFinal(getDoubleValue(row[7]));
		dto.setEstatusAprobacion(getIntegerValue(row[8]));
		dto.setCreditos(getIntegerValue(row[9]));
		dto.setTipoPrograma((String)(row[10]));
        dto.setOptativaAdicional(Integer.valueOf(1).equals(getIntegerValue(row[11])));
        dto.setActaCerrada(Integer.valueOf(1).equals(getIntegerValue(row[12])));

		return dto;
	}

	private Double getDoubleValue(Object value) {
		if (value == null)
			return null;
		if (value instanceof Number) {
			return ((Number) value).doubleValue();
		}
		if (value instanceof String) {
			String text = ((String) value).trim();
			if (text.isEmpty()) {
				return null;
			}
			try {
				return Double.valueOf(text);
			} catch (NumberFormatException ex) {
				return null;
			}
		}
		return null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<InscripcionMateriasReprobadasDTO> obtenerMateriasCursadasReprobadas(Long idPersona, Long idPlan) {

		StringBuilder sql = new StringBuilder();
		sql.append(
				"SELECT COUNT(DISTINCT rgp.id) AS intentos_reprobados, ");
		sql.append("       destino.id_plan AS id_plan, ");
		sql.append("       destino.id_programa AS id_programa, ");
		sql.append("       destino.cve_programa AS clave_programa, ");
		sql.append("       tmc.nombre AS subestructura, ");
		sql.append("       ( ");
		sql.append("        	SELECT ");
		sql.append("        		tmc2.nombre ");
		sql.append("        	FROM ");
		sql.append("        		tbl_malla_curricular tmc2");
		sql.append("        	WHERE ");
		sql.append("        		tmc2.id = tmc.id_padre");
		sql.append("       ) AS estructura, ");
		sql.append("       destino.id_programa_antecedente AS id_programa_antecedente, ");
		sql.append("       destino.nombre_tentativo AS nombrePrograma, ");
		sql.append("       destino.tipo AS tipo, ");
		// La identidad del adeudo se conserva, junto con la variante del intento reprobado más reciente.
		sql.append("       CAST(SUBSTRING_INDEX(GROUP_CONCAT(fd.id_programa ");
		sql.append("           ORDER BY COALESCE(te.fecha_final, te.fecha_inicial, rgp.fecha_registro) DESC, rgp.id DESC), ");
		sql.append("           ',', 1) AS UNSIGNED) AS id_programa_reprobado ");
		sql.append("FROM tbl_persona tp ");
		sql.append(
				"INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = tp.id_persona AND rgp.calificacion_final IS NOT NULL ");
		sql.append("INNER JOIN tbl_grupos tg ON tg.id = rgp.id_grupo ");
		sql.append("INNER JOIN tbl_eventos te ON te.id_evento = tg.id_evento ");
		sql.append("INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = te.id_programa ");
        // P1-09: una deuda por identidad del plan destino; los intentos siguen siendo participaciones reales.
        // Se conserva la equivalencia por nombre del flujo existente, sin crear equivalencias nuevas.
        // Nombres vacíos no se fusionan: sólo se permite la misma UD del plan solicitado.
        sql.append("INNER JOIN tbl_ficha_descriptiva_programa destino ON destino.id_programa = ( ");
        sql.append(" SELECT MIN(candidata.id_programa) FROM tbl_ficha_descriptiva_programa candidata ");
        sql.append(" WHERE candidata.id_plan = :idPlan AND ( ");
        sql.append(" (NULLIF(TRIM(fd.nombre_tentativo), '') IS NOT NULL ");
        sql.append(" AND LOWER(TRIM(candidata.nombre_tentativo)) = LOWER(TRIM(fd.nombre_tentativo))) ");
        sql.append(" OR candidata.id_programa = fd.id_programa)) ");
        sql.append("INNER JOIN tbl_malla_curricular tmc ON tmc.id = destino.id_eje_capacitacion ");
		sql.append("WHERE tp.id_persona = :id_persona ");
		sql.append("  AND tg.acta_cerrada = 1 AND rgp.calificacion_final < fd.calificacion_min_aprobatoria ");
        sql.append(" AND " + optativas().sinRegistroAdicional("rgp.id_persona_participante","te.id_evento","fd.id_programa") + " ");
		sql.append("  AND (fd.id_plan = :idPlan OR EXISTS( ");
		sql.append("      SELECT 1 FROM tbl_ficha_descriptiva_programa fdPlan ");
		sql.append("      WHERE fdPlan.id_plan = :idPlan ");
		sql.append("        AND " + mismaUnidad("fdPlan", "fd") + " ");
		sql.append("  )) ");
		sql.append("  AND NOT EXISTS( ");
		sql.append("      SELECT 1 FROM rel_persona_bajas rpb ");
		sql.append("      INNER JOIN rel_motivo_baja rmb ON rmb.id_motivo_baja = rpb.motivo_baja_id ");
		sql.append("      WHERE rpb.id_persona = rgp.id_persona_participante ");
		sql.append("        AND rpb.contabilizar = 1 AND rmb.tipo_baja_id IN (" + tiposBajaInscripcion("CON_UD") + ") ");
		sql.append("        AND rpb.id_plan = fd.id_plan AND rpb.id_programa = fd.id_programa ");
		sql.append("        AND rpb.id_evento = te.id_evento AND rpb.id_grupo = tg.id AND " + periodoBajaCompatible("rpb", "te") + " ");
		sql.append("  ) ");
		sql.append("  AND NOT EXISTS( ");
		sql.append("      SELECT 1 ");
		sql.append("      FROM rel_grupo_participante rgp2 ");
		sql.append("      INNER JOIN tbl_grupos tg2 ON tg2.id = rgp2.id_grupo ");
		sql.append("      INNER JOIN tbl_eventos te2 ON te2.id_evento = tg2.id_evento ");
		sql.append("      INNER JOIN tbl_ficha_descriptiva_programa fd2 ON fd2.id_programa = te2.id_programa ");
		sql.append("      WHERE " + mismaUnidad("fd2", "fd") + " ");
		sql.append("        AND tg2.acta_cerrada = 1 AND rgp2.calificacion_final >= fd2.calificacion_min_aprobatoria ");
        sql.append(" AND " + participacionSinBaja("rgp2","tg2","te2","fd2") + " ");
		sql.append("        AND rgp2.id_persona_participante = rgp.id_persona_participante ");
		sql.append("  ) ");
		sql.append("GROUP BY destino.id_plan, destino.id_programa, destino.cve_programa, tmc.nombre, tmc.id_padre, destino.id_programa_antecedente, destino.nombre_tentativo, destino.tipo ORDER BY destino.id_programa");

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString())
				.setParameter("id_persona", idPersona).setParameter("idPlan", idPlan).getResultList();

		List<InscripcionMateriasReprobadasDTO> listaDTO = new ArrayList<>();

		for (Object[] row : resultados) {
			listaDTO.add(mapearInscripcionMateriasReprobadas(row));
		}

        listaDTO.addAll(obtenerAdeudosOptativasAdicionales(idPersona,idPlan));
		return listaDTO;
	}

	private InscripcionMateriasReprobadasDTO mapearInscripcionMateriasReprobadas(Object[] row) {
		InscripcionMateriasReprobadasDTO dto = new InscripcionMateriasReprobadasDTO();
		dto.setIntentosReprobados(getLongValue(row[0]));
		dto.setIdPlan(getLongValue(row[1]));
		dto.setIdPrograma(getLongValue(row[2]));
		dto.setClavePrograma((String) row[3]);
		dto.setSubestructura((String) row[4]);
		dto.setEstructura((String) row[5]);
		dto.setIdProgramaAntecedente(getLongValue(row[6]));
		dto.setNombrePrograma((String) row[7]);
		dto.setTipoPrograma((String) row[8]);
		dto.setIdProgramaReprobado(getLongValue(row[9]));
		return dto;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<InscripcionBajasDTO> obtenerBajasDeMateriasSolicitadas(Long idPersona) {
		List<Object[]> resultados = entityManager.createNativeQuery(consultaBajasDeMateriasSolicitadas())
				.setParameter("id_persona", idPersona).getResultList();

		List<InscripcionBajasDTO> listaDTO = new ArrayList<>();

		for (Object[] row : resultados) {
			listaDTO.add(mapearInscripcionBajas(row));
		}

		return listaDTO;
	}

	/**
	 * Las bajas que alimentan los consumidores curriculares requieren una
	 * confirmacion explicita del proceso de bajas. Un valor nulo no acredita
	 * autorizacion ni aplicacion.
	 */
	private String consultaBajasDeMateriasSolicitadas() {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT rpb.id_baja, ");
		sql.append("       rpb.id_plan, ");
		sql.append("       rpb.id_programa, ");
		sql.append("       tfdp.cve_programa, ");
		sql.append("       ctb.id_tipo_baja, ");
		sql.append("       ctb.nombre AS tipo_baja, ");
		sql.append("       ctb.fecha_modificacion, ");
		sql.append("       rpb.id_evento, ");
		sql.append("       SUBSTRING_INDEX(evento.cve_evento_cap, '-', -2) AS periodo_evento, ");
		sql.append("       evento.fecha_inicial, ");
		sql.append("       evento.fecha_final ");
		sql.append("FROM rel_persona_bajas rpb ");
		sql.append("INNER JOIN rel_motivo_baja rmb ON rmb.id_motivo_baja = rpb.motivo_baja_id ");
		sql.append("INNER JOIN cat_tipo_bajas ctb ON ctb.id_tipo_baja = rmb.tipo_baja_id ");
		sql.append("INNER JOIN tbl_ficha_descriptiva_programa tfdp ON tfdp.id_programa = rpb.id_programa ");
		sql.append("LEFT JOIN tbl_eventos evento ON evento.id_evento = rpb.id_evento ");
		// Solo contabilizar = 1 acredita una baja autorizada y aplicada.
		// Una baja con contabilizar = 0 o NULL se conserva como antecedente auditado,
		// pero no se entrega a los consumidores curriculares.
		// Del mismo modo, una baja contabilizable deja de ser una restricción activa
		// cuando el estudiante ya acreditó posteriormente la misma UD. La baja se
		// conserva en rel_persona_bajas para fines administrativos, pero no se
		// entrega a los motores de inscripción, simulación o mapa curricular.
		sql.append("WHERE rpb.id_persona = :id_persona ");
		sql.append("  AND rpb.contabilizar = 1 ");
        sql.append(" AND (rmb.tipo_baja_id NOT IN (1,2,7,8) OR EXISTS ( ");
        sql.append(" SELECT 1 FROM rel_grupo_participante rb JOIN tbl_grupos gb ON gb.id=rb.id_grupo ");
        sql.append(" JOIN tbl_eventos eb ON eb.id_evento=gb.id_evento ");
        sql.append(" WHERE rb.id_persona_participante=rpb.id_persona AND gb.id=rpb.id_grupo AND eb.id_evento=rpb.id_evento ");
        sql.append(" AND eb.id_programa=rpb.id_programa AND tfdp.id_plan=rpb.id_plan AND " + periodoBajaCompatible("rpb", "eb") + ")) ");
		sql.append("  AND NOT EXISTS ( ");
		sql.append("      SELECT 1 ");
		sql.append("      FROM rel_grupo_participante rgp_acreditada ");
		sql.append("      INNER JOIN tbl_grupos tg_acreditada ON tg_acreditada.id = rgp_acreditada.id_grupo ");
		sql.append("      INNER JOIN tbl_eventos te_acreditada ON te_acreditada.id_evento = tg_acreditada.id_evento ");
		sql.append("      INNER JOIN tbl_ficha_descriptiva_programa fd_acreditada ");
		sql.append("          ON fd_acreditada.id_programa = te_acreditada.id_programa ");
		sql.append("      WHERE rgp_acreditada.id_persona_participante = rpb.id_persona ");
		sql.append("        AND te_acreditada.id_programa = rpb.id_programa ");
		sql.append("        AND tg_acreditada.acta_cerrada = 1 AND rgp_acreditada.calificacion_final >= fd_acreditada.calificacion_min_aprobatoria ");
        sql.append(" AND " + participacionSinBaja("rgp_acreditada", "tg_acreditada", "te_acreditada", "fd_acreditada") + " ");
		sql.append("  )");

		return sql.toString();
	}

	private InscripcionBajasDTO mapearInscripcionBajas(Object[] row) {
		InscripcionBajasDTO dto = new InscripcionBajasDTO();
		dto.setIdBaja(getLongValue(row[0]));
		dto.setIdPlan(getLongValue(row[1]));
		dto.setIdPrograma(getLongValue(row[2]));
		dto.setClavePrograma((String) row[3]);
		dto.setIdTipoBaja(getLongValue(row[4]));
		dto.setTipoBaja((String) row[5]);
		dto.setFechaModificacion(getLocalDateTimeValue(row[6]));
		dto.setIdEvento(getLongValue(row[7]));
		dto.setPeriodoEvento((String) row[8]);
		dto.setFechaInicioEvento(getLocalDateTimeValue(row[9]));
		dto.setFechaFinEvento(getLocalDateTimeValue(row[10]));

		return dto;
	}

	private LocalDateTime getLocalDateTimeValue(Object value) {
		if (value == null)
			return null;
		if (value instanceof java.sql.Timestamp) {
			return ((java.sql.Timestamp) value).toLocalDateTime();
		}
		if (value instanceof java.util.Date) {
			return new java.sql.Timestamp(((java.util.Date) value).getTime()).toLocalDateTime();
		}
		return null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Optional<CreditosTotalesPlanDTO> obtenerCreditosTotalesPorPlan(Long idPlan) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ");
		sql.append("    rctp.id_creditos_totales, ");
		sql.append("    rctp.id_plan, ");
		sql.append("    rctp.total_creditos ");
		sql.append("FROM rel_creditos_totales_por_plan rctp ");
		sql.append("WHERE rctp.id_plan = :id_plan");

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString()).setParameter("id_plan", idPlan)
				.getResultList();

		if (resultados.isEmpty()) {
			return Optional.empty();
		}

		return Optional.of(mapearCreditosPlan(resultados.get(0)));
	}

	private CreditosTotalesPlanDTO mapearCreditosPlan(Object[] row) {
		CreditosTotalesPlanDTO dto = new CreditosTotalesPlanDTO();
		dto.setIdCreditosTotales(getLongValue(row[0]));
		dto.setIdPlan(getLongValue(row[1]));
		dto.setTotalCreditos(getLongValue(row[2]));

		return dto;
	}

	@Override
	public void guardarCreditosTotalesPorPlan(Long idPlan, Long totalCreditos) {
		StringBuilder sql = new StringBuilder();
		sql.append("INSERT INTO rel_creditos_totales_por_plan (id_plan, total_creditos) ");
		sql.append("VALUES (:id_plan, :total_creditos)");
		entityManager.createNativeQuery(sql.toString()).setParameter("id_plan", idPlan)
				.setParameter("total_creditos", totalCreditos).executeUpdate();
	}

	@Override
	public void actualizarCreditosTotalesPorPlan(Long idPlan, Long totalCreditos) {
		StringBuilder sql = new StringBuilder();
		sql.append("UPDATE rel_creditos_totales_por_plan ");
		sql.append("SET total_creditos = :total_creditos ");
		sql.append("WHERE id_plan = :id_plan");
		entityManager.createNativeQuery(sql.toString()).setParameter("id_plan", idPlan)
				.setParameter("total_creditos", totalCreditos).executeUpdate();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<InscripcionMateriasDTO> obtenerMateriasElectivasDeOtrosPlanes(Long idPlanPersona, Date fechaActual,
			Long idConvocatoria, String semestreCinco, String semestreSeis) {

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ");
		sql.append("    tp.identificador AS clave_plan, ");
		sql.append("    tfd.identificador_final AS clave_programa, ");
		sql.append("    tp.id_plan AS id_plan, ");
		sql.append("    tp.nombre AS nombre_plan, ");
		sql.append("    tfd.id_programa AS id_programa, ");
		sql.append("    tfd.nombre_tentativo AS programa, ");
		sql.append("    tmc.nombre AS subestructura, ");
		sql.append("    tmc2.nombre AS estructura, ");
		sql.append("    cne.nombre AS nivel_ensenanza, ");
		sql.append("    cdp.nombre AS division, ");
		sql.append("    'Electiva' AS tipo_programa, ");
		sql.append("    tfd.id_programa_antecedente AS seriada, ");
		sql.append("    tpi.proceso_inscripcion_id AS proceso_inscripcion_id ");
		sql.append("FROM tbl_procesos_inscripcion tpi ");
		sql.append(
				"INNER JOIN rel_proceso_inscipcion_planesyprogramas rpip ON tpi.proceso_inscripcion_id = rpip.id_proceso_inscripcion ");
		sql.append("INNER JOIN tbl_planes tp ON tp.id_plan = rpip.id_plan ");
		sql.append(
				"INNER JOIN tbl_ficha_descriptiva_programa tfd ON tfd.id_plan = tp.id_plan AND rpip.id_programa = tfd.id_programa ");
		sql.append("INNER JOIN tbl_malla_curricular tmc ON tmc.id = tfd.id_eje_capacitacion ");
		sql.append("INNER JOIN tbl_malla_curricular tmc2 ON tmc2.id = tmc.id_padre ");
		sql.append("    AND SUBSTRING_INDEX(TRIM(tmc2.nombre), ' ', -1) IN (:semestre_cinco, :semestre_seis) ");
		sql.append("INNER JOIN cat_nivel_ensenanza_programa cne ON cne.id = tp.id_nivel_ensenanza ");
		sql.append("INNER JOIN cat_divisiones_plan cdp ON cdp.id = tp.id_divisiones_plan ");
		sql.append("INNER JOIN rel_configuracion_electivas rce ON rce.id_proceso_inscripcion = tpi.proceso_inscripcion_id ");
		sql.append("    AND rce.id_programa = tfd.id_programa AND rce.activo = 1 ");
		sql.append("WHERE tfd.tipo = 'Obligatoria' ");
		sql.append("  AND tpi.estatus = 1 ");
		sql.append("  AND rpip.id_plan NOT IN (:id_plan_persona) ");
		sql.append("  AND :fecha_actual >= tpi.fecha_inicio ");
		sql.append("  AND :fecha_actual <= tpi.fecha_fin ");
		sql.append("  AND tpi.convocatoria_id = :id_convocatoria ");
		sql.append("  AND (rce.sin_limite = 1 OR (SELECT COUNT(ti.id) FROM tbl_inscripciones ti ");
		sql.append("       WHERE ti.idprograma = tfd.id_programa ");
		sql.append("         AND ti.fecha_registro BETWEEN tpi.fecha_inicio AND tpi.fecha_fin ");
		sql.append("         AND EXISTS (SELECT 1 FROM tbl_persona_aspirante tpa ");
		sql.append("             WHERE tpa.id_persona = ti.Idpersona AND tpa.id_convocatoria = tpi.convocatoria_id ");
		sql.append("               AND tpa.id_plan <> tfd.id_plan)) < rce.cupo_maximo) ");

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString())
				.setParameter("id_plan_persona", idPlanPersona).setParameter("semestre_cinco", semestreCinco)
				.setParameter("semestre_seis", semestreSeis).setParameter("fecha_actual", fechaActual)
				.setParameter("id_convocatoria", idConvocatoria).getResultList();

		List<InscripcionMateriasDTO> listaDTO = new ArrayList<>();

		for (Object[] row : resultados) {
			listaDTO.add(mapearInscripcionMaterias(row));
		}

		return listaDTO;
	}

	private InscripcionMateriasDTO mapearInscripcionMaterias(Object[] row) {
		InscripcionMateriasDTO dto = new InscripcionMateriasDTO();
		dto.setClavePlan((String) row[0]);
		dto.setClavePrograma((String) row[1]);
		dto.setIdPlan(getLongValue(row[2]));
		dto.setNombrePlan((String) row[3]);
		dto.setIdPrograma(getLongValue(row[4]));
		dto.setNombreTentativoPrograma((String) row[5]);
		dto.setSubestructura((String) row[6]);
		dto.setEstructura((String) row[7]);
		dto.setNivelEnsenanza((String) row[8]);
		dto.setDivision((String) row[9]);
		dto.setTipoPrograma((String) row[10]);
		dto.setIdProgramaAntecedente(getLongValue(row[11]));
		dto.setIdProcesoInscripcion(getLongValue(row[12]));

		dto.setCheck(false);
		dto.setDisabled(false);

		return dto;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<ConfiguracionElectivaDTO> obtenerProcesosActivosConfiguracionElectivas() {
		String sql = "SELECT tpi.proceso_inscripcion_id AS id_proceso_inscripcion, "
				+ "tpi.nombre AS nombre_proceso, tc.nombre AS nombre_convocatoria "
				+ "FROM tbl_procesos_inscripcion tpi "
				+ "INNER JOIN tbl_convocatoria tc ON tc.convocatoria_id = tpi.convocatoria_id "
				+ "WHERE tpi.estatus = 1 AND CURRENT_TIMESTAMP BETWEEN tpi.fecha_inicio AND tpi.fecha_fin "
				+ "ORDER BY tc.nombre, tpi.nombre";
		List<Object[]> rows = entityManager.createNativeQuery(sql).getResultList();
		List<ConfiguracionElectivaDTO> resultado = new ArrayList<>();
		for (Object[] row : rows) {
			ConfiguracionElectivaDTO dto = new ConfiguracionElectivaDTO();
			dto.setIdProcesoInscripcion(getLongValue(row[0]));
			dto.setNombreProceso((String) row[1]);
			dto.setNombreConvocatoria((String) row[2]);
			resultado.add(dto);
		}
		return resultado;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<ConfiguracionElectivaDTO> obtenerAsignaturasConfiguracionElectivas(Long idProcesoInscripcion) {
		String sql = "SELECT tpi.proceso_inscripcion_id AS id_proceso_inscripcion, "
				+ "tp.id_plan AS id_plan, tp.nombre AS nombre_plan, "
				+ "tfd.id_programa AS id_programa, tfd.nombre_tentativo AS nombre_programa, "
				+ "tfd.identificador_final AS clave_programa, tmc2.nombre AS semestre, "
				+ "COALESCE(rce.activo, 0) AS electiva_activa, "
				+ "COALESCE(rce.sin_limite, 1) AS electiva_sin_limite, "
				+ "rce.cupo_maximo AS cupo_maximo, "
				+ "(SELECT COUNT(ti.id) FROM tbl_inscripciones ti "
				+ " WHERE ti.idprograma = tfd.id_programa "
				+ " AND ti.fecha_registro BETWEEN tpi.fecha_inicio AND tpi.fecha_fin "
				+ " AND EXISTS (SELECT 1 FROM tbl_persona_aspirante tpa "
				+ "  WHERE tpa.id_persona = ti.Idpersona AND tpa.id_convocatoria = tpi.convocatoria_id "
				+ "  AND tpa.id_plan <> tfd.id_plan)) AS ocupados "
				+ "FROM tbl_procesos_inscripcion tpi "
				+ "INNER JOIN rel_proceso_inscipcion_planesyprogramas rpip "
				+ " ON rpip.id_proceso_inscripcion = tpi.proceso_inscripcion_id "
				+ "INNER JOIN tbl_planes tp ON tp.id_plan = rpip.id_plan "
				+ "INNER JOIN tbl_ficha_descriptiva_programa tfd "
				+ " ON tfd.id_plan = rpip.id_plan AND tfd.id_programa = rpip.id_programa "
				+ "INNER JOIN tbl_malla_curricular tmc ON tmc.id = tfd.id_eje_capacitacion "
				+ "INNER JOIN tbl_malla_curricular tmc2 ON tmc2.id = tmc.id_padre "
				+ "LEFT JOIN rel_configuracion_electivas rce "
				+ " ON rce.id_proceso_inscripcion = tpi.proceso_inscripcion_id AND rce.id_programa = tfd.id_programa "
				+ "WHERE tpi.proceso_inscripcion_id = :idProceso AND tfd.tipo = 'Obligatoria' "
				+ "AND SUBSTRING_INDEX(TRIM(tmc2.nombre), ' ', -1) IN (:semestreCinco, :semestreSeis) "
				+ "ORDER BY tp.nombre, tmc2.nombre, tfd.nombre_tentativo";
		List<Object[]> rows = entityManager.createNativeQuery(sql).setParameter("idProceso", idProcesoInscripcion)
				.setParameter("semestreCinco", obtenerConfiguracionRestriccionesAcademicasGenerales().getPrimerSemestreOrigenElectivas().toString())
				.setParameter("semestreSeis", obtenerConfiguracionRestriccionesAcademicasGenerales().getSegundoSemestreOrigenElectivas().toString())
				.getResultList();
		List<ConfiguracionElectivaDTO> resultado = new ArrayList<>();
		for (Object[] row : rows) {
			ConfiguracionElectivaDTO dto = new ConfiguracionElectivaDTO();
			dto.setIdProcesoInscripcion(getLongValue(row[0]));
			dto.setIdPlan(getLongValue(row[1]));
			dto.setNombrePlan((String) row[2]);
			dto.setIdPrograma(getLongValue(row[3]));
			dto.setNombrePrograma((String) row[4]);
			dto.setClavePrograma((String) row[5]);
			dto.setSemestre((String) row[6]);
			dto.setActiva(Integer.valueOf(1).equals(getIntegerValue(row[7])));
			dto.setSinLimite(Integer.valueOf(1).equals(getIntegerValue(row[8])));
			dto.setCupoMaximo(getIntegerValue(row[9]));
			dto.setCupoOcupado(getLongValue(row[10]));
			resultado.add(dto);
		}
		return resultado;
	}

	@Override
	public void guardarConfiguracionElectiva(ConfiguracionElectivaDTO dto) {
		String sql = "INSERT INTO rel_configuracion_electivas "
				+ "(id_proceso_inscripcion, id_programa, activo, sin_limite, cupo_maximo) "
				+ "VALUES (:proceso, :programa, :activo, :sinLimite, :cupo) "
				+ "ON DUPLICATE KEY UPDATE activo = VALUES(activo), sin_limite = VALUES(sin_limite), "
				+ "cupo_maximo = VALUES(cupo_maximo), fecha_modificacion = CURRENT_TIMESTAMP";
		entityManager.createNativeQuery(sql).setParameter("proceso", dto.getIdProcesoInscripcion())
				.setParameter("programa", dto.getIdPrograma()).setParameter("activo", Boolean.TRUE.equals(dto.getActiva()) ? 1 : 0)
				.setParameter("sinLimite", Boolean.TRUE.equals(dto.getSinLimite()) ? 1 : 0)
				.setParameter("cupo", Boolean.TRUE.equals(dto.getSinLimite()) ? null : dto.getCupoMaximo()).executeUpdate();
	}

	@SuppressWarnings("unchecked")
    @Override
    public boolean controlaCupoOptativas(Long proceso) {
        return estadoCupoOptativas(proceso, false);
    }

    private boolean estadoCupoOptativas(Long proceso, boolean bloquear) {
        String sql = "SELECT control_cupo_optativas FROM tbl_procesos_inscripcion "
            + "WHERE proceso_inscripcion_id = :proceso" + (bloquear ? " FOR UPDATE" : "");
        Object value = entityManager.createNativeQuery(sql).setParameter("proceso", proceso).getSingleResult();
        return Integer.valueOf(1).equals(getIntegerValue(value));
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<CupoOptativaDTO> obtenerCuposOptativas(Long proceso) {
        String clave = "LOWER(TRIM(CONVERT(f.nombre_tentativo USING utf8mb4))) COLLATE utf8mb4_bin";
        String sql = "SELECT oferta.clave, oferta.nombre, c.cupo_maximo, "
            + "(SELECT COUNT(DISTINCT i.id) FROM tbl_inscripciones i "
            + "JOIN tbl_ficha_descriptiva_programa f ON f.id_programa = i.idprograma AND f.id_plan = i.idplan "
            + "WHERE i.id_proceso_inscripcion = :proceso AND f.tipo = 'Optativa' AND "
            + clave + " = oferta.clave) ocupados "
            + "FROM (SELECT " + clave + " clave, MIN(TRIM(f.nombre_tentativo)) nombre "
            + "FROM rel_proceso_inscipcion_planesyprogramas o "
            + "JOIN tbl_ficha_descriptiva_programa f ON f.id_programa = o.id_programa AND f.id_plan = o.id_plan "
            + "WHERE o.id_proceso_inscripcion = :proceso AND f.tipo = 'Optativa' AND TRIM(f.nombre_tentativo) <> '' "
            + "GROUP BY " + clave + ") oferta "
            + "LEFT JOIN rel_cupo_optativa_proceso c ON c.id_proceso_inscripcion = :proceso "
            + "AND c.clave_optativa = oferta.clave ORDER BY oferta.nombre, oferta.clave";
        List<Object[]> rows = entityManager.createNativeQuery(sql).setParameter("proceso", proceso).getResultList();
        return rows.stream().map(row -> new CupoOptativaDTO((String) row[0], (String) row[1],
            getIntegerValue(row[2]), getLongValue(row[3]))).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public void guardarCuposOptativas(Long proceso, boolean activo, List<CupoOptativaDTO> cupos) {
        estadoCupoOptativas(proceso, true);
        List<CupoOptativaDTO> oferta = obtenerCuposOptativas(proceso);
        java.util.Map<String, Integer> editados = new java.util.HashMap<>();
        for (CupoOptativaDTO cupo : cupos) {
            if (editados.containsKey(cupo.getClave())) {
                throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.la.configuracion.contiene.una.optativa.duplicada"));
            }
            editados.put(cupo.getClave(), cupo.getMaximo());
        }
        if (oferta.size() != editados.size() || oferta.stream().anyMatch(ud -> !editados.containsKey(ud.getClave()))) {
            throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.la.oferta.cambio.vuelve.a.consultar.el.proceso"));
        }
        for (CupoOptativaDTO ud : oferta) {
            Integer maximo = editados.get(ud.getClave());
            if ((activo && maximo == null) || (maximo != null && (maximo <= 0 || (activo && maximo < ud.getOcupados())))) {
                throw new IllegalArgumentException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.captura.un.cupo.positivo.que.cubra.las.inscripciones", ud.getNombre(), ud.getOcupados()));
            }
            if (maximo == null) {
                entityManager.createNativeQuery("DELETE FROM rel_cupo_optativa_proceso "
                    + "WHERE id_proceso_inscripcion = :proceso AND clave_optativa = :optativa")
                    .setParameter("proceso", proceso).setParameter("optativa", ud.getClave()).executeUpdate();
            } else {
                entityManager.createNativeQuery("INSERT INTO rel_cupo_optativa_proceso "
                    + "(id_proceso_inscripcion,clave_optativa,cupo_maximo) VALUES (:proceso,:optativa,:maximo) "
                    + "ON DUPLICATE KEY UPDATE cupo_maximo = VALUES(cupo_maximo)")
                    .setParameter("proceso", proceso).setParameter("optativa", ud.getClave())
                    .setParameter("maximo", maximo).executeUpdate();
            }
        }
        entityManager.createNativeQuery("UPDATE tbl_procesos_inscripcion SET control_cupo_optativas = :activo "
            + "WHERE proceso_inscripcion_id = :proceso")
            .setParameter("activo", activo ? 1 : 0).setParameter("proceso", proceso).executeUpdate();
    }

    @Override
    public void validarCupoOptativaParaGuardar(InscripcionInsertDTO inscripcion) {
        Long proceso = inscripcion.getIdProcesoInscripcion();
        if (!estadoCupoOptativas(proceso, true)) {
            return;
        }
        String asignatura = inscripcion.getAsignatura();
        String clave = asignatura == null ? "" : asignatura.trim().toLowerCase(java.util.Locale.ROOT);
        CupoOptativaDTO cupo = obtenerCuposOptativas(proceso).stream()
            .filter(ud -> ud.getClave().equals(clave)).findFirst().orElse(null);
        if (cupo == null || cupo.getMaximo() == null) {
            throw new CupoOptativaException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.falta.configurar.el.cupo.de.la.optativa.contacta", asignatura), true);
        }
        if (cupo.getOcupados() >= cupo.getMaximo()) {
            throw new CupoOptativaException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.falta.de.cupo.para.la.optativa.actualiza.tu", asignatura), false);
        }
    }

	@Override
	public boolean tieneCupoElectiva(Long idProcesoInscripcion, Long idPrograma) {
		String configSql = "SELECT sin_limite, cupo_maximo FROM rel_configuracion_electivas "
				+ "WHERE id_proceso_inscripcion = :proceso AND id_programa = :programa AND activo = 1 FOR UPDATE";
		List<Object[]> config = entityManager.createNativeQuery(configSql).setParameter("proceso", idProcesoInscripcion)
				.setParameter("programa", idPrograma).getResultList();
		if (config.isEmpty()) {
			return false;
		}
		if (Integer.valueOf(1).equals(getIntegerValue(config.get(0)[0]))) {
			return true;
		}
		Integer limite = getIntegerValue(config.get(0)[1]);
		String countSql = "SELECT COUNT(ti.id) FROM tbl_inscripciones ti "
				+ "INNER JOIN tbl_procesos_inscripcion tpi ON tpi.proceso_inscripcion_id = :proceso "
				+ "INNER JOIN tbl_ficha_descriptiva_programa tfd ON tfd.id_programa = :programa "
				+ "WHERE ti.idprograma = :programa AND ti.fecha_registro BETWEEN tpi.fecha_inicio AND tpi.fecha_fin "
				+ "AND EXISTS (SELECT 1 FROM tbl_persona_aspirante tpa WHERE tpa.id_persona = ti.Idpersona "
				+ "AND tpa.id_convocatoria = tpi.convocatoria_id AND tpa.id_plan <> tfd.id_plan)";
		Object count = entityManager.createNativeQuery(countSql).setParameter("proceso", idProcesoInscripcion)
				.setParameter("programa", idPrograma).getSingleResult();
		return limite != null && getLongValue(count) < limite.longValue();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<ReglaInscripcionDTO> obtenerReglasInscripcion() {
		String sql = "SELECT clave, nombre, descripcion, categoria, tipo_regla, activo "
				+ "FROM cat_reglas_inscripcion WHERE categoria = 'GENERAL' ORDER BY nombre";
		List<Object[]> resultados = entityManager.createNativeQuery(sql).getResultList();
		List<ReglaInscripcionDTO> reglas = new ArrayList<>();
		for (Object[] row : resultados) {
			ReglaInscripcionDTO regla = new ReglaInscripcionDTO();
			regla.setClave((String) row[0]);
			regla.setNombre((String) row[1]);
			regla.setDescripcion((String) row[2]);
			regla.setCategoria((String) row[3]);
			regla.setTipoRegla((String) row[4]);
			regla.setActiva(Integer.valueOf(1).equals(getIntegerValue(row[5])));
			reglas.add(regla);
		}
		return reglas;
	}

	@Override
	public boolean reglaInscripcionActiva(String clave) {
		String sql = "SELECT COUNT(*) FROM cat_reglas_inscripcion WHERE clave = :clave AND activo = 1";
		Object resultado = entityManager.createNativeQuery(sql).setParameter("clave", clave).getSingleResult();
		return getLongValue(resultado) > 0L;
	}

	@Override
	public void guardarReglaInscripcion(ReglaInscripcionDTO regla, Long idUsuario) {
		String sql = "UPDATE cat_reglas_inscripcion SET activo = :activo, usuario_modifico = :usuario, "
				+ "fecha_actualizacion = CURRENT_TIMESTAMP WHERE clave = :clave";
		entityManager.createNativeQuery(sql).setParameter("activo", Boolean.TRUE.equals(regla.getActiva()) ? 1 : 0)
				.setParameter("usuario", idUsuario).setParameter("clave", regla.getClave()).executeUpdate();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<ConfiguracionCargaNuevoIngresoDTO> obtenerConfiguracionesCargaNuevoIngreso() {
		List<Object[]> resultadosPlan = entityManager.createNativeQuery(
				construirConsultaCargaNuevoIngreso(true) + " ORDER BY tp.nombre")
				.getResultList();
		List<Object[]> resultadosPersona = entityManager.createNativeQuery(
				construirConsultaCargaNuevoIngresoPersona() + " ORDER BY tp.nombre, persona.sso_idUsuario")
				.getResultList();
		List<ConfiguracionCargaNuevoIngresoDTO> configuraciones = resultadosPlan.stream()
				.map(this::mapearConfiguracionCargaNuevoIngreso).collect(Collectors.toList());
		configuraciones.addAll(resultadosPersona.stream().map(this::mapearConfiguracionCargaNuevoIngreso)
				.collect(Collectors.toList()));
		return configuraciones;
	}

	@Override
	@SuppressWarnings("unchecked")
	public ConfiguracionCargaNuevoIngresoDTO obtenerConfiguracionGeneralCargaNuevoIngreso() {
		String sql = "SELECT cri.nombre AS nombre_regla_general, cri.descripcion AS descripcion_regla_general, "
				+ "cri.activo AS activo_regla_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OBLIGATORIAS_REQUERIDAS' THEN cpri.valor_default END) AS obligatorias_generales, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OPTATIVAS_REQUERIDAS' THEN cpri.valor_default END) AS optativas_generales, "
				+ "MAX(CASE WHEN cpri.clave_parametro='RESTRINGIR_PRIMER_SEMESTRE' THEN cpri.valor_default END) AS restringir_primer_semestre_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='MOSTRAR_SEGUNDO_SIN_OFERTA_PRIMERO' THEN cpri.valor_default END) AS mostrar_segundo_sin_primero_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='AUTOSELECCIONAR_OBLIGATORIAS' THEN cpri.valor_default END) AS autoseleccionar_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='BLOQUEAR_OBLIGATORIAS' THEN cpri.valor_default END) AS bloquear_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='FORZAR_PRIMER_SEMESTRE_PENDIENTE' THEN cpri.valor_default END) AS forzar_primer_semestre_pendiente_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OBLIGATORIAS_REQUERIDAS' THEN cpri.descripcion END) AS ayuda_obligatorias_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OPTATIVAS_REQUERIDAS' THEN cpri.descripcion END) AS ayuda_optativas_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='RESTRINGIR_PRIMER_SEMESTRE' THEN cpri.descripcion END) AS ayuda_restringir_primer_semestre_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='MOSTRAR_SEGUNDO_SIN_OFERTA_PRIMERO' THEN cpri.descripcion END) AS ayuda_mostrar_segundo_sin_primero_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='AUTOSELECCIONAR_OBLIGATORIAS' THEN cpri.descripcion END) AS ayuda_autoseleccionar_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='BLOQUEAR_OBLIGATORIAS' THEN cpri.descripcion END) AS ayuda_bloquear_general, "
				+ "MAX(CASE WHEN cpri.clave_parametro='FORZAR_PRIMER_SEMESTRE_PENDIENTE' THEN cpri.descripcion END) AS ayuda_forzar_primer_semestre_pendiente_general "
				+ "FROM cat_reglas_inscripcion cri JOIN cat_parametros_regla_inscripcion cpri "
				+ "ON cpri.clave_regla=cri.clave WHERE cri.clave='CARGA_NUEVO_INGRESO' "
				+ "GROUP BY cri.nombre,cri.descripcion,cri.activo";
		List<Object[]> resultados = entityManager.createNativeQuery(sql).getResultList();
		if (resultados.isEmpty()) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.no.existe.la.regla.general.carga.nuevo.ingreso"));
		}
		Object[] row = resultados.get(0);
		ConfiguracionCargaNuevoIngresoDTO dto = new ConfiguracionCargaNuevoIngresoDTO();
		dto.setNombreRegla((String) row[0]);
		dto.setDescripcionRegla((String) row[1]);
		dto.setActiva(Integer.valueOf(1).equals(getIntegerValue(row[2])));
		dto.setObligatoriasRequeridas(obtenerEnteroConfiguracion(row[3], "OBLIGATORIAS_REQUERIDAS", "general"));
		dto.setOptativasRequeridas(obtenerEnteroConfiguracion(row[4], "OPTATIVAS_REQUERIDAS", "general"));
		dto.setRestringirPrimerSemestre(obtenerBooleanoConfiguracion(row[5], "RESTRINGIR_PRIMER_SEMESTRE", "general"));
		dto.setMostrarSegundoSemestreSinOfertaPrimero(obtenerBooleanoConfiguracion(row[6], "MOSTRAR_SEGUNDO_SIN_OFERTA_PRIMERO", "general"));
		dto.setAutoseleccionarObligatorias(obtenerBooleanoConfiguracion(row[7], "AUTOSELECCIONAR_OBLIGATORIAS", "general"));
		dto.setBloquearObligatorias(obtenerBooleanoConfiguracion(row[8], "BLOQUEAR_OBLIGATORIAS", "general"));
		dto.setForzarPrimerSemestrePendiente(obtenerBooleanoConfiguracion(row[9], "FORZAR_PRIMER_SEMESTRE_PENDIENTE", "general"));
		dto.setAyudaObligatorias((String) row[10]);
		dto.setAyudaOptativas((String) row[11]);
		dto.setAyudaRestringirPrimerSemestre((String) row[12]);
		dto.setAyudaMostrarSegundoSemestreSinOfertaPrimero((String) row[13]);
		dto.setAyudaAutoseleccionarObligatorias((String) row[14]);
		dto.setAyudaBloquearObligatorias((String) row[15]);
		dto.setAyudaForzarPrimerSemestrePendiente((String) row[16]);
		return dto;
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<ConfiguracionCargaNuevoIngresoDTO> obtenerPlanesDisponiblesCargaNuevoIngreso() {
		String sql = "SELECT tp.id_plan AS id_plan_disponible, tp.nombre AS nombre_plan_disponible, "
				+ "cri.nombre AS nombre_regla_disponible, cri.descripcion AS descripcion_regla_disponible "
				+ "FROM tbl_planes tp JOIN cat_reglas_inscripcion cri ON cri.clave='CARGA_NUEVO_INGRESO' "
				+ "ORDER BY tp.nombre";
		List<Object[]> resultados = entityManager.createNativeQuery(sql).getResultList();
		return resultados.stream().map(row -> {
			ConfiguracionCargaNuevoIngresoDTO dto = new ConfiguracionCargaNuevoIngresoDTO();
			dto.setIdPlan(getLongValue(row[0]));
			dto.setNombrePlan((String) row[1]);
			dto.setNombreRegla((String) row[2]);
			dto.setDescripcionRegla((String) row[3]);
			return dto;
		}).collect(Collectors.toList());
	}

	@Override
	@SuppressWarnings("unchecked")
	public ConfiguracionCargaNuevoIngresoDTO obtenerConfiguracionCargaNuevoIngreso(Long idPlan, Long idPersona) {
		if (idPersona != null) {
			List<Object[]> configuracionPersona = entityManager.createNativeQuery(
					"SELECT * FROM (" + construirConsultaCargaNuevoIngresoPersona()
							+ ") configuracion_persona WHERE configuracion_persona.id_plan_configuracion=:idPlan "
							+ "AND configuracion_persona.id_persona_configuracion=:idPersona")
					.setParameter("idPlan", idPlan).setParameter("idPersona", idPersona).getResultList();
			if (!configuracionPersona.isEmpty()) {
				return mapearConfiguracionCargaNuevoIngreso(configuracionPersona.get(0));
			}
		}
		List<Object[]> resultados = entityManager.createNativeQuery(
				"SELECT * FROM (" + construirConsultaCargaNuevoIngreso(false)
						+ ") configuracion_carga WHERE configuracion_carga.id_plan_configuracion = :idPlan")
				.setParameter("idPlan", idPlan).getResultList();
		if (resultados.isEmpty()) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.no.existe.configuracion.de.carga.de.nuevo.ingreso", idPlan));
		}
		return mapearConfiguracionCargaNuevoIngreso(resultados.get(0));
	}

	private String construirConsultaCargaNuevoIngresoPersona() {
		return "SELECT tp.id_plan AS id_plan_configuracion, tp.nombre AS nombre_plan_configuracion, "
				+ "cri.nombre AS nombre_regla_configuracion, cri.descripcion AS descripcion_regla_configuracion, "
				+ "rripp.activo AS activo_regla_plan, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OBLIGATORIAS_REQUERIDAS' THEN COALESCE(rvPersona.valor,rvPlan.valor,cpri.valor_default) END) AS obligatorias_requeridas, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OPTATIVAS_REQUERIDAS' THEN COALESCE(rvPersona.valor,rvPlan.valor,cpri.valor_default) END) AS optativas_requeridas, "
				+ "MAX(CASE WHEN cpri.clave_parametro='RESTRINGIR_PRIMER_SEMESTRE' THEN COALESCE(rvPersona.valor,rvPlan.valor,cpri.valor_default) END) AS restringir_primer_semestre, "
				+ "MAX(CASE WHEN cpri.clave_parametro='MOSTRAR_SEGUNDO_SIN_OFERTA_PRIMERO' THEN COALESCE(rvPersona.valor,rvPlan.valor,cpri.valor_default) END) AS mostrar_segundo_sin_primero, "
				+ "MAX(CASE WHEN cpri.clave_parametro='AUTOSELECCIONAR_OBLIGATORIAS' THEN COALESCE(rvPersona.valor,rvPlan.valor,cpri.valor_default) END) AS autoseleccionar_obligatorias, "
				+ "MAX(CASE WHEN cpri.clave_parametro='BLOQUEAR_OBLIGATORIAS' THEN COALESCE(rvPersona.valor,rvPlan.valor,cpri.valor_default) END) AS bloquear_obligatorias, "
				+ "MAX(CASE WHEN cpri.clave_parametro='FORZAR_PRIMER_SEMESTRE_PENDIENTE' THEN COALESCE(rvPersona.valor,rvPlan.valor,cpri.valor_default) END) AS forzar_primer_semestre_pendiente, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OBLIGATORIAS_REQUERIDAS' THEN cpri.descripcion END) AS ayuda_obligatorias, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OPTATIVAS_REQUERIDAS' THEN cpri.descripcion END) AS ayuda_optativas, "
				+ "MAX(CASE WHEN cpri.clave_parametro='RESTRINGIR_PRIMER_SEMESTRE' THEN cpri.descripcion END) AS ayuda_restringir_primer_semestre, "
				+ "MAX(CASE WHEN cpri.clave_parametro='MOSTRAR_SEGUNDO_SIN_OFERTA_PRIMERO' THEN cpri.descripcion END) AS ayuda_mostrar_segundo_sin_primero, "
				+ "MAX(CASE WHEN cpri.clave_parametro='AUTOSELECCIONAR_OBLIGATORIAS' THEN cpri.descripcion END) AS ayuda_autoseleccionar_obligatorias, "
				+ "MAX(CASE WHEN cpri.clave_parametro='BLOQUEAR_OBLIGATORIAS' THEN cpri.descripcion END) AS ayuda_bloquear_obligatorias, "
				+ "MAX(CASE WHEN cpri.clave_parametro='FORZAR_PRIMER_SEMESTRE_PENDIENTE' THEN cpri.descripcion END) AS ayuda_forzar_primer_semestre_pendiente, "
				+ "persona.id_persona AS id_persona_configuracion, persona.sso_idUsuario AS username_configuracion "
				+ "FROM rel_regla_inscripcion_plan_persona rripp "
				+ "JOIN tbl_planes tp ON tp.id_plan=rripp.id_plan "
				+ "JOIN tbl_persona persona ON persona.id_persona=rripp.id_persona "
				+ "JOIN cat_reglas_inscripcion cri ON cri.clave=rripp.clave_regla "
				+ "JOIN cat_parametros_regla_inscripcion cpri ON cpri.clave_regla=cri.clave "
				+ "LEFT JOIN rel_regla_inscripcion_plan rrip ON rrip.clave_regla=cri.clave AND rrip.id_plan=tp.id_plan "
				+ "LEFT JOIN rel_valor_parametro_regla_plan rvPlan ON rvPlan.clave_regla=cri.clave "
				+ "AND rvPlan.id_plan=tp.id_plan AND rvPlan.clave_parametro=cpri.clave_parametro "
				+ "LEFT JOIN rel_valor_parametro_regla_plan_persona rvPersona ON rvPersona.clave_regla=cri.clave "
				+ "AND rvPersona.id_plan=tp.id_plan AND rvPersona.id_persona=persona.id_persona "
				+ "AND rvPersona.clave_parametro=cpri.clave_parametro "
				+ "WHERE cri.clave='CARGA_NUEVO_INGRESO' "
				+ "GROUP BY tp.id_plan,tp.nombre,cri.nombre,cri.descripcion,rripp.activo,persona.id_persona,persona.sso_idUsuario";
	}

	private String construirConsultaCargaNuevoIngreso(boolean soloConfiguradas) {
		String unionReglaPlan = soloConfiguradas
				? "JOIN rel_regla_inscripcion_plan rrip ON rrip.clave_regla=cri.clave AND rrip.id_plan=tp.id_plan "
				: "LEFT JOIN rel_regla_inscripcion_plan rrip ON rrip.clave_regla=cri.clave AND rrip.id_plan=tp.id_plan ";
		return "SELECT tp.id_plan AS id_plan_configuracion, tp.nombre AS nombre_plan_configuracion, "
				+ "cri.nombre AS nombre_regla_configuracion, cri.descripcion AS descripcion_regla_configuracion, "
				+ "COALESCE(rrip.activo, cri.activo) AS activo_regla_plan, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OBLIGATORIAS_REQUERIDAS' THEN COALESCE(rv.valor,cpri.valor_default) END) AS obligatorias_requeridas, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OPTATIVAS_REQUERIDAS' THEN COALESCE(rv.valor,cpri.valor_default) END) AS optativas_requeridas, "
				+ "MAX(CASE WHEN cpri.clave_parametro='RESTRINGIR_PRIMER_SEMESTRE' THEN COALESCE(rv.valor,cpri.valor_default) END) AS restringir_primer_semestre, "
				+ "MAX(CASE WHEN cpri.clave_parametro='MOSTRAR_SEGUNDO_SIN_OFERTA_PRIMERO' THEN COALESCE(rv.valor,cpri.valor_default) END) AS mostrar_segundo_sin_primero, "
				+ "MAX(CASE WHEN cpri.clave_parametro='AUTOSELECCIONAR_OBLIGATORIAS' THEN COALESCE(rv.valor,cpri.valor_default) END) AS autoseleccionar_obligatorias, "
				+ "MAX(CASE WHEN cpri.clave_parametro='BLOQUEAR_OBLIGATORIAS' THEN COALESCE(rv.valor,cpri.valor_default) END) AS bloquear_obligatorias, "
				+ "MAX(CASE WHEN cpri.clave_parametro='FORZAR_PRIMER_SEMESTRE_PENDIENTE' THEN COALESCE(rv.valor,cpri.valor_default) END) AS forzar_primer_semestre_pendiente, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OBLIGATORIAS_REQUERIDAS' THEN cpri.descripcion END) AS ayuda_obligatorias, "
				+ "MAX(CASE WHEN cpri.clave_parametro='OPTATIVAS_REQUERIDAS' THEN cpri.descripcion END) AS ayuda_optativas, "
				+ "MAX(CASE WHEN cpri.clave_parametro='RESTRINGIR_PRIMER_SEMESTRE' THEN cpri.descripcion END) AS ayuda_restringir_primer_semestre, "
				+ "MAX(CASE WHEN cpri.clave_parametro='MOSTRAR_SEGUNDO_SIN_OFERTA_PRIMERO' THEN cpri.descripcion END) AS ayuda_mostrar_segundo_sin_primero, "
				+ "MAX(CASE WHEN cpri.clave_parametro='AUTOSELECCIONAR_OBLIGATORIAS' THEN cpri.descripcion END) AS ayuda_autoseleccionar_obligatorias, "
				+ "MAX(CASE WHEN cpri.clave_parametro='BLOQUEAR_OBLIGATORIAS' THEN cpri.descripcion END) AS ayuda_bloquear_obligatorias, "
				+ "MAX(CASE WHEN cpri.clave_parametro='FORZAR_PRIMER_SEMESTRE_PENDIENTE' THEN cpri.descripcion END) AS ayuda_forzar_primer_semestre_pendiente "
				+ "FROM tbl_planes tp JOIN cat_reglas_inscripcion cri ON cri.clave='CARGA_NUEVO_INGRESO' "
				+ "JOIN cat_parametros_regla_inscripcion cpri ON cpri.clave_regla=cri.clave "
				+ unionReglaPlan
				+ "LEFT JOIN rel_valor_parametro_regla_plan rv ON rv.clave_regla=cri.clave AND rv.id_plan=tp.id_plan "
				+ "AND rv.clave_parametro=cpri.clave_parametro "
				+ "GROUP BY tp.id_plan,tp.nombre,cri.nombre,cri.descripcion,rrip.id_plan,rrip.activo,cri.activo";
	}

	private ConfiguracionCargaNuevoIngresoDTO mapearConfiguracionCargaNuevoIngreso(Object[] row) {
		ConfiguracionCargaNuevoIngresoDTO dto = new ConfiguracionCargaNuevoIngresoDTO();
		dto.setIdPlan(getLongValue(row[0]));
		dto.setNombrePlan((String) row[1]);
		dto.setNombreRegla((String) row[2]);
		dto.setDescripcionRegla((String) row[3]);
		dto.setActiva(Integer.valueOf(1).equals(getIntegerValue(row[4])));
		String alcance = "plan " + dto.getIdPlan();
		dto.setObligatoriasRequeridas(obtenerEnteroConfiguracion(row[5], "OBLIGATORIAS_REQUERIDAS", alcance));
		dto.setOptativasRequeridas(obtenerEnteroConfiguracion(row[6], "OPTATIVAS_REQUERIDAS", alcance));
		dto.setRestringirPrimerSemestre(obtenerBooleanoConfiguracion(row[7], "RESTRINGIR_PRIMER_SEMESTRE", alcance));
		dto.setMostrarSegundoSemestreSinOfertaPrimero(obtenerBooleanoConfiguracion(row[8], "MOSTRAR_SEGUNDO_SIN_OFERTA_PRIMERO", alcance));
		dto.setAutoseleccionarObligatorias(obtenerBooleanoConfiguracion(row[9], "AUTOSELECCIONAR_OBLIGATORIAS", alcance));
		dto.setBloquearObligatorias(obtenerBooleanoConfiguracion(row[10], "BLOQUEAR_OBLIGATORIAS", alcance));
		dto.setForzarPrimerSemestrePendiente(obtenerBooleanoConfiguracion(row[11], "FORZAR_PRIMER_SEMESTRE_PENDIENTE", alcance));
		dto.setAyudaObligatorias((String) row[12]);
		dto.setAyudaOptativas((String) row[13]);
		dto.setAyudaRestringirPrimerSemestre((String) row[14]);
		dto.setAyudaMostrarSegundoSemestreSinOfertaPrimero((String) row[15]);
		dto.setAyudaAutoseleccionarObligatorias((String) row[16]);
		dto.setAyudaBloquearObligatorias((String) row[17]);
		dto.setAyudaForzarPrimerSemestrePendiente((String) row[18]);
		if (row.length > 20) {
			dto.setIdPersona(getLongValue(row[19]));
			dto.setUsername((String) row[20]);
		}
		return dto;
	}

	private Integer obtenerEnteroConfiguracion(Object valor, String parametro, String alcance) {
		if (valor == null) {
			throw new IllegalStateException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.falta.configurar.el.parametro.para.la.regla", parametro, alcance));
		}
		try {
			return Integer.valueOf(valor.toString());
		} catch (NumberFormatException e) {
			throw new IllegalStateException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.el.parametro.de.la.regla.debe.contener.un", parametro, alcance, valor), e);
		}
	}

	private Boolean obtenerBooleanoConfiguracion(Object valor, String parametro, String alcance) {
		if (valor == null) {
			throw new IllegalStateException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.falta.configurar.el.parametro.para.la.regla", parametro, alcance));
		}
		String texto = valor.toString();
		if (!"0".equals(texto) && !"1".equals(texto)) {
			throw new IllegalStateException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.el.parametro.de.la.regla.debe.contener.o", parametro, alcance, texto));
		}
		return "1".equals(texto);
	}

	@Override
	public void guardarConfiguracionCargaNuevoIngreso(ConfiguracionCargaNuevoIngresoDTO configuracion,
			Long idUsuario) {
		validarConfiguracionCargaNuevoIngreso(configuracion);
		if (configuracion.getIdPlan() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.el.plan.es.obligatorio.para.una.regla.especifica"));
		}
		Long idPersona = obtenerIdPersonaConfiguracion(configuracion);
		if (idPersona != null) {
			guardarConfiguracionCargaNuevoIngresoPersona(configuracion, idPersona, idUsuario);
			return;
		}
		String regla = "INSERT INTO rel_regla_inscripcion_plan (clave_regla,id_plan,activo,usuario_modifico) "
				+ "VALUES ('CARGA_NUEVO_INGRESO',:idPlan,:activo,:usuario) ON DUPLICATE KEY UPDATE "
				+ "activo=VALUES(activo),usuario_modifico=VALUES(usuario_modifico),fecha_actualizacion=CURRENT_TIMESTAMP";
		entityManager.createNativeQuery(regla).setParameter("idPlan", configuracion.getIdPlan())
				.setParameter("activo", Boolean.TRUE.equals(configuracion.getActiva()) ? 1 : 0)
				.setParameter("usuario", idUsuario).executeUpdate();
		guardarValorParametroCarga(configuracion.getIdPlan(), "OBLIGATORIAS_REQUERIDAS", configuracion.getObligatoriasRequeridas().toString(), idUsuario);
		guardarValorParametroCarga(configuracion.getIdPlan(), "OPTATIVAS_REQUERIDAS", configuracion.getOptativasRequeridas().toString(), idUsuario);
		guardarValorParametroCarga(configuracion.getIdPlan(), "RESTRINGIR_PRIMER_SEMESTRE", Boolean.TRUE.equals(configuracion.getRestringirPrimerSemestre()) ? "1" : "0", idUsuario);
		guardarValorParametroCarga(configuracion.getIdPlan(), "MOSTRAR_SEGUNDO_SIN_OFERTA_PRIMERO", Boolean.TRUE.equals(configuracion.getMostrarSegundoSemestreSinOfertaPrimero()) ? "1" : "0", idUsuario);
		guardarValorParametroCarga(configuracion.getIdPlan(), "AUTOSELECCIONAR_OBLIGATORIAS", Boolean.TRUE.equals(configuracion.getAutoseleccionarObligatorias()) ? "1" : "0", idUsuario);
		guardarValorParametroCarga(configuracion.getIdPlan(), "BLOQUEAR_OBLIGATORIAS", Boolean.TRUE.equals(configuracion.getBloquearObligatorias()) ? "1" : "0", idUsuario);
		guardarValorParametroCarga(configuracion.getIdPlan(), "FORZAR_PRIMER_SEMESTRE_PENDIENTE", Boolean.TRUE.equals(configuracion.getForzarPrimerSemestrePendiente()) ? "1" : "0", idUsuario);
	}

	private Long obtenerIdPersonaConfiguracion(ConfiguracionCargaNuevoIngresoDTO configuracion) {
		if (configuracion.getIdPersona() != null) {
			validarPersonaConfiguracion(configuracion.getIdPersona(), configuracion.getIdPlan());
			return configuracion.getIdPersona();
		}
		if (configuracion.getUsername() == null || configuracion.getUsername().trim().isEmpty()) {
			return null;
		}
		String sql = "SELECT DISTINCT persona.id_persona FROM tbl_persona persona "
				+ "JOIN tbl_persona_aspirante aspirante ON aspirante.id_persona=persona.id_persona "
				+ "WHERE LOWER(TRIM(persona.sso_idUsuario))=LOWER(TRIM(:username)) "
				+ "AND aspirante.id_plan=:idPlan";
		List<?> personas = entityManager.createNativeQuery(sql)
				.setParameter("username", configuracion.getUsername())
				.setParameter("idPlan", configuracion.getIdPlan()).getResultList();
		if (personas.isEmpty()) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.el.username.no.existe.o.no.corresponde.al", configuracion.getUsername(), configuracion.getIdPlan()));
		}
		if (personas.size() > 1) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.el.username.esta.asociado.mas.de.una.vez", configuracion.getUsername(), configuracion.getIdPlan()));
		}
		return getLongValue(personas.get(0));
	}

	private void validarPersonaConfiguracion(Long idPersona, Long idPlan) {
		String sql = "SELECT COUNT(*) FROM tbl_persona_aspirante aspirante "
				+ "WHERE aspirante.id_persona=:idPersona AND aspirante.id_plan=:idPlan";
		Object resultado = entityManager.createNativeQuery(sql).setParameter("idPersona", idPersona)
				.setParameter("idPlan", idPlan).getSingleResult();
		if (getLongValue(resultado) == 0L) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.el.usuario.no.corresponde.al.plan", idPlan));
		}
	}

	private void guardarConfiguracionCargaNuevoIngresoPersona(ConfiguracionCargaNuevoIngresoDTO configuracion,
			Long idPersona, Long idUsuario) {
		String regla = "INSERT INTO rel_regla_inscripcion_plan_persona "
				+ "(clave_regla,id_plan,id_persona,activo,usuario_modifico) "
				+ "VALUES ('CARGA_NUEVO_INGRESO',:idPlan,:idPersona,:activo,:usuario) "
				+ "ON DUPLICATE KEY UPDATE activo=VALUES(activo),usuario_modifico=VALUES(usuario_modifico),"
				+ "fecha_actualizacion=CURRENT_TIMESTAMP";
		entityManager.createNativeQuery(regla).setParameter("idPlan", configuracion.getIdPlan())
				.setParameter("idPersona", idPersona)
				.setParameter("activo", Boolean.TRUE.equals(configuracion.getActiva()) ? 1 : 0)
				.setParameter("usuario", idUsuario).executeUpdate();
		guardarValorParametroCargaPersona(configuracion.getIdPlan(), idPersona, "OBLIGATORIAS_REQUERIDAS", configuracion.getObligatoriasRequeridas().toString(), idUsuario);
		guardarValorParametroCargaPersona(configuracion.getIdPlan(), idPersona, "OPTATIVAS_REQUERIDAS", configuracion.getOptativasRequeridas().toString(), idUsuario);
		guardarValorParametroCargaPersona(configuracion.getIdPlan(), idPersona, "RESTRINGIR_PRIMER_SEMESTRE", Boolean.TRUE.equals(configuracion.getRestringirPrimerSemestre()) ? "1" : "0", idUsuario);
		guardarValorParametroCargaPersona(configuracion.getIdPlan(), idPersona, "MOSTRAR_SEGUNDO_SIN_OFERTA_PRIMERO", Boolean.TRUE.equals(configuracion.getMostrarSegundoSemestreSinOfertaPrimero()) ? "1" : "0", idUsuario);
		guardarValorParametroCargaPersona(configuracion.getIdPlan(), idPersona, "AUTOSELECCIONAR_OBLIGATORIAS", Boolean.TRUE.equals(configuracion.getAutoseleccionarObligatorias()) ? "1" : "0", idUsuario);
		guardarValorParametroCargaPersona(configuracion.getIdPlan(), idPersona, "BLOQUEAR_OBLIGATORIAS", Boolean.TRUE.equals(configuracion.getBloquearObligatorias()) ? "1" : "0", idUsuario);
		guardarValorParametroCargaPersona(configuracion.getIdPlan(), idPersona, "FORZAR_PRIMER_SEMESTRE_PENDIENTE", Boolean.TRUE.equals(configuracion.getForzarPrimerSemestrePendiente()) ? "1" : "0", idUsuario);
	}

	private void validarConfiguracionCargaNuevoIngreso(ConfiguracionCargaNuevoIngresoDTO configuracion) {
		if (configuracion.getObligatoriasRequeridas() == null || configuracion.getObligatoriasRequeridas() < 0
				|| configuracion.getOptativasRequeridas() == null || configuracion.getOptativasRequeridas() < 0) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.las.cantidades.de.unidades.didacticas.no.pueden.ser"));
		}
		if (configuracion.getObligatoriasRequeridas() + configuracion.getOptativasRequeridas() == 0) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.la.carga.configurada.debe.requerir.al.menos.una"));
		}
		if (Boolean.TRUE.equals(configuracion.getBloquearObligatorias())
				&& !Boolean.TRUE.equals(configuracion.getAutoseleccionarObligatorias())) {
			throw new IllegalArgumentException(
					textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.no.se.pueden.bloquear.las.obligatorias.si.no"));
		}
	}

	@Override
	public void guardarConfiguracionGeneralCargaNuevoIngreso(ConfiguracionCargaNuevoIngresoDTO configuracion,
			Long idUsuario) {
		validarConfiguracionCargaNuevoIngreso(configuracion);
		String regla = "UPDATE cat_reglas_inscripcion SET activo=:activo,usuario_modifico=:usuario,"
				+ "fecha_actualizacion=CURRENT_TIMESTAMP WHERE clave='CARGA_NUEVO_INGRESO'";
		entityManager.createNativeQuery(regla)
				.setParameter("activo", Boolean.TRUE.equals(configuracion.getActiva()) ? 1 : 0)
				.setParameter("usuario", idUsuario).executeUpdate();
		guardarValorDefaultCarga("OBLIGATORIAS_REQUERIDAS", configuracion.getObligatoriasRequeridas().toString());
		guardarValorDefaultCarga("OPTATIVAS_REQUERIDAS", configuracion.getOptativasRequeridas().toString());
		guardarValorDefaultCarga("RESTRINGIR_PRIMER_SEMESTRE", Boolean.TRUE.equals(configuracion.getRestringirPrimerSemestre()) ? "1" : "0");
		guardarValorDefaultCarga("MOSTRAR_SEGUNDO_SIN_OFERTA_PRIMERO", Boolean.TRUE.equals(configuracion.getMostrarSegundoSemestreSinOfertaPrimero()) ? "1" : "0");
		guardarValorDefaultCarga("AUTOSELECCIONAR_OBLIGATORIAS", Boolean.TRUE.equals(configuracion.getAutoseleccionarObligatorias()) ? "1" : "0");
		guardarValorDefaultCarga("BLOQUEAR_OBLIGATORIAS", Boolean.TRUE.equals(configuracion.getBloquearObligatorias()) ? "1" : "0");
		guardarValorDefaultCarga("FORZAR_PRIMER_SEMESTRE_PENDIENTE", Boolean.TRUE.equals(configuracion.getForzarPrimerSemestrePendiente()) ? "1" : "0");
	}

	@Override
	public void eliminarConfiguracionCargaNuevoIngreso(ConfiguracionCargaNuevoIngresoDTO configuracion) {
		if (configuracion == null || configuracion.getIdPlan() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.el.plan.es.obligatorio.para.eliminar.la.regla"));
		}
		if (configuracion.getIdPersona() != null) {
			eliminarConfiguracionCargaNuevoIngresoPersona(configuracion);
			return;
		}
		String eliminarValores = "DELETE FROM rel_valor_parametro_regla_plan "
				+ "WHERE clave_regla='CARGA_NUEVO_INGRESO' AND id_plan=:idPlan";
		entityManager.createNativeQuery(eliminarValores).setParameter("idPlan", configuracion.getIdPlan()).executeUpdate();

		String eliminarRegla = "DELETE FROM rel_regla_inscripcion_plan "
				+ "WHERE clave_regla='CARGA_NUEVO_INGRESO' AND id_plan=:idPlan";
		int eliminadas = entityManager.createNativeQuery(eliminarRegla).setParameter("idPlan", configuracion.getIdPlan()).executeUpdate();
		if (eliminadas == 0) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.no.existe.una.regla.especifica.de.nuevo.ingreso", configuracion.getIdPlan()));
		}
	}

	private void eliminarConfiguracionCargaNuevoIngresoPersona(ConfiguracionCargaNuevoIngresoDTO configuracion) {
		String eliminarValores = "DELETE FROM rel_valor_parametro_regla_plan_persona "
				+ "WHERE clave_regla='CARGA_NUEVO_INGRESO' AND id_plan=:idPlan AND id_persona=:idPersona";
		entityManager.createNativeQuery(eliminarValores).setParameter("idPlan", configuracion.getIdPlan())
				.setParameter("idPersona", configuracion.getIdPersona()).executeUpdate();
		String eliminarRegla = "DELETE FROM rel_regla_inscripcion_plan_persona "
				+ "WHERE clave_regla='CARGA_NUEVO_INGRESO' AND id_plan=:idPlan AND id_persona=:idPersona";
		int eliminadas = entityManager.createNativeQuery(eliminarRegla)
				.setParameter("idPlan", configuracion.getIdPlan())
				.setParameter("idPersona", configuracion.getIdPersona()).executeUpdate();
		if (eliminadas == 0) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.no.existe.una.regla.especifica.de.nuevo.ingreso.2", configuracion.getUsername(), configuracion.getIdPlan()));
		}
	}

	private void guardarValorDefaultCarga(String claveParametro, String valor) {
		String sql = "UPDATE cat_parametros_regla_inscripcion SET valor_default=:valor "
				+ "WHERE clave_regla='CARGA_NUEVO_INGRESO' AND clave_parametro=:parametro";
		entityManager.createNativeQuery(sql).setParameter("valor", valor)
				.setParameter("parametro", claveParametro).executeUpdate();
	}

	private void guardarValorParametroCarga(Long idPlan, String claveParametro, String valor, Long idUsuario) {
		String sql = "INSERT INTO rel_valor_parametro_regla_plan "
				+ "(clave_regla,id_plan,clave_parametro,valor,usuario_modifico) "
				+ "VALUES ('CARGA_NUEVO_INGRESO',:idPlan,:parametro,:valor,:usuario) ON DUPLICATE KEY UPDATE "
				+ "valor=VALUES(valor),usuario_modifico=VALUES(usuario_modifico),fecha_actualizacion=CURRENT_TIMESTAMP";
		entityManager.createNativeQuery(sql).setParameter("idPlan", idPlan).setParameter("parametro", claveParametro)
				.setParameter("valor", valor).setParameter("usuario", idUsuario).executeUpdate();
	}

	private void guardarValorParametroCargaPersona(Long idPlan, Long idPersona, String claveParametro,
			String valor, Long idUsuario) {
		String sql = "INSERT INTO rel_valor_parametro_regla_plan_persona "
				+ "(clave_regla,id_plan,id_persona,clave_parametro,valor,usuario_modifico) "
				+ "VALUES ('CARGA_NUEVO_INGRESO',:idPlan,:idPersona,:parametro,:valor,:usuario) "
				+ "ON DUPLICATE KEY UPDATE valor=VALUES(valor),usuario_modifico=VALUES(usuario_modifico),"
				+ "fecha_actualizacion=CURRENT_TIMESTAMP";
		entityManager.createNativeQuery(sql).setParameter("idPlan", idPlan).setParameter("idPersona", idPersona)
				.setParameter("parametro", claveParametro).setParameter("valor", valor)
				.setParameter("usuario", idUsuario).executeUpdate();
	}

	@Override
	@SuppressWarnings("unchecked")
	public ConfiguracionCargaRegularDTO obtenerConfiguracionGeneralCargaRegular() {
		String sql = construirConsultaConfiguracionRegular(false, false);
		List<Object[]> resultados = entityManager.createNativeQuery(sql).getResultList();
		if (resultados.isEmpty()) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.no.existe.la.regla.general.carga.estudiante.regular"));
		}
		return mapearConfiguracionRegular(resultados.get(0));
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<ConfiguracionCargaRegularDTO> obtenerConfiguracionesCargaRegular() {
		return ((List<Object[]>) entityManager.createNativeQuery(construirConsultaConfiguracionRegular(true, true))
				.getResultList()).stream().map(this::mapearConfiguracionRegular).collect(Collectors.toList());
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<ConfiguracionCargaRegularDTO> obtenerPlanesDisponiblesCargaRegular() {
		String sql = "SELECT tp.id_plan AS id_plan,tp.nombre AS nombre_plan,"
				+ "cri.nombre AS nombre_regla,cri.descripcion AS descripcion_regla FROM tbl_planes tp "
				+ "JOIN cat_reglas_inscripcion cri ON cri.clave='CARGA_ESTUDIANTE_REGULAR' ORDER BY tp.nombre";
		List<Object[]> resultados = entityManager.createNativeQuery(sql).getResultList();
		return resultados.stream().map(row -> {
			ConfiguracionCargaRegularDTO dto = new ConfiguracionCargaRegularDTO();
			dto.setIdPlan(getLongValue(row[0]));
			dto.setNombrePlan((String) row[1]);
			dto.setNombreRegla((String) row[2]);
			dto.setDescripcionRegla((String) row[3]);
			return dto;
		}).collect(Collectors.toList());
	}

	@Override
	@SuppressWarnings("unchecked")
	public ConfiguracionCargaRegularDTO obtenerConfiguracionCargaRegular(Long idPlan) {
		List<Object[]> resultados = entityManager.createNativeQuery(construirConsultaConfiguracionRegular(true, false))
				.setParameter("idPlan", idPlan).getResultList();
		if (resultados.isEmpty()) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.no.existe.configuracion.de.carga.regular.para.el", idPlan));
		}
		return mapearConfiguracionRegular(resultados.get(0));
	}

	private String construirConsultaConfiguracionRegular(boolean incluirPlan, boolean soloConfiguradas) {
		String camposPlan = incluirPlan ? "tp.id_plan AS id_plan,tp.nombre AS nombre_plan,"
				: "CAST(NULL AS SIGNED) AS id_plan,CAST(NULL AS CHAR) AS nombre_plan,";
		String origen = incluirPlan
				? "FROM tbl_planes tp JOIN cat_reglas_inscripcion cri ON cri.clave='CARGA_ESTUDIANTE_REGULAR' "
				: "FROM cat_reglas_inscripcion cri ";
		String unionRegla = incluirPlan
				? (soloConfiguradas
						? "JOIN rel_regla_inscripcion_plan rrip ON rrip.clave_regla=cri.clave AND rrip.id_plan=tp.id_plan "
						: "LEFT JOIN rel_regla_inscripcion_plan rrip ON rrip.clave_regla=cri.clave AND rrip.id_plan=tp.id_plan ")
				: "";
		String unionValores = incluirPlan
				? "LEFT JOIN rel_valor_parametro_regla_plan rv ON rv.clave_regla=cri.clave AND rv.id_plan=tp.id_plan AND rv.clave_parametro=p.clave_parametro "
				: "";
		String valor = incluirPlan ? "COALESCE(rv.valor,p.valor_default)" : "p.valor_default";
		String activo = incluirPlan ? "COALESCE(rrip.activo,cri.activo)" : "cri.activo";
		String where = incluirPlan
				? (!soloConfiguradas ? "WHERE tp.id_plan=:idPlan " : "")
				: "WHERE cri.clave='CARGA_ESTUDIANTE_REGULAR' ";
		String group = incluirPlan ? "GROUP BY tp.id_plan,tp.nombre,cri.nombre,cri.descripcion,rrip.activo,cri.activo "
				: "GROUP BY cri.nombre,cri.descripcion,cri.activo ";
		return "SELECT " + camposPlan + "cri.nombre AS nombre_regla,cri.descripcion AS descripcion_regla,"
				+ activo + " AS activo_regla,"
				+ "MAX(CASE WHEN p.clave_parametro='RESTRINGIR_AVANCE_ANUAL' THEN " + valor + " END) AS restringir_avance_anual,"
				+ "MAX(CASE WHEN p.clave_parametro='PERMITIR_SEMESTRE_ADYACENTE' THEN " + valor + " END) AS permitir_semestre_adyacente,"
				+ "MAX(CASE WHEN p.clave_parametro='MINIMO_OBLIGATORIAS' THEN " + valor + " END) AS minimo_obligatorias "
				+ origen + "JOIN cat_parametros_regla_inscripcion p ON p.clave_regla=cri.clave "
				+ unionRegla + unionValores + where + group + (soloConfiguradas ? "ORDER BY tp.nombre" : "");
	}

	private ConfiguracionCargaRegularDTO mapearConfiguracionRegular(Object[] row) {
		ConfiguracionCargaRegularDTO dto = new ConfiguracionCargaRegularDTO();
		dto.setIdPlan(getLongValue(row[0]));
		dto.setNombrePlan((String) row[1]);
		dto.setNombreRegla((String) row[2]);
		dto.setDescripcionRegla((String) row[3]);
		dto.setActiva(Integer.valueOf(1).equals(getIntegerValue(row[4])));
		dto.setRestringirAvanceAnual(obtenerBooleanoConfiguracion(row[5], "RESTRINGIR_AVANCE_ANUAL", "carga regular"));
		dto.setPermitirSemestreAdyacente(obtenerBooleanoConfiguracion(row[6], "PERMITIR_SEMESTRE_ADYACENTE", "carga regular"));
		dto.setMinimoObligatorias(obtenerEnteroConfiguracion(row[7], "MINIMO_OBLIGATORIAS", "carga regular"));
		return dto;
	}

	@Override
	public void guardarConfiguracionGeneralCargaRegular(ConfiguracionCargaRegularDTO configuracion, Long idUsuario) {
		validarConfiguracionRegular(configuracion);
		actualizarEstadoRegla("CARGA_ESTUDIANTE_REGULAR", configuracion.getActiva(), idUsuario);
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_REGULAR", "RESTRINGIR_AVANCE_ANUAL", booleano(configuracion.getRestringirAvanceAnual()));
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_REGULAR", "PERMITIR_SEMESTRE_ADYACENTE", booleano(configuracion.getPermitirSemestreAdyacente()));
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_REGULAR", "MINIMO_OBLIGATORIAS", configuracion.getMinimoObligatorias().toString());
	}

	@Override
	public void guardarConfiguracionCargaRegular(ConfiguracionCargaRegularDTO configuracion, Long idUsuario) {
		validarConfiguracionRegular(configuracion);
		if (configuracion.getIdPlan() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.el.plan.es.obligatorio.para.la.carga.regular"));
		}
		guardarEstadoReglaPlan("CARGA_ESTUDIANTE_REGULAR", configuracion.getIdPlan(), configuracion.getActiva(), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_REGULAR", configuracion.getIdPlan(), "RESTRINGIR_AVANCE_ANUAL", booleano(configuracion.getRestringirAvanceAnual()), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_REGULAR", configuracion.getIdPlan(), "PERMITIR_SEMESTRE_ADYACENTE", booleano(configuracion.getPermitirSemestreAdyacente()), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_REGULAR", configuracion.getIdPlan(), "MINIMO_OBLIGATORIAS", configuracion.getMinimoObligatorias().toString(), idUsuario);
	}

	@Override
	public void eliminarConfiguracionCargaRegular(ConfiguracionCargaRegularDTO configuracion) {
		if (configuracion == null || configuracion.getIdPlan() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.el.plan.es.obligatorio.para.eliminar.la.carga"));
		}
		entityManager.createNativeQuery("DELETE FROM rel_valor_parametro_regla_plan WHERE clave_regla='CARGA_ESTUDIANTE_REGULAR' AND id_plan=:idPlan")
				.setParameter("idPlan", configuracion.getIdPlan()).executeUpdate();
		entityManager.createNativeQuery("DELETE FROM rel_regla_inscripcion_plan WHERE clave_regla='CARGA_ESTUDIANTE_REGULAR' AND id_plan=:idPlan")
				.setParameter("idPlan", configuracion.getIdPlan()).executeUpdate();
	}

	private void validarConfiguracionRegular(ConfiguracionCargaRegularDTO configuracion) {
		if (configuracion.getMinimoObligatorias() == null || configuracion.getMinimoObligatorias() < 0) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.los.limites.de.carga.regular.no.pueden.ser"));
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public ConfiguracionCargaIrregularDTO obtenerConfiguracionGeneralCargaIrregular() {
		String sql = construirConsultaConfiguracionIrregular(false, false);
		List<Object[]> resultados = entityManager.createNativeQuery(sql).getResultList();
		if (resultados.isEmpty()) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.no.existe.la.regla.general.carga.estudiante.irregular"));
		}
		return mapearConfiguracionIrregular(resultados.get(0));
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<ConfiguracionCargaIrregularDTO> obtenerConfiguracionesCargaIrregular() {
		return ((List<Object[]>) entityManager.createNativeQuery(construirConsultaConfiguracionIrregular(true, true))
				.getResultList()).stream().map(this::mapearConfiguracionIrregular).collect(Collectors.toList());
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<ConfiguracionCargaIrregularDTO> obtenerPlanesDisponiblesCargaIrregular() {
		String sql = "SELECT tp.id_plan AS id_plan,tp.nombre AS nombre_plan,"
				+ "cri.nombre AS nombre_regla,cri.descripcion AS descripcion_regla FROM tbl_planes tp "
				+ "JOIN cat_reglas_inscripcion cri ON cri.clave='CARGA_ESTUDIANTE_IRREGULAR' ORDER BY tp.nombre";
		List<Object[]> resultados = entityManager.createNativeQuery(sql).getResultList();
		return resultados.stream().map(row -> {
			ConfiguracionCargaIrregularDTO dto = new ConfiguracionCargaIrregularDTO();
			dto.setIdPlan(getLongValue(row[0]));
			dto.setNombrePlan((String) row[1]);
			dto.setNombreRegla((String) row[2]);
			dto.setDescripcionRegla((String) row[3]);
			return dto;
		}).collect(Collectors.toList());
	}

	@Override
	@SuppressWarnings("unchecked")
	public ConfiguracionCargaIrregularDTO obtenerConfiguracionCargaIrregular(Long idPlan) {
		List<Object[]> resultados = entityManager.createNativeQuery(construirConsultaConfiguracionIrregular(true, false))
				.setParameter("idPlan", idPlan).getResultList();
		if (resultados.isEmpty()) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.no.existe.configuracion.de.carga.irregular.para.el", idPlan));
		}
		return mapearConfiguracionIrregular(resultados.get(0));
	}

	private String construirConsultaConfiguracionIrregular(boolean incluirPlan, boolean soloConfiguradas) {
		String camposPlan = incluirPlan ? "tp.id_plan AS id_plan,tp.nombre AS nombre_plan,"
				: "CAST(NULL AS SIGNED) AS id_plan,CAST(NULL AS CHAR) AS nombre_plan,";
		String origen = incluirPlan
				? "FROM tbl_planes tp JOIN cat_reglas_inscripcion cri ON cri.clave='CARGA_ESTUDIANTE_IRREGULAR' "
				: "FROM cat_reglas_inscripcion cri ";
		String unionRegla = incluirPlan
				? (soloConfiguradas
						? "JOIN rel_regla_inscripcion_plan rrip ON rrip.clave_regla=cri.clave AND rrip.id_plan=tp.id_plan "
						: "LEFT JOIN rel_regla_inscripcion_plan rrip ON rrip.clave_regla=cri.clave AND rrip.id_plan=tp.id_plan ")
				: "";
		String unionValores = incluirPlan
				? "LEFT JOIN rel_valor_parametro_regla_plan rv ON rv.clave_regla=cri.clave AND rv.id_plan=tp.id_plan AND rv.clave_parametro=p.clave_parametro "
				: "";
		String valor = incluirPlan ? "COALESCE(rv.valor,p.valor_default)" : "p.valor_default";
		String activo = incluirPlan ? "COALESCE(rrip.activo,cri.activo)" : "cri.activo";
		String where = incluirPlan
				? (!soloConfiguradas ? "WHERE tp.id_plan=:idPlan " : "")
				: "WHERE cri.clave='CARGA_ESTUDIANTE_IRREGULAR' ";
		String group = incluirPlan ? "GROUP BY tp.id_plan,tp.nombre,cri.nombre,cri.descripcion,rrip.activo,cri.activo "
				: "GROUP BY cri.nombre,cri.descripcion,cri.activo ";
		return "SELECT " + camposPlan + "cri.nombre AS nombre_regla,cri.descripcion AS descripcion_regla,"
				+ activo + " AS activo_regla,"
				+ "MAX(CASE WHEN p.clave_parametro='MAX_REPROBADAS_AVANCE_ANUAL' THEN " + valor + " END) AS max_reprobadas_avance_anual,"
				+ "MAX(CASE WHEN p.clave_parametro='MIN_REPROBADAS_MISMO_SEMESTRE' THEN " + valor + " END) AS min_reprobadas_mismo_semestre,"
				+ "MAX(CASE WHEN p.clave_parametro='MIN_REPROBADAS_RESTRINGIR_OPTATIVAS' THEN " + valor + " END) AS min_reprobadas_restringir_optativas,"
				+ "MAX(CASE WHEN p.clave_parametro='MIN_OPTATIVAS_REPROBADAS_RESTRINGIR' THEN " + valor + " END) AS min_optativas_reprobadas_restringir,"
				+ "MAX(CASE WHEN p.clave_parametro='MINIMO_OBLIGATORIAS' THEN " + valor + " END) AS minimo_obligatorias,"
				+ "MAX(CASE WHEN p.clave_parametro='PERMITIR_SEMESTRE_ADYACENTE' THEN " + valor + " END) AS permitir_semestre_adyacente,"
				+ "MAX(CASE WHEN p.clave_parametro='PERMITIR_OPTATIVAS_OTROS_SEMESTRES_AVANCE' THEN " + valor + " END) AS permitir_optativas_otros_semestres_avance,"
				+ "MAX(CASE WHEN p.clave_parametro='RESTRINGIR_OPTATIVAS_POR_REZAGO' THEN " + valor + " END) AS restringir_optativas_por_rezago,"
				+ "MAX(CASE WHEN p.clave_parametro='MARCAR_REPROBADAS_OBLIGATORIAS' THEN " + valor + " END) AS marcar_reprobadas_obligatorias,"
				+ "MAX(CASE WHEN p.clave_parametro='MARCAR_REPROBADAS_OPTATIVAS' THEN " + valor + " END) AS marcar_reprobadas_optativas,"
				+ "MAX(CASE WHEN p.clave_parametro='MARCAR_OBLIGATORIAS_SEMESTRE_RESTRINGIDO' THEN " + valor + " END) AS marcar_obligatorias_semestre_restringido,"
				+ "MAX(CASE WHEN p.clave_parametro='MIN_REPROBADAS_PRIORIZAR_ASISTENTE' THEN " + valor + " END) AS min_reprobadas_priorizar_asistente,"
				+ "MAX(CASE WHEN p.clave_parametro='BLOQUEAR_REPROBADAS_PREMARCADAS' THEN p.valor_default END) AS bloquear_reprobadas_premarcadas "
				+ origen + "JOIN cat_parametros_regla_inscripcion p ON p.clave_regla=cri.clave "
				+ unionRegla + unionValores + where + group + (soloConfiguradas ? "ORDER BY tp.nombre" : "");
	}

	private ConfiguracionCargaIrregularDTO mapearConfiguracionIrregular(Object[] row) {
		ConfiguracionCargaIrregularDTO dto = new ConfiguracionCargaIrregularDTO();
		dto.setIdPlan(getLongValue(row[0]));
		dto.setNombrePlan((String) row[1]);
		dto.setNombreRegla((String) row[2]);
		dto.setDescripcionRegla((String) row[3]);
		dto.setActiva(Integer.valueOf(1).equals(getIntegerValue(row[4])));
		dto.setMaxReprobadasAvanceAnual(obtenerEnteroConfiguracion(row[5], "MAX_REPROBADAS_AVANCE_ANUAL", "carga irregular"));
		dto.setMinReprobadasMismoSemestre(obtenerEnteroConfiguracion(row[6], "MIN_REPROBADAS_MISMO_SEMESTRE", "carga irregular"));
		dto.setMinReprobadasRestringirOptativas(obtenerEnteroConfiguracion(row[7], "MIN_REPROBADAS_RESTRINGIR_OPTATIVAS", "carga irregular"));
		dto.setMinOptativasReprobadasRestringir(obtenerEnteroConfiguracion(row[8], "MIN_OPTATIVAS_REPROBADAS_RESTRINGIR", "carga irregular"));
		dto.setMinimoObligatorias(obtenerEnteroConfiguracion(row[9], "MINIMO_OBLIGATORIAS", "carga irregular"));
		dto.setPermitirSemestreAdyacente(obtenerBooleanoConfiguracion(row[10], "PERMITIR_SEMESTRE_ADYACENTE", "carga irregular"));
		dto.setPermitirOptativasOtrosSemestresAvance(obtenerBooleanoConfiguracion(row[11], "PERMITIR_OPTATIVAS_OTROS_SEMESTRES_AVANCE", "carga irregular"));
		dto.setRestringirOptativasPorRezago(obtenerBooleanoConfiguracion(row[12], "RESTRINGIR_OPTATIVAS_POR_REZAGO", "carga irregular"));
		dto.setMarcarReprobadasObligatorias(obtenerBooleanoConfiguracion(row[13], "MARCAR_REPROBADAS_OBLIGATORIAS", "carga irregular"));
		dto.setMarcarReprobadasOptativas(obtenerBooleanoConfiguracion(row[14], "MARCAR_REPROBADAS_OPTATIVAS", "carga irregular"));
		dto.setMarcarObligatoriasSemestreRestringido(obtenerBooleanoConfiguracion(row[15], "MARCAR_OBLIGATORIAS_SEMESTRE_RESTRINGIDO", "carga irregular"));
		dto.setMinReprobadasPriorizarAsistente(obtenerEnteroConfiguracion(row[16], "MIN_REPROBADAS_PRIORIZAR_ASISTENTE", "carga irregular"));
		dto.setBloquearReprobadasPremarcadas(obtenerBooleanoConfiguracion(row[17], "BLOQUEAR_REPROBADAS_PREMARCADAS", "carga irregular"));
		validarConfiguracionIrregular(dto);
		return dto;
	}

	@Override
	public void guardarConfiguracionGeneralCargaIrregular(ConfiguracionCargaIrregularDTO configuracion, Long idUsuario) {
		validarConfiguracionIrregular(configuracion);
		actualizarEstadoRegla("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getActiva(), idUsuario);
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "MAX_REPROBADAS_AVANCE_ANUAL", configuracion.getMaxReprobadasAvanceAnual().toString());
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "MIN_REPROBADAS_MISMO_SEMESTRE", configuracion.getMinReprobadasMismoSemestre().toString());
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "MIN_REPROBADAS_RESTRINGIR_OPTATIVAS", configuracion.getMinReprobadasRestringirOptativas().toString());
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "MIN_OPTATIVAS_REPROBADAS_RESTRINGIR", configuracion.getMinOptativasReprobadasRestringir().toString());
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "MINIMO_OBLIGATORIAS", configuracion.getMinimoObligatorias().toString());
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "PERMITIR_SEMESTRE_ADYACENTE", booleano(configuracion.getPermitirSemestreAdyacente()));
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "PERMITIR_OPTATIVAS_OTROS_SEMESTRES_AVANCE", booleano(configuracion.getPermitirOptativasOtrosSemestresAvance()));
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "RESTRINGIR_OPTATIVAS_POR_REZAGO", booleano(configuracion.getRestringirOptativasPorRezago()));
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "MARCAR_REPROBADAS_OBLIGATORIAS", booleano(configuracion.getMarcarReprobadasObligatorias()));
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "MARCAR_REPROBADAS_OPTATIVAS", booleano(configuracion.getMarcarReprobadasOptativas()));
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "BLOQUEAR_REPROBADAS_PREMARCADAS", booleano(configuracion.getBloquearReprobadasPremarcadas()));
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "MARCAR_OBLIGATORIAS_SEMESTRE_RESTRINGIDO", booleano(configuracion.getMarcarObligatoriasSemestreRestringido()));
		guardarValorDefaultRegla("CARGA_ESTUDIANTE_IRREGULAR", "MIN_REPROBADAS_PRIORIZAR_ASISTENTE", configuracion.getMinReprobadasPriorizarAsistente().toString());
	}

	@Override
	public void guardarConfiguracionCargaIrregular(ConfiguracionCargaIrregularDTO configuracion, Long idUsuario) {
		validarConfiguracionIrregular(configuracion);
		if (configuracion.getIdPlan() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.el.plan.es.obligatorio.para.la.carga.irregular"));
		}
		guardarEstadoReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), configuracion.getActiva(), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "MAX_REPROBADAS_AVANCE_ANUAL", configuracion.getMaxReprobadasAvanceAnual().toString(), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "MIN_REPROBADAS_MISMO_SEMESTRE", configuracion.getMinReprobadasMismoSemestre().toString(), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "MIN_REPROBADAS_RESTRINGIR_OPTATIVAS", configuracion.getMinReprobadasRestringirOptativas().toString(), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "MIN_OPTATIVAS_REPROBADAS_RESTRINGIR", configuracion.getMinOptativasReprobadasRestringir().toString(), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "MINIMO_OBLIGATORIAS", configuracion.getMinimoObligatorias().toString(), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "PERMITIR_SEMESTRE_ADYACENTE", booleano(configuracion.getPermitirSemestreAdyacente()), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "PERMITIR_OPTATIVAS_OTROS_SEMESTRES_AVANCE", booleano(configuracion.getPermitirOptativasOtrosSemestresAvance()), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "RESTRINGIR_OPTATIVAS_POR_REZAGO", booleano(configuracion.getRestringirOptativasPorRezago()), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "MARCAR_REPROBADAS_OBLIGATORIAS", booleano(configuracion.getMarcarReprobadasObligatorias()), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "MARCAR_REPROBADAS_OPTATIVAS", booleano(configuracion.getMarcarReprobadasOptativas()), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "MARCAR_OBLIGATORIAS_SEMESTRE_RESTRINGIDO", booleano(configuracion.getMarcarObligatoriasSemestreRestringido()), idUsuario);
		guardarValorReglaPlan("CARGA_ESTUDIANTE_IRREGULAR", configuracion.getIdPlan(), "MIN_REPROBADAS_PRIORIZAR_ASISTENTE", configuracion.getMinReprobadasPriorizarAsistente().toString(), idUsuario);
	}

	@Override
	public void eliminarConfiguracionCargaIrregular(ConfiguracionCargaIrregularDTO configuracion) {
		if (configuracion == null || configuracion.getIdPlan() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.el.plan.es.obligatorio.para.eliminar.la.carga.2"));
		}
		entityManager.createNativeQuery("DELETE FROM rel_valor_parametro_regla_plan WHERE clave_regla='CARGA_ESTUDIANTE_IRREGULAR' AND id_plan=:idPlan")
				.setParameter("idPlan", configuracion.getIdPlan()).executeUpdate();
		entityManager.createNativeQuery("DELETE FROM rel_regla_inscripcion_plan WHERE clave_regla='CARGA_ESTUDIANTE_IRREGULAR' AND id_plan=:idPlan")
				.setParameter("idPlan", configuracion.getIdPlan()).executeUpdate();
	}

	private void validarConfiguracionIrregular(ConfiguracionCargaIrregularDTO configuracion) {
		if (configuracion == null || configuracion.getMinReprobadasPriorizarAsistente() == null || configuracion.getMinReprobadasPriorizarAsistente() < 1) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.el.umbral.de.reprobadas.para.el.asistente.debe"));
		}
		if (configuracion == null || configuracion.getActiva() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.la.configuracion.irregular.y.su.estado.son.obligatorios"));
		}
		if (configuracion.getMaxReprobadasAvanceAnual() == null || configuracion.getMaxReprobadasAvanceAnual() < 1) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.maximo.de.reprobadas.totales.para"));
		}
		if (configuracion.getMinReprobadasMismoSemestre() == null || configuracion.getMinReprobadasMismoSemestre() < 1) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.restringir.a.un.semestre.a"));
		}
		if (configuracion.getMinReprobadasRestringirOptativas() == null || configuracion.getMinReprobadasRestringirOptativas() < 1) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.restringir.optativas.a.partir.de"));
		}
		if (configuracion.getMinOptativasReprobadasRestringir() == null || configuracion.getMinOptativasReprobadasRestringir() < 1) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.restringir.optativas.a.partir.de.2"));
		}
		if (configuracion.getMinimoObligatorias() == null || configuracion.getMinimoObligatorias() < 0) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.minimo.de.obligatorias.seleccionadas"));
		}
		if (configuracion.getPermitirSemestreAdyacente() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.permitir.semestre.complementario.del.mismo"));
		}
		if (configuracion.getPermitirOptativasOtrosSemestresAvance() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.permitir.optativas.de.otros.semestres"));
		}
		if (configuracion.getRestringirOptativasPorRezago() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.aplicar.restriccion.de.optativas.en"));
		}
		if (configuracion.getMarcarReprobadasObligatorias() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.exigir.seleccion.de.obligatorias.reprobadas"));
		}
		if (configuracion.getMarcarReprobadasOptativas() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.exigir.seleccion.de.optativas.reprobadas"));
		}
		if (configuracion.getMarcarObligatoriasSemestreRestringido() == null) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.exigir.todas.las.obligatorias.del"));
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public int obtenerOptativasRequeridasParaCargaMinima(Long idPlan) {
        String sql = "SELECT COALESCE(v.valor, p.valor_default) "
            + "FROM cat_parametros_regla_inscripcion p "
            + "LEFT JOIN rel_regla_inscripcion_plan r ON r.clave_regla=p.clave_regla AND r.id_plan=:plan AND r.activo=1 "
            + "LEFT JOIN rel_valor_parametro_regla_plan v ON v.clave_regla=r.clave_regla "
            + "AND v.id_plan=r.id_plan AND v.clave_parametro=p.clave_parametro "
            + "WHERE p.clave_regla='RESTRICCIONES_ACADEMICAS_GENERALES' "
            + "AND p.clave_parametro='OPTATIVAS_REQUERIDAS_PLAN'";
        Object valor = entityManager.createNativeQuery(sql).setParameter("plan", idPlan).getSingleResult();
        return obtenerEnteroConfiguracion(valor, "OPTATIVAS_REQUERIDAS_PLAN", "plan " + idPlan);
    }

    @Override
	public ConfiguracionCargaRegularDTO obtenerConfiguracionRestriccionesAcademicasGenerales() {
		String sql = "SELECT cri.nombre AS nombre_regla,cri.descripcion AS descripcion_regla,cri.activo AS activo_regla,"
				+ "MAX(CASE WHEN p.clave_parametro='PORCENTAJE_MINIMO_TRAMO_FINAL' THEN p.valor_default END) AS porcentaje_minimo_tramo_final,"
				+ "MAX(CASE WHEN p.clave_parametro='SEMESTRE_INICIO_TRAMO_FINAL' THEN p.valor_default END) AS semestre_inicio_tramo_final,"
				+ "MAX(CASE WHEN p.clave_parametro='VALIDAR_REZAGOS_SERIADOS' THEN p.valor_default END) AS validar_rezagos_seriados,"
				+ "MAX(CASE WHEN p.clave_parametro='SEMESTRE_DESTINO_REZAGOS' THEN p.valor_default END) AS semestre_destino_rezagos,"
				+ "MAX(CASE WHEN p.clave_parametro='SEMESTRE_INICIAL_ANTECEDENTES' THEN p.valor_default END) AS semestre_inicial_antecedentes,"
				+ "MAX(CASE WHEN p.clave_parametro='SEMESTRE_FINAL_ANTECEDENTES' THEN p.valor_default END) AS semestre_final_antecedentes,"
				+ "MAX(CASE WHEN p.clave_parametro='MAXIMO_OPTATIVAS_POR_BLOQUE' THEN p.valor_default END) AS maximo_optativas_bloque,"
				+ "MAX(CASE WHEN p.clave_parametro='OPTATIVAS_APROBADAS_PARA_OPCIONALES' THEN p.valor_default END) AS optativas_aprobadas_opcionales,"
				+ "MAX(CASE WHEN p.clave_parametro='IMPEDIR_CLAVE_OPTATIVA_REPETIDA' THEN p.valor_default END) AS impedir_clave_optativa_repetida,"
				+ "MAX(CASE WHEN p.clave_parametro='MAXIMO_ELECTIVAS_POR_PERIODO' THEN p.valor_default END) AS maximo_electivas_periodo,"
				+ "MAX(CASE WHEN p.clave_parametro='LIMITE_REPROBACIONES_POR_MATERIA' THEN p.valor_default END) AS limite_reprobaciones_por_materia,"
				+ "MAX(CASE WHEN p.clave_parametro='SEMESTRE_MINIMO_ELECTIVAS' THEN p.valor_default END) AS semestre_minimo_electivas,"
				+ "MAX(CASE WHEN p.clave_parametro='PRIMER_SEMESTRE_ORIGEN_ELECTIVAS' THEN p.valor_default END) AS primer_semestre_origen_electivas,"
				+ "MAX(CASE WHEN p.clave_parametro='SEGUNDO_SEMESTRE_ORIGEN_ELECTIVAS' THEN p.valor_default END) AS segundo_semestre_origen_electivas,"
				+ "MAX(CASE WHEN p.clave_parametro='OPTATIVAS_REQUERIDAS_PLAN' THEN p.valor_default END) AS optativas_requeridas_plan,"
				+ "MAX(CASE WHEN p.clave_parametro='OPTATIVAS_SOLO_REQUERIDAS' THEN p.valor_default END) AS optativas_solo_requeridas,"
				+ "MAX(CASE WHEN p.clave_parametro='MENSAJE_OPTATIVA_SOLO_REQUERIDA' THEN p.valor_default END) AS mensaje_optativa_solo_requerida,"
				+ "MAX(CASE WHEN p.clave_parametro='SEMESTRE_APLICACION_AVANCE_ANUAL' THEN p.valor_default END) AS semestre_aplicacion_avance_anual,"
                + "MAX(CASE WHEN p.clave_parametro='LIMITAR_OPTATIVAS_ORDINARIAS_POR_PERIODO' THEN p.valor_default END),"
                + "MAX(CASE WHEN p.clave_parametro='MAXIMO_OPTATIVAS_ORDINARIAS_POR_PERIODO' THEN p.valor_default END),"
                + "MAX(CASE WHEN p.clave_parametro='PRIORIZAR_OPTATIVAS_SEMESTRE_REFERENCIA' THEN p.valor_default END),"
                + "MAX(CASE WHEN p.clave_parametro='VALIDAR_COMPOSICION_CARGA_MINIMA' THEN p.valor_default END),"
                + "MAX(CASE WHEN p.clave_parametro='REGISTRAR_EXCEPCIONES_CARGA_MINIMA' THEN p.valor_default END),"
                + "MAX(CASE WHEN p.clave_parametro='VALIDAR_CARGA_INTEGRAL' THEN p.valor_default END),"
                + "MAX(CASE WHEN p.clave_parametro='PERMITIR_REGULARIZACION_TRAS_CONCLUSION' THEN p.valor_default END) "
				+ "FROM cat_reglas_inscripcion cri JOIN cat_parametros_regla_inscripcion p ON p.clave_regla=cri.clave "
				+ "WHERE cri.clave='RESTRICCIONES_ACADEMICAS_GENERALES' GROUP BY cri.nombre,cri.descripcion,cri.activo";
		List<Object[]> resultados = entityManager.createNativeQuery(sql).getResultList();
		if (resultados.isEmpty()) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.no.existe.la.regla.restricciones.academicas.generales"));
		}
		Object[] row = resultados.get(0);
		ConfiguracionCargaRegularDTO dto = new ConfiguracionCargaRegularDTO();
		dto.setNombreRegla((String) row[0]);
		dto.setDescripcionRegla((String) row[1]);
		dto.setActiva(Integer.valueOf(1).equals(getIntegerValue(row[2])));
		dto.setPorcentajeMinimoTramoFinal(obtenerEnteroConfiguracion(row[3], "PORCENTAJE_MINIMO_TRAMO_FINAL", "general"));
		dto.setSemestreInicioTramoFinal(obtenerEnteroConfiguracion(row[4], "SEMESTRE_INICIO_TRAMO_FINAL", "general"));
		dto.setValidarRezagosSeriados(obtenerBooleanoConfiguracion(row[5], "VALIDAR_REZAGOS_SERIADOS", "general"));
		dto.setSemestreDestinoRezagos(obtenerEnteroConfiguracion(row[6], "SEMESTRE_DESTINO_REZAGOS", "general"));
		dto.setSemestreInicialAntecedentes(obtenerEnteroConfiguracion(row[7], "SEMESTRE_INICIAL_ANTECEDENTES", "general"));
		dto.setSemestreFinalAntecedentes(obtenerEnteroConfiguracion(row[8], "SEMESTRE_FINAL_ANTECEDENTES", "general"));
		dto.setMaximoOptativasPorBloque(obtenerEnteroConfiguracion(row[9], "MAXIMO_OPTATIVAS_POR_BLOQUE", "general"));
		dto.setOptativasAprobadasParaOpcionales(obtenerEnteroConfiguracion(row[10], "OPTATIVAS_APROBADAS_PARA_OPCIONALES", "general"));
		dto.setImpedirClaveOptativaRepetida(obtenerBooleanoConfiguracion(row[11], "IMPEDIR_CLAVE_OPTATIVA_REPETIDA", "general"));
		dto.setMaximoElectivasPorPeriodo(obtenerEnteroConfiguracion(row[12], "MAXIMO_ELECTIVAS_POR_PERIODO", "general"));
		dto.setLimiteReprobacionesPorMateria(obtenerEnteroConfiguracion(row[13], "LIMITE_REPROBACIONES_POR_MATERIA", "general"));
		dto.setSemestreMinimoElectivas(obtenerEnteroConfiguracion(row[14], "SEMESTRE_MINIMO_ELECTIVAS", "general"));
		dto.setPrimerSemestreOrigenElectivas(obtenerEnteroConfiguracion(row[15], "PRIMER_SEMESTRE_ORIGEN_ELECTIVAS", "general"));
		dto.setSegundoSemestreOrigenElectivas(obtenerEnteroConfiguracion(row[16], "SEGUNDO_SEMESTRE_ORIGEN_ELECTIVAS", "general"));
		dto.setOptativasRequeridasPlan(obtenerEnteroConfiguracion(row[17], "OPTATIVAS_REQUERIDAS_PLAN", "general"));
		if(row[18]==null || row[19]==null)throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.faltan.parametros.de.optativas.requeridas.adicionales.ejecute.r080"));
		dto.setOptativasSoloRequeridas(row[18].toString());
		dto.setMensajeOptativaSoloRequerida(row[19].toString());
		dto.setSemestreAplicacionAvanceAnual(row[20] == null ? null : row[20].toString());
        dto.setPriorizarOptativasSemestreReferencia(obtenerBooleanoConfiguracion(row[23], "PRIORIZAR_OPTATIVAS_SEMESTRE_REFERENCIA", "general"));
        dto.setValidarComposicionCargaMinima(obtenerBooleanoConfiguracion(row[24], "VALIDAR_COMPOSICION_CARGA_MINIMA", "general"));
        dto.setRegistrarExcepcionesCargaMinima(obtenerBooleanoConfiguracion(row[25], "REGISTRAR_EXCEPCIONES_CARGA_MINIMA", "general"));
        dto.setValidarCargaIntegral(obtenerBooleanoConfiguracion(row[26], "VALIDAR_CARGA_INTEGRAL", "general"));
        dto.setPermitirRegularizacionTrasConclusion(obtenerBooleanoConfiguracion(row[27],
            "PERMITIR_REGULARIZACION_TRAS_CONCLUSION", "general"));
        dto.setLimitarOptativasOrdinariasPorPeriodo(obtenerBooleanoConfiguracion(row[21], "LIMITAR_OPTATIVAS_ORDINARIAS_POR_PERIODO", "general"));
        dto.setMaximoOptativasOrdinariasPorPeriodo(obtenerEnteroConfiguracion(row[22], "MAXIMO_OPTATIVAS_ORDINARIAS_POR_PERIODO", "general"));
		validarRestriccionesAcademicas(dto);
		return dto;
	}

	@Override
	public void guardarConfiguracionRestriccionesAcademicasGenerales(ConfiguracionCargaRegularDTO configuracion,
			Long idUsuario) {
		validarRestriccionesAcademicas(configuracion);
		actualizarEstadoRegla("RESTRICCIONES_ACADEMICAS_GENERALES", configuracion.getActiva(), idUsuario);
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "PORCENTAJE_MINIMO_TRAMO_FINAL", configuracion.getPorcentajeMinimoTramoFinal().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "SEMESTRE_INICIO_TRAMO_FINAL", configuracion.getSemestreInicioTramoFinal().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "VALIDAR_REZAGOS_SERIADOS", booleano(configuracion.getValidarRezagosSeriados()));
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "SEMESTRE_DESTINO_REZAGOS", configuracion.getSemestreDestinoRezagos().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "SEMESTRE_INICIAL_ANTECEDENTES", configuracion.getSemestreInicialAntecedentes().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "SEMESTRE_FINAL_ANTECEDENTES", configuracion.getSemestreFinalAntecedentes().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "MAXIMO_OPTATIVAS_POR_BLOQUE", configuracion.getMaximoOptativasPorBloque().toString());
        guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "VALIDAR_CARGA_INTEGRAL",
            booleano(configuracion.getValidarCargaIntegral()));
        guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "PERMITIR_REGULARIZACION_TRAS_CONCLUSION",
            booleano(configuracion.getPermitirRegularizacionTrasConclusion()));
        guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "REGISTRAR_EXCEPCIONES_CARGA_MINIMA",
            booleano(configuracion.getRegistrarExcepcionesCargaMinima()));
        guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "VALIDAR_COMPOSICION_CARGA_MINIMA",
            booleano(configuracion.getValidarComposicionCargaMinima()));
        guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "PRIORIZAR_OPTATIVAS_SEMESTRE_REFERENCIA",
            booleano(configuracion.getPriorizarOptativasSemestreReferencia()));
        guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "LIMITAR_OPTATIVAS_ORDINARIAS_POR_PERIODO",
            booleano(configuracion.getLimitarOptativasOrdinariasPorPeriodo()));
        guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "MAXIMO_OPTATIVAS_ORDINARIAS_POR_PERIODO",
            configuracion.getMaximoOptativasOrdinariasPorPeriodo().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "OPTATIVAS_APROBADAS_PARA_OPCIONALES", configuracion.getOptativasAprobadasParaOpcionales().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "IMPEDIR_CLAVE_OPTATIVA_REPETIDA", booleano(configuracion.getImpedirClaveOptativaRepetida()));
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "MAXIMO_ELECTIVAS_POR_PERIODO", configuracion.getMaximoElectivasPorPeriodo().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "LIMITE_REPROBACIONES_POR_MATERIA", configuracion.getLimiteReprobacionesPorMateria().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "SEMESTRE_MINIMO_ELECTIVAS", configuracion.getSemestreMinimoElectivas().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "PRIMER_SEMESTRE_ORIGEN_ELECTIVAS", configuracion.getPrimerSemestreOrigenElectivas().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "SEGUNDO_SEMESTRE_ORIGEN_ELECTIVAS", configuracion.getSegundoSemestreOrigenElectivas().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "OPTATIVAS_REQUERIDAS_PLAN", configuracion.getOptativasRequeridasPlan().toString());
		// Compatibilidad con instalaciones aún sin actualizar; no es una configuración independiente.
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "MINIMO_OPTATIVAS_PLAN_ASISTENTE", configuracion.getOptativasRequeridasPlan().toString());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "OPTATIVAS_SOLO_REQUERIDAS", configuracion.getOptativasSoloRequeridas());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "MENSAJE_OPTATIVA_SOLO_REQUERIDA", configuracion.getMensajeOptativaSoloRequerida());
		guardarValorDefaultRegla("RESTRICCIONES_ACADEMICAS_GENERALES", "SEMESTRE_APLICACION_AVANCE_ANUAL",
				configuracion.getSemestresAplicacionAvanceAnual().stream().map(String::valueOf).collect(Collectors.joining(",")));
	}

	private void validarRestriccionesAcademicas(ConfiguracionCargaRegularDTO configuracion) {
		configuracion.getSemestresAplicacionAvanceAnual();
		if (configuracion.getLimiteReprobacionesPorMateria() == null || configuracion.getLimiteReprobacionesPorMateria() < 1 || configuracion.getLimiteReprobacionesPorMateria()>3) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.el.limite.de.oportunidades.por.ud.debe.estar"));
		}
		if (configuracion.getSemestreMinimoElectivas() == null || configuracion.getSemestreMinimoElectivas() < 1) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.semestre.minimo.de.los.espacios"));
		}
		if (configuracion.getPrimerSemestreOrigenElectivas() == null || configuracion.getPrimerSemestreOrigenElectivas() < 1) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.primer.semestre.de.origen.para"));
		}
		if (configuracion.getSegundoSemestreOrigenElectivas() == null || configuracion.getSegundoSemestreOrigenElectivas() < 1) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.segundo.semestre.de.origen.para"));
		}
		if (configuracion.getOptativasRequeridasPlan() == null || configuracion.getOptativasRequeridasPlan() < 0) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.valor.no.valido.optativas.requeridas.del.plan"));
		}
		String soloRequeridas=configuracion.getOptativasSoloRequeridas();
		String mensaje=configuracion.getMensajeOptativaSoloRequerida();
		if(soloRequeridas==null || soloRequeridas.length()>1000)
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.indica.las.optativas.solo.requeridas.usa.vacio.para"));
		if(mensaje==null || mensaje.trim().isEmpty() || mensaje.length()>1000 || !mensaje.contains("{unidad}")
			|| mensaje.replace("{unidad}","").contains("{") || mensaje.replace("{unidad}","").contains("}")) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.el.mensaje.de.optativa.solo.requerida.debe.contener"));
		}
		if (configuracion.getPorcentajeMinimoTramoFinal() == null || configuracion.getPorcentajeMinimoTramoFinal() < 0
				|| configuracion.getPorcentajeMinimoTramoFinal() > 100) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.el.porcentaje.del.tramo.final.debe.estar.entre"));
		}
		if (configuracion.getSemestreInicioTramoFinal() == null || configuracion.getSemestreInicioTramoFinal() < 1
				|| configuracion.getSemestreDestinoRezagos() == null || configuracion.getSemestreDestinoRezagos() < 1
				|| configuracion.getSemestreInicialAntecedentes() == null || configuracion.getSemestreInicialAntecedentes() < 1
				|| configuracion.getSemestreFinalAntecedentes() == null
				|| configuracion.getSemestreFinalAntecedentes() < configuracion.getSemestreInicialAntecedentes()
				|| configuracion.getMaximoOptativasPorBloque() == null || configuracion.getMaximoOptativasPorBloque() < 0
                || configuracion.getPriorizarOptativasSemestreReferencia() == null
                || configuracion.getValidarComposicionCargaMinima() == null
                || configuracion.getRegistrarExcepcionesCargaMinima() == null
                || configuracion.getValidarCargaIntegral() == null
                || configuracion.getLimitarOptativasOrdinariasPorPeriodo() == null
                || configuracion.getMaximoOptativasOrdinariasPorPeriodo() == null
                || configuracion.getMaximoOptativasOrdinariasPorPeriodo() < 0
				|| configuracion.getOptativasAprobadasParaOpcionales() == null
				|| configuracion.getOptativasAprobadasParaOpcionales() < 0
				|| configuracion.getMaximoElectivasPorPeriodo() == null || configuracion.getMaximoElectivasPorPeriodo() < 0) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.los.parametros.academicos.generales.no.son.validos"));
		}
	}

	private void actualizarEstadoRegla(String claveRegla, Boolean activa, Long idUsuario) {
		entityManager.createNativeQuery("UPDATE cat_reglas_inscripcion SET activo=:activo,usuario_modifico=:usuario,fecha_actualizacion=CURRENT_TIMESTAMP WHERE clave=:regla")
				.setParameter("activo", Boolean.TRUE.equals(activa) ? 1 : 0).setParameter("usuario", idUsuario)
				.setParameter("regla", claveRegla).executeUpdate();
	}

	private void guardarEstadoReglaPlan(String claveRegla, Long idPlan, Boolean activa, Long idUsuario) {
		String sql = "INSERT INTO rel_regla_inscripcion_plan (clave_regla,id_plan,activo,usuario_modifico) "
				+ "VALUES (:regla,:idPlan,:activo,:usuario) ON DUPLICATE KEY UPDATE activo=VALUES(activo),"
				+ "usuario_modifico=VALUES(usuario_modifico),fecha_actualizacion=CURRENT_TIMESTAMP";
		entityManager.createNativeQuery(sql).setParameter("regla", claveRegla).setParameter("idPlan", idPlan)
				.setParameter("activo", Boolean.TRUE.equals(activa) ? 1 : 0).setParameter("usuario", idUsuario).executeUpdate();
	}

	private void guardarValorDefaultRegla(String claveRegla, String parametro, String valor) {
		entityManager.createNativeQuery("UPDATE cat_parametros_regla_inscripcion SET valor_default=:valor WHERE clave_regla=:regla AND clave_parametro=:parametro")
				.setParameter("valor", valor).setParameter("regla", claveRegla).setParameter("parametro", parametro).executeUpdate();
	}

	private void guardarValorReglaPlan(String claveRegla, Long idPlan, String parametro, String valor, Long idUsuario) {
		String sql = "INSERT INTO rel_valor_parametro_regla_plan (clave_regla,id_plan,clave_parametro,valor,usuario_modifico) "
				+ "VALUES (:regla,:idPlan,:parametro,:valor,:usuario) ON DUPLICATE KEY UPDATE valor=VALUES(valor),"
				+ "usuario_modifico=VALUES(usuario_modifico),fecha_actualizacion=CURRENT_TIMESTAMP";
		entityManager.createNativeQuery(sql).setParameter("regla", claveRegla).setParameter("idPlan", idPlan)
				.setParameter("parametro", parametro).setParameter("valor", valor).setParameter("usuario", idUsuario).executeUpdate();
	}

	private String booleano(Boolean valor) {
		return Boolean.TRUE.equals(valor) ? "1" : "0";
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<AprobacionAsignaturasPorSemestreDTO> obtenerAprobacionAsignaturasPorSemestre(Long idPlan,
			Long idPersona) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ");
		sql.append("       tmcu2.id, ");
		sql.append("       tmcu2.nombre, ");
		sql.append("       (SELECT COUNT(DISTINCT tlfdp.id_programa) ");
		sql.append("        FROM tbl_malla_curricular tmll ");
		sql.append("        JOIN tbl_malla_curricular tmll2 ");
		sql.append("          ON tmll2.id_padre = tmll.id ");
		sql.append("         AND tmll2.activo = 1 ");
		sql.append("        JOIN tbl_ficha_descriptiva_programa tlfdp ");
		sql.append("          ON tlfdp.id_categoria_mdl = tmll2.id_categoria_mdl ");
		sql.append("         AND tlfdp.tipo = 'Obligatoria' ");
		sql.append("        WHERE tmll.id_padre = tmcu2.id ");
		sql.append("       ) AS asignaturasObligatoriasPorPrograma, ");
		sql.append("       (SELECT COUNT(DISTINCT fdPlan.id_programa) ");
		sql.append("        FROM tbl_ficha_descriptiva_programa fdPlan ");
		sql.append("        INNER JOIN tbl_malla_curricular tmcc ON tmcc.id = fdPlan.id_eje_capacitacion ");
		sql.append("        INNER JOIN tbl_malla_curricular tmcc2 ON tmcc2.id = tmcc.id_padre ");
		sql.append("        WHERE fdPlan.id_plan = :idPlan AND fdPlan.tipo = 'Obligatoria' ");
		sql.append("          AND tmcc2.nombre = tmcu2.nombre ");
		sql.append("          AND EXISTS( ");
		sql.append("              SELECT 1 FROM rel_grupo_participante rgp2 ");
		sql.append("              INNER JOIN tbl_grupos tg2 ON tg2.id = rgp2.id_grupo ");
		sql.append("              INNER JOIN tbl_eventos te2 ON te2.id_evento = tg2.id_evento ");
		sql.append("              INNER JOIN tbl_ficha_descriptiva_programa fd2 ON fd2.id_programa = te2.id_programa ");
		sql.append("              WHERE rgp2.id_persona_participante = :idPersona ");
		sql.append("                AND tg2.acta_cerrada = 1 AND rgp2.calificacion_final >= fd2.calificacion_min_aprobatoria ");
        sql.append(" AND " + participacionSinBaja("rgp2","tg2","te2","fd2") + " ");
		sql.append("                AND LOWER(TRIM(fd2.nombre_tentativo)) = LOWER(TRIM(fdPlan.nombre_tentativo)) ");
		sql.append("          ) ");
		sql.append("       ) AS asignaturasAprobadas ");
		sql.append("FROM tbl_malla_curricular tmcu ");
		sql.append("INNER JOIN tbl_malla_curricular tmcu2 ");
		sql.append("        ON tmcu2.id_padre = tmcu.id ");
		sql.append("WHERE tmcu.id_plan = :idPlan ");
		sql.append("ORDER BY CAST(SUBSTRING_INDEX(tmcu2.nombre, ' ', -1) AS UNSIGNED), tmcu2.id");

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString()).setParameter("idPlan", idPlan)
				.setParameter("idPersona", idPersona).getResultList();

		return resultados.stream().map(this::mapearAprobacionAsignaturasPorSemestre).collect(Collectors.toList());
	}

	private AprobacionAsignaturasPorSemestreDTO mapearAprobacionAsignaturasPorSemestre(Object[] row) {
		AprobacionAsignaturasPorSemestreDTO dto = new AprobacionAsignaturasPorSemestreDTO();
		dto.setIdMallaCurricular(getLongValue(row[0])); // tmcu2.id
		dto.setSemestre((String) row[1]); // tmcu2.nombre
		dto.setAsignaturasObligatoriasPorPrograma(getLongValue(row[2])); // subquery COUNT(...)
		dto.setAsignaturasAprobadas(getLongValue(row[3])); // subquery COUNT(...)
		return dto;
	}

}
