package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.apache.log4j.AppenderSkeleton;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.log4j.spi.LoggingEvent;
import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoFuenteConsultaAsistente;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MetadatosConsultaAsistenteDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;

/** Pruebas de la presentación y bitácora de Situación académica del Bloque 10-B. */
public class TablaCurricularAsistidaBloque10BTest {

	@Test
	public void usaElMismoEstadoOperativoDelSimuladorParaCambiarElDiagnostico() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		contexto.setEstadoOperativoSimulador("INSCRIPCION_REINSCRIPCION_OPERATIVA");
		asignar(bean, "contexto", contexto);
		assertTrue(bean.isMostrarFactoresAtencionDiagnostico());
		assertFalse(bean.isMostrarAspectosContinuidadDiagnostico());

		contexto.setEstadoOperativoSimulador("CURSAMIENTO_PROYECCION");
		assertFalse(bean.isMostrarFactoresAtencionDiagnostico());
		assertTrue(bean.isMostrarAspectosContinuidadDiagnostico());
	}

	@Test
	public void conservaLaConcordanciaDelDiagnosticoParaCeroUnoYCuatroAdeudos() {
		assertTrue(TablaCurricularAsistidaBean.construirResumenFactoresAtencionInscripcion(0, "", "2027-1")
				.contains("No se identifican adeudos"));
		assertTrue(TablaCurricularAsistidaBean.construirResumenFactoresAtencionInscripcion(1, "CPC", "2027-1")
				.contains("1 unidad didáctica reprobada pendiente"));
		assertTrue(TablaCurricularAsistidaBean.construirResumenFactoresAtencionInscripcion(4, "A, B, C, D", "2027-1")
				.contains("4 unidades didácticas reprobadas pendientes"));
	}

	@Test
	public void retiraLaTrazaTecnicaDeLaVistaYConservaElDiagnosticoPorPeriodo() throws Exception {
		String vista = new String(Files.readAllBytes(Paths.get(
				"WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")),
				StandardCharsets.UTF_8);
		assertFalse(vista.contains("resumenFuentesSituacion"));
		assertFalse(vista.contains("resumenAdeudosV2"));
		assertFalse(vista.contains("clasificacionNoRegularV2"));
		assertFalse(vista.contains("RN-PE2024"));
		assertFalse(vista.contains("Adeudos en revisión"));
		assertFalse(vista.contains("Resultados reprobatorios informativos"));
		assertFalse(vista.contains("mostrarFactoresAtencionDiagnostico"));
		assertFalse(vista.contains("mostrarAspectosContinuidadDiagnostico"));
		assertFalse(vista.contains("<h3>Factores de atención</h3>"));
		assertFalse(vista.contains("tituloContinuidadRiesgo"));
		assertTrue(vista.contains("encabezadoSituacionAcademica"));
		assertFalse(vista.contains("Plazo máximo total para concluir:"));
		assertFalse(vista.contains("Los periodos calendario transcurridos no equivalen"));
		assertFalse(vista.contains("resumenTrayectoriaPermanencia"));
		assertTrue(vista.contains("mensajesAlertaRegularizacionV16"));
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		assertTrue(bean.getTituloAlertaRegularizacionV16().contains("tu inscripción"));
	}

	@Test
	public void registraBitacoraTecnicaSinDatosPersonales() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
		resultado.setAdeudosVigentes(Integer.valueOf(1));
		resultado.setAdeudosEnRevision(Integer.valueOf(2));
		resultado.setResultadosReprobatoriosInformativos(Integer.valueOf(3));
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		MetadatosConsultaAsistenteDTO metadatos = new MetadatosConsultaAsistenteDTO();
		metadatos.setVersionReglas("RN-PE2024-2027-act-20261119");
		metadatos.setEstadoExpediente(EstadoFuenteConsultaAsistente.DISPONIBLE);
		metadatos.setEstadoTrayectoria(EstadoFuenteConsultaAsistente.PARCIAL);
		metadatos.setEstadoOferta(EstadoFuenteConsultaAsistente.DISPONIBLE);
		metadatos.setEstadoEvaluacionV2(EstadoFuenteConsultaAsistente.DISPONIBLE);
		contexto.setMetadatosConsulta(metadatos);
		asignar(bean, "resultadoEvaluacionV2", resultado);
		asignar(bean, "contexto", contexto);
		asignar(bean, "idPersonaObjetivo", Long.valueOf(987));

		CapturaAppender appender = new CapturaAppender();
		Logger logger = Logger.getLogger(TablaCurricularAsistidaBean.class);
		logger.addAppender(appender);
		try {
			bean.registrarBitacoraEvaluacionCurricular();
		} finally {
			logger.removeAppender(appender);
		}

		String mensaje = appender.mensaje;
		assertTrue(mensaje.contains("id_persona=987"));
		assertTrue(mensaje.contains("RN-PE2024-2027-act-20261119"));
		assertTrue(mensaje.contains("adeudos_vigentes=1"));
		assertTrue(mensaje.contains("adeudos_en_revision=2"));
		assertTrue(mensaje.contains("resultados_reprobatorios_informativos=3"));
		assertFalse(mensaje.toLowerCase().contains("matrícula"));
		assertFalse(mensaje.toLowerCase().contains("nombre="));
	}

	@Test
	public void retiraElIndicadorDuplicadoDeLaMallaYConservaAccesoPorTeclado() throws Exception {
		String vista = new String(Files.readAllBytes(Paths.get(
				"WebContent/views/private/gestionAprendizaje/alumnoView/mallaCurricularAlumno.xhtml")),
				StandardCharsets.UTF_8);
		assertFalse(vista.contains("malla-ver-mas"));
		assertTrue(vista.contains("aria-label=\"#{nodo.tipo eq 'PROGRAMA' ? 'Ver detalle de '"));
		assertTrue(vista.contains("<tr role=\"button\" tabindex=\"0\" aria-label=\"Ver detalle de #{fila.clave}"));
		assertTrue(vista.contains("event.key === 'Enter' || event.key === ' '"));
		assertTrue(vista.contains("function seleccionarFilaLista(row)"));
		assertTrue(vista.contains("enfocarPanelDetalle(true);"));
	}

	private void asignar(Object destino, String nombreCampo, Object valor) throws Exception {
		Field campo = TablaCurricularAsistidaBean.class.getDeclaredField(nombreCampo);
		campo.setAccessible(true);
		campo.set(destino, valor);
	}

	private static final class CapturaAppender extends AppenderSkeleton {
		private String mensaje;

		@Override
		protected void append(LoggingEvent event) {
			if (event.getLevel().isGreaterOrEqual(Level.INFO)) {
				mensaje = String.valueOf(event.getRenderedMessage());
			}
		}

		@Override
		public void close() {
			// Sin recursos externos.
		}

		@Override
		public boolean requiresLayout() {
			return false;
		}
	}
}
