package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * Validación en pantalla 11-12-2026 (d), QA-F: con BAIDOCUM B1 desmarcada y B2 elegida,
 * B2 mostraba «La prioridad actual es regularizar…» y «…fortalecer el avance curricular…».
 * Por la ruta real (construirSemestres con el adaptador V2), B2 hereda los textos de la UD
 * de regularización.
 */
public class GemeloB2HeredaRegularizacionTest {

    @Test
    public void b2HeredaDetalleYAccionDeLaRegularizacion() throws Exception {
        for (boolean gestor : new boolean[] { false, true }) {
            TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
            AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
            contexto.setRestriccionCuatroOMasReprobadas(Boolean.TRUE);
            UnidadDecisionInscripcionDTO b1 = unidad(156L, 1, "NO_ACREDITADA", "Regularización (reprobada)", true,
                    "Inclúyela en tu carga de regularización.");
            UnidadDecisionInscripcionDTO b2 = unidad(418L, 2, "NO_INSCRITA", "BAJA", false,
                    "Conviene incluirla para fortalecer tu avance curricular.");
            contexto.setUnidades(new ArrayList<UnidadDecisionInscripcionDTO>(Arrays.asList(b1, b2)));
            Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
            decisiones.put(156L, decision(156L, true));
            decisiones.put(418L, decision(418L, false));
            asignar(bean, "contexto", contexto);
            asignar(bean, "decisionesV2PorPrograma", decisiones);
            asignar(bean, "resultadoEvaluacionV2", new ResultadoEvaluacionCurricularV2DTO());
            asignar(bean, "vistaGestor", Boolean.valueOf(gestor));
            asignar(bean, "semestres", new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
            Method construir = TablaCurricularAsistidaBean.class.getDeclaredMethod("construirSemestres");
            construir.setAccessible(true);
            construir.invoke(bean);

            TablaCurricularAsistidaBean.FilaAsistidaDTO filaB1 = bean.getSemestres().get(0).getFilas().get(0);
            TablaCurricularAsistidaBean.FilaAsistidaDTO filaB2 = bean.getSemestres().get(0).getFilas().get(1);
            filaB1.setSeleccionada(Boolean.FALSE);
            filaB2.setSeleccionada(Boolean.TRUE);
            assertEquals(bean.getMotivoPrincipalVisible(filaB2), "Adeudo vigente: se regulariza recursando la misma UD.");
            assertEquals(bean.getAccionSugeridaVisible(filaB2), gestor
                    ? "Se sugiere incluirla en la carga de regularización del estudiante."
                    : "Inclúyela en tu carga de regularización.");
            assertEquals(bean.getMotivoPrincipalVisible(filaB2), bean.getMotivoPrincipalVisible(filaB1));
        }
    }

    private UnidadDecisionInscripcionDTO unidad(long id, int bloque, String estatus, String prioridad, boolean preseleccionada,
            String accion) {
        UnidadDecisionInscripcionDTO u = new UnidadDecisionInscripcionDTO();
        u.setUdId(Long.valueOf(id));
        u.setClave("BAIDOCUM");
        u.setTipoUd("Optativa");
        u.setSemestre(Integer.valueOf(3));
        u.setBloque(Integer.valueOf(bloque));
        u.setEstatusHistorico(estatus);
        u.setEstatusPeriodo("RECOMENDADA");
        u.setOfertada(Boolean.TRUE);
        u.setSeleccionable(Boolean.TRUE);
        u.setPrioridad(prioridad);
        u.setPreseleccionada(Boolean.valueOf(preseleccionada));
        u.setDesmarcable(Boolean.TRUE);
        u.setAccionSugerida(accion);
        return u;
    }

    private DecisionUnidadCurricularV2DTO decision(long id, boolean prioritaria) {
        DecisionUnidadCurricularV2DTO d = new DecisionUnidadCurricularV2DTO();
        d.setIdPrograma(Long.valueOf(id));
        d.setClave("BAIDOCUM");
        d.setHabilitada(Boolean.TRUE);
        d.setPrioritaria(Boolean.valueOf(prioritaria));
        d.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
        return d;
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
