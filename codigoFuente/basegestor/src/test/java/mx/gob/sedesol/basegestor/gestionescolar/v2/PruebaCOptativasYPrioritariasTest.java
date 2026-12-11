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
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.ReglaOptativasRn711;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.SimuladorCurricularV2ServiceImpl;

/**
 * Validación en pantalla 11-12-2026. (a) Prueba C de REG-06-02 por la ruta del botón:
 * PRINVEST + BAICAMPO B1 + BAIDOCUM B1 + 4 obligatorias de 3.º mostraba dos
 * restricciones de optativas (el motivo por UD del motor, con título genérico, y la regla
 * heredada en 2.ª persona con obligatorias y el recursamiento). Queda solo la regla común
 * RN 7.1 con las dos claves del bloque. (c) La advertencia de prioritarias omitidas listaba
 * CFCRVPUB y CFDEPUBL, sin oferta en el periodo.
 */
public class PruebaCOptativasYPrioritariasTest {

    @Test
    public void pruebaCMuestraUnaSolaRestriccionDeOptativasNuevas() throws Exception {
        ResultadoSimulacionDTO r = servicio().simularSombra(9L, Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L, 7L));
        List<MotivoDecisionDTO> optativas = new ArrayList<MotivoDecisionDTO>();
        for (MotivoDecisionDTO m : r.getMotivos()) if (m.getCodigo().startsWith("OPTATIVA")) optativas.add(m);
        assertEquals(optativas.size(), 1, String.valueOf(optativas.size()));
        MotivoDecisionDTO motivo = optativas.get(0);
        assertEquals(motivo.getCodigo(), "OPTATIVA_DUPLICADA_EN_BLOQUE");
        assertEquals(motivo.getMensajeCorto(), "Optativas nuevas (RN 7.1)");
        assertTrue(motivo.getMensajeDetallado().contains("se seleccionaron BAICAMPO y BAIDOCUM"), motivo.getMensajeDetallado());
        assertFalse(motivo.getMensajeDetallado().contains("PRINVEST"));
        assertFalse(motivo.getMensajeDetallado().contains("DEDEPFAM"));
    }

    @Test
    public void prioritariasOmitidasSoloConOfertaYPorClave() {
        UnidadDecisionInscripcionDTO b1 = unidad(1L, "BAIDOCUM", 3, 1, true, true);
        UnidadDecisionInscripcionDTO b2 = unidad(2L, "BAIDOCUM", 3, 2, false, true);
        UnidadDecisionInscripcionDTO sinOferta1 = unidad(3L, "CFCRVPUB", 4, 1, true, false);
        UnidadDecisionInscripcionDTO sinOferta2 = unidad(4L, "CFDEPUBL", 4, 1, true, false);
        List<UnidadDecisionInscripcionDTO> unidades = Arrays.asList(b1, b2, sinOferta1, sinOferta2);
        assertTrue(ReglaOptativasRn711.advertirPrioritariasOmitidas(unidades, Arrays.asList(2L)).isEmpty(),
                "B2 cubre a B1 y las prioritarias sin oferta no se advierten");
        assertEquals(ReglaOptativasRn711.advertirPrioritariasOmitidas(unidades, new ArrayList<Long>()),
                Arrays.asList("La UD prioritaria ofertada BAIDOCUM no está en la selección; se recomienda incluirla para regularizar."));
    }

    private SimuladorCurricularV2ServiceImpl servicio() throws Exception {
        InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
        persona.setIdPersona(9L);
        InscripcionContextoDTO base = new InscripcionContextoDTO();
        base.setInscripcionPersona(persona);
        AsistenteInscripcionContextoDTO fuente = new AsistenteInscripcionContextoDTO();
        fuente.setContextoBase(base);
        ResultadoEvaluacionCurricularV2DTO v2 = new ResultadoEvaluacionCurricularV2DTO();
        v2.setSituacionAcademicaCalculada("IRREGULAR");
        v2.setSemestreReferencia(Integer.valueOf(3));
        v2.setAdeudosVigentes(Integer.valueOf(1));
        EvaluacionCargaMaximaCurricularV2DTO maxima = new EvaluacionCargaMaximaCurricularV2DTO();
        maxima.setCargaMaximaNormativa(Integer.valueOf(8));
        v2.setEvaluacionCargaMaxima(maxima);
        v2.setEvaluacionCargaAcademica(new EvaluacionCargaAcademicaV2DTO());
        List<UnidadDecisionInscripcionDTO> unidades = new ArrayList<UnidadDecisionInscripcionDTO>();
        String[][] datos = { { "PRINVEST", "Optativa", "1", "NO_ACREDITADA" }, { "BAICAMPO", "Optativa", "3", "NO_INSCRITA" },
                { "BAIDOCUM", "Optativa", "3", "NO_INSCRITA" }, { "DEDEPFAM", "Obligatoria", "3", "NO_INSCRITA" },
                { "DESOCIOL", "Obligatoria", "3", "NO_INSCRITA" }, { "DEDEFBAN", "Obligatoria", "3", "NO_INSCRITA" },
                { "DEECONOM", "Obligatoria", "3", "NO_INSCRITA" } };
        for (int i = 0; i < datos.length; i++) {
            UnidadDecisionInscripcionDTO u = unidad(i + 1L, datos[i][0], Integer.parseInt(datos[i][2]), 1, false, true);
            u.setTipoUd(datos[i][1]);
            u.setEstatusHistorico(datos[i][3]);
            unidades.add(u);
            DecisionUnidadCurricularV2DTO d = new DecisionUnidadCurricularV2DTO();
            d.setIdPrograma(Long.valueOf(i + 1L));
            d.setHabilitada(Boolean.TRUE);
            if (i == 0) d.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
            if (i == 1) {
                // El motor marca la segunda optativa nueva con su propio motivo por UD.
                d.setHabilitada(Boolean.FALSE);
                d.getMotivos().add(CodigoMotivoCurricularV2.OPTATIVA_LIMITE_SELECCION);
            }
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

    private UnidadDecisionInscripcionDTO unidad(long id, String clave, int semestre, int bloque, boolean prioritaria, boolean ofertada) {
        UnidadDecisionInscripcionDTO u = new UnidadDecisionInscripcionDTO();
        u.setUdId(Long.valueOf(id));
        u.setClave(clave);
        u.setSemestre(Integer.valueOf(semestre));
        u.setBloque(Integer.valueOf(bloque));
        u.setPrioritaria(Boolean.valueOf(prioritaria));
        u.setOfertada(Boolean.valueOf(ofertada));
        u.setTipoUd("Optativa");
        u.setEstatusHistorico("NO_INSCRITA");
        return u;
    }

    private void inyectar(Object o, String campo, Object valor) throws Exception {
        Field f = o.getClass().getDeclaredField(campo);
        f.setAccessible(true);
        f.set(o, valor);
    }
}
