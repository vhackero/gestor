package mx.gob.sedesol.basegestor.commons.dto.gestionescolar;

import java.io.Serializable;

/** Relación formal entre un adeudo de optativa adicional y su UD actual. */
public class SustitucionOptativaAdicionalDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long idAdeudoOriginal;
    private String claveOriginal;
    private String claveActual;
    private Integer oportunidadesConsumidas;
    private Integer oportunidadesDisponibles;
    private Integer sustitucionesUtilizadas;
    private Integer limiteSustituciones;
    private String situacion;

    public Long getIdAdeudoOriginal() { return idAdeudoOriginal; }
    public void setIdAdeudoOriginal(Long valor) { idAdeudoOriginal = valor; }
    public String getClaveOriginal() { return claveOriginal; }
    public void setClaveOriginal(String valor) { claveOriginal = valor; }
    public String getClaveActual() { return claveActual; }
    public void setClaveActual(String valor) { claveActual = valor; }
    public Integer getOportunidadesConsumidas() { return oportunidadesConsumidas; }
    public void setOportunidadesConsumidas(Integer valor) { oportunidadesConsumidas = valor; }
    public Integer getOportunidadesDisponibles() { return oportunidadesDisponibles; }
    public void setOportunidadesDisponibles(Integer valor) { oportunidadesDisponibles = valor; }
    public Integer getSustitucionesUtilizadas() { return sustitucionesUtilizadas; }
    public void setSustitucionesUtilizadas(Integer valor) { sustitucionesUtilizadas = valor; }
    public Integer getLimiteSustituciones() { return limiteSustituciones; }
    public void setLimiteSustituciones(Integer valor) { limiteSustituciones = valor; }
    public String getSituacion() { return situacion; }
    public void setSituacion(String valor) { situacion = valor; }
}
