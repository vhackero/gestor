package mx.gob.sedesol.gestorweb.beans.gestionaprendizaje.alumnoview;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.UnidadDecisionInscripcionDTO;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.AsistenteInscripcionServiceImpl;

/** Acciones y riesgos del Simulador generados en servicio: gestor en tercera persona; optativa "Opcional". */
public class SimuladorTextosServicioPersonaTest {

    @Test
    public void accionesYRiesgosDelServicioSeAdaptanATerceraPersonaEnGestor() throws Exception {
        AsistenteInscripcionServiceImpl servicio = new AsistenteInscripcionServiceImpl();
        Method accion = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("construirAccionSugerida", UnidadDecisionInscripcionDTO.class);
        Method riesgo = AsistenteInscripcionServiceImpl.class.getDeclaredMethod("construirRiesgo", UnidadDecisionInscripcionDTO.class);
        accion.setAccessible(true);
        riesgo.setAccessible(true);
        List<String> textos = new ArrayList<String>();
        for (UnidadDecisionInscripcionDTO ud : variantes()) {
            textos.add((String) accion.invoke(servicio, ud));
            textos.add((String) riesgo.invoke(servicio, ud));
        }
        UnidadDecisionInscripcionDTO opcional = new UnidadDecisionInscripcionDTO();
        opcional.setEstatusPeriodo("OPCIONAL");
        assertEquals(accion.invoke(servicio, opcional),
                "Puedes incluirla si tu carga lo permite; no es necesaria para cubrir la carga mínima del periodo.");

        TablaCurricularAsistidaBean gestor = Mockito.mock(TablaCurricularAsistidaBean.class, Mockito.CALLS_REAL_METHODS);
        Field campo = TablaCurricularAsistidaBean.class.getDeclaredField("vistaGestor");
        campo.setAccessible(true);
        campo.set(gestor, Boolean.TRUE);
        assertEquals(gestor.adaptarAccionSugeridaGestor((String) accion.invoke(servicio, opcional)),
                "El estudiante puede incluirla si su carga lo permite; no es necesaria para cubrir la carga mínima del periodo.");
        for (String texto : textos) {
            if (texto == null || texto.isEmpty()) continue;
            String adaptado = " " + gestor.adaptarAccionSugeridaGestor(texto) + " ";
            for (String segunda : new String[] { " tu ", " tus ", "Puedes", " puedes ", "Podrías", " estás ", " tienes ", " inscribes" })
                assertFalse(adaptado.contains(segunda), texto + " -> " + adaptado);
        }
    }

    private List<UnidadDecisionInscripcionDTO> variantes() {
        List<UnidadDecisionInscripcionDTO> lista = new ArrayList<UnidadDecisionInscripcionDTO>();
        String[] estatus = { "REQUERIDA", "ALTERNATIVA", "OPCIONAL", null };
        for (String e : estatus) {
            for (int i = 0; i < 4; i++) {
                UnidadDecisionInscripcionDTO ud = new UnidadDecisionInscripcionDTO();
                ud.setEstatusPeriodo(e);
                ud.setPrioritaria(Boolean.valueOf(i == 0));
                ud.setBloqueada(Boolean.valueOf(i == 1));
                ud.setRecomendada(Boolean.valueOf(i == 2));
                ud.setTipoUd(i == 0 ? "Optativa" : "Obligatoria");
                ud.setOfertada(Boolean.valueOf(i != 3));
                lista.add(ud);
            }
        }
        return lista;
    }
}
