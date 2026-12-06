SET NAMES utf8mb4;

INSERT INTO tbl_textos_sistema (clave, valor, id_funcionalidad, usuario_modifico)
SELECT 'gw.inscripcion.bajaTemporal.periodoVigente',
       'No puedes inscribirte en el periodo {0} porque está cubierto por una baja temporal. Podrás reinscribirte en la ventana de retorno que corresponda.',
       referencia.id_funcionalidad, referencia.usuario_modifico
FROM tbl_textos_sistema referencia
WHERE referencia.clave = 'gw.alumno.inscripcion.finalizar'
ON DUPLICATE KEY UPDATE valor = tbl_textos_sistema.valor;
