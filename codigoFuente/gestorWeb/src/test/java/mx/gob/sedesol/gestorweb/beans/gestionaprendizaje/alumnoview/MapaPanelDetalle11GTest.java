package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.planesyprogramas.FichaDescProgramaDTO;
import mx.gob.sedesol.gestorweb.commons.dto.MallaDiagramaNodoDTO;

/**
 * B1 (AV-02-01, GISTIT03): el panel regresó al texto genérico previo a 11-G.
 * Situación: «Unidad didáctica por cursar y acreditar en próximos periodos.»;
 * Recomendación con el antecedente directo GISTIT02; sin texto de oferta ni
 * "requiere revisión". Una no acreditada ofertada usa la regla de oferta.
 */
public class MapaPanelDetalle11GTest {

    @Test
    public void udPorCursarConAntecedenteConservaSituacionYExplicaElAntecedente() throws Exception {
        MallaCurricularAlumnoBean mapa = mapa();
        FichaDescProgramaDTO antecedente = programa(563, "GISTIT02", "Seminario de titulación 02");
        FichaDescProgramaDTO programa = programa(565, "GISTIT03", "Seminario de titulación 03");
        programa.setProgramaAntecedente(antecedente);
        MallaDiagramaNodoDTO nodoAntecedente = nodo("No inscrita", false);
        Map<Integer, MallaDiagramaNodoDTO> nodos = new HashMap<Integer, MallaDiagramaNodoDTO>();
        nodos.put(Integer.valueOf(563), nodoAntecedente);
        asignar(mapa, "nodosProgramaDetalle", nodos);
        MallaDiagramaNodoDTO nodo = nodo("No inscrita", true);

        // El adaptador V2 ya no sustituye la Situación por motivos de oferta o revisión.
        nodo.setDetalleMotivoPrincipal((String) invocar(mapa, "construirSituacionDetalle", nodo, programa, null));
        DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
        decision.setHabilitada(Boolean.FALSE);
        decision.getMotivos().add(CodigoMotivoCurricularV2.SIN_OFERTA);
        decision.getMotivos().add(CodigoMotivoCurricularV2.SERIACION_DIRECTA);
        decision.getMotivos().add(CodigoMotivoCurricularV2.DATOS_INSUFICIENTES);
        Map<Integer, MallaDiagramaNodoDTO> porId = new HashMap<Integer, MallaDiagramaNodoDTO>();
        porId.put(Integer.valueOf(565), nodo);
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        decisiones.put(Long.valueOf(565L), decision);
        new MallaCurricularV2ResultadoAdapter().aplicar(porId, decisiones, "Regular");

        assertEquals(nodo.getDetalleMotivoPrincipal(), "Unidad didáctica por cursar y acreditar en próximos periodos.");
        assertFalse(nodo.getDetalleMotivoPrincipal().contains("oferta"));
        assertFalse(nodo.getDetalleMotivoPrincipal().contains("requiere revisión"));
        String recomendacion = (String) invocar(mapa, "construirRecomendacionDetalle", nodo, programa, null);
        assertTrue(recomendacion.contains("antecedente GISTIT02 – Seminario de titulación 02"), recomendacion);
    }

    /**
     * Validación en pantalla (AV-02-01): la ficha real del programa trae su antecedente
     * solo con el id (FichaDescProgramaServiceImpl.mapProgramas), y la Recomendación
     * caía en el texto genérico.
     */
    @Test
    public void antecedenteSoloConIdSeResuelveConLaFichaDelPlan() throws Exception {
        for (boolean gestor : new boolean[] { false, true }) {
            MallaCurricularAlumnoBean mapa = mapa();
            asignar(mapa, "vistaGestor", Boolean.valueOf(gestor));
            FichaDescProgramaDTO soloId = new FichaDescProgramaDTO();
            soloId.setIdPrograma(Integer.valueOf(563));
            FichaDescProgramaDTO programa = programa(565, "GISTIT03", "Seminario de titulación 03");
            programa.setProgramaAntecedente(soloId);
            Map<Integer, FichaDescProgramaDTO> fichas = new HashMap<Integer, FichaDescProgramaDTO>();
            fichas.put(Integer.valueOf(563), programa(563, "GISTIT02", "Seminario de titulación 02"));
            fichas.put(Integer.valueOf(565), programa);
            try {
                asignar(mapa, "fichasProgramaDetalle", fichas);
            } catch (NoSuchFieldException sinFichas) {
                // Antes de la corrección el Mapa no conservaba las fichas del plan.
            }
            Map<Integer, MallaDiagramaNodoDTO> nodos = new HashMap<Integer, MallaDiagramaNodoDTO>();
            nodos.put(Integer.valueOf(563), nodo("No inscrita", false));
            asignar(mapa, "nodosProgramaDetalle", nodos);

            String recomendacion = (String) invocar(mapa, "construirRecomendacionDetalle", nodo("No inscrita", true), programa, null);
            assertTrue(recomendacion.startsWith(gestor
                    ? "El estudiante debe acreditar la unidad didáctica antecedente GISTIT02 – Seminario de titulación 02 "
                    : "Acredita la unidad didáctica antecedente GISTIT02 – Seminario de titulación 02 "), recomendacion);
            assertFalse(recomendacion.startsWith("Revisar a detalle") || recomendacion.startsWith("Continúa revisando"));
        }
    }

    @Test
    public void noInscritaYPorCursarCompartenEtiquetaYNoAcreditadaOfertadaUsaReglaDeOferta() throws Exception {
        MallaCurricularAlumnoBean mapa = mapa();
        assertEquals(invocar(mapa, "resolveEstatusPeriodoContextual", nodo("No inscrita", false)), "Por cursar");
        assertEquals(invocar(mapa, "resolveEstatusPeriodoContextual", nodo("No inscrita", true)), "Por cursar");

        UnidadDecisionInscripcionDTO ofertada = new UnidadDecisionInscripcionDTO();
        ofertada.setOfertada(Boolean.TRUE);
        String recomendacion = (String) invocar(mapa, "construirRecomendacionDetalle", nodo("No acreditada", false),
                programa(70, "GIFISICO", "Física"), ofertada);
        assertEquals(recomendacion, "Inclúyela en tu carga de regularización.");
    }

    private MallaCurricularAlumnoBean mapa() throws Exception {
        MallaCurricularAlumnoBean mapa = Mockito.mock(MallaCurricularAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(mapa, "vistaGestor", Boolean.FALSE);
        asignar(mapa, "nodosProgramaDetalle", new HashMap<Integer, MallaDiagramaNodoDTO>());
        asignar(mapa, "decisionesV2PorPrograma", new HashMap<Long, DecisionUnidadCurricularV2DTO>());
        return mapa;
    }

    private MallaDiagramaNodoDTO nodo(String estatus, boolean bloqueada) {
        MallaDiagramaNodoDTO nodo = new MallaDiagramaNodoDTO();
        nodo.setEstatus(estatus);
        nodo.setBloqueada(bloqueada);
        return nodo;
    }

    private FichaDescProgramaDTO programa(int id, String clave, String nombre) {
        FichaDescProgramaDTO programa = new FichaDescProgramaDTO();
        programa.setIdPrograma(Integer.valueOf(id));
        programa.setCvePrograma(clave);
        programa.setNombreTentativo(nombre);
        return programa;
    }

    private Object invocar(MallaCurricularAlumnoBean mapa, String nombre, Object... args) throws Exception {
        for (Method metodo : MallaCurricularAlumnoBean.class.getDeclaredMethods()) {
            if (metodo.getName().equals(nombre) && metodo.getParameterCount() == args.length) {
                metodo.setAccessible(true);
                return metodo.invoke(mapa, args);
            }
        }
        throw new NoSuchMethodException(nombre);
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = MallaCurricularAlumnoBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
