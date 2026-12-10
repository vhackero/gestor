# Inventario de retiro del motor historico

Fecha de inventario: 2026-12-09. Alcance: retiro definitivo de la antigua
clasificacion operativa de casos. No incluye la trazabilidad RN 9.5 del Motor
Curricular V2.

## Inventario de componentes

| Componente | Tipo | Modulo | Vivo antes del retiro | Invocado desde | Lee/escribe | Accion aplicada |
|---|---|---|---|---|---|---|
| `TblCaso*V2`, `Cat*OperativaV2`, `RelPatron*V2` | Entidades JPA | basegestor | Si, por la fachada historica | Hub y fachadas historicas | Lectura y escritura | Eliminadas. |
| Repositorios de casos, patrones, catalogos, bitacora y evidencia | DAO | basegestor | Si | Servicios historicos | Lectura y escritura | Eliminados. |
| Clasificador, diagnostico, recomendador, validador, casos similares y base de conocimiento | Servicios | basegestor | Si | `AsistenteCurricularV2FacadeImpl` y Hub | Lectura y escritura | Eliminados. |
| `ExpedienteCurricularV2Facade` y mapper historico | Fachada / utilidad | basegestor | Si | Malla y Asistente, de forma residual | Lectura | Eliminados. |
| DTO de ficha, caso, dictamen, patron, bitacora, evidencia y panel | DTO | basegestor | Si | Fachada y Hub | N/A | Eliminados. |
| Fragmento de bandeja, casos, dictamenes, bitacora y evidencia | XHTML / JSF | gestorWeb | Si | `HubTrayectoriaEstudiante.xhtml` | Escritura mediante acciones del bean | Eliminado. |
| Metodos del Hub para alta, edicion y baja de casos/evidencias | Bean JSF | gestorWeb | Si | `ExpedienteAlumnoBean` | Lectura y escritura | Eliminados. |
| `AsistenteCurricularV2FacadeImpl` | Fachada V2 | basegestor | Si | Malla y Asistente | Lectura historica | Reducida a `evaluarSombra`, que usa el adaptador y evaluador V2 reales. |
| `persistence.xml` | Persistencia | basegestor | Si | Arranque JPA | N/A | Clases historicas eliminadas; trazabilidad V2 conservada. |
| Pruebas del asistente historico | Pruebas | basegestor / gestorWeb | Si | Surefire | N/A | Eliminadas o reescritas para evaluar salidas V2 vigentes. |

## Objetos de BD locales consultados en modo lectura

| Revision | Resultado | Accion |
|---|---:|---|
| Tablas historicas inventariadas | 18 | Incluidas en R102. |
| FK entrantes desde tablas no historicas | 0 | R102 aborta si cambia. |
| Vistas que las referencian | 0 | R102 aborta si cambia. |
| Rutinas que las referencian | 0 | R102 aborta si cambia. |
| Triggers que las referencian | 0 | R102 aborta si cambia. |
| Filas exclusivas en `cat_reglas_inscripcion` | 0 | No se elimina configuracion. |
| Filas exclusivas en `cat_parametros_regla_inscripcion` | 0 | Se conserva `OMISION_REINSCRIPCION/PERMITIR_INSCRIPCION`: es vigente. |
| Filas exclusivas en `cat_parametros_sistema` | 0 | Sin accion. |

No se encontraron usos vivos fuera del asistente/hub historico, usos en el
proceso de Inscripcion, ni dependencias del Motor V2 real sobre las tablas
historicas.

## Tablas historicas incluidas en R102

`cat_accion_operativa`, `cat_criterio_operativo`,
`cat_mensaje_institucional_contextual`, `cat_motivo_restriccion`,
`cat_tipo_caso_academico`, `cat_viabilidad_tecnica`,
`rel_patron_accion_operativa`, `rel_patron_caso_academico`,
`rel_patron_criterio_operativo`, `rel_patron_mensaje_contextual`,
`tbl_caso_academico_operativo`, `tbl_caso_bitacora`,
`tbl_caso_diagnostico`, `tbl_caso_dictamen`, `tbl_caso_evidencia`,
`tbl_caso_patron_aplicado`, `tbl_caso_similar` y `tbl_caso_ud_relacionada`.

## Trazabilidad que permanece

Se conservan `tbl_evaluacion_curricular_v2`,
`tbl_evaluacion_curricular_ud_v2`, `tbl_evaluacion_curricular_regla_v2` y
`tbl_evaluacion_curricular_excepcion_v2`, sus entidades, repositorios y
`TrazabilidadEvaluacionCurricularV2ServiceImpl`. El verificador de inicio solo
advierte cuando falte ese esquema; la evaluacion en modo sombra no se bloquea.
