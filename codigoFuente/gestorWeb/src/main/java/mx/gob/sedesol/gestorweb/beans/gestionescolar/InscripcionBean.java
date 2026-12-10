package mx.gob.sedesol.gestorweb.beans.gestionescolar;

import mx.gob.sedesol.basegestor.service.admin.TextoSistemaService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

import org.apache.log4j.Logger;
import org.primefaces.context.RequestContext;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO;
import mx.gob.sedesol.basegestor.commons.dto.inscripcion.InscripcionPreviaMateriasDTO;
import mx.gob.sedesol.basegestor.commons.utils.InscripcionException;
import mx.gob.sedesol.basegestor.commons.utils.InscripcionPreviaException;
import mx.gob.sedesol.basegestor.service.gestionescolar.InscripcionFacade;
import mx.gob.sedesol.gestorweb.beans.acceso.BaseBean;
import mx.gob.sedesol.gestorweb.commons.constantes.ConstantesGestorWeb;
import mx.gob.sedesol.basegestor.service.inscripcion.InscripcionPreviaMateriasService;

@ManagedBean
@ViewScoped
public class InscripcionBean extends BaseBean {

	@javax.faces.bean.ManagedProperty(value = "#{textoSistemaService}")
	private transient TextoSistemaService textosInscripcion;

	public void setTextosInscripcion(TextoSistemaService textosInscripcion) {
		this.textosInscripcion = textosInscripcion;
	}


	private static final long serialVersionUID = -4348522429538060563L;

	private static final Logger logger = Logger.getLogger(InscripcionBean.class);
	private static final String SESION_PRESELECCION_INSCRIPCION = "preseleccionInscripcionAsistente";

	@ManagedProperty(value = "#{inscripcionFacade}")
	private InscripcionFacade inscripcionFacade;
	
	@ManagedProperty(value = "#{inscripcionPreviaMateriasService}")
	private InscripcionPreviaMateriasService inscripcionPreviaMateriasService;
	
	private String mensajeDialog;

	private InscripcionContextoDTO contextoInscripcion;

	private Boolean aceptaTerminos;

	private Boolean mostrarAviso;
	private boolean mostrarAvisoPrioridadReprobadas;

	private String tipoAviso;

	private String textoAviso;
	
	
	private List<InscripcionPreviaMateriasDTO> obtenerInscripcionPrevia;

	@PostConstruct
	public void init() {
		try {
			inicializarInscripcion();
		} catch (InscripcionPreviaException ipe) {
			cargarMateriasInscritas(getUsuarioEnSession().getIdPersona());
			mostrarAviso(ipe.getMessage(), ConstantesGestorWeb.TIPO_AVISO_INFO);
		} catch (InscripcionException e) {
			mostrarAviso(e.getMessage(), ConstantesGestorWeb.TIPO_AVISO_INFO);
		} catch (Exception e) {
			manejarErrorGeneral(e);
		}
	}
	
	public void cargarMateriasInscritas(Long idPersona) {
		this.obtenerInscripcionPrevia = inscripcionPreviaMateriasService.obtenerInscripcionPrevia(idPersona);
    }
	
	public InscripcionPreviaMateriasService getInscripcionPreviaMateriasService() {
		return  inscripcionPreviaMateriasService;
	}

	public void setInscripcionPreviaMateriasService( InscripcionPreviaMateriasService inscripcionPreviaMateriasService) {
		this.inscripcionPreviaMateriasService =  inscripcionPreviaMateriasService;
	}
	public List<InscripcionPreviaMateriasDTO> getObtenerInscripcionPrevia() {
		return obtenerInscripcionPrevia;
	}

	public void setIObtenerInscripcionPrevia(List<InscripcionPreviaMateriasDTO> obtenerInscripcionPrevia) {
		this.obtenerInscripcionPrevia = obtenerInscripcionPrevia;
	}

	
	private void mostrarAviso(String mensaje, String tipo) {
		textoAviso = mensaje;
		mostrarAviso = Boolean.TRUE;
		tipoAviso = tipo;
	}

	public void validarSeleccionMateria(InscripcionMateriasDTO materiaSeleccionada) {
        contextoInscripcion.setAceptaUltimaOportunidad(false);
		if (esSeleccionEnFalse(materiaSeleccionada)) {
			inscripcionFacade.actualizarSeleccionInterbloque(contextoInscripcion);
			return;
		}
		try {
			inscripcionFacade.validarSeleccionMateria(materiaSeleccionada, contextoInscripcion);
		} catch (InscripcionException ie) {
			manejarErrorSeleccionMateria(materiaSeleccionada, ie);
		} catch (Exception e) {
			manejarErrorGeneral(materiaSeleccionada, e);
		}
		inscripcionFacade.actualizarSeleccionInterbloque(contextoInscripcion);

	}

	public void cambiarSeleccionMateria(InscripcionMateriasDTO materiaSeleccionada) {
		mostrarAvisoPrioridadReprobadas = materiaSeleccionada.isPremarcadaPorReprobacion()
				&& Boolean.FALSE.equals(materiaSeleccionada.getCheck());
		validarSeleccionMateria(materiaSeleccionada);
	}

	public boolean isMostrarAvisoPrioridadReprobadas() {
		return mostrarAvisoPrioridadReprobadas;
	}

	public boolean isMostrarSelectorAdeudo() {
		if (contextoInscripcion == null || contextoInscripcion.getEstadoAcademico() == null
				|| !Boolean.TRUE.equals(contextoInscripcion.getPermiteInscripcionOmision())
				|| (contextoInscripcion.getConclusionEstudios() != null
						&& contextoInscripcion.getConclusionEstudios().isBloqueaInscripcion())) {
			return false;
		}
		return contextoInscripcion.getEstadoAcademico().getAdeudosOptativasAdicionales().stream()
				.anyMatch(adeudo -> !adeudo.isEnCurso() && adeudo.isAdmiteOtraOportunidad() && adeudo.isAdmiteSustitucion())
				&& contextoInscripcion.getEstadoAcademico().getMateriasDisponibles().stream()
						.anyMatch(materia -> materia.isAdmiteSustitucionOptativa()
								&& !Boolean.TRUE.equals(materia.getDisabled())
								&& (materia.getOportunidades() == null || !materia.getOportunidades().isAgotada()));
	}

    public void actualizarEvaluacion() {
        if(contextoInscripcion==null) return;
        try {
            String anterior=contextoInscripcion.getEvidenciaEvaluacion();
            contextoInscripcion=inscripcionFacade.actualizarEvaluacion(contextoInscripcion);
            if(!java.util.Objects.equals(anterior,contextoInscripcion.getEvidenciaEvaluacion())) {
                aceptaTerminos=false;
                RequestContext.getCurrentInstance().update("mainForm");
                mostrarMensajeDialog(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.se.actualizaron.tu.situacion.academica.carga.y.oferta"));
            }
        } catch(InscripcionException ex) { mostrarMensajeDialog(ex.getMessage()); }
        catch(Exception ex) { manejarErrorGeneral(ex); }
    }

	public void finalizarInscripcion() {
		try {
			inscripcionFacade.finalizarInscripcion(aceptaTerminos, contextoInscripcion);
            String avisoOmisiones = contextoInscripcion.getMensajeOmisionReinscripcion();
            if (avisoOmisiones == null) avisoOmisiones = "";
            else avisoOmisiones = " " + avisoOmisiones;
            String mensajeCarga = contextoInscripcion.getMensajeCargaEstudiante();
            if (mensajeCarga != null && !mensajeCarga.isEmpty()) {
                avisoOmisiones += " " + mensajeCarga;
            }
			limpiarContextoInscripcion();
			mostrarMensajeDialog(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.inscripcion.de.unidades.didacticas.realizada.con.exito.por", avisoOmisiones));
			mostrarAviso(textosInscripcion.obtenerTextoFormateado("gw.inscripcion.mensaje.inscripcion.de.unidades.didacticas.completada.con.exito", avisoOmisiones), ConstantesGestorWeb.TIPO_AVISO_SUCCESS);
		} catch (InscripcionException ie) {
			manejarErrorDeFinalizacion(ie);
		} catch (Exception e) {
			manejarErrorGeneral(e);
		}
	}

	private void inicializarInscripcion() throws InscripcionException {
		contextoInscripcion = obtenerContextoInscripcion();
		aplicarPreseleccionDelAsistente();
		aceptaTerminos = obtenerValorPorDefecto();
	}

	/**
	 * Recupera la propuesta que el asistente validó en la misma sesión y la
	 * contrasta de nuevo contra la oferta recién consultada por inscripción.
	 * Así se preserva la selección sin permitir que una URL o una sesión
	 * desactualizada evada las reglas propias del módulo de inscripción.
	 */
	@SuppressWarnings("unchecked")
	private void aplicarPreseleccionDelAsistente() throws InscripcionException {
		Object propuestaSesion = getSessionMap().remove(SESION_PRESELECCION_INSCRIPCION);
		if (!(propuestaSesion instanceof List<?>)) {
			return;
		}

		Set<Long> idsSeleccionados = new HashSet<Long>();
		for (Object valor : (List<?>) propuestaSesion) {
			if (valor instanceof Long) {
				idsSeleccionados.add((Long) valor);
			}
		}
		if (idsSeleccionados.isEmpty()) {
			return;
		}

		List<Long> propuesta = new ArrayList<Long>(idsSeleccionados);
		inscripcionFacade.validarPropuestaInscripcion(getUsuarioEnSession().getIdPersona(), propuesta);
		List<InscripcionMateriasDTO> disponibles = contextoInscripcion != null
				&& contextoInscripcion.getEstadoAcademico() != null
				? contextoInscripcion.getEstadoAcademico().getMateriasDisponibles()
				: Collections.<InscripcionMateriasDTO>emptyList();
		for (InscripcionMateriasDTO materia : disponibles) {
			if (materia != null && materia.getIdPrograma() != null) {
				materia.setCheck(Boolean.valueOf(idsSeleccionados.contains(materia.getIdPrograma())));
			}
		}
		inscripcionFacade.actualizarSeleccionInterbloque(contextoInscripcion);
	}

	private boolean obtenerValorPorDefecto() {
		return !contextoInscripcion.getTerminosCondiciones().getMostrarTerminosCondiciones();
	}

	private void limpiarContextoInscripcion() {
		contextoInscripcion = null;
	}

	private void manejarErrorGeneral(InscripcionMateriasDTO materiaSeleccionada, Exception e) {
		establecerSeleccionEnFalse(materiaSeleccionada);
		manejarErrorGeneral(e);
	}

	private void manejarErrorSeleccionMateria(InscripcionMateriasDTO materiaSeleccionada, InscripcionException ie) {
		establecerSeleccionEnFalse(materiaSeleccionada);
		mostrarMensajeDialog(ie.getMessage());
	}

	private void manejarErrorDeFinalizacion(InscripcionException ie) {
		mostrarMensajeDialog(ie.getMessage());
	}

	private void establecerSeleccionEnFalse(InscripcionMateriasDTO materiaSeleccionada) {
		materiaSeleccionada.setCheck(Boolean.FALSE);
	}

	private boolean esSeleccionEnFalse(InscripcionMateriasDTO materiaSeleccionada) {
		return materiaSeleccionada.getCheck().equals(Boolean.FALSE);
	}

	private InscripcionContextoDTO obtenerContextoInscripcion() throws InscripcionException {
		return inscripcionFacade.obtenerContextoInscripcion(getUsuarioEnSession().getIdPersona());
	}

	private void manejarErrorDeInscripcion(InscripcionException e) {
		mostrarMensajeDialog(e.getMessage());
	}

	private void manejarErrorGeneral(Exception e) {
		logger.error("Error inesperado: ", e);
		mostrarMensajeDialog(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.ha.ocurrido.un.error.inesperado"));
	}

	private void mostrarMensajeDialog(String mensaje) {
		this.mensajeDialog = mensaje;
		RequestContext.getCurrentInstance().execute("PF('dlgValidarSeleccion').show()");
	}

	public String getMensajeDialog() {
		return mensajeDialog;
	}

	public void setMensajeDialog(String mensajeDialog) {
		this.mensajeDialog = mensajeDialog;
	}

	public InscripcionContextoDTO getContextoInscripcion() {
		return contextoInscripcion;
	}

	public void setContextoInscripcion(InscripcionContextoDTO contextoInscripcion) {
		this.contextoInscripcion = contextoInscripcion;
	}

	public Boolean getAceptaTerminos() {
		return aceptaTerminos;
	}

	public void setAceptaTerminos(Boolean aceptaTerminos) {
		this.aceptaTerminos = aceptaTerminos;
	}

	public InscripcionFacade getInscripcionFacade() {
		return inscripcionFacade;
	}

	public void setInscripcionFacade(InscripcionFacade inscripcionFacade) {
		this.inscripcionFacade = inscripcionFacade;
	}

	public Boolean getMostrarAviso() {
		return mostrarAviso;
	}

	public void setMostrarAviso(Boolean mostrarAviso) {
		this.mostrarAviso = mostrarAviso;
	}

	public String getTextoAviso() {
		return textoAviso;
	}

	public void setTextoAviso(String textoAviso) {
		this.textoAviso = textoAviso;
	}

	public String getTipoAviso() {
		return tipoAviso;
	}

	public void setTipoAviso(String tipoAviso) {
		this.tipoAviso = tipoAviso;
	}
}
