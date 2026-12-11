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
        assertFalse(contexto.requiereSeleccionEstudianteGestor());
    }

    @Test
    public void gestorSinExpedienteDebeVolverABusquedaAntesDeAbrirMallaOAsistente() {
        TrayectoriaAcademicaContextoBean contexto = new TrayectoriaAcademicaContextoBean();
        contexto.setVistaGestor(true);

        assertTrue(contexto.requiereSeleccionEstudianteGestor());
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

    @Test
    public void bloque14NoUsaLaMatriculaComoNombreEnLaRutaRealDeInicializacion() {
        TrayectoriaAcademicaContextoBean contexto = new TrayectoriaAcademicaContextoBean();
        UsuarioSessionDTO usuario = new UsuarioSessionDTO();
        usuario.setIdPersona(30L);
        usuario.setUsuario("cuenta-que-es-matricula");

        contexto.configurarAlumnoSesion(null, usuario);

        assertEquals(contexto.resolverMatriculaObjetivo(null), "cuenta-que-es-matricula");
        assertEquals(contexto.resolverNombreObjetivo(usuario.getUsuario()), "Nombre no disponible");
    }

    @Test
    public void bloque14ConsultaGestorSinNombreNoConvierteLaCuentaEnNombre() {
        TrayectoriaAcademicaContextoBean contexto = new TrayectoriaAcademicaContextoBean();
        PersonaDTO persona = new PersonaDTO();
        persona.setIdPersona(31L);
        persona.setUsuario("cuenta-consulta");

        contexto.configurarConsultaGestor(persona);

        assertEquals(contexto.resolverMatriculaObjetivo(null), "cuenta-consulta");
        assertEquals(contexto.resolverNombreObjetivo((String) null), "Nombre no disponible");
    }

    @Test
    public void incidente0912GestorConservaExpedienteAjenoYSoloLoInvalidaAlCambiarGestor() {
        TrayectoriaAcademicaContextoBean contexto = new TrayectoriaAcademicaContextoBean();
        PersonaDTO expediente = new PersonaDTO();
        expediente.setIdPersona(51L);
        expediente.setUsuario("matricula-expediente");
        expediente.setNombre("Persona");
        contexto.configurarConsultaGestor(expediente);

        UsuarioSessionDTO gestorUno = new UsuarioSessionDTO();
        gestorUno.setIdPersona(91L);
        gestorUno.setUsuario("cuenta-gestor");
        contexto.validarUsuarioAutenticado(gestorUno);
        assertEquals(contexto.getIdPersonaObjetivo(), Long.valueOf(51L));
        assertEquals(contexto.resolverMatriculaObjetivo(gestorUno.getUsuario()), "matricula-expediente");
        assertEquals(contexto.resolverNombreObjetivo(gestorUno.getUsuario()), "Persona");

        UsuarioSessionDTO gestorDos = new UsuarioSessionDTO();
        gestorDos.setIdPersona(92L);
        gestorDos.setUsuario("otra-cuenta-gestor");
        contexto.validarUsuarioAutenticado(gestorDos);
        assertFalse(contexto.tienePersonaObjetivo());
    }
}
