package mx.gob.sedesol.gestorweb.commons.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class MallaDiagramaNodoDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private String id;
	private String texto;
	private String tipo;
	private String tipoPrograma;
	private String tipoBackgroundColor;
	private String tipoBorderColor;
	private String estatus;
	private String estatusVisual;
	private String estatusBackgroundColor;
	private String estatusBorderColor;
	private String calificacion;
	private Integer creditos;
	private boolean enCurso;
	private Integer semestre;
	private String textoCompacto;
	private boolean bloqueada;
	private String bloqueId;
	private Integer programaId;
	private String clavePrograma;
	private String detalleTipoUd;
	private String detalleEstatusHistorico;
	private String detalleEstatusPeriodo;
	private String detalleMotivoPrincipal;
	private String detalleAccionSugerida;
	private String detalleRiesgo;
	private boolean tieneDependencias;
	private String dependenciaTooltip;
	private String estatusIconClass;
	private int x;
	private int y;
	private int width;
	private int height;
	private List<String> incomingColors;
	private List<String> outgoingColors;

	public MallaDiagramaNodoDTO() {
	}

	public MallaDiagramaNodoDTO(String id, String texto, String tipo, int x, int y, int width, int height) {
		this.id = id;
		this.texto = texto;
		this.tipo = tipo;
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.incomingColors = new ArrayList<>();
		this.outgoingColors = new ArrayList<>();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getTipoPrograma() {
		return tipoPrograma;
	}

	public void setTipoPrograma(String tipoPrograma) {
		this.tipoPrograma = tipoPrograma;
	}

	public String getTipoBackgroundColor() {
		return tipoBackgroundColor;
	}

	public void setTipoBackgroundColor(String tipoBackgroundColor) {
		this.tipoBackgroundColor = tipoBackgroundColor;
	}

	public String getTipoBorderColor() {
		return tipoBorderColor;
	}

	public void setTipoBorderColor(String tipoBorderColor) {
		this.tipoBorderColor = tipoBorderColor;
	}

	public String getEstatus() {
		return estatus;
	}

	/**
	 * Conserva el estatus interno para la lógica de la malla, pero evita mostrar
	 * al estudiante el término técnico asociado al candado.
	 */
	public String getEstatusTooltip() {
		String estatusMostrado = getEstatusVisual();
		if ("Bloqueada".equalsIgnoreCase(estatusMostrado)) {
			return "Por cursar";
		}
		return "Aprobada".equalsIgnoreCase(estatusMostrado) ? "Acreditada" : estatusMostrado;
	}

	public void setEstatus(String estatus) {
		this.estatus = estatus;
	}

	public String getEstatusVisual() {
		return estatusVisual != null ? estatusVisual : estatus;
	}

	public void setEstatusVisual(String estatusVisual) {
		this.estatusVisual = estatusVisual;
	}

	public String getEstatusBackgroundColor() {
		return estatusBackgroundColor;
	}

	public void setEstatusBackgroundColor(String estatusBackgroundColor) {
		this.estatusBackgroundColor = estatusBackgroundColor;
	}

	public String getEstatusBorderColor() {
		return estatusBorderColor;
	}

	public void setEstatusBorderColor(String estatusBorderColor) {
		this.estatusBorderColor = estatusBorderColor;
	}

	public String getCalificacion() {
		return calificacion;
	}

	public void setCalificacion(String calificacion) {
		this.calificacion = calificacion;
	}

	public Integer getCreditos() {
		return creditos;
	}

	public void setCreditos(Integer creditos) {
		this.creditos = creditos;
	}

	public boolean isEnCurso() {
		return enCurso;
	}

	public void setEnCurso(boolean enCurso) {
		this.enCurso = enCurso;
	}

	public Integer getSemestre() {
		return semestre;
	}

	public void setSemestre(Integer semestre) {
		this.semestre = semestre;
	}

	public String getTextoCompacto() {
		return textoCompacto;
	}

	public void setTextoCompacto(String textoCompacto) {
		this.textoCompacto = textoCompacto;
	}

	public boolean isBloqueada() {
		return bloqueada;
	}

	public void setBloqueada(boolean bloqueada) {
		this.bloqueada = bloqueada;
	}

	public String getBloqueId() {
		return bloqueId;
	}

	public void setBloqueId(String bloqueId) {
		this.bloqueId = bloqueId;
	}

	public Integer getProgramaId() {
		return programaId;
	}

	public void setProgramaId(Integer programaId) {
		this.programaId = programaId;
	}

	public String getClavePrograma() {
		return clavePrograma;
	}

	public void setClavePrograma(String clavePrograma) {
		this.clavePrograma = clavePrograma;
	}

	public String getDetalleTipoUd() {
		return detalleTipoUd;
	}

	public void setDetalleTipoUd(String detalleTipoUd) {
		this.detalleTipoUd = detalleTipoUd;
	}

	public String getDetalleEstatusHistorico() {
		return detalleEstatusHistorico;
	}

	public void setDetalleEstatusHistorico(String detalleEstatusHistorico) {
		this.detalleEstatusHistorico = detalleEstatusHistorico;
	}

	public String getDetalleEstatusPeriodo() {
		return detalleEstatusPeriodo;
	}

	public void setDetalleEstatusPeriodo(String detalleEstatusPeriodo) {
		this.detalleEstatusPeriodo = detalleEstatusPeriodo;
	}

	public String getDetalleMotivoPrincipal() {
		return detalleMotivoPrincipal;
	}

	public void setDetalleMotivoPrincipal(String detalleMotivoPrincipal) {
		this.detalleMotivoPrincipal = detalleMotivoPrincipal;
	}

	public String getDetalleAccionSugerida() {
		return detalleAccionSugerida;
	}

	public void setDetalleAccionSugerida(String detalleAccionSugerida) {
		this.detalleAccionSugerida = detalleAccionSugerida;
	}

	public String getDetalleRiesgo() {
		return detalleRiesgo;
	}

	public void setDetalleRiesgo(String detalleRiesgo) {
		this.detalleRiesgo = detalleRiesgo;
	}

	public boolean isTieneDependencias() {
		return tieneDependencias;
	}

	public void setTieneDependencias(boolean tieneDependencias) {
		this.tieneDependencias = tieneDependencias;
	}

	public String getDependenciaTooltip() {
		return dependenciaTooltip;
	}

	public void setDependenciaTooltip(String dependenciaTooltip) {
		this.dependenciaTooltip = dependenciaTooltip;
	}

	public String getEstatusIconClass() {
		return estatusIconClass;
	}

	public void setEstatusIconClass(String estatusIconClass) {
		this.estatusIconClass = estatusIconClass;
	}

	public int getX() {
		return x;
	}

	public void setX(int x) {
		this.x = x;
	}

	public int getY() {
		return y;
	}

	public void setY(int y) {
		this.y = y;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public List<String> getIncomingColors() {
		return incomingColors;
	}

	public void setIncomingColors(List<String> incomingColors) {
		this.incomingColors = incomingColors;
	}

	public List<String> getOutgoingColors() {
		return outgoingColors;
	}

	public void setOutgoingColors(List<String> outgoingColors) {
		this.outgoingColors = outgoingColors;
	}

	public String getTipoCss() {
		return tipo != null ? tipo.toLowerCase() : "";
	}

	public String getTipoProgramaCss() {
		if (tipoPrograma == null) {
			return "";
		}
		String normalizado = tipoPrograma.trim().toLowerCase().replaceAll("[^a-z0-9]+", "-");
		return "tipo-" + normalizado;
	}

	public String getTipoStyle() {
		if (tipoBorderColor == null) {
			return "";
		}
		return "border-color:" + tipoBorderColor + ";border-left-color:" + tipoBorderColor + ";";
	}

	public String getEnCursoCss() {
		return enCurso ? "en-curso" : "";
	}

	public String getBloqueadaCss() {
		return bloqueada ? "bloqueada" : "";
	}

	public String getEstatusCss() {
		if (getEstatusVisual() == null) {
			return "";
		}
		String normalizado = getEstatusVisual().trim().toLowerCase().replaceAll("[^a-z0-9]+", "-");
		return "estatus-" + normalizado;
	}

	public String getEstatusStyle() {
		if (estatusBackgroundColor == null || estatusBorderColor == null) {
			return "";
		}
		return "background:" + estatusBackgroundColor + ";border-color:" + estatusBorderColor + ";";
	}
}
