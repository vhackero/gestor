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
