package mx.gob.sedesol.basegestor.service.impl.gestionescolar;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.utils.InscripcionUtils;

/**
 * RN 7.1 / 7.1.1 para la selección de optativas (validación y Simulador):
 * - máximo una optativa que se inscribe por primera vez en cada bloque del periodo
 *   (los recursamientos y sustituciones de adeudos se evalúan aparte, RN 7.1);
 * - la misma UD no se repite;
 * - mientras falten requeridas, las optativas no rebasan los ocho espacios:
 *   acreditadas + reprobadas con adeudo + en curso, por clave, más las nuevas.
 */
public final class ReglaOptativasRn711 {

    static final int ESPACIOS_REQUERIDOS = 8;

    private ReglaOptativasRn711() {
    }

    public static void validar(AsistenteInscripcionContextoDTO fuente, List<UnidadDecisionInscripcionDTO> seleccion,
            ResultadoSimulacionDTO resultado) {
        if (seleccion == null || resultado == null) return;
        Set<String> acreditadas = new LinkedHashSet<String>();
        Set<String> ocupadas = new LinkedHashSet<String>();
        List<UnidadDecisionInscripcionDTO> universo = fuente == null ? null
                : (fuente.getUnidadesMapaPlan() != null && !fuente.getUnidadesMapaPlan().isEmpty()
                        ? fuente.getUnidadesMapaPlan() : fuente.getUnidades());
        if (universo != null) {
            for (UnidadDecisionInscripcionDTO unidad : universo) {
                if (!esOptativa(unidad) || unidad.getClave() == null) continue;
                String clave = unidad.getClave().trim();
                if (esAcreditada(unidad)) {
                    acreditadas.add(clave);
                    ocupadas.add(clave);
                } else if (esReprobada(unidad) || esEnCurso(unidad)) {
                    ocupadas.add(clave);
                }
            }
        }
        Map<String, List<String>> nuevasPorBloque = new LinkedHashMap<String, List<String>>();
        Map<String, Integer> porClave = new LinkedHashMap<String, Integer>();
        Set<String> nuevas = new LinkedHashSet<String>();
        for (UnidadDecisionInscripcionDTO unidad : seleccion) {
            if (!esOptativa(unidad) || unidad.getClave() == null) continue;
            String clave = unidad.getClave().trim();
            porClave.put(clave, Integer.valueOf((porClave.containsKey(clave) ? porClave.get(clave).intValue() : 0) + 1));
            if (ocupadas.contains(clave) || esReprobada(unidad) || esEnCurso(unidad)) continue; // recursamiento: aparte
            nuevas.add(clave);
            String bloque = String.valueOf(unidad.getBloque());
            if (!nuevasPorBloque.containsKey(bloque)) nuevasPorBloque.put(bloque, new ArrayList<String>());
            nuevasPorBloque.get(bloque).add(clave);
        }
        for (Map.Entry<String, List<String>> entrada : nuevasPorBloque.entrySet()) {
            if (entrada.getValue().size() <= 1) continue;
            resultado.getMotivos().add(new MotivoDecisionDTO("OPTATIVA_DUPLICADA_EN_BLOQUE", "ALTA",
                    "Más de una optativa nueva en el bloque",
                    "RN 7.1: en cada bloque del periodo solo puedes inscribir una optativa por primera vez; en el bloque "
                            + entrada.getKey() + " seleccionaste " + String.join(", ", entrada.getValue())
                            + ". Los recursamientos de optativas reprobadas se cuentan aparte.",
                    "Deja una sola optativa nueva en ese bloque.", Boolean.TRUE));
        }
        for (Map.Entry<String, Integer> entrada : porClave.entrySet()) {
            if (entrada.getValue().intValue() <= 1) continue;
            resultado.getMotivos().add(new MotivoDecisionDTO("OPTATIVA_MISMA_CLAVE", "ALTA",
                    "UD optativa repetida", "La UD optativa " + entrada.getKey() + " fue seleccionada "
                            + entrada.getValue() + " veces. Clave: " + entrada.getKey() + ".",
                    "Sustituye las repeticiones por otra UD válida.", Boolean.TRUE));
        }
        if (acreditadas.size() < ESPACIOS_REQUERIDOS && ocupadas.size() + nuevas.size() > ESPACIOS_REQUERIDOS) {
            int disponibles = Math.max(0, ESPACIOS_REQUERIDOS - ocupadas.size());
            resultado.getMotivos().add(new MotivoDecisionDTO("OPTATIVAS_REQUERIDAS_SIN_ESPACIO", "ALTA",
                    "Se rebasan los ocho espacios de optativas",
                    "RN 7.1.1: tienes " + ocupadas.size() + " de 8 espacios de optativas requeridas ocupados (acreditadas,"
                            + " reprobadas con adeudo y en curso); solo puedes inscribir " + disponibles
                            + (disponibles == 1 ? " optativa nueva." : " optativas nuevas."),
                    "Retira optativas nuevas hasta no rebasar los ocho espacios.", Boolean.TRUE));
        }
    }

    private static boolean esOptativa(UnidadDecisionInscripcionDTO unidad) {
        return unidad != null && unidad.getTipoUd() != null && InscripcionUtils.esMateriaOptativa(unidad.getTipoUd());
    }

    private static boolean esAcreditada(UnidadDecisionInscripcionDTO unidad) {
        String estatus = normalizar(unidad.getEstatusHistorico());
        return estatus.equals("ACREDITADA") || estatus.equals("APROBADA") || estatus.equals("REGULARIZADA");
    }

    private static boolean esReprobada(UnidadDecisionInscripcionDTO unidad) {
        String estatus = normalizar(unidad.getEstatusHistorico());
        return estatus.contains("NO_ACREDIT") || estatus.contains("REPROB");
    }

    private static boolean esEnCurso(UnidadDecisionInscripcionDTO unidad) {
        String periodo = normalizar(unidad.getEstatusPeriodo());
        return periodo.equals("EN_CURSO") || periodo.equals("EN CURSO");
    }

    private static String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase().replace(' ', '_');
    }
}
