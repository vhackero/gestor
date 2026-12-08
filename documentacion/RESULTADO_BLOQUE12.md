# Resultado Bloque 12 - observaciones del manual v1.2

Fecha de ejecución: 2026-12-06.

## 12-0. Verificación previa de despliegue

El commit `aae5c4e1` está contenido en la rama local de integración. No existe en este entorno una
evidencia verificable del SHA-256 o del manifiesto del WAR desplegado con el que se tomaron las
capturas; por tanto no se afirma que ese despliegue lo incluyera. Se continuó con la corrección
preventiva de 12-A. La validación de 12-F queda para el ambiente de pruebas después de desplegar
este artefacto.

## 12-A. Fuente común de seriación

Se añadió `EstadoSeriacionUnidadDTO` con los estados `SIN_SERIACION`,
`SERIACION_CUMPLIDA`, `CONDICIONADA` y `EN_REVISION`. `AsistenteInscripcionServiceImpl` resuelve
la relación directa contra el universo curricular completo y guarda el resultado en cada
`UnidadDecisionInscripcionDTO`; el adaptador V2 y las vistas consumen ese resultado, sin inferir
de nuevo la seriación a partir de una bandera independiente.

| Estado | Presentación resultante |
|---|---|
| `SERIACION_CUMPLIDA` | `Recomendada`; `Seriación cumplida: {clave} acreditada.` |
| `CONDICIONADA` | `Condicionada`; `Requiere acreditar {clave} - {nombre}.` |
| `EN_REVISION` | `En revisión`; `No fue posible identificar la UD antecedente; requiere revisión.` |

`UD con restricción` se define ahora como UD distinta del universo del Simulador: ofertada, no
acreditada, fuera de curso y con bloqueo o estado de seriación `CONDICIONADA`/`EN_REVISION`.
No cuenta toda la malla curricular ni cadenas no ofertadas.

### Diagnóstico de datos ejecutado

En la primera ejecución la variable `B11_ID_PERSONA_CASO_QA` no estaba disponible para la
sesión de herramientas. El diagnóstico individual se completó posteriormente en el anexo
12-A.1, sin persistir ni exponer ese identificador. La consulta agregada, sin datos personales,
se ejecutó en
`des_sisi_gestor`:

```sql
SELECT COUNT(*) AS relaciones_directas,
       SUM(CASE WHEN a.id_programa IS NULL THEN 1 ELSE 0 END) AS antecedentes_no_resueltos_en_catalogo,
       COUNT(DISTINCT p.id_plan) AS planes_con_relacion
FROM tbl_ficha_descriptiva_programa p
LEFT JOIN tbl_ficha_descriptiva_programa a ON a.id_programa = p.id_programa_antecedente
WHERE p.id_programa_antecedente IS NOT NULL;
```

Resultado: `15` relaciones directas, `0` antecedentes sin resolver en el catálogo y `4` planes
con relaciones. La inspección de ENEB, ENEMS y el estado de su antecedente queda bloqueada hasta
que QA proporcione `B11_ID_PERSONA_CASO_QA`.

## 12-B a 12-E

- La primera UD de atención prioriza adeudos vigentes ofertados, luego adeudos sin oferta y sólo
  después avance. Conserva clave, nombre, semestre/bloque y razón.
- El mensaje sugerido del gestor se dirige al estudiante, usa singular/plural sin marcadores y
  agrega la condición de seriación cuando corresponde.
- El paquete de evidencia enumera `0`, una o varias UD prioritarias sin conectores truncados.
- El resumen contraído de gestor usa tercera persona y enumera las claves de adeudos pendientes.

## 12-F

No se declaró atendido en ejecución porque el WAR de las capturas no es verificable desde este
entorno. El código común sí entrega el antecedente directo y su estado a la vista; validar ENEMS
en Mapa después del despliegue del commit de este bloque.

## 12-G

Se sustituyeron las etiquetas visibles `Programa Educativo` por `Programa educativo` en los
siguientes puntos: `AsistenteInscripcionServiceImpl.java:1279`,
`AsistenteCurricularV2FacadeImpl.java:222`,
`TablaCurricularAsistidaBean.java:2169`,
`tablaCurricularAsistida.xhtml:2563` y el formato de historial
`expediente_academico.jrxml:187`. La búsqueda final en Java, XHTML, propiedades, JavaScript y
JRXML no devuelve coincidencias de `Programa Educativo` ni de `No Presentadas`.

## Pruebas

- `EstadoSeriacionFuenteUnicaTest`: antecedente acreditado, no acreditado y no resoluble.
- `AsistenteVirtualGestorBloque11ETest`: primera UD de atención, paquete de evidencia y mensaje
  sugerido de gestor.
- `VistaGestorBloque11DBisTest`: presentación de gestor y normalización de etiquetas.

## Regresión completa

| Módulo | Pruebas | Fallas | Errores | Omitidas |
|---|---:|---:|---:|---:|
| `basegestor` | 867 | 0 | 0 | 0 |
| `gestorWeb` | 110 | 0 | 0 | 0 |

`gestorWeb` conserva mensajes de descubrimiento TestNG/JUnit de pruebas heredadas en la salida de
consola; Surefire concluyó las 110 pruebas sin fallas ni errores.

La regresión anterior se repitió al cerrar el anexo 12-A.1 y conservó los mismos resultados:
`basegestor` 867/0/0/0 y `gestorWeb` 110/0/0/0.

## Anexo de cierre: observaciones posteriores a 9441e113

### Variación de pruebas de gestorWeb

No se eliminaron, fusionaron ni dejaron de descubrirse tres pruebas entre el Bloque 11-G y el
Bloque 12. Se reprodujo la ejecución de `aae5c4e1` en un `worktree` limpio con la misma orden
`mvn -q test`: Surefire ejecuta **105** pruebas, sin fallas ni errores. Por tanto, las **112**
pruebas anotadas en `RESULTADO_BLOQUE11G.md` no son reproducibles desde ese commit y no
corresponden a tres pruebas concretas del árbol de fuentes.

La ejecución de 9441e113 produjo 109 pruebas. Frente a 11-G, incorporó cuatro pruebas de web:

| Prueba | Motivo |
|---|---|
| `AsistenteVirtualGestorBloque11ETest#paqueteDeEvidenciaEnumeraCeroUnaYTresPrioritariasSinTextoColgante` | Cobertura 12-D. |
| `AsistenteVirtualGestorBloque11ETest#resumenContraidoGestorUsaTerceraPersonaParaPendiente` | Cobertura 12-E. |
| `TablaCurricularAsistidaBloque10ETest#simuladorExplicaOptativaRepetidaSinReducirlaARestriccionGenerica` | Corrección de mensajes posterior a 11-G. |
| `TablaCurricularAsistidaBloque11BTest#exponeMarcaOfertaPrioritariaParaLaFuncionELDeLaVista` | Corrección de presentación posterior a 11-G. |

No hay una prueba perdida que restaurar. Este anexo añade además
`ConstanciasBeanBloque10Test#normalizaEtiquetasDeHistorialConfiguradasConMayusculasAnteriores`;
la regresión final de este anexo actualiza el conteo de `gestorWeb` a 110.

### Etiqueta “No presentadas”

El origen real es el catálogo de textos de sistema: la fila
`gw.alumno.constancias.noPresentadas` de `tbl_textos_sistema` tenía el valor `No Presentadas`
(funcionalidad 189). La fuente de carga es
`codigoFuente/bd/23_textos_sistema_header_sidebar_login.sql:164`. La vista de estudiante la
consume en `constancias.xhtml:218` y la vista de gestor en `constanciasAdmin.xhtml:215`, ambas
mediante `SistemaBean#obtenerTexto`.

La consulta de solo lectura confirmó también `Programa Educativo` en la clave
`gw.alumno.constancias.programaEducativo`. No se encontraron procedimientos ni vistas de base de
datos que sustituyan esas etiquetas. No se modificaron datos de base de datos: la capa de
presentación normaliza exclusivamente esas dos claves en `SistemaBean#obtenerTexto`, por lo que
la corrección aplica a estudiante y gestor aun con el catálogo existente.

## Anexo 12-A.1 - diagnóstico de seriación del caso QA

Fecha de consulta: 2026-12-06. Todas las consultas fueron `SELECT` contra
`des_sisi_gestor`. El identificador interno se tomó sólo de la variable de entorno
`B11_ID_PERSONA_CASO_QA`; no se escribió en este archivo, en el código ni en Git.

### Plan y relaciones directas

| Plan del expediente | Relaciones directas de seriación |
|---|---:|
| `EM-2024-1` - Enseñanza de la Matemática | 10 |

Consulta parametrizada:

```sql
SELECT COUNT(*) AS relaciones_directas
FROM tbl_ficha_descriptiva_programa
WHERE id_plan = :id_plan
  AND id_programa_antecedente IS NOT NULL;
```

### ENEB y ENEMS

| UD | `id_programa_antecedente` resuelto por clave | Antecedente directo | Estado del antecedente en el expediente | Estado de seriación |
|---|---|---|---|---|
| `ENEB` | No aplica | No tiene antecedente directo | No aplica | `SIN_SERIACION` |
| `ENEMS` | `ENEB` | `ENEB` - Normatividad en educación básica | Por cursar | `CONDICIONADA` |

No existe participación ni inscripción registrada para `ENEB` o `ENEMS` en el expediente. La
oferta vigente contiene ambas claves. Por ello, `ENEB` puede mostrarse como disponible y `ENEMS`
no es seleccionable hasta acreditar `ENEB`.

La consulta de historial usa la misma relación del adaptador productivo:

```sql
SELECT ficha.cve_programa,
       grupo.acta_cerrada,
       participante.calificacion_final
FROM rel_grupo_participante participante
JOIN tbl_grupos grupo ON grupo.id = participante.id_grupo
JOIN tbl_eventos evento ON evento.id_evento = grupo.id_evento
JOIN tbl_ficha_descriptiva_programa ficha ON ficha.id_programa = evento.id_programa
WHERE participante.id_persona_participante = :persona_qa
  AND ficha.cve_programa IN ('ENEB', 'ENEMS');
```

Resultado agregado para ambas claves: cero participaciones y cero inscripciones.

### Presentación por componente

| Componente | `ENEB` | `ENEMS` |
|---|---|---|
| Simulador | Estatus del periodo `RECOMENDADA`; sin motivo de seriación. | Estatus del periodo `CONDICIONADA`; detalle: `Requiere acreditar ENEB - Normatividad en educación básica.` |
| Validación | Al seleccionarse, ficha Seriación: `Ninguna`; resultado de la UD sin bloqueo por seriación. | No llega como selección válida porque está deshabilitada. Si una selección heredada la incluyera, la ficha muestra `Con bloqueo` y el resultado conserva el bloqueo por `ENEB`. |
| Panel del Mapa | Nodo por cursar, sin bloqueo de seriación. | Nodo por cursar bloqueado; el panel contextual indica que debe acreditarse `ENEB - Normatividad en educación básica` antes de registrarla. |

El estado procede de `EstadoSeriacionUnidadDTO` en el universo completo del plan. No se deriva de
la cercanía entre semestres ni de las relaciones inversas.

### Restricciones y orientación del gestor

| Dato | Resultado |
|---|---|
| `UD con restricción` | `1` |
| Claves que lo integran | `ENEMS` |
| Primera UD de atención del Resumen técnico | `EBID` |
| Razón | Adeudo no acreditado, ofertado y sin baja aplicada; la prioridad precede al avance curricular. |

La lista se limita a UD ofertadas, no acreditadas y fuera de curso, con bloqueo o seriación
`CONDICIONADA`/`EN_REVISION`. Las demás relaciones directas del plan no se cuentan porque no están
ofertadas o porque su antecedente ya está acreditado.

### Conclusión

No se detectó una contradicción de 12-A: no hay antecedente acreditado clasificado como
`CONDICIONADA`, ni antecedente pendiente clasificado como `SERIACION_CUMPLIDA`. Por ello no se
modificó código ni se agregaron pruebas para este diagnóstico de solo lectura.

## Anexo 12-H - seriación interbloque en Simulador y Validación

Fecha: 2026-12-07. Alcance: evaluación en modo sombra; no se escriben inscripciones, grupos,
calificaciones ni movimientos académicos.

### Cambio aplicado

`EstadoSeriacionUnidadDTO` incorpora `PENDIENTE_POR_SERIACION`. El Motor Curricular V2 lo emite
solamente cuando existe una relación directa del mismo semestre `B1 -> B2`, ambas UD están
ofertadas y la antecedente B1 forma parte de la selección hipotética. En ese caso la consecuente
B2 queda habilitada para la simulación, conserva la condición de acreditar la antecedente y cuenta
una sola vez para carga mínima y máxima.

En cualquier otra combinación con antecedente no acreditada, la consecuente permanece
`CONDICIONADA` y no seleccionable. Esto incluye antecedente no seleccionada, no ofertada, ubicada
en B2 o una relación situada en el mismo bloque. La antecedente acreditada conserva
`SERIACION_CUMPLIDA`/`INSCRITA`.

La pantalla recalcula el estado al marcar o desmarcar la antecedente. Al desmarcarla, retira la
subsecuente de la selección y muestra un aviso. La Validación presenta `Pendiente por seriación`
en ámbar, sin clasificarla como OK ni como bloqueo. El contador de restricciones no la incluye;
se expone por separado como `Pendientes por seriación`.

El detalle para estudiante es: `Se registra pendiente de que acredites ENEB - Normatividad en
educación básica en B1. Si no la acreditas, este registro se cierra sin calificación ni consumo de
oportunidad.` En vista gestor se mantiene la misma regla en tercera persona. El panel del Mapa
informa la posibilidad solo cuando la antecedente B1 y la subsecuente B2 están ofertadas en el
mismo periodo.

### Casos probados

| Caso | Prueba | Resultado obtenido |
|---|---|---|
| (a) ENEB y ENEMS seleccionadas | `EvaluacionCurricularV2Fase8ATest#gc18InterbloqueSeleccionadoDejaB2PendientePorSeriacion`; `SeriacionInterbloqueBloque12HTest#estudianteHabilitaB2ComoPendienteAlSeleccionarAntecedenteB1` | ENEMS queda `PENDIENTE_POR_SERIACION`, seleccionable y sin bloqueo; la carga conserva dos UD. |
| (b) Solo ENEMS | `EvaluacionCurricularV2Fase8ATest#gc18SoloSubsecuentePermaneceCondicionada` | Relación no cumplida y UD bloqueada/condicionada. |
| (c) Desmarcar ENEB | `SeriacionInterbloqueBloque12HTest#desmarcarAntecedenteRetiraSubsecuenteYRestituyeCondicionada` | ENEMS se desmarca, vuelve a condicionada y se informa el motivo. |
| (d) Antecedente en B2 o mismo bloque | `EvaluacionCurricularV2Fase8ATest#gc18AntecedenteEnB2OMismoBloquePermaneceCondicionada` | No se activa la excepción interbloque; relación no cumplida. |
| (e) Antecedente acreditada | `EvaluacionCurricularV2Fase8ATest#f8AU02AntecedenteAcreditadoEnPeriodoPrevioCumple` | Relación cumplida y estado operativo `INSCRITA`. |
| (f) Carga máxima | `SimuladorCurricularV2ServiceTest#gc18PendienteInterbloqueCuentaUnaVezParaLaCargaMaxima` | Seis UD, incluida una pendiente por seriación, son válidas; una séptima se restringe por RN-4.3. |
| Presentación gestor | `SeriacionInterbloqueBloque12HTest#gestorConservaEstadoYNombraLaCondicionEnTerceraPersona` | Estado ámbar, contador separado y explicación en tercera persona. |

### Regresión

| Módulo | Comando | Resultado de Surefire |
|---|---|---|
| Motor V2 (`basegestor`) | `mvn -q -Dtest='mx.gob.sedesol.basegestor.gestionescolar.v2.*Test' test` | 840 pruebas, 0 fallas, 0 errores, 0 omitidas. |
| Presentación (`gestorWeb`) | `mvn -q test` | 114 pruebas, 0 fallas, 0 errores, 0 omitidas. |

La regresión completa actualizada se documenta en el anexo de cierre siguiente.

### Archivos modificados

- `EstadoSeriacionUnidadDTO` y `EvaluacionCurricularV2ServiceImpl`: estado y evaluación RN-8.1.
- `TablaCurricularAsistidaBean` y `tablaCurricularAsistida.xhtml`: selección dinámica, aviso,
  Validación y contador separado.
- `MallaCurricularAlumnoBean`: orientación contextual del panel del Mapa.
- Pruebas V2 y de presentación para los escenarios anteriores.

## Anexo de cierre 12-H - regresión, RN-4.3 y asistente virtual

Fecha: 2026-12-07.

### 1. Ejecución completa de `basegestor`

Se comparó `c07a0b85` contra `e9181502`. El rango no contiene cambios en `pom.xml`, Surefire,
JUnit, TestNG, anotaciones de proveedor ni dependencias de prueba para
`DomicilioPersonaServiceMockTest` o `PlantillaServiceTest`. En un worktree limpio de
`e9181502`, con el mismo JDK y Maven, `mvn -q test` reprodujo el mismo mensaje de TestNG:
`cannot retrieve JUnit method` para ambas clases. Por tanto, la causa era previa a 12-H.

Se corrigió el descubrimiento sin excluir clases:

| Clase | Corrección | Cobertura conservada |
|---|---|---|
| `DomicilioPersonaServiceMockTest` | Se sustituyó el envoltorio JUnit/Spring sin casos activos por una prueba TestNG ejecutable que declara explícitamente su condición histórica. | La clase vuelve a ser contabilizada sin omitirla. Los casos históricos siguen comentados como estaban. |
| `PlantillaServiceTest` | Se migró de JUnit/Spring a TestNG unitario y se inyectó `PlantillaRepo` simulado. | `findAll`, búsqueda por id, alta, actualización, eliminación y validaciones fallidas se ejecutan sin depender de base H2 ni del contexto completo. |

La suite completa se ejecutó sin filtros ni exclusiones:

```text
cd codigoFuente/basegestor
mvn -q clean test
SUREFIRE_TOTAL tests=884 failures=0 errors=0 skipped=0
```

El total supera las 867 pruebas esperadas e incorpora las pruebas de 12-H y la migración de las
dos clases históricas. TestNG aún escribe avisos de descubrimiento de otras clases heredadas sin
casos JUnit ejecutables, pero no altera el resultado de Surefire ni excluye ninguna prueba:
`884/0/0/0`.

### 2. Carga de la subsecuente interbloque

Se corrigió la referencia normativa de la carga con una UD `PENDIENTE_POR_SERIACION` a **RN-4.3**.
Si dicha UD integra una selección por arriba del máximo, Simulador emite motivo `RN_4_3`, mensaje
de exceso conforme a RN-4.3 y recomendación de ajustar conforme a esa regla. La trazabilidad del
motor agrega `RN43_PENDIENTE_POR_SERIACION_CUENTA_CARGA`, para dejar evidencia de que la
subsecuente cuenta una sola vez tanto para la carga mínima como para la máxima.

Cobertura:

- `SimuladorCurricularV2ServiceTest#gc18PendienteInterbloqueCuentaUnaVezParaLaCargaMaxima` comprueba seis UD válidas y la séptima restringida por `RN_4_3`.
- `EvaluacionCurricularV2Fase8ATest#gc18InterbloqueSeleccionadoDejaB2PendientePorSeriacion` comprueba la regla evaluada y la traza `RN43_PENDIENTE_POR_SERIACION_CUENTA_CARGA`.

RN-4.2 conserva su uso para el máximo general que no involucra una subsecuente pendiente por
seriación.

### 3. Asistente virtual

La condición está implementada en
`TablaCurricularAsistidaBean#construirRespuestaReglaAplicada` y se expone con la acción
**Validar seriación** para estudiante y **Regla aplicada** para gestor. Ambas respuestas nombran
la antecedente, por ejemplo `ENEB`, e indican que la subsecuente puede registrarse en B2 al
incluirla en B1; si la antecedente no se acredita, el registro de la subsecuente se cierra sin
calificación ni consumo de oportunidad.

Para gestor, `TablaCurricularAsistidaBean#getIntroduccionMensajeSugeridoGestor`, mediante
`construirRespuestaMensajeSugerido`, incluye la misma consecuencia en la acción **Mensaje
sugerido**, en tercera persona. Lo cubre
`SeriacionInterbloqueBloque12HTest#asistenteVirtualExplicaLaCondicionYElCierreEnAmbasPerspectivas`.

### Regresión final

| Módulo | Comando | Resultado de Surefire |
|---|---|---:|
| `basegestor` | `mvn -q clean test` | 884 pruebas, 0 fallas, 0 errores, 0 omitidas |
| `gestorWeb` | `mvn -q clean test` | 114 pruebas, 0 fallas, 0 errores, 0 omitidas |

## Anexo 12-J - corrección de rutas visibles en vista gestor

Fecha: 2026-12-07. Alcance: presentación de consulta en modo sombra; no se modifican
inscripciones, oferta, calificaciones, bajas, tickets ni evidencias.

### 1. Paquete de evidencia y resumen contraído

| Elemento visible | Ruta XHTML anterior | Fuente que se veía | Causa de la diferencia | Corrección |
|---|---|---|---|---|
| Paquete de evidencia | `tablaCurricularAsistida.xhtml:2793,2846,2925,3059` | `#{tablaCurricularAsistidaBean.conteoUdPendientesPanel}` seguido de `y` literal | El XHTML no invocaba `construirTextoPaqueteEvidenciaGestor()` ni `getRespuestaAccionPanel()`, que eran los métodos cubiertos. | Las cuatro ramas usan `#{tablaCurricularAsistidaBean.resumenUdPrioritariasEvidenciaGestor}`. El texto queda `UD prioritarias: 1 (EBID – Bases de la investigación documental).` antes de `Regla aplicada`. |
| Asistente virtual contraído | `tablaCurricularAsistida.xhtml:2269,2429` | `#{tablaCurricularAsistidaBean.contenidoResumenDiagnosticoAsistenteVirtual}` | La prueba anterior validaba `getResumenDiagnosticoSituacion()`, pero el getter visible terminaba en el resumen genérico de segunda persona. | En vista gestor, `getContenidoResumenDiagnosticoAsistenteVirtual()` delega en `getResumenDiagnosticoSituacion()`: `Situación académica irregular. El estudiante tiene 1 unidad didáctica pendiente por regularizar (EBID). La prioridad es registrarla en cuanto se oferte.` |

La duplicidad se eliminó en la presentación: la lista de UD prioritarias se forma en
`TablaCurricularAsistidaBean#describirUdPrioritariasEvidencia` y se expone por el único getter
`getResumenUdPrioritariasEvidenciaGestor`, usado por todas las ramas del XHTML.

Cobertura directa de la ruta visible:

- `AsistenteVirtualGestorBloque11ETest#paqueteDeEvidenciaEnLasRamasXhtmlUsaElResumenComunSinConectorColgante` verifica las cuatro expresiones XHTML, el formato con clave/nombre y la ausencia del conector `y`.
- `AsistenteVirtualGestorBloque11ETest#resumenContraidoGestorUsaTerceraPersonaParaPendiente` invoca `getContenidoResumenDiagnosticoAsistenteVirtual`, que es el getter renderizado por el XHTML, y comprueba el literal de tercera persona.

### 2. Tablero "Situación del estudiante"

El indicador anterior estaba en `HubTrayectoriaEstudiante.xhtml:385` y consumía
`#{expedienteAlumnoBean.unidadesBloqueadasOrientacionCurricularV2}`. Ese getter recorría
`ResultadoEvaluacionCurricularV2DTO#getDecisiones()` y contaba cada decisión de la **malla
completa** con `habilitada=false`; por eso el número observado `45` no era el mismo conjunto
restringido del Simulador/Validación. La relación entre la variación `46 -> 45` y ENEB no quedó
verificada: el conteo mezclaba UD acreditadas, no ofertadas y condiciones curriculares.

El indicador conserva exactamente ese universo, pero ahora se denomina **UD del plan aún no
disponibles**. Debajo muestra sólo causas con valor mayor que cero mediante
`#{expedienteAlumnoBean.desgloseUnidadesNoDisponiblesOrientacionCurricularV2}`:

1. Sin oferta en el periodo.
2. Semestres posteriores a la referencia.
3. Seriación condicionada, con las claves correspondientes.
4. Información en revisión.
5. Otras condiciones V2.

La clasificación es excluyente y suma el contador del plan. Para Seriación y En revisión se
limita a UD ofertadas y toma `UnidadDecisionInscripcionDTO#estadoSeriacion` y los mismos motivos
V2 de 12-A; por tanto, ese subconjunto coincide con la definición visible en
Simulador/Validación. `PENDIENTE_POR_SERIACION` no se cuenta como bloqueo.

No se pudo obtener el desglose numérico del expediente de QA desde esta sesión: la variable de
entorno usada para esa consulta no está definida. No se escribió ningún identificador personal.
La vista mostrará el desglose al desplegar el mismo resultado V2 que produjo el total observado de
45.

Cobertura:

- `HubTrayectoriaOrientacionV2Test#tableroUsaNombreYDesgloseDeNoDisponiblesSobreTodaLaMalla` verifica la etiqueta y la expresión reales, y falla si reaparece `UD con restricción`.
- `HubTrayectoriaOrientacionV2Test#tableroDesglosaElUniversoCompletoYSoloExponeSeriacionRevisionOfertadas` prueba el total de malla y las cinco causas, incluida `Seriación: 1 (ENEMS)`.

### 3. Pruebas y regresión

La ejecución dirigida previa a la regresión completa fue:

```text
cd codigoFuente/gestorWeb
mvn -q -Dtest=AsistenteVirtualGestorBloque11ETest,HubTrayectoriaOrientacionV2Test test
SUREFIRE_TOTAL tests=11 failures=0 errors=0 skipped=0
```

La regresión completa se registra al cierre de este anexo con los comandos exigidos:

```text
cd codigoFuente/basegestor && mvn -q clean test
cd codigoFuente/gestorWeb && mvn -q clean test
```

Resultado de la ejecución completa posterior al cambio:

| Módulo | Comando | Resultado de Surefire |
|---|---|---:|
| `basegestor` | `cd codigoFuente/basegestor && mvn -q clean test` | 885 pruebas, 0 fallas, 0 errores, 0 omitidas |
| `gestorWeb` | `cd codigoFuente/gestorWeb && mvn -q clean test` | 120 pruebas, 0 fallas, 0 errores, 0 omitidas |

## Anexo 12-K - disponibilidad real de UD del plan en el tablero gestor

Fecha: 2026-12-07. Alcance: lectura y presentación en modo sombra. No se modifican
inscripciones, oferta, calificaciones, bajas, tickets ni evidencias.

### Diagnóstico y corrección

La causa del valor `45` era que el tablero contaba todas las decisiones V2 con
`habilitada=false`. Ese atributo también es falso para una UD acreditada que no se vuelve a
ofertar; por lo tanto no representa una UD pendiente de oferta.

El nuevo cálculo usa `AsistenteInscripcionContextoDTO#unidadesMapaPlan`, agrupa por `clave` y
elige una sola categoría por UD distinta, con esta precedencia: acreditada o regularizada, en
curso, ofertada pendiente y pendiente de ofertar. Las variantes B1/B2 de una misma optativa se
cuentan una vez. Así se cumple el invariante:

```text
Acreditadas + En curso + Ofertadas + Pendientes de ofertar = UD distintas del plan
```

El indicador principal es exclusivamente **Pendientes de ofertar**: UD no acreditadas ni en curso
que no están en la oferta del periodo. Seriación condicionada y revisión se muestran debajo, con
sus claves, sin incorporarse al número principal si la UD ya está ofertada.

| Escenario sintético de la ruta real del tablero | Resultado obtenido |
|---|---|
| Plan de 50 UD: 40 acreditadas, 6 ofertadas en `2027-1`, 4 posteriores sin oferta; una de las ofertadas es `ENEMS` con seriación condicionada y una clave se repite entre B1/B2 | `UD del plan aún no disponibles: 4`; `Acreditadas: 40 · Ofertadas en 2027-1: 6 · Pendientes de ofertar: 4`; desglose `Seriación: 1 (ENEMS)`; suma 50. |
| Una UD pendiente de semestre anterior también ofertada | `Ofertadas en 2027-1: 7` y `Pendientes de ofertar: 3`; la suma permanece 50. |

La variable `B11_ID_PERSONA_CASO_QA` no está definida en la sesión de ejecución disponible.
Por esa razón no se realizó una consulta individual ni se registraron identificadores personales.
Al ejecutar con esa variable en el ambiente QA, el diagnóstico solicitado puede listar sólo
clave, estado, causa y duplicidad; la corrección no depende de que ese dato esté disponible.

### Presentación y pruebas

La ruta renderizada es
`HubTrayectoriaEstudiante.xhtml` mediante:

- `#{expedienteAlumnoBean.unidadesBloqueadasOrientacionCurricularV2}` para el número principal.
- `#{expedienteAlumnoBean.resumenDisponibilidadPlanOrientacionCurricularV2}` para la línea
  `Acreditadas / Ofertadas / Pendientes de ofertar / En curso`.
- `#{expedienteAlumnoBean.desgloseUnidadesNoDisponiblesOrientacionCurricularV2}` para seriación
  y revisión con claves.

Cobertura directa:

- `HubTrayectoriaOrientacionV2Test#tableroCuentaDisponibilidadPorClaveSinIncluirAcreditadasNiDuplicarBloques`.
- `HubTrayectoriaOrientacionV2Test#tableroCuentaPendienteAnteriorOfertadaDentroDeLaOfertaDelPeriodo`.
- `HubTrayectoriaOrientacionV2Test#tableroUsaNombreYDesgloseDeNoDisponiblesSobreTodaLaMalla`.

Estas pruebas fallan con el cálculo anterior basado en `habilitada=false`, porque las 40 UD
acreditadas incrementaban indebidamente el número principal.

### Regresión

| Módulo | Comando sin filtros | Resultado de Surefire |
|---|---|---:|
| `basegestor` | `cd codigoFuente/basegestor && mvn -q clean test` | 885 pruebas, 0 fallas, 0 errores, 0 omitidas |
| `gestorWeb` | `cd codigoFuente/gestorWeb && mvn -q clean test` | 121 pruebas, 0 fallas, 0 errores, 0 omitidas |

## Anexo 12-L - simplificación de consulta gestor

Fecha: 2026-12-07. Alcance: sólo presentación y navegación de consulta; se conserva el modo
sombra y no se modifica Inscripción, oferta, calificaciones, bajas, tickets ni evidencias.

### 1. Hub "Situación del estudiante"

Se retiró por completo la tarjeta **UD del plan aún no disponibles** de
`HubTrayectoriaEstudiante.xhtml`, incluyendo su número, resumen de acreditadas/ofertadas,
pendientes de ofertar y desglose de seriación o revisión. La cuadrícula queda con las seis tarjetas
restantes: Situación evaluada, Adeudos vigentes, Semestre de referencia, Carga máxima evaluada,
UD prioritarias y Resultados reprobatorios; su distribución CSS no deja huecos.

El grep previo y posterior en Java, XHTML y JS confirmó que los siguientes getters y auxiliares
no tenían otro consumidor productivo, por lo que se eliminaron de `ExpedienteAlumnoBean`:

- `unidadesBloqueadasOrientacionCurricularV2`.
- `resumenDisponibilidadPlanOrientacionCurricularV2`.
- `desgloseUnidadesNoDisponiblesOrientacionCurricularV2`.
- El cálculo por clave, categorías de disponibilidad y auxiliares de seriación/revisión que sólo
  alimentaban ese recuadro.

No se modificó la definición de restricciones usada por Simulador ni Validación.

### 2. Búsqueda de historial académico

Se retiró el botón global **Ver situación del estudiante** de
`ExpedienteAlumnoBuscar.xhtml`. También se eliminó
`ExpedienteAcademicoBean#buscarMatriculaYAbrirHub`, que únicamente era invocado por ese botón.

El icono `btnAbrirHub` de la columna Acciones permanece sin cambios funcionales y usa
`#{expedienteAcademicoBean.abrirHubEstudiante(persona)}`. Ese método invoca
`ExpedienteAlumnoBean#prepararHubEstudianteGestor(persona)`, el cual conserva
`TrayectoriaAcademicaContextoBean#configurarConsultaGestor(personaDTO)` antes de navegar al Hub.
No se cambiaron permisos ni visibilidad por rol.

### 3. Cobertura

- `HubTrayectoriaOrientacionV2Test#tableroNoIncluyeElRecuadroDeUnidadesNoDisponibles` verifica
  la ausencia de la tarjeta y de las tres expresiones EL eliminadas.
- `HubTrayectoriaOrientacionV2Test#busquedaConservaIconoDeSituacionYRetiraBotonGlobal` verifica
  que no exista `buscarMatriculaYAbrirHub` en el XHTML y que el icono de la fila conserve la
  acción `abrirHubEstudiante(persona)` y su etiqueta de situación.
- `HubTrayectoriaOrientacionV2Test#hubConstruyeResumenDeOrientacionDesdeEvaluacionCurricularV2`
  conserva la cobertura de la consulta del Hub y sus agregados V2 restantes.

### 4. Archivos modificados

- `codigoFuente/gestorWeb/WebContent/views/private/gestionAprendizaje/HubTrayectoriaEstudiante.xhtml`.
- `codigoFuente/gestorWeb/WebContent/views/private/gestionAprendizaje/ExpedienteAlumnoBuscar.xhtml`.
- `codigoFuente/gestorWeb/src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/ExpedienteAlumnoBean.java`.
- `codigoFuente/gestorWeb/src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/ExpedienteAcademicoBean.java`.
- `codigoFuente/gestorWeb/src/test/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/HubTrayectoriaOrientacionV2Test.java`.

### 5. Regresión

| Módulo | Comando sin filtros | Resultado de Surefire |
|---|---|---:|
| `basegestor` | `cd codigoFuente/basegestor && mvn -q clean test` | 885 pruebas, 0 fallas, 0 errores, 0 omitidas |
| `gestorWeb` | `cd codigoFuente/gestorWeb && mvn -q clean test` | 120 pruebas, 0 fallas, 0 errores, 0 omitidas |
