package mx.gob.sedesol.gestorweb.validacionruntime;

import static org.junit.Assert.assertFalse;

import java.io.File;

import org.junit.Test;

/** El proveedor sólo acepta una ruta JVM externa; ningún escenario de prueba se empaqueta en la webapp. */
public class EscenariosPruebaExcluidosDelWarTest {
    @Test public void webContentNoContieneJsonDeEscenariosCurriculares() {
        File webContent = new File("WebContent");
        assertFalse(contieneEscenario(webContent));
    }

    private boolean contieneEscenario(File archivo) {
        if (archivo == null || !archivo.exists()) return false;
        if (archivo.isFile()) return archivo.getName().toLowerCase().contains("escenario") && archivo.getName().endsWith(".json");
        File[] hijos = archivo.listFiles();
        if (hijos == null) return false;
        for (File hijo : hijos) if (contieneEscenario(hijo)) return true;
        return false;
    }
}
