package mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.AsistenteCurricularV2Facade;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ContextoEvaluacionCurricularV2Adapter;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.EvaluacionCurricularV2Service;

/** Fachada de lectura del Motor Curricular V2. */
@Service("asistenteCurricularV2Facade")
public class AsistenteCurricularV2FacadeImpl implements AsistenteCurricularV2Facade {

    @Autowired
    private ContextoEvaluacionCurricularV2Adapter adaptadorEvaluacion;

    @Autowired
    private EvaluacionCurricularV2Service evaluadorCurricular;

    @Override
    public ResultadoEvaluacionCurricularV2DTO evaluarSombra(AsistenteInscripcionContextoDTO contexto) {
        ContextoEvaluacionCurricularV2DTO contextoV2 = adaptadorEvaluacion.construirDesdeAsistente(contexto);
        return evaluadorCurricular.evaluarSombra(contextoV2);
    }
}
