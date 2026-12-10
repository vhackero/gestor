package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.gestorweb.commons.utils.NavegacionCurricularUtil;

/** Impide que la navegacion del asistente fuerce http/https o un host interno. */
public class NavegacionCurricularBloque14Test {

    private static final List<String> VISTAS = Arrays.asList(
            "WebContent/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml",
            "WebContent/views/private/gestionAprendizaje/ExpedienteAlumnoBuscar.xhtml",
            "WebContent/views/private/gestionAprendizaje/ExpedienteAlumno.xhtml",
            "WebContent/views/private/gestionAprendizaje/alumnoView/constancias.xhtml",
            "WebContent/views/private/gestionAprendizaje/alumnoView/constanciasAdmin.xhtml",
            "WebContent/views/private/gestionAprendizaje/alumnoView/mallaCurricularAlumno.xhtml",
            "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");

    private static final List<String> BEANS = Arrays.asList(
            "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/ExpedienteAlumnoBean.java",
            "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/ExpedienteAcademicoBean.java",
            "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/ConstanciasBean.java",
            "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/MallaCurricularAlumnoBean.java",
            "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/TablaCurricularAsistidaBean.java");

    /* Acciones POST que conservan estado antes de responder con Location 303 relativo. */
    private static final Set<String> ACCIONES_POST_RELATIVAS = new HashSet<String>(Arrays.asList(
            "#{expedienteAcademicoBean.abrirHubEstudiante(persona)}",
            "#{expedienteAcademicoBean.abrirHistorialEstudiante(persona)}",
            "#{expedienteAcademicoBean.abrirMallaEstudiante(persona)}",
            "#{expedienteAcademicoBean.abrirAsistenteEstudiante(persona)}",
            "#{mallaCurricularAlumnoBean.irAsistenteCurricular}",
            "#{tablaCurricularAsistidaBean.continuarInscripcion}"));

    @Test
    public void componentesCurricularesNoConstruyenNavegacionConEsquemaOHost() throws Exception {
        for (String archivo : VISTAS) {
            String contenido = sinNamespaces(leer(archivo));
            assertFalse(contenido.contains("http://"), archivo + " no debe forzar http");
            assertFalse(contenido.contains("https://"), archivo + " no debe forzar https");
            assertFalse(contenido.contains("/plataforma/views/"), archivo + " no debe fijar el contexto");
        }
        for (String archivo : BEANS) {
            String contenido = leer(archivo);
            assertFalse(contenido.contains("getScheme("), archivo + " no debe construir el esquema");
            assertFalse(contenido.contains("getRequestURL("), archivo + " no debe construir una URL absoluta");
            assertFalse(contenido.contains("getServerName("), archivo + " no debe construir el host");
            assertFalse(contenido.contains("getServerPort("), archivo + " no debe construir el puerto");
            assertFalse(contenido.contains("sendRedirect("), archivo + " debe usar navegacion JSF relativa");
        }
    }

    @Test
    public void outcomesCurricularesSeResuelvenEnVistasRelativasAlContexto() throws Exception {
        String navegacion = leer("WebContent/WEB-INF/faces-config.xml");
        assertTrue(navegacion.contains("<from-outcome>MALLA_CURRICULAR_ALUMNO</from-outcome>"));
        assertTrue(navegacion.contains("<to-view-id>/views/private/gestionAprendizaje/alumnoView/mallaCurricularAlumno.xhtml</to-view-id>"));
        assertTrue(navegacion.contains("<from-outcome>TABLA_CURRICULAR_ASISTIDA</from-outcome>"));
        assertTrue(navegacion.contains("<to-view-id>/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml</to-view-id>"));
        assertTrue(navegacion.contains("<from-outcome>HUB_TRAYECTORIA_ESTUDIANTE</from-outcome>"));
        assertTrue(navegacion.contains("<to-view-id>/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml</to-view-id>"));
        assertFalse(navegacion.contains("http://plataformaeducativa-desarrollo.unadmexico.mx"));
    }

    @Test
    public void historialUsaGetRelativoParaMapaYAsistenteEnAmbasPerspectivas() throws Exception {
        for (String vista : Arrays.asList(
                "WebContent/views/private/gestionAprendizaje/alumnoView/constancias.xhtml",
                "WebContent/views/private/gestionAprendizaje/alumnoView/constanciasAdmin.xhtml")) {
            String contenido = leer(vista);
            assertTrue(contenido.contains("<p:button value=\"Mapa curricular dinámico\""), vista);
            assertTrue(contenido.contains("outcome=\"/views/private/gestionAprendizaje/alumnoView/mallaCurricularAlumno.xhtml\""), vista);
            assertTrue(contenido.contains("<p:button value=\"Asistente de inscripción y orientación educativa\""), vista);
            assertTrue(contenido.contains("outcome=\"/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml\""), vista);
            assertFalse(contenido.contains("action=\"#{constanciasBean.navegaMallaCurricularAlumno}"), vista);
            assertFalse(contenido.contains("action=\"#{expedienteAlumnoBean.navegaMallaCurricularAlumno}"), vista);
        }
    }

    @Test
    public void botonesNoAjaxDeNavegacionUsanGetOLaListaBlancaDe303Relativo() throws Exception {
        Pattern boton = Pattern.compile("(?s)<p:command(?:Button|Link)\\b.*?(?:/>|</p:command(?:Button|Link)>)");
        Pattern action = Pattern.compile("action=\\\"([^\\\"]+)\\\"");
        for (String vista : VISTAS) {
            Matcher coincidencias = boton.matcher(leer(vista));
            while (coincidencias.find()) {
                String etiqueta = coincidencias.group();
                if (!etiqueta.contains("ajax=\"false\"")) {
                    continue;
                }
                Matcher accion = action.matcher(etiqueta);
                if (!accion.find()) {
                    continue;
                }
                assertTrue(ACCIONES_POST_RELATIVAS.contains(accion.group(1)),
                        vista + " conserva una navegacion no AJAX fuera de la lista blanca: " + accion.group(1));
            }
        }
    }

    @Test
    public void hubYRetornosDeGestorUsanGetRelativo() throws Exception {
        String hub = leer("WebContent/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml");
        assertTrue(hub.contains("<p:button value=\"Abrir historial académico\""));
        assertTrue(hub.contains("<p:button value=\"Cambiar estudiante\""));
        for (String vista : Arrays.asList(
                "WebContent/views/private/gestionAprendizaje/alumnoView/constancias.xhtml",
                "WebContent/views/private/gestionAprendizaje/alumnoView/constanciasAdmin.xhtml",
                "WebContent/views/private/gestionAprendizaje/alumnoView/mallaCurricularAlumno.xhtml",
                "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")) {
            String contenido = leer(vista);
            assertFalse(contenido.contains("action=\"#{expedienteAlumnoBean.navegaHubTrayectoriaEstudiante}"), vista);
            assertTrue(contenido.contains("outcome=\"/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml\""), vista);
        }
    }

    @Test
    public void menuMantieneGetRelativoYResuelveElDestinoPorRol() throws Exception {
        String menu = leer("WebContent/templates/private/sidebar.xhtml");
        assertFalse(menu.contains("action=\"#{menuGestorBean.navegaExpedienteAlumoBuscar}"));
        assertFalse(menu.contains("action=\"#{menuGestorBean.navegaMallaCurricularAlumno}"));
        assertFalse(menu.contains("action=\"#{menuGestorBean.navegaTablaCurricularAsistida}"));
        assertTrue(menu.contains("outcome=\"#{menuGestorBean.rutaMenuExpedienteAcademico}\""));
        assertTrue(menu.contains("outcome=\"#{menuGestorBean.rutaMenuMallaCurricular}\""));
        assertTrue(menu.contains("outcome=\"#{menuGestorBean.rutaMenuAsistenteCurricular}\""));

        String historial = leer("WebContent/views/private/gestionAprendizaje/ExpedienteAlumno.xhtml");
        assertFalse(historial.contains("action=\"#{expedienteAlumnoBean.navegaMallaCurricularAlumno}"));
        assertFalse(historial.contains("action=\"#{expedienteAlumnoBean.navegaAsistenteCurricular}"));
        assertFalse(historial.contains("action=\"#{expedienteAlumnoBean.cancelar}"));
    }

    @Test
    public void mallaYAsistenteRedirigenABusquedaSiElGestorNoSeleccionoExpediente() throws Exception {
        for (String bean : Arrays.asList(
                "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/MallaCurricularAlumnoBean.java",
                "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/TablaCurricularAsistidaBean.java")) {
            String contenido = leer(bean);
            assertTrue(contenido.contains("requiereSeleccionEstudianteGestor()"), bean);
            assertTrue(contenido.contains("NavegacionCurricularUtil.redirigirRelativo("), bean);
            assertTrue(contenido.contains("/views/private/gestionAprendizaje/ExpedienteAlumnoBuscar.xhtml"), bean);
        }
    }

    @Test
    public void redireccionPostConservaLocationRelativoAunqueElServidorVeaHttp() {
        FacesContext faces = Mockito.mock(FacesContext.class);
        ExternalContext external = Mockito.mock(ExternalContext.class);
        Mockito.when(faces.getExternalContext()).thenReturn(external);
        Mockito.when(external.getRequestContextPath()).thenReturn("/plataforma");
        ContextoFaces.activar(faces);
        try {
            NavegacionCurricularUtil.redirigirRelativo("/views/private/gestionAprendizaje/alumnoView/inscripcion.xhtml");
            Mockito.verify(external).setResponseStatus(303);
            Mockito.verify(external).setResponseHeader("Location",
                    "/plataforma/views/private/gestionAprendizaje/alumnoView/inscripcion.xhtml");
            Mockito.verify(faces).responseComplete();
        } finally {
            ContextoFaces.activar(null);
        }
    }

    private String leer(String relativo) throws Exception {
        Path ruta = Paths.get(relativo);
        return new String(Files.readAllBytes(ruta), StandardCharsets.UTF_8);
    }

    private String sinNamespaces(String contenido) {
        return contenido.replaceAll("xmlns(?::[A-Za-z]+)?=\\\"https?://[^\\\"]+\\\"", "");
    }

    private abstract static class ContextoFaces extends FacesContext {
        static void activar(FacesContext contexto) { setCurrentInstance(contexto); }
    }
}
