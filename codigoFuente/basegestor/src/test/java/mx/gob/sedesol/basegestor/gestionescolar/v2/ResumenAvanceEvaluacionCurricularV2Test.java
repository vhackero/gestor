package mx.gob.sedesol.basegestor.gestionescolar.v2;

import static org.testng.Assert.assertEquals;

import java.math.BigDecimal;
import java.util.Date;

import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.CausaPendienteUnidadV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoUnidadCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.UnidadEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.EvaluacionCurricularV2ServiceImpl;

/** Verifica la fuente V2 compartida de unidades, créditos y adeudos. */
public class ResumenAvanceEvaluacionCurricularV2Test {

    @Test
    public void resumeUnaSolaVezLaUdPublicadaEnAmbosBloquesYSeparaElAdeudo() {
        ContextoEvaluacionCurricularV2DTO contexto = contexto();
        contexto.getUnidades().add(unidad(10L, "ACR", EstadoUnidadCurricularV2.ACREDITADA, 8, "B1"));
        contexto.getUnidades().add(unidad(11L, "OPT", EstadoUnidadCurricularV2.ACREDITADA, 6, "B1"));
        contexto.getUnidades().add(unidad(11L, "OPT", EstadoUnidadCurricularV2.ACREDITADA, 6, "B2"));
        contexto.getUnidades().add(unidad(12L, "REP", EstadoUnidadCurricularV2.REPROBADA, 8, "B1"));
        contexto.getUnidades().add(unidad(13L, "BJA", EstadoUnidadCurricularV2.BAJA_PARCIAL, 8, "B2"));

        ResultadoEvaluacionCurricularV2DTO resultado = new EvaluacionCurricularV2ServiceImpl().evaluarSombra(contexto);

        assertEquals(resultado.getUnidadesAcreditadas(), Integer.valueOf(2));
        assertEquals(resultado.getTotalUnidadesPlan(), Integer.valueOf(4));
        assertEquals(resultado.getCreditosAcreditados(), Integer.valueOf(14));
        assertEquals(resultado.getCreditosTotalesPlan(), Integer.valueOf(340));
        assertEquals(resultado.getAdeudosVigentes(), Integer.valueOf(1));
    }

    private ContextoEvaluacionCurricularV2DTO contexto() {
        ContextoEvaluacionCurricularV2DTO contexto = new ContextoEvaluacionCurricularV2DTO();
        contexto.setAmbitoRnPe2024_2027("APLICA");
        contexto.setVersionReglas("RN-PE2024-2027-act-20261210");
        contexto.setFechaEvaluacion(new Date(0L));
        contexto.setSemestreReferencia(Integer.valueOf(5));
        contexto.setActividadAcademicaComprobada(Boolean.TRUE);
        contexto.setPermanenciaDentroLimiteComprobada(Boolean.TRUE);
        contexto.setDictaminacionEgresoConocida(Boolean.TRUE);
        contexto.setCreditosTotalesPrograma(new BigDecimal("340"));
        return contexto;
    }

    private UnidadEvaluacionCurricularV2DTO unidad(Long id, String clave, EstadoUnidadCurricularV2 estado,
            int creditos, String bloque) {
        UnidadEvaluacionCurricularV2DTO unidad = new UnidadEvaluacionCurricularV2DTO();
        unidad.setIdPrograma(id);
        unidad.setClave(clave);
        unidad.setTipoUd("Obligatoria");
        unidad.setSemestre(Integer.valueOf(3));
        unidad.setBloque(bloque);
        unidad.setCreditosCurriculares(new BigDecimal(creditos));
        unidad.setEstado(estado);
        unidad.setOfertada(Boolean.TRUE);
        unidad.setGrupoActivoConocido(Boolean.TRUE);
        unidad.setCupoDisponibleConocido(Boolean.TRUE);
        unidad.setSeleccionableOrigen(Boolean.TRUE);
        if (estado == EstadoUnidadCurricularV2.REPROBADA) {
            unidad.setCausa(CausaPendienteUnidadV2.REPROBACION);
            unidad.setReprobacionVigenteConocida(Boolean.TRUE);
            unidad.setReprobacionPeriodoPrevioConocida(Boolean.TRUE);
        } else if (estado == EstadoUnidadCurricularV2.BAJA_PARCIAL) {
            unidad.setCausa(CausaPendienteUnidadV2.BAJA_PARCIAL);
        }
        return unidad;
    }
}
