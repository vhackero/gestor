package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;

import org.mockito.Mockito;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.admin.PersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.HistorialAcademicoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.AsistenteInscripcionService;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview.ConstanciasBean;

/**
 * Hub «Situación del estudiante» e Historial en un ambiente sin los objetos de
 * la trazabilidad V2: la consulta V2 entrega el resultado (con o sin aviso de
 * traza) y la pantalla muestra historial y orientación aunque se llegue por GET
 * desde el Mapa o el Asistente.
 */
public class HubSituacionSinEsquemaV2Test {

    private abstract static class ContextoFaces extends FacesContext {
        static void activar(FacesContext contexto) { setCurrentInstance(contexto); }
    }

    private FacesContext faces;
    private ConstanciasBean constancias;
    private AsistenteInscripcionService asistente;
    private ExpedienteAlumnoBean bean;

    @BeforeMethod
    public void preparar() throws Exception {
        faces = Mockito.mock(FacesContext.class);
        ExternalContext external = Mockito.mock(ExternalContext.class);
        Mockito.when(faces.getExternalContext()).thenReturn(external);
        Mockito.when(faces.getAttributes()).thenReturn(new HashMap<Object, Object>());
        Mockito.when(faces.isPostback()).thenReturn(Boolean.FALSE);
        ContextoFaces.activar(faces);

        constancias = Mockito.mock(ConstanciasBean.class);
        asistente = Mockito.mock(AsistenteInscripcionService.class);
        Mockito.when(constancias.getEventosAdmin(Mockito.anyLong())).thenReturn(Collections.emptyList());
        Mockito.when(constancias.getHistorialAdmin(Mockito.anyLong())).thenReturn(historial());
        // Tal como la entrega el servicio cuando la tabla de traza no existe o su escritura falla.
        Mockito.when(asistente.obtenerEvaluacionCurricularSombra(Mockito.anyLong())).thenReturn(resultadoConAvisoDeTraza());

        bean = new ExpedienteAlumnoBean();
        bean.setConstanciasBean(constancias);
        bean.setTrayectoriaAcademicaContextoBean(Mockito.mock(TrayectoriaAcademicaContextoBean.class));
        bean.setAsistenteInscripcionService(asistente);
    }

    @AfterMethod(alwaysRun = true)
    public void limpiar() {
        ContextoFaces.activar(null);
    }

    @Test
    public void hubAlcanzadoPorGetDesdeMapaOAsistenteCargaLaSituacionCompleta() throws Exception {
        // abrirMallaEstudiante / abrirAsistenteEstudiante sólo fijan la persona.
        bean.setPersonaDTO(persona(Long.valueOf(51L)));

        bean.asegurarSituacionEstudianteCargada();

        assertEquals(bean.getHistorial().getProgramaEducativo(), "Programa de prueba");
        assertTrue(bean.isResumenOrientacionCurricularV2Disponible());
        assertEquals(bean.getUnidadesResumenHub(), "16 de 49");
        assertEquals(bean.getReprobadasResumenHistorialV2(), Integer.valueOf(4));
    }

    @Test
    public void hubYaCargadoParaLaMismaPersonaNoRepiteLaConsulta() throws Exception {
        bean.prepararHubEstudianteGestor(persona(Long.valueOf(52L)));

        bean.asegurarSituacionEstudianteCargada();

        Mockito.verify(constancias, Mockito.times(1)).getHistorialAdmin(Long.valueOf(52L));
        Mockito.verify(asistente, Mockito.times(1)).obtenerEvaluacionCurricularSombra(Long.valueOf(52L));
    }

    @Test
    public void hubRecargaCuandoLaPersonaVigenteCambio() throws Exception {
        bean.prepararHubEstudianteGestor(persona(Long.valueOf(53L)));
        bean.setPersonaDTO(persona(Long.valueOf(54L)));

        bean.asegurarSituacionEstudianteCargada();

        Mockito.verify(constancias).getHistorialAdmin(Long.valueOf(54L));
        Mockito.verify(asistente).obtenerEvaluacionCurricularSombra(Long.valueOf(54L));
    }

    @Test
    public void postbackDelHubNoRecargaLaSituacion() throws Exception {
        Mockito.when(faces.isPostback()).thenReturn(Boolean.TRUE);
        bean.setPersonaDTO(persona(Long.valueOf(55L)));

        bean.asegurarSituacionEstudianteCargada();

        Mockito.verifyZeroInteractions(asistente);
    }

    @Test
    public void historialConservaDatosCompletosSinTrazabilidad() throws Exception {
        bean.setPersonaDTO(persona(Long.valueOf(56L)));

        bean.navegaExpedienteAlumno();

        assertEquals(bean.getHistorial().getProgramaEducativo(), "Programa de prueba");
        assertEquals(bean.getAprobadasResumenHistorialV2(), Integer.valueOf(16));
        assertEquals(bean.getTotalUnidadesResumenHistorialV2(), Integer.valueOf(49));
        assertEquals(bean.getErrorResumenOrientacionCurricularV2(), null);
    }

    @Test
    public void vistaDelHubAseguraLaCargaAlRenderizar() throws Exception {
        String vista = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml")), StandardCharsets.UTF_8);

        assertTrue(vista.contains(
                "<f:event type=\"preRenderView\" listener=\"#{expedienteAlumnoBean.asegurarSituacionEstudianteCargada}\" />"));
    }

    private static PersonaDTO persona(Long id) {
        PersonaDTO persona = new PersonaDTO();
        persona.setIdPersona(id);
        return persona;
    }

    private static HistorialAcademicoDTO historial() {
        HistorialAcademicoDTO historial = new HistorialAcademicoDTO();
        historial.setProgramaEducativo("Programa de prueba");
        historial.setEstatus("Activo");
        return historial;
    }

    private static ResultadoEvaluacionCurricularV2DTO resultadoConAvisoDeTraza() {
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setUnidadesAcreditadas(Integer.valueOf(16));
        resultado.setTotalUnidadesPlan(Integer.valueOf(49));
        resultado.setAdeudosVigentes(Integer.valueOf(4));
        resultado.getMensajes().add("No fue posible registrar la trazabilidad de la evaluación; la información vigente permanece sin cambios.");
        return resultado;
    }
}
