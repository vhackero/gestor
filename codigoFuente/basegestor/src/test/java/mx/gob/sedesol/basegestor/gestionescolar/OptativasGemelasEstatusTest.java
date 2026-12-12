package mx.gob.sedesol.basegestor.gestionescolar;

import static org.testng.Assert.assertEquals;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.AsistenteInscripcionServiceImpl;

/**
 * REG-06-02: BAICAMPO y BAIDOCUM salían "Recomendada" en B1 y "Opcional" en B2,
 * y REACADEM "Opcional", con 4 optativas requeridas pendientes. El corte por
 * fila no tiene base normativa (RN 7.1 / 7.1.1): mientras falten requeridas,
 * toda optativa elegible es recomendada; sólo con el requisito cubierto es opcional.
 */
public class OptativasGemelasEstatusTest {

    @Test
    public void conRequeridasPendientesLasGemelasNoSeVuelvenOpcionales() throws Exception {
        List<UnidadDecisionInscripcionDTO> unidades = optativas();
        aplicar(unidades, 4);
        for (UnidadDecisionInscripcionDTO unidad : unidades)
            assertEquals(unidad.getEstatusPeriodo(), "RECOMENDADA", unidad.getClave() + "/B" + unidad.getBloque());
    }

    @Test
    public void conElRequisitoCubiertoTodasSonOpcionales() throws Exception {
        List<UnidadDecisionInscripcionDTO> unidades = optativas();
        aplicar(unidades, 0);
        for (UnidadDecisionInscripcionDTO unidad : unidades)
            assertEquals(unidad.getEstatusPeriodo(), "OPCIONAL", unidad.getClave() + "/B" + unidad.getBloque());
    }

    private void aplicar(List<UnidadDecisionInscripcionDTO> unidades, int pendientes) throws Exception {
        Class<?> tipo = Class.forName(AsistenteInscripcionServiceImpl.class.getName() + "$CoberturaCurricularInfo");
        Constructor<?> constructor = tipo.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object cobertura = constructor.newInstance();
        Method set = tipo.getDeclaredMethod("setOptativasObligatoriasPendientes", int.class);
        set.setAccessible(true);
        set.invoke(cobertura, Integer.valueOf(pendientes));
        Method metodo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("aplicarReglasOptativasElectivas",
                List.class, tipo, InscripcionContextoDTO.class);
        metodo.setAccessible(true);
        metodo.invoke(new AsistenteInscripcionServiceImpl(), unidades, cobertura, new InscripcionContextoDTO());
    }

    private List<UnidadDecisionInscripcionDTO> optativas() {
        List<UnidadDecisionInscripcionDTO> unidades = new ArrayList<UnidadDecisionInscripcionDTO>();
        long id = 1L;
        for (String clave : new String[] { "BAIDOCUM", "BAICAMPO", "REACADEM" })
            for (int bloque = 1; bloque <= 2; bloque++) {
                UnidadDecisionInscripcionDTO unidad = new UnidadDecisionInscripcionDTO();
                unidad.setUdId(Long.valueOf(id++));
                unidad.setClave(clave);
                unidad.setTipoUd("Optativa");
                unidad.setSemestre(Integer.valueOf(3));
                unidad.setBloque(Integer.valueOf(bloque));
                unidad.setEstatusHistorico("NO_INSCRITA");
                unidad.setEstatusPeriodo("RECOMENDADA");
                unidad.setOfertada(Boolean.TRUE);
                unidades.add(unidad);
            }
        return unidades;
    }
}
