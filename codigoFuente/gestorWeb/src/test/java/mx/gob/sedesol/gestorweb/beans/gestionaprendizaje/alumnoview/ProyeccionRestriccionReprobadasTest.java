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

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * Bloque 16, pendiente 3. La restricción de cada alternativa contaba todas las
 * filas "Regularizar" como reprobadas ("5 de 4"). Cuenta solo las reprobadas
 * presentes y menciona aparte las obligatorias de semestres anteriores.
 */
public class ProyeccionRestriccionReprobadasTest {

    @Test
    public void cuentaSoloReprobadasPresentesYMencionaAparteLasObligatoriasAnteriores() throws Exception {
        TablaCurricularAsistidaBean bean = bean(false);
        EscenarioCargaDTO escenario = new EscenarioCargaDTO();
        escenario.setTipoEscenario("MAXIMO");
        escenario.setUnidadesIds(Arrays.asList(1L, 2L, 3L, 4L, 5L));

        assertEquals(bean.getRestriccionProyeccion(escenario),
                "Restricción: solo puedes inscribir UD para regularizar; 1 UD de 4 UD reprobadas está disponible"
                        + " en el periodo objetivo. Además, la alternativa incluye 4 UD obligatorias de semestres anteriores.");
    }

    @Test
    public void alternativaReducidaSinReprobadaNoLaCuentaYGestorEnTerceraPersona() throws Exception {
        TablaCurricularAsistidaBean bean = bean(true);
        EscenarioCargaDTO escenario = new EscenarioCargaDTO();
        escenario.setTipoEscenario("MINIMO");
        escenario.setUnidadesIds(Arrays.asList(2L, 3L, 4L));

        assertEquals(bean.getRestriccionProyeccion(escenario),
                "Restricción: el estudiante solo puede inscribir UD para regularizar; 0 UD de 4 UD reprobadas están disponibles"
                        + " en el periodo objetivo. Además, la alternativa incluye 3 UD obligatorias de semestres anteriores.");
    }

    private TablaCurricularAsistidaBean bean(boolean vistaGestor) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setAdeudosVigentes(Integer.valueOf(4));
        asignar(bean, "resultadoEvaluacionV2", resultado);
        asignar(bean, "vistaGestor", Boolean.valueOf(vistaGestor));
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas = new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>();
        filas.add(fila(1L, "BAIDOCUM", "REPROBADA", 1));
        String[] anteriores = { "CFPLLPEI", "CFSINPDE", "CFESMPCI", "CFGEGUBE" };
        for (int i = 0; i < anteriores.length; i++) {
            long id = i + 2L;
            filas.add(fila(id, anteriores[i], "NO_INSCRITA", i < 2 ? 1 : 2));
            DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
            decision.setIdPrograma(Long.valueOf(id));
            decision.getMotivos().add(CodigoMotivoCurricularV2.RUTA_REGULARIZACION_NUNCA_INSCRITA);
            decisiones.put(Long.valueOf(id), decision);
        }
        asignar(bean, "decisionesV2PorPrograma", decisiones);
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(filas);
        asignar(bean, "semestres", Arrays.asList(semestre));
        return bean;
    }

    private TablaCurricularAsistidaBean.FilaAsistidaDTO fila(long id, String clave, String estatus, int bloque) {
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
        fila.setUdId(Long.valueOf(id));
        fila.setClave(clave);
        fila.setTipo("Obligatoria");
        fila.setEstatusHistorico(estatus);
        fila.setBloque(Integer.valueOf(bloque));
        fila.setCreditos(Integer.valueOf(8));
        return fila;
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
