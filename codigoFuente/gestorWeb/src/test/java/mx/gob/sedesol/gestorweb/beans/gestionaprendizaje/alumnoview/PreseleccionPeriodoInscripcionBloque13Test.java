package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashMap;
import org.mockito.Mockito;
import org.testng.annotations.Test;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoSeriacionUnidadDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;

/** Recorre el bean que pinta Simulador/Validación, no sólo el cálculo de servicio. */
public class PreseleccionPeriodoInscripcionBloque13Test {

    @Test
    public void rutaRealDelBeanConservaSoloLaPreseleccionDelContextoActivo() throws Exception {
        UnidadDecisionInscripcionDTO adeudo = unidad(1L, "EBID", "OBLIGATORIA", 3, 1, true, 1, true);
        UnidadDecisionInscripcionDTO s5 = unidad(2L, "EAA", "OBLIGATORIA", 5, 1, true, 2, true);
        UnidadDecisionInscripcionDTO s7 = unidad(3L, "S7", "OBLIGATORIA", 7, 1, false, null, true);
        TablaCurricularAsistidaBean bean = construir(adeudo, s5, s7);

        assertTrue(bean.getSemestres().get(0).getFilas().get(0).getSeleccionada());
        assertTrue(bean.getSemestres().get(1).getFilas().get(0).getSeleccionada());
        assertFalse(bean.getSemestres().get(2).getFilas().get(0).getSeleccionada());
        assertTrue(bean.isSeleccionableEnSimulador(bean.getSemestres().get(0).getFilas().get(0)));
    }

    @Test
    public void rutaRealDelBeanEnRezagoSeveroPermiteDesmarcarRegularizacionPeroNoAgregarAjena() throws Exception {
        UnidadDecisionInscripcionDTO adeudo = unidad(1L, "EBID", "OBLIGATORIA", 3, 1, true, 1, true);
        adeudo.setPrioridad("Regularización");
        UnidadDecisionInscripcionDTO nueva = unidad(2L, "EAA", "OBLIGATORIA", 5, 1, false, null, true);
        TablaCurricularAsistidaBean bean = construir(adeudo, nueva);
        bean.getContexto().setRestriccionCuatroOMasReprobadas(Boolean.TRUE);
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = bean.getSemestres().get(0).getFilas().get(0);
        TablaCurricularAsistidaBean.FilaAsistidaDTO ajena = bean.getSemestres().get(1).getFilas().get(0);

        assertTrue(fila.getSeleccionada());
        assertTrue(bean.isSeleccionableEnSimulador(fila));
        assertFalse(bean.isSeleccionableEnSimulador(ajena));
    }

    @Test
    public void rutaRealDelBeanNoBloqueaPendienteAlSeleccionarQuinto() throws Exception {
        // Barrido 11-12-2026 (b): RN 6.3 b, la preselección es modificable; la omisión de
        // una pendiente con UD de 5.º la rechaza "Validar selección" (RN 6.1.2 d).
        UnidadDecisionInscripcionDTO adeudo = unidad(1L, "EBID", "OBLIGATORIA", 3, 1, true, 1, true);
        adeudo.setPrioridad("Regularización");
        UnidadDecisionInscripcionDTO quinto = unidad(2L, "EAA", "OBLIGATORIA", 5, 1, true, 2, true);
        quinto.setPrioridad("Semestre a inscribir");
        TablaCurricularAsistidaBean bean = construir(adeudo, quinto);
        TablaCurricularAsistidaBean.FilaAsistidaDTO pendiente = bean.getSemestres().get(0).getFilas().get(0);
        TablaCurricularAsistidaBean.FilaAsistidaDTO filaQuinto = bean.getSemestres().get(1).getFilas().get(0);

        assertTrue(bean.isSeleccionableEnSimulador(filaQuinto));
        assertTrue(bean.isSeleccionableEnSimulador(pendiente));
        assertTrue(bean.getAvisoSeleccionInterbloque() == null || !bean.getAvisoSeleccionInterbloque().contains("quinto"));
        filaQuinto.setSeleccionada(Boolean.FALSE);
        bean.actualizarSeleccionInterbloque();
        assertTrue(bean.isSeleccionableEnSimulador(pendiente));
        assertTrue(bean.getAvisoSeleccionInterbloque() == null || !bean.getAvisoSeleccionInterbloque().contains("Ya puedes modificar"));
    }

    @Test
    public void rutasRealesDelAsistenteYVirtualNoConservanElMensajeDeBloqueoMasivo() throws Exception {
        String xhtml = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")),
                StandardCharsets.UTF_8);
        String bean = new String(Files.readAllBytes(Paths.get(
                "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/TablaCurricularAsistidaBean.java")),
                StandardCharsets.UTF_8);

        assertFalse(xhtml.contains("1 UD bloquea"));
        assertFalse(bean.contains("1 UD bloquea"));
        assertFalse(bean.contains("bloquea 11 UD"));
    }

    @Test
    public void rutaRealDelBeanSeleccionaYBloqueaSubsecuenteInterbloque() {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        inicializarMapaDecisiones(bean);
        TablaCurricularAsistidaBean.FilaAsistidaDTO b1 = fila(1L, "ENEB", 5, 1);
        TablaCurricularAsistidaBean.FilaAsistidaDTO b2 = fila(2L, "ENEMS", 5, 2);
        b2.setEstadoSeriacion(EstadoSeriacionUnidadDTO.CONDICIONADA);
        b2.setAntecedenteUdId(1L); b2.setAntecedenteClave("ENEB");
        b2.setSeleccionable(Boolean.FALSE); b2.setBloqueada(Boolean.TRUE);
        b1.setSeleccionada(Boolean.TRUE);
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(Arrays.asList(b1, b2)); bean.setSemestres(Arrays.asList(semestre));

        bean.actualizarSeleccionInterbloque();

        assertTrue(b2.getSeleccionada());
        assertTrue(b2.getSeleccionBloqueada());
        assertFalse(bean.isSeleccionableEnSimulador(b2));
    }

    @Test
    public void rutaRealDelBeanQuitaSubsecuenteCuandoSeDesmarcaAntecedenteInterbloque() {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        inicializarMapaDecisiones(bean);
        TablaCurricularAsistidaBean.FilaAsistidaDTO b1 = fila(1L, "ENEB", 5, 1);
        TablaCurricularAsistidaBean.FilaAsistidaDTO b2 = fila(2L, "ENEMS", 5, 2);
        b1.setSeleccionada(Boolean.FALSE);
        b2.setEstadoSeriacion(EstadoSeriacionUnidadDTO.CONDICIONADA);
        b2.setAntecedenteUdId(1L); b2.setAntecedenteClave("ENEB");
        b2.setSeleccionada(Boolean.TRUE); b2.setSeleccionBloqueada(Boolean.TRUE);
        b2.setSeleccionable(Boolean.TRUE); b2.setBloqueada(Boolean.FALSE);
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(Arrays.asList(b1, b2)); bean.setSemestres(Arrays.asList(semestre));

        bean.actualizarSeleccionInterbloque();

        assertFalse(b2.getSeleccionada());
        assertFalse(b2.getSeleccionBloqueada());
        assertTrue(b2.getBloqueada());
        assertTrue(bean.getAvisoSeleccionInterbloque().contains("ENEB"));
    }

    @Test
    public void xhtmlUsaLaRutaRealDeSeleccionYActualizacionInterbloque() throws Exception {
        String xhtml = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")),
                StandardCharsets.UTF_8);

        assertTrue(xhtml.contains("tablaCurricularAsistidaBean.seleccionableEnSimulador(fila)"));
        assertTrue(xhtml.contains("tablaCurricularAsistidaBean.actualizarSeleccionInterbloque"));
        assertTrue(xhtml.contains("listener=\"#{tablaCurricularAsistidaBean.actualizarSeleccionInterbloque}\""));
        assertTrue(xhtml.contains("update=\"@form\""));
    }

    @Test
    public void bloque14ValidacionNombraLosCreditosYNoHorasSemana() throws Exception {
        String xhtml = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")),
                StandardCharsets.UTF_8);
        assertTrue(xhtml.contains("Créditos seleccionados"));
        assertTrue(xhtml.contains("créditos</span>"));
        assertFalse(xhtml.contains("horas/semana"));
    }

    @Test
    public void asistenteVirtualExplicaLaPreseleccionDelPeriodoOperativo() throws Exception {
        UnidadDecisionInscripcionDTO adeudo = unidad(1L, "EBID", "OBLIGATORIA", 3, 1, true, 1, true);
        adeudo.setPrioridad("Regularización");
        UnidadDecisionInscripcionDTO s5 = unidad(2L, "EAA", "OBLIGATORIA", 5, 1, true, 2, true);
        s5.setPrioridad("Semestre a inscribir");
        TablaCurricularAsistidaBean bean = construir(adeudo, s5);
        bean.getContexto().setSemestreAInscribir(Integer.valueOf(5));
        bean.getContexto().setCargaMaxima(Integer.valueOf(6));
        Method respuesta = TablaCurricularAsistidaBean.class.getDeclaredMethod("construirRespuestaProgresoEstudiante");
        respuesta.setAccessible(true);
        String texto = (String) respuesta.invoke(bean);

        assertTrue(texto.contains("EBID"));
        assertTrue(texto.contains("5.º semestre"));
        assertTrue(texto.contains("6 UD"));
    }

    private TablaCurricularAsistidaBean construir(UnidadDecisionInscripcionDTO... unidades) throws Exception {
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setEstadoOperativoSimulador("INSCRIPCION_REINSCRIPCION_OPERATIVA");
        contexto.setUnidades(Arrays.asList(unidades));
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        inicializarMapaDecisiones(bean);
        bean.setContexto(contexto);
        Method construir = TablaCurricularAsistidaBean.class.getDeclaredMethod("construirSemestres");
        construir.setAccessible(true); construir.invoke(bean);
        return bean;
    }

    private void inicializarMapaDecisiones(TablaCurricularAsistidaBean bean) {
        try {
            java.lang.reflect.Field campo = TablaCurricularAsistidaBean.class
                    .getDeclaredField("decisionesV2PorPrograma");
            campo.setAccessible(true); campo.set(bean, new HashMap<Long, Object>());
            java.lang.reflect.Field semestres = TablaCurricularAsistidaBean.class.getDeclaredField("semestres");
            semestres.setAccessible(true); semestres.set(bean, new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    private UnidadDecisionInscripcionDTO unidad(Long id, String clave, String tipo, int semestre, int bloque,
            boolean preseleccionada, Integer orden, boolean desmarcable) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(id); unidad.setClave(clave); unidad.setNombre(clave + " nombre"); unidad.setTipoUd(tipo);
        unidad.setSemestre(Integer.valueOf(semestre)); unidad.setBloque(Integer.valueOf(bloque));
        unidad.setEstatusHistorico("POR_CURSAR"); unidad.setEstatusPeriodo("RECOMENDADA");
        unidad.setOfertada(Boolean.TRUE); unidad.setSeleccionable(Boolean.TRUE); unidad.setBloqueada(Boolean.FALSE);
        unidad.setPreseleccionada(Boolean.valueOf(preseleccionada)); unidad.setOrdenPreseleccion(orden);
        unidad.setDesmarcable(Boolean.valueOf(desmarcable));
        return unidad;
    }

    private TablaCurricularAsistidaBean.FilaAsistidaDTO fila(Long id, String clave, int semestre, int bloque) {
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
        fila.setUdId(id); fila.setClave(clave); fila.setSemestre(Integer.valueOf(semestre));
        fila.setBloque(Integer.valueOf(bloque)); fila.setOfertada(Boolean.TRUE);
        fila.setSeleccionable(Boolean.TRUE); fila.setBloqueada(Boolean.FALSE);
        fila.setEstatusPeriodo("RECOMENDADA");
        return fila;
    }
}
