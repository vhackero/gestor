package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import org.testng.annotations.Test;

/** Impide que la navegacion del asistente fuerce http/https o un host interno. */
public class NavegacionCurricularBloque14Test {

    private static final List<String> VISTAS = Arrays.asList(
            "WebContent/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml",
            "WebContent/views/private/gestionAprendizaje/ExpedienteAlumnoBuscar.xhtml",
            "WebContent/views/private/gestionAprendizaje/alumnoView/constancias.xhtml",
            "WebContent/views/private/gestionAprendizaje/alumnoView/constanciasAdmin.xhtml",
            "WebContent/views/private/gestionAprendizaje/alumnoView/mallaCurricularAlumno.xhtml",
            "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");

    private static final List<String> BEANS = Arrays.asList(
            "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/ExpedienteAlumnoBean.java",
            "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/ConstanciasBean.java",
            "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/MallaCurricularAlumnoBean.java",
            "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/TablaCurricularAsistidaBean.java");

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

    private String leer(String relativo) throws Exception {
        Path ruta = Paths.get(relativo);
        return new String(Files.readAllBytes(ruta), StandardCharsets.UTF_8);
    }

    private String sinNamespaces(String contenido) {
        return contenido.replaceAll("xmlns(?::[A-Za-z]+)?=\\\"https?://[^\\\"]+\\\"", "");
    }
}
