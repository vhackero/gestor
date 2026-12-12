package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.util.Arrays;

import org.testng.annotations.Test;
import org.mockito.Mockito;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoSeriacionUnidadDTO;

/** Presentación de RN-8.1 en la selección sombra; no invoca Inscripción. */
public class SeriacionInterbloqueBloque12HTest {

    @Test
    public void estudianteHabilitaB2ComoPendienteAlSeleccionarAntecedenteB1() {
        TablaCurricularAsistidaBean bean = bean(false, 1, 2);
        TablaCurricularAsistidaBean.FilaAsistidaDTO eneb = fila(1L, "ENEB", 5, 1,
                EstadoSeriacionUnidadDTO.SIN_SERIACION);
        TablaCurricularAsistidaBean.FilaAsistidaDTO enems = consecuente(2L, "ENEMS", eneb);
        eneb.setSeleccionada(Boolean.TRUE);
        establecer(bean, eneb, enems);

        bean.actualizarSeleccionInterbloque();

        assertEquals(enems.getEstatusPeriodo(), "PENDIENTE_POR_SERIACION");
        assertTrue(Boolean.TRUE.equals(enems.getSeleccionada()));
        assertFalse(bean.isSeleccionableEnSimulador(enems));
        assertTrue(Boolean.TRUE.equals(enems.getSeleccionBloqueada()));
        assertFalse(Boolean.TRUE.equals(enems.getBloqueada()));
        assertTrue(enems.getMotivoPrincipal().contains("ENEB"));
    }

    @Test
    public void recalculoInterbloqueNoCambiaLaPestanaInicialDelAsistente() {
        TablaCurricularAsistidaBean bean = bean(false, 1, 2);
        TablaCurricularAsistidaBean.FilaAsistidaDTO eneb = fila(1L, "ENEB", 5, 1,
                EstadoSeriacionUnidadDTO.SIN_SERIACION);
        TablaCurricularAsistidaBean.FilaAsistidaDTO enems = consecuente(2L, "ENEMS", eneb);
        eneb.setSeleccionada(Boolean.TRUE);
        establecer(bean, eneb, enems);
        bean.setIndicePestanaActiva(0);

        bean.actualizarSeleccionInterbloque();

        assertEquals(bean.getIndicePestanaActiva(), 0);
    }

    @Test
    public void desmarcarAntecedenteRetiraSubsecuenteYRestituyeCondicionada() {
        TablaCurricularAsistidaBean bean = bean(false, 1, 2);
        TablaCurricularAsistidaBean.FilaAsistidaDTO eneb = fila(1L, "ENEB", 5, 1,
                EstadoSeriacionUnidadDTO.SIN_SERIACION);
        TablaCurricularAsistidaBean.FilaAsistidaDTO enems = consecuente(2L, "ENEMS", eneb);
        eneb.setSeleccionada(Boolean.FALSE);
        enems.setSeleccionada(Boolean.TRUE);
        establecer(bean, eneb, enems);

        bean.actualizarSeleccionInterbloque();

        assertEquals(enems.getEstatusPeriodo(), "CONDICIONADA");
        assertFalse(Boolean.TRUE.equals(enems.getSeleccionada()));
        assertFalse(bean.isSeleccionableEnSimulador(enems));
        assertTrue(bean.getAvisoSeleccionInterbloque().contains("ENEMS"));
    }

    @Test
    public void gestorConservaEstadoYNombraLaCondicionEnTerceraPersona() {
        TablaCurricularAsistidaBean bean = bean(true, 1, 2);
        TablaCurricularAsistidaBean.FilaAsistidaDTO eneb = fila(1L, "ENEB", 5, 1,
                EstadoSeriacionUnidadDTO.SIN_SERIACION);
        TablaCurricularAsistidaBean.FilaAsistidaDTO enems = consecuente(2L, "ENEMS", eneb);
        eneb.setSeleccionada(Boolean.TRUE);
        establecer(bean, eneb, enems);

        bean.actualizarSeleccionInterbloque();

        assertEquals(enems.getEstatusPeriodo(), "PENDIENTE_POR_SERIACION");
        assertTrue(Boolean.TRUE.equals(enems.getSeleccionada()));
        assertTrue(Boolean.TRUE.equals(enems.getSeleccionBloqueada()));
        assertTrue(enems.getMotivoPrincipal().contains("el estudiante acredite ENEB"));
        assertEquals(bean.getConteoPendientesPorSeriacion(), 1);
        assertEquals(bean.getObservacionValidacion(enems), enems.getMotivoPrincipal());
    }

    @Test
    public void asistenteVirtualExplicaLaCondicionYElCierreEnAmbasPerspectivas() {
        TablaCurricularAsistidaBean estudiante = escenarioPendiente(false);
        estudiante.seleccionarAccionPanel("Validar seriación");
        assertTrue(estudiante.getRespuestaAccionPanel().contains("ENEB"));
        assertTrue(estudiante.getRespuestaAccionPanel().contains("sin calificación ni consumo de oportunidad"));

        TablaCurricularAsistidaBean gestor = escenarioPendiente(true);
        gestor.seleccionarAccionPanel("Regla aplicada");
        assertTrue(gestor.getRespuestaAccionPanel().contains("ENEB"));
        assertTrue(gestor.getRespuestaAccionPanel().contains("el estudiante"));
        assertTrue(gestor.getRespuestaAccionPanel().contains("sin calificación ni consumo de oportunidad"));
        gestor.seleccionarAccionPanel("Mensaje sugerido");
        assertTrue(gestor.getRespuestaAccionPanel().contains("ENEB"));
        assertTrue(gestor.getRespuestaAccionPanel().contains("sin calificación ni consumo de oportunidad"));
    }

    private TablaCurricularAsistidaBean escenarioPendiente(boolean gestor) {
        TablaCurricularAsistidaBean bean = bean(gestor, 1, 2);
        TablaCurricularAsistidaBean.FilaAsistidaDTO eneb = fila(1L, "ENEB", 5, 1,
                EstadoSeriacionUnidadDTO.SIN_SERIACION);
        TablaCurricularAsistidaBean.FilaAsistidaDTO enems = consecuente(2L, "ENEMS", eneb);
        eneb.setSeleccionada(Boolean.TRUE);
        establecer(bean, eneb, enems);
        bean.actualizarSeleccionInterbloque();
        return bean;
    }

    private TablaCurricularAsistidaBean bean(boolean gestor, int semestre, int bloque) {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        try {
            java.lang.reflect.Field vistaGestor = TablaCurricularAsistidaBean.class.getDeclaredField("vistaGestor");
            vistaGestor.setAccessible(true);
            vistaGestor.set(bean, Boolean.valueOf(gestor));
        } catch (Exception e) {
            throw new AssertionError(e);
        }
        return bean;
    }

    private void establecer(TablaCurricularAsistidaBean bean,
            TablaCurricularAsistidaBean.FilaAsistidaDTO... filas) {
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(Arrays.asList(filas));
        bean.setSemestres(Arrays.asList(semestre));
    }

    private TablaCurricularAsistidaBean.FilaAsistidaDTO fila(Long id, String clave, int semestre, int bloque,
            EstadoSeriacionUnidadDTO estado) {
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
        fila.setUdId(id); fila.setClave(clave); fila.setAsignatura(clave + " nombre");
        fila.setSemestre(Integer.valueOf(semestre)); fila.setBloque(Integer.valueOf(bloque));
        fila.setOfertada(Boolean.TRUE); fila.setSeleccionable(Boolean.TRUE); fila.setBloqueada(Boolean.FALSE);
        fila.setEstadoSeriacion(estado); fila.setEstatusPeriodo("RECOMENDADA");
        return fila;
    }

    private TablaCurricularAsistidaBean.FilaAsistidaDTO consecuente(Long id, String clave,
            TablaCurricularAsistidaBean.FilaAsistidaDTO antecedente) {
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = fila(id, clave, 5, 2,
                EstadoSeriacionUnidadDTO.CONDICIONADA);
        fila.setAntecedenteUdId(antecedente.getUdId());
        fila.setAntecedenteClave(antecedente.getClave());
        fila.setAntecedenteNombre("Normatividad en educación básica");
        fila.setEstatusPeriodo("CONDICIONADA"); fila.setSeleccionable(Boolean.FALSE); fila.setBloqueada(Boolean.TRUE);
        return fila;
    }
}
