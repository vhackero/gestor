SET NAMES utf8mb4;

INSERT INTO tbl_textos_sistema (clave, valor, id_funcionalidad, usuario_modifico)
SELECT textos.clave, textos.valor, referencia.id_funcionalidad, referencia.usuario_modifico
FROM (
    SELECT 'gw.inscripcion.oferta.avisoEstudiante' AS clave,
           'Revisa las unidades disponibles para tu inscripción.' AS valor
    UNION ALL
    SELECT 'gw.inscripcion.cargaConfirmada.conInterbloque',
           'Se confirmaron {0} UD. Pendientes del bloque 2 hasta acreditar su antecedente ({1}).'
    UNION ALL
    SELECT 'gw.inscripcion.seriacion.interbloque.pendiente',
           'Tu inscripción a esta unidad se confirmará cuando apruebes la anterior.'
) textos
JOIN tbl_textos_sistema referencia ON referencia.clave = 'gw.alumno.inscripcion.finalizar'
ON DUPLICATE KEY UPDATE valor = VALUES(valor);
