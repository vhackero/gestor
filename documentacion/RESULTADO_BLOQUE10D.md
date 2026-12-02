# Resultado Bloque 10-D

Fecha: 2026-12-02
Alcance: ajustes de texto y presentación para Expectativa de logro y Proyección de carga académica.
Modo: sombra; sin despliegue ni cambios en Inscripción.

## Observaciones atendidas

| Observación | Texto anterior | Ubicación | Texto o comportamiento nuevo | Prueba | Estado |
|---|---|---|---|---|---|
| 10-D.0 | Invitaba a seleccionar solo optativas cuando faltaba oferta de una antecedente | `TablaCurricularAsistidaBean.java:1769` | Permite inscribir otras UD que no dependan de la antecedente sin sugerir una categoría específica | `TablaCurricularAsistidaBloque10DTest#vistaConservaTextosYTablaSinPuntosFinales` | Conforme |
| 10-D.1 | "Base de esta proyección: tu situación registrada" | `TablaCurricularAsistidaBean.java:914` | Identifica situación registrada o escenario elegido, confirma que la oferta es de referencia y que no reserva cupo | `TablaCurricularAsistidaBloque10DTest#proyeccionConservaTextosLiteralesAprobados` | Conforme |
| 10-D.2 | Consideración genérica de la carga intensiva | `TablaCurricularAsistidaBean.java:1026`; `tablaCurricularAsistida.xhtml:2492` | "Implica mayor carga de trabajo simultáneo; considera el límite aplicable a tu trayectoria." | `TablaCurricularAsistidaBloque10DTest#proyeccionConservaTextosLiteralesAprobados` | Conforme |
| 10-D.3 | Nota con prefijo "Para todas las alternativas" | `tablaCurricularAsistida.xhtml:2502` | Nota literal sobre 4 o más UD reprobadas y el significado de recuperar | `TablaCurricularAsistidaBloque10DTest#vistaConservaTextosYTablaSinPuntosFinales` | Conforme |
| 10-D.4 | Etiqueta fija "UD reprobadas pendientes" | `TablaCurricularAsistidaBean.java:936`; `tablaCurricularAsistida.xhtml:2422,2443` | Concordancia: "1 UD reprobada pendiente" o "N UD reprobadas pendientes" | `TablaCurricularAsistidaBloque10DTest#expectativaUsaConcordanciaYSituacionHipoteticaSinCodigos` | Conforme |
| 10-D.5 | Recomendación técnica o genérica | `TablaCurricularAsistidaBean.java:942`; `tablaCurricularAsistida.xhtml:2429,2450,2459` | Situación hipotética regular o irregular visible, con cantidad de UD reprobadas vigente | `TablaCurricularAsistidaBloque10DTest#expectativaUsaConcordanciaYSituacionHipoteticaSinCodigos` | Conforme |
| 10-D.6 | Restricción genérica sin detalle | `EscenarioProyeccionDTO.java`; `AsistenteInscripcionServiceImpl.java:1452`; `TablaCurricularAsistidaBean.java:954` | Conserva los motivos ya calculados y los traduce a lenguaje de negocio; agrega enlace al mapa curricular solo si hay restricciones | `TablaCurricularAsistidaBloque10DTest#expectativaUsaConcordanciaYSituacionHipoteticaSinCodigos` | Conforme |
| 10-D.7 | "Las UD en curso indicadas se suponen acreditadas..." | `AsistenteInscripcionServiceImpl.java:1407` | "En este supuesto se consideran acreditadas las UD en curso indicadas; el resto conserva su estado registrado." | `TablaCurricularAsistidaBloque10DTest#vistaConservaTextosYTablaSinPuntosFinales` | Conforme |
| 10-D.8 | "Cumplir requisitos evaluados..." | `tablaCurricularAsistida.xhtml:2454` | Texto literal aprobado sobre oferta y carga autorizada | `TablaCurricularAsistidaBloque10DTest#vistaConservaTextosYTablaSinPuntosFinales` | Conforme |
| 10-D.9 | Celdas de tabla con punto final | `TablaCurricularAsistidaBean.java:1033` | Frases cortas sin punto final, incluido "Sin efecto en seriación" | `AsistenteCurricularV2ResultadoAdapterTest#expectativaExplicaElEfectoDeLaSeriacionPorUnidad` | Conforme |

## Catálogo de restricciones visibles en Expectativa

| Código evaluado | Texto visible |
|---|---|
| `REPROBACION_ACUMULADA` | reprobación acumulada |
| `SERIACION_DIRECTA`, `SERIACION_INDIRECTA`, `PRESELECCION_CONDICIONADA_INTERBLOQUE` | seriación directa |
| `LIMITE_INTENTOS`, `LIMITE_SUPERADO_HISTORIAL_PREVIO` | límite de oportunidades |
| `SIN_OFERTA` | UD sin oferta |
| `REZAGO_SEVERO`, `REZAGO_SEVERO_SOLO_REGULARIZACION` | 4 o más UD reprobadas |
| `OPTATIVA_*` | selección de optativas |
| `PENDIENTE_NO_CURSADA`, `RUTA_REGULARIZACION_NUNCA_INSCRITA` | UD pendiente de cursar |
| `BAJA_PARCIAL`, `BAJA_TEMPORAL` | baja autorizada / baja temporal |
| `INACTIVIDAD` | periodos sin reinscripción |
| Motivos de medida administrativa | medida administrativa vigente o por confirmar |
| Motivos de dato incompleto, NP, extraordinario, conciliación u oportunidad en revisión | información curricular pendiente de revisión |
| Cualquier código no listado | restricción curricular |

No se muestran códigos técnicos al estudiante. Las etiquetas se forman a partir de los motivos del resultado ya evaluado; el bean no recalcula reglas.

## Validación automatizada

| Módulo | Comando | Resultado |
|---|---|---|
| basegestor | `mvn -f codigoFuente/basegestor/pom.xml -q test` | 854 pruebas, 0 fallas, 0 errores, 0 omitidas |
| gestorWeb | `mvn -f codigoFuente/gestorWeb/pom.xml -q test` | 71 pruebas, 0 fallas, 0 errores, 0 omitidas |

No se generó ni desplegó un WAR. La validación visual de las dos pantallas queda pendiente de despliegue por el usuario.
