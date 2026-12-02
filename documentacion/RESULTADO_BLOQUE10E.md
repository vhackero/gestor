# Resultado Bloque 10-E: Simulador, validación y asistente virtual

Fecha: 2026-12-02  
Base: `feature/ajustes_adicionales_motor_v2_20261130`  
Alcance: ajustes de presentación y validación en modo sombra. No se modificaron reglas académicas, Inscripción ni datos.

## Cambios y evidencia

| Observación | Texto anterior o comportamiento | Archivo | Resultado aplicado | Prueba | Estado |
|---|---|---|---|---|---|
| 10-E.0 | `SERIACION_INDIRECTA` y el caso interbloque se mostraban como seriación directa; `BAJA_PARCIAL` como baja autorizada | `TablaCurricularAsistidaBean.java` | Catálogo: `seriación indirecta`, `UD condicionada a la antecedente del bloque 1` y `UD pendiente por baja autorizada` | `TablaCurricularAsistidaBloque10ETest#catalogoDistingueSeriacionInterbloqueYBajaParcial` | Conforme |
| 10-E.1 | El simulador mostraba un identificador de periodo no equivalente a la proyección | `TablaCurricularAsistidaBean.java`, `tablaCurricularAsistida.xhtml` | Fuera de periodo operativo usa el mismo periodo objetivo calculado por Expectativa y Proyección; la situación se conserva en minúscula | `TablaCurricularAsistidaBloque10ETest#simuladorMuestraPeriodoProyectadoYUnSoloAvisoFueraDeVentana` | Conforme |
| 10-E.2 | Se mostraba la nota técnica del registro institucional del total del plan | `tablaCurricularAsistida.xhtml` | Se retiró de Situación académica y Simulador; el total institucional permanece | `TablaCurricularAsistidaBloque10ETest#textosDeVistaNoExponenMensajesInternosNiNotaTecnicaDelPlan` | Conforme |
| 10-E.3 | Base genérica del universo hipotético | `TablaCurricularAsistidaBean.java` | `Escenario de simulación con tus UD pendientes de periodos anteriores y la proyección del siguiente periodo.` | `TablaCurricularAsistidaBloque10ETest#simuladorMuestraPeriodoProyectadoYUnSoloAvisoFueraDeVentana` | Conforme |
| 10-E.4 | Dos avisos equivalentes fuera de periodo operativo | `tablaCurricularAsistida.xhtml`, `TablaCurricularAsistidaBean.java` | Un solo aviso azul. Fuera del periodo operativo: `Esta simulación es hipotética y sirve para preparar tu carga. La validación final se habilitará cuando inicie un periodo operativo real de inscripción o reinscripción.` | `TablaCurricularAsistidaBloque10ETest#simuladorMuestraPeriodoProyectadoYUnSoloAvisoFueraDeVentana` | Conforme |
| 10-E.5 | Formas genéricas o sin concordancia en respuestas del asistente virtual | `AsistenteCurricularV2FacadeImpl.java`, `TablaCurricularAsistidaBean.java` | Singular/plural y demostrativos concordantes: `1 unidad didáctica pendiente` / `2 unidades didácticas pendientes`, `esta` / `estas`, `se oferte` / `se oferten` | `AsistenteCurricularV2FacadeTest#respuestasDelAsistenteVirtualMantienenSingularYPluralDeUnidades`; `TablaCurricularAsistidaBloque10ETest#textosDeVistaNoExponenMensajesInternosNiNotaTecnicaDelPlan` | Conforme |
| 10-E.6 | Riesgo de exponer textos técnicos del resultado en la tabla | `tablaCurricularAsistida.xhtml` | La tabla conserva campos de presentación del bean: estatus, prioridad, detalle y acción; el resultado del simulador ya no renderiza `mensajeGeneral` interno | `TablaCurricularAsistidaBloque10ETest#textosDeVistaNoExponenMensajesInternosNiNotaTecnicaDelPlan` | Conforme en código |
| 10-E.7 | Encabezado técnico, impacto no orientado al estudiante, regularización como restricción y claves duplicadas | `TablaCurricularAsistidaBean.java`, `tablaCurricularAsistida.xhtml` | Encabezados por resultado, impacto en lenguaje de estudiante y agrupación por clave. Revisión, falta de oferta y restricción prevalecen sobre regularización; cada grupo muestra claves | `TablaCurricularAsistidaBloque10ETest#resultadoDeSeleccionAgrupaSinDuplicarYNoTrataRegularizacionComoRestriccion`; `TablaCurricularAsistidaBloque10ETest#resultadoValidoYConRestriccionUsanEncabezadosDistintos` | Conforme en código |
| 10-E.8 | El ejecutor de evidencia sólo recorría Malla, Situación, Simulador y panel virtual | `documentacion/validacion_runtime/ejecutar_bloque8_playwright.js`, `valores-esperados-bloque8.json` | Recorre Historial, Malla, Situación académica, UD prioritarias, Expectativa, Proyección, Simulador y Asistente virtual en escritorio e iPhone 13; valida textos nuevos, PII y barrido de términos internos | `node --check documentacion/validacion_runtime/ejecutar_bloque8_playwright.js` | Listo para ejecución en QA |

## Aviso dentro de periodo operativo

Cuando hay un periodo operativo real de inscripción o reinscripción, el único aviso conserva literalmente:

> Periodo activo de inscripción/reinscripción habilitado para validar y confirmar tu selección.

## Resultado de selección

El resultado ya no muestra la frase interna de validaciones complementarias. Según el caso presenta uno de estos encabezados:

- `Tu selección cumple las condiciones evaluadas.`
- `Tu selección tiene restricciones que debes revisar.`
- `Tu selección requiere revisión: falta información para evaluar algunas UD.`

La regularización se informa aparte como `Incluyes UD para regularizar: {claves}.` Las demás categorías muestran claves entre paréntesis. Si un motivo agregado no trae claves, la vista recupera las claves de las UD seleccionadas; si el contexto no permite hacerlo, informa `Clave no disponible` en vez de inventar una clave.

## Diagnóstico pendiente con cuenta QA

La matriz solicita diagnosticar EBID, EHA y EMVC de la captura de QA. No se ejecutó contra esa cuenta porque en este entorno no se proporcionó su alias ni credenciales mediante variables de entorno. El script queda preparado para hacerlo sin persistir credenciales:

```bash
BASE_URL='https://servidor-qa/plataforma' \
CASOS_BLOQUE8='B8-CASO-QA' \
B8_CASO_QA_USUARIO='alias' \
B8_CASO_QA_CONTRASENA='***' \
node documentacion/validacion_runtime/ejecutar_bloque8_playwright.js
```

El resultado indicará por pantalla y dispositivo si falta historial, oferta, ficha o seriación, siempre que los valores esperados del caso se registren en `valores-esperados-bloque8.json`. Las capturas se descartan automáticamente si queda visible un elemento marcado con `data-pii`.

## Verificación ejecutada

| Módulo | Comando | Resultado |
|---|---|---|
| gestorWeb, focal | `mvn -q -Dtest=TablaCurricularAsistidaBloque10ETest test` | 5 pruebas, 0 fallas, 0 errores |
| basegestor, focal | `mvn -q -Dtest=AsistenteCurricularV2FacadeTest test` | 2 pruebas, 0 fallas, 0 errores |
| basegestor, completa | `mvn -q test` | 855 pruebas, 0 fallas, 0 errores |
| gestorWeb, completa | `mvn -q test` | 76 pruebas, 0 fallas, 0 errores |
| Script runtime | `node --check documentacion/validacion_runtime/ejecutar_bloque8_playwright.js` | Sintaxis válida |
| Integridad de cambios | `git diff --check` | Sin errores de espacio |

Pendiente antes del cierre visual: recompilar y desplegar el artefacto por el usuario, y ejecutar la corrida Playwright con una cuenta QA autorizada. No se realizó despliegue en esta entrega.
