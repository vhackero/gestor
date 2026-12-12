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
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.AsistenteInscripcionService;
import mx.gob.sedesol.gestorweb.beans.administracion.BitacoraBean;

/** Verifica que el Hub orienta con el resultado V2 sin utilizar el flujo de casos histórico. */
public class HubTrayectoriaOrientacionV2Test {

    private abstract static class ContextoFaces extends FacesContext {
        static void activar(FacesContext contexto) { setCurrentInstance(contexto); }
    }

    @Test
    public void expedienteAlumnoConservaSetterParaLaBitacoraAdministrativaDeJsf() throws Exception {
        assertEquals(ExpedienteAlumnoBean.class
                .getMethod("setBitacoraBean", BitacoraBean.class)
                .getReturnType(), Void.TYPE);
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
            // La viñeta de seriación sólo aplica si hay una UD bloqueada por su antecedente.
            DecisionUnidadCurricularV2DTO bloqueada = new DecisionUnidadCurricularV2DTO();
            bloqueada.setHabilitada(Boolean.FALSE);
            bloqueada.setOfertaOrigen(Boolean.TRUE);
            bloqueada.getMotivos().add(CodigoMotivoCurricularV2.SERIACION_DIRECTA);
            resultado.getDecisiones().add(bloqueada);
            Mockito.when(servicio.obtenerEvaluacionCurricularSombra(Long.valueOf(42L))).thenReturn(resultado);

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
            assertTrue(bean.getTemasOrientacionCurricularV2().contains(
                    "Verifica la UD antecedente: las unidades subsecuentes podrán cursarse cuando se cubra el requisito de seriación aplicable."));
            Mockito.verify(servicio).obtenerEvaluacionCurricularSombra(Long.valueOf(42L));
        } finally {
            ContextoFaces.activar(null);
        }
    }

    @Test
    public void tableroNoIncluyeElRecuadroDeUnidadesNoDisponibles() throws Exception {
        String vista = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml")), StandardCharsets.UTF_8);

        assertFalse(vista.contains("UD del plan aún no disponibles"));
        assertFalse(vista.contains("unidadesBloqueadasOrientacionCurricularV2"));
		assertFalse(vista.contains("resumenDisponibilidadPlanOrientacionCurricularV2"));
        assertFalse(vista.contains("desgloseUnidadesNoDisponiblesOrientacionCurricularV2"));
		assertTrue(vista.contains("grid-template-columns: repeat(3, minmax(150px, 1fr))"));
    }

	@Test
	public void busquedaConservaIconoDeSituacionYRetiraBotonGlobal() throws Exception {
		String vista = new String(Files.readAllBytes(Paths.get(
				"WebContent/views/private/gestionAprendizaje/ExpedienteAlumnoBuscar.xhtml")), StandardCharsets.UTF_8);
		String bean = new String(Files.readAllBytes(Paths.get(
				"src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/ExpedienteAcademicoBean.java")),
				StandardCharsets.UTF_8);

		assertFalse(vista.contains("buscarMatriculaYAbrirHub"));
		assertTrue(vista.contains("id=\"btnAbrirHub\""));
		assertTrue(vista.contains("action=\"#{expedienteAcademicoBean.abrirHubEstudiante(persona)}\""));
		assertTrue(vista.contains("id=\"btnAbrirHub\" ajax=\"false\""));
		assertTrue(bean.contains("expedienteAlumnoBean.prepararHubEstudianteGestor(persona);"));
		assertTrue(bean.contains("NavegacionCurricularUtil.redirigirRelativo("));
		assertTrue(vista.contains("Ver situación del estudiante"));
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
        assertFalse(vista.contains("<ui:fragment rendered=\"false\">"));
        assertFalse(vista.toLowerCase().contains("bandeja de orientación"));
        assertFalse(bean.contains("cargarBandejaCasosV2"));
        assertTrue(bean.contains("cargarResumenOrientacionCurricularV2"));
    }
}
