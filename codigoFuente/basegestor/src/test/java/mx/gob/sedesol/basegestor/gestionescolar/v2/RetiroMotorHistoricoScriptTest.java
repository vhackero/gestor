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
        assertTrue(script.contains("sin la opcion `--force`"));
        assertTrue(script.contains("privilegio CREATE ROUTINE"));
        for (String tabla : tablasHistoricas()) assertTrue(script.contains(tabla), "Falta en R102: " + tabla);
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

    private String[] tablasHistoricas() {
        return new String[] { "cat_accion_operativa", "cat_criterio_operativo",
                "cat_mensaje_institucional_contextual", "cat_motivo_restriccion", "cat_tipo_caso_academico",
                "cat_viabilidad_tecnica", "rel_patron_accion_operativa", "rel_patron_caso_academico",
                "rel_patron_criterio_operativo", "rel_patron_mensaje_contextual", "tbl_caso_academico_operativo",
                "tbl_caso_bitacora", "tbl_caso_diagnostico", "tbl_caso_dictamen", "tbl_caso_evidencia",
                "tbl_caso_patron_aplicado", "tbl_caso_similar", "tbl_caso_ud_relacionada" };
    }
}
