package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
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
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.SupuestoAvanceCondicionadoV2DTO;

/**
 * RN 6.1 en la consulta (Situación, Simulador y Regla aplicada), construida con
 * los datos del Control de Avance Anual V2. Perfil con la forma de REG-06-02:
 * PRINVEST reprobada ofertada, 4 obligatorias de 3.º ofertadas pendientes, 4 de
 * 4.º sin oferta (6.1.4) y 6 de 5.º ofertadas; carga máxima 6.
 */
public class ControlAvanceRn61ConsultaTest {

    @Test
    public void avanceCondicionadoMuestraCondicionEnSituacionSimuladorYReglaAplicada() throws Exception {
        TablaCurricularAsistidaBean gestor = bean(true, "CONDICIONADO");
        String condicion = "Avance condicionado posible por concurrencia de supuestos (RN 6.1.3), sujeto a: incluir PRINVEST,"
                + " DEDEPFAM, DESOCIOL, DEDEFBAN y DEECONOM, no exceder 6 UD y tener acreditados los prerrequisitos de cada UD de 5.º.";
        assertEquals(gestor.getTextoCondicionRn61(), condicion);
        assertEquals(gestor.reglaDominanteV2(), "RN 6.1: avance condicionado por concurrencia de supuestos (RN 6.1.3). El"
                + " estudiante puede inscribir UD de 5.º si incluye primero sus pendientes ofertadas (PRINVEST, DEDEPFAM,"
                + " DESOCIOL, DEDEFBAN y DEECONOM), no excede 6 UD y tiene acreditados los prerrequisitos de cada UD de 5.º.");

        gestor.aplicarCondicionRn61Simulador();
        TablaCurricularAsistidaBean.FilaAsistidaDTO quinto = fila(gestor, "DEDEAUTO");
        assertEquals(gestor.getEstatusPeriodoVisible(quinto), "Condicionada (RN 6.1)");
        assertFalse(Boolean.TRUE.equals(quinto.getPreseleccionada()));
        assertEquals(quinto.getMotivoPrincipal(), condicion);
        assertTrue(bean(false, "CONDICIONADO").reglaDominanteV2().contains("Puedes inscribir UD de 5.º si incluyes primero tus pendientes"));
    }

    @Test
    public void accesoOrdinarioYNoProcedentePorRn64() throws Exception {
        TablaCurricularAsistidaBean ordinario = bean(true, "ORDINARIO");
        assertNull(ordinario.getTextoCondicionRn61());
        assertTrue(ordinario.construirReglaAplicadaV2().contains("RN 6.1: obligatorias de 1.º a 4.º acreditadas; acceso ordinario a 5.º."));
        TablaCurricularAsistidaBean rn64 = bean(true, "RN64");
        assertTrue(rn64.construirReglaAplicadaV2().contains("RN 6.1 no procede: aplica la RN 6.4."));
    }

    private TablaCurricularAsistidaBean bean(boolean vistaGestor, String perfil) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setAdeudosVigentes(Integer.valueOf("RN64".equals(perfil) ? 4 : 1));
        resultado.setSemestreReferencia(Integer.valueOf(3));
        EvaluacionCargaAcademicaV2DTO control = new EvaluacionCargaAcademicaV2DTO();
        control.setAplicaCtr01(Boolean.TRUE);
        control.setAccesoOrdinarioQuinto(Boolean.valueOf("ORDINARIO".equals(perfil)));
        control.setAplicaRn64(Boolean.valueOf("RN64".equals(perfil)));
        control.setRequiereEvaluacionAvanceCondicionado(Boolean.valueOf("CONDICIONADO".equals(perfil)));
        for (String causa : new String[] { "RN_5_1_REUTILIZADO", "NO_OFERTADA_EN_PERIODO" }) {
            SupuestoAvanceCondicionadoV2DTO supuesto = new SupuestoAvanceCondicionadoV2DTO();
            supuesto.setCausa(causa);
            control.getSupuestosAvanceTipificados().add(supuesto);
        }
        resultado.setEvaluacionCargaAcademica(control);
        List<UnidadDecisionInscripcionDTO> mapa = new ArrayList<UnidadDecisionInscripcionDTO>();
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas = new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>();
        ud(mapa, decisiones, filas, 70L, "PRINVEST", "Optativa", 1, true, true, 1);
        String[] tercero = { "DEDEPFAM", "DESOCIOL", "DEDEFBAN", "DEECONOM" };
        for (int i = 0; i < tercero.length; i++) {
            ud(mapa, decisiones, filas, 300L + i, tercero[i], "Obligatoria", 3, true, false, 2 + i);
            control.getObligatoriasPendientesRn611().add(Long.valueOf(300L + i));
        }
        String[] cuarto = { "DEANCMEX", "DEBADIPU", "DEDECOBL", "DETEDTRS" };
        for (int i = 0; i < cuarto.length; i++) {
            ud(mapa, decisiones, filas, 400L + i, cuarto[i], "Obligatoria", 4, false, false, null);
            control.getObligatoriasPendientesRn611().add(Long.valueOf(400L + i));
        }
        String[] quinto = { "DEDEAUTO", "DEMEARCO", "DEPRINDU", "DEETPELI", "DEINMPDH", "DESIPAOR" };
        for (int i = 0; i < quinto.length; i++) {
            ud(mapa, decisiones, filas, 500L + i, quinto[i], "Obligatoria", 5, true, false, null);
            control.getDecisionesPorUdQuintoRn61().add((500L + i) + ":REQUIERE_REVISION");
        }
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setUnidadesMapaPlan(mapa);
        contexto.setCargaMaxima(Integer.valueOf(6));
        contexto.setPeriodoActivo("2027-1");
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(filas);
        asignar(bean, "contexto", contexto);
        asignar(bean, "resultadoEvaluacionV2", resultado);
        asignar(bean, "decisionesV2PorPrograma", decisiones);
        asignar(bean, "semestres", Arrays.asList(semestre));
        asignar(bean, "vistaGestor", Boolean.valueOf(vistaGestor));
        return bean;
    }

    private void ud(List<UnidadDecisionInscripcionDTO> mapa, Map<Long, DecisionUnidadCurricularV2DTO> decisiones,
            List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas, long id, String clave, String tipo, int semestre,
            boolean ofertada, boolean adeudo, Integer orden) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(Long.valueOf(id));
        unidad.setClave(clave);
        unidad.setTipoUd(tipo);
        unidad.setSemestre(Integer.valueOf(semestre));
        unidad.setEstatusHistorico(adeudo ? "NO_ACREDITADA" : "NO_INSCRITA");
        unidad.setOfertada(Boolean.valueOf(ofertada));
        unidad.setOrdenPreseleccion(orden);
        mapa.add(unidad);
        DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
        decision.setIdPrograma(Long.valueOf(id));
        decision.setClave(clave);
        if (adeudo) decision.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
        decisiones.put(Long.valueOf(id), decision);
        if (ofertada) {
            TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
            fila.setUdId(Long.valueOf(id));
            fila.setClave(clave);
            fila.setSemestre(Integer.valueOf(semestre));
            fila.setOfertada(Boolean.TRUE);
            fila.setEstatusHistorico(unidad.getEstatusHistorico());
            fila.setEstatusPeriodo("RECOMENDADA");
            fila.setPreseleccionada(Boolean.valueOf(orden != null));
            filas.add(fila);
        }
    }

    @SuppressWarnings("unchecked")
    private TablaCurricularAsistidaBean.FilaAsistidaDTO fila(TablaCurricularAsistidaBean bean, String clave) throws Exception {
        Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("semestres");
        campo.setAccessible(true);
        for (TablaCurricularAsistidaBean.FilaAsistidaDTO fila
                : ((List<TablaCurricularAsistidaBean.SemestreAsistidoDTO>) campo.get(bean)).get(0).getFilas())
            if (clave.equals(fila.getClave())) return fila;
        throw new AssertionError(clave);
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
