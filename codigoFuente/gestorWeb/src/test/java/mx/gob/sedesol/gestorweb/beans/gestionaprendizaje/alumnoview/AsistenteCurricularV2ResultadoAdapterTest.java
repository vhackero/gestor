package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.util.Calendar;
import java.util.Arrays;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.testng.annotations.Test;
import org.mockito.Mockito;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionBajasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MallaAlumnoProgramaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.RelacionSeriacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestion.aprendizaje.EventoConstanciaDTO;
import mx.gob.sedesol.basegestor.commons.dto.inscripcion.InscripcionPreviaMateriasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.AvisoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoAvisoEvaluacionCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoFuenteConsultaAsistente;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MetadatosConsultaAsistenteDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoReglaCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.TrazaReglaAplicadaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.TrayectoriaPermanenciaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.PeriodoTrayectoriaV2DTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.InscripcionService;
import mx.gob.sedesol.basegestor.service.gestionescolar.GrupoParticipanteService;
import mx.gob.sedesol.basegestor.service.inscripcion.InscripcionPreviaMateriasService;
import mx.gob.sedesol.gestorweb.commons.dto.MallaDiagramaNodoDTO;

public class AsistenteCurricularV2ResultadoAdapterTest {
	@Test
	public void proyeccionUsaSituacionRegistradaHastaQueSeSeleccionaUnaHipotesis() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ProyeccionSiguientePeriodoDTO expectativa =
				new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ProyeccionSiguientePeriodoDTO();
		mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO registrada =
				escenario("Situación registrada", "IRREGULAR", 1);
		mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO hipotetica =
				escenario("Si no acreditas las UD seleccionadas", "REGULAR", 0);
		expectativa.getEscenarios().add(registrada);
		expectativa.getEscenarios().add(hipotetica);
		Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("expectativaLogro");
		campo.setAccessible(true);
		campo.set(bean, expectativa);

		assertEquals(bean.getEscenarioBaseProyeccion().getResultadoHipotetico(), "IRREGULAR");
		Field seleccionada = TablaCurricularAsistidaBean.class.getDeclaredField("expectativaHipotesisSeleccionada");
		seleccionada.setAccessible(true);
		seleccionada.setBoolean(bean, true);
		assertEquals(bean.getEscenarioBaseProyeccion().getResultadoHipotetico(), "REGULAR");
	}

	@Test
	public void simuladorTraduceEstadosYPrioridadesYNoPermiteSeleccionarUnaUdEnCurso() {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		fila.setEstatusHistorico("NO_INSCRITA");
		fila.setEstatusPeriodo("EN_CURSO");
		fila.setTipo("Optativa adicional");
		fila.setPrioridad("BAJA");
		assertEquals(bean.getEstatusHistoricoVisible(fila), "Por cursar");
		assertEquals(bean.getEstatusPeriodoVisible(fila), "En curso - resultado pendiente");
		assertEquals(bean.getPrioridadVisible(fila), "Opcional");
		assertFalse(bean.isSeleccionableEnSimulador(fila));
		assertFalse(bean.seleccionableEnSimulador(fila));
		fila.setPrioridad("PRIORITARIA");
		fila.setEstatusPeriodo("Por cursar");
		assertEquals(bean.getPrioridadVisible(fila), "Prioritaria");
		assertTrue(bean.isSeleccionableEnSimulador(fila));
		assertTrue(bean.seleccionableEnSimulador(fila));
	}

	@Test
	public void simuladorDaPrecedenciaAlCursamientoSobreLaSeriacion() {
		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		fila.setEstatusPeriodo("EN_CURSO");
		DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
		decision.setHabilitada(Boolean.FALSE);
		decision.getMotivos().add(CodigoMotivoCurricularV2.SERIACION_DIRECTA);
		new AsistenteCurricularV2ResultadoAdapter().aplicar(fila, decision);
		assertFalse(fila.getSeleccionable());
		assertFalse(fila.getBloqueada());
		assertEquals(fila.getMotivoPrincipal(), "Inscrita en el periodo actual; el resultado está pendiente.");
		assertEquals(fila.getAccionSugerida(), "No requiere acción: espera el resultado de la UD.");
		assertTrue(fila.getMotivos().isEmpty());
	}

	@Test
	public void bloque16PrioritariasNoMarcaNiPermiteSeleccionarUnaUdConOportunidadesAgotadas() {
		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		fila.setPrioritaria(Boolean.TRUE);
		fila.setSeleccionable(Boolean.TRUE);
		DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
		decision.setHabilitada(Boolean.FALSE);
		decision.setPrioritaria(Boolean.TRUE);
		decision.getMotivos().add(CodigoMotivoCurricularV2.LIMITE_INTENTOS);

		new AsistenteCurricularV2ResultadoAdapter().aplicar(fila, decision);

		assertFalse(fila.getPrioritaria());
		assertFalse(fila.getSeleccionable());
		assertTrue(fila.getBloqueada());
		assertEquals(fila.getMotivoPrincipal(), "Oportunidades agotadas: se canaliza a la DAEAE (RN 1.4).");
	}

	@Test
	public void d15UsaSingularYPluralEnLosMensajesDeUnidades() {
		assertEquals(TablaCurricularAsistidaBean.describirUnidades(0), "0 unidades didácticas");
		assertEquals(TablaCurricularAsistidaBean.describirUnidades(1), "1 unidad didáctica");
		assertEquals(TablaCurricularAsistidaBean.describirUnidades(2), "2 unidades didácticas");
	}

	@Test
	public void expectativaExplicaElEfectoDeLaSeriacionPorUnidad() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		UnidadDecisionInscripcionDTO subsecuente = new UnidadDecisionInscripcionDTO();
		subsecuente.setClave("UD-SIGUIENTE");
		subsecuente.getRequiere().add(new RelacionSeriacionDTO(11L, "UD-BASE", "Base", 1, 1));
		contexto.getUnidades().add(subsecuente);
		Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("contexto");
		campo.setAccessible(true);
		campo.set(bean, contexto);
		TablaCurricularAsistidaBean.ExpectativaUnidadDTO unidad = new TablaCurricularAsistidaBean.ExpectativaUnidadDTO();
		unidad.setUdId(11L);
		assertEquals(bean.getEfectoExpectativaUnidad(unidad, true), "Cubre la seriación de UD-SIGUIENTE");
		assertEquals(bean.getEfectoExpectativaUnidad(unidad, false),
				"Se vuelve adeudo vigente; UD-SIGUIENTE queda pendiente por seriación");
	}

	@Test
	public void d03CalculaElPeriodoProyectadoEntreBloquesYAnos() {
		assertEquals(TablaCurricularAsistidaBean.calcularPeriodoProyectado("2026-2"), "2027-1");
		assertEquals(TablaCurricularAsistidaBean.calcularPeriodoProyectado("2027-1"), "2027-2");
		assertEquals(TablaCurricularAsistidaBean.calcularPeriodoProyectado("1"), "Pendiente de calendario institucional");
	}

	@Test
	public void trayectoriaParcialNoMuestraValoresNulosYUsaElPrimerPeriodoConEvidencia() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO contexto =
				new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO();
		mx.gob.sedesol.basegestor.commons.dto.gestionescolar.TrayectoriaPermanenciaDTO trayectoria =
				new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.TrayectoriaPermanenciaDTO();
		contexto.setTrayectoriaPermanencia(trayectoria);
		mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.PeriodoTrayectoriaV2DTO periodo =
				new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.PeriodoTrayectoriaV2DTO();
		periodo.setPeriodo("2024-1");
		periodo.setActaCerrada(Boolean.TRUE);
		periodo.setParticipacionGrupo(Boolean.TRUE);
		contexto.setPeriodosTrayectoriaV2(Arrays.asList(periodo));
		inyectar(bean, "contexto", contexto);

		assertTrue(bean.getResumenTrayectoriaPermanencia().contains("información parcial"));
		assertFalse(bean.getResumenTrayectoriaPermanencia().contains("null"));
		assertFalse(bean.getResumenTrayectoriaPermanencia().contains("Semestre curricular máximo con actividad"));
		assertEquals(bean.getEtiquetaPeriodoTrayectoria(Integer.valueOf(1)), "2024-1");
		assertEquals(bean.getEstadoHitoTrayectoria(Integer.valueOf(1)), "concluido");
	}

	@Test
	public void trayectoriaParcialMarcaComoNoCursadoUnPeriodoSinEvidenciaEntreDosPeriodosCursados() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		TrayectoriaPermanenciaDTO trayectoria = new TrayectoriaPermanenciaDTO();
		trayectoria.setPeriodoPrimeraInscripcion("2024-1");
		contexto.setTrayectoriaPermanencia(trayectoria);
		PeriodoTrayectoriaV2DTO primero = new PeriodoTrayectoriaV2DTO();
		primero.setPeriodo("2024-1");
		primero.setParticipacionGrupo(Boolean.TRUE);
		primero.setActaCerrada(Boolean.TRUE);
		PeriodoTrayectoriaV2DTO posterior = new PeriodoTrayectoriaV2DTO();
		posterior.setPeriodo("2026-2");
		posterior.setParticipacionGrupo(Boolean.TRUE);
		posterior.setActaCerrada(Boolean.TRUE);
		contexto.setPeriodosTrayectoriaV2(Arrays.asList(primero, posterior));
		inyectar(bean, "contexto", contexto);

		assertEquals(bean.getEtiquetaPeriodoTrayectoria(Integer.valueOf(5)), "2026-1");
		assertEquals(bean.getEstadoHitoTrayectoria(Integer.valueOf(5)), "no-cursado");
		assertEquals(bean.getEstadoHitoTrayectoria(Integer.valueOf(6)), "concluido");
		assertEquals(bean.getEstadoHitoTrayectoria(Integer.valueOf(7)), "pendiente");
	}

	@Test
	public void probarProyeccionConservaSeleccionYAbreSimuladorDespuesDeActualizarFormulario() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		contexto.setInscripcionVigente(Boolean.TRUE);
		inyectar(bean, "contexto", contexto);
		TablaCurricularAsistidaBean.FilaAsistidaDTO incluida = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		incluida.setUdId(Long.valueOf(10L));
		TablaCurricularAsistidaBean.FilaAsistidaDTO excluida = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		excluida.setUdId(Long.valueOf(20L));
		TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
		semestre.setFilas(Arrays.asList(incluida, excluida));
		inyectar(bean, "semestres", Arrays.asList(semestre));
		mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO escenario =
				new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO();
		escenario.setUnidadesIds(Arrays.asList(Long.valueOf(10L)));
		Mockito.doReturn(Boolean.TRUE).when(bean).isPuedeProbarProyeccion();
		Mockito.doNothing().when(bean).simularSeleccion();

		bean.probarProyeccion(escenario);

		assertTrue(incluida.getSeleccionada());
		assertFalse(excluida.getSeleccionada());
		assertEquals(bean.getIndicePestanaActiva(), bean.getIndicePestanaSimulador());
		assertEquals(bean.getIndicePestanaSimulador(), 3);
		contexto.setInscripcionVigente(Boolean.FALSE);
		assertEquals(bean.getIndicePestanaSimulador(), 3);
		String vista = new String(Files.readAllBytes(Paths.get(
				"WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")),
				StandardCharsets.UTF_8);
		assertTrue(vista.contains("activeIndex=\"#{tablaCurricularAsistidaBean.indicePestanaActiva}\""));
		assertTrue(vista.contains("<p:tab id=\"simuladorTab\" title=\"Simulador\""));
	}

	@Test
	public void bloque16ExpectativaSoloSeMuestraDuranteCursamientoSinVentanaOperativa() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		contexto.setInscripcionVigente(Boolean.TRUE);
		contexto.setEstadoOperativoSimulador("CURSAMIENTO_PROYECCION");
		UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
		unidad.setUdId(Long.valueOf(101L));
		unidad.setClave("UD-EN-CURSO");
		unidad.setEstatusPeriodo("EN_CURSO");
		contexto.setUnidades(Arrays.asList(unidad));
		inyectar(bean, "contexto", contexto);

		assertTrue(bean.isMostrarExpectativaLogro());
		assertEquals(bean.getIndicePestanaSimulador(), 4);
		contexto.setEstadoOperativoSimulador("INSCRIPCION_REINSCRIPCION_OPERATIVA");
		assertFalse(bean.isMostrarExpectativaLogro());
		assertEquals(bean.getIndicePestanaSimulador(), 3);
	}

	@Test
	public void d05ExplicaAlternativaUnicaYMantieneAporteDistintoDeConsideracion() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO unica =
				new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO();
		unica.setTotalMaterias(Integer.valueOf(2));
		unica.setUnidadesIds(Arrays.asList(Long.valueOf(1L), Long.valueOf(2L)));
		unica.setBeneficioPrincipal("Atiende la regularización prioritaria.");
		unica.setRiesgoGeneral("Incluye menos UD simultáneas.");
		contexto.getEscenarios().add(unica);
		Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("contexto");
		campo.setAccessible(true);
		campo.set(bean, contexto);
		TablaCurricularAsistidaBean.FilaAsistidaDTO primera = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		primera.setUdId(Long.valueOf(1L));
		TablaCurricularAsistidaBean.FilaAsistidaDTO segunda = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		segunda.setUdId(Long.valueOf(2L));
		TablaCurricularAsistidaBean.SemestreAsistidoDTO semestre = new TablaCurricularAsistidaBean.SemestreAsistidoDTO();
		semestre.setFilas(Arrays.asList(primera, segunda));
		inyectar(bean, "semestres", Arrays.asList(semestre));
		assertEquals(bean.getNotaAlternativasProyeccion(),
				"Solo hay 2 UD disponibles para esta alternativa; no se pueden formar alternativas distintas.");
		assertFalse(unica.getBeneficioPrincipal().equals(unica.getRiesgoGeneral()));
	}

	@Test
	public void d07ConservaMensajeDeExpectativaCuandoNoHayUdEnCurso() throws Exception {
		String vista = new String(Files.readAllBytes(Paths.get("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")),
				StandardCharsets.UTF_8);
		assertTrue(vista.contains("rendered=\"#{empty tablaCurricularAsistidaBean.unidadesExpectativaLogro}\""));
		assertTrue(vista.contains("No hay UD en curso para construir hipótesis."));
		assertTrue(vista.contains("Se conserva la situación registrada como referencia."));
	}

	@Test
	public void d12DerivaRecursamientosDeOportunidadesYExcluyeLaPrimera() {
		assertEquals(TablaCurricularAsistidaBean.calcularRecursamientosDesdeOportunidades(2), 1);
		assertEquals(TablaCurricularAsistidaBean.calcularRecursamientosDesdeOportunidades(1), 0);
		// Una baja autorizada no integra oportunidades computables; 2 de 3 sigue siendo 1 de 2 recursamientos.
		assertEquals(TablaCurricularAsistidaBean.calcularRecursamientosDesdeOportunidades(2) + " de 2", "1 de 2");
	}

	@Test
	public void d02BarridoDeVistasNoExponeCodigosNiEstadosTecnicos() throws Exception {
		String vista = new String(Files.readAllBytes(Paths.get("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")),
				StandardCharsets.UTF_8);
		assertFalse(vista.matches("(?s).*RN-[0-9].*"));
		assertFalse(vista.contains("#{fila.prioridad}"));
		assertFalse(vista.contains("#{fila.estatusHistorico}"));
		assertFalse(vista.contains("#{fila.estatusPeriodo}"));
		assertFalse(vista.contains(".estatusHistoricoVisible(fila)"));
		assertFalse(vista.contains(".estatusPeriodoVisible(fila)"));
		assertFalse(vista.contains(".prioridadVisible(fila)"));
		assertTrue(vista.contains(".getEstatusHistoricoVisible(fila)"));
		assertTrue(vista.contains(".getEstatusPeriodoVisible(fila)"));
		assertTrue(vista.contains(".getPrioridadVisible(fila)"));
		assertFalse(vista.contains("#{tablaCurricularAsistidaBean.escenarioBaseProyeccion.resultadoHipotetico}"));
		assertTrue(vista.contains("seleccionableEnSimulador(fila)"));
		assertTrue(vista.contains("actualizarSeleccionInterbloque"));
	}

	@Test
	public void asistenteVirtualDelSimuladorConservaLaPestanaDelSimulador() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		bean.setIndicePestanaActiva(3);
		Mockito.doNothing().when(bean).seleccionarAccionPanel("Validar seriación");

		bean.seleccionarAccionPanelDesdeSimulador("Validar seriación");

		Mockito.verify(bean).seleccionarAccionPanel("Validar seriación");
		assertEquals(bean.getIndicePestanaActiva(), bean.getIndicePestanaSimulador());
		bean.regresarASimulador();
		assertEquals(bean.getIndicePestanaActiva(), bean.getIndicePestanaSimulador());

		String vista = new String(Files.readAllBytes(Paths.get("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")),
				StandardCharsets.UTF_8);
		assertTrue(vista.contains("seleccionarAccionPanelDesdeSimulador(accionContextualSimulador)"));
		assertTrue(vista.contains("seleccionarAccionPanelDesdeSimulador(accionContextualValidacion)"));
		assertTrue(vista.contains("seleccionarAccionPanelDesdeSimulador(accionContextualValidacionGestor)"));
		assertTrue(vista.contains("seleccionarAccionPanelDesdeSimulador(accionContextualValidacionAlumno)"));
		assertTrue(vista.contains("PF('asistenteTabsWidget').select(#{tablaCurricularAsistidaBean.indicePestanaSimulador})"));
		assertFalse(vista.contains("accionContextualSimulador)}\" process=\"@this\" update=\"@form\" oncomplete=\"if (PF('asistenteTabsWidget')) { PF('asistenteTabsWidget').select(3); }"));
	}

	@Test
	public void d13DescribeEstadosDeMallaSinAtribuirOfertaAUnaUdAcreditada() {
		MallaCurricularV2ResultadoAdapter adaptador = new MallaCurricularV2ResultadoAdapter();
		MallaDiagramaNodoDTO nodo = new MallaDiagramaNodoDTO();
		nodo.setEstatus("Aprobada");
		assertEquals(adaptador.describirEstadoEstudiante(nodo), "Acreditada; sus créditos forman parte de tu avance curricular.");
		nodo.setEstatus("No acreditada");
		assertEquals(adaptador.describirEstadoEstudiante(nodo), "Adeudo vigente; se regulariza recursando la UD.");
		nodo.setEstatus("En curso");
		assertEquals(adaptador.describirEstadoEstudiante(nodo), "Inscrita en el periodo actual; resultado pendiente.");
		nodo.setEstatus("Regularizada");
		assertEquals(adaptador.describirEstadoEstudiante(nodo), "Acreditada después de recursarla; conserva su antecedente.");
		nodo.setEstatus("Baja");
		assertTrue(adaptador.describirEstadoEstudiante(nodo).contains("no equivale"));
		nodo.setEstatus("No inscrita");
		nodo.setBloqueada(true);
		assertTrue(adaptador.describirEstadoEstudiante(nodo).contains("seriación"));
	}

	private mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO escenario(
			String nombre, String situacion, int adeudos) {
		mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO escenario =
				new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO();
		escenario.setNombre(nombre);
		escenario.setResultadoHipotetico(situacion);
		escenario.setReprobadasVigentes(Integer.valueOf(adeudos));
		return escenario;
	}
	@Test
	public void trayectoriaDistingueBajaTemporalYPeriodoSinInscripcion() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		TrayectoriaPermanenciaDTO trayectoria = new TrayectoriaPermanenciaDTO();
		trayectoria.setPeriodoPrimeraInscripcion("2026-1");
		trayectoria.setPeriodosAcademicosTranscurridos(Integer.valueOf(3));
		trayectoria.setSemestresConcluidos(Integer.valueOf(2));
		trayectoria.setSemestreEnCurso(Boolean.TRUE);
		trayectoria.setDuracionNominalSemestres(Integer.valueOf(8));
		contexto.setTrayectoriaPermanencia(trayectoria);
		PeriodoTrayectoriaV2DTO bajaTemporal = new PeriodoTrayectoriaV2DTO();
		bajaTemporal.setPeriodo("2026-1");
		bajaTemporal.setParticipacionGrupo(Boolean.TRUE);
		bajaTemporal.setBajaTemporalCompleta(Boolean.TRUE);
		contexto.getPeriodosTrayectoriaV2().add(bajaTemporal);
		PeriodoTrayectoriaV2DTO cursado = new PeriodoTrayectoriaV2DTO();
		cursado.setPeriodo("2026-2");
		cursado.setParticipacionGrupo(Boolean.TRUE);
		cursado.setActaCerrada(Boolean.TRUE);
		contexto.getPeriodosTrayectoriaV2().add(cursado);
		Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("contexto");
		campo.setAccessible(true);
		campo.set(bean, contexto);

		assertEquals(bean.getEstadoHitoTrayectoria(Integer.valueOf(1)), "baja-temporal");
		assertEquals(bean.getEstadoHitoTrayectoria(Integer.valueOf(2)), "concluido");
		assertEquals(bean.getEstadoHitoTrayectoria(Integer.valueOf(3)), "no-cursado");
		assertEquals(bean.getEstadoHitoTrayectoria(Integer.valueOf(4)), "pendiente");
	}

	@Test
	public void trayectoriaNoMarcaConcluidoUnPeriodoConParticipacionYActaAbierta() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		TrayectoriaPermanenciaDTO trayectoria = new TrayectoriaPermanenciaDTO();
		trayectoria.setPeriodoPrimeraInscripcion("2026-1");
		trayectoria.setPeriodosAcademicosTranscurridos(Integer.valueOf(3));
		trayectoria.setSemestresConcluidos(Integer.valueOf(2));
		trayectoria.setSemestreEnCurso(Boolean.TRUE);
		trayectoria.setDuracionNominalSemestres(Integer.valueOf(8));
		contexto.setTrayectoriaPermanencia(trayectoria);
		PeriodoTrayectoriaV2DTO periodoConActaAbierta = new PeriodoTrayectoriaV2DTO();
		periodoConActaAbierta.setPeriodo("2026-2");
		periodoConActaAbierta.setParticipacionGrupo(Boolean.TRUE);
		periodoConActaAbierta.setActaCerrada(Boolean.FALSE);
		contexto.getPeriodosTrayectoriaV2().add(periodoConActaAbierta);
		Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("contexto");
		campo.setAccessible(true);
		campo.set(bean, contexto);

		assertEquals(bean.getEstadoHitoTrayectoria(Integer.valueOf(2)), "pendiente-acta");
	}

	@Test
	public void comunicadoInstitucionalSeExponeSoloDesdeElResultadoV2() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
		AvisoEvaluacionCurricularV2DTO aviso = new AvisoEvaluacionCurricularV2DTO();
		aviso.setCodigo(CodigoAvisoEvaluacionCurricularV2.AVISO_COMUNICADO_2027_1);
		aviso.setTexto("Esta simulación aplica las reglas generales. Para el proceso de Inscripción puede aplicar autorizaciones institucionales específicas. La inscripción efectiva puede diferir del resultado que se muestra aquí.");
		resultado.getAvisos().add(aviso);
		Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("resultadoEvaluacionV2");
		campo.setAccessible(true);
		campo.set(bean, resultado);
		assertTrue(bean.isMostrarAvisoComunicadoInstitucional());
		assertEquals(bean.getAvisoComunicadoInstitucional(), aviso.getTexto());
	}
	@Test
	public void f12A3U02NoRecomiendaUnidadRestringidaPorSeriacion() {
		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		fila.setRecomendada(Boolean.TRUE);
		DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
		decision.setHabilitada(Boolean.FALSE);
		decision.getMotivos().add(CodigoMotivoCurricularV2.SERIACION_DIRECTA);

		new AsistenteCurricularV2ResultadoAdapter().aplicar(fila, decision);

		assertTrue(fila.getBloqueada());
		assertFalse(fila.getSeleccionable());
		assertFalse(fila.getRecomendada());
		assertTrue(fila.getMotivoPrincipal().contains("prerrequisitos"));
	}

	@Test
	public void f12A3U03ConservaPrioridadV2ParaRegularizacion() {
		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
		decision.setHabilitada(Boolean.TRUE);
		decision.setPrioritaria(Boolean.TRUE);
		decision.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);

		new AsistenteCurricularV2ResultadoAdapter().aplicar(fila, decision);

		assertTrue(fila.getSeleccionable());
		assertTrue(fila.getPrioritaria());
		assertTrue(fila.getMotivoPrincipal().contains("regularizar"));
	}

	@Test
	public void f12A3U04DistingueSinOfertaDeRestriccionAcademica() {
		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		fila.setRecomendada(Boolean.TRUE);
		DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
		decision.setHabilitada(Boolean.FALSE);
		decision.setOfertaEvaluadaV2(Boolean.FALSE);
		decision.getMotivos().add(CodigoMotivoCurricularV2.SIN_OFERTA);

		new AsistenteCurricularV2ResultadoAdapter().aplicar(fila, decision);

		assertFalse(fila.getBloqueada());
		assertFalse(fila.getSeleccionable());
		assertFalse(fila.getRecomendada());
		assertTrue(fila.getMotivoPrincipal().contains("oferta disponible"));
	}

	@Test
	public void bloque16Rn64MuestraLaCausaDeRegularizacionAntesQueLaSeriacion() {
		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
		decision.setHabilitada(Boolean.FALSE);
		decision.getMotivos().add(CodigoMotivoCurricularV2.REZAGO_SEVERO_SOLO_REGULARIZACION);
		decision.getMotivos().add(CodigoMotivoCurricularV2.SERIACION_DIRECTA);

		new AsistenteCurricularV2ResultadoAdapter().aplicar(fila, decision);

		assertTrue(fila.getBloqueada());
		assertTrue(fila.getMotivoPrincipal().startsWith("Tienes 4 o más unidades reprobadas"));
		assertEquals(fila.getMotivos().get(0).getCodigo(), "RN_6_4");
		assertEquals(fila.getMotivos().get(1).getCodigo(), "SERIACION");
		assertTrue(fila.getMotivos().get(1).getMensajeCorto().contains("prerrequisitos"));
	}

	@Test
	public void bloque16Rn64UsaTerceraPersonaEnVistaGestor() {
		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
		decision.setHabilitada(Boolean.FALSE);
		decision.getMotivos().add(CodigoMotivoCurricularV2.REZAGO_SEVERO);

		new AsistenteCurricularV2ResultadoAdapter().aplicar(fila, decision, true);

		assertTrue(fila.getMotivoPrincipal().startsWith("El estudiante tiene 4 o más unidades reprobadas"));
	}

	@Test
	public void bloque16SituacionMuestraAlertaDeRegularizacionV2YRetiraIndicadoresDescartados() throws Exception {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
		resultado.setAdeudosVigentes(Integer.valueOf(4));
		inyectar(bean, "resultadoEvaluacionV2", resultado);

		assertTrue(bean.isMostrarAlertaRegularizacionV16());
		assertEquals(bean.getMensajesAlertaRegularizacionV16().size(), 3);
		assertEquals(bean.getMensajesAlertaRegularizacionV16().get(2),
				"Tienes 4 o más unidades reprobadas. En este periodo solo puedes inscribir unidades para regularizarte: reprobadas, pendientes por baja y obligatorias de semestres anteriores.");
		inyectar(bean, "vistaGestor", Boolean.TRUE);
		assertTrue(bean.getMensajesAlertaRegularizacionV16().get(2).startsWith("El estudiante tiene"));

		String xhtml = new String(Files.readAllBytes(Paths.get("WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml")), StandardCharsets.UTF_8);
		assertTrue(xhtml.contains("mensajesAlertaRegularizacionV16"));
		assertTrue(xhtml.contains("kpi-card-alert"));
		assertFalse(xhtml.contains("Plazo máximo total para concluir:"));
		assertFalse(xhtml.contains("transcurrido<br />del plazo<br />máximo"));
		assertFalse(xhtml.contains("Los periodos calendario transcurridos no equivalen"));
	}

	@Test
	public void bloque16Rn64NoBloqueaLaRutaDeObligatoriaAnteriorNuncaInscrita() {
		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
		decision.setHabilitada(Boolean.TRUE);
		decision.setOfertaEvaluadaV2(Boolean.TRUE);
		decision.getMotivos().add(CodigoMotivoCurricularV2.RUTA_REGULARIZACION_NUNCA_INSCRITA);

		new AsistenteCurricularV2ResultadoAdapter().aplicar(fila, decision);

		assertFalse(fila.getBloqueada());
		assertTrue(fila.getSeleccionable());
		assertTrue(fila.getMotivoPrincipal().contains("se integra a tu regularización"));
	}

	@Test
	public void f12A3U05MuestraFundamentoSoloParaClasificacionIrregular() {
		ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
		resultado.setSituacionAcademicaCalculada("IRREGULAR");
		resultado.setCantidadReprobadasVigentes(Integer.valueOf(4));
		resultado.getTrazas().add(trazaCausal(CodigoReglaCurricularV2.RN_1_2));
		resultado.getTrazas().add(trazaCausal(CodigoReglaCurricularV2.RN_6_6));
		resultado.getReglasEvaluadas().add(CodigoReglaCurricularV2.RN_6_4);

		assertTrue(TablaCurricularAsistidaBean.construirResumenClasificacionNoRegularV2(resultado).contains("4 unidades didácticas reprobadas"));
		assertTrue(TablaCurricularAsistidaBean.construirDetalleClasificacionNoRegularV2(resultado).contains("RN-1.2, RN-6.6"));
		assertFalse(TablaCurricularAsistidaBean.construirDetalleClasificacionNoRegularV2(resultado).contains("RN-6.4"));

		resultado.setSituacionAcademicaCalculada("REGULAR");
		assertTrue(TablaCurricularAsistidaBean.construirResumenClasificacionNoRegularV2(resultado) == null);
	}

	@Test
	public void f12A3U06FormateaCodigoDeReglaParaLaTrazaDiscreta() {
		assertTrue(TablaCurricularAsistidaBean.formatearCodigoReglaV2(CodigoReglaCurricularV2.RN_6_4).equals("RN-6.4"));
		assertTrue(TablaCurricularAsistidaBean.formatearCodigoReglaV2(CodigoReglaCurricularV2.CTR_01).equals("CTR-01"));
	}

	@Test
	public void f12A3U07MuestraSituacionDelResumenEnFormatoOracion() {
		assertTrue(TablaCurricularAsistidaBean.formatearEstadoEnOracion("IRREGULAR").equals("Irregular"));
		assertTrue(TablaCurricularAsistidaBean.formatearEstadoEnOracion("REGULAR").equals("Regular"));
	}

	@Test
	public void f12A3U08LimitaExpectativaAlMaximoDeCargaV2() {
		assertTrue(TablaCurricularAsistidaBean.limitarPorCargaV2(Integer.valueOf(10), Integer.valueOf(6)).equals(Integer.valueOf(6)));
		assertTrue(TablaCurricularAsistidaBean.limitarPorCargaV2(Integer.valueOf(3), Integer.valueOf(6)).equals(Integer.valueOf(3)));
	}

	@Test
	public void clasificaOptativaActualComoAdicionalSoloConMarcaCurricularExplicita() {
		assertEquals(TablaCurricularAsistidaBean.calcularOptativasRequeridasActuales(1, 0), 1);
		assertEquals(TablaCurricularAsistidaBean.calcularOptativasRequeridasActuales(2, 2), 0);
	}

	@Test
	public void muestraCorteYEstadosDeFuenteSinConvertirParcialEnCero() {
		MetadatosConsultaAsistenteDTO metadatos = new MetadatosConsultaAsistenteDTO();
		Calendar fechaCorte = Calendar.getInstance();
		fechaCorte.clear();
		fechaCorte.set(2026, Calendar.OCTOBER, 30);
		metadatos.setFechaCorteTrayectoria(fechaCorte.getTime());
		metadatos.setVersionReglas("PE2027-V1");
		metadatos.setEstadoExpediente(EstadoFuenteConsultaAsistente.DISPONIBLE);
		metadatos.setEstadoTrayectoria(EstadoFuenteConsultaAsistente.PARCIAL);
		metadatos.setEstadoOferta(EstadoFuenteConsultaAsistente.VACIO);
		metadatos.setEstadoEvaluacionV2(EstadoFuenteConsultaAsistente.DISPONIBLE);

		String resumen = TablaCurricularAsistidaBean.resumirFuentesConsulta(metadatos);
		assertTrue(resumen.contains("Trayectoria: parcial (corte 30/10/2026)"));
		assertTrue(resumen.contains("Expediente: disponible (sin fecha de corte en la fuente)"));
		assertTrue(resumen.contains("Trayectoria: parcial"));
		assertTrue(resumen.contains("Oferta: sin registros"));
	}

	@Test
	public void d14IndicaLaFuenteDisponibleSinFechaDeCorte() {
		MetadatosConsultaAsistenteDTO metadatos = new MetadatosConsultaAsistenteDTO();
		metadatos.setEstadoExpediente(EstadoFuenteConsultaAsistente.DISPONIBLE);
		metadatos.setEstadoTrayectoria(EstadoFuenteConsultaAsistente.DISPONIBLE);
		metadatos.setEstadoOferta(EstadoFuenteConsultaAsistente.DISPONIBLE);
		metadatos.setEstadoEvaluacionV2(EstadoFuenteConsultaAsistente.DISPONIBLE);
		String resumen = TablaCurricularAsistidaBean.resumirFuentesConsulta(metadatos);
		assertTrue(resumen.contains("Expediente: disponible (sin fecha de corte en la fuente)"));
		assertTrue(resumen.contains("Oferta: disponible (sin fecha de corte en la fuente)"));
	}

	@Test
	public void expresaEstadosDeFuenteSinSimularUnCorteUnico() {
		MetadatosConsultaAsistenteDTO metadatos = new MetadatosConsultaAsistenteDTO();
		metadatos.setVersionReglas("PE2027-V1");
		metadatos.setEstadoExpediente(EstadoFuenteConsultaAsistente.DESACTUALIZADO);
		metadatos.setEstadoTrayectoria(EstadoFuenteConsultaAsistente.PARCIAL);
		metadatos.setEstadoOferta(EstadoFuenteConsultaAsistente.VACIO);
		metadatos.setEstadoEvaluacionV2(EstadoFuenteConsultaAsistente.ERROR);

		String resumen = TablaCurricularAsistidaBean.resumirFuentesConsulta(metadatos);
		assertTrue(resumen.contains("Expediente: desactualizada (corte no informado)"));
		assertTrue(resumen.contains("Trayectoria: parcial (corte no informado)"));
		assertTrue(resumen.contains("Oferta: sin registros (corte no informado)"));
		assertTrue(resumen.contains("Evaluación curricular: con error (evaluada no informado)"));
	}

	@Test
	public void errorDeEvaluacionV2EsControladoSinAlterarLosCortesDeLasFuentes() {
		MetadatosConsultaAsistenteDTO metadatos = new MetadatosConsultaAsistenteDTO();
		Calendar fechaTrayectoria = Calendar.getInstance();
		fechaTrayectoria.clear();
		fechaTrayectoria.set(2026, Calendar.OCTOBER, 30);
		metadatos.setFechaCorteTrayectoria(fechaTrayectoria.getTime());
		TablaCurricularAsistidaBean.actualizarEstadoEvaluacionV2(metadatos,
				EstadoFuenteConsultaAsistente.ERROR, null);

		assertEquals(metadatos.getEstadoEvaluacionV2(), EstadoFuenteConsultaAsistente.ERROR);
		assertEquals(metadatos.getFechaCorteTrayectoria(), fechaTrayectoria.getTime());
		assertTrue(metadatos.getFechaEvaluacionV2() == null);
	}

	@Test
	public void conservaDenominadorDelPlanYNoDuplicaCreditosPorIntentos() {
		TablaCurricularAsistidaBean.CreditosResumenMallaDTO resumen = new TablaCurricularAsistidaBean.CreditosResumenMallaDTO();
		resumen.registrarUnidadPlan("UD-01", "Obligatoria", "Unidad uno");
		resumen.registrarUnidadPlan("UD-02", "Optativa", "Unidad dos");
		resumen.registrarCreditos("UD-01", 6, true);
		resumen.registrarCreditos("UD-01", 6, true); // Segundo intento de la misma UD.
		resumen.registrarCreditos("UD-02", 4, false);

		assertEquals(resumen.getTotalUnidadesPlan(), 2);
		assertEquals(resumen.getTotalObligatoriasPlan(), 1);
		assertEquals(resumen.getRequeridos(), 10);
		assertEquals(resumen.getAprobados(), 6);
	}

	@Test
	public void diferenciaEjecucionV2CorrectaDeFuentesParcialesEnIndicadores() {
		MetadatosConsultaAsistenteDTO metadatos = new MetadatosConsultaAsistenteDTO();
		metadatos.setEstadoExpediente(EstadoFuenteConsultaAsistente.DISPONIBLE);
		metadatos.setEstadoTrayectoria(EstadoFuenteConsultaAsistente.PARCIAL);
		metadatos.setEstadoOferta(EstadoFuenteConsultaAsistente.VACIO);
		TablaCurricularAsistidaBean.actualizarEstadoEvaluacionV2(metadatos,
				EstadoFuenteConsultaAsistente.DISPONIBLE, Calendar.getInstance().getTime());

		assertTrue(TablaCurricularAsistidaBean.sonIndicadoresParciales(metadatos));
		assertEquals(TablaCurricularAsistidaBean.construirNotaIndicadoresParciales(metadatos),
				"Parte de esta información está en actualización.");
	}

	@Test
	public void bajaAplicadaNoCuentaComoVigenteYUnaSolicitudPendienteNoProduceEseEfecto() {
		assertFalse(TablaCurricularAsistidaBean.esEstatusPeriodoActual("Baja parcial aplicada"));
		assertFalse(TablaCurricularAsistidaBean.esEstatusPeriodoActual("NO_INSCRITA"));
		assertFalse(TablaCurricularAsistidaBean.esEstatusPeriodoActual("No cursada"));
		assertTrue(TablaCurricularAsistidaBean.esEstatusPeriodoActual("En curso"));
	}

	@Test
	public void presentaReprobacionesRegistradasSinConvertirlasEnOportunidadesRn14() {
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		Map<Long, Long> reprobaciones = new HashMap<Long, Long>();
		reprobaciones.put(Long.valueOf(11L), Long.valueOf(2L));
		contexto.setIntentosReprobadosPorUd(reprobaciones);
		contexto.setIntentosReprobadosDisponibles(Boolean.TRUE);
		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		fila.setUdId(Long.valueOf(11L));

		assertEquals(TablaCurricularAsistidaBean.reprobacionesRegistradas(contexto, fila), "Reprobaciones registradas: 2");
		assertEquals(TablaCurricularAsistidaBean.situacionOportunidadesNoDisponible(), "Cómputo de oportunidades no disponible");
		assertTrue(TablaCurricularAsistidaBean.resumenReprobacionesRegistradas(contexto).contains("No permite determinar oportunidades"));
	}

	@Test
	public void fuenteDeReprobacionesNoDisponibleNoSeMuestraComoCeroNiComoOportunidad() {
		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		fila.setUdId(Long.valueOf(12L));
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		assertEquals(TablaCurricularAsistidaBean.reprobacionesRegistradas(contexto, fila), "Dato no disponible");
		assertTrue(TablaCurricularAsistidaBean.resumenReprobacionesRegistradas(contexto).contains("no está disponible"));
	}

	@Test
	public void priorizacionIncluyeReprobadaDelContextoAunqueNoEsteEnLaOfertaVisual() {
		TablaCurricularAsistidaBean.FilaAsistidaDTO reprobada = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		reprobada.setUdId(Long.valueOf(51L));
		reprobada.setClave("UD-REPROBADA");
		reprobada.setSemestre(Integer.valueOf(5));
		reprobada.setEstatusHistorico("NO_ACREDITADA");
		TablaCurricularAsistidaBean.FilaAsistidaDTO ofertada = new TablaCurricularAsistidaBean.FilaAsistidaDTO();
		ofertada.setUdId(Long.valueOf(52L));
		ofertada.setClave("UD-OFERTADA");
		ofertada.setEstatusHistorico("NO_INSCRITA");

		List<TablaCurricularAsistidaBean.FilaAsistidaDTO> resultado = TablaCurricularAsistidaBean
				.filtrarFilasReprobadasPrioritarias(Arrays.asList(ofertada, reprobada));

		assertEquals(resultado.size(), 1);
		assertEquals(resultado.get(0).getClave(), "UD-REPROBADA");
	}

	@Test
	public void exponeFirmaElParaDetalleDeFilaPrioritaria() throws Exception {
		assertEquals(TablaCurricularAsistidaBean.class
				.getMethod("detalleFilaPrioritaria", TablaCurricularAsistidaBean.FilaAsistidaDTO.class)
				.getReturnType(), String.class);
		assertEquals(TablaCurricularAsistidaBean.class
				.getMethod("reprobacionesRegistradasFilaPrioritaria", TablaCurricularAsistidaBean.FilaAsistidaDTO.class)
				.getReturnType(), String.class);
		assertEquals(TablaCurricularAsistidaBean.class
				.getMethod("situacionOportunidadesFilaPrioritaria", TablaCurricularAsistidaBean.FilaAsistidaDTO.class)
				.getReturnType(), String.class);
		assertEquals(TablaCurricularAsistidaBean.class
				.getMethod("periodoReprobacionPrioritaria", TablaCurricularAsistidaBean.FilaAsistidaDTO.class)
				.getReturnType(), String.class);
		assertEquals(TablaCurricularAsistidaBean.class
				.getMethod("calificacionReprobacionPrioritaria", TablaCurricularAsistidaBean.FilaAsistidaDTO.class)
				.getReturnType(), String.class);
		assertEquals(TablaCurricularAsistidaBean.class
				.getMethod("estadoAntecedenteRecursamiento", TablaCurricularAsistidaBean.FilaAsistidaDTO.class)
				.getReturnType(), String.class);
		assertEquals(TablaCurricularAsistidaBean.class
				.getMethod("claseEstadoAntecedenteRecursamiento", TablaCurricularAsistidaBean.FilaAsistidaDTO.class)
				.getReturnType(), String.class);
		assertEquals(TablaCurricularAsistidaBean.class
				.getMethod("reprobacionesRegistradasBreve", TablaCurricularAsistidaBean.FilaAsistidaDTO.class)
				.getReturnType(), String.class);
	}

	@Test
	public void deduplicaBajasParcialesYSeparaLasTemporalesPorTipoRegistrado() {
		InscripcionBajasDTO parcial = baja(Long.valueOf(61L), Long.valueOf(7001L), "Baja parcial");
		InscripcionBajasDTO parcialDuplicada = baja(Long.valueOf(61L), Long.valueOf(7001L), "BAJA PARCIAL");
		InscripcionBajasDTO parcialDistinta = baja(Long.valueOf(61L), Long.valueOf(7002L), "BAJA PARCIAL");
		InscripcionBajasDTO temporal = baja(Long.valueOf(62L), Long.valueOf(7003L), "Baja temporal");
		InscripcionBajasDTO temporalMismoMovimiento = baja(Long.valueOf(62L), Long.valueOf(7004L), "Baja temporal");
		InscripcionBajasDTO temporalOtroMovimiento = baja(Long.valueOf(63L), Long.valueOf(7003L), "Baja temporal");

		assertEquals(TablaCurricularAsistidaBean.filtrarBajasPorTipo(
				Arrays.asList(parcial, parcialDuplicada, parcialDistinta, temporal), "PARCIAL").size(), 1);
		assertEquals(TablaCurricularAsistidaBean.contarMovimientosBajaPorTipo(
				Arrays.asList(parcial, parcialDuplicada, parcialDistinta, temporal), "PARCIAL"), 2);
		assertEquals(TablaCurricularAsistidaBean.filtrarBajasPorTipo(
				Arrays.asList(parcial, parcialDuplicada, parcialDistinta, temporal), "TEMPORAL").size(), 1);
		temporal.setFechaInicioEvento(LocalDateTime.of(2026, 1, 12, 0, 0));
		temporal.setFechaFinEvento(LocalDateTime.of(2026, 6, 14, 0, 0));
		temporalMismoMovimiento.setFechaInicioEvento(LocalDateTime.of(2026, 1, 12, 0, 0));
		temporalMismoMovimiento.setFechaFinEvento(LocalDateTime.of(2026, 6, 14, 0, 0));
		temporalOtroMovimiento.setFechaInicioEvento(LocalDateTime.of(2026, 7, 6, 0, 0));
		temporalOtroMovimiento.setFechaFinEvento(LocalDateTime.of(2026, 12, 6, 0, 0));
		assertEquals(TablaCurricularAsistidaBean.filtrarBajasTemporalesPorMovimiento(
				Arrays.asList(temporal, temporalMismoMovimiento, temporalOtroMovimiento)).size(), 2);
	}

	@Test
	public void conservaSoloAntecedentesDeRecursamientoVerificadosPorHistorialEInscripcion() throws Exception {
		AsistenteInscripcionContextoDTO contexto = contextoConPlan();
		UnidadDecisionInscripcionDTO recursando = unidad(Long.valueOf(81L), "OB-E01", "Reprobada", "En curso");
		UnidadDecisionInscripcionDTO regularizada = unidad(Long.valueOf(82L), "OB-R02", "Acreditada", null);
		UnidadDecisionInscripcionDTO reprobadaSinRecursar = unidad(Long.valueOf(83L), "OB-P03", "Reprobada", null);
		contexto.setUnidades(Arrays.asList(recursando, regularizada, reprobadaSinRecursar));
		Map<Long, Long> reprobaciones = new HashMap<Long, Long>();
		reprobaciones.put(Long.valueOf(81L), Long.valueOf(1L));
		reprobaciones.put(Long.valueOf(82L), Long.valueOf(1L));
		reprobaciones.put(Long.valueOf(83L), Long.valueOf(1L));
		contexto.setIntentosReprobadosPorUd(reprobaciones);
		contexto.setIntentosReprobadosDisponibles(Boolean.TRUE);
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		inyectar(bean, "contexto", contexto);
		inyectar(bean, "idPersonaObjetivo", Long.valueOf(900L));
		inyectar(bean, "decisionesV2PorPrograma", new HashMap<Long, DecisionUnidadCurricularV2DTO>());
		InscripcionService inscripcionService = Mockito.mock(InscripcionService.class);
		Mockito.when(inscripcionService.obtenerProgramasMallaAlumno(Long.valueOf(900L), Long.valueOf(77L)))
				.thenReturn(Arrays.asList(historialMalla(81L, 55D, 70D, false),
						historialMalla(82L, 75D, 70D, true),
						historialMalla(83L, 55D, 70D, false)));
		inyectar(bean, "inscripcionService", inscripcionService);
		InscripcionPreviaMateriasService inscripciones = Mockito.mock(InscripcionPreviaMateriasService.class);
		Mockito.when(inscripciones.obtenerInscripcionPrevia(Long.valueOf(900L)))
				.thenReturn(Arrays.asList(inscripcionPrevia(81L)));
		inyectar(bean, "inscripcionPreviaMateriasService", inscripciones);

		List<TablaCurricularAsistidaBean.FilaAsistidaDTO> antecedentes = bean.getFilasAntecedenteRecursamientoPrioritarias();
		assertEquals(antecedentes.size(), 2);
		assertEquals(bean.getEstadoAntecedenteRecursamiento(antecedentes.get(0)), "Recursando");
		assertEquals(bean.getEstadoAntecedenteRecursamiento(antecedentes.get(1)), "Regularizada");
		assertEquals(bean.getFilasReprobadasPrioritarias().size(), 2);
	}

	@Test
	public void noPresentaOportunidadesOSustitucionesComoDatosConcluyentesSinFuente() {
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		assertEquals(bean.getConteoOportunidadesAcreditacionPrioritarias(), "N/D");
		assertFalse(bean.isOportunidadesAcreditacionDisponibles());
		assertEquals(bean.getReferenciaOportunidadesPrioritarias(), "Registro de oportunidades por UD");
		assertEquals(bean.getReferenciaSustitucionesPrioritarias(), "Sin UD optativas adicionales registradas.");
		assertTrue(bean.getReferenciaBajasParcialesPrioritarias().contains("trayectoria"));
		assertTrue(bean.getReferenciaBajasTemporalesPrioritarias().contains("Autorizadas y aplicadas"));
		assertTrue(bean.getReferenciaBajasTemporalesPrioritarias().contains("evento"));
	}

	@Test
	public void separaAdeudosPendientesDeAntecedentesDeRecursamiento() throws Exception {
		AsistenteInscripcionContextoDTO contexto = contextoConPlan();
		UnidadDecisionInscripcionDTO recursando = unidad(Long.valueOf(91L), "UD-REC", "Reprobada", "En curso");
		UnidadDecisionInscripcionDTO pendienteSinRecursar = unidad(Long.valueOf(92L), "UD-PEN", "Reprobada", null);
		UnidadDecisionInscripcionDTO otraPendiente = unidad(Long.valueOf(93L), "UD-OTR", "Reprobada", null);
		contexto.setUnidades(Arrays.asList(recursando, pendienteSinRecursar, otraPendiente));
		Map<Long, Long> reprobaciones = new HashMap<Long, Long>();
		reprobaciones.put(Long.valueOf(91L), Long.valueOf(1L));
		reprobaciones.put(Long.valueOf(92L), Long.valueOf(1L));
		reprobaciones.put(Long.valueOf(93L), Long.valueOf(1L));
		contexto.setIntentosReprobadosPorUd(reprobaciones);
		contexto.setIntentosReprobadosDisponibles(Boolean.TRUE);
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		inyectar(bean, "contexto", contexto);
		inyectar(bean, "idPersonaObjetivo", Long.valueOf(901L));
		inyectar(bean, "decisionesV2PorPrograma", new HashMap<Long, DecisionUnidadCurricularV2DTO>());
		InscripcionService inscripcionService = Mockito.mock(InscripcionService.class);
		Mockito.when(inscripcionService.obtenerProgramasMallaAlumno(Long.valueOf(901L), Long.valueOf(77L)))
				.thenReturn(Arrays.asList(historialMalla(91L, 55D, 70D, false),
						historialMalla(92L, 55D, 70D, false),
						historialMalla(93L, 55D, 70D, false)));
		inyectar(bean, "inscripcionService", inscripcionService);
		InscripcionPreviaMateriasService inscripciones = Mockito.mock(InscripcionPreviaMateriasService.class);
		Mockito.when(inscripciones.obtenerInscripcionPrevia(Long.valueOf(901L)))
				.thenReturn(Arrays.asList(inscripcionPrevia(91L)));
		inyectar(bean, "inscripcionPreviaMateriasService", inscripciones);

		assertEquals(bean.getFilasReprobadasPrioritarias().size(), 3);
		assertEquals(bean.getFilasAntecedenteRecursamientoPrioritarias().size(), 1);
		assertEquals(bean.getFilasAntecedenteRecursamientoPrioritarias().get(0).getClave(), "UD-REC");
		assertEquals(bean.getConteoOportunidadesAcreditacionPrioritarias(), "N/D");
	}

	@Test
	public void noConfundeNoInscritaConRecursamiento() throws Exception {
		AsistenteInscripcionContextoDTO contexto = contextoConPlan();
		UnidadDecisionInscripcionDTO pendienteUno = unidad(Long.valueOf(111L), "UD-P01", "Reprobada", "NO_INSCRITA");
		UnidadDecisionInscripcionDTO pendienteDos = unidad(Long.valueOf(112L), "UD-P02", "Reprobada", "NO_INSCRITA");
		UnidadDecisionInscripcionDTO pendienteTres = unidad(Long.valueOf(113L), "UD-P03", "Reprobada", "NO_INSCRITA");
		UnidadDecisionInscripcionDTO regularizada = unidad(Long.valueOf(114L), "UD-REG", "Acreditada", null);
		contexto.setUnidades(Arrays.asList(pendienteUno, pendienteDos, pendienteTres, regularizada));
		Map<Long, Long> reprobaciones = new HashMap<Long, Long>();
		reprobaciones.put(Long.valueOf(111L), Long.valueOf(1L));
		reprobaciones.put(Long.valueOf(112L), Long.valueOf(1L));
		reprobaciones.put(Long.valueOf(113L), Long.valueOf(1L));
		reprobaciones.put(Long.valueOf(114L), Long.valueOf(1L));
		contexto.setIntentosReprobadosPorUd(reprobaciones);
		contexto.setIntentosReprobadosDisponibles(Boolean.TRUE);
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		inyectar(bean, "contexto", contexto);
		inyectar(bean, "idPersonaObjetivo", Long.valueOf(902L));
		inyectar(bean, "decisionesV2PorPrograma", new HashMap<Long, DecisionUnidadCurricularV2DTO>());
		InscripcionService inscripcionService = Mockito.mock(InscripcionService.class);
		Mockito.when(inscripcionService.obtenerProgramasMallaAlumno(Long.valueOf(902L), Long.valueOf(77L)))
				.thenReturn(Arrays.asList(historialMalla(111L, 55D, 70D, false),
						historialMalla(112L, 55D, 70D, false),
						historialMalla(113L, 55D, 70D, false),
						historialMalla(114L, 75D, 70D, true)));
		inyectar(bean, "inscripcionService", inscripcionService);
		InscripcionPreviaMateriasService inscripciones = Mockito.mock(InscripcionPreviaMateriasService.class);
		Mockito.when(inscripciones.obtenerInscripcionPrevia(Long.valueOf(902L))).thenReturn(Arrays.asList());
		inyectar(bean, "inscripcionPreviaMateriasService", inscripciones);

		assertEquals(bean.getFilasReprobadasPrioritarias().size(), 3);
		assertEquals(bean.getFilasAntecedenteRecursamientoPrioritarias().size(), 1);
		assertEquals(bean.getEstadoAntecedenteRecursamiento(
				bean.getFilasAntecedenteRecursamientoPrioritarias().get(0)), "Regularizada");
	}

	@Test
	public void muestraPeriodoCalificacionYRecursamientosDesdeEventosDelHistorial() throws Exception {
		AsistenteInscripcionContextoDTO contexto = contextoConPlan();
		contexto.setUnidades(Arrays.asList(unidad(Long.valueOf(121L), "CSNPD", "Acreditada", null)));
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		inyectar(bean, "contexto", contexto);
		inyectar(bean, "idPersonaObjetivo", Long.valueOf(903L));
		inyectar(bean, "decisionesV2PorPrograma", new HashMap<Long, DecisionUnidadCurricularV2DTO>());
		InscripcionService inscripcionService = Mockito.mock(InscripcionService.class);
		Mockito.when(inscripcionService.obtenerProgramasMallaAlumno(Long.valueOf(903L), Long.valueOf(77L)))
				.thenReturn(Arrays.asList(historialMalla(121L, 80D, 70D, true)));
		inyectar(bean, "inscripcionService", inscripcionService);
		GrupoParticipanteService grupoParticipanteService = Mockito.mock(GrupoParticipanteService.class);
		Mockito.when(grupoParticipanteService.getParticipanteByActaCerradaYconstancia2(Long.valueOf(903L)))
				.thenReturn(Arrays.asList(evento("CSNPD", "2026-1", 55D, "ORD"),
						evento("CSNPD", "2026-2", 80D, "REC")));
		inyectar(bean, "grupoParticipanteService", grupoParticipanteService);

		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = bean.getFilasAntecedenteRecursamientoPrioritarias().get(0);
		assertEquals(bean.getEstadoAntecedenteRecursamiento(fila), "Regularizada");
		assertEquals(bean.getPeriodoAntecedenteRecursamiento(fila), "2026-2");
		assertEquals(bean.getCalificacionAntecedenteRecursamiento(fila), "80");
		assertEquals(bean.getRecursamientosAntecedenteRecursamiento(fila), "1 de 2");
	}

	@Test
	public void conservaCalificacionTextualCuandoElHistorialNoPoblaCalificacionFinal() throws Exception {
		AsistenteInscripcionContextoDTO contexto = contextoConPlan();
		contexto.setUnidades(Arrays.asList(unidad(Long.valueOf(122L), "CSNPD", "Acreditada", null)));
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		inyectar(bean, "contexto", contexto);
		inyectar(bean, "idPersonaObjetivo", Long.valueOf(904L));
		inyectar(bean, "decisionesV2PorPrograma", new HashMap<Long, DecisionUnidadCurricularV2DTO>());
		InscripcionService inscripcionService = Mockito.mock(InscripcionService.class);
		Mockito.when(inscripcionService.obtenerProgramasMallaAlumno(Long.valueOf(904L), Long.valueOf(77L)))
				.thenReturn(Arrays.asList(historialMalla(122L, 80D, 70D, true)));
		inyectar(bean, "inscripcionService", inscripcionService);
		EventoConstanciaDTO evento = evento("CSNPD", "2026-1", 80D, "REC");
		evento.setCalificacionFinal(null);
		GrupoParticipanteService grupoParticipanteService = Mockito.mock(GrupoParticipanteService.class);
		Mockito.when(grupoParticipanteService.getParticipanteByActaCerradaYconstancia2(Long.valueOf(904L)))
				.thenReturn(Arrays.asList(evento));
		inyectar(bean, "grupoParticipanteService", grupoParticipanteService);

		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = bean.getFilasAntecedenteRecursamientoPrioritarias().get(0);
		assertEquals(bean.getCalificacionAntecedenteRecursamiento(fila), "80");
	}

	@Test
	public void muestraUltimoPeriodoYCalificacionDelEventoReprobadoPendiente() throws Exception {
		AsistenteInscripcionContextoDTO contexto = contextoConPlan();
		contexto.setUnidades(Arrays.asList(unidad(Long.valueOf(123L), "CCVP", "Reprobada", null)));
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		inyectar(bean, "contexto", contexto);
		inyectar(bean, "idPersonaObjetivo", Long.valueOf(905L));
		inyectar(bean, "decisionesV2PorPrograma", new HashMap<Long, DecisionUnidadCurricularV2DTO>());
		EventoConstanciaDTO primerIntento = evento("CCVP", "2025-2", 45D, "ORD");
		primerIntento.setTipoConstancia(Integer.valueOf(0));
		EventoConstanciaDTO ultimoIntento = evento("CCVP", "2026-1", 55D, "ORD");
		ultimoIntento.setTipoConstancia(Integer.valueOf(0));
		GrupoParticipanteService grupoParticipanteService = Mockito.mock(GrupoParticipanteService.class);
		Mockito.when(grupoParticipanteService.getParticipanteByActaCerradaYconstancia2(Long.valueOf(905L)))
				.thenReturn(Arrays.asList(primerIntento, ultimoIntento));
		inyectar(bean, "grupoParticipanteService", grupoParticipanteService);

		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = bean.getFilasReprobadasPrioritarias().get(0);
		assertEquals(bean.getPeriodoReprobacionPrioritaria(fila), "2026-1");
		assertEquals(bean.getCalificacionReprobacionPrioritaria(fila), "55");
	}

	@Test
	public void cuentaOportunidadesPorEventosComputablesYLaInscripcionActual() throws Exception {
		AsistenteInscripcionContextoDTO contexto = contextoConPlan();
		contexto.setUnidades(Arrays.asList(unidad(Long.valueOf(124L), "CCVP", "Reprobada", "En curso")));
		TablaCurricularAsistidaBean bean = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
		inyectar(bean, "contexto", contexto);
		inyectar(bean, "idPersonaObjetivo", Long.valueOf(906L));
		inyectar(bean, "decisionesV2PorPrograma", new HashMap<Long, DecisionUnidadCurricularV2DTO>());
		EventoConstanciaDTO reprobada = evento("CCVP", "2026-1", 55D, "ORD");
		reprobada.setTipoConstancia(Integer.valueOf(0));
		EventoConstanciaDTO bajaAutorizada = evento("CCVP", "2026-1", 666D, "REC");
		bajaAutorizada.setTipoConstancia(Integer.valueOf(0));
		GrupoParticipanteService grupoParticipanteService = Mockito.mock(GrupoParticipanteService.class);
		Mockito.when(grupoParticipanteService.getParticipanteByActaCerradaYconstancia2(Long.valueOf(906L)))
				.thenReturn(Arrays.asList(reprobada, bajaAutorizada));
		inyectar(bean, "grupoParticipanteService", grupoParticipanteService);
		InscripcionPreviaMateriasService inscripciones = Mockito.mock(InscripcionPreviaMateriasService.class);
		Mockito.when(inscripciones.obtenerInscripcionPrevia(Long.valueOf(906L)))
				.thenReturn(Arrays.asList(inscripcionPrevia(124L)));
		inyectar(bean, "inscripcionPreviaMateriasService", inscripciones);

		TablaCurricularAsistidaBean.FilaAsistidaDTO fila = bean.getFilasOportunidadesAcreditacionPrioritarias().get(0);
		assertEquals(bean.getConteoOportunidadesAcreditacionPrioritarias(), "1");
		assertEquals(bean.getOportunidadesUtilizadasFilaPrioritaria(fila), "2 de 3");
		assertEquals(bean.getSituacionOportunidadesFilaPrioritaria(fila), "Segunda oportunidad en curso");
	}

	private UnidadDecisionInscripcionDTO unidad(Long id, String clave, String historico, String periodo) {
		UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
		unidad.setUdId(id);
		unidad.setClave(clave);
		unidad.setNombre("Unidad " + clave);
		unidad.setEstatusHistorico(historico);
		unidad.setEstatusPeriodo(periodo);
		unidad.setOfertada(Boolean.TRUE);
		return unidad;
	}

	private AsistenteInscripcionContextoDTO contextoConPlan() {
		AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
		InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
		persona.setIdPlan(Long.valueOf(77L));
		InscripcionContextoDTO contextoBase = new InscripcionContextoDTO();
		contextoBase.setInscripcionPersona(persona);
		contexto.setContextoBase(contextoBase);
		return contexto;
	}

	private MallaAlumnoProgramaDTO historialMalla(Long idPrograma, Double calificacion, Double minima,
			boolean regularizada) {
		MallaAlumnoProgramaDTO historial = new MallaAlumnoProgramaDTO();
		historial.setIdPrograma(idPrograma);
		historial.setCalificacionFinal(calificacion);
		historial.setCalificacionMinAprobatoria(minima);
		historial.setRegularizada(Boolean.valueOf(regularizada));
		return historial;
	}

	private InscripcionPreviaMateriasDTO inscripcionPrevia(Long idPrograma) {
		InscripcionPreviaMateriasDTO inscripcion = new InscripcionPreviaMateriasDTO();
		inscripcion.setIdPrograma(idPrograma);
		return inscripcion;
	}

	private EventoConstanciaDTO evento(String clave, String periodo, Double calificacion, String tipoEvaluacion) {
		EventoConstanciaDTO evento = new EventoConstanciaDTO();
		evento.setClave(clave);
		evento.setPeriodo(periodo);
		evento.setCalificacionFinal(calificacion);
		evento.setCalificacion(String.valueOf(calificacion));
		evento.setTipoEvaluacion(tipoEvaluacion);
		return evento;
	}

	private void inyectar(Object destino, String nombre, Object valor) throws Exception {
		Class<?> tipo = destino.getClass();
		Field campo = null;
		while (tipo != null && campo == null) {
			try {
				campo = tipo.getDeclaredField(nombre);
			} catch (NoSuchFieldException ex) {
				tipo = tipo.getSuperclass();
			}
		}
		if (campo == null) throw new NoSuchFieldException(nombre);
		campo.setAccessible(true);
		campo.set(destino, valor);
	}

	private InscripcionBajasDTO baja(Long idPrograma, Long idBaja, String tipo) {
		InscripcionBajasDTO baja = new InscripcionBajasDTO();
		baja.setIdPrograma(idPrograma);
		baja.setIdBaja(idBaja);
		baja.setTipoBaja(tipo);
		return baja;
	}

	private TrazaReglaAplicadaV2DTO trazaCausal(CodigoReglaCurricularV2 regla) {
		TrazaReglaAplicadaV2DTO traza = new TrazaReglaAplicadaV2DTO();
		traza.setCodigoRegla(regla);
		traza.setResultado("SITUACION_ACADEMICA_IRREGULAR");
		return traza;
	}
}
