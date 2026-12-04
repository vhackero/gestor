# Resultado Bloque 11-E - Asistente virtual del gestor

Fecha: 2026-12-04
Base: `865c8bcf` (`fix: completa narrativa de gestor bloque 11D bis`)

## Alcance

Se completó el panel del Asistente virtual cuando la consulta ocurre en perspectiva de gestor. El cambio es de presentación y orientación; no recalcula decisiones académicas, no modifica expedientes y no realiza escrituras.

| Apartado | Resultado |
|---|---|
| Resumen técnico | Muestra situación, etapa, riesgo, UD pendientes, seriación y primera UD prioritaria con ubicación `S/B`. |
| Regla aplicada | Presenta la regla literal, la carga máxima individual y las claves bloqueadas por seriación cuando existen. |
| Paquete de evidencia | Muestra periodo académico con formato `AAAA-N`, situación, riesgo, conteo, regla y la matrícula marcada con `data-pii="matricula"`. |
| Mensaje sugerido | Conserva segunda persona porque se dirige al estudiante; cubre reinscripción sin pendientes, 1 a 3 pendientes, 4 o más, cursamiento con 4 o más y cursamiento con 0 a 3. |

## Textos finales

| Apartado | Texto o estructura aplicada |
|---|---|
| Resumen técnico | `Situación actual: {Regular \| Irregular}. Etapa o proceso: {Inscripción/reinscripción \| Cursamiento}. Riesgo estimado: {nivel}. UD pendientes: {n}. {Seriación}. {Primera UD de atención}.` |
| Seriación sin bloqueo | `No se detectan bloqueos activos por seriación.` |
| Regla aplicada | `Regla principal: Prioriza las UD pendientes ofertadas antes de completar la carga con UD disponibles. Durante la inscripción, valida este orden de prioridad, la seriación y la carga máxima de {N} UD.` |
| Evidencia | `Para documentar este caso, integra los siguientes datos del expediente: Estudiante: {matrícula}. Periodo: {AAAA-N}. Situación académica: {Regular \| Irregular}. Riesgo estimado: {nivel}. UD prioritarias: {n} y Regla aplicada: {nombre de la regla}.` |
| Reinscripción, 4 o más | `...en el próximo periodo de reinscripción tu carga se limitará a unidades didácticas de regularización.` |
| Cursamiento, 0 a 3 | Se informa que no es posible modificar la carga vigente y se orienta a preparar la siguiente reinscripción, sin afirmar una restricción de regularización. |

Las viñetas para 4 o más pendientes indican concluir UD activas, reportar incidencias y preparar la reinscripción priorizando pendientes. Para reinscripción sin pendientes, indican respetar cupo/carga máxima y priorizar obligatorias antes de optativas o adicionales.

## Riesgo estimado

No se cambió el criterio existente. El panel consume `RiesgoAcademicoDTO.nivelRiesgo` calculado por `AsistenteInscripcionServiceImpl#construirRiesgos`:

- `Alto`: cuatro o más riesgos inmediatos y de mediano plazo.
- `Medio`: dos o tres riesgos.
- `Bajo`: cero o uno.

Los riesgos provienen de reprobadas activas, seriación, rezago de optativas u obligatorias, avance de créditos, límite de intentos, baja temporal y promedio pronosticado. Por ello un expediente regular sin pendientes puede aparecer con riesgo `Medio`; se conserva el comportamiento hasta que las áreas definan otro criterio.

## Precisiones 11-D bis

- La concordancia del factor de atención usa `unidad didáctica disponible` para uno y `unidades didácticas disponibles` para cualquier otra cantidad; no muestra la forma `unidad(es)`.
- Las respuestas técnicas del gestor no usan segunda persona. La única excepción es `Mensaje sugerido`, porque su destinatario es el estudiante.
- El texto literal del Historial que contiene `ingresa al Asistente...` permanece como excepción aprobada en 11-D bis.

## Pruebas

| Prueba | Resultado acreditado |
|---|---|
| `AsistenteVirtualGestorBloque11ETest#resumenTecnicoYReglaAplicadaUsanLosLiteralesDeLaMatriz` | Resumen técnico, etapa, riesgo, primera UD `S3/B1`, carga máxima y seriación. |
| `AsistenteVirtualGestorBloque11ETest#paqueteDeEvidenciaConservaPeriodoRealYMarcaMatriculaComoPii` | Periodo `2027-1`, estructura de evidencia y atributo `data-pii`. |
| `AsistenteVirtualGestorBloque11ETest#mensajeSugeridoCubreLosCincoCasosConConcordanciaYLimite` | Casos A-E, cifras 1, 3 y 5, límites 6 y 8, sin `(es)`. |
| `AsistenteVirtualGestorBloque11ETest#elPanelGestorMantieneBotonesTecnicosYLaSegundaPersonaSoloEnMensajeSugerido` | Cuatro acciones del gestor y excepción de segunda persona limitada al mensaje del estudiante. |
| `VistaGestorBloque11DBisTest` | Regresión de literales del bloque 11-D bis, Mapa, Historial, acceso y perspectiva. |

Ejecución:

| Módulo | Comando | Resultado |
|---|---|---|
| `gestorWeb` | `mvn -q test` | 96 pruebas, 0 fallas, 0 errores, 0 omitidas. |
| `basegestor` | `mvn -q test` | 860 pruebas, 0 fallas, 0 errores, 0 omitidas. |

## Archivos modificados

- `codigoFuente/gestorWeb/src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/TablaCurricularAsistidaBean.java`
- `codigoFuente/gestorWeb/WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml`
- `codigoFuente/gestorWeb/src/test/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/AsistenteVirtualGestorBloque11ETest.java`

No se realizó despliegue. La validación visual corresponde al usuario después de compilar y desplegar el artefacto.
