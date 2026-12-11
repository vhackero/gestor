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
