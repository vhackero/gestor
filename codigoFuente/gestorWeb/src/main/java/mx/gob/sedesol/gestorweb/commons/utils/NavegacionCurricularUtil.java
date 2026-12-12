package mx.gob.sedesol.gestorweb.commons.utils;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;

/** Redirige dentro de la aplicacion sin delegar al contenedor la URL absoluta. */
public final class NavegacionCurricularUtil {

    private NavegacionCurricularUtil() { }

    public static void redirigirRelativo(String ruta) {
        FacesContext faces = FacesContext.getCurrentInstance();
        if (faces == null || faces.getExternalContext() == null) {
            return;
        }
        ExternalContext external = faces.getExternalContext();
        String normalizada = ruta == null ? "/" : (ruta.startsWith("/") ? ruta : "/" + ruta);
        String contexto = external.getRequestContextPath();
        external.setResponseStatus(303);
        external.setResponseHeader("Location", (contexto == null ? "" : contexto) + normalizada);
        faces.responseComplete();
    }
}
