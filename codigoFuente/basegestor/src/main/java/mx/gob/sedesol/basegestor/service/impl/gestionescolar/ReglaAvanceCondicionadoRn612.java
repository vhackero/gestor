package mx.gob.sedesol.basegestor.service.impl.gestionescolar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * RN 6.1.2 con la carga elegida, común a "Validar selección" (Simulador V2) y a la
 * validación final: si la selección incluye UD de 5.º en avance condicionado, las
 * pendientes ofertadas (reprobadas, pendientes por baja y obligatorias de 1.º a 4.º)
 * deben incluirse (6.1.2 d) y el antecedente de cada UD de 5.º debe estar acreditado
 * (6.1.2 b). La carga máxima la valida RN 4.2. Requiere el resultado V2 de la selección.
 */
public final class ReglaAvanceCondicionadoRn612 {

    public static final String SERIACION_QUINTO = "AVANCE_CONDICIONADO_SERIACION_QUINTO";

    private ReglaAvanceCondicionadoRn612() {
    }

    public static void validar(AsistenteInscripcionContextoDTO contexto, List<Long> idsSeleccionados,
            ResultadoSimulacionDTO resultado) {
        ResultadoEvaluacionCurricularV2DTO v2 = resultado == null ? null : resultado.getEvaluacionCurricularV2();
        if (v2 == null || v2.getEvaluacionCargaAcademica() == null || contexto == null || contexto.getUnidades() == null) return;
        EvaluacionCargaAcademicaV2DTO control = v2.getEvaluacionCargaAcademica();
        if (!Boolean.TRUE.equals(control.getAplicaCtr01()) || Boolean.TRUE.equals(control.getAccesoOrdinarioQuinto())
                || Boolean.TRUE.equals(control.getAplicaRn64())) return;
        Set<Long> seleccion = new HashSet<Long>(idsSeleccionados == null ? Collections.<Long>emptyList() : idsSeleccionados);
        List<UnidadDecisionInscripcionDTO> quintoSeleccionadas = new ArrayList<UnidadDecisionInscripcionDTO>();
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades())
            if (unidad != null && unidad.getUdId() != null && seleccion.contains(unidad.getUdId())
                    && Integer.valueOf(5).equals(unidad.getSemestre()))
                quintoSeleccionadas.add(unidad);
        if (quintoSeleccionadas.isEmpty()) return;
        Map<Long, DecisionUnidadCurricularV2DTO> decisiones = new HashMap<Long, DecisionUnidadCurricularV2DTO>();
        for (DecisionUnidadCurricularV2DTO decision : v2.getDecisiones())
            if (decision != null && decision.getIdPrograma() != null) decisiones.put(decision.getIdPrograma(), decision);
        Set<Long> pendientes611 = new HashSet<Long>(control.getObligatoriasPendientesRn611());
        Map<String, Boolean> pendientesOfertadas = new LinkedHashMap<String, Boolean>();
        for (UnidadDecisionInscripcionDTO unidad : contexto.getUnidades()) {
            if (unidad == null || unidad.getUdId() == null || !Boolean.TRUE.equals(unidad.getOfertada())
                    || unidad.getClave() == null) continue;
            DecisionUnidadCurricularV2DTO decision = decisiones.get(unidad.getUdId());
            boolean regularizacion = decision != null && decision.getMotivos() != null
                    && (decision.getMotivos().contains(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA)
                            || decision.getMotivos().contains(CodigoMotivoCurricularV2.BAJA_PARCIAL));
            if (!regularizacion && !pendientes611.contains(unidad.getUdId())) continue;
            String clave = unidad.getClave().trim();
            boolean incluida = seleccion.contains(unidad.getUdId());
            pendientesOfertadas.put(clave, Boolean.valueOf(Boolean.TRUE.equals(pendientesOfertadas.get(clave)) || incluida));
        }
        List<String> omitidas = new ArrayList<String>();
        for (Map.Entry<String, Boolean> entrada : pendientesOfertadas.entrySet())
            if (!Boolean.TRUE.equals(entrada.getValue())) omitidas.add(entrada.getKey());
        if (!omitidas.isEmpty()) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    CodigoMotivoCurricularV2.PENDIENTE_OMITIDA_AVANCE_CONDICIONADO.name(),
                    "ALTA",
                    "Pendientes ofertadas omitidas (RN 6.1.2)",
                    "Para inscribir UD de 5.º debes incluir primero tus pendientes ofertadas: " + String.join(", ", omitidas) + ".",
                    "Incluye esas UD antes que las de 5.º.",
                    Boolean.TRUE));
        }
        Set<String> sinAntecedente = new LinkedHashSet<String>();
        for (String decisionUd : control.getDecisionesPorUdQuintoRn61()) {
            String[] partes = decisionUd.split(":");
            if (partes.length < 2 || !partes[1].startsWith("NO_PROCEDE_POR_SERIACION")) continue;
            for (UnidadDecisionInscripcionDTO unidad : quintoSeleccionadas)
                if (partes[0].equals(String.valueOf(unidad.getUdId()))) sinAntecedente.add(unidad.getClave());
        }
        if (!sinAntecedente.isEmpty()) {
            resultado.getMotivos().add(new MotivoDecisionDTO(
                    SERIACION_QUINTO,
                    "ALTA",
                    "UD de 5.º sin antecedente acreditado (RN 6.1.2)",
                    "No procede inscribir " + String.join(", ", sinAntecedente)
                            + " porque su UD antecedente no está acreditada (RN 6.1.2 b).",
                    "Retírala de la selección.",
                    Boolean.TRUE));
        }
    }
}
