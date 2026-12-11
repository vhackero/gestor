package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * QA-F (RN 6.4): BAIDOCUM B1, reprobada preseleccionada, seguía deshabilitada. El
 * adaptador V2 cambia su prioridad a "PRIORITARIA" y la fila dejaba de reconocerse
 * como regularización. RN 6.3 b: toda la preselección es modificable; al desmarcar
 * B1 se habilita B2 (misma clave).
 */
public class ReprobadaPrioritariaDesmarcableRn64Test {

    @Test
    public void reprobadaPrioritariaEsDesmarcableYAlDesmarcarSeHabilitaB2() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setRestriccionCuatroOMasReprobadas(Boolean.TRUE);
        asignar(bean, "contexto", contexto);
        asignar(bean, "resultadoEvaluacionV2", new ResultadoEvaluacionCurricularV2DTO());
        asignar(bean, "decisionesV2PorPrograma", new HashMap<Long, Object>());

        TablaCurricularAsistidaBean.FilaAsistidaDTO b1 = fila(156L, 1, "NO_ACREDITADA", "Regularización (reprobada)", true);
        TablaCurricularAsistidaBean.FilaAsistidaDTO b2 = fila(418L, 2, "NO_INSCRITA", "BAJA", false);
        TablaCurricularAsistidaBean.FilaAsistidaDTO nueva = fila(300L, 1, "NO_INSCRITA", "Ordinaria", false);
        nueva.setClave("NUEVA5");
        new AsistenteCurricularV2ResultadoAdapter().aplicar(b1, decision(156L, true));
        new AsistenteCurricularV2ResultadoAdapter().aplicar(b2, decision(418L, false));
        assertEquals(b1.getPrioridad(), "PRIORITARIA", "ruta real del adaptador V2");
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>(Arrays.asList(b1, b2, nueva)));
        List<TablaCurricularAsistidaBean.SemestreAsistidoDTO> semestres = new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>();
        semestres.add(semestre);
        asignar(bean, "semestres", semestres);

        assertTrue(bean.seleccionableEnSimulador(b1), "B1 preseleccionada es modificable (RN 6.3 b)");
        assertFalse(bean.seleccionableEnSimulador(b2), "B2 espera mientras B1 está marcada");
        b1.setSeleccionada(Boolean.FALSE);
        assertTrue(bean.seleccionableEnSimulador(b2), "al desmarcar B1 se habilita B2");
        assertFalse(bean.seleccionableEnSimulador(nueva), "RN 6.4 sigue impidiendo UD ajenas a regularización");
    }

    private DecisionUnidadCurricularV2DTO decision(long id, boolean prioritaria) {
        DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
        decision.setIdPrograma(Long.valueOf(id));
        decision.setClave("BAIDOCUM");
        decision.setHabilitada(Boolean.TRUE);
        decision.setPrioritaria(Boolean.valueOf(prioritaria));
        decision.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
        return decision;
    }

    private TablaCurricularAsistidaBean.FilaAsistidaDTO fila(long id, int bloque, String estatus, String prioridad,
            boolean preseleccionada) {
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
        fila.setUdId(Long.valueOf(id));
        fila.setClave("BAIDOCUM");
        fila.setSemestre(Integer.valueOf(3));
        fila.setBloque(Integer.valueOf(bloque));
        fila.setEstatusHistorico(estatus);
        fila.setPrioridad(prioridad);
        fila.setPreseleccionada(Boolean.valueOf(preseleccionada));
        fila.setSeleccionada(Boolean.valueOf(preseleccionada));
        fila.setSeleccionable(Boolean.TRUE);
        fila.setOfertada(Boolean.TRUE);
        fila.setDesmarcable(Boolean.TRUE);
        fila.setEstatusPeriodo("RECOMENDADA");
        return fila;
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
