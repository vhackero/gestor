package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;

import java.lang.reflect.Field;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/** La Situación y la Malla deben presentar las mismas cifras consolidadas por V2. */
public class ResumenAvanceCurricularV2ConsumidoresTest {

    @Test
    public void situacionYMapaConsumenElMismoResumenV2() throws Exception {
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setUnidadesAcreditadas(Integer.valueOf(16));
        resultado.setTotalUnidadesPlan(Integer.valueOf(49));
        resultado.setCreditosAcreditados(Integer.valueOf(116));
        resultado.setCreditosTotalesPlan(Integer.valueOf(390));
        resultado.setAdeudosVigentes(Integer.valueOf(4));

        TablaCurricularAsistidaBean asistente = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        MallaCurricularAlumnoBean mapa = Mockito.mock(MallaCurricularAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(asistente, "resultadoEvaluacionV2", resultado);
        asignar(mapa, "resultadoEvaluacionV2", resultado);

        assertEquals(asistente.getUnidadesAcreditadasResumen(), 16);
        assertEquals(asistente.getTotalUnidadesPlanResumen(), 49);
        assertEquals(asistente.getCreditosAcreditadosResumenV2(), 116);
        assertEquals(asistente.getCreditosTotalesResumenV2(), 390);
        assertEquals(asistente.getConteoUdPendientesPanel(), 4);
        assertEquals(mapa.getCreditosAprobadosTotal(), 116);
        assertEquals(mapa.getV2AdeudosVigentes(), "4");
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = bean.getClass().getSuperclass().getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
