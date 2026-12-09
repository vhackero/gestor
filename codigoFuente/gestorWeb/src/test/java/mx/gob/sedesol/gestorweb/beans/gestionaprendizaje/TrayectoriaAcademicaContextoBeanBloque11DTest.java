package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertEquals;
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

    @Test
    public void bloque14CambioDeUsuarioLimpiaElObjetivoDeSesionAnterior() {
        TrayectoriaAcademicaContextoBean contexto = new TrayectoriaAcademicaContextoBean();
        UsuarioSessionDTO primero = new UsuarioSessionDTO();
        primero.setIdPersona(10L); primero.setUsuario("cuenta-a");
        contexto.configurarAlumnoSesion(primero);
        UsuarioSessionDTO segundo = new UsuarioSessionDTO();
        segundo.setIdPersona(20L); segundo.setUsuario("cuenta-b");
        contexto.validarUsuarioAutenticado(segundo);
        assertEquals(contexto.getIdPersonaObjetivo(), Long.valueOf(20L));
        assertEquals(contexto.resolverNombreObjetivo("cuenta-b"), "Nombre no disponible");
    }
}
