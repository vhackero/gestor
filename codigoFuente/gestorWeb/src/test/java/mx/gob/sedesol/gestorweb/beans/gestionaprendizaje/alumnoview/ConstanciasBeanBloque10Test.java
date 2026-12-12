package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.testng.annotations.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.Mockito;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.ExpedienteAlumnoBean;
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

	@Test
	public void resumenGlobalDelHistorialConsumeElResultadoV2EnAmbasVistas() throws Exception {
		ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
		resultado.setUnidadesAcreditadas(Integer.valueOf(16));
		resultado.setTotalUnidadesPlan(Integer.valueOf(53));
		resultado.setCreditosAcreditados(Integer.valueOf(116));
		resultado.setCreditosTotalesPlan(Integer.valueOf(390));
		resultado.setAdeudosVigentes(Integer.valueOf(4));

		ConstanciasBean estudiante = Mockito.mock(ConstanciasBean.class, Mockito.CALLS_REAL_METHODS);
		ReflectionTestUtils.setField(estudiante, "resumenHistorialV2", resultado);
		assertEquals(estudiante.getAprobadasResumenHistorialV2(), Integer.valueOf(16));
		assertEquals(estudiante.getTotalUnidadesResumenHistorialV2(), Integer.valueOf(53));
		assertEquals(estudiante.getCreditosResumenHistorialV2(), Integer.valueOf(116));
		assertEquals(estudiante.getTotalCreditosResumenHistorialV2(), Integer.valueOf(390));
		assertEquals(estudiante.getReprobadasResumenHistorialV2(), Integer.valueOf(4));

		ExpedienteAlumnoBean gestor = Mockito.mock(ExpedienteAlumnoBean.class, Mockito.CALLS_REAL_METHODS);
		ReflectionTestUtils.setField(gestor, "resumenOrientacionCurricularV2", resultado);
		assertEquals(gestor.getAprobadasResumenHistorialV2(), Integer.valueOf(16));
		assertEquals(gestor.getTotalUnidadesResumenHistorialV2(), Integer.valueOf(53));
		assertEquals(gestor.getCreditosResumenHistorialV2(), Integer.valueOf(116));
		assertEquals(gestor.getTotalCreditosResumenHistorialV2(), Integer.valueOf(390));
		assertEquals(gestor.getReprobadasResumenHistorialV2(), Integer.valueOf(4));

		for (String ruta : new String[] {
				"WebContent/views/private/gestionAprendizaje/alumnoView/constancias.xhtml",
				"WebContent/views/private/gestionAprendizaje/alumnoView/constanciasAdmin.xhtml" }) {
			String vista = new String(Files.readAllBytes(Paths.get(ruta)), StandardCharsets.UTF_8);
			assertTrue(vista.contains("ResumenHistorialV2"));
		}
	}

	@Test
	public void dataBuildLeeLaIdentidadDelManifestDelWar() throws Exception {
		String fuente = new String(Files.readAllBytes(Paths.get(
				"src/main/java/mx/gob/sedesol/gestorweb/beans/acceso/BaseBean.java")), StandardCharsets.UTF_8);
		assertTrue(fuente.contains("META-INF/MANIFEST.MF"));
		assertTrue(fuente.contains("Implementation-Version"));
		assertTrue(fuente.contains("Implementation-Title"));
		assertTrue(fuente.contains("getServletContext().getResourceAsStream"));
		assertFalse(fuente.contains("return \"sin-identificar-sin-fecha\""));
	}
}
