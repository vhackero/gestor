package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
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
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.SupuestoAvanceCondicionadoV2DTO;

/**
 * Proyección con RN 6.1 (misma regla que el Simulador): una alternativa con UD de
 * 5.º en avance condicionado incluye primero las pendientes ofertadas y no excede
 * la carga; si no caben, se retiran UD de 5.º. Perfiles con la forma de AV-03-02
 * (pendientes DEDEPFAM y BAIDOCUM) y de REG-06-02 (PRINVEST y 4 de 3.º).
 */
public class ProyeccionRn61Test {

    @Test
    public void av0302ConservaQuintoCuandoCabeConLasPendientes() throws Exception {
        TablaCurricularAsistidaBean bean = bean(new String[][] { { "DEDEPFAM", "3", "611" }, { "BAIDOCUM", "3", "REP" } });
        EscenarioCargaDTO maximo = escenario("MAXIMO", 1L, 2L, 50L, 51L, 52L, 53L);
        asignarEscenarios(bean, maximo);
        bean.ajustarProyeccionRn61();
        assertEquals(maximo.getUnidadesIds(), Arrays.asList(1L, 2L, 50L, 51L, 52L, 53L));
        assertTrue(bean.getCondicionRn61Proyeccion(maximo).startsWith("Avance condicionado posible por"));
    }

    @Test
    public void reg0602AgregaPendientesYRetiraQuintoQueNoCabe() throws Exception {
        TablaCurricularAsistidaBean bean = bean(new String[][] { { "PRINVEST", "1", "REP" }, { "DEDEPFAM", "3", "611" },
                { "DESOCIOL", "3", "611" }, { "DEDEFBAN", "3", "611" }, { "DEECONOM", "3", "611" } });
        EscenarioCargaDTO balanceado = escenario("BALANCEADO", 1L, 50L, 51L);
        EscenarioCargaDTO lleno = escenario("MAXIMO", 1L, 2L, 3L, 4L, 5L, 50L, 51L, 52L);
        asignarEscenarios(bean, balanceado, lleno);
        bean.ajustarProyeccionRn61();
        assertEquals(balanceado.getUnidadesIds(), Arrays.asList(1L, 2L, 3L, 4L, 5L, 50L));
        assertTrue(bean.getCondicionRn61Proyeccion(balanceado).endsWith("Se retiraron 1 UD de 5.º para no exceder 6 UD."));
        assertEquals(lleno.getUnidadesIds(), Arrays.asList(1L, 2L, 3L, 4L, 5L, 50L));
    }

    @Test
    public void sinLugarLaAlternativaNoLlevaQuinto() throws Exception {
        TablaCurricularAsistidaBean bean = bean(new String[][] { { "P1", "1", "REP" }, { "P2", "2", "611" },
                { "P3", "3", "611" }, { "P4", "3", "611" }, { "P5", "4", "611" }, { "P6", "4", "611" } });
        EscenarioCargaDTO alternativa = escenario("MAXIMO", 1L, 50L, 51L);
        asignarEscenarios(bean, alternativa);
        bean.ajustarProyeccionRn61();
        assertEquals(alternativa.getUnidadesIds(), Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L));
        assertTrue(bean.getCondicionRn61Proyeccion(alternativa).contains("esta alternativa no incluye UD de 5.º"));
    }

    private TablaCurricularAsistidaBean bean(String[][] pendientes) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setAdeudosVigentes(Integer.valueOf(1));
        resultado.setSemestreReferencia(Integer.valueOf(5));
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
        long id = 1L;
        for (String[] p : pendientes) {
            UnidadDecisionInscripcionDTO u = unidad(id, p[0], Integer.parseInt(p[1]), "REP".equals(p[2]) ? "NO_ACREDITADA" : "NO_INSCRITA");
            u.setOrdenPreseleccion(Integer.valueOf((int) id));
            unidades.add(u);
            DecisionUnidadCurricularV2DTO d = new DecisionUnidadCurricularV2DTO();
            d.setIdPrograma(Long.valueOf(id));
            d.setClave(p[0]);
            if ("REP".equals(p[2])) d.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
            else control.getObligatoriasPendientesRn611().add(Long.valueOf(id));
            decisiones.put(Long.valueOf(id), d);
            id++;
        }
        for (int i = 0; i < 4; i++) unidades.add(unidad(50L + i, "QUINTO" + i, 5, "NO_INSCRITA"));
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setUnidades(unidades);
        contexto.setCargaMaxima(Integer.valueOf(6));
        asignar(bean, "contexto", contexto);
        asignar(bean, "resultadoEvaluacionV2", resultado);
        asignar(bean, "decisionesV2PorPrograma", decisiones);
        asignar(bean, "semestres", new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
        asignar(bean, "condicionesRn61Proyeccion", new HashMap<String, String>());
        return bean;
    }

    private void asignarEscenarios(TablaCurricularAsistidaBean bean, EscenarioCargaDTO... escenarios) throws Exception {
        AsistenteInscripcionContextoDTO contexto = (AsistenteInscripcionContextoDTO) leer(bean, "contexto");
        contexto.setEscenarios(new ArrayList<EscenarioCargaDTO>(Arrays.asList(escenarios)));
    }

    private EscenarioCargaDTO escenario(String tipo, Long... ids) {
        EscenarioCargaDTO escenario = new EscenarioCargaDTO();
        escenario.setTipoEscenario(tipo);
        escenario.setUnidadesIds(new ArrayList<Long>(Arrays.asList(ids)));
        return escenario;
    }

    private UnidadDecisionInscripcionDTO unidad(long id, String clave, int semestre, String estatus) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(Long.valueOf(id));
        unidad.setClave(clave);
        unidad.setSemestre(Integer.valueOf(semestre));
        unidad.setBloque(Integer.valueOf(1));
        unidad.setEstatusHistorico(estatus);
        unidad.setOfertada(Boolean.TRUE);
        unidad.setTipoUd("Obligatoria");
        return unidad;
    }

    private Object leer(Object bean, String campo) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        return field.get(bean);
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
