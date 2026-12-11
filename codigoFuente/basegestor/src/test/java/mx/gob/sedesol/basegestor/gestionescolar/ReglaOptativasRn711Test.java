package mx.gob.sedesol.basegestor.gestionescolar;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.MotivoDecisionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.ResultadoSimulacionDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.ReglaOptativasRn711;

/**
 * R5 (RN 7.1 / 7.1.1), perfil con la forma de REG-06-02: 4 optativas acreditadas
 * y PRINVEST reprobada (5 de 8 espacios; quedan 3). Optativas de S3 en B1:
 * BAICAMPO, BAIDOCUM y REACADEM.
 */
public class ReglaOptativasRn711Test {

    private final UnidadDecisionInscripcionDTO prinvest = ud("PRINVEST", 1, "NO_ACREDITADA");
    private final UnidadDecisionInscripcionDTO baicampo = ud("BAICAMPO", 1, "NO_INSCRITA");
    private final UnidadDecisionInscripcionDTO baidocum = ud("BAIDOCUM", 1, "NO_INSCRITA");
    private final UnidadDecisionInscripcionDTO reacademB2 = ud("REACADEM", 2, "NO_INSCRITA");
    private final UnidadDecisionInscripcionDTO inartifiB2 = ud("INARTIFI", 2, "NO_INSCRITA");

    @Test
    public void segundaOptativaNuevaEnElMismoBloqueSeAlertaYElRecursamientoCuentaAparte() {
        List<MotivoDecisionDTO> motivos = validar(Arrays.asList(prinvest, baicampo, baidocum));
        assertEquals(motivos.size(), 1);
        assertEquals(motivos.get(0).getCodigo(), "OPTATIVA_DUPLICADA_EN_BLOQUE");
        assertTrue(motivos.get(0).getMensajeDetallado().contains("BAICAMPO, BAIDOCUM"));
    }

    @Test
    public void unaNuevaPorBloqueMasElRecursamientoEsValida() {
        assertTrue(validar(Arrays.asList(prinvest, baicampo, reacademB2)).isEmpty());
    }

    @Test
    public void noSeRebasanLosOchoEspacios() {
        AsistenteInscripcionContextoDTO contexto = contexto();
        contexto.getUnidades().add(ud("OPTAC05", 1, "ACREDITADA"));
        contexto.getUnidades().add(ud("OPTAC06", 1, "ACREDITADA"));
        ResultadoSimulacionDTO resultado = new ResultadoSimulacionDTO();
        ReglaOptativasRn711.validar(contexto, Arrays.asList(baicampo, reacademB2), resultado);
        assertEquals(resultado.getMotivos().size(), 1);
        assertEquals(resultado.getMotivos().get(0).getCodigo(), "OPTATIVAS_REQUERIDAS_SIN_ESPACIO");
        assertTrue(resultado.getMotivos().get(0).getMensajeDetallado().contains("tienes 7 de 8"));
        assertTrue(validar(Arrays.asList(baicampo, inartifiB2)).isEmpty(), "5 + 2 = 7 de 8");
    }

    @Test
    public void rn71dYeConAdeudoYReferenciaTercero() {
        UnidadDecisionInscripcionDTO andhuman = ud("ANDHUMAN", 2, "NO_INSCRITA");
        andhuman.setSemestre(Integer.valueOf(2));
        List<String> codigos = codigos(validarConV2(3, 1, Arrays.asList(prinvest, andhuman), andhuman));
        assertEquals(codigos, Arrays.asList("OPTATIVA_SEMESTRE_REFERENCIA_OMITIDA", "OPTATIVA_OTRO_SEMESTRE_NO_PERMITIDA"));
    }

    @Test
    public void rn71dRegularNoPuedeOmitirLaDelSemestreDeReferencia() {
        UnidadDecisionInscripcionDTO andhuman = ud("ANDHUMAN", 2, "NO_INSCRITA");
        andhuman.setSemestre(Integer.valueOf(2));
        assertEquals(codigos(validarConV2(3, 0, Arrays.asList(andhuman), andhuman)),
                Arrays.asList("OPTATIVA_SEMESTRE_REFERENCIA_OMITIDA"));
        assertTrue(validarConV2(3, 0, Arrays.asList(baicampo), null).isEmpty());
    }

    @Test
    public void rn71eDesdeQuintoConAdeudoPermiteRequeridaAnteriorYConRn64NoAplica() {
        UnidadDecisionInscripcionDTO pecritic = ud("PECRITIC", 2, "NO_INSCRITA");
        pecritic.setSemestre(Integer.valueOf(4));
        assertTrue(validarConV2(5, 2, Arrays.asList(pecritic), pecritic).isEmpty());
        assertTrue(codigos(validarConV2(5, 4, Arrays.asList(pecritic), pecritic)).isEmpty(), "RN 6.4 la resuelve V2");
    }

    private List<MotivoDecisionDTO> validarConV2(int referencia, int adeudos, List<UnidadDecisionInscripcionDTO> seleccion,
            UnidadDecisionInscripcionDTO extraUniverso) {
        AsistenteInscripcionContextoDTO contexto = contexto();
        for (UnidadDecisionInscripcionDTO u : contexto.getUnidades()) u.setOfertada(Boolean.TRUE);
        if (extraUniverso != null) {
            extraUniverso.setOfertada(Boolean.TRUE);
            contexto.getUnidades().add(extraUniverso);
        }
        ResultadoSimulacionDTO resultado = new ResultadoSimulacionDTO();
        mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO v2 =
                new mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO();
        v2.setSemestreReferencia(Integer.valueOf(referencia));
        v2.setAdeudosVigentes(Integer.valueOf(adeudos));
        resultado.setEvaluacionCurricularV2(v2);
        ReglaOptativasRn711.validar(contexto, seleccion, resultado);
        return resultado.getMotivos();
    }

    private List<String> codigos(List<MotivoDecisionDTO> motivos) {
        List<String> codigos = new ArrayList<String>();
        for (MotivoDecisionDTO motivo : motivos) codigos.add(motivo.getCodigo());
        return codigos;
    }

    private List<MotivoDecisionDTO> validar(List<UnidadDecisionInscripcionDTO> seleccion) {
        ResultadoSimulacionDTO resultado = new ResultadoSimulacionDTO();
        ReglaOptativasRn711.validar(contexto(), seleccion, resultado);
        return resultado.getMotivos();
    }

    private AsistenteInscripcionContextoDTO contexto() {
        List<UnidadDecisionInscripcionDTO> unidades = new ArrayList<UnidadDecisionInscripcionDTO>();
        for (int i = 1; i <= 4; i++) unidades.add(ud("OPTAC0" + i, 1, "ACREDITADA"));
        unidades.add(prinvest);
        unidades.add(baicampo);
        unidades.add(baidocum);
        unidades.add(reacademB2);
        AsistenteInscripcionContextoDTO contexto = new AsistenteInscripcionContextoDTO();
        contexto.setUnidades(unidades);
        return contexto;
    }

    private UnidadDecisionInscripcionDTO ud(String clave, int bloque, String estatus) {
        UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
        unidad.setUdId(Long.valueOf(Math.abs(clave.hashCode())));
        unidad.setClave(clave);
        unidad.setTipoUd("Optativa");
        unidad.setSemestre(Integer.valueOf(3));
        unidad.setBloque(Integer.valueOf(bloque));
        unidad.setEstatusHistorico(estatus);
        return unidad;
    }
}
