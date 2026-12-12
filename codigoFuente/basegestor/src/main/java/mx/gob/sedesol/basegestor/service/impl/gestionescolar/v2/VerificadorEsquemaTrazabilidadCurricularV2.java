package mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Verifica de forma informativa que la trazabilidad RN 9.5 pueda persistirse.
 * La ausencia de tablas no bloquea la evaluacion en modo sombra.
 */
@Service
public class VerificadorEsquemaTrazabilidadCurricularV2 {

    private static final Logger LOGGER = Logger.getLogger(VerificadorEsquemaTrazabilidadCurricularV2.class);
    private static final Set<String> TABLAS_REQUERIDAS = new LinkedHashSet<String>(Arrays.asList(
            "tbl_evaluacion_curricular_v2",
            "tbl_evaluacion_curricular_ud_v2",
            "tbl_evaluacion_curricular_regla_v2",
            "tbl_evaluacion_curricular_excepcion_v2"));

    /** Aviso único por proceso; sin ids ni datos de la consulta. */
    static final String AVISO_TABLAS_AUSENTES = "[MOTOR_CURRICULAR_V2] Tablas de trazabilidad RN 9.5 no presentes; "
            + "la traza se omite en esta entrega y la consulta continúa sin cambios. No se requiere acción.";

    private final AtomicBoolean avisoTablasAusentesEmitido = new AtomicBoolean(false);

    @Autowired(required = false)
    private DataSource dataSource;

    /** Resultado cacheado para no consultar metadatos en cada evaluacion. */
    private volatile Boolean trazabilidadDisponible;

    @PostConstruct
    public void verificarAlArrancar() {
        trazabilidadDisponible = Boolean.valueOf(verificarDisponibilidad());
    }

    /**
     * La ausencia del esquema de auditoria no puede bloquear la consulta del
     * asistente. El valor se calcula una vez y se conserva durante el proceso.
     */
    public boolean estaDisponible() {
        Boolean disponible = trazabilidadDisponible;
        if (disponible == null) {
            synchronized (this) {
                if (trazabilidadDisponible == null) {
                    trazabilidadDisponible = Boolean.valueOf(verificarDisponibilidad());
                }
                disponible = trazabilidadDisponible;
            }
        }
        return Boolean.TRUE.equals(disponible);
    }

    private boolean verificarDisponibilidad() {
        if (dataSource == null) {
            LOGGER.warn("[MOTOR_CURRICULAR_V2] No se verifico la trazabilidad RN 9.5: DataSource no disponible. "
                    + "La evaluacion en modo sombra continua sin persistencia.");
            return false;
        }
        try {
            Set<String> faltantes = tablasFaltantes(dataSource);
            if (!faltantes.isEmpty()) {
                if (avisoTablasAusentesEmitido.compareAndSet(false, true)) {
                    LOGGER.warn(AVISO_TABLAS_AUSENTES);
                }
                return false;
            }
            return true;
        } catch (Exception e) {
            LOGGER.warn("[MOTOR_CURRICULAR_V2] No fue posible verificar el esquema de trazabilidad RN 9.5. "
                    + "La evaluacion en modo sombra continua sin bloquear la consulta.", e);
            return false;
        }
    }

    public Set<String> tablasFaltantes(DataSource fuente) throws Exception {
        Set<String> faltantes = new LinkedHashSet<String>();
        try (Connection conexion = fuente.getConnection()) {
            DatabaseMetaData metadatos = conexion.getMetaData();
            for (String tabla : TABLAS_REQUERIDAS) {
                if (!existeTabla(metadatos, tabla)) {
                    faltantes.add(tabla);
                }
            }
        }
        return faltantes;
    }

    private boolean existeTabla(DatabaseMetaData metadatos, String tabla) throws Exception {
        try (ResultSet resultado = metadatos.getTables(null, null, tabla, new String[] { "TABLE" })) {
            if (resultado.next()) {
                return true;
            }
        }
        try (ResultSet resultado = metadatos.getTables(null, null, tabla.toUpperCase(), new String[] { "TABLE" })) {
            return resultado.next();
        }
    }

    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
        this.trazabilidadDisponible = null;
    }
}
