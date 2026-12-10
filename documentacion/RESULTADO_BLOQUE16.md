# Resultado Bloque 16 - RN v128/129

## Precondiciones

- Las cuatro tablas vigentes de trazabilidad V2 están presentes en la base de
  datos de desarrollo. No se ejecutaron los scripts 39, 40 ni R102.
- Las fuentes normativas de mayor jerarquía mencionadas en la instrucción no
  están versionadas en este repositorio. Los cambios de este bloque se limitan
  al texto y reglas explícitos en `Codex_INSTRUCCIONES_bloque16_prioridades_asistente_20261210.md`.
- Los casos se identifican únicamente por sus claves funcionales; no se
  registran identificadores de persona.

## 16-R1 - Semestre de referencia RN 6.9

**Estado:** Corregido.

La fuente única es `SemestreReferenciaV2Service`. El valor se calcula como el
semestre más alto del mapa con una inscripción formal computable de UD
obligatoria, más uno y con tope en el último semestre del plan. No cuenta
optativas, bajas temporales completas ni registros sin inscripción. Un intento
`NO_DETERMINADO` sí cuenta si acredita una inscripción formal: describe un
resultado pendiente de conciliación, no la inexistencia del registro. Solo se
excluye además la evidencia explícita de seriación pendiente nunca confirmada.
Reinscripciones posteriores de la misma UD no elevan el máximo porque se
conserva el primer intento computable.

El adaptador V2 publica el mismo resultado en `semestreReferencia`,
`detalleSemestreReferencia` y la traza RN 9.5. La preselección del Asistente
consume ese adaptador común; por ello no vuelve a calcular la referencia con
periodos transcurridos.

| Evidencia | Resultado |
|---|---|
| `Bloque1FundamentosRn20261105Test#rn69V128UsaLaObligatoriaFormalMasAltaNoPeriodosNiOptativas` | Optativas y recursamientos no elevan la referencia. |
| `Bloque1FundamentosRn20261105Test#rn69V128ExcluyeBajaTemporalYPendienteSinInscripcion` | Baja temporal completa y ausencia de inscripción dejan la referencia en 1. |
| `Bloque1FundamentosRn20261105Test#rn69V128CuentaBajaParcialYCalificacionEnRevisionPeroNoElPeriodoActual` | Baja parcial y resultado en revisión cuentan; el periodo evaluado no. |
| `AsistenteInscripcionPrioridadesTest#bloque13CentralizaSemestreAInscribirYPermiteCompararAmbosCriterios` | La ruta pública de preselección usa la referencia centralizada. |

La captura de valores reales de QA-A a QA-F y de los casos del Mapa queda
pendiente de ejecutar mediante las vistas desplegadas con la nueva fuente. El
anexo no contiene identificadores personales.

## 16-R2 - Prioridades y omisión de obligatorias

**Estado:** Corregido parcialmente.

La preselección del periodo operativo aplica ahora el orden de RN 4.2 b:
reprobadas vigentes, obligatorias pendientes por baja autorizada y obligatorias
nunca inscritas. Las etiquetas visibles son, respectivamente,
`Regularización (reprobada)`, `Recuperación (baja autorizada)` y `Pendiente
(nunca inscrita)`.

RN 4.2 e se aplica en la validación final: si se intenta incluir una unidad
nueva del semestre de referencia o posterior sin incluir una obligatoria
ofertada, elegible y nunca inscrita de un semestre anterior, se emite el
motivo bloqueante `OBLIGATORIA_ANTERIOR_OMITIDA_RN_4_2_E` con la lista de
claves. `PENDIENTE_OMITIDA_AVANCE_CONDICIONADO` queda reservado para RN 6.1.2
d. No es un bloqueo meramente visual.

| Evidencia | Resultado |
|---|---|
| `AsistenteInscripcionPrioridadesTest#bloque16Rn42OrdenaBajaAutorizadaEntreAdeudoYNuncaInscrita` | Verifica los tres grupos y su orden. |
| `AsistenteInscripcionPrioridadesTest#bloque16Rn42BloqueaConfirmacionSiOmiteAnteriorNuncaInscrita` | Verifica el motivo bloqueante y la clave de la UD omitida. |

Falta la ejecución con los expedientes funcionales solicitados y el ajuste de
la prioridad de optativas pendientes por baja frente a optativas nuevas.

### Regresión del subbloque 16-R2

Ejecutada sobre el commit `47f4205a`:

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Resumen Surefire |
|---|---|
| `basegestor` | Tests run: 912, Failures: 0, Errors: 0, Skipped: 0 |
| `gestorWeb` | Tests run: 152, Failures: 0, Errors: 0, Skipped: 0 |

### Regresión de cierre de observaciones R1/R2

Ejecutada sobre el commit `20c64fbf`:

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Resumen Surefire |
|---|---|
| `basegestor` | Tests run: 913, Failures: 0, Errors: 0, Skipped: 0 |
| `gestorWeb` | Tests run: 152, Failures: 0, Errors: 0, Skipped: 0 |

## Tabla de control 16-7

| ID | Origen | Acción | Causa | Prueba / evidencia | Estado |
|---|---|---|---|---|---|
| R1 | RN v128 / N1 | Semestre de referencia | Fórmula previa por periodos | Pruebas de RN 6.9 indicadas arriba | Corregido |
| R2 | RN v128 / N2 | Orden de preselección y validación final | Las bajas autorizadas y la omisión se trataban de forma parcial | Pruebas 16-R2 indicadas arriba | Corregido parcialmente |
| 0, R3-R7, 1a-1e, 2f/A6, 3a-3c, 4a-4h/A3, 5a-5h/A1/A4/A5, 6, N4/N6/N7/B1/B2/A9 | Prioridades y Mapa | Pendiente | Requiere ejecución posterior en el orden indicado | No iniciado en este commit | Pendiente |
