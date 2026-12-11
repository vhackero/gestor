package mx.gob.sedesol.gestorweb.commons.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * Cálculos compartidos por el Hub y el Asistente sobre las decisiones V2 del
 * periodo. La identidad curricular es la clave dentro del plan: la misma UD
 * publicada en B1 y B2 cuenta una vez.
 */
public final class IdentidadCurricularV2Util {

    private IdentidadCurricularV2Util() {
    }

    /** UD prioritarias distintas por clave, en orden alfabético de clave. */
    public static List<String> prioritariasPorClave(ResultadoEvaluacionCurricularV2DTO resultado) {
        TreeSet<String> claves = new TreeSet<String>();
        if (resultado == null || resultado.getDecisiones() == null) return new ArrayList<String>(claves);
        for (DecisionUnidadCurricularV2DTO decision : resultado.getDecisiones()) {
            if (decision == null || !Boolean.TRUE.equals(decision.getPrioritaria())) continue;
            claves.add(StringUtils.isBlank(decision.getClave())
                    ? "ID " + decision.getIdPrograma() : decision.getClave().trim().toUpperCase());
        }
        return new ArrayList<String>(claves);
    }

    /** Abreviatura ordinal de semestre: 1.er, 2.º, 3.er, 4.º … */
    public static String ordinalSemestre(int semestre) {
        return semestre + (semestre == 1 || semestre == 3 ? ".er" : ".º");
    }

    /** Une textos como "A", "A y B" o "A, B y C". */
    public static String unir(List<String> textos) {
        if (textos == null || textos.isEmpty()) return "";
        if (textos.size() == 1) return textos.get(0);
        return StringUtils.join(textos.subList(0, textos.size() - 1), ", ") + " y " + textos.get(textos.size() - 1);
    }
}
