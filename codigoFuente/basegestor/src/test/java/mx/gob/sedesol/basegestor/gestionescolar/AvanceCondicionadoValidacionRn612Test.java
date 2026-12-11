package mx.gob.sedesol.basegestor.gestionescolar;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CodigoMotivoCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.DecisionUnidadCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EvaluacionCargaAcademicaV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.AsistenteInscripcionServiceImpl;

/**
 * "Validar selección" con avance condicionado (RN 6.1.2), perfil con la forma de
 * REG-06-02: PRINVEST reprobada y 4 obligatorias de 3.º ofertadas pendientes.
 */
public class AvanceCondicionadoValidacionRn612Test {

    @Test
    public void quintoSinIncluirPendientesOfertadasMarcaPendienteOmitida() throws Exception {
        List<MotivoDecisionDTO> motivos = validar(Arrays.asList(70L, 300L, 301L, 302L, 500L));
        assertEquals(motivos.size(), 1);
        assertEquals(motivos.get(0).getCodigo(), CodigoMotivoCurricularV2.PENDIENTE_OMITIDA_AVANCE_CONDICIONADO.name());
        assertTrue(motivos.get(0).getMensajeDetallado().endsWith("ofertadas: DE3OBL03."), motivos.get(0).getMensajeDetallado());
    }

    @Test
    public void quintoConTodasLasPendientesNoAgregaMotivo() throws Exception {
        assertTrue(validar(Arrays.asList(70L, 300L, 301L, 302L, 303L, 500L)).isEmpty());
    }

    @Test
    public void quintoConAntecedenteNoAcreditadoNoProcede() throws Exception {
        List<MotivoDecisionDTO> motivos = validar(Arrays.asList(70L, 300L, 301L, 302L, 303L, 501L));
        assertEquals(motivos.size(), 1);
        assertEquals(motivos.get(0).getCodigo(), "AVANCE_CONDICIONADO_SERIACION_QUINTO");
    }

    private List<MotivoDecisionDTO> validar(List<Long> seleccion) throws Exception {
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        List<UnidadDecisionInscripcionDTO> unidades = new ArrayList<UnidadDecisionInscripcionDTO>();
        unidades.add(unidad(70L, "PRINVEST", 1));
        for (int i = 0; i < 4; i++) unidades.add(unidad(300L + i, "DE3OBL0" + i, 3));
        unidades.add(unidad(500L, "DEDEAUTO", 5));
        unidades.add(unidad(501L, "DEMEARCO", 5));
        contexto.setUnidades(unidades);
        ResultadoEvaluacionCurricularV2DTO v2 = new ResultadoEvaluacionCurricularV2DTO();
        DecisionUnidadCurricularV2DTO reprobada = new DecisionUnidadCurricularV2DTO();
        reprobada.setIdPrograma(70L);
        reprobada.getMotivos().add(CodigoMotivoCurricularV2.REPROBACION_ACUMULADA);
        v2.getDecisiones().add(reprobada);
        EvaluacionCargaAcademicaV2DTO control = new EvaluacionCargaAcademicaV2DTO();
        control.setAplicaCtr01(Boolean.TRUE);
        control.setAccesoOrdinarioQuinto(Boolean.FALSE);
        control.setAplicaRn64(Boolean.FALSE);
        for (int i = 0; i < 4; i++) control.getObligatoriasPendientesRn611().add(Long.valueOf(300L + i));
        control.getDecisionesPorUdQuintoRn61().add("500:REQUIERE_REVISION");
        control.getDecisionesPorUdQuintoRn61().add("501:NO_PROCEDE_POR_SERIACION_DIRECTA");
        v2.setEvaluacionCargaAcademica(control);
        ResultadoSimulacionDTO resultado = new ResultadoSimulacionDTO();
        resultado.setEvaluacionCurricularV2(v2);
        Method metodo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("validarAvanceCondicionadoRn612",
                AsistenteInscripcionContextoDTO.class, List.class, ResultadoSimulacionDTO.class);
        metodo.setAccessible(true);
        metodo.invoke(new AsistenteInscripcionServiceImpl(), contexto, seleccion, resultado);
        return resultado.getMotivos();
    }

    private UnidadDecisionInscripcionDTO unidad(long id, String clave, int semestre) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(Long.valueOf(id));
        unidad.setClave(clave);
        unidad.setSemestre(Integer.valueOf(semestre));
        unidad.setOfertada(Boolean.TRUE);
        return unidad;
    }
}
