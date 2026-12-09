# Resultado Bloque 14 - verificacion QA 2026-12-09

## Decision vigente: semestre de referencia

`V2_SEMESTRE_A_INSCRIBIR` usa ahora `REFERENCIA_6_9` por omision. La alternativa
`MENOR_SEMESTRE_OBLIGATORIAS_PENDIENTES_OFERTADAS` se conserva solo como configuracion.
La traza se nombra **Semestre de referencia**. Las obligatorias ofertadas de un semestre
anterior sin inscripcion se proponen despues de los adeudos reprobados, con prioridad de
regularizacion; la interpretacion queda sujeta a confirmacion de las areas.

## Anexo 14-0 - identificacion del build y contraste con HEAD

Las cuatro vistas curriculares incluyen el atributo no visible `data-build` y un comentario
HTML homonimo: Historial, Mapa, Asistente y Hub. El valor se obtiene de los metadatos del
manifiesto del WAR y admite su inyeccion por el script de empaquetado mediante
`gestor.build.commit` y `gestor.build.date`.

| Elemento | Ruta | Evidencia |
|---|---|---|
| Mapa | `mallaCurricularAlumno.xhtml` | `data-build` y comentario del bean de la malla |
| Asistente | `tablaCurricularAsistida.xhtml` | `data-build` y comentario del bean del asistente |
| Historial | `constancias.xhtml` | `data-build` y comentario del bean de historial |
| Hub | `HubTrayectoriaEstudiante.xhtml` | `data-build` y comentario del bean de expediente |

Pruebas directas de la decision: `AsistenteInscripcionPrioridadesTest#bloque14ParametroUsaReferenciaRn69PorDefectoYConservaAlternativa` y `AsistenteInscripcionPrioridadesTest#bloque14PreseleccionaObligatoriaAnteriorNuncaInscritaDespuesDeAdeudo`.

Los identificadores QA se consumieron exclusivamente como variables de entorno de la sesion;
no se incluyen en este reporte ni en codigo o pruebas.

## Anexo 14-1 - sesion, identidad y navegacion

`TrayectoriaAcademicaContextoBean#validarUsuarioAutenticado` invalida el objetivo curricular
de una consulta de estudiante cuando cambia la persona autenticada. Mapa, Historial y
Asistente lo invocan antes de resolver la persona objetivo. La cuenta de acceso ya no se usa
como nombre: si no se dispone de nombre institucional se muestra `Nombre no disponible`.

El cierre de sesion existente se realiza en
`HttpLogoutSuccessHandler#onLogoutSuccess`, que invalida la `HttpSession`.

Prueba: `TrayectoriaAcademicaContextoBeanBloque11DTest#bloque14CambioDeUsuarioLimpiaElObjetivoDeSesionAnterior`.

## Anexo 14-2 - Simulador y preseleccion

La etiqueta de la Validacion del Simulador expresa ahora `Créditos seleccionados`; se retiró
la unidad inexistente `horas/semana`. El total ya se obtiene de `getFilasValidacion()`, que
filtra la selección actual, por lo que no usa la oferta completa.

La preseleccion operativa usa la misma propuesta de `AsistenteInscripcionServiceImpl`:
adeudos, obligatorias anteriores nunca inscritas y después obligatorias del semestre de
referencia. Las unidades bloqueadas o condicionadas no forman parte de la propuesta.

Prueba de ruta XHTML: `PreseleccionPeriodoInscripcionBloque13Test#bloque14ValidacionNombraLosCreditosYNoHorasSemana`.

## Anexo 14-3 - situacion academica y datos coherentes

Los créditos totales ya proceden de `rel_creditos_totales_por_plan` a través de
`CreditosTotalesPlanDTO`; el Mapa prioriza ese valor institucional sobre cualquier suma de
la malla. Se conserva el acumulado aun si supera ese total, sin recalcular denominadores.

La advertencia de fuentes parciales se redujo a una sola frase funcional:
`Parte de esta información está en actualización.` El subtítulo de la ficha se normalizó a
`Periodos de baja temporal autorizados.`

Prueba: `AsistenteCurricularV2ResultadoAdapterTest` valida la nota única de información
parcial. La fuente de créditos se valida por `MallaCurricularAlumnoBean#resolverCreditosPlanTotal`.

## Regresión ejecutada

Se ejecutaron, sin filtros:

```bash
cd codigoFuente/basegestor && mvn -q clean test
cd codigoFuente/gestorWeb && mvn -q clean test
```

Ambas ejecuciones se detuvieron antes del resumen de Surefire por el proveedor TestNG al
descubrir clases JUnit heredadas: en `basegestor`, `NotificacionServiceImplTest` y
`CierreActaTest`; en `gestorWeb`, `ContratoAtributosV2PantallasTest`,
`EstudianteSigieMapperTest`, `DispersionCargaDescargaTest` y `gestorweb.Test`.
El error común es `could not create/run JUnit test suite: cannot retrieve JUnit method`.
Las pruebas focalizadas del Bloque 14 sí concluyeron correctamente:
`AsistenteInscripcionPrioridadesTest`, `TrayectoriaAcademicaContextoBeanBloque11DTest`,
`PreseleccionPeriodoInscripcionBloque13Test` y `AsistenteCurricularV2ResultadoAdapterTest`.
