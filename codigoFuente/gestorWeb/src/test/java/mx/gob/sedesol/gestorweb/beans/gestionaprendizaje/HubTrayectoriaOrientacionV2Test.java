package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.admin.PersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoSeriacionUnidadDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.AsistenteInscripcionService;

/** Verifica que el Hub orienta con el resultado V2 sin utilizar el flujo de casos histórico. */
public class HubTrayectoriaOrientacionV2Test {

    private abstract static class ContextoFaces extends FacesContext {
        static void activar(FacesContext contexto) { setCurrentInstance(contexto); }
    }

    @Test
    public void hubConstruyeResumenDeOrientacionDesdeEvaluacionCurricularV2() throws Exception {
        FacesContext faces = Mockito.mock(FacesContext.class);
        ExternalContext external = Mockito.mock(ExternalContext.class);
        Mockito.when(faces.getExternalContext()).thenReturn(external);
        Mockito.when(faces.getAttributes()).thenReturn(new HashMap<Object, Object>());
        ContextoFaces.activar(faces);
        try {
            AsistenteInscripcionService servicio = Mockito.mock(AsistenteInscripcionService.class);
            ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
            resultado.setSituacionAcademicaCalculada("IRREGULAR");
            resultado.setAdeudosVigentes(Integer.valueOf(2));
            resultado.setAdeudosEnRevision(Integer.valueOf(1));
            resultado.setResultadosReprobatoriosInformativos(Integer.valueOf(3));
            resultado.setSemestreReferencia(Integer.valueOf(5));
            resultado.setCargaMaximaFuturaSombra(Integer.valueOf(6));
            resultado.getRestricciones().add(CodigoMotivoCurricularV2.SERIACION_DIRECTA);
            DecisionUnidadCurricularV2DTO prioritaria = new DecisionUnidadCurricularV2DTO();
            prioritaria.setPrioritaria(Boolean.TRUE);
            prioritaria.setHabilitada(Boolean.TRUE);
            resultado.getDecisiones().add(prioritaria);
            DecisionUnidadCurricularV2DTO bloqueada = new DecisionUnidadCurricularV2DTO();
			bloqueada.setIdPrograma(Long.valueOf(101L));
            bloqueada.setHabilitada(Boolean.FALSE);
			bloqueada.getMotivos().add(CodigoMotivoCurricularV2.SERIACION_DIRECTA);
            resultado.getDecisiones().add(bloqueada);
			AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
			contexto.setPeriodoActivo("2027-1");
			UnidadDecisionInscripcionDTO enems = new UnidadDecisionInscripcionDTO();
			enems.setUdId(Long.valueOf(101L));
			enems.setClave("ENEMS");
			enems.setSemestre(Integer.valueOf(5));
			enems.setOfertada(Boolean.TRUE);
			enems.setEstadoSeriacion(EstadoSeriacionUnidadDTO.CONDICIONADA);
			contexto.getUnidadesMapaPlan().add(enems);
            Mockito.when(servicio.obtenerEvaluacionCurricularSombra(Long.valueOf(42L))).thenReturn(resultado);
			Mockito.when(servicio.obtenerContextoAsistido(Long.valueOf(42L))).thenReturn(contexto);

            PersonaDTO persona = new PersonaDTO();
            persona.setIdPersona(Long.valueOf(42L));
            ExpedienteAlumnoBean bean = new ExpedienteAlumnoBean();
            bean.setPersonaDTO(persona);
            bean.setAsistenteInscripcionService(servicio);

            bean.cargarResumenOrientacionCurricularV2();

            assertTrue(bean.isResumenOrientacionCurricularV2Disponible());
            assertEquals(bean.getSituacionOrientacionCurricularV2(), "Irregular");
            assertEquals(bean.getCargaMaximaOrientacionCurricularV2(), "6 UD");
            assertEquals(bean.getUnidadesPrioritariasOrientacionCurricularV2(), 1);
			assertEquals(bean.getUnidadesBloqueadasOrientacionCurricularV2(), 0);
			assertEquals(bean.getResumenDisponibilidadPlanOrientacionCurricularV2(),
					"Acreditadas: 0 · Ofertadas en 2027-1: 1 · Pendientes de ofertar: 0");
			assertEquals(bean.getDesgloseUnidadesNoDisponiblesOrientacionCurricularV2(), "Seriación: 1 (ENEMS)");
            assertTrue(bean.getTemasOrientacionCurricularV2().contains(
                    "Verifica la UD antecedente: las unidades subsecuentes podrán cursarse cuando se cubra el requisito de seriación aplicable."));
            Mockito.verify(servicio).obtenerEvaluacionCurricularSombra(Long.valueOf(42L));
        } finally {
            ContextoFaces.activar(null);
        }
    }

    @Test
    public void tableroUsaNombreYDesgloseDeNoDisponiblesSobreTodaLaMalla() throws Exception {
        String vista = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml")), StandardCharsets.UTF_8);

        assertTrue(vista.contains("UD del plan aún no disponibles"));
		assertTrue(vista.contains("resumenDisponibilidadPlanOrientacionCurricularV2"));
        assertTrue(vista.contains("desgloseUnidadesNoDisponiblesOrientacionCurricularV2"));
        assertFalse(vista.contains(">UD con restricción<"));
    }

    @Test
    public void tableroCuentaDisponibilidadPorClaveSinIncluirAcreditadasNiDuplicarBloques() throws Exception {
        FacesContext faces = Mockito.mock(FacesContext.class);
        ExternalContext external = Mockito.mock(ExternalContext.class);
        Mockito.when(faces.getExternalContext()).thenReturn(external);
        Mockito.when(faces.getAttributes()).thenReturn(new HashMap<Object, Object>());
        ContextoFaces.activar(faces);
        try {
            AsistenteInscripcionService servicio = Mockito.mock(AsistenteInscripcionService.class);
            ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
            AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
            contexto.setPeriodoActivo("2027-1");

			for (int i = 1; i <= 40; i++) {
				agregarUnidad(contexto, Long.valueOf(i), "AC" + i, "ACREDITADA", false, 1,
						EstadoSeriacionUnidadDTO.SIN_SERIACION);
			}
			for (int i = 1; i <= 6; i++) {
				agregarUnidad(contexto, Long.valueOf(100 + i), i == 6 ? "ENEMS" : "OF" + i, "NO_INSCRITA", true, 7,
						EstadoSeriacionUnidadDTO.SIN_SERIACION);
			}
			// La misma optativa aparece en B1 y B2, pero es una sola UD del plan.
			agregarUnidad(contexto, Long.valueOf(201), "OF1", "NO_INSCRITA", true, 7,
					EstadoSeriacionUnidadDTO.SIN_SERIACION);
			for (int i = 1; i <= 4; i++) {
				agregarUnidad(contexto, Long.valueOf(200 + i), "PE" + i, "NO_INSCRITA", false, 8,
						EstadoSeriacionUnidadDTO.SIN_SERIACION);
			}
			agregarNoDisponible(resultado, contexto, 106L, "ENEMS", 7, true,
					EstadoSeriacionUnidadDTO.CONDICIONADA, CodigoMotivoCurricularV2.SERIACION_DIRECTA);

            Mockito.when(servicio.obtenerEvaluacionCurricularSombra(Long.valueOf(43L))).thenReturn(resultado);
            Mockito.when(servicio.obtenerContextoAsistido(Long.valueOf(43L))).thenReturn(contexto);
            PersonaDTO persona = new PersonaDTO();
            persona.setIdPersona(Long.valueOf(43L));
            ExpedienteAlumnoBean bean = new ExpedienteAlumnoBean();
            bean.setPersonaDTO(persona);
            bean.setAsistenteInscripcionService(servicio);
            bean.cargarResumenOrientacionCurricularV2();

			assertEquals(bean.getUnidadesBloqueadasOrientacionCurricularV2(), 4);
			assertEquals(bean.getUnidadesAcreditadasPlanOrientacionCurricularV2(), 40);
			assertEquals(bean.getUnidadesOfertadasPlanOrientacionCurricularV2(), 6);
			assertEquals(bean.getUnidadesEnCursoPlanOrientacionCurricularV2(), 0);
			assertEquals(bean.getTotalUnidadesPlanOrientacionCurricularV2(), 50);
			assertEquals(bean.getUnidadesAcreditadasPlanOrientacionCurricularV2()
					+ bean.getUnidadesEnCursoPlanOrientacionCurricularV2()
					+ bean.getUnidadesOfertadasPlanOrientacionCurricularV2()
					+ bean.getUnidadesBloqueadasOrientacionCurricularV2(), 50);
			assertEquals(bean.getResumenDisponibilidadPlanOrientacionCurricularV2(),
					"Acreditadas: 40 · Ofertadas en 2027-1: 6 · Pendientes de ofertar: 4");
            assertEquals(bean.getDesgloseUnidadesNoDisponiblesOrientacionCurricularV2(),
					"Seriación: 1 (ENEMS)");
        } finally {
            ContextoFaces.activar(null);
        }
    }

	@Test
	public void tableroCuentaPendienteAnteriorOfertadaDentroDeLaOfertaDelPeriodo() throws Exception {
		FacesContext faces = Mockito.mock(FacesContext.class);
		ExternalContext external = Mockito.mock(ExternalContext.class);
		Mockito.when(faces.getExternalContext()).thenReturn(external);
		Mockito.when(faces.getAttributes()).thenReturn(new HashMap<Object, Object>());
		ContextoFaces.activar(faces);
		try {
			AsistenteInscripcionService servicio = Mockito.mock(AsistenteInscripcionService.class);
			ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
			AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
			contexto.setPeriodoActivo("2027-1");
			for (int i = 1; i <= 40; i++) agregarUnidad(contexto, Long.valueOf(i), "AC" + i, "ACREDITADA", false, 1, EstadoSeriacionUnidadDTO.SIN_SERIACION);
			for (int i = 1; i <= 7; i++) agregarUnidad(contexto, Long.valueOf(100 + i), "OF" + i, "NO_INSCRITA", true, i == 7 ? 3 : 7, EstadoSeriacionUnidadDTO.SIN_SERIACION);
			for (int i = 1; i <= 3; i++) agregarUnidad(contexto, Long.valueOf(200 + i), "PE" + i, "NO_INSCRITA", false, 8, EstadoSeriacionUnidadDTO.SIN_SERIACION);
			Mockito.when(servicio.obtenerEvaluacionCurricularSombra(Long.valueOf(44L))).thenReturn(resultado);
			Mockito.when(servicio.obtenerContextoAsistido(Long.valueOf(44L))).thenReturn(contexto);
			PersonaDTO persona = new PersonaDTO();
			persona.setIdPersona(Long.valueOf(44L));
			ExpedienteAlumnoBean bean = new ExpedienteAlumnoBean();
			bean.setPersonaDTO(persona);
			bean.setAsistenteInscripcionService(servicio);
			bean.cargarResumenOrientacionCurricularV2();

			assertEquals(bean.getUnidadesOfertadasPlanOrientacionCurricularV2(), 7);
			assertEquals(bean.getUnidadesBloqueadasOrientacionCurricularV2(), 3);
			assertEquals(bean.getResumenDisponibilidadPlanOrientacionCurricularV2(),
					"Acreditadas: 40 · Ofertadas en 2027-1: 7 · Pendientes de ofertar: 3");
		} finally {
			ContextoFaces.activar(null);
		}
	}

    private void agregarNoDisponible(ResultadoEvaluacionCurricularV2DTO resultado,
            AsistenteInscripcionContextoDTO contexto, Long id, String clave, int semestre, boolean ofertada,
            EstadoSeriacionUnidadDTO estadoSeriacion, CodigoMotivoCurricularV2 motivo) {
        DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
        decision.setIdPrograma(id);
        decision.setHabilitada(Boolean.FALSE);
        decision.setOfertaEvaluadaV2(Boolean.valueOf(ofertada));
        if (motivo != null) decision.getMotivos().add(motivo);
        resultado.getDecisiones().add(decision);
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(id);
        unidad.setClave(clave);
        unidad.setSemestre(Integer.valueOf(semestre));
        unidad.setOfertada(Boolean.valueOf(ofertada));
        unidad.setEstadoSeriacion(estadoSeriacion);
        contexto.getUnidadesMapaPlan().add(unidad);
    }

	private void agregarUnidad(AsistenteInscripcionContextoDTO contexto, Long id, String clave,
			String estatusHistorico, boolean ofertada, int semestre, EstadoSeriacionUnidadDTO estadoSeriacion) {
		UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
		unidad.setUdId(id);
		unidad.setClave(clave);
		unidad.setEstatusHistorico(estatusHistorico);
		unidad.setOfertada(Boolean.valueOf(ofertada));
		unidad.setSemestre(Integer.valueOf(semestre));
		unidad.setEstadoSeriacion(estadoSeriacion);
		contexto.getUnidadesMapaPlan().add(unidad);
	}

    @Test
    public void hubDesconectaLaBandejaHistoricaDeTicketsYEvidencias() throws Exception {
        String vista = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml")), StandardCharsets.UTF_8);
        String bean = new String(Files.readAllBytes(Paths.get(
                "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/ExpedienteAlumnoBean.java")),
                StandardCharsets.UTF_8);

        assertTrue(vista.contains("Orientación curricular rápida"));
		assertTrue(vista.contains("Consulta rápida de los puntos que conviene revisar con el estudiante"));
		assertTrue(vista.contains("min-width: 230px"));
		assertFalse(vista.contains("Se construye con la evaluación curricular vigente en modo sombra"));
        assertTrue(vista.contains("resumenOrientacionCurricularV2"));
        assertTrue(vista.contains("<ui:fragment rendered=\"false\">"));
        assertFalse(bean.substring(bean.indexOf("public void prepararHubEstudianteGestor"),
                bean.indexOf("private void asegurarCasoV2ConsultaGestor")).contains("cargarBandejaCasosV2"));
        assertTrue(bean.contains("cargarResumenOrientacionCurricularV2"));
    }
}
