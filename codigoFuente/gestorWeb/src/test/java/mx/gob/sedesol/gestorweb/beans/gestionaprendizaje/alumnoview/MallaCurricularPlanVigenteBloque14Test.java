package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;

/** Ruta de la Malla: el plan procede exclusivamente del contexto curricular compartido. */
public class MallaCurricularPlanVigenteBloque14Test {

    @Test
    public void mallaUsaElPlanDelContextoQueCompartenAsistenteEHistorial() {
        InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
        persona.setIdPlan(Long.valueOf(7001L));
        persona.setPlan("Plan vigente de prueba");
        InscripcionContextoDTO base = new InscripcionContextoDTO();
        base.setInscripcionPersona(persona);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setContextoBase(base);

        InscripcionPersonaDTO resuelto = MallaCurricularAlumnoBean.resolverPlanDesdeContextoCurricular(contexto);

        assertEquals(Long.valueOf(7001L), resuelto.getIdPlan());
        assertEquals("Plan vigente de prueba", resuelto.getPlan());
    }

    @Test
    public void mallaNoEligeUnPlanAlternoCuandoElContextoNoPuedeResolverlo() {
        assertNull(MallaCurricularAlumnoBean.resolverPlanDesdeContextoCurricular(null));
        assertNull(MallaCurricularAlumnoBean.resolverPlanDesdeContextoCurricular(
                new AsistenteInscripcionContextoDTO()));
    }

    @Test
    public void rutaRealDeInicializacionNoHaceUnaSegundaConsultaDePlan() throws Exception {
        String ruta = "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/"
                + "alumnoview/MallaCurricularAlumnoBean.java";
        String fuente = new String(Files.readAllBytes(Paths.get(ruta)), StandardCharsets.UTF_8);

        assertTrue(fuente.contains("resolverPlanDesdeContextoCurricular(contextoAsistente)"));
        assertFalse(fuente.contains("inscripcionService.obtenerInscripcionPorPersona(String.valueOf(idPersona))"));
        assertTrue(fuente.contains("planNombre = \"Plan en revisión\""));
    }
}
