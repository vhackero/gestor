# Resultado runtime Bloque 8 - preparación

## Estado

Cambios productivos preparados en modo sombra. **Pendiente recompilar y desplegar** el WAR antes de ejecutar la matriz runtime. El SHA-256 del WAR desplegado no se registra aún porque debe provenir del artefacto que el usuario compile con sus scripts.

Commit de preparación: `6c18e883` (`feat: prepara validacion runtime bloque 8`).

## Configuración

| Propiedad | Predeterminado | Alcance |
|---|---|---|
| `V2_G1_ACTA_ABIERTA` | `EN_CURSO_HASTA_CIERRE_ACTA` | `NULL` con acta abierta permanece en curso hasta su cierre. |
| `V2_G2_ACTA_CERRADA` | `ACTA_CERRADA_RESULTADO_DEFINITIVO` | Calificación baja con acta abierta no es resultado definitivo. |
| `V2_G1_G2_DOCUMENTO` | Supuesto provisional, acuerdo 29-11-2026 | Trazabilidad RN-9.5. |
| `V2_G1_G2_VIGENCIA` | `2026-11-29` | Trazabilidad RN-9.5. |
| `V2_G3_CONFIRMACION_AJUSTE_B2` | vacío | Sin calendario, la confirmación tardía requiere revisión. |
| `V2_ESCENARIOS_PRUEBA_HABILITADOS` | `false` | Debe ser `true` sólo en ambiente de pruebas. |
| `V2_ESCENARIOS_PRUEBA_PERSONAS` | vacío | Lista cerrada de identificadores internos de cuentas de prueba. |
| `V2_ESCENARIOS_PRUEBA_ARCHIVO` | vacío | Ruta externa al WAR del JSON de escenarios. |

Cuando G1/G2 se aplican, el intento conserva evidencia `SUPUESTO_PROVISIONAL_G1` o `SUPUESTO_PROVISIONAL_G2`; la auditoría RN-9.5 registra la etiqueta correspondiente. Los escenarios externos añaden el aviso y la traza `ESCENARIO DE PRUEBA=<id>`.

## Pruebas ejecutadas

| Prueba | Resultado | Criterio acreditado |
|---|---|---|
| `Bloque8SupuestosYEscenariosTest#g1ActaAbiertaEsEnCursoConEventoAbiertoOTerminado` | OK | Cuatro combinaciones G1. |
| `Bloque8SupuestosYEscenariosTest#g2CalificacionBajaSoloEsDefinitivaConActaCerrada` | OK | G2 para 0 y 55. |
| `Bloque8SupuestosYEscenariosTest#proveedorNoActuaSinBanderaONoAutorizado` | OK | Bandera/lista cierran el proveedor. |
| `Bloque8SupuestosYEscenariosTest#proveedorAplicaSoloEscenarioExternoAPersonaAutorizada` | OK | JSON externo, persona autorizada y excepción de prueba. |
| `Bloque8SupuestosYEscenariosTest#rn95TrazaLosSupuestosProvisionalesG1YG2` | OK | RN-9.5 registra `SUPUESTO_PROVISIONAL_G1` y `SUPUESTO_PROVISIONAL_G2`. |

Ejecución específica: `mvn -q -Dtest=Bloque8SupuestosYEscenariosTest test` en `codigoFuente/basegestor`: **5 pruebas, 0 fallas, 0 errores**.

Regresión posterior al cambio:

| Módulo | Comando | Resultado |
|---|---|---|
| `basegestor` | `mvn -q test` | 833 pruebas, 0 fallas, 0 errores, 0 omitidas. |
| `gestorWeb` | `mvn -q test` | 41 pruebas, 0 fallas, 0 errores, 0 omitidas. |

## Evidencia pendiente de runtime

Ejecutar los casos de [CASOS_RUNTIME_BLOQUE8.md](CASOS_RUNTIME_BLOQUE8.md) con cuentas institucionales autorizadas. El script [ejecutar_bloque8_playwright.js](validacion_runtime/ejecutar_bloque8_playwright.js) genera capturas de escritorio y móvil sólo si puede ocultar los datos personales; de lo contrario falla y descarta la captura.

No se incluyó JSON de escenarios ni credenciales dentro del WAR. La plantilla es externa y usa únicamente identificadores ficticios.
