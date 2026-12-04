# Resultado Bloque 11-C

**Fecha:** 2026-12-03
**Modo:** lectura y modo sombra; sin despliegue ni cambios de datos.

## 11-C.0 Oferta de referencia

El diagnóstico individual de 11-B.3 queda **pospuesto**. La base actual no tiene el periodo `2027-1` cargado y las consultas autorizadas para los identificadores internos `942` y `100` no devolvieron filas. No se ejecutó ni se sustituyó por otra persona; se repetirá con el respaldo completo.

| Texto/regla anterior | Archivo | Cambio | Prueba | Estado |
|---|---|---|---|---|
| Semestre inmediato y pendientes de la misma paridad | `AsistenteInscripcionServiceImpl.java:2800` | La oferta publicada del periodo objetivo pasa completa, salvo UD acreditadas o inscritas en curso. Se eliminó la paridad. V2 conserva la decisión por UD. | `AsistenteInscripcionPrioridadesTest#ofertaDeProyeccionIncluyeTodaLaOfertaNoAcreditadaNiEnCursoSinFiltrarPorParidad` | Conforme |
| Sin referencia RN 6.9 en el filtro | `AsistenteInscripcionServiceImpl.java:2835` | `SemestreReferenciaV2ServiceImpl` calcula la referencia del periodo objetivo y solo ordena la lista por cercanía curricular; no excluye UD. | `#ofertaDeReferenciaConSemestreCincoLlegaAunqueLaReferenciaSeaCinco` | Conforme |
| Paridad podía ocultar una UD ofertada | `AsistenteInscripcionServiceImpl.java:2824` | Una UD de semestre par y otra de impar del mismo proceso llegan al motor. Una UD de 5.º también llega aunque el acceso de 5.º deba bloquearla. | `#ofertaDeReferenciaMantieneSemestresParEImparDelMismoProceso`; `#ofertaDeReferenciaConAccesoQuintoPendienteEntregaLaUdAlMotorParaQueLaBloquee` | Conforme |

El origen del criterio retirado fue una inferencia histórica en el propio servicio; no se localizó respaldo en las RN.

## 11-C.1 Acceso a Estudiantes

| Perfil técnico | Regla aplicada |
|---|---|
| Administrador | `ROLE_ADMIN` o permiso `ADMIN`: puede abrir la búsqueda y ejecutar las acciones. |
| Gestor académico/personal sin administración | La vista muestra acceso denegado y el bean rechaza búsqueda y apertura de expediente, incluso por URL directa. |

La vista usa `hasPermission(null, 'ADMIN')` y `ExpedienteAcademicoBean#puedeConsultarEstudiantes` repite la protección del lado servidor. Los perfiles institucionales se determinan por los roles Spring y el catálogo de permisos de la sesión.

## 11-C.2 a 11-C.4 Perspectiva y vistas del gestor

| Elemento | Archivo | Resultado |
|---|---|---|
| Historial académico | `ConstanciasBean` | Para gestor: “Aquí se consulta el registro histórico de las unidades didácticas cursadas por el estudiante, así como sus calificaciones y créditos obtenidos.” El enlace conserva el nombre del Asistente y la nota habla del próximo proceso del estudiante. |
| Mapa, panel de detalle | `MallaCurricularAlumnoBean`, `mallaCurricularAlumno.xhtml` | Acreditada, recursando, no acreditada y seriación usan tercera persona cuando `vistaGestor=true`; el impacto se rotula “Impacto en el avance”. La perspectiva no cambia decisiones ni datos. |
| Acceso al Asistente desde Mapa | `MallaCurricularAlumnoBean#getLlamadoAsistente` | Para gestor siempre muestra “Abrir Asistente de inscripción y orientación educativa”, sin cambio de evaluación. |
| Nombre de programa | `HistorialAcademicoRepo.java:40` | La consulta evita duplicar “en” si el nombre del plan ya empieza con esa preposición y recorta espacios. |
| Promedio | `constanciasAdmin.xhtml:171` y `constancias.xhtml:174` | Se conserva `f:convertNumber pattern="#0.00"`; la presentación tiene punto y dos decimales. |

No se localizaron otros textos literales `Licenciatura en en` en código. El origen era la concatenación SQL fija `nivel + ' en ' + plan`; la corrección aplica para los seis PE2024 y cualquier plan cuyo nombre inicie con “en”.

## Pruebas y regresión

| Módulo | Comando | Resultado |
|---|---|---|
| Servicio de oferta | `mvn -q -Dtest=AsistenteInscripcionPrioridadesTest test` | 20 pruebas, 0 fallos, 0 errores, 0 omitidas. |
| Basegestor completo | `mvn -q test` | 860 pruebas, 0 fallos, 0 errores, 0 omitidas. |
| GestorWeb completo | `mvn -q test` | 84 pruebas, 0 fallos, 0 errores, 0 omitidas. |

## Pendiente de validación visual

- Con el respaldo que incluya `2027-1`, ejecutar el diagnóstico de 11-B.3 solo con el identificador interno autorizado, sin datos personales en el reporte.
- Verificar en QA el acceso con una cuenta de gestor y una de administrador, y la variante de textos del Historial y del Mapa.
