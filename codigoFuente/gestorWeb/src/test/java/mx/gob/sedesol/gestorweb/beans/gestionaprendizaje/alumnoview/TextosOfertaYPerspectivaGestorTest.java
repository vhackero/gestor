package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * Bloque 16, validación de 169bb149, punto 1. "Cuando tenga oferta" sólo sin
 * oferta; vista gestor sin segunda persona en acciones y Proyección; fila B2
 * con estilo y detalle de la UD marcada en B1; pie de Proyección con RN 6.4.
 */
public class TextosOfertaYPerspectivaGestorTest {

    @Test
    public void adeudoOfertadoSugiereCargaDeRegularizacionYSinOfertaEsperaLaOferta() {
        TablaCurricularAsistidaBean.FilaAsistidaDTO ofertada = filaAdeudo(true);
        TablaCurricularAsistidaBean.FilaAsistidaDTO sinOferta = filaAdeudo(false);
        AsistenteCurricularV2ResultadoAdapter adaptador = new AsistenteCurricularV2ResultadoAdapter();
        adaptador.aplicar(ofertada, decisionAdeudo(), false);
        adaptador.aplicar(sinOferta, decisionAdeudo(), false);

        assertEquals(ofertada.getAccionSugerida(), "Inclúyela en tu carga de regularización.");
        assertEquals(sinOferta.getAccionSugerida(), "Inclúyela en tu carga cuando tenga oferta.");
    }

    @Test
    public void accionesDeVistaGestorNoUsanSegundaPersona() throws Exception {
        TablaCurricularAsistidaBean gestor = bean(true);
        assertEquals(gestor.adaptarAccionSugeridaGestor("Inclúyela en tu carga de regularización."),
                "Se sugiere incluirla en la carga de regularización del estudiante.");
        assertEquals(gestor.adaptarAccionSugeridaGestor("Inclúyela en tu carga cuando tenga oferta."),
                "Se sugiere incluirla en la carga del estudiante cuando tenga oferta.");
        assertEquals(gestor.adaptarAccionSugeridaGestor("Inclúyela en tu carga mínima."),
                "Se sugiere incluirla en la carga mínima del estudiante.");
    }

    @Test
    public void proyeccionEnVistaGestorUsaTerceraPersonaYPieSeOmiteConRn64() throws Exception {
        TablaCurricularAsistidaBean gestor = bean(true);
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>(Arrays.asList(filaAdeudo(true))));
        asignar(gestor, "semestres", Arrays.asList(semestre));
        EscenarioCargaDTO intensiva = new EscenarioCargaDTO();
        intensiva.setTipoEscenario("MAXIMO");
        intensiva.setUnidadesIds(Arrays.asList(Long.valueOf(1L)));
        intensiva.setBeneficioPrincipal("Incluye las UD de regularización disponibles dentro de tu límite.");
        intensiva.setRiesgoGeneral("Mayor número de UD simultáneas; usa tu máximo aplicable.");

        assertEquals(gestor.getBeneficioProyeccion(intensiva),
                "Incluye las UD de regularización disponibles dentro del límite del estudiante.");
        EscenarioCargaDTO balanceada = new EscenarioCargaDTO();
        balanceada.setTipoEscenario("BALANCEADO");
        balanceada.setRiesgoGeneral("Mayor número de UD simultáneas; usa tu máximo aplicable.");
        assertFalse(gestor.getConsideracionProyeccion(balanceada).contains("tu "));
        assertNull(gestor.getNotaComunProyeccion(), "Con RN 6.4 la restricción ya está en cada alternativa");

        TablaCurricularAsistidaBean estudiante = bean(false);
        asignar(estudiante, "resultadoEvaluacionV2", resultado(2));
        assertEquals(estudiante.getNotaComunProyeccion(),
                "En todas las propuestas, si tienes 4 o más UD reprobadas vigentes, tu carga se limitará a regularización.");
    }

    @Test
    public void filaB2MarcadaEnB1UsaEstiloYDetalleDeLaMismaUd() throws Exception {
        TablaCurricularAsistidaBean bean = bean(false);
        List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas = new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>();
        TablaCurricularAsistidaBean.FilaAsistidaDTO b1 = filaAdeudo(true);
        b1.setSeleccionada(Boolean.TRUE);
        TablaCurricularAsistidaBean.FilaAsistidaDTO b2 = filaAdeudo(true);
        b2.setUdId(Long.valueOf(2L));
        b2.setBloque(Integer.valueOf(2));
        b2.setEstatusHistorico("NO_INSCRITA");
        b2.setMotivoPrincipal("Adeudo vigente: se regulariza recursando la misma UD.");
        filas.add(b1);
        filas.add(b2);
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(filas);
        asignar(bean, "semestres", Arrays.asList(semestre));

        assertEquals(bean.getClaseEstatusHistoricoVisible(b2), bean.obtenerClaseEstado("NO_ACREDITADA"));
        assertEquals(bean.getMotivoPrincipalVisible(b2), "Misma UD seleccionada en el bloque 1; se regulariza una sola vez.");
        assertEquals(bean.getMotivoPrincipalVisible(b1), b1.getMotivoPrincipal());
    }

    private TablaCurricularAsistidaBean bean(boolean vistaGestor) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(bean, "vistaGestor", Boolean.valueOf(vistaGestor));
        asignar(bean, "decisionesV2PorPrograma", new HashMap<Long, Object>());
        asignar(bean, "semestres", new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>());
        asignar(bean, "resultadoEvaluacionV2", resultado(4));
        return bean;
    }

    private ResultadoEvaluacionCurricularV2DTO resultado(int adeudos) {
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setAdeudosVigentes(Integer.valueOf(adeudos));
        return resultado;
    }

    private DecisionUnidadCurricularV2DTO decisionAdeudo() {
        DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
        decision.setIdPrograma(Long.valueOf(1L));
        decision.setHabilitada(Boolean.TRUE);
        decision.setPrioritaria(Boolean.TRUE);
        decision.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
        return decision;
    }

    private TablaCurricularAsistidaBean.FilaAsistidaDTO filaAdeudo(boolean ofertada) {
        TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
        fila.setUdId(Long.valueOf(1L));
        fila.setClave("BAIDOCUM");
        fila.setTipo("Optativa");
        fila.setSemestre(Integer.valueOf(3));
        fila.setBloque(Integer.valueOf(1));
        fila.setEstatusHistorico("NO_ACREDITADA");
        fila.setOfertada(Boolean.valueOf(ofertada));
        return fila;
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
