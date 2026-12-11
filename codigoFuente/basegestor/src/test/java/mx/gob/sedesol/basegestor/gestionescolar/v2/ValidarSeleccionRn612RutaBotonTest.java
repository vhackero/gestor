package mx.gob.sedesol.basegestor.gestionescolar.v2;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaMaximaCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.AsistenteInscripcionService;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ContextoEvaluacionCurricularV2Adapter;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.EvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.SimuladorCurricularV2ServiceImpl;

/**
 * Ruta real del botón "Validar selección" (SimuladorCurricularV2Service.simularSombra),
 * con el perfil de REG-06-02: PRINVEST reprobada, cuatro obligatorias de 3.º
 * pendientes (RN 6.1.1), DEDEAUTO y DEINMPDH de 5.º, carga máxima 6 irregular.
 * Antes, la RN 6.1.2 d solo corría en la validación final y omitir DESOCIOL daba
 * "Escenario académico válido"; el exceso de carga caía en un texto genérico.
 */
public class ValidarSeleccionRn612RutaBotonTest {

    private static final String[] CLAVES = { "PRINVEST", "DEDEPFAM", "DESOCIOL", "DEDEFBAN", "DEECONOM", "DEDEAUTO", "DEINMPDH" };

    @Test
    public void omitirPendienteOfertadaConUdDeQuintoSeRechaza() throws Exception {
        ResultadoSimulacionDTO r = servicio().simularSombra(9L, Arrays.asList(1L, 2L, 4L, 5L, 6L));
        assertFalse(r.getValida());
        MotivoDecisionDTO motivo = motivo(r, "PENDIENTE_OMITIDA_AVANCE_CONDICIONADO");
        assertEquals(motivo.getMensajeDetallado(),
                "Para inscribir UD de 5.º debes incluir primero tus pendientes ofertadas: DESOCIOL.");
    }

    @Test
    public void excesoDeCargaConTextoPropio() throws Exception {
        ResultadoSimulacionDTO r = servicio().simularSombra(9L, Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L, 7L));
        assertFalse(r.getValida());
        assertEquals(r.getMotivos().size(), 1);
        assertEquals(motivo(r, "RN_4_2").getMensajeDetallado(),
                "Seleccionaste 7 UD; el máximo con situación irregular es 6 (RN 4.2).");
    }

    @Test
    public void pendientesIncluidasYCargaDentroDelMaximoEsValida() throws Exception {
        ResultadoSimulacionDTO r = servicio().simularSombra(9L, Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L));
        assertTrue(r.getValida(), String.valueOf(r.getMotivos().size()));
    }

    private SimuladorCurricularV2ServiceImpl servicio() throws Exception {
        InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
        persona.setIdPersona(9L);
        InscripcionContextoDTO base = new InscripcionContextoDTO();
        base.setInscripcionPersona(persona);
        AsistenteInscripcionContextoDTO fuente = new AsistenteInscripcionContextoDTO();
        fuente.setContextoBase(base);
        List<UnidadDecisionInscripcionDTO> unidades = new ArrayList<UnidadDecisionInscripcionDTO>();
        ResultadoEvaluacionCurricularV2DTO v2 = new ResultadoEvaluacionCurricularV2DTO();
        v2.setSituacionAcademicaCalculada("IRREGULAR");
        EvaluacionCargaMaximaCurricularV2DTO maxima = new EvaluacionCargaMaximaCurricularV2DTO();
        maxima.setCargaMaximaNormativa(Integer.valueOf(6));
        v2.setEvaluacionCargaMaxima(maxima);
        EvaluacionCargaAcademicaV2DTO control = new EvaluacionCargaAcademicaV2DTO();
        control.setAplicaCtr01(Boolean.TRUE);
        control.setAccesoOrdinarioQuinto(Boolean.FALSE);
        control.setAplicaRn64(Boolean.FALSE);
        v2.setEvaluacionCargaAcademica(control);
        for (int i = 0; i < CLAVES.length; i++) {
            long id = i + 1;
            UnidadDecisionInscripcionDTO u = new UnidadDecisionInscripcionDTO();
            u.setUdId(Long.valueOf(id));
            u.setClave(CLAVES[i]);
            u.setTipoUd(i == 0 ? "Optativa" : "Obligatoria");
            u.setSemestre(Integer.valueOf(i == 0 ? 1 : i <= 4 ? 3 : 5));
            u.setBloque(Integer.valueOf(1));
            u.setOfertada(Boolean.TRUE);
            u.setEstatusHistorico(i == 0 ? "NO_ACREDITADA" : "NO_INSCRITA");
            unidades.add(u);
            DecisionUnidadCurricularV2DTO d = new DecisionUnidadCurricularV2DTO();
            d.setIdPrograma(Long.valueOf(id));
            d.setHabilitada(Boolean.TRUE);
            if (i == 0) d.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
            else if (i <= 4) control.getObligatoriasPendientesRn611().add(Long.valueOf(id));
            v2.getDecisiones().add(d);
        }
        fuente.setUnidades(unidades);
        AsistenteInscripcionService asistente = Mockito.mock(AsistenteInscripcionService.class);
        Mockito.when(asistente.obtenerContextoAsistido(9L)).thenReturn(fuente);
        ContextoEvaluacionCurricularV2Adapter adaptador = Mockito.mock(ContextoEvaluacionCurricularV2Adapter.class);
        Mockito.when(adaptador.construirDesdeAsistente(fuente)).thenReturn(new ContextoEvaluacionCurricularV2DTO());
        EvaluacionCurricularV2Service evaluador = Mockito.mock(EvaluacionCurricularV2Service.class);
        Mockito.when(evaluador.evaluarSombra(Mockito.any(ContextoEvaluacionCurricularV2DTO.class))).thenReturn(v2);
        SimuladorCurricularV2ServiceImpl servicio = new SimuladorCurricularV2ServiceImpl();
        inyectar(servicio, "asistenteInscripcionService", asistente);
        inyectar(servicio, "adaptador", adaptador);
        inyectar(servicio, "evaluador", evaluador);
        return servicio;
    }

    private MotivoDecisionDTO motivo(ResultadoSimulacionDTO r, String codigo) {
        for (MotivoDecisionDTO m : r.getMotivos()) if (codigo.equals(m.getCodigo())) return m;
        throw new AssertionError("Sin motivo " + codigo + ": " + r.getMotivos().size());
    }

    private void inyectar(Object o, String campo, Object valor) throws Exception {
        Field f = o.getClass().getDeclaredField(campo);
        f.setAccessible(true);
        f.set(o, valor);
    }
}
