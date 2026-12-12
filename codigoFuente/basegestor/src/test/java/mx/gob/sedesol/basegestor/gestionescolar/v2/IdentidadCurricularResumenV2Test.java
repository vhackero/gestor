package mx.gob.sedesol.basegestor.gestionescolar.v2;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.AsistenteCurricularV2FacadeImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.ContextoEvaluacionCurricularV2AdapterImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.EvaluacionCurricularV2ServiceImpl;

/**
 * Bloque 16, pendiente 1. En el plan, cada optativa se publica con un
 * id_programa por bloque (B1 y B2). La identidad curricular es la clave dentro
 * del plan: el resumen V2 no debe contar dos veces la misma optativa ni el
 * mismo adeudo. Ruta pública: fachada del Asistente con adaptador y motor reales.
 */
public class IdentidadCurricularResumenV2Test {

    @Test
    public void optativaPublicadaEnAmbosBloquesCuentaUnaVezEnTodoElResumen() throws Exception {
        List<UnidadDecisionInscripcionDTO> mapa = new ArrayList<UnidadDecisionInscripcionDTO>();
        mapa.add(unidad(1L, "OBLUNO01", "Obligatoria", "Aprobada", 8, 1, 1));
        mapa.add(unidad(2L, "OBLDOS02", "Obligatoria", "Aprobada", 8, 1, 2));
        mapa.add(unidad(3L, "OBLTRE03", "Obligatoria", "Reprobada", 8, 2, 1));
        mapa.add(unidad(4L, "OBLCUA04", "Obligatoria", "No inscrita", 8, 3, 1));
        // Optativa acreditada, publicada en B1 y en B2 con id_programa distinto.
        mapa.add(unidad(10L, "USTAPREN", "Optativa", "Aprobada", 6, 1, 1));
        mapa.add(unidad(11L, "USTAPREN", "Optativa", "Aprobada", 6, 1, 2));
        // Optativa reprobada con adeudo vigente, también publicada en ambos bloques.
        mapa.add(unidad(20L, "PRINVEST", "Optativa", "Reprobada", 6, 1, 1));
        mapa.add(unidad(21L, "PRINVEST", "Optativa", "Reprobada", 6, 1, 2));
        // Optativa del catálogo nunca inscrita.
        mapa.add(unidad(30L, "BAIDOCUM", "Optativa", "No inscrita", 6, 3, 1));
        mapa.add(unidad(31L, "BAIDOCUM", "Optativa", "No inscrita", 6, 3, 2));

        ResultadoEvaluacionCurricularV2DTO resultado = fachada().evaluarSombra(asistente(mapa));

        assertEquals(resultado.getUnidadesAcreditadas(), Integer.valueOf(3), "2 obligatorias + 1 optativa");
        assertEquals(resultado.getCreditosAcreditados(), Integer.valueOf(22), "8 + 8 + 6");
        assertEquals(resultado.getCreditosTotalesPlan(), Integer.valueOf(390));
        // Total del plan = obligatorias del plan + optativas requeridas (mín. 8 y las disponibles).
        assertEquals(resultado.getTotalUnidadesPlan(), Integer.valueOf(4 + 3));
        assertEquals(resultado.getObligatoriasAcreditadas(), Integer.valueOf(2));
        assertEquals(resultado.getObligatoriasRequeridas(), Integer.valueOf(4));
        assertEquals(resultado.getOptativasRequeridasAcreditadas(), Integer.valueOf(1));
        assertEquals(resultado.getOptativasAdicionalesAcreditadas(), Integer.valueOf(0));
        // N4: OBLTRE03 y PRINVEST; la optativa reprobada en B1/B2 es un solo adeudo.
        assertEquals(resultado.getAdeudosVigentes(), Integer.valueOf(2));
        assertEquals(resultado.getCantidadReprobadasVigentes(), Integer.valueOf(2));
        // Créditos por tipo para el Mapa: misma identidad curricular.
        assertEquals(resultado.getCreditosObligatoriasAcreditados(), Integer.valueOf(16));
        assertEquals(resultado.getCreditosObligatoriasPlan(), Integer.valueOf(32));
        assertEquals(resultado.getCreditosOptativasRequeridasAcreditados(), Integer.valueOf(6));
        assertEquals(resultado.getCreditosOptativasRequeridasPlan(), Integer.valueOf(3 * 6));
    }

    @Test
    public void cuatroAdeudosConDuplicadoDeBloqueNoActivanRezagoSevero() throws Exception {
        List<UnidadDecisionInscripcionDTO> mapa = new ArrayList<UnidadDecisionInscripcionDTO>();
        mapa.add(unidad(1L, "OBLUNO01", "Obligatoria", "Reprobada", 8, 1, 1));
        mapa.add(unidad(2L, "OBLDOS02", "Obligatoria", "Reprobada", 8, 1, 2));
        mapa.add(unidad(20L, "PRINVEST", "Optativa", "Reprobada", 6, 1, 1));
        mapa.add(unidad(21L, "PRINVEST", "Optativa", "Reprobada", 6, 1, 2));

        ResultadoEvaluacionCurricularV2DTO resultado = fachada().evaluarSombra(asistente(mapa));

        assertEquals(resultado.getAdeudosVigentes(), Integer.valueOf(3));
        assertEquals(resultado.getEvaluacionCargaAcademica().getAplicaRn64(), Boolean.FALSE,
                "Tres UD distintas con adeudo no activan la RN 6.4");
    }

    @Test
    public void optativasAdicionalesNoSumanAlAvanceContraElPlan() throws Exception {
        String[] claves = { "USTAPREN", "RECVIRTU", "PRINVEST", "PGHRATRS", "INAVIRTU", "ANDHUMAN", "BAIDOCUM",
                "BAICAMPO", "REACADEM" };
        List<UnidadDecisionInscripcionDTO> mapa = new ArrayList<UnidadDecisionInscripcionDTO>();
        mapa.add(unidad(1L, "OBLUNO01", "Obligatoria", "Aprobada", 8, 1, 1));
        long id = 100L;
        for (String clave : claves) {
            mapa.add(unidad(Long.valueOf(id++), clave, "Optativa", "Aprobada", 6, 1, 1));
            mapa.add(unidad(Long.valueOf(id++), clave, "Optativa", "Aprobada", 6, 1, 2));
        }

        ResultadoEvaluacionCurricularV2DTO resultado = fachada().evaluarSombra(asistente(mapa));

        // RN 7.1.1: la novena optativa es adicional; no incrementa el avance contra el plan.
        assertEquals(resultado.getOptativasRequeridasAcreditadas(), Integer.valueOf(9));
        assertEquals(resultado.getOptativasAdicionalesAcreditadas(), Integer.valueOf(1));
        assertEquals(resultado.getUnidadesAcreditadas(), Integer.valueOf(1 + 8));
        assertEquals(resultado.getCreditosAcreditados(), Integer.valueOf(8 + 8 * 6));
        assertEquals(resultado.getTotalUnidadesPlan(), Integer.valueOf(1 + 8));
    }

    @Test
    public void filaGemelaDeOtroBloqueCompartePermisoDeRegularizacionConRn64() throws Exception {
        List<UnidadDecisionInscripcionDTO> mapa = new ArrayList<UnidadDecisionInscripcionDTO>();
        mapa.add(unidad(1L, "OBLUNO01", "Obligatoria", "Reprobada", 8, 1, 1));
        mapa.add(unidad(2L, "OBLDOS02", "Obligatoria", "Reprobada", 8, 1, 2));
        mapa.add(unidad(3L, "OBLTRE03", "Obligatoria", "Reprobada", 8, 2, 1));
        // El historial sólo se asocia al id_programa de B1; la fila B2 llega "No inscrita".
        mapa.add(unidad(20L, "BAIDOCUM", "Optativa", "Reprobada", 6, 3, 1));
        mapa.add(unidad(21L, "BAIDOCUM", "Optativa", "No inscrita", 6, 3, 2));

        ResultadoEvaluacionCurricularV2DTO resultado = fachada().evaluarSombra(asistente(mapa));

        assertEquals(resultado.getAdeudosVigentes(), Integer.valueOf(4));
        assertEquals(resultado.getEvaluacionCargaAcademica().getAplicaRn64(), Boolean.TRUE);
        DecisionUnidadCurricularV2DTO b2 = decision(resultado, 21L);
        assertFalse(b2.getMotivos().contains(CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION),
                "La fila B2 de una reprobada vigente no es una optativa nueva bloqueada por RN 6.4");
        assertEquals(b2.getMotivos(), decision(resultado, 20L).getMotivos());
    }

    private DecisionUnidadCurricularV2DTO decision(ResultadoEvaluacionCurricularV2DTO resultado, Long id) {
        for (DecisionUnidadCurricularV2DTO decision : resultado.getDecisiones())
            if (id.equals(decision.getIdPrograma())) return decision;
        throw new AssertionError("Sin decisión para " + id);
    }

    private AsistenteCurricularV2FacadeImpl fachada() throws Exception {
        AsistenteCurricularV2FacadeImpl fachada = new AsistenteCurricularV2FacadeImpl();
        inyectar(fachada, "adaptadorEvaluacion", new ContextoEvaluacionCurricularV2AdapterImpl());
        inyectar(fachada, "evaluadorCurricular", new EvaluacionCurricularV2ServiceImpl());
        return fachada;
    }

    private AsistenteInscripcionContextoDTO asistente(List<UnidadDecisionInscripcionDTO> mapa) {
        InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
        persona.setIdPersona(91L);
        persona.setIdPlan(12L);
        InscripcionContextoDTO inscripcion = new InscripcionContextoDTO();
        inscripcion.setInscripcionPersona(persona);
        AsistenteInscripcionContextoDTO asistente = new AsistenteInscripcionContextoDTO();
        asistente.setContextoBase(inscripcion);
        asistente.setPeriodoActivo("2027-1");
        asistente.setIdProcesoInscripcion(77L);
        asistente.setCreditosTotalesPlan(Integer.valueOf(390));
        asistente.setUnidades(new ArrayList<UnidadDecisionInscripcionDTO>(mapa));
        asistente.setUnidadesMapaPlan(mapa);
        return asistente;
    }

    private UnidadDecisionInscripcionDTO unidad(Long id, String clave, String tipo, String estatus, int creditos,
            int semestre, int bloque) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(id);
        unidad.setClave(clave);
        unidad.setNombre("Unidad " + clave);
        unidad.setTipoUd(tipo);
        unidad.setSemestre(Integer.valueOf(semestre));
        unidad.setBloque(Integer.valueOf(bloque));
        unidad.setCreditos(Integer.valueOf(creditos));
        unidad.setEstatusHistorico(estatus);
        unidad.setOfertada(Boolean.TRUE);
        return unidad;
    }

    private void inyectar(Object objetivo, String nombre, Object valor) throws Exception {
        Field campo = objetivo.getClass().getDeclaredField(nombre);
        campo.setAccessible(true);
        campo.set(objetivo, valor);
    }
}
