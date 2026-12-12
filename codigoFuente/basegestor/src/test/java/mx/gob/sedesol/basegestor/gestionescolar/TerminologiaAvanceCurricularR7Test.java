package mx.gob.sedesol.basegestor.gestionescolar;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.testng.annotations.Test;

/**
 * R7 (glosario AA-01/AA-02): "Avance curricular" es cumplimiento por UD y
 * créditos acreditados, no el semestre de referencia. El escenario mínimo de
 * la Proyección usaba "avance curricular" para referirse al semestre.
 */
public class TerminologiaAvanceCurricularR7Test {

    @Test
    public void escenarioMinimoUsaSemestreDeReferencia() throws Exception {
        String fuente = new String(Files.readAllBytes(Paths.get(
                "src/main/java/mx/gob/sedesol/basegestor/service/impl/gestionescolar/AsistenteInscripcionServiceImpl.java")),
                StandardCharsets.UTF_8);
        assertFalse(fuente.contains("UD obligatorias correspondientes al avance curricular"));
        assertTrue(fuente.contains("UD obligatorias del semestre de referencia"));
    }
}
