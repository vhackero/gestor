ALTER TABLE tbl_inscripciones
    ADD COLUMN IF NOT EXISTS interbloque_pendiente TINYINT(1) NOT NULL DEFAULT 0;

INSERT INTO cat_parametros_sistema (clave, valor, usuario_modifico)
SELECT 'ACTIVAR_SERIACION_INTERBLOQUE_AL_CERRAR_ACTA', '1', 2
WHERE NOT EXISTS (
    SELECT 1 FROM cat_parametros_sistema
    WHERE clave = 'ACTIVAR_SERIACION_INTERBLOQUE_AL_CERRAR_ACTA'
);
