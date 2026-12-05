SET NAMES utf8mb4;

INSERT INTO tbl_textos_sistema (clave, valor, id_funcionalidad, usuario_modifico)
SELECT textos.clave, textos.valor, referencia.id_funcionalidad, referencia.usuario_modifico
FROM (
    SELECT 'gw.inscripcion.cargaMaxima.aviso' AS clave, 'Tu carga máxima es de {0} unidades didácticas. La oferta elegible de este periodo queda por debajo del máximo. Motivo: {1}.' AS valor
    UNION ALL SELECT 'gw.inscripcion.cargaMaxima.oferta', 'oferta insuficiente para tu trayectoria'
    UNION ALL SELECT 'gw.inscripcion.cargaMaxima.seriacion', 'seriación pendiente'
    UNION ALL SELECT 'gw.inscripcion.cargaMaxima.avance', 'control de avance anual'
    UNION ALL SELECT 'gw.inscripcion.cargaMaxima.regularizacion', 'restricciones por regularización de adeudos'
    UNION ALL SELECT 'gw.inscripcion.cargaMaxima.cupo', 'cupo de optativas agotado o sin configurar'
    UNION ALL SELECT 'gw.inscripcion.cargaMaxima.optativas', 'requisitos curriculares y de regularización de optativas'
    UNION ALL SELECT 'gw.inscripcion.cargaMaxima.oportunidades', 'oportunidades de inscripción agotadas'
    UNION ALL SELECT 'gw.inscripcion.cargaMaxima.requisitos', 'prerrequisitos de avance o de tramo final'
    UNION ALL SELECT 'gw.inscripcion.cargaMaxima.limitesOpcionales', 'límites de optativas o electivas'
    UNION ALL SELECT 'gw.inscripcion.cargaMaxima.prioridadOptativas', 'prioridad de optativas del semestre de referencia'
) textos
JOIN tbl_textos_sistema referencia ON referencia.clave='gw.alumno.inscripcion.finalizar'
ON DUPLICATE KEY UPDATE clave=VALUES(clave);
