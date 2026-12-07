package mx.gob.sedesol.basegestor.administracion;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

import java.util.Date;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;

import org.apache.log4j.Logger;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.admin.PlantillaDTO;
import mx.gob.sedesol.basegestor.commons.dto.admin.ResultadoDTO;
import mx.gob.sedesol.basegestor.commons.utils.ResultadoTransaccionEnum;
import mx.gob.sedesol.basegestor.model.entities.admin.TblPlantilla;
import mx.gob.sedesol.basegestor.model.repositories.admin.PlantillaRepo;
import mx.gob.sedesol.basegestor.service.admin.PlantillaService;
import mx.gob.sedesol.basegestor.service.impl.admin.PlantillaServiceImpl;

public class PlantillaServiceTest {
	
	private static final Logger logger = Logger.getLogger(PlantillaServiceTest.class);
	
	private PlantillaService plantillaService;
	private PlantillaRepo plantillaRepo;

	/** La suite no debe requerir el contexto completo ni su base H2 para validar el servicio. */
	@BeforeMethod
	public void iniciarServicio() {
		plantillaRepo = Mockito.mock(PlantillaRepo.class);
		PlantillaServiceImpl servicio = new PlantillaServiceImpl();
		inyectar(servicio, "plantillaRepo", plantillaRepo);
		plantillaService = servicio;
	}

	@Test
	public void buscarTodos() {
		Mockito.when(plantillaRepo.findAll()).thenReturn(Arrays.asList(plantillaEntidad(1L)));
		List<PlantillaDTO> lista = plantillaService.findAll();
		assertThat(lista, is(not(empty())));
	}
	
	@Test
	public void buscarPorId() {
		Mockito.when(plantillaRepo.findOne(1L)).thenReturn(plantillaEntidad(1L));
		PlantillaDTO dto = plantillaService.buscarPorId(1L);
		assertThat(dto, is(not(nullValue())));
	}
	
	@Test
	public void buscarPorIdNull() {
		PlantillaDTO dto = plantillaService.buscarPorId(0L);
		assertThat(dto,  is(nullValue()));
	}
	
	@Test
	public void persistirExito() {
		PlantillaDTO dto = new PlantillaDTO();
		dto.setNombre("Plantilla");
		dto.setUsuarioCreo(1L);
		Mockito.when(plantillaRepo.save(Mockito.any(TblPlantilla.class))).thenReturn(plantillaEntidad(1L));
		
		try {
			ResultadoDTO<PlantillaDTO> resultado = plantillaService.guardar(dto);

			assertThat(resultado.getResultado(), is(ResultadoTransaccionEnum.EXITOSO));
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			assertTrue(false);
		}
	}
	
	@Test
	public void persistirFalloNulo() {
		PlantillaDTO dto = null;
		
		try {
			ResultadoDTO<PlantillaDTO> resultado = plantillaService.guardar(dto);

			assertThat(resultado.getResultado(), is(ResultadoTransaccionEnum.FALLIDO));
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			assertTrue(false);
		}
	}
	
	@Test
	public void persistirFalloDatos() {
		PlantillaDTO dto = new PlantillaDTO();
		
		try {
			ResultadoDTO<PlantillaDTO> resultado = plantillaService.guardar(dto);

			assertThat(resultado.getResultado(), is(ResultadoTransaccionEnum.FALLIDO));
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			assertTrue(false);
		}
	}
	
	@Test
	public void actualizarExito() {
		PlantillaDTO dto = new PlantillaDTO();
		dto.setNombre("Plantilla");
		dto.setUsuarioModifico(1L);
		dto.setFechaActualizacion(new Date());
		Mockito.when(plantillaRepo.saveAndFlush(Mockito.any(TblPlantilla.class))).thenReturn(plantillaEntidad(1L));
		
		try {
			ResultadoDTO<PlantillaDTO> resultado = plantillaService.actualizar(dto);

			assertThat(resultado.getResultado(), is(ResultadoTransaccionEnum.EXITOSO));
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			assertTrue(false);
		}
	}
	
	@Test
	public void actualizarFalloNulo() {
		PlantillaDTO dto = null;
		
		try {
			ResultadoDTO<PlantillaDTO> resultado = plantillaService.actualizar(dto);

			assertThat(resultado.getResultado(), is(ResultadoTransaccionEnum.FALLIDO));
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			assertTrue(false);
		}
	}
	
	@Test
	public void actualizarFalloDatos() {
		PlantillaDTO dto = new PlantillaDTO();
		
		try {
			ResultadoDTO<PlantillaDTO> resultado = plantillaService.actualizar(dto);

			assertThat(resultado.getResultado(), is(ResultadoTransaccionEnum.FALLIDO));
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			assertTrue(false);
		}
	}
	
	@Test
	public void eliminarExito() {
		PlantillaDTO dto = new PlantillaDTO();
		dto.setIdPlantilla(2L);
		dto.setNombre("Plantilla");
		dto.setUsuarioModifico(1L);
		dto.setFechaActualizacion(new Date());
		dto.setFechaActualizacion(new Date());
		
		try {
			ResultadoDTO<PlantillaDTO> resultado = plantillaService.eliminar(dto);

			assertThat(resultado.getResultado(), is(ResultadoTransaccionEnum.EXITOSO));
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			assertTrue(false);
		}
	}
	
	@Test
	public void eliminarFalloNulo() {
		PlantillaDTO dto = null;
		
		try {
			ResultadoDTO<PlantillaDTO> resultado = plantillaService.eliminar(dto);

			assertThat(resultado.getResultado(), is(ResultadoTransaccionEnum.FALLIDO));
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			assertTrue(false);
		}
	}
	
	@Test
	public void eliminarFalloDatos() {
		PlantillaDTO dto = new PlantillaDTO();
		
		try {
			ResultadoDTO<PlantillaDTO> resultado = plantillaService.eliminar(dto);

			assertThat(resultado.getResultado(), is(ResultadoTransaccionEnum.FALLIDO));
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			assertTrue(false);
		}
	}

	private TblPlantilla plantillaEntidad(Long id) {
		TblPlantilla entidad = new TblPlantilla();
		entidad.setIdPlantilla(id);
		entidad.setNombre("Plantilla");
		return entidad;
	}

	private void inyectar(Object destino, String campo, Object valor) {
		try {
			Field field = destino.getClass().getDeclaredField(campo);
			field.setAccessible(true);
			field.set(destino, valor);
		} catch (Exception e) {
			throw new AssertionError("No fue posible preparar la prueba unitaria de Plantilla", e);
		}
	}

}
