package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;

/** Cobertura de los textos y agrupaciones visibles del Simulador del Bloque 10-E. */
public class TablaCurricularAsistidaBloque10ETest {

    @Test
    public void catalogoDistingueSeriacionInterbloqueYBajaParcial() {
        assertEquals(etiqueta(CodigoMotivoCurricularV2.SERIACION_INDIRECTA), "seriación indirecta");
        assertEquals(etiqueta(CodigoMotivoCurricularV2.PRESELECCION_CONDICIONADA_INTERBLOQUE),
                "UD condicionada a la antecedente del bloque 1");
        assertEquals(etiqueta(CodigoMotivoCurricularV2.BAJA_PARCIAL), "UD pendiente por baja autorizada");
    }

    @Test
    public void simuladorMuestraPeriodoProyectadoYUnSoloAvisoFueraDeVentana() throws Exception {
        TablaCurricularAsistidaBean bean = beanConPeriodo("2026-2");

        assertEquals(bean.getEtiquetaPeriodoInscripcion(), "Proyección del siguiente periodo");
        assertEquals(bean.getPeriodoMostradoSimulador(), "2027-1");
        assertEquals(bean.getBaseSimulacion(),
                "Escenario de simulación con tus UD pendientes de periodos anteriores y la proyección del siguiente periodo.");
        assertEquals(bean.getAvisoSimulador(),
                "Esta simulación es hipotética y sirve para preparar tu carga. La validación final se habilitará cuando inicie un periodo operativo real de inscripción o reinscripción.");
    }

    @Test
    public void resultadoDeSeleccionAgrupaSinDuplicarYNoTrataRegularizacionComoRestriccion() {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        ResultadoSimulacionDTO resultado = new ResultadoSimulacionDTO();
        resultado.setValida(Boolean.FALSE);
        resultado.setMotivos(Arrays.asList(
                motivo("REPROBACION_ACUMULADA", "La selección incluye la UD seleccionada que requiere regularización. Clave: EBID."),
                motivo("DATOS_INSUFICIENTES", "No fue posible confirmar la información curricular necesaria para evaluar la UD seleccionada. Clave: EBID."),
                motivo("SIN_OFERTA", "No hay oferta disponible para la UD seleccionada. Clave: EHA."),
                motivo("SERIACION_DIRECTA", "Existe un prerrequisito pendiente para la UD seleccionada. Clave: EMVC.")));
        bean.setResultadoSimulacion(resultado);

        assertEquals(bean.getEncabezadoResultadoSimulacion(),
                "Tu selección requiere revisión: falta información para evaluar algunas UD.");
        assertEquals(bean.getClaseResultadoSimulacion(), "simulacion-warning");
        assertEquals(bean.getImpactoSiguientePeriodoVisible(),
                "resultado hipotético; no modifica tu inscripción ni la oferta.");
        assertEquals(bean.getRegularizacionesResultadoSimulacion().size(), 0,
                "EBID conserva el motivo específico de revisión y no se repite como regularización.");
        List<TablaCurricularAsistidaBean.ResumenResultadoSimulacionDTO> restricciones = bean.getRestriccionesResultadoSimulacion();
        assertEquals(restricciones.size(), 3);
        assertEquals(restricciones.get(0).getTextoVisible(),
                "no fue posible confirmar los datos necesarios para evaluar esta UD (EBID).");
        assertEquals(restricciones.get(1).getTextoVisible(), "no tiene oferta disponible (EHA).");
        assertEquals(restricciones.get(2).getTextoVisible(), "Existe un prerrequisito pendiente para la UD seleccionada (EMVC).");
    }

    @Test
    public void resultadoValidoYConRestriccionUsanEncabezadosDistintos() {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        ResultadoSimulacionDTO valido = new ResultadoSimulacionDTO();
        valido.setValida(Boolean.TRUE);
        bean.setResultadoSimulacion(valido);
        assertEquals(bean.getEncabezadoResultadoSimulacion(), "Escenario académico válido.");

        ResultadoSimulacionDTO restringido = new ResultadoSimulacionDTO();
        restringido.setValida(Boolean.FALSE);
        restringido.setMotivos(Arrays.asList(motivo("SERIACION_DIRECTA",
                "Existe un prerrequisito pendiente para la UD seleccionada. Clave: OB01.")));
        bean.setResultadoSimulacion(restringido);
        assertEquals(bean.getEncabezadoResultadoSimulacion(), "Tu selección tiene restricciones; se detallan a continuación.");
        assertEquals(bean.getClaseResultadoSimulacion(), "simulacion-error");
    }

    @Test
    public void simuladorExplicaOptativaRepetidaSinReducirlaARestriccionGenerica() {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        ResultadoSimulacionDTO resultado = new ResultadoSimulacionDTO();
        resultado.setValida(Boolean.FALSE);
        resultado.setMotivos(Arrays.asList(motivo("OPTATIVA_MISMA_CLAVE",
                "La UD optativa ABIC fue seleccionada 2 veces. Clave: ABIC.")));
        bean.setResultadoSimulacion(resultado);

        List<TablaCurricularAsistidaBean.ResumenResultadoSimulacionDTO> restricciones = bean.getRestriccionesResultadoSimulacion();
        assertEquals(restricciones.size(), 1);
        assertEquals(restricciones.get(0).getTitulo(), "Optativa repetida");
        assertEquals(restricciones.get(0).getTextoVisible(),
                "la misma UD optativa no puede inscribirse más de una vez en el periodo (ABIC).");
    }

    @Test
    public void textosDeVistaNoExponenMensajesInternosNiNotaTecnicaDelPlan() throws Exception {
        String vista = leer("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");
        String bean = leer("src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/TablaCurricularAsistidaBean.java");
        String fachada = leer("../basegestor/src/main/java/mx/gob/sedesol/basegestor/service/impl/gestionescolar/v2/AsistenteCurricularV2FacadeImpl.java");

        assertFalse(vista.contains("Total del plan según registro institucional; pendiente de confirmación"));
        assertTrue(vista.contains("#{tablaCurricularAsistidaBean.encabezadoResultadoSimulacion}"));
        assertTrue(vista.contains("#{tablaCurricularAsistidaBean.restriccionesResultadoSimulacion}"));
        assertTrue(vista.contains("#{tablaCurricularAsistidaBean.regularizacionesResultadoSimulacion}"));
        assertFalse(vista.contains("resultadoSimulacion.mensajeGeneral"));
        assertTrue(bean.contains("1 unidad didáctica pendiente"));
        assertEquals(TablaCurricularAsistidaBean.describirUnidadesPendientes(1), "1 unidad didáctica pendiente");
        assertEquals(TablaCurricularAsistidaBean.describirUnidadesPendientes(2), "2 unidades didácticas pendientes");
        assertFalse(bean.contains("unidad(es)"));
        assertFalse(bean.contains("restricción(es)"));
        assertFalse(fachada.contains("unidad(es)"));
        assertFalse(fachada.contains("didáctica(s)"));
    }

    private TablaCurricularAsistidaBean beanConPeriodo(String periodo) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setPeriodoActivo(periodo);
        Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("contexto");
        campo.setAccessible(true);
        campo.set(bean, contexto);
        return bean;
    }

    private String etiqueta(CodigoMotivoCurricularV2 motivo) {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO escenario =
                new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO();
        escenario.setRestricciones(Arrays.asList(motivo));
        return bean.getRestriccionesExpectativa(escenario).get(0);
    }

    private MotivoDecisionDTO motivo(String codigo, String detalle) {
        return new MotivoDecisionDTO(codigo, "ALTA", "Texto interno", detalle, null, Boolean.TRUE);
    }

    private String leer(String ruta) throws Exception {
        return new String(Files.readAllBytes(Paths.get(ruta)), StandardCharsets.UTF_8);
    }
}
