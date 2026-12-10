# Resultado Bloque 15: retiro del motor historico

Commit base: `20ab3d83` (`fix: recupera contexto curricular en modo sombra`).
Commit de retiro: `af24481a` (`retiro(motor-historico): elimina modelo de casos legado`).

## Resultado

Se retiro definitivamente del codigo el motor historico de casos academicos:
casos, diagnosticos, dictamenes, patrones, recomendaciones, bitacora y
evidencias. El Hub deja de ofrecer operaciones de alta, edicion o baja de ese
modelo. Malla, Asistente, Simulador y Asistente virtual siguen evaluando por
`EvaluacionCurricularV2Service` en modo sombra.

La trazabilidad RN 9.5 **no se retiro**. Se mantienen
`tbl_evaluacion_curricular_v2`, `_ud_v2`, `_regla_v2` y `_excepcion_v2`, sus
entidades, repositorios y `TrazabilidadEvaluacionCurricularV2ServiceImpl`.

## Cambio funcional autorizado: Hub

Con autorizacion expresa se retiro de la vista de gestor la antigua bandeja de
orientacion del Hub: ficha/caso historico, casos similares, dictamen,
patrones, bitacora, evidencias y los botones para crear, editar o eliminar
esos registros. Ya no se muestra para ningun rol. El Hub conserva la
orientacion curricular rapida basada en la evaluacion V2, sin crear tickets ni
movimientos escolares.

## Inventario y seguridad

Las consultas locales fueron exclusivamente de lectura en `information_schema`
y catalogos, sin datos personales:

| Revision | Resultado |
|---|---:|
| Tablas historicas inventariadas | 18 |
| FK entrantes externas | 0 |
| Vistas dependientes | 0 |
| Rutinas dependientes | 0 |
| Triggers dependientes | 0 |
| Configuracion exclusiva del motor historico | 0 |

El detalle se encuentra en `INVENTARIO_RETIRO_MOTOR_HISTORICO.md`.

La verificacion final con `rg` sobre Java, XML, XHTML y propiedades productivas
de `basegestor` y `gestorWeb` devolvio cero referencias a entidades, fachadas,
tablas y cargadores del motor historico. Los nombres permanecen solamente en
los scripts/documentos de retiro, como evidencia operativa.

## BD y despliegue

- `codigoFuente/bd/R102_retiro_motor_historico.sql` contiene la baja
  irreversible, **no ejecutada**. Antes de borrar exige las 18 tablas, cero FK
  externas y cero vistas/rutinas/triggers dependientes; despues verifica que
  no queden tablas historicas ni falten las cuatro tablas RN 9.5.
  La consulta de rutinas excluye `validar_retiro_motor_historico`, por lo que
  no se cuenta a si misma como dependencia. Incluye `DROP PROCEDURE IF EXISTS`
  tras la validacion y al final; si un cliente corta la ejecucion por `SIGNAL`,
  el operador debe ejecutar esa limpieza final de forma aislada antes del
  siguiente intento.
- `codigoFuente/bd/R102_rollback_motor_historico.md` describe la restauracion
  desde el respaldo verificable.
- `MANIFIESTO_DESPLIEGUE_BD.md` registra 39, 40, R101, R102 y los grupos de
  scripts requeridos desde `1d42da60`, con orden, tipo, idempotencia,
  precondicion y verificacion.
- `VerificadorEsquemaTrazabilidadCurricularV2` se ejecuta al arrancar y emite
  un WARN no bloqueante con los scripts 39/40 si falta una tabla de trazabilidad.

## Regresion

Comandos ejecutados sobre el mismo arbol de trabajo:

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Commit | Modulo | Tests | Fallas | Errores | Omitidos |
|---|---|---:|---:|---:|---:|
| `08adc999` | `basegestor` | 904 | 0 | 0 | 0 |
| `08adc999` | `gestorWeb` | 151 | 0 | 0 | 0 |

## Tabla de control

| # | Punto | Esperado | Evidencia |
|---|---|---|---|
| 15-1 | Inventario | Sin dependencias externas del motor historico | `INVENTARIO_RETIRO_MOTOR_HISTORICO.md` y consultas de lectura. |
| 15-2a | Fachadas V2 | Cero referencias a tablas/modelo historico | Fachadas reducidas a `evaluarSombra`; grep final en cero. |
| 15-2b | Componentes muertos | Compilacion y pruebas V2 intactas | 904 y 151 pruebas en verde. |
| 15-3 | R102 y rollback | Prevalidacion con `SIGNAL`, baja ordenada, no ejecutado | `R102_retiro_motor_historico.sql`, rollback y `RetiroMotorHistoricoScriptTest`. |
| 15-4 | Manifiesto | Incluye 39, 40, R101, R102 y orden de despliegue | `MANIFIESTO_DESPLIEGUE_BD.md`. |
| 15-4b | Advertencia de esquema | Nombra tabla faltante y script creador, sin bloquear | `VerificadorEsquemaTrazabilidadCurricularV2Test`. |
| 15-5 | Regresion | Suites completas sin filtros | Tabla de regresion anterior. |

Pendiente de infraestructura: aplicar 39 y 40 donde falten; despues de
desplegar y validar este codigo, tomar respaldo autorizado y ejecutar R102 en
una ventana posterior.

## Revision posterior a `08adc999` (15-R1, R3--R8)

### 15-R1. Diferencia de pruebas contra `20ab3d83`

Se ejecuto la base de comparacion en un `git worktree` independiente. El
resumen literal de Surefire fue:

| Commit | Modulo | Surefire literal |
|---|---|---|
| `20ab3d83` | basegestor | `Tests run: 903, Failures: 0, Errors: 0, Skipped: 0` |
| `20ab3d83` | gestorWeb | `Tests run: 151, Failures: 0, Errors: 0, Skipped: 0` |
| `08adc999` | basegestor | `Tests run: 904, Failures: 0, Errors: 0, Skipped: 0` |
| `08adc999` | gestorWeb | `Tests run: 151, Failures: 0, Errors: 0, Skipped: 0` |

Por clase: `AsistenteCurricularV2FacadeTest` pasa de 2 a 1 prueba porque se
retiro `respuestasDelAsistenteVirtualMantienenSingularYPluralDeUnidades`: el
método privado `describirUnidades` desaparecio con la fachada historica.
Se agregan `RetiroMotorHistoricoScriptTest` y
`VerificadorEsquemaTrazabilidadCurricularV2Test`, una prueba cada una. El
balance es `-1 +2 = +1`; no hay prueba perdida por descubrimiento. En
gestorWeb solo cambio la asercion de Hub para el retiro autorizado de la
bandeja, sin variar el total.

### 15-R3. `cat_viabilidad_tecnica`, respaldo y R102

La tabla es exclusiva del motor historico: fue creada en
`24_asistente_curricular_v2_sprint1_20260716.sql` (origen: `onileba`, commit
`467190f5ac18c45896c2ef5db681c084f23841a7`) y recibe FK solamente de
`tbl_caso_academico_operativo` y `tbl_caso_dictamen`. El grep de fuentes
productivas no encontro consumidores fuera de las migraciones historicas,
`90` y R102. Se incorporo en el inventario y `mysqldump` de `90`; R102 enumera
las 18 tablas en su encabezado.

### 15-R4. Búsqueda completa

El grep de los 18 nombres en `codigoFuente`, excluyendo `target`, deja solo
las migraciones historicas `24`--`38`, su README, `90` y R102; no hay
referencias en Java, XML, XHTML ni propiedades de runtime. La busqueda de
`des_sisi_gestor` en aplicaciones encontro solo documentación, el destino de
log y dos pruebas que crean tablas temporales; no hay una fuente productiva
adicional que consuma el modelo historico. El datasource real se resuelve por
la configuración del contenedor, fuera del repositorio.

### 15-R5. FK, orden de DROP y MySQL

Desarrollo local usa MySQL `5.7.42-0ubuntu0.18.04.1`. Tiene las cuatro tablas
de trazabilidad V2 y cero de las 18 historicas, por lo que la inspeccion de
`information_schema.key_column_usage` no devuelve FK locales. El orden R102
se deriva de las FK de 24 y 35: `tbl_caso_*` y
`tbl_caso_patron_aplicado` primero; relaciones `rel_patron_*` despues; luego
`tbl_caso_academico_operativo` y `rel_patron_caso_academico`; al final los seis
catalogos. La prevalidacion protege ambientes que aun tengan FK externas.

| Padre | Hijos historicos directos |
|---|---|
| `tbl_caso_academico_operativo` | `tbl_caso_bitacora`, `tbl_caso_diagnostico`, `tbl_caso_dictamen`, `tbl_caso_evidencia`, `tbl_caso_similar`, `tbl_caso_ud_relacionada`, `tbl_caso_patron_aplicado` |
| `rel_patron_caso_academico` | `rel_patron_accion_operativa`, `rel_patron_criterio_operativo`, `rel_patron_mensaje_contextual`, `tbl_caso_patron_aplicado` |
| `cat_tipo_caso_academico` | `rel_patron_caso_academico`, `tbl_caso_academico_operativo` |
| `cat_motivo_restriccion` | `tbl_caso_academico_operativo` |
| `cat_viabilidad_tecnica` | `tbl_caso_academico_operativo`, `tbl_caso_dictamen` |
| `cat_accion_operativa` | `rel_patron_accion_operativa`, `tbl_caso_dictamen` |
| `cat_criterio_operativo` | `rel_patron_criterio_operativo` |
| `cat_mensaje_institucional_contextual` | `rel_patron_mensaje_contextual` |

### 15-R6. Manifiesto por archivo y responsable

`MANIFIESTO_DESPLIEGUE_BD.md` ahora contiene una fila por cada archivo de BD
desde `1d42da60`, con autor de origen, prerequisito, verificacion y columnas
por ambiente. Incluye 39, 40, 90, R101, R102 y el rollback documental.

### 15-R7. Ajuste de trazabilidad posterior a `20ab3d83`

Los scripts 39 y 40 no se modificaron despues de `20ab3d83`: siguen siendo la
fuente de las cuatro tablas RN 9.5. La trazabilidad queda habilitada por omision
con `V2_TRAZABILIDAD_SOMBRA_HABILITADA=true`, pero no se intenta ninguna escritura
si el verificador detecta que falta una de las cuatro tablas. El resultado se
guarda en cache por proceso, por lo que no se consulta `DatabaseMetaData` en cada
evaluacion. Tanto el Asistente como el diagnostico E2E respetan la misma guarda.

La persistencia usa el `id_plan` del contexto curricular como identidad del
programa evaluado; no deriva el plan desde una ficha de UD. La traza conserva
ademas el `id_programa` de cada UD en `tbl_evaluacion_curricular_ud_v2`.
La ausencia de tablas, una falla de persistencia o un parametro deshabilitado no
interrumpen el modo sombra ni cambian una decision curricular.

| Prueba | Evidencia |
|---|---|
| `VerificadorEsquemaTrazabilidadCurricularV2Test#autorizaPersistenciaCuandoLasCuatroTablasExisten` | Las cuatro tablas habilitan el registro. |
| `VerificadorEsquemaTrazabilidadCurricularV2Test#noAutorizaPersistenciaCuandoFaltaUnaTablaYConservaElResultadoEnCache` | Una tabla ausente impide la escritura y la consulta se cachea. |
| `AsistenteInscripcionPrioridadesTest#trazabilidadSombraSeOmiteCuandoElEsquemaV2NoEstaDisponible` | El Asistente evalua sin llamar al servicio de persistencia cuando falta el esquema. |
| `AsistenteInscripcionPrioridadesTest#trazabilidadSombraSeRegistraCuandoElEsquemaV2EstaDisponible` | El Asistente registra solo cuando el esquema esta disponible. |

### 15-R8. Operación segura de R102

R102 indica ahora: ejecutar exclusivamente con el cliente `mysql`, nunca con
`--force`, y exigir `CREATE ROUTINE`, `DROP` y lectura de
`information_schema`. No se ejecuto R102. La evidencia del ensayo del usuario
no fue incluida en esta solicitud (solo se recibió el marcador de pegado); se
documenta la correccion conocida de autocoincidencia: se excluye la rutina
`validar_retiro_motor_historico` y se limpian sus dos rutas de salida.

### Decisión sobre scripts 39 y 40 y limpieza de Desarrollo

`39_fase0_evaluacion_curricular_v2_sombra_20261005.sql` y
`40_fase1d_trazabilidad_evaluacion_curricular_v2_20261006.sql` **no son del
motor historico**. Crean/completan la trazabilidad vigente RN 9.5 y no deben
eliminarse. El paso a paso operativo para Desarrollo esta en
`MANIFIESTO_DESPLIEGUE_BD.md`: preservar/aplicar 39 y 40, desplegar y validar
el WAR, ejecutar 90 para respaldo verificable y solo entonces ejecutar R102
en una ventana autorizada. Si Desarrollo ya reporta cero tablas historicas,
como la inspeccion local actual, no se ejecuta R102.

## Regresion de esta revision

Ejecutada antes del commit documental, en el mismo arbol:

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Commit | Modulo | Surefire literal |
|---|---|---|
| `d9b2edde` (validacion del ajuste 15-R7; previo al commit documental `f484b874`) | `basegestor` | `Tests run: 908, Failures: 0, Errors: 0, Skipped: 0` |
| `d9b2edde` (validacion del ajuste 15-R7; previo al commit documental `f484b874`) | `gestorWeb` | `Tests run: 152, Failures: 0, Errors: 0, Skipped: 0` |
| `08adc999` | `basegestor` | `Tests run: 904, Failures: 0, Errors: 0, Skipped: 0` |
| `08adc999` | `gestorWeb` | `Tests run: 151, Failures: 0, Errors: 0, Skipped: 0` |

Las cifras `908/152` corresponden exclusivamente al commit `d9b2edde` y las
cifras `904/151` exclusivamente al commit `08adc999`; no describen una misma
ejecución ni se deben combinar.
