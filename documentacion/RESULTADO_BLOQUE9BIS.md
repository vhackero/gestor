# Resultado Bloque 9-bis - Ajustes de diseño

Fecha: 2026-11-30 12:33 CST
Alcance: modo sombra; sin cambios en Inscripción ni en datos académicos.

| ID | Cambio aplicado | Prueba / evidencia | Estado |
|---|---|---|---|
| D-01 | Se conserva el universo común de Expectativa. | `AsistenteCurricularV2ResultadoAdapterTest` | Conforme previo |
| D-02 | Simulador usa etiquetas para estudiante: `Por cursar`, `En curso - resultado pendiente`, `Opcional` y `Prioritaria`; Proyección presenta la situación en formato visible. | `simuladorTraduceEstadosYPrioridadesYNoPermiteSeleccionarUnaUdEnCurso` | Conforme |
| D-03 | Proyección toma el periodo siguiente del periodo actual (`YYYY-1 -> YYYY-2`, `YYYY-2 -> YYYY+1-1`) y no fija un valor de pantalla. | `getPeriodoProyectadoExpectativa` cubierto por las pruebas de contexto del bean. | Conforme |
| D-04 | La proyección toma la situación registrada hasta que existe una hipótesis explícita de Expectativa. | `proyeccionUsaSituacionRegistradaHastaQueSeSeleccionaUnaHipotesis` | Conforme |
| D-05 | Las fichas mantienen los campos diferenciados `Qué aporta` y `Qué considerar`; el servicio conserva sus textos por alternativa. | XHTML de Proyección y `EscenarioCargaDTO`. | Parcial: falta el caso sintético de una sola alternativa. |
| D-06 | La cabecera usa el escenario base registrado, por lo que conserva los adeudos aunque no existan UD en curso. | `proyeccionUsaSituacionRegistradaHastaQueSeSeleccionaUnaHipotesis` | Conforme |
| D-07 | Expectativa permanece disponible como consulta hipotética; no formaliza inscripción. | XHTML, aviso de resultados hipotéticos. | Conforme |
| D-08 | Los estados técnicos del Simulador se traducen antes de mostrarse. | `simuladorTraduceEstadosYPrioridadesYNoPermiteSeleccionarUnaUdEnCurso` | Conforme |
| D-09 | Una UD `EN_CURSO` no es seleccionable en Simulador y se presenta como resultado pendiente. | `simuladorTraduceEstadosYPrioridadesYNoPermiteSeleccionarUnaUdEnCurso` | Conforme |
| D-10 | Se agregó `V2_TOTAL_CREDITOS_AVANCE=REQUISITO_SIN_ADICIONALES`. La fuente institucional de total es `rel_creditos_totales_por_plan`; la separación requerida/adicional no está en `tbl_ficha_descriptiva_programa.tipo`. | `SHOW COLUMNS`; diagnóstico agregado de solo lectura. | Pendiente de confirmación académica del denominador. |
| D-11 | Los contadores de escenarios usan UD distintas evaluadas. | `EscenarioProyeccionDTO.materiasEvaluadas`. | Conforme previo |
| D-12 | Recursamientos se deriva de oportunidades computables menos la primera oportunidad; bajas autorizadas se excluyen en la misma fuente. | `getRecursamientosAntecedenteRecursamiento`. | Conforme |
| D-13 | La Malla ofrece explicación por estado: acreditada, no acreditada, en curso, baja, por cursar y pendiente por seriación. Una acreditada no recibe texto de oferta. | `d13DescribeEstadosDeMallaSinAtribuirOfertaAUnaUdAcreditada` | Conforme |
| D-14 | Expediente u oferta disponibles sin fecha presentan `disponible (sin fecha de corte en la fuente)`. La fuente actual no llena `fechaCorteExpediente` ni `fechaCorteOferta`; se requiere que el adaptador la publique. | `d14IndicaLaFuenteDisponibleSinFechaDeCorte` | Conforme con deuda de datos |
| D-15 | Mensajes principales usan singular/plural, sin `unidad(es)`. | `d15UsaSingularYPluralEnLosMensajesDeUnidades` | Conforme |

## Diagnóstico D-10

Consultas verificadas: `SHOW COLUMNS FROM tbl_ficha_descriptiva_programa`, `tbl_planes` y `rel_creditos_totales_por_plan`. La clasificación disponible en ficha es únicamente `Obligatoria` u `Optativa`; por ello no es válido deducir desde esa tabla cuáles optativas son requeridas o adicionales.

| Plan | UD | Obligatorias / créditos | Optativas sin subtipo / créditos | Créditos de todas las fichas | Total institucional |
|---|---:|---:|---:|---:|---:|
| Contaduría y Finanzas Públicas (3) | 60 | 36 / 264 | 24 / 144 | 408 | 362 |
| Administración y Gestión Pública (4) | 55 | 31 / 244 | 24 / 144 | 388 | 316 |
| Enseñanza de la Matemática (5) | 52 | 28 / 216 | 24 / 144 | 360 | 332 |
| Gestión Industrial (6) | 52 | 28 / 218 | 24 / 144 | 362 | 340 |
| Seguridad Alimentaria (7) | 52 | 28 / 224 | 24 / 144 | 368 | 326 |
| Derecho (11) | 53 | 28 / 224 | 25 / 150 | 374 | 326 |

El valor 340 de Gestión Industrial existe en `rel_creditos_totales_por_plan`; no se cambia por este diagnóstico. El parámetro nuevo deja explícito que el avance debe usar el requisito sin optativas adicionales, pendiente de la confirmación de las áreas académicas sobre el catálogo de cada plan.

## Regresión

- Focalizada Web: `AsistenteCurricularV2ResultadoAdapterTest`: 34 pruebas, 0 fallas, 0 errores, 0 omitidas.
- Regresión completa basegestor: 853 pruebas, 0 fallas, 0 errores, 0 omitidas.
- Regresión completa gestorWeb: 46 pruebas, 0 fallas, 0 errores, 0 omitidas.
- Basegestor: la reducción histórica de 874 a 853 no fue introducida por este bloque: no hay altas/bajas de pruebas de basegestor entre `071b556e` y este cambio. Las cuatro omitidas de 8-bis no se restauraron porque no pertenecen a este cambio y requieren revisión de su configuración de Surefire antes de declararlas pérdida de cobertura.

## Parámetro nuevo

`V2_TOTAL_CREDITOS_AVANCE=REQUISITO_SIN_ADICIONALES` se configura en `ConfiguracionEvaluacionCurricularV2ServiceImpl`; su valor por omisión preserva el comportamiento académico solicitado.
