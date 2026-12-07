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

La variable `B11_ID_PERSONA_CASO_QA` no estaba definida, por lo que no se consultó ningún
expediente individual. La consulta agregada, sin datos personales, se ejecutó en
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
