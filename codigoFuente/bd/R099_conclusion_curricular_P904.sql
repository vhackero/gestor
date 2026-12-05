SET NAMES utf8mb4;
START TRANSACTION;
UPDATE cat_reglas_inscripcion
SET descripcion = 'Impide nuevas inscripciones cuando se acreditan las unidades obligatorias y las optativas requeridas y se cubren los créditos del plan. El bloqueo puede desactivarse por plan sin omitir las demás validaciones.'
WHERE clave = 'VALIDAR_CONCLUSION_ESTUDIOS'
  AND descripcion <> 'Impide nuevas inscripciones cuando se acreditan las unidades obligatorias y las optativas requeridas y se cubren los créditos del plan. El bloqueo puede desactivarse por plan sin omitir las demás validaciones.';
COMMIT;
