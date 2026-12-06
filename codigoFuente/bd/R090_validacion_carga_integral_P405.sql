SET NAMES utf8mb4;
START TRANSACTION;
INSERT INTO cat_parametros_regla_inscripcion
    (clave_regla, clave_parametro, nombre, descripcion, tipo_dato, valor_default, orden)
VALUES
    ('RESTRICCIONES_ACADEMICAS_GENERALES', 'VALIDAR_CARGA_INTEGRAL',
     'Validar carga académica integral', 'Aplica la prioridad de regularización, la Regla 6.4 y el avance anual en los niveles configurados de Inscripción.',
     'BOOLEANO', '1', 29)
ON DUPLICATE KEY UPDATE nombre=VALUES(nombre), descripcion=VALUES(descripcion);

INSERT INTO tbl_textos_sistema (clave, valor, id_funcionalidad, usuario_modifico)
SELECT textos.clave, textos.valor, ref.id_funcionalidad, ref.usuario_modifico
FROM (
    SELECT 'gw.inscripcion.cargaIntegral.rezagoSevero' AS clave,
           'Por adeudos vigentes, la Regla 6.4 limita tu carga a unidades elegibles de regularización.' AS valor
    UNION ALL SELECT 'gw.inscripcion.cargaIntegral.prioridad',
           'Antes de completar tu carga con otras unidades, incluye la unidad pendiente de regularización: {0}.'
) textos
JOIN tbl_textos_sistema ref ON ref.clave='gw.alumno.inscripcion.finalizar'
ON DUPLICATE KEY UPDATE clave=VALUES(clave);
COMMIT;
