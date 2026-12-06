SET NAMES utf8mb4;
START TRANSACTION;

INSERT INTO cat_parametros_regla_inscripcion
    (clave_regla, clave_parametro, nombre, descripcion, tipo_dato, valor_default, orden)
VALUES
    ('RESTRICCIONES_ACADEMICAS_GENERALES', 'VALIDAR_COMPOSICION_CARGA_MINIMA',
     'Validar composición de la carga mínima',
     'Prioriza las obligatorias elegibles del semestre de avance y exige el mínimo si se puede completar con una carga curricular válida.',
     'BOOLEANO', '1', 27)
ON DUPLICATE KEY UPDATE nombre=VALUES(nombre), descripcion=VALUES(descripcion);

INSERT INTO tbl_textos_sistema (clave, valor, id_funcionalidad, usuario_modifico)
SELECT 'gw.inscripcion.mensaje.prioridadObligatoriasCargaMinima',
    'Da prioridad a las unidades didácticas obligatorias elegibles de tu semestre de avance al integrar la carga mínima de {0} unidades.',
    id_funcionalidad, usuario_modifico
FROM tbl_textos_sistema
WHERE clave = 'gw.alumno.inscripcion.finalizar'
ON DUPLICATE KEY UPDATE clave=VALUES(clave);

COMMIT;
