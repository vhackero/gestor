package mx.gob.sedesol.gestorweb.sistema;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.LinkedHashMap;
import mx.gob.sedesol.basegestor.commons.utils.ColumnasHistorial;
import java.util.logging.Level;

import javax.annotation.PostConstruct;
import javax.faces.bean.ApplicationScoped;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;

import org.apache.log4j.Logger;


import mx.gob.sedesol.basegestor.commons.dto.admin.TextoSistemaDTO;
import mx.gob.sedesol.basegestor.commons.utils.TipoTemaEnum;
import mx.gob.sedesol.basegestor.service.ParametroSistemaService;
import mx.gob.sedesol.basegestor.service.admin.TemaService;
import mx.gob.sedesol.basegestor.service.admin.TextoSistemaService;

@ApplicationScoped
@ManagedBean(name = "sistema")
public class SistemaBean implements Serializable {

	private static final long serialVersionUID = 1L;
	private static final String TEXTO_HISTORIAL_PROGRAMA_EDUCATIVO = "gw.alumno.constancias.programaEducativo";
	private static final String TEXTO_HISTORIAL_NO_PRESENTADAS = "gw.alumno.constancias.noPresentadas";
	
	private static final Logger logger = Logger.getLogger(SistemaBean.class);

	@ManagedProperty(value = "#{textoSistemaService}")
	private transient TextoSistemaService textoSistemaService;
	
	@ManagedProperty(value = "#{parametroSistemaService}")
	private transient ParametroSistemaService parametroSistemaService;
	
	@ManagedProperty(value = "#{temaService}")
	private transient TemaService temaService;
	
	private Map<String, String> textos = new HashMap<>();
	
	private String temaPrivado;
	private String temaPublico;
	
	@PostConstruct
	public void iniciarTextos() {
		
		java.util.logging.Logger mongoLogger = java.util.logging.Logger.getLogger( "org.mongodb.driver" );
		mongoLogger.setLevel(Level.WARNING);
		
		for (TextoSistemaDTO dto : textoSistemaService.findAll()) {
			textos.put(dto.getClave(), dto.getValor());
		}
		
		temaPrivado = temaService.obtenerTemaActivo(TipoTemaEnum.PRIVADO.getValor());
		temaPublico = temaService.obtenerTemaActivo(TipoTemaEnum.PUBLICO.getValor());
	}
	
	public String obtenerTexto(String clave) {
		String texto = textos.getOrDefault(clave, clave);
		// La ficha de historial usa textos configurables ya existentes en la BD.
		// Se normalizan al presentarlos para ambas perspectivas sin modificar el catálogo.
		if (TEXTO_HISTORIAL_PROGRAMA_EDUCATIVO.equals(clave)) return "Programa educativo";
		if (TEXTO_HISTORIAL_NO_PRESENTADAS.equals(clave)) return "No presentadas";
        return texto;
	}
	
	public String obtenerCabeceraHistorial(String claveColumna) {
		if (claveColumna == null || claveColumna.trim().isEmpty()) return "";
		ColumnasHistorial columna;
		try {
			columna = ColumnasHistorial.valueOf(claveColumna.trim());
		} catch (IllegalArgumentException ex) {
			return claveColumna;
		}
		String texto = textos.get(columna.getClaveTexto());
		return texto != null ? texto : columna.getEtiqueta();
	}

	/** Resuelve la cabecera cuando p:columns entrega el enum completo. */
	public String obtenerCabeceraHistorial(Object columna) {
		if (columna instanceof ColumnasHistorial) {
			ColumnasHistorial valor = (ColumnasHistorial) columna;
			String texto = textos.get(valor.getClaveTexto());
			return texto != null ? texto : valor.getEtiqueta();
		}
		return obtenerCabeceraHistorial(columna == null ? null : columna.toString());
	}

	public Map<String, String> getCabecerasHistorial() {
		Map<String, String> cabeceras = new LinkedHashMap<>();
		for (ColumnasHistorial columna : ColumnasHistorial.values()) {
			cabeceras.put(columna.getClave(), obtenerCabeceraHistorial(columna.getClave()));
		}
		return cabeceras;
	}

	public String obtenerClave(String clave) {
		return parametroSistemaService.obtenerParametro(clave);
	}
	
	public void establecerTexto(String clave, String valor) {
		textos.put(clave, valor);
	}
	
	public String obtenerTemaPublico() {
		return temaPublico;
	}
	
	public String obtenerTemaPrivado() {
		return temaPrivado;
	}
	
	public void establecerTema(String tema, TipoTemaEnum tipo) {
		switch (tipo) {
		case PRIVADO:
			temaPrivado = tema;
			break;
		case PUBLICO:
			temaPublico = tema;
			break;
		default:
			break;
		}
	}
	
	/* INICIO DE GETS Y SETS */
	public TextoSistemaService getTextoSistemaService() {
		return textoSistemaService;
	}

	public void setTextoSistemaService(TextoSistemaService textoSistemaService) {
		this.textoSistemaService = textoSistemaService;
	}

	public TemaService getTemaService() {
		return temaService;
	}

	public void setTemaService(TemaService temaService) {
		this.temaService = temaService;
	}

	public ParametroSistemaService getParametroSistemaService() {
		return parametroSistemaService;
	}

	public void setParametroSistemaService(ParametroSistemaService parametroSistemaService) {
		this.parametroSistemaService = parametroSistemaService;
	}

}
