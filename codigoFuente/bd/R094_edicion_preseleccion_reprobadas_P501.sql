SET NAMES utf8mb4;
START TRANSACTION;

INSERT INTO cat_parametros_regla_inscripcion
    (clave_regla, clave_parametro, nombre, descripcion, tipo_dato, valor_default, orden)
VALUES
    ('CARGA_ESTUDIANTE_IRREGULAR', 'BLOQUEAR_REPROBADAS_PREMARCADAS',
     'Bloquear el desmarcado de las UD reprobadas premarcadas',
     'Control general para todos los planes. Desactivado permite editar la preselección por reprobación.',
     'BOOLEANO', '0', 13)
ON DUPLICATE KEY UPDATE valor_default = cat_parametros_regla_inscripcion.valor_default;

UPDATE cat_parametros_regla_inscripcion
SET nombre = 'Preseleccionar obligatorias reprobadas',
    descripcion = 'Marca las obligatorias reprobadas elegibles hasta el máximo de carga irregular.'
WHERE clave_regla = 'CARGA_ESTUDIANTE_IRREGULAR' AND clave_parametro = 'MARCAR_REPROBADAS_OBLIGATORIAS';

UPDATE cat_parametros_regla_inscripcion
SET nombre = 'Preseleccionar optativas reprobadas',
    descripcion = 'Marca las optativas reprobadas elegibles dentro del mismo máximo de carga irregular.'
WHERE clave_regla = 'CARGA_ESTUDIANTE_IRREGULAR' AND clave_parametro = 'MARCAR_REPROBADAS_OPTATIVAS';

INSERT INTO tbl_textos_sistema (clave, valor, id_funcionalidad, usuario_modifico)
SELECT 'gw.inscripcion.reprobadas.prioridadAlDesmarcar',
       'Da prioridad a las unidades reprobadas que puedes cursar en este periodo. Revisa tu selección antes de confirmar.',
       referencia.id_funcionalidad, referencia.usuario_modifico
FROM tbl_textos_sistema referencia
WHERE referencia.clave = 'gw.alumno.inscripcion.finalizar'
ON DUPLICATE KEY UPDATE valor = tbl_textos_sistema.valor;

COMMIT;
