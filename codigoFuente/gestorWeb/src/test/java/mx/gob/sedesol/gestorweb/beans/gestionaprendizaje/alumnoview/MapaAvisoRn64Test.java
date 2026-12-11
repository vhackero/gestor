package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.planesyprogramas.FichaDescProgramaDTO;
import mx.gob.sedesol.gestorweb.commons.dto.MallaDiagramaNodoDTO;

/** 16-M B2 (AV-09-03): el Mapa informa RN 6.4 en un aviso y en el panel de cada UD no admisible. */
public class MapaAvisoRn64Test {

    private static final String N3_GESTOR = "El estudiante tiene 4 o más unidades reprobadas. En este periodo solo puede"
            + " inscribir unidades para regularizarse: reprobadas, pendientes por baja y obligatorias de semestres anteriores.";

    @Test
    public void conRn64ElMapaMuestraAvisoYMotivoEnUdNoAdmisible() throws Exception {
        MallaCurricularAlumnoBean mapa = mapa(5);
        assertEquals(mapa.getAvisoRn64Mapa(), N3_GESTOR);
        assertEquals(recomendacion(mapa, nodo("No inscrita"), programa(10)), N3_GESTOR);
        assertFalse(N3_GESTOR.equals(recomendacion(mapa, nodo("Aprobada"), programa(10))),
                "Una UD acreditada no recibe el motivo de RN 6.4");
    }

    @Test
    public void sinRn64NoHayAviso() throws Exception {
        assertNull(mapa(3).getAvisoRn64Mapa());
    }

    private MallaCurricularAlumnoBean mapa(int adeudos) throws Exception {
        MallaCurricularAlumnoBean mapa = Mockito.mock(MallaCurricularAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setAdeudosVigentes(Integer.valueOf(adeudos));
        DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
        decision.setIdPrograma(Long.valueOf(10L));
        decision.setHabilitada(Boolean.FALSE);
        decision.getMotivos().add(CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION);
        decision.getMotivos().add(CodigoMotivoCurricularV2.SERIACION_DIRECTA);
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        decisiones.put(Long.valueOf(10L), decision);
        asignar(mapa, "resultadoEvaluacionV2", resultado);
        asignar(mapa, "decisionesV2PorPrograma", decisiones);
        asignar(mapa, "vistaGestor", Boolean.TRUE);
        return mapa;
    }

    private String recomendacion(MallaCurricularAlumnoBean mapa, MallaDiagramaNodoDTO nodo, FichaDescProgramaDTO programa)
            throws Exception {
        Method metodo = MallaCurricularAlumnoBean.class.getDeclaredMethod("construirRecomendacionDetalle",
                MallaDiagramaNodoDTO.class, FichaDescProgramaDTO.class, UnidadDecisionInscripcionDTO.class);
        metodo.setAccessible(true);
        return (String) metodo.invoke(mapa, nodo, programa, null);
    }

    private MallaDiagramaNodoDTO nodo(String estatus) {
        MallaDiagramaNodoDTO nodo = new MallaDiagramaNodoDTO();
        nodo.setEstatus(estatus);
        return nodo;
    }

    private FichaDescProgramaDTO programa(int id) {
        FichaDescProgramaDTO programa = new FichaDescProgramaDTO();
        programa.setIdPrograma(Integer.valueOf(id));
        return programa;
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = MallaCurricularAlumnoBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
