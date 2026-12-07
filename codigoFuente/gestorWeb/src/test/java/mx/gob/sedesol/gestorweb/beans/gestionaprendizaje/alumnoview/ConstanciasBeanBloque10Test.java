package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;

import org.testng.annotations.Test;
import mx.gob.sedesol.gestorweb.sistema.SistemaBean;

/** Textos y formato de la ficha del Historial académico. */
public class ConstanciasBeanBloque10Test {

	@Test
	public void extraeSoloElEstatusAcademicoSinRepetirElNivel() {
		assertEquals(ConstanciasBean.extraerEstatusAcademico("Estudiante Licenciatura activo"), "Activo");
		assertEquals(ConstanciasBean.extraerEstatusAcademico("Estudiante Licenciatura baja temporal"), "Baja temporal");
		assertEquals(ConstanciasBean.extraerEstatusAcademico(null), "Sin dato");
	}

	@Test
	public void conservaLosTextosAprobadosParaLaCabeceraDelHistorial() {
		assertEquals(ConstanciasBean.MENSAJE_CONTEXTUAL_HISTORIAL,
				"Aquí puedes consultar el registro de tus unidades didácticas cursadas, así como las calificaciones y créditos obtenidos.");
		assertEquals(ConstanciasBean.ETIQUETA_EVIDENCIA_ACADEMICA, "Consultar evidencia académica");
		assertEquals(ConstanciasBean.MENSAJE_TRANSICION_ASISTENTE,
				"Para conocer cómo estos resultados influyen en tu trayectoria y en tu próximo proceso de inscripción, consulta el ");
	}

	@Test
	public void normalizaEtiquetasDeHistorialConfiguradasConMayusculasAnteriores() {
		SistemaBean sistema = new SistemaBean();
		sistema.establecerTexto("gw.alumno.constancias.programaEducativo", "Programa Educativo");
		sistema.establecerTexto("gw.alumno.constancias.noPresentadas", "No Presentadas");

		assertEquals(sistema.obtenerTexto("gw.alumno.constancias.programaEducativo"), "Programa educativo");
		assertEquals(sistema.obtenerTexto("gw.alumno.constancias.noPresentadas"), "No presentadas");
	}
}
