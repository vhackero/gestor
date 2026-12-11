package mx.gob.sedesol.basegestor.service.impl.gestionescolar;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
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
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ConfiguracionCargaIrregularDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioProyeccionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EscenarioCargaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EstadoAcademicoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionBajasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasReprobadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasCursadasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionPersonaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ProyeccionSiguientePeriodoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.inscripcion.InscripcionPreviaMateriasDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoUnidadCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.UnidadEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.PeriodoTrayectoriaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ConfiguracionEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.IntentoAcreditacionUnidadV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoIntentoAcreditacionV2;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ContextoEvaluacionCurricularV2Adapter;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.EvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ConfiguracionEvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.TrazabilidadEvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.gestionescolar.InscripcionService;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.ContextoEvaluacionCurricularV2AdapterImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.ConfiguracionEvaluacionCurricularV2ServiceImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.EvaluacionCurricularV2ServiceImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.VerificadorEsquemaTrazabilidadCurricularV2;

public class AsistenteInscripcionPrioridadesTest {

    @Test
    public void incidente0912ModoSombraNoEscribeTrazabilidadSinParametroExplicito() throws Exception {
        AsistenteInscripcionServiceImpl servicio = Mockito.spy(new AsistenteInscripcionServiceImpl());
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        ContextoEvaluacionCurricularV2DTO contextoSombra = new ContextoEvaluacionCurricularV2DTO();
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        ConfiguracionEvaluacionCurricularV2DTO configuracion = new ConfiguracionEvaluacionCurricularV2DTO();
        configuracion.setEvaluacionV2Habilitada(Boolean.TRUE);
        configuracion.setModoSombra(Boolean.TRUE);
        configuracion.setTrazabilidadSombraHabilitada(Boolean.FALSE);
        configuracion.setVersionReglas("PRUEBA");
        ConfiguracionEvaluacionCurricularV2Service configuraciones = Mockito.mock(ConfiguracionEvaluacionCurricularV2Service.class);
        ContextoEvaluacionCurricularV2Adapter adaptador = Mockito.mock(ContextoEvaluacionCurricularV2Adapter.class);
        EvaluacionCurricularV2Service evaluador = Mockito.mock(EvaluacionCurricularV2Service.class);
        TrazabilidadEvaluacionCurricularV2Service trazabilidad = Mockito.mock(TrazabilidadEvaluacionCurricularV2Service.class);
        Mockito.doReturn(contexto).when(servicio).obtenerContextoAsistido(Long.valueOf(91L));
        Mockito.when(configuraciones.obtenerConfiguracion()).thenReturn(configuracion);
        Mockito.when(adaptador.construirDesdeAsistente(contexto)).thenReturn(contextoSombra);
        Mockito.when(evaluador.evaluarSombra(contextoSombra)).thenReturn(resultado);
        inyectar(servicio, "configuracionEvaluacionCurricularV2Service", configuraciones);
        inyectar(servicio, "contextoEvaluacionCurricularV2Adapter", adaptador);
        inyectar(servicio, "evaluacionCurricularV2Service", evaluador);
        inyectar(servicio, "trazabilidadEvaluacionCurricularV2Service", trazabilidad);

        servicio.obtenerEvaluacionCurricularSombra(Long.valueOf(91L));

        Mockito.verifyZeroInteractions(trazabilidad);
    }

    @Test
    public void trazabilidadSombraSeOmiteCuandoElEsquemaV2NoEstaDisponible() throws Exception {
        AsistenteInscripcionServiceImpl servicio = Mockito.spy(new AsistenteInscripcionServiceImpl());
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        ContextoEvaluacionCurricularV2DTO contextoSombra = new ContextoEvaluacionCurricularV2DTO();
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        ConfiguracionEvaluacionCurricularV2DTO configuracion = new ConfiguracionEvaluacionCurricularV2DTO();
        configuracion.setEvaluacionV2Habilitada(Boolean.TRUE); configuracion.setModoSombra(Boolean.TRUE);
        configuracion.setTrazabilidadSombraHabilitada(Boolean.TRUE); configuracion.setVersionReglas("PRUEBA");
        ConfiguracionEvaluacionCurricularV2Service configuraciones = Mockito.mock(ConfiguracionEvaluacionCurricularV2Service.class);
        ContextoEvaluacionCurricularV2Adapter adaptador = Mockito.mock(ContextoEvaluacionCurricularV2Adapter.class);
        EvaluacionCurricularV2Service evaluador = Mockito.mock(EvaluacionCurricularV2Service.class);
        TrazabilidadEvaluacionCurricularV2Service trazabilidad = Mockito.mock(TrazabilidadEvaluacionCurricularV2Service.class);
        VerificadorEsquemaTrazabilidadCurricularV2 verificador = Mockito.mock(VerificadorEsquemaTrazabilidadCurricularV2.class);
        Mockito.doReturn(contexto).when(servicio).obtenerContextoAsistido(Long.valueOf(92L));
        Mockito.when(configuraciones.obtenerConfiguracion()).thenReturn(configuracion);
        Mockito.when(adaptador.construirDesdeAsistente(contexto)).thenReturn(contextoSombra);
        Mockito.when(evaluador.evaluarSombra(contextoSombra)).thenReturn(resultado);
        Mockito.when(verificador.estaDisponible()).thenReturn(false);
        inyectar(servicio, "configuracionEvaluacionCurricularV2Service", configuraciones);
        inyectar(servicio, "contextoEvaluacionCurricularV2Adapter", adaptador);
        inyectar(servicio, "evaluacionCurricularV2Service", evaluador);
        inyectar(servicio, "trazabilidadEvaluacionCurricularV2Service", trazabilidad);
        inyectar(servicio, "verificadorEsquemaTrazabilidadCurricularV2", verificador);

        servicio.obtenerEvaluacionCurricularSombra(Long.valueOf(92L));

        Mockito.verifyZeroInteractions(trazabilidad);
    }

    @Test
    public void trazabilidadSombraSeRegistraCuandoElEsquemaV2EstaDisponible() throws Exception {
        AsistenteInscripcionServiceImpl servicio = Mockito.spy(new AsistenteInscripcionServiceImpl());
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        ContextoEvaluacionCurricularV2DTO contextoSombra = new ContextoEvaluacionCurricularV2DTO();
        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        ConfiguracionEvaluacionCurricularV2DTO configuracion = new ConfiguracionEvaluacionCurricularV2DTO();
        configuracion.setEvaluacionV2Habilitada(Boolean.TRUE); configuracion.setModoSombra(Boolean.TRUE);
        configuracion.setTrazabilidadSombraHabilitada(Boolean.TRUE); configuracion.setVersionReglas("PRUEBA");
        ConfiguracionEvaluacionCurricularV2Service configuraciones = Mockito.mock(ConfiguracionEvaluacionCurricularV2Service.class);
        ContextoEvaluacionCurricularV2Adapter adaptador = Mockito.mock(ContextoEvaluacionCurricularV2Adapter.class);
        EvaluacionCurricularV2Service evaluador = Mockito.mock(EvaluacionCurricularV2Service.class);
        TrazabilidadEvaluacionCurricularV2Service trazabilidad = Mockito.mock(TrazabilidadEvaluacionCurricularV2Service.class);
        VerificadorEsquemaTrazabilidadCurricularV2 verificador = Mockito.mock(VerificadorEsquemaTrazabilidadCurricularV2.class);
        Mockito.doReturn(contexto).when(servicio).obtenerContextoAsistido(Long.valueOf(93L));
        Mockito.when(configuraciones.obtenerConfiguracion()).thenReturn(configuracion);
        Mockito.when(adaptador.construirDesdeAsistente(contexto)).thenReturn(contextoSombra);
        Mockito.when(evaluador.evaluarSombra(contextoSombra)).thenReturn(resultado);
        Mockito.when(verificador.estaDisponible()).thenReturn(true);
        inyectar(servicio, "configuracionEvaluacionCurricularV2Service", configuraciones);
        inyectar(servicio, "contextoEvaluacionCurricularV2Adapter", adaptador);
        inyectar(servicio, "evaluacionCurricularV2Service", evaluador);
        inyectar(servicio, "trazabilidadEvaluacionCurricularV2Service", trazabilidad);
        inyectar(servicio, "verificadorEsquemaTrazabilidadCurricularV2", verificador);

        servicio.obtenerEvaluacionCurricularSombra(Long.valueOf(93L));

        Mockito.verify(trazabilidad).registrarSombra(contextoSombra, resultado);
    }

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
    public void proyeccionNoIncluyeUnaUdPrioritariaSinOfertaDelPeriodo() throws Exception {
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        UnidadDecisionInscripcionDTO sinOferta = unidadReal(81L, "SIN-OFERTA", "Reprobada", 4);
        sinOferta.setOfertada(Boolean.FALSE);
        UnidadDecisionInscripcionDTO ofertada = unidadReal(82L, "OFERTADA", "No inscrita", 5);
        ofertada.setSeleccionable(Boolean.TRUE);
        contexto.setUnidades(Arrays.asList(sinOferta, ofertada));

        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        EvaluacionCargaAcademicaV2DTO carga = new EvaluacionCargaAcademicaV2DTO();
        carga.setCargaMinimaNormativa(Integer.valueOf(1));
        carga.setCargaMaximaNormativa(Integer.valueOf(2));
        resultado.setEvaluacionCargaAcademica(carga);
        DecisionUnidadCurricularV2DTO prioritaria = new DecisionUnidadCurricularV2DTO();
        prioritaria.setIdPrograma(Long.valueOf(81L)); prioritaria.setPrioritaria(Boolean.TRUE);
        DecisionUnidadCurricularV2DTO habilitada = new DecisionUnidadCurricularV2DTO();
        habilitada.setIdPrograma(Long.valueOf(82L)); habilitada.setHabilitada(Boolean.TRUE);
        resultado.getDecisiones().add(prioritaria); resultado.getDecisiones().add(habilitada);

        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        Method metodo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("construirEscenariosDesdeV2",
                AsistenteInscripcionContextoDTO.class, ResultadoEvaluacionCurricularV2DTO.class);
        metodo.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<EscenarioCargaDTO> escenarios = (List<EscenarioCargaDTO>) metodo.invoke(servicio, contexto, resultado);

        assertEquals(escenarios.size(), 1);
        assertTrue(escenarios.get(0).getUnidadesIds().contains(Long.valueOf(82L)));
        assertFalse(escenarios.get(0).getUnidadesIds().contains(Long.valueOf(81L)));
    }

    @Test
    public void proyeccionNoConvierteUnaPrioridadBloqueadaEnAlternativa() throws Exception {
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        UnidadDecisionInscripcionDTO prioritariaBloqueada = unidadReal(91L, "BLOQUEADA", "No acreditada", 5);
        prioritariaBloqueada.setOfertada(Boolean.TRUE);
        UnidadDecisionInscripcionDTO habilitada = unidadReal(92L, "HABILITADA", "No inscrita", 5);
        habilitada.setOfertada(Boolean.TRUE);
        contexto.setUnidades(Arrays.asList(prioritariaBloqueada, habilitada));

        ResultadoEvaluacionCurricularV2DTO resultado = new ResultadoEvaluacionCurricularV2DTO();
        EvaluacionCargaAcademicaV2DTO carga = new EvaluacionCargaAcademicaV2DTO();
        carga.setCargaMinimaNormativa(Integer.valueOf(1));
        carga.setCargaMaximaNormativa(Integer.valueOf(2));
        resultado.setEvaluacionCargaAcademica(carga);
        DecisionUnidadCurricularV2DTO bloqueada = new DecisionUnidadCurricularV2DTO();
        bloqueada.setIdPrograma(Long.valueOf(91L));
        bloqueada.setPrioritaria(Boolean.TRUE);
        bloqueada.setHabilitada(Boolean.FALSE);
        DecisionUnidadCurricularV2DTO decisionHabilitada = new DecisionUnidadCurricularV2DTO();
        decisionHabilitada.setIdPrograma(Long.valueOf(92L));
        decisionHabilitada.setHabilitada(Boolean.TRUE);
        resultado.getDecisiones().add(bloqueada);
        resultado.getDecisiones().add(decisionHabilitada);

        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        Method metodo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("construirEscenariosDesdeV2",
                AsistenteInscripcionContextoDTO.class, ResultadoEvaluacionCurricularV2DTO.class);
        metodo.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<EscenarioCargaDTO> escenarios = (List<EscenarioCargaDTO>) metodo.invoke(servicio, contexto, resultado);

        assertEquals(escenarios.size(), 1);
        assertEquals(escenarios.get(0).getUnidadesIds(), Arrays.asList(Long.valueOf(92L)));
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

    @Test
    public void bloque13PreseleccionaAdeudoYObligatoriasDelSemestreSinTomarPosterioresNiOptativas()
            throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        UnidadDecisionInscripcionDTO ebid = unidadPreseleccion(1L, "EBID", "OBLIGATORIA", 3, 1, "REPROBADA");
        UnidadDecisionInscripcionDTO eaa = unidadPreseleccion(2L, "EAA", "OBLIGATORIA", 5, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO eaar = unidadPreseleccion(3L, "EAAR", "OBLIGATORIA", 5, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO eneb = unidadPreseleccion(4L, "ENEB", "OBLIGATORIA", 5, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO ec = unidadPreseleccion(5L, "EC", "OBLIGATORIA", 5, 2, "POR_CURSAR");
        UnidadDecisionInscripcionDTO eg = unidadPreseleccion(6L, "EG", "OBLIGATORIA", 5, 2, "POR_CURSAR");
        UnidadDecisionInscripcionDTO s7 = unidadPreseleccion(7L, "S7", "OBLIGATORIA", 7, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO optativa = unidadPreseleccion(8L, "OPT", "OPTATIVA", 5, 1, "POR_CURSAR");
        List<UnidadDecisionInscripcionDTO> unidades = Arrays.asList(ebid, eaa, eaar, eneb, ec, eg, s7, optativa);

        Method reprobadas = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "preseleccionarReprobadasOfertadas", List.class, Integer.TYPE, Integer.TYPE, Map.class);
        Method obligatorias = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "preseleccionarObligatoriasDelSemestre", List.class, Integer.TYPE, Integer.TYPE, Integer.TYPE);
        reprobadas.setAccessible(true); obligatorias.setAccessible(true);
        int siguienteOrden = ((Integer) reprobadas.invoke(servicio, unidades, 6, 1,
                Collections.singletonMap(Long.valueOf(1L), Long.valueOf(2L)))).intValue();
        obligatorias.invoke(servicio, unidades, 5, 6, siguienteOrden);

        assertTrue(Boolean.TRUE.equals(ebid.getPreseleccionada()));
        assertEquals(ebid.getOrdenPreseleccion(), Integer.valueOf(1));
        assertEquals(ebid.getPrioridad(), "Regularización (reprobada)");
        assertTrue(Boolean.TRUE.equals(eaa.getPreseleccionada()));
        assertTrue(Boolean.TRUE.equals(eg.getPreseleccionada()));
        assertEquals(eaa.getPrioridad(), "Semestre de referencia");
        assertTrue(!Boolean.TRUE.equals(s7.getPreseleccionada()));
        assertTrue(!Boolean.TRUE.equals(optativa.getPreseleccionada()));
    }

    @Test
    public void bloque13ConRezagoSeveroMantieneSoloAdeudosYPermiteAjustarLaPreseleccion() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        UnidadDecisionInscripcionDTO adeudo = unidadPreseleccion(1L, "R1", "OBLIGATORIA", 3, 1, "REPROBADA");
        UnidadDecisionInscripcionDTO nueva = unidadPreseleccion(2L, "N5", "OBLIGATORIA", 5, 1, "POR_CURSAR");
        Method reprobadas = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "preseleccionarReprobadasOfertadas", List.class, Integer.TYPE, Integer.TYPE, Map.class);
        reprobadas.setAccessible(true);
        reprobadas.invoke(servicio, Arrays.asList(adeudo, nueva), 6, 1, Collections.emptyMap());

        assertTrue(Boolean.TRUE.equals(adeudo.getPreseleccionada()));
        assertTrue(Boolean.TRUE.equals(adeudo.getDesmarcable()));
        assertTrue(!Boolean.TRUE.equals(nueva.getPreseleccionada()));
    }

    @Test
    public void bloque13NoConservaCriterioAlternoDeSemestreAInscribir() {
        assertEquals(new ConfiguracionEvaluacionCurricularV2ServiceImpl().obtenerConfiguracion()
                .getParametrosCurriculares().getSemestreAInscribir(), "REFERENCIA_6_9");
    }

    @Test
    public void bloque13OrdenaRegularizacionPorIntentosYDespuesPorBloqueYMapa() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        UnidadDecisionInscripcionDTO conUnIntento = unidadPreseleccion(1L, "Z1", "OBLIGATORIA", 3, 2, "REPROBADA");
        UnidadDecisionInscripcionDTO conDosIntentos = unidadPreseleccion(2L, "A2", "OBLIGATORIA", 3, 1, "REPROBADA");
        Method reprobadas = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "preseleccionarReprobadasOfertadas", List.class, Integer.TYPE, Integer.TYPE, Map.class);
        reprobadas.setAccessible(true);
        Map<Long, Long> intentos = new java.util.HashMap<Long, Long>();
        intentos.put(Long.valueOf(1L), Long.valueOf(1L));
        intentos.put(Long.valueOf(2L), Long.valueOf(2L));
        reprobadas.invoke(servicio, Arrays.asList(conUnIntento, conDosIntentos), 6, 1, intentos);

        assertEquals(conDosIntentos.getOrdenPreseleccion(), Integer.valueOf(1));
        assertEquals(conUnIntento.getOrdenPreseleccion(), Integer.valueOf(2));
    }

    @Test
    public void bloque13OrdenaPorReprobacionesConAdeudoSinContarBajaAutorizadaNiCursamiento() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        UnidadDecisionInscripcionDTO dosReprobadasYBaja = unidadPreseleccion(1L, "BAJA", "OBLIGATORIA", 3, 2, "REPROBADA");
        UnidadDecisionInscripcionDTO dosReprobadas = unidadPreseleccion(2L, "LIMPIA", "OBLIGATORIA", 3, 1, "REPROBADA");
        Method reprobadas = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "preseleccionarReprobadasOfertadas", List.class, Integer.TYPE, Integer.TYPE, Map.class);
        reprobadas.setAccessible(true);
        Map<Long, Long> reprobacionesConAdeudo = new java.util.HashMap<Long, Long>();
        // La primera tuvo además una baja autorizada y la segunda una inscripción
        // en curso; ambas quedan en 2 porque esas participaciones no integran el mapa.
        reprobacionesConAdeudo.put(Long.valueOf(1L), Long.valueOf(2L));
        reprobacionesConAdeudo.put(Long.valueOf(2L), Long.valueOf(2L));
        reprobadas.invoke(servicio, Arrays.asList(dosReprobadasYBaja, dosReprobadas), 6, 1,
                reprobacionesConAdeudo);

        assertEquals(dosReprobadas.getOrdenPreseleccion(), Integer.valueOf(1));
        assertEquals(dosReprobadasYBaja.getOrdenPreseleccion(), Integer.valueOf(2));
    }

    @Test
    public void bloque13NoPreseleccionaObligatoriasFueraDelPeriodoOperativo() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setEstadoOperativoSimulador("SIMULACION_HIPOTETICA");
        contexto.setCargaMaxima(Integer.valueOf(6));
        UnidadDecisionInscripcionDTO s5 = unidadPreseleccion(1L, "S5", "OBLIGATORIA", 5, 1, "POR_CURSAR");
        Method aplicar = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "aplicarPreseleccionPeriodoInscripcion", AsistenteInscripcionContextoDTO.class, List.class, Map.class);
        aplicar.setAccessible(true);
        aplicar.invoke(servicio, contexto, Collections.singletonList(s5), Collections.emptyMap());

        assertTrue(!Boolean.TRUE.equals(s5.getPreseleccionada()));
        assertEquals(contexto.getSemestreAInscribir(), null);
    }

    @Test
    public void bloque16ReferenciaRn69NoAdmiteAlternativaPorPropiedad() {
        String anterior = System.getProperty("V2_SEMESTRE_A_INSCRIBIR");
        try {
            System.setProperty("V2_SEMESTRE_A_INSCRIBIR", "VALOR_RETIRO_PROBADO");
            assertEquals(new ConfiguracionEvaluacionCurricularV2ServiceImpl().obtenerConfiguracion()
                    .getParametrosCurriculares().getSemestreAInscribir(), "REFERENCIA_6_9");
        } finally {
            if (anterior == null) System.clearProperty("V2_SEMESTRE_A_INSCRIBIR");
            else System.setProperty("V2_SEMESTRE_A_INSCRIBIR", anterior);
        }
    }

    @Test
    public void bloque13UsaReferenciaRn69ParaPreseleccionSinFormulaPorPeriodos() throws Exception {
            AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
            inyectar(servicio, "configuracionEvaluacionCurricularV2Service",
                    new ConfiguracionEvaluacionCurricularV2ServiceImpl());
            AsistenteInscripcionContextoDTO contexto = contextoPeriodoOperativoConCincoPeriodosPrevios();
            UnidadDecisionInscripcionDTO s5 = unidadPreseleccion(1L, "EAA", "OBLIGATORIA", 5, 1, "POR_CURSAR");
            agregarInscripcionObligatoriaHistorica(contexto, 4L, "OB4", 4, "2026-2");
            contexto.getUnidadesMapaPlan().add(unidadPreseleccion(8L, "OB8", "OBLIGATORIA", 8, 1, "POR_CURSAR"));
            Method aplicar = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                    "aplicarPreseleccionPeriodoInscripcion", AsistenteInscripcionContextoDTO.class, List.class, Map.class);
            aplicar.setAccessible(true);

            aplicar.invoke(servicio, contexto, Collections.singletonList(s5), Collections.emptyMap());
            assertEquals(contexto.getSemestreReferenciaRn69(), Integer.valueOf(5));
            assertEquals(contexto.getSemestreAInscribir(), Integer.valueOf(5));
            assertTrue(Boolean.TRUE.equals(s5.getPreseleccionada()));
            assertEquals(s5.getPrioridad(), "Semestre de referencia");
            assertTrue(contexto.getReglasActivas().get(0).contains("RN-4.2 d"));

    }

    @Test
    public void bloque14PreseleccionaObligatoriaAnteriorNuncaInscritaDespuesDeAdeudo() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        UnidadDecisionInscripcionDTO adeudo = unidadPreseleccion(1L, "R3", "OBLIGATORIA", 3, 1, "REPROBADA");
        UnidadDecisionInscripcionDTO nuncaInscrita = unidadPreseleccion(2L, "N4", "OBLIGATORIA", 4, 2, "POR_CURSAR");
        UnidadDecisionInscripcionDTO referencia = unidadPreseleccion(3L, "S6", "OBLIGATORIA", 6, 1, "POR_CURSAR");
        Method reprobadas = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "preseleccionarReprobadasOfertadas", List.class, Integer.TYPE, Integer.TYPE, Map.class);
        Method anteriores = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "preseleccionarObligatoriasAnterioresNuncaInscritas", List.class, Integer.TYPE, Integer.TYPE, Integer.TYPE);
        reprobadas.setAccessible(true); anteriores.setAccessible(true);
        int orden = ((Integer) reprobadas.invoke(servicio, Arrays.asList(adeudo, nuncaInscrita, referencia), 6, 1,
                Collections.singletonMap(Long.valueOf(1L), Long.valueOf(1L)))).intValue();
        anteriores.invoke(servicio, Arrays.asList(adeudo, nuncaInscrita, referencia), 6, 6, orden);
        assertEquals(adeudo.getOrdenPreseleccion(), Integer.valueOf(1));
        assertEquals(nuncaInscrita.getOrdenPreseleccion(), Integer.valueOf(2));
        assertEquals(nuncaInscrita.getPrioridad(), "Pendiente (nunca inscrita)");
        assertTrue(!Boolean.TRUE.equals(referencia.getPreseleccionada()));
    }

    @Test
    public void bloque16Rn42OrquestaPublicamenteElOrdenDeReprobadaBajaYNuncaInscrita() {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        UnidadDecisionInscripcionDTO reprobada = unidadPreseleccion(1L, "R1", "OBLIGATORIA", 2, 1, "REPROBADA");
        UnidadDecisionInscripcionDTO baja = unidadPreseleccion(2L, "B3", "OBLIGATORIA", 3, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO nunca = unidadPreseleccion(3L, "N4", "OBLIGATORIA", 4, 1, "POR_CURSAR");
        AsistenteInscripcionContextoDTO contexto = contextoPeriodoOperativoConCincoPeriodosPrevios();
        contexto.setContextoBase(new InscripcionContextoDTO());
        EstadoAcademicoDTO estado = new EstadoAcademicoDTO();
        InscripcionBajasDTO bajaAutorizada = new InscripcionBajasDTO();
        bajaAutorizada.setIdPrograma(Long.valueOf(2L));
        bajaAutorizada.setClavePrograma("B3");
        bajaAutorizada.setTipoBaja("Baja parcial");
        estado.setMateriasBajas(Collections.singletonList(bajaAutorizada));
        contexto.getContextoBase().setEstadoAcademico(estado);
        List<UnidadDecisionInscripcionDTO> unidades = Arrays.asList(reprobada, baja, nunca);
        contexto.getUnidadesMapaPlan().addAll(unidades);
        agregarInscripcionObligatoriaHistorica(contexto, 99L, "H4", 4, "2026-2");
        contexto.getIntentosReprobadosPorUd().put(Long.valueOf(1L), Long.valueOf(2L));

        servicio.aplicarPreseleccionPeriodoInscripcion(contexto, unidades, Collections.emptyMap());

        assertEquals(reprobada.getOrdenPreseleccion(), Integer.valueOf(1));
        assertEquals(baja.getOrdenPreseleccion(), Integer.valueOf(2));
        assertEquals(baja.getPrioridad(), "Recuperación (baja autorizada)");
        assertEquals(nunca.getOrdenPreseleccion(), Integer.valueOf(3));
    }

    @Test
    public void bloque16Rn42OrquestaPublicamenteOptativaConBajaDespuesDeObligatoriasYAntesDeNueva() {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        UnidadDecisionInscripcionDTO obligatoria = unidadPreseleccion(1L, "OBL", "OBLIGATORIA", 5, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO recuperacion = unidadPreseleccion(2L, "OPT-BAJA", "OPTATIVA", 3, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO nueva = unidadPreseleccion(3L, "OPT-NUEVA", "OPTATIVA", 5, 2, "POR_CURSAR");
        AsistenteInscripcionContextoDTO contexto = contextoPeriodoOperativoConCincoPeriodosPrevios();
        contexto.setContextoBase(new InscripcionContextoDTO());
        contexto.setPendientesPlan(new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.PendientesPlanDTO());
        contexto.getPendientesPlan().setOptativasFaltantes(Integer.valueOf(1));
        EstadoAcademicoDTO estado = new EstadoAcademicoDTO();
        InscripcionBajasDTO bajaAutorizada = new InscripcionBajasDTO();
        bajaAutorizada.setIdPrograma(Long.valueOf(2L));
        bajaAutorizada.setClavePrograma("OPT-BAJA");
        bajaAutorizada.setTipoBaja("Baja parcial");
        estado.setMateriasBajas(Collections.singletonList(bajaAutorizada));
        contexto.getContextoBase().setEstadoAcademico(estado);
        List<UnidadDecisionInscripcionDTO> unidades = Arrays.asList(obligatoria, recuperacion, nueva);
        contexto.getUnidadesMapaPlan().addAll(unidades);
        agregarInscripcionObligatoriaHistorica(contexto, 99L, "H4", 4, "2026-2");

        servicio.aplicarPreseleccionPeriodoInscripcion(contexto, unidades, Collections.emptyMap());

        assertEquals(obligatoria.getOrdenPreseleccion(), Integer.valueOf(1));
        assertEquals(recuperacion.getOrdenPreseleccion(), Integer.valueOf(2));
        assertEquals(recuperacion.getPrioridad(), "Recuperación (baja autorizada)");
        assertFalse(Boolean.TRUE.equals(nueva.getPreseleccionada()));
    }

    @Test
    public void bloque16Rn42OrquestaPublicamenteBajaYEvitaDuplicarOptativaEntreBloques() {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setEstadoOperativoSimulador("INSCRIPCION_REINSCRIPCION_OPERATIVA");
        contexto.setCargaMaxima(Integer.valueOf(4));
        contexto.setPendientesPlan(new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.PendientesPlanDTO());
        contexto.getPendientesPlan().setOptativasFaltantes(Integer.valueOf(1));
        contexto.setContextoBase(new InscripcionContextoDTO());
        EstadoAcademicoDTO estado = new EstadoAcademicoDTO();
        InscripcionBajasDTO baja = new InscripcionBajasDTO();
        baja.setIdPrograma(Long.valueOf(2L));
        baja.setClavePrograma("OPT-BAJA");
        baja.setTipoBaja("Baja parcial");
        estado.setMateriasBajas(Collections.singletonList(baja));
        contexto.getContextoBase().setEstadoAcademico(estado);

        UnidadDecisionInscripcionDTO obligatoria = unidadPreseleccion(1L, "OBL-S1", "OBLIGATORIA", 1, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO optativaB1 = unidadPreseleccion(2L, "OPT-BAJA", "OPTATIVA", 1, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO optativaB2 = unidadPreseleccion(3L, "OPT-BAJA", "OPTATIVA", 1, 2, "POR_CURSAR");
        List<UnidadDecisionInscripcionDTO> unidades = Arrays.asList(obligatoria, optativaB1, optativaB2);

        servicio.aplicarPreseleccionPeriodoInscripcion(contexto, unidades, Collections.emptyMap());

        assertTrue(Boolean.TRUE.equals(obligatoria.getPreseleccionada()));
        assertTrue(Boolean.TRUE.equals(optativaB1.getPreseleccionada()));
        assertFalse(Boolean.TRUE.equals(optativaB2.getPreseleccionada()));
        assertEquals(optativaB1.getPrioridad(), "Recuperación (baja autorizada)");
    }

    @Test
    public void bloque16Rn42OrquestaPublicamenteObligatoriaConBajaSinBloquearLaNoOfertada() {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setEstadoOperativoSimulador("INSCRIPCION_REINSCRIPCION_OPERATIVA");
        contexto.setCargaMaxima(Integer.valueOf(4));
        contexto.setContextoBase(new InscripcionContextoDTO());
        EstadoAcademicoDTO estado = new EstadoAcademicoDTO();
        InscripcionBajasDTO bajaOfertada = new InscripcionBajasDTO();
        bajaOfertada.setIdPrograma(Long.valueOf(1L)); bajaOfertada.setClavePrograma("BAJA-OF");
        bajaOfertada.setTipoBaja("Baja parcial");
        InscripcionBajasDTO bajaSinOferta = new InscripcionBajasDTO();
        bajaSinOferta.setIdPrograma(Long.valueOf(2L)); bajaSinOferta.setClavePrograma("BAJA-SIN-OF");
        bajaSinOferta.setTipoBaja("Baja temporal");
        estado.setMateriasBajas(Arrays.asList(bajaOfertada, bajaSinOferta));
        contexto.getContextoBase().setEstadoAcademico(estado);

        UnidadDecisionInscripcionDTO ofertada = unidadPreseleccion(1L, "BAJA-OF", "OBLIGATORIA", 1, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO sinOferta = unidadPreseleccion(2L, "BAJA-SIN-OF", "OBLIGATORIA", 1, 2, "POR_CURSAR");
        sinOferta.setOfertada(Boolean.FALSE);

        servicio.aplicarPreseleccionPeriodoInscripcion(contexto, Arrays.asList(ofertada, sinOferta), Collections.emptyMap());

        assertTrue(Boolean.TRUE.equals(ofertada.getPreseleccionada()));
        assertEquals(ofertada.getPrioridad(), "Recuperación (baja autorizada)");
        assertFalse(Boolean.TRUE.equals(sinOferta.getPreseleccionada()));
        assertFalse(Boolean.TRUE.equals(sinOferta.getBloqueada()));
    }

    @Test
    public void bloque16Rn64OrquestaPublicamenteNuncaInscritaAnteriorYExcluyeLaDeReferencia() {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        AsistenteInscripcionContextoDTO contexto = contextoPeriodoOperativoConCincoPeriodosPrevios();
        contexto.setRestriccionCuatroOMasReprobadas(Boolean.TRUE);
        UnidadDecisionInscripcionDTO reprobada = unidadPreseleccion(1L, "R2", "OBLIGATORIA", 2, 1, "REPROBADA");
        UnidadDecisionInscripcionDTO anterior = unidadPreseleccion(2L, "N3", "OBLIGATORIA", 3, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO referencia = unidadPreseleccion(3L, "N5", "OBLIGATORIA", 5, 1, "POR_CURSAR");
        // Simula el bloqueo previo de la construcción de la oferta: la ruta
        // pública debe reabrir sólo la obligatoria anterior permitida por 6.4.
        anterior.setBloqueada(Boolean.TRUE); anterior.setSeleccionable(Boolean.FALSE);
        List<UnidadDecisionInscripcionDTO> unidades = Arrays.asList(reprobada, anterior, referencia);
        contexto.getUnidadesMapaPlan().addAll(unidades);
        agregarInscripcionObligatoriaHistorica(contexto, 99L, "H4", 4, "2026-2");

        servicio.aplicarPreseleccionPeriodoInscripcion(contexto, unidades, Collections.emptyMap());

        assertEquals(reprobada.getOrdenPreseleccion(), Integer.valueOf(1));
        assertEquals(anterior.getOrdenPreseleccion(), Integer.valueOf(2));
        assertFalse(Boolean.TRUE.equals(anterior.getBloqueada()));
        assertEquals(anterior.getPrioridad(), "Pendiente (nunca inscrita)");
        assertFalse(Boolean.TRUE.equals(referencia.getPreseleccionada()));
    }

    @Test
    public void bloque16R3SimulacionPublicaAceptaObligatoriaAnteriorAdmisiblePorRn64() throws Exception {
        AsistenteInscripcionServiceImpl servicio = Mockito.spy(new AsistenteInscripcionServiceImpl());
        AsistenteInscripcionContextoDTO contexto = contextoPeriodoOperativoConCincoPeriodosPrevios();
        contexto.setRestriccionCuatroOMasReprobadas(Boolean.TRUE);
        contexto.setOfertaVigenteReal(Boolean.FALSE);
        contexto.setCargaMinima(Integer.valueOf(1));
        UnidadDecisionInscripcionDTO anterior = unidadPreseleccion(21L, "ANT-S3", "OBLIGATORIA", 3, 1, "POR_CURSAR");
        anterior.setBloqueada(Boolean.TRUE);
        anterior.setSeleccionable(Boolean.FALSE);
        contexto.getUnidades().add(anterior);
        contexto.getUnidadesMapaPlan().add(anterior);
        agregarInscripcionObligatoriaHistorica(contexto, 99L, "H4", 4, "2026-2");

        servicio.aplicarPreseleccionPeriodoInscripcion(contexto, contexto.getUnidades(), Collections.emptyMap());
        Mockito.doReturn(contexto).when(servicio).obtenerContextoAsistido(Long.valueOf(901L));

        ResultadoSimulacionDTO resultado = servicio.simularInscripcion(Long.valueOf(901L), Collections.singletonList(Long.valueOf(21L)));

        assertFalse(Boolean.TRUE.equals(anterior.getBloqueada()));
        assertTrue(Boolean.TRUE.equals(anterior.getSeleccionable()));
        assertTrue(Boolean.TRUE.equals(resultado.getValida()));
    }

    @Test
    public void bloque16Rn64OrquestaPublicamenteIncluyeOptativaConBajaYNoDuplicaNingunaUdEntreBloques() {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        AsistenteInscripcionContextoDTO contexto = contextoPeriodoOperativoConCincoPeriodosPrevios();
        contexto.setRestriccionCuatroOMasReprobadas(Boolean.TRUE);
        contexto.setPendientesPlan(new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.PendientesPlanDTO());
        contexto.getPendientesPlan().setOptativasFaltantes(Integer.valueOf(1));
        contexto.setContextoBase(new InscripcionContextoDTO());
        EstadoAcademicoDTO estado = new EstadoAcademicoDTO();
        InscripcionBajasDTO baja = new InscripcionBajasDTO();
        baja.setIdPrograma(Long.valueOf(4L)); baja.setClavePrograma("OPT-BAJA"); baja.setTipoBaja("Baja parcial");
        estado.setMateriasBajas(Collections.singletonList(baja));
        contexto.getContextoBase().setEstadoAcademico(estado);
        UnidadDecisionInscripcionDTO reprobadaB1 = unidadPreseleccion(1L, "REP", "OBLIGATORIA", 2, 1, "REPROBADA");
        UnidadDecisionInscripcionDTO reprobadaB2 = unidadPreseleccion(2L, "REP", "OBLIGATORIA", 2, 2, "REPROBADA");
        UnidadDecisionInscripcionDTO optativaB1 = unidadPreseleccion(4L, "OPT-BAJA", "OPTATIVA", 3, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO optativaB2 = unidadPreseleccion(5L, "OPT-BAJA", "OPTATIVA", 3, 2, "POR_CURSAR");
        List<UnidadDecisionInscripcionDTO> unidades = Arrays.asList(reprobadaB1, reprobadaB2, optativaB1, optativaB2);
        contexto.getUnidadesMapaPlan().addAll(unidades);
        agregarInscripcionObligatoriaHistorica(contexto, 99L, "H4", 4, "2026-2");

        servicio.aplicarPreseleccionPeriodoInscripcion(contexto, unidades, Collections.emptyMap());

        assertTrue(Boolean.TRUE.equals(reprobadaB1.getPreseleccionada()));
        assertFalse(Boolean.TRUE.equals(reprobadaB2.getPreseleccionada()));
        assertTrue(Boolean.TRUE.equals(optativaB1.getPreseleccionada()));
        assertFalse(Boolean.TRUE.equals(optativaB2.getPreseleccionada()));
        assertEquals(optativaB1.getPrioridad(), "Recuperación (baja autorizada)");
    }

    @Test
    public void bloque16Rn42BloqueaConfirmacionSiOmiteAnteriorNuncaInscrita() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setSemestreReferenciaRn69(Integer.valueOf(5));
        UnidadDecisionInscripcionDTO anterior = unidadPreseleccion(1L, "ANT", "OBLIGATORIA", 3, 1, "POR_CURSAR");
        UnidadDecisionInscripcionDTO nueva = unidadPreseleccion(2L, "NUEVA", "OBLIGATORIA", 5, 1, "POR_CURSAR");
        contexto.getUnidades().add(anterior); contexto.getUnidades().add(nueva);
        ResultadoSimulacionDTO resultado = new ResultadoSimulacionDTO();

        Method validar = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "bloquearOmisionesObligatoriasAnteriores", AsistenteInscripcionContextoDTO.class, List.class,
                ResultadoSimulacionDTO.class);
        validar.setAccessible(true);
        validar.invoke(servicio, contexto, Collections.singletonList(Long.valueOf(2L)), resultado);

        assertEquals(resultado.getMotivos().size(), 1);
        assertEquals(resultado.getMotivos().get(0).getCodigo(), "OBLIGATORIA_ANTERIOR_OMITIDA_RN_4_2_E");
        assertTrue(Boolean.TRUE.equals(resultado.getMotivos().get(0).getBloqueante()));
        assertTrue(resultado.getMotivos().get(0).getMensajeDetallado().contains("ANT"));
    }

    /**
     * Ruta usada para armar la tabla del Simulador: una reprobación previa no
     * crea por sí misma un prerrequisito para una UD de séptimo. La condición
     * de avance de quinto la resuelve el motor V2 contra la selección.
     */
    @Test
    public void bloque14NoBloqueaSeptimoPorCierreAnualHeredadoSinSeriacionDirecta() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        InscripcionService inscripcion = Mockito.mock(InscripcionService.class);
        ConfiguracionCargaIrregularDTO configuracion = new ConfiguracionCargaIrregularDTO();
        configuracion.setMinReprobadasPriorizarAsistente(Integer.valueOf(4));
        Mockito.when(inscripcion.obtenerConfiguracionCargaIrregular(Mockito.anyLong())).thenReturn(configuracion);
        inyectar(servicio, "inscripcionService", inscripcion);
        InscripcionContextoDTO contexto = new InscripcionContextoDTO();
        InscripcionPersonaDTO persona = new InscripcionPersonaDTO();
        persona.setIdPlan(Long.valueOf(1L));
        contexto.setInscripcionPersona(persona);
        EstadoAcademicoDTO estado = new EstadoAcademicoDTO();
        InscripcionMateriasReprobadasDTO pendiente = new InscripcionMateriasReprobadasDTO();
        pendiente.setClavePrograma("EFDC");
        pendiente.setTipoPrograma("Obligatoria");
        pendiente.setEstructura("Semestre 3");
        estado.setMateriasReprobadas(Collections.singletonList(pendiente));
        contexto.setEstadoAcademico(estado);

        UnidadDecisionInscripcionDTO septimo = unidadPreseleccion(77L, "S7", "Obligatoria", 7, 1, "POR_CURSAR");
        Method aplicar = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "aplicarRestriccionesNormativas", UnidadDecisionInscripcionDTO.class, InscripcionContextoDTO.class);
        aplicar.setAccessible(true);
        aplicar.invoke(servicio, septimo, contexto);

        assertFalse(Boolean.TRUE.equals(septimo.getBloqueada()));
        assertTrue(Boolean.TRUE.equals(septimo.getSeleccionable()));
    }

    @Test
    public void bloque14ValidacionDelSimuladorAdjuntaLaDecisionV2DeLaSeleccionActual() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setCargaMinima(Integer.valueOf(1));
        contexto.setCargaMaxima(Integer.valueOf(6));
        UnidadDecisionInscripcionDTO quinto = unidadPreseleccion(5L, "EAA", "OBLIGATORIA", 5, 1, "POR_CURSAR");
        contexto.getUnidades().add(quinto);

        ContextoEvaluacionCurricularV2Adapter adaptador = Mockito.mock(ContextoEvaluacionCurricularV2Adapter.class);
        ContextoEvaluacionCurricularV2DTO contextoV2 = new ContextoEvaluacionCurricularV2DTO();
        ResultadoEvaluacionCurricularV2DTO resultadoV2 = new ResultadoEvaluacionCurricularV2DTO();
        EvaluacionCurricularV2Service evaluador = Mockito.mock(EvaluacionCurricularV2Service.class);
        Mockito.when(adaptador.construirDesdeAsistente(contexto)).thenReturn(contextoV2);
        Mockito.when(evaluador.evaluarSombra(contextoV2)).thenReturn(resultadoV2);
        inyectar(servicio, "contextoEvaluacionCurricularV2Adapter", adaptador);
        inyectar(servicio, "evaluacionCurricularV2Service", evaluador);

        Method evaluar = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "evaluarSeleccion", AsistenteInscripcionContextoDTO.class, List.class, Boolean.TYPE);
        evaluar.setAccessible(true);
        ResultadoSimulacionDTO resultado = (ResultadoSimulacionDTO) evaluar.invoke(servicio, contexto,
                Collections.singletonList(Long.valueOf(5L)), Boolean.FALSE);

        assertEquals(resultado.getEvaluacionCurricularV2(), resultadoV2);
        assertEquals(contextoV2.getIdsUnidadesPretendidas(), Collections.singletonList(Long.valueOf(5L)));
    }

    @Test
    public void bloque14NoExponeCierreAnualComoPrerrequisitoGenerico() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        AsistenteInscripcionContextoDTO asistente = new AsistenteInscripcionContextoDTO();
        asistente.setCierreAnualCumplido(Boolean.FALSE);
        asistente.setAnioObligatorioPendiente(Integer.valueOf(2));
        InscripcionContextoDTO contexto = new InscripcionContextoDTO();
        contexto.setEstadoAcademico(new EstadoAcademicoDTO());

        Method mapear = AsistenteInscripcionServiceImpl.class.getDeclaredMethod(
                "mapearPendientesYReglas", AsistenteInscripcionContextoDTO.class, InscripcionContextoDTO.class);
        mapear.setAccessible(true);
        mapear.invoke(servicio, asistente, contexto);

        assertFalse(asistente.getReglasActivas().contains("Cierre anual pendiente"));
        assertTrue(asistente.getPendientesCriticos().isEmpty());
    }

    private AsistenteInscripcionContextoDTO contextoPeriodoOperativoConCincoPeriodosPrevios() {
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setEstadoOperativoSimulador("INSCRIPCION_REINSCRIPCION_OPERATIVA");
        contexto.setPeriodoActivo("2027-1");
        contexto.setCargaMaxima(Integer.valueOf(6));
        for (String periodo : Arrays.asList("2024-1", "2024-2", "2025-1", "2025-2", "2026-1")) {
            PeriodoTrayectoriaV2DTO trayectoria = new PeriodoTrayectoriaV2DTO();
            trayectoria.setPeriodo(periodo); trayectoria.setInscripcionFormal(Boolean.TRUE);
            contexto.getPeriodosTrayectoriaV2().add(trayectoria);
        }
        return contexto;
    }

    private UnidadDecisionInscripcionDTO unidadPreseleccion(Long id, String clave, String tipo, int semestre,
            int bloque, String estatus) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(id); unidad.setClave(clave); unidad.setTipoUd(tipo);
        unidad.setSemestre(Integer.valueOf(semestre)); unidad.setBloque(Integer.valueOf(bloque));
        unidad.setEstatusHistorico(estatus); unidad.setOfertada(Boolean.TRUE);
        unidad.setSeleccionable(Boolean.TRUE); unidad.setBloqueada(Boolean.FALSE);
        return unidad;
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
        // La oferta de respaldo recibe la referencia ya resuelta por RN 6.9;
        // no debe volver a derivarla del número de periodos de esta ayuda.
        contexto.setSemestreReferenciaRn69(Integer.valueOf(5));
        return contexto;
    }

    private PeriodoTrayectoriaV2DTO periodoTrayectoria(String periodo) {
        PeriodoTrayectoriaV2DTO registro = new PeriodoTrayectoriaV2DTO();
        registro.setPeriodo(periodo);
        registro.setInscripcionFormal(Boolean.TRUE);
        registro.setParticipacionGrupo(Boolean.TRUE);
        return registro;
    }

    private void agregarInscripcionObligatoriaHistorica(AsistenteInscripcionContextoDTO contexto, Long id,
            String clave, int semestre, String periodo) {
        UnidadDecisionInscripcionDTO unidad = unidadPreseleccion(id, clave, "OBLIGATORIA", semestre, 1, "APROBADA");
        unidad.setOfertada(Boolean.FALSE);
        contexto.getUnidadesMapaPlan().add(unidad);
        IntentoAcreditacionUnidadV2DTO intento = new IntentoAcreditacionUnidadV2DTO();
        intento.setIdPrograma(id); intento.setPeriodo(periodo); intento.setEstado(EstadoIntentoAcreditacionV2.ACREDITADO);
        contexto.getHistorialIntentosV2().add(intento);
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
