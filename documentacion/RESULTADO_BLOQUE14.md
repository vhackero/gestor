# Resultado Bloque 14 - verificacion QA 2026-12-09

## Anexo Incidente 09-12 tarde - carga de contexto curricular

### Causa y consulta afectada

El fallo `No Dialect mapping for JDBC type: 0` provenía de
`InscripcionRepository#obtenerInscripcionPorPersona`, invocado por
`InscripcionFacadeImpl#obtenerInscripcionPersona` al construir el contexto de
consulta de Historial, Mapa y Asistente. La consulta nativa proyectaba un
literal `NULL` sin tipo para conservar la posición histórica de `programa`:

```sql
SELECT DISTINCT tp.id_persona,
       tp.sso_idUsuario,
       tp.sso_nombre,
       tp.sso_apellidoPaterno,
       tp.sso_apellidoMaterno,
       rpc.sso_correoElectronico,
       tpa.id_plan,
       tpl.nombre,
       CAST(NULL AS CHAR) AS programa,
       tpa.id_convocatoria
FROM tbl_persona tp
INNER JOIN rel_persona_correo rpc ON rpc.id_persona = tp.id_persona
INNER JOIN tbl_persona_aspirante tpa ON tpa.id_persona = rpc.id_persona
INNER JOIN tbl_planes tpl ON tpl.id_plan = tpa.id_plan
INNER JOIN tbl_convocatoria tc ON tc.convocatoria_id = tpa.id_convocatoria
WHERE tp.id_persona = :idPersona
  AND tc.activo = 1
```

El literal sin tipo fue introducido por el commit
`399c64b211c2d3bd539e8241aacc32ad5e969de6`
(`fix: unifica consulta de plan y oferta del simulador`). Ese cambio eliminó la
unión a `tbl_ficha_descriptiva_programa`, correctamente, para que el plan no se
multiplique por cada UD; el defecto fue dejar la columna de compatibilidad como
`NULL` sin `CAST`.

### Corrección aplicada

- `programa` se proyecta como `CAST(NULL AS CHAR) AS programa`; Hibernate
  recibe metadata JDBC de texto y conserva el mapeo posicional sin volver a unir
  fichas curriculares.
- El único `NULL` proyectado adicional de `InscripcionRepository` corresponde
  a la columna numérica `acta_cerrada_v2` de un `UNION`; se tipó como
  `CAST(NULL AS SIGNED)`. La revisión de los cambios entre `a9a02f80` y el
  incidente encontró un único `NULL` nuevo sin tipo: el de `programa`.
- La consulta se ejecutó en modo lectura contra la estructura local real, para
  los dos expedientes QA definidos sólo en la sesión. Resultado agregado:
  `2` expedientes consultados, `2` con una fila, `2` con un plan distinto y `2`
  con nombre institucional disponible. No se registraron identificadores ni
  datos personales en este documento.

### Contexto de vista gestor

`TrayectoriaAcademicaContextoBean#validarUsuarioAutenticado` ahora conserva la
persona objetivo durante una consulta de gestor aunque sea distinta del usuario
autenticado. Guarda la identidad del gestor que abrió el contexto y únicamente
lo limpia si cambia ese gestor; la matrícula y el nombre continúan resolviéndose
desde la persona objetivo.

Prueba: `TrayectoriaAcademicaContextoBeanBloque11DTest#incidente0912GestorConservaExpedienteAjenoYSoloLoInvalidaAlCambiarGestor`.
Verifica una vista gestor con expediente ajeno, matrícula/nombre del expediente,
y la invalidación al cambiar la cuenta gestora.

### Trazabilidad V2 sin tabla aditiva

`TblEvaluacionCurricularV2` es la entidad de la tabla
`tbl_evaluacion_curricular_v2`, introducida por
`54123450a12485d41c2138358e74f2f2f0d22476`. La usa
`TrazabilidadEvaluacionCurricularV2ServiceImpl`: lee con
`findByIdPersonaAndIdPlanAndVersionReglasAndOrigenConsultaAndHashContexto` y
`findOne`, y escribe con `save` el encabezado, las UD, reglas y excepciones.

El modo sombra queda ahora sin escritura por omisión. La persistencia requiere
que la propiedad JVM `V2_TRAZABILIDAD_SOMBRA_HABILITADA=true` esté configurada
explícitamente y que las tablas aditivas existan. Tanto la consulta normal del
Asistente como el diagnóstico E2E respetan el parámetro; con el valor por
omisión no consultan ni escriben esa tabla y la ausencia no interrumpe las
vistas.

Pruebas: `EvaluacionCurricularV2ServiceTest#f0U07ConfiguracionSeparaVersionVigenciaYModoSombra` confirma el valor por omisión;
`DiagnosticoE2EEvaluacionCurricularV2ServiceTest#f11AU02EjecutorUsaFuenteAdaptadorYMotorSinMutarOrigen`
habilita expresamente la trazabilidad para cubrir la ruta técnica.

### Estado inicial no mezclado

Antes de esta corrección el árbol ya tenía cinco grupos no rastreados, que no
se modificaron ni se incluirán en el commit del incidente:

```text
Codex_INSTRUCCIONES_bloque14_verificacion_QA_20261209.md
documentacion/DIAGNOSTICO_SIMULADOR_Y_PROYECCION_QA.md
documentacion/Diseno_pantallas_Asistente_curricular_VERSION_FINAL_20261130.docx
documentacion/Diseno_pantallas_Asistente_curricular_VERSION_FINAL_20261130.html
documentacion/recursos_diseno_asistente_curricular_final/
```

Las pruebas de la consulta y el contexto se agregaron a
`PlanVigenteConsultaBloque14Test` y
`TrayectoriaAcademicaContextoBeanBloque11DTest`, respectivamente.
`AsistenteInscripcionPrioridadesTest#incidente0912ModoSombraNoEscribeTrazabilidadSinParametroExplicito`
confirma que el flujo real del Asistente no invoca trazabilidad sin el parámetro
explícito. La regresión completa se reporta al cierre de este anexo.

### Regresión del incidente

Se ejecutaron sobre el mismo árbol de trabajo, sin filtros:

```bash
cd codigoFuente/basegestor && mvn -q clean install
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Módulo | Pruebas | Fallas | Errores | Omitidas |
|---|---:|---:|---:|---:|
| `basegestor` | 903 | 0 | 0 | 0 |
| `gestorWeb` | 151 | 0 | 0 | 0 |

Surefire conserva avisos históricos del proveedor TestNG al inspeccionar algunas clases
JUnit; no producen fallas, errores ni omisiones en los resúmenes anteriores.

## Decision vigente: semestre de referencia

`V2_SEMESTRE_A_INSCRIBIR` usa ahora `REFERENCIA_6_9` por omision. La alternativa
`MENOR_SEMESTRE_OBLIGATORIAS_PENDIENTES_OFERTADAS` se conserva solo como configuracion.
La traza se nombra **Semestre de referencia**. Las obligatorias ofertadas de un semestre
anterior sin inscripcion se proponen despues de los adeudos reprobados, con prioridad de
regularizacion; la interpretacion queda sujeta a confirmacion de las areas.

## Anexo 14-0 - identificacion del build y contraste con HEAD

Las cuatro vistas curriculares incluyen el atributo no visible `data-build` y un comentario
HTML homonimo: Historial, Mapa, Asistente y Hub. El valor se obtiene de los metadatos del
manifiesto del WAR y admite su inyeccion por el script de empaquetado mediante
`gestor.build.commit` y `gestor.build.date`.

| Elemento | Ruta | Evidencia |
|---|---|---|
| Mapa | `mallaCurricularAlumno.xhtml` | `data-build` y comentario del bean de la malla |
| Asistente | `tablaCurricularAsistida.xhtml` | `data-build` y comentario del bean del asistente |
| Historial | `constancias.xhtml` | `data-build` y comentario del bean de historial |
| Hub | `HubTrayectoriaEstudiante.xhtml` | `data-build` y comentario del bean de expediente |

Pruebas directas de la decision: `AsistenteInscripcionPrioridadesTest#bloque14ParametroUsaReferenciaRn69PorDefectoYConservaAlternativa` y `AsistenteInscripcionPrioridadesTest#bloque14PreseleccionaObligatoriaAnteriorNuncaInscritaDespuesDeAdeudo`.

Los identificadores QA se consumieron exclusivamente como variables de entorno de la sesion;
no se incluyen en este reporte ni en codigo o pruebas.

## Anexo 14-1 - sesion, identidad y navegacion

`TrayectoriaAcademicaContextoBean#validarUsuarioAutenticado` invalida el objetivo curricular
de una consulta de estudiante cuando cambia la persona autenticada. Mapa, Historial y
Asistente lo invocan antes de resolver la persona objetivo. La cuenta de acceso ya no se usa
como nombre: si no se dispone de nombre institucional se muestra `Nombre no disponible`.

El cierre de sesion existente se realiza en
`HttpLogoutSuccessHandler#onLogoutSuccess`, que invalida la `HttpSession`.

Prueba: `TrayectoriaAcademicaContextoBeanBloque11DTest#bloque14CambioDeUsuarioLimpiaElObjetivoDeSesionAnterior`.

## Anexo 14-2 - Simulador y preseleccion

La etiqueta de la Validacion del Simulador expresa ahora `Créditos seleccionados`; se retiró
la unidad inexistente `horas/semana`. El total ya se obtiene de `getFilasValidacion()`, que
filtra la selección actual, por lo que no usa la oferta completa.

La preseleccion operativa usa la misma propuesta de `AsistenteInscripcionServiceImpl`:
adeudos, obligatorias anteriores nunca inscritas y después obligatorias del semestre de
referencia. Las unidades bloqueadas o condicionadas no forman parte de la propuesta.

Prueba de ruta XHTML: `PreseleccionPeriodoInscripcionBloque13Test#bloque14ValidacionNombraLosCreditosYNoHorasSemana`.

## Anexo 14-3 - situacion academica y datos coherentes

Los créditos totales ya proceden de `rel_creditos_totales_por_plan` a través de
`CreditosTotalesPlanDTO`; el Mapa prioriza ese valor institucional sobre cualquier suma de
la malla. Se conserva el acumulado aun si supera ese total, sin recalcular denominadores.

La advertencia de fuentes parciales se redujo a una sola frase funcional:
`Parte de esta información está en actualización.` El subtítulo de la ficha se normalizó a
`Periodos de baja temporal autorizados.`

Prueba: `AsistenteCurricularV2ResultadoAdapterTest` valida la nota única de información
parcial. La fuente de créditos se valida por `MallaCurricularAlumnoBean#resolverCreditosPlanTotal`.

## Anexo de regresión y bisect (continuación del Bloque 14)

Se ejecutaron, sin filtros:

```bash
cd codigoFuente/basegestor && mvn -q clean test
cd codigoFuente/gestorWeb && mvn -q clean test
```

Se ejecutó el contraste en un `git worktree` temporal sobre `a9a02f80` y posteriormente
en `HEAD`, con el mismo JDK, Maven y comandos anteriores. El resultado descarta una
regresión introducida por los commits del Bloque 14:

| Revisión | basegestor | gestorWeb | Resultado |
|---|---:|---:|---|
| `a9a02f80` | 894/0/0/0 | 129/0/0/0 | Conforme |
| `HEAD` | 895/0/0/0 | 131/0/0/0 | Conforme |

El proveedor TestNG escribe avisos `Failure in JUnit mode ... cannot retrieve JUnit method`
al explorar clases heredadas cuyo nombre coincide con el patrón de pruebas. Los avisos ya
se producen en `a9a02f80`: 119 en `basegestor` y 15 en `gestorWeb`, exactamente la misma
cantidad observada en `HEAD`. Surefire registra una sola suite por módulo, sin fallas,
errores u omisiones; por ello no se excluyeron clases ni se cambió el proveedor de pruebas.

El bisect de cambios de este bloque confirma además que `basegestor` no tuvo cambios de
`pom.xml`; el único cambio de `gestorWeb/pom.xml` agrega entradas de manifiesto del WAR y
no altera Surefire, JUnit ni TestNG. La hipótesis sobre `414c52db` queda descartada: ese
commit solo corrige un comentario XML inválido.

## Anexo 14-2.1 - seriacion y bloqueo falso de quinto/septimo

Diagnostico en modo lectura del expediente QA-C, identificado solo por su alias: el plan
tiene diez relaciones directas de seriacion. La relacion directa relevante es `EFDC -> EFDP`.
`EAA` y `EC` no tienen antecedente directo configurado. El historial consolidado confirma dos
resultados no acreditados para `EFDC` y una acreditacion historica de `EFDP`; esta ultima se
presenta como dato historico y no se modifica.

La causa del bloqueo falso era una regla heredada de "cierre anual": con cualquier
obligatoria reprobada calculaba el ano mas antiguo y bloqueaba todas las obligatorias de anos
posteriores. Esa inferencia no procede como seriacion ni como control de avance. Se retiro de
la construccion de unidades del Simulador y de los mensajes de reglas activas. La seriacion
permanece basada exclusivamente en `id_programa_antecedente`; el control de avance de quinto
lo decide V2 contra la seleccion actual. Por tanto, una UD de septimo ya no se bloquea por una
reprobacion previa sin relacion directa.

La validacion del Simulador ahora adjunta el resultado V2 calculado con las UD seleccionadas.
Es evidencia de consulta en modo sombra y no sustituye ni modifica la validacion efectiva del
modulo de Inscripcion.

| Prueba | Criterio | Resultado |
|---|---|---|
| `AsistenteInscripcionPrioridadesTest#bloque14NoBloqueaSeptimoPorCierreAnualHeredadoSinSeriacionDirecta` | Una reprobacion de tercero no bloquea una UD de septimo sin seriacion directa. | Conforme |
| `AsistenteInscripcionPrioridadesTest#bloque14NoExponeCierreAnualComoPrerrequisitoGenerico` | La ruta que alimenta reglas activas no publica el cierre anual como prerrequisito generico. | Conforme |
| `AsistenteInscripcionPrioridadesTest#bloque14ValidacionDelSimuladorAdjuntaLaDecisionV2DeLaSeleccionActual` | La ruta de validacion conserva la evaluacion V2 construida con la seleccion actual. | Conforme |
| `EvaluacionCurricularV2Fase9DTest#f9DU05Rn61AplicaSoloS5YNoAplicaS7S8` | RN 6.1 se limita a quinto; no se propaga a septimo u octavo. | Conforme |

Regresion posterior al cambio:

```bash
cd codigoFuente/basegestor && mvn -q clean test
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Modulo | Pruebas | Fallas | Errores | Omitidas |
|---|---:|---:|---:|---:|
| `basegestor` | 898 | 0 | 0 | 0 |
| `gestorWeb` | 131 | 0 | 0 | 0 |

### Complemento de evidencia de seleccion (QA-C)

La evidencia de consulta del alias QA-C confirma que `EFDC` es la pendiente ofertada
relevante para avance de quinto. La ruta que pinta el Simulador aplica RN-6.1.2 d
sobre la seleccion actual: con `EFDC` incluida, las UD de quinto siguen seleccionables;
si se mantiene una UD de quinto seleccionada, `EFDC` queda no desmarcable y el aviso
nombra la clave pendiente. Al retirar todas las UD de quinto, `EFDC` vuelve a ser
modificable. No se cambia el proceso efectivo de Inscripcion.

| Prueba de ruta real | Resultado |
|---|---|
| `PreseleccionPeriodoInscripcionBloque13Test#rutaRealDelBeanBloqueaPendienteAlSeleccionarQuintoYLaLiberaAlRetirarlo` | Verifica quinto seleccionable con la pendiente incluida, bloqueo de `EFDC` mientras quinto permanece y liberacion al retirarlo. |
| `PreseleccionPeriodoInscripcionBloque13Test#rutasRealesDelAsistenteYVirtualNoConservanElMensajeDeBloqueoMasivo` | Verifica que ni el XHTML del Asistente ni el bean que alimenta el Asistente virtual contienen `1 UD bloquea N UD`. |

## Anexo 14-7 y 1.3 - navegacion relativa

El inventario vigente de los componentes curriculares no contiene URL absoluta interna de
plataforma. Los botones de Hub, Busqueda, Historial, Mapa y Asistente usan acciones que
devuelven outcomes JSF; `faces-config.xml` los resuelve a rutas que comienzan en
`/views/`, relativas al contexto de la aplicacion. `constanciasAdmin.xhtml` usa
`expedienteAlumnoBean.navegaMallaCurricularAlumno`, no una URL literal.

| Archivo/componente | Tipo | Forma vigente |
|---|---|---|
| `HubTrayectoriaEstudiante.xhtml` | `p:commandButton` | Action del bean; outcome JSF. |
| `ExpedienteAlumnoBuscar.xhtml` | Iconos de acciones | Action del bean; conserva contexto de consulta. |
| `constancias.xhtml`, `constanciasAdmin.xhtml` | Botones y enlace al Asistente | Actions `navegaMallaCurricularAlumno` / `navegaAsistenteCurricular`. |
| `mallaCurricularAlumno.xhtml` | Boton contextual | `irAsistenteCurricular`, outcome JSF. |
| `tablaCurricularAsistida.xhtml` | Navegacion interna | Pestañas AJAX; la unica ruta explicita usa `/views/...` relativa al contexto. |

La busqueda estatica cubre tambien `getScheme`, `getRequestURL`, `getServerName`,
`getServerPort` y `sendRedirect` en los beans que atienden estas vistas. Los valores de
servicios externos en archivos de configuracion no se usan para navegar entre estas vistas
y permanecen fuera de este inventario. Infraestructura debe conservar
`proxy-address-forwarding=true` o su equivalente para redirecciones del contenedor ajenas
a estos componentes.

| Prueba | Criterio |
|---|---|
| `NavegacionCurricularBloque14Test#componentesCurricularesNoConstruyenNavegacionConEsquemaOHost` | Falla si una vista o bean curricular vuelve a forzar esquema, host, puerto o contexto `/plataforma`. |
| `NavegacionCurricularBloque14Test#outcomesCurricularesSeResuelvenEnVistasRelativasAlContexto` | Verifica que Mapa, Asistente y Hub se resuelven a `to-view-id` relativos, sin esquema. |

### Correccion posterior a la revision de 14-7

El defecto no dependia de una URL literal: los `p:commandButton` no AJAX devolvian
un outcome y JSF enviaba un `302`; detras del balanceador TLS, el contenedor construia la
URL absoluta con el esquema `http` que observa internamente. Se reemplazaron las
navegaciones puras de Historial a Mapa y Asistente, tanto de estudiante como de gestor,
por `p:button` GET con `outcome` relativo. El contexto curricular ya existe antes de llegar
al Historial, por lo que estas transiciones no requieren POST.

| Componente | Navegacion | Antes | Ahora |
|---|---|---|---|
| `constancias.xhtml` | Mapa / Asistente | `p:commandButton ajax=false` con action | `p:button` GET con outcome relativo. |
| `constanciasAdmin.xhtml` | Mapa / Asistente | `p:commandButton ajax=false` con action | `p:button` GET con outcome relativo. |
| Hub, Mapa y regreso a Hub | Contexto ya resuelto | Outcome JSF de servidor | Inventariados; pendiente de la conversion integral de controles de retorno. |
| Simulador, continuar inscripcion | POST que conserva seleccion | `faces-redirect=true` | `NavegacionCurricularUtil.redirigirRelativo`, 303 y `Location` relativo. |
| Busqueda | Selecciona persona objetivo | POST con parametro de fila | Se mantiene como excepcion: necesita preparar contexto; su conversion usa `viewParam` en el subbloque 1.4. |

`NavegacionCurricularUtil` no genera esquema, host ni puerto. Se probó con un contexto
de solicitud que representa el servidor interno HTTP y la cabecera queda como
`/plataforma/views/...`, nunca como `http://...`.

| Prueba | Criterio |
|---|---|
| `NavegacionCurricularBloque14Test#historialUsaGetRelativoParaMapaYAsistenteEnAmbasPerspectivas` | Cubre explícitamente `constancias.xhtml` y `constanciasAdmin.xhtml`; falla si vuelven a usar action POST para Mapa o Asistente. |
| `NavegacionCurricularBloque14Test#redireccionPostConservaLocationRelativoAunqueElServidorVeaHttp` | Verifica `303 Location` relativo con una respuesta simulada. |

Infraestructura debe habilitar `proxy-address-forwarding=true` o propagar
`X-Forwarded-Proto` correctamente. Esto sigue siendo necesario para redirecciones del
contenedor que no pertenecen a estos componentes.

Regresion posterior a esta correccion:

```bash
cd codigoFuente/basegestor && mvn -q clean test
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Modulo | Pruebas | Fallas | Errores | Omitidas |
|---|---:|---:|---:|---:|
| `basegestor` | 898 | 0 | 0 | 0 |
| `gestorWeb` | 138 | 0 | 0 | 0 |

## Anexo 14-1.2 - identidad visible

La causa del texto `Estudiante:` con una matricula era un fallback de
`TrayectoriaAcademicaContextoBean`: al faltar el nombre institucional reutilizaba la cuenta
de acceso. La cuenta queda ahora exclusivamente como matricula. Cuando no existe un nombre
disponible, Mapa y Asistente reciben `Nombre no disponible`; ambos elementos conservan sus
atributos `data-pii`.

| Prueba de ruta compartida | Resultado |
|---|---|
| `TrayectoriaAcademicaContextoBeanBloque11DTest#bloque14NoUsaLaMatriculaComoNombreEnLaRutaRealDeInicializacion` | La inicializacion de sesion conserva la cuenta como matricula y no como nombre. |
| `TrayectoriaAcademicaContextoBeanBloque11DTest#bloque14ConsultaGestorSinNombreNoConvierteLaCuentaEnNombre` | La consulta de gestor sin nombre institucional presenta el marcador funcional y conserva la matricula separada. |

## Regresion posterior a los anexos 14-2.1, 14-7 y 14-1.2

```bash
cd codigoFuente/basegestor && mvn -q clean test
cd codigoFuente/gestorWeb && mvn -q clean test
```

| Modulo | Pruebas | Fallas | Errores | Omitidas |
|---|---:|---:|---:|---:|
| `basegestor` | 898 | 0 | 0 | 0 |
| `gestorWeb` | 136 | 0 | 0 | 0 |

Surefire concluyo en ambos modulos. Los mensajes de descubrimiento JUnit/TestNG ya
conocidos no generan fallas, errores ni omisiones en los XML de Surefire.

## Anexo 14-7 complementario - cierre de redirecciones del servidor

Se sustituyeron los controles de navegacion pura por enlaces GET con `outcome` relativo.
Los controles que deben preparar el contexto de una fila o preservar la seleccion actual
usan `NavegacionCurricularUtil.redirigirRelativo`: responde `303` con una cabecera
`Location` relativa al contexto, sin delegar la construccion de una URL absoluta al
contenedor. No se modifico el proceso efectivo de Inscripcion.

| Archivo / componente | Control | Estado final |
|---|---|---|
| `HubTrayectoriaEstudiante.xhtml` | Abrir historial, mapa, asistente, accesos de orientacion y Cambiar estudiante | GET con `p:button` y `outcome` relativo. |
| `ExpedienteAlumnoBuscar.xhtml` | Iconos Hub, Historial, Mapa y Asistente | POST de contexto + `303 Location` relativo. |
| `constancias.xhtml` | Aviso al Asistente, volver al Hub, Mapa y Asistente | GET con `p:link` o `p:button`. |
| `constanciasAdmin.xhtml` | Aviso al Asistente, volver al Hub, Mapa y Asistente | GET con `p:link` o `p:button`. |
| `ExpedienteAlumno.xhtml` | Mapa, Asistente y Regresar | GET con `p:button`. |
| `mallaCurricularAlumno.xhtml` | Volver al Hub | GET con `p:button`. |
| `mallaCurricularAlumno.xhtml` | Abrir Asistente desde el panel contextual | POST para conservar la UD contextual + `303 Location` relativo. |
| `tablaCurricularAsistida.xhtml` | Volver al Hub | GET con `p:button`. |
| `tablaCurricularAsistida.xhtml` | Regresar y acciones del asistente virtual | AJAX; no hay redireccion del contenedor. |
| `tablaCurricularAsistida.xhtml` | Continuar inscripcion | POST necesario + `303 Location` relativo. |
| `templates/private/sidebar.xhtml` | Consulta de expediente, Mapa y Asistente | GET con `h:link` y `outcome` relativo. |

La lista blanca de POST no AJAX queda limitada a `abrirHubEstudiante`,
`abrirHistorialEstudiante`, `abrirMallaEstudiante`, `abrirAsistenteEstudiante`,
`irAsistenteCurricular` y `continuarInscripcion`. Todos preparan estado antes de invocar
la utilidad comun; no retornan outcomes de JSF. La carga de archivos de evidencia del Hub
permanece fuera de esa lista porque no navega.

| Prueba | Criterio |
|---|---|
| `NavegacionCurricularBloque14Test#botonesNoAjaxDeNavegacionUsanGetOLaListaBlancaDe303Relativo` | Falla ante cualquier boton no AJAX con `action` de navegacion fuera de la lista blanca. |
| `NavegacionCurricularBloque14Test#hubYRetornosDeGestorUsanGetRelativo` | Verifica los accesos GET del Hub y los retornos de Historial, Mapa y Asistente. |
| `NavegacionCurricularBloque14Test#menuYLecturaHistoricaNoConservanAccionesDeNavegacionDelAsistente` | Verifica menu lateral y lectura historica sin las acciones heredadas de navegacion. |
| `NavegacionCurricularBloque14Test#redireccionPostConservaLocationRelativoAunqueElServidorVeaHttp` | Comprueba `303 Location` relativo aun cuando el servidor interno se atienda por HTTP. |

Como complemento de infraestructura, WildFly debe operar con
`proxy-address-forwarding="true"` o el balanceador debe propagar correctamente
`X-Forwarded-Proto`; esto cubre redirecciones del contenedor externas a estos componentes.

## Anexo 14-1.4 - icono de situacion del gestor

El icono `btnAbrirHub` de la fila de resultados conserva la persona de la fila, prepara la
consulta de gestor mediante `prepararHubEstudianteGestor(persona)` y responde con un `303`
relativo al Hub. La correccion evita el antiguo outcome de servidor y mantiene la apertura
de la situacion del estudiante desde la misma fila consultada.

| Prueba | Resultado |
|---|---|
| `HubTrayectoriaOrientacionV2Test#busquedaConservaIconoDeSituacionYRetiraBotonGlobal` | Verifica el control real del XHTML, la preparacion de contexto de la persona de la fila y el uso de `NavegacionCurricularUtil`. |

## Anexo 14-1.5 - plan vigente comun entre pantallas

Diagnostico de lectura realizado con los cinco expedientes QA identificados solo por sus
variables de sesion: cada uno tiene exactamente un plan y una convocatoria activa. Los planes
resueltos fueron, respectivamente, `5`, `7`, `5`, `5` y `11`; por ello no se encontro una
ambiguedad vigente en los datos QA.

La discrepancia potencial estaba en la ruta: Historial y Asistente construyen el contexto por
`AsistenteInscripcionService#obtenerContextoAsistido`, mientras la Malla hacia una segunda
consulta a `InscripcionService#obtenerInscripcionPorPersona`. La Malla ahora obtiene el plan
desde `contextoAsistente.contextoBase.inscripcionPersona`, que es la misma resolucion que
consume el Asistente y que consulta el Historial. Si ese contexto no trae un plan resoluble,
la Malla no calcula y muestra `Plan en revision`; no selecciona un plan alterno.

| Pantalla | Fuente final del plan |
|---|---|
| Historial academico | `AsistenteInscripcionService#obtenerContextoAsistido` |
| Asistente y Simulador | `AsistenteInscripcionService#obtenerContextoAsistido` |
| Mapa curricular | `contextoAsistente.contextoBase.inscripcionPersona` |

| Prueba | Criterio |
|---|---|
| `MallaCurricularPlanVigenteBloque14Test#mallaUsaElPlanDelContextoQueCompartenAsistenteEHistorial` | La Malla recupera el mismo plan del contexto curricular. |
| `MallaCurricularPlanVigenteBloque14Test#mallaNoEligeUnPlanAlternoCuandoElContextoNoPuedeResolverlo` | Sin contexto o plan no hay seleccion alternativa. |
| `MallaCurricularPlanVigenteBloque14Test#rutaRealDeInicializacionNoHaceUnaSegundaConsultaDePlan` | La inicializacion real no conserva la consulta directa y deja la marca `Plan en revision`. |

## Anexo 14-2.4 - oferta en Proyeccion

La construccion de alternativas ahora descarta toda UD sin oferta en el periodo objetivo,
incluso si conserva prioridad por adeudo. Esa prioridad sigue visible en UD prioritarias con
la marca de falta de oferta, pero no se presenta como una alternativa seleccionable.

| Prueba | Criterio |
|---|---|
| `AsistenteInscripcionPrioridadesTest#proyeccionNoIncluyeUnaUdPrioritariaSinOfertaDelPeriodo` | Una UD prioritaria sin oferta no integra ningun escenario; una UD ofertada y habilitada permanece. |

## Anexo 14-1.5 complementario - resolucion determinista del plan

La consulta de lectura que alimenta el contexto curricular devolvia una fila por
ficha descriptiva del mismo plan. En el caso QA-B hubo un solo plan activo, pero
la consulta producia 56 filas y 44 nombres de ficha distintos; el servicio tomaba
la primera fila sin un orden contractual. Esa es la causa de que el nombre de una
UD pudiera aparecer como si fuera el programa en una pantalla, aun sin cambio de
plan de la persona.

La consulta ahora devuelve filas distintas por plan activo y ya no se une a
`tbl_ficha_descriptiva_programa`. El nombre de plan, total de creditos y promedio
se resuelven desde el mismo contexto asistido en Historial, Mapa, Asistente,
Simulador y Hub. El campo de programa de UD no se usa para resolver el plan.

| Evidencia de lectura QA-B | Resultado agregado |
|---|---:|
| Planes activos | 1 |
| Convocatorias activas | 1 |
| Filas previas por fichas del mismo plan | 56 |
| Nombres de ficha posibles antes de la correccion | 44 |
| Filas de plan despues de la correccion | 1 |

Si una consulta futura devuelve mas de un plan activo, la Malla conserva la
proteccion existente: no selecciona uno alterno y muestra `Plan en revision`.
La confirmacion institucional de un cambio de plan sigue fuera del modo sombra.

| Prueba | Criterio |
|---|---|
| `PlanVigenteConsultaBloque14Test#consultaDelPlanNoMultiplicaFilasPorFichaDescriptiva` | La ruta de consulta usa `DISTINCT` por plan y no une la ficha descriptiva. |
| `MallaCurricularPlanVigenteBloque14Test#mallaNoEligeUnPlanAlternoCuandoElContextoNoPuedeResolverlo` | La Malla muestra `Plan en revision` sin calcular con un plan alterno. |

## Anexo 14-2.4 complementario - Simulador

El Simulador filtra su tabla desde `TablaCurricularAsistidaBean#construirSemestres`,
que usa `filtrarUnidadesSimulador`: una UD sin oferta no llega a la tabla ni puede
quedar recomendada o preseleccionada. El adeudo sin oferta se conserva unicamente
en UD prioritarias con la indicacion de que falta oferta para el periodo.

| Prueba | Criterio |
|---|---|
| `TablaCurricularAsistidaBloque11BTest#rutaRealDelSimuladorNoPresentaNiRecomiendaPrioritariasSinOferta` | Dos UD prioritarias sin oferta no se convierten en filas del Simulador; una UD ofertada si se presenta. |

## Anexo 14-2.7 - totales verificables de Proyeccion

La Proyeccion conserva solo alternativas construidas desde la evaluacion vigente,
pero su encabezado ya no usa el total persistido del escenario. Ahora calcula UD,
creditos y distribucion por bloque desde las mismas filas que se imprimen en cada
tarjeta. Cuando una alternativa no puede diferenciarse, la nota comun conserva el
aviso de que solo existe una alternativa compatible.

La leyenda de alternativa unica usa el mismo conteo de filas visibles y se presenta
como `Solo hay {k} UD disponibles para esta alternativa; no se pueden formar
alternativas distintas.` Las alternativas se deduplican por el conjunto de UD antes
de llegar a la vista: si reducida, intermedia e intensiva contienen las mismas UD,
se muestra una sola tarjeta con esa nota. Las candidatas deben estar ofertadas y
habilitadas por V2; una UD prioritaria pero bloqueada se conserva para orientacion,
no como propuesta de carga.

El ajuste `bcb1318f` no redujo la cobertura. Antes, la prueba de alternativa unica
afirmaba el total almacenado aun sin filas que la vista pudiera imprimir. Ahora crea
las dos filas que representan los dos identificadores del escenario y verifica la
leyenda exacta; la prueba de totales crea deliberadamente un escenario persistido
con `2/16` y una sola fila visible de `1/8`, por lo que falla si el encabezado vuelve
a leer los totales persistidos en vez de las filas.

| Prueba | Criterio |
|---|---|
| `TablaCurricularAsistidaBloque11BTest#proyeccionCalculaTotalesConLasFilasQueRealmenteMuestra` | Un escenario almacenado con 2 UD y 16 creditos, del que solo se muestra una fila de 8 creditos, presenta 1 UD y 8 creditos. |
| `AsistenteCurricularV2ResultadoAdapterTest#d05ExplicaAlternativaUnicaYMantieneAporteDistintoDeConsideracion` | Dos filas visibles producen la leyenda exacta de alternativa unica; aporte y consideracion siguen siendo distintos. |
| `AsistenteInscripcionPrioridadesTest#proyeccionNoConvierteUnaPrioridadBloqueadaEnAlternativa` | Una UD ofertada pero bloqueada no integra una alternativa solo por ser prioritaria. |

## Anexo 14-2.5 - advertencia unica de prioridad omitida

La advertencia por UD prioritaria omitida se agregaba una vez por cada fila en dos
adaptadores del Simulador. Ahora cada adaptador agrupa las claves omitidas y agrega
un solo aviso informativo; no modifica la validez de la selección ni transforma la
advertencia en un motivo de bloqueo.

| Prueba | Criterio |
|---|---|
| `SimuladorCurricularV2ServiceTest#f14B25UnaSolaAdvertenciaAgrupaPrioritariasOmitidas` | Dos UD prioritarias omitidas generan una sola advertencia que contiene ambas claves. |
