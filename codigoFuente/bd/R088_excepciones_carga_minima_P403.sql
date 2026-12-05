SET NAMES utf8mb4;
START TRANSACTION;

INSERT INTO cat_parametros_regla_inscripcion
    (clave_regla, clave_parametro, nombre, descripcion, tipo_dato, valor_default, orden)
VALUES
    ('RESTRICCIONES_ACADEMICAS_GENERALES', 'REGISTRAR_EXCEPCIONES_CARGA_MINIMA',
     'Registrar excepciones de carga mínima',
     'Identifica el cierre del plan y registra el motivo y la oferta elegible al confirmar una carga menor al mínimo.',
     'BOOLEANO', '1', 28)
ON DUPLICATE KEY UPDATE nombre=VALUES(nombre), descripcion=VALUES(descripcion);

COMMIT;
