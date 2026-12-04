# Resultado Bloque 11-A

Fecha: 2026-12-03  
Alcance: entrega 11-A de `Codex_INSTRUCCIONES_bloque11_matrices_REV2_gestor.md`.  
Modo: sombra; sin despliegue ni escrituras de datos.

## Cambios y evidencia

| Observación | Texto anterior | Ubicación | Texto o comportamiento nuevo | Prueba | Estado |
|---|---|---|---|---|---|
| 10-F Expectativa | `0 UD reprobadas pendientes` junto a un `0` destacado | `TablaCurricularAsistidaBean.java:964` | Se conserva la cifra destacada y la leyenda pasa a `UD reprobada pendiente` o `UD reprobadas pendientes` | `TablaCurricularAsistidaBloque10DTest#expectativaUsaConcordanciaYSituacionHipoteticaSinCodigos` | Conforme |
| 10-F Proyección | Texto de aporte fijo aunque la alternativa sólo avanzara | `TablaCurricularAsistidaBean.java:923`, `tablaCurricularAsistida.xhtml:2503` | Sin `Regularizar` ni `Recuperar`: `Avanza con las UD del siguiente semestre disponibles en tu plan`; de otro modo conserva el texto calculado del escenario | `TablaCurricularAsistidaBloque11ATest#presentaPrioridadSegunFinalidadSinEtiquetasAmbiguas` y regresión | Conforme |
| 10-F Simulador | Prioridad heredada sin distinguir finalidad | `TablaCurricularAsistidaBean.java:822` | `Prioritaria` para regularizar, recuperar o prioridad explícita V2; `Opcional` sólo para optativa adicional/opcional; `Ordinaria` para las demás recomendadas | `TablaCurricularAsistidaBloque11ATest#presentaPrioridadSegunFinalidadSinEtiquetasAmbiguas` | Conforme |
| 10-F Asistente virtual | `carga del bloque/semestre correspondiente` | `AsistenteCurricularV2FacadeImpl.java:209`, `TablaCurricularAsistidaBean.java:2890` | `carga del siguiente periodo` | Barrido de texto y regresión | Conforme |
| 10-F periodo operativo | `Periodo activo ... habilitado para validar...` | `TablaCurricularAsistidaBean.java:1567` | `El periodo de inscripción o reinscripción está activo: puedes validar y confirmar tu selección.` | `TablaCurricularAsistidaBloque11ATest#muestraPeriodoAcademicoYNuncaElNumeroDeSemestreComoPeriodoActivo` | Conforme |
| REV2 Obs. 3 | `Situación académica con regularidad/irregularidad` | `TablaCurricularAsistidaBean.java:1282`, `MallaCurricularAlumnoBean.java:1742`, `AsistenteCurricularV2FacadeImpl.java` | `Situación académica regular` / `Situación académica irregular` en Malla, Asistente, Proyección, Expectativa y panel V2 | Barrido sin coincidencias de los textos retirados; regresión | Conforme |
| REV2 Obs. 3 | Encabezado podía presentar el semestre curricular (`1`) como periodo | `InscripcionRepository.java:1015,1066,1129`; `AsistenteInscripcionServiceImpl.java:2452`; `TablaCurricularAsistidaBean.java:1559` | La oferta entrega `periodoAcademico` de `tbl_periodos_inscripcion`; sólo se acepta `AAAA-1` o `AAAA-2`. Sin clave válida se muestra `Periodo activo no disponible`, nunca el número de semestre | `TablaCurricularAsistidaBloque11ATest#muestraPeriodoAcademicoYNuncaElNumeroDeSemestreComoPeriodoActivo` | Conforme |
| REV2 Obs. 1 | Tipo `Electiva` y detalle de seriación en UD no seriadas | `MallaCurricularAlumnoBean.java:700` | El panel sólo presenta `Obligatoria` u `Optativa` | `TablaCurricularAsistidaBloque11ATest#panelDeMallaNoExponeCodigosYMuestraAntecedenteConClaveYNombre` | Conforme |
| REV2 Obs. 1 | Panel podía describir regla/código o antecedente sin clave | `MallaCurricularAlumnoBean.java:746-818, 852` | La UD por cursar usa los textos aprobados; si tiene antecedente se muestra `clave – nombre`, nunca ID interno, código RN o `Regla aplicable` | `TablaCurricularAsistidaBloque11ATest#panelDeMallaNoExponeCodigosYMuestraAntecedenteConClaveYNombre` | Conforme |
| REV2 Obs. 1 | `Créditos UDs` o categoría retirada | `MallaCurricularAlumnoBean.java:1832` | `Créditos de UD obligatorias` / `Créditos de UD optativas` | Barrido de texto | Conforme |

## Regla de prioridad visible

1. Una UD con finalidad **Regularizar** o **Recuperar** se muestra como **Prioritaria**.
2. Una UD que V2 marca explícitamente como prioritaria conserva **Prioritaria**.
3. Una optativa adicional u opcional se muestra como **Opcional**.
4. Las demás UD recomendadas se muestran como **Ordinaria**.

La etiqueta es de presentación; no sustituye la decisión ni los motivos de V2.

## Pruebas ejecutadas

| Módulo | Comando | Resultado |
|---|---|---|
| basegestor | `mvn -q test` | 857 pruebas, 0 fallas, 0 errores, 0 omitidas |
| gestorWeb | `mvn -q test` | 81 pruebas, 0 fallas, 0 errores, 0 omitidas |
| gestorWeb focalizada | `mvn -q -Dtest=TablaCurricularAsistidaBloque10DTest,TablaCurricularAsistidaBloque11ATest,MallaCurricularAlumnoBeanV2Test test` | 18 pruebas, 0 fallas, 0 errores, 0 omitidas |

## Pendiente de validación visual

Después de compilar y desplegar, validar con una ventana real activa para `2027-1` el encabezado del Simulador, las tarjetas de Expectativa y Proyección, y el panel de una UD por cursar sin seriación y otra con antecedente. Esta entrega no despliega ni modifica datos.
