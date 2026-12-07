SET NAMES utf8mb4;

INSERT INTO cat_parametros_sistema (clave, valor, usuario_modifico)
VALUES ('VISTA_INICIAL_LOGIN', '/tablero', 2)
ON DUPLICATE KEY UPDATE valor = cat_parametros_sistema.valor;
