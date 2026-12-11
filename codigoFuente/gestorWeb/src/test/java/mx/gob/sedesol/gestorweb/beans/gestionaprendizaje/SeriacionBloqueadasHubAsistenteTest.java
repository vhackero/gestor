package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview.TablaCurricularAsistidaBean;

/**
 * Hallazgo en a9b30360: el Hub mostraba "Verifica la UD antecedente…" en QA-F
 * con 35 decisiones sin oferta o con RN 6.4 cuyo motivo SERIACION_DIRECTA sólo
 * describe la relación con el antecedente, mientras el Asistente decía 0. Ambos
 * usan ahora el mismo conteo de UD bloqueadas por seriación en el periodo.
 */
public class SeriacionBloqueadasHubAsistenteTest {

    private static final String VINETA = "Verifica la UD antecedente: las unidades subsecuentes podrán cursarse"
            + " cuando se cubra el requisito de seriación aplicable.";

    @Test
    public void sinOfertaOConRn64ElMotivoDeSeriacionNoEsBloqueo() throws Exception {
        ResultadoEvaluacionCurricularV2DTO resultado = resultado(4);
        resultado.getDecisiones().add(decision(99L, "CFINSPUB", false, CodigoMotivoCurricularV2.SIN_OFERTA,
                CodigoMotivoCurricularV2.SERIACION_DIRECTA, CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION));
        resultado.getDecisiones().add(decision(217L, "CFPRESUP", false, CodigoMotivoCurricularV2.SIN_OFERTA,
                CodigoMotivoCurricularV2.SERIACION_DIRECTA, CodigoMotivoCurricularV2.REZAGO_SEVERO));
        resultado.getDecisiones().add(decision(300L, "UDOFERTA", true, CodigoMotivoCurricularV2.SERIACION_DIRECTA,
                CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION));

        assertEquals(asistente(resultado).getUdBloqueadasSeriacionDiagnosticoV2(), 0);
        assertEquals(asistente(resultado).getConteoSeriacionPanel(), 0);
        assertFalse(hub(resultado).getTemasOrientacionCurricularV2().contains(VINETA));
    }

    @Test
    public void udOfertadaBloqueadaPorSuAntecedenteCuentaIgualEnHubYAsistente() throws Exception {
        ResultadoEvaluacionCurricularV2DTO resultado = resultado(1);
        resultado.getRestricciones().add(CodigoMotivoCurricularV2.SERIACION_DIRECTA);
        resultado.getDecisiones().add(decision(300L, "UDOFERTA", true, CodigoMotivoCurricularV2.SERIACION_DIRECTA));
        resultado.getDecisiones().add(decision(301L, "UDOFERTA", true, CodigoMotivoCurricularV2.SERIACION_DIRECTA));

        assertEquals(asistente(resultado).getUdBloqueadasSeriacionDiagnosticoV2(), 1);
        assertTrue(hub(resultado).getTemasOrientacionCurricularV2().contains(VINETA));
    }

    private ResultadoEvaluacionCurricularV2DTO resultado(int adeudos) {
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setAdeudosVigentes(Integer.valueOf(adeudos));
        resultado.getRestricciones().add(CodigoMotivoCurricularV2.SERIACION_DIRECTA);
        return resultado;
    }

    private DecisionUnidadCurricularV2DTO decision(long id, String clave, boolean ofertada, CodigoMotivoCurricularV2... motivos) {
        DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
        decision.setIdPrograma(Long.valueOf(id));
        decision.setClave(clave);
        decision.setHabilitada(Boolean.FALSE);
        decision.setOfertaOrigen(Boolean.valueOf(ofertada));
        decision.getMotivos().addAll(Arrays.asList(motivos));
        return decision;
    }

    private TablaCurricularAsistidaBean asistente(ResultadoEvaluacionCurricularV2DTO resultado) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(TablaCurricularAsistidaBean.class, bean, "resultadoEvaluacionV2", resultado);
        asignar(TablaCurricularAsistidaBean.class, bean, "decisionesV2PorPrograma", new HashMap<Long, Object>());
        asignar(TablaCurricularAsistidaBean.class, bean, "semestres",
                new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
        return bean;
    }

    private ExpedienteAlumnoBean hub(ResultadoEvaluacionCurricularV2DTO resultado) throws Exception {
        ExpedienteAlumnoBean bean = Mockito.mock(ExpedienteAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(ExpedienteAlumnoBean.class, bean, "resumenOrientacionCurricularV2", resultado);
        return bean;
    }

    private void asignar(Class<?> tipo, Object bean, String campo, Object valor) throws Exception {
        Field field = tipo.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
