package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import java.util.List;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview.TablaCurricularAsistidaBean.FilaAsistidaDTO;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview.TablaCurricularAsistidaBean.MotivoVisualDTO;

/** Traduce decisiones V2 en recomendaciones del Asistente, sin recalcular reglas. */
public class AsistenteCurricularV2ResultadoAdapter {
	private static final String MENSAJE_RN_6_4 = "Tienes 4 o más unidades reprobadas. En este periodo solo puedes inscribir unidades para regularizarte: reprobadas, pendientes por baja y obligatorias de semestres anteriores.";
	private static final String MENSAJE_RN_6_4_GESTOR = "El estudiante tiene 4 o más unidades reprobadas. En este periodo solo puede inscribir unidades para regularizarse: reprobadas, pendientes por baja y obligatorias de semestres anteriores.";

	public void aplicar(FilaAsistidaDTO fila, DecisionUnidadCurricularV2DTO decision) {
		aplicar(fila, decision, false);
	}

	public void aplicar(FilaAsistidaDTO fila, DecisionUnidadCurricularV2DTO decision, boolean vistaGestor) {
		if (fila == null || decision == null) return;
		if (decision.getMotivos().contains(CodigoMotivoCurricularV2.LIMITE_INTENTOS)) {
			fila.setBloqueada(Boolean.TRUE);
			fila.setSeleccionable(Boolean.FALSE);
			fila.setPrioritaria(Boolean.FALSE);
			fila.setRecomendada(Boolean.FALSE);
			fila.setPrioridad("REQUIERE_REVISION");
			fila.setMotivoPrincipal("Oportunidades agotadas: se canaliza a la DAEAE (RN 1.4).");
			fila.setAccionSugerida("Consulta la orientación institucional para revisar tu caso.");
			fila.getMotivos().clear();
			fila.getMotivos().add(crearMotivo("RN_1_4", "RESTRICCION", fila.getMotivoPrincipal(), true));
			return;
		}
		// Una UD ya inscrita no es una candidata de selección. Su resultado
		// pendiente prevalece sobre restricciones de una carga futura.
		if ("EN_CURSO".equalsIgnoreCase(fila.getEstatusPeriodo())
				|| "EN CURSO".equalsIgnoreCase(fila.getEstatusPeriodo())) {
			fila.setBloqueada(Boolean.FALSE);
			fila.setSeleccionable(Boolean.FALSE);
			fila.setRecomendada(Boolean.FALSE);
			fila.setMotivoPrincipal("Inscrita en el periodo actual; el resultado está pendiente.");
			fila.setAccionSugerida("No requiere acción: espera el resultado de la UD.");
			fila.getMotivos().clear();
			return;
		}
		boolean habilitada = Boolean.TRUE.equals(decision.getHabilitada());
		boolean ofertaDisponible = decision.getOfertaEvaluadaV2() == null ? habilitada : Boolean.TRUE.equals(decision.getOfertaEvaluadaV2());
		boolean restriccionAcademica = !habilitada && tieneRestriccionAcademica(decision.getMotivos());
		fila.setBloqueada(Boolean.valueOf(restriccionAcademica));
		fila.setSeleccionable(Boolean.valueOf(habilitada && ofertaDisponible));
		if (restriccionAcademica || !ofertaDisponible) fila.setRecomendada(Boolean.FALSE);
		if (Boolean.TRUE.equals(decision.getPrioritaria())) {
			fila.setPrioritaria(Boolean.TRUE);
			fila.setPrioridad("PRIORITARIA");
		}
		if (!decision.getMotivos().isEmpty()) {
			String motivo = esRestriccionRn64(decision.getMotivos()) ? mensajeRn64(vistaGestor)
					: (Boolean.TRUE.equals(decision.getPrioritaria()) && esAdeudoVigente(fila)
							? "Adeudo vigente: se regulariza recursando la misma UD."
							: describirMotivos(decision.getMotivos()));
			fila.setMotivoPrincipal(motivo);
			if (Boolean.TRUE.equals(decision.getPrioritaria()) && esAdeudoVigente(fila)) {
				// "Cuando tenga oferta" sólo aplica si la UD no está ofertada en el periodo.
				fila.setAccionSugerida(Boolean.TRUE.equals(fila.getOfertada())
						? "Inclúyela en tu carga de regularización."
						: "Inclúyela en tu carga cuando tenga oferta.");
			}
			if (esRestriccionRn64(decision.getMotivos())) {
				// RN-6.4 prevalece como causa de la no admisibilidad. La seriación
				// se conserva como una condición adicional, no como causa principal.
				fila.getMotivos().add(0, crearMotivo("RN_6_4", "RESTRICCION", mensajeRn64(vistaGestor), true));
				if (tieneSeriacion(decision.getMotivos())) {
					fila.getMotivos().add(1, crearMotivo("SERIACION", "RESTRICCION",
							"Además, debes acreditar previamente sus prerrequisitos.", true));
				}
			} else {
				fila.getMotivos().add(0, crearMotivo("CURRICULAR", restriccionAcademica ? "RESTRICCION" : "INFORMACION",
						motivo, restriccionAcademica));
			}
		}
	}

	private String mensajeRn64(boolean vistaGestor) {
		return vistaGestor ? MENSAJE_RN_6_4_GESTOR : MENSAJE_RN_6_4;
	}

	private MotivoVisualDTO crearMotivo(String codigo, String severidad, String mensaje, boolean bloqueante) {
		MotivoVisualDTO visual = new MotivoVisualDTO();
		visual.setCodigo(codigo);
		visual.setSeveridad(severidad);
		visual.setMensajeCorto(mensaje);
		visual.setMensajeDetallado(mensaje);
		visual.setBloqueante(Boolean.valueOf(bloqueante));
		return visual;
	}

	private boolean esAdeudoVigente(FilaAsistidaDTO fila) {
		return fila != null && ("REPROBADA".equalsIgnoreCase(fila.getEstatusHistorico())
				|| "NO_ACREDITADA".equalsIgnoreCase(fila.getEstatusHistorico()));
	}

	private boolean tieneRestriccionAcademica(List<CodigoMotivoCurricularV2> motivos) {
		if (motivos.isEmpty()) return true;
		for (CodigoMotivoCurricularV2 motivo : motivos) {
			if (motivo != CodigoMotivoCurricularV2.SIN_OFERTA && motivo != CodigoMotivoCurricularV2.SIN_CUPO) return true;
		}
		return false;
	}

	private boolean esRestriccionRn64(List<CodigoMotivoCurricularV2> motivos) {
		return motivos.contains(CodigoMotivoCurricularV2.REZAGO_SEVERO)
				|| motivos.contains(CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION);
	}

	private boolean tieneSeriacion(List<CodigoMotivoCurricularV2> motivos) {
		return motivos.contains(CodigoMotivoCurricularV2.SERIACION_DIRECTA)
				|| motivos.contains(CodigoMotivoCurricularV2.SERIACION_INDIRECTA);
	}

	private String describirMotivos(List<CodigoMotivoCurricularV2> motivos) {
		if (esRestriccionRn64(motivos)) return MENSAJE_RN_6_4;
		if (motivos.contains(CodigoMotivoCurricularV2.SERIACION_DIRECTA) || motivos.contains(CodigoMotivoCurricularV2.SERIACION_INDIRECTA)) return "No se recomienda porque requiere acreditar previamente sus prerrequisitos.";
		if (motivos.contains(CodigoMotivoCurricularV2.SIN_OFERTA)) return "La unidad didáctica puede cursarse académicamente, pero no tiene oferta disponible.";
		if (motivos.contains(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA)) return "La prioridad actual es regularizar las unidades didácticas no acreditadas.";
		if (motivos.contains(CodigoMotivoCurricularV2.RUTA_REGULARIZACION_NUNCA_INSCRITA)) return "Obligatoria pendiente de un semestre anterior: se integra a tu regularización.";
		if (motivos.contains(CodigoMotivoCurricularV2.BAJA_PARCIAL)) return "Pendiente por baja autorizada: se integra a tu regularización.";
		if (motivos.contains(CodigoMotivoCurricularV2.DATOS_INSUFICIENTES)) return "La información curricular disponible requiere revisión antes de recomendar esta unidad didáctica.";
		return "Esta unidad didáctica tiene condiciones curriculares que deben revisarse antes de recomendarla.";
	}
}
