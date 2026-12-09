package mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2;

import java.io.Serializable;

/** Parámetros de lectura del ámbito PE2024/2027; no activa efectos escolares. */
public class ParametrosCurricularesV2DTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer oportunidadesPorUd = Integer.valueOf(3);
    private Integer calificacionMinimaAprobatoria = Integer.valueOf(60);
    private Integer cargaMinima = Integer.valueOf(3);
    private Integer cargaMaxRegular = Integer.valueOf(8);
    private Integer cargaMaxIrregular = Integer.valueOf(6);
    private Integer umbralRezagoSevero = Integer.valueOf(4);
    private Integer maxSemestresBajaTemporal = Integer.valueOf(3);
    private Integer optativasRequeridas = Integer.valueOf(8);
    /** Denominador de avance; pendiente de confirmación institucional. */
    private String totalCreditosAvance = "REQUISITO_SIN_ADICIONALES";
    private String ctr01PeriodoInicio = "2027-1";
    private Integer ctr01Semestre = Integer.valueOf(5);
    private String documentoRespaldo;
    private String vigencia;
    private String ambito;
    /** Tabla 2 RN-7.1; formato CLAVE:SEMESTRE, configurado por ámbito y vigencia. */
    private String catalogoOptativas;
    /** Decisiones pendientes de confirmación institucional; los valores por omisión preservan RN vigente. */
    private String tratamientoCeroSinBaja = "REPROBACION";
    private String tratamientoRecursamientoQuinto = "AVANCE_CONDICIONADO";
    /** Q5 para recursamiento de quinto cuando aplica RN-6.4. */
    private String tratamientoRecursamientoQuintoCon64 = "REGULARIZACION_64";
    private String tratamientoOptativasFaltantesQuintoAOcho = "BLOQUEAR";
    private String tratamientoBloqueOptativaBajaOSustituta = "AMBOS_BLOQUES";
    /** RN-4.2: una UD B2 restringida siempre ocupa lugar en el máximo. */
    private String tratamientoUdB2SeriadaCarga = "SOLO_MAX";
    /** RN 20261208, 4.2 d: criterio para proponer el semestre de inscripción activo. */
    /** RN 20261209, 6.9: la propuesta parte del semestre de referencia. */
    private String semestreAInscribir = "REFERENCIA_6_9";
    /** RN 20261209, 4.2 d: las obligatorias anteriores nunca inscritas son regularización. */
    private String preseleccionAnterioresNuncaInscritas = "PRIORIDAD_REGULARIZACION";
    private String documentoRespaldoDecisionesPendientes;
    private String vigenciaDecisionesPendientes;
    /** Comunicado institucional de consulta aplicable a un periodo específico. */
    private String periodoComunicadoInstitucional;
    private String textoComunicadoInstitucional;
    private String referenciaComunicadoInstitucional;
    private String vigenciaComunicadoInstitucional;
    /** G1/G2: supuestos provisionales de cierre académico, configurables sin alterar datos. */
    private String tratamientoG1ActaAbierta = "EN_CURSO_HASTA_CIERRE_ACTA";
    private String tratamientoG2ActaCerrada = "ACTA_CERRADA_RESULTADO_DEFINITIVO";
    private String documentoRespaldoG1G2;
    private String vigenciaG1G2;
    /** G3: calendario institucional B2; vacío conserva la revisión por falta de fuente. */
    private String calendarioConfirmacionAjusteB2;
    private String documentoRespaldoG3;
    private String vigenciaG3;
    public Integer getOportunidadesPorUd() { return oportunidadesPorUd; } public void setOportunidadesPorUd(Integer v) { oportunidadesPorUd = v; }
    public Integer getCalificacionMinimaAprobatoria() { return calificacionMinimaAprobatoria; } public void setCalificacionMinimaAprobatoria(Integer v) { calificacionMinimaAprobatoria = v; }
    public Integer getCargaMinima() { return cargaMinima; } public void setCargaMinima(Integer v) { cargaMinima = v; }
    public Integer getCargaMaxRegular() { return cargaMaxRegular; } public void setCargaMaxRegular(Integer v) { cargaMaxRegular = v; }
    public Integer getCargaMaxIrregular() { return cargaMaxIrregular; } public void setCargaMaxIrregular(Integer v) { cargaMaxIrregular = v; }
    public Integer getUmbralRezagoSevero() { return umbralRezagoSevero; } public void setUmbralRezagoSevero(Integer v) { umbralRezagoSevero = v; }
    public Integer getMaxSemestresBajaTemporal() { return maxSemestresBajaTemporal; } public void setMaxSemestresBajaTemporal(Integer v) { maxSemestresBajaTemporal = v; }
    public Integer getOptativasRequeridas() { return optativasRequeridas; } public void setOptativasRequeridas(Integer v) { optativasRequeridas = v; }
    public String getTotalCreditosAvance() { return totalCreditosAvance; } public void setTotalCreditosAvance(String v) { totalCreditosAvance = v; }
    public String getCtr01PeriodoInicio() { return ctr01PeriodoInicio; } public void setCtr01PeriodoInicio(String v) { ctr01PeriodoInicio = v; }
    public Integer getCtr01Semestre() { return ctr01Semestre; } public void setCtr01Semestre(Integer v) { ctr01Semestre = v; }
    public String getDocumentoRespaldo() { return documentoRespaldo; } public void setDocumentoRespaldo(String v) { documentoRespaldo = v; }
    public String getVigencia() { return vigencia; } public void setVigencia(String v) { vigencia = v; }
    public String getAmbito() { return ambito; } public void setAmbito(String v) { ambito = v; }
    public String getCatalogoOptativas() { return catalogoOptativas; } public void setCatalogoOptativas(String v) { catalogoOptativas = v; }
    public String getTratamientoCeroSinBaja() { return tratamientoCeroSinBaja; } public void setTratamientoCeroSinBaja(String v) { tratamientoCeroSinBaja = v; }
    public String getTratamientoRecursamientoQuinto() { return tratamientoRecursamientoQuinto; } public void setTratamientoRecursamientoQuinto(String v) { tratamientoRecursamientoQuinto = v; }
    public String getTratamientoRecursamientoQuintoCon64() { return tratamientoRecursamientoQuintoCon64; } public void setTratamientoRecursamientoQuintoCon64(String v) { tratamientoRecursamientoQuintoCon64 = v; }
    public String getTratamientoOptativasFaltantesQuintoAOcho() { return tratamientoOptativasFaltantesQuintoAOcho; } public void setTratamientoOptativasFaltantesQuintoAOcho(String v) { tratamientoOptativasFaltantesQuintoAOcho = v; }
    public String getTratamientoBloqueOptativaBajaOSustituta() { return tratamientoBloqueOptativaBajaOSustituta; } public void setTratamientoBloqueOptativaBajaOSustituta(String v) { tratamientoBloqueOptativaBajaOSustituta = v; }
    public String getTratamientoUdB2SeriadaCarga() { return tratamientoUdB2SeriadaCarga; } public void setTratamientoUdB2SeriadaCarga(String v) { tratamientoUdB2SeriadaCarga = v; }
    public String getSemestreAInscribir() { return semestreAInscribir; } public void setSemestreAInscribir(String v) { semestreAInscribir = v; }
    public String getPreseleccionAnterioresNuncaInscritas() { return preseleccionAnterioresNuncaInscritas; }
    public void setPreseleccionAnterioresNuncaInscritas(String v) { preseleccionAnterioresNuncaInscritas = v; }
    public String getDocumentoRespaldoDecisionesPendientes() { return documentoRespaldoDecisionesPendientes; } public void setDocumentoRespaldoDecisionesPendientes(String v) { documentoRespaldoDecisionesPendientes = v; }
    public String getVigenciaDecisionesPendientes() { return vigenciaDecisionesPendientes; } public void setVigenciaDecisionesPendientes(String v) { vigenciaDecisionesPendientes = v; }
    public String getPeriodoComunicadoInstitucional() { return periodoComunicadoInstitucional; } public void setPeriodoComunicadoInstitucional(String v) { periodoComunicadoInstitucional = v; }
    public String getTextoComunicadoInstitucional() { return textoComunicadoInstitucional; } public void setTextoComunicadoInstitucional(String v) { textoComunicadoInstitucional = v; }
    public String getReferenciaComunicadoInstitucional() { return referenciaComunicadoInstitucional; } public void setReferenciaComunicadoInstitucional(String v) { referenciaComunicadoInstitucional = v; }
    public String getVigenciaComunicadoInstitucional() { return vigenciaComunicadoInstitucional; } public void setVigenciaComunicadoInstitucional(String v) { vigenciaComunicadoInstitucional = v; }
    public String getTratamientoG1ActaAbierta() { return tratamientoG1ActaAbierta; } public void setTratamientoG1ActaAbierta(String v) { tratamientoG1ActaAbierta = v; }
    public String getTratamientoG2ActaCerrada() { return tratamientoG2ActaCerrada; } public void setTratamientoG2ActaCerrada(String v) { tratamientoG2ActaCerrada = v; }
    public String getDocumentoRespaldoG1G2() { return documentoRespaldoG1G2; } public void setDocumentoRespaldoG1G2(String v) { documentoRespaldoG1G2 = v; }
    public String getVigenciaG1G2() { return vigenciaG1G2; } public void setVigenciaG1G2(String v) { vigenciaG1G2 = v; }
    public String getCalendarioConfirmacionAjusteB2() { return calendarioConfirmacionAjusteB2; } public void setCalendarioConfirmacionAjusteB2(String v) { calendarioConfirmacionAjusteB2 = v; }
    public String getDocumentoRespaldoG3() { return documentoRespaldoG3; } public void setDocumentoRespaldoG3(String v) { documentoRespaldoG3 = v; }
    public String getVigenciaG3() { return vigenciaG3; } public void setVigenciaG3(String v) { vigenciaG3 = v; }
}
