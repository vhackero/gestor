package mx.gob.sedesol.basegestor.service.gestionescolar.v2;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;

/**
 * Complementa un contexto sólo para pruebas autorizadas. No consulta ni
 * persiste datos escolares y permanece inactivo sin una bandera JVM explícita.
 */
public interface EscenariosPruebaCurricularV2Service {

    void aplicar(ContextoEvaluacionCurricularV2DTO contexto);
}
