package mx.gob.sedesol.basegestor.gestionescolar.v2;

import static org.testng.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.apache.log4j.AppenderSkeleton;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.log4j.spi.LoggingEvent;

import javax.sql.DataSource;

import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.VerificadorEsquemaTrazabilidadCurricularV2;

public class VerificadorEsquemaTrazabilidadCurricularV2Test {

    @Test
    public void reportaSoloTablasDeTrazabilidadFaltantesSinBloquearEvaluacion() throws Exception {
        DataSource fuente = mock(DataSource.class);
        Connection conexion = mock(Connection.class);
        DatabaseMetaData metadatos = mock(DatabaseMetaData.class);
        ResultSet presente = mock(ResultSet.class);
        ResultSet ausente = mock(ResultSet.class);
        when(fuente.getConnection()).thenReturn(conexion);
        when(conexion.getMetaData()).thenReturn(metadatos);
        when(presente.next()).thenReturn(true);
        when(ausente.next()).thenReturn(false);
        when(metadatos.getTables(null, null, "tbl_evaluacion_curricular_v2", new String[] { "TABLE" }))
                .thenReturn(presente);
        when(metadatos.getTables(null, null, "tbl_evaluacion_curricular_ud_v2", new String[] { "TABLE" }))
                .thenReturn(ausente);
        when(metadatos.getTables(null, null, "TBL_EVALUACION_CURRICULAR_UD_V2", new String[] { "TABLE" }))
                .thenReturn(ausente);
        when(metadatos.getTables(null, null, "tbl_evaluacion_curricular_regla_v2", new String[] { "TABLE" }))
                .thenReturn(presente);
        when(metadatos.getTables(null, null, "tbl_evaluacion_curricular_excepcion_v2", new String[] { "TABLE" }))
                .thenReturn(presente);

        VerificadorEsquemaTrazabilidadCurricularV2 verificador = new VerificadorEsquemaTrazabilidadCurricularV2();
        Set<String> faltantes = verificador.tablasFaltantes(fuente);

        assertEquals(1, faltantes.size());
        assertEquals(true, faltantes.contains("tbl_evaluacion_curricular_ud_v2"));
    }

    @Test
    public void noAutorizaPersistenciaCuandoFaltaUnaTablaYConservaElResultadoEnCache() throws Exception {
        DataSource fuente = fuenteConTablas(false);
        VerificadorEsquemaTrazabilidadCurricularV2 verificador = new VerificadorEsquemaTrazabilidadCurricularV2();
        verificador.setDataSource(fuente);

        assertEquals(verificador.estaDisponible(), false);
        assertEquals(verificador.estaDisponible(), false);
        verify(fuente, times(1)).getConnection();
    }

    @Test
    public void autorizaPersistenciaCuandoLasCuatroTablasExisten() throws Exception {
        VerificadorEsquemaTrazabilidadCurricularV2 verificador = new VerificadorEsquemaTrazabilidadCurricularV2();
        verificador.setDataSource(fuenteConTablas(true));

        assertEquals(verificador.estaDisponible(), true);
    }

    @Test
    public void tablasAusentesEmitenUnSoloAvisoSinPedirScriptsNiIds() throws Exception {
        final List<String> avisos = new ArrayList<String>();
        AppenderSkeleton captura = new AppenderSkeleton() {
            @Override protected void append(LoggingEvent evento) {
                if (Level.WARN.equals(evento.getLevel())) avisos.add(String.valueOf(evento.getMessage()));
            }
            @Override public void close() { }
            @Override public boolean requiresLayout() { return false; }
        };
        Logger logger = Logger.getLogger(VerificadorEsquemaTrazabilidadCurricularV2.class);
        logger.addAppender(captura);
        try {
            VerificadorEsquemaTrazabilidadCurricularV2 verificador = new VerificadorEsquemaTrazabilidadCurricularV2();
            verificador.setDataSource(fuenteConTablas(false));
            verificador.verificarAlArrancar();
            // Una nueva verificación del mismo proceso no repite el aviso.
            verificador.setDataSource(fuenteConTablas(false));
            assertEquals(verificador.estaDisponible(), false);
        } finally {
            logger.removeAppender(captura);
        }

        assertEquals(avisos.size(), 1);
        assertEquals(avisos.get(0), "[MOTOR_CURRICULAR_V2] Tablas de trazabilidad RN 9.5 no presentes; "
                + "la traza se omite en esta entrega y la consulta continúa sin cambios. No se requiere acción.");
        assertEquals(avisos.get(0).contains("39_fase0") || avisos.get(0).contains("40_fase1d")
                || avisos.get(0).contains("Aplicar"), false);
        assertEquals(avisos.get(0).matches(".*\\d{3,}.*"), false);
    }

    private DataSource fuenteConTablas(boolean todasPresentes) throws Exception {
        DataSource fuente = mock(DataSource.class);
        Connection conexion = mock(Connection.class);
        DatabaseMetaData metadatos = mock(DatabaseMetaData.class);
        ResultSet presente = mock(ResultSet.class);
        ResultSet ausente = mock(ResultSet.class);
        when(fuente.getConnection()).thenReturn(conexion);
        when(conexion.getMetaData()).thenReturn(metadatos);
        when(presente.next()).thenReturn(true);
        when(ausente.next()).thenReturn(false);
        String[] tablas = { "tbl_evaluacion_curricular_v2", "tbl_evaluacion_curricular_ud_v2",
                "tbl_evaluacion_curricular_regla_v2", "tbl_evaluacion_curricular_excepcion_v2" };
        for (String tabla : tablas) {
            when(metadatos.getTables(null, null, tabla, new String[] { "TABLE" }))
                    .thenReturn(todasPresentes ? presente : ausente);
            when(metadatos.getTables(null, null, tabla.toUpperCase(), new String[] { "TABLE" }))
                    .thenReturn(ausente);
        }
        return fuente;
    }
}
