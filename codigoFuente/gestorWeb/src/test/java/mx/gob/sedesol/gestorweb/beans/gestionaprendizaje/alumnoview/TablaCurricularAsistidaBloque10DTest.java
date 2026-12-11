package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;

/** Pruebas de texto renderizable para Expectativa y Proyeccion del Bloque 10-D. */
public class TablaCurricularAsistidaBloque10DTest {

    @Test
    public void expectativaUsaConcordanciaYSituacionHipoteticaSinCodigos() {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        EscenarioProyeccionDTO uno = escenario("IRREGULAR", 1,
                CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
        EscenarioProyeccionDTO dos = escenario("IRREGULAR", 2,
                CodigoMotivoCurricularV2.SERIACION_DIRECTA, CodigoMotivoCurricularV2.SIN_OFERTA);
        EscenarioProyeccionDTO regular = escenario("REGULAR", 0);

        assertEquals(bean.getEtiquetaReprobadasExpectativa(uno), "UD reprobada pendiente");
        assertEquals(bean.getEtiquetaReprobadasExpectativa(dos), "UD reprobadas pendientes");
        assertEquals(bean.getSituacionHipoteticaExpectativa(uno), "situación académica irregular");
        assertEquals(bean.getDetalleSituacionHipoteticaExpectativa(uno), "(1 UD reprobada vigente).");
        assertEquals(bean.getSituacionHipoteticaExpectativa(regular), "situación académica regular");
        assertEquals(bean.getDetalleSituacionHipoteticaExpectativa(regular), "(sin UD reprobadas vigentes).");
        assertEquals(bean.getResumenRestriccionesExpectativa(dos),
                "Se identifican restricciones asociadas a seriación directa y UD sin oferta, las cuales debes considerar al revisar tus opciones de carga.");
        assertFalse(bean.getResumenRestriccionesExpectativa(dos).contains("SERIACION_DIRECTA"));
        assertTrue(bean.tieneRestriccionesExpectativa(dos),
                "La firma invocada por la expresión EL debe aceptar el escenario.");
        assertFalse(bean.tieneRestriccionesExpectativa(regular));
        assertEquals(bean.getResumenRestriccionesExpectativa(regular),
                "No se identifican restricciones curriculares en este escenario.");
    }

    @Test
    public void proyeccionConservaTextosLiteralesAprobados() {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        EscenarioCargaDTO intensiva = new EscenarioCargaDTO();
        intensiva.setTipoEscenario("MAXIMO");
        intensiva.setRiesgoGeneral("Texto anterior");

        assertEquals(bean.getConsideracionProyeccion(intensiva),
                "Más UD al mismo tiempo: mayor carga de trabajo; considera tu disponibilidad.");
    }

    @Test
    public void vistaConservaTextosYTablaSinPuntosFinales() throws Exception {
        String vista = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")),
                StandardCharsets.UTF_8);
        String bean = new String(Files.readAllBytes(Paths.get(
                "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/TablaCurricularAsistidaBean.java")),
                StandardCharsets.UTF_8);

        assertTrue(vista.contains("Cumplir con los requisitos evaluados no garantiza la oferta de la UD ni define la carga académica autorizada."));
		assertTrue(vista.contains("notaComunProyeccion"));
		// Barrido 11-12-2026 (e): la nota común hipotética de RN 6.4 se retiró; con RN 6.4 la
		// restricción ya aparece en cada alternativa.
		assertFalse(bean.contains("si tienes 4 o más UD reprobadas vigentes"));
        assertTrue(vista.contains("getResumenRestriccionesExpectativa"));
        assertFalse(vista.contains("materiasEvaluadas"));
        assertFalse(vista.contains("cargaMaximaNormativa"));
        assertFalse(vista.contains(".supuestos"));
        assertTrue(bean.contains("Si la unidad didáctica antecedente no tiene oferta en el periodo, podrás inscribir otras unidades didácticas que no dependan de ella para mantener la continuidad de tu trayectoria."));
        assertTrue(bean.contains("Sin efecto en seriación\""));
        assertFalse(bean.contains("Sin efecto en seriación.\""));
        String servicio = new String(Files.readAllBytes(Paths.get(
                "../basegestor/src/main/java/mx/gob/sedesol/basegestor/service/impl/gestionescolar/AsistenteInscripcionServiceImpl.java")),
                StandardCharsets.UTF_8);
        assertTrue(servicio.contains("En este supuesto se consideran acreditadas las UD en curso indicadas; el resto conserva su estado registrado."));
    }

    private EscenarioProyeccionDTO escenario(String situacion, int reprobadas,
            CodigoMotivoCurricularV2... restricciones) {
        EscenarioProyeccionDTO escenario = new EscenarioProyeccionDTO();
        escenario.setResultadoHipotetico(situacion);
        escenario.setReprobadasVigentes(Integer.valueOf(reprobadas));
        escenario.setRestricciones(Arrays.asList(restricciones));
        return escenario;
    }
}
