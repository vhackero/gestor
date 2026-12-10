package mx.gob.sedesol.basegestor.gestionescolar.v2;

import static org.testng.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.Set;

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
