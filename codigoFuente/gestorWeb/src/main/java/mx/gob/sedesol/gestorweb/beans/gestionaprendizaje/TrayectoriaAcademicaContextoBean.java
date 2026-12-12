package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import java.io.Serializable;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.SessionScoped;

import org.apache.commons.lang3.StringUtils;

import mx.gob.sedesol.basegestor.commons.dto.admin.PersonaDTO;
import mx.gob.sedesol.basegestor.service.admin.PersonaService;
import mx.gob.sedesol.gestorweb.commons.dto.UsuarioSessionDTO;

@ManagedBean
@SessionScoped
public class TrayectoriaAcademicaContextoBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String NOMBRE_NO_DISPONIBLE = "Nombre no disponible";

    @ManagedProperty(value = "#{personaService}")
    private transient PersonaService personaService;

    private Long idPersonaObjetivo;
    private String matriculaObjetivo;
    private String nombreObjetivo;
    private boolean vistaGestor;
    private Long idUsuarioGestorContexto;
    private String origenContextoAsistente;
    private String claveUdContexto;
    private String nombreUdContexto;
    private String estadoUdContexto;
    private String tipoUdContexto;
    private String motivoUdContexto;

    public void configurarAlumnoSesion(UsuarioSessionDTO usuarioSession) {
        if (usuarioSession == null) {
            limpiar();
            return;
        }
        this.idPersonaObjetivo = usuarioSession.getIdPersona();
        this.matriculaObjetivo = usuarioSession.getUsuario();
        // La cuenta de acceso es matrícula, no nombre de la persona.
        this.nombreObjetivo = null;
        this.vistaGestor = false;
        this.idUsuarioGestorContexto = null;
        limpiarContextoAsistente();
    }

    public void configurarAlumnoSesion(PersonaDTO persona, UsuarioSessionDTO usuarioSession) {
        if (usuarioSession == null && persona == null) {
            limpiar();
            return;
        }
        this.idPersonaObjetivo = persona != null && persona.getIdPersona() != null
                ? persona.getIdPersona()
                : (usuarioSession != null ? usuarioSession.getIdPersona() : null);
        this.matriculaObjetivo = persona != null && StringUtils.isNotBlank(persona.getUsuario())
                ? persona.getUsuario().trim()
                : (usuarioSession != null ? usuarioSession.getUsuario() : null);
        this.nombreObjetivo = persona != null ? construirNombre(persona)
                : null;
        this.vistaGestor = false;
        this.idUsuarioGestorContexto = null;
        limpiarContextoAsistente();
    }

    public void configurarConsultaGestor(PersonaDTO persona) {
        if (persona == null || persona.getIdPersona() == null) {
            limpiar();
            return;
        }
        this.idPersonaObjetivo = persona.getIdPersona();
        this.matriculaObjetivo = persona.getUsuario();
        this.nombreObjetivo = construirNombre(persona);
        this.vistaGestor = true;
        this.idUsuarioGestorContexto = null;
        limpiarContextoAsistente();
    }

    public void limpiar() {
        this.idPersonaObjetivo = null;
        this.matriculaObjetivo = null;
        this.nombreObjetivo = null;
        this.vistaGestor = false;
        this.idUsuarioGestorContexto = null;
        limpiarContextoAsistente();
    }

    public void configurarContextoAsistenteDesdeHistorial() {
        this.origenContextoAsistente = "HISTORIAL";
        this.claveUdContexto = null;
        this.nombreUdContexto = null;
        this.estadoUdContexto = null;
        this.tipoUdContexto = null;
        this.motivoUdContexto = "Consulta de impacto en inscripción a partir del historial académico.";
    }

    public void configurarContextoAsistenteDesdeMalla(String clave, String nombre, String estado, String tipo, String motivo) {
        this.origenContextoAsistente = "MALLA";
        this.claveUdContexto = StringUtils.trimToNull(clave);
        this.nombreUdContexto = StringUtils.trimToNull(nombre);
        this.estadoUdContexto = StringUtils.trimToNull(estado);
        this.tipoUdContexto = StringUtils.trimToNull(tipo);
        this.motivoUdContexto = StringUtils.trimToNull(motivo);
    }

    public void limpiarContextoAsistente() {
        this.origenContextoAsistente = null;
        this.claveUdContexto = null;
        this.nombreUdContexto = null;
        this.estadoUdContexto = null;
        this.tipoUdContexto = null;
        this.motivoUdContexto = null;
    }

    public boolean tieneContextoAsistente() {
        return StringUtils.isNotBlank(origenContextoAsistente)
                || StringUtils.isNotBlank(claveUdContexto)
                || StringUtils.isNotBlank(nombreUdContexto)
                || StringUtils.isNotBlank(motivoUdContexto);
    }

    public boolean tienePersonaObjetivo() {
        return idPersonaObjetivo != null;
    }

    /** Un gestor no puede evaluar Malla ni Asistente sin haber elegido expediente. */
    public boolean requiereSeleccionEstudianteGestor() {
        return vistaGestor && !tienePersonaObjetivo();
    }

    /** Evita reutilizar el expediente al cambiar la persona autenticada. */
    public void validarUsuarioAutenticado(UsuarioSessionDTO usuarioSession) {
        if (usuarioSession == null || usuarioSession.getIdPersona() == null) {
            limpiar();
            return;
        }
        if (vistaGestor) {
            // El gestor y la persona consultada son identidades distintas. Solo
            // se invalida el expediente cuando cambia quien opera la sesion.
            if (idUsuarioGestorContexto == null) {
                idUsuarioGestorContexto = usuarioSession.getIdPersona();
            } else if (!idUsuarioGestorContexto.equals(usuarioSession.getIdPersona())) {
                limpiar();
            }
            return;
        }
        if (!vistaGestor && idPersonaObjetivo != null
                && !usuarioSession.getIdPersona().equals(idPersonaObjetivo)) {
            configurarAlumnoSesion(usuarioSession);
        }
    }

    public Long resolverIdPersonaObjetivo(Long idPersonaSesion) {
        return idPersonaObjetivo != null ? idPersonaObjetivo : idPersonaSesion;
    }

    public String resolverMatriculaObjetivo(String matriculaSesion) {
        return StringUtils.defaultIfBlank(matriculaObjetivo, matriculaSesion);
    }

    public String resolverNombreObjetivo(String nombreSesion) {
        return StringUtils.defaultIfBlank(nombreObjetivo, NOMBRE_NO_DISPONIBLE);
    }

    /**
     * En vista de estudiante, el nombre sale de la persona autenticada aunque la
     * navegación (GET del menú) no haya pasado por configurarAlumnoSesion(persona, ...).
     * En vista gestor sólo se usa el estudiante consultado: nunca el del gestor.
     */
    public String resolverNombreObjetivo(UsuarioSessionDTO usuarioSession) {
        if (StringUtils.isBlank(nombreObjetivo) && !vistaGestor && personaService != null
                && usuarioSession != null && usuarioSession.getIdPersona() != null
                && usuarioSession.getIdPersona().equals(resolverIdPersonaObjetivo(usuarioSession.getIdPersona()))) {
            try {
                PersonaDTO persona = personaService.buscarPorId(usuarioSession.getIdPersona());
                if (persona != null) {
                    nombreObjetivo = construirNombre(persona);
                }
            } catch (RuntimeException e) {
                // El nombre es informativo: sin persona se conserva el texto por omisión.
                nombreObjetivo = null;
            }
        }
        return StringUtils.defaultIfBlank(nombreObjetivo, NOMBRE_NO_DISPONIBLE);
    }

    public PersonaService getPersonaService() {
        return personaService;
    }

    public void setPersonaService(PersonaService personaService) {
        this.personaService = personaService;
    }

    private String construirNombre(PersonaDTO persona) {
        StringBuilder nombre = new StringBuilder();
        if (StringUtils.isNotBlank(persona.getNombre())) {
            nombre.append(persona.getNombre().trim());
        }
        if (StringUtils.isNotBlank(persona.getApellidoPaterno())) {
            if (nombre.length() > 0) {
                nombre.append(' ');
            }
            nombre.append(persona.getApellidoPaterno().trim());
        }
        if (StringUtils.isNotBlank(persona.getApellidoMaterno())) {
            if (nombre.length() > 0) {
                nombre.append(' ');
            }
            nombre.append(persona.getApellidoMaterno().trim());
        }
        return nombre.length() == 0 ? null : nombre.toString();
    }

    public Long getIdPersonaObjetivo() {
        return idPersonaObjetivo;
    }

    public void setIdPersonaObjetivo(Long idPersonaObjetivo) {
        this.idPersonaObjetivo = idPersonaObjetivo;
    }

    public String getMatriculaObjetivo() {
        return matriculaObjetivo;
    }

    public void setMatriculaObjetivo(String matriculaObjetivo) {
        this.matriculaObjetivo = matriculaObjetivo;
    }

    public String getNombreObjetivo() {
        return nombreObjetivo;
    }

    public void setNombreObjetivo(String nombreObjetivo) {
        this.nombreObjetivo = nombreObjetivo;
    }

    public boolean isVistaGestor() {
        return vistaGestor;
    }

    public void setVistaGestor(boolean vistaGestor) {
        this.vistaGestor = vistaGestor;
    }

    public String getOrigenContextoAsistente() {
        return origenContextoAsistente;
    }

    public void setOrigenContextoAsistente(String origenContextoAsistente) {
        this.origenContextoAsistente = origenContextoAsistente;
    }

    public String getClaveUdContexto() {
        return claveUdContexto;
    }

    public void setClaveUdContexto(String claveUdContexto) {
        this.claveUdContexto = claveUdContexto;
    }

    public String getNombreUdContexto() {
        return nombreUdContexto;
    }

    public void setNombreUdContexto(String nombreUdContexto) {
        this.nombreUdContexto = nombreUdContexto;
    }

    public String getEstadoUdContexto() {
        return estadoUdContexto;
    }

    public void setEstadoUdContexto(String estadoUdContexto) {
        this.estadoUdContexto = estadoUdContexto;
    }

    public String getTipoUdContexto() {
        return tipoUdContexto;
    }

    public void setTipoUdContexto(String tipoUdContexto) {
        this.tipoUdContexto = tipoUdContexto;
    }

    public String getMotivoUdContexto() {
        return motivoUdContexto;
    }

    public void setMotivoUdContexto(String motivoUdContexto) {
        this.motivoUdContexto = motivoUdContexto;
    }
}
