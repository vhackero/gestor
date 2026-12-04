# Resultado Bloque 11-B - Validacion de seleccion y Simulador

Fecha: 2026-12-03  
Base: `feature/ajustes_adicionales_motor_v2_20261130`  
Modo: sombra; sin escrituras ni datos personales en este reporte.

## Alcance implementado

| Observacion | Texto anterior o comportamiento | Archivo | Cambio aplicado | Prueba | Estado |
|---|---|---|---|---|---|
| REV2 Obs. 2, componente 2 | `Escenario academico valido.` | `SimuladorCurricularV2ServiceImpl.java` | `Escenario académico válido.`; el encabezado de la validacion usa el mismo texto. | `SimuladorCurricularV2ServiceTest#f12A1B01RegularRespetaMaximoOchoDelResultadoV2`; `TablaCurricularAsistidaBloque10ETest#resultadoValidoYConRestriccionUsanEncabezadosDistintos` | Conforme |
| REV2 Obs. 2, componente 3 | Mensaje redundante sobre que la seleccion se define en el Simulador. | `tablaCurricularAsistida.xhtml` | Se retiro el recuadro redundante. | `TablaCurricularAsistidaBloque11BTest#vistaNoConservaTextoRetiradoYCondicionaNotasImportantes` | Conforme |
| REV2 Obs. 2, regla principal | Texto heredado, con limite fijo o resumen interno. | `TablaCurricularAsistidaBean.java` | Explica prioridad, seriacion y la carga maxima individual de 6 u 8 UD; cuando hay bloqueo muestra las claves. | `TablaCurricularAsistidaBloque11BTest#validacionUsaTextoComunLimiteIndividualYNotasSoloConOptativaAdicional` | Conforme |
| REV2 Obs. 2, estatus | Podia exponerse `NO_INSCRITA`. | `TablaCurricularAsistidaBean.java` | La vista usa el catalogo visible existente: `No inscrita` / `Por cursar`, nunca el codigo. | `TablaCurricularAsistidaBloque10ETest#textosDeVistaNoExponenMensajesInternosNiNotaTecnicaDelPlan` | Conforme |
| REV2 Obs. 2, notas importantes | Se mostraban aun sin optativa adicional u opcional. | `tablaCurricularAsistida.xhtml`; `TablaCurricularAsistidaBean.java` | El bloque se muestra solo si la seleccion contiene una optativa adicional u opcional. | `TablaCurricularAsistidaBloque11BTest#validacionUsaTextoComunLimiteIndividualYNotasSoloConOptativaAdicional` | Conforme |
| REV2 Obs. 3, UD pendiente sin oferta | Podia aparecer en la tabla seleccionable. | `TablaCurricularAsistidaBean.java`; `tablaCurricularAsistida.xhtml` | La tabla solo lista UD ofertadas. La UD pendiente sin oferta se conserva en el Motor y en UD prioritarias, con `Sin oferta en AAAA-N`; el Simulador agrega un unico aviso sin claves. | `TablaCurricularAsistidaBloque11BTest#tablaDelSimuladorExcluyePendienteSinOfertaPeroConservaQuintoOfertadoBloqueado` | Conforme |
| REV2 Obs. 3, UD de quinto ofertada | Riesgo de omision silenciosa en el filtro de presentacion. | `TablaCurricularAsistidaBean.java` | Una UD de quinto ofertada se conserva en la tabla, incluso si V2 la clasifica bloqueada. El filtro no elimina UD ofertadas por estar bloqueadas. | `TablaCurricularAsistidaBloque11BTest#tablaDelSimuladorExcluyePendienteSinOfertaPeroConservaQuintoOfertadoBloqueado` | Conforme |

## Regla de oferta de la tabla

La tabla del Simulador ahora presenta exclusivamente UD con oferta en el periodo objetivo. No cambia la evaluacion V2:

- Una reprobada sin oferta sigue siendo `PRIORITARIA` con motivo `SIN_OFERTA` y sigue contando para el umbral de RN 6.4.
- No se vuelve seleccionable y no aparece en la tabla del Simulador.
- Sigue visible en UD prioritarias, con la marca `Sin oferta en AAAA-N`.
- Una UD ofertada de quinto aparece. Si no procede el acceso, conserva su fila como bloqueada con el motivo visible; no se elimina por el filtro.

## Diagnostico de quinto semestre del caso QA

No fue posible ejecutar el diagnostico individual solicitado porque la variable de entorno `B11_ID_PERSONA_CASO_QA` no esta definida en esta ejecucion. No se uso matricula ni se consultaron datos personales.

La ruta productiva evaluada es:

1. `AsistenteInscripcionServiceImpl#obtenerOfertaReferenciaSiguientePeriodo` solicita a `InscripcionService` el primer proceso posterior de la misma convocatoria.
2. `InscripcionRepository#obtenerMateriasPorSiguientePeriodoInscripcion` obtiene las UD publicadas en `rel_proceso_inscipcion_planesyprogramas` para ese proceso.
3. `AsistenteInscripcionServiceImpl#filtrarOfertaReferenciaSiguientePeriodo` conserva el semestre inmediato y pendientes de la misma paridad, excluyendo acreditadas y UD de la carga vigente.
4. `TablaCurricularAsistidaBean#filtrarUnidadesSimulador` conserva toda UD ofertada pertinente, incluida una de quinto bloqueada, y excluye solo las no ofertadas de la tabla.

La causa individual se clasifica asi al ejecutar con el identificador interno autorizado:

| Hallazgo | Clasificacion |
|---|---|
| No existe proceso posterior 2027-1 para el plan/convocatoria | Dato |
| Existe proceso, pero no hay filas de quinto en `rel_proceso_inscipcion_planesyprogramas` | Dato |
| La UD de quinto esta ofertada y V2 devuelve impedimento de acceso | Regla; debe aparecer Bloqueada con su motivo |
| La UD de quinto esta ofertada, pertinente y no llega a la tabla | Defecto del filtro; cubierto por la prueba sintetica |

Consulta de solo lectura para ejecutar una vez definido el identificador interno. Sustituir `:id_persona` mediante parametro de la herramienta SQL, sin imprimir datos personales:

```sql
SELECT
    p.id_plan,
    pi.nombre_periodo,
    fd.identificador_final AS clave_ud,
    padre.nombre AS semestre,
    hijo.nombre AS bloque,
    COUNT(DISTINCT rpip.id_proceso_inscripcion) AS procesos_ofertantes
FROM tbl_persona_aspirante pa
JOIN tbl_periodos_inscripcion pi ON pi.nombre_periodo = '2027-1'
JOIN tbl_procesos_inscripcion proceso
  ON proceso.fecha_inicio >= pi.fecha_inicio
 AND proceso.fecha_inicio <= pi.fecha_finalizacion
JOIN rel_proceso_inscipcion_planesyprogramas rpip
  ON rpip.id_proceso_inscripcion = proceso.proceso_inscripcion_id
JOIN tbl_planes p ON p.id_plan = rpip.id_plan
JOIN tbl_ficha_descriptiva_programa fd
  ON fd.id_plan = p.id_plan AND fd.id_programa = rpip.id_programa
JOIN tbl_malla_curricular hijo ON hijo.id = fd.id_eje_capacitacion
JOIN tbl_malla_curricular padre ON padre.id = hijo.id_padre
WHERE pa.id_persona = :id_persona
  AND p.id_plan = pa.id_plan
  AND padre.nombre REGEXP '(^| )5($| )'
GROUP BY p.id_plan, pi.nombre_periodo, fd.identificador_final, padre.nombre, hijo.nombre
ORDER BY fd.identificador_final, hijo.nombre;
```

La consulta anterior se complementa con la salida por UD del Motor V2 en modo sombra para reportar estado, decision y motivo. No se infiere acceso a quinto desde la oferta.

## Pruebas ejecutadas

| Modulo | Comando | Resultado |
|---|---|---|
| `basegestor` | `mvn -q test` | 857 pruebas; 0 fallas; 0 errores; 0 omitidas |
| `gestorWeb` focalizada | `mvn -q -Dtest=TablaCurricularAsistidaBloque11BTest,TablaCurricularAsistidaBloque11ATest,TablaCurricularAsistidaBloque10ETest test` | 11 pruebas; 0 fallas; 0 errores; 0 omitidas |

Pendiente antes de cerrar visualmente: ejecutar el diagnostico individual al proporcionar `B11_ID_PERSONA_CASO_QA`, recompilar y desplegar el WAR, y capturar las tres vistas solicitadas para la ventana 2027-1.
