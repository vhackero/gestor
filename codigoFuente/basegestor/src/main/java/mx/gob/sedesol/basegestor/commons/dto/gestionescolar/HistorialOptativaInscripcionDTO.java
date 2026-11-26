package mx.gob.sedesol.basegestor.commons.dto.gestionescolar;

import java.io.Serializable;

public final class HistorialOptativaInscripcionDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String unidad;
    private final String periodo;
    private final String caracter;
    private final String resultado;
    private final Double calificacion;
    private final Long idAdeudo;
    private final Long inscripcionAnterior;
    private final Long oportunidadesAcumuladas;
    private final Integer limiteAcumulado;
    private final Integer sustituciones;
    private final Boolean adeudoVigente;

    public HistorialOptativaInscripcionDTO(String unidad, String periodo, String caracter, String resultado,
            Double calificacion, Long idAdeudo, Long inscripcionAnterior, Long oportunidadesAcumuladas,
            Integer limiteAcumulado, Integer sustituciones, Boolean adeudoVigente) {
        this.unidad = unidad;
        this.periodo = periodo;
        this.caracter = caracter;
        this.resultado = resultado;
        this.calificacion = calificacion;
        this.idAdeudo = idAdeudo;
        this.inscripcionAnterior = inscripcionAnterior;
        this.oportunidadesAcumuladas = oportunidadesAcumuladas;
        this.limiteAcumulado = limiteAcumulado;
        this.sustituciones = sustituciones;
        this.adeudoVigente = adeudoVigente;
    }

    public String getUnidad() { return unidad; }
    public String getPeriodo() { return periodo; }
    public String getCaracter() { return caracter; }
    public String getResultado() { return resultado; }
    public Double getCalificacion() { return calificacion; }
    public Long getIdAdeudo() { return idAdeudo; }
    public Long getInscripcionAnterior() { return inscripcionAnterior; }
    public Long getOportunidadesAcumuladas() { return oportunidadesAcumuladas; }
    public Integer getLimiteAcumulado() { return limiteAcumulado; }
    public Integer getSustituciones() { return sustituciones; }
    public Boolean getAdeudoVigente() { return adeudoVigente; }
    public Long getOportunidadesDisponibles() {
        return Boolean.TRUE.equals(adeudoVigente) && limiteAcumulado != null && oportunidadesAcumuladas != null
            ? Math.max(0L, limiteAcumulado - oportunidadesAcumuladas) : null;
    }
}
