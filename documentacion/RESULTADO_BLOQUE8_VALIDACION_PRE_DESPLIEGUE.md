# Resultado Bloque 8: herramienta de validación previa al despliegue

Fecha: 2026-11-30. Alcance: modo sombra; no se escriben inscripciones, bajas, oferta, grupos ni calificaciones.

## Instrumentación verificable

| Consumidor | Instrumentación añadida | Datos personales |
|---|---|---|
| Malla curricular | Contenedor de evaluación y cada nodo UD exponen `data-v2-*`: clave, decisión, motivo, oportunidades consumidas/en curso/disponibles, recursamientos, estado 8.1, adeudos, semestre de referencia, avisos y supuestos G1/G2. | Nombre y matrícula llevan `data-pii`. |
| Asistente, Situación académica | Contenedor común `asistente-wrap` con agregados de evaluación. | Nombre y matrícula llevan `data-pii`. |
| Simulador | Cada fila de selección expone el contrato por UD, heredado del mismo resultado V2 de la vista. | La cabecera común lleva `data-pii`. |
| Asistente virtual | El panel expone los agregados y un contrato pasivo por UD para comparación automática. No evalúa ni interpreta nuevamente reglas. | La cabecera común lleva `data-pii`. |

Los atributos no incluyen nombre, matrícula, CURP, correo ni identificador de persona. `semestreReferencia` se incorpora al resultado V2 para que las cuatro vistas publiquen el valor que realmente empleó el motor, sin recalcularlo.

## Script y casos

`validacion_runtime/ejecutar_bloque8_playwright.js` ahora:

- acepta múltiples casos mediante `CASOS_BLOQUE8` y credenciales sólo por variables de entorno por alias;
- navega a Malla, Asistente/Situación, pestaña Simulador y panel del Asistente virtual;
- oculta cada `[data-pii]`, verifica que no sea visible y descarta la captura si queda alguno;
- compara los atributos con `validacion_runtime/valores-esperados-bloque8.json` en escritorio y móvil;
- genera `RESULTADO_RUNTIME_BLOQUE8_<fecha>.md` y JSON con esperado, obtenido, conformidad, diferencias y nombre de captura.

`CASOS_RUNTIME_BLOQUE8.md` se desglosó por fuente y gemelo ausente: C1, C2, G3, Q3, Q12 incluida tercera sustitución, Q10, GLPi, 9.1, mapa PE2027 y G1. `escenarios-prueba.v2.ejemplo.json` contiene identificadores ficticios y la plantilla de todos esos tipos; permanece fuera de `WebContent` y del WAR.

## Pruebas

| Prueba | Resultado |
|---|---|
| `Bloque8SupuestosYEscenariosTest#proveedorRegistraCadaTipoDeFuenteExterna` | Verde para C2, G3, Q3, Q12, Q10, GLPi, 9.1, mapa PE2027 y G1. |
| `Bloque8SupuestosYEscenariosTest#proveedorNoInfiereCuandoFaltaCadaFuenteExterna` | Verde para los nueve gemelos sin fuente. |
| `Bloque8SupuestosYEscenariosTest#proveedorNoActuaSinBanderaONoAutorizado` | Verde. |
| `EscenariosPruebaExcluidosDelWarTest#webContentNoContieneJsonDeEscenariosCurriculares` | Verde. |
| `ContratoAtributosV2PantallasTest#mallaYAsistenteExponenContratoV2SinPii` | Verde. |
| `node --check validacion_runtime/ejecutar_bloque8_playwright.js` | Verde. |
| Regresión `basegestor` | 874 pruebas, 0 fallas, 0 errores, 4 omitidas. |
| Regresión `gestorWeb` | 41 pruebas, 0 fallas, 0 errores, 0 omitidas. |

## Bloque 7

Los cuatro puntos pendientes quedan cerrados en esta base: `VAR-12-D` distingue tres adeudos confirmados más uno en revisión de cuatro confirmados; el catálogo por variantes y sus pruebas quedó en `RESULTADO_BLOQUE7BIS_CATALOGO.md`; las pruebas sintéticas 4.3, 2.3 x 1.4 y REG-07/REG-08 están registradas allí; y `ConsistenciaConsumidoresBloque7Test` cubre los seis escenarios de contrato común. La validación contra pantallas desplegadas pasa a esta herramienta runtime.

## Acción requerida

Hubo cambios productivos en `basegestor` y `gestorWeb`, incluido el DTO de resultado, beans y XHTML. El usuario debe recompilar y desplegar el WAR antes de ejecutar el script contra QA. No se realizó despliegue en esta entrega.
