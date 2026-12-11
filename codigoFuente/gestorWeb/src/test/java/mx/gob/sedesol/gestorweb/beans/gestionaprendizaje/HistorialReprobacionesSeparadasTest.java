package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview.ConstanciasBean;

/**
 * Validación de 169bb149, punto 4 (Bloque 14, 3.4). El Historial mostraba
 * "Reprobadas: 4" (adeudos vigentes) y la exportación oficial de QA-F dice 5.
 * Se separan "Reprobaciones históricas" (5) y "UD con adeudo vigente" (4) en
 * estudiante y gestor; el aviso de información parcial sale una vez.
 */
public class HistorialReprobacionesSeparadasTest {

    private static final String VISTAS = "WebContent/views/private/gestionAprendizaje/";

    @Test
    public void historialEstudianteYGestorSeparanHistoricasDeVigentes() throws Exception {
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setResultadosReprobatoriosInformativos(Integer.valueOf(5));
        resultado.setAdeudosVigentes(Integer.valueOf(4));

        ConstanciasBean estudiante = Mockito.mock(ConstanciasBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(ConstanciasBean.class, estudiante, "resumenHistorialV2", resultado);
        ExpedienteAlumnoBean gestor = Mockito.mock(ExpedienteAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
        asignar(ExpedienteAlumnoBean.class, gestor, "resumenOrientacionCurricularV2", resultado);

        assertEquals(estudiante.getReprobacionesHistoricasResumenHistorialV2(), Integer.valueOf(5));
        assertEquals(estudiante.getReprobadasResumenHistorialV2(), Integer.valueOf(4));
        assertEquals(gestor.getReprobacionesHistoricasResumenHistorialV2(), Integer.valueOf(5));
        assertEquals(gestor.getReprobadasResumenHistorialV2(), Integer.valueOf(4));

        for (String vista : new String[] { "alumnoView/constancias.xhtml", "alumnoView/constanciasAdmin.xhtml" }) {
            String xhtml = leer(VISTAS + vista);
            assertTrue(xhtml.contains("Reprobaciones históricas:"), vista);
            assertTrue(xhtml.contains("UD con adeudo vigente:"), vista);
            assertFalse(xhtml.contains("gw.alumno.constancias.reprobadas"), vista);
        }
    }

    @Test
    public void avisoDeInformacionParcialSaleUnaVezEnSituacionAcademica() throws Exception {
        String xhtml = leer(VISTAS + "alumnoView/tablaCurricularAsistida.xhtml");
        int apariciones = xhtml.split("tablaCurricularAsistidaBean.notaIndicadoresParciales", -1).length - 1;
        assertEquals(apariciones, 1);
    }

    private String leer(String ruta) throws Exception {
        return new String(Files.readAllBytes(Paths.get(ruta)), StandardCharsets.UTF_8);
    }

    private void asignar(Class<?> tipo, Object bean, String campo, Object valor) throws Exception {
        Field field = tipo.getDeclaredField(campo);
        field.setAccessible(true);
        field.set(bean, valor);
    }
}
