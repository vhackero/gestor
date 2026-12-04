# Resultado Bloque 11-D bis

Fecha: 2026-12-04
Alcance: completar la narrativa de la vista de gestor académico sin alterar decisiones curriculares ni datos del Motor Curricular V2.
Modo: sombra; sin despliegue ni escrituras de datos.

## Resultado

Se completaron los literales pendientes de la matriz de gestor, el panel del Mapa curricular dinámico, el Historial académico y la presentación de UD prioritarias. La perspectiva solo modifica el texto: no cambia reglas, oferta, elegibilidad, decisiones, ni indicadores.

| Observación | Texto anterior / comportamiento | Archivo | Texto final / resultado | Prueba | Estado |
|---|---|---|---|---|---|
| Situación regular | `El estudiante puede dar continuidad...` | `TablaCurricularAsistidaBean#getTextoAlertaSituacionAcademica` | `El estudiante mantiene una situación académica regular y puede dar continuidad a su trayectoria conforme a las unidades didácticas disponibles.` | `VistaGestorBloque11DBisTest#presentaLiteralesAprobadosParaSituacionProyeccionYResumenGestor` | Conforme |
| Situación irregular | Encabezado independiente y texto parcial | `TablaCurricularAsistidaBean#getTextoAlertaSituacionAcademica` | `El estudiante tiene {n} unidad(es) didáctica(s) pendiente(s) de regularizar. Las acciones disponibles para el siguiente periodo se consultan en UD prioritarias.` | Prueba de bean y regresión | Conforme |
| Factores y continuidad | Conversión genérica de segunda persona | `TablaCurricularAsistidaBean#getFactoresAtencionRiesgo`, `#getAspectosContinuidadRiesgo` | Variantes explícitas en tercera persona para regularidad, seriación, baja e irregularidad | `VistaGestorBloque11DBisTest#presentaLiteralesAprobadosParaSituacionProyeccionYResumenGestor` | Conforme |
| Proyección | Literales directamente en la plantilla | `TablaCurricularAsistidaBean#getSubtituloProyeccion`, `#getNotaComunProyeccion` y `tablaCurricularAsistida.xhtml` | Texto literal centralizado por perspectiva | `VistaGestorBloque11DBisTest#presentaLiteralesAprobadosParaSituacionProyeccionYResumenGestor` | Conforme |
| Asistente virtual | Resumen regular en segunda persona | `TablaCurricularAsistidaBean#getContenidoResumenDiagnosticoAsistenteVirtual` | Resumen literal de gestor en tercera persona | `VistaGestorBloque11DBisTest#presentaLiteralesAprobadosParaSituacionProyeccionYResumenGestor` | Conforme |
| UD prioritarias | Sustituciones en segunda persona | `TablaCurricularAsistidaBean#getMensajeSustitucionesOptativasAdicionalesPrioritarias` | Historial y ausencia de sustitución en tercera persona | `VistaGestorBloque11DBisTest#conservaEstudianteYUsaTerceraPersonaEnSustitucionesGestor` | Conforme |
| Mapa del gestor | Por cursar y acciones conservaban redacción de estudiante; botón podía desbordar | `MallaCurricularAlumnoBean`, `mallaCurricularAlumno.xhtml` | Cinco estados en tercera persona; cierre inicia con `Se consulta...`; botón permite salto de línea | `VistaGestorBloque11DBisTest#panelMapaGestorCubreEstadosYNoConservaSegundaPersona` | Conforme en código |
| Historial gestor | Promedio dependía del locale de la JVM | `constancias.xhtml`, `constanciasAdmin.xhtml` | `f:convertNumber` fija `locale="es_MX"`; 82.69 conserva punto con JVM `es_ES` | `VistaGestorBloque11DBisTest#historialFijaPuntoDecimalYConservaCabeceraGestor` | Conforme |
| Acceso a Estudiantes | Protección previa sin prueba específica de perfiles | `ExpedienteAcademicoBean#puedeConsultarEstudiantes`, `ExpedienteAlumnoBuscar.xhtml` | Gestor sin permiso; administrador con `ADMIN`; el bean protege los métodos de URL/acción | `VistaGestorBloque11DBisTest#accesoAEstudiantesExigePerfilAdministradorEnMenuYRutaServidor` | Conforme |

## Variantes por perspectiva

| Método o clave | Estudiante | Gestor |
|---|---|---|
| Alerta regular | `Continúa con tu trayectoria conforme a las UD disponibles.` | `El estudiante mantiene una situación académica regular y puede dar continuidad a su trayectoria conforme a las unidades didácticas disponibles.` |
| Alerta irregular, 1 | `Tienes 1 unidad didáctica pendiente de regularizar...` | `El estudiante tiene 1 unidad didáctica pendiente de regularizar. Las acciones disponibles para el siguiente periodo se consultan en UD prioritarias.` |
| Alerta irregular, 2 o más | `Tienes {n} unidades didácticas pendientes de regularizar...` | `El estudiante tiene {n} unidades didácticas pendientes de regularizar. Las acciones disponibles para el siguiente periodo se consultan en UD prioritarias.` |
| Resumen de factores, regular | `Presentas {n} unidades didácticas disponibles...` | `El estudiante cuenta con {n} unidad(es) didáctica(s) disponible(s) para registro en el próximo periodo de reinscripción {periodo}.` |
| Factor regular | `Tu situación académica es regular y te permite...` | `Si el estudiante mantiene su condición regular tendrá la oportunidad de inscribir la totalidad de unidades didácticas correspondientes a su semestre en el periodo de inscripción activo.` |
| Continuidad regular | `Acreditar... te permitirá...` y `Concluir... tu carga...` | `Acreditar las unidades didácticas registradas en este periodo le permitirá mantener su trayectoria académica sin restricciones para los siguientes años académicos.` / `Concluir satisfactoriamente su carga del periodo activo asegura el cumplimiento en tiempo y forma de los créditos acumulados de su Programa Educativo.` |
| Factor de seriación | `Debes integrar... tu reinscripción...` | `El estudiante debe integrar como máxima prioridad en su reinscripción...` |
| Continuidad de seriación | `Mientras no acredites...` / `podrás inscribir...` | `Mientras el estudiante no acredite...` / `el estudiante podrá inscribir...` |
| Factor de baja | `Al reincorporarte... tu avance...` | `Al reincorporarse... el avance académico del estudiante.` |
| Continuidad de baja | `Reincorporarte...` / `Te recomendamos...` | `La reincorporación continua del estudiante...` / `Se recomienda planificar la carga académica del estudiante...` |
| Factor y continuidad irregular | `puedes registrar...` / `puedes registrar...` | `el estudiante puede registrar...` / `el estudiante puede registrar...` |
| Título continuidad | `Aspectos clave para la continuidad de tu trayectoria` | `Aspectos clave para la continuidad de su trayectoria` |
| Resumen del Asistente virtual, regular | `Conservas una situación académica regular...` | `El estudiante conserva una situación académica regular sin unidades didácticas pendientes. El objetivo es orientar la selección de la carga del siguiente periodo para dar continuidad a su trayectoria académica.` |
| Proyección, subtítulo | `Compara propuestas académicas construidas con las decisiones curriculares vigentes.` | `Esta vista funciona para comparar las propuestas de carga académica que tiene el estudiante de acuerdo con su trayectoria.` |
| Proyección, reducida/intermedia/intensiva | `Mínima aplicable en tu caso` / `Entre el mínimo y tu límite` / `Máxima aplicable en tu caso` | `Mínima aplicable al caso del estudiante` / `Entre el mínimo y el límite del estudiante` / `Máxima aplicable al caso del estudiante` |
| Proyección, nota común | `En todas las propuestas, si tienes...` | `En todas las propuestas, si el estudiante tiene 4 o más UD reprobadas vigentes, su carga se limitará a regularización. Cuando se mencione recuperar, corresponde a una UD pendiente por baja autorizada y no a una reprobación.` |
| Simulador, acción sugerida | `Inclúyela`, `Revisa`, `Consulta`, `Acredita` | `Se sugiere incluirla`, `Se revisa`, `Se consulta`, `El estudiante debe acreditar` |
| UD prioritarias, sin sustitución | `No has registrado unidades didácticas optativas adicionales con sustitución.` | `No ha registrado unidades didácticas optativas adicionales con sustitución.` |
| UD prioritarias, sustitución existente | `Tus sustituciones ... se consultan en tu historial...` | `Las sustituciones ... se consultan en el historial del estudiante...` |
| Mapa, acreditada | `Unidad didáctica concluida y acreditada en tu historial académico.` | `Unidad didáctica concluida y acreditada en el historial académico del estudiante.` |
| Mapa, recursando | `...cambiar tu situación académica.` | `...cambie la situación académica del estudiante.` |
| Mapa, no acreditada | `Inscríbela en cuanto tenga oferta...` | `Se recomienda que el estudiante la inscriba en cuanto tenga oferta...` |
| Mapa, por cursar sin seriación | `Continúa revisando... tu trayectoria académica.` | `Revisar a detalle cada unidad didáctica permite conocer su impacto en la trayectoria académica del estudiante.` |
| Mapa, por cursar con antecedente | `Acredita la unidad didáctica antecedente {clave} – {nombre}...` | `El estudiante debe acreditar la unidad didáctica antecedente {clave} – {nombre}...` |
| Mapa, cierre de panel | `Consulta ... impacto en tu trayectoria.` | `Se consulta el detalle contextual de cada unidad didáctica para identificar su situación académica, la recomendación asociada y su impacto en la trayectoria del estudiante.` |
| Historial, descripción | `Aquí puedes consultar...` | `Aquí se consulta el registro histórico de las unidades didácticas cursadas por el estudiante, así como sus calificaciones y créditos obtenidos.` |
| Historial, transición | `Para conocer cómo estos resultados influyen...` | `Para analizar cómo este historial impacta el próximo proceso de inscripción del estudiante, ingresa al Asistente de inscripción y orientación educativa.` |

## Pruebas y regresión

| Módulo | Comando | Resultado |
|---|---|---|
| Prueba dirigida | `mvn -q -Dtest=VistaGestorBloque11DBisTest test` en `codigoFuente/gestorWeb` | 5 pruebas, 0 fallas, 0 errores |
| gestorWeb | `mvn -q test` | 92 pruebas, 0 fallas, 0 errores, 0 omitidas |
| basegestor | `mvn -q test` | 860 pruebas, 0 fallas, 0 errores, 0 omitidas |

## Archivos modificados

- `codigoFuente/gestorWeb/src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/TablaCurricularAsistidaBean.java`
- `codigoFuente/gestorWeb/src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/MallaCurricularAlumnoBean.java`
- `codigoFuente/gestorWeb/WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml`
- `codigoFuente/gestorWeb/WebContent/views/private/gestionAprendizaje/alumnoView/mallaCurricularAlumno.xhtml`
- `codigoFuente/gestorWeb/WebContent/views/private/gestionAprendizaje/alumnoView/constancias.xhtml`
- `codigoFuente/gestorWeb/WebContent/views/private/gestionAprendizaje/alumnoView/constanciasAdmin.xhtml`
- `codigoFuente/gestorWeb/src/test/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/VistaGestorBloque11DBisTest.java`
- Pruebas actualizadas de los bloques 10-D y 11-B.

## Pendiente de validación visual

No se desplegó el WAR. Después de compilar y desplegar, corresponde validar con un gestor académico los cinco estados del panel del Mapa, el salto de línea del botón en escritorio y móvil, las cinco pestañas con expediente regular e irregular y las cabeceras del Historial académico.
