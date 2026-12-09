# Resultado Bloque 13 - Preseleccion en periodo de inscripcion

Fecha: 2026-12-09  
Version de reglas: `RN-PE2024-2027-act-20261208`

## Alcance

Se implemento la preseleccion para el **Simulador** y la **Validacion** cuando el
periodo de inscripcion/reinscripcion esta operativo. No se modificaron
Proyeccion de carga, Expectativa de logro, el proceso productivo de Inscripcion
ni la simulacion durante cursamiento.

## Parametro y diagnostico

| Parametro | Valor por omision | Alternativa | Uso |
|---|---|---|---|
| `V2_SEMESTRE_A_INSCRIBIR` | `MENOR_SEMESTRE_OBLIGATORIAS_PENDIENTES_OFERTADAS` | `REFERENCIA_6_9` | Determina el semestre de las obligatorias nuevas que se marcan inicialmente. |

El calculo se concentra en `AsistenteInscripcionServiceImpl`. Siempre se
conservan en el contexto `semestreReferenciaRn69`, `semestreAInscribir` y el
criterio aplicado para explicar la propuesta y su traza.

La variable de entorno `B11_ID_PERSONA_CASO_QA` no estaba presente en esta
sesion, por lo que no se consulto ningun expediente real ni se registro un
identificador personal. La prueba sintetica equivalente confirma el resultado
solicitado para la configuracion QA: referencia RN-6.9 = **6**; criterio por
omision = semestre a inscribir **5**; alternativa `REFERENCIA_6_9` = semestre
a inscribir **6**.

## Comportamiento aplicado

1. Se preseleccionan primero las UD con adeudo reprobatorio que estan ofertadas,
   ordenadas por mayor numero de intentos, bloque B1/B2 y clave.
2. Si no aplica RN-6.4, se agregan obligatorias ofertadas, elegibles y
   pendientes del semestre a inscribir, hasta la carga maxima; el desempate es
   B1, B2 y orden de mapa.
3. Las UD posteriores y las optativas permanecen visibles, pero no se marcan
   por esta propuesta inicial.
4. Bajo RN-6.4 se preseleccionan solo los adeudos de regularizacion; esas
   casillas no son desmarcables. Fuera de ese supuesto, la preseleccion es
   modificable. Una UD solo se bloquea por las restricciones vigentes de
   RN-6.1.2 d, RN-8.1 o RN-6.4.
5. Para seriacion interbloque, al seleccionar la antecedente B1 se selecciona y
   bloquea la subsecuente B2 como `PENDIENTE_POR_SERIACION`; al desmarcar la
   antecedente, se retira la subsecuente y se muestra el aviso correspondiente.

En el caso QA esperado, la propuesta inicial es `EBID`, `EAA`, `EAAR`, `ENEB`,
`EC` y `EG`; las UD de septimo permanecen visibles sin marcar. Antes de este
ajuste EBID podia quedar bloqueada por la seleccion sugerida heredada del bean.
Ahora solo queda bloqueada cuando su decision curricular lo requiere; una
preseleccion ordinaria es desmarcable.

## Asistente virtual y trazabilidad

El asistente virtual explica al estudiante que primero se registran las UD de
regularizacion ofertadas y despues las obligatorias del semestre a inscribir,
dentro de la carga maxima. En vista gestor, la opcion **Regla aplicada**
identifica `RN-6.3` y `RN-4.2 d` y conserva el semestre calculado en la
trazabilidad del contexto. La configuracion expone la version
`RN-PE2024-2027-act-20261208`.

## Pruebas agregadas o actualizadas

| Cobertura | Prueba |
|---|---|
| Adeudo y obligatorias del semestre; no preselecciona posteriores ni optativas | `AsistenteInscripcionPrioridadesTest#bloque13PreseleccionaAdeudoYObligatoriasDelSemestreSinTomarPosterioresNiOptativas` |
| RN-6.4 deja solo adeudos y no desmarcables | `AsistenteInscripcionPrioridadesTest#bloque13ConRezagoSeveroMantieneSoloAdeudosYLosHaceNoDesmarcables` |
| Referencia RN-6.9 y alternativa parametrizable | `AsistenteInscripcionPrioridadesTest#bloque13CalculaMenorSemestreObligatorioPendienteOfertadoYConservaAlternativaReferencia` |
| Orden de regularizacion | `AsistenteInscripcionPrioridadesTest#bloque13OrdenaRegularizacionPorIntentosYDespuesPorBloqueYMapa` |
| Solo periodo de inscripcion operativo | `AsistenteInscripcionPrioridadesTest#bloque13NoPreseleccionaObligatoriasFueraDelPeriodoOperativo` |
| Configuracion por omision y alternativa | `AsistenteInscripcionPrioridadesTest#bloque13ParametroConservaDefectoYAlternativaDeSemestreReferencia` |
| Comparacion directa de ambos criterios | `AsistenteInscripcionPrioridadesTest#bloque13CentralizaSemestreAInscribirYPermiteCompararAmbosCriterios` |
| Ruta real Bean/XHTML y selecciones | `PreseleccionPeriodoInscripcionBloque13Test#rutaRealDelBeanConservaSoloLaPreseleccionDelContextoActivo` |
| Bloqueo exclusivo por RN-6.4 | `PreseleccionPeriodoInscripcionBloque13Test#rutaRealDelBeanBloqueaSoloLaPreseleccionDeRezagoSevero` |
| Seleccion y retiro interbloque | `PreseleccionPeriodoInscripcionBloque13Test#rutaRealDelBeanSeleccionaYBloqueaSubsecuenteInterbloque`, `#rutaRealDelBeanQuitaSubsecuenteCuandoSeDesmarcaAntecedenteInterbloque` |
| Controles XHTML reales | `PreseleccionPeriodoInscripcionBloque13Test#xhtmlUsaLaRutaRealDeSeleccionYActualizacionInterbloque` |
| Explicacion del asistente virtual | `PreseleccionPeriodoInscripcionBloque13Test#asistenteVirtualExplicaLaPreseleccionDelPeriodoOperativo` |
| Seriacion 8.1 B1/B2 en estudiante y gestor | `SeriacionInterbloqueBloque12HTest` |

## Regresion ejecutada

```bash
cd codigoFuente/basegestor && mvn -q clean test
cd codigoFuente/basegestor && mvn -q install -DskipTests
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Modulo | Resultado Surefire |
|---|---|
| `basegestor` | 894 ejecutadas, 0 fallas, 0 errores, 0 omitidas |
| `gestorWeb` | 129 ejecutadas, 0 fallas, 0 errores, 0 omitidas |

Durante ambas suites Surefire registra mensajes heredados de descubrimiento
JUnit/TestNG para algunas clases antiguas; no producen fallas, errores ni
pruebas omitidas en los resumentes anteriores.

## Archivos principales

- `basegestor/.../AsistenteInscripcionServiceImpl.java`
- `basegestor/.../ParametrosCurricularesV2DTO.java`
- `basegestor/.../ConfiguracionEvaluacionCurricularV2ServiceImpl.java`
- `gestorWeb/.../TablaCurricularAsistidaBean.java`
- `gestorWeb/.../PreseleccionPeriodoInscripcionBloque13Test.java`

## Anexo - Ajustes de revision

### RN-6.1.2 d: pendientes al elegir quinto

Cuando la seleccion contiene al menos una UD de quinto semestre, cada UD
ofertada y preseleccionada por **Regularizacion** queda temporalmente bloqueada
para evitar que se omita y se sustituya por una UD de quinto. El aviso identifica
la clave de la pendiente en lenguaje de estudiante. Al desmarcar todas las UD de
quinto, la pendiente vuelve a ser modificable y se muestra el aviso de liberacion.

Cobertura de ruta real:
`PreseleccionPeriodoInscripcionBloque13Test#rutaRealDelBeanBloqueaPendienteAlSeleccionarQuintoYLaLiberaAlRetirarlo`.

### RN-6.4: preseleccion modificable

Las reprobadas de regularizacion continúan preseleccionadas, pero pueden
desmarcarse. RN-6.4 restringe exclusivamente que se agreguen UD ajenas a
regularizacion; no convierte la propuesta en una seleccion obligatoria. La ruta
real verifica ambas partes en
`PreseleccionPeriodoInscripcionBloque13Test#rutaRealDelBeanEnRezagoSeveroPermiteDesmarcarRegularizacionPeroNoAgregarAjena`.

### Orden de regularizacion

El campo que se utilizaba es `intentosReprobadosPorUd`. Su origen es la consulta
`InscripcionRepository#obtenerIntentosReprobadosPorPersona`, cuyo alias SQL es
`intentos_reprobados`: cuenta participaciones distintas con acta cerrada,
calificacion reprobatoria y sin baja autorizada. Por ello no cuenta una baja
autorizada ni la inscripcion en curso. La variable de comparacion se renombro a
`reprobacionesConAdeudoPorUd` para reflejar su significado.

La prueba
`AsistenteInscripcionPrioridadesTest#bloque13OrdenaPorReprobacionesConAdeudoSinContarBajaAutorizadaNiCursamiento`
compara una UD con dos reprobaciones y una baja autorizada contra otra con dos
reprobaciones; ambas empatan en el conteo de adeudo y se resuelven por bloque y
clave.
