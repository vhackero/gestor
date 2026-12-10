# Manifiesto de despliegue de BD

Base de inventario: scripts agregados o modificados desde `1d42da60`. El
responsable de origen es el autor del primer commit que versiono el archivo;
no sustituye al responsable que autorice su ejecucion. Los estados de ambiente
se dejan vacios para que Infraestructura los complete con su evidencia.

| Orden | Script | Proposito / RN | Tipo | Idempotente | Responsable de origen | Prerrequisito y verificacion posterior | Local | Dev | Pruebas | Produccion |
|---:|---|---|---|---|---|---|---|---|---|---|
| 1 | `39_fase0_evaluacion_curricular_v2_sombra_20261005.sql` | Crea trazabilidad V2 inicial, RN 9.5. | Aditivo | Si | onileba | Requiere R047-R059; verificar cabecera, UD y regla V2. |  |  |  |  |
| 2 | `40_fase1d_trazabilidad_evaluacion_curricular_v2_20261006.sql` | Completa trazabilidad V2, RN 9.5. | Aditivo | No | onileba | Requiere 39; verificar excepcion V2 y columnas agregadas. |  |  |  |  |
| 3 | `R050_28092026_parametro_tipos_baja_np.sql` | Parametros NP y bajas. | Datos | Revisar | Felipealcocers | Verificar catalogo de tipos NP. |  |  |  |  |
| 4 | `R051_01102026_columnas_historial_academico.sql` | Columnas de historial. | Aditivo | Revisar | Felipealcocers | Verificar columnas creadas. |  |  |  |  |
| 5 | `R052_01102026_textos_cabeceras_historial.sql` | Textos de historial. | Datos | Revisar | Felipealcocers | Verificar cabeceras. |  |  |  |  |
| 6 | `R060_06102026_columna_constancias_historial.sql` | Columna de constancias. | Aditivo | Revisar | Felipealcocers | Verificar columna. |  |  |  |  |
| 7 | `R061_12102026_carga_personas_externos.sql` | Carga de personas externas. | Aditivo/datos | Revisar | Felipealcocers | Verificar modulo administrativo. |  |  |  |  |
| 8 | `R062_12102026_indice_importacion_fuente.sql` | Indice de importacion. | Aditivo | Revisar | Felipealcocers | Verificar indice. |  |  |  |  |
| 9 | `R063_13102026_asignacion_plan_usuarios.sql` | Asignacion de plan. | Aditivo/datos | Revisar | Felipealcocers | Verificar asignacion. |  |  |  |  |
| 10 | `R066_13102026_validacion_roles_usuario.sql` | Validacion de roles. | Datos | Revisar | Felipealcocers | Verificar permisos. |  |  |  |  |
| 11 | `R067_14102026_registro_usuarios_moodle.sql` | Registro Moodle. | Aditivo/datos | Revisar | Felipealcocers | Verificar integracion. |  |  |  |  |
| 12 | `R068_20102026_reporteador_parametros_texto.sql` | Parametros del reporteador. | Datos | Revisar | Felipealcocers | Verificar textos. |  |  |  |  |
| 13 | `R069_20102026_reporteador_placeholder.sql` | Placeholder del reporteador. | Datos | Revisar | Felipealcocers | Verificar consulta. |  |  |  |  |
| 14 | `R070_03112026_seguimiento_baja_temporal_P1_01.sql` | Seguimiento de baja temporal. | Datos | Revisar | Felipealcocers | Verificar parametro P1.01. |  |  |  |  |
| 15 | `R071_03112026_validacion_usuario_activo_inscripcion_P1_03.sql` | Usuario activo en inscripcion. | Datos | Revisar | Felipealcocers | Verificar parametro P1.03. |  |  |  |  |
| 16 | `R072_03112026_omision_reinscripcion_P1_04.sql` | Omision de reinscripcion. | Datos | Revisar | Felipealcocers | Verificar parametro P1.04. |  |  |  |  |
| 17 | `R073_04112026_bajas_situacion_academica_P1_07.sql` | Bajas y situacion academica. | Datos | Revisar | Felipealcocers | Verificar parametro P1.07. |  |  |  |  |
| 18 | `R074_09112026_optativas_adicionales_P1_10.sql` | Optativas adicionales. | Datos | Revisar | Felipealcocers | Verificar parametro P1.10. |  |  |  |  |
| 19 | `R075_10112026_evaluacion_trazabilidad_P1_12.sql` | Evaluacion y trazabilidad. | Datos | Revisar | Felipealcocers | Verificar parametro P1.12. |  |  |  |  |
| 20 | `R076_10112026_conclusion_estudios_P1_13.sql` | Conclusion de estudios. | Datos | Revisar | Felipealcocers | Verificar parametro P1.13. |  |  |  |  |
| 21 | `R077_10112026_oportunidades_por_inscripcion_P1_14.sql` | Oportunidades por inscripcion. | Datos | Revisar | Felipealcocers | Verificar parametro P1.14. |  |  |  |  |
| 22 | `R078_11112026_activar_limite_oportunidades.sql` | Limite de oportunidades. | Datos | Revisar | Felipealcocers | Verificar regla activa. |  |  |  |  |
| 23 | `R079_11112026_parametros_avisos_adicionales_P1_16.sql` | Avisos adicionales. | Datos | Revisar | Felipealcocers | Verificar parametro P1.16. |  |  |  |  |
| 24 | `R080_13112026_parametrizacion_optativas_apartado_1.sql` | Catalogo de optativas. | Datos | Revisar | Felipealcocers | Verificar catalogo. |  |  |  |  |
| 25 | `R081_17112026_semestre_aplicacion_avance_anual_P201.sql` | Avance anual. | Datos | Revisar | Felipealcocers | Verificar P201. |  |  |  |  |
| 26 | `R082_18112026_trazabilidad_inscripcion_P205.sql` | Trazabilidad de inscripcion. | Aditivo/datos | Revisar | Felipealcocers | Verificar P205. |  |  |  |  |
| 27 | `llenado_historico_trazabilidad_inscripcion_P205.sql` | Carga historica P205. | Datos | No | Felipealcocers | Ejecutar solo con autorizacion; verificar registros. |  |  |  |  |
| 28 | `R083_cupo_optativas_P303.sql` | Cupo de optativas. | Datos | Revisar | Felipealcocers | Verificar P303. |  |  |  |  |
| 29 | `R084_limite_optativas_por_periodo_P304.sql` | Limite de optativas. | Datos | Revisar | Felipealcocers | Verificar P304. |  |  |  |  |
| 30 | `R085_prioridad_optativas_semestre_P304.sql` | Prioridad de optativas. | Datos | Revisar | Felipealcocers | Verificar P304. |  |  |  |  |
| 31 | `R086_textos_editables_inscripcion.sql` | Textos de inscripcion. | Datos | Revisar | Felipealcocers | Verificar textos. |  |  |  |  |
| 32 | `R087_composicion_carga_minima_P402.sql` | Carga minima. | Datos | Revisar | Felipealcocers | Verificar P402. |  |  |  |  |
| 33 | `R088_excepciones_carga_minima_P403.sql` | Excepciones de carga minima. | Datos | Revisar | Felipealcocers | Verificar P403. |  |  |  |  |
| 34 | `R089_aviso_carga_maxima_P404.sql` | Aviso de carga maxima. | Datos | Revisar | Felipealcocers | Verificar P404. |  |  |  |  |
| 35 | `R090_validacion_carga_integral_P405.sql` | Validacion integral. | Datos | Revisar | Felipealcocers | Verificar P405. |  |  |  |  |
| 36 | `R091_avance_parametrizado_y_ticket_P405.sql` | Avance parametrizado. | Datos | Revisar | Felipealcocers | Verificar P405. |  |  |  |  |
| 37 | `R092_consulta_optativas_y_avisos_P406.sql` | Consulta de optativas. | Datos | Revisar | Felipealcocers | Verificar P406. |  |  |  |  |
| 38 | `R093_avisos_inscripcion.sql` | Avisos de inscripcion. | Datos | Revisar | Felipealcocers | Verificar avisos. |  |  |  |  |
| 39 | `R094_edicion_preseleccion_reprobadas_P501.sql` | Preseleccion de reprobadas. | Datos | Revisar | Felipealcocers | Verificar P501. |  |  |  |  |
| 40 | `R095_baja_temporal_periodo_vigente_P612.sql` | Baja temporal vigente. | Datos | Revisar | Felipealcocers | Verificar P612. |  |  |  |  |
| 41 | `R096_regularizacion_tras_conclusion_P710.sql` | Regularizacion tras conclusion. | Datos | Revisar | Felipealcocers | Verificar P710. |  |  |  |  |
| 42 | `R097_activacion_seriacion_interbloque_P803.sql` | Seriacion interbloque. | Datos | Revisar | Felipealcocers | Verificar P803. |  |  |  |  |
| 43 | `R098_aviso_seriacion_intersemestral_P806.sql` | Aviso de seriacion. | Datos | Revisar | Felipealcocers | Verificar P806. |  |  |  |  |
| 44 | `R099_conclusion_curricular_P904.sql` | Conclusion curricular. | Datos | Revisar | Felipealcocers | Verificar P904. |  |  |  |  |
| 45 | `R100_vista_inicial_login.sql` | Vista inicial. | Datos | Revisar | Felipealcocers | Verificar inicio de sesion. |  |  |  |  |
| 46 | `R101_08122026_total_creditos_ensenanza_matematica.sql` | Total institucional de creditos. | Datos | No | onileba | **Pendiente de autorizacion: contiene UPDATE**; verificar `rel_creditos_totales_por_plan`. |  |  |  |  |
| 47 | `90_respaldo_y_validacion_retiro_motor_historico.sql` | Inventario y respaldo de 18 tablas historicas. | Lectura | Si | onileba | Ejecutar antes de R102; registrar SHA-256 del dump. |  |  |  |  |
| 48 | `R102_retiro_motor_historico.sql` | Retiro irreversible de 18 tablas historicas. | Destructivo | No | onileba | Solo tras WAR Bloque 15, respaldo autorizado y validacion; verificar 0 historicas y 4 trazas V2. |  |  |  |  |
| 49 | `R102_rollback_motor_historico.md` | Restauracion documentada de R102. | Operativo | N/A | onileba | Requiere el dump verificado. |  |  |  |  |

## Orden de despliegue y limpieza de Desarrollo

1. Aplicar, con autorizacion, los scripts aditivos y de parametros que falten en
   estricto orden del manifiesto. `39` y `40` son prerrequisito de la
   trazabilidad RN 9.5; **no son** parte del motor historico y no se eliminan.
2. Desplegar el WAR del Bloque 15 y comprobar Mapa, Asistente, Simulador,
   Asistente virtual y Hub en modo sombra.
3. Ejecutar `90_respaldo_y_validacion_retiro_motor_historico.sql` con el
   cliente `mysql`, conservar su salida y generar el `mysqldump` de las 18
   tablas. Registrar SHA-256, fecha, ambiente y responsable.
4. Con autorizacion DBA, ejecutar `R102_retiro_motor_historico.sql` solo con
   `mysql`, **sin** `--force`, y con privilegio `CREATE ROUTINE` (ademas de
   `DROP` y consulta a `information_schema`). Si aborta por `SIGNAL`, ejecutar
   de forma aislada el `DROP PROCEDURE IF EXISTS validar_retiro_motor_historico`
   indicado al final, corregir la precondicion y repetir desde el respaldo.
5. Confirmar los dos resultados finales de R102: cero tablas historicas y cero
   tablas de trazabilidad V2 faltantes. No eliminar las cuatro tablas V2.

El script R102 no borra configuracion: el inventario no identifico claves
exclusivas. La coincidencia `OMISION_REINSCRIPCION/PERMITIR_INSCRIPCION` se
conserva porque pertenece a reglas vigentes.
