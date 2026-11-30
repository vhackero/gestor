# Resultado Bloque 9-ter

Fecha: 2026-11-30

## 0. Trazabilidad de regresión

Se ejecutó el comando solicitado:

```text
git diff --stat 765649f9 071b556e -- '*Test*.java'
.../AsistenteInscripcionPrioridadesTest.java | 62 ++++++++++++++++++++++
.../MallaCurricularAlumnoBeanV2Test.java     |  4 +-
2 files changed, 64 insertions(+), 2 deletions(-)
```

No se eliminó ni renombró ninguna prueba de `basegestor` entre ambos commits. En `AsistenteInscripcionPrioridadesTest` se agregaron dos métodos: `expectativaCuentaUdsDistintasYConservaElMismoUniversoEnAmbosEscenarios` y `proyeccionNoIncluyeUnaUdEnCursoSinHipotesisDeResultado`. El cambio en `MallaCurricularAlumnoBeanV2Test` actualiza una expectativa de presentación.

El conteo textual de anotaciones `@Test` es 1,629 en `765649f9` y 1,631 en `071b556e`. La diferencia de ejecución histórica 874 a 853 no procede de este rango de commits: Surefire no declara `includes`, `excludes` ni `skip` en ninguno de los dos POM. Las cuatro omitidas informadas en 8-bis no están identificadas por nombre en el registro disponible; la ejecución actual no omite pruebas (`853/0/0/0`). No se restauró ninguna porque no hay evidencia de una eliminación sin justificación de RN.

## Cambios y pruebas

| Punto | Cambio | Prueba |
|---|---|---|
| Barrido de textos | Se eliminaron expresiones visibles restantes de prioridad/estatus técnicos en detalle del Simulador, validación y diálogo. La vista conserva códigos solo en atributos `data-v2-*`. | `AsistenteCurricularV2ResultadoAdapterTest#d02BarridoDeVistasNoExponeCodigosNiEstadosTecnicos` |
| D-03 | El periodo siguiente se calcula como `2026-2 -> 2027-1` y `2027-1 -> 2027-2`. | `#d03CalculaElPeriodoProyectadoEntreBloquesYAnos` |
| D-05 | Cuando existe una sola alternativa se informa que no hay suficientes UD compatibles para construir alternativas distintas. Los textos de aporte y consideración permanecen separados. | `#d05ExplicaAlternativaUnicaYMantieneAporteDistintoDeConsideracion` |
| D-07 | La pestaña muestra el mensaje de referencia cuando no hay UD en curso para hipótesis. | `#d07ConservaMensajeDeExpectativaCuandoNoHayUdEnCurso` |
| D-12 | Recursamientos se calcula como oportunidades computables menos la primera: `2 de 3 -> 1 de 2`; las bajas autorizadas se excluyen antes del cálculo. | `#d12DerivaRecursamientosDeOportunidadesYExcluyeLaPrimera` |

## D-10: denominador de avance

El parámetro `V2_TOTAL_CREDITOS_AVANCE` conserva el valor `REQUISITO_SIN_ADICIONALES`. No se cambió la lógica académica ni el total institucional.

| Fuente / pantalla | Gestión Industrial | Cálculo actual |
|---|---:|---|
| Fichas del plan | 362 créditos, 52 UD | 28 obligatorias (218) + 24 optativas (144) |
| Mapa curricular | 290 créditos | 218 obligatorias + 72 créditos de 12 optativas de 6 |
| Situación académica | 40 UD | 28 obligatorias + 8 optativas requeridas + 4 adicionales |
| Total institucional | 340 créditos | `rel_creditos_totales_por_plan.total_creditos` |
| Requisito con 8 requeridas | 266 créditos, 36 UD | 218 obligatorias + 48 de ocho optativas |

La tabla `tbl_ficha_descriptiva_programa` solo contiene `tipo=Obligatoria/Optativa`; no identifica requerida frente a adicional. Por ello, no existe una base de datos suficiente para implementar y probar que Mapa, Situación y Simulador usen el mismo denominador sin decidir institucionalmente el total aplicable por plan. El parámetro deja preparado el ámbito, pero la unificación queda bloqueada por la respuesta académica sobre 266/290/340/362.

## Ejecución

- Focalizada Web: `AsistenteCurricularV2ResultadoAdapterTest`: 39 pruebas, 0 fallas, 0 errores, 0 omitidas.
- Regresión completa final: `basegestor` 853 pruebas y `gestorWeb` 51, ambas sin fallas, errores ni omitidas.

No se desplegó WAR ni se modificaron datos.
