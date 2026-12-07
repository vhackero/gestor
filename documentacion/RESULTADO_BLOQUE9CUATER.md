# Resultado Bloque 9-cuater

Fecha: 2026-11-30  
Base: `3cf66fa5`  
Alcance: modo sombra; no se modificaron Inscripción, bajas, oferta ni calificaciones.

## Correcciones visibles

| Punto | Texto encontrado y ruta | Corrección | Prueba | Estado |
|---|---|---|---|---|
| A1 | El periodo venía de un valor no académico en `TablaCurricularAsistidaBean#resolverPeriodoResumenActual`. | Solo se acepta `AAAA-1` o `AAAA-2`; el siguiente se deriva con la regla institucional. | `AsistenteCurricularV2ResultadoAdapterTest#d03CalculaElPeriodoProyectadoEntreBloquesYAnos` | Conforme |
| A2 | La trayectoria resolvía `no-cursado` antes de reconocer participación actual, en `TablaCurricularAsistidaBean#getEstadoHitoTrayectoria`. | El periodo con participación o inscripción formal vigente se pinta como actual antes de marcarlo concluido. | `AsistenteCurricularV2ResultadoAdapterTest#trayectoriaDistingueBajaTemporalYPeriodoSinInscripcion` | Conforme |
| A3 | La tabla del Simulador recibía códigos en `TablaCurricularAsistidaBean#getEstatusPeriodoVisible` y `#getPrioridadVisible`. | Muestra Recomendada, Opcional, Bloqueada, En curso - resultado pendiente y Sin prioridad. | `AsistenteCurricularV2ResultadoAdapterTest#simuladorTraduceEstadosYPrioridadesYNoPermiteSeleccionarUnaUdEnCurso` y `#d02BarridoDeVistasNoExponeCodigosNiEstadosTecnicos` | Conforme |
| A4 | El adaptador aplicaba motivos de seriación a UD en curso en `AsistenteCurricularV2ResultadoAdapter#aplicar`. | El cursamiento tiene precedencia: detalle y acción de espera; no seleccionable ni bloqueada. | `AsistenteCurricularV2ResultadoAdapterTest#simuladorDaPrecedenciaAlCursamientoSobreLaSeriacion` | Conforme |
| A5 | La ruta legacy marcaba optativas prioritarias como opcionales en `AsistenteInscripcionServiceImpl#aplicarReglasOptativasElectivas`. | Una optativa prioritaria no se reclasifica como opcional y su acción es incluirla cuando tenga oferta. | `AsistenteCurricularV2ResultadoAdapterTest#f12A3U03ConservaPrioridadV2ParaRegularizacion` | Conforme con validación de oferta pendiente |
| A6 | Las fichas se forman en `TablaCurricularAsistidaBean#getFilasProyeccion`; la base se informa en `#getResumenBaseProyeccion`. | La proyección conserva las decisiones V2 de su base; la vista ya indica si la base es registrada o hipotética. | Regresión V2 de `basegestor` | Pendiente de comprobar con la oferta real |
| A7 | Texto legacy genérico en `TablaCurricularAsistidaBean#getResumenRiesgoPanel`. | Usa `adeudosVigentes` V2, claves disponibles y la consecuencia de cuatro o más adeudos. | `AsistenteCurricularV2ResultadoAdapterTest#d15UsaSingularYPluralEnLosMensajesDeUnidades` | Conforme |
| A8 | La primera evaluación marcaba una hipótesis implícita en `TablaCurricularAsistidaBean#getExpectativaLogro`. | El cálculo inicial no equivale a selección; la base visible es la situación registrada hasta interacción explícita. | `AsistenteCurricularV2ResultadoAdapterTest#proyeccionUsaSituacionRegistradaHastaQueSeSeleccionaUnaHipotesis` | Conforme |
| A9 | Texto fijo en `tablaCurricularAsistida.xhtml` para ambas columnas de Expectativa. | La vista llama `getEfectoExpectativaUnidad`, que usa las relaciones `requiere` del plan para explicar seriación. | Compilación de `gestorWeb` y regresión | Conforme |
| A10 | Los motivos V2 sobrescribían el estado del nodo en `MallaCurricularV2ResultadoAdapter#aplicar`. | El detalle de aprobada, regularizada, no acreditada y en curso conserva su significado académico. | `AsistenteCurricularV2ResultadoAdapterTest#d13DescribeEstadosDeMallaSinAtribuirOfertaAUnaUdAcreditada`; `MallaCurricularAlumnoBeanV2Test#aplicaRestriccionMotivoYPrioridadSinAlterarEstadoLegacy` | Conforme |
| A11 | Respuestas construidas en `TablaCurricularAsistidaBean` usaban cantidades sin concordancia uniforme. | Se conserva `describirUnidades` en los resúmenes y mensajes del asistente virtual. | `AsistenteCurricularV2ResultadoAdapterTest#d15UsaSingularYPluralEnLosMensajesDeUnidades` | Conforme |
| D-10 | Totales de avance en Situación y Simulador, `tablaCurricularAsistida.xhtml`. | Se agregó la nota: “Total del plan según registro institucional; pendiente de confirmación”. | Inspección de la vista y regresión `gestorWeb` | Conforme |

## Diagnóstico A6

La relación directa debe verificarse en la fuente del plan; no se infiere por semestre ni por bloque. Consulta de solo lectura, sin datos personales:

```sql
SELECT actual.cve_programa AS ud,
       antecedente.cve_programa AS antecedente,
       actual.id_programa_antecedente
FROM tbl_ficha_descriptiva_programa actual
LEFT JOIN tbl_ficha_descriptiva_programa antecedente
  ON antecedente.id_programa = actual.id_programa_antecedente
WHERE actual.cve_programa IN ('CP', 'CPRCCEP');
```

La proyección usa la misma base de decisiones del contexto. Si la oferta de referencia difiere de la oferta vigente, la propuesta se conserva como referencia pendiente de confirmación; la comprobación de CP y CPRCCEP con el expediente real requiere ejecutar la consulta anterior y la evaluación sombra con la misma base.

## Evidencia técnica

- Se actualizaron los atributos de validación ya existentes mediante los periodos esperados en [`valores-esperados-bloque8.json`](validacion_runtime/valores-esperados-bloque8.json): `2027-1` evaluado y `2027-2` proyectado.
- `data-v2-*` permanece como contrato técnico; los textos de estudiante no exponen códigos internos.
- No se incluyeron los documentos de referencia sin seguimiento.

## Regresión

| Módulo | Comando | Resultado |
|---|---|---|
| `basegestor` | `mvn test -q` | 853 pruebas, 0 fallas, 0 errores, 0 omitidas |
| `gestorWeb` | `mvn test -q` | 52 pruebas, 0 fallas, 0 errores, 0 omitidas |

No se desplegó ningún artefacto. Se requiere recompilar y desplegar el WAR para validar los textos contra el expediente de referencia.
