package mx.gob.sedesol.basegestor.commons.dto.gestionescolar;

/** Estado de una dependencia directa de seriacion para una UD del expediente. */
public enum EstadoSeriacionUnidadDTO {
    SIN_SERIACION,
    SERIACION_CUMPLIDA,
    /** Relacion B1 -> B2 del mismo periodo, condicionada a acreditar la antecedente. */
    PENDIENTE_POR_SERIACION,
    CONDICIONADA,
    EN_REVISION
}
