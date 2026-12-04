package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.admin.PersonaDTO;
import mx.gob.sedesol.gestorweb.commons.dto.UsuarioSessionDTO;

/** Regla de perspectiva compartida por Mapa y Asistente. */
public class TrayectoriaAcademicaContextoBeanBloque11DTest {

    @Test
    public void estudianteConSuPropioExpedienteConservaPerspectivaEstudiante() {
        TrayectoriaAcademicaContextoBean contexto = new TrayectoriaAcademicaContextoBean();
        UsuarioSessionDTO usuario = new UsuarioSessionDTO();
        usuario.setIdPersona(10L);
        usuario.setUsuario("cuenta-prueba");
        contexto.configurarAlumnoSesion(usuario);
        assertFalse(contexto.isVistaGestor());
    }

    @Test
    public void personalQueConsultaExpedienteActivaPerspectivaGestor() {
        TrayectoriaAcademicaContextoBean contexto = new TrayectoriaAcademicaContextoBean();
        PersonaDTO persona = new PersonaDTO();
        persona.setIdPersona(20L);
        persona.setUsuario("expediente-prueba");
        contexto.configurarConsultaGestor(persona);
        assertTrue(contexto.isVistaGestor());
    }
}
