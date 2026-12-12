package mx.gob.sedesol.basegestor.service.impl.gestionescolar;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.sql.SQLException;

import javax.persistence.PersistenceException;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ConfiguracionEvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ContextoEvaluacionCurricularV2Adapter;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.EvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.TrazabilidadEvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.ConfiguracionEvaluacionCurricularV2ServiceImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.VerificadorEsquemaTrazabilidadCurricularV2;

/**
 * Ambiente sin los objetos de la migración 39/40: sin parámetros de la regla
 * EVALUACION_CURRICULAR_V2, sin tablas de trazabilidad o con escritura fallida.
 * La consulta que consumen el Hub y el Historial debe devolver el resultado completo.
 */
public class EvaluacionSombraSinEsquemaV2Test {

    private static final String[] PROPIEDADES = { "EVALUACION_V2_HABILITADA", "REGLAS_V2_MODO_SOMBRA",
            "REGLAS_V2_VERSION", "V2_TRAZABILIDAD_SOMBRA_HABILITADA" };

    private static final String MENSAJE_TRAZA = "No fue posible registrar la trazabilidad de la evaluación; la información vigente permanece sin cambios.";

    @Test
    public void sinParametrosLaConfiguracionNoDependeDeLaBdYLaEvaluacionSeEntrega() throws Exception {
        String[] anteriores = limpiarPropiedades();
        try {
            ResultadoEvaluacionCurricularV2DTO esperado = resultadoCompleto();
            Escenario escenario = new Escenario(esperado, false);
            inyectar(escenario.servicio, "configuracionEvaluacionCurricularV2Service",
                    new ConfiguracionEvaluacionCurricularV2ServiceImpl());

            ResultadoEvaluacionCurricularV2DTO obtenido = escenario.servicio.obtenerEvaluacionCurricularSombra(Long.valueOf(71L));

            assertSame(obtenido, esperado);
            assertEquals(obtenido.getUnidadesAcreditadas(), Integer.valueOf(16));
            assertFalse(obtenido.getMensajes().contains("La evaluación curricular no está disponible por configuración."));
            Mockito.verify(escenario.evaluador).evaluarSombra(escenario.contextoSombra);
        } finally {
            restaurarPropiedades(anteriores);
        }
    }

    @Test
    public void sinTablasDeTrazabilidadNoSeEscribeYElResultadoQuedaCompleto() throws Exception {
        ResultadoEvaluacionCurricularV2DTO esperado = resultadoCompleto();
        Escenario escenario = new Escenario(esperado, false);

        ResultadoEvaluacionCurricularV2DTO obtenido = escenario.servicio.obtenerEvaluacionCurricularSombra(Long.valueOf(72L));

        assertSame(obtenido, esperado);
        assertEquals(obtenido.getTotalUnidadesPlan(), Integer.valueOf(49));
        assertFalse(obtenido.getMensajes().contains(MENSAJE_TRAZA));
        Mockito.verifyZeroInteractions(escenario.trazabilidad);
    }

    @Test
    public void fallaDeEscrituraDeLaTrazaNoInterrumpeLaConsulta() throws Exception {
        ResultadoEvaluacionCurricularV2DTO esperado = resultadoCompleto();
        Escenario escenario = new Escenario(esperado, true);
        SQLException truncado = new SQLException("Data too long for column 'huella_oferta' at row 1", "22001", 1406);
        Mockito.when(escenario.trazabilidad.registrarSombra(escenario.contextoSombra, esperado))
                .thenThrow(new PersistenceException("could not execute statement", truncado));

        ResultadoEvaluacionCurricularV2DTO obtenido = escenario.servicio.obtenerEvaluacionCurricularSombra(Long.valueOf(73L));

        assertSame(obtenido, esperado);
        assertEquals(obtenido.getAdeudosVigentes(), Integer.valueOf(4));
        assertTrue(obtenido.getMensajes().contains(MENSAJE_TRAZA));
    }

    @Test
    public void elAvisoDeFallaDeTrazaNoIncluyeElMensajeDeLaExcepcion() {
        SQLException duplicado = new SQLException("Duplicate entry '123-4-PRUEBA' for key 'uq'", "23000", 1062);
        String descripcion = AsistenteInscripcionServiceImpl.descripcionFallaTrazabilidad(
                new PersistenceException("could not execute statement", duplicado));

        assertEquals(descripcion, "SQLException, código SQL 1062");
        assertFalse(descripcion.contains("123"));
    }

    private static ResultadoEvaluacionCurricularV2DTO resultadoCompleto() {
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        resultado.setUnidadesAcreditadas(Integer.valueOf(16));
        resultado.setTotalUnidadesPlan(Integer.valueOf(49));
        resultado.setAdeudosVigentes(Integer.valueOf(4));
        return resultado;
    }

    private static final class Escenario {
        final AsistenteInscripcionServiceImpl servicio = Mockito.spy(new AsistenteInscripcionServiceImpl());
        final ContextoEvaluacionCurricularV2DTO contextoSombra = new ContextoEvaluacionCurricularV2DTO();
        final EvaluacionCurricularV2Service evaluador = Mockito.mock(EvaluacionCurricularV2Service.class);
        final TrazabilidadEvaluacionCurricularV2Service trazabilidad = Mockito.mock(TrazabilidadEvaluacionCurricularV2Service.class);

        Escenario(ResultadoEvaluacionCurricularV2DTO resultado, boolean tablasDisponibles) throws Exception {
            AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
            ContextoEvaluacionCurricularV2Adapter adaptador = Mockito.mock(ContextoEvaluacionCurricularV2Adapter.class);
            VerificadorEsquemaTrazabilidadCurricularV2 verificador = Mockito.mock(VerificadorEsquemaTrazabilidadCurricularV2.class);
            ConfiguracionEvaluacionCurricularV2Service configuraciones = new ConfiguracionEvaluacionCurricularV2ServiceImpl();
            Mockito.doReturn(contexto).when(servicio).obtenerContextoAsistido(Mockito.anyLong());
            Mockito.when(adaptador.construirDesdeAsistente(contexto)).thenReturn(contextoSombra);
            Mockito.when(evaluador.evaluarSombra(contextoSombra)).thenReturn(resultado);
            Mockito.when(verificador.estaDisponible()).thenReturn(tablasDisponibles);
            inyectar(servicio, "configuracionEvaluacionCurricularV2Service", configuraciones);
            inyectar(servicio, "contextoEvaluacionCurricularV2Adapter", adaptador);
            inyectar(servicio, "evaluacionCurricularV2Service", evaluador);
            inyectar(servicio, "trazabilidadEvaluacionCurricularV2Service", trazabilidad);
            inyectar(servicio, "verificadorEsquemaTrazabilidadCurricularV2", verificador);
        }
    }

    private static String[] limpiarPropiedades() {
        String[] anteriores = new String[PROPIEDADES.length];
        for (int i = 0; i < PROPIEDADES.length; i++) {
            anteriores[i] = System.getProperty(PROPIEDADES[i]);
            System.clearProperty(PROPIEDADES[i]);
        }
        return anteriores;
    }

    private static void restaurarPropiedades(String[] anteriores) {
        for (int i = 0; i < PROPIEDADES.length; i++) {
            if (anteriores[i] == null) System.clearProperty(PROPIEDADES[i]);
            else System.setProperty(PROPIEDADES[i], anteriores[i]);
        }
    }

    private static void inyectar(Object destino, String campo, Object valor) throws Exception {
        Class<?> tipo = destino.getClass();
        while (tipo != null) {
            try {
                Field field = tipo.getDeclaredField(campo);
                field.setAccessible(true);
                field.set(destino, valor);
                return;
            } catch (NoSuchFieldException e) {
                tipo = tipo.getSuperclass();
            }
        }
        throw new NoSuchFieldException(campo);
    }
}
