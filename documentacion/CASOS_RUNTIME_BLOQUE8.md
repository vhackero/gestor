# Casos runtime Bloque 8

RN: `RN-PE2024-2027-act-20261119`. Todas las ejecuciones son de consulta en sombra. Los alias se sustituyen por cuentas de prueba autorizadas y nunca se registran datos personales.

| ID | Grupo | Regla | Fuente | Pantallas | Resultado esperado |
|---|---|---|---|---|---|
| B8-A01 | A | 1.4 | Real | Malla, Asistente, Simulador, Virtual | Oportunidades consumidas, en curso y recursamientos coinciden. |
| B8-A02 | A | 2.2 | Real | Las cuatro | `0` sin baja con acta cerrada es reprobación; `NULL` con acta abierta es en curso; `NULL` con acta cerrada queda en revisión. |
| B8-A03 | A | DT-13 | Real | Asistente, Virtual | Adeudos vigentes, en revisión y resultados reprobatorios informativos coinciden con el contrato. |
| B8-A04 | A | 6.4 | Real | Las cuatro | Cuatro adeudos confirmados limitan la carga a regularización. |
| B8-A05 | A | 6.1 / 6.1.5 | Real | Las cuatro | Acceso a quinto y recursamiento de quinto conservan su decisión, motivo y supuestos. |
| B8-A06 | A | 7.1 / 6.9 | Real | Las cuatro | Optativas y semestre de referencia usan el mismo contexto. |
| B8-A07 | A | 8.x / comunicado | Real | Malla, Asistente, Simulador, Virtual | Seriación EM coincide; el comunicado 2027-1 aparece una vez fuera de la Malla. |
| B8-B01 | B | C1 | Escenario / ausente | Las cuatro | Con escenario aplica sólo el alcance declarado; sin fuente conserva revisión o restricción. |
| B8-B02 | B | C2 | Escenario / ausente | Las cuatro | Referencia de convocatoria permite evaluar incorporación; ausente requiere revisión. |
| B8-B03 | B | Q3 / Q12 | Escenario / ausente | Las cuatro | Pendiente por seriación y sustitución formal son visibles sólo con fuente. |
| B8-B04 | B | Q10 / 6.1.6 / 9.1 | Escenario / ausente | Las cuatro | Medida, GLPi y extemporánea conservan trazabilidad; sin fuente no se infieren. |
| B8-B05 | B | Q2 | Escenario / ausente | Las cuatro | PE2027 sintético y Seminarios se distinguen como escenario de prueba. |
| B8-C01 | C | G1 | Escenario | Las cuatro | Evento terminado, acta abierta y `NULL`: en curso hasta cierre; traza `SUPUESTO_PROVISIONAL_G1`. |
| B8-C02 | C | G2 | Escenario | Las cuatro | Nota `0` o `1..59` con acta abierta: en curso; con acta cerrada: resultado definitivo; traza G2. |
| B8-C03 | C | G3 | Escenario / ausente | Simulador | Fecha B2 configura confirmación/ajuste; sin fecha requiere revisión. |
| B8-C04 | C | G4 | Escenario / ausente | Las cuatro | Excepción se muestra como habilitación concedida sin borrar la restricción detectada. |
| B8-D01 | D | Consistencia | Real y escenario | Las cuatro | Decisión, motivo, oportunidades, adeudos, 8.1, semestre y avisos iguales. |

## Propiedades para escenarios

```text
V2_ESCENARIOS_PRUEBA_HABILITADOS=false
V2_ESCENARIOS_PRUEBA_PERSONAS=
V2_ESCENARIOS_PRUEBA_ARCHIVO=/ruta/externa/escenarios-v2.json
```

El archivo se mantiene fuera del WAR. Sólo los `id_persona` internos de cuentas de prueba pueden aparecer en la lista JVM y en el JSON. Cada escenario debe tener su gemelo sin fuente configurada.
