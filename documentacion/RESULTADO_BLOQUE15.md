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

| Modulo | Tests | Fallas | Errores | Omitidos |
|---|---:|---:|---:|---:|
| `basegestor` | 904 | 0 | 0 | 0 |
| `gestorWeb` | 151 | 0 | 0 | 0 |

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
