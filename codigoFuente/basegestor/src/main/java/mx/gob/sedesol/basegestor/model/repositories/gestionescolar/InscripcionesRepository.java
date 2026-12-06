package mx.gob.sedesol.basegestor.model.repositories.gestionescolar;

import mx.gob.sedesol.basegestor.service.admin.TextoSistemaService;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import mx.gob.sedesol.basegestor.commons.dto.inscripcion.ModificacionInscripcionDTO;
import mx.gob.sedesol.basegestor.commons.dto.inscripcion.ReenvioCorreoInscripcionDTO;
import mx.gob.sedesol.basegestor.model.entities.gestionescolar.ConvocatoriaParamConsulta;
import mx.gob.sedesol.basegestor.model.entities.gestionescolar.InscripcionParamNueva;
import mx.gob.sedesol.basegestor.model.entities.gestionescolar.InscripcionPlanesProgramas;
import mx.gob.sedesol.basegestor.model.entities.gestionescolar.InscripcionesConsultaResumen;
import mx.gob.sedesol.basegestor.model.entities.gestionescolar.InscripcionesTableroResumen;
import mx.gob.sedesol.basegestor.model.entities.gestionescolar.TipoProceso;
import mx.gob.sedesol.basegestor.model.entities.planesyprogramas.TblPlan;

@Repository
public class InscripcionesRepository implements IinscripcionesRepository {

	@org.springframework.beans.factory.annotation.Autowired
	private TextoSistemaService textosInscripcion;

	private void validarFechasProceso(java.util.Date inicio, java.util.Date fin) {
		if (inicio == null || fin == null || fin.before(inicio)) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.captura.inicio.y.fin.del.proceso.el.fin"));
		}
	}


	private static final int TIPO_PROCESO_ORDINARIO = 1;
	private static final int TIPO_PROCESO_EXTRAORDINARIO = 2;
	private static final int LONGITUD_DEFAULT_PERFIL = 10;
	private static final Pattern PLAN_PROGRAMA_PATTERN = Pattern.compile("id\\w+=(\\d+)");

	@Autowired
	public EntityManager entityManager;

	private Integer longitudMaximaPerfilCache;

	@Override
	public List<TipoProceso> consultarTipoProceso() {

		List<TipoProceso> lista = new ArrayList<TipoProceso>();

		String consulta = "SELECT cp.id_proceso, cp.nombre FROM cat_procesos_inscripcion cp WHERE cp.activo = 1";

		Query query = entityManager.createNativeQuery(consulta);

		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {

				TipoProceso convocatoria = mapeo(obj);
				lista.add(convocatoria);

			}
		}

		return lista;

	}

	@Override
	public List<TipoProceso> consultarTipoProcesoDisponibles(Integer convocatoriaId, LocalDateTime fechaActual) {
		List<TipoProceso> tipos = consultarTipoProceso();
		if (convocatoriaId == null) {
			return tipos;
		}

		int totalOrdinarios = contarProcesosPorTipo(convocatoriaId, TIPO_PROCESO_ORDINARIO);
		LocalDateTime fechaReferencia = fechaActual != null ? fechaActual : LocalDateTime.now();

		if (totalOrdinarios <= 0) {
			return filtrarTiposPorId(tipos, TIPO_PROCESO_ORDINARIO);
		}

		LocalDateTime fechaFinOrdinario = obtenerFechaFinProcesoOrdinario(convocatoriaId);
		if (fechaFinOrdinario != null && fechaFinOrdinario.isAfter(fechaReferencia)) {
			return new ArrayList<>();
		}

		return filtrarTiposPorId(tipos, TIPO_PROCESO_EXTRAORDINARIO);
	}

	private List<TipoProceso> filtrarTiposPorId(List<TipoProceso> tipos, int tipoId) {
		List<TipoProceso> filtrados = new ArrayList<>();
		if (tipos == null) {
			return filtrados;
		}
		for (TipoProceso tipo : tipos) {
			if (tipo != null && tipo.getIdProceso() != null && tipo.getIdProceso().intValue() == tipoId) {
				filtrados.add(tipo);
			}
		}
		return filtrados;
	}

	@Override
	public int contarProcesosPorTipo(Integer convocatoriaId, int tipoProcesoId) {
		if (convocatoriaId == null) {
			return 0;
		}

		String sql = "SELECT COUNT(*) FROM tbl_procesos_inscripcion WHERE convocatoria_id = :convocatoriaId AND id_tipo_proceso = :tipoProceso";
		Query query = entityManager.createNativeQuery(sql);
		query.setParameter("convocatoriaId", convocatoriaId);
		query.setParameter("tipoProceso", tipoProcesoId);

		Object resultado = query.getSingleResult();
		return resultado != null ? ((Number) resultado).intValue() : 0;
	}

	@Override
	public LocalDateTime obtenerFechaFinProcesoOrdinario(Integer convocatoriaId) {
		if (convocatoriaId == null) {
			return null;
		}

		String sql = "SELECT MAX(fecha_fin) FROM tbl_procesos_inscripcion WHERE convocatoria_id = :convocatoriaId AND id_tipo_proceso = :tipoProceso";
		Query query = entityManager.createNativeQuery(sql);
		query.setParameter("convocatoriaId", convocatoriaId);
		query.setParameter("tipoProceso", TIPO_PROCESO_ORDINARIO);
		Object resultado = query.getSingleResult();

		if (resultado == null) {
			return null;
		}

		if (resultado instanceof Timestamp) {
			return ((Timestamp) resultado).toLocalDateTime();
		} else if (resultado instanceof Date) {
			return ((Date) resultado).toLocalDate().atStartOfDay();
		} else if (resultado instanceof String) {
			return Timestamp.valueOf(((String) resultado).replace("T", " ")).toLocalDateTime();
		}

		return null;
	}

	@Override
	public Integer obtenerSiguienteConsecutivoProceso() {
		String sql = "SELECT IFNULL(MAX(proceso_inscripcion_id),0) + 1 FROM tbl_procesos_inscripcion";
		Query query = entityManager.createNativeQuery(sql);
		Object resultado = query.getSingleResult();
		return resultado != null ? ((Number) resultado).intValue() : 1;
	}

	@Override
	public boolean existePlanProgramaExtraordinario(Integer convocatoriaId, int idPlan, int idPrograma,
			LocalDateTime fechaActual) {
		if (convocatoriaId == null) {
			return false;
		}

		String sql = "SELECT COUNT(*) " + "FROM rel_proceso_inscipcion_planesyprogramas r "
				+ "INNER JOIN tbl_procesos_inscripcion p ON p.proceso_inscripcion_id = r.id_proceso_inscripcion "
				+ "WHERE p.convocatoria_id = :convocatoriaId " + "AND p.id_tipo_proceso = :tipoProceso "
				+ "AND r.id_plan = :idPlan " + "AND r.id_programa = :idPrograma " + "AND p.fecha_fin >= :fechaActual";

		Query query = entityManager.createNativeQuery(sql);
		query.setParameter("convocatoriaId", convocatoriaId);
		query.setParameter("tipoProceso", TIPO_PROCESO_EXTRAORDINARIO);
		query.setParameter("idPlan", idPlan);
		query.setParameter("idPrograma", idPrograma);
		LocalDateTime referencia = fechaActual != null ? fechaActual : LocalDateTime.now();
		query.setParameter("fechaActual", Timestamp.valueOf(referencia));

		Object resultado = query.getSingleResult();
		return resultado != null && ((Number) resultado).intValue() > 0;
	}

	private String prepararClaveProceso(InscripcionParamNueva inscripcionParamNueva, int consecutivo) {
		String clave = inscripcionParamNueva.getCalveProceso();
		if (clave == null || clave.trim().isEmpty()) {
			clave = generarClaveProcesoInterno(inscripcionParamNueva.getNombre(), consecutivo);
		}
		return clave.trim().toUpperCase();
	}

	private String generarClaveProcesoInterno(String nombre, int consecutivo) {
		String base = nombre != null ? nombre.trim().toUpperCase() : "";
		String[] partes = base.isEmpty() ? new String[0] : base.split("\\s+");

		String primera = partes.length > 0 ? abreviarPalabra(partes[0]) : "PRC";
		String segunda = partes.length > 1 ? abreviarPalabra(partes[1]) : "GEN";
		String anio = String.valueOf(LocalDate.now().getYear());

		return String.format("%s-%s-%s-%d", primera, segunda, anio, consecutivo);
	}

	private String abreviarPalabra(String palabra) {
		if (palabra == null || palabra.isEmpty()) {
			return "XXX";
		}
		String normalizada = palabra.replaceAll("[^A-Z0-9]", "").toUpperCase();
		if (normalizada.isEmpty()) {
			normalizada = palabra.toUpperCase();
		}
		return normalizada.length() <= 3 ? normalizada : normalizada.substring(0, 3);
	}

	private String prepararPerfil(String perfil) {
		if (perfil == null) {
			return null;
		}
		String limpio = perfil.trim();
		if (limpio.isEmpty()) {
			return null;
		}
		int longitudMaxima = obtenerLongitudMaximaPerfil();
		if (limpio.length() <= longitudMaxima) {
			return limpio;
		}
		return limpio.substring(0, longitudMaxima);
	}

	private int obtenerLongitudMaximaPerfil() {
		if (longitudMaximaPerfilCache != null && longitudMaximaPerfilCache > 0) {
			return longitudMaximaPerfilCache;
		}
		try {
			Query query = entityManager
					.createNativeQuery("SELECT CHARACTER_MAXIMUM_LENGTH FROM information_schema.columns "
							+ "WHERE table_schema = DATABASE() AND table_name = 'tbl_procesos_inscripcion' "
							+ "AND column_name = 'perfil'");
			Object resultado = query.getSingleResult();
			if (resultado instanceof Number) {
				longitudMaximaPerfilCache = ((Number) resultado).intValue();
			} else if (resultado != null) {
				longitudMaximaPerfilCache = Integer.parseInt(resultado.toString());
			}
		} catch (Exception e) {
			System.out.println(
					"[InscripcionesRepository] No fue posible obtener la longitud del campo perfil, se usará el valor por defecto "
							+ LONGITUD_DEFAULT_PERFIL + ". Detalle: " + e.getMessage());
			longitudMaximaPerfilCache = LONGITUD_DEFAULT_PERFIL;
		}
		if (longitudMaximaPerfilCache == null || longitudMaximaPerfilCache <= 0) {
			longitudMaximaPerfilCache = LONGITUD_DEFAULT_PERFIL;
		} else if (longitudMaximaPerfilCache > 0) {
			longitudMaximaPerfilCache = Math.max(1, longitudMaximaPerfilCache);
		}
		return longitudMaximaPerfilCache;
	}

	private int[] obtenerIdsPlanPrograma(Object elemento) {
		int[] valores = new int[] { -1, -1 };

		if (elemento instanceof InscripcionPlanesProgramas) {
			InscripcionPlanesProgramas ipp = (InscripcionPlanesProgramas) elemento;
			if (ipp.getIdPlan() != null) {
				valores[0] = ipp.getIdPlan();
			}
			if (ipp.getIdPrograma() != null) {
				valores[1] = ipp.getIdPrograma();
			}
			return valores;
		}

		String texto = elemento != null ? elemento.toString() : "";
		Matcher matcher = PLAN_PROGRAMA_PATTERN.matcher(texto);
		int index = 0;
		while (matcher.find() && index < valores.length) {
			valores[index] = Integer.parseInt(matcher.group(1));
			index++;
		}
		return valores;
	}

	@Override
	public List<TipoProceso> consultarNombre(ConvocatoriaParamConsulta tableroParamConsulta) {

		List<TipoProceso> lista = new ArrayList<TipoProceso>();

		String consulta = "SELECT t.*\r\n" + "FROM tbl_procesos_inscripcion t\r\n"
				+ "WHERE convocatoria_id = :id_convocatoria_selecionada AND id_tipo_proceso = :id_del_tipo_proceso AND id_categoria_proceso = 1";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("id_convocatoria_selecionada", tableroParamConsulta.getValueConvocatoriaEstatus());
		query.setParameter("id_del_tipo_proceso", tableroParamConsulta.getConsulNivelEducativo());

		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {

				TipoProceso convocatoria = mapeo(obj);
				lista.add(convocatoria);

			}
		}

		return lista;

	}

	@Override
	public List<InscripcionesTableroResumen> consultarTableroResumen(ConvocatoriaParamConsulta tableroParamConsulta) {

		List<InscripcionesTableroResumen> lista = new ArrayList<InscripcionesTableroResumen>();

		String consulta = "SELECT tc.nombre convocatoria ,tp.nombre plan,fd.id_programa, fd.nombre_tentativo programa, fd.identificador_final clave, (SELECT tmc2.nombre FROM tbl_malla_curricular tmc2 WHERE tmc2.id = tmc.id_padre) semestre, tmc.nombre bloque,  count(ti.id) no_estudiantes_inscritos FROM tbl_inscripciones ti\r\n"
				+ "                                                                                                                                                                                                                                                                INNER JOIN rel_proceso_inscipcion_planesyprogramas rpi ON rpi.id_programa = ti.idprograma AND rpi.id_plan = ti.idplan\r\n"
				+ "                                                                                                                                                                                                                                                                INNER JOIN tbl_procesos_inscripcion tpi ON tpi.proceso_inscripcion_id =  rpi.id_proceso_inscripcion\r\n"
				+ "                                                                                                                                                                                                                                                                INNER JOIN tbl_ficha_descriptiva_programa fd ON fd.id_programa = ti.idprograma and ti.idplan = fd.id_plan\r\n"
				+ "                                                                                                                                                                                                                                                                INNER JOIN tbl_planes tp ON tp.id_plan = ti.idplan\r\n"
				+ "                                                                                                                                                                                                                                                                INNER JOIN tbl_malla_curricular tmc ON tmc.id = fd.id_eje_capacitacion\r\n"
				+ "                                                                                                                                                                                                                                                                INNER JOIN tbl_convocatoria tc ON tc.convocatoria_id = tpi.convocatoria_id\r\n"
				+ "WHERE tpi.convocatoria_id = :id_convocatoria_selecionada AND tpi.id_tipo_proceso = :id_del_tipo_proceso  AND (ti.fecha_registro >= tpi.fecha_inicio AND ti.fecha_registro <= tpi.fecha_fin) AND (tpi.proceso_inscripcion_id = :id_del_nombre_selecionado AND tpi.id_categoria_proceso = 1 )\r\n"
				+ "group by rpi.id_programa";

		Query query = entityManager.createNativeQuery(consulta);

		query.setParameter("id_convocatoria_selecionada", tableroParamConsulta.getValueConvocatoriaEstatus());
		query.setParameter("id_del_tipo_proceso", tableroParamConsulta.getConsulNivelEducativo());
		query.setParameter("id_del_nombre_selecionado", tableroParamConsulta.getConsulNombreCorto());

		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {

				InscripcionesTableroResumen tblPlan = tableroInscrip(obj);
				lista.add(tblPlan);

			}
		}

		return lista;

	}

	@Override
	public List<InscripcionesConsultaResumen> consultarFiltros(ConvocatoriaParamConsulta tableroParamConsulta) {

		List<InscripcionesConsultaResumen> lista = new ArrayList<>();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		// Inicializar consulta base
		StringBuilder consulta = new StringBuilder("SELECT tp.proceso_inscripcion_id, \n" + "tp.convocatoria_id, \n"
				+ "tc.nombre convocatoria, \n" + "tp.nombre nombre, \n" + "tp.fecha_inicio, \n" + "tp.fecha_fin, \n"
				+ "cp.nombre tipo_proceso, \n" + "IF(tp.estatus = 0, 'Inactivo', 'Activo') estatus,\n"
				+ "tp.id_tipo_proceso, \n" + "tp.clave_proceso, \n" + "tp.semestre, \n" + "tp.perfil\n"
				+ "FROM tbl_procesos_inscripcion tp\n"
				+ "INNER JOIN tbl_convocatoria tc ON tc.convocatoria_id = tp.convocatoria_id\n"
				+ "INNER JOIN cat_procesos_inscripcion cp ON cp.id_proceso = tp.id_tipo_proceso\n"
				+ "WHERE tp.id_categoria_proceso = 1\n" + "AND tp.convocatoria_id = :id_convocatoria_selecionada ");

		// Variables auxiliares para agregar filtros opcionales
		boolean hasNombre = tableroParamConsulta.getConsulNombreCorto() != null
				&& !tableroParamConsulta.getConsulNombreCorto().isEmpty();
		boolean hasTipoProceso = tableroParamConsulta.getConsulNivelEducativo() != null;
		boolean hasFechaInicio = tableroParamConsulta.getConsulFechaApertura() != null;
		boolean hasFechaFin = tableroParamConsulta.getConsulFechaCierre() != null;

		// Añadir filtros opcionales
		if (hasNombre) {
			consulta.append("AND tp.nombre LIKE :nombre ");
		}
		if (hasTipoProceso) {
			consulta.append("AND tp.id_tipo_proceso = :id_tipo_proceso ");
		}
		if (hasFechaInicio && hasFechaFin) {
			consulta.append("AND tp.fecha_inicio >= :fecha_inicio AND tp.fecha_fin <= :fecha_fin ");
		}

		Query query = entityManager.createNativeQuery(consulta.toString());

		// Parámetro obligatorio
		query.setParameter("id_convocatoria_selecionada", tableroParamConsulta.getValueConvocatoriaEstatus());

		// Parámetros opcionales
		if (hasNombre) {
			query.setParameter("nombre", "%" + tableroParamConsulta.getConsulNombreCorto() + "%");
		}
		if (hasTipoProceso) {
			query.setParameter("id_tipo_proceso", tableroParamConsulta.getConsulNivelEducativo());
		}
		if (hasFechaInicio && hasFechaFin) {
			String fechaInicioStr = sdf.format(tableroParamConsulta.getConsulFechaApertura());
			String fechaFinStr = sdf.format(tableroParamConsulta.getConsulFechaCierre());
			query.setParameter("fecha_inicio", fechaInicioStr);
			query.setParameter("fecha_fin", fechaFinStr);
		}

		// Ejecutar consulta
		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {
				InscripcionesConsultaResumen tblPlan = mapFiltrosInscrip(obj);
				lista.add(tblPlan);
			}
		}

		return lista;
	}

	private InscripcionesConsultaResumen mapFiltrosInscrip(Object[] obj) {

		InscripcionesConsultaResumen regresa = new InscripcionesConsultaResumen();

		regresa.setProcesoInscripcionId(obj[0].toString());
		regresa.setIdConvocatoria(obj[1].toString());
		regresa.setNombreConvocatoria(obj[2].toString());
		regresa.setNombre(obj[3].toString());
		regresa.setFecIni(obj[4].toString());
		regresa.setFecFin(obj[5].toString());
		regresa.setTipoProceso(obj[6].toString());
		regresa.setEstatus(obj[7].toString());
		regresa.setIdTipoProceso(obj[8].toString());
		regresa.setClaveProceso(obj[9] != null ? obj[9].toString() : null);
		regresa.setSemestre(obj[10] != null ? obj[10].toString() : null);
		regresa.setPerfil(obj[11] != null ? obj[11].toString() : null);

		return regresa;
	}

	private InscripcionesTableroResumen tableroInscrip(Object[] obj) {

		InscripcionesTableroResumen regresa = new InscripcionesTableroResumen();

		regresa.setConvocatoria(obj[0].toString());
		regresa.setPlan(obj[1].toString());
		regresa.setIdPrograma(obj[2].toString());
		regresa.setPrograma(obj[3].toString());
		regresa.setClave(obj[4].toString());
		regresa.setSemestre(obj[5].toString());
		regresa.setBloque(obj[6].toString());
		regresa.setNoEstudiantesInscritos(obj[7].toString());

		return regresa;
	}

	private TblPlan mapeoTblPlan(Object[] obj) {

		TblPlan regresa = new TblPlan();

		regresa.setIdPlan((Integer) obj[0]);
		regresa.setNombre(obj[1].toString());

		return regresa;
	}

	private TipoProceso mapeo(Object[] obj) {

		TipoProceso regresa = new TipoProceso();

		regresa.setIdProceso((Integer) obj[0]);
		regresa.setNombre(obj[1].toString());

		return regresa;
	}

	@Override
	public Object getProcesoInscripcionById(Long procesoInscripcionId) {
		String query = "SELECT * FROM tbl_procesos_inscripcion WHERE proceso_inscripcion_id = :procesoInscripcionId";
		try {
			return entityManager.createNativeQuery(query).setParameter("procesoInscripcionId", procesoInscripcionId)
					.getSingleResult();
		} catch (NoResultException e) {
			return null; // No se encontró el registro
		}
	}

	// Método para actualizar los campos permitidos
	@Transactional
	@Override
	public void updateProcesoInscripcion(Long procesoInscripcionId, String nombre, LocalDateTime fechaInicio,
			LocalDateTime fechaFin, int estatus, Long idTipoProceso, Long convocatoriaId, String claveProceso,
			String semestre, String perfil) {
		if (fechaInicio == null || fechaFin == null || fechaFin.isBefore(fechaInicio)) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.captura.inicio.y.fin.del.proceso.el.fin"));
		}

		String query = "UPDATE tbl_procesos_inscripcion " + "SET nombre = ?, " + "fecha_inicio = ?, "
				+ "fecha_fin = ?, " + "estatus = ?, " + "id_tipo_proceso = ?, " + "convocatoria_id = ?, "
				+ "clave_proceso = ?, " + "semestre = ?, " + "perfil = ? "
				+ "WHERE proceso_inscripcion_id = ?";

		entityManager.createNativeQuery(query).setParameter(1, nombre).setParameter(2, fechaInicio)
				.setParameter(3, fechaFin).setParameter(4, estatus).setParameter(5, idTipoProceso)
				.setParameter(6, convocatoriaId).setParameter(7, normalizarTexto(claveProceso))
				.setParameter(8, normalizarEntero(semestre))
				.setParameter(9, prepararPerfil(perfil)).setParameter(10, procesoInscripcionId).executeUpdate();
	}

	private String normalizarTexto(String valor) {
		if (valor == null) {
			return null;
		}
		String limpio = valor.trim();
		return limpio.isEmpty() ? null : limpio;
	}

	private Integer normalizarEntero(String valor) {
		String limpio = normalizarTexto(valor);
		return limpio != null ? Integer.valueOf(limpio) : null;
	}

	private InscripcionPlanesProgramas mapeoNivelComp(Object[] obj) {

		InscripcionPlanesProgramas regresa = new InscripcionPlanesProgramas();

		Integer idPlan = Integer.parseInt(obj[1].toString());

		regresa.setIdPlan(idPlan);
		regresa.setNombrePlan(obj[2].toString());
		regresa.setIdPrograma((Integer) obj[3]);
		regresa.setNombrePrograma(obj[4].toString());
		regresa.setNombreBloque(obj[7] != null ? obj[7].toString() : null);
		regresa.setNombreSemestre(obj[8] != null ? obj[8].toString() : null);

		return regresa;

	}

	@Override
	public List<InscripcionPlanesProgramas> consultarPlanPrograma(InscripcionParamNueva inscripcionParamNueva) {

		List<InscripcionPlanesProgramas> lista = new ArrayList<InscripcionPlanesProgramas>();

		String consulta = "SELECT DISTINCT tc.convocatoria_id, tp.id_plan pll, tp.nombre plan, tfd.id_programa, tfd.nombre_tentativo programa, (rcpp.id_plan), tp.nombre,"
				+ "mcr.nombre bloque,"
				+ "(SELECT mcrs.nombre FROM tbl_malla_curricular mcrs WHERE mcrs.id = mcr.id_padre) semestre"
				+ " FROM tbl_convocatoria tc\r\n"
				+ "INNER JOIN rel_convocatoria_planesyprogramas rcpp ON rcpp.id_convocatoria = tc.convocatoria_id\r\n"
				+ "INNER JOIN tbl_ficha_descriptiva_programa tfd ON tfd.id_plan = rcpp.id_plan ANd tfd.id_programa = rcpp.id_programa\r\n"
				+ "INNER JOIN tbl_planes tp ON tp.id_plan = tfd.id_plan\r\n"
				+ "INNER JOIN tbl_malla_curricular tmc ON tmc.id_plan = tp.id_plan AND tmc.activo = 1\r\n"
				+ "INNER JOIN tbl_malla_curricular mcr ON mcr.id = tfd.id_eje_capacitacion \r\n"
				+ "WHERE tc.convocatoria_id = :idConvocatoria AND tp.id_plan = :idPlan \r\n"
				+ "order by tp.id_plan, semestre, mcr.nombre";

		String consulta2 = "SELECT DISTINCT (rcpp.id_plan), tp.nombre plan\r\n"
				+ "FROM tbl_convocatoria tc\r\n"
				+ "         INNER JOIN rel_convocatoria_planesyprogramas rcpp ON rcpp.id_convocatoria = tc.convocatoria_id\r\n"
				+ "         INNER JOIN tbl_planes tp ON tp.id_plan = rcpp.id_plan\r\n"
				+ "         INNER JOIN tbl_malla_curricular tmc ON tmc.id_plan = tp.id_plan AND tmc.activo = 1\r\n"
				+ "WHERE tc.convocatoria_id = :convocatoriaId";

		if (inscripcionParamNueva.getConvocatoriaSeleccionada() != null) {
			Query query2 = entityManager.createNativeQuery(consulta2);
			query2.setParameter("convocatoriaId", inscripcionParamNueva.getConvocatoriaSeleccionada());

			Query query = entityManager.createNativeQuery(consulta);

			// query.setParameter("idPlan", inscripcionParamNueva.get);

			List<Object[]> listaQuery2 = query2.getResultList();

			if (!listaQuery2.isEmpty()) {
				for (Object[] obj : listaQuery2) {

					query.setParameter("idConvocatoria", inscripcionParamNueva.getConvocatoriaSeleccionada());
					query.setParameter("idPlan", obj[0]);
					List<Object[]> listaQuery = query.getResultList();
					if (!listaQuery.isEmpty()) {
						for (Object[] obj2 : listaQuery) {

							InscripcionPlanesProgramas convocatoria = mapeoNivelComp(obj2);
							lista.add(convocatoria);

						}
					}

				}
			}
		}

		return lista;
	}
	
	@Override
	public List<InscripcionPlanesProgramas> consultarPlanProgramaPorProceso(Long procesoInscripcionId) {
		List<InscripcionPlanesProgramas> lista = new ArrayList<>();
		if (procesoInscripcionId == null) {
			return lista;
		}

		String consulta = "SELECT DISTINCT tpi.convocatoria_id, tp.id_plan pll, tp.nombre plan, tfd.id_programa, "
				+ "tfd.nombre_tentativo programa, rpi.id_plan, tp.nombre, mcr.nombre bloque, "
				+ "(SELECT mcrs.nombre FROM tbl_malla_curricular mcrs WHERE mcrs.id = mcr.id_padre) semestre "
				+ "FROM tbl_procesos_inscripcion tpi "
				+ "INNER JOIN rel_proceso_inscipcion_planesyprogramas rpi ON rpi.id_proceso_inscripcion = tpi.proceso_inscripcion_id "
				+ "INNER JOIN tbl_ficha_descriptiva_programa tfd ON tfd.id_programa = rpi.id_programa AND tfd.id_plan = rpi.id_plan "
				+ "INNER JOIN tbl_planes tp ON tp.id_plan = rpi.id_plan "
				+ "INNER JOIN tbl_malla_curricular mcr ON mcr.id = tfd.id_eje_capacitacion "
				+ "WHERE tpi.proceso_inscripcion_id = :procesoId";

		Query query = entityManager.createNativeQuery(consulta);
		query.setParameter("procesoId", procesoInscripcionId);
		List<Object[]> listaQuery = query.getResultList();

		if (!listaQuery.isEmpty()) {
			for (Object[] obj : listaQuery) {
				InscripcionPlanesProgramas convocatoria = mapeoNivelComp(obj);
				lista.add(convocatoria);
			}
		}
		return lista;
	}

	@Override
	@Transactional
	public void altaInscripcion(InscripcionParamNueva inscripcionParamNueva) {
		if (inscripcionParamNueva == null) {
			return;
		}
		validarFechasProceso(inscripcionParamNueva.getFechaInicio(), inscripcionParamNueva.getFechaFin());

		DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss z yyyy", Locale.ENGLISH);
		DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

		ZonedDateTime zonedDateTime = ZonedDateTime.parse(inscripcionParamNueva.getFechaInicio().toString(),
				inputFormatter);
		ZonedDateTime zonedDateTime2 = ZonedDateTime.parse(inscripcionParamNueva.getFechaFin().toString(),
				inputFormatter);
		ZonedDateTime currentDateTime = ZonedDateTime.now();

		String fecha1 = zonedDateTime.format(outputFormatter);
		String fecha2 = zonedDateTime2.format(outputFormatter);
		String fecha3 = currentDateTime.format(outputFormatter);

		String valorConvocatoria = inscripcionParamNueva.getConvocatoriaSeleccionada();
		String valorTipoProceso = inscripcionParamNueva.getProcesoSeleccionada();
		String semestreValor = inscripcionParamNueva.getSemestre();

		Integer idConvocatoria = valorConvocatoria != null ? Integer.parseInt(valorConvocatoria) : null;
		Integer idTipoProceso = valorTipoProceso != null ? Integer.parseInt(valorTipoProceso) : null;
		Integer semestreNum = semestreValor != null ? Integer.parseInt(semestreValor) : 0;

		if (idConvocatoria == null || idTipoProceso == null) {
			inscripcionParamNueva.setInscripcionExistente(true);
			return;
		}

		if (idTipoProceso == TIPO_PROCESO_ORDINARIO
				&& contarProcesosPorTipo(idConvocatoria, TIPO_PROCESO_ORDINARIO) > 0) {
			inscripcionParamNueva.setInscripcionExistente(true);
			return;
		}

		int consecutivo = obtenerSiguienteConsecutivoProceso();
		String claveProceso = prepararClaveProceso(inscripcionParamNueva, consecutivo);
		inscripcionParamNueva.setCalveProceso(claveProceso);
		String perfilNormalizado = prepararPerfil(inscripcionParamNueva.getPerfil());
		inscripcionParamNueva.setPerfil(perfilNormalizado);
		if (perfilNormalizado != null) {
			System.out.println("[InscripcionesRepository] Perfil normalizado (alta ordinaria) longitud="
					+ perfilNormalizado.length());
		} else {
			System.out.println("[InscripcionesRepository] Perfil normalizado (alta ordinaria) es null");
		}

		String consulta = "INSERT INTO tbl_procesos_inscripcion "
				+ "(nombre, clave_proceso, descripcion, fecha_inicio, fecha_fin, id_tipo_proceso, estatus, semestre, perfil, convocatoria_id, id_categoria_proceso) "
				+ "VALUES "
				+ "(:nombre, :claveProceso, :descripcion, :fechaInicio, :fechaFin, :idTipoProceso, :estatus, :semestre, :perfil, :convocatoriaId, :idCategoriaProceso)";

		String consultaRelConvocatoria = "select id, id_convocatoria, id_plan, id_programa from rel_convocatoria_planesyprogramas \r\n"
				+ "WHERE id_convocatoria = :idConvocatoria";

		String consultaRelacionProcesos = "INSERT INTO rel_proceso_inscipcion_planesyprogramas "
				+ "(id_proceso_inscripcion, id_plan, id_programa, fecha_modificacion) " + "VALUES "
				+ "(:idProceso, :idPlan, :idPrograma, :fchModificacion)";

		String consultaResumenBase = "SELECT\r\n" + "    rcp.id_convocatoria,\r\n" + "    tp.id_plan,\r\n"
				+ "    tfdp.id_programa,\r\n"
				+ "    CONCAT(substring_index(tp.identificador,'-',1),'-',tfdp.identificador_final,substr(tmc.nombre,1,1),substring_index(tmc.nombre,' ',-1),substr(tmc2.nombre,1,1),substring_index(tmc2.nombre,' ',-1),'-',CONCAT(DATE_FORMAT(tc.fecha_apertura, '%y'), LPAD(MONTH(tc.fecha_apertura), 2, '0')),'-',substr(tmc.nombre,1,1),substring_index(tmc.nombre,' ',-1),'-','000') grupo,\r\n"
				+ "    tp.nombre programa_educativa,\r\n" + "    tfdp.nombre_tentativo asignatura,\r\n"
				+ "    tfdp.identificador_final clave_asignatura,\r\n"
				+ "    substring_index(tmc2.nombre,' ',-1) semestre,\r\n"
				+ "    CONCAT(substring_index(tmc.nombre,' ',-1)) bloque,\r\n" + "    0 no_estudiantes,\r\n"
				+ "    0 no_grupos,\r\n" + "    0 estudiantes_x_grupo,\r\n" + "    0 grupo_resto,\r\n"
				+ "    0 estudiantes_resto\r\n" + "FROM rel_convocatoria_planesyprogramas rcp\r\n"
				+ "JOIN tbl_convocatoria tc ON rcp.id_convocatoria = tc.convocatoria_id\r\n"
				+ "JOIN tbl_planes tp ON  rcp.id_plan = tp.id_plan\r\n"
				+ "JOIN tbl_ficha_descriptiva_programa tfdp ON rcp.id_programa = tfdp.id_programa\r\n"
				+ "JOIN tbl_malla_curricular tmc ON tmc.id = tfdp.id_eje_capacitacion\r\n"
				+ "JOIN tbl_malla_curricular tmc2 ON tmc2.id = tmc.id_padre\r\n"
				+ "WHERE rcp.id_convocatoria = :idConv";

		String consultaInsertResumen = "INSERT INTO tbl_inscripcion_resumen "
				+ "(grupo, programa_educativo, asignatura, clave_asignatura, semestre, bloque, no_estudiantes,no_grupos,estudiantes_x_grupo, grupo_resto, estudiantes_resto, id_programa, id_plan, id_convocatoria ) "
				+ "VALUES "
				+ "(:grupo, :programaEducativo, :asignatura, :claveAsignatura, :semestre, :bloque, :numeroEstudiantes, :numeroGrupos, :estudiantesPorGrupo, :grupoResto, :estudiantesResto, :idPrograma, :idPlan, :idConvocatoria)";

		Query queryInsert = entityManager.createNativeQuery(consulta);
		queryInsert.setParameter("nombre", inscripcionParamNueva.getNombre());
		queryInsert.setParameter("claveProceso", claveProceso);
		queryInsert.setParameter("descripcion", inscripcionParamNueva.getDescripcion());
		queryInsert.setParameter("fechaInicio", fecha1);
		queryInsert.setParameter("fechaFin", fecha2);
		queryInsert.setParameter("idTipoProceso", idTipoProceso);
		queryInsert.setParameter("estatus", inscripcionParamNueva.getAltaEstatus());
		queryInsert.setParameter("semestre", semestreNum);
		queryInsert.setParameter("perfil", inscripcionParamNueva.getPerfil());
		queryInsert.setParameter("convocatoriaId", idConvocatoria);
		queryInsert.setParameter("idCategoriaProceso", 1);

		queryInsert.executeUpdate();
		inscripcionParamNueva.setInscripcionExistente(false);

		Query queryIdGenerado = entityManager.createNativeQuery("SELECT LAST_INSERT_ID()");
		Object idGenerado = queryIdGenerado.getSingleResult();

		Query queryRelConvocatoria = entityManager.createNativeQuery(consultaRelConvocatoria);
		queryRelConvocatoria.setParameter("idConvocatoria", idConvocatoria);

		List<Object[]> listaConvocatoria = queryRelConvocatoria.getResultList();
		for (Object[] row : listaConvocatoria) {
			Object idPlan = row[2];
			Object idPrograma = row[3];

			Query queryRelacion = entityManager.createNativeQuery(consultaRelacionProcesos);
			queryRelacion.setParameter("idProceso", idGenerado);
			queryRelacion.setParameter("idPlan", idPlan);
			queryRelacion.setParameter("idPrograma", idPrograma);
			queryRelacion.setParameter("fchModificacion", fecha3);
			queryRelacion.executeUpdate();
		}

		Query queryResumen = entityManager.createNativeQuery(consultaResumenBase);
		queryResumen.setParameter("idConv", idConvocatoria);

		List<Object[]> listaResumen = queryResumen.getResultList();
		for (Object[] row : listaResumen) {
			Query queryInsertResumen = entityManager.createNativeQuery(consultaInsertResumen);

			queryInsertResumen.setParameter("idPrograma", row[2]);
			queryInsertResumen.setParameter("idPlan", row[1]);
			queryInsertResumen.setParameter("idConvocatoria", row[0]);
			queryInsertResumen.setParameter("grupo", row[3]);
			queryInsertResumen.setParameter("programaEducativo", row[4]);
			queryInsertResumen.setParameter("asignatura", row[5]);
			queryInsertResumen.setParameter("claveAsignatura", row[6]);
			queryInsertResumen.setParameter("semestre", row[7]);
			queryInsertResumen.setParameter("bloque", row[8]);
			queryInsertResumen.setParameter("numeroEstudiantes", row[9]);
			queryInsertResumen.setParameter("numeroGrupos", row[10]);
			queryInsertResumen.setParameter("estudiantesPorGrupo", row[11]);
			queryInsertResumen.setParameter("grupoResto", row[12]);
			queryInsertResumen.setParameter("estudiantesResto", row[13]);
			queryInsertResumen.executeUpdate();
		}
	}

	@Override
	public List<TblPlan> consultarPlan(InscripcionParamNueva inscripcionParamNueva) {

		List<TblPlan> lista = new ArrayList<TblPlan>();

		if (inscripcionParamNueva.getConvocatoriaSeleccionada() != null) {
			String consulta = "SELECT DISTINCT (rcpp.id_plan), tp.nombre plan\r\n" + "FROM tbl_convocatoria tc\r\n"
					+ "         INNER JOIN rel_convocatoria_planesyprogramas rcpp ON rcpp.id_convocatoria = tc.convocatoria_id\r\n"
					+ "         INNER JOIN tbl_planes tp ON tp.id_plan = rcpp.id_plan\r\n"
					+ "         INNER JOIN tbl_malla_curricular tmc ON tmc.id_plan = tp.id_plan AND tmc.activo = 1\r\n"
					+ "WHERE tc.convocatoria_id = :idConvocatoria";

			String valorSeleccionado = inscripcionParamNueva.getConvocatoriaSeleccionada();
			Integer idConvocatoria = Integer.parseInt(valorSeleccionado);
			Query query = entityManager.createNativeQuery(consulta);
			query.setParameter("idConvocatoria", idConvocatoria);

			List<Object[]> listaQuery = query.getResultList();

			if (!listaQuery.isEmpty()) {
				for (Object[] obj : listaQuery) {

					TblPlan tblPlan = mapeoTblPlan(obj);
					lista.add(tblPlan);

				}
			}
		} else {

			String consultaP = "select tp.id_plan, tp.nombre from tbl_planes tp where tp.id_estatus_plan = 1";

			Query query = entityManager.createNativeQuery(consultaP);

			List<Object[]> listaQuery = query.getResultList();

			if (!listaQuery.isEmpty()) {
				for (Object[] obj : listaQuery) {

					TblPlan tblPlan = mapeoTblPlan(obj);
					lista.add(tblPlan);

				}
			}

		}
		return lista;

	}

	@Override
	@Transactional
	public void altaInscripcionExtra(InscripcionParamNueva inscripcionParamNueva) {

		if (inscripcionParamNueva == null) {
			return;
		}
		validarFechasProceso(inscripcionParamNueva.getFechaInicio(), inscripcionParamNueva.getFechaFin());

		DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss z yyyy", Locale.ENGLISH);
		DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

		ZonedDateTime zonedInicio = ZonedDateTime.parse(inscripcionParamNueva.getFechaInicio().toString(),
				inputFormatter);
		ZonedDateTime zonedFin = ZonedDateTime.parse(inscripcionParamNueva.getFechaFin().toString(), inputFormatter);
		ZonedDateTime zonedActual = ZonedDateTime.now();
		LocalDateTime fechaActual = zonedActual.toLocalDateTime();

		String fechaInicio = zonedInicio.format(outputFormatter);
		String fechaFin = zonedFin.format(outputFormatter);
		String fechaModificacion = zonedActual.format(outputFormatter);

		Integer idConvocatoria = inscripcionParamNueva.getConvocatoriaSeleccionada() != null
				? Integer.parseInt(inscripcionParamNueva.getConvocatoriaSeleccionada())
				: null;
		Integer semestreNum = inscripcionParamNueva.getSemestre() != null
				? Integer.parseInt(inscripcionParamNueva.getSemestre())
				: 0;

		if (idConvocatoria == null) {
			inscripcionParamNueva.setInscripcionOrdinaria(true);
			return;
		}

		if (contarProcesosPorTipo(idConvocatoria, TIPO_PROCESO_ORDINARIO) <= 0) {
			inscripcionParamNueva.setInscripcionOrdinaria(true);
			return;
		}

		LocalDateTime fechaFinOrdinario = obtenerFechaFinProcesoOrdinario(idConvocatoria);
		if (fechaFinOrdinario != null && fechaFinOrdinario.isAfter(fechaActual)) {
			inscripcionParamNueva.setFechaMayor(true);
			inscripcionParamNueva.setInscripcionOrdinaria(true);
			return;
		}

		List<?> planesProgramasSeleccionados = inscripcionParamNueva.getPlanesProgramas();
		if (planesProgramasSeleccionados == null || planesProgramasSeleccionados.isEmpty()) {
			inscripcionParamNueva.setPlanProgramaBoolean(true);
			return;
		}

		for (Object elemento : planesProgramasSeleccionados) {
			int[] ids = obtenerIdsPlanPrograma(elemento);
			if (ids[0] > 0 && ids[1] > 0
					&& existePlanProgramaExtraordinario(idConvocatoria, ids[0], ids[1], fechaActual)) {
				inscripcionParamNueva.setPlanProgramaBoolean(true);
				return;
			}
		}

		int consecutivo = obtenerSiguienteConsecutivoProceso();
		String claveProceso = prepararClaveProceso(inscripcionParamNueva, consecutivo);
		inscripcionParamNueva.setCalveProceso(claveProceso);
		String perfilNormalizado = prepararPerfil(inscripcionParamNueva.getPerfil());
		inscripcionParamNueva.setPerfil(perfilNormalizado);
		if (perfilNormalizado != null) {
			System.out.println("[InscripcionesRepository] Perfil normalizado (alta extraordinaria) longitud="
					+ perfilNormalizado.length());
		} else {
			System.out.println("[InscripcionesRepository] Perfil normalizado (alta extraordinaria) es null");
		}

		String consultaInsertProceso = "INSERT INTO tbl_procesos_inscripcion "
				+ "(nombre, clave_proceso, descripcion, fecha_inicio, fecha_fin, id_tipo_proceso, estatus, semestre, perfil, convocatoria_id, id_categoria_proceso) "
				+ "VALUES "
				+ "(:nombre, :claveProceso, :descripcion, :fechaInicio, :fechaFin, :idTipoProceso, :estatus, :semestre, :perfil, :convocatoriaId, :idCategoriaProceso)";

		String consultaRelacion = "INSERT INTO rel_proceso_inscipcion_planesyprogramas "
				+ "(id_proceso_inscripcion, id_plan, id_programa, fecha_modificacion) "
				+ "VALUES (:idProceso, :idPlan, :idPrograma, :fchModificacion)";

		Query insertProceso = entityManager.createNativeQuery(consultaInsertProceso);
		insertProceso.setParameter("nombre", inscripcionParamNueva.getNombre());
		insertProceso.setParameter("claveProceso", claveProceso);
		insertProceso.setParameter("descripcion", inscripcionParamNueva.getDescripcion());
		insertProceso.setParameter("fechaInicio", fechaInicio);
		insertProceso.setParameter("fechaFin", fechaFin);
		insertProceso.setParameter("idTipoProceso", TIPO_PROCESO_EXTRAORDINARIO);
		insertProceso.setParameter("estatus", inscripcionParamNueva.getAltaEstatus());
		insertProceso.setParameter("semestre", semestreNum);
		insertProceso.setParameter("perfil", inscripcionParamNueva.getPerfil());
		insertProceso.setParameter("convocatoriaId", idConvocatoria);
		insertProceso.setParameter("idCategoriaProceso", 1);
		insertProceso.executeUpdate();

		Query queryIdGenerado = entityManager.createNativeQuery("SELECT LAST_INSERT_ID()");
		Object idGenerado = queryIdGenerado.getSingleResult();

		for (Object elemento : planesProgramasSeleccionados) {
			int[] ids = obtenerIdsPlanPrograma(elemento);
			if (ids[0] <= 0 || ids[1] <= 0) {
				continue;
			}
			Query insertRelacion = entityManager.createNativeQuery(consultaRelacion);
			insertRelacion.setParameter("idProceso", idGenerado);
			insertRelacion.setParameter("idPlan", ids[0]);
			insertRelacion.setParameter("idPrograma", ids[1]);
			insertRelacion.setParameter("fchModificacion", fechaModificacion);
			insertRelacion.executeUpdate();
		}

		inscripcionParamNueva.setInscripcionOrdinaria(false);
		inscripcionParamNueva.setPlanProgramaBoolean(false);
		inscripcionParamNueva.setFechaMayor(false);
	}

	@Transactional
	@Override
	public void deleteProcesoInscripcion(Long procesoInscripcionId, Long convocatoriaId, String tipoProceso) {
		try {
			// 1. Eliminar registros relacionados en tbl_terminosycondiciones
			String deleteTerminosQuery = "DELETE FROM tbl_terminosycondiciones WHERE id_proceso_inscripcion = ?";
			entityManager.createNativeQuery(deleteTerminosQuery).setParameter(1, procesoInscripcionId).executeUpdate();

			// 2. Eliminar registros relacionados en tbl_encuestas_contestadas
			String deleteEncuestasQuery = "DELETE FROM tbl_encuestas_contestadas WHERE id_proceso_inscripcion = ?";
			entityManager.createNativeQuery(deleteEncuestasQuery).setParameter(1, procesoInscripcionId).executeUpdate();

			// 3. Eliminar registros relacionados en tbl_dispersiones
			String deleteDispersionesQuery = "DELETE FROM tbl_dispersiones WHERE id_proceso_inscripcion = ?";
			entityManager.createNativeQuery(deleteDispersionesQuery).setParameter(1, procesoInscripcionId)
					.executeUpdate();
			// 4. Eliminar registros en rel_proceso_inscipcion_planesyprogramas
			String deleteRelacionesQuery = "DELETE FROM rel_proceso_inscipcion_planesyprogramas WHERE id_proceso_inscripcion = ?";
			entityManager.createNativeQuery(deleteRelacionesQuery).setParameter(1, procesoInscripcionId)
					.executeUpdate();

			if (tipoProceso.equalsIgnoreCase("Ordinario")) {

				// 5. Eliminar registros en tbl_inscripcion_resumen
				String deleteResumenQuery = "DELETE FROM tbl_inscripcion_resumen WHERE id_convocatoria = ?";
				entityManager.createNativeQuery(deleteResumenQuery).setParameter(1, convocatoriaId).executeUpdate();

			}

			// 6. Eliminar el registro principal en tbl_procesos_inscripcion
			String deletePrincipalQuery = "DELETE FROM tbl_procesos_inscripcion WHERE proceso_inscripcion_id = ?";
			entityManager.createNativeQuery(deletePrincipalQuery).setParameter(1, procesoInscripcionId).executeUpdate();
		} catch (Exception e) {
			throw new RuntimeException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.error.al.eliminar.el.proceso.de.inscripcion.y"), e);
		}
	}
	
	@Override
	@Transactional
	public void actualizarPlanesProgramasProceso(Long procesoInscripcionId,
			List<InscripcionPlanesProgramas> planesProgramas) {
		if (procesoInscripcionId == null) {
			return;
		}

		String deleteRelacionesQuery = "DELETE FROM rel_proceso_inscipcion_planesyprogramas WHERE id_proceso_inscripcion = :procesoId";
		entityManager.createNativeQuery(deleteRelacionesQuery).setParameter("procesoId", procesoInscripcionId)
				.executeUpdate();

		if (planesProgramas == null || planesProgramas.isEmpty()) {
			return;
		}

		String insertRelacion = "INSERT INTO rel_proceso_inscipcion_planesyprogramas "
				+ "(id_proceso_inscripcion, id_plan, id_programa, fecha_modificacion) "
				+ "VALUES (:idProceso, :idPlan, :idPrograma, :fchModificacion)";

		Timestamp fechaModificacion = Timestamp.valueOf(LocalDateTime.now());

		for (Object elemento : planesProgramas) {
			int[] ids = obtenerIdsPlanPrograma(elemento);
			if (ids[0] <= 0 || ids[1] <= 0) {
				continue;
			}
			entityManager.createNativeQuery(insertRelacion).setParameter("idProceso", procesoInscripcionId)
					.setParameter("idPlan", ids[0]).setParameter("idPrograma", ids[1])
					.setParameter("fchModificacion", fechaModificacion).executeUpdate();
		}
	}

	@Override
	public List<InscripcionesTableroResumen> altaInscripciones(InscripcionParamNueva inscripcionParamNueva) {
		// TODO Auto-generated method stub
		return null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<ReenvioCorreoInscripcionDTO> obtenerInscripcionesParaReenvioConPaginacion(
			Long idProcesoInscripcionSeleccionado, Long estatusEnvio, Long idPlanSeleccionado,
			Long idProgramaSeleccionado, String matricula, int first, int pageSize) {

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ");
		sql.append("       tp.id_persona                 AS idPersona, ");
		sql.append("       tpi.proceso_inscripcion_id    AS procesoInscripcion, ");
		sql.append("       tp.sso_nombre                 AS nombre, ");
		sql.append("       tp.sso_apellidoPaterno        AS primerApellido, ");
		sql.append("       tp.sso_apellidoMaterno        AS segundoApellido, ");
		sql.append("       tp.sso_idUsuario              AS usuario ");
		sql.append("FROM tbl_inscripciones ti ");
		sql.append("     INNER JOIN tbl_procesos_inscripcion tpi ");
		sql.append("         ON ti.fecha_registro >= tpi.fecha_inicio ");
		sql.append("        AND ti.fecha_registro <= tpi.fecha_fin ");
		sql.append("     INNER JOIN rel_proceso_inscipcion_planesyprogramas rgp ");
		sql.append("         ON rgp.id_programa = ti.idprograma ");
		sql.append("     INNER JOIN tbl_ficha_descriptiva_programa tfdp ");
		sql.append("         ON ti.idprograma = tfdp.id_programa ");
		sql.append("     INNER JOIN tbl_malla_curricular tmc ");
		sql.append("         ON tmc.id = tfdp.id_eje_capacitacion ");
		sql.append("     INNER JOIN tbl_envio_correo tec ");
		sql.append("         ON tec.id_proceso_inscripcion = tpi.proceso_inscripcion_id ");
		sql.append("        AND tec.envio_correo = :estatusEnvio ");
		sql.append("        AND tec.id_persona = ti.Idpersona  ");
		sql.append("     INNER JOIN tbl_persona tp ");
		sql.append("         ON tp.id_persona = tec.id_persona ");
		sql.append("        AND rgp.id_plan = ti.idplan ");
		sql.append("        AND tpi.proceso_inscripcion_id = rgp.id_proceso_inscripcion ");
		sql.append("WHERE tpi.proceso_inscripcion_id = :idProcesoInscripcionSeleccionado ");
		sql.append("  AND (:idPlanSeleccionado IS NULL OR ti.idplan = :idPlanSeleccionado) ");
		sql.append("  AND (:idProgramaSeleccionado IS NULL OR ti.idprograma = :idProgramaSeleccionado) ");
		sql.append("  AND (:matricula IS NULL OR tp.sso_idUsuario = :matricula) ");
		sql.append("GROUP BY ti.Idpersona ");

		Query query = entityManager.createNativeQuery(sql.toString()).setParameter("estatusEnvio", estatusEnvio)
				.setParameter("idProcesoInscripcionSeleccionado", idProcesoInscripcionSeleccionado)
				.setParameter("idPlanSeleccionado", idPlanSeleccionado)
				.setParameter("idProgramaSeleccionado", idProgramaSeleccionado).setParameter("matricula", matricula);

		// Paginación
		query.setFirstResult(first); // offset
		query.setMaxResults(pageSize); // límite

		List<Object[]> resultados = query.getResultList();

		return resultados.stream().map(this::mapearReenvioCorreoInscripcion).collect(Collectors.toList());
	}

	private ReenvioCorreoInscripcionDTO mapearReenvioCorreoInscripcion(Object[] row) {
		ReenvioCorreoInscripcionDTO dto = new ReenvioCorreoInscripcionDTO();
		dto.setIdPersona(getLongValue(row[0]));
		dto.setIdProcesoInscripcion(getLongValue(row[1]));
		dto.setNombre((String) row[2]);
		dto.setPrimerApellido((String) row[3]);
		dto.setSegundoApellido((String) row[4]);
		dto.setIdUsuario((String) row[5]);
		return dto;
	}

	@Override
	public Long contarInscripcionesParaReenvio(Long idProcesoInscripcionSeleccionado, Long estatusEnvio,
			Long idPlanSeleccionado, Long idProgramaSeleccionado, String matricula) {

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT COUNT(DISTINCT ti.Idpersona) ");
		sql.append("FROM tbl_inscripciones ti ");
		sql.append("     INNER JOIN tbl_procesos_inscripcion tpi ");
		sql.append("         ON ti.fecha_registro >= tpi.fecha_inicio ");
		sql.append("        AND ti.fecha_registro <= tpi.fecha_fin ");
		sql.append("     INNER JOIN rel_proceso_inscipcion_planesyprogramas rgp ");
		sql.append("         ON rgp.id_programa = ti.idprograma ");
		sql.append("     JOIN tbl_ficha_descriptiva_programa tfdp ");
		sql.append("         ON ti.idprograma = tfdp.id_programa ");
		sql.append("     JOIN tbl_malla_curricular tmc ");
		sql.append("         ON tmc.id = tfdp.id_eje_capacitacion ");
		sql.append("     JOIN tbl_envio_correo tec ");
		sql.append("         ON tec.id_proceso_inscripcion = tpi.proceso_inscripcion_id ");
		sql.append("        AND tec.envio_correo = :estatusEnvio ");
		sql.append("        AND tec.id_persona = ti.Idpersona  ");
		sql.append("     JOIN tbl_persona tp ");
		sql.append("         ON tp.id_persona = tec.id_persona ");
		sql.append("        AND rgp.id_plan = ti.idplan ");
		sql.append("        AND tpi.proceso_inscripcion_id = rgp.id_proceso_inscripcion ");
		sql.append("WHERE tpi.proceso_inscripcion_id = :idProcesoInscripcionSeleccionado ");
		sql.append("  AND (:idPlanSeleccionado IS NULL OR ti.idplan = :idPlanSeleccionado) ");
		sql.append("  AND (:idProgramaSeleccionado IS NULL OR ti.idprograma = :idProgramaSeleccionado) ");
		sql.append("  AND (:matricula IS NULL OR tp.sso_idUsuario = :matricula) ");

		Query query = entityManager.createNativeQuery(sql.toString()).setParameter("estatusEnvio", estatusEnvio)
				.setParameter("idProcesoInscripcionSeleccionado", idProcesoInscripcionSeleccionado)
				.setParameter("idPlanSeleccionado", idPlanSeleccionado)
				.setParameter("idProgramaSeleccionado", idProgramaSeleccionado).setParameter("matricula", matricula);

		Number total = (Number) query.getSingleResult();
		return total.longValue();
	}

	private Long getLongValue(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof Number) {
			return ((Number) value).longValue();
		}
		return null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<ModificacionInscripcionDTO> obtenerMateriasParaModificarInscripcion(Long idPersona,
			Long idProcesoInscripcion) {

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT ");
		sql.append("    ti.id                          AS idInscripciones, ");
		sql.append("    ti.asignatura                 AS programa, ");
		sql.append("    tfdp.tipo                     AS tipoPrograma, ");
		sql.append("    (SELECT tmc2.nombre ");
		sql.append("       FROM tbl_malla_curricular tmc2 ");
		sql.append("      WHERE tmc2.id = tmc.id_padre) AS semestre, ");
		sql.append("    tmc.nombre                    AS bloque, ");
        sql.append(estadoInterbloqueEnConsulta());
		sql.append("FROM tbl_inscripciones ti ");
		sql.append("    INNER JOIN tbl_procesos_inscripcion tpi ");
		sql.append("        ON ti.fecha_registro >= tpi.fecha_inicio ");
		sql.append("       AND ti.fecha_registro <= tpi.fecha_fin ");
		sql.append("    INNER JOIN rel_proceso_inscipcion_planesyprogramas rgp ");
		sql.append("        ON rgp.id_programa = ti.idprograma ");
		sql.append("    INNER JOIN tbl_ficha_descriptiva_programa tfdp ");
		sql.append("        ON ti.idprograma = tfdp.id_programa ");
		sql.append("    INNER JOIN tbl_malla_curricular tmc ");
		sql.append("        ON tmc.id = tfdp.id_eje_capacitacion ");
		sql.append("       AND rgp.id_plan = ti.idplan ");
		sql.append("       AND tpi.proceso_inscripcion_id = rgp.id_proceso_inscripcion ");
		sql.append("WHERE ti.Idpersona = :idPersona ");
		sql.append("  AND tpi.proceso_inscripcion_id = :idProcesoInscripcionSeleccionado ");

		List<Object[]> resultados = entityManager.createNativeQuery(sql.toString()).setParameter("idPersona", idPersona)
				.setParameter("idProcesoInscripcionSeleccionado", idProcesoInscripcion).getResultList();

		return resultados.stream().map(this::mapearModificacionInscripcion).collect(Collectors.toList());
	}

    private String estadoInterbloqueEnConsulta() {
        String minimo = "COALESCE(NULLIF(TRIM(evento.calificacion_min_aprobatoria), ''), TRIM(cursada.calificacion_min_aprobatoria))";
        return "CASE WHEN ti.interbloque_pendiente = 1 THEN CASE WHEN ("
            + " SELECT MAX(CASE WHEN alumno.calificacion_final >= CAST(" + minimo + " AS DECIMAL(10,2)) THEN 2 ELSE 1 END) "
            + " FROM tbl_ficha_descriptiva_programa antecedente "
            + " JOIN tbl_inscripciones registro ON registro.idprograma = antecedente.id_programa "
            + "   AND registro.Idpersona = ti.Idpersona AND registro.idplan = ti.idplan "
            + "   AND registro.id_proceso_inscripcion = ti.id_proceso_inscripcion "
            + " JOIN tbl_dispersiones dispersion ON dispersion.id_proceso_inscripcion = registro.id_proceso_inscripcion "
            + " JOIN rel_dispersiones_grupo relacion ON relacion.id_dispersion = dispersion.id_dispersion "
            + " JOIN tbl_grupos grupo ON grupo.id = relacion.id_grupo AND grupo.acta_cerrada = 1 "
            + " JOIN tbl_eventos evento ON evento.id_evento = grupo.id_evento AND evento.id_evento = relacion.id_evento "
            + " JOIN tbl_ficha_descriptiva_programa cursada ON cursada.id_programa = evento.id_programa "
            + " JOIN rel_grupo_participante alumno ON alumno.id_grupo = grupo.id AND alumno.id_persona_participante = ti.Idpersona "
            + " WHERE antecedente.id_programa = tfdp.id_programa_antecedente AND antecedente.id_plan = ti.idplan "
            + " AND (cursada.id_programa = antecedente.id_programa "
            + "   OR (NULLIF(TRIM(antecedente.nombre_tentativo), '') IS NOT NULL "
            + "       AND LOWER(TRIM(cursada.nombre_tentativo)) = LOWER(TRIM(antecedente.nombre_tentativo)))) "
            + " AND alumno.calificacion_final IS NOT NULL AND " + minimo + " REGEXP '^[0-9]+([.][0-9]+)?$' "
            + ") = 1 THEN 'Cierre por reprobaci\u00f3n del antecedente' ELSE 'Pendiente de confirmaci\u00f3n' END "
            + "ELSE NULL END AS estado_interbloque ";
    }

	private ModificacionInscripcionDTO mapearModificacionInscripcion(Object[] row) {
		ModificacionInscripcionDTO dto = new ModificacionInscripcionDTO();

		dto.setIdInscripciones(getLongValue(row[0]));
		dto.setPrograma((String) row[1]);
		dto.setTipoPrograma((String) row[2]);
		dto.setSemestre((String) row[3]);
		dto.setBloque((String) row[4]);
		dto.setEstadoInterbloque((String) row[5]);
		dto.setChecked(true);

		return dto;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void eliminarInscripcionesPorIds(List<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return;
		}

		List<Long> seleccion = ids.stream().filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList());
		if (seleccion.isEmpty()) {
			return;
		}
		// La transacción del servicio abarca los vínculos de optativas y la inscripción.
		entityManager.createNativeQuery("SELECT id FROM tbl_inscripciones WHERE id IN (:ids) ORDER BY id FOR UPDATE")
				.setParameter("ids", seleccion).getResultList();
		List<Object[]> pendientes = new ArrayList<>(entityManager.createNativeQuery(
				"SELECT id_inscripcion, id_adeudo_origen, id_inscripcion_anterior FROM rel_inscripcion_optativa "
				+ "WHERE id_inscripcion IN (:ids) ORDER BY id_inscripcion FOR UPDATE")
				.setParameter("ids", seleccion).getResultList());
		Number posteriores = (Number) entityManager.createNativeQuery(
				"SELECT COUNT(*) FROM rel_inscripcion_optativa WHERE id_inscripcion NOT IN (:ids) "
				+ "AND (id_adeudo_origen IN (:ids) OR id_inscripcion_anterior IN (:ids))")
				.setParameter("ids", seleccion).getSingleResult();
		if (posteriores.longValue() > 0) {
			throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.no.puedes.eliminar.una.inscripcion.que.es.antecedente"));
		}
		// Las sustitutas se retiran antes que sus antecedentes; nunca se rompe una cadena externa.
		while (!pendientes.isEmpty()) {
			List<Long> hojas = pendientes.stream().filter(fila -> pendientes.stream().noneMatch(otra ->
					!Objects.equals(getLongValue(fila[0]), getLongValue(otra[0]))
					&& (Objects.equals(getLongValue(fila[0]), getLongValue(otra[1]))
							|| Objects.equals(getLongValue(fila[0]), getLongValue(otra[2])))))
					.map(fila -> getLongValue(fila[0])).collect(Collectors.toList());
			if (hojas.isEmpty()) {
				throw new IllegalArgumentException(textosInscripcion.obtenerTexto("gw.inscripcion.mensaje.la.cadena.de.optativas.requiere.conciliacion.antes.de"));
			}
			entityManager.createNativeQuery("DELETE FROM rel_inscripcion_optativa WHERE id_inscripcion IN (:ids)")
					.setParameter("ids", hojas).executeUpdate();
			pendientes.removeIf(fila -> hojas.contains(getLongValue(fila[0])));
		}
		entityManager.createNativeQuery("DELETE FROM tbl_inscripciones WHERE id IN (:ids)")
				.setParameter("ids", seleccion).executeUpdate();

	}

}
