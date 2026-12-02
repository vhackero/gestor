# Resultado Bloque 10-B - Situación académica

**Fecha:** 2026-12-02  
**Rama:** `feature/ajustes_adicionales_motor_v2_20261130`  
**Commit de implementación inicial:** `5b152f61` (`fix: atiende observaciones bloque 10-B`).  
**Commit de cierre de accesibilidad:** `63a527cf` (`fix: completa accesibilidad del mapa bloque 10-B`).  
**Alcance:** presentación, accesibilidad y bitácora del Asistente curricular. No se modifican reglas académicas, Inscripción ni datos institucionales; se conserva el modo sombra.

## Ajustes realizados

| Observación | Texto o comportamiento anterior | Archivo | Cambio aplicado | Prueba | Estado |
|---|---|---|---|---|---|
| 10-B.0 | La tarjeta del Mapa tenía el indicador redundante `malla-ver-mas`. | `mallaCurricularAlumno.xhtml` | Se retiró de la vista, CSS y JavaScript. El clic, Enter y espacio sobre la tarjeta de UD del diagrama o una fila de la vista de lista seleccionan la unidad y enfocan el panel contextual. Ambos tienen el nombre accesible `Ver detalle de {clave} - {nombre}`. | `TablaCurricularAsistidaBloque10BTest#retiraElIndicadorDuplicadoDeLaMallaYConservaAccesoPorTeclado` | Conforme en código |
| 10-B.1 | Se mostraba `Estudiante regular` o una alerta genérica sin el término solicitado. | `tablaCurricularAsistida.xhtml`, `TablaCurricularAsistidaBean.java` | Situación académica muestra `Tu situación académica es regular.` o `Tu situación académica es irregular.`. Los factores de atención usan la misma terminología. | `TablaCurricularAsistidaBloque10BTest#retiraLaTrazaTecnicaDeLaVistaYConservaElDiagnosticoPorPeriodo` | Conforme en código |
| 10-B.2 | La versión de reglas, fuentes y agregados de adeudos eran visibles al inicio y al pie de las pestañas. `Ver fundamento` abría un tooltip de códigos de RN. | `tablaCurricularAsistida.xhtml`, `TablaCurricularAsistidaBean.java` | Se retiraron esas líneas de todas las pestañas del Asistente. La evaluación deja una sola entrada INFO con identificador interno, fecha, versión, estados/cortes de fuentes y los tres agregados. Se mantienen los atributos `data-v2-*`. | `TablaCurricularAsistidaBloque10BTest#retiraLaTrazaTecnicaDeLaVistaYConservaElDiagnosticoPorPeriodo`; `TablaCurricularAsistidaBloque10BTest#registraBitacoraTecnicaSinDatosPersonales` | Conforme en código |
| 10-B.3 | El diagnóstico y la continuidad se mostraban simultáneamente sin atender la ventana operativa. La fecha de oferta se leía directamente del reloj del sistema. | `TablaCurricularAsistidaBean.java`, `AsistenteInscripcionServiceImpl.java`, `tablaCurricularAsistida.xhtml` | La Situación académica consume el mismo estado operativo que el Simulador. En inscripción/reinscripción activa muestra `Factores de atención`; en cursamiento muestra `Aspectos clave para la continuidad de tu trayectoria`; `Factores de atención prioritaria` permanece visible en ambos. La consulta de la ventana usa `fechaActual()`, protegida para fijarse en pruebas, y producción conserva la fecha del servidor. | `TablaCurricularAsistidaBloque10BTest#usaElMismoEstadoOperativoDelSimuladorParaCambiarElDiagnostico`; `TablaCurricularAsistidaBloque10BTest#conservaLaConcordanciaDelDiagnosticoParaCeroUnoYCuatroAdeudos`; `AsistenteInscripcionPrioridadesTest#usaFechaInyectableParaLaMismaVentanaOperativaDelSimuladorYSituacion` | Conforme en código |

## Texto final de continuidad

Fuera de la ventana de inscripción/reinscripción se muestra **Aspectos clave para la continuidad de tu trayectoria**. El contenido depende del escenario evaluado:

| Escenario | Texto mostrado |
|---|---|
| Seriación | `Mientras no acredites las unidades didácticas antecedentes, se limitará la selección de unidades didácticas subsecuentes y de créditos a registrar por periodo.` También se informa el tratamiento de una unidad seriada sin oferta. |
| Baja | `Reincorporarse de forma continua evita que se agoten las tres oportunidades para registrar, cursar y acreditar las unidades didácticas correspondientes.` También se recomienda planificar la carga de reingreso. |
| Regular | Se informa que acreditar las UD registradas mantiene la trayectoria sin restricciones y que concluir la carga contribuye al cumplimiento de créditos del Programa Educativo. |
| Irregular | Se informa que acumular UD no acreditadas o no cursadas reduce la carga y que deben integrarse como prioridad cuando haya oferta. |

En periodo operativo, el resumen dinámico se ajusta a la cantidad: cero adeudos, una UD reprobada pendiente, dos o tres UD reprobadas pendientes, o cuatro o más con carga limitada a regularización. El periodo citado usa el siguiente periodo calculado por el contexto; no se calcula en la vista.

## Bitácora

Ejemplo sin datos personales:

```text
[ASISTENTE_CURRICULAR] evaluacion id_persona=987 fecha_evaluacion=2026-12-02T10:51:25 fuentes={versión RN-PE2024-2027-act-20261119 · Expediente: disponible (sin fecha de corte en la fuente) · Trayectoria: parcial (corte no informado) · Oferta: disponible (sin fecha de corte en la fuente) · Evaluación curricular: disponible (evaluada no informado).} adeudos_vigentes=1 adeudos_en_revision=2 resultados_reprobatorios_informativos=3
```

`Ver fundamento` no aportaba una acción útil para la persona estudiante: únicamente exponía códigos técnicos de RN mediante un tooltip. Por ese motivo se retiró junto con la traza visible.

## Verificación

| Comando | Resultado |
|---|---|
| `mvn -f codigoFuente/basegestor/pom.xml -Dtest=AsistenteInscripcionPrioridadesTest test` | 15 pruebas, 0 fallas, 0 errores, 0 omitidas. |
| `mvn -f codigoFuente/gestorWeb/pom.xml -Dtest=TablaCurricularAsistidaBloque10BTest,MallaCurricularAlumnoBeanV2Test test` | 17 pruebas, 0 fallas, 0 errores, 0 omitidas. |
| Regresión completa `basegestor` | 854 pruebas, 0 fallas, 0 errores, 0 omitidas. |
| Regresión completa `gestorWeb` | 63 pruebas, 0 fallas, 0 errores, 0 omitidas. |

## Validación visual pendiente

El usuario debe compilar y desplegar. Se requiere capturar Situación académica durante cursamiento para verificar que no aparecen la línea de contexto ni la traza inferior, que se muestra la sección de continuidad y que las tarjetas del Mapa abren/enfocan su panel mediante clic y teclado. Una captura adicional con la ventana de inscripción activa verificará el intercambio de secciones.
