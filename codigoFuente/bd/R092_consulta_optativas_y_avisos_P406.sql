SET NAMES utf8mb4;

INSERT INTO tbl_textos_sistema (clave,valor,id_funcionalidad,usuario_modifico)
SELECT t.clave,t.valor,ref.id_funcionalidad,ref.usuario_modifico
FROM (
    SELECT 'gw.inscripcion.optativas.historial' AS clave, 'Historial de optativas' AS valor
    UNION ALL SELECT 'gw.inscripcion.optativas.ud', 'Unidad didáctica'
    UNION ALL SELECT 'gw.inscripcion.optativas.periodo', 'Periodo'
    UNION ALL SELECT 'gw.inscripcion.optativas.caracter', 'Carácter'
    UNION ALL SELECT 'gw.inscripcion.optativas.resultado', 'Resultado'
    UNION ALL SELECT 'gw.inscripcion.optativas.caracter.requerida', 'Curricular requerida'
    UNION ALL SELECT 'gw.inscripcion.optativas.caracter.adicional', 'Adicional'
    UNION ALL SELECT 'gw.inscripcion.optativas.caracter.sinClasificar', 'Sin clasificación registrada'
    UNION ALL SELECT 'gw.inscripcion.optativas.resultado.acreditada', 'Acreditada'
    UNION ALL SELECT 'gw.inscripcion.optativas.resultado.reprobada', 'Reprobada'
    UNION ALL SELECT 'gw.inscripcion.optativas.resultado.baja', 'Baja registrada'
    UNION ALL SELECT 'gw.inscripcion.optativas.resultado.pendiente', 'Sin resultado registrado'
    UNION ALL SELECT 'gw.inscripcion.optativas.resultado.conciliar', 'Resultado por conciliar'
    UNION ALL SELECT 'gw.inscripcion.optativas.adeudo', 'Adeudo de origen'
    UNION ALL SELECT 'gw.inscripcion.optativas.inscripcionAnterior', 'Inscripción anterior'
    UNION ALL SELECT 'gw.inscripcion.optativas.oportunidades', 'Oportunidades acumuladas'
    UNION ALL SELECT 'gw.inscripcion.optativas.disponibles', 'Oportunidades disponibles'
    UNION ALL SELECT 'gw.inscripcion.optativas.sinAdeudoVigente', 'Sin adeudo vigente'
    UNION ALL SELECT 'gw.inscripcion.optativas.sustituciones', 'Sustituciones'
    UNION ALL SELECT 'gw.inscripcion.oferta.avisoEstudiante', 'Tu carga máxima es de {0} UD. La oferta se ajustó a tu trayectoria y a las reglas del periodo.'
    UNION ALL SELECT 'gw.inscripcion.cargaConfirmada.ordinaria', 'Carga confirmada de {0} UD.'
    UNION ALL SELECT 'gw.inscripcion.cargaConfirmada.reducida', 'Se confirmó una carga reducida de {0} UD.'
    UNION ALL SELECT 'gw.inscripcion.cargaConfirmada.CIERRE_DEL_PLAN', 'Se confirmó una carga de {0} UD por cierre del plan.'
    UNION ALL SELECT 'gw.inscripcion.cargaConfirmada.OFERTA_ELEGIBLE_INSUFICIENTE', 'Se confirmó una carga de {0} UD por oferta elegible insuficiente.'
    UNION ALL SELECT 'gw.inscripcion.cargaConfirmada.RECURSAMIENTO_UNICA_OBLIGATORIA', 'Se confirmó una carga de {0} UD por recursamiento de la única obligatoria elegible.'
    UNION ALL SELECT 'gw.inscripcion.cargaConfirmada.REQUERIMIENTO_OPTATIVAS_CUBIERTO', 'Se confirmó una carga de {0} UD con el requerimiento curricular de optativas cubierto.'
    UNION ALL SELECT 'gw.inscripcion.oferta.avanceDetalle', 'Avance anual, unidad {0}: {1}.'
    UNION ALL SELECT 'gw.inscripcion.oferta.avance.REQUIERE_REVISION', 'mapa, historial o periodo por conciliar'
    UNION ALL SELECT 'gw.inscripcion.oferta.avance.IMPEDIMENTO_INSTITUCIONAL_O_VIGENCIA_POR_CONFIRMAR', 'impedimento institucional o vigencia por confirmar'
    UNION ALL SELECT 'gw.inscripcion.oferta.avance.REQUISITOS_DE_LA_UD', 'requisitos o seriación de la unidad pendientes'
    UNION ALL SELECT 'gw.inscripcion.oferta.avance.REZAGO_SEVERO', 'restricción de la Regla 6.4'
    UNION ALL SELECT 'gw.inscripcion.oferta.avance.PRIORIDADES_EXCEDEN_CARGA_MAXIMA', 'las pendientes prioritarias exceden la carga permitida junto con la unidad'
) t JOIN tbl_textos_sistema ref ON ref.clave='gw.alumno.inscripcion.finalizar'
ON DUPLICATE KEY UPDATE clave=VALUES(clave);
