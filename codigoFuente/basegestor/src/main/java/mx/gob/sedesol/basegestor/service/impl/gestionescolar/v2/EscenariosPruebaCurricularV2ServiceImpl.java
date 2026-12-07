package mx.gob.sedesol.basegestor.service.impl.gestionescolar.v2;

import java.io.File;
import org.codehaus.jackson.JsonNode;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.stereotype.Service;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ContextoEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.ExcepcionInstitucionalCurricularV2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.EstadoUnidadCurricularV2;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.v2.UnidadEvaluacionCurricularV2DTO;
import mx.gob.sedesol.basegestor.service.gestionescolar.v2.EscenariosPruebaCurricularV2Service;

/**
 * Complemento estrictamente de lectura para validar fuentes que todavía no
 * existen. El archivo vive fuera del WAR y sólo se usa con bandera JVM y
 * personas de prueba expresamente autorizadas.
 */
@Service("escenariosPruebaCurricularV2Service")
public class EscenariosPruebaCurricularV2ServiceImpl implements EscenariosPruebaCurricularV2Service {
    static final String PROPIEDAD_HABILITADO = "V2_ESCENARIOS_PRUEBA_HABILITADOS";
    static final String PROPIEDAD_PERSONAS = "V2_ESCENARIOS_PRUEBA_PERSONAS";
    static final String PROPIEDAD_ARCHIVO = "V2_ESCENARIOS_PRUEBA_ARCHIVO";

    @Override
    public void aplicar(ContextoEvaluacionCurricularV2DTO contexto) {
        if (!habilitadoPara(contexto)) return;
        String ruta = System.getProperty(PROPIEDAD_ARCHIVO);
        if (ruta == null || ruta.trim().isEmpty()) return;
        File archivo = new File(ruta.trim());
        if (!archivo.isFile() || !archivo.canRead()) return;
        try {
            JsonNode raiz = new ObjectMapper().readTree(archivo);
            JsonNode escenarios = raiz == null ? null : raiz.get("escenarios");
            if (escenarios == null || !escenarios.isArray()) return;
            for (JsonNode escenario : escenarios) aplicarSiCorresponde(contexto, escenario);
        } catch (Exception e) {
            // Un archivo de prueba inválido no degrada ni sustituye información real.
        }
    }

    private boolean habilitadoPara(ContextoEvaluacionCurricularV2DTO contexto) {
        if (!Boolean.parseBoolean(System.getProperty(PROPIEDAD_HABILITADO, "false"))) return false;
        if (contexto == null || contexto.getIdPersona() == null) return false;
        String autorizadas = System.getProperty(PROPIEDAD_PERSONAS, "");
        for (String valor : autorizadas.split(","))
            if (String.valueOf(contexto.getIdPersona()).equals(valor.trim())) return true;
        return false;
    }

    private void aplicarSiCorresponde(ContextoEvaluacionCurricularV2DTO contexto, JsonNode escenario) {
        if (escenario == null || !personaIncluida(contexto.getIdPersona(), escenario.get("personas"))) return;
        String periodo = texto(escenario, "periodo");
        if (periodo != null && contexto.getPeriodoNormativo() != null && !periodo.equals(contexto.getPeriodoNormativo())) return;
        String id = texto(escenario, "id");
        if (id == null) return;
        if (!contexto.getEscenariosPrueba().contains(id)) contexto.getEscenariosPrueba().add(id);
        contexto.getEvidenciasActividad().add("ESCENARIO_DE_PRUEBA:" + id);
        JsonNode datos = escenario.get("contexto");
        if (datos != null) aplicarContexto(contexto, datos);
        JsonNode parametros = escenario.get("parametros");
        if (parametros != null && contexto.getParametrosCurriculares() != null) {
            if (parametros.has("calendarioConfirmacionAjusteB2"))
                contexto.getParametrosCurriculares().setCalendarioConfirmacionAjusteB2(texto(parametros, "calendarioConfirmacionAjusteB2"));
            if (parametros.has("referenciaGlpiRn616"))
                contexto.getEvidenciasActividad().add("REFERENCIA_GLPI_RN616:" + texto(parametros, "referenciaGlpiRn616"));
        }
        JsonNode fuentes = escenario.get("fuentes");
        if (fuentes != null && fuentes.isObject()) {
            java.util.Iterator<String> nombres = fuentes.getFieldNames();
            while (nombres.hasNext()) {
                String nombre = nombres.next();
                contexto.getEvidenciasActividad().add("ESCENARIO_FUENTE:" + nombre + ":" + texto(fuentes, nombre));
            }
        }
        JsonNode unidades = escenario.get("unidades");
        if (unidades != null && unidades.isArray()) for (JsonNode unidad : unidades) aplicarUnidad(contexto, unidad);
    }

    private boolean personaIncluida(Long idPersona, JsonNode personas) {
        if (personas == null || !personas.isArray()) return false;
        for (JsonNode persona : personas) if (String.valueOf(idPersona).equals(persona.asText())) return true;
        return false;
    }

    private void aplicarContexto(ContextoEvaluacionCurricularV2DTO contexto, JsonNode datos) {
        if (datos.has("referenciaConvocatoriaOResolucionRn62")) contexto.setReferenciaConvocatoriaOResolucionRn62(texto(datos, "referenciaConvocatoriaOResolucionRn62"));
        if (datos.has("medidaAdministrativaRegistrada")) contexto.setMedidaAdministrativaRegistrada(Boolean.valueOf(datos.get("medidaAdministrativaRegistrada").asBoolean()));
        if (datos.has("alcanceMedidaAdministrativa")) contexto.setAlcanceMedidaAdministrativa(texto(datos, "alcanceMedidaAdministrativa"));
        if (datos.has("inicioVigenciaMedidaAdministrativa")) contexto.setInicioVigenciaMedidaAdministrativa(texto(datos, "inicioVigenciaMedidaAdministrativa"));
        if (datos.has("finVigenciaMedidaAdministrativa")) contexto.setFinVigenciaMedidaAdministrativa(texto(datos, "finVigenciaMedidaAdministrativa"));
        if (datos.has("condicionVigenciaMedidaAdministrativa")) contexto.setCondicionVigenciaMedidaAdministrativa(texto(datos, "condicionVigenciaMedidaAdministrativa"));
        JsonNode excepcion = datos.get("excepcionInstitucional");
        if (excepcion != null && excepcion.isObject()) {
            ExcepcionInstitucionalCurricularV2DTO valor = new ExcepcionInstitucionalCurricularV2DTO();
            valor.setReferencia(texto(excepcion, "referencia")); valor.setAutoridad(texto(excepcion, "autoridad"));
            valor.setReglasComprendidas(texto(excepcion, "reglasComprendidas")); valor.setCriterioBeneficiarios(texto(excepcion, "criterioBeneficiarios"));
            valor.setProceso(texto(excepcion, "proceso")); valor.setPeriodoAplicacion(texto(excepcion, "periodoAplicacion"));
            valor.setInicioVigencia(texto(excepcion, "inicioVigencia")); valor.setFinVigencia(texto(excepcion, "finVigencia"));
            valor.setAlcance(texto(excepcion, "alcance")); valor.setAplicable(Boolean.valueOf(excepcion.path("aplicable").asBoolean(false)));
            valor.setRevocada(Boolean.valueOf(excepcion.path("revocada").asBoolean(false)));
            contexto.getExcepcionesInstitucionales().add(valor);
        }
    }

    private void aplicarUnidad(ContextoEvaluacionCurricularV2DTO contexto, JsonNode datos) {
        if (datos == null || !datos.has("idPrograma")) return;
        Long id = Long.valueOf(datos.get("idPrograma").asLong());
        for (UnidadEvaluacionCurricularV2DTO unidad : contexto.getUnidades()) {
            if (unidad == null || !id.equals(unidad.getIdPrograma())) continue;
            if (datos.has("ofertada")) unidad.setOfertada(Boolean.valueOf(datos.get("ofertada").asBoolean()));
            if (datos.has("seleccionableOrigen")) unidad.setSeleccionableOrigen(Boolean.valueOf(datos.get("seleccionableOrigen").asBoolean()));
            if (datos.has("estado")) try { unidad.setEstado(EstadoUnidadCurricularV2.valueOf(datos.get("estado").asText())); } catch (IllegalArgumentException e) { /* conserva real */ }
            if (datos.has("idAdeudoOptativaOriginal")) unidad.setIdAdeudoOptativaOriginal(Long.valueOf(datos.get("idAdeudoOptativaOriginal").asLong()));
            if (datos.has("sustitucionesUtilizadas")) unidad.setSustitucionesUtilizadas(Integer.valueOf(datos.get("sustitucionesUtilizadas").asInt()));
            if (datos.has("seriadaDirecta")) unidad.setSeriacionDirectaConocida(Boolean.valueOf(datos.get("seriadaDirecta").asBoolean()));
            if (datos.has("seminarioTitulacion")) unidad.setComponenteSeminarioTitulacion(Boolean.valueOf(datos.get("seminarioTitulacion").asBoolean()));
            unidad.getReferenciasHistoricas().add("ESCENARIO_DE_PRUEBA");
        }
    }

    private String texto(JsonNode nodo, String campo) { return nodo != null && nodo.has(campo) && !nodo.get(campo).isNull() ? nodo.get(campo).asText() : null; }
}
