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

INSERT INTO tbl_textos_sistema (clave, valor, id_funcionalidad, usuario_modifico)
SELECT textos.clave, textos.valor, referencia.id_funcionalidad, referencia.usuario_modifico
FROM (
    SELECT 'gw.inscripcion.oferta.regularizacionEstudiante' AS clave,
           'Por tus adeudos vigentes, en este periodo solo puedes inscribir unidades para regularizarte.' AS valor
    UNION ALL
    SELECT 'gw.inscripcion.cargaConfirmada.estudiante.CIERRE_DEL_PLAN',
           'Se confirmó una carga de {0} UD porque son las que te faltan para concluir tu plan.'
    UNION ALL
    SELECT 'gw.inscripcion.cargaConfirmada.estudiante.OFERTA_ELEGIBLE_INSUFICIENTE',
           'Se confirmó una carga de {0} UD porque no había más unidades elegibles.'
    UNION ALL
    SELECT 'gw.inscripcion.cargaConfirmada.estudiante.RECURSAMIENTO_UNICA_OBLIGATORIA',
           'Se confirmó una carga de {0} UD porque es la única unidad obligatoria que puedes recursar.'
    UNION ALL
    SELECT 'gw.inscripcion.cargaConfirmada.estudiante.REQUERIMIENTO_OPTATIVAS_CUBIERTO',
           'Se confirmó una carga de {0} UD porque ya cubriste las optativas requeridas.'
) textos
JOIN tbl_textos_sistema referencia ON referencia.clave = 'gw.alumno.inscripcion.finalizar'
ON DUPLICATE KEY UPDATE valor = tbl_textos_sistema.valor;
