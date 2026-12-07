package mx.gob.sedesol.gestorweb.config.security;

import java.net.MalformedURLException;
import java.util.regex.Pattern;

import javax.servlet.ServletContext;

import mx.gob.sedesol.gestorweb.commons.constantes.ConstantesGestorWeb;

/** Permisos funcionales adicionales para destinos con permiso de menú. */
public enum VistaInicialLogin {
    TABLERO(ConstantesGestorWeb.RUTA_TABLERO, null),
    INSCRIPCION("/views/private/gestionAprendizaje/alumnoView/inscripcion.xhtml", "INSCRIPCION"),
    ASISTENTE("/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml", "CONST"),
    CURSOS("/views/private/gestionAprendizaje/alumnoView/misCursos.xhtml", "MIS_CURSOS"),
    LOGROS("/views/private/gestionAprendizaje/alumnoView/misLogros.xhtml", "MIS_LOGROS"),
    INSCRIPCION_MANUAL("/views/private/inscripcion/inscripcionManual.xhtml", "INS_MANUAL"),
    MODIFICACION("/views/private/inscripcion/modificacionInscripcion.xhtml", "MOD_INS"),
    REENVIO("/views/private/inscripcion/reenvioCorreo.xhtml", "REENV_CORR_INS"),
    ELECTIVAS("/views/private/inscripcion/configuracionElectivas.xhtml", "CONF_ELECTIVAS"),
    RESTRICCIONES("/views/private/inscripcion/configuracionRestricciones.xhtml", "CONF_RESTR_INS");

    public static final String PARAMETRO = "VISTA_INICIAL_LOGIN";
    private static final Pattern RUTA_PRIVADA =
            Pattern.compile("/views/private/(?:[A-Za-z0-9_-]+/)*[A-Za-z0-9_-]+\\.xhtml");

    private final String ruta;
    private final String permiso;

    VistaInicialLogin(String ruta, String permiso) {
        this.ruta = ruta;
        this.permiso = permiso;
    }

    public String getRuta() { return ruta; }
    String getPermiso() { return permiso; }

    public static boolean existeRuta(String ruta, ServletContext contexto) {
        if (ConstantesGestorWeb.RUTA_TABLERO.equals(ruta)) {
            return true;
        }
        if (ruta == null || !RUTA_PRIVADA.matcher(ruta).matches()) {
            return false;
        }
        try {
            return contexto.getResource(ruta) != null;
        } catch (MalformedURLException e) {
            return false;
        }
    }

    static VistaInicialLogin desdeRuta(String ruta) {
        if (ruta != null) {
            for (VistaInicialLogin vista : values()) {
                if (vista.ruta.equals(ruta.trim())) {
                    return vista;
                }
            }
        }
        return null;
    }
}
