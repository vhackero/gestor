package mx.gob.sedesol.basegestor.commons.dto.gestionescolar;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.PeriodoTrayectoriaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.IntentoAcreditacionUnidadV2DTO;

public class AsistenteInscripcionContextoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private InscripcionContextoDTO contextoBase;
    private Long idProcesoInscripcion;

    private String periodoActivo;
    private String situacionAcademicaPeriodo;
    private String subtipoSituacionAcademica;

    private Integer cargaMinima;
    private Integer cargaMaxima;

    private Integer creditosAcumulados;
    private Integer creditosTotalesPlan;
    private Double porcentajeCreditosCompletados;
    private Double promedioPronosticado;
    private Integer totalReprobadasAcumuladas;
    private Boolean restriccionCuatroOMasReprobadas;
    private Boolean cierreAnualCumplido;
    private Integer anioObligatorioPendiente;
    private Boolean reglaCargaFijaNuevoIngreso;
    private Boolean inscripcionVigente;
    private Boolean ofertaVigenteReal;
    private String estadoOperativoSimulador;
    private String modoProyeccion;
    /** RN 20261208, 4.2 d: referencia y propuesta para la preselección del periodo activo. */
    private Integer semestreReferenciaRn69;
    private Integer semestreAInscribir;
    private String criterioSemestreAInscribir;

    private String mensajeResumenPeriodo;
    private String recomendacionInicial;
    private DiagnosticoAcademicoDTO diagnosticoActual;
    private PendientesPlanDTO pendientesPlan;
    private RiesgoAcademicoDTO riesgos;
    private ProyeccionSiguientePeriodoDTO proyeccionSiguientePeriodo;
    private OportunidadAcademicaDTO oportunidades;
    private TrayectoriaPermanenciaDTO trayectoriaPermanencia;
    private MetadatosConsultaAsistenteDTO metadatosConsulta;
    /** Intentos reprobados por identidad curricular de UD; no modifica el historial. */
    private Map<Long, Long> intentosReprobadosPorUd;
    private Boolean intentosReprobadosDisponibles;

    private List<String> reglasActivas;
    private List<String> pendientesCriticos;
    private List<UnidadDecisionInscripcionDTO> unidades;
    /** Malla completa del plan, distinta de la oferta/candidatas del periodo. */
    private List<UnidadDecisionInscripcionDTO> unidadesMapaPlan;
    private List<UnidadDecisionInscripcionDTO> unidadesCandidatasPeriodo;
    /** Sólo movimientos formales; la ausencia no permite inferir sustituciones. */
    private List<SustitucionOptativaAdicionalDTO> sustitucionesOptativasAdicionales;
    private List<PeriodoTrayectoriaV2DTO> periodosTrayectoriaV2;
    private List<IntentoAcreditacionUnidadV2DTO> historialIntentosV2;
    private List<EscenarioCargaDTO> escenarios;

    private String auditoriaDecisionId;

    public AsistenteInscripcionContextoDTO() {
        this.reglasActivas = new ArrayList<String>();
        this.pendientesCriticos = new ArrayList<String>();
        this.unidades = new ArrayList<UnidadDecisionInscripcionDTO>();
        this.unidadesMapaPlan = new ArrayList<UnidadDecisionInscripcionDTO>();
        this.unidadesCandidatasPeriodo = new ArrayList<UnidadDecisionInscripcionDTO>();
        this.sustitucionesOptativasAdicionales = new ArrayList<SustitucionOptativaAdicionalDTO>();
        this.periodosTrayectoriaV2 = new ArrayList<PeriodoTrayectoriaV2DTO>();
        this.historialIntentosV2 = new ArrayList<IntentoAcreditacionUnidadV2DTO>();
        this.escenarios = new ArrayList<EscenarioCargaDTO>();
        this.intentosReprobadosPorUd = new HashMap<Long, Long>();
        this.intentosReprobadosDisponibles = Boolean.FALSE;
    }

    public InscripcionContextoDTO getContextoBase() {
        return contextoBase;
    }

    public void setContextoBase(InscripcionContextoDTO contextoBase) {
        this.contextoBase = contextoBase;
    }

    public Long getIdProcesoInscripcion() {
        return idProcesoInscripcion;
    }

    public void setIdProcesoInscripcion(Long idProcesoInscripcion) {
        this.idProcesoInscripcion = idProcesoInscripcion;
    }

    public String getPeriodoActivo() {
        return periodoActivo;
    }

    public void setPeriodoActivo(String periodoActivo) {
        this.periodoActivo = periodoActivo;
    }

    public String getSituacionAcademicaPeriodo() {
        return situacionAcademicaPeriodo;
    }

    public void setSituacionAcademicaPeriodo(String situacionAcademicaPeriodo) {
        this.situacionAcademicaPeriodo = situacionAcademicaPeriodo;
    }

    public String getSubtipoSituacionAcademica() {
        return subtipoSituacionAcademica;
    }

    public void setSubtipoSituacionAcademica(String subtipoSituacionAcademica) {
        this.subtipoSituacionAcademica = subtipoSituacionAcademica;
    }

    public Integer getCargaMinima() {
        return cargaMinima;
    }

    public void setCargaMinima(Integer cargaMinima) {
        this.cargaMinima = cargaMinima;
    }

    public Integer getCargaMaxima() {
        return cargaMaxima;
    }

    public void setCargaMaxima(Integer cargaMaxima) {
        this.cargaMaxima = cargaMaxima;
    }

    public Integer getCreditosAcumulados() {
        return creditosAcumulados;
    }

    public void setCreditosAcumulados(Integer creditosAcumulados) {
        this.creditosAcumulados = creditosAcumulados;
    }

    public Integer getCreditosTotalesPlan() {
        return creditosTotalesPlan;
    }

    public void setCreditosTotalesPlan(Integer creditosTotalesPlan) {
        this.creditosTotalesPlan = creditosTotalesPlan;
    }

    public Double getPorcentajeCreditosCompletados() {
        return porcentajeCreditosCompletados;
    }

    public void setPorcentajeCreditosCompletados(Double porcentajeCreditosCompletados) {
        this.porcentajeCreditosCompletados = porcentajeCreditosCompletados;
    }

    public Double getPromedioPronosticado() {
        return promedioPronosticado;
    }

    public void setPromedioPronosticado(Double promedioPronosticado) {
        this.promedioPronosticado = promedioPronosticado;
    }

    public Integer getTotalReprobadasAcumuladas() {
        return totalReprobadasAcumuladas;
    }

    public void setTotalReprobadasAcumuladas(Integer totalReprobadasAcumuladas) {
        this.totalReprobadasAcumuladas = totalReprobadasAcumuladas;
    }

    public Boolean getRestriccionCuatroOMasReprobadas() {
        return restriccionCuatroOMasReprobadas;
    }

    public void setRestriccionCuatroOMasReprobadas(Boolean restriccionCuatroOMasReprobadas) {
        this.restriccionCuatroOMasReprobadas = restriccionCuatroOMasReprobadas;
    }

    public Boolean getCierreAnualCumplido() {
        return cierreAnualCumplido;
    }

    public void setCierreAnualCumplido(Boolean cierreAnualCumplido) {
        this.cierreAnualCumplido = cierreAnualCumplido;
    }

    public Integer getAnioObligatorioPendiente() {
        return anioObligatorioPendiente;
    }

    public void setAnioObligatorioPendiente(Integer anioObligatorioPendiente) {
        this.anioObligatorioPendiente = anioObligatorioPendiente;
    }

    public Boolean getReglaCargaFijaNuevoIngreso() {
        return reglaCargaFijaNuevoIngreso;
    }

    public void setReglaCargaFijaNuevoIngreso(Boolean reglaCargaFijaNuevoIngreso) {
        this.reglaCargaFijaNuevoIngreso = reglaCargaFijaNuevoIngreso;
    }

    public Boolean getInscripcionVigente() {
        return inscripcionVigente;
    }

    public void setInscripcionVigente(Boolean inscripcionVigente) {
        this.inscripcionVigente = inscripcionVigente;
    }

    public Boolean getOfertaVigenteReal() {
        return ofertaVigenteReal;
    }

    public void setOfertaVigenteReal(Boolean ofertaVigenteReal) {
        this.ofertaVigenteReal = ofertaVigenteReal;
    }

    public String getEstadoOperativoSimulador() {
        return estadoOperativoSimulador;
    }

    public void setEstadoOperativoSimulador(String estadoOperativoSimulador) {
        this.estadoOperativoSimulador = estadoOperativoSimulador;
    }

    public String getModoProyeccion() {
        return modoProyeccion;
    }

    public void setModoProyeccion(String modoProyeccion) {
        this.modoProyeccion = modoProyeccion;
    }

    public Integer getSemestreReferenciaRn69() { return semestreReferenciaRn69; }
    public void setSemestreReferenciaRn69(Integer valor) { semestreReferenciaRn69 = valor; }
    public Integer getSemestreAInscribir() { return semestreAInscribir; }
    public void setSemestreAInscribir(Integer valor) { semestreAInscribir = valor; }
    public String getCriterioSemestreAInscribir() { return criterioSemestreAInscribir; }
    public void setCriterioSemestreAInscribir(String valor) { criterioSemestreAInscribir = valor; }

    public String getMensajeResumenPeriodo() {
        return mensajeResumenPeriodo;
    }

    public void setMensajeResumenPeriodo(String mensajeResumenPeriodo) {
        this.mensajeResumenPeriodo = mensajeResumenPeriodo;
    }

    public String getRecomendacionInicial() {
        return recomendacionInicial;
    }

    public void setRecomendacionInicial(String recomendacionInicial) {
        this.recomendacionInicial = recomendacionInicial;
    }

    public DiagnosticoAcademicoDTO getDiagnosticoActual() {
        return diagnosticoActual;
    }

    public void setDiagnosticoActual(DiagnosticoAcademicoDTO diagnosticoActual) {
        this.diagnosticoActual = diagnosticoActual;
    }

    public PendientesPlanDTO getPendientesPlan() {
        return pendientesPlan;
    }

    public void setPendientesPlan(PendientesPlanDTO pendientesPlan) {
        this.pendientesPlan = pendientesPlan;
    }

    public RiesgoAcademicoDTO getRiesgos() {
        return riesgos;
    }

    public void setRiesgos(RiesgoAcademicoDTO riesgos) {
        this.riesgos = riesgos;
    }

    public ProyeccionSiguientePeriodoDTO getProyeccionSiguientePeriodo() {
        return proyeccionSiguientePeriodo;
    }

    public void setProyeccionSiguientePeriodo(ProyeccionSiguientePeriodoDTO proyeccionSiguientePeriodo) {
        this.proyeccionSiguientePeriodo = proyeccionSiguientePeriodo;
    }

    public OportunidadAcademicaDTO getOportunidades() {
        return oportunidades;
    }

    public void setOportunidades(OportunidadAcademicaDTO oportunidades) {
        this.oportunidades = oportunidades;
    }

    public TrayectoriaPermanenciaDTO getTrayectoriaPermanencia() {
        return trayectoriaPermanencia;
    }

    public void setTrayectoriaPermanencia(TrayectoriaPermanenciaDTO trayectoriaPermanencia) {
        this.trayectoriaPermanencia = trayectoriaPermanencia;
    }

    public MetadatosConsultaAsistenteDTO getMetadatosConsulta() {
        return metadatosConsulta;
    }

    public void setMetadatosConsulta(MetadatosConsultaAsistenteDTO metadatosConsulta) {
        this.metadatosConsulta = metadatosConsulta;
    }

    public Map<Long, Long> getIntentosReprobadosPorUd() {
        return intentosReprobadosPorUd;
    }

    public void setIntentosReprobadosPorUd(Map<Long, Long> intentosReprobadosPorUd) {
        this.intentosReprobadosPorUd = intentosReprobadosPorUd == null
                ? new HashMap<Long, Long>() : new HashMap<Long, Long>(intentosReprobadosPorUd);
    }

    public Boolean getIntentosReprobadosDisponibles() {
        return intentosReprobadosDisponibles;
    }

    public void setIntentosReprobadosDisponibles(Boolean intentosReprobadosDisponibles) {
        this.intentosReprobadosDisponibles = intentosReprobadosDisponibles;
    }

    public List<String> getReglasActivas() {
        return reglasActivas;
    }

    public void setReglasActivas(List<String> reglasActivas) {
        this.reglasActivas = reglasActivas;
    }

    public List<String> getPendientesCriticos() {
        return pendientesCriticos;
    }

    public void setPendientesCriticos(List<String> pendientesCriticos) {
        this.pendientesCriticos = pendientesCriticos;
    }

    public List<UnidadDecisionInscripcionDTO> getUnidades() {
        return unidades;
    }

    public void setUnidades(List<UnidadDecisionInscripcionDTO> unidades) {
        this.unidades = unidades;
    }

    public List<UnidadDecisionInscripcionDTO> getUnidadesMapaPlan() { return unidadesMapaPlan; }
    public void setUnidadesMapaPlan(List<UnidadDecisionInscripcionDTO> valores) { unidadesMapaPlan = valores == null ? new ArrayList<UnidadDecisionInscripcionDTO>() : valores; }
    public List<UnidadDecisionInscripcionDTO> getUnidadesCandidatasPeriodo() { return unidadesCandidatasPeriodo; }
    public void setUnidadesCandidatasPeriodo(List<UnidadDecisionInscripcionDTO> valores) { unidadesCandidatasPeriodo = valores == null ? new ArrayList<UnidadDecisionInscripcionDTO>() : valores; }
    public List<SustitucionOptativaAdicionalDTO> getSustitucionesOptativasAdicionales() { return sustitucionesOptativasAdicionales; }
    public void setSustitucionesOptativasAdicionales(List<SustitucionOptativaAdicionalDTO> valores) {
        sustitucionesOptativasAdicionales = valores == null ? new ArrayList<SustitucionOptativaAdicionalDTO>() : valores;
    }
    public List<PeriodoTrayectoriaV2DTO> getPeriodosTrayectoriaV2() { return periodosTrayectoriaV2; }
    public void setPeriodosTrayectoriaV2(List<PeriodoTrayectoriaV2DTO> valores) { periodosTrayectoriaV2 = valores == null ? new ArrayList<PeriodoTrayectoriaV2DTO>() : valores; }
    public List<IntentoAcreditacionUnidadV2DTO> getHistorialIntentosV2() { return historialIntentosV2; }
    public void setHistorialIntentosV2(List<IntentoAcreditacionUnidadV2DTO> valores) { historialIntentosV2 = valores == null ? new ArrayList<IntentoAcreditacionUnidadV2DTO>() : valores; }

    public List<EscenarioCargaDTO> getEscenarios() {
        return escenarios;
    }

    public void setEscenarios(List<EscenarioCargaDTO> escenarios) {
        this.escenarios = escenarios;
    }

    public String getAuditoriaDecisionId() {
        return auditoriaDecisionId;
    }

    public void setAuditoriaDecisionId(String auditoriaDecisionId) {
        this.auditoriaDecisionId = auditoriaDecisionId;
    }

    /** RN 6.1.5: impedimentos de avance (CAUSA|VIGENCIA|referencia); null si no se pudieron consultar. */
    private List<String> impedimentosAvanceV2;
    public List<String> getImpedimentosAvanceV2() { return impedimentosAvanceV2; }
    public void setImpedimentosAvanceV2(List<String> valores) { impedimentosAvanceV2 = valores; }
}
