package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview.TablaCurricularAsistidaBean;
import mx.gob.sedesol.gestorweb.commons.utils.IdentidadCurricularV2Util;

/**
 * Orden de las UD prioritarias (RN 6.3 b / 4.2): más reprobaciones primero,
 * luego semestre del mapa ascendente, luego clave. El orden alfabético
 * (AAAA, MMMM, ZZZZ) difiere del normativo (ZZZZ, MMMM, AAAA).
 */
public class OrdenPrioritariasRn63Test {

    @Test
    public void hubYPaqueteDeEvidenciaUsanElOrdenNormativoNoElAlfabetico() throws Exception {
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setAdeudosVigentes(Integer.valueOf(3));
        resultado.getDecisiones().add(prioritaria(1L, "AAAA", 5, 1));
        resultado.getDecisiones().add(prioritaria(2L, "MMMM", 2, 1));
        resultado.getDecisiones().add(prioritaria(3L, "ZZZZ", 4, 2));
        resultado.getDecisiones().add(prioritaria(4L, "ZZZZ", 4, 2));

        List<String> esperado = Arrays.asList("ZZZZ", "MMMM", "AAAA");
        assertEquals(IdentidadCurricularV2Util.prioritariasPorClave(resultado), esperado);

        ExpedienteAlumnoBean hub = Mockito.mock(ExpedienteAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(ExpedienteAlumnoBean.class, hub, "resumenOrientacionCurricularV2", resultado);
        List<String> temas = hub.getTemasOrientacionCurricularV2();
        assertTrue(temas.get(temas.size() - 1).endsWith(": ZZZZ, MMMM y AAAA."), temas.toString());

        TablaCurricularAsistidaBean asistente = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(TablaCurricularAsistidaBean.class, asistente, "resultadoEvaluacionV2", resultado);
        asignar(TablaCurricularAsistidaBean.class, asistente, "decisionesV2PorPrograma", new HashMap<Long, Object>());
        asignar(TablaCurricularAsistidaBean.class, asistente, "semestres",
                new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
        Method evidencia = TablaCurricularAsistidaBean.class.getDeclaredMethod("describirUdPrioritariasEvidencia");
        evidencia.setAccessible(true);
        assertEquals(evidencia.invoke(asistente), "UD prioritarias: 3 (ZZZZ, MMMM, AAAA)");
    }

    private DecisionUnidadCurricularV2DTO prioritaria(long id, String clave, int semestre, int reprobaciones) {
        DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
        decision.setIdPrograma(Long.valueOf(id));
        decision.setClave(clave);
        decision.setSemestre(Integer.valueOf(semestre));
        decision.setReprobaciones(Integer.valueOf(reprobaciones));
        decision.setPrioritaria(Boolean.TRUE);
        return decision;
    }

    private void asignar(Class<?> tipo, Object bean, String campo, Object valor) throws Exception {
        Field field = tipo.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
