package mx.gob.sedesol.basegestor.gestionescolar;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.testng.annotations.Test;

/** Evita que la resolución del plan dependa de una ficha curricular arbitraria. */
public class PlanVigenteConsultaBloque14Test {

    @Test
    public void consultaDelPlanNoMultiplicaFilasPorFichaDescriptiva() throws Exception {
        String fuente = new String(Files.readAllBytes(Paths.get(
                "src/main/java/mx/gob/sedesol/basegestor/model/repositories/gestionescolar/InscripcionRepository.java")),
                StandardCharsets.UTF_8);
        int inicio = fuente.indexOf("public List<InscripcionPersonaDTO> obtenerInscripcionPorPersona");
        int fin = fuente.indexOf("private InscripcionPersonaDTO mapearInscripcionPersona", inicio);
        String metodo = fuente.substring(inicio, fin);

        assertTrue(metodo.contains("SELECT DISTINCT tp.id_persona"));
        assertFalse(metodo.contains("tbl_ficha_descriptiva_programa"));
        assertTrue(metodo.contains("CAST(NULL AS CHAR) AS programa"));
        assertFalse(metodo.contains("       NULL, "));
    }
}
