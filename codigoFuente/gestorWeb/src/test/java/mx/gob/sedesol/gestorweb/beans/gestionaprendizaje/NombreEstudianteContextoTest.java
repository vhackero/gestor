package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.admin.PersonaDTO;
import mx.gob.sedesol.basegestor.service.admin.PersonaService;
import mx.gob.sedesol.gestorweb.commons.dto.UsuarioSessionDTO;

/**
 * Bloque 16, pendiente 2. Tras la navegación GET del menú, la vista de
 * estudiante no pasa por configurarAlumnoSesion(persona, ...) y el Mapa, el
 * Asistente y el Historial mostraban "Nombre no disponible". El nombre se
 * resuelve de la persona autenticada; en vista gestor siempre es el del
 * estudiante consultado, nunca el del gestor. Datos sintéticos.
 */
public class NombreEstudianteContextoTest {

    private static final String BASE = "src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/";

    @Test
    public void estudianteSinPersonaConfiguradaObtieneSuNombreDeLaPersonaAutenticada() {
        PersonaService personas = Mockito.mock(PersonaService.class);
        Mockito.when(personas.buscarPorId(Long.valueOf(501L))).thenReturn(persona(501L, "Ana", "Uno", "Dos"));
        TrayectoriaAcademicaContextoBean contexto = new TrayectoriaAcademicaContextoBean();
        contexto.setPersonaService(personas);
        UsuarioSessionDTO estudiante = usuario(501L, "cuenta-estudiante");
        contexto.configurarAlumnoSesion(estudiante);

        assertEquals(contexto.resolverNombreObjetivo(estudiante), "Ana Uno Dos");
    }

    @Test
    public void gestorMuestraElNombreDelEstudianteConsultadoYNuncaElPropio() {
        PersonaService personas = Mockito.mock(PersonaService.class);
        TrayectoriaAcademicaContextoBean contexto = new TrayectoriaAcademicaContextoBean();
        contexto.setPersonaService(personas);
        UsuarioSessionDTO gestor = usuario(900L, "cuenta-gestor");
        contexto.configurarConsultaGestor(persona(501L, "Ana", "Uno", "Dos"));

        assertEquals(contexto.resolverNombreObjetivo(gestor), "Ana Uno Dos");
        Mockito.verify(personas, Mockito.never()).buscarPorId(Long.valueOf(900L));
    }

    @Test
    public void gestorSinEstudianteConsultadoNoRecibeSuPropioNombre() {
        PersonaService personas = Mockito.mock(PersonaService.class);
        Mockito.when(personas.buscarPorId(Mockito.anyLong())).thenReturn(persona(900L, "Gestor", "Ge", "Ge"));
        TrayectoriaAcademicaContextoBean contexto = new TrayectoriaAcademicaContextoBean();
        contexto.setPersonaService(personas);
        contexto.configurarConsultaGestor(persona(501L, "Ana", null, null));
        contexto.setNombreObjetivo(null);

        assertEquals(contexto.resolverNombreObjetivo(usuario(900L, "cuenta-gestor")), "Nombre no disponible");
    }

    @Test
    public void mapaAsistenteEHistorialUsanLaResolucionConUsuarioAutenticado() throws Exception {
        for (String archivo : new String[] { "alumnoview/MallaCurricularAlumnoBean.java",
                "alumnoview/TablaCurricularAsistidaBean.java", "alumnoview/ConstanciasBean.java" }) {
            String fuente = new String(Files.readAllBytes(Paths.get(BASE + archivo)), StandardCharsets.UTF_8);
            assertTrue(fuente.contains("resolverNombreObjetivo(getUsuarioEnSession())"), archivo);
            assertFalse(fuente.contains("resolverNombreObjetivo(getUsuarioEnSession().getUsuario())"), archivo);
        }
    }

    private UsuarioSessionDTO usuario(Long idPersona, String cuenta) {
        UsuarioSessionDTO usuario = new UsuarioSessionDTO();
        usuario.setIdPersona(idPersona);
        usuario.setUsuario(cuenta);
        return usuario;
    }

    private PersonaDTO persona(Long id, String nombre, String paterno, String materno) {
        PersonaDTO persona = new PersonaDTO();
        persona.setIdPersona(id);
        persona.setNombre(nombre);
        persona.setApellidoPaterno(paterno);
        persona.setApellidoMaterno(materno);
        persona.setUsuario("cuenta-" + id);
        return persona;
    }
}
