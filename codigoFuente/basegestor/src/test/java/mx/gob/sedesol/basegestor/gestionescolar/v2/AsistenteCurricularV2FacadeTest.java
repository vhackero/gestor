package mx.gob.sedesol.basegestor.gestionescolar.v2;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertSame;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.AsistenteInscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.ContextoEvaluacionCurricularV2Adapter;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.EvaluacionCurricularV2Service;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.AsistenteCurricularV2FacadeImpl;

public class AsistenteCurricularV2FacadeTest {

	@Test
	public void f12A3U01ReutilizaAdaptadorYEvaluadorComunParaElAsistente() throws Exception {
		AsistenteInscripcionContextoDTO fuente = new AsistenteInscripcionContextoDTO();
		ContextoEvaluacionCurricularV2DTO contextoV2 = new ContextoEvaluacionCurricularV2DTO();
		ResultadoEvaluacionCurricularV2DTO esperado = new ResultadoEvaluacionCurricularV2DTO();
		ContextoEvaluacionCurricularV2Adapter adaptador = Mockito.mock(ContextoEvaluacionCurricularV2Adapter.class);
		EvaluacionCurricularV2Service evaluador = Mockito.mock(EvaluacionCurricularV2Service.class);
		Mockito.when(adaptador.construirDesdeAsistente(fuente)).thenReturn(contextoV2);
		Mockito.when(evaluador.evaluarSombra(contextoV2)).thenReturn(esperado);
		AsistenteCurricularV2FacadeImpl fachada = new AsistenteCurricularV2FacadeImpl();
		inyectar(fachada, "adaptadorEvaluacion", adaptador);
		inyectar(fachada, "evaluadorCurricular", evaluador);

		assertSame(fachada.evaluarSombra(fuente), esperado);
		Mockito.verify(adaptador).construirDesdeAsistente(fuente);
		Mockito.verify(evaluador).evaluarSombra(contextoV2);
	}

	@Test
	public void respuestasDelAsistenteVirtualMantienenSingularYPluralDeUnidades() throws Exception {
		AsistenteCurricularV2FacadeImpl fachada = new AsistenteCurricularV2FacadeImpl();
		Method describir = AsistenteCurricularV2FacadeImpl.class.getDeclaredMethod("describirUnidades",
				int.class, String.class, String.class);
		describir.setAccessible(true);

		assertEquals(describir.invoke(fachada, 1, "unidad didáctica pendiente", "unidades didácticas pendientes"),
				"1 unidad didáctica pendiente");
		assertEquals(describir.invoke(fachada, 2, "unidad didáctica pendiente", "unidades didácticas pendientes"),
				"2 unidades didácticas pendientes");
	}

	private void inyectar(Object objetivo, String nombre, Object valor) throws Exception {
		Field campo = objetivo.getClass().getDeclaredField(nombre);
		campo.setAccessible(true);
		campo.set(objetivo, valor);
	}
}
