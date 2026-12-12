package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.AsistenteCurricularV2FacadeImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.ContextoEvaluacionCurricularV2AdapterImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.EvaluacionCurricularV2ServiceImpl;

/**
 * Bloque 16, pendiente 1 (Situación académica). Ruta real del bean: contexto del
 * Asistente, fachada V2 con adaptador y motor reales, getters que usa el XHTML.
 * El plan publica cada optativa con un id_programa por bloque; antes la vista
 * mostraba la optativa dos veces (22/67/152 en QA-F) y "obligatorias 0 de 0".
 */
public class SituacionAcademicaIdentidadCurricularTest {

    private static final String VISTA = "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml";

    @Test
    public void anilloResumenGlobalYSimuladorUsanElResultadoV2SinDuplicarBloques() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(bean, "asistenteCurricularV2Facade", fachada());
        asignar(bean, "decisionesV2PorPrograma", new java.util.HashMap<Long, Object>());
        AsistenteInscripcionContextoDTO contexto = contexto();
        // Valores heredados distintos: la vista ya no debe leerlos.
        contexto.setCreditosAcumulados(Integer.valueOf(152));
        contexto.setPorcentajeCreditosCompletados(Double.valueOf(38.97D));
        asignar(bean, "contexto", contexto);

        Method cargar = TablaCurricularAsistidaBean.class.getDeclaredMethod("cargarResultadoEvaluacionV2");
        cargar.setAccessible(true);
        cargar.invoke(bean);

        assertEquals(bean.getUnidadesAcreditadasResumen(), 3, "2 obligatorias + 1 optativa");
        assertEquals(bean.getTotalUnidadesPlanResumen(), 4 + 2);
        assertEquals(bean.getCreditosAcreditadosResumenV2(), 22);
        assertEquals(bean.getCreditosTotalesResumenV2(), 390);
        assertEquals(bean.getUnidadesObligatoriasAcreditadasResumen(), 2);
        assertEquals(bean.getTotalUnidadesObligatoriasPlanResumen(), 4);
        assertEquals(bean.getUnidadesOptativasRequeridasAcreditadasResumen(), 1);
        assertEquals(bean.getUnidadesOptativasAdicionalesAcreditadasResumen(), 0);
        assertEquals(bean.getConteoUdPendientesPanel(), 2);
        assertEquals(bean.getCreditosPendientesDiagnosticoV2(), 390 - 22);
        assertEquals(bean.getPorcentajeCreditosResumenV2(), 22 * 100D / 390, 0.0001D);
    }

    @Test
    public void vistaNoLeeCreditosNiPorcentajeDelContextoHeredado() throws Exception {
        String vista = new String(Files.readAllBytes(Paths.get(VISTA)),
                StandardCharsets.UTF_8);
        assertFalse(vista.contains("contexto.porcentajeCreditosCompletados"));
        assertFalse(vista.contains("contexto.creditosAcumulados"));
        assertFalse(vista.contains("contexto.creditosTotalesPlan"));
        assertTrue(vista.contains("tablaCurricularAsistidaBean.porcentajeCreditosResumenV2"));
    }

    private AsistenteCurricularV2FacadeImpl fachada() throws Exception {
        AsistenteCurricularV2FacadeImpl fachada = new AsistenteCurricularV2FacadeImpl();
        asignarCampo(fachada, AsistenteCurricularV2FacadeImpl.class, "adaptadorEvaluacion",
                new ContextoEvaluacionCurricularV2AdapterImpl());
        asignarCampo(fachada, AsistenteCurricularV2FacadeImpl.class, "evaluadorCurricular",
                new EvaluacionCurricularV2ServiceImpl());
        return fachada;
    }

    private AsistenteInscripcionContextoDTO contexto() {
        List<UnidadDecisionInscripcionDTO> mapa = new ArrayList<UnidadDecisionInscripcionDTO>();
        mapa.add(unidad(1L, "OBLUNO01", "Obligatoria", "Aprobada", 8, 1));
        mapa.add(unidad(2L, "OBLDOS02", "Obligatoria", "Aprobada", 8, 2));
        mapa.add(unidad(3L, "OBLTRE03", "Obligatoria", "Reprobada", 8, 1));
        mapa.add(unidad(4L, "OBLCUA04", "Obligatoria", "No inscrita", 8, 1));
        mapa.add(unidad(10L, "USTAPREN", "Optativa", "Aprobada", 6, 1));
        mapa.add(unidad(11L, "USTAPREN", "Optativa", "Aprobada", 6, 2));
        mapa.add(unidad(20L, "PRINVEST", "Optativa", "Reprobada", 6, 1));
        mapa.add(unidad(21L, "PRINVEST", "Optativa", "Reprobada", 6, 2));
        InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
        persona.setIdPersona(91L);
        persona.setIdPlan(12L);
        InscripcionContextoDTO inscripcion = new InscripcionContextoDTO();
        inscripcion.setInscripcionPersona(persona);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setContextoBase(inscripcion);
        contexto.setPeriodoActivo("2027-1");
        contexto.setCreditosTotalesPlan(Integer.valueOf(390));
        contexto.setUnidades(new ArrayList<UnidadDecisionInscripcionDTO>(mapa));
        contexto.setUnidadesMapaPlan(mapa);
        return contexto;
    }

    private UnidadDecisionInscripcionDTO unidad(Long id, String clave, String tipo, String estatus, int creditos,
            int bloque) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(id);
        unidad.setClave(clave);
        unidad.setNombre("Unidad " + clave);
        unidad.setTipoUd(tipo);
        unidad.setSemestre(Integer.valueOf(1));
        unidad.setBloque(Integer.valueOf(bloque));
        unidad.setCreditos(Integer.valueOf(creditos));
        unidad.setEstatusHistorico(estatus);
        unidad.setOfertada(Boolean.TRUE);
        return unidad;
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        asignarCampo(bean, TablaCurricularAsistidaBean.class, campo, valor);
    }

    private void asignarCampo(Object objetivo, Class<?> tipo, String campo, Object valor) throws Exception {
        Field field = tipo.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(objetivo, valor);
    }
}
