SET NAMES utf8mb4;

INSERT INTO tbl_textos_sistema (clave, valor, id_funcionalidad, usuario_modifico)
SELECT textos.clave, textos.valor, referencia.id_funcionalidad, referencia.usuario_modifico
FROM (
    SELECT 'gw.inscripcion.semestreReferencia.etiqueta' AS clave,
           'Semestre de referencia:' AS valor
    UNION ALL
    SELECT 'gw.inscripcion.prioridad.obligatoriasAnteriores',
           'Antes de finalizar, incluye las unidades didácticas obligatorias pendientes de semestres anteriores: {0}.'
    UNION ALL
    SELECT 'gw.inscripcion.prioridad.optativasPendientesBaja',
           'Antes de elegir una optativa nueva, incluye las optativas requeridas pendientes por baja autorizada: {0}.'
    UNION ALL
    SELECT 'gw.inscripcion.optativas.otroSemestreNoElegible',
           'Esta optativa de otro semestre no está disponible para tu situación académica y el avance de tus optativas requeridas.'
    UNION ALL
    SELECT 'gw.inscripcion.oferta.pendientesSinOferta',
           'Estas unidades didácticas pendientes no se ofertan en este periodo: {0}.'
    UNION ALL
    SELECT 'gw.inscripcion.oferta.pendientesSinCupo',
           'Estas unidades didácticas pendientes se ofertan, pero no tienen cupo disponible: {0}.'
    UNION ALL
    SELECT 'gw.inscripcion.oferta.pendientesRestringidas',
           'Estas unidades didácticas pendientes se ofertan, pero no cumplen las condiciones de inscripción de este periodo: {0}.'
    UNION ALL
    SELECT 'gw.inscripcion.optativas.espaciosRequeridosOcupados',
           'Tus {0} espacios de optativas requeridas ya están ocupados. Puedes regularizar una optativa pendiente conforme a las reglas de inscripción.'
    UNION ALL
    SELECT 'gw.inscripcion.resultadosPendientes.bloqueo',
           'No puedes finalizar tu inscripción hasta que Control Escolar revise la calificación de estas unidades con acta cerrada: {0}.'
    UNION ALL
    SELECT 'gw.inscripcion.optativas.cadenaPorRevisar',
           'Estas optativas ya aparecen acreditadas y tienen una inscripción posterior vinculada: {0}. Control Escolar debe revisar los vínculos y la clasificación de la optativa.'
) textos
JOIN tbl_textos_sistema referencia ON referencia.clave = 'gw.alumno.inscripcion.finalizar'
WHERE NOT EXISTS (SELECT 1 FROM tbl_textos_sistema existente WHERE existente.clave = textos.clave);
