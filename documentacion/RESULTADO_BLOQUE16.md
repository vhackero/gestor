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

Las optativas requeridas pendientes por baja autorizada se incorporan después
de las obligatorias preseleccionadas y antes de cualquier optativa nueva. La
regla sólo opera cuando aún faltan optativas requeridas; por ello no desplaza
una obligatoria ni convierte una optativa adicional en prioritaria.

| Evidencia adicional | Resultado |
|---|---|
| `AsistenteInscripcionPrioridadesTest#bloque16Rn42PreseleccionaOptativaConBajaDespuesDeObligatoriasYAntesDeNueva` | La optativa pendiente por baja queda después de la obligatoria y antes de la optativa nueva, que no se preselecciona. |
| `AsistenteInscripcionPrioridadesTest#bloque16Rn42OrquestaPublicamenteBajaYEvitaDuplicarOptativaEntreBloques` | La ruta pública preselecciona una sola variante de la optativa con baja y conserva el orden posterior a la obligatoria. |
| `AsistenteInscripcionPrioridadesTest#bloque16Rn42OrquestaPublicamenteObligatoriaConBajaSinBloquearLaNoOfertada` | La obligatoria con baja ofertada queda preseleccionada; si no hay oferta, se informa sin bloquear. |

### Evidencia A5 y A7

La consulta de solo lectura sobre bajas aplicadas (`contabilizar = 1`) confirmó
la fuente verificable para REI-01-01, REI-01-03, REI-02-01 y REI-02-02. La
orquestación selecciona solo la UD que además está ofertada y es elegible; una
baja sin oferta permanece informativa y no bloqueada. Las claves observadas
fueron: REI-01-01 (`BAICAMPO`, `BAIDOCUM`, `CFESMPCI`, `CFGEGUBE`,
`CFPLLPEI`, `CFSINPDE`), REI-01-03 (`AGADPCGL`, `AGADPPRI`, `AGADRIES`,
`AGECNFPU`), REI-02-01 (`GIANDSIN`) y REI-02-02 (`CFCOAPUB`).

Para REG-04-02, REG-04-03, REG-06-02, REG-06-03, REG-09-03, AV-09-01 y
AV-09-02, A5 usa la identidad curricular: si una optativa se publica en B1 y
B2, se conserva la primera por orden B1, B2 y no se preselecciona la segunda.
La ruta pública de R2 es
`AsistenteInscripcionServiceImpl#aplicarPreseleccionPeriodoInscripcion`; los
auxiliares privados se conservan como implementación, no como contrato de
prueba de las dos reglas añadidas.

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

## Tabla de control 16-7

| ID | Origen | Acción | Causa | Prueba / evidencia | Estado |
|---|---|---|---|---|---|
| R1 | RN v128 / N1 | Semestre de referencia | Fórmula previa por periodos | Pruebas de RN 6.9 indicadas arriba | Corregido |
| R2 | RN v128 / N2 | Orden de preselección y validación final | Las bajas autorizadas y la omisión se trataban de forma parcial | Pruebas y evidencia A5/A7 indicadas arriba | Corregido parcialmente |
| 0, R3-R7, 1a-1e, 2f/A6, 3a-3c, 4a-4h/A3, 5a-5h/A1/A4/A5, 6, N4/N6/N7/B1/B2/A9 | Prioridades y Mapa | Pendiente | Requiere ejecución posterior en el orden indicado | No iniciado en este commit | Pendiente |
