package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertEquals;

import java.lang.reflect.Field;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * Validación de 169bb149, punto 2 (Hub gestor). "UD prioritarias" contaba
 * decisiones por id_programa (QA-F: 6 = BAIDOCUM y PECRITIC en B1/B2 más
 * CFCRVPUB y CFDEPUBL); son 4 UD distintas por clave del plan. El resumen
 * académico usa UD acreditadas del resultado V2 en lugar de UD cursadas.
 */
public class HubResumenIdentidadCurricularTest {

    @Test
    public void prioritariasPorClaveYResumenAcademicoDesdeV2() throws Exception {
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setUnidadesAcreditadas(Integer.valueOf(16));
        resultado.setTotalUnidadesPlan(Integer.valueOf(49));
        resultado.setCargaMaximaFuturaSombra(Integer.valueOf(6));
        String[][] prioritarias = { { "156", "BAIDOCUM" }, { "418", "BAIDOCUM" }, { "172", "CFCRVPUB" },
                { "173", "CFDEPUBL" }, { "197", "PECRITIC" }, { "492", "PECRITIC" } };
        for (String[] dato : prioritarias) {
            DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
            decision.setIdPrograma(Long.valueOf(dato[0]));
            decision.setClave(dato[1]);
            decision.setPrioritaria(Boolean.TRUE);
            resultado.getDecisiones().add(decision);
        }
        ExpedienteAlumnoBean bean = Mockito.mock(ExpedienteAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        Field campo = ExpedienteAlumnoBean.class.getDeclaredField("resumenOrientacionCurricularV2");
        campo.setAccessible(true);
        campo.set(bean, resultado);

        assertEquals(bean.getUnidadesPrioritariasOrientacionCurricularV2(), 4);
        assertEquals(bean.getUnidadesResumenHub(), "16 de 49");
        assertEquals(bean.getCargaMaximaOrientacionCurricularV2(), "6 UD");
    }
}
