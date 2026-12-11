package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;

/**
 * "Validar selección" (REG-06-02): cada restricción se muestra con su propio texto.
 * Antes, la carga excedida y la RN 6.1.2 caían en "Restricción curricular: revisa su
 * detalle en el mapa curricular (todas las claves seleccionadas)".
 */
public class ResultadoSimulacionMotivoPropioTest {

    @Test
    public void cargaYAvanceCondicionadoConTextoPropioEstudiante() throws Exception {
        List<TablaCurricularAsistidaBean.ResumenResultadoSimulacionDTO> r = bean(false).getRestriccionesResultadoSimulacion();
        assertEquals(r.size(), 2);
        assertEquals(r.get(0).getTitulo(), "Carga máxima excedida");
        assertEquals(r.get(0).getTextoVisible(), "Seleccionaste 7 UD; el máximo con situación irregular es 6 (RN 4.2).");
        assertEquals(r.get(1).getTextoVisible(), "Para inscribir UD de 5.º debes incluir primero tus pendientes ofertadas: DESOCIOL.");
        for (TablaCurricularAsistidaBean.ResumenResultadoSimulacionDTO resumen : r)
            assertFalse(resumen.getTextoVisible().contains("mapa curricular"));
    }

    @Test
    public void vistaGestorEnTerceraPersona() throws Exception {
        List<TablaCurricularAsistidaBean.ResumenResultadoSimulacionDTO> r = bean(true).getRestriccionesResultadoSimulacion();
        assertEquals(r.get(0).getTextoVisible(), "El estudiante seleccionó 7 UD; el máximo con situación irregular es 6 (RN 4.2).");
        assertEquals(r.get(1).getTextoVisible(),
                "Para inscribir UD de 5.º el estudiante debe incluir primero sus pendientes ofertadas: DESOCIOL.");
    }

    private TablaCurricularAsistidaBean bean(boolean gestor) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(bean, "vistaGestor", Boolean.valueOf(gestor));
        asignar(bean, "semestres", new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
        ResultadoSimulacionDTO resultado = new ResultadoSimulacionDTO();
        resultado.setValida(Boolean.FALSE);
        resultado.setUnidadesSeleccionadas(Arrays.asList(1L, 2L, 3L));
        resultado.setMotivos(new ArrayList<MotivoDecisionDTO>(Arrays.asList(
                new MotivoDecisionDTO("RN_4_2", "ALTA", "Carga máxima excedida",
                        "Seleccionaste 7 UD; el máximo con situación irregular es 6 (RN 4.2).", null, Boolean.TRUE),
                new MotivoDecisionDTO("PENDIENTE_OMITIDA_AVANCE_CONDICIONADO", "ALTA", "Pendientes ofertadas omitidas (RN 6.1.2)",
                        "Para inscribir UD de 5.º debes incluir primero tus pendientes ofertadas: DESOCIOL.", null, Boolean.TRUE))));
        bean.setResultadoSimulacion(resultado);
        return bean;
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
