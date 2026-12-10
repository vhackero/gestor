package mx.gob.sedesol.basegestor.gestionescolar.v2;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.testng.annotations.Test;

/** Evita que R102 considere al procedimiento temporal como una rutina externa. */
public class RetiroMotorHistoricoScriptTest {

    @Test
    public void r102ExcluyeElProcedimientoTemporalDeLaBusquedaDeRutinas() throws Exception {
        String script = new String(Files.readAllBytes(
                Paths.get("../bd/R102_retiro_motor_historico.sql")), StandardCharsets.UTF_8);

        assertTrue(script.contains("AND routine_name <> 'validar_retiro_motor_historico'"));
        assertEquals(contar(script, "DROP PROCEDURE IF EXISTS validar_retiro_motor_historico;"), 2,
                "R102 limpia el procedimiento despues de una validacion exitosa y deja una limpieza defensiva final.");
    }

    private int contar(String texto, String fragmento) {
        int total = 0;
        int indice = texto.indexOf(fragmento);
        while (indice >= 0) {
            total++;
            indice = texto.indexOf(fragmento, indice + fragmento.length());
        }
        return total;
    }
}
