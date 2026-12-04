# Resultado Bloque 11-F

Fecha: 2026-12-04

## Alcance

Correcciones derivadas de la validación visual del Bloque 11. No se alteraron decisiones curriculares ni la evaluación del Motor V2.

| Observación | Texto anterior o causa | Archivo | Cambio aplicado | Prueba | Estado |
|---|---|---|---|---|---|
| Programa duplicado | El repositorio concatenaba `nivel + en + plan`; algunos niveles ya terminaban en `en` y un plan podía comenzar con esa preposición. | `basegestor/.../HistorialAcademicoRepo.java` | Se elimina el `en` final antes de armar el programa. | `Bloque11FHistorialYGestorTest#historialNormalizaProgramaNivelYEstatusSinInterpretarLaCadenaCompuesta` | Conforme |
| Nivel visible | Se reutilizaba todo el catálogo de nivel, incluso `Licenciatura en Ingeniería en`. | `basegestor/.../HistorialAcademicoRepo.java` | Se obtiene el grado antes de la especialidad: `Licenciatura`. | Misma prueba | Conforme |
| Estatus académico | Se extraía desde una cadena compuesta por rol, nivel y estatus, generando textos como `En ingeniería en activo`. | `basegestor/.../HistorialAcademicoRepo.java`, `gestorWeb/.../ConstanciasBean.java` | La consulta entrega únicamente `Activo` o `Inactivo`; el bean conserva compatibilidad para la cadena histórica. | Misma prueba | Conforme |
| Separador decimal | Historial dependía de `es_MX`; la tarjeta de entrada usaba el locale por omisión. | `constancias.xhtml`, `constanciasAdmin.xhtml`, `HubTrayectoriaEstudiante.xhtml` | Se fija `#0.00` con `en_US`, por lo que se presenta punto decimal y dos posiciones. | `Bloque11FHistorialYGestorTest#historialFijaPuntoDecimalYControlesConAlturaFlexible` | Conforme |
| Promedio diferente | Historial y Malla no usan el mismo conjunto de intentos. | `HistorialAcademicoRepo.java`, `MallaCurricularAlumnoBean.java` | Sin cambio funcional, pendiente de definición institucional. | Diagnóstico siguiente | Pendiente de decisión |
| Botones y buscador cortados | Alturas mínimas insuficientes y campo sin ancho mínimo. | `constancias.xhtml`, `constanciasAdmin.xhtml`, `mallaCurricularAlumno.xhtml`, `HubTrayectoriaEstudiante.xhtml` | Botones con `height:auto`, `min-height`, relleno vertical y sin ocultar desbordamiento; buscador de Historial con mínimo de `22rem` y ancho completo en móvil. | Prueba de plantilla y script Playwright actualizado | Conforme en código |
| Gestor en segunda persona | Notas y acciones se emitían siempre en perspectiva estudiante. | `TablaCurricularAsistidaBean.java`, `tablaCurricularAsistida.xhtml` | Las notas de fichas 1, 5 y 6, la acción del Simulador y controles de Expectativa usan variante gestor. | `Bloque11FHistorialYGestorTest#gestorAdaptaNotasFilasYControlesSinSegundaPersona` | Conforme |
| Ubicación duplicada | El nombre de UD contenía `(S6/B1)` y el resumen agregaba la ubicación otra vez. | `TablaCurricularAsistidaBean.java` | El resumen limpia la ubicación del nombre y la agrega una vez. | `Bloque11FHistorialYGestorTest#resumenTecnicoNoDuplicaLaUbicacionDeLaUnidad` | Conforme |
| Tarjeta de entrada | Etiqueta `Estatus` y promedio con formato no fijado. | `HubTrayectoriaEstudiante.xhtml` | `Estatus académico`, promedio con la misma fuente y formato del Historial; se retiró la columna visible `Ruta` de evidencias. | Prueba de plantilla | Conforme |
| Consulta de estudiantes | Placeholder genérico y duda sobre la restricción de perfil. | `ExpedienteAlumnoBuscar.xhtml` | Placeholder: `Buscar por matrícula, nombre o CURP`. La lista es la ruta necesaria para abrir expedientes y permanece limitada con `hasPermission(null, 'ADMIN')`; el gestor recibe acceso denegado. | `VistaGestorBloque11DBisTest#accesoAEstudiantesExigePerfilAdministradorEnMenuYRutaServidor` | Conforme |

## Valores normalizados de PE2024

Consulta de solo lectura ejecutada en `des_sisi_gestor`, sin datos personales:

```sql
SELECT pl.id_plan, cne.nombre AS nivel_fuente, pl.nombre AS plan,
       CONCAT(TRIM(TRAILING ' en' FROM TRIM(cne.nombre)),
              CASE WHEN LOWER(TRIM(pl.nombre)) LIKE 'en %' THEN ' ' ELSE ' en ' END,
              TRIM(pl.nombre)) AS programa_visible,
       SUBSTRING_INDEX(TRIM(TRAILING ' en' FROM TRIM(cne.nombre)), ' en ', 1) AS nivel_visible
FROM tbl_planes pl
JOIN cat_nivel_ensenanza_programa cne ON cne.id = pl.id_nivel_ensenanza
WHERE pl.id_plan IN (3,4,5,6,7,11)
ORDER BY pl.id_plan;
```

| Plan | Nivel fuente | Programa visible | Nivel visible |
|---:|---|---|---|
| 3 | Licenciatura en | Licenciatura en Contaduría y Finanzas Públicas | Licenciatura |
| 4 | Licenciatura en | Licenciatura en Administración y Gestión Pública | Licenciatura |
| 5 | Licenciatura en | Licenciatura en Enseñanza de la Matemática | Licenciatura |
| 6 | Licenciatura en Ingeniería en | Licenciatura en Ingeniería en Gestión Industrial | Licenciatura |
| 7 | Licenciatura en | Licenciatura en Seguridad Alimentaria | Licenciatura |
| 11 | Licenciatura en | Licenciatura en Derecho | Licenciatura |

## Diagnóstico del promedio

No se cambió el cálculo porque debe definirlo Control Escolar.

| Vista | Fuente y fórmula actual | Incluye | Excluye | Ponderación |
|---|---|---|---|---|
| Historial y Situación del estudiante | `HistorialAcademicoRepo`: `SUM(rgp.calificacion_final) / COUNT(rgp.calificacion_final)` | Participaciones con calificación final no nula y sin baja autorizada de los tipos configurados. Incluye intentos reprobados y recursados. | NP por baja autorizada. No restringe expresamente el promedio a actas cerradas dentro de la subconsulta. | No pondera por créditos. |
| Mapa curricular | `MallaCurricularAlumnoBean#acumularPromedio`: suma las calificaciones finales recibidas por el resumen de malla y divide entre el número de ellas. | Calificaciones finales no nulas distintas de la constante NP (`666`). | NP. El conjunto depende de la fuente de estatus de la Malla y puede diferir del Historial. | No pondera por créditos. |

La diferencia observada de forma visual (86.21 frente a 87.32) es coherente con conjuntos de intentos distintos; no identifica una regla institucional para escoger uno. La conciliación por UD requiere el identificador interno del expediente de referencia y autorización de Control Escolar para fijar la fórmula institucional. No se incluyó ninguna persona en este reporte.

## Verificación responsiva

El script `documentacion/validacion_runtime/ejecutar_bloque8_playwright.js` ahora falla una ejecución si alguno de estos controles cumple `scrollHeight > clientHeight` o `scrollWidth > clientWidth`: acciones de Historial, botón del Mapa y botones de Bitácora/Evidencias. La comprobación se ejecuta para 1366 px y el dispositivo iPhone 13 cuando se disponga del ambiente y cuentas de prueba.

## Pruebas

Pruebas focalizadas ejecutadas en `codigoFuente/gestorWeb`:

```text
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
```

Regresión completa ejecutada el 2026-12-04:

```text
basegestor: Tests run: 860, Failures: 0, Errors: 0, Skipped: 0
gestorWeb:  Tests run: 100, Failures: 0, Errors: 0, Skipped: 0
```

Pendiente únicamente la validación visual indicada por la matriz, después de compilar y desplegar el artefacto en el ambiente autorizado.
