package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;

/** Regresión de textos, normalización y perspectivas visuales del bloque 11-F. */
public class Bloque11FHistorialYGestorTest {

    @Test
    public void historialNormalizaProgramaNivelYEstatusSinInterpretarLaCadenaCompuesta() throws Exception {
        String repo = leer("../basegestor/src/main/java/mx/gob/sedesol/basegestor/model/repositories/gestionescolar/HistorialAcademicoRepo.java");
        assertTrue(repo.contains("TRIM(TRAILING ' en' FROM TRIM(cne.nombre))"));
        assertTrue(repo.contains("SUBSTRING_INDEX(TRIM(TRAILING ' en' FROM TRIM(cne.nombre)), ' en ', 1) nivel"));
        assertTrue(repo.contains("IF(p.activo = 1,'Activo','Inactivo') estatus"));
        assertEquals(ConstanciasBean.extraerEstatusAcademico("Activo"), "Activo");
        assertEquals(ConstanciasBean.extraerEstatusAcademico("Inactivo"), "Inactivo");
        assertEquals(ConstanciasBean.extraerEstatusAcademico("Estudiante Licenciatura activo"), "Activo");
    }

    @Test
    public void historialFijaSeparadorDecimalYControlesConAlturaFlexible() throws Exception {
        for (String ruta : new String[] {
                "WebContent/views/private/gestionAprendizaje/alumnoView/constancias.xhtml",
                "WebContent/views/private/gestionAprendizaje/alumnoView/constanciasAdmin.xhtml" }) {
            String vista = leer(ruta);
            assertTrue(vista.contains("locale=\"en_US\""));
            assertTrue(vista.contains("min-height: 38px"));
            assertTrue(vista.contains("overflow: visible"));
            assertTrue(vista.contains("historial-filter-input"));
            assertTrue(vista.contains("min-width: 22rem"));
        }
        String hub = leer("WebContent/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml");
        assertTrue(hub.contains("Estatus académico"));
        assertTrue(hub.contains("pattern=\"#0.00\" locale=\"en_US\""));
        assertFalse(hub.contains("<p:column headerText=\"Ruta\">"));
    }

    @Test
    public void gestorAdaptaNotasFilasYControlesSinSegundaPersona() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        bean.setContexto(new AsistenteInscripcionContextoDTO());
        establecerCampo(bean, "vistaGestor", Boolean.TRUE);

        assertEquals(bean.getNotaReprobadasPrioritarias(),
                "Si el estudiante tiene 4 o más UD reprobadas, su carga académica se limitará a regularización.");
        assertEquals(bean.getReferenciaBajasParcialesPrioritarias(),
                "Bajas parciales aplicadas en la trayectoria del estudiante");
        assertEquals(bean.getNotaBajasTemporalesPrioritarias(),
                "El semestre autorizado, la vigencia y la reincorporación se consultan en el historial del estudiante o con la instancia académica correspondiente.");
        assertEquals(bean.getEtiquetaAcreditaExpectativa(), "Acredita");
        assertEquals(bean.getEtiquetaNoAcreditaExpectativa(), "No acredita");
        assertEquals(bean.adaptarAccionSugeridaGestor("Conviene incluirla para fortalecer tu avance curricular."),
                "Se sugiere incluirla para fortalecer el avance curricular del estudiante.");
        assertEquals(bean.adaptarAccionSugeridaGestor("Inclúyela para fortalecer tu trayectoria."),
                "Se sugiere incluirla para fortalecer la trayectoria del estudiante.");
        assertEquals(bean.adaptarAccionSugeridaGestor("Acredita tus UD pendientes."),
                "El estudiante debe acreditar las UD pendientes.");

        String vista = leer("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");
        String tarjetasActuales = vista.substring(vista.indexOf("<h2 class=\"prioridades-title\">"),
                vista.indexOf("<div class=\"prioritarias-layout ud-prioritarias-legacy\">"));
		// Seis notas de tarjetas y un aviso adicional de RN 6.4 cuando aplica.
		assertEquals(contar(tarjetasActuales, "class=\"prioridad-nota\""), 6);
        assertFalse(tarjetasActuales.contains("#{tablaCurricularAsistidaBean.notaReprobadasPrioritarias}"));
        assertTrue(tarjetasActuales.contains("#{tablaCurricularAsistidaBean.notaBajasTemporalesPrioritarias}"));
        assertFalse(tarjetasActuales.contains("tu historial"));
        assertFalse(tarjetasActuales.contains("tu trayectoria"));
    }

    @Test
    public void resumenTecnicoNoDuplicaLaUbicacionDeLaUnidad() throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setSituacionAcademicaPeriodo("REGULAR");
        bean.setContexto(contexto);
        establecerCampo(bean, "vistaGestor", Boolean.TRUE);
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
        fila.setAsignatura("Ergonomía industrial y factores humanos (S6/B1)");
        fila.setClave("ERGO-01");
        fila.setEstatusHistorico("No acreditada");
        fila.setPrioridad("Prioritaria");
        fila.setSemestre(Integer.valueOf(6));
        fila.setBloque(Integer.valueOf(1));
        establecerCampo(bean, "semestres", java.util.Collections.singletonList(semestre(fila)));

        Method resumen = TablaCurricularAsistidaBean.class.getDeclaredMethod("construirResumenTecnicoGestor");
        resumen.setAccessible(true);
        String respuesta = (String) resumen.invoke(bean);
        assertTrue(respuesta.contains("Ergonomía industrial y factores humanos (S6/B1)"));
        assertFalse(respuesta.contains("(S6/B1) (S6/B1)"));
    }

    private TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre(TablaCurricularAsistidaBean.FilaAsistidaDTO fila) {
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(java.util.Collections.singletonList(fila));
        return semestre;
    }

    private void establecerCampo(Object objeto, String nombre, Object valor) throws Exception {
        Class<?> tipo = objeto.getClass();
        Field campo = null;
        while (tipo != null && campo == null) {
            try { campo = tipo.getDeclaredField(nombre); } catch (NoSuchFieldException ex) { tipo = tipo.getSuperclass(); }
        }
        campo.setAccessible(true);
        campo.set(objeto, valor);
    }

    private String leer(String ruta) throws Exception {
        return new String(Files.readAllBytes(Paths.get(ruta)), StandardCharsets.UTF_8);
    }

    private int contar(String valor, String fragmento) {
        int total = 0;
        int indice = 0;
        while ((indice = valor.indexOf(fragmento, indice)) >= 0) {
            total++;
            indice += fragmento.length();
        }
        return total;
    }
}
