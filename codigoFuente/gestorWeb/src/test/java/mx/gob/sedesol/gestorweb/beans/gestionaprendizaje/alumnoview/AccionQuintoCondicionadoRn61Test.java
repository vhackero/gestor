package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.SupuestoAvanceCondicionadoV2DTO;

/**
 * Validación en pantalla (REG-06-02): la acción de las UD de 5.º "Condicionada
 * (RN 6.1)" seguía como «Se sugiere incluirla para fortalecer el avance curricular
 * del estudiante». Debe expresar la condición RN 6.1.2 con las pendientes y la carga.
 */
public class AccionQuintoCondicionadoRn61Test {

    @Test
    public void accionDeQuintoCondicionadaPorPerspectiva() throws Exception {
        String pendientes = "PRINVEST, DEDEPFAM, DESOCIOL, DEDEFBAN y DEECONOM";
        TablaCurricularAsistidaBean estudiante = bean(false);
        TablaCurricularAsistidaBean.FilaAsistidaDTO quinto = filaQuinto(estudiante);
        estudiante.aplicarCondicionRn61Simulador();
        assertEquals(estudiante.getAccionSugeridaVisible(quinto),
                "Puedes incluirla si antes incluyes " + pendientes + ", sin exceder 6 UD.");

        TablaCurricularAsistidaBean gestor = bean(true);
        TablaCurricularAsistidaBean.FilaAsistidaDTO quintoGestor = filaQuinto(gestor);
        gestor.aplicarCondicionRn61Simulador();
        assertEquals(gestor.adaptarAccionSugeridaGestor(gestor.getAccionSugeridaVisible(quintoGestor)),
                "Puede incluirse si la carga incluye antes " + pendientes + ", sin exceder 6 UD.");
    }

    /**
     * Barrido, punto 3: las obligatorias pendientes de 1.º a 4.º con avance condicionado
     * (DEDEPFAM, DESOCIOL, DEDEFBAN, DEECONOM) decían «Disponible para inscripción.» con
     * prioridad "Ordinaria".
     */
    @Test
    public void obligatoriaPendienteDePrimeroACuartoVaAntesDeQuinto() throws Exception {
        for (boolean gestor : new boolean[] { false, true }) {
            TablaCurricularAsistidaBean bean = bean(gestor);
            TablaCurricularAsistidaBean.FilaAsistidaDTO quinto = filaQuinto(bean);
            TablaCurricularAsistidaBean.FilaAsistidaDTO desociol = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
            desociol.setUdId(Long.valueOf(3L));
            desociol.setClave("DESOCIOL");
            desociol.setSemestre(Integer.valueOf(3));
            desociol.setOfertada(Boolean.TRUE);
            desociol.setEstatusHistorico("NO_INSCRITA");
            desociol.setEstatusPeriodo("DISPONIBLE");
            desociol.setPrioridad("BAJA");
            desociol.setMotivoPrincipal("Disponible para inscripción.");
            bean.getSemestres().get(0).getFilas().add(desociol);
            bean.aplicarCondicionRn61Simulador();
            assertEquals(bean.getMotivoPrincipalVisible(desociol), gestor
                    ? "Pendiente de 1.º a 4.º: debe incluirse antes de cualquier UD de 5.º (RN 6.1.2)."
                    : "Pendiente de 1.º a 4.º: inclúyela antes de cualquier UD de 5.º (RN 6.1.2).");
            assertEquals(bean.getEstatusPeriodoVisible(desociol), "Recomendada");
            assertEquals(bean.getPrioridadVisible(desociol), "Prioritaria");
            assertEquals(bean.getAccionSugeridaVisible(desociol), gestor
                    ? "Se sugiere incluirla en la carga del estudiante antes de cualquier UD de 5.º."
                    : "Inclúyela en tu carga antes de cualquier UD de 5.º.");
            assertEquals(bean.getEstatusPeriodoVisible(quinto), "Condicionada (RN 6.1)");
        }
    }

    private TablaCurricularAsistidaBean.FilaAsistidaDTO filaQuinto(TablaCurricularAsistidaBean bean) throws Exception {
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
        fila.setUdId(Long.valueOf(50L));
        fila.setClave("DEDEAUTO");
        fila.setSemestre(Integer.valueOf(5));
        fila.setEstatusHistorico("NO_INSCRITA");
        fila.setAccionSugerida("Conviene incluirla para fortalecer tu avance curricular.");
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>(Arrays.asList(fila)));
        List<TablaCurricularAsistidaBean.SemestreAsistidoDTO> semestres = new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>();
        semestres.add(semestre);
        asignar(bean, "semestres", semestres);
        return fila;
    }

    private TablaCurricularAsistidaBean bean(boolean gestor) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setAdeudosVigentes(Integer.valueOf(1));
        resultado.setSemestreReferencia(Integer.valueOf(3));
        EvaluacionCargaAcademicaV2DTO control = new EvaluacionCargaAcademicaV2DTO();
        control.setAplicaCtr01(Boolean.TRUE);
        control.setAccesoOrdinarioQuinto(Boolean.FALSE);
        control.setAplicaRn64(Boolean.FALSE);
        control.setRequiereEvaluacionAvanceCondicionado(Boolean.TRUE);
        SupuestoAvanceCondicionadoV2DTO supuesto = new SupuestoAvanceCondicionadoV2DTO();
        supuesto.setCausa("RN_5_1_REUTILIZADO");
        control.getSupuestosAvanceTipificados().add(supuesto);
        resultado.setEvaluacionCargaAcademica(control);
        List<UnidadDecisionInscripcionDTO> unidades = new ArrayList<UnidadDecisionInscripcionDTO>();
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        String[] claves = { "PRINVEST", "DEDEPFAM", "DESOCIOL", "DEDEFBAN", "DEECONOM" };
        for (int i = 0; i < claves.length; i++) {
            long id = i + 1;
            UnidadDecisionInscripcionDTO u = new UnidadDecisionInscripcionDTO();
            u.setUdId(Long.valueOf(id));
            u.setClave(claves[i]);
            u.setSemestre(Integer.valueOf(i == 0 ? 1 : 3));
            u.setOfertada(Boolean.TRUE);
            u.setOrdenPreseleccion(Integer.valueOf((int) id));
            u.setEstatusHistorico(i == 0 ? "NO_ACREDITADA" : "NO_INSCRITA");
            u.setTipoUd(i == 0 ? "Optativa" : "Obligatoria");
            unidades.add(u);
            DecisionUnidadCurricularV2DTO d = new DecisionUnidadCurricularV2DTO();
            d.setIdPrograma(Long.valueOf(id));
            d.setClave(claves[i]);
            if (i == 0) d.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
            else control.getObligatoriasPendientesRn611().add(Long.valueOf(id));
            decisiones.put(Long.valueOf(id), d);
        }
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setUnidades(unidades);
        contexto.setCargaMaxima(Integer.valueOf(6));
        asignar(bean, "contexto", contexto);
        asignar(bean, "resultadoEvaluacionV2", resultado);
        asignar(bean, "decisionesV2PorPrograma", decisiones);
        asignar(bean, "vistaGestor", Boolean.valueOf(gestor));
        asignar(bean, "semestres", new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
        return bean;
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
