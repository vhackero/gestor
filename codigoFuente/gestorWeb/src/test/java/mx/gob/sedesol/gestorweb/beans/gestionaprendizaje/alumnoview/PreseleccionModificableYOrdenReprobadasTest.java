package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * Hallazgos de validación: (a) con RN 6.4 la preselección de regularización no se
 * podía desmarcar (RN 6.3 b: es modificable), porque las etiquetas P-7 no
 * coincidían con "Regularización"; (b) la tabla "UD reprobadas pendientes" sigue
 * el orden RN 6.3 b / 4.2 (más reprobaciones, semestre, clave).
 */
public class PreseleccionModificableYOrdenReprobadasTest {

    @Test
    public void conRn64LaPreseleccionDeRegularizacionEsDesmarcable() throws Exception {
        TablaCurricularAsistidaBean bean = bean();
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setRestriccionCuatroOMasReprobadas(Boolean.TRUE);
        asignar(bean, "contexto", contexto);
        assertTrue(bean.isSeleccionableEnSimulador(fila(1L, "BAIDOCUM", 3, "NO_ACREDITADA", "Regularización (reprobada)", true)));
        assertTrue(bean.isSeleccionableEnSimulador(fila(2L, "CFPLLPEI", 3, "NO_INSCRITA", "Pendiente (nunca inscrita)", true)));
        assertFalse(bean.isSeleccionableEnSimulador(fila(3L, "NUEVA5", 5, "NO_INSCRITA", "Ordinaria", false)));
    }

    @Test
    public void tablaDeReprobadasSigueElOrdenNormativo() throws Exception {
        TablaCurricularAsistidaBean bean = bean();
        List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas = new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>();
        filas.add(fila(10L, "AAAA", 5, "NO_ACREDITADA", "Regularización (reprobada)", true));
        filas.add(fila(11L, "MMMM", 2, "NO_ACREDITADA", "Regularización (reprobada)", true));
        filas.add(fila(12L, "ZZZZ", 4, "NO_ACREDITADA", "Regularización (reprobada)", true));
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(filas);
        asignar(bean, "semestres", Arrays.asList(semestre));
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        decisiones.put(10L, decision(10L, 1));
        decisiones.put(11L, decision(11L, 1));
        decisiones.put(12L, decision(12L, 2));
        asignar(bean, "decisionesV2PorPrograma", decisiones);

        List<String> claves = new ArrayList<String>();
        for (TablaCurricularAsistidaBean.FilaAsistidaDTO f : bean.getFilasReprobadasPrioritarias()) claves.add(f.getClave());
        assertEquals(claves, Arrays.asList("ZZZZ", "MMMM", "AAAA"));
    }

    private TablaCurricularAsistidaBean bean() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(bean, "decisionesV2PorPrograma", new HashMap<Long, Object>());
        asignar(bean, "semestres", new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
        asignar(bean, "resultadoEvaluacionV2", new ResultadoEvaluacionCurricularV2DTO());
        return bean;
    }

    private DecisionUnidadCurricularV2DTO decision(long id, int reprobaciones) {
        DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
        decision.setIdPrograma(Long.valueOf(id));
        decision.setReprobaciones(Integer.valueOf(reprobaciones));
        return decision;
    }

    private TablaCurricularAsistidaBean.FilaAsistidaDTO fila(long id, String clave, int semestre, String estatus,
            String prioridad, boolean preseleccionada) {
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
        fila.setUdId(Long.valueOf(id));
        fila.setClave(clave);
        fila.setSemestre(Integer.valueOf(semestre));
        fila.setEstatusHistorico(estatus);
        fila.setPrioridad(prioridad);
        fila.setPreseleccionada(Boolean.valueOf(preseleccionada));
        fila.setSeleccionada(Boolean.valueOf(preseleccionada));
        fila.setSeleccionable(Boolean.TRUE);
        fila.setOfertada(Boolean.TRUE);
        fila.setEstatusPeriodo("RECOMENDADA");
        return fila;
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
