package mx.gob.sedesol.basegestor.service.impl.gestionescolar;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.IntentosAsignaturasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoAcademicoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionBajasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasReprobadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasCursadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ProyeccionSiguientePeriodoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.inscripcion.InscripcionPreviaMateriasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoUnidadCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.UnidadEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.PeriodoTrayectoriaV2DTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ContextoEvaluacionCurricularV2Adapter;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.EvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.gestionescolar.InscripcionService;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.ContextoEvaluacionCurricularV2AdapterImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.EvaluacionCurricularV2ServiceImpl;

public class AsistenteInscripcionPrioridadesTest {

    @Test
	public void creditosAcumuladosConsideranSoloOchoOptativasRequeridas() throws Exception {
		AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
		EstadoAcademicoDTO estado = new EstadoAcademicoDTO();
		List<InscripcionMateriasCursadasDTO> cursadas = new ArrayList<InscripcionMateriasCursadasDTO>();
		for (int indice = 1; indice <= 9; indice++) {
			InscripcionMateriasCursadasDTO optativa = new InscripcionMateriasCursadasDTO();
			optativa.setClavePrograma("OPT-" + indice);
			optativa.setTipoPrograma("Optativa");
			optativa.setCreditos(Integer.valueOf(6));
			optativa.setEstatusAprobacion(Integer.valueOf(1));
			cursadas.add(optativa);
		}
		estado.setMateriasCursadas(cursadas);

		Method metodo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
				"calcularCreditosAcumulados", EstadoAcademicoDTO.class, Integer.TYPE);
		metodo.setAccessible(true);
		assertEquals(((Integer) metodo.invoke(servicio, estado, Integer.valueOf(8))).intValue(), 48);
	}

	@Test
    public void usaFechaInyectableParaLaMismaVentanaOperativaDelSimuladorYSituacion() throws Exception {
        final Date fechaVentana = new Date(1770000000000L);
        ServicioConFechaFija servicio = new ServicioConFechaFija(fechaVentana);
        InscripcionService inscripcion = Mockito.mock(InscripcionService.class);
        InscripcionContextoDTO contexto = new InscripcionContextoDTO();
        InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
        persona.setIdPlan(Long.valueOf(10L));
        persona.setIdConvocatoria(Long.valueOf(20L));
        contexto.setInscripcionPersona(persona);
        inyectar(servicio, "inscripcionService", inscripcion);

        Mockito.when(inscripcion.obtenerMateriasPorPeriodoInscripcion(Long.valueOf(10L), fechaVentana, Long.valueOf(20L)))
                .thenReturn(Collections.singletonList(new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO()));
        Method oferta = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("tieneOfertaVigenteReal", InscripcionContextoDTO.class);
        oferta.setAccessible(true);
        assertTrue(((Boolean) oferta.invoke(servicio, contexto)).booleanValue());

        Mockito.when(inscripcion.obtenerMateriasPorPeriodoInscripcion(Long.valueOf(10L), fechaVentana, Long.valueOf(20L)))
                .thenReturn(Collections.<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO>emptyList());
        assertTrue(!((Boolean) oferta.invoke(servicio, contexto)).booleanValue());
    }

    @Test
    public void duranteCursamientoConsultaLaOfertaPublicadaDelSiguientePeriodo() throws Exception {
        final Date fechaVentana = new Date(1770000000000L);
        ServicioConFechaFija servicio = new ServicioConFechaFija(fechaVentana);
        InscripcionService inscripcion = Mockito.mock(InscripcionService.class);
        InscripcionContextoDTO contexto = new InscripcionContextoDTO();
        InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
        persona.setIdPlan(Long.valueOf(10L));
        persona.setIdConvocatoria(Long.valueOf(20L));
        contexto.setInscripcionPersona(persona);
        inyectar(servicio, "inscripcionService", inscripcion);

        mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO sexta =
                new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO();
        sexta.setClavePrograma("UD-S6");
        Mockito.when(inscripcion.obtenerMateriasPorSiguientePeriodoInscripcion(Long.valueOf(10L), fechaVentana,
                Long.valueOf(20L))).thenReturn(Collections.singletonList(sexta));

        Method oferta = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "obtenerOfertaReferenciaSiguientePeriodo", InscripcionContextoDTO.class);
        oferta.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> resultado =
                (List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO>) oferta.invoke(servicio, contexto);

        assertEquals(resultado.size(), 1);
        assertEquals(resultado.get(0).getClavePrograma(), "UD-S6");
        Mockito.verify(inscripcion).obtenerMateriasPorSiguientePeriodoInscripcion(Long.valueOf(10L), fechaVentana,
                Long.valueOf(20L));
    }

    @Test
	public void ofertaDeProyeccionConQuintoEnCursoIncluyeSextoYPendientesParesNoAcreditados()
            throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        InscripcionContextoDTO contexto = new InscripcionContextoDTO();
        EstadoAcademicoDTO estado = new EstadoAcademicoDTO();
        InscripcionMateriasCursadasDTO aprobada = new InscripcionMateriasCursadasDTO();
        aprobada.setIdPrograma(Long.valueOf(2L));
        aprobada.setClavePrograma("UD-S2");
        aprobada.setEstatusAprobacion(Integer.valueOf(1));
        estado.setMateriasCursadas(Collections.singletonList(aprobada));
        contexto.setEstadoAcademico(estado);

        List<InscripcionPreviaMateriasDTO> cargaVigente = Collections.singletonList(materiaEnCurso(5L, "UD-S5"));
        cargaVigente.get(0).setSemestre("5");
        AsistenteInscripcionContextoDTO contextoAsistente = contextoConReferenciaCinco();
		List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> oferta = Arrays.asList(
				materiaOferta(1L, "UD-S1", "Semestre 1"),
				materiaOferta(2L, "UD-S2", "Semestre 2"),
				materiaOferta(3L, "UD-S3", "Semestre 3"),
				materiaOferta(4L, "UD-S4", "Semestre 4"),
				materiaOferta(5L, "UD-S5", "Semestre 5"),
				materiaOferta(6L, "UD-S6", "Semestre 6"),
				materiaOferta(7L, "UD-S7", "Semestre 7"));
        for (mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO materia : oferta) {
            materia.setPeriodoAcademico("2027-1");
        }

        Method filtro = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "filtrarOfertaReferenciaSiguientePeriodo", List.class, InscripcionContextoDTO.class, List.class,
                AsistenteInscripcionContextoDTO.class);
        filtro.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> resultado =
                (List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO>) filtro.invoke(
                        servicio, oferta, contexto, cargaVigente, contextoAsistente);

		assertEquals(resultado.size(), 2);
		assertEquals(resultado.get(0).getClavePrograma(), "UD-S6");
		assertEquals(resultado.get(1).getClavePrograma(), "UD-S4");
		assertTrue(!contieneClave(resultado, "UD-S1"));
		assertTrue(!contieneClave(resultado, "UD-S3"));
		assertTrue(!contieneClave(resultado, "UD-S5"));
		assertTrue(!contieneClave(resultado, "UD-S7"));
    }

    @Test
    public void ofertaDeReferenciaSinCargaVigenteUsaElSemestreDeReferenciaDisponible() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> oferta = Arrays.asList(
                ofertaPeriodo(51L, "UD-S5", "Semestre 5"), ofertaPeriodo(61L, "UD-S6", "Semestre 6"));

        List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> resultado = filtrarOferta(
                servicio, oferta, new InscripcionContextoDTO(), Collections.<InscripcionPreviaMateriasDTO>emptyList(),
                contextoConReferenciaCinco());

        assertEquals(resultado.size(), 1);
        assertEquals(resultado.get(0).getClavePrograma(), "UD-S5");
    }

    @Test
    public void ofertaDeReferenciaSinCargaVigenteNoMezclaSemestresDeOtraParidad() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> oferta = Arrays.asList(
                ofertaPeriodo(41L, "UD-S4", "Semestre 4"), ofertaPeriodo(51L, "UD-S5", "Semestre 5"));

        List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> resultado = filtrarOferta(
                servicio, oferta, new InscripcionContextoDTO(), Collections.<InscripcionPreviaMateriasDTO>emptyList(),
                contextoConReferenciaCinco());

        assertEquals(resultado.size(), 1);
        assertTrue(!contieneClave(resultado, "UD-S4"));
        assertTrue(contieneClave(resultado, "UD-S5"));
    }

    @Test
    public void ofertaDeReferenciaConAccesoQuintoPendienteEntregaLaUdAlMotorParaQueLaBloquee() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> oferta = Collections.singletonList(
                ofertaPeriodo(51L, "UD-S5", "Semestre 5"));

        List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> resultado = filtrarOferta(
                servicio, oferta, new InscripcionContextoDTO(), Collections.<InscripcionPreviaMateriasDTO>emptyList(),
                contextoConReferenciaCinco());

        assertEquals(resultado.size(), 1);
        assertEquals(resultado.get(0).getClavePrograma(), "UD-S5");
    }

    @Test
    public void cuentaIntentosPorIdentidadDeUdSinDuplicarPersonasNiUnidades() {
        IntentosAsignaturasDTO primera = intento(100L, 2L);
        IntentosAsignaturasDTO segunda = intento(200L, 1L);
        IntentosAsignaturasDTO actualizacionMismaUd = intento(100L, 2L);

        Map<Long, Long> resultado = AsistenteInscripcionServiceImpl
                .mapearIntentosReprobadosPorUd(Arrays.asList(primera, segunda, actualizacionMismaUd));

        assertEquals(resultado.size(), 2);
        assertEquals(resultado.get(100L), Long.valueOf(2L));
        assertEquals(resultado.get(200L), Long.valueOf(1L));
    }

    @Test
    public void noRelacionaRecursamientoSoloPorNombreCoincidente() {
        assertEquals(AsistenteInscripcionServiceImpl.coincideUnidadReinscrita(Long.valueOf(200L), "UD-200",
                Collections.singleton(Long.valueOf(100L)), new HashSet<String>()), false);
        assertEquals(AsistenteInscripcionServiceImpl.coincideUnidadReinscrita(null, "UD-200",
                Collections.<Long>emptySet(), Collections.<String>emptySet()), false);
    }

    @Test
    public void relacionaRecursamientoPorIdOClaveCurricularVerificable() {
        assertEquals(AsistenteInscripcionServiceImpl.coincideUnidadReinscrita(Long.valueOf(100L), "OTRA",
                Collections.singleton(Long.valueOf(100L)), Collections.<String>emptySet()), true);
        assertEquals(AsistenteInscripcionServiceImpl.coincideUnidadReinscrita(Long.valueOf(200L), "UD-100",
                Collections.<Long>emptySet(), Collections.singleton("UD-100")), true);
    }

    @Test
    public void bajaTemporalNoOcultaUnaReprobadaPeroLaParcialDeLaMismaUdSi() {
        InscripcionMateriasReprobadasDTO reprobada = new InscripcionMateriasReprobadasDTO();
        reprobada.setIdPrograma(Long.valueOf(100L));
        reprobada.setClavePrograma("UD-100");

        assertEquals(AsistenteInscripcionServiceImpl.bajaParcialAfectaReprobada(reprobada,
                baja(Long.valueOf(1L), Long.valueOf(100L), "Baja temporal")), false);
        assertEquals(AsistenteInscripcionServiceImpl.bajaParcialAfectaReprobada(reprobada,
                baja(Long.valueOf(2L), Long.valueOf(100L), "Baja parcial")), true);
    }

    @Test
    public void copiaExpectativaNoMutaContextoRegistradoNiComparteUnidades() {
        ContextoEvaluacionCurricularV2DTO original = new ContextoEvaluacionCurricularV2DTO();
        UnidadEvaluacionCurricularV2DTO unidad = new UnidadEvaluacionCurricularV2DTO();
        unidad.setIdPrograma(Long.valueOf(10L));
        unidad.setEstado(EstadoUnidadCurricularV2.EN_CURSO);
        original.getUnidades().add(unidad);

        ContextoEvaluacionCurricularV2DTO primero = AsistenteInscripcionServiceImpl.copiarContextoExpectativa(original);
        ContextoEvaluacionCurricularV2DTO segundo = AsistenteInscripcionServiceImpl.copiarContextoExpectativa(original);
        primero.getUnidades().get(0).setEstado(EstadoUnidadCurricularV2.ACREDITADA);
        segundo.getUnidades().get(0).setEstado(EstadoUnidadCurricularV2.REPROBADA);

        assertEquals(original.getUnidades().get(0).getEstado(), EstadoUnidadCurricularV2.EN_CURSO);
        assertEquals(primero.getUnidades().get(0).getEstado(), EstadoUnidadCurricularV2.ACREDITADA);
        assertEquals(segundo.getUnidades().get(0).getEstado(), EstadoUnidadCurricularV2.REPROBADA);
    }

    @Test
    public void expectativaSinUdEnCursoConservaReferenciaYNoConstruyeHipotesis() throws Exception {
        ResultadoEvaluacionCurricularV2DTO resultado = resultado("REGULAR");
        ProyeccionSiguientePeriodoDTO proyeccion = invocarExpectativa(base(), resultado, false);
        assertEquals(proyeccion.getEscenarios().size(), 1);
        assertTrue(proyeccion.getResumen().contains("No hay UD en curso verificables"));
        assertEquals(proyeccion.getEscenarios().get(0).getResultadoHipotetico(), "REGULAR");
    }

    @Test
    public void expectativaAnteErrorV2NoUsaConclusionesLegacy() throws Exception {
        ProyeccionSiguientePeriodoDTO proyeccion = invocarExpectativa(base(), null, true);
        EscenarioProyeccionDTO escenario = proyeccion.getEscenarios().get(0);
        assertEquals(escenario.getResultadoHipotetico(), "NO_DETERMINADO");
        assertTrue(escenario.getRecomendaciones().get(0).contains("no pudo completarse"));
    }

    @Test
    public void expectativaRepetidaEsDeterministaYNoMutaBase() throws Exception {
        ContextoEvaluacionCurricularV2DTO base = base();
        ResultadoEvaluacionCurricularV2DTO resultado = resultado("IRREGULAR");
        ProyeccionSiguientePeriodoDTO primera = invocarExpectativa(base, resultado, false);
        ProyeccionSiguientePeriodoDTO segunda = invocarExpectativa(base, resultado, false);
        assertEquals(primera.getEscenarios().get(0).getResultadoHipotetico(), segunda.getEscenarios().get(0).getResultadoHipotetico());
        assertEquals(base.getUnidades().get(0).getEstado(), EstadoUnidadCurricularV2.EN_CURSO);
    }

    @Test
    public void expectativaConMotorYAdaptadorRealesActivaRn64AlPasarDeTresACuatroReprobadas() throws Exception {
        AsistenteInscripcionContextoDTO contexto = contextoExpectativaReal(3, false);
        ProyeccionSiguientePeriodoDTO proyeccion = invocarExpectativaReal(contexto, materiaEnCurso(104L, "UD-104"));

        assertEquals(proyeccion.getEscenarios().size(), 3);
        assertEquals(proyeccion.getEscenarios().get(0).getReprobadasVigentes(), Integer.valueOf(3));
        assertEquals(proyeccion.getEscenarios().get(1).getReprobadasVigentes(), Integer.valueOf(3));
        assertEquals(proyeccion.getEscenarios().get(2).getReprobadasVigentes(), Integer.valueOf(4));
        assertEquals(proyeccion.getEscenarios().get(2).getCargaMaximaNormativa(), Integer.valueOf(6));
        assertEquals(contexto.getUnidades().get(3).getEstatusHistorico(), "En curso");
    }

    @Test
    public void expectativaConMotorYAdaptadorRealesDesactivaRn64SinRecuperarRegularidadPorAdeudo() throws Exception {
        AsistenteInscripcionContextoDTO contexto = contextoExpectativaReal(4, true);
        ProyeccionSiguientePeriodoDTO proyeccion = invocarExpectativaReal(contexto, materiaEnCurso(104L, "UD-104"));

        assertEquals(proyeccion.getEscenarios().get(0).getReprobadasVigentes(), Integer.valueOf(4));
        assertEquals(proyeccion.getEscenarios().get(1).getReprobadasVigentes(), Integer.valueOf(3));
        assertEquals(proyeccion.getEscenarios().get(1).getResultadoHipotetico(), "IRREGULAR");
        assertEquals(contexto.getUnidades().get(3).getEstatusHistorico(), "Reprobada");
    }

    @Test
    public void expectativaSeleccionadaReevaluaConjuntoDeResultadosSinMutarLaBase() throws Exception {
        AsistenteInscripcionContextoDTO contexto = contextoExpectativaReal(3, false);
        ProyeccionSiguientePeriodoDTO proyeccion = invocarExpectativaSeleccionadaReal(contexto,
                materiaEnCurso(104L, "UD-104"), Collections.singleton(Long.valueOf(104L)));

        assertEquals(proyeccion.getEscenarios().size(), 3);
        assertEquals(proyeccion.getEscenarios().get(1).getReprobadasVigentes(), Integer.valueOf(3));
        assertEquals(proyeccion.getEscenarios().get(2).getReprobadasVigentes(), Integer.valueOf(4));
        assertEquals(contexto.getUnidades().get(3).getEstatusHistorico(), "En curso");
    }

    @Test
    public void proyeccionRespetaRestriccionV2DeRegularizacionSinAgregarUdsNuevas() throws Exception {
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setUnidades(Arrays.asList(
                unidadReal(1L, "R-01", "Reprobada", 2),
                unidadReal(2L, "R-02", "Reprobada", 2),
                unidadReal(3L, "R-03", "Reprobada", 3),
                unidadReal(4L, "R-04", "Reprobada", 3),
                unidadReal(5L, "N-01", "No inscrita", 4)));
        ContextoEvaluacionCurricularV2DTO contextoV2 = new ContextoEvaluacionCurricularV2DTO();
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        EvaluacionCargaAcademicaV2DTO carga = new EvaluacionCargaAcademicaV2DTO();
        carga.setCargaMinimaNormativa(Integer.valueOf(3));
        carga.setCargaMaximaNormativa(Integer.valueOf(6));
        carga.setAplicaRn64(Boolean.TRUE);
        resultado.setEvaluacionCargaAcademica(carga);
        for (long id = 1; id <= 5; id++) {
            DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
            decision.setIdPrograma(Long.valueOf(id));
            decision.setHabilitada(Boolean.TRUE);
            decision.setPrioritaria(Boolean.valueOf(id < 5));
            resultado.getDecisiones().add(decision);
        }
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        ContextoEvaluacionCurricularV2Adapter adaptador = Mockito.mock(ContextoEvaluacionCurricularV2Adapter.class);
        EvaluacionCurricularV2Service evaluador = Mockito.mock(EvaluacionCurricularV2Service.class);
        Mockito.when(adaptador.construirDesdeAsistente(contexto)).thenReturn(contextoV2);
        Mockito.when(evaluador.evaluarSombra(contextoV2)).thenReturn(resultado);
        inyectar(servicio, "contextoEvaluacionCurricularV2Adapter", adaptador);
        inyectar(servicio, "evaluacionCurricularV2Service", evaluador);
        Method metodo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("construirEscenarios", AsistenteInscripcionContextoDTO.class);
        metodo.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<EscenarioCargaDTO> escenarios = (List<EscenarioCargaDTO>) metodo.invoke(servicio, contexto);

        assertTrue(!escenarios.isEmpty());
        for (EscenarioCargaDTO escenario : escenarios) assertTrue(!escenario.getUnidadesIds().contains(Long.valueOf(5L)));
        assertEquals(escenarios.get(escenarios.size() - 1).getUnidadesIds().size(), 4);
    }

    @Test
    public void expectativaCuentaUdsDistintasYConservaElMismoUniversoEnAmbosEscenarios() throws Exception {
        ContextoEvaluacionCurricularV2DTO base = base();
        ResultadoEvaluacionCurricularV2DTO resultado = resultado("IRREGULAR");
        DecisionUnidadCurricularV2DTO primera = new DecisionUnidadCurricularV2DTO();
        primera.setIdPrograma(Long.valueOf(1L));
        primera.setHabilitada(Boolean.TRUE);
        resultado.getDecisiones().add(primera);
        DecisionUnidadCurricularV2DTO segunda = new DecisionUnidadCurricularV2DTO();
        segunda.setIdPrograma(Long.valueOf(20L));
        segunda.setHabilitada(Boolean.FALSE);
        resultado.getDecisiones().add(segunda);
        DecisionUnidadCurricularV2DTO duplicada = new DecisionUnidadCurricularV2DTO();
        duplicada.setIdPrograma(Long.valueOf(20L));
        duplicada.setHabilitada(Boolean.FALSE);
        resultado.getDecisiones().add(duplicada);

        ProyeccionSiguientePeriodoDTO proyeccion = invocarExpectativa(base, resultado, false);
        for (EscenarioProyeccionDTO escenario : proyeccion.getEscenarios()) {
            assertEquals(escenario.getMateriasEvaluadas(), Integer.valueOf(2));
            assertEquals(Integer.valueOf(escenario.getMateriasHabilitadas().intValue()
                    + escenario.getMateriasBloqueadas().intValue()), escenario.getMateriasEvaluadas());
        }
    }

    @Test
    public void proyeccionNoIncluyeUnaUdEnCursoSinHipotesisDeResultado() throws Exception {
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setUnidades(Arrays.asList(
                unidadReal(1L, "PENDIENTE", "Reprobada", 3),
                unidadReal(2L, "CURSO", "En curso", 3),
                unidadReal(3L, "NUEVA", "No inscrita", 4)));
        ContextoEvaluacionCurricularV2DTO contextoV2 = new ContextoEvaluacionCurricularV2DTO();
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        EvaluacionCargaAcademicaV2DTO carga = new EvaluacionCargaAcademicaV2DTO();
        carga.setCargaMinimaNormativa(Integer.valueOf(1));
        carga.setCargaMaximaNormativa(Integer.valueOf(3));
        resultado.setEvaluacionCargaAcademica(carga);
        for (long id = 1; id <= 3; id++) {
            DecisionUnidadCurricularV2DTO decision = new DecisionUnidadCurricularV2DTO();
            decision.setIdPrograma(Long.valueOf(id));
            decision.setHabilitada(Boolean.TRUE);
            decision.setPrioritaria(Boolean.valueOf(id == 1));
            resultado.getDecisiones().add(decision);
        }
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        ContextoEvaluacionCurricularV2Adapter adaptador = Mockito.mock(ContextoEvaluacionCurricularV2Adapter.class);
        EvaluacionCurricularV2Service evaluador = Mockito.mock(EvaluacionCurricularV2Service.class);
        Mockito.when(adaptador.construirDesdeAsistente(contexto)).thenReturn(contextoV2);
        Mockito.when(evaluador.evaluarSombra(contextoV2)).thenReturn(resultado);
        inyectar(servicio, "contextoEvaluacionCurricularV2Adapter", adaptador);
        inyectar(servicio, "evaluacionCurricularV2Service", evaluador);
        Method metodo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("construirEscenarios", AsistenteInscripcionContextoDTO.class);
        metodo.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<EscenarioCargaDTO> escenarios = (List<EscenarioCargaDTO>) metodo.invoke(servicio, contexto);

        for (EscenarioCargaDTO escenario : escenarios) {
            assertTrue(!escenario.getUnidadesIds().contains(Long.valueOf(2L)));
        }
    }

    private ProyeccionSiguientePeriodoDTO invocarExpectativa(ContextoEvaluacionCurricularV2DTO base,
            ResultadoEvaluacionCurricularV2DTO resultado, boolean falla) throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        ContextoEvaluacionCurricularV2Adapter adaptador = Mockito.mock(ContextoEvaluacionCurricularV2Adapter.class);
        EvaluacionCurricularV2Service evaluador = Mockito.mock(EvaluacionCurricularV2Service.class);
        Mockito.when(adaptador.construirDesdeAsistente(Mockito.any(AsistenteInscripcionContextoDTO.class))).thenReturn(base);
        if (falla) Mockito.when(evaluador.evaluarSombra(Mockito.any(ContextoEvaluacionCurricularV2DTO.class))).thenThrow(new IllegalStateException("error"));
        else Mockito.when(evaluador.evaluarSombra(Mockito.any(ContextoEvaluacionCurricularV2DTO.class))).thenReturn(resultado);
        inyectar(servicio, "contextoEvaluacionCurricularV2Adapter", adaptador);
        inyectar(servicio, "evaluacionCurricularV2Service", evaluador);
        Method metodo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("construirProyeccionSiguientePeriodoV2", AsistenteInscripcionContextoDTO.class, List.class);
        metodo.setAccessible(true);
        return (ProyeccionSiguientePeriodoDTO) metodo.invoke(servicio, new AsistenteInscripcionContextoDTO(), Collections.emptyList());
    }

    private ProyeccionSiguientePeriodoDTO invocarExpectativaReal(AsistenteInscripcionContextoDTO contexto,
            InscripcionPreviaMateriasDTO materiaEnCurso) throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        inyectar(servicio, "contextoEvaluacionCurricularV2Adapter", new ContextoEvaluacionCurricularV2AdapterImpl());
        inyectar(servicio, "evaluacionCurricularV2Service", new EvaluacionCurricularV2ServiceImpl());
        Method metodo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("construirProyeccionSiguientePeriodoV2", AsistenteInscripcionContextoDTO.class, List.class);
        metodo.setAccessible(true);
        return (ProyeccionSiguientePeriodoDTO) metodo.invoke(servicio, contexto, Collections.singletonList(materiaEnCurso));
    }

    private ProyeccionSiguientePeriodoDTO invocarExpectativaSeleccionadaReal(AsistenteInscripcionContextoDTO contexto,
            InscripcionPreviaMateriasDTO materiaEnCurso, java.util.Set<Long> noAcreditadas) throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        inyectar(servicio, "contextoEvaluacionCurricularV2Adapter", new ContextoEvaluacionCurricularV2AdapterImpl());
        inyectar(servicio, "evaluacionCurricularV2Service", new EvaluacionCurricularV2ServiceImpl());
        Method metodo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("construirExpectativaSeleccionadaV2",
                AsistenteInscripcionContextoDTO.class, List.class, java.util.Set.class);
        metodo.setAccessible(true);
        return (ProyeccionSiguientePeriodoDTO) metodo.invoke(servicio, contexto,
                Collections.singletonList(materiaEnCurso), noAcreditadas);
    }

    private AsistenteInscripcionContextoDTO contextoExpectativaReal(int reprobadas, boolean ultimaEnCursoEsReprobada) {
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setPeriodoActivo("2027-1");
        InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
        persona.setIdPersona(Long.valueOf(91L));
        persona.setIdPlan(Long.valueOf(12L));
        EstadoAcademicoDTO estado = new EstadoAcademicoDTO();
        java.util.ArrayList<InscripcionMateriasReprobadasDTO> historico = new java.util.ArrayList<InscripcionMateriasReprobadasDTO>();
        java.util.ArrayList<UnidadDecisionInscripcionDTO> unidades = new java.util.ArrayList<UnidadDecisionInscripcionDTO>();
        for (int indice = 0; indice < reprobadas; indice++) {
            Long id = Long.valueOf(101L + indice);
            UnidadDecisionInscripcionDTO unidad = unidadReal(id, "UD-" + id, "Reprobada", 4);
            if (indice == reprobadas - 1 && ultimaEnCursoEsReprobada) unidad.setEstatusPeriodo("En curso");
            unidades.add(unidad);
            InscripcionMateriasReprobadasDTO reprobada = new InscripcionMateriasReprobadasDTO();
            reprobada.setIdPrograma(id);
            reprobada.setIntentosReprobados(Long.valueOf(1L));
            historico.add(reprobada);
        }
        if (!ultimaEnCursoEsReprobada) unidades.add(unidadReal(Long.valueOf(104L), "UD-104", "En curso", 4));
        estado.setMateriasReprobadas(historico);
        InscripcionContextoDTO base = new InscripcionContextoDTO();
        base.setInscripcionPersona(persona);
        base.setEstadoAcademico(estado);
        contexto.setContextoBase(base);
        contexto.setUnidades(unidades);
        return contexto;
    }

    private UnidadDecisionInscripcionDTO unidadReal(Long id, String clave, String estado, int semestre) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(id);
        unidad.setClave(clave);
        unidad.setNombre("Unidad " + clave);
        unidad.setTipoUd("OBLIGATORIA");
        unidad.setSemestre(Integer.valueOf(semestre));
        unidad.setBloque(Integer.valueOf(1));
        unidad.setEstatusHistorico(estado);
        unidad.setOfertada(Boolean.TRUE);
        return unidad;
    }

    private InscripcionPreviaMateriasDTO materiaEnCurso(Long id, String clave) {
        InscripcionPreviaMateriasDTO materia = new InscripcionPreviaMateriasDTO();
        materia.setIdPrograma(id);
        materia.setClavePrograma(clave);
        return materia;
    }

    private mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO materiaOferta(
            Long id, String clave, String semestre) {
        mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO materia =
                new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO();
        materia.setIdPrograma(id);
        materia.setClavePrograma(clave);
        materia.setEstructura(semestre);
        return materia;
    }

    private mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO ofertaPeriodo(
            Long id, String clave, String semestre) {
        mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO materia =
                materiaOferta(id, clave, semestre);
        materia.setPeriodoAcademico("2027-1");
        return materia;
    }

    @SuppressWarnings("unchecked")
    private List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> filtrarOferta(
            AsistenteInscripcionServiceImpl servicio,
            List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> oferta,
            InscripcionContextoDTO contexto, List<InscripcionPreviaMateriasDTO> cargaVigente,
            AsistenteInscripcionContextoDTO contextoAsistente) throws Exception {
        Method filtro = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "filtrarOfertaReferenciaSiguientePeriodo", List.class, InscripcionContextoDTO.class, List.class,
                AsistenteInscripcionContextoDTO.class);
        filtro.setAccessible(true);
        return (List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO>) filtro.invoke(
                servicio, oferta, contexto, cargaVigente, contextoAsistente);
    }

    private AsistenteInscripcionContextoDTO contextoConReferenciaCinco() {
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setPeriodoActivo("2027-1");
        List<PeriodoTrayectoriaV2DTO> periodos = new java.util.ArrayList<PeriodoTrayectoriaV2DTO>();
        periodos.add(periodoTrayectoria("2024-1"));
        periodos.add(periodoTrayectoria("2024-2"));
        periodos.add(periodoTrayectoria("2025-1"));
        periodos.add(periodoTrayectoria("2025-2"));
        contexto.setPeriodosTrayectoriaV2(periodos);
        return contexto;
    }

    private PeriodoTrayectoriaV2DTO periodoTrayectoria(String periodo) {
        PeriodoTrayectoriaV2DTO registro = new PeriodoTrayectoriaV2DTO();
        registro.setPeriodo(periodo);
        registro.setInscripcionFormal(Boolean.TRUE);
        registro.setParticipacionGrupo(Boolean.TRUE);
        return registro;
    }

    private boolean contieneClave(List<mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO> materias,
            String clave) {
        for (mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO materia : materias) {
            if (materia != null && clave.equals(materia.getClavePrograma())) return true;
        }
        return false;
    }

    private void inyectar(Object destino, String nombre, Object valor) throws Exception {
        Class<?> tipo = destino.getClass();
        while (tipo != null) {
            try {
                Field campo = tipo.getDeclaredField(nombre);
                campo.setAccessible(true);
                campo.set(destino, valor);
                return;
            } catch (NoSuchFieldException noExisteEnEsteNivel) {
                tipo = tipo.getSuperclass();
            }
        }
        throw new NoSuchFieldException(nombre);
    }
    private ContextoEvaluacionCurricularV2DTO base() { ContextoEvaluacionCurricularV2DTO c=new ContextoEvaluacionCurricularV2DTO(); UnidadEvaluacionCurricularV2DTO u=new UnidadEvaluacionCurricularV2DTO();u.setIdPrograma(1L);u.setEstado(EstadoUnidadCurricularV2.EN_CURSO);c.getUnidades().add(u);return c; }
    private ResultadoEvaluacionCurricularV2DTO resultado(String situacion) { ResultadoEvaluacionCurricularV2DTO r=new ResultadoEvaluacionCurricularV2DTO();r.setSituacionAcademicaCalculada(situacion);return r; }

    private IntentosAsignaturasDTO intento(Long idPrograma, Long cantidad) {
        IntentosAsignaturasDTO dto = new IntentosAsignaturasDTO();
        dto.setIdPrograma(idPrograma);
        dto.setIntentosReprobados(cantidad);
        return dto;
    }

    private InscripcionBajasDTO baja(Long idBaja, Long idPrograma, String tipo) {
        InscripcionBajasDTO baja = new InscripcionBajasDTO();
        baja.setIdBaja(idBaja);
        baja.setIdPrograma(idPrograma);
        baja.setTipoBaja(tipo);
        return baja;
    }

    private static final class ServicioConFechaFija extends AsistenteInscripcionServiceImpl {
        private final Date fecha;

        private ServicioConFechaFija(Date fecha) {
            this.fecha = fecha;
        }

        @Override
        protected Date fechaActual() {
            return fecha;
        }
    }
}
