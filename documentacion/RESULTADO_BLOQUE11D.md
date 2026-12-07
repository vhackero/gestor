# Resultado Bloque 11-D

Fecha: 2026-12-04

## Alcance implementado

La vista de gestor conserva el mismo resultado curricular y cambia exclusivamente su narrativa a tercera persona. La perspectiva de estudiante mantiene los textos dirigidos a la persona que consulta su propio expediente.

| Área | Texto estudiante | Texto gestor | Prueba | Estado |
|---|---|---|---|---|
| Situación regular | `Tu situación académica es regular.` | `Situación académica regular del estudiante.` | `perfilGestorUsaNarrativaEnTerceraPersonaSinCambiarLaDelEstudiante` | Conforme |
| Situación irregular | `Tu situación académica es irregular.` | `Situación académica irregular del estudiante.` | Mismo caso; `getTextoAlertaSituacionAcademica` | Conforme |
| Alerta y pendientes | `Tienes N...` | `El estudiante tiene N...` | Mismo caso | Conforme |
| Trayectoria | `desde tu ingreso` | `desde el ingreso del estudiante` | `getResumenTrayectoriaPermanencia` | Conforme |
| Factores y continuidad | Segunda persona | Narrativa de seguimiento del estudiante | `getFactoresAtencionRiesgoVisibles` / `getAspectosContinuidadRiesgoVisibles` | Conforme |
| Expectativa | `Consulta qué cambiaría... tus UD` | `Permite revisar... del estudiante` | `perfilGestorUsaNarrativaEnTerceraPersonaSinCambiarLaDelEstudiante` | Conforme |
| Proyección mínima/intermedia/intensiva | `en tu caso` / `tu límite` | `al caso del estudiante` / `límite del estudiante` | Mismo caso | Conforme |
| Proyección, base y aporte | `tu situación` / `tu plan` | `situación del estudiante` / `plan del estudiante` | Mismo caso | Conforme |
| Simulador | `tus UD` / `tu inscripción` | `UD del estudiante` / `inscripción del estudiante` | Mismo caso | Conforme |
| Acción sugerida | Imperativo dirigido al estudiante | Forma impersonal de seguimiento | `adaptarAccionSugeridaGestor` | Conforme |

## Regla de perspectiva

`vistaGestor` se activa cuando el personal consulta un expediente objetivo mediante `TrayectoriaAcademicaContextoBean.configurarConsultaGestor(PersonaDTO)`. La sesión del estudiante usa `configurarAlumnoSesion(...)` y conserva `vistaGestor = false`.

| Caso | Perfil |
|---|---|
| Estudiante consulta su propio expediente | `ESTUDIANTE` |
| Gestor consulta un expediente | `GESTOR` |
| Administrador consulta un expediente | `GESTOR` |

Evidencia: `TrayectoriaAcademicaContextoBeanBloque11DTest`.

## Otros ajustes

- Se fijó `locale="es_MX"` para los porcentajes visibles del Asistente, evitando que el separador decimal dependa del locale de la JVM.
- Los controles de proyección muestran `Revisar esta carga` al gestor; el botón del estudiante permanece como `Probar esta carga`.
- La acción y el resultado académico no se recalculan en la vista: solo cambia la redacción de presentación.

## Archivos modificados

- `codigoFuente/gestorWeb/src/main/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/TablaCurricularAsistidaBean.java`
- `codigoFuente/gestorWeb/WebContent/views/private/gestionAprendizaje/alumnoView/tablaCurricularAsistida.xhtml`
- `codigoFuente/gestorWeb/src/test/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/alumnoview/TablaCurricularAsistidaBloque11BTest.java`
- `codigoFuente/gestorWeb/src/test/java/mx/gob/sedesol/gestorweb/beans/gestionaprendizaje/TrayectoriaAcademicaContextoBeanBloque11DTest.java`

## Validación pendiente de despliegue

La validación visual requiere desplegar el WAR y revisar, con cuenta de gestor, Situación académica, Proyección, Simulador, Expectativa, UD prioritarias, Mapa e Historial para un expediente regular y otro irregular. No se realizó despliegue en este bloque.
