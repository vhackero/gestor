package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mockito.Mockito;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * Asistente virtual, vista gestor: Mensaje sugerido (dirigido al estudiante,
 * segunda persona), Paquete de evidencia y Regla aplicada se construyen por
 * estudiante desde las decisiones V2 del periodo. Tres perfiles sintéticos con
 * la forma de QA-F (RN 6.4), REG-06-02 (un adeudo, sin 6.4) y un regular.
 * Ningún texto debe contener claves de otro perfil.
 */
public class AsistenteVirtualGestorPerfilesTest {

    private static final List<String> CLAVES_6_4 = Arrays.asList("BAIDOCUM", "CFCRVPUB", "CFDEPUBL", "PECRITIC",
            "CFPLLPEI", "CFSINPDE", "CFESMPCI", "CFGEGUBE");
    private static final List<String> CLAVES_UN_ADEUDO = Arrays.asList("PRINVEST", "DEDEPFAM", "DESOCIOL", "DEDEFBAN",
            "DEECONOM");
    private static final List<String> CLAVES_REGULAR = Arrays.asList("GIANDSIN", "GIFISICO", "GIELELEC");

    @DataProvider(name = "perfiles")
    public Object[][] perfiles() {
        return new Object[][] {
                { "RN64",
                        "Apreciable estudiante: tienes 4 unidades didácticas reprobadas, por lo que en 2027-1 solo puedes"
                                + " inscribir unidades para regularizarte. Te sugerimos inscribir BAIDOCUM (reprobada, con oferta"
                                + " en este periodo) y las obligatorias de semestres anteriores CFPLLPEI, CFSINPDE, CFESMPCI y"
                                + " CFGEGUBE, sin exceder 6 UD. CFCRVPUB, CFDEPUBL y PECRITIC no tienen oferta en este periodo;"
                                + " inscríbelas en cuanto se oferten.",
                        "UD prioritarias: 4 (BAIDOCUM, CFCRVPUB, CFDEPUBL, PECRITIC). UD de regularización con oferta: 5"
                                + " (BAIDOCUM, CFPLLPEI, CFSINPDE, CFESMPCI, CFGEGUBE)",
                        "RN 6.4: con 4 o más UD reprobadas, el estudiante solo puede inscribir UD de regularización"
                                + " (reprobadas, pendientes por baja y obligatorias de semestres anteriores). RN 4.2 e: las"
                                + " obligatorias anteriores nunca inscritas van antes que cualquier UD nueva. Carga máxima: 6 UD"
                                + " (RN 4.2). La preselección propone BAIDOCUM y 4 obligatorias de 3.er semestre; el estudiante"
                                + " puede ajustarla dentro de estas restricciones. No se detectan bloqueos por seriación." },
                { "UN_ADEUDO",
                        "Apreciable estudiante: tienes 1 unidad didáctica pendiente de regularizar. Te sugerimos inscribir"
                                + " PRINVEST (reprobada, con oferta en este periodo) y, después, DEDEPFAM, DESOCIOL, DEDEFBAN y"
                                + " DEECONOM, sin exceder 6 UD.",
                        "UD prioritarias: 1 (PRINVEST). UD de regularización con oferta: 1 (PRINVEST)",
                        "RN 6.3: las UD reprobadas con oferta se preseleccionan y se inscriben con prioridad. Carga máxima:"
                                + " 6 UD (RN 4.2). La preselección propone PRINVEST y 4 UD nuevas de 3.er semestre; el estudiante"
                                + " puede ajustarla dentro de estas restricciones. No se detectan bloqueos por seriación." },
                { "REGULAR", null, "UD prioritarias: 0",
                        "Carga máxima: 8 UD (RN 4.2). La preselección propone 3 UD nuevas de 1.er semestre; el estudiante"
                                + " puede ajustarla dentro de estas restricciones. No se detectan bloqueos por seriación." } };
    }

    @Test(dataProvider = "perfiles")
    public void textosGestorSeConstruyenConLosDatosDelEstudiante(String perfil, String mensaje, String evidencia,
            String regla) throws Exception {
        TablaCurricularAsistidaBean bean = bean(perfil);

        assertEquals(bean.construirMensajeSugeridoV2(), mensaje);
        assertEquals(invocar(bean, "describirUdPrioritariasEvidencia"), evidencia);
        assertEquals(bean.construirReglaAplicadaV2(), regla);
        // Paquete de evidencia: la misma regla dominante que la pestaña Regla aplicada, sin códigos técnicos.
        assertEquals(bean.getReglaAplicadaPanelGestor(), regla.substring(0, regla.indexOf(". ") + 1));
        assertFalse(bean.getReglaAplicadaPanelGestor().contains("criterio="));
        assertEquals(bean.getResumenUdPrioritariasEvidenciaGestor(), evidencia + ".");
        if (mensaje == null) assertNull(bean.construirMensajeSugeridoV2());

        List<String> ajenas = new ArrayList<String>();
        if (!"RN64".equals(perfil)) ajenas.addAll(CLAVES_6_4);
        if (!"UN_ADEUDO".equals(perfil)) ajenas.addAll(CLAVES_UN_ADEUDO);
        if (!"REGULAR".equals(perfil)) ajenas.addAll(CLAVES_REGULAR);
        String todo = String.valueOf(mensaje) + evidencia + regla + bean.getVinetasMensajeSugeridoGestor();
        for (String clave : ajenas) assertFalse(todo.contains(clave), perfil + " contiene " + clave);
        assertFalse(regla.contains("puedes"), "Regla aplicada en gestor sin segunda persona");
        assertFalse(String.valueOf(bean.getVinetasMensajeSugeridoGestor()).contains("Concluye"),
                "Sin UD en curso no se sugiere concluirlas");
    }

    private TablaCurricularAsistidaBean bean(String perfil) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        List<UnidadDecisionInscripcionDTO> mapa = new ArrayList<UnidadDecisionInscripcionDTO>();
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas = new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>();
        int carga = 6;
        if ("RN64".equals(perfil)) {
            resultado.setAdeudosVigentes(4);
            resultado.setSemestreReferencia(5);
            ud(mapa, decisiones, filas, resultado, 156, "BAIDOCUM", "Optativa", 3, "NO_ACREDITADA", true, true, 1);
            ud(mapa, decisiones, filas, resultado, 418, "BAIDOCUM", "Optativa", 3, "NO_INSCRITA", true, true, null);
            ud(mapa, decisiones, filas, resultado, 172, "CFCRVPUB", "Obligatoria", 4, "NO_ACREDITADA", false, true, null);
            ud(mapa, decisiones, filas, resultado, 173, "CFDEPUBL", "Obligatoria", 4, "NO_ACREDITADA", false, true, null);
            ud(mapa, decisiones, filas, resultado, 197, "PECRITIC", "Optativa", 4, "NO_ACREDITADA", false, true, null);
            ud(mapa, decisiones, filas, resultado, 492, "PECRITIC", "Optativa", 4, "NO_INSCRITA", false, true, null);
            String[] anteriores = { "CFPLLPEI", "CFSINPDE", "CFESMPCI", "CFGEGUBE" };
            for (int i = 0; i < anteriores.length; i++)
                ud(mapa, decisiones, filas, resultado, 131 + i, anteriores[i], "Obligatoria", 3, "NO_INSCRITA", true, false, 2 + i);
        } else if ("UN_ADEUDO".equals(perfil)) {
            resultado.setAdeudosVigentes(1);
            resultado.setSemestreReferencia(3);
            ud(mapa, decisiones, filas, resultado, 70, "PRINVEST", "Optativa", 1, "NO_ACREDITADA", true, true, 1);
            String[] nuevas = { "DEDEPFAM", "DESOCIOL", "DEDEFBAN", "DEECONOM" };
            for (int i = 0; i < nuevas.length; i++)
                ud(mapa, decisiones, filas, resultado, 300 + i, nuevas[i], "Obligatoria", 3, "NO_INSCRITA", true, false, 2 + i);
        } else {
            carga = 8;
            resultado.setAdeudosVigentes(0);
            resultado.setSemestreReferencia(1);
            String[] nuevas = { "GIANDSIN", "GIFISICO", "GIELELEC" };
            for (int i = 0; i < nuevas.length; i++)
                ud(mapa, decisiones, filas, resultado, 400 + i, nuevas[i], "Obligatoria", 1, "NO_INSCRITA", true, false, 1 + i);
        }
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setUnidadesMapaPlan(mapa);
        contexto.setPeriodoActivo("2027-1");
        contexto.setCargaMaxima(Integer.valueOf(carga));
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(filas);
        asignar(bean, "contexto", contexto);
        asignar(bean, "resultadoEvaluacionV2", resultado);
        asignar(bean, "decisionesV2PorPrograma", decisiones);
        asignar(bean, "semestres", Arrays.asList(semestre));
        asignar(bean, "vistaGestor", Boolean.TRUE);
        return bean;
    }

    private void ud(List<UnidadDecisionInscripcionDTO> mapa, Map<Long, DecisionUnidadCurricularV2DTO> decisiones,
            List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas, ResultadoEvaluacionCurricularV2DTO resultado,
            long id, String clave, String tipo, int semestre, String estatus, boolean ofertada, boolean adeudo,
            Integer ordenPreseleccion) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(Long.valueOf(id));
        unidad.setClave(clave);
        unidad.setTipoUd(tipo);
        unidad.setSemestre(Integer.valueOf(semestre));
        unidad.setEstatusHistorico(estatus);
        unidad.setOfertada(Boolean.valueOf(ofertada));
        unidad.setOrdenPreseleccion(ordenPreseleccion);
        unidad.setPreseleccionada(Boolean.valueOf(ordenPreseleccion != null));
        mapa.add(unidad);
        DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
        decision.setIdPrograma(Long.valueOf(id));
        decision.setClave(clave);
        decision.setPrioritaria(Boolean.valueOf(adeudo));
        if (adeudo) decision.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
        decisiones.put(Long.valueOf(id), decision);
        resultado.getDecisiones().add(decision);
        if (ofertada) {
            TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
            fila.setUdId(Long.valueOf(id));
            fila.setClave(clave);
            fila.setSemestre(Integer.valueOf(semestre));
            fila.setOfertada(Boolean.TRUE);
            fila.setPreseleccionada(Boolean.valueOf(ordenPreseleccion != null));
            filas.add(fila);
        }
    }

    private Object invocar(Object bean, String metodo) throws Exception {
        Method m = TablaCurricularAsistidaBean.class.getDeclaredMethod(metodo);
        m.setAccessible(true);
        return m.invoke(bean);
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
