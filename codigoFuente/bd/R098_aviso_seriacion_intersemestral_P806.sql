SET NAMES utf8mb4;

INSERT INTO tbl_textos_sistema (clave, valor, id_funcionalidad, usuario_modifico)
SELECT 'gw.inscripcion.seriacion.intersemestral.restriccion',
       'Por seriación intersemestral, se ocultaron unidades didácticas que requieren acreditar primero su unidad antecedente del semestre anterior.',
       referencia.id_funcionalidad, referencia.usuario_modifico
FROM tbl_textos_sistema referencia
WHERE referencia.clave = 'gw.alumno.inscripcion.finalizar'
ON DUPLICATE KEY UPDATE valor = tbl_textos_sistema.valor;
