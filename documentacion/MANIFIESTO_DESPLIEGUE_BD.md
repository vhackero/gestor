# Manifiesto de despliegue de BD

Base de inventario: scripts agregados o modificados desde `1d42da60`. Los
estados por ambiente se dejan vacios para que Infraestructura los complete con
la evidencia de cada despliegue. No sustituye las precondiciones propias de
cada script.

| Orden | Script | Proposito / RN | Tipo | Idempotente | Prerrequisito | Verificacion posterior | Local | Dev | Pruebas | Produccion |
|---:|---|---|---|---|---|---|---|---|---|---|
| 1 | `39_fase0_evaluacion_curricular_v2_sombra_20261005.sql` | Crea la cabecera y detalle inicial de trazabilidad V2, RN 9.5. | Aditivo | Si, valida existencia antes de crear. | Ejecutar antes del WAR V2. | Existen `tbl_evaluacion_curricular_v2` y detalle inicial. |  |  |  |  |
| 2 | `40_fase1d_trazabilidad_evaluacion_curricular_v2_20261006.sql` | Completa reglas y excepciones de trazabilidad RN 9.5. | Aditivo | **No** (`ADD COLUMN` y `CREATE TABLE` sin `IF NOT EXISTS`). | 39 aplicada y respaldo previo. | Existen tablas `_regla_v2` y `_excepcion_v2` y sus columnas. |  |  |  |  |
| 3 | `R050_28092026_parametro_tipos_baja_np.sql`, `R051_01102026_columnas_historial_academico.sql`, `R052_01102026_textos_cabeceras_historial.sql`, `R060_06102026_columna_constancias_historial.sql` | Parametros de NP/bajas e historial academico. | Aditivo / datos | Revisar cada script. | Respaldar catalogos afectados. | Consulta del catalogo o columna creada por cada R. |  |  |  |  |
| 4 | `R061_12102026_carga_personas_externos.sql` a `R069_20102026_reporteador_placeholder.sql` | Importacion, seguridad administrativa y reporteador. | Aditivo / datos | Revisar cada script. | Aplicar en el orden numerico. | Prueba funcional del modulo afectado. |  |  |  |  |
| 5 | `R070_03112026_seguimiento_baja_temporal_P1_01.sql` a `R080_13112026_parametrizacion_optativas_apartado_1.sql` | Parametros de trayectoria, bajas, oportunidades, avisos y optativas del Motor V2. | Aditivo / datos | Revisar cada script. | 39 y 40 disponibles; catalogos de plan cargados. | Consulta de parametros y evaluacion sombra. |  |  |  |  |
| 6 | `R081_17112026_semestre_aplicacion_avance_anual_P201.sql` a `R099_conclusion_curricular_P904.sql` | Parametros de avance, carga, excepciones, seriacion y conclusion. | Aditivo / datos | Revisar cada script. | Aplicar en orden numerico. | Consulta de parametros por plan y pruebas de evaluacion. |  |  |  |  |
| 7 | `R100_vista_inicial_login.sql` | Configuracion de vista inicial. | Datos | Revisar script. | Validar roles y menu. | Inicio de sesion con rol de prueba. |  |  |  |  |
| 8 | `R101_08122026_total_creditos_ensenanza_matematica.sql` | Corrige total institucional de creditos de Ensenanza de la Matematica. | Datos | No. | **Pendiente de autorizacion: ejecuta UPDATE de datos.** | `rel_creditos_totales_por_plan` contiene el total autorizado. |  |  |  |  |
| 9 | `90_respaldo_y_validacion_retiro_motor_historico.sql` | Inventario y preparacion del respaldo del motor historico. | Lectura | Si. | Ventana controlada; no es destructivo. | Evidencia de inventario y SHA-256 del `mysqldump`. |  |  |  |  |
| 10 | `R102_retiro_motor_historico.sql` | Retira 18 tablas exclusivas del motor historico. | Destructivo | No; la prevalidacion exige el inventario completo. | Solo despues de desplegar el codigo del Bloque 15, validarlo y respaldar. | Cero tablas historicas; cuatro tablas RN 9.5 presentes. |  |  |  |  |

## Orden de despliegue recomendado

1. Aplicar scripts aditivos y de parametros autorizados.
2. Desplegar el WAR compatible con los scripts aplicados.
3. Ejecutar validacion funcional de Mapa, Asistente, Simulador, Asistente virtual y Hub en modo sombra.
4. En una ventana posterior, tomar respaldo verificable con `90_...`, registrar SHA-256 y ejecutar `R102` con autorizacion DBA.

`R102` no borra configuracion porque el inventario no encontro claves exclusivas del motor historico. La coincidencia `OMISION_REINSCRIPCION/PERMITIR_INSCRIPCION` se conserva: pertenece a reglas vigentes.
