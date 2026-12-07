# Resultado Bloque 10-A - Historial académico y Mapa curricular

**Fecha:** 2026-12-02
**Alcance:** observaciones 10-A.1 a 10-A.8 de `Codex_INSTRUCCIONES_bloque10_matriz_observaciones.md`.
**Modalidad:** ajuste de presentación; no modifica reglas curriculares, Inscripción ni atributos `data-v2-*`. No se desplegó.

## Observaciones atendidas

| Observación | Texto o comportamiento anterior | Archivo | Resultado aplicado | Prueba | Estado |
|---|---|---|---|---|---|
| 10-A.1 | Descripción histórica extensa, etiqueta en mayúsculas y nota de orientación anterior | `ConstanciasBean.java`, `constancias.xhtml`, `constanciasAdmin.xhtml` | Se muestran los tres textos aprobados: descripción breve, **Consultar evidencia académica** y la nota que enlaza en negritas y subrayado al Asistente. | `ConstanciasBeanBloque10Test#conservaLosTextosAprobadosParaLaCabeceraHistorial` | Conforme en código |
| 10-A.2 | Los botones de Mapa y Asistente podían truncarse | `constancias.xhtml`, `constanciasAdmin.xhtml` | Botones con ancho máximo, ajuste de línea y altura mínima; en móvil se apilan a ancho completo. | Revisión de estilos en compilación; validación Playwright pendiente de despliegue. | Conforme en código; pendiente evidencia visual |
| 10-A.3 | `Estatus: Estudiante Licenciatura activo`; buscador genérico; `Matricula` y `Fecha de Consulta` | `ConstanciasBean.java`, `ExpedienteAlumnoBean.java`, ambas vistas de historial | `Estatus académico: Activo`; el nivel permanece independiente. Placeholder: `Buscar por clave o nombre de unidad didáctica`. Se corrigieron `Matrícula` y `Fecha de consulta`. | `ConstanciasBeanBloque10Test#extraeSoloElEstatusAcademicoSinRepetirElNivel` | Conforme |
| 10-A.4 | `Créditos UDs ...` | `MallaCurricularAlumnoBean.java`, `tablaCurricularAsistida.xhtml` | Barra: `Créditos de UD obligatorias` y `Créditos de UD optativas`; texto plural `UDs` eliminado de las vistas de Mapa y Asistente. | `rg -i '\\bUDs\\b'` sobre las rutas de ambas vistas: 0 coincidencias visibles. | Conforme |
| 10-A.5 | Subtítulos del panel en mayúsculas por CSS | `mallaCurricularAlumno.xhtml` | Etiquetas en formato de oración: Estado, Tipo de unidad didáctica, Situación académica, Recomendación e Impacto en tu avance. | Revisión de plantilla y CSS (`text-transform: none`). | Conforme en código |
| 10-A.6 | `Aprobada` en leyenda, detalle, lista y ayuda de icono | `MallaCurricularAlumnoBean.java`, `MallaDiagramaNodoDTO.java` | `Acreditada` en todos los textos visibles; el estado interno sigue siendo `Aprobada`. | `MallaCurricularAlumnoBeanV2Test#presentaAcreditadaEnLugarDeAprobadaSinCambiarElEstadoInterno` | Conforme |
| 10-A.7 | Controles de semestre y bloque sin descripción accesible | `mallaCurricularAlumno.xhtml` | Se agregaron `role`, foco por teclado, `title` y `aria-label` a los controles conservados. | Revisión de plantilla. | Conforme en código |
| 10-A.8 | Explicaciones genéricas para recursamiento y no acreditada | `MallaCurricularAlumnoBean.java` | Textos aprobados para situación y recomendación, sin RN, numerales ni códigos. | `MallaCurricularAlumnoBeanV2Test#presentaTextosAprobadosParaRecursamientoYNoAcreditada` | Conforme |

## Estatus académico y buscador

La fuente construye el campo original como `rol + nivel + activo/inactivo` en `HistorialAcademicoRepo`. La consulta vigente produce `Activo` o `Inactivo`; el extractor conserva cualquier estatus posterior que la fuente entregue, por ejemplo `Baja temporal`, sin repetir rol ni nivel. `Nivel` continúa mostrado en su campo propio.

El buscador global aplica `filter()` sobre todas las columnas definidas por `columnasHistorial.xhtml`; cada columna usa `filterBy`, por lo que filtra tanto la clave como el nombre de la unidad didáctica.

## Controles de la Malla

| Control | Acción | Accesibilidad |
|---|---|---|
| Chevron horizontal del encabezado S1-S8 (`malla-toggle`) | Contrae o amplía horizontalmente la columna del semestre. | `Contraer o ampliar semestre` |
| Chevron vertical del encabezado S1-S8 (`malla-toggle-v[data-semestre]`) | Contrae o amplía verticalmente los bloques del semestre. | `Contraer o ampliar semestre` |
| Chevron del bloque B1/B2 (`malla-toggle-v[data-bloque]`) | Contrae o amplía exclusivamente el bloque correspondiente. | `Contraer o ampliar bloque` |
| Indicador de detalle de una tarjeta (`malla-ver-mas`) | Abre y lleva el foco al panel contextual; no es la misma interacción que sólo seleccionar la tarjeta. | `Ver panel de detalle contextual` |

## Pruebas ejecutadas

| Módulo | Comando | Resultado |
|---|---|---|
| gestorWeb, pruebas específicas | `mvn -f codigoFuente/gestorWeb/pom.xml -Dtest=ConstanciasBeanBloque10Test,MallaCurricularAlumnoBeanV2Test test` | 14 pruebas, 0 fallas, 0 errores |
| gestorWeb, regresión completa | `mvn -f codigoFuente/gestorWeb/pom.xml test` | 58 pruebas, 0 fallas, 0 errores |
| basegestor, regresión completa | `mvn -f codigoFuente/basegestor/pom.xml test` | 853 pruebas, 0 fallas, 0 errores |

## Pendiente de validación visual

La validación Playwright requiere una instancia desplegada y una sesión de prueba autorizada. No se desplegó por esta entrega. Después de compilar y desplegar, debe ejecutarse `documentacion/validacion_runtime/ejecutar_bloque8_playwright.js` a 1366 px, 1920 px e iPhone 13, verificando que los dos botones no tengan recorte (`scrollWidth <= clientWidth`).
