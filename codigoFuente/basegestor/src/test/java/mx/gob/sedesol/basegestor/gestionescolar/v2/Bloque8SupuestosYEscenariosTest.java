package mx.gob.sedesol.basegestor.gestionescolar.v2;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Method;
import java.util.Date;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoIntentoAcreditacionV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.IntentoAcreditacionUnidadV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ParametrosCurricularesV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ResultadoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.UnidadEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoUnidadCurricularV2;
import mx.gob.sedesol.basegestor.model.repositories.gestionescolar.InscripcionRepository;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.EvaluacionCurricularV2ServiceImpl;
import mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2.EscenariosPruebaCurricularV2ServiceImpl;

/** Cobertura de G1/G2 y del bloqueo seguro del proveedor externo de pruebas. */
public class Bloque8SupuestosYEscenariosTest {
    @AfterMethod public void limpiarPropiedades() {
        System.clearProperty("V2_G1_ACTA_ABIERTA"); System.clearProperty("V2_G2_ACTA_CERRADA");
        System.clearProperty("V2_ESCENARIOS_PRUEBA_HABILITADOS"); System.clearProperty("V2_ESCENARIOS_PRUEBA_PERSONAS");
        System.clearProperty("V2_ESCENARIOS_PRUEBA_ARCHIVO");
    }

    @Test public void g1ActaAbiertaEsEnCursoConEventoAbiertoOTerminado() throws Exception {
        assertEquals(mapear(null, 0, -1).getEstado(), EstadoIntentoAcreditacionV2.EN_CURSO);
        assertEquals(mapear(null, 0, 1).getEstado(), EstadoIntentoAcreditacionV2.EN_CURSO);
        assertEquals(mapear(null, 1, -1).getEstado(), EstadoIntentoAcreditacionV2.NO_DETERMINADO);
        assertEquals(mapear(null, 1, 1).getEstado(), EstadoIntentoAcreditacionV2.NO_DETERMINADO);
    }

    @Test public void g2CalificacionBajaSoloEsDefinitivaConActaCerrada() throws Exception {
        assertEquals(mapear(0D, 0, 1).getEstado(), EstadoIntentoAcreditacionV2.EN_CURSO);
        assertEquals(mapear(55D, 0, 1).getEstado(), EstadoIntentoAcreditacionV2.EN_CURSO);
        assertEquals(mapear(0D, 1, 1).getEstado(), EstadoIntentoAcreditacionV2.REPROBADO);
        assertEquals(mapear(55D, 1, 1).getEstado(), EstadoIntentoAcreditacionV2.REPROBADO);
    }

    @Test public void proveedorNoActuaSinBanderaONoAutorizado() throws Exception {
        File archivo = escenario();
        ContextoEvaluacionCurricularV2DTO contexto = contexto(901L);
        System.setProperty("V2_ESCENARIOS_PRUEBA_ARCHIVO", archivo.getAbsolutePath());
        new EscenariosPruebaCurricularV2ServiceImpl().aplicar(contexto);
        assertTrue(contexto.getEscenariosPrueba().isEmpty());
        System.setProperty("V2_ESCENARIOS_PRUEBA_HABILITADOS", "true");
        System.setProperty("V2_ESCENARIOS_PRUEBA_PERSONAS", "902");
        new EscenariosPruebaCurricularV2ServiceImpl().aplicar(contexto);
        assertTrue(contexto.getEscenariosPrueba().isEmpty());
        assertFalse(Boolean.TRUE.equals(contexto.getMedidaAdministrativaRegistrada()));
        archivo.delete();
    }

    @Test public void proveedorAplicaSoloEscenarioExternoAPersonaAutorizada() throws Exception {
        File archivo = escenario();
        System.setProperty("V2_ESCENARIOS_PRUEBA_HABILITADOS", "true");
        System.setProperty("V2_ESCENARIOS_PRUEBA_PERSONAS", "901");
        System.setProperty("V2_ESCENARIOS_PRUEBA_ARCHIVO", archivo.getAbsolutePath());
        ContextoEvaluacionCurricularV2DTO contexto = contexto(901L);
        new EscenariosPruebaCurricularV2ServiceImpl().aplicar(contexto);
        assertEquals(contexto.getEscenariosPrueba().size(), 1);
        assertEquals(contexto.getEscenariosPrueba().get(0), "B8-G4-EXCEPCION");
        assertEquals(contexto.getReferenciaConvocatoriaOResolucionRn62(), "CONV-2024-PRUEBA");
        assertEquals(contexto.getExcepcionesInstitucionales().size(), 1);
        archivo.delete();
    }

    @DataProvider(name = "tiposEscenario") public Object[][] tiposEscenario() {
        return new Object[][] { {"C2"}, {"G3"}, {"Q3"}, {"Q12"}, {"Q10"}, {"GLPI"}, {"RN_9_1"}, {"MAPA_PE2027"}, {"G1"} };
    }

    @Test(dataProvider = "tiposEscenario") public void proveedorRegistraCadaTipoDeFuenteExterna(String tipo) throws Exception {
        File archivo = escenarioConFuente(tipo, true);
        System.setProperty("V2_ESCENARIOS_PRUEBA_HABILITADOS", "true");
        System.setProperty("V2_ESCENARIOS_PRUEBA_PERSONAS", "901");
        System.setProperty("V2_ESCENARIOS_PRUEBA_ARCHIVO", archivo.getAbsolutePath());
        ContextoEvaluacionCurricularV2DTO contexto = contexto(901L);
        new EscenariosPruebaCurricularV2ServiceImpl().aplicar(contexto);
        assertTrue(contexto.getEvidenciasActividad().contains("ESCENARIO_FUENTE:" + tipo + ":CONFIRMADA"));
        archivo.delete();
    }

    @Test(dataProvider = "tiposEscenario") public void proveedorNoInfiereCuandoFaltaCadaFuenteExterna(String tipo) throws Exception {
        File archivo = escenarioConFuente(tipo, false);
        System.setProperty("V2_ESCENARIOS_PRUEBA_HABILITADOS", "true");
        System.setProperty("V2_ESCENARIOS_PRUEBA_PERSONAS", "901");
        System.setProperty("V2_ESCENARIOS_PRUEBA_ARCHIVO", archivo.getAbsolutePath());
        ContextoEvaluacionCurricularV2DTO contexto = contexto(901L);
        new EscenariosPruebaCurricularV2ServiceImpl().aplicar(contexto);
        assertFalse(contexto.getEvidenciasActividad().contains("ESCENARIO_FUENTE:" + tipo + ":CONFIRMADA"));
        archivo.delete();
    }

    @Test public void rn95TrazaLosSupuestosProvisionalesG1YG2() {
        ContextoEvaluacionCurricularV2DTO contexto = contexto(901L);
        contexto.setAmbitoRnPe2024_2027("APLICA"); contexto.setFechaEvaluacion(new Date());
        contexto.setParametrosCurriculares(new ParametrosCurricularesV2DTO());
        UnidadEvaluacionCurricularV2DTO unidad = new UnidadEvaluacionCurricularV2DTO();
        unidad.setIdPrograma(Long.valueOf(8L)); unidad.setClave("PRUEBA"); unidad.setTipoUd("Obligatoria");
        unidad.setSemestre(Integer.valueOf(1)); unidad.setBloque("B1"); unidad.setOfertada(Boolean.TRUE);
        unidad.setEstado(EstadoUnidadCurricularV2.NO_CURSADA);
        IntentoAcreditacionUnidadV2DTO g1 = new IntentoAcreditacionUnidadV2DTO();
        g1.setEstado(EstadoIntentoAcreditacionV2.EN_CURSO); g1.setEvidenciaFuente("SUPUESTO_PROVISIONAL_G1:PRUEBA");
        IntentoAcreditacionUnidadV2DTO g2 = new IntentoAcreditacionUnidadV2DTO();
        g2.setEstado(EstadoIntentoAcreditacionV2.EN_CURSO); g2.setEvidenciaFuente("SUPUESTO_PROVISIONAL_G2:PRUEBA");
        unidad.getIntentosAcreditacion().add(g1); unidad.getIntentosAcreditacion().add(g2); contexto.getUnidades().add(unidad);
        ResultadoEvaluacionCurricularV2DTO resultado = new EvaluacionCurricularV2ServiceImpl().evaluarSombra(contexto);
        assertTrue(resultado.getTrazas().stream().anyMatch(t -> "SUPUESTO_PROVISIONAL_G1".equals(t.getResultado())));
        assertTrue(resultado.getTrazas().stream().anyMatch(t -> "SUPUESTO_PROVISIONAL_G2".equals(t.getResultado())));
    }

    private ContextoEvaluacionCurricularV2DTO contexto(Long persona) { ContextoEvaluacionCurricularV2DTO c = new ContextoEvaluacionCurricularV2DTO(); c.setIdPersona(persona); c.setPeriodoNormativo("2027-1"); return c; }
    private IntentoAcreditacionUnidadV2DTO mapear(Double calificacion, int acta, int diasFin) throws Exception {
        Date fecha = new Date(System.currentTimeMillis() + diasFin * 86400000L);
        Object[] fila = {Long.valueOf(1L), Long.valueOf(1L), "2027-1", Long.valueOf(1L), calificacion, null, null, fecha, Integer.valueOf(acta), fecha, Integer.valueOf(0), Integer.valueOf(0)};
        Method metodo = InscripcionRepository.class.getDeclaredMethod("mapearIntentoCurricularV2", Object[].class); metodo.setAccessible(true);
        return (IntentoAcreditacionUnidadV2DTO) metodo.invoke(new InscripcionRepository(), new Object[] {fila});
    }
    private File escenario() throws Exception {
        File archivo = File.createTempFile("escenarios-v2", ".json");
        FileWriter salida = new FileWriter(archivo);
        salida.write("{\"escenarios\":[{\"id\":\"B8-G4-EXCEPCION\",\"personas\":[901],\"periodo\":\"2027-1\",\"contexto\":{\"referenciaConvocatoriaOResolucionRn62\":\"CONV-2024-PRUEBA\",\"excepcionInstitucional\":{\"referencia\":\"EXC-1\",\"autoridad\":\"PRUEBA\",\"aplicable\":true}}}]} ");
        salida.close(); return archivo;
    }
    private File escenarioConFuente(String tipo, boolean presente) throws Exception {
        File archivo = File.createTempFile("escenarios-v2", ".json");
        FileWriter salida = new FileWriter(archivo);
        salida.write("{\"escenarios\":[{\"id\":\"B8-" + tipo + "\",\"personas\":[901],\"periodo\":\"2027-1\""
                + (presente ? ",\"fuentes\":{\"" + tipo + "\":\"CONFIRMADA\"}" : "") + "}]} ");
        salida.close(); return archivo;
    }
}
