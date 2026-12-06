package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Method;

import org.testng.annotations.Test;
import org.mockito.Mockito;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO;
import mx.gob.sedesol.basegestor.commons.dto.planesyprogramas.FichaDescProgramaDTO;
import mx.gob.sedesol.gestorweb.commons.dto.MallaDiagramaNodoDTO;

/** Cobertura de textos y presentación de la entrega 11-A. */
public class TablaCurricularAsistidaBloque11ATest {

    @Test
    public void presentaPrioridadSegunFinalidadSinEtiquetasAmbiguas() {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        TablaCurricularAsistidaBean.FilaAsistidaDTO reprobada = fila("Obligatoria", "NO_ACREDITADA");
        TablaCurricularAsistidaBean.FilaAsistidaDTO baja = fila("Obligatoria", "BAJA");
        TablaCurricularAsistidaBean.FilaAsistidaDTO obligatoria = fila("Obligatoria", "NO_INSCRITA");
        TablaCurricularAsistidaBean.FilaAsistidaDTO adicional = fila("Optativa adicional", "NO_INSCRITA");

        assertEquals(bean.getPrioridadVisible(reprobada), "Prioritaria");
        assertEquals(bean.getPrioridadVisible(baja), "Prioritaria");
        assertEquals(bean.getPrioridadVisible(obligatoria), "Ordinaria");
        assertEquals(bean.getPrioridadVisible(adicional), "Opcional");
    }

    @Test
    public void muestraPeriodoAcademicoYNuncaElNumeroDeSemestreComoPeriodoActivo() {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        Mockito.doReturn(Boolean.TRUE).when(bean).isEstadoOperativoInscripcion();
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setPeriodoActivo("2027-1");
        bean.setContexto(contexto);
        assertEquals(bean.getPeriodoMostradoSimulador(), "2027-1");

        contexto.setPeriodoActivo("1");
        assertFalse(bean.getPeriodoMostradoSimulador().equals("1"));
        assertTrue(bean.getMensajePeriodoValidacion().contains("periodo de inscripción o reinscripción está activo"));
    }

    @Test
    public void panelDeMallaNoExponeCodigosYMuestraAntecedenteConClaveYNombre() throws Exception {
        MallaCurricularAlumnoBean bean = Mockito.mock(MallaCurricularAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        MallaDiagramaNodoDTO nodo = new MallaDiagramaNodoDTO();
        nodo.setBloqueada(true);
        nodo.setEstatus("No inscrita");
        FichaDescProgramaDTO antecedente = new FichaDescProgramaDTO();
        antecedente.setCvePrograma("SEM-I");
        antecedente.setNombreTentativo("Seminario de titulación I");
        FichaDescProgramaDTO programa = new FichaDescProgramaDTO();
        programa.setTipo("Obligatoria");
        programa.setProgramaAntecedente(antecedente);

        String tipo = invocar(bean, "formatearTipoDetalle", nodo, programa, null);
        String situacion = invocar(bean, "construirSituacionDetalle", nodo, programa, null);
        String recomendacion = invocar(bean, "construirRecomendacionDetalle", nodo, programa, null);
        String impacto = invocar(bean, "construirImpactoDetalle", nodo, programa, null);

        assertEquals(tipo, "Obligatoria");
        assertEquals(situacion, "Unidad didáctica por cursar y acreditar en próximos periodos.");
        assertTrue(recomendacion.contains("SEM-I – Seminario de titulación I"));
        assertFalse(recomendacion.matches(".*(RN|Regla aplicable|Programa [0-9]+).*"));
        assertEquals(impacto, "Acreditar esta unidad didáctica en su momento te permitirá continuar avanzando en la secuencia prevista para tu programa educativo.");
    }

    @SuppressWarnings("unchecked")
    private String invocar(MallaCurricularAlumnoBean bean, String nombre, MallaDiagramaNodoDTO nodo,
            FichaDescProgramaDTO programa, Object unidad) throws Exception {
        Method metodo = MallaCurricularAlumnoBean.class.getDeclaredMethod(nombre,
                MallaDiagramaNodoDTO.class, FichaDescProgramaDTO.class,
                mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO.class);
        metodo.setAccessible(true);
        return (String) metodo.invoke(bean, nodo, programa, unidad);
    }

    private TablaCurricularAsistidaBean.FilaAsistidaDTO fila(String tipo, String estado) {
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
        fila.setTipo(tipo);
        fila.setEstatusHistorico(estado);
        return fila;
    }
}
