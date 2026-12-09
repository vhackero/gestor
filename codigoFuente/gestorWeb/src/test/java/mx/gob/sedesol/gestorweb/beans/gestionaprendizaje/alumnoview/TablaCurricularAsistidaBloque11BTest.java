package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;

/** Cobertura funcional de la entrega 11-B en la ruta de presentación del Simulador. */
public class TablaCurricularAsistidaBloque11BTest {

    @Test
    public void tablaDelSimuladorExcluyePendienteSinOfertaPeroConservaQuintoOfertadoBloqueado() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setPeriodoActivo("2026-2");
        contexto.setInscripcionVigente(Boolean.TRUE);
        contexto.setEstadoOperativoSimulador("CURSAMIENTO_PROYECCION");
        bean.setContexto(contexto);

        UnidadDecisionInscripcionDTO pendienteSinOferta = unidad(1L, "OB-33", 3, false, "NO_ACREDITADA");
        pendienteSinOferta.setPrioritaria(Boolean.TRUE);
        UnidadDecisionInscripcionDTO quintoBloqueado = unidad(2L, "OB-51", 5, true, "NO_INSCRITA");
        quintoBloqueado.setBloqueada(Boolean.TRUE);
        UnidadDecisionInscripcionDTO aprobada = unidad(3L, "OB-41", 4, true, "ACREDITADA");

        List<UnidadDecisionInscripcionDTO> visibles = invocarFiltro(bean,
                Arrays.asList(pendienteSinOferta, quintoBloqueado, aprobada));
        assertEquals(visibles.size(), 1);
        assertEquals(visibles.get(0).getClave(), "OB-51");

        contexto.getUnidades().add(pendienteSinOferta);
        assertEquals(bean.getConteoPendientesSinOfertaSimulador(), 1);
        assertTrue(bean.isMostrarAvisoPendientesSinOfertaSimulador());
        assertEquals(bean.getAvisoPendientesSinOfertaSimulador(),
                "Tienes 1 UD pendiente sin oferta en 2027-1; puedes consultarlas en UD prioritarias.");
    }

    @Test
    public void rutaRealDelSimuladorNoPresentaNiRecomiendaPrioritariasSinOferta() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setPeriodoActivo("2027-1");
        contexto.setInscripcionVigente(Boolean.FALSE);

        UnidadDecisionInscripcionDTO ehaSinOferta = unidad(11L, "EHA", 3, false, "NO_ACREDITADA");
        ehaSinOferta.setPrioritaria(Boolean.TRUE);
        ehaSinOferta.setRecomendada(Boolean.TRUE);
        UnidadDecisionInscripcionDTO emvcSinOferta = unidad(12L, "EMVC", 3, false, "NO_ACREDITADA");
        emvcSinOferta.setPrioritaria(Boolean.TRUE);
        emvcSinOferta.setRecomendada(Boolean.TRUE);
        UnidadDecisionInscripcionDTO disponible = unidad(13L, "UD-OFERTADA", 5, true, "NO_INSCRITA");
        disponible.setRecomendada(Boolean.TRUE);
        contexto.setUnidades(Arrays.asList(ehaSinOferta, emvcSinOferta, disponible));
        bean.setContexto(contexto);
        inicializarModelo(bean);

        Method construir = TablaCurricularAsistidaBean.class.getDeclaredMethod("construirSemestres");
        construir.setAccessible(true);
        construir.invoke(bean);

        assertEquals(bean.getSemestres().size(), 1);
        assertEquals(bean.getSemestres().get(0).getFilas().size(), 1);
        assertEquals(bean.getSemestres().get(0).getFilas().get(0).getClave(), "UD-OFERTADA");
        assertFalse(bean.getSemestres().get(0).getFilas().get(0).getClave().equals("EHA"));
        assertFalse(bean.getSemestres().get(0).getFilas().get(0).getClave().equals("EMVC"));
    }

    @Test
    public void proyeccionCalculaTotalesConLasFilasQueRealmenteMuestra() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        TablaCurricularAsistidaBean.FilaAsistidaDTO visible = fila("Obligatoria", "UD-01", false);
        visible.setUdId(Long.valueOf(1L));
        visible.setCreditos(Integer.valueOf(8));
        establecerSemestres(bean, Arrays.asList(visible));

        mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO escenario = escenario("MINIMO");
        escenario.setUnidadesIds(Arrays.asList(Long.valueOf(1L), Long.valueOf(99L)));
        escenario.setTotalMaterias(Integer.valueOf(2));
        escenario.setTotalCreditos(Integer.valueOf(16));

        assertEquals(bean.getTotalMateriasProyeccion(escenario), 1);
        assertEquals(bean.getTotalCreditosProyeccion(escenario), 8);

        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setEscenarios(Arrays.asList(escenario));
        bean.setContexto(contexto);
        assertEquals(bean.getNotaAlternativasProyeccion(),
                "Solo hay 1 UD disponibles para esta alternativa; no se pueden formar alternativas distintas.");
    }

    @Test
    public void validacionUsaTextoComunLimiteIndividualYNotasSoloConOptativaAdicional() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setCargaMaxima(Integer.valueOf(6));
        bean.setContexto(contexto);

        TablaCurricularAsistidaBean.FilaAsistidaDTO obligatoria = fila("Obligatoria", "OB-01", true);
        TablaCurricularAsistidaBean.FilaAsistidaDTO adicional = fila("Optativa adicional", "OP-01", true);
        establecerSemestres(bean, Arrays.asList(obligatoria, adicional));

        String regla = invocarRegla(bean);
        assertTrue(regla.contains("límite máximo de 6 UD"));
        assertTrue(regla.contains("No se detectan bloqueos de seriación en tu selección actual."));
        assertTrue(bean.isMostrarNotasImportantesValidacion());

        establecerSemestres(bean, Arrays.asList(obligatoria));
        assertFalse(bean.isMostrarNotasImportantesValidacion());
    }

    @Test
    public void vistaNoConservaTextoRetiradoYCondicionaNotasImportantes() throws Exception {
        String vista = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")),
                StandardCharsets.UTF_8);
        assertFalse(vista.contains("La selección se define únicamente en el simulador."));
        assertTrue(vista.contains("mostrarNotasImportantesValidacion"));
        assertTrue(vista.contains("mostrarAvisoPendientesSinOfertaSimulador"));
        assertTrue(vista.contains("marcaOfertaPrioritaria"));
    }

    @Test
    public void exponeMarcaOfertaPrioritariaParaLaFuncionELDeLaVista() {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setPeriodoActivo("2026-2");
        bean.setContexto(contexto);

        TablaCurricularAsistidaBean.FilaAsistidaDTO sinOferta = fila("Obligatoria", "OB-01", false);
        sinOferta.setOfertada(Boolean.FALSE);
        TablaCurricularAsistidaBean.FilaAsistidaDTO ofertada = fila("Obligatoria", "OB-02", true);
        ofertada.setOfertada(Boolean.TRUE);

        assertEquals(bean.marcaOfertaPrioritaria(sinOferta), "Sin oferta en 2026-2");
        assertEquals(bean.marcaOfertaPrioritaria(ofertada), "");
    }

    @Test
    public void perfilGestorUsaNarrativaEnTerceraPersonaSinCambiarLaDelEstudiante() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setCargaMaxima(Integer.valueOf(6));
        bean.setContexto(contexto);

        assertEquals(bean.getReferenciaProyeccion(escenario("MINIMO")), "Mínima aplicable en tu caso");
        assertEquals(bean.getSubtituloExpectativa(), "Consulta qué cambiaría según los resultados supuestos de tus UD en curso.");

        establecerVistaGestor(bean, true);
        assertEquals(bean.getReferenciaProyeccion(escenario("MINIMO")), "Mínima aplicable al caso del estudiante");
        assertEquals(bean.getReferenciaProyeccion(escenario("BALANCEADO")), "Entre el mínimo y el límite del estudiante");
        assertEquals(bean.getReferenciaProyeccion(escenario("MAXIMO")), "Máxima aplicable al caso del estudiante");
        assertTrue(bean.getSubtituloExpectativa().contains("del estudiante"));
        assertTrue(bean.getAvisoExpectativa().contains("del estudiante"));
        assertTrue(bean.getBaseSimulacion().contains("del estudiante"));
        assertTrue(bean.getAvisoSimulador().contains("del estudiante"));
		assertEquals(bean.getTituloContinuidadRiesgo(), "Aspectos clave para la continuidad de su trayectoria");
        assertFalse(bean.adaptarAccionSugeridaGestor("Inclúyela para fortalecer tu avance curricular").startsWith("Inclúyela"));
    }

    @SuppressWarnings("unchecked")
    private List<UnidadDecisionInscripcionDTO> invocarFiltro(TablaCurricularAsistidaBean bean,
            List<UnidadDecisionInscripcionDTO> unidades) throws Exception {
        Method metodo = TablaCurricularAsistidaBean.class.getDeclaredMethod("filtrarUnidadesSimulador", List.class);
        metodo.setAccessible(true);
        return (List<UnidadDecisionInscripcionDTO>) metodo.invoke(bean, unidades);
    }

    private String invocarRegla(TablaCurricularAsistidaBean bean) throws Exception {
        Method metodo = TablaCurricularAsistidaBean.class.getDeclaredMethod("construirRespuestaReglaAplicada");
        metodo.setAccessible(true);
        return (String) metodo.invoke(bean);
    }

    private void establecerSemestres(TablaCurricularAsistidaBean bean,
            List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas) throws Exception {
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(filas);
        Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("semestres");
        campo.setAccessible(true);
        campo.set(bean, Arrays.asList(semestre));
    }

    private UnidadDecisionInscripcionDTO unidad(Long id, String clave, int semestre, boolean ofertada, String estado) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(id);
        unidad.setClave(clave);
        unidad.setSemestre(Integer.valueOf(semestre));
        unidad.setBloque(Integer.valueOf(1));
        unidad.setOfertada(Boolean.valueOf(ofertada));
        unidad.setSeleccionable(Boolean.TRUE);
        unidad.setEstatusHistorico(estado);
        return unidad;
    }

    private TablaCurricularAsistidaBean.FilaAsistidaDTO fila(String tipo, String clave, boolean seleccionada) {
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
        fila.setTipo(tipo);
        fila.setClave(clave);
        fila.setSeleccionada(Boolean.valueOf(seleccionada));
        return fila;
    }

    private mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO escenario(String tipo) {
        mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO escenario =
                new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO();
        escenario.setTipoEscenario(tipo);
        return escenario;
    }

    private void establecerVistaGestor(TablaCurricularAsistidaBean bean, boolean vistaGestor) throws Exception {
        Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("vistaGestor");
        campo.setAccessible(true);
        campo.set(bean, Boolean.valueOf(vistaGestor));
    }

    private void inicializarModelo(TablaCurricularAsistidaBean bean) throws Exception {
        Field decisiones = TablaCurricularAsistidaBean.class.getDeclaredField("decisionesV2PorPrograma");
        decisiones.setAccessible(true);
        decisiones.set(bean, new HashMap<Long, Object>());
        Field semestres = TablaCurricularAsistidaBean.class.getDeclaredField("semestres");
        semestres.setAccessible(true);
        semestres.set(bean, new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
    }
}
