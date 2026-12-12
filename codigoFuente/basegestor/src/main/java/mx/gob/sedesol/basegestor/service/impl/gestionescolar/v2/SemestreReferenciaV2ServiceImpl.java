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
        registrarPeriodosDeBajaTemporal(resultado, periodos, periodoEvaluado);
        List<DetalleComputable> computables = new ArrayList<DetalleComputable>();
        for (UnidadEvaluacionCurricularV2DTO unidad : unidades) {
            if (!esObligatoria(unidad) || unidad.getSemestre() == null) continue;
            IntentoAcreditacionUnidadV2DTO primero = primerIntentoComputable(unidad, periodoEvaluado, periodos);
            if (primero == null) continue;
            computables.add(new DetalleComputable(unidad, primero));
        }
        Collections.sort(computables, new Comparator<DetalleComputable>() {
            @Override public int compare(DetalleComputable izquierda, DetalleComputable derecha) {
                int semestre = derecha.unidad.getSemestre().compareTo(izquierda.unidad.getSemestre());
                if (semestre != 0) return semestre;
                int periodo = derecha.intento.getPeriodo().compareTo(izquierda.intento.getPeriodo());
                if (periodo != 0) return periodo;
                return clave(izquierda.unidad).compareTo(clave(derecha.unidad));
            }
        });
        int maximo = 0;
        for (DetalleComputable computable : computables) {
            maximo = Math.max(maximo, computable.unidad.getSemestre().intValue());
            resultado.getPeriodosContados().add(detalle(computable.unidad, computable.intento));
        }
        if (maximo == 0) resultado.getPeriodosExcluidos().add("SIN_INSCRIPCION_OBLIGATORIA_COMPUTABLE");
        resultado.setValor(Integer.valueOf(Math.min(ultimoSemestreMapa.intValue(), maximo + 1)));
        resultado.setEstado("DISPONIBLE");
        resultado.setCalidadDato("VERIFICADA");
        return resultado;
    }

    private void registrarPeriodosDeBajaTemporal(SemestreReferenciaV2DTO resultado,
            List<PeriodoTrayectoriaV2DTO> periodos, String periodoEvaluado) {
        if (periodos == null) return;
        for (PeriodoTrayectoriaV2DTO periodo : periodos) {
            if (periodo != null && esPeriodo(periodo.getPeriodo())
                    && periodo.getPeriodo().compareTo(periodoEvaluado) < 0
                    && Boolean.TRUE.equals(periodo.getBajaTemporalCompleta())) {
                resultado.getPeriodosExcluidos().add(periodo.getPeriodo() + ":BAJA_TEMPORAL");
            }
        }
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
        return intento.getPeriodo() + ":" + clave(unidad)
                + ":S" + unidad.getSemestre();
    }
    private static String clave(UnidadEvaluacionCurricularV2DTO unidad) {
        return unidad.getClave() == null ? String.valueOf(unidad.getIdPrograma()) : unidad.getClave();
    }
    private static final class DetalleComputable {
        private final UnidadEvaluacionCurricularV2DTO unidad;
        private final IntentoAcreditacionUnidadV2DTO intento;
        private DetalleComputable(UnidadEvaluacionCurricularV2DTO unidad, IntentoAcreditacionUnidadV2DTO intento) {
            this.unidad = unidad; this.intento = intento;
        }
    }
    private boolean esPeriodo(String valor) { return valor != null && valor.matches("\\d{4}-[12]"); }
}
