package mx.gob.sedesol.basegestor.gestionescolar.v2;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

import java.util.ArrayList;

import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.ContextoEvaluacionCurricularV2AdapterImpl;

/** RN 6.1: el adaptador del Asistente asigna periodoNormativo = periodo objetivo de la consulta. */
public class PeriodoNormativoAdaptadorTest {

    @Test
    public void consultaUsaElPeriodoActivoYCursamientoElSiguiente() {
        assertEquals(construir("2027-1", false), "2027-1");
        assertEquals(construir("2026-2", true), "2027-1");
        assertEquals(construir("2027-1", true), "2027-2");
        assertNull(construir(null, false));
    }

    private String construir(String periodo, boolean cursamiento) {
        AsistenteInscripcionContextoDTO asistente = new AsistenteInscripcionContextoDTO();
        asistente.setContextoBase(new InscripcionContextoDTO());
        asistente.setPeriodoActivo(periodo);
        asistente.setInscripcionVigente(Boolean.valueOf(cursamiento));
        asistente.setUnidades(new ArrayList<UnidadDecisionInscripcionDTO>());
        return new ContextoEvaluacionCurricularV2AdapterImpl().construirDesdeAsistente(asistente).getPeriodoNormativo();
    }
}
