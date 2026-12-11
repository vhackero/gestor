package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * Bloque 16, pendiente 1 (Mapa). El resumen por tipo del Mapa recalculaba los
 * créditos de optativas con las 8 primeras claves de la malla, no con las que
 * acreditó el estudiante (QA-F: "optativas 24 de 48" en lugar de 36 de 48).
 * Con resultado V2 disponible, el resumen sale de ese resultado.
 */
public class MapaCreditosPorTipoV2Test {

    @Test
    public void resumenPorTipoDelMapaUsaLosCreditosDelResultadoV2() throws Exception {
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setCreditosAcreditados(Integer.valueOf(116));
        resultado.setCreditosObligatoriasAcreditados(Integer.valueOf(80));
        resultado.setCreditosObligatoriasPlan(Integer.valueOf(334));
        resultado.setCreditosOptativasRequeridasAcreditados(Integer.valueOf(36));
        resultado.setCreditosOptativasRequeridasPlan(Integer.valueOf(48));

        MallaCurricularAlumnoBean mapa = Mockito.mock(MallaCurricularAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        Map<String, Integer> planHeredado = new LinkedHashMap<String, Integer>();
        planHeredado.put("Obligatoria", Integer.valueOf(334));
        planHeredado.put("Optativa", Integer.valueOf(48));
        Map<String, Integer> aprobadosHeredado = new LinkedHashMap<String, Integer>();
        aprobadosHeredado.put("Obligatoria", Integer.valueOf(80));
        aprobadosHeredado.put("Optativa", Integer.valueOf(24));
        asignar(mapa, "creditosPlanPorTipo", planHeredado);
        asignar(mapa, "creditosAprobadosPorTipo", aprobadosHeredado);
        asignar(mapa, "resultadoEvaluacionV2", resultado);

        List<MallaCurricularAlumnoBean.CreditoTipoResumenDTO> resumen = mapa.getResumenCreditosPorTipo();

        assertEquals(resumen.size(), 2);
        assertEquals(resumen.get(0).getEtiqueta(), "Créditos de UD obligatorias");
        assertEquals(resumen.get(0).getAprobados(), 80);
        assertEquals(resumen.get(0).getTotal(), 334);
        assertEquals(resumen.get(1).getEtiqueta(), "Créditos de UD optativas");
        assertEquals(resumen.get(1).getAprobados(), 36);
        assertEquals(resumen.get(1).getTotal(), 48);
        assertEquals(mapa.getCreditosAprobadosTotal(), 116);
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = MallaCurricularAlumnoBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
