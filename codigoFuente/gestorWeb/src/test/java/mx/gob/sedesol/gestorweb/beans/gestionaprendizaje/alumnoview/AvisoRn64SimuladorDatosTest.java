package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/**
 * Prioridades (áreas), punto 5. (f) Con RN 6.4 el aviso del Simulador agrega los datos
 * del estudiante: QA-F tiene 4 reprobadas, 1 ofertada (BAIDOCUM en B1 y B2) y 3 sin
 * oferta. (g) El detalle de la UD ya no muestra la etiqueta de nivel con estilo de botón.
 */
public class AvisoRn64SimuladorDatosTest {

    private static final String N3 = "Tienes 4 o más unidades reprobadas. En este periodo solo puedes inscribir unidades para"
            + " regularizarte: reprobadas, pendientes por baja y obligatorias de semestres anteriores.";

    @Test
    public void avisoRn64ConDatosDelEstudianteYOmisionDePartesEnCero() throws Exception {
        TablaCurricularAsistidaBean estudiante = bean(false, 4, "BAIDOCUM", "BAIDOCUM");
        assertTrue(estudiante.isMostrarAvisoPendientesSinOfertaSimulador());
        assertEquals(estudiante.getAvisoPendientesSinOfertaSimulador(), N3
                + " 1 UD de las 4 reprobadas está disponible en 2027-1. 3 UD no se ofertan en 2027-1; revisa el Mapa curricular dinámico.");
        assertEquals(bean(true, 4, "BAIDOCUM").getAvisoPendientesSinOfertaSimulador(),
                "El estudiante tiene 4 o más unidades reprobadas. En este periodo solo puede inscribir unidades para regularizarse:"
                        + " reprobadas, pendientes por baja y obligatorias de semestres anteriores."
                        + " 1 UD de las 4 reprobadas está disponible en 2027-1."
                        + " 3 UD no se ofertan en 2027-1; puede revisarse en el Mapa curricular dinámico.");
        // Todas ofertadas: se omite la parte de "no se ofertan".
        assertEquals(bean(false, 4, "A", "B", "C", "D").getAvisoPendientesSinOfertaSimulador(),
                N3 + " 4 UD de las 4 reprobadas están disponibles en 2027-1.");
        // Ninguna ofertada: se omite la parte de "disponibles".
        assertEquals(bean(false, 5).getAvisoPendientesSinOfertaSimulador(),
                N3 + " 5 UD no se ofertan en 2027-1; revisa el Mapa curricular dinámico.");
    }

    @Test
    public void detalleDeLaUdNoMuestraEtiquetaDeNivelComoBoton() throws Exception {
        String vista = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")), StandardCharsets.UTF_8);
        assertFalse(vista.contains("class=\"motivo-tag "));
        assertFalse(vista.contains("'Informativo' : motivo.severidad"));
    }

    private TablaCurricularAsistidaBean bean(boolean gestor, int adeudos, String... reprobadasOfertadas) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setPeriodoActivo("2026-2");
        contexto.setInscripcionVigente(Boolean.TRUE);
        contexto.setEstadoOperativoSimulador("CURSAMIENTO_PROYECCION");
        bean.setContexto(contexto);
        ResultadoEvaluacionCurricularV2DTO v2 = new ResultadoEvaluacionCurricularV2DTO();
        v2.setAdeudosVigentes(Integer.valueOf(adeudos));
        asignar(bean, "resultadoEvaluacionV2", v2);
        asignar(bean, "decisionesV2PorPrograma", new HashMap<Long, Object>());
        asignar(bean, "vistaGestor", Boolean.valueOf(gestor));
        List<TablaCurricularAsistidaBean.FilaAsistidaDTO> filas = new ArrayList<TablaCurricularAsistidaBean.FilaAsistidaDTO>();
        long id = 1L;
        for (String clave : reprobadasOfertadas) {
            TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
            fila.setUdId(Long.valueOf(id++));
            fila.setClave(clave);
            fila.setSemestre(Integer.valueOf(3));
            fila.setOfertada(Boolean.TRUE);
            fila.setEstatusHistorico("NO_ACREDITADA");
            filas.add(fila);
        }
        TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
        semestre.setFilas(filas);
        asignar(bean, "semestres", new ArrayList<TablaCurricularAsistidaBean.SemestreAsistidoDTO>(Arrays.asList(semestre)));
        return bean;
    }

    private void asignar(Object bean, String campo, Object valor) throws Exception {
        Field field = TablaCurricularAsistidaBean.class.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
