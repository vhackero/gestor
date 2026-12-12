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

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;

/**
 * Bloque 16, pendiente 4 (Simulador). Ruta del bean con decisiones V2:
 * acción de las obligatorias anteriores admisibles, fila B2 de una UD marcada
 * en B1 y preselección modificable (RN 4.2).
 */
public class SimuladorRegularizacionBloquesTest {

    @Test
    public void obligatoriaAnteriorAdmisibleSugiereIncluirlaEnLaCargaDeRegularizacion() throws Exception {
        TablaCurricularAsistidaBean bean = bean(false);
        TablaCurricularAsistidaBean.FilaAsistidaDTO anterior = filas(bean).get(2);

        assertEquals(bean.getAccionSugeridaVisible(anterior), "Inclúyela en tu carga de regularización.");

        TablaCurricularAsistidaBean gestor = bean(true);
        assertEquals(gestor.adaptarAccionSugeridaGestor(gestor.getAccionSugeridaVisible(filas(gestor).get(2))),
                "Se sugiere incluirla en la carga de regularización del estudiante.");
    }

    @Test
    public void filaB2QuedaDeshabilitadaMientrasB1EsteMarcadaYSeLiberaAlDesmarcar() throws Exception {
        TablaCurricularAsistidaBean bean = bean(false);
        TablaCurricularAsistidaBean.FilaAsistidaDTO b1 = filas(bean).get(0);
        TablaCurricularAsistidaBean.FilaAsistidaDTO b2 = filas(bean).get(1);

        assertFalse(bean.isSeleccionableEnSimulador(b2));
        assertEquals(bean.getEstatusPeriodoVisible(b2), "Ya seleccionada en B1");
        assertEquals(bean.getAccionSugeridaVisible(b2), "Ya seleccionada en B1.");

        b1.setSeleccionada(Boolean.FALSE);
        assertTrue(bean.isSeleccionableEnSimulador(b2));
    }

    @Test
    public void preseleccionDeRegularizacionEsModificable() throws Exception {
        TablaCurricularAsistidaBean bean = bean(false);
        // RN 4.2: la preselección se puede modificar; la validación final (4.1, 4.2 e) informa.
        assertTrue(bean.isSeleccionableEnSimulador(filas(bean).get(0)), "Reprobada preseleccionada");
        assertTrue(bean.isSeleccionableEnSimulador(filas(bean).get(2)), "Obligatoria anterior preseleccionada");
    }

    private TablaCurricularAsistidaBean bean(boolean vistaGestor) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(bean, "vistaGestor", Boolean.valueOf(vistaGestor));
        List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas = new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>();
        filas.add(fila(1L, "BAIDOCUM", "Optativa", 1, true, "Regularización (reprobada)"));
        filas.add(fila(2L, "BAIDOCUM", "Optativa", 2, false, "Regularización (reprobada)"));
        filas.add(fila(3L, "CFPLLPEI", "Obligatoria", 1, true, "Pendiente (nunca inscrita)"));
        filas.get(2).setAccionSugerida("Revisa el motivo de bloqueo y regulariza la condición requerida.");
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        DecisionUnidadCurricularV2DTO anterior = new DecisionUnidadCurricularV2DTO();
        anterior.setIdPrograma(Long.valueOf(3L));
        anterior.setHabilitada(Boolean.TRUE);
        anterior.getMotivos().add(CodigoMotivoCurricularV2.RUTA_REGULARIZACION_NUNCA_INSCRITA);
        decisiones.put(Long.valueOf(3L), anterior);
        asignar(bean, "decisionesV2PorPrograma", decisiones);
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(filas);
        asignar(bean, "semestres", Arrays.asList(semestre));
        return bean;
    }

    @SuppressWarnings("unchecked")
    private List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas(TablaCurricularAsistidaBean bean) throws Exception {
        Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("semestres");
        campo.setAccessible(true);
        return ((List<TablaCurricularAsistidaBean.SemestreAsistidoDTO>) campo.get(bean)).get(0).getFilas();
    }

    private TablaCurricularAsistidaBean.FilaAsistidaDTO fila(long id, String clave, String tipo, int bloque,
            boolean seleccionada, String prioridad) {
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
        fila.setUdId(Long.valueOf(id));
        fila.setClave(clave);
        fila.setTipo(tipo);
        fila.setSemestre(Integer.valueOf(3));
        fila.setBloque(Integer.valueOf(bloque));
        fila.setSeleccionada(Boolean.valueOf(seleccionada));
        fila.setPreseleccionada(Boolean.valueOf(seleccionada));
        fila.setSeleccionable(Boolean.TRUE);
        fila.setOfertada(Boolean.TRUE);
        fila.setPrioridad(prioridad);
        fila.setEstatusPeriodo("RECOMENDADA");
        return fila;
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
