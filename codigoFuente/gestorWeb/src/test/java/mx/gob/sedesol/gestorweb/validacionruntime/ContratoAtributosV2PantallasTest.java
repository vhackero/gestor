package mx.gob.sedesol.gestorweb.validacionruntime;

import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.Test;

/** Evita que la herramienta runtime pierda el contrato de verificación o el marcado PII. */
public class ContratoAtributosV2PantallasTest {
    @Test public void mallaYAsistenteExponenContratoV2SinPii() throws Exception {
        String malla = leer("WebContent/views/private/gestionAprendizaje/alumnoView/mallaCurricularAlumno.xhtml");
        String asistente = leer("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");
        verificarContrato(malla); verificarContrato(asistente);
        assertTrue(malla.contains("data-pii=\"nombre\"") && malla.contains("data-pii=\"matricula\""));
        assertTrue(asistente.contains("data-pii=\"nombre\"") && asistente.contains("data-pii=\"matricula\""));
        assertTrue(asistente.contains("data-v2-consumidor=\"asistente-virtual\""));
    }

    @Test public void mallaYAsistenteMuestranSemestreReferenciaDesdeElResultadoV2() throws Exception {
        String malla = leer("WebContent/views/private/gestionAprendizaje/alumnoView/mallaCurricularAlumno.xhtml");
        String asistente = leer("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml");
        assertTrue(malla.contains("#{mallaCurricularAlumnoBean.textoSemestreReferenciaV2}"));
        assertTrue(asistente.contains("#{tablaCurricularAsistidaBean.textoSemestreReferenciaV2}"));
    }
    private void verificarContrato(String xhtml) {
        for (String atributo : new String[] { "data-v2-adeudos-vigentes", "data-v2-adeudos-en-revision",
                "data-v2-resultados-reprobatorios", "data-v2-semestre-referencia", "data-v2-avisos",
                "data-v2-supuestos-g1-g2", "data-v2-clave", "data-v2-decision", "data-v2-motivo",
                "data-v2-oportunidades-consumidas", "data-v2-oportunidades-en-curso",
                "data-v2-oportunidades-disponibles", "data-v2-recursamientos", "data-v2-estado-8-1" })
            assertTrue("Falta " + atributo, xhtml.contains(atributo));
    }
    private String leer(String relativa) throws Exception {
        return new String(Files.readAllBytes(new File(relativa).toPath()), StandardCharsets.UTF_8);
    }
}
