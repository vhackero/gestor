package mx.gob.sedesol.basegestor.service.impl.gestionescolar;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionContextoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.InscripcionMateriasDTO;
import mx.gob.sedesol.basegestor.commons.utils.InscripcionUtils;

final class ControlAvanceInscripcion {
    private static final String PERIODO_INICIO_RN61 = "2027-1";

    static boolean correspondeAlPeriodo(String periodo) {
        return periodo == null || periodo.compareTo(PERIODO_INICIO_RN61) >= 0;
    }

    List<InscripcionMateriasDTO> evaluar(InscripcionContextoDTO contexto, ObjectNode evidencia, Set<Integer> niveles,
            List<InscripcionMateriasDTO> oferta, boolean rezagoSevero, Set<InscripcionMateriasDTO> regularizacion,
            Predicate<InscripcionMateriasDTO> prerrequisito, Predicate<JsonNode> adeudoVigente) {
        Map<Long, Set<Long>> requeridas = contexto.getPendientesPorUnidadDeAvance();
        requeridas.clear();
        List<InscripcionMateriasDTO> habilitadas = new ArrayList<>();
        List<Map<String, Object>> decisiones = new ArrayList<>();
        Map<InscripcionMateriasDTO, Map<String, Object>> condicionadas = new LinkedHashMap<>();
        Map<Integer, List<JsonNode>> bases = new HashMap<>();
        Map<Long, InscripcionMateriasDTO> opciones = oferta.stream().collect(Collectors.toMap(
            InscripcionMateriasDTO::getIdPrograma, ud -> ud, (primera, otra) -> primera));
        for (InscripcionMateriasDTO ud : oferta) {
            int semestre = InscripcionUtils.obtenerNumeroSemestre(ud.getEstructura());
            if (!niveles.contains(semestre)) {
                habilitadas.add(ud);
                continue;
            }
            List<JsonNode> base = bases.computeIfAbsent(semestre, nivel -> obtenerBase(evidencia, nivel));
            Long proceso = ud.getIdProcesoInscripcion();
            Map<Long, String> publicadas = obtenerPublicadas(evidencia, proceso);
            Set<String> bloques = new HashSet<>(publicadas.values());
            List<Map<String, Object>> pendientes = new ArrayList<>();
            Set<Long> incorporar = new LinkedHashSet<>();
            boolean revisar = false;
            boolean considerarFaltaOferta = false;
            for (JsonNode item : base) {
                if (item.path(4).asInt() == 1) {
                    continue;
                }
                long id = item.path(0).asLong();
                String causa = causaPendiente(contexto, evidencia, item, adeudoVigente.test(item));
                String disponibilidad = disponibilidad(evidencia, id, proceso, item.path(2).asText(), bloques, publicadas, opciones);
                InscripcionMateriasDTO opcion = opciones.get(id);
                if ("OFERTADA".equals(disponibilidad) && opcion != null && utilizable(opcion) && prerrequisito.test(opcion)) {
                    incorporar.add(id);
                }
                considerarFaltaOferta |= Arrays.asList("FUERA_DE_OFERTA","FUERA_DEL_BLOQUE","GRUPO_NO_ABIERTO","GRUPO_CANCELADO")
                    .contains(disponibilidad);
                revisar |= "POR_CONCILIAR".equals(causa) || "IMPEDIMENTO_SIN_SUSTENTO".equals(disponibilidad);
                Map<String, Object> dato = new LinkedHashMap<>();
                dato.put("idPrograma", id);
                dato.put("nombre", item.path(1).asText());
                dato.put("causa", causa);
                dato.put("disponibilidad", disponibilidad);
                Boolean reprobada = "POR_CONCILIAR".equals(causa) ? null : Boolean.valueOf("REPROBACION".equals(causa));
                dato.put("afectaRegularidadPorAdeudo", reprobada);
                dato.put("cuentaComoReprobada", reprobada);
                dato.put("consumeOportunidadPorResultado", reprobada);
                pendientes.add(dato);
            }
            String decision;
            List<Long> impedimentos = obtenerImpedimentos(evidencia, ud, publicadas);
            if (rezagoSevero) {
                decision = regularizacion.contains(ud) ? "REGULARIZACION_EXCLUSIVA" : "REZAGO_SEVERO";
            } else if (evidencia.path("periodoEvaluado").isNull() || !evidencia.hasNonNull("periodoEvaluado") || base.isEmpty()
                    || revisar || !baseComprobable(evidencia, semestre)) {
                decision = "REQUIERE_REVISION";
            } else if (!impedimentos.isEmpty()) {
                decision = "IMPEDIMENTO_INSTITUCIONAL_O_VIGENCIA_POR_CONFIRMAR";
            } else if (!Objects.equals(ud.getIdPlan(), contexto.getInscripcionPersona().getIdPlan())
                    || (ud.getIdAntecedenteCondicionado() == null && !prerrequisito.test(ud))) {
                decision = "REQUISITOS_DE_LA_UD";
            } else if (incorporar.size() + 1 > Integer.parseInt(contexto.getCargaMaximaActual())) {
                decision = "PRIORIDADES_EXCEDEN_CARGA_MAXIMA";
            } else {
                decision = pendientes.isEmpty() ? "AVANCE_ORDINARIO"
                    : considerarFaltaOferta ? "AVANCE_CONDICIONADO_CON_FALTA_DE_OFERTA" : "AVANCE_CONDICIONADO";
                habilitadas.add(ud);
                requeridas.put(ud.getIdPrograma(), incorporar);
            }
            Map<String,Object> dato = new LinkedHashMap<>();
            dato.put("idPrograma", ud.getIdPrograma());
            dato.put("nombreUnidad", ud.getNombreTentativoPrograma());
            dato.put("nivelEvaluado", semestre);
            dato.put("decision", decision);
            dato.put("pendientes", pendientes);
            dato.put("pendientesPrioritarias", incorporar);
            dato.put("adeudosVigentes", contexto.getEstadoAcademico().getMateriasReprobadas().size());
            dato.put("impedimentos", impedimentos);
            decisiones.add(dato);
            if (requeridas.containsKey(ud.getIdPrograma())
                    && ud.getIdAntecedenteCondicionado() != null && !prerrequisito.test(ud)) {
                condicionadas.put(ud, dato);
            }
        }
        Set<Long> antecedentesSeleccionados = habilitadas.stream()
            .filter(ud -> Boolean.TRUE.equals(ud.getCheck()) && utilizable(ud))
            .map(InscripcionMateriasDTO::getIdPrograma)
            .collect(Collectors.toSet());
        condicionadas.forEach((ud, dato) -> {
            if (!antecedentesSeleccionados.contains(ud.getIdAntecedenteCondicionado())) {
                habilitadas.remove(ud);
                requeridas.remove(ud.getIdPrograma());
                dato.put("decision", "REQUISITOS_DE_LA_UD");
            }
        });
        if (!decisiones.isEmpty()) {
            evidencia.set("controlAvanceInscripcion",
                new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(decisiones));
        }
        return habilitadas;
    }

    private List<JsonNode> obtenerBase(JsonNode evidencia, int semestre) {
        List<JsonNode> base = new ArrayList<>();
        for (JsonNode ud : evidencia.path("mapaObligatorioAvance")) {
            int nivel = nivel(ud);
            if (nivel > 0 && nivel < semestre) {
                base.add(ud);
            }
        }
        return base;
    }

    private boolean baseComprobable(JsonNode evidencia, int semestre) {
        Set<Integer> niveles = new HashSet<>();
        for (JsonNode ud : evidencia.path("mapaObligatorioAvance")) {
            if (nivel(ud) == 0) {
                return false;
            }
            niveles.add(nivel(ud));
        }
        for (int nivel = 1; nivel < semestre; nivel++) {
            if (!niveles.contains(nivel)) {
                return false;
            }
        }
        return true;
    }

    private int nivel(JsonNode ud) {
        String nombre = ud.path(3).asText("");
        return nombre.matches("(?i)Semestre [1-9][0-9]*") ? InscripcionUtils.obtenerNumeroSemestre(nombre) : 0;
    }

    private String causaPendiente(InscripcionContextoDTO c, JsonNode evidencia, JsonNode ud, boolean adeudo) {
        long id = ud.path(0).asLong();
        if (adeudo) {
            return "REPROBACION";
        }
        if (c.getObligatoriasNuncaInscritas().contains(id)) {
            return "FALTA_INSCRIPCION";
        }
        String causa = "POR_CONCILIAR";
        String periodoBaja = "";
        for (JsonNode baja : evidencia.path("bajas")) {
            if (baja.path(2).asLong() == id && baja.path(7).asInt() == 1
                    && baja.path(8).asText().matches("[0-9]{4}-[12]")
                    && baja.path(8).asText().equals(baja.path(9).asText())
                    && baja.path(8).asText().compareTo(periodoBaja) >= 0) {
                int tipo = baja.path(6).asInt();
                periodoBaja = baja.path(8).asText();
                causa = tipo == 1 ? "BAJA_PARCIAL" : (tipo == 2 || tipo == 7) ? "BAJA_TEMPORAL" : "POR_CONCILIAR";
            }
        }
        for (JsonNode intento : evidencia.path("historial")) {
            if (intento.path(3).asLong() == id && intento.path(5).asText().compareTo(periodoBaja) > 0) {
                return "POR_CONCILIAR";
            }
        }
        return causa;
    }

    private Map<Long, String> obtenerPublicadas(JsonNode evidencia, Long proceso) {
        Map<Long, String> publicadas = new HashMap<>();
        for (JsonNode ud : evidencia.path("ofertaPublicadaAvance")) {
            if (proceso != null && proceso.equals(ud.path(2).asLong())) {
                publicadas.put(ud.path(0).asLong(), ud.path(1).asText());
            }
        }
        return publicadas;
    }

    private String disponibilidad(JsonNode evidencia, long id, Long proceso, String bloque, Set<String> bloques,
            Map<Long, String> publicadas, Map<Long, InscripcionMateriasDTO> opciones) {
        if (!publicadas.containsKey(id)) {
            return !bloques.isEmpty() && !bloques.contains(bloque) ? "FUERA_DEL_BLOQUE" : "FUERA_DE_OFERTA";
        }
        if (contieneUnidad(evidencia.path("cuposAgotadosAvance"), id)) {
            return "CUPO_AGOTADO";
        }
        if (!contieneUnidad(evidencia.path("unidadesConGruposHabilitadosAvance"), id)) {
            boolean hayConstancia = false;
            for (JsonNode impedimento : evidencia.path("impedimentosAvance")) {
                String causa = impedimento.path(3).asText();
                if (impedimento.path(1).asLong() == id && Objects.equals(proceso, impedimento.path(2).asLong())
                        && cierreDeGrupo(causa)) {
                    if (documentado(impedimento)) {
                        return causa;
                    }
                    hayConstancia = true;
                }
            }
            if (hayConstancia) {
                return "IMPEDIMENTO_SIN_SUSTENTO";
            }
        }
        InscripcionMateriasDTO opcion = opciones.get(id);
        return opcion != null && utilizable(opcion) ? "OFERTADA" : "OFERTADA_CON_RESTRICCION";
    }

    private boolean contieneUnidad(JsonNode unidades, long id) {
        for (JsonNode unidad : unidades) {
            if (unidad.asLong() == id) {
                return true;
            }
        }
        return false;
    }

    private boolean cierreDeGrupo(String causa) {
        return "GRUPO_NO_ABIERTO".equals(causa) || "GRUPO_CANCELADO".equals(causa);
    }

    private List<Long> obtenerImpedimentos(JsonNode evidencia, InscripcionMateriasDTO ud, Map<Long, String> publicadas) {
        List<Long> ids = new ArrayList<>();
        for (JsonNode dato : evidencia.path("impedimentosAvance")) {
            if ((!dato.path(1).isNull() && !Objects.equals(ud.getIdPrograma(), dato.path(1).asLong()))
                    || (!dato.path(2).isNull() && !Objects.equals(ud.getIdProcesoInscripcion(), dato.path(2).asLong()))) {
                continue;
            }
            String causa = dato.path(3).asText();
            if (!"FUERA_DE_VIGENCIA".equals(dato.path(7).asText())
                    && ("MEDIDA_ADMINISTRATIVA".equals(causa) || "RESTRICCION_PLAN".equals(causa)
                        || (cierreDeGrupo(causa) && publicadas.containsKey(ud.getIdPrograma())
                            && !contieneUnidad(evidencia.path("unidadesConGruposHabilitadosAvance"), ud.getIdPrograma())))) {
                ids.add(dato.path(0).asLong());
            }
        }
        return ids;
    }

    private boolean documentado(JsonNode dato) {
        return !dato.path(4).asText("").trim().isEmpty() && !dato.path(5).asText("").trim().isEmpty()
            && !dato.path(6).asText("").trim().isEmpty();
    }

    private boolean utilizable(InscripcionMateriasDTO ud) {
        return (!Boolean.TRUE.equals(ud.getDisabled()) || Boolean.TRUE.equals(ud.getCheck()))
            && (ud.getOportunidades() == null || !ud.getOportunidades().isAgotada());
    }
}
