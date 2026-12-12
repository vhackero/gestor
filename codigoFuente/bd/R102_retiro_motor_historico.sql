-- R102 - Retiro definitivo e IRREVERSIBLE del motor historico de casos academicos.
--
-- NO EJECUTAR SIN VENTANA AUTORIZADA.
-- Ejecucion: usar exclusivamente el cliente `mysql`, sin la opcion `--force`.
-- El operador requiere, como minimo, privilegio CREATE ROUTINE para la
-- prevalidacion temporal, ademas de DROP sobre estas tablas y SELECT sobre
-- information_schema. No ejecutar desde herramientas que oculten SIGNAL.
-- Prerrequisitos obligatorios:
--   1. El codigo sin referencias al motor historico debe estar desplegado y estable.
--   2. Debe existir un mysqldump consistente de estas 18 tablas, con SHA-256,
--      fecha, ambiente y responsable registrados conforme a 90_respaldo_....sql.
--   3. Debe existir autorizacion expresa de DBA/responsable de la base.
-- Rollback: restaurar el respaldo verificado; ver R102_rollback_motor_historico.md.
--
-- Inventario exacto de 18 tablas historicas a retirar:
-- cat_accion_operativa, cat_criterio_operativo,
-- cat_mensaje_institucional_contextual, cat_motivo_restriccion,
-- cat_tipo_caso_academico, cat_viabilidad_tecnica,
-- rel_patron_accion_operativa, rel_patron_caso_academico,
-- rel_patron_criterio_operativo, rel_patron_mensaje_contextual,
-- tbl_caso_academico_operativo, tbl_caso_bitacora,
-- tbl_caso_diagnostico, tbl_caso_dictamen, tbl_caso_evidencia,
-- tbl_caso_patron_aplicado, tbl_caso_similar y tbl_caso_ud_relacionada.
--
-- Este script NO toca la trazabilidad RN 9.5:
-- tbl_evaluacion_curricular_v2, tbl_evaluacion_curricular_ud_v2,
-- tbl_evaluacion_curricular_regla_v2 ni tbl_evaluacion_curricular_excepcion_v2.

DELIMITER $$

DROP PROCEDURE IF EXISTS validar_retiro_motor_historico$$
CREATE PROCEDURE validar_retiro_motor_historico()
BEGIN
    DECLARE tablas_esperadas INT DEFAULT 18;
    DECLARE tablas_encontradas INT DEFAULT 0;
    DECLARE referencias_externas INT DEFAULT 0;
    DECLARE objetos_dependientes INT DEFAULT 0;

    SELECT COUNT(*) INTO tablas_encontradas
      FROM information_schema.tables
     WHERE table_schema = DATABASE()
       AND table_name IN (
         'cat_accion_operativa', 'cat_criterio_operativo',
         'cat_mensaje_institucional_contextual', 'cat_motivo_restriccion',
         'cat_tipo_caso_academico', 'cat_viabilidad_tecnica',
         'rel_patron_accion_operativa', 'rel_patron_caso_academico',
         'rel_patron_criterio_operativo', 'rel_patron_mensaje_contextual',
         'tbl_caso_academico_operativo', 'tbl_caso_bitacora',
         'tbl_caso_diagnostico', 'tbl_caso_dictamen', 'tbl_caso_evidencia',
         'tbl_caso_patron_aplicado', 'tbl_caso_similar', 'tbl_caso_ud_relacionada'
       );
    IF tablas_encontradas <> tablas_esperadas THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'R102 abortado: falta una tabla historica o el inventario no coincide.';
    END IF;

    SELECT COUNT(*) INTO referencias_externas
      FROM information_schema.key_column_usage
     WHERE referenced_table_schema = DATABASE()
       AND referenced_table_name IN (
         'cat_accion_operativa', 'cat_criterio_operativo',
         'cat_mensaje_institucional_contextual', 'cat_motivo_restriccion',
         'cat_tipo_caso_academico', 'cat_viabilidad_tecnica',
         'rel_patron_accion_operativa', 'rel_patron_caso_academico',
         'rel_patron_criterio_operativo', 'rel_patron_mensaje_contextual',
         'tbl_caso_academico_operativo', 'tbl_caso_bitacora',
         'tbl_caso_diagnostico', 'tbl_caso_dictamen', 'tbl_caso_evidencia',
         'tbl_caso_patron_aplicado', 'tbl_caso_similar', 'tbl_caso_ud_relacionada'
       )
       AND table_name NOT IN (
         'cat_accion_operativa', 'cat_criterio_operativo',
         'cat_mensaje_institucional_contextual', 'cat_motivo_restriccion',
         'cat_tipo_caso_academico', 'cat_viabilidad_tecnica',
         'rel_patron_accion_operativa', 'rel_patron_caso_academico',
         'rel_patron_criterio_operativo', 'rel_patron_mensaje_contextual',
         'tbl_caso_academico_operativo', 'tbl_caso_bitacora',
         'tbl_caso_diagnostico', 'tbl_caso_dictamen', 'tbl_caso_evidencia',
         'tbl_caso_patron_aplicado', 'tbl_caso_similar', 'tbl_caso_ud_relacionada'
       );
    IF referencias_externas > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'R102 abortado: existen FK externas hacia tablas historicas.';
    END IF;

    SELECT COUNT(*) INTO objetos_dependientes
      FROM information_schema.views
     WHERE table_schema = DATABASE()
       AND LOWER(view_definition) REGEXP 'tbl_caso_|rel_patron_|cat_tipo_caso_academico|cat_motivo_restriccion|cat_criterio_operativo|cat_accion_operativa|cat_mensaje_institucional_contextual|cat_viabilidad_tecnica';
    SELECT objetos_dependientes + COUNT(*) INTO objetos_dependientes
      FROM information_schema.routines
     WHERE routine_schema = DATABASE()
       AND routine_name <> 'validar_retiro_motor_historico'
       AND LOWER(routine_definition) REGEXP 'tbl_caso_|rel_patron_|cat_tipo_caso_academico|cat_motivo_restriccion|cat_criterio_operativo|cat_accion_operativa|cat_mensaje_institucional_contextual|cat_viabilidad_tecnica';
    SELECT objetos_dependientes + COUNT(*) INTO objetos_dependientes
      FROM information_schema.triggers
     WHERE trigger_schema = DATABASE()
       AND LOWER(action_statement) REGEXP 'tbl_caso_|rel_patron_|cat_tipo_caso_academico|cat_motivo_restriccion|cat_criterio_operativo|cat_accion_operativa|cat_mensaje_institucional_contextual|cat_viabilidad_tecnica';
    IF objetos_dependientes > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'R102 abortado: una vista, rutina o trigger depende del motor historico.';
    END IF;
END$$
DELIMITER ;

CALL validar_retiro_motor_historico();
DROP PROCEDURE IF EXISTS validar_retiro_motor_historico;

-- Dependientes primero. IF EXISTS evita una segunda falla operativa, pero la
-- prevalidacion anterior exige que el inventario completo exista al iniciar.
DROP TABLE IF EXISTS tbl_caso_bitacora;
DROP TABLE IF EXISTS tbl_caso_diagnostico;
DROP TABLE IF EXISTS tbl_caso_dictamen;
DROP TABLE IF EXISTS tbl_caso_evidencia;
DROP TABLE IF EXISTS tbl_caso_patron_aplicado;
DROP TABLE IF EXISTS tbl_caso_similar;
DROP TABLE IF EXISTS tbl_caso_ud_relacionada;
DROP TABLE IF EXISTS rel_patron_accion_operativa;
DROP TABLE IF EXISTS rel_patron_criterio_operativo;
DROP TABLE IF EXISTS rel_patron_mensaje_contextual;
DROP TABLE IF EXISTS tbl_caso_academico_operativo;
DROP TABLE IF EXISTS rel_patron_caso_academico;
DROP TABLE IF EXISTS cat_accion_operativa;
DROP TABLE IF EXISTS cat_criterio_operativo;
DROP TABLE IF EXISTS cat_mensaje_institucional_contextual;
DROP TABLE IF EXISTS cat_motivo_restriccion;
DROP TABLE IF EXISTS cat_tipo_caso_academico;
DROP TABLE IF EXISTS cat_viabilidad_tecnica;

-- No se elimina configuracion: el inventario no identifico claves exclusivas.
-- Verificacion posterior: ambos resultados esperados son cero.
SELECT COUNT(*) AS tablas_historicas_restantes
  FROM information_schema.tables
 WHERE table_schema = DATABASE()
   AND table_name IN (
     'cat_accion_operativa', 'cat_criterio_operativo',
     'cat_mensaje_institucional_contextual', 'cat_motivo_restriccion',
     'cat_tipo_caso_academico', 'cat_viabilidad_tecnica',
     'rel_patron_accion_operativa', 'rel_patron_caso_academico',
     'rel_patron_criterio_operativo', 'rel_patron_mensaje_contextual',
     'tbl_caso_academico_operativo', 'tbl_caso_bitacora',
     'tbl_caso_diagnostico', 'tbl_caso_dictamen', 'tbl_caso_evidencia',
     'tbl_caso_patron_aplicado', 'tbl_caso_similar', 'tbl_caso_ud_relacionada'
   );

SELECT COUNT(*) AS trazabilidad_v2_faltante
  FROM (
    SELECT 'tbl_evaluacion_curricular_v2' AS tabla UNION ALL
    SELECT 'tbl_evaluacion_curricular_ud_v2' UNION ALL
    SELECT 'tbl_evaluacion_curricular_regla_v2' UNION ALL
    SELECT 'tbl_evaluacion_curricular_excepcion_v2'
  ) requeridas
  LEFT JOIN information_schema.tables t
    ON t.table_schema = DATABASE() AND t.table_name = requeridas.tabla
 WHERE t.table_name IS NULL;

-- Limpieza defensiva para una reejecucion posterior a un aborto de la
-- prevalidacion. Si el cliente interrumpe por SIGNAL, ejecutar esta sentencia
-- de forma aislada antes de volver a lanzar R102.
DROP PROCEDURE IF EXISTS validar_retiro_motor_historico;
