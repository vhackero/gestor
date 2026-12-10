package mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.PeriodoTrayectoriaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.SemestreReferenciaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.UnidadEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.IntentoAcreditacionUnidadV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoIntentoAcreditacionV2;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.SemestreReferenciaV2Service;

@Service("semestreReferenciaV2Service")
public class SemestreReferenciaV2ServiceImpl implements SemestreReferenciaV2Service {
    @Override
    public SemestreReferenciaV2DTO calcular(String periodoEvaluado, Integer ultimoSemestreMapa,
            List<PeriodoTrayectoriaV2DTO> periodos, String corte) {
        SemestreReferenciaV2DTO resultado = new SemestreReferenciaV2DTO();
        resultado.setFuente("INSCRIPCION_FORMAL_Y_EVENTOS");
        resultado.setCorte(corte);
        if (!esPeriodo(periodoEvaluado) || ultimoSemestreMapa == null || ultimoSemestreMapa.intValue() < 1 || periodos == null) {
            resultado.getPeriodosExcluidos().add("CONTEXTO:INSUFICIENTE");
            return resultado;
        }
        if (periodos.isEmpty()) {
            resultado.getPeriodosExcluidos().add("SIN_INSCRIPCION");
            resultado.setEstado("PARCIAL");
            resultado.setCalidadDato("NO_DISPONIBLE");
            return resultado;
        }
        List<PeriodoTrayectoriaV2DTO> ordenados = new ArrayList<PeriodoTrayectoriaV2DTO>(periodos);
        Collections.sort(ordenados, new Comparator<PeriodoTrayectoriaV2DTO>() { public int compare(PeriodoTrayectoriaV2DTO a, PeriodoTrayectoriaV2DTO b) { return valor(a).compareTo(valor(b)); } private String valor(PeriodoTrayectoriaV2DTO p) { return p == null || p.getPeriodo() == null ? "" : p.getPeriodo(); } });
        int contados = 0;
        boolean inferida = false;
        for (PeriodoTrayectoriaV2DTO periodo : ordenados) {
            if (periodo == null || !esPeriodo(periodo.getPeriodo()) || periodo.getPeriodo().compareTo(periodoEvaluado) >= 0) continue;
            if (Boolean.TRUE.equals(periodo.getBajaTemporalCompleta())) { resultado.getPeriodosExcluidos().add(periodo.getPeriodo() + ":BAJA_TEMPORAL"); continue; }
            // RN-6.9 cuenta la inscripción formal; no exige resultado final.
            if (Boolean.TRUE.equals(periodo.getParticipacionGrupo()) || Boolean.TRUE.equals(periodo.getInscripcionFormal())) {
                resultado.getPeriodosContados().add(periodo.getPeriodo()); contados++; continue;
            }
            resultado.getPeriodosExcluidos().add(periodo.getPeriodo() + ":SIN_INSCRIPCION");
        }
        resultado.setValor(Integer.valueOf(Math.min(ultimoSemestreMapa.intValue(), 1 + contados)));
        resultado.setEstado(inferida ? "PARCIAL" : "DISPONIBLE");
        resultado.setCalidadDato(inferida ? "INFERIDA" : "VERIFICADA");
        return resultado;
    }

    @Override
    public SemestreReferenciaV2DTO calcular(String periodoEvaluado, Integer ultimoSemestreMapa,
            List<PeriodoTrayectoriaV2DTO> periodos, List<UnidadEvaluacionCurricularV2DTO> unidades,
            String corte) {
        SemestreReferenciaV2DTO resultado = new SemestreReferenciaV2DTO();
        resultado.setFuente("HISTORIAL_OBLIGATORIAS_INSCRIPCION_FORMAL");
        resultado.setCorte(corte);
        if (!esPeriodo(periodoEvaluado) || ultimoSemestreMapa == null || ultimoSemestreMapa.intValue() < 1
                || unidades == null) {
            resultado.getPeriodosExcluidos().add("CONTEXTO:INSUFICIENTE");
            return resultado;
        }
        int maximo = 0;
        for (UnidadEvaluacionCurricularV2DTO unidad : unidades) {
            if (!esObligatoria(unidad) || unidad.getSemestre() == null) continue;
            IntentoAcreditacionUnidadV2DTO primero = primerIntentoComputable(unidad, periodoEvaluado, periodos);
            if (primero == null) continue;
            maximo = Math.max(maximo, unidad.getSemestre().intValue());
            resultado.getPeriodosContados().add(detalle(unidad, primero));
        }
        Collections.sort(resultado.getPeriodosContados());
        if (maximo == 0) resultado.getPeriodosExcluidos().add("SIN_INSCRIPCION_OBLIGATORIA_COMPUTABLE");
        resultado.setValor(Integer.valueOf(Math.min(ultimoSemestreMapa.intValue(), maximo + 1)));
        resultado.setEstado("DISPONIBLE");
        resultado.setCalidadDato("VERIFICADA");
        return resultado;
    }

    private IntentoAcreditacionUnidadV2DTO primerIntentoComputable(UnidadEvaluacionCurricularV2DTO unidad,
            String periodoEvaluado, List<PeriodoTrayectoriaV2DTO> periodos) {
        IntentoAcreditacionUnidadV2DTO primero = null;
        if (unidad.getIntentosAcreditacion() == null) return null;
        for (IntentoAcreditacionUnidadV2DTO intento : unidad.getIntentosAcreditacion()) {
            if (!esIntentoComputable(intento, periodoEvaluado, periodos)) continue;
            if (primero == null || intento.getPeriodo().compareTo(primero.getPeriodo()) < 0) primero = intento;
        }
        return primero;
    }

    private boolean esIntentoComputable(IntentoAcreditacionUnidadV2DTO intento, String periodoEvaluado,
            List<PeriodoTrayectoriaV2DTO> periodos) {
        if (intento == null || !esPeriodo(intento.getPeriodo()) || intento.getPeriodo().compareTo(periodoEvaluado) >= 0)
            return false;
        if (intento.getEstado() == null || intento.getEstado() == EstadoIntentoAcreditacionV2.NO_CURSADA
                || intento.getEstado() == EstadoIntentoAcreditacionV2.NO_INSCRITA
                || intento.getEstado() == EstadoIntentoAcreditacionV2.BAJA_TEMPORAL) return false;
        // NO_DETERMINADO describe el resultado, no necesariamente la ausencia
        // de inscripción. Si la participación formal existe, RN-6.9 la cuenta.
        // La única excepción es el pendiente interbloque que nunca se confirmó.
        if (intento.getEvidenciaFuente() != null
                && intento.getEvidenciaFuente().contains("PENDIENTE_POR_SERIACION_NO_CONFIRMADO")) return false;
        return !periodoConBajaTemporalCompleta(intento.getPeriodo(), periodos);
    }

    private boolean periodoConBajaTemporalCompleta(String periodo, List<PeriodoTrayectoriaV2DTO> periodos) {
        if (periodos == null) return false;
        for (PeriodoTrayectoriaV2DTO actual : periodos) {
            if (actual != null && periodo.equals(actual.getPeriodo())
                    && Boolean.TRUE.equals(actual.getBajaTemporalCompleta())) return true;
        }
        return false;
    }

    private boolean esObligatoria(UnidadEvaluacionCurricularV2DTO unidad) {
        return unidad != null && unidad.getTipoUd() != null
                && unidad.getTipoUd().trim().toUpperCase().contains("OBLIGATORIA");
    }

    private String detalle(UnidadEvaluacionCurricularV2DTO unidad, IntentoAcreditacionUnidadV2DTO intento) {
        return intento.getPeriodo() + ":" + (unidad.getClave() == null ? unidad.getIdPrograma() : unidad.getClave())
                + ":S" + unidad.getSemestre();
    }
    private boolean esPeriodo(String valor) { return valor != null && valor.matches("\\d{4}-[12]"); }
}
