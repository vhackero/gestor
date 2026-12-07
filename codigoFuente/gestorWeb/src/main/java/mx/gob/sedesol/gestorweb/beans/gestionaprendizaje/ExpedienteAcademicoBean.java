package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

import org.apache.log4j.Logger;

import mx.gob.sedesol.basegestor.commons.dto.admin.PersonaDTO;
import mx.gob.sedesol.basegestor.commons.utils.ObjectUtils;
import mx.gob.sedesol.basegestor.commons.utils.TipoServicioEnum;
import mx.gob.sedesol.basegestor.commons.utils.TipoUsuarioEnum;
import mx.gob.sedesol.basegestor.service.impl.admin.PersonaServiceFacade;
import mx.gob.sedesol.gestorweb.beans.acceso.BaseBean;
import mx.gob.sedesol.gestorweb.beans.administracion.BitacoraBean;
import org.springframework.security.core.GrantedAuthority;

@ManagedBean
@ViewScoped
public class ExpedienteAcademicoBean extends BaseBean {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = Logger.getLogger(ExpedienteAcademicoBean.class);

	@ManagedProperty("#{personaServiceFacade}")
	private PersonaServiceFacade personaServiceFacade;

	@ManagedProperty("#{bitacoraBean}")
	private BitacoraBean bitacoraBean;

	@ManagedProperty("#{expedienteAlumnoBean}")
	private ExpedienteAlumnoBean expedienteAlumnoBean;

	private List<PersonaDTO> personas;

	private PersonaDTO personaFiltros;

	public ExpedienteAcademicoBean() {
		personaFiltros = new PersonaDTO();
		personas = new ArrayList<>();
	}

	@PostConstruct
	public void init() {
		if (!puedeConsultarEstudiantes()) {
			agregarMsgError("Acceso denegado a la consulta de estudiantes.", null);
		}
	}

	/** La búsqueda de expedientes es una función administrativa, incluso por URL directa. */
	public boolean puedeConsultarEstudiantes() {
		if (getUsuarioEnSession() == null) {
			return false;
		}
		if (getUsuarioEnSession().getListaPermisos() != null
				&& getUsuarioEnSession().getListaPermisos().containsKey("ADMIN")) {
			return true;
		}
		if (getUsuarioEnSession().getRoles() == null) {
			return false;
		}
		for (GrantedAuthority rol : getUsuarioEnSession().getRoles()) {
			if (rol != null && "ROLE_ADMIN".equals(rol.getAuthority())) {
				return true;
			}
		}
		return false;
	}

	public void buscarPersonaPorCriterios() {
		if (!puedeConsultarEstudiantes()) {
			agregarMsgError("Acceso denegado a la consulta de estudiantes.", null);
			return;
		}
		personas = personaServiceFacade.buscarPersonaPorCriterios(personaFiltros);
		if (!personas.isEmpty()) {
			bitacoraBean.guardarBitacora(idPersonaEnSesion(), "CON_EXP_ALM", "", requestActual(),
					TipoServicioEnum.LOCAL);
		}

	}

	public String buscarMatriculaYAbrirHub() {
		if (!puedeConsultarEstudiantes()) {
			agregarMsgError("Acceso denegado a la consulta de estudiantes.", null);
			return null;
		}
		String matricula = personaFiltros != null ? personaFiltros.getUsuario() : null;
		if (ObjectUtils.isNullOrEmpty(matricula)) {
			agregarMsgInfo("Captura la matrícula del estudiante.", null);
			return null;
		}
		personas = personaServiceFacade.buscarPersonaPorCriterios(personaFiltros);
		List<PersonaDTO> coincidenciasExactas = new ArrayList<PersonaDTO>();
		for (PersonaDTO persona : personas) {
			if (persona != null && !ObjectUtils.isNullOrEmpty(persona.getUsuario())
					&& matricula.trim().equalsIgnoreCase(persona.getUsuario().trim())) {
				coincidenciasExactas.add(persona);
			}
		}
		if (coincidenciasExactas.isEmpty()) {
			agregarMsgInfo("No se encontró un estudiante con la matrícula capturada.", null);
			return null;
		}
		if (coincidenciasExactas.size() > 1) {
			agregarMsgInfo("La matrícula devolvió más de un resultado. Selecciona al estudiante en la tabla.", null);
			return null;
		}
		if (!personas.isEmpty()) {
			bitacoraBean.guardarBitacora(idPersonaEnSesion(), "CON_EXP_ALM", "", requestActual(), TipoServicioEnum.LOCAL);
		}
		expedienteAlumnoBean.prepararHubEstudianteGestor(coincidenciasExactas.get(0));
		return expedienteAlumnoBean.navegaHubTrayectoriaEstudiante();
	}

	public String abrirHubEstudiante(PersonaDTO persona) {
		if (!puedeConsultarEstudiantes()) {
			agregarMsgError("Acceso denegado a la consulta de estudiantes.", null);
			return null;
		}
		expedienteAlumnoBean.prepararHubEstudianteGestor(persona);
		return expedienteAlumnoBean.navegaHubTrayectoriaEstudiante();
	}

	public String obtenerTipoUsuario(int tipo) {
		TipoUsuarioEnum tipoUsuarioEnum = TipoUsuarioEnum.getTipoUsuarioEnum(tipo);
		if (ObjectUtils.isNull(tipoUsuarioEnum)) {
			return "";
		} else {
			return tipoUsuarioEnum.getDescripcion();
		}
	}

	public PersonaDTO getPersonaFiltros() {
		return personaFiltros;
	}

	public void setPersonaFiltros(PersonaDTO personaFiltros) {
		this.personaFiltros = personaFiltros;
	}

	public TipoUsuarioEnum[] getTiposUsuarios() {
		return TipoUsuarioEnum.values();
	}

	public PersonaServiceFacade getPersonaServiceFacade() {
		return personaServiceFacade;
	}

	public void setPersonaServiceFacade(PersonaServiceFacade personaServiceFacade) {
		this.personaServiceFacade = personaServiceFacade;
	}

	public List<PersonaDTO> getPersonas() {
		return personas;
	}

	public void setPersonas(List<PersonaDTO> personas) {
		this.personas = personas;
	}

	public BitacoraBean getBitacoraBean() {
		return bitacoraBean;
	}

	public void setBitacoraBean(BitacoraBean bitacoraBean) {
		this.bitacoraBean = bitacoraBean;
	}

	public ExpedienteAlumnoBean getExpedienteAlumnoBean() {
		return expedienteAlumnoBean;
	}

	public void setExpedienteAlumnoBean(ExpedienteAlumnoBean expedienteAlumnoBean) {
		this.expedienteAlumnoBean = expedienteAlumnoBean;
	}

}
