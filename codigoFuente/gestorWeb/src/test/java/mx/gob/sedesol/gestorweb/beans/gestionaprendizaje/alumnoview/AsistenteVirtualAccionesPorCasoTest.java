package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * Ajuste previo al tag (1). El Asistente virtual del estudiante respondía "Simular carga"
 * con un texto fijo («…si no se ofertan, puedes registrar optativas…») que es falso con
 * RN 6.4. Las respuestas se construyen por caso con los adeudos V2. (2) El detalle de la
 * UD repetía el motivo cuando título y descripción son iguales.
 */
public class AsistenteVirtualAccionesPorCasoTest {

    @Test
    public void simularCargaPorCaso() throws Exception {
        assertEquals(respuesta(4, false, "Simular carga"),
                "Integra primero tus UD reprobadas con oferta y tus obligatorias de semestres anteriores; no puedes inscribir UD nuevas mientras tengas 4 o más reprobadas.");
        assertEquals(respuesta(4, true, "Simular carga"),
                "El estudiante debe integrar primero sus UD reprobadas con oferta y sus obligatorias de semestres anteriores; no puede inscribir UD nuevas mientras tenga 4 o más reprobadas.");
        assertEquals(respuesta(2, false, "Simular carga"),
                "Integra primero tus UD reprobadas con oferta; si no se ofertan, puedes completar tu carga con obligatorias no seriadas u optativas elegibles.");
        assertEquals(respuesta(2, true, "Simular carga"),
                "El estudiante debe integrar primero sus UD reprobadas con oferta; si no se ofertan, puede completar su carga con obligatorias no seriadas u optativas elegibles.");
        assertEquals(respuesta(0, false, "Simular carga"),
                "Tu trayectoria se mantiene regular. Utiliza el simulador para proyectar tus UD del próximo periodo 2027-1 con una carga equilibrada, sin exceder 8 UD.");
    }

    @Test
    public void confirmarSeleccionPorCaso() throws Exception {
        assertEquals(respuesta(4, false, "Confirmar selección"),
                "Confirma que tu selección incluya solo UD de regularización: tus reprobadas con oferta y tus obligatorias de semestres anteriores.");
        assertEquals(respuesta(2, true, "Confirmar selección"),
                "Se confirma que la selección del estudiante incluya primero sus UD reprobadas con oferta, sin exceder 8 UD.");
        assertEquals(respuesta(0, false, "Confirmar selección"),
                "Verifica que tu carga proyectada cumpla con los créditos del periodo, sin exceder 8 UD.");
    }

    @Test
    public void detalleNoRepiteMotivoConTituloIgualALaDescripcion() throws Exception {
        String vista = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")), StandardCharsets.UTF_8);
        assertTrue(vista.contains("motivo.mensajeCorto ne motivo.mensajeDetallado"));
    }

    private String respuesta(int adeudos, boolean gestor, String accion) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setPeriodoActivo("2027-1");
        contexto.setCargaMaxima(Integer.valueOf(8));
        ResultadoEvaluacionCurricularV2DTO v2 = new ResultadoEvaluacionCurricularV2DTO();
        v2.setAdeudosVigentes(Integer.valueOf(adeudos));
        v2.setEvaluacionCargaAcademica(new EvaluacionCargaAcademicaV2DTO());
        asignar(bean, "contexto", contexto);
        asignar(bean, "resultadoEvaluacionV2", v2);
        asignar(bean, "decisionesV2PorPrograma", new HashMap<Long, Object>());
        asignar(bean, "vistaGestor", Boolean.valueOf(gestor));
        asignar(bean, "semestres", new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>(Arrays.asList()));
        bean.seleccionarAccionPanel(accion);
        return bean.getRespuestaAccionPanel();
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
