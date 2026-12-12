package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertFalse;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Pattern;

import org.testng.annotations.Test;

/** La generación del historial (gestor y estudiante) no escribe nombre ni matrícula en el log. */
public class HistorialSinDatosPersonalesEnLogTest {

    private static final Pattern LOG_CON_DATOS_PERSONALES = Pattern.compile(
            "log\\.(trace|debug|info|warn|error)\\([^;]*(getNombre|getMatricula|getApellido|getCurp)\\(");

    @Test
    public void expedienteAlumnoNoRegistraNombreNiMatricula() throws Exception {
        assertFalse(LOG_CON_DATOS_PERSONALES.matcher(fuente(
                "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/ExpedienteAlumnoBean.java")).find());
    }

    @Test
    public void constanciasNoRegistraNombreNiMatricula() throws Exception {
        assertFalse(LOG_CON_DATOS_PERSONALES.matcher(fuente(
                "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/ConstanciasBean.java")).find());
    }

    private static String fuente(String ruta) throws Exception {
        return new String(Files.readAllBytes(Paths.get(ruta)), StandardCharsets.UTF_8);
    }
}
