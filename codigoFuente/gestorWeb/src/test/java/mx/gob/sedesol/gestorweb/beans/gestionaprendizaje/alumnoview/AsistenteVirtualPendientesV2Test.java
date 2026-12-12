package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * Validación de 169bb149, punto 3 (Asistente virtual). El contador decía
 * "4 UD pendientes de registro: 0 ofertadas y 4 de semestres previos" en QA-F.
 * Se calcula por clave del plan desde las decisiones V2: 1 reprobada ofertada
 * (BAIDOCUM, B1/B2), 3 reprobadas sin oferta y 4 obligatorias anteriores
 * ofertadas. La causa mostrada sigue la prioridad RN 6.4 > 4.2 e > seriación.
 */
public class AsistenteVirtualPendientesV2Test {

    @Test
    public void pendientesDeRegistroDesdeDecisionesV2PorClave() throws Exception {
        TablaCurricularAsistidaBean bean = bean(false, 4);

        assertEquals(bean.getTextoPendientesRegistroDiagnosticoV2(),
                "8 UD pendientes de registro: 5 ofertadas en este periodo (1 reprobada y 4 obligatorias de semestres"
                        + " anteriores) y 3 sin oferta.");
        assertEquals(bean.getNotaCreditosPendientesDiagnosticoV2(),
                "Te faltan 274 créditos requeridos para concluir tu programa educativo.");
    }

    @Test
    public void causaPrincipalSigueLaPrioridadNormativaYGestorEnTerceraPersona() throws Exception {
        assertEquals(bean(false, 4).getMensajeRestriccionDiagnosticoV2(),
                "Tienes 4 o más unidades reprobadas. En este periodo solo puedes inscribir unidades para regularizarte:"
                        + " reprobadas, pendientes por baja y obligatorias de semestres anteriores");
        TablaCurricularAsistidaBean gestor = bean(true, 4);
        assertEquals(gestor.getMensajeRestriccionDiagnosticoV2(),
                "El estudiante tiene 4 o más unidades reprobadas. En este periodo solo puede inscribir unidades para"
                        + " regularizarse: reprobadas, pendientes por baja y obligatorias de semestres anteriores");
        assertEquals(gestor.getNotaCreditosPendientesDiagnosticoV2(),
                "Al estudiante le faltan 274 créditos requeridos para concluir su programa educativo.");
        assertEquals(bean(false, 2).getMensajeRestriccionDiagnosticoV2(),
                "Antes de inscribir UD nuevas, debes incluir las obligatorias pendientes de semestres anteriores");
    }

    @Test
    public void narrativaGestorNoConservaImperativosDeSegundaPersona() throws Exception {
        TablaCurricularAsistidaBean gestor = bean(true, 1);
        java.lang.reflect.Method adaptar = TablaCurricularAsistidaBean.class.getDeclaredMethod("adaptarNarrativaGestor", String.class);
        adaptar.setAccessible(true);
        String texto = TablaCurricularAsistidaBean.construirResumenFactoresAtencionInscripcion(1, "BAIDOCUM", "2027-1");

        assertEquals(adaptar.invoke(gestor, texto),
                "El estudiante tiene 1 unidad didáctica reprobada pendiente de regularizar (BAIDOCUM). Se sugiere incluirla"
                        + " en la siguiente inscripción del estudiante 2027-1 cuando tenga oferta.");
    }

    @Test
    public void omiteLasPartesEnCero() throws Exception {
        TablaCurricularAsistidaBean bean = bean(false, 4);
        AsistenteInscripcionContextoDTO contexto = (AsistenteInscripcionContextoDTO) leer(bean, "contexto");
        List<UnidadDecisionInscripcionDTO> soloOfertadas = new ArrayList<UnidadDecisionInscripcionDTO>();
        List<UnidadDecisionInscripcionDTO> soloSinOferta = new ArrayList<UnidadDecisionInscripcionDTO>();
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidadesMapaPlan()) {
            if (Boolean.TRUE.equals(unidad.getOfertada())) soloOfertadas.add(unidad); else soloSinOferta.add(unidad);
        }
        contexto.setUnidadesMapaPlan(soloOfertadas);
        assertEquals(bean.getTextoPendientesRegistroDiagnosticoV2(),
                "5 UD pendientes de registro: 5 ofertadas en este periodo (1 reprobada y 4 obligatorias de semestres anteriores).");
        contexto.setUnidadesMapaPlan(soloSinOferta);
        assertEquals(bean.getTextoPendientesRegistroDiagnosticoV2(), "3 UD pendientes de registro: todas sin oferta en este periodo.");
    }

    private Object leer(Object bean, String campo) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        return field.get(bean);
    }

    private TablaCurricularAsistidaBean bean(boolean vistaGestor, int adeudos) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setAdeudosVigentes(Integer.valueOf(adeudos));
        resultado.setSemestreReferencia(Integer.valueOf(5));
        resultado.setCreditosAcreditados(Integer.valueOf(116));
        resultado.setCreditosTotalesPlan(Integer.valueOf(390));
        List<UnidadDecisionInscripcionDTO> mapa = new ArrayList<UnidadDecisionInscripcionDTO>();
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        agregar(mapa, decisiones, 156L, "BAIDOCUM", "Optativa", 3, "NO_ACREDITADA", true, true);
        agregar(mapa, decisiones, 418L, "BAIDOCUM", "Optativa", 3, "NO_INSCRITA", true, true);
        agregar(mapa, decisiones, 172L, "CFCRVPUB", "Obligatoria", 4, "NO_ACREDITADA", false, true);
        agregar(mapa, decisiones, 173L, "CFDEPUBL", "Obligatoria", 4, "NO_ACREDITADA", false, true);
        agregar(mapa, decisiones, 197L, "PECRITIC", "Optativa", 4, "NO_ACREDITADA", false, true);
        agregar(mapa, decisiones, 492L, "PECRITIC", "Optativa", 4, "NO_INSCRITA", false, true);
        String[] anteriores = { "CFPLLPEI", "CFSINPDE", "CFESMPCI", "CFGEGUBE" };
        for (int i = 0; i < anteriores.length; i++)
            agregar(mapa, decisiones, 131L + i, anteriores[i], "Obligatoria", 3, "NO_INSCRITA", true, false);
        agregar(mapa, decisiones, 217L, "CFPRESUP", "Obligatoria", 5, "NO_INSCRITA", true, false);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setUnidadesMapaPlan(mapa);
        asignar(bean, "contexto", contexto);
        asignar(bean, "resultadoEvaluacionV2", resultado);
        asignar(bean, "decisionesV2PorPrograma", decisiones);
        asignar(bean, "vistaGestor", Boolean.valueOf(vistaGestor));
        asignar(bean, "semestres", new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
        return bean;
    }

    private void agregar(List<UnidadDecisionInscripcionDTO> mapa, Map<Long, DecisionUnidadCurricularV2DTO> decisiones,
            long id, String clave, String tipo, int semestre, String estatus, boolean ofertada, boolean adeudo) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(Long.valueOf(id));
        unidad.setClave(clave);
        unidad.setTipoUd(tipo);
        unidad.setSemestre(Integer.valueOf(semestre));
        unidad.setEstatusHistorico(estatus);
        unidad.setOfertada(Boolean.valueOf(ofertada));
        mapa.add(unidad);
        DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
        decision.setIdPrograma(Long.valueOf(id));
        decision.setClave(clave);
        if (adeudo) decision.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
        decisiones.put(Long.valueOf(id), decision);
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
