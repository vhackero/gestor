package mx.gob.sedesol.basegestor.gestionescolar;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;

import org.testng.annotations.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.Mockito;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionOmisionReinscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.InscripcionService;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.InscripcionFacadeImpl;

/** Ruta de consulta: sólo una ventana única permite evaluar omisión de reinscripción. */
public class PeriodoVigenteConsultaAsistidaTest {

    @Test
    public void consultaConCeroPeriodosNoEvaluaOmisionYPermiteModoCursamiento() {
        assertFalse(InscripcionFacadeImpl.debeEvaluarOmisionEnConsulta(Collections.<String>emptyList()));
        assertFalse(InscripcionFacadeImpl.debeMostrarAvisoActualizacionConsulta(Collections.<String>emptyList()));
    }

    @Test
    public void consultaConUnPeriodoConservaLaEvaluacionDeOmision() {
        assertTrue(InscripcionFacadeImpl.debeEvaluarOmisionEnConsulta(Arrays.asList("2027-1")));
        assertFalse(InscripcionFacadeImpl.debeMostrarAvisoActualizacionConsulta(Arrays.asList("2027-1")));
    }

    @Test
    public void consultaConDosPeriodosDejaLaOmisionPendienteDeVerificacion() {
        assertFalse(InscripcionFacadeImpl.debeEvaluarOmisionEnConsulta(Arrays.asList("2027-1", "2027-2")));
        assertTrue(InscripcionFacadeImpl.debeMostrarAvisoActualizacionConsulta(Arrays.asList("2027-1", "2027-2")));
    }

    @Test
    public void rutaDeConsultaConCeroVigentesNoConsultaLaOmisión() throws Exception {
        InscripcionService servicio = servicioConVigentes(Collections.<String>emptyList());
        InscripcionContextoDTO contexto = contexto();

        invocarValidacion(servicio, contexto, true);

        assertEquals(contexto.getMensajeOmisionReinscripcion(), null);
        verify(servicio, never()).obtenerPeriodosSinReinscripcion(Mockito.anyLong(), Mockito.anyLong(), Mockito.any(java.util.Date.class));
    }

    @Test
    public void rutaDeConsultaConUnVigenteConservaLaConsultaDeOmisión() throws Exception {
        InscripcionService servicio = servicioConVigentes(Arrays.asList("2027-1"));
        when(servicio.obtenerPeriodosSinReinscripcion(Mockito.anyLong(), Mockito.anyLong(), Mockito.any(java.util.Date.class)))
                .thenReturn(Collections.<String>emptyList());

        invocarValidacion(servicio, contexto(), true);

        verify(servicio).obtenerPeriodosSinReinscripcion(Mockito.anyLong(), Mockito.anyLong(), Mockito.any(java.util.Date.class));
    }

    @Test
    public void rutaDeConsultaConDosVigentesNoConsultaLaOmisiónYAdvierteActualizacion() throws Exception {
        InscripcionService servicio = servicioConVigentes(Arrays.asList("2027-1", "2027-2"));
        InscripcionContextoDTO contexto = contexto();

        invocarValidacion(servicio, contexto, true);

        assertEquals(contexto.getMensajeOmisionReinscripcion(), "Parte de esta información está en actualización.");
        verify(servicio, never()).obtenerPeriodosSinReinscripcion(Mockito.anyLong(), Mockito.anyLong(), Mockito.any(java.util.Date.class));
    }

    private InscripcionService servicioConVigentes(java.util.List<String> vigentes) {
        InscripcionService servicio = Mockito.mock(InscripcionService.class);
        ConfiguracionOmisionReinscripcionDTO configuracion = new ConfiguracionOmisionReinscripcionDTO();
        configuracion.setActiva(Boolean.TRUE);
        configuracion.setPeriodosConsecutivos(Integer.valueOf(2));
        configuracion.setPermitirInscripcion(Boolean.TRUE);
        configuracion.setMensaje("{cantidad}");
        when(servicio.obtenerConfiguracionOmisionReinscripcion()).thenReturn(configuracion);
        when(servicio.obtenerPeriodosAcademicosVigentes(Mockito.any(java.util.Date.class))).thenReturn(vigentes);
        return servicio;
    }

    private InscripcionContextoDTO contexto() {
        InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
        persona.setIdPlan(Long.valueOf(2));
        InscripcionContextoDTO contexto = new InscripcionContextoDTO();
        contexto.setInscripcionPersona(persona);
        return contexto;
    }

    private void invocarValidacion(InscripcionService servicio, InscripcionContextoDTO contexto, boolean modoConsulta)
            throws Exception {
        InscripcionFacadeImpl facade = new InscripcionFacadeImpl();
        ReflectionTestUtils.setField(facade, "inscripcionService", servicio);
        ReflectionTestUtils.invokeMethod(facade, "validarOmisionReinscripcion", contexto, Boolean.FALSE,
                Boolean.valueOf(modoConsulta));
    }
}
