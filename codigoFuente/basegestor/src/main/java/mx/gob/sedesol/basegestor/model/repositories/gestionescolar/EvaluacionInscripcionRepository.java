package mx.gob.sedesol.basegestor.model.repositories.gestionescolar;

import java.util.*;
import javax.persistence.Query;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Evidencia reproducible de 1.3/6.9/9.5; nunca deduce periodos desde la fecha de captura. */
public final class EvaluacionInscripcionRepository {

    private final InscripcionRepository repo;
    public EvaluacionInscripcionRepository(InscripcionRepository repo) { this.repo=repo; }
    @SuppressWarnings("unchecked")
    private List<Object[]> filas(String sql, Long persona, Long plan) {
        Query q=repo.entityManager.createNativeQuery(sql);
        if(sql.contains(":persona"))q.setParameter("persona",persona);
        if(sql.contains(":plan"))q.setParameter("plan",plan);
        return q.getResultList();
    }
    private long n(Object v) {
        if (v instanceof Boolean) return Boolean.TRUE.equals(v) ? 1L : 0L;
        return v == null ? 0L : ((Number) v).longValue();
    }
    private void completarEvidenciaAvance(Map<String,Object> evidencia, Long persona, Long plan, Date fecha, String periodo) {
        String acreditada = "EXISTS(SELECT 1 FROM rel_grupo_participante gp JOIN tbl_grupos g ON g.id=gp.id_grupo "
            + "JOIN tbl_eventos ev ON ev.id_evento=g.id_evento JOIN tbl_ficha_descriptiva_programa origen ON origen.id_programa=ev.id_programa "
            + "WHERE gp.id_persona_participante=:persona AND g.acta_cerrada=1 AND gp.calificacion_final>=origen.calificacion_min_aprobatoria "
            + "AND origen.calificacion_min_aprobatoria>0 AND " + repo.mismaUnidad("f","origen") + " AND "
            + repo.participacionSinBaja("gp","g","ev","origen") + ")";
        evidencia.put("mapaObligatorioAvance", filas(
            "SELECT f.id_programa AS ud,f.nombre_tentativo AS nombre,b.nombre AS bloque,s.nombre AS semestre,"
            + acreditada + " AS acreditada FROM tbl_ficha_descriptiva_programa f "
            + "LEFT JOIN tbl_malla_curricular b ON b.id=f.id_eje_capacitacion AND b.activo=1 "
            + "LEFT JOIN tbl_malla_curricular s ON s.id=b.id_padre AND s.activo=1 "
            + "WHERE f.id_plan=:plan AND f.id_estatus_programa=2 AND f.tipo='Obligatoria' ORDER BY f.id_programa",
            persona,plan));
        evidencia.put("ofertaPublicadaAvance", repo.entityManager.createNativeQuery(
            "SELECT DISTINCT oferta.id_programa AS ud,b.nombre AS bloque,p.proceso_inscripcion_id AS proceso "
            + "FROM rel_proceso_inscipcion_planesyprogramas oferta JOIN tbl_procesos_inscripcion p "
            + "ON p.proceso_inscripcion_id=oferta.id_proceso_inscripcion "
            + "JOIN tbl_ficha_descriptiva_programa f ON f.id_programa=oferta.id_programa "
            + "JOIN tbl_malla_curricular b ON b.id=f.id_eje_capacitacion "
            + "WHERE oferta.id_plan=:plan AND p.estatus=1 AND :fecha BETWEEN p.fecha_inicio AND p.fecha_fin "
            + "ORDER BY p.proceso_inscripcion_id,oferta.id_programa").setParameter("plan",plan).setParameter("fecha",fecha).getResultList());
        List<?> cupos = periodo == null ? Collections.emptyList() : repo.entityManager.createNativeQuery(
            "SELECT cupos.ud, MIN(CASE WHEN cupos.capacidad>0 AND cupos.ocupacion>=cupos.capacidad "
            + "THEN 1 ELSE 0 END) AS agotado FROM (SELECT f.id_programa AS ud,g.id AS grupo,g.num_max_alumnos AS capacidad, "
            + "(SELECT COUNT(DISTINCT gp.id_persona_participante) FROM rel_grupo_participante gp "
            + "WHERE gp.id_grupo=g.id AND " + repo.participacionSinBaja("gp","g","e","f") + ") AS ocupacion "
            + "FROM tbl_ficha_descriptiva_programa f JOIN tbl_eventos e ON e.id_programa=f.id_programa "
            + "JOIN tbl_grupos g ON g.id_evento=e.id_evento AND g.acta_cerrada=0 "
            + "WHERE f.id_plan=:plan AND SUBSTRING_INDEX(e.cve_evento_cap,'-',-2)=:periodo) cupos "
            + "GROUP BY cupos.ud ORDER BY cupos.ud").setParameter("plan",plan).setParameter("periodo",periodo).getResultList();
        List<Long> unidadesConGruposHabilitados = new ArrayList<>();
        List<Long> unidadesConCupoAgotado = new ArrayList<>();
        for (Object fila : cupos) {
            Object[] datos = (Object[]) fila;
            Long idUnidad = n(datos[0]);
            unidadesConGruposHabilitados.add(idUnidad);
            if (n(datos[1]) == 1) {
                unidadesConCupoAgotado.add(idUnidad);
            }
        }
        evidencia.put("unidadesConGruposHabilitadosAvance", unidadesConGruposHabilitados);
        evidencia.put("cuposAgotadosAvance", unidadesConCupoAgotado);
        evidencia.put("impedimentosAvance", repo.entityManager.createNativeQuery(
            "SELECT id, id_programa, id_proceso, causa, referencia, autoridad, alcance, "
            + "CASE WHEN causa IN ('GRUPO_NO_ABIERTO','GRUPO_CANCELADO') THEN 'VIGENTE' "
            + "WHEN fecha_inicio IS NULL OR (fecha_fin IS NULL AND NULLIF(TRIM(condicion_fin),'') IS NULL) THEN 'POR_CONFIRMAR' "
            + "WHEN fecha_inicio<=DATE(:fecha) AND (fecha_fin IS NULL OR DATE(:fecha)<=fecha_fin) THEN 'VIGENTE' "
            + "ELSE 'FUERA_DE_VIGENCIA' END AS vigencia "
            + "FROM rel_impedimento_avance_inscripcion WHERE id_plan=:plan AND activo=1 "
            + "AND (id_persona IS NULL OR id_persona=:persona) ORDER BY id")
            .setParameter("plan",plan).setParameter("persona",persona).setParameter("fecha",fecha).getResultList());
    }

    private int registrarAntecedentesReferencia(Map<String, Object> evidencia, Set<String> periodos,
            Map<String, List<Object[]>> inscripciones, List<String> motivos, Long persona, Long plan) {
        Map<Long, List<Object[]>> ubicaciones = new HashMap<>();
        for (Object[] ubicacion : filas(
                "SELECT i.id AS inscripcion_id, destino.tipo AS tipo_ud, "
                + "CAST(SUBSTRING_INDEX(s.nombre,' ',-1) AS UNSIGNED) AS semestre, "
                + "MIN(destino.id_programa) AS ud_en_plan "
                + "FROM tbl_inscripciones i JOIN tbl_ficha_descriptiva_programa origen ON origen.id_programa=i.idprograma "
                + "JOIN tbl_ficha_descriptiva_programa destino ON destino.id_plan=:plan "
                + "AND ((i.idplan=:plan AND destino.id_programa=i.idprograma) OR "
                + "(i.idplan<>:plan AND " + repo.mismaUnidad("destino", "origen") + ")) "
                + "JOIN tbl_malla_curricular b ON b.id=destino.id_eje_capacitacion "
                + "JOIN tbl_malla_curricular s ON s.id=b.id_padre "
                + "WHERE i.Idpersona=:persona AND s.nombre REGEXP '^Semestre [1-9][0-9]*$' "
                + "GROUP BY i.id, destino.tipo, s.nombre", persona, plan)) {
            ubicaciones.computeIfAbsent(n(ubicacion[0]), id -> new ArrayList<>()).add(ubicacion);
        }
        List<Map<String, Object>> antecedentes = new ArrayList<>();
        int mayorSemestre = 0;
        for (String periodo : periodos) {
            for (Object[] inscripcion : inscripciones.get(periodo)) {
                List<Object[]> opciones = ubicaciones.get(n(inscripcion[0]));
                if (n(inscripcion[5]) != 1 || opciones == null || opciones.size() != 1 || opciones.get(0)[1] == null) {
                    motivos.add(repo.textosInscripcion().obtenerTextoFormateado(
                            "gw.inscripcion.mensaje.conciliacion.correspondenciaPendiente", inscripcion[1], periodo));
                    continue;
                }
                Object[] ubicacion = opciones.get(0);
                if (!"Obligatoria".equalsIgnoreCase(ubicacion[1].toString())) continue;
                int semestre = (int) n(ubicacion[2]);
                if (semestre < mayorSemestre) continue;
                if (semestre > mayorSemestre) antecedentes.clear();
                mayorSemestre = semestre;
                Map<String, Object> antecedente = new LinkedHashMap<>();
                antecedente.put("idInscripcion", inscripcion[0]);
                antecedente.put("periodo", periodo);
                antecedente.put("idUdOrigen", inscripcion[2]);
                antecedente.put("idUdEnPlan", ubicacion[3]);
                antecedente.put("semestreCurricular", semestre);
                antecedentes.add(antecedente);
            }
        }
        evidencia.put("antecedentesSemestreReferencia", antecedentes);
        return mayorSemestre;
    }

    private String periodoEventoCursado(String periodoClave, String formatoPeriodo) {
        String periodo = "SUBSTRING_INDEX(ec.cve_evento_cap,'-',-2)";
        String codigoHistorico = "CONCAT('-',SUBSTRING(" + periodo + ",3,2),'0',RIGHT(" + periodo + ",1),'-')";
        String coincide = "(" + periodo + "=" + periodoClave + " OR LOCATE(" + codigoHistorico + ",i.groupbase)>0)";
        String periodoCoincidente = "CASE WHEN " + coincide + " THEN " + periodo + " END";
        return "(SELECT CASE WHEN COUNT(DISTINCT " + periodoCoincidente + ")=1 THEN MAX(" + periodoCoincidente + ") "
            + "WHEN COUNT(DISTINCT " + periodo + ")=1 AND NOT (COALESCE(" + periodoClave + ",'')" + formatoPeriodo
            + ") THEN MAX(" + periodo + ") END "
            + "FROM rel_grupo_participante gp JOIN tbl_grupos gc ON gc.id=gp.id_grupo AND gc.acta_cerrada=1 "
            + "JOIN tbl_eventos ec ON ec.id_evento=gc.id_evento "
            + "JOIN tbl_ficha_descriptiva_programa fc ON fc.id_programa=ec.id_programa "
            + "WHERE gp.id_persona_participante=i.Idpersona AND gp.calificacion_final IS NOT NULL "
            + "AND (ec.id_programa=i.idprograma OR (NULLIF(TRIM(f.cve_programa),'') IS NOT NULL "
            + "AND TRIM(fc.cve_programa)=TRIM(f.cve_programa))) AND " + periodo + formatoPeriodo + ")";
    }

    public String evidencia(Long persona, Long plan, Date fecha) {
        Map<String,Object> e=new LinkedHashMap<>();
        e.put("fuente","P2024-2027- Reglas de negocio_Octubre-Diciembre-091127-2347.docx");
        e.put("versionFuente", "129.0");
        e.put("sha256Fuente","afb1d409596a0f4b41acf4d2a477094b89cf97e990cb5fa80953fc9b9f651132");
        e.put("numerales",Arrays.asList("1.2","1.3","4.2","5.1","6.9","7.1.1","9.5"));
        e.put("persona",persona); e.put("plan",plan);
        List<?> actuales=repo.entityManager.createNativeQuery("SELECT DISTINCT nombre_periodo FROM tbl_periodos_inscripcion "
            + "WHERE :fecha BETWEEN fecha_inicio AND fecha_finalizacion AND nombre_periodo REGEXP '^[0-9]{4}-[12]$' ORDER BY nombre_periodo")
            .setParameter("fecha",fecha).getResultList();
        String actual=actuales.size()==1?actuales.get(0).toString():null;
        e.put("periodoEvaluado",actual);
        String periodoEvento = "SUBSTRING_INDEX(ev.cve_evento_cap,'-',-2)";
        String periodoClave = "SUBSTRING_INDEX(i.groupbase,'-',-2)";
        String formatoPeriodo = " REGEXP '^[0-9]{4}-[12]$'";
        String periodo = "COALESCE(CASE WHEN " + periodoEvento + formatoPeriodo + " THEN " + periodoEvento + " END,"
            + periodoEventoCursado(periodoClave, formatoPeriodo)
            + ",CASE WHEN " + periodoClave + formatoPeriodo + " THEN " + periodoClave + " END)";
        List<Object[]> ins=filas("SELECT i.id AS inscripcion_id,i.idplan AS plan_id,i.idprograma AS programa_id,i.idevento AS evento_id,"+periodo+" AS periodo_inscripcion, "
            + "CASE WHEN i.idplan=:plan THEN 1 ELSE EXISTS(SELECT 1 FROM rel_periodo_origen_validado v "
            + "WHERE v.id_persona=:persona AND v.id_plan_destino=:plan AND v.id_plan_origen=i.idplan AND BINARY v.periodo=BINARY "+periodo+") END AS correspondencia_validada, "
            + "CAST(i.interbloque_pendiente AS UNSIGNED) AS pendiente_seriacion "
            + "FROM tbl_inscripciones i LEFT JOIN tbl_eventos ev ON ev.id_evento=i.idevento "
            + "LEFT JOIN tbl_ficha_descriptiva_programa f ON f.id_programa=i.idprograma "
            + "WHERE i.Idpersona=:persona ORDER BY i.id",persona,plan);
        e.put("inscripciones_columnas",Arrays.asList("id","plan","UD","evento","periodo","correspondenciaValidada","pendienteSeriacion")); e.put("inscripciones",ins);
        List<Object[]> bajas=filas("SELECT b.id_baja AS baja_id,b.id_plan AS plan_id,b.id_programa AS programa_id,b.id_evento AS evento_id,b.id_grupo AS grupo_id,b.id_inscripcion AS inscripcion_id,m.tipo_baja_id AS tipo_baja_id,b.contabilizar AS contabilizar,"
            + "COALESCE(p.nombre_periodo,SUBSTRING_INDEX(ev.cve_evento_cap,'-',-2)) AS periodo_baja,SUBSTRING_INDEX(ev.cve_evento_cap,'-',-2) AS periodo_evento "
            + "FROM rel_persona_bajas b JOIN rel_motivo_baja m ON m.id_motivo_baja=b.motivo_baja_id "
            + "LEFT JOIN tbl_periodos_inscripcion p ON p.id_periodo=b.id_periodo LEFT JOIN tbl_eventos ev ON ev.id_evento=b.id_evento "
            + "WHERE b.id_persona=:persona ORDER BY b.id_baja",persona,plan);
        e.put("bajas_columnas",Arrays.asList("id","plan","UD","evento","grupo","inscripcion","tipo","contabilizar","periodo","periodoEvento"));e.put("bajas",bajas);
        e.put("unidadesPendientesBajaAutorizada", repo.entityManager.createNativeQuery(
            "SELECT DISTINCT f.id_programa AS ud FROM tbl_inscripciones i "
            + "JOIN tbl_ficha_descriptiva_programa f ON f.id_programa=i.idprograma AND f.id_plan=i.idplan "
            + "LEFT JOIN tbl_eventos ev ON ev.id_evento=i.idevento "
            + "JOIN rel_persona_bajas b ON b.id_persona=i.Idpersona AND b.id_plan=i.idplan AND b.contabilizar=1 "
            + "JOIN rel_motivo_baja m ON m.id_motivo_baja=b.motivo_baja_id "
            + "WHERE i.Idpersona=:persona AND i.idplan=:plan AND i.interbloque_pendiente=0 "
            + "AND (f.tipo='Obligatoria' OR EXISTS(SELECT 1 FROM rel_inscripcion_optativa o "
            + "WHERE o.id_inscripcion=i.id AND o.caracter='REQUERIDA')) "
            + "AND m.tipo_baja_id=1 AND b.id_programa=i.idprograma AND "
            + "(b.id_inscripcion=i.id OR (COALESCE(b.id_inscripcion,0)=0 AND b.id_evento=i.idevento "
            + "AND b.id_evento>0 AND " + repo.periodoBajaCompatible("b", "ev") + ")) "
            + "AND " + periodo + "<:periodoEvaluado ORDER BY f.id_programa")
            .setParameter("persona", persona).setParameter("plan", plan)
            .setParameter("periodoEvaluado", actual).getResultList());
        Set<String> incluidos=new TreeSet<>(), excluidos=new TreeSet<>(); List<String> motivos=new ArrayList<>();
        if(actual==null)motivos.add(repo.textosInscripcion().obtenerTexto("gw.inscripcion.mensaje.no.existe.un.unico.periodo.academico.vigente"));
        Map<String,List<Object[]>> porPeriodo=new TreeMap<>();
        for(Object[] i:ins) {
            if (n(i[6]) != 0) continue;
            String per=Objects.toString(i[4],"");
            if(!per.matches("[0-9]{4}-[12]")) { motivos.add(repo.textosInscripcion().obtenerTextoFormateado("gw.inscripcion.mensaje.conciliacion.periodoNoComprobado", i[0]));continue; }
            if(actual!=null && per.compareTo(actual)>=0)continue;
            porPeriodo.computeIfAbsent(per,k->new ArrayList<>()).add(i);
        }
        for(Map.Entry<String,List<Object[]>> entry:porPeriodo.entrySet()) {
            String per=entry.getKey(); boolean todas=true;
            for(Object[] i:entry.getValue()) {
                // Temporal por periodo completo (2/8 sin UD), o temporal con UD (2/7)
                // cubriendo cada inscripción formal; una baja parcial nunca excluye el semestre.
                boolean cubierta=false;
                for(Object[] b:bajas) {
                    if(n(b[7])!=1 || n(b[1])!=n(i[1]) || !per.equals(Objects.toString(b[8],"")))continue;
                    if((n(b[6])==2 || n(b[6])==8) && n(b[2])==0) cubierta=true;
                    if((n(b[6])==2 || n(b[6])==7) && per.equals(Objects.toString(b[9],"")) && n(b[2])==n(i[2]) && n(b[3])==n(i[3])
                        && (n(b[5])==0 || n(b[5])==n(i[0]))) cubierta=true;
                }
                todas &= cubierta;
            }
            if(todas)excluidos.add(per);else incluidos.add(per);
        }
        Object ultimo=repo.entityManager.createNativeQuery("SELECT MAX(CAST(SUBSTRING_INDEX(s.nombre,' ',-1) AS UNSIGNED)) "
            + "FROM tbl_ficha_descriptiva_programa f JOIN tbl_malla_curricular b ON b.id=f.id_eje_capacitacion "
            + "JOIN tbl_malla_curricular s ON s.id=b.id_padre WHERE f.id_plan=:plan AND s.nombre REGEXP '^Semestre [0-9]+$'")
            .setParameter("plan",plan).getSingleResult();
        if(n(ultimo)<1)motivos.add(repo.textosInscripcion().obtenerTexto("gw.inscripcion.mensaje.no.se.comprobo.el.ultimo.semestre.del.mapa"));
        e.put("periodosIncluidos",incluidos); e.put("periodosExcluidosBajaTemporalCompleta",excluidos);
        int mayorSemestre = registrarAntecedentesReferencia(e, incluidos, porPeriodo, motivos, persona, plan);
        e.put("semestreReferencia", motivos.isEmpty() ? Math.min(mayorSemestre + 1, (int) n(ultimo)) : null);
        e.put("conciliacionDetalles",new LinkedHashSet<>(motivos));
        e.put("conciliacion",motivos.isEmpty()?"":repo.textosInscripcion().obtenerTexto("gw.inscripcion.mensaje.semestre.de.referencia.pendiente.de.conciliacion.hay.periodos"));
        e.put("correspondenciasOrigen",filas("SELECT id_plan_origen,periodo,documento,usuario_valido,fecha_validacion FROM rel_periodo_origen_validado WHERE id_persona=:persona AND id_plan_destino=:plan ORDER BY id_plan_origen,periodo",persona,plan));
        e.put("historial_columnas",Arrays.asList("participacion","grupo","evento","UD","plan","periodo","nota","minimaAprobatoria","sinBajaAplicable","nombreUD","actaCerrada"));
        // Hibernate descubre las columnas por etiqueta: cada proyección debe tener un alias único.
        e.put("historial",filas("SELECT gp.id AS participacion_id,g.id AS grupo_id,ev.id_evento AS evento_id,f.id_programa AS programa_id,f.id_plan AS plan_id,SUBSTRING_INDEX(ev.cve_evento_cap,'-',-2) AS periodo_evento,gp.calificacion_final AS calificacion_final,f.calificacion_min_aprobatoria AS minima_aprobatoria,"
            + repo.participacionSinBaja("gp","g","ev","f")+" AS sin_baja_aplicable,f.nombre_tentativo AS nombre_ud,g.acta_cerrada AS acta_cerrada FROM rel_grupo_participante gp JOIN tbl_grupos g ON g.id=gp.id_grupo "
            + "JOIN tbl_eventos ev ON ev.id_evento=g.id_evento JOIN tbl_ficha_descriptiva_programa f ON f.id_programa=ev.id_programa "
            + "WHERE gp.id_persona_participante=:persona ORDER BY gp.id",persona,plan));
        e.put("resultadosActaPorRevisarColumnas", Arrays.asList("participacion", "grupo", "evento", "UD", "nombre", "periodo", "nota"));
        e.put("resultadosActaPorRevisar", filas(
            "SELECT gp.id AS participacion_id, g.id AS grupo_id, ev.id_evento AS evento_id, "
            + "destino.id_programa AS ud_id, destino.nombre_tentativo AS ud_nombre, "
            + "SUBSTRING_INDEX(ev.cve_evento_cap,'-',-2) AS periodo, gp.calificacion_final AS nota "
            + "FROM rel_grupo_participante gp JOIN tbl_grupos g ON g.id=gp.id_grupo AND g.acta_cerrada=1 "
            + "JOIN tbl_eventos ev ON ev.id_evento=g.id_evento "
            + "JOIN tbl_ficha_descriptiva_programa f ON f.id_programa=ev.id_programa "
            + "JOIN tbl_ficha_descriptiva_programa destino ON destino.id_programa=(SELECT MIN(d.id_programa) "
            + "FROM tbl_ficha_descriptiva_programa d WHERE d.id_plan=:plan AND " + repo.mismaUnidad("d","f") + ") "
            + "WHERE gp.id_persona_participante=:persona "
            + "AND (gp.calificacion_final IS NULL OR gp.calificacion_final NOT BETWEEN 0 AND 100) "
            + "AND (f.id_plan=:plan OR EXISTS(SELECT 1 FROM rel_periodo_origen_validado v "
            + "WHERE v.id_persona=:persona AND v.id_plan_destino=:plan AND v.id_plan_origen=f.id_plan "
            + "AND v.periodo=SUBSTRING_INDEX(ev.cve_evento_cap,'-',-2))) "
            + "AND " + repo.participacionSinBaja("gp","g","ev","f")
            + " AND NOT EXISTS(SELECT 1 FROM rel_persona_bajas b JOIN rel_motivo_baja m ON m.id_motivo_baja=b.motivo_baja_id "
            + "WHERE b.id_persona=:persona AND b.id_plan=f.id_plan AND b.contabilizar=1 AND COALESCE(b.id_programa,0)=0 "
            + "AND m.tipo_baja_id IN (" + repo.tiposBajaInscripcion("SIN_UD") + ") "
            + "AND b.id_periodo IS NOT NULL AND " + repo.periodoBajaCompatible("b","ev") + ") ORDER BY gp.id",
            persona, plan));
        e.put("cadenasOptativasPorRevisarColumnas", Arrays.asList(
            "adeudoOrigen", "inscripcionAnterior", "inscripcionPosterior", "udAcreditada", "nombre", "caracterPosterior"));
        e.put("cadenasOptativasPorRevisar", filas(
            "SELECT o.id_adeudo_origen AS origen, anterior.id AS inscripcion_anterior, posterior.id AS inscripcion_posterior, "
            + "f.id_programa AS ud_acreditada, f.nombre_tentativo AS nombre, o.caracter AS caracter_posterior "
            + "FROM rel_inscripcion_optativa o JOIN tbl_inscripciones posterior ON posterior.id=o.id_inscripcion "
            + "JOIN tbl_inscripciones anterior ON anterior.id=o.id_inscripcion_anterior "
            + "AND anterior.Idpersona=posterior.Idpersona AND anterior.idplan=posterior.idplan "
            + "JOIN tbl_ficha_descriptiva_programa f ON f.id_programa=anterior.idprograma "
            + "WHERE posterior.Idpersona=:persona AND posterior.idplan=:plan AND o.caracter='ADICIONAL' "
            + "AND EXISTS(SELECT 1 FROM tbl_eventos ev JOIN tbl_grupos g ON g.id_evento=ev.id_evento AND g.acta_cerrada=1 "
            + "JOIN rel_grupo_participante gp ON gp.id_grupo=g.id AND gp.id_persona_participante=anterior.Idpersona "
            + "WHERE ev.id_evento=anterior.idevento AND ev.id_programa=f.id_programa "
            + "AND gp.calificacion_final BETWEEN 0 AND 100 "
            + "AND gp.calificacion_final>=f.calificacion_min_aprobatoria "
            + "AND " + repo.participacionSinBaja("gp", "g", "ev", "f") + ") "
            + "ORDER BY o.id_adeudo_origen, posterior.id", persona, plan));
        e.put("obligatoriasSinInscripcion_columnas",Arrays.asList("UD","nombre","semestre"));
        e.put("obligatoriasSinInscripcion",filas("SELECT f.id_programa,f.nombre_tentativo,s.nombre "
            + "FROM tbl_ficha_descriptiva_programa f JOIN tbl_malla_curricular b ON b.id=f.id_eje_capacitacion "
            + "JOIN tbl_malla_curricular s ON s.id=b.id_padre WHERE f.id_plan=:plan AND f.tipo='Obligatoria' "
            + "AND NOT EXISTS(SELECT 1 FROM tbl_inscripciones i JOIN tbl_ficha_descriptiva_programa origen ON origen.id_programa=i.idprograma "
            + "WHERE i.Idpersona=:persona AND "+repo.mismaUnidad("f","origen")+") "
            + "AND NOT EXISTS(SELECT 1 FROM rel_grupo_participante gp JOIN tbl_grupos g ON g.id=gp.id_grupo "
            + "JOIN tbl_eventos ev ON ev.id_evento=g.id_evento JOIN tbl_ficha_descriptiva_programa origen ON origen.id_programa=ev.id_programa "
            + "WHERE gp.id_persona_participante=:persona AND "+repo.mismaUnidad("f","origen")+") ORDER BY f.id_programa",persona,plan));
        completarEvidenciaAvance(e, persona, plan, fecha, actual);
        e.put("reglas_columnas",Arrays.asList("clave","activoGlobal","fechaConfiguracion","activoPlan","activoPersona","activoEfectivo"));
        e.put("reglas",filas("SELECT r.clave AS clave_regla,r.activo AS activo_global,r.fecha_actualizacion AS fecha_configuracion,p.activo AS activo_plan,pp.activo AS activo_persona,"
            + "CASE WHEN r.clave='VALIDAR_CONCLUSION_ESTUDIOS' THEN (r.activo=1 AND COALESCE(p.activo,1)=1) ELSE COALESCE(pp.activo,p.activo,r.activo) END AS activo_efectivo "
            + "FROM cat_reglas_inscripcion r LEFT JOIN rel_regla_inscripcion_plan p ON p.clave_regla=r.clave AND p.id_plan=:plan "
            + "LEFT JOIN rel_regla_inscripcion_plan_persona pp ON pp.clave_regla=r.clave AND pp.id_plan=:plan AND pp.id_persona=:persona ORDER BY r.clave",persona,plan));
        e.put("parametros_columnas",Arrays.asList("regla","parametro","default","plan","persona","valorEfectivo"));
        e.put("parametros",filas("SELECT p.clave_regla AS clave_regla,p.clave_parametro AS clave_parametro,p.valor_default AS valor_default,v.valor AS valor_plan,vp.valor AS valor_persona,COALESCE(vp.valor,v.valor,p.valor_default) AS valor_efectivo FROM cat_parametros_regla_inscripcion p "
            + "LEFT JOIN rel_valor_parametro_regla_plan v ON v.clave_regla=p.clave_regla AND v.clave_parametro=p.clave_parametro AND v.id_plan=:plan "
            + "LEFT JOIN rel_valor_parametro_regla_plan_persona vp ON vp.clave_regla=p.clave_regla AND vp.clave_parametro=p.clave_parametro AND vp.id_plan=:plan AND vp.id_persona=:persona "
            + "ORDER BY p.clave_regla,p.clave_parametro",persona,plan));
        e.put("criterios",Arrays.asList("NP: baja contabilizable relacionada con participación y periodo; no consume oportunidad ni genera reprobación.",
            "NULL sin baja: en curso; no se convierte en reprobación.","Acreditación válida: resuelve adeudo equivalente conforme a la identidad del módulo.",
            "Adicional: una deuda por cadena, conserva oportunidades y causa.","6.9: periodos formales distintos anteriores; excluye temporal de semestre completo; no usa generación ni fecha de captura."));
        try { return new ObjectMapper().writeValueAsString(e); }
        catch(java.io.IOException ex) { throw new IllegalStateException(repo.textosInscripcion().obtenerTexto("gw.inscripcion.mensaje.no.se.pudo.serializar.la.evidencia.academica"),ex); }
    }
}
