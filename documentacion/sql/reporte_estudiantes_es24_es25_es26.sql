-- Una fila por estudiante y plan de tbl_persona_aspirante, sin filtro de cuenta activa.
-- Último periodo activo: última participación curricular con nota distinta de cero
-- y sin baja contabilizable, según el periodo de la clave del evento.
-- Avance: créditos de UD aprobadas, deduplicadas por equivalencia curricular,
-- divididos entre los créditos totales del plan. Sin notas, el avance es '-'.
WITH universo AS (
    SELECT DISTINCT a.id_persona, a.id_plan, p.sso_idUsuario AS matricula,
           NULLIF(CONCAT_WS(' ', NULLIF(TRIM(p.sso_nombre), ''),
               NULLIF(TRIM(p.sso_apellidoPaterno), ''),
               NULLIF(TRIM(p.sso_apellidoMaterno), '')), '') AS nombre,
           pl.nombre AS programa
    FROM tbl_persona_aspirante a
    JOIN tbl_persona p ON p.id_persona = a.id_persona
    JOIN tbl_planes pl ON pl.id_plan = a.id_plan
    WHERE pl.identificador IN ('AGP-2024-1', 'CFP-2024-1', 'DE-2024-1',
                               'EM-2024-1', 'GI-2024-1', 'SA-2024-1')
      AND (p.sso_idUsuario LIKE 'ES24%' OR p.sso_idUsuario LIKE 'ES25%'
           OR p.sso_idUsuario LIKE 'ES26%')
), personas AS (
    SELECT DISTINCT id_persona FROM universo
), planes AS (
    SELECT DISTINCT id_plan FROM universo
), telefonos_ordenados AS (
    SELECT t.id_persona, t.id_tipo_telefono, TRIM(t.sso_telefono) AS telefono,
           ROW_NUMBER() OVER (PARTITION BY t.id_persona, t.id_tipo_telefono
               ORDER BY t.fecha_actualizacion DESC, t.id_persona_telefono DESC) AS orden
    FROM personas p
    JOIN rel_persona_telefono t ON t.id_persona = p.id_persona
    WHERE t.activo = 1 AND t.id_tipo_telefono IN (1, 2)
      AND NULLIF(TRIM(t.sso_telefono), '') IS NOT NULL
), telefonos AS (
    SELECT id_persona,
           MAX(CASE WHEN id_tipo_telefono = 1 THEN telefono END) AS fijo,
           MAX(CASE WHEN id_tipo_telefono = 2 THEN telefono END) AS movil
    FROM telefonos_ordenados
    WHERE orden = 1
    GROUP BY id_persona
), periodos AS (
    SELECT DISTINCT nombre_periodo,
           CAST(SUBSTRING_INDEX(nombre_periodo, '-', 1) AS UNSIGNED) * 100
           + CAST(SUBSTRING_INDEX(nombre_periodo, '-', -1) AS UNSIGNED) AS clave
    FROM tbl_periodos_inscripcion
    WHERE nombre_periodo REGEXP '^[0-9]{4}-[0-9]{1,2}$'
), equivalencias AS (
    SELECT f.id_plan, LOWER(TRIM(f.nombre_tentativo)) AS asignatura,
           MIN(f.id_programa) AS id_programa
    FROM planes p
    JOIN tbl_ficha_descriptiva_programa f ON f.id_plan = p.id_plan
    WHERE NULLIF(TRIM(f.nombre_tentativo), '') IS NOT NULL
    GROUP BY f.id_plan, LOWER(TRIM(f.nombre_tentativo))
), resultados_ud AS (
    SELECT STRAIGHT_JOIN u.id_persona, u.id_plan, eq.id_programa,
           MAX(CASE WHEN origen.calificacion_min_aprobatoria REGEXP '^[0-9]+([.][0-9]+)?$'
                    THEN r.calificacion_final >= CAST(origen.calificacion_min_aprobatoria AS DECIMAL(10,2))
               END) AS aprobada,
           MAX(CASE WHEN r.calificacion_final <> 0 THEN per.clave END) AS ultimo_periodo
    FROM universo u
    JOIN rel_grupo_participante r ON r.id_persona_participante = u.id_persona
    JOIN tbl_grupos g ON g.id = r.id_grupo
    JOIN tbl_eventos e ON e.id_evento = g.id_evento
    JOIN tbl_ficha_descriptiva_programa origen ON origen.id_programa = e.id_programa
    JOIN equivalencias eq ON eq.id_plan = u.id_plan
                         AND eq.asignatura = LOWER(TRIM(origen.nombre_tentativo))
    LEFT JOIN periodos per ON per.nombre_periodo = SUBSTRING_INDEX(e.cve_evento_cap, '-', -2)
    WHERE r.calificacion_final IS NOT NULL
      AND NOT EXISTS (
          SELECT 1
          FROM rel_persona_bajas b
          JOIN rel_motivo_baja m ON m.id_motivo_baja = b.motivo_baja_id
          WHERE b.id_persona = u.id_persona AND b.id_plan = origen.id_plan
            AND b.id_programa = origen.id_programa AND b.id_evento = e.id_evento
            AND b.id_grupo = g.id AND b.contabilizar = 1 AND m.tipo_baja_id IN (1, 2, 7)
      )
    GROUP BY u.id_persona, u.id_plan, eq.id_programa
), historial AS (
    SELECT r.id_persona, r.id_plan, MAX(r.ultimo_periodo) AS ultimo_periodo,
           CASE WHEN COUNT(r.aprobada) = COUNT(*)
                 AND SUM(CASE WHEN r.aprobada = 1 AND (f.creditos IS NULL OR f.creditos < 0)
                              THEN 1 ELSE 0 END) = 0
                THEN SUM(CASE WHEN r.aprobada = 1 THEN f.creditos ELSE 0 END)
           END AS creditos_aprobados
    FROM resultados_ud r
    JOIN tbl_ficha_descriptiva_programa f ON f.id_programa = r.id_programa
    GROUP BY r.id_persona, r.id_plan
), creditos_plan AS (
    SELECT id_plan, MAX(total_creditos) AS total_creditos
    FROM rel_creditos_totales_por_plan
    GROUP BY id_plan
    HAVING COUNT(DISTINCT total_creditos) = 1 AND MAX(total_creditos) > 0
)
SELECT u.matricula AS `Matrícula`,
       COALESCE(u.nombre, '-') AS `Nombre completo`,
       COALESCE(t.fijo, '-') AS `Teléfono fijo`,
       COALESCE(t.movil, '-') AS `Teléfono móvil`,
       COALESCE(CONCAT(h.ultimo_periodo DIV 100, '-', MOD(h.ultimo_periodo, 100)), '-')
           AS `Último periodo activo`,
       COALESCE(CAST(ROUND(100.0 * h.creditos_aprobados / cp.total_creditos, 2) AS CHAR), '-')
           AS `Porcentaje (%) de avance de créditos`,
       u.programa AS `Programa educativo`
FROM universo u
LEFT JOIN telefonos t ON t.id_persona = u.id_persona
LEFT JOIN historial h ON h.id_persona = u.id_persona AND h.id_plan = u.id_plan
LEFT JOIN creditos_plan cp ON cp.id_plan = u.id_plan
ORDER BY u.programa, u.matricula, u.id_plan;
