package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.SustitucionOptativaAdicionalDTO;

/** Cobertura de las seis tarjetas de UD prioritarias del Bloque 10-C. */
public class TablaCurricularAsistidaBloque10CTest {

    @Test
    public void sustitucionesMuestraCeroCuandoNoHayOptativasAdicionalesRegistradas() throws Exception {
        TablaCurricularAsistidaBean bean = beanConContexto(new AsistenteInscripcionContextoDTO());
        Mockito.doReturn(Integer.valueOf(0)).when(bean).getUnidadesOptativasAdicionalesActualesResumen();
        Mockito.doReturn(Integer.valueOf(0)).when(bean).getUnidadesOptativasAdicionalesAcreditadasResumen();

        assertTrue(bean.isSinOptativasAdicionalesRegistradasPrioritarias());
        assertEquals(bean.getConteoSustitucionesOptativasAdicionalesPrioritarias(), "0");
        assertEquals(bean.getUnidadConteoSustitucionesOptativasAdicionalesPrioritarias(), "casos");
        assertEquals(bean.getReferenciaSustitucionesPrioritarias(), "Sin UD optativas adicionales registradas.");
        assertEquals(bean.getMensajeSustitucionesOptativasAdicionalesPrioritarias(),
                "No has registrado unidades didácticas optativas adicionales con sustitución.");
    }

    @Test
    public void sustitucionesMarcaInformacionNoDisponibleCuandoHayOptativasAdicionalesSinRelacion() throws Exception {
        TablaCurricularAsistidaBean bean = beanConContexto(new AsistenteInscripcionContextoDTO());
        Mockito.doReturn(Integer.valueOf(1)).when(bean).getUnidadesOptativasAdicionalesActualesResumen();
        Mockito.doReturn(Integer.valueOf(0)).when(bean).getUnidadesOptativasAdicionalesAcreditadasResumen();

        assertEquals(bean.getConteoSustitucionesOptativasAdicionalesPrioritarias(), "—");
        assertEquals(bean.getUnidadConteoSustitucionesOptativasAdicionalesPrioritarias(), "casos");
        assertEquals(bean.getReferenciaSustitucionesPrioritarias(), "Información de sustituciones no disponible.");
        assertEquals(bean.getMensajeSustitucionesOptativasAdicionalesPrioritarias(),
                "Tus sustituciones de optativas adicionales se consultan en tu historial o con la instancia académica correspondiente.");
    }

    @Test
    public void sustitucionesPresentaRelacionFormalSinInferirElAdeudo() throws Exception {
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        SustitucionOptativaAdicionalDTO sustitucion = new SustitucionOptativaAdicionalDTO();
        sustitucion.setIdAdeudoOriginal(Long.valueOf(10L));
        sustitucion.setClaveOriginal("OP-ORIG");
        sustitucion.setClaveActual("OP-SUST");
        sustitucion.setOportunidadesConsumidas(Integer.valueOf(2));
        sustitucion.setOportunidadesDisponibles(Integer.valueOf(1));
        sustitucion.setSustitucionesUtilizadas(Integer.valueOf(1));
        sustitucion.setLimiteSustituciones(Integer.valueOf(2));
        sustitucion.setSituacion("Pendiente");
        contexto.setSustitucionesOptativasAdicionales(Arrays.asList(sustitucion));
        TablaCurricularAsistidaBean bean = beanConContexto(contexto);

        assertEquals(bean.getConteoSustitucionesOptativasAdicionalesPrioritarias(), "1");
        assertEquals(bean.getUnidadConteoSustitucionesOptativasAdicionalesPrioritarias(), "caso");
        assertEquals(bean.getReferenciaSustitucionesPrioritarias(), "Relación de adeudo y sustitutas verificada.");
        assertEquals(bean.getRutaSustitucionOptativaAdicionalPrioritaria(sustitucion), "OP-ORIG → OP-SUST");
        assertEquals(bean.getOportunidadesSustitucionOptativaAdicionalPrioritaria(sustitucion), "2 de 3 · 1 restantes");
        assertEquals(bean.getConteoSustitucionesOptativaAdicionalPrioritaria(sustitucion), "1 de 2");
    }

    @Test
    public void contadoresDeBajasMantienenConcordanciaGramatical() {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        Mockito.doReturn(Integer.valueOf(1)).when(bean).getConteoMovimientosBajaParcialPrioritarias();
        Mockito.doReturn(Integer.valueOf(2)).when(bean).getConteoBajasTemporalesPrioritarias();

        assertEquals(bean.getUnidadConteoMovimientosBajaParcialPrioritarias(), "movimiento");
        assertEquals(bean.getUnidadConteoBajasTemporalesPrioritarias(), "periodos");
    }

    @Test
    public void vistaConservaTextosAprobadosDelBloque10C() throws Exception {
        String vista = new String(Files.readAllBytes(Paths.get(
                "WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")),
                StandardCharsets.UTF_8);
        String bean = new String(Files.readAllBytes(Paths.get(
                "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/TablaCurricularAsistidaBean.java")),
                StandardCharsets.UTF_8);

        assertFalse(vista.contains("#{tablaCurricularAsistidaBean.notaReprobadasPrioritarias}"));
        assertTrue(vista.contains("Considera inscripciones concluidas y la actual (sin contar bajas autorizadas)."));
        assertTrue(vista.contains("#{tablaCurricularAsistidaBean.notaBajasTemporalesPrioritarias}"));
        assertTrue(bean.contains("Registro de oportunidades por UD"));
        assertTrue(bean.contains("Historial e inscripción actual consultados"));
        assertTrue(bean.contains("Bajas parciales aplicadas en tu trayectoria"));
        assertTrue(bean.contains("Con 4 o más UD reprobadas vigentes, la carga para tu próxima inscripción se limitará a solo inscribir UD para regularizar."));
        assertTrue(bean.contains("El semestre autorizado, la vigencia y la reincorporación se consultan en tu historial o con la instancia académica correspondiente."));
        assertTrue(bean.contains("Mientras no acredites una unidad didáctica antecedente, no podrás inscribir las unidades didácticas que dependen de ella."));
        assertTrue(bean.contains("Reincorporarte de forma continua te ayuda a concluir tu plan de estudios dentro del plazo máximo."));
		assertTrue(vista.contains("mostrarAvisoRegularizacionPrioritarias"));
        assertTrue(vista.contains("abrirSimuladorDesdePrioritarias"));
        assertTrue(vista.contains("mostrarNotaRecuperarProyeccion"));
        assertTrue(bean.contains("Menos UD al mismo tiempo: más tiempo para cada una."));
        assertTrue(bean.contains("RUTA_REGULARIZACION_NUNCA_INSCRITA"));
        assertTrue(bean.contains("Oportunidades agotadas: se canaliza a la DAEAE (RN 1.4)"));
    }

    private TablaCurricularAsistidaBean beanConContexto(AsistenteInscripcionContextoDTO contexto) throws Exception {
        TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("contexto");
        campo.setAccessible(true);
        campo.set(bean, contexto);
        return bean;
    }
}
