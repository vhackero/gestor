package mx.gob.sedesol.gestorweb.commons.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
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

    /**
     * UD prioritarias distintas por clave, en el orden de RN 6.3 b / 4.2: mayor
     * número de reprobaciones, luego semestre del mapa ascendente, luego clave.
     */
    public static List<String> prioritariasPorClave(ResultadoEvaluacionCurricularV2DTO resultado) {
        java.util.Map<String, int[]> porClave = new java.util.LinkedHashMap<String, int[]>();
        if (resultado == null || resultado.getDecisiones() == null) return new ArrayList<String>();
        for (DecisionUnidadCurricularV2DTO decision : resultado.getDecisiones()) {
            if (decision == null || !Boolean.TRUE.equals(decision.getPrioritaria())) continue;
            String clave = StringUtils.isBlank(decision.getClave())
                    ? "ID " + decision.getIdPrograma() : decision.getClave().trim().toUpperCase();
            int reprobaciones = decision.getReprobaciones() == null ? 0 : decision.getReprobaciones().intValue();
            int semestre = decision.getSemestre() == null ? Integer.MAX_VALUE : decision.getSemestre().intValue();
            int[] actual = porClave.get(clave);
            if (actual == null) porClave.put(clave, new int[] { reprobaciones, semestre });
            else {
                actual[0] = Math.max(actual[0], reprobaciones);
                actual[1] = Math.min(actual[1], semestre);
            }
        }
        List<java.util.Map.Entry<String, int[]>> entradas = new ArrayList<java.util.Map.Entry<String, int[]>>(porClave.entrySet());
        java.util.Collections.sort(entradas, new java.util.Comparator<java.util.Map.Entry<String, int[]>>() {
            public int compare(java.util.Map.Entry<String, int[]> a, java.util.Map.Entry<String, int[]> b) {
                if (a.getValue()[0] != b.getValue()[0]) return b.getValue()[0] - a.getValue()[0];
                if (a.getValue()[1] != b.getValue()[1]) return a.getValue()[1] < b.getValue()[1] ? -1 : 1;
                return a.getKey().compareTo(b.getKey());
            }
        });
        List<String> claves = new ArrayList<String>();
        for (java.util.Map.Entry<String, int[]> entrada : entradas) claves.add(entrada.getKey());
        return claves;
    }

    /**
     * UD bloqueadas por seriación en el periodo, distintas por clave: ofertadas,
     * no habilitadas, con motivo de seriación y sin RN 6.4 como causa dominante
     * (prioridad 6.4 > 4.2 e > 6.1 > seriación). El motivo de seriación en una UD
     * sin oferta o acreditada sólo describe la relación con su antecedente.
     */
    public static List<String> bloqueadasPorSeriacion(ResultadoEvaluacionCurricularV2DTO resultado) {
        TreeSet<String> claves = new TreeSet<String>();
        if (resultado == null || resultado.getDecisiones() == null) return new ArrayList<String>(claves);
        for (DecisionUnidadCurricularV2DTO decision : resultado.getDecisiones()) {
            if (decision == null || decision.getMotivos() == null || Boolean.TRUE.equals(decision.getHabilitada())
                    || !Boolean.TRUE.equals(decision.getOfertaOrigen())) continue;
            boolean seriacion = decision.getMotivos().contains(CodigoMotivoCurricularV2.SERIACION_DIRECTA)
                    || decision.getMotivos().contains(CodigoMotivoCurricularV2.SERIACION_INDIRECTA);
            boolean rn64 = decision.getMotivos().contains(CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION)
                    || decision.getMotivos().contains(CodigoMotivoCurricularV2.REZAGO_SEVERO);
            if (!seriacion || rn64) continue;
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
