package mx.gob.sedesol.basegestor.model.repositories.gestionescolar;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Blob;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.CuerpoPdfDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.EncabezadoPdfDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.HistorialAcademicoDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.HistorialAcademicoListaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.TiraMateriaBaja2DTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.TiraMateriaBajaDTO;
import mx.gob.sedesol.basegestor.commons.dto.gestionescolar.TiraMateriaDTO;
import mx.gob.sedesol.basegestor.service.ParametroSistemaService;

@Repository
public class HistorialAcademicoRepo implements IHistorialAcademicoRepo {

	@Autowired
	public EntityManager entityManager;

	@Autowired
	private ParametroSistemaService parametroSistemaService;

	@Override
	public HistorialAcademicoDTO consultaDatosHistorialAcademico(String id_persona) {

		HistorialAcademicoDTO regresa = new HistorialAcademicoDTO();

		String consulta = "SELECT  DISTINCT(p.sso_idUsuario) matricula,\n" +
				/* El catálogo histórico contiene niveles terminados en \"en\" y planes que
				 * comienzan con \"en\". Se normalizan al armar la etiqueta institucional. */
				"                CONCAT(TRIM(TRAILING ' en' FROM TRIM(cne.nombre)), CASE WHEN LOWER(TRIM(pl.nombre)) LIKE 'en %' THEN ' ' ELSE ' en ' END, TRIM(pl.nombre)) programaEducativo,\n" +
				"                (SELECT SUM(rgp.calificacion_final)/COUNT(rgp.calificacion_final)\n" +
				"                 FROM tbl_persona tp\n" +
				"                          INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = tp.id_persona\n" +
				"                 WHERE tp.id_persona = p.id_persona  AND NOT EXISTS (SELECT NULL\n" +
				"                                                                     FROM rel_persona_bajas t2\n" +
				"                                                                              INNER JOIN rel_motivo_baja mb2 ON mb2.id_motivo_baja = t2.motivo_baja_id AND mb2.tipo_baja_id IN (:tiposBajaNp) AND t2.contabilizar = 1\n" +
				"                                                                     WHERE t2.id_persona = tp.id_persona AND rgp.id_grupo = t2.id_grupo) ) promedio,\n" +
				"                (SELECT SUM(tblf.creditos)\n" +
				"                 FROM tbl_persona tp\n" +
				"                          INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = tp.id_persona\n" +
				"                          INNER JOIN tbl_grupos tblg ON tblg.id = rgp.id_grupo\n" +
				"                          INNER JOIN tbl_eventos tble ON tble.id_evento = tblg.id_evento\n" +
				"                          INNER JOIN tbl_ficha_descriptiva_programa tblf ON tblf.id_programa = tble.id_programa\n" +
				"                 WHERE tp.id_persona = p.id_persona  AND rgp.calificacion_final >= tble.calificacion_min_aprobatoria AND NOT EXISTS (SELECT NULL\n" +
				"                                                                                                                                     FROM rel_persona_bajas t2\n" +
				"                                                                                                                                              INNER JOIN rel_motivo_baja mb2 ON mb2.id_motivo_baja = t2.motivo_baja_id AND mb2.tipo_baja_id IN (:tiposBajaNp) AND t2.contabilizar = 1\n" +
				"                                                                                                                         WHERE t2.id_persona = tp.id_persona AND rgp.id_grupo = t2.id_grupo) ) creditos,\n" +
				"                rctp.total_creditos as totalCreditos,\n" +
				"                (SELECT COUNT(rgp.calificacion_final)\n" +
				"                 FROM tbl_persona tp\n" +
				"                          INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = tp.id_persona\n" +
				"                          INNER JOIN tbl_grupos tblg ON tblg.id = rgp.id_grupo\n" +
				"                          INNER JOIN tbl_eventos tble ON tble.id_evento = tblg.id_evento\n" +
				"                          INNER JOIN tbl_ficha_descriptiva_programa tblf ON tblf.id_programa = tble.id_programa\n" +
				"                 WHERE tp.id_persona = p.id_persona  AND rgp.calificacion_final >= tble.calificacion_min_aprobatoria AND NOT EXISTS (SELECT NULL\n" +
				"                                                                                                                                     FROM rel_persona_bajas t2\n" +
				"                                                                                                                                              INNER JOIN rel_motivo_baja mb2 ON mb2.id_motivo_baja = t2.motivo_baja_id AND mb2.tipo_baja_id IN (:tiposBajaNp) AND t2.contabilizar = 1\n" +
				"                                                                                                                                     WHERE t2.id_persona = tp.id_persona AND rgp.id_grupo = t2.id_grupo) ) aprobadas,\n" +
				"                (SELECT COUNT(rgp.calificacion_final)\n" +
				"                 FROM tbl_persona tp\n" +
				"                          INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = tp.id_persona\n" +
				"                          INNER JOIN tbl_grupos tblg ON tblg.id = rgp.id_grupo\n" +
				"                          INNER JOIN tbl_eventos tble ON tble.id_evento = tblg.id_evento\n" +
				"                          INNER JOIN tbl_ficha_descriptiva_programa tblf ON tblf.id_programa = tble.id_programa\n" +
				"                 WHERE tp.id_persona = p.id_persona  AND rgp.calificacion_final < tble.calificacion_min_aprobatoria AND NOT EXISTS (SELECT NULL\n" +
				"                                                                                                                                    FROM rel_persona_bajas t2\n" +
				"                                                                                                                                             INNER JOIN rel_motivo_baja mb2 ON mb2.id_motivo_baja = t2.motivo_baja_id AND mb2.tipo_baja_id IN (:tiposBajaNp) AND t2.contabilizar = 1\n" +
				"                                                                                                                                    WHERE t2.id_persona = tp.id_persona AND rgp.id_grupo = t2.id_grupo) ) reprobadas,\n" +
				"                (SELECT COUNT(rgp.id_grupo)\n" +
				"                 FROM tbl_persona tp\n" +
				"                          INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = tp.id_persona\n" +
				"                          INNER JOIN tbl_grupos tblg ON tblg.id = rgp.id_grupo\n" +
				"                          INNER JOIN tbl_eventos tble ON tble.id_evento = tblg.id_evento\n" +
				"                          INNER JOIN tbl_ficha_descriptiva_programa tblf ON tblf.id_programa = tble.id_programa\n" +
				"                 WHERE tp.id_persona = p.id_persona  AND  EXISTS (SELECT t2.id_baja\n" +
				"                                                                  FROM rel_persona_bajas t2\n" +
				"                                                                           INNER JOIN rel_motivo_baja mb2 ON mb2.id_motivo_baja = t2.motivo_baja_id AND mb2.tipo_baja_id IN (:tiposBajaNp) AND t2.contabilizar = 1\n" +
				"                                                                  WHERE t2.id_persona = tp.id_persona AND rgp.id_grupo = t2.id_grupo) ) nopresentadas,\n" +
				"                IF(p.activo = 1,'Activo','Inactivo') estatus,\n" +
				"                SUBSTRING_INDEX(TRIM(TRAILING ' en' FROM TRIM(cne.nombre)), ' en ', 1) nivel,\n" +
				"                DATE_FORMAT(NOW(),'%d/%m/%Y') fecha_consulta,\n" +
				"                CONCAT(p.sso_nombre,' ',p.sso_apellidoPaterno,' ',p.sso_apellidoMaterno) as nombre,\n" +
				"                og.descripcion claveinstitucion,\n" +
				"                mc.descripcion clave,\n" +
				"                COALESCE((SELECT rmp.nombre_estructuras\n" +
				"                          FROM tbl_persona_aspirante tpa\n" +
				"                                   INNER JOIN tbl_convocatoria tc ON tc.convocatoria_id = tpa.id_convocatoria AND tc.activo = 1\n" +
				"                                   INNER JOIN rel_malla_plan rmp ON rmp.id_plan = tpa.id_plan AND rmp.activo = 1\n" +
				"                          WHERE tpa.id_persona = p.id_persona\n" +
				"                          ORDER BY tpa.id_persona_aspirante DESC, rmp.id DESC LIMIT 1), '') nombreEstructura\n" +
				"FROM tbl_persona p\n" +
				"         INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = p.id_persona AND rgp.calificacion_final is not  null\n" +
				"         INNER JOIN rel_persona_roles pr ON pr.id_persona = p.id_persona AND pr.id_rol = 2\n" +
				"         INNER JOIN cat_roles cr ON cr.id_rol = pr.id_rol\n" +
				"         INNER JOIN tbl_grupos g ON g.id = rgp.id_grupo AND g.acta_cerrada = 1\n" +
				"         INNER JOIN tbl_eventos e ON e.id_evento = g.id_evento\n" +
				"         INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = e.id_programa\n" +
				"         INNER JOIN tbl_planes pl ON pl.id_plan = fd.id_plan\n" +
				"         LEFT JOIN rel_creditos_totales_por_plan rctp ON rctp.id_plan = pl.id_plan\n" +
				"         INNER JOIN tbl_malla_curricular mc ON mc.id_plan = pl.id_plan\n" +
				"         INNER JOIN tbl_organismos_gubernamentales og ON og.id = pl.id_org_gub\n" +
				"         INNER JOIN cat_nivel_ensenanza_programa cne ON cne.id = pl.id_nivel_ensenanza\n" +
				"WHERE p.id_persona  = :id_persona";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_persona", id_persona);
		query.setParameter("tiposBajaNp", parametroSistemaService.obtenerTiposBajaNp());

		List<Object[]> lista = query.getResultList();

		if (!lista.isEmpty()) {
			for (Object[] obj : lista) {
				
				regresa.setMatricula(obj[0].toString());
				regresa.setProgramaEducativo(obj[1].toString());
				
				//ITTIVA EN
				if( obj[2] == null){
					regresa.setPromedio(new BigDecimal(0));
				}else{
					regresa.setPromedio(new BigDecimal(obj[2].toString()));
				}
				
				//ITTIVA EN
				if( obj[3] == null){
					regresa.setCreditos(new BigDecimal(0));
				}else{
					regresa.setCreditos(new BigDecimal(obj[3].toString()));
				}
				
				regresa.setTotalCreditos(obj[4] != null ? new BigInteger(obj[4].toString()) : null);
				regresa.setAprobadas(new BigInteger(obj[5].toString()));
				regresa.setReprobadas(new BigInteger(obj[6].toString()));
				regresa.setNopresentadas(new BigInteger(obj[7].toString()));
				regresa.setEstatus(obj[8].toString());
				regresa.setNivel(obj[9].toString());
				regresa.setFechaConsulta(obj[10].toString());
				regresa.setNombre(obj[11].toString());
				regresa.setClaveInst(obj[12] != null ? obj[12].toString() : null );
				regresa.setClave(obj[13] != null ? obj[13].toString() : null );
				regresa.setNombreEstructura(obj[14] != null ? obj[14].toString() : "");
				BigInteger total = ((BigInteger) obj[5]).add((BigInteger) obj[6]).add((BigInteger) obj[7]);
				regresa.setTotal(total);
			}
		}

		return regresa;

	}

	@Override
	public HistorialAcademicoDTO consultaTiraMaterias(String id_persona) {

		HistorialAcademicoDTO regresa = new HistorialAcademicoDTO();

		String consulta = "SELECT DISTINCT (tp.sso_idUsuario) matricula, CONCAT(cne.nombre,' en ', tpl.nombre) carrera\r\n"
				+ "FROM tbl_persona tp\r\n"
				+ "         INNER JOIN tbl_persona_aspirante tpa ON tp.id_persona = tpa.id_persona\r\n"
				+ "         INNER JOIN tbl_planes tpl ON tpa.id_plan = tpl.id_plan\r\n"
				+ "         INNER JOIN cat_nivel_ensenanza_programa cne ON cne.id = tpl.id_nivel_ensenanza\r\n"
				+ "WHERE tp.id_persona = :id_persona";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_persona", id_persona);

		List<Object[]> lista = query.getResultList();

		if (!lista.isEmpty()) {
			for (Object[] obj : lista) {
				regresa.setMatricula(obj[0].toString());
				regresa.setProgramaEducativo(obj[1].toString());
			}
		}

		return regresa;

	}

	@Override
	public List<TiraMateriaDTO> consultaTiraMaterias2(Long id_persona, Integer idEstatusEc) {

		List<TiraMateriaDTO> regresa = new ArrayList<TiraMateriaDTO>();
		List<Object[]> lista = new ArrayList<>();

		String consulta = "SELECT gp.id id, fd.identificador_final as clave, tmc2.nombre as semestre, tmc.nombre as bloquemodulo,\r\n"
				+ "CONCAT(e.nombre_ec ,' - ',g.nombre) as grupo,\r\n"
				+ "    (SELECT CONCAT(tp.sso_nombre,' ', tp.sso_apellidoPaterno,' ', tp.sso_apellidoMaterno)\r\n"
				+ "        FROM tbl_persona tp\r\n"
				+ "        INNER JOIN rel_persona_roles rpr ON rpr.id_persona = tp.id_persona\r\n"
				+ "        INNER JOIN rel_grupo_participante rgp ON rgp.id_persona_participante = rpr.id_persona\r\n"
				+ "        INNER JOIN tbl_grupos gpro ON gpro.id = rgp.id_grupo\r\n"
				+ "        INNER JOIN tbl_eventos te ON te.id_evento = gpro.id_evento\r\n"
				+ "        WHERE gpro.id =  g.id AND  rpr.id_rol = 3 AND (tp.sso_idUsuario NOT LIKE '%.%' AND tp.sso_idUsuario NOT LIKE 'ES%' AND (tp.sso_idUsuario LIKE 'DL%' OR tp.sso_idUsuario LIKE 'FA%'))) docente,\r\n"
				+ "        CONCAT('SIN ASESOR ASIGNADO') asesor, rmp.niveles AS niveles_estructura, "
				+ "tmc.nombre AS estructura_0, tmc2.nombre AS estructura_1, "
				+ "tmc3.nombre AS estructura_2, tmc4.nombre AS estructura_3\r\n"
				+ "                  FROM rel_grupo_participante gp\r\n"
				+ "                  INNER JOIN tbl_grupos g on g.id = gp.id_grupo\r\n"
				+ "                  INNER JOIN tbl_persona t on t.id_persona = gp.id_persona_participante\r\n"
				+ "                  INNER JOIN tbl_eventos e on e.id_evento = g.id_evento\r\n"
				+ "                  INNER JOIN cat_estado_evento_capacitacion c on  c.id  = e.id_estatus_ec\r\n"
				+ "                  INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = e.id_programa\r\n"
				+ "                  INNER JOIN tbl_planes pl ON pl.id_plan = fd.id_plan\r\n"
				+ "					 INNER JOIN tbl_malla_curricular tmc ON tmc.id = fd.id_eje_capacitacion\r\n"
				+ "					 LEFT JOIN tbl_malla_curricular tmc2 ON tmc2.id = tmc.id_padre\r\n"
				+ "                     LEFT JOIN tbl_malla_curricular tmc3 ON tmc3.id = tmc2.id_padre\r\n"
				+ "                     LEFT JOIN tbl_malla_curricular tmc4 ON tmc4.id = tmc3.id_padre\r\n"
				+ "                  LEFT JOIN rel_malla_plan rmp ON rmp.id_plan = pl.id_plan AND rmp.activo = 1 "
				+ "AND rmp.id = (SELECT MAX(rmp2.id) FROM rel_malla_plan rmp2 WHERE rmp2.id_plan = pl.id_plan AND rmp2.activo = 1)\r\n"
				+ "WHERE\r\n"
				+ "  c.id = :idEstatusEc AND t.id_persona = :id_persona AND g.acta_cerrada = 0";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_persona", id_persona);
		query.setParameter("idEstatusEc", idEstatusEc);


		lista = query.getResultList();

		if (!lista.isEmpty()) {
			for (Object[] obj : lista) {
				TiraMateriaDTO oOrdenServicioDTO = creaDtoconsultaTiraMaterias(obj);
				regresa.add(oOrdenServicioDTO);
			}
		}

		return regresa;

	}

	@Override
	public List<TiraMateriaDTO> consultaInscripcionesPeriodoMasReciente(Long idPersona) {
		List<TiraMateriaDTO> resultado = new ArrayList<TiraMateriaDTO>();
		String consulta = "SELECT ti.id, ti.clave_asig, CAST(ti.semestre AS CHAR), "
				+ "COALESCE(tmc.nombre, ti.bloque) AS bloque_inscripcion, ti.asignatura, "
				+ "rmp.niveles AS niveles_estructura, tmc.nombre AS estructura_0, "
				+ "tmc2.nombre AS estructura_1, tmc3.nombre AS estructura_2, "
				+ "tmc4.nombre AS estructura_3 "
				+ "FROM tbl_inscripciones ti "
				+ "INNER JOIN (SELECT fecha_inicio, fecha_finalizacion "
				+ "            FROM tbl_periodos_inscripcion "
				+ "            ORDER BY fecha_inicio DESC, id_periodo DESC LIMIT 1) periodo "
				+ "        ON ti.fecha_registro >= periodo.fecha_inicio "
				+ "       AND ti.fecha_registro <= periodo.fecha_finalizacion "
				+ "LEFT JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = ti.idprograma "
				+ "LEFT JOIN tbl_malla_curricular tmc ON tmc.id = fd.id_eje_capacitacion "
				+ "LEFT JOIN tbl_malla_curricular tmc2 ON tmc2.id = tmc.id_padre "
				+ "LEFT JOIN tbl_malla_curricular tmc3 ON tmc3.id = tmc2.id_padre "
				+ "LEFT JOIN tbl_malla_curricular tmc4 ON tmc4.id = tmc3.id_padre "
				+ "LEFT JOIN rel_malla_plan rmp ON rmp.id_plan = ti.idplan AND rmp.activo = 1 "
				+ "AND rmp.id = (SELECT MAX(rmp2.id) FROM rel_malla_plan rmp2 WHERE rmp2.id_plan = ti.idplan AND rmp2.activo = 1) "
				+ "WHERE ti.Idpersona = :idPersona "
				+ "ORDER BY ti.id";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("idPersona", idPersona);
		List<Object[]> registros = query.getResultList();
		for (Object[] registro : registros) {
			TiraMateriaDTO materia = new TiraMateriaDTO();
			materia.setId_grupo((Integer) registro[0]);
			materia.setClave(getStringValue(registro[1]));
			materia.setSemestre(getStringValue(registro[2]));
			materia.setBloque(getStringValue(registro[3]));
			materia.setGrupo(getStringValue(registro[4]));
			materia.setEstructurasCurriculares(construirEstructurasCurriculares(registro, 5));
			resultado.add(materia);
		}
		return resultado;
	}

	@Override
	public List<String> consultaNombresEstructurasCurriculares(Long idPersona) {
		List<String> nombres = new ArrayList<String>();
		String consulta = "SELECT rmp.nombre_estructuras, rmp.nombre_subestructuras_1, "
				+ "rmp.nombre_subestructuras_2, rmp.nombre_subestructuras_3, rmp.niveles "
				+ "FROM tbl_persona_aspirante tpa "
				+ "INNER JOIN tbl_convocatoria tc ON tc.convocatoria_id = tpa.id_convocatoria AND tc.activo = 1 "
				+ "INNER JOIN rel_malla_plan rmp ON rmp.id_plan = tpa.id_plan AND rmp.activo = 1 "
				+ "WHERE tpa.id_persona = :idPersona "
				+ "ORDER BY tpa.id_persona_aspirante DESC, rmp.id DESC LIMIT 1";
		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("idPersona", idPersona);
		List<Object[]> registros = query.getResultList();
		if (registros.isEmpty()) return nombres;
		Object[] registro = registros.get(0);
		int niveles = obtenerEntero(registro[4]);
		agregarNombreEstructura(nombres, registro[0]);
		if (niveles >= 1) agregarNombreEstructura(nombres, registro[1]);
		if (niveles >= 2) agregarNombreEstructura(nombres, registro[2]);
		if (niveles >= 3) agregarNombreEstructura(nombres, registro[3]);
		return nombres;
	}

	private TiraMateriaDTO creaDtoconsultaTiraMaterias(Object[] obj) {

		TiraMateriaDTO regresa = new TiraMateriaDTO();
		
		regresa.setId_grupo((Integer) (obj[0]));
		regresa.setClave(getStringValue(obj[1]));
		regresa.setSemestre(getStringValue(obj[2]));
		regresa.setBloque(getStringValue(obj[3]));
		regresa.setGrupo(getStringValue(obj[4]));
		regresa.setDocente(getStringValue(obj[5]));
		regresa.setAsesor(getStringValue(obj[6]));
		regresa.setEstructurasCurriculares(construirEstructurasCurriculares(obj, 7));

		return regresa;
	}

	private List<String> construirEstructurasCurriculares(Object[] registro, int indiceNiveles) {
		List<String> estructuras = new ArrayList<String>();
		int niveles = obtenerEntero(registro[indiceNiveles]);
		for (int nivel = niveles; nivel >= 0; nivel--) {
			int indiceValor = indiceNiveles + 1 + nivel;
			estructuras.add(indiceValor < registro.length ? valorEstructura(registro[indiceValor]) : "-");
		}
		return estructuras;
	}

	private int obtenerEntero(Object valor) {
		return valor instanceof Number ? ((Number) valor).intValue() : 0;
	}

	private String valorEstructura(Object valor) {
		String texto = getStringValue(valor);
		return texto == null || texto.trim().isEmpty() ? "-" : texto;
	}

	private void agregarNombreEstructura(List<String> nombres, Object valor) {
		String nombre = getStringValue(valor);
		if (nombre != null && !nombre.trim().isEmpty()) nombres.add(nombre);
	}

	@Override
	public List<HistorialAcademicoListaDTO> getParticipanteByActaCerradaYconstancia2(String id_persona) {

		List<HistorialAcademicoListaDTO> regresa = new ArrayList<HistorialAcademicoListaDTO>();

		List<Object[]> lista = new ArrayList<>();

		String consulta = "SELECT gp.id as grupo_participante_id, " + " COALESCE(SUBSTRING_INDEX(tmc2.nombre, ' ', -1), '') as 'c/s',\r\n"
				+ "       fd.identificador_final as clavesep,\r\n" + "       fd.identificador_final as clave,\r\n"
				+ "       fd.creditos as creditos,\r\n"
				+ "        SUBSTRING_INDEX(e.cve_evento_cap, \"-\", -2) as periodo,\r\n"
				+ "       CASE WHEN (\r\n"
				+ "           SELECT COUNT(DISTINCT gp2.id)\r\n"
				+ "           FROM rel_grupo_participante gp2\r\n"
				+ "           INNER JOIN tbl_grupos g2 ON g2.id = gp2.id_grupo\r\n"
				+ "           INNER JOIN tbl_eventos e2 ON e2.id_evento = g2.id_evento\r\n"
				+ "           INNER JOIN tbl_ficha_descriptiva_programa fd2 ON fd2.id_programa = e2.id_programa\r\n"
				+ "           WHERE gp2.id_persona_participante = gp.id_persona_participante\r\n"
				+ "             AND LOWER(TRIM(fd2.nombre_tentativo)) = LOWER(TRIM(fd.nombre_tentativo))\r\n"
				+ "             AND (COALESCE(gp2.fecha_registro, '1000-01-01') < COALESCE(gp.fecha_registro, '1000-01-01')\r\n"
				+ "                  OR (COALESCE(gp2.fecha_registro, '1000-01-01') = COALESCE(gp.fecha_registro, '1000-01-01') AND gp2.id <= gp.id))\r\n"
				+ "       ) = 1 THEN 'ORD' ELSE 'REC' END as tipodeevaluacion,\r\n"
				+ "       CONCAT(pl.identificador,'-',SUBSTRING_INDEX(e.cve_evento_cap, \"-\", 1),'-',g.nombre) as noacta\r\n"
				+ "       FROM rel_grupo_participante gp\r\n"
				+ "                  INNER JOIN tbl_grupos g on g.id = gp.id_grupo\r\n"
				+ "                  INNER JOIN tbl_eventos e on e.id_evento = g.id_evento\r\n"
				+ "                  INNER JOIN tbl_persona t on t.id_persona = gp.id_persona_participante\r\n"
				+ "                  INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = e.id_programa\r\n"
				+ "                  INNER JOIN tbl_planes pl ON pl.id_plan = fd.id_plan\r\n"
				+ "                  INNER JOIN tbl_malla_curricular tmc  ON tmc.id = fd.id_eje_capacitacion\r\n"
				+ "					 LEFT JOIN tbl_malla_curricular tmc2  ON tmc2.id = tmc.id_padre\r\n"		
				+ "WHERE t.id_persona = :id_persona AND g.acta_cerrada = 1 AND e.constancia = 1;";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_persona", id_persona);

		lista = query.getResultList();

		if (!lista.isEmpty()) {
			for (Object[] obj : lista) {
				HistorialAcademicoListaDTO oOrdenServicioDTO = creaHistorialAcademico(obj);
				regresa.add(oOrdenServicioDTO);
			}
		}

		return regresa;

	}

	private HistorialAcademicoListaDTO creaHistorialAcademico(Object[] obj) {

		HistorialAcademicoListaDTO regresa = new HistorialAcademicoListaDTO();
		regresa.setGrupo_participante_id((Integer) obj[0]);
		regresa.setCs(getStringValue(obj[1]));
		regresa.setClavesep(getStringValue(obj[2]));
		regresa.setClave(getStringValue(obj[3]));
		regresa.setCreditos(getStringValue(obj[4]));
		regresa.setPeriodo(getStringValue(obj[5]));
		regresa.setTipoEvaluacion(getStringValue(obj[6]));
		regresa.setnActa(getStringValue(obj[7]));

		return regresa;
	}

	private String getStringValue(Object valor) {
		return valor != null ? valor.toString() : "";
	}
	
	@Override
	public List<TiraMateriaBajaDTO> consultaTiraMateriasBaja(Long id_persona) {

		List<TiraMateriaBajaDTO>  regresa = new ArrayList<TiraMateriaBajaDTO>();

		String consulta = "SELECT fd.nombre_tentativo asignatura, SUBSTRING_INDEX(e.cve_evento_cap, \"-\", -2)  periodo, tb.nombre tipobaja \r\n"
				+ "FROM rel_persona_bajas t2\r\n"
				+ "         INNER JOIN rel_motivo_baja mb2 ON mb2.id_motivo_baja = t2.motivo_baja_id\r\n"
				+ "         INNER JOIN cat_tipo_bajas tb ON tb.id_tipo_baja = mb2.tipo_baja_id\r\n"
				+ "         INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = t2.id_programa\r\n"
				+ "         INNER JOIN tbl_eventos e ON e.id_evento = t2.id_evento\r\n"
				+ "WHERE t2.id_persona = :id_persona";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_persona", id_persona);

		List<Object[]> lista = query.getResultList();

		if (!lista.isEmpty()) {
			for (Object[] obj : lista) {
				TiraMateriaBajaDTO dato = new TiraMateriaBajaDTO();
				dato.setNombreMateria(obj[0] != null ? obj[0].toString() : null );
				dato.setPeriodo(obj[1] != null ? obj[1].toString() : null );
				dato.setTipoBaja(obj[2] != null ? obj[2].toString() : null );
				regresa.add(dato);
			}
		}

		return regresa;

	}

	@Override
	public List<TiraMateriaBaja2DTO> consultaTiraMateriasBaja2(Long id_persona) {

		List<TiraMateriaBaja2DTO>  regresa = new ArrayList<TiraMateriaBaja2DTO>();

		String consulta = "SELECT DISTINCT t2.id_grupo grupo, t2.id_persona persona  \r\n"
				+ "FROM rel_persona_bajas t2\r\n"
				+ "         INNER JOIN rel_motivo_baja mb2 ON mb2.id_motivo_baja = t2.motivo_baja_id\r\n"
				+ "         INNER JOIN cat_tipo_bajas tb ON tb.id_tipo_baja = mb2.tipo_baja_id\r\n"
				+ "         INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = t2.id_programa\r\n"
				+ "         INNER JOIN tbl_eventos e ON e.id_evento = t2.id_evento\r\n"
				+ "WHERE t2.id_persona = :id_persona AND t2.contabilizar = 1 "
				+ "AND mb2.tipo_baja_id IN (:tiposBajaNp) AND t2.id_grupo IS NOT NULL";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_persona", id_persona);
		query.setParameter("tiposBajaNp", parametroSistemaService.obtenerTiposBajaNp());

		List<Object[]> lista = query.getResultList();

		if (!lista.isEmpty()) {
			for (Object[] obj : lista) {
				TiraMateriaBaja2DTO dato = new TiraMateriaBaja2DTO();
				Integer i = Integer.valueOf(obj[0].toString());
				dato.setIdGrupo((i) );				
//				Integer ii = Integer.valueOf(obj[1].toString());
//				dato.setIdPersona(ii);
				regresa.add(dato);
			}
		}

		return regresa;

	}


	@Override
	public EncabezadoPdfDTO consultaEncabezadoPdf(int idGrupo) {

		EncabezadoPdfDTO  regresa = new EncabezadoPdfDTO();

		String consulta = "SELECT tpl.nombre programa, fdp.nombre_tentativo asignatura, e.nombre_ec grupo,\r\n" + 
				"							(SELECT CONCAT(p.sso_nombre,' ', p.sso_apellidoPaterno,' ', p.sso_apellidoMaterno)\r\n" + 
				"								FROM rel_grupo_participante rgp\r\n" + 
				"										INNER JOIN rel_persona_roles rpr ON rpr.id_persona = rgp.id_persona_participante\r\n" + 
				"										INNER JOIN tbl_persona p ON rpr.id_persona = p.id_persona AND (p.sso_idUsuario NOT LIKE '%.%' AND p.sso_idUsuario NOT LIKE 'ES%' AND (p.sso_idUsuario LIKE 'DL%' OR p.sso_idUsuario LIKE 'FA%')) WHERE rgp.id_grupo = g.id AND rpr.id_rol = 3) as nombre,\r\n" + 
				"							(SELECT p.sso_idUsuario FROM rel_grupo_participante rgp\r\n" + 
				"																INNER JOIN rel_persona_roles rpr ON rpr.id_persona = rgp.id_persona_participante\r\n" + 
				"																INNER JOIN tbl_persona p ON rpr.id_persona = p.id_persona AND (p.sso_idUsuario NOT LIKE '%.%' AND p.sso_idUsuario NOT LIKE 'ES%' AND (p.sso_idUsuario LIKE 'DL%' OR p.sso_idUsuario LIKE 'FA%')) WHERE rgp.id_grupo = g.id AND rpr.id_rol = 3) as matricula\r\n" + 
				"									FROM tbl_planes tpl\r\n" + 
				"										JOIN tbl_ficha_descriptiva_programa fdp ON fdp.id_plan =  tpl.id_plan\r\n" + 
				"										JOIN tbl_eventos e ON fdp.id_programa = e.id_programa\r\n" + 
				"										JOIN tbl_grupos g ON g.id_evento =  e.id_evento\r\n" + 
				"								WHERE g.id=:idGrupo";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("idGrupo", idGrupo);

		List<Object[]> lista = query.getResultList();

		if (!lista.isEmpty()) {
			for (Object[] obj : lista) {

				regresa.setPrograma(obj[0].toString());
				regresa.setAsignatura(obj[1].toString());
				regresa.setGrupo(obj[2].toString());
				regresa.setNombre(obj[3].toString());
				regresa.setMatricula(obj[4].toString());

			}
		}

		return regresa;

	}



	@Override
	public List<CuerpoPdfDTO> consultaCuerpoPdf(int idGrupo) {

		List<CuerpoPdfDTO> regresa = new ArrayList<CuerpoPdfDTO>();

		List<Object[]> lista = new ArrayList<>();

		String consulta = "SELECT tp.sso_idUsuario matricula, CONCAT(tp.sso_apellidoPaterno, ' ', IF(tp.sso_apellidoMaterno != '', CONCAT(tp.sso_apellidoMaterno, ' '),'' ), tp.sso_nombre) nombre, CASE WHEN EXISTS (SELECT 1 FROM rel_persona_bajas baja " +
				"JOIN rel_motivo_baja motivo ON motivo.id_motivo_baja = baja.motivo_baja_id " +
				"WHERE baja.id_persona = gp.id_persona_participante AND baja.id_grupo = gp.id_grupo " +
				"AND baja.contabilizar = 1 AND motivo.tipo_baja_id IN (:tiposBajaNp)) " +
				"THEN 'NP' ELSE CAST(gp.calificacion_final AS CHAR) END calificacion\r\n" +
				"FROM rel_grupo_participante gp\r\n" + 
				"         JOIN tbl_persona tp ON tp.id_persona = gp.id_persona_participante\r\n" + 
				"         JOIN tbl_grupos g ON gp.id_grupo = g.id\r\n" + 
				"         JOIN tbl_eventos e ON g.id_evento = e.id_evento\r\n" + 
				"WHERE g.id = :idGrupo \r\n" + 
				"  AND g.acta_cerrada = 1 AND tp.activo = 1 AND gp.calificacion_final IS NOT NULL\r\n" + 
				"ORDER BY tp.sso_idUsuario";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("idGrupo", idGrupo);
		query.setParameter("tiposBajaNp", parametroSistemaService.obtenerTiposBajaNp());

		lista = query.getResultList();

		int consecutivo = 1;

		if (!lista.isEmpty()) {
			for (Object[] obj : lista) {
				
				CuerpoPdfDTO cuerpoPdfDTO = new CuerpoPdfDTO();
				
				String con = String.valueOf(consecutivo++);
				cuerpoPdfDTO.setNumero(con);
				cuerpoPdfDTO.setMatricula(obj[0].toString());
				cuerpoPdfDTO.setNombre(obj[1].toString());
				cuerpoPdfDTO.setCalificacion(obj[2].toString());
				
				
				regresa.add(cuerpoPdfDTO);
			}
		}

		return regresa;

	}

	

}
