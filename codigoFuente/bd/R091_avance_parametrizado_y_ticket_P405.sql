SET NAMES utf8mb4;

ALTER TABLE tbl_inscripciones ADD COLUMN IF NOT EXISTS ticket_glpi VARCHAR(20) NULL;

CREATE TABLE IF NOT EXISTS rel_impedimento_avance_inscripcion (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    id_plan INT NOT NULL,
    id_persona INT NULL,
    id_programa INT NULL,
    id_proceso INT NULL,
    causa ENUM('MEDIDA_ADMINISTRATIVA','RESTRICCION_PLAN','GRUPO_NO_ABIERTO','GRUPO_CANCELADO') NOT NULL,
    referencia VARCHAR(150) NOT NULL,
    autoridad VARCHAR(150) NOT NULL,
    alcance VARCHAR(250) NOT NULL,
    fecha_inicio DATE NULL,
    fecha_fin DATE NULL,
    condicion_fin VARCHAR(250) NULL,
    activo TINYINT NOT NULL DEFAULT 1,
    INDEX idx_impedimento_avance (id_plan,id_persona,id_proceso,activo),
    CONSTRAINT chk_alcance_impedimento_avance CHECK (
        (causa='MEDIDA_ADMINISTRATIVA' AND id_persona IS NOT NULL)
        OR causa='RESTRICCION_PLAN'
        OR (causa IN ('GRUPO_NO_ABIERTO','GRUPO_CANCELADO') AND id_programa IS NOT NULL AND id_proceso IS NOT NULL)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE rel_impedimento_avance_inscripcion ADD COLUMN IF NOT EXISTS condicion_fin VARCHAR(250) NULL;

INSERT INTO tbl_textos_sistema (clave, valor, id_funcionalidad, usuario_modifico)
SELECT textos.clave,textos.valor,ref.id_funcionalidad,ref.usuario_modifico
FROM (
    SELECT 'gw.inscripcion.avance.detallado' AS clave, 'El Control de Avance Anual restringe una o más unidades. Revisa los requisitos y las unidades pendientes.' AS valor
    UNION ALL SELECT 'gw.inscripcion.avance.pendiente', 'Para confirmar el avance, incluye primero la unidad pendiente elegible: {0}.'
    UNION ALL SELECT 'gw.inscripcion.manual.extraordinaria', 'Solicitud extraordinaria'
    UNION ALL SELECT 'gw.inscripcion.manual.ticket', 'Número de ticket GLPi'
    UNION ALL SELECT 'gw.inscripcion.manual.ticket.invalido', 'Indica un número de ticket GLPi válido para la solicitud extraordinaria.'
) textos JOIN tbl_textos_sistema ref ON ref.clave='gw.alumno.inscripcion.finalizar'
ON DUPLICATE KEY UPDATE clave=VALUES(clave);
