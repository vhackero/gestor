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
            assertEquals(bean.getUnidadesBloqueadasOrientacionCurricularV2(), 1);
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
        assertTrue(vista.contains("desgloseUnidadesNoDisponiblesOrientacionCurricularV2"));
        assertFalse(vista.contains(">UD con restricción<"));
    }

    @Test
    public void tableroDesglosaElUniversoCompletoYSoloExponeSeriacionRevisionOfertadas() throws Exception {
        FacesContext faces = Mockito.mock(FacesContext.class);
        ExternalContext external = Mockito.mock(ExternalContext.class);
        Mockito.when(faces.getExternalContext()).thenReturn(external);
        Mockito.when(faces.getAttributes()).thenReturn(new HashMap<Object, Object>());
        ContextoFaces.activar(faces);
        try {
            AsistenteInscripcionService servicio = Mockito.mock(AsistenteInscripcionService.class);
            ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
            resultado.setSemestreReferencia(Integer.valueOf(5));
            AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
            contexto.setPeriodoActivo("2027-1");

            agregarNoDisponible(resultado, contexto, 1L, "SINOF", 3, false, EstadoSeriacionUnidadDTO.SIN_SERIACION, null);
            agregarNoDisponible(resultado, contexto, 2L, "POST", 7, true, EstadoSeriacionUnidadDTO.SIN_SERIACION, null);
            agregarNoDisponible(resultado, contexto, 3L, "ENEMS", 5, true, EstadoSeriacionUnidadDTO.CONDICIONADA,
                    CodigoMotivoCurricularV2.SERIACION_DIRECTA);
            agregarNoDisponible(resultado, contexto, 4L, "REV", 5, true, EstadoSeriacionUnidadDTO.EN_REVISION,
                    CodigoMotivoCurricularV2.DATOS_INSUFICIENTES);
            agregarNoDisponible(resultado, contexto, 5L, "OTRA", 5, true, EstadoSeriacionUnidadDTO.SIN_SERIACION,
                    CodigoMotivoCurricularV2.LIMITE_INTENTOS);

            Mockito.when(servicio.obtenerEvaluacionCurricularSombra(Long.valueOf(43L))).thenReturn(resultado);
            Mockito.when(servicio.obtenerContextoAsistido(Long.valueOf(43L))).thenReturn(contexto);
            PersonaDTO persona = new PersonaDTO();
            persona.setIdPersona(Long.valueOf(43L));
            ExpedienteAlumnoBean bean = new ExpedienteAlumnoBean();
            bean.setPersonaDTO(persona);
            bean.setAsistenteInscripcionService(servicio);
            bean.cargarResumenOrientacionCurricularV2();

            assertEquals(bean.getUnidadesBloqueadasOrientacionCurricularV2(), 5);
            assertEquals(bean.getDesgloseUnidadesNoDisponiblesOrientacionCurricularV2(),
                    "Sin oferta en 2027-1: 1 · Semestres posteriores: 1 · Seriación: 1 (ENEMS) · En revisión: 1 · Otras condiciones: 1");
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
