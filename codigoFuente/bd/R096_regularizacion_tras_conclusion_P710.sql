SET NAMES utf8mb4;
START TRANSACTION;
INSERT INTO cat_parametros_regla_inscripcion
    (clave_regla, clave_parametro, nombre, descripcion, tipo_dato, valor_default, orden)
VALUES
    ('RESTRICCIONES_ACADEMICAS_GENERALES', 'PERMITIR_REGULARIZACION_TRAS_CONCLUSION',
     'Permitir regularización después de la conclusión de estudios',
     'Habilita la inscripción de unidades elegibles para regularizar adeudos vigentes de un plan concluido.',
     'BOOLEANO', '1', 30)
ON DUPLICATE KEY UPDATE nombre=VALUES(nombre), descripcion=VALUES(descripcion);
COMMIT;
