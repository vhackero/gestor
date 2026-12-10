package mx.gob.sedesol.basegestor.service.gestionescolar.v2;

import java.util.List;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.PeriodoTrayectoriaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.SemestreReferenciaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.UnidadEvaluacionCurricularV2DTO;

public interface SemestreReferenciaV2Service {
    SemestreReferenciaV2DTO calcular(String periodoEvaluado, Integer ultimoSemestreMapa,
            List<PeriodoTrayectoriaV2DTO> periodos, String corte);

    /** RN-6.9 vigente: la referencia deriva de la primera inscripción formal
     * computable de obligatorias ubicadas en la malla, no de periodos contados. */
    SemestreReferenciaV2DTO calcular(String periodoEvaluado, Integer ultimoSemestreMapa,
            List<PeriodoTrayectoriaV2DTO> periodos,
            List<UnidadEvaluacionCurricularV2DTO> unidades, String corte);
}
