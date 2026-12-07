package mx.gob.sedesol.basegestor.gestionescolar;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Method;
import java.util.Arrays;

import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoSeriacionUnidadDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.RelacionSeriacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.AsistenteInscripcionServiceImpl;

/** Verifica el estado comun que después consumen todas las vistas. */
public class EstadoSeriacionFuenteUnicaTest {

    @Test
    public void antecedenteAcreditadoMarcaSeriacionCumplidaYRecomendada() throws Exception {
        UnidadDecisionInscripcionDTO antecedente = unidad(1L, "ANT", "Acreditada");
        UnidadDecisionInscripcionDTO consecuente = consecuente(2L, 1L);

        resolver(antecedente, consecuente);

        assertEquals(consecuente.getEstadoSeriacion(), EstadoSeriacionUnidadDTO.SERIACION_CUMPLIDA);
        assertEquals(consecuente.getEstatusPeriodo(), "RECOMENDADA");
        assertTrue(motivo(consecuente, "SERIACION_CUMPLIDA").getMensajeDetallado().contains("ANT acreditada"));
    }

    @Test
    public void antecedenteNoAcreditadoMarcaCondicionadaYNoSeleccionable() throws Exception {
        UnidadDecisionInscripcionDTO antecedente = unidad(1L, "ANT", "No acreditada");
        UnidadDecisionInscripcionDTO consecuente = consecuente(2L, 1L);

        resolver(antecedente, consecuente);

        assertEquals(consecuente.getEstadoSeriacion(), EstadoSeriacionUnidadDTO.CONDICIONADA);
        assertEquals(consecuente.getEstatusPeriodo(), "CONDICIONADA");
        assertTrue(consecuente.getBloqueada());
        assertFalse(consecuente.getSeleccionable());
        assertTrue(motivo(consecuente, "SERIACION_NO_ACREDITADA").getMensajeDetallado()
                .contains("Requiere acreditar ANT - Antecedente"));
    }

    @Test
    public void antecedenteNoResueltoQuedaEnRevisionYNuncaSeDeclaraCumplido() throws Exception {
        UnidadDecisionInscripcionDTO consecuente = consecuente(2L, 99L);

        resolver(consecuente);

        assertEquals(consecuente.getEstadoSeriacion(), EstadoSeriacionUnidadDTO.EN_REVISION);
        assertEquals(consecuente.getEstatusPeriodo(), "EN_REVISION");
        assertTrue(consecuente.getBloqueada());
        assertFalse(consecuente.getSeleccionable());
    }

    private void resolver(UnidadDecisionInscripcionDTO... unidades) throws Exception {
        Method metodo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("resolverEstadosSeriacion", java.util.List.class);
        metodo.setAccessible(true);
        metodo.invoke(new AsistenteInscripcionServiceImpl(), Arrays.asList(unidades));
    }

    private UnidadDecisionInscripcionDTO unidad(Long id, String clave, String estatus) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(id);
        unidad.setClave(clave);
        unidad.setNombre("Antecedente");
        unidad.setEstatusHistorico(estatus);
        unidad.setSeleccionable(Boolean.TRUE);
        unidad.setOfertada(Boolean.TRUE);
        return unidad;
    }

    private UnidadDecisionInscripcionDTO consecuente(Long id, Long antecedente) {
        UnidadDecisionInscripcionDTO unidad = unidad(id, "CON", "Por cursar");
        unidad.setNombre("Consecuente");
        unidad.getRequiere().add(new RelacionSeriacionDTO(antecedente, "ANT", "Antecedente", 1, 1));
        return unidad;
    }

    private mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO motivo(
            UnidadDecisionInscripcionDTO unidad, String codigo) {
        for (mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO motivo : unidad.getMotivos()) {
            if (codigo.equals(motivo.getCodigo())) return motivo;
        }
        throw new AssertionError("No se encontró el motivo " + codigo);
    }
}
