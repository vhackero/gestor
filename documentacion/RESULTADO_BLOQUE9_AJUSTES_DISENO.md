# Resultado del Bloque 9 - Ajustes de diseno final

Fecha: 2026-11-30  
Alcance: evaluacion en sombra y presentacion. No se modificaron inscripciones, bajas, grupos, oferta ni calificaciones.

## Cambios aplicados

| ID | Ajuste | Implementacion | Prueba | Estado | Dependencia |
|---|---|---|---|---|---|
| D-01 | Los indicadores de Expectativa cuentan UD distintas y conservan el mismo universo por escenario. | `AsistenteInscripcionServiceImpl#evaluarEscenarioExpectativaV2` incorpora `materiasEvaluadas` y deduplica por `idPrograma`. | `AsistenteInscripcionPrioridadesTest#expectativaCuentaUdsDistintasYConservaElMismoUniversoEnAmbosEscenarios` | Implementado | Ninguna |
| D-02 | Los textos de Malla no muestran codigos RN ni motivos tecnicos. | `MallaCurricularV2ResultadoAdapter#construirMotivoVisible` conserva solo texto academico; la traza queda disponible en atributos tecnicos. | `MallaCurricularAlumnoBeanV2Test#explicaMotivosConTextoUsuarioSinExponerCodigosDeRegla` | Implementado | La identificacion del antecedente concreto requiere la relacion de seriacion cargada. |
| D-03 | Periodo evaluado toma el periodo del resumen y el proyectado se calcula como el siguiente. | `TablaCurricularAsistidaBean#getPeriodoEvaluadoExpectativa` y `#getPeriodoProyectadoExpectativa`. Ante dato invalido se muestra `Pendiente de calendario institucional`. | Prueba focalizada de bean y atributos `data-v2-periodo-*`. | Implementado | G3 si el calendario no aporta un periodo valido. |
| D-04 | La Proyeccion se construye desde la situacion registrada; las hipotesis siguen separadas en Expectativa. | Se conserva la evaluacion V2 del contexto registrado; el aviso de base identifica si existe escenario. | Regresion focalizada de Expectativa. | Parcial | Falta caso de integracion con expediente GCCSS/G1 en ambiente de prueba. |
| D-05 | Alternativas reducida, intermedia e intensiva tienen mensajes diferenciados y no se duplican si contienen la misma lista. | `AsistenteInscripcionServiceImpl#agregarEscenarioV2`. | `AsistenteInscripcionPrioridadesTest#proyeccionNoIncluyeUnaUdEnCursoSinHipotesisDeResultado` cubre composicion; deduplicacion existente por IDs. | Implementado | La nota de oferta insuficiente requiere datos de oferta confirmada. |
| D-06 | La vista conserva el resultado de V2; un fallo no se transforma en `No determinado` como conteo. | Ruta existente de error conserva resultado no determinado solo para el escenario y no inventa adeudos. | `AsistenteInscripcionPrioridadesTest#expectativaAnteErrorV2NoUsaConclusionesLegacy`. | Conforme | Fuente completa de historial. |
| D-07 | La pestana Expectativa siempre es visible; sin UD en curso presenta referencia y accesos. | `tablaCurricularAsistida.xhtml`, sin `rendered` condicionado. | Revision de XHTML y pruebas de Expectativa sin UD en curso. | Implementado | Ninguna |
| D-08 | La proyeccion conserva finalidades de estudiante: Regularizar, Recuperar y Avanzar. | `TablaCurricularAsistidaBean#getFinalidadProyeccion`. | Regresion web focalizada. | Conforme | Ninguna |
| D-09 | Una UD en curso no integra alternativas registradas sin hipotesis. | `AsistenteInscripcionServiceImpl#esUnidadEnCurso` y filtro de `#construirEscenariosDesdeV2`. | `AsistenteInscripcionPrioridadesTest#proyeccionNoIncluyeUnaUdEnCursoSinHipotesisDeResultado`. | Implementado | G1 para conocer cierre de acta real. |
| D-10 | Denominador de creditos unico. | No se modifico: requiere acordar y contrastar el parametro `V2_TOTAL_CREDITOS_AVANCE` contra los catalogos de plan antes de cambiar el avance visible. | Pendiente de consulta agregada por plan. | Pendiente de dato | Creditos obligatorios, optativas requeridas y adicionales por plan. |
| D-11 | Las optativas adicionales acreditadas se muestran como conteo, sin denominador curricular. | Se retiro el texto `de N` de Situacion academica. | Regresion web focalizada. | Implementado | Ninguna |
| D-12 | Recursamientos y oportunidades se muestran con su fuente vigente. | Sin cambio de calculo: el motor conserva recursamientos como contador independiente. | Cobertura existente del motor V2. | Conforme | Fuente de intentos completa. |
| D-13 | El detalle de Malla conserva mensajes legibles, sin reglas tecnicas visibles. | `MallaCurricularV2ResultadoAdapter`. | `MallaCurricularAlumnoBeanV2Test`. | Parcial | Falta completar textos especificos para todos los estados del glosario en el panel de detalle. |
| D-14 | Los cortes de fuentes se mantienen separados. | Sin cambio funcional: el contrato ya expone cortes por fuente. | `AsistenteCurricularV2ResultadoAdapterTest#muestraCorteYEstadosDeFuenteSinConvertirParcialEnCero`. | Conforme | Fechas reales de actualizacion de expediente y oferta. |
| D-15 | Redaccion singular/plural en los mensajes principales de Situacion y asistente virtual. | `TablaCurricularAsistidaBean#describirUnidades` aplicado a los mensajes de diagnostico. | Regresion web focalizada. | Parcial | Quedan mensajes legacy secundarios por normalizar. |

## Atributos para validacion visual

Se incorporaron `data-v2-periodo-evaluado` y `data-v2-periodo-proyectado` a Expectativa y Proyeccion. Se actualizo `documentacion/validacion_runtime/valores-esperados-bloque8.json` para que el validador pueda contrastarlos en escritorio y movil.

## Consulta pendiente de creditos D-10

La siguiente consulta es solo de lectura y agregada; debe ejecutarse por cada plan de referencia antes de fijar el denominador visible:

```sql
SELECT f.id_plan, p.nombre AS plan,
       f.tipo_unidad, COUNT(*) AS uds, SUM(f.creditos) AS creditos
FROM tbl_ficha_descriptiva_programa f
JOIN cat_plan_estudios p ON p.id_plan = f.id_plan
WHERE f.id_plan = :id_plan
GROUP BY f.id_plan, p.nombre, f.tipo_unidad;
```

El resultado debe separar obligatorias, optativas requeridas y optativas adicionales. No se ejecuta automaticamente en este bloque para no fijar una clasificacion curricular sin la confirmacion de catalogo.

## Pruebas ejecutadas

| Modulo | Comando | Resultado |
|---|---|---|
| basegestor focalizada | `mvn -q -Dtest=AsistenteInscripcionPrioridadesTest test` | 14 pruebas, 0 fallas, 0 errores |
| gestorWeb focalizada | `mvn -q -Dtest=AsistenteCurricularV2ResultadoAdapterTest,MallaCurricularAlumnoBeanV2Test test` | 39 pruebas, 0 fallas, 0 errores |
| basegestor completa | `mvn -q test` | 853 pruebas, 0 fallas, 0 errores |
| gestorWeb completa | `mvn -q test` | 41 pruebas, 0 fallas, 0 errores |

## Parametros

No se agregaron ni se cambiaron parametros JVM en este bloque.

## Despliegue

Este bloque cambia codigo productivo en `basegestor` y `gestorWeb`. Se requiere recompilar ambos modulos y desplegar el artefacto generado por los scripts institucionales. No se desplego desde esta ejecucion.
