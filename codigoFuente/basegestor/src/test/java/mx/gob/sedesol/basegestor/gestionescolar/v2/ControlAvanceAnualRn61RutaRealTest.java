package mx.gob.sedesol.basegestor.gestionescolar.v2;

import static org.testng.Assert.assertEquals;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoControlAvanceAnualV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.AsistenteCurricularV2FacadeImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.ContextoEvaluacionCurricularV2AdapterImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.EvaluacionCurricularV2ServiceImpl;

/**
 * RN 6.1 por la ruta real del Asistente (adaptador + motor). Con periodoNormativo
 * asignado, una UD de 5.º ofertada activa CTR-01:
 * - 1.º–4.º acreditadas y una UD seriada acreditada → acceso ordinario (antes la
 *   seriación global bloqueaba "por restricción concurrente");
 * - 1.º–4.º acreditadas con RN 6.4 activa → acceso ordinario (RN 6.4, último párrafo);
 * - obligatoria de 1.º–4.º pendiente → requiere evaluar avance condicionado.
 */
public class ControlAvanceAnualRn61RutaRealTest {

    @Test
    public void seriacionDeUnaUdAcreditadaNoBloqueaElAccesoOrdinario() throws Exception {
        List<UnidadDecisionInscripcionDTO> mapa = base("Aprobada");
        ResultadoEvaluacionCurricularV2DTO resultado = evaluar(mapa);
        assertEquals(resultado.getEvaluacionCargaAcademica().getEstadoControlAvanceAnual(),
                EstadoControlAvanceAnualV2.ACCESO_ORDINARIO_PROCEDE_EN_SOMBRA);
    }

    @Test
    public void conRn64YPrimerosCuatroSemestresAcreditadosQuintoTieneAccesoOrdinario() throws Exception {
        List<UnidadDecisionInscripcionDTO> mapa = base("Aprobada");
        for (int i = 0; i < 4; i++) mapa.add(unidad(900L + i, "OPTREP0" + i, "Optativa", 2, "Reprobada", false));
        ResultadoEvaluacionCurricularV2DTO resultado = evaluar(mapa);
        assertEquals(resultado.getEvaluacionCargaAcademica().getAplicaRn64(), Boolean.TRUE);
        assertEquals(resultado.getEvaluacionCargaAcademica().getEstadoControlAvanceAnual(),
                EstadoControlAvanceAnualV2.ACCESO_ORDINARIO_PROCEDE_EN_SOMBRA);
    }

    @Test
    public void obligatoriaPendienteDeCuartoRequiereEvaluarAvanceCondicionado() throws Exception {
        List<UnidadDecisionInscripcionDTO> mapa = base("No inscrita");
        ResultadoEvaluacionCurricularV2DTO resultado = evaluar(mapa);
        assertEquals(resultado.getEvaluacionCargaAcademica().getEstadoControlAvanceAnual(),
                EstadoControlAvanceAnualV2.REQUIERE_EVALUACION_AVANCE_CONDICIONADO);
    }

    private List<UnidadDecisionInscripcionDTO> base(String estatusCuarto) {
        List<UnidadDecisionInscripcionDTO> mapa = new ArrayList<UnidadDecisionInscripcionDTO>();
        mapa.add(unidad(1L, "OBLUNO01", "Obligatoria", 1, "Aprobada", false));
        UnidadDecisionInscripcionDTO seriada = unidad(2L, "OBLDOS02", "Obligatoria", 2, "Aprobada", false);
        seriada.getRequiere().add(new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.RelacionSeriacionDTO(1L, "OBLUNO01", "Unidad", 1, 1));
        mapa.add(seriada);
        mapa.add(unidad(3L, "OBLTRE03", "Obligatoria", 3, "Aprobada", false));
        mapa.add(unidad(4L, "OBLCUA04", "Obligatoria", 4, estatusCuarto, false));
        mapa.add(unidad(5L, "OBLCIN05", "Obligatoria", 5, "No inscrita", true));
        return mapa;
    }

    private ResultadoEvaluacionCurricularV2DTO evaluar(List<UnidadDecisionInscripcionDTO> mapa) throws Exception {
        InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
        persona.setIdPersona(91L);
        persona.setIdPlan(12L);
        InscripcionContextoDTO inscripcion = new InscripcionContextoDTO();
        inscripcion.setInscripcionPersona(persona);
        AsistenteInscripcionContextoDTO asistente = new AsistenteInscripcionContextoDTO();
        asistente.setContextoBase(inscripcion);
        asistente.setPeriodoActivo("2027-1");
        asistente.setCreditosTotalesPlan(Integer.valueOf(390));
        asistente.setUnidades(new ArrayList<UnidadDecisionInscripcionDTO>(mapa));
        asistente.setUnidadesMapaPlan(mapa);
        asistente.setImpedimentosAvanceV2(new ArrayList<String>());
        AsistenteCurricularV2FacadeImpl fachada = new AsistenteCurricularV2FacadeImpl();
        inyectar(fachada, "adaptadorEvaluacion", new ContextoEvaluacionCurricularV2AdapterImpl());
        inyectar(fachada, "evaluadorCurricular", new EvaluacionCurricularV2ServiceImpl());
        return fachada.evaluarSombra(asistente);
    }

    private UnidadDecisionInscripcionDTO unidad(Long id, String clave, String tipo, int semestre, String estatus,
            boolean ofertada) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(id);
        unidad.setClave(clave);
        unidad.setNombre("Unidad " + clave);
        unidad.setTipoUd(tipo);
        unidad.setSemestre(Integer.valueOf(semestre));
        unidad.setBloque(Integer.valueOf(1));
        unidad.setCreditos(Integer.valueOf(8));
        unidad.setEstatusHistorico(estatus);
        unidad.setOfertada(Boolean.valueOf(ofertada));
        return unidad;
    }

    private void inyectar(Object objetivo, String nombre, Object valor) throws Exception {
        Field campo = objetivo.getClass().getDeclaredField(nombre);
        campo.setAccessible(true);
        campo.set(objetivo, valor);
    }
}
