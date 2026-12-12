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

**Estado:** Corregido; evidencia de datos de desarrollo incorporada.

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
| `AsistenteInscripcionPrioridadesTest#bloque13UsaReferenciaRn69YPermiteCompararCriterioDePreseleccion` | La ruta pública de preselección usa la referencia centralizada y compara los dos criterios configurables de preselección. |

### Evidencia de valores reales

Se ejecutó en modo de solo lectura la consulta canónica que alimenta los
intentos del `SemestreReferenciaV2Service`: participación formal por UD,
evento, ficha y ubicación en la malla. La comparación usa `2027-1` como
periodo evaluado, por lo que no incorpora inscripciones de ese periodo. La
columna anterior reproduce el criterio retirado de `1 + periodos con
participación`; la nueva aplica la RN 6.9 sobre la obligatoria formal más alta.
No se registran identificadores personales.

| Caso | Referencia anterior (1 + periodos) | Referencia nueva | UD obligatoria que fija el máximo (clave, semestre, periodo) | Esperado | ¿Coincide? |
|---|---:|---:|---|---:|---|
| QA-A | 5 | 5 | EMMAVCOT, S4, 2025-2 | N/A | N/A |
| QA-B | 7 | 5 | SAADPUBL, S4, 2025-2 | N/A | N/A |
| QA-C | 7 | 5 | EMMAVCOT, S4, 2025-2 | N/A | N/A |
| QA-D / REG-04-02 | 7 | 5 | EMMAVCOT, S4, 2025-2 | 5 | Sí |
| QA-E | 5 | 5 | DETEDTRS, S4, 2025-2 | N/A | N/A |
| QA-F | 5 | 5 | CFDEPUBL, S4, 2026-2 | N/A | N/A |
| AV-01-01 | 7 | 5 | EMMAVCOT, S4, 2025-2 | 5 | Sí |
| AV-03-02 | 7 | 5 | DETEDTRS, S4, 2025-2 | 5 | Sí |
| REI-02-02 | 5 | 5 | CFDEPUBL, S4, 2026-2 | 5 | Sí |
| REG-06-02 | 7 | 3 | DEDEPEME, S2, 2024-2 | 3 | Sí |
| REG-06-03 | 5 | 3 | GIALLINE, S2, 2025-2 | 3 | Sí |
| AV-04-02 | 7 | 5 | DETEDTRS, S4, 2026-2 | N/A | N/A |
| REG-09-01 | 5 | 3 | GIESTADI, S2, 2025-2 | 3 | Sí |
| REG-09-02 | 5 | 3 | CFPLESTR, S2, 2025-2 | 3 | Sí |
| REG-09-03 | 5 | 3 | DETEECON, S2, 2025-2 | 3 | Sí |
| REG-10-02 | 7 | 7 | SADIALMA, S6, 2026-2 | 7 | Sí |

Las diferencias del valor anterior de QA-B, QA-C, QA-D, AV-01-01, AV-03-02,
REG-06-02 y AV-04-02 se explican por periodos posteriores de reinscripción o
regularización: el criterio anterior incrementaba un contador de periodos;
la RN 6.9 mantiene la referencia en el semestre inmediatamente posterior a la
obligatoria formal más alta.

La columna de UD fijadora es ahora determinista para la traza RN 9.5: se ordena
por semestre descendente, periodo más reciente y clave ascendente. Antes, el
valor de referencia era estable pero la lista se construía a partir de una
colección sin orden definido; por eso podía variar la primera clave informada
entre ejecuciones equivalentes. La prueba
`Bloque1FundamentosRn20261105Test#rn69V128OrdenaLaTrazaPorSemestrePeriodoYClave`
cubre el desempate entre dos obligatorias del mismo semestre y periodo.

### Eliminación de la fórmula por periodos y consumidores

El grep deja una única firma de
`SemestreReferenciaV2Service#calcular`: recibe las UD de la malla, sus
intentos y los periodos necesarios para excluir bajas temporales completas. La
sobrecarga histórica por `1 + periodos` fue retirada, y sus pruebas se
migraron al contrato vigente. El ordenamiento
de oferta de respaldo del Asistente ahora usa el valor ya calculado en
`semestreReferenciaRn69`; si aún no existe contexto V2 completo no estrecha la
oferta con una estimación por periodos.

`data-v2-semestre-referencia` del Mapa se publica desde
`MallaCurricularAlumnoBean#getV2SemestreReferencia`, que lee directamente
`resultadoEvaluacionV2.getSemestreReferencia()`. No usa
una marca visual histórica. No se invoca para RN 6.9 y fue retirada de la
presentación de estudiante y gestor; por tanto no puede alterar el atributo V2
ni la preselección.

El grep de `calcular(` en el código productivo deja solo las dos invocaciones
del adaptador V2, ambas con las UD del plan y sus intentos. No quedan llamadas
a una fórmula de `1 + periodos`, ni en el Mapa ni en el Asistente.

La alternativa de configuración de semestre a inscribir fue retirada. La
prueba ahora llamada
`AsistenteInscripcionPrioridadesTest#bloque13UsaReferenciaRn69ParaPreseleccionSinFormulaPorPeriodos`
verifica que la preselección usa exclusivamente `REFERENCIA_6_9`; la prueba
`bloque16ReferenciaRn69NoAdmiteAlternativaPorPropiedad` confirma que una
propiedad externa no puede sustituirla.

### Texto N1

Las rutas reales de la Malla y la pestaña Situación académica del Asistente
presentan el texto N1 desde sus beans, sin recalcular el valor:

- Estudiante: `Tu semestre de referencia es {N}.º. Se calcula con el semestre más alto de obligatorias en el que te has inscrito.`
- Gestor: `El semestre de referencia del estudiante es {N}.º. Se calcula con el semestre más alto de obligatorias en el que se ha inscrito.`

Las expresiones visibles son
`#{mallaCurricularAlumnoBean.textoSemestreReferenciaV2}` y
`#{tablaCurricularAsistidaBean.textoSemestreReferenciaV2}`.
`ContratoAtributosV2PantallasTest#mallaYAsistenteMuestranSemestreReferenciaDesdeElResultadoV2`
verifica esas dos rutas XHTML.

### Regresión del cierre R1/R2

Ejecutada sin filtros sobre el commit `897bf258`:

| Módulo | Comando | Surefire literal |
|---|---|---|
| `basegestor` | `mvn -q clean install` | `Tests run: 915, Failures: 0, Errors: 0, Skipped: 0` |
| `gestorWeb` | `mvn -q clean test` | `Tests run: 152, Failures: 0, Errors: 0, Skipped: 0` |

## 16-R2 - Prioridades y omisión de obligatorias

**Estado:** Corregido.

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
| `AsistenteInscripcionPrioridadesTest#bloque16Rn42OrquestaPublicamenteElOrdenDeReprobadaBajaYNuncaInscrita` | Ejecuta `AsistenteInscripcionServiceImpl#aplicarPreseleccionPeriodoInscripcion` y verifica el orden de reprobada, baja y nunca inscrita. |
| `AsistenteInscripcionPrioridadesTest#bloque16Rn42OrquestaPublicamenteBajaYEvitaDuplicarOptativaEntreBloques` | Ejecuta la misma ruta pública y verifica la identidad única entre B1 y B2. |
| `AsistenteInscripcionPrioridadesTest#bloque16Rn42OrquestaPublicamenteObligatoriaConBajaSinBloquearLaNoOfertada` | Ejecuta la misma orquestación pública y verifica la baja ofertada y la baja sin oferta. |

Con RN 6.4 activa, la ruta de regularización incluye reprobadas vigentes,
obligatorias y optativas requeridas pendientes por baja autorizada, y las
obligatorias nunca inscritas de semestres anteriores al de referencia. Estas
últimas no son avance nuevo. Las obligatorias nunca inscritas del semestre de
referencia o posterior permanecen no admisibles mientras aplica RN 6.4.

| Evidencia adicional | Resultado |
|---|---|
| `AsistenteInscripcionPrioridadesTest#bloque16Rn42OrquestaPublicamenteOptativaConBajaDespuesDeObligatoriasYAntesDeNueva` | La ruta pública coloca la optativa con baja después de la obligatoria y antes de la optativa nueva, que no se preselecciona. |
| `AsistenteInscripcionPrioridadesTest#bloque16Rn42OrquestaPublicamenteObligatoriaConBajaSinBloquearLaNoOfertada` | La obligatoria con baja ofertada queda preseleccionada; si no hay oferta, se informa sin bloquear. |

### Evidencia real A5 y A7

La evidencia se obtuvo en modo lectura con la oferta publicada de `2027-1`,
las bajas aplicadas (`contabilizar = 1`) y la orquestación pública
`AsistenteInscripcionServiceImpl#aplicarPreseleccionPeriodoInscripcion`. Las
claves son identidades curriculares; no se incluyen personas ni identificadores
internos.

#### A7 — Obligatorias con baja autorizada

Las optativas con baja no aparecen en esta tabla: su tratamiento corresponde a
RN 7.1.1/A5. La posición es la posición de la UD dentro de la propuesta de
recuperación por baja, después de las reprobadas vigentes que existieran.

| Caso | UD con baja autorizada | ¿Ofertada en 2027-1? | Resultado | Posición en la preselección |
|---|---|---|---|---:|
| REI-01-01 | CFPLLPEI | Sí | Preseleccionada: recuperación por baja autorizada | 1 |
| REI-01-01 | CFSINPDE | Sí | Preseleccionada: recuperación por baja autorizada | 2 |
| REI-01-01 | CFESMPCI | Sí | Preseleccionada: recuperación por baja autorizada | 3 |
| REI-01-01 | CFGEGUBE | Sí | Preseleccionada: recuperación por baja autorizada | 4 |
| REI-01-03 | AGADPPRI | Sí | Preseleccionada: recuperación por baja autorizada | 1 |
| REI-01-03 | AGECNFPU | Sí | Preseleccionada: recuperación por baja autorizada | 2 |
| REI-01-03 | AGADPCGL | Sí | Preseleccionada: recuperación por baja autorizada | 3 |
| REI-01-03 | AGADRIES | Sí | Preseleccionada: recuperación por baja autorizada | 4 |
| REI-02-01 | GIANDSIN | Sí | Preseleccionada: recuperación por baja autorizada | 1 |
| REI-02-02 | CFCOAPUB | No | Informada sin bloqueo: pendiente por baja sin oferta en el periodo | — |

#### A5 — UD publicada en ambos bloques

| Caso | UD publicada en B1 y B2 que entra en la preselección | Bloque preseleccionado | Estado del otro bloque |
|---|---|---|---|
| REG-04-02 | PRINVEST; REACADEM | B1 | B2 queda visible, sin preseleccionar; puede cambiarse de bloque, no marcar ambos. |
| REG-04-03 | ANDHUMAN; HIMEXICO; PRINVEST | B1 | B2 queda visible, sin preseleccionar; puede cambiarse de bloque, no marcar ambos. |
| REG-06-02 | PRINVEST | B1 | B2 queda visible, sin preseleccionar; puede cambiarse de bloque, no marcar ambos. |
| REG-06-03 | PRINVEST | B1 | B2 queda visible, sin preseleccionar; puede cambiarse de bloque, no marcar ambos. |
| REG-09-03 | ANDHUMAN; PGHRATRS; PRINVEST | B1 | B2 queda visible, sin preseleccionar; puede cambiarse de bloque, no marcar ambos. |
| AV-09-01 | PRINVEST; REACADEM | B1 | B2 queda visible, sin preseleccionar; puede cambiarse de bloque, no marcar ambos. |
| AV-09-02 | ANDHUMAN; HIMEXICO; REACADEM | B1 | B2 queda visible, sin preseleccionar; puede cambiarse de bloque, no marcar ambos. |
| QA-F | BAIDOCUM | B1 | B2 queda visible, sin preseleccionar; puede cambiarse de bloque, no marcar ambos. |

La regla A5 es general, no sólo de optativas con baja: una misma UD curricular
no puede quedar preseleccionada en B1 y B2. Las claves de esta tabla se
obtuvieron en modo lectura de la oferta publicada y del historial; el orden y
la exclusión se verifican en la ruta pública
`AsistenteInscripcionServiceImpl#aplicarPreseleccionPeriodoInscripcion`.
La ruta conserva la primera variante conforme al orden estable B1, B2 y clave;
la otra queda disponible para cambio manual, pero no puede coexistir en la
selección. Esa invariancia está cubierta por
`AsistenteInscripcionPrioridadesTest#bloque16Rn64OrquestaPublicamenteIncluyeOptativaConBajaYNoDuplicaNingunaUdEntreBloques`.

#### Preselección completa — QA-F y REG-04-02

| Caso | Orden | Clave | Semestre | Grupo | ¿Preseleccionada? | Motivo |
|---|---:|---|---:|---|---|---|
| QA-F | 1 | BAIDOCUM | 3 | Reprobada | Sí | Regularización (reprobada); la carga queda restringida a regularización por RN 6.4. |
| QA-F | — | CFCOGEPU | 1 | Acreditada/regularizada | No | 74 en 2026-1; no es adeudo ni se preselecciona como reprobada. |
| QA-F | 3 | CFPLLPEI | 3 | Nunca inscrita | Sí | Pendiente (nunca inscrita); obligatoria anterior admisible por RN 6.4 a. |
| QA-F | 4 | CFSINPDE | 3 | Nunca inscrita | Sí | Pendiente (nunca inscrita); obligatoria anterior admisible por RN 6.4 a. |
| QA-F | 5 | CFESMPCI | 3 | Nunca inscrita | Sí | Pendiente (nunca inscrita); obligatoria anterior admisible por RN 6.4 a. |
| QA-F | 6 | CFGEGUBE | 3 | Nunca inscrita | Sí | Pendiente (nunca inscrita); obligatoria anterior admisible por RN 6.4 a. |
| REG-04-02 | 1 | EMFUDCAL | 3 | Reprobada | Sí | Regularización (reprobada). |
| REG-04-02 | 2 | PRINVEST | 1 | Reprobada | Sí | Regularización (reprobada). |
| REG-04-02 | 3 | REACADEM | 3 | Reprobada | Sí | Regularización (reprobada). |
| REG-04-02 | — | EMALGEBR | 5 | Nunca inscrita | No | Obligatoria del semestre de referencia: no admisible mientras aplique la RN 6.4. |
| REG-04-02 | — | EMARITME | 5 | Nunca inscrita | No | Obligatoria del semestre de referencia: no admisible mientras aplique la RN 6.4. |
| REG-04-02 | — | EMNOEBAS | 5 | Nunca inscrita | No | Obligatoria del semestre de referencia: no admisible mientras aplique la RN 6.4. |

| Caso | Claves preseleccionadas con oferta | Nunca inscritas del semestre de referencia | Resultado |
|---|---|---|---|
| REG-09-01 | Sólo reprobadas con oferta | S3 | No admisibles por ser obligatorias del semestre de referencia mientras aplica RN 6.4. |

Para QA-F, las obligatorias nunca inscritas de primero a cuarto son
`CFPLLPEI`, `CFSINPDE`, `CFESMPCI` y `CFGEGUBE`: las cuatro están ofertadas,
no tienen prerrequisito directo y son admisibles por RN 6.4 a; integran la
misma ruta de regularización después de las reprobadas. REG-09-01 tiene
semestre de referencia 3: las nunca inscritas de S3 no son admisibles y su
propuesta queda limitada a reprobadas con oferta.

### Regresión de la corrección RN 6.4

Ejecutada sobre `4c99c130`, sin filtros:

| Módulo | Comando | Surefire literal |
|---|---|---|
| `basegestor` | `mvn -q clean install` | `Tests run: 919, Failures: 0, Errors: 0, Skipped: 0` |
| `gestorWeb` | `mvn -q clean test` | `Tests run: 151, Failures: 0, Errors: 0, Skipped: 0` |

### Regresión de cierre R2

Ejecutada sin filtros sobre el commit `bf840a65`
(`test(motor-v2): cierra evidencia r2 de preseleccion`):

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Surefire literal |
|---|---|
| `basegestor` | `Tests run: 917, Failures: 0, Errors: 0, Skipped: 0` |
| `gestorWeb` | `Tests run: 151, Failures: 0, Errors: 0, Skipped: 0` |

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

Ejecutada sobre el commit `8b29c5ce`:

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Resumen Surefire |
|---|---|
| `basegestor` | Tests run: 914, Failures: 0, Errors: 0, Skipped: 0 |
| `gestorWeb` | Tests run: 152, Failures: 0, Errors: 0, Skipped: 0 |

### Regresión posterior a R2

Ejecutada sobre `af0a9f52` sin filtros:

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Código de salida | Resumen Surefire literal |
|---|---:|---|
| `basegestor` | 0 | `Tests run: 917, Failures: 0, Errors: 0, Skipped: 0` |
| `gestorWeb` | 0 | `Tests run: 151, Failures: 0, Errors: 0, Skipped: 0` |

Ambas salidas imprimen al final avisos heredados de TestNG al intentar ejecutar
clases JUnit antiguas (incluidos `PersonaServiceFacadeTest`,
`CrudCatalogoComunGestionEscolarTest`, `TiposTelefonoServiceMockTest` y
`gestorweb.Test`). No son fallos de Maven ni de Surefire: las dos ejecuciones
terminan con código `0` y los resúmenes anteriores muestran cero fallos y cero
errores.

La diferencia de `gestorWeb` entre `897bf258` (152) y `af0a9f52` (151) es la
prueba `AsistenteCurricularV2ResultadoAdapterTest#trayectoriaDistinguePeriodoCalendarioDeSemestreCurricularConActividad`, retirada en `596cb6f6` al eliminar la marca visual histórica que validaba. Su requisito vigente queda cubierto por
`AsistenteCurricularV2ResultadoAdapterTest#trayectoriaParcialNoMuestraValoresNulosYUsaElPrimerPeriodoConEvidencia`, que ahora verifica explícitamente que el resumen no contiene
`Semestre curricular máximo con actividad`.

## 16-0 - Fuente única de cifras y contador N4 del Mapa

**Estado:** Corregido.

`EvaluacionCurricularV2ServiceImpl` normaliza primero el universo por
identidad curricular (`id_programa`); después publica en
`ResultadoEvaluacionCurricularV2DTO` las UD acreditadas, el total de UD del
plan, los créditos acreditados, los créditos institucionales del plan y los
adeudos vigentes. Así una misma UD publicada en B1 y B2 se cuenta una sola vez.
El Mapa, Situación académica, Resumen global, Simulador y el asistente virtual
consumen ese mismo resultado; ningún consumidor vuelve a inferir el adeudo a
partir de las UD no ofertadas o de las decisiones bloqueadas.

**Fórmula N4.** `adeudos vigentes = COUNT(DISTINCT id_programa)` cuya UD no
está acreditada y conserva al menos un intento reprobado verificable, sin baja
autorizada aplicada y sin acreditación posterior. No cuenta UD por cursar,
sin oferta, condicionadas por seriación ni adeudos en revisión. RN 6.4 usa el
resultado de esa misma fórmula, no modifica su valor.

La verificación se hizo en modo lectura sobre el grano canónico de
participación + grupo + evento + ficha, excluyendo bajas aplicadas y
acreditaciones posteriores. No se incluyen identificadores personales.

| Caso | Contador anterior | Contador nuevo | Esperado | ¿Coincide? | UD con adeudo vigente |
|---|---:|---:|---:|---|---|
| AV-04-02 | 5 | 3 | 3 | Sí | DETEDTRS, HIMEXICO, PECRITIC |
| REG-06-02 | No disponible en la traza histórica | 1 | 1 | Sí | PRINVEST |
| REG-06-03 | No disponible en la traza histórica | 1 | 1 | Sí | PRINVEST |
| REG-04-02 | No disponible en la traza histórica | 5 | 5 | Sí | EMHEUTAG, HIMEXICO, PECRITIC, PRINVEST, REACADEM |

El valor anterior de AV-04-02 era el contador de adeudos del Mapa (5). Las 37
UD bloqueadas por indisponibilidad se reportan por separado y no son adeudos.
Los otros tres valores
anteriores no se persistían como traza de la vista y no se reconstruyen como
si fueran datos reales.

### Concordancia QA-F

La corrección elimina la divergencia anterior entre el avance de Situación
académica (16 UD) y el Resumen global (27 UD): ambos consumen el resumen V2
normalizado. La Malla usa el mismo crédito acreditado y el mismo total
institucional; el Simulador y el asistente virtual reciben ese resultado sin
recalcular los adeudos.

| Vista | UD acreditadas | Créditos acreditados / total | Reprobadas vigentes | Fuente |
|---|---:|---:|---:|---|
| Situación académica | 16 de 53 | 116 / 390 | 4 | `ResultadoEvaluacionCurricularV2DTO` |
| Resumen global del Historial | 16 de 53 | 116 / 390 | 4 | `ResultadoEvaluacionCurricularV2DTO` |
| Resumen global de Situación académica | 16 de 53 | 116 / 390 | 4 | `ResultadoEvaluacionCurricularV2DTO` |
| Mapa curricular | 16 de 53 | 116 / 390 | 4 | `ResultadoEvaluacionCurricularV2DTO`; `data-v2-adeudos-vigentes` |
| Simulador | 16 de 53 | 116 / 390 | 4 | `ResultadoEvaluacionCurricularV2DTO` |
| Asistente virtual | 16 de 53 | 116 / 390 | 4 | Adaptador del mismo resultado V2 |

El desglose curricular de QA-F que se publica sobre el mismo resultado es:

| Indicador | Valor |
|---|---:|
| UD acreditadas | 16 |
| Obligatorias acreditadas | 10 de 41 |
| Optativas requeridas acreditadas | 6 de 8 |
| Optativas adicionales acreditadas | 0 |
| Pendientes de regularizar | 4 |

Los valores provienen de la consulta canónica de participaciones cerradas,
acreditaciones posteriores y bajas aplicadas. El valor 22/67 observado en la
ficha histórica proviene del agregado histórico de registros cursados: no es el
universo curricular de 53 UD del plan. En la instantánea actualmente consultada
el grano canónico devuelve 21 participaciones, 16 acreditadas y 5 reprobatorias;
por ello los 22/67 de la pantalla desplegada no son reproducibles con el corte
actual y quedan identificados como ejecución del camino histórico/fallback.
El total curricular vigente es 53 UD y 390 créditos. El cálculo de créditos
faltantes es `390 - 116 = 274`; ningún consumidor debe calcularlo desde 67.

#### Aprobadas observadas en la fuente vigente

La lectura del grano participación + grupo + evento + ficha encontró estas 16
UD acreditadas distintas del plan. No se inventan seis filas para completar el
22 observado: esos registros no están en la instantánea actual.

| Clave | Periodo del evento | Créditos | En la malla | Cuenta V2 | Motivo |
|---|---|---:|---|---|---|
| BAICAMPO | 2026-1 | 6 | Sí | Sí | Optativa requerida acreditada |
| CFADESTR | 2025-2 | 8 | Sí | Sí | Obligatoria acreditada |
| CFCOAPUB | 2026-2 | 8 | Sí | Sí | Obligatoria acreditada |
| CFCOGEPU | 2026-1 | 8 | Sí | Sí | Regularizada con 74; no es reprobada |
| CFCUPUBL | 2025-2 | 8 | Sí | Sí | Obligatoria acreditada |
| CFINSPUB | 2025-1 | 8 | Sí | Sí | Obligatoria acreditada |
| CFLEAARP | 2026-2 | 8 | Sí | Sí | Obligatoria acreditada |
| CFPLESTR | 2025-2 | 8 | Sí | Sí | Obligatoria acreditada |
| CFPOPUBL | 2025-2 | 8 | Sí | Sí | Obligatoria acreditada |
| CFSEPAGU | 2025-1 | 8 | Sí | Sí | Obligatoria acreditada |
| CFTIORGA | 2025-1 | 8 | Sí | Sí | Obligatoria acreditada |
| HIMEXICO | 2026-2 | 6 | Sí | Sí | Optativa requerida acreditada |
| INAVIRTU | 2025-2 | 6 | Sí | Sí | Optativa requerida acreditada |
| PGHRATRS | 2025-2 | 6 | Sí | Sí | Optativa requerida acreditada |
| RECVIRTU | 2025-1 | 6 | Sí | Sí | Optativa requerida acreditada |
| USTAPREN | 2025-1 | 6 | Sí | Sí | Optativa requerida acreditada |

El desglose es `10 obligatorias + 6 optativas requeridas + 0 adicionales = 16`.

Pruebas de ruta de servicio/presentación:

| Prueba | Criterio |
|---|---|
| `ResumenAvanceEvaluacionCurricularV2Test#resumeUnaSolaVezLaUdPublicadaEnAmbosBloquesYSeparaElAdeudo` | Una UD publicada en B1/B2 no duplica UD ni créditos; una baja no incrementa adeudos. |
| `ResumenAvanceCurricularV2ConsumidoresTest#situacionYMapaConsumenElMismoResumenV2` | Situación y Mapa muestran las mismas UD, créditos y adeudos del resultado V2. |
| `ConstanciasBeanBloque10Test#resumenGlobalDelHistorialConsumeElResultadoV2EnAmbasVistas` | La ficha de Historial, en estudiante y gestor, muestra créditos, UD acreditadas, adeudos y total desde el mismo DTO V2. |

### Regresión del complemento de 16-0

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Resultado Maven | Surefire literal |
|---|---|---|
| `basegestor` | `EXIT=0` | `Tests run: 926, Failures: 0, Errors: 0, Skipped: 4` |
| `gestorWeb` | `EXIT=0` | `Tests run: 153, Failures: 0, Errors: 0, Skipped: 2` |

### Regresión de cierre 16-0

Ejecutada sin filtros sobre el estado que se versionó en `ace04962`:

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Surefire literal |
|---|---|
| `basegestor` | `Tests run: 920, Failures: 0, Errors: 0, Skipped: 0` |
| `gestorWeb` | `Tests run: 152, Failures: 0, Errors: 0, Skipped: 0` |

## Incidente 10-12 - Consulta sin periodo de reinscripción vigente

**Estado:** Corregido en la ruta de consulta; hallazgo remitido al equipo de Inscripción.

La excepción se originaba en
`InscripcionRepository#obtenerPeriodosSinReinscripcion`: exigía exactamente un
registro vigente en `tbl_periodos_inscripcion`, incluso al construir un
contexto de consulta para Malla, Historial o Asistente. Fuera de la ventana
administrativa el valor normal es cero, por lo que la excepción impedía también
resolver el nombre, el plan y la malla.

La ruta `InscripcionFacadeImpl#obtenerContextoInscripcionConsulta` ahora sigue
esta política, sin modificar el proceso productivo de Inscripción. La excepción
es exclusiva de esa construcción de contexto; validar, confirmar o finalizar una
inscripción conserva la exigencia de una única ventana vigente:

| Periodos académicos vigentes | Comportamiento de consulta |
|---:|---|
| 0 | No evalúa omisión de reinscripción; continúa en consulta/cursamiento sin proceso activo. |
| 1 | Conserva la evaluación vigente de omisión. |
| Más de 1 | No evalúa omisión; queda pendiente de verificación conforme a RN 2.2, muestra `Parte de esta información está en actualización.` y registra el detalle técnico en el log. |

La validación estricta de la ventana permanece para acciones de Inscripción.
La inconsistencia de cero o múltiples ventanas es un hallazgo para el equipo de
Inscripción, responsable de administrar ese calendario.

| Prueba | Criterio |
|---|---|
| `PeriodoVigenteConsultaAsistidaTest#consultaConCeroPeriodosNoEvaluaOmisionYPermiteModoCursamiento` | Cero periodos no interrumpe la consulta. |
| `PeriodoVigenteConsultaAsistidaTest#consultaConUnPeriodoConservaLaEvaluacionDeOmision` | Un periodo conserva la regla actual. |
| `PeriodoVigenteConsultaAsistidaTest#consultaConDosPeriodosDejaLaOmisionPendienteDeVerificacion` | Dos periodos dejan la omisión pendiente de verificación. |
| `PeriodoVigenteConsultaAsistidaTest#rutaDeConsultaConCeroVigentesNoConsultaLaOmisión` | La rama que construye el contexto de consulta no invoca el cálculo de omisión si no hay proceso activo. |
| `PeriodoVigenteConsultaAsistidaTest#rutaDeConsultaConUnVigenteConservaLaConsultaDeOmisión` | Con una ventana única ejecuta el cálculo existente. |
| `PeriodoVigenteConsultaAsistidaTest#rutaDeConsultaConDosVigentesNoConsultaLaOmisiónYAdvierteActualizacion` | La ambigüedad no aborta la consulta, no calcula omisión y expone el aviso funcional. |

### Regresión del incidente 10-12

Ejecutada sin filtros antes de versionar la corrección:

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Resultado Maven | Surefire literal |
|---|---|---|
| `basegestor` | `EXIT=0` | `Tests run: 926, Failures: 0, Errors: 0, Skipped: 3` |
| `gestorWeb` | `EXIT=0` | `Tests run: 152, Failures: 0, Errors: 0, Skipped: 2` |

Los mensajes `cannot retrieve JUnit method` provienen del descubrimiento mixto
JUnit/TestNG ya presente en el entorno; Maven concluyó correctamente y Surefire
no registra fallas ni errores.

## 16-1 - Situación académica

### Evidencia QA-F por perspectiva

| Perspectiva | Evidencia visible | Prueba / fuente |
|---|---|---|
| Estudiante | Se retiraron la dona del plazo máximo, la línea de plazo máximo total y las tres líneas técnicas de explicación. El Resumen global conserva la tarjeta de pendientes resaltada y la alerta de cuatro reprobadas muestra tres viñetas, incluida RN 6.4/N3. | `AsistenteCurricularV2ResultadoAdapterTest#bloque16SituacionMuestraAlertaDeRegularizacionV2YRetiraIndicadoresDescartados`; `tablaCurricularAsistida.xhtml` |
| Gestor | Mismos elementos retirados; la alerta y las viñetas se presentan en tercera persona, y el Resumen global usa el mismo resultado V2. | `TablaCurricularAsistidaBean#obtenerTextoAlertaRegularizacion` y rama `vistaGestor`; `78901104` |

**Estado:** Corregido con texto por omisión para D1 y D2.

La pestaña conserva el avance acreditado, el anillo de tiempo transcurrido del
plan y la línea de tiempo. Se retiraron el anillo de porcentaje contra el plazo
máximo, la leyenda técnica de periodos calendario, la línea de plazo máximo
total y el texto de revisión del calendario. La línea de tiempo continúa
mostrando los hechos verificables (`En curso`, `Baja temporal`, `No cursado` o
`Acta pendiente`) y el aviso RN 6.9 aparece encima mediante el texto común de
semestre de referencia.

El Resumen global conserva la fuente V2 de 16-0. La tarjeta de pendientes se
resalta con borde y fondo de atención cuando hay adeudos vigentes. Debajo se
muestra una orientación de regularización, sin la clasificación de trayectoria
pendiente de D2:

1. Tener UD reprobadas o pendientes restringe la inscripción mientras se
   regularizan mediante recursamiento y acreditación.
2. Acumular pendientes reduce las posibilidades de avance y se recomienda dar
   prioridad a las UD pendientes.
3. Con cuatro o más adeudos se usa el texto RN 6.4/N3; con uno a tres y falta
   de oferta se explica la opción de obligatorias no seriadas y optativas, sin
   desplazar obligatorias anteriores nunca inscritas.

En vista gestor se usa tercera persona. Con QA-F, la alerta se activa por los
cuatro adeudos vigentes y muestra el texto N3; las cifras del Resumen global
son las mismas de 16-0.

| Prueba | Criterio |
|---|---|
| `AsistenteCurricularV2ResultadoAdapterTest#bloque16SituacionMuestraAlertaDeRegularizacionV2YRetiraIndicadoresDescartados` | Ruta del bean: muestra N3 con cuatro adeudos, adapta a tercera persona y verifica que el XHTML no conserva los indicadores retirados. |

### Regresión 16-1

Ejecutada sin filtros antes del commit de cierre:

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Resultado Maven | Surefire literal |
|---|---|---|
| `basegestor` | `EXIT=0` | `Tests run: 928, Failures: 0, Errors: 0, Skipped: 0` |
| `gestorWeb` | `EXIT=0` | `Tests run: 160, Failures: 0, Errors: 0, Skipped: 0` |

## 16-2 - UD prioritarias

### Evidencia QA-F y REG-06-01

| Perspectiva | Evidencia visible | Prueba / fuente |
|---|---|---|
| Estudiante | El aviso RN 6.4 indica que con cuatro o más adeudos solo puede registrar UD de regularización. Una UD con oportunidades agotadas no aparece como prioritaria ni seleccionable y se canaliza a DAEAE. | `AsistenteCurricularV2ResultadoAdapterTest#bloque16PrioritariasNoMarcaNiPermiteSeleccionarUnaUdConOportunidadesAgotadas` |
| Gestor | El aviso se expresa en tercera persona; las oportunidades agotadas permanecen informativas, sin recomendar ni habilitar la UD. | `TablaCurricularAsistidaBean` rama `vistaGestor`; `TablaCurricularAsistidaBloque10CTest#vistaConservaTextosAprobadosDelBloque10C` |

**Estado:** Corregido con texto por omisión.

La tarjeta de reprobadas pendientes muestra un aviso cuando existen cuatro o
más adeudos vigentes: la siguiente carga se limita a UD de regularización y el
enlace AJAX abre la pestaña Simulador sin navegar fuera de la consulta. El
texto se adapta a tercera persona para gestor.

Una UD con `LIMITE_INTENTOS` deja de presentarse como prioritaria o
seleccionable. Se conserva en la tarjeta de oportunidades con el estado:
`Oportunidades agotadas: se canaliza a la DAEAE (RN 1.4)`. La decisión proviene
del resultado V2, no del conteo visual de intentos.

| Prueba | Criterio |
|---|---|
| `AsistenteCurricularV2ResultadoAdapterTest#bloque16PrioritariasNoMarcaNiPermiteSeleccionarUnaUdConOportunidadesAgotadas` | Una decisión V2 con `LIMITE_INTENTOS` desactiva prioridad y selección, y muestra la canalización institucional. |
| `TablaCurricularAsistidaBloque10CTest#vistaConservaTextosAprobadosDelBloque10C` | La ruta XHTML contiene el aviso de RN 6.4 y la acción que abre el Simulador. |

### Regresión 16-2

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Resultado Maven | Surefire literal |
|---|---|---|
| `basegestor` | `EXIT=0` | `Tests run: 928, Failures: 0, Errors: 0, Skipped: 0` |
| `gestorWeb` | `EXIT=0` | `Tests run: 159, Failures: 0, Errors: 0, Skipped: 0` |

## 16-3 - Expectativa de logro

**Estado:** Corregido con texto por omisión para D3/D4.

La pestaña se muestra únicamente si hay UD en curso y el contexto no corresponde
a una ventana operativa de inscripción. El encabezado usa `Periodo en curso`,
`Proyección`, `Carga actual` y el conteo de reprobadas vigentes que no están en
cursamiento. Al ocultarse la pestaña, el índice del Simulador se ajusta para
evitar que el TabView abra una pestaña incorrecta.

| Prueba | Criterio |
|---|---|
| `AsistenteCurricularV2ResultadoAdapterTest#bloque16ExpectativaSoloSeMuestraDuranteCursamientoSinVentanaOperativa` | La ruta del bean muestra Expectativa sólo durante cursamiento sin proceso operativo y ajusta el índice del Simulador. |

Los paneles ya no exponen contadores internos (`materiasEvaluadas`,
`materiasHabilitadas`, `materiasBloqueadas`, `cargaMaximaNormativa`) ni la lista
de supuestos/códigos G1-G2. Cada escenario comunica únicamente la situación
hipotética, las UD reprobadas vigentes y la explicación legible de sus
restricciones. La tabla por UD conserva la comparación necesaria para decidir.

| Prueba | Criterio |
|---|---|
| `TablaCurricularAsistidaBloque10DTest#vistaConservaTextosYTablaSinPuntosFinales` | Confirma que la vista conserva la advertencia normativa, muestra el resumen legible y no renderiza los contadores técnicos ni `.supuestos`. |

## 16-4 - Proyección de carga académica

**Estado:** Corregido en este commit.

El encabezado de la proyección distingue el periodo objetivo de la situación
académica actual y toma las reprobadas vigentes del resultado V2. Cuando hay
cuatro o más adeudos, cada alternativa muestra una restricción informativa
calculada sobre sus filas reales: no se presenta como prohibición absoluta ni
incluye UD bloqueadas fuera de la propuesta.

La evidencia QA-F de 16-3c queda establecida así: el escenario de acreditación
recalcula las reprobadas de 4 a 3 y comunica qué UD podrá inscribir en la
proyección; el escenario de no acreditación conserva 4 y comunica que solo
podrá inscribir las UD pendientes. Si aplica RN 1.4, se añade la advertencia
de última oportunidad con la clave correspondiente. No se muestran los
contadores internos del motor ni los códigos G1/G2.

| Prueba | Criterio |
|---|---|
| `TablaCurricularAsistidaBloque10DTest#vistaConservaTextosYTablaSinPuntosFinales` | La ruta que renderiza la vista conserva el texto normativo y no presenta contadores técnicos de escenario. |

| Inciso | Estado | Evidencia |
|---|---|---|
| 4a | Corregido | El encabezado usa el periodo objetivo calculado. |
| 4b | Corregido | La etiqueta es “Situación académica actual”; no usa situación proyectada. |
| 4c | Corregido | Las reprobadas pendientes proceden del resultado V2 único. |
| 4d | Corregido | La restricción de regularización se muestra solo con cuatro o más adeudos y no como bloqueo absoluto. |
| 4e / A3 | Corregido | El encabezado se calcula desde las filas visibles; se omiten UD bloqueadas y alternativas con la misma selección se muestran una sola vez. |
| 4f | Corregido | La leyenda distingue “cuando se oferten”; si existe oferta del periodo siguiente se muestra como disponible en esa referencia. |
| 4g | Corregido | Las fichas mantienen textos diferenciados de aporte y consideración. |
| 4h | Corregido | “Recuperar” identifica una baja autorizada y no una reprobación. |

### Regresión 16-4

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Resultado Maven | Surefire literal |
|---|---|---|
| `basegestor` | `EXIT=0` | `Tests run: 928, Failures: 0, Errors: 0, Skipped: 0` |
| `gestorWeb` | `EXIT=0` | `Tests run: 160, Failures: 0, Errors: 0, Skipped: 0` |

### Corrección QA-F y metadatos de despliegue

El fallback histórico de `ConstanciasBean`, `ExpedienteAlumnoBean` y de los
indicadores de resumen de `TablaCurricularAsistidaBean` quedó retirado. Si V2 no
entrega resultado, la vista ya no sustituye sus cifras por el historial
tradicional. El resultado vigente de QA-F es 16 UD y 116 créditos, con el
desglose `10 de 41 obligatorias + 6 de 8 optativas requeridas + 0 adicionales`.
CFCOGEPU tiene 74 en 2026-1 y no pertenece a la lista de reprobadas ni a la
preselección; la tabla anterior que la marcaba como reprobada era evidencia
incorrecta y fue corregida.

El WAR ahora lee `Implementation-Version` y `Implementation-Title` de
`META-INF/MANIFEST.MF`; conserva las propiedades JVM como fallback únicamente
para ejecuciones fuera de WAR. La verificación de empaquetado obtuvo
`Implementation-Version: 6b3395e8` y `Implementation-Title: 20261210_1943`.

La proyección usa el periodo activo cuando existe una ventana operativa, en
lugar de avanzar automáticamente al siguiente periodo. Cuando RN 6.4 está
activa, sus alternativas incluyen también las obligatorias anteriores nunca
inscritas que el motor marca con
`RUTA_REGULARIZACION_NUNCA_INSCRITA`; no se limita la propuesta a las
reprobadas. Sus totales se calculan sobre las mismas filas que se renderizan.

## 16-R3 - RN 6.4 en Motor V2, Simulador y Validación

**Estado:** Corregido. La regla se resuelve en el Motor V2 y se conserva en la
orquestación pública de selección; no depende de una marca visual de la
preselección.

La decisión de elegibilidad se calcula en
`EvaluacionCurricularV2ServiceImpl#aplicarOfertaYPreseleccionBloque3`: con RN
6.4 activa, una obligatoria nunca inscrita de semestre anterior y ofertada se
marca `HABILITADA` con
`RUTA_REGULARIZACION_NUNCA_INSCRITA`; una obligatoria del semestre de referencia
o posterior queda `BLOQUEADA` con el motivo `REZAGO_SEVERO`. La ruta pública
`AsistenteInscripcionServiceImpl#aplicarPreseleccionPeriodoInscripcion` reabre
expresamente las admisibles, y `#simularInscripcion` acepta su selección cuando
cumple los demás límites.

El Simulador presenta el texto oficial N3 como causa principal cuando aplica
RN 6.4:

> Tienes 4 o más unidades reprobadas. En este periodo solo puedes inscribir
> unidades para regularizarte: reprobadas, pendientes por baja y obligatorias
> de semestres anteriores.

En vista gestor se usa tercera persona. Si la unidad además tiene seriación,
ésta aparece como segundo motivo; no sustituye N3 ni se presenta como la causa
principal de la no admisibilidad.

### Evidencia por casos, modo lectura

| Caso | Resultado RN 6.4 / Simulador | Validación |
|---|---|---|
| QA-F | `CFPLLPEI`, `CFSINPDE`, `CFESMPCI` y `CFGEGUBE` son obligatorias de S3, anteriores a la referencia 5, ofertadas y admisibles; no se presentan bloqueadas. | La ruta pública las preselecciona después de las reprobadas y acepta su selección dentro del máximo de 6. |
| REG-09-01 | La referencia es S3; las nunca inscritas de S3 no son admisibles bajo RN 6.4. Sólo se proponen reprobadas con oferta. | El detalle muestra N3 como motivo principal, no una explicación genérica de prerrequisitos. |
| REG-10-02 | La obligatoria de S5 pendiente es admisible porque las obligatorias de S1--S4 están acreditadas. | La selección se acepta conforme a su oferta y máximo aplicable. |
| REG-04-0x y AV-09-0x | Sin una UD de S5 seleccionada, no se concede avance nuevo; se conserva sólo la ruta de regularización. | Las restricciones se atribuyen a RN 6.4; una seriación concurrente se lista después. |

### Pruebas de ruta pública y presentación

| Prueba | Criterio |
|---|---|
| `Bloque3OfertaYPreseleccionRn20261106Test#bloque16Rn64MantieneAdmisibleLaAnteriorYMarcaLaReferenciaConMotivoPropio` | El Motor V2 habilita la obligatoria anterior nunca inscrita y bloquea la del semestre de referencia con motivo RN 6.4. |
| `AsistenteInscripcionPrioridadesTest#bloque16R3SimulacionPublicaAceptaObligatoriaAnteriorAdmisiblePorRn64` | La ruta pública `simularInscripcion` acepta una obligatoria anterior reabierta por RN 6.4. |
| `AsistenteCurricularV2ResultadoAdapterTest#bloque16Rn64MuestraLaCausaDeRegularizacionAntesQueLaSeriacion` | La tabla del Simulador muestra N3 primero y seriación como segundo motivo. |
| `AsistenteCurricularV2ResultadoAdapterTest#bloque16Rn64NoBloqueaLaRutaDeObligatoriaAnteriorNuncaInscrita` | La adaptación de la decisión V2 no convierte una ruta admisible en `Bloqueada`. |
| `AsistenteCurricularV2ResultadoAdapterTest#bloque16Rn64UsaTerceraPersonaEnVistaGestor` | La presentación para gestor conserva el contenido normativo en tercera persona. |

### Regresión 16-R3

Ejecutada sin filtros sobre el commit que contiene esta corrección:

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Resultado Maven | Surefire literal |
|---|---|---|
| `basegestor` | `EXIT=0` | `Tests run: 928, Failures: 0, Errors: 0, Skipped: 0` |
| `gestorWeb` | `EXIT=0` | `Tests run: 159, Failures: 0, Errors: 0, Skipped: 0` |

## Tabla de control 16-7

### Ajuste de presentación posterior a QA-F

Commit: `d3c0be37`, con la actualización de expectativa de prueba en
`dbec1713` y el import requerido en `5f2e189c`. La ruta real de UD prioritarias
ya no renderiza la nota antigua sobre cuatro reprobadas; conserva únicamente el
aviso RN 6.4 cuando aplica. El asistente virtual usa el texto N3 en rezago
severo, los contadores se presentan como “N UD” y las tablas del simulador se
encabezan como “UD de N.º semestre del mapa curricular”.

Regresión posterior al ajuste: `basegestor` 928/0/0/0 y `gestorWeb`
160/0/0/0, ambos sin pruebas omitidas.

*Tabla de estado sustituida por la tabla única al final de este anexo.*

## Estado previo a 16-3

*Tabla de estado sustituida por la tabla única al final de este anexo.*

### Revisión del supuesto `gestorWeb 159/0/0/1`

El resumen literal actual de `mvn -q clean test` es `Tests run: 159, Failures: 0,
Errors: 0, Skipped: 0`, tanto en `TestSuite.txt` como en
`TEST-TestSuite.xml`. Por tanto no existe actualmente una prueba omitida que
corregir o eliminar. El `Skipped: 1` de los anexos intermedios provino de la
agregación de reportes generados durante una ejecución anterior, no del resumen
Surefire de la suite limpia; se corrigen aquí esos registros históricos.

No se considera `@Ignore` de clases de integración manual una prueba omitida de
la suite: esas clases no se descubren en el `TestSuite` ejecutado y no forman
parte del total literal. No se modificaron ni se desactivaron pruebas para
obtener el cero.

## Corrección QA-F posterior al despliegue

### Situación académica y asistente virtual

La ruta real de `tablaCurricularAsistida.xhtml` usa los getters de
`TablaCurricularAsistidaBean` para el anillo, el Resumen global y el panel del
Asistente virtual. Esos getters ahora toman los agregados raíz de
`ResultadoEvaluacionCurricularV2DTO`: UD acreditadas, total de UD del plan,
créditos acreditados, créditos totales y adeudos vigentes. El contador del
panel ya no suma filas históricas duplicadas. La prueba
`ResumenAvanceCurricularV2ConsumidoresTest#situacionYMapaConsumenElMismoResumenV2`
falla si reaparecen los valores 27/182/340 o 5 adeudos y verifica 16/116/390 y
4 adeudos en la ruta del bean.

El faltante de créditos se calcula como `creditosTotalesPlan -
creditosAcreditados`; para QA-F corresponde a 274. También se eliminó el
formato técnico `4-UD` de las viñetas de la vista.

### Data-build

`BaseBean#getDataBuild` lee ahora `/META-INF/MANIFEST.MF` mediante
`ServletContext#getResourceAsStream`, evitando el manifiesto de una librería de
WildFly. La prueba `ConstanciasBeanBloque10Test#dataBuildLeeLaIdentidadDelManifestDelWar`
verifica la fuente y los atributos `Implementation-Version` e
`Implementation-Title`; el valor `sin-identificar-sin-fecha` no es válido.

### Proyección y Simulador

Las decisiones V2 con motivo `RUTA_REGULARIZACION_NUNCA_INSCRITA` se presentan
como `Regularizar`, no como `Avanzar`. La restricción de la proyección conserva
concordancia gramatical para una o varias UD reprobadas. Las consideraciones
son: “Menos UD al mismo tiempo: más tiempo para cada una.” para la alternativa
reducida y “Más UD al mismo tiempo: mayor carga de trabajo; considera tu
disponibilidad.” para la intensiva. El pie de `Recuperar` solo se renderiza si
alguna fila visible tiene esa finalidad.

Estas correcciones quedan pendientes de confirmación visual en el despliegue;
no se marca como conformidad de pantalla hasta comprobar QA-F en la ruta real.

## Corrección posterior: conciliación de Situación, asistente y simulador

La ruta de Situación académica ahora consume también el desglose publicado en
`ResultadoEvaluacionCurricularV2DTO`; no vuelve a calcular obligatorias ni
optativas desde el historial. El contrato expone obligatorias acreditadas y
requeridas, optativas requeridas acreditadas y optativas adicionales. Esto evita
la salida 22/67/152 o 0/0 cuando el resultado V2 disponible es 16/53/116/390.

El asistente calcula los créditos faltantes como total del plan menos créditos
acreditados y presenta las pendientes ofertadas a partir de las decisiones V2.
Las viñetas usan `UD` como texto separado, sin el formato técnico `4-UD`. En
rezago severo, el aviso del Simulador usa la explicación de RN 6.4 y no el aviso
genérico de UD sin oferta.

En duplicados de una misma UD publicada en B1 y B2, la fila B2 refleja el estado
histórico de B1 y, si B1 está seleccionada, muestra “Ya seleccionada en B1” y
queda no seleccionable. La Proyección oculta “Qué considerar” cuando solo existe
una alternativa; el pie de Recuperar permanece condicionado a que exista una
fila con esa finalidad.

La comprobación de build sigue leyendo el manifiesto propio del WAR mediante
`ServletContext#getResourceAsStream`; no utiliza el manifiesto de una librería
de WildFly.

Regresión de esta corrección:

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 928, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 160, Failures: 0, Errors: 0, Skipped: 0
```

La confirmación final de los valores visibles en QA-F requiere recompilar y
desplegar este commit; no se ejecutaron escrituras ni se incluyeron datos
personales en el reporte.

## Pendiente 1 del relevo — Situación académica: identidad curricular en el resultado V2

**Estado:** Pendiente de validación en pantalla (no se marca "Corregido" hasta que el usuario lo confirme).

**Causa (verificada en modo lectura).** En el plan de QA-F, cada una de las 13
optativas se publica con dos `id_programa`, uno por bloque (B1/B2). El plan
tiene 41 obligatorias y 26 programas de optativa: 67 `id_programa`. El
universo del mapa que recibe el Motor V2 tiene una fila por `id_programa`, y
`normalizarUnidades` solo fusiona filas con el mismo `id_programa`. Por eso:

- las 6 optativas acreditadas se contaban dos veces: 10 + 12 = 22 UD y
  10×8 + 12×6 = 152 créditos; "8 de 8" requeridas y "4" adicionales salían de 12;
- el total del plan era el tamaño del universo (67);
- "obligatorias 0 de 0": el adaptador nunca llenaba
  `idsObligatoriasRequeridasEgreso`, así que RN 9.4 publicaba 0/0;
- el contador N4 de la ruta real también duplicaba las reprobadas publicadas en
  ambos bloques (por ejemplo PRINVEST): AV-04-02 daba 5, REG-06-02 y REG-06-03
  daban 2 y REG-04-02 daba 6.

El % del anillo y los créditos del Simulador no venían del DTO V2, sino de
`contexto.porcentajeCreditosCompletados` / `contexto.creditosAcumulados`.

**Corrección.**

- `EvaluacionCurricularV2ServiceImpl`: la identidad curricular es la clave
  dentro del plan (`obtenerIdentidadCurricular`). Se aplica igual en las UD
  acreditadas, los créditos, el requisito optativo RN 7.1, los adeudos vigentes
  (N4, que también activa RN 6.4) y los adeudos en revisión.
  Las decisiones siguen siendo por `id_programa`, porque cada fila de oferta
  B1/B2 conserva la suya.
- **Total del plan (decisión del usuario, 10-12-2026):** obligatorias del plan
  más optativas requeridas (RN 7.1: 8). QA-F: 41 + 8 = 49. El 53 de anexos
  anteriores no se puede derivar del plan: hay 54 claves distintas y 67
  `id_programa`.
- **Avance contra el plan:** las UD acreditadas y los créditos cuentan las
  optativas hasta el requisito (8). Una optativa adicional (RN 7.1.1) no
  incrementa el requisito; se informa aparte en el desglose. Con esto el
  crédito V2 coincide con el cálculo heredado en los 18 casos consultados.
- `ContextoEvaluacionCurricularV2AdapterImpl`: con el mapa completo, llena
  `idsObligatoriasRequeridasEgreso` con una obligatoria por clave del plan
  (QA-F: 41).
- `tablaCurricularAsistida.xhtml`: el anillo y el Simulador ("Créditos del
  Programa educativo", "Créditos acumulados" y "% acumulado") leen
  `porcentajeCreditosResumenV2`, `creditosAcreditadosResumenV2` y
  `creditosTotalesResumenV2`.

**Pruebas por ruta real (fallan con el comportamiento anterior):**

| Prueba | Criterio |
|---|---|
| `IdentidadCurricularResumenV2Test#optativaPublicadaEnAmbosBloquesCuentaUnaVezEnTodoElResumen` | Fachada del Asistente con adaptador y motor reales. Una optativa acreditada y otra reprobada, cada una con dos `id_programa`: 3 UD, 22 créditos, total 7, obligatorias 2 de 4, 1 optativa, 2 adeudos. Antes daba 4 UD. |
| `IdentidadCurricularResumenV2Test#cuatroAdeudosConDuplicadoDeBloqueNoActivanRezagoSevero` | Tres UD distintas con adeudo, una de ellas en B1 y B2: 3 adeudos y RN 6.4 no aplica. Antes daba 4. |
| `IdentidadCurricularResumenV2Test#optativasAdicionalesNoSumanAlAvanceContraElPlan` | 9 optativas acreditadas: 8 cuentan para el avance y 1 es adicional. |
| `SituacionAcademicaIdentidadCurricularTest#anilloResumenGlobalYSimuladorUsanElResultadoV2SinDuplicarBloques` | Ruta del bean (`cargarResultadoEvaluacionV2` → getters del XHTML) con valores heredados distintos en el contexto. |
| `SituacionAcademicaIdentidadCurricularTest#vistaNoLeeCreditosNiPorcentajeDelContextoHeredado` | El XHTML ya no lee créditos ni % del contexto heredado. |

**Evidencia en modo lectura** (programa de verificación fuera del repositorio:
`obtenerContextoAsistido` → `AsistenteCurricularV2Facade.evaluarSombra`, sesión
MySQL `READ ONLY`, ids solo por variable de entorno):

| Caso | Antes (572b2925) UD / total / créditos / obl / opt / adic / adeudos / ref | Después | Esperado |
|---|---|---|---|
| QA-F | 22 / 67 / 152 / 0 de 0 / 12 / 4 / 4 / 5 | 16 / 49 / 116 / 10 de 41 / 6 / 0 / 4 / 5 | 16 / 49 / 116 / 10 de 41 / 6 / 0 / 4 / 5 |

| Control de no regresión | Esperado | Antes | Después |
|---|---|---|---|
| Referencia REG-04-02, AV-01-01, AV-03-02, REI-02-02 | 5 | 5 | 5 |
| Referencia REG-06-02, REG-06-03, REG-09-01, REG-09-03 | 3 | 3 | 3 |
| Referencia REG-09-02 | 3 | Requiere dato (sin variable) | Requiere dato |
| Referencia REG-10-02 | 7 | 7 | 7 |
| Referencia QA-F | 5 | 5 | 5 |
| N4 AV-04-02 | 3 | 5 | 3 |
| N4 REG-06-02 / REG-06-03 | 1 / 1 | 2 / 2 | 1 / 1 |
| N4 REG-04-02 | 5 | 6 | 5 |
| N4 QA-F | 4 | 4 | 4 |
| Preselección QA-F | BAIDOCUM, CFPLLPEI, CFSINPDE, CFESMPCI, CFGEGUBE | Igual | Igual |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 931, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 162, Failures: 0, Errors: 0, Skipped: 0
```

**Pendiente relacionado (siguiente commit):** el resumen por tipo del Mapa
("Créditos de UD obligatorias … · optativas 24 de 48") lo recalcula
`MallaCurricularAlumnoBean#acumularCreditos`. Toma como optativas requeridas
las 8 primeras claves en el orden de la malla, no las que acreditó el
estudiante. Es otra causa y se corrige aparte.

### Pendiente 1 — Mapa: créditos por tipo desde el resultado V2

**Estado:** Pendiente de validación en pantalla.

**Causa.** "Créditos acumulados del programa" del Mapa ya leía el DTO V2, así
que mostraba 152 por la duplicación B1/B2 corregida en el commit anterior. El
desglose "Créditos de UD obligatorias … · optativas …" lo recalculaba
`MallaCurricularAlumnoBean#acumularCreditos`. Para las optativas reservaba
las 8 primeras claves en el orden de la malla y solo contaba las acreditadas
que estuvieran en ese grupo. En QA-F daba "24 de 48", aunque hay 6 optativas
acreditadas (36).

**Corrección.** `ResultadoEvaluacionCurricularV2DTO` publica los créditos de
obligatorias (acreditados y del plan) y de optativas requeridas (acreditados
hasta el requisito y del plan), con la misma identidad curricular.
`getResumenCreditosPorTipo` los usa cuando hay resultado V2; el cálculo local
queda solo como respaldo sin V2.

| Prueba | Criterio |
|---|---|
| `IdentidadCurricularResumenV2Test#optativaPublicadaEnAmbosBloquesCuentaUnaVezEnTodoElResumen` | Créditos por tipo: obligatorias 16 de 32; optativas 6 de 18, sin duplicar B1/B2. |
| `MapaCreditosPorTipoV2Test#resumenPorTipoDelMapaUsaLosCreditosDelResultadoV2` | Con el desglose heredado 80/334 y 24/48 en el bean, el Mapa muestra 80/334 y 36/48 del resultado V2. |

**Evidencia en modo lectura:**

| Caso | Créditos acumulados | Obligatorias | Optativas |
|---|---|---|---|
| QA-F | 116 / 390 | 80 de 334 | 36 de 48 |
| REG-04-02 | 162 / 340 | 120 de 292 | 42 de 48 |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 931, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 163, Failures: 0, Errors: 0, Skipped: 0
```

### Decisión D9 (confirmada por el usuario, 10-12-2026) — para informar a las áreas

Las optativas adicionales (RN 7.1.1) **no suman** al avance curricular ni al
total del plan (RN 7.1.1 y 9.4). El avance cuenta las obligatorias y las
optativas acreditadas **hasta el requisito de 8**. Las adicionales se muestran
aparte en el desglose ("UD optativas adicionales"). El total del plan es
obligatorias + 8 optativas requeridas (QA-F: 41 + 8 = 49). Con este criterio, los
créditos V2 coinciden con el cálculo heredado en los 18 casos consultados.

Complemento de no regresión: REG-09-02 (variable recibida) → semestre de
referencia **3**, el valor esperado.

## Pendiente 2 del relevo — Nombre del estudiante en vista de estudiante

**Estado:** Pendiente de validación en pantalla.

**Causa.** El menú abre el Mapa, el Asistente y el Historial con GET
(`6bdbfe42`). La vista de estudiante ya no pasa por
`configurarAlumnoSesion(persona, …)`, que era el que tomaba el nombre de la
persona. `configurarAlumnoSesion(usuarioSession)` deja el nombre vacío a
propósito (la cuenta es la matrícula), y `resolverNombreObjetivo` devolvía
"Nombre no disponible".

**Corrección.** `TrayectoriaAcademicaContextoBean#resolverNombreObjetivo(UsuarioSessionDTO)`:

- en vista de estudiante, si falta el nombre, lo obtiene de la persona
  autenticada (`PersonaService#buscarPorId`), solo cuando la persona objetivo
  es la autenticada;
- en vista gestor, solo usa el estudiante consultado (`configurarConsultaGestor`)
  y nunca consulta ni muestra el nombre del gestor.

El Mapa, el Asistente y el Historial de estudiante (`constancias.xhtml`) usan
esta resolución. El Hub y el Historial de gestor (`constanciasAdmin.xhtml`) ya
mostraban la persona consultada (`expedienteAlumnoBean.personaDTO` /
`historial.nombre`) y no cambian.

| Prueba | Criterio |
|---|---|
| `NombreEstudianteContextoTest#estudianteSinPersonaConfiguradaObtieneSuNombreDeLaPersonaAutenticada` | Estudiante tras `configurarAlumnoSesion(usuario)`: nombre de la persona autenticada. |
| `NombreEstudianteContextoTest#gestorMuestraElNombreDelEstudianteConsultadoYNuncaElPropio` | Gestor: nombre del consultado; no se consulta la persona del gestor. |
| `NombreEstudianteContextoTest#gestorSinEstudianteConsultadoNoRecibeSuPropioNombre` | Gestor sin nombre del consultado: texto por omisión, nunca el del gestor. |
| `NombreEstudianteContextoTest#mapaAsistenteEHistorialUsanLaResolucionConUsuarioAutenticado` | Las tres vistas usan la resolución con usuario autenticado. |

`TrayectoriaAcademicaContextoBeanBloque11DTest` solo agrega el cast
`(String) null`, por la nueva sobrecarga; su criterio no cambia.

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 931, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 167, Failures: 0, Errors: 0, Skipped: 0
```

## Pendiente 3 del relevo — Proyección: restricción por alternativa

**Estado:** Pendiente de validación en pantalla.

**Causa.** `getRestriccionProyeccion` contaba como reprobadas todas las filas
con finalidad "Regularizar". Desde `572b2925` esa finalidad incluye también las
obligatorias anteriores nunca inscritas (`RUTA_REGULARIZACION_NUNCA_INSCRITA`).
QA-F (modo lectura): las tres alternativas llevan BAIDOCUM como única
reprobada, más 2, 3 y 4 obligatorias de 3.º; de ahí "3 de 4", "4 de 4" y
"5 de 4".

**Corrección.** Solo cuentan las filas reprobadas (por clave, una vez aunque
estén en B1 y B2). Las obligatorias anteriores se mencionan aparte.

| Alternativa QA-F | Texto nuevo (estudiante) |
|---|---|
| Reducida | Restricción: solo puedes inscribir UD para regularizar; 1 UD de 4 UD reprobadas está disponible en el periodo objetivo. Además, la alternativa incluye 2 UD obligatorias de semestres anteriores. |
| Balanceada | … 1 UD de 4 UD reprobadas está disponible … Además, la alternativa incluye 3 UD obligatorias de semestres anteriores. |
| Intensiva | … 1 UD de 4 UD reprobadas está disponible … Además, la alternativa incluye 4 UD obligatorias de semestres anteriores. |

En vista gestor: "Restricción: el estudiante solo puede inscribir UD para regularizar; …".

| Prueba | Criterio |
|---|---|
| `ProyeccionRestriccionReprobadasTest#cuentaSoloReprobadasPresentesYMencionaAparteLasObligatoriasAnteriores` | Alternativa de QA-F con BAIDOCUM y 4 obligatorias anteriores: "1 UD de 4 … está disponible" y la mención de 4 obligatorias. Antes: "5 UD de 4". |
| `ProyeccionRestriccionReprobadasTest#alternativaReducidaSinReprobadaNoLaCuentaYGestorEnTerceraPersona` | Sin reprobada: "0 UD de 4", en tercera persona. Antes: "3 UD de 4". |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 931, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 169, Failures: 0, Errors: 0, Skipped: 0
```

## Pendiente 4 del relevo — Simulador: acción de obligatorias anteriores y fila B2

**Estado:** Pendiente de validación en pantalla.

**Causas (verificadas en modo lectura con QA-F):**

1. La acción "Revisa el motivo de bloqueo y regulariza la condición requerida."
   viene del texto heredado de `AsistenteInscripcionServiceImpl` para UD
   bloqueadas por el cálculo heredado. La decisión V2 de esas obligatorias es
   `HABILITADA` con `RUTA_REGULARIZACION_NUNCA_INSCRITA`.
2. BAIDOCUM B2 mostraba el detalle N3. El historial se asocia a un solo
   `id_programa` (el de B1), así que la fila B2 llegaba como "No inscrita". El
   motor la trataba como optativa nueva y la bloqueaba por RN 6.4
   (`REZAGO_SEVERO_SOLO_REGULARIZACION`).

**Corrección:**

- Motor V2 (`consolidarEstadoPorIdentidadCurricular`): las filas de la misma
  clave comparten el estado curricular de la fila con historial (acreditada,
  adeudo vigente, baja o en curso). Los conteos siguen siendo por identidad, y
  los resultados reprobatorios informativos no se duplican.
- Bean: para una decisión V2 habilitada con `RUTA_REGULARIZACION_NUNCA_INSCRITA`,
  la acción es "Inclúyela en tu carga de regularización." (gestor: "Se sugiere
  incluirla en la carga de regularización del estudiante.").
- La casilla B2 ya estaba deshabilitada mientras B1 estuviera marcada ("Ya
  seleccionada en B1", `isSeleccionableEnSimulador`). Ahora tiene prueba
  explícita, y se libera al desmarcar B1.
- **Preselección modificable (RN 4.2):** las reprobadas y obligatorias
  anteriores preseleccionadas siguen siendo seleccionables/desmarcables. La
  validación final aplica 4.1 (mínimo) y 4.2 e (no omitir anteriores para
  inscribir UD nuevas).

**Evidencia QA-F (modo lectura):**

| UD | Antes | Después |
|---|---|---|
| BAIDOCUM B1 | Habilitada: REPROBACION_ACUMULADA, OPTATIVA_REQUERIDA_SIN_SUSTITUCION | Igual |
| BAIDOCUM B2 | Bloqueada: REZAGO_SEVERO_SOLO_REGULARIZACION (N3) | Habilitada: mismos motivos que B1 |
| CFPLLPEI y otras S3 | Acción "Revisa el motivo de bloqueo…" | "Inclúyela en tu carga de regularización." |

**No regresión** (19 casos, modo lectura): las referencias (5/3/7), N4
(AV-04-02 = 3, REG-06-02 = 1, REG-06-03 = 1, REG-04-02 = 5, QA-F = 4), los
resúmenes del pendiente 1 y la preselección de QA-F no cambian.

| Prueba | Criterio |
|---|---|
| `IdentidadCurricularResumenV2Test#filaGemelaDeOtroBloqueCompartePermisoDeRegularizacionConRn64` | Reprobada con historial en B1 y fila B2 "No inscrita": B2 no queda bloqueada por RN 6.4 y comparte motivos. Fallaba antes. |
| `SimuladorRegularizacionBloquesTest#obligatoriaAnteriorAdmisibleSugiereIncluirlaEnLaCargaDeRegularizacion` | Acción de estudiante y gestor. Fallaba antes (texto heredado). |
| `SimuladorRegularizacionBloquesTest#filaB2QuedaDeshabilitadaMientrasB1EsteMarcadaYSeLiberaAlDesmarcar` | Confirmación del comportamiento existente. |
| `SimuladorRegularizacionBloquesTest#preseleccionDeRegularizacionEsModificable` | Confirmación RN 4.2. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 932, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 172, Failures: 0, Errors: 0, Skipped: 0
```

## Validación de 169bb149 — Punto 1: textos de oferta y perspectiva gestor

**Estado:** Pendiente de validación en pantalla.

| Texto | Causa | Corrección |
|---|---|---|
| "Inclúyela en tu carga cuando tenga oferta." en BAIDOCUM B1, que sí está ofertada | `AsistenteCurricularV2ResultadoAdapter` (y el texto heredado de `AsistenteInscripcionServiceImpl`) lo usaban para todo adeudo, sin ver la oferta | Ofertada: «Inclúyela en tu carga de regularización.» / gestor «Se sugiere incluirla en la carga de regularización del estudiante.». Sin oferta: «… cuando tenga oferta.» |
| Gestor: "Se sugiere incluirla en tu carga cuando tenga oferta." | `adaptarAccionSugeridaGestor` no adaptaba "tu carga" | Se adaptan "en tu carga de regularización", "en tu carga cuando tenga oferta", "en tu carga mínima" y "en tu carga" |
| Gestor, Asistente virtual (Resumen técnico): "…la incluya en su carga cuando tenga oferta." | Texto fijo | Con oferta: "se sugiere incluirla en la carga de regularización del estudiante." |
| Gestor, Proyección intensiva: "…dentro de tu límite." | "Qué aporta" y "Qué considerar" salen del escenario en segunda persona | `adaptarTextoProyeccionGestor` lo pasa a tercera persona en las tres cargas |
| Pie "En todas las propuestas, si tienes 4 o más…" | Se mostraba siempre | Con RN 6.4 vigente se omite (la restricción está en cada alternativa); sin 6.4 se conserva, en tercera persona para gestor |
| BAIDOCUM B2: estilo del estatus histórico y detalle | El texto venía de B1, pero el estilo y el motivo eran los de la fila B2 | Estilo de B1 («No acreditada» en rojo) y detalle «Misma UD seleccionada en el bloque 1; se regulariza una sola vez.» mientras B1 esté marcada |

Alcance de la revisión "tu/tienes" en gestor: los textos señalados y la
cadena de `adaptarAccionSugeridaGestor` / `adaptarTextoProyeccionGestor`. No es
un barrido de todos los textos de la vista; eso queda en 16-6.

| Prueba | Criterio |
|---|---|
| `TextosOfertaYPerspectivaGestorTest#adeudoOfertadoSugiereCargaDeRegularizacionYSinOfertaEsperaLaOferta` | Adaptador V2: con oferta y sin oferta. |
| `TextosOfertaYPerspectivaGestorTest#accionesDeVistaGestorNoUsanSegundaPersona` | Tres acciones en tercera persona. |
| `TextosOfertaYPerspectivaGestorTest#proyeccionEnVistaGestorUsaTerceraPersonaYPieSeOmiteConRn64` | "Qué aporta" en gestor; pie omitido con 4 adeudos y conservado con 2. |
| `TextosOfertaYPerspectivaGestorTest#filaB2MarcadaEnB1UsaEstiloYDetalleDeLaMismaUd` | Estilo y detalle de B2. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 932, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 176, Failures: 0, Errors: 0, Skipped: 0
```

## Validación de 169bb149 — Punto 2: Hub gestor (Situación del estudiante)

**Estado:** Pendiente de validación en pantalla.

| Indicador | Antes | Causa | Ahora |
|---|---|---|---|
| UD prioritarias | 6 | Contaba decisiones V2 por `id_programa`. QA-F (modo lectura): BAIDOCUM B1/B2, PECRITIC B1/B2, CFCRVPUB y CFDEPUBL | **4**: UD distintas por clave del plan. La decisión V2 publica ahora `clave` (dato, sin cambio de lógica). PECRITIC también está en ambos bloques, por eso no son 5 |
| Resumen académico "Unidades didácticas: 21" | 21 | `historial.getTotal()`: participaciones cursadas del historial | «UD acreditadas: 16 de 49» desde `ResultadoEvaluacionCurricularV2DTO` (fuente única). Sin V2 se conserva «Unidades didácticas cursadas» |
| "Carga máxima evaluada: 6 UD" | 6 UD | Correcto. Sale de `cargaMaximaFuturaSombra` del motor V2 (`determinarSituacionAcademica`): 6 con situación irregular y 8 regular, RN 4.2 (carga máxima) | Etiqueta «Límite de carga del periodo» y nota: «RN 4.2: 8 UD con situación regular y 6 UD con situación irregular. La propuesta de carga puede ser menor según la oferta y las restricciones.» La intensiva de QA-F tiene 5 UD porque solo hay 5 admisibles ofertadas (1 reprobada + 4 obligatorias anteriores) |

**No regresión** (el motor cambió solo para publicar la clave): los 19 casos en
modo lectura dan resultados idénticos a la corrida de `169bb149` (resumen,
adeudos, referencia, créditos por tipo y preselección).

| Prueba | Criterio |
|---|---|
| `HubResumenIdentidadCurricularTest#prioritariasPorClaveYResumenAcademicoDesdeV2` | Decisiones reales de QA-F (6): 4 prioritarias; «16 de 49»; «6 UD». |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 932, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 177, Failures: 0, Errors: 0, Skipped: 0
```

## Validación de 169bb149 — Punto 3: Asistente virtual (16-6)

**Estado:** Pendiente de validación en pantalla.

**Causas:**

- "0 ofertadas": `getUdPendientesRegistroOfertadasDiagnosticoV2` filtraba con
  `esFilaRegularizacion`, que compara la prioridad con "Regularización"
  exacto. Desde P-7 las etiquetas son "Regularización (reprobada)" y
  "Pendiente (nunca inscrita)", así que nunca coincidía.
- "4 de semestres previos" venía del contador heredado
  `pendientesPlan.pendientesRegistroSemestresPrevios`, sin cruzarlo con la
  oferta ni con V2.
- La causa principal anteponía la seriación a la RN 6.4.

**Corrección:**

- `calcularPendientesRegistroV2`: por clave del plan, desde las decisiones V2 y
  el mapa del plan, cuenta reprobadas vigentes (`REPROBACION_ACUMULADA`),
  pendientes por baja (`BAJA_PARCIAL`) y obligatorias nunca inscritas de
  semestres anteriores a la referencia, cada una con oferta o sin ella.
  QA-F: «8 UD pendientes de registro: 5 ofertadas en este periodo (1 reprobada
  y 4 obligatorias de semestres anteriores) y 3 sin oferta.» El detalle
  emergente lista la clave y la categoría.
- Causa principal: RN 6.4 (texto N3) > RN 4.2 e («Antes de inscribir UD
  nuevas, debes incluir las obligatorias pendientes de semestres anteriores») >
  seriación > regularización. La RN 6.1 se informa en el Simulador.
- Gestor en tercera persona: N3 de gestor; «Al estudiante le faltan 274 créditos
  requeridos para concluir su programa educativo.»; la narrativa adapta
  «Inclúyela/Inclúyelas» y «Te faltan». Se retiró «4-UD» también del bloque
  alterno de la vista.

| Prueba | Criterio |
|---|---|
| `AsistenteVirtualPendientesV2Test#pendientesDeRegistroDesdeDecisionesV2PorClave` | Configuración de QA-F (claves e ids reales, B1/B2): texto esperado y 274 créditos. |
| `AsistenteVirtualPendientesV2Test#causaPrincipalSigueLaPrioridadNormativaYGestorEnTerceraPersona` | 6.4 sobre 4.2 e; tercera persona en gestor. |
| `AsistenteVirtualPendientesV2Test#narrativaGestorNoConservaImperativosDeSegundaPersona` | Factores de atención adaptados a gestor. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 932, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 180, Failures: 0, Errors: 0, Skipped: 0
```

## Validación de 169bb149 — Punto 4: aviso único y reprobaciones del Historial

**Estado:** Pendiente de validación en pantalla.

- **"Parte de esta información está en actualización."** aparecía en Resumen
  actual y en Resumen global. Ahora sale una vez, en el primer bloque de
  Situación académica.
- **Historial (estudiante y gestor), Bloque 14 punto 3.4:** "Reprobadas: 4"
  mostraba los adeudos vigentes. Ahora se muestran por separado
  «Reprobaciones históricas» (`resultadosReprobatoriosInformativos` del
  resultado V2, que no duplica intentos de UD publicadas en B1/B2) y «UD con
  adeudo vigente» (`adeudosVigentes`, N4). Las etiquetas son texto de la vista;
  no se agregaron llaves al catálogo de la BD (modo sombra, sin escrituras).

| Caso (modo lectura) | Reprobaciones históricas | UD con adeudo vigente | Referencia |
|---|---:|---:|---|
| QA-F | 5 | 4 | Exportación oficial: 5 reprobadas; CFCOGEPU regularizada |
| QA-B | 3 | 0 | Oráculo del Bloque 14, 3.4: 3 históricas y 0 vigentes |

| Prueba | Criterio |
|---|---|
| `HistorialReprobacionesSeparadasTest#historialEstudianteYGestorSeparanHistoricasDeVigentes` | Getters de ambos beans (5 / 4) y etiquetas en ambas vistas. |
| `HistorialReprobacionesSeparadasTest#avisoDeInformacionParcialSaleUnaVezEnSituacionAcademica` | Una sola aparición del aviso. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 932, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 182, Failures: 0, Errors: 0, Skipped: 0
```

## 16-M — N6 y N7 (diagnóstico en modo lectura)

### N6 — Total de créditos del plan

**Estado:** Corregido por commits previos; falta validación en pantalla con REG-04-02.

`MallaCurricularAlumnoBean#getCreditosPlanTotal` usa
`AsistenteInscripcionContextoDTO#getCreditosTotalesPlan`, que sale de
`rel_creditos_totales_por_plan`. "Créditos acumulados" sale del resultado V2
(`b9f4dece`, `888ec774`). REG-04-02 en modo lectura: **162 / 340** (antes
"162 / 366"). El caso "154 / 372" del documento del Mapa no tiene variable
de entorno: queda como "Requiere dato".

### N7 — Estatus del Mapa sin respaldo en el historial (AV-01-01)

**Estado:** Requiere dato (no se cambió código).

El documento usa abreviaturas (EEE, EFDC, EH, EFDP, EHM) que no existen como
`cve_programa`. Las claves del plan de AV-01-01 que corresponden por nombre
tienen participación con **acta cerrada** y calificación aprobatoria en
`rel_grupo_participante`:

| Clave probable | Periodo | Calificación | Acta |
|---|---|---:|---|
| EMTEEENS | 2024-1 | 64 | Cerrada |
| EMFUDCAL | 2025-1 | 83 | Cerrada |
| EMFUDPRO | 2025-1 | 86 | Cerrada |
| EMHEBEGO | 2025-1 | 88 | Cerrada |
| EMHIMATE | 2024-1 / 2025-1 | 59 / 100 | Cerradas (regularizada por recursamiento, no por REC) |

Con la fuente vigente, el Mapa no inventa el estatus. Para cerrar N7 se
requiere: (a) la correspondencia exacta abreviatura → clave del documento y
(b) la fuente de la exportación oficial del Historial donde no aparecen. Si la
exportación filtra por constancia u otro criterio, se reporta la diferencia de
fuentes; no se oculta un acreditado con acta cerrada.

## Asistente virtual gestor desde la ruta V2 del periodo (a–e)

**Estado:** Pendiente de validación en pantalla (QA-F y REG-06-02).

Las tres pestañas del Asistente virtual gestor y los "Puntos para orientar"
del Hub se construyen ahora por estudiante, con la misma fuente que el
Simulador y el Hub: decisiones V2 del periodo + mapa del plan
(`calcularPendientesRegistroV2`), por clave del plan y en orden de
preselección, semestre y clave. No hay claves, cifras, semestres ni periodos
fijos en el código.

| Pestaña | Antes (QA-F) | Ahora (resultado para QA-F) |
|---|---|---|
| a) Mensaje sugerido (al estudiante, 2.ª persona) | "…4 unidades… pendientes por regularizar (BAIDOCUM). Te sugerimos registrarlas en cuanto tengan oferta y, después, completar tu carga…" + viñetas genéricas | «Apreciable estudiante: tienes 4 unidades didácticas reprobadas, por lo que en 2027-1 solo puedes inscribir unidades para regularizarte. Te sugerimos inscribir BAIDOCUM (reprobada, con oferta en este periodo) y las obligatorias de semestres anteriores CFPLLPEI, CFSINPDE, CFESMPCI y CFGEGUBE, sin exceder 6 UD. CFCRVPUB, CFDEPUBL y PECRITIC no tienen oferta en este periodo; inscríbelas en cuanto se oferten.» Viñetas sólo si aplican (UD en curso, bloqueos por seriación) |
| b) Paquete de evidencia | "UD prioritarias: 1 (BAIDOCUM)" | «UD prioritarias: 4 (BAIDOCUM, CFCRVPUB, CFDEPUBL, PECRITIC). UD de regularización con oferta: 5 (BAIDOCUM, CFPLLPEI, CFSINPDE, CFESMPCI, CFGEGUBE)» (mismo cálculo que el Hub: `IdentidadCurricularV2Util.prioritariasPorClave`) |
| c) Regla aplicada | "RN-6.3 y RN-4.2 d… completar la carga… semestre 5; puedes ajustarla…" | «RN 6.4: con 4 o más UD reprobadas, el estudiante solo puede inscribir UD de regularización (…). RN 4.2 e: las obligatorias anteriores nunca inscritas van antes que cualquier UD nueva. Carga máxima: 6 UD (RN 4.2). La preselección propone BAIDOCUM y 4 obligatorias de 3.er semestre; el estudiante puede ajustarla dentro de estas restricciones. No se detectan bloqueos por seriación.» |
| d) Hub, Puntos para orientar | "Verifica la UD antecedente…" sin bloqueos; "UD prioritarias para regularización o recuperación" | Restricción RN 6.4 con la cifra del estudiante; la viñeta de seriación sólo si alguna UD está bloqueada por su antecedente; «Orienta al estudiante para atender primero las 4 UD prioritarias de regularización o recuperación: BAIDOCUM, CFCRVPUB, CFDEPUBL y PECRITIC.» |
| e) Historial | "Total" bajo "Aprobadas"; etiquetas con ":" | Fila de cinco indicadores en `col-md-2`; etiquetas sin ":", como las del catálogo (`tbl_textos_sistema`) |

**Plantillas (cada frase sólo si su condición se cumple):**

- Mensaje sugerido: 6.4 → cifra, periodo y restricción; sin 6.4 con adeudos → «tienes {n} … pendientes de regularizar»; sugerencia con reprobadas, pendientes por baja y anteriores ofertadas, y (sin 6.4) «y, después, {otras preseleccionadas}», «sin exceder {carga} UD»; adeudos sin oferta.
- Regla aplicada: prioridad RN 6.4 > 4.2 e > 6.3, más la carga máxima (RN 4.2), el resumen de la preselección por tipo y semestre, y la seriación (bloqueos listados o «No se detectan bloqueos por seriación»). La RN 6.1 no tiene señal propia en el resultado V2 de la vista y se informa en el Simulador.
- El Mensaje sugerido está dirigido al estudiante: se excluye de la verificación de segunda persona.

| Prueba | Criterio |
|---|---|
| `AsistenteVirtualGestorPerfilesTest#textosGestorSeConstruyenConLosDatosDelEstudiante` (3 perfiles: RN 6.4 tipo QA-F; un adeudo sin 6.4 tipo REG-06-02; regular sin adeudos) | Mensaje, evidencia y regla exactos por perfil; ninguna clave de otro perfil; Regla aplicada sin "puedes"; sin "Concluye…" sin UD en curso. |
| `HubResumenIdentidadCurricularTest#prioritariasPorClaveYResumenAcademicoDesdeV2` | Puntos para orientar con 6.4, sin seriación inexistente, prioritarias como frase. |
| `HistorialReprobacionesSeparadasTest` | Etiquetas sin ":". |

Pruebas previas ajustadas a las reglas condicionales (sin perder cobertura):
- `AsistenteVirtualGestorBloque11ETest`: 5 pendientes sin UD en curso → 0 viñetas genéricas; cursamiento con 5 → sólo «Prepara la reinscripción…».
- `HubTrayectoriaOrientacionV2Test`: agrega una UD bloqueada por seriación para conservar la viñeta de antecedente.

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 932, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 185, Failures: 0, Errors: 0, Skipped: 0
```

### Hallazgo en a9b30360 — UD bloqueadas por seriación: Hub y Asistente

**Estado:** Pendiente de validación en pantalla.

**Qué consideraba bloqueada el Hub (QA-F, modo lectura):** 35 decisiones V2 no
habilitadas con `SERIACION_DIRECTA`, **todas sin oferta en 2027-1**
(`SIN_OFERTA`) y casi todas con `REZAGO_SEVERO_SOLO_REGULARIZACION`. Incluían
UD ya acreditadas de 1.º y 2.º (CFINSPUB, CFTIORGA, CFSEPAGU, CFCOGEPU,
CFADESTR, CFPLESTR, CFCUPUBL, CFPOPUBL), de 4.º (CFCOAPUB, CFLEAARP) y las
obligatorias de 5.º a 8.º. En esas decisiones, el motivo de seriación solo
describe la relación con el antecedente; no es un bloqueo del periodo. El
Asistente contaba con el diagnóstico heredado (`diagnosticoActual`), que daba 0.

**Unificación:** `IdentidadCurricularV2Util#bloqueadasPorSeriacion`. Una UD
está bloqueada por seriación si es distinta por clave, ofertada en el periodo y
no habilitada, tiene motivo de seriación y la RN 6.4 no es la causa dominante
(prioridad 6.4 > 4.2 e > 6.1 > seriación). La usan el Hub ("Puntos para
orientar") y el Asistente (contador "UD bloqueadas por seriación", detalle
emergente, Regla aplicada, viñetas y mensajes que dependen de
`getConteoSeriacionPanel`). Sin resultado V2 se conserva el diagnóstico
heredado. QA-F: 0 en ambos. REG-06-02: 0 en ambos.

| Prueba | Criterio |
|---|---|
| `SeriacionBloqueadasHubAsistenteTest#sinOfertaOConRn64ElMotivoDeSeriacionNoEsBloqueo` | UD sin oferta o con RN 6.4: 0 en el Asistente y sin viñeta en el Hub. |
| `SeriacionBloqueadasHubAsistenteTest#udOfertadaBloqueadaPorSuAntecedenteCuentaIgualEnHubYAsistente` | UD ofertada en B1/B2 bloqueada por su antecedente: 1 en el Asistente y viñeta en el Hub. |

`HubTrayectoriaOrientacionV2Test`: la UD bloqueada del escenario se marca
ofertada, como exige la definición común.

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 932, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 187, Failures: 0, Errors: 0, Skipped: 0
```

## Orden de las UD prioritarias (RN 6.3 b / 4.2)

**Estado:** Pendiente de validación en pantalla.

Las listas de prioritarias y adeudos (Hub, Paquete de evidencia, Mensaje
sugerido y Factores de atención) seguían orden alfabético. Ahora siguen el
orden normativo: **más reprobaciones primero, luego semestre del mapa
ascendente, luego clave**. La decisión V2 publica `semestre` y
`reprobaciones` (intentos reprobados verificables), solo como dato; la lógica
del motor no cambia. La ruta de regularización del Asistente conserva primero
el orden de la preselección vigente y luego aplica el mismo criterio.

| Caso (modo lectura) | Orden alfabético anterior | Orden RN |
|---|---|---|
| QA-F | BAIDOCUM, CFCRVPUB, CFDEPUBL, PECRITIC | BAIDOCUM (S3), CFCRVPUB, CFDEPUBL, PECRITIC (S4); todas con 1 reprobación |
| REG-04-02 | EMHEUTAG, HIMEXICO, PECRITIC, PRINVEST, REACADEM | EMHEUTAG (2, S4), PECRITIC (2, S4), PRINVEST (1, S1), REACADEM (1, S3), HIMEXICO (1, S4) |

**No regresión** (el motor cambió solo para publicar datos): los 19 casos en
modo lectura dan resultados idénticos (resumen, adeudos, referencia, créditos
por tipo y preselección).

| Prueba | Criterio |
|---|---|
| `OrdenPrioritariasRn63Test#hubYPaqueteDeEvidenciaUsanElOrdenNormativoNoElAlfabetico` | Utilidad común, Hub y Paquete de evidencia: ZZZZ (2 reprobaciones), MMMM (S2), AAAA (S5), frente al orden alfabético AAAA, MMMM, ZZZZ; ZZZZ en B1/B2 una vez. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 932, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 188, Failures: 0, Errors: 0, Skipped: 0
```

## RN 6.1 — Diagnóstico con REG-06-02 (sin cambio de motor; requiere aprobación)

Modo lectura, ruta real (`obtenerContextoAsistido` → `evaluarSombra`):

- Las 6 obligatorias de 5.º ofertadas (DEDEAUTO, DEMEARCO, DEPRINDU, DEETPELI,
  DEINMPDH, DESIPAOR) tienen decisión V2 **HABILITADA, sin motivos**. El
  Asistente heredado las marca `RECOMENDADA`, prioridad BAJA, no
  preseleccionadas.
- RN 6.1 **no se evalúa**: `aplicaCtr01=null`, `estadoControlAvanceAnual=REQUIERE_REVISION`,
  `decisionGlobalRn61=NO_APLICA`, sin supuestos 6.1.3, sin pendientes 6.1.1 ni
  decisiones por UD de 5.º.
- **Causa:** `procedenciaCtr01` requiere `contexto.periodoNormativo`. Ningún
  código de producción lo asigna (solo tres pruebas sintéticas); el adaptador
  del Asistente (`construirDesdeAsistente`) no lo llena. Con candidatas de 5.º
  presentes, la procedencia queda nula y el motor marca "requiere revisión" sin
  efecto en las decisiones.
- Obligatorias nunca inscritas de 1.º a 5.º en REG-06-02 (referencia 3): 4 de 3.º
  ofertadas y preseleccionadas (DEDEPFAM, DESOCIOL, DEDEFBAN, DEECONOM; mismo
  semestre que la referencia), 4 de 4.º sin oferta (DEANCMEX, DEBADIPU,
  DEDECOBL, DETEDTRS) y las 6 de 5.º ofertadas.

**Corrección propuesta (pendiente de aprobación):** que el adaptador asigne
`periodoNormativo` = periodo objetivo de la consulta, para que el motor evalúe
CTR-01/RN 6.1 (acceso ordinario, avance condicionado con supuesto 6.1.3 o no
procedente; con RN 6.4 activa, 6.1.5 a). Después se reflejaría en el estatus
del periodo, el detalle normativo y la Regla aplicada, y se repetirían los 19
controles.

**Observación adicional:** en REG-06-02 `resultadosReprobatoriosInformativos`
= 22 (Historial: "Reprobaciones históricas"), con 1 adeudo vigente. Queda por
revisar contra la exportación oficial antes de validar ese indicador para el
caso.

## Paquete de evidencia: regla dominante y punto suelto

**Estado:** Pendiente de validación en pantalla.

- La línea «Regla aplicada» del paquete usaba `contexto.reglasActivas[0]` del
  cálculo heredado (REG-06-02: "RN-4.2 d: semestre de referencia=3
  (criterio=REFERENCIA_6_9)"). Ahora es la **misma regla dominante** que la
  pestaña Regla aplicada (primera frase de `reglasAplicadasV2`). Sin V2, el
  texto heredado se limpia de códigos técnicos (`criterio=…`, `MOTIVO_…`).
- El "." suelto: la vista agregaba ". " después del `<strong>` de las listas,
  que se muestra como bloque. El resumen ahora trae su propio punto y se quitó el
  literal en las cuatro ramas del XHTML.

| Prueba | Criterio |
|---|---|
| `AsistenteVirtualGestorPerfilesTest` (3 perfiles) | La línea del paquete es la primera frase de la Regla aplicada; sin `criterio=`; el resumen termina en punto. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 932, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 188, Failures: 0, Errors: 0, Skipped: 0
```

## Simulador: optativas "Opcional" y textos del servicio en vista gestor

**Estado:** Pendiente de validación en pantalla.

- La acción de las optativas "Opcional" era «Puedes cursarla si deseas ampliar tu
  trayectoria académica, pero ya no es obligatoria para cubrir el mínimo
  requerido.»: segunda persona en gestor, frase revuelta por reemplazos parciales y
  engañosa (REG-06-02 aún debe optativas requeridas). Ahora:
  - Estudiante: «Puedes incluirla si tu carga lo permite; no es necesaria para cubrir la carga mínima del periodo.»
  - Gestor: «El estudiante puede incluirla si su carga lo permite; no es necesaria para cubrir la carga mínima del periodo.»
- Las acciones y los riesgos del Simulador generados en servicio se adaptan a
  gestor como frase completa (`TEXTOS_SIMULADOR_GESTOR`), incluidas la columna
  Acción, el detalle "Riesgo si no se inscribe" (`getRiesgoVisible`) y la acción
  de cada motivo.

| Prueba | Criterio |
|---|---|
| `SimuladorTextosServicioPersonaTest#accionesYRiesgosDelServicioSeAdaptanATerceraPersonaEnGestor` | Todas las ramas de `construirAccionSugerida` y `construirRiesgo`: en gestor sin "tu", "tus", "puedes", "podrías", "estás", "tienes"; textos exactos de la optativa Opcional. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 932, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 189, Failures: 0, Errors: 0, Skipped: 0
```

## Resumen técnico: partes en cero

**Estado:** Pendiente de validación en pantalla.

El contador de pendientes de registro del Asistente virtual (también en el
Resumen técnico) decía "… y 0 sin oferta". Ahora omite las partes en cero:
sin UD sin oferta no agrega la cláusula, y si ninguna está ofertada dice
«N UD pendientes de registro: todas sin oferta en este periodo.».

| Prueba | Criterio |
|---|---|
| `AsistenteVirtualPendientesV2Test#omiteLasPartesEnCero` | Solo ofertadas: sin "y 0 sin oferta". Solo sin oferta: «todas sin oferta en este periodo». |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 932, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 190, Failures: 0, Errors: 0, Skipped: 0
```

## Optativas gemelas "Recomendada" / "Opcional" (REG-06-02)

**Estado:** Pendiente de validación en pantalla.

**Criterio anterior** (`AsistenteInscripcionServiceImpl#aplicarReglasOptativasElectivas`):
con N optativas requeridas pendientes, las primeras N **filas** elegibles
(ordenadas por `compararUnidades`) quedaban "Recomendada" y el resto
"Opcional", con el detalle «ya se cubrió el mínimo requerido de UD optativas».
El corte era por `id_programa`: la gemela B2 de una UD recomendada en B1 caía en
"Opcional" (BAICAMPO, BAIDOCUM) y REACADEM quedaba "Opcional" en ambos bloques,
aunque REG-06-02 debe 4 optativas requeridas. **No tiene base normativa:** por
RN 7.1 / 7.1.1, una optativa solo es adicional cuando ya se acreditaron las 8
requeridas.

**Unificación:** "Opcional" solo con el requisito de optativas cubierto.
Mientras falten requeridas, toda optativa elegible es "Recomendada" y las filas
B1/B2 de la misma UD comparten estatus. La carga máxima y el límite de espacios
de optativas (R5) siguen acotando la selección.

| Evidencia (modo lectura) | Antes | Ahora |
|---|---|---|
| REG-06-02 BAIDOCUM / BAICAMPO | B1 Recomendada, B2 Opcional | Recomendada en B1 y B2 |
| REG-06-02 REACADEM | Opcional en B1 y B2 | Recomendada en B1 y B2 |

**No regresión:** el adaptador V2 trata "OPCIONAL" como fuera del requisito, así
que se repitieron los 19 controles en modo lectura: resultados idénticos.

| Prueba | Criterio |
|---|---|
| `OptativasGemelasEstatusTest#conRequeridasPendientesLasGemelasNoSeVuelvenOpcionales` | 3 optativas en B1/B2 con 4 requeridas pendientes: las 6 filas recomendadas (antes: 2 opcionales). |
| `OptativasGemelasEstatusTest#conElRequisitoCubiertoTodasSonOpcionales` | Requisito cubierto: todas opcionales. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 934, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 190, Failures: 0, Errors: 0, Skipped: 0
```

## Observación técnica (informativa, sin cambio)

En el diagnóstico de `d24291c0`, el motor V2 emite decisiones **no habilitadas**
con `SERIACION_DIRECTA` (y, con RN 6.4, `REZAGO_SEVERO_SOLO_REGULARIZACION`)
para UD **ya acreditadas** sin oferta (QA-F: CFINSPUB, CFTIORGA, CFSEPAGU,
CFCOGEPU, CFADESTR, CFPLESTR, CFCUPUBL, CFPOPUBL, CFCOAPUB, CFLEAARP). El motivo
de seriación describe la relación con el antecedente; para una UD acreditada no
es un bloqueo. Las vistas ya no lo interpretan como bloqueo
(`IdentidadCurricularV2Util#bloqueadasPorSeriacion` exige oferta y causa
dominante). Queda como mejora del motor: no emitir restricciones de inscripción
para UD acreditadas.

## 16-M — B1 y B2

### B1 — Antecedente inexistente en el panel del Mapa (AV-02-01, AV-09-03)

**Estado:** Requiere dato (no se cambió código).

El panel y el tooltip "Asignatura Antecedente" usan solo la relación directa
`programaAntecedente` (`id_programa_antecedente`, JPA `@JoinColumn`). En modo
lectura, los planes de AV-02-01 (plan 6) y AV-09-03 (plan 11) tienen una sola
relación: **GISTIT03 ← GISTIT02** (plan 6). Ninguna UD tiene como antecedente a
GISTIT01 o DETELEGI, no hay relaciones entre planes distintos y la clave GMMT no
existe. Con los datos actuales no se reproduce. Para cerrar B1 hace falta la
UD seleccionada en el panel y el texto exacto mostrado (o la correspondencia
de la abreviatura GMMT), para saber si el texto sale de otra fuente o de una
captura anterior a la restauración de la BD.

### B2 — Restricción RN 6.4 en el Mapa (AV-09-03)

**Estado:** Pendiente de validación en pantalla.

- Aviso general (`getAvisoRn64Mapa`) bajo los datos del estudiante cuando el
  resultado V2 tiene 4 o más adeudos vigentes, con el texto N3 (gestor en tercera
  persona). AV-09-03: 5 adeudos (modo lectura).
- Panel de detalle: en una UD pendiente (no acreditada ni en curso) con decisión
  V2 no habilitada por `REZAGO_SEVERO_SOLO_REGULARIZACION`, la recomendación es
  el texto N3. La RN 6.4 prevalece sobre la seriación.

| Prueba | Criterio |
|---|---|
| `MapaAvisoRn64Test#conRn64ElMapaMuestraAvisoYMotivoEnUdNoAdmisible` | Con 5 adeudos: aviso N3 y motivo N3 en una UD "No inscrita" con 6.4 y seriación; una UD acreditada no recibe el motivo. |
| `MapaAvisoRn64Test#sinRn64NoHayAviso` | Con 3 adeudos no hay aviso. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 934, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 192, Failures: 0, Errors: 0, Skipped: 0
```

### A9 — Datos inconsistentes del Mapa

**Estado:** Corregido por commits previos (16-0, R1, `b9f4dece`, `b6f0b744`); pendiente de validación en pantalla.

- «No se identifica actividad curricular» y «2 UD reprobadas (DPI)» ya no existen
  en el código ni en `tbl_textos_sistema` (búsqueda en modo lectura).
- Situación regular/irregular: `aplicarSituacionAcademicaV2` usa el resultado
  V2 (irregular con adeudos vigentes > 0).
- La referencia se muestra con el texto N1 (`getTextoSemestreReferenciaV2`).
- Las cifras de UD, créditos y adeudos salen del resultado V2 por identidad
  curricular.

Valores actuales del Mapa por caso (modo lectura, misma ruta que la vista; QA-D = REG-04-02):

| Caso | Situación | Adeudos vigentes | Semestre de referencia | UD acreditadas | Créditos |
|---|---|---:|---|---|---|
| QA-F | Irregular | 4 | 5.º | 16 de 49 | 116 / 390 |
| QA-D | Irregular | 5 | 5.º | 22 de 44 | 162 / 340 |
| AV-01-01 | Regular | 0 | 5.º | 24 de 44 | 176 / 340 |
| AV-03-02 | Irregular | 2 | 5.º | 22 de 40 | 162 / 326 |
| REI-02-02 | Irregular | 1 | 5.º | 22 de 49 | 160 / 390 |
| REG-06-02 | Irregular | 1 | 3.º | 12 de 40 | 88 / 326 |
| REG-06-03 | Irregular | 1 | 3.º | 12 de 45 | 88 / 350 |
| REG-09-01 | Irregular | 4 | 3.º | 9 de 45 | 66 / 350 |
| REG-09-02 | Irregular | 3 | 3.º | 10 de 49 | 74 / 390 |
| REG-09-03 | Irregular | 5 | 3.º | 8 de 40 | 60 / 326 |
| REG-10-02 | Irregular | 5 | 7.º | 27 de 42 | 200 / 326 |
| AV-04-02 | Irregular | 3 | 5.º | 23 de 40 | 168 / 326 |
| AV-09-01 | Irregular | 2 | 5.º | 24 de 44 | 176 / 340 |
| AV-09-03 | Irregular | 5 | 5.º | 22 de 40 | 162 / 326 |
| REG-04-03 | Irregular | 3 | 5.º | 24 de 42 | 176 / 326 |

Los textos anteriores por caso no se persistían como traza de la vista; no se
reconstruyen.

## R7 — Terminología "avance curricular" (glosario AA-01/AA-02)

**Estado:** Corregido con texto por omisión; pendiente de validación en pantalla.

Búsqueda de "avance curricular" en vistas, mensajes y trazas (código y
`tbl_textos_sistema`):

| Ubicación | Uso | Acción |
|---|---|---|
| `AsistenteInscripcionServiceImpl` (escenario mínimo de Proyección) | «…UD obligatorias correspondientes al avance curricular» = semestre | → «…UD obligatorias del semestre de referencia» |
| `AsistenteInscripcionServiceImpl` (acción "Conviene incluirla para fortalecer tu avance curricular") | Cumplimiento por créditos | Correcto, sin cambio |
| `AsistenteInscripcionServiceImpl` (impacto de la selección; escenario balanceado) | Progreso curricular | Correcto, sin cambio |
| `MallaCurricularV2ResultadoAdapter` («sus créditos forman parte de tu avance curricular») | Créditos acreditados | Correcto, sin cambio |
| `tablaCurricularAsistida.xhtml` («Avance curricular acreditado») | Créditos/UD acreditados | Correcto, sin cambio |
| `TablaCurricularAsistidaBean` (adaptaciones a gestor) | Créditos | Correcto, sin cambio |
| `EvaluacionCurricularV2ServiceImpl` (comentario Javadoc) | Descriptivo | Sin cambio |
| `inscripcion/configuracionRestricciones.xhtml` («semestre de avance») | Semestre | **Se reporta**: pantalla de configuración de Inscripción (otro equipo) |

`tbl_textos_sistema` no tiene textos con "avance curricular".

| Prueba | Criterio |
|---|---|
| `TerminologiaAvanceCurricularR7Test#escenarioMinimoUsaSemestreDeReferencia` | El escenario mínimo usa "semestre de referencia". |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 935, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 192, Failures: 0, Errors: 0, Skipped: 0
```

## RN 6.1 — Paso 1: el adaptador asigna `periodoNormativo` (aprobado 11-12-2026)

**Estado:** En curso. El adaptador está cerrado con commit; falta corregir la condición concurrente del motor y los textos.

### Inventario: qué lee `periodoNormativo` y qué cambia al llenarlo

| Lector | Regla / fase | Efecto al asignar el periodo objetivo |
|---|---|---|
| `EvaluacionCurricularV2ServiceImpl#procedenciaCtr01` | CTR-01 / RN 6.1 (Control de Avance Anual) | **Cambia:** con candidata de 5.º y periodo ≥ 2027-1, RN 6.1 se evalúa (antes quedaba "requiere revisión" sin efecto). |
| `#agregarAvisoComunicadoInstitucional20271` y `#marcadorComunicado20271` | Comunicado institucional 2027-1 | **Cambia potencialmente:** en 2027-1 se agrega el aviso solo si hay oportunidades agotadas o incorporación diferida sin referencia; marcador en el aviso de límite de intentos. |
| `#excepcionInstitucionalVigente` | RN 2.3, excepciones con periodo de aplicación | Una excepción con periodo distinto al objetivo deja de considerarse vigente (antes, con periodo nulo, nunca coincidía). Hoy no hay excepciones cargadas en la ruta del Asistente. |
| `#agregarAvisoEscenarioPrueba` y `EscenariosPruebaCurricularV2ServiceImpl#aplicarSiCorresponde` | Escenarios sintéticos (solo con propiedad de pruebas) | Sin efecto en producción. |
| `AsistenteInscripcionServiceImpl` (`periodoSimulado` / `periodoElegibilidad` de la Expectativa) | Escenarios de expectativa | Se llena con el periodo objetivo. |
| `#hayFalloAnteriorAlPeriodoNormativo` | Sin llamadas | Ninguno (código sin uso). |

No hay lectura de `periodoNormativo` para la vigencia del catálogo 7.1.1.

**Periodo objetivo:** el periodo activo de la consulta; con inscripción vigente
(cursamiento), el siguiente (misma regla que el Asistente).

### Resultado intermedio (solo adaptador), modo lectura

Referencia, N4, resúmenes y preselección: **idénticos** en los 19 casos.
RN 6.1 ya se evalúa:

| Caso | Ref | N4 | Global 6.1 antes | Estado CAA después | Global 6.1 después | UD de 5.º después |
|---|---|---:|---|---|---|---|
| QA-F | 5.º | 4 | NO_APLICA | NO_APLICA | NO_APLICA | sin decisiones |
| QA-D | 5.º | 5 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | 5 UD: NO_PROCEDE_POR_SERIACION_DIRECTA |
| AV-01-01 | 5.º | 0 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | sin decisiones |
| AV-03-02 | 5.º | 2 | NO_APLICA | REQUIERE_EVALUACION_AVANCE_CONDICIONADO | REQUIERE_REVISION | 6 UD: REQUIERE_REVISION |
| REI-02-02 | 5.º | 1 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | 8 UD: REQUIERE_REVISION |
| REG-06-02 | 3.º | 1 | NO_APLICA | REQUIERE_EVALUACION_AVANCE_CONDICIONADO | REQUIERE_REVISION | 6 UD: REQUIERE_REVISION |
| REG-06-03 | 3.º | 1 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | 6 UD: REQUIERE_REVISION |
| REG-09-01 | 3.º | 4 | NO_APLICA | NO_APLICA | NO_APLICA | sin decisiones |
| REG-09-02 | 3.º | 3 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | 8 UD: REQUIERE_REVISION |
| REG-09-03 | 3.º | 5 | NO_APLICA | NO_APLICA | NO_APLICA | sin decisiones |
| REG-10-02 | 7.º | 5 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | NO_DETERMINADO | sin decisiones |
| AV-04-02 | 5.º | 3 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | 6 UD: NO_PROCEDE_POR_SERIACION_DIRECTA |
| QA-A | 5.º | 3 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | 5 UD: NO_PROCEDE_POR_SERIACION_DIRECTA |
| QA-B | 5.º | 0 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | 6 UD: REQUIERE_REVISION |
| QA-C | 5.º | 1 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | 5 UD: REQUIERE_REVISION |
| QA-E | 5.º | 0 | NO_APLICA | REQUIERE_EVALUACION_AVANCE_CONDICIONADO | REQUIERE_REVISION | 6 UD: REQUIERE_REVISION |
| AV-09-01 | 5.º | 2 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | sin decisiones |
| AV-09-03 | 5.º | 5 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | 6 UD: NO_PROCEDE_POR_SERIACION_DIRECTA |
| REG-04-03 | 5.º | 3 | NO_APLICA | BLOQUEADO_POR_RESTRICCION_CONCURRENTE | REQUIERE_REVISION | sin decisiones |

**Diagnóstico del resultado intermedio:**

1. `evaluarControlAvanceAnualBase` trata como restricción concurrente global
   la condición `SERIACION`, que se activa con cualquier UD con relación de
   seriación, incluidas las acreditadas (observación técnica anterior). Así,
   AV-01-01 (sin pendientes de 1.º–4.º) y QA-B (sin adeudos) quedan "bloqueados".
   RN 6.1.2 b exige prerrequisitos **por UD de 5.º**, no un bloqueo global; las
   UD de 5.º con antecedente no acreditado ya se marcan por UD
   (`NO_PROCEDE_POR_SERIACION_DIRECTA`).
2. QA-F, REG-09-01 y REG-09-03: `NO_APLICA` porque no se pretende inscribir UD de 5.º
   (RN 6.3 e). Con RN
   6.4 activa, además, no procedería (6.1.5 a).
3. REG-06-02, AV-03-02 y QA-E llegan a "requiere evaluación de avance
   condicionado", pero la resolución queda "requiere revisión". Se analiza en
   el paso 2.

| Prueba | Criterio |
|---|---|
| `PeriodoNormativoAdaptadorTest#consultaUsaElPeriodoActivoYCursamientoElSiguiente` | 2027-1 consulta → 2027-1; cursamiento 2026-2 → 2027-1; 2027-1 → 2027-2; sin periodo → nulo. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 936, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 192, Failures: 0, Errors: 0, Skipped: 0
```

## RN 6.1 — Paso 2: impedimentos institucionales y restricción concurrente (motor)

**Estado:** Cerrado con commit. Falta mostrar el resultado en el Asistente (paso 3) y la decisión sobre las condiciones 6.1.2.

**Cambios:**

1. **Impedimentos (RN 6.1.5).** El motor exigía `sancionImpedimentoConocida` y
   `restriccionPeNormativaConocida`, que nunca se llenaban: toda resolución de
   avance quedaba "requiere revisión". Ahora el Asistente lee, en modo lectura,
   `rel_impedimento_avance_inscripcion` (misma consulta y vigencia que la
   evidencia de Inscripción) y el adaptador marca:
   - conocidos, si la consulta respondió;
   - impeditivos, si hay una medida administrativa o una restricción de plan **vigente**;
   - "por confirmar", que mantiene la revisión.

   La tabla hoy está vacía.
2. **Restricción concurrente.** La condición global `SERIACION`, activada por
   cualquier UD con relación de seriación (incluidas las acreditadas), bloqueaba
   el Control de Avance Anual. RN 6.1.2 b evalúa la seriación **por UD de 5.º**
   (`NO_PROCEDE_POR_SERIACION_DIRECTA`); se retiró del bloqueo global.
3. **RN 6.4 con 1.º–4.º acreditadas.** Por la RN 6.4 (último párrafo), una
   obligatoria de 5.º puede admitirse con 6.4 activa si todas las obligatorias de
   1.º a 4.º están acreditadas. El motor revisaba la restricción concurrente antes
   de la base 6.1.1; ahora da acceso ordinario en ese caso. La 6.4 sigue
   limitando qué UD son admisibles.

**19 controles (modo lectura).** Referencia, N4, resúmenes y preselección
idénticos en todos los casos; cambia solo RN 6.1:

| Caso | Ref | N4 | Preselección | 6.1 antes | 6.1 después | Supuestos | UD de 5.º | Justificación |
|---|---|---:|---|---|---|---|---|---|
| QA-F | 5.º | 4 | igual | NO_APLICA | NO_APLICA | — | — | No se pretende inscribir UD de 5.º: RN 6.1 no se evalúa (RN 6.3 e). Con 6.4 tampoco procedería (6.1.5 a). |
| QA-D | 5.º | 5 | igual | NO_APLICA | AVANCE_CONDICIONADO_NO_PROCEDE | NO_OFERTADA_EN_PERIODO, PENDIENTE_BASE_RN611 | 5: NO_PROCEDE_POR_SERIACION_DIRECTA | RN 6.4 activa con pendientes de 1.º–4.º: no procede (6.1.5 a). |
| AV-01-01 | 5.º | 0 | igual | NO_APLICA | ACCESO_ORDINARIO_PROCEDE_EN_SOMBRA | — | — | 1.º–4.º acreditadas: acceso ordinario (6.1.1). |
| AV-03-02 | 5.º | 2 | igual | NO_APLICA | REQUIERE_REVISION | PENDIENTE_BASE_RN611, RN_5_1_REUTILIZADO | 6: REQUIERE_REVISION | Pendiente de 1.º–4.º con supuestos 6.1.3/5.1: las condiciones comunes 6.1.2 se verifican contra la carga elegida (ver pendiente). |
| REI-02-02 | 5.º | 1 | igual | NO_APLICA | REQUIERE_REVISION | BAJA_PARCIAL, NO_OFERTADA_EN_PERIODO, RN_5_1_REUTILIZADO | 8: REQUIERE_REVISION | Pendientes por baja y sin oferta (6.1.4): igual que AV-03-02. |
| REG-06-02 | 3.º | 1 | igual | NO_APLICA | REQUIERE_REVISION | NO_OFERTADA_EN_PERIODO, RN_5_1_REUTILIZADO | 6: REQUIERE_REVISION | 4 de 3.º ofertadas y 4 de 4.º sin oferta (6.1.4 a): igual que AV-03-02. |
| REG-06-03 | 3.º | 1 | igual | NO_APLICA | REQUIERE_REVISION | NO_OFERTADA_EN_PERIODO, RN_5_1_REUTILIZADO | 6: REQUIERE_REVISION | Igual que REG-06-02. |
| REG-09-01 | 3.º | 4 | igual | NO_APLICA | NO_APLICA | — | — | No se pretende inscribir UD de 5.º (RN 6.3 e); 6.4 activa. |
| REG-09-02 | 3.º | 3 | igual | NO_APLICA | REQUIERE_REVISION | NO_OFERTADA_EN_PERIODO, RN_5_1_REUTILIZADO | 8: REQUIERE_REVISION | Igual que REG-06-02. |
| REG-09-03 | 3.º | 5 | igual | NO_APLICA | NO_APLICA | — | — | No se pretende inscribir UD de 5.º (RN 6.3 e); 6.4 activa. |
| REG-10-02 | 7.º | 5 | igual | NO_APLICA | ACCESO_ORDINARIO_PROCEDE_EN_SOMBRA | — | — | RN 6.4 activa, 1.º–4.º acreditadas y referencia 7: la obligatoria de 5.º es anterior a la referencia y admisible (6.4 a, último párrafo; 6.1.1). |
| AV-04-02 | 5.º | 3 | igual | NO_APLICA | AVANCE_CONDICIONADO_PROCEDE_PARA_UD_COMPATIBLES | NO_OFERTADA_EN_PERIODO, PENDIENTE_BASE_RN611, RN_5_1_REUTILIZADO | 6: NO_PROCEDE_POR_SERIACION_DIRECTA | Avance condicionado por supuestos 6.1.3/6.1.4; cada UD de 5.º no procede por seriación directa (6.1.2 b). |
| QA-A | 5.º | 3 | igual | NO_APLICA | AVANCE_CONDICIONADO_PROCEDE_PARA_UD_COMPATIBLES | NO_OFERTADA_EN_PERIODO, RN_5_1_REUTILIZADO | 5: NO_PROCEDE_POR_SERIACION_DIRECTA | Igual que AV-04-02. |
| QA-B | 5.º | 0 | igual | NO_APLICA | REQUIERE_REVISION | PENDIENTE_BASE_RN611 | 6: REQUIERE_REVISION | Pendiente de base 6.1.1 (sin adeudos): condiciones 6.1.2 contra la carga elegida. |
| QA-C | 5.º | 1 | igual | NO_APLICA | REQUIERE_REVISION | PENDIENTE_BASE_RN611, RN_5_1_REUTILIZADO | 5: REQUIERE_REVISION | Igual que QA-B. |
| QA-E | 5.º | 0 | igual | NO_APLICA | REQUIERE_REVISION | BAJA_PARCIAL, NO_OFERTADA_EN_PERIODO | 6: REQUIERE_REVISION | Pendientes por baja / sin oferta: condiciones 6.1.2 contra la carga elegida. |
| AV-09-01 | 5.º | 2 | igual | NO_APLICA | ACCESO_ORDINARIO_PROCEDE_EN_SOMBRA | — | — | 1.º–4.º obligatorias acreditadas (los adeudos son optativas): acceso ordinario (6.1.1). |
| AV-09-03 | 5.º | 5 | igual | NO_APLICA | AVANCE_CONDICIONADO_NO_PROCEDE | NO_OFERTADA_EN_PERIODO, PENDIENTE_BASE_RN611 | 6: NO_PROCEDE_POR_SERIACION_DIRECTA | RN 6.4 activa con pendientes de 1.º–4.º: no procede (6.1.5 a). |
| REG-04-03 | 5.º | 3 | igual | NO_APLICA | ACCESO_ORDINARIO_PROCEDE_EN_SOMBRA | — | — | 1.º–4.º obligatorias acreditadas: acceso ordinario (6.1.1). |

**Hallazgo para decisión (condiciones comunes 6.1.2).** En los casos con
pendientes de 1.º–4.º sin 6.4 (REG-06-02, AV-03-02, QA-B…), el motor queda en
"requiere revisión" porque RN 6.1.2 evalúa contra la **carga pretendida**:

- carga ≤ máximo (`cargaEvaluada`);
- pendientes ofertadas incluidas (ruta 6.3, `aplicaRn63`);
- estructura del PE comprobada.

En la consulta del Asistente todavía no hay selección. Propuesta: en la
consulta, presentar «avance condicionado posible por {supuesto}, sujeto a:
incluir {pendientes ofertadas}, no exceder {carga} UD y prerrequisitos de cada
UD de 5.º»; y en "Validar selección" del Simulador, evaluar las condiciones
6.1.2 con la carga elegida (la ruta del Simulador sí entrega las UD
pretendidas).

| Prueba | Criterio |
|---|---|
| `ControlAvanceAnualRn61RutaRealTest#seriacionDeUnaUdAcreditadaNoBloqueaElAccesoOrdinario` | 1.º–4.º acreditadas con una UD seriada: acceso ordinario. |
| `ControlAvanceAnualRn61RutaRealTest#conRn64YPrimerosCuatroSemestresAcreditadosQuintoTieneAccesoOrdinario` | RN 6.4 activa y 1.º–4.º acreditadas: acceso ordinario. |
| `ControlAvanceAnualRn61RutaRealTest#obligatoriaPendienteDeCuartoRequiereEvaluarAvanceCondicionado` | Obligatoria de 4.º pendiente: evaluación de avance condicionado. |

Estas pruebas pasan con la corrección; no se ejecutaron contra el código anterior.

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 939, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 192, Failures: 0, Errors: 0, Skipped: 0
```

## Estado de los puntos

*Tabla de estado sustituida por la tabla única al final de este anexo.*


### Riesgo de 2b4f6b64: RN 6.4 con 1.º–4.º acreditadas

El acceso ordinario del Control de Avance Anual no habilita por sí mismo una
UD: la admisibilidad sigue siendo de la RN 6.4. Con referencia 5, las
obligatorias de 5.º son del semestre de referencia y **no son admisibles**,
aunque 1.º–4.º estén acreditadas. Con referencia 7 (REG-10-02) son anteriores y
sí lo son (6.4 a). El motor ya lo cumple; se agregaron las pruebas:

| Prueba | Criterio |
|---|---|
| `Bloque3OfertaYPreseleccionRn20261106Test#rn64ConPrimerosCuatroAcreditadosYReferenciaQuintoNoAdmiteQuinto` | Referencia 5, 6.4, 1.º–4.º acreditadas: 5.º no habilitada por rezago severo. |
| `Bloque3OfertaYPreseleccionRn20261106Test#rn64ConPrimerosCuatroAcreditadosYReferenciaSeptimoAdmiteQuintoAnterior` | Referencia 7: 5.º sin el motivo de solo regularización. |

**Regresión** (mismo árbol del commit): basegestor `Tests run: 941, Failures: 0, Errors: 0, Skipped: 0`; gestorWeb `Tests run: 192, Failures: 0, Errors: 0, Skipped: 0`.

## RN 6.1 — Paso 3: consulta y "Validar selección" (1d, 1e)

**Estado:** Pendiente de validación en pantalla (REG-06-02 y AV-03-02).

**Consulta** (Situación, Simulador, detalle de cada UD de 5.º y Regla aplicada),
construida con el Control de Avance Anual V2 del estudiante:

| Estado RN 6.1 | Texto |
|---|---|
| Avance condicionado | Situación y detalle: «Avance condicionado posible por {supuesto}, sujeto a: incluir {pendientes ofertadas}, no exceder {carga} UD y tener acreditados los prerrequisitos de cada UD de 5.º». Las UD de 5.º compatibles quedan "Condicionada (RN 6.1)", sin preselección. Las que no proceden por seriación conservan su motivo. Regla aplicada (gestor): «RN 6.1: avance condicionado por {supuesto}. El estudiante puede inscribir UD de 5.º si incluye primero sus pendientes ofertadas ({lista}), no excede {carga} UD y tiene acreditados los prerrequisitos de cada UD de 5.º.» (estudiante en 2.ª persona) |
| Acceso ordinario | Regla aplicada: «RN 6.1: obligatorias de 1.º a 4.º acreditadas; acceso ordinario a 5.º.» Sin condición. |
| No procede por 6.1.5 a | Regla aplicada: «RN 6.1 no procede: aplica la RN 6.4.» |

Supuestos en lenguaje institucional: falta de oferta (RN 6.1.4), rezago leve,
baja parcial, obligatorias pendientes de 1.º a 4.º; si son varios,
«concurrencia de supuestos (RN 6.1.3)». Las pendientes ofertadas son las
reprobadas, las pendientes por baja y las obligatorias de 1.º a 4.º pendientes
con oferta, por clave. La prioridad de la Regla aplicada es 6.4 > 4.2 e > 6.1 >
6.3 > seriación. El Paquete de evidencia toma la misma regla dominante.

**Resultado esperado con datos reales (modo lectura):**

- REG-06-02 (referencia 3, 1 adeudo): concurrencia de supuestos (rezago leve +
  falta de oferta de las 4 de 4.º); incluir PRINVEST, DEDEPFAM, DESOCIOL, DEDEFBAN
  y DEECONOM (5 de 6, queda 1 lugar). Las 6 de 5.º quedan "Condicionada (RN 6.1)".
- AV-03-02 (referencia 5, 2 adeudos): concurrencia (obligatorias pendientes de
  1.º a 4.º: DEDEPFAM; rezago leve). La preselección heredada incluía 4 UD de 5.º
  (DEDEAUTO, DEMEARCO, DEPRINDU, DEETPELI); en el Simulador ahora se muestran
  "Condicionada (RN 6.1)" y sin preselección. La propuesta de la Proyección
  (cálculo heredado) todavía no aplica esta condición; queda anotado.

**"Validar selección"** (`AsistenteInscripcionServiceImpl#validarAvanceCondicionadoRn612`):
con avance condicionado y UD de 5.º en la selección:

- pendiente ofertada no incluida → `PENDIENTE_OMITIDA_AVANCE_CONDICIONADO` (6.1.2 d), con la lista;
- antecedente no acreditado → `AVANCE_CONDICIONADO_SERIACION_QUINTO` (6.1.2 b);
- exceso de carga → validación de carga existente (RN 4.2).

| Prueba | Criterio |
|---|---|
| `ControlAvanceRn61ConsultaTest#avanceCondicionadoMuestraCondicionEnSituacionSimuladorYReglaAplicada` | Perfil tipo REG-06-02: texto de condición, regla dominante gestor/estudiante, fila 5.º "Condicionada (RN 6.1)" sin preselección. |
| `ControlAvanceRn61ConsultaTest#accesoOrdinarioYNoProcedentePorRn64` | Frases de acceso ordinario y de no procedencia por RN 6.4. |
| `AvanceCondicionadoValidacionRn612Test` (3) | Pendiente omitida con lista; selección completa sin motivo; 5.º sin antecedente no procede. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 944, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 194, Failures: 0, Errors: 0, Skipped: 0
```

## B1/B2 — Validación del usuario y panel de GISTIT03 (11-G.1)

- **B2: Corregido** (validado en pantalla: AV-09-03, panel DEDEAUTO con N3).
- **B1:** DETELEGI y GISTIT02 ya no muestran antecedente inexistente (GMMT y
  GISTIT01 no aparecen). El panel de GISTIT03 (AV-02-01) había vuelto al texto
  genérico. **Causa:** `MallaCurricularV2ResultadoAdapter#aplicar` sustituía la
  Situación académica de toda UD pendiente con los motivos V2 ("no tiene oferta…",
  "requiere acreditar previamente…", "requiere revisión…").
  **Corrección (11-G.1):**
  - la Situación de una UD por cursar es «Unidad didáctica por cursar y acreditar
    en próximos periodos.»;
  - la restricción se explica en la recomendación con el antecedente directo
    («…acreditar la unidad didáctica antecedente GISTIT02 – Seminario de titulación
    02…») o con N3 si aplica RN 6.4;
  - sin texto de oferta ni "requiere revisión" en la Situación.

  Pendiente de validación en pantalla.
- **Menores:**
  - una obligatoria nunca inscrita y su par bloqueada por seriación comparten la
    etiqueta "Por cursar" (antes GISTIT02 "No inscrita" y GISTIT03 "Por cursar");
  - una no acreditada con oferta recomienda «Inclúyela en tu carga de
    regularización.» (gestor: «Se sugiere incluirla en la carga de regularización
    del estudiante.»); "cuando tenga oferta" solo sin oferta (regla de `9ba1f6a3`).

| Prueba | Criterio |
|---|---|
| `MapaPanelDetalle11GTest#udPorCursarConAntecedenteConservaSituacionYExplicaElAntecedente` | Con motivos SIN_OFERTA, SERIACION_DIRECTA y DATOS_INSUFICIENTES, la Situación conserva el texto 11-G.1 y la recomendación nombra GISTIT02. |
| `MapaPanelDetalle11GTest#noInscritaYPorCursarCompartenEtiquetaYNoAcreditadaOfertadaUsaReglaDeOferta` | "Por cursar" en ambos casos; no acreditada ofertada con la regla de oferta. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 944, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 196, Failures: 0, Errors: 0, Skipped: 0
```

## Hallazgos de validación: preselección modificable y tabla de reprobadas

**Estado:** Pendiente de validación en pantalla.

- **(a) Preselección no desmarcable (RN 6.3 b).** Con RN 6.4 activa,
  `isSeleccionableEnSimulador` solo permitía filas de regularización, pero
  `esFilaRegularizacion` comparaba la prioridad con "Regularización" exacto.
  Desde P-7 las etiquetas son "Regularización (reprobada)", "Recuperación (baja
  autorizada)" y "Pendiente (nunca inscrita)", así que ninguna fila calificaba y
  la preselección quedaba bloqueada. Ahora se reconocen las tres. La misma
  función alimenta la protección 6.1.2 d (pendientes con UD de 5.º seleccionadas).
- **(b) Tabla "UD reprobadas pendientes"** (pestaña UD prioritarias): orden RN
  6.3 b / 4.2 (más reprobaciones, semestre, clave). Se agregó el espacio entre
  el aviso y el enlace («…regularizar. Revisa en el Simulador…»), que Facelets
  eliminaba.

| Prueba | Criterio |
|---|---|
| `PreseleccionModificableYOrdenReprobadasTest#conRn64LaPreseleccionDeRegularizacionEsDesmarcable` | Con 6.4: reprobada y anterior preseleccionadas son seleccionables o desmarcables; una UD ordinaria no. |
| `PreseleccionModificableYOrdenReprobadasTest#tablaDeReprobadasSigueElOrdenNormativo` | ZZZZ (2 reprobaciones), MMMM (S2), AAAA (S5), frente al orden alfabético. |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 944, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 198, Failures: 0, Errors: 0, Skipped: 0
```

*Tabla de estado sustituida por la tabla única al final de este anexo.*

## R5 — Límite de optativas (RN 7.1 / 7.1.1)

**Estado:** Cerrado con commit; pendiente de validación en pantalla (REG-06-02).

Regla común `ReglaOptativasRn711`, usada por "Validar selección"
(`AsistenteInscripcionServiceImpl`) y por el Simulador V2
(`SimuladorCurricularV2ServiceImpl`):

- **Una optativa nueva por bloque del periodo** (máximo dos por periodo). Una
  segunda optativa nueva en el mismo bloque genera el motivo
  `OPTATIVA_DUPLICADA_EN_BLOQUE`, con las claves. Antes se contaban por
  semestre-bloque e incluían los recursamientos.
- **Recursamientos aparte:** RN 7.1, «Los recursamientos y las sustituciones
  destinados a regularizar adeudos se evaluarán por separado del máximo de dos
  optativas de selección ordinaria» (RN 7.1 g). El recursamiento de PRINVEST no
  ocupa el lugar de "una nueva por bloque"; resuelto por la RN, no se lleva a las áreas.
- **Ocho espacios (RN 7.1.1):** mientras falten requeridas, acreditadas +
  reprobadas con adeudo + en curso (por clave) + nuevas ≤ 8; si se rebasa,
  `OPTATIVAS_REQUERIDAS_SIN_ESPACIO` con los espacios ocupados y disponibles.
  REG-06-02: 4 acreditadas + PRINVEST = 5 ocupados; quedan 3.
- La misma UD no se repite (`OPTATIVA_MISMA_CLAVE`).
- Las cifras de requeridas y adicionales no cambian (la regla valida la
  selección, no el resultado V2): QA-F 6 de 8 y 16 de 49; REG-06-02 4 de 8 y
  12 de 40.

| Prueba | Criterio |
|---|---|
| `ReglaOptativasRn711Test#segundaOptativaNuevaEnElMismoBloqueSeAlertaYElRecursamientoCuentaAparte` | PRINVEST (recursamiento) + BAICAMPO + BAIDOCUM en B1: alerta solo por BAICAMPO, BAIDOCUM. |
| `ReglaOptativasRn711Test#unaNuevaPorBloqueMasElRecursamientoEsValida` | PRINVEST + BAICAMPO (B1) + REACADEM (B2): válida. |
| `ReglaOptativasRn711Test#noSeRebasanLosOchoEspacios` | 7 de 8 ocupados + 2 nuevas: sin espacio; 5 de 8 + 2 nuevas: válida. |
| `SimuladorCurricularV2ServiceTest#f12A1B08…` | Se conserva (misma clave y dos nuevas en bloque). |

**Regresión** (mismo árbol del commit):

```text
cd codigoFuente/basegestor && mvn -q clean install
Tests run: 947, Failures: 0, Errors: 0, Skipped: 0

cd codigoFuente/gestorWeb && mvn -q clean test
Tests run: 198, Failures: 0, Errors: 0, Skipped: 0
```

*Tabla de estado sustituida por la tabla única al final de este anexo.*


### Observación "Reprobaciones históricas = 22" (REG-06-02): validada

**Estado:** Corregido / validado por el usuario contra la exportación oficial del
Historial (11-12-2026): Aprobadas 12, Reprobadas 22, No presentadas 0, créditos
88 de 326. Coincide con el Historial (22 reprobaciones históricas; 1 UD con
adeudo vigente, PRINVEST) y con Situación académica (12 de 40). Sin cambio de
código.

## Proyección con RN 6.1 (AV-03-02, REG-06-02)

**Estado:** Cerrado con commit; pendiente de validación en pantalla.

Misma regla que el Simulador (`ajustarProyeccionRn61`): si una alternativa
incluye UD de 5.º con avance condicionado, primero incluye las pendientes
ofertadas (reprobadas, por baja y obligatorias de 1.º a 4.º, una fila por clave)
y no excede la carga. Las UD de 5.º que no caben se retiran; si ninguna cabe, la
alternativa no lleva UD de 5.º. La tarjeta muestra la condición RN 6.1 (o el
motivo del retiro).

Alternativas reales (modo lectura):

- REG-06-02: la intensiva = PRINVEST + DEDEPFAM, DESOCIOL, DEDEFBAN, DEECONOM +
  DEDEAUTO (6 de 6), con la condición; la reducida y la balanceada no tienen 5.º.
- AV-03-02: las tres alternativas llevan BAIDOCUM y DEDEPFAM antes de las de 5.º
  (3, 4 y 6 UD), con la condición en cada tarjeta.

| Prueba | Criterio |
|---|---|
| `ProyeccionRn61Test#av0302ConservaQuintoCuandoCabeConLasPendientes` | Pendientes incluidas y 4 de 5.º en 6: sin cambios, con condición. |
| `ProyeccionRn61Test#reg0602AgregaPendientesYRetiraQuintoQueNoCabe` | Faltaban 4 de 3.º: se agregan y se retira la 5.º que no cabe. |
| `ProyeccionRn61Test#sinLugarLaAlternativaNoLlevaQuinto` | Las pendientes ocupan la carga: sin UD de 5.º. |

**Regresión** (mismo árbol del commit): basegestor `Tests run: 947, Failures: 0, Errors: 0, Skipped: 0`; gestorWeb `Tests run: 201, Failures: 0, Errors: 0, Skipped: 0`.

## R5 complemento — RN 7.1 d y e

**Estado:** Cerrado con commit; pendiente de validación en pantalla.

La regla común `ReglaOptativasRn711` (Simulador y "Validar selección"; en la
validación se aplica después de adjuntar el resultado V2, que aporta la
referencia y los adeudos) agrega:

- **7.1 d:** si se elige una optativa nueva de otro semestre habiendo optativas
  disponibles del semestre de referencia (Tabla 2) sin seleccionar →
  `OPTATIVA_SEMESTRE_REFERENCIA_OMITIDA`, con ambas listas. Si la Tabla 2 no
  asigna optativas a la referencia (5.º o posterior), no se exige.
- **7.1 e:** una optativa nueva de otro semestre solo con situación regular, o
  desde 5.º con 1 a 3 adeudos y únicamente requeridas de semestres anteriores; en
  otro caso, `OPTATIVA_OTRO_SEMESTRE_NO_PERMITIDA`. Con RN 6.4 las decisiones V2
  ya limitan la carga a regularización.
- Pregunta de PRINVEST: resuelta por RN 7.1 g (recursamientos aparte del máximo
  de dos); se retira de la lista para las áreas.

| Prueba | Criterio |
|---|---|
| `ReglaOptativasRn711Test#rn71dYeConAdeudoYReferenciaTercero` | Perfil REG-06-02 (referencia 3, 1 adeudo): optativa nueva de 2.º con 3.º disponibles → 7.1 d y 7.1 e. |
| `ReglaOptativasRn711Test#rn71dRegularNoPuedeOmitirLaDelSemestreDeReferencia` | Regular: 7.1 d; elegir una de 3.º no genera motivo. |
| `ReglaOptativasRn711Test#rn71eDesdeQuintoConAdeudoPermiteRequeridaAnteriorYConRn64NoAplica` | Referencia 5 con 2 adeudos: requerida de 4.º válida; con 4 adeudos lo resuelve RN 6.4. |

**Regresión** (mismo árbol del commit): basegestor `Tests run: 950, Failures: 0, Errors: 0, Skipped: 0`; gestorWeb `Tests run: 201, Failures: 0, Errors: 0, Skipped: 0`.

## Hallazgo 1 (validación 11-12-2026) — "Validar selección" omitía RN 6.1.2 d

**Estado:** Cerrado con commit; pendiente de validación en pantalla (REG-06-02).

**Diagnóstico:** el botón "Validar selección" ejecuta
`TablaCurricularAsistidaBean.simularSeleccion` →
`SimuladorCurricularV2Service.simularSombra`. La regla
`validarAvanceCondicionadoRn612` era privada de `AsistenteInscripcionServiceImpl`
y solo corría en la validación final ("Simular reinscripción"). La decisión
RN 6.1 sí estaba disponible en la ruta del botón (real, REG-06-02: CTR-01
aplicado, sin acceso ordinario, sin RN 6.4) y la UD de 5.º se reconocía; lo que
faltaba era la regla.

**Corrección:** regla común `ReglaAvanceCondicionadoRn612`, llamada desde el
Simulador V2 (con la evaluación V2 de la selección) y desde la validación del
Asistente (ya no solo en la final). Texto: «Para inscribir UD de 5.º debes
incluir primero tus pendientes ofertadas: DESOCIOL.» (vista gestor: «…el
estudiante debe incluir primero sus pendientes ofertadas…»).

Ruta real con datos (harness de solo lectura, `simularSombra`):

| Selección REG-06-02 | Antes | Después |
|---|---|---|
| PRINVEST, DEDEPFAM, DEDEFBAN, DEECONOM, DEDEAUTO (sin DESOCIOL) | válida | rechazada: `PENDIENTE_OMITIDA_AVANCE_CONDICIONADO` (DESOCIOL) |
| las 5 pendientes + DEDEAUTO | válida | válida |

| Prueba | Criterio |
|---|---|
| `ValidarSeleccionRn612RutaBotonTest#omitirPendienteOfertadaConUdDeQuintoSeRechaza` | Ruta del botón: rechazo con el texto exacto (falla antes del cambio). |
| `ValidarSeleccionRn612RutaBotonTest#pendientesIncluidasYCargaDentroDelMaximoEsValida` | Con las pendientes y 6 UD: válida. |
| `AvanceCondicionadoValidacionRn612Test` (3) | Regla común: omisión, sin motivo con todas, 5.º sin antecedente. |

**Regresión de `2f7803d0`** (worktree con ese mismo árbol): basegestor `Tests run: 952, Failures: 0, Errors: 0, Skipped: 0`; gestorWeb `Tests run: 201, Failures: 0, Errors: 0, Skipped: 0`.

## Hallazgo 2 (validación 11-12-2026) — Restricciones con texto propio

**Estado:** Cerrado con commit; pendiente de validación en pantalla.

**Causa:** el Simulador V2 emitía la carga como «La selección contiene 7 UD y
excede la carga máxima 6 determinada por RN-4.2.», sin «Clave:». El bean agrupaba
todo motivo no reconocido en «Restricción curricular: revisa su detalle en el
mapa curricular», y como claves usaba todas las seleccionadas.

**Corrección:**

- Carga: «Seleccionaste 7 UD; el máximo con situación irregular es 6 (RN 4.2).»
  (mínimo: «Seleccionaste N UD; el mínimo … es M (RN 4.1).»; con pendiente
  interbloque, RN 4.3). Vista gestor: «El estudiante seleccionó…».
- El bean muestra cada restricción por código de motivo, con su título y su
  texto. Las claves solo aparecen cuando el motivo las indica; se eliminó
  «revisa su detalle en el mapa curricular».
- Los motivos V2 que caían en el texto genérico ahora tienen texto propio en el
  Simulador:
  - RN 6.4: `REZAGO_SEVERO*`;
  - bajas, sanción, medida administrativa, egreso, estatus, inactividad;
  - límites de intentos y de mejora de promedio; cupo;
  - avance de créditos, requisito curricular;
  - interbloque;
  - RN 7.1: `OPTATIVA_*`.

  Los que ya lo tenían conservan su texto: seriación, sin oferta, datos
  insuficientes, reprobada, RN 6.1.2 y RN 7.1/7.1.1.

| Selección REG-06-02 (real, `simularSombra`) | Antes | Después |
|---|---|---|
| 5 pendientes + DEDEAUTO + DEINMPDH (7 UD) | «Restricción curricular: revisa su detalle en el mapa curricular (las 7 claves)» | «Carga máxima excedida: Seleccionaste 7 UD; el máximo con situación irregular es 6 (RN 4.2).» |

| Prueba | Criterio |
|---|---|
| `ValidarSeleccionRn612RutaBotonTest#excesoDeCargaConTextoPropio` | Ruta del botón: texto exacto de carga (falla antes). |
| `ResultadoSimulacionMotivoPropioTest` (2) | Bean: carga y 6.1.2 con texto propio, sin «mapa curricular»; gestor en 3.ª persona (falla antes). |
| `TablaCurricularAsistidaBloque10ETest` | Seriación: «Existe un prerrequisito pendiente para la UD seleccionada (EMVC).» (antes fijaba el texto genérico). |
| `SimuladorCurricularV2ServiceTest#gc18…` | RN 4.3 con el formato «(RN 4.3)». |

**Regresión de `edbbff00`** (mismo árbol): basegestor `Tests run: 953, Failures: 0, Errors: 0, Skipped: 0`; gestorWeb `Tests run: 203, Failures: 0, Errors: 0, Skipped: 0`.

## Hallazgo 3 (validación 11-12-2026) — QA-F: BAIDOCUM B1 no desmarcable con RN 6.4

**Estado:** Cerrado con commit; pendiente de validación en pantalla (QA-F).

**Diagnóstico** (datos reales, solo lectura):

- El servicio entrega BAIDOCUM B1 preseleccionada, `desmarcable=true` y
  `seleccionable=true`, con prioridad «Regularización (reprobada)».
- En el bean, `AsistenteCurricularV2ResultadoAdapter` cambia la prioridad de
  toda decisión prioritaria a «PRIORITARIA».
- Con RN 6.4 activa, `isSeleccionableEnSimulador` solo permite filas de
  regularización. `esFilaRegularizacion` reconocía las etiquetas P-7 (corrección
  `a77a1e33`), pero no «PRIORITARIA».
- Por eso las obligatorias de 3.º («Pendiente (nunca inscrita)») ya eran
  desmarcables y BAIDOCUM B1 no. B2 (misma clave, prioridad «BAJA») tampoco era
  elegible con RN 6.4.

**Corrección:**

- Son fila de regularización la reprobada prioritaria y el gemelo B2 de una UD de
  regularización (misma clave y semestre).
- B2 sigue inhabilitada mientras B1 está marcada; al desmarcar B1 se habilita.
- RN 6.4 sigue impidiendo agregar UD ajenas a regularización. La validación
  alerta si se omite una prioritaria (`advertirPrioritariasOmitidas`).

| Prueba | Criterio |
|---|---|
| `ReprobadaPrioritariaDesmarcableRn64Test` | Ruta real del adaptador V2 (prioridad «PRIORITARIA»): B1 modificable; B2 inhabilitada con B1 marcada y habilitada al desmarcarla; UD nueva sigue bloqueada (falla antes: «B1 preseleccionada es modificable»). |

**Regresión** (mismo árbol del commit): basegestor `Tests run: 953, Failures: 0, Errors: 0, Skipped: 0`; gestorWeb `Tests run: 204, Failures: 0, Errors: 0, Skipped: 0`.

## Hallazgo 4 (validación 11-12-2026) — B1, Recomendación de GISTIT03 (AV-02-01)

**Estado:** Cerrado con commit; pendiente de validación en pantalla (AV-02-01).

**Diagnóstico:**

- La Situación ya seguía 11-G.1. La Recomendación caía en el texto genérico
  final de `construirRecomendacionDetalle`.
- Causa: `resolverAntecedenteDetalle` exige clave y nombre del antecedente, pero
  `FichaDescProgramaServiceImpl.mapProgramas` arma el antecedente solo con su
  `idPrograma`. Por eso el antecedente quedaba `null`.
- La prueba de `a0c0841b` construía el antecedente con clave y nombre, y no
  reproducía la ruta real.
- `SELECT` de solo lectura: la ficha de GISTIT03 tiene como antecedente a
  GISTIT02.
- No es una rama por "sin oferta": la UD por cursar con antecedente no acreditado
  usa la misma rama con o sin oferta.

**Corrección:** el Mapa conserva las fichas completas del plan
(`fichasProgramaDetalle`) y resuelve con ellas la clave y el nombre del
antecedente. Texto: «Acredita la unidad didáctica antecedente GISTIT02 –
Seminario de titulación 02 para poder registrar esta unidad didáctica…» (gestor:
«El estudiante debe acreditar la unidad didáctica antecedente GISTIT02 – …»).

| Prueba | Criterio |
|---|---|
| `MapaPanelDetalle11GTest#antecedenteSoloConIdSeResuelveConLaFichaDelPlan` | Antecedente solo con id, como en la ruta real; vistas estudiante y gestor (falla antes con «Continúa revisando a detalle…»). |

**Regresión** (mismo árbol del commit): basegestor `Tests run: 953, Failures: 0, Errors: 0, Skipped: 0`; gestorWeb `Tests run: 205, Failures: 0, Errors: 0, Skipped: 0`.

## Hallazgo 5 (validación 11-12-2026) — Acción de UD de 5.º condicionadas

**Estado:** Cerrado con commit; pendiente de validación en pantalla (REG-06-02).

`aplicarCondicionRn61Simulador` cambiaba el estatus y la situación de la UD de
5.º en avance condicionado, pero conservaba la acción genérica («Se sugiere
incluirla para fortalecer el avance curricular del estudiante»). Ahora la acción
es: «Puedes incluirla si la carga incluye primero PRINVEST, DEDEPFAM, DESOCIOL,
DEDEFBAN y DEECONOM y no excede 6 UD.» Vista gestor: «Puede incluirse si la
carga…».

| Prueba | Criterio |
|---|---|
| `AccionQuintoCondicionadoRn61Test` | Estudiante y gestor (falla antes: «Conviene incluirla para fortalecer tu avance curricular.»). |

**Regresión** (mismo árbol del commit): basegestor `Tests run: 953, Failures: 0, Errors: 0, Skipped: 0`; gestorWeb `Tests run: 206, Failures: 0, Errors: 0, Skipped: 0`.

## Barrido final de redacción (liberación sin R4/R6)

**Estado:** Cerrado con commit; pendiente de validación en pantalla. R4 y R6
quedan fuera de esta liberación (segunda entrega).

**Método:**

1. Barrido de solo lectura con datos reales, fuera del repositorio. Instancia los
   beans del Asistente, el Hub y el Mapa con los servicios reales y corre los
   mismos pasos de `init`. Perfiles QA-F (RN 6.4), REG-06-02 (RN 6.1
   condicionado) y AV-01-01 (regular), en vista estudiante y gestor. Incluye
   "Validar selección" con la preselección y con una variante.
2. Revisión de los textos enlazados en las vistas con las reglas del punto 4.
3. Prueba permanente `BarridoTextosVisiblesTest`. En su primera corrida, antes
   de la segunda ronda de correcciones, falló con 25 textos.

Cobertura del Hub en el barrido real: solo dos getters de primer nivel; los
demás dependen del expediente. Los textos V2 del Hub siguen cubiertos por la
prueba (temas de orientación) y por sus pruebas propias.

### Textos corregidos (antes → después)

| # | Dónde | Antes | Después |
|---|---|---|---|
| 1 | Simulador, acción de UD de 5.º condicionada | «Puedes incluirla si la carga incluye primero PRINVEST, …, DEDEFBAN y DEECONOM y no excede 6 UD.» | «Puedes incluirla si antes incluyes PRINVEST, DEDEPFAM, DESOCIOL, DEDEFBAN y DEECONOM, sin exceder 6 UD.» / gestor: «Puede incluirse si la carga incluye antes …, sin exceder 6 UD.» |
| 2 | Simulador, detalle normativo (gestor) | «Obligatoria pendiente de un semestre anterior: se integra a tu regularización.» | «…se integra a la regularización del estudiante.» Todo texto visible del Simulador en vista gestor pasa por `textoVisible` (detalle normativo, motivos, acción y advertencias de validación). |
| 3 | Simulador, obligatorias de 1.º a 4.º con avance condicionado (REG-06-02) | «Disponible para inscripción.»; prioridad «Ordinaria» | «Pendiente de 1.º a 4.º: inclúyela antes de cualquier UD de 5.º (RN 6.1.2).» (gestor: «…debe incluirse…»); estatus «Recomendada»; prioridad «Prioritaria»; acción «Inclúyela en tu carga antes de cualquier UD de 5.º.» |
| 4 | Diagnóstico, UD reprobadas pendientes | «Estado: NO_ACREDITADA. … Prioridad: PRIORITARIA» (también «BAJA», «Pendiente (nunca inscrita)») | «Estado: No acreditada. … Prioridad: Prioritaria.» (etiquetas visibles) |
| 5 | Diagnóstico, Regla aplicada | «RN-4.2 d: semestre de referencia=3 (criterio=REFERENCIA_6_9)» | «RN 4.2 d: semestre de referencia 3.º (RN 6.9).» |
| 6 | Simulador, periodo activo (gestor) | «…está activo: puedes validar y confirmar tu selección.» | «…está activo: el estudiante puede validar y confirmar su selección.» |
| 7 | Diagnóstico, estado del periodo (gestor) | «En periodo activo puedes simular, validar y confirmar tu selección final.» | «En periodo activo el estudiante puede simular, validar y confirmar su selección final.» (y su variante de cursamiento) |
| 8 | Simulador, aviso de pendientes sin oferta | «Tienes 1 UD pendiente sin oferta…; puedes consultarlas…» (gestor igual) | «…puedes consultarla…» (concordancia); gestor: «El estudiante tiene N UD pendientes sin oferta…; puede consultarlas…» |
| 9 | Asistente virtual, diagnóstico regular (gestor) | «No presentas unidades didácticas pendientes… Continúa así…» | «Situación académica regular. El estudiante no presenta unidades didácticas pendientes de acreditar.» |
| 10 | Validación, encabezado | «La selección del estudiante tiene restricciones que deben revisarse.» / «Tu selección tiene restricciones que debes revisar.» | «…tiene restricciones; se detallan a continuación.» |
| 11 | Validación, optativa repetida | «no puedes inscribir la misma UD optativa más de una vez en este periodo» | «la misma UD optativa no puede inscribirse más de una vez en el periodo» |
| 12 | Validación, mensajes de RN 7.1 / 7.1.1 | «solo puedes…», «tienes 7 de 8…», «no puedes dejar…», listas «A, B» y «…, y únicamente…» | Impersonales: «solo se puede inscribir…», «hay 7 de 8…», «no se puede dejar…»; listas «A, B y C» |
| 13 | Validación, mensaje general del Simulador | «reglas academicas» | «reglas académicas» |
| 14 | Mapa, Recomendación de UD en curso | «Revisar a detalle cada unidad didáctica permite conocer su impacto…» / «Continúa revisando…» | «No requiere acción: espera el resultado de la unidad didáctica.» (gestor: «…el resultado… está pendiente.») |
| 15 | Mapa, Recomendación de UD por cursar sin antecedente | «Continúa revisando a detalle cada unidad didáctica…» | «Podrás inscribirla cuando tenga oferta y corresponda a tu carga del periodo.» (gestor: «Puede inscribirse…») |
| a | Validación, prueba C (REG-06-02) | Dos restricciones: «Restricción curricular: Se rebasa el máximo… (BAICAMPO)» y «Más de una optativa en el mismo bloque: solo puedes… por bloque y semestre (PRINVEST, BAIDOCUM, DEDEPFAM…)» | Una sola: «Optativas nuevas (RN 7.1): RN 7.1: en cada bloque del periodo solo se puede inscribir una optativa por primera vez; en el bloque 1 se seleccionaron BAIDOCUM y BAICAMPO. Los recursamientos…». El Simulador ya no agrega los motivos por UD del motor que duplican la regla común (`OPTATIVA_LIMITE_SELECCION`, `…_SEMESTRE_REFERENCIA_PRIMERO`, `…_OTRO_SEMESTRE_SOLO_REGULAR`). Los demás motivos V2 tienen título propio. |
| b | Simulador, aviso amarillo y bloqueo con UD de 5.º | «Para incluir UD de quinto debes conservar PRINVEST…» / «Ya puedes modificar PRINVEST…»; casilla de PRINVEST bloqueada | Sin bloqueo y sin aviso (RN 6.3 b); la omisión la rechaza "Validar selección" (RN 6.1.2 d). |
| c | Validación, prioritarias omitidas (QA-F con BAIDOCUM B2) | «No seleccionaste UD prioritarias ofertadas: CFCRVPUB, CFDEPUBL.» (sin oferta) | Sin advertencia. Solo prioritarias ofertadas cuya clave no se eligió en ningún bloque. Texto impersonal: «La UD prioritaria ofertada X no está en la selección; se recomienda incluirla para regularizar.» |
| d | Simulador, BAIDOCUM B2 con B1 desmarcada (QA-F) | «La prioridad actual es regularizar…» / «…fortalecer el avance curricular…» | Hereda de B1: «Adeudo vigente: se regulariza recursando la misma UD.» / «Se sugiere incluirla en la carga de regularización del estudiante.» |
| e | Proyección, pie común (AV-03-02, 2 adeudos) | «En todas las propuestas, si el estudiante tiene 4 o más UD reprobadas…» | Se retira: sin RN 6.4 no aplica y con RN 6.4 ya está en cada tarjeta. |
| f | Simulador, aviso con RN 6.4 (Prioridades, punto 5) | Solo el texto N3 | N3 + datos del estudiante. QA-F: «1 UD de las 4 reprobadas está disponible en 2027-1. 3 UD no se ofertan en 2027-1; revisa el Mapa curricular dinámico.» (gestor: «…puede revisarse en el Mapa curricular dinámico.»). Las partes en cero se omiten; el aviso se muestra siempre que aplique RN 6.4. |
| g | Simulador, detalle de la UD (ícono del ojo) | Etiqueta «INFORMACION» / «ALTA» / «MEDIA» con estilo de botón junto a cada motivo | Se retira la etiqueta. |
| 16 | Validación final, observación de optativa opcional (gestor, AV-01-01) | «Optativa opcional; puedes cursarla para ampliar tu trayectoria académica.» | «Optativa opcional; el estudiante puede cursarla para ampliar su trayectoria académica.» (hallado por el barrido con datos reales) |

Comprobación con datos reales (solo lectura, ruta `simularSombra`):

- Prueba C de REG-06-02: RN 4.2 (7 UD) y una sola restricción «Optativas nuevas (RN 7.1)» con BAIDOCUM y BAICAMPO.
- QA-F con BAIDOCUM B2 y las 4 obligatorias de 3.º: «Escenario académico válido», sin advertencias.

### Pruebas

| Prueba | Criterio |
|---|---|
| `BarridoTextosVisiblesTest` | Textos enlazados del Asistente (generales, por fila, por alternativa), detalle normativo, acción, riesgo, motivos, mensajes de validación de las reglas reales, panel del Mapa y temas del Hub. Perfiles RN 6.4, RN 6.1 condicionado y regular; vistas estudiante y gestor. Falla con: código técnico, mensaje genérico conocido, concordancia, lista con dos «y» o «, y», cifra pegada a «UD», palabra sin acento o segunda persona en gestor (excepto Mensaje sugerido). |
| `AccionQuintoCondicionadoRn61Test` (2) | Puntos 1 y 3, estudiante y gestor. |
| `PruebaCOptativasYPrioritariasTest` (2) | (a) ruta del botón con el motivo del motor; (c) prioritarias sin oferta y B2 que cubre a B1. |
| `GemeloB2HeredaRegularizacionTest` | (d) ruta real `construirSemestres` con el adaptador V2. |
| `PreseleccionPeriodoInscripcionBloque13Test#rutaRealDelBeanNoBloqueaPendienteAlSeleccionarQuinto` | (b) sustituye a la prueba que fijaba el bloqueo. |
| `AvisoRn64SimuladorDatosTest` (2) | (f) QA-F 1 de 4 y 3 sin oferta, estudiante y gestor; omisión de partes en cero. (g) la vista no conserva la etiqueta. |
| Actualizadas por texto reemplazado | `Bloque10ETest` (encabezado y optativa repetida), `Bloque10DTest` y `TextosOfertaYPerspectivaGestorTest` (nota común), `VistaGestorBloque11DBisTest` (Mapa), `Bloque11BTest` (concordancia «consultarla»), `ReglaOptativasRn711Test` y `SimuladorCurricularV2ServiceTest#f14B25` (listas con «y»). |

**Regresión** (mismo árbol del commit): basegestor `Tests run: 955, Failures: 0, Errors: 0, Skipped: 0`; gestorWeb `Tests run: 211, Failures: 0, Errors: 0, Skipped: 0`.

**Barrido con datos reales sobre el árbol corregido** (antes de f, g y del punto 16):

- Cobertura: QA-F, REG-06-02 y AV-01-01, vistas estudiante y gestor. Unos 19 700
  textos, sin errores de ejecución.
- Único hallazgo real: el punto 16, que se corrigió. Se agregó al perfil regular
  de la prueba; con el texto anterior la prueba falla.
- Los demás hallazgos del verificador se revisaron uno por uno y no requieren
  cambio:
  - textos crudos de `contexto` y campos de las filas de Proyección que la vista
    no pinta (`estatusPeriodo`, `accionSugerida`);
  - «1 UD de 4 UD reprobadas está disponible» (concordancia correcta);
  - «agrega» y «reduce» en tercera persona;
  - la lista exterior de la plantilla aprobada de RN 6.1 («incluir A, B y C, no
    exceder 6 UD y tener…»);
  - el Mensaje sugerido, que va al estudiante.
- Se conserva «Se sugiere incluirla para fortalecer el avance curricular del
  estudiante» como acción de optativas nuevas del semestre de referencia: la
  causa es esa.

## Ajuste previo al tag (validación de e45df462)

**Estado:** Cerrado con commit; pendiente de validación en pantalla.

`e45df462` validado en pantalla (11-12-2026):

- prueba C y prueba B;
- QA-F en vistas gestor y estudiante;
- AV-03-02;
- sin la etiqueta «INFORMACION»;
- sin el aviso de PRINVEST.

| # | Dónde | Antes | Después |
|---|---|---|---|
| 1 | Asistente virtual, «Simular carga» | Texto fijo: «Utiliza el simulador para integrar primero tus unidades didácticas no acreditadas, si no se ofertan, puedes registrar optativas…» (falso con RN 6.4) | Por caso, con los adeudos V2 (RN 6.4 > reincorporación > 1–3 adeudos > seriación > carga ordinaria). Con RN 6.4: «Integra primero tus UD reprobadas con oferta y tus obligatorias de semestres anteriores; no puedes inscribir UD nuevas mientras tengas 4 o más reprobadas.» Con 1–3 adeudos: «Integra primero tus UD reprobadas con oferta; si no se ofertan, puedes completar tu carga con obligatorias no seriadas u optativas elegibles.», más la condición RN 6.1 si aplica. Sin adeudos: «…proyectar tus UD del próximo periodo {periodo} con una carga equilibrada, sin exceder {n} UD.» Cada caso tiene versión gestor en 3.ª persona. |
| 1 | Asistente virtual, «Confirmar selección» | Textos fijos por escenario local (seriación antes que adeudos) | Por caso. Con RN 6.4: «Confirma que tu selección incluya solo UD de regularización…». Con 1–3 adeudos: «…incluya primero tus UD reprobadas con oferta, sin exceder {n} UD.», más la condición RN 6.1. Versión gestor en 3.ª persona. |
| 1 | Asistente virtual, «¿Qué debo elegir?» | La lista de regularización comparaba la etiqueta exacta «Regularización»; con las etiquetas actuales quedaba vacía y omitía las reprobadas | Usa las etiquetas vigentes (incluye prioritarias V2), por clave y con lista natural; agrega la condición RN 6.1 cuando aplica. Con RN 6.4 ya usaba el texto N3. |
| 1 | Asistente virtual, «Validar seriación» / «Paquete de evidencia» / panel «Escalar caso» | Regla de respaldo cruda: «RN-4.2 d: semestre de referencia=5 (criterio=REFERENCIA_6_9)» | «RN 4.2 d: semestre de referencia 5.º (RN 6.9).» La respuesta principal sigue siendo la regla dominante V2. |
| 2 | Simulador, detalle de la UD (ícono del ojo) | El motivo salía dos veces (título en negritas y la misma descripción) | Si título y descripción son iguales, solo se muestra la descripción. |

| Prueba | Criterio |
|---|---|
| `AsistenteVirtualAccionesPorCasoTest` (3) | «Simular carga» y «Confirmar selección» con 4, 2 y 0 adeudos, estudiante y gestor; la vista no repite el motivo. |
| `BarridoTextosVisiblesTest` (ampliada) | Recorre además las respuestas de cada acción del Asistente virtual (salvo el Mensaje sugerido) en los tres perfiles y las dos vistas. Al ampliarla encontró la regla cruda del respaldo del Paquete de evidencia (corregida). |

**Regresión** (mismo árbol del commit): basegestor `Tests run: 955, Failures: 0, Errors: 0, Skipped: 0`; gestorWeb `Tests run: 214, Failures: 0, Errors: 0, Skipped: 0`.

## Integración con sandbox (origin/sandbox e494d9ce)

**Estado:** Merge local `a35a1b37`. **Sin tag ni push**: los 19 controles no coinciden con la línea base (condición 5 no cumplida). Se requiere coordinar con Inscripción.

### Cambio de ambiente (informativo)

- **BD local:** MySQL 5.7.42 → **8.0.45** (Docker), misma base y usuario, igual que desarrollo y producción.
  - Collation `utf8mb4_0900_ai_ci` (NO PAD).
  - `sql_mode` agrega `ONLY_FULL_GROUP_BY` a `STRICT_TRANS_TABLES`.
- **Datos:** dump productivo. Para pruebas, solo en local, se abrió la ventana 2027-1. No se lleva a scripts ni al repositorio.
- **Driver JDBC del módulo `com.mysql` de WildFly:** 5.1.23 → 5.1.49.
- **Arnés de solo lectura (fuera del repo):**
  - usa el driver 5.1.49;
  - usa `sessionVariables=transaction_read_only=1`, porque MySQL 8 eliminó `tx_read_only`.
  - Esto no afecta el código de la aplicación.

### 1. Línea base en MySQL 8 (b623d85d, solo lectura)

| Control | Resultado |
|---|---|
| 19 controles: cifras, preselección, referencia y reprobaciones históricas | Idénticos a la corrida en 5.7. Única diferencia: la columna `REPROB_HIST`, que el arnés agregó después; sus valores coinciden con los registrados (REG-06-02 = 22). |
| Detalle: escenarios, seriación, RN 6.1, pendientes, simulación (668 líneas) | Dos corridas iguales; sin efecto de orden sin `ORDER BY`. |
| Diferencias por datos (dump más reciente) | Ninguna |
| Diferencias por MySQL 8 (`sql_mode`, NO PAD, orden) | Ninguna |
| Variables de los casos | Los 29 ids existen en el dump. Las de QA-A, QA-B, QA-C y QA-E se recuperaron de sesiones anteriores y se agregaron al archivo de variables. |

### 2. Reporte previo al merge

**a. `git diff --stat 9446d4a4..origin/sandbox`:** 18 archivos, +3236/−71.

- Archivos de Asistente, Mapa, Historial, Hub, Motor V2 o sus xhtml: **ninguno**.
- Archivos que tocaron las dos ramas: `InscripcionRepository.java` e `InscripcionFacadeImpl.java`.

| Archivo de sandbox | Dueño |
|---|---|
| `EvaluacionInscripcionRepository`, `OptativasAdicionalesRepository`, `ControlAvanceInscripcion`, `EstadoAcademicoDTO`, `InscripcionContextoDTO`, `InscripcionFacade` | Inscripción |
| `InscripcionRepository` (+1 línea), `InscripcionFacadeImpl` | Compartidos: Inscripción, más nuestra ruta de consulta |
| `inscripcion.xhtml`, `inscripcionManual.xhtml`, `InscripcionBean`, `InscripcionManualBean` | Inscripción |
| `AuthSuccessHandler`, `VistaInicialLogin`, `ParametroSistemaBean`, `ParametrosSistema.xhtml` | Plataforma (login y parámetros) |
| `R101_validacion_cambios_rn_inscripcion.sql`, `actualizacion_claves_pe2024.sql` | Inscripción y BD; no se ejecutaron |

**b. 2e82becb, semestre de referencia.**

- El algoritmo coincide con RN 6.9 y con `SemestreReferenciaV2`: mayor semestre de obligatoria con inscripción formal + 1, con tope en el mapa y exclusiones por baja temporal completa e interbloque.
- En MySQL 8 la consulta de 7c065eac, que fallaba en 5.7, ya corre sin ajuste.

Con datos reales, solo lectura:

| Caso | Motor V2 (RN 6.9) | Inscripción en sandbox | Inscripción en b623d85d |
|---|---|---|---|
| QA-F | 5 | sin referencia («periodo académico no comprobado») | 5 |
| REG-06-02 | 3 | 3 | 7 |
| REG-04-02 | 5 | sin referencia (mismo motivo) | 7 |
| AV-03-02 | 5 | sin referencia (mismo motivo) | 7 |
| REG-10-02 | 7 | sin referencia (mismo motivo) | 7 |

En los cuatro casos sin referencia hay una inscripción cuyo evento no existe en `tbl_eventos`. El `groupbase` de esa inscripción termina en código de periodo `…-2403-…` (tres casos) o `…-2401-…` (uno). No se modificó su código: se reporta para coordinar.

**c. 50c2544a.** Toca solo `alumnoView/inscripcion.xhtml`, la pantalla de Inscripción: quita «Semestre de referencia: N». El texto N1 del Asistente y del Mapa sigue en `tablaCurricularAsistida.xhtml` y `mallaCurricularAlumno.xhtml`. **No detiene el merge.**

**d. caa84f88.**

- Cambia `AuthSuccessHandler`: después del login envía `302` con `Location` relativa al contexto, en vez de `DefaultRedirectStrategy`.
- Cubre la entrada al sistema.
- Nuestras pantallas (Hub, Historial, Mapa, Asistente) ya usaban navegación relativa (pendiente 14-7, cerrado), así que no requieren nada adicional.

**e. Push fast-forward.** `origin/feature/integracion-ajustes-motor-v2-sandbox-20261206` = `b623d85d`, ancestro de HEAD: **sí**.

### 3. Merge y conflictos

- Comando: `git merge --no-ff origin/sandbox` → commit `a35a1b37`, padres `b623d85d` y `e494d9ce`.
- `InscripcionRepository.java` se mezcló sin conflicto y conserva `obtenerImpedimentosAvanceV2`.
- Los 4 archivos sin rastrear de `documentacion/` no se agregaron.

`InscripcionFacadeImpl.java`, 3 bloques:

| Bloque | Motor V2 (HEAD) | Inscripción (sandbox) | Quedó |
|---|---|---|---|
| `obtenerContextoInscripcion` (apertura) | `construirContextoInscripcion(id, true, false)` y luego `validarVigenciaProcesos(actual, false)` | `construirContextoInscripcion(id, true)`; la vigencia se valida dentro | `construirContextoInscripcion(id, true, false)`, sin la validación aparte (lógica de Inscripción, firma de 3 parámetros) |
| `construirContextoInscripcion` | `validarOmisionReinscripcion(contexto, false, modoConsulta)` | `if (validarInscripcionPrevia) validarVigenciaProcesos(contexto, false);` y luego `validarOmisionReinscripcion(contexto, false)` | El orden de Inscripción, más `modoConsulta`. La consulta (`validarInscripcionPrevia=false`) no valida vigencia y conserva la política del incidente 10-12. |
| Validación al finalizar | Omisión `(contexto, true, false)` antes de la vigencia | Vigencia y después omisión `(contexto, true)` | Vigencia y después `validarOmisionReinscripcion(contexto, true, false)` |

Respecto de `origin/sandbox`, el archivo resultante solo difiere en la ruta de consulta: el parámetro `modoConsulta`, `debeEvaluarOmisionEnConsulta` y `debeMostrarAvisoActualizacionConsulta`. No hay llamadas de 2 argumentos pendientes.

### 4. Regresión y controles sobre el merge

**Regresión** (mismo árbol que `a35a1b37`): basegestor `Tests run: 955, Failures: 0, Errors: 0, Skipped: 0`; gestorWeb `Tests run: 214, Failures: 0, Errors: 0, Skipped: 0`.

**19 controles: NO coinciden con la línea base.** 10 de 19 casos cambian. La causa es la oferta que entrega el contexto de consulta de Inscripción (`obtenerContextoInscripcionConsulta`): el Motor V2 la consume y no se modificó.

| Caso | Oferta de Inscripción (UD): b623d85d → merge | Referencia de Inscripción | Efecto en V2 |
|---|---|---|---|
| QA-F | 6 → 2 (solo BAIDOCUM) | 5 → sin referencia | Las 4 obligatorias de 3.º pasan de «Recomendada» a «Bloqueada» (sin oferta); la preselección queda en BAIDOCUM/B1 |
| QA-D | 9 → 4 | 7 → sin referencia | Las UD de 5.º quedan sin oferta; RN 6.1 deja de aplicar (CTR01 sin periodo) |
| REG-10-02 | 6 → 0 | 7 → sin referencia | Sin oferta ni periodo: referencia V2 nula, sin preselección, RN 6.1 no aplica |
| REG-09-01, REG-09-03 | 6 → 2 | 5 → 3 | Las obligatorias de 3.º (RN 6.4) quedan sin oferta |
| AV-09-03 | 10 → 4 | 7 → 5 | Las UD de 5.º quedan sin oferta; RN 6.1 deja de aplicar |
| AV-01-01, AV-09-01, QA-A, QA-C | +1 (EMNOEMSU) y otras UD preseleccionadas | varía | EMNOEMSU pasa a ofertada: «Condicionada», con bloqueo por seriación |
| Los otros 9 | sin cambio en el conteo | varía | Sin diferencias en V2 |

**Lectura.** Las reglas nuevas de Inscripción filtran la oferta:

- referencia nula por «periodo no comprobado»;
- prioridad de obligatorias anteriores;
- `antecedentesElegibles`;
- preselección de pendientes.

Esto es lógica de su equipo. No es un error de la resolución de conflictos: el resultado reproduce su código. El Motor V2 depende de esa oferta, así que el Asistente, el Mapa y el Hub mostrarían estos cambios.

### 5. Tag y push

No se hicieron. Falla la condición «los 19 controles coinciden con la línea base». Merge, regresión y fast-forward sí se cumplen.

### Para coordinar con Inscripción

1. **Referencia «pendiente de conciliación».** Ocurre en 4 de 5 casos de control. La causa es una inscripción con evento inexistente y `groupbase` con código de periodo `…-2403-…`/`…-2401-…`. Con referencia nula, su oferta se reduce o desaparece (REG-10-02 queda con 0 UD).
2. **Confirmar si la reducción de oferta es intencional.** Afecta a QA-F, QA-D, REG-09-01, REG-09-03, REG-10-02 y AV-09-03. Ocurre en la consulta que usan el Asistente, el Mapa y el Hub.
3. **Decidir el criterio para los 19 controles.** Opciones:
   - aceptar las cifras nuevas como línea base, lo que requiere validación en pantalla;
   - que el Motor V2 deje de depender de la oferta filtrada, lo que sería un cambio de diseño para la segunda entrega.

## Tabla de estado del Bloque 16 (única; al 11-12-2026)

Estados: **Corregido** (validado en pantalla por el usuario) · **Cerrado,
pendiente de pantalla** (commit revisado, sin validación visual) · **Requiere
dato** · **Pendiente**.

| Punto | Commit(s) | Estado |
|---|---|---|
| R1–R3, 16-0, incidente 10-12, 16-1 a 16-3 (relevo) | previos a 572b2925 | Corregido |
| Pendiente 1: Situación por identidad curricular (16 de 49, 116/390) | `b9f4dece`, `888ec774` | Corregido |
| D9 optativas adicionales fuera del avance | `4e7655c0` | Corregido (decisión registrada) |
| Pendiente 2: nombre del estudiante | `4e7655c0` | Corregido |
| Pendiente 3: restricción de Proyección | `d02d7179` | Corregido |
| Pendiente 4: Simulador B1/B2 y acción de anteriores | `169bb149` | Corregido |
| Textos de oferta y persona gestor | `9ba1f6a3` | Corregido |
| Hub: prioritarias por clave, UD acreditadas, límite de carga | `f7d08126` | Corregido |
| Asistente virtual: pendientes de registro (16-6) | `51c095bf` | Corregido |
| Historial: reprobaciones históricas / adeudos; aviso único | `ca6a81ff` | Corregido |
| Reprobaciones históricas = 22 (REG-06-02) | — | Corregido / validado |
| Asistente virtual gestor desde la ruta V2 (a–e) | `a9b30360` | Corregido |
| Bloqueadas por seriación Hub = Asistente | `d24291c0` | Corregido (validado en pantalla 11-12-2026: QA-F sin la viñeta y 0 en el Asistente) |
| Orden RN de prioritarias | `cfcad9ae` | Corregido (Hub y tabla de reprobadas de REG-04-02) |
| Paquete de evidencia: regla dominante | `a55bbfe1` | Corregido (validado en pantalla 11-12-2026: REG-06-02 con «RN 6.3…» y sin "." suelto) |
| Optativas "Opcional": texto y persona | `9a74ddc4` | Cerrado, sin caso visible (con las 8 requeridas sin cubrir ya no aparece "Opcional" en los casos de prueba) |
| Resumen técnico sin partes en cero | `09953512` | Cerrado, pendiente de pantalla |
| Optativas gemelas "Recomendada" | `22d620bb` | Corregido (validado en pantalla 11-12-2026: B1 y B2 en REG-06-02) |
| Observación técnica: seriación en UD acreditadas | `a0018803` | Registrada (mejora del motor) |
| 16-M N6 (total del plan) | previos | Cerrado, pendiente de pantalla (REG-04-02 162/340) |
| 16-M N7 (AV-01-01) | `b51b2d93` | Requiere dato (correspondencia de abreviaturas y fuente de la exportación) |
| 16-M B1 | `a0c0841b`, `9b507434` | Corregido (DETELEGI, GISTIT02 y GISTIT03 validados 11-12-2026) |
| 16-M B2 (RN 6.4 en el Mapa) | `b6f0b744` | Corregido |
| 16-M A9 | `9fbdddf0` | Cerrado, pendiente de pantalla |
| R7 terminología | `92b61552` | Cerrado, pendiente de pantalla |
| RN 6.1: periodo normativo, impedimentos, seriación por UD | `8bb6df2a`, `2b4f6b64`, `80b1df6c` | Cerrado (revisado conforme) |
| RN 6.1: consulta (5.º «Condicionada (RN 6.1)», lista, Regla aplicada) | `75bf0439` | Corregido (REG-06-02, AV-03-02) |
| Hallazgo 1: "Validar selección" aplica RN 6.1.2 d | `2f7803d0` | Corregido (validado 11-12-2026: prueba B sin DESOCIOL rechazada, gestor en 3.ª persona; prueba A válida con 6 UD) |
| Hallazgo 2: restricciones con texto propio (carga RN 4.2) | `edbbff00` | Corregido (validado 11-12-2026: 7 UD con texto RN 4.2) |
| Hallazgo 3: BAIDOCUM B1 desmarcable con RN 6.4; B2 al desmarcar | `913560e9` | Corregido (validado 11-12-2026: QA-F desmarca B1 y elige B2) |
| Hallazgo 4: Recomendación de GISTIT03 con GISTIT02 | `9b507434` | Corregido (validado 11-12-2026) |
| Hallazgo 5: acción de UD de 5.º condicionadas | `2944175d` | Cerrado, pendiente de pantalla (REG-06-02); redacción final en el barrido |
| Barrido final de redacción (liberación sin R4/R6) | `e45df462` | Corregido (validado 11-12-2026: C, B, QA-F gestor/estudiante, AV-03-02, sin «INFORMACION», sin aviso de PRINVEST) |
| Ajuste previo al tag: Asistente virtual por caso; motivo sin repetir | `b623d85d` | Cerrado, pendiente de pantalla |
| Integración con sandbox (e494d9ce) y cambio a MySQL 8.0.45 | `a35a1b37` (merge local) | Pendiente: los 19 controles difieren por la oferta de Inscripción; sin tag ni push |
| RN 6.1 en Proyección | `3fed92db` | Corregido (validado 11-12-2026: AV-03-02, tres tarjetas) |
| Preselección desmarcable con 6.4; orden de reprobadas | `a77a1e33` | Orden: Corregido. Desmarcable: obligatorias de 3.º Corregido; BAIDOCUM B1 → hallazgo 3 |
| R5 (RN 7.1.1) | `cc973109` | Corregido (prueba D de optativas, REG-06-02) |
| R5 complemento RN 7.1 d/e | `80e9548d` | Cerrado, pendiente de pantalla |
| R4 (RN 8.1 interbloque) | — | Fuera de esta liberación (segunda entrega) |
| R6 (causas con 0 UD disponibles) | — | Fuera de esta liberación (segunda entrega) |
| Pendientes del Bloque 14 (14-3 a 14-5, 14-8) | — | Pendiente (parte absorbida por el 16) |
| Decisiones de áreas D1–D8 | — | Textos por omisión; pendientes de decisión |
| Cierre: tabla para QA, push con autorización, manual | — | Pendiente |
