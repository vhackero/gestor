package mx.gob.sedesol.gestorweb.beans.acceso;

import static org.testng.Assert.assertEquals;

import java.util.Arrays;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.admin.RolDTO;

/** Conserva los destinos originales del menu sin requerir POST para navegar. */
public class MenuGestorBeanNavegacionCurricularTest {

    @Test
    public void estudianteAbreSusVistasCurricularesConGetRelativo() {
        MenuGestorBean menu = menuConRol("Estudiante");
        assertEquals(menu.getRutaMenuExpedienteAcademico(),
                "/views/private/gestionAprendizaje/ExpedienteAlumno.xhtml");
        assertEquals(menu.getRutaMenuMallaCurricular(),
                "/views/private/gestionAprendizaje/alumnoView/mallaCurricularAlumno.xhtml");
        assertEquals(menu.getRutaMenuAsistenteCurricular(),
                "/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");
    }

    @Test
    public void gestorDebeSeleccionarExpedienteAntesDeAbrirVistasCurriculares() {
        MenuGestorBean menu = menuConRol("Gestor académico");
        String busqueda = "/views/private/gestionAprendizaje/ExpedienteAlumnoBuscar.xhtml";

        assertEquals(menu.getRutaMenuExpedienteAcademico(), busqueda);
        assertEquals(menu.getRutaMenuMallaCurricular(), busqueda);
        assertEquals(menu.getRutaMenuAsistenteCurricular(), busqueda);
    }

    private MenuGestorBean menuConRol(String nombreRol) {
        FacesContext faces = Mockito.mock(FacesContext.class);
        ExternalContext external = Mockito.mock(ExternalContext.class);
        Mockito.when(faces.getExternalContext()).thenReturn(external);
        Mockito.when(external.getRequest()).thenReturn(Mockito.mock(HttpServletRequest.class));
        ContextoFaces.activar(faces);
        RolDTO rol = new RolDTO();
        rol.setIdRol(Integer.valueOf(1));
        rol.setNombre(nombreRol);
        MenuGestorBean menu = new MenuGestorBean();
        menu.setRoles(Arrays.asList(rol));
        menu.setIdRol(Integer.valueOf(1));
        return menu;
    }

    private abstract static class ContextoFaces extends FacesContext {
        static void activar(FacesContext contexto) {
            setCurrentInstance(contexto);
        }
    }
}
