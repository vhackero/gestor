# Resultado Bloque 10-C: matriz de observaciones

Fecha de ejecución: 2026-12-02
Rama: `feature/ajustes_adicionales_motor_v2_20261130`
Alcance: presentación de **UD prioritarias** y textos de continuidad. No se modificaron decisiones del Motor Curricular V2, datos académicos, Inscripción ni el modo sombra.

## Matriz de atención

| Observación | Texto/comportamiento anterior | Ubicación aplicada | Resultado nuevo | Prueba | Estado |
|---|---|---|---|---|---|
| 10-C.0 Seriación | Redacción genérica sobre selección y créditos | `TablaCurricularAsistidaBean.java:1767-1770` | “Mientras no acredites una unidad didáctica antecedente, no podrás inscribir las unidades didácticas que dependen de ella.” | `TablaCurricularAsistidaBloque10CTest#vistaConservaTextosAprobadosDelBloque10C` | Conforme |
| 10-C.0 Baja | Relacionaba reincorporación con oportunidades | `TablaCurricularAsistidaBean.java:1771-1774` | “Reincorporarte de forma continua te ayuda a concluir tu plan de estudios dentro del plazo máximo.” | `TablaCurricularAsistidaBloque10CTest#vistaConservaTextosAprobadosDelBloque10C` | Conforme |
| 10-C.0 Irregularidad | Incluía UD no cursadas y una segunda instrucción | `TablaCurricularAsistidaBean.java:1779-1781` | Texto literal de la restricción con 4 o más reprobadas y prioridad con oferta | `TablaCurricularAsistidaBloque10CTest#vistaConservaTextosAprobadosDelBloque10C` | Conforme |
| 10-C.1 Reprobadas | “Con 4 o más reprobadas pendientes...” | `tablaCurricularAsistida.xhtml:2252-2258` | “Si tienes 4 o más UD reprobadas, tu carga académica se limitará a regularización.” | `TablaCurricularAsistidaBloque10CTest#vistaConservaTextosAprobadosDelBloque10C` | Conforme |
| 10-C.2 Oportunidades | Referencia variable y nota extensa | `TablaCurricularAsistidaBean.java:4145-4147`; `tablaCurricularAsistida.xhtml:2261-2267` | Referencia fija “Registro de oportunidades por UD” y nota literal aprobada | `AsistenteCurricularV2ResultadoAdapterTest#noPresentaOportunidadesOSustitucionesComoDatosConcluyentesSinFuente`; `TablaCurricularAsistidaBloque10CTest#vistaConservaTextosAprobadosDelBloque10C` | Conforme |
| 10-C.3 Recursamiento | “Antecedentes verificados en historial e inscripción vigente” | `TablaCurricularAsistidaBean.java:4227-4229`; `tablaCurricularAsistida.xhtml:2270-2276` | “Historial e inscripción actual consultados” | `TablaCurricularAsistidaBloque10CTest#vistaConservaTextosAprobadosDelBloque10C` | Conforme |
| 10-C.4-A Sustituciones sin optativas adicionales | Siempre `— casos` y “No disponible” | `TablaCurricularAsistidaBean.java:4231-4288`; `tablaCurricularAsistida.xhtml:2279-2282` | `0 casos`, “Sin UD optativas adicionales registradas.” y mensaje de cero confirmado | `TablaCurricularAsistidaBloque10CTest#sustitucionesMuestraCeroCuandoNoHayOptativasAdicionalesRegistradas` | Conforme |
| 10-C.4-B Optativas adicionales sin relación verificable | Siempre la misma leyenda, sin distinguir el alcance | Mismas referencias de 10-C.4-A | `— casos`, “Información de sustituciones no disponible.” y orientación al historial/instancia académica | `TablaCurricularAsistidaBloque10CTest#sustitucionesMarcaInformacionNoDisponibleCuandoHayOptativasAdicionalesSinRelacion` | Conforme |
| 10-C.4-C Relación formal verificable | La vista no tenía contrato de filas | `SustitucionOptativaAdicionalDTO.java`; `AsistenteInscripcionContextoDTO.java:58-72,357-360`; `TablaCurricularAsistidaBean.java:4248-4315`; `tablaCurricularAsistida.xhtml:2280-2282` | Tabla con ruta, oportunidades, sustituciones y situación; no se infiere una relación ausente | `TablaCurricularAsistidaBloque10CTest#sustitucionesPresentaRelacionFormalSinInferirElAdeudo`; `Bloque6Rn20261119Test#rn711ConservaSustitucionFormalAnteBajaPosteriorYRecursamiento` | Conforme con fuente pendiente |
| 10-C.5 Bajas parciales | “Solicitudes autorizadas y aplicadas; movimientos identificados” | `TablaCurricularAsistidaBean.java:4240-4242`; `tablaCurricularAsistida.xhtml:2284-2291` | “Bajas parciales aplicadas en tu trayectoria” | `TablaCurricularAsistidaBloque10CTest#vistaConservaTextosAprobadosDelBloque10C` | Conforme |
| 10-C.6 Bajas temporales | Indicaba que requerían una fuente adicional | `tablaCurricularAsistida.xhtml:2293-2300` | Consulta en historial o instancia académica correspondiente | `TablaCurricularAsistidaBloque10CTest#vistaConservaTextosAprobadosDelBloque10C` | Conforme |
| 10-C.7 Unidades de contador | Literales plurales fijos para bajas y sustituciones | `TablaCurricularAsistidaBean.java:4267-4276,4318-4324`; `tablaCurricularAsistida.xhtml:2280,2286,2295` | `1 caso`/`N casos`, `1 movimiento`/`N movimientos`, `1 periodo`/`N periodos`; las otras tres fichas conservan `UD` | `TablaCurricularAsistidaBloque10CTest#contadoresDeBajasMantienenConcordanciaGramatical` | Conforme |

## Sustituciones de optativas adicionales

La clasificación de cero reutiliza los mismos conteos que la Situación académica usa para optativas adicionales actuales y acreditadas. La nueva lista `sustitucionesOptativasAdicionales` sólo acepta relaciones formales; si la fuente no la llena, la tarjeta no crea equivalencias ni reinicia oportunidades.

La fuente institucional productiva de relaciones original→sustituta sigue pendiente. Por ello, el estado B se muestra cuando hay optativas adicionales clasificadas pero no hay relación verificable. El estado C está cubierto con datos sintéticos y queda listo para la integración de esa fuente.

## Textos complementarios revisados

Se conservaron literalmente, porque no fueron sustituidos por las observaciones:

- Unidad seriada sin oferta: “En caso de que la unidad didáctica seriada no se esté ofertando en este periodo, puedes seleccionar unidades didácticas optativas para mantenerte como estudiante activo.”
- Planificar carga de reingreso: “Te recomendamos planificar tu carga académica considerando el tiempo disponible para asegurar la acreditación de las unidades didácticas registradas en tu reingreso.”

Ambos se encuentran en `TablaCurricularAsistidaBean.java:1769,1773`.

## Verificación

| Comando | Resultado |
|---|---|
| `mvn -f codigoFuente/basegestor/pom.xml -q test` | 854 pruebas, 0 fallas, 0 errores, 0 omitidas |
| `mvn -f codigoFuente/gestorWeb/pom.xml -q test` | 68 pruebas, 0 fallas, 0 errores, 0 omitidas |

No se desplegó un WAR ni se realizó validación visual en ambiente. Corresponde validar tras despliegue el caso A en la tarjeta de sustituciones: contador `0 casos`, subtítulo y mensaje de cero confirmado.
