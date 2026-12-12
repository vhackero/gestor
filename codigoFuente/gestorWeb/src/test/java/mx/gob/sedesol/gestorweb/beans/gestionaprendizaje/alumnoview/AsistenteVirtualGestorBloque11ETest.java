package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.RiesgoAcademicoDTO;

/** Cobertura funcional del panel de gestor solicitado en el bloque 11-E. */
public class AsistenteVirtualGestorBloque11ETest {

    @Test
    public void resumenTecnicoYReglaAplicadaUsanLosLiteralesDeLaMatriz() throws Exception {
        TablaCurricularAsistidaBean bean = crearBean(false, 1, 8);

        bean.seleccionarAccionPanel("Resumen técnico");
        assertTrue(bean.getRespuestaAccionPanel().contains("Primera UD de atención: OB-1 – Unidad de prueba (S3/B1); adeudo vigente"));

        bean.seleccionarAccionPanel("Regla aplicada");
        assertEquals(bean.getRespuestaAccionPanel(),
                "Reglas aplicadas RN-6.3 y RN-4.2 d: prioriza las UD pendientes ofertadas antes de completar la carga con UD disponibles. Durante la inscripción, valida este orden de prioridad, la seriación y la carga máxima de 8 UD. No se detectan bloqueos de seriación en la recomendación actual.");
    }

    @Test
    public void paqueteDeEvidenciaConservaPeriodoRealYMarcaMatriculaComoPii() throws Exception {
        TablaCurricularAsistidaBean bean = crearBean(false, 1, 8);
        establecerCampo(bean, "matriculaPersonaObjetivo", "cuenta-prueba");

        bean.seleccionarAccionPanel("Paquete de evidencia");
        assertTrue(bean.getRespuestaAccionPanel().contains("UD prioritarias: 1 (OB-1 – Unidad de prueba)."));
        assertFalse(bean.getRespuestaAccionPanel().contains(" y Regla aplicada"));
        assertTrue(bean.isPaqueteEvidenciaPanelSeleccionado());
        assertEquals(bean.getPeriodoEvidenciaGestor(), "2027-1");

        String vista = leer("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");
        assertTrue(vista.contains("data-pii=\"matricula\""));
    }

    @Test
    public void paqueteDeEvidenciaEnumeraCeroUnaYTresPrioritariasSinTextoColgante() throws Exception {
        for (int pendientes : Arrays.asList(0, 1, 3)) {
            TablaCurricularAsistidaBean bean = crearBean(false, pendientes, 6);
            bean.seleccionarAccionPanel("Paquete de evidencia");
            String respuesta = bean.getRespuestaAccionPanel();
            assertTrue(respuesta.contains("UD prioritarias: " + pendientes));
            assertFalse(respuesta.contains(" y Regla aplicada"));
            if (pendientes > 0) assertTrue(respuesta.contains("OB-1 – Unidad de prueba"));
        }
    }

    @Test
    public void resumenContraidoGestorUsaTerceraPersonaParaPendiente() throws Exception {
        TablaCurricularAsistidaBean bean = crearBean(false, 1, 6);
        bean.getContexto().setSituacionAcademicaPeriodo("IRREGULAR");

        assertEquals(bean.getContenidoResumenDiagnosticoAsistenteVirtual(),
                "Situación académica irregular. El estudiante tiene 1 unidad didáctica pendiente por regularizar (OB-1). La prioridad es registrarla en cuanto se oferte.");

        String vista = leer("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");
        assertTrue(vista.contains("contenidoResumenDiagnosticoAsistenteVirtual"));
    }

    @Test
    public void paqueteDeEvidenciaEnLasRamasXhtmlUsaElResumenComunSinConectorColgante() throws Exception {
        TablaCurricularAsistidaBean bean = crearBean(false, 1, 6);
        assertEquals(bean.getResumenUdPrioritariasEvidenciaGestor(), "UD prioritarias: 1 (OB-1 – Unidad de prueba).");

        String vista = leer("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");
        assertEquals(contar(vista, "resumenUdPrioritariasEvidenciaGestor"), 4);
        assertFalse(vista.contains("conteoUdPendientesPanel} y <strong>Regla aplicada"));
    }

    @Test
    public void mensajeSugeridoCubreLosCincoCasosConConcordanciaYLimite() throws Exception {
        TablaCurricularAsistidaBean sinPendientes = crearBean(false, 0, 8);
        assertTrue(sinPendientes.getIntroduccionMensajeSugeridoGestor().contains("priorizar las unidades didácticas recomendadas"));
        assertEquals(sinPendientes.getVinetasMensajeSugeridoGestor().size(), 2);
        assertTrue(sinPendientes.getVinetasMensajeSugeridoGestor().get(0).contains("8 UD"));

        TablaCurricularAsistidaBean unaPendiente = crearBean(false, 1, 6);
        assertTrue(unaPendiente.getIntroduccionMensajeSugeridoGestor().contains("1 unidad didáctica pendiente por regularizar"));
        assertTrue(unaPendiente.getIntroduccionMensajeSugeridoGestor().contains("6 UD"));

        TablaCurricularAsistidaBean tresPendientes = crearBean(false, 3, 6);
        assertTrue(tresPendientes.getIntroduccionMensajeSugeridoGestor().contains("3 unidades didácticas pendientes por regularizar"));

        TablaCurricularAsistidaBean cincoPendientes = crearBean(false, 5, 6);
        assertTrue(cincoPendientes.getIntroduccionMensajeSugeridoGestor().contains("5 unidades didácticas pendientes por regularizar"));
        // Viñetas condicionales: sin UD en curso ni bloqueos por seriación no hay viñetas genéricas.
        assertEquals(cincoPendientes.getVinetasMensajeSugeridoGestor().size(), 0);

        TablaCurricularAsistidaBean cursamientoCinco = crearBean(true, 5, 6);
        assertTrue(cursamientoCinco.getIntroduccionMensajeSugeridoGestor().contains("periodo de cursamiento"));
        assertTrue(cursamientoCinco.getIntroduccionMensajeSugeridoGestor().contains("5 unidades didácticas pendientes"));
        assertEquals(cursamientoCinco.getVinetasMensajeSugeridoGestor(),
                Arrays.asList("Prepara la reinscripción priorizando las unidades didácticas pendientes."));

        TablaCurricularAsistidaBean cursamientoUna = crearBean(true, 1, 6);
        assertTrue(cursamientoUna.getIntroduccionMensajeSugeridoGestor().contains("1 unidad didáctica pendiente"));
        assertTrue(cursamientoUna.getVinetasMensajeSugeridoGestor().isEmpty());

        for (TablaCurricularAsistidaBean bean : Arrays.asList(sinPendientes, unaPendiente, tresPendientes,
                cincoPendientes, cursamientoCinco, cursamientoUna)) {
            assertFalse(bean.getIntroduccionMensajeSugeridoGestor().contains("(es)"));
        }
    }

    @Test
    public void elPanelGestorMantieneBotonesTecnicosYLaSegundaPersonaSoloEnMensajeSugerido() throws Exception {
        TablaCurricularAsistidaBean bean = crearBean(false, 1, 6);
        assertEquals(bean.getAccionesPanelContextual(),
                Arrays.asList("Resumen técnico", "Regla aplicada", "Paquete de evidencia", "Mensaje sugerido"));

        for (String accion : bean.getAccionesPanelContextual()) {
            bean.seleccionarAccionPanel(accion);
            String respuesta = bean.getRespuestaAccionPanel().toLowerCase();
            if (!"Mensaje sugerido".equals(accion)) {
                assertFalse(respuesta.matches(".*\\b(tu|tus|tienes|puedes|te)\\b.*"));
            }
        }
    }

    private TablaCurricularAsistidaBean crearBean(boolean cursamiento, int pendientes, int cargaMaxima)
            throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setSituacionAcademicaPeriodo("REGULAR");
        contexto.setPeriodoActivo("2027-1");
        contexto.setInscripcionVigente(Boolean.valueOf(cursamiento));
        contexto.setCargaMaxima(Integer.valueOf(cargaMaxima));
        RiesgoAcademicoDTO riesgo = new RiesgoAcademicoDTO();
        riesgo.setNivelRiesgo("Medio");
        contexto.setRiesgos(riesgo);
        bean.setContexto(contexto);
        establecerCampo(bean, "vistaGestor", Boolean.TRUE);
        bean.setSemestres(Collections.singletonList(semestreConPendientes(pendientes)));
        return bean;
    }

    private TablaCurricularAsistidaBean.SemestreAsistidoDTO semestreConPendientes(int pendientes) {
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas = new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>();
        for (int indice = 1; indice <= pendientes; indice++) {
            TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
            fila.setClave("OB-" + indice);
            fila.setAsignatura(indice == 1 ? "Unidad de prueba" : "Unidad de prueba " + indice);
            fila.setSemestre(Integer.valueOf(3));
            fila.setBloque(Integer.valueOf(1));
            fila.setPrioridad("Alta");
            fila.setEstatusHistorico("No acreditada");
            fila.setOfertada(Boolean.TRUE);
            filas.add(fila);
        }
        semestre.setFilas(filas);
        return semestre;
    }

    private void establecerCampo(Object objeto, String campo, Object valor) throws Exception {
        Class<?> tipo = objeto.getClass();
        Field field = null;
        while (tipo != null && field == null) {
            try {
                field = tipo.getDeclaredField(campo);
            } catch (NoSuchFieldException ex) {
                tipo = tipo.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException(campo);
        }
        field.setAccessible(true);
        field.set(objeto, valor);
    }

    private String leer(String ruta) throws Exception {
        return new String(Files.readAllBytes(Paths.get(ruta)), StandardCharsets.UTF_8);
    }

    private int contar(String texto, String fragmento) {
        int total = 0;
        int inicio = 0;
        while ((inicio = texto.indexOf(fragmento, inicio)) >= 0) {
            total++;
            inicio += fragmento.length();
        }
        return total;
    }
}
