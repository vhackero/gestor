# Resultado Bloque 11-G

Fecha: 2026-12-06  
Base de codigo: `306e90ec` antes de esta entrega.  
Alcance: modo sombra; sin escrituras ni datos personales en pruebas o diagnostico.

## Diagnostico de seriacion del plan 6

Consulta de solo lectura aplicada:

```sql
SELECT f.id_programa, f.cve_programa, f.nombre_tentativo,
       f.id_programa_antecedente,
       a.cve_programa AS antecedente_clave,
       a.nombre_tentativo AS antecedente_nombre
FROM tbl_ficha_descriptiva_programa f
LEFT JOIN tbl_ficha_descriptiva_programa a
       ON a.id_programa = f.id_programa_antecedente
WHERE f.id_plan = 6
  AND f.cve_programa IN ('GISTIT01', 'GISTIT02', 'GISTIT03', 'GGSP')
ORDER BY f.cve_programa;
```

| id_programa | Clave | Nombre | id_programa_antecedente | Antecedente resuelto |
|---:|---|---|---:|---|
| 479 | GGSP | Gestion de sistemas de produccion | - | - |
| 551 | GISTIT01 | Seminario de titulacion 01 | - | - |
| 572 | GISTIT02 | Seminario de titulacion 02 | - | - |
| 574 | GISTIT03 | Seminario de titulacion 03 | 572 | GISTIT02 - Seminario de titulacion 02 |

La fuente local no registra la relacion directa `GISTIT02 -> GISTIT01`; por ello no es valido inventarla en la pantalla. La correccion usa exclusivamente `id_programa_antecedente` de la UD seleccionada. Mientras la relacion no este cargada, GISTIT02 se presenta como "Por cursar" sin seriacion pendiente; GISTIT03 muestra GISTIT02 cuando este no esta acreditado. El estado individual del expediente de referencia no se incluyo porque no fue proporcionado ni es necesario para la correccion funcional.

## Cambios aplicados

| Observacion | Archivo | Cambio | Prueba |
|---|---|---|---|
| Antecedente invertido o texto duplicado | `MallaCurricularAlumnoBean.java` | El panel resuelve solo el antecedente directo de la ficha seleccionada, con clave y nombre. Si la relacion o su identidad no se resuelve, usa la recomendacion generica. | `VistaGestorBloque11DBisTest#panelMapaUsaSoloAntecedenteDirectoYNoDuplicaTextoGenerico` |
| Impacto de UD por cursar | `MallaCurricularAlumnoBean.java` | El mensaje de pendientes se limita a No acreditada, Recursando y Baja. Por cursar usa el impacto de avance previsto. | `TablaCurricularAsistidaBloque11ATest#panelDeMallaNoExponeCodigosYMuestraAntecedenteConClaveYNombre` |
| Buscador cortado | `constancias.xhtml`, `constanciasAdmin.xhtml` | Selector PrimeFaces con especificidad `.ui-datatable .ui-inputfield`, ancho de 22rem en escritorio y ancho completo en movil. | `VistaGestorBloque11DBisTest#plantillasCorrigenEtiquetasNavegacionYFiltroHistorial`; validacion Playwright actualizada |
| Etiquetas en mayusculas | `HubTrayectoriaEstudiante.xhtml` | Se retira `text-transform: uppercase` de las etiquetas de la tarjeta. | `VistaGestorBloque11DBisTest#plantillasCorrigenEtiquetasNavegacionYFiltroHistorial` |
| Retorno al expediente | Historial, Mapa y Asistente | Se agrega `Volver a situacion del estudiante` solo en perspectiva gestor. Usa `ExpedienteAlumnoBean#navegaHubTrayectoriaEstudiante`, que conserva el contexto del estudiante objetivo. | `VistaGestorBloque11DBisTest#plantillasCorrigenEtiquetasNavegacionYFiltroHistorial` |

Las etiquetas visibles de historial ya estaban en formato de oracion: `Fecha de consulta`. No se localizaron las formas `Programa Educativo` ni `No Presentadas` en las plantillas de historial afectadas.

## Validacion

| Comando | Resultado |
|---|---|
| `cd codigoFuente/gestorWeb && mvn -q -Dtest=VistaGestorBloque11DBisTest,TablaCurricularAsistidaBloque11ATest test` | 10 pruebas, 0 fallas, 0 errores |
| `cd codigoFuente/gestorWeb && mvn -q test` | 112 casos reportados, 0 fallas, 0 errores; Maven finaliza correctamente. Mantiene advertencias heredadas TestNG/JUnit de descubrimiento. |
| `cd codigoFuente/basegestor && mvn -q test` | 860 casos XML sin fallas ni errores. La salida mantiene advertencias heredadas de adaptacion TestNG/JUnit. |

La comprobacion Playwright ahora falla si el filtro global del historial mide menos de 22rem en escritorio o tiene desbordamiento. La validacion visual en navegador y con rol gestor queda pendiente de recompilar y desplegar el WAR; esta entrega no despliega.
